package io.github.pt9912.openiam.blf.engine;

import io.github.pt9912.openiam.blf.api.TableFact;
import io.github.pt9912.openiam.blf.api.TableFacts;
import io.github.pt9912.openiam.blf.api.TableIdentity;
import io.github.pt9912.openiam.blf.api.TableState;

import java.util.HashSet;
import java.util.Set;

/** Geschlossene Entscheidung über die tatsächliche Tabellenevidenz (SPEC-446 Nr. 5). */
final class ManifestFactsKernel {
    private ManifestFactsKernel() {
    }

    static boolean completeEmpty(TableFacts facts) {
        Set<String> expected = new HashSet<>();
        for (TableIdentity table : facts.getExpectedTables()) {
            expected.add(table.getName());
        }
        Set<String> observed = new HashSet<>();
        for (TableFact fact : facts.getObservedTables()) {
            if (!observed.add(fact.getTable().getName()) || fact.getState() != TableState.EMPTY) {
                return false;
            }
        }
        return expected.equals(observed);
    }
}
