package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.Attribute
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Range
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Typmodule des Tests: der Provider nennt allein die Klassen. */
class ScalarsModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(
        Scalars::class.java, Optionals::class.java, Supplements::class.java, Cardinalities::class.java,
        Destination::class.java, JavaRecordType::class.java,
    )
}

/** Deklaration in der Reihenfolge der Konstanten, die nicht die der Namen ist. */
enum class Level { LOW, HIGH, MID }

/** Jeder Datentyp nach SPEC-254, ohne Ergänzung außer `@Decimal`, als Pflichtattribut. */
@ObjectType("scalars")
data class Scalars(
    val text: String,
    val long: Long,
    val int: Int,
    val short: Short,
    @Decimal(10, 2) val money: BigDecimal,
    val flag: Boolean,
    val day: LocalDate,
    val moment: Instant,
    val uid: UUID,
    val level: Level,
    val names: List<String>,
    val numbers: List<Long>,
)

/** Dieselben Datentypen nullbar. */
@ObjectType("optionals")
data class Optionals(
    val text: String?,
    val long: Long?,
    val int: Int?,
    val short: Short?,
    @Decimal(10, 2) val money: BigDecimal?,
    val flag: Boolean?,
    val day: LocalDate?,
    val moment: Instant?,
    val uid: UUID?,
    val level: Level?,
    val names: List<String>?,
    val numbers: List<Long>?,
)

/** Jede Ergänzung nach SPEC-253 Nr. 3 und der Wegfall ihrer Voreinstellungen (SPEC-253 Nr. 12 a)). */
@ObjectType("supplements")
data class Supplements(
    @Unique @Size(min = 1, max = 255) val name: String,
    @Indexed @Range("-5", "5") val rank: Long?,
    @Range("0.5", "99.5") @Decimal(5, 2) val price: BigDecimal?,
    @Size(min = 2, max = 4) val tags: List<String>?,
    @Size(min = 0) val loose: String?,
    @Size(max = 9) val capped: String?,
    @Size(max = Int.MAX_VALUE) val unbounded: String?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) @Unique val email: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val phone: String?,
    @Calculated val display: String?,
    @Attribute("renamed") val original: String?,
    @Indexed @Unique val both: String?,
)

/** Kardinalitäten: Voreinstellung, genannt und ein ausdrücklich genanntes `Int.MAX_VALUE`. */
@ObjectType("cardinalities")
@Relation(id = "to_default", target = "destination")
@Relation(id = "to_bounded", target = "destination", min = 1, max = 3)
@Relation(id = "to_explicit_max", target = "destination", min = 2, max = Int.MAX_VALUE)
@Relation(id = "to_self", target = "cardinalities", min = 0, max = 1)
data class Cardinalities(val label: String?)

@ObjectType("destination")
data class Destination(val label: String?, val displayName: String?)

/** Zwei Release-Stände desselben Typs: der zweite fügt ein nullbares Feld hinzu, der dritte macht eines Pflicht. */
@ObjectType("release")
data class ReleaseOne(val a: String?)

@ObjectType("release")
data class ReleaseTwo(val a: String?, val b: String?)

@ObjectType("release")
data class ReleaseThree(val a: String, val b: String?)
