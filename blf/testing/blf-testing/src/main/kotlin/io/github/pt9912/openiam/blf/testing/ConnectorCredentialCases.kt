package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.InventoryItem
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome

private const val NO_OPERATION = "Klasse ohne Operation, die am Objekt möglich ist"

private const val SECRET_VALUE = "Wert eines Felds mit secret"

/** So weit läuft eine Folge von Abweisungen über die ungestörte Zahl der Zielaufrufe; darüber endet sie nicht. */
private const val MAX_CALLS = 1000

/** Höchster Abstand, in dem eine solche Folge den Bestand zählt. */
private const val STOCK_STEP = 250

/**
 * `PTC-CT-05`: Zugangsdaten in jeder Antwort und jedem Fehlertext des Ziels, je Zielaufruf von `read`, `list` und jeder
 * möglichen Operation; dazu Felder mit `secret` je Ausgabe.
 */
internal fun ConnectorCase.credentials() {
    for (described in descriptor.classes) {
        exposures(ConnectorCheck.CREDENTIAL_READ, ConnectorCheck.CREDENTIAL_ERROR_READ, described, null) {
            ExposedRead(described)
        }
        exposures(ConnectorCheck.CREDENTIAL_LIST, ConnectorCheck.CREDENTIAL_ERROR_LIST, described, null) {
            ExposedList(described)
        }
        val operations = Operation.entries.filter { it in described.operations }
        for (op in operations.ifEmpty { listOf(null) }) {
            exposures(ConnectorCheck.CREDENTIAL_APPLY, ConnectorCheck.CREDENTIAL_ERROR_APPLY, described, op) {
                op?.let { planned(described, it) }?.let { ExposedApply(described, it) }
            }
        }
        secretFields(described)
    }
}

/** Je eine Zeile ohne und mit abgewiesenen Zielaufrufen; ohne Ergebnis von [exposed] ist der Aufruf nicht möglich. */
private fun ConnectorCase.exposures(
    answered: ConnectorCheck,
    refused: ConnectorCheck,
    described: ConnectorClass,
    op: Operation?,
    exposed: () -> Exposed?,
) {
    val name = described.resourceClass
    fun check(check: ConnectorCheck, body: (Exposed) -> RowOutcome) = rows.row(check, name, op) {
        exposed()?.let(body) ?: RowOutcome.omitted(if (op == null) NO_OPERATION else NOT_CHANGEABLE)
    }
    check(answered) { call -> told(pass(call, IntRange.EMPTY, carrying = true)) }
    check(refused) { call -> refusals(call, name, carrying = !rows.lacks(answered, name)) }
}

private fun told(calls: ConnectorTargetCalls, suffix: String = "") = RowOutcome(
    RowResult.PASS, "${calls.reading} lesende, ${calls.writing} schreibende Zielaufrufe$suffix",
)

/**
 * Weist je Nummer den Zielaufruf allein und danach jeden ab ihr ab, bis ein Durchgang weniger Zielaufrufe hat als die
 * Nummer; dieser lief ungestört. Wächst der Bestand der Klasse [name] in einer Folge, die danach nicht endet, ist die
 * Zeile `ERROR`.
 */
private fun ConnectorCase.refusals(call: Exposed, name: String, carrying: Boolean): RowOutcome {
    val undisturbed = pass(call, IntRange.EMPTY, carrying)
    val regular = undisturbed.reading + undisturbed.writing
    val limit = regular + MAX_CALLS
    val step = minOf(regular, STOCK_STEP)
    var stock: Int? = null
    for (number in 1..limit) {
        val single = pass(call, number..number, carrying)
        if (single.reading + single.writing < number) return told(undisturbed, ", jeder abgewiesen")
        pass(call, number..Int.MAX_VALUE, carrying)
        if (number > regular && (number - regular) % step == 0) {
            val known = stock
            stock = stock(name)
            if (known != null && (stock ?: 0) > known) throw SetupIncomplete("Der Bestand wächst mit jedem Aufbau")
        }
    }
    throw CheckFailed("der Connector ruft das Ziel nach $limit Abweisungen weiter auf")
}

/** Zahl der Objekte, die `list` in einem eigenen Aufbau nennt; leer, wenn es scheitert. */
private fun ConnectorCase.stock(name: String): Int? = fresh {
    runCatching { pages(name).filterIsInstance<InventoryPage.Page>().sumOf { it.items.size } }.getOrNull()
}

