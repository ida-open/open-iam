package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Textform von `original_state` und `own_writes` (SPEC-454 Nr. 11) mit den Feldern nach SPEC-124. */
class ProcessOriginalStateTest {
    private val known = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "x")))
    private val unknown = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "y")), unknown = true)
    private val objectId = UUID(0, 1)
    private val targetId = UUID(0, 2)

    /** Je Herkunftsart ein Eintrag; die Kennungen stehen absteigend, die Versionen in Commit-Reihenfolge. */
    private val entries = listOf(
        OriginalStateEntry("i:d:0", "name", 4, OriginalValue.Version(3), known),
        OriginalStateEntry("i:c:0", "titel", 5, null, unknown),
        OriginalStateEntry("i:b:1", "zeile", 6, OriginalValue.Open, known, unknown),
        OriginalStateEntry("i:a:1", "code", 7, OriginalValue.Inputs(listOf(
            OriginalInput.Expression("args[0]", listOf(
                OriginalRead.Position("identity", objectId, 3, "name"), OriginalRead.Entry("i:d:0", "name"),
            )),
            OriginalInput.Expression("args[1]", emptyList()),
            OriginalInput.Result("pruefen", true),
            OriginalInput.Result("sperren", false),
            OriginalInput.Result("offen", null),
        )), known, known),
    )

    private val writes = listOf(
        OwnWrite(ContributionSite(objectId, attributeId = "name"), 9),
        OwnWrite(ContributionSite(objectId, relationTypeId = "member", targetId = targetId), 0),
        OwnWrite(ContributionSite(objectId), 11),
        OwnWrite(ContributionSite(objectId, attributeId = "code", packageId = "p"), 8),
    )

    /**
     * Versionsbezug, Eingaben mit Lesungen und Ergebnissen, offene Eingabe und fehlender Wert lesen sich wie
     * geschrieben, mit und ohne `adoptedCauses` und mit `unknown`, in der gegebenen Reihenfolge.
     *
     * @spec SPEC-124
     */
    @Test
    fun `jeder Eintrag liest sich wie geschrieben und in seiner Reihenfolge`() {
        assertEquals(entries, ProcessEvidenceJson.decodeOriginalState(ProcessEvidenceJson.encodeOriginalState(entries)))
    }

    /**
     * Die Feldnamen sind die der Festlegung; ein optionales Feld ohne Wert fehlt im Objekt.
     *
     * @spec SPEC-124
     */
    @Test
    fun `die Textform nennt die Felder der Festlegung und laesst fehlende aus`() {
        val stored = (JsonReader.read(ProcessEvidenceJson.encodeOriginalState(entries).value) as List<*>)
            .map { it as Map<*, *> }

        assertEquals(setOf("commandId", "attributeId", "version", "value", "causes"), stored[0].keys)
        assertEquals(mapOf("version" to 3L), stored[0]["value"])
        assertEquals(setOf("commandId", "attributeId", "version", "causes"), stored[1].keys)
        assertEquals(mapOf("open" to true), stored[2]["value"])
        assertEquals(setOf("commandId", "attributeId", "version", "value", "causes", "adoptedCauses"), stored[2].keys)
        assertEquals(mapOf("inputs" to listOf(
            mapOf("expressionPath" to "args[0]", "reads" to listOf(
                mapOf("typeId" to "identity", "objectId" to objectId.toString(), "version" to 3L,
                    "attributeId" to "name"),
                mapOf("commandId" to "i:d:0", "attributeId" to "name"),
            )),
            mapOf("expressionPath" to "args[1]", "reads" to emptyList<Any>()),
            mapOf("stepId" to "pruefen", "matched" to true),
            mapOf("stepId" to "sperren", "matched" to false),
            mapOf("stepId" to "offen"),
        )), stored[3]["value"])
    }

    /**
     * Attribut, Relation, Bestehen und Regel lesen sich mit ihrem Stand wie geschrieben, auch mit Stand 0; die Textform
     * nennt je Stelle allein ihre Felder.
     *
     * @spec SPEC-124
     * @spec SPEC-386 Nr. 9 a)
     */
    @Test
    fun `jede Stelle einer eigenen Schreibung liest sich mit ihrem Stand`() {
        val json = ProcessEvidenceJson.encodeOwnWrites(writes)

        assertEquals(writes, ProcessEvidenceJson.decodeOwnWrites(json))
        val id = objectId.toString()
        assertEquals(listOf(
            mapOf("site" to mapOf("objectId" to id, "attributeId" to "name"), "revision" to 9L),
            mapOf("site" to mapOf("objectId" to id, "relationTypeId" to "member", "targetId" to targetId.toString()),
                "revision" to 0L),
            mapOf("site" to mapOf("objectId" to id), "revision" to 11L),
            mapOf("site" to mapOf("objectId" to id, "attributeId" to "code", "packageId" to "p"), "revision" to 8L),
        ), JsonReader.read(json.value))
    }

    /**
     * Kein Text, der von der Form der Liste, eines Eintrags, seiner Herkunft, einer Eingabe, einer Lesung, der Urheber
     * oder der übernommenen Urheber (`adoptedCauses`) abweicht, liest sich als Liste.
     *
     * @spec SPEC-124
     */
    @Test
    fun `eine beschaedigte Liste der Ereignisgrundlage ist ein Fehler`() {
        val good = (ProcessEvidenceJson.encodeOriginalState(entries.take(1))).value
        val causes = "\"causes\":" + CauseSetCodec.write(known)
        fun adopted(value: String) = good.replace(causes, "$causes,\"adoptedCauses\":$value")
        fun entry(value: String) = good.replace("""{"version":3}""", value)
        fun input(value: String) = entry("""{"inputs":[$value]}""")
        fun read(value: String) = input("""{"expressionPath":"a","reads":[$value]}""")
        val id = objectId.toString()
        val damaged = listOf(
            "", "null", "{}", "[", "[null]", "[{}]", good.dropLast(1),
            good.replace("\"commandId\"", "\"command\""), good.replace("\"version\":4", "\"version\":\"4\""),
            good.replace("\"attributeId\":\"name\"", "\"attributeId\":null"),
            good.replace("\"attributeId\":\"name\"", "\"attributeId\":\"name\",\"wert\":\"x\""),
            good.replace(CauseSetCodec.write(known), "{}"), good.replace(CauseSetCodec.write(known), "null"),
            adopted("{}"), adopted("null"), adopted("[]"), adopted("\"unknown\""),
            entry("null"), entry("{}"), entry("[]"), entry("""{"open":false}"""),
            entry("""{"open":true,"version":3}"""),
            entry("""{"version":"3"}"""), entry("""{"inputs":{}}"""), entry("""{"fremd":1}"""),
            input("{}"), input("""{"expressionPath":"a"}"""), input("""{"stepId":"s","matched":"ja"}"""),
            input("""{"stepId":"s","matched":null}"""), input("""{"expressionPath":"a","reads":[],"stepId":"s"}"""),
            read("{}"), read("""{"commandId":"c"}"""), read("""{"commandId":"c","attributeId":"a","version":1}"""),
            read("""{"typeId":"t","objectId":"$id","attributeId":"a"}"""),
            read("""{"typeId":"t","objectId":"x","version":1,"attributeId":"a"}"""),
        )
        assertEquals(damaged.size + 1, (damaged + good).toSet().size, "jeder Text weicht vom gültigen ab")
        val valid = ProcessEvidenceJson.decodeOriginalState(RecordValue.Json(adopted(CauseSetCodec.write(known))))
        assertEquals(listOf(entries[0].copy(adoptedCauses = known)), valid)
        for (text in damaged) {
            assertThrows<RuntimeException>(text) { ProcessEvidenceJson.decodeOriginalState(RecordValue.Json(text)) }
        }
    }

    /**
     * Eine Stelle ohne Objekt, eine Relation ohne Ziel, eine Mischung der Formen, ein fehlender oder fremder Stand und
     * ein anderer JSON-Wert als die Liste sind Fehler.
     *
     * @spec SPEC-124
     */
    @Test
    fun `eine beschaedigte Liste eigener Schreibungen ist ein Fehler`() {
        val id = objectId.toString()
        fun write(site: String, revision: String = "1") = """[{"site":{$site},"revision":$revision}]"""
        val damaged = listOf(
            "", "null", "{}", "[null]", "[{}]", """[{"revision":1}]""", """[{"site":{"objectId":"$id"}}]""",
            write(""), write(""""attributeId":"a""""), write(""""objectId":"x""""),
            write(""""objectId":"$id","attributeId":null"""),
            write(""""objectId":"$id","relationTypeId":"r""""), write(""""objectId":"$id","targetId":"$id""""),
            write(""""objectId":"$id","relationTypeId":"r","targetId":"$id","attributeId":"a""""),
            write(""""objectId":"$id","relationTypeId":"r","targetId":"$id","packageId":"p""""),
            write(""""objectId":"$id","packageId":"p""""), write(""""objectId":"$id","fremd":"a""""),
            write(""""objectId":"$id"""", "null"), write(""""objectId":"$id"""", "\"1\""),
        )
        for (text in damaged) {
            assertThrows<RuntimeException>(text) { ProcessEvidenceJson.decodeOwnWrites(RecordValue.Json(text)) }
        }
    }
}
