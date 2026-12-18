package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetRef
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Der Name des Realms aus `scope.realm`: welche Namen der Connector annimmt, das Pfadsegment, unter dem `readState` und
 * `apply` Admin API und Token-Endpunkt erreichen, und die Namen der Standard-Rolle für einen Realm mit `İ` und mit einem
 * Zeichen, das allein unter Litauisch anders kleingeschrieben wird. Der Server steht in [TargetTestBase]; er zeichnet
 * die Pfade kodiert auf, wie sie ihn erreichen.
 */
class KeycloakTargetRealmTest : TargetTestBase() {
    private val violation = ConnectorFailure(ErrorClass.PERMANENT, "MAPPING_VIOLATION")

    private fun inRealm(names: List<String>?): TargetRef =
        ref.copy(mapping = ref.mapping.copy(scope = names?.let { mapOf("realm" to it) } ?: emptyMap()))

    private fun inRealm(name: String): TargetRef = inRealm(listOf(name))

    private fun command(target: TargetRef, obj: TargetObject) = ProvisioningCommand("cmd", "corr", target, obj)

    /** `readState` und `apply` enden dauerhaft mit `MAPPING_VIOLATION`, ohne Aufruf am Ziel und ohne Token. */
    private fun assertRejected(target: TargetRef, label: String) {
        calls.clear()
        val before = tokens
        val session = Session()

        val read = connector.readState(target, obj())
        val applied = connector.apply(command(target, obj()), session)

        assertEquals(violation, read.failure, label)
        assertEquals(Outcome.FAILED to violation, applied.outcome to applied.failure, label)
        assertTrue(calls.isEmpty(), "kein Aufruf am Ziel für $label: $calls")
        assertEquals(before, tokens, "kein Token für $label")
        assertTrue(session.order.isEmpty(), "keine schreibende Zusage für $label")
    }

    /**
     * `readState` sucht und `apply` legt an, je unter `/admin/realms/<segment>`; beide holen ihr Token unter
     * `/realms/<segment>/protocol/openid-connect/token`.
     */
    private fun assertAccepted(name: String, segment: String) {
        calls.clear()
        tokenPaths.clear()
        val search = "GET /admin/realms/$segment/users?username=ada%40example.org&exact=true&first=0&max=100"
        val create = "POST /admin/realms/$segment/users"
        answer(search, 200, "[]")
        answer(create, 409)

        val read = connector.readState(inRealm(name), obj())
        val applied = connector.apply(command(inRealm(name), obj()), Session())

        assertEquals(null, read.failure, name)
        assertEquals(Outcome.ALREADY_PRESENT, applied.outcome, name)
        assertEquals(listOf(search, create), calls, name)
        assertEquals(List(2) { "/realms/$segment/protocol/openid-connect/token" }, tokenPaths, name)
    }

    /** @spec SPEC-220 Nr. 1 c) ein leerer Name und einer, der mit Leerraum nach Character.isWhitespace beginnt (auch allein aus Leerraum), wird abgewiesen: readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token */
    @Test
    fun `ein leerer Name und einer, der mit Leerraum beginnt, werden ohne Verbindung abgewiesen`() {
        listOf("", " ", "\t\n", "\u2003").forEach { assertRejected(inRealm(it), "Leerraum ${it.codePoints().toArray().toList()}") }
    }

    /** @spec SPEC-220 Nr. 1 c) ein Name, der mit Leerraum nach Character.isWhitespace beginnt oder endet, wird abgewiesen: readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token */
    @Test
    fun `ein Name mit Leerraum am Anfang oder Ende wird ohne Verbindung abgewiesen, je Ende`() {
        listOf("master ", " kunden", "kunden\t").forEach { assertRejected(inRealm(it), "Leerraum ${it.codePoints().toArray().toList()}") }
        assertAccepted("kun den", "kun%20den")
    }

    /**
     * `U+00A0` ist für `Character.isWhitespace` kein Leerraum, für Kotlins `isBlank()` schon; es gilt die Grenze der JVM.
     *
     * @spec SPEC-220 Nr. 1 c) Leerraum am Anfang und Ende nach Character.isWhitespace; ein anderer Name wird angenommen und prozentkodiert
     */
    @Test
    fun `ein Name allein aus einem Zeichen, das die JVM nicht als Leerraum führt, wird angenommen`() {
        assertAccepted("\u00A0", "%C2%A0")
    }

