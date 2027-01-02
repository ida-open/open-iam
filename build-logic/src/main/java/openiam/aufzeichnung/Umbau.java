package openiam.aufzeichnung;

import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import openiam.aufzeichnung.sonde.Sonde;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.AdviceAdapter;

/**
 * Setzt beim Laden an den Anfang jeder Methode der Projektklassen einen Aufruf von {@link Sonde#treffer} und an die
 * Stellen des JDK, die Dateien öffnen, Ressourcen und Klassen suchen, Fäden und Prozesse starten, die übrigen Meldungen.
 * Kein Feld, keine Methode und kein Rückgabewert kommt hinzu. Läuft samt ASM in einem eigenen Klassenlader.
 *
 * <p>Kopplung: Die Stellen des JDK nennt {@link #STELLEN}; fehlt eine, beendet {@link #pruefen} den Start der JVM.
 */
public final class Umbau implements ClassFileTransformer {
    static final String PROJEKT = "io/github/pt9912/openiam/";
    private static final String SONDE = "openiam/aufzeichnung/sonde/Sonde";
    private static final String LAZY = "kotlin/LazyKt";
    private static final String EINMALIG = "einmalig";
    /** Der Abschnitt einer Methode, deren Arbeit wie eine Initialisierung allein für die Benutzer ihrer Klasse zählt. */
    private static final String INITIALISIERUNG = "initialisierung";

    /** Meldungen, denen nach gelungenem Aufruf {@code gelungen} folgt: Die Stelle kann einen Pfad schreiben oder anlegen. */
    private static final Set<String> SCHREIBENDE = Set.of("wahlfrei", "kanal", "geschrieben", "angelegt", "umbenannt",
        "geloescht", "verknuepft", "geaendert", "kanalBei", "geloeschtBei", "umbenanntBei", "geaendertBei");

    /**
     * Je Klasse und Methode (Name mit Beginn des Deskriptors) Meldung, Typ und Platz des Arguments, Platz der Schalter oder
     * des Ziels. Beginnt der Typ mit einer Klammer, ist er der Deskriptor der Meldung, und je Argument folgt sein Platz.
     */
    private static final Map<String, Map<String, String[]>> STELLEN = new TreeMap<>(Map.of(
        "java/io/FileInputStream", Map.of("open(Ljava/lang/String;)", new String[] {"datei", "Object", "1"}),
        "java/io/RandomAccessFile", Map.of("open(Ljava/lang/String;I)", new String[] {"wahlfrei", "Object", "1", "2"}),
        "java/io/File", Map.of("normalizedList()", new String[] {"datei", "Object", "0"}),
        "java/lang/ClassLoader", Map.of(
            "loadClass(Ljava/lang/String;)", new String[] {"name", "String", "1"},
            "getResource(Ljava/lang/String;)", new String[] {"ressource", "String", "1"},
            "getResources(Ljava/lang/String;)", new String[] {"ressource", "String", "1"},
            "getResourceAsStream(Ljava/lang/String;)", new String[] {"ressource", "String", "1"}),
        "java/lang/Class", Map.of(
            "forName(Ljava/lang/String;)", new String[] {"gesucht", "String", "0"},
            "forName(Ljava/lang/String;ZLjava/lang/ClassLoader;)", new String[] {"gesucht", "String", "0"}),
        "java/lang/Thread", Map.of("start()", new String[] {"fadenStart", "Thread", "0"},
            "start(Ljdk/internal/vm/ThreadContainer;)", new String[] {"fadenStart", "Thread", "0"}),
        "java/lang/VirtualThread", Map.of(
            "start(Ljdk/internal/vm/ThreadContainer;)", new String[] {"fadenStart", "Thread", "0"}),
        "java/lang/System", Map.of("getenv(Ljava/lang/String;)", new String[] {"umgebung", "String", "0"},
            "getenv()", new String[] {"ganzeUmgebung"}),
        "java/lang/ProcessBuilder", Map.of(
            "start([Ljava/lang/ProcessBuilder$Redirect;)", new String[] {"prozessBeginnt", "ProcessBuilder", "0"})));

