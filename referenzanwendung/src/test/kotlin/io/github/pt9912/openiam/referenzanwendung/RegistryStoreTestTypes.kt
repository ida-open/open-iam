package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Testtypen `contract_object` und `contract_other_object` des Objekt- und Relationsvertrags. */
object RegistryStoreTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(RegistryObject::class.java, RegistryOtherObject::class.java)
}

@ObjectType("contract_object")
@Relation(id = "contract_relation", target = "contract_object", min = 0)
@Relation(id = "contract_relation_single", target = "contract_object", min = 0, max = 1)
private data class RegistryObject(
    val name: String,
    @Size(max = 1) val glyph: String?,
    @Unique val code: String?,
    @Unique @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val email: String?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val phone: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val token: String?,
    @Indexed @Decimal(4, 2) val amount: BigDecimal?,
    @Indexed val dueDate: LocalDate?,
    @Indexed val scheduledAt: Instant?,
    val active: Boolean?,
    val count: Long?,
    val category: Category?,
    val tag: UUID?,
    val labels: List<String>?,
    val numbers: List<Long>?,
    @Calculated val summary: String?,
)

private enum class Category { FIXED, OPEN }

@ObjectType("contract_other_object")
private class RegistryOtherObject
