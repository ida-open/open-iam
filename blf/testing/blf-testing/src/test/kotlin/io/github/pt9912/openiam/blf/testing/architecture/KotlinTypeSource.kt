package io.github.pt9912.openiam.blf.testing.architecture

import java.nio.file.Path
import org.jetbrains.kotlin.CoreEnvironmentDeprecation
import org.jetbrains.kotlin.KtNodeTypes
import org.jetbrains.kotlin.cli.common.messages.MessageCollector
import org.jetbrains.kotlin.cli.extensionsStorage
import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer
import org.jetbrains.kotlin.com.intellij.psi.PsiComment
import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.com.intellij.psi.PsiErrorElement
import org.jetbrains.kotlin.com.intellij.psi.PsiFileFactory
import org.jetbrains.kotlin.com.intellij.psi.PsiWhiteSpace
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.config.MessageCollectorAccess
import org.jetbrains.kotlin.config.messageCollector
import org.jetbrains.kotlin.idea.KotlinLanguage
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotation
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassBody
import org.jetbrains.kotlin.psi.KtClassLiteralExpression
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtConstructorCalleeExpression
import org.jetbrains.kotlin.psi.KtConstructorDelegationCall
import org.jetbrains.kotlin.psi.KtConstructorDelegationReferenceExpression
import org.jetbrains.kotlin.psi.KtDelegatedSuperTypeEntry
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtEnumEntry
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtFileAnnotationList
import org.jetbrains.kotlin.psi.KtImportList
import org.jetbrains.kotlin.psi.KtInitializerList
import org.jetbrains.kotlin.psi.KtModifierList
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtObjectDeclaration
import org.jetbrains.kotlin.psi.KtPackageDirective
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtParameterList
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtPrefixExpression
import org.jetbrains.kotlin.psi.KtPrimaryConstructor
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtPropertyAccessor
import org.jetbrains.kotlin.psi.KtPropertyDelegate
import org.jetbrains.kotlin.psi.KtSecondaryConstructor
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtSuperTypeCallEntry
import org.jetbrains.kotlin.psi.KtSuperTypeEntry
import org.jetbrains.kotlin.psi.KtSuperTypeList
import org.jetbrains.kotlin.psi.KtSuperTypeListEntry
import org.jetbrains.kotlin.psi.KtTypeAlias
import org.jetbrains.kotlin.psi.KtTypeConstraintList
import org.jetbrains.kotlin.psi.KtTypeParameterList
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.psi.KtUserType
import org.jetbrains.kotlin.psi.KtValueArgument
import org.jetbrains.kotlin.psi.KtValueArgumentList
import org.jetbrains.kotlin.psi.KtValueArgumentName

/** Liest Kotlin-Quellen als Syntaxbaum des Compilers in der gepinnten Kotlin-Version, ohne Auflösung über das Modul hinaus. */
@OptIn(
    ExperimentalCompilerApi::class, CoreEnvironmentDeprecation::class, CompilerConfiguration.Internals::class,
    MessageCollectorAccess::class,
)
internal class KotlinSourceReader : AutoCloseable {
    private val lifetime = Disposer.newDisposable()
    private val files = PsiFileFactory.getInstance(
        KotlinCoreEnvironment.createForProduction(
            lifetime,
            CompilerConfiguration().apply {
                messageCollector = MessageCollector.NONE
                // `KotlinCoreEnvironment` verlangt den Speicher für Erweiterungen, auch ohne Erweiterung.
                extensionsStorage = CompilerPluginRegistrar.ExtensionStorage()
            },
            EnvironmentConfigFiles.JVM_CONFIG_FILES,
        ).project,
    )

    fun read(path: Path, text: String): TypeSource {
        val file = files.createFileFromText(path.fileName.toString(), KotlinLanguage.INSTANCE, text.replace("\r\n", "\n")) as KtFile
        val error = PsiTreeUtil.findChildOfType(file, PsiErrorElement::class.java)
        check(error == null) { "Syntaxfehler in $path: ${error?.errorDescription}" }
        return KotlinTypeSource(file)
    }

    override fun close() = Disposer.dispose(lifetime)
}

private val SIGNS = setOf(KtTokens.MINUS, KtTokens.PLUS)
private val NUMBERS = setOf(KtNodeTypes.INTEGER_CONSTANT, KtNodeTypes.FLOAT_CONSTANT)

/** Namen, an denen die Prüfung die Liste des Providers erkennt, und ihre Herkunft. */
private val LIST_NAMES = mapOf("listOf" to "kotlin.collections.listOf", "java" to "kotlin.jvm.java")

/** Die Prüfung führt die erlaubten Knoten des Syntaxbaums; jeder andere ist eine Stelle mit ausführbarem Code. */
private class KotlinTypeSource(private val file: KtFile) : TypeSource {
    override val names = ModuleNames(
        types = PsiTreeUtil.findChildrenOfType(file, KtClass::class.java).filter { it !is KtEnumEntry }
            .mapNotNull { it.fqName?.asString() }.toSet(),
        constants = PsiTreeUtil.findChildrenOfType(file, KtEnumEntry::class.java)
            .map { entry -> "${(entry.parent.parent as KtClass).fqName}.${entry.name}" }.toSet(),
    )

