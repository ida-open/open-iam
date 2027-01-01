import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Prueft eine abgelegte Vorabversion gegen den Checkout, aus dem sie gebaut ist (SPEC-1015 Nr. 2 und Nr. 4).
 *
 * <p>Aufruf: {@code java Ablagepruefer.java pruefen <checkout> <verzeichnis der Version> <version> <ausgabe des Ablegens>}
 * schreibt je Abweichung eine Zeile {@code V-<n> <befund>} und endet dann mit Exit 1;
 * {@code java Ablagepruefer.java typen <verzeichnis der Version> <version>} schreibt ein Kotlin-Programm, das je
 * abgelegtem Modul einen oeffentlichen Typ aus dessen {@code -sources.jar} nennt.
 *
 * <p>Die erwarteten Module, Kanten und Versionen liest er aus Verzeichnissen und Build-Dateien, nicht aus Gradle.
 */
final class Ablagepruefer {
    private static final String GRUPPE = "io.github.pt9912.openiam";
    private static final String BOM = "blf-bom";
    private static final String ADRESSE = "https://github.com/ida-open/open-iam";
    private static final List<String> QUELLEN = List.of("kotlin", "java", "resources");
    private static final Pattern KANTE = Pattern.compile(
        "(?m)^\\s*(api|implementation|runtimeOnly)\\((?:project\\(\":([a-z0-9-]+)\"\\)|libs\\.([a-z0-9.]+))\\)");
    private static final Pattern TYP = Pattern.compile("(?m)^(?:(?:public|data|sealed|abstract|open|final|fun|enum|value) )*"
        + "(?:class|interface|object|record|enum) ([A-Z][A-Za-z0-9]*)");

    private final Path checkout;
    private final Path artefakte;
    private final String version;
    private final List<String> befunde = new ArrayList<>();