    static {
        STELLEN.put("java/io/FileOutputStream", Map.of("open(Ljava/lang/String;Z)",
            new String[] {"geschrieben", "Object", "1", "2"}));
        // Alle Aufrufe des Betriebssystems von java.nio.file mit einem Pfad; ohne Stelle steht jeder andere mit Grund im Plan.
        String pfad = "(Lsun/nio/fs/UnixPath;";
        STELLEN.put("sun/nio/fs/UnixNativeDispatcher", Map.ofEntries(
            Map.entry("open" + pfad + "I", new String[] {"kanal", "Object", "0", "1"}),
            Map.entry("openat(I[BII)", new String[] {"kanalBei", "(ILjava/lang/Object;I)", "0", "1", "2"}),
            Map.entry("opendir" + pfad, new String[] {"datei", "Object", "0"}),
            Map.entry("mkdir" + pfad, new String[] {"angelegt", "Object", "0"}),
            Map.entry("rename" + pfad, new String[] {"umbenannt", "Object", "0", "1"}),
            Map.entry("renameat(I[BI[B)", new String[] {"umbenanntBei",
                "(ILjava/lang/Object;ILjava/lang/Object;)", "0", "1", "2", "3"}),
            Map.entry("link" + pfad, new String[] {"verknuepft", "Object", "1"}),
            Map.entry("symlink([BLsun/nio/fs/UnixPath;)", new String[] {"verknuepft", "Object", "1"}),
            Map.entry("unlink" + pfad, new String[] {"geloescht", "Object", "0"}),
            Map.entry("rmdir" + pfad, new String[] {"geloescht", "Object", "0"}),
            Map.entry("unlinkat(I[BI)", new String[] {"geloeschtBei", "(ILjava/lang/Object;)", "0", "1"}),
            Map.entry("chmod" + pfad, new String[] {"geaendert", "Object", "0"}),
            Map.entry("fchmod(II)", new String[] {"geaendertBei", "(I)", "0"}),
            Map.entry("stat" + pfad, new String[] {"frage", "Object", "0"}),
            Map.entry("stat2" + pfad, new String[] {"frage", "Object", "0"}),
            Map.entry("lstat" + pfad, new String[] {"frage", "Object", "0"}),
            Map.entry("fstatat(I[BI", new String[] {"frageBei", "(ILjava/lang/Object;)", "0", "1"}),
            Map.entry("access" + pfad, new String[] {"frage", "Object", "0"}),
            Map.entry("readlink" + pfad, new String[] {"verweis", "Object", "0"}),
            Map.entry("realpath" + pfad, new String[] {"ort", "Object", "0"})));
        String datei = "(Ljava/io/File;";
        STELLEN.put("java/io/UnixFileSystem", Map.ofEntries(
            Map.entry("createFileExclusively(Ljava/lang/String;)", new String[] {"angelegt", "Object", "1"}),
            Map.entry("createDirectory" + datei, new String[] {"angelegt", "Object", "1"}),
            Map.entry("rename" + datei, new String[] {"umbenannt", "Object", "1", "2"}),
            Map.entry("delete" + datei, new String[] {"geloescht", "Object", "1"}),
            Map.entry("setPermission" + datei, new String[] {"geaendert", "Object", "1"}),
            Map.entry("setReadOnly" + datei, new String[] {"geaendert", "Object", "1"}),
            Map.entry("hasBooleanAttributes" + datei, new String[] {"frage", "Object", "1"}),
            Map.entry("checkAccess" + datei, new String[] {"frage", "Object", "1"}),
            Map.entry("getLastModifiedTime" + datei, new String[] {"frage", "Object", "1"}),
            Map.entry("getLength" + datei, new String[] {"groesse", "Object", "1"}),
            Map.entry("canonicalize(Ljava/lang/String;)", new String[] {"ort", "Object", "1"})));
        STELLEN.put("jdk/internal/loader/NativeLibraries", Map.of("loadLibrary(Ljava/lang/Class;Ljava/io/File;)",
            new String[] {"datei", "Object", "2"}));
        STELLEN.put("java/nio/file/Files", Map.of("find(", new String[] {"suche"}));
        // Ein schon offenes Archiv öffnet das JDK nicht noch einmal.
        STELLEN.put("java/util/zip/ZipFile", Map.of("<init>(Ljava/io/File;ILjava/nio/charset/Charset;)",
            new String[] {"datei", "Object", "1"}));
        STELLEN.put("sun/net/www/protocol/jar/JarURLConnection", Map.of("<init>(Ljava/net/URL;",
            new String[] {"archivadresse", "Object", "1"}));
        STELLEN.put("java/net/URLClassLoader", Map.of(
            "findResource(Ljava/lang/String;)", new String[] {"ressource", "String", "1"},
            "findResources(Ljava/lang/String;)", new String[] {"ressource", "String", "1"}));
    }

    /** Ein Paar von Meldungen um den Rumpf einer Methode; {@code name} ist das Argument der ersten, oder null. */
    private record Rahmen(String beginn, String ende, String name) {
        static final Rahmen INIT = new Rahmen("initBeginnt", "initEndet", null);
        static final Rahmen EINMAL = new Rahmen("einmaligBeginnt", "einmaligEndet", null);
    }

