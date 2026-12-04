package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.Attribute
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ParticipantRequired
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Range
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.Unique
import java.math.BigDecimal

// Je Klasse genau ein Fehler der Deklaration; der Test nennt den Feldpfad (SPEC-253 Nr. 4 f)).

class NoAnnotation(val a: String)

@ObjectType("Bad-Id")
data class BadTypeId(val a: String)

@ObjectType("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
data class LongTypeId(val a: String)

@ObjectType("both")
@ExtendsType("identity")
data class Both(val x_a: String?)

@ObjectType("dup")
data class Dup1(val a: String)

@ObjectType("dup")
data class Dup2(val b: String)

@ObjectType("bad_attr")
data class BadAttrName(val GivenName: String)

@ObjectType("bad_attr_hyphen")
data class BadAttrHyphen(@Attribute("bad-id") val a: String)

@ObjectType("bad_attr_digit")
data class BadAttrDigit(@Attribute("1st") val a: String)

@ObjectType("bad_attr_long")
data class LongAttrName(val aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa: String)

@ObjectType("dup_attr")
data class DupAttr(val a: String, @Attribute("a") val b: String)

@ObjectType("unsupported_double")
data class UnsupportedDouble(val a: Double)

@ObjectType("unsupported_list")
data class UnsupportedList(val a: List<Int>)

@ObjectType("unsupported_class")
data class UnsupportedClass(val a: Scalars)

@ObjectType("unsupported_map")
data class UnsupportedMap(val a: Map<String, String>)

enum class BadConstants { _Hidden, Visible }

@ObjectType("bad_enum")
data class BadEnum(val a: BadConstants)

enum class NoConstants

@ObjectType("empty_enum")
data class EmptyEnum(val a: NoConstants)

@ObjectType("range_text")
data class RangeOnText(@Range("1", "2") val a: String)

@ObjectType("range_bad")
data class RangeBadText(@Range("abc", "2") val a: Long)

@ObjectType("range_whole")
data class RangeWholeDecimals(@Range("1.5", "2") val a: Long)

@ObjectType("range_inverted")
data class RangeInverted(@Range("5", "1") val a: Long)

@ObjectType("range_decimal_inverted")
data class RangeDecimalInverted(@Range("2.5", "2.25") @Decimal(5, 2) val a: BigDecimal)

@ObjectType("size_long")
data class SizeOnLong(@Size(min = 1, max = 2) val a: Long)

@ObjectType("size_zero")
data class SizeZeroMaxText(@Size(max = 0) val a: String)

@ObjectType("size_inverted")
data class SizeInverted(@Size(min = 5, max = 2) val a: List<String>)

@ObjectType("decimal_missing")
data class DecimalMissing(val a: BigDecimal)

@ObjectType("decimal_long")
data class DecimalOnLong(@Decimal(5, 2) val a: Long)

@ObjectType("decimal_precision")
data class DecimalPrecisionZero(@Decimal(0, 0) val a: BigDecimal)

@ObjectType("decimal_scale")
data class DecimalScaleOver(@Decimal(2, 3) val a: BigDecimal)

@ObjectType("decimal_negative")
data class DecimalScaleNegative(@Decimal(2, -1) val a: BigDecimal)

@ObjectType("unique_list")
data class UniqueList(@Unique val a: List<String>)

@ObjectType("indexed_list")
data class IndexedList(@Indexed val a: List<Long>)

@ObjectType("pseudonym_long")
data class PseudonymLong(@Pseudonymized(PseudonymizationMode.TOKENIZED) val a: Long)

@ObjectType("calculated_required")
data class CalculatedRequired(@Calculated val a: String)

@ObjectType("calculated_pseudonym")
data class CalculatedPseudonym(@Calculated @Pseudonymized(PseudonymizationMode.TOKENIZED) val a: String?)

@ObjectType("rel_unknown")
@Relation(id = "to_nowhere", target = "no_such_type")
class RelationUnknownTarget

@ObjectType("rel_dup_a")
@Relation(id = "same", target = "rel_dup_a")
class RelationDupA

@ObjectType("rel_dup_b")
@Relation(id = "same", target = "rel_dup_a")
class RelationDupB

@ObjectType("rel_bad_id")
@Relation(id = "Bad", target = "rel_bad_id")
class RelationBadId

@ObjectType("rel_inverted")
@Relation(id = "inv", target = "rel_inverted", min = 3, max = 1)
class RelationInverted

@ObjectType("rel_negative")
@Relation(id = "neg", target = "rel_negative", min = -1)
class RelationNegativeMin

@ObjectType("app_managed")
@Managed
class AppManaged

@ObjectType("app_participant")
@ParticipantRequired
class AppParticipant

@ObjectType("app_extensible")
@Extensible
class AppExtensible

@ObjectType("app_rel_managed")
@Relation(id = "app_rel", target = "app_rel_managed", managed = true)
class AppRelationManaged

@ObjectType("app_rel_removed")
@Relation(id = "app_rel", target = "app_rel_removed", removedWithTarget = true)
class AppRelationRemoved

@ObjectType("app_rel_hidden")
@Relation(id = "app_rel", target = "app_rel_hidden", readableViaObjectPorts = false)
class AppRelationHidden

/** Eine Relation des Frameworks an einem anderen Typ als dem, der sie trägt. */
@ObjectType("identity")
@Extensible
@Relation(id = "role_assignment", target = "identity", managed = true)
class IdentityWithForeignManaged

@ObjectType("role")
@Managed
@Extensible
@Relation(id = "identity_manager", target = "role", removedWithTarget = true)
class RoleWithForeignRemoved

@ObjectType("account")
@Managed
@Extensible
@Relation(id = "org_unit_parent", target = "account", readableViaObjectPorts = false)
class AccountWithForeignHidden

@ObjectType("app_plain")
data class AppPlain(val a: String?)

@ExtendsType("app_plain")
data class ExtensionOfPlain(val x_a: String?)

@ExtendsType("nobody")
data class ExtensionOfUnknown(val x_a: String?)

@ExtendsType("identity")
data class ExtensionNoPrefix(val department: String?)

@ExtendsType("identity")
data class ExtensionRequired(val x_code: String)

@ExtendsType("identity")
data class ExtensionDup1(val x_dup: String?)

@ExtendsType("identity")
data class ExtensionDup2(@Attribute("x_dup") val other: String?)

@ObjectType("identity")
@Extensible
data class IdentityWithX(val x_legacy: String?)

@ExtendsType("identity")
data class ExtensionOverride(val x_legacy: String?)

@ExtendsType("identity")
@Relation(id = "ext_rel", target = "identity")
data class ExtensionWithRelation(val x_a: String?)

@ExtendsType("identity")
@Managed
data class ExtensionManaged(val x_a: String?)

@ExtendsType("identity")
@Extensible
data class ExtensionExtensible(val x_a: String?)

@ExtendsType("identity")
@ParticipantRequired
data class ExtensionParticipant(val x_a: String?)
