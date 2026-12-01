package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TransactionFailed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.sql.SQLException

class PostgresUnitOfWorkTest {
    @Test
    fun `Konflikte und gleichzeitiges Anlegen desselben Schluessels sind CONFLICT, anderes UNAVAILABLE`() {
        val kinds = listOf("40001", "40P01", "55P03", "23505", "08006", "23503", null).map { state ->
            PostgresUnitOfWork.classify(SQLException("probe", state)).kind
        }
        assertEquals(
            List(4) { TransactionFailed.Kind.CONFLICT } + List(3) { TransactionFailed.Kind.UNAVAILABLE },
            kinds,
        )
    }
}
