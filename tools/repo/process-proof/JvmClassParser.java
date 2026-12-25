import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Liest die symbolischen Deskriptoren und die wesentliche Instruktionsform von javap -v -p -c -s. */
final class JvmClassParser {
    record Method(String owner, String name, String descriptor, String shape, List<String> calls) {
        String identity() { return owner + "." + name + ":" + descriptor; }
    }
    record ClassShape(String owner, String declaration, List<Method> members, List<String> bootstrap) {
        /** Dieselbe Klasse mit Namen und Deskriptoren ihrer Mitglieder, ohne deren Formen. */
        ClassShape outline() {
            return new ClassShape(owner, declaration, members.stream()
                    .map(member -> new Method(member.owner(), member.name(), member.descriptor(), "", List.of())).toList(), List.of());
        }
    }

    private static final Pattern OWNER = Pattern.compile("^\\s*this_class:.*// (\\S+)\\s*$");
    private static final Pattern INSTRUCTION = Pattern.compile("^\\s+\\d+:\\s+(.+)$");
    private static final Pattern REFERENCE = Pattern.compile("#\\d+");
    private static final Pattern BOOTSTRAP = Pattern.compile("^  (\\d+): #\\d+ (.+)$");
    private static final Pattern ARGUMENT = Pattern.compile("^      #(\\d+)(?: (.*))?$");
    private static final Pattern EMPTY_STRING = Pattern.compile("^\\s*#(\\d+) = String\\s+#\\d+\\s+//$");
    private static final Pattern DYNAMIC = Pattern.compile("(?m)(?:(?<=// )|^)(InvokeDynamic|Dynamic) #(\\d+):([^\\n]+)");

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
        private final Map<Integer, Bootstrap> bootstrapTable = new HashMap<>();
        private final Set<Integer> emptyStrings = new HashSet<>();
        private Bootstrap currentBootstrap;
        private boolean bootstrapSection;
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
                if (line.equals("BootstrapMethods:")) {
                    bootstrapSection = true;
                    return;
                }
                if (bootstrapSection && line.startsWith("  ")) {
                    readBootstrap(line);
                    return;
                }
                bootstrapSection = false;
                Matcher empty = EMPTY_STRING.matcher(line);
                if (empty.matches()) emptyStrings.add(Integer.parseInt(empty.group(1)));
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

        private void readBootstrap(String line) {
            Matcher entry = BOOTSTRAP.matcher(line);
            if (entry.matches()) {
                currentBootstrap = new Bootstrap(entry.group(2).stripTrailing(), new ArrayList<>());
                if (bootstrapTable.put(Integer.parseInt(entry.group(1)), currentBootstrap) != null) {
                    throw new IllegalStateException("Doppelter Bootstrap-Eintrag: " + owner);
                }
                return;
            }
            Matcher argument = ARGUMENT.matcher(line);
            if (argument.matches() && currentBootstrap != null) {
                String text = argument.group(2);
                if (text == null || text.isEmpty()) {
                    if (!emptyStrings.contains(Integer.parseInt(argument.group(1)))) {
                        throw new IllegalStateException("Bootstrap-Argument ohne Symbol: " + owner + " " + line);
                    }
                    text = "String \"\"";
                }
                currentBootstrap.arguments().add(text);
            } else if (!line.strip().equals("Method arguments:")) {
                throw new IllegalStateException("Unbekannte Bootstrap-Form: " + owner + " " + line);
            }
        }

        private String bound(String shape, Set<Integer> visiting) {
            Matcher reference = DYNAMIC.matcher(shape);
            StringBuffer result = new StringBuffer();
            while (reference.find()) {
                int index = Integer.parseInt(reference.group(2));
                Bootstrap entry = bootstrapTable.get(index);
                if (entry == null || !visiting.add(index)) {
                    throw new IllegalStateException("Ungültiger Bootstrap-Bezug: " + owner + " #" + index);
                }
                StringBuilder linked = new StringBuilder(reference.group(1)).append(' ').append(reference.group(3))
                        .append("\n  BOOTSTRAP ").append(entry.target());
                for (String arg : entry.arguments()) linked.append("\n  ARG ").append(bound(arg, visiting));
                visiting.remove(index);
                reference.appendReplacement(result, Matcher.quoteReplacement(linked.toString()));
            }
            reference.appendTail(result);
            return result.toString();
        }

        private void flush() {
            if (member != null) members.add(member.finish());
            member = null;
        }

        ClassShape finish() {
            flush();
            if (owner.isEmpty() || declaration.isEmpty()) throw new IllegalStateException("Klassenform fehlt: " + owner);
            List<Method> linked = members.stream().map(member -> new Method(member.owner(), member.name(), member.descriptor(),
                    bound(member.shape(), new HashSet<>()), member.calls())).toList();
            return new ClassShape(owner, declaration.toString(), linked, List.copyOf(bootstrap));
        }
    }

    private record Bootstrap(String target, List<String> arguments) { }

    private static final class Member {
        private final String owner;
        private final String declaration;
        private String descriptor;
        private String flags;
        private final StringBuilder code = new StringBuilder();
        private final List<String> calls = new ArrayList<>();
        private boolean exceptions;
        private boolean switching;
        private boolean switchDefault;

        Member(String owner, String declaration) { this.owner = owner; this.declaration = declaration; }

        void accept(String line) {
            String trimmed = line.strip();
            if (switching) {
                switchDestination(trimmed);
                return;
            }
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
                if (value.startsWith("tableswitch") || value.startsWith("lookupswitch")) {
                    switching = true;
                    switchDefault = false;
                }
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

        private void switchDestination(String value) {
            if (value.equals("}")) {
                if (!switchDefault) throw new IllegalStateException("Switch ohne Default: " + owner + " " + declaration);
                switching = false;
                return;
            }
            if (!value.matches("(?:-?\\d+|default):\\s+-?\\d+")) {
                throw new IllegalStateException("Unbekanntes Switch-Ziel: " + owner + " " + value);
            }
            if (value.startsWith("default:")) {
                if (switchDefault) throw new IllegalStateException("Doppeltes Switch-Default: " + owner);
                switchDefault = true;
            }
            code.append("  SWITCH ").append(value.replaceAll("\\s+", " ")).append('\n');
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
            if (descriptor == null || flags == null || switching) throw new IllegalStateException("JVM-Deskriptor fehlt: " + owner + " " + declaration);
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
        return operation + " // " + symbol;
    }
}
