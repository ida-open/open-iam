package io.github.pt9912.openiam.fixture.komposition

import io.github.pt9912.openiam.fixture.persistence.Verbindungsquelle

class Anbindung : Verbindungsquelle {
    override fun oeffnen(): String = "komposition"
}
