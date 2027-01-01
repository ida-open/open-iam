package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.io.File
import java.lang.reflect.Modifier
import java.util.jar.JarFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Driving Ports und ihre Umsetzungen auf dem Klassenpfad der Referenzanwendung gegen die Einordnung.
 *
 * Grenze: Ein Lambda einer Port-Schnittstelle führt keine Klasse; die Hüllen der Komposition prüft
 * [ActivityPortsTest] an den gebundenen Ports.
 */
class DrivingPortInventoryTest {
    /**
     * Jede offene Schnittstelle der beiden API-Module ist Driving Port oder steht in der Liste der übrigen. Jede
     * Operation eines Driving Ports ist lesend oder ändernd.
     *
     * @spec SPEC-279 Nr. 1 Liste der Driving Ports
     * @spec SPEC-401 Nr. 3 d) lesende und ändernde Operationen
     */
    @Test
    fun `jede Schnittstelle und jede Operation ist eingeordnet`() {
        val schnittstellen = Klassenpfad.klassen(BLF_API).plus(Klassenpfad.klassen(IAM_API))
            .filter { it.isInterface && !it.isSealed && !it.isAnnotation && Modifier.isPublic(it.modifiers) }
        val namen = schnittstellen.map { it.name.substringAfterLast('.') }.sorted()
        assertEquals((DrivingPorts.OPERATIONEN.keys + DrivingPorts.UEBRIGE).sorted(), namen)
        for (port in schnittstellen) {
            val eingeordnet = DrivingPorts.OPERATIONEN[port.simpleName] ?: continue
            assertEquals(emptySet<String>(), eingeordnet.lesend intersect eingeordnet.aendernd, port.simpleName)
            assertEquals((eingeordnet.lesend + eingeordnet.aendernd).sorted(), operationen(port).sorted(), port.simpleName)
        }
    }

    /**
     * Jede Klasse der Module, die einen Driving Port mit ändernden Operationen umsetzt, hat in [ActivityPorts] je
     * Operation einen Aufruf. Allein eine Hülle der Komposition, die an eine solche Klasse weiterreicht, steht daneben.
     *
     * @spec SPEC-401 Nr. 3 d) jede Umsetzung eines Driving Ports
     */
    @Test
    fun `jede Umsetzung hat je aendernder Operation einen Fall`() {
        val ports = Klassenpfad.klassen(BLF_API).plus(Klassenpfad.klassen(IAM_API)).filter {
            DrivingPorts.OPERATIONEN[it.simpleName]?.aendernd.orEmpty().isNotEmpty()
        }
        val gefunden = Klassenpfad.produktiv().filterNot { it.isInterface || Modifier.isAbstract(it.modifiers) }
            .flatMap { klasse ->
                ports.filter { it.isAssignableFrom(klasse) }.flatMap { port ->
                    aendernd(port).map { "${klasse.name.substringAfterLast('.')}/${port.simpleName}.$it" }
                }
            }.toSet()
        val geprueft = ActivityPorts.alle.filter { it.port in ports }.flatMap { umsetzung ->
            umsetzung.aufrufe().map { "${umsetzung.klasse.simpleName}/${umsetzung.port.simpleName}.${it.operation}" }
        }.toSet()
        val huellen = aendernd(ports.single { it.simpleName == "ObjectCommandPort" })
            .map { "$HUELLE/ObjectCommandPort.$it" }
        assertEquals((geprueft + huellen).sorted(), gefunden.sorted())
    }

    /**
     * Der Klassenpfad führt alle Module des Hexagons, damit keine Umsetzung unbemerkt fehlt.
     *
     * @spec SPEC-279 Nr. 2
     */
    @Test
    fun `der Klassenpfad fuehrt die Module des Hexagons`() {
        val module = Klassenpfad.module()
        assertTrue(module.containsAll(HEXAGON), "${HEXAGON - module} fehlt")
    }

    private fun aendernd(port: Class<*>) = DrivingPorts.OPERATIONEN.getValue(port.simpleName).aendernd

    private fun operationen(port: Class<*>): Set<String> = port.methods
        .filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }.map { it.name }.toSet()

    private companion object {
        val BLF_API = BlfException::class.java
        val IAM_API = IamBackgroundWorkPort::class.java
        const val HUELLE = "Basiskomposition\$commands\$1"
        val HEXAGON = setOf(
            "blf-api", "blf-model", "blf-rules", "blf-engine", "blf-process", "blf-catalog", "blf-security",
            "blf-policy", "open-iam-api", "open-iam-domain", "open-iam-identity", "open-iam-access",
            "open-iam-governance", "open-iam-provisioning", "referenzanwendung",
        )
    }
}

/** Klassen aus den Hauptquellen der Module; Testquellen, Test-Fixtures und die beiden Testkits zählen nicht dazu. */
private object Klassenpfad {
    private const val PAKET = "io/github/pt9912/openiam/"
    private val JAR = Regex(".*/([^/]+)/build/libs/[^/]+\\.jar")
    private val VERZEICHNIS = Regex(".*/([^/]+)/build/classes/(?:kotlin|java)/main")
    private val TESTKITS = setOf("blf-testing", "open-iam-testing")

    private val orte: Map<String, List<File>> = System.getProperty("java.class.path").split(File.pathSeparator)
        .filterNot { it.endsWith("-test-fixtures.jar") }
        .mapNotNull { ort ->
            val modul = (JAR.matchEntire(ort) ?: VERZEICHNIS.matchEntire(ort))?.groupValues?.get(1)
            modul?.takeIf { it !in TESTKITS }?.let { it to File(ort) }
        }.groupBy({ it.first }, { it.second })

    fun module(): Set<String> = orte.keys

    fun produktiv(): List<Class<*>> = orte.values.flatten().flatMap(::laden)

    /** Alle Klassen des Orts, aus dem [beispiel] stammt. */
    fun klassen(beispiel: Class<*>): List<Class<*>> = laden(File(beispiel.protectionDomain.codeSource.location.toURI()))

    private fun laden(ort: File): List<Class<*>> {
        val eintraege = if (ort.isDirectory) {
            ort.walkTopDown().filter { it.isFile }.map { it.relativeTo(ort).invariantSeparatorsPath }.toList()
        } else JarFile(ort).use { jar -> jar.stream().map { it.name }.toList() }
        return eintraege.filter { it.startsWith(PAKET) && it.endsWith(".class") }.map {
            Class.forName(it.removeSuffix(".class").replace('/', '.'), false, Klassenpfad::class.java.classLoader)
        }
    }
}
