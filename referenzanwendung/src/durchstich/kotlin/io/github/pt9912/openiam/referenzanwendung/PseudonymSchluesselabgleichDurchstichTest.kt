package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.KeyPurpose.MAC
import io.github.pt9912.openiam.blf.api.KeyPurpose.VAULT
import io.github.pt9912.openiam.blf.api.ObjectPage
import io.github.pt9912.openiam.blf.api.ObjectPageItem
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.NOW
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.TYPE
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.WRITE
import io.github.pt9912.openiam.referenzanwendung.ProtectedValuesFixture.Companion.registry
import java.math.BigDecimal
import java.nio.file.Path
import java.sql.SQLException
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

/**
 * Abgleich des Schlüsselbestands in der Basiskomposition gegen PostgreSQL: gleichzeitige und abgebrochene Abgleiche,
 * mehrere Instanzen mit verschiedenen Sichten und der Worker. Die Probe der Anlage hält nach dem Abgleich an. Je
 * Fall ein eigener Mandant.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class PseudonymSchluesselabgleichDurchstichTest {
    private lateinit var url: String
    private val marker = "auswahl-testwert-797"

    /**
     * @spec PSEUDO-E2E-004 Driving Port über beide Arten und einen Index
     * @spec PSEUDO-E2E-016 ein Ereignis je Folgeseite, Fehleingabe und fehlendes Recht
     * @spec SPEC-238 Nr. 3 a), c), e) Treffer, Adresse und Audit
     * @spec REG-E2E-012 findByAttribute mit fremder Schemaversion
     * @spec SEC-73 Serien abgewiesener Anfragen
     */
    @Test
    fun `Auswahl beider Arten trennt Seiten Rechte und Audit bei gleichem Klartext`() = world("suche-beide") { w ->
        val setup = listOf("nick", "pin")
        val first = w.create("nick" to marker, "pin" to marker)
        w.stand.introduce(w.tenant, "mac-2", MAC, 256, NOW.minusSeconds(50))
        assertEquals("mac-2", w.stand.activeKeyId(w.tenant, MAC))
        val ids = listOf(first, w.create("nick" to marker, "pin" to marker))
            .sortedBy(UUID::toString)
        w.create("nick" to "anders", "pin" to "anders")
        val output = recordOutputs { checkSelection(w, ids, setup) }
        assertFalse(output.any { marker in it })
        for (attribute in setup) {
            val hiddenForm = w.form(ids.first(), attribute)
            assertFalse(output.any { hiddenForm in it })
        }
    }

    private fun checkSelection(w: ProtectedValuesFixture, ids: List<UUID>, setup: List<String>) {
        val prior = w.rows().filterKeys { it.contains("vault") }
        val authorized = w.caller.copy(permissions = setOf("write", "query"))
        for (attribute in setup) {
            val request = w.search(attribute, marker)
            val operation = w.app.selection
            val start = w.searchAudit().size
            val first = operation.findByAttribute(authorized, request.copy(limit = 1))
            assertEquals(listOf(ObjectPageItem(ids.first(), 1L)), first.items)
            assertEquals(ids.first().toString(), first.nextCursor)
            assertEquals(listOf("EXECUTED"), w.searchAudit().drop(start))
            val continuation = request.copy(cursor = first.nextCursor, limit = 1)
            assertEquals(ObjectPage(listOf(ObjectPageItem(ids.last(), 1L))),
                operation.findByAttribute(authorized, continuation))
            assertEquals(listOf("EXECUTED", "EXECUTED"), w.searchAudit().drop(start))
            assertEquals(ObjectPage(emptyList()),
                operation.findByAttribute(authorized, request.copy(value = TypedValue.Text("unbekannt"))))
            for (hit in listOf(request, continuation)) {
                for (value in listOf(marker, "fremd")) {
                    w.rejectedSearch(ErrorCode.ACCESS_DENIED, hit.copy(value = TypedValue.Text(value)), w.caller)
                }
            }
            for (use in listOf(AddressUse.VALUE, AddressUse.OTHER)) {
                w.rejectedSearch(ErrorCode.PSEUDONYM_QUERY_UNSUPPORTED, request.copy(addressUse = use), authorized)
            }
            w.rejectedSearch(ErrorCode.SCHEMA_VALIDATION_FAILED, request.copy(limit = 1001), authorized)
            w.rejectedSearch(ErrorCode.SCHEMA_VALIDATION_FAILED, request.copy(value = TypedValue.Bool(true)), authorized)
            w.rejectedSearch(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, request.copy(schemaVersion = "anders"), authorized)
            w.keys.failing = "keys"
            try {
                w.rejectedSearch(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE, request, authorized)
            } finally {
                w.keys.failing = null
            }
            val audit = w.rows().getValue("public.blf_audit").filter { "PSEUDONYM_QUERY" in it }
            assertTrue(audit.isNotEmpty())
            val hiddenForm = w.form(ids.first(), attribute)
            assertFalse(w.logs.any { marker in it.toString() || hiddenForm in it.toString() })
            for (row in audit) {
                assertFalse(marker in row)
                assertFalse(hiddenForm in row)
                assertFalse(ids.any { it.toString() in row })
            }
        }
        assertEquals(prior, w.rows().filterKeys { it.contains("vault") })
    }

    /**
     * @spec SPEC-238 Nr. 3 e) Trennung der Korrelation vor jedem Zugriff und Fehler beim Audit
     * @spec E2E-039 Korrelation der Auswahl in Kontext und Anfrage
     * @spec SPEC-042 h)
     */
    @Test
    fun `vor der Datenhaltung bleibt das Audit leer und ohne Audit endet die Suche mit Fehler`() =
        world("suche-audit") { w ->
            w.create("nick" to marker)
            val read = w.caller.copy(permissions = setOf("write", "query"))
            val request = w.search("nick", marker)
            val uuid = read.correlationId
            val calls = mutableListOf<String>()
            val invalid = listOf(uuid.replace("-", ""), "{$uuid}", "g" + uuid.drop(1))
            val output = recordOutputs {
                for (bad in invalid) {
                    val pair = listOf(read.copy(correlationId = bad) to request, read to request.copy(correlationId = bad))
                    for ((actor, input) in pair) {
                        val code = w.observed({ action, _ -> calls += action }) {
                            w.code { w.app.selection.findByAttribute(actor, input) }
                        }
                        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, code)
                    }
                }
            }
            val visible = w.app.selection
            assertEquals(1, visible.findByAttribute(read, request.copy(correlationId = UUID.randomUUID().toString())).items.size)
            val committed = w.searchAudit()
            assertEquals(listOf("EXECUTED"), committed)
            assertTrue(calls.isEmpty())
            for (bad in invalid) {
                assertFalse(output.any { bad in it })
                assertFalse(w.logs.any { bad in it.toString() })
            }
            val missing = ErrorCode.TENANT_CONTEXT_MISSING
            assertEquals(missing, w.code { w.app.selection.findByAttribute(read.copy(tenantId = null), request) })
            val stranger = TenantId("fremd")
            val mismatch = ErrorCode.TENANT_CONTEXT_AMBIGUOUS
            assertEquals(mismatch, w.code { w.app.selection.findByAttribute(read, request.copy(tenantId = stranger)) })
            val absent = read.copy(tenantId = stranger.value)
            val outside = request.copy(tenantId = stranger)
            assertEquals(ErrorCode.TENANT_UNKNOWN, w.code { w.app.selection.findByAttribute(absent, outside) })
            w.tenant { it.copy(state = TenantState.SUSPENDED) }
            assertEquals(ErrorCode.TENANT_SUSPENDED, w.code { w.app.selection.findByAttribute(read, request) })
            w.tenant { it.copy(state = TenantState.ACTIVE) }
            assertEquals(committed, w.searchAudit())
            w.observed({ _, sql ->
                if ("insert" in sql.lowercase() && "blf_audit" in sql.lowercase()) throw SQLException("Audit unterbrochen")
            }) {
                assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, w.code { w.app.selection.findByAttribute(read, request) })
            }
            assertEquals(committed, w.searchAudit())
        }

    /**
     * @spec SPEC-238 Nr. 3 a), c) Datentyp und Vorrang des Typrechts vor der Adressverwendung
     * @spec E2E-010 Kennungen und Unique-Werte eines zweiten Mandanten
     * @spec REG-E2E-012 Leserecht vor Stand und Abfrageform
     */
    @Test
    fun `Auswahl desselben eindeutigen Attributs bindet Mandant und Anfrage`() = world("suche-own") { mine ->
        world("suche-foreign") { foreign ->
            val owner = mine.caller.copy(permissions = setOf("write", "query"))
            val own = mine.create("mail" to marker)
            val outside = foreign.create("mail" to marker)
            val foreignOnly = "nur-aussen"
            foreign.create("mail" to foreignOnly)
            val before = foreign.rows()
            val request = mine.search("mail", marker)
            val denied = owner.copy(permissions = setOf("query"))
            val stale = request.copy(schemaVersion = "anders")
            mine.rejectedSearch(ErrorCode.ACCESS_DENIED, stale, denied)
            mine.rejectedSearch(ErrorCode.ACCESS_DENIED, request.copy(addressUse = AddressUse.OTHER), mine.caller)
            val response = mine.app.selection.findByAttribute(owner, request)
            assertEquals(listOf(ObjectPageItem(own, 1L)), response.items)
            assertFalse(response.toString().contains(outside.toString()))
            assertEquals(ObjectPage(emptyList()),
                mine.app.selection.findByAttribute(owner, mine.search("mail", foreignOnly)))
            assertEquals(before, foreign.rows())
        }
    }

    /**
     * @spec PSEUDO-E2E-016 Policy-Ausfall nach Auflösung des Aufrufers
     * @spec SPEC-238 Nr. 3 e) Genau ein REJECTED je Art bei fehlender Policy
     */
    @Test
    fun `eine ausgefallene Policy unterbindet die Auswahl und hinterlaesst genau ein Ereignis je Aufruf`() =
        world("suche-policy") { w ->
            w.create("nick" to marker, "pin" to marker)
            val denial = object : PolicyPort by GrantPolicy(emptyList()) {
                override fun decide(view: PolicyReadView, request: PolicyRequest) =
                    PolicyDecision(PolicyDecision.Outcome.FAILED, ErrorCode.POLICY_UNAVAILABLE)
            }
            w.replica(w.keys, policy = denial).use { other ->
                for (id in listOf("nick", "pin")) {
                    val request = w.search(id, marker)
                    val before = w.searchAudit()
                    val code = w.code { other.selection.findByAttribute(w.caller, request) }
                    assertEquals(ErrorCode.POLICY_UNAVAILABLE, code)
                    assertEquals(before + "REJECTED POLICY_UNAVAILABLE", w.searchAudit())
                }
            }
        }

    /**
     * @spec SPEC-254 Datentypen von Dezimalzahl und Zeitpunkt
     * @spec SPEC-238 Nr. 3 c) NUMERIC, Datum, Zeitpunkt und exakte Suche
     * @spec PSEUDO-E2E-004 Index und nicht indizierte Spalte
     */
    @Test
    fun `Dezimalstelle und Zeitpunkt bleiben bei der Wertauswahl typisiert`() = world("suche-typen") { w ->
        val firstTime = NOW.minusSeconds(1)
        val later = firstTime.plusNanos(1000)
        val day = LocalDate.of(2026, 12, 12)
        fun add(number: String, instant: Instant) = w.app.commands.create(w.caller, w.creation().copy(properties = mapOf(
            "name" to TypedValue.Text("klar"), "level" to TypedValue.Integer(3), "flag" to TypedValue.Bool(true),
            "date" to ObjectValue.Date(day), "stamp" to ObjectValue.DateTime(instant),
            "amount" to ObjectValue.Decimal(BigDecimal(number)),
        ))).objectId
        val first = add("1.0", firstTime)
        val laterId = add("1.00", later)
        add("2.00", NOW)
        fun find(attribute: String, value: ObjectValue) =
            w.app.selection.findByAttribute(w.caller, w.search(attribute, marker).copy(value = value)).items.map { it.id }
        val both = listOf(first, laterId).sortedBy(UUID::toString)
        for (decimal in listOf("1.0", "1.00")) {
            assertEquals(both, find("amount", ObjectValue.Decimal(BigDecimal(decimal))))
        }
        assertEquals(listOf(first), find("stamp", ObjectValue.DateTime(firstTime)))
        assertEquals(listOf(laterId), find("stamp", ObjectValue.DateTime(later)))
        for ((attribute, value) in listOf(
            "name" to TypedValue.Text("klar"), "date" to ObjectValue.Date(day),
            "level" to TypedValue.Integer(3), "flag" to TypedValue.Bool(true),
        )) {
            assertEquals(3, find(attribute, value).size, attribute)
            assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, w.code { find(attribute, ObjectValue.TextList(listOf("x"))) })
        }
        assertEquals(ErrorCode.QUERY_ATTRIBUTE_NOT_INDEXED, w.code { find("notes", ObjectValue.TextList(listOf("x"))) })
        assertTrue(w.searchAudit().isEmpty())
    }

    /**
     * @spec SPEC-238 Nr. 3 c) Attribut- und Typentscheidung bei fremder Policy in der Basiskomposition
     * @spec SEC-29 f) Auch beim Nichttreffer führt HIDE zum selben Fehler
     */
    @Test
    fun `ausgeliefertes Attributrecht begrenzt die Suche auch bei eigener Policy`() = world("suche-extern") { w ->
        val id = w.create("nick" to marker)
        val allowed = PolicyDecision(PolicyDecision.Outcome.ALLOW)
        val requests = mutableListOf<PolicyRequest>()
        val policy = object : PolicyPort by GrantPolicy(emptyList()) {
            override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
                requests += request
                if (request.action == "attribute.read" && request.resource.objectId == id) {
                    return PolicyDecision(PolicyDecision.Outcome.HIDE)
                }
                return allowed
            }
        }
        w.replica(w.keys, policy = policy).use { other ->
            for (value in listOf(marker, "anders")) {
                requests.clear()
                val code = w.code { other.selection.findByAttribute(w.caller, w.search("nick", value)) }
                assertEquals(ErrorCode.ACCESS_DENIED, code)
                assertEquals("attribute.read", requests.last().action)
                assertEquals(id, requests.last().resource.objectId)
                assertEquals("nick", requests.last().resource.attributeId)
            }
        }
        assertEquals(List(2) { "REJECTED ACCESS_DENIED" }, w.searchAudit())
    }

    /**
     * @spec PSEUDO-E2E-004 Gleichheit über den Driving Port am nicht pseudonymisierten Index
     * @spec SPEC-238 Nr. 3 c) Korrekte Folgeseite und kein Cursor hinter dem letzten Treffer
     */
    @Test
    fun `bei mehreren Klartexttreffern des Index endet die erste Seite genau am letzten gelesenen Objekt`() =
        world("suche-name") { w ->
            val ids = listOf(w.create(), w.create()).sortedBy(UUID::toString)
            w.app.commands.create(w.caller, w.creation().copy(properties = mapOf("name" to TypedValue.Text("abweichend"))))
            val req = w.search("name", "probe")
            val full = w.app.selection.findByAttribute(w.caller, req)
            assertEquals(ids, full.items.map { it.id })
            assertEquals(null, full.nextCursor)
            val page = w.app.selection.findByAttribute(w.caller, req.copy(limit = 1))
            assertEquals(listOf(ids.first()), page.items.map { it.id })
            assertEquals(ids.first().toString(), page.nextCursor)
            assertTrue(w.searchAudit().isEmpty())
        }

    private fun ProtectedValuesFixture.search(attribute: String, text: String) = AttributeQuery(
        tenant, TYPE, attribute, TypedValue.Text(text), AddressUse.NONE, null, null,
        checkNotNull(registry.snapshot(TYPE)).version, caller.correlationId,
    )

    private fun ProtectedValuesFixture.rejectedSearch(code: ErrorCode, query: AttributeQuery, actor: SecurityContext) {
        val prior = searchAudit()
        val failure = assertThrows<BlfException> { app.selection.findByAttribute(actor, query) }
        assertEquals(code, failure.code)
        assertFalse(marker in failure.toString())
        assertEquals(prior + "REJECTED ${code.name}", searchAudit())
    }

    @BeforeAll
    fun install(@TempDir work: Path) {
        url = installDerivedSchema("pseudonym_reconciliation", Referenzschema.registry(registry), work)
        ProtectedValuesFixture.install(url)
    }

    private fun world(name: String, test: (ProtectedValuesFixture) -> Unit) =
        ProtectedValuesFixture(url, name).use(test)

    /**
     * Zwei Instanzen gleichen denselben Wechsel ab: Die zweite wartet auf die erste und findet danach nichts mehr. Je
     * Schlüssel steht ein Datensatz, je Änderung ein Ereignis und je Attribut ein Lauf, bei der ersten Erfassung und
     * beim Wechsel.
     *
     * @spec SPEC-236 Nr. 4 a)
     * @spec SPEC-236 Nr. 4 c)
     * @spec SPEC-241 Nr. 2 a)
     */
    @Test
    fun `zwei gleichzeitige Abgleiche erfassen je Änderung einmal`() = world("abgleich-zugleich") { world ->
        world.replica(world.keys).use { other ->
            simultaneous(world, world.app, other)
            assertEquals(FIRST_EVENTS, world.keyEvents())
            assertEquals(emptyList<String>(), world.runs())
            world.next(MAC, "mac-1", "mac-2")
            world.next(VAULT, "vault-1", "vault-2")
            simultaneous(world, world.app, other)
        }
        val changes = listOf("mac-1 RETIRED", "mac-2 INTRODUCED", "vault-1 RETIRED", "vault-2 INTRODUCED")
        assertEquals(FIRST_EVENTS + changes, world.keyEvents())
        assertEquals(mapOf("mac-1" to 2L, "mac-2" to 1L, "vault-1" to 2L, "vault-2" to 1L),
            world.recorded().associate { it.keyId to it.version })
        assertEquals("vault-2", world.sealKeyId())
        assertEquals(rekey("vault-2"), world.runs())
    }

    /**
     * Scheitert nach irgendeinem Schreiben des Abgleichs die nächste Anweisung oder der Commit, bleibt jede Zeile des
     * Mandanten unverändert, auch Läufe und Ereignisse; der Abgleich bleibt fällig und erfasst danach alles.
     *
     * @spec SPEC-236 Nr. 4 c)
     */
    @Test
    fun `ein Abbruch nach jedem Schreiben hinterlässt weder Stand noch Ereignis noch Lauf`() =
        world("abgleich-abbruch") { world ->
            reconcile(world, world.app)
            world.next(MAC, "mac-1", "mac-2")
            world.next(VAULT, "vault-1", "vault-2")
            world.now = world.now.plusSeconds(60)
            val before = world.rows()
            var allowed = 0
            while (abortAfter(world, allowed + 1)) {
                allowed++
                assertEquals(before, world.rows(), "nach $allowed Schreiben")
            }
            assertTrue(allowed >= 8) { "Abbrüche: $allowed" }
            assertEquals(rekey("vault-2"), world.runs())
            assertEquals(FIRST_EVENTS.size + 4, world.keyEvents().size)
        }

    /**
     * Beginnt eine andere Transaktion den Löschlauf, während der Abgleich offen ist, wartet sie, bis er festgeschrieben
     * ist; der nächste Abgleich erfasst nichts mehr.
     *
     * @spec SPEC-236 Nr. 4 a)
     */
    @Test
    fun `der Beginn des Löschlaufs wartet auf den offenen Abgleich`() = world("abgleich-loeschlauf") { world ->
        val (first, erasing) = world.heldAtCommit({ reconcile(world, world.app) }) {
            world.concurrently {
                world.tenant { it.copy(state = TenantState.DELETION_PENDING, erasureStartedAt = world.now) }
            }.also { world.awaitBlocked() }
        }
        erasing.get(30, TimeUnit.SECONDS)
        assertEquals(WorkResult(1, false), first)
        assertEquals(FIRST_EVENTS, world.keyEvents())
        world.next(MAC, "mac-1", "mac-2")
        val rows = world.rows()
        assertEquals(WorkResult(0, false), reconcile(world, world.app))
        assertEquals(rows, world.rows())
    }

    /**
     * Nach Widerruf und nach Kompromittierung von `mac-1` gilt die Eindeutigkeit weiter, neue Formen stehen unter
     * `mac-2`, und das neue Objekt ist über die Formen beider Schlüssel zu finden. Nennt die Schlüsselverwaltung den
     * markierten oder einen Schlüssel mit 64 Bit als aktiven oder lässt sie `mac-2` weg, endet eine Mutation ohne
     * Teilzustand. Der Klartext steht in keiner Zeile des Mandanten. Die Auswahl findet beide Objekte. Die Regel bleibt ausgeklammert.
     *
     * @spec PSEUDO-E2E-015
     * @spec SPEC-236 Nr. 3 a)
     * @spec SPEC-236 Nr. 5
     */
    @Test
    fun `Widerruf und Kompromittierung eines MAC-Schlüssels`() {
        val marks = mapOf<String, (ProtectedValuesFixture) -> Unit>(
            "REVOKED" to { it.stand.revoke(it.tenant, "mac-1", NOW) },
            "COMPROMISED" to { it.stand.compromise(it.tenant, "mac-1", NOW) },
        )
        for ((reason, mark) in marks) world("abgleich-${reason.lowercase()}") { world ->
            val first = world.create("mail" to CANARY, "nick" to CANARY)
            val held = world.form(first, "nick")
            reconcile(world, world.app)
            world.stand.introduce(world.tenant, "mac-2", MAC, 256, NOW.minusSeconds(50))
            mark(world)
            world.beforeClaim { reconcile(world, world.app) }
            assertEquals(FIRST_EVENTS + listOf("mac-1 $reason", "mac-2 INTRODUCED"), world.keyEvents())
            assertEquals(rekey("vault-1"), world.runs())

            assertEquals(ErrorCode.UNIQUENESS_VIOLATED, world.code { world.create("mail" to CANARY) })
            val second = world.create("nick" to CANARY)
            val form = world.form(second, "nick")
            assertTrue(form.startsWith("D1.mac-2."), form)
            assertEquals(setOf(first, second), world.byForms("nick", listOf(EqualityForm("mac-1", held))).toSet())
            assertEquals(listOf(second), world.byForms("nick", listOf(EqualityForm("mac-2", form))))

            val context = world.caller.copy(permissions = setOf("write", "query"))
            val hits = world.app.selection.findByAttribute(context, world.search("nick", CANARY))
            assertEquals(listOf(first, second).sortedBy(UUID::toString), hits.items.map { it.id }, reason)

            assertRefusedViews(world)
            for ((table, rows) in world.rows()) assertFalse(rows.any { CANARY in it }, table)
        }
    }

    /** Drei Sichten, mit denen keine Mutation eine Form bildet: markiert, zu kurz und ohne den bekannten `mac-2`. */
    private fun assertRefusedViews(world: ProtectedValuesFixture) {
        val view = AbweichendeSicht(world.stand)
        world.replica(view).use { replica ->
            world.stand.introduce(world.tenant, "mac-short", MAC, 64, NOW.minusSeconds(10))
            world.stand.introduce(world.tenant, "mac-other", MAC, 256, NOW.minusSeconds(90))
            val views = listOf<Triple<String, String, (PseudonymKeyState) -> PseudonymKeyState?>>(
                Triple("markiert", "mac-1") { it },
                Triple("zu kurz", "mac-short") { it },
                Triple("fehlt", "mac-other") { state -> state.takeIf { it.keyId != "mac-2" } },
            )
            for ((what, active, shown) in views) {
                view.active = mapOf(MAC to active)
                view.shown = shown
                val rows = world.rows()
                assertEquals(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE,
                    world.code(what) { world.create("nick" to "neu", on = replica) }, what)
                assertEquals(rows, world.rows(), what)
            }
            view.active = emptyMap()
            view.shown = { it }
            world.create("nick" to "neu", on = replica)
        }
    }

    /**
     * Zwei Instanzen, von denen eine die abgelösten Schlüssel ohne Marke als aktive nennt, gleichen abwechselnd und
     * gleichzeitig ab, für einen aktiven, einen gesperrten und einen vorgemerkten Mandanten: je Änderung genau ein
     * Ereignis; die ältere Sicht ändert Stand und Siegelzeile nicht zurück und legt keinen Lauf an. Ein Abstand von
     * 301 s wird abgewiesen.
     *
     * @spec PSEUDO-E2E-015
     * @spec SPEC-236 Nr. 4 a)
     * @spec SPEC-236 Nr. 4 b)
     * @spec SPEC-495
     */
    @Test
    fun `eine Instanz mit älterer Sicht ändert den Stand in keinem Zustand des Mandanten`() {
        for (state in listOf(TenantState.ACTIVE, TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            world("abgleich-${state.name.lowercase().replace('_', '-')}") { world ->
                val stale = AbweichendeSicht(world.stand).apply {
                    active = mapOf(MAC to "mac-1", VAULT to "vault-1")
                    shown = { it.copy(retiredAt = null) }
                }
                world.replica(stale).use { other -> assertStaleView(world, other, state) }
                val failure = assertThrows<InitializationFailed> {
                    world.replica(world.keys, Duration.ofSeconds(301)).close()
                }
                assertEquals(ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, failure.code)
            }
        }
    }

    private fun assertStaleView(world: ProtectedValuesFixture, other: Basiskomposition, state: TenantState) {
        world.tenant { it.copy(state = state) }
        val expected = FIRST_EVENTS.toMutableList()
        reconcile(world, world.app)
        world.next(MAC, "mac-1", "mac-2")
        world.beforeClaim { reconcile(world, world.app) }
        expected += listOf("mac-1 RETIRED", "mac-2 INTRODUCED")
        assertEquals(expected, world.keyEvents(), "$state")
        assertEquals(rekey("vault-1"), world.runs(), "$state")
        val rows = world.rows()
        for (app in listOf(other, world.app, other)) {
            assertEquals(WorkResult(1, state == TenantState.ACTIVE), world.beforeClaim { reconcile(world, app) }, "$state")
            assertEquals(rows, world.rows(), "$state")
        }

        world.next(VAULT, "vault-1", "vault-2")
        simultaneous(world, world.app, other)
        expected += listOf("vault-1 RETIRED", "vault-2 INTRODUCED")
        assertEquals(expected, world.keyEvents(), "$state")
        world.next(VAULT, "vault-2", "vault-3")
        simultaneous(world, other, world.app)
        expected += listOf("vault-3 INTRODUCED", "vault-2 RETIRED")
        assertEquals(expected, world.keyEvents(), "$state")
        assertEquals("vault-3", world.sealKeyId(), "$state")
        assertEquals((rekey("vault-1") + rekey("vault-2") + rekey("vault-3")).sorted(), world.runs(), "$state")
    }

    /**
     * Der Worker erfasst den Bestand nach dem Start und einen Schlüsselwechsel im laufenden Betrieb, sobald der Abstand
     * von 60 s abgelaufen ist, eine Nanosekunde davor nicht.
     *
     * @spec SPEC-236 Nr. 4
     * @spec SPEC-495
     */
    @Test
    fun `der Worker gleicht nach dem Start und im Abstand ab`() = world("abgleich-worker") { world ->
        checkNotNull(world.app.pseudonymizationWorker(Duration.ofMillis(5))).start().use { worker ->
            await("erste Erfassung") { world.keyEvents() == FIRST_EVENTS }
            awaitRounds(world)
            world.next(MAC, "mac-1", "mac-2")
            world.now = NOW.plusSeconds(60).minusNanos(1)
            awaitRounds(world)
            assertEquals(FIRST_EVENTS, world.keyEvents())
            world.now = NOW.plusSeconds(60)
            await("Wechsel") { world.runs() == rekey("vault-1").map { it.replace("PENDING", "COMPLETED") } }
            assertEquals(FIRST_EVENTS + listOf("mac-1 RETIRED", "mac-2 INTRODUCED"), world.keyEvents())
            assertEquals(null, worker.lastFailure.get())
        }
    }

    /**
     * Eine Komposition mit einem Abstand von 10 s gleicht nach 10 s erneut ab, eine Nanosekunde davor nicht.
     *
     * @spec SPEC-495
     */
    @Test
    fun `der eingestellte Abstand gilt in der Komposition`() = world("abgleich-abstand") { world ->
        world.replica(world.keys, Duration.ofSeconds(10)).use { app ->
            assertEquals(WorkResult(1, false), run(world, app))
            world.next(MAC, "mac-1", "mac-2")
            world.now = NOW.plusSeconds(10).minusNanos(1)
            assertEquals(WorkResult(0, false), run(world, app))
            assertEquals(FIRST_EVENTS, world.keyEvents())
            world.now = NOW.plusSeconds(10)
            assertEquals(WorkResult(2, true), run(world, app))
            assertEquals(WorkResult(1, false), run(world, app))
            assertEquals(FIRST_EVENTS + listOf("mac-1 RETIRED", "mac-2 INTRODUCED"), world.keyEvents())
        }
    }

    /** Wartet, bis der Worker nach diesem Aufruf mindestens zwei Durchgänge begonnen und einen beendet hat. */
    private fun awaitRounds(world: ProtectedValuesFixture) {
        val tenants = world.app.unitOfWork.execute(TransactionScope.Installation) {
            world.app.tenants.list(it, null).size
        }
        val reads = world.clockReads.get()
        await("Durchgänge") { world.clockReads.get() > reads + 2 * tenants }
    }

    private fun await(what: String, reached: () -> Boolean) {
        val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(30)
        while (!reached()) {
            check(System.nanoTime() < limit) { "$what nicht erreicht" }
            Thread.sleep(10)
        }
    }

    /** Ein fälliger Abgleich des Mandanten durch [app]. */
    private fun reconcile(world: ProtectedValuesFixture, app: Basiskomposition): WorkResult {
        world.now = world.now.plusSeconds(60)
        return run(world, app)
    }

    private fun run(world: ProtectedValuesFixture, app: Basiskomposition): WorkResult =
        checkNotNull(app.pseudonymizationWork)
            .runDue(BackgroundWork.PSEUDONYMIZATION_RUN, WorkScope.Tenant(world.tenant))

    /** Hält den Abgleich von [first] vor dem Commit, bis der von [second] auf ihn wartet. */
    private fun simultaneous(world: ProtectedValuesFixture, first: Basiskomposition, second: Basiskomposition) {
        world.now = world.now.plusSeconds(60)
        val (result, waiting) = world.heldAtCommit({ world.beforeClaim { run(world, first) } }) {
            world.concurrently { world.beforeClaim { run(world, second) } }.also { world.awaitBlocked() }
        }
        assertEquals(1, result.processed)
        assertEquals(result, waiting.get(30, TimeUnit.SECONDS))
    }

    /** Ob der Abgleich an der Anweisung oder am Commit nach dem Schreiben Nummer [allowed] abbrach. */
    private fun abortAfter(world: ProtectedValuesFixture, allowed: Int): Boolean {
        var written = 0
        var failed = false
        val failure = runCatching {
            world.observed({ kind, sql ->
                if (written == allowed && !failed && kind != "rollback") {
                    failed = true
                    throw SQLException("Abbruch", "08000")
                }
                if (kind == "prepare" && WRITE.containsMatchIn(sql)) written++
            }) { world.beforeClaim { run(world, world.app) } }
        }.exceptionOrNull()
        if (failure != null) {
            assertTrue(failed) { "Scheitert ohne den Abbruch: $failure" }
            assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (failure as BlfException).code)
        }
        return failed
    }

    /** Führt [next] ein und löst [previous] ab, allein in der Schlüsselverwaltung. */
    private fun ProtectedValuesFixture.next(purpose: KeyPurpose, previous: String, next: String) {
        val at = stand.keyState(tenant, previous).validFrom.plusSeconds(1)
        stand.retire(tenant, previous, at)
        stand.introduce(tenant, next, purpose, 256, at)
    }

    private fun rekey(sealKeyId: String) = listOf("phone", "pin").map { "REKEY_VAULT $it PENDING $sealKeyId" }

    private companion object {
        const val CANARY = "canary-7f3a@example.org"
        val FIRST_EVENTS = listOf("mac-1 INTRODUCED", "vault-1 INTRODUCED")
    }
}

/** Sicht einer Instanz auf [keys]: [shown] je Schlüssel, ohne Ergebnis fehlt er; [active] ersetzt den aktiven. */
internal class AbweichendeSicht(private val keys: PseudonymKeyProvider) : PseudonymKeyProvider by keys {
    @Volatile var active: Map<KeyPurpose, String> = emptyMap()
    @Volatile var shown: (PseudonymKeyState) -> PseudonymKeyState? = { it }

    override fun keys(tenantId: TenantId): List<PseudonymKeyState> = keys.keys(tenantId).mapNotNull { shown(it) }

    override fun activeKeyId(tenantId: TenantId, purpose: KeyPurpose): String =
        active[purpose] ?: keys.activeKeyId(tenantId, purpose)
}
