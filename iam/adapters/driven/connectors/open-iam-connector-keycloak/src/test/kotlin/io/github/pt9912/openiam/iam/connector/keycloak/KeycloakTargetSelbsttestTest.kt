package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.api.WriteDecision
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger

/**
 * Selbsttest des Keycloak-Connectors (SPEC-220 Nr. 9) gegen den Server aus [TargetTestBase]: Reihenfolge der drei
 * Aufrufe (1) Client `realm-management`, (2) eigener Service-Account `service-account-c`, (3) dessen effektive Rollen,
 * ihre Stellung nach dem Token und vor jedem anderen Aufruf, die Ausgänge nach g) und das Ende ohne weiteren Aufruf.
 * Die Orte eines Scheiterns sind `readState`, `apply` mit Entzug (`editor` gehalten, nicht verlangt), mit Deaktivieren
 * und mit Anlage; [trace] hält jeden Aufruf in Reihenfolge, `TOKEN` für den Token-Endpunkt. Dazu der Abbruch vor dem
 * Token in `readState` und die Grenze des Löschens, die die Betreiber-Doku nennt.
 */
class KeycloakTargetSelbsttestTest : TargetTestBase() {
    private val clients = selfTest[0]
    private val account = selfTest[1]
    private val roles = selfTest[2]
    private val user = "GET /admin/realms/ziel/users/u-1"
    private val port get() = server.address.port

    private enum class Ort { READ, REVOKE, DEACTIVATE, CREATE }

