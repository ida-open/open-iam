package probe

import io.micronaut.context.event.StartupEvent
import io.micronaut.runtime.Micronaut
import io.micronaut.runtime.event.annotation.EventListener
import io.micronaut.runtime.server.event.ServerStartupEvent
import jakarta.inject.Singleton
import java.net.InetSocketAddress
import java.net.Socket

fun ausgabe(s: String) = println("PROBE $s")

fun hoert(port: Int): Boolean = try { Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 300) }; true } catch (e: Exception) { false }

@Singleton
class Beobachter {
  private val port = System.getenv("MICRONAUT_SERVER_PORT")!!.toInt()

  @EventListener
  fun beiStart(e: StartupEvent) {
    ausgabe("StartupEvent empfangen; HTTP-Server nimmt Verbindungen an: ${hoert(port)}")
    if (System.getenv("FEHLER") == "StartupEvent") throw IllegalStateException("Fehler im StartupEvent")
  }

  @EventListener
  fun beiServerStart(e: ServerStartupEvent) {
    ausgabe("ServerStartupEvent empfangen; HTTP-Server nimmt Verbindungen an: ${hoert(port)}")
    if (System.getenv("FEHLER") == "ServerStartupEvent") throw IllegalStateException("Fehler im ServerStartupEvent")
  }
}

fun main() {
  try {
    val ctx = Micronaut.run(Beobachter::class.java)
    ausgabe("Kotlin ${KotlinVersion.CURRENT}; Micronaut.run zurückgekehrt; läuft: ${ctx.isRunning}; HTTP-Server nimmt Verbindungen an: ${hoert(System.getenv("MICRONAUT_SERVER_PORT")!!.toInt())}")
    ctx.close()
  } catch (t: Throwable) {
    ausgabe("Micronaut.run endet mit ${t.javaClass.name}: ${t.message}")
    System.exit(3)
  }
}
