package probe

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.event.EventListener
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.boot.context.event.ApplicationStartedEvent

@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
class Konfiguration {
  @EventListener
  fun gestartet(e: ApplicationStartedEvent) { println("PROBE ApplicationStartedEvent empfangen") }

  @EventListener
  fun bereit(e: ApplicationReadyEvent) { println("PROBE ApplicationReadyEvent empfangen") }
}

fun main() {
  val ctx = SpringApplication.run(Konfiguration::class.java)
  println("PROBE SpringApplication.run zurückgekehrt; läuft: ${ctx.isRunning}; JDK ${System.getProperty("java.version")}; " +
    "Kotlin ${KotlinVersion.CURRENT}")
  ctx.close()
}
