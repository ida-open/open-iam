package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.KeyPurpose.MAC
import io.github.pt9912.openiam.blf.api.KeyPurpose.VAULT
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.PseudonymModel.ALIAS
import io.github.pt9912.openiam.blf.testing.PseudonymModel.EMAIL
import io.github.pt9912.openiam.blf.testing.PseudonymModel.LINK
import io.github.pt9912.openiam.blf.testing.PseudonymModel.PERSON
import io.github.pt9912.openiam.blf.testing.PseudonymModel.PHONE
import io.github.pt9912.openiam.blf.testing.PseudonymOperation.VAULT_ADD_REF
import io.github.pt9912.openiam.blf.testing.PseudonymOperation.VAULT_FIND
import io.github.pt9912.openiam.blf.testing.PseudonymOperation.VAULT_INSERT
import java.util.UUID

/** Ausfall, Siegelzeile, erneuter Versuch bei einem doppelten Suchschlüssel und gespeicherter MAC am Objekt-Port. */
internal object ObjectPseudonymFailureScenarios {
    private const val PRODUCT = "ohne Produktbeleg für persistierten Tresor, Ereignis, Audit und Log (PSEUDO-E2E-011)"
    private const val GUARDED = "$PRODUCT, ohne Abweisung durch einen `MutationGuard`"
    private const val SEALING = "$PRODUCT, ohne produktive Zeilensperren oder Zählung der Siegelungen"
    private const val CONFLICT = "$PRODUCT, ohne produktive Konkurrenz und Kollision der zufälligen Tokenkennung"
    private const val PROVIDER_DETAIL = "fixture-internal-provider-detail-6200"
    private const val VAULT_DETAIL = "fixture-internal-vault-detail-6210"

    val cases: List<ContractCase<ObjectPortsSubject>> = listOf(
        ContractCase("OCP-SC-20", ::providerFailureCoverage, ::providerFailure),
        ContractCase("OCP-SC-21", ::vaultFailureCoverage, ::vaultFailure),
        ContractCase("OCP-SC-22", ::sealRowCoverage, ::usesTheSealRow),
        ContractCase("OCP-SC-23", SEALING, ::usesVaultForKnownClearText),
        ContractCase("OCP-SC-24", ::rollbackCoverage, ::consumesTheSealOnRollback),
        ContractCase("OCP-SC-25", ::duplicateLookupCoverage, ::retriesOneDuplicateLookup),
        ContractCase("OCP-SC-26", "$PRODUCT, ohne erneute Berechtigungsprüfung nach SPEC-443 Nr. 4", ::replaysWithOldMac),
    )

    private fun providerFailureCoverage(subject: ObjectPortsSubject) =
        subject.faultCoverage(GUARDED, "Ausfall des MAC-Aufrufs und beobachtete Wächter")

    private fun vaultFailureCoverage(subject: ObjectPortsSubject) =
        subject.faultCoverage(GUARDED, "Ausfall von find, insert und addRef des Tresors und beobachtete Wächter")

    private fun sealRowCoverage(subject: ObjectPortsSubject): String =
        if (subject.fixture is ObjectPseudonymFixture) SEALING
        else "$SEALING, ohne Beobachtung von PseudonymVault.find (Fixture ohne Tresorbeobachtung)"

    private fun rollbackCoverage(subject: ObjectPortsSubject) =
        subject.faultCoverage(SEALING, "nach dem Siegeln abbrechende Einfügung")

    private fun duplicateLookupCoverage(subject: ObjectPortsSubject) =
        subject.faultCoverage(CONFLICT, "doppelte Suchschlüssel beim Einfügen")

    private fun ObjectPortsSubject.faultCoverage(remark: String, missing: String): String =
        if (fixture is ObjectPseudonymFixture) remark else "$remark, ohne $missing (Fixture ohne Ausfallsteuerung)"

