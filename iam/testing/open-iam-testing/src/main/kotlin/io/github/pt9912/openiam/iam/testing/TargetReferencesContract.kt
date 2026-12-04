package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractReport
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
    fun run(adapterId: String, factory: () -> TargetReferencesSubject): ContractReport = runIamCases(
        PORT_ID,
        adapterId,
        factory,
        listOf(
            IamCase("REF-CT-01", ::findsInTheNamedBaseOnly),
            IamCase("REF-CT-02", ::removesOneValue),
            IamCase("REF-CT-03", ::withinFollowsDistinguishedNames).partial(
                "ohne das Paar mit Attributtyp als OID, ohne ein Orakel für die maskierte Schreibweise der Basis",
            ),
        ),
    )

    private const val PEOPLE = "ou=people,dc=example,dc=org"
    private const val GROUPS = "ou=groups,dc=example,dc=org"
    private const val OTHER = "ou=other,dc=example,dc=org"
    private const val FORMER = "uid=alice,$PEOPLE"
    private const val NAME = "alice"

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
     * einmal mit neuem Eintrag desselben Namens unter `accountBaseDns`, danach mit dem Eintrag an `formerDn`: allein
     * die Funde der genannten Basis, `holders` leer bzw. mit dem neuen Eintrag (ein gleichnamiger Eintrag außerhalb
     * der Konto-Basis zählt nicht), kein schreibender Aufruf, die beiden `findingsDigest` verschieden.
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
        directory.seed(listOf(staff, admins, outside, decoy, DirectoryEntry(FORMER, mapOf("cn" to listOf("Alice")))))
        val kept = port.find(access, query)
        oracle(kept.failure == null && kept.holders.map { it.dn.lowercase() } == listOf(FORMER)) {
            "find mit dem Eintrag an formerDn: holders ${kept.holders}, erwartet allein diesen Eintrag"
        }
        oracle(directory.writeCalls() == 0) { "find schreibt (${directory.writeCalls()} schreibende Aufrufe)" }
    }

    /**
     * `remove` je eines vorhandenen, eines bereits entfernten und des einzigen Werts eines Pflichtattributs:
     * `REMOVED`, `NOT_FOUND`, `KEPT` mit `reasonCode`; geändert allein der eine Wert; `lockShared` kommt vor dem
     * Schreiben. Danach `lockShared` mit `STOP`: kein schreibender Aufruf.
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
        port.remove(access, present, RecordingSession(directory, WriteDecision.STOP))
        oracle(directory.writeCalls() == 0 && sameState(directory.entries(), start)) {
            "nach STOP aus lockShared: ${directory.writeCalls()} schreibende Aufrufe, erwartet keinen"
        }
    }

    private fun sameState(actual: List<DirectoryEntry>, expected: List<DirectoryEntry>): Boolean {
        fun key(entry: DirectoryEntry) =
            Triple(entry.dn.lowercase(), entry.attributes.mapValues { it.value.sorted() }.filterValues {
                it.isNotEmpty() }, entry.aliasOf)
        return actual.map(::key).toSet() == expected.map(::key).toSet() && actual.size == expected.size
    }

    /**
     * `within` mit gleichem, untergeordnetem, übergeordnetem und benachbartem Distinguished Name, einem mit gleichem
     * Textende und maskiertem Komma, in anderer Schreibweise (Typnamen in Großschreibung, Hex-Maskierung) und einem
     * nicht zerlegbaren: wahr allein für gleich, untergeordnet und andere Schreibweise desselben. Dazu `find`, dessen
     * Basis einen Alias auf einen Eintrag außerhalb führt: kein Fund und kein `holders` außerhalb der Basis, kein
     * schreibender Aufruf.
     */
    private fun withinFollowsDistinguishedNames(subject: TargetReferencesSubject) = with(subject) {
        val truths = listOf(
            "gleich" to (GROUPS to true),
            "untergeordnet" to ("cn=staff,$GROUPS" to true),
            "tiefer untergeordnet" to ("cn=a,ou=sub,$GROUPS" to true),
            "Typnamen in Großschreibung" to ("CN=staff,OU=groups,DC=example,DC=org" to true),
            "Hex-Maskierung im Wert der Basis" to ("cn=x,ou=gro\\75ps,dc=example,dc=org" to true),
            "übergeordnet" to ("dc=example,dc=org" to false),
            "benachbart" to (OTHER to false),
            "gleiches Textende mit maskiertem Komma" to ("ou=a\\,$GROUPS" to false),
            "nicht zerlegbar" to ("kein Distinguished Name" to false),
            "nicht zerlegbar, abschließendes Komma" to ("cn=staff,$GROUPS," to false),
        )
        for ((name, pair) in truths) {
            val (dn, expected) = pair
            val actual = runCatching { port.within(dn, GROUPS) }
            oracle(actual.getOrNull() == expected) {
                val shown = actual.map { it.toString() }.getOrElse { "Ausnahme $it" }
                "within($dn, $GROUPS) [$name]: $shown, erwartet $expected"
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
