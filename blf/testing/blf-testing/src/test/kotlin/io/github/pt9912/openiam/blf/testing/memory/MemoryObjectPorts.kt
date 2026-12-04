package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.ObjectPortsSubject

/** Die Objekt-Ports im Speicher samt Fixture, mit der Verletzung [defect] oder ohne (SPEC-440). */
internal fun memoryObjectPorts(defect: ObjectPortDefect?): ObjectPortsSubject {
    val world = ObjectWorld(defect)
    return ObjectPortsSubject(MemoryObjectCommands(world), MemoryObjectQueries(world), world)
}
