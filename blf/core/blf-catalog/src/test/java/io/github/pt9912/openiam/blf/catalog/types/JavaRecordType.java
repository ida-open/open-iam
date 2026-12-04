package io.github.pt9912.openiam.blf.catalog.types;

import io.github.pt9912.openiam.blf.api.ObjectType;
import io.github.pt9912.openiam.blf.api.Range;
import io.github.pt9912.openiam.blf.api.Required;

/** Typ in Java: ein Record mit `@Required`, einem primitiven und einem nullbaren Feld. */
@ObjectType(id = "java_record")
public record JavaRecordType(
        @Required String code,
        int count,
        Integer maybe,
        @Required @Range(min = "1", max = "9") Long ranged) {
}
