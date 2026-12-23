package io.github.pt9912.openiam.referenzanwendung

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Verbindungsaufbau der Betriebswerkzeuge mit einer JDBC-Adresse aus der Umgebung. Die Adresse kann ein Kennwort
 * enthalten; Meldung, Ursache und Warnungen des Treibers nennen sie je nach Fehler ganz oder in Teilen.
 */
internal object ToolConnection {
    private val driverLog: Logger = Logger.getLogger("org.postgresql")

    /**
     * Öffnet [url], den Wert der Umgebungsvariablen [variable]. Ein Fehler des Aufbaus endet mit einer `SQLException`,
     * die allein [variable] und den SQLSTATE nennt und keine Ursache trägt. Der Logger des Treibers steht während des
     * Aufbaus still, danach gilt seine vorige Stufe. Nicht für gleichzeitige Aufrufe: Die Stufe gilt für die ganze JVM.
     */
    fun open(variable: String, url: String): Connection {
        val level = driverLog.level
        driverLog.level = Level.OFF
        try {
            return DriverManager.getConnection(url)
        } catch (failure: Exception) {
            val state = (failure as? SQLException)?.sqlState
            val named = "Keine Verbindung mit der Adresse aus $variable"
            throw SQLException("$named (SQLSTATE ${state ?: "unbekannt"})", state)
        } finally {
            driverLog.level = level
        }
    }
}