    private final Map<String, Map<String, Rahmen>> liste = new HashMap<>();
    /** Klassenform eines Initialisierers von {@code by lazy}; sein {@code invoke} ist eine Initialisierung. */
    private final Set<String> lazyKlassen = ConcurrentHashMap.newKeySet();
    /** Klasse und Methode eines Initialisierers in Methodenform. Die Klasse lädt nach der, die ihn übergibt. */
    private final Set<String> lazyMethoden = ConcurrentHashMap.newKeySet();
    private final Set<String> offeneStellen = ConcurrentHashMap.newKeySet();

    public Umbau(Path einmalig) throws IOException {
        int nummer = 0;
        for (String zeile : Files.readAllLines(einmalig)) {
            nummer++;
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            String[] feld = zeile.split("\t", -1);
            if (feld.length != 5 || feld[0].isBlank() || feld[1].isBlank() || !feld[2].matches("[a-z][a-z0-9-]*")
                || feld[3].isBlank() || feld[4].isBlank()) {
                throw new IllegalArgumentException(einmalig + ":" + nummer
                    + ": erwartet Klasse, Methode, Abschnitt, Einheit und Grund");
            }
            Rahmen rahmen = switch (feld[2]) {
                case EINMALIG -> Rahmen.EINMAL;
                case INITIALISIERUNG -> Rahmen.INIT;
                default -> new Rahmen("nameBeginnt", "nameEndet", feld[2]);
            };
            if (liste.computeIfAbsent(feld[0].replace('.', '/'), k -> new HashMap<>()).put(feld[1], rahmen) != null) {
                throw new IllegalArgumentException(einmalig + ":" + nummer + ": doppelte Zeile");
            }
        }
        STELLEN.forEach((klasse, methoden) -> methoden.keySet().forEach(m -> offeneStellen.add(klasse + "." + m)));
    }

    /** Die Klassen des JDK, die der Start neu umsetzen lässt. */
    public String[] stellen() {
        return STELLEN.keySet().stream().map(k -> k.replace('/', '.')).sorted().toArray(String[]::new);
    }

    public void pruefen() {
        if (!offeneStellen.isEmpty()) {
            throw new IllegalStateException("Stellen dieses JDK fehlen: " + new TreeSet<>(offeneStellen));
        }
    }

    @Override
    public byte[] transform(ClassLoader lader, String name, Class<?> vorhanden, ProtectionDomain bereich, byte[] bytes) {
        if (name == null) {
            return null;
        }
        boolean eigene = name.startsWith(PROJEKT);
        try {
            if (STELLEN.containsKey(name)) {
                return stelle(name, bytes);
            }
            if (bereich == null || bereich.getCodeSource() == null || bereich.getCodeSource().getLocation() == null) {
                return null;
            }
            // Ein Modul des JDK; dessen Version steht unter den Systemeigenschaften.
            if (bereich.getCodeSource().getLocation().getProtocol().equals("jrt")) {
                return null;
            }
            if (!eigene) {
                Sonde.bibliothek(bereich.getCodeSource().getLocation().getPath(), name);
                if (name.startsWith("kotlin/reflect/jvm/internal/")) {
                    Sonde.kotlinReflexion();
                }
                return null;
            }
            // Ein Stellvertreter des JDK liegt im Paket seiner Schnittstelle und gehört zu keiner Quelle.
            if (name.contains("$Proxy")) {
                return null;
            }
            Sonde.geladen(name);
            return projektklasse(name, bytes);
        } catch (Throwable t) {
            Sonde.fehler(name, t.toString());
            return null;
        }
    }

