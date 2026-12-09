package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Expr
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
        val ruleIds = rules.map { it.required("ruleId").text() }
        if (ruleIds.size != ruleIds.toSet().size) malformed(model.path, "doppelte Regelkennung")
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
        val typeId = field.required("typeId").text()
        val id = field.required("attributeId")
        property(type(typeId, field.path), id.text(), id.path)
        val outcome = when (field.required("onDenied").text()) {
            "HIDE" -> Outcome.HIDE
            "DENY" -> Outcome.DENY
            else -> malformed("${field.path}.onDenied", "unbekannte Entscheidung")
        }
        return (typeId to id.text()) to outcome
    }

    private fun rule(field: ModelField): ModelRule {
        field.only("ruleId", "effect", "actions", "resource", "attributes", "condition", "permission", "path",
            "relationTypes", "target")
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
        val path = relations.path(field.optional("path"), setOfNotNull(resourceType?.typeId))
        val permission = field.optional("permission")?.let(::permissionName)
        val relationTypes = field.optional("relationTypes")?.let { selection ->
            if (!RELATION_ACTIONS.containsAll(actions)) malformed(selection.path, "Relationsfrage erwartet")
            selection.list().map { relations.outgoing(it, resourceType?.typeId) }.toSet()
        }
        val target = ruleTarget(field, actions, prohibition, resourceType, relationTypes)
        return ModelRule(resourceType?.typeId, actions, attributes, prohibition, condition, permission, path,
            relationTypes, target)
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
            malformed("${rule.path}.target", "Erlaubnis einer Relation braucht ein Ziel")
        }
        if (field == null) return null
        if (!RELATION_ACTIONS.containsAll(actions)) malformed(field.path, "Relationsfrage erwartet")
        if (field.value == JsonValue.Str("ANY")) return null
        field.only("typeId", "path", "condition")
        val possible = relations.targets(resource?.typeId, relationTypes)
        val type = field.optional("typeId")?.let { type(it.text(), it.path) }
        if (type != null && type.typeId !in possible) malformed(field.path, "Zieltyp passt nicht zur Relation")
        val candidates = type?.let { setOf(it.typeId) } ?: possible
        val path = relations.path(field.optional("path"), candidates)
        val condition = condition(field.optional("condition"), resource, candidates.singleOrNull()?.let(snapshot))
        if (type == null && path.isEmpty() && condition == null) malformed(field.path, "leeres Ziel")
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
            else -> malformed(path, "Literaltyp im Profil unzulässig")
        }
        is Expr.DecimalLiteral -> malformed(path, "Literaltyp im Profil unzulässig")
        is Expr.Attr -> sourceType(expr, type, target, path)
        is Expr.Call -> callType(expr, type, target, path)
    }

    private fun sourceType(
        expr: Expr.Attr, type: SchemaSnapshot?, target: SchemaSnapshot?, path: String,
    ): ExpressionType {
        when (expr.name) {
            "call.permissions", "principal.systemRoles" -> return ExpressionType.TEXT_LIST
            "call.time", "principal.issuer", "principal.principalId", "principal.principalType" ->
                return ExpressionType.TEXT
        }
        val source = when {
            expr.name.startsWith("subject.") -> snapshot("identity")
            expr.name.startsWith("target.") -> target
            '.' !in expr.name -> type
            else -> null
        } ?: malformed(path, "unbekannte oder nicht eindeutige Attributquelle")
        val property = property(source, expr.name.substringAfter('.'), path)
        if (property.pseudonymization != Pseudonymization.NONE) malformed(path, "geschützter Wert im Ausdruck")
        return when (property.dataType) {
            DataType.TEXT -> ExpressionType.TEXT
            DataType.BOOLEAN -> ExpressionType.BOOLEAN
            else -> malformed(path, "Attributtyp im Profil unzulässig")
        }
    }

    private fun callType(
        expr: Expr.Call, type: SchemaSnapshot?, target: SchemaSnapshot?, path: String,
    ): ExpressionType {
        val args = expr.args.mapIndexed { i, arg -> expressionType(arg, type, target, "$path.args[$i]") }
        val valid = when (expr.op) {
            "containsItem" -> args == listOf(ExpressionType.TEXT_LIST, ExpressionType.TEXT)
            "exists" -> expr.args.single() is Expr.Attr
            "isNull" -> true
            "not", "and", "or" -> args.all { it == ExpressionType.BOOLEAN }
            "eq", "ne" -> args.toSet().size == 1 && ExpressionType.TEXT_LIST !in args
            "coalesce" -> args.toSet().size == 1
            else -> false
        }
        if (!valid) malformed(path, "Argumenttyp passt nicht zur Funktion")
        return if (expr.op == "coalesce") args.first() else ExpressionType.BOOLEAN
    }

    private fun type(id: String, path: String): SchemaSnapshot =
        snapshot(id) ?: malformed(path, "unbekannter Typ")

    private enum class ExpressionType { TEXT, BOOLEAN, TEXT_LIST }

    companion object {
        private val RULE_ID = Regex("[a-z][a-z0-9_]{0,63}")
        internal val ATTRIBUTE_ACTIONS = setOf("attribute.read", "attribute.write")
        internal val RELATION_ACTIONS = setOf("relation.create", "relation.delete")
        internal val OBJECT_ACTIONS =
            ATTRIBUTE_ACTIONS + RELATION_ACTIONS +
                setOf("object.read", "object.create", "object.update", "object.delete")
        internal val TENANT_ACTIONS =
            setOf("schema.read", "rulepackage.submit", "rulepackage.activate", "policy.model.simulate")
    }
}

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
