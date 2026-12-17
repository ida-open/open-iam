package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.TextExpressions
import io.github.pt9912.openiam.blf.model.JsonValue
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RulePackageReader

internal class ModelPackageReader(
    private val snapshot: (String) -> SchemaSnapshot?, snapshots: Collection<SchemaSnapshot>,
) {
    private val relations = ModelRelations(snapshots)

    /**
     * Regeln und, mit [includeCases], Prüffälle des Modells; jeder Verstoß geht an [violations] (SPEC-387 Nr. 9 b)
     * (4)), und mit einem Verstoß ist das Ergebnis `null`.
     */
    fun read(
        envelope: PackageEnvelope, violations: ModelViolations, includeCases: Boolean = true,
    ): Pair<ModelRules, List<ModelCase>>? {
        val root = ModelField(envelope.root, "$", violations)
        root.only("formatVersion", "packageId", "version", "metadata", "schemaRefs", "policyModel")
        root.optional("metadata")?.let { metadata ->
            violations.attempt { metadata.children().values.forEach { value -> violations.attempt { value.text() } } }
        }
        root.optional("schemaRefs")?.let { refs ->
            violations.attempt { refs.list().forEach { ref -> violations.attempt { type(ref.text(), ref.path) } } }
        }
        val model = violations.attempt { root.required("policyModel").also { it.children() } } ?: return null
        model.only("rules", "protectedAttributes", "testCases")
        val ruleFields = violations.attempt { model.required("rules").list() }.orEmpty()
        val rules = ruleFields.map { violations.attempt { rule(it) } }
        duplicates(ruleFields.mapNotNull { rule -> rule.child("ruleId")?.takeIf { violations.clean(it.path) } })
        val protectedFields = violations.attempt { model.required("protectedAttributes").list() }.orEmpty()
        val protected = protectedFields.map { entry -> violations.attempt { protected(entry) } }
        val keys = mutableSetOf<Pair<String, String>>()
        protectedFields.zip(protected).forEach { (entry, read) ->
            val key = read?.first
            if (key != null && !keys.add(key)) violations.add(REJECTED, entry.path)
        }
        val cases = if (includeCases) cases(model) else emptyList()
        if (!violations.isEmpty()) return null
        val outcomes = protected.map { checkNotNull(it) }
            .associate { (key, outcome) -> checkNotNull(key) to checkNotNull(outcome) }
        return ModelRules(rules.map { checkNotNull(it) }, outcomes, relations.targetTypes) to
            cases.map { checkNotNull(it) }
    }

    private fun cases(model: ModelField): List<ModelCase?> {
        val violations = model.violations
        val fields = violations.attempt { model.required("testCases").list() }.orEmpty()
        val reader = ModelCaseReader(::type, relations)
        val cases = fields.map { violations.attempt { reader.read(it) } }
        duplicates(fields.mapNotNull { case -> case.child("caseId")?.takeIf { violations.clean(it.path) } })
        return cases
    }

    /** Ein Doppel unter [fields] nennt sein späteres Vorkommen (SPEC-387 Nr. 9 b) (1)). */
    private fun duplicates(fields: List<ModelField>) {
        val seen = mutableSetOf<String>()
        for (field in fields) if (!seen.add(field.text())) field.violations.add(REJECTED, field.path)
    }

    private fun protected(field: ModelField): Pair<Pair<String, String>?, Outcome?> {
        field.only("typeId", "attributeId", "onDenied")
        val type = field.field("typeId") { type(it.text(), it.path) }
        val attribute = field.field("attributeId") { id ->
            if (type == null) id.text() else property(type, id.text(), id.path).attributeId
        }
        val outcome = field.field("onDenied") { denied ->
            when (denied.text()) {
                "HIDE" -> Outcome.HIDE
                "DENY" -> Outcome.DENY
                else -> malformed(denied.path, "unbekannte Entscheidung")
            }
        }
        val key = if (type != null && attribute != null) type.typeId to attribute else null
        return key to outcome
    }

    private fun rule(field: ModelField): ModelRule? {
        field.only("ruleId", "effect", "actions", "resource", "attributes", "condition", "permission", "path",
            "relationTypes", "target", "process")
        field.field("ruleId") { id ->
            id.text().also { if (!RULE_ID.matches(it)) malformed(id.path, "ungültige Kennung") }
        }
        val resource = field.field("resource", ::ruleResource)
        val actions = field.field("actions") { actions(it, resource) }
        val attributes = field.held("attributes") { attributes(it, actions, resource) }
        val condition = field.held("condition") { condition(it, Sources(resource)) }
        val effect = field.field("effect") { effect ->
            when (effect.text()) {
                "PROHIBITION" -> true
                "ALLOWANCE" -> false
                else -> malformed(effect.path, "unbekannte Wirkung")
            }
        }
        val path = field.held("path") { rulePath(it, resource) }
        val permission = field.held("permission", ::permissionName)
        val relationTypes = field.held("relationTypes") { relationTypes(it, actions, resource) }
        val target = ruleTarget(field, actions, effect, resource, relationTypes)
        val process = field.held("process") {
            processRule(it, ProcessReads(actions, resource, permission, path, condition, target))
        }
        if (!field.violations.clean(field.path) || resource == null || actions == null || effect == null) return null
        return ModelRule(resource.type?.typeId, actions, attributes?.value, effect, condition?.value,
            permission?.value, path?.value.orEmpty(), relationTypes?.value, target?.value, process?.value)
    }

    /** Weg der Regel; ohne Wert von `resource` hat er keinen Wert. */
    private fun rulePath(field: ModelField, resource: RuleResource?): List<ModelPathStep>? {
        if (resource != null && resource.type == null) malformed(field.path, "Pfad bei TENANT")
        val path = relations.path(field, resource?.let { setOfNotNull(it.type?.typeId) })
        return path.takeIf { resource != null }
    }

    /** `relationTypes`; ohne Wert von `resource` oder `actions` entfällt die Relationsfrage, und es hat keinen Wert. */
    private fun relationTypes(selection: ModelField, actions: Set<String>?, resource: RuleResource?): Set<String>? {
        if (resource != null && actions != null && !RELATION_ACTIONS.containsAll(actions)) {
            malformed(selection.path, "Relationsfrage erwartet")
        }
        val entries = selection.list().mapNotNull { entry ->
            entry.checked { if (resource == null) it.text() else relations.outgoing(it, resource.type?.typeId) }
        }.toSet()
        return entries.takeIf { resource != null && actions != null }
    }

    /** Was eine Regel mit `process` liest (SPEC-387 Nr. 9 b) (4)); `null` ohne Wert. */
    private class ProcessReads(
        val actions: Set<String>?, val resource: RuleResource?, val permission: Held<String?>?,
        val path: Held<List<ModelPathStep>?>?, val condition: Held<Expr?>?, val target: Held<ModelTarget?>?,
    )

    private fun processRule(field: ModelField, reads: ProcessReads): PolicyProcess? {
        val actions = reads.actions
        val resource = reads.resource
        val target = reads.target?.value
        if (actions != null && resource != null && reads.permission != null && reads.path != null &&
            reads.condition != null && reads.target != null
        ) {
            if (resource.type == null || !PROCESS_ACTIONS.containsAll(actions) || reads.permission.value != null ||
                reads.path.value != null || target?.path.orEmpty().isNotEmpty()
            ) malformed(field.path, "Prozessregel braucht eine passende Objektfrage ohne Rollen- oder Pfadbezug")
            if (!readsOnly(reads.condition.value) { '.' !in it } ||
                !readsOnly(target?.condition) { it.startsWith("target.") }
            ) malformed(field.path, "Prozessregel liest allein Ressource und Ziel")
        }
        return field.process()
    }

    private fun readsOnly(expression: Expr?, allows: (String) -> Boolean): Boolean = when (expression) {
        is Expr.Attr -> allows(expression.name)
        is Expr.Call -> expression.args.all { readsOnly(it, allows) }
        else -> true
    }

    /** Quellen eines Ausdrucks: `null` heißt ohne Wert (SPEC-387 Nr. 9 b) (4)). */
    private class Sources(
        val resource: RuleResource?, val targetKnown: Boolean = true, val target: SchemaSnapshot? = null,
    )

    /**
     * Bedingung; entfällt ihre Typprüfung, weil eine Quelle keinen Wert hat, hat sie keinen Wert. Mit einem Verstoß der
     * Form läuft die Typprüfung in den Teilbäumen weiter, die keinen tragen, und die Bedingung hat keinen Wert.
     */
    private fun condition(field: ModelField, sources: Sources): Expr? {
        val violations = field.violations
        val parts = RulePackageReader.readPolicyExpressionParts(field.value, field.path) {
            violations.add(REJECTED, it.path, it.operation)
        }
        val expression = parts.singleOrNull()?.takeIf { it.path == field.path }?.expr
        if (expression == null) {
            parts.forEach { expressionType(it.expr, sources, it.path, violations) }
            return null
        }
        val type = expressionType(expression, sources, field.path, violations)
        if (type != null && type != ExpressionType.BOOLEAN) malformed(field.path, "Bedingung ist nicht boolesch")
        return expression.takeIf { type != null }
    }

    private fun ruleTarget(
        rule: ModelField, actions: Set<String>?, prohibited: Boolean?, resource: RuleResource?,
        relationTypes: Held<Set<String>?>?,
    ): Held<ModelTarget?>? {
        val field = rule.optional("target") ?: return missingTarget(rule, actions, prohibited, resource)
        return rule.violations.value(field.path) {
            val any = field.value == JsonValue.Str("ANY")
            if (!any) field.only("typeId", "path", "condition")
            if (resource != null && actions != null && !RELATION_ACTIONS.containsAll(actions)) {
                malformed(field.path, "Relationsfrage erwartet")
            }
            when {
                resource == null || actions == null -> {
                    if (!any) restrictedTarget(field, resource, relationTypes, prohibited)
                    null
                }
                any -> Held(null)
                else -> restrictedTarget(field, resource, relationTypes, prohibited)?.let { Held(it) }
            }
        }
    }

    /** Fehlendes `target`; ohne Wert von `resource`, `actions` oder `effect` entfällt die Prüfung, ohne Wert. */
    private fun missingTarget(
        rule: ModelField, actions: Set<String>?, prohibited: Boolean?, resource: RuleResource?,
    ): Held<ModelTarget?>? {
        if (resource == null || actions == null || prohibited == null) return null
        val missing = !prohibited && actions.any { it in RELATION_ACTIONS }
        if (missing) rule.violations.add(ErrorCode.POLICY_RELATION_TARGET_MISSING, "${rule.path}.target")
        return if (missing) null else Held(null)
    }

    /**
     * Eingeschränktes Ziel; es hat keinen Wert, wenn eine seiner Prüfungen entfällt, weil `resource`, `relationTypes`,
     * `effect`, sein Weg oder seine Bedingung keinen Wert hat. Ohne Wert von `resource` laufen die Prüfungen, die es
     * nicht lesen (SPEC-387 Nr. 9 b) (4)).
     */
    private fun restrictedTarget(
        field: ModelField, resource: RuleResource?, relationTypes: Held<Set<String>?>?, prohibited: Boolean?,
    ): ModelTarget? {
        val possible = resource?.let { known -> relationTypes?.let { relations.targets(known.type?.typeId, it.value) } }
        val typeField = field.optional("typeId")
        val type = typeField?.checked { targetType(it, possible) }
        val candidates = if (typeField != null) type?.let { setOf(it.typeId) } else possible
        val pathField = field.optional("path")
        val path = pathField?.checked { steps ->
            if (steps.list().isEmpty()) emptyList() else relations.path(steps, candidates)
        }
        val conditionField = field.optional("condition")
        val condition = conditionField?.checked {
            condition(it, Sources(resource, candidates != null, candidates?.singleOrNull()?.let(snapshot)))
        }
        val bare = typeField == null && conditionField == null
        val empty = resource?.let { checkEmpty(field, bare, pathField, prohibited) }
        val complete = possible != null && pathField.has(path) && conditionField.has(condition) && empty != null
        return ModelTarget(type?.typeId, path.orEmpty(), condition).takeIf { complete }
    }

    /** Typ unter `target`; mit Wert von `resource` und `relationTypes` gehört er zu einer der Relationen. */
    private fun targetType(id: ModelField, possible: Set<String>?) = type(id.text(), id.path).also {
        if (possible != null && it.typeId !in possible) malformed(id.path, "Zieltyp passt nicht zur Relation")
    }

    /** Wahr, wenn das optionale Feld fehlt oder [value] hat. */
    private fun ModelField?.has(value: Any?) = this == null || value != null

    /** Ein leeres Ziel ist ohne Verbot ein fehlendes, mit Verbot ein Verstoß; ohne Wert von `effect` `null`. */
    private fun checkEmpty(field: ModelField, bare: Boolean, pathField: ModelField?, prohibited: Boolean?): Boolean? {
        val pathEmpty = (pathField?.value as? JsonValue.Arr)?.items?.isEmpty() ?: (pathField == null)
        val empty = bare && pathEmpty
        if (empty && prohibited == false) throw MissingRelationTarget(field.path)
        if (empty && prohibited == true) malformed(field.path, "leeres Ziel")
        return if (empty && prohibited == null) null else empty
    }

    /** Ressource einer Regel: [type] ist `null` bei `TENANT`. */
    private class RuleResource(val type: SchemaSnapshot?)

    private fun ruleResource(resource: ModelField): RuleResource {
        if (resource.value == JsonValue.Str("TENANT")) return RuleResource(null)
        resource.only("typeId")
        return RuleResource(resource.field("typeId") { type(it.text(), it.path) })
    }

    private fun actions(field: ModelField, resource: RuleResource?): Set<String> {
        val supported = when {
            resource == null -> TENANT_ACTIONS + OBJECT_ACTIONS
            resource.type == null -> TENANT_ACTIONS
            else -> OBJECT_ACTIONS
        }
        val entries = field.list()
        if (entries.isEmpty()) malformed(field.path, "leere Aktionsliste")
        val actions = mutableSetOf<String>()
        for (entry in entries) {
            val action = entry.checked {
                it.text().also { action -> if (action !in supported) malformed(it.path, "Aktion im Profil unzulässig") }
            } ?: continue
            if (!actions.add(action)) field.violations.add(REJECTED, entry.path)
        }
        return actions
    }

    /** `attributes`; ohne Wert von `resource` oder `actions` entfällt die Attributfrage, und es hat keinen Wert. */
    private fun attributes(field: ModelField, actions: Set<String>?, resource: RuleResource?): Set<String>? {
        if (actions != null && resource != null && (resource.type == null || !ATTRIBUTE_ACTIONS.containsAll(actions))) {
            malformed(field.path, "Attributfrage erwartet")
        }
        return field.list().mapNotNull { entry ->
            entry.checked { id ->
                val type = resource?.let { it.type ?: malformed(id.path, "unbekanntes Attribut") }
                if (type == null) id.text() else property(type, id.text(), id.path).attributeId
            }
        }.toSet().takeIf { resource != null && actions != null }
    }

    /** Typ des Ausdrucks [expr]; `null`, wenn ein Verstoß darin liegt oder eine gelesene Quelle keinen Wert hat. */
    private fun expressionType(
        expr: Expr, sources: Sources, path: String, violations: ModelViolations,
    ): ExpressionType? = when (expr) {
        is Expr.Literal -> violations.attempt {
            when (expr.type) {
                AttributeType.TEXT -> ExpressionType.TEXT
                AttributeType.BOOLEAN -> ExpressionType.BOOLEAN
                AttributeType.INTEGER -> ExpressionType.INTEGER
                else -> malformed(path, "Literaltyp im Profil unzulässig")
            }
        }
        is Expr.DecimalLiteral -> ExpressionType.DECIMAL
        is Expr.DateTimeLiteral -> ExpressionType.DATETIME
        is Expr.Attr -> sourceType(expr, sources, path, violations)
        is Expr.Call -> {
            val args = expr.args.mapIndexed { i, arg -> expressionType(arg, sources, "$path.args[$i]", violations) }
            if (args.any { it == null }) null else callType(expr, args.filterNotNull(), path, violations)
        }
    }

    private fun sourceType(
        expr: Expr.Attr, sources: Sources, path: String, violations: ModelViolations,
    ): ExpressionType? {
        when (expr.name) {
            "call.permissions", "principal.systemRoles" -> return ExpressionType.TEXT_LIST
            "call.time" -> return ExpressionType.DATETIME
            "principal.issuer", "principal.principalId", "principal.principalType" ->
                return ExpressionType.TEXT
        }
        val source = when {
            expr.name.startsWith("subject.") -> snapshot("identity")
            expr.name.startsWith("target.") -> if (sources.targetKnown) sources.target else return null
            '.' !in expr.name -> (sources.resource ?: return null).type
            else -> null
        }
        return violations.attempt {
            val type = source ?: malformed(path, "unbekannte oder nicht eindeutige Attributquelle")
            attributeType(property(type, expr.name.substringAfter('.'), path), path)
        }
    }

    private fun attributeType(property: PropertyDefinition, path: String): ExpressionType {
        if (property.pseudonymization != Pseudonymization.NONE) malformed(path, "geschützter Wert im Ausdruck")
        return ExpressionType.entries.firstOrNull {
            it.dataType == property.dataType && it.elementType == property.elementType && it != ExpressionType.TEXT_LIST
        } ?: malformed(path, "Attributtyp im Profil unzulässig")
    }

    private fun callType(
        expr: Expr.Call, args: List<ExpressionType>, path: String, violations: ModelViolations,
    ): ExpressionType? {
        if (expr.op in NumericExpressions.arithmetic) return arithmeticType(expr, args, path, violations)
        return violations.attempt {
            when (expr.op) {
                in TextExpressions.operations -> {
                    val result = TextExpressions.resultType(expr.op, args.map { it.dataType }) { suffix, reason ->
                        malformed(path + suffix, reason)
                    }
                    ExpressionType.valueOf(result.name)
                }
                "coalesce" -> {
                    if (args.toSet().size != 1) malformed(path, "Argumenttyp passt nicht zur Funktion")
                    args.first()
                }
                else -> {
                    if (!predicateArguments(expr, args)) malformed(path, "Argumenttyp passt nicht zur Funktion")
                    ExpressionType.BOOLEAN
                }
            }
        }
    }

    /**
     * Ergebnistyp einer Rechenfunktion; jedes Argument, dessen Typ nicht passt, ist ein eigener Verstoß an diesem
     * Argument (SPEC-387 Nr. 9 b) (1) und (4)). Ein gemeldetes Argument zählt für die weitere Prüfung als `INTEGER`.
     */
    private fun arithmeticType(
        expr: Expr.Call, args: List<ExpressionType>, path: String, violations: ModelViolations,
    ): ExpressionType? {
        val types = args.map { it.dataType }.toMutableList()
        val reported = mutableSetOf<String>()
        while (true) {
            val mismatch = try {
                val result = NumericExpressions.resultType(expr, types, args.singleOrNull()?.elementType) { suffix, _ ->
                    throw ArgumentMismatch(suffix)
                }
                return if (reported.isEmpty()) ExpressionType.valueOf(result.name) else null
            } catch (failure: ArgumentMismatch) {
                failure.suffix
            }
            if (!reported.add(mismatch)) return null
            violations.add(REJECTED, path + mismatch)
            val index = ARGUMENT.matchEntire(mismatch)?.groupValues?.get(1)?.toInt() ?: return null
            types[index] = DataType.INTEGER
        }
    }

    private class ArgumentMismatch(val suffix: String) : RuntimeException(suffix)

    private fun predicateArguments(expr: Expr.Call, args: List<ExpressionType>): Boolean = when (expr.op) {
        "containsItem" -> args == listOf(ExpressionType.TEXT_LIST, ExpressionType.TEXT)
        "exists" -> expr.args.single() is Expr.Attr
        "isNull" -> true
        "not", "and", "or" -> args.all { it == ExpressionType.BOOLEAN }
        "eq", "ne" -> comparable(args, ordered = false)
        in NumericExpressions.ordering -> comparable(args, ordered = true)
        else -> false
    }

    private fun comparable(args: List<ExpressionType>, ordered: Boolean): Boolean {
        if (args.all { NumericExpressions.isNumber(it.dataType) }) return true
        if (args[0] != args[1]) return false
        return if (ordered) args[0] in ORDERED_TYPES else args[0].dataType != DataType.LIST
    }

    private fun type(id: String, path: String): SchemaSnapshot =
        snapshot(id) ?: malformed(path, "unbekannter Typ")

    private enum class ExpressionType(val dataType: DataType, val elementType: DataType? = null) {
        TEXT(DataType.TEXT), BOOLEAN(DataType.BOOLEAN), DATETIME(DataType.DATETIME),
        INTEGER(DataType.INTEGER), DECIMAL(DataType.DECIMAL), TEXT_LIST(DataType.LIST, DataType.TEXT),
        INTEGER_LIST(DataType.LIST, DataType.INTEGER), DECIMAL_LIST(DataType.LIST, DataType.DECIMAL),
    }

    companion object {
        private val RULE_ID = Regex("[a-z][a-z0-9_]{0,63}")
        private val ARGUMENT = Regex("""\.args\[(\d+)]""")
        internal val ATTRIBUTE_ACTIONS = setOf("attribute.read", "attribute.write")
        internal val RELATION_ACTIONS = setOf("relation.create", "relation.delete")
        private val PROCESS_ACTIONS = RELATION_ACTIONS + "attribute.write"
        private val ORDERED_TYPES = setOf(ExpressionType.TEXT, ExpressionType.DATETIME)
        internal val OBJECT_ACTIONS =
            ATTRIBUTE_ACTIONS + RELATION_ACTIONS +
                setOf("object.read", "object.create", "object.update", "object.delete")
        internal val TENANT_ACTIONS =
            setOf("schema.read", "rulepackage.submit", "rulepackage.activate", "policy.model.simulate")
    }
}

