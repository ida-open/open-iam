package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AssignmentState
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityMembershipChange
import io.github.pt9912.openiam.blf.api.IdentityPersonChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedAssignmentChange
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRecordChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PlannedRoleChange
import io.github.pt9912.openiam.blf.api.PrincipalIdentityChange
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.RecordLinks
import io.github.pt9912.openiam.blf.api.RecordState
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RightsAccessException
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.RightsCheckContext
import io.github.pt9912.openiam.blf.api.RoleState
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Assignment
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Audit
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/**
 * Zuweisungsschranke und Entzug am Prozessbefehl gegen PostgreSQL mit aktivem Modell (LH-FA-50 g) und h)): Die
 * Verarbeitung weist der Identität eines fremden Auslösers die Rolle zu und keiner Identität der auslösenden Person;
 * sie beendet eine fremde Zuweisung und keine, deren Ende ein Verbot gegen die auslösende Person aufhebt. Zuweisungs-
 * und Entzugsfall prüfen Zuweisung, Relation `role_assignment`, `RoleAssignmentChanged.v1`, Audit, Instanz, Meldung an
 * den Sollzustand und `assignmentRevision`. Die Wiederholung läuft denselben Schritt mit derselben `commandId` erneut
 * und vergleicht den ganzen Stand samt Meldungen; der Rollback prüft alles außer der Meldung, die dort scheitert. Die
 * Erlaubnis prüft den Ausgang des Beendens; Ausnahme und Verlängern im Kontext `PROCESSING` prüfen das Ergebnis des
 * Rechtevergleichs.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessRechtePostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_rechte", ProzessRechteFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("prozess-rechte-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    private fun fixture(name: String, forbidden: String = Basiskomposition.REPORTS_READ, hold: Boolean = false) =
        ProzessRechteFixture(url, name, archive.archive(), forbidden, hold)

    private companion object {
        val AT: Instant = Instant.parse("2099-01-01T00:00:00Z")
    }

    @Test
    fun `die Verarbeitung weist einer fremden Identitaet die Rolle zu, der eigenen nicht`() {
        fixture("prozess-zuweisung").use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val allowed = test.state()
            assertEquals(listOf(Assignment(other, "ACTIVE", null, "RULE")), allowed.assignments)
            assertEquals(listOf(other), allowed.relations)
            assertEquals(1, allowed.events.size)
            assertEquals(listOf(Audit("EXECUTED", null, "CREATE")), allowed.audits)
            assertEquals(listOf(listOf(other)), test.reported)
            assertEquals(1L, allowed.revisions[other])

            test.move(test.operatorContext, test.own, "berichte", "eigene-abteilung")
            test.drain()
            val rejected = test.state()
            assertEquals(allowed.assignments, rejected.assignments)
            assertEquals(allowed.relations, rejected.relations)
            assertEquals(allowed.events, rejected.events)
            assertEquals(listOf(listOf(other)), test.reported)
            assertEquals(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE"), rejected.audits.last())
            val instance = rejected.instances.single { it.subject == test.own }
            assertEquals(listOf("rolle_bei_aenderung", "FAILED", 1L), listOf(instance.definition, instance.status,
                instance.attempts))
            assertEquals(null, rejected.revisions[test.own], "die Abweisung rollt assignmentRevision zurück")
        }
    }

    @Test
    fun `die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt`() {
        fixture("prozess-entzug").use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.move(test.otherContext, test.own, "berichte", "fremde-abteilung")
            test.drain()
            val assigned = test.state()
            assertEquals(setOf(other, test.own), assigned.assignments.map { it.identity }.toSet())
            assertTrue(assigned.assignments.all { it.state == "ACTIVE" })

            test.move(test.operatorContext, other, "vertrieb", "entzug-fremd")
            test.drain()
            val ended = test.state()
            assertEquals(setOf(Assignment(other, "ENDED", "REVOKED", "RULE"), Assignment(test.own, "ACTIVE", null, "RULE")),
                ended.assignments.toSet())
            assertEquals(listOf(test.own), ended.relations)
            assertEquals(Audit("EXECUTED", null, "END"), ended.audits.last())
            assertEquals(assigned.events.size + 1, ended.events.size)
            assertEquals(setOf(listOf(other), listOf(test.own)), test.reported.take(2).toSet())
            assertEquals(listOf(listOf(other)), test.reported.drop(2))
            assertEquals(checkNotNull(assigned.revisions[other]) + 1, ended.revisions[other])

            test.move(test.operatorContext, test.own, "vertrieb", "entzug-eigen")
            test.drain()
            val rejected = test.state()
            assertEquals(ended.assignments, rejected.assignments)
            assertEquals(ended.relations, rejected.relations)
            assertEquals(ended.events, rejected.events)
            assertEquals(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "END"), rejected.audits.last())
            val own = rejected.instances.filter { it.subject == test.own }
            assertEquals(listOf("COMPLETED", "FAILED"), own.map { it.status }.sorted())
            assertEquals(1L, own.single { it.status == "FAILED" }.attempts, "ohne Wiederholung")
            assertEquals(ended.revisions, rejected.revisions)
            assertEquals(3, test.reported.size)
        }
    }

    @Test
    fun `eine Erlaubnis mit dem Berechtigungsnamen der Rolle ist kein Verbot, die eigene Zuweisung endet`() {
        fixture("prozess-erlaubnis", forbidden = "reports.export").use { test ->
            test.move(test.otherContext, test.own, "berichte", "fremde-abteilung")
            test.drain()
            assertEquals(listOf(Assignment(test.own, "ACTIVE", null, "RULE")), test.state().assignments)

            test.move(test.operatorContext, test.own, "vertrieb", "entzug-eigen")
            test.drain()
            val ended = test.state()
            assertEquals(listOf(Assignment(test.own, "ENDED", "REVOKED", "RULE")), ended.assignments)
            assertEquals(Audit("EXECUTED", null, "END"), ended.audits.last())
            assertTrue(ended.instances.all { it.status == "COMPLETED" })
        }
    }

    @Test
    fun `im Kontext PROCESSING ist das Verlaengern einer Zuweisung mit erlaubtem Berechtigungsnamen kein Beenden`() {
        fixture("prozess-verlaengern", forbidden = "reports.export").use { test ->
            val before = AssignmentState(test.own, ProzessRechteFixture.ROLE.toString(), AT, AT.plus(Duration.ofDays(1)),
                ended = false)
            val longer = before.copy(validTo = AT.plus(Duration.ofDays(30)))
            val change = RightsChange(
                AT, RightsCheckContext.PROCESSING, PlannedChange(emptyList(), emptyList()), emptyList(),
                listOf(PlannedAssignmentChange("verlaengern", before, longer)), emptyList(),
                IdentityMembershipChange(emptyList(), emptyList()), null, null,
            )
            assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE), test.checkRights(change, listOf(test.operatorRecord)))
            val end = change.copy(assignments = listOf(PlannedAssignmentChange("verlaengern", before, before.copy(ended = true))))
            assertEquals(RightsCheck.Allow(setOf(0)), test.checkRights(end, listOf(test.operatorRecord)), "Beenden allein")
        }
    }

    @Test
    fun `im Kontext PROCESSING laesst der Rechtevergleich allein das Beenden zu`() {
        fixture("prozess-ausnahme").use { test ->
            val identity = UUID.randomUUID()
            val before = AssignmentState(identity, ProzessRechteFixture.ROLE.toString(), AT, null, ended = false)
            val end = PlannedAssignmentChange("beenden", before, before.copy(ended = true))
            val relation = RelationRef("identity_manager", identity, test.own)
            val base = RightsChange(
                AT, RightsCheckContext.PROCESSING, PlannedChange(emptyList(), emptyList()), emptyList(), listOf(end),
                emptyList(), IdentityMembershipChange(emptyList(), emptyList()), null, null,
            )
            assertEquals(RightsCheck.Allow(emptySet()), test.checkRights(base))

            val identityObject = ObjectInstance(test.tenant, identity, "identity", "1", 1, emptyMap())
            val variants = mapOf(
                "Relation" to base.copy(planned = PlannedChange(emptyList(),
                    listOf(PlannedRelationChange(relation, null, RelationState(dormant = false))))),
                "Objekt" to base.copy(planned = PlannedChange(listOf(PlannedObjectChange(null, identityObject)),
                    emptyList())),
                "Rolle" to base.copy(roles = listOf(PlannedRoleChange("rolle", null, RoleState(setOf("x"), emptyList())))),
                "Vermerk" to base.copy(records = listOf(PlannedRecordChange(RecordKind.ASSIGNMENT, "vermerk", null,
                    RecordState(emptyMap(), RecordLinks())))),
                "neue Zuweisung" to base.copy(assignments = listOf(end, PlannedAssignmentChange("neu", null, before))),
                "Zuordnung" to base.copy(identityMembership = IdentityMembershipChange(
                    listOf(IdentityPersonChange(identity, null, test.own)), emptyList())),
                "Principal-Zuordnung" to base.copy(identityMembership = IdentityMembershipChange(emptyList(),
                    listOf(PrincipalIdentityChange(Actor("https://idp.example", "dritter"), null, identity)))),
                "schon beendet" to base.copy(assignments = listOf(
                    PlannedAssignmentChange("beendet", before.copy(ended = true), before.copy(ended = true)))),
                "Anfrage" to base.copy(excludedRequestId = "anfrage"),
                "Ausnahme" to base.copy(accessException = RightsAccessException(identity, relation, emptySet())),
            )
            for ((name, change) in variants) {
                assertEquals(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE), test.checkRights(change), name)
            }
        }
    }

    @Test
    fun `derselbe Schritt mit derselben commandId hat keine zweite Wirkung`() {
        fixture("prozess-wiederholung", hold = true).use { test ->
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val assigned = test.state()
            assertEquals(listOf(Assignment(other, "ACTIVE", null, "RULE")), assigned.assignments)
            assertEquals(1L, assigned.revisions[other])

            test.repeat("rolle_bei_anlage", other, "assign")
            assertEquals(assigned, test.state())
            assertEquals(listOf(listOf(other)), test.reported)

            test.move(test.operatorContext, other, "vertrieb", "entzug")
            test.drain()
            val ended = test.state()
            assertEquals(listOf(Assignment(other, "ENDED", "REVOKED", "RULE")), ended.assignments)
            assertEquals(2L, ended.revisions[other])

            test.repeat("rolle_bei_aenderung", other, "revoke")
            assertEquals(ended, test.state())
            assertEquals(listOf(listOf(other), listOf(other)), test.reported)
        }
    }

    @Test
    fun `ein scheiternder Mitschreiber rollt Zuweisung, Relation, Revision, Ereignis und Audit zurueck`() {
        fixture("prozess-rollback").use { test ->
            test.failNext = true
            val other = test.create(test.operatorContext, "berichte", "anlage-fremd")
            test.drain()
            val failed = test.state()
            assertEquals(emptyList<Assignment>(), failed.assignments)
            assertEquals(emptyList<UUID>(), failed.relations)
            assertEquals(emptyList<String>(), failed.events)
            assertEquals(emptyList<Audit>(), failed.audits)
            assertEquals(null, failed.revisions[other])
            assertEquals("RUNNING", failed.instances.single().status)

            test.advance()
            test.drain()
            val done = test.state()
            assertEquals(listOf(Assignment(other, "ACTIVE", null, "RULE")), done.assignments)
            assertEquals(listOf(other), done.relations)
            assertEquals(1, done.events.size)
            assertEquals(1L, done.revisions[other])
        }
    }
}