    private val insufficient = ConnectorFailure(ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS")

    private fun vorgabe(ort: Ort): TargetObject = when (ort) {
        Ort.READ -> obj(externalId = "u-1")
        Ort.REVOKE -> obj(externalId = "u-1", roles = emptyList())
        Ort.DEACTIVATE -> obj(externalId = "u-1", roles = emptyList()).copy(state = TargetObjectState.DISABLED)
        Ort.CREATE -> obj()
    }

    /** Antworten, mit denen jeder Ort nach einem bestandenen Selbsttest liest und schreibt. */
    private fun ziel() {
        answer(user, 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("$user/role-mappings/realm", 200, """[{"id":"r-e","name":"editor"}]""")
    }

    private fun reset() {
        answers.clear()
        trace.clear()
        calls.clear()
        tokens = 0
    }

    /**
     * Jeder Ort endet mit [expected] (Klasse und Grund-Code); [trace] ist danach genau [expectedTrace], ein `apply` ist
     * `FAILED` ohne abgewiesene Entzüge, ohne `beforeWrite`, `recordCreation` und gemeldete Kennung, ein `readState`
     * liefert keinen Treffer. [setup] legt die Antworten des Selbsttests je Ort neu fest.
     */
    private fun assertStopsEverywhere(
        expected: ConnectorFailure,
        expectedTrace: List<String>,
        target: KeycloakTarget = connector,
        setup: () -> Unit,
    ) {
        Ort.entries.forEach { ort ->
            reset()
            setup()
            ziel()
            val failure = if (ort == Ort.READ) {
                val state = target.readState(ref, vorgabe(ort))
                assertTrue(state.matches.isEmpty(), "$ort: ${state.matches}")
                state.failure
            } else {
                val session = Session()
                val result = target.apply(command(vorgabe(ort)), session)
                assertEquals(Outcome.FAILED, result.outcome, "$ort")
                assertTrue(result.rejectedRevocations.isNullOrEmpty(), "$ort: ${result.rejectedRevocations}")
                assertTrue(session.order.isEmpty() && session.delivered.isEmpty(), "$ort: ${session.order}")
                result.failure
            }
            assertEquals(expected.errorClass to expected.reasonCode, failure?.errorClass to failure?.reasonCode, "$ort")
            assertEquals(expectedTrace, trace, "$ort")
        }
    }

    private val read = listOf(TOKEN) + selfTest + users

    /**
     * Die Antworten der Pflichteinrichtung: Nach dem Token liest `readState` (1), (2), (3), dann sucht es den Benutzer.
     * Das Ergebnis trägt keinen Fehler.
     *
     * @spec SPEC-220 Nr. 9 f) drei lesende Aufrufe in der Reihenfolge Client, eigener Service-Account, effektive Rollen
     * @spec SPEC-220 Nr. 9 h) Token vor dem Selbsttest, Selbsttest vor der Suche nach dem Benutzer
     */
    @Test
    fun `die Pflichtmenge besteht, und der Selbsttest geht in readState der Suche voraus`() {
        answer(users, 200, "[]")

        val state = connector.readState(ref, obj())

        assertEquals(null, state.failure)
        assertEquals(read, trace)
    }

    /** Eine Sitzung, die bei `recordCreation` und `beforeWrite` festhält, welche Aufrufe bis dahin liefen. */
    private inner class Probe : ApplySession {
        val seen = mutableListOf<List<String>>()

        override fun beforeWrite(): WriteDecision = WriteDecision.PROCEED.also { seen += trace.toList() }

        override fun recordDelivered(externalId: String) = Unit

        override fun recordCreation(proof: CreationProof) {
            seen += trace.toList()
        }
    }

    /**
     * Anlage (409), Deaktivieren und Entzug von `editor` mit der Pflichtmenge: Vor `recordCreation` und vor dem ersten
     * `beforeWrite` liefen genau Token und (1) bis (3); in `apply` mit `externalId` folgt auf den Selbsttest das Lesen
     * des Benutzers.
     *
     * @spec SPEC-220 Nr. 9 h) in apply vor dem Deaktivieren, den Entzügen, der Anlage und recordCreation
     * @spec LH-FA-25 e) bevor der Connector im Ziel arbeitet
     */
    @Test
    fun `in apply geht der Selbsttest dem Lesen, Deaktivieren, Entzug, der Anlage und recordCreation voraus`() {
        val head = listOf(TOKEN) + selfTest
        Ort.entries.filter { it != Ort.READ }.forEach { ort ->
            reset()
            ziel()
            answer("POST /admin/realms/ziel/users", 409)
            answer("PUT /admin/realms/ziel/users/u-1", 204)
            answer("DELETE /admin/realms/ziel/users/u-1/role-mappings/realm", 204)
            val probe = Probe()

            val result = connector.apply(command(vorgabe(ort)), probe)

            assertEquals(null, result.failure, "$ort")
            assertEquals(head, probe.seen.first().take(head.size), "$ort")
            assertEquals(head, trace.take(head.size), "$ort")
            val next = if (ort == Ort.CREATE) "POST /admin/realms/ziel/users" else user
            assertEquals(next, trace[head.size], "$ort")
            if (ort == Ort.CREATE) assertEquals(head, probe.seen.first(), "recordCreation unmittelbar nach dem Selbsttest")
        }
    }

    /**
     * (1) findet keinen Eintrag, allein `Realm-Management` oder zwei mit `realm-management`: Jeder Ort endet mit
     * `INSUFFICIENT_RIGHTS`, ohne (2).
     *
     * @spec SPEC-220 Nr. 9 f) (1) gefunden allein bei genau einem Eintrag mit genau dieser clientId
     * @spec SPEC-220 Nr. 9 a) Client nicht gefunden, INSUFFICIENT_RIGHTS ohne weiteren Aufruf
     * @spec SPEC-220 Nr. 9 h) scheitert er, kein Deaktivieren, kein Entzug, kein recordCreation, readState ohne Treffer
     */
    @Test
    fun `ohne genau einen Client realm-management endet jeder Ort ohne weiteren Aufruf`() {
        listOf(
            "[]",
            """[{"id":"rm-1","clientId":"Realm-Management"}]""",
            """[{"id":"rm-1","clientId":"realm-management"},{"id":"rm-2","clientId":"realm-management"}]""",
        ).forEach { body ->
            assertStopsEverywhere(insufficient, listOf(TOKEN, clients)) { answer(clients, 200, body) }
        }
    }

    /**
     * (2) findet keinen Eintrag, allein den Teiltreffer `service-account-cx` oder zwei mit `service-account-c`: Jeder
     * Ort endet mit `INSUFFICIENT_RIGHTS`, ohne (3).
     *
     * @spec SPEC-220 Nr. 9 f) (2) gefunden allein bei genau einem Eintrag mit diesem username
     * @spec SPEC-220 Nr. 9 a) Benutzer nicht gefunden, INSUFFICIENT_RIGHTS ohne weiteren Aufruf
     */
    @Test
    fun `ohne genau den eigenen Service-Account endet jeder Ort ohne Rollenabfrage`() {
        listOf(
            "[]",
            """[{"id":"sa-x","username":"service-account-cx"}]""",
            """[{"id":"sa-c","username":"service-account-c"},{"id":"sa-d","username":"service-account-c"}]""",
        ).forEach { body ->
            assertStopsEverywhere(insufficient, listOf(TOKEN, clients, account)) { answer(account, 200, body) }
        }
    }

    /** @spec SPEC-220 Nr. 9 f) (2) username ohne Groß-/Kleinschreibung verglichen, Kennung aus dem Eintrag */
    @Test
    fun `der eigene Service-Account wird ohne Groß-, Kleinschreibung gefunden`() {
        answer(account, 200, """[{"id":"sa-c","username":"SERVICE-ACCOUNT-C"}]""")
        answer(users, 200, "[]")

        val state = connector.readState(ref, obj())

        assertEquals(null, state.failure)
        assertEquals(read, trace)
    }

    private fun rolle(name: String) = """{"id":"r-$name","name":"$name"}"""

    private fun menge(vararg names: String) = names.joinToString(",", "[", "]") { rolle(it) }

    private val pflicht = listOf("query-clients", "query-groups", "query-users", "view-users")

    /**
     * Die Menge aus (3) ist leer, ihr fehlt je eine der vier, sie trägt zusätzlich `view-realm` oder `manage-users`,
     * oder sie nennt `Query-Users` statt `query-users`: Jeder Ort endet mit `INSUFFICIENT_RIGHTS` nach (3).
     *
     * @spec SPEC-220 Nr. 9 a) die Menge weicht ab, leer, eine erwartete fehlt oder eine weitere ist dabei
     * @spec SPEC-220 Nr. 9 b) eine zusätzliche Rolle wie view-realm zählt als Abweichung
     * @spec SPEC-220 Nr. 9 f) (3) die Werte von name genau verglichen
     * @spec LH-FA-25 e) Selbsttest der technischen Identität
     */
    @Test
    fun `jede Menge außer genau den vier endet in jedem Ort mit INSUFFICIENT_RIGHTS`() {
        val mengen = listOf(emptyList<String>()) +
            pflicht.map { fehlt -> pflicht - fehlt } +
            listOf(pflicht + "view-realm", pflicht + "manage-users", pflicht - "query-users" + "Query-Users")
        mengen.forEach { names ->
            assertStopsEverywhere(insufficient, listOf(TOKEN) + selfTest) {
                answer(roles, 200, menge(*names.toTypedArray()))
            }
        }
    }

    /** @spec SPEC-220 Nr. 9 f) (3) ein doppelter Name zählt einmal */
    @Test
    fun `ein doppelter Name und die Reihenfolge ändern die Menge nicht`() {
        answer(roles, 200, menge("view-users", "query-users", "query-groups", "query-clients", "query-users"))
        answer(users, 200, "[]")

        assertEquals(null, connector.readState(ref, obj()).failure)
        assertEquals(read, trace)
    }

    /**
     * @spec SPEC-220 Nr. 9 g) ein 404 auf einen der drei Aufrufe endet nach a)
     * @spec SPEC-135 Selbsttest nicht bestanden, auch ein 404 auf einen seiner Aufrufe
     */
    @Test
    fun `ein 404 auf einen der drei Aufrufe ist INSUFFICIENT_RIGHTS`() {
        selfTest.forEachIndexed { index, key ->
            assertStopsEverywhere(insufficient, listOf(TOKEN) + selfTest.take(index + 1)) { answer(key, 404) }
        }
    }

    /**
     * 2xx, deren Einträge oder Felder er nicht als Text liest: auf (1) ein Objekt statt Liste, kein JSON, ein leerer
     * Rumpf, ein Eintrag, der kein Objekt ist, ein Eintrag ohne `clientId` und ein Rumpf über der Grenze von 4 MiB; auf
     * (2) ein Eintrag ohne `username`; auf (3) ein Eintrag ohne `name` und ein Objekt. Der Fund in (1) ohne `id` oder
     * mit einer Zahl als `id` endet vor (2), der in (2) vor (3).
     *
     * @spec SPEC-220 Nr. 9 g) eine Antwort mit 2xx, aus der er die Einträge oder clientId, username, id bzw. name nicht als Text liest
     */
    @Test
    fun `eine 2xx-Antwort, die er nicht liest, ist INSUFFICIENT_RIGHTS, auch über der Grenze`() {
        val upToClients = listOf(TOKEN, clients)
        val upToAccount = upToClients + account
        val upToRoles = listOf(TOKEN) + selfTest
        listOf(
            Triple(clients, "{}", upToClients),
            Triple(clients, "kein JSON", upToClients),
            Triple(clients, "", upToClients),
            Triple(clients, """["realm-management"]""", upToClients),
            Triple(clients, """[{"id":"rm-1"}]""", upToClients),
            Triple(clients, "[" + " ".repeat(4 * 1024 * 1024) + "]", upToClients),
            Triple(clients, """[{"clientId":"realm-management"}]""", upToClients),
            Triple(clients, """[{"id":7,"clientId":"realm-management"}]""", upToClients),
            Triple(account, """[{"id":"sa-c"}]""", upToAccount),
            Triple(account, """[{"username":"service-account-c"}]""", upToAccount),
            Triple(roles, """[{"id":"r1"}]""", upToRoles),
            Triple(roles, "{}", upToRoles),
        ).forEach { (key, body, expectedTrace) ->
            assertStopsEverywhere(insufficient, expectedTrace) { answer(key, 200, body) }
        }
    }

    /**
     * Eine Weiterleitung auf (1): anderer Server `SCOPE_VIOLATION`, `http` am selben Host `TRANSPORT_NOT_SECURED`,
     * derselbe Server `OPERATION_REJECTED`; der Connector folgt keiner.
     *
     * @spec SPEC-220 Nr. 9 g) jede andere Antwort nach SPEC-141 Nr. 5
     * @spec SPEC-141 Nr. 5
     */
    @Test
    fun `eine Weiterleitung im Selbsttest folgt SPEC-141 Nr 5`() {
        listOf(
            "https://other.invalid/x" to "SCOPE_VIOLATION",
            "http://127.0.0.1:$port/x" to "TRANSPORT_NOT_SECURED",
            "https://127.0.0.1:$port/x" to "OPERATION_REJECTED",
        ).forEach { (location, code) ->
            assertStopsEverywhere(ConnectorFailure(ErrorClass.PERMANENT, code), listOf(TOKEN, clients)) {
                redirect(clients, 302, location)
            }
        }
    }

    /**
     * 429 auf (1), 503 auf (2), 403 auf (3), 400 auf (2) und eine Zeitüberschreitung auf (2): `RETRYABLE`,
     * `RETRYABLE`, `INSUFFICIENT_RIGHTS`, `OPERATION_REJECTED`, `RETRYABLE`, je ohne Folgeaufruf.
     *
     * @spec SPEC-220 Nr. 9 g) 429, 5xx und Zeitüberschreitung RETRYABLE, 403 INSUFFICIENT_RIGHTS, übrige 4xx OPERATION_REJECTED
     * @spec SPEC-135 lesender Aufruf
     */
    @Test
    fun `übrige Antworten im Selbsttest gelten wie bei einem lesenden Aufruf`() {
        val retryable = ConnectorFailure(ErrorClass.RETRYABLE)
        assertStopsEverywhere(retryable, listOf(TOKEN, clients)) { answer(clients, 429) }
        assertStopsEverywhere(retryable, listOf(TOKEN, clients, account)) { answer(account, 503) }
        assertStopsEverywhere(insufficient, listOf(TOKEN) + selfTest) { answer(roles, 403) }
        val rejected = ConnectorFailure(ErrorClass.PERMANENT, "OPERATION_REJECTED")
        assertStopsEverywhere(rejected, listOf(TOKEN, clients, account)) { answer(account, 400) }
        val short = KeycloakTarget(
            { _ -> SecretValue.ClientCredentials("c", "s") },
            anchors(LOCAL),
            TargetTimeouts(request = Duration.ofMillis(300)),
        )
        assertStopsEverywhere(retryable, listOf(TOKEN, clients, account), short) { hang(account) }
    }

    /**
     * 401 auf (2) einmal: neues Token mit derselben `clientId`, (2) erneut, dann (3) und die Suche, ohne zweiten
     * Selbsttest. Zweimal: `CREDENTIALS_INVALID` ohne (3).
     *
     * @spec SPEC-220 Nr. 9 g) 401 einmal mit neuem Token wiederholt, danach CREDENTIALS_INVALID
     * @spec SPEC-220 Nr. 9 h) je Aufruf genau einmal, auch wenn das Token erneuert wird
     */
    @Test
    fun `401 im Selbsttest erneuert das Token einmal, danach CREDENTIALS_INVALID`() {
        answer(account, 401)
        answer(users, 200, "[]")

        assertEquals(null, connector.readState(ref, obj()).failure)
        assertEquals(listOf(TOKEN, clients, account, TOKEN, account, roles, users), trace)

        val invalid = ConnectorFailure(ErrorClass.PERMANENT, "CREDENTIALS_INVALID")
        assertStopsEverywhere(invalid, listOf(TOKEN, clients, account, TOKEN, account)) {
            answer(account, 401)
            answer(account, 401)
        }
    }

    /**
     * Nach dem Selbsttest antwortet die Suche einmal mit 401: Das neue Token mit derselben `clientId` wiederholt die
     * Suche, nicht den Selbsttest.
     *
     * @spec SPEC-220 Nr. 9 h) je Aufruf genau einmal, auch wenn das Token erneuert wird
     */
    @Test
    fun `eine Erneuerung des Tokens wiederholt den Selbsttest nicht`() {
        answer(users, 401)
        answer(users, 200, "[]")

        assertEquals(null, connector.readState(ref, obj()).failure)
        assertEquals(read + TOKEN + users, trace)
    }

    /** Zugangsdaten, deren `clientId` ab der zweiten Auflösung `d` ist. */
    private fun wechselnd(): KeycloakTarget {
        val resolved = AtomicInteger()
        return KeycloakTarget(
            { _ -> SecretValue.ClientCredentials(if (resolved.getAndIncrement() == 0) "c" else "d", "s") },
            anchors(LOCAL),
        )
    }

    /**
     * Nach dem Selbsttest mit `c` antwortet das Ziel mit 401; die Zugangsdaten liefern bei der Erneuerung `d`. In
     * `readState` und in `apply` (Lesen des Benutzers) endet der Aufruf mit `INSUFFICIENT_RIGHTS`, ohne zweites Token und
     * ohne weiteren Aufruf. Ebenso bei 401 auf (2) im Selbsttest selbst.
     *
     * @spec SPEC-220 Nr. 9 g) liefern die Zugangsdaten bei einer Erneuerung eine andere clientId, INSUFFICIENT_RIGHTS ohne das neue Token
     */
    @Test
    fun `liefern die Zugangsdaten bei der Erneuerung eine andere clientId, endet der Aufruf ohne das neue Token`() {
        answer(users, 401)
        val state = wechselnd().readState(ref, obj())
        assertEquals(insufficient, state.failure)
        assertEquals(read, trace)

        reset()
        answer(user, 401)
        val session = Session()
        val result = wechselnd().apply(command(obj(externalId = "u-1")), session)
        assertEquals(Outcome.FAILED to insufficient, result.outcome to result.failure)
        assertEquals(listOf(TOKEN) + selfTest + user, trace)
        assertTrue(session.order.isEmpty())

        reset()
        answer(account, 401)
        assertEquals(insufficient, wechselnd().readState(ref, obj()).failure)
        assertEquals(listOf(TOKEN, clients, account), trace)
    }

    /**
     * Zwei `readState` nacheinander mit demselben Connector: Der erste besteht mit der Pflichtmenge, vor dem zweiten
     * trägt der Service-Account zusätzlich `view-realm`, und der zweite endet mit `INSUFFICIENT_RIGHTS`; jeder Aufruf
     * liest (1) bis (3).
     *
     * @spec SPEC-220 Nr. 9 Satz 1 ein Ergebnis aus einem früheren Aufruf verwendet er nicht
     * @spec SPEC-220 Nr. 9 h) sein Ergebnis hält der Connector über den Aufruf hinaus nicht
     */
    @Test
    fun `ein Ergebnis aus einem früheren Aufruf gilt nicht`() {
        answer(users, 200, "[]")
        assertEquals(null, connector.readState(ref, obj()).failure)

        answer(roles, 200, menge(*(pflicht + "view-realm").toTypedArray()))
        answer(users, 200, "[]")
        val second = connector.readState(ref, obj())

        assertEquals(insufficient, second.failure)
        assertEquals(read + listOf(TOKEN) + selfTest, trace)
    }

    /**
     * Client mit der Kennung `rm/1`, Service-Account mit `sa 1`, Zugangsdaten mit der `clientId` `c d@x`: Die Suche
     * nennt `service-account-c%20d%40x`, die Rollenabfrage die Segmente `sa%201` und `rm%2F1`.
     *
     * @spec SPEC-220 Nr. 9 f) Kennungen aus den Antworten als prozentkodiertes Pfadsegment, die clientId prozentkodiert als Wert von username
     */
    @Test
    fun `Kennungen und clientId stehen prozentkodiert im Aufruf`() {
        val target = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c d@x", "s") }, anchors(LOCAL))
        val search = "GET /admin/realms/ziel/users?username=service-account-c%20d%40x&exact=true&first=0&max=100"
        val composite = "GET /admin/realms/ziel/users/sa%201/role-mappings/clients/rm%2F1/composite"
        answer(clients, 200, """[{"id":"rm/1","clientId":"realm-management"}]""")
        answer(search, 200, """[{"id":"sa 1","username":"service-account-c d@x"}]""")
        answer(composite, 200, REQUIRED)
        answer(users, 200, "[]")

        assertEquals(null, target.readState(ref, obj()).failure)
        assertEquals(listOf(TOKEN, clients, search, composite, users), trace)
    }

    /** @spec SPEC-220 Nr. 9 f) Kennungen als ein Pfadsegment; leer, . und .. sind keines (Lesart des Plans) */
    @Test
    fun `eine Kennung, die kein Segment ist, endet mit INSUFFICIENT_RIGHTS`() {
        listOf("", ".", "..").forEach { id ->
            assertStopsEverywhere(insufficient, listOf(TOKEN, clients)) {
                answer(clients, 200, """[{"id":"$id","clientId":"realm-management"}]""")
            }
            assertStopsEverywhere(insufficient, listOf(TOKEN, clients, account)) {
                answer(account, 200, """[{"id":"$id","username":"service-account-c"}]""")
            }
        }
    }

    /**
     * Bricht der Server die Verbindung auf (1), (2) oder (3) ab, ohne zu antworten, endet jeder Ort mit `RETRYABLE`,
     * ohne Folgeaufruf.
     *
     * @spec SPEC-220 Nr. 9 g) Verbindungsabbruch RETRYABLE wie bei einem lesenden Aufruf
     */
    @Test
    fun `ein Verbindungsabbruch im Selbsttest ist RETRYABLE`() {
        val retryable = ConnectorFailure(ErrorClass.RETRYABLE)
        assertStopsEverywhere(retryable, listOf(TOKEN, clients)) { drop(clients) }
        assertStopsEverywhere(retryable, listOf(TOKEN, clients, account)) { drop(account) }
        assertStopsEverywhere(retryable, listOf(TOKEN) + selfTest) { drop(roles) }
    }

    /**
     * `readState` ohne `externalId` mit einer Zahl, einem Wahrheitswert oder ohne Abgleichswert endet mit
     * `MAPPING_VIOLATION`, ohne Token und ohne Aufruf; mit `externalId` beginnt derselbe Auftrag mit dem Selbsttest.
     *
     * @spec SPEC-220 Nr. 9 h) was allein aus dem Auftrag entscheidbar ist und vor jedem Aufruf endet, vor dem Token
     */
    @Test
    fun `readState ohne Kennung und ohne Text als Abgleichswert endet ohne Token`() {
        listOf(TypedValue.Integer(7), TypedValue.Bool(true), null).forEach { value ->
            val state = connector.readState(ref, obj().copy(matchValue = value))

            assertTrue(state.matches.isEmpty(), "$value")
            assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "MAPPING_VIOLATION"), state.failure, "$value")
        }
        assertEquals(0, tokens)
        assertTrue(trace.isEmpty(), trace.toString())

        connector.readState(ref, obj(externalId = "u-1").copy(matchValue = TypedValue.Integer(7)))

        assertEquals(listOf(TOKEN) + selfTest, trace.take(4))
    }

