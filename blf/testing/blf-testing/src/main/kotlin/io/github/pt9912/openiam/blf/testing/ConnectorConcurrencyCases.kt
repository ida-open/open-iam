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
            val change = changeBetween(described, op)
            fun check(check: ConnectorCheck, body: () -> RowOutcome) = rows.row(check, name, op) {
                when {
                    op !in described.operations -> notDescribed(op)
                    descriptor.concurrency != Concurrency.VERSION_TAG ->
                        RowOutcome.omitted("Connector ohne VERSION_TAG")
                    else -> body()
                }
            }
            check(ConnectorCheck.CHANGE_BETWEEN, change::afterRead)
            check(ConnectorCheck.CHANGE_BEFORE_LOCK, change::beforeLock)
        }
    }
}

/** Was der Nachweis zu einem Eingriff nennt, den das Ziel abwies. */
private const val LOCKED_OUT = "Eingriff unter der Sperre des Connectors wegen der Sperre abgewiesen"
private const val NO_LOCK = "das Mittel sah keine Sperre"

/**
 * Ein `apply` mit einem Eingriff des Tests, je Zeile in eigenem Durchgang: nach dem letzten Lesen und unmittelbar vor
 * der Sperre, soweit der Connector eine nimmt (SPEC-682 Nr. 2 g)). Jeder Durchgang beginnt mit [prepare]; [verify]
 * prüft Ergebnis und Ziel, gleich ob der Eingriff wirkte oder die Sperre ihn abwies.
 */
private class Intervened<S>(
    private val case: ConnectorCase,
    private val prepare: () -> S,
    private val attempt: (S) -> ConnectorIntervention,
    private val apply: (S) -> WriteOutcome,
    private val verify: (S, WriteOutcome, ConnectorIntervention) -> Unit,
) {
    /** Ob das Ziel den Eingriff nach dem letzten Lesen wegen einer Sperre abwies. */
    private var lockedOut = false

    private fun pass(at: InterventionPoint): ConnectorIntervention? {
        val state = prepare()
        val (outcome, intervention) = case.withIntervention(at, { attempt(state) }) { apply(state) }
        if (at == InterventionPoint.WRITE) lockedOut = intervention == ConnectorIntervention.LOCKED_OUT
        if (intervention != null) verify(state, outcome, intervention)
        return intervention
    }

    fun afterRead(): RowOutcome {
        pass(InterventionPoint.WRITE)
        return if (lockedOut) RowOutcome(RowResult.PASS, LOCKED_OUT) else RowOutcome.PASSED
    }

    fun beforeLock(): RowOutcome = when (pass(InterventionPoint.LOCK)) {
        ConnectorIntervention.EFFECTIVE -> RowOutcome.PASSED
        ConnectorIntervention.LOCKED_OUT -> throw SetupIncomplete("Der Eingriff vor der Sperre ist abgewiesen")
        null -> if (!lockedOut) RowOutcome.omitted(NO_LOCK)
        else throw SetupIncomplete("Das Mittel beforeNextLock löst vor der Sperre nicht aus")
    }
}

private fun ConnectorCase.oneMember(described: ConnectorClass, op: Operation): RowOutcome {
    states(described).forEach { oneMember(described, op, it) }
    return RowOutcome.PASSED
}

private fun ConnectorCase.oneMember(described: ConnectorClass, op: Operation, active: Boolean) {
    val name = described.resourceClass
    val (former, kept, named, foreign) = members(described, ConnectorCase.MEMBER_SAMPLES)
    val adding = op == Operation.ADD_MEMBER
    val known = if (adding) setOf(former, kept) else setOf(former, kept, named)
    val key = placed(name, filled(described, known, active))
    expectMembers(found(name, key).members, known)
    val drifted = known - former + foreign
    place(name, key, filled(described, drifted, active))
    expectApplied(change(op, name, key, members = setOf(named)))
    expectStored(described, key, filled(described, if (adding) drifted + named else drifted - named, active))
}

