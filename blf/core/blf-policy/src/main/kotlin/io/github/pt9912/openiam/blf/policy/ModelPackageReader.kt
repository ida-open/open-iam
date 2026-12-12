package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.JsonValue
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RulePackageReader

internal class ModelPackageReader(
    private val snapshot: (String) -> SchemaSnapshot?, snapshots: Collection<SchemaSnapshot>,
) {
    private val relations = ModelRelations(snapshots)

    fun read(envelope: PackageEnvelope, includeCases: Boolean = true): Pair<ModelRules, List<ModelCase>> {
        val root = ModelField(envelope.root, "$")
        root.only("formatVersion", "packageId", "version", "metadata", "schemaRefs", "policyModel")
        root.optional("metadata")?.children()?.values?.forEach { it.text() }
        root.optional("schemaRefs")?.list()?.forEach { field -> type(field.text(), field.path) }
        val model = root.required("policyModel")
        model.only("rules", "protectedAttributes", "testCases")
        val rules = model.required("rules").list()
        val ruleIds = rules.map { rule -> rule.required("ruleId").let { it.text() to it.path } }
        val seen = mutableSetOf<String>()
        for ((id, path) in ruleIds) if (!seen.add(id)) malformed(path, "doppelte Regelkennung")
        val protected = model.required("protectedAttributes").list().map(::protected)
        if (protected.map { it.first }.toSet().size != protected.size) {
            malformed(model.path, "doppeltes geschütztes Attribut")
        }
        val cases = if (includeCases) {
            model.optional("testCases")?.list().orEmpty().map(ModelCaseReader(::type, relations)::read)
        } else emptyList()
        if (cases.map { it.caseId }.toSet().size != cases.size) malformed(model.path, "doppelte Fallkennung")
        return ModelRules(rules.map(::rule), protected.toMap(), relations.targetTypes) to cases
    }

    private fun protected(field: ModelField): Pair<Pair<String, String>, Outcome> {
        field.only("typeId", "attributeId", "onDenied")
        val typeField = field.required("typeId")
        val typeId = typeField.text()
        val id = field.required("attributeId")
        property(type(typeId, typeField.path), id.text(), id.path)
        val outcome = when (field.required("onDenied").text()) {
            "HIDE" -> Outcome.HIDE
            "DENY" -> Outcome.DENY
            else -> malformed("${field.path}.onDenied", "unbekannte Entscheidung")
        }
        return (typeId to id.text()) to outcome
    }

    private fun rule(field: ModelField): ModelRule {
        field.only("ruleId", "effect", "actions", "resource", "attributes", "condition", "permission", "path",
            "relationTypes", "target", "process")
        val id = field.required("ruleId")
        if (!RULE_ID.matches(id.text())) malformed(id.path, "ungültige Kennung")
        val resourceType = ruleResource(field.required("resource"))
        val actions = actions(field.required("actions"), resourceType == null)
        val attributes = field.optional("attributes")?.let { attributes(it, actions, resourceType) }
        val condition = condition(field.optional("condition"), resourceType)
        val effect = field.required("effect")
        val prohibition = when (effect.text()) {
            "PROHIBITION" -> true
            "ALLOWANCE" -> false
            else -> malformed(effect.path, "unbekannte Wirkung")
        }
        val pathField = field.optional("path")
        if (resourceType == null && pathField != null) malformed(pathField.path, "Pfad bei TENANT")
        val path = relations.path(pathField, setOfNotNull(resourceType?.typeId))
        val permission = field.optional("permission")?.let(::permissionName)
        val relationTypes = field.optional("relationTypes")?.let { selection ->
            if (!RELATION_ACTIONS.containsAll(actions)) malformed(selection.path, "Relationsfrage erwartet")
            selection.list().map { relations.outgoing(it, resourceType?.typeId) }.toSet()
        }
        val target = ruleTarget(field, actions, prohibition, resourceType, relationTypes)
        val process = field.optional("process")?.let {
            processRule(it, actions, resourceType, permission, path, condition, target)
        }
        return ModelRule(resourceType?.typeId, actions, attributes, prohibition, condition, permission, path,
            relationTypes, target, process)
    }

    private fun processRule(
        field: ModelField, actions: Set<String>, resource: SchemaSnapshot?, permission: String?,
        path: List<ModelPathStep>, condition: Expr?, target: ModelTarget?,
    ): PolicyProcess {
        if (resource == null || !PROCESS_ACTIONS.containsAll(actions) || permission != null || path.isNotEmpty() ||
            target?.path.orEmpty().isNotEmpty()
        ) malformed(field.path, "Prozessregel braucht eine passende Objektfrage ohne Rollen- oder Pfadbezug")
        if (!readsOnly(condition) { '.' !in it } || !readsOnly(target?.condition) { it.startsWith("target.") }) {
            malformed(field.path, "Prozessregel liest allein Ressource und Ziel")
        }
        return field.process()
    }

    private fun readsOnly(expression: Expr?, allows: (String) -> Boolean): Boolean = when (expression) {
        is Expr.Attr -> allows(expression.name)
        is Expr.Call -> expression.args.all { readsOnly(it, allows) }
        else -> true
    }

    private fun condition(field: ModelField?, resource: SchemaSnapshot?, target: SchemaSnapshot? = null): Expr? =
        field?.let {
            RulePackageReader.readPolicyExpression(it.value, it.path).also { expression ->
                if (expressionType(expression, resource, target, it.path) != ExpressionType.BOOLEAN) {
                    malformed(it.path, "Bedingung ist nicht boolesch")
                }
            }
        }

    private fun ruleTarget(
        rule: ModelField, actions: Set<String>, prohibited: Boolean,
        resource: SchemaSnapshot?, relationTypes: Set<String>?,
    ): ModelTarget? {
        val field = rule.optional("target")
        if (!prohibited && actions.any { it in RELATION_ACTIONS } && field == null) {
            throw MissingRelationTarget("${rule.path}.target")
        }
        if (field == null) return null
        if (!RELATION_ACTIONS.containsAll(actions)) malformed(field.path, "Relationsfrage erwartet")
        if (field.value == JsonValue.Str("ANY")) return null
        return restrictedTarget(field, relations.targets(resource?.typeId, relationTypes), resource, prohibited)
    }

    private fun restrictedTarget(
        field: ModelField, possible: Set<String>, resource: SchemaSnapshot?, prohibited: Boolean,
    ): ModelTarget {
        field.only("typeId", "path", "condition")
        val type = field.optional("typeId")?.let { type(it.text(), it.path) }
        if (type != null && type.typeId !in possible) malformed(field.path, "Zieltyp passt nicht zur Relation")
        val candidates = type?.let { setOf(it.typeId) } ?: possible
        val pathField = field.optional("path")?.takeIf { it.list().isNotEmpty() }
        val path = relations.path(pathField, candidates)
        val condition = condition(field.optional("condition"), resource, candidates.singleOrNull()?.let(snapshot))
        if (type == null && path.isEmpty() && condition == null) {
            if (!prohibited) throw MissingRelationTarget(field.path)
            malformed(field.path, "leeres Ziel")
        }
        return ModelTarget(type?.typeId, path, condition)
    }

    private fun ruleResource(resource: ModelField): SchemaSnapshot? {
        if (resource.value == JsonValue.Str("TENANT")) return null
        resource.only("typeId")
        return type(resource.required("typeId").text(), "${resource.path}.typeId")
    }

    private fun actions(field: ModelField, tenant: Boolean): Set<String> {
        val supported = if (tenant) TENANT_ACTIONS else OBJECT_ACTIONS
        val list = field.list().map {
            it.text().also { action -> if (action !in supported) malformed(it.path, "Aktion im Profil unzulässig") }
        }
        if (list.isEmpty() || list.size != list.toSet().size) malformed(field.path, "leere oder doppelte Aktion")
        return list.toSet()
    }

    private fun attributes(field: ModelField, actions: Set<String>, type: SchemaSnapshot?): Set<String> {
        if (type == null || !ATTRIBUTE_ACTIONS.containsAll(actions)) malformed(field.path, "Attributfrage erwartet")
        return field.list().map { id -> property(type, id.text(), id.path).attributeId }.toSet()
    }

    private fun expressionType(
        expr: Expr, type: SchemaSnapshot?, target: SchemaSnapshot?, path: String,
    ): ExpressionType = when (expr) {
        is Expr.Literal -> when (expr.type) {
            AttributeType.TEXT -> ExpressionType.TEXT
            AttributeType.BOOLEAN -> ExpressionType.BOOLEAN
            AttributeType.INTEGER -> ExpressionType.INTEGER
            else -> malformed(path, "Literaltyp im Profil unzulässig")
        }
        is Expr.DecimalLiteral -> ExpressionType.DECIMAL
        is Expr.DateTimeLiteral -> ExpressionType.DATETIME
        is Expr.Attr -> sourceType(expr, type, target, path)
        is Expr.Call -> callType(expr, type, target, path)
    }

    private fun sourceType(
        expr: Expr.Attr, type: SchemaSnapshot?, target: SchemaSnapshot?, path: String,
    ): ExpressionType {
        when (expr.name) {
            "call.permissions", "principal.systemRoles" -> return ExpressionType.TEXT_LIST
            "call.time" -> return ExpressionType.DATETIME
            "principal.issuer", "principal.principalId", "principal.principalType" ->
                return ExpressionType.TEXT
        }
        val source = when {
            expr.name.startsWith("subject.") -> snapshot("identity")
            expr.name.startsWith("target.") -> target
            '.' !in expr.name -> type
            else -> null
        } ?: malformed(path, "unbekannte oder nicht eindeutige Attributquelle")
        return attributeType(property(source, expr.name.substringAfter('.'), path), path)
    }

    private fun attributeType(property: PropertyDefinition, path: String): ExpressionType {
        if (property.pseudonymization != Pseudonymization.NONE) malformed(path, "geschützter Wert im Ausdruck")
        return ExpressionType.entries.firstOrNull {
            it.dataType == property.dataType && it.elementType == property.elementType && it != ExpressionType.TEXT_LIST
        } ?: malformed(path, "Attributtyp im Profil unzulässig")
    }

    private fun callType(
        expr: Expr.Call, type: SchemaSnapshot?, target: SchemaSnapshot?, path: String,
    ): ExpressionType {
        val args = expr.args.mapIndexed { i, arg -> expressionType(arg, type, target, "$path.args[$i]") }
        if (expr.op in NumericExpressions.arithmetic) {
            val result = NumericExpressions.resultType(
                expr, args.map { it.dataType }, args.singleOrNull()?.elementType,
            ) { suffix, reason -> malformed("$path$suffix", reason) }
            return ExpressionType.valueOf(result.name)
        }
        if (expr.op == "coalesce") {
            if (args.toSet().size != 1) malformed(path, "Argumenttyp passt nicht zur Funktion")
            return args.first()
        }
        if (!predicateArguments(expr, args)) malformed(path, "Argumenttyp passt nicht zur Funktion")
        return ExpressionType.BOOLEAN
    }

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

internal fun ModelField.process(): PolicyProcess {
    only("packageId", "definitionId")
    val packageId = required("packageId")
    val definition = required("definitionId")
    val id = packageId.text().takeIf { POLICY_PACKAGE_ID.matches(it) }
        ?: malformed(packageId.path, "ungültige Paketkennung")
    val step = definition.text().takeIf { POLICY_DEFINITION_ID.matches(it) }
        ?: malformed(definition.path, "ungültige Definitionskennung")
    return PolicyProcess(id, step)
}

private val POLICY_PACKAGE_ID = Regex("[A-Za-z0-9._-]{1,64}")
private val POLICY_DEFINITION_ID = Regex("[a-z][a-z0-9_]{0,63}")

internal fun property(type: SchemaSnapshot, id: String, path: String): PropertyDefinition =
    type.propertyDefinitions.firstOrNull { it.attributeId == id } ?: malformed(path, "unbekanntes Attribut")

internal fun malformed(path: String, reason: String): Nothing = throw PackageFormatException(path, reason)

internal class ModelField(val value: JsonValue, val path: String) {
    fun children(): Map<String, ModelField> =
        (value as? JsonValue.Obj)?.fields?.mapValues { (id, child) -> ModelField(child, "$path.$id") }
            ?: malformed(path, "kein Objekt")

    fun only(vararg allowed: String) {
        val invalid = children().keys.firstOrNull { it !in allowed } ?: return
        malformed("$path.$invalid", "Feld im Modellprofil unzulässig")
    }

    fun optional(key: String) = children()[key]

    fun required(key: String) = optional(key) ?: malformed("$path.$key", "fehlt")

    fun boolean(): Boolean = (value as? JsonValue.Bool)?.value ?: malformed(path, "kein BOOLEAN")

    fun text(): String = (value as? JsonValue.Str)?.value ?: malformed(path, "keine Zeichenkette")

    fun list(): List<ModelField> = (value as? JsonValue.Arr)?.items?.mapIndexed { i, child ->
        ModelField(child, "$path[$i]")
    } ?: malformed(path, "keine Liste")
}
