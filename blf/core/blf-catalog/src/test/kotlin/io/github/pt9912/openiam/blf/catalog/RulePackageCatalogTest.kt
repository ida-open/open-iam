package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.snapshot.SnapshotForm
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.rules.RuleChecker
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RulePackageCatalogTest {
    /**
     * @spec SPEC-462 Nr. 2 a)
     * @spec SPEC-457 Nr. 3
     */
    @Test
    fun `ohne Teilnehmer nimmt die Übergabe deklarierte Auslöser mit und ohne Objektfilter an`() {
        val file = """{"formatVersion":"1","packageId":"signal","version":"1","schemaRefs":["identity"],
            "processes":[{"id":"fest","trigger":{"eventType":"Signal.v1","typeId":"identity"},
              "steps":[{"type":"WAIT_FOR_TIMER","stepId":"zeit","durationSeconds":"60"}]},
            {"id":"offen","trigger":{"eventType":"Signal.v1"},
              "steps":[{"type":"WAIT_FOR_TIMER","stepId":"zeit","durationSeconds":"60"}]}]}""".toByteArray()
        val accepted = submit(file).stand
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            catalog.activate(context(), accepted.packageId, accepted.version, accepted.digest)
        })
        fixture.read { tx -> assertEquals(emptyList<RuleStand>(), catalog.activeStands(tx, tenant)) }
    }

    /**
     * @spec SPEC-005 Nr. 5 d)
     * @spec SPEC-457 Nr. 3
     */
    @Test
    fun `der abgelöste Stand liefert keine Kante mehr und die Abweisung lässt das Paket im Entwurf`() {
        val declared = listOf("A.v1", "B.v1").map { EventTypeDeclaration(it, true) }
        val bound = fixture.catalog(declarations = ProcessDeclarations(emptyList(), declared))
        fun draft(name: String, from: String, to: String, owner: TenantId = tenant): RuleStand {
            val file = """{"formatVersion":"1","packageId":"$name","version":"1","processes":[
                {"id":"$name","trigger":{"eventType":"$from"},
                 "steps":[{"type":"EMIT_EVENT","stepId":"s","eventType":"$to"}]}]}""".toByteArray()
            val approval = fixture.approval(file, scope = TransactionScope.Tenant(owner))
            return bound.submit(context().copy(tenantId = owner.value), file, approval).stand
        }
        val first = draft("eins", "A.v1", "B.v1")
        val second = draft("zwei", "B.v1", "A.v1")
        fun publish(stand: RuleStand) = bound.activate(context(), stand.packageId, stand.version, stand.digest)
        publish(first)
        val other = TenantId("b")
        fixture.tenantStates += other to TenantState.ACTIVE
        val foreign = draft("zwei", "B.v1", "A.v1", other)
        bound.activate(context().copy(tenantId = other.value), foreign.packageId, foreign.version, foreign.digest)
        fixture.read(TransactionScope.Tenant(other)) { tx -> assertEquals(listOf(foreign), bound.activeStands(tx, other)) }
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { publish(second) })
        assertEquals("PROCESS_DEFINITION_INVALID", fixture.audit.last().reasonCode)
        fixture.read { tx -> assertEquals(listOf(first), bound.activeStands(tx, tenant)) }
        val fresh = """{"formatVersion":"1","packageId":"eins","version":"2"}""".toByteArray()
        publish(bound.submit(context(), fresh, fixture.approval(fresh)).stand)
        publish(second)
        fixture.read { tx -> assertEquals(second, bound.activeStands(tx, tenant).single { it.packageId == "zwei" }) }
    }

    private val fixture = CatalogFixture()
    private val tenant = fixture.tenant
    private val records = fixture.records
    private val catalog = fixture.catalog()

    private fun context(vararg permissions: String = arrayOf("rulepackage.submit", "rulepackage.activate")) = fixture.context(*permissions)

    private fun pkg(packageId: String = "anzeige", version: String = "1", target: String = "display_name", source: String = "given_name") =
        fixture.pkg(packageId, version, target, source)

    private fun submit(file: ByteArray, context: SecurityContext = context()) = catalog.submit(context, file, fixture.approval(file))

    /**
     * @spec SPEC-043 e) Empfang und Aktivierung prüfen die aktuelle Tiefe, der aktive Stand bleibt lesbar
     * @spec SPEC-006 bei der Tiefe eins ist ein Blatt erlaubt
     */
    @Test
    fun `nach dem Senken bleiben aktive Ausdrücke lesbar und die Aktivierung prüft erneut`() {
        val regular = pkg()
        val accepted = submit(regular).stand
        val submitted = submit(pkg(version = "2")).stand
        catalog.activate(context(), accepted.packageId, accepted.version, accepted.digest)
        val strict = fixture.catalog(maxDepth = 1)
        val file = pkg(version = "3")
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, code { strict.submit(context(), file, fixture.approval(file)) })
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code {
            strict.activate(context(), submitted.packageId, submitted.version, submitted.digest)
        })
        fixture.read { tx ->
            assertEquals(accepted, strict.activeStands(tx, tenant).single())
            assertEquals(accepted, strict.standContent(tx, tenant, accepted.packageId, accepted.version)?.stand)
        }
    }

    /** @spec SPEC-043 Bei einer Prozessdefinition entscheidet auch die Tiefe eines Befehlsfelds. */
    @Test
    fun `die Feldtiefe gilt bei Uebergabe und bei Aktivierung eines Befehls`() {
        val attr = """{"op":"attr","source":"resource","name":"given_name"}"""
        val step = createNote.replace(
            """{"op":"literal","type":"TEXT","value":"Anna"}""", """{"op":"coalesce","args":[$attr,$attr]}""",
        )
        val file = noteCreationPlan(step, checkNote, noteBranch("END"))
        val regular = fixture.catalog(declarations = createDeclaration)
        val strict = fixture.catalog(declarations = createDeclaration, maxDepth = 1)
        val approved = fixture.approval(file)
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { strict.submit(context(), file, approved) })
        val stand = regular.submit(context(), file, approved).stand
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            strict.activate(context(), stand.packageId, stand.version, stand.digest)
        })
    }

    private fun code(block: () -> Unit) = fixture.code(block)

    /**
     * @spec SPEC-041 f), g) (1) und h)
     * @spec SPEC-027
     * @spec SPEC-008 Paketstände führen ihren Lifecycle. Die kanonische Schemaform enthält kein Feld `status`.
     */
    @Test
    fun `Uebergabe vergibt sequence und speichert, Aktivierung macht den Stand aktiv`() {
        val snapshot = checkNotNull(catalog.snapshot("identity"))
        val form = SnapshotForm.canonical(snapshot)
        assertFalse((JsonReader.read(form) as Map<*, *>).containsKey("status"))

        val first = submit(pkg()).stand
        assertEquals(first, submit(pkg()).stand)
        val second = submit(pkg(version = "2")).stand
        assertEquals(listOf(1L, 2L), listOf(first.sequence, second.sequence))

        fun key(stand: RuleStand) = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
        fun assertLifecycle(firstStatus: String, secondStatus: String) {
            val stored = records.rows.getValue(tenant to RulePackageCatalog.LIFECYCLE)
            assertEquals(
                mapOf(key(first) to TypedValue.Text(firstStatus), key(second) to TypedValue.Text(secondStatus)),
                stored.mapValues { (_, record) -> record.fields["status"] },
            )
            assertEquals(form, SnapshotForm.canonical(checkNotNull(catalog.snapshot("identity"))))
        }

        fixture.read { tx -> assertEquals(emptyList<Any>(), catalog.activeStands(tx, tenant)) }
        assertLifecycle("DRAFT", "DRAFT")
        catalog.activate(context(), "anzeige", "1", first.digest)
        assertLifecycle("PUBLISHED", "DRAFT")
        fixture.read { tx -> assertEquals(listOf(first), catalog.activeStands(tx, tenant)) }
        catalog.activate(context(), "anzeige", "2", second.digest)
        fixture.read { tx ->
            assertEquals(listOf(second), catalog.activeStands(tx, tenant))
            assertEquals(first, catalog.standContent(tx, tenant, "anzeige", "1")!!.stand)
        }
        assertLifecycle("RETIRED", "PUBLISHED")
        assertEquals(List(5) { "EXECUTED" }, fixture.audit.map { it.outcome })
        assertEquals(ErrorCode.RULE_PACKAGE_SUPERSEDED, code { catalog.activate(context(), "anzeige", "1", first.digest) })
        fixture.read { tx -> assertEquals(listOf(second), catalog.activeStands(tx, tenant)) }
        assertLifecycle("RETIRED", "PUBLISHED")
    }

    /** @spec SPEC-440 Nr. 6 g) Exakte Sequenz aktivierter regulärer Paketstände ohne Inhaltsladen. */
    @Test
    fun `Sequenzmetadaten tragen nur den exakt bezeichneten aktivierten Stand`() {
        val first = submit(pkg()).stand
        val second = submit(pkg(version = "2")).stand
        fun sequence(stand: RuleStand): Long? = fixture.read { tx ->
            catalog.activatedSequence(tx, tenant, stand.packageId, stand.version, stand.digest)
        }
        assertEquals(null, sequence(first))
        assertEquals(null, sequence(second))
        catalog.activate(context(), first.packageId, first.version, first.digest)
        assertEquals(first.sequence, sequence(first))
        assertEquals(null, sequence(second))
        catalog.activate(context(), second.packageId, second.version, second.digest)
        assertEquals(first.sequence, sequence(first))
        assertEquals(second.sequence, sequence(second))
        assertEquals(null, sequence(first.copy(packageId = "anderes")))
        assertEquals(null, sequence(first.copy(version = "3")))
        assertEquals(null, sequence(first.copy(digest = second.digest)))
        val other = TenantId("anderer")
        fixture.unitOfWork.execute(TransactionScope.Tenant(other)) { tx ->
            assertEquals(null, catalog.activatedSequence(tx, other, first.packageId, first.version, first.digest))
            assertThrows<ScopeViolation> { catalog.activatedSequence(tx, tenant, first.packageId, first.version, first.digest) }
        }
        val key = listOf(first.packageId, first.version, first.digest).map { TypedValue.Text(it) }
        val table = tenant to RulePackageCatalog.RECEIPT
        val before = records.rows.getValue(table)
        val receipt = before.getValue(key)
        val unavailable = Record(receipt.fields + ("content" to TypedValue.Text("{}")))
        records.rows = records.rows + (table to (before + (key to unavailable)))
        val auditBefore = fixture.audit.toList()
        assertEquals(first.sequence, sequence(first))
        assertEquals(auditBefore, fixture.audit)
        fixture.read { tx ->
            assertThrows<RejectedRulePackageLoad> { catalog.standContent(tx, tenant, first.packageId, first.version) }
        }
        records.rows = records.rows + (table to before.filterKeys { it != key })
        assertEquals(null, sequence(first))
    }

    /**
     * @spec SPEC-041 h)

     * @spec SPEC-463 Nr. 1 und Nr. 2
     * @spec SPEC-461 Nr. 2
     * @spec SPEC-011
     * @spec SPEC-460 Nr. 5
     */
    @Test
    fun `ein fehlerhaftes Paket wird abgewiesen, ohne dass etwas gespeichert wird, und die Abweisung ist erfasst`() {
        val broken = listOf(
            pkg().decodeToString().replace("\"version\": \"1\"", "\"version\": 1").toByteArray() to ErrorCode.RULE_PACKAGE_REJECTED,
            pkg(source = "unknown") to ErrorCode.RULE_PACKAGE_REJECTED,
            pkg(target = "given_name") to ErrorCode.RULE_PACKAGE_REJECTED,
            pkg(target = "display_name", source = "display_name") to ErrorCode.RULE_CYCLE_DETECTED,
            "{\"packageId\": \"a b\"}".toByteArray() to ErrorCode.RULE_PACKAGE_REJECTED,
        )
        assertEquals(broken.map { it.second }, broken.map { (file, _) -> code { submit(file) } })
        assertEquals(0, fixture.stored())
        assertEquals(List(5) { "REJECTED" }, fixture.audit.map { it.outcome })
        assertEquals(broken.map { it.second.name }, fixture.audit.map { it.reasonCode })
        assertEquals(listOf("", "anzeige", "anzeige", "anzeige", ""), fixture.audit.map { it.objectRef.id })
    }

    /** `identity` mit dem Attribut `secret` der Art [kind]. */
    private fun withSecret(kind: Pseudonymization) = CatalogFixture.IDENTITY.copy(
        propertyDefinitions = CatalogFixture.IDENTITY.propertyDefinitions +
            PropertyDefinition("secret", DataType.TEXT, pseudonymization = kind),
    )

    /** Version 2 von `anzeige` mit [value] als `display_name` bzw., mit [process], als Feld eines Befehls. */
    private fun secretUse(value: String, process: Boolean = false): ByteArray {
        val body = if (process) """"processes":[{"id":"copy",
            "trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
            "steps":[{"stepId":"create","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT",
              "fields":{"typeId":{"op":"literal","type":"TEXT","value":"identity"},
                "properties":{"given_name":$value}}}]}]"""
        else """"rules":[{"ruleId":"r","typeId":"identity","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"display_name","value":$value}}]"""
        return """{"formatVersion":"1","packageId":"anzeige","version":"2","schemaRefs":["identity"],$body}"""
            .toByteArray()
    }

    /**
     * Neben dem aktiven Vorgänger wird jede unzulässige Verwendung bei der Übergabe abgewiesen, und ebenso bei der
     * Aktivierung, wenn das Attribut bei der Übergabe noch nicht pseudonymisiert war. Datensätze und aktiver Stand
     * bleiben gleich, jede Abweisung ist erfasst.
     *
     * @spec SPEC-238 Nr. 1 Abweisung bei der Veröffentlichung
     * @spec LH-FA-33 Boundary (Regeln) · zweites Paket abgewiesen, der gültige Stand bleibt aktiv
     * @spec SPEC-041 h) Audit der abgewiesenen Übergabe und Aktivierung
     */
    @Test
    fun `unzulaessige Verwendung eines pseudonymisierten Attributs scheitert bei Uebergabe und Aktivierung`() {
        val plain = fixture.catalog(declarations = createDeclaration, identity = withSecret(Pseudonymization.NONE))
        val secret = """{"op":"attr","source":"resource","name":"secret"}"""
        val literal = """{"op":"literal","type":"TEXT","value":"x"}"""
        val files = listOf(
            secretUse("""{"op":"concat","args":[$secret,$literal]}""") to ErrorCode.RULE_PACKAGE_REJECTED,
            secretUse("""{"op":"lower","args":[$secret]}""") to ErrorCode.RULE_PACKAGE_REJECTED,
            secretUse("""{"op":"toText","args":[{"op":"eq","args":[$secret,$literal]}]}""") to
                ErrorCode.RULE_PACKAGE_REJECTED,
            secretUse(secret) to ErrorCode.RULE_PACKAGE_REJECTED,
            secretUse(secret, process = true) to ErrorCode.PROCESS_DEFINITION_INVALID,
        )
        val predecessor = plain.submit(context(), pkg(), fixture.approval(pkg())).stand
        plain.activate(context(), predecessor.packageId, predecessor.version, predecessor.digest)
        for (kind in listOf(Pseudonymization.DETERMINISTIC, Pseudonymization.TOKENIZED)) {
            val bound = fixture.catalog(declarations = createDeclaration, identity = withSecret(kind))
            fun assertRejected(expected: ErrorCode, work: () -> Unit) {
                val (rows, events) = records.rows to fixture.audit.size
                assertEquals(expected, code(work), "$kind")
                assertEquals(rows, records.rows, "$kind")
                assertEquals(listOf("REJECTED" to expected.name),
                    fixture.audit.drop(events).map { it.outcome to it.reasonCode }, "$kind")
                fixture.read { tx -> assertEquals(listOf(predecessor), bound.activeStands(tx, tenant)) }
            }
            for ((file, expected) in files) {
                assertRejected(expected) { bound.submit(context(), file, fixture.approval(file)) }
            }
            for ((file, expected) in files) {
                val draft = plain.submit(context(), file, fixture.approval(file)).stand
                assertRejected(expected) { bound.activate(context(), draft.packageId, draft.version, draft.digest) }
            }
        }
    }

    private fun assignmentObserver() = """
        {"formatVersion": "1", "packageId": "observe", "version": "1", "schemaRefs": ["identity"],
         "rules": [{"ruleId": "check", "typeId": "identity",
           "effect": {"kind": "DECIDE", "decision": "OK", "explanation": "test"}}],
         "processes": [{"id": "observe", "trigger": {"eventType": "RoleAssignmentChanged.v1"},
           "steps": [{"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "check"}]}]}
    """.trimIndent().toByteArray()

    /**
     * @spec SPEC-457 Nr. 3
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-005 Nr. 2
     */
    @Test
    fun `ein gebundener Prozesskern weist ein Rollenereignis ohne Erzeuger bei Uebergabe ab`() {
        val bound = fixture.catalog(declarations = ProcessDeclarations(emptyList()))
        val file = assignmentObserver()

        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { bound.submit(context(), file, fixture.approval(file)) })
        assertEquals(0, fixture.stored())
        val event = fixture.audit.single()
        assertEquals(listOf("REJECTED", "PROCESS_DEFINITION_INVALID"), listOf(event.outcome, event.reasonCode))
    }

    /**
     * @spec SPEC-440 Nr. 6 g)
     * @spec SPEC-457 Nr. 3
     */
    @Test
    fun `ohne Prozesskern wird der Entwurf angenommen und seine Aktivierung abgewiesen`() {
        val stand = submit(assignmentObserver()).stand

        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            catalog.activate(context(), stand.packageId, stand.version, stand.digest)
        })
        fixture.read { tx -> assertEquals(emptyList<Any>(), catalog.activeStands(tx, tenant)) }
        assertEquals(listOf("EXECUTED" to null, "REJECTED" to "PROCESS_DEFINITION_INVALID"),
            fixture.audit.map { it.outcome to it.reasonCode })
    }

    /**
     * @spec SPEC-457 Nr. 3
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `Aktivierung prueft die Ereignisbindung eines ohne Prozesskern entgegengenommenen Entwurfs`() {
        val stand = submit(assignmentObserver()).stand
        val bound = fixture.catalog(declarations = ProcessDeclarations(emptyList()))

        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            bound.activate(context(), stand.packageId, stand.version, stand.digest)
        })
        fixture.read { tx -> assertEquals(emptyList<Any>(), catalog.activeStands(tx, tenant)) }
    }

    /** @spec SPEC-005 Nr. 2 Eindeutigkeit der aktiven Prozesskennungen im Mandanten; Fehler mit Audit */
    @Test
    fun `Aktivierung prueft Prozesskennungen paketuebergreifend`() {
        val bound = fixture.catalog(declarations = ProcessDeclarations(
            emptyList(), listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", false)),
        ))
        val first = assignmentObserver()
        val other = String(first, Charsets.UTF_8).replace("\"packageId\": \"observe\"", "\"packageId\": \"other\"")
            .toByteArray()
        val a = bound.submit(context(), first, fixture.approval(first)).stand
        val b = bound.submit(context(), other, fixture.approval(other)).stand
        bound.activate(context(), a.packageId, a.version, a.digest)

        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            bound.activate(context(), b.packageId, b.version, b.digest)
        })
        fixture.read { tx -> assertEquals(listOf(a), bound.activeStands(tx, tenant)) }
        assertEquals("PROCESS_DEFINITION_INVALID", fixture.audit.last().reasonCode)
        assertEquals("REJECTED", fixture.audit.last().outcome)

        val removed = """{"formatVersion":"1","packageId":"observe","version":"2"}""".toByteArray()
        val c = bound.submit(context(), removed, fixture.approval(removed)).stand
        bound.activate(context(), c.packageId, c.version, c.digest)
        bound.activate(context(), b.packageId, b.version, b.digest)
        fixture.read { tx -> assertEquals(listOf(c, b).sortedBy { it.packageId }, bound.activeStands(tx, tenant)) }
    }

    /** @spec SPEC-005 Nr. 7 a) Alle aktiven Pakete gehören zur Publikationsprüfung. */
    @Test
    fun `Publikation prueft fremde Definitionen ueber vollstaendige State-Seiten`() {
        val bound = fixture.catalog(declarations = ProcessDeclarations(
            emptyList(), listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", false)),
        ))
        fun publish(file: ByteArray): RuleStand {
            val stand = bound.submit(context(), file, fixture.approval(file)).stand
            return bound.activate(context(), stand.packageId, stand.version, stand.digest)
        }
        val independent = publish(pkg())
        val observer = publish(assignmentObserver())
        records.statePageSize = 1
        val candidate = assignmentObserver().decodeToString()
            .replace("\"packageId\": \"observe\"", "\"packageId\": \"other\"").toByteArray()
        val draft = bound.submit(context(), candidate, fixture.approval(candidate)).stand
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            bound.activate(context(), draft.packageId, draft.version, draft.digest)
        })
        fixture.read { tx ->
            assertEquals(listOf(independent, observer).sortedBy { it.packageId }, bound.activeStands(tx, tenant))
        }
        assertEquals("REJECTED", fixture.audit.last().outcome)
    }

    /**
     * @spec SPEC-440 Nr. 6 g) Teilnehmer erhält den geprüften Zeitpunkt, aktivierenden Principal und die Urheber
     * @spec SPEC-005 Nr. 4 Abbruchangabe zu einer früher aktivierten, inzwischen entfernten Definition
     */
    @Test
    fun `Teilnehmer erhaelt Aktivierungszeitpunkt und historische Abbruchliste`() {
        data class Call(val content: RuleStandContent, val at: Instant, val actor: Actor, val causes: CauseSet)
        val calls = mutableListOf<Call>()
        val clockReads = mutableListOf<Instant>()
        val clock = Clock { fixture.now.plusSeconds(clockReads.size.toLong() + 1).also(clockReads::add) }
        val participant = object : ActivationParticipant {
            override fun declarations() = ProcessDeclarations(
                emptyList(), listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", false)),
            )

            override fun activated(publication: RegularPublication) {
                assertEquals(tenant, publication.tenantId)
                assertEquals(TransactionScope.Tenant(tenant), publication.tx.scope)
                assertSame(this, publication.participation?.participant)
                assertEquals(declarations(), publication.participation?.declarations)
                calls += Call(publication.stand, publication.activatedAt, publication.actor, publication.causes)
            }
        }
        val caller = context()
        val bound = fixture.catalog(activationParticipant = participant, clock = clock)
        fun activate(file: ByteArray): RuleStand {
            val submitted = bound.submit(caller, file, fixture.approval(file)).stand
            clockReads.clear()
            val originalKeys = fixture.allowlist
            fixture.allowlist = originalKeys.map { it.copy(validUntil = fixture.now.plusSeconds(1)) }
            try {
                bound.activate(caller, submitted.packageId, submitted.version, submitted.digest)
            } finally {
                fixture.allowlist = originalKeys
            }
            val call = calls.last()
            assertEquals(submitted, call.content.stand)
            assertEquals(listOf(call.at), clockReads)
            assertEquals(Actor(caller.issuer, caller.principalId), call.actor)
            assertEquals(call.at, fixture.audit.last().occurredAt)
            assertEquals(setOf(caller.principalId, "autorin", "freigeber"), call.causes.actors.map { it.principalId }.toSet())
            return submitted
        }
        activate(assignmentObserver())
        activate("""{"formatVersion":"1","packageId":"observe","version":"2"}""".toByteArray())
        val abort = """{"formatVersion":"1","packageId":"observe","version":"3",
            "processAborts":[{"definitionId":"observe"}]}""".toByteArray()
        val active = activate(abort)
        assertEquals(listOf("observe"), RulePackageReader.read(calls.last().content.canonical.toByteArray(), null).content.processAborts)
        val unknown = String(abort, Charsets.UTF_8).replace("\"version\":\"3\"", "\"version\":\"4\"")
            .replace("\"definitionId\":\"observe\"", "\"definitionId\":\"nie\"").toByteArray()
        val draft = bound.submit(caller, unknown, fixture.approval(unknown)).stand
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            bound.activate(caller, draft.packageId, draft.version, draft.digest)
        })
        assertEquals(3, calls.size)
        fixture.read { tx -> assertEquals(listOf(active), bound.activeStands(tx, tenant)) }
        assertEquals("PROCESS_DEFINITION_INVALID", fixture.audit.last().reasonCode)
        assertEquals("REJECTED", fixture.audit.last().outcome)
    }

    /**
     * Der Schritt aus der Nutzerdokumentation (`docs/user/regelpakete.md`, Beispiel mit `UPDATE_OBJECT`), wortgleich,
     * in einem Paket mit den Deklarationen der Objektbefehle: Die Übergabe nimmt es an, die Aktivierung macht es aktiv.
     *
     * @spec SPEC-401 Nr. 1 e)
     * @spec SPEC-462 Nr. 4
     */
    @Test
    fun `das Beispiel mit UPDATE_OBJECT aus der Nutzerdokumentation wird gelesen und aktiviert`() {
        val step = """
            {"stepId": "status", "type": "APPLY_COMMAND", "commandType": "UPDATE_OBJECT", "fields": {
              "typeId": {"op": "literal", "type": "TEXT", "value": "identity"},
              "objectId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
              "properties": {
                "x_status": {"op": "literal", "type": "TEXT", "value": "onboarding"}
              }
            }}
        """.trimIndent()
        val file = """{"formatVersion":"1","packageId":"onboarding","version":"1.0.0","schemaRefs":["identity"],
            "processes":[{"id":"status","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
            "steps":[$step]}]}""".toByteArray()
        val declarations = ProcessDeclarations(createDeclaration.commands + CommandDeclaration("UPDATE_OBJECT",
            listOf(FieldDeclaration("typeId", AttributeType.TEXT, true), FieldDeclaration("objectId", AttributeType.UUID, true)),
            candidate = true))
        val identity = CatalogFixture.IDENTITY.copy(
            propertyDefinitions = CatalogFixture.IDENTITY.propertyDefinitions + PropertyDefinition("x_status", DataType.TEXT),
        )
        val bound = fixture.catalog(declarations = declarations, identity = identity)

        val stand = bound.submit(context(), file, fixture.approval(file)).stand
        bound.activate(context(), stand.packageId, stand.version, stand.digest)

        fixture.read { tx -> assertEquals(listOf(stand), bound.activeStands(tx, tenant)) }
        val unknown = String(file).replace("x_status", "x_unbekannt").toByteArray()
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
            bound.submit(context(), unknown, fixture.approval(unknown))
        })
    }

    private val createDeclaration = ProcessDeclarations(listOf(CommandDeclaration(
        "CREATE_OBJECT", listOf(FieldDeclaration("typeId", AttributeType.TEXT, true)), candidate = true,
    )))

    private val createNote = """{"stepId":"create","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT",
        "fields":{"typeId":{"op":"literal","type":"TEXT","value":"identity"},
          "properties":{"given_name":{"op":"literal","type":"TEXT","value":"Anna"}}}}"""

    private val checkNote = """{"stepId":"check","type":"EVALUATE_RULE","ruleId":"check"}"""

    private fun noteCreationPlan(vararg steps: String): ByteArray = """
        {"formatVersion":"1","packageId":"notes","version":"1","schemaRefs":["identity"],
         "rules":[{"ruleId":"check","typeId":"identity",
           "effect":{"kind":"DECIDE","decision":"READY","explanation":"Hinweis"}}],
         "processes":[{"id":"note","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
           "steps":[${steps.joinToString()}]}]}
    """.trimIndent().toByteArray()

    private fun noteBranch(target: String) =
        """{"stepId":"route","type":"BRANCH","on":"check","then":"$target","otherwise":"END"}"""

    /** @spec SPEC-462 Nr. 1 a) */
    @Test
    fun `Paketuebergabe weist erreichbare Anlage im Rueckkehrbereich mit Audit ab`() {
        val bound = fixture.catalog(declarations = createDeclaration)
        val wait = """{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"1"}"""
        val withNext = """{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"1","next":"create"}"""
        val skipped = """{"stepId":"skip","type":"WAIT_FOR_TIMER","durationSeconds":"1","next":"END"}"""
        val nested = """{"stepId":"nested","type":"BRANCH","on":"check","then":"END","otherwise":"create"}"""
        val rejected = listOf(
            noteCreationPlan(checkNote, noteBranch("create"), createNote),
            noteCreationPlan(checkNote, noteBranch("wait"), withNext, skipped, createNote),
            noteCreationPlan(checkNote, noteBranch("wait"), wait, createNote),
            noteCreationPlan(checkNote, noteBranch("nested"), nested, createNote),
        )
        for (file in rejected) {
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code {
                bound.submit(context(), file, fixture.approval(file))
            })
        }
        assertEquals(0, fixture.stored())
        assertEquals(rejected.map { "REJECTED" to "PROCESS_DEFINITION_INVALID" },
            fixture.audit.map { it.outcome to it.reasonCode })
    }

    /**
     * Eine gespeicherte Definition mit Anlage im Rückkehrbereich bleibt lesbar: `RuleChecker.check`, das auch beim
     * Laden und Lesen gespeicherter Stände läuft, nimmt sie ohne Befund an; allein `checkCreationPaths`, die Prüfung
     * bei Übergabe und Aktivierung, weist sie ab.
     *
     * @spec SPEC-462 Nr. 1 a)
     */
    @Test
    fun `der Graph einer alten Definition bleibt lesbar`() {
        val bound = fixture.catalog(declarations = createDeclaration)
        val old = noteCreationPlan(checkNote, noteBranch("create"), createNote)
        val saved = RulePackageReader.read(old, createDeclaration).content
        assertEquals("create", saved.processes.single().steps.last().stepId)
        assertEquals(emptyList<Any>(), RuleChecker.check(saved, bound::snapshot, createDeclaration))
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.checkCreationPaths(saved) })
    }

    /**
     * Ersetzt in den Datensätzen des Mandanten den Stand [twin] durch [file] mit derselben `packageId` und `version`:
     * Digest, Inhalt und Unterschriften, wie sie ein Katalog vor der Prüfung der Rückkehrziele entgegengenommen hätte.
     */
    private fun replaceStand(twin: RuleStand, file: ByteArray) {
        val read = PackageEnvelope.read(file)
        val signatures = fixture.read { tx ->
            PackageApprovals(CatalogFixture.INSTALLATION, { fixture.allowlist })
                .receive(tx, tenant, read, fixture.approval(file), null, fixture.now).json()
        }
        val old = TypedValue.Text(twin.digest)
        fun swap(value: RecordValue?) = if (value == old) TypedValue.Text(read.digest) else value
        records.rows = records.rows.mapValues { (table, rows) ->
            rows.entries.associate { (key, record) ->
                val replaced = table.second == RulePackageCatalog.RECEIPT && record.fields["digest"] == old
                val content = if (!replaced) emptyMap() else
                    mapOf("content" to TypedValue.Text(read.canonical), "signatures" to TypedValue.Text(signatures))
                key.map { swap(it)!! } to Record(record.fields.mapValues { (_, value) -> swap(value) } + content)
            }
        }
    }

    /**
     * Ein aktiver Stand mit Anlage im Rückkehrbereich, entgegengenommen vor der Prüfung der Rückkehrziele: Das Laden
     * liefert ihn, und die Aktivierung eines anderen Pakets liest ihn für die gemeinsame Prüfung, ohne ihn
     * abzuweisen. Die Aktivierung einer neuen Version derselben Form prüft die Rückkehrziele und weist sie mit
     * `PROCESS_DEFINITION_INVALID` ab.
     *
     * @spec SPEC-462 Nr. 1 a)
     */
    @Test
    fun `ein aktiver Altstand mit Anlage im Rueckkehrbereich bleibt ladbar, seine neue Version nicht aktivierbar`() {
        val bound = fixture.catalog(declarations = createDeclaration)
        val allowed = noteCreationPlan(createNote, checkNote, noteBranch("END"))
        val returning = noteCreationPlan(checkNote, noteBranch("create"), createNote)
        fun second(file: ByteArray) = file.decodeToString().replace("\"version\":\"1\"", "\"version\":\"2\"").toByteArray()
        val old = bound.submit(context(), allowed, fixture.approval(allowed)).stand
        bound.activate(context(), old.packageId, old.version, old.digest)
        replaceStand(old, returning)
        val reloaded = fixture.catalog(declarations = createDeclaration)

        val loaded = fixture.read { tx -> reloaded.standContent(tx, tenant, "notes", "1") }
        assertEquals(PackageEnvelope.read(returning).canonical, loaded!!.canonical)
        val other = reloaded.submit(context(), pkg(), fixture.approval(pkg())).stand
        reloaded.activate(context(), other.packageId, other.version, other.digest)
        val draft = reloaded.submit(context(), second(allowed), fixture.approval(second(allowed))).stand
        replaceStand(draft, second(returning))
        val digest = PackageEnvelope.read(second(returning)).digest
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { reloaded.activate(context(), "notes", "2", digest) })
        fixture.read { tx -> assertEquals(listOf(other, loaded.stand), reloaded.activeStands(tx, tenant)) }
    }

    /** @spec SPEC-462 Nr. 1 a) */
    @Test
    fun `Paketuebergabe laesst Anlage vor dem Rueckkehrbereich zu`() {
        val bound = fixture.catalog(declarations = createDeclaration)
        val file = noteCreationPlan(createNote, checkNote, noteBranch("END"))
        val stand = bound.submit(context(), file, fixture.approval(file)).stand
        bound.activate(context(), stand.packageId, stand.version, stand.digest)
        fixture.read { tx -> assertEquals(listOf(stand), bound.activeStands(tx, tenant)) }
    }

    /** @spec SPEC-461 Nr. 2 a) */
    @Test
    fun `ohne Prozesskern bleibt der Graph eines bestehenden aktiven Pakets mit Prozess wirksam`() {
        val bound = fixture.catalog(declarations = ProcessDeclarations(emptyList()))
        val writer = pkg().decodeToString().substringAfter("\"rules\": [").substringBeforeLast("]}")
        val existing = assignmentObserver().decodeToString()
            .replace("\"rules\": [", "\"rules\": [$writer,")
            .replace("\"eventType\": \"RoleAssignmentChanged.v1\"", "\"eventType\": \"ObjectChanged.v2\", \"typeId\": \"identity\"")
            .toByteArray()
        val legacy = bound.submit(context(), existing, fixture.approval(existing)).stand
        bound.activate(context(), legacy.packageId, legacy.version, legacy.digest)

        val independent = submit(pkg(target = "sort_name")).stand
        catalog.activate(context(), independent.packageId, independent.version, independent.digest)
        val conflict = submit(pkg(packageId = "conflict")).stand
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, code {
            catalog.activate(context(), conflict.packageId, conflict.version, conflict.digest)
        })
        fixture.read { tx -> assertEquals(listOf(independent, legacy), catalog.activeStands(tx, tenant)) }
    }

    /**
     * Verweigert die Policy `submit` oder `activate` (`ACCESS_DENIED`), bleibt der Aufruf ohne Wirkung und ohne
     * Ereignis; im Audit steht allein das Ereignis der gelungenen Übergabe.
     *
     * @spec SPEC-041 g) (4)
     */
    @Test
    fun `ohne Berechtigung keine Wirkung und kein Ereignis`() {
        assertEquals(ErrorCode.ACCESS_DENIED, code { submit(pkg(), context("rulepackage.activate")) })
        val stand = submit(pkg()).stand
        assertEquals(ErrorCode.ACCESS_DENIED, code { catalog.activate(context("rulepackage.submit"), "anzeige", "1", stand.digest) })
        assertEquals(listOf("EXECUTED"), fixture.audit.map { it.outcome })
    }

    /**
     * @spec SPEC-461 Nr. 2 a)
     * @spec SPEC-041 d), e) und g) (3)
     */
    @Test
    fun `Aktivierung prueft mit den aktiven Staenden anderer Pakete und den Digest`() {
        val first = submit(pkg()).stand
        catalog.activate(context(), "anzeige", "1", first.digest)
        val sameTarget = submit(pkg(packageId = "zweites")).stand
        val closing = submit(pkg(packageId = "drittes", target = "sort_name", source = "display_name")).stand
        val before = records.rows
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, code { catalog.activate(context(), "zweites", "1", sameTarget.digest) })
        assertEquals(before, records.rows)
        catalog.activate(context(), "drittes", "1", closing.digest)

        val other = "sha256:" + "0".repeat(64)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.activate(context(), "anzeige", "1", other) })
        val changed = pkg().decodeToString().replace("\"trim\"", "\"lower\"").toByteArray()
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { submit(changed) })
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, code { catalog.activate(context(), "an zeige", "1", first.digest) })
        assertEquals(listOf("REJECTED", "EXECUTED", "REJECTED", "REJECTED"), fixture.audit.takeLast(4).map { it.outcome })
    }

    /** @spec SPEC-041 g) (1) und (3) */
    @Test
    fun `ein zweiter Digest derselben Version wird nach der Aktivierung des ersten nicht aktiviert`() {
        val first = submit(pkg()).stand
        val second = submit(pkg().decodeToString().replace("\"trim\"", "\"lower\"").toByteArray()).stand
        assertEquals(listOf(1L, 2L), listOf(first.sequence, second.sequence))
        catalog.activate(context(), "anzeige", "1", first.digest)
        val before = records.rows
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED, code { catalog.activate(context(), "anzeige", "1", second.digest) })
        assertEquals(before, records.rows)
        assertEquals(listOf("REJECTED" to "RULE_PACKAGE_INTEGRITY_FAILED"), fixture.audit.takeLast(1).map { it.outcome to it.reasonCode })
        fixture.read { tx ->
            assertEquals(listOf(first), catalog.activeStands(tx, tenant))
            assertEquals(first, catalog.standContent(tx, tenant, "anzeige", "1")!!.stand)
        }
    }

    /** @spec SPEC-441 Nr. 2 e) */
    @Test
    fun `bei CONFLICT laeuft die Transaktion erneut, hoechstens TRANSACTION_MAX_ATTEMPTS mal`() {
        fixture.conflicts = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS - 1
        assertEquals(1L, submit(pkg()).stand.sequence)
        assertEquals(RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS, fixture.executions)
        fixture.conflicts = RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS
        fixture.executions = 0
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, code { submit(pkg(version = "2")) })
        assertEquals(RulePackageCatalog.TRANSACTION_MAX_ATTEMPTS, fixture.executions)
        assertEquals(listOf("EXECUTED"), fixture.audit.map { it.outcome })
    }

    /** @spec SPEC-445 */
    @Test
    fun `Transaktionsbudget unter eins ist ein Installationsfehler`() {
        for (budget in listOf(0, -1)) {
            val failure = assertThrows<InitializationFailed> {
                fixture.catalog(maxAttempts = budget)
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("TRANSACTION_MAX_ATTEMPTS", failure.parameter)
            assertEquals(0, fixture.executions)
        }
        fixture.catalog(maxAttempts = 1)
    }
}