    /**
     * Grenze des Connectors, die die Betreiber-Doku nennt: Ein `apply` mit Sollzustand `DELETED` löscht den Benutzer
     * nicht und deaktiviert ihn nicht; es entzieht nach dem Selbsttest allein die Zuordnung der Positivliste, die die
     * Vorgabe nicht nennt (`editor`).
     */
    @Test
    fun `ein Auftrag zum Löschen entzieht allein, der Benutzer bleibt bestehen und aktiv`() {
        ziel()
        val path = "/admin/realms/ziel/users/u-1"
        answer("DELETE $path/role-mappings/realm", 204)

        val result = connector.apply(
            command(obj(externalId = "u-1", roles = emptyList()).copy(state = TargetObjectState.DELETED)),
            Session(),
        )

        assertEquals(Outcome.ACCEPTED, result.outcome)
        assertEquals(listOf(TOKEN) + selfTest, trace.take(4))
        assertEquals(
            listOf("GET $path", "GET $path/role-mappings/realm", "GET $path/groups", "DELETE $path/role-mappings/realm"),
            calls,
        )
    }

    private fun named(value: String, externalId: String?) = TargetObject(
        java.util.UUID.randomUUID(),
        "user",
        TypedValue.Text(value),
        externalId = externalId,
        state = TargetObjectState.ACTIVE,
        assignments = emptyList(),
    )

