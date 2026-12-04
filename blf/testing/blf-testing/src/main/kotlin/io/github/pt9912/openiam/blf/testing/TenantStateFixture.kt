package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState

/** Mittel des Aufrufers, den Zustand eines Mandanten herzustellen (SPEC-300 Nr. 3 b)). */
interface TenantStateFixture {
    /**
     * Stellt den Mandanten [tenantId] auf [state]; ein frischer Aufbau führt jeden Mandanten als `ACTIVE`. Jeder
     * Aufruf eines Driving Ports an einem Mandanten in `SUSPENDED` oder `DELETION_PENDING` ist `TENANT_SUSPENDED`, in
     * `DELETED` `TENANT_UNKNOWN`, ohne Wirkung (SPEC-300 Nr. 3 b), d)). Aus `SUSPENDED` und `DELETION_PENDING` stellt
     * `ACTIVE` den Mandanten wieder her; die Aufzeichnungen der `commandId` gelten danach weiter (SPEC-443 Nr. 7: sie
     * entfallen mit dem Löschen des Mandanten, nicht mit der Sperre).
     */
    fun setTenantState(tenantId: TenantId, state: TenantState)
}
