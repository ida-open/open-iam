package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.AuditDrivingDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditQuery
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditRetention
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditVerifier
import io.github.pt9912.openiam.blf.testing.memory.MemoryIssuerKeyRecord
import io.github.pt9912.openiam.blf.testing.memory.MemoryIssuerRejection

internal object AuditDrivingMemoryContracts {
    private const val ADAPTER = MemoryContracts.ADAPTER

    val ports: Map<String, (AuditDrivingDefect?) -> ContractReport> = linkedMapOf(
        AuditQueryContract.PORT_ID to { defect ->
            AuditQueryContract.run(ADAPTER) { MemoryAuditQuery(defect).let { AuditQuerySubject(it, it) } }
        },
        AuditVerifierContract.PORT_ID to { defect ->
            AuditVerifierContract.run(ADAPTER) { MemoryAuditVerifier(defect).let { AuditVerifierSubject(it, it) } }
        },
        AuditRetentionContract.PORT_ID to { defect ->
            AuditRetentionContract.run(ADAPTER) { MemoryAuditRetention(defect).let { AuditRetentionSubject(it, it) } }
        },
        IssuerRejectionContract.PORT_ID to { defect ->
            IssuerRejectionContract.run(ADAPTER) { MemoryIssuerRejection(defect).let { IssuerRejectionSubject(it, it) } }
        },
        IssuerKeyRecordContract.PORT_ID to { defect ->
            IssuerKeyRecordContract.run(ADAPTER) { MemoryIssuerKeyRecord(defect).let { IssuerKeyRecordSubject(it, it) } }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)

    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        AuditQueryContract.PORT_ID to listOf("AUQ-SC-01", "AUQ-SC-02", "AUQ-SC-03"),
        AuditVerifierContract.PORT_ID to listOf("AVR-SC-01", "AVR-SC-02", "AVR-SC-03"),
        AuditRetentionContract.PORT_ID to listOf("ART-SC-01", "ART-SC-02", "ART-SC-03"),
        IssuerRejectionContract.PORT_ID to listOf("IRP-SC-01", "IRP-SC-02", "IRP-SC-03"),
        IssuerKeyRecordContract.PORT_ID to listOf("IKR-SC-01", "IKR-SC-02"),
    )
}