    /**
     * Ein einzelnes hohes und ein einzelnes tiefes Surrogat; ein Paar steht im Fall zur Grenze von 255 Codepunkten.
     *
     * @spec SPEC-220 Nr. 1 c) ein Name mit einem einzelnen Surrogat wird abgewiesen: readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token
     */
    @Test
    fun `ein Name mit einem einzelnen Surrogat wird ohne Verbindung abgewiesen, hoch und tief`() {
        listOf("a\uD800b", "a\uDC00b", "\uDBFF", "a\uDFFF").forEach { assertRejected(inRealm(it), "Surrogat ${it.map { c -> c.code }}") }
    }

    /**
     * Vergleichsform: nach NFKD zerlegt, ohne jedes Zeichen außer `A`–`Z`, `a`–`z`, `0`–`9` und lateinischen
     * Buchstaben, mit `A`–`Z` kleingeschrieben. `mästér` (Akzente), `ｍａｓｔｅｒ` (Vollbreite), `mas` `U+00AD` `ter`
     * (ignorierbar), `mas-ter` (ein anderer Realm), `MÄSTER`, `ma` `U+FB06` `er` (Ligatur `st`, allein über NFKD) und
     * `master` in mathematischer Fettschrift (allein über NFKD, sonst kein lateinischer Buchstabe) lesen sich als
     * `master`.
     *
     * @spec SPEC-220 Nr. 1 c) (1) als master gilt jeder Name, dessen Vergleichsform (NFKD, nur A–Z a–z 0–9 und lateinische Buchstaben, A–Z klein) sich als master lesen lässt, auch ein anderer Realm wie mas-ter: readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token
     */
    @Test
    fun `ein Name mit der Vergleichsform master wird ohne Verbindung abgewiesen`() {
        val bold = intArrayOf(0x1D426, 0x1D41A, 0x1D42C, 0x1D42D, 0x1D41E, 0x1D42B).let { String(it, 0, it.size) }
        listOf("m\u00E4st\u00E9r", "\uFF4D\uFF41\uFF53\uFF54\uFF45\uFF52", "mas\u00ADter", "mas-ter", "MA\u0308STER", "ma\uFB06er", bold)
            .forEach { assertRejected(inRealm(it), it) }
    }

    /**
     * Sechs Zeichen, an einer Stelle ein lateinischer Buchstabe außerhalb von ASCII, den NFKD nicht zerlegt: `maßter`,
     * `masŧer`, `mæster`, `ᴍaster` (`U+1D0D`).
     *
     * @spec SPEC-220 Nr. 1 c) (1) die Vergleichsform lässt sich als master lesen, wenn sie sechs Zeichen hat und jedes der Buchstabe von master an seiner Stelle oder ein lateinischer Buchstabe außerhalb von ASCII ist (maßter, masŧer, mæster): readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token
     */
    @Test
    fun `lateinische Buchstaben ausserhalb von ASCII stehen fuer einen Buchstaben von master`() {
        listOf("ma\u00DFter", "mas\u0167er", "m\u00E6ster", "\u1D0Daster").forEach { assertRejected(inRealm(it), it) }
    }

    /**
     * `Мастер` (kyrillisch, Vergleichsform leer), `masters` (sieben Zeichen), `maßer` (fünf), `Müller` (`muller`, `u` an
     * der Stelle von `a`), `ma5ter` (Ziffer an der Stelle von `s`) lassen sich nicht als `master` lesen.
     *
     * @spec SPEC-220 Nr. 1 c) (1) ein Name, dessen Vergleichsform sich nicht als master lesen lässt (andere Schrift, andere Länge, anderer Buchstabe aus ASCII), wird angenommen und prozentkodiert
     */
    @Test
    fun `Gegenproben zur Vergleichsform werden angenommen`() {
        assertAccepted("\u041C\u0430\u0441\u0442\u0435\u0440", "%D0%9C%D0%B0%D1%81%D1%82%D0%B5%D1%80")
        assertAccepted("masters", "masters")
        assertAccepted("ma\u00DFer", "ma%C3%9Fer")
        assertAccepted("M\u00FCller", "M%C3%BCller")
        assertAccepted("ma5ter", "ma5ter")
    }

    /**
     * Angenommene Payloads stehen allein prozentkodiert in einem Segment, die Aufrufe sind allein Suche und Anlage
     * darunter; Payloads mit `/`, `?` oder `#` erreichen das Ziel nicht.
     *
     * @spec SEC-16 Name des Realms aus der Abbildung als Pfadsegment: Injection-Payloads erscheinen allein prozentkodiert oder werden abgelehnt, kein zusätzlicher Aufruf am Ziel
     * @spec SPEC-220 Nr. 1 c) ein Pfadsegment in UTF-8, prozentkodiert nach RFC 3986; ein Name mit einem reservierten Zeichen wird abgewiesen
     */
    @Test
    fun `Injection-Payloads im Namen des Realms erreichen das Ziel allein prozentkodiert oder gar nicht`() {
        assertAccepted("a%2Fb", "a%252Fb")
        assertAccepted("%2e%2e", "%252e%252e")
        assertAccepted("a'b\"--", "a%27b%22--")
        listOf("x/../master", "a?b#c").forEach { assertRejected(inRealm(it), it) }
    }

