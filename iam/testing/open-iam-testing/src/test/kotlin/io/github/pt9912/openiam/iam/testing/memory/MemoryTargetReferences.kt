package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Reference
import io.github.pt9912.openiam.iam.api.ReferenceFindings
import io.github.pt9912.openiam.iam.api.ReferenceHolder
import io.github.pt9912.openiam.iam.api.ReferenceOutcome
import io.github.pt9912.openiam.iam.api.ReferenceQuery
import io.github.pt9912.openiam.iam.api.ReferenceResult
import io.github.pt9912.openiam.iam.api.ReferenceSession
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetReferences
import io.github.pt9912.openiam.iam.api.WriteDecision
import io.github.pt9912.openiam.iam.testing.DirectoryEntry
import io.github.pt9912.openiam.iam.testing.DirectoryFixture
import java.security.MessageDigest

/** Eingespielte Verletzung des Vertrags von `TargetReferences`; ohne sie erfüllt das Double ihn. */
enum class ReferenceDefect {
    /** `find` sucht in jeder Basis des Verzeichnisses. */
    FIND_IGNORES_SEARCH_BASE,

    /** `find` wertet `nameAttributes` nicht aus. */
    FIND_SKIPS_NAME_ATTRIBUTES,

    /** `find` wertet `dnAttributes` nicht aus. */
    FIND_SKIPS_DN_ATTRIBUTES,

    /** `find` löst einen Alias auf und nennt den Eintrag, auf den er zeigt. */
    FIND_FOLLOWS_ALIAS,

    /** `find` vergleicht ein DN-Attribut mit `formerDn` zeichengleich, nicht nach der Matching-Rule. */
    FIND_DN_COMPARE_EXACT,

    /** `value` des Halters am `formerDn` ist der Name des Eintrags, nicht der Name, den der Aufruf nennt. */
    HOLDERS_VALUE_IS_ENTRY_DN,

    /** `holders` bleibt leer. */
    HOLDERS_NEVER,

    /** `holders` nennt den Eintrag an `formerDn` nicht. */
    HOLDERS_SKIP_FORMER_DN,

    /** `holders` sucht den Namen in jedem Eintrag, nicht allein unter `accountBaseDns`. */
    HOLDERS_ANYWHERE,

    /** `findingsDigest` ist für jede Anfrage derselbe. */
    DIGEST_CONSTANT,

    /** `findingsDigest` bildet allein die `references`, nicht die `holders`. */
    DIGEST_IGNORES_HOLDERS,

    /** `find` schreibt ins Verzeichnis. */
    FIND_WRITES,

    /** `remove` entfernt alle Werte des Attributs. */
    REMOVE_ALL_VALUES,

    /** `remove` meldet `REMOVED` für einen Wert, den der Eintrag nicht trägt. */
    REMOVE_MISSING_REPORTED_REMOVED,

    /** `remove` entfernt auch den einzigen Wert eines Pflichtattributs. */
    REMOVE_REQUIRED_NOT_KEPT,

    /** `KEPT` ohne `reasonCode`. */
    REMOVE_KEPT_WITHOUT_REASON,

    /** `remove` ruft `lockShared` nicht. */
    REMOVE_NO_LOCK,

    /** `remove` ruft `lockShared` ohne Schlüssel. */
    REMOVE_LOCK_WITHOUT_KEY,

    /** `remove` schreibt, bevor es `lockShared` ruft. */
    REMOVE_LOCKS_AFTER_WRITE,

    /** `remove` schreibt trotz `STOP`. */
    REMOVE_IGNORES_STOP,

    /** `remove` meldet nach `STOP` den Wert als `REMOVED`. */
    STOP_REPORTS_REMOVED,

    /** `remove` meldet nach `STOP` den Wert als `NOT_FOUND`. */
    STOP_REPORTS_NOT_FOUND,

    /** `remove` meldet nach `STOP` `KEPT` mit `failure` der Klasse `PERMANENT`. */
    STOP_KEPT_NOT_RETRYABLE,

    /** `remove` meldet nach `STOP` `KEPT` ohne `reasonCode`. */
    STOP_KEPT_WITHOUT_REASON,

