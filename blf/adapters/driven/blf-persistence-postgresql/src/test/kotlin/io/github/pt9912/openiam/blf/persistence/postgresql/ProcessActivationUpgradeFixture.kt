package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection

/** Der Upgrade-Vertrag verwendet in beiden Teststufen dieselbe geprüfte Modulressource. */
object ProcessActivationUpgradeFixture {
    fun install(connection: Connection, ddl: String) = PostgresProcessActivationUpgrade.installFromModule(
        connection, ddl, DdlFixtureQuellen.modulKopien("referenzschema"),
    )
}