    /** @spec SPEC-220 Nr. 1 c) ein Name mit einem der reservierten Zeichen wird abgewiesen: readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token */
    @Test
    fun `ein Name mit einem reservierten Zeichen wird ohne Verbindung abgewiesen, je Zeichen`() {
        ":/?#@!$&()*+,;=[]\\".forEach { assertRejected(inRealm("a${it}b"), "a${it}b") }
    }

    /** @spec SPEC-220 Nr. 1 c) weder . noch ..: abgewiesen, ein anderer Name aus Punkten wird angenommen */
    @Test
    fun `die Namen Punkt und zwei Punkte werden abgewiesen, andere mit Punkten angenommen`() {
        listOf(".", "..").forEach { assertRejected(inRealm(it), it) }
        assertAccepted("...", "...")
        assertAccepted(".a", ".a")
    }

    /**
     * Genau 255 Codepunkte werden angenommen, 256 abgewiesen, auch mit Zeichen außerhalb der BMP: `U+1D538` zählt als ein
     * Codepunkt und belegt zwei UTF-16-Einheiten und vier Bytes.
     *
     * @spec SPEC-220 Nr. 1 c) höchstens 255 Codepunkte; ein längerer Name wird abgewiesen
     */
    @Test
    fun `die Grenze des Namens liegt bei 255 Codepunkten, nicht bei UTF-16-Einheiten`() {
        val wide = String(Character.toChars(0x1D538))
        val wideSegment = "%F0%9D%94%B8"
        assertAccepted("a".repeat(255), "a".repeat(255))
        assertAccepted(wide.repeat(255), wideSegment.repeat(255))
        assertAccepted("a".repeat(254) + wide, "a".repeat(254) + wideSegment)
        assertRejected(inRealm("a".repeat(256)), "256 × a")
        assertRejected(inRealm(wide.repeat(256)), "256 × U+1D538")
    }

    /**
     * @spec SPEC-220 Nr. 1 a) master ohne Groß-/Kleinschreibung: readState und apply dauerhaft MAPPING_VIOLATION, ohne Verbindung und ohne Token
     * @spec SPEC-220 Nr. 1 c) (1) die Vergleichsform liest sich ohne Groß-/Kleinschreibung als master, auch maſter über NFKD; ein Name, dessen Vergleichsform sich nicht so lesen lässt (masters, xmaster), wird angenommen
     */
    @Test
    fun `master wird ueber die Vergleichsform ohne Gross- und Kleinschreibung abgewiesen, auch mit langem s`() {
        listOf("master", "Master", "MASTER", "ma\u017Fter", "MA\u017FTER").forEach { assertRejected(inRealm(it), it) }
        assertAccepted("masters", "masters")
        assertAccepted("xmaster", "xmaster")
    }

    /** @spec SPEC-220 Nr. 1 c) genau ein Name; kein oder mehr als ein Name wird abgewiesen */
    @Test
    fun `eine Abbildung ohne oder mit mehr als einem Namen wird ohne Verbindung abgewiesen`() {
        assertRejected(inRealm(null), "ohne realm")
        assertRejected(inRealm(emptyList()), "leere Liste")
        assertRejected(inRealm(listOf("a", "b")), "zwei Namen")
    }

    /**
     * Unkodiert bleiben allein `A`–`Z`, `a`–`z`, `0`–`9`, `-`, `.`, `_` und `~`; jedes andere Byte des Namens in UTF-8
     * steht als `%` mit zwei Hex-Ziffern, das Leerzeichen als `%20`, `%` als `%25`.
     *
     * @spec SPEC-220 Nr. 1 c) Name auch mit Zeichen außerhalb von ASCII angenommen; ein Pfadsegment in UTF-8, prozentkodiert nach RFC 3986 außer A–Z a–z 0–9 - . _ ~, an Admin API und Token-Endpunkt
     */
    @Test
    fun `der Name steht in Admin API und Token-Endpunkt als ein prozentkodiertes Segment`() {
        assertAccepted("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~", "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~")
        assertAccepted("a%2Fb", "a%252Fb")
        assertAccepted("M\u00FCller", "M%C3%BCller")
        assertAccepted("\u0130zmir", "%C4%B0zmir")
        assertAccepted("a b", "a%20b")
        assertAccepted("a'b", "a%27b")
        assertAccepted("Kunden", "Kunden")
    }

