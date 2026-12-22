package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.ExemptionState
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import java.util.HexFormat

/**
 * Was die Prüfung vergleicht (SPEC-364 Nr. 5): die Kennungen des gelesenen Objekts und des Auftragspaars und den
 * Abgleichswert, beim Anlegen den der Zielvorgabe. Ohne Kennung ist die Kennung jeder Ausnehmung verneint.
 */
internal data class ExemptionSubject(
    val externalIds: Set<String>,
    val matchValue: TypedValue?,
    val matchValueUndetermined: Boolean = false,
)

/** Der eine Ausgang der Ausnehmungsprüfung (SPEC-364 Nr. 5 a) bis c)). */
internal sealed interface ExemptionOutcome {
    /** Trifft über die Kennung. */
    data object Account : ExemptionOutcome

    /** Trifft allein über den Abgleichswert. */
    data object MatchValue : ExemptionOutcome

    data object None : ExemptionOutcome

    data class Unresolved(val failure: ConnectorFailure) : ExemptionOutcome
}

/** [accountDenied]: Die Kennung ist für jede geltende Ausnehmung verneint (SPEC-365 Nr. 2 f) (2)). */
internal data class ExemptionVerdict(val outcome: ExemptionOutcome, val accountDenied: Boolean) {
    /**
     * Der Fehler, mit dem alles außer den Entzügen unterbleibt; `null`, wenn jedes Schreiben regulär ist (SPEC-365
     * Nr. 2 g)).
     */
    val failure: ConnectorFailure?
        get() = when (outcome) {
            ExemptionOutcome.None -> null
            ExemptionOutcome.Account, ExemptionOutcome.MatchValue -> EXEMPTED
            is ExemptionOutcome.Unresolved -> outcome.failure
        }

    /** Entzüge an einem Objekt, das zur Kennung des Paars gehört, sind zulässig (SPEC-365 Nr. 2 f) und g)). */
    val allowsRevocations: Boolean get() = accountDenied && outcome != ExemptionOutcome.Account

    /**
     * Der Fehler ohne jedes Schreiben an einem Objekt, das zur Kennung des Paars gehört; `null`, wenn Entzüge zulässig
     * sind. Eine nicht vergleichbare Kennung geht einem Treffer des Abgleichswerts vor.
     */
    val managedFailure: ConnectorFailure?
        get() = when {
            outcome == ExemptionOutcome.Account -> EXEMPTED
            !accountDenied -> KEY_UNAVAILABLE
            else -> null
        }

    companion object {
        val EXEMPTED = ConnectorFailure(ErrorClass.PERMANENT, OrderStateMachine.SCOPE_VIOLATION)
        val KEY_UNAVAILABLE = ConnectorFailure(ErrorClass.RETRYABLE, "PRINCIPAL_KEY_UNAVAILABLE")
        val UNAFFECTED = ExemptionVerdict(ExemptionOutcome.None, accountDenied = true)
    }
}

/** Lesen des Fachspeichers der Ausnehmungen für den Schreibpfad. */
internal class AccountExemptionReads(private val records: RecordStore) {
    /** Die geltenden Ausnehmungen eines Ziels; es gilt allein `ACTIVE` (SPEC-364 Nr. 6). */
    fun active(tx: Transaction, tenantId: TenantId, targetId: String): List<AccountExemption> {
        val found = mutableListOf<AccountExemption>()
        var after: RecordCursor? = null
        do {
            val page = records.find(tx, tenantId, RecordAccountExemptions.TABLE,
                RecordQuery(TARGET_INDEX, listOf(TypedValue.Text(targetId)), after = after, limit = PAGE_SIZE))
            page.records.map(AccountExemption::read).filterTo(found) { it.state == ExemptionState.ACTIVE }
            after = page.next
        } while (after != null)
        return found
    }

    private companion object {
        const val TARGET_INDEX = "iam_account_exemption_account_mac"
        const val PAGE_SIZE = 500
    }
}

