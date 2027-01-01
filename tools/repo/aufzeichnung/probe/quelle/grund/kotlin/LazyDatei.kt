package io.github.pt9912.openiam.probe

object Bau {
    fun objekt(): Int = 1
    fun companion(): Int = 2
    fun datei(): Int = 3
}

object LazyObjekt {
    val wert by lazy { Bau.objekt() }
}

class MitCompanion {
    companion object {
        val wert by lazy { Bau.companion() }
    }
}

val dateiWert by lazy { Bau.datei() }
