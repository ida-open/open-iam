package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.iam.types.identity.IdentityTypeModule
import io.github.pt9912.openiam.referenzanwendung.ReferenceIdentityTypes

/** Typen und Regelpaket der Referenzanwendung für die volle Basiskomposition und für Ausschnitte aus ihr. */
object Referenzwerte {
    /** Registriert dieselben Referenztypen für den produktiven Speicher und seine Schemaableitung. */
    fun registry(
        additionalTypes: List<TypeModuleProvider> = emptyList(),
        additionalArtifact: String? = null,
    ): TypeRegistry = TypeRegistry.register(
        additionalArtifact, listOf(IdentityTypeModule(), ReferenceIdentityTypes) + additionalTypes,
    )

    /** Regelpaket der Referenzanwendung: `x_display_name` aus `x_given_name` und `x_family_name` (`regelpakete/`). */
    fun anzeigename(): ByteArray =
        checkNotNull(Referenzwerte::class.java.getResource("/regelpakete/anzeigename.json")).readBytes()

    /** Berechtigung `iam-admin` legt Identitäten an, ändert und liest sie und übergibt und aktiviert Regelpakete. */
    val GRANTS: List<Grant> =
        listOf("object.create", "object.update", "object.read").map { Grant("iam-admin", it, "identity") } +
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("iam-admin", it, typeId = null) }

    /** Grundbestand des Bestandsaufbaus; der Schemaaufbau ergänzt Adapter- und Modultabellen vor dem Start. */
    fun schema(): String = checkNotNull(Referenzwerte::class.java.getResource("/schema/durchstich.sql")).readText()
}
