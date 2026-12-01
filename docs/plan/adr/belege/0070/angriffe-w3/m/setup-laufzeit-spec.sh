cat > blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/StempelSpecTest.kt <<'K'
package io.github.pt9912.openiam.blf.security

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class StempelSpecTest {
    @Test
    fun spec() {
        assertTrue(File("../../../spec/lastenheft.md").readText().contains("LH-QA-19"))
    }
}
K
