package io.github.pt9912.openiam.fixture.persistence

import io.github.pt9912.openiam.fixture.model.Schluesselquelle

class Schluesselspeicher : Schluesselquelle {
    override fun schluessel(): String = "k"
}
