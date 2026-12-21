package io.github.pt9912.openiam.blf.testing.engine

import com.sun.source.tree.ClassTree
import com.sun.source.tree.IdentifierTree
import com.sun.source.tree.LiteralTree
import com.sun.source.tree.MemberSelectTree
import com.sun.source.tree.MethodInvocationTree
import com.sun.source.tree.MethodTree
import com.sun.source.tree.ModifiersTree
import com.sun.source.tree.NewClassTree
import com.sun.source.tree.Tree
import com.sun.source.tree.VariableTree
import com.sun.source.util.JavacTask
import com.sun.source.util.TreePathScanner
import com.sun.source.util.Trees
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import java.io.File
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import javax.lang.model.element.Element
import javax.lang.model.element.QualifiedNameable
import javax.tools.Diagnostic
import javax.tools.DiagnosticCollector
import javax.tools.JavaFileObject
import javax.tools.SimpleJavaFileObject
import javax.tools.ToolProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Der Prüfer liest die tatsächlichen Java-Kernfunktionen mit attribuierten Symbolen des Bau-JDK. */
class ManifestStructureTest {
    private val sourceRoot = Path.of(checkNotNull(System.getProperty("openiam.manifest.sources")))
    private val enginePath = "io/github/pt9912/openiam/blf/engine/"
    private val classPath = listOf(TableFacts::class.java, ModuleRegistry::class.java, Unit::class.java)
        .map { Path.of(it.protectionDomain.codeSource.location.toURI()).toString() }
        .plus(System.getProperty("java.class.path")).distinct().joinToString(File.pathSeparator)

    /** @spec SPEC-076 · geschlossene konstruktive Kernformen an den tatsächlichen Quellen */
    @Test
    fun `die drei Kernfunktionen entsprechen der geschlossenen attribuierten Form`() {
        checkShape(enginePath, "ManifestFactsKernel", FACTS_FORM)
        checkShape(enginePath, "ManifestPortKernel", PORTS_FORM)
        checkShape(enginePath, "ModuleBindingKernel", BINDING_FORM)
    }

    private fun checkShape(path: String, name: String, grammar: String) {
        val file = sourceRoot.resolve("$path$name.java")
        val actual = shape(name, Files.readString(file))
        assertEquals(shape(name, grammar), actual, file.toString())
    }

    /** Neutrale Quellformen belegen, dass die Fitness Struktur, Symbole, Erzeugungsort und Typen unterscheidet. */
    @Test
    fun `neutrale Formen ausserhalb der zugelassenen Grammatik werden erkannt`() {
        val expected = """
            package fixture;
            import java.util.List;
            final class Probe {
                private Probe() {}
                static int size(List<String> value) {
                    return value.size();
                }
            }
        """.trimIndent()
        val permitted = shape("Probe", expected)
        val alternatives = listOf(
            expected.replace("return value.size();", "return (value.size());"),
            expected.replace("List<String>", "List<Integer>"),
            expected.replace("private Probe()", "Probe()"),
            expected.replace("static int size", "static long size"),
            expected.replace("value.size()", "value.hashCode()"),
            expected.replace("static int size", "final static int size"),
        )
        for (alternate in alternatives) {
            assertNotEquals(permitted, shape("Probe", alternate), alternate)
        }
        assertEquals(permitted, shape("Probe", "// Neutraler Kommentar\n$expected"))
    }

    private fun shape(name: String, code: String): List<String> {
        val compiler = checkNotNull(ToolProvider.getSystemJavaCompiler())
        val errors = DiagnosticCollector<JavaFileObject>()
        val source = object : SimpleJavaFileObject(URI.create("string:///$name.java"), JavaFileObject.Kind.SOURCE) {
            override fun getCharContent(ignoreEncodingErrors: Boolean): CharSequence = code
        }
        return compiler.getStandardFileManager(errors, null, null).use { manager ->
            val task = compiler.getTask(null, manager, errors, listOf("-proc:none", "-classpath", classPath),
                null, listOf(source)) as JavacTask
            val units = task.parse().toList()
            task.analyze()
            assertTrue(errors.diagnostics.none { it.kind == Diagnostic.Kind.ERROR }) { errors.diagnostics.toString() }
            val scanner = AttributedShape(Trees.instance(task))
            units.forEach { scanner.scan(it, Unit) }
            scanner.tokens.toList()
        }
    }

