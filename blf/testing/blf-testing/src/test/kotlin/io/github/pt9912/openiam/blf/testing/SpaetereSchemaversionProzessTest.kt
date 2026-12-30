package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PackageLockAuthority
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectValidations
import io.github.pt9912.openiam.blf.engine.ObjectProcessRelationCommands
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.testing.memory.MemoryRecordStore
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Ein Objekt der Einrichtung, dessen Typ eine spätere Schemaversion um eine Relationsart und ein Attribut erweitert.
 * Eine Instanz zu einem regulär angelegten Objekt liest beides über eine Relation und legt danach eine Relation an.
 * Eine Einrichtung, deren Satz das gelesene Element nennt, ist die Gegenprobe.
 *
 * @spec SPEC-402 Nr. 7 h) (1)
 */
internal class SpaetereSchemaversionProzessTest {
    /** @spec SPEC-402 Nr. 7 h) (1) Kantenmenge einer später hinzugekommenen Relationsart */
    @Test
    fun `Kantenmenge einer späteren Relationsart beginnt ohne unknown und die Instanz wirkt`() {
        val world = Welt(setOf(NAME))
        val edges = StandKey.Edges(UNIT, world.old, LATER_RELATION)
        assertEquals(OPERATION, world.causes(edges))
        world.connect(world.old, world.target)
        assertEquals(LATER_WRITE, world.causes(edges))
        assertEquals(EFFECT, world.run(READS_RELATION))
    }

    /** @spec SPEC-402 Nr. 8 Relationsart des Einrichtungssatzes */
    @Test
    fun `Kantenmenge einer Relationsart des Einrichtungssatzes bleibt unknown und die Instanz wirkt nicht`() {
        val world = Welt(setOf(NAME, LATER_RELATION))
        world.connect(world.old, world.target)
        assertEquals(true, world.causes(StandKey.Edges(UNIT, world.old, LATER_RELATION)).unknown)
        assertEquals(REJECTION, world.run(READS_RELATION))
    }

    /** @spec SPEC-402 Nr. 7 h) (1) Position eines später hinzugekommenen Attributs */
    @Test
    fun `Position eines späteren Attributs beginnt ohne unknown und die Instanz wirkt`() {
        val world = Welt(setOf(NAME))
        val position = StandKey.Position(UNIT, world.old, LATER_ATTRIBUTE)
        assertEquals(OPERATION, world.causes(position))
        world.write(position)
        assertEquals(LATER_WRITE, world.causes(position))
        assertEquals(EFFECT, world.run(READS_ATTRIBUTE))
    }

    /** @spec SPEC-402 Nr. 8 Attribut des Einrichtungssatzes */
    @Test
    fun `Position eines Attributs des Einrichtungssatzes bleibt unknown und die Instanz wirkt nicht`() {
        val world = Welt(setOf(NAME, LATER_ATTRIBUTE))
        assertEquals(true, world.causes(StandKey.Position(UNIT, world.old, LATER_ATTRIBUTE)).unknown)
        assertEquals(REJECTION, world.run(READS_ATTRIBUTE))
    }

    /** Angelegte Relationen `erhaelt` und Ausgänge der Auditereignisse zu dieser Relationsart. */
    private data class Ausgang(val relations: Int, val audits: List<Pair<String, String?>>)

    /** Der Satz der Einrichtung zu [UNIT] ist [setup]; [old] bestand bei der Einrichtung, [target] nicht. */
    private class Welt(setup: Set<String>) {
        private val world = EngineWorld(TENANT)
        val old: UUID = UUID(0, 1)
        val target: UUID = UUID(0, 2)
        private val records = MemoryRecordStore(null, SatzWelt.deklarationen)
        private val catalog = PackageCatalog(SNAPSHOTS, DECLARATIONS)
        private val audit = ProcessStepAudit(world.audit)
        private val component = ObjectComponent(
            world.memoryUnitOfWork, world.objects,
            OutboxEventWriter(world.outbox, ProcessStarter { tx, tenant, entry -> kernel.start(tx, tenant, entry) }),
            world.authorization, audit, catalog, emptyList(), { NOW }, ledger = world.ledger { NOW },
            counters = world.counters, relations = world.relations, standCauses = world.standCauses,
            validations = ObjectValidations(RuleStands(catalog, DECLARATIONS)),
        )
        private val kernel: ProcessKernel by lazy {
            val evaluation = ProcessStepEvaluation(
                RuleStands(catalog, DECLARATIONS), world.objects, world.relations, world.standCauses,
            )
            ProcessKernel(
                world.memoryUnitOfWork, world.tenants, records, catalog, evaluation,
                component.processCommands.relations.handlers(null), audit, { NOW }, ledger = world.ledger { NOW },
                counters = world.counters,
                standwahl = StandwahlPorts(
                    { tx, tenant, type, id -> world.objects.find(tx, tenant, type, id, forUpdate = true) },
                    world.objects, evaluation,
                ),
                state = { LifecycleState.READY },
            )
        }

        init {
            place(old)
            inTenant { tx ->
                world.standCauses.eraseTenant(tx, TENANT, Int.MAX_VALUE)
                world.standCauses.recordSetup(tx, TENANT, UNIT, setup)
            }
            place(target)
        }

        fun causes(stand: StandKey): CauseSet = inTenant { tx -> world.standCauses.read(tx, TENANT, stand, null) }

        fun write(stand: StandKey) = inTenant { tx -> world.standCauses.unite(tx, TENANT, stand, WRITER) }

