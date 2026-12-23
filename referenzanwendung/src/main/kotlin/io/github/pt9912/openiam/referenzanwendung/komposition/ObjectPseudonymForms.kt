package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.engine.FormedPseudonym
import io.github.pt9912.openiam.blf.engine.ProposedVersionForms
import io.github.pt9912.openiam.blf.engine.PseudonymVersion
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteResult
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteValue

/** Bindet die Formbildung aus `blf-security` an die Objektkomponente. */
internal class ObjectPseudonymForms(private val writes: PseudonymWriteForms) : PseudonymVersionForms {
    override fun form(tx: Transaction, version: PseudonymVersion): Map<String, FormedPseudonym> = formed(
        writes.formsForVersion(tx, version.tenantId, version.typeId, clear(version), version.carriedTokens),
    )

    override fun propose(tx: Transaction, version: PseudonymVersion): ProposedVersionForms {
        val proposed = writes.propose(tx, version.tenantId, version.typeId, clear(version), version.carriedTokens)
        return object : ProposedVersionForms {
            override val formed = formed(proposed.values)

            override fun record(tx: Transaction) = writes.record(tx, proposed)
        }
    }

    private fun clear(version: PseudonymVersion) =
        version.set.mapValues { (_, value) -> PseudonymWriteValue(value.mode, value.clear) }

    private fun formed(results: Map<String, PseudonymWriteResult>) =
        results.mapValues { (_, form) -> FormedPseudonym(form.value, form.equalityForms) }
}
