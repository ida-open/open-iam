package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.DirectoryFacts
import io.github.pt9912.openiam.blf.api.EmptyModuleProof
import io.github.pt9912.openiam.blf.api.InstallationManifestRead
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.InstallationManifestWrite
import io.github.pt9912.openiam.blf.api.TableFact
import io.github.pt9912.openiam.blf.api.TableFacts
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.Transaction

/** Der reine Sensoraufbau liefert unpassende neutrale Werte; er besitzt keinen Speicher- oder Wirkungszugang. */
internal object NeutralManifestContractProbe {
    fun subject(normal: InstallationManifestSubject) = InstallationManifestSubject(
        normal.work, Probe, normal.records, normal.layout, normal.expectedTables, normal.unreadableLayout,
        normal.unprovenLayout, normal.occupy, normal.unreadableDirectory, normal.commitFaults, normal.timing,
    )

    private object Probe : InstallationManifestStore, InstallationManifestWrite {
        override fun read(tx: Transaction): InstallationManifestRead = this
        override fun write(tx: Transaction): InstallationManifestWrite = this
        override fun readComplete() = DirectoryFacts(setOf("neutral-value"), 1)
        override fun register(artifacts: Set<String>) = readComplete()
        override fun inspect(layout: CurrentModuleLayout): TableFacts {
            val table = TableIdentity("neutral-table")
            return TableFacts(layout.artifactName, layout.layoutIdentity, setOf(table), listOf(TableFact(table, TableState.EMPTY)))
        }
        override fun remove(proof: EmptyModuleProof): Boolean = error("Die neutrale Probe hat keine Speicherwirkung")
    }
}
