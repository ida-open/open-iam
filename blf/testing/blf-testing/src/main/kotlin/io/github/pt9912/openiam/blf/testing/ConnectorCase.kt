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
            oracle(found.size <= MAX_PAGES) { "list endet nach $MAX_PAGES Seiten nicht" }
        } while (cursor != null)
        return found
    }

    fun item(resourceClass: String, key: String): InventoryItem {
        val items = pages(resourceClass).flatMap {
            oracle(it is InventoryPage.Page) { "list liefert ${nameOf(it)} statt Page" }
            (it as InventoryPage.Page).items
        }
        val own = items.filter { it.externalKey == key }
        oracle(own.size == 1) { "list nennt das Objekt ${own.size} Mal statt einmal" }
        return own.single()
    }

    /** Ein `apply` mit dem Versionsstand des letzten Lesens, soweit der Connector einen verlangt. */
    fun write(
        op: Operation,
        resourceClass: String,
        key: String,
        fields: Map<String, Set<TypedValue>> = emptyMap(),
        members: Set<String> = emptySet(),
        before: ReadResult? = null,
        outage: Boolean = false,
    ): WriteOutcome {
        val tag = (before as? ReadResult.Found)?.versionTag.takeIf { descriptor.concurrency == Concurrency.VERSION_TAG }
        val operation = WriteOperation(
            ref(resourceClass, key), op, fields, members, "contract-${session.attemptId}-${++writes}", tag, null, null,
        )
        return portCall("apply", outage) {
            subject.connector.apply(session, operation) { WritePermission.PROCEED }
        }
    }

    /** Lesen und Schreiben, wie die Bibliothek es tut. */
    fun change(
        op: Operation,
        resourceClass: String,
        key: String,
        fields: Map<String, Set<TypedValue>> = emptyMap(),
        members: Set<String> = emptySet(),
    ): WriteOutcome = write(op, resourceClass, key, fields, members, read(resourceClass, key))

    fun newKey(resourceClass: String): String = meansCall("newKey") { subject.target.newKey(resourceClass) }

    /** Setzt ein neues Objekt am Ziel und liefert seinen Schlüssel. */
    fun placed(resourceClass: String, content: ConnectorTargetObject): String =
        newKey(resourceClass).also { place(resourceClass, it, content) }

    fun place(resourceClass: String, key: String, content: ConnectorTargetObject) =
        meansCall("put") { subject.target.put(resourceClass, key, content) }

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
     * Connectors vor; tritt er nicht ein, hat der Connector nicht geschrieben.
     */
    fun <T> withChangeBefore(action: () -> Unit, body: () -> T): T {
        var outcome: Result<Unit>? = null
        val result = scoped("beforeNextWrite", {
            subject.target.beforeNextWrite { outcome = runCatching(action) }
        }) { runCatching(body) }
        outcome?.getOrThrow()
        val value = result.getOrThrow()
        oracle(outcome != null) { "apply führt keinen schreibenden Zielaufruf aus" }
        return value
    }

    private fun <T> scoped(means: String, open: () -> AutoCloseable, body: () -> T): T {
        val scope = meansCall(means, open)
        val result = runCatching(body)
        meansCall("$means, Ende") { scope.close() }
        return result.getOrThrow()
    }

    fun sample(described: ConnectorClass): ConnectorClassSample =
        setup.classes.firstOrNull { it.resourceClass == described.resourceClass }
            ?: throw ContractError("Der Prüfaufbau nennt keine Beispielwerte der Klasse")

    /** Die Beispielwerte je Feld des Deskriptors. */
    fun samples(described: ConnectorClass): List<ConnectorFieldSample> = described.fields.map { field ->
        sample(described).fields.firstOrNull { it.name == field.name }
            ?: throw ContractError("Der Prüfaufbau nennt keine Beispielwerte eines Felds")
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
        if (named.size < MEMBER_SAMPLES) throw ContractError("Der Prüfaufbau nennt zu wenige Mitglieder der Klasse")
        return named.take(count)
    }

    fun expectApplied(outcome: WriteOutcome) =
        oracle(outcome is WriteOutcome.Applied) { "apply liefert ${nameOf(outcome)} statt Applied" }

    fun expectRejected(outcome: WriteOutcome, code: ErrorCode) =
        oracle(outcome is WriteOutcome.Rejected && outcome.code == code) {
            "apply liefert ${nameOf(outcome)} statt Rejected mit $code"
        }

    fun found(resourceClass: String, key: String): ReadResult.Found {
        val result = read(resourceClass, key)
        oracle(result is ReadResult.Found) { "read liefert ${nameOf(result)} statt Found" }
        return result as ReadResult.Found
    }

    fun expectField(found: Map<String, Set<TypedValue>>, name: String, expected: Set<TypedValue>) =
        oracle(found[name].orEmpty() == expected) { "das Feld $name hat nicht den verlangten Inhalt" }

    /** Jedes Feld außer [except] zeigt weiter seinen ersten Beispielwert. */
    fun expectOthers(described: ConnectorClass, found: ReadResult.Found, except: Set<String>) =
        samples(described).filterNot { it.name in except }.forEach {
            expectField(found.fields, it.name, setOf(it.first))
        }

    fun expectMembers(actual: Set<String>?, expected: Set<String>) =
        oracle(actual == expected) { "die Mitglieder sind nicht die verlangten" }

    companion object {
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

/** Der Inhalt, den das Lesen nach dem Leeren zeigt: kein Wert oder der für „alle“ eingesetzte (SPEC-678 Nr. 1). */
internal val ConnectorFieldSample.emptied: Set<TypedValue> get() = setOfNotNull(insertedForAll)
