package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistState
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.catalog.CatalogFixture.Companion.ISSUER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigInteger
import java.time.Instant
import java.util.Base64

/** Übernahme der Freigeberschlüssel eines Mandanten nach SPEC-336 Nr. 1 bis 5 über `AllowlistPort`. */
class TenantAllowlistTest {
    private val fixture = CatalogFixture()
    private val tenant = fixture.tenant
    private var initialized = true
    private val port = fixture.allowlistPort { initialized }
    private val scope = TransactionScope.Tenant(tenant)
    private val officer = Actor(ISSUER, "security-officer")

    private val keyA = TestKey()
    private val keyB = TestKey()
    private val keyC = TestKey(KeyAlgorithm.ECDSA_P256)
    private val a = keyA.entry("k-a", Actor(ISSUER, "anna"))
    private val b = keyB.entry("k-b", Actor(ISSUER, "bernd"))
    private val c = keyC.entry("k-c", Actor(ISSUER, "clara"))

    private fun apply(entries: List<AllowlistEntry>, changedBy: Actor? = officer, to: TransactionScope = scope) =
        port.apply(to, entries, changedBy)

    private fun current(of: TenantId = tenant) = fixture.read { tx -> port.current(tx, of) }

    private fun code(block: () -> Unit) = fixture.code(block)

    /**
     * SPEC-336 Nr. 2 und Nr. 3: Die erste gespeicherte Version ist 1; das Ereignis `ALLOWLIST_CHANGE` trägt `EXECUTED`,
     * `changedBy` als `actor`, `objectRef { ALLOWLIST, tenantId, version }` und die hinzugekommenen Schlüssel.
     */
    @Test
    fun `die erste Uebernahme speichert Version 1 und erfasst ALLOWLIST_CHANGE mit changedBy`() {
        assertEquals(AllowlistState(1, true), apply(listOf(b, a)))

        assertEquals(1, current().version)
        assertEquals(setOf(a, b), current().entries.toSet())
        val event = fixture.audit.single()
        assertEquals("ALLOWLIST_CHANGE", event.action)
        assertEquals("EXECUTED", event.outcome)
        assertNull(event.reasonCode)
        assertEquals(officer, event.actor)
        assertEquals(ObjectRef("ALLOWLIST", null, tenant.value, 1), event.objectRef)
        assertEquals(AllowlistChange(listOf("k-a", "k-b"), emptyList(), emptyList()), event.allowlistChange)
    }

    /** SPEC-336 Nr. 2: Verglichen wird je `keyId` ohne Bedeutung der Reihenfolge; gleicht die Liste dem Stand, geschieht nichts. */
    @Test
    fun `dieselbe Liste in anderer Reihenfolge aendert nichts und erfasst nichts`() {
        apply(listOf(a, b))

        assertEquals(AllowlistState(1, false), apply(listOf(b, a), changedBy = null))

        assertEquals(1, fixture.audit.size)
        assertEquals(1, current().version)
    }

    /** SPEC-336 Nr. 2: Eine leere Übergabe vor der ersten Übernahme meldet Version 0 ohne Änderung; nichts wird gespeichert. */
    @Test
    fun `eine leere Uebergabe vor der ersten Uebernahme ist Version 0 ohne Aenderung`() {
        assertEquals(AllowlistState(0, false), apply(emptyList()))

        assertEquals(0, fixture.stored())
        assertEquals(emptyList<Any>(), fixture.audit)
    }

