package openiam.aufzeichnung.sonde;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Hält fest, was je Testklasse lief. Der Umbau ruft {@link #treffer} am Anfang jeder Methode der Projektklassen und die
 * übrigen Meldungen an den Stellen des JDK, die Dateien öffnen, Ressourcen und Klassen suchen, Fäden und Prozesse
 * starten. Die Klasse liegt beim obersten Klassenlader und benutzt allein {@code java.base}.
 *
 * <p>Abschnitte: eine Testklasse zwischen ihrem Beginn und ihrem Ende; {@code init} für statische Initialisierung und
 * {@code by lazy} an einem {@code object}; {@code einmalig} für die Methoden der Liste und alles außerhalb der
 * Testklassen. {@code einmalig} zählt für jede Testklasse der JVM, eine Methode aus {@code init} für jede, die ihre
 * Klasse benutzt. Ein Faden zählt außerdem zu dem Abschnitt, aus dem er gestartet wurde. Was JUnit zwischen zwei
 * Testklassen lädt, um die nächste vorzubereiten, zählt zu dieser ({@link #naechster}).
 *
 * <p>Werte der Umgebung, der Systemeigenschaften und fremder Dateien verlassen die Klasse allein als Prüfsumme mit dem
 * Schlüssel der Ablage ({@link #geheim}).
 */
public final class Sonde {
    private static final String PROJEKT = "io.github.pt9912.openiam.";
    private static final String PROJEKTPFAD = PROJEKT.replace('.', '/');
    private static final byte[] LEER = new byte[0];
    /** Rahmen zwischen der Anfrage und dem, der fragt. */
    private static final String[] VERMITTLER = {"openiam.aufzeichnung.sonde.", "java.lang.", "java.io.", "java.nio.",
        "java.net.", "java.security.", "java.util.ServiceLoader", "sun.nio.", "sun.net.www.", "jdk.internal.", "kotlin."};
    /** Zwischen der Stelle, an der die JVM eine Klasse auflöst, und der Meldung stehen allein Klassenlader. */
    private static final String[] LADENDE = {"openiam.aufzeichnung.sonde.", "java.lang.ClassLoader",
        "java.security.SecureClassLoader", "java.net.URLClassLoader", "jdk.internal.loader."};
    /** Zwischen JUnit und der Meldung: Spiegelung und Annotationen des JDK. */
    private static final String[] JDK = {"openiam.aufzeichnung.sonde.", "openiam.aufzeichnung.Umbau", "java.", "jdk.", "sun."};
    /** Wer JUnit startet und unter ihm auf dem Stapel steht: der Testprozess von Gradle und die Starter der Proben. */
    private static final String[] STARTER = {"org.gradle.", "worker.org.gradle.", "probe."};
    private static final String[] LADER = {"jdk.internal.loader.", "java.net.URLClassLoader"};
    /** Öffnet ein Archiv und behält es offen, solange der Klassenlader lebt. */
    private static final String ARCHIVLADER = "jdk.internal.loader.URLClassPath$JarLoader";
    /** Öffnet ein Archiv, wenn eine {@code jar:}-Adresse gelesen wird. */
    private static final String ARCHIVADRESSE = "sun.net.www.protocol.jar.";
    /** Teile des JDK, die eine genannte Datei für ihren Aufrufer öffnen und nichts davon behalten. */
    private static final String[] DURCHREICHEND = {"java.util.Scanner", "java.util.zip.", "java.util.jar.",
        "java.util.stream.", "java.util.Iterator", "java.util.Spliterator", "javax.xml.", "com.sun.org.apache.",
        "jdk.xml.internal."};
    /** Die Umgebung des Testlaufs: Gradle mit seinem Zugriff auf das Betriebssystem und JUnit. */
    private static final String[] TESTLAUF = {"org.gradle.", "worker.org.gradle.", "net.rubygrapefruit.", "org.junit."};
    /** Umgebung, die das JDK, die C-Bibliothek oder Docker ohne {@code System.getenv} liest. */
    private static final Pattern UMGEBUNG = Pattern.compile(
        "JAVA_TOOL_OPTIONS|JDK_JAVA_OPTIONS|_JAVA_OPTIONS|LANG|LC_.*|TZ|DOCKER_.*|COMPOSE_.*|PG[A-Z]+|OPENIAM_.*");
    /**
     * Die Aufrufer von {@code System.getenv()} ohne Namen, deren Variablen feststehen, mit genau diesen Variablen. Beide
     * lesen Umgebung und Datei bei jeder Verbindung neu, ihre Dateien zählen deshalb je Testklasse. Die Probe hält die
     * Liste gegen den Treiber, den das Repository pinnt. Jeder andere Aufrufer liest die ganze Umgebung.
     */
    private static final Map<String, List<String>> UMGEBUNG_LESER = Map.of(
        "org.postgresql.jdbcurlresolver.PgPassParser", List.of("PGPASSFILE"),
        "org.postgresql.jdbcurlresolver.PgServiceConfParser", List.of("PGSERVICEFILE", "PGSYSCONFDIR"));
    /** Variablen, die den Lauf nennen, nicht den Stand; die letzten vier setzt jede Shell je Aufruf anders. */
    private static final Pattern UMGEBUNG_LAUF = Pattern.compile("OPENIAM_AUFZEICHNUNG.*|PWD|OLDPWD|SHLVL|_");
    /** Je Eigenschaft steht der Grund in Plan und Sensor-Beschreibung; jede andere zählt. */
    private static final Pattern EIGENSCHAFT_LAUF = Pattern.compile("user\\.(home|dir|name)|java\\.io\\.tmpdir|"
        + "java\\.class\\.path|sun\\.java\\.command|java\\.vm\\.compressedOopsMode|sun\\.management\\.compiler|"
        + "org\\.gradle\\.test\\.worker");
    /** Sichten des Systemkerns; keine Dateien eines Stands. */
    private static final List<String> KERN = List.of("/proc", "/sys", "/dev");
    /** Unter {@code .cache-gradle/}: Der Pfad einer Datei nennt ihre Version und Prüfsumme. */
    private static final List<String> UNVERAENDERLICH = List.of("caches/modules-2/files-2.1/", "wrapper/dists/");
    /** Ein Argument, das allein aus Namen, Pfaden und Zahlen besteht; jedes andere steht als Prüfsumme. */
    private static final Pattern LESBAR = Pattern.compile("[\\w./<>,:+-]*");
    private static final Pattern ZUWEISUNG = Pattern.compile("(?s)(-{0,2}[\\w.-]+)=(.*)");
    private static final int SCHLUESSELLAENGE = 32;
    private static final int KURZER_WERT = 6;
    private static final int KURZE_SUMME = 16;
    private static final int SCHREIBEND = 1;
    private static final int ANLEGEN = 0x40;
    private static final int LEEREN = 0x200;
    private static final int LESEND_SCHREIBEND = 2;
    /** {@code RandomAccessFile.O_RDWR}. */
    private static final int RAF_SCHREIBEN = 2;
    /** Arten eines {@link Schreiben}: Danach steht allein darin, was der Schreibende schrieb; es kam hinzu; es hieß anders. */
    private static final char NEU = 'e';
    private static final char WEITER = 'w';
    private static final char UMBENANNT = 'u';
    private static final char GELOESCHT = 'l';
    /** Ein Verweis oder ein zweiter Name; den Inhalt dahinter schrieb womöglich jemand anderes. */
    private static final char VERWEIS = 'v';
    private static final String LISTE = "liste:";
    /** Art einer Frage nach einem Pfad statt nach seinem Inhalt: Art der Datei, dazu ihre Größe, der wirkliche Ort. */
    private static final String ABFRAGE = "Abfrage";
    private static final String GROESSE = "Größe";
    private static final String ORT = "Ort";
    private static final Set<String> FRAGEN = Set.of(ABFRAGE, GROESSE, ORT);
    /** Methoden des JDK, die vor dem Anlegen, Löschen oder Umbenennen nachsehen, was unter dem Pfad steht. */
    private static final Set<String> VORBEREITUNG = Set.of("implDelete", "createDirectories", "createAndCheckIsDirectory",
        "copy", "move");
    private static final int ZUGRIFF = 3;

    private static final Object SPERRE = new Object();
    private static final Map<String, Integer> NUMMERN = new HashMap<>();
    private static final List<String> METHODEN = new ArrayList<>();
    private static final Abschnitt EINMALIG = new Abschnitt();
    private static final Abschnitt INIT = new Abschnitt();
    /** Wer eine Datei aus einmaliger Arbeit änderte, ohne dass die Sonde das Schreiben sah, etwa ein Programm. */
    private static final Abschnitt UNGESEHEN = new Abschnitt();
    private static final ThreadLocal<Faden> FADEN = ThreadLocal.withInitial(Sonde::neuerFaden);
    private static final Map<Long, Abschnitt[]> GESTARTET = new ConcurrentHashMap<>();
    private static final List<Lebend> LEBEND = new ArrayList<>();
    private static final Map<String, Klasse> KLASSEN = new TreeMap<>();
    private static final Set<String> GELADEN = ConcurrentHashMap.newKeySet();
    /** Klassen, die vor dem ersten Test geladen wurden. */
    private static final Set<String> SUCHE = ConcurrentHashMap.newKeySet();
    /** Klassen, die Projektcode oder nach der Suche eine Bibliothek für jede Testklasse über den Namen sucht. */
    private static final Set<String> BENANNT = ConcurrentHashMap.newKeySet();
    /** Je Klasse, die für jede Testklasse zählt, der erste Grund; er steht hinter ihrer Zeile in {@code einmalig.tsv}. */
    private static final Map<String, String> ALLGEMEIN = new ConcurrentHashMap<>();
    /** Namen, die JUnit für eine Testklasse suchte; ein vergeblich gesuchter zählt am Ende für jede. */
    private static final Set<String> VON_JUNIT = ConcurrentHashMap.newKeySet();
    private static final Set<String> FEHLER = ConcurrentHashMap.newKeySet();
    private static final Set<String> BIBLIOTHEKEN = ConcurrentHashMap.newKeySet();
    private static final Set<String> GELESENE_UMGEBUNG = ConcurrentHashMap.newKeySet();
    private static final Set<String> EINRICHTUNG = ConcurrentHashMap.newKeySet();
    /** Prüfsumme je Datei und ihrem Zustand. */
    private static final Map<String, String> AUSSEN = new ConcurrentHashMap<>();
    /** Archive und Klassen der Aufzeichnung selbst. */
    private static final Set<String> EIGENE = ConcurrentHashMap.newKeySet();
    /** Je Pfad, wann diese JVM ihn anlegte, schrieb oder umbenannte. */
    private static final Map<String, List<Schreiben>> GESCHRIEBEN = new ConcurrentHashMap<>();
    /** Je Datei, die allein einmalige Arbeit schrieb, Zeit, Erkennung und Prüfsumme bei der letzten Prüfung. */
    private static final Map<String, String> EINMALIGE = new HashMap<>();
    /** Wann eine Testklasse ein Programm startete. */
    private static final List<Long> PROGRAMMSTARTS = new ArrayList<>();
    private static long geprueft;
    /** Dasselbe wie {@link #GESCHRIEBEN} mit allen weiteren JVMs; entsteht beim Schreiben der Ablage. */
    private static TreeMap<String, List<Schreiben>> geschriebenAlle = new TreeMap<>();
    /** Dasselbe je Erkennung der Datei, gleich unter welchem Namen sie geschrieben wurde. */
    private static final Map<String, List<Schreiben>> JE_DATEI = new HashMap<>();
    /** Ob {@code Files.find} lief: Sein Filter bekommt die Größe jeder Datei. */
    private static volatile boolean sucheLief;
    /** Was eine weitere JVM anders vorfand als diese, dann die Prüfsummen der Werte. */
    private static final Map<String, Set<String>> WEITERE = new TreeMap<>();

    /** Die Treffer des laufenden Abschnitts; leer, solange ein Faden sie nicht allein dorthin meldet. */
    private static volatile byte[] zustand = LEER;
    private static volatile Abschnitt aktuell = EINMALIG;
    /**
     * Was JUnit für die Testklasse lud, die als Nächste beginnt; null, solange eine Testklasse läuft und vor und nach dem
     * Lauf des Testgerüsts. {@link #klasseBeginnt} übernimmt es. Folgt keine Testklasse, zählt es für jede.
     */
    private static volatile Abschnitt naechster;
    /** Ab wann welcher Abschnitt galt; eine weitere JVM kennt ihn nicht. */
    private static final java.util.concurrent.ConcurrentSkipListMap<Long, Abschnitt> VERLAUF =
        new java.util.concurrent.ConcurrentSkipListMap<>();
    private static volatile boolean bereit;
    private static volatile boolean faedenZaehlen;
    private static volatile boolean kotlinReflexion;
    private static volatile boolean ganzeUmgebung;
    private static int offen;
    private static boolean fremdeFaeden;
    private static String laufend;
    private static Properties eigenschaften = new Properties();

    private static Properties konfiguration;
    private static String agent;
    private static String wurzel;
    private static String javaHome;
    /** Der Pfad aus {@code JAVA_HOME}, wenn er auf das JDK dieser JVM führt, sonst {@link #javaHome}. */
    private static String javaHomeGenannt;
    private static String arbeit;
    private static String[] klassenpfad;
    private static Path ablage;
    private static String temporaer;
    private static Wechselnd wechselnd;
    private static final Set<String> KINDPFAD = ConcurrentHashMap.newKeySet();
    private static Mac pruefung;
    private static Kinddatei kinddatei;
    private static int kinder;

    private record Lebend(WeakReference<Thread> faden, Abschnitt[] herkunft) {
    }

    /** {@code wer}: jeder Abschnitt, der beteiligt sein kann. {@code datei}: woran das System die Datei erkennt. */
    private record Schreiben(Set<Abschnitt> wer, long zeit, char art, String von, String datei) {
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
        javaHomeGenannt = genanntesJdk(System.getenv("JAVA_HOME"));
        arbeit = System.getProperty("user.dir");
        temporaer = System.getProperty("java.io.tmpdir");
        // Das JDK trägt später eigene Werte nach, etwa user.timezone; gezählt wird, was der Aufruf der JVM ergab.
        eigenschaften = (Properties) System.getProperties().clone();
        schluessel(eingabe);
        for (String eintrag : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) {
            KINDPFAD.add(Path.of(eintrag).toAbsolutePath().normalize().toString());
        }
        String liste = eingabe.getProperty("wechselnd");
        wechselnd = Wechselnd.lesen(liste == null ? null : Path.of(liste), Path.of(wurzel));
        eingabe.stringPropertyNames().stream().filter(n -> n.startsWith("wechselnd.")).sorted()
            .forEach(n -> wechselnd.uebernehmen(eingabe.getProperty(n)));
        EIGENE.add(agent);
        EIGENE.add(eingabe.getProperty("kern"));
        EIGENE.addAll(List.of(eingabe.getProperty("werkzeug").split(java.io.File.pathSeparator)));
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

    /**
     * Der Schlüssel der Prüfsummen liegt als {@code .schluessel} neben der Ablage, für alle Läufe desselben Ordners. Wer
     * ihn zuerst braucht, legt ihn an; lesbar ist er allein für den Besitzer, und keine Ausgabe nennt ihn.
     */
    private static void schluessel(Properties eingabe) throws IOException {
        Path datei = eingabe.getProperty("schluessel") != null ? Path.of(eingabe.getProperty("schluessel"))
            : Path.of(eingabe.getProperty("ablage")).toAbsolutePath().resolveSibling(".schluessel");
        if (!Files.exists(datei, LinkOption.NOFOLLOW_LINKS)) {
            byte[] neu = new byte[SCHLUESSELLAENGE];
            new SecureRandom().nextBytes(neu);
            Files.createDirectories(datei.getParent());
            Path entwurf = Files.createTempFile(datei.getParent(), ".schluessel-", "");
            try {
                Files.writeString(entwurf, HexFormat.of().formatHex(neu));
                // Ein Verweis entsteht ganz oder gar nicht, auch wenn zwei Testprozesse zugleich beginnen.
                Files.createLink(datei, entwurf);
            } catch (FileAlreadyExistsException e) {
                // Der andere Testprozess war schneller; sein Schlüssel gilt.
            } finally {
                Files.delete(entwurf);
            }
        }
        if (!Files.isRegularFile(datei, LinkOption.NOFOLLOW_LINKS)
            || !PosixFilePermissions.toString(Files.getPosixFilePermissions(datei)).endsWith("------")) {
            throw new IOException(datei + " ist keine Datei, die allein ihr Besitzer liest");
        }
        try {
            byte[] inhalt = HexFormat.of().parseHex(Files.readString(datei).strip());
            if (inhalt.length != SCHLUESSELLAENGE) {
                throw new IOException(datei + " hat nicht die erwartete Länge");
            }
            pruefung = Mac.getInstance("HmacSHA256");
            pruefung.init(new SecretKeySpec(inhalt, "HmacSHA256"));
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IOException(datei + " ist nicht lesbar");
        }
        eingabe.setProperty("schluessel", datei.toString());
    }

    public static void bereit() {
        FADEN.get();
        oeffnen(0);
        // Vor bereit: Die Frage der Sonde selbst zählt nicht.
        List<String> namen = System.getenv().keySet().stream().filter(n -> UMGEBUNG.matcher(n).matches()).toList();
        bereit = true;
        if (kinddatei != null) {
            Faden faden = FADEN.get();
            faden.arbeitet = true;
            kinddatei.zeile("v\t" + geheim(eigenschaften.getProperty("java.runtime.version") + " "
                + eigenschaften.getProperty("java.vendor") + " " + eigenschaften.getProperty("java.vm.version")));
            faden.arbeitet = false;
            namen.forEach(Sonde::umgebung);
            kindklassenpfad();
        }
    }

    /** Der Klassenlader öffnet die Archive einer weiteren JVM schon vor dem Agenten; kein Stand nennt sie. */
    private static void kindklassenpfad() {
        Faden faden = FADEN.get();
        faden.arbeitet = true;
        try {
            for (String eintrag : KINDPFAD) {
                if (!List.of(klassenpfad).contains(eintrag) && !EIGENE.contains(eintrag) && !temporaer(eintrag)
                    && Files.isRegularFile(Path.of(eintrag))) {
                    aussen("Klassenpfad", eintrag, new Abschnitt[] {EINMALIG});
                }
            }
        } catch (RuntimeException e) {
            eigenerFehler("Klassenpfad", e);
        } finally {
            faden.arbeitet = false;
        }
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
            if (aktuell == EINMALIG) {
                // Eine Initialisierung außerhalb der Testklassen hinterlässt womöglich Zustand, den jede von ihnen liest.
                merken(EINMALIG, nummer);
            }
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
        Faden faden = FADEN.get();
        if (faden.einmalig == 0 && bereit && kinddatei == null && !faden.arbeitet) {
            einmaligePruefen();
        }
        faden.einmalig++;
        oeffnen(1);
    }

    public static void einmaligEndet() {
        Faden faden = FADEN.get();
        faden.einmalig--;
        if (faden.einmalig == 0 && bereit && kinddatei == null && !faden.arbeitet) {
            einmaligePruefen();
        }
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
        faedenZaehlen = true;
    }

    /** Das Testgerüst läuft: Von hier an bereitet JUnit Testklassen vor. Was davor geladen wurde, zählt nicht zu einer. */
    public static void vorbereitungBeginnt() {
        if (bereit && kinddatei == null) {
            naechster = new Abschnitt();
        }
    }

    public static void vorbereitungEndet() {
        Abschnitt rest = naechster;
        naechster = null;
        if (rest != null) {
            rest.geladen.forEach(k -> allgemein(EINMALIG.geladen, k, "keine Testklasse danach"));
            rest.namen.forEach(n -> allgemein(EINMALIG.namen, n, "keine Testklasse danach"));
        }
    }

    private static void allgemein(Set<String> menge, String klasse, String grund) {
        menge.add(klasse);
        ALLGEMEIN.putIfAbsent(klasse, grund);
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
            Abschnitt neu = vorher == null ? new Abschnitt() : vorher.abschnitt();
            if (naechster != null) {
                neu.geladen.addAll(naechster.geladen);
                neu.namen.addAll(naechster.namen);
                naechster = null;
            }
            abschnittWechseln(neu);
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
            naechster = new Abschnitt();
        }
    }

    private static void abschnittWechseln(Abschnitt neu) {
        einmaligePruefen();
        VERLAUF.put(System.nanoTime(), neu);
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
        // Vor dem ersten Test starten Gradle und JUnit ihre eigenen Fäden; ein Faden des Projekts zählt auch dort.
        if (!bereit || kinddatei != null || !faedenZaehlen && !projektAufStapel()) {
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
        return StackWalker.getInstance().walk(rahmen -> rahmen
            .filter(r -> !beginnt(r.getClassName(), hinter) || r.getMethodName().equals("<clinit>")).findFirst())
            .map(r -> r.getClassName().startsWith(PROJEKT)).orElse(false);
    }

    /**
     * Die Abschnitte, zu denen eine gelesene Datei oder ein gestartetes Programm zählt. Liest eine Bibliothek oder eine
     * Initialisierung des JDK für sich, behält sie das Gelesene womöglich für die ganze JVM: Es zählt für jede
     * Testklasse. JUnit liest und räumt je Testklasse, ebenso die Klassen aus {@link #UMGEBUNG_LESER}.
     */
    private static Abschnitt[] leseziele(Faden faden) {
        return fuerSich() ? new Abschnitt[] {EINMALIG} : ziele(faden);
    }

    private static boolean fuerSich() {
        return StackWalker.getInstance().walk(alle -> {
            for (var rahmen = alle.iterator(); rahmen.hasNext();) {
                StackWalker.StackFrame r = rahmen.next();
                String name = r.getClassName();
                if (name.startsWith(PROJEKT) || name.startsWith("org.junit.") || UMGEBUNG_LESER.containsKey(name)) {
                    return false;
                }
                if (r.getMethodName().equals("<clinit>")
                    || !beginnt(name, VERMITTLER) && !beginnt(name, DURCHREICHEND)) {
                    return true;
                }
            }
            return true;
        });
    }

    /** Die erste Klasse hinter dem JDK und Kotlin; leer, wenn allein das JDK auf dem Stapel steht. */
    private static String aufruferklasse() {
        return StackWalker.getInstance().walk(rahmen -> rahmen.map(StackWalker.StackFrame::getClassName)
            .filter(n -> !beginnt(n, VERMITTLER) && !beginnt(n, DURCHREICHEND)).findFirst()).orElse("");
    }

    private static boolean projektAufStapel() {
        return StackWalker.getInstance().walk(r -> r.anyMatch(f -> f.getClassName().startsWith(PROJEKT)));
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
        for (Abschnitt ziel : vorbereitend(faden) ? new Abschnitt[] {naechster} : ziele(faden)) {
            eintragen(ziel.geladen, "c", klasse);
            if (ziel == EINMALIG && faedenZaehlen) {
                ALLGEMEIN.putIfAbsent(klasse, grund(faden));
            }
        }
    }

    private static boolean vorbereitend(Faden faden) {
        return naechster != null && faden.einmalig == 0 && faden.init == 0 && faden.herkunft.length == 0 && junitFragt();
    }

    private static String grund(Faden faden) {
        return faden.einmalig > 0 ? "einmalige Arbeit" : naechster == null ? "außerhalb der Testklassen"
            : "Projektcode oder Bibliothek zwischen Testklassen";
    }

    /**
     * Ob JUnit für sich lädt: Vom Laden bis zum {@linkplain #STARTER Starter} stehen allein JDK und JUnit auf dem Stapel,
     * darunter allein JDK und Starter. Das Ergebnis behält JUnit nicht: Für die nächste Testklasse fragt es neu, oder
     * deren Aufbau nennt die Klasse. Jeder andere Rahmen, auch ein unbekannter, kann es behalten. Was ein
     * {@code ServiceLoader} findet, gilt für den ganzen Lauf und zählt nicht dazu.
     */
    private static boolean junitFragt() {
        return StackWalker.getInstance().walk(alle -> {
            boolean junit = false;
            boolean gestartet = false;
            for (var rahmen = alle.iterator(); rahmen.hasNext();) {
                String name = rahmen.next().getClassName();
                if (name.startsWith("java.util.ServiceLoader")) {
                    return false;
                }
                if (beginnt(name, JDK)) {
                    continue;
                }
                if (junit && beginnt(name, STARTER)) {
                    gestartet = true;
                } else if (!gestartet && name.startsWith("org.junit.")) {
                    junit = true;
                } else {
                    return false;
                }
            }
            return gestartet;
        });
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

    /**
     * Eine Klasse außerhalb des Pakets der Projekte; die Sonde setzt dort nicht an. Liegt sie in einem Projekt, zählt
     * ihre Datei für jede Testklasse, sonst ihr Archiv.
     */
    public static void bibliothek(String ort, String klasse) {
        if (ort.equals(agent)) {
            return;
        }
        String pfad = ohneEnde(ort);
        if (eigener(pfad) && List.of(klassenpfad).contains(pfad)) {
            eintragen(EINMALIG.ressourcen, "r", klasse + ".class");
        } else if (BIBLIOTHEKEN.add(pfad) && kinddatei != null) {
            kinddatei.zeile("b\t" + pfad);
        }
    }

    /** Ob ein Eintrag des Klassenpfads den Projekten gehört. Kopplung: {@code Stand.bilden} trennt ebenso. */
    private static boolean eigener(String pfad) {
        return !pfad.endsWith(".jar") || unter(pfad, wurzel) && !unter(pfad, wurzel + "/.cache-gradle");
    }

    private static boolean unter(String pfad, String ordner) {
        return pfad.startsWith(ordner) && (pfad.length() == ordner.length() || pfad.charAt(ordner.length()) == '/');
    }

    private static String ohneEnde(String pfad) {
        return pfad.length() > 1 && pfad.endsWith("/") ? pfad.substring(0, pfad.length() - 1) : pfad;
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

    /** Eine {@code jar:}-Adresse, die das JDK gleich liest, als Eintrag oder als ganzes Archiv. */
    public static void archivadresse(Object adresse) {
        String text = String.valueOf(adresse);
        int trenner = text.indexOf("!/");
        if (!bereit || trenner < 0) {
            return;
        }
        String archiv = text.substring(text.indexOf('/'), trenner).replaceFirst("^/+", "/");
        boolean eintrag = text.length() > trenner + 2;
        if (eintrag && List.of(klassenpfad).contains(archiv)) {
            ressource(text.substring(trenner + 2));
        } else {
            // Den Namen eines Eintrags außerhalb des Klassenpfads kennt kein Stand; dort zählt das Archiv.
            oeffnen(archiv, true);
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
            boolean junit = klasse && !projekt && faedenZaehlen && junitFragt();
            if (junit) {
                VON_JUNIT.add(gesucht);
            }
            Abschnitt[] orte = junit && vorbereitend(faden) ? new Abschnitt[] {naechster}
                : projekt || junit ? ziele(faden) : new Abschnitt[] {EINMALIG};
            for (Abschnitt ort : orte) {
                Abschnitt ziel = ausdruecklich && ort == INIT ? EINMALIG : ort;
                if (klasse && ziel == EINMALIG && (faedenZaehlen || ausdruecklich && projekt)) {
                    BENANNT.add(gesucht);
                    ALLGEMEIN.putIfAbsent(gesucht, ort == INIT ? "Name in einer Initialisierung"
                        : projekt || junit ? grund(faden) : "Bibliothek");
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

    /** Eine Datei oder ein Verzeichnis, das das JDK gleich liest. */
    public static void datei(Object pfad) {
        oeffnen(pfad, false);
    }

    /** Ein Strom zum Schreiben; {@code anhaengend} ist 1, wenn der alte Inhalt bleibt. */
    public static void geschrieben(Object pfad, int anhaengend) {
        schreiben(pfad, null, anhaengend == 0, true);
    }

    /** Eine Datei oder ein Verzeichnis, das nur entsteht, wenn es noch nicht da ist. */
    public static void angelegt(Object pfad) {
        schreiben(pfad, null, false, false);
    }

    public static void umbenannt(Object von, Object nach) {
        if (bereit && nach != null && !ausserhalb(nach)) {
            schreiben(nach, von, false, true);
        } else {
            geloescht(von);
        }
    }

    public static void umbenanntBei(int ordner, Object von, int zielordner, Object nach) {
        umbenannt(bei(ordner, von), bei(zielordner, nach));
    }

    /** Auch das Löschen bestimmt, was ein anderer unter dem Pfad oder in seinem Verzeichnis findet. */
    public static void geloescht(Object pfad) {
        vormerken(pfad, null, GELOESCHT);
    }

    public static void geloeschtBei(int ordner, Object name) {
        geloescht(bei(ordner, name));
    }

    /** Ein neuer Verweis oder ein zweiter Name einer Datei. */
    public static void verknuepft(Object pfad) {
        vormerken(pfad, null, VERWEIS);
    }

    /** Andere Rechte entscheiden mit, ob ein anderer die Datei lesen kann. */
    public static void geaendert(Object pfad) {
        schreiben(pfad, null, false, true);
    }

    public static void geaendertBei(int offen) {
        geaendert(bei(offen, null));
    }

    public static void kanalBei(int ordner, Object name, int schalter) {
        kanal(bei(ordner, name), schalter);
    }

    /** Der Pfad zu einem Namen in einem offenen Verzeichnis, ohne Namen der des offenen Verzeichnisses oder der Datei. */
    private static String bei(int offen, Object name) {
        Faden faden = FADEN.get();
        if (!bereit || faden.arbeitet) {
            return null;
        }
        faden.arbeitet = true;
        try {
            String ort = Files.readSymbolicLink(Path.of("/proc/self/fd/" + offen)).toString();
            return name == null ? ort : Path.of(ort).resolve(new String((byte[]) name)).toString();
        } catch (IOException | RuntimeException e) {
            eigenerFehler("Datei", new IllegalStateException(e));
            return null;
        } finally {
            faden.arbeitet = false;
        }
    }

    private static boolean ausserhalb(Object pfad) {
        Faden faden = FADEN.get();
        if (faden.arbeitet) {
            return true;
        }
        faden.arbeitet = true;
        try {
            wechselnd.merken(System::getProperty, n -> System.getenv().get(n));
            String ziel = absolut(pfad);
            return temporaer(ziel) || unter(ziel, ablage.toString());
        } finally {
            faden.arbeitet = false;
        }
    }

    // Fragen nach einem Pfad. Was der Test erfährt, steht als Wert da: die Art, die Größe oder der wirkliche Ort.

    /** Ob es den Pfad gibt und was er ist; die Größe dazu, wenn der Fragende sie mitbekommt. */
    public static void frage(Object pfad) {
        fragen(pfad, null);
    }

    public static void frageBei(int ordner, Object name) {
        fragen(bei(ordner, name), null);
    }

    public static void groesse(Object pfad) {
        fragen(pfad, GROESSE);
    }

    /** Das Ziel eines Verweises; auch beim Kopieren eines Verweises zählt es. */
    public static void verweis(Object pfad) {
        fragen(pfad, ABFRAGE);
    }

    public static void ort(Object pfad) {
        fragen(pfad, ORT);
    }

    public static void suche() {
        sucheLief = true;
    }

    private static void fragen(Object genannt, String genau) {
        if (!bereit || genannt == null) {
            return;
        }
        Faden faden = FADEN.get();
        if (faden.arbeitet) {
            return;
        }
        faden.arbeitet = true;
        try {
            String pfad = absolut(genannt);
            if (eigenes(pfad) || pfad.endsWith(".jar") && List.of(klassenpfad).contains(pfad)
                || unveraenderlich(pfad)) {
                return;
            }
            wechselnd.merken(System::getProperty, n -> System.getenv().get(n));
            if (temporaer(pfad)) {
                return;
            }
            String art = genau;
            boolean mitGroesse = false;
            for (StackWalker.StackFrame r : StackWalker.getInstance().walk(Stream::toList)) {
                String klasse = r.getClassName();
                // Ein Klassenlader und ein Archiv fragen für sich; was sie lesen, steht schon da.
                if (beginnt(klasse, LADER) || klasse.startsWith("java.util.zip.") || klasse.startsWith(ARCHIVADRESSE)) {
                    return;
                }
                if (genau == null && (klasse.startsWith("java.nio.file.Files") || klasse.startsWith("sun.nio.fs."))) {
                    String methode = r.getMethodName();
                    if (VORBEREITUNG.contains(methode)) {
                        return;
                    }
                    mitGroesse |= methode.equals("readAttributes");
                    if (methode.equals("isSymbolicLink")) {
                        art = ABFRAGE;
                    }
                }
                if (klasse.equals("java.nio.file.FileTreeIterator") && !sucheLief) {
                    art = ABFRAGE;
                }
            }
            if (beginnt(aufruferklasse(), TESTLAUF)) {
                return;
            }
            aussen(art != null ? art : mitGroesse ? GROESSE : ABFRAGE, pfad, leseziele(faden));
        } catch (RuntimeException e) {
            eigenerFehler("Datei", e);
        } finally {
            faden.arbeitet = false;
        }
    }

    /** Ablage und Archive der Aufzeichnung, das JDK und Sichten des Kerns. */
    private static boolean eigenes(String pfad) {
        return unter(pfad, ablage.toString()) || EIGENE.stream().anyMatch(e -> unter(pfad, e)) || unter(pfad, javaHome)
            || KERN.stream().anyMatch(k -> unter(pfad, k));
    }

    private static boolean unveraenderlich(String pfad) {
        String cache = wurzel + "/.cache-gradle/";
        return pfad.startsWith(cache) && UNVERAENDERLICH.stream().anyMatch(pfad.substring(cache.length())::startsWith);
    }

    /** {@code RandomAccessFile}: Vorhandener Inhalt bleibt und ist lesbar. */
    public static void wahlfrei(Object pfad, int schalter) {
        kanal(pfad, (schalter & RAF_SCHREIBEN) != 0 ? LESEND_SCHREIBEND | ANLEGEN : 0);
    }

    /** {@code open} des Systems mit seinen Schaltern. */
    public static void kanal(Object pfad, int schalter) {
        Faden faden = FADEN.get();
        if (!faden.arbeitet) {
            faden.schreibt = null;
        }
        boolean leer = (schalter & LEEREN) != 0 || (schalter & ANLEGEN) != 0 && bereit && pfad != null && !da(pfad);
        if ((schalter & ZUGRIFF) != SCHREIBEND && !((schalter & ZUGRIFF) != 0 && leer)) {
            oeffnen(pfad, false);
        }
        if ((schalter & ZUGRIFF) != 0) {
            schreiben(pfad, null, leer, true);
        }
    }

    private static boolean da(Object pfad) {
        Faden faden = FADEN.get();
        boolean vorher = faden.arbeitet;
        faden.arbeitet = true;
        try {
            return Files.exists(Path.of(absolut(pfad)), LinkOption.NOFOLLOW_LINKS);
        } finally {
            faden.arbeitet = vorher;
        }
    }

    /** {@code leer}: Vom alten Inhalt bleibt nichts. {@code vorhanden}: Auch eine Datei, die schon da ist, wird geschrieben. */
    private static void schreiben(Object genannt, Object von, boolean leer, boolean vorhanden) {
        if (bereit && genannt != null && (vorhanden || !da(genannt))) {
            vormerken(genannt, von, von != null ? UMBENANNT : leer || !da(genannt) ? NEU : WEITER);
        }
    }

    private static void vormerken(Object genannt, Object von, char art) {
        if (!bereit || genannt == null) {
            return;
        }
        Faden faden = FADEN.get();
        if (faden.arbeitet) {
            return;
        }
        faden.schreibt = null;
        faden.arbeitet = true;
        try {
            String pfad = absolut(genannt);
            wechselnd.merken(System::getProperty, n -> System.getenv().get(n));
            if (temporaer(pfad) || unter(pfad, ablage.toString())) {
                return;
            }
            faden.schreibt = new String[] {wirklich(pfad), String.valueOf(art), von == null ? "-" : wirklich(absolut(von))};
        } catch (RuntimeException e) {
            eigenerFehler("Datei", e);
        } finally {
            faden.arbeitet = false;
        }
    }

    /** Nach der Stelle: Erst wenn sie gelang, hat der Faden geschrieben. */
    public static void gelungen(boolean ja) {
        if (!bereit) {
            return;
        }
        Faden faden = FADEN.get();
        String[] offen = faden.schreibt;
        if (faden.arbeitet || offen == null) {
            return;
        }
        faden.schreibt = null;
        if (!ja) {
            return;
        }
        faden.arbeitet = true;
        try {
            long zeit = System.nanoTime();
            char art = offen[1].charAt(0);
            geschrieben(offen[0], new Schreiben(Set.of(ziele(faden)), zeit, art, offen[2], erkennung(offen[0])));
            if (art == UMBENANNT) {
                geschrieben(offen[2], new Schreiben(Set.of(ziele(faden)), zeit, GELOESCHT, "-", "-"));
            }
        } catch (RuntimeException e) {
            eigenerFehler("Datei", e);
        } finally {
            faden.arbeitet = false;
        }
    }

    private static void geschrieben(String ort, Schreiben neu) {
        merken(GESCHRIEBEN, ort, neu);
        if (kinddatei != null) {
            kinddatei.zeile(String.join("\t", "w", ort, "" + neu.zeit(), "" + neu.art(), neu.von(), neu.datei()));
        }
    }

    /** Der Pfad mit aufgelösten Verweisen in den Ordnern davor; derselbe Eintrag hat damit einen Namen. */
    private static String wirklich(String pfad) {
        Path alles = Path.of(pfad);
        Path ordner = alles.getParent();
        try {
            return ordner == null ? pfad : ordner.toRealPath().resolve(alles.getFileName()).toString();
        } catch (IOException e) {
            return pfad;
        }
    }

    /** Gerät und Nummer der Datei, auf die der Pfad führt; eine andere Datei oder ein Verweis auf sie hat andere. */
    private static String erkennung(String pfad) {
        try {
            return String.valueOf(Files.readAttributes(Path.of(pfad), java.nio.file.attribute.BasicFileAttributes.class).fileKey());
        } catch (IOException e) {
            return "-";
        }
    }

    private static void merken(Map<String, List<Schreiben>> wohin, String pfad, Schreiben neu) {
        wohin.computeIfAbsent(pfad, p -> new java.util.concurrent.CopyOnWriteArrayList<>()).add(neu);
    }

    /**
     * Hält fest, wie jede Datei dasteht, die allein einmalige Arbeit schrieb: vor und nach dieser Arbeit und beim
     * Wechsel der Testklasse. Steht sie anders da als bei der vorigen Prüfung und sah die Sonde seither kein Schreiben
     * in sie, auch unter keinem anderen Namen, oder startete eine Testklasse seither ein Programm, schrieb
     * {@link #UNGESEHEN}. Ihr Inhalt zählt dann für jede Testklasse, die sie danach liest. Einen Verweis auf sie
     * anzulegen ist kein Schreiben.
     */
    private static void einmaligePruefen() {
        Faden faden = FADEN.get();
        boolean davor = faden.arbeitet;
        faden.arbeitet = true;
        synchronized (SPERRE) {
            long jetzt = System.nanoTime();
            GESCHRIEBEN.forEach((pfad, liste) -> {
                if (liste.stream().anyMatch(s -> !s.wer().equals(Set.of(EINMALIG)))) {
                    return;
                }
                String da = stand(pfad);
                String vorher = EINMALIGE.put(pfad, da);
                if (da.equals(vorher)) {
                    return;
                }
                String datei = erkennung(pfad);
                long zuletzt = GESCHRIEBEN.values().stream().flatMap(List::stream)
                    .filter(s -> liste.contains(s) || s.art() != VERWEIS && !datei.equals("-") && s.datei().equals(datei))
                    .mapToLong(Schreiben::zeit).max().orElseThrow();
                if (zuletzt < geprueft || PROGRAMMSTARTS.stream().anyMatch(z -> z >= geprueft)) {
                    merken(GESCHRIEBEN, pfad, new Schreiben(Set.of(UNGESEHEN), Math.max(geprueft, zuletzt + 1),
                        WEITER, "-", datei));
                }
            });
            geprueft = jetzt;
        }
        faden.arbeitet = davor;
    }

    private static String stand(String pfad) {
        try {
            var art = Files.readAttributes(Path.of(pfad), java.nio.file.attribute.BasicFileAttributes.class);
            return !art.isRegularFile() ? "keine Datei" : art.lastModifiedTime() + " " + art.fileKey() + " "
                + geheim(Files.readAllBytes(Path.of(pfad)));
        } catch (IOException e) {
            return "-";
        }
    }

    private static String absolut(Object genannt) {
        String pfad = genannt.toString();
        pfad = pfad.startsWith("/") ? pfad : arbeit + "/" + pfad;
        if (pfad.contains("/.") || pfad.contains("//")) {
            pfad = Path.of(pfad).normalize().toString();
        }
        return ohneEnde(pfad);
    }

    private static void oeffnen(Object genannt, boolean archiv) {
        if (!bereit || genannt == null) {
            return;
        }
        Faden faden = FADEN.get();
        if (faden.arbeitet) {
            return;
        }
        faden.arbeitet = true;
        try {
            dateiEinordnen(absolut(genannt), faden, archiv);
        } catch (RuntimeException e) {
            eigenerFehler("Datei", e);
        } finally {
            faden.arbeitet = false;
        }
    }

    /**
     * Jeder Ausgang ohne Eintrag steht mit seinem Grund in der Tabelle „Nicht gezählt“ des Plans. {@code archiv}: Das JDK
     * liest die Datei als Archiv; dann zählen seine Einträge statt ihrer Bytes.
     */
    private static void dateiEinordnen(String pfad, Faden faden, boolean archiv) {
        for (String eintrag : klassenpfad) {
            if (eintrag.isEmpty() || !unter(pfad, eintrag)) {
                continue;
            }
            // Was ein Klassenlader von hier liest, steht schon als Klasse, Ressource oder Archiv da.
            if (amLader()) {
                return;
            }
            String name = pfad.length() > eintrag.length() ? pfad.substring(eintrag.length() + 1)
                : Files.isDirectory(Path.of(pfad)) ? "/" : archiv(eintrag);
            for (Abschnitt ziel : leseziele(faden)) {
                eintragen(ziel.ressourcen, "r", name);
            }
            return;
        }
        if (eigenes(pfad)) {
            return;
        }
        wechselnd.merken(System::getProperty, n -> System.getenv().get(n));
        if (temporaer(pfad)) {
            return;
        }
        boolean archivlader = aufStapel(new String[] {ARCHIVLADER});
        Abschnitt[] ziele = archivlader ? new Abschnitt[] {EINMALIG} : leseziele(faden);
        String art = archiv || aufStapel(new String[] {ARCHIVLADER, ARCHIVADRESSE}) ? "Archiv" : "Datei";
        if (kinddatei != null && KINDPFAD.stream().anyMatch(e -> unter(pfad, e))) {
            // Der Klassenpfad einer weiteren JVM steht in keinem Stand; die Klassen der Projekte zählen je Methode.
            if (!pfad.endsWith(".class") || !pfad.contains(PROJEKTPFAD)) {
                aussen(art.equals("Archiv") ? "Klassenpfad" : art, pfad, ziele);
            }
            return;
        }
        if (!unter(pfad, wurzel) || wechselnd.imVerzeichnis(pfad)) {
            aussen(art, pfad, ziele);
            return;
        }
        String name = pfad.length() == wurzel.length() ? "." : pfad.substring(wurzel.length() + 1);
        if (name.startsWith(".cache-gradle/")) {
            if (unveraenderlich(pfad) || !projektAufStapel() && (!faedenZaehlen || beginnt(aufruferklasse(), TESTLAUF))) {
                return;
            }
        }
        if (art.equals("Archiv") || ("/" + name).contains("/build/")) {
            aussen(art.equals("Archiv") ? art : "Bau", pfad, ziele);
            return;
        }
        for (Abschnitt ziel : ziele) {
            eintragen(ziel.dateien, "d", name);
        }
    }

    /**
     * {@code art}: {@code Datei}, {@code Programm}, {@code Archiv}, {@code Klassenpfad} einer weiteren JVM oder
     * {@code Bau} für eine Datei unter {@code build/}. Die Angabe nennt Art, Pfad, Inhalt und wie oft diese JVM den Pfad
     * bis dahin schrieb; ob sie zählt, entscheidet {@link #aussen(Set, String, long, Abschnitt)}.
     */
    private static void aussen(String art, String pfad, Abschnitt[] ziele) {
        String wirklich = wirklich(pfad);
        int geschrieben = GESCHRIEBEN.getOrDefault(wirklich, List.of()).size();
        long zeit = System.nanoTime();
        String angabe = art + "\t" + pfad + "\t" + jetzt(art, pfad, geschrieben) + "\t" + geschrieben
            + "\t" + erkennung(pfad) + "\t" + wirklich;
        for (Abschnitt ziel : ziele) {
            if (ziel.aussen.putIfAbsent(angabe, zeit) == null && kinddatei != null) {
                kinddatei.zeile("a\t" + angabe + "\t" + zeit);
            }
        }
    }

    /** Die Prüfsumme des Inhalts; bei einem Verzeichnis seine Namen, denn woher sie kommen, steht erst am Ende fest. */
    private static String jetzt(String art, String pfad, int geschrieben) {
        Path datei = Path.of(pfad);
        if (FRAGEN.contains(art)) {
            return geheim("Datei " + einzeilig(pfad), antwort(art, datei));
        }
        try {
            if (Files.isDirectory(datei)) {
                try (Stream<Path> namen = Files.list(datei)) {
                    // Davor der wirkliche Ordner, in dem die Namen stehen; ein Name enthält keinen Schrägstrich.
                    return LISTE + datei.toRealPath().toString().replace('/', '\\') + "/"
                        + String.join("/", namen.map(p -> p.getFileName().toString()).sorted().toList());
                }
            }
            if (!Files.isRegularFile(datei)) {
                return "-";
            }
            String zustand = art + pfad + "\t" + geschrieben + "\t" + Files.getLastModifiedTime(datei) + "\t" + Files.size(datei);
            String bekannt = AUSSEN.get(zustand);
            if (bekannt == null) {
                bekannt = switch (art) {
                    case "Archiv" -> archivinhalt(pfad, false);
                    case "Klassenpfad" -> archivinhalt(pfad, true);
                    default -> inhalt(pfad);
                };
                AUSSEN.put(zustand, bekannt);
            }
            return bekannt;
        } catch (IOException e) {
            return "-";
        }
    }

    private static String antwort(String art, Path datei) {
        try {
            if (art.equals(ORT)) {
                return datei.toRealPath().toString();
            }
            String verweis = Files.isSymbolicLink(datei) ? "Verweis auf " + Files.readSymbolicLink(datei) + "\n" : "";
            return verweis + (Files.isDirectory(datei) ? "Verzeichnis" : !Files.exists(datei) ? "fehlt"
                : (Files.isExecutable(datei) ? "ausführbare Datei" : "Datei")
                    + (art.equals(GROESSE) ? " " + Files.size(datei) : ""));
        } catch (IOException e) {
            return "fehlt";
        }
    }

    /**
     * Ob feststeht, dass allein {@code leser} und einmalige Arbeit bestimmt haben, was zu dieser Zeit unter dem Pfad
     * stand: Der Inhalt folgt dann aus Eingängen, die für ihn schon zählen. Kommt bei einem Schreiben ein anderer
     * Abschnitt in Frage, ist es falsch, ebenso ohne bekannten Erzeuger, bei einer anderen {@code datei} als der
     * zuletzt geschriebenen und in einer Initialisierung, deren Code allein für die Benutzer ihrer Klasse zählt.
     * {@code ort} ist der {@linkplain #wirklich wirkliche} Pfad, {@code datei} ist null, wenn er da war und allein der
     * Name feststeht. Mit {@code inhalt} zählt auch, wer unter einem anderen Namen hineinschrieb.
     */
    private static boolean selbst(String ort, Abschnitt leser, long zeit, String datei, boolean inhalt) {
        List<Schreiben> bisher = geschriebenAlle.getOrDefault(ort, List.of()).stream().filter(s -> s.zeit() < zeit)
            .sorted(java.util.Comparator.comparingLong(Schreiben::zeit).reversed()).toList();
        if (bisher.isEmpty()
            || (datei == null ? bisher.get(0).art() == GELOESCHT : !bisher.get(0).datei().equals(datei))) {
            return false;
        }
        for (Schreiben s : bisher) {
            if (fremd(s, leser)) {
                return false;
            }
            if (s.art() != WEITER) {
                return switch (s.art()) {
                    case UMBENANNT -> selbst(s.von(), leser, s.zeit(), null, inhalt);
                    case VERWEIS -> !inhalt;
                    default -> true;
                } && !(inhalt && fremdesDazwischen(JE_DATEI.get(datei), leser, s.zeit(), zeit));
            }
        }
        return false;
    }

    private static boolean fremd(Schreiben s, Abschnitt leser) {
        return !s.wer().stream().allMatch(w -> w == EINMALIG || w == leser && w != INIT);
    }

    private static boolean fremdesDazwischen(List<Schreiben> alle, Abschnitt leser, long von, long bis) {
        return alle != null && alle.stream().anyMatch(s -> s.zeit() > von && s.zeit() < bis && fremd(s, leser));
    }

    /** Ob in einem aufgelisteten Verzeichnis ein Name fehlt, den es ohne einen anderen Abschnitt womöglich gäbe. */
    private static boolean fehltDurchAndere(String ordner, Set<String> da, Abschnitt leser, long zeit) {
        String anfang = ordner.equals("/") ? "/" : ordner + "/";
        return geschriebenAlle.subMap(anfang, anfang + Character.MAX_VALUE).entrySet().stream().anyMatch(e -> {
            String name = e.getKey().substring(anfang.length());
            return name.indexOf('/') < 0 && !da.contains(name) && e.getValue().stream().anyMatch(s -> s.zeit() < zeit)
                && !selbst(e.getKey(), leser, zeit, "-", false);
        });
    }

    /**
     * Was diese und alle weiteren JVMs schrieben. Eine weitere zählt zu den Abschnitten, die sie gestartet haben, und zu
     * dem, der lief, als sie schrieb: Er kann sie beauftragt haben.
     */
    private static TreeMap<String, List<Schreiben>> alleSchreiben() {
        TreeMap<String, List<Schreiben>> alle = new TreeMap<>();
        GESCHRIEBEN.forEach((pfad, liste) -> alle.put(pfad, new ArrayList<>(liste)));
        Map<String, Set<Abschnitt>> jeKind = new TreeMap<>();
        List<Abschnitt> abschnitte = new ArrayList<>(List.of(EINMALIG, INIT));
        KLASSEN.values().forEach(k -> abschnitte.add(k.abschnitt()));
        abschnitte.forEach(a -> a.kinder.forEach(k -> jeKind.computeIfAbsent(k, x -> new java.util.HashSet<>()).add(a)));
        jeKind.forEach((kind, wer) -> kindSchreiben(alle, Path.of(kind), wer));
        // Wie eine Datei einer weiteren JVM dastand, ist nicht bekannt; jedes spätere Programm kann sie geändert haben.
        alle.forEach((pfad, liste) -> {
            if (!GESCHRIEBEN.containsKey(pfad)) {
                List<Long> starts = PROGRAMMSTARTS.stream().filter(z -> z > liste.get(0).zeit()).toList();
                starts.forEach(z -> liste.add(new Schreiben(Set.of(UNGESEHEN), z, WEITER, "-",
                    liste.get(0).datei())));
            }
        });
        return alle;
    }

    private static void kindSchreiben(Map<String, List<Schreiben>> alle, Path datei, Set<Abschnitt> wer) {
        List<String> inhalt = Kinddatei.lesen(datei);
        for (String zeile : inhalt == null ? List.<String>of() : inhalt) {
            String[] feld = zeile.split("\t", -1);
            if (feld[0].equals("w")) {
                long zeit = Long.parseLong(feld[2]);
                Set<Abschnitt> beteiligt = new java.util.HashSet<>(wer);
                Map.Entry<Long, Abschnitt> damals = VERLAUF.floorEntry(zeit);
                beteiligt.add(damals == null ? EINMALIG : damals.getValue());
                merken(alle, feld[1], new Schreiben(beteiligt, zeit, feld[3].charAt(0), feld[4], feld[5]));
            } else if (feld[0].equals("k")) {
                kindSchreiben(alle, Path.of(feld[1]), wer);
            }
        }
    }

    private static boolean amLader() {
        return aufStapel(LADER);
    }

    private static boolean aufStapel(String[] anfaenge) {
        return StackWalker.getInstance().walk(rahmen -> rahmen.anyMatch(r -> beginnt(r.getClassName(), anfaenge)));
    }

    /** Der Ordner der JVM für temporäre Dateien; liegt der Arbeitsbaum darin, gehört er nicht dazu. */
    private static boolean temporaer(String pfad) {
        return unter(pfad, temporaer) && !wechselnd.imVerzeichnis(pfad) && !(unter(wurzel, temporaer) && unter(pfad, wurzel));
    }

    /** Der Name, unter dem der Stand den Inhalt eines ganzen Archivs führt. */
    private static String archiv(String eintrag) {
        boolean eigen = unter(eintrag, wurzel) && !unter(eintrag, wurzel + "/.cache-gradle");
        return "(Archiv) " + (eigen ? eintrag.substring(wurzel.length() + 1)
            : eintrag.substring(eintrag.lastIndexOf('/') + 1).replaceFirst("-\\d[^/]*\\.jar$", ""));
    }

    public static void umgebung(String name) {
        if (!bereit || name == null) {
            return;
        }
        Faden faden = FADEN.get();
        if (faden.arbeitet || !GELESENE_UMGEBUNG.add(name) || kinddatei == null) {
            return;
        }
        faden.arbeitet = true;
        try {
            kinddatei.zeile("u\t" + name + "\t" + geheim(name, System.getenv().get(name)));
        } finally {
            faden.arbeitet = false;
        }
    }

    /** {@code System.getenv()}: Außer bei {@link #UMGEBUNG_LESER} ist nicht bestimmbar, was der Aufrufer ansieht. */
    public static void ganzeUmgebung() {
        if (!bereit || ganzeUmgebung || FADEN.get().arbeitet) {
            return;
        }
        String aufrufer = aufruferklasse();
        if (!projektAufStapel() && (!faedenZaehlen || beginnt(aufrufer, TESTLAUF))) {
            return;
        }
        List<String> bekannt = UMGEBUNG_LESER.get(aufrufer);
        if (bekannt != null) {
            bekannt.forEach(Sonde::umgebung);
            return;
        }
        ganzeUmgebung = true;
        if (kinddatei != null) {
            kinddatei.zeile("U");
            System.getenv().keySet().stream().filter(n -> !UMGEBUNG_LAUF.matcher(n).matches()).forEach(Sonde::umgebung);
        }
    }

    /** Prüfsumme eines Werts mit dem Schlüssel der Ablage; {@code -} ohne Wert. */
    private static String geheim(String name, String wert) {
        return wert == null ? "-" : geheim(einzeilig(name, wert).getBytes(StandardCharsets.UTF_8));
    }

    private static String geheim(String wert) {
        return geheim("", wert);
    }

    private static String geheim(byte[] wert) {
        synchronized (pruefung) {
            return HexFormat.of().formatHex(pruefung.doFinal(wert));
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
            if (kinddatei == null && !Set.of(ziele(faden)).equals(Set.of(EINMALIG))) {
                synchronized (SPERRE) {
                    PROGRAMMSTARTS.add(System.nanoTime());
                }
            }
            String programm = argumente.get(0).substring(argumente.get(0).lastIndexOf('/') + 1);
            if (programm.equals("java")) {
                List<String> neu = new ArrayList<>();
                neu.add(argumente.get(0));
                neu.addAll(kind(faden));
                neu.addAll(argumente.subList(1, argumente.size()));
                faden.startet = aufruf;
                faden.argumente = argumente;
                aufruf.command(neu);
            } else {
                programm(argumente.get(0), aufruf.directory(), faden);
                if ((programm.equals("docker") || programm.equals("psql")) && ziele(faden)[0] == EINMALIG) {
                    String zeile = aufrufer() + "\t" + aufruf(argumente);
                    if (EINRICHTUNG.add(zeile) && kinddatei != null) {
                        kinddatei.zeile("e\t" + zeile);
                    }
                }
            }
        } catch (RuntimeException e) {
            eigenerFehler("Prozess " + argumente.get(0), e);
        } finally {
            faden.arbeitet = false;
        }
    }

    /** Ein fremdes Programm zählt mit dem Inhalt seiner Datei, ein Skript des Arbeitsbaums als Datei. */
    private static void programm(String genannt, java.io.File ordner, Faden faden) {
        Path datei = null;
        if (genannt.contains("/")) {
            datei = (ordner == null ? Path.of(arbeit) : ordner.toPath().toAbsolutePath()).resolve(genannt).normalize();
        } else {
            for (String teil : System.getenv().getOrDefault("PATH", "").split(java.io.File.pathSeparator)) {
                if (datei == null && !teil.isEmpty() && Files.isExecutable(Path.of(teil, genannt))) {
                    datei = Path.of(teil, genannt);
                }
            }
        }
        String pfad = datei == null ? genannt : datei.toString();
        if (datei != null && unter(pfad, wurzel)) {
            dateiEinordnen(pfad, faden, false);
        } else if (!temporaer(pfad)) {
            aussen("Programm", pfad, leseziele(faden));
        }
    }

    /**
     * Ein Argument eines Aufrufs oder der JVM ohne Werte, die ein Geheimnis sein können: Hinter einem Gleichheitszeichen
     * und anstelle eines Texts, der kein Name, Pfad oder keine Zahl ist, steht die Prüfsumme.
     */
    private static String argument(String roh) {
        var zuweisung = ZUWEISUNG.matcher(roh);
        String text = zuweisung.matches()
            ? einzeilig(zuweisung.group(1)) + "=" + einzeilig(zuweisung.group(1).replaceFirst("^-+", ""), zuweisung.group(2))
            : einzeilig(roh);
        if (LESBAR.matcher(text).matches() && System.getenv().entrySet().stream().noneMatch(e -> e.getValue().equals(roh)
            && roh.length() >= KURZER_WERT && (UMGEBUNG.matcher(e.getKey()).matches()
            || GELESENE_UMGEBUNG.contains(e.getKey())))) {
            return text;
        }
        var teile = ZUWEISUNG.matcher(text);
        return teile.matches() ? teile.group(1) + "=" + kurz(teile.group(2)) : kurz(text);
    }

    /** Hinter einer Option, deren Name ein Geheimnis benennt, steht das nächste Wort als Prüfsumme. */
    private static String aufruf(List<String> argumente) {
        List<String> teile = new ArrayList<>();
        String vorher = "";
        for (String argument : argumente) {
            boolean geheim = vorher.startsWith("-") && !vorher.contains("=") && Wechselnd.geheim(vorher);
            teile.add(geheim ? kurz(argument) : argument(argument));
            vorher = argument;
        }
        return String.join(" ", teile);
    }

    private static String kurz(String wert) {
        return "#" + geheim(wert.getBytes(StandardCharsets.UTF_8)).substring(0, KURZE_SUMME);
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
        for (Abschnitt ziel : leseziele(faden)) {
            eintragen((ziel == INIT ? EINMALIG : ziel).kinder, "k", datei.toString());
        }
        Properties eigene = new Properties();
        eigene.putAll(konfiguration);
        eigene.setProperty("ablage", ablage.toString());
        eigene.setProperty("kind", datei.toString());
        wechselnd.merken(System::getProperty, n -> System.getenv().get(n));
        eigene.putAll(wechselnd.weitergeben());
        Path ziel = ablage.resolve(vorsatz + nummer + ".konfiguration");
        try {
            // Sie nennt Werte der Regeln wert und verzeichnis lesbar.
            Files.createFile(ziel, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
            try (var aus = Files.newBufferedWriter(ziel)) {
                eigene.store(aus, null);
            }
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
                einmaligePruefen();
                geschriebenAlle = alleSchreiben();
                JE_DATEI.clear();
                geschriebenAlle.values().forEach(liste -> liste.forEach(s -> merken(JE_DATEI, s.datei(), s)));
                VON_JUNIT.stream().filter(n -> !GELADEN.contains(n))
                    .forEach(n -> allgemein(EINMALIG.namen, n, "von JUnit vergeblich gesucht"));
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
        // Kopplung: Für Aufzeichnung.inhalt zählt ein Fund mit suche für sich nicht, mit jedem anderen Grund für alle.
        abschnitt.geladen.forEach(k -> zeilen.add("c\t" + k + suche(abschnitt, k)));
        abschnitt.namen.forEach(n -> zeilen.add("n\t" + n + "\t" + (GELADEN.contains(n) ? "gefunden" : "fehlt")
            + suche(abschnitt, n)));
        abschnitt.ressourcen.forEach(r -> zeilen.add("r\t" + r));
        abschnitt.dateien.forEach(d -> zeilen.add("d\t" + d));
        abschnitt.aussen.forEach((angabe, zeit) -> aussen(zeilen, angabe, zeit, abschnitt));
        for (String kind : abschnitt.kinder) {
            kind(zeilen, Path.of(kind), abschnitt);
        }
        List<String> ausgabe = new ArrayList<>();
        if (kopf != null) {
            ausgabe.add(kopf);
        }
        ausgabe.addAll(zeilen);
        datei(name, ausgabe);
    }

    private static String suche(Abschnitt abschnitt, String klasse) {
        if (abschnitt != EINMALIG) {
            return "";
        }
        return SUCHE.contains(klasse) && !BENANNT.contains(klasse) ? "\tsuche"
            : "\t" + ALLGEMEIN.getOrDefault(klasse, "vor den Testklassen");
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

    private static void kind(Set<String> zeilen, Path datei, Abschnitt abschnitt) {
        List<String> inhalt = Kinddatei.lesen(datei);
        zeilen.add("k\tjava\t" + (inhalt == null ? "fehlt" : "vollstaendig"));
        if (inhalt == null) {
            return;
        }
        for (String zeile : inhalt) {
            switch (zeile.charAt(0)) {
                case 'm' -> zeilen.add(zeile + "\t-");
                case 'n' -> zeilen.add(zeile + "\t" + (inhalt.contains("c" + zeile.substring(1)) ? "gefunden" : "fehlt"));
                case 'k' -> kind(zeilen, Path.of(zeile.substring(2)), abschnitt);
                case 'x' -> FEHLER.add(zeile.substring(2));
                case 'i' -> kotlinReflexion = true;
                case 'b' -> BIBLIOTHEKEN.add(zeile.substring(2));
                case 'a' -> {
                    int zeit = zeile.lastIndexOf('\t');
                    aussen(zeilen, zeile.substring(2, zeit), Long.parseLong(zeile.substring(zeit + 1)), abschnitt);
                }
                case 'w' -> {
                    // Steht in geschriebenAlle.
                }
                case 'e' -> EINRICHTUNG.add(zeile.substring(2));
                case 'v' -> weitere("Version", zeile.substring(2));
                case 'U' -> ganzeUmgebung = true;
                case 'u' -> {
                    String[] feld = zeile.split("\t", -1);
                    GELESENE_UMGEBUNG.add(feld[1]);
                    if (!geheim(feld[1], System.getenv().get(feld[1])).equals(feld[2])) {
                        weitere(feld[1], feld[2]);
                    }
                }
                case 'c', 'd', 'r' -> zeilen.add(zeile);
                default -> FEHLER.add("(Sonde)\tunbekannte Angabe einer weiteren JVM");
            }
        }
    }

    /**
     * Die Zeile einer gelesenen Datei; der Pfad steht darin ohne die wechselnden Werte. Was der Leser selbst erzeugt hat,
     * steht nicht da, auch nicht als Name in einem Verzeichnis. Eine Datei unter {@code build/}, die keine JVM dieses
     * Laufs schrieb, zählt wie jede des Arbeitsbaums mit ihrem Pfad.
     */
    private static void aussen(Set<String> zeilen, String angabe, long zeit, Abschnitt leser) {
        String[] feld = angabe.split("\t", -1);
        String pfad = feld[1];
        String inhalt = feld[2];
        String ort = feld[5];
        boolean selbst = selbst(ort, leser, zeit, feld[4], !FRAGEN.contains(feld[0]) || feld[0].equals(GROESSE));
        if (inhalt.startsWith(LISTE)) {
            String[] teile = inhalt.substring(LISTE.length()).split("/", -1);
            String ordner = teile[0].replace('\\', '/');
            Set<String> da = new TreeSet<>(List.of(teile).subList(1, teile.length));
            List<String> namen = da.stream().filter(n -> !n.isEmpty() && !selbst(ordner + "/" + n, leser, zeit, null, false))
                .toList();
            selbst &= namen.isEmpty() && !fehltDurchAndere(ordner, da, leser, zeit);
            inhalt = geheim("Datei " + einzeilig(pfad), String.join("\n", namen));
        }
        if (selbst) {
            return;
        }
        boolean bau = feld[0].equals("Bau");
        if (bau && geschriebenAlle.getOrDefault(ort, List.of()).stream().noneMatch(s -> s.zeit() < zeit)) {
            zeilen.add("d\t" + pfad.substring(wurzel.length() + 1));
        } else {
            zeilen.add("o\t" + (bau ? "Datei" : feld[0]) + " " + einzeilig(pfad) + "\t" + inhalt);
        }
    }

    private static void weitere(String name, String summe) {
        WEITERE.computeIfAbsent(name, n -> new TreeSet<>()).add(summe);
    }

    private static Collection<String> gemeinsam() {
        Set<String> zeilen = new TreeSet<>();
        zeilen.add("schluessel\t" + geheim("Kennung des Schlüssels"));
        for (String name : eigenschaften.stringPropertyNames()) {
            if (!EIGENSCHAFT_LAUF.matcher(name).matches()) {
                zeilen.add("JVM\tSystemeigenschaft " + name + "\t" + geheim(name, eigenschaften.getProperty(name)));
            }
        }
        Map<String, String> argumente = new TreeMap<>();
        for (String argument : argumente()) {
            // Eine Systemeigenschaft steht oben.
            if (!argument.startsWith("-D") && !argument.startsWith("-javaagent:" + agent + "=")) {
                int gleich = argument.indexOf('=');
                argumente.merge(gleich < 0 ? argument(argument) : einzeilig(argument.substring(0, gleich)),
                    gleich < 0 ? "gesetzt" : geheim(argument.substring(0, gleich), argument.substring(gleich + 1)), (a, b) -> a + "," + b);
            }
        }
        argumente.forEach((name, wert) -> zeilen.add("JVM\tArgument " + name + "\t" + wert));
        zeilen.add("JVM\tZeitzone des Rechners\t" + geheim(inhalt("/etc/localtime") + inhalt("/etc/timezone")));
        // Jede Variable steht da, auch eine nicht gelesene: Die Vorschau sieht damit, ob ein Wert neu ist oder fehlt.
        Map<String, String> umgebung = System.getenv();
        Set<String> namen = new TreeSet<>(umgebung.keySet());
        namen.addAll(GELESENE_UMGEBUNG);
        for (String name : namen) {
            String art = UMGEBUNG.matcher(name).matches() ? "muster" : GELESENE_UMGEBUNG.contains(name) ? "gelesen" : "frei";
            if (!UMGEBUNG_LAUF.matcher(name).matches() || art.equals("gelesen")) {
                zeilen.add("VARIABLE\t" + einzeilig(name) + "\t" + geheim(name, umgebung.get(name)) + "\t" + art);
            }
        }
        zeilen.add("umgebung\t" + (ganzeUmgebung ? "ganz" : "benannt"));
        WEITERE.forEach((name, werte) -> zeilen.add("UMGEBUNG\tweitere JVM " + name + "\t" + String.join(",", werte)));
        EINRICHTUNG.forEach(aufruf -> zeilen.add("EINRICHTUNG\t" + aufruf));
        for (String ort : BIBLIOTHEKEN) {
            // Ein Archiv außerhalb des Klassenpfads bringt Gradle oder ein Test mit; sein Inhalt zählt hier.
            zeilen.add("BIBLIOTHEK\t" + ort.substring(ort.lastIndexOf('/') + 1) + "\t"
                + (List.of(klassenpfad).contains(ort) ? "geladen" : einzeilig(ort) + " " + klassen(ort)));
        }
        zeilen.add("metadaten\t" + (kotlinReflexion ? "ja" : "nein"));
        FEHLER.forEach(f -> zeilen.add("fehler\t" + f));
        return zeilen;
    }

    /** Prüfsumme einer Datei, der Namen eines Verzeichnisses, oder {@code -} ohne beides. */
    private static String inhalt(String ort) {
        Path pfad = Path.of(ort);
        if (temporaer(ort)) {
            return "temporaer";
        }
        try {
            if (Files.isDirectory(pfad)) {
                try (Stream<Path> namen = Files.list(pfad)) {
                    return geheim("Datei " + einzeilig(ort),
                        String.join("\n", namen.map(p -> p.getFileName().toString()).sorted().toList()));
                }
            }
            if (!Files.isRegularFile(pfad)) {
                return "-";
            }
            // Jedes Byte steht für ein Zeichen; ohne Regel zur Datei bleibt der Inhalt, wie er ist.
            String text = new String(Files.readAllBytes(pfad), StandardCharsets.ISO_8859_1);
            return geheim(wechselnd.inhalt("Datei " + einzeilig(ort), text).getBytes(StandardCharsets.ISO_8859_1));
        } catch (IOException e) {
            return "-";
        }
    }

    /** Der Inhalt eines Archivs oder Verzeichnisses, aus dem Klassen kamen, ohne Zeiten und Reihenfolge darin. */
    private static String klassen(String ort) {
        if (temporaer(ort)) {
            return inhalt(ort);
        }
        if (!Files.isDirectory(Path.of(ort))) {
            return archivinhalt(ort, false);
        }
        try (Stream<Path> alle = Files.walk(Path.of(ort))) {
            StringBuilder text = new StringBuilder();
            for (Path datei : alle.filter(Files::isRegularFile).sorted().toList()) {
                text.append(Path.of(ort).relativize(datei)).append(geheim(Files.readAllBytes(datei))).append('\n');
            }
            return geheim(text.toString());
        } catch (IOException e) {
            return "-";
        }
    }

    /**
     * Gradle packt {@code gradle-worker.jar} je Cache neu; gleich ist daran allein der Inhalt der Einträge.
     * {@code ohneKlassen} lässt die Klassen der Projekte weg.
     */
    private static String archivinhalt(String ort, boolean ohneKlassen) {
        List<String> eintraege = new ArrayList<>();
        try (java.util.zip.ZipFile archiv = new java.util.zip.ZipFile(ort)) {
            for (var alle = archiv.entries(); alle.hasMoreElements();) {
                var eintrag = alle.nextElement();
                if (ohneKlassen && eintrag.getName().startsWith(PROJEKTPFAD) && eintrag.getName().endsWith(".class")) {
                    continue;
                }
                eintraege.add(eintrag.getName() + "\t" + geheim(archiv.getInputStream(eintrag).readAllBytes()));
            }
        } catch (IOException e) {
            return inhalt(ort);
        }
        java.util.Collections.sort(eintraege);
        return geheim(String.join("\n", eintraege));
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

    private static String genanntesJdk(String pfad) {
        try {
            return pfad != null && pfad.startsWith("/") && Path.of(pfad).toRealPath().equals(Path.of(javaHome).toRealPath())
                ? ohneEnde(pfad) : javaHome;
        } catch (IOException | java.nio.file.InvalidPathException e) {
            return javaHome;
        }
    }

    /** Der Wert ohne Laufkennung, Pfad und Port, in einer Zeile. */
    private static String einzeilig(String wert) {
        return einzeilig("", wert);
    }

    private static String einzeilig(String name, String wert) {
        wechselnd.merken(System::getProperty, n -> System.getenv().get(n));
        String ergebnis = wechselnd.anwenden(name, wert);
        ergebnis = ergebnis.replace(javaHome, "<jdk>").replace(javaHomeGenannt, "<jdk>").replace(wurzel, "<wurzel>");
        ergebnis = ergebnis.replaceAll("(?<![\\w.>-])" + Pattern.quote(temporaer) + "/[^/:\\s]+", "<tmp>");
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
