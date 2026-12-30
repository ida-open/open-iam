package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class ProtectedCalculationTest : RecalculationFixture() {
    private val tx = object : Transaction { override val scope = TransactionScope.Tenant(a) }
    private val local = UUID(1, 1)
    private val remote = UUID(1, 2)
    private val old = PseudonymizedValue("D1.old." + "A".repeat(43))
    private val new = PseudonymizedValue("D1.new." + "B".repeat(42) + "A")
    private val same = EqualityForm("old", old.form)
    private val different = EqualityForm("old", "D1.old." + "C".repeat(42) + "A")
    private val rotated = EqualityForm("new", new.form)
    private val data = StubCatalog(listOf(SchemaSnapshot("person", "", listOf(
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        PropertyDefinition("known", DataType.BOOLEAN, calculated = true),
        PropertyDefinition("other", DataType.BOOLEAN, calculated = true),
    ), emptyList())))
    private val records = mutableListOf<LogEntry>()
    private val observer = object : ObservabilityPort {
        override fun currentTraceContext(): TraceContext? = null
        override fun startSpan(span: SpanStart): Span = error("Span")
        override fun count(name: String, delta: Long, attributes: Map<String, String>) = Unit
        override fun record(name: String, value: Double, attributes: Map<String, String>) = Unit
        override fun gauge(name: String, read: () -> List<Sample>): Registration = error("gauge")
        override fun log(entry: LogEntry) { records += entry }
    }

    private val rules = RuleStands(data, ProcessDeclarations(emptyList()), observer = observer)
    private val here = Expr.Attr("secret")
    private val path = listOf("manager")
    private val there = Expr.Attr("secret", path)
    private val comparison = Expr.Call("eq", listOf(here, there))

    private fun person(id: UUID, value: ObjectValue?) =
        ObjectInstance(a, id, "person", "", 1, value?.let { mapOf("secret" to it) }.orEmpty())

    private fun compare(
        left: ObjectValue? = old,
        right: ObjectValue? = new,
        expr: Expr = comparison,
        budget: ExpressionBudget = EngineLimits().budget(),
        read: (ProtectedEquality.Stored) -> List<EqualityForm>? = { error("Lesung") },
    ): ObjectValue? {
        val target = person(remote, right)
        val route = ResolvedRelationPath(listOf(target), ExpressionBudget.sizeOf(target, emptySet()))
        return Evaluator.evaluate(expr, person(local, left), mapOf(path to route), budget = budget,
            equality = ProtectedEquality(rules, read = read))
    }

    /**
     * @spec SPEC-238 Nr. 1 a), d), e) Gemeinsamer lesbarer Schlüssel und genaue Wertposition
     */
    @Test
    fun `gleicher und verschiedener Text mit und ohne Schluesselwechsel`() {
        for (target in listOf(old, new)) {
            for (op in listOf("eq", "ne")) {
                for (shared in listOf(same, different)) {
                    val seen = mutableListOf<Pair<UUID, String>>()
                    val result = compare(right = target, expr = Expr.Call(op, listOf(here, there))) {
                        seen += it.resource.id to it.value.form
                        if (it.resource.id == local) listOf(same) else listOf(rotated, shared)
                    }
                    assertEquals(TypedValue.Bool((op == "eq") == (shared == same)), result)
                    assertEquals(listOf(local to old.form, remote to target.form), seen)
                }
            }
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 e) kein gemeinsamer Schlüssel, auch beim Vergleich mit sich selbst
     */
    @Test
    fun `auch eq am selben Attribut braucht eine lesbare Form`() {
        for (op in listOf("eq", "ne")) {
            val expr = Expr.Call(op, listOf(here, here))
            assertEquals(TypedValue.Bool(op == "eq"), compare(expr = expr) { listOf(same) })
            val failure = assertThrows<BlfException> { compare(expr = expr) { emptyList() } }
            assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        }
        for (forms in listOf(listOf(rotated), emptyList())) {
            val failure = assertThrows<BlfException> {
                compare { if (it.resource.id == local) listOf(same) else forms }
            }
            assertEquals(ErrorCode.EVALUATION_ERROR, failure.code)
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 e), f) Vorrang fehlender Werte, Prüfung ohne Formen
     * @spec SPEC-460 Nr. 10 a) Fehlendes Argument von eq
     */
    @Test
    fun `eine Luecke und die Existenzprobe brauchen keinen Schluessel`() {
        val failed: (ProtectedEquality.Stored) -> List<EqualityForm> = { throw BlfException(ErrorCode.POLICY_UNAVAILABLE) }
        assertNull(compare(left = null, read = failed))
        assertNull(compare(right = null, read = failed))
        assertNull(compare(null, null, read = failed))
        assertEquals(TypedValue.Bool(true), compare(expr = Expr.Call("exists", listOf(there)), read = failed))
        assertEquals(TypedValue.Bool(true), compare(right = null, expr = Expr.Call("isNull", listOf(there)), read = failed))
    }

    /** @spec SPEC-238 Nr. 1 T1 und T1 sowie zwei unterschiedliche Arten und ein Wert ohne Form */
    @Test
    fun `Token entscheiden allein ueber ihre Form und gemischte Arten sind ein Fehler`() {
        val token = PseudonymizedValue("T1." + "A".repeat(43))
        assertEquals(TypedValue.Bool(true), compare(token, token))
        assertEquals(TypedValue.Bool(false), compare(token, PseudonymizedValue("T1." + "C".repeat(42) + "A")))
        for (value in listOf(token, TypedValue.Text("x"))) {
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { compare(right = value) }.code)
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 d) und f) Gelöschtes Objekt, Schlüsselausfall und Speicherfehler
     * @spec SPEC-235 Nr. 3 Beschädigte Form beendet die Auswertung ohne den Wert in der Meldung
     */
    @Test
    fun `die Auswertung trennt Konflikt Speicher und Pseudonymisierung`() {
        val failed = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        assertSame(failed, assertThrows<TransactionFailed> { compare { throw failed } })
        assertEquals(TransactionFailed.Kind.CONFLICT, assertThrows<TransactionFailed> { compare { null } }.kind)
        val unavailable = ErrorCode.PSEUDONYMIZATION_UNAVAILABLE
        val error = assertThrows<BlfException> { compare { throw BlfException(ErrorCode.POLICY_UNAVAILABLE, "intern") } }
        assertEquals(unavailable to unavailable.name, error.code to error.message)
        for (bad in listOf("D1.old.falsch", "T1.xyz", "X1.test")) {
            val damaged = assertThrows<BlfException> { compare(right = PseudonymizedValue(bad)) }
            assertEquals(unavailable to unavailable.name, damaged.code to damaged.message)
            val fields = records.removeAt(0).fields
            assertEquals(mapOf(
                "operation" to "rule.evaluate", "code" to unavailable.name, "tenant_id" to a.value,
                "type_id" to "person", "object_id" to remote.toString(), "attribute_id" to "secret",
            ), fields)
            assertEquals(emptyList<LogEntry>(), records)
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 f) Fehler erst beim Vergleich
     * @spec SPEC-460 Nr. 10 b) Beide Zweige und beide Operanden werden ausgewertet
     */
    @Test
    fun `auch im ausgelassenen Zweig wird verglichen und der erste Pfadfehler geht vor`() {
        val no = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(false))
        for (expr in listOf(Expr.Call("if", listOf(no, comparison, no)), Expr.Call("and", listOf(no, comparison)))) {
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { compare(expr = expr) { emptyList() } }.code)
        }
        val failed = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        val paths = mapOf(path to ResolvedRelationPath(emptyList(), 0, failed))
        val expr = Expr.Call("and", listOf(Expr.Call("exists", listOf(there)), Expr.Call("eq", listOf(here, here))))
        assertSame(failed, assertThrows<TransactionFailed> {
            Evaluator.evaluate(expr, person(local, old), paths, equality = ProtectedEquality(rules) { error("zu früh") })
        })
    }

    /**
     * @spec SPEC-238 Nr. 1 f) Formenlesen verbraucht weder Schritte noch Bytes noch Laufzeit
     * @spec SPEC-043 Exakte Schranken der Rechnung einschließlich beider Zeitanteile
     */
    @Test
    fun `Zeit der Lesung ist frei und die vorherige Zeit bleibt verbraucht`() {
        val bytes = (old.form.length + new.form.length).toLong()
        val yes = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(true))
        val expr = Expr.Call("and", listOf(comparison, yes))
        fun run(steps: Int, size: Long, afterRead: Long): ObjectValue? {
            var ticks = 0L
            var read = false
            val limits = EngineLimits(maxSteps = steps, maxInputBytes = size, maxDuration = 1) { ticks }
            // Sechs Schritte bis zum Vergleich, danach ein Schritt für das zweite Argument von and.
            val budget = limits.budget { ticks += if (read) afterRead else 100_000L }
            return compare(expr = expr, budget = budget) {
                ticks += 9_000_000L
                read = true
                listOf(same)
            }
        }
        assertEquals(TypedValue.Bool(true), run(7, bytes, 400_000))
        assertEquals("maxInputBytes", assertThrows<EvaluationBudgetExceeded> { run(7, bytes - 1, 0) }.limit)
        assertEquals("maxSteps", assertThrows<EvaluationBudgetExceeded> { run(6, bytes, 0) }.limit)
        assertEquals(ErrorCode.EVALUATION_TIMEOUT, assertThrows<BlfException> { run(7, bytes, 400_001) }.code)
    }

    private var forms: (String) -> List<EqualityForm> = { listOf(same) }
    private var views = 0
    private var persisted = person(local, old)
    private var preparationTx: Transaction? = null
    private val source = PolicyDataSource { transaction, scope, restricted ->
        assertSame(preparationTx ?: tx, transaction)
        if (preparationTx != null) assertNull(restricted)
        assertEquals(TransactionScope.Tenant(a), scope)
        assertEquals(transaction.scope, scope)
        views++
        object : PolicyReadView {
            override val scope = scope
            override val transaction = transaction
            override fun find(typeId: String, objectId: UUID) =
                persisted.takeIf { it.typeId == typeId && it.id == objectId }
            override fun page(typeId: String, after: UUID?, limit: Int) = error("page")
            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = error("count")
            override fun relations(
                relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
            ): List<ViewRelation> = emptyList()

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = error("equalityForms")

            override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
                List<EqualityForm> {
                assertEquals(Triple("person", local, "secret"), Triple(typeId, objectId, attributeId))
                assertEquals(a, (transaction.scope as TransactionScope.Tenant).tenantId)
                return forms(form)
            }
        }
    }

    private fun activate() {
        val fields = listOf("known" to "eq", "other" to "ne").joinToString { (id, op) ->
            """{"ruleId":"$id","typeId":"person","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"$id","value":{"op":"$op","args":[{"op":"attr","source":"resource","name":"secret"},
                {"op":"attr","source":"resource","name":"secret"}]}}}"""
        }
        data.activate(a, """{"formatVersion":"1","packageId":"vergleich","version":"1",
            "schemaRefs":["person"],"rules":[$fields]}""")
    }

    private fun worker(): RecalculationRunner {
        val writer = ObjectComponent(
            unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state), audit, data,
            emptyList(), clock, recalculation = RecalculationScheduler(rules, jobs, clock),
            ledger = InMemoryLedger(state), counters = SharedCounter, standCauses = InMemoryStandCauses(state),
        )
        val targets = object : ObjectStore by objects {
            override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean):
                ObjectInstance? {
                if (!forUpdate) preparationTx = tx
                return objects.find(tx, tenantId, typeId, objectId, forUpdate)
            }
        }
        return RecalculationRunner(
            unitOfWork, InMemoryTenants(tenantStates), jobs, targets, rules, writer, clock, SharedCounter, noRights,
            maxAttempts = 2, evaluation = source,
        )
    }

    private fun prepareJob() {
        activate()
        val instance = person(local, old)
        unitOfWork.execute(TransactionScope.Tenant(a)) { objects.insertFixture(it, a, instance) }
        val job = RecalculationJob(
            a, UUID(1, 3), local, "person", RuleVersion("vergleich", "1"), RecalculationCause.Change(local), 1,
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), RecalculationStatus.PENDING, 0, now, 0, null,
        )
        state.jobs[a to job.jobId] = job
    }

    /**
     * @spec SPEC-238 Nr. 1 a), d), e) Beide Regeln teilen die Sicht und schreiben dasselbe Ergebnis wie der Vergleich
     */
    @Test
    fun `der Auftrag liest nur seine beiden Werte auf einer Sicht`() {
        prepareJob()
        val seen = mutableListOf<String>()
        forms = { seen += it; listOf(same) }
        worker().runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
        val current = state.objects.getValue(Triple(a, "person", local))
        assertEquals(TypedValue.Bool(true), current.properties["known"])
        assertEquals(TypedValue.Bool(false), current.properties["other"])
        assertEquals(2L, current.version)
        assertEquals(setOf(old.form), seen.toSet())
        assertEquals(1, views)
    }

    /**
     * @spec SPEC-238 Nr. 1 f) Ausfall zählt einen Versuch
     * @spec SPEC-004 d) bis f) Keine Teilwirkung, Quarantäne und erneute Ausführung
     */
    @Test
    fun `der Schluesselausfall verbraucht alle Versuche bis zur Quarantaene`() {
        prepareJob()
        val worker = worker()
        forms = { throw BlfException(ErrorCode.POLICY_UNAVAILABLE) }
        for (status in listOf(RecalculationStatus.PENDING, RecalculationStatus.QUARANTINED)) {
            worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
            val job = jobsOf(a).single()
            assertEquals(status, job.status)
            assertEquals(views, job.attempts)
            assertEquals(person(local, old), state.objects.getValue(Triple(a, "person", local)))
            now = now.plusSeconds(301)
        }
        val failed = jobsOf(a).single()
        state.jobs[a to failed.jobId] = failed.copy(status = RecalculationStatus.PENDING, attempts = 0, nextRunAt = now)
        forms = { listOf(same) }
        worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
        assertEquals(TypedValue.Bool(true), state.objects.getValue(Triple(a, "person", local)).properties["known"])
    }

    private fun preview(
        next: PseudonymizedValue,
        changed: List<EqualityForm>?,
        create: Boolean = false,
    ): PreviewValues {
        val subject = RuleGraphCalculationPreview(
            rules, data, InMemoryObjects(state), UnusedRelations, RuleGraphCalculationPreviewTest.NoOpenJobs,
            source, { _, _, links -> links.map { false } },
        )
        val after = persisted.copy(version = 2, properties = persisted.properties + ("secret" to next))
        val change = PlannedObjectChange(persisted.takeUnless { create }, after,
            changed?.let { mapOf("secret" to it) }.orEmpty())
        val selected = PreviewSelection(setOf(CalculatedAttributeRef("person", "known")), emptySet(), 1_000)
        val result = subject.preview(tx, a, PlannedChange(listOf(change), emptyList()), selected)
        return (result as PreviewResult.Values).entries.single().all
    }

    /**
     * @spec SPEC-238 Nr. 1 a), c) Formen des geschriebenen Werts vor gespeichertem Stand
     * @spec SPEC-388 Nr. 1 d) Anlage und Änderung eines pseudonymisierten Werts
     */
    @Test
    fun `im Nachherbild gelten die neuen Formen bei Anlage und Aenderung`() {
        activate()
        val seen = mutableListOf<String>()
        forms = { seen += it; listOf(same) }
        val yes = TypedValue.Bool(true)
        assertEquals(PreviewValues(yes, yes), preview(new, listOf(rotated)))
        assertEquals(listOf(old.form), seen)
        seen.clear()
        assertEquals(PreviewValues(null, yes), preview(new, listOf(rotated), create = true))
        assertEquals(emptyList<String>(), seen)
        val after = persisted.copy(version = 2, properties = persisted.properties + ("known" to yes))
        val change = PlannedObjectChange(persisted, after, emptyMap())
        val view = MutationReadView(source.view(tx, tx.scope, null), a, PlannedChange(listOf(change), emptyList()), true)
        assertEquals(listOf(same), view.calculationForms("person", local, "secret", old.form))
        assertEquals(listOf(old.form), seen)
    }

    /**
     * @spec SPEC-388 Nr. 1 d) Auswertungsfehler behält den alten Wert, beschädigte Form und Schlüsselausfall brechen ab
     */
    @Test
    fun `unentscheidbar behaelt den alten Wert Ausfall beendet die Vorschau`() {
        activate()
        val no = TypedValue.Bool(false)
        persisted = persisted.copy(properties = persisted.properties + ("known" to no))
        forms = { emptyList() }
        assertEquals(PreviewValues(no, no), preview(new, null))
        forms = { throw BlfException(ErrorCode.POLICY_UNAVAILABLE) }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { preview(new, listOf(rotated)) }.code)
        forms = { listOf(same) }
        val invalid = PseudonymizedValue("D1.missing")
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { preview(invalid, listOf(rotated)) }.code)
    }
}
