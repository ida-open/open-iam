package io.github.pt9912.openiam.probe

class Metadaten {
    fun lesen(wert: List<String>): Int = wert.size
}

object Reflexion {
    @JvmStatic fun lesen(): Int = Metadaten::class.members.size
}
