package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.policy.ModelFixture.CASE
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation

/**
 * Nachbarfeld eines Eintrags für den Stand „mit Wert, liest, und frei“ (SPEC-387 Nr. 9 b) (4)): Jeder Satz in [sets]
 * ist ein Pfad im Aufbau (Schlüssel eines Objekts oder Index einer Liste) mit dem Wert, der dem Feld den Wert nimmt,
 * und [errors] sind die Verstöße, die der Bericht dafür nennt. [rules] und [cases] folgen der geprüften Regel bzw.
 * dem geprüften Prüffall in ihrer Liste.
 */
internal class Neighbor(
    val label: String, val errors: List<ModelContentError>, val sets: List<Pair<List<Any>, Any>>,
    val rules: List<Map<String, Any>> = emptyList(), val cases: List<Map<String, Any>> = emptyList(),
) {
    constructor(label: String, error: ModelContentError, at: List<Any>, value: Any) :
        this(label, listOf(error), listOf(at to value))
}

/** Beide Nachbarn zugleich: ihre Verstöße und ihre Aufbauten. */
internal operator fun Neighbor.plus(other: Neighbor) = Neighbor(
    "$label + ${other.label}", errors + other.errors, sets + other.sets, (rules + other.rules).distinct(),
    (cases + other.cases).distinct(),
)

/**
 * Zwei Nachbarn gehören nicht zusammen, wenn der Pfad des einen mit dem des anderen beginnt oder die Prüfung des einen
 * das andere liest: `proposed` liest `typeId` der Ressource (SPEC-387 Nr. 9 b) (4)).
 */
internal fun Neighbor.overlaps(other: Neighbor) = sets.any { (a, _) ->
    other.sets.any { (b, _) -> a.zip(b).all { (x, y) -> x == y } || read(a, b) || read(b, a) }
}

private val readByResource = setOf("proposed")

private fun read(read: List<Any>, reader: List<Any>) =
    read.size == reader.size && read.dropLast(1) == reader.dropLast(1) && read.last() == "typeId" &&
        reader.last() in readByResource

/** Der Aufbau mit dem Nachbarn; ohne Nachbarn der Aufbau selbst. */
internal fun Map<String, Any>.with(neighbor: Neighbor?): Map<String, Any> =
    neighbor?.sets.orEmpty().fold(this) { built, (at, value) -> asObject(set(built, at, value)) }

private fun asObject(node: Any?): Map<String, Any> =
    checkNotNull(node as? Map<*, *>).entries.associate { (key, value) -> key as String to checkNotNull(value) }

private fun set(node: Any?, at: List<Any>, value: Any): Any {
    if (at.isEmpty()) return value
    val rest = at.drop(1)
    return when (node) {
        is Map<*, *> -> LinkedHashMap(asObject(node)).also { copy ->
            val key = at.first() as String
            copy[key] = set(node[key], rest, value)
        }
        is List<*> -> node.map { checkNotNull(it) }.toMutableList().also { copy ->
            val index = at.first() as Int
            val updated = set(copy.getOrNull(index), rest, value)
            if (index < copy.size) copy[index] = updated else copy.add(updated)
        }
        else -> error("kein Eintrag unter $at")
    }
}

/** Wert, der einem Feld den Wert nimmt, und was dem Feldpfad des Verstoßes folgt. */
/**
 * [entry] ist der Wert eines Eintrags der Liste unter dem Feld, dem ein Verstoß am Eintrag `[0]` den Wert nimmt: ein
 * zweiter Nachbar am selben Feld.
 */
internal class Bad(
    val value: Any, val suffix: String = "", val alsoAt: List<String> = emptyList(), val entry: Any? = null,
)

