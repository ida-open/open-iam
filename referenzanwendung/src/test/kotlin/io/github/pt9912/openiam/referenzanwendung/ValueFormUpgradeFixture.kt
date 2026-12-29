package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Clock
import java.nio.file.Path
import java.sql.DriverManager

/** Die zwei Schritte der Übernahme mit dem DDL des Generators aus dem Durchstich. */
object ValueFormUpgradeFixture {
    fun prepare(directory: Path, schema: String) = ValueFormUpgradePlan(schema, "30").writePairs(directory)

    fun install(directory: Path, schema: String, url: String, clock: Clock) =
        Referenzschema.installValueForms(directory, schema, "30", { DriverManager.getConnection(url) }, clock)
}
