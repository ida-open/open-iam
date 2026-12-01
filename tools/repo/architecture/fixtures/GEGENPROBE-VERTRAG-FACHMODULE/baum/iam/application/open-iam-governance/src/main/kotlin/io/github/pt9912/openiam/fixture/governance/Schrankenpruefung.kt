package io.github.pt9912.openiam.fixture.governance

import io.github.pt9912.openiam.fixture.access.Zuweisungsschranke

class Schrankenpruefung : Zuweisungsschranke {
    override fun zulaessig(): Boolean = true

    fun pruefen(schranke: Zuweisungsschranke): Boolean = schranke.zulaessig()
}
