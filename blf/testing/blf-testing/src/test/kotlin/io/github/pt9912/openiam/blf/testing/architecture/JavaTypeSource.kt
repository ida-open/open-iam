package io.github.pt9912.openiam.blf.testing.architecture

import com.sun.source.tree.AssignmentTree
import com.sun.source.tree.BlockTree
import com.sun.source.tree.ClassTree
import com.sun.source.tree.CompilationUnitTree
import com.sun.source.tree.EmptyStatementTree
import com.sun.source.tree.ExpressionStatementTree
import com.sun.source.tree.ExpressionTree
import com.sun.source.tree.IdentifierTree
import com.sun.source.tree.LiteralTree
import com.sun.source.tree.MemberSelectTree
import com.sun.source.tree.MethodInvocationTree
import com.sun.source.tree.MethodTree
import com.sun.source.tree.NewClassTree
import com.sun.source.tree.ParameterizedTypeTree
import com.sun.source.tree.ParenthesizedTree
import com.sun.source.tree.ReturnTree
import com.sun.source.tree.StatementTree
import com.sun.source.tree.Tree
import com.sun.source.tree.UnaryTree
import com.sun.source.tree.VariableTree
import com.sun.source.util.JavacTask
import com.sun.source.util.SourcePositions
import com.sun.source.util.TreeScanner
import com.sun.source.util.Trees
import java.net.URI
import java.nio.file.Path
import javax.lang.model.element.Modifier
import javax.tools.Diagnostic
import javax.tools.DiagnosticCollector
import javax.tools.JavaFileObject
import javax.tools.SimpleJavaFileObject
import javax.tools.ToolProvider

/** Liest eine Java-Quelle als Syntaxbaum der laufenden JDK, ohne Auflösung über das Modul hinaus. */
internal fun readJavaSource(path: Path, text: String): TypeSource {
    val compiler = checkNotNull(ToolProvider.getSystemJavaCompiler())
    val messages = DiagnosticCollector<JavaFileObject>()
    val source = object : SimpleJavaFileObject(URI.create("string:///${path.fileName}"), JavaFileObject.Kind.SOURCE) {
        override fun getCharContent(ignoreEncodingErrors: Boolean): CharSequence = text
    }
    return compiler.getStandardFileManager(messages, null, null).use { manager ->
        val task = compiler.getTask(null, manager, messages, listOf("-proc:none"), null, listOf(source)) as JavacTask
        val unit = task.parse().single()
        val error = messages.diagnostics.firstOrNull { it.kind == Diagnostic.Kind.ERROR }
        check(error == null) { "Syntaxfehler in $path: $error" }
        JavaTypeSource(text, unit, Trees.instance(task).sourcePositions)
    }
}

private class JavaTypeSource(
    private val text: String,
    private val unit: CompilationUnitTree,
    private val positions: SourcePositions,
) : TypeSource {
    override val names = unit.typeDecls.filterIsInstance<ClassTree>()
        .fold(ModuleNames(emptySet(), emptySet())) { all, type -> all + namesOf(packageName(unit), type) }

    override fun logicLines(module: ModuleNames): List<Int> = JavaWalk(text, unit, positions, module).run {
        unit.typeDecls.forEach { member(null, it) }
        lines
    }

    private fun namesOf(owner: String, type: ClassTree): ModuleNames {
        val name = join(owner, type.simpleName.toString())
        val constants = type.members.filter { constantOf(type, it) != null }.map { "$name.${(it as VariableTree).name}" }
        return type.members.filterIsInstance<ClassTree>()
            .fold(ModuleNames(setOf(name), constants.toSet())) { all, nested -> all + namesOf(name, nested) }
    }
}

private fun packageName(unit: CompilationUnitTree): String = unit.packageName?.toString().orEmpty()

private fun join(owner: String, name: String): String = if (owner.isEmpty()) name else "$owner.$name"

/** Der Aufruf, mit dem der Syntaxbaum eine Konstante der Aufzählung `owner` führt; für jedes andere Feld `null`. */
private fun constantOf(owner: ClassTree?, member: Tree): NewClassTree? =
    ((member as? VariableTree)?.initializer as? NewClassTree)
        ?.takeIf { owner?.kind == Tree.Kind.ENUM && it.identifier.toString() == owner.simpleName.toString() }

