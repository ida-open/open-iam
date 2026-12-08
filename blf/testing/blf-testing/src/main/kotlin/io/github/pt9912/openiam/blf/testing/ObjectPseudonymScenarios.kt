package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.KeyPurpose
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PseudonymKeyState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.PseudonymModel.ALIAS
import io.github.pt9912.openiam.blf.testing.PseudonymModel.EMAIL
import io.github.pt9912.openiam.blf.testing.PseudonymModel.PERSON
import io.github.pt9912.openiam.blf.testing.PseudonymModel.PHONE
import java.time.Instant

/**
 * Szenarien `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückführung (SPEC-242 `PSEUDO-E2E-011`, SPEC-235 Nr. 4, SPEC-236
 * Nr. 3 bis Nr. 5, SPEC-246), `OCP-SC-17` bis `OCP-SC-19`: je Ursache ein Fall. Gilt der Fehler, ist die Mutation
 * ohne Wirkung und ohne Klartext in der Meldung, und dieselbe Mutation mit derselben `commandId` gelingt nach der
 * Wiederherstellung (SPEC-443 Nr. 5). Bei neuen Befehlen gehen die Fehler früherer Schritte dem MAC für den
 * Befehlsinhalt und der Pseudonymisierung voraus (SPEC-440 Nr. 5). Den benötigten Schlüsselzweck bestimmt die
 * Mutation nach SPEC-236 Nr. 5.
 */
internal object ObjectPseudonymScenarios {
    private const val SEEN = "ohne Tresoreintrag, Ereignis, Audit und Log, ohne Ausfall eines Aufrufs von Provider " +
        "und Tresor, Siegelzeile (SPEC-236 Nr. 7), zurückgerollte Siegelung, doppelten Suchschlüssel und " +
        "Wiederholung mit vernichtetem MAC-Schlüssel der Aufzeichnung sowie Token-Wiederverwendung ohne den " +
        "aktiven VAULT-Schlüssel nach SPEC-236 Nr. 7"

