package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.Concurrency
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome

private val memberChecks = listOf(
    ConnectorCheck.ADD_ONE_MEMBER to Operation.ADD_MEMBER,
    ConnectorCheck.REMOVE_ONE_MEMBER to Operation.REMOVE_MEMBER,
)

private fun notDescribed(op: Operation) = RowOutcome.omitted("Operation $op nicht beschrieben")

/** `PTC-CT-12`: Ein früheres Mitglied fehlt inzwischen, ein fremdes steht zusätzlich im Ziel. */
internal fun ConnectorCase.namedMembers() {
    for (described in descriptor.classes) {
        val name = described.resourceClass
        for ((check, op) in memberChecks) {
            rows.row(check, name, op) {
                if (op in described.operations) oneMember(described, op) else notDescribed(op)
            }
        }
        for (op in ConnectorCase.MEMBER_OPERATIONS) {
            rows.row(ConnectorCheck.CHANGE_BETWEEN, name, op) {
                when {
                    op !in described.operations -> notDescribed(op)
                    descriptor.concurrency != Concurrency.VERSION_TAG ->
                        RowOutcome.omitted("Connector ohne VERSION_TAG")
                    else -> changeBetween(described, op)
                }
            }
        }
    }
}

private fun ConnectorCase.oneMember(described: ConnectorClass, op: Operation): RowOutcome {
    val name = described.resourceClass
    val (former, kept, named, foreign) = members(described, ConnectorCase.MEMBER_SAMPLES)
    val adding = op == Operation.ADD_MEMBER
    val known = if (adding) setOf(former, kept) else setOf(former, kept, named)
    val key = placed(name, filled(described, known))
    expectMembers(found(name, key).members, known)
    val drifted = known - former + foreign
    place(name, key, filled(described, drifted))
    val before = if (descriptor.concurrency == Concurrency.VERSION_TAG) read(name, key) else null
    expectApplied(write(op, name, key, members = setOf(named), before = before))
    expectMembers(target(name, key)?.members, if (adding) drifted + named else drifted - named)
    return RowOutcome.PASSED
}

private fun ConnectorCase.changeBetween(described: ConnectorClass, op: Operation): RowOutcome {
    val name = described.resourceClass
    val (former, kept, named) = members(described, ConnectorCase.MEMBER_SAMPLES)
    val adding = op == Operation.ADD_MEMBER
    val known = if (adding) setOf(former, kept) else setOf(former, kept, named)
    val key = placed(name, filled(described, known))
    val changed = known - former
    val before = read(name, key)
    val outcome = withChangeBefore({ place(name, key, filled(described, changed)) }) {
        write(op, name, key, members = setOf(named), before = before)
    }
    val written = if (adding) changed + named else changed - named
    expectMembers(target(name, key)?.members, if (outcome is WriteOutcome.Applied) written else changed)
    return RowOutcome.PASSED
}

/** `PTC-CT-19`: je Feld, dessen Wert das Ziel nicht ohne Nachfolger entfernt. */
internal fun ConnectorCase.keptValues() {
    for (described in descriptor.classes) {
        val samples = setup.classes.firstOrNull { it.resourceClass == described.resourceClass }?.fields.orEmpty()
        val kept = samples.filter { field ->
            field.changeable && !field.clearable && described.fields.any { it.name == field.name }
        }
        for (field in kept.ifEmpty { listOf(null) }) {
            fun check(check: ConnectorCheck, body: KeptValue.() -> RowOutcome) =
                rows.row(check, described.resourceClass, Operation.UPDATE, field?.name) {
                    when {
                        Operation.UPDATE !in described.operations -> notDescribed(Operation.UPDATE)
                        samples(described).isNotEmpty() && field == null -> RowOutcome(RowResult.NOT_APPLICABLE)
                        else -> KeptValue(this, described, checkNotNull(field)).body()
                    }
                }
            check(ConnectorCheck.KEPT_TOGETHER) { beside { together(it) } }
            check(ConnectorCheck.KEPT_SEPARATE) { beside { separate(it) } }
            check(ConnectorCheck.KEPT_REPLACED) { replaced() }
        }
    }
}

/** Prüfungen an einem Wert, den das Ziel nur durch einen anderen ersetzt. */
private class KeptValue(
    private val case: ConnectorCase,
    private val described: ConnectorClass,
    private val field: ConnectorFieldSample,
) {
    private val name = described.resourceClass
    private val key = case.placed(name, case.filled(described))

    private fun update(vararg fields: Pair<String, Set<TypedValue>>) =
        case.change(Operation.UPDATE, name, key, mapOf(*fields))

    /** Übergibt ein Feld derselben Klasse, das das Ziel leert. */
    fun beside(body: (ConnectorFieldSample) -> RowOutcome): RowOutcome =
        case.samples(described).firstOrNull { it.changeable && it.clearable }?.let(body)
            ?: RowOutcome.omitted("Klasse ohne Inhalt, den das Ziel entfernt")

    private fun expectKept(outcome: WriteOutcome, beside: ConnectorFieldSample?): RowOutcome {
        case.expectRejected(outcome, ErrorCode.CONNECTOR_PERMANENT_FAILURE)
        val found = case.found(name, key)
        case.expectField(found.fields, field.name, setOf(field.first))
        if (beside != null) case.expectField(found.fields, beside.name, beside.emptied)
        expectAtTarget(field.first)
        return RowOutcome.PASSED
    }

    private fun expectAtTarget(value: TypedValue) =
        oracle(case.target(name, key)?.fields?.get(field.name) == listOf(value)) {
            "am Ziel steht nicht allein der erwartete Wert"
        }

    fun together(beside: ConnectorFieldSample): RowOutcome =
        expectKept(update(field.name to emptySet(), beside.name to emptySet()), beside)

    fun separate(beside: ConnectorFieldSample): RowOutcome {
        case.expectApplied(update(beside.name to emptySet()))
        return expectKept(update(field.name to emptySet()), beside)
    }

    fun replaced(): RowOutcome {
        expectKept(update(field.name to emptySet()), null)
        case.expectApplied(update(field.name to setOf(field.second)))
        expectAtTarget(field.second)
        return RowOutcome.PASSED
    }
}

