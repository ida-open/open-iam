package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.FrameworkLifecycle
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.LifecycleState

/** Beispiel: Ein Container führt diese Klasse als Bean und ruft [starten] beim Start und [close] beim Anhalten. */
class FrameworkBean(
    private val framework: FrameworkLifecycle,
    private val angaben: InitializationRequest,
) : AutoCloseable {
    /** Für die Bereitschaftsprüfung des Containers. */
    val bereit: Boolean get() = framework.state() == LifecycleState.READY

    /** Ein Fehler bricht den Start des Containers ab. */
    fun starten() {
        framework.initialize(angaben)
    }

    override fun close() {
        framework.shutdown()
    }
}
