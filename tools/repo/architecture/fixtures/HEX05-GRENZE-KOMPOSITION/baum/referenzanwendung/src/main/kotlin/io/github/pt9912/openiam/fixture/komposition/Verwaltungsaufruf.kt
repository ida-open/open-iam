package io.github.pt9912.openiam.fixture.komposition

import io.github.pt9912.openiam.fixture.identity.Mandantenverwaltung

class Verwaltungsaufruf {
    fun nutzen(verwaltung: Mandantenverwaltung): String = verwaltung.anlegen("mandant")
}
