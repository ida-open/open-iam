package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import java.util.UUID

/** Versionsfolge unter der Objektsperre, vom Auslöser bis zum gesperrten Stand. */
internal class ProcessVersionHistory(
    private val rows: Map<Long, ObjectVersionWithProvenance>,
    val event: ObjectInstance,
    val locked: ObjectInstance,
    private val instanceId: UUID,
    private val legacyFields: Set<String>,
) {
    private val changes = mutableMapOf<Long, Set<String>>()
    private val unproven = mutableMapOf<String, Long>()
    private val checkedFields = mutableMapOf<Pair<Long, String>, ProcessFieldProvenance>()

    init {
        var before = event
        for (version in event.version + 1..locked.version) {
            val row = rows[version] ?: missing(version)
            val properties = row.instance.properties
            val different = (before.properties.keys + properties.keys).filterTo(mutableSetOf()) {
                before.properties[it] != properties[it]
            }
            // Auch ein pseudonymisiertes Attribut mit gleicher gespeicherter Form kann eine Eigenwirkung sein.
            row.provenance?.processWrite?.fields?.mapTo(different) { it.attributeId }
            changes[version] = different
            before = row.instance
        }
    }

    /** O wächst je Position in Commit-Reihenfolge. Ein Fremdstand überschreibt die Ereignisgrundlage nicht. */
    fun original(
        check: (ProcessWriteProvenance, CandidateSubject, ObjectInstance, ObjectInstance, Set<String>) -> Map<String, Boolean>,
    ): CandidateSubject {
        val values = event.properties.toMutableMap()
        val positions = mutableMapOf<String, Long>()
        fun subject() = CandidateSubject(event.copy(properties = values.toMap()), event.version, positions.toMap())
        for ((version, modified) in changes) {
            val row = rows.getValue(version)
            if (row.provenance?.processWrite == null) {
                for (id in modified.intersect(legacyFields)) unproven[id] = version
            }
            val own = row.provenance?.processWrite?.takeIf { it.instanceId == instanceId } ?: continue
            val fields = check(own, subject(), rows.getValue(version - 1).instance, row.instance, unproven.keys)
            for (id in modified) {
                val proof = own.fields.singleOrNull { it.attributeId == id }
                if (proof == null || id !in fields || proof.reads.any { read ->
                        read.typeId != event.typeId || read.objectId != event.id || read.version !in event.version until version
                    }) {
                    unproven[id] = version
                    continue
                }
                checkedFields[version to id] = proof
                if (fields[id] != true) continue
                val value = row.instance.properties[id]
                if (value == null) values.remove(id) else values[id] = value
                positions[id] = version
                unproven.remove(id)
            }
        }
        val result = subject()
        if (unproven.isEmpty()) return result
        val properties = result.instance.properties
        val checked = object : Map<String, ObjectValue> by properties {
            override fun get(key: String): ObjectValue? {
                unproven[key]?.let { missing(it) }
                return properties[key]
            }
        }
        return result.copy(instance = result.instance.copy(properties = checked))
    }

    fun requireProven(reads: Set<String>) {
        reads.firstNotNullOfOrNull { unproven[it] }?.let { missing(it) }
    }

    /** N verfolgt gelesene Positionen einer Eigenwirkung bis zur beim Schreiben belegten Eingabeversion. */
    fun foreign(reads: Set<String>): List<CauseSet> {
        val needed = mutableMapOf(locked.version to reads.toMutableSet())
        val causes = mutableListOf<CauseSet>()
        for (version in locked.version downTo event.version + 1) {
            val wanted = needed.remove(version) ?: continue
            val previous = needed.getOrPut(version - 1) { mutableSetOf() }
            val changed = changes.getValue(version)
            for (id in wanted) {
                if (id !in changed) {
                    previous += id
                    continue
                }
                val record = rows.getValue(version).provenance ?: missing(version)
                if (record.processWrite == null && id in legacyFields) missing(version)
                if (record.processWrite?.instanceId != instanceId) {
                    causes += record.causes
                    previous += id
                    continue
                }
                val field = checkedFields[version to id] ?: missing(version)
                for (read in field.reads) needed.getOrPut(read.version) { mutableSetOf() } += read.attributeId
            }
        }
        return causes
    }

    /** Die Wiederwahl des verlassenen N-Ziels verlangt eine neue relevante Fremdänderung nach dem Rückwechsel. */
    fun foreignSince(version: Long, reads: Set<String>) = (version + 1..locked.version).any { v ->
        val relevant = changes[v].orEmpty().intersect(reads)
        if (relevant.isEmpty()) return@any false
        val record = rows.getValue(v).provenance ?: missing(v)
        if (record.processWrite == null && relevant.any { it in legacyFields }) missing(v)
        record.processWrite?.instanceId != instanceId
    }

    private fun missing(version: Long): Nothing =
        throw ProcessStandwahl.ProvenanceMissing("fehlender Herkunftsbeleg für Version $version", locked.version)
}
