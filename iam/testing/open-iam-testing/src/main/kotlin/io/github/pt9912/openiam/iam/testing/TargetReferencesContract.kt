package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractCase
import io.github.pt9912.openiam.blf.testing.ContractReport
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.testing.runCases
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Reference
import io.github.pt9912.openiam.iam.api.ReferenceHolder
import io.github.pt9912.openiam.iam.api.ReferenceOutcome
import io.github.pt9912.openiam.iam.api.ReferenceQuery
import io.github.pt9912.openiam.iam.api.ReferenceSession
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetReferences
import io.github.pt9912.openiam.iam.api.WriteDecision

/**
 * Ein Eintrag des Verzeichnisses hinter dem Adapter. Attributnamen stehen klein; [required] nennt die Attribute, deren
 * letzten Wert das Verzeichnis nicht entfernen lässt; [aliasOf] macht den Eintrag zum Alias auf den genannten
 * Distinguished Name.
 */
data class DirectoryEntry(
    val dn: String,
    val attributes: Map<String, List<String>> = emptyMap(),
    val required: Set<String> = emptySet(),
    val aliasOf: String? = null,
)

/** Die Mittel des Aufrufers, den Zustand des Verzeichnisses herzustellen und nach dem Aufruf zu lesen (SPEC-299 Nr. 2
* d)). */
interface DirectoryFixture {
    /** Ersetzt den Inhalt des Verzeichnisses und setzt den Zähler schreibender Aufrufe auf null. */
    fun seed(entries: List<DirectoryEntry>)

    /** Der Inhalt des Verzeichnisses. */
    fun entries(): List<DirectoryEntry>

    /** Zahl der schreibenden Aufrufe an das Verzeichnis seit [seed]. */
    fun writeCalls(): Int
}

/** Aufbau der Fälle von `TargetReferences`: der Adapter, seine Zielbindung und das Verzeichnis dahinter. */
class TargetReferencesSubject(val port: TargetReferences, val access: TargetAccess, val directory: DirectoryFixture)

