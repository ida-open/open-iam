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
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import java.math.BigInteger
import java.time.Instant
import java.util.Base64

/** Übernahme der Freigeberschlüssel eines Mandanten über `AllowlistPort`. */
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

    private fun current(of: TenantId = tenant) = fixture.read { tx -> port.current(tx, TransactionScope.Tenant(of)) }

    private fun code(block: () -> Unit) = fixture.handoverCode(block)

    /**
     * Die erste gespeicherte Version ist 1; das Ereignis `ALLOWLIST_CHANGE` trägt `EXECUTED`,
     * `changedBy` als `actor`, `objectRef { ALLOWLIST, tenantId, version }` und die hinzugekommenen Schlüssel.
     *
     * @spec SPEC-336 Nr. 2 und Nr. 3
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

    /**
     * Verglichen wird je `keyId` ohne Bedeutung der Reihenfolge; gleicht die Liste dem Stand, geschieht nichts.
     *
     * @spec SPEC-336 Nr. 2
     */
    @Test
    fun `dieselbe Liste in anderer Reihenfolge aendert nichts und erfasst nichts`() {
        apply(listOf(a, b))

        assertEquals(AllowlistState(1, false), apply(listOf(b, a), changedBy = null))

        assertEquals(1, fixture.audit.size)
        assertEquals(1, current().version)
    }

    /**
     * Eine leere Übergabe vor der ersten Übernahme meldet Version 0 ohne Änderung; nichts wird gespeichert.
     *
     * @spec SPEC-336 Nr. 2
     */
    @Test
    fun `eine leere Uebergabe vor der ersten Uebernahme ist Version 0 ohne Aenderung`() {
        assertEquals(AllowlistState(0, false), apply(emptyList()))

        assertEquals(0, fixture.stored())
        assertEquals(emptyList<Any>(), fixture.audit)
    }

    /**
     * Jede Übernahme erhöht die Version um eins; geändert ist ein Eintrag mit anderem Feld, auch
     * mit anderem Principal oder `revokedAt`; ohne `changedBy` ist der Actor `system/allowlist`; die vorige Version
     * bleibt als Schlüsselhistorie lesbar. Der übernommene Stand trägt jedes Feld, sodass dieselbe Liste danach nichts
     * ändert.
     *
     * @spec SPEC-336 Nr. 2 bis 4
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
        assertEquals(setOf(a, b), fixture.read { tx -> port.historical(tx, scope, 1) }!!.entries.toSet())
        assertNull(fixture.read { tx -> port.historical(tx, scope, 3) })

        val revoked = c.copy(revokedAt = Instant.parse("2026-12-01T00:00:00Z"))
        assertEquals(AllowlistState(3, true), apply(listOf(revoked, bernd2)))
        assertEquals(AllowlistChange(emptyList(), emptyList(), listOf("k-c")), fixture.audit.last().allowlistChange)
        assertEquals(setOf(revoked, bernd2), current().entries.toSet())
        assertEquals(AllowlistState(3, false), apply(listOf(bernd2, revoked)))
        assertEquals(AllowlistState(4, true), apply(emptyList()))
        assertEquals(AllowlistChange(emptyList(), listOf("k-b", "k-c"), emptyList()), fixture.audit.last().allowlistChange)
    }

    /**
     * Eine ungültige Liste wird mit `ALLOWLIST_INVALID` nicht übernommen und als
     * `ALLOWLIST_CHANGE` mit `REJECTED` im Mandanten der Übergabe erfasst, mit `reasonCode = ALLOWLIST_INVALID`, als
     * `actor` [changedBy], ohne es `system/allowlist`, als `objectRef { ALLOWLIST, tenantId, version }` mit der Version
     * des weiter geltenden Stands und ohne `allowlistChange`; der Stand gilt weiter, Aktivierungen gegen ihn bleiben
     * möglich.
     */
    private fun rejected(entries: List<AllowlistEntry>, changedBy: Actor? = officer) {
        val before = current()
        val events = fixture.audit.size
        assertEquals(ErrorCode.ALLOWLIST_INVALID, code { apply(entries, changedBy) }, entries.joinToString { it.keyId })
        assertEquals(before, current())
        assertEquals(events + 1, fixture.audit.size)
        val event = fixture.audit.last()
        assertEquals("ALLOWLIST_CHANGE" to "REJECTED", event.action to event.outcome)
        assertEquals(ErrorCode.ALLOWLIST_INVALID.name, event.reasonCode)
        assertEquals(tenant, event.tenantId)
        assertEquals(changedBy ?: Actor("system", "allowlist"), event.actor)
        assertEquals(ObjectRef("ALLOWLIST", null, tenant.value, before.version), event.objectRef)
        assertNull(event.allowlistChange)
        assertTrue(port.canActivate(scope))
    }

    /**
     * Die abgewiesene Übergabe nennt als `actor` das übergebene
     * `changedBy`, ohne es `system/allowlist`, und als `version` die des weiter geltenden Stands — vor der ersten
     * Übernahme 0, danach die übernommene. Das Ereignis steht allein in der Kette des Mandanten der Übergabe.
     *
     * @spec LH-FA-06
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 1 und Nr. 2
     */
    @Test
    fun `eine abgewiesene Uebergabe nennt changedBy oder system und die Version des weiter geltenden Stands`() {
        val foreign = TenantId("b")
        fixture.tenantStates = mapOf(tenant to TenantState.ACTIVE, foreign to TenantState.ACTIVE)
        val invalid = listOf(a, b.copy(keyId = "k-a"))

        rejected(invalid, changedBy = officer)
        rejected(invalid, changedBy = null)
        assertEquals(AllowlistState(1, true), apply(listOf(a)))
        assertEquals(AllowlistState(2, true), apply(listOf(a, b)))
        rejected(invalid, changedBy = officer)
        rejected(invalid, changedBy = null)

        assertEquals(
            listOf(0L, 0L, 1L, 2L, 2L, 2L) to List(6) { tenant },
            fixture.audit.map { it.objectRef.version } to fixture.audit.map { it.tenantId },
        )
        assertEquals(AdoptedAllowlist(0, emptyList()), current(foreign))
    }

    /**
     * `keyId` ist eindeutig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `eine doppelte keyId macht die Liste ungueltig`() {
        apply(listOf(a))
        rejected(listOf(a, b.copy(keyId = "k-a")))
    }

    /**
     * Ein öffentlicher Schlüssel trägt in allen Einträgen, auch unter mehreren `keyId`, denselben
     * Principal oder in allen keinen. Derselbe Schlüssel unter zwei `keyId` mit demselben Principal ist gültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Schluessel unter zwei keyId mit zwei Principals oder einmal ohne Principal ist ungueltig`() {
        rejected(listOf(a, a.copy(keyId = "k-a2", principal = Actor(ISSUER, "zweite"))))
        rejected(listOf(a, a.copy(keyId = "k-a2", principal = null)))
        rejected(listOf(c, c.copy(keyId = "k-c2", principal = Actor(ISSUER, "zweite"))))

        assertEquals(AllowlistState(1, true), apply(listOf(a, a.copy(keyId = "k-a2"), b.copy(principal = null))))
    }

    /**
     * `publicKey` ist Base64 mit Auffüllzeichen in kanonischer Form.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `ein nicht kanonisch kodierter oeffentlicher Schluessel macht die Liste ungueltig`() {
        rejected(listOf(a.copy(publicKey = Kodierung.ohneAuffuellzeichen(a.publicKey))))
        rejected(listOf(a.copy(publicKey = Kodierung.mitRestbits(a.publicKey))))
        rejected(listOf(a.copy(publicKey = "kein Base64")))
    }

    /**
     * Dekodiert trägt `publicKey` DER `SubjectPublicKeyInfo` mit Ed25519 bzw. EC auf P-256 passend zu
     * `algorithm`; ein Ed25519-Schlüssel mit NULL-Parametern ist keine DER-Form nach RFC 8410.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `Algorithmus, Kurve und DER-Form passen zum Schluessel, sonst ist die Liste ungueltig`() {
        rejected(listOf(a.copy(algorithm = KeyAlgorithm.ECDSA_P256)))
        rejected(listOf(c.copy(algorithm = KeyAlgorithm.ED25519)))
        rejected(listOf(TestKey(KeyAlgorithm.ECDSA_P256, "secp384r1").entry("k-p384", Actor(ISSUER, "dritte"))))
        rejected(listOf(a.copy(publicKey = keyA.publicKeyWithNullParameters)))
    }

    /**
     * Nach AGENTS.md §3.9 ist `y` eines Ed25519-Punkts kleiner als p. `y = p + 1` ist die zweite Kodierung
     * des neutralen Punkts, `y = p` die zweite Kodierung eines Punkts der Ordnung 4; beide machen die Liste ungültig,
     * bevor Schlüssel verglichen werden.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Ed25519-y ab p ist eine zweite Kodierung und macht die Liste ungueltig`() {
        rejected(listOf(a.copy(publicKey = ed25519(FIELD + BigInteger.ONE, odd = false))))
        rejected(listOf(a.copy(publicKey = ed25519(FIELD, odd = false))))
    }

    /**
     * Zu `y = 1` ist `x = 0`; mit gesetztem Vorzeichenbit dekodiert der Punkt nicht (RFC 8032 §5.1.3).
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Ed25519-Punkt mit x gleich 0 und gesetztem Vorzeichenbit macht die Liste ungueltig`() {
        rejected(listOf(a.copy(publicKey = ed25519(BigInteger.ONE, odd = true))))
    }

    /**
     * Zu `y` gibt es ein `x` auf der Kurve. Für `y` = 2, 7, 11 und 13 gibt der Dekodierschritt
     * `Ed25519PublicPoint.recoverX` mit beiden Vorzeichenbits kein `x`, zum Basispunkt dessen `x`; die Liste mit einem
     * dieser `y` ist ungültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `zu einem Ed25519-y ohne Wurzel gibt es kein x, und die Liste ist ungueltig`() {
        assertEquals(ED25519_B_X, Ed25519PublicPoint.recoverX(ED25519_B_Y, odd = false))
        for (y in listOf(2L, 7L, 11L, 13L).map(BigInteger::valueOf)) {
            assertNull(Ed25519PublicPoint.recoverX(y, odd = false), "y = $y")
            assertNull(Ed25519PublicPoint.recoverX(y, odd = true), "y = $y")
            rejected(listOf(a.copy(publicKey = ed25519(y, odd = false))))
        }
    }

    /**
     * Der neutrale Punkt (`x = 0`, `y = 1`) dekodiert und liegt in der Untergruppe, ist aber ungültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `der neutrale Ed25519-Punkt macht die Liste ungueltig`() {
        rejected(listOf(a.copy(publicKey = ed25519(BigInteger.ONE, odd = false))))
    }

    /**
     * Der Punkt der Ordnung 2 (`x = 0`, `y = p - 1`) dekodiert und liegt nicht in der Untergruppe.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Ed25519-Punkt der Ordnung 2 macht die Liste ungueltig`() {
        rejected(listOf(a.copy(publicKey = ed25519(FIELD - BigInteger.ONE, odd = false))))
    }

    /**
     * Beide Punkte der Ordnung 4 (`y = 0`, `x` eine Wurzel aus -1 mit Vorzeichenbit 0 bzw. 1) dekodieren
     * und liegen nicht in der Untergruppe; jeder macht die Liste ungültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Ed25519-Punkt der Ordnung 4 macht die Liste ungueltig`() {
        rejectedEach(mapOf("ord4-0" to (BigInteger.ZERO to false), "ord4-1" to (BigInteger.ZERO to true)))
    }

    /**
     * Die vier Punkte der Ordnung 8 (zwei Werte von `y`, je mit Vorzeichenbit 0 und 1) dekodieren und
     * liegen nicht in der Untergruppe; jeder macht die Liste ungültig. Mit den Punkten der Ordnung 1, 2 und 4 sind das die
     * acht Punkte kleiner Ordnung.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Ed25519-Punkt der Ordnung 8 macht die Liste ungueltig`() {
        rejectedEach(
            mapOf(
                "ord8-0" to (Y_ORD8_A to false),
                "ord8-1" to (Y_ORD8_A to true),
                "ord8-2" to (Y_ORD8_B to false),
                "ord8-3" to (Y_ORD8_B to true),
            ),
        )
    }

    /**
     * Der Basispunkt plus je einer der sieben Punkte kleiner Ordnung außer dem neutralen hat gemischte
     * Ordnung — 2L mit dem Punkt der Ordnung 2 (`y = p - 4/5`, `x` ungerade), 4L mit denen der Ordnung 4, 8L mit denen
     * der Ordnung 8. Jeder dekodiert, liegt nicht in der Untergruppe und macht die Liste ungültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Ed25519-Punkt gemischter Ordnung macht die Liste ungueltig`() {
        rejectedEach(
            mapOf(
                "ord2L" to (FIELD - ED25519_B_Y to true),
                "ord4L-0" to (hex(Y_ORD4L_A) to false),
                "ord4L-1" to (hex(Y_ORD4L_B) to true),
                "ord8L-0" to (hex(Y_ORD8L_A) to false),
                "ord8L-1" to (hex(Y_ORD8L_B) to true),
                "ord8L-2" to (hex(Y_ORD8L_C) to true),
                "ord8L-3" to (hex(Y_ORD8L_D) to false),
            ),
        )
    }

    /**
     * Dekodiert trägt `publicKey` DER `SubjectPublicKeyInfo` mit Ed25519 passend zu
     * `algorithm`. Keine solche Form sind ein Punkt mit 31 oder 33 statt 32 Bytes, gültiges Base64 aus den 32 Bytes des
     * Basispunkts ohne `SubjectPublicKeyInfo`, und die OID von X25519 (1.3.101.110) bzw. Ed448 (1.3.101.113) statt
     * Ed25519 (1.3.101.112); jede macht die Liste ungültig.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `ein Ed25519-Schluessel mit falscher Punktlaenge, ohne SPKI oder mit fremder OID macht die Liste ungueltig`() {
        val base = hexBytes(ED25519_B)
        val keys = listOf(
            "laenge-31" to spki(OID_ED25519, base.copyOf(31)),
            "laenge-33" to spki(OID_ED25519, base.copyOf(33)),
            "ohne-spki" to Base64.getEncoder().encodeToString(base),
            "oid-x25519" to spki(OID_X25519, base),
            "oid-ed448" to spki(OID_ED448, base.copyOf(57)),
        )
        rejectedEachKey(keys.toMap())
    }

    /** Jeder Punkt aus [points] (Name zu `y` und Vorzeichenbit von `x`) allein in der Liste macht sie ungültig. */
    private fun rejectedEach(points: Map<String, Pair<BigInteger, Boolean>>) =
        rejectedEachKey(points.mapValues { (_, point) -> ed25519(point.first, point.second) })

    /**
     * Jeder Schlüssel aus [keys] allein in der Liste macht sie ungültig; jeder ist eine eigene Zusicherung, und ein
     * Bruch nennt den Namen des Schlüssels.
     */
    private fun rejectedEachKey(keys: Map<String, String>) = assertAll(
        keys.map { (name, key) ->
            Executable {
                try {
                    rejected(listOf(a.copy(keyId = "k-$name", publicKey = key)))
                } catch (failure: AssertionError) {
                    throw AssertionError("k-$name", failure)
                }
            }
        },
    )

    /**
     * EC auf der benannten Kurve P-256 — ein Punkt außerhalb der Kurve ist kein solcher Schlüssel.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein P-256-Punkt ausserhalb der Kurve macht die Liste ungueltig`() {
        val encoded = Base64.getDecoder().decode(c.publicKey)
        encoded[encoded.size - 1] = (encoded[encoded.size - 1].toInt() xor 1).toByte()
        rejected(listOf(c.copy(publicKey = Base64.getEncoder().encodeToString(encoded))))
    }

    /**
     * Nach AGENTS.md §3.9 gilt für EC auf der benannten Kurve P-256 mit `publicKey` in kanonischer Form: Die
     * Koordinaten eines Punkts sind Elemente des Körpers, also kleiner als p. Derselbe Punkt mit `x` bzw. `y` um p
     * erhöht ist eine zweite Kodierung desselben Werts und macht die Liste ungültig, allein wie unter einer zweiten
     * `keyId` mit anderem Principal; die Kodierung mit Koordinaten unter p ist gültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `eine P-256-Koordinate ab p ist eine zweite Kodierung und macht die Liste ungueltig`() {
        val five = c.copy(keyId = "k-x", publicKey = p256(X5, Y_OF_X5))
        val one = c.copy(keyId = "k-y", principal = Actor(ISSUER, "dora"), publicKey = p256(X_OF_Y1, Y1))
        assertEquals(AllowlistState(1, true), apply(listOf(five, one)))

        rejected(listOf(five.copy(publicKey = p256(X5_PLUS_P, Y_OF_X5))))
        rejected(listOf(one.copy(publicKey = p256(X_OF_Y1, Y1_PLUS_P))))
        rejected(listOf(five, five.copy(keyId = "k-x2", principal = Actor(ISSUER, "zweite"), publicKey = p256(X5_PLUS_P, Y_OF_X5))))
        rejected(listOf(one, one.copy(keyId = "k-y2", principal = Actor(ISSUER, "zweite"), publicKey = p256(X_OF_Y1, Y1_PLUS_P))))
    }

    /**
     * Verglichen werden öffentliche Schlüssel. Ein Punkt und sein Negatives sind zwei Schlüssel, bei P-256
     * mit gleichem `x`, bei Ed25519 mit gleichem `y` und gesetztem Vorzeichenbit im letzten Byte (RFC 8032 §5.1.2);
     * unter zwei `keyId` mit zwei Principals ist die Liste gültig.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `ein Punkt und sein Negatives sind zwei Schluessel`() {
        val p = BigInteger(P256_P, 16)
        val negY = (p - BigInteger(Y_OF_X5, 16)).toString(16).padStart(64, '0')
        val p256 = c.copy(keyId = "k-p", publicKey = p256(X5, Y_OF_X5))
        val p256Negative = c.copy(keyId = "k-p-neg", principal = Actor(ISSUER, "dora"), publicKey = p256(X5, negY))
        val base = a.copy(keyId = "k-b", publicKey = ed25519Raw(ED25519_B))
        val baseNegative = a.copy(
            keyId = "k-b-neg", principal = Actor(ISSUER, "emil"), publicKey = ed25519Raw(ED25519_B.dropLast(2) + "e6"),
        )
        assertEquals(AllowlistState(1, true), apply(listOf(p256, p256Negative, base, baseNegative)))
    }

    /**
     * Punkte der Untergruppe, die nach RFC 8032 §5.1.3 dekodieren, sind gültig —
     * mit und ohne den Schritt mit der Wurzel aus -1 und mit beiden Vorzeichen von `x` (B, 3B, 5B, 10B zum Basispunkt).
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-463 Nr. 6 c)
     */
    @Test
    fun `Ed25519-Punkte dekodieren auf beiden Wegen der Wurzel und mit beiden Vorzeichen`() {
        val points = listOf(ED25519_B, ED25519_3B, ED25519_5B, ED25519_10B).mapIndexed { index, raw ->
            a.copy(keyId = "k-$index", principal = Actor(ISSUER, "p-$index"), publicKey = ed25519Raw(raw))
        }
        assertEquals(AllowlistState(1, true), apply(points))
    }

    /**
     * Für einen unbekannten oder gelöschten Mandanten ist das `TENANT_UNKNOWN`, für einen
     * gesperrten oder zur Löschung anstehenden `TENANT_SUSPENDED`; übernommen wird nichts.
     *
     * @spec SPEC-336 Nr. 1
     * @spec SPEC-302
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

    /**
     * Vor der Initialisierung ist die Übergabe `NOT_INITIALIZED`.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `vor der Initialisierung ist die Uebergabe NOT_INITIALIZED`() {
        initialized = false
        assertEquals(ErrorCode.NOT_INITIALIZED, code { apply(listOf(a)) })
        assertEquals(0, fixture.stored())
    }

    /**
     * Maßgeblich ist der Stand des Mandanten; die Übernahme in einem Mandanten lässt den eines
     * anderen leer, und dessen erste Übernahme ist wieder Version 1.
     *
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 2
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
        assertEquals(listOf(c), fixture.read { tx -> port.historical(tx, TransactionScope.Tenant(foreign), 1) }!!.entries)
        assertEquals(setOf(a, b), fixture.read { tx -> port.historical(tx, scope, 1) }!!.entries.toSet())
        val event = fixture.audit.last()
        assertEquals(foreign, event.tenantId)
        assertEquals(ObjectRef("ALLOWLIST", null, foreign.value, 1), event.objectRef)
    }

    /**
     * Maßgeblich ist der Zustand des Mandanten, dessen Liste übernommen wird.
     *
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `der Zustand eines fremden Mandanten haelt die Uebernahme nicht auf`() {
        val foreign = TenantId("b")
        fixture.tenantStates = mapOf(tenant to TenantState.ACTIVE, foreign to TenantState.SUSPENDED)

        assertEquals(ErrorCode.TENANT_SUSPENDED, code { apply(listOf(c), to = TransactionScope.Tenant(foreign)) })
        assertEquals(AllowlistState(1, true), apply(listOf(a)))
    }

    /**
     * Eine gescheiterte Übernahme sperrt die Aktivierung im Mandanten, in dem sie scheiterte;
     * ein anderer Mandant bleibt aktivierbar. Erst eine gelungene Übergabe im selben Mandanten hebt die Sperre auf, eine
     * in einem anderen Mandanten nicht.
     *
     * @spec LH-FA-36
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `die Sperre nach gescheiterter Uebernahme gilt allein im Mandanten der Uebernahme`() {
        val foreign = TenantId("b")
        val there = TransactionScope.Tenant(foreign)
        fixture.tenantStates = mapOf(tenant to TenantState.ACTIVE, foreign to TenantState.ACTIVE)

        fixture.conflicts = 5
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(c), to = there) })
        assertFalse(port.canActivate(there))
        assertTrue(port.canActivate(scope))

        fixture.conflicts = 5
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(a)) })
        assertFalse(port.canActivate(scope))

        assertEquals(AllowlistState(1, true), apply(listOf(a)))
        assertTrue(port.canActivate(scope))
        assertFalse(port.canActivate(there))

        assertEquals(AllowlistState(1, true), apply(listOf(c), to = there))
        assertTrue(port.canActivate(there))
        assertTrue(port.canActivate(scope))
    }

    /**
     * Bei `CONFLICT` läuft die Übernahme erneut, insgesamt höchstens
     * `TRANSACTION_MAX_ATTEMPTS` (5) mal; danach ist sie `PERSISTENCE_UNAVAILABLE`, der Stand bleibt, und die Instanz
     * weist Aktivierungen ab, bis eine Übergabe gelingt.
     *
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-336 Nr. 5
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
        assertFalse(port.canActivate(scope))

        assertEquals(AllowlistState(1, false), apply(listOf(a)))
        assertTrue(port.canActivate(scope))
    }

    /**
     * Die Übernahme schreibt per Compare-and-Set auf die `version`. Hat ein anderer
     * Schreiber die nächste Version nach dem Lesen festgeschrieben, scheitert das Schreiben als `CONFLICT`; der erneute
     * Lauf baut auf dessen Stand auf, der unverändert bleibt.
     *
     * @spec SPEC-336 Nr. 3
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `eine schon geschriebene naechste Version ist CONFLICT, der erneute Lauf baut auf ihr auf`() {
        apply(listOf(a))
        apply(listOf(a, b))
        fixture.executions = 0
        fixture.records.staleReads = 1

        assertEquals(AllowlistState(3, true), apply(listOf(a, c)))

        assertEquals(2, fixture.executions)
        assertEquals(listOf(a, b), fixture.read { tx -> port.historical(tx, scope, 2) }!!.entries)
        assertEquals(listOf(a, c), current().entries)
        assertEquals(AllowlistChange(listOf("k-c"), listOf("k-b"), emptyList()), fixture.audit.last().allowlistChange)
        assertEquals(3, fixture.audit.size)
    }

    /**
     * Ein anderer Fehlschlag als `CONFLICT` läuft nicht erneut; die Transaktion
     * schreibt nichts fest, die Übergabe ist `PERSISTENCE_UNAVAILABLE` und sperrt die Aktivierung.
     *
     * @spec SPEC-441 Nr. 2 e)
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `ein Fehler beim Schreiben laeuft nicht erneut und sperrt die Aktivierung`() {
        fixture.auditFailure = IllegalStateException("Audit nicht erreichbar")

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(a)) })

        assertEquals(1, fixture.executions)
        assertEquals(0, fixture.stored())
        assertEquals(emptyList<Any>(), fixture.audit)
        assertFalse(port.canActivate(scope))
    }

    /**
     * Lässt sich die Abweisung einer ungültigen Liste nicht erfassen, meldet die Übergabe
     * `PERSISTENCE_UNAVAILABLE` ohne Ereignis; eine Sperre nach Nr. 5 entsteht nicht, der übernommene Stand gilt
     * weiter.
     *
     * @spec SPEC-336 Nr. 1
     */
    @Test
    fun `scheitert die Erfassung einer ungueltigen Liste, bleibt die Aktivierung moeglich`() {
        apply(listOf(a))
        fixture.auditFailure = IllegalStateException("Audit nicht erreichbar")

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(a, a.copy(keyId = "k-a2", principal = null))) })

        assertTrue(port.canActivate(scope))
        assertEquals(AdoptedAllowlist(1, listOf(a)), current())
        assertEquals(listOf("EXECUTED"), fixture.audit.map { it.outcome })
    }

    /**
     * Die Sperre nach einer gescheiterten Übernahme endet erst mit einer gelungenen Übergabe. Eine ungültige Liste, auch
     * eine mit einem ausgeschlossenen Zeichen, ist keine: Sie wird als `REJECTED` erfasst und hebt die Sperre nicht auf.
     *
     * @spec SPEC-336 Nr. 5
     */
    @Test
    fun `eine ungueltige Liste hebt die Sperre nach gescheiterter Uebernahme nicht auf`() {
        apply(listOf(a, b))
        fixture.auditFailure = IllegalStateException("Audit nicht erreichbar")
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { apply(listOf(b)) })
        assertFalse(port.canActivate(scope))

        for (invalid in listOf(listOf(b, a.copy(keyId = "k-b")), listOf(b, c.copy(keyId = "k-\uFFFF")))) {
            assertEquals(ErrorCode.ALLOWLIST_INVALID, code { apply(invalid) })
            assertEquals("REJECTED", fixture.audit.last().outcome)
            assertFalse(port.canActivate(scope))
        }

        assertEquals(AllowlistState(2, true), apply(listOf(b)))
        assertTrue(port.canActivate(scope))
    }

    /** P-256-Schlüssel in DER `SubjectPublicKeyInfo` mit dem unkomprimierten Punkt aus [x] und [y] (je 64 Hexziffern). */
    private fun p256(x: String, y: String): String {
        val header = "3059301306072a8648ce3d020106082a8648ce3d03010703420004"
        return Base64.getEncoder().encodeToString((header + x + y).chunked(2).map { it.toInt(16).toByte() }.toByteArray())
    }

    /** Ed25519-Schlüssel in DER `SubjectPublicKeyInfo` aus den 32 Bytes [raw] nach RFC 8032 §5.1.2 in Hexziffern. */
    private fun ed25519Raw(raw: String): String {
        val point = raw.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val header = byteArrayOf(0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00)
        return Base64.getEncoder().encodeToString(header + point)
    }

    /** DER `SubjectPublicKeyInfo` mit der OID 1.3.101.[oid] ohne Parameter und dem Punkt [point], Base64-kodiert. */
    private fun spki(oid: Int, point: ByteArray): String {
        val header = byteArrayOf(0x30, (point.size + 10).toByte(), 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, oid.toByte(), 0x03)
        return Base64.getEncoder().encodeToString(header + byteArrayOf((point.size + 1).toByte(), 0x00) + point)
    }

    private fun hexBytes(hex: String) = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private fun hex(value: String) = BigInteger(value, 16)

    /** Ed25519-Schlüssel in DER `SubjectPublicKeyInfo` aus dem Wert [y] und dem Vorzeichenbit von x (RFC 8032 §5.1.2). */
    private fun ed25519(y: BigInteger, odd: Boolean): String {
        val point = ByteArray(32)
        val big = y.toByteArray().reversedArray()
        big.copyInto(point, 0, 0, minOf(32, big.size))
        if (odd) point[31] = (point[31].toInt() or 0x80).toByte()
        val header = byteArrayOf(0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00)
        return Base64.getEncoder().encodeToString(header + point)
    }

    private companion object {
        const val P256_P = "ffffffff00000001000000000000000000000000ffffffffffffffffffffffff"
        const val X5 = "0000000000000000000000000000000000000000000000000000000000000005"
        const val X5_PLUS_P = "ffffffff00000001000000000000000000000001000000000000000000000004"
        const val Y_OF_X5 = "459243b9aa581806fe913bce99817ade11ca503c64d9a3c533415c083248fbcc"
        const val X_OF_Y1 = "09e78d4ef60d05f750f6636209092bc43cbdd6b47e11a9de20a9feb2a50bb96c"
        const val Y1 = "0000000000000000000000000000000000000000000000000000000000000001"
        const val Y1_PLUS_P = "ffffffff00000001000000000000000000000001000000000000000000000000"
        const val ED25519_B = "5866666666666666666666666666666666666666666666666666666666666666"
        const val ED25519_3B = "d4b4f5784868c3020403246717ec169ff79e26608ea126a1ab69ee77d1b16712"
        const val ED25519_5B = "edc876d6831fd2105d0b4389ca2e283166469289146e2ce06faefe98b22548df"
        const val ED25519_10B = "2c7be86ab07488ba43e8e03d85a67625cfbf98c8544de4c877241b7aaafc7fe3"
        val FIELD: BigInteger = BigInteger.TWO.pow(255) - BigInteger.valueOf(19)
        val ED25519_B_Y: BigInteger = (BigInteger.valueOf(4) * BigInteger.valueOf(5).modInverse(FIELD)).mod(FIELD)
        val ED25519_B_X = BigInteger("15112221349535400772501151409588531511454012693041857206046113283949847762202")
        val Y_ORD8_A = BigInteger("55188659117513257062467267217118295137698188065244968500265048394206261417927")
        val Y_ORD8_B = BigInteger("2707385501144840649318225287225658788936804267575313519463743609750303402022")
        const val Y_ORD4L_A = "159a6849e44c3c7f061b3d570fc4ed5b5d14c8ba4253df49cc7edf80f533ad9b"
        const val Y_ORD4L_B = "6a6597b61bb3c380f9e4c2a8f03b12a4a2eb3745bdac20b63381207f0acc5252"
        const val Y_ORD8L_A = "19781bd860b93c90ecf04a5a9b638ba2c59c3ed25c1bb53352995bf3ad9e5198"
        const val Y_ORD8L_B = "620308f05df6a41a9b5b75999f23eeca8ee75990ba5fa235decd29a58be299da"
        const val Y_ORD8L_C = "6687e4279f46c36f130fb5a5649c745d3a63c12da3e44accad66a40c5261ae55"
        const val Y_ORD8L_D = "1dfcf70fa2095be564a48a6660dc11357118a66f45a05dca2132d65a741d6613"
        const val OID_ED25519 = 0x70
        const val OID_X25519 = 0x6e
        const val OID_ED448 = 0x71
    }
}
