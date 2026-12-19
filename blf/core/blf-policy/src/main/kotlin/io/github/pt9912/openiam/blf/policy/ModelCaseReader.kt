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
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TestExpectation
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.JsonValue
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.acceptsNumericConstraints
import java.time.LocalDate
import java.time.format.DateTimeParseException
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
    /** Prüffall; jeder Verstoß geht an die Verstöße des Felds, und mit einem Verstoß darin ist er `null`. */
    fun read(field: ModelField): ModelCase? {
        field.only("caseId", "state", "call", "request", "expected")
        val violations = field.violations
        val id = field.field("caseId") { caseId ->
            caseId.text().also { if (it.isBlank()) malformed(caseId.path, "leere Fallkennung") }
        }
        val state = violations.attempt { field.required("state").also { it.children() } }?.let(::state)
        val asked = violations.attempt { field.required("request").also { it.children() } }?.let { request(it, state) }
        val expected = field.field("expected") { expected ->
            TestExpectation.entries.firstOrNull { it.name == expected.text() }
                ?: malformed(expected.path, "unbekannte erwartete Entscheidung")
        }
        val call = field.held("call") { call(it, id.orEmpty()) }
        if (!violations.clean(field.path)) return null
        val request = checkNotNull(asked)
        return ModelCase(
            checkNotNull(id), checkNotNull(request.subject), checkNotNull(call).value, checkNotNull(request.action),
            checkNotNull(request.resource), ModelCaseState(checkNotNull(state).objects, state.edges),
            checkNotNull(expected),
        )
    }

    /** Anfrage eines Prüffalls; jedes Feld ist `null`, wenn es keinen Wert hat. */
    private class AskedRequest(val subject: Subject?, val resource: Resource?, val action: String?)

    private fun request(request: ModelField, state: CaseState?): AskedRequest {
        request.only("principal", "process", "action", "resource", "attributeId", "relationTypeId", "targetRef")
        val subject = requestSubject(request, state)
        val resource = resource(request, state)
        val action = request.field("action") { action -> action.text().also { checkAction(action, resource) } }
        return AskedRequest(subject, resource.resource, action)
    }

    /**
     * Ausgangslage; `objectKeys`, `identityKeys` und `recordKeys` sind `null`, wenn eine Kennung keinen Wert hat.
     * [records] nennt je Datensatz ohne Verstoß seine Felder und Verweise.
     */
    private class CaseState(
        val objects: Map<Pair<String, UUID>, Map<String, ObjectValue>>,
        val objectKeys: Set<Pair<String, UUID>>?,
        val identityKeys: Set<UUID>?,
        val principals: Map<Pair<String, String>, Subject>,
        val edges: List<CaseEdge>,
        val records: Map<Pair<RecordKind, UUID>, CaseRecord>,
        val recordKeys: Set<Pair<RecordKind, UUID>>?,
    )

    private fun state(state: ModelField): CaseState {
        state.only("identities", "principals", "objects", "relations", "roles", "records")
        val violations = state.violations
        val identities = identities(state)
        val objectIds = mutableSetOf<UUID>()
        val objects = objects(state, objectIds)
        for (id in identities.keys.keys) objects.keys["identity" to id]?.let { violations.add(REJECTED, it) }
        val all = LinkedHashMap(objects.values)
        for ((key, identity) in identities.values) all["identity" to key] = identity.attributes
        val objectKeys = if (objects.complete && identities.complete) {
            objects.keys.keys + identities.keys.keys.map { "identity" to it }
        } else null
        val identityKeys = if (identities.complete) identities.keys.keys else null
        val roles = roles(state, identityKeys)
        val roleKeys = if (roles.complete) roles.keys.keys else null
        val principals = principals(state, identities.values, identityKeys, roles.values.values.toList())
        val targets = identityKeys?.let { ids -> objectIds.takeIf { objectsComplete(state) }?.plus(ids) }
        val reader = ModelCaseRecords(RecordReferences(identityKeys, roleKeys, targets))
        val records = entries(state, "records", null, reader::entry)
        val recordKeys = if (records.complete) records.keys.keys else null
        return CaseState(
            all, objectKeys, identityKeys, principals, edges(state, objectKeys), records.values, recordKeys,
        )
    }

    /** Jeder Eintrag von `objects` führt eine `objectId` mit Wert. */
    private fun objectsComplete(state: ModelField): Boolean {
        val items = (state.child("objects")?.value as? JsonValue.Arr)?.items ?: return false
        return items.indices.all { state.violations.clean("${state.path}.objects[$it].objectId") } &&
            items.all { (it as? JsonValue.Obj)?.fields?.containsKey("objectId") == true }
    }

    /**
     * Einträge einer Liste der Ausgangslage: [keys] jede Kennung mit Wert und den Feldpfad ihres ersten Eintrags,
     * [values] je Eintrag ohne Verstoß den Inhalt, [complete], wenn jede Kennung einen Wert hat.
     */
    private class Entries<K, V>(val keys: Map<K, String>, val values: Map<K, V>, val complete: Boolean)

    /**
     * Liest die Pflichtliste [key]; [entry] liefert je Eintrag die Kennung (ohne Wert `null`) und den Inhalt. Eine
     * doppelte Kennung nennt im späteren Eintrag das Feld [idField], ohne [idField] den Eintrag (SPEC-387 Nr. 9 b)
     * (1)).
     */
    private fun <K : Any, V : Any> entries(
        state: ModelField, key: String, idField: String?, entry: (ModelField) -> Pair<K?, V?>,
    ): Entries<K, V> {
        val violations = state.violations
        val items = violations.attempt { state.required(key).list() }
            ?: return Entries(emptyMap(), emptyMap(), false)
        val keys = LinkedHashMap<K, String>()
        val values = LinkedHashMap<K, V>()
        var complete = true
        for (item in items) {
            val read = violations.attempt { entry(item) }
            val id = read?.first
            if (id == null) {
                complete = false
            } else if (id in keys) {
                violations.add(REJECTED, idField?.let { "${item.path}.$it" } ?: item.path)
            } else {
                keys[id] = item.path
                read.second?.let { values[id] = it }
            }
        }
        return Entries(keys, values, complete)
    }

    private fun identities(state: ModelField): Entries<UUID, CaseIdentity> =
        entries(state, "identities", "identityId") { entry ->
            entry.only("identityId", "kind", "active", "attributes")
            val id = entry.field("identityId", ::caseUuid)
            val kind = entry.field("kind") { kind ->
                IdentityKind.entries.firstOrNull { it.name == kind.text() } ?: malformed(kind.path, "Identitätsart")
            }
            val active = entry.field("active") { it.boolean() }
            val attributes = entry.field("attributes") { attributes(it, type("identity", entry.path)) }
            val identity = if (id != null && kind != null && active != null && attributes != null) {
                CaseIdentity(CallerIdentity(id.toString(), kind, active), attributes)
            } else null
            id to identity
        }

    /** Objekte der Ausgangslage; jede `objectId` mit Wert kommt nach [ids]. */
    private fun objects(
        state: ModelField, ids: MutableSet<UUID>,
    ): Entries<Pair<String, UUID>, Map<String, ObjectValue>> =
        entries(state, "objects", null) { entry ->
            entry.only("typeId", "objectId", "attributes", "undetermined")
            val snapshot = entry.field("typeId") { type(it.text(), it.path) }
            val id = entry.field("objectId", ::caseUuid)?.also { ids.add(it) }
            val values = entry.field("attributes") { attributes ->
                if (snapshot == null) attributes.children().let { null } else attributes(attributes, snapshot)
            }?.toMutableMap()
            val undetermined = entry.field("undetermined") { list ->
                list.list().mapNotNull { item ->
                    item.checked {
                        val name = snapshot?.let { type -> property(type, it.text(), it.path).attributeId } ?: it.text()
                        if (values != null && values.put(name, UndeterminedValue) != null) {
                            malformed(it.path, "konkreter und unbestimmter Wert")
                        }
                        name
                    }
                }
            }
            val key = if (snapshot != null && id != null) snapshot.typeId to id else null
            key to values?.takeIf { undetermined != null }
        }

    /**
     * Rollen; `permissions`, `assignedTo` und `owners` (nach `issuer` und `principalId`) sind Mengen, ein zweites
     * gleiches Element ist ein Verstoß an ihm (SPEC-384 Nr. 4 e) (5)).
     */
    private fun roles(state: ModelField, identities: Set<UUID>?): Entries<UUID, CaseRole> =
        entries(state, "roles", "roleId") { entry ->
            entry.only("roleId", "permissions", "owners", "assignedTo")
            val id = entry.field("roleId", ::caseUuid)
            val permissions = entry.field("permissions") { list ->
                val names = list.list().mapNotNull { permission -> permission.checked { permissionName(it) to it } }
                val distinct = mutableSetOf<String>()
                for ((name, item) in names) if (!distinct.add(name)) entry.violations.add(REJECTED, item.path)
                distinct
            }
            entry.field("owners") { list -> list.distinct(::owner) }
            val assignedTo = entry.field("assignedTo") { list ->
                list.distinct { member ->
                    member.checked {
                        caseUuid(it).also { identity ->
                            if (identities != null && identity !in identities) {
                                malformed(it.path, "unbekannte Identität")
                            }
                        }
                    }
                }.toSet()
            }
            val role = if (id != null && permissions != null && assignedTo != null) {
                CaseRole(RoleGrant(id.toString(), id.toString(), permissions), assignedTo)
            } else null
            id to role
        }

    /** Verantwortlicher einer Rolle; verglichen wird nach `issuer` und `principalId`, ohne Wert eines davon `null`. */
    private fun owner(owner: ModelField): Pair<String, String>? {
        owner.only("issuer", "principalId", "dormant")
        val issuer = owner.field("issuer") { it.text() }
        val principalId = owner.field("principalId") { it.text() }
        owner.held("dormant") { it.boolean() }
        return if (issuer != null && principalId != null) issuer to principalId else null
    }

    /**
     * Elemente der Liste als Menge (SPEC-384 Nr. 4 e) (5)): [key] prüft ein Element und nennt, wonach es verglichen
     * wird; ein späteres gleiches ist ein Verstoß an ihm, und ein Element ohne Vergleichswert vergleicht nichts.
     */
    private fun <K : Any> ModelField.distinct(key: (ModelField) -> K?): List<K> {
        val seen = LinkedHashSet<K>()
        for (item in list()) {
            val compared = violations.attempt { key(item) } ?: continue
            if (!seen.add(compared)) violations.add(REJECTED, item.path)
        }
        return seen.toList()
    }

    private fun principals(
        state: ModelField, identities: Map<UUID, CaseIdentity>, identityKeys: Set<UUID>?, roles: List<CaseRole>,
    ): Map<Pair<String, String>, Subject> = entries(state, "principals", null) { entry ->
        entry.only("issuer", "principalId", "principalType", "identityId", "systemRoles")
        val issuer = entry.field("issuer") { it.text() }
        val principalId = entry.field("principalId") { it.text() }
        val principalType = entry.held("principalType") { it.text() }
        val identityId = entry.held("identityId") { field ->
            caseUuid(field).also {
                if (identityKeys != null && it !in identityKeys) malformed(field.path, "unbekannte Identität")
            }
        }
        val systemRoles = entry.field("systemRoles") { list ->
            list.distinct { role ->
                role.checked {
                    SystemRole.entries.firstOrNull { known -> known.roleId == it.text() }
                        ?: malformed(it.path, "unbekannte Systemrolle")
                }
            }.toSet()
        }
        val key = if (issuer != null && principalId != null) issuer to principalId else null
        val subject = if (key != null && principalType != null && identityId != null && systemRoles != null) {
            val linked = identityId.value
            Subject(Principal(key.first, key.second, principalType.value), systemRoles,
                linked?.let { identities[it]?.identity }, roles.filter { linked in it.assignedTo }.map { it.grant })
        } else null
        key to subject
    }.values

    private fun requestSubject(request: ModelField, state: CaseState?): Subject? {
        val principal = request.optional("principal")
        val process = request.optional("process")
        if ((principal == null) == (process == null)) request.violated()
        val asker = principal?.checked { field ->
            field.only("issuer", "principalId")
            val issuer = field.field("issuer") { it.text() }
            val principalId = field.field("principalId") { it.text() }
            if (issuer == null || principalId == null) null
            else state?.principals?.get(issuer to principalId)
                ?: Subject(Principal(issuer, principalId, null), emptySet())
        }
        val flow = process?.checked { field -> field.process()?.let { Subject(null, emptySet(), process = it) } }
        return if (principal != null && process != null) null else asker ?: flow
    }

    /** Ressource der Anfrage; [resource] ist `null` ohne Wert, [shape] trägt, was die Aktion liest. */
    private class RequestResource(val resource: Resource?, val shape: Shape?)

    /**
     * Art der Ressource, ob die Anfrage `attributeId` bzw. `relationTypeId` nennt, und bei `RECORD` die Art des
     * Datensatzes.
     */
    private class Shape(
        val kind: ResourceKind, val attribute: Boolean, val relation: Boolean, val record: RecordKind?,
    )

    private fun resource(request: ModelField, state: CaseState?): RequestResource {
        val violations = request.violations
        val field = violations.attempt { request.required("resource").also { it.children() } }
            ?: return RequestResource(null, null)
        field.only("kind", "typeId", "objectId", "proposed", "proposedRelations", "recordKind", "recordId")
        val (kind, type) = kindAndType(field)
        val objects = state?.objectKeys
        val objectId = objectReference(field, kind, type, objects)
        val proposed = proposedValues(field, kind, type)
        val attribute = attributeQuestion(request, type)
        val (relation, targetId) = relationQuestion(request, type, objects)
        if (kind == ResourceKind.RECORD) request.optional("targetRef")?.let { violations.add(REJECTED, it.path) }
        val proposedRelations = proposedRelations(field, kind, type, objects)
        val record = recordReference(field, kind, state?.recordKeys)
        if (kind == null || attribute == null || relation == null) return RequestResource(null, null)
        val shape = Shape(kind, attribute.value != null, relation.value != null, record.kind)
            .takeIf { kind != ResourceKind.RECORD || record.kind != null }
        val resource = if (type != null && violations.clean(field.path)) {
            val stored = record.stored(state)
            Resource(kind, type.value?.typeId, objectId, proposed = proposed,
                proposedRelations = proposedRelations, attributeId = attribute.value, relationTypeId = relation.value,
                targetId = targetId, recordKind = record.kind, recordId = record.id?.toString(),
                fields = stored?.fields, links = stored?.links)
        } else null
        return RequestResource(resource, shape)
    }

    /** `recordKind` und `recordId` der Ressource; jedes ist `null` ohne Wert. */
    private class RecordRef(val kind: RecordKind?, val id: UUID?) {
        /** Der genannte Datensatz in [state]; ohne Art, Kennung oder Eintrag `null`. */
        fun stored(state: CaseState?): CaseRecord? =
            kind?.let { recordKind -> id?.let { state?.records?.get(recordKind to it) } }
    }

    /**
     * `recordKind` und `recordId` stehen genau bei `RECORD` (SPEC-384 Nr. 4 e) (2)); `recordKind` ist eine Art nach
     * SPEC-383 Nr. 2, und `recordId` nennt einen Eintrag von `records` mit derselben Art (Nr. 4 d)). Ohne Wert von
     * [records] oder `recordKind` entfällt der Verweis.
     */
    private fun recordReference(
        resource: ModelField, kind: ResourceKind?, records: Set<Pair<RecordKind, UUID>>?,
    ): RecordRef {
        val violations = resource.violations
        for (name in listOf("recordKind", "recordId")) {
            if (kind != null && (resource.optional(name) != null) != (kind == ResourceKind.RECORD)) {
                violations.add(REJECTED, "${resource.path}.$name")
            }
        }
        val recordKind = resource.optional("recordKind")?.checked(::recordKind)
        val idField = resource.optional("recordId")
        val id = idField?.checked(::caseUuid)
        if (id != null && recordKind != null && records != null && (recordKind to id) !in records) {
            violations.add(REJECTED, checkNotNull(idField).path)
        }
        return RecordRef(recordKind, id)
    }

    /**
     * `kind` und `typeId` der Ressource. Hat `kind` einen Wert, steht `typeId` genau dann, wenn sie weder `TENANT` noch
     * `RECORD` ist; ein Verstoß dagegen liegt an `typeId`, das danach keinen Wert hat.
     */
    private fun kindAndType(field: ModelField): Pair<ResourceKind?, Held<SchemaSnapshot?>?> {
        val kind = field.field("kind") { kind ->
            ResourceKind.entries.firstOrNull { it.name == kind.text() }
                ?: malformed(kind.path, "unbekannte Art der Ressource")
        }
        val type = field.held("typeId") { type(it.text(), it.path) }
        if (kind != null && (field.optional("typeId") == null) != (kind in UNTYPED)) {
            field.violations.add(REJECTED, "${field.path}.typeId")
            return kind to null
        }
        return kind to type
    }

    /** `attributeId` der Anfrage; ein Attribut des Typs der Ressource, ohne Wert von `typeId` ohne Wert. */
    private fun attributeQuestion(request: ModelField, type: Held<SchemaSnapshot?>?): Held<String?>? =
        request.held("attributeId") { attribute ->
            if (type == null) attribute.text().let { null }
            else property(type.value ?: malformed(attribute.path, "Ressource führt keine Attribute"),
                attribute.text(), attribute.path).attributeId
        }

    /** `objectId` der Ressource; steht allein bei `OBJECT` und nennt ein geführtes Objekt ihres Typs. */
    private fun objectReference(
        resource: ModelField, kind: ResourceKind?, type: Held<SchemaSnapshot?>?, objects: Set<Pair<String, UUID>>?,
    ): UUID? {
        val field = resource.optional("objectId")
        val objectId = field?.checked(::caseUuid)
        if (kind != null && (field != null) != (kind == ResourceKind.OBJECT)) {
            resource.violations.add(REJECTED, "${resource.path}.objectId")
        }
        if (field != null && objectId != null && type != null && objects != null &&
            (type.value?.typeId to objectId) !in objects
        ) resource.violations.add(REJECTED, field.path)
        return objectId
    }

    /** `proposed` der Ressource; steht allein bei `NEW`, seine Werte liest der Typ der Ressource. */
    private fun proposedValues(
        resource: ModelField, kind: ResourceKind?, type: Held<SchemaSnapshot?>?,
    ): Map<String, ObjectValue>? = resource.optional("proposed")?.let { proposed ->
        if (kind != null && kind != ResourceKind.NEW) {
            resource.violations.add(REJECTED, proposed.path)
            null
        } else proposed.checked { attributes -> type?.value?.let { attributes(attributes, it) } }
    }

    private fun relationQuestion(
        request: ModelField, type: Held<SchemaSnapshot?>?, objects: Set<Pair<String, UUID>>?,
    ): Pair<Held<String?>?, UUID?> {
        val violations = request.violations
        val relationField = request.optional("relationTypeId")
        val targetField = request.optional("targetRef")
        if ((relationField != null) != (targetField != null)) {
            request.violated()
        }
        val relation = request.held("relationTypeId") {
            if (type == null) it.text().let { null } else relations.outgoing(it, type.value?.typeId)
        }
        val targetId = targetField?.checked(::caseUuid)
        val relationId = relation?.value
        if (targetField != null && targetId != null && relationId != null && type != null && objects != null &&
            (relations.targetTypes[relationId] to targetId) !in objects
        ) violations.add(REJECTED, targetField.path)
        return relation to targetId
    }

    private fun proposedRelations(
        resource: ModelField, kind: ResourceKind?, type: Held<SchemaSnapshot?>?, objects: Set<Pair<String, UUID>>?,
    ): List<ProposedRelation>? = resource.optional("proposedRelations")?.let { field ->
        if (kind != null && kind != ResourceKind.NEW) {
            field.violations.add(REJECTED, field.path)
            return null
        }
        field.checked { list ->
            val read = list.list().mapNotNull { entry -> entry.checked { proposedRelation(it, type, objects) } }
            list.distinct(::proposedKey)
            read
        }
    }

    /**
     * Wonach zwei vorgeschlagene Beziehungen verglichen werden: `relationTypeId` und `targetId`, je ohne Verstoß
     * (SPEC-384 Nr. 4 e) (5), SPEC-387 Nr. 9 b) (4)).
     */
    private fun proposedKey(entry: ModelField): Pair<String, String>? {
        val relation = entry.child("relationTypeId")?.takeIf { entry.violations.clean(it.path) }
        val target = entry.child("targetId")?.takeIf { entry.violations.clean(it.path) }
        val relationId = (relation?.value as? JsonValue.Str)?.value ?: return null
        val targetId = (target?.value as? JsonValue.Str)?.value ?: return null
        return relationId to targetId
    }

    private fun proposedRelation(
        entry: ModelField, type: Held<SchemaSnapshot?>?, objects: Set<Pair<String, UUID>>?,
    ): ProposedRelation? {
        entry.only("relationTypeId", "targetId")
        val relationId = entry.field("relationTypeId") {
            if (type == null) it.text().let { null } else relations.outgoing(it, type.value?.typeId)
        }
        val target = entry.optional("targetId")
        val targetId = entry.field("targetId", ::caseUuid)
        if (target != null && targetId != null && relationId != null && type != null && objects != null &&
            (relations.targetTypes[relationId] to targetId) !in objects
        ) entry.violations.add(REJECTED, target.path)
        return if (relationId != null && targetId != null) ProposedRelation(relationId, targetId) else null
    }

    /**
     * Die Aktion ist eine nach SPEC-383 und passt zur Ressource (SPEC-384 Nr. 4 e) (3)): `TENANT` mit `T`, `RECORD`
     * mit `R(art)` derselben Art; ein Objekt mit `attributeId` mit `O` mit `attributeId` (`pseudonym.query` allein bei
     * `ALL_OF_TYPE`), mit `relationTypeId` mit dem Quellobjekt einer Relation, ohne beide mit `O`. Ohne Wert von
     * `kind`, `recordKind`, `attributeId` oder `relationTypeId` entfällt die Prüfung.
     */
    private fun checkAction(field: ModelField, resource: RequestResource?) {
        val shape = resource?.shape ?: return
        val action = field.text()
        val targets = ModelActions.resources[action].orEmpty()
        val valid = when {
            shape.kind == ResourceKind.TENANT -> ActionResource.Tenant in targets
            shape.kind == ResourceKind.RECORD -> shape.record?.let { ActionResource.Record(it) in targets } == true
            shape.attribute -> ActionResource.Attribute in targets &&
                (action != ModelActions.PSEUDONYM_QUERY || shape.kind == ResourceKind.ALL_OF_TYPE)
            shape.relation -> ActionResource.Relation in targets
            else -> ActionResource.Object in targets
        }
        if (!valid) malformed(field.path, "Aktion und Ressource passen nicht")
    }

    private fun edges(state: ModelField, objects: Set<Pair<String, UUID>>?): List<CaseEdge> {
        val violations = state.violations
        val items = violations.attempt { state.required("relations").list() }.orEmpty()
        val edges = items.mapIndexedNotNull { index, item ->
            violations.attempt { edge(item, index, objects) }?.let { item to it }
        }
        val seen = mutableSetOf<Triple<String, UUID, UUID>>()
        for ((item, edge) in edges) {
            val compared = objects != null && ENDS.all { violations.clean("${item.path}.$it") }
            if (compared && !seen.add(Triple(edge.type, edge.source, edge.target))) violations.add(REJECTED, item.path)
        }
        return edges.map { it.second }
    }

    /**
     * Beziehung der Ausgangslage mit der Kennung `UUID(0, Index + 1)`; ein Ende, das [objects] nicht führt, ist ein
     * Verstoß an `sourceId` bzw. `targetId`, ohne Wert von Relationsart, Ende oder [objects] entfällt die Prüfung.
     */
    private fun edge(edge: ModelField, index: Int, objects: Set<Pair<String, UUID>>?): CaseEdge? {
        edge.only("relationTypeId", "sourceId", "targetId", "dormant")
        val violations = edge.violations
        val type = edge.field("relationTypeId") { it.text() to relations.declared(it) }
        val source = edge.field("sourceId", ::caseUuid)
        val target = edge.field("targetId", ::caseUuid)
        val dormant = edge.held("dormant") { it.boolean() }
        if (type != null && objects != null) {
            val (sourceType, targetType) = type.second
            if (source != null && (sourceType to source) !in objects) violations.add(REJECTED, "${edge.path}.sourceId")
            if (target != null && (targetType to target) !in objects) violations.add(REJECTED, "${edge.path}.targetId")
        }
        if (type == null || source == null || target == null) return null
        return CaseEdge(UUID(0, index + 1L), type.first, source, target, dormant?.value ?: false)
    }

    /**
     * Werte je Attribut; jeder Wert und jeder Listeneintrag ist eine eigene Prüfung. Der Wert eines pseudonymisierten
     * Attributs steht als Form, wie die Lesesicht ihn liefert (SPEC-384 Nr. 4: dieselbe Auswertung).
     */
    private fun attributes(field: ModelField, type: SchemaSnapshot): Map<String, ObjectValue> =
        field.children().mapNotNull { (id, value) ->
            value.checked {
                val property = property(type, id, it.path)
                val parsed = value(it, property)
                if (property.pseudonymization != Pseudonymization.NONE && parsed is TypedValue.Text) {
                    PseudonymizedValue(parsed.value)
                } else parsed
            }?.let { id to it }
        }.toMap()

    /**
     * Wert in der Textform seines Typs (SPEC-460 Nr. 4); jede andere ist ein Wert falschen Typs (SPEC-384 Nr. 4 d)).
     */
    private fun value(value: ModelField, property: PropertyDefinition): ObjectValue {
        val parsed = when (property.dataType) {
            DataType.TEXT -> TypedValue.Text(value.text())
            DataType.INTEGER -> NumericExpressions.integerLiteral(value.text(), value.path)
            DataType.DECIMAL -> NumericExpressions.decimalLiteral(value.text(), value.path)
            DataType.LIST -> listValue(value, property)
            DataType.DATETIME -> RulePackageReader.policyDateTime(value.text(), value.path)
            DataType.BOOLEAN -> TypedValue.Bool(value.boolean())
            DataType.DATE -> ObjectValue.Date(date(value))
            DataType.UUID -> TypedValue.Text(matching(value, UUID_FORM, "keine UUID in Kleinschreibung"))
            DataType.ENUM -> TypedValue.Text(constant(value, property))
        }
        if (value.violations.clean(value.path) && !property.acceptsNumericConstraints(parsed)) {
            malformed(value.path, "Attributgrenze im Prüffall verletzt")
        }
        return parsed
    }

    private fun matching(value: ModelField, form: Regex, reason: String): String =
        value.text().also { if (!form.matches(it)) malformed(value.path, reason) }

    private fun constant(value: ModelField, property: PropertyDefinition): String =
        value.text().also {
            if (it !in property.enumValues.orEmpty()) malformed(value.path, "keine Konstante der Werteliste")
        }

    /** `JJJJ-MM-TT` mit den Jahren 0001 bis 9999 (SPEC-460 Nr. 4). */
    private fun date(value: ModelField): LocalDate {
        val text = value.text()
        if (!DATE_FORM.matches(text) || text.startsWith("0000")) malformed(value.path, "kein Datum JJJJ-MM-TT")
        return try {
            LocalDate.parse(text)
        } catch (_: DateTimeParseException) {
            malformed(value.path, "ungültiges Datum")
        }
    }

    /**
     * Liste mit Elementen vom Elementtyp von [property]; jeder Eintrag ist eine eigene Prüfung, bei `DECIMAL` auch
     * gegen `@Decimal` des Attributs; bei `TEXT` hält die Zahl der Elemente `@Size`, wenn kein Element einen Verstoß
     * hat (SPEC-384 Nr. 4 e) (4)).
     */
    private fun listValue(value: ModelField, property: PropertyDefinition): ObjectValue = when (property.elementType) {
        DataType.TEXT -> ObjectValue.TextList(value.list().mapNotNull { item -> item.checked { it.text() } }).also {
            val size = property.size
            if (value.violations.clean(value.path) && size != null &&
                it.values.size !in (size.min ?: 0)..(size.max ?: Int.MAX_VALUE)
            ) malformed(value.path, "Attributgrenze im Prüffall verletzt")
        }
        DataType.INTEGER -> ObjectValue.IntegerList(value.list().mapNotNull { item ->
            item.checked { NumericExpressions.integerLiteral(it.text(), it.path).value }
        })
        DataType.DECIMAL -> {
            val element = PropertyDefinition(property.attributeId, DataType.DECIMAL, decimal = property.decimal)
            ObjectValue.DecimalList(value.list().mapNotNull { item ->
                item.checked {
                    val parsed = NumericExpressions.decimalLiteral(it.text(), it.path)
                    if (!element.acceptsNumericConstraints(parsed)) malformed(it.path, "Attributgrenze verletzt")
                    parsed.value
                }
            })
        }
        else -> malformed(value.path, "Attributtyp im Prüffall unzulässig")
    }

    private fun call(field: ModelField, id: String): Call? {
        field.only("time", "permissions")
        val instant = field.field("time") { RulePackageReader.policyDateTime(it.text(), it.path).value }
        val permissions = field.field("permissions") { list ->
            list.distinct { permission -> permission.checked { it.text() } }.toSet()
        }
        return if (instant != null && permissions != null) Call(instant, permissions, id) else null
    }

    /** Eine Bedingung über mehrere Felder dieses Objekts ist ein Verstoß an ihm (SPEC-387 Nr. 9 b) (1)). */
    private fun ModelField.violated() = violations.add(REJECTED, path)

    private data class CaseIdentity(val identity: CallerIdentity, val attributes: Map<String, ObjectValue>)

    private data class CaseRole(val grant: RoleGrant, val assignedTo: Set<UUID>)

    private companion object {
        /** Felder, die ein Doppel zweier Beziehungen vergleicht (SPEC-387 Nr. 9 b) (4)). */
        val ENDS = listOf("relationTypeId", "sourceId", "targetId")

        /** Arten der Ressource ohne `typeId` (SPEC-384 Nr. 4 e) (2)). */
        val UNTYPED = setOf(ResourceKind.TENANT, ResourceKind.RECORD)
        val UUID_FORM = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
        val DATE_FORM = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")
    }
}

/** Kennung eines Prüffalls als `UUID` in kanonischer Form (SPEC-384 Nr. 4 a)). */
internal fun caseUuid(field: ModelField): UUID {
    val text = field.text()
    val id = try {
        UUID.fromString(text)
    } catch (_: IllegalArgumentException) {
        malformed(field.path, "ungültige UUID")
    }
    return id.takeIf { it.toString() == text } ?: malformed(field.path, "nicht kanonische UUID")
}
