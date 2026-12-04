package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Identitätsart (SPEC-338 Nr. 1), geschlossene Menge. */
enum class IdentityKind { PERSON, SERVICE }

/**
 * Anlage einer Identität (SPEC-338 Nr. 2). Eine Identität der Art `SERVICE` verlangt [responsibleId] und nimmt kein
 * [managerId]; eine der Art `PERSON` nimmt kein [responsibleId]. Der Typ prüft das nicht: Die Abweisung mit
 * `RESPONSIBLE_INVALID` bzw. `MANAGER_INVALID` und ihre Reihenfolge gehören der Umsetzung.
 */
data class IdentityCreation(
    val commandId: String,
    val kind: IdentityKind = IdentityKind.PERSON,
    val properties: Map<String, TypedValue> = emptyMap(),
    val entryDate: LocalDate? = null,
    val exitDate: LocalDate? = null,
    val responsibleId: UUID? = null,
    val unitId: UUID? = null,
    val managerId: UUID? = null,
)

/**
 * Ergebnis einer schreibenden Operation: die Identität und die `version` ihres Datensatzes (SPEC-224 Nr. 1).
 *
 * Grenze: SPEC-338 legt den Ergebnistyp nicht fest; der Typ ist Bau-Setzung.
 */
data class IdentityWriteResult(val identityId: UUID, val version: Long)

/** Auswahl des Berichts über Dienstidentitäten (SPEC-338 Nr. 7). */
enum class ServiceIdentityFilter { ALL, WITHOUT_RESPONSIBLE }

/** Eine Dienstidentität mit ihrer Verantwortlichen; `effective` ist falsch, wo keine wirksam ist (SPEC-338 Nr. 3). */
data class ServiceIdentityView(
    val identityId: UUID,
    val responsibleId: UUID?,
    val effective: Boolean,
    val lostAt: Instant?,
)

/** Wegfalleintrag einer Verantwortlichen (SPEC-338 Nr. 5). */
data class ResponsibilityLoss(
    val lossId: String,
    val serviceIdentityId: UUID,
    val responsibleId: UUID,
    val occurredAt: Instant,
)

/**
 * Driving Port der Identitäten: Anlage, Verantwortliche und Listen (SPEC-341 Nr. 1; Umsetzung `open-iam-identity`).
 * Schreibende Aufrufe tragen `commandId`; eine Wiederholung liefert das erste Ergebnis ohne zweite Wirkung. Eine
 * Abweisung wirft `BlfException`.
 */
interface IdentityPort {
    fun create(context: SecurityContext, creation: IdentityCreation): IdentityWriteResult

    /** [expectedVersion] ist die `version` des Datensatzes der Dienstidentität (SPEC-338 Nr. 4). */
    fun assignResponsible(
        context: SecurityContext,
        serviceId: UUID,
        responsibleId: UUID,
        expectedVersion: Long,
        commandId: String,
    ): IdentityWriteResult

    fun serviceIdentities(
        context: SecurityContext,
        filter: ServiceIdentityFilter,
        cursor: String?,
        limit: Int?,
    ): IamPage<ServiceIdentityView>

    fun responsibilityLosses(
        context: SecurityContext,
        since: Instant?,
        cursor: String?,
        limit: Int?,
    ): IamPage<ResponsibilityLoss>

    /** Die Identitäten mit fälligem Austritt; die Seite trägt allein `identityId` (SPEC-341 Nr. 2). */
    fun exitDue(context: SecurityContext, cursor: String?, limit: Int?): IamPage<UUID>
}
