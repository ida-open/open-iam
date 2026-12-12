package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import java.util.UUID

/**
 * Modell, Typen und Ausgangslage der Prüfung auf eigene Vorteile über Relationen und Abteilung, in der Form des
 * Regelpakets `mutation-policy`: ein Prüftyp mit [LINK] und [OTHER_LINK] auf Identitäten, eine Gruppe, die über
 * [GROUP_OWNS] ein Objekt des Prüftyps hält und über [GROUP_MEMBER] ihr Mitglied nennt, und eine Unterstellung mit
 * [REPORT_EMPLOYEE] und [REPORT_MANAGER].
 *
 * Die Ausgangslage führt den Handelnden [ACTOR], die andere Person [OTHER], die unterstellte Identität [EMPLOYEE] und
 * die vom Handelnden verantwortete Dienstidentität [SERVICE], je mit `x_given_name` = `nachher` und `x_department` =
 * `gesperrt`, und das Objekt [PROBE] des Prüftyps mit `name` = `vorher`. [ACTOR], [OTHER] und [SERVICE] tragen eine
 * Zuweisung mit [PERMISSION], [EMPLOYEE] keine. Die Person des Handelnden trägt [ACTOR] und [SERVICE]; [OPERATOR],
 * [SECOND] und [SERVICE_ACTOR] sind ihre Principals.
 */
internal object OwnAdvantageModel {
    const val TYPE = "rights_probe"
    const val LINK = "rights_probe_identity"
    const val OTHER_LINK = "rights_probe_other"
    const val PERMISSION = "probe:read"
    const val GROUP = "rights_group"
    const val GROUP_OWNS = "rights_group_owns"
    const val GROUP_MEMBER = "rights_group_member"
    const val REPORT = "rights_report"
    const val REPORT_EMPLOYEE = "rights_report_employee"
    const val REPORT_MANAGER = "rights_report_manager"
    const val SECOND_PRINCIPAL = "operator-zweit"
    const val SERVICE_PRINCIPAL = "operator-dienst"

    val ACTOR: UUID = ModelFixture.IDENTITY
    val OTHER: UUID = ModelFixture.OTHER_IDENTITY
    val EMPLOYEE: UUID = UUID.fromString("00000000-0000-4000-8000-000000000301")
    val SERVICE: UUID = UUID.fromString("00000000-0000-4000-8000-000000000302")
    val PROBE: UUID = UUID.fromString("00000000-0000-4000-8000-000000000311")
    private val PERSON: UUID = GuardWorld.PERSON

    val OPERATOR = ActorRecord(ISSUER, "operator", ACTOR, PERSON)
    val SECOND = ActorRecord(ISSUER, SECOND_PRINCIPAL, ACTOR, PERSON)
    val SERVICE_ACTOR = ActorRecord(ISSUER, SERVICE_PRINCIPAL, SERVICE, PERSON)

    /** Quelle eines abgeleiteten Rechts; [sourceRules] setzt ihre Regel `source`. */
    enum class Source { GROUP, MANAGER, DEPARTMENT }

    val snapshots: List<SchemaSnapshot> = GuardFixture.snapshots.map { type ->
        if (type.typeId != "identity") type else type.copy(propertyDefinitions = type.propertyDefinitions +
            PropertyDefinition("x_given_name", DataType.TEXT) + PropertyDefinition("x_department", DataType.TEXT))
    } + listOf(
        holder(TYPE, RelationDefinition(LINK, "identity", 0, 1), RelationDefinition(OTHER_LINK, "identity", 0, 1)),
        holder(GROUP, RelationDefinition(GROUP_OWNS, TYPE, 0, 1), RelationDefinition(GROUP_MEMBER, "identity", 0, 1)),
        holder(REPORT, RelationDefinition(REPORT_EMPLOYEE, "identity", 0, 1),
            RelationDefinition(REPORT_MANAGER, "identity", 0, 1)),
    )

    private fun holder(typeId: String, vararg relations: RelationDefinition) = SchemaSnapshot(
        typeId, "", listOf(PropertyDefinition("name", DataType.TEXT),
            PropertyDefinition("summary", DataType.TEXT, calculated = true)), relations.toList(),
    )

    /** Wächter über [rules] und [state] mit den Identitäten und Zuweisungen der Ausgangslage. */
    fun world(rules: List<Map<String, Any>>, state: DecisionFixture.State): GuardWorld =
        GuardWorld(rules, state, snapshots).apply {
            for (actor in listOf(OPERATOR, SECOND, SERVICE_ACTOR)) identities[actor] = setOf(ACTOR, SERVICE)
            assignments.clear()
            for (identity in listOf(ACTOR, OTHER, SERVICE)) {
                assignments[identity] = listOf(GuardWorld.assignment(PERMISSION))
            }
        }

    fun state(): DecisionFixture.State = DecisionFixture.state().apply {
        for (identity in listOf(ACTOR, OTHER, EMPLOYEE, SERVICE)) {
            put("identity", identity, *identityValues().toList().toTypedArray())
        }
        put(TYPE, PROBE, "name" to TypedValue.Text("vorher"))
    }

    /** Identität [id] mit den Werten der Ausgangslage, ersetzt durch [values]. */
    fun identity(id: UUID, vararg values: Pair<String, ObjectValue>): ObjectInstance =
        GuardFixture.instance("identity", id, *(identityValues() + values).toList().toTypedArray())

    private fun identityValues(): Map<String, ObjectValue> =
        mapOf("x_given_name" to TypedValue.Text("nachher"), "x_department" to TypedValue.Text("gesperrt"))

