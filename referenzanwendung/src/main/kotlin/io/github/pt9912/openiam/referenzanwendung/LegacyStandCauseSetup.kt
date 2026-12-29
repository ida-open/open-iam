package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory

/** Historische, physische Deklaration aus dem Schema `durchstich.sql` und dessen fachliche Attributzuordnungen. */
internal object LegacyStandCauseSetup {
    private val attributes = mapOf(
        "identity" to setOf("x_given_name", "x_family_name", "x_email", "x_department", "x_display_name"),
        "role" to setOf("name", "permissions", "approval_required"),
        "account" to setOf("target_id", "external_id", "state", "service_account", "stable_id"),
    )
    private val aliases = mapOf(
        "approval_required" to "approvalRequired", "target_id" to "targetId", "external_id" to "externalId",
        "service_account" to "serviceAccount", "stable_id" to "stableId",
        "activation_pending" to "activationPending",
    )
    private val relationSources = mapOf(
        "identity_responsible" to "identity", "role_assignment" to "role", "account_of" to "account",
    )
    private val framework = setOf("tenant_id", "id", "schema_version", "version")

    fun inventory() = PostgresReplayInventory.layouts(attributes.keys, relationSources.keys)

    fun types(source: Map<String, Any?>, layoutManifest: String, revision: String): List<StandCauseSetupType> {
        val expected = inventory().manifest.lineSequence().toSet()
        require(layoutManifest.lineSequence().toSet() == expected) { "Abweichende historische Layoutinventur" }
        relationSources.forEach { (relation, type) -> requireSource(source, relation, type) }
        return attributes.map { (type, required) ->
            val declaration = source.getValue("obj_$type") as Map<*, *>
            val columns = declaration["columns"] as Map<*, *>
            val fields = if (type == "account" && "activation_pending" in columns) {
                required + "activation_pending"
            } else required
            require(columns.keys == framework + fields) { "Abweichende historische Attributzuordnung" }
            val members = fields + fields.mapNotNull(aliases::get) + relationSources.filterValues { it == type }.keys
            StandCauseSetupType(type, revision, members)
        }.sortedBy { it.typeId }
    }

    private fun requireSource(source: Map<String, Any?>, relation: String, type: String) {
        val declaration = source.getValue("rel_$relation") as Map<*, *>
        val constraints = declaration["constraints"] as List<*>
        require(constraints.map { it as Map<*, *> }.any { constraint ->
            constraint["type"] == "foreign_key" && constraint["columns"] == listOf("tenant_id", "source_id") &&
                (constraint["references"] as Map<*, *>)["table"] == "obj_$type"
        }) { "Abweichende historische Relationszuordnung" }
    }
}
