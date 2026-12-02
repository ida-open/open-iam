package solid;

import com.lemonappdev.konsist.api.Konsist;
import com.lemonappdev.konsist.api.container.KoScope;
import com.lemonappdev.konsist.api.declaration.KoAnnotationDeclaration;
import com.lemonappdev.konsist.api.declaration.KoBaseDeclaration;
import com.lemonappdev.konsist.api.declaration.KoParameterDeclaration;
import com.lemonappdev.konsist.api.declaration.KoPrimaryConstructorDeclaration;
import com.lemonappdev.konsist.api.provider.KoAnnotationProvider;
import com.lemonappdev.konsist.api.provider.KoParametersProvider;
import com.lemonappdev.konsist.api.provider.KoPrimaryConstructorProvider;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Inline-Suppression in Kotlin-Quellen (SOLID-SUP-01, SPEC-111): jede Annotation {@code Suppress} oder
 * {@code SuppressWarnings}, nach Name oder aufgeloestem voll qualifiziertem Namen, an Datei, Deklaration (auch
 * verschachtelt und lokal), Parameter und Parameter des primaeren Konstruktors.
 *
 * <p>Aufruf: {@code Suppression <wurzel> <liste> <ausgabe>}. {@code <liste>} nennt je Zeile einen Pfad relativ zu
 * {@code <wurzel>}; {@code <ausgabe>} bekommt je Fundstelle eine Zeile {@code pfad:zeile}, sortiert. Exit 2, wenn
 * Konsist nicht genau die genannten Dateien liest (etwa eine Datei unter dem Build-Verzeichnis der Wurzel).
 *
 * <p>Grenze: Eine Annotation an einem Ausdruck ({@code @Suppress("X") (a as T)}) sieht Konsist nicht.
 */
public final class Suppression {
    private static final Set<String> NAMEN = Set.of("Suppress", "SuppressWarnings");
    private static final Set<String> VOLL = Set.of("kotlin.Suppress", "java.lang.SuppressWarnings");

    private Suppression() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            abbruch("Aufruf: Suppression <wurzel> <liste> <ausgabe>");
        }
        Path wurzel = Path.of(args[0]).toRealPath();
        Path konsistWurzel = Path.of(Konsist.INSTANCE.getProjectRootPath()).toRealPath();
        List<String> pfade = new ArrayList<>();
        for (String zeile : Files.readAllLines(Path.of(args[1]))) {
            if (!zeile.isEmpty()) {
                Path datei = wurzel.resolve(zeile).toRealPath();
                if (!datei.startsWith(konsistWurzel)) {
                    abbruch(zeile + " liegt nicht unter der Projektwurzel von Konsist " + konsistWurzel);
                }
                pfade.add(konsistWurzel.relativize(datei).toString());
            }
        }
        TreeSet<String> funde = new TreeSet<>();
        if (!pfade.isEmpty()) {
            KoScope scope = Konsist.INSTANCE.scopeFromFiles(pfade);
            if (scope.getFiles().size() != pfade.size()) {
                abbruch("Konsist liest " + scope.getFiles().size() + " von " + pfade.size() + " Dateien");
            }
            List<KoAnnotationDeclaration> annotationen = new ArrayList<>(scope.getAnnotations());
            for (KoBaseDeclaration d : scope.declarations(true, true)) {
                if (d instanceof KoAnnotationProvider p) {
                    annotationen.addAll(p.getAnnotations());
                }
                if (d instanceof KoParametersProvider p) {
                    parameter(p.getParameters(), annotationen);
                }
                if (d instanceof KoPrimaryConstructorProvider p) {
                    KoPrimaryConstructorDeclaration k = p.getPrimaryConstructor();
                    if (k != null) {
                        parameter(k.getParameters(), annotationen);
                        annotationen.addAll(k.getAnnotations());
                    }
                }
            }
            for (KoAnnotationDeclaration a : annotationen) {
                if (NAMEN.contains(a.getName()) || VOLL.contains(a.getFullyQualifiedName())) {
                    funde.add(fundstelle(wurzel, a.getLocation()));
                }
            }
        }
        Files.write(Path.of(args[2]), funde);
    }

    private static void parameter(List<KoParameterDeclaration> parameter, List<KoAnnotationDeclaration> ziel) {
        for (KoParameterDeclaration q : parameter) {
            ziel.addAll(q.getAnnotations());
        }
    }

    // Ort von Konsist: <absoluter Pfad>:<zeile>:<spalte>.
    private static String fundstelle(Path wurzel, String ort) {
        int spalte = ort.lastIndexOf(':');
        int zeile = ort.lastIndexOf(':', spalte - 1);
        if (zeile < 0) {
            abbruch("Ort ohne Zeile: " + ort);
        }
        Path datei = Path.of(ort.substring(0, zeile));
        return wurzel.relativize(datei).toString() + ":" + ort.substring(zeile + 1, spalte);
    }

    private static void abbruch(String meldung) {
        System.err.println("solid.Suppression: " + meldung);
        System.exit(2);
    }
}
