package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ModelCheckReport
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.OTHER_IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PERMISSION
import io.github.pt9912.openiam.blf.policy.ModelFixture.REQUEST
import io.github.pt9912.openiam.blf.policy.ModelFixture.ROLE
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.RULE
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.objectResource
import io.github.pt9912.openiam.blf.policy.ModelFixture.principal
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.request
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Datensätze eines Prüffalls über `PolicyModelCompiler.checkCandidate` (SPEC-388 Nr. 1 c)): `records` der
 * Ausgangslage mit `fields` und `links` (SPEC-384 Nr. 4 b) und d)), die Ressource `RECORD` der Anfrage (Nr. 4 e) (2))
 * und Prüffälle, deren Regeln über Datensätze `ALLOW` und `DENY` ergeben (SPEC-385 Nr. 1 und Nr. 2).
 *
 * Grenze: Die eingebauten Schritte (`beneficiary`, `requestedRole`, `requestedTarget`, `reviewer`, `roleOwner`) wertet
 * das Modell nicht aus (Träger `wave-005-iam`); `links` sind hier allein gelesen und geprüft. Werte in `fields` folgen
 * SPEC-383 Nr. 2 a); eine Bedingung liest sie als `resource.<field>`.
 */
class ModelCaseRecordsTest {
    private val records = "$STATE.records"
    private val resource = "$REQUEST.resource"

    private fun withCase(case: Map<String, Any>, rules: List<Map<String, Any>> = listOf(readRule())) =
        check(model(rules = rules, cases = listOf(case)))

    /** Ausgangslage mit den Datensätzen [entries] neben Identität, Rolle, Dokument und Einheit. */
    private fun withRecords(vararg entries: Map<String, Any>): ModelCheckReport =
        withCase(case(state = recordState(*entries)))

    private fun recordState(vararg entries: Map<String, Any>, base: Map<String, Any> = state()) =
        base + ("records" to entries.toList())

    private fun fails(label: String, check: () -> Unit) =
        runCatching(check).onFailure { throw AssertionError(label, it) }

    private fun clean(report: ModelCheckReport) = assertEquals(emptyList<ModelContentError>(), report.contentErrors)

    /**
     * Je Art die Felder in `fields` und `links`, die SPEC-383 Nr. 2 nennt, sind ohne Verstoß; ein fehlendes Feld hat
     * keinen Wert und ist kein Verstoß (SPEC-384 Nr. 4 b)). `requestedTarget` verweist auf ein Objekt oder eine
     * Identität (Nr. 4 d)), `dormant` eines Prüfers ist wahlfrei.
     *
     * @spec SPEC-384 Nr. 4 b) Felder je Art
     * @spec SPEC-383 Nr. 2
     * @spec LH-FA-50 e)
     */
    @Test
    fun `Datensatz jeder Art fuehrt die Felder seiner Art`() {
        val accepted = listOf(
            record("ASSIGNMENT", links = mapOf("beneficiary" to "$IDENTITY", "requestedRole" to "$ROLE")),
            record("ASSIGNMENT"),
            record(
                "ACCESS_REQUEST", fields = mapOf("kind" to "ASSIGN", "state" to "REQUESTED"),
                links = mapOf("beneficiary" to "$IDENTITY", "requestedRole" to "$ROLE"),
            ),
            record(
                "ACCESS_REQUEST",
                fields = mapOf(
                    "offerId" to "$OFFER", "relationTypeId" to "document_unit", "kind" to "ASSIGN",
                    "state" to "APPROVED",
                ),
                links = mapOf("beneficiary" to "$IDENTITY", "requestedTarget" to "$DOCUMENT"),
            ),
            record("ACCESS_REQUEST", links = mapOf("requestedTarget" to "$IDENTITY")),
            record(
                "CAMPAIGN", fields = mapOf("state" to "RUNNING"),
                links = mapOf("reviewers" to listOf(reviewer(IDENTITY, true), reviewer(OTHER_IDENTITY))),
            ),
        )
        val withOther = state(identities = listOf(identity(), identity(OTHER_IDENTITY)))
        for (entry in accepted) {
            fails("$entry") { withCase(case(state = recordState(entry, base = withOther))).accepted() }
        }
    }

