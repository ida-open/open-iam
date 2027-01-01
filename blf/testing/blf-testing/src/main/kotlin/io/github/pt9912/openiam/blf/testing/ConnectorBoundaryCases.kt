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
