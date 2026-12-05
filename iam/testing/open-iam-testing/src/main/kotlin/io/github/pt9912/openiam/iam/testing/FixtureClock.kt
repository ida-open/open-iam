package io.github.pt9912.openiam.iam.testing

import java.time.Instant

/**
 * Die Uhr der Fixture (SPEC-299 Nr. 2 d) (2) c)): [setNow] stellt die Uhr, die der Adapter als `Clock` liest
 * (SPEC-315 Nr. 7), auf [at], auch auf einen früheren Zeitpunkt. Sie läuft nie von selbst; `reset` stellt sie auf
 * [FIXED_NOW].
 */
interface FixtureClock {
    fun setNow(at: Instant)
}
