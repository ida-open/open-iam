package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.sql.SQLException
import java.util.UUID

class PostgresRegisteredObjectStoreTest {
    private val tenant = TenantId("rot")
    private val other = TenantId("blau")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val installation = ProbeTransaction(TransactionScope.Installation)
    private val id = UUID(0, 7)
    private val after = UUID(0, 4)
    private val instance = ObjectInstance(
        tenant, id, PERSON, "schema", 5,
        mapOf("name" to TypedValue.Text("Nia"), "secret" to PseudonymizedValue("D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"), "slug" to TypedValue.Text("LIVE")),
    )
    private val access = RegisteredAccessProbe()
    private val sql = access.sql
    private val snapshots = listOf(
        SchemaSnapshot(
            PERSON, "schema",
            listOf(
                PropertyDefinition("alias", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("name", DataType.TEXT, unique = true),
                PropertyDefinition(
                    "secret", DataType.TEXT, unique = true, pseudonymization = Pseudonymization.DETERMINISTIC,
                ),
                PropertyDefinition("slug", DataType.ENUM, enumValues = listOf("LIVE", "STOPPED"), unique = true),
            ),
            emptyList(),
        ),
        SchemaSnapshot(SERVICE, "schema", emptyList(), emptyList()),
    )
    private val store = PostgresRegisteredObjectStore(snapshots) { _, _ -> access }

    /**
     * @spec SPEC-441 Nr. 2 g) · falscher Geltungsraum und fremder Objektmandant erreichen keinen Speicherauftrag
     */
    @Test
    fun rejectsForeignScopesBeforeAnyStatement() {
        val unopened = PostgresRegisteredObjectStore(snapshots) { _, _ -> error("Fremder Aufruf hat den Zugang geöffnet") }
        val foreign = instance.copy(tenantId = other)
        val mismatches = listOf<() -> Unit>(
            { unopened.typeOf(tx, other, id) },
            { unopened.find(tx, other, PERSON, id, true) },
            { unopened.versions(tx, other, PERSON, id) },
            { unopened.page(tx, other, PERSON, after, 3) },
            { unopened.pageByValue(tx, other, PERSON, "name", ValueMatch.COLUMN, listOf(TypedValue.Text("Nia")), after, 3) },
            { unopened.insertFixture(tx, other, foreign, emptyMap()) },
            { unopened.insertFixture(tx, tenant, foreign, emptyMap()) },
            { unopened.insertFixture(installation, tenant, foreign, emptyMap()) },
            { unopened.updateFixture(tx, other, foreign, 4, emptyMap()) },
            { unopened.updateFixture(tx, tenant, foreign, 4, emptyMap()) },
            { unopened.updateFixture(installation, tenant, foreign, 4, emptyMap()) },
            { unopened.delete(tx, other, PERSON, id, 4) },
            { unopened.removeForms(tx, other, PERSON, "secret", "key", 3) },
            { unopened.eraseTenant(tx, other, 3) },
            { unopened.valueEqualityForms(tx, other, PERSON, id, "secret", CURRENT_FORM) },
            { unopened.valueEqualityForms(tx, other, PERSON, id, "name", CURRENT_FORM) },
        )
        val messages = mismatches.map { assertThrows<ScopeViolation> { it() }.message }.toSet()
        assertEquals(setOf("der Mandant passt nicht zum Geltungsraum"), messages)
    }

    /** @spec SPEC-441 Nr. 4 g) (2) · gültige Speicherform und Zuordnung vor jedem Speicherzugriff */
    @Test
    fun rejectsOrdinaryInputMismatchesBeforeAccess() {
        val unopened = PostgresRegisteredObjectStore(snapshots) { _, _ -> error("Fehlerhafte Eingabe erreichte den Speicher") }
        val named = mapOf("name" to instance.properties["name"])
        val origin = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val origins = mapOf("name" to origin)
        assertThrows<IllegalArgumentException> { unopened.update(tx, tenant, instance, 4, emptyMap(), named, emptyMap()) }
        assertThrows<IllegalArgumentException> {
            unopened.update(tx, tenant, instance, 4, emptyMap(), named, origins + ("slug" to origin))
        }
        assertThrows<IllegalArgumentException> {
            unopened.update(tx, tenant, instance, 4, emptyMap(), mapOf("name" to TypedValue.Text("anderer Wert")), origins)
        }
        val unformed = PseudonymizedValue("D1.fixture.ungespeicherteForm")
        val image = instance.copy(properties = instance.properties + ("secret" to unformed))
        assertThrows<IllegalArgumentException> {
            unopened.update(tx, tenant, image, 4, emptyMap(), mapOf("secret" to unformed), mapOf("secret" to origin))
        }
    }

    /**
     * @spec SPEC-300 Nr. 4 c), Nr. 5 und Nr. 6 · Typabfrage bindet ihren Mandanten, ein fremder Treffer fehlt
     */
    @Test
    fun findsTheRegisteredTypeOnlyWithinTheSelectedTenant() {
        expectInventory()
        sql.expectQuery(TYPE_PERSON, key(tenant), namedRows(mapOf("found" to 1L)))
        sql.expectQuery(TYPE_SERVICE, key(tenant), namedRows())
        assertEquals(PERSON, store.typeOf(tx, tenant, id))

        expectInventory()
        sql.expectQuery(TYPE_PERSON, key(other), namedRows())
        sql.expectQuery(TYPE_SERVICE, key(other), namedRows())
        assertNull(store.typeOf(installation, other, id))
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 b) · gewählter Lesemodus steuert die Objektzeilensperre
     * @spec SPEC-300 Nr. 5 · der Objektabruf bindet den Mandanten
     */
    @Test
    fun findsTheObjectWithAndWithoutTheRequestedLock() {
        val found = namedRows(
            mapOf(
                "id" to id, "schema_version" to "schema", "version" to 5L, "a_alias" to null,
                "a_name" to "\"Nia\"", "a_secret" to "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", "a_slug" to "LIVE",
            ),
        )
        sql.expectQuery(FIND + " FOR UPDATE", key(tenant), found)
        assertEquals(instance, store.find(tx, tenant, PERSON, id, true))

        sql.expectQuery(FIND, key(tenant), namedRows(
            mapOf(
                "id" to id, "schema_version" to "schema", "version" to 5L, "a_alias" to null,
                "a_name" to "\"Nia\"", "a_secret" to "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", "a_slug" to "LIVE",
            ),
        ))
        assertEquals(instance, store.find(installation, tenant, PERSON, id, false))

        sql.expectQuery(FIND, key(other), namedRows())
        assertNull(store.find(installation, other, PERSON, id, false))
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 e) (2) · frühere und aktuelle Versionen in Reihenfolge, leere Historie für fremde Kennung
     * @spec SPEC-256 Nr. 2 · die Historie erhält den Pseudonymwert
     */
    @Test
    fun includesTheCurrentVersionInItsOwnOrderedHistory() {
        sql.expectQuery(VERSIONS, key(tenant), namedRows(
            mapOf("id" to id, "schema_version" to "vorher", "version" to 4L, "state" to """{"name":"Ada"}"""),
            mapOf("id" to id, "schema_version" to "schema", "version" to 5L, "state" to HISTORY_STATE),
        ))
        assertEquals(
            listOf(instance.copy(schemaVersion = "vorher", version = 4, properties = mapOf("name" to TypedValue.Text("Ada"))),
                instance),
            store.versions(tx, tenant, PERSON, id),
        )
        sql.expectQuery(VERSIONS, key(other), namedRows())
        assertEquals(emptyList<ObjectInstance>(), store.versions(installation, other, PERSON, id))
        sql.assertComplete()
    }

    /** @spec SPEC-441 Nr. 4 e) (1) · Seite bindet die strikte Grenze und gibt IDs mit Versionen aus */
    @Test
    fun boundsAndOrdersPagesEvenWhenTheCursorIsAbsentFromTheSelection() {
        val first = UUID(0, 1)
        val later = UUID(0, 5)
        sql.expectQuery(PAGE + " ORDER BY o.id LIMIT ?", listOf(tenant.value, 1), namedRows(entry(first, 3)))
        assertEquals(listOf(ObjectEntry(first, 3)), store.page(tx, tenant, PERSON, null, 1))

        sql.expectQuery(PAGE + PAGE_AFTER, listOf(tenant.value, after, 2), namedRows(entry(later, 4), entry(id, 5)))
        assertEquals(listOf(ObjectEntry(later, 4), ObjectEntry(id, 5)), store.page(tx, tenant, PERSON, after, 2))

        sql.expectQuery(PAGE + PAGE_AFTER, listOf(other.value, after, 2), namedRows())
        assertEquals(emptyList<ObjectEntry>(), store.page(installation, other, PERSON, after, 2))
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 a) (3) und e) (1) · Spaltenvergleich bindet den Fachwert vor der Seitengrenze
     * @spec SPEC-256 Nr. 4 · eindeutiger Textindex vergleicht den vollständigen Wert im Mandanten
     */
    @Test
    fun selectsTheCompleteIndexedTextAndAnOrdinaryColumnBeforeLimit() {
        val name = TypedValue.Text("Nia\u0000West")
        val key = RecordJsonParameter("""["rot",{"textParts":["Nia","West"]}]""")
        val indexed = " AND o.tenant_id IS NOT NULL AND o.a_name IS NOT NULL AND " +
            "(JSON_ARRAY(o.tenant_id, o.a_name NULL ON NULL RETURNING jsonb) = ?)"
        sql.expectQuery(PAGE + indexed + PAGE_AFTER, listOf(tenant.value, key, after, 2), namedRows(entry(id, 5)))
        assertEquals(listOf(ObjectEntry(id, 5)), store.pageByValue(
            tx, tenant, PERSON, "name", ValueMatch.COLUMN, listOf(name, TypedValue.Bool(true)), after, 2,
        ))

        sql.expectQuery(PAGE + " AND o.a_slug IN (?, ?) ORDER BY o.id LIMIT ?",
            listOf(tenant.value, "LIVE", "STOPPED", 1), namedRows(entry(id, 5)))
        assertEquals(listOf(ObjectEntry(id, 5)), store.pageByValue(
            tx, tenant, PERSON, "slug", ValueMatch.COLUMN,
            listOf(TypedValue.Text("LIVE"), TypedValue.Text("STOPPED"), TypedValue.Text("LIVE")), null, 1,
        ))
        assertEquals(emptyList<ObjectEntry>(), store.pageByValue(
            tx, tenant, PERSON, "name", ValueMatch.COLUMN, listOf(TypedValue.Bool(true)), null, 1,
        ))
        sql.assertComplete()
    }

