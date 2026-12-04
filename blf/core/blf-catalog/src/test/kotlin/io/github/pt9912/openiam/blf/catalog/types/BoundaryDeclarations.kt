package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.Attribute
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Range
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import java.math.BigDecimal

// Grenzen genau auf dem erlaubten Wert (SPEC-253 Nr. 2 und Nr. 3, SPEC-262), Namen mit gleicher Kleinschreibung und
// Folgefehler beim Lesen mehrerer Klassen.

/** 40 Zeichen: `IDENTIFIER_MAX_LENGTH` (SPEC-262). */
const val FORTY = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"

/** Je Grenze eine Klasse genau auf dem erlaubten Wert; jede kann für sich scheitern. */
@ObjectType(FORTY)
data class BoundaryTypeId(val a: String?)

@ObjectType("boundary_attribute_id")
data class BoundaryAttributeId(val aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa: String?)

@ObjectType("boundary_relation")
@Relation(id = FORTY, target = "boundary_relation", min = 1, max = 1)
class BoundaryRelation

@ObjectType("boundary_size")
data class BoundarySize(
    @Size(min = 3, max = 3) val exactText: String?,
    @Size(min = 2, max = 2) val exactList: List<String>?,
    @Size(max = 1) val oneChar: String?,
)

@ObjectType("boundary_range")
data class BoundaryRange(@Range("1", "1") val exact: Long?)

@ObjectType("boundary_decimal")
data class BoundaryDecimal(@Range("0.5", "0.5") @Decimal(2, 2) val exact: BigDecimal?)

@ObjectType("range_point")
data class RangeTrailingPoint(@Range("1.", "2") @Decimal(5, 2) val a: BigDecimal)

@ObjectType("range_leading_point")
data class RangeLeadingPoint(@Range(".5", "2") @Decimal(5, 2) val a: BigDecimal)

@ObjectType("rel_long_id")
@Relation(id = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", target = "rel_long_id")
class RelationLongId

@ObjectType("case_clash")
data class CaseClash(val fooBar: String?, val foobar: String?)

@ObjectType("case_clash_reversed")
data class CaseClashReversed(val foobar: String?, val fooBar: String?)

@ObjectType("case_clash_named")
data class CaseClashNamed(val maxAssignmentDays: Long?, @Attribute("maxassignmentdays") val other: Long?)

@ObjectType("identity")
@Extensible
data class IdentityWithXLower(val x_phone: String?)

@ExtendsType("identity")
data class ExtensionXUpper(val x_Phone: String?)

/** Eine Klasse mit Fehler, die eine Erweiterung und eine Relation als Ziel nennen. */
@ObjectType("identity")
@Extensible
data class IdentityBroken(val GivenName: String)

@ObjectType("follow_a")
@Relation(id = "to_b", target = "follow_b")
class FollowSource

@ObjectType("follow_b")
data class FollowTarget(@Attribute("1st") val a: String?)

/** Zwei Konstruktoren mit gleich vielen Parametern. */
@ObjectType("two_constructors")
class TwoConstructors(val a: String?, val b: Long?) {
    constructor(a: String?, b: Int?) : this(a, b?.toLong())
}
