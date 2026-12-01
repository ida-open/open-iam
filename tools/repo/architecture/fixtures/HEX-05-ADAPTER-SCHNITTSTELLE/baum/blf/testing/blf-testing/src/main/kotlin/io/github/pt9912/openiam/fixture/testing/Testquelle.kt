package io.github.pt9912.openiam.fixture.testing

class Testquelle : io.github.pt9912.openiam.fixture.persistence.Verbindungsquelle {
    override fun oeffnen(): String = "test"
}
