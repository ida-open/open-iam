package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.VerificationResult
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.NOW
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.SYSTEM
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.assertCode
import io.github.pt9912.openiam.blf.testing.KatalogWelt.Companion.paket
import java.util.Base64
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.function.Executable

/**
 * Übernahme, Freigabe und Schlüsselhistorie über `TenantAllowlist` und `RulePackageCatalog` auf den
 * gebundenen Fakes ([KatalogWelt]): Stände und Quittungen im Satzspeicher, Ereignisse in der Kette.
 */
class TenantAllowlistCatalogTest {
    private val welt = KatalogWelt()
    private val freigabe = Freigabe()
    private val other = Freigabe()

    /**
     * Die leere Liste ist Version 0 ohne Änderung, die Reihenfolge der Einträge ändert den Stand
     * nicht, doppelte Kennung oder Schlüssel, eine abweichende Kodierung, falscher Algorithmus und eine fremde Kurve
     * sind `ALLOWLIST_INVALID`; die Kette führt die angenommenen Stände mit Version, Urheber und Differenz und je
     * Abweisung `ALLOWLIST_INVALID`.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 2
     * @spec SPEC-336 Nr. 3
     */
    @Test
    fun `Version null, kanonische Schluessel, Gleichheit und Wertdifferenz in der Kette`() {
        val instanz = welt.Instanz()
        val tenant = welt.tenant()
        val port = instanz.allowlist
        val keys = freigabe.eintraege + freigabe.ecKey()
        val officer = Actor("https://idp.example", "security-officer")
        assertEquals(AllowlistState(0, false), port.apply(tenant, emptyList()))
        assertEquals(AllowlistState(1, true), port.apply(tenant, keys, officer))
        assertEquals(AllowlistState(1, false), port.apply(tenant, keys.reversed()))

        val first = keys.first()
        val bad = listOf(
            keys + first,
            keys + first.copy(keyId = "andere-kennung", principal = null),
            listOf(first.copy(publicKey = first.publicKey.removeSuffix("="))),
            listOf(first.copy(algorithm = KeyAlgorithm.ECDSA_P256)),
            listOf(freigabe.ecKey("secp384r1")),
        )
        for (list in bad) {
            assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, list) }
        }
        assertEquals(AllowlistState(1, false), port.apply(tenant, keys))
        val renamed = first.copy(principal = officer)
        val added = keys.last().copy(keyId = "neu")
        val replacement = listOf(renamed, keys.last(), added)
        assertEquals(AllowlistState(2, true), port.apply(tenant, replacement))
        assertEquals(AllowlistState(2, false), port.apply(tenant, replacement.reversed()))
        assertEquals(AllowlistState(3, true), port.apply(tenant, emptyList()))
        assertEquals(AllowlistState(3, false), port.apply(tenant, emptyList()))

        val events = welt.allowlistEvents(tenant)
        val accepted = events.filter { it.outcome == "EXECUTED" }
        assertEquals(listOf(1L, 2L, 3L), accepted.map { it.objectRef.version })
        assertEquals(listOf(officer, SYSTEM, SYSTEM), accepted.map { it.actor })
        assertEquals(keys.map { it.keyId }.sorted(), accepted[0].allowlistChange?.addedKeyIds)
        assertEquals(
            AllowlistChange(listOf("neu"), listOf(Freigabe.FREIGEBER), listOf(Freigabe.ERSTELLER)),
            accepted[1].allowlistChange,
        )
        assertEquals(
            List(bad.size) { ErrorCode.ALLOWLIST_INVALID.name },
            events.filter { it.outcome == "REJECTED" }.map { it.reasonCode },
        )
    }

    /**
     * Die Abweisung steht in der Kette des Mandanten mit `ALLOWLIST_INVALID`, als `actor` `changedBy`,
     * ohne es `system/allowlist`, mit der `version` des weiter geltenden Stands (vor der ersten Übernahme 0) und ohne
     * `allowlistChange`; ein anderer Mandant bleibt ohne Ereignis, die Aktivierung gegen den Stand gelingt, und die
     * Prüfung der Kette endet `OK` ohne Befund.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands`() {
        val instanz = welt.Instanz()
        val tenant = welt.tenant()
        val foreign = welt.tenant()
        val port = instanz.allowlist
        val officer = Actor("https://idp.example", "security-officer")
        val invalid = freigabe.eintraege + freigabe.eintraege.first()
        for (by in listOf(officer, null)) {
            assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, invalid, by) }
        }
        assertEquals(AllowlistState(1, true), port.apply(tenant, freigabe.eintraege))
        assertEquals(AllowlistState(2, true), port.apply(tenant, freigabe.eintraege + freigabe.ecKey()))
        for (by in listOf(officer, null)) {
            assertCode(ErrorCode.ALLOWLIST_INVALID) { port.apply(tenant, invalid, by) }
        }
        val stand = submit(instanz, tenant, "1.0.0")
        assertEquals(stand, instanz.activate(tenant, stand))

        val rejected = welt.allowlistEvents(tenant).filter { it.outcome == "REJECTED" }
        assertEquals(4, rejected.size)
        val cells = listOf(officer to 0L, SYSTEM to 0L, officer to 2L, SYSTEM to 2L)
        val fields = cells.withIndex().flatMap { (cell, expected) ->
            val event = rejected[cell]
            val objectRef = ObjectRef("ALLOWLIST", null, tenant.tenantId.value, expected.second)
            listOf(
                Executable { assertEquals(expected.first, event.actor, "actor der Abweisung $cell") },
                Executable { assertEquals(objectRef, event.objectRef, "objectRef der Abweisung $cell") },
                Executable { assertEquals(ErrorCode.ALLOWLIST_INVALID.name, event.reasonCode, "reasonCode $cell") },
                Executable { assertEquals(null, event.allowlistChange, "allowlistChange der Abweisung $cell") },
                Executable { assertEquals(tenant.tenantId, event.tenantId, "tenantId der Abweisung $cell") },
            )
        }
        val chain = Executable {
            val verification = welt.verify(tenant)
            assertEquals(VerificationResult.OK to emptyList<Any>(), verification.result to verification.findings)
        }
        assertAll(fields + Executable { assertTrue(welt.allowlistEvents(foreign).isEmpty()) } + chain)
    }

    /**
     * Lässt sich die Abweisung nicht in die Kette schreiben, meldet die Übergabe
     * `PERSISTENCE_UNAVAILABLE` ohne Ereignis; eine Sperre nach Nr. 5 entsteht nicht, die Aktivierung gegen den Stand
     * gelingt, und der Stand ist unverändert.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `nicht erfassbare Abweisung meldet PERSISTENCE_UNAVAILABLE ohne Ereignis und ohne Sperre`() {
        val instanz = welt.Instanz()
        val tenant = welt.tenant()
        val port = instanz.allowlist
        port.apply(tenant, freigabe.eintraege)
        val stand = submit(instanz, tenant, "1.0.0")

        val actorWithInvalidAuditValue = Actor("https://idp.example", 0xD800.toChar().toString())
        welt.scheitertAuditBei = { draft ->
            if (draft.actor == actorWithInvalidAuditValue) TransactionFailed(TransactionFailed.Kind.UNAVAILABLE) else null
        }
        assertCode(ErrorCode.PERSISTENCE_UNAVAILABLE) {
            port.apply(tenant, freigabe.eintraege + freigabe.eintraege.first(), actorWithInvalidAuditValue)
        }
        assertEquals(listOf("EXECUTED"), welt.allowlistEvents(tenant).map { it.outcome })
        assertEquals(stand, instanz.activate(tenant, stand))
        assertEquals(AllowlistState(1, false), port.apply(tenant, freigabe.eintraege))
    }

    /**
     * Schlüssel, deren Punkt ungültig ist, sind `ALLOWLIST_INVALID`; der Stand bleibt wirksam.
     *
     * @spec SPEC-336 Nr. 1
     */
    @TestFactory
    fun `Kanonische Schluesselhuellen mit ungueltigen Punkten aendern den Stand nicht`(): List<DynamicTest> {
        val ec = freigabe.ecKey()
        val cases = listOf(
            "P-256 neben der Kurve" to replacePoint(ec, ByteArray(64)),
            "Ed25519 y ausserhalb des Felds" to edPoint("edffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff7f"),
            "Ed25519 y ohne x" to edPoint("0200000000000000000000000000000000000000000000000000000000000000"),
            "Ed25519 x=0 mit gesetztem Bit" to edPoint("0100000000000000000000000000000000000000000000000000000000000080"),
            "Ed25519 neutrales Element" to edPoint("0100000000000000000000000000000000000000000000000000000000000000"),
            // Der Basispunkt mit der Addition des Punkts (0, -1) hat einen Torsionsanteil.
            "Ed25519 gemischte Ordnung" to edPoint("9599999999999999999999999999999999999999999999999999999999999999"),
        )
        return cases.map { (name, entry) ->
            DynamicTest.dynamicTest(name) { rejectPoint(freigabe.eintraege + ec, entry) }
        }
    }

    private fun rejectPoint(accepted: List<AllowlistEntry>, rejected: AllowlistEntry) {
        val frisch = KatalogWelt()
        val instanz = frisch.Instanz()
        val owner = instanz.allowlist
        val tenant = frisch.tenant()
        owner.apply(tenant, accepted)

        assertCode(ErrorCode.ALLOWLIST_INVALID) { owner.apply(tenant, listOf(rejected)) }
        assertEquals(AllowlistState(1, false), owner.apply(tenant, accepted))
        val stand = submit(instanz, tenant, "1.0.0")
        assertEquals(stand, instanz.activate(tenant, stand))
        assertEquals(listOf("EXECUTED", "REJECTED"), frisch.allowlistEvents(tenant).map { it.outcome })
    }

    /**
     * Gesperrte und zur Löschung vorgemerkte Mandanten sind `TENANT_SUSPENDED`, gelöschte und
     * unbekannte `TENANT_UNKNOWN`, je ohne Ereignis; ein Mandant ohne Liste nimmt kein Paket an; vor der
     * Initialisierung ist die Übergabe `NOT_INITIALIZED`.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `Mandanten gesperrt, geloescht und getrennt`() {
        val instanz = welt.Instanz()
        val good = welt.tenant()
        val blocked = welt.tenant(TenantState.SUSPENDED)
        val pending = welt.tenant(TenantState.DELETION_PENDING)
        val deleted = welt.tenant(TenantState.DELETED)
        val isolated = welt.tenant()
        val port = instanz.allowlist
        port.apply(good, freigabe.eintraege)
        for (scope in listOf(blocked, pending)) {
            assertCode(ErrorCode.TENANT_SUSPENDED) { port.apply(scope, freigabe.eintraege) }
            assertTrue(welt.allowlistEvents(scope).isEmpty())
        }
        for (scope in listOf(deleted, welt.scope())) {
            assertCode(ErrorCode.TENANT_UNKNOWN) { port.apply(scope, freigabe.eintraege) }
            assertTrue(welt.allowlistEvents(scope).isEmpty())
        }
        assertEquals(AllowlistState(0, false), port.apply(isolated, emptyList()))
        assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) {
            val file = paket()
            instanz.submit(isolated, file, freigabe.nachweis(isolated.tenantId, file))
        }
        instanz.initialized = false
        assertCode(ErrorCode.NOT_INITIALIZED) { port.apply(good, emptyList()) }
    }

    /**
     * Eine abgewiesene Liste ändert nichts; fehlt der Freigebende im neuen Stand, ist er abgelaufen,
     * widerrufen oder ersetzt, ist die Aktivierung eines neuen Stands `RULE_PACKAGE_INTEGRITY_FAILED`, der aktive Stand
     * lädt weiter. Liste und Empfang laufen über eine zweite Instanz derselben Daten.
     *
     * @spec SPEC-336 Nr. 4
     */
    @Test
    fun `Ablehnung, Ersetzung, Ablauf und Widerruf betreffen nur neue Aktivierungen`() {
        val writer = welt.Instanz()
        val replica = welt.Instanz()
        val tenant = welt.tenant()
        writer.allowlist.apply(tenant, freigabe.eintraege)
        val current = submit(replica, tenant, "1.0.0")
        assertCode(ErrorCode.ALLOWLIST_INVALID) {
            writer.allowlist.apply(tenant, freigabe.eintraege + freigabe.eintraege.first())
        }
        writer.activate(tenant, current)
        val candidate = submit(writer, tenant, "1.0.1")
        val approver = freigabe.eintraege.last()
        val unavailable = listOf(
            freigabe.eintraege.dropLast(1),
            freigabe.eintraege.dropLast(1) + approver.copy(validUntil = NOW.minusSeconds(1)),
            freigabe.eintraege.dropLast(1) + approver.copy(revokedAt = NOW),
            freigabe.eintraege.dropLast(1) + other.eintraege.last(),
        )
        for (entries in unavailable) {
            replica.allowlist.apply(tenant, entries)
            assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { writer.activate(tenant, candidate) }
            assertEquals(current, writer.load(tenant, current))
        }
    }

    /**
     * Ein Beleg ohne Listenversion lädt mit den Altschlüsseln des Betreibers; nach einer Rotation trägt
     * eine weitere Unterschrift die neue Version, der gemischte Beleg wird aktiv und lädt nach einem weiteren Wechsel;
     * eine Instanz mit anderen Altschlüsseln lädt ihn nicht.
     *
     * @spec SPEC-336 Nr. 4
     */
    @Test
    fun `Gemischter Altbeleg laedt nach Rotation mit operatorgebundenen Altschluesseln`() {
        val instanz = welt.Instanz(legacyKeys = freigabe.eintraege)
        val tenant = welt.tenant()
        instanz.allowlist.apply(tenant, freigabe.eintraege)
        val file = paket()
        val firstApproval = freigabe.nachweis(tenant.tenantId, file, freigabe = false)
        val stand = instanz.submit(tenant, file, firstApproval)
        assertEquals(listOf(1L), receiptVersions(tenant, stand, stripVersion = true))
        assertEquals(listOf(null), receiptVersions(tenant, stand))

        instanz.allowlist.apply(tenant, listOf(freigabe.eintraege.first(), other.eintraege.last()))
        val approval = other.nachweis(tenant.tenantId, file).copy(author = null)
        assertEquals(stand, instanz.submit(tenant, file, approval))
        assertEquals(listOf(null, 2L), receiptVersions(tenant, stand))
        assertEquals(stand, instanz.activate(tenant, stand))
        instanz.allowlist.apply(tenant, other.eintraege)
        assertEquals(stand, instanz.load(tenant, stand))
        val incorrect = welt.Instanz(legacyKeys = other.eintraege)
        assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { incorrect.load(tenant, stand) }
    }

    /**
     * Ein Ladeaufruf liest die Schlüsselhistorie einer Version einmal, jeder weitere Aufruf liest neu;
     * eine verfälschte Signaturzeit ist `RULE_PACKAGE_INTEGRITY_FAILED` nach einem Lesen. `SPEC-336` Nr. 4 nennt die
     * Schlüsselhistorie und keine Zahl der Lesungen; der Fall hält die Zahl des Ist-Stands fest.
     */
    @Test
    fun `warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder Folgeaufruf liest neu`() {
        val history = welt.historie
        val instanz = welt.Instanz()
        val tenant = welt.tenant()
        instanz.allowlist.apply(tenant, freigabe.eintraege)
        val stand = submit(instanz, tenant, "1.0.0")
        instanz.activate(tenant, stand)
        assertEquals(listOf(1L, 1L), receiptVersions(tenant, stand))
        assertEquals(stand, instanz.load(tenant, stand))
        history.count = 0

        welt.unit.execute(tenant) { tx ->
            assertEquals(stand, instanz.view.standContent(tx, tenant.tenantId, stand.packageId, stand.version)?.stand)
            assertEquals(1, history.count, "Historien-Lesen im warmen Ladeaufruf")
            assertEquals(stand, instanz.view.standContent(tx, tenant.tenantId, stand.packageId, stand.version)?.stand)
            assertEquals(2, history.count, "Jeder Aufruf liest seine Historie")
        }
        for (index in 0..1) {
            val original = welt.changeReceipt(tenant, stand, "signatures") { corruptSignedAt(it, index) }
            history.count = 0
            assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { instanz.load(tenant, stand) }
            assertEquals(1, history.count)
            welt.changeReceipt(tenant, stand, "signatures") { original }
        }
    }

    /**
     * Unterschriften gegen verschiedene Listenversionen lesen je Version die Historie einmal; scheitert
     * die frühe Unterschrift, wird die spätere Version nicht mehr gelesen. `SPEC-336` Nr. 4 nennt die
     * Schlüsselhistorie und keine Zahl der Lesungen; der Fall hält die Zahl des Ist-Stands fest.
     */
    @Test
    fun `verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen ab`() {
        val history = welt.historie
        val instanz = welt.Instanz()
        val tenant = welt.tenant()
        val file = paket()
        instanz.allowlist.apply(tenant, freigabe.eintraege)
        val author = freigabe.nachweis(tenant.tenantId, file, freigabe = false)
        val stand = instanz.submit(tenant, file, author)
        val laterKeys = freigabe.eintraege + freigabe.ecKey()
        assertEquals(AllowlistState(2, true), instanz.allowlist.apply(tenant, laterKeys))
        val approver = freigabe.nachweis(tenant.tenantId, file).copy(author = null)
        assertEquals(stand, instanz.submit(tenant, file, approver))
        instanz.activate(tenant, stand)
        assertEquals(listOf(1L, 2L), receiptVersions(tenant, stand))

        history.count = 0
        assertEquals(stand, instanz.load(tenant, stand))
        assertEquals(2, history.count)

        welt.changeReceipt(tenant, stand, "signatures") { corruptSignedAt(it, 0) }
        history.count = 0
        history.afterRead = { read -> check(read == 1) { "Spätere historische Liste abgefragt" } }
        assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { instanz.load(tenant, stand) }
        assertEquals(1, history.count)
    }

    /**
     * Ein veränderter Inhalt ist `RULE_PACKAGE_INTEGRITY_FAILED`, eine Bindung an einen anderen Mandanten
     * `RULE_PACKAGE_SCOPE_MISMATCH`, beide ohne ein Lesen der Schlüsselhistorie.
     *
     * @spec SPEC-041 d)
     * @spec SPEC-041 e)
     */
    @Test
    fun `Digest und falsche Mandantenbindung werden vor der Schluesselhistorie abgewiesen`() {
        val history = welt.historie
        val instanz = welt.Instanz()
        val owner = welt.tenant()
        val another = welt.tenant()
        instanz.allowlist.apply(owner, freigabe.eintraege)
        instanz.allowlist.apply(another, other.eintraege)
        val stand = submit(instanz, owner, "1.0.0")
        instanz.activate(owner, stand)
        welt.changeReceipt(owner, stand, "signatures") {
            val binding = it.replace(owner.tenantId.value, another.tenantId.value)
            binding.replace(""""allowlistVersion":1""", """"allowlistVersion":99""")
        }
        welt.changeReceipt(owner, stand, "content") { "$it " }
        history.count = 0

        assertCode(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { instanz.load(owner, stand) }
        assertEquals(0, history.count)
        welt.changeReceipt(owner, stand, "content") { it.dropLast(1) }
        assertCode(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH) { instanz.load(owner, stand) }
        assertEquals(0, history.count)
    }

    private fun submit(instanz: KatalogWelt.Instanz, scope: TransactionScope.Tenant, version: String): RuleStand {
        val file = paket(version)
        return instanz.submit(scope, file, freigabe.nachweis(scope.tenantId, file))
    }

    private fun corruptSignedAt(receipt: String, index: Int): String {
        val signatureTime = Regex(""""signedAt":"[^"]+"""").findAll(receipt).elementAt(index)
        return receipt.replaceRange(signatureTime.range, """"signedAt":"2026-12-08T11:00:00.001Z"""")
    }

    private fun edPoint(encodedPoint: String): AllowlistEntry =
        replacePoint(freigabe.eintraege.first(), HexFormat.of().parseHex(encodedPoint))

    private fun replacePoint(entry: AllowlistEntry, point: ByteArray): AllowlistEntry {
        val bytes = Base64.getDecoder().decode(entry.publicKey)
        point.copyInto(bytes, bytes.size - point.size)
        return entry.copy(publicKey = Base64.getEncoder().encodeToString(bytes))
    }

    /** Die Listenversion je Unterschrift der Quittung; [stripVersion] entfernt sie vorher aus dem gespeicherten Beleg. */
    private fun receiptVersions(
        scope: TransactionScope.Tenant,
        stand: RuleStand,
        stripVersion: Boolean = false,
    ): List<Long?> = welt.unit.execute(scope) { tx ->
        val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        val records = welt.welt.records
        val row = checkNotNull(records.get(tx, scope.tenantId, KatalogWelt.RECEIPT, key, LockMode.EXCLUSIVE))
        val encoded = row.fields.getValue("signatures") as TypedValue.Text
        val receipt = JsonReader.read(encoded.value) as Map<*, *>
        val signatures = (receipt["signatures"] as List<*>).map { it as Map<*, *> }
        if (stripVersion) {
            val legacy = receipt.mapKeys { it.key as String }.toMutableMap()
            legacy["signatures"] = signatures.map { it.mapKeys { entry -> entry.key as String } - "allowlistVersion" }
            val changed = Record(mapOf("signatures" to TypedValue.Text(CanonicalJson.write(legacy))))
            check(records.update(tx, scope.tenantId, KatalogWelt.RECEIPT, key, Record(mapOf("signatures" to encoded)),
                changed))
        }
        signatures.map { it["allowlistVersion"] as Long? }
    }
}
