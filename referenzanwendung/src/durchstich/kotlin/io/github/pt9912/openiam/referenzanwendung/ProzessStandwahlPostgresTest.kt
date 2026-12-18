package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Assignment
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Audit
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/**
 * Standwahl am produktiven Prozessschritt gegen PostgreSQL mit aktivem Modell und der Zuweisungsschranke: das Beispiel
 * der Bedrohung aus LH-FA-50 g) mit den Prozessen des Referenzpakets. Ein Principal ohne Identität (P1) setzt die
 * Abteilung der Identität [ProzessRechteFixture.own] auf `vertrieb` (I1), danach setzt ihr eigener Principal (P2) sie
 * auf `berichte` (I2). Beide Instanzen laufen erst danach, in erzwungener Reihenfolge: Die andere wartet, bis die erste
 * endet. Dazu die Fallback-Probe mit einem eigenen Paket, dessen Befehlsfeld `identityId` ein Attribut liest.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessStandwahlPostgresTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_standwahl", ProzessRechteFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("prozess-standwahl-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * In beiden Reihenfolgen erhält P2 keine Rolle: I2 endet mit `OWN_ADVANTAGE_REJECTED`, I1 endet ohne Wirkung in
     * `FAILED`. Kein `PROCESS_STEP_SELECTION` entsteht, weil keine Instanz einen abweichenden Kandidaten anwendet.
     *
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 d)
     */
    @Test
    fun `das Beispiel endet in beiden Reihenfolgen ohne Zuweisung an P2`() {
        for (i1First in listOf(true, false)) {
            ProzessRechteFixture(url, "prozess-standwahl-$i1First", archive.archive()).use { test ->
                test.move(test.otherContext, test.own, "einkauf", "vorlauf")
                test.drain()
                test.move(test.otherContext, test.own, "vertrieb", "p1-vertrieb")
                test.move(test.operatorContext, test.own, "berichte", "p2-berichte")
                val (i1, i2) = test.running(DEFINITION, test.own)
                test.postpone(if (i1First) i2 else i1)
                test.drain()
                test.advance()
                test.drain()

                val state = test.state()
                assertEquals(emptyList<Assignment>(), state.assignments, "i1First=$i1First")
                assertEquals(listOf(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE")), state.audits)
                val changed = state.instances.filter { it.definition == DEFINITION }.map { it.status }.sorted()
                assertEquals(listOf("COMPLETED", "FAILED", "FAILED"), changed)
                assertEquals(emptyList<String>(), test.outcomes("PROCESS_STEP_SELECTION"))
            }
        }
    }

    /**
     * Fallback-Probe mit dem Paket [DELEGATION]: Die Prozessinstanz weist die Rolle der Identität aus `x_delegate` des
     * auslösenden Objekts zu. Vorlauf: P1 (ohne Identität) setzt `x_delegate` des Subjekts auf
     * [ProzessRechteFixture.own], die Instanz weist ihr die Rolle zu. Ereignis: P2 (Identität `own`) setzt `x_delegate`
     * auf eine dritte Identität D; Instanz I entsteht mit den Urhebern {P2}. Fremdänderung: P1 setzt `x_delegate`
     * zurück auf `own`; ihre Instanz wartet. I läuft danach: O nennt D, N nennt `own`, beide auf dem Weg `assign`, mit
     * verschiedenen Feldern. Die Urheber von N sind {P2, P1}; hinzugekommen ist P1 ohne Identität, also wirkt N. Ohne
     * die Prüfung auf eigene Vorteile wäre N `NO_EFFECT`, weil `own` die Rolle trägt; die Prüfung weist N ab, weil
     * `own` die Identität von P2 ist. Der Schritt fällt auf O zurück und weist D die Rolle mit den Urhebern {P2} zu.
     *
     * Der Commit von I gleicht dem Commit derselben Instanz ohne Fremdänderung, in der O allein wirkt: neue
     * Zuweisungen, `ROLE_ASSIGNMENT_CHANGE`, `RoleAssignmentChanged.v1`, `assignmentRevision` je Identität als Änderung
     * und als Zählerdatensatz nach dem Schritt (Existenz und Wert, ohne Datensatz `null`), Rechtezähler und Zähler der
     * Principal-Zuordnungen. Allein `PROCESS_STEP_SELECTION` mit `OWN_ADVANTAGE_FALLBACK` kommt hinzu.
     *
     * Grenze: Tresorreferenzen vergleicht der Fall nicht; die Komposition führt keine pseudonymisierten Attribute, und
     * in keinem der beiden Läufe entsteht eine.
     *
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `die Fallback-Probe gleicht der alleinigen Ausfuehrung von O`() {
        val probe = fallback("prozess-standwahl-fallback", foreign = true)
        val alone = fallback("prozess-standwahl-allein", foreign = false)

        assertEquals("COMPLETED", alone.commit.status)
        assertEquals(listOf(Triple("delegat", "ACTIVE", "RULE")), alone.commit.assignments)
        assertEquals(listOf(Audit("EXECUTED", null, "CREATE")), alone.commit.audits)
        assertTrue(
            alone.commit.revisions.any { it.first == "delegat" && it.second > 0 }, "assignmentRevision von delegat",
        )
        assertEquals(emptyList<String>(), alone.selections)
        assertEquals(alone.commit, probe.commit)
        assertEquals(listOf("EXECUTED"), probe.selections)
        assertTrue(probe.fallback, "PROCESS_STEP_SELECTION nennt OWN_ADVANTAGE_FALLBACK")
    }

    /**
     * Drei Ausgänge derselben Ausgangslage: Ein Principal ohne Identität setzt die Abteilung einer neuen Identität auf
     * `berichte`; ihre Instanz steht vor dem Schritt.
     * - Ist der vorhandene Herkunftsbeleg der Ereignisversion per SQL entfernt, endet die Instanz in `FAILED` mit einem
     *   `PROCESS_STEP_SELECTION`, das `PROVENANCE_MISSING` nennt.
     * - Ist die Identität regulär gelöscht, nachdem die Instanz auf `assign` steht, findet die Standwahl das auslösende
     *   Objekt nicht und der Schritt scheitert mit `EVALUATION_ERROR`: Die Instanz läuft nach einem gezählten Versuch
     *   weiter, ohne Auswahl.
     * - Ist der Eintrag der Outbox über `purgeSent` entfernt und der Beleg vorhanden, läuft der Schritt und weist der
     *   Identität die Rolle zu.
     * Keiner der beiden ersten Ausgänge schreibt eine Zuweisung an die Identität.
     *
     * @spec SPEC-401 Nr. 4 g)
     */
    @Test
    fun `fehlender Beleg, geloeschte Quellversion und entfernte Outbox haben je ihren Ausgang`() {
        fun prepared(name: String, test: ProzessRechteFixture): Pair<UUID, UUID> {
            val subject = test.create(test.operatorContext, "einkauf", "$name-anlage")
            test.drain()
            test.move(test.otherContext, subject, "berichte", "$name-berichte")
            return subject to test.running(DEFINITION, subject).single()
        }

        ProzessRechteFixture(url, "prozess-standwahl-beleg", archive.archive()).use { test ->
            val (subject, instance) = prepared("beleg", test)
            val version = test.triggerVersion(instance)
            assertNotNull(test.provenance(subject, version), "die Ereignisversion trägt ihren Beleg")
            test.dropProvenance(subject, version)
            assertNull(test.provenance(subject, version))
            test.drain()
            assertEquals("FAILED", test.instanceStatus(instance))
            assertEquals(1, test.payloads(SELECTION).count { it?.contains("PROVENANCE_MISSING") == true })
            assertTrue(test.state().assignments.none { it.identity == subject })
        }

        ProzessRechteFixture(url, "prozess-standwahl-geloescht", archive.archive()).use { test ->
            val (subject, instance) = prepared("geloescht", test)
            test.stepUntil(instance, "assign")
            test.remove(test.operatorContext, subject, "geloescht-entfernen")
            test.drain()
            val state = test.state()
            assertEquals(
                listOf("RUNNING" to 1L),
                state.instances.filter { it.definition == DEFINITION && it.subject == subject }
                    .map { it.status to it.attempts },
            )
            assertEquals("RUNNING", test.instanceStatus(instance))
            assertEquals(emptyList<String>(), test.outcomes(SELECTION))
            assertTrue(state.assignments.none { it.identity == subject })
        }

        ProzessRechteFixture(url, "prozess-standwahl-outbox", archive.archive()).use { test ->
            val (subject, instance) = prepared("outbox", test)
            assertTrue(test.purgeOutbox() > 0, "die Outbox führte Einträge")
            test.drain()
            assertEquals("COMPLETED", test.instanceStatus(instance))
            assertEquals(listOf("ACTIVE"), test.state().assignments.filter { it.identity == subject }.map { it.state })
        }
    }

    /** Der Commit einer Instanz: Unterschied der Stände vor und nach ihrem Schritt, Identitäten nach Namen. */
    private data class Commit(
        val status: String,
        val assignments: List<Triple<String, String, String>>,
        val audits: List<Audit>,
        val events: Int,
        val revisions: List<Pair<String, Long>>,
        val revisionRows: Map<String, List<Long?>>,
        val counters: Map<String, Long>,
    )

    /**
     * Ein Lauf: der [commit] der Instanz, die Ausgänge der in ihm geschriebenen `PROCESS_STEP_SELECTION` und ob eines
     * davon `OWN_ADVANTAGE_FALLBACK` nennt.
     */
    private data class Lauf(val commit: Commit, val selections: List<String>, val fallback: Boolean)

    private fun fallback(name: String, foreign: Boolean): Lauf =
        ProzessRechteFixture(url, name, archive.archive(), paket = DELEGATION).use { test ->
            val subject = test.create(test.operatorContext, "berichte", "subjekt")
            val delegate = test.create(test.operatorContext, "vertrieb", "delegat")
            test.delegate(test.otherContext, subject, test.own, "vorlauf")
            test.drain()
            check(test.state().assignments.map { it.identity } == listOf(test.own)) { "Vorlauf ohne Zuweisung an own" }
            test.delegate(test.operatorContext, subject, delegate, "ereignis")
            if (foreign) test.delegate(test.otherContext, subject, test.own, "fremd")
            val running = test.running(DELEGATION_DEFINITION, subject)
            check(running.size == if (foreign) 2 else 1) { "Instanzen $running" }
            val instance = running.first()
            if (foreign) test.postpone(running[1])
            val before = test.state()
            val countersBefore = test.counters()
            val selectionsBefore = test.outcomes(SELECTION).size
            test.drain()
            val after = test.state()
            val countersAfter = test.counters()
            val names = mapOf(test.own to "own", delegate to "delegat", subject to "subjekt")
            Lauf(
                Commit(
                    test.instanceStatus(instance),
                    (after.assignments - before.assignments.toSet()).map {
                        Triple(names[it.identity] ?: it.identity.toString(), it.state, it.origin)
                    },
                    after.audits.drop(before.audits.size),
                    after.events.size - before.events.size,
                    (before.revisions.keys + after.revisions.keys).map { id ->
                        (names[id] ?: "andere") to (after.revisions[id] ?: 0) - (before.revisions[id] ?: 0)
                    }.filter { it.second != 0L }.sortedWith(compareBy({ it.first }, { it.second })),
                    (names.keys + after.revisions.keys).groupBy { names[it] ?: "andere" }
                        .mapValues { (_, ids) -> ids.map { after.revisions[it] }.sortedBy { it ?: -1 } },
                    (countersBefore.keys + countersAfter.keys).associateWith { key ->
                        (countersAfter[key] ?: 0) - (countersBefore[key] ?: 0)
                    },
                ),
                test.outcomes(SELECTION).drop(selectionsBefore),
                test.payloads(SELECTION).drop(selectionsBefore).any { it?.contains("OWN_ADVANTAGE_FALLBACK") == true },
            )
        }

    private companion object {
        const val DEFINITION = "rolle_bei_aenderung"
        const val DELEGATION_DEFINITION = "rolle_an_delegat"
        const val SELECTION = "PROCESS_STEP_SELECTION"

        /** Regel `in_berichte` und ein Prozess, der die Rolle der Identität aus `x_delegate` zuweist. */
        val DELEGATION = """
            {
              "formatVersion": "1",
              "packageId": "delegat",
              "version": "1.0.0",
              "metadata": {"beschreibung": "Die Rolle berichte geht an die Identitaet aus x_delegate"},
              "schemaRefs": ["identity"],
              "rules": [
                {
                  "ruleId": "in_berichte", "typeId": "identity",
                  "when": {"op": "eq", "args": [
                    {"op": "attr", "source": "resource", "name": "x_department"},
                    {"op": "literal", "type": "TEXT", "value": "berichte"}
                  ]},
                  "effect": {"kind": "DECIDE", "decision": "BERICHTE", "explanation": "Abteilung ist berichte"}
                }
              ],
              "processes": [
                {
                  "id": "$DELEGATION_DEFINITION",
                  "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "UPDATED"},
                  "steps": [
                    {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "in_berichte"},
                    {"stepId": "route", "type": "BRANCH", "on": "check", "then": "assign", "otherwise": "END"},
                    {"stepId": "assign", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
                      "identityId": {"op": "attr", "source": "resource", "name": "x_delegate"},
                      "roleId": {"op": "literal", "type": "UUID", "value": "${ProzessRechteFixture.ROLE}"}
                    }}
                  ]
                }
              ]
            }
        """.trimIndent().toByteArray()
    }
}
