package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.nio.file.Files
import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Testumgebung der Integrationseinheit (SPEC-542 Anm. 10 Nr. 2): der Dienst `postgres` aus
 * `src/integration/compose.yaml` unter dem Compose-Projekt des Laufs. Je Paar unter `ddl/` (Nr. 8) entsteht eine
 * Vorlagen-Datenbank gleichen Namens, `-` als `_`; jede Datenbank eines Falls ist eine frische Kopie einer Vorlage. Den
 * Hinweg eines Migrationspaars installiert der Fall ([hinweg]). Den Generator ruft sie nicht.
 * Die Dienste entfernt `tools/repo/integration-test.sh`.
 */
class PersistenzTestumgebung : AutoCloseable {
    private val compose = listOf("docker", "compose", "-p", eigenschaft("openiam.integration.composeProjekt"),
        "-f", eigenschaft("openiam.integration.composeDatei"))
    private val laufende = AtomicInteger()
    private val vorlagen = mutableSetOf<String>()
    private val port: Int

    init {
        try {
            run("up", "-d", "--wait", "--pull", "never", "postgres")
            port = run("port", "postgres", "5432").trim().substringAfterLast(':').toInt()
            val paare = listOf(
                AUFTRAG_AKTUELL, AUFTRAG_HISTORISCH, BERECHNUNGSSTAND_VORHER, PROZESSAKTIVIERUNG_VORHER,
                URHEBERSTAENDE_VORHER, URHEBERVERTRAG, URHEBERVERTRAG_VORHER,
                FORMTABELLEN_VORHER, GRUNDSCHEMA, LISTENOBJEKT, POLICYDATEN,
                MODULHERKUNFT_VORHER, REFERENZSCHEMA, SATZTABELLEN, SCHEMAABLEITUNG, UPGRADE_VORHER,
            )
            for (name in paare) {
                vorlage(name, ddl(name))
            }
        } catch (failure: Throwable) {
            runCatching { close() }
            throw failure
        }
    }

    /** JDBC-Adresse der Datenbank [name] für den Rollennamen `postgres` ohne Kennwort (nur 127.0.0.1). */
    fun url(name: String) = "jdbc:postgresql://127.0.0.1:$port/$name?user=postgres"

    /** Verbindung zur Datenbank [url] unter der Login-Rolle [role] ohne Kennwort. */
    fun connectionAs(url: String, role: String): Connection =
        DriverManager.getConnection(url.substringBefore('?'), role, "")

    /** Eine frische Kopie der Vorlage [vorlage]; mit [mandanten] tragen [ContractTenants.A] und `B` eine Zeile. */
    fun datenbank(vorlage: String, mandanten: Boolean = true): String {
        val datei = vorlage.replace('-', '_')
        require(datei in vorlagen) { "keine Vorlage $vorlage" }
        val name = "${datei}_${laufende.incrementAndGet()}"
        sql(url("postgres"), "CREATE DATABASE $name TEMPLATE $datei")
        val url = url(name)
        if (mandanten) {
            sql(url, "INSERT INTO blf_tenant (tenant_id, since, state, locks, version) VALUES " +
                "('${ContractTenants.A.value}', '1970-01-01T00:00:00Z', 'ACTIVE', '', 1), " +
                "('${ContractTenants.B.value}', '1970-01-01T00:00:00Z', 'ACTIVE', '', 1)")
        }
        return url
    }

    /** Eine frische Datenbank ohne Tabellen, für eine Altform, die der Fall selbst anlegt. */
    fun leereDatenbank(): String {
        val name = "leer_${laufende.incrementAndGet()}"
        sql(url("postgres"), "CREATE DATABASE $name")
        return url(name)
    }

    /** Legt die Vorlagen-Datenbank [name] mit [ddl] an, `-` im Namen als `_`. */
    fun vorlage(name: String, ddl: String) {
        val datei = name.replace('-', '_')
        require(datei.matches(Regex("[a-z][a-z0-9_]{0,40}")) && vorlagen.add(datei)) { "ungültige Vorlage $name" }
        sql(url("postgres"), "CREATE DATABASE $datei")
        val snapshots = when (name) {
            REFERENZSCHEMA, "referenzschema_ohne_restrict", BERECHNUNGSSTAND_VORHER, MODULHERKUNFT_VORHER,
            UPGRADE_VORHER, URHEBERSTAENDE_VORHER -> DdlFixtureQuellen.registryStoreTypes
            URHEBERVERTRAG, URHEBERVERTRAG_VORHER -> DdlFixtureQuellen.standCauseTypes
            FORMTABELLEN_VORHER -> DdlFixtureQuellen.valueFormTypes
            LISTENOBJEKT -> DdlFixtureQuellen.listenobjektTypes
            POLICYDATEN -> DdlFixtureQuellen.policyDataTypes
            SCHEMAABLEITUNG -> DdlFixtureQuellen.schemaAbleitungTypes
            GRUNDSCHEMA, SATZTABELLEN -> emptyList()
            else -> null
        }
        val inventory = snapshots?.let(PostgresReplayInventory::fromSnapshots)
        val setup = inventory?.let(PostgresReplayCatalogSetup::newInstallation).orEmpty()
        sql(url(datei), ddl + "\n" + setup)
    }