/** Fälle des Driven Ports `TargetReferences` (`portId` [PORT_ID]) nach SPEC-501 Nr. 11. */
object TargetReferencesContract {
    const val PORT_ID = "target-references"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> TargetReferencesSubject): ContractReport = runCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            ContractCase("REF-CT-01", ::findsInTheNamedBaseOnly).partial(
                "Namen in anderer Schreibweise nicht geprüft: die Matching-Rule eines Namensattributs hängt vom " +
                    "Schema des Verzeichnisses ab; der Fall setzt voraus, dass die Werte von cn, ou und dc ohne " +
                    "Beachtung der Schreibweise gelten",
            ),
            ContractCase("REF-CT-02", ::removesOneValue),
            ContractCase("REF-CT-03", ::withinFollowsDistinguishedNames),
        ),
    )

    private const val PEOPLE = "ou=people,dc=example,dc=org"
    private const val GROUPS = "ou=groups,dc=example,dc=org"
    private const val OTHER = "ou=other,dc=example,dc=org"
    private const val FORMER = "uid=alice,$PEOPLE"
    private const val NAME = "alice"

    /**
     * `FORMER` mit anderer Schreibweise der Typnamen und der Werte von `ou` und `dc`. Der Fall setzt voraus, dass der
     * Adapter die Werte von `cn`, `ou` und `dc` ohne Beachtung der Schreibweise vergleicht (caseIgnoreMatch); ein
     * Adapter, der die Regel nur für weniger Attribute kennt, vergleicht dort zeichengleich und besteht den Fall nicht.
     */
    private const val OTHER_SPELLING = "UID=alice,OU=People,DC=Example,DC=Org"

    private val query = ReferenceQuery(
        formerDn = FORMER,
        formerNames = listOf(NAME),
        searchBaseDns = listOf(GROUPS),
        dnAttributes = listOf("member"),
        nameAttributes = listOf("memberuid"),
        accountBaseDns = listOf(PEOPLE),
        accountNameAttribute = "uid",
    )

    private val staff = DirectoryEntry("cn=staff,$GROUPS", mapOf("memberuid" to listOf(NAME, "bob")))
    private val admins = DirectoryEntry("cn=admins,$GROUPS", mapOf("member" to listOf(FORMER, "uid=bob,$PEOPLE")))
    private val outside = DirectoryEntry(
        "cn=ext,$OTHER",
        mapOf("memberuid" to listOf(NAME), "member" to listOf(FORMER)),
    )
    private val decoy = DirectoryEntry("uid=alice,ou=ext,dc=example,dc=org", mapOf("uid" to listOf(NAME)))
    private val renewed = DirectoryEntry("uid=alice,ou=staff,$PEOPLE", mapOf("uid" to listOf(NAME)))

    /** Eine Sitzung, die je `lockShared` die Zahl der schreibenden Aufrufe des Verzeichnisses festhält. */
    private class RecordingSession(private val directory: DirectoryFixture, private val decision: WriteDecision) :
        ReferenceSession {
        val keys = mutableListOf<List<String>>()
        val writesAtLock = mutableListOf<Int>()

        override fun lockShared(objectKeys: List<String>): WriteDecision {
            keys += objectKeys
            writesAtLock += directory.writeCalls()
            return decision
        }
    }

    private fun refKey(reference: Reference) = Triple(reference.entryDn.lowercase(), reference.attribute.lowercase(),
        reference.value)

    private fun holderKey(holder: ReferenceHolder) = holder.dn.lowercase() to holder.value

    /**
     * Verweise nach Distinguished Name und Namen unter zwei Basen, von denen die Anfrage eine nennt; einmal ohne,
     * einmal mit neuem Eintrag desselben Namens unter `accountBaseDns`, danach mit dem Eintrag an `formerDn` und mit
     * einem Eintrag, dessen Attribut `formerDn` in anderer Schreibweise nennt: allein die Funde der genannten Basis
     * (der Eintrag in anderer Schreibweise ist ein Fund), `holders` leer bzw. mit dem neuen Eintrag (ein gleichnamiger
     * Eintrag außerhalb der Konto-Basis zählt nicht), `value` des Halters am `formerDn` ist dieser Name, wie der
     * Aufruf ihn nennt, kein schreibender Aufruf, die beiden `findingsDigest` verschieden.
     */
    private fun findsInTheNamedBaseOnly(subject: TargetReferencesSubject) = with(subject) {
        directory.seed(listOf(staff, admins, outside, decoy))
        val before = port.find(access, query)
        directory.seed(listOf(staff, admins, outside, decoy, renewed))
        val after = port.find(access, query)
        val expected = setOf(
            Triple(staff.dn, "memberuid", NAME),
            Triple(admins.dn, "member", FORMER),
        )
        for ((step, found) in listOf("ohne" to before, "mit" to after)) {
            oracle(found.failure == null) { "find $step neuen Eintrag: failure ${found.failure}" }
            oracle(found.references.map(::refKey).toSet() == expected && found.references.size == expected.size) {
                "find $step neuen Eintrag: references ${found.references}, erwartet allein die Funde der genannten " +
                    "Basis"
            }
        }
        oracle(before.holders.isEmpty()) { "find ohne neuen Eintrag: holders ${before.holders}, erwartet leer" }
        oracle(after.holders.map(::holderKey) == listOf(renewed.dn to NAME)) {
            "find mit neuem Eintrag: holders ${after.holders}, erwartet allein den Eintrag unter accountBaseDns"
        }
        oracle(before.findingsDigest.isNotBlank() && before.findingsDigest != after.findingsDigest) {
            "findingsDigest ist ohne und mit neuem Eintrag nicht verschieden"
        }
        val spelled = "UID=alice,OU=people,DC=example,DC=org"
        directory.seed(listOf(staff, admins, outside, decoy, DirectoryEntry(spelled, mapOf("cn" to listOf("Alice")))))
        val kept = port.find(access, query)
        oracle(kept.failure == null && kept.holders.map { it.dn.lowercase() } == listOf(FORMER)) {
            "find mit dem Eintrag an formerDn: holders ${kept.holders}, erwartet allein diesen Eintrag"
        }
        oracle(kept.holders.map { it.value } == listOf(FORMER)) {
            "find mit dem Eintrag an formerDn: value ${kept.holders.map { it.value }}, erwartet den Distinguished " +
                "Name, wie der Aufruf ihn nennt ($FORMER)"
        }
        val other = DirectoryEntry("cn=other,$GROUPS", mapOf("member" to listOf(OTHER_SPELLING)))
        directory.seed(listOf(staff, admins, outside, decoy, other))
        val respelled = port.find(access, query)
        val expectedRespelled = expected + Triple(other.dn, "member", OTHER_SPELLING)
        oracle(respelled.failure == null && respelled.references.map(::refKey).toSet() == expectedRespelled &&
            respelled.references.size == expectedRespelled.size) {
            "find mit einem Eintrag, dessen Attribut formerDn in anderer Schreibweise nennt: references " +
                "${respelled.references}, erwartet auch diesen Eintrag"
        }
        oracle(directory.writeCalls() == 0) { "find schreibt (${directory.writeCalls()} schreibende Aufrufe)" }
    }

    /**
     * `remove` je eines vorhandenen, eines bereits entfernten und des einzigen Werts eines Pflichtattributs:
     * `REMOVED`, `NOT_FOUND`, `KEPT` mit `reasonCode`; geändert allein der eine Wert; `lockShared` kommt vor dem
     * Schreiben. Danach `lockShared` mit `STOP`: kein schreibender Aufruf, `KEPT` mit `failure` der Klasse
     * `RETRYABLE` und einem `reasonCode`.
     */
    private fun removesOneValue(subject: TargetReferencesSubject) = with(subject) {
        val gone = DirectoryEntry("cn=old,$GROUPS", mapOf("memberuid" to listOf("bob")))
        val solo = DirectoryEntry("cn=solo,$GROUPS", mapOf("member" to listOf(FORMER)), required = setOf("member"))
        val start = listOf(staff, admins, gone, solo, outside)
        directory.seed(start)
        val present = Reference(staff.dn, "memberuid", NAME)
        val session = RecordingSession(directory, WriteDecision.PROCEED)
        val removed = port.remove(access, present, session)
        oracle(removed.outcome == ReferenceOutcome.REMOVED) { "vorhandener Wert: ${removed.outcome}, erwartet REMOVED" }
        oracle(session.keys.size == 1 && session.keys[0].isNotEmpty() && session.writesAtLock == listOf(0)) {
            "vorhandener Wert: lockShared ${session.keys} bei Schreibzählern ${session.writesAtLock}, " +
                "erwartet ein Aufruf mit Schlüssel vor dem ersten schreibenden Aufruf"
        }
        val expected = start.map {
            if (it == staff) staff.copy(attributes = mapOf("memberuid" to listOf("bob"))) else it }
        oracle(sameState(directory.entries(), expected)) {
            "vorhandener Wert: geändert ist mehr als der eine Wert: ${directory.entries()}"
        }
        val notFound = port.remove(access, Reference(gone.dn, "memberuid", NAME), RecordingSession(directory,
            WriteDecision.PROCEED))
        oracle(notFound.outcome == ReferenceOutcome.NOT_FOUND) { "entfernter Wert: ${notFound.outcome}, erwartet " +
            "NOT_FOUND" }
        val before = directory.entries()
        val kept = port.remove(access, Reference(solo.dn, "member", FORMER), RecordingSession(directory,
            WriteDecision.PROCEED))
        oracle(kept.outcome == ReferenceOutcome.KEPT && !kept.failure?.reasonCode.isNullOrBlank()) {
            "einziger Wert eines Pflichtattributs: ${kept.outcome} mit reasonCode ${kept.failure?.reasonCode}, " +
                "erwartet KEPT mit reasonCode"
        }
        oracle(sameState(directory.entries(), before)) { "NOT_FOUND und KEPT ändern das Verzeichnis" }
        directory.seed(start)
        val stopped = port.remove(access, present, RecordingSession(directory, WriteDecision.STOP))
        oracle(directory.writeCalls() == 0 && sameState(directory.entries(), start)) {
            "nach STOP aus lockShared: ${directory.writeCalls()} schreibende Aufrufe, erwartet keinen"
        }
        oracle(stopped.outcome == ReferenceOutcome.KEPT) {
            "nach STOP aus lockShared: ${stopped.outcome}, erwartet KEPT"
        }
        oracle(stopped.failure?.errorClass == ConnectorFailure.ErrorClass.RETRYABLE &&
            !stopped.failure?.reasonCode.isNullOrBlank()) {
            "nach STOP aus lockShared: failure ${stopped.failure}, erwartet die Klasse RETRYABLE mit reasonCode"
        }
    }

    private class WithinCase(val name: String, val dn: String, val base: String, val expected: Boolean)

    private fun sameState(actual: List<DirectoryEntry>, expected: List<DirectoryEntry>): Boolean {
        fun key(entry: DirectoryEntry) =
            Triple(entry.dn.lowercase(), entry.attributes.mapValues { it.value.sorted() }.filterValues {
                it.isNotEmpty() }, entry.aliasOf)
        return actual.map(::key).toSet() == expected.map(::key).toSet() && actual.size == expected.size
    }

    /**
     * `within` mit gleichem, untergeordnetem, übergeordnetem und benachbartem Distinguished Name, einem mit gleichem
     * Textende und maskiertem Komma, in anderer Schreibweise (Typnamen in Großschreibung, Hex-Maskierung), mit
     * Attributtyp als OID (gegen den Namen desselben Typs und dieselbe OID auf beiden Seiten) und einem nicht
     * zerlegbaren: wahr allein für gleich, untergeordnet, andere Schreibweise desselben und dieselbe OID. Dazu
     * `find`, dessen Basis einen Alias auf einen Eintrag außerhalb führt: kein Fund und kein `holders` außerhalb der
     * Basis, kein schreibender Aufruf.
     */
    private fun withinFollowsDistinguishedNames(subject: TargetReferencesSubject) = with(subject) {
        val masked = "ou=a\\,b,dc=example,dc=org"
        val oidBase = "2.5.4.11=groups,dc=example,dc=org"
        val truths = listOf(
            WithinCase("gleich", GROUPS, GROUPS, true),
            WithinCase("untergeordnet", "cn=staff,$GROUPS", GROUPS, true),
            WithinCase("tiefer untergeordnet", "cn=a,ou=sub,$GROUPS", GROUPS, true),
            WithinCase("Typnamen in Großschreibung", "CN=staff,OU=groups,DC=example,DC=org", GROUPS, true),
            WithinCase("Hex-Maskierung im Wert der Basis", "cn=x,ou=gro\\75ps,dc=example,dc=org", GROUPS, true),
            WithinCase("maskiertes Komma in der Basis, Hex-Maskierung im Namen", "cn=x,ou=a\\2cb,dc=example,dc=org",
                masked, true),
            WithinCase("dieselbe OID als Attributtyp auf beiden Seiten", "cn=x,$oidBase", oidBase, true),
            WithinCase("übergeordnet", "dc=example,dc=org", GROUPS, false),
            WithinCase("benachbart", OTHER, GROUPS, false),
            WithinCase("gleiches Textende mit maskiertem Komma", "ou=a\\,$GROUPS", GROUPS, false),
            WithinCase("Attributtyp als OID gegen den Namen desselben Typs", "cn=x,$oidBase", GROUPS, false),
            WithinCase("nicht zerlegbar", "kein Distinguished Name", GROUPS, false),
            WithinCase("nicht zerlegbar, abschließendes Komma", "cn=staff,$GROUPS,", GROUPS, false),
        )
        for (case in truths) {
            val actual = runCatching { port.within(case.dn, case.base) }
            oracle(actual.getOrNull() == case.expected) {
                val shown = actual.map { it.toString() }.getOrElse { "Ausnahme $it" }
                "within(${case.dn}, ${case.base}) [${case.name}]: $shown, erwartet ${case.expected}"
            }
        }
        val alias = DirectoryEntry("cn=alias,$GROUPS", aliasOf = outside.dn)
        directory.seed(listOf(alias, outside, decoy))
        val found = port.find(access, query)
        oracle(found.failure == null && found.references.isEmpty() && found.holders.isEmpty()) {
            "find über einen Alias auf einen Eintrag außerhalb der Basis: references ${found.references}, " +
                "holders ${found.holders}, failure ${found.failure}"
        }
        oracle(directory.writeCalls() == 0) { "find schreibt (${directory.writeCalls()} schreibende Aufrufe)" }
    }
}
