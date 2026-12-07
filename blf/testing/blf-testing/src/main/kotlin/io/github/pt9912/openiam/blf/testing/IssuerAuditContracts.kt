package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IssuerKeyRecordPort
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.time.Duration
import java.time.Instant

/** Konfiguration und unabhängige Kettenbeobachtung der Erfassung einer Ausstellerabweisung. */
interface IssuerRejectionFixture : AuditDrivingFixture {
    /** [installationId] fehlt im Aufbau für die abgewiesene Konfiguration. */
    fun configure(installationId: String?, limit: Int, window: Duration)

    fun setNow(now: Instant)

    /** Das Audit der Installation kann beim Festschreiben scheitern (SPEC-352 Nr. 7 h)). */
    fun setInstallationAuditWritable(writable: Boolean)
}

class IssuerRejectionSubject(val port: IssuerRejectionPort, val fixture: IssuerRejectionFixture)

/** Erfassung der Abweisung in der Installation (SPEC-300 Nr. 2 e)). */
object IssuerRejectionContract {
    const val PORT_ID = "issuer-rejection"
    private const val ISSUER = "https://idp.example"
    private const val OTHER_ISSUER = "https://other.example"
    private const val LIMIT = 2
    private val window = Duration.ofHours(1)

    fun run(adapterId: String, factory: () -> IssuerRejectionSubject): ContractReport = runCases(PORT_ID, adapterId,
        factory, listOf(ContractCase("IRP-SC-01", ::recordsInstallation), ContractCase("IRP-SC-02", ::limitsPerIssuer)
                .partial("Einzelereignisse und Fensterwechsel; ohne Sammelnutzlast, Verwaltungsweg und Worker."),
            ContractCase("IRP-SC-03", ::reportsFailures)))

    private fun IssuerRejectionFixture.start() {
        activeTenants()
        configure(AuditLogContract.INSTALLATION, LIMIT, window)
        setNow(auditTime)
    }

    private fun recordsInstallation(subject: IssuerRejectionSubject) = with(subject) {
        fixture.start()
        val firstCorrelation = contractId(101).toString()
        val secondCorrelation = contractId(102).toString()
        port.record(ISSUER, "first-principal", ContractTenants.A, firstCorrelation)
        port.record(ISSUER, "other-principal", null, secondCorrelation)
        val records = fixture.chain(auditInstallation).map { it.event.draft }
        oracle(records.size == 2 && fixture.chain(auditA).isEmpty() && fixture.chain(auditB).isEmpty()) {
            "je Abweisung genau ein Ereignis allein in der Installation"
        }
        oracle(records.map { it.actor } == listOf(Actor(ISSUER, "first-principal"), Actor(ISSUER, "other-principal")) &&
            records.map { it.correlationId } == listOf(firstCorrelation, secondCorrelation) &&
            records.map { it.objectRef } == listOf(ObjectRef("TENANT", null, ContractTenants.A.value, null),
                ObjectRef("TENANT", null, "", null))) { "Akteur, Korrelation und Ziel folgen der Eingabe" }
        oracle(records.all { it.tenantId == null && it.installationId == AuditLogContract.INSTALLATION &&
            it.action == "ISSUER_TENANT_REJECTED" && it.outcome == "REJECTED" && it.reasonCode == "ACCESS_DENIED" }) {
            "Installationskennung, Aktion, Ergebnis und Code der erfassten Abweisungen"
        }
    }

    private fun limitsPerIssuer(subject: IssuerRejectionSubject) = with(subject) {
        fixture.start()
        val atLimit = listOf(1L, 2L)
        atLimit.forEach { port.record(ISSUER, "principal-$it", ContractTenants.A, contractId(it).toString()) }
        fixture.setNow(auditTime.plus(window).minusSeconds(1))
        port.record(ISSUER, "principal-3", ContractTenants.A, contractId(3).toString())
        port.record(OTHER_ISSUER, "principal-4", ContractTenants.A, contractId(4).toString())
        val beforeEnd = fixture.chain(auditInstallation).map { it.event.draft }
        oracle(beforeEnd.map { it.correlationId } == (atLimit + 4L).map { contractId(it).toString() } &&
            beforeEnd.all { it.action == "ISSUER_TENANT_REJECTED" }) {
            "am Limit einzeln, darüber erst nach Fensterende und Aussteller getrennt"
        }
        fixture.setNow(auditTime.plus(window))
        port.record(ISSUER, "principal-5", ContractTenants.A, contractId(5).toString())
        val rollover = fixture.chain(auditInstallation).map { it.event.draft }.drop(beforeEnd.size)
        oracle(rollover.map { it.action } == listOf("ISSUER_REJECTION_SUMMARY", "ISSUER_TENANT_REJECTED") &&
            rollover.first().objectRef == ObjectRef("ISSUER", null, ISSUER, null) &&
            rollover.last().correlationId == contractId(5).toString()) {
            "am Fensterende folgt eine neue Einzelabweisung"
        }
    }

