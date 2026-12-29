package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.updateFixture
import io.github.pt9912.openiam.iam.access.AssignmentGate
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Auswertung beider Kandidaten in einer PostgreSQL-Transaktion, während eine zweite Verbindung zwischen ihnen
 * festschreibt.
 */
@ExtendWith(ReferenzStartarchiv::class)
class KandidatenLesestandDurchstichTest {
    private val registry = TypeRegistry.register("referenzanwendung", listOf(ListenobjektTestTypes))
    private val snapshot = checkNotNull(registry.snapshot(TYPE))
    private val objects = PostgresRegisteredObjectStore(registry.snapshots)
    private val relations = PostgresRelationStore(registry.snapshots)
    private val standCauses = PostgresStandCauseStore(objects)
    private val tenant = TenantId("lesestand")
    private val scope = TransactionScope.Tenant(tenant)
    private val freigabe = Freigabe()
    private val context = SecurityContext(
        "admin-1", "USER", "https://idp.example", tenant.value, null, setOf("iam-admin"), Instant.now(),
        UUID(0, 900).toString(),
    )

    /** Ergebnis der Regel und Handelnde der gelesenen Stände. */
    private data class Read(val matched: Boolean?, val actors: Set<String>)

    /**
     * Zielobjekt, Kante und Urhebermenge ändert je ein eigener Fall. Der zweite Kandidat liest wie der erste; der
     * nächste Schritt liest die Änderung.
     *
     * @spec SPEC-457 Nr. 5 a)
     * @spec LH-FA-04
     */
    @Test
    fun `eine fremde Festschreibung zwischen den Kandidaten wirkt erst im nächsten Schritt`(@TempDir work: Path) {
        val url = installDerivedSchema("kandidatenlesestand", Referenzschema.registry(registry), work)
        lateinit var catalog: CatalogView
        Basiskomposition({ DriverManager.getConnection(url) }, registry = registry,
            identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
            workerCatalog = { installed ->
                catalog = installed
                installed
            },
        ).use { app ->
            val stand = publish(app)
            val engine = ProcessStepEvaluation(
                RuleStands(catalog, AssignmentGate.DECLARATIONS), objects, relations, standCauses,
            )
            val foreign = PostgresUnitOfWork { DriverManager.getConnection(url) }
            val unchanged = Read(true, emptySet())

            fun case(name: String, graph: Graph, changed: Read, change: (Transaction) -> Unit): () -> Unit = {
                app.unitOfWork.execute(scope) { tx -> seed(tx, graph) }
                val kandidaten = app.unitOfWork.execute(scope) { tx ->
                    val o = engine.read(tx, stand, graph, 1)
                    foreign.execute(scope, change)
                    listOf(o, engine.read(tx, stand, graph, 2))
                }
                assertEquals(listOf(unchanged, unchanged), kandidaten, name)
                assertEquals(changed, app.unitOfWork.execute(scope) { tx -> engine.read(tx, stand, graph, 2) }, name)
            }

            val target = Graph(100)
            val edge = Graph(200)
            val causes = Graph(300)
            assertAll(
                case("Zielobjekt", target, Read(false, emptySet())) { tx ->
                    check(objects.updateFixture(tx, tenant, instance(target.target, "neu").copy(version = 2), 1))
                },
                case("Kante", edge, Read(false, setOf("fremd"))) { tx ->
                    check(relations.delete(tx, tenant, RELATION, edge.edge, 1, FOREIGN))
                },
                case("Urhebermenge", causes, Read(true, setOf("fremd"))) { tx ->
                    standCauses.unite(tx, tenant, StandKey.Position(TYPE, causes.target, "text"), FOREIGN)
                },
            )
        }
    }

    private fun ProcessStepEvaluation.read(tx: Transaction, stand: RuleStand, graph: Graph, version: Long): Read {
        val candidate = CandidateSubject(instance(graph.root, "kandidat-$version").copy(version = version), version, evaluatedAttributes = emptySet())
        val ref = StepRef(stand.packageId, stand.version, stand.digest, "lesen", "ziel")
        val read = evaluateWithCauses(tx, tenant, ref, candidate, emptyMap(), context.correlationId)
        val causes = checkNotNull(read.readCauses.rule).stands as StandReadContribution.Causes
        return Read(checkNotNull(read.observed).inputs.result.matched,
            causes.causes.actors.map { it.principalId }.toSet())
    }

    private fun publish(app: Basiskomposition): RuleStand {
        app.unitOfWork.execute(TransactionScope.Installation) { tx ->
            app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        app.allowlistPort.apply(scope, freigabe.eintraege)
        val file = PACKAGE.toByteArray()
        val stand = app.rules.submit(context, file, freigabe.nachweis(tenant, file)).stand
        app.rules.activate(context, stand.packageId, stand.version, stand.digest)
        return stand
    }

    private fun seed(tx: Transaction, graph: Graph) {
        objects.insertFixture(tx, tenant, instance(graph.root, "wurzel"))
        objects.insertFixture(tx, tenant, instance(graph.target, "alt"))
        val edge = RelationInstance(tenant, graph.edge, RELATION, graph.root, graph.target, 1)
        relations.insert(tx, tenant, edge, fixtureOperationCauses)
    }

    private fun instance(id: UUID, text: String) =
        ObjectInstance(tenant, id, TYPE, snapshot.version, 1, mapOf<String, ObjectValue>("text" to TypedValue.Text(text)))

    private class Graph(base: Long) {
        val root = UUID(0, base + 1)
        val target = UUID(0, base + 2)
        val edge = UUID(0, base + 3)
    }

    private companion object {
        const val TYPE = "listenobjekt"
        const val RELATION = "listen_ziel"
        val FOREIGN = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", "fremd")))
        val PACKAGE = """
            {"formatVersion":"1","packageId":"lesestand","version":"1","schemaRefs":["$TYPE"],
              "rules":[{"ruleId":"ziel","typeId":"$TYPE",
                "when":{"op":"eq","args":[{"op":"attr","source":"resource","name":"text","path":["$RELATION"]},
                  {"op":"literal","type":"TEXT","value":"alt"}]},
                "effect":{"kind":"DECIDE","decision":"JA","explanation":"geprüft"}}],
              "processes":[{"id":"lesen","trigger":{"eventType":"ObjectChanged.v2","typeId":"$TYPE"},
                "steps":[{"stepId":"ziel","type":"EVALUATE_RULE","ruleId":"ziel"}]}]}
        """.trimIndent()
    }
}
