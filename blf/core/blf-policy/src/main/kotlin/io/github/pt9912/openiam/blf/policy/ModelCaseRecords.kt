package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.RecordLinks
import io.github.pt9912.openiam.blf.api.Reviewer
import java.util.UUID

/**
 * Kennungen der Ausgangslage, auf die `links` eines Datensatzes verweisen (SPEC-384 Nr. 4 b) und d)); jede Menge ist
 * `null`, wenn eine ihrer Kennungen keinen Wert hat, und der Verweis, der sie liest, entfällt (SPEC-387 Nr. 9 b) (4)).
 * [targets] sind die `objectId` jedes Objekts und die `identityId` jeder Identität.
 */
internal class RecordReferences(val identities: Set<UUID>?, val roles: Set<UUID>?, val targets: Set<UUID>?)

/**
 * Ein Eintrag von `records` der Ausgangslage (SPEC-384 Nr. 4 b), d) und e) (5)): `recordKind` nach SPEC-383 Nr. 2,
 * `recordId` als Kennung, `fields` und `links` allein mit den Feldern der Art; ein anderes Feld ist ein Verstoß an
 * sich. Bei `ACCESS_REQUEST` ist `requestedRole` neben `requestedTarget`, `offerId` oder `relationTypeId` ein Verstoß
 * an `links.requestedRole`. Ein Verweis in `links` nennt eine geführte Identität, Rolle bzw. ein geführtes Objekt
 * oder eine geführte Identität, und `reviewers` nennt keine `identityId` zweimal.
 *
 * Ein Wert in `fields` steht in der Textform seines Typs nach [RecordFields] (SPEC-384 Nr. 4 a), SPEC-383 Nr. 2 a));
 * sonst ist er ein Verstoß an seinem Feld.
 */
internal class ModelCaseRecords(private val refs: RecordReferences) {
    /** Kennung (ohne Wert `null`) und Felder mit Verweisen des Eintrags (mit einem Verstoß darin `null`). */
    fun entry(entry: ModelField): Pair<Pair<RecordKind, UUID>?, CaseRecord?> {
        entry.only("recordKind", "recordId", "fields", "links")
        val kind = entry.field("recordKind", ::recordKind)
        val id = entry.field("recordId", ::caseUuid)
        val fieldsField = entry.optional("fields")
        val linksField = entry.optional("links")
        val fields = fieldsField?.let { named(it, FIELDS, kind) }
        val values = fields?.let { named -> kind?.let { values(named, it) } }
        val links = linksField?.let { named(it, LINKS, kind) }
        val read = links?.let { readLinks(it) }
        if (kind == RecordKind.ACCESS_REQUEST && links != null && (fieldsField == null || fields != null)) {
            checkRequested(links, fields)
        }
        val key = if (kind != null && id != null) kind to id else null
        val value = if (entry.violations.clean(entry.path)) {
            CaseRecord(values.orEmpty(), read ?: RecordLinks())
        } else null
        return key to value
    }

    /** Felder eines Objekts in `fields` bzw. `links`: [standing] jedes, [valued] jedes ohne Verstoß. */
    private class Named(val children: Map<String, ModelField>, val standing: Set<String>, val valued: () -> Set<String>)

    /** Ein Feld, das [allowed] für keine Art bzw. ohne Wert von [kind] nicht für sie nennt, ist ein Verstoß. */
    private fun named(field: ModelField, allowed: Map<RecordKind, Set<String>>, kind: RecordKind?): Named? {
        val violations = field.violations
        val children = violations.attempt { field.children() } ?: return null
        for ((name, child) in children) {
            val known = allowed.values.any { name in it }
            if (!known || kind != null && name !in allowed.getValue(kind)) violations.add(REJECTED, child.path)
        }
        return Named(children, children.keys) { children.filterValues { violations.clean(it.path) }.keys }
    }

    /** Textformen der Felder der Art [kind]; ein Wert außerhalb seiner Textform ist ein Verstoß an ihm. */
    private fun values(fields: Named, kind: RecordKind): Map<String, String> =
        fields.children.filterKeys { it in RecordFields.names.getValue(kind) }.mapNotNull { (name, field) ->
            field.checked {
                it.text().also { text ->
                    if (!RecordFields.accepts(kind, name, text)) malformed(it.path, "Wert außerhalb der Textform")
                }
            }?.let { name to it }
        }.toMap()

    private fun readLinks(links: Named): RecordLinks {
        val children = links.children
        val beneficiary = children["beneficiary"]?.checked { reference(it, refs.identities) }
        val role = children["requestedRole"]?.checked { reference(it, refs.roles) }
        val target = children["requestedTarget"]?.checked { reference(it, refs.targets) }
        val reviewers = children["reviewers"]?.checked(::reviewers)
        return RecordLinks(beneficiary?.toString(), role?.toString(), target?.toString(), reviewers.orEmpty())
    }

    /** Prüfende; ein zweiter Eintrag mit derselben `identityId` ist ein Verstoß an ihm (SPEC-384 Nr. 4 e) (5)). */
    private fun reviewers(list: ModelField): List<Reviewer> {
        val seen = mutableSetOf<UUID>()
        return list.list().mapNotNull { item ->
            item.checked { reviewer ->
                reviewer.only("identityId", "dormant")
                val id = reviewer.field("identityId") { reference(it, refs.identities) }
                val dormant = reviewer.held("dormant") { it.boolean() }
                if (id != null && !seen.add(id)) reviewer.violations.add(REJECTED, reviewer.path)
                if (id != null && dormant != null) Reviewer(id.toString(), dormant.value ?: false) else null
            }
        }
    }

    /**
     * `requestedRole` neben `requestedTarget`, `offerId` oder `relationTypeId` (SPEC-384 Nr. 4 b)); die Prüfung liest
     * diese drei und entfällt, wenn eines von ihnen steht, aber keinen Wert hat (SPEC-387 Nr. 9 b) (4)).
     */
    private fun checkRequested(links: Named, fields: Named?) {
        val role = links.children["requestedRole"] ?: return
        val partners = listOf(links to "requestedTarget", fields to "offerId", fields to "relationTypeId")
            .filter { (named, name) -> named != null && name in named.standing }
        if (partners.any { (named, name) -> name !in checkNotNull(named).valued() }) return
        if (partners.isNotEmpty()) role.violations.add(REJECTED, role.path)
    }

    /** Kennung, die auf einen Eintrag von [known] verweist; ohne Wert von [known] entfällt der Verweis. */
    private fun reference(field: ModelField, known: Set<UUID>?): UUID = caseUuid(field).also {
        if (known != null && it !in known) malformed(field.path, "Verweis auf nicht geführten Eintrag")
    }

    private companion object {
        /** Felder in `fields` je Art (SPEC-383 Nr. 2). */
        val FIELDS = RecordFields.names

        /** Felder in `links` je Art (SPEC-383 Nr. 2, SPEC-384 Nr. 4 b)). */
        val LINKS = mapOf(
            RecordKind.ASSIGNMENT to setOf("beneficiary", "requestedRole"),
            RecordKind.ACCESS_REQUEST to setOf("beneficiary", "requestedRole", "requestedTarget"),
            RecordKind.CAMPAIGN to setOf("reviewers"),
        )
    }
}

/** Datensatz eines Prüffalls: [fields] in der Textform ihres Typs und seine Verweise (SPEC-384 Nr. 4 b)). */
internal data class CaseRecord(val fields: Map<String, String>, val links: RecordLinks)
