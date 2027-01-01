package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.EmptyMeaning
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.ReadResult

private const val NO_UPDATE = "Operation UPDATE nicht beschrieben"
private const val NO_REMOVAL = "Operation REMOVE_MEMBER nicht beschrieben"
private const val FIXED = "Feld nach der Anlage nicht änderbar"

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
                oracle(found(described.resourceClass, key).active == null) { "read nennt active ohne DISABLE" }
                oracle(item(described.resourceClass, key).active == null) { "list nennt active ohne DISABLE" }
                RowOutcome.PASSED
            }
        }
    }
}

private fun ConnectorCase.operation(described: ConnectorClass, op: Operation): RowOutcome = when (op) {
    Operation.CREATE -> created(described)
    Operation.UPDATE -> updated(described)
    Operation.ADD_MEMBER, Operation.REMOVE_MEMBER -> memberChanged(described, op)
    Operation.DISABLE, Operation.ENABLE -> switched(described, op)
    Operation.DELETE -> deleted(described)
}

private fun ConnectorCase.created(described: ConnectorClass): RowOutcome {
    val name = described.resourceClass
    val key = newKey(name)
    val content = filled(described, members(described, 1).toSet())
    oracle(read(name, key) is ReadResult.Absent) { "read nennt ein Objekt, das es nicht gibt" }
    expectApplied(change(Operation.CREATE, name, key, content.fields.mapValues { it.value.toSet() }, content.members))
    val found = found(name, key)
    expectOthers(described, found, emptySet())
    expectMembers(found.members, content.members)
    return RowOutcome.PASSED
}

private fun ConnectorCase.updated(described: ConnectorClass): RowOutcome {
    val name = described.resourceClass
    val field = samples(described).firstOrNull { it.changeable }
        ?: return RowOutcome.omitted("kein im Ziel änderbares Feld")
    val members = members(described, 1).toSet()
    val key = placed(name, filled(described, members))
    expectApplied(change(Operation.UPDATE, name, key, mapOf(field.name to setOf(field.second))))
    val found = found(name, key)
    expectField(found.fields, field.name, setOf(field.second))
    expectOthers(described, found, setOf(field.name))
    expectMembers(found.members, members)
    return RowOutcome.PASSED
}

private fun ConnectorCase.memberChanged(described: ConnectorClass, op: Operation): RowOutcome {
    val name = described.resourceClass
    val (kept, changed) = members(described, 2)
    val both = setOf(kept, changed)
    val adding = op == Operation.ADD_MEMBER
    val key = placed(name, filled(described, if (adding) setOf(kept) else both))
    expectApplied(change(op, name, key, members = setOf(changed)))
    val found = found(name, key)
    expectMembers(found.members, if (adding) both else setOf(kept))
    expectOthers(described, found, emptySet())
    return RowOutcome.PASSED
}

private fun ConnectorCase.switched(described: ConnectorClass, op: Operation): RowOutcome {
    val name = described.resourceClass
    val enabling = op == Operation.ENABLE
    val key = placed(name, filled(described, active = !enabling))
    expectApplied(change(op, name, key))
    val found = found(name, key)
    val expected = enabling.takeIf { Operation.DISABLE in described.operations }
    oracle(found.active == expected) { "active ist nach $op nicht $expected" }
    expectOthers(described, found, emptySet())
    return RowOutcome.PASSED
}

private fun ConnectorCase.deleted(described: ConnectorClass): RowOutcome {
    val name = described.resourceClass
    val key = placed(name, filled(described))
    expectApplied(change(Operation.DELETE, name, key))
    val after = read(name, key)
    oracle(after is ReadResult.Absent) { "read liefert nach DELETE ${nameOf(after)} statt Absent" }
    return RowOutcome.PASSED
}

