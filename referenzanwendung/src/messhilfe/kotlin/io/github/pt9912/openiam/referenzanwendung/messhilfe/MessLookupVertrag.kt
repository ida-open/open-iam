package io.github.pt9912.openiam.referenzanwendung.messhilfe

import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.LookupKeyContract
import io.github.pt9912.openiam.blf.testing.LookupKeyCustody
import io.github.pt9912.openiam.blf.testing.LookupKeySubject
import io.github.pt9912.openiam.blf.testing.ReportStatus
import io.github.pt9912.openiam.referenzanwendung.messung.MessLookup
import java.nio.file.Files
import java.nio.file.Path

/** Der Vertragslauf verändert ausschließlich seine eigene Verwahrung unter dem privaten Einrichtungsverzeichnis. */
internal class MessLookupVertrag(private val home: Path) : LookupKeyCustody {
    private val files = mutableMapOf<TenantId, Path>()
    private val provider = MessLookup(files)

    override fun activate(tenantId: TenantId, purpose: LookupPurpose, keyId: String) {
        val file = files.getOrPut(tenantId) { Files.createTempFile(home, "mandant-", ".tsv") }
        val records = Files.readAllLines(file).map { line ->
            val fields = line.split('\t').toMutableList()
            if (fields[1] == purpose.name) fields[3] = "false"
            fields.joinToString("\t")
        }
        Files.write(file, records + "${tenantId.value}\t${purpose.name}\t$keyId\ttrue\t${MessLookup.randomMaterial()}")
    }

    override fun setReachable(reachable: Boolean) {
        for (file in files.values) {
            val offline = file.resolveSibling("${file.fileName}.offline")
            if (reachable) Files.move(offline, file) else Files.move(file, offline)
        }
    }

    companion object {
        fun check(home: Path) {
            val report = LookupKeyContract.run("messung-datei") {
                val custody = MessLookupVertrag(Files.createTempDirectory(home, "lookup-contract-"))
                LookupKeySubject(custody.provider, custody)
            }
            check(report.status == ReportStatus.PASS) { "Lookup-Vertrag: ${report.status}" }
        }
    }
}
