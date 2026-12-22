package io.github.pt9912.openiam.blf.testing.architecture

import java.nio.file.Path
import org.jetbrains.kotlin.CoreEnvironmentDeprecation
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
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassBody
import org.jetbrains.kotlin.psi.KtClassLiteralExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtConstructorCalleeExpression
import org.jetbrains.kotlin.psi.KtConstructorDelegationCall
import org.jetbrains.kotlin.psi.KtConstructorDelegationReferenceExpression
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
import org.jetbrains.kotlin.psi.KtPrimaryConstructor
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtPropertyAccessor
import org.jetbrains.kotlin.psi.KtPropertyDelegate
import org.jetbrains.kotlin.psi.KtSecondaryConstructor
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtSuperTypeCallEntry
import org.jetbrains.kotlin.psi.KtSuperTypeEntry
import org.jetbrains.kotlin.psi.KtSuperTypeList
import org.jetbrains.kotlin.psi.KtTypeAlias
import org.jetbrains.kotlin.psi.KtTypeConstraintList
import org.jetbrains.kotlin.psi.KtTypeParameterList
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.psi.KtValueArgument
import org.jetbrains.kotlin.psi.KtValueArgumentList
import org.jetbrains.kotlin.psi.KtValueArgumentName

/** Liest Kotlin-Quellen als Syntaxbaum des Compilers in der gepinnten Kotlin-Version, ohne Auflösung von Namen. */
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

/** Die Prüfung führt die erlaubten Knoten des Syntaxbaums; jeder andere ist eine Stelle mit ausführbarem Code. */
private class KotlinTypeSource(private val file: KtFile) : TypeSource {
    override val constants: Set<String> = PsiTreeUtil.findChildrenOfType(file, KtEnumEntry::class.java)
        .map { entry -> "${(entry.parent.parent as KtClass).name}.${entry.name}" }.toSet()

    override fun logicLines(constants: Set<String>): List<Int> = KotlinWalk(file, constants).run { visit(file); lines }
}

private class KotlinWalk(private val file: KtFile, private val constants: Set<String>) {
    val lines = mutableListOf<Int>()

    fun visit(element: PsiElement) {
        when (element) {
            // Kommentare, Annotationen, Typen und Namen führen nichts aus.
            is PsiWhiteSpace, is PsiComment, is KtPackageDirective, is KtImportList, is KtFileAnnotationList,
            is KtAnnotation, is KtAnnotationEntry, is KtTypeReference, is KtTypeParameterList, is KtTypeConstraintList,
            is KtTypeAlias, is KtConstructorCalleeExpression, is KtConstructorDelegationReferenceExpression,
            is KtValueArgumentName, is KtSuperTypeEntry -> Unit
            is KtNamedFunction ->
                if (element.hasBody() || element.parent is KtFile || element.hasModifier(KtTokens.EXTERNAL_KEYWORD)) report(element)
                else visitChildren(element)
            is KtSecondaryConstructor -> if (element.hasBody()) report(element) else visitChildren(element)
            is KtPropertyAccessor -> if (element.hasBody()) report(element)
            is KtProperty -> property(element)
            is KtParameter -> {
                val default = element.defaultValue
                default?.let(::value)
                element.children.filter { it !== default }.forEach(::visit)
            }
            is KtValueArgument -> value(element.getArgumentExpression())
            is KtFile, is KtClass, is KtObjectDeclaration, is KtClassBody, is KtModifierList, is KtPrimaryConstructor,
            is KtParameterList, is KtSuperTypeList, is KtSuperTypeCallEntry, is KtInitializerList, is KtValueArgumentList,
            is KtConstructorDelegationCall -> visitChildren(element)
            else -> report(element)
        }
    }

    private fun visitChildren(element: PsiElement) = element.children.forEach(::visit)

    private fun property(property: KtProperty) {
        if (property.parent is KtFile) return report(property)
        if ((property.hasInitializer() || property.hasDelegate()) && !isProviderList(property)) report(property)
        property.children.filter { it !== property.initializer && it !is KtPropertyDelegate }.forEach(::visit)
    }

    /** Ein Wert, der nichts rechnet: Literal, `null` oder Konstante einer Aufzählung des Moduls. */
    private fun value(expression: KtExpression?) {
        val constant = when (expression) {
            is KtConstantExpression -> true
            is KtStringTemplateExpression -> !expression.hasInterpolation()
            is KtDotQualifiedExpression -> qualifiedName(expression)?.takeLast(2)?.joinToString(".") in constants
            else -> false
        }
        if (!constant) report(checkNotNull(expression))
    }

    /** Die erste überschreibende Property des Providers mit `listOf` über Klassen oder Namen (SPEC-253 Nr. 4 a)). */
    private fun isProviderList(property: KtProperty): Boolean {
        val owner = property.parent.parent as? KtClass ?: return false
        val own = owner.getProperties().firstOrNull { it.hasModifier(KtTokens.OVERRIDE_KEYWORD) }
        val call = property.initializer as? KtCallExpression ?: return false
        return property === own && implementsProvider(owner) && call.calleeExpression?.text == "listOf" &&
            call.valueArguments.all { it.getSpreadElement() == null && !it.isNamed() && isTypeName(it.getArgumentExpression()) }
    }

    private fun implementsProvider(owner: KtClass): Boolean {
        val qualified = "$PROVIDER_PACKAGE.$PROVIDER_NAME"
        val imported = file.importDirectives.any { it.importedFqName?.asString() == qualified && it.aliasName == null }
        return owner.superTypeListEntries.filterIsInstance<KtSuperTypeEntry>().map { it.typeReference?.text }
            .any { it == qualified || imported && it == PROVIDER_NAME }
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
