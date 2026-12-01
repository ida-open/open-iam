package io.github.pt9912.openiam.fixture.engine

import io.github.pt9912.openiam.fixture.persistence.Verbindungsquelle

class Kernquelle : Verbindungsquelle {
    override fun oeffnen(): String = "kern"
}