    private Ablagepruefer(Path checkout, Path ablage, String version) {
        this.checkout = checkout;
        this.artefakte = ablage.resolve(GRUPPE.replace('.', '/'));
        this.version = version;
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 3 && args[0].equals("typen")) {
            System.out.print(new Ablagepruefer(null, Path.of(args[1]), args[2]).typen());
            return;
        }
        if (args.length != 5 || !args[0].equals("pruefen")) {
            System.err.println("Aufruf: pruefen <checkout> <ablage> <version> <ausgabe> | typen <ablage> <version>");
            System.exit(2);
        }
        Ablagepruefer pruefer = new Ablagepruefer(Path.of(args[1]), Path.of(args[2]), args[3]);
        pruefer.pruefen(Files.readString(Path.of(args[4])));
        pruefer.befunde.forEach(System.out::println);
        if (!pruefer.befunde.isEmpty()) System.exit(1);
    }

    private void pruefen(String ausgabe) throws Exception {
        Map<String, Path> projekte = projekteMitQuellen();
        Set<String> erwartet = new TreeSet<>(projekte.keySet());
        if (erwartet.isEmpty()) throw new IllegalStateException("Kein Modul mit Hauptquellen unter " + checkout);
        Set<String> abgelegt = verzeichnisse(artefakte);
        Set<String> mitJar = new TreeSet<>();
        for (String name : abgelegt) {
            if (Files.exists(datei(name, ".jar"))) mitJar.add(name);
        }
        gleich("V-1", "Module mit JAR", erwartet, mitJar);
        Set<String> mitBom = new TreeSet<>(erwartet);
        mitBom.add(BOM);
        gleich("V-2", "abgelegte Artefakte", mitBom, abgelegt);
        pruefeBom(mitJar);
        for (String name : mitJar) {
            if (erwartet.contains(name)) pruefeModul(name, projekte.get(name));
        }
        Set<String> ohneQuelle = new TreeSet<>(matrix());
        ohneQuelle.removeAll(mitBom);
        List<String> genannt = ausgabe.lines().filter(zeile -> zeile.startsWith("Ohne Hauptquelle, nicht abgelegt: "))
            .map(zeile -> zeile.substring(zeile.indexOf(": ") + 2)).sorted().toList();
        gleich("V-18", "genannte Module ohne Hauptquelle", List.copyOf(ohneQuelle), genannt);
    }

    private void pruefeBom(Set<String> mitJar) throws Exception {
        if (!Files.exists(datei(BOM, ".pom"))) {
            befunde.add("V-3 das BOM fehlt");
            return;
        }
        Element projekt = pom(BOM).getDocumentElement();
        List<Element> eintraege = kinder(kind(kind(projekt, "dependencyManagement"), "dependencies"), "dependency");
        gleich("V-2", "Module im BOM ohne JAR", Set.of(),
            eintraege.stream().map(e -> text(e, "artifactId")).filter(n -> !mitJar.contains(n)).collect(Collectors.toSet()));
        gleich("V-3", "Eintraege des BOM", mitJar.stream().map(n -> GRUPPE + ":" + n + ":" + version).toList(),
            eintraege.stream().map(Ablagepruefer::koordinate).sorted().toList());
        gleich("V-3", "Packaging des BOM", "pom", text(projekt, "packaging"));
        gleich("V-3", "Koordinate des BOM", GRUPPE + ":" + BOM + ":" + version, koordinate(projekt));
        pruefeKopf(BOM, projekt);
        StringBuilder kommentare = new StringBuilder();
        for (Node n = pom(BOM).getFirstChild(); n != null && n.getNodeType() != Node.ELEMENT_NODE; n = n.getNextSibling()) {
            kommentare.append(n.getNodeValue());
        }
        if (!kommentare.toString().contains(lizenz())) befunde.add("V-8 " + BOM + ": Lizenztext vor dem Wurzelelement fehlt");
    }

    private void pruefeModul(String name, Path verzeichnis) throws Exception {
        Element projekt = pom(name).getDocumentElement();
        gleich("V-8", name + ": Koordinate", GRUPPE + ":" + name + ":" + version, koordinate(projekt));
        Set<String> kanten = new TreeSet<>();
        for (Element e : kinder(kind(projekt, "dependencies"), "dependency")) {
            kanten.add(text(e, "scope") + " " + koordinate(e));
        }
        gleich("V-8", name + ": Abhaengigkeiten", erwarteteKanten(verzeichnis), kanten);
        pruefeKopf(name, projekt);

        try (ZipFile jar = new ZipFile(datei(name, ".jar").toFile())) {
            gleich("V-9", name + ": META-INF/LICENSE", lizenz(), eintrag(jar, "META-INF/LICENSE"));
            Properties angabe = new Properties();
            String inhalt = eintrag(jar, "META-INF/open-iam/modules/" + name + ".properties");
            if (inhalt != null) angabe.load(new java.io.StringReader(inhalt));
            gleich("V-9", name + ": Versionsangabe", Map.of("part", "BLF", "version", version), angabe);
        }
        pruefeQuellen(name, verzeichnis);
        pruefeMetadaten(name);
    }

    private void pruefeKopf(String name, Element projekt) throws Exception {
        List<String> lizenzen = kinder(kind(projekt, "licenses"), "license").stream()
            .map(e -> text(e, "name") + " " + text(e, "url")).toList();
        gleich("V-8", name + ": Lizenz", List.of("MIT https://opensource.org/license/mit"), lizenzen);
        gleich("V-15", name + ": url", ADRESSE, text(projekt, "url"));
        gleich("V-15", name + ": scm/url", ADRESSE, text(kind(projekt, "scm"), "url"));
        if (Files.readString(datei(name, ".pom")).contains("0-vertrag")) befunde.add("V-8 " + name + ": nennt 0-vertrag");
    }

    private void pruefeQuellen(String name, Path verzeichnis) throws IOException {
        Path archiv = datei(name, "-sources.jar");
        if (!Files.exists(archiv)) {
            befunde.add("V-14 " + name + ": -sources.jar fehlt");
            return;
        }
        try (ZipFile jar = new ZipFile(archiv.toFile())) {
            gleich("V-14", name + ": META-INF/LICENSE", lizenz(), eintrag(jar, "META-INF/LICENSE"));
            for (String art : QUELLEN) {
                Path wurzel = verzeichnis.resolve("src/main/" + art);
                for (Path quelle : dateien(wurzel)) {
                    String pfad = wurzel.relativize(quelle).toString().replace('\\', '/');
                    if (!Files.readString(quelle).equals(eintrag(jar, pfad))) {
                        befunde.add("V-14 " + name + ": Quelle fehlt oder weicht ab: " + pfad);
                    }
                }
            }
        }
    }

    private void pruefeMetadaten(String name) throws IOException {
        Path metadaten = datei(name, ".module");
        if (!Files.exists(metadaten)) {
            befunde.add("V-16 " + name + ": .module fehlt");
            return;
        }
        String inhalt = Files.readString(metadaten).replaceAll("\\s+", "");
        String komponente = "\"component\":{\"group\":\"" + GRUPPE + "\",\"module\":\"" + name + "\",\"version\":\"" + version + "\"";
        if (!inhalt.contains(komponente)) befunde.add("V-16 " + name + ": Koordinaten der .module weichen ab");
        for (String nutzung : List.of("java-api", "java-runtime")) {
            Pattern variante = Pattern.compile("\"org\\.gradle\\.libraryelements\":\"jar\",\"org\\.gradle\\.usage\":\"" + nutzung + "\"");
            if (!variante.matcher(inhalt).find()) befunde.add("V-16 " + name + ": Variante " + nutzung + " fehlt");
        }
        if (!Files.readString(datei(name, ".pom")).contains("do_not_remove: published-with-gradle-metadata")) {
            befunde.add("V-16 " + name + ": Verweis des POM auf die .module fehlt");
        }
    }

    /** Je Modul unter blf/ mit mindestens einer Datei im Hauptquellsatz sein Verzeichnis. */
    private Map<String, Path> projekteMitQuellen() throws IOException {
        Map<String, Path> projekte = new TreeMap<>();
        for (Path build : dateien(checkout.resolve("blf"))) {
            if (!build.getFileName().toString().equals("build.gradle.kts")) continue;
            Path verzeichnis = build.getParent();
            for (String art : QUELLEN) {
                if (!dateien(verzeichnis.resolve("src/main/" + art)).isEmpty()) {
                    projekte.put(verzeichnis.getFileName().toString(), verzeichnis);
                }
            }
        }
        return projekte;
    }

    /** Projektkanten und Fremdkoordinaten der Build-Datei in der Form des POM, dazu die Kotlin-Standardbibliothek. */
    private Set<String> erwarteteKanten(Path verzeichnis) throws IOException {
        String katalog = Files.readString(checkout.resolve("gradle/libs.versions.toml"));
        Set<String> kanten = new TreeSet<>();
        kanten.add("compile org.jetbrains.kotlin:kotlin-stdlib:" + treffer(katalog, "(?m)^kotlin = \"([^\"]+)\"", 1));
        var kante = KANTE.matcher(Files.readString(verzeichnis.resolve("build.gradle.kts")));
        while (kante.find()) {
            String bereich = kante.group(1).equals("api") ? "compile " : "runtime ";
            if (kante.group(2) != null) {
                kanten.add(bereich + GRUPPE + ":" + kante.group(2) + ":" + version);
            } else {
                String name = Pattern.quote(kante.group(3).replace('.', '-'));
                String zeile = "(?m)^" + name + " = \\{ module = \"([^\"]+)\", version\\.ref = \"([^\"]+)\" }";
                String stand = treffer(katalog, "(?m)^" + Pattern.quote(treffer(katalog, zeile, 2)) + " = \"([^\"]+)\"", 1);
                kanten.add(bereich + treffer(katalog, zeile, 1) + ":" + stand);
            }
        }
        return kanten;
    }

    private Set<String> matrix() throws IOException {
        String spec = Files.readString(checkout.resolve("spec/specification.md"));
        int anfang = spec.indexOf("\n### SPEC-107 ");
        String abschnitt = spec.substring(anfang, spec.indexOf("\n### ", anfang + 1));
        return Pattern.compile("(?m)^\\| `(blf-[a-z0-9-]+)` \\|").matcher(abschnitt).results()
            .map(m -> m.group(1)).collect(Collectors.toCollection(TreeSet::new));
    }

    private String typen() throws IOException {
        StringBuilder programm = new StringBuilder("fun main() {\n");
        for (String name : verzeichnisse(artefakte)) {
            if (name.equals(BOM)) continue;
            programm.append("    println(\"").append(name).append(" \" + ").append(oeffentlicherTyp(name))
                .append("::class.java.name)\n");
        }
        return programm.append("}\n").toString();
    }

    private String oeffentlicherTyp(String name) throws IOException {
        try (ZipFile jar = new ZipFile(datei(name, "-sources.jar").toFile())) {
            for (String pfad : jar.stream().map(e -> e.getName()).filter(n -> n.matches(".*\\.(kt|java)")).sorted().toList()) {
                String quelle = eintrag(jar, pfad);
                var paket = Pattern.compile("(?m)^package ([a-z0-9.]+)").matcher(quelle);
                var typ = TYP.matcher(quelle);
                // Java nennt einen Typ ohne public nicht nach aussen.
                while (paket.find(0) && typ.find()) {
                    if (pfad.endsWith(".kt") || typ.group().startsWith("public ")) return paket.group(1) + "." + typ.group(1);
                }
            }
        }
        throw new IllegalStateException(name + ": kein oeffentlicher Typ in den Quellen");
    }

    private <T> void gleich(String zelle, String gegenstand, T erwartet, T vorgefunden) {
        if (erwartet.equals(vorgefunden)) return;
        befunde.add((zelle + " " + gegenstand + ": erwartet " + erwartet + ", vorgefunden " + vorgefunden).replace('\n', ' '));
    }

    private Path datei(String name, String endung) {
        return artefakte.resolve(name).resolve(version).resolve(name + "-" + version + endung);
    }

    private String lizenz() throws IOException {
        return Files.readString(checkout.resolve("LICENSE"));
    }

    private Document pom(String name) throws Exception {
        DocumentBuilderFactory fabrik = DocumentBuilderFactory.newInstance();
        fabrik.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return fabrik.newDocumentBuilder().parse(datei(name, ".pom").toFile());
    }

    private static String koordinate(Element e) {
        return text(e, "groupId") + ":" + text(e, "artifactId") + ":" + text(e, "version");
    }

    private static List<Element> kinder(Element eltern, String name) {
        List<Element> kinder = new ArrayList<>();
        for (Node n = eltern == null ? null : eltern.getFirstChild(); n != null; n = n.getNextSibling()) {
            if (n instanceof Element e && e.getTagName().equals(name)) kinder.add(e);
        }
        return kinder;
    }

    private static Element kind(Element eltern, String name) {
        return kinder(eltern, name).stream().findFirst().orElse(null);
    }

    private static String text(Element eltern, String name) {
        Element kind = kind(eltern, name);
        return kind == null ? "-" : kind.getTextContent().strip();
    }

    private static String eintrag(ZipFile jar, String name) throws IOException {
        var eintrag = jar.getEntry(name);
        return eintrag == null ? null : new String(jar.getInputStream(eintrag).readAllBytes(), StandardCharsets.UTF_8);
    }

    private static String treffer(String text, String muster, int gruppe) {
        var treffer = Pattern.compile(muster).matcher(text);
        if (!treffer.find()) throw new IllegalStateException("Kein Treffer: " + muster);
        return treffer.group(gruppe);
    }

    private static Set<String> verzeichnisse(Path ort) throws IOException {
        try (Stream<Path> inhalt = Files.list(ort)) {
            return inhalt.filter(Files::isDirectory).map(p -> p.getFileName().toString())
                .collect(Collectors.toCollection(TreeSet::new));
        }
    }

    private static List<Path> dateien(Path ort) throws IOException {
        if (!Files.exists(ort)) return List.of();
        try (Stream<Path> inhalt = Files.walk(ort)) {
            return inhalt.filter(Files::isRegularFile).toList();
        }
    }
}
