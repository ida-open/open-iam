package io.github.pt9912.openiam.iam.access.types.beispiel;

import io.github.pt9912.openiam.blf.api.Managed;
import io.github.pt9912.openiam.iam.types.access.Role;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Managed
record B44ErlaubteImporte(BigDecimal betrag, Instant zeitpunkt, LocalDate tag, List<String> namen, UUID id, Role rolle) {
}
