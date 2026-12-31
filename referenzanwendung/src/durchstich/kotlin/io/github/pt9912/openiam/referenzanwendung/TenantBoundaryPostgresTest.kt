package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RelationWriteResult
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.A
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.B
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.ITEM
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.LINK
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.SOURCE
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.TARGET
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.command
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.rejection
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Companion.text
import io.github.pt9912.openiam.referenzanwendung.TenantIsolationFixture.Rejection
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import java.util.UUID

/**
 * Zugriffe aus Mandant A mit Kennungen aus Mandant B an den Objektports der Basiskomposition. Der Handelnde in A darf
 * dort alles; jede fremde Kennung steht neben einer, die es in keinem Mandanten gibt.
 */
@ExtendWith(ReferenzStartarchiv::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantBoundaryPostgresTest {
    private lateinit var test: TenantIsolationFixture

    @BeforeAll
    fun prepare(@TempDir work: Path) {
        test = TenantIsolationFixture("tenant_boundary", work)
    }

    @AfterAll
    fun close() {
        if (::test.isInitialized) test.close()
    }

    private val caller get() = test.caller(A)

    /**
     * @spec E2E-010 Zugriffe aus A auf Objekt und Relation in B, Bestand und Audit in B
     * @spec SPEC-300 Nr. 6 fremde Kennung wie nicht vorhanden
     * @spec SPEC-126 OBJECT_NOT_FOUND und RELATION_INVALID ohne Hinweis auf den anderen Mandanten
     */
    @Test
    fun `eine Kennung aus B verhält sich in A wie eine nicht vorhandene`() {
        test.activate(B, TenantIsolationModel.rules())
        val item = test.create(B, ITEM, mapOf("title" to "in B")).objectId
        val target = test.create(B, TARGET, mapOf("area" to "in B")).objectId
        val source = test.create(B, SOURCE, mapOf("area" to "in B")).objectId
        val relation =
            test.app.commands.createRelation(test.caller(B), RelationCreation(command(), LINK, source, target))
        val own = test.create(A, SOURCE, mapOf("area" to "in A")).objectId
        val before = test.rows(B)
        val audit = test.auditRows(B)
        assertHoldings(before, setOf(item, target, source, relation.relationId))
        val untouched = test.rows()

        for ((name, call) in objectCalls()) {
            val absent = rejection { call(UUID.randomUUID()) }
            assertEquals(Rejection(ErrorCode.OBJECT_NOT_FOUND), absent, name)
            assertEquals(absent, rejection { call(item) }, name)
        }
        for ((name, call) in targetCalls(own)) {
            val absent = rejection { call(UUID.randomUUID()) }
            assertEquals(Rejection(ErrorCode.RELATION_INVALID), absent, name)
            assertEquals(absent, rejection { call(target) }, name)
        }
        for ((name, call) in relationCalls(own)) {
            val absent = rejection { call(RelationWriteResult(UUID.randomUUID(), 1)) }
            assertEquals(Rejection(ErrorCode.OBJECT_NOT_FOUND), absent, name)
            assertEquals(absent, rejection { call(relation) }, name)
        }

        assertEquals(untouched, test.rows())
        assertEquals(before, test.rows(B))
        assertEquals(audit, test.auditRows(B))
    }

    /** Ohne diesen Bestand in B wäre der Vergleich danach leer. */
    private fun assertHoldings(rows: Map<String, List<String>>, ids: Set<UUID>) {
        for (table in listOf("obj_$ITEM", "blf_outbox", "blf_rule_package_receipt")) {
            assertTrue(rows[table].orEmpty().isNotEmpty(), "$table: ${rows.keys}")
        }
        val all = rows.values.flatten()
        for (id in ids) assertTrue(all.any { id.toString() in it }, id.toString())
        assertTrue(rows.getValue("blf_rule_package_receipt").any { "grenzregeln" in it })
    }

    private fun objectCalls(): List<Pair<String, (UUID) -> Unit>> = listOf(
        "Lesen" to { id -> test.app.queries.get(caller, ITEM, id) },
        "Ändern" to { id ->
            test.app.commands.update(caller, ObjectUpdate(command(), ITEM, id, 1, mapOf("title" to text("aus A"))))
        },
        "Löschen" to { id -> test.app.commands.delete(caller, ObjectDeletion(command(), ITEM, id, 1)) },
    )

    private fun targetCalls(own: UUID): List<Pair<String, (UUID) -> Unit>> = listOf(
        "Relation" to { id -> test.app.commands.createRelation(caller, RelationCreation(command(), LINK, own, id)) },
        "Anlage mit Relation" to { id ->
            test.app.commands.create(caller, ObjectCreation(command(), SOURCE, emptyMap(),
                relations = listOf(RelationAddition(LINK, id))))
        },
    )

    private fun relationCalls(own: UUID): List<Pair<String, (RelationWriteResult) -> Unit>> = listOf(
        "Relation lesen" to { relation -> test.app.queries.getRelation(caller, LINK, relation.relationId) },
        "Relation löschen" to { relation ->
            test.app.commands.deleteRelation(caller,
                RelationDeletion(command(), LINK, relation.relationId, relation.version))
        },
        "Relation über das Objekt ändern" to { relation ->
            test.app.commands.update(caller, ObjectUpdate(command(), SOURCE, own, 1, emptyMap(),
                removeRelations = listOf(RelationToRemove(LINK, relation.relationId, relation.version))))
        },
    )

    /** @spec E2E-010 derselbe eindeutige Wert in A und in B */
    @Test
    fun `ein eindeutiger Wert gilt je Mandant einmal`() {
        val values = mapOf("code" to "gemeinsam")
        test.create(A, ITEM, values)
        test.create(B, ITEM, values)
        val before = test.rows()
        val second = rejection { test.create(A, ITEM, values) }
        assertEquals(Rejection(ErrorCode.UNIQUENESS_VIOLATED, "properties.code"), second)
        assertEquals(before, test.rows())
    }

    /**
     * Die Wurzel jeder Kette ist der SHA-256 der eigenen Mandantenkennung.
     * @spec E2E-010 getrennte Audit-Ketten
     * @spec SPEC-249 Kettenwurzel je Mandant
     */
    @Test
    fun `jeder Mandant hat seine eigene Audit-Kette`() {
        for (tenant in listOf(A, B, A)) test.create(tenant, ITEM, mapOf("title" to "Kette"))
        for ((tenant, other) in listOf(A to B, B to A)) {
            val chain = test.chain(tenant)
            assertTrue(chain.size > 1)
            assertEquals(root(tenant), chain.first().previousHash)
            assertEquals(chain.map { it.eventHash }.dropLast(1), chain.drop(1).map { it.previousHash })
            assertEquals(setOf(tenant), chain.map { it.draft.tenantId }.toSet())
            assertEquals(emptyList<String>(), test.auditRows(tenant).filter { "\"${other.value}\"" in it })
        }
    }

    private fun root(tenant: TenantId): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(tenant.value.toByteArray()))
}
