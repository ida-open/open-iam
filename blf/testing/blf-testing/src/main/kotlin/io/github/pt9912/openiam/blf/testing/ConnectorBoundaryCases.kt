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

private const val INVENTORY_OBJECTS = 5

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
                val before = calls()
                expectRejected(write(op, name, key, fields, members), ErrorCode.CAPABILITY_MISSING)
                oracle(calls() == before) { "apply ruft das Ziel auf" }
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
            val keys = List(INVENTORY_OBJECTS) { placed(name, filled(described)) }
            val pages = pages(name).map {
                oracle(it is InventoryPage.Page) { "list liefert ${nameOf(it)} statt Page" }
                it as InventoryPage.Page
            }
            oracle(pages.dropLast(1).none { it.complete }) { "list nennt vor der letzten Seite complete" }
            oracle(pages.last().complete || descriptor.inventory == InventoryCoverage.PARTIAL) {
                "list nennt den ganzen Bestand nicht complete"
            }
            val listed = pages.flatMap { page -> page.items.map { it.externalKey } }
            oracle(keys.all { key -> listed.count { it == key } == 1 }) { "list nennt nicht jedes Objekt einmal" }
            RowOutcome.PASSED
        }
        rows.row(ConnectorCheck.INVENTORY_INCOMPLETE, name) {
            placed(name, filled(described))
            val pages = during(ConnectorFault.INVENTORY_INCOMPLETE, name, null) { pages(name, outage = true) }
            oracle(pages.none { it is InventoryPage.Page && it.complete }) {
                "list nennt einen unvollständigen Bestand complete"
            }
            RowOutcome.PASSED
        }
        rows.row(ConnectorCheck.INVENTORY_UNREADABLE, name) {
            placed(name, filled(described))
            val pages = during(ConnectorFault.INVENTORY_UNREADABLE, name, null) { pages(name, outage = true) }
            oracle(pages.last() is InventoryPage.Unreadable) {
                "list liefert ${nameOf(pages.last())} statt Unreadable"
            }
            RowOutcome.PASSED
        }
    }
}

/** `PTC-CT-05`: Zugangsdaten aus einer Antwort und Felder mit `secret` je Ausgabe. */
internal fun ConnectorCase.credentials() {
    for (described in descriptor.classes) {
        val name = described.resourceClass
        fun check(check: ConnectorCheck, fault: ConnectorFault, body: (String) -> List<Any>) =
            rows.row(check, name) {
                val key = placed(name, filled(described))
                val results = during(fault, name, key) { body(key) }
                expectHidden(results, setup.credential, "Zugangsdaten")
                RowOutcome.PASSED
            }
        check(ConnectorCheck.CREDENTIAL_READ, ConnectorFault.CREDENTIAL_IN_ANSWER) { listOf(read(name, it)) }
        check(ConnectorCheck.CREDENTIAL_LIST, ConnectorFault.CREDENTIAL_IN_ANSWER) { pages(name) }
        check(ConnectorCheck.CREDENTIAL_APPLY, ConnectorFault.CREDENTIAL_IN_ANSWER) { listOf(writeAny(described, it)) }
        check(ConnectorCheck.CREDENTIAL_ERROR, ConnectorFault.CREDENTIAL_IN_ERROR) {
            listOf(read(name, it), writeAny(described, it))
        }
        secretFields(described)
    }
}

/** Ein schreibender Aufruf mit einer beschriebenen Operation, die am Objekt möglich ist. */
private fun ConnectorCase.writeAny(described: ConnectorClass, key: String): WriteOutcome {
    val name = described.resourceClass
    val field = samples(described).firstOrNull { it.changeable }
    val members = members(described, 1).toSet()
    val ops = described.operations
    return when {
        Operation.UPDATE in ops && field != null ->
            change(Operation.UPDATE, name, key, mapOf(field.name to setOf(field.second)))
        Operation.ADD_MEMBER in ops -> change(Operation.ADD_MEMBER, name, key, members = members)
        Operation.DISABLE in ops -> change(Operation.DISABLE, name, key)
        Operation.DELETE in ops -> change(Operation.DELETE, name, key)
        else -> change(Operation.CREATE, name, key, filled(described).fields.mapValues { it.value.toSet() })
    }
}

private fun ConnectorCase.secretFields(described: ConnectorClass) {
    val name = described.resourceClass
    val declared = session.binding.classes.firstOrNull { it.resourceClass == name }?.fields.orEmpty()
    for (field in described.fields.filter { field -> declared.any { it.name == field.name && it.secret } }) {
        rows.row(ConnectorCheck.SECRET_FIELD, name, null, field.name) {
            val sample = samples(described).single { it.name == field.name }
            val key = placed(name, filled(described))
            val found = found(name, key)
            val item = item(name, key)
            expectField(found.fields, field.name, setOf(sample.first))
            expectField(item.fields, field.name, setOf(sample.first))
            val writes = Operation.UPDATE in described.operations && sample.changeable
            val outcome = if (writes) {
                change(Operation.UPDATE, name, key, mapOf(field.name to setOf(sample.second))).also(::expectApplied)
            } else null
            val others = listOfNotNull(
                found.copy(fields = found.fields - field.name), item.copy(fields = item.fields - field.name), outcome,
            )
            for (value in listOf(sample.first, sample.second).map(::textOf)) {
                expectHidden(others, value, "Wert eines Felds mit secret")
                oracle(value !in "$found$item") { "toString nennt den Wert eines Felds mit secret" }
            }
            RowOutcome.PASSED
        }
    }
}

private fun ConnectorCase.expectHidden(results: List<Any>, value: String, what: String) {
    for (result in results) {
        oracle(textsOf(result).none { value in it }) { "$what in ${result.javaClass.simpleName}" }
        oracle(value !in result.toString()) { "$what in toString von ${result.javaClass.simpleName}" }
    }
    oracle(value !in log()) { "$what im Log" }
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

private fun textOf(value: TypedValue): String = if (value is TypedValue.Text) value.value else value.toString()

/** `PTC-CT-06`: Identität, Version und Zielart. */
internal fun ConnectorCase.identity() {
    rows.row(ConnectorCheck.IDENTITY) {
        oracle(descriptor.connectorId.isNotBlank()) { "connectorId ist leer" }
        oracle(describe().connectorId == descriptor.connectorId) { "connectorId wechselt zwischen zwei Aufrufen" }
        RowOutcome.PASSED
    }
    rows.row(ConnectorCheck.VERSION) {
        oracle(SEMVER.matches(descriptor.connectorVersion)) { "connectorVersion ist keine Version nach SemVer 2.0" }
        oracle(describe().connectorVersion == descriptor.connectorVersion) {
            "connectorVersion wechselt zwischen zwei Aufrufen"
        }
        RowOutcome.PASSED
    }
    rows.row(ConnectorCheck.TARGET_KIND) {
        oracle(descriptor.targetKind == setup.targetKind) { "targetKind ist nicht die Zielart der Komposition" }
        RowOutcome.PASSED
    }
}

/** `PTC-CT-07`: Der Nachweis steht unter genau der Umsetzung, die die Fälle ausführt. */
internal fun ConnectorCase.evidenceContext() = rows.row(ConnectorCheck.CONTEXT) {
    oracle(stated.connectorId.isNotBlank() && stated.connectorVersion.isNotBlank()) {
        "der Nachweis nennt Identität oder Version des Connectors nicht"
    }
    oracle(current == stated) { "zwei Aufbauten des Laufs nennen verschiedene Kontexte" }
    RowOutcome.PASSED
}
