package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.PublicationParticipation
import io.github.pt9912.openiam.blf.api.PackageHold
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.model.ProcessStateFacts
import io.github.pt9912.openiam.blf.model.ReadPackage
import io.github.pt9912.openiam.blf.model.RulePackage
import java.time.Instant

/** Der tatsächliche frühere aktivierte Stand und dessen geprüfter Inhalt für eine Abbruch-ID. */
internal data class HistoricalWitness(val stand: RuleStand, val read: ReadPackage)

/** Die geprüften Prozessrelationen des tatsächlich gelesenen Publikationsstands. */
internal class CatalogPublicationProof private constructor(
    val stand: RuleStand,
    val read: ReadPackage,
    val declarations: ProcessDeclarations?,
    val witnesses: Map<String, HistoricalWitness>,
) {
    /** Der geprüfte Inhalt und die tatsächliche, in der Prüfung gelesene Teilnehmerbindung. */
    fun publication(
        hold: PackageHold, activatedAt: Instant, actor: Actor, causes: CauseSet,
        jobs: List<ActivationJob>, participation: PublicationParticipation?,
    ): RegularPublication {
        require(participation?.declarations === declarations)
        return RegularPublication.checked(
            hold, RuleStandContent(stand, read.canonical), activatedAt, actor, causes, jobs, participation,
        )
    }

    companion object {
        fun checkDefinitions(read: ReadPackage, others: List<RulePackage>, declared: ProcessDeclarations?) {
            requirePublication(ProcessStateFacts.publication(
                read.content.processes.map { it.id }, identifiers(others), emptyList(), emptySet(), declared,
            ))
        }

        fun checked(
            stand: RuleStand, read: ReadPackage, others: List<RulePackage>, declared: ProcessDeclarations?,
            witnesses: Map<String, HistoricalWitness>,
        ): CatalogPublicationProof {
            val historical = witnesses.filter { (id, witness) ->
                witness.stand.packageId == stand.packageId && witness.stand.sequence < stand.sequence &&
                    witness.read.digest == witness.stand.digest && witness.read.content.version == witness.stand.version &&
                    witness.read.content.packageId == witness.stand.packageId && witness.read.content.processes.any { it.id == id }
            }
            requirePublication(ProcessStateFacts.publication(
                read.content.processes.map { it.id }, identifiers(others), read.content.processAborts,
                historical.keys, declared,
            ))
            return CatalogPublicationProof(stand, read, declared, historical.toMap())
        }

        private fun identifiers(others: List<RulePackage>): Set<String> =
            others.flatMap { other -> other.processes.map { it.id } }.toSet()

        private fun requirePublication(result: ProcessStateFacts.PublicationCheck) {
            when (result) {
                is ProcessStateFacts.Publishable -> Unit
                is ProcessStateFacts.PublicationProblem -> throw BlfException(
                    ErrorCode.PROCESS_DEFINITION_INVALID, "${result.path()}: ${result.reason()}",
                )
            }
        }
    }
}
