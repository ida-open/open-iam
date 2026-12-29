package io.github.pt9912.openiam.referenzanwendung

/** Gibt dem Durchstich den tatsächlichen Handler für die Wahl des Isolationsgrads. */
fun Basiskomposition.boundUpdateCommand() = boundProcessCommand("UPDATE_OBJECT")

fun Basiskomposition.boundProcessCommand(type: String) = objectCommands().single { it.commandType == type }
