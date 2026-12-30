package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.StandReadContribution.Causes
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.engine.QueryForms
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Lokaler Wert und genau ein Pfadziel im Prozess. Nur die beiden gelesenen Formen führen zum Vergleich. */
internal class ProcessEqualityTest {
    private val tenant = TenantId("formen")
    private val scope = TransactionScope.Tenant(tenant)
    private val world = EngineWorld(tenant)
    private val local = UUID(0, 1)
    private val target = UUID(0, 2)
    private val old = PseudonymizedValue("D1.k1." + "A".repeat(43))
    private val next = PseudonymizedValue("D1.k2." + "B".repeat(42) + "A")
    private val other = PseudonymizedValue("D1.k2." + "C".repeat(42) + "A")
    private val shared = EqualityForm("k1", old.form)
    private val rotated = EqualityForm("k2", next.form)
    private val forms = mutableMapOf(
        old.form to listOf(shared), next.form to listOf(shared, rotated), other.form to listOf(EqualityForm("k2", other.form)),
    )
    private val calls = mutableListOf<Pair<UUID, String>>()
    private val views = mutableListOf<Transaction>()
    private var missing: UUID? = null
    private var offline = false
    private val source = PolicyDataSource { tx, requested, restricted ->
        assertEquals(scope, requested)
        assertEquals(null, restricted)
        views += tx
        val base = MemoryPolicyData(null, MemoryDeterminations()).view(tx, requested, restricted)
        object : PolicyReadView by base {
            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = error("aktuelle Form")
            override fun find(typeId: String, objectId: UUID) = error("Objekt")
            override fun valueEqualityForms(
                typeId: String, objectId: UUID, attributeId: String, form: String,
            ): List<EqualityForm>? {
                assertEquals("person" to "secret", typeId to attributeId)
                calls += objectId to form
                if (offline) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                return forms.getValue(form).takeUnless { objectId == missing }
            }
        }
    }
    private val declarations = ProcessDeclarations(listOf(CommandDeclaration("NOTE", listOf(
        FieldDeclaration("same", AttributeType.BOOLEAN, true), FieldDeclaration("different", AttributeType.BOOLEAN, true),
    ), candidate = true)))
    private val snapshot = SchemaSnapshot("person", "", listOf(
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
    ), listOf(RelationDefinition("boss", "person", 0, 1)))
    private val catalog = PackageCatalog(listOf(snapshot), declarations)
    private val stand = catalog.activate(tenant, PACKAGE)
    private val observer = MemoryObservability(null)
    private val engine = ProcessStepEvaluation(
        RuleStands(catalog, declarations, observer = observer), world.objects, world.relations, world.standCauses, source,
        QueryForms { _, _, _, _ -> setOf(old) },
    )
    private val work = engine.withViews(world.memoryUnitOfWork)
    private val original = person(local, next).copy(version = 3)
    private val manager = person(target, old)
    private val candidate = CandidateSubject(original, 3, mapOf("secret" to 2), evaluatedAttributes = emptySet())
    private val expected = mapOf("same" to TypedValue.Bool(true), "different" to TypedValue.Bool(false))

