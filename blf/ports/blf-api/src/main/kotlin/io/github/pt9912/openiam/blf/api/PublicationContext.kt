package io.github.pt9912.openiam.blf.api

import java.time.Instant

/** Tatsächlich gebundener Teilnehmer und dessen einmal gelesene unveränderliche Deklaration. */
class PublicationParticipation private constructor(
    val participant: ActivationParticipant,
    val declarations: ProcessDeclarations,
) {
    companion object {
        fun read(participant: ActivationParticipant?): PublicationParticipation? {
            if (participant == null) return null
            val declared = participant.declarations()
            val commands = java.util.List.copyOf(declared.commands.map { command ->
                command.copy(fields = java.util.List.copyOf(command.fields))
            })
            val events = java.util.List.copyOf(declared.eventTypes)
            return PublicationParticipation(participant, ProcessDeclarations(commands, events))
        }
    }
}

/** Regulärer, tatsächlich geprüfter Publikationsstand unter ausschließlicher Paketautorität (SPEC-440 Nr. 6 g)). */
class RegularPublication private constructor(
    val packageHold: PackageHold,
    val stand: RuleStandContent,
    val activatedAt: Instant,
    val actor: Actor,
    val causes: CauseSet,
    val activationJobs: List<ActivationJob>,
    val participation: PublicationParticipation?,
) {
    val tx: Transaction get() = packageHold.tx
    val tenantId: TenantId get() = packageHold.tenantId

    companion object {
        /** Konstruktion aus dem bereits vollständig geprüften Ergebnis der regulären Katalogaktivierung. */
        fun checked(
            hold: PackageHold, stand: RuleStandContent, activatedAt: Instant, actor: Actor, causes: CauseSet,
            jobs: List<ActivationJob>, participation: PublicationParticipation?,
        ): RegularPublication {
            require(hold.mode == CounterMode.EXCLUSIVE && stand.stand.packageId == hold.packageId)
            val origin = CauseSet.of(java.util.Set.copyOf(causes.origins), java.util.Set.copyOf(causes.actors), causes.unknown)
            val immutableJobs = java.util.List.copyOf(jobs.map { job ->
                require(job.tenantId == hold.tenantId && job.packageId == hold.packageId &&
                    job.sequence == stand.stand.sequence && job.causes == origin)
                job.copy(causes = origin)
            })
            return RegularPublication(hold, stand, activatedAt, actor, origin, immutableJobs, participation)
        }
    }
}
