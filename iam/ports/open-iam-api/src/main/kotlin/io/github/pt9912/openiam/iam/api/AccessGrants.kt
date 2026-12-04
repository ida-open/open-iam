package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext
import java.util.UUID

/**
 * Driving Port der Zugriffe auf einzelne Objekte (SPEC-314 Nr. 1; Umsetzung `open-iam-access`): Er beendet einen
 * Zugriff ohne Anfrage. Anlegen geht über die Relationsports (SPEC-424 Nr. 2), Anfragen über [AccessRequestPort]. Eine
 * Abweisung wirft `BlfException`.
 */
interface AccessGrantPort {
    /**
     * Beendet einen vorgemerkten oder bestehenden Datensatz mit `REVOKED` ohne Anfrage. Verlangt `relation.delete` am
     * Quellobjekt mit Art und Ziel; [expectedVersion] ist die `version` des Datensatzes (SPEC-427).
     */
    fun revoke(context: SecurityContext, grantId: UUID, expectedVersion: Long, commandId: String)
}
