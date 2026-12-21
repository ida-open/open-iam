import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Liest die symbolischen Deskriptoren und die wesentliche Instruktionsform von javap -v -p -c -s. */
final class JvmClassParser {
    record Method(String owner, String name, String descriptor, String shape, List<String> calls) {
        String identity() { return owner + "." + name + ":" + descriptor; }
    }
    record ClassShape(String owner, String declaration, List<Method> members, List<String> bootstrap) { }

    private static final Pattern OWNER = Pattern.compile("^\\s*this_class:.*// (\\S+)\\s*$");
    private static final Pattern INSTRUCTION = Pattern.compile("^\\s+\\d+:\\s+(.+)$");
    private static final Pattern REFERENCE = Pattern.compile("#\\d+");

    private JvmClassParser() { }

    static List<ClassShape> parse(List<String> lines) {
        List<ClassShape> results = new ArrayList<>();
        ClassBuilder current = null;
        String declaration = "";
        for (String line : lines) {
            if (line.startsWith("Classfile ")) {
                if (current != null) results.add(current.finish());
                current = null;
                declaration = "";
            }
            if (current == null && line.matches("[^ ].*(?:class|interface|enum) .*")) declaration = line.strip();
            if (current == null && line.startsWith("  flags:")) declaration += "\n" + line.strip();
            Matcher owner = OWNER.matcher(line);
            if (owner.matches()) {
                if (current != null) throw new IllegalStateException("Klasse ohne Trennzeile");
                current = new ClassBuilder(owner.group(1), declaration);
            } else if (current != null) {
                current.accept(line);
            }
        }
        if (current != null) results.add(current.finish());
        return results;
    }

    private static final class ClassBuilder {
        private final String owner;
        private final StringBuilder declaration;
        private final List<Method> members = new ArrayList<>();
        private final List<String> bootstrap = new ArrayList<>();
        private boolean body;
        private boolean permitted;
        private Member member;

        ClassBuilder(String owner, String declaration) { this.owner = owner; this.declaration = new StringBuilder(declaration); }

        void accept(String line) {
            if (line.equals("{")) {
                body = true;
                return;
            }
            if (!body) {
                if (line.startsWith("  super_class:") || line.startsWith("  interfaces:")) {
                    declaration.append("\n").append(normalize(line));
                }
                if (line.equals("PermittedSubclasses:")) permitted = true;
                else if (permitted && line.startsWith("  ")) declaration.append("\n").append(line.strip());
                else permitted = false;
                if (line.contains(" = MethodHandle ") && line.contains("// ")) {
                    bootstrap.add(normalize(line.substring(line.indexOf("// ") + 3)));
                }
                return;
            }
            if (line.equals("}")) {
                flush();
                body = false;
                return;
            }
            if (line.startsWith("  ") && !line.startsWith("   ") && line.endsWith(";")) {
                flush();
                member = new Member(owner, line.strip());
                return;
            }
            if (member != null) member.accept(line);
        }

        private void flush() {
            if (member != null) members.add(member.finish());
            member = null;
        }

        ClassShape finish() {
            flush();
            if (owner.isEmpty() || declaration.isEmpty()) throw new IllegalStateException("Klassenform fehlt: " + owner);
            return new ClassShape(owner, declaration.toString(), List.copyOf(members), List.copyOf(bootstrap));
        }
    }

    private static final class Member {
        private final String owner;
        private final String declaration;
        private String descriptor;
        private String flags;
        private final StringBuilder code = new StringBuilder();
        private final List<String> calls = new ArrayList<>();
        private boolean exceptions;

        Member(String owner, String declaration) { this.owner = owner; this.declaration = declaration; }

        void accept(String line) {
            String trimmed = line.strip();
            if (trimmed.startsWith("descriptor:")) descriptor = trimmed.substring("descriptor:".length()).strip();
            if (trimmed.startsWith("flags:")) flags = trimmed;
            if (trimmed.startsWith("Signature:") || trimmed.startsWith("ConstantValue:")) {
                code.append(normalize(trimmed)).append('\n');
            }
            Matcher instruction = INSTRUCTION.matcher(line);
            if (instruction.matches()) {
                String value = instruction.group(1);
                code.append(trimmed.substring(0, trimmed.indexOf(':') + 1)).append(' ')
                        .append(normalize(value)).append('\n');
                recordCall(value);
            } else if (trimmed.equals("Exception table:")) {
                exceptions = true;
            } else if (exceptions) {
                if (trimmed.matches("(?:\\d+\\s+){3}.*") || trimmed.startsWith("from")) {
                    code.append(normalize(trimmed)).append('\n');
                } else {
                    exceptions = false;
                }
            }
        }

        private void recordCall(String instruction) {
            int comment = instruction.indexOf("// ");
            if (comment < 0) return;
            String symbol = instruction.substring(comment + 3);
            if (symbol.startsWith("Method ") || symbol.startsWith("InterfaceMethod ") || symbol.startsWith("Field ")) {
                symbol = symbol.substring(symbol.indexOf(' ') + 1);
                if (!symbol.substring(0, symbol.indexOf(':')).contains(".")) symbol = owner + "." + symbol;
                calls.add(symbol);
            } else if (symbol.startsWith("InvokeDynamic ")) {
                calls.add(normalize(symbol));
            }
        }

        Method finish() {
            if (descriptor == null || flags == null) throw new IllegalStateException("JVM-Deskriptor fehlt: " + owner + " " + declaration);
            String name;
            if (declaration.equals("static {};")) name = "<clinit>";
            else {
                String left = declaration.substring(0, declaration.contains("(") ? declaration.indexOf('(') : declaration.length() - 1);
                name = left.substring(left.lastIndexOf(' ') + 1);
                if (name.equals(owner.replace('/', '.'))) name = "<init>";
            }
            return new Method(owner, name, descriptor, flags + "\n" + code, List.copyOf(calls));
        }
    }

    static String normalize(String value) {
        int comment = value.indexOf("// ");
        if (comment < 0) return REFERENCE.matcher(value).replaceAll("#").strip().replaceAll("[ \\t]+", " ");
        String operation = REFERENCE.matcher(value.substring(0, comment)).replaceAll("#").strip().replaceAll("[ \\t]+", " ");
        String symbol = value.substring(comment + 3).stripTrailing();
        if (symbol.startsWith("InvokeDynamic ")) symbol = REFERENCE.matcher(symbol).replaceAll("#");
        return operation + " // " + symbol;
    }
}
