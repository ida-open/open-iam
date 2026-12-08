package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Call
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
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.UUID

internal data class ModelCase(
    val caseId: String,
    val principal: Principal,
    val call: Call?,
    val action: String,
    val resource: Resource,
    val properties: Map<String, ObjectValue>?,
    val expected: TestExpectation,
) {
    fun request(tenantId: TenantId) = PolicyRequest(tenantId, action, Subject(principal, emptySet()), call, resource)
}

internal class ModelCaseReader(private val type: (String, String) -> SchemaSnapshot) {
    fun read(field: ModelField): ModelCase {
        field.only("caseId", "state", "call", "request", "expected")
        val id = field.required("caseId").text()
        if (id.isBlank()) malformed("${field.path}.caseId", "leere Fallkennung")
        val state = field.required("state")
        val objects = objects(state)
        val request = field.required("request")
        request.only("principal", "action", "resource", "attributeId")
        val principal = principal(request.required("principal"), state)
        val resource = resource(request, objects)
        val action = request.required("action")
        checkAction(action, resource)
        val value = if (resource.kind == ResourceKind.NEW) resource.proposed
            else objects[resource.typeId to resource.objectId]
        val expected = field.required("expected")
        val outcome = TestExpectation.entries.firstOrNull { it.name == expected.text() }
            ?: malformed(expected.path, "unbekannte erwartete Entscheidung")
        return ModelCase(id, principal, field.optional("call")?.let { call(it, id) },
            action.text(), resource, value, outcome)
    }

    private fun objects(state: ModelField): Map<Pair<String, UUID>, Map<String, ObjectValue>> {
        state.only("identities", "principals", "objects", "relations", "roles", "records")
        for (unsupported in listOf("identities", "relations", "roles", "records")) {
            val field = state.optional(unsupported) ?: continue
            if (field.list().isNotEmpty()) malformed(field.path, "Feld im Modellprofil leer")
        }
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

    private fun principal(field: ModelField, state: ModelField): Principal {
        field.only("issuer", "principalId")
        val issuer = field.required("issuer").text()
        val principalId = field.required("principalId").text()
        var principalType: String? = null
        val seen = HashSet<Pair<String, String>>()
        for (entry in state.optional("principals")?.list().orEmpty()) {
            entry.only("issuer", "principalId", "principalType", "systemRoles")
            if (entry.optional("systemRoles")?.list().orEmpty().isNotEmpty()) {
                malformed("${entry.path}.systemRoles", "Systemrollen im Profil unzulässig")
            }
            val key = entry.required("issuer").text() to entry.required("principalId").text()
            if (!seen.add(key)) malformed(entry.path, "doppelter Principal")
            if (key == (issuer to principalId)) principalType = entry.optional("principalType")?.text()
        }
        return Principal(issuer, principalId, principalType)
    }

    private fun resource(request: ModelField, objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>): Resource {
        val field = request.required("resource")
        field.only("kind", "typeId", "objectId", "proposed")
        val kindField = field.required("kind")
        val kind = ResourceKind.entries.firstOrNull { it.name == kindField.text() && it != ResourceKind.RECORD }
            ?: malformed(kindField.path, "Ressource im Profil unzulässig")
        val typed = field.optional("typeId")
        val snapshot = typed?.let { type(it.text(), it.path) }
        val objectId = field.optional("objectId")?.let(::uuid)
        val proposed = field.optional("proposed")
        val attribute = request.optional("attributeId")
        if ((snapshot == null) != (kind == ResourceKind.TENANT)) malformed(field.path, "unpassender Typbezug")
        if ((objectId != null) != (kind == ResourceKind.OBJECT)) malformed(field.path, "unpassender Objektbezug")
        if (objectId != null && (snapshot?.typeId to objectId) !in objects) malformed(field.path, "unbekanntes Objekt")
        if (proposed != null && kind != ResourceKind.NEW) malformed(proposed.path, "Vorschlag nur bei NEW")
        val attrId = attribute?.let {
            property(snapshot ?: malformed(it.path, "Ressource führt keine Attribute"), it.text(), it.path).attributeId
        }
        return Resource(kind, snapshot?.typeId, objectId,
            proposed = proposed?.let { attributes(it, checkNotNull(snapshot)) }, attributeId = attrId)
    }

    private fun checkAction(field: ModelField, resource: Resource) {
        val action = field.text()
        val valid = when {
            resource.kind == ResourceKind.TENANT -> action in ModelPackageReader.TENANT_ACTIONS
            resource.attributeId != null -> action in ModelPackageReader.ATTRIBUTE_ACTIONS
            else -> action in ModelPackageReader.OBJECT_ACTIONS && action !in ModelPackageReader.ATTRIBUTE_ACTIONS
        }
        if (!valid) malformed(field.path, "Aktion und Ressource passen nicht")
    }

    private fun attributes(field: ModelField, type: SchemaSnapshot): Map<String, ObjectValue> =
        field.children().mapValues { (id, value) ->
            when (property(type, id, value.path).dataType) {
                DataType.TEXT -> TypedValue.Text(value.text())
                DataType.BOOLEAN -> when (value.text()) {
                    "true" -> TypedValue.Bool(true)
                    "false" -> TypedValue.Bool(false)
                    else -> malformed(value.path, "kein BOOLEAN")
                }
                else -> malformed(value.path, "Werttyp im Profil unzulässig")
            }
        }

    private fun call(field: ModelField, id: String): Call {
        field.only("time", "permissions")
        val time = field.required("time")
        val instant = try {
            Instant.parse(time.text())
        } catch (_: DateTimeParseException) {
            malformed(time.path, "ungültiger Zeitpunkt")
        }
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
}