    private byte[] projektklasse(String name, byte[] bytes) {
        ClassReader leser = new ClassReader(bytes);
        lazySuchen(name, leser);
        Map<String, Rahmen> eigene = liste.getOrDefault(name, Map.of());
        ClassWriter aus = new ClassWriter(leser, ClassWriter.COMPUTE_MAXS);
        boolean aufzaehlung = (leser.getAccess() & Opcodes.ACC_ENUM) != 0;
        leser.accept(new ClassVisitor(Opcodes.ASM9, aus) {
            @Override
            public MethodVisitor visitMethod(int zugriff, String m, String d, String s, String[] e) {
                MethodVisitor v = super.visitMethod(zugriff, m, d, s, e);
                if ((zugriff & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0) {
                    return v;
                }
                int nummer = Sonde.nummer(name, m + d);
                if (aufzaehlung && m.equals("values") && d.startsWith("()")) {
                    return new Anfang(v, nummer, "einmal");
                }
                boolean init = m.equals("<clinit>") || lazyMethoden.contains(name + "." + m + d)
                    || lazyKlassen.contains(name) && m.equals("invoke");
                Rahmen rahmen = eigene.getOrDefault(m + d, eigene.get(m));
                if (init && rahmen != null && rahmen != Rahmen.EINMAL) {
                    throw new IllegalStateException(m + " ist eine Initialisierung und trägt keinen Namen");
                }
                if (init && rahmen == null) {
                    rahmen = Rahmen.INIT;
                }
                return rahmen == null ? new Anfang(v, nummer, "treffer")
                    : new Umschlag(v, zugriff, m, d, rahmen, nummer, !init);
            }
        }, ClassReader.EXPAND_FRAMES);
        return aus.toByteArray();
    }

    /**
     * Merkt sich die Initialisierer, die {@code by lazy} aus der statischen Initialisierung dieser Klasse bekommt:
     * an einem {@code object}, einem {@code companion object} oder auf Dateiebene.
     */
    private void lazySuchen(String name, ClassReader leser) {
        leser.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int zugriff, String m, String d, String s, String[] e) {
                if (!m.equals("<clinit>")) {
                    return null;
                }
                return new MethodVisitor(Opcodes.ASM9) {
                    private Handle handle;
                    private String klasse;

                    @Override
                    public void visitInvokeDynamicInsn(String n, String b, Handle h, Object... argumente) {
                        for (Object argument : argumente) {
                            if (argument instanceof Handle ziel && ziel.getOwner().startsWith(PROJEKT)) {
                                handle = ziel;
                                klasse = null;
                            }
                        }
                    }

                    @Override
                    public void visitFieldInsn(int op, String k, String n, String b) {
                        if (op == Opcodes.GETSTATIC && k.startsWith(name + "$") && n.equals("INSTANCE")) {
                            klasse = k;
                            handle = null;
                        }
                    }

                    @Override
                    public void visitTypeInsn(int op, String typ) {
                        if (op == Opcodes.NEW && typ.startsWith(name + "$")) {
                            klasse = typ;
                            handle = null;
                        }
                    }

                    @Override
                    public void visitMethodInsn(int op, String k, String n, String b, boolean i) {
                        if (k.equals(LAZY) && n.equals("lazy")) {
                            if (handle != null) {
                                lazyMethoden.add(handle.getOwner() + "." + handle.getName() + handle.getDesc());
                            } else if (klasse != null) {
                                lazyKlassen.add(klasse);
                            }
                            handle = null;
                            klasse = null;
                        }
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
    }

    private byte[] stelle(String name, byte[] bytes) {
        ClassReader leser = new ClassReader(bytes);
        ClassWriter aus = new ClassWriter(leser, ClassWriter.COMPUTE_MAXS);
        Map<String, String[]> methoden = new LinkedHashMap<>(STELLEN.get(name));
        List<String> gefunden = new ArrayList<>();
        leser.accept(new ClassVisitor(Opcodes.ASM9, aus) {
            @Override
            public MethodVisitor visitMethod(int zugriff, String m, String d, String s, String[] e) {
                MethodVisitor v = super.visitMethod(zugriff, m, d, s, e);
                String treffer = methoden.keySet().stream().filter((m + d)::startsWith).findFirst().orElse(null);
                if (treffer == null || (zugriff & (Opcodes.ACC_NATIVE | Opcodes.ACC_ABSTRACT)) != 0) {
                    return v;
                }
                gefunden.add(name + "." + treffer);
                String[] meldung = methoden.get(treffer);
                if (meldung[0].equals("prozessBeginnt")) {
                    return new Umschlag(v, zugriff, m, d, new Rahmen(meldung[0], "prozessEndet", null), -1, false);
                }
                return new MethodVisitor(Opcodes.ASM9, v) {
                    @Override
                    public void visitCode() {
                        super.visitCode();
                        if (meldung.length > 1 && meldung[1].startsWith("(")) {
                            Type[] typen = Type.getArgumentTypes(meldung[1] + "V");
                            for (int i = 0; i < typen.length; i++) {
                                super.visitVarInsn(typen[i].getOpcode(Opcodes.ILOAD), Integer.parseInt(meldung[i + 2]));
                            }
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, SONDE, meldung[0], meldung[1] + "V", false);
                            return;
                        }
                        String deskriptor = meldung.length > 1 ? "Ljava/lang/" + meldung[1] + ";" : "";
                        if (meldung.length > 1) {
                            super.visitVarInsn(Opcodes.ALOAD, Integer.parseInt(meldung[2]));
                        }
                        if (meldung[0].equals("umbenannt")) {
                            super.visitVarInsn(Opcodes.ALOAD, Integer.parseInt(meldung[3]));
                            deskriptor += "Ljava/lang/Object;";
                        } else if (meldung.length > 3) {
                            super.visitVarInsn(Opcodes.ILOAD, Integer.parseInt(meldung[3]));
                            deskriptor += "I";
                        }
                        super.visitMethodInsn(Opcodes.INVOKESTATIC, SONDE, meldung[0], "(" + deskriptor + ")V", false);
                    }

                    @Override
                    public void visitInsn(int befehl) {
                        if (befehl >= Opcodes.IRETURN && befehl <= Opcodes.RETURN && SCHREIBENDE.contains(meldung[0])) {
                            // Eine Stelle mit Wahrheitswert meldet damit, ob sie gelang; jede andere wirft.
                            super.visitInsn(d.endsWith(")Z") ? Opcodes.DUP : Opcodes.ICONST_1);
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, SONDE, "gelungen", "(Z)V", false);
                        }
                        super.visitInsn(befehl);
                    }
                };
            }
        }, ClassReader.EXPAND_FRAMES);
        byte[] ergebnis = aus.toByteArray();
        gefunden.forEach(offeneStellen::remove);
        return ergebnis;
    }

    /** Meldet die Methode vor ihrer ersten Anweisung. */
    private static final class Anfang extends MethodVisitor {
        private final int nummer;
        private final String meldung;

        Anfang(MethodVisitor v, int nummer, String meldung) {
            super(Opcodes.ASM9, v);
            this.nummer = nummer;
            this.meldung = meldung;
        }

        @Override
        public void visitCode() {
            super.visitCode();
            super.visitLdcInsn(nummer);
            super.visitMethodInsn(Opcodes.INVOKESTATIC, SONDE, meldung, "(I)V", false);
        }
    }

    /**
     * Öffnet den Abschnitt vor dem Rumpf, bei einem Konstruktor nach dem Aufruf des übergeordneten, und schließt ihn bei
     * jedem Ende, auch durch eine Ausnahme. Mit {@code davor} zählt die Methode selbst auch im Abschnitt davor.
     */
    private static final class Umschlag extends AdviceAdapter {
        private final Rahmen rahmen;
        private final int nummer;
        private final boolean davor;
        private final Label anfang = new Label();
        private final Label ende = new Label();

        Umschlag(MethodVisitor v, int zugriff, String name, String deskriptor, Rahmen rahmen, int nummer,
            boolean davor) {
            super(Opcodes.ASM9, v, zugriff, name, deskriptor);
            this.rahmen = rahmen;
            this.nummer = nummer;
            this.davor = davor;
        }

        @Override
        public void visitCode() {
            super.visitCode();
            if (davor) {
                melden();
            }
        }

        @Override
        protected void onMethodEnter() {
            if (rahmen.name() != null) {
                mv.visitLdcInsn(rahmen.name());
                mv.visitMethodInsn(INVOKESTATIC, SONDE, rahmen.beginn(), "(Ljava/lang/String;)V", false);
            } else if (nummer < 0) {
                mv.visitVarInsn(ALOAD, 0);
                mv.visitMethodInsn(INVOKESTATIC, SONDE, rahmen.beginn(), "(Ljava/lang/ProcessBuilder;)V", false);
            } else {
                mv.visitMethodInsn(INVOKESTATIC, SONDE, rahmen.beginn(), "()V", false);
            }
            mv.visitLabel(anfang);
            melden();
        }

        @Override
        protected void onMethodExit(int op) {
            if (op != ATHROW) {
                mv.visitMethodInsn(INVOKESTATIC, SONDE, rahmen.ende(), "()V", false);
            }
        }

        @Override
        public void visitMaxs(int stapel, int lokale) {
            mv.visitLabel(ende);
            mv.visitTryCatchBlock(anfang, ende, ende, null);
            mv.visitFrame(F_NEW, 0, new Object[0], 1, new Object[] {"java/lang/Throwable"});
            mv.visitMethodInsn(INVOKESTATIC, SONDE, rahmen.ende(), "()V", false);
            mv.visitInsn(ATHROW);
            super.visitMaxs(stapel, lokale);
        }

        private void melden() {
            if (nummer >= 0) {
                mv.visitLdcInsn(nummer);
                mv.visitMethodInsn(INVOKESTATIC, SONDE, "treffer", "(I)V", false);
            }
        }
    }
}
