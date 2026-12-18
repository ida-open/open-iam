package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Jede Art Fehler einer Deklaration endet mit `TYPE_REGISTRATION_INVALID` und dem Feldpfad ohne Wert.
 *
 * @spec SPEC-253 Nr. 4 f)
 */
class TypeRegistryInvalidTest {
    private fun provider(vararg classes: Class<*>) = object : TypeModuleProvider {
        override val types: List<Class<*>> = classes.toList()
    }

    private fun failure(vararg classes: Class<*>): BlfException =
        assertThrows<BlfException> { TypeRegistry.register(listOf(provider(*classes))) }

    /** Die Ablehnung der Registrierung oder `null`, wenn sie gelingt. */
    private fun outcome(vararg classes: Class<*>): BlfException? =
        try {
            TypeRegistry.register(listOf(provider(*classes)))
            null
        } catch (rejection: BlfException) {
            rejection
        }

    /** Je Fall die Klassen und der Pfad, mit dem die Meldung beginnt; der Test sammelt jede Abweichung. */
    private fun check(cases: List<Pair<List<Class<*>>, String>>) {
        val deviations = cases.mapNotNull { (classes, path) ->
            val failure = outcome(*classes.toTypedArray())
            val message = failure?.message.orEmpty()
            if (failure?.code == ErrorCode.TYPE_REGISTRATION_INVALID && message.startsWith("$path: ")) null
            else "${classes.map { it.simpleName }}: erwartet $path, war ${failure?.code ?: "keine Ablehnung"} $message"
        }
        assertEquals(emptyList<String>(), deviations)
    }

    private fun one(type: Class<*>, path: String) = listOf(type) to path

    /** @spec SPEC-253 Nr. 4 f) (2) */
    @Test
    fun `eine Klasse ohne Annotation oder mit ungültiger typeId nennt den Klassennamen`() {
        check(
            listOf(
                one(NoAnnotation::class.java, NoAnnotation::class.java.name),
                one(BadTypeId::class.java, BadTypeId::class.java.name),
                one(LongTypeId::class.java, LongTypeId::class.java.name),
                one(Both::class.java, "both"),
                listOf(Dup1::class.java, Dup2::class.java) to "dup",
            ),
        )
    }

    @Test
    fun `eine ungültige oder doppelte attributeId nennt typeId und attributeId`() {
        check(
            listOf(
                one(BadAttrName::class.java, "bad_attr.GivenName"),
                one(BadAttrHyphen::class.java, "bad_attr_hyphen.bad-id"),
                one(BadAttrDigit::class.java, "bad_attr_digit.1st"),
                one(LongAttrName::class.java, "bad_attr_long.aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"),
                one(DupAttr::class.java, "dup_attr.a"),
            ),
        )
    }

    @Test
    fun `ein nicht unterstützter Typ eines Feldes und ein fehlerhaftes ENUM`() {
        check(
            listOf(
                one(UnsupportedDouble::class.java, "unsupported_double.a"),
                one(UnsupportedList::class.java, "unsupported_list.a"),
                one(UnsupportedClass::class.java, "unsupported_class.a"),
                one(UnsupportedMap::class.java, "unsupported_map.a"),
                one(BadEnum::class.java, "bad_enum.a"),
                one(EmptyEnum::class.java, "empty_enum.a"),
            ),
        )
    }

    @Test
    fun `eine unzulässige Kombination von Ergänzung und Datentyp, Wertebereich oder Größe`() {
        check(
            listOf(
                one(RangeOnText::class.java, "range_text.a"),
                one(RangeBadText::class.java, "range_bad.a"),
                one(RangeWholeDecimals::class.java, "range_whole.a"),
                one(RangeInverted::class.java, "range_inverted.a"),
                one(RangeDecimalInverted::class.java, "range_decimal_inverted.a"),
                one(SizeOnLong::class.java, "size_long.a"),
                one(SizeZeroMaxText::class.java, "size_zero.a"),
                one(SizeInverted::class.java, "size_inverted.a"),
                one(UniqueList::class.java, "unique_list.a"),
                one(IndexedList::class.java, "indexed_list.a"),
                one(PseudonymLong::class.java, "pseudonym_long.a"),
                one(CalculatedRequired::class.java, "calculated_required.a"),
                one(CalculatedPseudonym::class.java, "calculated_pseudonym.a"),
            ),
        )
    }

