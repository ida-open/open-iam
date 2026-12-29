package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RuleRejection
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValidationRulesRejected
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.OTHER_LINK
import io.github.pt9912.openiam.referenzanwendung.MutationRightsModel.TYPE
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.util.UUID

/** Validierungen eines Regelpakets am Objektport der Basiskomposition über PostgreSQL. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ValidierungDurchstichTest {
    private lateinit var url: String
    private lateinit var archive: ArchivePostgresFixture

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("validation_rules", MutationRightsFixture.schema(), work)
        archive = ArchivePostgresFixture(work.resolve("validation-rules-archive"))
    }

    @AfterAll
    fun closeArchive() {
        if (::archive.isInitialized) archive.close()
    }

    /**
     * Objektteil von REG-E2E-013: zwei Pakete mit Validierungen, eines mit einem berechneten Attribut, das
     * Berechtigungsmodell und ein neuer Stand eines Pakets. Das Löschen des
     * Ziels der Führungsbeziehung ist der eigene Fall von slice-460.
     *
     * @spec REG-E2E-006 zwei Validierungen und Beziehung an der Quelle
     *
     * @spec SPEC-461 Nr. 3 a), b) und e)
     * @spec SPEC-123 Ausgewertete Regeln a) bis c)
     * @spec SPEC-440 Nr. 2 h)
     */
    @Test
    fun `Validierungen weisen Objekt- und Beziehungsbefehle ab und stehen mit ihrem Stand im Audit`() {
        MutationRightsFixture(url, "validation-rules", archive.archive()).use { test ->
            test.activate("1", null)
            test.installCalculation()
            test.activateBytes(nameRule("1", "verboten"))
            test.activateBytes(OTHER_LINK_RULE)
            val seen = test.auditDrafts().size
            fun later() = test.auditDrafts().drop(seen).filter { it.objectRef.kind != "RULE_PACKAGE" }

            assertEquals(2L, test.app.commands.update(test.context, test.update()).version)
            val policy = entry("mutation-policy", "1")
            val passed = listOf(entry("check-link", "1"), entry("check-name", "1"), entry("check-name", "1"), policy)
            assertEquals(setOf("OBJECT_UPDATE", "RELATION_CREATE"), later().map { it.action }.toSet())
            assertEquals(setOf(passed), later().map { it.evaluations }.toSet())

            val nameDenied = nameDenied("1")
            test.rejected("OBJECT_UPDATE", listOf(linkDenied) + nameDenied, listOf(entry("check-link", "1", "link"),
                entry("check-name", "1", "alias"), entry("check-name", "1", "name"), policy)) {
                test.app.commands.update(test.context, rename("rename-denied", test, 2, "verboten")
                    .copy(addRelations = listOf(RelationAddition(OTHER_LINK, test.otherIdentity))))
            }
            test.rejected("RELATION_CREATE", listOf(linkDenied),
                listOf(entry("check-link", "1", "link"), entry("check-name", "1"), entry("check-name", "1"), policy)) {
                test.app.commands.createRelation(
                    test.context, RelationCreation("link-denied", OTHER_LINK, test.probe, test.otherIdentity),
                )
            }
            val earlier = test.auditRows()

            // Der neue Stand verbietet den gespeicherten Namen; das berechnete Attribut steht noch aus.
            test.activateBytes(nameRule("2", "nachher"))
            test.drainCalculations()
            assertEquals(TypedValue.Text("nachher") to false, test.summary(test.probe))
            val writeBack = test.auditDrafts().last { it.actor.principalId == "recalculation" }
            assertEquals(test.probe.toString(), writeBack.objectRef.id)
            assertTrue(writeBack.evaluations.orEmpty().none { it.packageId.startsWith("check-") })

            val link = checkNotNull(test.state().relation)
            test.rejected("RELATION_DELETE", nameDenied("2"), listOf(entry("check-link", "1"),
                entry("check-name", "2", "alias"), entry("check-name", "2", "name"), policy)) {
                test.app.commands.deleteRelation(
                    test.context, RelationDeletion("unlink-denied", LINK, link.relationId, link.version),
                )
            }
            val version = checkNotNull(test.versionOf(TYPE, test.probe))
            test.app.commands.update(test.context, rename("rename", test, version, "verboten"))
            assertEquals(
                listOf(entry("check-link", "1"), entry("check-name", "2"), entry("check-name", "2"), policy),
                test.auditDrafts().last().evaluations,
            )
            assertEquals(earlier, test.auditRows().take(earlier.size))
            val stored = test.auditRows().joinToString()
            for (value in listOf("verboten", "nachher", "vorher")) assertTrue(value !in stored, value)
        }
    }

    /**
     * Die Regel verlangt die Beziehung [LINK]; sie besteht und ruht ab dem Ruheeintrag der Identitätsverwaltung.
     *
     * @spec SPEC-340 Nr. 3 d) (2)
     */
    @Test
    fun `eine ruhende Beziehung aus der Identitaetsverwaltung zaehlt an der Komposition als fehlend`() {
        MutationRightsFixture(url, "validation-dormant", archive.archive()).use { test ->
            test.activate("1", null)
            assertEquals(2L, test.app.commands.update(test.context, test.update()).version)
            test.activateBytes(LINK_REQUIRED)
            assertEquals(3L, test.app.commands.update(test.context, rename("active", test, 2, "aktiv")).version)
            test.dormantLink()
            test.rejected("OBJECT_UPDATE", listOf(RuleRejection("check-required", "1", "required", "LinkRequired")),
                listOf(entry("check-required", "1", "required"), entry("mutation-policy", "1"))) {
                test.app.commands.update(test.context, rename("dormant", test, 3, "ruhend"))
            }
        }
    }

    /**
     * Die Regel verlangt die Beziehung [LINK]. Anlage, Ändern mit neuer Beziehung und `createRelation` gelingen zur
     * aktiven Identität; zur ausgetretenen ruht dieselbe Beziehung ab ihrer Anlage, und jeder Befehl wird abgewiesen.
     *
     * @spec SPEC-461 Nr. 3 a) eine angelegte Beziehung, die ab ihrer Anlage ruht
     * @spec SPEC-340 Nr. 1 und Nr. 3 d) (2)
     * @spec SPEC-341 Nr. 1 f)
     */
    @Test
    fun `eine neue Beziehung zu einer ausgetretenen Identitaet zaehlt ab ihrer Anlage als fehlend`() {
        MutationRightsFixture(url, "validation-resting", archive.archive()).use { test ->
            test.activate("1", null)
            test.activateBytes(LINK_REQUIRED)
            val commands = test.app.commands
            val target = listOf(RelationAddition(LINK, test.otherIdentity))
            val name = mapOf("name" to TypedValue.Text("neu"))
            fun writes(run: String): List<Pair<String, () -> Unit>> {
                val changed = test.seedProbe("ändern")
                val linked = test.seedProbe("verknüpfen")
                return listOf(
                    "OBJECT_CREATE" to {
                        commands.create(test.context, ObjectCreation("$run-create", TYPE, name, relations = target))
                    },
                    "OBJECT_UPDATE" to {
                        commands.update(test.context,
                            ObjectUpdate("$run-update", TYPE, changed, 1, name, addRelations = target))
                    },
                    "RELATION_CREATE" to {
                        commands.createRelation(test.context,
                            RelationCreation("$run-link", LINK, linked, test.otherIdentity))
                    },
                )
            }
            for ((_, write) in writes("active")) write()

            test.otherIdentityLeft()
            for ((action, write) in writes("left")) {
                test.rejected(action, listOf(RuleRejection("check-required", "1", "required", "LinkRequired")),
                    listOf(entry("check-required", "1", "required"), entry("mutation-policy", "1")), write)
            }
        }
    }

    /**
     * Fünf Prozesse mit je einem Befehl auf den Prüftyp, ausgelöst von derselben Änderung. Jeder Relationsbefehl hat
     * ein eigenes Quellobjekt, weil die Prozesse in beliebiger Folge laufen und [LINK] höchstens ein Ziel zulässt. Der
     * erste Stand der Validierungen verbietet allein die Ergebnisse der Befehle: Jede Instanz endet nach dem einen
     * Versuch in `FAILED` und schreibt nichts. Der zweite verbietet allein den Stand davor: Dieselben Befehle wirken.
     * Das Audit nennt je Befehl den Stand mit bzw. ohne Treffer, Prozess und Paket, aber keinen geschriebenen Wert.
     *
     * @spec SPEC-461 Nr. 3 a) und d) am neuen Stand, auch durch einen Prozess
     * @spec SPEC-401 Nr. 3 e)
     * @spec SPEC-123 Ausgewertete Regeln a) bis c)
     */
    @Test
    fun `Prozessbefehle wirken am zugelassenen neuen Stand und weisen am verletzten ab`() {
        MutationRightsFixture(url, "validation-process", archive.archive()).use { test ->
            val stock = processStock(test)
            val (own, other) = test.actorIdentity to test.otherIdentity
            fun trigger(value: String): List<AuditEventDraft> {
                val seen = test.auditDrafts().size
                test.updateIdentity(other, "x_department", value, "trigger-$value", test.context)
                test.drainProcesses()
                return test.auditDrafts().drop(seen).filter { it.actor.principalId == "process" }
            }
            fun evaluated(events: List<AuditEventDraft>) = events.groupBy({ it.action }) { event ->
                event.evaluations.orEmpty().filter { it.packageId == "check-process" }.flatMap { it.matchedRuleIds }
            }.mapValues { (_, matched) -> matched.sortedBy { "$it" } }

            test.activateBytes(stock.validation("1", after = true))
            val names = test.probeNames()
            val denied = trigger("eins")
            assertEquals(setOf("REJECTED" to "VALIDATION_RULE_REJECTED"),
                denied.map { it.outcome to it.reasonCode }.toSet())
            assertEquals(mapOf(
                "OBJECT_CREATE" to listOf(listOf("name")), "OBJECT_UPDATE" to listOf(listOf("name")),
                "RELATION_CREATE" to listOf(listOf("mit"), listOf("mit")), "RELATION_DELETE" to listOf(listOf("ohne")),
            ), evaluated(denied))
            assertEquals(List(5) { "FAILED" }, test.commandInstances(other))
            assertEquals(names, test.probeNames())
            assertEquals(listOf(emptyList(), listOf(own), listOf(own)), stock.links(test))

            test.activateBytes(stock.validation("2", after = false))
            val executed = trigger("zwei")
            assertEquals(setOf("EXECUTED"), executed.map { it.outcome }.toSet())
            assertEquals(mapOf(
                "OBJECT_CREATE" to 1, "OBJECT_UPDATE" to 1, "RELATION_CREATE" to 2, "RELATION_DELETE" to 2,
            ), executed.groupingBy { it.action }.eachCount())
            assertEquals(setOf(emptyList<String>()), evaluated(executed).values.flatten().toSet())
            assertEquals(setOf(3), executed.map { event ->
                event.evaluations.orEmpty().count { it.packageId == "check-process" }
            }.toSet())
            assertEquals(List(5) { "COMPLETED" } + List(5) { "FAILED" }, test.commandInstances(other))
            assertEquals(TypedValue.Text("geändert"), test.probeNames()[stock.probe])
            assertEquals(names.size + 1, test.probeNames().size)
            assertEquals(listOf(listOf(other), emptyList(), listOf(other)), stock.links(test))

            assertEquals(setOf(Triple("system", "process-commands", "1")), (denied + executed)
                .map { Triple(it.actor.issuer, it.rulePackageId, it.rulePackageVersion) }.toSet())
            val stored = test.auditRows().joinToString()
            for (value in listOf("angelegt", "geändert")) assertTrue(value !in stored, value)
        }
    }

    /**
     * Der gespeicherte Stand der Validierung passt nach dem Auslöser nicht mehr zu seinem Digest; eine weitere Replik,
     * die ihn noch nicht geladen hat, führt die Schritte aus. Kein Befehl wirkt; je Befehl steht die Ladeabweisung im
     * Audit.
     *
     * @spec SPEC-041 i)
     * @spec SPEC-461 Nr. 3 a)
     */
    @Test
    fun `ein nicht ladbarer Stand der Validierung laesst keinen Prozessbefehl wirken`() {
        MutationRightsFixture(url, "validation-process-load", archive.archive()).use { test ->
            val stock = processStock(test)
            test.activateBytes(stock.validation("1", after = false))
            test.updateIdentity(test.otherIdentity, "x_department", "eins", "trigger-eins", test.context)
            val names = test.probeNames()
            val links = stock.links(test)
            val seen = test.auditDrafts().size
            test.corruptPackage("check-process")
            test.replica().use(test::drainProcesses)

            assertEquals(List(5) { "FAILED" }, test.commandInstances(test.otherIdentity))
            assertEquals(names, test.probeNames())
            assertEquals(links, stock.links(test))
            assertEquals(List(5) { Triple("REJECTED", "RULE_PACKAGE_INTEGRITY_FAILED", "check-process") },
                test.auditDrafts().drop(seen).filter { it.ruleApproval != null }
                    .map { Triple(it.outcome, it.reasonCode, it.objectRef.id) })
        }
    }

    /** Prüfobjekte der fünf Befehle aus [processCommands]; [own] und [other] sind die Ziele ihrer Beziehungen. */
    private inner class ProcessStock(
        val probe: UUID, private val sources: List<UUID>, private val own: UUID, private val other: UUID,
    ) {
        fun links(test: MutationRightsFixture) = sources.map(test::probeLinks)

        /** Verbietet je Befehl den Stand nach ihm, bei [after] falsch den davor. */
        fun validation(version: String, after: Boolean): ByteArray {
            val (unlinked, linked, replaced) = sources
            val name = if (after) or(named("angelegt"), named("geändert")) else named("vorher")
            val target = attr("${'$'}id", LINK)
            fun missing(source: UUID) = and(isObject(source), """{"op":"isNull","args":[$target]}""")
            fun linkedTo(source: UUID, end: UUID) = and(isObject(source), equal(target, uuid(end)))
            val with = if (after) or(linkedTo(unlinked, other), linkedTo(replaced, other))
                else or(linkedTo(linked, own), linkedTo(replaced, own))
            val rules = mapOf("mit" to with, "name" to name, "ohne" to missing(if (after) linked else unlinked))
            return """
                {"formatVersion":"1","packageId":"check-process","version":"$version","schemaRefs":["$TYPE","identity"],
                 "rules":[${rules.entries.joinToString { (id, condition) ->
                """{"ruleId":"$id","typeId":"$TYPE","when":$condition,"effect":{"kind":"REJECT","code":"Denied"}}"""
            }}]}
            """.trimIndent().toByteArray()
        }

        private fun isObject(id: UUID) = equal(attr("${'$'}id"), uuid(id))
        private fun named(value: String) = equal(attr("name"), text(value))
        private fun and(first: String, second: String) = """{"op":"and","args":[$first,$second]}"""
        private fun or(first: String, second: String) = """{"op":"or","args":[$first,$second]}"""
        
        /** Gleichheit mit dem Text bzw. der UUID [second]; ohne [first] nicht erfüllt statt ohne Ergebnis. */
        private fun equal(first: String, second: String): String {
            val missing = if ("UUID" in second) uuid(UUID(0, 0)) else text("")
            return """{"op":"eq","args":[{"op":"coalesce","args":[$first,$missing]},$second]}"""
        }

        private fun attr(name: String, vararg path: String): String {
            val steps = if (path.isEmpty()) "" else path.joinToString(",", ",\"path\":[", "]") { "\"$it\"" }
            return """{"op":"attr","source":"resource","name":"$name"$steps}"""
        }
    }

    private fun processStock(test: MutationRightsFixture): ProcessStock {
        test.activateBytes(MutationRightsModel.background())
        val probe = test.seedProbe("vorher")
        val (own, other) = test.actorIdentity to test.otherIdentity
        val sources = List(3) { test.seedProbe("quelle") }
        val (unlinked, linked, replaced) = sources
        test.seedRelation(LINK, linked, own)
        test.seedRelation(LINK, replaced, own)
        test.activateBytes(processCommands(mapOf(
            "CREATE_OBJECT" to name("angelegt"),
            "UPDATE_OBJECT" to """"objectId":${uuid(probe)},${name("geändert")}""",
            "CREATE_RELATION" to ends(unlinked, other),
            "DELETE_RELATION" to ends(linked, own),
            "REPLACE_RELATION" to """"previousTargetId":${uuid(own)},${ends(replaced, other)}""",
        )))
        return ProcessStock(probe, sources, own, other)
    }

    private fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

    private fun uuid(value: UUID) = """{"op":"literal","type":"UUID","value":"$value"}"""

    private fun name(value: String) = """"typeId":${text(TYPE)},"properties":{"name":${text(value)}}"""

    private fun ends(source: UUID, target: UUID) =
        """"relationTypeId":${text(LINK)},"sourceId":${uuid(source)},"targetId":${uuid(target)}"""

    /** Je Befehlsart aus [commands] ein Prozess mit einem Versuch, ausgelöst von `ObjectChanged.v2` einer Identität. */
    private fun processCommands(commands: Map<String, String>): ByteArray {
        val processes = commands.entries.joinToString { (command, fields) ->
            """
            {"id":"$COMMAND_PROCESS${command.lowercase()}",
             "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity","change":"UPDATED"},
             "retryPolicy":{"maxAttempts":"1"},
             "steps":[{"stepId":"befehl","type":"APPLY_COMMAND","commandType":"$command","fields":{$fields}}]}
            """.trimIndent()
        }
        return """
            {"formatVersion":"1","packageId":"process-commands","version":"1","schemaRefs":["$TYPE","identity"],
             "rules":[],"processes":[$processes]}
        """.trimIndent().toByteArray()
    }

    private fun MutationRightsFixture.commandInstances(subject: UUID) = instances(COMMAND_PROCESS, subject)

    /** Weist mit [rejections] in dieser Folge ab, hinterlässt genau ein Ereignis und keine andere geänderte Zeile. */
    private fun MutationRightsFixture.rejected(
        action: String, rejections: List<RuleRejection>, evaluations: List<AuditEvaluation>, work: () -> Unit,
    ) {
        val rows = rowsOutsideAudit()
        val audited = auditDrafts().size
        val failure = assertThrows<ValidationRulesRejected> { work() }
        assertEquals(rejections, failure.rejections)
        assertEquals(rows, rowsOutsideAudit())
        val event: AuditEventDraft = auditDrafts().drop(audited).single()
        assertEquals(listOf(action, "REJECTED", ErrorCode.VALIDATION_RULE_REJECTED.name),
            listOf(event.action, event.outcome, event.reasonCode))
        assertEquals(evaluations, event.evaluations)
    }

    private fun rename(id: String, test: MutationRightsFixture, version: Long, name: String) =
        ObjectUpdate(id, TYPE, test.probe, version, mapOf("name" to TypedValue.Text(name)))

    private fun entry(packageId: String, version: String, vararg matched: String) =
        AuditEvaluation(packageId, version, matchedRuleIds = matched.toList())

    private val linkDenied = RuleRejection("check-link", "1", "link", "LinkDenied")

    private fun nameDenied(version: String) =
        listOf("alias", "name").map { RuleRejection("check-name", version, it, "NameDenied") }

    /** Zwei Regeln mit gleicher Bedingung; das Paket nennt sie entgegen der Folge ihrer Kennungen. */
    private fun nameRule(version: String, forbidden: String) = """
        {"formatVersion":"1","packageId":"check-name","version":"$version","schemaRefs":["$TYPE"],
         "rules":[${listOf("name", "alias").joinToString { nameCheck(it, forbidden) }}]}
    """.trimIndent().toByteArray()

    private fun nameCheck(ruleId: String, forbidden: String) = """
        {"ruleId":"$ruleId","typeId":"$TYPE","when":{"op":"eq","args":[
         {"op":"attr","source":"resource","name":"name"},{"op":"literal","type":"TEXT","value":"$forbidden"}]},
         "effect":{"kind":"REJECT","code":"NameDenied"}}
    """.trimIndent()

    private companion object {
        /** Beginn der Kennungen aus [processCommands]. */
        const val COMMAND_PROCESS = "befehl_"

        /** Verlangt eine Beziehung [LINK]. */
        val LINK_REQUIRED = """
            {"formatVersion":"1","packageId":"check-required","version":"1","schemaRefs":["$TYPE","identity"],
             "rules":[{"ruleId":"required","typeId":"$TYPE","when":{"op":"isNull","args":[
               {"op":"attr","source":"resource","name":"x_given_name","path":["$LINK"]}]},
               "effect":{"kind":"REJECT","code":"LinkRequired"}}]}
        """.trimIndent().toByteArray()

        /** Verbietet jede Beziehung [OTHER_LINK]. */
        val OTHER_LINK_RULE = """
            {"formatVersion":"1","packageId":"check-link","version":"1","schemaRefs":["$TYPE","identity"],
             "rules":[{"ruleId":"link","typeId":"$TYPE","when":{"op":"exists","args":[
               {"op":"attr","source":"resource","name":"x_given_name","path":["$OTHER_LINK"]}]},
               "effect":{"kind":"REJECT","code":"LinkDenied"}}]}
        """.trimIndent().toByteArray()
    }
}
