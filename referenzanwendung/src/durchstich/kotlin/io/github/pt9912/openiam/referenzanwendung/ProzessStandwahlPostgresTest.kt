package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Assignment
import io.github.pt9912.openiam.referenzanwendung.ProzessRechteFixture.Audit
import java.nio.file.Path
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/**
 * Standwahl am produktiven Prozessschritt gegen PostgreSQL mit aktivem Modell und der Zuweisungsschranke: das Beispiel
 * der Bedrohung aus LH-FA-50 g) mit den Prozessen des Referenzpakets. Ein Principal ohne Identität (P1) setzt die
 * Abteilung der Identität [ProzessRechteFixture.own] auf `vertrieb` (I1), danach setzt ihr eigener Principal (P2) sie
 * auf `berichte` (I2). Beide Instanzen laufen erst danach, in erzwungener Reihenfolge: Die andere wartet, bis die erste
 * endet.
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

    private companion object {
        const val DEFINITION = "rolle_bei_aenderung"
    }
}
