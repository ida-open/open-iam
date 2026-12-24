package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Ende einer Beziehung, an dem ein Knoten steht (SPEC-388 Nr. 7). */
enum class RelationEnd { SOURCE, TARGET }

/** Beziehung in der Lesesicht; [dormant] ist wahr, wenn `restricted` sie als ruhend nennt (SPEC-388 Nr. 7 c)). */
data class ViewRelation(val relation: RelationInstance, val dormant: Boolean)

/**
 * Lesesicht der Operation (SPEC-388 Nr. 7, SPEC-385 Nr. 10): gilt allein in der Transaktion [transaction] und liest
 * allein [scope]. Unbestimmte Werte stehen als [UndeterminedValue], pseudonymisierte als [PseudonymizedValue].
 * Ein Lesefehler wirft eine Ausnahme. Für [TransactionFailed] und [ScopeViolation] gilt der Transaktionsvertrag
 * (SPEC-382 Nr. 1 b), SPEC-441 Nr. 2).
 */
interface PolicyReadView {
    val scope: TransactionScope

    /** Allein für `CatalogView.activeModel` (SPEC-388 Nr. 7 e)). */
    val transaction: Transaction

    /** Für eine unbekannte oder fremde Kennung nichts. */
    fun find(typeId: String, objectId: UUID): ObjectInstance?

    /** Objekte des Typs mit einer Kennung hinter [after], aufsteigend nach Kennung, höchstens [limit]. */
    fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance>

    /** Zahl der Beziehungen der Art, an denen [nodeId] am Ende [end] steht. */
    fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long

    /** Beziehungen wie bei [count], aufsteigend nach `relationId` hinter [after], höchstens [limit]. */
    fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int): List<ViewRelation>

    /**
     * Gespeicherte Gleichheitsformen des Werts eines `DETERMINISTIC`-Attributs des Objekts, aufsteigend nach `keyId`
     * (SPEC-388 Nr. 7 b)); für eine unbekannte oder fremde Kennung, ein anderes Attribut und einen Wert ohne solche
     * Formen die leere Liste. Klartext trägt sie nie.
     */
    fun equalityForms(typeId: String, objectId: UUID, attributeId: String): List<EqualityForm>

    /**
     * Gleichheitsformen, die an diesem Objekt und Attribut unter der Form [form] abgelegt sind, aufsteigend nach
     * `keyId`, auch wenn [form] nicht der geltende Wert ist (SPEC-388 Nr. 7 b)). Ist unter [form] nichts abgelegt, die
     * leere Liste; besteht im Mandanten kein Objekt des Typs [typeId] mit dieser Kennung, `null`. Klartext trägt sie
     * nie.
     */
    fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String): List<EqualityForm>?
}

/** Eine Lesesicht, deren Persistenzadapter auch blockierende Zugriffe im Entscheidungsbudget begrenzt. */
interface BudgetedPolicyReadView : PolicyReadView {
    /** Führt einen Entscheidungslesegang aus. Eine überschrittene Frist ist `POLICY_UNAVAILABLE`. */
    fun <T> withinPolicyBudget(timeoutMillis: Long, work: () -> T): T
}

/** Beziehung ohne Kennung, wie [RestrictedRelationSource] sie nachfragt (SPEC-341 Nr. 1 f)). */
data class RelationRef(val relationTypeId: String, val sourceId: UUID, val targetId: UUID)

/** Nennt der Auswertung die ruhenden Beziehungen eines Mandanten (SPEC-341 Nr. 1 f)); Umsetzung `open-iam-identity`. */
fun interface RestrictedRelationSource {
    /**
     * Je Eintrag von [relations], in dessen Reihenfolge: wahr, wenn die Beziehung ruht oder, solange sie noch nicht
     * besteht, ab ihrer Anlage ruht.
     */
    fun restricted(tx: Transaction, tenantId: TenantId, relations: List<RelationRef>): List<Boolean>
}

/** Driven Port der Lesesicht (SPEC-441 Nr. 2, SPEC-388 Nr. 1); setzt derselbe Adapter um wie die Persistenz-Ports. */
fun interface PolicyDataSource {
    /** Bildet die Sicht in [tx]; ohne [restricted] ist keine Beziehung ruhend (SPEC-388 Nr. 7 c)). */
    fun view(tx: Transaction, scope: TransactionScope, restricted: RestrictedRelationSource?): PolicyReadView
}
