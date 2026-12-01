package io.github.pt9912.openiam.fixture.persistence

import io.github.pt9912.openiam.fixture.model.Schluesselquelle

class Schluesselleser {
    fun lesen(quelle: Schluesselquelle): String = quelle.schluessel()
}
