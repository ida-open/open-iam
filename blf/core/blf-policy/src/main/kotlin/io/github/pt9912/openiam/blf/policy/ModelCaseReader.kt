package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.ProposedRelation
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.acceptsNumericConstraints
import java.util.UUID

internal data class ModelCase(
    val caseId: String,
    val subject: Subject,
    val call: Call?,
    val action: String,
    val resource: Resource,
    val fixture: ModelCaseState,
    val expected: TestExpectation,
) {
    fun request(tenantId: TenantId) = PolicyRequest(tenantId, action, subject, call, resource)

    fun view(tx: Transaction, tenantId: TenantId): PolicyReadView = fixture.view(tx, tenantId)
}

internal class ModelCaseReader(
    private val type: (String, String) -> SchemaSnapshot,
    private val relations: ModelRelations,
) {
    fun read(field: ModelField): ModelCase {
        field.only("caseId", "state", "call", "request", "expected")
        val id = field.required("caseId").text()
        if (id.isBlank()) malformed("${field.path}.caseId", "leere Fallkennung")
        val state = field.required("state")
        state.only("identities", "principals", "objects", "relations", "roles", "records")
        state.optional("records")?.let {
            if (it.list().isNotEmpty()) malformed(it.path, "Datensätze im Profil unzulässig")
        }
        val identities = identities(state)
        val objects = objects(state).toMutableMap()
        for ((key, identity) in identities) {
            if (objects.put("identity" to key, identity.attributes) != null) malformed(state.path, "doppelte Identität")
        }
        val roles = roles(state, identities.keys)
        val request = field.required("request")
        request.only("principal", "process", "action", "resource", "attributeId", "relationTypeId", "targetRef")
        val subject = requestSubject(request, state, identities, roles)
        val resource = resource(request, objects)
        val action = request.required("action")
        checkAction(action, resource)
        val expected = field.required("expected")
        val outcome = TestExpectation.entries.firstOrNull { it.name == expected.text() }
            ?: malformed(expected.path, "unbekannte erwartete Entscheidung")
        val fixture = ModelCaseState(objects, edges(state, objects))
        val call = field.optional("call")?.let { call(it, id) }
        return ModelCase(id, subject, call, action.text(), resource, fixture, outcome)
    }

    private fun objects(state: ModelField): Map<Pair<String, UUID>, Map<String, ObjectValue>> {
        val objects = LinkedHashMap<Pair<String, UUID>, Map<String, ObjectValue>>()
        for (entry in state.optional("objects")?.list().orEmpty()) {
            entry.only("typeId", "objectId", "attributes", "undetermined")
            val snapshot = type(entry.required("typeId").text(), "${entry.path}.typeId")
            val id = uuid(entry.required("objectId"))
            val values = attributes(entry.required("attributes"), snapshot).toMutableMap()
            entry.optional("undetermined")?.list()?.forEach {
                val name = property(snapshot, it.text(), it.path).attributeId
                if (values.put(name, UndeterminedValue) != null) malformed(it.path, "konkreter und unbestimmter Wert")
            }
            if (objects.put(snapshot.typeId to id, values) != null) malformed(entry.path, "doppeltes Objekt")
        }
        return objects
    }

    private fun identities(state: ModelField): Map<UUID, CaseIdentity> = unique(state.optional("identities")) { entry ->
        entry.only("identityId", "kind", "active", "attributes")
        val id = uuid(entry.required("identityId"))
        val kind = entry.required("kind")
        val type = IdentityKind.entries.firstOrNull { it.name == kind.text() } ?: malformed(kind.path, "Identitätsart")
        val active = entry.required("active").boolean()
        id to CaseIdentity(CallerIdentity(id.toString(), type, active),
            attributes(entry.required("attributes"), this.type("identity", entry.path)))
    }

    private fun roles(state: ModelField, identities: Set<UUID>): List<CaseRole> =
        unique(state.optional("roles")) { entry ->
            entry.only("roleId", "permissions", "owners", "assignedTo")
            val id = uuid(entry.required("roleId"))
            val permissionList = entry.required("permissions").list().map { permission ->
                permissionName(permission) to permission.path
            }
            val distinct = mutableSetOf<String>()
            for ((name, path) in permissionList) if (!distinct.add(name)) malformed(path, "doppelte Berechtigung")
            entry.optional("owners")?.list()?.forEach { owner ->
                owner.only("issuer", "principalId", "dormant")
                owner.required("issuer").text()
                owner.required("principalId").text()
                owner.optional("dormant")?.boolean()
            }
            val assignedTo = entry.required("assignedTo").list().map { member ->
                uuid(member).also { if (it !in identities) malformed(member.path, "unbekannte Identität") }
            }.toSet()
            id to CaseRole(RoleGrant(id.toString(), id.toString(), distinct), assignedTo)
        }.values.toList()

    private fun requestSubject(
        request: ModelField, state: ModelField, identities: Map<UUID, CaseIdentity>, roles: List<CaseRole>,
    ): Subject {
        val principal = request.optional("principal")
        val process = request.optional("process")
        if ((principal == null) == (process == null)) malformed(request.path, "genau ein Principal oder Prozess")
        return if (principal != null) subject(principal, state, identities, roles)
            else Subject(null, emptySet(), process = checkNotNull(process).process())
    }

    private fun subject(
        field: ModelField, state: ModelField, identities: Map<UUID, CaseIdentity>, roles: List<CaseRole>,
    ): Subject {
        val key = principalKey(field.also { it.only("issuer", "principalId") })
        val principals = unique(state.optional("principals")) { entry ->
            entry.only("issuer", "principalId", "principalType", "identityId", "systemRoles")
            val candidate = principalKey(entry)
            val identityId = entry.optional("identityId")?.let(::uuid)
            val identity = identityId?.let {
                identities[it]?.identity ?: malformed("${entry.path}.identityId", "unbekannte Identität")
            }
            val systemRoles = entry.optional("systemRoles")?.list().orEmpty().map { role ->
                SystemRole.entries.firstOrNull { it.roleId == role.text() }
                    ?: malformed(role.path, "unbekannte Systemrolle")
            }.toSet()
            candidate to Subject(Principal(candidate.first, candidate.second, entry.optional("principalType")?.text()),
                systemRoles, identity, roles.filter { identityId in it.assignedTo }.map { it.grant })
        }
        return principals[key] ?: Subject(Principal(key.first, key.second, null), emptySet())
    }

    private fun principalKey(field: ModelField) =
        field.required("issuer").text() to field.required("principalId").text()

    private fun <K, V> unique(field: ModelField?, entry: (ModelField) -> Pair<K, V>): Map<K, V> {
        val items = LinkedHashMap<K, V>()
        for (item in field?.list().orEmpty()) {
            val (key, value) = entry(item)
            if (items.put(key, value) != null) malformed(item.path, "doppelte Kennung")
        }
        return items
    }

    private fun edges(state: ModelField, objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>): List<CaseEdge> =
        state.optional("relations")?.list().orEmpty().mapIndexed { index, edge ->
            edge.only("relationTypeId", "sourceId", "targetId", "dormant")
            val type = edge.required("relationTypeId")
            val (sourceType, targetType) = relations.declared(type)
            val sourceField = edge.required("sourceId")
            val source = uuid(sourceField)
            val targetField = edge.required("targetId")
            val target = uuid(targetField)
            if ((sourceType to source) !in objects) malformed(sourceField.path, "unbekanntes Relationsende")
            if ((targetType to target) !in objects) malformed(targetField.path, "unbekanntes Relationsende")
            CaseEdge(UUID(0, index + 1L), type.text(), source, target, edge.optional("dormant")?.boolean() ?: false)
        }.also { edges ->
            if (edges.map { Triple(it.type, it.source, it.target) }.toSet().size != edges.size) {
                malformed(state.path, "doppelte Relation")
            }
        }

    private fun resource(request: ModelField, objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>): Resource {
        val field = request.required("resource")
        field.only("kind", "typeId", "objectId", "proposed", "proposedRelations")
        val kindField = field.required("kind")
        val kind = ResourceKind.entries.firstOrNull { it.name == kindField.text() && it != ResourceKind.RECORD }
            ?: malformed(kindField.path, "Ressource im Profil unzulässig")
        val typed = field.optional("typeId")
        val snapshot = typed?.let { type(it.text(), it.path) }
        val objectField = field.optional("objectId")
        val objectId = objectField?.let(::uuid)
        val proposed = field.optional("proposed")
        val attribute = request.optional("attributeId")
        if ((snapshot == null) != (kind == ResourceKind.TENANT)) malformed(field.path, "unpassender Typbezug")
        if ((objectId != null) != (kind == ResourceKind.OBJECT)) {
            malformed("${field.path}.objectId", "unpassender Objektbezug")
        }
        requireObject(objectField, snapshot, objectId, objects)
        if (proposed != null && kind != ResourceKind.NEW) malformed(proposed.path, "Vorschlag nur bei NEW")
        val attrId = attribute?.let {
            property(snapshot ?: malformed(it.path, "Ressource führt keine Attribute"), it.text(), it.path).attributeId
        }
        val (relationId, targetId) = relationQuestion(request, snapshot, objects)
        val proposedRelations = proposedRelations(field, kind, snapshot?.typeId, objects)
        return Resource(kind, snapshot?.typeId, objectId,
            proposed = proposed?.let { attributes(it, checkNotNull(snapshot)) }, proposedRelations = proposedRelations,
            attributeId = attrId, relationTypeId = relationId, targetId = targetId)
    }

    private fun requireObject(
        field: ModelField?, snapshot: SchemaSnapshot?, id: UUID?,
        objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>,
    ) {
        if (field != null && (snapshot?.typeId to id) !in objects) malformed(field.path, "unbekanntes Objekt")
    }

    private fun relationQuestion(
        request: ModelField, snapshot: SchemaSnapshot?, objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>,
    ): Pair<String?, UUID?> {
        val relation = request.optional("relationTypeId")
        val target = request.optional("targetRef")
        if ((relation != null) != (target != null)) {
            malformed(request.path, "Relation und Ziel werden gemeinsam genannt")
        }
        val relationId = relation?.let { relations.outgoing(it, snapshot?.typeId) }
        val targetId = target?.let(::uuid)
        if (target != null && (relations.targetTypes[relationId] to targetId) !in objects) {
            malformed(target.path, "unbekanntes Relationsziel")
        }
        return relationId to targetId
    }

    private fun proposedRelations(
        resource: ModelField, kind: ResourceKind, type: String?,
        objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>,
    ): List<ProposedRelation>? = resource.optional("proposedRelations")?.let { field ->
        if (kind != ResourceKind.NEW) malformed(field.path, "Vorschlag nur bei NEW")
        field.list().map { entry ->
            entry.only("relationTypeId", "targetId")
            val relationId = relations.outgoing(entry.required("relationTypeId"), type)
            val target = entry.required("targetId")
            val targetId = uuid(target)
            if ((relations.targetTypes[relationId] to targetId) !in objects) {
                malformed(target.path, "unbekanntes Relationsziel")
            }
            ProposedRelation(relationId, targetId)
        }
    }

    private fun checkAction(field: ModelField, resource: Resource) {
        val action = field.text()
        val valid = when {
            resource.kind == ResourceKind.TENANT -> action in ModelPackageReader.TENANT_ACTIONS
            resource.attributeId != null -> action in ModelPackageReader.ATTRIBUTE_ACTIONS
            resource.relationTypeId != null -> action in ModelPackageReader.RELATION_ACTIONS
            else -> action in ModelPackageReader.OBJECT_ACTIONS &&
                action !in ModelPackageReader.ATTRIBUTE_ACTIONS && action !in ModelPackageReader.RELATION_ACTIONS
        }
        if (!valid) malformed(field.path, "Aktion und Ressource passen nicht")
    }

    private fun attributes(field: ModelField, type: SchemaSnapshot): Map<String, ObjectValue> =
        field.children().mapValues { (id, value) ->
            val property = property(type, id, value.path)
            val parsed = when (property.dataType) {
                DataType.TEXT -> TypedValue.Text(value.text())
                DataType.INTEGER -> NumericExpressions.integerLiteral(value.text(), value.path)
                DataType.DECIMAL -> NumericExpressions.decimalLiteral(value.text(), value.path)
                DataType.LIST -> when (property.elementType) {
                    DataType.INTEGER -> ObjectValue.IntegerList(value.list().map {
                        NumericExpressions.integerLiteral(it.text(), it.path).value
                    })
                    DataType.DECIMAL -> ObjectValue.DecimalList(value.list().map {
                        NumericExpressions.decimalLiteral(it.text(), it.path).value
                    })
                    else -> malformed(value.path, "Attributtyp im Prüffall unzulässig")
                }
                DataType.DATETIME -> RulePackageReader.policyDateTime(value.text(), value.path)
                DataType.BOOLEAN -> when (value.text()) {
                    "true" -> TypedValue.Bool(true)
                    "false" -> TypedValue.Bool(false)
                    else -> malformed(value.path, "kein BOOLEAN")
                }
                else -> malformed(value.path, "Werttyp im Profil unzulässig")
            }
            if (!property.acceptsNumericConstraints(parsed)) {
                malformed(value.path, "Attributgrenze im Prüffall verletzt")
            }
            parsed
        }

    private fun call(field: ModelField, id: String): Call {
        field.only("time", "permissions")
        val time = field.required("time")
        val instant = RulePackageReader.policyDateTime(time.text(), time.path).value
        return Call(instant, field.required("permissions").list().map { it.text() }.toSet(), id)
    }

    private fun uuid(field: ModelField): UUID {
        val text = field.text()
        val id = try {
            UUID.fromString(text)
        } catch (_: IllegalArgumentException) {
            malformed(field.path, "ungültige UUID")
        }
        return id.takeIf { it.toString() == text } ?: malformed(field.path, "nicht kanonische UUID")
    }
    private data class CaseIdentity(val identity: CallerIdentity, val attributes: Map<String, ObjectValue>)

    private data class CaseRole(val grant: RoleGrant, val assignedTo: Set<UUID>)
}