/** Die Prüfung führt die erlaubten Glieder eines Typs; jedes andere ist eine Stelle mit ausführbarem Code. */
private class JavaWalk(
    private val text: String,
    private val unit: CompilationUnitTree,
    private val positions: SourcePositions,
    module: ModuleNames,
) {
    val lines = mutableListOf<Int>()
    private val enclosing = ArrayDeque<String>()
    private val scope = NameScope(
        packageName(unit),
        unit.imports.map { it.qualifiedIdentifier.toString() }
            .map { ImportedName(it.removeSuffix(".*"), it.substringAfterLast('.').takeIf { name -> name != "*" }) },
        listOf("java.lang"),
        module,
    )

    /** Parameter und Felder der Datei ohne Aufzählungskonstanten; ein solcher Name verdeckt eine Konstante. */
    private val variables = buildSet {
        object : TreeScanner<Unit, ClassTree?>() {
            override fun visitClass(type: ClassTree, owner: ClassTree?) = super.visitClass(type, type)

            override fun visitVariable(variable: VariableTree, owner: ClassTree?) {
                if (constantOf(owner, variable) == null) add(variable.name.toString())
                super.visitVariable(variable, owner)
            }
        }.scan(unit, null)
    }

    fun member(owner: ClassTree?, tree: Tree) {
        when (tree) {
            is EmptyStatementTree -> Unit
            is ClassTree -> type(tree)
            is VariableTree -> field(owner, tree)
            is MethodTree -> if (!isAllowed(checkNotNull(owner), tree)) report(tree)
            else -> report(tree)
        }
    }

    private fun type(type: ClassTree) {
        type.extendsClause?.let { if (!scope.isSuperclass(nameOf(it), enclosing)) report(it) }
        enclosing.addFirst(join(enclosing.firstOrNull() ?: packageName(unit), type.simpleName.toString()))
        type.members.forEach { member(type, it) }
        enclosing.removeFirst()
    }

    private fun nameOf(type: Tree): List<String> =
        (if (type is ParameterizedTypeTree) type.type else type).toString().split('.')

    private fun field(owner: ClassTree?, field: VariableTree) {
        val constant = constantOf(owner, field)
        when {
            constant != null -> {
                constant.arguments.filterNot(::isFixed).forEach(::report)
                constant.classBody?.let { member(owner, it) }
            }
            field.initializer != null -> report(field)
        }
    }

    private fun isAllowed(owner: ClassTree, method: MethodTree): Boolean {
        val body = method.body ?: return Modifier.NATIVE !in method.modifiers.flags
        return if (method.name.contentEquals("<init>")) passesOnly(method, body)
        else isProviderList(owner, method, body)
    }

    /** Ein Aufruf `this(…)` oder `super(…)` zu Beginn, danach allein `this.x = x` mit dem Parameter `x`. */
    private fun passesOnly(constructor: MethodTree, body: BlockTree): Boolean {
        val parameters = constructor.parameters.map { it.name.toString() }.toSet()
        val call = body.statements.firstOrNull()?.let(::constructorCall)
        return (if (call == null) body.statements else body.statements.drop(1)).all { assignedParameter(it) in parameters } &&
            call?.arguments.orEmpty().all { bare(it).let { value -> value is IdentifierTree && "$value" in parameters } || isFixed(it) }
    }

    private fun constructorCall(statement: StatementTree): MethodInvocationTree? =
        ((statement as? ExpressionStatementTree)?.expression as? MethodInvocationTree)
            ?.takeIf { (it.methodSelect as? IdentifierTree)?.name?.toString() in setOf("this", "super") }

    private fun assignedParameter(statement: StatementTree): String? {
        val assignment = (statement as? ExpressionStatementTree)?.expression as? AssignmentTree ?: return null
        val source = (assignment.expression as? IdentifierTree)?.name?.toString()
        return source?.takeIf { assignment.variable.toString() == "this.$it" }
    }

    /** `getTypes` eines Providers mit `List.of` über Klassen oder Namen als einziger Anweisung. */
    private fun isProviderList(owner: ClassTree, method: MethodTree, body: BlockTree): Boolean {
        val call = (body.statements.singleOrNull() as? ReturnTree)?.expression as? MethodInvocationTree ?: return false
        return method.name.contentEquals("getTypes") && method.parameters.isEmpty() &&
            owner.kind == Tree.Kind.CLASS && owner.implementsClause.any { refersTo(it, PROVIDER_PACKAGE, PROVIDER_NAME) } &&
            isListOf(call) && call.arguments.all(::isName)
    }

    private fun isListOf(call: MethodInvocationTree): Boolean {
        val select = call.methodSelect as? MemberSelectTree ?: return false
        return select.identifier.contentEquals("of") && refersTo(select.expression, "java.util", "List")
    }

    private fun refersTo(type: Tree, packageName: String, name: String): Boolean {
        val qualified = "$packageName.$name"
        val imported = unit.imports.any { !it.isStatic && it.qualifiedIdentifier.toString() == qualified }
        return type.toString() == qualified || imported && type.toString() == name
    }

    /** Ein fester Wert (SPEC-253 Nr. 1 e) (1)): Literal, Zahl mit Vorzeichen oder Konstante einer Aufzählung des Moduls. */
    private fun isFixed(value: ExpressionTree): Boolean {
        val written = bare(value)
        return written is LiteralTree || isSignedNumber(written) ||
            isName(written) && nameOf(written).let { it.first() !in variables && scope.isConstant(it, enclosing) }
    }

    /** `javac` führt `-1` als negatives Literal; ein Vorzeichen davor ist das zweite. */
    private fun isSignedNumber(value: ExpressionTree): Boolean {
        val number = ((value as? UnaryTree)?.expression as? LiteralTree)?.value as? Number ?: return false
        return value.kind in setOf(Tree.Kind.UNARY_MINUS, Tree.Kind.UNARY_PLUS) && !number.toString().startsWith("-")
    }

    private fun bare(value: ExpressionTree): ExpressionTree = if (value is ParenthesizedTree) bare(value.expression) else value

    /** Name oder Klassenliteral, beide ohne Aufruf. */
    private fun isName(value: Tree): Boolean =
        value is IdentifierTree || value is MemberSelectTree && isName(value.expression)

    /** Die Zeile des ersten Zeichens nach Annotationen und Modifikatoren. */
    private fun report(tree: Tree) {
        val modifiers = (tree as? MethodTree)?.modifiers ?: (tree as? VariableTree)?.modifiers
        val end = modifiers?.let { positions.getEndPosition(unit, it) } ?: Diagnostic.NOPOS
        var offset = if (end == Diagnostic.NOPOS) positions.getStartPosition(unit, tree) else end
        while (text[offset.toInt()].isWhitespace()) offset++
        lines += unit.lineMap.getLineNumber(offset).toInt()
    }
}