    /**
     * SPEC-336 Nr. 2 bis 4: Jede Übernahme erhöht die Version um eins; geändert ist ein Eintrag mit anderem Feld, auch
     * mit anderem Principal; ohne `changedBy` ist der Actor `system/allowlist`; die vorige Version bleibt als
     * Schlüsselhistorie lesbar.
     */
    @Test
    fun `entfernter, neuer und geaenderter Schluessel ergeben die naechste Version mit Systemactor und Historie`() {
        apply(listOf(a, b))
        val bernd2 = b.copy(principal = Actor(ISSUER, "bernd-2"))

        assertEquals(AllowlistState(2, true), apply(listOf(c, bernd2), changedBy = null))

        val event = fixture.audit.last()
        assertEquals(Actor("system", "allowlist"), event.actor)
        assertEquals(ObjectRef("ALLOWLIST", null, tenant.value, 2), event.objectRef)
        assertEquals(AllowlistChange(listOf("k-c"), listOf("k-a"), listOf("k-b")), event.allowlistChange)
        assertEquals(setOf(c, bernd2), current().entries.toSet())
        assertEquals(setOf(a, b), fixture.read { tx -> port.historical(tx, tenant, 1) }!!.entries.toSet())
        assertNull(fixture.read { tx -> port.historical(tx, tenant, 3) })

        val revoked = c.copy(revokedAt = Instant.parse("2026-12-01T00:00:00Z"))
        assertEquals(AllowlistState(3, true), apply(listOf(revoked, bernd2)))
        assertEquals(AllowlistChange(emptyList(), emptyList(), listOf("k-c")), fixture.audit.last().allowlistChange)
        assertEquals(AllowlistState(4, true), apply(emptyList()))
        assertEquals(AllowlistChange(emptyList(), listOf("k-b", "k-c"), emptyList()), fixture.audit.last().allowlistChange)
    }

    /**
     * SPEC-336 Nr. 1: Eine ungültige Liste wird mit `ALLOWLIST_INVALID` nicht übernommen und als `ALLOWLIST_CHANGE` mit
     * `REJECTED` erfasst; der übernommene Stand gilt weiter, Aktivierungen gegen ihn bleiben möglich.
     */
    private fun rejected(entries: List<AllowlistEntry>) {
        val before = current()
        val events = fixture.audit.size
        assertEquals(ErrorCode.ALLOWLIST_INVALID, code { apply(entries) }, entries.joinToString { it.keyId })
        assertEquals(before, current())
        assertEquals(events + 1, fixture.audit.size)
        val event = fixture.audit.last()
        assertEquals("ALLOWLIST_CHANGE" to "REJECTED", event.action to event.outcome)
        assertEquals(ErrorCode.ALLOWLIST_INVALID.name, event.reasonCode)
        assertNull(event.allowlistChange)
        assertTrue(port.canActivate(tenant))
    }

    /** SPEC-336 Nr. 1: `keyId` ist eindeutig. */
    @Test
    fun `eine doppelte keyId macht die Liste ungueltig`() {
        apply(listOf(a))
        rejected(listOf(a, b.copy(keyId = "k-a")))
    }

    /**
     * SPEC-336 Nr. 1: Ein öffentlicher Schlüssel trägt in allen Einträgen, auch unter mehreren `keyId`, denselben
     * Principal oder in allen keinen. Derselbe Schlüssel unter zwei `keyId` mit demselben Principal ist gültig.
     */
    @Test
    fun `ein Schluessel unter zwei keyId mit zwei Principals oder einmal ohne Principal ist ungueltig`() {
        rejected(listOf(a, a.copy(keyId = "k-a2", principal = Actor(ISSUER, "zweite"))))
        rejected(listOf(a, a.copy(keyId = "k-a2", principal = null)))
        rejected(listOf(c, c.copy(keyId = "k-c2", principal = Actor(ISSUER, "zweite"))))

        assertEquals(AllowlistState(1, true), apply(listOf(a, a.copy(keyId = "k-a2"), b.copy(principal = null))))
    }

    /** SPEC-336 Nr. 1, SPEC-463 Nr. 6 c): `publicKey` ist Base64 mit Auffüllzeichen in kanonischer Form. */
    @Test
    fun `ein nicht kanonisch kodierter oeffentlicher Schluessel macht die Liste ungueltig`() {
        rejected(listOf(a.copy(publicKey = Kodierung.ohneAuffuellzeichen(a.publicKey))))
        rejected(listOf(a.copy(publicKey = Kodierung.mitRestbits(a.publicKey))))
        rejected(listOf(a.copy(publicKey = "kein Base64")))
    }

    /**
     * SPEC-336 Nr. 1: Dekodiert trägt `publicKey` DER `SubjectPublicKeyInfo` mit Ed25519 bzw. EC auf P-256 passend zu
     * `algorithm`; ein Ed25519-Schlüssel mit NULL-Parametern ist keine DER-Form nach RFC 8410.
     */
    @Test
    fun `Algorithmus, Kurve und DER-Form passen zum Schluessel, sonst ist die Liste ungueltig`() {
        rejected(listOf(a.copy(algorithm = KeyAlgorithm.ECDSA_P256)))
        rejected(listOf(c.copy(algorithm = KeyAlgorithm.ED25519)))
        rejected(listOf(TestKey(KeyAlgorithm.ECDSA_P256, "secp384r1").entry("k-p384", Actor(ISSUER, "dritte"))))
        rejected(listOf(a.copy(publicKey = keyA.publicKeyWithNullParameters)))
    }

