package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Kopplung der Realm-Dateien (SPEC-212): Der Service-Account von `openiam-provisioning` trägt in
 * `referenzanwendung/keycloak/realm-openiam-ziel.json` dieselben Rechte wie in der Realm-Datei der Integrationseinheit
 * des Keycloak-Connectors, also dieselben Rollen des Realms, dieselben Rollen je Client und dieselben Gruppen. Die
 * Integrationseinheit prüft die Rechte am laufenden Keycloak gegen die Pflichteinrichtung; dieser Fall hält die Datei
 * der Referenzanwendung daran. Eine Rolle oder Gruppe, die allein in einer der beiden Dateien steht, färbt ihn rot.
 * Beide Dateien liegen im Eingang der Einheit: die eine im Projekt, die andere im genutzten Connector-Projekt.
 */
class RealmRechteKopplungTest {
    private val wurzel: Path = generateSequence(
        Path.of(RealmRechteKopplungTest::class.java.protectionDomain.codeSource.location.toURI()),
    ) { it.parent }.first { Files.isRegularFile(it.resolve("settings.gradle.kts")) }

    private fun rechte(datei: String): Map<String, Any?> {
        val realm = JsonReader.read(Files.readString(wurzel.resolve(datei))) as Map<*, *>
        val konto = (realm["users"] as List<*>).map { it as Map<*, *> }
            .single { it["serviceAccountClientId"] == "openiam-provisioning" }
        return mapOf(
            "realmRoles" to (konto["realmRoles"] as List<*>?).orEmpty().toSet(),
            "clientRoles" to (konto["clientRoles"] as Map<*, *>?).orEmpty()
                .mapValues { (_, rollen) -> (rollen as List<*>).toSet() }.filterValues { it.isNotEmpty() },
            "groups" to (konto["groups"] as List<*>?).orEmpty().toSet(),
        )
    }

    @Test
    fun `der Service-Account traegt in beiden Realm-Dateien dieselben Rollen und Gruppen`() {
        val referenz = rechte("referenzanwendung/keycloak/realm-openiam-ziel.json")
        val integration = rechte(
            "iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/realm-openiam-ziel.json",
        )
        assertTrue((integration.getValue("clientRoles") as Map<*, *>).isNotEmpty()) { "keine Rollen gelesen" }
        assertEquals(integration, referenz)
    }
}
