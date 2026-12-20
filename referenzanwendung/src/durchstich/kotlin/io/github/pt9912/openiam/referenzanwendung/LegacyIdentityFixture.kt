package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive

/** Die Bestandsfälle einer Durchstich-JVM teilen sich ihre unabhängige Ablage und die Verwahrung ihrer Testmandanten. */
internal object LegacyIdentityFixture {
    val keys = PgLookupKeys()
    val archive: PostgresArchive by lazy {
        val fixture = ArchivePostgresFixture()
        Runtime.getRuntime().addShutdownHook(Thread(fixture::close))
        fixture.archive()
    }

    fun provision(tenant: TenantId): TenantId = tenant.also(keys::register)
}
