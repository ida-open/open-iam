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
import com.sun.source.tree.ReturnTree
import com.sun.source.tree.StatementTree
import com.sun.source.tree.Tree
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

/** Liest eine Java-Quelle als Syntaxbaum der laufenden JDK, ohne Auflösung von Namen. */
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
    override val constants: Set<String> = buildSet {
        object : TreeScanner<Unit, Unit>() {
            override fun visitClass(type: ClassTree, unused: Unit?) {
                type.members.filter { constantOf(type, it) != null }
                    .forEach { add("${type.simpleName}.${(it as VariableTree).name}") }
                super.visitClass(type, unused)
            }
        }.scan(unit, null)
    }

    override fun logicLines(constants: Set<String>): List<Int> = JavaWalk(text, unit, positions, constants).run {
        unit.typeDecls.forEach { member(null, it) }
        lines
    }
}

/** Der Aufruf, mit dem der Syntaxbaum eine Konstante der Aufzählung `owner` führt; für jedes andere Feld `null`. */
private fun constantOf(owner: ClassTree?, member: Tree): NewClassTree? =
    ((member as? VariableTree)?.initializer as? NewClassTree)
        ?.takeIf { owner?.kind == Tree.Kind.ENUM && it.identifier.toString() == owner.simpleName.toString() }

/** Die Prüfung führt die erlaubten Glieder eines Typs; jedes andere ist eine Stelle mit ausführbarem Code. */
private class JavaWalk(
    private val text: String,
    private val unit: CompilationUnitTree,
    private val positions: SourcePositions,
    private val constants: Set<String>,
) {
    val lines = mutableListOf<Int>()

    fun member(owner: ClassTree?, tree: Tree) {
        when (tree) {
            is EmptyStatementTree -> Unit
            is ClassTree -> tree.members.forEach { member(tree, it) }
            is VariableTree -> field(owner, tree)
            is MethodTree -> if (!isAllowed(checkNotNull(owner), tree)) report(tree)
            else -> report(tree)
        }
    }

    private fun field(owner: ClassTree?, field: VariableTree) {
        val constant = constantOf(owner, field)
        when {
            constant != null -> {
                constant.arguments.filterNot(::isConstant).forEach(::report)
                constant.classBody?.let { member(owner, it) }
            }
            field.initializer != null -> report(field)
        }
    }

    private fun isAllowed(owner: ClassTree, method: MethodTree): Boolean {
        val body = method.body ?: return Modifier.NATIVE !in method.modifiers.flags
        return if (method.name.contentEquals("<init>")) owner.kind != Tree.Kind.RECORD && assignsOnly(method, body)
        else isProviderList(owner, method, body)
    }

    /** Jede Anweisung hat die Form `this.x = x` mit dem Parameter `x`. */
    private fun assignsOnly(constructor: MethodTree, body: BlockTree): Boolean {
        val parameters = constructor.parameters.map { it.name.toString() }.toSet()
        return body.statements.all { assignedParameter(it) in parameters }
    }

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

    /** Ein Wert, der nichts rechnet: Literal, `null` oder Konstante einer Aufzählung des Moduls. */
    private fun isConstant(value: ExpressionTree): Boolean =
        value is LiteralTree || isName(value) && value.toString().split('.').takeLast(2).joinToString(".") in constants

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
