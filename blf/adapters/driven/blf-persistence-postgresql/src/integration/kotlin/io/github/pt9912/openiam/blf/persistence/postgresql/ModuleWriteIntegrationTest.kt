package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MitPersistenzUmgebung::class)
class ModuleWriteIntegrationTest {
    /** @spec SPEC-386 Nr. 6 · K9 Rechte-Lesesicht sperrt die gelesene Mandantenzeile und verbietet Schreiben */
    @Test
    fun `der Lesestand erlaubt die gemeinsame Sperre und weist das Schreiben vor dem JDBC-Aufruf ab`(
        umgebung: PersistenzTestumgebung,
    ) {
        val url = umgebung.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val snapshot = PostgresUnitOfWork.rightsSnapshot { DriverManager.getConnection(url) }
        val tenants = PostgresTenantRegistry()
        val tenant = ContractTenants.A
        snapshot.execute(TransactionScope.Tenant(tenant)) { tx ->
            val current = checkNotNull(tenants.find(tx, tenant, LockMode.SHARED))
            assertThrows<IllegalStateException> { tenants.update(tx, current, current.version) }
            assertEquals(current, tenants.find(tx, tenant, LockMode.SHARED))
        }
    }
}
