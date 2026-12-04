package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.AuditDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys

/** Die Fälle der Ports von Audit-Prüfpunkten und Ausstellern gegen Testdoubles im Speicher, mit einer [AuditDefect]. */
internal object AuditMemoryContracts {
    private const val ADAPTER = MemoryContracts.ADAPTER

    /** `portId` und der Einstieg des Ports gegen das Testdouble. */
    val ports: Map<String, (AuditDefect?) -> ContractReport> = linkedMapOf(
        AuditKeyContract.PORT_ID to { defect ->
            AuditKeyContract.run(ADAPTER) { MemoryAuditKeys(defect).let { AuditKeySubject(it, it) } }
        },
    )

    fun runAll(): ContractReport = ports.values.map { it(null) }.reduce(ContractReport::plus)

    /** Die Fixture-Kennungen je Port, die dieses Testkit für die Ports von Audit-Prüfpunkten führt. */
    val expectedFixtures: Map<String, List<String>> = linkedMapOf(
        AuditKeyContract.PORT_ID to listOf("AKP-CT-01", "AKP-CT-02", "AKP-CT-03", "AKP-CT-04", "ISO-01"),
    )
}
