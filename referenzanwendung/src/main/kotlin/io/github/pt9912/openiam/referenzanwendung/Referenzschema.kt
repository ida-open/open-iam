package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import java.nio.file.Files
import java.nio.file.Path

/** Schemaquellen des gemeinsamen Aufbaus für Durchstich und Messung. */
object Referenzschema {
    private val module = listOf(
        "blf-catalog", "blf-process", "blf-security", "open-iam-access", "open-iam-identity", "open-iam-provisioning",
    )

    @JvmStatic
    fun main(args: Array<String>) {
        val schema = PostgresSchema.deriveExtension(
            javaClass.classLoader, module, setOf("blf_command", "blf_policy_revision"),
        )
        Files.write(Path.of(args.single()), schema.toByteArray())
    }
}