    private fun holds(segment: String, roles: String) {
        answer("GET /admin/realms/$segment/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/$segment/users/u-1/role-mappings/realm", 200, roles)
    }

    /**
     * Der Benutzer trägt die Standard-Rolle unter [standard], dazu `editor`; die Vorgabe verlangt nichts. `readState`
     * liefert allein `editor` mit einem Entzug, `apply` entzieht allein `editor`. Danach verlangt die Vorgabe je einen
     * der Namen aus [standard], der Benutzer trägt nichts: `readState` endet mit `MAPPING_VIOLATION`, `apply` schreibt
     * nichts und sucht keine Rolle als zuweisbar.
     */
    private fun assertStandardRole(realm: String, segment: String, standard: List<String>) {
        val target = inRealm(realm)
        val held = (standard.mapIndexed { i, name -> """{"id":"r-$i","name":"$name"}""" } + """{"id":"r-e","name":"editor"}""")
            .joinToString(",", "[", "]")
        holds(segment, held)
        holds(segment, held)
        val revoke = "DELETE /admin/realms/$segment/users/u-1/role-mappings/realm"
        answer(revoke, 204)

        val match = connector.readState(target, obj(externalId = "u-1", roles = emptyList())).matches.single()
        val applied = connector.apply(command(target, obj(externalId = "u-1", roles = emptyList())), Session())

        assertEquals(listOf("editor"), match.assignments.map { it.name }, realm)
        assertEquals(listOf("REVOKE editor"), match.differences.map { "${it.kind} ${it.name}" }, realm)
        assertEquals(Outcome.ACCEPTED, applied.outcome, realm)
        assertEquals(listOf(revoke), calls.filter { !it.startsWith("GET ") }, realm)
        assertEquals("""[{"id":"r-e","name":"editor"}]""", bodies[calls.indexOf(revoke)], realm)

        standard.forEach { demanded ->
            calls.clear()
            holds(segment, "[]")
            holds(segment, "[]")
            val wanted = obj(externalId = "u-1", roles = listOf(demanded))
            val withDemanded = target.copy(mapping = target.mapping.copy(positiveList = target.mapping.positiveList + TargetGrant("REALM_ROLE", demanded)))

            val read = connector.readState(withDemanded, wanted)
            val written = connector.apply(command(withDemanded, wanted), Session())

            assertEquals(violation, read.failure, "$realm $demanded")
            assertEquals(Outcome.ACCEPTED, written.outcome, "$realm $demanded")
            assertTrue(calls.all { it.startsWith("GET ") && !it.contains("available") }, "nichts geschrieben, nichts gesucht: $calls")
        }
    }

    /**
     * Realm `İzmir`: Die Standard-Rolle heißt ohne Sprache und nach Litauisch `default-roles-i̇zmir` (`i`, `U+0307`), nach
     * Türkisch `default-roles-izmir`.
     *
     * @spec SPEC-220 Nr. 6 a) Namen aus default-roles- und den Kleinschreibungen des Realms ohne Sprache und unter Türkisch über readState und apply: nie geliefert, nie entzogen, nie zugeordnet
     * @spec SPEC-220 Nr. 1 c) ein Name mit Zeichen außerhalb von ASCII (İzmir) wird angenommen
     */
    @Test
    fun `fuer einen Realm mit grossem I mit Punkt gilt die Standard-Rolle unter beiden Namen ueber readState und apply`() {
        assertStandardRole("\u0130zmir", "%C4%B0zmir", listOf("default-roles-i\u0307zmir", "default-roles-izmir"))
    }

    /**
     * Realm `KÌ`: Die Standard-Rolle heißt ohne Sprache und nach Türkisch `default-roles-kì`, nach Litauisch
     * `default-roles-ki̇̀` (`i`, `U+0307`, `U+0300`). Der Benutzer trägt allein den Namen nach Litauisch.
     *
     * @spec SPEC-220 Nr. 6 a) Name aus default-roles- und der Kleinschreibung des Realms unter Litauisch über readState und apply: nie geliefert, nie entzogen, nie zugeordnet
     * @spec SPEC-220 Nr. 1 c) ein Name mit Zeichen außerhalb von ASCII wird angenommen
     */
    @Test
    fun `fuer einen Realm mit litauischem Sonderfall gilt die Standard-Rolle unter dem Namen nach Litauisch ueber readState und apply`() {
        assertStandardRole("K\u00CC", "K%C3%8C", listOf("default-roles-ki\u0307\u0300"))
    }
}
