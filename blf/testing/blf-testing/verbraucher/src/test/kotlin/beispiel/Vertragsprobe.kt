package beispiel

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.SecretProviderContract
import io.github.pt9912.openiam.blf.testing.SecretProviderSubject
import io.github.pt9912.openiam.blf.testing.SecretVault
import io.github.pt9912.openiam.blf.testing.Verdict
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Vertragsprobe {
    @Test
    fun beispielAdapter() {
        val secret = { broken: Boolean ->
            SecretProviderContract.run("beispiel-tresor") {
                val vault = BeispielTresor(broken)
                SecretProviderSubject(vault, vault)
            }
        }
        val belege = listOf(
            beleg("OWN-ADAPTER-01", secret(false), secret(true), numbered("SPV-CT", 3), "SPV-CT-03"),
            laufzeitbeleg(),
            policybeleg(),
        )
        assertEquals(System.getProperty("openiam.vertragsverbraucher.jdk").toInt(), Runtime.version().feature())
        assertEquals(
            Path.of(System.getProperty("openiam.vertragsverbraucher.javaHome")).toRealPath(),
            Path.of(System.getProperty("java.home")).toRealPath(),
        )
        Files.write(Path.of(System.getProperty("openiam.vertragsverbraucher.ergebnisse")), belege)
    }
}

internal fun numbered(prefix: String, count: Int) = (1..count).map { "%s-%02d".format(prefix, it) }

internal fun beleg(
    id: String,
    positive: ContractReport,
    negative: ContractReport,
    expected: List<String>,
    violated: String,
): String {
    val passing = expected.associateWith { Verdict.PASS }
    assertEquals(expected.size, positive.cases.size)
    assertEquals(expected.size, negative.cases.size)
    assertEquals(passing, positive.cases.associate { it.fixtureId to it.verdict })
    assertEquals(passing + (violated to Verdict.FAIL), negative.cases.associate { it.fixtureId to it.verdict })
    return "$id $violated"
}

private class BeispielTresor(private val masksUnavailable: Boolean) : SecretVault, SecretProvider {
    private val values = mutableMapOf<SecretRef, SecretValue>()
    private var reachable = true

    override fun put(ref: SecretRef, value: SecretValue) {
        values[ref] = value
    }

    override fun setReachable(reachable: Boolean) {
        this.reachable = reachable
    }

    override fun resolve(ref: SecretRef): SecretValue {
        if (!reachable) {
            if (masksUnavailable) return SecretValue.Password("")
            throw IllegalStateException("Verwahrung nicht erreichbar")
        }
        return values[ref] ?: throw NoSuchElementException("Unbekannte Referenz")
    }
}
