package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RuleStand
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class RulePackageCycleTest {
    private val fixture = CatalogFixture()
    private val catalog = fixture.catalog(
        identity = CatalogFixture.IDENTITY.copy(
            propertyDefinitions = CatalogFixture.IDENTITY.propertyDefinitions +
                PropertyDefinition("search_name", DataType.TEXT, calculated = true),
        ),
    )
    private val context = fixture.context()
    private val tenant = fixture.tenant

    /** @spec LH-FA-03 Negative Ein direkt zyklischer Entwurf lässt den veröffentlichten Stand bestehen. */
    @Test
    fun `Direkter Zyklus wird bei Übergabe abgewiesen und hält den aktiven Stand`() {
        val published = activate(submit(fixture.pkg()))
        val before = activeContents()
        assertEquals(listOf(published), before.map { it.first })
        val stored = fixture.records.rows

        val cyclic = fixture.pkg(version = "2", source = "display_name")
        assertEquals(ErrorCode.RULE_CYCLE_DETECTED, fixture.code { submit(cyclic) })
        assertEquals(before, activeContents())
        assertEquals(stored, fixture.records.rows)
    }

    /** @spec LH-FA-03 Negative Ein transitiver Dreierzyklus lässt die veröffentlichten Stände bestehen. */
    @Test
    fun `Paketübergreifender Dreierzyklus wird erst bei Aktivierung abgewiesen`() {
        val sorting = activate(submit(fixture.pkg(packageId = "sortierung", target = "sort_name")))
        val search = activate(submit(fixture.pkg(packageId = "suche", target = "search_name", source = "sort_name")))
        val display = activate(submit(fixture.pkg(source = "search_name")))
        val before = activeContents()
        assertEquals(listOf(display, sorting, search), before.map { it.first })

        val cyclic = fixture.pkg(packageId = "sortierung", version = "2", target = "sort_name", source = "display_name")
        val draft = submit(cyclic)
        val stored = fixture.records.rows
        assertEquals(ErrorCode.RULE_CYCLE_DETECTED, fixture.code { activate(draft) })
        assertEquals(before, activeContents())
        assertEquals(stored, fixture.records.rows)
    }

    private fun submit(file: ByteArray) = catalog.submit(context, file, fixture.approval(file)).stand

    private fun activate(stand: RuleStand) = catalog.activate(context, stand.packageId, stand.version, stand.digest)

    private fun activeContents() = fixture.read { tx ->
        catalog.activeStands(tx, tenant).sortedBy { it.packageId }.map { stand ->
            val content = checkNotNull(catalog.standContent(tx, tenant, stand.packageId, stand.version))
            assertEquals(stand, content.stand)
            stand to content.canonical.toByteArray(Charsets.UTF_8).toList()
        }
    }
}