    override fun logicLines(module: ModuleNames): List<Int> = KotlinWalk(file, module).run { visit(file); lines }
}

private class KotlinWalk(private val file: KtFile, module: ModuleNames) {
    val lines = mutableListOf<Int>()
    private val imports =
        file.importDirectives.map { ImportedName("${it.importedFqName}", if (it.isAllUnder) null else it.importedName?.asString()) }
    private val scope = NameScope(
        file.packageFqName.asString(),
        imports,
        listOf("kotlin", "java.lang"),
        module,
    )

    /** Parameter und Properties der Datei; ein solcher Name verdeckt eine Konstante. */
    private val variables = PsiTreeUtil.findChildrenOfAnyType(file, KtParameter::class.java, KtProperty::class.java)
        .mapNotNull { it.name }.toSet()

    fun visit(element: PsiElement) {
        when (element) {
            // Kommentare, Annotationen, Typen und Namen führen nichts aus.
            is PsiWhiteSpace, is PsiComment, is KtPackageDirective, is KtImportList, is KtFileAnnotationList,
            is KtAnnotation, is KtAnnotationEntry, is KtTypeReference, is KtTypeParameterList, is KtTypeConstraintList,
            is KtTypeAlias, is KtConstructorCalleeExpression, is KtConstructorDelegationReferenceExpression,
            is KtValueArgumentName -> Unit
            is KtNamedFunction -> function(element)
            is KtSecondaryConstructor -> secondaryConstructor(element)
            is KtPropertyAccessor -> if (element.hasBody() || element.hasModifier(KtTokens.EXTERNAL_KEYWORD)) report(element)
            is KtProperty -> property(element)
            is KtParameter -> parameter(element)
            is KtValueArgument -> argument(element)
            is KtSuperTypeListEntry -> superType(element)
            is KtFile, is KtClass, is KtObjectDeclaration, is KtClassBody, is KtModifierList, is KtPrimaryConstructor,
            is KtParameterList, is KtSuperTypeList, is KtInitializerList, is KtValueArgumentList,
            is KtConstructorDelegationCall -> visitChildren(element)
            else -> report(element)
        }
    }

    private fun visitChildren(element: PsiElement) = element.children.forEach(::visit)

    private fun function(function: KtNamedFunction) {
        val external = function.hasModifier(KtTokens.EXTERNAL_KEYWORD)
        if (function.hasBody() || function.parent is KtFile || external) report(function) else visitChildren(function)
    }

    private fun secondaryConstructor(constructor: KtSecondaryConstructor) {
        if (!assignsOnly(constructor)) report(constructor)
        constructor.children.filter { it !== constructor.bodyExpression }.forEach(::visit)
    }

    private fun parameter(parameter: KtParameter) {
        val default = parameter.defaultValue
        default?.let(::value)
        parameter.children.filter { it !== default }.forEach(::visit)
    }

    /** Oberklasse mit Aufruf, Oberklasse ohne Aufruf oder Interface; eine Delegation mit `by` ist ein Verstoß. */
    private fun superType(entry: KtSuperTypeListEntry) {
        val superclass = entry is KtSuperTypeCallEntry && entry.parent is KtSuperTypeList ||
            entry is KtSuperTypeEntry && constructedByBody(entry)
        if (entry is KtDelegatedSuperTypeEntry || superclass && !isSuperclass(entry)) report(entry)
        if (entry is KtSuperTypeCallEntry) visitChildren(entry)
    }

    private fun property(property: KtProperty) {
        if (property.parent is KtFile) return report(property)
        if ((property.hasInitializer() || property.hasDelegate()) && !isProviderList(property)) report(property)
        property.children.filter { it !== property.initializer && it !is KtPropertyDelegate }.forEach(::visit)
    }

    /** Ein fester Wert (SPEC-253 Nr. 1 e) (1)): Literal, Zahl mit Vorzeichen oder Konstante einer Aufzählung des Moduls. */
    private fun value(expression: KtExpression?) {
        val written = bare(expression)
        val fixed = when (written) {
            is KtConstantExpression -> true
            is KtPrefixExpression -> written.operationToken in SIGNS && written.baseExpression?.node?.elementType in NUMBERS
            is KtStringTemplateExpression -> !written.hasInterpolation()
            else -> qualifiedName(written)
                ?.let { it.first() !in variables && scope.isConstant(it, enclosing(checkNotNull(written))) } == true
        }
        if (!fixed) report(checkNotNull(expression))
    }

