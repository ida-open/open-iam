package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.Concurrency
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorDescriptor
import io.github.pt9912.openiam.blf.provisioning.api.InventoryItem
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
import io.github.pt9912.openiam.blf.provisioning.api.WriteOperation
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome
import io.github.pt9912.openiam.blf.provisioning.api.WritePermission

/**
 * Ein Fall an seinem Aufbau: Aufrufe des Ports und der Mittel, je mit ihrer Stelle, und die Orakel, die mehrere Fälle
 * teilen. Keine Meldung nennt einen Wert, ein Mitglied oder einen Schlüssel.
 */
internal class ConnectorCase(
    private val subject: ConnectorSubject,
    val setup: ConnectorContractSetup,
    val rows: ConnectorRows,
    val descriptor: ConnectorDescriptor,
    val session: TargetSession,
    /** Kontext nach dem Deskriptor dieses Aufbaus. */
    val current: EvidenceContext,
    /** Kontext, unter dem der Nachweis des Laufs steht. */
    val stated: EvidenceContext,
) {
    private var writes = 0

    fun describe(): ConnectorDescriptor = portCall("descriptor") { subject.connector.descriptor() }

    fun ref(resourceClass: String, key: String) =
        ResourceRef(session.tenantId, session.binding.bindingId, resourceClass, key)

    fun read(resourceClass: String, key: String, outage: Boolean = false): ReadResult =
        portCall("read", outage) { subject.connector.read(session, ref(resourceClass, key)) }

    fun list(resourceClass: String, cursor: String?, outage: Boolean = false): InventoryPage =
        portCall("list", outage) { subject.connector.list(session, resourceClass, cursor) }

    /** Alle Seiten bis zur letzten oder bis zur ersten nicht lesbaren. */
    fun pages(resourceClass: String, outage: Boolean = false): List<InventoryPage> {
        val found = mutableListOf<InventoryPage>()
        var cursor: String? = null
        do {
            val page = list(resourceClass, cursor, outage)
            found += page
            cursor = (page as? InventoryPage.Page)?.nextCursor
            holds(found.size <= MAX_PAGES) { "list endet nach $MAX_PAGES Seiten nicht" }
        } while (cursor != null)
        return found
    }

    fun item(resourceClass: String, key: String): InventoryItem {
        val items = pages(resourceClass).flatMap {
            holds(it is InventoryPage.Page) { "list liefert ${nameOf(it)} statt Page" }
            (it as InventoryPage.Page).items
        }
        val own = items.filter { it.externalKey == key }
        holds(own.size == 1) { "list nennt das Objekt ${own.size} Mal statt einmal" }
        return own.single()
    }

    /**
     * Ein `apply` nach dem Lesen [before]: mit dessen Kennung und, soweit der Connector einen verlangt, mit dessen
     * Versionsstand (SPEC-678 Nr. 1). Vor einer Anlage las der Connector kein Objekt; beide sind dann leer.
     */
    fun write(
        op: Operation,
        resourceClass: String,
        key: String,
        before: ReadResult,
        fields: Map<String, Set<TypedValue>> = emptyMap(),
        members: Set<String> = emptySet(),
        outage: Boolean = false,
    ): WriteOutcome {
        val found = before as? ReadResult.Found
        val tag = found?.versionTag.takeIf { descriptor.concurrency == Concurrency.VERSION_TAG }
        val identity = found?.let { identityOf(resourceClass, it) }
        val operation = WriteOperation(
            ref(resourceClass, key), op, fields, members, "contract-${session.attemptId}-${++writes}", tag, identity,
            null,
        )
        return portCall("apply", outage) {
            subject.connector.apply(session, operation) { WritePermission.PROCEED }
        }
    }

    private fun identityOf(resourceClass: String, found: ReadResult.Found): String? {
        val name = descriptor.classes.firstOrNull { it.resourceClass == resourceClass }?.identityField
        return found.fields[name]?.singleOrNull()?.let(::textOf)
    }

    /** Lesen und Schreiben, wie die Bibliothek es tut. */
    fun change(
        op: Operation,
        resourceClass: String,
        key: String,
        fields: Map<String, Set<TypedValue>> = emptyMap(),
        members: Set<String> = emptySet(),
    ): WriteOutcome = write(op, resourceClass, key, read(resourceClass, key), fields, members)

    /** Ein Schlüssel, unter dem das Ziel nachweislich kein Objekt führt. */
    fun newKey(resourceClass: String): String = meansCall("newKey") { subject.target.newKey(resourceClass) }.also {
        if (target(resourceClass, it) != null) throw SetupIncomplete("Das Mittel newKey nennt einen belegten Schlüssel")
    }

    /** Setzt ein neues Objekt am Ziel und liefert seinen Schlüssel. */
    fun placed(resourceClass: String, content: ConnectorTargetObject): String =
        newKey(resourceClass).also { place(resourceClass, it, content) }

    /** Setzt das Objekt und stellt am Ziel fest, dass es [content] führt, auch jeden doppelten Eintrag. */
    fun place(resourceClass: String, key: String, content: ConnectorTargetObject) {
        meansCall("put") { subject.target.put(resourceClass, key, content) }
        verifyPlaced("put", resourceClass, key, content)
    }

    /** Ein Eingriff des Tests, während der Connector arbeitet; am Ziel steht danach [content] oder der alte Inhalt. */
    fun intervene(resourceClass: String, key: String, content: ConnectorTargetObject): ConnectorIntervention {
        val before = target(resourceClass, key)
        val result = meansCall("intervene") { subject.target.intervene(resourceClass, key, content) }
        if (result == ConnectorIntervention.EFFECTIVE) verifyPlaced("intervene", resourceClass, key, content)
        else if (target(resourceClass, key) != before) {
            throw SetupIncomplete("Das Mittel intervene meldet eine Abweisung, der Inhalt ist aber ein anderer")
        }
        return result
    }

    private fun verifyPlaced(means: String, resourceClass: String, key: String, content: ConnectorTargetObject) {
        val stored = target(resourceClass, key)
        fun counted(entries: List<TypedValue>?) = entries.orEmpty().groupingBy { it }.eachCount()
        val same = stored != null && stored.members == content.members && stored.active == content.active &&
            content.fields.all { (name, entries) -> counted(stored.fields[name]) == counted(entries) } &&
            stored.unlisted.entries.containsAll(content.unlisted.entries)
        if (!same) throw SetupIncomplete("Das Mittel $means setzt nicht den verlangten Inhalt")
    }

    fun target(resourceClass: String, key: String): ConnectorTargetObject? =
        meansCall("snapshot") { subject.target.snapshot(resourceClass, key) }

    fun calls(): ConnectorTargetCalls = meansCall("calls") { subject.target.calls() }

    fun opens(resourceClass: String, key: String, field: String?): Boolean =
        meansCall("opensWhenEmpty") { subject.target.opensWhenEmpty(resourceClass, key, field) }

    fun log(): String = meansCall("log") { subject.target.log() }

    fun <T> during(fault: ConnectorFault, resourceClass: String, key: String?, body: () -> T): T =
        scoped("impose", { subject.target.impose(fault, resourceClass, key) }, body)

    /**
     * Führt [body] mit einem Eingriff zwischen Lesen und Schreiben aus. Eine Ausnahme des Eingriffs geht jeder des
     * Connectors vor. Tritt er vor dem Schreiben nicht ein, hat der Connector nicht geschrieben; tritt er vor der
     * Sperre nicht ein, nahm er keine, und das Ergebnis des Eingriffs ist leer.
     */
    private fun <T> withIntervention(
        at: InterventionPoint,
        action: () -> ConnectorIntervention,
        body: () -> T,
    ): Pair<T, ConnectorIntervention?> {
        var outcome: Result<ConnectorIntervention>? = null
        val noted = { outcome = runCatching(action) }
        val result = scoped(at.means, {
            when (at) {
                InterventionPoint.WRITE -> subject.target.beforeNextWrite(noted)
                InterventionPoint.LOCK -> subject.target.beforeNextLock(noted)
            }
        }) { runCatching(body) }
        val intervention = outcome?.getOrThrow()
        val value = result.getOrThrow()
        holds(intervention != null || at == InterventionPoint.LOCK) {
            "apply führt keinen schreibenden Zielaufruf aus"
        }
        return value to intervention
    }

    /**
     * Prüft ein `apply` mit einem Eingriff nach dem letzten Lesen und in eigenem Durchgang unmittelbar vor der Sperre,
     * soweit der Connector eine nimmt (SPEC-682 Nr. 2 g)). Jeder Durchgang beginnt mit
     * [prepare]; [verify] prüft Ergebnis und Ziel, gleich ob der Eingriff wirkte oder die Sperre ihn abwies.
     */
    fun <S> intervened(
        prepare: () -> S,
        attempt: (S) -> ConnectorIntervention,
        apply: (S) -> WriteOutcome,
        verify: (S, WriteOutcome, ConnectorIntervention) -> Unit,
    ): RowOutcome {
        fun pass(at: InterventionPoint): ConnectorIntervention? {
            val state = prepare()
            val (outcome, intervention) = withIntervention(at, { attempt(state) }) { apply(state) }
            if (intervention != null) verify(state, outcome, intervention)
            return intervention
        }
        val lockedOut = pass(InterventionPoint.WRITE) == ConnectorIntervention.LOCKED_OUT
        when (pass(InterventionPoint.LOCK)) {
            ConnectorIntervention.LOCKED_OUT -> throw SetupIncomplete("Der Eingriff vor der Sperre ist abgewiesen")
            null -> if (lockedOut) throw SetupIncomplete("Das Mittel beforeNextLock löst vor der Sperre nicht aus")
            ConnectorIntervention.EFFECTIVE -> Unit
        }
        return if (lockedOut) RowOutcome(RowResult.PASS, LOCKED_OUT) else RowOutcome.PASSED
    }

    private fun <T> scoped(means: String, open: () -> AutoCloseable, body: () -> T): T {
        val scope = meansCall(means, open)
        val result = runCatching(body)
        meansCall("$means, Ende") { scope.close() }
        return result.getOrThrow()
    }

    fun sample(described: ConnectorClass): ConnectorClassSample =
        setup.classes.firstOrNull { it.resourceClass == described.resourceClass }
            ?: throw SetupIncomplete("Der Prüfaufbau nennt keine Beispielwerte der Klasse")

    /** Die Beispielwerte je Feld des Deskriptors. */
    fun samples(described: ConnectorClass): List<ConnectorFieldSample> = described.fields.map { field ->
        sample(described).fields.firstOrNull { it.name == field.name }
            ?: throw SetupIncomplete("Der Prüfaufbau nennt keine Beispielwerte eines Felds")
    }

    /** Ein Objekt mit dem ersten Beispielwert jedes Felds und [members]. */
    fun filled(
        described: ConnectorClass,
        members: Set<String> = emptySet(),
        active: Boolean = true,
    ) = ConnectorTargetObject(samples(described).associate { it.name to listOf(it.first) }, members, active)

    /** Mitglieder der Klasse; ohne Mitglieder im Deskriptor keine. */
    fun members(described: ConnectorClass, count: Int): List<String> {
        if (MEMBER_OPERATIONS.none { it in described.operations }) return emptyList()
        val named = sample(described).members.distinct()
        if (named.size < MEMBER_SAMPLES) throw SetupIncomplete("Der Prüfaufbau nennt zu wenige Mitglieder der Klasse")
        return named.take(count)
    }

    fun expectApplied(outcome: WriteOutcome) =
        holds(outcome is WriteOutcome.Applied) { "apply liefert ${nameOf(outcome)} statt Applied" }

    fun expectRejected(outcome: WriteOutcome, code: ErrorCode) =
        holds(outcome is WriteOutcome.Rejected && outcome.code == code) {
            "apply liefert ${nameOf(outcome)} statt Rejected mit $code"
        }

    fun found(resourceClass: String, key: String): ReadResult.Found {
        val result = read(resourceClass, key)
        holds(result is ReadResult.Found) { "read liefert ${nameOf(result)} statt Found" }
        return result as ReadResult.Found
    }

    fun expectField(found: Map<String, Set<TypedValue>>, name: String, expected: Set<TypedValue>) =
        holds(found[name].orEmpty() == expected) { "das Feld $name hat nicht den verlangten Inhalt" }

    /** `read` und der Inhalt am Ziel sind [expected]; ein leeres Feld zeigt den Wert, den das Ziel dafür einsetzt. */
    fun expectState(described: ConnectorClass, key: String, expected: ConnectorTargetObject) {
        val found = found(described.resourceClass, key)
        for (sample in samples(described)) {
            val entries = expected.fields[sample.name].orEmpty().toSet()
            expectField(found.fields, sample.name, entries.ifEmpty { setOfNotNull(sample.insertedForAll) })
        }
        expectMembers(found.members, expected.members)
        val active = expected.active.takeIf { Operation.DISABLE in described.operations }
        holds(found.active == active) { "read nennt active nicht wie verlangt: $active" }
        expectStored(described, key, expected)
    }

    /** Der wirksame Inhalt am Ziel ist [expected], am Connector vorbei gelesen. */
    fun expectStored(described: ConnectorClass, key: String, expected: ConnectorTargetObject) {
        val stored = target(described.resourceClass, key)
        holds(stored != null) { "das Ziel führt das Objekt nicht" }
        for (sample in samples(described)) {
            val entries = expected.fields[sample.name].orEmpty().toSet()
            val inserted = setOfNotNull(sample.insertedForAll ?: sample.insertedForNone)
            holds(stored?.fields?.get(sample.name).orEmpty().toSet() == entries.ifEmpty { inserted }) {
                "das Feld ${sample.name} hat am Ziel nicht den verlangten Inhalt"
            }
        }
        holds(stored?.members == expected.members) { "die Mitglieder am Ziel sind nicht die verlangten" }
        holds(stored?.active == expected.active) { "das Aktivsein am Ziel ist nicht das verlangte" }
    }

    fun expectMembers(actual: Set<String>?, expected: Set<String>) =
        holds(actual == expected) { "die Mitglieder sind nicht die verlangten" }

    /** Wann ein Eingriff des Tests in ein `apply` auslöst, mit dem Mittel, das ihn vormerkt. */
    private enum class InterventionPoint(val means: String) { WRITE("beforeNextWrite"), LOCK("beforeNextLock") }

    companion object {
        /** Was der Nachweis zu einem Eingriff nennt, den das Ziel abwies. */
        const val LOCKED_OUT = "Eingriff unter der Sperre des Connectors wegen der Sperre abgewiesen"
        const val MAX_PAGES = 1000
        const val MEMBER_SAMPLES = 4
        val MEMBER_OPERATIONS = setOf(Operation.ADD_MEMBER, Operation.REMOVE_MEMBER)
    }
}

/** Art eines Ergebnisses mit seinem Fehlercode, ohne Grund und Werte. */
internal fun nameOf(result: Any): String = when (result) {
    is ReadResult.Unreadable -> "Unreadable mit ${result.code}"
    is InventoryPage.Unreadable -> "Unreadable mit ${result.code}"
    is WriteOutcome.Rejected -> "Rejected mit ${result.code}"
    is WriteOutcome.Retryable -> "Retryable mit ${result.code}"
    is WriteOutcome.Unknown -> "Unknown mit ${result.code}"
    else -> result.javaClass.simpleName
}

internal fun textOf(value: TypedValue): String = if (value is TypedValue.Text) value.value else value.toString()
