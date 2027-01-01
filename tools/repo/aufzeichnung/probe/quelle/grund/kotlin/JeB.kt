package io.github.pt9912.openiam.probe

object JeB {
    val wert: Int by lazy { JeK.wert }
}

/** Die Liste der Proben nennt den Initialisierer als einmalige Arbeit. */
object GelistetB {
    val wert: Int by lazy { Bau.hashCode() }
}
