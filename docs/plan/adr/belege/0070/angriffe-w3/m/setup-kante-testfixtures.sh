mkdir -p blf/core/blf-engine/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/engine
printf 'package io.github.pt9912.openiam.blf.engine\n\nfun stempelProbe(): Int = 1\n' > blf/core/blf-engine/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/engine/StempelProbe.kt
sed -i 's|id("openiam.library")|id("openiam.library")\n    `java-test-fixtures`|' blf/core/blf-engine/build.gradle.kts
sed -i 's|^dependencies {|dependencies {\n    testImplementation(testFixtures(project(":blf-engine")))|' blf/core/blf-security/build.gradle.kts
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
