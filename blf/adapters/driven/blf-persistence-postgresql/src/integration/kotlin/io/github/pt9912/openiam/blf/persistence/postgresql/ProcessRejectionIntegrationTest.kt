package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.updateFixture
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

/** PostgreSQL speichert die Fortsetzung des Prozesses und verwirft den Schritt bei einem Schreibkonflikt. */
@ExtendWith(MitPersistenzUmgebung::class)
class ProcessRejectionIntegrationTest {
    private val tenant = ContractTenants.A
    private val scope = TransactionScope.Tenant(tenant)
    private val table = "blf_process_instance"
    private val id = RecordValue.Uuid(UUID(0, 1))
    private val causes = CauseSetCodec.write(fixtureOperationCauses)
    private val base = mapOf(
        "instance_id" to id, "package_id" to TypedValue.Text("p"), "definition_id" to TypedValue.Text("prozess"),
        "definition_version" to TypedValue.Text("1"), "package_digest" to TypedValue.Text("digest"),
        "trigger_event_id" to RecordValue.Uuid(UUID(0, 2)), "trigger_occurred_at" to RecordValue.DateTime(Instant.EPOCH),
        "trigger_object_version" to TypedValue.Integer(1), "subject_id" to RecordValue.Uuid(UUID(0, 3)),
        "causes" to TypedValue.Text(causes), "status" to TypedValue.Text("RUNNING"),
        "correlation_id" to TypedValue.Text("c"), "current_step" to TypedValue.Text("schreiben"),
        "results" to RecordValue.Json("[]"), "step_attempts" to TypedValue.Integer(0),
        "next_run_at" to RecordValue.DateTime(Instant.EPOCH), "lease_version" to TypedValue.Integer(1),
        "original_state" to RecordValue.Json("[]"), "branch_returns" to RecordValue.Json("[]"),
    )

    private fun store() = PostgresRecordStore(DdlFixtureQuellen.modulKopien("referenzschema"), listOf("blf-process"))
    private fun unit(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    /**
     * R11 und R15. Ein neuer Adapter an einer neuen Verbindung liest die gespeicherten Kennzeichen.
     * @spec SPEC-124 branchReturns und originalState
     * @spec SPEC-446 Nr. 3
     */
    @Test
    fun `Rückwechsel und ausgelassenes Feld überstehen die neue Verbindung`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val returns = RecordValue.Json(
            """[{"afterRejection":true,"branchId":"weg","fromTarget":"a","throughObjectVersion":2}]""",
        )
        val entries = RecordValue.Json(
            """[{"adoptedCauses":$causes,"attributeId":"name","causes":$causes,""" +
                """"commandId":"${id.value}:schreiben:0","omitted":true,"value":{"version":1},"version":2}]""",
        )
        val written = base + mapOf("branch_returns" to returns, "original_state" to entries)
        unit(url).execute(scope) { tx -> store().insert(tx, tenant, table, Record(written)) }
        val fields = unit(url).execute(scope) { tx ->
            store().get(tx, tenant, table, listOf(id), LockMode.NONE)
        }!!.fields
        assertEquals(returns, fields["branch_returns"])
        assertEquals(entries, fields["original_state"])
    }

    /**
     * R12. Zwischen freier Lesung und Änderung belegt eine zweite Transaktion die eindeutige Form.
     * Die erste Transaktion verliert ihre Schrittschreibung. Die Version des Objekts bleibt erhalten.
     * @spec SPEC-401 Nr. 4 k) (6) Fehler beim Schreiben
     * @spec SPEC-441 Nr. 4
     */
    @Test
    fun `die konkurrierende Belegung rollt den Schritt zurück`(umgebung: PersistenzTestumgebung) {
        val url = umgebung.datenbank(PersistenzTestumgebung.REFERENZSCHEMA)
        val records = store()
        val objects = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)
        val previous = ObjectInstance(tenant, UUID(0, 3), "contract_object", "", 1,
            mapOf("name" to TypedValue.Text("alt")))
        val form = EqualityForm("fixture", "D1.fixture.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")
        val value = PseudonymizedValue(form.form)
        val next = previous.copy(version = 2, properties = previous.properties + ("email" to value))
        val winner = next.copy(id = UUID(0, 4), version = 1)
        val forms = mapOf("email" to listOf(form))
        unit(url).execute(scope) { tx ->
            records.insert(tx, tenant, table, Record(base))
            objects.insertFixture(tx, tenant, previous)
        }
        val failure = assertThrows(StoreViolation::class.java) {
            unit(url).execute(scope) { tx ->
                assertTrue(objects.pageByValue(tx, tenant, previous.typeId, "email",
                    ValueMatch.FORM_TABLE, listOf(value), null, 2).isEmpty())
                unit(url).execute(scope) { other -> objects.insertFixture(other, tenant, winner, forms) }
                assertTrue(records.update(tx, tenant, table, listOf(id), Record(emptyMap()),
                    Record(mapOf("current_step" to TypedValue.Text("entzug")))))
                objects.updateFixture(tx, tenant, next, 1, forms)
            }
        }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
        unit(url).execute(scope) { tx ->
            assertEquals(previous, objects.find(tx, tenant, previous.typeId, previous.id, false))
            assertEquals(winner, objects.find(tx, tenant, winner.typeId, winner.id, false))
            assertEquals(listOf(previous), objects.versions(tx, tenant, previous.typeId, previous.id))
            val read = records.get(tx, tenant, table, listOf(id), LockMode.NONE)!!
            assertEquals(base["current_step"], read.fields["current_step"])
            assertEquals(base["original_state"], read.fields["original_state"])
        }
    }
}
