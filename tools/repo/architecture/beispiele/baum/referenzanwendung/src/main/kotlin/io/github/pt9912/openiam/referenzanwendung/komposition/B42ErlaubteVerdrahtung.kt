package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPseudonymVault

class B42ErlaubteVerdrahtung(val keys: PseudonymKeyProvider, val vault: PseudonymVault = PostgresPseudonymVault())
