package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.CLEAR
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.MEMBER
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.PERSON_LINK
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.ROLE
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.SECRET
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.UNIT
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.UNIT_LINK
import io.github.pt9912.openiam.referenzanwendung.ProzessUrheberFixture.Companion.actors
import java.nio.file.Path
import java.util.UUID
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Urheber der Stände, die ein Prozessschritt liest oder prüft, gegen PostgreSQL mit aktivem Modell (LH-FA-50 g),
 * LH-FA-04). U ist die Person der begünstigten Identität, V löst den Prozess aus, X legt den Bestand an. Die
 * Reihenfolge folgt aus den Aufrufen: Eine Instanz entsteht mit dem Schreiben, ihre Schritte laufen erst in `drain`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProzessUrheberDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("prozess_urheber", ProzessUrheberFixture.schema(), work)
        ProzessUrheberFixture.install(url)
        archive = ArchivePostgresFixture(work.resolve("prozess-urheber-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    private fun fixture(name: String, paket: ByteArray) =
        ProzessUrheberFixture(url, "urheber-$name", archive.archive(), paket)

    /**
     * @spec SPEC-384 Nr. 2 a) Aufrufrecht allein genügt nicht, die wirksame Rolle trägt ihr Leserecht
     * @spec SPEC-385 Nr. 2 Verweigerung nach Ende der Zuweisung
     * @spec LH-FA-50 f) Neuberechnung und Prozess nach einem Relationswechsel
     */
    @Test
    fun `ein Wechsel der Einheit gibt und entzieht das Leserecht über eine Prozessrolle`() {
        ProzessUrheberFixture(url, "rolle-wechsel", archive.archive(), REPORT_ACCESS, reportCheck = true).use { test ->
            val outside = test.unit(test.x, "haus")
            val reports = test.unit(test.x, "berichte")
            val creator = test.x.copy(permissions = setOf("vorbereitung"))
            val member = test.member(creator, test.person, null)
            fun refused() {
                val failure = assertThrows<BlfException> { test.app.queries.get(test.u, "identity", test.person) }
                assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
            }
            refused()
            test.relate(test.v, member, UNIT_LINK, reports)
            test.calculate()
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["bereich"])
            test.drain()
            assertEquals(listOf(test.person), test.assigned())
            assertEquals(test.person, test.app.queries.get(test.u, "identity", test.person).id)

            test.unrelate(test.v, member, UNIT_LINK)
            test.relate(test.v, member, UNIT_LINK, outside)
            test.calculate()
            assertEquals(TypedValue.Text("haus"), test.state(MEMBER, member).properties["bereich"])
            test.drain()
            assertEquals(emptyList<UUID>(), test.assigned())
            refused()
        }
    }

    /**
     * @spec SPEC-386 Nr. 8 Eigene Relation als Urheber der Berechnung
     * @spec SEC-53 Audit und ausbleibende Zuweisung trotz passender Einheit
     */
    @Test
    fun `bei eigener Änderung der Einheit bleibt der Lesebefehl trotz passendem Wert gesperrt`() {
        ProzessUrheberFixture(url, "rolle-eigen", archive.archive(), REPORT_ACCESS, reportCheck = true).use { test ->
            val reports = test.unit(test.x, "berichte")
            val creator = test.x.copy(permissions = setOf("vorbereitung"))
            val member = test.member(creator, test.person, null)
            test.relate(test.u, member, UNIT_LINK, reports)
            test.calculate()
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["bereich"])
            assertRejected(test, member)
            val failure = assertThrows<BlfException> { test.app.queries.get(test.u, "identity", test.person) }
            assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
        }
    }

    /**
     * [runs] Instanzen zu [member] weisen der Person von U nichts zu und enden ohne Wiederholung; [ended] weitere enden
     * ohne Rollenbefehl.
     */
    private fun assertRejected(test: ProzessUrheberFixture, member: UUID, runs: Int = 1, ended: Int = 0) {
        test.drain()
        assertEquals(emptyList<UUID>(), test.assigned())
        assertEquals(List(runs) { "REJECTED" to "OWN_ADVANTAGE_REJECTED" }, test.audits(ASSIGNMENT))
        assertEquals(List(ended) { "COMPLETED" to 0L } + List(runs) { "FAILED" to 1L }, test.instances(ROLLE, member))
    }

    private fun assertAssigned(test: ProzessUrheberFixture, member: UUID, identity: UUID) {
        test.drain()
        assertEquals(listOf(identity), test.assigned())
        assertEquals(listOf("EXECUTED" to null), test.audits(ASSIGNMENT))
        assertEquals(listOf("COMPLETED"), test.instances(ROLLE, member).map { it.first })
    }

    /**
     * Während die Instanz von V läuft, hängt U den eigenen Eintrag an die Einheit `berichte`. Hängt ihn X um, wirkt
     * dieselbe Zuweisung.
     *
     * @spec SEC-53 über Relationen gelesen
     * @spec SPEC-402 Nr. 7 e) durchlaufene Kantenmenge
     * @spec LH-FA-50 Boundary (Hintergrundverarbeitung)
     */
    @Test
    fun `wer sich während des Laufs an eine andere Einheit hängt, erhält die Rolle nicht`() {
        for (own in listOf(true, false)) fixture("kante-$own", rolle(NAME_BERICHTE)).use { test ->
            val old = test.unit(test.x, "haus")
            val new = test.unit(test.x, "berichte")
            val member = test.member(test.x, test.person, old)
            test.write(test.v, MEMBER, member, "anstoss", "1")
            assertEquals(listOf("RUNNING" to 0L), test.instances(ROLLE, member))
            val mover = if (own) test.u else test.x
            test.unrelate(mover, member, UNIT_LINK)
            test.relate(mover, member, UNIT_LINK, new)
            if (own) assertRejected(test, member) else assertAssigned(test, member, test.person)
        }
    }

    /**
     * U ändert die über die Relation gelesene Einheit, während die Instanz von V läuft.
     *
     * @spec SEC-53 über Relationen gelesen
     * @spec SPEC-402 Nr. 7 e) Position am Ende eines Pfads
     */
    @Test
    fun `wer die gelesene Einheit ändert, erhält die Rolle nicht`() {
        fixture("ziel", rolle(NAME_BERICHTE)).use { test ->
            val unit = test.unit(test.x, "haus")
            val member = test.member(test.x, test.person, unit)
            test.write(test.v, MEMBER, member, "anstoss", "1")
            test.write(test.u, UNIT, unit, "name", "berichte")
            assertRejected(test, member)
        }
    }

    /**
     * U schreibt `name`, V überschreibt ihn: mit einem anderen und mit demselben Wert.
     *
     * @spec SEC-53 fremd überschrieben, gleicher Wert
     * @spec SPEC-402 Nr. 7 b) Eine Menge wächst und endet nicht mit einer späteren Schreibung
     */
    @Test
    fun `eine fremde Überschreibung beendet die Urheberschaft nicht, auch mit gleichem Wert`() {
        for (first in listOf("einkauf", "berichte")) fixture("fremd-$first", rolle(NAME_BERICHTE)).use { test ->
            val unit = test.unit(test.x, "haus")
            val member = test.member(test.x, test.person, unit)
            test.write(test.u, UNIT, unit, "name", first)
            test.write(test.v, UNIT, unit, "name", "berichte")
            assertEquals(setOf("u", "v", "x"), actors(test.causes(StandKey.Position(UNIT, unit, "name"))))
            test.write(test.v, MEMBER, member, "anstoss", "1")
            assertRejected(test, member)
        }
    }

    /**
     * U und danach V schreiben den gespeicherten Klartext des tokenisierten Attributs der Identität von U, ohne und
     * mit einem Wechsel des Schlüssels dazwischen. Jede der drei Schreibungen löst eine Instanz aus.
     *
     * @spec SEC-53 gleicher Wert auch pseudonymisiert und nach einem Schlüsselwechsel
     */
    @Test
    fun `der gleiche pseudonymisierte Wert von V beendet die Urheberschaft von U nicht`() {
        for (rotated in listOf(false, true)) fixture("pseudonym-$rotated", KENNUNG_BELEGT).use { test ->
            val identity = test.pseudonymIdentity()
            test.relink(identity)
            val stored = test.state("identity", identity).properties[SECRET]
            test.write(test.u, "identity", identity, SECRET, CLEAR)
            if (rotated) test.rotateKey()
            test.write(test.v, "identity", identity, SECRET, CLEAR)
            assertEquals(stored, test.state("identity", identity).properties[SECRET])
            test.write(test.v, "identity", identity, "x_department", "berichte")
            assertRejected(test, identity, runs = 3)
        }
    }

    /**
     * Das Anlegen der Beziehung löst über `RelationChanged.v2` aus; gelesen wird der Eintrag an ihrer Quelle. U legt
     * die eigene an, danach die einer anderen Person.
     *
     * @spec SEC-53 RelationChanged.v2
     * @spec SPEC-465 Nr. 4 Quelle der Relation als auslösendes Objekt
     * @spec SPEC-462 Nr. 2 b)
     */
    @Test
    fun `RelationChanged wirkt für eine andere Person und nicht für die auslösende`() {
        fixture("relation", rolle(NAME_BERICHTE, RELATED)).use { test ->
            val unit = test.unit(test.x, "berichte")
            val own = test.member(test.x, test.person, null)
            test.relate(test.u, own, UNIT_LINK, unit)
            assertRejected(test, own)

            val other = test.identity(test.x)
            val foreign = test.member(test.x, other, null)
            test.relate(test.u, foreign, UNIT_LINK, unit)
            test.drain()
            assertEquals(listOf(other), test.assigned())
            assertEquals(listOf("COMPLETED"), test.instances(ROLLE, foreign).map { it.first })
        }
    }

    /**
     * Ein erster Prozess schreibt `marke` aus dem Pfadwert, den U gesetzt hat; ein zweiter weist nach `marke` die Rolle
     * zu. Steht der Wert schon da, wirkt der erste Befehl nicht, und eine fremde Version folgt.
     *
     * @spec SEC-53 eigene Prozessschreibung aus einer Pfadlesung auch mit gleichem Wert nach fremder Zwischenversion
     * @spec SPEC-402 Nr. 7 c) (3)
     */
    @Test
    fun `eine Prozessschreibung aus einer Pfadlesung trägt deren Urheber weiter`() {
        for (same in listOf(false, true)) fixture("kopie-$same", KOPIE).use { test ->
            val unit = test.unit(test.x, "haus")
            test.write(test.u, UNIT, unit, "name", "berichte")
            val member = test.member(test.x, test.person, null, mapOf("marke" to if (same) "berichte" else "leer"))
            val before = test.state(MEMBER, member).version
            test.relate(test.v, member, UNIT_LINK, unit)
            test.drain()
            assertEquals(listOf("COMPLETED"), test.instances("kopie", member).map { it.first })
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["marke"])
            assertTrue("u" in actors(test.causes(StandKey.Position(MEMBER, member, "marke"))))
            if (same) {
                assertEquals(before, test.state(MEMBER, member).version)
                test.write(test.v, MEMBER, member, "anstoss", "1")
            } else {
                assertEquals(setOf("u", "v", "x"), test.instanceActors(ROLLE, member))
            }
            assertRejected(test, member)
        }
    }

    /**
     * V legt den Eintrag mit `marke` = `berichte` an, danach folgt eine Version von X. Schritt 1 schreibt denselben
     * Wert aus dem Pfad zur Einheit, die U benannt hat, und erzeugt keine Version. Der Rollenbefehl derselben Instanz
     * verwendet `marke` zur Version des Ereignisses und zählt trotzdem U mit. Hat X die Einheit benannt, entsteht die
     * Rolle.
     *
     * @spec SEC-53 eigene Prozessschreibung aus einer Pfadlesung auch mit gleichem Wert nach fremder Zwischenversion
     * @spec SPEC-402 Nr. 7 c) (3)
     */
    @Test
    fun `eine Eigenschreibung mit gleichem Wert nach fremder Version zählt beim Rollenbefehl der Instanz mit`() {
        assertAll(listOf(true, false).map { own -> { assertSameValue(own) } })
    }

    private fun assertSameValue(own: Boolean) = fixture("gleich-$own", pfadkopie(ASSIGN, "leer")).use { test ->
        val unit = test.unit(test.x, "haus")
        test.write(if (own) test.u else test.x, UNIT, unit, "name", "berichte")
        val member = test.member(test.v, test.person, unit, mapOf("marke" to "berichte"))
        val created = test.state(MEMBER, member).version
        test.write(test.x, MEMBER, member, "anstoss", "neu")
        val marke = StandKey.Position(MEMBER, member, "marke")
        assertEquals(setOf("v"), actors(test.causes(marke)))
        test.step()
        assertEquals(created + 1, test.state(MEMBER, member).version)
        assertEquals(own, "u" in actors(test.causes(marke)))
        assertEquals(listOf("RUNNING"), test.instances(ROLLE, member).map { it.first })
        if (own) assertRejected(test, member) else assertAssigned(test, member, test.person)
    }

    /**
     * V hängt den Eintrag von einer Einheit `berichte` an die, deren Namen U auf denselben Wert gesetzt hat: Das
     * berechnete `bereich` behält seinen Wert, sein Auftrag trägt allein V. Die erste Berechnung löst eine eigene
     * Instanz aus, die denselben Stand liest.
     *
     * @spec SEC-53 berechnetes Attribut ohne Formänderung
     * @spec SPEC-402 Nr. 7 c) (2)
     */
    @Test
    fun `ein unverändertes berechnetes Attribut trägt die Urheber seiner Eingaben`() {
        fixture("berechnet", BERECHNET).use { test ->
            val old = test.unit(test.x, "berichte")
            val new = test.unit(test.x, "haus")
            val member = test.member(test.x, test.person, old)
            test.calculate()
            test.write(test.u, UNIT, new, "name", "berichte")
            test.calculate()
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["bereich"])
            val version = test.state(MEMBER, member).version
            test.unrelate(test.v, member, UNIT_LINK)
            test.relate(test.v, member, UNIT_LINK, new)
            test.calculate()
            assertEquals(version, test.state(MEMBER, member).version)
            test.write(test.v, MEMBER, member, "anstoss", "1")
            assertRejected(test, member, runs = 2)
        }
    }

    /**
     * `bereich` liest je Lage eine Eingabe, die U geschrieben hat und die keine neue Version ergab. Hat U die Einheit
     * geändert, bevor V den Eintrag an sie hängt, trägt der Auftrag allein V. Danach löst V oder X die Berechnung und
     * die Instanz aus. Schreibt X statt U, entsteht die Rolle.
     *
     * @spec SEC-53 berechnetes Attribut ohne Formänderung
     * @spec SPEC-402 Nr. 7 c) (2) nicht gewählter Zweig
     */
    @Test
    fun `ein berechnetes Attribut trägt die Urheber jeder Eingabe, auch im nicht gewählten Zweig`() {
        assertAll(EINGABEN.flatMap { (name, case) ->
            listOf(true, false).map { own -> { assertInput("$name-$own", case, own) } }
        })
    }

    /** Fährt [case]; mit [own] schreibt U die Eingabe, sonst X. */
    private fun assertInput(name: String, case: Eingabe, own: Boolean) = fixture(name, case.paket).use { test ->
        val member = test.member(test.x, test.person, test.unit(test.x, "haus"), case.values)
        test.calculate()
        val version = test.state(MEMBER, member).version
        case.change(test, if (own) test.u else test.x, member)
        test.calculate()
        assertEquals(version + case.changes, test.state(MEMBER, member).version, name)
        val carried = "u" in actors(test.causes(StandKey.Position(MEMBER, member, "bereich")))
        test.write(if (case.byV) test.v else test.x, MEMBER, member, "anstoss", case.trigger)
        test.calculate()
        assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["bereich"], name)
        assertAll({ assertEquals(own, carried, name) }, {
            if (own) {
                assertRejected(test, member, case.runs, case.ended)
            } else {
                test.drain()
                assertEquals(listOf(test.person), test.assigned(), name)
            }
        })
    }

    /**
     * Schritt 1 schreibt `marke` mit demselben Wert aus dem Namen der Einheit, den U gesetzt hat. Der Rollenbefehl
     * liest allein `bereich`, das über `zwischen` aus `marke` berechnet ist; eine Neuberechnung läuft bis dahin nicht.
     * Hat X die Einheit benannt, entsteht die Rolle.
     *
     * @spec SPEC-401 Nr. 4 a) (3) Urheber eines Eintrags über zwei Stufen berechneter Attribute
     * @spec SPEC-457 Nr. 6 i) Eingänge nach den aktiven Ständen
     */
    @Test
    fun `der Rollenbefehl zählt den Urheber der Eigenschreibung auch über ein zweistufig berechnetes Attribut`() {
        for (own in listOf(true, false)) fixture("stufen-$own", ZWEISTUFIG).use { test ->
            val unit = test.unit(test.x, "haus")
            test.write(if (own) test.u else test.x, UNIT, unit, "name", "berichte")
            val member = test.member(test.x, test.person, unit, mapOf("marke" to "berichte", "anstoss" to "aus"))
            test.calculate()
            test.drain()
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["bereich"])
            test.write(test.v, MEMBER, member, "anstoss", "an")
            test.drain()
            assertEquals(own, "u" in actors(test.causes(StandKey.Position(MEMBER, member, "marke"))))
            assertFalse("u" in actors(test.causes(StandKey.Position(MEMBER, member, "bereich"))))
            assertEquals(if (own) emptyList() else listOf(test.person), test.assigned())
            assertEquals(listOf(if (own) "REJECTED" to "OWN_ADVANTAGE_REJECTED" else "EXECUTED" to null),
                test.audits(ASSIGNMENT))
        }
    }

    /**
     * U lässt über einen Prozess die eigene Rolle enden; danach verlangt ein Prozess von V sie erneut, ohne dass sein
     * Ausdruck einen Stand von U liest.
     *
     * @spec SEC-53 beendete eigene Rolle
     * @spec SPEC-402 Nr. 7 f) Zuweisungslage
     */
    @Test
    fun `die beendete eigene Zuweisung bleibt an der Zuweisungslage der Rolle`() {
        fixture("zuweisungslage", ZUWEISUNGSLAGE).use { test ->
            val assigning = test.member(test.x, test.person, null, mapOf("marke" to "rein"))
            val ending = test.member(test.x, test.person, null)
            test.write(test.x, MEMBER, assigning, "anstoss", "1")
            test.drain()
            assertEquals(listOf(test.person), test.assigned())
            test.write(test.u, MEMBER, ending, "marke", "raus")
            test.drain()
            assertEquals(emptyList<UUID>(), test.assigned())
            test.write(test.v, MEMBER, assigning, "anstoss", "2")
            test.drain()
            assertEquals(emptyList<UUID>(), test.assigned())
            assertEquals("REJECTED" to "OWN_ADVANTAGE_REJECTED", test.audits(ASSIGNMENT).last())
        }
    }

    /**
     * Der Eintrag besteht vor der Einrichtung der Träger; V schreibt danach denselben Wert.
     *
     * @spec SEC-53 (a)
     * @spec SPEC-402 Nr. 7 h) Ersatzmenge und Vereinigung an einem Stand vor der Einrichtung
     */
    @Test
    fun `der Bestand vor der Einrichtung bleibt unbekannt und die Zuweisung unterbleibt`() {
        fixture("bestand", rolle(MARKE_REIN)).use { test ->
            val member = test.member(test.x, test.person, null)
            test.write(test.u, MEMBER, member, "marke", "rein")
            test.drain()
            val before = test.audits(ASSIGNMENT)
            test.setUpMembers()
            test.write(test.v, MEMBER, member, "marke", "rein")
            val expected = CauseSet.of(setOf(CauseOrigin.OPERATION, CauseOrigin.COMMAND),
                setOf(ActorRecord(checkNotNull(test.v.issuer), "v")), unknown = true)
            assertEquals(expected, test.causes(StandKey.Position(MEMBER, member, "marke")))
            test.write(test.v, MEMBER, member, "anstoss", "1")
            test.drain()
            assertEquals(emptyList<UUID>(), test.assigned())
            assertEquals(listOf("REJECTED" to "CAUSES_MISSING"), test.audits(ASSIGNMENT).drop(before.size))
            assertTrue(test.instances(ROLLE, member).all { it == "FAILED" to 1L })
        }
    }

    /**
     * Ein Objektbefehl von V verlangt eine Beziehung, die besteht; der Prozess von V entfernt eine, die fehlt.
     *
     * @spec SEC-53 (b)
     * @spec SPEC-402 Nr. 7 b) (2)
     */
    @Test
    fun `eine verlangte Beziehung ohne Wirkung schreibt ihre Kantenmenge`() {
        fixture("ohne-wirkung", entfernen()).use { test ->
            val unit = test.unit(test.x, "haus")
            val member = test.member(test.x, null, unit)
            test.demand(test.u, member, UNIT_LINK, unit)
            assertEquals(listOf(unit), test.targets(member, UNIT_LINK))
            assertEquals(setOf("u", "x"), actors(test.causes(StandKey.Edges(MEMBER, member, UNIT_LINK))))

            test.write(test.x, MEMBER, member, "ziel", test.person.toString())
            test.write(test.v, MEMBER, member, "anstoss", "1")
            test.drain()
            assertEquals(emptyList<UUID>(), test.targets(member, PERSON_LINK))
            assertEquals(setOf("v", "x"), actors(test.causes(StandKey.Edges(MEMBER, member, PERSON_LINK))))
        }
    }

    /**
     * U hat die Beziehung des Eintrags zur eigenen Person entfernt, die Art hat `max` 1; der Prozess von V legt sie
     * für U wieder an. Hat X sie entfernt, wirkt derselbe Befehl.
     *
     * @spec SEC-53 (e)
     * @spec SPEC-402 Nr. 7 f) Kantenmenge
     */
    @Test
    fun `die selbst entfernte Beziehung legt kein Prozess für dieselbe Person an`() {
        for (command in listOf("CREATE_RELATION", "REPLACE_RELATION")) for (own in listOf(true, false)) {
            fixture("kantenmenge-${command.take(3).lowercase()}-$own", beziehung(command)).use { test ->
                test.seedRole(test.person)
                val other = test.identity(test.x)
                val member = test.member(test.x, test.person, null,
                    mapOf("ziel" to test.person.toString(), "vorher" to other.toString()))
                test.unrelate(if (own) test.u else test.x, member, PERSON_LINK)
                val replaced = command == "REPLACE_RELATION"
                if (replaced) test.relate(test.x, member, PERSON_LINK, other)
                val left = test.targets(member, PERSON_LINK)
                test.write(test.v, MEMBER, member, "anstoss", "1")
                test.drain()
                val action = if (replaced) RELATION_DELETE_CREATE else RELATION_CREATE
                val last = action.flatMap(test::audits).filter { it.first == "REJECTED" }
                if (own) {
                    assertEquals(left, test.targets(member, PERSON_LINK))
                    assertEquals(listOf<Pair<String, String?>>("REJECTED" to "OWN_ADVANTAGE_REJECTED"), last)
                    assertEquals(listOf("FAILED" to 1L), test.instances("beziehung", member))
                } else {
                    assertEquals(listOf(test.person), test.targets(member, PERSON_LINK))
                    assertEquals(emptyList<Pair<String, String?>>(), last)
                }
            }
        }
    }

    /**
     * Das Ziel der Beziehung hat U angelegt; an der Kantenmenge des Eintrags steht U nicht.
     *
     * @spec SEC-53 (e) Ziel von U angelegt
     * @spec SPEC-402 Nr. 7 f) id des Ziels
     */
    @Test
    fun `zu einem selbst angelegten Ziel legt kein Prozess eine Beziehung für dieselbe Person an`() {
        fixture("eigenes-ziel", beziehung("CREATE_RELATION")).use { test ->
            val created = test.identity(test.u)
            test.relink(created)
            test.seedRole(created)
            val member = test.member(test.x, null, null, mapOf("ziel" to created.toString()))
            test.write(test.v, MEMBER, member, "anstoss", "1")
            test.drain()
            assertEquals(emptyList<UUID>(), test.targets(member, PERSON_LINK))
            assertEquals(listOf("REJECTED" to "OWN_ADVANTAGE_REJECTED"), test.audits("RELATION_CREATE"))
            assertEquals(listOf("FAILED" to 1L), test.instances("beziehung", member))
        }
    }

    /**
     * Die Anlage der Einheit durch U nennt `hinweis` nicht; die Regel liest sein Fehlen.
     *
     * @spec SEC-53 (f)
     * @spec SPEC-402 Nr. 7 h)
     */
    @Test
    fun `eine nicht genannte Position trägt die Urheber der Anlage ihres Objekts`() {
        fixture("ungenannt", rolle(HINWEIS_FEHLT)).use { test ->
            val unit = test.unit(test.u, "haus")
            val member = test.member(test.x, test.person, unit)
            test.write(test.v, MEMBER, member, "anstoss", "1")
            assertRejected(test, member)
        }
    }

    /**
     * Schritt 1 schreibt `marke` aus dem Pfad zur Einheit, danach ändert sich, was der Pfad liest; der Rollenbefehl
     * folgt dem damals geschriebenen Wert. Auch U ändert erst nach der Lesung und ist dann kein Urheber der Wirkung.
     *
     * @spec SPEC-401 Nr. 4 a) beim eigenen Schritt bekannte Eingaben und Ergebnisse
     * @spec LH-FA-04
     */
    @Test
    fun `eine spätere Änderung am Pfad einer eigenen Schreibung hält den Rollenbefehl nicht auf`() {
        assertAll(listOf(ASSIGN, END).flatMap { command ->
            fun paket(name: String) = pfadkopie(command, if (name == "hinzu") "berichte" else "leer")
            PATH_CHANGES.map { (name, change) -> { assertUnaffected(command, name, paket(name), change) } }
        })
    }

    /**
     * Die Regel am Pfad führt zu Schritt 1. Nach der Umbenennung führt sie an ihm vorbei; der Rollenbefehl folgt weiter
     * dem Wert, den Schritt 1 nach der damaligen Entscheidung schrieb.
     *
     * @spec SPEC-401 Nr. 4 a) beim eigenen Schritt bekannte Eingaben und Ergebnisse
     */
    @Test
    fun `eine spätere Änderung am Pfad einer Regel hält den Rollenbefehl nicht auf`() {
        assertAll(listOf(ASSIGN, END).map { command ->
            { assertUnaffected(command, "regel", pfadregel(command), PATH_CHANGES.getValue("wert")) }
        })
    }

    private fun assertUnaffected(
        command: String, name: String, paket: ByteArray, change: (ProzessUrheberFixture, UUID, UUID) -> Unit,
    ) {
        val cell = "$command $name"
        val missing = name == "hinzu"
        fixture("spaeter-$name-${command.take(3).lowercase()}", paket).use { test ->
            val unit = test.unit(test.x, if (missing) "haus" else "berichte")
            if (command == END) assignFirst(test)
            val member = test.member(test.v, test.person, unit.takeUnless { missing })
            repeat(if (name == "regel") 2 else 1) { test.step() }
            assertEquals(TypedValue.Text("berichte"), test.state(MEMBER, member).properties["marke"], cell)
            assertEquals(listOf("RUNNING"), test.instances(ROLLE, member).map { it.first }, cell)
            change(test, member, unit)
            test.drain()
            assertEquals(listOf("COMPLETED"), test.instances(ROLLE, member).map { it.first }, cell)
            assertEquals(if (command == ASSIGN) listOf(test.person) else emptyList(), test.assigned(), cell)
        }
    }

    /**
     * U hat den Namen gesetzt, den Schritt 1 las; danach benennt X die Einheit um.
     *
     * @spec SPEC-401 Nr. 4 a) beim eigenen Schritt bekannte Eingaben und Ergebnisse
     * @spec SPEC-402 Nr. 7 c) (3)
     */
    @Test
    fun `die Urheber der damaligen Eingaben zählen nach einer späteren Änderung am Pfad weiter`() {
        fixture("spaeter-urheber", pfadkopie(ASSIGN, "leer")).use { test ->
            val unit = test.unit(test.x, "haus")
            test.write(test.u, UNIT, unit, "name", "berichte")
            val member = test.member(test.v, test.person, unit)
            test.step()
            test.write(test.x, UNIT, unit, "name", "einkauf")
            assertRejected(test, member)
        }
    }

    /**
     * Vor Schritt 1 ändert jemand eine Position, die Schritt 1 neben dem Pfad liest; der Schritt wirkt auf dem
     * gesperrten Stand. Hat U sie geändert, zählt U beim Rollenbefehl mit; bei X entsteht die Rolle.
     *
     * @spec SPEC-402 Nr. 7 c) (3)
     * @spec SPEC-401 Nr. 4 a) beim eigenen Schritt bekannte Eingaben und Ergebnisse
     */
    @Test
    fun `wer vor der Eigenschreibung eine gelesene Position änderte, zählt beim Rollenbefehl mit`() {
        for (own in listOf(true, false)) fixture("fremd-$own", FREMDSTAND).use { test ->
            val unit = test.unit(test.x, "berichte")
            val member = test.member(test.v, test.person, unit)
            val writer = if (own) test.u else test.x
            test.write(writer, MEMBER, member, "anstoss", "neu")
            test.step()
            assertEquals(listOf("RUNNING"), test.instances(ROLLE, member).map { it.first })
            assertEquals(listOf("EXECUTED" to null), test.audits("PROCESS_STEP_SELECTION"))
            assertEquals(TypedValue.Text("neu"), test.state(MEMBER, member).properties["anstoss"])
            val marke = actors(test.causes(StandKey.Position(MEMBER, member, "marke")))
            assertTrue(writer.principalId in marke, "$marke")
            test.write(test.x, UNIT, unit, "name", "einkauf")
            if (own) assertRejected(test, member) else {
                test.drain()
                assertEquals(listOf("COMPLETED"), test.instances(ROLLE, member).map { it.first })
                assertEquals(listOf(test.person), test.assigned())
            }
        }
    }

    /** X lässt der Person von U die Rolle über den Prozess `geben` zuweisen. */
    private fun assignFirst(test: ProzessUrheberFixture) {
        val member = test.member(test.x, test.person, test.unit(test.x, "haus"))
        test.drain()
        test.write(test.x, MEMBER, member, "anstoss", "geben")
        test.drain()
        assertEquals(listOf(test.person), test.assigned())
    }

    private companion object {
        const val ASSIGN = "ASSIGN_ROLE"
        const val END = "END_ASSIGNMENT"

        /** Änderungen nach Schritt 1 an Einheit und Beziehung des Eintrags. */
        val PATH_CHANGES: Map<String, (ProzessUrheberFixture, UUID, UUID) -> Unit> = mapOf(
            "ohne" to { _, _, _ -> },
            "wert" to { test, _, unit -> test.write(test.x, UNIT, unit, "name", "einkauf") },
            "beendet" to { test, member, _ -> test.unrelate(test.x, member, UNIT_LINK) },
            "hinzu" to { test, member, unit -> test.relate(test.x, member, UNIT_LINK, unit) },
            "geloescht" to { test, member, unit ->
                test.unrelate(test.x, member, UNIT_LINK)
                test.delete(test.x, UNIT, unit)
            },
            "eigen-wert" to { test, _, unit -> test.write(test.u, UNIT, unit, "name", "einkauf") },
            "eigen-kante" to { test, member, _ -> test.unrelate(test.u, member, UNIT_LINK) },
        )

        const val ROLLE = "rolle"
        const val ASSIGNMENT = "ROLE_ASSIGNMENT_CHANGE"
        val RELATION_CREATE = listOf("RELATION_CREATE")
        val RELATION_DELETE_CREATE = listOf("RELATION_CREATE", "RELATION_DELETE")
        const val UPDATED = """{"eventType":"ObjectChanged.v2","typeId":"$MEMBER","change":"UPDATED"}"""

        const val RELATED = """{"eventType":"RelationChanged.v2","relationTypeId":"$UNIT_LINK","change":"CREATED"}"""

        fun path(name: String, relation: String) =
            """{"op":"attr","source":"resource","name":"$name","path":["$relation"]}"""

        fun own(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""

        fun literal(value: String, type: String = "TEXT") = """{"op":"literal","type":"$type","value":"$value"}"""

        fun equal(left: String, value: String) = """{"op":"eq","args":[$left,${literal(value)}]}"""

        val NAME_BERICHTE = equal(path("name", UNIT_LINK), "berichte")
        val HINWEIS_FEHLT = """{"op":"isNull","args":[${path("hinweis", UNIT_LINK)}]}"""
        val MARKE_REIN = equal(own("marke"), "rein")

        fun decide(id: String, condition: String) = """{"ruleId":"$id","typeId":"$MEMBER","when":$condition,
            "effect":{"kind":"DECIDE","decision":"JA","explanation":"Bedingung trifft zu"}}"""

        /** Prozess [id], der nach der Regel [rule] den Rollenbefehl [command] für die Person des Eintrags ausführt. */
        fun roleProcess(id: String, rule: String, command: String, trigger: String = UPDATED) = """{"id":"$id",
            "trigger":$trigger,"steps":[{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"$rule"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"wirken","otherwise":"END"},
              {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"$command","fields":{
                "identityId":${path("\$id", PERSON_LINK)},"roleId":${literal(ROLE.toString(), "UUID")}}}]}"""

        fun paket(rules: List<String>, processes: List<String>) = """{"formatVersion":"1","packageId":"urheber",
            "version":"1","schemaRefs":["$MEMBER","$UNIT","identity"],"rules":[${rules.joinToString(",")}],
            "processes":[${processes.joinToString(",")}]}""".toByteArray()

        fun rolle(condition: String, trigger: String = UPDATED) =
            paket(listOf(decide("trifft", condition)), listOf(roleProcess(ROLLE, "trifft", "ASSIGN_ROLE", trigger)))

        val KOPIE = paket(listOf(decide("trifft", equal(own("marke"), "berichte"))), listOf(
            """{"id":"kopie","trigger":$RELATED,
              "steps":[{"stepId":"kopieren","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(MEMBER)},"objectId":${own("\$id")},
                "properties":{"marke":${path("name", UNIT_LINK)}}}}]}""",
            roleProcess(ROLLE, "trifft", "ASSIGN_ROLE"),
        ))

        val BERECHNET = paket(listOf(
            """{"ruleId":"bereich","typeId":"$MEMBER","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"bereich","value":${path("name", UNIT_LINK)}}}""",
            decide("trifft", equal(own("bereich"), "berichte")),
        ), listOf(roleProcess(ROLLE, "trifft", "ASSIGN_ROLE")))

        val REPORT_ACCESS = paket(listOf(
            """{"ruleId":"bereich","typeId":"$MEMBER","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"bereich","value":${path("name", UNIT_LINK)}}}""",
            decide("trifft", equal(own("bereich"), "berichte")),
            decide("beenden", equal(own("bereich"), "haus")),
        ), listOf(
            roleProcess(ROLLE, "trifft", "ASSIGN_ROLE"),
            roleProcess("entzug", "beenden", "END_ASSIGNMENT"),
        ))

        /** Wie [BERECHNET] mit [value] als Ausdruck von `bereich`. */
        private fun bereich(value: String) = paket(listOf(
            """{"ruleId":"bereich","typeId":"$MEMBER","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"bereich","value":$value}}""",
            decide("trifft", equal(own("bereich"), "berichte")),
        ), listOf(roleProcess(ROLLE, "trifft", "ASSIGN_ROLE")))

        /** Ab `anstoss` = `an` schreibt Schritt 1 `marke` aus dem Pfad, der Rollenbefehl liest `bereich`. */
        val ZWEISTUFIG = paket(listOf(
            """{"ruleId":"zwischen","typeId":"$MEMBER","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"zwischen","value":${own("marke")}}}""",
            """{"ruleId":"bereich","typeId":"$MEMBER","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
              "attributeId":"bereich","value":${own("zwischen")}}}""",
            decide("trifft", equal(own("anstoss"), "an")),
        ), listOf("""{"id":"$ROLLE","trigger":$UPDATED,
            "steps":[{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"trifft"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"kopieren","otherwise":"END"},
              {"stepId":"kopieren","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(MEMBER)},"objectId":${own("\$id")},
                "properties":{"marke":${path("name", UNIT_LINK)}}}},
              {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"$ASSIGN","fields":{
                "identityId":${path("\$id", PERSON_LINK)},"roleId":{"op":"if","args":[
                  ${equal(own("bereich"), "berichte")},${literal(ROLE.toString(), "UUID")},
                  ${literal(ROLE.toString(), "UUID")}]}}}]}"""))

        private fun zweig(chosen: String, otherwise: String) =
            bereich("""{"op":"if","args":[${equal(own("anstoss"), "an")},$chosen,$otherwise]}""")

        /** Der Name der Einheit, wenn `anstoss` gesetzt ist, sonst `marke`. */
        private val ZWEIG = zweig(path("name", UNIT_LINK), own("marke"))

        /** `berichte`, wenn die Einheit so heißt oder `anstoss` gesetzt ist. */
        private val ODER = bereich("""{"op":"if","args":[{"op":"or","args":[
            ${equal(path("name", UNIT_LINK), "berichte")},${equal(own("anstoss"), "an")}]},
            ${literal("berichte")},${literal("haus")}]}""")

        /**
         * [change] schreibt die Eingabe für den Handelnden der Lage und ergibt [changes] Versionen, danach folgt
         * `anstoss` = [trigger]. [runs] Instanzen lesen `berichte`, [ended] gelten einer Version davor; beide zählen
         * die Instanzen der Berechnungen mit.
         */
        class Eingabe(
            val paket: ByteArray, val values: Map<String, String>, val trigger: String, val runs: Int,
            val ended: Int = 0, val changes: Int = 0, val byV: Boolean = true,
            val change: (ProzessUrheberFixture, SecurityContext, UUID) -> Unit,
        )

        /** Der Handelnde nennt eine Einheit [name], X danach [reset]; V hängt den Eintrag an sie. */
        private fun umgehaengt(name: String, reset: String? = null) =
            { test: ProzessUrheberFixture, writer: SecurityContext, member: UUID ->
                val unit = test.unit(test.x, "neu")
                test.write(writer, UNIT, unit, "name", name)
                if (reset != null) test.write(test.x, UNIT, unit, "name", reset)
                test.unrelate(test.v, member, UNIT_LINK)
                test.relate(test.v, member, UNIT_LINK, unit)
            }

        private val HAUS = mapOf("marke" to "haus", "anstoss" to "aus")

        /** Lagen aus ADR-0125: Ablauf A-3 ohne und mit Wechsel, mit zurückgesetztem `x`, Beispiel zu Option M. */
        val EINGABEN = mapOf(
            "zweig" to Eingabe(ZWEIG, mapOf("marke" to "berichte", "anstoss" to "aus"), "nein", runs = 2,
                change = umgehaengt("leer")),
            "wechsel" to Eingabe(ZWEIG, HAUS, "an", runs = 1, ended = 2, change = umgehaengt("berichte")),
            "zurueck" to Eingabe(ZWEIG, HAUS, "an", runs = 1, ended = 2, change = umgehaengt("leer", "berichte")),
            "oder" to Eingabe(ODER, mapOf("anstoss" to "an"), "aus", runs = 2, byV = false,
                change = umgehaengt("berichte")),
            "direkt" to Eingabe(zweig(own("marke"), literal("haus")), HAUS, "an", runs = 1, ended = 3, changes = 1) {
                test, writer, member -> test.write(writer, MEMBER, member, "marke", "berichte")
            },
        )

        val ZUWEISUNGSLAGE = paket(
            listOf(decide("rein", MARKE_REIN), decide("raus", equal(own("marke"), "raus"))),
            listOf(roleProcess(ROLLE, "rein", "ASSIGN_ROLE"), roleProcess("ende", "raus", "END_ASSIGNMENT")),
        )

        /** Prozess mit dem Relationsbefehl [command] vom Eintrag zur Identität aus `ziel`, ein Wechsel von `vorher`. */
        fun beziehung(command: String) = paket(emptyList(), listOf("""{"id":"beziehung","trigger":$UPDATED,"steps":[
            {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"$command","fields":{
              ${if (command == "REPLACE_RELATION") "\"previousTargetId\":${own("vorher")}," else ""}
              "relationTypeId":${literal(PERSON_LINK)},"sourceId":${own("\$id")},"targetId":${own("ziel")}}}]}"""))

        val KENNUNG_BELEGT = """{"formatVersion":"1","packageId":"urheber","version":"1","schemaRefs":["identity"],
            "rules":[{"ruleId":"trifft","typeId":"identity","when":{"op":"exists","args":[${own(SECRET)}]},
              "effect":{"kind":"DECIDE","decision":"JA","explanation":"Kennung belegt"}}],
            "processes":[{"id":"$ROLLE",
              "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
              "steps":[{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"trifft"},
                {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"wirken","otherwise":"END"},
                {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                  "identityId":${own("\$id")},"roleId":${literal(ROLE.toString(), "UUID")}}}]}]}""".toByteArray()

        /** Schritt 1 schreibt `marke` aus dem Pfad und `anstoss` aus sich selbst, danach folgt der Rollenbefehl. */
        val FREMDSTAND = paket(
            listOf(decide("trifft", equal(own("marke"), "berichte"))),
            listOf("""{"id":"$ROLLE","trigger":{"eventType":"ObjectChanged.v2","typeId":"$MEMBER","change":"CREATED"},
              "steps":[{"stepId":"kopieren","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(MEMBER)},"objectId":${own("\$id")},"properties":{
                  "marke":${path("name", UNIT_LINK)},
                  "anstoss":{"op":"coalesce","args":[${own("anstoss")},${literal("leer")}]}}}},
              {"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"trifft"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"wirken","otherwise":"END"},
              {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"$ASSIGN","fields":{
                "identityId":${path("\$id", PERSON_LINK)},"roleId":${literal(ROLE.toString(), "UUID")}}}]}"""),
        )

        /** Eine Regel am Pfad führt zu Schritt 1, der `marke` setzt, oder an ihm vorbei; danach folgt [command]. */
        fun pfadregel(command: String) = paket(
            listOf(decide("unter", equal(path("name", UNIT_LINK), "berichte")),
                decide("trifft", equal(own("marke"), "berichte")), decide("geben", equal(own("anstoss"), "geben"))),
            listOf("""{"id":"$ROLLE","trigger":{"eventType":"ObjectChanged.v2","typeId":"$MEMBER","change":"CREATED"},
              "steps":[{"stepId":"einheit","type":"EVALUATE_RULE","ruleId":"unter"},
              {"stepId":"weg","type":"BRANCH","on":"einheit","then":"setzen","otherwise":"pruefen"},
              {"stepId":"setzen","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(MEMBER)},"objectId":${own("\$id")},"properties":{"marke":${literal("berichte")}}}},
              {"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"trifft"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"wirken","otherwise":"END"},
              {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"$command","fields":{
                "identityId":${path("\$id", PERSON_LINK)},"roleId":${literal(ROLE.toString(), "UUID")}}}]}""",
                roleProcess("geben", "geben", ASSIGN)),
        )

        /** Schritt 1 kopiert den Namen der Einheit, ohne sie [missing], nach `marke`; danach folgt [command]. */
        fun pfadkopie(command: String, missing: String) = paket(
            listOf(decide("trifft", equal(own("marke"), "berichte")), decide("geben", equal(own("anstoss"), "geben"))),
            listOf("""{"id":"$ROLLE","trigger":{"eventType":"ObjectChanged.v2","typeId":"$MEMBER","change":"CREATED"},
              "steps":[{"stepId":"kopieren","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                "typeId":${literal(MEMBER)},"objectId":${own("\$id")},"properties":{"marke":{"op":"coalesce","args":[
                  ${path("name", UNIT_LINK)},${literal(missing)}]}}}},
              {"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"trifft"},
              {"stepId":"wahl","type":"BRANCH","on":"pruefen","then":"wirken","otherwise":"END"},
              {"stepId":"wirken","type":"APPLY_COMMAND","commandType":"$command","fields":{
                "identityId":${path("\$id", PERSON_LINK)},"roleId":${literal(ROLE.toString(), "UUID")}}}]}""",
                roleProcess("geben", "geben", ASSIGN)),
        )

        fun entfernen() = beziehung("DELETE_RELATION")
    }
}
