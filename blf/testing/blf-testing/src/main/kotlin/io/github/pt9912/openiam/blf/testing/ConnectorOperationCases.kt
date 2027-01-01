package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.InventoryPage
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult

/** Grund einer Zeile zu `UPDATE`, wenn die Klasse kein Feld führt, das das Ziel nach der Anlage ändert. */
internal const val NOT_CHANGEABLE = "kein im Ziel änderbares Feld"

/** Was der Nachweis nennt, wenn die Klasse keine zwei Felder für Setzen und Leeren in einer Operation führt. */
private const val WITHOUT_CLEARING = "ohne ein Feld zu setzen und ein anderes zu leeren: dafür fehlen änderbare Felder"

/** Eine Operation mit dem Inhalt am Ziel davor, leer bei einer Anlage, und danach, leer nach dem Löschen. */
internal class PlannedWrite(
    val op: Operation,
    val before: ConnectorTargetObject?,
    val after: ConnectorTargetObject?,
    val fields: Map<String, Set<TypedValue>> = emptyMap(),
    val members: Set<String> = emptySet(),
)

/** Ein Objekt, das je Feld mit mehreren Einträgen zwei führt, sonst einen. */
internal fun ConnectorCase.several(
    described: ConnectorClass,
    members: Collection<String> = members(described, 2),
    active: Boolean = true,
) = ConnectorTargetObject(
    samples(described).associate { it.name to if (it.multiple) listOf(it.first, it.second) else listOf(it.first) },
    members.toSet(), active,
)

/**
 * [op] an einem Objekt mit zwei Mitgliedern und je Feld möglichst mehreren Einträgen, an dem sie etwas ändert: mit zwei
 * Mitgliedern, jedem Feld einer Anlage und jedem änderbaren Feld. Ohne änderbares Feld ist `UPDATE` nicht möglich.
 */
internal fun ConnectorCase.planned(
    described: ConnectorClass,
    op: Operation,
    active: Boolean = op != Operation.ENABLE,
): PlannedWrite? {
    val start = several(described, active = active)
    return when (op) {
        Operation.CREATE -> PlannedWrite(op, null, start, start.fields.mapValues { it.value.toSet() }, start.members)
        Operation.UPDATE -> changed(start, samples(described).filter { it.changeable }.associate {
            it.name to setOf(it.second)
        }).takeIf { it.fields.isNotEmpty() }
        Operation.ADD_MEMBER -> {
            val added = members(described, ConnectorCase.MEMBER_SAMPLES).drop(2).toSet()
            PlannedWrite(op, start, start.copy(members = start.members + added), members = added)
        }
        Operation.REMOVE_MEMBER -> {
            val three = members(described, 3)
            val removed = three.take(2).toSet()
            PlannedWrite(op, start.copy(members = three.toSet()), start.copy(members = three.toSet() - removed),
                members = removed)
        }
        Operation.DISABLE, Operation.ENABLE -> PlannedWrite(op, start, start.copy(active = !active))
        Operation.DELETE -> PlannedWrite(op, start, null)
    }
}

/** Ein `UPDATE` von [fields] an [before]; alles andere bleibt. */
private fun changed(before: ConnectorTargetObject, fields: Map<String, Set<TypedValue>>) = PlannedWrite(
    Operation.UPDATE, before, before.copy(fields = before.fields + fields.mapValues { it.value.toList() }), fields,
)

/** `PTC-CT-01`: je beschriebener Operation Lesen, Schreiben, Lesen. */
internal fun ConnectorCase.operations() {
    for (described in descriptor.classes) {
        for (op in Operation.entries.filter { it in described.operations }) {
            rows.row(ConnectorCheck.OPERATION, described.resourceClass, op) { operation(described, op) }
        }
        rows.row(ConnectorCheck.ACTIVE_ABSENT, described.resourceClass) {
            if (Operation.DISABLE in described.operations) RowOutcome.omitted("Klasse mit DISABLE")
            else {
                val key = placed(described.resourceClass, filled(described))
                holds(found(described.resourceClass, key).active == null) { "read nennt active ohne DISABLE" }
                holds(item(described.resourceClass, key).active == null) { "list nennt active ohne DISABLE" }
                RowOutcome.PASSED
            }
        }
    }
}