    @Test
    fun `Decimal ist beim BigDecimal Pflicht, sonst unzulässig, und seine Grenzen sind geprüft`() {
        check(
            listOf(
                one(DecimalMissing::class.java, "decimal_missing.a"),
                one(DecimalOnLong::class.java, "decimal_long.a"),
                one(DecimalPrecisionZero::class.java, "decimal_precision.a"),
                one(DecimalScaleOver::class.java, "decimal_scale.a"),
                one(DecimalScaleNegative::class.java, "decimal_negative.a"),
            ),
        )
    }

    @Test
    fun `eine Relation mit unbekanntem Ziel, doppelter oder ungültiger Kennung oder unmöglicher Kardinalität`() {
        check(
            listOf(
                one(RelationUnknownTarget::class.java, "rel_unknown.to_nowhere"),
                listOf(RelationDupA::class.java, RelationDupB::class.java) to "rel_dup_a.same",
                one(RelationBadId::class.java, "rel_bad_id.Bad"),
                one(RelationInverted::class.java, "rel_inverted.inv"),
                one(RelationNegativeMin::class.java, "rel_negative.neg"),
            ),
        )
    }

    @Test
    fun `eine Kennzeichnung an einem anderen Typ oder einer anderen Relation, auch in der Anwendung`() {
        check(
            listOf(
                one(AppManaged::class.java, "app_managed"),
                one(AppParticipant::class.java, "app_participant"),
                one(AppExtensible::class.java, "app_extensible"),
                one(AppRelationManaged::class.java, "app_rel_managed.app_rel"),
                one(AppRelationRemoved::class.java, "app_rel_removed.app_rel"),
                one(AppRelationHidden::class.java, "app_rel_hidden.app_rel"),
                one(IdentityWithForeignManaged::class.java, "identity.role_assignment"),
                one(RoleWithForeignRemoved::class.java, "role.identity_manager"),
                one(AccountWithForeignHidden::class.java, "account.org_unit_parent"),
            ),
        )
    }

    /** @spec SPEC-253 Nr. 4 f) (3) */
    @Test
    fun `die Meldung nennt einen Grund und keinen Wert der Deklaration`() {
        val message = failure(RangeBadText::class.java).message!!
        assertTrue(message.startsWith("range_bad.a: "), message)
        assertFalse(message.contains("abc"), message)
    }

    /**
     * Von drei Fehlern verschiedener Klassen wird der mit dem kleinsten Feldpfad gemeldet, in beiden Reihenfolgen der
     * Klassen mit derselben Meldung.
     *
     * @spec SPEC-253 Nr. 4 f) (4)
     */
    @Test
    fun `mehrere Fehler melden den kleinsten Feldpfad, in jeder Reihenfolge der Klassen`() {
        val messages = listOf(
            listOf(RangeBadText::class.java, DecimalMissing::class.java, UnsupportedDouble::class.java),
            listOf(UnsupportedDouble::class.java, DecimalMissing::class.java, RangeBadText::class.java),
        ).map { failure(*it.toTypedArray()).message }
        assertEquals(listOf("decimal_missing.a: ", "decimal_missing.a: "), messages.map { it!!.substring(0, 19) })
        assertEquals(messages[0], messages[1])
    }

    @Test
    fun `die Registrierung scheitert als Ganzes, ein gültiger Typ daneben ändert es nicht`() {
        val failure = failure(Scalars::class.java, Optionals::class.java, RangeBadText::class.java)
        assertEquals(ErrorCode.TYPE_REGISTRATION_INVALID, failure.code)
        assertTrue(failure.message!!.startsWith("range_bad.a: "))
    }
}