    private fun providerFailure(subject: ObjectPortsSubject) {
        val setup = subject.fixture as? ObjectPseudonymFixture ?: return
        val context = subject.declarePseudonymModel()
        val probe = PseudonymProbe(subject, context, EMAIL, "provider")
        setup.failPseudonymization(A, PseudonymOperation.MAC, attempts = 2, message = PROVIDER_DETAIL)
        probe.refuses("Fehler des MAC-Aufrufs bei verwendbarem MAC", adapterMessage = PROVIDER_DETAIL)
        probe.succeeds("Provider wieder erreichbar")
        val guards = ObjectPseudonymGuardProbe(subject, setup, context, EMAIL)
        guards.endsBeforeGuards(PseudonymOperation.MAC, PROVIDER_DETAIL)
        guards.seesForms()
    }

    private fun vaultFailure(subject: ObjectPortsSubject) {
        val setup = subject.fixture as? ObjectPseudonymFixture ?: return
        val context = subject.declarePseudonymModel()
        for (operation in listOf(VAULT_FIND, VAULT_INSERT)) {
            val probe = PseudonymProbe(subject, context, PHONE, operation.name)
            setup.failPseudonymization(A, operation, attempts = 2, message = VAULT_DETAIL)
            probe.refuses("Fehler von $operation bei gültiger Siegelzeile", adapterMessage = VAULT_DETAIL)
            probe.succeeds("$operation wieder erreichbar")
        }
        val guards = ObjectPseudonymGuardProbe(subject, setup, context, PHONE)
        guards.endsBeforeGuards(VAULT_FIND, VAULT_DETAIL)
        guards.seesForms()
        retainsWhenVaultIsAvailable(subject, context, setup)
    }

    private fun retainsWhenVaultIsAvailable(
        subject: ObjectPortsSubject,
        context: SecurityContext,
        setup: ObjectPseudonymFixture,
    ) = with(subject) {
        val book = KeyBook(subject)
        val person = TokenCreation(subject, context, "carried-vault-failure").succeeds()
        val before = queries.get(context, PERSON, person)
        val target = createPerson(context, "target")
        val update = ObjectUpdate(
            commandId(), PERSON, person, before.version, mapOf(ALIAS to text("updated")),
            addRelations = listOf(RelationAddition(LINK, target)),
        )
        book.deactivate(VAULT)
        book.push()
        setup.failPseudonymization(A, VAULT_ADD_REF, attempts = 1, message = VAULT_DETAIL)
        expectUnavailable("addRef ohne erneuten Klartext", listOf("carried-vault-failure", VAULT_DETAIL)) {
            commands.update(context, update)
        }
        oracle(queries.get(context, PERSON, person) == before && relationsTo(context, target, LINK).isEmpty()) {
            "der Fehler bei addRef ändert das Objekt oder legt eine Relation an"
        }
        commands.update(context, update)
        val after = queries.get(context, PERSON, person)
        oracle(after.version == before.version + 1 && after.properties[PHONE] == before.properties[PHONE]) {
            "die Fortführung nach Wiederherstellung behält den Token nicht in der nächsten Version"
        }
        oracle(relationsTo(context, target, LINK).map { it.sourceId } == listOf(person)) {
            "die Fortführung nach Wiederherstellung legt nicht genau eine Relation an"
        }
    }

    private fun usesTheSealRow(subject: ObjectPortsSubject) = with(subject) {
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        val knownClear = "known-seal-row"
        val known = token(context, TokenCreation(subject, context, knownClear).succeeds())
        book.activate(book.introduce(VAULT))
        book.push()
        val fresh = TokenCreation(subject, context, "new-seal-row")
        val reuse = TokenCreation(subject, context, knownClear)
        refusesBeforeVaultFind(fresh, "aktiver VAULT vor Abgleich")
        refusesBeforeVaultFind(reuse, "bekannter Klartext vor Abgleich")
        book.push(record = true)
        fixture.limitSeals(A, 0)
        reuse.refuses("alter Token muss unter dem neuen Zeilenschlüssel gesiegelt werden")
        fixture.limitSeals(A, 2)
        val observer = fixture as? ObjectPseudonymFixture
        val beforeFind = observer?.vaultFindCalls(A) ?: 0
        oracle(token(context, reuse.succeeds()) == known) { "die Neusiegelung ändert den Token" }
        observer?.let {
            oracle(it.vaultFindCalls(A) > beforeFind) { "die Wiederverwendung sucht nach Abgleich nicht im Tresor" }
        }
        fresh.succeeds()
        val retired = book.activeId(VAULT)
        book.alter(retired) { it.copy(retiredAt = it.validFrom.plusSeconds(1)) }
        book.push(record = true)
        book.alter(retired) { it.copy(retiredAt = null) }
        book.push()
        fixture.limitSeals(A, 1)
        refusesBeforeVaultFind(TokenCreation(subject, context, "ended-seal-row"), "Zeilenschlüssel erfasst ruhend")
    }

