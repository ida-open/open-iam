package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ArchivePage
import io.github.pt9912.openiam.blf.api.ClearValue
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.DeletionLogArchive
import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPage
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPort
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.ReidentifiedValues
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Die Typen der Kennungen, Cursor und Texte an den Signaturen der Driving Ports und der Ablage: `grantId`, `runId` und `objectId` sind UUID, `cursor`, `markId`, `payload`, `typeId`,
 * `attributeId` und `commandId` Text, `limit` eine ganze Zahl. Die Prüfung liest die Java-Signatur; ob ein Wert fehlen
 * darf, halten die Fälle der Ports.
 */
class PseudonymTypesTest {
    private val packages = Regex("[a-z0-9_]+\\.")

    private fun short(typeName: String) = typeName.replace(packages, "")

    /** Die Signatur der Operation [name]; der Name einer Operation mit `TenantId` trägt ein Suffix (Wertklasse). */
    private fun signature(type: Class<*>, name: String) =
        type.methods.single { it.name == name || it.name.startsWith("$name-") }.let { method ->
            method.genericParameterTypes.map { short(it.typeName) } to short(method.genericReturnType.typeName)
        }

    private fun getter(type: Class<*>, property: String) =
        type.getMethod("get${property.replaceFirstChar { it.uppercase() }}").genericReturnType.typeName

    /** @spec SPEC-484 Typen */
    @Test
    fun `die Rueckfuehrung nennt grantId und objectId als UUID, alles Uebrige als Text`() {
        val port = ReidentificationPort::class.java
        assertEquals(
            listOf("SecurityContext", "String", "UUID", "List<String>", "ReidentificationPurpose", "String") to "UUID",
            signature(port, "request"),
        )
        assertEquals(listOf("SecurityContext", "UUID") to "ReidentificationGrant", signature(port, "read"))
        assertEquals(
            listOf("SecurityContext", "UUID", "GrantDecision", "String") to "void",
            signature(port, "decide"),
        )
        assertEquals(listOf("SecurityContext", "UUID") to "ReidentifiedValues", signature(port, "execute"))
        assertEquals(UUID::class.java.name, getter(ReidentificationGrant::class.java, "grantId"))
        assertEquals(UUID::class.java.name, getter(GrantObject::class.java, "id"))
        assertEquals(String::class.java.name, getter(GrantObject::class.java, "typeId"))
        assertEquals("Map<String, ClearValue>", short(getter(ReidentifiedValues::class.java, "values")))
        assertEquals(String::class.java.name, getter(ClearValue::class.java, "value"))
    }

    /** @spec SPEC-484 Typen */
    @Test
    fun `die Laeufe nennen runId als UUID, cursor als Text und limit als ganze Zahl`() {
        val port = PseudonymizationRunPort::class.java
        assertEquals(
            listOf("SecurityContext", "String", "Integer") to "PseudonymizationRunPage",
            signature(port, "list"),
        )
        assertEquals(listOf("SecurityContext", "UUID") to "PseudonymizationRunView", signature(port, "read"))
        assertEquals(listOf("SecurityContext", "UUID", "String") to "void", signature(port, "resume"))
        assertEquals(UUID::class.java.name, getter(PseudonymizationRunView::class.java, "runId"))
        assertEquals(String::class.java.name, getter(PseudonymizationRunView::class.java, "typeId"))
        assertEquals(String::class.java.name, getter(PseudonymizationRunView::class.java, "attributeId"))
        assertEquals(String::class.java.name, getter(PseudonymizationRunView::class.java, "sealKeyId"))
        assertEquals(String::class.java.name, getter(PseudonymizationRunPage::class.java, "nextCursor"))
    }

    /** @spec SPEC-411 Nr. 1 */
    @Test
    fun `die Ablage nennt markId, payload und cursor als Text, objectId als UUID und limit als ganze Zahl`() {
        val (deletionArguments, deletionResult) = signature(DeletionLogArchive::class.java, "list")
        assertEquals(listOf("Instant", "String", "int"), deletionArguments.drop(1))
        assertEquals("ArchivePage<DeletionEntry>", deletionResult)
        val (markArguments, markResult) = signature(DurableMarkArchive::class.java, "list")
        assertEquals(listOf("MarkCategory", "String", "int"), markArguments.drop(1))
        assertEquals("ArchivePage<MarkEntry>", markResult)
        assertEquals(String::class.java.name, getter(MarkEntry::class.java, "markId"))
        assertEquals(String::class.java.name, getter(MarkEntry::class.java, "payload"))
        assertEquals(Instant::class.java.name, getter(MarkEntry::class.java, "recordedAt"))
        assertEquals(UUID::class.java.name, getter(DeletionEntry::class.java, "objectId"))
        assertEquals(Instant::class.java.name, getter(DeletionEntry::class.java, "deletedAt"))
        assertEquals(String::class.java.name, getter(ArchivePage::class.java, "nextCursor"))
    }
}