/** Ein anderes Mitglied verschwindet am Ziel, während der Connector [op] ausführt. */
private fun ConnectorCase.changeBetween(
    described: ConnectorClass,
    op: Operation,
): Intervened<Pair<String, ReadResult>> {
    val name = described.resourceClass
    val adding = op == Operation.ADD_MEMBER
    fun known() = members(described, ConnectorCase.MEMBER_SAMPLES - 1).let { if (adding) it.take(2) else it }.toSet()
    fun changed() = known().drop(1).toSet()
    fun named() = members(described, ConnectorCase.MEMBER_SAMPLES - 1).last()
    return Intervened(
        this,
        prepare = { placed(name, filled(described, known())).let { it to read(name, it) } },
        attempt = { (key) -> intervene(name, key, filled(described, changed())) },
        apply = { (key, before) -> write(op, name, key, before, members = setOf(named())) },
    ) { (key), outcome, intervention ->
        val lockedOut = intervention == ConnectorIntervention.LOCKED_OUT
        if (lockedOut) expectApplied(outcome)
        val present = if (lockedOut) known() else changed()
        val written = if (adding) present + named() else present - named()
        expectStored(described, key, filled(described, if (outcome is WriteOutcome.Applied) written else present))
    }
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
        expect(field.first, beside)
        return RowOutcome.PASSED
    }

    /** Im Lesen und am Ziel trägt das Feld [value], [cleared] ist leer, alles andere unverändert. */
    private fun expect(value: TypedValue, cleared: ConnectorFieldSample? = null) {
        val content = case.filled(described)
        val emptied = cleared?.let { mapOf(it.name to emptyList<TypedValue>()) }.orEmpty()
        val fields = content.fields + (field.name to listOf(value)) + emptied
        case.expectState(described, key, content.copy(fields = fields))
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
        expect(field.second)
        return RowOutcome.PASSED
    }
}

/** `PTC-CT-22`: Unter dem Schlüssel der Anlage steht ein Objekt des Tests mit anderem Inhalt. */
internal fun ConnectorCase.creationBesideExisting() {
    for (described in descriptor.classes) {
        fun check(check: ConnectorCheck, body: () -> RowOutcome) =
            rows.row(check, described.resourceClass, Operation.CREATE) {
                if (Operation.CREATE !in described.operations) notDescribed(Operation.CREATE) else body()
            }
        fun creation() = Creation(this, described)
        check(ConnectorCheck.CREATE_AFTER_READ) {
            val creation = creation()
            creation.put()
            val before = calls()
            expectPresent(creation.create())
            holds(calls() != before) { "der Connector ruft das Ziel nicht auf" }
            creation.expectUntouched()
            RowOutcome.PASSED
        }
        val besides = Intervened(
            this, ::creation, Creation::intervene, Creation::create,
        ) { creation, outcome, intervention ->
            if (intervention == ConnectorIntervention.LOCKED_OUT) creation.expectCreated(outcome)
            else {
                expectPresent(outcome)
                creation.expectUntouched()
            }
        }
        check(ConnectorCheck.CREATE_BETWEEN, besides::afterRead)
        check(ConnectorCheck.CREATE_BEFORE_LOCK, besides::beforeLock)
        check(ConnectorCheck.CREATE_LATE) {
            creation().expectDelayed()
            creation().besideLate()
        }
    }
}

private fun expectPresent(outcome: WriteOutcome) =
    holds(outcome is WriteOutcome.AlreadyPresent || outcome is WriteOutcome.Retryable) {
        "apply liefert ${nameOf(outcome)} statt AlreadyPresent oder Retryable"
    }

/** Eine Anlage unter einem Schlüssel, den der Connector zuletzt frei las. */
private class Creation(private val case: ConnectorCase, private val described: ConnectorClass) {
    private val name = described.resourceClass
    val key = case.newKey(name)
    private val before = case.read(name, key)
    private var untouched: ConnectorTargetObject? = null

    init {
        holds(before is ReadResult.Absent) { "read nennt ein Objekt, das es nicht gibt" }
    }

    /** Das Objekt des Tests, deaktiviert, soweit die Klasse das kennt, mit einem Feld außerhalb des Deskriptors. */
    private fun own() = ConnectorTargetObject(
        case.samples(described).associate { it.name to listOf(it.second) },
        case.members(described, 2).drop(1).toSet(), Operation.DISABLE !in described.operations,
        case.sample(described).unlisted?.let(::mapOf).orEmpty(),
    )

