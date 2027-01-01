package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import org.junit.platform.engine.discovery.DiscoverySelectors
import org.junit.platform.launcher.TagFilter
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder
import org.junit.platform.launcher.core.LauncherFactory

private const val FIXED_ARGUMENTS = 4

/** Die Vorgabe stammt vom ungeteilten Quellsatz, die Ist-Menge von den Forks und den frischen JUnit-Berichten. */
fun main(args: Array<String>) {
    val (phase, directory, count, reports) = args
    val root = Path.of(directory)
    val expected = root.resolve("methods")
    when (phase) {
        "discover" -> {
            val roots = args.drop(FIXED_ARGUMENTS).map { Path.of(it) }.toSet()
            val request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectClasspathRoots(roots))
                .filters(TagFilter.excludeTags("keycloak", "ganzer-weg"))
                .build()
            val methods = LauncherFactory.create().discover(request).methods().map { it.uniqueId }
            check(methods.isNotEmpty() && methods.distinct().size == methods.size) { "Keine eindeutige Testauswahl" }
            Files.write(expected, methods.sorted())
        }
        "verify" -> {
            checkEmbeddedResults(root, count.toInt(), Path.of(reports))
            Files.createFile(root.resolve("verified"))
        }
        else -> error("Unbekannte Prüfphase $phase")
    }
}
