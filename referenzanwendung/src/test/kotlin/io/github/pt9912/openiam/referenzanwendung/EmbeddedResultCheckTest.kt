package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class EmbeddedResultCheckTest {
    @TempDir
    lateinit var run: Path

    /** @spec SPEC-542 Anm. 10 Nr. 1 Klassen ohne Messwerte, zwei Instanzen und ein weiterer Fall. */
    @Test
    fun `getrennte Gruppen mit gleichzeitig laufenden Fällen und ein serieller Lauf`() {
        prepare()
        checkEmbeddedResults(run, 2, run)
        Files.writeString(run.resolve("1/events"), first + second)
        Files.writeString(run.resolve("selection-1"), "a\nb\n")
        checkEmbeddedResults(run, 1, run)
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 Eine fehlende Methode, eine geteilte Klasse und rein serielle Gruppen fallen auf. */
    @Test
    fun `die Klasse allein genügt nicht und zwei Gruppen müssen sich überschneiden`() {
        prepare()
        reject(first, second, "a\nb\nc\n")
        reject(first, second.replace("\t2\n", "\t4\n"))
        reject(first + second, second)
        reject(second, first)
        reject(first, "")
        report("A", "eins", "zwei", "drei")
        Files.delete(run.resolve("B.xml"))
        reject(first, second.replace("\tB\t", "\tA\t"))
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 Jede registrierte Instanz braucht genau einen Start und einen Erfolg. */
    @Test
    fun `fehlende übersprungene und doppelte Instanzen verhindern Erfolg`() {
        prepare()
        reject(first.replace("pass\ta/2", "skip\ta/2"), second)
        reject(first.substringBefore("start\ta/2"), second)
        reject(first + instance("a/2", "A", "zwei"), second)
        reject(first.replace("a/2", "a/1"), second)
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 Der Abgleich erkennt fremde Fälle auch bei gleicher Zahl der Ergebnisse. */
    @Test
    fun `fremde doppelte und fehlende JUnit-Ergebnisse verhindern Erfolg`() {
        prepare()
        val path = run.resolve("A.xml")
        val original = Files.readString(path)
        listOf("fremd", "eins").forEach { replacement ->
            Files.writeString(path, original.replace("zwei", replacement))
            reject(first, second)
        }
        Files.delete(path)
        reject(first, second)
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 Eine ausgewählte Methode ohne Registrierung fällt vor dem XML-Abgleich auf. */
    @Test
    fun `eine Methode ohne Instanz fehlt auch bei übereinstimmenden Berichten`() {
        prepare()
        Files.writeString(run.resolve("selection-1"), "a\nc\n")
        reject(first + "method\tc\tA\tweitere\t1\n", second, "a\nb\nc\n")
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 Eine fremde Registrierung trotz passender XML-Zeile gehört nicht zur Auswahl. */
    @Test
    fun `eine zusätzliche Instanz einer fremden Methode fällt auf`() {
        prepare()
        report("B", "drei", "fremd")
        reject(first, second + instance("c/1", "B", "fremd"))
    }

    /** @spec SPEC-542 Anm. 10 Nr. 1 Die Zuordnung darf keine Gruppe ohne Fälle lassen. */
    @Test
    fun `eine leere Gruppe fällt vor dem Vergleich der Laufzeiten auf`() {
        prepare()
        Files.writeString(run.resolve("selection-2"), "")
        Files.delete(run.resolve("B.xml"))
        val failure = reject(first, "", "a\n")
        check(failure.message.orEmpty().startsWith("Leere Gruppe"))
    }

    private fun reject(a: String, b: String, methods: String = "a\nb\n"): IllegalStateException {
        Files.writeString(run.resolve("methods"), methods)
        Files.writeString(run.resolve("1/events"), a)
        Files.writeString(run.resolve("2/events"), b)
        return assertThrows(IllegalStateException::class.java) { checkEmbeddedResults(run, 2, run) }
    }

    private val first = "method\ta\tA\tvorlage\t1\n" + instance("a/1", "A", "eins") + instance("a/2", "A", "zwei")
    private val second = "method\tb\tB\tdrei\t1\n" + instance("b", "B", "drei")

    private fun instance(id: String, owner: String, name: String) =
        "register\t$id\t$owner\t$name\t1\nstart\t$id\t$owner\t$name\t2\npass\t$id\t$owner\t$name\t4\n"

    private fun prepare() {
        Files.writeString(run.resolve("methods"), "a\nb\n")
        Files.writeString(Files.createDirectory(run.resolve("1")).resolve("events"), first)
        Files.writeString(Files.createDirectory(run.resolve("2")).resolve("events"), second)
        Files.writeString(run.resolve("selection-1"), "a\n")
        Files.writeString(run.resolve("selection-2"), "b\n")
        report("A", "eins", "zwei")
        report("B", "drei")
    }

    private fun report(owner: String, vararg names: String) {
        val cases = names.joinToString("") { """<testcase classname="$owner" name="$it"/>""" }
        Files.writeString(run.resolve("$owner.xml"), """<testsuite tests="${names.size}">$cases</testsuite>""")
    }
}