    /**
     * Ein unbestimmter Wert ist überall ein Programmfehler; `COLUMN` nimmt bei einem Attribut mit `TOKENIZED` allein
     * eine Form, sonst keine. Die Ausnahme steht vor jeder Anweisung, auch wenn ein passender Wert vor dem unpassenden
     * steht. Ein Attribut, das der Typ nicht führt, zählt als eines ohne `TOKENIZED`; ein zulässiger Wert trifft dort
     * nichts.
     *
     * @spec SPEC-441 Nr. 4 a) (3)
     */
    @Test
    fun rejectsSearchValuesThatDoNotFitTheAttributeBeforeAnyStatement() {
        val form = PseudonymizedValue("T1." + "A".repeat(43))
        val text = TypedValue.Text("Nia")
        val tokens = PostgresRegisteredObjectStore(listOf(SchemaSnapshot("token", "schema", listOf(
            PropertyDefinition("name", DataType.TEXT),
            PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
        ), emptyList()))) { _, _ -> access }
        val unfit = listOf(
            Triple("token", ValueMatch.COLUMN, listOf(text)),
            Triple("token", ValueMatch.COLUMN, listOf(UndeterminedValue)),
            Triple("token", ValueMatch.COLUMN, listOf(form, text)),
            Triple("name", ValueMatch.COLUMN, listOf(form)),
            Triple("name", ValueMatch.COLUMN, listOf(UndeterminedValue)),
            Triple("name", ValueMatch.COLUMN, listOf(text, form)),
            Triple("name", ValueMatch.FORM_TABLE, listOf(UndeterminedValue)),
            Triple("unbekannt", ValueMatch.COLUMN, listOf(UndeterminedValue)),
            Triple("unbekannt", ValueMatch.COLUMN, listOf(form)),
            Triple("unbekannt", ValueMatch.FORM_TABLE, listOf(UndeterminedValue)),
        )
        for ((attribute, match, values) in unfit) {
            val failure = assertThrows<RuntimeException>("$attribute $match $values") {
                tokens.pageByValue(tx, tenant, "token", attribute, match, values, null, 3)
            }
            assertEquals(IllegalArgumentException::class.java, failure.javaClass)
        }
        assertEquals(emptyList<ObjectEntry>(),
            tokens.pageByValue(tx, tenant, "token", "unbekannt", ValueMatch.COLUMN, listOf(text), null, 3))
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 a) (3) · Formvergleich bindet Mandant, Objekt und nur die gewählte Attributtabelle
     * @spec SPEC-256 Nr. 9 d) · mehrere Formen liefern dasselbe Objekt einmal
     */
    @Test
    fun selectsFormTextFromTheChosenAttributeBeforePaging() {
        val match = " AND EXISTS (SELECT 1 FROM $FORMS_SECRET f WHERE f.tenant_id = o.tenant_id AND f.id = o.id " +
            "AND f.form IN (?, ?))"
        sql.expectQuery(PAGE + match + PAGE_AFTER, listOf(tenant.value, "erste", "zweite", after, 3),
            namedRows(entry(id, 5)))
        assertEquals(listOf(ObjectEntry(id, 5)), store.pageByValue(
            tx, tenant, PERSON, "secret", ValueMatch.FORM_TABLE,
            listOf(PseudonymizedValue("erste"), TypedValue.Text("zweite"), TypedValue.Bool(true)), after, 3,
        ))
        assertEquals(emptyList<ObjectEntry>(), store.pageByValue(
            tx, tenant, PERSON, "secret", ValueMatch.FORM_TABLE, listOf(TypedValue.Bool(false)), null, 3,
        ))
        assertEquals(emptyList<ObjectEntry>(), store.pageByValue(
            tx, tenant, PERSON, "slug", ValueMatch.FORM_TABLE, listOf(TypedValue.Text("LIVE")), null, 3,
        ))
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 a) und f) (2) · Anlage schreibt Objekt und Historie und markiert die neue Version
     * @spec SPEC-256 Nr. 2 · die Bindung führt nur die Pseudonymform
     */
    @Test
    fun insertsTheObjectAndItsHistoryOnTheSameAccess() {
        sql.expectUpdate(INSERT, key(tenant) + listOf("schema", 5L) + values(), 1)
        expectHistory()
        sql.expectUpdate("DELETE FROM $FORMS_SECRET WHERE tenant_id = ? AND id = ?", key(tenant), 0)
        sql.expectUpdate("INSERT INTO $FORMS_SECRET (tenant_id, id, key_id, form) VALUES (?, ?, ?, ?)",
            key(tenant) + listOf("key-aktuell", CURRENT_FORM), 1)
        sql.expectUpdate(VALUE_INSERT, key(tenant) + listOf(CURRENT_FORM, "key-aktuell", CURRENT_FORM), 1)
        val origin = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val causes = (instance.properties.keys + "\$id").associateWith { origin }
        store.insert(tx, tenant, instance, mapOf("secret" to listOf(EqualityForm("key-aktuell", "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"))), causes)
        assertEquals(listOf(written()), access.written)
        assertEquals(listOf(instance to causes), access.initialized)
        sql.assertComplete()
    }

    /**
     * Die Anweisung an die Formtabelle der Werte lässt eine vorhandene Zeile stehen; dass sie unverändert bleibt,
     * halten die Integrationsfälle.
     *
     * @spec SPEC-441 Nr. 4 a), b) und f) (2) · passende Version ersetzt nur die genannten Formensätze
     * @spec SPEC-256 Nr. 9 e) · jede genannte Form steht zusätzlich unter der Form des Objektzustands
     */
    @Test
    fun updatesTheMatchingVersionAndReplacesTheNamedFormsOnly() {
        expectLocked()
        sql.expectUpdate(UPDATE, updateParameters(4), 1)
        expectHistory()
        sql.expectUpdate("DELETE FROM $FORMS_SECRET WHERE tenant_id = ? AND id = ?", key(tenant), 2)
        val formInsert = "INSERT INTO $FORMS_SECRET (tenant_id, id, key_id, form) VALUES (?, ?, ?, ?)"
        sql.expectUpdate(formInsert, key(tenant) + listOf("key-aktuell", "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"), 1)
        sql.expectUpdate(formInsert, key(tenant) + listOf("key-frueher", "D1.key-frueher.BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBE"), 1)
        sql.expectUpdate(VALUE_INSERT, key(tenant) + listOf(CURRENT_FORM, "key-aktuell", CURRENT_FORM), 0)
        sql.expectUpdate(VALUE_INSERT, key(tenant) + listOf(CURRENT_FORM, "key-frueher", FORMER_FORM), 1)
        assertTrue(store.updateFixture(tx, tenant, instance, 4, mapOf("secret" to listOf(
            EqualityForm("key-aktuell", "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"), EqualityForm("key-frueher", "D1.key-frueher.BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBE"),
        ))))
        assertEquals(listOf(written()), access.written)
        sql.assertComplete()
    }

    @Test
    fun writesAndReadsTheUndeterminedValueInRegisteredObjectHistory() {
        val snapshot = SchemaSnapshot(
            "scored", "schema",
            listOf(
                PropertyDefinition("note", DataType.TEXT),
                PropertyDefinition("score", DataType.INTEGER, calculated = true),
            ),
            emptyList(),
        )
        val registered = PostgresRegisteredObjectStore(listOf(snapshot)) { _, _ -> access }
        val uncomputed = instance.copy(typeId = "scored", properties = mapOf("score" to UndeterminedValue))
        val header = key(tenant) + listOf("schema", 5L)
        val state = """{"score":{"undetermined":true}}"""
        sql.expectUpdate(
            "INSERT INTO obj_scored (tenant_id, id, schema_version, version, a_note, a_score, " +
                "undetermined_attributes) VALUES (?, ?, ?, ?, ?, ?, ?)",
            header + listOf(null, null, RecordJsonParameter("""["score"]""")),
            1,
        )
        sql.expectUpdate(
            "INSERT INTO obj_scored_history (tenant_id, id, schema_version, version, state) VALUES (?, ?, ?, ?, ?)",
            header + RecordJsonParameter(state),
            1,
        )

        registered.insertFixture(tx, tenant, uncomputed, emptyMap())
        assertEquals(listOf(WrittenObjectVersion(tenant, "scored", id, 5)), access.written)

        sql.expectQuery(
            "SELECT * FROM obj_scored_history WHERE tenant_id = ? AND id = ? ORDER BY version", key(tenant),
            namedRows(mapOf("id" to id, "schema_version" to "schema", "version" to 5L, "state" to state)),
        )
        assertEquals(listOf(uncomputed), registered.versions(tx, tenant, "scored", id))
        sql.assertComplete()
    }

    /** @spec SPEC-441 Nr. 4 a) (1) · eine genannte leere Liste entfernt die Formen, ein fehlender Schlüssel erhält sie */
    @Test
    fun clearsAnExplicitlyEmptyFormListAndLeavesUnmentionedFormsAlone() {
        expectLocked()
        sql.expectUpdate(UPDATE, updateParameters(4), 1)
        expectHistory()
        sql.expectUpdate("DELETE FROM $FORMS_ALIAS WHERE tenant_id = ? AND id = ?", key(tenant), 2)
        assertTrue(store.updateFixture(tx, tenant, instance, 4, mapOf("alias" to emptyList())))
        sql.assertComplete()
    }

    /**
     * Formen ohne Form im Objektzustand und Formen an einem Attribut ohne Formtabelle öffnen den Speicher nicht.
     *
     * @spec SPEC-441 Nr. 4 a) (1) · beide sind ein Programmfehler vor jedem Zugriff auf die Datenhaltung
     */
    @Test
    fun rejectsFormsWithoutAStoredValueBeforeAnyStatement() {
        val unopened = PostgresRegisteredObjectStore(snapshots) { _, _ -> error("Fehlerhafte Eingabe erreichte den Speicher") }
        val forms = listOf(EqualityForm("key-aktuell", CURRENT_FORM))
        for (attribute in listOf("alias", "name", "unbekannt")) {
            val given = mapOf(attribute to forms)
            assertThrows<IllegalArgumentException>(attribute) { unopened.insertFixture(tx, tenant, instance, given) }
            assertThrows<IllegalArgumentException>(attribute) { unopened.updateFixture(tx, tenant, instance, 4, given) }
        }
    }

    /** @spec SPEC-441 Nr. 4 b) und f) (2) · abweichende Version erzeugt weder Änderung noch neue Herkunftsversion */
    @Test
    fun leavesFormsAndHistoryAloneAfterARejectedUpdate() {
        for (expected in listOf(3L, 6L)) {
            expectLocked()
            assertFalse(store.updateFixture(tx, tenant, instance, expected, mapOf("secret" to emptyList())))
        }
        assertTrue(access.written.isEmpty())
        sql.assertComplete()
    }

    /** @spec SPEC-441 Nr. 4 c) · gewöhnliche und textgebundene Eindeutigkeit melden betroffene Eigenschaften */
    @Test
    fun mapsTheMatchingUniqueConstraintWithoutReturningStoredValues() {
        sql.expectWriteError(INSERT, key(tenant) + listOf("schema", 5L) + values(),
            PostgresRecordStoreTest.ServerFailure("23505", UNIQUE_SLUG, null))
        val ordinary = assertThrows<StoreViolation> { store.insertFixture(tx, tenant, instance, emptyMap()) }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, ordinary.code)
        assertEquals(PERSON, ordinary.typeId)
        assertEquals("slug", ordinary.attributeId)
        assertEquals("UNIQUENESS_VIOLATED", ordinary.message)

        expectLocked()
        sql.expectWriteError(UPDATE, updateParameters(4),
            PostgresRecordStoreTest.ServerFailure("23P01", UNIQUE_NAME, null))
        val exclusion = assertThrows<StoreViolation> { store.updateFixture(tx, tenant, instance, 4, emptyMap()) }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, exclusion.code)
        assertEquals(PERSON, exclusion.typeId)
        assertEquals("name", exclusion.attributeId)
        assertEquals("UNIQUENESS_VIOLATED", exclusion.message)
        assertTrue(access.written.isEmpty())
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 c) · eine verletzte Eindeutigkeit in der Formtabelle nennt ihr Attribut
     * @spec SPEC-256 Nr. 9 a) · der eindeutige Formindex gehört zum deklarierten Attribut
     */
    @Test
    fun reportsTheUniqueFormAtItsOwningProperty() {
        expectLocked()
        sql.expectUpdate(UPDATE, updateParameters(4), 1)
        expectHistory()
        sql.expectUpdate("DELETE FROM $FORMS_SECRET WHERE tenant_id = ? AND id = ?", key(tenant), 0)
        val formInsert = "INSERT INTO $FORMS_SECRET (tenant_id, id, key_id, form) VALUES (?, ?, ?, ?)"
        sql.expectWriteError(formInsert, key(tenant) + listOf("key-aktuell", "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"),
            PostgresRecordStoreTest.ServerFailure("23505", UNIQUE_FORM, null))
        val failure = assertThrows<StoreViolation> {
            store.updateFixture(tx, tenant, instance, 4, mapOf("secret" to listOf(EqualityForm("key-aktuell", "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"))))
        }
        assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
        assertEquals("secret", failure.attributeId)
        assertTrue(access.written.isEmpty())
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 a) und b) · Löschung braucht erwartete Version und entfernt Objekt, Formen und Historie
     */
    @Test
    fun deletesOnlyWhenTheExpectedVersionLocksTheObject() {
        for (expected in listOf(3L, 6L)) {
            sql.expectQuery(DELETE_LOCK, key(tenant) + expected, namedRows())
            assertFalse(store.delete(tx, tenant, PERSON, id, expected))
        }
        assertTrue(access.removedStands.isEmpty())

        sql.expectQuery(DELETE_LOCK, key(tenant) + 5L, namedRows(mapOf("found" to 1L)))
        expectErasure(PERSON, id)
        assertTrue(store.delete(tx, tenant, PERSON, id, 5))
        assertEquals(listOf(tenant to id), access.removedStands)
        assertEquals(listOf(Triple(tenant, PERSON, id)), access.removedCauses)
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 c) · Löschung meldet das bestehende Referenzhindernis
     * @spec SPEC-256 Nr. 3 · beide PostgreSQL-Fremdschlüsselfehler führen zur selben fachlichen Meldung
     */
    @Test
    fun mapsBothReferenceFailuresBeforeDeletingFurtherObjectState() {
        for (state in listOf("23001", "23503")) {
            sql.expectQuery(DELETE_LOCK, key(tenant) + 5L, namedRows(mapOf("found" to 1L)))
            expectDeleteForms(id)
            sql.expectWriteError("DELETE FROM obj_person WHERE tenant_id = ? AND id = ?", key(tenant),
                SQLException("Fremde Kennung im Serverdetail", state))
            val failure = assertThrows<StoreViolation> { store.delete(tx, tenant, PERSON, id, 5) }
            assertEquals(StoreViolationCode.OBJECT_REFERENCED, failure.code)
            assertEquals(PERSON, failure.typeId)
            assertEquals("OBJECT_REFERENCED", failure.message)
        }
        assertTrue(access.removedStands.isEmpty())
        sql.assertComplete()
    }

    /**
     * Ein Schreibfehler, der weder Eindeutigkeit noch Verweis meldet, geht als dieselbe `SQLException` weiter; das
     * Löschen hält davor an und entfernt weder Berechnungsstände noch Historie.
     */
    @Test
    fun passesOtherWriteFailuresThroughUnchanged() {
        val insertFailure = SQLException("Serialisierung", "40001")
        sql.expectWriteError(INSERT, key(tenant) + listOf("schema", 5L) + values(), insertFailure)
        assertSame(insertFailure, assertThrows<SQLException> { store.insertFixture(tx, tenant, instance, emptyMap()) })

        val deleteFailure = SQLException("Serialisierung", "40001")
        sql.expectQuery(DELETE_LOCK, key(tenant) + 5L, namedRows(mapOf("found" to 1L)))
        expectDeleteForms(id)
        sql.expectWriteError("DELETE FROM obj_person WHERE tenant_id = ? AND id = ?", key(tenant), deleteFailure)
        assertSame(deleteFailure, assertThrows<SQLException> { store.delete(tx, tenant, PERSON, id, 5) })

        assertTrue(access.written.isEmpty())
        assertTrue(access.removedStands.isEmpty())
        sql.assertComplete()
    }

    /**
     * @spec SPEC-441 Nr. 4 d) (1) · Mandantenbereinigung zählt Objekte und reicht das Restlimit über zwei Typen weiter
     * @spec SPEC-300 Nr. 5 · Auswahl und Löschanweisungen sind an denselben Mandanten gebunden
     */
    @Test
    fun erasesAtMostTheRemainingNumberOfWholeObjectsAcrossRegisteredTypes() {
        val second = UUID(0, 8)
        val third = UUID(0, 9)
        sql.expectQuery(ERASE_PERSON, listOf(tenant.value, 3), namedRows(mapOf("id" to id)))
        expectErasure(PERSON, id)
        sql.expectQuery(ERASE_SERVICE, listOf(tenant.value, 2), namedRows(mapOf("id" to second), mapOf("id" to third)))
        expectErasure(SERVICE, second)
        expectErasure(SERVICE, third)
        assertEquals(3, store.eraseTenant(tx, tenant, 3))
        assertEquals(listOf(tenant to id, tenant to second, tenant to third), access.removedStands)
        assertEquals(listOf(Triple(tenant, PERSON, id), Triple(tenant, SERVICE, second),
            Triple(tenant, SERVICE, third)), access.removedCauses)

        sql.expectQuery(ERASE_PERSON, listOf(other.value, 3), namedRows())
        sql.expectQuery(ERASE_SERVICE, listOf(other.value, 3), namedRows())
        assertEquals(0, store.eraseTenant(installation, other, 3))

        sql.expectQuery(ERASE_PERSON, listOf(tenant.value, 1), namedRows(mapOf("id" to id)))
        expectErasure(PERSON, id)
        assertEquals(1, store.eraseTenant(tx, tenant, 1))
        sql.assertComplete()
    }

    /**
     * Ist `limit` nicht ausgeschöpft, gilt der Rest für die Formen je Wert; ist es ausgeschöpft, bleibt deren Tabelle
     * unberührt.
     *
     * @spec SPEC-441 Nr. 4 d) · Löschen von Formen bindet Mandant, Schlüssel und Maximalzahl und zählt beide Ablagen
     */
    @Test
    fun boundsFormRemovalToTheRequestedAttributeAndKey() {
        val remove = """
            WITH batch AS MATERIALIZED (
                SELECT tenant_id, id, key_id FROM $FORMS_SECRET WHERE tenant_id = ? AND key_id = ?
                ORDER BY id LIMIT ? FOR UPDATE
            ) DELETE FROM $FORMS_SECRET WHERE (tenant_id, id, key_id) IN (SELECT tenant_id, id, key_id FROM batch)
        """.trimIndent()
        val removeValues = """
            WITH batch AS MATERIALIZED (
                SELECT tenant_id, id, value_form, key_id FROM $VALUES_SECRET WHERE tenant_id = ? AND key_id = ?
                ORDER BY id, value_form LIMIT ? FOR UPDATE
            ) DELETE FROM $VALUES_SECRET WHERE (tenant_id, id, value_form, key_id) IN (SELECT tenant_id, id, value_form, key_id FROM batch)
        """.trimIndent()
        sql.expectUpdate(remove, listOf(tenant.value, "key-alt", 3), 1)
        sql.expectUpdate(removeValues, listOf(tenant.value, "key-alt", 2), 2)
        assertEquals(3, store.removeForms(tx, tenant, PERSON, "secret", "key-alt", 3))
        sql.expectUpdate(remove, listOf(tenant.value, "key-alt", 2), 2)
        assertEquals(2, store.removeForms(tx, tenant, PERSON, "secret", "key-alt", 2))
        sql.expectUpdate(remove, listOf(tenant.value, "key-alt", 2), 0)
        sql.expectUpdate(removeValues, listOf(tenant.value, "key-alt", 2), 0)
        assertEquals(0, store.removeForms(tx, tenant, PERSON, "secret", "key-alt", 2))
        assertEquals(0, store.removeForms(tx, tenant, PERSON, "name", "key-alt", 2))
        sql.assertComplete()
    }

    /**
     * Objekt und Formen liest eine Anweisung, gebunden an Mandant, Objekt und Ablageform: keine Zeile heißt kein
     * Objekt, eine Zeile ohne Form nichts abgelegt. Ein Attribut ohne Formtabelle fragt allein nach dem Objekt.
     *
     * @spec SPEC-388 Nr. 7 b) · Formen unter der genannten Form aufsteigend nach `keyId`, leere Liste und `null`
     */
    @Test
    fun readsTheFormsStoredUnderTheNamedFormOrTellsTheMissingObject() {
        val read = "SELECT f.key_id, f.form FROM obj_person o LEFT JOIN $VALUES_SECRET f " +
            "ON f.tenant_id = o.tenant_id AND f.id = o.id AND f.value_form = ? " +
            "WHERE o.tenant_id = ? AND o.id = ? ORDER BY f.key_id COLLATE \"C\""
        val parameters = listOf(FORMER_FORM) + key(tenant)
        fun row(keyId: String?, form: String?) = mapOf("key_id" to keyId, "form" to form)
        fun stored(attribute: String) = store.valueEqualityForms(tx, tenant, PERSON, id, attribute, FORMER_FORM)
        sql.expectQuery(read, parameters, namedRows(row("key-aktuell", CURRENT_FORM), row("key-frueher", FORMER_FORM)))
        assertEquals(
            listOf(EqualityForm("key-aktuell", CURRENT_FORM), EqualityForm("key-frueher", FORMER_FORM)),
            stored("secret"),
        )
        sql.expectQuery(read, parameters, namedRows(row(null, null)))
        assertEquals(emptyList<EqualityForm>(), stored("secret"))
        sql.expectQuery(read, parameters, namedRows())
        assertNull(stored("secret"))
        for (attribute in listOf("name", "unbekannt")) {
            sql.expectQuery(TYPE_PERSON, key(tenant), namedRows(mapOf("found" to 1L)))
            assertEquals(emptyList<EqualityForm>(), stored(attribute))
            sql.expectQuery(TYPE_PERSON, key(tenant), namedRows())
            assertNull(stored(attribute))
        }
        sql.assertComplete()
    }

    private fun expectHistory() {
        sql.expectUpdate(HISTORY_INSERT,
            key(tenant) + listOf("schema", 5L, RecordJsonParameter(HISTORY_STATE)), 1)
    }

    private fun expectErasure(type: String, objectId: UUID) {
        if (type == PERSON) expectDeleteForms(objectId)
        sql.expectUpdate("DELETE FROM obj_$type WHERE tenant_id = ? AND id = ?", key(tenant, objectId), 1)
        sql.expectUpdate("DELETE FROM obj_${type}_history WHERE tenant_id = ? AND id = ?", key(tenant, objectId), 1)
    }

    private fun expectDeleteForms(objectId: UUID) {
        for (table in listOf(FORMS_ALIAS, VALUES_ALIAS, FORMS_SECRET, VALUES_SECRET)) {
            sql.expectUpdate("DELETE FROM $table WHERE tenant_id = ? AND id = ?", key(tenant, objectId), 1)
        }
    }

    private fun expectLocked() {
        sql.expectQuery("$FIND FOR UPDATE", key(tenant), namedRows(mapOf(
            "id" to id, "schema_version" to "schema", "version" to 4L, "a_alias" to null,
            "a_name" to "\"Nia\"", "a_secret" to "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", "a_slug" to "LIVE",
        )))
    }

    private fun written() = WrittenObjectVersion(tenant, PERSON, id, 5)

    private fun expectInventory() {
        val inventory = PostgresReplayInventory.fromSnapshots(snapshots)
        sql.expectQuery(ReplayCatalogReader.READ_INVENTORY, emptyList(),
            namedRows(mapOf("manifest" to inventory.manifest, "digest" to inventory.digest)))
    }

    private fun key(owner: TenantId, objectId: UUID = id): List<Any> = listOf(owner.value, objectId)

    private fun entry(objectId: UUID, version: Long): Map<String, Any?> = mapOf("id" to objectId, "version" to version)

    private fun values(): List<Any?> = listOf(null, RecordJsonParameter("\"Nia\""), "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", "LIVE")

    private fun updateParameters(expected: Long): List<Any?> =
        listOf("schema", 5L) + values() + key(tenant) + expected

    private class RegisteredAccessProbe : RegisteredObjectAccess {
        override val sql = RecordSqlProbe()
        val written = mutableListOf<WrittenObjectVersion>()
        val removedStands = mutableListOf<Pair<TenantId, UUID>>()
        val removedCauses = mutableListOf<Triple<TenantId, String, UUID>>()
        val initialized = mutableListOf<Pair<ObjectInstance, StandCauses>>()
        val united = mutableListOf<Pair<ObjectInstance, StandCauses>>()

        override fun trackWrittenVersion(instance: ObjectInstance) {
            written += WrittenObjectVersion(instance.tenantId, instance.typeId, instance.id, instance.version)
        }

        override fun removeRecalculationStands(tenantId: TenantId, id: UUID) {
            removedStands += tenantId to id
        }

        override fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses) {
            united += instance to causes
        }

        override fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses) {
            initialized += instance to causes
        }

        override fun removeStandCauses(tenantId: TenantId, typeId: String, id: UUID) {
            removedCauses += Triple(tenantId, typeId, id)
        }
    }

    private companion object {
        const val PERSON = "person"
        const val SERVICE = "service"
        const val TYPE_PERSON = "SELECT 1 FROM obj_person WHERE tenant_id = ? AND id = ?"
        const val TYPE_SERVICE = "SELECT 1 FROM obj_service WHERE tenant_id = ? AND id = ?"
        const val FIND = "SELECT * FROM obj_person WHERE tenant_id = ? AND id = ?"
        const val VERSIONS = "SELECT * FROM obj_person_history WHERE tenant_id = ? AND id = ? ORDER BY version"
        const val PAGE = "SELECT o.id, o.version FROM obj_person o WHERE o.tenant_id = ?"
        const val PAGE_AFTER = " AND o.id > ? ORDER BY o.id LIMIT ?"
        const val INSERT = "INSERT INTO obj_person (tenant_id, id, schema_version, version, a_alias, a_name, a_secret, " +
            "a_slug) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        const val UPDATE = "UPDATE obj_person SET schema_version = ?, version = ?, a_alias = ?, a_name = ?, " +
            "a_secret = ?, a_slug = ? WHERE tenant_id = ? AND id = ? AND version = ?"
        const val DELETE_LOCK = "SELECT 1 FROM obj_person WHERE tenant_id = ? AND id = ? AND version = ? FOR UPDATE"
        const val ERASE_PERSON = "SELECT id FROM obj_person WHERE tenant_id = ? ORDER BY id LIMIT ? FOR UPDATE"
        const val ERASE_SERVICE = "SELECT id FROM obj_service WHERE tenant_id = ? ORDER BY id LIMIT ? FOR UPDATE"
        const val HISTORY_INSERT =
            "INSERT INTO obj_person_history (tenant_id, id, schema_version, version, state) VALUES (?, ?, ?, ?, ?)"
        const val HISTORY_STATE = """{"name":"Nia","secret":"D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA","slug":"LIVE"}"""
        const val FORMS_ALIAS = "pfm_0307af23b2bbae1f"
        const val FORMS_SECRET = "pfm_eb1d00ffbfae1ab7"
        const val VALUES_ALIAS = "pfv_0307af23b2bbae1f"
        const val VALUES_SECRET = "pfv_eb1d00ffbfae1ab7"
        const val VALUE_INSERT = "INSERT INTO $VALUES_SECRET (tenant_id, id, value_form, key_id, form) " +
            "VALUES (?, ?, ?, ?, ?) ON CONFLICT (tenant_id, id, value_form, key_id) DO NOTHING"
        const val CURRENT_FORM = "D1.key-aktuell.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        const val FORMER_FORM = "D1.key-frueher.BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBE"
        const val UNIQUE_NAME = "ux_9b2caccef3fbc7d4"
        const val UNIQUE_SLUG = "ux_bce2e831146a2e06"
        const val UNIQUE_FORM = "ux_9d13c847a834645a"
    }
}

internal fun namedRows(vararg records: Map<String, Any?>): RecordRowsProbe {
    val names = records.firstOrNull()?.keys.orEmpty()
    return RecordRowsProbe(names.map { RecordSqlColumn(it, "") }, records.map { row -> names.map { row.getValue(it) } })
}
