package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.Pseudonymized
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.TypeModuleProvider

/** Testtypen `contract_object` und `contract_node` des Vertrags `policy-data-source`. */
object PolicyDatenTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(PdsObject::class.java, PdsNode::class.java)
}

@ObjectType("contract_object")
private data class PdsObject(
    val name: String,
    @Calculated val calculated: String?,
    @Pseudonymized(PseudonymizationMode.DETERMINISTIC) val pseudonym: String?,
    @Pseudonymized(PseudonymizationMode.TOKENIZED) val token: String?,
)

@ObjectType("contract_node")
@Relation(id = "contract_link", target = "contract_node", min = 0)
@Relation(id = "contract_other_link", target = "contract_node", min = 0)
private class PdsNode

/** Testtyp `contract_token`, dessen einziges pseudonymisiertes Attribut rückführbar ist. */
object RueckfuehrbarTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(TokenObject::class.java)
}

@ObjectType("contract_token")
private data class TokenObject(@Pseudonymized(PseudonymizationMode.TOKENIZED) val token: String?)

/** Testtyp `contract_stable`, dessen einziges pseudonymisiertes Attribut stabil ist. */
object DeterministischTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(StableObject::class.java)
}

@ObjectType("contract_stable")
private data class StableObject(@Pseudonymized(PseudonymizationMode.DETERMINISTIC) val pseudonym: String?)