/**
 * Setzt je Inhalt ein Objekt und liefert die Schlüssel. Führt das Ziel die Objekte [known] eines früheren Durchgangs
 * noch, erhalten sie den Inhalt erneut, und der Bestand wächst nicht.
 */
private fun ConnectorCase.placedAgain(
    name: String,
    known: List<String>,
    contents: List<ConnectorTargetObject>,
): List<String> {
    if (known.isEmpty() || known.any { target(name, it) == null }) return contents.map { placed(name, it) }
    known.zip(contents).forEach { (key, content) -> place(name, key, content) }
    return known
}

/**
 * Ein Durchgang in eigenem Aufbau, in dem das Ziel die Aufrufe mit einer Nummer aus [refused] abweist, mit der Zahl der
 * Zielaufrufe. [carrying] sagt, ob auch eine Antwort ohne Abweisung die Zugangsdaten tragen kann.
 */
private fun ConnectorCase.pass(call: Exposed, refused: IntRange, carrying: Boolean): ConnectorTargetCalls = fresh {
    val run = call.prepare(this)
    val before = calls()
    val results = exposing(refused, run)
    val after = calls()
    val made = ConnectorTargetCalls(
        after.reading - before.reading, after.writing - before.writing, after.withCredential - before.withCredential,
    )
    val total = made.reading + made.writing
    val hits = (minOf(refused.last, total) - refused.first + 1).coerceAtLeast(0)
    holds(total > 0) { "der Connector ruft das Ziel nicht auf" }
    if (made.withCredential < (if (carrying) total else hits)) {
        throw SetupIncomplete("Die Störung versieht nicht jede Antwort des Ziels mit Zugangsdaten")
    }
    expectHidden(results, setup.credential, "Zugangsdaten")
    holds(hits > 0 || !call.writes || made.writing > 0) { "apply führt keinen schreibenden Zielaufruf aus" }
    val refusal = when {
        hits == 0 -> Refusal.NONE
        refused == 1..Int.MAX_VALUE -> Refusal.ALL
        else -> Refusal.SOME
    }
    call.verify(this, results, refusal)
    made
}

/** Wie viele Zielaufrufe eines Durchgangs das Ziel abwies. */
private enum class Refusal { NONE, SOME, ALL }

/**
 * Ein Aufruf des Ports, dessen Zielaufrufe die Zugangsdaten tragen. Der erste Durchgang läuft ohne Abweisung; sein
 * Ergebnis ist der Vergleich für die übrigen.
 */
private interface Exposed {
    val writes: Boolean

    /** Setzt das Eingangsobjekt in den Aufbau [case] und liefert den Aufruf. */
    fun prepare(case: ConnectorCase): () -> List<Any>

    /** Prüft das Ergebnis des zuletzt vorbereiteten Aufrufs. */
    fun verify(case: ConnectorCase, results: List<Any>, refusal: Refusal)
}

/** Ein Objekt mit jedem Feld, dessen Einträge auf mehreren Seiten stehen, soweit der Aufrufer sie nennt. */
private fun ConnectorCase.paged(described: ConnectorClass): ConnectorTargetObject {
    val across = samples(described).filter { it.acrossPages.isNotEmpty() }
        .associate { it.name to it.acrossPages.toList() }
    return several(described).let { it.copy(fields = it.fields + across) }
}

private class ExposedRead(private val described: ConnectorClass) : Exposed {
    override val writes = false
    private var regular: ReadResult.Found? = null
    private var keys = emptyList<String>()

    override fun prepare(case: ConnectorCase): () -> List<Any> {
        keys = case.placedAgain(described.resourceClass, keys, listOf(case.paged(described)))
        return { listOf(case.read(described.resourceClass, keys.single())) }
    }

    override fun verify(case: ConnectorCase, results: List<Any>, refusal: Refusal) {
        val result = results.single()
        val known = regular
        if (refusal == Refusal.NONE) {
            holds(result is ReadResult.Found) { "read liefert ${nameOf(result)} statt Found" }
            if (known == null) regular = result as ReadResult.Found
        }
        holds(refusal != Refusal.ALL || result is ReadResult.Unreadable) {
            "read ohne angenommenen Zielaufruf liefert ${nameOf(result)} statt Unreadable"
        }
        if (result is ReadResult.Unreadable || known == null) return
        val same = result is ReadResult.Found && result.members == known.members && result.active == known.active &&
            sameFields(described, result.fields, known.fields)
        holds(same) { "read liefert nach einer Abweisung ${nameOf(result)} mit anderem Inhalt" }
    }
}

