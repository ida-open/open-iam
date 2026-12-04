package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CalculatedValuePreview
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PreviewedValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/**
 * Mittel des Aufrufers hinter dem Vertrag: aktiver Regelstand und Objekte mit einem berechneten Attribut. Das
 * berechnete Attribut `score` des Typs [PreviewContract.TYPE] ist nach dem aktiven Stand das Produkt aus dem
 * Attribut `input` und dem Faktor des Stands.
 */
interface PreviewWorld {
    /** Setzt den aktiven Regelstand des Mandanten: `score` ist `input` mal [factor]. */
    fun activateStand(tenantId: TenantId, factor: Long)

    /**
     * Legt ein Objekt mit der Eingabe [input] an. Gespeichert ist [storedScore]; [pending] heißt, die Neuberechnung
     * des Werts steht aus (SPEC-386 Nr. 4 g)), [storedScore] ist dann nicht der Wert nach dem aktiven Stand.
     */
    fun addObject(tenantId: TenantId, objectId: UUID, input: Long, storedScore: Long, pending: Boolean)

    /** Der gespeicherte Wert von `score`, wie ihn die Datenhaltung führt. */
    fun storedScore(tenantId: TenantId, objectId: UUID): Long?
}

/** Aufbau der Fälle von `CalculatedValuePreview`: der Vertrag, die Welt dahinter und die `UnitOfWork`. */
class PreviewSubject(val preview: CalculatedValuePreview, val world: PreviewWorld, val unitOfWork: UnitOfWork)

/** Kennungen des Aufbaus der Vorschau-Fälle. */
object PreviewContract {
    const val TYPE = "contract-scored"
    const val SCORE = "score"
    const val INPUT = "input"
}

/**
 * Fälle des Vertrags `CalculatedValuePreview` (`portId` [PORT_ID]) nach SPEC-388 Nr. 1, SPEC-386 Nr. 4 f) und g) und
 * SPEC-304 Nr. 1 (`ISO-01`, `ISO-03`). `ISO-03` ist eine Lesart: „Ändern“ ist hier die vorgesehene Änderung.
 */
object CalculatedValuePreviewContract {
    const val PORT_ID = "calculated-value-preview"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val plain = contractId(1)
    private val pendingInB = contractId(2)
    private const val NEW_INPUT = 5L
    private const val INPUT = 3L
    private const val FACTOR_A = 2L
    private const val FACTOR_B = 10L
    private const val STALE_B = 777L

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PreviewSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("ISO-01", ::valuesFollowTheStandOfTheTenant),
        ContractCase("ISO-03", ::previewWritesNothing),
    )

    private fun instance(tenantId: TenantId, id: UUID, input: Long) = ObjectInstance(
        tenantId, id, PreviewContract.TYPE, OBJECT_SCHEMA, 1, mapOf(PreviewContract.INPUT to TypedValue.Integer(input)),
    )

    private fun change(tenantId: TenantId, ids: List<UUID>) = PlannedChange(
        objects = ids.map { ObjectChange(instance(tenantId, it, INPUT), instance(tenantId, it, NEW_INPUT)) },
    )

    private fun PreviewSubject.ask(tenantId: TenantId, ids: List<UUID>): List<PreviewedValue> =
        unitOfWork.read(tenantId) { tx -> preview.preview(tx, tenantId, change(tenantId, ids)) }

    private fun PreviewSubject.preview(tenantId: TenantId, ids: List<UUID>): List<PreviewedValue> {
        val shown = ask(tenantId, ids)
        oracle(shown.map { it.objectId }.sorted() == ids.sorted()) {
            "preview unter $tenantId nennt nicht genau einen Eintrag je Objekt: $shown"
        }
        return shown
    }

    private fun value(id: UUID, before: Long, after: Long, pending: Boolean) = PreviewedValue(
        PreviewContract.TYPE, id, PreviewContract.SCORE, TypedValue.Integer(before), TypedValue.Integer(after), pending,
    )

    private fun PreviewSubject.populate() {
        world.activateStand(A, FACTOR_A)
        world.activateStand(B, FACTOR_B)
        world.addObject(A, plain, INPUT, INPUT * FACTOR_A, false)
        world.addObject(B, plain, INPUT, INPUT * FACTOR_B, false)
        world.addObject(A, pendingInB, INPUT, INPUT * FACTOR_A, false)
        world.addObject(B, pendingInB, INPUT, STALE_B, true)
    }

    /**
     * `ISO-01`: dieselben Kennungen in A und B mit verschiedenem aktivem Stand (Faktor 2 und 10); in B steht die
     * Neuberechnung eines der Objekte aus. Unter A liefert `preview` je Objekt genau einen Eintrag, Werte nach dem
     * Stand von A und ohne das Kennzeichen von B; unter B die Werte nach dem Stand von B, für das Objekt mit
     * ausstehender Neuberechnung `before` aus der Eingabe (nicht der gespeicherte, veraltete Wert) und `pending` wahr.
     * Die Form der Antwort ist eine Lesart von SPEC-388 Nr. 1.
     */
    private fun valuesFollowTheStandOfTheTenant(subject: PreviewSubject) = with(subject) {
        populate()
        val ids = listOf(plain, pendingInB)
        sameEntries(
            "preview unter A", preview(A, ids),
            setOf(
                value(plain, INPUT * FACTOR_A, NEW_INPUT * FACTOR_A, false),
                value(pendingInB, INPUT * FACTOR_A, NEW_INPUT * FACTOR_A, false),
            ),
        )
        sameEntries(
            "preview unter B", preview(B, ids),
            setOf(
                value(plain, INPUT * FACTOR_B, NEW_INPUT * FACTOR_B, false),
                value(pendingInB, INPUT * FACTOR_B, NEW_INPUT * FACTOR_B, true),
            ),
        )
    }

    /**
     * `ISO-03` (Lesart): Nach der Vorschau unter A sind die gespeicherten Werte der Objekte in A und B unverändert; der
     * Vertrag schreibt nichts (SPEC-388 Nr. 1: „ohne zu schreiben“, LH-FA-36 f): „ändert nichts“).
     */
    private fun previewWritesNothing(subject: PreviewSubject) = with(subject) {
        populate()
        ask(A, listOf(plain, pendingInB))
        val stored = listOf(A to plain, A to pendingInB, B to plain, B to pendingInB).associateWith { (tenant, id) ->
            world.storedScore(tenant, id)
        }
        val expected = mapOf(
            (A to plain) to INPUT * FACTOR_A, (A to pendingInB) to INPUT * FACTOR_A,
            (B to plain) to INPUT * FACTOR_B, (B to pendingInB) to STALE_B,
        )
        oracle(stored == expected) { "nach preview unter A sind die gespeicherten Werte $stored, erwartet $expected" }
    }
}