/** Die Felder eines Eintrags am Feldpfad [path] und im Aufbau unter [at]; [ruleId] nennt der Verstoß einer Regel. */
internal class Fields(
    private val path: String, private val ruleId: String?, private val at: List<Any>,
    private val fields: Map<String, Bad>,
) {
    /** Je Feld außer [except], das ein Verstoß trifft, ein Nachbar. */
    fun near(vararg except: String): List<Neighbor> {
        require(except.all { it in fields }) { "$path: ${except.toList()}" }
        return fields.filterKeys { it !in except }.flatMap { (field, bad) ->
            listOfNotNull(
                Neighbor(
                    "${path.removePrefix("\$.policyModel.")}.$field",
                    (listOf("$path.$field${bad.suffix}") + bad.alsoAt.map { "$path$it" }).map { violation(it, ruleId) },
                    listOf((at + field) to bad.value),
                ),
                bad.entry?.let { entry ->
                    Neighbor(
                        "${path.removePrefix("\$.policyModel.")}.$field[0]", violation("$path.$field[0]", ruleId),
                        at + field, listOf(entry),
                    )
                },
            )
        }
    }
}

/** Die Nachbarfelder der Einträge einer Regel und eines Prüffalls; `except` nennt die gelesenen Felder. */
internal object Near {
    private val text = emptyMap<String, Any>()
    private val none = emptyList<Any>()

    private val rule = Fields(
        RULE, "bad", emptyList(), mapOf(
            "effect" to Bad("MAYBE"), "actions" to Bad("x", entry = "nope"), "resource" to Bad("x"),
            "attributes" to Bad("x"), "condition" to Bad("x"), "permission" to Bad("a b"),
            "path" to Bad("x", entry = none), "relationTypes" to Bad("x"),
            "target" to Bad("x"), "process" to Bad("x"), "x" to Bad("1"),
        ),
    )

    private val target = Fields(
        "$RULE.target", "bad", listOf("target"), mapOf(
            "typeId" to Bad("nope"), "path" to Bad("x", entry = none), "condition" to Bad("x"), "x" to Bad("1"),
        ),
    )

    private val protectedEntry = Fields(
        "$.policyModel.protectedAttributes[0]", null, emptyList(), mapOf(
            "typeId" to Bad("nope"), "attributeId" to Bad("nope"), "onDenied" to Bad("MAYBE"), "x" to Bad("1"),
        ),
    )

    fun rule(vararg except: String) = rule.near(*except)

    fun target(vararg except: String) = target.near(*except)

    fun protectedEntry(vararg except: String) = protectedEntry.near(*except)

    /** Ein Schritt mit unbekannter Richtung als Schritt [index] von `path`, bzw. von `target.path`. */
    fun later(index: Int, under: String? = null): Neighbor {
        val base = listOfNotNull(under)
        val prefix = (base.map { ".$it" } + ".path[$index]").joinToString("")
        return Neighbor(
            "$RULE$prefix", violation("$RULE$prefix.direction", "bad"), base + "path" + index,
            mapOf("relation" to "org_unit_parent", "direction" to "SIDEWAYS", "repeat" to "ONCE"),
        )
    }

    private fun entry(list: String, index: Int, fields: Map<String, Bad>) =
        Fields("$STATE.$list[$index]", null, listOf("state", list, index), fields)

    fun principal(index: Int, vararg except: String) = entry(
        "principals", index, mapOf(
            "issuer" to Bad(text), "principalId" to Bad(text), "principalType" to Bad(text),
            "identityId" to Bad("x"), "systemRoles" to Bad("x", entry = none), "x" to Bad("1"),
        ),
    ).near(*except)

    fun role(index: Int, vararg except: String) = entry(
        "roles", index, mapOf(
            "roleId" to Bad("x"), "permissions" to Bad("x", entry = none), "owners" to Bad("x", entry = none),
            "assignedTo" to Bad("x", entry = none),
            "x" to Bad("1"),
        ),
    ).near(*except)

    fun identity(index: Int, vararg except: String) = entry(
        "identities", index, mapOf(
            "identityId" to Bad("x"), "kind" to Bad("nope"), "active" to Bad("x"), "attributes" to Bad("x"),
            "x" to Bad("1"),
        ),
    ).near(*except)

