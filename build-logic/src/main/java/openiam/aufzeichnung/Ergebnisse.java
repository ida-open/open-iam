package openiam.aufzeichnung;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Die Fälle eines Laufs aus den JUnit-Berichten des Builds, unabhängig von der Aufzeichnung. Eine innere Testklasse
 * zählt zu der Testklasse, in der sie lief.
 */
final class Ergebnisse {
    /** Testklasse, dann Fall, dann {@code PASS}, {@code FAIL} oder {@code SKIP}. */
    final Map<String, Map<String, String>> faelle = new TreeMap<>();
    /** Testklasse, dann Millisekunden. */
    final Map<String, Long> dauer = new TreeMap<>();
    private final Map<String, Path> woher = new TreeMap<>();

    static Ergebnisse lesen(List<Path> ordner, Collection<String> bekannt) throws IOException {
        Ergebnisse ergebnisse = new Ergebnisse();
        for (Path verzeichnis : ordner) {
            if (!Files.isDirectory(verzeichnis)) {
                continue;
            }
            try (Stream<Path> alle = Files.list(verzeichnis)) {
                for (Path datei : alle.filter(p -> p.getFileName().toString().matches("TEST-.*\\.xml")).sorted().toList()) {
                    try (InputStream ein = Files.newInputStream(datei)) {
                        ergebnisse.lesen(ein, bekannt, verzeichnis);
                    } catch (XMLStreamException e) {
                        throw new Befund("Bericht " + datei.getFileName() + " ist nicht lesbar");
                    }
                }
            }
        }
        return ergebnisse;
    }

    private void lesen(InputStream ein, Collection<String> bekannt, Path ordner) throws XMLStreamException {
        XMLInputFactory fabrik = XMLInputFactory.newFactory();
        fabrik.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        XMLStreamReader leser = fabrik.createXMLStreamReader(ein);
        String klasse = null;
        String fall = null;
        while (leser.hasNext()) {
            if (leser.next() != XMLStreamConstants.START_ELEMENT) {
                continue;
            }
            switch (leser.getLocalName()) {
                case "testcase" -> {
                    String genannt = leser.getAttributeValue(null, "classname");
                    klasse = oberste(genannt, bekannt);
                    if (!woher.computeIfAbsent(klasse, k -> ordner).equals(ordner)) {
                        throw new Befund(klasse + " lief in zwei Testprozessen");
                    }
                    fall = Text.einzeilig((genannt.equals(klasse) ? "" : genannt.substring(klasse.length() + 1) + ".")
                        + leser.getAttributeValue(null, "name"));
                    // Derselbe Name darf mehrfach stehen, etwa bei einer Testfabrik; jeder Fall zählt.
                    Map<String, String> alle = faelle.computeIfAbsent(klasse, k -> new TreeMap<>());
                    String erster = fall;
                    for (int i = 2; alle.containsKey(fall); i++) {
                        fall = erster + " #" + i;
                    }
                    alle.put(fall, "PASS");
                    String zeit = leser.getAttributeValue(null, "time");
                    dauer.merge(klasse, zeit == null ? 0 : Math.round(Double.parseDouble(zeit) * 1000), Long::sum);
                }
                case "failure", "error" -> faelle.get(klasse).put(fall, "FAIL");
                case "skipped" -> faelle.get(klasse).put(fall, "SKIP");
                default -> { }
            }
        }
    }

    private static String oberste(String genannt, Collection<String> bekannt) {
        for (String name = genannt;; name = name.substring(0, name.lastIndexOf('$'))) {
            if (bekannt.contains(name) || name.lastIndexOf('$') <= name.lastIndexOf('.') + 1) {
                return name;
            }
        }
    }

    /** {@code FAIL} vor {@code SKIP} vor {@code PASS}. */
    String gesamt(String klasse) {
        Collection<String> werte = faelle.get(klasse).values();
        return werte.contains("FAIL") ? "FAIL" : werte.contains("SKIP") ? "SKIP" : "PASS";
    }
}
