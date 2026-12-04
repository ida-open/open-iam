package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import org.junit.jupiter.api.Assertions.assertEquals

internal fun providerOf(vararg classes: Class<*>) = object : TypeModuleProvider {
    override val types: List<Class<*>> = classes.toList()
}

/** Die Ablehnung der Registrierung von [classes] oder `null`, wenn sie gelingt. */
internal fun rejectionOf(vararg classes: Class<*>): BlfException? =
    try {
        TypeRegistry.register(listOf(providerOf(*classes)))
        null
    } catch (rejection: BlfException) {
        rejection
    }

/** Je Fall die Klassen und der Pfad, mit dem die Meldung beginnt; der Test sammelt jede Abweichung. */
internal fun assertRejections(cases: List<Pair<List<Class<*>>, String>>) {
    val deviations = cases.mapNotNull { (classes, path) ->
        val failure = rejectionOf(*classes.toTypedArray())
        val ok = failure?.code == ErrorCode.TYPE_REGISTRATION_INVALID &&
            failure.message.orEmpty().startsWith("$path: ")
        val actual = "${failure?.code ?: "keine Ablehnung"} ${failure?.message}"
        if (ok) null else "${classes.map { it.simpleName }}: erwartet $path, war $actual"
    }
    assertEquals(emptyList<String>(), deviations)
}
