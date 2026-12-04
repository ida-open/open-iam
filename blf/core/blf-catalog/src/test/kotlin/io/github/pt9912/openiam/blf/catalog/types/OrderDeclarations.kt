package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Range
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Unique

/** Dieselbe Deklaration in zwei Reihenfolgen: Konstruktorfelder, Annotationen am Feld und Relationen. */
@ObjectType("ordered")
@Relation(id = "r_b", target = "ordered")
@Relation(id = "r_a", target = "ordered", min = 1)
data class OrderedA(val b: String?, @Unique @Indexed @Range("1", "9") val a: Long?)

@ObjectType("ordered")
@Relation(id = "r_a", target = "ordered", min = 1)
@Relation(id = "r_b", target = "ordered")
data class OrderedB(@Range("1", "9") @Indexed @Unique val a: Long?, val b: String?)

/** Dieselbe Menge der Konstanten in zwei Reihenfolgen. */
enum class LevelReordered { MID, LOW, HIGH }

@ObjectType("enum_order")
data class EnumOrderA(val level: Level?)

@ObjectType("enum_order")
data class EnumOrderB(val level: LevelReordered?)

/** Typ mit jeder Angabe der kanonischen Form, einmal. */
@ObjectType("golden")
@Relation(id = "golden_peer", target = "golden", min = 1, max = 2)
data class Golden(
    @Size(min = 1, max = 9) @Unique val code: String,
    @Range("1", "2") val n: Long?,
    val level: Level?,
    val tags: List<String>?,
)
