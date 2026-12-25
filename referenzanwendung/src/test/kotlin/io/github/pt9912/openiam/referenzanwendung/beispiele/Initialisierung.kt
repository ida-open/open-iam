package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationRequest

/**
 * Beispiel: initialisiert das Framework und nimmt erst danach Anfragen an. [melden] geht an die Überwachung der
 * Anwendung, [uebergaben] sind die Übergaben des Betreibers. Scheitert die Initialisierung, laufen weder
 * [uebergaben] noch [anfragenAnnehmen].
 */
fun initialisieren(
    framework: FrameworkLifecycle,
    angaben: InitializationRequest,
    melden: (String) -> Unit,
    uebergaben: () -> Unit,
    anfragenAnnehmen: () -> Unit,
) {
    val bericht = try {
        framework.initialize(angaben)
    } catch (fehler: InitializationFailed) {
        val gegenstand = listOfNotNull(fehler.port, fehler.parameter, fehler.target, fehler.tenantId?.value)
        melden("Initialisierung gescheitert: ${fehler.code} $gegenstand")
        throw fehler
    }
    bericht.unreachable.forEach { melden("Nicht erreichbar: $it") }
    bericht.tlsDeviations.forEach { melden("Abweichung der Transportabsicherung: ${it.parameter}, ${it.scope}") }
    uebergaben()
    anfragenAnnehmen()
}
