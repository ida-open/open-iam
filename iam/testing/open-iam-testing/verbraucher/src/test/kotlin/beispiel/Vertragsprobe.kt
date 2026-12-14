package beispiel

import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.Verdict
import io.github.pt9912.openiam.iam.api.FieldKey
import io.github.pt9912.openiam.iam.api.IdentitySource
import io.github.pt9912.openiam.iam.api.SourceRecord
import io.github.pt9912.openiam.iam.api.SourceRequest
import io.github.pt9912.openiam.iam.api.SourceSnapshot
import io.github.pt9912.openiam.iam.testing.IdentitySourceContract
import io.github.pt9912.openiam.iam.testing.IdentitySourceSubject
import io.github.pt9912.openiam.iam.testing.SourceFixture
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class Vertragsprobe {
    /** Prüft für OWN-ADAPTER-06 den eigenen Adapter mit den Vertragsfällen von IdentitySource. */
    @Test
    fun eigeneQuelle() {
        val tenant = TenantId("beispiel")
        val run = { broken: Boolean ->
            IdentitySourceContract.run("beispiel-quelle") {
                val source = BeispielQuelle(broken)
                val binding = OperatorBinding(tenant, "quelle", BindingKind.SOURCE, source.adapterType)
                IdentitySourceSubject(source, source, tenant, binding)
            }
        }
        val positive = run(false)
        val negative = run(true)
        val expected = (1..5).associate { "SRC-CT-%02d".format(it) to Verdict.PASS }
        assertEquals(expected.size, positive.cases.size)
        assertEquals(expected.size, negative.cases.size)
        assertEquals(expected, positive.cases.associate { it.fixtureId to it.verdict })
        assertEquals(expected + ("SRC-CT-03" to Verdict.FAIL), negative.cases.associate { it.fixtureId to it.verdict })
        assertEquals(System.getProperty("openiam.vertragsverbraucher.jdk").toInt(), Runtime.version().feature())
        assertEquals(
            Path.of(System.getProperty("openiam.vertragsverbraucher.javaHome")).toRealPath(),
            Path.of(System.getProperty("java.home")).toRealPath(),
        )
        Files.writeString(Path.of(System.getProperty("openiam.vertragsverbraucher.ergebnisse")), "OWN-ADAPTER-06 SRC-CT-03\n")
    }
}

private class BeispielQuelle(private val masksUnavailable: Boolean) : IdentitySource, SourceFixture {
    override val adapterType = "beispieldatei"
    override val location = "beispielquelle/rohdaten"
    override val supportsAmbiguousValue = true
    private var columns = emptyList<String>()
    private var records = emptyList<Map<String, String>>()
    private var ambiguous: Pair<Int, String>? = null
    private var fault: ErrorCode? = null
    private var abortAt: Int? = null

    override fun setContent(columns: List<String>, records: List<Map<String, String>>) {
        this.columns = columns.toList()
        this.records = records.map { it.toMap() }
        fault = null
        ambiguous = null
        abortAt = null
    }

    override fun makeUnreachable() { fault = ErrorCode.SOURCE_UNAVAILABLE }
    override fun makeUnreadable() { fault = ErrorCode.SOURCE_FORMAT_INVALID }
    override fun makeOverLimit() { fault = ErrorCode.SOURCE_LIMIT_EXCEEDED }
    override fun abortAfter(records: Int) { abortAt = records }
    override fun shiftSystemClock(days: Long) = Unit
    override fun restoreSystemClock() = Unit

    override fun makeValueAmbiguous(index: Int, column: String) {
        ambiguous = index to column
    }

    override fun fieldKeys(columns: List<String>): List<FieldKey> = emptyList()

    override fun open(tenantId: TenantId, binding: OperatorBinding, request: SourceRequest): SourceSnapshot {
        if (fault == ErrorCode.SOURCE_UNAVAILABLE && masksUnavailable) return Rows(columns, emptyList(), null)
        fault?.let { throw BlfException(it) }
        val rows = records.mapIndexed { index, fields ->
            val ambiguity = ambiguous?.takeIf { it.first == index }
            val values = fields.filterKeys { it != ambiguity?.second || it == request.exitDateColumn }
            SourceRecord(index + 1L, values, ambiguity != null)
        }
        return Rows(columns, rows, abortAt)
    }

    private class Rows(
        override val columns: List<String>,
        private val rows: List<SourceRecord>,
        private val abortAt: Int?,
    ) : SourceSnapshot {
        override val digest: String = MessageDigest.getInstance("SHA-256")
            .digest(rows.joinToString("\n").encodeToByteArray()).joinToString("") { "%02x".format(it) }

        override fun records(): Sequence<SourceRecord> = sequence {
            for ((index, row) in rows.withIndex()) {
                if (index == abortAt) throw BlfException(ErrorCode.SOURCE_UNAVAILABLE)
                yield(row)
            }
        }
    }
}