/** `PTC-CT-22`: Unter dem Schlüssel der Anlage steht ein Objekt des Tests mit anderem Inhalt. */
internal fun ConnectorCase.creationBesideExisting() {
    for (described in descriptor.classes) {
        fun check(check: ConnectorCheck, body: Creation.() -> Unit) =
            rows.row(check, described.resourceClass, Operation.CREATE) {
                if (Operation.CREATE !in described.operations) notDescribed(Operation.CREATE)
                else {
                    Creation(this, described).apply(body).expectUntouched()
                    RowOutcome.PASSED
                }
            }
        check(ConnectorCheck.CREATE_AFTER_READ) {
            put()
            expectPresent(create())
        }
        check(ConnectorCheck.CREATE_BETWEEN) { expectPresent(withChangeBefore(::put) { create() }) }
        check(ConnectorCheck.CREATE_LATE) {
            val outcome = during(ConnectorFault.WRITE_DELAYED, described.resourceClass, key) {
                create(outage = true).also { put() }
            }
            oracle(outcome is WriteOutcome.Unknown) { "apply liefert ${nameOf(outcome)} statt Unknown" }
        }
    }
}

private fun expectPresent(outcome: WriteOutcome) =
    oracle(outcome is WriteOutcome.AlreadyPresent || outcome is WriteOutcome.Retryable) {
        "apply liefert ${nameOf(outcome)} statt AlreadyPresent oder Retryable"
    }

/** Eine Anlage unter einem Schlüssel, den der Connector zuletzt frei las. */
private class Creation(private val case: ConnectorCase, private val described: ConnectorClass) {
    private val name = described.resourceClass
    val key = case.newKey(name)
    private val before = case.read(name, key)
    private var untouched: ConnectorTargetObject? = null

    init {
        oracle(before is ReadResult.Absent) { "read nennt ein Objekt, das es nicht gibt" }
    }

    /** Setzt das Objekt des Tests, auch in einem Feld, das der Deskriptor nicht nennt. */
    fun put() {
        val samples = case.samples(described)
        val unlisted = case.sample(described).unlisted?.let(::mapOf).orEmpty()
        val content = ConnectorTargetObject(
            samples.associate { it.name to listOf(it.second) }, case.members(described, 2).drop(1).toSet(), true,
            unlisted,
        )
        case.place(name, key, content)
        untouched = case.target(name, key)
    }

    fun create(outage: Boolean = false): WriteOutcome {
        val wanted = case.filled(described, case.members(described, 1).toSet())
        val fields = wanted.fields.mapValues { it.value.toSet() }
        return case.write(Operation.CREATE, name, key, fields, wanted.members, before, outage)
    }

    fun expectUntouched() = oracle(untouched != null && case.target(name, key) == untouched) {
        "das vorhandene Objekt ist verändert"
    }
}

/** `PTC-CT-38`: Felder außerhalb des Deskriptors und ein Aktivsein, das das Ziel nicht nennt. */
internal fun ConnectorCase.describedContent() {
    for (described in descriptor.classes) {
        rows.row(ConnectorCheck.UNLISTED_FIELD, described.resourceClass) { unlistedField(described) }
        rows.row(ConnectorCheck.STATE_NOT_SHOWN, described.resourceClass) {
            if (Operation.DISABLE in described.operations) stateNotShown(described)
            else RowOutcome.omitted("Klasse ohne DISABLE")
        }
    }
}

private fun ConnectorCase.unlistedField(described: ConnectorClass): RowOutcome {
    val name = described.resourceClass
    val unlisted = sample(described).unlisted
        ?: throw ContractError("Der Prüfaufbau nennt kein Feld außerhalb des Deskriptors")
    val key = placed(name, filled(described).copy(unlisted = mapOf(unlisted)))
    val documented = sample(described).documentedFields + listOfNotNull(described.identityField)
    val listed = documented + described.fields.map { it.name }
    for (fields in listOf(found(name, key).fields, item(name, key).fields)) {
        oracle(listed.containsAll(fields.keys)) { "ein Feld außerhalb des Deskriptors steht im Ergebnis" }
        samples(described).forEach { expectField(fields, it.name, setOf(it.first)) }
        oracle(documented.all { it in fields }) { "eine Angabe zu Kennung, Eigentum oder Teilen fehlt" }
    }
    return RowOutcome.PASSED
}

private fun ConnectorCase.stateNotShown(described: ConnectorClass): RowOutcome {
    val name = described.resourceClass
    val key = placed(name, filled(described))
    during(ConnectorFault.STATE_NOT_SHOWN, name, key) {
        val result = read(name, key)
        oracle(result is ReadResult.Unreadable) { "read liefert ${nameOf(result)} statt Unreadable" }
        oracle(item(name, key).active == null) { "list nennt ein Aktivsein, das das Ziel nicht nennt" }
    }
    return RowOutcome.PASSED
}