    /** `remove` entfernt den Wert aus jedem Eintrag, der ihn trägt. */
    REMOVE_TOUCHES_OTHER_ENTRIES,

    /** `within` vergleicht das Textende. */
    WITHIN_TEXT_SUFFIX,

    /** `within` vergleicht das Textende der zerlegten und wieder zusammengesetzten Distinguished Names. */
    WITHIN_NORMALIZED_TEXT_SUFFIX,

    /** `within` zerlegt an jedem Komma, auch am maskierten. */
    WITHIN_NAIVE_SPLIT,

    /** `within` schließt den gleichen Distinguished Name aus. */
    WITHIN_PROPER_ONLY,

    /** `within` ist auch wahr, wenn die Basis in `dn` liegt. */
    WITHIN_EITHER_DIRECTION,

    /** `within` vergleicht Attributtypen mit Beachtung der Schreibweise. */
    WITHIN_CASE_SENSITIVE_TYPE,

    /** `within` setzt den Attributtyp als OID mit dem Namen desselben Typs gleich. */
    WITHIN_OID_RESOLVED,

    /** `within` ist für einen Distinguished Name mit OID als Attributtyp falsch, auch bei derselben OID. */
    WITHIN_OID_UNPARSEABLE,

    /** `within` löst die Hex-Maskierung eines Werts nicht auf. */
    WITHIN_NO_UNESCAPE,

    /** `within` ist für einen nicht zerlegbaren Distinguished Name mit gleichem Textende wahr. */
    WITHIN_UNPARSEABLE_TRUE,

    /** `within` wirft bei einem nicht zerlegbaren Distinguished Name. */
    WITHIN_UNPARSEABLE_THROWS,
}

/** Ein Distinguished Name nach RFC 4514 in Teile zerlegt, Blatt zuerst; Typen klein, Werte ohne Maskierung. */
internal object Dn {
    fun parse(text: String, unescape: Boolean = true): List<Pair<String, String>>? {
        val rdns = splitUnescaped(text) ?: return null
        return rdns.map { rdn ->
            val index = rdn.indexOf('=')
            if (index <= 0) return null
            val type = rdn.substring(0, index).trim().lowercase()
            if (!type.matches(Regex("[a-z][a-z0-9-]*|[0-9]+(\\.[0-9]+)*"))) return null
            type to (if (unescape) unescapeValue(rdn.substring(index + 1)) ?: return null else rdn.substring(index + 1))
        }
    }

    private fun splitUnescaped(text: String): List<String>? {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var index = 0
        while (index < text.length) {
            val char = text[index]
            when {
                char == '\\' && index + 1 < text.length -> current.append(char).append(text[++index])
                char == '\\' -> return null
                char == ',' -> { parts += current.toString(); current.clear() }
                else -> current.append(char)
            }
            index++
        }
        parts += current.toString()
        return parts.takeIf { list -> list.none { it.isBlank() } }
    }

    private fun unescapeValue(raw: String): String? {
        val out = StringBuilder()
        var index = 0
        while (index < raw.length) {
            if (raw[index] != '\\') { out.append(raw[index++]); continue }
            val hex = raw.substring(index + 1, minOf(index + 3, raw.length))
            if (hex.length == 2 && hex.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
                out.append(hex.toInt(16).toChar()); index += 3
            } else {
                out.append(raw[index + 1]); index += 2
            }
        }
        return out.toString()
    }

    fun normalized(text: String): String = parse(text)?.joinToString(",") { "${it.first}=${it.second}" } ?: text

    private val caseIgnored = setOf("cn", "ou", "dc")

    /** Der Name nach den Matching-Rules: Werte von `cn`, `ou` und `dc` ohne Beachtung der Schreibweise. */
    fun matchKey(text: String): String = parse(text)?.joinToString(",") { (type, value) ->
        "$type=${if (type in caseIgnored) value.lowercase() else value}"
    } ?: text

    fun hasOidType(text: String): Boolean = parse(text)?.any { it.first[0].isDigit() } ?: false