    /**
     * SPEC-336 Nr. 1 mit SPEC-463 Nr. 6 c): Ein Ed25519-Schlüssel ist ein Punkt, der nach RFC 8032 §5.1.3 dekodiert:
     * `y` kleiner als p, `x` aus `y` berechenbar, und `x = 0` nie mit gesetztem Vorzeichenbit.
     */
    @Test
    fun `ein Ed25519-Punkt, der nach RFC 8032 nicht dekodiert, macht die Liste ungueltig`() {
        val field = BigInteger.TWO.pow(255) - BigInteger.valueOf(19)
        rejected(listOf(a.copy(publicKey = ed25519(field, odd = false))))
        rejected(listOf(a.copy(publicKey = ed25519(BigInteger.TWO, odd = false))))
        rejected(listOf(a.copy(publicKey = ed25519(BigInteger.ONE, odd = true))))
    }

    /** SPEC-336 Nr. 1: EC auf der benannten Kurve P-256 — ein Punkt außerhalb der Kurve ist kein solcher Schlüssel. */
    @Test
    fun `ein P-256-Punkt ausserhalb der Kurve macht die Liste ungueltig`() {
        val encoded = Base64.getDecoder().decode(c.publicKey)
        encoded[encoded.size - 1] = (encoded[encoded.size - 1].toInt() xor 1).toByte()
        rejected(listOf(c.copy(publicKey = Base64.getEncoder().encodeToString(encoded))))
    }

    /**
     * SPEC-336 Nr. 1: EC auf der benannten Kurve P-256 — die Koordinaten eines Punkts sind Elemente des Körpers, also
     * kleiner als p. Der Punkt mit x = 5 liegt auf der Kurve und ist gültig; dieselbe Koordinate um p erhöht nicht.
     */
    @Test
    fun `eine P-256-Koordinate ab p macht die Liste ungueltig`() {
        val y = "459243b9aa581806fe913bce99817ade11ca503c64d9a3c533415c083248fbcc"
        val point = c.copy(keyId = "k-p", publicKey = p256("0".repeat(63) + "5", y))
        assertEquals(AllowlistState(1, true), apply(listOf(point)))
        rejected(listOf(point.copy(publicKey = p256("ffffffff00000001000000000000000000000001000000000000000000000004", y))))
    }

    /**
     * SPEC-336 Nr. 1, SPEC-302: Für einen unbekannten oder gelöschten Mandanten ist das `TENANT_UNKNOWN`, für einen
     * gesperrten oder zur Löschung anstehenden `TENANT_SUSPENDED`; übernommen wird nichts.
     */
    @Test
    fun `ein nicht aktiver Mandant uebernimmt nichts`() {
        listOf(
            null to ErrorCode.TENANT_UNKNOWN,
            TenantState.DELETED to ErrorCode.TENANT_UNKNOWN,
            TenantState.SUSPENDED to ErrorCode.TENANT_SUSPENDED,
            TenantState.DELETION_PENDING to ErrorCode.TENANT_SUSPENDED,
        ).forEach { (state, expected) ->
            fixture.tenantStates = state?.let { mapOf(tenant to it) }.orEmpty()
            assertEquals(expected, code { apply(listOf(a)) }, state.toString())
        }
        assertEquals(0, fixture.stored())
    }

    /** SPEC-336 Nr. 1: Vor der Initialisierung ist die Übergabe `NOT_INITIALIZED`. */
    @Test
    fun `vor der Initialisierung ist die Uebergabe NOT_INITIALIZED`() {
        initialized = false
        assertEquals(ErrorCode.NOT_INITIALIZED, code { apply(listOf(a)) })
        assertEquals(0, fixture.stored())
    }

