package io.github.pt9912.openiam.blf.api

import java.util.Collections

/** Aktive Sollverpflichtung eines gebundenen Teilnehmers (SPEC-341 Nr. 1 i)). */
sealed interface InitializationObligation {
    val name: String
}

/** Der verlangte Vertrag und sein tatsächlicher Laufzeittyp. */
class InitializationPort<T : Any>(override val name: String, val type: Class<T>) : InitializationObligation {
    fun bind(instance: T?): InitializationPortBinding<T> = InitializationPortBinding(this, instance)
}

/** In diesem Lieferumfang noch fehlender Portvertrag; er kann keine gebundene Instanz erzeugen. */
class UnavailableInitializationPort(override val name: String) : InitializationObligation

/** Eine Bindung gehört genau dem deklarierenden Vertrag und der tatsächlich übergebenen Instanz. */
class InitializationPortBinding<T : Any> internal constructor(val obligation: InitializationPort<T>, val instance: T?)

/** Der Portbedarf projiziert ausschließlich die vor der Auflösung aktivierte Sollverpflichtungsstruktur. */
interface TypedInitializationParticipant : InitializationParticipant {
    val portPlan: InitializationPortPlan
    val obligations: List<InitializationObligation>
        get() = portPlan.obligations

    override fun requiredPorts(): Set<String> =
        Collections.unmodifiableSet(obligations.mapTo(linkedSetOf()) { it.name })
}

/** Eine bedingte Pflichtgruppe wird vor Auflösung ihrer Instanzen gebildet. */
class InitializationPortGroup(val active: Boolean, vararg obligations: InitializationObligation) {
    val obligations: List<InitializationObligation> = Collections.unmodifiableList(obligations.toList())
}

/** Die unveränderliche Sollstruktur aus Grundpflichten und den tatsächlich aktiven Gruppen. */
class InitializationPortPlan(
    always: List<InitializationObligation>,
    vararg conditional: InitializationPortGroup,
) {
    val always: List<InitializationObligation> = Collections.unmodifiableList(always.toList())
    val conditional: List<InitializationPortGroup> = Collections.unmodifiableList(conditional.toList())
    val obligations: List<InitializationObligation> = Collections.unmodifiableList(
        this.always + this.conditional.filter { it.active }.flatMap { it.obligations },
    )
}
