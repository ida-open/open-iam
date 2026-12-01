mkdir -p docs/probe-res; echo eins > docs/probe-res/probe.txt
printf '\nsourceSets.test { resources.srcDir(rootProject.file("docs/probe-res")) }\n' >> blf/core/blf-security/build.gradle.kts
cat > blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/StempelResTest.kt <<'K'
package io.github.pt9912.openiam.blf.security

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StempelResTest {
    @Test
    fun res() {
        assertEquals("eins", javaClass.getResource("/probe.txt")!!.readText().trim())
    }
}
K
