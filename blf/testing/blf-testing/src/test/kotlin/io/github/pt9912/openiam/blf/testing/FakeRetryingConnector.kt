package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.provisioning.api.InventoryItem
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult
import io.github.pt9912.openiam.blf.provisioning.api.ResourceRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession

/**
 * Wiederholt `read` und jede Seite von `list` nach einem Fehler einmal. Gelingt die Wiederholung, nennt [found] das
 * Ergebnis von `read` und [listed] jede Seite des Bestands ab dort; ohne beide ist der Connector richtig.
 */
internal class FakeRetryingConnector(
    private val real: TargetConnector,
    private val found: (ReadResult.Found) -> ReadResult = { it },
    private val listed: (InventoryPage.Page) -> InventoryPage = { it },
) : TargetConnector by real {
    private var retried = false

    override fun read(session: TargetSession, resource: ResourceRef): ReadResult {
        val first = real.read(session, resource)
        if (first !is ReadResult.Unreadable) return first
        val second = real.read(session, resource)
        return if (second is ReadResult.Found) found(second) else second
    }

    override fun list(session: TargetSession, resourceClass: String, cursor: String?): InventoryPage {
        if (cursor == null) retried = false
        var page = real.list(session, resourceClass, cursor)
        if (page is InventoryPage.Unreadable) {
            page = real.list(session, resourceClass, cursor)
            retried = true
        }
        return if (page is InventoryPage.Page && retried) listed(page) else page
    }
}

private fun InventoryPage.Page.each(complete: Boolean, change: (InventoryItem) -> InventoryItem) =
    InventoryPage.Page(items.map(change), nextCursor, this.complete && complete)

/** Der Connector mit Wiederholung, wenn [defect] sie betrifft, sonst der unveränderte. */
internal fun TargetConnector.afterRetry(defect: ConnectorDefect?): TargetConnector = when (defect) {
    ConnectorDefect.RETRIED_READ_WITHOUT_MEMBERS ->
        FakeRetryingConnector(this, found = { it.copy(members = emptySet()) })
    ConnectorDefect.RETRIED_READ_OTHER_ACTIVE ->
        FakeRetryingConnector(this, found = { it.copy(active = it.active?.not()) })
    ConnectorDefect.RETRIED_LIST_WITHOUT_MEMBERS -> FakeRetryingConnector(this, listed = { page ->
        page.each(complete = false) { it.copy(members = emptySet()) }
    })
    ConnectorDefect.RETRIED_LIST_OTHER_ACTIVE -> FakeRetryingConnector(this, listed = { page ->
        page.each(complete = false) { it.copy(active = it.active?.not()) }
    })
    ConnectorDefect.RETRIED_LIST_COMPLETE_WITHOUT_ACTIVE -> FakeRetryingConnector(this, listed = { page ->
        page.each(complete = true) { it.copy(active = null) }
    })
    else -> this
}
