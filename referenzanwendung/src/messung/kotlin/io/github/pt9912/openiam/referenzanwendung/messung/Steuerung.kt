package io.github.pt9912.openiam.referenzanwendung.messung

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelComposition
import io.github.pt9912.openiam.referenzanwendung.BlfModelMeasurement
import io.github.pt9912.openiam.referenzanwendung.Freigabe
import java.io.File
import java.sql.DriverManager
import java.time.Instant
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.system.exitProcess

/**
 * Steuerung der Skalierungsmessung (SPEC-203 Nr. 2), ein Aufruf je Schritt; Aufrufer ist
 * `tools/repo/skalierungsmessung.sh`. Die Datenbank erreicht sie unter `MESSUNG_JDBC_BASIS` (ohne Datenbanknamen),
 * Ergebnisse je Lauf legt sie in `MESSUNG_ERGEBNISSE` ab.
 *
 * - `umgebung`: Version und Einstellungen der Datenbank.
 * - `laden <db> <anzahl>`: legt die Datenbank an und den Bestand allein über die Ports der `Basiskomposition`
 *   (Freigeber-Schlüssel über `AllowlistPort`; Regelpaket über `RuleCatalogPort` mit dem Nachweis einer neuen
 *   `Freigabe`; Identitäten über `ObjectCommandPort`; den Mandanten, für den kein Driving Port
 *   besteht, über `TenantRegistry` wie der Durchstich). Danach zählt sie die offenen Aufträge und die Kettenglieder;
 *   die Kette prüft erst [Pruefung] nach jedem Lauf.
 * - `vorbereiten <quelle> <db>`: legt `<db>` als Kopie von `<quelle>` neu an.
 * - `messen <profil> <paar> <replikate> <anzahl> <db> <signal>`: startet die bereiten Replikate, wartet auf den
 *   Abschluss aller Aufträge, hält sie an, wertet ihre Ausleihen aus und prüft den Stand ([Pruefung]).
 * - `gegenprobe <profil> <bestand> <db> <anzahl>`: verfälscht den Stand je Fall in einer Transaktion, die zurückrollt; jeder Fall muss
 *   den Befund ergeben, der zu ihm gehört, der unveränderte Stand keinen. Exit 1 sonst.
 * - `auswerten <anzahl> <paare>`: Mediane je Profil und Quote für A gegen `SCALING_MIN_SPEEDUP` (SPEC-190).
 *
 * Exit 1: ein Lauf mit Befund oder eine Gegenprobe ohne Befund; Exit 2: ein Schritt ist nicht ausführbar.
 */
object Steuerung {
    private const val LADE_FAEDEN = 4

    private val basis = System.getenv("MESSUNG_JDBC_BASIS")?.takeIf { it.isNotBlank() } ?: "jdbc:postgresql://postgres:5432"
    private val ergebnisse = File(System.getenv("MESSUNG_ERGEBNISSE")?.takeIf { it.isNotBlank() } ?: "/arbeit/ergebnisse.tsv")

    fun url(db: String) = "$basis/$db?user=postgres"

    @JvmStatic
    fun main(args: Array<String>) {
        Locale.setDefault(Locale.ROOT)
        val code = try {
            when (args.firstOrNull()) {
                "umgebung" -> umgebung()
                "laden" -> laden(args[1], args[2].toInt())
                "modell-laden" -> modellLaden(args[1], args[2].toInt())
                "vorbereiten" -> vorbereiten(args[1], args[2])
                "messen" -> Laufmessung(::url, ergebnisse).fahren(Lauf(Messprofil.valueOf(args[1]),
                    args[2].toInt(), args[3].toInt(), args[4].toInt(), args[5], File(args[6]),
                    args.getOrNull(7)?.also { require(it in setOf("aus", "an")) }))
                "gegenprobe" -> Gegenprobe(::url).pruefen(Messprofil.valueOf(args[1]), args[2], args[3], args[4].toInt())
                "auswerten" -> Messauswertung.auswerten(Laufergebnis.lesen(ergebnisse), args[1].toInt(), args[2].toInt())
                "diagnose-auswerten" -> Diagnosepaare.auswerten(File(args[1]), Laufergebnis.lesen(ergebnisse))
                "markenvorprobe" -> {
                    MarkenVorprobe.main(arrayOf(url(args[1]), args[2]))
                    0
                }
                "sperrprobe" -> Sperrenprobe({ DriverManager.getConnection(url(args[1])) }, kontext("t-messung"))
                    .fahren(java.nio.file.Path.of(args[2]))
                else -> {
                    System.err.println("Aufruf: umgebung | laden | modell-laden | vorbereiten | messen | gegenprobe | auswerten")
                    2
                }
            }
        } catch (fehler: Exception) {
            System.err.println("steuerung: ${fehler::class.java.simpleName}: ${fehler.message}")
            2
        }
        exitProcess(code)
    }

    private fun umgebung(): Int {
        DriverManager.getConnection(url("postgres")).use { v ->
            println("DATENBANK ${Pruefung.abfragen(v, "SELECT version()") { it.getString(1) }.single()}")
            val namen = listOf(
                "fsync", "synchronous_commit", "full_page_writes", "wal_sync_method", "shared_buffers", "max_wal_size",
                "default_transaction_isolation", "max_connections",
            )
            namen.forEach { name -> println("EINSTELLUNG $name=${Pruefung.abfragen(v, "SHOW $name") { it.getString(1) }.single()}") }
        }
        println("JVM ${System.getProperty("java.vm.name")} ${System.getProperty("java.runtime.version")}, " +
            "Prozessoren=${Runtime.getRuntime().availableProcessors()}, maxHeap=${Runtime.getRuntime().maxMemory() / 1_048_576} MiB")
        return 0
    }