    private val knownOids = mapOf(
        "2.5.4.3" to "cn",
        "2.5.4.11" to "ou",
        "0.9.2342.19200300.100.1.25" to "dc",
        "0.9.2342.19200300.100.1.1" to "uid",
    )

    fun withOidsResolved(rdns: List<Pair<String, String>>): List<Pair<String, String>> =
        rdns.map { (type, value) -> (knownOids[type] ?: type) to value }
}

/** Verzeichnis im Speicher mit Zähler der schreibenden Aufrufe. */
class MemoryDirectory : DirectoryFixture {
    private var stored = LinkedHashMap<String, DirectoryEntry>()
    private var writes = 0

    @Synchronized
    override fun seed(entries: List<DirectoryEntry>) {
        stored = LinkedHashMap(entries.associateBy { Dn.normalized(it.dn) })
        writes = 0
    }

    @Synchronized
    override fun entries(): List<DirectoryEntry> = stored.values.toList()

    @Synchronized
    override fun writeCalls(): Int = writes

    @Synchronized
    internal fun all(): List<DirectoryEntry> = stored.values.toList()

    @Synchronized
    internal fun find(dn: String): DirectoryEntry? = stored[Dn.normalized(dn)]

    @Synchronized
    internal fun touch() {
        writes++
    }

    /** Ein schreibender Aufruf: ersetzt die Werte des Attributs im Eintrag. */
    @Synchronized
    internal fun modify(dn: String, attribute: String, values: List<String>) {
        val entry = find(dn) ?: return
        writes++
        stored[Dn.normalized(dn)] = entry.copy(attributes = entry.attributes + (attribute to values))
    }
}

