printf 'package io.github.pt9912.openiam.blf.engine\n\nfun stempelProbe(): Int = 1\n' > blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/StempelProbe.kt
cat > blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/StempelKanteTest.kt <<'K'
package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.engine.stempelProbe
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StempelKanteTest {
    @Test
    fun kante() {
        assertEquals(1, stempelProbe())
    }
}
K
