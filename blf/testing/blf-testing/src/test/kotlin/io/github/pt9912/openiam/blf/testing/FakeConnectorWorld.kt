package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueType
import io.github.pt9912.openiam.blf.provisioning.api.BindingScope
import io.github.pt9912.openiam.blf.provisioning.api.BindingState
import io.github.pt9912.openiam.blf.provisioning.api.Concurrency
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorClass
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorDescriptor
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorField
import io.github.pt9912.openiam.blf.provisioning.api.ConnectorTimeouts
import io.github.pt9912.openiam.blf.provisioning.api.EmptyMeaning
import io.github.pt9912.openiam.blf.provisioning.api.FieldDecl
import io.github.pt9912.openiam.blf.provisioning.api.InventoryCoverage
import io.github.pt9912.openiam.blf.provisioning.api.LastDemand
import io.github.pt9912.openiam.blf.provisioning.api.MergeRule
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import io.github.pt9912.openiam.blf.provisioning.api.OperationDecl
import io.github.pt9912.openiam.blf.provisioning.api.ReadAfterWrite
import io.github.pt9912.openiam.blf.provisioning.api.ResourceClass
import io.github.pt9912.openiam.blf.provisioning.api.RetrySafety
import io.github.pt9912.openiam.blf.provisioning.api.ScopePart
import io.github.pt9912.openiam.blf.provisioning.api.TargetBinding
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetRef
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession
import java.time.Duration
import java.util.UUID

/**
 * Aufbau des Connector-Vertrags mit Fake-Connector und Ziel im Speicher. Die Klasse `rule` führt Felder mit jeder
 * Eigenschaft des Ziels und `DISABLE`, die Klasse `group` Mitglieder ohne `DISABLE`. [meanings] ändert je Feld bzw. für
 * [MEMBERS], was der Deskriptor zum leeren Inhalt nennt, [opening] nennt, was leer am Ziel öffnet. Mit [shared] nutzen
 * alle Aufbauten dasselbe Ziel, das seine Objekte behält.
 */
