package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepInputsWithCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import java.util.UUID

/**
 * Katalog über den gebundenen Fakes ([KatalogWelt]) mit Aktivierungsaufträgen und dem Prozesskern als Teilnehmer der
 * Aktivierung. Jede [Instanz] führt ihre eigenen Objekt- und Ereignistypen über denselben Daten. Eine Störung vor einem
 * Lesen des Satzspeichers, der Schlüssel oder der Aufträge setzen [vorLesen], [vorSchluessel] und [vorAuftrag].
 */
internal class AbloesungsWelt {
    val welt = KatalogWelt()
    val keys = Freigabe()
    val scope = welt.tenant()
    val tenant = scope.tenantId

    /** Ein Lesen des Satzspeichers; [key] sind die Werte des Schlüssels bzw. der Gleichheitsauswahl. */
    data class Lesen(val art: String, val table: String, val key: List<RecordValue?>)

    var vorLesen: ((Lesen) -> Unit)? = null
    var nachFind: ((String, RecordPage) -> RecordPage)? = null

    /** Ersetzt den gelesenen Satz einer Entgegennahme, benannt als `<packageId>/<version>`. */
    var nachEntgegennahme: ((String, Record) -> Record)? = null

    /** Die Transaktion, in der zuletzt ein Satz gelesen ist. */
    var transaktion: Transaction? = null
        private set

    /** Erhält die Version des Stands, dessen Entgegennahme zuletzt gelesen ist, als `<packageId>/<version>`. */
    var vorSchluessel: ((String) -> Unit)? = null
    var vorAuftrag: ((String) -> Unit)? = null

    /** Anzahl der nächsten Ersetzungen eines Auftrags, die `false` liefern. */
    var ersetzenScheitert = 0
    var fremdeAuftraege: List<ActivationJob> = emptyList()
    val ersetzt = mutableListOf<ActivationJob>()
    private var zuletzt = ""

    private val records = object : RecordStore by welt.welt.records {
        override fun get(
            tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode,
        ): Record? {
            vorLesen?.invoke(Lesen("get", table, key))
            transaktion = tx
            val row = welt.welt.records.get(tx, tenantId, table, key, lock)
            if (table != RulePackageCatalog.RECEIPT) return row
            zuletzt = name(key)
            return row?.let { nachEntgegennahme?.invoke(zuletzt, it) ?: it }
        }

        override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
            vorLesen?.invoke(Lesen("find", table, query.equals))
            val page = welt.welt.records.find(tx, tenantId, table, query)
            return nachFind?.invoke(table + query.equals.size, page) ?: page
        }