    /** Ein fester Wert oder ein unveränderter Parameter des Konstruktors, der den Aufruf deklariert. */
    private fun argument(argument: KtValueArgument) {
        val written = bare(argument.getArgumentExpression())
        val call = generateSequence(argument.parent) { it.parent }.first { it is KtConstructorDelegationCall || it is KtSuperTypeCallEntry }
        val parameters = (call.parent as? KtSecondaryConstructor)?.valueParameters
            ?: checkNotNull(PsiTreeUtil.getParentOfType(call, KtClassOrObject::class.java)).primaryConstructorParameters
        when {
            argument.getSpreadElement() != null -> report(argument)
            written is KtNameReferenceExpression && parameters.any { it.name == written.getReferencedName() } -> Unit
            else -> value(argument.getArgumentExpression())
        }
    }

    private fun bare(expression: KtExpression?): KtExpression? =
        generateSequence(expression) { (it as? KtParenthesizedExpression)?.expression }.lastOrNull()

    /** Der Rumpf fehlt oder jede Anweisung hat die Form `this.x = x` mit dem Parameter `x`. */
    private fun assignsOnly(constructor: KtSecondaryConstructor): Boolean {
        val body = constructor.bodyExpression ?: return true
        val parameters = constructor.valueParameters.map { it.name }
        return body.statements.all { statement ->
            val assignment = statement as? KtBinaryExpression
            val source = (assignment?.right as? KtNameReferenceExpression)?.getReferencedName()
            assignment?.operationToken == KtTokens.EQ && source in parameters && assignment.left?.text == "this.$source"
        }
    }

    /** Die Klasse selbst gehört nicht zum Bereich, in dem der Name ihrer Oberklasse gilt. */
    private fun isSuperclass(entry: KtSuperTypeListEntry): Boolean = typeName(entry.typeReference?.typeElement as? KtUserType)
        ?.let { scope.isSuperclass(it, enclosing(entry.parent.parent)) } == true

    /** Ohne primären Konstruktor steht die Oberklasse ohne Aufruf in der Liste, in derselben Form wie ein Interface. */
    private fun constructedByBody(entry: KtSuperTypeEntry): Boolean {
        val owner = entry.parent.parent as? KtClass ?: return false
        return owner.primaryConstructor == null && owner.secondaryConstructors.isNotEmpty() && !isProvider(entry)
    }

    private fun typeName(type: KtUserType?): List<String>? {
        val name = type?.referencedName ?: return null
        val qualifier = type.qualifier ?: return listOf(name)
        return typeName(qualifier)?.plus(name)
    }

    private fun enclosing(element: PsiElement): List<String> = generateSequence(element.parent) { it.parent }
        .filterIsInstance<KtClassOrObject>().mapNotNull { it.fqName?.asString() }.toList()

    /** Die überschreibende Property `types` des Providers mit `listOf` über Klassen oder Namen (SPEC-253 Nr. 1 e) (4)). */
    private fun isProviderList(property: KtProperty): Boolean {
        val owner = property.parent.parent as? KtClass ?: return false
        val call = property.initializer as? KtCallExpression ?: return false
        return property.name == "types" && property.hasModifier(KtTokens.OVERRIDE_KEYWORD) &&
            owner.superTypeListEntries.any { it is KtSuperTypeEntry && isProvider(it) } &&
            call.calleeExpression?.text == "listOf" && imports.all { LIST_NAMES[it.alias] in setOf(null, it.target) } &&
            call.valueArguments.all { it.getSpreadElement() == null && !it.isNamed() && isTypeName(it.getArgumentExpression()) }
    }

    private fun isProvider(entry: KtSuperTypeEntry): Boolean {
        val qualified = "$PROVIDER_PACKAGE.$PROVIDER_NAME"
        val imported = file.importDirectives.any { it.importedFqName?.asString() == qualified && it.aliasName == null }
        val written = entry.typeReference?.text
        return written == qualified || imported && written == PROVIDER_NAME
    }

    /** `X::class.java` oder ein Name; vor `::class` steht ebenfalls nur ein Name. */
    private fun isTypeName(expression: KtExpression?): Boolean =
        expression is KtDotQualifiedExpression &&
            qualifiedName((expression.receiverExpression as? KtClassLiteralExpression)?.receiverExpression) != null &&
            expression.selectorExpression?.text == "java" || qualifiedName(expression) != null

    private fun qualifiedName(expression: KtExpression?): List<String>? = when (expression) {
        is KtNameReferenceExpression -> listOf(expression.getReferencedName())
        is KtDotQualifiedExpression -> qualifiedName(expression.receiverExpression)
            ?.let { left -> qualifiedName(expression.selectorExpression)?.let { left + it } }
        else -> null
    }

    /** Die Zeile des Namens; ohne Namen die des ersten Zeichens nach Kommentar und Modifikatoren. */
    private fun report(element: PsiElement) {
        val named = (element as? KtNamedDeclaration)?.nameIdentifier
        val anchor = named ?: generateSequence(element.firstChild) { it.nextSibling }
            .firstOrNull { it !is PsiWhiteSpace && it !is PsiComment && it !is KtModifierList } ?: element
        lines += file.text.substring(0, anchor.textRange.startOffset).count { it == '\n' } + 1
    }
}
