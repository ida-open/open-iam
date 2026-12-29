package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BoundObjectCreator
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModuleObjectCreation
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymizationMode
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WrittenRelation
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.memory.Key
import io.github.pt9912.openiam.blf.testing.memory.memory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Gegenfälle für den produktiven Schreibpfad mit Audit, Outbox und Ledger. */
class ObjectPortMutationBoundaryTest {
    private val fixture = ObjectPortKernelFixture().apply {
        declareType("item", setOf("name", "note"))
        declareRelation(RelationDeclaration("link", "item", "item"))
    }
    private val tenant = TenantId("boundary")
    private val component = fixture.component
    private val state = fixture.state
    private val rights = ObjectRights(
        readTypes = setOf("item"), create = setOf("item"), update = setOf("item"), delete = setOf("item"),
        createRelation = setOf("link"), deleteRelation = setOf("link"),
    )
    private val admin = fixture.principal(tenant, "admin", rights)
    private val reader = fixture.principal(tenant, "reader", ObjectRights(readTypes = rights.readTypes))
    private val values = mapOf("name" to TypedValue.Text("name"))

    /** @spec SPEC-341 Nr. 1 c) und SPEC-440 Nr. 5 l) · tatsächlicher Schreibkontext samt Delta der regulären Objektports. */
    @Test
    fun `Jede reguläre Objekt und Relationswirkung reicht ihre tatsächliche Korrelation an den Teilnehmer`() {
        val first = component.create(admin, ObjectCreation("first", "item", values)).objectId
        val second = component.create(admin, ObjectCreation("second", "item", values)).objectId
        val third = component.create(admin, ObjectCreation("third", "item", values)).objectId
        val observations = mutableListOf<Pair<MutationChange, Triple<TenantId, CauseSet, String>>>()
        val observed = fixture.bindComponent(participants = listOf(object : MutationParticipant {
            override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit
            override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
                assertEquals(TransactionScope.Tenant(tenantId), tx.scope)
                observations += change to Triple(tenantId, causes, correlationId)
            }
        }))
        fun <T> step(action: (SecurityContext) -> T): Pair<T, MutationChange> {
            val beforeAudit = state.audit.size
            val beforeOutbox = state.outbox.size
            val caller = admin.copy(correlationId = UUID.randomUUID().toString())
            observations.clear()
            val result = action(caller)
            val (delta, context) = observations.single()
            assertEquals(tenant, context.first)
            assertEquals(caller.correlationId, context.third)
            val audits = state.audit.drop(beforeAudit)
            val outbox = state.outbox.drop(beforeOutbox)
            assertTrue(audits.isNotEmpty() && outbox.isNotEmpty())
            assertEquals(setOf(context.third), audits.map { it.correlationId }.toSet())
            assertTrue(outbox.all { event ->
                val body = JsonReader.read(event.body) as Map<*, *>
                body["correlationId"] == context.third && event.causes == context.second
            })
            return result to delta
        }
        val (root, created) = step { caller -> observed.create(caller, ObjectCreation("root", "item", values,
            relations = listOf(RelationAddition("link", first)))) }
        assertEquals(root.objectId, created.objects.single().after?.id)
        assertEquals(listOf(RelationRef("link", root.objectId, first)), created.addedRelations)
        val (changed, updated) = step { caller -> observed.update(caller, ObjectUpdate("update", "item", root.objectId,
            root.version, mapOf("note" to TypedValue.Text("new")), addRelations = listOf(RelationAddition("link", second)),
            removeRelations = listOf(RelationToRemove("link", root.relations.single().relationId, 1)))) }
        assertEquals(root.objectId, updated.objects.single().after?.id)
        assertEquals(listOf(RelationRef("link", root.objectId, first)), updated.removedRelations)
        assertEquals(listOf(RelationRef("link", root.objectId, second)), updated.addedRelations)
        val (link, added) = step { caller -> observed.createRelation(caller, RelationCreation("independent", "link", root.objectId, third)) }
        assertEquals(listOf(RelationRef("link", root.objectId, third)), added.addedRelations)
        val (_, removed) = step { caller -> observed.deleteRelation(caller, RelationDeletion("remove", "link", link.relationId, 1)) }
        assertEquals(listOf(RelationRef("link", root.objectId, third)), removed.removedRelations)
        val (_, deleted) = step { caller -> observed.delete(caller, ObjectDeletion("delete", "item", root.objectId, changed.version)) }
        assertEquals(root.objectId, deleted.objects.single().before?.id)
        assertNull(deleted.objects.single().after)
        assertEquals(listOf(RelationRef("link", root.objectId, second)), deleted.removedRelations)
    }

    /** @spec SPEC-440 Nr. 5 e) bis g) */
    @Test
    fun `bei verwalteten Typen kommt Berechtigung vor Sperre und die Sperre vor Version`() {
        val subject = component.create(admin, ObjectCreation("seed", "item", values))
        val deletion = ObjectDeletion("delete", "item", subject.objectId, expectedVersion = 2)
        fixture.managedTypes += "item"
        deniedByMarking { who -> component.delete(who, deletion) }
        assertEquals(1L, component.get(admin, "item", subject.objectId).version)
        assertTrue(state.deletions.isEmpty())
    }

    /** @spec SPEC-440 Nr. 5 f) */
    @Test
    fun `verwaltete Relation blockiert eigenständige und eingebettete Änderungen`() {
        val source = component.create(admin, ObjectCreation("source", "item", values))
        val target = component.create(admin, ObjectCreation("target", "item", values))
        val creation = RelationCreation("seed-link", "link", source.objectId, target.objectId)
        val relation = component.createRelation(admin, creation)
        fixture.relationFlags["link"] = RelationPortAccess(managed = true)
        val addition = RelationAddition("link", target.objectId)
        val removal = RelationToRemove("link", relation.relationId, expectedVersion = 8)
        deniedByMarking { who -> component.createRelation(who, creation.copy(commandId = "create-link")) }
        deniedByMarking { who ->
            component.deleteRelation(who, RelationDeletion("delete-link", "link", relation.relationId, 8))
        }
        deniedByMarking { who ->
            component.create(who, ObjectCreation("create-with-link", "item", values, relations = listOf(addition)))
        }
        deniedByMarking { who ->
            component.update(who, ObjectUpdate("add-link", "item", source.objectId, 8,
                mapOf("note" to TypedValue.Text("new")), addRelations = listOf(addition)))
        }
        deniedByMarking { who ->
            component.update(who, ObjectUpdate("remove-link", "item", source.objectId, 8,
                emptyMap(), removeRelations = listOf(removal)))
        }
        assertEquals(listOf(relation.relationId), state.relations.values.map { it.relationId })
        assertEquals(values, component.get(admin, "item", source.objectId).properties)
    }

    /** @spec SPEC-386 Nr. 5 */
    @Test
    fun `ein aktiver Modellstand stoppt neue Relationswirkungen und Objektlöschung vollständig`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        val relation = RelationCreation("link", "link", source, target)
        fixture.model = RuleStandContent(RuleStand("policy", "1.0.0", "sha256:policy", 1), "{}")
        rejected(ErrorCode.POLICY_UNAVAILABLE) { component.createRelation(admin, relation) }
        rejected(ErrorCode.POLICY_UNAVAILABLE) { component.delete(admin, ObjectDeletion("delete", "item", source, 1)) }
        rejected(ErrorCode.POLICY_UNAVAILABLE) {
            component.update(admin, ObjectUpdate("both", "item", source, 1, mapOf("note" to TypedValue.Text("new")),
                addRelations = listOf(RelationAddition("link", target))))
        }
        fixture.model = null
        assertEquals(1L, component.createRelation(admin, relation).version)
    }

    /**
     * Der Fall legt keinen Tresor an: Das Löschen eines Objekts, dessen frühere Version ein Token trägt, endet mit
     * `PSEUDONYMIZATION_UNAVAILABLE`, und die Historie bleibt unverändert. Nr. 1 von SPEC-240 verlangt `release` je
     * Token jeder Version, den Erfolgsweg prüft der Fall nicht; Nr. 5 von SPEC-236 nennt den fehlgeschlagenen Aufruf
     * des Tresors, nicht den ungebundenen. Ob ein ungebundener Tresor als ausgefallen gilt, nennt kein Satz; der Fall
     * hält diese Lesart fest, sie steht offen. Näher am Fall stehen die Zeile `PSEUDONYMIZATION_UNAVAILABLE` der
     * Fehlercodes (SPEC-120: „Schlüssel oder Tresor nicht verfügbar“) und Nr. 4 von SPEC-235 (Ist die Pseudonymisierung
     * nicht möglich, scheitert die Mutation); auch sie nennen den ungebundenen Tresor nicht.
     */
    @Test
    fun `eine historische Tokenreferenz braucht beim Löschen einen gebundenen Tresor`() {
        val id = UUID.randomUUID()
        val initial = ObjectInstance(tenant, id, "item", fixture.schemaVersion, 1,
            values + ("note" to PseudonymizedValue("T1.${"A".repeat(43)}")))
        fixture.inTenant(tenant) { tx ->
            fixture.storage.insertFixture(tx, tenant, initial)
            assertTrue(fixture.storage.updateFixture(tx, tenant, initial.copy(version = 2, properties = values), 1,
                removedProperties = setOf("note")))
        }
        rejected(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE) {
            fixture.bindComponent(vault = null).delete(admin, ObjectDeletion("delete", "item", id, 2))
        }
        assertEquals(2, state.history.size)
    }

    /**
     * Der Tag trägt die fehlende Löschsicht (SPEC-440 Nr. 6 i)); den Objektbezug der Berechtigungsfrage, den der
     * Fall ebenfalls prüft, trägt dieser Tag nicht.
     *
     * @spec SPEC-440 Nr. 6 i)
     */
    @Test
    fun `fehlende Löschsicht erhält Objektbezug der Berechtigung und hindert den Commit`() {
        val id = component.create(admin, ObjectCreation("seed", "item", values)).objectId
        val before = state.snapshot()
        fixture.deletionBound = false
        fixture.authorizationQuestions.clear()
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException> {
            component.delete(admin, ObjectDeletion("delete", "item", id, 1))
        }.code)
        val question = fixture.authorizationQuestions.single { it.action == "object.delete" }
        assertEquals(ResourceKind.OBJECT, question.resource.kind)
        assertEquals(id, question.resource.objectId)
        assertEquals(before.objects, state.objects)
        assertEquals(before.commands, state.commands)
        assertEquals(before.deletions, state.deletions)
        assertEquals(before.audit, state.audit)
        assertEquals(before.outbox, state.outbox)
    }

    /** @spec SPEC-440 Nr. 6 i) */
    @Test
    fun `eine belegte leere Rückwärtssicht lässt einen gewöhnlichen Typ löschen`() {
        fixture.declareType("plain", setOf("name"))
        val person = fixture.principal(tenant, "plain", ObjectRights(
            create = setOf("plain"), delete = setOf("plain"),
        ))
        val id = component.create(person, ObjectCreation("plain", "plain", values)).objectId
        assertTrue(checkNotNull(fixture.deletionDeclarations("plain")).incomingRelations.isEmpty())
        assertEquals(2L, component.delete(person, ObjectDeletion("delete-plain", "plain", id, 1)).version)
        assertEquals(listOf(id), state.deletions.map { it.objectId })
    }

    /**
     * Ein Typ mit der Markierung `participantRequired` lässt die Objektlöschung mit `POLICY_UNAVAILABLE` scheitern, bis
     * die Markierung fehlt. Die Festlegung nennt `participantRequired` als Markierung des Zieltyps (SPEC-440 Nr. 6 i))
     * und `@ParticipantRequired` für `identity` (SPEC-253 Nr. 12 d)); eine Folge der Markierung für die Löschung nennt
     * kein Satz. Der Fall hält diese Folge fest, sie steht offen.
     */
    @Test
    fun `pflichtiger Modulteilnehmer lässt die Objektlöschung bis zur Löschanbindung offen`() {
        val subject = component.create(admin, ObjectCreation("seed", "item", values))
        val deletion = ObjectDeletion("delete", "item", subject.objectId, 1)
        fixture.participantRequiredTypes += "item"
        rejected(ErrorCode.POLICY_UNAVAILABLE) { component.delete(admin, deletion) }
        fixture.participantRequiredTypes.clear()
        assertEquals(2L, component.delete(admin, deletion).version)
    }

    /**
     * Der Tag trägt den Satz zu den Attributwerten in wartenden Aufträgen (SPEC-125 d)); der Fall prüft, dass ein
     * Auftrag ohne Wert nach der Löschung unverändert bleibt, und das nennt der Satz nicht.
     *
     * @spec SPEC-125 d)
     */
    @Test
    fun `ein wertfreier ausstehender Auftrag bleibt nach Löschung seines Objekts erhalten`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val jobId = UUID.randomUUID()
        val job = RecalculationJob(
            tenant, jobId, source, "item", RuleVersion("rules", "1.0.0"), source, 1,
            CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(admin.issuer, admin.principalId))),
            RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null,
        )
        fixture.inTenant(tenant) { tx -> fixture.jobs.insert(tx, tenant, job) }
        assertEquals(2L, component.delete(admin, ObjectDeletion("delete-source", "item", source, 1)).version)
        assertEquals(job, state.jobs[tenant to jobId])
    }

    /** @spec SPEC-388 Nr. 5 */
    @Test
    fun `Löschen entfernt eigene offene Urheber auch ohne gebundenen Auftrag`() {
        val id = component.create(admin, ObjectCreation("seed", "item", values)).objectId
        val changeId = UUID.randomUUID()
        val actors = setOf(ActorRecord(admin.issuer, admin.principalId))
        val cause = OpenInputCause(
            tenant, changeId, id, "name", null, null, id, 1, changeId,
            CauseSet.of(setOf(CauseOrigin.COMMAND), actors), jobs = null,
        )
        val other = component.create(admin, ObjectCreation("other", "item", values)).objectId
        val otherCause = cause.copy(objectId = other)
        fixture.inTenant(tenant) { tx ->
            fixture.jobs.addOpenCause(tx, tenant, cause)
            fixture.jobs.addOpenCause(tx, tenant, otherCause)
        }
        assertEquals(2L, component.delete(admin, ObjectDeletion("delete", "item", id, 1)).version)
        assertEquals(listOf(otherCause), state.openCauses)
    }

    /**
     * @spec SPEC-125 d)
     * @spec SPEC-388 Nr. 5
     */
    @Test
    fun `Löschen entfernt den Vermerk mit seinem Basiswert auch ohne offene Arbeit`() {
        val id = component.create(admin, ObjectCreation("seed", "item", values)).objectId
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord(admin.issuer, admin.principalId)))
        val block = RecalculationBlock(tenant, id, "note", TypedValue.Text("baseline"), emptyList(),
            causes, emptyList(), Instant.EPOCH, 1)
        fixture.inTenant(tenant) { tx -> assertTrue(fixture.jobs.putBlock(tx, tenant, block, expectedVersion = null)) }
        val deletion = ObjectDeletion("delete", "item", id, 1)
        assertEquals(2L, component.delete(admin, deletion).version)
        assertTrue(state.blocks.isEmpty())
    }

    /** @spec SPEC-440 Nr. 5 g) bis h) */
    @Test
    fun `eine falsche Relationsversion kommt vor einem falschen Attributwert`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        val relation = component.createRelation(admin, RelationCreation("link", "link", source, target))
        val command = ObjectUpdate("modify", "item", source, 1, mapOf("note" to TypedValue.Integer(7)),
            removeRelations = listOf(RelationToRemove("link", relation.relationId, 2)))
        val before = state.snapshot()
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, assertThrows<BlfException> {
            component.update(admin, command)
        }.code)
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, assertThrows<BlfException> {
            val current = command.copy(removeRelations = listOf(RelationToRemove("link", relation.relationId, 1)))
            component.update(admin, current)
        }.code)
        assertEquals(before.objects, state.objects)
        assertEquals(before.relations, state.relations)
        assertEquals(before.commands, state.commands)
    }

    /**
     * Nennt `update` dieselbe Relation in `removeRelations` und `addRelations`, bleibt sie mit Kennung und Version
     * bestehen; das Ergebnis nennt sie, und es entsteht weder `RELATION_DELETE` noch `RELATION_CREATE`.
     *
     * @spec SPEC-440 Nr. 2 e) dieselbe Relation in removeRelations und addRelations
     */
    @Test
    fun `update mit derselben Relation zum Entfernen und Anlegen laesst sie bestehen`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        val relation = component.createRelation(admin, RelationCreation("link", "link", source, target))
        val kept = state.relations.values.single()
        val actions = state.audit.size

        val result = component.update(admin, ObjectUpdate("same", "item", source, 1, emptyMap(),
            addRelations = listOf(RelationAddition("link", target)),
            removeRelations = listOf(RelationToRemove("link", relation.relationId, 1))))

        assertEquals(listOf(WrittenRelation("link", relation.relationId, target)), result.relations)
        assertEquals(kept, state.relations.values.single())
        val written = state.audit.drop(actions).map { it.action }
        assertTrue("RELATION_DELETE" !in written && "RELATION_CREATE" !in written, written.toString())
    }

    /**
     * @spec SPEC-441 Nr. 4 b)
     * @spec SPEC-386 Nr. 6
     */
    @Test
    fun `entgegengesetzte Relationsbefehle sperren beide Enden in derselben Ordnung`() {
        val first = component.create(admin, ObjectCreation("first", "item", values)).objectId
        val second = component.create(admin, ObjectCreation("second", "item", values)).objectId
        val expected = listOf(first, second)
        fun assertLockOrder(work: () -> Any) {
            state.objectLocks.clear()
            work()
            assertEquals(expected, state.objectLocks.map { it.third }.distinct())
        }

        assertLockOrder { component.createRelation(admin, RelationCreation("outward", "link", first, second)) }
        assertLockOrder { component.createRelation(admin, RelationCreation("inward", "link", second, first)) }
        val relation = state.relations.values.single { it.sourceId == second }
        assertLockOrder {
            component.deleteRelation(admin, RelationDeletion("remove", "link", relation.relationId, 1))
        }
        assertLockOrder {
            component.update(admin, ObjectUpdate("embedded", "item", second, 1, emptyMap(),
                addRelations = listOf(RelationAddition("link", first))))
        }
        val replacement = state.relations.values.single { it.sourceId == second }
        assertLockOrder {
            component.update(admin, ObjectUpdate("embedded-remove", "item", second, 1, emptyMap(),
                removeRelations = listOf(RelationToRemove("link", replacement.relationId, 1))))
        }
        assertLockOrder { component.delete(admin, ObjectDeletion("delete-source", "item", first, 1)) }
    }

    /** @spec SPEC-125 b) */
    @Test
    fun `eine mit dem Ziel zu entfernende Relation speichert die Löschung als eigene Wirkung`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        component.createRelation(admin, RelationCreation("link", "link", source, target))
        fixture.relationFlags["link"] = RelationPortAccess(removedWithTarget = true)
        state.objectLocks.clear()
        component.delete(admin, ObjectDeletion("delete-target", "item", target, 1))
        assertEquals(listOf(source, target), state.objectLocks.map { it.third })
        assertTrue(state.relations.isEmpty())
        assertEquals(1L, component.get(admin, "item", source).version)
        assertEquals(setOf("OBJECT_DELETE", "RELATION_DELETE"), state.audit.takeLast(2).map { it.action }.toSet())
    }

    /**
     * @spec SPEC-443 Nr. 4
     * @spec SPEC-440 Nr. 5 e)
     */
    @Test
    fun `beim Replay einer Relationsänderung wird die Lesbarkeit ihres Ziels erneut geprüft`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        val command = RelationCreation("link", "link", source, target)
        val first = component.createRelation(admin, command)
        val before = state.snapshot()
        fixture.principal(tenant, "admin", rights.copy(readTypes = emptySet(), readObjects = setOf(source)))
        assertEquals(ErrorCode.RELATION_INVALID, assertThrows<BlfException> {
            component.createRelation(admin, command)
        }.code)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.relations, state.relations)
        assertEquals(before.commands, state.commands)
        fixture.principal(tenant, "admin", rights)
        assertEquals(first, component.createRelation(admin, command))
    }

    /**
     * @spec SPEC-440 Nr. 5 n)
     * @spec SPEC-441 Nr. 2 e)
     */
    @Test
    fun `ein fehlgeschlagenes Abschlussaudit rollt Objektwert, Relation, Outbox und Ledger gemeinsam zurück`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        val command = ObjectUpdate(
            "change", "item", source, 1, mapOf("note" to TypedValue.Text("new")),
            addRelations = listOf(RelationAddition("link", target)),
        )
        val before = state.snapshot()
        val attempts = fixture.unitOfWork.attempts
        fixture.audit.failWith = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            component.update(admin, command)
        }.code)
        assertEquals(attempts + 1, fixture.unitOfWork.attempts)
        assertEquals(before.objects, state.objects)
        assertEquals(before.relations, state.relations)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.commands, state.commands)
        assertEquals(before.audit, state.audit)
        fixture.audit.failWith = null
        assertEquals(2L, component.update(admin, command).version)
        assertEquals("audit", state.writes.last())
    }

    /**
     * @spec SPEC-440 Nr. 2 f)
     * @spec SPEC-443 Nr. 4
     */
    @Test
    fun `Löschen protokolliert Objekt und ausgehende Relation genau einmal`() {
        val source = component.create(admin, ObjectCreation("source", "item", values)).objectId
        val target = component.create(admin, ObjectCreation("target", "item", values)).objectId
        val relation = component.createRelation(admin, RelationCreation("link", "link", source, target))
        val context = fixture.principal(tenant, "deleter", rights.copy(deleteRelation = emptySet()))
        val deletion = ObjectDeletion("delete", "item", source, 1)
        val start = state.outbox.size
        state.writes.clear()
        val result = component.delete(context, deletion)
        assertEquals(2L, result.version)
        assertEquals("audit", state.writes.last())
        assertEquals(listOf(source), state.deletions.map { it.objectId })
        assertEquals(setOf("OBJECT_DELETE", "RELATION_DELETE"), state.audit.takeLast(2).map { it.action }.toSet())
        val removed = state.outbox.drop(start).single { it.type == "RelationChanged.v2" }
        assertEquals(source.toString(), removed.key)
        assertEquals(relation.relationId, removed.aggregateId)
        val body = JsonReader.read(removed.body) as Map<*, *>
        val payload = body["payload"] as Map<*, *>
        assertEquals("DELETED", payload["change"])
        assertEquals("2", payload["version"].toString())
        val writes = state.writes.toList()
        assertEquals(result, component.delete(context, deletion))
        assertEquals(writes, state.writes)
    }

    private fun deniedByMarking(work: (SecurityContext) -> Any) {
        fixture.authorizationQuestions.clear()
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { work(reader) }.code)
        assertTrue(fixture.authorizationQuestions.isNotEmpty())
        rejected(ErrorCode.MANAGED_TYPE_WRITE_REJECTED) { work(admin) }
    }

    /**
     * Die Objektkomponente führt den Teilnehmer der im Test gebundenen Anlage nach Rechtezähler und Ledger aus.
     * Der Zeuge beobachtet das erste Einfügen, die Rücknahme bei Abweisung und Auditfehler sowie die Wiederholung.
     *
     * @spec SPEC-440 Nr. 5 a), c) und d), Teilabfolge sowie Rücknahme der Änderung
     */
    @Test
    fun `gebundene Wurzelanlage führt Teilnehmer nach Rechtezähler und Ledger vor Fachzugriff aus`() {
        val type = "org_unit"
        fixture.declareType(type, setOf("name"))
        fixture.managedTypes += type
        lateinit var root: BoundObjectCreator
        val witness = Key("root-participant", tenant.value, type)
        val appliedContext = mutableListOf<Triple<TenantId, CauseSet, String>>()
        val participant = object : MutationParticipant {
            override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
                assertEquals(MutationTargets(type, createsObject = true), targets)
                fixture.visits += tx to "participant"
                val store = tx.memory()
                store.lock(witness, LockMode.EXCLUSIVE)
                store.put(witness, ((store.get(witness) as Long?) ?: 0L) + 1)
            }

            override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit
            override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
                appliedContext += Triple(tenantId, causes, correlationId)
            }
        }
        fixture.bindComponent(participants = listOf(participant), moduleCreations = listOf(
            ModuleObjectCreation(type, "OrganisationPort.createUnit", "organisation.manage") { root = it },
        ))
        val manager = fixture.principal(tenant, "organisation-admin", ObjectRights(create = setOf(type)))
        fun storedRevision() = fixture.inTenant(tenant) { it.memory().get(witness) as Long? }

        rejected(ErrorCode.ACCESS_DENIED) { root.create(reader, "root", values) }
        assertNull(storedRevision())
        assertTrue(state.objects.isEmpty())
        assertTrue(state.commands.isEmpty())
        val afterRejection = state.snapshot()

        fixture.visits.clear()
        fixture.audit.failWith = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        val rollback = assertThrows<BlfException> { root.create(manager, "root", values) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, rollback.code)
        assertTrue(fixture.visits.any { it.second == "object-insert" })
        assertNull(storedRevision())
        assertEquals(afterRejection, state.snapshot())
        fixture.audit.failWith = null

        fixture.visits.clear()
        appliedContext.clear()
        val created = root.create(manager, "root", values)
        val context = appliedContext.single()
        assertEquals(manager.correlationId, context.third)
        assertEquals(tenant, context.first)
        assertEquals(state.audit.last().correlationId, context.third)
        assertEquals(state.outbox.last().causes, context.second)
        assertEquals(listOf("rights", "ledger", "participant", "object-insert"), fixture.visits.map { it.second })
        assertEquals(1, fixture.visits.map { it.first }.distinct().size)
        assertEquals(1L, storedRevision())
        assertEquals(setOf(created.objectId), state.objects.values.map { it.id }.toSet())
        fixture.visits.clear()
        assertEquals(created, root.create(manager, "root", values))
        assertEquals(listOf("rights", "ledger"), fixture.visits.map { it.second })
        assertEquals(1L, storedRevision())
    }

    /**
     * Der Objektport liefert die bestehende Relation ohne weitere Objektversion, Ereignis oder Audit.
     * Der Fall beobachtet den Endpunkthook und das leere Relationsdelta.
     *
     * @spec SPEC-440 Nr. 2 d) und e)
     */
    @Test
    fun `Attributupdate umgeht Endpunktsperren und bestehende Zielangabe ermittelt leeres Relationsdelta`() {
        val source = component.create(admin, ObjectCreation("source", "item", values))
        val target = component.create(admin, ObjectCreation("target", "item", values))
        val link = component.createRelation(admin, RelationCreation("seed-link", "link", source.objectId, target.objectId))
        val endpoints = mutableListOf<List<MutationObjectReference>>()
        val effects = mutableListOf<MutationChange>()
        val planned = mutableListOf<MutationChange>()
        val observed = fixture.bindComponent(participants = listOf(object : MutationParticipant {
            override fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) {
                fixture.visits += tx to "endpoints"
                endpoints += objects
            }

            override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

            override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String) {
                effects += change
            }
        }), guards = listOf(testGuard { _, _, change ->
            planned += change
            MutationVerdict.Allow
        }))
        val update = ObjectUpdate("update", "item", source.objectId, source.version,
            mapOf("note" to TypedValue.Text("changed")))
        fixture.visits.clear()

        val updated = observed.update(admin, update)
        assertTrue(endpoints.isEmpty())
        assertEquals(2L, updated.version)
        assertTrue(effects.all { it.addedRelations.isEmpty() && it.removedRelations.isEmpty() })
        assertFalse(fixture.visits.any { it.second == "relations" })
        val before = state.snapshot()
        fixture.visits.clear()
        effects.clear()
        planned.clear()

        val repeated = observed.update(admin, update.copy(
            commandId = "same-reference", expectedVersion = updated.version,
            addRelations = listOf(RelationAddition("link", target.objectId)),
        ))
        val firstRelationRead = fixture.visits.indexOfFirst { it.second == "relations" }
        assertTrue(firstRelationRead >= 0)
        val hooksBeforeRead = fixture.visits.take(firstRelationRead).count { it.second == "endpoints" }
        assertEquals(setOf(
            MutationObjectReference("item", source.objectId), MutationObjectReference("item", target.objectId),
        ), endpoints.take(hooksBeforeRead).flatten().toSet())
        assertEquals(1, fixture.visits.map { it.first }.distinct().size)
        assertTrue(planned.single().addedRelations.isEmpty())
        assertTrue(planned.single().removedRelations.isEmpty())
        assertTrue(effects.all { it.objects.isEmpty() && it.addedRelations.isEmpty() && it.removedRelations.isEmpty() })
        assertEquals(updated.version, repeated.version)
        assertEquals(listOf(link.relationId), repeated.relations.map { it.relationId })
        assertEquals(before.relations, state.relations)
        assertEquals(before.objects, state.objects)
        assertEquals(before.audit, state.audit)
        assertEquals(before.outbox, state.outbox)
    }

    /**
     * Ein technischer Fehler aus dem gebundenen Vergleichsport bricht den Objektbefehl vor dem Wächter ab.
     *
     * @spec SPEC-235 Nr. 4 und Nr. 5, Abbruch des Objektbefehls und wertfreie Fehlerantwort
     */
    @Test
    fun `ausfallender Pseudonymvergleich bricht den Objektbefehl vollständig ab`() {
        val type = "protected"
        fixture.declareType(type, setOf("name", "note"), pseudonymized = mapOf("note" to PseudonymizationMode.DETERMINISTIC))
        val writer = fixture.principal(tenant, "source-attribute", ObjectRights(update = setOf(type)))
        val id = UUID.randomUUID()
        val stored = PseudonymizedValue("D1.older.${"A".repeat(43)}")
        fixture.inTenant(tenant) { tx ->
            fixture.storage.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, fixture.schemaVersion, 1,
                values + ("note" to stored)))
        }
        val proposed = TypedValue.Text("nie im Fehler")
        var comparisons = 0
        var checks = 0
        val comparison = PseudonymValueEquality { tx, attribute, objectId, _, persisted, candidate ->
            assertEquals(tenant, attribute.tenantId)
            assertEquals(type, attribute.typeId)
            assertEquals("note", attribute.attributeId)
            assertEquals(id, objectId)
            assertEquals(stored, persisted)
            assertEquals(proposed, candidate)
            assertEquals(tx, fixture.visits.last { it.second == "object-read" }.first)
            comparisons++
            throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
        }
        val observed = fixture.bindComponent(guards = listOf(testGuard { _, _, _ ->
            checks++
            MutationVerdict.Allow
        }), equality = comparison)
        val before = state.snapshot()
        val history = state.history

        val failure = assertThrows<BlfException> {
            observed.update(writer, ObjectUpdate("failed-comparison", type, id, 1, mapOf("note" to proposed)))
        }

        assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, failure.code)
        assertFalse(failure.toString().contains(proposed.value))
        assertFalse(failure.toString().contains(stored.form))
        assertEquals(1, comparisons)
        assertEquals(0, checks)
        assertEquals(before, state.snapshot())
        assertEquals(history, state.history)
    }

    private fun rejected(code: ErrorCode, work: () -> Any) {
        val before = state.snapshot()
        assertEquals(code, assertThrows<BlfException> { work() }.code)
        assertEquals(before.objects, state.objects)
        assertEquals(before.relations, state.relations)
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.commands, state.commands)
        assertEquals(before.deletions, state.deletions)
        assertEquals(before.jobs, state.jobs)
        assertEquals(before.openCauses, state.openCauses)
        assertEquals(before.blocks, state.blocks)
        assertEquals(before.audit.size + 1, state.audit.size)
        val event = state.audit.last()
        assertEquals("REJECTED", event.outcome)
        assertEquals(code.name, event.reasonCode)
    }
}

private fun testGuard(decide: (Transaction, WriteContext, MutationChange) -> MutationVerdict): MutationGuard =
    object : MutationGuard {
        override fun stands(tenantId: TenantId, change: MutationChange) = emptyList<StandKey>()
        override fun check(tx: Transaction, context: WriteContext, change: MutationChange) = decide(tx, context, change)
    }
