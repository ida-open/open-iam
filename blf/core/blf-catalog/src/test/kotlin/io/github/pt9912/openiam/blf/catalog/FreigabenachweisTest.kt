package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.PackageApproval
import io.github.pt9912.openiam.blf.api.PackageSignature
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ISSUER
import io.github.pt9912.openiam.blf.model.ApprovalRole
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant

/** Freigabenachweis bei Entgegennahme, Aktivierung und Laden. */
class FreigabenachweisTest {
    private val fixture = CatalogFixture()
    private val catalog = fixture.catalog()
    private val tenant = fixture.tenant
    private val author = fixture.author
    private val approver = fixture.approver

    private fun submit(file: ByteArray = fixture.pkg(), by: Signer? = author, approvedBy: Signer? = approver) =
        catalog.submit(fixture.context(), file, fixture.approval(file, by, approvedBy)).stand

    private fun activate(stand: RuleStand) = catalog.activate(fixture.context(), stand.packageId, stand.version, stand.digest)

    private fun code(block: () -> Unit) = fixture.code(block)

    private fun active() = fixture.read { tx -> catalog.activeStands(tx, tenant) }

    private fun lastAudit() = fixture.audit.last().let { it.outcome to it.reasonCode }

    /** Aktiver Stand `anzeige` 1 und ein entgegengenommener Stand 2, den [by] und [approvedBy] unterschrieben haben. */
    private fun second(by: Signer? = author, approvedBy: Signer? = approver): Pair<RuleStand, RuleStand> {
        val first = submit()
        activate(first)
        return first to submit(fixture.pkg(version = "2"), by, approvedBy)
    }

    /** Die Aktivierung von [stand] scheitert mit [expected], der aktive Stand bleibt [first], die Abweisung ist erfasst. */
    private fun rejected(first: RuleStand, stand: RuleStand, expected: ErrorCode) {
        assertEquals(expected, code { activate(stand) })
        assertEquals(listOf(first), active())
        assertEquals("REJECTED" to expected.name, lastAudit())
    }

    /** @spec SPEC-041 d) und g) */
    @Test
    fun `Ersteller und Freigebender mit zwei Schluesseln - aktiviert, auch nach getrennter Uebergabe der Unterschriften`() {
        val first = submit(by = author, approvedBy = null)
        assertEquals(first, submit(by = null, approvedBy = approver))
        activate(first)
        assertEquals(listOf(first), active())
        val ecdsa = TestKey(KeyAlgorithm.ECDSA_P256)
        fixture.allowlist = fixture.allowlist + ecdsa.entry("k-ec", Actor(ISSUER, "dritte"))
        val second = submit(fixture.pkg(version = "2"), author, Signer(ecdsa, "k-ec"))
        activate(second)
        assertEquals(listOf(second), active())
    }

