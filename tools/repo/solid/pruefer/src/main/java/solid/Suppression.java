package solid;

import com.lemonappdev.konsist.api.Konsist;
import com.lemonappdev.konsist.api.container.KoScope;
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration;
import com.lemonappdev.konsist.core.declaration.KoFileDeclarationCore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.kotlin.name.FqName;
import org.jetbrains.kotlin.psi.KtAnnotationEntry;
import org.jetbrains.kotlin.psi.KtFile;
import org.jetbrains.kotlin.psi.KtImportDirective;
import org.jetbrains.kotlin.psi.KtTypeAlias;
import org.jetbrains.kotlin.psi.KtTypeReference;

/**
 * Inline-Suppression in Kotlin-Quellen (SOLID-SUP-01, SPEC-111): Konsist liest und parst die Dateien; geprueft wird
 * jede Annotation im Syntaxbaum, den Konsist liefert, an jeder Stelle (Datei, Deklaration, Accessor, Parameter,
 * Ausdruck). Treffer ist ein Name aus {@code Suppress} und {@code SuppressWarnings}, auch voll qualifiziert, ein
 * Import-Alias darauf und ein {@code typealias} darauf, auch ueber Ketten von Aliassen und mit Namen in Backticks.
 *
 * <p>Aufruf: {@code Suppression <wurzel> <liste> <ausgabe>}. {@code <liste>} nennt je Zeile einen Pfad relativ zu
 * {@code <wurzel>}; {@code <ausgabe>} bekommt je Fundstelle eine Zeile {@code pfad:zeile}, sortiert. Exit 2, wenn
 * Konsist nicht genau die genannten Dateien liest (etwa eine Datei unter dem Build-Verzeichnis der Wurzel).
 *
 * <p>Grenze: Ein {@code typealias} ausserhalb der Liste ist unbekannt.
 */
public final class Suppression {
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
            List<KtFile> dateien = new ArrayList<>();
            for (KoFileDeclaration f : scope.getFiles()) {
                if (!(f instanceof KoFileDeclarationCore k)) {
                    abbruch("Konsist liefert keinen Syntaxbaum fuer " + f.getPath());
                    return;
                }
                dateien.add(k.getKtFile());
            }
            Set<String> namen = aliasse(dateien);
            for (KtFile datei : dateien) {
                Set<String> hier = new HashSet<>(namen);
                for (KtImportDirective i : datei.getImportDirectives()) {
                    FqName ziel = i.getImportedFqName();
                    if (i.getAliasName() != null && ziel != null && namen.contains(ziel.shortName().asString())) {
                        hier.add(i.getAliasName());
                    }
                }
                String text = datei.getText();
                String pfad = wurzel.relativize(Path.of(datei.getVirtualFilePath()).toRealPath()).toString();
                for (KtAnnotationEntry a : PsiTreeUtil.findChildrenOfType(datei, KtAnnotationEntry.class)) {
                    if (a.getShortName() != null && hier.contains(a.getShortName().asString())) {
                        funde.add(pfad + ":" + zeile(text, a.getTextRange().getStartOffset()));
                    }
                }
            }
        }
        Files.write(Path.of(args[2]), funde);
    }

    // Suppress, SuppressWarnings und jeder typealias der Dateien, der auf einen dieser Namen zeigt, bis nichts mehr
    // hinzukommt.
    private static Set<String> aliasse(List<KtFile> dateien) {
        Set<String> namen = new HashSet<>(Set.of("Suppress", "SuppressWarnings"));
        boolean neu = true;
        while (neu) {
            neu = false;
            for (KtFile datei : dateien) {
                for (KtTypeAlias t : PsiTreeUtil.findChildrenOfType(datei, KtTypeAlias.class)) {
                    KtTypeReference r = t.getTypeReference();
                    if (t.getName() != null && r != null && !namen.contains(t.getName())
                            && namen.contains(letzterName(r.getText()))) {
                        namen.add(t.getName());
                        neu = true;
                    }
                }
            }
        }
        return namen;
    }

    private static String letzterName(String typ) {
        String ohneArgumente = typ.replaceAll("<.*$", "").replaceAll("[?`\\s]", "");
        return ohneArgumente.substring(ohneArgumente.lastIndexOf('.') + 1);
    }

    private static int zeile(String text, int offset) {
        int n = 1;
        for (int i = 0; i < offset; i++) {
            if (text.charAt(i) == '\n') {
                n++;
            }
        }
        return n;
    }

    private static void abbruch(String meldung) {
        System.err.println("solid.Suppression: " + meldung);
        System.exit(2);
    }
}
