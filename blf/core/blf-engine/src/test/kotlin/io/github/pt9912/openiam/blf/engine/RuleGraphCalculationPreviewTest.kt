package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.PreviewResult
import io.github.pt9912.openiam.blf.api.PreviewSelection
import io.github.pt9912.openiam.blf.api.PreviewValues
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows

/**
 * Vorschau über Doubles der Lesesicht, der Aufträge und des Katalogs. `team.points` ist die Liste der
 * `score`-Werte der über `member` erreichbaren Personen. Die Eingabeänderung setzt den ersten Wert von 3 auf 7.
 */
class RuleGraphCalculationPreviewTest {
    private val tenant = TenantId("vorschau")
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(tenant)
    }
    private val teamId = UUID(0, 1)
    private val firstId = UUID(0, 2)
    private val secondId = UUID(0, 3)
    private val unknownId = UUID(0, 9)
    private val team = ObjectInstance(tenant, teamId, "team", "", 1, mapOf("level" to TypedValue.Integer(1)))
    private val first = person(firstId, 3)
    private val second = person(secondId, 5)
    private val points = CalculatedObjectAttributeRef("team", teamId, "points")
    private val scored = listOf(AuditEvaluation("punkte", "1", matchedRuleIds = listOf("punkte")))
    private val started = listOf(AuditEvaluation("punkte", "1", matchedRuleIds = emptyList()))
    private val selection = PreviewSelection(setOf(CalculatedAttributeRef("team", "points")), emptySet(), BUDGET)
    private val raised = PlannedChange(listOf(PlannedObjectChange(first, person(firstId, 7), emptyMap())), emptyList())

    private val catalog = StubCatalog(
        listOf(
            SchemaSnapshot(
                "team", "",
                listOf(
                    PropertyDefinition("points", DataType.LIST, elementType = DataType.INTEGER, calculated = true),
                    PropertyDefinition("level", DataType.INTEGER),
                    PropertyDefinition("bonus", DataType.DECIMAL, decimal = DecimalDefinition(20, 2)),
                    PropertyDefinition("best", DataType.DECIMAL, decimal = DecimalDefinition(30, 2), calculated = true),
                ),
                listOf(RelationDefinition("member", "person", 0, null)),
            ),
            SchemaSnapshot("person", "", listOf(PropertyDefinition("score", DataType.INTEGER)), emptyList()),
        ),
    ).apply {
        activate(tenant, """
            {"formatVersion":"1","packageId":"punkte","version":"1","schemaRefs":["team"],"rules":[
              {"ruleId":"punkte","typeId":"team","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"points","value":{"op":"attr","source":"resource","name":"score","path":["member"]}}},
              {"ruleId":"bestwert","typeId":"team","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"best",
                "value":{"op":"coalesce","args":[{"op":"attr","source":"resource","name":"bonus"},
                  {"op":"attr","source":"resource","name":"level"}]}}}
            ]}
        """.trimIndent())
    }

    private var dormant = emptySet<UUID>()

    private val preview = previewWith(EngineLimits())

    private fun previewWith(
        limits: EngineLimits, onRead: (PolicyReadView) -> Unit = {},
    ) = RuleGraphCalculationPreview(
        RuleStands(catalog, ProcessDeclarations(emptyList()), limits), catalog, InMemoryObjects(InMemoryState()),
        UnusedRelations, NoOpenJobs,
        { tx, scope, _ -> if (scope != tx.scope) throw ScopeViolation() else View().also(onRead) },
        { tx, tenant, relations -> requireOwnTenant(tx, tenant); relations.map { false } },
    )

    /**
     * @spec SPEC-386 Nr. 4 f) Vorschau bei dauerhaftem Auswertungsfehler
     * @spec SPEC-388 Nr. 1 d) die Zeitgrenze beendet die Vorschau
     * @spec SPEC-043 f) Schritte der Vorschau im eigenen Regelbudget
     */
    @Test
    fun `die Zeitgrenze beendet die Vorschau und bei zu vielen Schritten gilt der gespeicherte Wert`() {
        var time = 0L
        val timed = previewWith(EngineLimits(maxDuration = 1) { time.also { time += 1_000_001 } })
        assertEquals(PreviewResult.TimedOut(started), timed.preview(tx, tenant, raised, selection))
        val small = previewWith(EngineLimits(maxSteps = 1))
        val result = small.preview(tx, tenant, raised, selection) as PreviewResult.Values
        assertEquals(PreviewValues(null, null), result.entries.single().all)
    }

    /**
     * @spec SPEC-043 d) Eine Sicht mit teurer Lektüre der Gleichheitsformen verbraucht keine Rechenzeit.
     * @spec SPEC-388 Nr. 1 d) Das Vor- und Nachherpaar bleibt verfügbar.
     */
    @Test
    fun `das Lesen der Gleichheitsformen beim Binden der Sicht verbraucht keine Ausdruckszeit`() {
        var ticks = 0L
        val limits = EngineLimits(maxDuration = 1) { ticks }
        val subject = previewWith(limits) { view ->
            view.valueEqualityForms(second.typeId, second.id, "score", "D1.test.mark")
            ticks += 5_000_000L
        }
        val entry = values(subject.preview(tx, tenant, raised, selection)).entries.single()
        assertTrue(ticks > 1_000_000L)
        val before = ObjectValue.IntegerList(listOf(3, 5))
        val after = ObjectValue.IntegerList(listOf(5, 7))
        assertEquals(PreviewValues(before, after), entry.all)
    }

    /** @spec SPEC-386 Nr. 4 f) Bei Division durch null bleibt der gespeicherte Wert der Vorschau erhalten. */
    @Test
    fun `der dauerhafte Auswertungsfehler behält den gespeicherten Wert`() {
        catalog.active.remove(tenant)
        catalog.activate(tenant, """
            {"formatVersion":"1","packageId":"punkte","version":"2","schemaRefs":["team"],"rules":[
              {"ruleId":"division","typeId":"team","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
                "attributeId":"best","value":{"op":"div","args":[{"op":"literal","type":"INTEGER","value":"1"},
                  {"op":"attr","source":"resource","name":"level"}]}}}
            ]}
        """.trimIndent())
        val old = ObjectValue.Decimal(BigDecimal.TEN)
        val before = team.copy(properties = team.properties + ("best" to old))
        val after = before.copy(properties = before.properties + ("level" to TypedValue.Integer(0)))
        val change = PlannedChange(listOf(PlannedObjectChange(before, after, emptyMap())), emptyList())
        val best = PreviewSelection(setOf(CalculatedAttributeRef("team", "best")), emptySet(), BUDGET)
        val entry = values(preview.preview(tx, tenant, change, best)).entries.single()
        assertEquals(PreviewValues(ObjectValue.Decimal(BigDecimal.ONE), old), entry.all)
    }

    /**
     * Beide Vorschaupaare bewahren die Form der berechneten Liste und nennen den jeweiligen Wert.
     *
     * @spec SPEC-388 Nr. 1 d) Listenform der Vorher- und Nachherwerte
     */
    @Test
    fun `ein berechneter Listenwert kommt vorher und nachher in seiner Form`() {
        val result = preview.preview(tx, tenant, raised, selection)

        val expected = PreviewValues(ObjectValue.IntegerList(listOf(3, 5)), ObjectValue.IntegerList(listOf(5, 7)))
        val values = assertInstanceOf(PreviewResult.Values::class.java, result, "Listenwert ergibt $result")
        assertEquals(listOf(PreviewedValue(points, expected, expected, false)), values.entries)
    }

    /**
     * Fehlt das Ziel einer geplanten Relation oder der ausgewählte Kandidat, lautet die Vorschau `MissingInput`.
     *
     * @spec SPEC-388 Nr. 1 d) MissingInput bei fehlender Referenz
     */
    @Test
    fun `eine fehlende Referenz ergibt MissingInput`() {
        val toUnknown = PlannedRelationChange(RelationRef("member", teamId, unknownId), null, RelationState(false))
        val unknownTarget = raised.copy(relations = listOf(toUnknown))
        assertEquals(PreviewResult.MissingInput(scored), preview.preview(tx, tenant, unknownTarget, selection))

        val unknownCandidate = selection.copy(pendingCandidates = setOf(points.copy(objectId = unknownId)))
        assertEquals(PreviewResult.MissingInput(scored), preview.preview(tx, tenant, raised, unknownCandidate))
    }

    /**
     * R10: Die Regel liest über zwei bestehende Beziehungen; das Objekt der zweiten fehlt bzw. ist fremd. Mit einer
     * geplanten Anlage liest allein das Nachher sie, mit einer Löschung des Teams allein das Vorher. Auch die Frage
     * nach ausstehenden Eingaben eines nicht betroffenen Werts endet so. Der fremde Bestand steht im Log.
     *
     * @spec SPEC-441 Nr. 1 b) fehlendes Ende in der Vorschau
     * @spec SPEC-300 Nr. 5
     * @spec SPEC-388 Nr. 1 d) MissingInput
     */
    @Test
    fun `ein fehlendes oder fremdes Ende einer Beziehung ergibt MissingInput`() {
        val changes = listOf(
            PlannedChange(listOf(PlannedObjectChange(team, null, emptyMap())), emptyList()),
            PlannedChange(listOf(PlannedObjectChange(null, created, emptyMap())), listOf(firstId, secondId).map {
                PlannedRelationChange(RelationRef("member", createdId, it), null, RelationState(false))
            }),
        )
        for (change in changes) for (row in listOf(null, second.copy(tenantId = TenantId("anderer")))) {
            replacedSecond = { row }
            val log = storeLog {
                assertEquals(PreviewResult.MissingInput(emptyList()), preview.preview(tx, tenant, change, selection))
            }
            assertEquals(if (row == null) emptySet() else setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
        }
        val unrelated = PlannedChange(listOf(PlannedObjectChange(null, created, emptyMap())), emptyList())
        val pending = PreviewSelection(emptySet(), setOf(points), BUDGET)
        replacedSecond = { null }
        assertEquals(PreviewResult.MissingInput(emptyList()), preview.preview(tx, tenant, unrelated, pending), "ausstehender Wert")
        replacedSecond = { it }
        assertTrue(values(preview.preview(tx, tenant, unrelated, pending)).entries.isEmpty())
        for (change in changes) values(preview.preview(tx, tenant, change, selection))
    }

    /**
     * A5: Der Wert ist von der Änderung nicht betroffen, aber eine Eingabe an seinem Pfad ist offen. Mit heiler Sicht
     * steht er als ausstehend im Ergebnis. Liefert die Sicht die Seite der Beziehungen umgekehrt oder ein Objekt mit
     * anderer Kennung, endet die Vorschau, statt den Wert auszulassen.
     *
     * @spec SPEC-441 Nr. 1 a) vertragswidrige Lesesicht bei der Prüfung auf Vorteile
     * @spec SPEC-461 Nr. 6
     */
    @Test
    fun `ein ausstehender Wert an einem gescheiterten Pfad endet mit POLICY_UNAVAILABLE`() {
        val pending = pendingPreview(PreviewSelection(emptySet(), setOf(points), BUDGET))
        val entry = values(pending()).entries.single()
        assertEquals(points to true, entry.ref to entry.pending)

        replacedPage = { it.reversed() }
        val page = runCatching { pending() }
        replacedPage = { it }
        replacedSecond = { it.copy(id = unknownId) }
        val renamed = runCatching { pending() }
        assertAll(listOf("umgekehrte Seite" to page, "andere Kennung" to renamed).map { (name, result) ->
            { assertEquals(ErrorCode.POLICY_UNAVAILABLE,
                (result.exceptionOrNull() as? BlfException)?.code, "$name: $result") }
        })
    }

    /** Vorschau zu einer Anlage ohne Bezug zu `points`, während `score` an `second` offene Urheber trägt. */
    private fun pendingPreview(selection: PreviewSelection): () -> PreviewResult {
        val jobs = object : RecalculationStore by NoOpenJobs {
            override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) = listOf(
                OpenInputCause(tenantId, UUID(2, 1), secondId, "score", null, null, secondId, 1, null,
                    CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), null),
            ).filter { it.objectId in objectIds }
        }
        val preview = RuleGraphCalculationPreview(
            RuleStands(catalog, ProcessDeclarations(emptyList())), catalog, InMemoryObjects(InMemoryState()),
            UnusedRelations, jobs, { _, _, _ -> View() }, { _, _, relations -> relations.map { false } },
        )
        val unrelated = PlannedChange(listOf(PlannedObjectChange(null, created, emptyMap())), emptyList())
        return { preview.preview(tx, tenant, unrelated, selection) }
    }

    /** Die Seite, die die Lesesicht zu den Beziehungen liefert. */
    private var replacedPage: (List<ViewRelation>) -> List<ViewRelation> = { it }

    /** Die Antwort der Lesesicht zu `second`. */
    private var replacedSecond: (ObjectInstance) -> ObjectInstance? = { it }

    /**
     * Mit dem gemeldeten Aufwand bleibt die Vorschau ausführbar. Ein Schritt weniger ergibt `LimitExceeded`.
     *
     * @spec SPEC-388 Nr. 1 d) Aufwandsgrenze der Vorschau
     */
    @Test
    fun `der gemeldete Aufwand reicht genau, ein Schritt weniger ergibt LimitExceeded`() {
        val effort = values(preview.preview(tx, tenant, raised, selection)).effort

        val atLimit = preview.preview(tx, tenant, raised, selection.copy(remainingEffort = effort))
        assertEquals(effort, values(atLimit).effort)
        val belowLimit = preview.preview(tx, tenant, raised, selection.copy(remainingEffort = effort - 1))
        assertEquals(PreviewResult.LimitExceeded(scored), belowLimit)
    }

    private val createdId = UUID(0, 11)
    private val created = ObjectInstance(tenant, createdId, "team", "", 1, emptyMap())

    /**
     * Das Objekt fehlt in der Vorher- und steht in der Nachhersicht: `before` ist abwesend, `after` der berechnete
     * Wert; die Beziehung der Anlage zu `first` gibt dem Wert den Eintrag 3.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `eine geplante Anlage hat keinen Vorherwert und den berechneten Nachherwert`() {
        val link = PlannedRelationChange(RelationRef("member", createdId, firstId), null, RelationState(false))
        val change = PlannedChange(listOf(PlannedObjectChange(null, created, emptyMap())), listOf(link))
        val entry = values(preview.preview(tx, tenant, change, selection)).entries.single()
        val value = PreviewValues(null, ObjectValue.IntegerList(listOf(3)))
        assertEquals(PreviewedValue(points.copy(objectId = createdId), value, value, false), entry)
    }

    /**
     * Das Objekt steht nur in der Vorhersicht: `before` ist der berechnete Wert, `after` ist abwesend.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `eine geplante Loeschung hat den Vorherwert und keinen Nachherwert`() {
        val change = PlannedChange(listOf(PlannedObjectChange(team, null, emptyMap())), emptyList())
        val entry = values(preview.preview(tx, tenant, change, selection)).entries.single()
        val value = PreviewValues(ObjectValue.IntegerList(listOf(3, 5)), null)
        assertEquals(PreviewedValue(points, value, value, false), entry)
    }

    /**
     * Eine Referenz auf ein Objekt, das in keiner der beiden Sichten steht, ist `MissingInput`, auch neben einer
     * Anlage und neben einer Löschung.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `ein Objekt, das in keiner Sicht steht, ist MissingInput, neben einer Anlage`() {
        val change = PlannedChange(listOf(PlannedObjectChange(null, created, emptyMap())), emptyList())
        val candidate = selection.copy(pendingCandidates = setOf(points.copy(objectId = unknownId)))
        assertEquals(PreviewResult.MissingInput(scored), preview.preview(tx, tenant, change, candidate))
        val deletion = PlannedChange(listOf(PlannedObjectChange(team, null, emptyMap())), emptyList())
        assertEquals(PreviewResult.MissingInput(scored), preview.preview(tx, tenant, deletion, candidate))
    }

    /**
     * Eine Anlage ohne Beziehung prüft keine Beziehung und wertet einen Ausdrucksknoten einmal aus, nachher; der
     * Aufwand ist 1, eine Grenze von 0 ergibt `LimitExceeded`.
     *
     * @spec SPEC-388 Nr. 1 d)
     * @spec SPEC-172
     */
    @Test
    fun `eine Anlage ohne Beziehung kostet genau einen Ausdrucksknoten`() {
        val change = PlannedChange(listOf(PlannedObjectChange(null, created, emptyMap())), emptyList())
        assertEquals(1L, values(preview.preview(tx, tenant, change, selection)).effort)
        assertEquals(1L, values(preview.preview(tx, tenant, change, selection.copy(remainingEffort = 1))).effort)
        assertEquals(PreviewResult.LimitExceeded(started), preview.preview(tx, tenant, change, selection.copy(remainingEffort = 0)))
    }

    /**
     * Wird bei der ersten Auswertung eine ruhende Beziehung erreicht, zählt auch die zweite Auswertung ohne sie und
     * `withoutDormant` trägt ihre Werte; sonst sind beide Paare gleich und die Werte zählen einmal.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `eine erreichte ruhende Beziehung trennt die Paare und zaehlt die zweite Auswertung mit`() {
        val plain = values(preview.preview(tx, tenant, raised, selection))
        val entry = plain.entries.single()
        assertEquals(entry.all, entry.withoutDormant)
        dormant = setOf(secondId)
        val withDormant = values(preview.preview(tx, tenant, raised, selection))
        val split = withDormant.entries.single()
        assertEquals(PreviewValues(ObjectValue.IntegerList(listOf(3, 5)), ObjectValue.IntegerList(listOf(5, 7))), split.all)
        assertEquals(PreviewValues(ObjectValue.IntegerList(listOf(3)), ObjectValue.IntegerList(listOf(7))),
            split.withoutDormant)
        assertTrue(withDormant.effort > plain.effort, "${withDormant.effort} gegen ${plain.effort}")
        val atLimit = preview.preview(tx, tenant, raised, selection.copy(remainingEffort = withDormant.effort))
        assertEquals(withDormant.effort, values(atLimit).effort)
        val below = preview.preview(tx, tenant, raised, selection.copy(remainingEffort = withDormant.effort - 1))
        assertEquals(PreviewResult.LimitExceeded(scored), below)
    }

    private val stranger = TenantId("anderer")
    private val strangerTx = object : Transaction {
        override val scope = TransactionScope.Tenant(stranger)
    }

    /** Anzahl der Zugriffe auf Lesesicht und aktive Regelstände über die Doubles dieser Fälle. */
    private var dataReads = 0
    private val countingCatalog = object : CatalogView by catalog {
        override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
            dataReads++
            return catalog.activeStands(tx, tenantId)
        }
    }
    private val countingPreview = RuleGraphCalculationPreview(
        RuleStands(countingCatalog, ProcessDeclarations(emptyList())), countingCatalog, InMemoryObjects(InMemoryState()),
        UnusedRelations, NoOpenJobs,
        { tx, scope, _ -> dataReads++; if (scope != tx.scope) throw ScopeViolation() else View() },
        { tx, tenant, relations -> requireOwnTenant(tx, tenant); relations.map { false } },
    )

    /**
     * Eine Vorschau für den Mandanten der Vorschau in der Transaktion eines anderen Mandanten ist `ScopeViolation`
     * vor jedem Zugriff auf die Lesesicht und die Regelstände.
     *
     * @spec SPEC-388 Nr. 1
     */
    @Test
    fun `eine Transaktion eines anderen Mandanten ist ScopeViolation vor dem Datenzugriff`() {
        assertThrows<ScopeViolation> { countingPreview.preview(strangerTx, tenant, raised, selection) }
        assertEquals(0, dataReads)
    }

    /**
     * Ein geplantes Objekt eines anderen Mandanten, im Vorher- wie im Nachherbild, ist `ScopeViolation` vor jedem
     * Zugriff auf die Regelstände.
     *
     * @spec SPEC-388 Nr. 1
     */
    @Test
    fun `ein geplantes Objekt eines anderen Mandanten ist ScopeViolation vor dem Datenzugriff`() {
        val foreignObject = ObjectInstance(stranger, teamId, "team", "", 1, emptyMap())
        val before = PlannedChange(listOf(PlannedObjectChange(foreignObject, null, emptyMap())), emptyList())
        val after = PlannedChange(listOf(PlannedObjectChange(null, foreignObject, emptyMap())), emptyList())
        assertThrows<ScopeViolation> { countingPreview.preview(tx, tenant, before, selection) }
        assertThrows<ScopeViolation> { countingPreview.preview(tx, tenant, after, selection) }
        assertEquals(0, dataReads)
    }

    /** Mandant jedes Aufrufs von `findPortableBlock`, in der Reihenfolge der Aufrufe. */
    private val portableReads = mutableListOf<TenantId>()

    /** Der Speicher mit der Erweiterung für bestimmte Objektwerte; ohne Vermerke. */
    private val portableJobs = object : RecalculationStore by NoOpenJobs, PortableRecalculationBlocks {
        override fun findPortableBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
        ): PortableRecalculationBlock? {
            requireOwnTenant(tx, tenantId)
            portableReads += tenantId
            return null
        }

        override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID):
            List<PortableRecalculationBlock> = error("nicht gebraucht")

        override fun putPortableBlock(
            tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
        ): Boolean = error("nicht gebraucht")

        override fun portableBlocks(
            tx: Transaction, tenantId: TenantId, after: RecalculationBlockKey?, limit: Int,
        ): List<PortableRecalculationBlock> = error("nicht gebraucht")
    }

    /**
     * Mit dem Speicher für bestimmte Objektwerte liest die Vorschau den Vermerk jedes berechneten Attributs im
     * Mandanten der Vorschau.
     *
     * @spec SPEC-441 Nr. 2 g)
     * @spec SPEC-388 Nr. 1
     */
    @Test
    fun `die Vorschau liest die Vermerke mit dem Speicher für bestimmte Werte im Mandanten der Vorschau`() {
        val portablePreview = RuleGraphCalculationPreview(
            RuleStands(catalog, ProcessDeclarations(emptyList())), catalog, InMemoryObjects(InMemoryState()),
            UnusedRelations, portableJobs,
            { tx, scope, _ -> if (scope != tx.scope) throw ScopeViolation() else View() },
            { tx, tenant, relations -> requireOwnTenant(tx, tenant); relations.map { false } },
        )
        values(portablePreview.preview(tx, tenant, raised, selection))
        assertTrue(portableReads.isNotEmpty())
        assertEquals(setOf(tenant), portableReads.toSet())
    }

    /**
     * Entsteht das Ruhen erst durch die Änderung, trennt das Nachherpaar die Werte, das Vorherpaar bleibt gleich.
     *
     * @spec SPEC-388 Nr. 1 d)
     */
    @Test
    fun `ein Ruhen erst im Nachherstand trennt allein die Nachherwerte`() {
        val rest = PlannedRelationChange(RelationRef("member", teamId, secondId), RelationState(false), RelationState(true))
        val entry = values(preview.preview(tx, tenant, raised.copy(relations = listOf(rest)), selection)).entries.single()
        val before = ObjectValue.IntegerList(listOf(3, 5))
        assertEquals(PreviewValues(before, ObjectValue.IntegerList(listOf(5, 7))), entry.all)
        assertEquals(PreviewValues(before, ObjectValue.IntegerList(listOf(7))), entry.withoutDormant)
    }

    /**
     * Z2 in der Vorschau: `best` ist `coalesce(bonus, level)` mit fehlendem `bonus`; vorher und nachher steht der Wert
     * von `level` als `DECIMAL`.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei coalesce
     */
    @Test
    fun `die Vorschau nennt den gewaehlten INTEGER-Wert als DECIMAL`() {
        val levelled = team.copy(properties = mapOf("level" to TypedValue.Integer(2)))
        val change = PlannedChange(listOf(PlannedObjectChange(team, levelled, emptyMap())), emptyList())
        val best = PreviewSelection(setOf(CalculatedAttributeRef("team", "best")), emptySet(), BUDGET)
        val entry = values(preview.preview(tx, tenant, change, best)).entries.single()
        val expected = PreviewValues(ObjectValue.Decimal(BigDecimal.ONE), ObjectValue.Decimal(BigDecimal.TWO))
        assertEquals(expected, entry.all)
    }

    /**
     * @spec SPEC-123 Ausgewertete Regeln a) und b) gleiches Paket, ein Eintrag je Attribut
     * @spec SPEC-388 Nr. 1 d) Zwischenwert, fehlender Wert, Fehler für alle bzw. einzelne Objekte
     */
    @Test
    fun `die Vorschau zaehlt Auswertungen je Attribut ueber alle betroffenen Objekte`() {
        val fields = listOf("split", "broken", "also_broken", "missing", "derived", "middle")
        val schema = SchemaSnapshot("item", "", listOf(PropertyDefinition("amount", DataType.INTEGER),
            PropertyDefinition("absent", DataType.INTEGER)) + fields.map {
            PropertyDefinition(it, DataType.DECIMAL, decimal = DecimalDefinition(30, 2), calculated = true)
        }, emptyList())
        val rules = StubCatalog(listOf(schema))
        fun field(name: String) = """{"op":"attr","source":"resource","name":"$name"}"""
        fun divide(denominator: String) = """{"op":"div","args":[${field("amount")},$denominator]}"""
        val zero = """{"op":"literal","type":"INTEGER","value":"0"}"""
        fun activate(id: String, version: String, expressions: Map<String, String>) {
            val definitions = expressions.entries.joinToString { (name, value) ->
                """{"ruleId":"r_$name","typeId":"item","effect":{
                   "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$name","value":$value}}"""
            }
            rules.activate(tenant, """{"formatVersion":"1","packageId":"$id","version":"$version",
                "schemaRefs":["item"],"rules":[$definitions]}""")
        }
        activate("amounts", "4", mapOf("split" to divide(field("amount")), "broken" to divide(zero),
            "also_broken" to divide(zero), "missing" to divide(field("absent")), "middle" to divide(field("amount"))))
        activate("result", "2", mapOf("derived" to field("middle")))
        val graph = RuleGraphCalculationPreview(RuleStands(rules, ProcessDeclarations(emptyList())), rules,
            InMemoryObjects(InMemoryState()), UnusedRelations, NoOpenJobs, { _, _, _ -> View() },
            { _, _, relations -> relations.map { false } })
        val items = listOf(1L, 0L).mapIndexed { index, value ->
            val item = ObjectInstance(tenant, UUID(0, 100L + index), "item", "", 1,
                mapOf("amount" to TypedValue.Integer(value)))
            PlannedObjectChange(null, item, emptyMap())
        }
        val selected = (fields - "middle").map { CalculatedAttributeRef("item", it) }.toSet()
        val result = values(graph.preview(tx, tenant, PlannedChange(items, emptyList()),
            PreviewSelection(selected, emptySet(), BUDGET)))
        fun entry(id: String, version: String, vararg matches: String) =
            AuditEvaluation(id, version, matchedRuleIds = matches.toList())
        val expected = listOf(entry("amounts", "4", "r_split"), entry("amounts", "4"), entry("amounts", "4"),
            entry("amounts", "4", "r_missing"), entry("amounts", "4", "r_middle"), entry("result", "2", "r_derived"))
        assertEquals(expected.groupingBy { it }.eachCount(), result.evaluations.groupingBy { it }.eachCount())
        assertEquals(10, result.entries.size)
        assertTrue(result.entries.filter { it.ref.attributeId == "missing" }.all { it.all.after == null })
    }

    /**
     * @spec SPEC-388 Nr. 1 d) Ein bloß ausgewähltes Attribut und der Ausgangswert eines Vermerks sind keine Auswertung
     */
    @Test
    fun `eine geloeschte Position mit Ausgangswert und eine Auswahl ohne Treffer liefern keine Staende`() {
        val baseline = ObjectValue.IntegerList(listOf(42L))
        val jobs = object : RecalculationStore by portableJobs, PortableRecalculationBlocks by portableJobs {
            override fun findPortableBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
                PortableRecalculationBlock(RecalculationBlockKey(tenantId, objectId, attributeId), baseline, emptyList(),
                    CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()), emptyList(), Instant.EPOCH, 1)
        }
        val blocked = RuleGraphCalculationPreview(RuleStands(catalog, ProcessDeclarations(emptyList())), catalog,
            InMemoryObjects(InMemoryState()), UnusedRelations, jobs, { _, _, _ -> View() },
            { _, _, relations -> relations.map { false } })
        val best = PreviewSelection(setOf(CalculatedAttributeRef("team", "best")), emptySet(), BUDGET)
        val deleted = PlannedChange(listOf(PlannedObjectChange(team, null, emptyMap())), emptyList())
        val result = values(blocked.preview(tx, tenant, deleted, selection))
        assertEquals(PreviewValues(baseline, null), result.entries.single().all)
        assertEquals(emptyList<AuditEvaluation>(), result.evaluations)
        assertEquals(PreviewResult.Values(emptyList(), 0, emptyList()), preview.preview(tx, tenant, raised, best))
    }

    /**
     * @spec SPEC-388 Nr. 1 d) Auswertung des Vorherwerts vor dem Zeitablauf im Nachherbild
     */
    @Test
    fun `bei Zeitablauf im zweiten Bild bleibt die rechnende Regel genannt`() {
        var ticks = 0
        val counted = previewWith(EngineLimits(maxDuration = 1) { ticks++; 0L })
        values(counted.preview(tx, tenant, raised, selection))
        var remaining = ticks / 2
        val timed = previewWith(EngineLimits(maxDuration = 1) { if (remaining-- >= 0) 0L else 2_000_000L })
        assertEquals(PreviewResult.TimedOut(scored), timed.preview(tx, tenant, raised, selection))
    }

    private fun values(result: PreviewResult) =
        assertInstanceOf(PreviewResult.Values::class.java, result, "Vorschau ergibt $result")

    private fun person(id: UUID, score: Long) =
        ObjectInstance(tenant, id, "person", "", 1, mapOf("score" to TypedValue.Integer(score)))

    /** Lesesicht des Mandanten mit `team`, beiden Personen und je einer Beziehung `member`; keine ruht. */
    private inner class View : PolicyReadView {
        private val objects = listOf(team, first, second).associateBy { it.typeId to it.id }
        private val edges = listOf(firstId, secondId).mapIndexed { index, target ->
            RelationInstance(tenant, UUID(1, index.toLong()), "member", teamId, target, 1)
        }

        override val scope = TransactionScope.Tenant(tenant)
        override val transaction: Transaction = tx

        override fun find(typeId: String, objectId: UUID) =
            objects[typeId to objectId]?.let { if (it.id == secondId) replacedSecond(it) else it }

        override fun page(typeId: String, after: UUID?, limit: Int): List<ObjectInstance> =
            throw UnsupportedOperationException()

        override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd): Long =
            matching(relationTypeId, nodeId, end).size.toLong()

        override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
            emptyList<EqualityForm>()

        override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
            List<EqualityForm>? = find(typeId, objectId)?.let { emptyList() }

        override fun relations(
            relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int,
        ): List<ViewRelation> = matching(relationTypeId, nodeId, end)
            .filter { after == null || it.relationId.toString() > after.toString() }
            .sortedBy { it.relationId.toString() }.take(limit)
            .map { ViewRelation(it, it.targetId in dormant) }.let(replacedPage)

        private fun matching(relationTypeId: String, nodeId: UUID, end: RelationEnd) = edges.filter {
            it.relationTypeId == relationTypeId && nodeId == if (end == RelationEnd.SOURCE) it.sourceId else it.targetId
        }
    }

    /** Ohne Aktivierungsaufträge, offene Aufträge, offene Urheber und Vermerke. */
    internal object NoOpenJobs : RecalculationStore by InMemoryJobs(InMemoryState()) {
        override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> {
            requireOwnTenant(tx, tenantId)
            return emptyList()
        }

        override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> {
            requireOwnTenant(tx, tenantId)
            return emptyList()
        }

        override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> {
            requireOwnTenant(tx, tenantId)
            return emptyList()
        }

        override fun findBlock(
            tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
        ): RecalculationBlock? {
            requireOwnTenant(tx, tenantId)
            return null
        }
    }

    /** Speicher mit je einer fremden Zeile zu jeder Lesung der Vorschau; [portable] bietet zusätzlich Vermerke mit jedem Wert. */
    private fun foreignJobs(portable: Boolean): RecalculationStore {
        val causes = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val typed = object : RecalculationStore by NoOpenJobs {
            override fun openActivations(tx: Transaction, tenantId: TenantId) =
                listOf(ActivationJob(stranger, "punkte", 1, "team", causes, null, false, 1))

            override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
                listOf(RecalculationJob(stranger, UUID(3, 1), teamId, "team", RuleVersion("punkte", "1"),
                    RecalculationCause.Change(teamId), 1, causes, RecalculationStatus.PENDING, 0, Instant.EPOCH, 0, null))

            override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>) =
                listOf(OpenInputCause(stranger, UUID(2, 1), secondId, "score", null, null, secondId, 1, null, causes, null))

            override fun findBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
                RecalculationBlock(stranger, objectId, attributeId, TypedValue.Integer(99), emptyList(), causes,
                    emptyList(), Instant.EPOCH, 1)
        }
        return if (!portable) typed else object : RecalculationStore by typed,
            PortableRecalculationBlocks by UnusedPortableBlocks {
            override fun findPortableBlock(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String) =
                PortableRecalculationBlock(RecalculationBlockKey(stranger, objectId, attributeId),
                    ObjectValue.IntegerList(listOf(99)), emptyList(), causes, emptyList(), Instant.EPOCH, 1)
        }
    }

    /**
     * Q1, Q2, Q3, Q6 in der Vorschau, je Art von Speicher: Ein fremder Aktivierungsauftrag, Auftrag, offener Urheber und
     * Vermerk lassen keinen Wert ausstehen und ersetzen keinen Vorherwert.
     *
     * @spec SPEC-300 Nr. 5 fremde Zeilen in der Vorschau
     */
    @Test
    fun `fremde Zeilen der Neuberechnung aendern die Vorschau nicht`() {
        for (portable in listOf(false, true)) {
            val foreign = RuleGraphCalculationPreview(
                RuleStands(catalog, ProcessDeclarations(emptyList())), catalog, InMemoryObjects(InMemoryState()),
                UnusedRelations, foreignJobs(portable), { _, _, _ -> View() },
                { _, _, relations -> relations.map { false } },
            )
            val candidate = selection.copy(pendingCandidates = setOf(points))
            val log = storeLog {
                assertEquals(preview.preview(tx, tenant, raised, candidate), foreign.preview(tx, tenant, raised, candidate))
            }
            assertEquals(List(4) { StoreAnswers.FOREIGN_ROW }, log.take(4))
            assertEquals(setOf(StoreAnswers.FOREIGN_ROW), log.toSet())
        }
    }

    private companion object {
        const val BUDGET = 1_000L
    }
}
