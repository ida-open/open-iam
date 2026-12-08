package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
import java.nio.file.Files
import java.nio.file.Path

/** Eine ausgeführte Registrierung mit Fallfolge, einschließlich mehrfacher und leerer Einträge. */
internal data class GateCatalog(val directory: String, val portId: String, val report: ContractReport)

private val identifier = Regex("[A-Za-z0-9._-]+")

private fun token(value: String): String = if (identifier.matches(value)) value else "!"

internal fun writeCatalogs(directory: Path, catalogs: List<GateCatalog>) {
    val report = ContractReport(catalogs.flatMap { it.report.cases })
    val entries = catalogs.joinToString(",\n") { catalog ->
        val cases = catalog.report.cases.joinToString(" ") { case ->
            listOf(case.portId, case.fixtureId, case.adapterId).joinToString("/", transform = ::token)
        }
        "{\"katalog\":\"" + token(catalog.directory) + "\",\"portId\":\"" + token(catalog.portId) +
            "\",\"faelle\":\"" + cases + "\"}"
    }
    val json = report.toJson().removeSuffix("}\n") + ",\"kataloge\":[\n" + entries + "\n]}\n"
    Files.createDirectories(directory)
    Files.writeString(directory.resolve("contract-test.json"), json)
    Files.writeString(directory.resolve("contract-test.xml"), report.toJUnitXml())
}
