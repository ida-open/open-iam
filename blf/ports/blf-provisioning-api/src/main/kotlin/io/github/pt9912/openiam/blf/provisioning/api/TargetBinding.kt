package io.github.pt9912.openiam.blf.provisioning.api

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueType
import io.github.pt9912.openiam.blf.api.decision.PrincipalRef

/** Zieloperationen einer Klasse (SPEC-675 Nr. 1). */
enum class Operation { CREATE, UPDATE, ADD_MEMBER, REMOVE_MEMBER, DISABLE, ENABLE, DELETE }

/**
 * Eine Ressource, je Mandant und Bindung eindeutig (SPEC-675 Nr. 2). Die Textform nennt den [externalKey] nicht.
 */
data class ResourceRef(
    val tenantId: TenantId,
    val bindingId: String,
    val resourceClass: String,
    val externalKey: String,
) {
    override fun toString(): String =
        "ResourceRef(tenantId=$tenantId, bindingId=$bindingId, resourceClass=$resourceClass)"
}

/** Eine Fassung der Zielbindung einer Fachdomäne (SPEC-675 Nr. 3). */
data class TargetBinding(
    val tenantId: TenantId,
    val bindingId: String,
    val domainId: String,
    val target: TargetRef,
    val scope: BindingScope,
    val coordinationRef: String?,
    val classes: List<ResourceClass>,
    val state: BindingState,
    val leftParts: List<ScopePart>,
    val connectorId: String?,
    val connectorVersion: String?,
    val configurationDigest: String?,
    val unguardedClasses: List<String>,
    val initialSecretClasses: List<String>,
    val unprovenOperations: List<ClassOperations>,
    val proposedBy: PrincipalRef?,
    val approvedBy: PrincipalRef?,
    val blockedCode: ErrorCode?,
    val version: Long,
)

enum class BindingState { PROPOSED, ACTIVE, BLOCKED }

data class TargetRef(val targetKind: String, val endpoint: String)

/** Der verwaltete Bereich: Teile des Ziels und die Klassen darin. */
data class BindingScope(val parts: List<ScopePart>, val classes: List<String>)

data class ScopePart(val kind: String, val name: String?)

data class ClassOperations(val resourceClass: String, val operations: Set<Operation>)

/**
 * Deklaration einer Ressourcenklasse (SPEC-675 Nr. 1). Ohne Angabe gilt für [presenceGrants] und [membersGrant] wahr;
 * jede andere Angabe ist zu machen.
 */
data class ResourceClass(
    val domainId: String,
    val resourceClass: String,
    val keyFields: List<String>,
    val fields: List<FieldDecl>,
    val operations: List<OperationDecl>,
    val onLastDemand: LastDemand,
    val partField: PartField?,
    val fullyManaged: Boolean,
    val presenceGrants: Boolean = true,
    val membersGrant: Boolean = true,
)

/** Was mit einer Ressource geschieht, deren letzter Bedarf entfällt. */
enum class LastDemand { RETAIN, DISABLE, REMOVE }

/**
 * Ein Feld einer Klasse; [valueType] ist der Typ eines einzelnen Eintrags. [narrowToWide] ordnet Werte vom engsten zum
 * weitesten. Ohne Angabe gilt [grants] als wahr.
 */
data class FieldDecl(
    val name: String,
    val valueType: ValueType,
    val merge: MergeRule,
    val secret: Boolean,
    val narrowToWide: List<TypedValue>,
    val grants: Boolean = true,
)

/** Wie mehrere Bedarfe ein Feld bestimmen: genau ein Eintrag oder die Vereinigung. */
enum class MergeRule { EXCLUSIVE, UNION }

/** Das Feld, dessen Werte die Teile nennen, die eine Ressource betrifft; ohne [written] wird es allein gelesen. */
data class PartField(val field: String, val kind: String, val written: Boolean)

/** [released] gibt die Operation zur Ausführung frei. */
data class OperationDecl(val op: Operation, val released: Boolean)
