package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.unsignedUuidOrder
import java.nio.ByteBuffer
import java.util.Random
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Ordnung einer Kennung: die vorzeichenlose Folge der 16 Bytes, ebenso die
 * Textform in Kleinbuchstaben. Der Test vergleicht die Bytefolge mit der Ordnung der Java-Textform nach
 * UTF-16-Einheiten (`String.compareTo`). Bei UUID-Text ist die Reihenfolge dieselbe wie bei UTF-8. Freien Text und
 * Seitenübergänge prüfen die Archiv-Portfälle nach SPEC-411 Nr. 5. Die PostgreSQL-Collation liegt außerhalb des Tests.
 */
class KennungOrderTest {
    private fun bytes(id: UUID): ByteArray =
        ByteBuffer.allocate(UUID_BYTES).putLong(id.mostSignificantBits).putLong(id.leastSignificantBits).array()

    private val unsignedBytes = Comparator<UUID> { left, right ->
        java.util.Arrays.compareUnsigned(bytes(left), bytes(right))
    }

    private val ids: List<UUID> = run {
        val firstBytes = listOf(0x00L, 0x7fL, 0x80L, 0xffL)
        val edges = firstBytes.flatMap { first ->
            listOf(
                UUID(first shl FIRST_BYTE_SHIFT, 0L), UUID(first shl FIRST_BYTE_SHIFT, -1L),
                UUID(0L, first shl FIRST_BYTE_SHIFT), UUID(-1L, first shl FIRST_BYTE_SHIFT),
            )
        }
        val random = Random(SEED)
        edges + List(RANDOM_IDS) { UUID(random.nextLong(), random.nextLong()) }
    }

    /**
     * @spec SPEC-441 Nr. 4 e)
     * @spec SPEC-484 Nr. 3
     */
    @Test
    fun `die Textform in Kleinbuchstaben ordnet wie die vorzeichenlose Folge der 16 Bytes`() {
        assertEquals(ids.sortedWith(unsignedBytes), ids.sortedBy { it.toString() })
    }

    /** @spec SPEC-441 Nr. 4 e) */
    @Test
    fun `die Ordnung der Testdoubles ist die vorzeichenlose Folge der 16 Bytes`() {
        assertEquals(ids.sortedWith(unsignedBytes), ids.sortedWith(unsignedUuidOrder))
    }

    @Test
    fun `die vorzeichenbehaftete Ordnung der Standardbibliothek ist eine andere`() {
        assertTrue(ids.sortedWith(unsignedBytes) != ids.sorted())
    }

    private companion object {
        const val UUID_BYTES = 16
        const val FIRST_BYTE_SHIFT = 56
        const val SEED = 166L
        const val RANDOM_IDS = 2000
    }
}
