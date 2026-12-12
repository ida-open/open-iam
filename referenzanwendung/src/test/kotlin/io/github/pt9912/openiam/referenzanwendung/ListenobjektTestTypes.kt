package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import java.math.BigDecimal

/**
 * Testtyp `listenobjekt` mit sortierten Mehrfachpfaden und Listen aus Text, Ganzzahl und Dezimalzahl; ihn nutzen der
 * Systemfall der Dezimallisten der Persistenz (Paar `listenobjekt`) und die Fälle von
 * `MultiRelationPathDurchstichTest`.
 */
object ListenobjektTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(PathNode::class.java)
}

@ObjectType("listenobjekt")
@Relation(id = "listen_auswahl", target = "listenobjekt")
@Relation(id = "listen_ziel", target = "listenobjekt", max = 1)
private data class PathNode(
    val refresh: Boolean?,
    val integer_input: Long?,
    @Calculated @Decimal(16, 2) val promoted: BigDecimal?,
    @Calculated val eligible: Boolean?,
    val text: String?,
    val number: Long?,
    @Decimal(precision = 45, scale = 4) val amount: BigDecimal?,
    @Calculated val texts: List<String>?,
    @Calculated val numbers: List<Long>?,
    @Calculated @Decimal(precision = 45, scale = 4) val amounts: List<BigDecimal>?,
)
