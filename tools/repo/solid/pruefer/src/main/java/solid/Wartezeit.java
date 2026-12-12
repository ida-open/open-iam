package solid;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.jetbrains.kotlin.com.intellij.psi.PsiElement;
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.kotlin.psi.KtCallExpression;
import org.jetbrains.kotlin.psi.KtExpression;
import org.jetbrains.kotlin.psi.KtFile;
import org.jetbrains.kotlin.psi.KtQualifiedExpression;
import org.jetbrains.kotlin.psi.ValueArgument;

/**
 * Wartezeiten der Wanduhr in Kotlin-Quellen (SOLID-ZEIT-01, SPEC-111): Treffer ist jeder Aufruf im Syntaxbaum
 * <ul>
 *   <li>{@code sleep} auf {@code Thread} oder auf einer Einheit {@code TimeUnit.<Einheit>}, auch voll qualifiziert,</li>
 *   <li>{@code settle} mit beliebigem Empfaenger,</li>
 *   <li>{@code await}, {@code get}, {@code poll}, {@code tryAcquire}, {@code tryLock} und {@code awaitTermination}, deren
 *       Argumente den Namen {@code TimeUnit} oder {@code Duration} oder eine Einheit von {@code TimeUnit} tragen.</li>
 * </ul>
 * Geliefert wird der Anfang des Aufrufs (mit Empfaenger).
 *
 * <p>Grenze: Die Pruefung kennt keine Typen. Ein Argument, das eine Frist ueber einen anderen Namen reicht (eine
 * Variable vom Typ {@code Duration}), und ein Warten ueber eine Hilfsfunktion mit anderem Namen trifft sie nicht.
 */
final class Wartezeit {
    private static final Set<String> MIT_FRIST =
            Set.of("await", "get", "poll", "tryAcquire", "tryLock", "awaitTermination");
    private static final Pattern FRIST = Pattern.compile(
            "\\b(TimeUnit|Duration|NANOSECONDS|MICROSECONDS|MILLISECONDS|SECONDS|MINUTES|HOURS|DAYS)\\b");
    private static final Pattern SCHLAEFER =
            Pattern.compile("^((java\\.lang\\.)?Thread|(java\\.util\\.concurrent\\.)?TimeUnit\\.[A-Z]+)$");

    private Wartezeit() {
    }

    /** Die Offsets der Treffer in {@code datei}. */
    static List<Integer> stellen(KtFile datei) {
        List<Integer> stellen = new ArrayList<>();
        for (KtCallExpression aufruf : PsiTreeUtil.findChildrenOfType(datei, KtCallExpression.class)) {
            KtExpression name = aufruf.getCalleeExpression();
            if (name != null && trifft(name.getText(), aufruf)) {
                stellen.add(anfang(aufruf).getTextRange().getStartOffset());
            }
        }
        return stellen;
    }

    private static boolean trifft(String name, KtCallExpression aufruf) {
        if (name.equals("settle")) {
            return true;
        }
        if (name.equals("sleep")) {
            KtExpression empfaenger = empfaenger(aufruf);
            return empfaenger != null && SCHLAEFER.matcher(empfaenger.getText().replaceAll("\\s", "")).matches();
        }
        if (MIT_FRIST.contains(name)) {
            for (ValueArgument argument : aufruf.getValueArguments()) {
                KtExpression ausdruck = argument.getArgumentExpression();
                if (ausdruck != null && FRIST.matcher(ausdruck.getText()).find()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static KtExpression empfaenger(KtCallExpression aufruf) {
        PsiElement eltern = aufruf.getParent();
        if (eltern instanceof KtQualifiedExpression q && q.getSelectorExpression() == aufruf) {
            return q.getReceiverExpression();
        }
        return null;
    }

    private static PsiElement anfang(KtCallExpression aufruf) {
        PsiElement eltern = aufruf.getParent();
        if (eltern instanceof KtQualifiedExpression q && q.getSelectorExpression() == aufruf) {
            return q;
        }
        return aufruf;
    }
}
