package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.ParameterContext
import org.junit.jupiter.api.extension.ParameterResolver

/**
 * Gibt jedem Parameter vom Typ [PersistenzTestumgebung] dieselbe Testumgebung des Laufs: Der erste Fall, der sie
 * braucht, startet sie im Store der Wurzel, und das Ende des Laufs schließt sie dort. Jede Klasse der Einheit bezieht
 * sie über diese Erweiterung, keine startet eine eigene, denn alle teilen das Compose-Projekt des Laufs.
 */
internal class MitPersistenzUmgebung : ParameterResolver {
    override fun supportsParameter(parameter: ParameterContext, context: ExtensionContext): Boolean =
        parameter.parameter.type == PersistenzTestumgebung::class.java

    override fun resolveParameter(parameter: ParameterContext, context: ExtensionContext): PersistenzTestumgebung =
        context.root.getStore(NAMENSRAUM).computeIfAbsent(
            PersistenzTestumgebung::class.java, { PersistenzTestumgebung() }, PersistenzTestumgebung::class.java,
        )

    private companion object {
        val NAMENSRAUM: ExtensionContext.Namespace =
            ExtensionContext.Namespace.create(MitPersistenzUmgebung::class.java)
    }
}
