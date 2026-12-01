package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackage

/** Ein Attribut an einem Typ. */
data class AttributeRef(val typeId: String, val attributeId: String)

/** Eintrag des `dependencyGraph` (SPEC-027): was eine Regel liest und schreibt; Pfade gibt es auf diesem Weg nicht. */
data class RuleDependency(val packageId: String, val ruleId: String, val reads: Set<AttributeRef>, val writes: AttributeRef)

/**
 * Typprüfung eines Pakets gegen die Snapshots (SPEC-460 Nr. 5, SPEC-461 Nr. 2, SPEC-463 Nr. 1 b) und Nr. 5) und
 * Prüfung der Abhängigkeiten (SPEC-461 Nr. 2 a) und b)). Ein Verstoß ist [BlfException] mit `RULE_PACKAGE_REJECTED`
 * bzw. `RULE_CYCLE_DETECTED`; die Meldung nennt Paket, Regel und Ausdruckspfad, keinen Wert.
 */
object RuleChecker {
    /** Prüft Typen und Zyklen innerhalb des Pakets und liefert seinen `dependencyGraph`. */
    fun check(pkg: RulePackage, snapshots: (String) -> SchemaSnapshot?): List<RuleDependency> {
        val graph = pkg.rules.mapIndexed { index, rule ->
            val path = "$.rules[$index]"
            if (rule.typeId !in pkg.schemaRefs) reject(pkg, rule.ruleId, "$path.typeId", "fehlt in schemaRefs")
            val snapshot = snapshots(rule.typeId) ?: reject(pkg, rule.ruleId, "$path.typeId", "kein registrierter Typ")
            when (val effect = rule.effect) {
                is Effect.SetCalculated -> {
                    val target = snapshot.attributes[effect.attributeId]
                    if (target == null || !target.calculated) {
                        reject(pkg, rule.ruleId, "$path.effect.attributeId", "kein @Calculated-Attribut des Typs")
                    }
                    val reads = mutableSetOf<AttributeRef>()
                    val type = typeOf(effect.value, snapshot, reads) { exprPath, reason ->
                        reject(pkg, rule.ruleId, "$path.effect.value$exprPath", reason)
                    }
                    if (type != target.type) reject(pkg, rule.ruleId, "$path.effect.value", "Typ passt nicht zum Attribut")
                    RuleDependency(pkg.packageId, rule.ruleId, reads, AttributeRef(rule.typeId, effect.attributeId))
                }
            }
        }
        pkg.schemaRefs.firstOrNull { snapshots(it) == null }?.let { reject(pkg, null, "$.schemaRefs", "kein registrierter Typ $it") }
        checkTogether(graph)
        return graph
    }

    /**
     * Prüft die Regeln aller aktiven Stände eines Mandanten zusammen (SPEC-461 Nr. 2 a)): höchstens eine Regel je
     * berechnetem Attribut und ein zyklenfreier Graph.
     */
    fun checkTogether(graph: List<RuleDependency>) {
        graph.groupBy { it.writes }.values.firstOrNull { it.size > 1 }?.let { writers ->
            val second = writers[1]
            throw BlfException(
                ErrorCode.RULE_PACKAGE_REJECTED,
                "${second.packageId}/${second.ruleId}: ${second.writes.typeId}.${second.writes.attributeId} hat schon eine Regel",
            )
        }
        val byWrite = graph.associateBy { it.writes }
        val state = mutableMapOf<AttributeRef, Boolean>()
        fun visit(node: RuleDependency) {
            when (state[node.writes]) {
                true -> return
                false -> throw BlfException(ErrorCode.RULE_CYCLE_DETECTED, "${node.packageId}/${node.ruleId}: zyklische Abhängigkeit")
                null -> Unit
            }
            state[node.writes] = false
            node.reads.mapNotNull(byWrite::get).forEach(::visit)
            state[node.writes] = true
        }
        graph.sortedWith(compareBy({ it.packageId }, { it.ruleId })).forEach(::visit)
    }

    /** Typ eines Ausdrucks nach SPEC-460 Nr. 5 und 6 in der gelesenen Teilmenge; [reads] sammelt die gelesenen Attribute. */
    private fun typeOf(
        expr: Expr,
        snapshot: SchemaSnapshot,
        reads: MutableSet<AttributeRef>,
        fail: (String, String) -> Nothing,
    ): AttributeType {
        fun args(call: Expr.Call): List<AttributeType> =
            call.args.mapIndexed { index, arg -> typeOf(arg, snapshot, reads) { p, r -> fail(".args[$index]$p", r) } }

        fun all(types: List<AttributeType>, expected: AttributeType, result: AttributeType): AttributeType =
            if (types.all { it == expected }) result else fail("", "Argument ist nicht $expected")

        return when (expr) {
            is Expr.Literal -> expr.type
            is Expr.Attr -> {
                val declaration = snapshot.attributes[expr.name] ?: fail("", "kein Attribut des Typs")
                reads += AttributeRef(snapshot.typeId, expr.name)
                declaration.type
            }
            is Expr.Call -> when (expr.op) {
                "concat" -> all(args(expr), AttributeType.TEXT, AttributeType.TEXT)
                "trim", "lower", "upper" -> all(args(expr), AttributeType.TEXT, AttributeType.TEXT)
                "and", "or", "not" -> all(args(expr), AttributeType.BOOLEAN, AttributeType.BOOLEAN)
                "isNull" -> args(expr).let { AttributeType.BOOLEAN }
                "exists" -> {
                    if (expr.args.single() !is Expr.Attr) fail(".args[0]", "exists verlangt einen attr-Knoten")
                    args(expr).let { AttributeType.BOOLEAN }
                }
                "eq", "ne" -> args(expr).let { (left, right) ->
                    if (left != right) fail("", "Argumente verschiedenen Typs")
                    AttributeType.BOOLEAN
                }
                "coalesce" -> args(expr).let { types ->
                    if (types.toSet().size != 1) fail("", "Argumente verschiedenen Typs")
                    types.first()
                }
                "if" -> args(expr).let { (condition, then, otherwise) ->
                    if (condition != AttributeType.BOOLEAN) fail(".args[0]", "Bedingung ist nicht BOOLEAN")
                    if (then != otherwise) fail("", "Zweige verschiedenen Typs")
                    then
                }
                else -> fail("", "unbekannte Operation")
            }
        }
    }

    private fun reject(pkg: RulePackage, ruleId: String?, path: String, reason: String): Nothing =
        throw BlfException(ErrorCode.RULE_PACKAGE_REJECTED, "${pkg.packageId}/${ruleId ?: "-"} $path: $reason")
}