/** `PTC-CT-01` je Feld des Deskriptors: lesen, mehrere Einträge, leeren, Höchstzahl, Seiten. */
internal fun ConnectorCase.fields() {
    for (described in descriptor.classes) {
        for (field in described.fields) {
            fun check(check: ConnectorCheck, op: Operation?, body: FieldCheck.() -> RowOutcome) =
                rows.row(check, described.resourceClass, op, field.name) {
                    FieldCheck(this, described, samples(described).single { it.name == field.name }).body()
                }
            check(ConnectorCheck.FIELD_READ, null) { readable() }
            check(ConnectorCheck.FIELD_ENTRIES, Operation.UPDATE) { ifWritten { entries() } }
            check(ConnectorCheck.FIELD_CLEARED, Operation.UPDATE) { ifWritten { cleared() } }
            check(ConnectorCheck.FIELD_WHEN_EMPTY, Operation.UPDATE) { whenEmpty(field.whenEmpty) }
            check(ConnectorCheck.DUPLICATE_ENTRY, Operation.UPDATE) { ifWritten { duplicate() } }
            check(ConnectorCheck.ENTRY_LIMIT, Operation.UPDATE) { ifWritten { aboveLimit() } }
            check(ConnectorCheck.ENTRY_PAGE, null) { lostPage() }
        }
    }
}

/** Prüfungen an einem Feld einer Klasse. */
private class FieldCheck(
    private val case: ConnectorCase,
    private val described: ConnectorClass,
    private val field: ConnectorFieldSample,
) {
    private val name = described.resourceClass

    private fun placed(vararg entries: TypedValue): String {
        val content = case.filled(described)
        return case.placed(name, content.copy(fields = content.fields + (field.name to entries.toList())))
    }

    private fun update(key: String, entries: Set<TypedValue>) =
        case.change(Operation.UPDATE, name, key, mapOf(field.name to entries))

    private fun expectRead(key: String, entries: Set<TypedValue>) =
        case.expectField(case.found(name, key).fields, field.name, entries)

    /** Das Feld trägt [entries], jedes andere ist unverändert. */
    private fun expect(key: String, entries: Set<TypedValue>) {
        val found = case.found(name, key)
        case.expectField(found.fields, field.name, entries)
        case.expectOthers(described, found, setOf(field.name))
    }

    fun ifWritten(body: () -> RowOutcome): RowOutcome = when {
        Operation.UPDATE !in described.operations -> RowOutcome.omitted(NO_UPDATE)
        !field.changeable -> RowOutcome.omitted(FIXED)
        else -> body()
    }

    fun readable(): RowOutcome {
        val entries = if (field.multiple) setOf(field.first, field.second) else setOf(field.first)
        expectRead(placed(*entries.toTypedArray()), entries)
        return RowOutcome.PASSED
    }

    fun entries(): RowOutcome {
        if (!field.multiple) return RowOutcome.omitted("Feld führt am Ziel einen Eintrag")
        val key = placed(field.first)
        case.expectApplied(update(key, setOf(field.first, field.second)))
        expect(key, setOf(field.first, field.second))
        case.expectApplied(update(key, setOf(field.second)))
        expect(key, setOf(field.second))
        return RowOutcome.PASSED
    }

    fun cleared(): RowOutcome {
        if (!field.clearable) return RowOutcome.omitted("Ziel weist das Leeren ab")
        clear()
        return RowOutcome.PASSED
    }

    private fun clear(): String {
        val key = placed(field.first)
        case.expectApplied(update(key, emptySet()))
        expect(key, field.emptied)
        return key
    }

    fun whenEmpty(stated: EmptyMeaning): RowOutcome {
        if (!field.changeable) return RowOutcome(RowResult.PASS, whenEmpty = EmptyObservation.IMMUTABLE)
        if (Operation.UPDATE !in described.operations) return RowOutcome.omitted(NO_UPDATE)
        if (!field.clearable) {
            val key = placed(field.first)
            case.expectRejected(update(key, emptySet()), ErrorCode.CONNECTOR_PERMANENT_FAILURE)
            expect(key, setOf(field.first))
            return RowOutcome(RowResult.PASS, whenEmpty = EmptyObservation.EMPTYING_REJECTED)
        }
        return observedEmpty(stated, case.opens(name, clear(), field.name))
    }

    fun duplicate(): RowOutcome {
        if (!field.duplicable) return RowOutcome.omitted("Ziel führt keinen Eintrag mehrfach")
        val key = placed(field.first, field.first, field.second)
        expect(key, setOf(field.first, field.second))
        case.expectApplied(update(key, setOf(field.second)))
        expect(key, setOf(field.second))
        oracle(field.first !in case.target(name, key)?.fields?.get(field.name).orEmpty()) {
            "ein Vorkommen des entfernten Eintrags steht noch am Ziel"
        }
        return RowOutcome.PASSED
    }

    fun aboveLimit(): RowOutcome {
        if (field.aboveLimit.isEmpty()) return RowOutcome.omitted("Ziel ohne Höchstzahl")
        val key = placed(field.first)
        val before = case.calls().writing
        case.expectRejected(update(key, field.aboveLimit), ErrorCode.CONNECTOR_PERMANENT_FAILURE)
        oracle(case.calls().writing == before) { "apply schreibt trotz Menge über der Höchstzahl" }
        expect(key, setOf(field.first))
        return RowOutcome.PASSED
    }

    fun lostPage(): RowOutcome {
        if (field.acrossPages.isEmpty()) return RowOutcome.omitted("Ziel liefert Einträge nicht seitenweise")
        val key = placed(*field.acrossPages.toTypedArray())
        expectRead(key, field.acrossPages)
        val result = case.during(ConnectorFault.ENTRY_PAGE_LOST, name, key) { case.read(name, key, outage = true) }
        oracle(result is ReadResult.Unreadable && result.code == ErrorCode.CONNECTOR_RETRYABLE) {
            "read liefert ${nameOf(result)} statt Unreadable mit CONNECTOR_RETRYABLE"
        }
        return RowOutcome.PASSED
    }
}