    private companion object {
        // Je Form stehen die zulässigen Mengenoperationen, disjunkten Formen und Symboltypen vollständig fest.
        val FACTS_FORM = """
            package io.github.pt9912.openiam.blf.engine;
            import io.github.pt9912.openiam.blf.api.TableFact;
            import io.github.pt9912.openiam.blf.api.TableFacts;
            import io.github.pt9912.openiam.blf.api.TableIdentity;
            import io.github.pt9912.openiam.blf.api.TableState;
            import java.util.HashSet;
            import java.util.Set;
            final class ManifestFactsKernel {
                private ManifestFactsKernel() {}
                static boolean completeEmpty(TableFacts facts) {
                    Set<String> expected = new HashSet<>();
                    for (TableIdentity table : facts.getExpectedTables()) {
                        expected.add(table.getName());
                    }
                    Set<String> observed = new HashSet<>();
                    for (TableFact fact : facts.getObservedTables()) {
                        if (!observed.add(fact.getTable().getName()) || fact.getState() != TableState.EMPTY) {
                            return false;
                        }
                    }
                    return expected.equals(observed);
                }
            }
        """.trimIndent()
        val PORTS_FORM = """
            package io.github.pt9912.openiam.blf.engine;
            import io.github.pt9912.openiam.blf.api.InitializationObligation;
            import io.github.pt9912.openiam.blf.api.InitializationPortGroup;
            import java.util.ArrayList;
            import java.util.Collections;
            import java.util.List;
            final class ManifestPortKernel {
                private ManifestPortKernel() {}
                static List<InitializationObligation> active(
                        List<InitializationObligation> always, List<InitializationPortGroup> conditional) {
                    List<InitializationObligation> result = new ArrayList<>(always);
                    for (InitializationPortGroup group : conditional) {
                        if (group.getActive()) {
                            result.addAll(group.getObligations());
                        }
                    }
                    return Collections.unmodifiableList(result);
                }
            }
        """.trimIndent()
        val BINDING_FORM = """
            package io.github.pt9912.openiam.blf.engine;
            import java.util.Collections;
            import java.util.Set;
            import java.util.TreeSet;
            final class ModuleBindingKernel {
                private ModuleBindingKernel() {}
                static Set<String> missing(Set<String> required, Set<String> bound) {
                    Set<String> result = new TreeSet<>(required);
                    result.removeAll(new TreeSet<>(bound));
                    return Collections.unmodifiableSet(result);
                }
            }
        """.trimIndent()
    }
}

/** Vollständiger Baum mit Namen und attribuierten Referenzen; Quellpositionen und Formatierung sind irrelevant. */
private class AttributedShape(private val trees: Trees) : TreePathScanner<Void?, Unit>() {
    val tokens = mutableListOf<String>()

    override fun scan(tree: Tree?, parameter: Unit?): Void? {
        if (tree == null) {
            tokens.add("null")
            return null
        }
        tokens.add("(${tree.kind}")
        super.scan(tree, parameter)
        tokens.add(")")
        return null
    }

    private fun reference() {
        val element = trees.getElement(currentPath)
        tokens.add("symbol:${element?.let(::symbol)}")
        tokens.add("type:${trees.getTypeMirror(currentPath)}")
    }

    private fun symbol(element: Element): String = when (element) {
        is QualifiedNameable -> "${element.kind}:${element.qualifiedName}"
        else -> "${element.kind}:${element.enclosingElement?.let(::symbol)}:${element}"
    }

    override fun visitClass(node: ClassTree, p: Unit?): Void? {
        tokens.add(node.simpleName.toString())
        reference()
        return super.visitClass(node, p)
    }

    override fun visitMethod(node: MethodTree, p: Unit?): Void? {
        tokens.add(node.name.toString())
        reference()
        return super.visitMethod(node, p)
    }

    override fun visitVariable(node: VariableTree, p: Unit?): Void? {
        tokens.add(node.name.toString())
        reference()
        return super.visitVariable(node, p)
    }

    override fun visitModifiers(node: ModifiersTree, p: Unit?): Void? {
        tokens.add(node.flags.sorted().toString())
        return super.visitModifiers(node, p)
    }

    override fun visitIdentifier(node: IdentifierTree, p: Unit?): Void? {
        tokens.add(node.name.toString())
        reference()
        return super.visitIdentifier(node, p)
    }

    override fun visitMemberSelect(node: MemberSelectTree, p: Unit?): Void? {
        tokens.add(node.identifier.toString())
        reference()
        return super.visitMemberSelect(node, p)
    }

    override fun visitMethodInvocation(node: MethodInvocationTree, p: Unit?): Void? {
        reference()
        return super.visitMethodInvocation(node, p)
    }

    override fun visitNewClass(node: NewClassTree, p: Unit?): Void? {
        reference()
        return super.visitNewClass(node, p)
    }

    override fun visitLiteral(node: LiteralTree, p: Unit?): Void? {
        tokens.add(node.value.toString())
        return super.visitLiteral(node, p)
    }
}