internal class MissingRelationTarget(val path: String) : RuntimeException(path)

internal val REJECTED = ErrorCode.RULE_PACKAGE_REJECTED

/** Prozess aus `packageId` und `definitionId`; `null`, wenn eines davon keinen Wert hat. */
internal fun ModelField.process(): PolicyProcess? {
    only("packageId", "definitionId")
    val id = field("packageId") { packageId ->
        packageId.text().takeIf { POLICY_PACKAGE_ID.matches(it) } ?: malformed(packageId.path, "ungültige Paketkennung")
    }
    val step = field("definitionId") { definition ->
        definition.text().takeIf { POLICY_DEFINITION_ID.matches(it) }
            ?: malformed(definition.path, "ungültige Definitionskennung")
    }
    return if (id != null && step != null) PolicyProcess(id, step) else null
}

private val POLICY_PACKAGE_ID = Regex("[A-Za-z0-9._-]{1,64}")
private val POLICY_DEFINITION_ID = Regex("[a-z][a-z0-9_]{0,63}")

internal fun property(type: SchemaSnapshot, id: String, path: String): PropertyDefinition =
    type.propertyDefinitions.firstOrNull { it.attributeId == id } ?: malformed(path, "unbekanntes Attribut")

internal fun malformed(path: String, reason: String): Nothing = throw PackageFormatException(path, reason)