    /**
     * `apply` auf `service-account-c` und `Service-Account-C`, mit und ohne `externalId`, endet mit
     * `PRIVILEGE_EXCEEDED`, ohne Token, ohne Aufruf und ohne `beforeWrite`; `service-account-cx` ist ein anderes Konto,
     * und sein Auftrag beginnt mit dem Selbsttest.
     *
     * @spec SPEC-220 Nr. 8 f) ein apply auf den eigenen Service-Account endet vor dem Aufruf mit PRIVILEGE_EXCEEDED
     * @spec SPEC-220 Nr. 9 h) erkannt am Abgleichswert ohne Groß-/Kleinschreibung, ohne Token
     */
    @Test
    fun `apply auf den eigenen Service-Account endet ohne Token mit PRIVILEGE_EXCEEDED`() {
        listOf("service-account-c", "Service-Account-C").forEach { value ->
            listOf("u-1", null).forEach { externalId ->
                val session = Session()

                val result = connector.apply(command(named(value, externalId)), session)

                assertEquals(Outcome.FAILED, result.outcome)
                assertEquals(ConnectorFailure(ErrorClass.PERMANENT, "PRIVILEGE_EXCEEDED"), result.failure)
                assertTrue(session.order.isEmpty(), "$value $externalId")
            }
        }
        assertEquals(0, tokens)
        assertTrue(trace.isEmpty(), trace.toString())

        connector.apply(command(named("service-account-cx", "u-1")), Session())

        assertEquals(listOf(TOKEN) + selfTest + user, trace.take(5))
    }
}
