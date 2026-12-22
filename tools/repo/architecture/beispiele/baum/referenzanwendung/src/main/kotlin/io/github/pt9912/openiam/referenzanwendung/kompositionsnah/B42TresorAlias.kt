package io.github.pt9912.openiam.referenzanwendung.kompositionsnah

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPseudonymVault as Tresor

fun tresor(): Tresor = Tresor()
