package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.GrantDecision
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.referenzanwendung.ProzessPseudonymFixture.Companion.CARD
import java.nio.file.Path
import java.sql.DriverManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/** Der Objektport schreibt das Token. Alle vier Phasen verwenden die gebundene Komposition. */
@ExtendWith(ReferenzStartarchiv::class)
class ReidentificationPostgresTest {
    /**
     * @spec LH-FA-33 Happy · einmalige Rückführung eines im gemeinsamen Schreibweg gespeicherten Werts
     * @spec SPEC-239 Nr. 3 c) und d), Nr. 4 b)
     * @spec SPEC-484 Nr. 1 und 2
     * @spec SPEC-237 Nr. 5
     * @spec SPEC-441 Nr. 6 · ein ganzer Ablauf nach dem Wiederaufbau der Freigabetabelle
     * @spec PSEUDO-E2E-006
     */
    @Test
    fun `nach einem Tresorausfall öffnet erst der erfolgreiche Commit den heutigen Wert einmal`() {
        ProzessPseudonymFixture(url, "grant-vault", ReferenzStartarchiv.archive).use { fixture ->
            val owner = fixture.caller
            fixture.bindReviewer()
            val other = owner.copy(principalId = "reviewer")
            val target = fixture.identity(CARD to "privat-279")
            val port = fixture.app.reidentification
            val purpose = ReidentificationPurpose.SECURITY_INCIDENT
            val id = port.request(owner, ProzessPseudonymFixture.TYPE, target, listOf(CARD), purpose, "r1")
            assertEquals(id, port.request(owner, ProzessPseudonymFixture.TYPE, target, listOf(CARD), purpose, "r1"))
            assertEquals(GrantStatus.REQUESTED, port.read(owner, id).status)
            port.decide(other, id, GrantDecision.APPROVE, "d1")
            port.decide(other, id, GrantDecision.APPROVE, "d1")
            fixture.withoutFunction("get_entry") {
                val failure = assertThrows<BlfException> { port.execute(owner, id) }
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
                assertEquals(GrantStatus.APPROVED, port.read(owner, id).status)
            }
            assertEquals("privat-279", port.execute(owner, id).values.getValue(CARD).value)
            assertEquals(GrantStatus.USED, port.read(owner, id).status)
            assertEquals(1L, fixture.executions(id))
            val repeat = assertThrows<BlfException> { port.execute(owner, id) }
            assertEquals(ErrorCode.REIDENTIFICATION_GRANT_INVALID, repeat.code)
        }
    }

    /**
     * @spec SPEC-239 Nr. 3 d) · zwei Ausführungen konkurrieren unter derselben Freigabe
     * @spec SEC-24 d)
     */
    @Test
    fun `zwei Transaktionen verbrauchen dieselbe Freigabe nur einmal`() {
        ProzessPseudonymFixture(url, "grant-race", ReferenzStartarchiv.archive).use { fixture ->
            val owner = fixture.caller
            val port = fixture.app.reidentification
            val target = fixture.identity(CARD to "konkurrenz")
            val id = port.request(owner, ProzessPseudonymFixture.TYPE, target, listOf(CARD),
                ReidentificationPurpose.LEGAL_OBLIGATION, "request-race")
            fixture.bindReviewer()
            port.decide(owner.copy(principalId = "reviewer"), id, GrantDecision.APPROVE, "grant-race")
            val barrier = java.util.concurrent.CyclicBarrier(2)
            val attempts = List(2) {
                java.util.concurrent.FutureTask {
                    barrier.await(10, java.util.concurrent.TimeUnit.SECONDS)
                    try {
                        port.execute(owner, id).values.getValue(CARD).value
                    } catch (failure: BlfException) {
                        failure.code.name
                    }
                }.also { Thread(it).start() }
            }
            val replies = attempts.map { it.get(30, java.util.concurrent.TimeUnit.SECONDS) }
            assertEquals(listOf("REIDENTIFICATION_GRANT_INVALID", "konkurrenz"), replies.sorted())
            assertEquals(GrantStatus.USED, port.read(owner, id).status)
            assertEquals(1L, fixture.executions(id))
        }
    }