internal class FakeConnectorWorld(
    private val defect: ConnectorDefect? = null,
    private val concurrency: FakeConcurrency = FakeConcurrency.READ_AGAIN,
    private val tagged: Boolean = true,
    private val meanings: Map<String, EmptyMeaning> = emptyMap(),
    private val opening: Set<String> = setOf(FakeTarget.ALL),
    private val lastMemberRemovable: Boolean = true,
    private val page: Int = FakeTarget.PAGE,
    private val inventory: InventoryCoverage = InventoryCoverage.COMPLETE,
    private val ruleOperations: Set<Operation> =
        setOf(Operation.CREATE, Operation.UPDATE, Operation.DISABLE, Operation.ENABLE, Operation.DELETE),
    private val groupOperations: Set<Operation> =
        setOf(Operation.CREATE, Operation.UPDATE, Operation.ADD_MEMBER, Operation.REMOVE_MEMBER),
    private val locking: Boolean = false,
    private val drafting: Boolean = locking,
    private val answersCarry: Boolean = true,
    private val shared: Boolean = false,
) {
    private val common by lazy { newTarget() }
    private var instances = 0

    private fun field(name: String) = ConnectorField(
        name,
        meanings[name]
            ?: if (name == FakeTarget.ALL) EmptyMeaning.UNRESTRICTED else EmptyMeaning.NOT_UNRESTRICTED,
    )

    private val rule = ConnectorClass(
        RULE, ruleOperations,
        listOf(FakeTarget.ALL, FakeTarget.NOTHING, SECRET_FIELD, KEPT_FIELD, FIXED_FIELD).map(::field),
        membersWhenEmpty = null, partsGuarded = false, initialSecret = false, identityField = IDENTITY_FIELD,
    )

    private val group = ConnectorClass(
        GROUP, groupOperations,
        listOf(field(TITLE_FIELD)),
        (meanings[MEMBERS] ?: EmptyMeaning.NOT_UNRESTRICTED).takeIf {
            groupOperations.any(ConnectorCase.MEMBER_OPERATIONS::contains)
        },
        partsGuarded = false, initialSecret = false, identityField = null,
    )

    /** Der Deskriptor nennt stärkere Garantien, als die Fälle belegen. */
    val descriptor = ConnectorDescriptor(
        TARGET_KIND, "synthetischer-connector", "1.2.3-rc.1+build.007", listOf(rule, group),
        RetrySafety.CONVERGENT_SET, Duration.ofSeconds(30), ReadAfterWrite.STRONG, inventory,
        ownershipMarker = false, if (tagged) Concurrency.VERSION_TAG else Concurrency.NONE, emptySet(),
    )

    private fun text(value: String) = TypedValue.Text(value)

    private val rules = ConnectorClassSample(
        RULE,
        listOf(
            ConnectorFieldSample(
                FakeTarget.ALL, text("quelle-1"), text("quelle-2"), multiple = true, duplicable = true,
                aboveLimit = List(FakeTarget.LIMIT + 1) { text("quelle-$it") }.toSet(),
                acrossPages = List(FakeTarget.PAGE + 1) { text("quelle-$it") }.toSet(),
                insertedForAll = FakeTarget.ANY,
            ),
            ConnectorFieldSample(
                FakeTarget.NOTHING, TypedValue.Integer(22), TypedValue.Integer(443), multiple = true,
                insertedForNone = FakeTarget.NONE,
            ),
            ConnectorFieldSample(SECRET_FIELD, text(SECRET), text(NEXT_SECRET)),
            ConnectorFieldSample(KEPT_FIELD, text("deny"), text("allow"), clearable = false),
            ConnectorFieldSample(
                FIXED_FIELD, text("zone-a"), text("zone-b"), changeable = false,
                aboveLimit = List(FakeTarget.LIMIT + 1) { text("zone-$it") }.toSet(),
            ),
        ),
        unlisted = "comment" to text("synthetische-notiz"),
    )

    private val groups = ConnectorClassSample(
        GROUP, listOf(ConnectorFieldSample(TITLE_FIELD, text("titel-1"), text("titel-2"))),
        members = List(4) { "mitglied-${it + 1}" }, lastMemberRemovable = lastMemberRemovable,
        unlisted = "comment" to text("synthetische-notiz"),
    )

    fun setup(
        notApplicable: List<ConnectorNotApplicable> = NOT_APPLICABLE,
        classes: List<ConnectorClassSample> = listOf(rules, groups),
        targetProduct: String = "Synthetisches Ziel",
        targetProductVersion: String = "7.1",
        configurationDigest: String? = null,
    ) = ConnectorContractSetup(
        TARGET_KIND, targetProduct, targetProductVersion, configurationDigest, CREDENTIAL, classes, notApplicable,
    )

    /** Ein frischer Aufbau; [change] ersetzt den Connector, [access] das Mittel. */
    fun subject(
        environment: ContractEnvironment = ContractEnvironment { true },
        onClose: () -> Unit = {},
        access: (ConnectorTargetAccess) -> ConnectorTargetAccess = { it },
        change: (TargetConnector) -> TargetConnector = { it },
    ): ConnectorSubject {
        val target = if (shared) common else newTarget()
        val connector = FakeTargetConnector(target, descriptor, concurrency, defect, instances++, locking, drafting)
        val retrying = connector.afterRetry(defect)
        return ConnectorSubject(change(retrying), access(Access(target, connector)), environment) {
            target.release()
            onClose()
        }
    }

    /** Zahl der Objekte einer Klasse am gemeinsamen Ziel. */
    fun stock(resourceClass: String): Int = common.stock(resourceClass)

    private fun newTarget() = FakeTarget(CREDENTIAL, lastMemberRemovable, page, answersCarry)

    fun run(
        setup: ConnectorContractSetup = setup(),
        factory: () -> ConnectorSubject = { subject() },
    ): ConnectorContractRun = TargetConnectorContract.run(ADAPTER, setup, factory)

    private inner class Access(
        private val target: FakeTarget,
        private val connector: FakeTargetConnector,
    ) : ConnectorTargetAccess {
        override fun session() = session(descriptor)

        override fun newKey(resourceClass: String) = target.newKey()

        override fun put(resourceClass: String, externalKey: String, content: ConnectorTargetObject) =
            target.put(resourceClass, externalKey, content)

        override fun snapshot(resourceClass: String, externalKey: String) = target.snapshot(resourceClass, externalKey)

        override fun calls() = target.calls

        override fun beforeNextWrite(action: () -> Unit) = target.beforeNextWrite(action)

        override fun beforeNextLock(action: () -> Unit) = target.beforeNextLock(action)

        override fun intervene(resourceClass: String, externalKey: String, content: ConnectorTargetObject) =
            target.intervene(resourceClass, externalKey, content)

        override fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?) =
            target.impose(fault, resourceClass, externalKey)

        override fun exposeCredential(refused: IntRange) = target.exposeCredential(refused)

        override fun opensWhenEmpty(resourceClass: String, externalKey: String, field: String?): Boolean =
            (field ?: MEMBERS) in opening

        override fun log() = connector.log()
    }

    companion object {
        const val ADAPTER = "memory"
        const val RULE = "rule"
        const val GROUP = "group"
        const val SECRET_FIELD = "key"
        const val KEPT_FIELD = "action"
        const val FIXED_FIELD = "zone"
        const val TITLE_FIELD = "title"
        const val IDENTITY_FIELD = "objectId"

        /** Schlüssel der Mitgliedermenge in `meanings` und `opening`. */
        const val MEMBERS = "<members>"
        const val TARGET_KIND = "synthetic"
        const val SECRET = "synthetisches-feldgeheimnis"

        /** Der zweite Wert des Felds; er enthält [SECRET] nicht. */
        const val NEXT_SECRET = "neuer-synthetischer-wert"
        const val CREDENTIAL = "synthetische-zugangsdaten"
        const val NOT_KEPT = "jedes Feld lässt sich am Ziel entfernen"

        private val keptChecks =
            listOf(ConnectorCheck.KEPT_TOGETHER, ConnectorCheck.KEPT_SEPARATE, ConnectorCheck.KEPT_REPLACED)

        /** Die Klasse `group` führt kein Feld, dessen Wert das Ziel behält. */
        val NOT_APPLICABLE = keptChecks.map { ConnectorNotApplicable(it, GROUP, NOT_KEPT) }

        private fun session(descriptor: ConnectorDescriptor): TargetSession {
            val binding = TargetBinding(
                ContractTenants.A, "contract-binding", "contract", TargetRef(TARGET_KIND, "synthetic://ziel"),
                BindingScope(listOf(ScopePart("device", null)), descriptor.classes.map { it.resourceClass }), null,
                descriptor.classes.map(::declared), BindingState.ACTIVE, emptyList(),
                descriptor.connectorId, descriptor.connectorVersion, null,
                descriptor.classes.map { it.resourceClass }, emptyList(), emptyList(), null, null, null, 1,
            )
            return TargetSession(
                ContractTenants.A, binding, listOf(SecretRef("contract", "ziel")), null, UUID.randomUUID(),
                ConnectorTimeouts(Duration.ofSeconds(1), Duration.ofSeconds(1)),
            )
        }

        private fun declared(described: ConnectorClass) = ResourceClass(
            "contract", described.resourceClass, listOf(described.fields.first().name),
            described.fields.map {
                val type = if (it.name == FakeTarget.NOTHING) ValueType.INTEGER else ValueType.TEXT
                FieldDecl(it.name, type, MergeRule.UNION, secret = it.name == SECRET_FIELD, narrowToWide = emptyList())
            },
            described.operations.map { OperationDecl(it, released = true) }, LastDemand.RETAIN, null,
            fullyManaged = false,
        )
    }
}