    private fun datenbank(db: String) {
        DriverManager.getConnection(url("postgres")).use { v ->
            v.createStatement().use {
                it.execute("DROP DATABASE IF EXISTS $db WITH (FORCE)")
                it.execute("CREATE DATABASE $db")
            }
        }
        val schema = File("/arbeit/durchstich.sql").readText()
        DriverManager.getConnection(url(db)).use { v -> v.createStatement().use { it.execute(schema) } }
    }

    private fun laden(db: String, anzahl: Int): Int {
        datenbank(db)
        val mandant = "t-messung"
        val beginn = System.nanoTime()
        val freigabe = Freigabe()
        Basiskomposition(
            { DriverManager.getConnection(url(db)) },
            persistence = PersistenceSettings(connections = LADE_FAEDEN),
        ).use { app ->
            app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                app.tenants.insert(tx, Tenant(TenantId(mandant), TenantState.ACTIVE, 1, Instant.EPOCH))
            }
            app.allowlistPort.apply(TransactionScope.Tenant(TenantId(mandant)), freigabe.eintraege)
            val paket = Basiskomposition.anzeigename()
            val stand = app.rules.submit(kontext(mandant), paket, freigabe.nachweis(TenantId(mandant), paket)).stand
            app.rules.activate(kontext(mandant), stand.packageId, stand.version, stand.digest)
            println("REGEL profil=A paket=${stand.packageId}/${stand.version} digest=${stand.digest}")
            val pool = Executors.newFixedThreadPool(LADE_FAEDEN)
            val aufgaben = (1..anzahl).map { i ->
                pool.submit {
                    val werte = mapOf("x_given_name" to TypedValue.Text("Vorname$i"), "x_family_name" to TypedValue.Text("Familie$i"))
                    app.commands.create(kontext(mandant), ObjectCreation("anlage-$i", "identity", werte))
                }
            }
            aufgaben.forEach { it.get() }
            pool.shutdown()
        }
        val dauer = (System.nanoTime() - beginn) / 1e9
        DriverManager.getConnection(url(db)).use { v ->
            v.createStatement().use { it.execute("VACUUM ANALYZE") }
            val offen = Pruefung.abfragen(v, "SELECT count(*) FROM blf_recalculation_job WHERE status = 'PENDING'") { it.getInt(1) }.single()
            val glieder = Pruefung.abfragen(v, "SELECT count(*) FROM blf_audit") { it.getInt(1) }.single()
            val groesse = Pruefung.abfragen(v, "SELECT pg_size_pretty(pg_database_size(current_database()))") { it.getString(1) }.single()
            println(
                "LADEN db=$db identitaeten=$anzahl dauer_s=${f(dauer, 1)} je_s=${f(anzahl / dauer, 0)} faeden=$LADE_FAEDEN " +
                    "auftraege_offen=$offen kettenglieder=$glieder groesse=$groesse weg=AllowlistPort,RuleCatalogPort,ObjectCommandPort",
            )
            if (offen != anzahl) {
                println("LADEN FEHL: $offen offene Aufträge statt $anzahl")
                return 1
            }
        }
        return 0
    }

    private fun modellLaden(db: String, anzahl: Int): Int {
        datenbank(db)
        val mandant = TenantId("t-messung")
        BlfModelComposition({ DriverManager.getConnection(url(db)) }, BlfModelMeasurement.INSTALLATION,
            persistence = PersistenceSettings(connections = LADE_FAEDEN)).use { app ->
            val aufzubauen = BlfModelMeasurement(app, mandant)
            val control = aufzubauen.initialize()
            val pool = Executors.newFixedThreadPool(LADE_FAEDEN)
            try {
                (1..anzahl).map { nr -> pool.submit { modellObjekt(app, aufzubauen, nr) } }.forEach { it.get() }
            } finally {
                pool.shutdown()
            }
            val model = aufzubauen.activateMeasurement()
            println("MODELL profil=modell kontrolle=${control.packageId}/${control.version} digest=${control.digest} " +
                "aktiv=${model.packageId}/${model.version} digest=${model.digest}")
        }
        DriverManager.getConnection(url(db)).use { v ->
            v.createStatement().use { it.execute("VACUUM ANALYZE") }
            val offen = Pruefung.abfragen(v, "SELECT count(*) FROM blf_recalculation_job WHERE status = 'PENDING'") {
                it.getInt(1)
            }.single()
            println("LADEN profil=modell db=$db objekte=$anzahl auftraege_offen=$offen")
            return if (offen == anzahl) 0 else 1
        }
    }

    private fun modellObjekt(app: BlfModelComposition, aufzubauen: BlfModelMeasurement, nr: Int) {
        val fields = mapOf("x_given_name" to TypedValue.Text("Vorname$nr"), "x_family_name" to TypedValue.Text("Familie$nr"))
        val command = ObjectCreation("anlage-$nr", BlfModelComposition.TYPE, fields)
        app.objects.create(aufzubauen.context(), command)
    }

    private fun vorbereiten(quelle: String, db: String): Int {
        DriverManager.getConnection(url("postgres")).use { v ->
            v.createStatement().use {
                it.execute("DROP DATABASE IF EXISTS $db WITH (FORCE)")
                it.execute("CREATE DATABASE $db TEMPLATE $quelle")
                it.execute("CHECKPOINT")
            }
        }
        return 0
    }

    private fun kontext(mandant: String) = SecurityContext(
        principalId = "admin-1", principalType = "USER", issuer = "https://idp.example", tenantId = mandant, identityId = null,
        permissions = setOf("iam-admin"), authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    private fun f(wert: Double, stellen: Int) = format(wert, stellen)
}
