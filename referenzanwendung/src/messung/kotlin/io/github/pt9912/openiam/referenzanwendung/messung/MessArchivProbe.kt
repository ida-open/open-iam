package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant

/** Normale Archivoperationen in eigenen JVMs und einem vom Messbestand getrennten Mandanten. */
internal object MessArchivProbe {
    private val probe = TenantId("t-archivprobe")
    private val category = MarkCategory.SOURCE_HOLDBACK
    private val entry = MarkEntry(probe, category, "00000000-0000-4000-8000-000000000003", MarkOp.SET,
        CanonicalJson.write(mapOf(
            "beneficiaryPersonIds" to listOf("00000000-0000-4000-8000-000000000002"),
            "name" to "entryDate", "objectId" to "00000000-0000-4000-8000-000000000001",
            "runId" to "00000000-0000-4000-8000-000000000004",
        )),
        Instant.EPOCH)

    @JvmStatic
    fun main(args: Array<String>) {
        val step = args.single()
        val archive by lazy { MessIdentity.archive() }
        when (step) {
            "verbindung" -> MessIdentity.archive()
            "setzen" -> archive.append(entry)
            "lesen" -> check(archive.list(probe, category, null, 2).entries == listOf(entry))
            "entfernen" -> archive.purge(probe)
            "leer" -> check(archive.list(probe, category, null, 2).entries.isEmpty())
            "falscher-purger" -> {
                archive.append(entry)
                expectFailure(ErrorCode.ARCHIVE_UNAVAILABLE) { archive.purge(probe) }
            }
            "fremder-anker" -> expectFailure(ErrorCode.TRANSPORT_NOT_SECURED) { archive.checkConnection() }
            "lookup-fehlt" -> check(runCatching { MessIdentity.app({ error("Unerwartete Datenbankausleihe") }) }.exceptionOrNull() is java.nio.file.NoSuchFileException)
            "lookup" -> lookup()
            else -> error("Unbekannte Bereitstellungsprobe")
        }
    }

    private fun lookup() {
        val keys = MessLookup.open(MessIdentity.directory.resolve("lookup.tsv"))
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        for (purpose in LookupPurpose.entries) {
            val id = keys.activeKeyId(MessLookup.MANDANT, purpose)
            val readable = keys.readableKeyIds(MessLookup.MANDANT, purpose)
            check(id in readable)
            digest.update((listOf(purpose.name, id) + readable).joinToString("\u0000").toByteArray())
            val mac = keys.mac(MessLookup.MANDANT, id, byteArrayOf(1))
            check(mac.size == 32)
            digest.update(mac)
            check(runCatching { keys.mac(probe, id, byteArrayOf(1)) }.isFailure)
        }
        println(java.util.HexFormat.of().formatHex(digest.digest()))
    }

    private fun expectFailure(code: ErrorCode, action: () -> Unit) {
        val failure = runCatching(action).exceptionOrNull() as? BlfException
        check(failure?.code == code)
    }
}
