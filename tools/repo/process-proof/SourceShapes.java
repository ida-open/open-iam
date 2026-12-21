import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

/** Form der wirklichen Java-Relationen, einschließlich der aufgelösten Symbolbesitzer. */
final class SourceShapes {
    private SourceShapes() { }

    static Map<String, String> read(List<Path> sources, List<Path> classpath) throws IOException {
        return read(sources, classpath, null);
    }

    static Map<String, String> read(List<Path> sources, List<Path> classpath, Path details) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IOException("JDK-Compiler fehlt");
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (var files = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            String cp = String.join(File.pathSeparator, classpath.stream().map(Path::toString).toList());
            JavacTask task = (JavacTask) compiler.getTask(null, files, diagnostics,
                    List.of("-proc:none", "--release", "21", "-classpath", cp), null,
                    files.getJavaFileObjectsFromPaths(sources));
            List<CompilationUnitTree> units = new ArrayList<>();
            for (CompilationUnitTree unit : task.parse()) units.add(unit);
            Map<String, String> result = new TreeMap<>();
            StringBuilder description = new StringBuilder();
            for (CompilationUnitTree unit : units) {
                String name = Path.of(unit.getSourceFile().toUri()).getFileName().toString();
                result.put("SOURCE-UNIT " + name, ProcessProofFitness.digest(unit.toString()));
                description.append("UNIT ").append(name).append('\n').append(unit).append('\n');
            }
            task.analyze();
            for (var diagnostic : diagnostics.getDiagnostics()) {
                if (diagnostic.getKind() == Diagnostic.Kind.ERROR) throw new IOException(diagnostic.toString());
            }
            Trees trees = Trees.instance(task);
            for (CompilationUnitTree unit : units) {
                new Methods(trees, unit, result, description).scan(unit, null);
            }
            if (details != null) Files.writeString(details, description);
            return result;
        }
    }

    private static final class Methods extends TreePathScanner<Void, Void> {
        private final Trees trees;
        private final CompilationUnitTree unit;
        private final Map<String, String> result;
        private final StringBuilder description;

        Methods(Trees trees, CompilationUnitTree unit, Map<String, String> result, StringBuilder description) {
            this.trees = trees;
            this.unit = unit;
            this.result = result;
            this.description = description;
        }

        @Override public Void visitMethod(MethodTree method, Void unused) {
            if (trees.getSourcePositions().getEndPosition(unit, method) >= 0 && method.getBody() != null) {
                ExecutableElement element = (ExecutableElement) trees.getElement(getCurrentPath());
                if (element == null) throw new IllegalStateException("Methode ohne Symbol: " + method.getName());
                Symbols symbols = new Symbols(trees);
                symbols.scan(new TreePath(getCurrentPath(), method.getBody()), null);
                String identity = element.getEnclosingElement() + "." + element;
                description.append("METHOD ").append(identity).append('\n').append(method.getBody())
                        .append("\nSYMBOLS\n").append(symbols.text).append('\n');
                String previous = result.put("SOURCE-METHOD " + identity,
                        ProcessProofFitness.digest(method.getBody() + "\n" + symbols.text));
                if (previous != null) throw new IllegalStateException("Doppelte Methodenform: " + identity);
            }
            return super.visitMethod(method, unused);
        }
    }

    private static final class Symbols extends TreePathScanner<Void, Void> {
        private final Trees trees;
        private final StringBuilder text = new StringBuilder();
        Symbols(Trees trees) { this.trees = trees; }

        private void record() {
            Element element = trees.getElement(getCurrentPath());
            if (element == null) throw new IllegalStateException("Ausdruck ohne Symbol: " + getCurrentPath().getLeaf());
            text.append(element.getKind()).append(' ').append(element.getEnclosingElement()).append(' ')
                    .append(element).append(' ').append(element.asType()).append('\n');
        }

        @Override public Void visitMethodInvocation(MethodInvocationTree tree, Void unused) {
            record();
            return super.visitMethodInvocation(tree, unused);
        }
        @Override public Void visitNewClass(NewClassTree tree, Void unused) {
            record();
            return super.visitNewClass(tree, unused);
        }
        @Override public Void visitMemberSelect(MemberSelectTree tree, Void unused) {
            record();
            return super.visitMemberSelect(tree, unused);
        }
        @Override public Void visitIdentifier(IdentifierTree tree, Void unused) {
            record();
            return super.visitIdentifier(tree, unused);
        }
    }
}
