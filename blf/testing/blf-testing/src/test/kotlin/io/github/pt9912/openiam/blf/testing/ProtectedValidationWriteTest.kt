package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.ObjectValidations
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.ACCOUNT
import io.github.pt9912.openiam.blf.testing.ObjectPseudonymWorld.Companion.TENANT
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die echten Formen der Änderung, die vorherige Objektversion und die gespeicherten Werte eines Partners. */
internal class ProtectedValidationWriteTest {
    private val steps = ProcessPseudonymWorld()
    private val world = steps.world
    private val fixture = world.fixture
    private val forms = MemoryPolicyData(null, MemoryDeterminations())
    private var opened = 0

    init {
        fixture.declareRelation(RelationDeclaration("peer", ACCOUNT, ACCOUNT, max = 1))
    }

    private val caller = fixture.principal(TENANT, "paired", ObjectRights(
        readTypes = setOf(ACCOUNT), create = setOf(ACCOUNT), update = setOf(ACCOUNT), createRelation = setOf("peer"),
    ))

    private fun activate(attribute: String, self: Boolean = false, op: String = "eq") {
        val rules = PackageCatalog(listOf(checkNotNull(fixture.snapshot(ACCOUNT))))
        val direct = """{"op":"attr","source":"resource","name":"$attribute"}"""
        val related = if (self) direct else """{"op":"attr","source":"resource","name":"$attribute","path":["peer"]}"""
        rules.activate(TENANT, """{"formatVersion":"1","packageId":"check","version":"1","schemaRefs":["$ACCOUNT"],
          "rules":[{"ruleId":"pair","typeId":"$ACCOUNT","when":{"op":"$op","args":[$direct,$related]},
          "effect":{"kind":"REJECT","code":"Equal"}}]}""")
        val source = PolicyDataSource { tx, scope, restricted ->
            assertEquals(TransactionScope.Tenant(TENANT), scope)
            opened++
            forms.view(tx, scope, restricted)
        }
        val checks = ObjectValidations(RuleStands(rules, ProcessDeclarations(emptyList())), evaluation = source)
        world.component = fixture.bindComponent(validations = checks)
    }

    private fun denied(id: UUID, work: () -> Any) {
        val before = world.effects()
        val failure = assertThrows<BlfException> { work() }
        assertEquals(ErrorCode.VALIDATION_RULE_REJECTED, failure.code)
        assertEquals(before, world.effects())
        val output = listOf(failure.message, fixture.state.audit, failure.cause).toString()
        for (marker in listOf(SAME, OTHER, world.form(id, "nick"), "mac-1", "mac-2")) assertFalse(marker in output)
    }

    /**
     * @spec SPEC-238 Nr. 1 c) Neue und geänderte Werte nach dem Schlüsselwechsel
     * @spec SPEC-235 Nr. 5 Keine Form und kein Klartext im Fehler oder Audit
     */
    @Test
    fun `Anlage und Aenderung vergleichen die neuen Formen mit dem gespeicherten Ziel`() {
        val target = world.create("nick" to SAME)
        val same = world.create("nick" to SAME)
        world.component.createRelation(caller, RelationCreation("first", "peer", same, target))
        world.rotate(KeyPurpose.MAC, "mac-2")
        activate("nick")
        fun create(value: String) = world.component.create(caller,
            world.creation("nick" to value).copy(relations = listOf(RelationAddition("peer", target))))
        denied(target) { create(SAME) }
        val different = create(OTHER).objectId
        denied(target) { world.update(different, "nick" to SAME) }
        assertEquals(2L, world.update(same, "nick" to OTHER))
        assertEquals(world.form(different, "nick"), world.form(same, "nick"))
    }

    /** @spec SPEC-238 Nr. 1 c) Gleiche und verschiedene Token beim Anlegen und Ändern */
    @Test
    fun `Tokenvergleich an der Aenderung braucht die Lesesicht nicht`() {
        val target = world.create("pin" to SAME, "nick" to "Muster")
        val paired = world.create("pin" to SAME)
        world.component.createRelation(caller, RelationCreation("first", "peer", paired, target))
        activate("pin")
        fun create(value: String) = world.component.create(caller,
            world.creation("pin" to value).copy(relations = listOf(RelationAddition("peer", target))))
        denied(target) { create(SAME) }
        val different = create(OTHER).objectId
        denied(target) { world.update(different, "pin" to SAME) }
        assertEquals(2L, world.update(paired, "pin" to OTHER))
        assertEquals(world.form(different, "pin"), world.form(paired, "pin"))
        assertEquals(0, opened)
    }

