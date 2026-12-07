package io.github.pt9912.openiam.iam.testing

/** Wählt die Mittel für denselben Aufbau im angegebenen Mandanten nach SPEC-299 Nr. 2 d) (2) a). */
interface FixtureTenants {
    /** Wählt den Mandanten A oder B; die ursprüngliche Fixture ist für A. */
    fun forTenant(tenantId: String): AccessFixture
}
