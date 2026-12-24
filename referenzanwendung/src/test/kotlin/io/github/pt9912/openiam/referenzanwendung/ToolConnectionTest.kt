package io.github.pt9912.openiam.referenzanwendung

import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.lang.reflect.Proxy
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.Driver
import java.sql.DriverManager
import java.sql.DriverPropertyInfo
import java.sql.SQLException
import java.util.Properties
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import kotlin.concurrent.thread
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Verbindungsaufbau der Upgrade-Profile und der Audit-Prüfung: Ein Fehler nennt Variable und SQLSTATE und gibt ein
 * Kennwort aus der JDBC-Adresse weder in der Ausnahme noch im Protokoll des Treibers aus; eine gültige Adresse liefert
 * die Verbindung.
 */
class ToolConnectionTest {
    /**
     * Je Fehlerart des Treibers nennen Meldung, Ursachen und Stacktrace das Kennwort der Adresse nicht.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Eine ungültige Adresse mit Kennwort erscheint weder in der Meldung noch im Stacktrace`() {
        for (url in INVALID) {
            val failure = assertThrows<SQLException>(url) { ToolConnection.open(VARIABLE, url) }

            assertTrue(failure.message.orEmpty().contains(VARIABLE), url)
            assertFalse(failure.stackTraceToString().contains(PASSWORD), url)
            assertNull(failure.cause, url)
            assertNull(failure.nextException, url)
            assertEquals(0, failure.suppressed.size, url)
        }
    }

    /**
     * Der Treiber warnt bei einem Port, der keine Zahl ist, mit einem Teil der Adresse.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Der Treiber protokolliert während des Aufbaus nichts und behält danach seine Stufe`() {
        val driver = Logger.getLogger("org.postgresql")
        val previous = driver.level
        val records = mutableListOf<String>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) { records += record.message }
            override fun flush() = Unit
            override fun close() = Unit
        }
        driver.level = Level.WARNING
        driver.addHandler(handler)
        try {
            for (url in INVALID) assertThrows<SQLException>(url) { ToolConnection.open(VARIABLE, url) }

            assertEquals(emptyList<String>(), records)
            assertEquals(Level.WARNING, driver.level)
        } finally {
            driver.removeHandler(handler)
            driver.level = previous
        }
    }

    /**
     * Die Adresse ist gültig und enthält ein Kennwort.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Ein nicht erreichbarer Server meldet die Variable und den SQLSTATE`() {
        val port = ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { it.localPort }

        val failure = assertThrows<SQLException> {
            ToolConnection.open(VARIABLE, "jdbc:postgresql://127.0.0.1:$port/db?user=betrieb&password=$PASSWORD")
        }

        assertEquals("08001", failure.sqlState)
        assertEquals("Keine Verbindung mit der Adresse aus $VARIABLE (SQLSTATE 08001)", failure.message)
        assertFalse(failure.stackTraceToString().contains(PASSWORD))
    }

    /**
     * Der Server weist die Anmeldung mit einem Text ab, der das Kennwort enthält.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Eine abgewiesene Anmeldung meldet die Variable und den SQLSTATE ohne den Text des Servers`() {
        ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { server ->
            thread(isDaemon = true) { rejectLogins(server) }

            val failure = assertThrows<SQLException> {
                ToolConnection.open(VARIABLE, "jdbc:postgresql://127.0.0.1:${server.localPort}/db" +
                    "?user=betrieb&password=$PASSWORD&sslmode=disable&gssEncMode=disable")
            }

            assertEquals("28P01", failure.sqlState)
            assertEquals("Keine Verbindung mit der Adresse aus $VARIABLE (SQLSTATE 28P01)", failure.message)
            assertFalse(failure.stackTraceToString().contains(PASSWORD))
        }
    }

    /** Ein angemeldeter Treiber erhält die Adresse unverändert; seine Verbindung kommt beim Aufrufer an. */
    @Test
    fun `Eine gültige Adresse liefert die Verbindung des Treibers`() {
        val url = "probe:db?user=betrieb&password=$PASSWORD"
        val connection = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Connection::class.java)) { _, method, _ ->
            error("unerwarteter Aufruf ${method.name}")
        } as Connection
        withDriver({ requested -> connection.takeIf { requested == url } }) {
            assertSame(connection, ToolConnection.open(VARIABLE, url))
        }
    }

    /**
     * Ein Treiber kann den Aufbau auch mit einer anderen Ausnahme als `SQLException` abbrechen.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Eine andere Ausnahme des Treibers meldet die Variable ohne Text und Ursache des Treibers`() {
        withDriver({ requested -> error("Adresse nicht lesbar: $requested") }) {
            val failure = assertThrows<SQLException> {
                ToolConnection.open(VARIABLE, "probe:db?user=betrieb&password=$PASSWORD")
            }

            assertEquals("Keine Verbindung mit der Adresse aus $VARIABLE (SQLSTATE unbekannt)", failure.message)
            assertNull(failure.sqlState)
            assertNull(failure.cause)
            assertFalse(failure.stackTraceToString().contains(PASSWORD))
        }
    }

    /** In den Klassendateien der Referenzanwendung steht `DriverManager` allein an der gemeinsamen Stelle. */
    @Test
    fun `Allein die gemeinsame Stelle öffnet eine JDBC-Adresse`() {
        val classes = Path.of(Referenzschema::class.java.protectionDomain.codeSource.location.toURI())
        val callers = Files.walk(classes).use { files ->
            files.filter { it.toString().endsWith(".class") }
                .filter { Files.readString(it, Charsets.ISO_8859_1).contains("java/sql/DriverManager") }
                .map { it.fileName.toString() }.toList()
        }

        assertEquals(listOf("ToolConnection.class"), callers)
    }

    /**
     * Die Profile, die vor der Verbindung allein eine DDL-Datei lesen, enden wie jede unbehandelte Ausnahme mit 1,
     * ebenso das Profil der Formtabellen der Werte mit gültiger Schemadatei und Frist.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Ein Upgrade-Profil endet bei ungültiger Adresse mit Status 1 und ohne Kennwort`(@TempDir directory: Path) {
        val ddl = Files.writeString(directory.resolve("up.sql"), "SELECT 1").toString()
        val profiles = mapOf(
            "recalculation-stand-upgrade" to "OPENIAM_RECALCULATION_UPGRADE_JDBC_URL",
            "recalculation-block-upgrade" to "OPENIAM_RECALCULATION_BLOCK_UPGRADE_JDBC_URL",
            "process-activation-upgrade" to "OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL",
            "replay-catalog-upgrade" to "OPENIAM_REPLAY_CATALOG_JDBC_URL",
        )
        for ((profile, variable) in profiles) {
            val (status, output) = start("Referenzschema", mapOf(variable to PORT_IS_PASSWORD), ddl, profile)

            assertEquals(1, status, output)
            assertTrue(output.contains("Keine Verbindung mit der Adresse aus $variable"), output)
            assertFalse(output.contains(PASSWORD), output)
        }

        val variable = "OPENIAM_VALUE_FORM_UPGRADE_JDBC_URL"
        val schema = valueFormSchema(directory, valueFormDocument())
        Files.writeString(Files.createDirectory(directory.resolve(VALUE_FORMS)).resolve("up.sql"), "SELECT 1")
        val environment = mapOf(variable to PORT_IS_PASSWORD, ValueFormUpgradePlan.SCHEMA to schema,
            ValueFormUpgradePlan.RETENTION to "30")
        val (status, output) = start("Referenzschema", environment, directory.toString(), "value-form-upgrade")

        assertEquals(1, status, output)
        assertTrue(output.contains("Keine Verbindung mit der Adresse aus $variable"), output)
        assertFalse(output.contains(PASSWORD), output)
    }

    /**
     * Beide Ausgaben des Prozesses enthalten allein die Ergebniszeile.
     * @spec LH-FA-15 · keine Secret-Ausgabe
     */
    @Test
    fun `Die Audit-Prüfung endet bei ungültiger Adresse mit Status 2 und allein ihrer Ergebniszeile`(
        @TempDir directory: Path,
    ) {
        val keys = Files.writeString(directory.resolve("keys.tsv"), "scope\tINSTALLATION\t-\t-\n")

        val (status, output) = start("AuditChainVerification", mapOf(
            "OPENIAM_AUDIT_VERIFY_JDBC_URL" to PORT_IS_PASSWORD,
            "OPENIAM_AUDIT_VERIFY_INSTALLATION_ID" to "audit-start",
            "OPENIAM_AUDIT_VERIFY_KEYS" to keys.toString(),
        ))

        assertEquals(2, status, output)
        assertEquals("{\"result\":\"NOT_EXECUTED\",\"scope\":\"run\"}", output.trim())
    }

    /** Meldet während [block] einen Treiber für Adressen mit `probe:` an; [open] beantwortet seine Verbindungen. */
    private fun withDriver(open: (String) -> Connection?, block: () -> Unit) {
        val driver = object : Driver {
            override fun connect(requested: String, info: Properties) =
                if (acceptsURL(requested)) open(requested) else null
            override fun acceptsURL(requested: String) = requested.startsWith("probe:")
            override fun getPropertyInfo(requested: String, info: Properties) = emptyArray<DriverPropertyInfo>()
            override fun getMajorVersion() = 1
            override fun getMinorVersion() = 0
            override fun jdbcCompliant() = false
            override fun getParentLogger(): Logger = Logger.getLogger("probe")
        }
        DriverManager.registerDriver(driver)
        try {
            block()
        } finally {
            DriverManager.deregisterDriver(driver)
        }
    }

    /** Startet die Klasse in einer eigenen JVM; liefert Status und beide Ausgaben. */
    private fun start(type: String, environment: Map<String, String>, vararg args: String): Pair<Int, String> {
        val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val builder = ProcessBuilder(listOf(java, "-Xmx128m", "${javaClass.packageName}.$type") + args)
        builder.environment() += environment + ("CLASSPATH" to System.getProperty("java.class.path"))
        val process = builder.redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        return process.waitFor() to output
    }

    /** Weist jede Verbindung ab, bis der Aufrufer [server] schließt. */
    private fun rejectLogins(server: ServerSocket) {
        try {
            while (true) server.accept().use(::rejectLogin)
        } catch (closed: SocketException) {
            if (!server.isClosed) throw closed
        }
    }

    /** Liest die erste Nachricht des Clients und antwortet mit einer `ErrorResponse` (SQLSTATE 28P01). */
    private fun rejectLogin(socket: Socket) {
        val input = DataInputStream(socket.getInputStream())
        input.readNBytes(input.readInt() - Int.SIZE_BYTES)
        val fields = ByteArrayOutputStream()
        for (field in listOf("SFATAL", "VFATAL", "C28P01", "MKennwort $PASSWORD abgewiesen")) {
            fields.write(field.toByteArray())
            fields.write(0)
        }
        fields.write(0)
        DataOutputStream(socket.getOutputStream()).apply {
            writeByte('E'.code)
            writeInt(fields.size() + Int.SIZE_BYTES)
            write(fields.toByteArray())
            flush()
        }
    }

    private companion object {
        const val PASSWORD = "GEHEIM"
        const val VARIABLE = "OPENIAM_PROBE_JDBC_URL"
        const val PORT_IS_PASSWORD = "jdbc:postgresql://betrieb:$PASSWORD@127.0.0.1/db"

        /** Unbekanntes Schema, Benutzerinformation ohne und mit Port, Port zu groß, falsche Kodierung. */
        val INVALID = listOf(
            "unsinn://127.0.0.1/db?user=betrieb&password=$PASSWORD",
            PORT_IS_PASSWORD,
            "jdbc:postgresql://betrieb:$PASSWORD@127.0.0.1:1/db",
            "jdbc:postgresql://127.0.0.1:99999/db?user=betrieb&password=$PASSWORD",
            "jdbc:postgresql://127.0.0.1/db?user=betrieb&password=$PASSWORD%ZZ",
        )
    }
}