/** `TargetReferences` über dem Verzeichnis im Speicher. */
class MemoryTargetReferences(private val directory: MemoryDirectory, private val defect: ReferenceDefect?) :
    TargetReferences {
    override val targetType = "memory-ldap"

    private fun inAny(dn: String, bases: List<String>) = bases.any { correct(dn, it) }

    private fun valuesOf(entry: DirectoryEntry, attribute: String) = entry.attributes[attribute.lowercase()].orEmpty()

    override fun find(access: TargetAccess, query: ReferenceQuery): ReferenceFindings {
        if (defect == ReferenceDefect.FIND_WRITES) directory.touch()
        val searchBases = if (defect == ReferenceDefect.FIND_IGNORES_SEARCH_BASE) {
            directory.all().map { it.dn.substringAfter(',') }
        } else {
            query.searchBaseDns
        }
        val references = directory.all().filter { inAny(it.dn, searchBases) }.mapNotNull(::resolve).flatMap { entry ->
            referencesOf(entry, query)
        }
        val holders = if (defect == ReferenceDefect.HOLDERS_NEVER) emptyList() else holdersOf(query)
        return ReferenceFindings(references, holders, digest(query, references, holders))
    }

    private fun resolve(entry: DirectoryEntry): DirectoryEntry? = when {
        entry.aliasOf == null -> entry
        defect == ReferenceDefect.FIND_FOLLOWS_ALIAS -> directory.find(entry.aliasOf)
        else -> null
    }

    private fun referencesOf(entry: DirectoryEntry, query: ReferenceQuery): List<Reference> {
        val byDn = if (defect == ReferenceDefect.FIND_SKIPS_DN_ATTRIBUTES) emptyList() else query.dnAttributes
        val byName = if (defect == ReferenceDefect.FIND_SKIPS_NAME_ATTRIBUTES) emptyList() else query.nameAttributes
        val former = query.formerDn
        val same: (String) -> Boolean = if (defect == ReferenceDefect.FIND_DN_COMPARE_EXACT) {
            { it == former }
        } else {
            { former != null && Dn.matchKey(it) == Dn.matchKey(former) }
        }
        return byDn.flatMap { attribute ->
            valuesOf(entry, attribute).filter(same).map { Reference(entry.dn, attribute, it) }
        } + byName.flatMap { attribute ->
            valuesOf(entry, attribute).filter { it in query.formerNames }.map { Reference(entry.dn, attribute, it) }
        }
    }

    private fun holdersOf(query: ReferenceQuery): List<ReferenceHolder> {
        val former = query.formerDn?.takeIf { defect != ReferenceDefect.HOLDERS_SKIP_FORMER_DN }
            ?.let { dn -> directory.find(dn)?.takeIf { inAny(it.dn, query.accountBaseDns) } }
            ?.let {
                ReferenceHolder(it.dn, if (defect == ReferenceDefect.HOLDERS_VALUE_IS_ENTRY_DN) it.dn
                    else query.formerDn.orEmpty())
            }
        val attribute = query.accountNameAttribute.orEmpty()
        val named = directory.all().filter {
            defect == ReferenceDefect.HOLDERS_ANYWHERE || inAny(it.dn, query.accountBaseDns)
        }.flatMap { entry ->
            valuesOf(entry, attribute).filter { it in query.formerNames }.map { ReferenceHolder(entry.dn, it) }
        }
        return listOfNotNull(former) + named.filter { it.dn != former?.dn }
    }

    private fun digest(query: ReferenceQuery, references: List<Reference>, holders: List<ReferenceHolder>): String {
        if (defect == ReferenceDefect.DIGEST_CONSTANT) return "0"
        val shown = if (defect == ReferenceDefect.DIGEST_IGNORES_HOLDERS) emptyList() else holders
        val text = "$query|${references.map { it.toString() }.sorted()}|${shown.map { it.toString() }.sorted()}"
        return MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    override fun remove(access: TargetAccess, reference: Reference, session: ReferenceSession): ReferenceResult {
        val entry = directory.find(reference.entryDn)
        val present = entry != null && reference.value in valuesOf(entry, reference.attribute)
        if (!present) {
            val outcome = if (defect == ReferenceDefect.REMOVE_MISSING_REPORTED_REMOVED) {
                ReferenceOutcome.REMOVED
            } else {
                ReferenceOutcome.NOT_FOUND
            }
            return ReferenceResult(outcome)
        }
        val key = Dn.normalized(reference.entryDn)
        val lockedBefore = defect != ReferenceDefect.REMOVE_NO_LOCK &&
            defect != ReferenceDefect.REMOVE_LOCKS_AFTER_WRITE
        val decision = if (lockedBefore) session.lockShared(keys(key)) else WriteDecision.PROCEED
        if (decision == WriteDecision.STOP && defect != ReferenceDefect.REMOVE_IGNORES_STOP) return stopped()
        val values = valuesOf(entry, reference.attribute)
        val required = reference.attribute.lowercase() in entry.required && values.size == 1
        if (required && defect != ReferenceDefect.REMOVE_REQUIRED_NOT_KEPT) {
            val reason = if (defect == ReferenceDefect.REMOVE_KEPT_WITHOUT_REASON) null
                else "LAST_VALUE_OF_REQUIRED_ATTRIBUTE"
            return ReferenceResult(
                ReferenceOutcome.KEPT,
                reason?.let { ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, it) },
            )
        }
        write(entry, reference)
        if (defect == ReferenceDefect.REMOVE_LOCKS_AFTER_WRITE) session.lockShared(keys(key))
        return ReferenceResult(ReferenceOutcome.REMOVED)
    }

    private fun stopped(): ReferenceResult = when (defect) {
        ReferenceDefect.STOP_REPORTS_REMOVED -> ReferenceResult(ReferenceOutcome.REMOVED)
        ReferenceDefect.STOP_REPORTS_NOT_FOUND -> ReferenceResult(ReferenceOutcome.NOT_FOUND)
        ReferenceDefect.STOP_KEPT_NOT_RETRYABLE ->
            ReferenceResult(
                ReferenceOutcome.KEPT,
                ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "LOCK_STOPPED"),
            )
        ReferenceDefect.STOP_KEPT_WITHOUT_REASON ->
            ReferenceResult(ReferenceOutcome.KEPT, ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE))
        else -> ReferenceResult(ReferenceOutcome.KEPT, ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE,
            "LOCK_STOPPED"))
    }

    private fun keys(key: String) = if (defect == ReferenceDefect.REMOVE_LOCK_WITHOUT_KEY) emptyList() else listOf(key)

    private fun write(entry: DirectoryEntry, reference: Reference) {
        val attribute = reference.attribute.lowercase()
        val remaining = when (defect) {
            ReferenceDefect.REMOVE_ALL_VALUES -> emptyList()
            else -> valuesOf(entry, attribute) - reference.value
        }
        directory.modify(entry.dn, attribute, remaining)
        if (defect == ReferenceDefect.REMOVE_TOUCHES_OTHER_ENTRIES) {
            directory.all().filter { it.dn != entry.dn && reference.value in valuesOf(it, attribute) }
                .forEach { directory.modify(it.dn, attribute, valuesOf(it, attribute) - reference.value) }
        }
    }

    private val withinVariants: Map<ReferenceDefect, (String, String) -> Boolean> = mapOf(
        ReferenceDefect.WITHIN_TEXT_SUFFIX to { dn, base -> dn.endsWith(base) },
        ReferenceDefect.WITHIN_NORMALIZED_TEXT_SUFFIX to { dn, base ->
            Dn.parse(dn) != null && Dn.normalized(dn).endsWith(Dn.normalized(base))
        },
        ReferenceDefect.WITHIN_NAIVE_SPLIT to { dn, base ->
            val parts = base.split(',')
            dn.split(',').takeLast(parts.size) == parts
        },
        ReferenceDefect.WITHIN_UNPARSEABLE_TRUE to { dn, base ->
            Dn.parse(dn) == null && dn.contains(base) || correct(dn, base)
        },
        ReferenceDefect.WITHIN_UNPARSEABLE_THROWS to { dn, base ->
            check(Dn.parse(dn) != null) { "nicht zerlegbar" }
            correct(dn, base)
        },
        ReferenceDefect.WITHIN_PROPER_ONLY to { dn, base ->
            correct(dn, base) && Dn.normalized(dn) != Dn.normalized(base)
        },
        ReferenceDefect.WITHIN_EITHER_DIRECTION to { dn, base -> correct(dn, base) || correct(base, dn) },
        ReferenceDefect.WITHIN_CASE_SENSITIVE_TYPE to { dn, base -> compare(dn, base, caseSensitiveTypes = true) },
        ReferenceDefect.WITHIN_NO_UNESCAPE to { dn, base -> compare(dn, base, unescape = false) },
        ReferenceDefect.WITHIN_OID_RESOLVED to { dn, base -> compare(dn, base, resolveOids = true) },
        ReferenceDefect.WITHIN_OID_UNPARSEABLE to { dn, base ->
            !Dn.hasOidType(dn) && !Dn.hasOidType(base) && correct(dn, base)
        },
    )

    override fun within(dn: String, base: String): Boolean =
        (defect?.let(withinVariants::get) ?: ::correct)(dn, base)

    private fun correct(dn: String, base: String) = compare(dn, base)

    private fun compare(dn: String, base: String, caseSensitiveTypes: Boolean = false,
        unescape: Boolean = true, resolveOids: Boolean = false): Boolean {
        val resolve = { list: List<Pair<String, String>>? ->
            if (resolveOids) list?.let(Dn::withOidsResolved) else list
        }
        val parsedDn = resolve(rdns(dn, caseSensitiveTypes, unescape)) ?: return false
        val parsedBase = resolve(rdns(base, caseSensitiveTypes, unescape)) ?: return false
        return parsedDn.size >= parsedBase.size && parsedDn.takeLast(parsedBase.size) == parsedBase
    }

    private fun rdns(text: String, caseSensitiveTypes: Boolean, unescape: Boolean): List<Pair<String, String>>? {
        val raw = Dn.parse(text, unescape) ?: return null
        if (!caseSensitiveTypes) return raw
        val types = typeSpellings(text)
        return raw.mapIndexed { index, rdn -> types[index] to rdn.second }
    }

    private fun typeSpellings(text: String) = text.split(Regex("(?<!\\\\),")).map { it.substringBefore('=').trim() }
}