    /**
     * Ein Feld in `fields` oder `links`, das SPEC-383 Nr. 2 für die Art nicht nennt, ist ein Verstoß an diesem Feld
     * (SPEC-384 Nr. 4 b), SPEC-387 Nr. 9 b) (1)); ebenso ein Feld, das keine Art nennt.
     *
     * @spec SPEC-384 Nr. 4 b) Felder je Art
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `ein Feld ausserhalb seiner Art ist ein Verstoss an ihm`() {
        val foreign = listOf(
            Triple("ASSIGNMENT", "fields", "state"), Triple("ASSIGNMENT", "fields", "offerId"),
            Triple("ASSIGNMENT", "links", "requestedTarget"), Triple("ASSIGNMENT", "links", "reviewers"),
            Triple("ACCESS_REQUEST", "links", "reviewers"), Triple("CAMPAIGN", "fields", "kind"),
            Triple("CAMPAIGN", "fields", "offerId"), Triple("CAMPAIGN", "fields", "relationTypeId"),
            Triple("CAMPAIGN", "links", "beneficiary"), Triple("CAMPAIGN", "links", "requestedRole"),
            Triple("CAMPAIGN", "links", "requestedTarget"), Triple("ACCESS_REQUEST", "fields", "extra"),
            Triple("ACCESS_REQUEST", "links", "extra"),
        )
        for ((kind, part, name) in foreign) {
            val value: Any = when (name) {
                "reviewers" -> listOf(reviewer(IDENTITY))
                "requestedRole" -> "$ROLE"
                "beneficiary", "requestedTarget" -> "$IDENTITY"
                else -> "x"
            }
            fails("$kind $part.$name") {
                withRecords(mapOf("recordKind" to kind, "recordId" to "$RECORD", part to mapOf(name to value)))
                    .rejected("$records[0].$part.$name")
            }
        }
    }

    /**
     * Bei `ACCESS_REQUEST` ist `requestedRole` neben `requestedTarget`, `offerId` oder `relationTypeId` ein Verstoß an
     * `links.requestedRole` (SPEC-384 Nr. 4 b)). Die Prüfung liest diese Felder: Steht eines ohne Wert, entfällt sie
     * (SPEC-387 Nr. 9 b) (4)).
     *
     * @spec SPEC-384 Nr. 4 b) requestedRole neben requestedTarget offerId relationTypeId
     * @spec SPEC-387 Nr. 9 b) (4) fields und links lesen recordKind und die übrigen Felder
     */
    @Test
    fun `requestedRole steht nicht neben einem Zugriff`() {
        val role = mapOf("requestedRole" to "$ROLE")
        val partners = listOf(
            emptyMap<String, Any>() to mapOf("requestedTarget" to "$DOCUMENT"),
            mapOf("offerId" to "$OFFER") to emptyMap(), mapOf("relationTypeId" to "document_unit") to emptyMap(),
        )
        for ((fields, links) in partners) {
            fails("$fields $links") {
                withRecords(record("ACCESS_REQUEST", fields = fields, links = role + links))
                    .rejected("$records[0].links.requestedRole")
            }
        }
        withRecords(record("ACCESS_REQUEST", links = role + ("requestedTarget" to "kein")))
            .rejected("$records[0].links.requestedTarget")
        withRecords(record("ASSIGNMENT", links = role + ("requestedTarget" to "$DOCUMENT")))
            .rejected("$records[0].links.requestedTarget")
    }