    /**
     * @spec SPEC-238 Nr. 1 c), d) Erneut gesetzter Klartext
     * @spec SPEC-388 Nr. 1 b) Die unveränderte Form bleibt ein gespeicherter Wert
     */
    @Test
    fun `dieselbe Form wird gelesen und eine neu gebildete sofort benutzt`() {
        val id = world.create("nick" to SAME)
        val original = world.form(id, "nick")
        activate("nick", self = true, op = "ne")
        assertEquals(2L, world.update(id, "nick" to SAME))
        assertEquals(original, world.form(id, "nick"))
        assertEquals(1, opened)
        world.rotate(KeyPurpose.MAC, "mac-2")
        assertEquals(3L, world.update(id, "nick" to SAME))
        assertNotEquals(original, world.form(id, "nick"))
        assertEquals(1, opened)
    }

    /** @spec SPEC-238 Nr. 1 c) Der neue Wert braucht die Form des früheren Schlüssels nicht. */
    @Test
    fun `die Vernichtung des frueheren Schluessels sperrt den neuen Wert nicht`() {
        val id = world.create("nick" to OTHER)
        world.rotate(KeyPurpose.MAC, "mac-2")
        val keys = world.pseudonyms.keys
        val stock = keys.stock(TENANT)
        keys.set(TENANT, KernelKeyStock(stock.keys.map {
            if (it.keyId == "mac-1") it.copy(destroyedAt = checkNotNull(it.retiredAt).plusSeconds(1)) else it
        }, stock.active))
        world.pseudonyms.reconcile(TENANT)
        activate("nick", self = true)
        denied(id) { world.update(id, "nick" to SAME) }
        assertEquals(0, opened)
    }

    /** @spec SPEC-440 Nr. 1 Ein Ziel muss bereits vor der Anlage der Quelle existieren */
    @Test
    fun `die frische Kennung ist am Port noch kein Ziel einer Beziehung`() {
        val id = UUID(0, 27)
        fixture.nextIds(id)
        activate("nick")
        val request = world.creation("nick" to SAME).copy(relations = listOf(RelationAddition("peer", id)))
        val failure = assertThrows<BlfException> { world.component.create(caller, request) }
        assertEquals(ErrorCode.RELATION_INVALID, failure.code)
        assertEquals(0, opened)
    }

    /** @spec SPEC-238 Nr. 1 c) Auch bei Rückkehr zum geänderten Objekt gelten die neuen Formen */
    @Test
    fun `der Rueckweg zum eigenen Objekt verwendet den neuen Wert auch am Pfadende`() {
        val id = world.create("nick" to OTHER)
        world.component.createRelation(caller, RelationCreation("self", "peer", id, id))
        activate("nick")
        denied(id) { world.update(id, "nick" to SAME) }
        assertEquals(0, opened)
    }

    /**
     * @spec SPEC-238 Nr. 1 c) Die Formen der vorgeschlagenen Version gelten vor der Anwendung des Prozessbefehls
     * @spec SPEC-401 Nr. 3 e) (3) Keine Wirkung des abgewiesenen Befehls
     */
    @Test
    fun `Prozessbefehle lesen die vorgeschlagenen Formen bereits bei der Vorbereitung`() {
        val target = world.create("nick" to SAME)
        val from = world.create("nick" to OTHER)
        val equal = world.create("nick" to SAME)
        world.component.createRelation(caller, RelationCreation("second", "peer", equal, target))
        world.component.createRelation(caller, RelationCreation("first", "peer", from, target))
        world.rotate(KeyPurpose.MAC, "mac-2")
        activate("nick")
        val update = steps.Command(from, "nick" to SAME, component = world.component)
        assertEquals(ErrorCode.VALIDATION_RULE_REJECTED.name, steps.refused(update).reasonCode)
        val allowed = steps.Command(equal, "nick" to OTHER, component = world.component)
        assertEquals(equal, steps.run(allowed))
        assertEquals(2L, world.current(equal).version)
        activate("nick", self = true)
        val create = steps.Command(null, "nick" to SAME, component = world.component)
        assertEquals(ErrorCode.VALIDATION_RULE_REJECTED.name, steps.refused(create).reasonCode)
        activate("nick", self = true, op = "ne")
        val created = steps.run(steps.Command(null, "nick" to SAME, component = world.component))
        assertNotEquals(world.form(target, "nick"), world.form(created, "nick"))
    }

    private companion object {
        const val SAME = "Name-77"
        const val OTHER = "Name-33"
    }
}
