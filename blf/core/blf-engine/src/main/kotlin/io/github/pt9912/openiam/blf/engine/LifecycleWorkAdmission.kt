package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.LifecycleState

/**
 * Gemeinsamer Zustand für FrameworkLifecycle, Arbeitsaufnahme und Quittung (SPEC-428 Nr. 1 und 7).
 * Der Lebenszyklus setzt hier seine Übergänge. Mit CLOSED endet die Frist für noch offene Entscheidungen.
 */
class LifecycleWorkAdmission {
    private val monitor = Any()
    private var current = LifecycleState.CREATED

    fun state(): LifecycleState = coordinate { it }

    fun transitionTo(state: LifecycleState) = coordinate {
        current = state
    }

    internal fun <T> coordinate(work: (LifecycleState) -> T): T = synchronized(monitor) {
        work(current)
    }
}