    /** @spec SPEC-041 g) (2) */
    @Test
    fun `je Rolle zaehlt die zuletzt entgegengenommene Unterschrift, keine wird ersetzt`() {
        val earlier = TestKey()
        fixture.allowlist = fixture.allowlist + earlier.entry("k-frueher", Actor(ISSUER, "frueher"))
        val stand = submit(approvedBy = Signer(earlier, "k-frueher"))
        assertEquals(stand, submit(by = null, approvedBy = approver))
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == "k-frueher") it.copy(revokedAt = Instant.parse("2026-12-01T09:30:00Z")) else it }
        activate(stand)
        assertEquals(listOf(stand), active())
        val held = ReceivedApproval.parse(
            (fixture.records.rows.getValue(tenant to RulePackageCatalog.RECEIPT).values.single().fields.getValue("signatures") as TypedValue.Text).value,
        )
        assertEquals(listOf("k-author", "k-frueher", "k-approver"), held.signatures.map { it.keyId })
    }

    /**
     * Die Komposition weist den Wert mit einer `IllegalArgumentException` ab; die Spezifikation nennt
     * `INSTALLATION_CONFIGURATION_INVALID` bei der Initialisierung.
     *
     * @spec SPEC-354
     */
    @Test
    fun `eine INSTALLATION_ID ausserhalb der Form nimmt die Komposition nicht an`() {
        listOf("", "a b", "x".repeat(65)).forEach { assertThrows<IllegalArgumentException> { fixture.catalog(it) } }
        fixture.catalog("x".repeat(64))
    }

    /** @spec SPEC-041 b) und e) */
    @Test
    fun `eine Unterschrift allein aktiviert nicht, ein neuer Stand braucht die des Erstellers`() {
        val (first, onlyAuthor) = second(approvedBy = null)
        rejected(first, onlyAuthor, ErrorCode.RULE_PACKAGE_NOT_APPROVED)
        val before = fixture.stored()
        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, code { submit(fixture.pkg(version = "3"), by = null) })
        assertEquals(before, fixture.stored())
        assertEquals("REJECTED" to "RULE_PACKAGE_NOT_APPROVED", lastAudit())
    }

    /**
     * @spec SPEC-041 c) und e)
     * @spec SEC-41
     */
    @Test
    fun `derselbe Schluessel, derselbe oeffentliche Schluessel oder derselbe Principal fuer beide Rollen - nicht freigegeben`() {
        val (first, sameKey) = second(approvedBy = Signer(fixture.authorKey, "k-author"))
        rejected(first, sameKey, ErrorCode.RULE_PACKAGE_NOT_APPROVED)

        fixture.allowlist = fixture.allowlist + fixture.authorKey.entry("k-author-2", Actor(ISSUER, "freigeber-2"))
        val samePublicKey = submit(fixture.pkg(version = "3"), author, Signer(fixture.authorKey, "k-author-2"))
        rejected(first, samePublicKey, ErrorCode.RULE_PACKAGE_NOT_APPROVED)

        val other = TestKey()
        fixture.allowlist = fixture.allowlist + other.entry("k-autorin-2", Actor(ISSUER, "autorin"))
        val samePrincipal = submit(fixture.pkg(version = "4"), author, Signer(other, "k-autorin-2"))
        rejected(first, samePrincipal, ErrorCode.RULE_PACKAGE_NOT_APPROVED)
    }

    /**
     * @spec SEC-06
     * @spec SEC-41
     * @spec SPEC-041 c)
     */
    @Test
    fun `der Ersteller gibt selbst frei, waehrend das Paket andere Personen nennt (SEC-06)`() {
        val first = submit()
        activate(first)
        val named = fixture.pkg(version = "2").decodeToString()
            .replace("\"schemaRefs\"", "\"metadata\": {\"author\": \"x\", \"approver\": \"y\"}, \"schemaRefs\"").toByteArray()
        val own = submit(named, author, Signer(fixture.authorKey, "k-author"))
        rejected(first, own, ErrorCode.RULE_PACKAGE_NOT_APPROVED)
    }

    /** @spec SPEC-041 c) und e) */
    @Test
    fun `ein Schluessel ohne Principal traegt keine Unterschrift`() {
        val anonymous = TestKey()
        fixture.allowlist = fixture.allowlist + anonymous.entry("k-anonym", null)
        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, code { submit(by = Signer(anonymous, "k-anonym")) })
        val (first, stand) = second()
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == "k-approver") it.copy(principal = null) else it }
        rejected(first, stand, ErrorCode.RULE_PACKAGE_NOT_APPROVED)
    }

    /** @spec SPEC-041 c) */
    @Test
    fun `der Principal zur Zeit der Entgegennahme zaehlt neben dem heutigen`() {
        val (first, stand) = second()
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == "k-approver") it.copy(principal = Actor(ISSUER, "autorin")) else it }
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == "k-author") it.copy(principal = Actor(ISSUER, "neu")) else it }
        rejected(first, stand, ErrorCode.RULE_PACKAGE_NOT_APPROVED)
    }

    /** @spec SPEC-041 d) und e) */
    @Test
    fun `unbekannter Schluessel, falsche Unterschrift und fremde Kurve - nicht verifiziert`() {
        val stranger = TestKey()
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { submit(by = Signer(stranger, "k-fremd")) })
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { submit(by = Signer(stranger, "k-author")) })
        val p384 = TestKey(KeyAlgorithm.ECDSA_P256, "secp384r1")
        fixture.allowlist = fixture.allowlist + p384.entry("k-p384", Actor(ISSUER, "dritte"))
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { submit(approvedBy = Signer(p384, "k-p384")) })
        assertEquals(0, fixture.stored())
        assertEquals(List(3) { "REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED" }, fixture.audit.map { it.outcome to it.reasonCode })
    }

    /** @spec SPEC-041 e) */
    @Test
    fun `abgelaufen zum Zeitpunkt der Aktivierung, signedAt ausserhalb der Gueltigkeit oder widerrufen`() {
        val (first, stand) = second()
        fixture.now = Instant.parse("2027-01-02T00:00:00Z")
        rejected(first, stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        fixture.now = Instant.parse("2026-12-01T10:00:00Z")
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == "k-approver") it.copy(revokedAt = Instant.parse("2026-12-01T09:30:00Z")) else it }
        rejected(first, stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == "k-approver") it.copy(validFrom = Instant.parse("2026-12-01T09:30:00Z")) else it }
        rejected(first, stand, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
        fixture.allowlist = fixture.allowlist.map { it.copy(revokedAt = null, validFrom = Instant.parse("2026-01-01T00:00:00Z")) }
        val backdated = Signer(fixture.approverKey, "k-approver", "2025-06-01T00:00:00.000Z")
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { submit(fixture.pkg(version = "3"), approvedBy = backdated) })
        activate(stand)
        assertEquals(listOf(stand), active())
    }

    /**
     * @spec SPEC-041 d) und e)
     * @spec SEC-41
     */
    @Test
    fun `anderer Mandant, Installation statt Mandant und andere Installation - SCOPE_MISMATCH`() {
        val file = fixture.pkg()
        val foreign = listOf(
            fixture.approval(file, scope = TransactionScope.Tenant(TenantId("b"))),
            fixture.approval(file, scope = TransactionScope.Installation),
            fixture.approval(file, installationId = "iam-zwei"),
        )
        foreign.forEach { assertEquals(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH, code { catalog.submit(fixture.context(), file, it) }) }
        assertEquals(0, fixture.stored())
        assertEquals(List(3) { "REJECTED" to "RULE_PACKAGE_SCOPE_MISMATCH" }, fixture.audit.map { it.outcome to it.reasonCode })
    }

    /**
     * @spec SEC-52
     * @spec SPEC-041 d) und e)
     */
    @Test
    fun `der Nachweis nennt einen anderen Stand als die Datei - nach der Freigabe geaendert (SEC-52)`() {
        val process = """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"], "rules": [{"ruleId": "r",
            "typeId": "identity", "effect": {"kind": "DECIDE", "decision": "D", "explanation": "x"}}],
            "processes": [{"id": "d", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"},
            "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "r"}]}]}"""
        val approval = fixture.approval(process.toByteArray())
        val changed = process.replace("\"decision\": \"D\"", "\"decision\": \"E\"").toByteArray()
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.submit(fixture.context(), changed, approval) })
        val single = catalog.submit(fixture.context(), process.toByteArray(), fixture.approval(process.toByteArray(), approvedBy = null)).stand
        assertEquals(ErrorCode.RULE_PACKAGE_NOT_APPROVED, code { activate(single) })
        assertEquals(emptyList<RuleStand>(), active())
    }

    /** Der Nachweis ist für sich gültig unterschrieben, nennt aber [approval] statt des Standes der Datei. */
    private fun foreignStand(approval: (ByteArray) -> PackageApproval) {
        val file = fixture.pkg()
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.submit(fixture.context(), file, approval(file)) })
        assertEquals(0, fixture.stored())
    }

    /** @spec SPEC-041 d) und e) */
    @Test
    fun `der Nachweis nennt eine andere packageId als die Datei - nichts wird festgehalten`() =
        foreignStand { fixture.approval(it, packageId = "anderes") }

    /** @spec SPEC-041 d) und e) */
    @Test
    fun `der Nachweis nennt eine andere version als die Datei - nichts wird festgehalten`() =
        foreignStand { fixture.approval(it, version = "2") }

    /**
     * @spec SPEC-041 e) und f)
     * @spec SEC-41
     */
    @Test
    fun `ein frueherer Stand bleibt auch mit neu geleisteter Unterschrift abgeloest`() {
        val (first, stand) = second()
        activate(stand)
        val fresh = Signer(fixture.approverKey, "k-approver", "2026-12-01T09:59:00.000Z")
        assertEquals(first, submit(fixture.pkg(), by = null, approvedBy = fresh))
        assertEquals(ErrorCode.RULE_PACKAGE_SUPERSEDED, code { activate(first) })
        assertEquals(listOf(stand), active())
    }

    /** @spec SPEC-041 g) (4) */
    @Test
    fun `Form des Nachweises nach der Berechtigung, vor jedem Inhalt`() {
        val file = fixture.pkg()
        val good = fixture.approval(file)
        val forms = listOf(
            good.copy(approvalPolicyVersion = "p 1"),
            good.copy(author = good.author!!.copy(signedAt = "2026-12-01T09:00:00Z")),
            good.copy(approver = PackageSignature("k-approver", "2026-13-01T09:00:00.000Z", good.approver!!.signature)),
        )
        forms.forEach { assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, code { catalog.submit(fixture.context(), file, it) }) }
        assertEquals(forms.size, fixture.executions)
        assertEquals(0, fixture.stored())
        assertEquals(emptyList<Any>(), fixture.audit)
    }

    /** @spec SPEC-041 g) (4) */
    @Test
    fun `ohne Berechtigung ist ACCESS_DENIED, auch bei falscher Form des Nachweises`() {
        val file = fixture.pkg()
        val malformed = fixture.approval(file).copy(approvalPolicyVersion = "p 1")
        val withoutSubmit = fixture.context("rulepackage.activate")
        assertEquals(ErrorCode.ACCESS_DENIED, code { catalog.submit(withoutSubmit, file, malformed) })
        assertEquals(0, fixture.stored())
    }

    private fun tamper(column: String, change: (String) -> String) {
        val key = fixture.tenant to RulePackageCatalog.RECEIPT
        fixture.records.rows = fixture.records.rows + (
            key to fixture.records.rows.getValue(key).mapValues { (_, record) ->
                Record(record.fields + (column to TypedValue.Text(change((record.fields.getValue(column) as TypedValue.Text).value))))
            }
            )
    }

    private fun load(stand: RuleStand, catalog: RulePackageCatalog = this.catalog) =
        fixture.read { tx -> catalog.standContent(tx, tenant, stand.packageId, stand.version) }

    /** @spec SPEC-041 d) */
    @Test
    fun `beim Laden zaehlen Digest, Bindung und Unterschriften gegen die Schluesselhistorie, nicht ihre Gueltigkeit`() {
        val stand = submit()
        activate(stand)
        fixture.now = Instant.parse("2027-06-01T00:00:00Z")
        fixture.allowlist = fixture.allowlist.map { it.copy(revokedAt = Instant.parse("2027-02-01T00:00:00Z")) }
        assertEquals(stand, load(stand)!!.stand)

        assertEquals(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH, code { load(stand, fixture.catalog("iam-zwei")) })
        val saved = fixture.records.rows
        tamper("signatures") { it.replace("\"tenantId\":\"a\"", "\"tenantId\":\"b\"") }
        assertEquals(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH, code { load(stand) })
        fixture.records.rows = saved
        tamper("content") { it.replace("\"trim\"", "\"lower\"") }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) })
        fixture.records.rows = saved
        tamper("signatures") { it.replace("\"signedAt\":\"2026-12-01T09:00:00.000Z\"", "\"signedAt\":\"2026-12-01T09:00:01.000Z\"") }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) })
        fixture.records.rows = saved
        tamper("signatures") { ReceivedApproval.parse(it).let { r -> r.copy(signatures = r.signatures.filter { s -> s.role == ApprovalRole.AUTHOR }) }.json() }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) })
        fixture.records.rows = saved
        fixture.allowlist = fixture.allowlist.filter { it.keyId != "k-author" }
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) })
    }

    /** @spec SPEC-041 i) */
    @Test
    fun `Aktivierung mit beschaedigtem Vorgaenger erfasst den versuchten Ladevorgang`() {
        val (first, next) = second()
        tamper("content") { body ->
            if ("\"version\":\"1\"" in body) body.replace("\"trim\"", "\"lower\"") else body
        }
        val caller = fixture.context()

        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code {
            catalog.activate(caller, next.packageId, next.version, next.digest)
        })
        assertEquals(listOf(first), active())
        val event = fixture.audit.last()
        assertEquals("RULE_PACKAGE_CHANGE", event.action)
        assertEquals(Actor("system", "catalog"), event.actor)
        assertEquals("REJECTED" to ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.outcome to event.reasonCode)
        assertEquals(caller.correlationId, event.correlationId)
        val approval = checkNotNull(event.ruleApproval)
        assertEquals(RuleApprovalTransition.LOADED, approval.transition)
        assertEquals(first.version to first.digest, approval.version to approval.digest)
        assertNull(approval.author)
        assertNull(approval.approver)
    }

    /**
     * SPEC-041 i): Den Stand trägt allein eine Abweisung der Prüfung beim Laden. Wirft das Lesen der Schlüssel eine
     * `BlfException` oder eine `RejectedRulePackageLoad` eines anderen Stands, erreicht ihr Code den Aufrufer von
     * `standContent` ohne Stand, und die Aktivierung des Nachfolgers erfasst keinen Ladevorgang. Eine
     * `IllegalArgumentException` beim Lesen der Schlüssel erreicht den Aufrufer unverändert, ebenfalls ohne Stand.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     */
    @Test
    fun `Ausnahme eines anderen Vertrags beim Laden traegt keinen Stand`() {
        val (first, next) = second()
        val foreign = RejectedRulePackageLoad(
            RejectedStand("fremd", "9", "sha256:" + "1".repeat(64)), ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH,
        )
        val failures = listOf(BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE), foreign)
        for (failure in failures) {
            fixture.keysFailure = failure
            val thrown = assertThrows<BlfException> { load(first) }
            assertEquals(failure.code, thrown.code)
            assertFalse(thrown is RejectedRulePackageLoad, "${failure.code}")
            val before = fixture.audit.size
            assertThrows<BlfException> { activate(next) }
            assertNull(fixture.audit.drop(before).firstNotNullOfOrNull { it.ruleApproval }, "${failure.code}")
            fixture.keysFailure = null
        }
        val unreadable = IllegalArgumentException("Allowlist unlesbar")
        fixture.keysFailure = unreadable
        assertSame(unreadable, assertThrows<IllegalArgumentException> { load(first) })
        val before = fixture.audit.size
        assertThrows<RuntimeException> { activate(next) }
        assertNull(fixture.audit.drop(before).firstNotNullOfOrNull { it.ruleApproval }, "IllegalArgumentException")
        fixture.keysFailure = null
        assertEquals(listOf(first), active())
    }

    /**
     * Wirft das Lesen der aktiven Stände in der Prüfung der Aktivierung eine Abweisung beim
     * Laden eines anderen Stands, eine `BlfException` oder eine `IllegalArgumentException`, ist das kein Ladevorgang. Die
     * `BlfException`-Typen weisen die Aktivierung mit ihrem Code ab, und das Ereignis `REJECTED` nennt den Aufrufer,
     * diesen Code und keinen Übergang; die `IllegalArgumentException` erreicht den Aufrufer unverändert ohne Ereignis.
     * Der aktive Stand bleibt.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-041 e) Abweisung mit Ereignis REJECTED
     * @spec SPEC-041 h)
     */
    @Test
    fun `Ausnahme eines anderen Vertrags in der Pruefung der Aktivierung ist kein Ladevorgang`() {
        val (first, next) = second()
        val foreign = RejectedStand("fremd", "9", "sha256:" + "1".repeat(64))
        val failures = listOf(
            RejectedRulePackageLoad(foreign, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH),
            RejectedModelLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
        )
        val caller = fixture.context()
        for (failure in failures) {
            fixture.records.failure = { operation, table -> failure.takeIf { operation == "find" && table == "blf_rule_package_state" } }
            val before = fixture.audit.size
            val thrown = assertThrows<BlfException> {
                catalog.activate(caller, next.packageId, next.version, next.digest)
            }
            fixture.records.failure = { _, _ -> null }
            assertEquals(failure.code, thrown.code)
            assertFalse(thrown is RejectedRulePackageLoad || thrown is RejectedModelLoad, "${failure::class.simpleName}")
            val event = fixture.audit.drop(before).single()
            assertEquals("REJECTED" to failure.code.name, event.outcome to event.reasonCode)
            assertEquals(Actor(ISSUER, caller.principalId), event.actor)
            assertNull(event.ruleApproval, "${failure::class.simpleName}")
        }
        val unreadable = IllegalArgumentException("Zustand unlesbar")
        fixture.records.failure = { operation, table -> unreadable.takeIf { operation == "find" && table == "blf_rule_package_state" } }
        val before = fixture.audit.size
        assertSame(unreadable, assertThrows<IllegalArgumentException> { activate(next) })
        fixture.records.failure = { _, _ -> null }
        assertEquals(before, fixture.audit.size)
        assertEquals(listOf(first), active())
    }

    private fun tamperSignature(role: ApprovalRole, earliest: Boolean) = tamper("signatures") {
        val received = ReceivedApproval.parse(it)
        val ofRole = received.signatures.filter { signature -> signature.role == role }
        val target = if (earliest) ofRole.first() else ofRole.last()
        received.copy(
            signatures = received.signatures.map { signature ->
                if (signature === target) signature.copy(signedAt = "2026-12-01T09:00:01.000Z") else signature
            },
        ).json()
    }

    /** @spec SPEC-041 d) */
    @Test
    fun `beim Laden zaehlt jede festgehaltene Unterschrift jeder Rolle, und beide Rollen muessen vorliegen`() {
        val stand = submit()
        val later = submit(
            by = Signer(fixture.authorKey, "k-author", "2026-12-01T09:58:00.000Z"),
            approvedBy = Signer(fixture.approverKey, "k-approver", "2026-12-01T09:59:00.000Z"),
        )
        assertEquals(stand, later)
        activate(stand)
        assertEquals(stand, load(stand)!!.stand)
        val saved = fixture.records.rows
        for (role in ApprovalRole.entries) {
            for (earliest in listOf(true, false)) {
                tamperSignature(role, earliest)
                assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) }, "$role, früheste=$earliest")
                fixture.records.rows = saved
            }
            tamper("signatures") { ReceivedApproval.parse(it).let { r -> r.copy(signatures = r.signatures.filter { s -> s.role != role }).json() } }
            assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) }, "ohne $role")
            fixture.records.rows = saved
        }
    }

    /** @spec SPEC-041 c) und e) */
    @Test
    fun `derselbe Schluessel in zwei Kodierungen unter zwei keyId und zwei Principals - nicht freigegeben`() {
        val first = submit()
        activate(first)
        val other = fixture.authorKey.publicKeyWithNullParameters
        assertNotEquals(fixture.authorKey.publicKey, other)
        fixture.allowlist = fixture.allowlist + fixture.authorKey.entry("k-author-kodiert", Actor(ISSUER, "freigeber-2"), encoded = other)
        val sameValue = submit(fixture.pkg(version = "2"), author, Signer(fixture.authorKey, "k-author-kodiert"))
        rejected(first, sameValue, ErrorCode.RULE_PACKAGE_NOT_APPROVED)
    }

    /** Ersteller und Freigebender unterschreiben zum Zeitpunkt [edge], ihre Schlüssel gelten ab bzw. bis [edge]. */
    private fun atEdge(edge: Instant, from: Boolean, file: ByteArray = fixture.pkg()): RuleStand {
        fixture.now = edge
        val at = edge.toString().replace("Z", ".000Z")
        fixture.allowlist = listOf(
            fixture.authorKey.entry(
                "k-author", Actor(ISSUER, "autorin"), validFrom = if (from) edge else Instant.parse("2026-01-01T00:00:00Z"),
                validUntil = if (from) Instant.parse("2027-01-01T00:00:00Z") else edge,
            ),
            fixture.approverKey.entry(
                "k-approver", Actor(ISSUER, "freigeber"), validFrom = if (from) edge else Instant.parse("2026-01-01T00:00:00Z"),
                validUntil = if (from) Instant.parse("2027-01-01T00:00:00Z") else edge,
            ),
        )
        return submit(file, by = Signer(fixture.authorKey, "k-author", at), approvedBy = Signer(fixture.approverKey, "k-approver", at))
    }

    /** @spec SPEC-041 e) */
    @Test
    fun `validFrom gleich Zeitpunkt der Aktivierung und signedAt gilt als gueltig`() {
        val stand = atEdge(Instant.parse("2026-12-01T10:00:00Z"), from = true)
        activate(stand)
        assertEquals(listOf(stand), active())
    }

    /** @spec SPEC-041 e) */
    @Test
    fun `validUntil gleich Zeitpunkt der Aktivierung und signedAt gilt als gueltig, eine Millisekunde danach nicht`() {
        val edge = Instant.parse("2026-12-01T10:00:00Z")
        val stand = atEdge(edge, from = false)
        activate(stand)
        assertEquals(listOf(stand), active())
        val next = atEdge(edge, from = false, file = fixture.pkg(version = "2"))
        fixture.now = edge.plusMillis(1)
        rejected(stand, next, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
    }

    /** Die Abweichungen von der kanonischen Form: dieselben Bytes, andere Zeichen. */
    private val abweichungen = mapOf<String, (String) -> String>(
        "Auffüllzeichen fehlen" to Kodierung::ohneAuffuellzeichen,
        "Restbits im letzten Zeichen" to Kodierung::mitRestbits,
    )

    /** Fälle, deren Abweisung ausblieb; jeder Fall läuft für sich, auch nach einem Fehlschlag des vorigen. */
    private val missed = mutableListOf<String>()

    private fun PackageApproval.withSignature(role: ApprovalRole, form: (String) -> String): PackageApproval = when (role) {
        ApprovalRole.AUTHOR -> copy(author = author!!.copy(signature = form(author!!.signature)))
        ApprovalRole.APPROVER -> copy(approver = approver!!.copy(signature = form(approver!!.signature)))
    }

    /** Die festgehaltene Unterschrift der Rolle trägt [form] statt ihres Werts. */
    private fun tamperEncoding(role: ApprovalRole, form: (String) -> String) = tamper("signatures") {
        ReceivedApproval.parse(it).let { r ->
            r.copy(signatures = r.signatures.map { s -> if (s.role == role) s.copy(signature = form(s.signature)) else s })
        }.json()
    }

    private fun keyWith(keyId: String, form: (String) -> String) {
        fixture.allowlist = fixture.allowlist.map { if (it.keyId == keyId) it.copy(publicKey = form(it.publicKey)) else it }
    }

    /** [call] endet als `RULE_PACKAGE_INTEGRITY_FAILED` mit erfasster Abweisung und [effect]; sonst steht [label] in [missed]. */
    private fun expectIntegrity(label: String, effect: () -> Unit = {}, call: () -> Unit) {
        val rows = fixture.records.rows
        val audit = fixture.audit
        try {
            assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code(call))
            assertEquals("REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED", lastAudit())
            effect()
        } catch (failure: AssertionError) {
            missed += label
        } finally {
            fixture.records.rows = rows
            fixture.audit = audit
        }
    }

    private fun assertAllRejected() = assertEquals(emptyList<String>(), missed)

    /**
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `kanonisch kodierte Unterschriften und Schluessel mit Auffuellzeichen werden entgegengenommen, aktiviert und geladen`() {
        val file = fixture.pkg()
        val approval = fixture.approval(file)
        assertEquals("==", approval.author!!.signature.takeLast(2))
        assertEquals("==", approval.approver!!.signature.takeLast(2))
        assertEquals("=", fixture.authorKey.publicKey.takeLast(1))
        val stand = catalog.submit(fixture.context(), file, approval).stand
        activate(stand)
        assertEquals(stand, load(stand)!!.stand)
        assertEquals(listOf(stand), active())
    }

    /**
     * @spec SPEC-041 e)
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `bei der Entgegennahme gilt eine nicht kanonisch kodierte Unterschrift als ungueltig - je Rolle und Abweichung`() {
        val file = fixture.pkg()
        for (role in ApprovalRole.entries) {
            for ((name, form) in abweichungen) {
                val approval = fixture.approval(file).withSignature(role, form)
                expectIntegrity("$role, $name", effect = { assertEquals(0, fixture.stored()) }) {
                    catalog.submit(fixture.context(), file, approval)
                }
            }
        }
        assertAllRejected()
    }

    /**
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `bei der Entgegennahme gilt ein nicht kanonisch kodierter oeffentlicher Schluessel als ungueltig - Ed25519 und ECDSA`() {
        val ecdsa = TestKey(KeyAlgorithm.ECDSA_P256)
        assertEquals("==", ecdsa.publicKey.takeLast(2))
        fixture.allowlist = fixture.allowlist + ecdsa.entry("k-ec", Actor(ISSUER, "dritte"))
        val file = fixture.pkg()
        val signed = listOf(
            "k-author" to fixture.approval(file),
            "k-ec" to fixture.approval(file, approvedBy = Signer(ecdsa, "k-ec")),
        )
        for ((keyId, approval) in signed) {
            for ((name, form) in abweichungen) {
                val allowlist = fixture.allowlist
                keyWith(keyId, form)
                expectIntegrity("$keyId, $name", effect = { assertEquals(0, fixture.stored()) }) {
                    catalog.submit(fixture.context(), file, approval)
                }
                fixture.allowlist = allowlist
            }
        }
        assertAllRejected()
    }

    /**
     * @spec SPEC-041 e)
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `dieselbe Unterschrift in anderer Kodierung wird nicht als neue Unterschrift festgehalten`() {
        val file = fixture.pkg()
        val stand = submit(file)
        fun held() = ReceivedApproval.parse(
            (fixture.records.rows.getValue(tenant to RulePackageCatalog.RECEIPT).values.single().fields.getValue("signatures") as TypedValue.Text).value,
        ).signatures.map { it.role to it.signature }
        val before = held()
        for ((name, form) in abweichungen) {
            val again = fixture.approval(file, by = null).withSignature(ApprovalRole.APPROVER, form)
            expectIntegrity(name, effect = { assertEquals(before, held()) }) { catalog.submit(fixture.context(), file, again) }
        }
        assertAllRejected()
        activate(stand)
        assertEquals(listOf(stand), active())
    }

    /**
     * @spec SPEC-041 e)
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `bei der Aktivierung gilt eine festgehaltene nicht kanonisch kodierte Unterschrift als ungueltig - je Rolle und Abweichung`() {
        val stand = submit()
        val saved = fixture.records.rows
        for (role in ApprovalRole.entries) {
            for ((name, form) in abweichungen) {
                tamperEncoding(role, form)
                expectIntegrity("$role, $name", effect = { assertEquals(emptyList<RuleStand>(), active()) }) { activate(stand) }
                fixture.records.rows = saved
            }
        }
        assertAllRejected()
        activate(stand)
        assertEquals(listOf(stand), active())
    }

    /**
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `bei der Aktivierung gilt ein nicht kanonisch kodierter oeffentlicher Schluessel als ungueltig - je Schluessel und Abweichung`() {
        val stand = submit()
        val allowlist = fixture.allowlist
        for (keyId in listOf("k-author", "k-approver")) {
            for ((name, form) in abweichungen) {
                keyWith(keyId, form)
                expectIntegrity("$keyId, $name", effect = { assertEquals(emptyList<RuleStand>(), active()) }) { activate(stand) }
                fixture.allowlist = allowlist
            }
        }
        assertAllRejected()
        activate(stand)
        assertEquals(listOf(stand), active())
    }

    /** Beim Laden gibt es keine erfasste Abweisung; der Fehlercode allein zählt. */
    private fun expectLoadRejected(label: String, stand: RuleStand) {
        try {
            assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { load(stand) })
        } catch (failure: AssertionError) {
            missed += label
        }
    }

    /**
     * @spec SPEC-041 e)
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `beim Laden gilt eine festgehaltene nicht kanonisch kodierte Unterschrift als ungueltig - je Rolle und Abweichung`() {
        val stand = submit()
        activate(stand)
        val saved = fixture.records.rows
        for (role in ApprovalRole.entries) {
            for ((name, form) in abweichungen) {
                tamperEncoding(role, form)
                expectLoadRejected("$role, $name", stand)
                fixture.records.rows = saved
            }
        }
        assertAllRejected()
        assertEquals(stand, load(stand)!!.stand)
    }

    /**
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `beim Laden gilt ein nicht kanonisch kodierter oeffentlicher Schluessel der Historie als ungueltig - je Schluessel und Abweichung`() {
        val stand = submit()
        activate(stand)
        val allowlist = fixture.allowlist
        for (keyId in listOf("k-author", "k-approver")) {
            for ((name, form) in abweichungen) {
                keyWith(keyId, form)
                expectLoadRejected("$keyId, $name", stand)
                fixture.allowlist = allowlist
            }
        }
        assertAllRejected()
        assertEquals(stand, load(stand)!!.stand)
    }
}