    /**
     * Ein Verweis in `links` nennt eine geführte Identität (`beneficiary`, `identityId` eines Prüfers), eine geführte
     * Rolle (`requestedRole`) bzw. ein geführtes Objekt oder eine geführte Identität (`requestedTarget`); sonst ist er
     * ein Verstoß an seinem Feld (SPEC-384 Nr. 4 d), SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 4 d) Verweis in links
     * @spec SPEC-387 Nr. 9 b) (1) Verweis auf ein nicht geführtes Objekt
     */
    @Test
    fun `Verweis in links nennt einen gefuehrten Eintrag`() {
        val stranger = "00000000-0000-4000-8000-000000000099"
        val cases = listOf(
            record("ASSIGNMENT", links = mapOf("beneficiary" to stranger)) to "links.beneficiary",
            record("ASSIGNMENT", links = mapOf("beneficiary" to "$DOCUMENT")) to "links.beneficiary",
            record("ASSIGNMENT", links = mapOf("requestedRole" to stranger)) to "links.requestedRole",
            record("ASSIGNMENT", links = mapOf("requestedRole" to "$IDENTITY")) to "links.requestedRole",
            record("ACCESS_REQUEST", links = mapOf("requestedTarget" to stranger)) to "links.requestedTarget",
            record("ACCESS_REQUEST", links = mapOf("requestedTarget" to "$ROLE")) to "links.requestedTarget",
            record("CAMPAIGN", links = mapOf("reviewers" to listOf(reviewer(UUID.fromString(stranger))))) to
                "links.reviewers[0].identityId",
        )
        for ((entry, path) in cases) fails(path) { withRecords(entry).rejected("$records[0].$path") }
        withRecords(record("ACCESS_REQUEST", links = mapOf("requestedTarget" to "$UNIT"))).accepted()
    }

    /**
     * Ein Verweis in `links` liest die Kennungen der Einträge, auf die er zeigt (SPEC-387 Nr. 9 b) (4)): Hat eine
     * davon keinen Wert, entfällt er; ein Verstoß an einer anderen Liste lässt ihn laufen.
     *
     * @spec SPEC-387 Nr. 9 b) (4) Verweis in links
     */
    @Test
    fun `Verweis in links entfaellt ohne Wert der gelesenen Kennungen`() {
        val stranger = "00000000-0000-4000-8000-000000000099"
        val badIdentity = state(identities = listOf(identity(), identity() + ("identityId" to "x")))
        val badRole = state(roles = listOf(ModelFixture.role(), ModelFixture.role() + ("roleId" to "x")))
        val beneficiary = record("ASSIGNMENT", links = mapOf("beneficiary" to stranger))
        val role = record("ASSIGNMENT", links = mapOf("requestedRole" to stranger))
        val target = record("ACCESS_REQUEST", links = mapOf("requestedTarget" to stranger))
        withCase(case(state = recordState(beneficiary, base = badIdentity)))
            .rejected("$STATE.identities[1].identityId")
        withCase(case(state = recordState(role, base = badRole))).rejected("$STATE.roles[1].roleId")
        withCase(case(state = recordState(target, base = badIdentity)))
            .rejected("$STATE.identities[1].identityId")
        val badObject = state(objects = listOf(ModelFixture.obj("document", DOCUMENT) + ("objectId" to "x")))
        withCase(case(state = recordState(target, base = badObject), request = request(resource = tenant()) +
            ("action" to "schema.read"), expected = "DENY")).rejected("$STATE.objects[0].objectId")
        withCase(case(state = recordState(beneficiary, base = badRole))).rejected(
            violation("$STATE.records[0].links.beneficiary"), violation("$STATE.roles[1].roleId"),
        )
    }