        override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long {
            vorLesen?.invoke(Lesen("count", table, query.equals))
            return welt.welt.records.count(tx, tenantId, table, query)
        }
    }

    val jobs = object : RecalculationStore by welt.jobs {
        override fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob) {
            vorAuftrag?.invoke("insert")
            welt.jobs.insertActivation(tx, tenantId, activation)
        }

        override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> {
            vorAuftrag?.invoke("open")
            return fremdeAuftraege + welt.jobs.openActivations(tx, tenantId)
        }

        override fun updateActivation(
            tx: Transaction, tenantId: TenantId, activation: ActivationJob, expectedVersion: Long,
        ): Boolean {
            vorAuftrag?.invoke("update")
            if (ersetzenScheitert > 0) {
                ersetzenScheitert--
                return false
            }
            ersetzt += activation
            return welt.jobs.updateActivation(tx, tenantId, activation, expectedVersion)
        }
    }

    private fun schluessel(): List<AllowlistEntry> {
        vorSchluessel?.invoke(zuletzt)
        return keys.eintraege
    }

    /**
     * Eine Komposition: [typen] sind die registrierten Objekttypen, [ereignisse] die gebundenen Ereignistypen des
     * Prozesskerns, `null` ohne Prozesskern; [zugang] falsch bindet die Aufträge nicht.
     */
    inner class Instanz(
        typen: List<String> = listOf(T1, T2), ereignisse: List<String>? = listOf(SIGNAL), zugang: Boolean = true,
    ) {
        var teilnehmerFehler: RuntimeException? = null

        /** Läuft in der Transaktion der Aktivierung vor dem Prozesskern. */
        var teilnehmerArbeit: ((Transaction) -> Unit)? = null
        private val kern: ProcessKernel? by lazy { ereignisse?.let(::prozesskern) }
        private val teilnehmer = ereignisse?.let {
            object : ActivationParticipant {
                override fun declarations() = checkNotNull(kern).declarations()

                override fun activated(publication: RegularPublication) {
                    teilnehmerFehler?.let { throw it }
                    teilnehmerArbeit?.invoke(publication.tx)
                    checkNotNull(kern).activated(publication)
                }
            }
        }
        val catalog = RulePackageCatalog(
            welt.unit, records, KatalogWelt.Berechtigung, welt.audit, typen.map(::typ), teilnehmer, welt.clock,
            KatalogWelt.INSTALLATION, { _: TenantId -> schluessel() }, welt.welt.counters,
            activationJobs = if (zugang) KatalogWelt.zugang(jobs) else null,
        )

        private fun prozesskern(ereignisse: List<String>) = ProcessKernel(
            welt.unit, welt.welt.tenants, records, catalog, KeineAuswertung, emptyList(), ProcessStepAudit(welt.audit),
            welt.clock, ledger = DefaultCommandLedger(MemoryCommandStore(null), welt.clock, 30),
            counters = welt.welt.counters, eventTypes = ereignisse.map { EventTypeDeclaration(it, false) },
            state = { LifecycleState.READY },
        )

        fun submit(file: ByteArray, freigabe: Boolean = true): RuleStand =
            catalog.submit(welt.context(scope), file, keys.nachweis(tenant, file, freigabe)).stand

        fun activate(stand: RuleStand, context: SecurityContext = welt.context(scope)) =
            catalog.activate(context, stand.packageId, stand.version, stand.digest)

        fun aktiv(file: ByteArray): RuleStand = submit(file).also { activate(it) }
    }

    fun <T> read(work: (Transaction) -> T): T = welt.unit.execute(scope, work)

    fun aktive(): Map<String, String> = read { tx ->
        welt.welt.records.find(tx, tenant, RulePackageCatalog.STATE, RecordQuery(limit = 100)).records
            .associate { text(it, "package_id") to text(it, "active_version") }
    }

    fun status(stand: RuleStand): String = read { tx ->
        val row = welt.welt.records.get(tx, tenant, RulePackageCatalog.LIFECYCLE, key(stand), LockMode.NONE)
        text(checkNotNull(row), "status")
    }

    /** Die offenen Aufträge als `<packageId>/<sequence>/<typeId>`. */
    fun offen(): Set<String> = read { welt.jobs.openActivations(it, tenant) }.map(::kurz).toSet()

    fun kurz(job: ActivationJob) = "${job.packageId}/${job.sequence}/${job.typeId}"

    /** Die Ereignisse zu Regelpaketen ab [ab], in der Folge der Kette. */
    fun ereignisse(ab: Int = 0): List<AuditEventDraft> = welt.events(scope).drop(ab)
        .filter { it.action == RulePackageCatalog.RULE_PACKAGE_CHANGE }

    fun stand() = welt.events(scope).size

    /** Die Ereignisse ab [ab] als `<Übergang> <outcome> <packageId>/<Stand> <reasonCode>`. */
    fun folge(ab: Int): List<String> = ereignisse(ab).map { event ->
        listOfNotNull(
            event.ruleApproval?.transition?.name, event.outcome,
            "${event.objectRef.id}/${event.ruleApproval?.version ?: event.objectRef.version}", event.reasonCode,
        ).joinToString(" ")
    }

    /** Die festgehaltenen Abbrüche als `<definitionId> unter <sequence>`. */
    fun abbrueche(): List<String> = read { tx ->
        welt.welt.records.find(tx, tenant, "blf_process_abort", RecordQuery(limit = 100)).records
            .map { row ->
                val below = row.fields.getValue("below_sequence") as TypedValue.Integer
                "${text(row, "definition_id")} unter ${below.value}"
            }
    }

    /** Ändert den gespeicherten Inhalt von [stand], sodass sein `digest` nicht passt. */
    fun beschaedige(stand: RuleStand) {
        welt.changeReceipt(scope, stand, "content") { it.replaceFirst("formatVersion", "formatversion") }
    }

    fun entferneEntgegennahme(stand: RuleStand) = read { tx ->
        val row = welt.welt.records.get(tx, tenant, RulePackageCatalog.RECEIPT, key(stand), LockMode.EXCLUSIVE)
        check(welt.welt.records.delete(tx, tenant, RulePackageCatalog.RECEIPT, key(stand), checkNotNull(row)))
    }

    /**
     * Gespeicherter aktiver Stand mit passendem `digest` und gültigen Unterschriften, dessen Inhalt die Entgegennahme
     * abwiese; er ist der erste Stand des Mandanten.
     */
    fun altstand(file: ByteArray): RuleStand = read { tx ->
        val content = PackageEnvelope.read(file)
        val stand = RuleStand(content.packageId, content.version, content.digest, 1)
        val row = mapOf(
            "package_id" to TypedValue.Text(stand.packageId), "version" to TypedValue.Text(stand.version),
            "digest" to TypedValue.Text(stand.digest),
        )
        val store = welt.welt.records
        store.insert(tx, tenant, RulePackageCatalog.RECEIPT, Record(row + mapOf(
            "sequence" to TypedValue.Integer(1), "received_at" to TypedValue.Text(KatalogWelt.NOW.toString()),
            "content" to TypedValue.Text(content.canonical), "signatures" to TypedValue.Text(beleg(file)),
        )))
        store.insert(tx, tenant, RulePackageCatalog.LIFECYCLE, Record(row + ("status" to TypedValue.Text("PUBLISHED"))))
        store.insert(tx, tenant, RulePackageCatalog.SEQUENCE, Record(mapOf(
            "counter_id" to TypedValue.Text("rule_package"), "last_sequence" to TypedValue.Integer(1),
        )))
        store.insert(tx, tenant, RulePackageCatalog.STATE, Record(mapOf(
            "state_key" to TypedValue.Text("package:${stand.packageId}"),
            "package_id" to TypedValue.Text(stand.packageId), "active_version" to TypedValue.Text(stand.version),
            "active_digest" to TypedValue.Text(stand.digest), "active_sequence" to TypedValue.Integer(1),
            "highest_sequence" to TypedValue.Integer(1), "revision" to TypedValue.Integer(1),
        )))
        stand
    }

    private fun beleg(file: ByteArray): String {
        val approval = keys.nachweis(tenant, file)
        val signatures = listOf(checkNotNull(approval.author), checkNotNull(approval.approver))
            .zip(ApprovalRole.entries).map { (signature, role) ->
                val principal = checkNotNull(keys.eintraege.single { it.keyId == signature.keyId }.principal)
                mapOf(
                    "role" to role.name, "keyId" to signature.keyId,
                    "approvalPolicyVersion" to approval.approvalPolicyVersion, "signedAt" to signature.signedAt,
                    "signature" to signature.signature, "issuer" to principal.issuer,
                    "principalId" to principal.principalId, "receivedAt" to KatalogWelt.NOW.toString(),
                )
            }
        return CanonicalJson.write(mapOf(
            "installationId" to KatalogWelt.INSTALLATION, "tenantId" to tenant.value, "signatures" to signatures,
        ))
    }

    private fun key(stand: RuleStand) = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }

    /** Kein Fall führt einen Prozessschritt aus. */
    private object KeineAuswertung : StepCauseEvaluation {
        override fun evaluate(
            tx: Transaction, tenantId: TenantId, step: StepRef, subjectId: UUID?, results: Map<String, Boolean>,
            correlationId: String,
        ): StepInputs = error("nicht erwartet")

        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subjectId: UUID?, results: Map<String, Boolean>,
            correlationId: String,
        ): StepInputsWithCauses = error("nicht erwartet")
    }

    companion object {
        const val T1 = "abloesung_a"
        const val T2 = "abloesung_b"
        const val T3 = "abloesung_c"
        const val SIGNAL = "RecertificationCampaignChanged.v1"
        const val ALT = "RecertificationEscalated.v1"

        private fun text(row: Record, column: String) = (row.fields.getValue(column) as TypedValue.Text).value

        fun name(key: List<RecordValue?>) = key.take(2).joinToString("/") { (it as TypedValue.Text).value }

        private fun typ(typeId: String) = SchemaSnapshot(
            typeId,
            listOf("label", "marke").associateWith {
                AttributeDeclaration(it, AttributeType.TEXT, required = false, calculated = true)
            },
        )

        fun wert(text: String) = """{"op":"literal","type":"TEXT","value":"$text"}"""

        fun attribut(name: String) = """{"op":"trim","args":[{"op":"attr","source":"resource","name":"$name"}]}"""

        /**
         * Paket [id] mit je einer Regel, die [ziel] am Typ aus [werte] setzt, je einem wartenden Prozess aus
         * [prozesse] mit dessen Ereignistyp und der Abbruchliste [abbrueche].
         */
        fun paket(
            id: String, version: String, werte: Map<String, String> = emptyMap(), ziel: String = "label",
            prozesse: Map<String, String> = emptyMap(), abbrueche: List<String> = emptyList(),
        ): ByteArray {
            val rules = werte.map { (type, value) ->
                """{"ruleId":"$type","typeId":"$type","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$ziel",
                    "value":$value}}"""
            }
            val processes = prozesse.map { (definition, event) ->
                """{"id":"$definition","trigger":{"eventType":"ObjectChanged.v2","typeId":"$T1"},
                    "steps":[{"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$event","timeoutSeconds":"5"}]}"""
            }
            val aborts = abbrueche.joinToString { """{"definitionId":"$it"}""" }
            val refs = (werte.keys + if (prozesse.isEmpty()) emptySet() else setOf(T1)).joinToString { "\"$it\"" }
            return """{"formatVersion":"1","packageId":"$id","version":"$version","schemaRefs":[$refs],
                "rules":[${rules.joinToString()}],"processes":[${processes.joinToString()}],
                "processAborts":[$aborts]}""".toByteArray()
        }
    }
}
