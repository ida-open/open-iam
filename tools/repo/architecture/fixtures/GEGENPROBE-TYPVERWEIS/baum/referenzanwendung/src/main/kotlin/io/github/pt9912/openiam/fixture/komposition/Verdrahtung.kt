package io.github.pt9912.openiam.fixture.komposition

import io.github.pt9912.openiam.fixture.identity.Mandantenverwaltung

class Verdrahtung(val verwaltung: Mandantenverwaltung) {
    fun weiterreichen(): Mandantenverwaltung = verwaltung
}