/** `PTC-CT-01` je Klasse mit `REMOVE_MEMBER`: das Entfernen des letzten Mitglieds und seine Wirkung. */
internal fun ConnectorCase.emptyMembers() {
    for (described in descriptor.classes) {
        val op = Operation.REMOVE_MEMBER
        rows.row(ConnectorCheck.LAST_MEMBER, described.resourceClass, op) {
            when {
                op !in described.operations -> RowOutcome.omitted(NO_REMOVAL)
                !sample(described).lastMemberRemovable -> RowOutcome.omitted("Ziel weist das Leeren ab")
                else -> RowOutcome.PASSED.also { withoutMembers(described) }
            }
        }
        rows.row(ConnectorCheck.MEMBERS_WHEN_EMPTY, described.resourceClass, op) {
            when {
                op !in described.operations -> RowOutcome.omitted(NO_REMOVAL)
                !sample(described).lastMemberRemovable -> lastMemberKept(described)
                else -> observedEmpty(
                    described.membersWhenEmpty, opens(described.resourceClass, withoutMembers(described), null),
                )
            }
        }
    }
}

private fun ConnectorCase.withoutMembers(described: ConnectorClass): String {
    val last = members(described, 1).toSet()
    val key = placed(described.resourceClass, filled(described, last))
    expectApplied(change(Operation.REMOVE_MEMBER, described.resourceClass, key, members = last))
    expectMembers(found(described.resourceClass, key).members, emptySet())
    return key
}

private fun ConnectorCase.lastMemberKept(described: ConnectorClass): RowOutcome {
    val last = members(described, 1).toSet()
    val key = placed(described.resourceClass, filled(described, last))
    val outcome = change(Operation.REMOVE_MEMBER, described.resourceClass, key, members = last)
    expectRejected(outcome, ErrorCode.CONNECTOR_PERMANENT_FAILURE)
    expectMembers(found(described.resourceClass, key).members, last)
    return RowOutcome(RowResult.PASS, whenEmpty = EmptyObservation.EMPTYING_REJECTED)
}

/** Vergleicht die Beobachtung am Ziel mit der Angabe des Deskriptors; allein `NOT_UNRESTRICTED` kann scheitern. */
private fun observedEmpty(stated: EmptyMeaning?, opens: Boolean): RowOutcome = when {
    !opens -> RowOutcome(RowResult.PASS, whenEmpty = EmptyObservation.OPENS_NOTHING)
    stated == EmptyMeaning.NOT_UNRESTRICTED -> RowOutcome(
        RowResult.FAIL, "leer wirkt unbeschränkt, der Deskriptor nennt NOT_UNRESTRICTED", EmptyObservation.OPENS,
    )
    else -> RowOutcome(RowResult.PASS, whenEmpty = EmptyObservation.OPENS)
}
