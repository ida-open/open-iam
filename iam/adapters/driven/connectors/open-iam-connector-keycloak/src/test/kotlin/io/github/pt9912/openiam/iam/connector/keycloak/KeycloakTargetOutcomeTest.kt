package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration

/**
 * Rang der Ausgänge, wenn in einem `apply` mehrere Entzüge scheitern, danach das Lesen, die Anmeldung oder die gesicherte
 * Verbindung fehlt oder `beforeWrite` `STOP` liefert (SPEC-137 Nr. 11 c) (3), SPEC-450 Nr. 6 b)).
 */
class KeycloakTargetOutcomeTest : TargetKindsBase() {
    private val redirectToHttp = "http://127.0.0.1:1/x"

    /** Ein frischer Aufbau im selben Fall: keine offene Antwort, kein aufgezeichneter Aufruf, das Konto von [holding]. */
    private fun anew() {
        answers.clear()
        calls.clear()
        holding()
    }

    private fun assertFailure(errorClass: ErrorClass, retryAfter: Long?, result: ProvisioningResult, what: String) {
        assertEquals(Outcome.FAILED, result.outcome, what)
        assertEquals(errorClass, result.failure!!.errorClass, what)
        assertEquals(retryAfter?.let(Duration::ofSeconds), result.failure!!.retryAfter, what)
    }