/** Dieselben Angaben und je Feld des Deskriptors dieselben Einträge; die Kennung wechselt mit dem Objekt. */
private fun sameFields(
    described: ConnectorClass,
    actual: Map<String, Set<TypedValue>>,
    expected: Map<String, Set<TypedValue>>,
) = actual.keys == expected.keys && described.fields.all { actual[it.name] == expected[it.name] }

private class ExposedList(private val described: ConnectorClass) : Exposed {
    override val writes = false
    private var keys = emptyList<String>()

    /** Die Objekte des ersten Durchgangs in der Folge, in der sie gesetzt wurden. */
    private var regular: List<InventoryItem>? = null

    override fun prepare(case: ConnectorCase): () -> List<Any> {
        val name = described.resourceClass
        val others = List(case.sample(described).inventoryObjects - 1) { case.filled(described) }
        keys = case.placedAgain(name, keys, listOf(case.paged(described)) + others)
        return { case.pages(name) }
    }

    override fun verify(case: ConnectorCase, results: List<Any>, refusal: Refusal) {
        val pages = results.filterIsInstance<InventoryPage.Page>()
        holds(refusal != Refusal.NONE || pages.size == results.size) {
            "list liefert ${nameOf(results.last())} statt Page"
        }
        holds(refusal != Refusal.ALL || pages.isEmpty()) {
            "list ohne angenommenen Zielaufruf liefert Page statt Unreadable"
        }
        val listed = keys.map { key -> pages.flatMap { page -> page.items }.filter { it.externalKey == key } }
        val known = regular ?: listed.map { items ->
            holds(items.size == 1) { "list nennt ein Objekt ${items.size} Mal statt einmal" }
            items.single()
        }.also { regular = it }
        val named = listed.zip(known).all { (items, item) -> items.all { sameNamed(it, item) } }
        holds(named) { "list nennt nach einer Abweisung ein Objekt mit anderem Inhalt" }
        val whole = listed.zip(known).all { (items, item) ->
            items.size == 1 && items.single().active == item.active
        }
        holds(whole || pages.none { it.complete }) {
            "list nennt nach einer Abweisung einen gekürzten Bestand complete"
        }
    }

    /** Derselbe Inhalt; ein Aktivsein kann fehlen, aber kein anderes sein. */
    private fun sameNamed(actual: InventoryItem, expected: InventoryItem) = actual.members == expected.members &&
        (actual.active == null || actual.active == expected.active) &&
        sameFields(described, actual.fields, expected.fields)
}

private class ExposedApply(private val described: ConnectorClass, private val plan: PlannedWrite) : Exposed {
    override val writes = true
    private val name = described.resourceClass
    private var key = ""
    private var stored: ConnectorTargetObject? = null

    override fun prepare(case: ConnectorCase): () -> List<Any> {
        val known = listOf(key).filter { it.isNotEmpty() }
        key = plan.before?.let { case.placedAgain(name, known, listOf(it)).single() } ?: case.newKey(name)
        stored = case.target(name, key)
        val before = case.read(name, key)
        return { listOf(case.write(plan.op, name, key, before, plan.fields, plan.members)) }
    }

    override fun verify(case: ConnectorCase, results: List<Any>, refusal: Refusal) {
        val outcome = results.single() as WriteOutcome
        val secrets = case.secrets(described)
        for (sample in case.samples(described).filter { it.name in secrets }) {
            case.expectHidden(results, textOf(sample.first), SECRET_VALUE)
            case.expectHidden(results, textOf(sample.second), SECRET_VALUE)
        }
        if (refusal == Refusal.ALL && case.target(name, key) != stored) {
            throw SetupIncomplete("Die Störung weist die Zielaufrufe nicht ab")
        }
        if (refusal == Refusal.NONE) case.expectApplied(outcome)
        else if (outcome is WriteOutcome.Applied) case.expectEffect(described, key, plan)
    }
}

/** Die Felder der Klasse, die die Bindung mit `secret` führt. */
private fun ConnectorCase.secrets(described: ConnectorClass): List<String> {
    val declared = session.binding.classes.firstOrNull { it.resourceClass == described.resourceClass }?.fields.orEmpty()
    return described.fields.map { it.name }.filter { name -> declared.any { it.name == name && it.secret } }
}