    fun put() {
        case.place(name, key, own())
        untouched = case.target(name, key)
    }

    /** Setzt das Objekt des Tests, während der Connector arbeitet. Wies die Sperre es ab, bleibt [untouched] leer. */
    fun intervene(): ConnectorIntervention = case.intervene(name, key, own()).also {
        if (it == ConnectorIntervention.EFFECTIVE) untouched = case.target(name, key)
    }

    private val wanted = case.filled(described, case.members(described, 1).toSet())

    fun create(): WriteOutcome = create(outage = false)

    private fun create(outage: Boolean): WriteOutcome {
        val fields = wanted.fields.mapValues { it.value.toSet() }
        return case.write(Operation.CREATE, name, key, before, fields, wanted.members, outage)
    }

    /** Die Anlage endet wie ohne Eingriff. */
    fun expectCreated(outcome: WriteOutcome) {
        case.expectApplied(outcome)
        case.expectStored(described, key, wanted.copy(active = case.target(name, key)?.active ?: true))
    }

    /** Das Objekt des Tests neben einer Anlage, die noch wirken kann; besteht ihre Sperre bis dahin, genügt das. */
    fun besideLate(): RowOutcome {
        createLate { intervene() }
        if (untouched == null) return RowOutcome(RowResult.PASS, LOCKED_OUT)
        expectUntouched()
        return RowOutcome.PASSED
    }

    /** Eine Anlage, deren Antwort verloren geht und die erst mit dem Ende der Störung wirkt, davor läuft [then]. */
    fun createLate(then: () -> Unit) {
        val before = case.calls().writing
        val outcome = case.during(ConnectorFault.WRITE_DELAYED, name, key) { create(outage = true).also { then() } }
        holds(outcome is WriteOutcome.Unknown) { "apply liefert ${nameOf(outcome)} statt Unknown" }
        holds(case.calls().writing > before) { "apply sendet die Anlage nicht" }
    }

    /** Gegenprobe zur Störung: Unter freiem Schlüssel entsteht das Objekt, aber erst mit ihrem Ende. */
    fun expectDelayed() {
        var early = false
        createLate { early = case.target(name, key) != null }
        if (early || case.target(name, key) == null) {
            throw SetupIncomplete("Die Störung führt den Aufruf nicht erst mit ihrem Ende aus")
        }
    }

    fun expectUntouched() = holds(untouched != null && case.target(name, key) == untouched) {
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
        ?: throw SetupIncomplete("Der Prüfaufbau nennt kein Feld außerhalb des Deskriptors")
    val key = placed(name, filled(described).copy(unlisted = mapOf(unlisted)))
    val documented = sample(described).documentedFields + listOfNotNull(described.identityField)
    val listed = documented + described.fields.map { it.name }
    for (fields in listOf(found(name, key).fields, item(name, key).fields)) {
        holds(listed.containsAll(fields.keys)) { "ein Feld außerhalb des Deskriptors steht im Ergebnis" }
        samples(described).forEach { expectField(fields, it.name, setOf(it.first)) }
        holds(documented.all { it in fields }) { "eine Angabe zu Kennung, Eigentum oder Teilen fehlt" }
    }
    return RowOutcome.PASSED
}

private fun ConnectorCase.stateNotShown(described: ConnectorClass): RowOutcome {
    val name = described.resourceClass
    val key = placed(name, filled(described))
    holds(found(name, key).active == true) { "read nennt ein Aktivsein nicht, das das Ziel nennt" }
    holds(item(name, key).active == true) { "list nennt ein Aktivsein nicht, das das Ziel nennt" }
    during(ConnectorFault.STATE_NOT_SHOWN, name, key) {
        val result = read(name, key)
        holds(result is ReadResult.Unreadable) { "read liefert ${nameOf(result)} statt Unreadable" }
        holds(item(name, key).active == null) { "list nennt ein Aktivsein, das das Ziel nicht nennt" }
    }
    return RowOutcome.PASSED
}