    private fun ObjectPortsSubject.refusesBeforeVaultFind(creation: TokenCreation, what: String) {
        val observer = fixture as? ObjectPseudonymFixture
        val before = observer?.vaultFindCalls(A)
        creation.refuses(what)
        oracle(observer?.vaultFindCalls(A) == before) { "die abgewiesene Anfrage ($what) sucht im Tresor" }
    }

    private fun usesVaultForKnownClearText(subject: ObjectPortsSubject) = with(subject) {
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        val plain = "known-without-vault"
        val person = TokenCreation(subject, context, plain).succeeds()
        val known = token(context, person)
        val reuse = TokenCreation(subject, context, plain)
        val vaultKey = book.activeId(VAULT)
        book.deactivate(VAULT)
        book.push()
        reuse.refuses("bekannter Klartext ohne aktiven VAULT bei gültigem MAC")
        val before = queries.get(context, PERSON, person)
        val stable = commands.update(
            context, ObjectUpdate(
                commandId(), PERSON, person, before.version, mapOf(EMAIL to text("valid-mac-without-vault")),
            ),
        )
        val carried = queries.get(context, PERSON, person)
        val email = carried.properties[EMAIL]
        oracle(stable.version == before.version + 1 && email is PseudonymizedValue && email.form.startsWith("D1.")) {
            "der deterministische Wert ohne aktiven VAULT wird nicht neu gebildet"
        }
        oracle(carried.properties[PHONE] == known) { "die Fortführung ohne Klartext ändert den Token" }
        book.activate(vaultKey)
        book.push()
        oracle(token(context, reuse.succeeds()) == known) { "der erneut genannte Klartext erhält einen anderen Token" }
    }

    private fun consumesTheSealOnRollback(subject: ObjectPortsSubject): Unit = with(subject) {
        val setup = fixture as? ObjectPseudonymFixture ?: return
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        val creation = TokenCreation(subject, context, "seal-used-in-abort")
        fixture.limitSeals(A, 1)
        setup.failPseudonymization(A, VAULT_INSERT, attempts = 1, message = VAULT_DETAIL)
        creation.refuses("erste Einfügung nach erfolgreichem Seal")
        creation.refuses("derselbe Klartext am verbrauchten Seal-Budget")
        TokenCreation(subject, context, "other-after-abort").refuses("anderer Klartext am verbrauchten Seal-Budget")
        book.activate(book.introduce(VAULT))
        book.push()
        creation.succeeds()
    }

    private fun retriesOneDuplicateLookup(subject: ObjectPortsSubject): Unit = with(subject) {
        val setup = fixture as? ObjectPseudonymFixture ?: return
        val context = declarePseudonymModel()
        fixture.recordKeys(A)
        val winner = setup.conflictOnLookup(A, attempts = 1, winner = true)
        oracle(winner != null) { "der Aufbau meldet keinen konkurrierenden Token" }
        val fromRetry = TokenCreation(subject, context, "parallel-lookup").succeeds()
        oracle(token(context, fromRetry) == winner) { "der erneute Versuch übernimmt den konkurrierenden Token nicht" }
        val rejected = TokenCreation(subject, context, "two-lookup-conflicts")
        setup.conflictOnLookup(A, attempts = 2, winner = false)
        rejected.refuses("zwei doppelte Suchschlüssel")
        rejected.succeeds()
    }