    fun obj(index: Int, vararg except: String) = entry(
        "objects", index, mapOf(
            "typeId" to Bad("nope"), "objectId" to Bad("x"), "attributes" to Bad("x"),
            "undetermined" to Bad("x", entry = none),
            "x" to Bad("1"),
        ),
    ).near(*except)

    fun relation(index: Int, vararg except: String) = entry(
        "relations", index, mapOf(
            "relationTypeId" to Bad("nope"), "sourceId" to Bad("x"), "targetId" to Bad("x"), "dormant" to Bad("x"),
            "x" to Bad("1"),
        ),
    ).near(*except)

    fun resource(vararg except: String) = Fields(
        "$REQUEST.resource", null, listOf("request", "resource"), mapOf(
            "kind" to Bad("THING"), "typeId" to Bad("nope"), "objectId" to Bad("x"), "proposed" to Bad("x"),
            "proposedRelations" to Bad("x"), "x" to Bad("1"),
        ),
    ).near(*except)

    fun proposed(index: Int, vararg except: String) = Fields(
        "$REQUEST.resource.proposedRelations[$index]", null, listOf("request", "resource", "proposedRelations", index),
        mapOf("relationTypeId" to Bad(text), "targetId" to Bad("x"), "x" to Bad("1")),
    ).near(*except)

    /**
     * `process` neben `principal` verletzt die Bedingung über beide Felder, `relationTypeId` und `targetRef` stehen
     * zusammen: beide Felder sind ein Nachbar, und `except` nennt eines von ihnen.
     */
    fun request(vararg except: String): List<Neighbor> {
        val pair = Neighbor(
            "$REQUEST.relationTypeId und targetRef",
            listOf(violation("$REQUEST.relationTypeId"), violation("$REQUEST.targetRef")),
            listOf(listOf<Any>("request", "relationTypeId") to text, listOf<Any>("request", "targetRef") to text),
        ).takeUnless { "relationTypeId" in except || "targetRef" in except }
        val fields = Fields(
            REQUEST, null, listOf("request"), mapOf(
                "principal" to Bad("x"), "process" to Bad("x", alsoAt = listOf("")), "action" to Bad(text),
                "resource" to Bad("x"), "attributeId" to Bad(text), "x" to Bad("1"),
            ),
        )
        val names = except.filterNot { it == "relationTypeId" || it == "targetRef" }
        return fields.near(*names.toTypedArray()) + listOfNotNull(pair)
    }

    /** Eine zweite Regel mit einem Verstoß in der Liste der Regeln. */
    val otherRule = Neighbor(
        "$.policyModel.rules[2]", listOf(violation("$.policyModel.rules[2].actions[0]", "bad2")), emptyList(),
        rules = listOf(ModelFixture.rule("bad2", "nope")),
    )

    /** Ein zweiter Prüffall mit einem Verstoß in der Liste der Prüffälle. */
    val otherCase = Neighbor(
        "$.policyModel.testCases[1]", listOf(violation("$.policyModel.testCases[1].expected")), emptyList(),
        cases = listOf(ModelFixture.case("c2", "nope")),
    )

    /** Der Listeneintrag [index] unter [at]: [value] nimmt ihm den Wert, der Verstoß liegt am Feldpfad [path]. */
    fun listed(path: String, at: List<Any>, index: Int, value: Any = text, ruleId: String? = null) = Neighbor(
        "$path[$index]", listOf(violation("$path[$index]", ruleId)), listOf((at + index) to value),
    )

    /** `time`, `permissions` und ein unbekanntes Feld von `call`. */
    fun call(vararg except: String) = Fields(
        "$CASE.call", null, listOf("call"),
        mapOf("time" to Bad("gestern"), "permissions" to Bad("x", entry = none), "x" to Bad("1")),
    ).near(*except)

    fun case(vararg except: String) = Fields(
        CASE, null, emptyList(), mapOf(
            "caseId" to Bad(""), "state" to Bad("x"), "call" to Bad("x"), "request" to Bad("x"),
            "expected" to Bad("nope"), "x" to Bad("1"),
        ),
    ).near(*except)
}