    /**
     * LH-FA-36, SPEC-336 Nr. 2: Maßgeblich ist der Stand des Mandanten; die Übernahme in einem Mandanten lässt den eines
     * anderen leer, und dessen erste Übernahme ist wieder Version 1.
     */
    @Test
    fun `der Stand eines Mandanten gilt nicht fuer einen fremden Mandanten`() {
        val foreign = TenantId("b")
        fixture.tenantStates = mapOf(tenant to TenantState.ACTIVE, foreign to TenantState.ACTIVE)
        apply(listOf(a, b))

        assertEquals(AdoptedAllowlist(0, emptyList()), current(foreign))
        assertEquals(AllowlistState(1, true), apply(listOf(c), to = TransactionScope.Tenant(foreign)))
        assertEquals(listOf(c), current(foreign).entries)
        assertEquals(setOf(a, b), current().entries.toSet())
    }

    /**
     * SPEC-441 Nr. 2 e), SPEC-336 Nr. 5: Bei `CONFLICT` läuft die Übernahme erneut, insgesamt höchstens
     * `TRANSACTION_MAX_ATTEMPTS` (5) mal; danach ist sie `PERSISTENCE_UNAVAILABLE`, der Stand bleibt, und die Instanz
     * weist Aktivierungen ab, bis eine Übergabe gelingt.
     */
    @Test
    fun `nach fuenf CONFLICT ist die Uebernahme PERSISTENCE_UNAVAILABLE und sperrt die Aktivierung bis zur naechsten`() {
        fixture.conflicts = 4
        assertEquals(AllowlistState(1, true), apply(listOf(a)))
        assertEquals(5, fixture.executions)

        fixture.executions = 0
        fixture.conflicts = 5
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(a, b)) })
        assertEquals(5, fixture.executions)
        assertEquals(listOf(a), current().entries)
        assertFalse(port.canActivate(tenant))

        assertEquals(AllowlistState(1, false), apply(listOf(a)))
        assertTrue(port.canActivate(tenant))
    }

    /**
     * SPEC-441 Nr. 2 e), SPEC-336 Nr. 5: Ein anderer Fehlschlag als `CONFLICT` läuft nicht erneut; die Transaktion
     * schreibt nichts fest, die Übergabe ist `PERSISTENCE_UNAVAILABLE` und sperrt die Aktivierung.
     */
    @Test
    fun `ein Fehler beim Schreiben laeuft nicht erneut und sperrt die Aktivierung`() {
        fixture.auditFailure = IllegalStateException("Audit nicht erreichbar")

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(a)) })

        assertEquals(1, fixture.executions)
        assertEquals(0, fixture.stored())
        assertEquals(emptyList<Any>(), fixture.audit)
        assertFalse(port.canActivate(tenant))
    }

    /**
     * Lesart von SPEC-336 Nr. 1 und Nr. 5: Eine ungültige Liste ist keine Übernahme; scheitert auch ihre Erfassung, gilt
     * der übernommene Stand weiter, und Aktivierungen gegen ihn bleiben möglich.
     */
    @Test
    fun `scheitert die Erfassung einer ungueltigen Liste, bleibt die Aktivierung moeglich`() {
        apply(listOf(a))
        fixture.auditFailure = IllegalStateException("Audit nicht erreichbar")

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(a, a.copy(keyId = "k-a2", principal = null))) })

        assertTrue(port.canActivate(tenant))
        assertEquals(listOf(a), current().entries)
    }

    /** P-256-Schlüssel in DER `SubjectPublicKeyInfo` mit dem unkomprimierten Punkt aus [x] und [y] (je 64 Hexziffern). */
    private fun p256(x: String, y: String): String {
        val header = "3059301306072a8648ce3d020106082a8648ce3d03010703420004"
        return Base64.getEncoder().encodeToString((header + x + y).chunked(2).map { it.toInt(16).toByte() }.toByteArray())
    }

    /** Ed25519-Schlüssel in DER `SubjectPublicKeyInfo` aus dem Wert [y] und dem Vorzeichenbit von x (RFC 8032 §5.1.2). */
    private fun ed25519(y: BigInteger, odd: Boolean): String {
        val point = ByteArray(32)
        val big = y.toByteArray().reversedArray()
        big.copyInto(point, 0, 0, minOf(32, big.size))
        if (odd) point[31] = (point[31].toInt() or 0x80).toByte()
        val header = byteArrayOf(0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00)
        return Base64.getEncoder().encodeToString(header + point)
    }
}
