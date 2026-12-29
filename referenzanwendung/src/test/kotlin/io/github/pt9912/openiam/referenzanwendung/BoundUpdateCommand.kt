package io.github.pt9912.openiam.referenzanwendung

/** Gibt dem Durchstich den tatsächlichen Handler für die Wahl des Isolationsgrads. */
fun Basiskomposition.boundUpdateCommand() = objectCommands().single { it.commandType == "UPDATE_OBJECT" }
