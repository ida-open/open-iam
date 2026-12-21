package io.github.pt9912.openiam.blf.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Projektion der aktiven Pflichtgruppen in die gebundene Sollverpflichtung. */
final class ManifestPortKernel {
    private ManifestPortKernel() {
    }

    static List<InitializationObligation> active(
            List<InitializationObligation> always, List<InitializationPortGroup> conditional) {
        List<InitializationObligation> result = new ArrayList<>(always);
        for (InitializationPortGroup group : conditional) {
            if (group.getActive()) {
                result.addAll(group.getObligations());
            }
        }
        return Collections.unmodifiableList(result);
    }
}
