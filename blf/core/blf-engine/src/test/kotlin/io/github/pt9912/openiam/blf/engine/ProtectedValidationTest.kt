package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.Span
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TraceContext
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Lesesicht der konkreten Positionen im vorbereiteten Testbestand. Jeder weitere Leseweg bricht den Fall. */
internal class ValidationData : ObservabilityPort {
    val records = mutableListOf<LogEntry>()
    val reads = mutableListOf<Pair<UUID, String>>()
    val forms = mutableMapOf<String, List<EqualityForm>>()
    var offline = false
    var views = 0
    var lastRead: Transaction? = null

    val source = PolicyDataSource { tx, requested, restricted ->
        assertSame(lastRead, tx)
        assertEquals(TransactionScope.Tenant(io.github.pt9912.openiam.blf.api.TenantId("validation")), requested)
        assertEquals(requested, tx.scope)
        assertEquals(null, restricted)
        views++
        object : PolicyReadView {
            override val scope = requested
            override val transaction = tx
            override fun find(typeId: String, objectId: UUID) = error("find")
            override fun page(typeId: String, after: UUID?, limit: Int) = error("page")
            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = error("count")
            override fun relations(
                relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
            ) = error("relations")

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) = error("equalityForms")
            override fun valueEqualityForms(
                typeId: String, objectId: UUID, attributeId: String, form: String,
            ): List<EqualityForm> {
                assertEquals("article" to "secret", typeId to attributeId)
                reads += objectId to form
                if (offline) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                return forms.getValue(form)
            }
        }
    }

    override fun currentTraceContext(): TraceContext? = null
    override fun startSpan(span: SpanStart): Span = error("Span")
    override fun count(name: String, delta: Long, attributes: Map<String, String>) = Unit
    override fun record(name: String, value: Double, attributes: Map<String, String>) = Unit
    override fun gauge(name: String, read: () -> List<Sample>): Registration = error("gauge")
    override fun log(entry: LogEntry) { records += entry }
}

internal class ProtectedValidationTest : ProcessValidationFixture(probe = ValidationData()) {
    private val data = checkNotNull(probe)
    private val previous = "kPrevious"
    private val current = "kCurrent"
    private val old = PseudonymizedValue("D1.$previous." + "A".repeat(43))
    private val changed = PseudonymizedValue("D1.$current." + "B".repeat(42) + "A")
    private val token = PseudonymizedValue("T1." + "C".repeat(42) + "A")
    private val shared = EqualityForm(previous, old.form)
    private val other = EqualityForm(previous, "D1.$previous." + "D".repeat(42) + "A")
    private val rotated = EqualityForm(current, changed.form)
    private val first = seed("article", 1, "secret" to old, "token" to token)
    private val second = seed("article", 2, "secret" to changed, "token" to token)
    private val local = attr("secret")
    private val equal = call("eq", local, attr("secret", "peer"))
    private val delta = ObjectUpdate("change", "article", first.id, 1, mapOf("blank" to no()))
    private val edge = RelationCreation("connect", "peer", first.id, second.id)

    init {
        data.forms[old.form] = listOf(shared)
        data.forms[changed.form] = listOf(rotated, shared)
    }

    /** @spec SPEC-238 Nr. 1 c) Bei der Rückkehr zur neuen Kennung gelten die Formen des geplanten Objekts */
    @Test
    fun `die Validierung eines neuen Objekts folgt der geplanten Beziehung zu sich selbst`() {
        activate("check", "1", equal)
        val fresh = first.copy(id = UUID(0, 7))
        assertThrows<ValidationRulesRejected> { checkNew(fresh, mapOf("secret" to listOf(shared))) }
        assertEquals(0, data.views)
    }

