package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ProcessNext
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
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
 * endet. Dazu die Fallback-Probe mit einem eigenen Paket, dessen Befehlsfeld `identityId` ein Attribut liest, und K-1
 * mit einem eigenen Paket, dessen Prozess auf ein Ereignis wartet.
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
     * In beiden Reihenfolgen erhält P2 keine Rolle: I2 endet mit `OWN_ADVANTAGE_REJECTED`. I1 lief den Regelschritt auf
     * `berichte`; ihr N-Befehl beträfe P2, also wirkt O und wechselt den Weg nach `revoke`: Zahl 1 und Rückwechsel an
     * `route`. Auch `revoke` nennt P2 und wirkt mit O, bei derselben gesperrten Version: Allein der Wechsel an `route`
     * legt die Folgeinstanz zum Ereignis von P2 an und nennt sie im Auswahl-Audit; `revoke` findet sie über ihren
     * Anlageschlüssel, legt keine zweite an und nennt keine. Die Folgeinstanz endet mit `OWN_ADVANTAGE_REJECTED`.
     *
     * @spec SPEC-401 Nr. 4 c)
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     */
    @Test
    fun `das Beispiel wechselt in beiden Reihenfolgen ohne Zuweisung an P2`() {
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
                assertEquals(1L to "COMPLETED", test.wege(i1).let { it.first to it.third }, "i1First=$i1First")
                assertTrue(test.wege(i1).second.contains("\"fromTarget\":\"assign\""), test.wege(i1).second)
                val rejected = Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE")
                assertEquals(listOf(rejected, rejected), state.audits, "i1First=$i1First")
                val changed = state.instances.filter { it.definition == DEFINITION }.map { it.status }.sorted()
                assertEquals(listOf("COMPLETED", "COMPLETED", "FAILED", "FAILED"), changed)
                val folge = test.followUps(i1)
                val selections = test.payloads(SELECTION).map { it?.replace(" ", "") }
                assertEquals(1, folge.size, "eine Folgeinstanz je Elterninstanz und Ereignis")
                assertTrue(selections[0]?.contains("\"branchStepId\":\"route\"") == true, "$selections")
                assertTrue(selections[0]?.contains("\"followUpInstanceId\":\"${folge.single()}\"") == true,
                    "$selections")
                assertTrue(selections[1]?.contains("\"stepId\":\"revoke\"") == true, "$selections")
                assertTrue(selections[1]?.contains("followUpInstanceId") == false, "$selections")
                assertEquals(2, selections.count { it?.contains("ADDED_IDENTITY") == true }, "$selections")
            }
        }
    }

    /**
     * K-1 nach `SPEC-401` Nr. 4 h) am produktiven `advance`, mit dem Paket [K1]. Y trägt die Rolle aus der Anlage.
     * P1 (ohne Identität) setzt `x_delegate` von [ProzessRechteFixture.own] (X, in `vertrieb`) auf Y (I1), danach setzt
     * P2 (Identität X) X auf `berichte` (I2). I1 läuft den Regelschritt auf `berichte`; an `n_first` wählt die Wahl N
     * (Y ist keine hinzugekommene Identität) und beendet Ys Rolle. Nach dem verbrauchten Ereignis von P1 beträfe der
     * N-Befehl `n_cmd` X, die mit P2 hinzugekommen ist; O wirkt und endet an `route` ohne Befehl. Der Commit dieses
     * Wechsels legt die Folgeinstanz zur Version von P2 an, genau einmal, und schreibt Zahl 1 und den Rückwechsel. In
     * beiden Aufrufreihenfolgen von I1 und I2 bleibt Ys Rolle beendet und X ohne Rolle; ein weiterer Aufruf von I1
     * legt keine zweite Folgeinstanz an.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 f)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `K-1 wechselt nach dem Warteereignis ohne Befehl und legt die Folgeinstanz einmal an`() {
        for (i1First in listOf(true, false)) {
            ProzessRechteFixture(url, "prozess-standwahl-k1-$i1First", archive.archive(), paket = K1).use { test ->
                val y = test.create(test.operatorContext, "berichte", "y")
                val z = test.create(test.operatorContext, "vertrieb", "z")
                test.drain()
                check(test.state().assignments.map { it.identity to it.state } == listOf(y to "ACTIVE")) {
                    "Vorlauf ohne Rolle von Y"
                }
                test.delegate(test.otherContext, test.own, y, "p1-delegat")
                test.move(test.operatorContext, test.own, "berichte", "p2-berichte")
                val (i1, i2) = test.running(K1_DEFINITION, test.own)
                if (i1First) {
                    test.postpone(i2)
                } else {
                    test.postpone(i1)
                    test.drain()
                    test.advance()
                }
                val ref = test.ref(i1)
                while (test.app.processSteps.advance(ref).next == ProcessNext.CONTINUE) continue
                assertEquals("RUNNING", test.instanceStatus(i1), "i1First=$i1First")
                assertEquals(emptyList<UUID>(), test.followUps(i1))
                test.move(test.otherContext, z, "einkauf", "p1-warteereignis")
                test.processEvents()
                assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next, "Ereignis verbraucht")
                assertEquals(0L, test.wege(i1).first)

                assertEquals(ProcessNext.DONE, test.app.processSteps.advance(ref).next)

                val folge = test.followUps(i1)
                assertEquals(1, folge.size, "i1First=$i1First")
                val (changes, returns, status) = test.wege(i1)
                assertEquals(1L to "COMPLETED", changes to status)
                assertTrue(returns.contains("\"branchId\":\"route\"") && returns.contains("\"fromTarget\":\"n_first\""),
                    returns)
                val selections = test.payloads(SELECTION).map { it?.replace(" ", "") }
                assertEquals(1, selections.count { it?.contains("FOREIGN_CHANGE") == true }, "$selections")
                assertEquals(1, selections.count {
                    it?.contains("ADDED_IDENTITY") == true && it.contains("\"branchStepId\":\"route\"") &&
                        it.contains(folge.single().toString())
                }, "$selections")

                assertEquals(ProcessNext.DONE, test.app.processSteps.advance(ref).next)
                test.advance()
                test.drain()

                val state = test.state()
                assertTrue(state.assignments.none { it.identity == y && it.state == "ACTIVE" }, "i1First=$i1First")
                assertTrue(state.assignments.none { it.identity == test.own }, "i1First=$i1First")
                assertEquals(folge, test.followUps(i1))
            }
        }
    }

    /** @spec SPEC-402 Nr. 7 k) Auch die fachlichen Stände des zuvor angelegten Subjekts behalten ihre Urheber. */
    @Test
    fun `die historische Anlageursache bleibt bei der späteren fremden Delegation wirksam`() {
        ProzessRechteFixture(url, "prozess-delegation-anlageursache", archive.archive(), paket = DELEGATION).use { test ->
            val subject = test.create(test.operatorContext, "berichte", "subjekt")
            test.create(test.operatorContext, "vertrieb", "delegat")
            val before = test.state()
            test.delegate(test.otherContext, subject, test.own, "vorlauf")
            test.drain()
            val after = test.state()
            assertEquals(before.assignments, after.assignments)
            assertEquals(before.relations, after.relations)
            assertEquals(before.events, after.events)
            assertEquals(before.revisions, after.revisions)
            assertEquals(emptyList<List<UUID>>(), test.reported)
            assertEquals(listOf(Audit("REJECTED", "OWN_ADVANTAGE_REJECTED", "CREATE")), after.audits - before.audits)
            val instance = after.instances.single { it.subject == subject }
            assertEquals("FAILED", instance.status)
            assertEquals(1L, instance.attempts)
        }
    }

    /**
     * Fallback-Probe mit dem Paket [DELEGATION]: Die Prozessinstanz weist die Rolle der Identität aus `x_delegate` des
     * auslösenden Objekts zu. P1 (ohne Identität) legt Subjekt und spätere Identität von P2 regulär an. Vorlauf: P1
     * setzt `x_delegate` des Subjekts auf [ProzessRechteFixture.own], die Instanz weist ihr die Rolle zu. Ereignis: P2 (Identität `own`) setzt `x_delegate`
     * auf eine dritte Identität D; Instanz I entsteht mit den Urhebern {P2}. Fremdänderung: P1 setzt `x_delegate`
     * zurück auf `own`; ihre Instanz wartet. I läuft danach: O nennt D, N nennt `own`, beide auf dem Weg `assign`, mit
     * verschiedenen Feldern. Die Urheber von N sind {P2, P1}; hinzugekommen ist P1 ohne Identität, also wirkt N. Ohne
     * die Prüfung auf eigene Vorteile wäre N `NO_EFFECT`, weil `own` die Rolle trägt; die Prüfung weist N ab, weil
     * `own` die Identität von P2 ist. Der Schritt fällt auf O zurück und weist D die Rolle zu.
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
     * - Ist die Identität samt Versionen im Speicher gelöscht, nachdem die Instanz auf `assign` steht, findet die
     *   Standwahl das auslösende Objekt nicht und der Schritt scheitert mit `EVALUATION_ERROR`: Die Instanz läuft nach
     *   einem gezählten Versuch weiter, ohne Auswahl.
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
            test.remove(subject)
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

    /**
     * Eine Eigenkopie nimmt einen zwischenzeitlich geänderten Identitätsbezug auf. Die zweite Schreibung markiert
     * allein das auf der Ereignisgrundlage belegte Ziel. Das mitkopierte Literal ist dort am Branch sichtbar.
     * Beim Entfernen des Kopiebelegs endet die Instanz vor der Markierung und der Folgeanlage.
     *
     * @spec SPEC-401 Nr. 4 a)
     * @spec SPEC-401 Nr. 4 b)
     * @spec SPEC-401 Nr. 4 g)
     * @spec SPEC-401 Nr. 4 h)
     * @spec SPEC-441 Nr. 4 f) (3)
     */
    @Test
    fun `Eigenkopie behaelt die Fremdherkunft bis zur Auswahl des naechsten Befehls`() {
        for (missing in listOf(false, true)) {
            ProzessRechteFixture(url, "prozess-eigenkopie-$missing", archive.archive(), paket = ProzessEigenwirkungPakete.EIGENKOPIE).use { test ->
                val subject = test.create(test.otherContext, "quelle", "quelle")
                val original = test.create(test.otherContext, "ziel", "ziel")
                test.copyInput(test.otherContext, subject, original)
                val parent = test.running("eigenkopie", subject).single()
                test.delegate(test.operatorContext, subject, test.own, "fremde-aenderung")
                val ref = test.ref(parent)
                assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
                val version = test.objectState(subject)
                assertEquals(TypedValue.Text(test.own.toString()), version.properties["x_copy"])
                assertEquals(TypedValue.Text("belegt"), version.properties["x_marker"])
                val provenance = checkNotNull(test.provenance(subject, version.version))
                assertTrue(provenance.contains(parent.toString()))
                assertTrue(provenance.contains("x_delegate"))
                if (missing) test.removeCopyProof(subject, version.version)
                repeat(4) {
                    if (test.instanceStatus(parent) == "RUNNING") test.app.processSteps.advance(ref)
                }
                val marked = test.objectState(original).properties["x_marker"]
                val selections = test.payloads(SELECTION).map { it.orEmpty() }
                if (missing) {
                    assertEquals("FAILED", test.instanceStatus(parent))
                    assertEquals(null, marked)
                    assertTrue(selections.any { it.contains("PROVENANCE_MISSING") })
                    assertTrue(test.followUps(parent).isEmpty())
                } else {
                    assertEquals("COMPLETED", test.instanceStatus(parent))
                    assertEquals(TypedValue.Text("verstanden"), marked)
                    assertTrue(selections.any { it.contains("ADDED_IDENTITY") })
                    assertEquals(1, test.followUps(parent).size)
                }
                assertEquals(null, test.objectState(test.own).properties["x_marker"])
            }
        }
    }

    /**
     * Die reine Prüfrolle trägt keine Berechtigung. Der produktive Rollenhandler weist sie nach der Eigenkopie dem
     * ausgelesenen Delegaten zu. Ohne weitere Änderung ist dies das Ereignisziel, nach der Änderung der neue Delegat.
     * Beide Delegaten sind unabhängige Testidentitäten. Die gespeicherten Zuweisungen nennen genau den Empfänger.
     * Regelentscheidung und Ausführungsaudit ordnen diese Zuweisung dem gespeicherten Kandidaten der Instanz zu.
     * Die gespeicherten Urheber folgen der unabhängig aus der gebundenen Prozessgrundlage und der regulären
     * tatsächlich geschriebenen Versionsherkunft bestimmten Ursachensammlung. Die geänderte Kopie belegt die
     * zuvor am regulären Eingang beobachtete Version und die Position `x_delegate`. Der Schreibbeleg enthält
     * jeweils die geänderte literale Markierung ohne Leseposition; eine fachlich gleiche gewöhnliche Kopie
     * ist nach SPEC-441 Nr. 4 f) keine geänderte Position.
     *
     * @spec LH-FA-04 Happy Teil: Ereignisinstanz, fällige Schritte und gespeicherter Abschluss
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung) Teil: zulässige Zuweisung und gebundene Urheber nach g)
     * @spec SPEC-401 Nr. 4 i)
     * @spec SPEC-401 Nr. 4 a)
     * @spec SPEC-401 Nr. 4 b)
     * @spec SPEC-401 Nr. 4 h)
     * @spec SPEC-441 Nr. 4 f) (3)
     */
    @Test
    fun `die gueltige Zuweisung folgt nach Eigenkopie dem ausgewaehlten Delegaten`() {
        for (change in listOf(false, true)) {
            ProzessRechteFixture(url, "prozess-eigenrolle-$change", archive.archive(),
                paket = ProzessEigenwirkungPakete.EIGENKOPIE_ROLLE, rolePermissions = emptyList()).use { test ->
                val subject = test.create(test.otherContext, "quelle", "quelle")
                val original = test.create(test.otherContext, "ziel-eins", "eins")
                val other = test.create(test.otherContext, "ziel-zwei", "zwei")
                test.copyInput(test.otherContext, subject, original)
                val parent = test.running("eigenkopie", subject).single()
                val startingCauses = test.instanceCauses(parent)
                val startAndVersion = if (change) {
                    test.delegate(test.otherContext, subject, other, "delegat")
                    val source = test.versionCauses(subject, test.objectState(subject).version)
                    CauseSet.of(
                        startingCauses.origins + source.origins, startingCauses.actors + source.actors,
                        startingCauses.unknown || source.unknown,
                    )
                } else startingCauses
                val expected = if (change) other else original
                val input = test.objectState(subject)
                val expectedCopy = TypedValue.Text(expected.toString())
                assertEquals(change, input.properties["x_copy"] != expectedCopy)
                val ref = test.ref(parent)
                assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
                val state = test.objectState(subject)
                assertEquals(expectedCopy, state.properties["x_copy"])
                assertEquals(TypedValue.Text("belegt"), state.properties["x_marker"])
                assertCopyProvenance(test.processWrite(subject, state.version), parent, subject, input.version, change)
                val expectedCauses = assignmentInputCauses(test, startAndVersion, subject, expected)
                repeat(4) {
                    if (test.instanceStatus(parent) == "RUNNING") test.app.processSteps.advance(ref)
                }
                assertEquals("COMPLETED", test.instanceStatus(parent))
                val commit = test.state()
                assertEquals(listOf(Assignment(expected, "ACTIVE", null, "RULE")), commit.assignments)
                assertEquals(expectedCauses, test.assignmentCauses(expected))
                val expectedCandidate = if (change) "N" else "O"
                assertEquals(expectedCandidate to expected, test.assignedCandidate(parent))
                assertEquals(listOf(expected), test.reported.flatten())
                val selections = test.payloads(SELECTION).map { it.orEmpty().replace(" ", "") }
                    .filter { it.contains("\"stepId\":\"wirken\"") }
                if (change) {
                    val selected = selections.single()
                    assertTrue(selected.contains("FOREIGN_CHANGE") && selected.contains("\"candidate\":\"N\""), selected)
                } else {
                    assertTrue(selections.isEmpty(), selections.toString())
                }
            }
        }
    }

    private fun assertCopyProvenance(
        write: Map<*, *>, parent: UUID, subject: UUID, inputVersion: Long, change: Boolean,
    ) {
        assertEquals(parent.toString(), write["instanceId"])
        assertEquals("kopieren", write["stepId"])
        val expectedFields = buildSet {
            add(mapOf("attributeId" to "x_marker", "reads" to emptyList<Any>(),
                "decisions" to emptyList<Any>(), "branches" to emptyList<Any>()))
            if (change) {
                val read = mapOf("typeId" to "identity", "objectId" to subject.toString(),
                    "version" to inputVersion, "attributeId" to "x_delegate")
                add(mapOf("attributeId" to "x_copy", "reads" to listOf(read),
                    "decisions" to emptyList<Any>(), "branches" to emptyList<Any>()))
            }
        }
        val fields = write["fields"] as List<*>
        assertEquals(expectedFields.size, fields.size)
        assertEquals(expectedFields, fields.toSet())
    }

    /** Die Ursachensammlung nimmt die tatsächlich gelesenen Eingangsstände vor der regulären Zuweisung auf. */
    private fun assignmentInputCauses(
        test: ProzessRechteFixture, initial: CauseSet, subject: UUID, identity: UUID,
    ): CauseSet {
        val role = ProzessRechteFixture.ROLE
        val stands = listOf(StandKey.Position("identity", subject, "x_copy"),
            StandKey.Position("identity", subject, "x_marker"), StandKey.Position("identity", identity),
            StandKey.Position("role", role), StandKey.Assignments(identity, role))
        val causes = stands.map(test::standCause) + initial
        return CauseSet.of(causes.flatMap { it.origins }.toSet(), causes.flatMap { it.actors }.toSet(),
            causes.any { it.unknown })
    }

    /**
     * Die Instanz wechselt bei `wahl` auf den Ereignisweg zurück. Sie ändert dort ein vom Branch gelesenes Textfeld.
     * Das Replay der Änderung und eine neue Fremdversion außerhalb der Branch-Regel erhalten die gespeicherte Grenze.
     *
     * @spec SPEC-401 Nr. 4 e)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Eigenwirkung Replay und irrelevante Fremdversion erhalten die gespeicherte Rueckwechselgrenze`() {
        ProzessRechteFixture(url, "prozess-eigengrenze", archive.archive(), paket = ProzessEigenwirkungPakete.EIGENGRENZE).use { test ->
            val subject = test.create(test.otherContext, "vertrieb", "quelle")
            test.copyInput(test.otherContext, subject, test.own, marker = "eins")
            val parent = test.running("eigengrenze", subject).single()
            val ref = test.ref(parent)
            test.move(test.operatorContext, subject, "berichte", "abteilung")
            val through = test.objectState(subject).version
            assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
            assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
            val (path, boundary, _) = test.wege(parent)
            assertEquals(1L, path)
            assertTrue(boundary.contains("\"fromTarget\":\"rechts\"") &&
                boundary.contains("\"throughObjectVersion\":$through"), boundary)

            assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
            val own = test.objectState(subject)
            assertEquals(TypedValue.Text("zwei"), own.properties["x_marker"])
            assertTrue(checkNotNull(test.provenance(subject, own.version)).contains(parent.toString()))
            val selected = test.payloads(SELECTION).size
            test.replayStep(parent, "links", "fertig")
            assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
            assertEquals(own.version, test.objectState(subject).version)
            assertEquals(selected, test.payloads(SELECTION).size)
            test.delegate(test.otherContext, subject, subject, "irrelevant")
            assertEquals(ProcessNext.DONE, test.app.processSteps.advance(ref).next)
            assertEquals(Triple(path, boundary, "COMPLETED"), test.wege(parent))
            assertTrue(test.payloads(SELECTION).last().orEmpty().contains("RETURN_LIMIT"))
            assertTrue(test.state().assignments.isEmpty())
        }
    }

    /**
     * Ein nur auf N erreichter Schritt schreibt ein Literal an den Auslöser. Beim Rückwechsel liest der gemeinsame
     * Befehl wieder den Ereigniswert und markiert allein das auf O belegte Ziel.
     *
     * @spec SPEC-401 Nr. 4 a)
     * @spec SPEC-401 Nr. 4 h)
     */
    @Test
    fun `Literal des nur auf N erreichten Schreibschritts bleibt aus dem Ereignisstand`() {
        ProzessRechteFixture(url, "prozess-literal-n", archive.archive(), paket = ProzessEigenwirkungPakete.N_LITERAL).use { test ->
            val subject = test.create(test.otherContext, "quelle", "quelle")
            test.copyInput(test.otherContext, subject, subject, marker = "ereignis")
            val parent = test.running("literal", subject).single()
            val ref = test.ref(parent)
            test.delegate(test.operatorContext, subject, test.own, "fremde-aenderung")
            assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
            assertEquals(ProcessNext.CONTINUE, test.app.processSteps.advance(ref).next)
            assertEquals(TypedValue.Text("belegt"), test.objectState(subject).properties["x_marker"])

            repeat(4) {
                if (test.instanceStatus(parent) == "RUNNING") test.app.processSteps.advance(ref)
            }
            assertEquals("COMPLETED", test.instanceStatus(parent))
            assertEquals(TypedValue.Text("ereignis"), test.objectState(subject).properties["x_marker"])
            assertEquals(null, test.objectState(test.own).properties["x_marker"])
            assertTrue(test.payloads(SELECTION).any { it.orEmpty().contains("ADDED_IDENTITY") })
            assertTrue(test.state().assignments.isEmpty())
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

    /**
     * V1 und V2: Beim Ereignis ist das berechnete `x_display_name` „nein“, danach wird es unbestimmt, bevor der Befehl
     * bzw. schon der `EVALUATE_RULE` fällig ist. Die Rolle endet einmal, ohne gescheiterten Versuch, und jede Auswahl
     * nennt den Stand des Ereignisses mit `UNDETERMINED_ATTRIBUTE`.
     *
     * @spec SPEC-401 Nr. 4 a) (7)
     * @spec SPEC-401 Nr. 4 h) neuntens
     * @spec SPEC-123 Auswahl eines Prozessschritts
     */
    @Test
    fun `ein nach dem Ereignis unbestimmtes Attribut hält den Entzug nicht auf`() {
        for ((due, steps) in listOf("revoke" to listOf("revoke"), "check" to listOf("check", "revoke"))) {
            val paket = unbestimmt("revoke")
            ProzessRechteFixture(url, "prozess-unbestimmt-$due", archive.archive(), paket = paket).use { test ->
                val subject = test.create(test.operatorContext, "berichte", "anlage")
                test.drain()
                assertEquals(listOf("ACTIVE"), test.assigned(subject))
                val instance = test.undetermined(subject, due)
                test.drain()
                assertEquals("COMPLETED", test.instanceStatus(instance), due)
                assertEquals(listOf("ENDED"), test.assigned(subject), due)
                assertEquals(0L, test.attempts(subject), due)
                val selections = test.payloads(SELECTION).map { checkNotNull(it).replace(" ", "") }
                assertEquals(steps, selections.map { STEP.find(it)?.groupValues?.get(1) }, due)
                assertTrue(
                    selections.all { "UNDETERMINED_ATTRIBUTE" in it && "\"candidate\":\"O\"" in it }, "$selections",
                )
            }
        }
    }

    /**
     * V4: Führt der Stand des Ereignisses zu `ASSIGN_ROLE`, zählt der Versuch am Regelschritt wie am Befehl, und es
     * entsteht keine Rolle.
     *
     * @spec SPEC-401 Nr. 4 a) (7)
     * @spec SPEC-340 Nr. 7 a)
     */
    @Test
    fun `ein nach dem Ereignis unbestimmtes Attribut vergibt keine Rolle`() {
        for (due in listOf("check", "assign")) {
            ProzessRechteFixture(url, "prozess-unbestimmt-rolle-$due", archive.archive(), paket = unbestimmt("assign"))
                .use { test ->
                    val subject = test.create(test.operatorContext, "vertrieb", "anlage")
                    test.drain()
                    val instance = test.undetermined(subject, due)
                    test.drain()
                    assertEquals("RUNNING", test.instanceStatus(instance), due)
                    assertEquals(1L, test.attempts(subject), due)
                    assertEquals(emptyList<String>(), test.assigned(subject), due)
                    assertEquals(emptyList<String>(), test.outcomes(SELECTION), due)
                }
        }
    }

    /** Führt die Instanz zum Ereignis von [subject] bis zum Schritt [due] und macht das Attribut danach unbestimmt. */
    private fun ProzessRechteFixture.undetermined(subject: UUID, due: String): UUID {
        calculated(otherContext, subject, "nein")
        delegate(otherContext, subject, own, "ereignis")
        val instance = running(UNDETERMINED_DEFINITION, subject).single()
        stepUntil(instance, due)
        calculated(otherContext, subject, null)
        return instance
    }

    private fun ProzessRechteFixture.assigned(subject: UUID) =
        state().assignments.filter { it.identity == subject }.map { it.state }

    private fun ProzessRechteFixture.attempts(subject: UUID) =
        state().instances.single { it.definition == UNDETERMINED_DEFINITION && it.subject == subject }.attempts

    private fun fallback(name: String, foreign: Boolean): Lauf =
        ProzessRechteFixture(url, name, archive.archive(), paket = DELEGATION,
            independentlyCreatedIdentity = true).use { test ->
            val subject = test.create(test.otherContext, "berichte", "subjekt")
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

    /**
     * Fallback-Probe mit `UPDATE_OBJECT` und dem Aufbau [ObjektFallbackFixture]: Der Prozess setzt am Prüfobjekt aus
     * `x_target` des Subjekts `x_department` auf `offen` und das tokenisierte `x_secret` auf ein Literal.
     * Am Ziel von O entspricht das Literal dem quellgeführten Wert.
     * P2 (Identität `own`) setzt `x_target` auf das Prüfobjekt, das auf die dritte Identität D zeigt; Instanz I entsteht
     * mit den Urhebern {P2}. Fremdänderung: P1 (ohne Identität) setzt `x_target` auf das Prüfobjekt, das auf `own` zeigt;
     * ihre Instanz wartet. I läuft danach: O nennt das Objekt zu D, N das zu `own`. P1 hat keine Identität, also ist das Befehlsobjekt
     * von N keine hinzugekommene Identität. N hat die Urheber {P2, P1}; `x_department` gleich `offen` gäbe `own` das Leserecht am Objekt,
     * also weist die Prüfung N ab. Der Schritt fällt auf O zurück: Das Objekt zu D erhält Version 2 mit `x_department` `offen`
     * und derselben Tokenform, sein Token zählt eine Referenz mehr. Anders als bei der Probe mit `ASSIGN_ROLE` wäre N
     * ohne die Prüfung nicht `NO_EFFECT`, denn eine Änderung ohne geänderten Wert ist kein Vorteil.
     *
     * Der Commit von I gleicht dem Commit derselben Instanz ohne Fremdänderung, in der O allein wirkt: Version, Werte und
     * Tokenreferenz beider Prüfobjekte, Audit `OBJECT_UPDATE`, Einträge der Outbox und Rechtezähler. Allein
     * `PROCESS_STEP_SELECTION` mit `OWN_ADVANTAGE_FALLBACK` kommt hinzu.
     *
     * @spec SPEC-401 Nr. 4 d)
     * @spec SPEC-401 Nr. 4 h) Fallback-Probe mit Tresorreferenzen
     * @spec SPEC-401 Nr. 1 e) (2)
     */
    @Test
    fun `die Fallback-Probe mit UPDATE_OBJECT gleicht bei den Tresorreferenzen der alleinigen Ausfuehrung von O`(
        @TempDir work: Path,
    ) {
        val objektUrl = installDerivedSchema("prozess_standwahl_objekt", ObjektFallbackFixture.schema(), work)
        ObjektFallbackFixture.install(objektUrl)
        val probe = objektFallback(objektUrl, "prozess-standwahl-objekt-fallback", foreign = true)
        val alone = objektFallback(objektUrl, "prozess-standwahl-objekt-allein", foreign = false)

        val other = ObjektFallbackFixture.ProbeState(2, TypedValue.Text(ObjektFallbackFixture.OPEN),
            PseudonymizedValue("T1.${ObjektFallbackFixture.TOKEN_OTHER}"), 2)
        val own = ObjektFallbackFixture.ProbeState(1, TypedValue.Text(ObjektFallbackFixture.CLOSED),
            PseudonymizedValue("T1.${ObjektFallbackFixture.TOKEN_OWN}"), 1)
        assertEquals(ObjektCommit("COMPLETED", other, own, listOf("EXECUTED" to null), 1, 1), alone.commit)
        assertEquals(emptyList<String>(), alone.selections)
        assertEquals(alone.commit, probe.commit)
        assertEquals(listOf("EXECUTED"), probe.selections)
        assertTrue(probe.fallback, "PROCESS_STEP_SELECTION nennt OWN_ADVANTAGE_FALLBACK")
    }

    /**
     * Der Commit einer Instanz der Probe mit `UPDATE_OBJECT`: Status, Zustand der Prüfobjekte zu D ([other]) und zu
     * `own` ([own]) danach, neue Audit-Ereignisse `OBJECT_UPDATE`, neue Einträge der Outbox und Schritte des
     * Rechtezählers.
     */
    private data class ObjektCommit(
        val status: String,
        val other: ObjektFallbackFixture.ProbeState,
        val own: ObjektFallbackFixture.ProbeState,
        val audits: List<Pair<String, String?>>,
        val events: Int,
        val rights: Long,
    )

    private data class ObjektLauf(val commit: ObjektCommit, val selections: List<String>, val fallback: Boolean)

    private fun objektFallback(objektUrl: String, name: String, foreign: Boolean): ObjektLauf =
        ObjektFallbackFixture(objektUrl, name, archive.archive()).use { test ->
            test.target(test.operatorContext, test.probeOther, "ereignis")
            if (foreign) test.target(test.otherContext, test.probeOwn, "fremd")
            val running = test.running()
            check(running.size == if (foreign) 2 else 1) { "Instanzen $running" }
            val instance = running.first()
            if (foreign) test.postpone(running[1])
            val auditsBefore = test.audits("OBJECT_UPDATE").size
            val selectionsBefore = test.audits(SELECTION).size
            val eventsBefore = test.outboxSize()
            val rightsBefore = test.rights()
            test.drain()
            ObjektLauf(
                ObjektCommit(
                    test.instanceStatus(instance),
                    test.probeState(test.probeOther, ObjektFallbackFixture.TOKEN_OTHER),
                    test.probeState(test.probeOwn, ObjektFallbackFixture.TOKEN_OWN),
                    test.audits("OBJECT_UPDATE").drop(auditsBefore),
                    test.outboxSize() - eventsBefore,
                    test.rights() - rightsBefore,
                ),
                test.audits(SELECTION).drop(selectionsBefore).map { it.first },
                test.payloads(SELECTION).drop(selectionsBefore).any { it?.contains("OWN_ADVANTAGE_FALLBACK") == true },
            )
        }

    internal companion object {
        const val DEFINITION = "rolle_bei_aenderung"
        const val DELEGATION_DEFINITION = "rolle_an_delegat"
        const val K1_DEFINITION = "k1"
        const val UNDETERMINED_DEFINITION = "nach_anzeige"
        const val SELECTION = "PROCESS_STEP_SELECTION"
        val STEP = Regex("\"stepId\":\"([a-z]+)\"")

        /**
         * Der Prozess `rolle_bei_anlage` aus [K1] und ein Prozess, der bei jeder Änderung an `x_display_name` = „ja“
         * endet und sonst [command] an der Identität ausführt: `revoke` beendet die Rolle, `assign` weist sie zu.
         */
        fun unbestimmt(command: String): ByteArray {
            val source = String(K1)
            val rule = source.substringAfter("\"rules\": [").substringBefore("],\n  \"processes\"")
            val creation = source.substringAfter("\"processes\": [").substringBefore("\"id\": \"$K1_DEFINITION\"")
                .substringBeforeLast("{")
            val type = if (command == "revoke") "END_ASSIGNMENT" else "ASSIGN_ROLE"
            return """
                {"formatVersion": "1", "packageId": "unbestimmt", "version": "1.0.0",
                  "metadata": {"beschreibung": "Befehl nach dem berechneten Anzeigenamen"}, "schemaRefs": ["identity"],
                  "rules": [$rule, {"ruleId": "anzeige_ja", "typeId": "identity",
                    "when": {"op": "eq", "args": [{"op": "attr", "source": "resource", "name": "x_display_name"},
                      {"op": "literal", "type": "TEXT", "value": "ja"}]},
                    "effect": {"kind": "DECIDE", "decision": "JA", "explanation": "Anzeigename ist ja"}}],
                  "processes": [$creation {"id": "$UNDETERMINED_DEFINITION",
                    "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "UPDATED"},
                    "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "anzeige_ja"},
                      {"stepId": "route", "type": "BRANCH", "on": "check", "then": "END", "otherwise": "$command"},
                      {"stepId": "$command", "type": "APPLY_COMMAND", "commandType": "$type", "fields": {
                        "identityId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                        "roleId": {"op": "literal", "type": "UUID", "value": "${ProzessRechteFixture.ROLE}"}}}]}]}
            """.trimIndent().toByteArray()
        }

        /**
         * Regel `in_berichte`, die Anlage-Regel des Referenzpakets und der Prozess `k1`: in `berichte` endet zuerst die
         * Rolle der Identität aus `x_delegate`, nach einem weiteren Ereignis derselben Korrelation erhält das Objekt
         * selbst die Rolle; der andere Zweig endet ohne Befehl.
         */
        val K1 = """
            {
              "formatVersion": "1",
              "packageId": "k1",
              "version": "1.0.0",
              "metadata": {"beschreibung": "K-1: Wegwechsel nach einem Warteereignis"},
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
                  "id": "rolle_bei_anlage",
                  "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "CREATED"},
                  "steps": [
                    {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "in_berichte"},
                    {"stepId": "route", "type": "BRANCH", "on": "check", "then": "assign", "otherwise": "END"},
                    {"stepId": "assign", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
                      "identityId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                      "roleId": {"op": "literal", "type": "UUID", "value": "${ProzessRechteFixture.ROLE}"}
                    }}
                  ]
                },
                {
                  "id": "$K1_DEFINITION",
                  "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "UPDATED"},
                  "steps": [
                    {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "in_berichte"},
                    {"stepId": "route", "type": "BRANCH", "on": "check", "then": "n_first", "otherwise": "END"},
                    {"stepId": "n_first", "type": "APPLY_COMMAND", "commandType": "END_ASSIGNMENT", "fields": {
                      "identityId": {"op": "attr", "source": "resource", "name": "x_delegate"},
                      "roleId": {"op": "literal", "type": "UUID", "value": "${ProzessRechteFixture.ROLE}"}
                    }},
                    {"stepId": "warten", "type": "WAIT_FOR_EVENT", "eventType": "ObjectChanged.v2",
                      "change": "UPDATED", "timeoutSeconds": "86400"},
                    {"stepId": "n_cmd", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
                      "identityId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                      "roleId": {"op": "literal", "type": "UUID", "value": "${ProzessRechteFixture.ROLE}"}
                    }}
                  ]
                }
              ]
            }
        """.trimIndent().toByteArray()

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