    /**
     * Regeln des Pakets: Steuerung der Regelpakete, Schreiben und Relationen am Prüftyp und Lesen von Identitäten ohne
     * Berechtigung. [readAllowedAfter] setzt eine Leseregel über [LINK] mit Bedingung `summary` = `nachher` bzw.
     * `niemals`, [plainRead] eine ohne Wertbedingung; [group] erlaubt `object.update` an einer Identität über ein
     * Objekt des Prüftyps, das über [LINK] auf sie und über [OTHER_LINK] auf den Handelnden zeigt. [prohibitions] setzt
     * zwei Verbote: Lesen eines Objekts des Prüftyps, das über [LINK] auf den Handelnden zeigt, und Ändern einer
     * Identität über ein Objekt wie bei [group].
     */
    fun rules(
        readAllowedAfter: Boolean? = null, plainRead: Boolean = false, group: Boolean = false,
        prohibitions: Boolean = false,
    ): List<Map<String, Any>> = buildList {
        addAll(base())
        if (plainRead) add(rule("plain", listOf("object.read"), resource()) + mapOf(
            "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
        ))
        if (group) add(rule("group", listOf("object.update"), mapOf("typeId" to "identity")) + mapOf(
            "permission" to PERMISSION, "path" to listOf(step(LINK, "REVERSE"), step(OTHER_LINK, "FORWARD")),
        ))
        if (prohibitions) {
            add(rule("deny_link", listOf("object.read"), resource(), "PROHIBITION") + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
            ))
            add(rule("deny_group", listOf("object.update"), mapOf("typeId" to "identity"), "PROHIBITION") + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "REVERSE"), step(OTHER_LINK, "FORWARD")),
            ))
        }
        if (readAllowedAfter != null) {
            val expected = if (readAllowedAfter) "nachher" else "niemals"
            add(rule("read", listOf("object.read"), resource()) + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
                "condition" to mapOf("op" to "eq", "args" to listOf(
                    mapOf("op" to "attr", "source" to "resource", "name" to "summary"),
                    mapOf("op" to "literal", "type" to "TEXT", "value" to expected),
                )),
            ))
        }
    }

    /**
     * Regeln mit der Regel `source` der Quelle [source] als einziger mit Berechtigung, mit [prohibition] als Verbot,
     * sonst als Erlaubnis, dazu die Erlaubnisse ohne Berechtigung an Gruppe und Unterstellung und bei
     * [Source.DEPARTMENT] Ändern und Attributschreiben an `identity`.
     */
    fun sourceRules(source: Source, prohibition: Boolean): List<Map<String, Any>> = buildList {
        addAll(base())
        add(sourceRule(source, if (prohibition) "PROHIBITION" else "ALLOWANCE"))
        for (type in listOf(GROUP, REPORT)) {
            val actions = listOf("object.update", "object.delete", "attribute.write")
            add(rule("write_$type", actions, mapOf("typeId" to type)))
            add(rule("link_$type", listOf("relation.create", "relation.delete"), mapOf("typeId" to type)) +
                mapOf("target" to "ANY"))
        }
        if (source == Source.DEPARTMENT) {
            add(rule("identity_write", listOf("object.update", "attribute.write"), mapOf("typeId" to "identity")))
        }
    }

    /**
     * Regel `source` mit [PERMISSION]: [Source.GROUP] betrifft `object.read` am Objekt des Prüftyps, das eine
     * Gruppe über [GROUP_OWNS] hält, deren [GROUP_MEMBER] die Identität ist; [Source.MANAGER] betrifft
     * `object.update` an einer Identität, auf die eine Unterstellung über [REPORT_EMPLOYEE] zeigt, deren
     * [REPORT_MANAGER] die Identität ist;
     * [Source.DEPARTMENT] betrifft `object.read` am Objekt des Prüftyps, wenn `subject.x_department` bei der Erlaubnis
     * `review`, beim Verbot `gesperrt` ist.
     */
    private fun sourceRule(source: Source, effect: String): Map<String, Any> = when (source) {
        Source.GROUP -> rule("source", listOf("object.read"), resource(), effect) + mapOf(
            "permission" to PERMISSION, "path" to listOf(step(GROUP_OWNS, "REVERSE"), step(GROUP_MEMBER, "FORWARD")),
        )
        Source.MANAGER -> rule("source", listOf("object.update"), mapOf("typeId" to "identity"), effect) + mapOf(
            "permission" to PERMISSION,
            "path" to listOf(step(REPORT_EMPLOYEE, "REVERSE"), step(REPORT_MANAGER, "FORWARD")),
        )
        Source.DEPARTMENT -> rule("source", listOf("object.read"), resource(), effect) + mapOf(
            "permission" to PERMISSION,
            "condition" to mapOf("op" to "eq", "args" to listOf(
                mapOf("op" to "attr", "source" to "subject", "name" to "x_department"),
                mapOf("op" to "literal", "type" to "TEXT",
                    "value" to if (effect == "PROHIBITION") "gesperrt" else "review"),
            )),
        )
    }

    private fun base(): List<Map<String, Any>> = listOf(
        rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"),
        rule("write", listOf("object.create", "object.update", "object.delete", "attribute.write"), resource()),
        rule("link", listOf("relation.create", "relation.delete"), resource()) + mapOf("target" to "ANY"),
        rule("target", listOf("object.read"), mapOf("typeId" to "identity")),
    )

    private fun resource() = mapOf("typeId" to TYPE)

    private fun step(relation: String, direction: String) =
        mapOf("relation" to relation, "direction" to direction, "repeat" to "ONCE")

    private fun rule(id: String, actions: List<String>, resource: Any, effect: String = "ALLOWANCE") =
        mapOf("ruleId" to id, "effect" to effect, "actions" to actions, "resource" to resource)
}
