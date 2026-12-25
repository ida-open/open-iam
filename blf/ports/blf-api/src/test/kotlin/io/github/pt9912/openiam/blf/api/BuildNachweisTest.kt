package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.DataInputStream

/** Nachweis des Test-Laufs: die JDK, die der Task nennt, und das Uebersetzungsziel Java 21. */
class BuildNachweisTest {
    /** @spec SPEC-199 Laufachse */
    @Test
    fun `der Lauf steht auf der JDK, die sein Task nennt`() {
        assertEquals(System.getProperty("openiam.jvm.test").toInt(), Runtime.version().feature())
    }

    /** @spec SPEC-199 Übersetzung für die ältere JDK-Version */
    @Test
    fun `die Klassen sind fuer Java 21 uebersetzt`() {
        val classFile = checkNotNull(javaClass.getResourceAsStream("BuildNachweisTest.class"))
        val major = DataInputStream(classFile).use {
            it.skipNBytes(MAJOR_OFFSET)
            it.readUnsignedShort()
        }
        assertEquals(CLASS_MAJOR_JAVA_21, major)
    }

    private companion object {
        const val MAJOR_OFFSET = 6L
        const val CLASS_MAJOR_JAVA_21 = 65
    }
}