    /**
     * Ein Entzug endet mit 429 (ohne Zielwirkung), der andere mit 503, nachdem er gewirkt hat. Beide sind gesendet, keine
     * Zuordnung folgt, das Ergebnis ist der unbekannte Ausgang. Die Wiederholung liest zuerst und sendet allein den Entzug,
     * der nicht wirkte, und die Zuordnung.
     */
    private fun transientAndUnknown(realm: Int, group: Int) {
        holding()
        answer(deactivate, 204)
        answer(revokeRealm, realm)
        answer(revokeGroup, group)

        val first = disablingAll()

        assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, first, "Rolle $realm, Gruppe $group")
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "beide Entzüge gesendet, keine neue Zuordnung")

        val missing = if (realm == 429) revokeRealm else revokeGroup
        again(enabled = false, realm = if (realm == 429) editorRow else "[]", groups = if (group == 429) teamARow else "[]")
        viewerDefined()
        answer(missing, 204)
        answer(assignRealm, 204)

        assertEquals(Outcome.ACCEPTED, disablingAll().outcome)
        assertEquals("GET $u1", calls.first(), "die Wiederholung liest zuerst")
        assertEquals(listOf(missing, assignRealm), writes(), "allein, was noch fehlt")
    }

    /**
     * TGT-CT-14, siebter Fall, erste Reihenfolge: erst vorübergehend, dann mit unbekanntem Ausgang.
     *
     * @spec TGT-CT-14 siebter Fall, erste Reihenfolge
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge
     * @spec SPEC-137 Nr. 11 c) (4) die Wiederholung liest zuerst
     */
    @Test
    fun `TGT-CT-14 geht erst ein Entzug vorübergehend aus und danach einer unbekannt, ist das Ergebnis der unbekannte Ausgang`() {
        transientAndUnknown(realm = 429, group = 503)
    }

    /**
     * TGT-CT-14, siebter Fall, zweite Reihenfolge: erst mit unbekanntem Ausgang, dann vorübergehend.
     *
     * @spec TGT-CT-14 siebter Fall, zweite Reihenfolge
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge
     * @spec SPEC-137 Nr. 11 c) (4) die Wiederholung liest zuerst
     */
    @Test
    fun `TGT-CT-14 geht erst ein Entzug unbekannt aus und danach einer vorübergehend, ist das Ergebnis der unbekannte Ausgang`() {
        transientAndUnknown(realm = 503, group = 429)
    }

    /**
     * Das Deaktivieren und beide Entzüge enden mit 403, 429 und 503 in jeder der sechs Reihenfolgen: Alle sind gesendet, keine
     * Zuordnung folgt, das Ergebnis ist der unbekannte Ausgang, und `rejectedRevocations` nennt allein den mit 403.
     *
     * @spec TGT-CT-14 siebter Fall, mit einer Abweisung
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge
     * @spec SPEC-137 Nr. 11 e)
     */
    @Test
    fun `TGT-CT-14 bei Abweisung, vorübergehendem Fehler und unbekanntem Ausgang gilt in jeder Reihenfolge der unbekannte Ausgang`() {
        val rejection = listOf(
            RejectedRevocation(DifferenceKind.DEACTIVATE, "enabled", "INSUFFICIENT_RIGHTS"),
            RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", realmEditor),
            RejectedRevocation(DifferenceKind.REVOKE, "/team/a", "INSUFFICIENT_RIGHTS", teamA),
        )
        val orders = listOf(
            listOf(403, 429, 503), listOf(403, 503, 429), listOf(429, 403, 503),
            listOf(429, 503, 403), listOf(503, 403, 429), listOf(503, 429, 403),
        )
        for (order in orders) {
            anew()
            listOf(deactivate, revokeRealm, revokeGroup).zip(order).forEach { (key, status) -> answer(key, status) }

            val result = disablingAll()

            assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, result, "$order")
            assertEquals(listOf(rejection[order.indexOf(403)]), result.rejectedRevocations, "$order")
            assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "$order")
        }
    }

    /**
     * Zwei Entzüge derselben Klasse mit verschiedenem `Retry-After`: Es gilt der erste, gleich ob sein Wert der kleinere oder
     * der größere ist, bei 429 wie bei 503.
     *
     * @spec SPEC-137 Nr. 11 c) (3) der erste seiner Klasse, retryAfter allein des bestimmenden Fehlers
     * @spec SPEC-166 mehrere Antworten in einem apply
     */
    @Test
    fun `von zwei Entzügen derselben Klasse gilt der erste mit seinem Retry-After`() {
        val classes = listOf(429 to ErrorClass.RETRYABLE, 503 to ErrorClass.OUTCOME_UNKNOWN)
        for ((status, errorClass) in classes) for ((first, second) in listOf(30L to 60L, 60L to 30L)) {
            anew()
            answer(deactivate, 204)
            answer(revokeRealm, status, retryAfter = first)
            answer(revokeGroup, status, retryAfter = second)

            assertFailure(errorClass, first, disablingAll(), "$status mit $first s vor $second s")
        }
    }

    /**
     * Bestimmt ein 503 das Ergebnis, trägt es dessen `Retry-After`, nicht das eines 429 davor oder danach; ohne eigene Angabe
     * trägt es keine. Auch ein 503 auf das Lesen des Istzustands nennt sein `Retry-After`.
     *
     * @spec SPEC-137 Nr. 11 c) (3) retryAfter allein des bestimmenden Fehlers
     * @spec SPEC-166 Retry-After bei unbekanntem Ausgang und nicht lesbarem Istzustand
     */
    @Test
    fun `das Retry-After des Ergebnisses ist das des unbekannten Ausgangs, nicht das des vorübergehenden Fehlers`() {
        for (own in listOf(40L, null)) for (unknownFirst in listOf(true, false)) {
            anew()
            answer(deactivate, 204)
            answer(if (unknownFirst) revokeRealm else revokeGroup, 503, retryAfter = own)
            answer(if (unknownFirst) revokeGroup else revokeRealm, 429, retryAfter = 90)

            assertFailure(ErrorClass.OUTCOME_UNKNOWN, own, disablingAll(), "503 mit $own s, zuerst: $unknownFirst")
        }
        answers.clear()
        answer("GET $u1", 503, retryAfter = 45)

        val read = connector.readState(kinds, want()).failure!!

        assertEquals(ErrorClass.RETRYABLE to Duration.ofSeconds(45), read.errorClass to read.retryAfter)
    }

    /** `apply`, dessen Deaktivieren mit [status] endet und dessen Lesen der Zuordnungen danach mit [read] scheitert. */
    private fun unreadableAfter(status: Int, after: Long?, read: Int, readAfter: Long? = null): ProvisioningResult {
        answers.clear()
        calls.clear()
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer(deactivate, status, retryAfter = after)
        answer("GET $u1/role-mappings/realm", read, retryAfter = readAfter)
        return disablingAll().also { assertEquals(listOf(deactivate), writes(), "kein Entzug, keine neue Zuordnung") }
    }

    /**
     * Nach einem Deaktivieren mit unbekanntem Ausgang scheitert das Lesen der Zuordnungen, vorübergehend (503, 429) oder
     * dauerhaft (403): Das Ergebnis bleibt der unbekannte Ausgang mit seinem `Retry-After`, kein Entzug ist gesendet.
     *
     * @spec SPEC-137 Nr. 11 c) (3) Lesefehler nach unbekanntem Ausgang
     * @spec SPEC-220 Nr. 5 c)
     */
    @Test
    fun `scheitert das Lesen nach einem unbekannten Ausgang, bleibt er das Ergebnis`() {
        for (read in listOf(503, 429, 403)) {
            assertFailure(ErrorClass.OUTCOME_UNKNOWN, 20, unreadableAfter(503, 20, read, 70), "Lesen mit $read")
            assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, unreadableAfter(503, null, read, 70), "Lesen mit $read")
        }
    }

    /**
     * Nach einem Deaktivieren mit 429 und `Retry-After` 60 scheitert das Lesen der Zuordnungen, vorübergehend (503, 429 mit
     * anderem Wert) oder dauerhaft (403): Das Ergebnis bleibt das 429 mit 60 s, kein Entzug ist gesendet.
     *
     * @spec SPEC-137 Nr. 11 c) (3) Lesefehler nach früherem vorübergehendem Fehler
     * @spec SPEC-220 Nr. 5 c)
     */
    @Test
    fun `scheitert das Lesen nach einem vorübergehenden Fehler, bleibt dieser mit seinem Retry-After das Ergebnis`() {
        for (read in listOf(503, 429, 403)) for (readAfter in listOf(5L, 120L, null)) {
            assertFailure(ErrorClass.RETRYABLE, 60, unreadableAfter(429, 60, read, readAfter), "Lesen mit $read, $readAfter")
        }
    }

    /**
     * Nach einem abgewiesenen Deaktivieren geht ein vorübergehend gescheitertes Lesen vor, mit seinem `Retry-After`; ein
     * dauerhaft gescheitertes zählt wie eine Abweisung, und es bleibt bei der ersten.
     *
     * @spec TGT-CT-14 fünfter Fall
     * @spec SPEC-137 Nr. 11 c) (3) Lesefehler nach früherer Abweisung
     */
    @Test
    fun `TGT-CT-14 scheitert das Lesen nach einer Abweisung, geht es vorübergehend vor und dauerhaft nicht`() {
        assertFailure(ErrorClass.RETRYABLE, 70, unreadableAfter(403, null, 429, 70), "Lesen mit 429")
        assertFailure(ErrorClass.RETRYABLE, null, unreadableAfter(403, null, 503), "Lesen mit 503")
        assertEquals("OPERATION_REJECTED", unreadableAfter(400, null, 403).failure!!.reasonCode)
    }

    /**
     * TGT-CT-14, vierter Fall: Das Deaktivieren (503), im eigenen Lauf nach einem Deaktivieren mit 429 der Entzug der Rolle
     * (503), geht mit unbekanntem Ausgang aus, danach liefert `beforeWrite` `STOP`: `STOPPED` nennt ihn in `failure`, kein
     * weiterer schreibender Aufruf folgt. Im dritten Lauf steht zwischen dem Deaktivieren (503) und `STOP` ein Entzug der
     * Rolle mit 429; `STOPPED` nennt weiter den unbekannten Ausgang.
     *
     * @spec TGT-CT-14 vierter Fall, nach unbekanntem Ausgang
     * @spec SPEC-450 Nr. 6 b) failure bei STOPPED
     */
    @Test
    fun `TGT-CT-14 liefert beforeWrite nach einem unbekannten Ausgang STOP, nennt STOPPED ihn`() {
        holding()
        answer(deactivate, 503)
        val afterDeactivation = disablingAll(session = Session(stopAt = 1))
        assertEquals(Outcome.STOPPED to ErrorClass.OUTCOME_UNKNOWN, afterDeactivation.outcome to afterDeactivation.failure?.errorClass)
        assertEquals(listOf(deactivate), writes())

        anew()
        answer(deactivate, 429, retryAfter = 60)
        answer(revokeRealm, 503)
        val afterRole = disablingAll(session = Session(stopAt = 2))
        assertEquals(Outcome.STOPPED to ErrorClass.OUTCOME_UNKNOWN, afterRole.outcome to afterRole.failure?.errorClass)
        assertEquals(listOf(deactivate, revokeRealm), writes())

        anew()
        answer(deactivate, 503)
        answer(revokeRealm, 429, retryAfter = 60)
        val afterTransient = disablingAll(session = Session(stopAt = 2))
        assertEquals(Outcome.STOPPED to ErrorClass.OUTCOME_UNKNOWN, afterTransient.outcome to afterTransient.failure?.errorClass)
        assertEquals(listOf(deactivate, revokeRealm), writes())
    }

    /**
     * TGT-CT-14, vierter Fall ohne unbekannten Ausgang: `STOP` beim ersten Aufruf, nach einem Deaktivieren mit 429, mit 403 und
     * mit 204: `STOPPED` ohne `failure`; ein abgewiesenes Deaktivieren steht in `rejectedRevocations`.
     *
     * @spec TGT-CT-14 vierter Fall, ohne unbekannten Ausgang
     * @spec SPEC-450 Nr. 6 b) failure bei STOPPED
     */
    @Test
    fun `TGT-CT-14 liefert beforeWrite STOP ohne unbekannten Ausgang, nennt STOPPED keinen Fehler`() {
        for (status in listOf(null, 429, 403, 204)) {
            anew()
            status?.let { answer(deactivate, it) }

            val stopped = disablingAll(session = Session(stopAt = if (status == null) 0 else 1))

            assertEquals(Outcome.STOPPED to null, stopped.outcome to stopped.failure, "nach $status")
            assertEquals(if (status == 403) listOf(DifferenceKind.DEACTIVATE) else emptyList(), stopped.rejectedRevocations!!.map { it.kind })
            assertEquals(listOfNotNull(deactivate.takeIf { status != null }), writes(), "nach $status")
        }
    }

    /**
     * `apply`, dessen Deaktivieren mit [status] endet und dessen nächster Entzug danach keine Anmeldung (zweimal 401) oder,
     * wenn [redirected], keine gesicherte Verbindung (Weiterleitung auf `http`) hat; der übrige Entzug geht nicht hinaus.
     */
    private fun unconnectedAfter(status: Int, after: Long?, redirected: Boolean): ProvisioningResult {
        anew()
        answer(deactivate, status, retryAfter = after)
        if (redirected) redirect(revokeRealm, 302, redirectToHttp) else repeat(2) { answer(revokeRealm, 401) }
        val result = disablingAll()
        val sent = List(if (redirected) 1 else 2) { revokeRealm }
        assertEquals(listOf(deactivate) + sent, writes(), "kein weiterer Entzug, keine neue Zuordnung")
        return result
    }

    /**
     * Fehlt nach einem unbekannten oder vorübergehenden Ausgang die Anmeldung oder die gesicherte Verbindung, bricht der Aufruf
     * ab, und der frühere Ausgang bleibt mit seinem `Retry-After` das Ergebnis.
     *
     * @spec SPEC-137 Nr. 11 c) (3) fehlende Verbindung oder Anmeldung danach
     * @spec SPEC-137 Nr. 11 d) kein weiterer Entzug
     */
    @Test
    fun `fehlt danach die Anmeldung oder die gesicherte Verbindung, bleibt der frühere offene Ausgang das Ergebnis`() {
        for (redirected in listOf(false, true)) {
            assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, unconnectedAfter(503, null, redirected), "503, Weiterleitung $redirected")
            assertFailure(ErrorClass.RETRYABLE, 60, unconnectedAfter(429, 60, redirected), "429, Weiterleitung $redirected")
        }
    }

    /**
     * Ohne früheren unbekannten oder vorübergehenden Ausgang ist die fehlende Anmeldung bzw. gesicherte Verbindung das
     * Ergebnis, nach einem angenommenen Deaktivieren.
     *
     * @spec SPEC-137 Nr. 11 d)
     */
    @Test
    fun `fehlt die Anmeldung oder die gesicherte Verbindung ohne früheren offenen Ausgang, ist sie das Ergebnis`() {
        assertEquals("CREDENTIALS_INVALID", unconnectedAfter(204, null, redirected = false).failure!!.reasonCode)
        assertEquals("TRANSPORT_NOT_SECURED", unconnectedAfter(204, null, redirected = true).failure!!.reasonCode)
    }

    /** Text über der Grenze von 4 MiB, bis zu der der Connector eine Antwort liest. */
    private val oversize = "x".repeat(4 * 1024 * 1024 + 1)

    /** `apply`, dessen Entzug der Rolle mit [status] und [text] endet; Deaktivieren und Entzug der Gruppe wirken. */
    private fun revokedWith(status: Int, text: String): ProvisioningResult {
        anew()
        viewerDefined()
        answer(deactivate, 204)
        answer(revokeRealm, status, text, retryAfter = 40)
        answer(revokeGroup, 204)
        answer(assignRealm, 204)
        return disablingAll().also { assertTrue(revokeGroup in writes(), "$status: der übrige Entzug ist gesendet") }
    }

    /**
     * Die Klasse eines Entzugs folgt dem Status der Antwort, auch wenn ihr Text über 4 MiB lang oder kein JSON ist: 503
     * unbekannt, 429 vorübergehend, 403 abgewiesen, 200 angenommen, mit neuer Zuordnung danach.
     *
     * @spec SPEC-135 Klasse nach dem Status
     * @spec SPEC-137 Nr. 11 c) (3) unbekannter Ausgang
     */
    @Test
    fun `die Klasse eines Entzugs folgt dem Status, nicht der Größe oder dem Inhalt des Textes`() {
        assertFailure(ErrorClass.OUTCOME_UNKNOWN, 40, revokedWith(503, oversize), "503")
        assertFailure(ErrorClass.RETRYABLE, 40, revokedWith(429, oversize), "429")
        val refused = revokedWith(403, oversize)
        assertEquals("INSUFFICIENT_RIGHTS", refused.failure!!.reasonCode)
        val rejected = RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", realmEditor)
        assertEquals(listOf(rejected), refused.rejectedRevocations)
        for (text in listOf(oversize, "kein JSON")) {
            val accepted = revokedWith(200, text)
            assertEquals(Outcome.ACCEPTED to null, accepted.outcome to accepted.failure, text.take(9))
            assertEquals(emptyList<RejectedRevocation>(), accepted.rejectedRevocations, text.take(9))
            assertEquals(assignRealm, writes().last(), "die neue Zuordnung folgt")
        }
    }

    /**
     * 401 mit einem Text über 4 MiB erneuert das Token, und der Entzug geht erneut hinaus.
     *
     * @spec SPEC-135 401
     */
    @Test
    fun `ein 401 mit zu langem Text erneuert das Token und wiederholt den Entzug`() {
        anew()
        viewerDefined()
        answer(deactivate, 204)
        answer(revokeRealm, 401, oversize)
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)
        answer(assignRealm, 204)

        assertEquals(Outcome.ACCEPTED, disablingAll().outcome)
        assertEquals(2, writes().count { it == revokeRealm })
    }

    /**
     * Die Kennung des angelegten Kontos steht im Header `Location`; ein Text über 4 MiB oder ohne JSON ändert
     * daran nichts.
     *
     * @spec SPEC-135 Klasse nach dem Status
     */
    @Test
    fun `die Anlage liefert die Kennung auch bei zu langem oder unlesbarem Text`() {
        for (text in listOf(oversize, "kein JSON")) {
            answer("POST /admin/realms/ziel/users", 201, text)
            val account = """{"id":"u-neu","username":"ada@example.org","enabled":true}"""
            answer("GET /admin/realms/ziel/users/u-neu", 200, account)
            answer("GET /admin/realms/ziel/users/u-neu/role-mappings/realm", 200, "[]")

            val created = connector.apply(command(obj(roles = emptyList())), Session())

            assertEquals(Outcome.ACCEPTED to null, created.outcome to created.failure)
            assertEquals("u-neu", created.externalId)
        }
    }

    /**
     * Lesen und Anmeldung: 503 mit einem Text über 4 MiB ist vorübergehend; 200 mit einem solchen Text ist abgewiesen,
     * der Connector liest ihn nicht.
     *
     * @spec SPEC-135 Klasse nach dem Status
     */
    @Test
    fun `beim Lesen gilt die Grenze des Textes allein für eine angenommene Antwort`() {
        fun read() = connector.readState(kinds, want()).failure!!
        answer("GET $u1", 503, oversize, retryAfter = 45)
        assertEquals(ErrorClass.RETRYABLE to Duration.ofSeconds(45), read().let { it.errorClass to it.retryAfter })
        tokenAnswers += Answer(503, oversize)
        assertEquals(ErrorClass.RETRYABLE, read().errorClass)
        answer("GET $u1", 200, oversize)
        assertEquals(ErrorClass.PERMANENT to "OPERATION_REJECTED", read().let { it.errorClass to it.reasonCode })
    }
}
