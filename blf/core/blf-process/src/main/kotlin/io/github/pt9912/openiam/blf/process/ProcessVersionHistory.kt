package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import java.util.UUID

/** Versionsfolge unter der Objektsperre, vom Auslöser bis zum gesperrten Stand. */
internal class ProcessVersionHistory(
    private val rows: Map<Long, ObjectVersionWithProvenance>,
    val event: ObjectInstance,
    val locked: ObjectInstance,
    private val instanceId: UUID,
    private val legacyFields: Set<String>,
    private val declaredFields: (ProcessWriteProvenance) -> Set<String>?,
) {
    private val changes = mutableMapOf<Long, Set<String>>()
    private val openPositions = mutableSetOf<String>()
    val open: Set<String> get() = openPositions
    var overlay: CandidateSubject? = null
        private set

    private val unproven = mutableMapOf<String, Long>()
    private val checkedFields = mutableMapOf<Pair<Long, String>, ProcessFieldProvenance>()

    init {
        var before = event
        for (version in event.version + 1..locked.version) {
            val row = rows[version] ?: missing(version)
            if (row.instance.tenantId != event.tenantId || row.instance.id != event.id ||
                row.instance.typeId != event.typeId || row.instance.version != version
            ) missing(version)
            val positions = row.provenance?.changedAttributeIds
            if (positions != null) {
                changes[version] = positions
                before = row.instance
                continue
            }
            val properties = row.instance.properties
            val different = (before.properties.keys + properties.keys).filterTo(mutableSetOf()) {
                before.properties[it] != properties[it]
            }
            val write = row.provenance?.processWrite
            val possible = when {
                write == null -> legacyFields
                write.instanceId == instanceId -> declaredFields(write) ?: properties.keys
                else -> emptySet()
            }
            for (id in possible) {
                if (properties[id] is PseudonymizedValue) different += id
            }
            write?.fields.orEmpty().filter { properties[it.attributeId] is PseudonymizedValue }
                .mapTo(different) { it.attributeId }
            changes[version] = different
            before = row.instance
        }
    }

    /**
     * O einer Instanz mit `originalState` (SPEC-401 Nr. 4 a)): die Ereignisversion, je Position in der Reihenfolge der
     * Liste ersetzt durch den Wert jedes Eintrags, der einen nennt, mit der Version des Eintrags als Positionsversion.
     * Der Wert `open` hält die Position offen. Eine unbelegte Version oder eine Eigenversion ohne Eintrag
     * beendet die Lesung der betroffenen Position nach g).
     */
    fun recorded(entries: List<OriginalStateEntry>, value: (OriginalStateEntry, OriginalValue) -> RecordedValue):
        CandidateSubject {
        val overlay = Overlay()
        val written = entries.mapTo(mutableSetOf()) { it.commandId to it.attributeId }
        var reached = event.version
        for (entry in entries) {
            while (reached < minOf(entry.version, locked.version)) recordOwn(++reached, written)
            if (entry.version !in event.version..locked.version) unproven[entry.attributeId] = entry.version
            else entry.value?.let { overlay.record(entry, value(entry, it)) }
        }
        while (reached < locked.version) recordOwn(++reached, written)
        return overlay.checked().also { this.overlay = it }
    }

    private fun recordOwn(version: Long, written: Set<Pair<String, String>>) {
        val write = rows.getValue(version).provenance?.processWrite?.takeIf { it.instanceId == instanceId } ?: return
        for (id in changes.getValue(version)) {
            write.fields.singleOrNull { it.attributeId == id }?.takeIf { validReads(it, version) }
                ?.let { checkedFields[version to id] = it }
            if (write.commandId to id !in written) unproven[id] = version
        }
    }

    /**
     * Die Urheber der fremden Änderungen, die eine Lesung von [reads] am gesperrten Stand nach SPEC-401 Nr. 4 b) führt,
     * samt den `adoptedCauses` jedes Eintrags aus [entries] an einer Position, über die diese Herkunft lief.
     */
    fun adopted(reads: Set<String>, entries: List<OriginalStateEntry>): List<CauseSet> {
        val origin = checkedForeign(reads)
        return origin.contributions + entries
            .filter { HistoricalPosition(it.version, it.attributeId) in origin.positions }
            .mapNotNull { it.adoptedCauses }
    }

    /**
     * O einer Instanz ohne `originalState` (SPEC-401 Nr. 4 a) (6)). Es wächst je Position in Commit-Reihenfolge. Ein
     * Fremdstand überschreibt die Ereignisgrundlage nicht.
     */
    fun original(
        check: (
            ProcessWriteProvenance, CandidateSubject, ObjectInstance, ObjectInstance, Set<String>,
        ) -> Map<String, Boolean>,
    ): CandidateSubject {
        val overlay = Overlay()
        for ((version, modified) in changes) {
            val row = rows.getValue(version)
            val write = row.provenance?.processWrite
            if (write == null && row.provenance?.changedAttributeIds == null) {
                for (id in modified.intersect(legacyFields)) unproven[id] = version
            } else if (write?.instanceId == instanceId) {
                val fields = check(
                    write, overlay.subject(), rows.getValue(version - 1).instance, row.instance, unproven.keys,
                )
                for (id in modified) overlay.apply(id, write, row.instance, fields)
            }
        }
        return overlay.checked()
    }

    private inner class Overlay {
        private val values = event.properties.toMutableMap()
        private val positions = mutableMapOf<String, Long>()

        private val evaluated = mutableSetOf<String>()

        fun subject() = CandidateSubject(
            event.copy(properties = values.toMap()), event.version, positions.toMap(), evaluated.toSet(),
        )

        fun apply(id: String, write: ProcessWriteProvenance, after: ObjectInstance, confirmed: Map<String, Boolean>) {
            val proof = write.fields.singleOrNull { it.attributeId == id }
            val version = after.version
            if (proof == null || id !in confirmed || !validReads(proof, version)) {
                unproven[id] = version
                return
            }
            checkedFields[version to id] = proof
            if (confirmed[id] == true) put(id, after.properties[id], version)
        }

        fun record(entry: OriginalStateEntry, value: RecordedValue) = when (value) {
            RecordedValue.Open -> {
                evaluated.remove(entry.attributeId)
                openPositions.add(entry.attributeId)
                positions[entry.attributeId] = entry.version
            }
            is RecordedValue.Known -> {
                if (value.evaluated) evaluated.add(entry.attributeId) else evaluated.remove(entry.attributeId)
                put(entry.attributeId, value.value, entry.version)
            }
        }

        private fun put(id: String, value: ObjectValue?, version: Long) {
            if (value == null) values.remove(id) else values[id] = value
            positions[id] = version
            unproven.remove(id)
            openPositions.remove(id)
        }

        /** Die Lesung einer ungeklärten Position endet vor ihrer Wertauswertung nach g). */
        fun checked(): CandidateSubject {
            val result = subject()
            if (unproven.isEmpty() && openPositions.isEmpty()) return result
            val properties = result.instance.properties
            val checked = object : AbstractMap<String, ObjectValue>() {
                override val entries get() = properties.entries

                override fun containsKey(key: String): Boolean {
                    unproven[key]?.let { missing(it) }
                    if (key in openPositions) throw OpenRead(key)
                    return properties.containsKey(key)
                }

                override fun get(key: String): ObjectValue? {
                    unproven[key]?.let { missing(it) }
                    if (key in openPositions) throw OpenRead(key)
                    return properties[key]
                }
            }
            return result.copy(instance = result.instance.copy(properties = checked))
        }
    }

    private fun validReads(field: ProcessFieldProvenance, version: Long) = field.reads.all {
        it.typeId == event.typeId && it.objectId == event.id && it.version in event.version until version
    }

    fun requireProven(reads: Set<String>) {
        reads.firstNotNullOfOrNull { unproven[it] }?.let { missing(it) }
    }

    /** Die Auflösung verfolgt gelesene Positionen bis zu ihren belegten historischen Eingängen. */
    fun checkedForeign(reads: Set<String>): CheckedHistoryOrigin {
        val roots = reads.mapTo(linkedSetOf()) { HistoricalPosition(locked.version, it) }
        val needed = mutableMapOf(locked.version to reads.toMutableSet())
        val steps = linkedMapOf<HistoricalPosition, OriginStep>()
        for (version in locked.version downTo event.version + 1) {
            val wanted = needed.remove(version) ?: continue
            for (id in wanted) {
                val position = HistoricalPosition(version, id)
                val step = resolve(position, historicalFact(position))
                steps[position] = step
                for (next in step.successors) needed.getOrPut(next.version) { mutableSetOf() } += next.attributeId
            }
        }
        for (id in needed[event.version].orEmpty()) {
            steps[HistoricalPosition(event.version, id)] = OriginStep(HistoricalFact.Event, emptySet())
        }
        val result = OriginResolution(roots, steps)
        return CheckedHistoryOrigin.verify(event.version, locked.version, reads, result, ::historicalFact)
            ?: missing(locked.version)
    }

    fun foreign(reads: Set<String>): List<CauseSet> = checkedForeign(reads).contributions

    private fun resolve(position: HistoricalPosition, fact: HistoricalFact): OriginStep = when (fact) {
        HistoricalFact.Event -> OriginStep(fact, emptySet())
        HistoricalFact.Carried -> OriginStep(fact, setOf(position.copy(version = position.version - 1)))
        is HistoricalFact.Foreign -> OriginStep(fact, setOf(position.copy(version = position.version - 1)), fact.causes)
        is HistoricalFact.Own -> OriginStep(fact, fact.reads)
    }

    private fun historicalFact(position: HistoricalPosition): HistoricalFact {
        val (version, id) = position
        if (version == event.version) return HistoricalFact.Event
        if (!changed(version, id)) return HistoricalFact.Carried
        val record = rows.getValue(version).provenance ?: missing(version)
        if (record.changedAttributeIds == null && record.processWrite == null && id in legacyFields) missing(version)
        if (record.processWrite?.instanceId != instanceId) return HistoricalFact.Foreign(record.causes)
        val field = checkedFields[version to id] ?: missing(version)
        val reads = field.reads.mapTo(linkedSetOf()) { HistoricalPosition(it.version, it.attributeId) }
        return HistoricalFact.Own(java.util.Set.copyOf(reads))
    }

    /** Bei Auswertungsfehlern zählt jede Fremdänderung an einer genannten Position (SPEC-401 Nr. 4 k) (3)). */
    fun foreignChanges(reads: Set<String>): List<CauseSet> =
        (event.version + 1..locked.version).mapNotNull { foreignAt(it, reads) }

    /** Die Wiederwahl des verlassenen N-Ziels verlangt eine neue relevante Fremdänderung nach dem Rückwechsel. */
    fun foreignSince(version: Long, reads: Set<String>) =
        (version + 1..locked.version).any { foreignAt(it, reads) != null }

    private fun foreignAt(v: Long, reads: Set<String>): CauseSet? {
        val relevant = reads.filter { changed(v, it) }
        if (relevant.isEmpty()) return null
        val record = rows.getValue(v).provenance ?: missing(v)
        if (record.changedAttributeIds == null && record.processWrite == null && relevant.any { it in legacyFields }) {
            missing(v)
        }
        return record.causes.takeIf { record.processWrite?.instanceId != instanceId }
    }

    /**
     * Bei gleicher Pseudonymform bestimmt der gebundene Schreibschritt, ob ein fehlender Fremdbeleg nötig ist.
     * Die Prüfung liegt an der rückverfolgten Leseposition, auch für die Grenze eines Branches.
     */
    private fun changed(version: Long, id: String): Boolean {
        val row = rows.getValue(version)
        val visible = id in changes.getValue(version)
        val write = row.provenance?.processWrite
        if (row.provenance?.changedAttributeIds != null) {
            val expected = if (visible) 1 else 0
            if (write != null && write.fields.count { it.attributeId == id } != expected) missing(version)
            return visible
        }
        if (write == null && !visible && row.instance.properties[id] is PseudonymizedValue) missing(version)
        if (write != null && write.instanceId != instanceId) {
            val entries = write.fields.count { it.attributeId == id }
            if (entries > 1) missing(version)
            if (entries == 0) {
                if (visible) missing(version)
                if (row.instance.properties[id] is PseudonymizedValue && declaredFields(write)?.contains(id) != false) {
                    missing(version)
                }
            }
        }
        return visible
    }

    private fun missing(version: Long): Nothing =
        throw ProcessStandwahl.ProvenanceMissing("fehlender Herkunftsbeleg für Version $version", locked.version)
}