    init {
        work.execute(scope) { tx ->
            for ((instance, actor) in listOf(original to "local", manager to "target")) {
                val form = instance.properties.getValue("secret") as PseudonymizedValue
                world.objects.insert(tx, tenant, instance, mapOf("secret" to forms.getValue(form.form)),
                    mapOf("\$id" to causes(actor), "secret" to causes(actor)))
            }
            world.relations.insert(tx, tenant, RelationInstance(tenant, UUID(0, 3), "boss", local, target, 1), causes("edge"))
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 d) Vergleich auf der früheren Position und auf dem Stand des Schritts
     * @spec SPEC-457 Nr. 5 a) Beide Kandidaten und Beobachtung
     * @spec SPEC-402 Nr. 7 e) Beiträge aus Position und Pfad
     */
    @Test
    fun `gespeicherte Position und Kandidaten tragen den Vergleich samt Lesungen`() = work.execute(scope) { tx ->
        val stored = engine.evaluateWithCauses(tx, tenant, ref("check"), local, emptyMap(), "c")
        assertEquals(true, stored.result.matched)
        val authors = Causes(causes("local", "edge", "target"))
        assertEquals(authors, stored.readCauses.rule?.stands)
        val command = engine.evaluateWithCauses(tx, tenant, ref("note"), local, emptyMap(), "c")
        assertEquals(expected, command.result.values)
        assertEquals(expected.keys.associateWith { authors }, command.readCauses.fields.mapValues { it.value.stands })
        val direct = CandidateRead("person", local, 2, "secret")
        val related = CandidateRead("person", target, 1, "secret")
        val observed = engine.evaluateWithCauses(tx, tenant, ref("check"), candidate, emptyMap(), "c")
        assertEquals(authors, observed.readCauses.rule?.stands)
        assertEquals(listOf(direct), checkNotNull(observed.observed).ruleReads)
        val fields = engine.evaluateWithCauses(tx, tenant, ref("note"), candidate, emptyMap(), "c")
        assertEquals(expected, checkNotNull(fields.observed).inputs.result.values)
        assertEquals(listOf(listOf(direct), listOf(related)), fields.fieldNodes.getValue("same").map { it.reads })
        assertEquals(authors, fields.readCauses.fields.getValue("same").stands)
        val regular = engine.evaluate(tx, tenant, ref("check"), candidate, emptyMap(), "c")
        assertEquals(true, regular.result.matched)
        assertEquals(CandidateDependencies(listOf(direct)), regular.ruleDependencies)
        assertEquals(setOf(local to next.form, target to old.form), calls.toSet())
    }

    /** @spec SPEC-238 Nr. 1 a), d) Eine Sicht für beide Kandidaten, je Feld die Position des Kandidaten */
    @Test
    fun `der Vergleich benutzt die Ereignisposition auch nach einer Zwischenänderung`() {
        val alternate = CandidateSubject(person(local, other).copy(version = 4), 4, evaluatedAttributes = emptySet())
        work.execute(scope) { tx ->
            fun compare(value: CandidateSubject) =
                engine.evaluate(tx, tenant, ref("note"), value, emptyMap(), "c").result.values
            assertEquals(expected, compare(candidate))
            forms[other.form] = listOf(EqualityForm("k1", "D1.k1." + "C".repeat(42) + "A"))
            assertEquals(mapOf("same" to TypedValue.Bool(false), "different" to TypedValue.Bool(true)), compare(alternate))
            assertEquals(expected, compare(candidate))
            assertEquals(1, views.size)
            assertSame(tx, views.single())
            assertEquals(listOf(next, other, next).flatMap { listOf(local to it.form, target to old.form) }.let {
                it.chunked(2).flatMap { pair -> pair + pair }
            }, calls)
        }
    }

    /** @spec SPEC-238 Nr. 1 e) Ohne gemeinsamen lesbaren Schlüssel bleibt der Vergleich offen. */
    @Test
    fun `vernichteter gemeinsamer Schluessel auch bei noch gespeicherter Form`() {
        forms[next.form] = listOf(rotated)
        for (remaining in listOf(listOf(shared), emptyList())) {
            forms[old.form] = remaining
            failure(ErrorCode.EVALUATION_ERROR)
        }
    }

    /** @spec SPEC-238 Nr. 1 d) Verschwundenes Objekt am Anfang und zwischen den Lesungen */
    @Test
    fun `Loeschung nach dem Lesen ist ein Konflikt`() {
        for (id in listOf(local, target)) {
            missing = id
            val failed = assertThrows<TransactionFailed> { stored() }
            assertEquals(TransactionFailed.Kind.CONFLICT, failed.kind)
        }
        missing = null
        assertEquals(true, stored())
        val failure = assertThrows<BlfException> {
            work.execute(scope) { tx -> engine.evaluate(tx, tenant, ref("check"), UUID(0, 9), emptyMap(), "c") }
        }
        assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
    }

    /** @spec SPEC-238 Nr. 1 e), f) Fehlender Wert und Token erfordern keine Sicht. */
    @Test
    fun `fehlender Wert und Token gehen der Lesung vor`() {
        offline = true
        val token = PseudonymizedValue("T1." + "A".repeat(43))
        val second = PseudonymizedValue("T1." + "B".repeat(42) + "A")
        fun recorded(left: PseudonymizedValue?, right: PseudonymizedValue?) = work.execute(scope) { tx ->
            field(tx, person(local, left), person(target, right))
        }
        assertEquals(TypedValue.Bool(true), recorded(token, token))
        assertEquals(TypedValue.Bool(false), recorded(token, second))
        for ((left, right) in listOf(token to old, old to token, null to old, next to null, null to null)) {
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { recorded(left, right) }.code)
        }
        assertEquals(emptyList<Transaction>(), views)
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (2) Beide gespeicherten Werte, mit damaliger Form
     * @spec SPEC-457 Nr. 6 h)
     * @spec SPEC-238 Nr. 1 a), d), e), f)
     */
    @Test
    fun `erneute Auswertung nutzt beide gespeicherten Formen und gibt den Ausfall weiter`() {
        fun compare() = work.execute(scope) { tx -> field(tx, person(local, old), person(target, next)) }
        assertEquals(TypedValue.Bool(true), compare())
        assertEquals(listOf(local to old.form, target to next.form), calls)
        forms[next.form] = listOf(EqualityForm("k1", "D1.k1." + "C".repeat(42) + "A"))
        assertEquals(TypedValue.Bool(false), compare())
        forms[next.form] = listOf(rotated)
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { compare() }.code)
        offline = true
        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, assertThrows<BlfException> { compare() }.code)
    }

    /**
     * Die Deklaration nennt ein geschütztes Feld. Die frühere Objektversion und das Pfadziel tragen gleichen
     * Klartext. Weder die direkte Position noch das Pfadziel darf damit am Vergleich teilnehmen.
     *
     * @spec SPEC-457 Nr. 6 h) O2
     * @spec SPEC-238 Nr. 1 e)
     */
    @Test
    fun `gespeicherter Klartext bleibt nach dem Wechsel der Deklaration ohne Form`() = work.execute(scope) { tx ->
        val text = mapOf("secret" to TypedValue.Text("vorher"))
        val here = original.copy(properties = text)
        val there = manager.copy(properties = text)
        for ((direct, related) in listOf(here to there, here to manager, original to there)) {
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { field(tx, direct, related) }.code)
        }
        fun recorded(peer: ObjectInstance) = engine.evaluateRecorded(tx, tenant, ref("note"), "same",
            RecordedFieldInputs(here, mapOf(listOf("boss") to listOf(peer)), emptyMap(), setOf("secret")))
        assertEquals(TypedValue.Bool(true), recorded(manager))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { recorded(there) }.code)
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { recorded(here) }.code)
    }

    /** @spec SPEC-238 Nr. 1 a), f) Die Sicht endet auch nach einem abgebrochenen Vergleich. */
    @Test
    fun `jeder Versuch liest seine eigene Sicht`() {
        offline = true
        failure(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        offline = false
        assertEquals(true, stored())
        assertEquals(true, stored())
        assertEquals(3, views.distinct().size)
    }

    /**
     * @spec SPEC-238 Nr. 1 b), f) Log und Fehlermeldung ohne Wert und Schlüsselkennung
     * @spec SPEC-235 Nr. 3
     */
    @Test
    fun `beschaedigte Form meldet nur Ort und Fehler am Prozessfeld`() {
        val damaged = PseudonymizedValue("D1.vertraulich.kaputt")
        val failure = assertThrows<BlfException> {
            work.execute(scope) { tx -> field(tx, person(local, damaged), manager) }
        }
        val expectedCode = ErrorCode.PSEUDONYMIZATION_UNAVAILABLE
        assertEquals(expectedCode to expectedCode.name, failure.code to failure.message)
        observer.export()
        val message = observer.received().filterIsInstance<ReceivedSignal.Log>().single()
        assertEquals(mapOf(
            "operation" to "rule.evaluate", "code" to expectedCode.name, "tenant_id" to tenant.value,
            "type_id" to "person", "object_id" to local.toString(), "attribute_id" to "secret",
        ), message.fields)
        assertEquals(false, "vertraulich" in message.message)
        assertEquals(emptyList<Transaction>(), views)
    }

    private fun field(tx: Transaction, owner: ObjectInstance, boss: ObjectInstance) =
        engine.evaluateRecorded(tx, tenant, ref("note"), "same",
            RecordedFieldInputs(owner, mapOf(listOf("boss") to listOf(boss)), emptyMap(), evaluatedAttributes = emptySet()))

    private fun stored() = work.execute(scope) { tx ->
        engine.evaluate(tx, tenant, ref("check"), local, emptyMap(), "c").matched
    }

    private fun failure(code: ErrorCode) = assertEquals(code, assertThrows<BlfException> { stored() }.code)

    private fun ref(step: String) = StepRef(stand.packageId, stand.version, stand.digest, "read", step)

    private fun person(id: UUID, secret: PseudonymizedValue?) = ObjectInstance(
        tenant, id, "person", "", 1, if (secret == null) emptyMap() else mapOf("secret" to secret),
    )

    private fun causes(vararg actors: String) =
        CauseSet.of(setOf(CauseOrigin.COMMAND), actors.map { ActorRecord("iss", it) }.toSet())

    private companion object {
        const val HERE = """{"op":"attr","source":"resource","name":"secret"}"""
        const val THERE = """{"op":"attr","source":"resource","name":"secret","path":["boss"]}"""
        const val EQUAL = """{"op":"eq","args":[$HERE,$THERE]}"""
        const val PACKAGE = """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["person"],
            "rules":[{"ruleId":"r","typeId":"person","when":$EQUAL,
              "effect":{"kind":"DECIDE","decision":"YES","explanation":"ok"}}],
            "processes":[{"id":"read","trigger":{"eventType":"ObjectChanged.v2","typeId":"person"},
              "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"r"},
                {"stepId":"note","type":"APPLY_COMMAND","commandType":"NOTE","fields":{
                  "same":$EQUAL,"different":{"op":"ne","args":[$HERE,$THERE]}}}]}]}"""
    }
}