/** Feld des Modells mit Feldpfad (SPEC-387 Nr. 9 b) (1)); Verstöße gehen an [violations]. */
internal class ModelField(val value: JsonValue, val path: String, val violations: ModelViolations) {
    fun children(): Map<String, ModelField> =
        (value as? JsonValue.Obj)?.fields?.mapValues { (id, child) -> ModelField(child, "$path.$id", violations) }
            ?: malformed(path, "kein Objekt")

    /** Jedes Feld außer [allowed] ist ein Verstoß an sich selbst; geprüft wird darunter nichts. */
    fun only(vararg allowed: String) {
        children().keys.filter { it !in allowed }.forEach { violations.add(REJECTED, "$path.$it") }
    }

    fun optional(key: String) = children()[key]

    fun required(key: String) = optional(key) ?: malformed("$path.$key", "fehlt")

    /** Feld [key], wenn dieses Feld ein Objekt ist und es führt; ohne Verstoß. */
    fun child(key: String): ModelField? =
        (value as? JsonValue.Obj)?.fields?.get(key)?.let { ModelField(it, "$path.$key", violations) }

    /** [check] dieses Felds; `null`, wenn danach an oder unter ihm ein Verstoß liegt. */
    fun <T> checked(check: (ModelField) -> T): T? = violations.value(path) { check(this) }

    /** [check] des Pflichtfelds [key]; `null`, wenn es fehlt oder an oder unter ihm ein Verstoß liegt. */
    fun <T> field(key: String, check: (ModelField) -> T): T? =
        violations.value("$path.$key") { check(required(key)) }

    /** [check] des Wahlfelds [key]: fehlt es, `Held(null)`; liegt an oder unter ihm ein Verstoß, `null`. */
    fun <T : Any> held(key: String, check: (ModelField) -> T?): Held<T?>? {
        val child = optional(key) ?: return Held(null)
        return violations.value(child.path) { check(child) }?.let { Held(it) }
    }

    fun boolean(): Boolean = (value as? JsonValue.Bool)?.value ?: malformed(path, "kein BOOLEAN")

    fun text(): String = (value as? JsonValue.Str)?.value ?: malformed(path, "keine Zeichenkette")

    fun list(): List<ModelField> = (value as? JsonValue.Arr)?.items?.mapIndexed { i, child ->
        ModelField(child, "$path[$i]", violations)
    } ?: malformed(path, "keine Liste")
}
