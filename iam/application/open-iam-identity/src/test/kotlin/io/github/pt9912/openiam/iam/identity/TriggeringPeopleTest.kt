package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Personen eines auslösenden Urhebers gegen die heutige Person der zugewiesenen Identität über
 * [RecordPrincipalIdentity.belongsTo] mit den gebundenen Doubles ([IdentityWelt]), wie die Zuweisungsschranke ihn ohne
 * Person der Identität beim Auslösen ruft (`previousPersonId` leer). Der Urheber trägt die beim Auslösen festgehaltene
 * Identität und Person; seine heutige Zuordnung kann wechseln.
 */
class TriggeringPeopleTest {
    private val welt = IdentityWelt()
    private val home = welt.tenant
    private val foreign = TenantId("t-2").also(welt::open)
    private var principals = 0

    private fun principal() = Actor("https://idp.example", "urheber-${++principals}")

    private fun belongs(tenantId: TenantId, actor: ActorRecord, identityId: UUID) =
        welt.tx(tenantId) { welt.principals.belongsTo(it, tenantId, actor, identityId, null) }

    private enum class Recorded { SAME, OTHER }

    private enum class Today { SAME, OTHER, NONE, LINK_IN_T2, LINK_IN_T1 }

    /**
     * Je Paar aus festgehaltener Person beim Auslösen (die der Identität oder eine andere) und heutiger Person über die
     * Principal-Zuordnung (eine Dienstidentität der Person der Identität, eine andere Person, keine Zuordnung, eine
     * Zuordnung in einem anderen Mandanten auf eine Identität mit der Kennung der Identität) gehört die Identität genau
     * dann zur Person des Urhebers, wenn eines der beiden Glieder ihre Person ist. Die Zuordnung im anderen Mandanten
     * steht in beiden Richtungen: Aufruf in `t-1` mit Zuordnung in `t-2` und umgekehrt. Der Fall vergleicht die ganze
     * Tabelle; eine Abweisung steht als `ScopeViolation` bzw. mit ihrem Fehlercode in der Zelle.
     *
     * @spec SPEC-309 Nr. 3 h) weder beim Stand des Auslösens noch heute zur Person eines auslösenden Urhebers
     * @spec SPEC-348 Nr. 5 Personen eines ActorRecord: festgehaltene Person und Person der heutigen Zuordnung
     * @spec SPEC-348 Nr. 6 heutige Person der betroffenen Identität
     * @spec SPEC-348 Nr. 7 jede Operation nimmt tenantId
     */
    @Test
    fun `die Identität gehört zum Urheber genau dann, wenn die festgehaltene oder die heutige Person ihre ist`() {
        val expected = mutableMapOf<String, Any>()
        val actual = mutableMapOf<String, Any>()
        for (recorded in Recorded.entries) {
            for (today in Today.entries) {
                val tenantId = if (today == Today.LINK_IN_T1) foreign else home
                val linkTenant = when (today) {
                    Today.LINK_IN_T2 -> foreign
                    Today.LINK_IN_T1 -> home
                    else -> tenantId
                }
                val target = welt.identity(tenantId = tenantId)
                val earlier = if (recorded == Recorded.SAME) target else welt.identity(tenantId = tenantId)
                val urheber = principal()
                when (today) {
                    Today.SAME -> welt.link(urheber, welt.service(target, tenantId), tenantId)
                    Today.OTHER -> welt.link(urheber, welt.identity(tenantId = tenantId), tenantId)
                    Today.NONE -> Unit
                    Today.LINK_IN_T2, Today.LINK_IN_T1 ->
                        welt.link(urheber, welt.identity(id = target, tenantId = linkTenant), linkTenant)
                }
                val actor = ActorRecord(urheber.issuer, urheber.principalId, earlier, earlier)

                val cell = "$recorded × $today"
                expected[cell] = recorded == Recorded.SAME || today == Today.SAME
                actual[cell] = cellOf { belongs(tenantId, actor, target) }
            }
        }
        assertEquals(expected, actual)
    }

    private fun cellOf(run: () -> Boolean): Any = try {
        run()
    } catch (e: ScopeViolation) {
        e.javaClass.simpleName
    } catch (e: BlfException) {
        e.code.name
    }

    /**
     * Jedes Glied der Personen des Urhebers trägt die Zugehörigkeit allein, während die übrigen auf eine andere Person
     * zeigen: die beim Auslösen festgehaltene `personId`, deren Identität heute einer anderen Person gehört; die heutige
     * Person der festgehaltenen Dienstidentität, deren Verantwortliche seit dem Auslösen wechselte; die Person einer
     * Zuordnung, deren Identität gelöscht ist.
     *
     * @spec SPEC-309 Nr. 3 h) weder beim Stand des Auslösens noch heute zur Person eines auslösenden Urhebers
     * @spec SPEC-348 Nr. 5 Personen eines ActorRecord, bei einer Zeile ohne Identität deren personId
     */
    @Test
    fun `jedes Glied der Personen des Urhebers trägt die Zugehörigkeit allein`() {
        val target = welt.identity()
        val other = welt.identity()

        val moved = principal()
        val movedService = welt.service(other)
        val byPersonId = ActorRecord(moved.issuer, moved.principalId, movedService, target)

        val changed = principal()
        val changedService = welt.service(target)
        val byIdentity = ActorRecord(changed.issuer, changed.principalId, changedService, other)

        val detached = principal()
        welt.detached(detached, target)
        val byFormerLink = ActorRecord(detached.issuer, detached.principalId, other, other)

        val none = ActorRecord(moved.issuer, "kein-glied", movedService, other)

        assertEquals(
            mapOf("personId" to true, "identityId" to true, "Zeile ohne Identität" to true, "keines" to false),
            mapOf(
                "personId" to cellOf { belongs(home, byPersonId, target) },
                "identityId" to cellOf { belongs(home, byIdentity, target) },
                "Zeile ohne Identität" to cellOf { belongs(home, byFormerLink, target) },
                "keines" to cellOf { belongs(home, none, target) },
            ),
        )
    }
}