    private fun noDisclosure(failure: BlfException) {
        val output = listOf(failure.message, failure.cause, state.audit, data.records).toString()
        for (marker in listOf(previous, current, old.form, changed.form, token.form, other.form)) {
            assertFalse(marker in output)
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 a), d), e) Gespeicherte Werte über den Schlüsselwechsel
     * @spec SPEC-461 Nr. 3 a), b) Anlegen und Entfernen am geplanten Stand
     * @spec SPEC-235 Nr. 5 Keine Form in Fehler und Audit
     */
    @Test
    fun `nur die gemeinsame lesbare Form entscheidet beim Anlegen und Entfernen`() {
        activate("check", "1", equal)
        val failure = failed(ErrorCode.VALIDATION_RULE_REJECTED, 1) { port.createRelation(context, edge) }
        noDisclosure(failure)
        assertEquals(listOf(first.id to old.form, second.id to changed.form), data.reads)
        data.forms[changed.form] = listOf(rotated, other)
        val created = port.createRelation(context, edge.copy(commandId = "different"))
        val remove = RelationDeletion("remove", "peer", created.relationId, 1)
        data.reads.clear()
        rejected("RELATION_DELETE", listOf(entry("check", "r0"))) { port.deleteRelation(context, remove) }
        assertEquals(emptyList<Any>(), data.reads)
    }

    /**
     * @spec SPEC-238 Nr. 1 e) Zwei Objekte mit stabilen Formen ohne gemeinsamen lesbaren Schlüssel
     * @spec SPEC-235 Nr. 5
     */
    @Test
    fun `ohne gemeinsame Form bleibt der Bestand einschliesslich Ereignissen und Auftraegen gleich`() {
        data.forms[changed.form] = listOf(rotated)
        activate("check", "1", equal)
        noDisclosure(failed(ErrorCode.EVALUATION_ERROR) { port.createRelation(context, edge) })
    }

    /** @spec SPEC-238 Nr. 1 b), e) Verschiedene Arten und ein unveränderter Wert ohne lesbaren Schlüssel */
    @Test
    fun `Vergleichsfehler nennen keine Form in Meldung und Audit`() {
        activate("check", "1", equal)
        val mixed = seed("article", 3, "secret" to token)
        noDisclosure(failed(ErrorCode.EVALUATION_ERROR) { port.createRelation(context, edge.copy(targetId = mixed.id)) })
        stub.active.clear()
        activate("self", "1", call("ne", local, local))
        data.forms[old.form] = emptyList()
        noDisclosure(failed(ErrorCode.EVALUATION_ERROR) { port.update(context, delta) })
    }

    /**
     * @spec SPEC-238 Nr. 1 e), f) Bei fehlendem Zielwert bleibt die Formenquelle auch bei Ausfall ungeöffnet
     * @spec SPEC-461 Nr. 3 b)
     */
    @Test
    fun `fehlend geht dem Ausfall der Formenquelle vor`() {
        activate("check", "1", equal)
        val absent = seed("article", 3)
        for (broken in listOf(false, true)) {
            data.offline = broken
            val missing = edge.copy(commandId = "empty-$broken", targetId = absent.id)
            rejected("RELATION_CREATE", listOf(entry("check", "r0"))) { port.createRelation(context, missing) }
        }
        assertEquals(0, data.views)
    }

    /** @spec SPEC-238 Nr. 1 f) Nach Behebung des Ausfalls gelingt derselbe Befehl */
    @Test
    fun `die Formenquelle ist erst fuer den Vergleich erforderlich`() {
        activate("check", "1", equal)
        data.offline = true
        noDisclosure(failed(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) { port.createRelation(context, edge) })
        data.offline = false
        data.forms[changed.form] = listOf(rotated, other)
        port.createRelation(context, edge)
        assertEquals(second.id, rows.values.single().targetId)
    }

    /** @spec SPEC-238 Nr. 1 Existenz und Tokenvergleich brauchen keine Lesung von Gleichheitsformen */
    @Test
    fun `bei Ausfall bleiben Existenz und Tokenvergleich moeglich`() {
        data.offline = true
        activate("check", "1", call("isNull", attr("secret", "peer")),
            call("ne", attr("token"), attr("token", "peer")))
        port.createRelation(context, edge)
        assertEquals(second.id, rows.values.single().targetId)
        assertEquals(0, data.views)
    }

    /**
     * @spec SPEC-238 Nr. 1 a), d) Eine Sicht für beide Regeln und beide Läufe
     * @spec SPEC-340 Nr. 3 d) Ablehnung in der Sicht ohne die ruhende Beziehung
     */
    @Test
    fun `beide Lesesichten und mehrere Regeln nutzen dieselbe Quellsicht`() {
        data.forms[changed.form] = listOf(rotated, other)
        dormant += RelationRef("peer", first.id, second.id)
        val condition = call("if", call("isNull", attr("secret", "peer")), call("eq", local, local), equal)
        activate("check", "1", condition, call("ne", local, local))
        rejected("RELATION_CREATE", listOf(entry("check", "r0"), entry("check"))) {
            port.createRelation(context, edge)
        }
        assertEquals(1, data.views)
        val source = first.id to old.form
        assertEquals(listOf(source, source, second.id to changed.form, source, source), data.reads)
    }

    /**
     * @spec SPEC-238 Nr. 1 d) Der Prozess vergleicht am neu angelegten Pfad
     * @spec SPEC-401 Nr. 3 e) (3)
     */
    @Test
    fun `der Relationsbefehl eines Prozesses prueft beide gespeicherten Werte`() {
        activate("check", "1", equal)
        val command = relate("peer", first, second)
        rejected(command, ErrorCode.VALIDATION_RULE_REJECTED)
        assertEquals(listOf(first.id to old.form, second.id to changed.form), data.reads)
        data.forms[changed.form] = listOf(rotated, other)
        applied(command)
        assertEquals(second.id, rows.values.single().targetId)
    }

    /** @spec SPEC-461 Nr. 3 d) Die öffentliche Löschung bleibt geprüft, auch bei Ausfall und fehlender Form. */
    @Test
    fun `die gepruefte Loeschung einer Kante wertet weiterhin die Validierung aus`() {
        val linked = link("peer", first, second, 1)
        activate("check", "1", call("ne", local, local))
        data.forms[old.form] = emptyList()
        for (broken in listOf(false, true)) {
            data.offline = broken
            val expected = if (broken) ErrorCode.PSEUDONYMIZATION_UNAVAILABLE else ErrorCode.EVALUATION_ERROR
            failed(expected) { port.deleteRelation(context, RelationDeletion("drop", "peer", linked.relationId, 1)) }
        }
        assertEquals(List(2) { first.id to old.form }, data.reads)
        data.offline = false
        data.forms[old.form] = listOf(shared)
        port.deleteRelation(context, RelationDeletion("allowed", "peer", linked.relationId, 1))
        assertEquals(emptyMap<UUID, Any>(), rows)
        assertEquals(3, data.reads.size)
    }

    /**
     * @spec SPEC-401 Nr. 4 d) Der Wächter geht dem Ausfall vor, der eigene Vorteil nur dem Auswertungsfehler
     * @spec SPEC-238 Nr. 1 e), f)
     */
    @Test
    fun `die Reihenfolge gilt an beiden Prozesshandlern`() {
        val target = seed("unit", 3)
        val guard = testGuard { _, _, _ -> MutationVerdict.Reject(ErrorCode.ACCESS_DENIED) }
        val guarded = withGuards(listOf(guard))
        activate("check", "1", call("ne", local, local))
        data.forms[old.form] = emptyList()
        for (command in listOf(update(first, "blank" to no()), relate("department", first, target))) {
            for (benefit in listOf(false, true)) {
                beneficiary = P.takeIf { benefit }
                for (offline in listOf(false, true)) {
                    data.offline = offline
                    judged.clear()
                    val denied = assertThrows<CommandRejected> { run(command, guarded) }
                    assertEquals(ErrorCode.ACCESS_DENIED.name, denied.reasonCode)
                    assertEquals(emptyList<Any>(), judged)
                    when {
                        offline -> rejected(command, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
                        benefit -> rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED)
                        else -> broken(command, ErrorCode.EVALUATION_ERROR)
                    }
                    assertEquals(if (offline) 0 else 1, judged.size)
                }
            }
        }
    }

    /**
     * @spec SPEC-402 Nr. 7 f) U ist ausschließlich Urheber der Schutzlage am geänderten Attribut oder der Beziehung
     * @spec SPEC-401 Nr. 4 d) Wächter vor Ausfall, Ausfall vor eigenem Vorteil, Vorteil vor Auswertungsfehler
     * @spec SPEC-238 Nr. 1 e), f) Auch beim Selbstvergleich muss ein Schlüssel lesbar sein
     */
    @Test
    fun `die Schutzlage entscheidet ueber den Vorteil nach der Pruefung der Formenquelle`() {
        val target = seed("unit", 3)
        val guard = testGuard { _, call, _ ->
            if (U in call.actors) MutationVerdict.Reject(ErrorCode.ACCESS_DENIED) else MutationVerdict.Allow
        }
        val guarded = withGuards(listOf(guard))
        activate("check", "1", call("ne", local, local))
        data.forms[old.form] = emptyList()
        beneficiary = U
        for ((member, command) in listOf(
            "blank" to update(first, "blank" to no()),
            "department" to relate("department", first, target),
        )) {
            val protection = StandKey.Protection(first.typeId, member)
            wrote(protection, U)
            judged.clear()
            for (offline in listOf(false, true)) {
                data.offline = offline
                val before = remains()
                val denied = assertThrows<CommandRejected> { run(command, guarded) }
                assertEquals(ErrorCode.ACCESS_DENIED.name, denied.reasonCode)
                assertEquals(before, remains())
                assertEquals(emptyList<Any>(), judged)
            }
            rejected(command, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            assertEquals(emptyList<Any>(), judged)
            data.offline = false
            rejected(command, ErrorCode.OWN_ADVANTAGE_REJECTED)
            assertEquals(setOf(P, U), judged.single().toSet())
            wrote(protection, V)
            judged.clear()
            broken(command, ErrorCode.EVALUATION_ERROR)
            assertEquals(setOf(P, V), judged.single().toSet())
        }
    }
}
