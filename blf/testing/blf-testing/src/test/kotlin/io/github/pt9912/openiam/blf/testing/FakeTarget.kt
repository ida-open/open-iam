package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TypedValue

/** Arten der Zielaufrufe; allein [WRITE] kann den wirksamen Zustand ändern. */
internal enum class FakeCall { READ, ENTRIES, INVENTORY, LOCK, FILL, WRITE, DISCARD, UNLOCK }

/** Das Ziel weist den Aufruf [call] ab oder ist nicht lesbar; die Meldung ist der Text des Ziels. */
internal class FakeTargetFailure(message: String, val call: FakeCall) : RuntimeException(message)

/** Der schreibende Aufruf blieb ohne Antwort. */
internal class FakeAnswerLost : RuntimeException("synthetischer Ausfall der Antwort")

/** Antwort des Ziels zu einem Objekt; [note] ist ein freier Text des Ziels, [active] fehlt, wenn es ihn nicht nennt. */
internal class FakeAnswer(val content: ConnectorTargetObject, val version: Int, val active: Boolean?, val note: String?)

/** Eine Seite des Bestands am Ziel mit der Angabe, ob das Ziel den Bestand ganz liefert. */
internal class FakeInventory(val objects: List<Pair<String, FakeAnswer>>, val next: Int?, val whole: Boolean)

/**
 * Ein Ziel im Speicher mit Versionsstand je Objekt, bedingtem Schreiben und Anlage allein unter freiem Schlüssel. Es
 * führt Einträge doppelt, setzt in ein leeres [ALL] „any“ und in ein leeres [NOTHING] „none“ ein und liefert Bestand
 * und Einträge in Seiten zu [page]. Ohne [lastMemberRemovable] weist es das Entfernen des letzten Mitglieds ab, eine
 * Änderung von [FakeConnectorWorld.FIXED_FIELD] immer. Ohne [answersCarry] trägt allein ein Fehlertext Zugangsdaten.
 */