    /**
     * `recordKind` ist eine Art nach SPEC-383 Nr. 2 und `recordId` eine Kennung (SPEC-384 Nr. 4 a) und d)); ein
     * Verstoß liegt an dem Feld.
     *
     * @spec SPEC-384 Nr. 4 d) recordKind außerhalb SPEC-383 Nr. 2
     * @spec SPEC-384 Nr. 4 a) Kennungen
     */
    @Test
    fun `Art und Kennung eines Datensatzes folgen ihrer Form`() {
        withRecords(mapOf("recordKind" to "GRANT", "recordId" to "$RECORD")).rejected("$records[0].recordKind")
        withRecords(mapOf("recordKind" to "CAMPAIGN", "recordId" to "r1")).rejected("$records[0].recordId")
        withRecords(mapOf("recordKind" to "CAMPAIGN")).rejected("$records[0].recordId")
        withRecords(record("CAMPAIGN", links = mapOf("reviewers" to listOf(reviewer(IDENTITY) + ("dormant" to "ja")))))
            .rejected("$records[0].links.reviewers[0].dormant")
    }

    /**
     * Ein zweiter Datensatz mit demselben `recordKind` und `recordId` ist ein Verstoß, dessen Feldpfad den späteren
     * Eintrag selbst nennt (SPEC-387 Nr. 9 b) (1)); dieselbe Kennung unter einer anderen Art ist keiner (SPEC-384
     * Nr. 4 e) (5)).
     *
     * @spec SPEC-384 Nr. 4 e) (5) Datensatz mit demselben recordKind und recordId
     * @spec SPEC-387 Nr. 9 b) (1) doppelter Datensatz nennt den Eintrag
     */
    @Test
    fun `zweiter Datensatz gleicher Art und Kennung ist ein Verstoss`() {
        withRecords(record("CAMPAIGN"), record("CAMPAIGN")).rejected("$records[1]")
        withRecords(record("CAMPAIGN"), record("ASSIGNMENT")).accepted()
        withRecords(record("CAMPAIGN"), record("CAMPAIGN", id = OTHER_RECORD)).accepted()
    }

    /**
     * Bei `RECORD` stehen `recordKind` und `recordId`, bei jeder anderen Art keines; bei `RECORD` stehen weder
     * `typeId`, `objectId`, `proposed`, `proposedRelations` noch in der Anfrage `attributeId`, `relationTypeId` und
     * `targetRef` (SPEC-384 Nr. 4 e) (2)). Ein Verstoß nennt das Feld (SPEC-387 Nr. 9 b) (1)).
     *
     * @spec SPEC-384 Nr. 4 e) (2) Felder bei RECORD
     * @spec SPEC-387 Nr. 9 b) (1)
     */
    @Test
    fun `Felder der Ressource RECORD stehen je Art`() {
        val base = recordState(record("CAMPAIGN"))
        fun asked(resource: Map<String, Any>, extra: Map<String, Any> = emptyMap(), action: String = READ_CAMPAIGN) =
            withCase(case(state = base, expected = "DENY", request = request(action, resource) + extra))
        asked(recordResource()).accepted()
        for (name in listOf("recordKind", "recordId")) {
            fails(name) { asked(recordResource() - name).rejected("$resource.$name") }
            fails("$name bei OBJECT") {
                asked(objectResource() + (name to recordResource().getValue(name)), action = "object.read")
                    .rejected("$resource.$name")
            }
        }
        asked(tenant() + ("recordKind" to "CAMPAIGN"), action = "schema.read").rejected("$resource.recordKind")
        val forbidden = mapOf(
            "typeId" to "document", "objectId" to "$DOCUMENT", "proposed" to emptyMap<String, Any>(),
            "proposedRelations" to emptyList<Any>(),
        )
        for ((name, value) in forbidden) {
            fails(name) { asked(recordResource() + (name to value)).rejected("$resource.$name") }
        }
        asked(recordResource(), mapOf("attributeId" to "name")).rejected("$REQUEST.attributeId")
        asked(recordResource(), mapOf("relationTypeId" to "document_unit", "targetRef" to "$UNIT"))
            .rejected(violation("$REQUEST.relationTypeId"), violation("$REQUEST.targetRef"))
    }