    private fun replaysWithOldMac(subject: ObjectPortsSubject) = with(subject) {
        val context = declarePseudonymModel()
        val book = KeyBook(subject)
        val old = book.activeId(MAC)
        val plain = "command-compared-with-old-mac"
        val person = createPerson(context, "before")
        val target = createPerson(context, "target")
        val before = queries.get(context, PERSON, person)
        val command = ObjectUpdate(
            commandId(), PERSON, person, before.version, mapOf(EMAIL to text(plain)),
            addRelations = listOf(RelationAddition(LINK, target)),
        )
        val result = commands.update(context, command)
        val applied = queries.get(context, PERSON, person)
        val links = relationsTo(context, target, LINK)
        oracle(links.map { it.sourceId } == listOf(person)) { "die ursprüngliche Änderung legt keine Relation an" }
        book.alter(old) { it.copy(retiredAt = it.validFrom.plusSeconds(1)) }
        book.replaceActive(MAC)
        oracle(commands.update(context, command) == result) { "Replay unter lesbarem altem MAC ändert das Ergebnis" }
        val other = command.copy(properties = mapOf(EMAIL to text("other-command-content")))
        val conflict = runCatching { commands.update(context, other) }.exceptionOrNull()
        oracle(conflict is BlfException && conflict.code == ErrorCode.COMMAND_ID_CONFLICT) {
            "anderer Inhalt bei lesbarem altem MAC führt nicht zu COMMAND_ID_CONFLICT"
        }
        book.alter(old) { it.copy(destroyedAt = it.validFrom.plusSeconds(2)) }
        book.push(record = true)
        for (replay in listOf(command, other)) {
            expectUnavailable("Replay mit vernichtetem MAC der Aufzeichnung", listOf(plain, "other-command-content")) {
                commands.update(context, replay)
            }
        }
        oracle(queries.get(context, PERSON, person) == applied && relationsTo(context, target, LINK) == links) {
            "ein Replay ändert das Objekt oder die Beziehung"
        }
        val fresh = other.copy(commandId = commandId(), expectedVersion = applied.version, addRelations = emptyList())
        val changed = commands.update(context, fresh)
        oracle(changed.version == applied.version + 1) { "der neue Befehl nutzt den aktiven MAC nicht" }
    }
}

private fun ObjectPortsSubject.createPerson(context: SecurityContext, alias: String): UUID =
    commands.create(context, ObjectCreation(commandId(), PERSON, mapOf(ALIAS to text(alias)))).objectId

private fun ObjectPortsSubject.token(context: SecurityContext, person: UUID): PseudonymizedValue {
    val value = queries.get(context, PERSON, person).properties[PHONE]
    oracle(value is PseudonymizedValue && value.form.startsWith("T1.")) { "die Anlage trägt keinen Token: $value" }
    return value as PseudonymizedValue
}

/** Eine Anlage mit TOKENIZED-Klartext und Relation, deren Wirkung über die beiden Objekt-Ports lesbar ist. */
private class TokenCreation(
    private val subject: ObjectPortsSubject,
    private val context: SecurityContext,
    private val clear: String,
) {
    private val target = subject.createPerson(context, "token-target")
    private val command = ObjectCreation(
        subject.commandId(), PERSON, mapOf(PHONE to text(clear)), relations = listOf(RelationAddition(LINK, target)),
    )

    fun refuses(what: String) = with(subject) {
        val before = listAll(context, PERSON)
        val links = relationsTo(context, target, LINK)
        expectUnavailable("Anlage ($what)", listOf(clear)) { commands.create(context, command) }
        oracle(listAll(context, PERSON) == before && relationsTo(context, target, LINK) == links) {
            "die Anlage ($what) verändert den Objekt- oder Relationsstand"
        }
    }

    fun succeeds(): UUID = with(subject) {
        val before = listAll(context, PERSON).size
        val id = commands.create(context, command).objectId
        oracle(listAll(context, PERSON).size == before + 1 && relationsTo(context, target, LINK).map { it.sourceId } ==
            listOf(id)) { "die Anlage erzeugt nicht genau ein Objekt und eine Relation" }
        oracle(!token(context, id).form.contains(clear)) { "der Token enthält den Klartext" }
        id
    }
}