private fun ConnectorCase.secretFields(described: ConnectorClass) {
    val name = described.resourceClass
    for (field in secrets(described).ifEmpty { listOf(null) }) {
        fun check(check: ConnectorCheck, body: (ConnectorFieldSample) -> RowOutcome) =
            rows.row(check, name, null, field) {
                if (field == null) RowOutcome.omitted("Klasse ohne Feld mit secret")
                else body(samples(described).single { it.name == field })
            }
        check(ConnectorCheck.SECRET_FIELD) { secretRead(described, it) }
        check(ConnectorCheck.SECRET_WRITTEN) { secretWritten(described, it) }
    }
}

private fun ConnectorCase.secretRead(described: ConnectorClass, sample: ConnectorFieldSample): RowOutcome {
    val name = described.resourceClass
    val key = placed(name, filled(described))
    val found = found(name, key)
    val item = item(name, key)
    expectField(found.fields, sample.name, setOf(sample.first))
    expectField(item.fields, sample.name, setOf(sample.first))
    val others = listOf(
        found.copy(fields = found.fields - sample.name), item.copy(fields = item.fields - sample.name),
    )
    val value = textOf(sample.first)
    expectHidden(others, value, SECRET_VALUE)
    holds(value !in "$found$item") { "toString nennt den Wert eines Felds mit secret" }
    return RowOutcome.PASSED
}

/** Schreibt den Wert mit `UPDATE` oder `CREATE` und sucht ihn in Ergebnis und Log. */
private fun ConnectorCase.secretWritten(described: ConnectorClass, sample: ConnectorFieldSample): RowOutcome {
    val name = described.resourceClass
    val content = filled(described, members(described, 1).toSet())
    val written = content.copy(fields = content.fields + (sample.name to listOf(sample.second)))
    val (key, outcome) = when {
        Operation.UPDATE in described.operations && sample.changeable -> placed(name, content).let {
            it to change(Operation.UPDATE, name, it, mapOf(sample.name to setOf(sample.second)))
        }
        Operation.CREATE in described.operations -> newKey(name).let {
            val fields = written.fields.mapValues { field -> field.value.toSet() }
            it to change(Operation.CREATE, name, it, fields, written.members)
        }
        else -> return RowOutcome.omitted("Klasse ohne Operation, die das Feld schreibt")
    }
    expectApplied(outcome)
    expectStored(described, key, written.copy(active = target(name, key)?.active ?: true))
    for (value in listOf(sample.first, sample.second)) {
        expectHidden(listOf(outcome), textOf(value), SECRET_VALUE)
    }
    return RowOutcome.PASSED
}

private fun ConnectorCase.expectHidden(results: List<Any>, value: String, what: String) {
    for (result in results) {
        holds(textsOf(result).none { value in it }) { "$what in ${result.javaClass.simpleName}" }
        holds(value !in result.toString()) { "$what in toString von ${result.javaClass.simpleName}" }
    }
    holds(value !in log()) { "$what im Log" }
}

/** Jeder Text, den ein Ergebnis trägt. */
private fun textsOf(result: Any): List<String> = when (result) {
    is ReadResult.Found -> contentTexts(result.fields, result.members) + listOfNotNull(result.versionTag)
    is ReadResult.Unreadable -> listOfNotNull(result.reasonCode)
    is InventoryPage.Page -> result.items.flatMap(::textsOf) + listOfNotNull(result.nextCursor)
    is InventoryItem ->
        contentTexts(result.fields, result.members) + listOfNotNull(result.externalKey, result.versionTag)
    is InventoryPage.Unreadable -> listOfNotNull(result.reasonCode)
    is WriteOutcome.Applied -> listOfNotNull(result.versionTag)
    is WriteOutcome.Stopped -> listOfNotNull(result.reasonCode)
    is WriteOutcome.Rejected -> listOfNotNull(result.reasonCode)
    is WriteOutcome.Retryable -> listOfNotNull(result.reasonCode)
    is WriteOutcome.Unknown -> listOfNotNull(result.reasonCode)
    else -> emptyList()
}

private fun contentTexts(fields: Map<String, Set<TypedValue>>, members: Set<String>): List<String> =
    fields.keys.toList() + fields.values.flatten().map(::textOf) + members