    val cases: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OCP-SC-17", SEEN, ::refusesWithoutAnActiveKey),
        ContractCase("OCP-SC-18", SEEN, ::refusesAtTheSealLimit),
        ContractCase("OCP-SC-19", SEEN, ::refusesWhenARecordedKeyIsMissing),
    )

    private val epoch = Instant.EPOCH

    /** Zweck und Attribute, die seinen Schlüssel brauchen: `MAC` jedes (SPEC-443 Nr. 3), `VAULT` die Siegelung. */
    private val needs = mapOf(KeyPurpose.MAC to listOf(EMAIL, PHONE), KeyPurpose.VAULT to listOf(PHONE))

    /** Wie der Schlüssel des Zwecks nicht aktiv ist, auch wenn der Provider ihn nennt (SPEC-236 Nr. 3 und Nr. 5). */
    private enum class Shortage(val named: Boolean, val change: (PseudonymKeyState) -> PseudonymKeyState) {
        NONE_ACTIVE(false, { it.copy(revokedAt = it.validFrom.plusSeconds(1)) }),
        RETIRED_NAMED(true, { it.copy(retiredAt = it.validFrom.plusSeconds(1)) }),
        REVOKED_NAMED(true, { it.copy(revokedAt = it.validFrom.plusSeconds(1)) }),
        COMPROMISED_NAMED(true, { it.copy(compromisedFrom = it.validFrom.plusSeconds(1)) }),
        DESTROYED_NAMED(true, { it.copy(destroyedAt = it.validFrom.plusSeconds(1)) }),
        SHORT_NAMED(true, { it.copy(bits = BELOW_MINIMUM_BITS) }),
    }

    /**
     * Fehlender aktiver Schlüssel oder aktive Provider-Angabe mit `retiredAt`, `revokedAt`, `compromisedFrom`,
     * `destroyedAt` oder zu kurzer Länge (SPEC-244). Die Fehlerprüfung betrifft `MAC` und `VAULT`.
     */
    private fun refusesWithoutAnActiveKey(subject: ObjectPortsSubject) = with(subject) {
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        var number = 0
        for ((purpose, attributes) in needs) for (shortage in Shortage.entries) for (attribute in attributes) {
            val what = "$purpose, $shortage, $attribute"
            val probe = PseudonymProbe(subject, context, attribute, "key${number++}")
            book.alter(book.activeId(purpose), shortage.change)
            if (!shortage.named) book.deactivate(purpose)
            book.push()
            probe.refuses(what)
            probe.precedes(what)
            probe.plain(what)
            book.replaceActive(purpose)
            probe.succeeds(what)
        }
        KeyPurpose.entries.forEach { book.activate(book.introduce(it, bits = MINIMUM_BITS)) }
        book.push(record = true)
        listOf(EMAIL, PHONE).forEach {
            PseudonymProbe(subject, context, it, "shortest-$it").succeeds("Schlüssel mit 128 Bit, $it")
        }
        checksThePurposeForExistingValues(subject, context, book)
    }

    private fun checksThePurposeForExistingValues(
        subject: ObjectPortsSubject,
        context: SecurityContext,
        book: KeyBook,
    ) = with(subject) {
        val creation = ObjectCreation(
            commandId(), PERSON, mapOf(EMAIL to text("carried-email"), PHONE to text("carried-phone")),
        )
        val existing = commands.create(context, creation).objectId
        val before = queries.get(context, PERSON, existing)
        listOf(EMAIL, PHONE).forEach { attribute ->
            val value = before.properties[attribute]
            oracle(value is PseudonymizedValue && value.form.startsWith(PseudonymModel.formPrefix(attribute))) {
                "der Ausgangswert für $attribute ist kein Pseudonym"
            }
        }
        book.deactivate(KeyPurpose.VAULT)
        book.push()
        val stable = PseudonymProbe(subject, context, EMAIL, "without-vault")
        stable.succeeds("stabiles Attribut ohne aktiven VAULT-Schlüssel")
        book.deactivate(KeyPurpose.MAC)
        book.push()
        val alias = ALIAS to text("carried")
        val change = ObjectUpdate(commandId(), PERSON, existing, before.version, mapOf(alias))
        commands.update(context, change)
        val carried = queries.get(context, PERSON, existing)
        oracle(carried.version == before.version + 1 && carried.properties == before.properties + alias) {
            "die Änderung ohne neue Klarwerte erhält die beiden Formen nicht"
        }
        val removal = ObjectUpdate(commandId(), PERSON, existing, carried.version, mapOf(EMAIL to null, PHONE to null))
        commands.update(context, removal)
        val removed = queries.get(context, PERSON, existing)
        oracle(removed.version == carried.version + 1 && removed.properties == mapOf(alias)) {
            "die Entfernung ohne aktive Schlüssel entfernt nicht beide Formen oder ändert weitere Daten"
        }
    }

    /**
     * Siegelungsgrenze (SPEC-246): Mit zwei Siegelungen Rest gelingen zwei Anlagen mit neuem Klartext, die dritte und
     * eine Änderung mit neuem Klartext enden mit `PSEUDONYMIZATION_UNAVAILABLE`. Ohne Siegelung gelingt auch an der
     * Grenze: derselbe Klartext (`addRef`, SPEC-237 Nr. 4), ein stabiles Attribut und eine Mutation ohne
     * pseudonymisierten Wert. Die Grenze gilt je Schlüssel eines Mandanten; ein neuer aktiver `VAULT`-Schlüssel hebt
     * sie auf.
     */
    private fun refusesAtTheSealLimit(subject: ObjectPortsSubject) = with(subject) {
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        val probe = PseudonymProbe(subject, context, PHONE, "limit")
        fixture.limitSeals(A, 2)
        probe.createsWith("zweitletzte erlaubte Siegelung", "first-clear")
        probe.createsWith("letzte erlaubte Siegelung", "second-clear")
        probe.refuses("Siegelungsgrenze")
        probe.precedes("Siegelungsgrenze")
        probe.plain("Siegelungsgrenze")
        probe.createsWith("derselbe Klartext an der Grenze", "first-clear")
        PseudonymProbe(subject, context, EMAIL, "limit-stable").succeeds("stabiles Attribut an der Grenze")
        val inB = PseudonymProbe(subject, pseudoAdmin(B), PHONE, "limit-b")
        inB.createsWith("Mandant B an der Grenze von Mandant A", "b-clear")
        fixture.limitSeals(B, 0)
        inB.refuses("Siegelungsgrenze ohne Rest")
        book.replaceActive(KeyPurpose.VAULT)
        probe.succeeds("neuer VAULT-Schlüssel")
    }

    /** Ein Schlüssel, der in `keys` fehlt, und ob er die Mutation anhält (SPEC-236 Nr. 4 und Nr. 5). */
    private enum class Missing(val halts: Boolean, val prepare: (KeyBook) -> String) {
        RETIRED(true, { introduced(it, record = true) { key -> key.copy(retiredAt = epoch) } }),
        REVOKED(true, { introduced(it, record = true) { key -> key.copy(revokedAt = epoch) } }),
        COMPROMISED(true, { introduced(it, record = true) { key -> key.copy(compromisedFrom = epoch) } }),
        ACTIVATED_ONLY(true, ::replacedAfterActivation),
        UNUSED_RECORDED(false, { introduced(it, record = true) }),
        UNUSED_UNRECORDED(false, { introduced(it, record = false) }),
        DESTROYED_RECORDED(
            false,
            { introduced(it, record = true) { key -> key.copy(retiredAt = epoch, destroyedAt = epoch) } },
        ),
    }

    private fun introduced(
        book: KeyBook,
        record: Boolean,
        change: (PseudonymKeyState) -> PseudonymKeyState = { it },
    ): String {
        val id = book.introduce(KeyPurpose.MAC)
        book.alter(id, change)
        book.push(record)
        return id
    }

    /** Ein einst aktiver `MAC`-Schlüssel ohne weiteren Zustand, den ein neuer abgelöst hat. */
    private fun replacedAfterActivation(book: KeyBook): String {
        val id = book.introduce(KeyPurpose.MAC)
        book.activate(id)
        book.push(record = true)
        book.replaceActive(KeyPurpose.MAC)
        return id
    }

    /**
     * Schlüssel fehlt im Bestand: Fehlt in `keys` ein erfasster `MAC`-Schlüssel (mit `activatedAt`, `retiredAt`,
     * `revokedAt` oder `compromisedFrom`), endet die Mutation, die Formen oder Suchschlüssel bildet, mit
     * `PSEUDONYMIZATION_UNAVAILABLE`; ein eingeführter, nie aktiver (erfasst oder nicht) und ein erfasst vernichteter
     * halten sie nicht an.
     */
    private fun refusesWhenARecordedKeyIsMissing(subject: ObjectPortsSubject) = with(subject) {
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        var number = 0
        for (missing in Missing.entries) for (attribute in listOf(EMAIL, PHONE)) {
            val what = "$missing, $attribute"
            val gone = missing.prepare(book)
            val probe = PseudonymProbe(subject, context, attribute, "missing${number++}")
            val key = book.drop(gone)
            book.push()
            if (missing.halts) {
                probe.refuses(what)
                probe.precedes(what)
                probe.plain(what)
                book.restore(key)
                book.push()
                probe.succeeds(what)
            } else {
                probe.succeeds(what)
                book.restore(key)
            }
        }
        ignoresAnUnneededVaultKey(subject, context, book)
    }

    private fun ignoresAnUnneededVaultKey(subject: ObjectPortsSubject, context: SecurityContext, book: KeyBook) {
        val former = book.activeId(KeyPurpose.VAULT)
        book.push(record = true)
        book.replaceActive(KeyPurpose.VAULT)
        book.alter(former) { it.copy(retiredAt = it.validFrom.plusSeconds(1)) }
        book.push(record = true)
        val probes = listOf(EMAIL, PHONE).map { PseudonymProbe(subject, context, it, "missing-vault-$it") }
        book.drop(former)
        book.push()
        probes.forEach { it.succeeds("früherer VAULT-Schlüssel fehlt, aktiver Siegelschlüssel vorhanden") }
    }

    private const val MINIMUM_BITS = 128
    private const val BELOW_MINIMUM_BITS = 127
}
