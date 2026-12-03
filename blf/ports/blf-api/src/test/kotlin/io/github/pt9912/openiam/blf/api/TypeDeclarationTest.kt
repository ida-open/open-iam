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
@Relation(id = "probe_peer", target = "probe", min = 1, max = 1)
@Relation(id = "probe_many", target = "other")
data class ProbeType(
    @Attribute(id = "renamed") @Required val first: String,
    @Range(min = 1, max = 9) @Indexed val second: Long?,
    @Decimal(precision = 10, scale = 2) val third: BigDecimal?,
    @Size(max = 5) @Unique val fourth: String,
    @Calculated val fifth: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val sixth: String,
)

class ProbeTypeModule : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(ProbeType::class.java)
}

/** Die Annotationen und der Provider von SPEC-253 Nr. 2 bis Nr. 4 sind zur Laufzeit lesbar. */
class TypeDeclarationTest {
    private val annotations = listOf(
        ObjectType::class.java, Attribute::class.java, Relation::class.java, Required::class.java,
        Range::class.java, Size::class.java, Decimal::class.java, Unique::class.java, Indexed::class.java,
        Calculated::class.java, Pseudonymized::class.java, Extensible::class.java,
    )
    private val parameters = ProbeType::class.java.declaredConstructors.single().parameterAnnotations

    @Test
    fun `jede Annotation hat die Laufzeit-Retention`() {
        for (type in annotations) {
            assertEquals(RetentionPolicy.RUNTIME, type.getAnnotation(Retention::class.java).value, type.simpleName)
        }
    }

    @Test
    fun `die Annotationen der Klasse sind lesbar, die Relation wiederholbar`() {
        val type = ProbeType::class.java

        assertEquals("probe", type.getAnnotation(ObjectType::class.java).id)
        assertNotNull(type.getAnnotation(Extensible::class.java))
        val relations = type.getAnnotationsByType(Relation::class.java).map { listOf(it.id, it.target, it.min, it.max) }
        assertEquals(
            listOf(listOf("probe_peer", "probe", 1, 1), listOf("probe_many", "other", 0, RELATION_UNBOUNDED)),
            relations,
        )
    }

    @Test
    fun `die Annotationen der Konstruktorfelder tragen ihre Werte`() {
        assertEquals("renamed", parameters[0].filterIsInstance<Attribute>().single().id)
        assertTrue(parameters[0].any { it is Required })
        assertEquals(listOf(1L, 9L), parameters[1].filterIsInstance<Range>().single().let { listOf(it.min, it.max) })
        assertTrue(parameters[1].any { it is Indexed })
        val decimal = parameters[2].filterIsInstance<Decimal>().single()
        assertEquals(listOf(10, 2), listOf(decimal.precision, decimal.scale))
        assertEquals(listOf(0, 5), parameters[3].filterIsInstance<Size>().single().let { listOf(it.min, it.max) })
        assertTrue(parameters[3].any { it is Unique })
        assertTrue(parameters[4].any { it is Calculated })
        assertEquals(PseudonymizationMode.TOKENIZED, parameters[5].filterIsInstance<Pseudonymized>().single().mode)
    }

    @Test
    fun `der Provider wird über ServiceLoader gefunden und nennt die Typklassen`() {
        val providers = ServiceLoader.load(TypeModuleProvider::class.java).toList()

        assertEquals(listOf(listOf<Class<*>>(ProbeType::class.java)), providers.map { it.types })
    }
}