    /** Ergänzt die dokumentierten Legacy-Tabellen und deren Inventur im selben Installationsschritt. */
    fun ergaenzeLegacyObjekte(url: String, previous: Collection<SchemaSnapshot>) {
        val target = PostgresReplayInventory.layouts(previous.map { it.typeId }.toSet() + setOf("identity", "role", "account"),
            previous.flatMap { it.relationDefinitions.map { definition -> definition.relationId } }.toSet() +
                setOf("identity_responsible", "role_assignment", "account_of"))
        DriverManager.getConnection(url).use { connection ->
            PostgresReplayCatalogSetup.migrate(connection, PostgresReplayInventory.fromSnapshots(previous),
                target, altform("durchstich-objekte.sql"))
        }
    }

    /** Sichert eine isolierte Falldatenbank samt Installationskatalog und stellt sie in eine leere Datenbank wieder her. */
    fun wiederhergestellteKopie(source: String): String {
        val target = leereDatenbank()
        fun name(url: String) = url.substringBefore('?').substringAfterLast('/')
        val dump = "/tmp/${name(target)}.dump"
        run("exec", "-T", "postgres", "pg_dump", "-U", "postgres", "-Fc", "-f", dump, name(source))
        try {
            run("exec", "-T", "postgres", "pg_restore", "-U", "postgres", "--exit-on-error", "-d", name(target), dump)
        } finally {
            run("exec", "-T", "postgres", "rm", "-f", dump)
        }
        return target
    }

    fun sql(url: String, sql: String) {
        DriverManager.getConnection(url).use { connection -> connection.createStatement().use { it.execute(sql) } }
    }

    override fun close() {
        run("down", "-v", "--remove-orphans")
    }

    private fun run(vararg args: String): String {
        val log = Files.createTempFile("persistenz-compose-", ".log")
        try {
            val process = ProcessBuilder(compose + args).redirectErrorStream(true).redirectOutput(log.toFile()).start()
            process.outputStream.close()
            if (!process.waitFor(COMPOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                error("Das Testkommando der Persistenz hat seine Laufzeit überschritten")
            }
            val output = Files.readString(log)
            check(process.exitValue() == 0) { "Testkommando ${args.first()}, Exit ${process.exitValue()}: $output" }
            return output
        } finally {
            Files.deleteIfExists(log)
        }
    }

    companion object {
        /** Die DDL-Fixtures unter `ddl/`, je eine Vorlagen-Datenbank gleichen Namens. */
        const val AUFTRAG_AKTUELL = "auftrag-aktuell"
        const val AUFTRAG_HISTORISCH = "auftrag-historisch"
        const val BERECHNUNGSSTAND_VORHER = "berechnungsstand-vorher"
        const val PROZESSAKTIVIERUNG_VORHER = "prozessaktivierung-vorher"
        const val URHEBERSTAENDE_VORHER = "urheberstaende-vorher"
        const val URHEBERVERTRAG = "urhebervertrag"
        const val URHEBERVERTRAG_VORHER = "urhebervertrag-vorher"
        const val FORMTABELLEN_VORHER = "formtabellen-vorher"
        const val GRUNDSCHEMA = "grundschema"
        const val LISTENOBJEKT = "listenobjekt"
        const val MODULHERKUNFT_VORHER = "modulherkunft-vorher"
        const val REFERENZSCHEMA = "referenzschema"
        const val POLICYDATEN = "policydaten"
        const val SATZTABELLEN = "satztabellen"
        const val SCHEMAABLEITUNG = "schemaableitung"
        const val UPGRADE_VORHER = "upgrade-vorher"
        private const val COMPOSE_TIMEOUT_SECONDS = 120L

        /** Die eingecheckte Altform `altformen/<name>` (kein Paar nach SPEC-542 Anm. 10 Nr. 8). */
        fun altform(name: String): String =
            checkNotNull(PersistenzTestumgebung::class.java.getResourceAsStream("/altformen/$name")) {
                "Altform $name fehlt"
            }.use { String(it.readAllBytes(), Charsets.UTF_8) }

        /** Das eingecheckte DDL `ddl/<name>/schema.sql` (SPEC-542 Anm. 10 Nr. 8). */
        fun ddl(name: String): String =
            checkNotNull(PersistenzTestumgebung::class.java.getResourceAsStream("/ddl/$name/schema.sql")) {
                "DDL-Fixture $name fehlt"
            }.use { String(it.readAllBytes(), Charsets.UTF_8) }

        /** Der eingecheckte Hinweg `ddl/<name>/up.sql` eines Migrationspaars (SPEC-542 Anm. 10 Nr. 8). */
        fun hinweg(name: String): String =
            checkNotNull(PersistenzTestumgebung::class.java.getResourceAsStream("/ddl/$name/up.sql")) {
                "Migrationspaar $name fehlt"
            }.use { String(it.readAllBytes(), Charsets.UTF_8) }

        /** Der eingecheckte Rückweg `ddl/<name>/down.sql` eines Migrationspaars (SPEC-542 Anm. 10 Nr. 8). */
        fun rueckweg(name: String): String =
            checkNotNull(PersistenzTestumgebung::class.java.getResourceAsStream("/ddl/$name/down.sql")) {
                "Migrationspaar $name fehlt"
            }.use { String(it.readAllBytes(), Charsets.UTF_8) }

        private fun eigenschaft(name: String) =
            checkNotNull(System.getProperty(name)) { "Integrationslauf ohne $name — make integration-test" }
    }
}
