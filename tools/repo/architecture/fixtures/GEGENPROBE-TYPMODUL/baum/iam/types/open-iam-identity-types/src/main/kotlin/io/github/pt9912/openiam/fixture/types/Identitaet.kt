package io.github.pt9912.openiam.fixture.types

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class Art { PERSON, DIENST }

data class Identitaet(
    val id: UUID,
    val name: String,
    val nummer: Long,
    val aktiv: Boolean,
    val satz: BigDecimal,
    val eintritt: LocalDate,
    val geaendert: Instant,
    val art: Art,
    val gruppen: List<String>,
)
