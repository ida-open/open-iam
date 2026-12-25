import java.util.ArrayList;
import java.util.List;

/** Beide Auswahllisten und die beobachteten Aufrufe mit ihrer Trefferprüfung an den gelesenen Klassen. */
record ProofSelection(List<SelectionEntry> process, List<SelectionEntry> calls, List<SelectionEntry> expression) {
    static ProofSelection built() {
        return new ProofSelection(JvmProofPolicy.entries(), JvmProofPolicy.calls(), ExpressionProofPolicy.entries());
    }

    /** Je Eintrag ohne Treffer ein Befund mit Liste, Klasse und Name, sortiert. */
    List<String> unmatched(List<JvmClassParser.ClassShape> types) {
        List<String> findings = new ArrayList<>();
        add("JvmProofPolicy", process, types, findings);
        add("JvmProofPolicy-Aufruf", calls, types, findings);
        add("ExpressionProofPolicy", expression, types, findings);
        return findings.stream().sorted().toList();
    }

    private static void add(
            String list, List<SelectionEntry> entries, List<JvmClassParser.ClassShape> types, List<String> findings) {
        for (SelectionEntry entry : entries) {
            for (String missing : entry.unmatched(types)) findings.add("PROCESS-STRUCTURE-06 " + list + " " + missing);
        }
    }
}
