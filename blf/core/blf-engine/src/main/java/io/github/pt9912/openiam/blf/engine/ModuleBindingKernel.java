package io.github.pt9912.openiam.blf.engine;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/** Exakte Mengendifferenz der erforderlichen und tatsächlich gebundenen Artefakte (SPEC-428 Nr. 8). */
final class ModuleBindingKernel {
    private ModuleBindingKernel() {
    }

    static Set<String> missing(Set<String> required, Set<String> bound) {
        Set<String> result = new TreeSet<>(required);
        result.removeAll(new TreeSet<>(bound));
        return Collections.unmodifiableSet(result);
    }
}