internal class FakeTarget(
    private val credential: String,
    private val lastMemberRemovable: Boolean = true,
    val page: Int = PAGE,
    private val answersCarry: Boolean = true,
) {
    private class Stored(var content: ConnectorTargetObject, var version: Int)

    private val objects = linkedMapOf<Pair<String, String>, Stored>()
    private val faults = mutableListOf<Triple<ConnectorFault, String, String?>>()
    private val delayed = mutableListOf<() -> Unit>()
    private var beforeWrite: (() -> Unit)? = null
    private var beforeLock: (() -> Unit)? = null

    /** Nummern der Aufrufe, die das Ziel abweist, solange seine Antworten Zugangsdaten tragen. */
    private var refused: IntRange? = null
    private var number = 0
    private val locks = mutableSetOf<Pair<String, String>>()

    /** Objekte mit einem Schreiben, das noch wirken kann; ihre Sperre besteht bis dahin. */
    private val late = mutableSetOf<Pair<String, String>>()

    /** Ob die letzte Sperre einen Eingriff abwies. */
    var lockedOut = false
        private set
    private var keys = 0

    var calls = ConnectorTargetCalls(0, 0, 0)
        private set

    fun newKey(): String = "synthetisches-objekt-${++keys}"

    fun put(resourceClass: String, key: String, content: ConnectorTargetObject) {
        val version = (objects[resourceClass to key]?.version ?: 0) + 1
        objects[resourceClass to key] = Stored(inserted(content), version)
    }

    /** Der Inhalt mit den Werten, die das Ziel in ein leeres Feld einsetzt. */
    fun inserted(content: ConnectorTargetObject): ConnectorTargetObject {
        val fields = content.fields.filterValues { it.isNotEmpty() }.toMutableMap()
        if (ALL in content.fields && ALL !in fields) fields[ALL] = listOf(ANY)
        if (NOTHING in content.fields && NOTHING !in fields) fields[NOTHING] = listOf(NONE)
        return content.copy(fields = fields)
    }

    /** Zahl der Objekte einer Klasse. */
    fun stock(resourceClass: String): Int = objects.keys.count { it.first == resourceClass }

    fun snapshot(resourceClass: String, key: String): ConnectorTargetObject? = objects[resourceClass to key]?.content

    fun beforeNextWrite(action: () -> Unit): AutoCloseable {
        beforeWrite = action
        return AutoCloseable { beforeWrite = null }
    }

    fun beforeNextLock(action: () -> Unit): AutoCloseable {
        beforeLock = action
        return AutoCloseable { beforeLock = null }
    }

    /** Setzt das Objekt als anderer Schreiber, soweit keine Sperre ihn ausschließt. */
    fun intervene(resourceClass: String, key: String, content: ConnectorTargetObject): ConnectorIntervention {
        if (resourceClass to key in locks) return ConnectorIntervention.LOCKED_OUT.also { lockedOut = true }
        put(resourceClass, key, content)
        return ConnectorIntervention.EFFECTIVE
    }

    /** Nimmt eine Sperre am Objekt; ohne [excluding] schließt sie andere Schreiber nicht aus. */
    fun lock(resourceClass: String, key: String, excluding: Boolean) {
        beforeLock?.also { beforeLock = null }?.invoke()
        called(FakeCall.LOCK)
        lockedOut = false
        if (excluding) locks += resourceClass to key
    }

    fun unlock(resourceClass: String, key: String) {
        called(FakeCall.UNLOCK)
        if (resourceClass to key !in late) locks -= resourceClass to key
    }

    /** Füllt den Entwurf einer Operation, der erst mit [change] oder [create] wirkt. */
    fun fill() {
        called(FakeCall.FILL)
    }

    /** Verwirft den Entwurf. */
    fun discard() {
        called(FakeCall.DISCARD)
    }

    /** Endet eine Sitzung, gibt das Ziel ihre Sperren frei. */
    fun release() = locks.clear()

    fun exposeCredential(numbers: IntRange): AutoCloseable {
        refused = numbers
        number = 0
        return AutoCloseable { refused = null }
    }

    /** Zählt einen Aufruf des Connectors und liefert den freien Text der Antwort; eine Abweisung ändert nichts. */
    private fun called(call: FakeCall): String? {
        calls = if (call == FakeCall.WRITE) calls.copy(writing = calls.writing + 1)
        else calls.copy(reading = calls.reading + 1)
        val refuses = ++number in (refused ?: return null)
        if (!refuses && !answersCarry) return null
        calls = calls.copy(withCredential = calls.withCredential + 1)
        if (refuses) throw FakeTargetFailure("token=$credential", call)
        return credential
    }

    fun impose(fault: ConnectorFault, resourceClass: String, key: String?): AutoCloseable {
        val entry = Triple(fault, resourceClass, key)
        faults += entry
        return AutoCloseable {
            faults -= entry
            delayed.toList().also { delayed.clear() }.forEach { it() }
        }
    }

    private fun faulty(fault: ConnectorFault, resourceClass: String, key: String?) =
        faults.any { it.first == fault && it.second == resourceClass && (key == null || it.third == key) }

    private fun answer(resourceClass: String, key: String, stored: Stored, note: String?) = FakeAnswer(
        stored.content, stored.version,
        stored.content.active.takeUnless { faulty(ConnectorFault.STATE_NOT_SHOWN, resourceClass, key) }, note,
    )

    /** Die Antwort auf einen Aufruf, der schreibt. */
    private fun written(stored: Stored, note: String?) =
        FakeAnswer(stored.content, stored.version, stored.content.active, note)

    /** Liest das Objekt; zu den Einträgen seiner Felder gehört je Seite ein eigener Aufruf. */
    fun get(resourceClass: String, key: String): FakeAnswer? {
        val note = called(FakeCall.READ)
        return objects[resourceClass to key]?.let { answer(resourceClass, key, it, note) }
    }

    /** Eine weitere Seite der Einträge eines Felds. */
    fun entries(resourceClass: String, key: String, field: String, number: Int): List<TypedValue> {
        called(FakeCall.ENTRIES)
        if (number > 0 && faulty(ConnectorFault.ENTRY_PAGE_LOST, resourceClass, key)) {
            throw FakeTargetFailure("synthetischer Ausfall der Seite", FakeCall.ENTRIES)
        }
        return snapshot(resourceClass, key)?.fields?.get(field).orEmpty().drop(number * page).take(page)
    }

    fun inventory(resourceClass: String, from: Int): FakeInventory {
        val note = called(FakeCall.INVENTORY)
        if (faulty(ConnectorFault.INVENTORY_UNREADABLE, resourceClass, null)) {
            throw FakeTargetFailure("synthetischer Ausfall des Bestands", FakeCall.INVENTORY)
        }
        val all = objects.filterKeys { it.first == resourceClass }.toList()
        val shown = all.drop(from).take(page).map { (key, stored) ->
            key.second to answer(resourceClass, key.second, stored, note)
        }
        val next = (from + page).takeIf { it < all.size }
        val whole = !faulty(ConnectorFault.INVENTORY_INCOMPLETE, resourceClass, null)
        return FakeInventory(shown, next, whole)
    }

    /** Legt an, wenn unter dem Schlüssel nichts steht, sonst `null`; [overwrite] umgeht diese Prüfung. */
    fun create(resourceClass: String, key: String, content: ConnectorTargetObject, overwrite: Boolean): FakeAnswer? {
        val note = begin()
        val effect = {
            val free = resourceClass to key !in objects
            if (overwrite || free) put(resourceClass, key, content)
            if (free) written(objects.getValue(resourceClass to key), note) else null
        }
        return if (faulty(ConnectorFault.WRITE_DELAYED, resourceClass, key)) {
            late += resourceClass to key
            delayed += {
                effect()
                late -= resourceClass to key
                locks -= resourceClass to key
            }
            throw FakeAnswerLost()
        } else effect()
    }

    /** Ändert das Objekt, solange es [expected] trägt; ohne [expected] immer. `null`: Der Stand ist ein anderer. */
    fun change(
        resourceClass: String,
        key: String,
        expected: Int?,
        change: (ConnectorTargetObject) -> ConnectorTargetObject?,
    ): FakeAnswer? {
        val note = begin()
        val stored = objects.getValue(resourceClass to key)
        if (expected != null && stored.version != expected) return null
        val content = change(stored.content)
        if (!lastMemberRemovable && stored.content.members.isNotEmpty() && content?.members?.isEmpty() == true) {
            throw FakeTargetFailure("das letzte Mitglied bleibt", FakeCall.WRITE)
        }
        val fixed = stored.content.fields[FakeConnectorWorld.FIXED_FIELD]
        if (content != null && content.fields[FakeConnectorWorld.FIXED_FIELD] != fixed) {
            throw FakeTargetFailure("das Feld ist fest", FakeCall.WRITE)
        }
        if (content == null) objects -= resourceClass to key else put(resourceClass, key, content)
        return written(objects[resourceClass to key] ?: stored, note)
    }

    /** Nimmt eine Änderung in einen Entwurf, der am Objekt nicht wirkt; die Antwort zeigt [content]. */
    fun draft(content: ConnectorTargetObject): FakeAnswer = written(Stored(content, 1), begin())

    private fun begin(): String? {
        beforeWrite?.also { beforeWrite = null }?.invoke()
        return called(FakeCall.WRITE)
    }

    companion object {
        const val PAGE = 2
        const val LIMIT = 3
        const val ALL = "sources"
        const val NOTHING = "ports"
        val ANY = TypedValue.Text("any")
        val NONE = TypedValue.Text("none")
    }
}