        fun connect(source: UUID, end: UUID) = inTenant { tx ->
            val edge = RelationInstance(TENANT, UUID.randomUUID(), LATER_RELATION, source, end, 1)
            world.relations.insert(tx, TENANT, edge, WRITER)
        }

        /** Legt eine Person an [old] an und führt ihre Instanz mit der Bedingung [condition] bis zum Ende aus. */
        fun run(condition: String): Ausgang {
            activate(condition)
            val created = component.create(
                SecurityContext("anlage", "USER", "iss", TENANT.value, null,
                    setOf("object.create", "object.read", "relation.create"), NOW, CORRELATION),
                ObjectCreation("anlage", PERSON, emptyMap(), relations = listOf(RelationAddition(MEMBER, old))),
            )
            val row = inTenant { tx ->
                records.find(tx, TENANT, ProcessKernel.TABLE, RecordQuery(limit = 2)).records.single()
            }
            val instance = (row.fields.getValue("instance_id") as RecordValue.Uuid).value
            repeat(STEPS) { kernel.advance(ProcessExecutionRef(TENANT, instance, CORRELATION)) }
            return Ausgang(
                inTenant { tx ->
                    world.relations.bySource(tx, TENANT, GRANTED, created.objectId, null, 2)
                }.size,
                world.state.audit.filter { it.objectRef.typeId == GRANTED }.map { it.outcome to it.reasonCode },
            )
        }

        private fun activate(condition: String) {
            catalog.activate(TENANT, paket(condition, target))
            val content = catalog.active.getValue(TENANT).single()
            inTenant { tx ->
                val hold = PackageLockAuthority.exclusive(world.counters, tx, TENANT, content.stand.packageId)
                kernel.activated(RegularPublication.checked(
                    hold, content, NOW, Actor("iss", "aktivierung"),
                    CauseSet.of(setOf(CauseOrigin.ACTIVATION), setOf(ActorRecord("iss", "aktivierung"))), emptyList(),
                    PublicationParticipation.read(kernel),
                ))
            }
        }

        private fun place(id: UUID) = inTenant { tx ->
            val values = mapOf(NAME to TypedValue.Text("einheit"))
            world.objects.insert(tx, TENANT, ObjectInstance(TENANT, id, UNIT, "", 1, values), emptyMap(),
                (values.keys + "${'$'}id").associateWith { WRITER })
        }

        private fun <T> inTenant(work: (Transaction) -> T): T =
            world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT), work)
    }

    private companion object {
        const val PERSON = "person"
        const val UNIT = "unit"
        const val MEMBER = "member_of"
        const val GRANTED = "granted"
        const val LATER_RELATION = "later_edge"
        const val NAME = "name"
        const val LATER_ATTRIBUTE = "later_text"
        const val CORRELATION = "00000000-0000-0000-0000-000000000009"
        const val STEPS = 3
        val TENANT = TenantId("spaeter")
        val NOW: Instant = Instant.parse("2026-12-01T10:00:00Z")
        val DECLARATIONS = ProcessDeclarations(ObjectProcessRelationCommands.DECLARATIONS)
        val SNAPSHOTS = listOf(
            SchemaSnapshot(
                PERSON, "", emptyList(),
                listOf(RelationDefinition(MEMBER, UNIT, 0, 1), RelationDefinition(GRANTED, UNIT, 0, null)),
            ),
            SchemaSnapshot(
                UNIT, "",
                listOf(PropertyDefinition(NAME, DataType.TEXT), PropertyDefinition(LATER_ATTRIBUTE, DataType.TEXT)),
                listOf(RelationDefinition(LATER_RELATION, UNIT, 0, 1)),
            ),
        )
        val WRITER = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("iss", "x")))
        val OPERATION = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val LATER_WRITE = CauseSet.of(OPERATION.origins + WRITER.origins, WRITER.actors)
        val EFFECT = Ausgang(1, listOf("EXECUTED" to null))
        val REJECTION = Ausgang(0, listOf("REJECTED" to "CAUSES_MISSING"))

        const val READS_RELATION = """{"op":"exists","args":[{"op":"attr","source":"resource","name":"$NAME",
            "path":["$MEMBER","$LATER_RELATION"]}]}"""
        const val READS_ATTRIBUTE = """{"op":"not","args":[{"op":"exists","args":[
            {"op":"attr","source":"resource","name":"$LATER_ATTRIBUTE","path":["$MEMBER"]}]}]}"""

        fun paket(condition: String, target: UUID) = """
            {"formatVersion":"1","packageId":"spaeter","version":"1","schemaRefs":["$PERSON","$UNIT"],
             "rules":[{"ruleId":"r","typeId":"$PERSON","when":$condition,
               "effect":{"kind":"DECIDE","decision":"JA","explanation":"gelesen"}}],
             "processes":[{"id":"erhalten",
               "trigger":{"eventType":"ObjectChanged.v2","typeId":"$PERSON","change":"CREATED"},
               "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"r"},
                 {"stepId":"route","type":"BRANCH","on":"check","then":"grant","otherwise":"END"},
                 {"stepId":"grant","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
                   "relationTypeId":{"op":"literal","type":"TEXT","value":"$GRANTED"},
                   "sourceId":{"op":"attr","source":"resource","name":"${'$'}id"},
                   "targetId":{"op":"literal","type":"UUID","value":"$target"}}}]}]}
        """.trimIndent()
    }
}
