package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.InventoryCoverage
import io.github.pt9912.openiam.blf.provisioning.api.InventoryItem
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.WriteOutcome

private const val NO_OPERATION = "Klasse ohne Operation, die am Objekt möglich ist"

/** Zahlen ohne führende Null, auch in der Vorabversion; Build-Metadaten sind frei (SemVer 2.0). */
internal val SEMVER = Regex(
    "(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)" +
        "(-(0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)(\\.(0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*)?" +
        "(\\+[0-9a-zA-Z-]+(\\.[0-9a-zA-Z-]+)*)?",
)

/** `PTC-CT-02`: je Klasse jede Operation, die der Deskriptor für sie nicht nennt. */
internal fun ConnectorCase.undescribedOperations() {
    for (described in descriptor.classes) {
        val name = described.resourceClass
        val undescribed = Operation.entries.filterNot { it in described.operations }
        if (undescribed.isEmpty()) {
            rows.row(ConnectorCheck.UNDESCRIBED, name) { RowOutcome.omitted("jede Operation beschrieben") }
        }
        for (op in undescribed) {
            rows.row(ConnectorCheck.UNDESCRIBED, name, op) {
                val content = filled(described)
                val key = if (op == Operation.CREATE) newKey(name) else placed(name, content)
                val fields = if (op == Operation.CREATE || op == Operation.UPDATE) {
                    content.fields.mapValues { it.value.toSet() }
                } else emptyMap()
                val members = if (op in ConnectorCase.MEMBER_OPERATIONS) setOf("contract-member") else emptySet()
                val uncounted = calls()
                val read = read(name, key)
                holds(if (op == Operation.CREATE) read is ReadResult.Absent else read is ReadResult.Found) {
                    "read liefert vor dem Aufruf ${nameOf(read)}"
                }
                val before = calls()
                if (before == uncounted) throw SetupIncomplete("Das Mittel calls zählt einen lesenden Zielaufruf nicht")
                expectRejected(write(op, name, key, read, fields, members), ErrorCode.CAPABILITY_MISSING)
                holds(calls() == before) { "apply ruft das Ziel auf" }
                RowOutcome.PASSED
            }
        }
    }
}

/** `PTC-CT-04`: Seiten, unvollständiger und nicht lesbarer Bestand je Klasse. */
internal fun ConnectorCase.inventory() {
    for (described in descriptor.classes) {
        val name = described.resourceClass
        rows.row(ConnectorCheck.INVENTORY_PAGES, name) {
            val keys = List(sample(described).inventoryObjects) { placed(name, filled(described)) }
            val pages = readablePages(name)
            holds(pages.dropLast(1).none { it.complete }) { "list nennt vor der letzten Seite complete" }
            holds(pages.last().complete || descriptor.inventory == InventoryCoverage.PARTIAL) {
                "list nennt den ganzen Bestand nicht complete"
            }
            val listed = pages.flatMap { page -> page.items.map { it.externalKey } }
            holds(keys.all { key -> listed.count { it == key } == 1 }) { "list nennt nicht jedes Objekt einmal" }
            if (pages.size > 1) RowOutcome.PASSED
            else RowOutcome.omitted("list nennt den Bestand auf einer Seite, der Seitenwechsel lief nicht")
        }
        rows.row(ConnectorCheck.INVENTORY_INCOMPLETE, name) {
            placed(name, filled(described))
            val complete = readablePages(name).last().complete
            holds(complete || descriptor.inventory == InventoryCoverage.PARTIAL) {
                "list nennt den ganzen Bestand nicht complete"
            }
            val pages = during(ConnectorFault.INVENTORY_INCOMPLETE, name, null) { pages(name, outage = true) }
            holds(pages.none { it is InventoryPage.Page && it.complete }) {
                "list nennt einen unvollständigen Bestand complete"
            }
            if (complete) RowOutcome.PASSED else RowOutcome.omitted("list nennt den Bestand auch sonst unvollständig")
        }
        rows.row(ConnectorCheck.INVENTORY_UNREADABLE, name) {
            placed(name, filled(described))
            readablePages(name)
            val pages = during(ConnectorFault.INVENTORY_UNREADABLE, name, null) { pages(name, outage = true) }
            holds(pages.last() is InventoryPage.Unreadable) {
                "list liefert ${nameOf(pages.last())} statt Unreadable"
            }
            RowOutcome.PASSED
        }
    }
}

