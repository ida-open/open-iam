package io.github.pt9912.openiam.blf.catalog.types;

import io.github.pt9912.openiam.blf.api.ObjectType;
import io.github.pt9912.openiam.blf.api.Range;
import io.github.pt9912.openiam.blf.api.Required;
import io.github.pt9912.openiam.blf.api.Unique;
import java.util.List;

/** Java-Klassen, die keine Records sind: Parameter und Felder ordnet allein Stelle und Typ einander zu. */
public final class JavaClassTypes {
    private JavaClassTypes() {
    }

    /** Vier Felder verschiedenen Typs, deren Annotationen am Parameter stehen; eine Liste mit `? extends`. */
    @ObjectType(id = "java_class")
    public static final class Distinct {
        private final String code;
        private final int count;
        private final List<? extends String> tags;
        private final Long total;

        public Distinct(
                @Required @Unique String code,
                int count,
                List<? extends String> tags,
                @Range(min = "1", max = "9") Long total) {
            this.code = code;
            this.count = count;
            this.tags = tags;
            this.total = total;
        }
    }

    /** Zwei Felder gleichen Typs, die Parameter in anderer Reihenfolge: die Zuordnung bliebe offen. */
    @ObjectType(id = "java_ambiguous")
    public static final class Ambiguous {
        private final String first;
        private final String second;

        public Ambiguous(@Unique String second, String first) {
            this.first = first;
            this.second = second;
        }
    }

    /** Parameter und Felder verschiedenen Typs an derselben Stelle. */
    @ObjectType(id = "java_mismatch")
    public static final class Mismatch {
        private final String name;
        private final int size;

        public Mismatch(int size, String name) {
            this.name = name;
            this.size = size;
        }
    }
}
