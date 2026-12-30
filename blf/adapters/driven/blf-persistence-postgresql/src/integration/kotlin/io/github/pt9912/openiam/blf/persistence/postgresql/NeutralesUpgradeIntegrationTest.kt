package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.REFERENZSCHEMA
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.UPGRADE_VORHER
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Neutrale Upgrades (SPEC-542 Anm. 10 Nr. 8): Auf einer Kopie des DDL-Fixtures `upgrade-vorher` mit Bestand im
 * früheren Modulschema installiert jeder Fall den Hinweg `up.sql` eines Migrationspaars, der Fall des Startschlüssels
 * die Hinwege der drei Prozesspaare in Folge und den Nachschritt des Adapters. Danach liest der
 * Satzspeicher mit dem Schema des Moduls den Bestand unverändert, und die neuen Tabellen nehmen Sätze an. Die Fälle der
 * Folgeanlage und des Nachschritts der Folgeschlüssel laufen auf einer Kopie des DDL-Fixtures `referenzschema`.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class NeutralesUpgradeIntegrationTest {
    private lateinit var umgebung: PersistenzTestumgebung
    private val tenant = ContractTenants.A
    private val scope = TransactionScope.Tenant(tenant)
    private val vorher = DdlFixtureQuellen.modulKopien("upgrade-vorher")
    private val nachher = DdlFixtureQuellen.modulKopien("referenzschema")
    /**
     * @spec SPEC-352 Nr. 7 d)
     * @spec SPEC-446 Nr. 5
     */
    @Test
    fun `Nachrüstung der Abweisungen hat den Fälligkeitsindex der Neuinstallation`() {
        val table = "blf_installation_issuer_rejection"
        val url = umgebung.datenbank(UPGRADE_VORHER)
        upgrade(url, "pseudonym-state-upgrade", "pseudonymization-run-upgrade", "reidentification-grant-upgrade")
        upgrade(url, "issuer-rejection-upgrade")
        assertEquals(0L, count(url, table))
        val catalog = katalog(url, listOf(table))
        assertEquals(katalog(umgebung.datenbank(REFERENZSCHEMA), listOf(table)), catalog)
        assertEquals(1, catalog.count { "blf_installation_issuer_rejection_due" in it && "(summary_due_at)" in it })
    }


    /**
     * @spec SPEC-411 Nr. 10 e) · Tabelle für den Abschaltzustand
     * @spec SPEC-446 Nr. 5 · Schlüssel der Installation
     */
    @Test
    fun `Nachrüstung der Ablage hat die leere Zustandstabelle der Neuinstallation`() {
        val table = "blf_installation_archive_state"
        val url = umgebung.datenbank(UPGRADE_VORHER)
        upgrade(url, "archive-state-upgrade")
        assertEquals(0L, count(url, table))
        assertEquals(katalog(umgebung.datenbank(REFERENZSCHEMA), listOf(table)), katalog(url, listOf(table)))
    }

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        this.umgebung = umgebung
    }

    @Test
    fun `Upgrade des Zugriffs erhält eine unbefristete Zuweisung mit bisheriger Version`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val assignment = UUID.randomUUID()
        val row = Record(mapOf(
            "assignment_id" to text(assignment), "identity_id" to text(UUID.randomUUID()),
            "role_id" to text(UUID.randomUUID()), "valid_from" to text(Instant.parse("2099-12-11T00:00:00.123456789Z")),
            "state" to text("ACTIVE"), "origin_kind" to text("DIRECT"), "origin_causes" to text("{}"),
            "live_key" to text("legacy"), "version" to TypedValue.Integer(7),
        ))
        val alt = PostgresRecordStore(vorher, listOf("access-read-upgrade-before"))
        val former = unit.execute(scope) { tx ->
            alt.insert(tx, tenant, ASSIGNMENT, row)
            checkNotNull(alt.get(tx, tenant, ASSIGNMENT, listOf(text(assignment)), LockMode.NONE))
        }
        upgrade(url, "access-read-upgrade")
        val current = PostgresRecordStore(nachher, listOf("open-iam-access"))
        val upgraded = unit.execute(scope) { tx ->
            checkNotNull(current.get(tx, tenant, ASSIGNMENT, listOf(text(assignment)), LockMode.NONE))
        }
        assertNull(upgraded.fields["valid_to"])
        assertEquals(former.fields, upgraded.fields - "valid_to")
        assertEquals(0L, count(url, "iam_access_grant"))
    }

    @Test
    fun `Upgrade der Identität ergänzt Revisionssätze und bewahrt Objekt und Lebenslauf`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val id = UUID.randomUUID()
        val objects = PostgresRegisteredObjectStore(DdlFixtureQuellen.registryStoreTypes)
        val existing = ObjectInstance(tenant, id, "contract_object", "", 1, mapOf("name" to text("Altbestand")))
        val key = listOf(text(id))
        val lifecycle = Record(mapOf(
            "identity_id" to key.single(), "kind" to text("PERSON"), "state" to text("ACTIVE"),
            "ever_active" to TypedValue.Bool(true), "since" to text(Instant.EPOCH), "version" to TypedValue.Integer(1),
        ))
        val alt = PostgresRecordStore(vorher, listOf("identity-revision-upgrade-before"))
        val former = unit.execute(scope) { tx ->
            objects.insertFixture(tx, tenant, existing)
            alt.insert(tx, tenant, LIFECYCLE, lifecycle)
            checkNotNull(alt.get(tx, tenant, LIFECYCLE, key, LockMode.NONE))
        }
        upgrade(url, "identity-revision-upgrade")
        val current = PostgresRecordStore(nachher, listOf("open-iam-identity"))
        val revision = Record(mapOf("identity_id" to RecordValue.Uuid(id), "revision" to TypedValue.Integer(1)))
        unit.execute(scope) { tx ->
            assertEquals(existing, objects.find(tx, tenant, "contract_object", id, false))
            assertEquals(former, current.get(tx, tenant, LIFECYCLE, key, LockMode.NONE))
            current.insert(tx, tenant, REVISION, revision)
        }
        unit.execute(scope) { tx ->
            val read = current.get(tx, tenant, REVISION, listOf(RecordValue.Uuid(id)), LockMode.NONE)
            assertEquals(TypedValue.Integer(1), read?.fields?.get("revision"))
        }
    }

    @Test
    fun `Upgrade des Pseudonymstands erhält die Bindungszeile und ergänzt einen leeren Schlüsselstand`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val key = text("stored")
        val claim = Record(mapOf("claim_key" to key, "holder" to text(tenant.value)))
        val alt = PostgresRecordStore(vorher, listOf("pseudonym-state-upgrade-before"))
        unit.execute(TransactionScope.Installation) { tx -> alt.insert(tx, null, CLAIM, claim) }
        upgrade(url, "pseudonym-state-upgrade")
        val current = PostgresRecordStore(nachher, listOf("blf-security"))
        unit.execute(TransactionScope.Installation) { tx ->
            assertEquals(claim, current.get(tx, null, CLAIM, listOf(key), LockMode.NONE))
        }
        assertEquals(0L, count(url, "blf_pseudonym_key"))
        assertEquals(0L, count(url, SEAL))
        val seal = Record(
            mapOf("state_key" to text("seal"), "key_id" to text("k1"), "valid_from" to text(Instant.EPOCH)),
        )
        unit.execute(scope) { tx -> current.insert(tx, tenant, SEAL, seal) }
        unit.execute(scope) { tx ->
            assertEquals(seal, current.get(tx, tenant, SEAL, listOf(text("seal")), LockMode.NONE))
        }
    }

    /**
     * Schlüsselstand und Siegelzeile bleiben bei der Nachrüstung der Lauftabelle und der Freigabetabelle erhalten.
     * Der Hinweg `rekey-count-upgrade` lässt beide bestehenden Laufarten ohne Zähler, der Katalog der vier Tabellen
     * gleicht dem der Neuinstallation.
     *
     * @spec SPEC-239 Nr. 7 b) · Spalte für die Zahl geöffneter Objekte
     *
     * @spec SPEC-441 Nr. 6 · Freigaben erhalten eine eigene Tabelle je Mandantenschlüssel.
     * @spec SPEC-241 Nr. 2
     */
    @Test
    fun `Upgrade der Lauftabelle erhält Schlüsselstand und Siegelzeile und ergibt den Katalog der Neuinstallation`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        upgrade(url, "pseudonym-state-upgrade")
        val key = Record(mapOf(
            "key_id" to text("k1"), "purpose" to text("VAULT"), "activated_at" to text(Instant.EPOCH),
            "revoked_at" to text(Instant.EPOCH.plusSeconds(1)), "version" to TypedValue.Integer(2),
        ))
        val seal = Record(
            mapOf("state_key" to text("seal"), "key_id" to text("k1"), "valid_from" to text(Instant.EPOCH)),
        )
        val alt = PostgresRecordStore(vorher, listOf("pseudonymization-run-upgrade-before"))
        val former = unit.execute(scope) { tx ->
            alt.insert(tx, tenant, KEY, key)
            alt.insert(tx, tenant, SEAL, seal)
            alt.get(tx, tenant, KEY, listOf(text("k1")), LockMode.NONE) to
                alt.get(tx, tenant, SEAL, listOf(text("seal")), LockMode.NONE)
        }
        assertEquals("k1", (former.first?.fields?.get("key_id") as? TypedValue.Text)?.value)
        upgrade(url, "pseudonymization-run-upgrade")
        assertEquals(0L, count(url, RUN))
        upgrade(url, "reidentification-grant-upgrade")
        assertEquals(0L, count(url, GRANT))
        upgrade(url, "issuer-rejection-upgrade")
        val previous = PostgresRecordStore(vorher, listOf("rekey-count-upgrade-before"))
        val runs = mapOf("REKEY_VAULT" to "seal_key_id", "PURGE_KEY_FORMS" to "destroyed_key_id")
            .map { (kind, column) -> UUID.randomUUID() to lauf(kind) + (column to text("k1")) }
        unit.execute(scope) { tx ->
            for ((id, fields) in runs) {
                previous.insert(tx, tenant, RUN, Record(fields + ("run_id" to RecordValue.Uuid(id))))
            }
        }
        upgrade(url, "rekey-count-upgrade")
        val tables = listOf(KEY, SEAL, RUN, GRANT)
        assertEquals(katalog(umgebung.datenbank(REFERENZSCHEMA), tables), katalog(url, tables))
        val current = PostgresRecordStore(nachher, listOf("blf-security"))
        unit.execute(scope) { tx ->
            assertEquals(former.first, current.get(tx, tenant, KEY, listOf(text("k1")), LockMode.NONE))
            assertEquals(former.second, current.get(tx, tenant, SEAL, listOf(text("seal")), LockMode.NONE))
            for ((id, fields) in runs) {
                val stored = current.get(tx, tenant, RUN, listOf(RecordValue.Uuid(id)), LockMode.NONE)
                val read = checkNotNull(stored).fields
                assertEquals(fields, read.filterValues { it != null } - "run_id")
                for (column in listOf("total", "unreadable", "cursor", "opened_count")) assertNull(read[column], column)
            }
        }
        freigaben(unit, current)
    }

    private fun freigaben(unit: PostgresUnitOfWork, current: PostgresRecordStore) {
        val id = RecordValue.Uuid(UUID.randomUUID())
        val grant = Record(mapOf(
            "grant_id" to id, "object_id" to RecordValue.Uuid(UUID.randomUUID()), "attribute_ids" to text("[\"contact\"]"),
            "purpose" to text("SECURITY_INCIDENT"), "requested_by" to text("{}"), "type_id" to text("person"),
            "requested_at" to RecordValue.DateTime(Instant.EPOCH), "status" to text("REQUESTED"),
            "expires_at" to RecordValue.DateTime(Instant.EPOCH.plusSeconds(60)),
        ))
        for (owner in listOf(tenant, ContractTenants.B)) {
            unit.execute(TransactionScope.Tenant(owner)) { tx -> current.insert(tx, owner, GRANT, grant) }
        }

        unit.execute(scope) { tx ->
            assertEquals(5, current.eraseTenant(tx, tenant, 10))
            assertNull(current.get(tx, tenant, GRANT, listOf(id), LockMode.NONE))
        }
        unit.execute(TransactionScope.Tenant(ContractTenants.B)) { tx ->
            val saved = current.get(tx, ContractTenants.B, GRANT, listOf(id), LockMode.NONE)
            assertEquals(grant.fields, checkNotNull(saved).fields.filterValues { it != null })
        }
    }

    /**
     * Eine Bestandsinstanz aus dem Schema vor den Wartezeiten erhält über die vier Prozess-Hinwege und den
     * Nachschritt des Adapters ihren gewöhnlichen Startschlüssel in der Textform des Kerns, ohne Ereignisversion,
     * Urheber, Belegfelder und Zahl der Durchläufe ohne Versuch.
     * Danach nimmt die Tabelle eine Folgeanlage mit derselben Triggerkennung an und weist dieselbe Folgeanlage und
     * denselben gewöhnlichen Schlüssel ein zweites Mal ab.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Upgrade des Startschlüssels bindet den Bestand und lässt beide Anlagearten nebeneinander zu`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        val trigger = UUID.randomUUID()
        val definition = "def\"\\\u0001\u00e4"
        val row = altinstanz(definition, trigger)
        val alt = PostgresRecordStore(vorher, listOf("process-waiting-upgrade-before"))
        unit.execute(scope) { tx -> alt.insert(tx, tenant, PROCESS, row) }
        upgrade(
            url, "process-waiting-upgrade", "process-start-key-upgrade", "process-original-state-upgrade",
            "process-step-deferrals-upgrade", nachschritt = PROCESS_START_KEY,
        )
        val current = PostgresRecordStore(nachher, listOf("blf-process"))
        val key = listOf(checkNotNull(row.fields["instance_id"]))
        val upgraded = checkNotNull(unit.execute(scope) { tx -> current.get(tx, tenant, PROCESS, key, LockMode.NONE) })
        val ordinary = CanonicalJson.write(listOf("ordinary", definition, trigger.toString()))
        assertEquals(text(ordinary), upgraded.fields["start_key"])
        assertEquals(row.fields, upgraded.fields.filterKeys { it in row.fields })
        for (column in listOf("trigger_object_version", "trigger_causes", "path_changes", "branch_returns",
            "follow_up_of", "awaited", "wait_until", "step_deferrals") + BELEGFELDER) {
            assertNull(upgraded.fields[column], column)
        }
        val followUp = Record(row.fields + mapOf(
            "instance_id" to RecordValue.Uuid(UUID.randomUUID()),
            "start_key" to text(CanonicalJson.write(listOf("followUp", UUID(0, 7).toString(), trigger.toString()))),
        ))
        unit.execute(scope) { tx -> current.insert(tx, tenant, PROCESS, followUp) }
        for (again in listOf(followUp, Record(row.fields + ("start_key" to text(ordinary))))) {
            val repeated = Record(again.fields + ("instance_id" to RecordValue.Uuid(UUID.randomUUID())))
            val violation = assertThrows(RecordViolation::class.java) {
                unit.execute(scope) { tx -> current.insert(tx, tenant, PROCESS, repeated) }
            }
            assertEquals("blf_process_instance_start", violation.constraint)
        }
        assertEquals(2L, count(url, PROCESS))
    }

    /**
     * Eine Bestandsinstanz mit Startschlüssel behält über den Hinweg `process-original-state-upgrade` jeden Wert und
     * beginnt an `original_state`, `own_writes`, `start_revision` und `block_waits` mit SQL-NULL. Danach nimmt sie
     * nacheinander Einträge und Zahlen, leere Listen und 0 und wieder keinen Wert an und liest jeden Stand, wie er
     * geschrieben ist; ein `update` einer anderen Spalte lässt die vier stehen.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Upgrade der Belegfelder beginnt ohne Wert und unterscheidet Fehlen, Leere und Wert`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        upgrade(url, "process-waiting-upgrade", "process-start-key-upgrade", nachschritt = PROCESS_START_KEY)
        val trigger = UUID.randomUUID()
        val row = Record(altinstanz("d", trigger).fields + mapOf(
            "start_key" to text(CanonicalJson.write(listOf("ordinary", "d", trigger.toString()))),
            "trigger_object_version" to TypedValue.Integer(3), "path_changes" to TypedValue.Integer(1),
        ))
        val key = listOf(checkNotNull(row.fields["instance_id"]))
        val alt = PostgresRecordStore(vorher, listOf("process-original-state-upgrade-before"))
        unit.execute(scope) { tx -> alt.insert(tx, tenant, PROCESS, row) }

        upgrade(url, "process-original-state-upgrade")

        val current = PostgresRecordStore(vorher, listOf("process-step-deferrals-upgrade-before"))
        fun stored() =
            checkNotNull(unit.execute(scope) { tx -> current.get(tx, tenant, PROCESS, key, LockMode.NONE) }).fields
        fun written(changed: Map<String, RecordValue?>) = assertEquals(true, unit.execute(scope) { tx ->
            current.update(tx, tenant, PROCESS, key, Record(emptyMap()), Record(changed))
        })
        assertEquals(row.fields, stored().filterValues { it != null })

        val entry = mapOf(
            "original_state" to RecordValue.Json(
                """[{"attributeId":"name","causes":{"actors":[],"origins":["INSTALLATION"]},"commandId":"b",""" +
                    """"version":4}]""",
            ),
            "own_writes" to RecordValue.Json(
                """[{"revision":7,"site":{"attributeId":"name","objectId":"${UUID(0, 1)}"}}]""",
            ),
            "start_revision" to TypedValue.Integer(6), "block_waits" to TypedValue.Integer(2),
        )
        val empty = mapOf(
            "original_state" to RecordValue.Json("[]"), "own_writes" to RecordValue.Json("[]"),
            "start_revision" to TypedValue.Integer(0), "block_waits" to TypedValue.Integer(0),
        )
        for (belegfelder in listOf(entry, empty)) {
            written(belegfelder)
            assertEquals(row.fields + belegfelder, stored().filterValues { it != null })
        }
        written(mapOf("current_step" to text("t")))
        assertEquals(row.fields + empty + ("current_step" to text("t")), stored().filterValues { it != null })
        written(BELEGFELDER.associateWith { null })
        assertEquals(row.fields + ("current_step" to text("t")), stored().filterValues { it != null })
    }

    /**
     * Eine Bestandsinstanz mit Belegfeldern behält über den Hinweg `process-step-deferrals-upgrade` jeden Wert und
     * beginnt an `step_deferrals` mit SQL-NULL. Danach nimmt die Spalte 0 und eine Zahl an, am Bestand wie an einer
     * neuen Zeile.
     *
     * @spec SPEC-454 Nr. 11
     * @spec SPEC-124
     */
    @Test
    fun `Upgrade der Durchläufe ohne Versuch beginnt ohne Wert und nimmt danach Zahlen an`() {
        val url = umgebung.datenbank(UPGRADE_VORHER)
        val unit = unit(url)
        upgrade(url, "process-waiting-upgrade", "process-start-key-upgrade", nachschritt = PROCESS_START_KEY)
        upgrade(url, "process-original-state-upgrade")
        fun row(definition: String) = UUID.randomUUID().let { trigger ->
            Record(altinstanz(definition, trigger).fields + mapOf(
                "start_key" to text(CanonicalJson.write(listOf("ordinary", definition, trigger.toString()))),
                "start_revision" to TypedValue.Integer(6), "block_waits" to TypedValue.Integer(0),
            ))
        }
        val held = row("bestand")
        val alt = PostgresRecordStore(vorher, listOf("process-step-deferrals-upgrade-before"))
        unit.execute(scope) { tx -> alt.insert(tx, tenant, PROCESS, held) }

        upgrade(url, "process-step-deferrals-upgrade")

        val current = PostgresRecordStore(nachher, listOf("blf-process"))
        fun key(record: Record) = listOf(checkNotNull(record.fields["instance_id"]))
        fun stored(record: Record) = checkNotNull(
            unit.execute(scope) { tx -> current.get(tx, tenant, PROCESS, key(record), LockMode.NONE) },
        ).fields.filterValues { it != null }
        assertEquals(held.fields, stored(held))
        val fresh = Record(row("neu").fields + ("step_deferrals" to TypedValue.Integer(0)))
        unit.execute(scope) { tx -> current.insert(tx, tenant, PROCESS, fresh) }
        assertEquals(fresh.fields, stored(fresh))
        for (record in listOf(held, fresh)) {
            val counted = mapOf("step_deferrals" to TypedValue.Integer(12))
            assertEquals(true, unit.execute(scope) { tx ->
                current.update(tx, tenant, PROCESS, key(record), Record(emptyMap()), Record(counted))
            })
            assertEquals(record.fields + counted, stored(record))
        }
    }

    /**
     * Die Folgeanlage ist je Mandant, Elterninstanz und Ereignis eindeutig: Dieselbe Folgeanlage aus einem zweiten
     * Schritt (gleiche Elterninstanz, gleiches Ereignis, anderer Schritt in `follow_up_of`) scheitert am eindeutigen
     * Index über `(tenant_id, start_key)`; die Anlage zu einem anderen Ereignis derselben Elterninstanz gelingt.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Folgeanlage aus einem zweiten Schritt scheitert, zu einem anderen Ereignis gelingt sie`() {
        val url = umgebung.datenbank(REFERENZSCHEMA)
        val unit = unit(url)
        val parent = UUID.randomUUID()
        val event = UUID.randomUUID()
        unit.execute(scope) { tx ->
            prozess.insert(tx, tenant, PROCESS,
                folgezeile(UUID.randomUUID(), parent, event, "first", folgeschluessel(parent, event)))
        }
        val violation = assertThrows(RecordViolation::class.java) {
            unit.execute(scope) { tx ->
                prozess.insert(tx, tenant, PROCESS,
                    folgezeile(UUID.randomUUID(), parent, event, "second", folgeschluessel(parent, event)))
            }
        }
        assertEquals("blf_process_instance_start", violation.constraint)
        val other = UUID.randomUUID()
        unit.execute(scope) { tx ->
            prozess.insert(tx, tenant, PROCESS,
                folgezeile(UUID.randomUUID(), parent, other, "second", folgeschluessel(parent, other)))
        }
        assertEquals(2L, count(url, PROCESS))
    }

    /**
     * Der Nachschritt `postgresql-process-follow-up-key.sql` bindet je eine Folgezeile in `RUNNING`, `COMPLETED` und
     * `FAILED` an ihren Folgeschlüssel aus `follow_up_of.instanceId` und `trigger_event_id`, Kennung und Status
     * bleiben. Der Text gleicht buchstabengenau dem aus `CanonicalJson` (SPEC-446 Nr. 3 j)); danach scheitert die
     * Einfügung einer Folgeanlage mit diesem Schlüssel am eindeutigen Index. Eine gewöhnliche Zeile bleibt unberührt,
     * ebenso je eine Zeile, deren `follow_up_of` keine `instanceId` oder sie als JSON-`null` trägt (eine Form, die der
     * Kern nicht schreibt).
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Nachschritt bindet Folgezeilen jedes Status an ihren Folgeschluessel`() {
        val url = umgebung.datenbank(REFERENZSCHEMA)
        val unit = unit(url)
        val rows = listOf("RUNNING", "COMPLETED", "FAILED").map { status ->
            val parent = UUID.randomUUID()
            folgezeile(UUID.randomUUID(), parent, UUID.randomUUID(), "s", altschluessel(parent, "s"), status)
        }
        val ordinaryKey = CanonicalJson.write(listOf("ordinary", "d", UUID.randomUUID().toString()))
        val ordinary = Record(folgezeile(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "s", ordinaryKey)
            .fields + ("follow_up_of" to null))
        val ohneElter = listOf("""{"stepId":"s"}""", """{"instanceId":null,"stepId":"s"}""").map { herkunft ->
            Record(folgezeile(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "s", "alt-$herkunft").fields +
                ("follow_up_of" to RecordValue.Json(herkunft)))
        }
        unit.execute(scope) { tx ->
            (rows + ordinary + ohneElter).forEach { prozess.insert(tx, tenant, PROCESS, it) }
        }
        val before = stand(url)

        upgrade(url, nachschritt = PROCESS_FOLLOW_UP_KEY)

        val expected = before + rows.associate { row ->
            val id = (row.fields.getValue("instance_id") as RecordValue.Uuid).value
            id to (folgeschluessel(elter(row), ausloeser(row)) to before.getValue(id).second)
        }
        assertEquals(expected, stand(url))
        for (row in rows) {
            val repeated = folgezeile(UUID.randomUUID(), elter(row), ausloeser(row), "t",
                folgeschluessel(elter(row), ausloeser(row)))
            val violation = assertThrows(RecordViolation::class.java) {
                unit.execute(scope) { tx -> prozess.insert(tx, tenant, PROCESS, repeated) }
            }
            assertEquals("blf_process_instance_start", violation.constraint)
        }
    }

    /**
     * Ergeben zwei bzw. drei Folgezeilen denselben Folgeschlüssel, erhält ihn die mit der kleinsten `instance_id` als
     * vorzeichenlose Folge der 16 Bytes (bei drei Zeilen `7f…` vor `80…` und `ff…`, die vorzeichenbehaftet kleiner
     * wären). Die übrigen behalten Schlüssel, Kennung und Status, keine Zeile entfällt. Ein zweiter Lauf ändert nichts.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Nachschritt vergibt einen Folgeschluessel an die kleinste Kennung, ein zweiter Lauf aendert nichts`() {
        val url = umgebung.datenbank(REFERENZSCHEMA)
        val unit = unit(url)
        val zwei = listOf("80000000-0000-0000-0000-000000000001", "00000000-0000-0000-0000-000000000002")
        val drei = listOf("ffffffff-0000-0000-0000-000000000003", "80000000-0000-0000-0000-000000000003",
            "7fffffff-0000-0000-0000-000000000003")
        val gruppen = listOf(zwei, drei).map { ids ->
            val parent = UUID.randomUUID()
            val event = UUID.randomUUID()
            ids.mapIndexed { index, id ->
                folgezeile(UUID.fromString(id), parent, event, "s$index", altschluessel(parent, "s$index"), "RUNNING")
            }
        }
        unit.execute(scope) { tx -> gruppen.flatten().forEach { prozess.insert(tx, tenant, PROCESS, it) } }
        val before = stand(url)

        upgrade(url, nachschritt = PROCESS_FOLLOW_UP_KEY)

        val winners = mapOf(UUID.fromString(zwei[1]) to gruppen[0][1], UUID.fromString(drei[2]) to gruppen[1][2])
        val expected = before + winners.mapValues { (id, row) ->
            folgeschluessel(elter(row), ausloeser(row)) to before.getValue(id).second
        }
        assertEquals(expected, stand(url))
        upgrade(url, nachschritt = PROCESS_FOLLOW_UP_KEY)
        assertEquals(expected, stand(url))
    }

    /**
     * Trägt schon eine Zeile den Folgeschlüssel, etwa vom Kern angelegt, vergibt ihn der Nachschritt an keine weitere,
     * auch nicht an eine Bestandszeile mit kleinerer Kennung; beide laufen mit ihrem Schlüssel weiter.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Nachschritt vergibt einen belegten Folgeschluessel nicht`() {
        val url = umgebung.datenbank(REFERENZSCHEMA)
        val unit = unit(url)
        val parent = UUID.randomUUID()
        val event = UUID.randomUUID()
        val held = folgezeile(UUID.fromString("ffffffff-0000-0000-0000-000000000004"), parent, event, "s",
            folgeschluessel(parent, event))
        val legacy = folgezeile(UUID.fromString("00000000-0000-0000-0000-000000000004"), parent, event, "s",
            altschluessel(parent, "s"))
        unit.execute(scope) { tx -> listOf(held, legacy).forEach { prozess.insert(tx, tenant, PROCESS, it) } }
        val before = stand(url)

        upgrade(url, nachschritt = PROCESS_FOLLOW_UP_KEY)

        assertEquals(before, stand(url))
    }

    /**
     * Die Regel gilt je Mandant. In den Mandanten A und B ergeben Zeilen mit gleicher Elterninstanz und gleichem
     * Ereignis denselben Folgeschlüssel. Ohne Träger erhält ihn in jedem Mandanten seine Zeile; trägt ihn in A schon
     * eine Zeile, behält die Bestandszeile in A ihren alten Schlüssel, die in B erhält ihn.
     *
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Nachschritt vergibt den Folgeschluessel je Mandant`() {
        val url = umgebung.datenbank(REFERENZSCHEMA)
        val unit = unit(url)
        val other = ContractTenants.B
        val (frei, belegt) = List(2) { UUID.randomUUID() to UUID.randomUUID() }
        val freiA = folgezeile(UUID.randomUUID(), frei.first, frei.second, "s", altschluessel(frei.first, "s"))
        val freiB = folgezeile(UUID.randomUUID(), frei.first, frei.second, "s", altschluessel(frei.first, "s"))
        val traegerA = folgezeile(UUID.randomUUID(), belegt.first, belegt.second, "s",
            folgeschluessel(belegt.first, belegt.second))
        val altA = folgezeile(UUID.randomUUID(), belegt.first, belegt.second, "s", altschluessel(belegt.first, "s"))
        val altB = folgezeile(UUID.randomUUID(), belegt.first, belegt.second, "s", altschluessel(belegt.first, "s"))
        unit.execute(scope) { tx -> listOf(freiA, traegerA, altA).forEach { prozess.insert(tx, tenant, PROCESS, it) } }
        unit.execute(TransactionScope.Tenant(other)) { tx ->
            listOf(freiB, altB).forEach { prozess.insert(tx, other, PROCESS, it) }
        }
        val before = stand(url)

        upgrade(url, nachschritt = PROCESS_FOLLOW_UP_KEY)

        val gebunden = listOf(freiA, freiB, altB).associate { row ->
            val id = (row.fields.getValue("instance_id") as RecordValue.Uuid).value
            id to (folgeschluessel(elter(row), ausloeser(row)) to before.getValue(id).second)
        }
        assertEquals(before + gebunden, stand(url))
    }

    private val prozess by lazy { PostgresRecordStore(nachher, listOf("blf-process")) }

    /** Eine Folgezeile mit Herkunft `(parent, step)`, Auslöser [trigger] und [startKey] im Status [status]. */
    private fun folgezeile(
        id: UUID, parent: UUID, trigger: UUID, step: String, startKey: String, status: String = "RUNNING",
    ) = Record(mapOf(
        "instance_id" to RecordValue.Uuid(id), "package_id" to text("p"), "definition_id" to text("d"),
        "definition_version" to text("1"), "package_digest" to text("d"),
        "trigger_event_id" to RecordValue.Uuid(trigger), "trigger_occurred_at" to RecordValue.DateTime(Instant.EPOCH),
        "causes" to text("{}"), "status" to text(status),
        "correlation_id" to text("c"), "current_step" to text("s"), "results" to RecordValue.Json("[]"),
        "step_attempts" to TypedValue.Integer(0), "next_run_at" to RecordValue.DateTime(Instant.EPOCH),
        "lease_version" to TypedValue.Integer(0), "start_key" to text(startKey),
        "follow_up_of" to RecordValue.Json(
            CanonicalJson.write(mapOf("instanceId" to parent.toString(), "stepId" to step)),
        ),
    ))

    private fun folgeschluessel(parent: UUID, trigger: UUID) =
        CanonicalJson.write(listOf("followUp", parent.toString(), trigger.toString()))

    private fun altschluessel(parent: UUID, step: String) =
        CanonicalJson.write(listOf("followUp", parent.toString(), step))

    private fun elter(row: Record): UUID {
        val herkunft = (row.fields.getValue("follow_up_of") as RecordValue.Json).value
        return UUID.fromString(checkNotNull(Regex("\"instanceId\":\"([^\"]+)\"").find(herkunft)).groupValues[1])
    }

    private fun ausloeser(row: Record) = (row.fields.getValue("trigger_event_id") as RecordValue.Uuid).value

    /** `start_key` und `status` je `instance_id` der Prozesstabelle, wie PostgreSQL sie hält. */
    private fun stand(url: String): Map<UUID, Pair<String?, String>> = DriverManager.getConnection(url).use { db ->
        db.createStatement().use { statement ->
            statement.executeQuery("SELECT instance_id, start_key, status FROM $PROCESS").use { rows ->
                buildMap {
                    while (rows.next()) {
                        put(UUID.fromString(rows.getString(1)), rows.getString(2) to rows.getString(3))
                    }
                }
            }
        }
    }

    /** Installiert die Hinwege `ddl/<name>/up.sql` in Folge und danach [nachschritt] in einer Transaktion. */
    private fun upgrade(url: String, vararg names: String, nachschritt: String? = null) {
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.createStatement().use { statement ->
                for (name in names) statement.execute(PersistenzTestumgebung.hinweg(name))
                nachschritt?.let { statement.execute(checkNotNull(javaClass.getResource(it)).readText()) }
            }
            connection.commit()
        }
    }

    /** Eine laufende Instanz in den Spalten des Schemas vor den Wartezeiten. */
    private fun altinstanz(definition: String, trigger: UUID) = Record(mapOf(
        "instance_id" to RecordValue.Uuid(UUID.randomUUID()), "package_id" to text("p"),
        "definition_id" to text(definition), "definition_version" to text("1"), "package_digest" to text("d"),
        "trigger_event_id" to RecordValue.Uuid(trigger),
        "trigger_occurred_at" to RecordValue.DateTime(Instant.EPOCH),
        "causes" to text("{}"), "status" to text("RUNNING"), "correlation_id" to text("c"),
        "current_step" to text("s"), "results" to RecordValue.Json("[]"), "step_attempts" to TypedValue.Integer(0),
        "next_run_at" to RecordValue.DateTime(Instant.EPOCH), "lease_version" to TypedValue.Integer(0),
    ))

    /** Ein Lauf in `PENDING` mit den Pflichtspalten von `blf_pseudonymization_run` außer `run_id`. */
    private fun lauf(kind: String): Map<String, RecordValue> = mapOf(
        "kind" to text(kind), "type_id" to text("person"), "attribute_id" to text("mail"), "status" to text("PENDING"),
        "processed" to TypedValue.Integer(0), "started_at" to RecordValue.DateTime(Instant.EPOCH),
        "causes" to text("{}"), "attempts" to TypedValue.Integer(0),
        "next_run_at" to RecordValue.DateTime(Instant.EPOCH), "lease_version" to TypedValue.Integer(0),
    )

    /** Spalten mit Typ, Pflicht und Vorgabe, Constraints und Indizes von [tables], geordnet. */
    private fun katalog(url: String, tables: List<String>): List<String> = DriverManager.getConnection(url).use {
        val names = tables.joinToString(",") { name -> "'$name'::regclass" }
        it.createStatement().use { statement ->
            statement.executeQuery("""
                SELECT concat_ws('|', attrelid::regclass, attname, format_type(atttypid, atttypmod), attnotnull,
                        pg_get_expr(adbin, adrelid)) AS line
                    FROM pg_attribute LEFT JOIN pg_attrdef ON adrelid = attrelid AND adnum = attnum
                    WHERE attrelid IN ($names) AND attnum > 0 AND NOT attisdropped
                UNION ALL SELECT concat_ws('|', conrelid::regclass, conname, pg_get_constraintdef(oid))
                    FROM pg_constraint WHERE conrelid IN ($names)
                UNION ALL SELECT pg_get_indexdef(indexrelid) FROM pg_index WHERE indrelid IN ($names)
                ORDER BY line
            """.trimIndent()).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun count(url: String, table: String): Long = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT count(*) FROM $table").use { rows -> rows.next(); rows.getLong(1) }
        }
    }

    private fun unit(url: String) = PostgresUnitOfWork { DriverManager.getConnection(url) }

    private fun text(value: Any) = TypedValue.Text(value.toString())

    private companion object {
        const val ASSIGNMENT = "iam_role_assignment"
        const val LIFECYCLE = "iam_identity_lifecycle"
        const val REVISION = "iam_assignment_revision"
        const val CLAIM = "blf_installation_binding_claim"
        const val SEAL = "blf_pseudonym_seal_state"
        const val KEY = "blf_pseudonym_key"
        const val GRANT = "blf_reidentification_grant"
        const val RUN = "blf_pseudonymization_run"
        const val PROCESS = "blf_process_instance"
        val BELEGFELDER = listOf("original_state", "own_writes", "start_revision", "block_waits")
        const val PROCESS_START_KEY = "/META-INF/open-iam/postgresql-process-start-key.sql"
        const val PROCESS_FOLLOW_UP_KEY = "/META-INF/open-iam/postgresql-process-follow-up-key.sql"
    }
}
