package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventRightsHold
import io.github.pt9912.openiam.blf.api.PackageHold
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.PackageLoad
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.ProcessStateFacts
import io.github.pt9912.openiam.blf.model.ProcessStateFacts.StandKey
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.util.UUID

/** An den tatsächlich geprüften Umschlag gebundene Definition mit den Bedingungen seiner Regeln je `ruleId`. */
internal class LoadedProcessDefinition private constructor(
    val stand: StandKey, val definition: ProcessDefinition, val conditions: Map<String, Expr>,
) {
    companion object {
        fun read(tenantId: TenantId, expected: RejectedStand, content: RuleStandContent, declarations: ProcessDeclarations):
            List<LoadedProcessDefinition> {
            val actual = content.stand
            if (actual.packageId != expected.packageId || actual.version != expected.version || actual.digest != expected.digest) {
                throw RejectedRulePackageLoad(expected, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            }
            val read = PackageLoad.read(content.canonical, expected, declarations)
            val key = StandKey(tenantId.value, actual.packageId, actual.version, actual.digest)
            val conditions = read.content.rules.mapNotNull { rule -> rule.condition?.let { rule.ruleId to it } }.toMap()
            return read.content.processes.map { LoadedProcessDefinition(key, it, conditions) }
        }
    }
}

/** Die einer tatsächlichen Entscheidung zugrunde liegende Tx und Instanz bleiben zusammen. */
internal sealed interface ProcessAuthority {
    val tx: Transaction
    val tenantId: TenantId

    class Package(val hold: PackageHold) : ProcessAuthority {
        override val tx: Transaction get() = hold.tx
        override val tenantId: TenantId get() = hold.tenantId
    }

    class Event(val hold: EventRightsHold) : ProcessAuthority {
        override val tx: Transaction get() = hold.tx
        override val tenantId: TenantId get() = hold.tenantId
    }

    fun requireInstance(current: ProcessInstance) {
        require(current.tenantId == tenantId)
        if (this is Package) require(hold.mode == CounterMode.SHARED && hold.packageId == current.packageId)
    }
}

internal fun ProcessInstance.standKey() = StandKey(tenantId.value, packageId, definitionVersion, packageDigest)

/** Nur die tatsächlich als Clear bestimmte, gebundene Instanz besitzt einen normalen Wirkungskontext. */
internal class ContinueProcess private constructor(
    val authority: ProcessAuthority,
    val current: ProcessInstance,
    val loaded: LoadedProcessDefinition,
    val disposition: ProcessStateFacts.Clear,
) {
    val tx: Transaction get() = authority.tx
    val tenantId: TenantId get() = authority.tenantId
    val definition: ProcessDefinition get() = loaded.definition

    companion object {
        fun checked(
            activation: ProcessActivation, authority: ProcessAuthority,
            current: ProcessInstance, loaded: LoadedProcessDefinition,
        ): ContinueProcess {
            authority.requireInstance(current)
            require(current.status == ProcessKernel.RUNNING && loaded.definition.id == current.definitionId)
            val disposition = activation.disposition(authority.tx, current)
            if (disposition is ProcessStateFacts.Marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            if (disposition is ProcessStateFacts.Unresolved) throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
            if (!ProcessStateFacts.continues(current.standKey(), loaded.stand, disposition)) {
                throw BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED)
            }
            return ContinueProcess(authority, current, loaded, disposition as ProcessStateFacts.Clear)
        }
    }
}

/** Diejenige tatsächlich gelesene Abbruchfestlegung, die den gebundenen Stand trifft. */
internal class AbortProcess private constructor(
    val authority: ProcessAuthority, val current: ProcessInstance, val abort: ProcessActivation.Abort,
) {
    val tx: Transaction get() = authority.tx

    companion object {
        fun checked(activation: ProcessActivation, authority: ProcessAuthority, current: ProcessInstance): AbortProcess {
            authority.requireInstance(current)
            val decision = activation.abortFor(authority.tx, current) as? ProcessActivation.Decision.Marked
                ?: throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            return AbortProcess(authority, current, decision.abort)
        }
    }
}

/** Geschlossene Gründe einer neuen Instanz mit dem tatsächlich gebundenen Stand und Ereignis. */
internal sealed interface ProcessStart {
    val tx: Transaction
    val tenantId: TenantId
    val instanceId: UUID
    val loaded: LoadedProcessDefinition
    val event: EventTrigger
    val startKey: String
    val followUpOf: ProcessInstance.FollowUpOf?

    class NewStart private constructor(
        val authority: ProcessAuthority.Event, override val loaded: LoadedProcessDefinition, override val event: EventTrigger,
    ) : ProcessStart {
        override val tx get() = authority.tx
        override val tenantId get() = authority.tenantId
        override val startKey get() = StartKey.ordinary(loaded.definition.id, event.eventId)
        override val instanceId get() = UUID.nameUUIDFromBytes("$tenantId|${loaded.definition.id}|${event.eventId}".toByteArray())
        override val followUpOf: ProcessInstance.FollowUpOf? get() = null

        companion object {
            fun matching(
                activation: ProcessActivation, authority: ProcessAuthority.Event, active: RuleStand,
                loaded: LoadedProcessDefinition, event: EventTrigger,
            ): NewStart? {
                val key = StandKey(authority.tenantId.value, active.packageId, active.version, active.digest)
                val trigger = loaded.definition.trigger
                if ((event.subjectId == null && !event.declared) || trigger.eventType != event.type ||
                    (trigger.typeId != null && trigger.typeId != event.typeId) ||
                    (trigger.relationTypeId != null && trigger.relationTypeId != event.relationTypeId) ||
                    (trigger.change != null && trigger.change != event.change)) return null
                val beginning = activation.effectiveFrom(authority.tx, authority.tenantId, active.packageId, loaded.definition.id)
                return if (ProcessStateFacts.startMatches(key, loaded.stand, trigger, event.type, event.typeId,
                        event.relationTypeId, event.change, event.occurredAt, beginning,
                    )) NewStart(authority, loaded, event) else null
            }
        }
    }

    class FollowUp private constructor(
        val parent: ContinueProcess, override val event: EventTrigger,
    ) : ProcessStart {
        override val tx get() = parent.tx
        override val tenantId get() = parent.tenantId
        override val loaded get() = parent.loaded
        override val followUpOf get() = ProcessInstance.FollowUpOf(parent.current.instanceId, parent.current.currentStep)
        override val startKey get() = StartKey.followUp(parent.current.instanceId, event.eventId)
        override val instanceId get() = UUID.nameUUIDFromBytes("$tenantId|$startKey".toByteArray())

        companion object {
            fun of(parent: ContinueProcess, source: ProcessStandwahl.Folgegrundlage): FollowUp {
                val event = checkNotNull(source.locked.provenance?.objectEvent)
                val locked = source.locked.instance
                val trigger = EventTrigger(event.eventId, EventTrigger.OBJECT_CHANGED, locked.typeId, null, locked.id,
                    event.occurredAt, event.correlationId, source.causes, locked.version)
                return FollowUp(parent, trigger)
            }
        }
    }
}
