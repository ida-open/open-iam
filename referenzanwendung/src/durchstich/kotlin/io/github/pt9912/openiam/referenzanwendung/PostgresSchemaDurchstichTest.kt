package io.github.pt9912.openiam.referenzanwendung

import java.sql.Connection
import java.sql.DriverManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Die Produktdatenbank der Komposition trägt die IAM-Modultabellen und das Command-Schema. */
class PostgresSchemaDurchstichTest {
    /** @spec SPEC-256 Nr. 1 IAM-Modultabellen und Command-Tabelle in PostgreSQL */
    @Test
    fun `Produktdatenbank enthält die IAM-Modultabellen und das Command-Schema`() {
        val expected = listOf(
            "blf_command.created_at:timestamp with time zone",
            "blf_command.created_at_submicro:bigint",
            "iam_account_creation.delivered_id:text",
            "iam_account_creation.marker:text",
            "iam_identity_lifecycle.ever_active:boolean",
            "iam_provisioning_order.desired_version:bigint",
            "iam_role_assignment.live_key:text",
            "iam_target_pair.activation_pending:boolean",
            "iam_target_pair.stable_id:text",
        )
        val url = checkNotNull(System.getProperty("openiam.durchstich.jdbcUrl"))
        DriverManager.getConnection(url).use { connection ->
            val cases = expected.joinToString { "'${it.substringBefore(':')}'" }
            val actual = connection.values(
                "SELECT table_name || '.' || column_name || ':' || data_type FROM information_schema.columns " +
                    "WHERE table_schema = 'public' AND table_name || '.' || column_name IN ($cases) ORDER BY 1",
            )
            assertEquals(expected.sorted(), actual)
            assertEquals(listOf("iam_role_assignment_live_key", "iam_provisioning_order_target_subject_version").sorted(),
                connection.values(
                    "SELECT indexname FROM pg_indexes WHERE schemaname = 'public' AND indexdef LIKE 'CREATE UNIQUE%' " +
                        "AND indexname IN ('iam_role_assignment_live_key', " +
                        "'iam_provisioning_order_target_subject_version') ORDER BY 1",
                ))
        }
    }

    private fun Connection.values(sql: String): List<String> = createStatement().use { statement ->
        statement.executeQuery(sql).use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
    }
}
