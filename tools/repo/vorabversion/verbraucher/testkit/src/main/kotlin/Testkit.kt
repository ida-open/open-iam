import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.testing.SecretProviderContract
import io.github.pt9912.openiam.blf.testing.SecretProviderSubject
import io.github.pt9912.openiam.blf.testing.SecretVault

/** Die Vertragsfaelle des Testkits gegen eine eigene Umsetzung: eine, die den Vertrag haelt, und eine, die ihn verletzt. */
fun main() {
    val gut = lauf(verschweigtAusfall = false)
    check(gut.cases.isNotEmpty())
    gut.assertPassed()
    val verletzt = lauf(verschweigtAusfall = true).failures.map { it.fixtureId }
    check(verletzt == listOf("SPV-CT-03")) { "Die verletzende Umsetzung scheitert an $verletzt" }
    println("testkit ${gut.cases.size} bestanden, Verletzung erkannt")
}

private fun lauf(verschweigtAusfall: Boolean) = SecretProviderContract.run("eigener-tresor") {
    val tresor = EigenerTresor(verschweigtAusfall)
    SecretProviderSubject(tresor, tresor)
}

private class EigenerTresor(private val verschweigtAusfall: Boolean) : SecretVault, SecretProvider {
    private val werte = mutableMapOf<SecretRef, SecretValue>()
    private var erreichbar = true

    override fun put(ref: SecretRef, value: SecretValue) {
        werte[ref] = value
    }

    override fun setReachable(reachable: Boolean) {
        erreichbar = reachable
    }

    override fun resolve(ref: SecretRef): SecretValue {
        if (!erreichbar) {
            if (verschweigtAusfall) return SecretValue.Password("")
            throw IllegalStateException("Verwahrung nicht erreichbar")
        }
        return werte[ref] ?: throw NoSuchElementException("Unbekannte Referenz")
    }
}
