package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID

/**
 * Beispiel mit festen Angaben; eine Anwendung nimmt sie aus der geprüften Anmeldung. [mandant] ist an die
 * Authentisierung gebunden.
 */
fun sicherheitskontext(mandant: TenantId, angemeldetUm: Instant) = SecurityContext(
    principalId = "person-4711",
    principalType = "USER",
    issuer = "https://idp.example",
    tenantId = mandant.value,
    identityId = null,
    permissions = setOf("iam-admin"),
    authenticatedAt = angemeldetUm,
    correlationId = UUID.randomUUID().toString(),
)

/** Beispiel: legt eine Person an und ändert sie; `commandId` vergibt der Client. */
class Personen(private val befehle: ObjectCommandPort) {
    fun anlegen(kontext: SecurityContext, commandId: String, vorname: String, nachname: String): ObjectWriteResult =
        befehle.create(kontext, ObjectCreation(commandId, "identity", mapOf(
            "x_given_name" to TypedValue.Text(vorname),
            "x_family_name" to TypedValue.Text(nachname),
        )))

    fun umbenennen(
        kontext: SecurityContext, commandId: String, person: ObjectWriteResult, nachname: String,
    ): ObjectWriteResult = befehle.update(kontext, ObjectUpdate(
        commandId, "identity", person.objectId, expectedVersion = person.version,
        properties = mapOf("x_family_name" to TypedValue.Text(nachname)),
    ))
}