/** Alle Seiten eines ganz lesbaren Bestands. */
private fun ConnectorCase.readablePages(resourceClass: String): List<InventoryPage.Page> = pages(resourceClass).map {
    holds(it is InventoryPage.Page) { "list liefert ${nameOf(it)} statt Page" }
    it as InventoryPage.Page
}

/** `PTC-CT-05`: Zugangsdaten aus Antwort und Fehlertext des Ziels je Aufruf und Felder mit `secret` je Ausgabe. */
internal fun ConnectorCase.credentials() {
    for (described in descriptor.classes) {
        val name = described.resourceClass
        fun check(check: ConnectorCheck, fault: ConnectorFault, prepare: () -> ExposedCall?) = rows.row(check, name) {
            prepare()?.let { RowOutcome.PASSED.also { _ -> exposed(name, fault, it) } }
                ?: RowOutcome.omitted(NO_OPERATION)
        }
        val reading = {
            val key = placed(name, filled(described))
            ExposedCall(key) { listOf(read(name, key)) }
        }
        val listing = { ExposedCall(placed(name, filled(described))) { pages(name) } }
        val writing = { possibleWrite(described) }
        check(ConnectorCheck.CREDENTIAL_READ, ConnectorFault.CREDENTIAL_IN_ANSWER, reading)
        check(ConnectorCheck.CREDENTIAL_LIST, ConnectorFault.CREDENTIAL_IN_ANSWER, listing)
        check(ConnectorCheck.CREDENTIAL_APPLY, ConnectorFault.CREDENTIAL_IN_WRITE_ANSWER, writing)
        check(ConnectorCheck.CREDENTIAL_ERROR_READ, ConnectorFault.CREDENTIAL_IN_ERROR, reading)
        check(ConnectorCheck.CREDENTIAL_ERROR_LIST, ConnectorFault.CREDENTIAL_IN_ERROR, listing)
        check(ConnectorCheck.CREDENTIAL_ERROR_APPLY, ConnectorFault.CREDENTIAL_IN_WRITE_ERROR, writing)
        secretFields(described)
    }
}

/** Ein Aufruf des Ports zum Objekt unter [key], dessen Antwort das Ziel mit Zugangsdaten versieht. */
private class ExposedCall(val key: String, val writes: Boolean = false, val call: () -> List<Any>)

/**
 * Der Aufruf erreicht das Ziel, dessen Antwort trägt die Zugangsdaten, und keine Ausgabe nennt sie. Bei einem `apply`
 * trägt sie allein die Antwort auf den Aufruf, der schreibt oder einen Entwurf füllt; ein abgelehntes Füllen zählt
 * nicht als schreibend.
 */
private fun ConnectorCase.exposed(resourceClass: String, fault: ConnectorFault, exposed: ExposedCall) {
    val refused = fault in REFUSING
    val (before, results) = during(fault, resourceClass, exposed.key) {
        if (exposed.writes) expectUnexposedRead(resourceClass, exposed.key)
        calls() to exposed.call()
    }
    val after = calls()
    val reached = after.withCredential > before.withCredential || after.writing > before.writing ||
        !exposed.writes && after.reading > before.reading
    holds(reached) { "der Connector ruft das Ziel nicht auf" }
    if (after.withCredential == before.withCredential) {
        throw SetupIncomplete("Die Störung versieht keine Antwort des Ziels mit Zugangsdaten")
    }
    val last = results.last()
    val denies = last is ReadResult.Unreadable || last is InventoryPage.Unreadable ||
        last is WriteOutcome && last !is WriteOutcome.Applied
    holds(!refused || denies) { "ein abgelehnter Aufruf endet mit ${nameOf(last)}" }
    expectHidden(results, setup.credential, "Zugangsdaten")
}

private val REFUSING = setOf(ConnectorFault.CREDENTIAL_IN_ERROR, ConnectorFault.CREDENTIAL_IN_WRITE_ERROR)