    /**
     * `recordKind` der Ressource ist eine Art nach SPEC-383 Nr. 2; `recordId` nennt einen Eintrag von `records` mit
     * derselben Art (SPEC-384 Nr. 4 d)). Der Verweis liest `recordKind` der Ressource und jeden Eintrag von `records`:
     * Ohne Wert eines davon entfällt er (SPEC-387 Nr. 9 b) (4)).
     *
     * @spec SPEC-384 Nr. 4 d) recordId ohne Eintrag mit demselben recordKind
     * @spec SPEC-387 Nr. 9 b) (4) Verweis eines recordId
     */
    @Test
    fun `recordId der Anfrage nennt einen Datensatz derselben Art`() {
        fun asked(state: Map<String, Any>, resource: Map<String, Any> = recordResource()) =
            withCase(case(state = state, expected = "DENY", request = request(READ_CAMPAIGN, resource)))
        asked(recordState()).rejected("$resource.recordId")
        asked(recordState(record("ASSIGNMENT"))).rejected("$resource.recordId")
        asked(recordState(record("CAMPAIGN", id = OTHER_RECORD))).rejected("$resource.recordId")
        asked(recordState(record("CAMPAIGN")), recordResource() + ("recordKind" to "GRANT"))
            .rejected("$resource.recordKind")
        asked(recordState(record("CAMPAIGN", id = OTHER_RECORD), mapOf("recordKind" to "CAMPAIGN", "recordId" to "x")))
            .rejected("$records[1].recordId")
    }

    /**
     * Prüffälle mit `records` und `links`: Eine Erlaubnis über `{ recordKind }` mit `permission` ergibt `ALLOW` für
     * die Identität mit der Rolle und `DENY` für einen Principal ohne sie (SPEC-385 Nr. 1, Nr. 2); jeder Fall besteht
     * (SPEC-384 Nr. 4). Der Fall `other` fragt einen Datensatz einer anderen Art mit der Aktion dieser Art, weil eine
     * Aktion allein zu ihrer Art passt (SPEC-384 Nr. 4 e) (3)); dass die Art allein die Regel trifft, prüft
     * `ModelDecisionTest` an der Entscheidung.
     *
     * @spec SPEC-385 Nr. 1 und 2
     * @spec SPEC-384 Nr. 4 Prüffall mit Datensatz
     * @spec LH-FA-50 e)
     */
    @Test
    fun `Pruefaelle ueber Datensaetze ergeben ALLOW und DENY`() {
        val rule = rule("request_read", "access.request.read", resource = mapOf("recordKind" to "ACCESS_REQUEST")) +
            ("permission" to PERMISSION)
        val base = state(principals = listOf(principal(), principal(null) + ("principalId" to "stranger")))
        val state = recordState(
            record("ACCESS_REQUEST", fields = mapOf("state" to "REQUESTED"),
                links = mapOf("beneficiary" to "$IDENTITY", "requestedRole" to "$ROLE")),
            record("CAMPAIGN", links = mapOf("reviewers" to listOf(reviewer(IDENTITY)))),
            base = base,
        )
        val stranger = mapOf("principal" to mapOf("issuer" to ISSUER, "principalId" to "stranger"))
        val cases = listOf(
            case("allow", "ALLOW", state, request("access.request.read", recordResource("ACCESS_REQUEST"))),
            case("deny", "DENY", state,
                request("access.request.read", recordResource("ACCESS_REQUEST"), subject = stranger)),
            case("other", "DENY", state, request(READ_CAMPAIGN, recordResource())),
        )
        check(model(rules = listOf(rule), cases = cases)).accepted()
        val wrong = case("wrong", "DENY", state, request("access.request.read", recordResource("ACCESS_REQUEST")))
        val results = check(model(rules = listOf(rule), cases = listOf(wrong))).testResults
        assertEquals(listOf(false), results.map { it.passed })
    }

