package openiam.aufzeichnung.sonde;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Hält fest, was je Testklasse lief. Der Umbau ruft {@link #treffer} am Anfang jeder Methode der Projektklassen und die
 * übrigen Meldungen an den Stellen des JDK, die Dateien öffnen, Ressourcen und Klassen suchen, Fäden und Prozesse
 * starten. Die Klasse liegt beim obersten Klassenlader und benutzt allein {@code java.base}.
 *
 * <p>Abschnitte: eine Testklasse zwischen ihrem Beginn und ihrem Ende; {@code init} für statische Initialisierung und
 * {@code by lazy} an einem {@code object}; {@code einmalig} für die Methoden der Liste und alles außerhalb der
 * Testklassen. {@code init} und {@code einmalig} zählen für jede Testklasse der JVM. Ein Faden zählt außerdem zu dem
 * Abschnitt, aus dem er gestartet wurde.
 */
public final class Sonde {
    private static final String PROJEKT = "io.github.pt9912.openiam.";
    private static final byte[] LEER = new byte[0];
    /** Rahmen zwischen der Anfrage und dem, der fragt. */
    private static final String[] VERMITTLER = {"openiam.aufzeichnung.sonde.", "java.lang.", "java.io.", "java.nio.",
        "java.net.URL", "java.security.", "java.util.ServiceLoader", "sun.nio.", "jdk.internal.", "kotlin."};
    /** Zwischen der Stelle, an der die JVM eine Klasse auflöst, und der Meldung stehen allein Klassenlader. */
    private static final String[] LADENDE = {"openiam.aufzeichnung.sonde.", "java.lang.ClassLoader",
        "java.security.SecureClassLoader", "java.net.URLClassLoader", "jdk.internal.loader."};
    private static final String[] LADER = {"jdk.internal.loader.", "java.net.URLClassLoader"};
    /** Umgebung, die das JDK, die C-Bibliothek oder Docker ohne {@code System.getenv} liest. */
    private static final Pattern UMGEBUNG = Pattern.compile(
        "JAVA_TOOL_OPTIONS|JDK_JAVA_OPTIONS|_JAVA_OPTIONS|LANG|LC_.*|TZ|DOCKER_.*|COMPOSE_.*|PG[A-Z]+|OPENIAM_.*");
    /** Umgebung und Eigenschaften, die den Lauf oder den Rechner nennen, nicht den Stand. */
    private static final Pattern UMGEBUNG_LAUF = Pattern.compile("OPENIAM_AUFZEICHNUNG.*");
    private static final Pattern EIGENSCHAFT_RECHNER = Pattern.compile("user\\..*|java\\.io\\.tmpdir|java\\.home|"
        + "java\\.class\\.path|java\\.library\\.path|sun\\.boot\\.library\\.path|sun\\.java\\.command|"
        + "sun\\.java\\.launcher|os\\.version|java\\.vm\\.compressedOopsMode|sun\\.management\\.compiler|"
        + "org\\.gradle\\.test\\.worker");

    private static final Object SPERRE = new Object();
    private static final Map<String, Integer> NUMMERN = new HashMap<>();
    private static final List<String> METHODEN = new ArrayList<>();
    private static final Abschnitt EINMALIG = new Abschnitt();
    private static final Abschnitt INIT = new Abschnitt();
    private static final ThreadLocal<Faden> FADEN = ThreadLocal.withInitial(Sonde::neuerFaden);
    private static final Map<Long, Abschnitt[]> GESTARTET = new ConcurrentHashMap<>();
    private static final List<Lebend> LEBEND = new ArrayList<>();
    private static final Map<String, Klasse> KLASSEN = new TreeMap<>();
    private static final Set<String> GELADEN = ConcurrentHashMap.newKeySet();
    /** Klassen, die vor dem ersten Test geladen wurden. */
    private static final Set<String> SUCHE = ConcurrentHashMap.newKeySet();
    /** Klassen, die Projektcode oder nach der Suche eine Bibliothek für jede Testklasse über den Namen sucht. */
    private static final Set<String> BENANNT = ConcurrentHashMap.newKeySet();
    private static final Set<String> FEHLER = ConcurrentHashMap.newKeySet();
    private static final Set<String> BIBLIOTHEKEN = ConcurrentHashMap.newKeySet();
    private static final Set<String> GELESENE_UMGEBUNG = ConcurrentHashMap.newKeySet();
    private static final Set<String> EINRICHTUNG = ConcurrentHashMap.newKeySet();

    /** Die Treffer des laufenden Abschnitts; leer, solange ein Faden sie nicht allein dorthin meldet. */
    private static volatile byte[] zustand = LEER;
    private static volatile Abschnitt aktuell = EINMALIG;
    private static volatile boolean bereit;
    private static volatile boolean faedenZaehlen;
    private static volatile boolean kotlinReflexion;
    private static int offen;
    private static boolean fremdeFaeden;
    private static String laufend;
    private static Properties eigenschaften = new Properties();

    private static Properties konfiguration;
    private static String agent;
    private static String wurzel;
    private static String javaHome;
    private static String arbeit;
    private static String[] klassenpfad;
    private static Path ablage;
    private static Kinddatei kinddatei;
    private static int kinder;

    private record Lebend(WeakReference<Thread> faden, Abschnitt[] herkunft) {
    }

    private record Klasse(Abschnitt abschnitt, String ergebnis, int faelle, long dauer) {
    }

    private Sonde() {
    }

    // --- Anfang -----------------------------------------------------------------------------------------------------

    public static void beginnen(Properties eingabe, String eigenes) throws IOException {
        konfiguration = eingabe;
        agent = eigenes;
        wurzel = eingabe.getProperty("wurzel");
        javaHome = System.getProperty("java.home");
        arbeit = System.getProperty("user.dir");
        klassenpfad = eingabe.getProperty("klassenpfad").split(java.io.File.pathSeparator);
        Path ziel = Path.of(eingabe.getProperty("ablage"));
        if (eingabe.getProperty("kind") != null) {
            ablage = ziel;
            kinddatei = new Kinddatei(Path.of(eingabe.getProperty("kind")));
            faedenZaehlen = true;
            return;
        }
        Files.createDirectories(ziel);
        for (int i = 1; ablage == null; i++) {
            try {
                ablage = Files.createDirectory(ziel.resolve("jvm-" + i));
            } catch (FileAlreadyExistsException e) {
                continue;
            }
        }
    }

    public static void bereit() {
        FADEN.get();
        oeffnen(0);
        bereit = true;
    }

    static int anzahl() {
        synchronized (NUMMERN) {
            return METHODEN.size();
        }
    }

    /** Die Nummer der Methode {@code methode} (Name mit Deskriptor) der Klasse {@code klasse}. */
    public static int nummer(String klasse, String methode) {
        String name = klasse + "\t" + methode;
        synchronized (NUMMERN) {
            return NUMMERN.computeIfAbsent(name, n -> {
                METHODEN.add(n);
                return METHODEN.size() - 1;
            });
        }
    }

    // --- Methoden ---------------------------------------------------------------------------------------------------

    public static void treffer(int nummer) {
        byte[] z = zustand;
        if (nummer >= z.length || z[nummer] == 0) {
            langsam(nummer);
        }
    }

    private static void langsam(int nummer) {
        if (kinddatei != null) {
            // Eine weitere JVM kennt keine Testklassen: Alles zählt zu der, die sie gestartet hat.
            merken(EINMALIG, nummer);
            return;
        }
        Faden faden = FADEN.get();
        if (faden.einmalig > 0) {
            merken(EINMALIG, nummer);
        } else if (faden.init > 0) {
            merken(INIT, nummer);
        } else {
            Abschnitt abschnitt = aktuell;
            merken(abschnitt.teil(faden.benannt.peek()), nummer);
            for (Abschnitt herkunft : faden.herkunft) {
                if (herkunft != abschnitt) {
                    merken(herkunft, nummer);
                }
            }
        }
    }

    private static void merken(Abschnitt abschnitt, int nummer) {
        if (abschnitt.methode(nummer) && kinddatei != null) {
            String name;
            synchronized (NUMMERN) {
                name = METHODEN.get(nummer);
            }
            kinddatei.zeile("m\t" + name);
        }
    }

    /** Eine Methode, deren Ergebnis das JDK je JVM einmal holt, etwa die Werte einer Aufzählung. */
    public static void einmal(int nummer) {
        if (nummer >= INIT.treffer.length || INIT.treffer[nummer] == 0) {
            merken(INIT, nummer);
        }
    }

    public static void initBeginnt() {
        FADEN.get().init++;
        oeffnen(1);
    }

    public static void initEndet() {
        FADEN.get().init--;
        oeffnen(-1);
    }

    public static void einmaligBeginnt() {
        FADEN.get().einmalig++;
        oeffnen(1);
    }

    public static void einmaligEndet() {
        FADEN.get().einmalig--;
        oeffnen(-1);
    }

    public static void nameBeginnt(String name) {
        FADEN.get().benannt.push(name);
        oeffnen(1);
    }

    public static void nameEndet() {
        FADEN.get().benannt.pop();
        oeffnen(-1);
    }

    private static void oeffnen(int richtung) {
        synchronized (SPERRE) {
            offen += richtung;
            zustandSetzen();
        }
    }

    private static void zustandSetzen() {
        boolean allein = kinddatei != null || offen == 0 && !fremdeFaeden;
        zustand = allein ? aktuell.treffer : LEER;
    }

    // --- Testklassen ------------------------------------------------------------------------------------------------

    public static void planBeginnt() {
        if (!bereit || kinddatei != null) {
            return;
        }
        synchronized (SPERRE) {
            eigenschaften = (Properties) System.getProperties().clone();
        }
        faedenZaehlen = true;
    }

    public static void klasseBeginnt(String name) {
        if (!bereit || kinddatei != null) {
            return;
        }
        synchronized (SPERRE) {
            if (laufend != null) {
                FEHLER.add(name + "\tläuft zugleich mit " + laufend);
            }
            laufend = name;
            // Der Faden, der die Testklassen nacheinander fährt, gehört zu keiner von ihnen.
            FADEN.get().herkunft = Faden.OHNE;
            Thread eigener = Thread.currentThread();
            LEBEND.removeIf(l -> l.faden().get() == eigener);
            Klasse vorher = KLASSEN.get(name);
            abschnittWechseln(vorher == null ? new Abschnitt() : vorher.abschnitt());
        }
    }

    public static void klasseEndet(String name, String ergebnis, int faelle, long dauer) {
        if (!bereit || kinddatei != null) {
            return;
        }
        synchronized (SPERRE) {
            Klasse vorher = KLASSEN.get(name);
            boolean schlechter = vorher != null && !vorher.ergebnis().equals("PASS");
            KLASSEN.put(name, new Klasse(aktuell, schlechter ? vorher.ergebnis() : ergebnis,
                faelle + (vorher == null ? 0 : vorher.faelle()), dauer + (vorher == null ? 0 : vorher.dauer())));
            laufend = null;
            abschnittWechseln(EINMALIG);
        }
    }

    private static void abschnittWechseln(Abschnitt neu) {
        aktuell = neu;
        fremdeFaeden = false;
        for (var i = LEBEND.iterator(); i.hasNext();) {
            Lebend lebend = i.next();
            Thread faden = lebend.faden().get();
            if (faden == null || faden.getState() == Thread.State.TERMINATED) {
                i.remove();
                if (faden != null) {
                    GESTARTET.remove(faden.threadId());
                }
            } else {
                for (Abschnitt herkunft : lebend.herkunft()) {
                    fremdeFaeden |= herkunft != neu;
                }
            }
        }
        zustandSetzen();
    }

    // --- Fäden ------------------------------------------------------------------------------------------------------

    private static Faden neuerFaden() {
        return new Faden(GESTARTET.getOrDefault(Thread.currentThread().threadId(), Faden.OHNE));
    }

    /** Vor dem Start eines Fadens: Er gehört zu den Abschnitten, in denen der startende gerade arbeitet. */
    public static void fadenStart(Thread neu) {
        if (!bereit || !faedenZaehlen || kinddatei != null) {
            return;
        }
        Faden faden = FADEN.get();
        if (faden.arbeitet || GESTARTET.containsKey(neu.threadId())) {
            return;
        }
        Abschnitt[] herkunft = ziele(faden);
        synchronized (SPERRE) {
            GESTARTET.put(neu.threadId(), herkunft);
            LEBEND.add(new Lebend(new WeakReference<>(neu), herkunft));
            for (Abschnitt h : herkunft) {
                if (h != aktuell && !fremdeFaeden) {
                    fremdeFaeden = true;
                    zustandSetzen();
                }
            }
        }
    }

    /** Die Abschnitte, zu denen zählt, was der Faden jetzt tut; einmalige Arbeit geht einer Initialisierung vor. */
    private static Abschnitt[] ziele(Faden faden) {
        if (faden.einmalig > 0) {
            return new Abschnitt[] {EINMALIG};
        }
        if (faden.init > 0) {
            return new Abschnitt[] {INIT};
        }
        Set<Abschnitt> ziele = new LinkedHashSet<>(List.of(faden.herkunft));
        ziele.add(aktuell);
        return ziele.toArray(Abschnitt[]::new);
    }

    /**
     * Ob der erste Rahmen hinter den genannten Projektcode ist. Fragt eine Bibliothek oder das JDK für sich selbst nach
     * einer Ressource oder Klasse, behält es das Ergebnis womöglich für die ganze JVM; die Suche zählt dann für jede
     * Testklasse.
     */
    private static boolean erster(String[] hinter) {
        return StackWalker.getInstance().walk(rahmen -> rahmen.map(StackWalker.StackFrame::getClassName)
            .filter(name -> !beginnt(name, hinter)).findFirst()).map(name -> name.startsWith(PROJEKT)).orElse(false);
    }

    private static boolean beginnt(String name, String[] anfaenge) {
        for (String anfang : anfaenge) {
            if (name.startsWith(anfang)) {
                return true;
            }
        }
        return false;
    }

    // --- Klassen, Ressourcen, Dateien ---------------------------------------------------------------------------------

    /** Der Umbau meldet jede Projektklasse, wenn die JVM sie lädt. */
    public static void geladen(String klasse) {
        GELADEN.add(klasse);
        if (!faedenZaehlen) {
            SUCHE.add(klasse);
        }
        Faden faden = FADEN.get();
        for (Abschnitt ziel : ziele(faden)) {
            eintragen(ziel.geladen, "c", klasse);
        }
    }

    public static void fehler(String klasse, String meldung) {
        String zeile = klasse + "\t" + meldung.replaceAll("\\s+", " ");
        if (FEHLER.add(zeile) && kinddatei != null) {
            kinddatei.zeile("x\t" + zeile);
        }
    }

    /** Ein Fehler der Sonde selbst erreicht den Test nicht; er macht die Aufzeichnung dieser JVM ungültig. */
    private static void eigenerFehler(String gegenstand, RuntimeException e) {
        fehler("(Sonde)", gegenstand + ": " + e);
    }

    public static void bibliothek(String ort) {
        BIBLIOTHEKEN.add(ort);
    }

    public static void kotlinReflexion() {
        if (!kotlinReflexion) {
            kotlinReflexion = true;
            if (kinddatei != null) {
                kinddatei.zeile("i");
            }
        }
    }

    /** {@code ClassLoader.loadClass}, auch von der JVM gerufen, wenn sie für Projektcode eine Klasse auflöst. */
    public static void name(String gesucht) {
        if (bereit && gesucht != null && gesucht.startsWith(PROJEKT)) {
            suchen(gesucht.replace('.', '/'), true, !erster(LADENDE));
        }
    }

    /** {@code Class.forName}. */
    public static void gesucht(String gesucht) {
        if (bereit && gesucht != null && gesucht.startsWith(PROJEKT)) {
            suchen(gesucht.replace('.', '/'), true, true);
        }
    }

    public static void ressource(String gesucht) {
        if (bereit && gesucht != null) {
            suchen(gesucht.startsWith("/") ? gesucht.substring(1) : gesucht, false, false);
        }
    }

    /**
     * {@code ausdruecklich} ist eine Klasse gesucht, die kein Rumpf des Projekts nennen muss; aus einer Initialisierung
     * zählt sie für jede Testklasse.
     */
    private static void suchen(String gesucht, boolean klasse, boolean ausdruecklich) {
        Faden faden = FADEN.get();
        if (faden.arbeitet) {
            return;
        }
        faden.arbeitet = true;
        try {
            boolean projekt = erster(VERMITTLER);
            for (Abschnitt ort : projekt ? ziele(faden) : new Abschnitt[] {EINMALIG}) {
                Abschnitt ziel = ausdruecklich && ort == INIT ? EINMALIG : ort;
                if (klasse && ziel == EINMALIG && (faedenZaehlen || ausdruecklich && projekt)) {
                    BENANNT.add(gesucht);
                }
                eintragen(klasse ? ziel.namen : ziel.ressourcen, klasse ? "n" : "r", gesucht);
            }
        } catch (RuntimeException e) {
            eigenerFehler("Name " + gesucht, e);
        } finally {
            faden.arbeitet = false;
        }
    }

    private static void eintragen(Set<String> menge, String art, String wert) {
        if (menge.add(wert) && kinddatei != null) {
            kinddatei.zeile(art + "\t" + wert);
        }
    }

    /** Eine Datei oder ein Verzeichnis, das das JDK gleich öffnet. */
    public static void datei(Object pfad) {
        if (!bereit || pfad == null) {
            return;
        }
        Faden faden = FADEN.get();
        if (faden.arbeitet) {
            return;
        }
        faden.arbeitet = true;
        try {
            dateiEinordnen(pfad.toString(), faden);
        } catch (RuntimeException e) {
            eigenerFehler("Datei " + pfad, e);
        } finally {
            faden.arbeitet = false;
        }
    }

    private static void dateiEinordnen(String genannt, Faden faden) {
        String pfad = genannt.startsWith("/") ? genannt : arbeit + "/" + genannt;
        if (pfad.contains("/.") || pfad.contains("//")) {
            pfad = Path.of(pfad).normalize().toString();
        }
        if (!pfad.startsWith(wurzel + "/") || pfad.startsWith(ablage + "/") || pfad.startsWith(javaHome + "/")) {
            return;
        }
        for (String eintrag : klassenpfad) {
            if (pfad.equals(eintrag)) {
                return;
            }
            if (pfad.startsWith(eintrag + "/")) {
                boolean lader = StackWalker.getInstance().walk(rahmen -> rahmen
                    .anyMatch(r -> beginnt(r.getClassName(), LADER)));
                if (!lader) {
                    for (Abschnitt ziel : ziele(faden)) {
                        eintragen(ziel.ressourcen, "r", pfad.substring(eintrag.length() + 1));
                    }
                }
                return;
            }
        }
        String name = pfad.substring(wurzel.length() + 1);
        int quelle = ("/" + name).indexOf("/src/");
        int ausgabe = ("/" + name + "/").indexOf("/build/");
        if (name.startsWith(".cache-gradle/") || ausgabe >= 0 && (quelle < 0 || ausgabe < quelle)) {
            return;
        }
        for (Abschnitt ziel : ziele(faden)) {
            eintragen(ziel.dateien, "d", name);
        }
    }

    public static void umgebung(String name) {
        if (bereit && name != null && !FADEN.get().arbeitet) {
            GELESENE_UMGEBUNG.add(name);
        }
    }

    // --- Prozesse ---------------------------------------------------------------------------------------------------

    /** Vor dem Start eines Prozesses: Eine weitere JVM bekommt den Agenten; Aufrufe zur Einrichtung werden notiert. */
    public static void prozessBeginnt(ProcessBuilder aufruf) {
        Faden faden = FADEN.get();
        List<String> argumente = aufruf.command();
        if (!bereit || faden.arbeitet || argumente.isEmpty() || argumente.stream().anyMatch(a -> a == null)) {
            return;
        }
        faden.arbeitet = true;
        try {
            String programm = argumente.get(0).substring(argumente.get(0).lastIndexOf('/') + 1);
            if (programm.equals("java")) {
                List<String> neu = new ArrayList<>();
                neu.add(argumente.get(0));
                neu.addAll(kind(faden));
                neu.addAll(argumente.subList(1, argumente.size()));
                faden.startet = aufruf;
                faden.argumente = argumente;
                aufruf.command(neu);
            } else if ((programm.equals("docker") || programm.equals("psql")) && ziele(faden)[0] == EINMALIG) {
                EINRICHTUNG.add(aufrufer() + "\t" + String.join(" ", argumente));
            }
        } catch (RuntimeException e) {
            eigenerFehler("Prozess " + argumente.get(0), e);
        } finally {
            faden.arbeitet = false;
        }
    }

    public static void prozessEndet() {
        Faden faden = FADEN.get();
        if (faden.startet != null) {
            faden.startet.command(faden.argumente);
            faden.startet = null;
            faden.argumente = null;
        }
    }

    /** Legt die Konfiguration der weiteren JVM ab; scheitert das, startet sie ohne Agenten, und ihre Datei fehlt. */
    private static List<String> kind(Faden faden) {
        int nummer;
        synchronized (SPERRE) {
            nummer = ++kinder;
        }
        String vorsatz = kinddatei == null ? "kind-"
            : Path.of(konfiguration.getProperty("kind")).getFileName().toString().replace(".treffer", "") + "-";
        Path datei = ablage.resolve(vorsatz + nummer + ".treffer");
        for (Abschnitt ziel : ziele(faden)) {
            eintragen((ziel == INIT ? EINMALIG : ziel).kinder, "k", datei.toString());
        }
        Properties eigene = new Properties();
        eigene.putAll(konfiguration);
        eigene.setProperty("ablage", ablage.toString());
        eigene.setProperty("kind", datei.toString());
        Path ziel = ablage.resolve(vorsatz + nummer + ".konfiguration");
        try (var aus = Files.newBufferedWriter(ziel)) {
            eigene.store(aus, null);
        } catch (IOException e) {
            return List.of();
        }
        return List.of("-Xshare:off", "-javaagent:" + agent + "=" + ziel);
    }

    /** Die Quelldatei des Projekts, aus der der Aufruf kommt, als Paketpfad. */
    private static String aufrufer() {
        return StackWalker.getInstance().walk(rahmen -> rahmen.filter(r -> r.getClassName().startsWith(PROJEKT))
            .findFirst().map(r -> {
                String name = r.getClassName();
                return name.substring(0, name.lastIndexOf('.') + 1).replace('.', '/') + r.getFileName();
            })).orElse("-");
    }

    // --- Ausgabe ----------------------------------------------------------------------------------------------------

    /** Schreibt die Ablage dieser JVM; die Datei {@code fertig} entsteht zuletzt. */
    public static void schreiben() {
        if (!bereit || kinddatei != null) {
            return;
        }
        Faden faden = FADEN.get();
        faden.arbeitet = true;
        try {
            synchronized (SPERRE) {
                Files.deleteIfExists(ablage.resolve("fertig"));
                List<String> dauer = new ArrayList<>();
                for (Map.Entry<String, Klasse> eintrag : KLASSEN.entrySet()) {
                    Klasse klasse = eintrag.getValue();
                    abschnitt("klasse-" + eintrag.getKey() + ".tsv", klasse.abschnitt(),
                        "ergebnis\t" + klasse.ergebnis() + "\t" + klasse.faelle());
                    dauer.add(eintrag.getKey() + "\t" + klasse.dauer());
                }
                abschnitt("init.tsv", INIT, null);
                abschnitt("einmalig.tsv", EINMALIG, null);
                datei("gemeinsam.tsv", gemeinsam());
                datei("laufzeit.tsv", dauer);
                datei("fertig", List.of());
            }
        } catch (IOException e) {
            System.err.println("Aufzeichnung: " + e);
        } finally {
            faden.arbeitet = false;
        }
    }

    private static void abschnitt(String name, Abschnitt abschnitt, String kopf) throws IOException {
        Set<String> zeilen = new TreeSet<>();
        methoden(zeilen, abschnitt, "-");
        for (Map.Entry<String, Abschnitt> teil : abschnitt.teile.entrySet()) {
            methoden(zeilen, teil.getValue(), teil.getKey());
        }
        // Kopplung: Für Aufzeichnung.inhalt zählt ein gekennzeichneter Fund der Suche für sich nicht.
        abschnitt.geladen.forEach(k -> zeilen.add("c\t" + k + suche(abschnitt, k)));
        abschnitt.namen.forEach(n -> zeilen.add("n\t" + n + "\t" + (GELADEN.contains(n) ? "gefunden" : "fehlt")
            + suche(abschnitt, n)));
        abschnitt.ressourcen.forEach(r -> zeilen.add("r\t" + r));
        abschnitt.dateien.forEach(d -> zeilen.add("d\t" + d));
        for (String kind : abschnitt.kinder) {
            kind(zeilen, Path.of(kind));
        }
        List<String> ausgabe = new ArrayList<>();
        if (kopf != null) {
            ausgabe.add(kopf);
        }
        ausgabe.addAll(zeilen);
        datei(name, ausgabe);
    }

    private static String suche(Abschnitt abschnitt, String klasse) {
        return abschnitt == EINMALIG && SUCHE.contains(klasse) && !BENANNT.contains(klasse) ? "\tsuche" : "";
    }

    private static void methoden(Set<String> zeilen, Abschnitt abschnitt, String name) {
        synchronized (NUMMERN) {
            for (int i = 0; i < METHODEN.size(); i++) {
                if (i < abschnitt.treffer.length ? abschnitt.treffer[i] != 0 : abschnitt.weitere.contains(i)) {
                    zeilen.add("m\t" + METHODEN.get(i) + "\t" + name);
                }
            }
        }
    }

    private static void kind(Set<String> zeilen, Path datei) {
        List<String> inhalt = Kinddatei.lesen(datei);
        zeilen.add("k\tjava\t" + (inhalt == null ? "fehlt" : "vollstaendig"));
        if (inhalt == null) {
            return;
        }
        for (String zeile : inhalt) {
            switch (zeile.charAt(0)) {
                case 'm' -> zeilen.add(zeile + "\t-");
                case 'n' -> zeilen.add(zeile + "\t" + (inhalt.contains("c" + zeile.substring(1)) ? "gefunden" : "fehlt"));
                case 'k' -> kind(zeilen, Path.of(zeile.substring(2)));
                case 'x' -> FEHLER.add(zeile.substring(2));
                case 'i' -> kotlinReflexion = true;
                default -> zeilen.add(zeile);
            }
        }
    }

    private static Collection<String> gemeinsam() {
        Set<String> zeilen = new TreeSet<>();
        for (String name : eigenschaften.stringPropertyNames()) {
            if (!EIGENSCHAFT_RECHNER.matcher(name).matches()) {
                zeilen.add("JVM\tSystemeigenschaft " + name + "\t" + einzeilig(eigenschaften.getProperty(name)));
            }
        }
        for (String argument : argumente()) {
            // Eine Systemeigenschaft steht oben.
            if (!argument.startsWith("-D") && !argument.startsWith("-javaagent:")) {
                zeilen.add("JVM\tArgument " + einzeilig(argument) + "\tgesetzt");
            }
        }
        Map<String, String> umgebung = System.getenv();
        Set<String> namen = new TreeSet<>(GELESENE_UMGEBUNG);
        umgebung.keySet().stream().filter(n -> UMGEBUNG.matcher(n).matches()).forEach(namen::add);
        for (String name : namen) {
            if (!UMGEBUNG_LAUF.matcher(name).matches()) {
                String wert = umgebung.get(name);
                zeilen.add("UMGEBUNG\t" + name + "\t" + (wert == null ? "(nicht gesetzt)" : einzeilig(wert)));
            }
        }
        for (String aufruf : EINRICHTUNG) {
            zeilen.add("EINRICHTUNG\t" + einzeilig(aufruf.replace('\t', '\0')).replace('\0', '\t'));
        }
        for (String ort : BIBLIOTHEKEN) {
            String name = ort.substring(ort.lastIndexOf('/') + 1);
            if (name.endsWith(".jar") && !ort.equals(agent)) {
                // Ein Archiv außerhalb des Klassenpfads bringt Gradle mit; sein Pfad nennt dessen Version.
                boolean imKlassenpfad = List.of(klassenpfad).contains(ort);
                zeilen.add("BIBLIOTHEK\t" + name + "\t" + (imKlassenpfad ? "geladen" : einzeilig(ort)));
            }
        }
        zeilen.add("metadaten\t" + (kotlinReflexion ? "ja" : "nein"));
        FEHLER.forEach(f -> zeilen.add("fehler\t" + f));
        return zeilen;
    }

    /** Die Argumente der JVM; {@code java.management} ist hier kein Teil der Testlaufzeit mehr. */
    private static List<String> argumente() {
        try {
            Class<?> fabrik = Class.forName("java.lang.management.ManagementFactory");
            Object laufzeit = fabrik.getMethod("getRuntimeMXBean").invoke(null);
            Object liste = Class.forName("java.lang.management.RuntimeMXBean").getMethod("getInputArguments")
                .invoke(laufzeit);
            return ((List<?>) liste).stream().map(String::valueOf).toList();
        } catch (ReflectiveOperationException e) {
            FEHLER.add("(JVM)\tArgumente nicht lesbar: " + e);
            return List.of();
        }
    }

    /** Der Wert ohne Laufkennung, Pfad und Port, in einer Zeile. */
    private static String einzeilig(String wert) {
        String ergebnis = wert;
        String projekt = eigenschaften.getProperty("openiam.integration.composeProjekt", "");
        if (!projekt.isEmpty()) {
            ergebnis = ergebnis.replace(projekt, "<compose-projekt>");
        }
        ergebnis = ergebnis.replace(wurzel, "<wurzel>");
        String tmp = eigenschaften.getProperty("java.io.tmpdir", "/tmp");
        ergebnis = ergebnis.replaceAll("(?<![\\w.>-])" + Pattern.quote(tmp) + "/[^/:\\s]+", "<tmp>");
        ergebnis = ergebnis.replace(System.getProperty("user.home"), "<home>");
        ergebnis = ergebnis.replaceAll("(127\\.0\\.0\\.1|localhost):\\d+", "$1:<port>");
        return ergebnis.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private static void datei(String name, Collection<String> zeilen) throws IOException {
        StringBuilder text = new StringBuilder();
        zeilen.forEach(z -> text.append(z).append('\n'));
        Files.write(ablage.resolve(name), text.toString().getBytes(StandardCharsets.UTF_8));
    }
}
