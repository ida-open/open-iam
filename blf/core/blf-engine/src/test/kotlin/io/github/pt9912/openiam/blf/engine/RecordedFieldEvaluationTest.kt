package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Lesungen je `attr`-Knoten eines `UPDATE_OBJECT` am geladenen Prozessstand und die erneute Auswertung eines Felds
 * allein auf solchen Eingaben. Nach [closed] scheitert jeder Zugriff auf Objekte und Relationen.
 */
internal class RecordedFieldEvaluationTest {
    private val tenant = TenantId("notes")
    private val id = UUID(0, 12)
    private val state = InMemoryState().apply { tenants += tenant }
    private val catalog = StubCatalog(listOf(NOTE_TYPE, UNIT_TYPE))
    private val stand = catalog.activate(tenant, PACKAGE, DECLARATIONS)
    private val named = unit(1, 3, "a")
    private val unnamed = unit(2, 5, null)
    private val edges = mutableMapOf(
        "note_units" to listOf(named, unnamed, named), "note_unit" to listOf(named), "note_none" to emptyList(),
    )
    private var closed = false
    private val evaluator = ProcessStepEvaluation(
        RuleStands(catalog, DECLARATIONS),
        object : ObjectStore by InMemoryObjects(state) {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ): ObjectInstance? {
                check(!closed)
                return listOf(named, unnamed).single { it.id == objectId }
            }
        },
        object : RelationStore by UnusedRelations {
            override fun bySource(
                tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
            ): List<RelationInstance> {
                check(!closed)
                return edges.getValue(relationTypeId).mapIndexed { index, target ->
                    RelationInstance(tenantId, UUID(1, index.toLong()), relationTypeId, sourceId, target.id, 1)
                }
            }
        },
        InMemoryStandCauses(state), ids = { UUID(0, 34) },
    )
    private val subject = CandidateSubject(
        ObjectInstance(tenant, id, NOTE, "1", 4, mapOf(
            "title" to TypedValue.Text("t"), "number" to TypedValue.Integer(7),
            "moment" to ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00.123456789Z")),
        )),
        4, mapOf("title" to 3),
        evaluatedAttributes = emptySet(),
    )

    /**
     * @spec SPEC-124 expressionPath je Stufe ab 0 und reads je erreichtem Weg
     * @spec SPEC-401 Nr. 4 a) (2)
     */
    @Test
    fun `jeder Knoten nennt seinen Pfad und je Weg eine Lesung`() = transaction { tx ->
        val nodes = nodes(tx)
        val title = CandidateRead(NOTE, id, 3, "title")
        fun name(unit: ObjectInstance) = CandidateRead(UNIT, unit.id, unit.version, "name")
        fun read(field: String) = nodes.getValue("properties.$field").map { it.expressionPath to it.reads }

        assertEquals(listOf("" to listOf(title)), read("root"))
        assertEquals(listOf("args[0]" to listOf(CandidateRead(NOTE, id, 4, "missing")), "args[1].args[0]" to listOf(title)),
            read("nested"))
        assertEquals(listOf("args[0]" to listOf(title), "args[1]" to listOf(title)), read("twice"))
        assertEquals(listOf("args[0]" to listOf(name(named), name(unnamed), name(named))), read("ways"))
        assertEquals(listOf("args[0]" to emptyList(), "args[1]" to listOf(title)), read("none"))
        assertEquals(emptyList<Any>(), read("literal"))
        assertEquals(listOf("" to listOf(CandidateRead(NOTE, id, 4, "${'$'}id"))),
            nodes.getValue("objectId").map { it.expressionPath to it.reads })
    }

    /**
     * Die erneute Auswertung ergibt je Feld den Wert des Schritts, ohne Objekte oder Relationen zu lesen; ein Zeitpunkt
     * und eine ganze Zahl an einem `DECIMAL`-Attribut stehen in ihrer gespeicherten Form.
     *
     * @spec SPEC-401 Nr. 4 a) (2) erneute Auswertung aus gespeicherten Eingaben
     * @spec SPEC-401 Nr. 1 e) (5)
     */
    @Test
    fun `gespeicherte Eingaben ergeben den Wert des Schritts ohne Lesung`() = transaction { tx ->
        val step = evaluator.evaluateWithCauses(tx, tenant, ref(), subject, emptyMap(), "note").observed!!.inputs.result
        closed = true
        val recorded = FIELDS.keys.associateWith { evaluator.evaluateRecorded(tx, tenant, ref(), "properties.$it", inputs(it)) }
        val stored = setOf("exact", "instant")
        assertEquals(FIELDS.keys.filter { it !in stored }.associateWith { step.values.getValue("properties.$it") },
            recorded.filterKeys { it !in stored })
        assertEquals(TypedValue.Integer(2), recorded["ways"])
        assertEquals(TypedValue.Text("a"), recorded["single"])
        assertEquals(ObjectValue.Decimal(BigDecimal.valueOf(7)), recorded["exact"])
        assertEquals(ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00.123456Z")), recorded["instant"])
    }

    /**
     * Fehlender Wert, unbekanntes Feld, unbekannter Pfad, falscher Zieltyp, mehrere Ziele eines einfachen Pfads
     * ergeben keinen Wert.
     *
     * @spec SPEC-401 Nr. 4 a) (2)
     */
    @Test
    fun `Eingaben ohne Wert sind ein Auswertungsfehler`() = transaction { tx ->
        fun fails(field: String, inputs: RecordedFieldInputs) = assertEquals(ErrorCode.EVALUATION_ERROR,
            assertThrows<BlfException>(field) { evaluator.evaluateRecorded(tx, tenant, ref(), field, inputs) }.code)
        fun paths(vararg paths: Pair<String, List<ObjectInstance>>) =
            RecordedFieldInputs(subject.instance, paths.associate { listOf(it.first) to it.second }, emptyMap(), evaluatedAttributes = emptySet())
        fails("properties.root", RecordedFieldInputs(subject.instance.copy(properties = emptyMap()), emptyMap(), emptyMap(), evaluatedAttributes = emptySet()))
        fails("properties.unknown", paths())
        fails("properties.single", paths("note_unit" to listOf(named), "unknown" to listOf(named)))
        fails("properties.single", paths("note_unit" to listOf(subject.instance)))
        fails("properties.single", paths("note_unit" to listOf(named, named)))
        assertEquals(TypedValue.Text("z"), evaluator.evaluateRecorded(tx, tenant, ref(), "properties.masked", paths()))
    }

    /**
     * Ein Pfad des Ausdrucks ohne Eintrag ist ein Fehler, auch wenn ein anderes Argument den Wert ergäbe; eine leere
     * Liste ist ein Pfad ohne erreichtes Objekt.
     *
     * @spec SPEC-457 Nr. 6 h) fehlender Pfad
     */
    @Test
    fun `ein Pfad ohne Eintrag in den Eingaben ist ein Auswertungsfehler`() = transaction { tx ->
        fun recorded(paths: Map<List<String>, List<ObjectInstance>>) =
            evaluator.evaluateRecorded(tx, tenant, ref(), "properties.none", RecordedFieldInputs(subject.instance, paths, emptyMap(), evaluatedAttributes = emptySet()))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { recorded(emptyMap()) }.code)
        assertEquals(TypedValue.Text("t"), recorded(mapOf(listOf("note_none") to emptyList())))
    }

    /**
     * Je eigener Lauf gehört das auslösende Objekt oder eines von mehreren Endobjekten einem anderen Mandanten; mit
     * denselben Eingaben des eigenen Mandanten ergibt das Feld seinen Wert.
     *
     * @spec SPEC-457 Nr. 6 h) Mandant der übergebenen Objekte
     */
    @Test
    fun `ein Objekt eines anderen Mandanten in den Eingaben ist ein Auswertungsfehler`() = transaction { tx ->
        fun recorded(owner: ObjectInstance, target: ObjectInstance) = evaluator.evaluateRecorded(tx, tenant, ref(),
            "properties.ways", RecordedFieldInputs(owner, mapOf(listOf("note_units") to listOf(named, target)), emptyMap(), evaluatedAttributes = emptySet()))
        val foreign = TenantId("fremd")
        assertEquals(TypedValue.Integer(1), recorded(subject.instance, unnamed))
        for ((owner, target) in listOf(subject.instance.copy(tenantId = foreign) to unnamed,
            subject.instance to unnamed.copy(tenantId = foreign))) {
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { recorded(owner, target) }.code)
        }
    }

    private fun nodes(tx: Transaction): Map<String, List<CandidateNodeReads>> =
        evaluator.evaluateWithCauses(tx, tenant, ref(), subject, emptyMap(), "note").fieldNodes

    private fun inputs(field: String) = RecordedFieldInputs(subject.instance, when (field) {
        "ways" -> mapOf(listOf("note_units") to listOf(named, unnamed, named))
        "single" -> mapOf(listOf("note_unit") to listOf(named))
        "none" -> mapOf(listOf("note_none") to emptyList())
        else -> emptyMap()
    }, emptyMap(), evaluatedAttributes = emptySet())

    private fun unit(number: Long, version: Long, name: String?) = ObjectInstance(
        tenant, UUID(2, number), UNIT, "1", version, listOfNotNull(name?.let { "name" to TypedValue.Text(it) }).toMap(),
    )

    private fun ref() = StepRef(stand.packageId, stand.version, stand.digest, "note_process", "write")

    private fun transaction(block: (Transaction) -> Unit) =
        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant), block)

    private companion object {
        const val NOTE = "note"
        const val UNIT = "unit"
        val TEXTS = listOf("title", "missing", "root", "nested", "twice", "none", "single", "literal")
        val NOTE_TYPE = SchemaSnapshot(NOTE, "", TEXTS.map { PropertyDefinition(it, DataType.TEXT) } + listOf(
            PropertyDefinition("number", DataType.INTEGER), PropertyDefinition("ways", DataType.INTEGER),
            PropertyDefinition("exact", DataType.DECIMAL, decimal = DecimalDefinition(10, 2)),
            PropertyDefinition("moment", DataType.DATETIME), PropertyDefinition("instant", DataType.DATETIME),
            PropertyDefinition("masked", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        ), listOf(
            RelationDefinition("note_units", UNIT, 0, null), RelationDefinition("note_unit", UNIT, 0, 1),
            RelationDefinition("note_none", UNIT, 0, 1),
        ))
        val UNIT_TYPE = SchemaSnapshot(UNIT, "", listOf(PropertyDefinition("name", DataType.TEXT)), emptyList())
        val DECLARATIONS = ProcessDeclarations(listOf(CommandDeclaration("UPDATE_OBJECT", listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, true), FieldDeclaration("objectId", AttributeType.UUID, true),
        ), candidate = true)))

        fun attr(name: String, path: String? = null) = """{"op":"attr","source":"resource","name":"$name"""" +
            path?.let { ""","path":["$it"]""" }.orEmpty() + "}"

        fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString(",")}]}"""
        val LITERAL = """{"op":"literal","type":"TEXT","value":"z"}"""
        val FIELDS = mapOf(
            "root" to attr("title"),
            "nested" to call("coalesce", attr("missing"), call("concat", attr("title"), LITERAL)),
            "twice" to call("concat", attr("title"), attr("title")),
            "ways" to call("size", attr("name", "note_units")),
            "none" to call("coalesce", attr("name", "note_none"), attr("title")),
            "single" to attr("name", "note_unit"),
            "literal" to LITERAL,
            "exact" to attr("number"),
            "instant" to attr("moment"),
        )
        val PACKAGE = """{"formatVersion":"1","packageId":"recorded","version":"1","schemaRefs":["note","unit"],"rules":[],
            "processes":[{"id":"note_process","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},"steps":[
            {"stepId":"write","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
            "typeId":{"op":"literal","type":"TEXT","value":"note"},"objectId":${attr("${'$'}id")},
            "properties":{"masked":$LITERAL,${FIELDS.entries.joinToString(",") { "\"${it.key}\":${it.value}" }}}}}]}]}"""
    }
}