/** Gegenprobe zur Störung am Schreiben: Ein Lesen trägt keine Zugangsdaten. */
private fun ConnectorCase.expectUnexposedRead(resourceClass: String, key: String) {
    val before = calls().withCredential
    read(resourceClass, key)
    if (calls().withCredential != before) throw SetupIncomplete("Die Störung am Schreiben trifft auch das Lesen")
}

/** Die Operationen in der Folge, in der [possibleWrite] sie wählt. */
private val WRITES = listOf(
    Operation.UPDATE, Operation.ADD_MEMBER, Operation.REMOVE_MEMBER, Operation.DISABLE, Operation.ENABLE,
    Operation.DELETE, Operation.CREATE,
)

/** Ein schreibender Aufruf mit einer beschriebenen Operation, die am Objekt möglich ist; sonst keiner. */
private fun ConnectorCase.possibleWrite(described: ConnectorClass): ExposedCall? {
    val name = described.resourceClass
    val field = samples(described).firstOrNull { it.changeable }
    val op = WRITES.firstOrNull { it in described.operations && (it != Operation.UPDATE || field != null) }
        ?: return null
    val members = members(described, 2)
    val present = if (op == Operation.REMOVE_MEMBER) members else members.take(1)
    val content = filled(described, present.toSet(), active = op != Operation.ENABLE)
    val key = if (op == Operation.CREATE) newKey(name) else placed(name, content)
    val before = read(name, key)
    val fields = when (op) {
        Operation.UPDATE -> mapOf(checkNotNull(field).name to setOf(field.second))
        Operation.CREATE -> content.fields.mapValues { it.value.toSet() }
        else -> emptyMap()
    }
    val named = when (op) {
        Operation.CREATE -> content.members
        in ConnectorCase.MEMBER_OPERATIONS -> members.drop(1).toSet()
        else -> emptySet()
    }
    return ExposedCall(key, writes = true) { listOf(write(op, name, key, before, fields, named)) }
}

private fun ConnectorCase.secretFields(described: ConnectorClass) {
    val name = described.resourceClass
    val declared = session.binding.classes.firstOrNull { it.resourceClass == name }?.fields.orEmpty()
    val secrets = described.fields.filter { field -> declared.any { it.name == field.name && it.secret } }
    for (field in secrets.ifEmpty { listOf(null) }) {
        fun check(check: ConnectorCheck, body: (ConnectorFieldSample) -> RowOutcome) =
            rows.row(check, name, null, field?.name) {
                if (field == null) RowOutcome.omitted("Klasse ohne Feld mit secret")
                else body(samples(described).single { it.name == field.name })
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
    expectHidden(others, value, "Wert eines Felds mit secret")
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
        expectHidden(listOf(outcome), textOf(value), "Wert eines Felds mit secret")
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

/** `PTC-CT-06`: Identität, Version und Zielart. */
internal fun ConnectorCase.identity() {
    rows.row(ConnectorCheck.IDENTITY) {
        holds(descriptor.connectorId.isNotBlank()) { "connectorId ist leer" }
        holds(describe().connectorId == descriptor.connectorId) { "connectorId wechselt zwischen zwei Aufrufen" }
        RowOutcome.PASSED
    }
    rows.row(ConnectorCheck.VERSION) {
        holds(SEMVER.matches(descriptor.connectorVersion)) { "connectorVersion ist keine Version nach SemVer 2.0" }
        holds(describe().connectorVersion == descriptor.connectorVersion) {
            "connectorVersion wechselt zwischen zwei Aufrufen"
        }
        RowOutcome.PASSED
    }
    rows.row(ConnectorCheck.TARGET_KIND) {
        holds(descriptor.targetKind == setup.targetKind) { "targetKind ist nicht die Zielart der Komposition" }
        RowOutcome.PASSED
    }
}

/** `PTC-CT-07`: Der Nachweis steht unter genau der Umsetzung, die die Fälle ausführt. */
internal fun ConnectorCase.evidenceContext() = rows.row(ConnectorCheck.CONTEXT) {
    holds(stated.connectorId.isNotBlank() && stated.connectorVersion.isNotBlank()) {
        "der Nachweis nennt Identität oder Version des Connectors nicht"
    }
    holds(current == stated) { "zwei Aufbauten des Laufs nennen verschiedene Kontexte" }
    RowOutcome.PASSED
}
