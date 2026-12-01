echo eins > blf/core/blf-security/NOTIZ.md
cat > blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/StempelNotizTest.kt <<'K'
package io.github.pt9912.openiam.blf.security

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.File

class StempelNotizTest {
    @Test
    fun notiz() {
        assertEquals("eins", File("NOTIZ.md").readText().trim())
    }
}
K