    /**
     * @spec SPEC-239 Nr. 3 g) · die Grenze selbst bleibt auch nach einer erneuten Lesung abgelaufen
     * @spec SPEC-247
     */
    @Test
    fun `eine offene Anforderung endet genau an der Stundengrenze`() {
        ProzessPseudonymFixture(url, "grant-limit", ReferenzStartarchiv.archive).use { fixture ->
            val owner = fixture.caller
            val port = fixture.app.reidentification
            val target = fixture.identity(CARD to "frist")
            val id = port.request(owner, ProzessPseudonymFixture.TYPE, target, listOf(CARD),
                ReidentificationPurpose.LEGAL_OBLIGATION, "request-limit")
            fixture.later()
            assertEquals(GrantStatus.EXPIRED, port.read(owner, id).status)
            val denied = assertThrows<BlfException> { port.decide(owner, id, GrantDecision.REJECT, "expired") }
            assertEquals(ErrorCode.REIDENTIFICATION_GRANT_INVALID, denied.code)
        }
    }

    /**
     * @spec SPEC-239 Nr. 3 c) · die zweite Kennung derselben Person wahrt die Trennung nicht
     * @spec SPEC-348 Nr. 8
     * @spec SPEC-484 Nr. 1 · die Identitätsbedingung gilt für APPROVE
     */
    @Test
    fun `die Kontrolle unterscheidet zwei Kennungen derselben Person von zwei Personen`() {
        ProzessPseudonymFixture(url, "grant-four-eyes", ReferenzStartarchiv.archive).use { fixture ->
            val owner = fixture.caller
            val port = fixture.app.reidentification
            val target = fixture.own(CARD to "zwei-konten")
            val id = port.request(owner, ProzessPseudonymFixture.TYPE, target, listOf(CARD),
                ReidentificationPurpose.LEGAL_OBLIGATION, "request-separate")
            fun denied(account: String, expected: ErrorCode) {
                val failure = assertThrows<BlfException> {
                    port.decide(owner.copy(principalId = account), id, GrantDecision.APPROVE, "deny-$account")
                }
                assertEquals(expected, failure.code)
                assertEquals(GrantStatus.REQUESTED, port.read(owner, id).status)
            }
            denied(owner.principalId, ErrorCode.REIDENTIFICATION_DENIED)
            denied("unknown", ErrorCode.IDENTITY_CONTEXT_MISSING)
            val inactive = fixture.identity()
            fixture.connectPrincipal(Actor(owner.issuer, "inactive"), inactive)
            fixture.disable(inactive)
            denied("inactive", ErrorCode.ACCESS_DENIED)
            fixture.connectPrincipal(Actor(owner.issuer, "alias"), target)
            denied("alias", ErrorCode.REIDENTIFICATION_DENIED)
            fixture.connectPrincipal(Actor(owner.issuer, "reviewer"), fixture.identity())
            port.decide(owner.copy(principalId = "reviewer"), id, GrantDecision.APPROVE, "review")
            assertEquals("zwei-konten", port.execute(owner, id).values.getValue(CARD).value)
        }
    }

    private fun ProzessPseudonymFixture.bindReviewer() {
        connectPrincipal(Actor(caller.issuer, "reviewer"), identity())
    }

    companion object {
        private lateinit var url: String

        @BeforeAll
        @JvmStatic
        fun install(@TempDir work: Path) {
            url = installDerivedSchema("reidentification_grant", ProzessPseudonymFixture.schema(), work)
            DriverManager.getConnection(url).use { admin ->
                admin.createStatement().use { sql ->
                    for (step in listOf("down", "up")) {
                        val path = "/persistenz/ddl/reidentification-grant-upgrade/$step.sql"
                        val resource = checkNotNull(ReidentificationPostgresTest::class.java.getResource(path))
                        sql.execute(resource.readText())
                    }
                }
            }
            ProzessPseudonymFixture.install(url)
        }
    }
}
