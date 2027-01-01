package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction

/**
 * Zugang der Aktivierung zu den Aktivierungsaufträgen (SPEC-441 Nr. 6): [insert] legt einen Auftrag an, [open] liefert
 * die offenen des Mandanten, [update] ersetzt einen bei gleicher `version` und ist sonst falsch.
 */
class ActivationJobAccess(
    internal val insert: (Transaction, TenantId, ActivationJob) -> Unit,
    internal val open: (Transaction, TenantId) -> List<ActivationJob>,
    internal val update: (Transaction, TenantId, ActivationJob, Long) -> Boolean,
)