/** Liest die geltenden Ausnehmungen in eigener Transaktion und prüft außerhalb jeder Transaktion. */
internal class ExemptionGuard(private val unitOfWork: UnitOfWork, records: RecordStore, keys: LookupKeyProvider?) {
    private val stored = AccountExemptionReads(records)
    private val check = AccountExemptionCheck(keys)

    fun verdict(
        order: ProvisioningOrder, subject: ExemptionSubject, matchKey: (TypedValue?) -> MatchKeyResult,
    ): ExemptionVerdict {
        val active = unitOfWork.execute(TransactionScope.Tenant(order.tenantId)) { tx ->
            stored.active(tx, order.tenantId, order.targetId)
        }
        return check.verdict(order.tenantId, order.targetId, active, subject, matchKey)
    }

    companion object {
        /** Die Abbildung des Ziels führt den Quelltyp des Auftrags nicht. */
        val NO_MAPPING = MatchKeyResult.Unavailable(
            ConnectorFailure(ErrorClass.PERMANENT, OrderStateMachine.MAPPING_VIOLATION))
    }
}

/**
 * Ausnehmungsprüfung eines Zielobjekts (SPEC-364 Nr. 5) über die geltenden Ausnehmungen eines Mandanten und Ziels. Die
 * Kennung vergleicht sie ohne Vergleichsform und ohne Schlüssel, wo die Ausnehmung eine `externalId` führt; den
 * Abgleichswert allein bei gleicher Vergleichskennung. Die Vergleichsform holt sie höchstens einmal und nur, wenn eine
 * Ausnehmung einen Suchwert des Abgleichswerts führt. Ohne [keys] und bei jedem Fehler der Schlüsselverwahrung ist der
 * Vergleich nicht ausführbar, nie verneint.
 */
internal class AccountExemptionCheck(private val keys: LookupKeyProvider?) {
    fun verdict(
        tenantId: TenantId,
        targetId: String,
        exemptions: List<AccountExemption>,
        subject: ExemptionSubject,
        matchKey: (TypedValue?) -> MatchKeyResult,
    ): ExemptionVerdict {
        if (exemptions.isEmpty()) return ExemptionVerdict.UNAFFECTED
        val macs = SearchValues(tenantId, targetId)
        val accounts = exemptions.map { account(it, subject, macs) }
        val denied = accounts.all { it == Match.NO }
        if (accounts.any { it == Match.YES }) return ExemptionVerdict(ExemptionOutcome.Account, accountDenied = false)
        val form by lazy { matchKey(subject.matchValue.takeUnless { subject.matchValueUndetermined }) }
        val values = exemptions.filter { it.matchMac != null }.map { value(it, subject, form, macs) }
        if (values.any { it.match == Match.YES }) return ExemptionVerdict(ExemptionOutcome.MatchValue, denied)
        val causes = values.flatMap { it.causes } +
            listOfNotNull(Cause.KEY.takeUnless { denied }?.to(ExemptionVerdict.KEY_UNAVAILABLE))
        val failure = causes.minWithOrNull(PRECEDENCE)?.second
            ?: return ExemptionVerdict(ExemptionOutcome.None, accountDenied = true)
        return ExemptionVerdict(ExemptionOutcome.Unresolved(failure), denied)
    }

    private fun account(exemption: AccountExemption, subject: ExemptionSubject, macs: SearchValues): Match {
        val ids = subject.externalIds
        if (ids.isEmpty()) return Match.NO
        exemption.externalId?.let { return if (it in ids) Match.YES else Match.NO }
        val searched = ids.map { macs.of(exemption.keyId, "ID", TypedValue.Text(it)) }
        return when {
            exemption.accountMac in searched -> Match.YES
            null in searched -> Match.OPEN
            else -> Match.NO
        }
    }

    private class Value(val match: Match, val causes: List<Pair<Cause, ConnectorFailure>> = emptyList())