/** Kennt die Klasse `DISABLE`, läuft eine Operation zu Feldern oder Mitgliedern auch am deaktivierten Objekt. */
internal fun ConnectorCase.states(described: ConnectorClass): List<Boolean> =
    if (Operation.DISABLE in described.operations) listOf(true, false) else listOf(true)

private fun ConnectorCase.operation(described: ConnectorClass, op: Operation): RowOutcome {
    if (op == Operation.UPDATE) return updated(described)
    val member = op in ConnectorCase.MEMBER_OPERATIONS
    val plans = if (member) states(described).map { planned(described, op, it) } else listOf(planned(described, op))
    plans.filterNotNull().forEach { perform(described, it) }
    return RowOutcome.PASSED
}

private fun ConnectorCase.updated(described: ConnectorClass): RowOutcome {
    val changeable = samples(described).filter { it.changeable }
    if (changeable.isEmpty()) return RowOutcome.omitted(NOT_CHANGEABLE)
    val cleared = changeable.firstOrNull { it.clearable }?.takeIf { changeable.size > 1 }
    for (active in states(described)) {
        val first = checkNotNull(planned(described, Operation.UPDATE, active))
        val key = perform(described, first)
        val second = changed(checkNotNull(first.after), changeable.associate {
            it.name to if (it.multiple) setOf(it.first, it.second) else setOf(it.first)
        })
        perform(described, second, key)
        if (cleared == null) continue
        val set = changeable.first { it != cleared }
        val both = mapOf(set.name to setOf(set.second), cleared.name to emptySet())
        perform(described, changed(checkNotNull(second.after), both), key)
    }
    return if (cleared == null) RowOutcome(RowResult.PASS, WITHOUT_CLEARING) else RowOutcome.PASSED
}

/** Führt [plan] an [known], sonst an einem eigenen Objekt aus; `read`, Ziel und `list` zeigen danach denselben Stand. */
private fun ConnectorCase.perform(described: ConnectorClass, plan: PlannedWrite, known: String? = null): String {
    val name = described.resourceClass
    val key = known ?: plan.before?.let { placed(name, it) } ?: newKey(name)
    if (plan.before == null) holds(read(name, key) is ReadResult.Absent) { "read nennt ein Objekt, das es nicht gibt" }
    expectApplied(change(plan.op, name, key, plan.fields, plan.members))
    if (plan.after == null) {
        val after = read(name, key)
        holds(after is ReadResult.Absent) { "read liefert nach DELETE ${nameOf(after)} statt Absent" }
        expectEffect(described, key, plan)
        for (page in pages(name)) {
            holds(page is InventoryPage.Page) { "list liefert nach DELETE ${nameOf(page)} statt Page" }
            val items = (page as InventoryPage.Page).items
            holds(items.none { it.externalKey == key }) { "list nennt das Objekt nach DELETE weiter" }
        }
    } else {
        expectState(described, key, wanted(name, key, plan.after, plan))
        val found = found(name, key)
        val item = item(name, key)
        holds(item.fields == found.fields) { "list nennt andere Felder als read" }
        holds(item.members == found.members) { "list nennt andere Mitglieder als read" }
        holds(item.active == found.active) { "list nennt ein anderes Aktivsein als read" }
    }
    return key
}

/** Der verlangte Inhalt; ob eine Anlage aktiv ist, bestimmt das Ziel. */
private fun ConnectorCase.wanted(name: String, key: String, after: ConnectorTargetObject, plan: PlannedWrite) =
    if (plan.before == null) after.copy(active = target(name, key)?.active ?: true) else after

/** Das Ziel führt den Inhalt nach [plan], nach dem Löschen kein Objekt. */
internal fun ConnectorCase.expectEffect(described: ConnectorClass, key: String, plan: PlannedWrite) {
    val name = described.resourceClass
    if (plan.after != null) expectStored(described, key, wanted(name, key, plan.after, plan))
    else holds(target(name, key) == null) { "das Ziel führt das Objekt nach DELETE weiter" }
}
