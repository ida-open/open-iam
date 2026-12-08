package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Isoliert drei serverseitige Konflikte außerhalb der Zeitfenster der Lastprobe. */
internal class Sperrenprobe(private val verbinden: () -> Connection, private val kontext: SecurityContext) {
    private val tenant = TenantId("t-messung")
    private val scope = TransactionScope.Tenant(tenant)
    private val counters = PostgresCounterStore()

    fun fahren(ziel: Path): Int {
        val aufnahme = Messaufnahme.starten(ziel, "Sperrenprobe", 1)
        val ursprung = System.getProperty("openiam.recalculation.diagnostics.origin").toLong()
        val fachlich = runCatching { Sperrfall.entries.map(::konflikt) }
        val geschlossen = aufnahme.beenden()
        val sichten = fachlich.getOrThrow()
        check(geschlossen)
        val marken = Markendaten.lesen(ziel, "Sperrenprobe", 1)
        for (sicht in sichten) {
            val offset = sicht.beobachtet - ursprung
            check(marken.any { it.operation == sicht.fall.marke && it.status == "OK" && offset in it.start..it.ende }) {
                "Produktive Marke fehlt im Blockierfenster für ${sicht.fall}"
            }
        }
        val kopf = "fall\trolle\tpid\thalter\tarbeiter\twarte_typ\tereignis\tsperrtyp\tmodus\tgranted"
        Files.write(ziel.resolve("postgresql-sperren.tsv"), listOf(kopf) + sichten.flatMap(Sperrsicht::zeilen))
        println("SPERRENPROBE Advisory, Relation und Zeile durch exakte Backend-PIDs und produktive Marken belegt")
        return 0
    }

    private fun konflikt(fall: Sperrfall): Sperrsicht = Executors.newSingleThreadExecutor().use { faden ->
        verbinden().use { halter ->
            verbinden().use { beobachter ->
                val halterPid = Sperrbeobachtung.pid(halter)
                val arbeiterPid = CompletableFuture<Int>()
                val halten = CompletableFuture<Unit>()
                val warteAufSperre = CompletableFuture.runAsync({
                    halten.get(5, TimeUnit.SECONDS)
                    produktiv(fall, arbeiterPid)
                }, faden)
                var sicht: Sperrsicht? = null
                try {
                    halten(fall, halter) {
                        halten.complete(Unit)
                        val pid = arbeiterPid.get(5, TimeUnit.SECONDS)
                        sicht = Sperrbeobachtung.warten(beobachter, fall, halterPid, pid)
                        if (fall == Sperrfall.ADVISORY) falscherHalter(beobachter, fall, pid)
                    }
                } finally {
                    halten.completeExceptionally(IllegalStateException("Halteoperation fehlt"))
                }
                warteAufSperre.get(5, TimeUnit.SECONDS)
                if (fall == Sperrfall.ADVISORY) zuFruehFreigegeben(beobachter, fall, halterPid, arbeiterPid.get())
                checkNotNull(sicht)
            }
        }
    }

    private fun halten(fall: Sperrfall, halter: Connection, beobachten: () -> Unit) {
        if (fall == Sperrfall.ADVISORY) {
            // Der UnitOfWork besitzt in dieser Fixture die eigens für den Halter geöffnete Verbindung.
            PostgresUnitOfWork { halter }.execute(scope) { tx ->
                counters.lock(tx, tenant, CounterKey.Rights, CounterMode.EXCLUSIVE)
                beobachten()
            }
        } else {
            halter.autoCommit = false
            try {
                halter.createStatement().use {
                    when (fall) {
                        Sperrfall.RELATION -> it.execute("LOCK TABLE blf_recalculation_job IN ACCESS EXCLUSIVE MODE")
                        Sperrfall.ZEILE -> it.executeQuery("SELECT sequence FROM blf_audit_head WHERE tenant_id = 't-messung' FOR UPDATE")
                            .use { rows -> check(rows.next()) }
                        Sperrfall.ADVISORY -> error("Advisory-Halter läuft über UnitOfWork")
                    }
                }
                beobachten()
            } finally {
                halter.rollback()
            }
        }
    }

    private fun produktiv(fall: Sperrfall, pid: CompletableFuture<Int>) {
        val lease: (() -> Connection) -> () -> Connection = { quelle ->
            { quelle().also { pid.complete(Sperrbeobachtung.pid(it)) } }
        }
        Basiskomposition(verbinden, persistence = PersistenceSettings(connections = 1), lease = lease).use { app ->
            when (fall) {
                Sperrfall.ADVISORY -> app.unitOfWork.execute(scope) { tx ->
                    counters.lock(tx, tenant, CounterKey.Rights, CounterMode.SHARED)
                }
                Sperrfall.RELATION -> app.recalculation.claim(tenant)
                Sperrfall.ZEILE -> app.commands.create(kontext, ObjectCreation("sperrenprobe", "identity",
                    mapOf("x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Muster"))))
            }
        }
    }

    private fun falscherHalter(beobachter: Connection, fall: Sperrfall, arbeiter: Int) {
        val falsch = Sperrbeobachtung.pid(beobachter)
        val fehler = runCatching { Sperrbeobachtung.warten(beobachter, fall, falsch, arbeiter) }.exceptionOrNull()
        check(fehler?.message == "Blockierende Verbindung fehlt")
        println("SPERREN-GEGENPROBE falsche Halter-PID erkannt")
    }

    private fun zuFruehFreigegeben(beobachter: Connection, fall: Sperrfall, halter: Int, arbeiter: Int) {
        val fehler = runCatching { Sperrbeobachtung.warten(beobachter, fall, halter, arbeiter, 100) }.exceptionOrNull()
        check(fehler?.message == "Keine blockierte Anforderung für $fall")
        println("SPERREN-GEGENPROBE vor Beobachtung freigegebene Sperre erkannt")
    }
}
