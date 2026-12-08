package io.github.pt9912.openiam.referenzanwendung.messung

import java.sql.Connection
import java.util.concurrent.TimeUnit

internal enum class Sperrfall(val marke: String, val sperren: Set<String>) {
    ADVISORY("RIGHTS_LOCK", setOf("advisory")),
    RELATION("QUEUE_CLAIM", setOf("relation")),
    ZEILE("AUDIT_HEAD_LOCK", setOf("transactionid", "tuple")),
}

internal data class Datenbanksperre(val pid: Int, val typ: String, val modus: String, val granted: Boolean)

internal data class Sperrsicht(
    val fall: Sperrfall,
    val halter: Int,
    val arbeiter: Int,
    val warteTyp: String,
    val ereignis: String,
    val blocker: Set<Int>,
    val sperren: List<Datenbanksperre>,
    val beobachtet: Long,
) {
    fun pruefen() {
        check(halter != arbeiter && halter in blocker && warteTyp == "Lock") { "Blockierende Verbindung fehlt" }
        check(ereignis in fall.sperren && sperren.any { it.pid == arbeiter && !it.granted && it.typ in fall.sperren }) {
            "Sperrtyp passt nicht zur gehaltenen Sperre"
        }
        check(sperren.any { it.pid == halter && it.granted && it.typ in fall.sperren }) { "Gehaltene Sperre fehlt" }
    }

    fun zeilen(): List<String> = sperren.map {
        val rolle = if (it.pid == halter) "halter" else "arbeiter"
        listOf(fall, rolle, it.pid, halter, arbeiter, warteTyp, ereignis, it.typ, it.modus, it.granted).joinToString("\t")
    }
}

internal object Sperrbeobachtung {
    fun pid(connection: Connection): Int = connection.createStatement().use { statement ->
        statement.executeQuery("SELECT pg_backend_pid()").use { rows -> check(rows.next()); rows.getInt(1) }
    }

    fun warten(connection: Connection, fall: Sperrfall, halter: Int, arbeiter: Int, limitMs: Long = 3_000): Sperrsicht {
        val bis = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(limitMs)
        while (System.nanoTime() < bis) {
            val warten = warteereignis(connection, arbeiter)
            if (warten != null) {
                val (typ, name, blocker) = warten
                return Sperrsicht(fall, halter, arbeiter, typ, name, blocker, sperren(connection, halter, arbeiter),
                    System.nanoTime()).also(Sperrsicht::pruefen)
            }
            Thread.sleep(25)
        }
        error("Keine blockierte Anforderung für $fall")
    }

    private fun warteereignis(connection: Connection, arbeiter: Int): Triple<String, String, Set<Int>>? =
        connection.prepareStatement(
            "SELECT wait_event_type, wait_event, pg_blocking_pids(pid) FROM pg_stat_activity " +
                "WHERE pid = ? AND wait_event_type = 'Lock'",
        ).use { statement ->
            statement.setInt(1, arbeiter)
            statement.executeQuery().use { rows ->
                if (!rows.next()) return null
                val blocker = rows.getArray(3)
                try {
                    Triple(rows.getString(1), rows.getString(2).lowercase(),
                        (blocker.array as Array<*>).map { (it as Number).toInt() }.toSet())
                } finally {
                    blocker.free()
                }
            }
        }

    private fun sperren(connection: Connection, halter: Int, arbeiter: Int): List<Datenbanksperre> =
        connection.prepareStatement(
            "SELECT pid, locktype, mode, granted FROM pg_locks WHERE pid IN (?, ?) ORDER BY pid, locktype, mode, granted",
        ).use { statement ->
            statement.setInt(1, halter)
            statement.setInt(2, arbeiter)
            statement.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) add(Datenbanksperre(rows.getInt(1), rows.getString(2),
                        rows.getString(3), rows.getBoolean(4)))
                }
            }
        }
}
