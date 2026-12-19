package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectProcessObjectCommands
import io.github.pt9912.openiam.blf.engine.ObjectProcessRelationCommands
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import java.lang.reflect.Proxy
import java.sql.Connection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Die Prozessbefehle, die der Prozesskern der Basiskomposition bindet, ohne Datenbankzugriff beim Bau. */
class ProzessBefehleKompositionTest {
    /**
     * Der Prozesskern kennt `CREATE_RELATION`, `DELETE_RELATION` und `REPLACE_RELATION` mit ihren Feldern und wählt
     * für sie den Modus des Rechtezählers über die Relationsbefehle: Bei einer Relationsart außerhalb der Form ist er
     * `SHARED`; für einen fremden Befehl nennen die Relationsbefehle keinen.
     *
     * @spec SPEC-401 Nr. 1 Relationsbefehle in der Referenzkomposition
     * @spec SPEC-386 Nr. 6 Sperrwahl eines Relationsbefehls im Prozessschritt
     */
    @Test
    fun `der Prozesskern bindet die Relationsbefehle mit ihrer Sperrwahl`() {
        val tenant = TenantId("prozess-befehle")
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }
        komposition().use { app ->
            val kernel = app.processes
            for (declaration in ObjectProcessRelationCommands.DECLARATIONS) {
                assertEquals(declaration, kernel.declarations.command(declaration.commandType), declaration.commandType)
            }
            val invalid = mapOf("relationTypeId" to TypedValue.Text("Ungültig!"))
            for (declaration in ObjectProcessRelationCommands.DECLARATIONS) {
                val mode = kernel.commandModes.mode(tx, tenant, declaration.commandType, invalid)
                assertEquals(CounterMode.SHARED, mode, declaration.commandType)
            }
            assertNull(kernel.commandModes.mode(tx, tenant, "ASSIGN_ROLE", invalid))
        }
    }

    /**
     * Der Prozesskern kennt `CREATE_OBJECT` und `UPDATE_OBJECT` mit ihren Feldern, die Deklarationen der Komposition
     * führen sie, und die Sperrwahl fragt nach den Relationsbefehlen die Objektbefehle: Bei einem Befehl außerhalb der
     * Form ist sie `SHARED`.
     *
     * @spec SPEC-401 Nr. 3 b)
     * @spec SPEC-386 Nr. 6 Sperrwahl eines Objektbefehls im Prozessschritt
     */
    @Test
    fun `der Prozesskern bindet die Objektbefehle mit ihrer Sperrwahl`() {
        val tenant = TenantId("prozess-objekte")
        val tx = object : Transaction {
            override val scope = TransactionScope.Tenant(tenant)
        }
        komposition().use { app ->
            val kernel = app.processes
            for (declaration in ObjectProcessObjectCommands.DECLARATIONS) {
                assertEquals(declaration, kernel.declarations.command(declaration.commandType), declaration.commandType)
                assertEquals(declaration, Basiskomposition.PROZESS_DEKLARATIONEN.command(declaration.commandType))
                val invalid = mapOf("typeId" to TypedValue.Text("Ungültig!"))
                val mode = kernel.commandModes.mode(tx, tenant, declaration.commandType, invalid)
                assertEquals(CounterMode.SHARED, mode, declaration.commandType)
            }
        }
    }

    private fun komposition() = Basiskomposition(
        connections = {
            Proxy.newProxyInstance(Connection::class.java.classLoader, arrayOf(Connection::class.java)) { _, method, _ ->
                if (method.name == "close") null else throw AssertionError("Unerwarteter JDBC-Aufruf: ${method.name}")
            } as Connection
        },
        secrets = SecretProvider { throw AssertionError("Der Bau liest kein Geheimnis") },
        targets = emptyList(),
        persistence = PersistenceSettings(connections = 1),
    )
}