    /**
     * Ein Wert in `fields` steht in der Textform seines Typs (SPEC-384 Nr. 4 a), SPEC-383 Nr. 2 a)): `offerId` eine
     * `UUID` in Kleinschreibung, `relationTypeId` ein Text, `kind` und `state` eine Konstante der Art (`state` bei
     * `CAMPAIGN` nach SPEC-312 Nr. 1, bei `ACCESS_REQUEST` nach SPEC-310 Nr. 2). Ein anderer Wert ist ein Verstoß an
     * seinem Feld. Ohne Wert von `recordKind` entfällt die Prüfung der Werte (SPEC-387 Nr. 9 b) (4)).
     *
     * @spec SPEC-384 Nr. 4 a) fields in Textform
     * @spec SPEC-383 Nr. 2 a) Typen der Felder
     * @spec SPEC-387 Nr. 9 b) (4) fields lesen recordKind
     */
    @Test
    fun `Werte in fields stehen in der Textform ihres Typs`() {
        val request = "ACCESS_REQUEST"
        withRecords(record(request, fields = mapOf("relationTypeId" to "beliebig", "kind" to "REVOKE"))).accepted()
        val wrong = listOf(
            record(request, fields = mapOf("offerId" to "$OFFER".uppercase())) to "offerId",
            record(request, fields = mapOf("offerId" to "o1")) to "offerId",
            record(request, fields = mapOf("kind" to "GRANT")) to "kind",
            record(request, fields = mapOf("state" to "RUNNING")) to "state",
            record("CAMPAIGN", fields = mapOf("state" to "REQUESTED")) to "state",
            record(request, fields = mapOf("state" to 1)) to "state",
        )
        for ((entry, name) in wrong) fails("$entry") { withRecords(entry).rejected("$records[0].fields.$name") }
        withRecords(mapOf("recordKind" to "GRANT", "recordId" to "$RECORD", "fields" to mapOf("state" to "x")))
            .rejected("$records[0].recordKind")
    }

    /**
     * Eine Bedingung einer Regel `{ recordKind }` liest jedes Feld der Art als `resource.<field>` mit seinem Typ
     * (SPEC-384 Nr. 2 d), SPEC-383 Nr. 2 a)); ein Feld, das die Art nicht nennt, ist ein Verstoß an seinem Knoten
     * (SPEC-384 Nr. 3). Ein `ENUM`-Feld vergleicht sich mit demselben Feld, nicht mit einem `TEXT`-Literal (SPEC-460
     * Nr. 5); der Verstoß nennt den Knoten des Vergleichs.
     *
     * Ein ENUM-Literal passt zur Werteliste der konkreten Datensatzart. `resource.offerId` und
     * `resource.relationTypeId` lesen die Felder unter ihrem kanonischen Namen.
     *
     * @spec SPEC-384 Nr. 2 d) resource.<field> eines Datensatzes
     * @spec SPEC-384 Nr. 3 Feld außerhalb der Art
     * @spec SPEC-460 Nr. 5 ENUM allein mit demselben Feld
     */
    @Test
    fun `Bedingung liest die Felder der Art mit ihrem Typ`() {
        fun ruled(kind: String, condition: Map<String, Any>): ModelCheckReport {
            val actions = mapOf("CAMPAIGN" to READ_CAMPAIGN, "ACCESS_REQUEST" to READ_REQUEST)
            val action = actions.getOrDefault(kind, "role.assign")
            val rule = rule("rec", action, resource = mapOf("recordKind" to kind)) + ("condition" to condition)
            return check(model(rules = listOf(readRule(), rule)))
        }
        val fitting = listOf(
            "ACCESS_REQUEST" to op("eq", field("kind"), field("kind")),
            "ACCESS_REQUEST" to op("ne", field("state"), field("state")),
            "CAMPAIGN" to op("exists", field("state")),
            "CAMPAIGN" to op("eq", field("state"), field("state")),
            "ACCESS_REQUEST" to op("eq", field("state"), mapOf("op" to "literal", "type" to "ENUM", "value" to "APPROVED")),
        )
        for ((kind, condition) in fitting) {
            fails("$kind $condition") { clean(ruled(kind, condition)) }
        }
        val node = "$RULE.condition"
        ruled("ASSIGNMENT", op("exists", field("state"))).rejected("$node.args[0]", "rec")
        ruled("CAMPAIGN", op("exists", field("kind"))).rejected("$node.args[0]", "rec")
        ruled("CAMPAIGN", op("exists", field("name"))).rejected("$node.args[0]", "rec")
        ruled("ACCESS_REQUEST", op("eq", field("state"), text("REQUESTED"))).rejected(node, "rec")
        ruled("CAMPAIGN", op("eq", field("state"), text("RUNNING"))).rejected(node, "rec")
        ruled("ACCESS_REQUEST", op("eq", field("kind"), field("state"))).rejected(node, "rec")
        val foreign = mapOf("op" to "literal", "type" to "ENUM", "value" to "REQUESTED")
        ruled("CAMPAIGN", op("eq", field("state"), foreign)).rejected(node, "rec")
    }

