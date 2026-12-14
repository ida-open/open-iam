package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.math.BigDecimal
import java.util.ServiceLoader

@ObjectType(id = "probe")
@Extensible
@Managed
@ParticipantRequired
@Relation(id = "probe_peer", target = "probe", min = 1, max = 1)
@Relation(id = "probe_many", target = "other")
@Relation(
    id = "probe_flags", target = "other", managed = true, removedWithTarget = true, readableViaObjectPorts = false,
)
data class ProbeType(
    @Attribute(id = "renamed") @Required val first: String,
    @Range(min = "1", max = "9.5") @Indexed val second: Long?,
    @Decimal(precision = 10, scale = 2) val third: BigDecimal?,
    @Size(max = 5) @Unique val fourth: String,
    @Calculated val fifth: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val sixth: String,
)

class ProbeTypeModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(ProbeType::class.java)
}

/** Die Annotationen und der Provider der Typdeklaration sind zur Laufzeit lesbar. */
class TypeDeclarationTest {
    private val annotations = listOf(
        ObjectType::class.java, Attribute::class.java, Relation::class.java, Required::class.java,
        Range::class.java, Size::class.java, Decimal::class.java, Unique::class.java, Indexed::class.java,
        Calculated::class.java, Pseudonymized::class.java, Extensible::class.java, Managed::class.java,
        ParticipantRequired::class.java,
    )
    private val parameters = ProbeType::class.java.declaredConstructors.single().parameterAnnotations

    /** @spec SPEC-253 Nr. 12 */
    @Test
    fun `jede Annotation hat die Laufzeit-Retention`() {
        for (type in annotations) {
            assertEquals(RetentionPolicy.RUNTIME, type.getAnnotation(Retention::class.java).value, type.simpleName)
        }
    }

    /** @spec SPEC-253 Nr. 12 */
    @Test
    fun `die Annotationen der Klasse sind lesbar, die Relation wiederholbar`() {
        val type = ProbeType::class.java

        assertEquals("probe", type.getAnnotation(ObjectType::class.java).id)
        assertNotNull(type.getAnnotation(Extensible::class.java))
        assertNotNull(type.getAnnotation(Managed::class.java))
        assertNotNull(type.getAnnotation(ParticipantRequired::class.java))
        val relations = type.getAnnotationsByType(Relation::class.java).map {
            listOf(it.id, it.target, it.min, it.max, it.managed, it.removedWithTarget, it.readableViaObjectPorts)
        }
        assertEquals(
            listOf(
                listOf("probe_peer", "probe", 1, 1, false, false, true),
                listOf("probe_many", "other", 0, RELATION_UNBOUNDED, false, false, true),
                listOf("probe_flags", "other", 0, RELATION_UNBOUNDED, true, true, false),
            ),
            relations,
        )
    }

    /** @spec SPEC-253 Nr. 12 */
    @Test
    fun `die Annotationen der Konstruktorfelder tragen ihre Werte`() {
        assertEquals("renamed", parameters[0].filterIsInstance<Attribute>().single().id)
        assertTrue(parameters[0].any { it is Required })
        val range = parameters[1].filterIsInstance<Range>().single()
        assertEquals(listOf("1", "9.5"), listOf(range.min, range.max))
        assertTrue(parameters[1].any { it is Indexed })
        val decimal = parameters[2].filterIsInstance<Decimal>().single()
        assertEquals(listOf(10, 2), listOf(decimal.precision, decimal.scale))
        assertEquals(listOf(0, 5), parameters[3].filterIsInstance<Size>().single().let { listOf(it.min, it.max) })
        assertTrue(parameters[3].any { it is Unique })
        assertTrue(parameters[4].any { it is Calculated })
        assertEquals(PseudonymizationMode.TOKENIZED, parameters[5].filterIsInstance<Pseudonymized>().single().value)
    }

    /** @spec SPEC-253 Nr. 4 */
    @Test
    fun `der Provider wird über ServiceLoader gefunden und nennt die Typklassen`() {
        val providers = ServiceLoader.load(TypeModuleProvider::class.java).toList()

        assertEquals(listOf(listOf<Class<*>>(ProbeType::class.java)), providers.map { it.types })
    }
}
