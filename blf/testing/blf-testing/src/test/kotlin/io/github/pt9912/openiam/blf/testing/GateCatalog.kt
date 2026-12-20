package io.github.pt9912.openiam.blf.testing

import java.nio.file.Files
import java.nio.file.Path

/** Eine ausgeführte Registrierung mit Fallfolge, einschließlich mehrfacher und leerer Einträge. */
internal data class GateCatalog(
    val directory: String,
    val portId: String,
    val report: ContractReport,
    val furtherRuns: Map<String, ContractReport> = emptyMap(),
) {
    val outcomes get() = report.cases + furtherRuns.values.flatMap { it.cases }
}

private val identifier = Regex("[A-Za-z0-9._-]+")

private fun token(value: String): String = if (identifier.matches(value)) value else "!"

internal fun writeCatalogs(directory: Path, catalogs: List<GateCatalog>) {
    val report = ContractReport(catalogs.flatMap { it.outcomes })
    val entries = catalogs.joinToString(",\n") { catalog ->
        val cases = catalog.report.cases.joinToString(" ") { case ->
            listOf(case.portId, case.fixtureId, case.adapterId).joinToString("/", transform = ::token)
        }
        val adapters = catalog.furtherRuns.keys.joinToString(" ", transform = ::token)
        val additional = if (adapters.isEmpty()) "" else ",\"weitereAdapter\":\"" + adapters + "\""
        "{\"katalog\":\"" + token(catalog.directory) + "\",\"portId\":\"" + token(catalog.portId) +
            "\",\"faelle\":\"" + cases + "\"" + additional + "}"
    }
    val json = report.toJson().removeSuffix("}\n") + ",\"kataloge\":[\n" + entries + "\n]}\n"
    Files.createDirectories(directory)
    Files.writeString(directory.resolve("contract-test.json"), json)
    Files.writeString(directory.resolve("contract-test.xml"), report.toJUnitXml())
}