    /**
     * Prüffälle mit einer Regel `{ recordKind: ACCESS_REQUEST }`, deren Bedingung `fields` des Datensatzes liest:
     * mit Wert `ALLOW`, ohne Feld `DENY` (SPEC-385 Nr. 1 und Nr. 4, SPEC-383 Nr. 2 b)); jeder Fall besteht. `fields`
     * des Datensatzes gehen in die Anfrage.
     *
     * Gleicher und anderer Wert werden für `state` als ENUM, `offerId` als UUID und `relationTypeId` als TEXT
     * in den Prüffällen gelesen.
     *
     * @spec SPEC-383 Nr. 2 b) Bedingung liest resource.<field>
     * @spec SPEC-385 Nr. 4
     * @spec SPEC-384 Nr. 4 Prüffall mit Datensatz
     */
    @Test
    fun `Pruefaelle lesen fields des Datensatzes`() {
        val byState = rule("state", READ_REQUEST, resource = mapOf("recordKind" to "ACCESS_REQUEST")) +
            ("condition" to op("exists", field("state")))
        val byKind = rule("kind", READ_REQUEST, resource = mapOf("recordKind" to "ACCESS_REQUEST")) +
            ("condition" to op("eq", field("kind"), field("kind")))
        fun asked(rule: Map<String, Any>, fields: Map<String, Any>?, expected: String) = check(model(
            rules = listOf(rule),
            cases = listOf(case(
                expected = expected, state = recordState(record("ACCESS_REQUEST", fields = fields)),
                request = request(READ_REQUEST, recordResource("ACCESS_REQUEST")),
            )),
        ))
        asked(byState, mapOf("state" to "APPROVED"), "ALLOW").accepted()
        asked(byState, mapOf("kind" to "ASSIGN"), "DENY").accepted()
        asked(byState, null, "DENY").accepted()
        asked(byKind, mapOf("kind" to "REVOKE"), "ALLOW").accepted()
        asked(byKind, mapOf("state" to "APPROVED"), "DENY").accepted()
        fun exact(name: String, type: String, value: String) = rule(
            "exact", READ_REQUEST, resource = mapOf("recordKind" to "ACCESS_REQUEST"),
        ) + ("condition" to op("eq", field(name), mapOf("op" to "literal", "type" to type, "value" to value)))
        val byExactState = exact("state", "ENUM", "APPROVED")
        asked(byExactState, mapOf("state" to "APPROVED"), "ALLOW").accepted()
        asked(byExactState, mapOf("state" to "REQUESTED"), "DENY").accepted()
        val byOffer = exact("offerId", "UUID", OFFER.toString())
        asked(byOffer, mapOf("offerId" to OFFER.toString()), "ALLOW").accepted()
        asked(byOffer, mapOf("offerId" to OTHER_RECORD.toString()), "DENY").accepted()
        val byRelation = exact("relationTypeId", "TEXT", "document_unit")
        asked(byRelation, mapOf("relationTypeId" to "document_unit"), "ALLOW").accepted()
        asked(byRelation, mapOf("relationTypeId" to "other_relation"), "DENY").accepted()
        val controls = listOf(
            byExactState to mapOf("state" to "APPROVED"),
            byOffer to mapOf("offerId" to OFFER.toString()),
            byRelation to mapOf("relationTypeId" to "document_unit"),
        )
        controls.forEach { (r, matched) ->
            asked(r, emptyMap(), "DENY").accepted()
            val wrongExpectation = asked(r, matched, "DENY").testResults.single()
            assertEquals(TestOutcome.ALLOW, wrongExpectation.actual)
            assertEquals(false, wrongExpectation.passed)
        }
        val wrong = asked(byState, mapOf("state" to "APPROVED"), "DENY")
        assertEquals(listOf(false), wrong.testResults.map { it.passed })
    }