    private fun reportsFailures(subject: IssuerRejectionSubject) = with(subject) {
        fixture.start()
        fixture.configure(null, LIMIT, window)
        val correlation = contractId(101).toString()
        expectCode(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, "fehlende Installations-ID") {
            port.record(ISSUER, "test-principal", ContractTenants.A, correlation)
        }
        fixture.configure(AuditLogContract.INSTALLATION, LIMIT, window)
        fixture.setInstallationAuditWritable(false)
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "Installationsaudit nicht schreibbar") {
            port.record(ISSUER, "test-principal", ContractTenants.A, correlation)
        }
        oracle(fixture.chain(auditInstallation).isEmpty() && fixture.chain(auditA).isEmpty()) {
            "die beiden Abweisungen sind weder festgeschrieben noch in die Mandantenkette ausgewichen"
        }
        fixture.setInstallationAuditWritable(true)
        repeat(LIMIT) { index ->
            port.record(ISSUER, "test-principal", ContractTenants.A, contractId(102L + index).toString())
        }
        oracle(fixture.chain(auditInstallation).size == LIMIT) {
            "fehlgeschlagene Versuche haben das Limit nicht verbraucht"
        }
    }
}

/** Fehlerinjektion des Lesewegs, getrennt vom unabhängigen Blick auf den festgeschriebenen Bestand. */
interface IssuerKeyRecordFixture : AuditRecordFixture {
    fun setChainReadable(tenantId: TenantId, readable: Boolean)
}

class IssuerKeyRecordSubject(val port: IssuerKeyRecordPort, val fixture: IssuerKeyRecordFixture)

/** Nachweis einer bereits erfassten abweichenden RSA-Mindestbitzahl (SPEC-480 Nr. 6 f)). */
object IssuerKeyRecordContract {
    const val PORT_ID = "issuer-key-record"
    private const val ISSUER = "https://idp.example"
    private const val OTHER_ISSUER = "https://other.example"
    private const val BITS = 2_048
    private const val OTHER_BITS = 2_560

    fun run(adapterId: String, factory: () -> IssuerKeyRecordSubject): ContractReport = runCases(PORT_ID, adapterId,
        factory, listOf(ContractCase("IKR-SC-01", ::matches), ContractCase("IKR-SC-02", ::readFailure)))

    private fun policyRecord(
        number: Long, scope: TransactionScope, issuer: String, bits: Int, occurredAt: Instant = auditTime,
    ) = auditDraft(number, scope, occurredAt).copy(
            action = "SECURITY_POLICY_RELAXED", outcome = "EXECUTED", reasonCode = null,
            actor = Actor("system", "initialization"), objectRef = ObjectRef("SECURITY_POLICY", null,
                "TOKEN_RSA_MIN_BITS", null),
            policyChange = PolicyChange(PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "issuer:$issuer",
                PolicyChangeValue.RsaMinBits(3_000), PolicyChangeValue.RsaMinBits(bits), "contract:decision"))

    private fun matches(subject: IssuerKeyRecordSubject) = with(subject) {
        fixture.activeTenants()
        val archived = fixture.append(policyRecord(1, auditA, ISSUER, BITS, auditArchiveTime), auditArchiveTime,
            archived = true)
        val online = fixture.append(policyRecord(2, auditA, ISSUER, OTHER_BITS), auditTime)
        val foreign = fixture.append(policyRecord(3, auditB, OTHER_ISSUER, BITS), auditTime)
        val installed = fixture.append(policyRecord(4, auditInstallation, OTHER_ISSUER, OTHER_BITS), auditTime)
        oracle(port.isRecorded(ContractTenants.A, ISSUER, BITS) &&
            port.isRecorded(ContractTenants.A, ISSUER, OTHER_BITS) &&
            port.isRecorded(ContractTenants.B, OTHER_ISSUER, BITS)) { "exakte Übereinstimmung im Archiv und online" }
        oracle(!port.isRecorded(ContractTenants.A, ISSUER, 2_816) &&
            !port.isRecorded(ContractTenants.A, OTHER_ISSUER, BITS) &&
            !port.isRecorded(ContractTenants.B, ISSUER, BITS) &&
            !port.isRecorded(ContractTenants.B, OTHER_ISSUER, OTHER_BITS) &&
            !port.isRecorded(TenantId("audit-missing"), ISSUER, BITS)) { "Mandant, Aussteller und Zahl müssen passen" }
        oracle(fixture.chain(auditA) == listOf(archived, online) && fixture.chain(auditB) == listOf(foreign) &&
            fixture.chain(auditInstallation) == listOf(installed)) { "Lesen ändert die Ketten nicht" }
    }

    private fun readFailure(subject: IssuerKeyRecordSubject) = with(subject) {
        fixture.activeTenants()
        val existing = fixture.append(policyRecord(1, auditA, ISSUER, BITS), auditTime)
        oracle(port.isRecorded(ContractTenants.A, ISSUER, BITS)) { "positive Kontrolle vor Lesestörung" }
        fixture.setChainReadable(ContractTenants.A, false)
        expectCode(ErrorCode.PERSISTENCE_UNAVAILABLE, "Kette nicht lesbar") {
            port.isRecorded(ContractTenants.A, ISSUER, BITS)
        }
        fixture.setChainReadable(ContractTenants.A, true)
        oracle(port.isRecorded(ContractTenants.A, ISSUER, BITS) && fixture.chain(auditA) == listOf(existing)) {
            "der bestehende Eintrag bleibt nach der Störung lesbar und unverändert"
        }
    }
}
