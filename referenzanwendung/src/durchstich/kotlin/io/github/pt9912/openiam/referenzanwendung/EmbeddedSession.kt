package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.time.Instant
import org.junit.jupiter.api.extension.AnnotatedElementContext
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.io.TempDirFactory
import org.junit.platform.engine.TestExecutionResult
import org.junit.platform.engine.support.descriptor.MethodSource
import org.junit.platform.launcher.LauncherSession
import org.junit.platform.launcher.LauncherSessionListener
import org.junit.platform.launcher.TestExecutionListener
import org.junit.platform.launcher.TestIdentifier
import org.junit.platform.launcher.TestPlan

internal fun embeddedSetting(key: String): String =
    System.getProperty("openiam.embedded.$key") ?: checkNotNull(System.getenv(key)) { "Durchstich-Umgebung fehlt ($key)" }

/** Ein Fork belegt sein Verzeichnis vor der ersten Discovery. Ein Ersatzprozess darf es nicht wiederverwenden. */
internal class EmbeddedSession : LauncherSessionListener {
    override fun launcherSessionOpened(session: LauncherSession) {
        val run = System.getProperty("openiam.embedded.run")?.let { Path.of(it) } ?: return
        val group = occupy(run)
        System.setProperty("openiam.durchstich.jdbcUrl", Files.readString(group.resolve("url")).trim())
        System.setProperty("openiam.embedded.OPENIAM_ARCHIVE_DIR", group.resolve("archive").toString())
        val project = Files.readString(group.resolve("project")).trim()
        System.setProperty("openiam.embedded.OPENIAM_ARCHIVE_COMPOSE_PROJECT", project)
        val directory = group.resolve("tmp").toString()
        System.setProperty("openiam.embedded.tmp", directory)
        System.setProperty("java.io.tmpdir", directory)
        session.launcher.registerTestExecutionListeners(EmbeddedEvents(group.resolve("events")))
    }

    private fun occupy(run: Path): Path {
        val groups = Files.readString(run.resolve("groups")).trim().toInt()
        for (number in 1..groups) {
            val group = run.resolve(number.toString())
            try {
                Files.createFile(group.resolve("occupied"))
                Files.writeString(group.resolve("pid"), ProcessHandle.current().pid().toString())
                return group
            } catch (_: FileAlreadyExistsException) {
                continue
            }
        }
        error("Kein freier Embedded-Testprozess")
    }
}

internal fun TestPlan.methods(): List<TestIdentifier> =
    roots.flatMap { getDescendants(it) }.filter { it.source.orElse(null) is MethodSource }

/** Die Instanzen einer Testvorlage entstehen erst während der Ausführung. */
private class EmbeddedEvents(private val file: Path) : TestExecutionListener {
    override fun testPlanExecutionStarted(testPlan: TestPlan) {
        val group = file.parent
        val number = group.fileName.toString()
        val tmp = Path.of(System.getProperty("java.io.tmpdir"))
        check(Files.isSameFile(tmp, group.resolve("tmp")))
        Files.createFile(tmp.resolve("embedded-testprozess"))
        val selection = testPlan.methods().map { it.uniqueId }
        Files.write(group.parent.resolve("selection-$number"), selection, StandardOpenOption.CREATE_NEW)
        testPlan.methods().forEach {
            record("method", it)
            if (it.isTest) record("register", it)
        }
    }

    override fun dynamicTestRegistered(testIdentifier: TestIdentifier) {
        if (testIdentifier.isTest) record("register", testIdentifier)
    }

    override fun executionStarted(testIdentifier: TestIdentifier) {
        if (testIdentifier.isTest) record("start", testIdentifier)
    }

    override fun executionSkipped(testIdentifier: TestIdentifier, reason: String) {
        record("skip", testIdentifier)
    }

    override fun executionFinished(testIdentifier: TestIdentifier, testExecutionResult: TestExecutionResult) {
        if (testExecutionResult.status != TestExecutionResult.Status.SUCCESSFUL) {
            record("failed", testIdentifier)
        } else if (testIdentifier.isTest) {
            record("pass", testIdentifier)
        }
    }

    private fun record(event: String, id: TestIdentifier) {
        val source = id.source.orElse(null) as? MethodSource
        val fields = listOf(event, id.uniqueId, source?.className.orEmpty(), id.displayName, Instant.now().toEpochMilli())
        val line = fields.joinToString("\t", postfix = "\n")
        Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND)
    }
}

/** JUnit legt jedes temporäre Testverzeichnis unter dem eigenen Prozessverzeichnis an. */
internal class EmbeddedTempDirectory : TempDirFactory {
    override fun createTempDirectory(elementContext: AnnotatedElementContext, extensionContext: ExtensionContext): Path =
        Files.createTempDirectory(Path.of(checkNotNull(System.getProperty("openiam.embedded.tmp"))), "junit-")
}