    /**
     * @spec SPEC-383 Nr. 2 a)
     * @spec SPEC-310 Nr. 1 und 2
     * @spec SPEC-312 Nr. 1
     * @spec SPEC-460 Nr. 5
     */
    @Test
    fun `ENUM Datensatzfelder fuehren genau die deklarierten Wertelisten`() {
        val domains = mapOf(
            (RecordKind.ACCESS_REQUEST to "kind") to setOf("ASSIGN", "REVOKE"),
            (RecordKind.ACCESS_REQUEST to "state") to setOf(
                "REQUESTED", "APPROVED", "REJECTED", "WITHDRAWN", "EXPIRED", "EXECUTED", "FAILED",
            ),
            (RecordKind.CAMPAIGN to "state") to setOf("DRAFT", "PENDING", "RUNNING", "ESCALATED", "CLOSED"),
        )
        val allConstants = domains.values.flatten().toSet()
        for ((key, expected) in domains) {
            val (kind, name) = key
            val declared = RecordFields.snapshot(kind).propertyDefinitions.single { it.attributeId == name }
            assertEquals(expected, declared.enumValues.orEmpty().toSet())
            val action = if (kind == RecordKind.CAMPAIGN) READ_CAMPAIGN else READ_REQUEST
            for (constant in allConstants) {
                val term = mapOf("op" to "literal", "type" to "ENUM", "value" to constant)
                val r = rule("rec", action, resource = mapOf("recordKind" to kind.name)) +
                    ("condition" to op("eq", field(name), term))
                val checked = check(model(rules = listOf(readRule(), r)))
                if (constant in expected) clean(checked)
                else checked.rejected("$RULE.condition", "rec")
            }
        }
    }

    private companion object {
        val RECORD: UUID = UUID.fromString("00000000-0000-4000-8000-000000000061")
        val OTHER_RECORD: UUID = UUID.fromString("00000000-0000-4000-8000-000000000062")
        const val READ_CAMPAIGN = "recertification.read"
        const val READ_REQUEST = "access.request.read"
        val OFFER: UUID = UUID.fromString("0000000a-0000-4000-8000-0000000000ab")

        fun record(
            kind: String, id: UUID = RECORD, fields: Map<String, Any>? = null, links: Map<String, Any>? = null,
        ): Map<String, Any> = mapOf("recordKind" to kind, "recordId" to "$id") +
            (fields?.let { mapOf("fields" to it) } ?: emptyMap()) + (links?.let { mapOf("links" to it) } ?: emptyMap())

        fun reviewer(id: UUID, dormant: Boolean? = null): Map<String, Any> =
            mapOf("identityId" to "$id") + (dormant?.let { mapOf("dormant" to it) } ?: emptyMap())

        fun recordResource(kind: String = "CAMPAIGN") =
            mapOf("kind" to "RECORD", "recordKind" to kind, "recordId" to "$RECORD")

        fun tenant() = mapOf("kind" to "TENANT")

        /** `resource.<field>` einer Bedingung. */
        fun field(name: String) = attr("resource", name)
    }
}