    /** Der Vergleich des Abgleichswerts mit jeder Ursache, die ihn offen lässt. */
    private fun value(
        exemption: AccountExemption, subject: ExemptionSubject, form: MatchKeyResult, macs: SearchValues,
    ): Value {
        val unknownOrigin = Cause.COMPARISON to permanent("OPERATION_UNSUPPORTED")
        return when (form) {
            is MatchKeyResult.Unavailable -> Value(Match.OPEN,
                listOfNotNull(Cause.FORM to normalized(form.failure),
                    unknownOrigin.takeIf { exemption.matchComparisonId == null }))
            is MatchKeyResult.Known -> when {
                exemption.matchComparisonId != form.comparisonId -> Value(Match.OPEN, listOf(unknownOrigin))
                subject.matchValueUndetermined ->
                    Value(Match.OPEN, listOf(Cause.VALUE to permanent(OrderStateMachine.MATCH_VALUE_UNDETERMINED)))
                else -> searched(exemption, form.value, macs)
            }
        }
    }

    private fun searched(exemption: AccountExemption, value: TypedValue?, macs: SearchValues): Value {
        if (value == null) return Value(Match.NO)
        return when (macs.of(exemption.keyId, "MATCH", value)) {
            null -> Value(Match.OPEN, listOf(Cause.KEY to ExemptionVerdict.KEY_UNAVAILABLE))
            exemption.matchMac -> Value(Match.YES)
            else -> Value(Match.NO)
        }
    }

    /** Suchwerte nach SPEC-364 Nr. 5, je Schlüssel und Wert einmal gerechnet; `null` ohne prüfbaren Schlüssel. */
    private inner class SearchValues(private val tenantId: TenantId, private val targetId: String) {
        private val readable: Set<String> by lazy {
            try {
                keys?.readableKeyIds(tenantId, LookupPurpose.ACCOUNT_EXEMPTION)?.toSet().orEmpty()
            } catch (_: Exception) {
                emptySet()
            }
        }
        private val computed = mutableMapOf<Triple<String, String, TypedValue>, String?>()

        fun of(keyId: String, kind: String, value: TypedValue): String? =
            computed.getOrPut(Triple(keyId, kind, value)) { mac(keyId, kind, value) }

        private fun mac(keyId: String, kind: String, value: TypedValue): String? {
            if (keyId !in readable) return null
            val input = CanonicalJson.bytes(listOf(DOMAIN, tenantId.value, targetId, kind, scalar(value)))
            return try {
                keys?.mac(tenantId, keyId, input)?.takeIf { it.size == MAC_BYTES }?.let(HexFormat.of()::formatHex)
            } catch (_: Exception) {
                null
            }
        }
    }

    private enum class Match { YES, NO, OPEN }

    /** Die Ursachen in der Reihenfolge ihres Vorrangs unter gleich dauerhaften (SPEC-364 Nr. 5 c)). */
    private enum class Cause { FORM, COMPARISON, VALUE, KEY }

    private companion object {
        const val DOMAIN = "account-exemption"
        const val MAC_BYTES = 32
        val PRECEDENCE = compareBy<Pair<Cause, ConnectorFailure>>(
            { it.second.errorClass != ErrorClass.PERMANENT }, { it.first },
        )

        fun permanent(reasonCode: String) = ConnectorFailure(ErrorClass.PERMANENT, reasonCode)

        /** Eine Vergleichsform fehlt dauerhaft oder vorübergehend; eine dritte Klasse kennt SPEC-450 Nr. 1 nicht. */
        fun normalized(failure: ConnectorFailure): ConnectorFailure =
            if (failure.errorClass == ErrorClass.PERMANENT) failure else failure.copy(errorClass = ErrorClass.RETRYABLE)

        fun scalar(value: TypedValue): Any = when (value) {
            is TypedValue.Text -> value.value
            is TypedValue.Bool -> value.value
            is TypedValue.Integer -> value.value
            is UndeterminedValue, is PseudonymizedValue ->
                throw IllegalArgumentException("${value::class.simpleName} ist keine Vergleichsform")
        }
    }
}
