package io.github.pt9912.openiam.blf.api

/**
 * Driving Port, über den ein Driving Adapter die Abweisung eines gültig authentisierten Aufrufs erfasst, weil der
 * Aussteller nicht für den Mandanten gilt (SPEC-300 Nr. 2 e); Umsetzung `blf-security`). Er nimmt keinen
 * Sicherheitskontext und fügt bis zur Einzelgrenze je Aussteller und Fenster (SPEC-352 Nr. 7) im Audit
 * der Installation `ISSUER_TENANT_REJECTED` an: `actor` aus [issuer] und
 * [principalId], `objectRef` mit `kind` `TENANT` und `id` [tenantId] ohne `version`, `outcome` `REJECTED`, `reasonCode`
 * `ACCESS_DENIED`. [tenantId] fehlt bei einem Wert, der nicht die Form nach SPEC-301 Nr. 1 a) hat; `id` ist dann leer.
 * Darüber zählt der Port die Abweisung für das Sammelereignis. Kein Inhalt eines Tokens wird erfasst.
 *
 * Fehler als [BlfException]: `NOT_INITIALIZED`; `PERSISTENCE_UNAVAILABLE`, wenn sich Ereignis oder Zähler nicht
 * festschreiben lassen; `INSTALLATION_CONFIGURATION_INVALID` ohne `INSTALLATION_ID`.
 */
interface IssuerRejectionPort {
    fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String)
}

/**
 * Driving Port, den der OIDC-Adapter fragt, ob die Kette des Mandanten die abweichende Mindestlänge eines Ausstellers
 * trägt (SPEC-480 Nr. 6 f); Umsetzung `blf-security`). Er nimmt keinen Sicherheitskontext, liest allein die Kette des
 * genannten Mandanten (Online-Speicher und Archiv) und ändert nichts. Wahr, wenn sie ein `SECURITY_POLICY_RELAXED` mit
 * `policyChange.scope` gleich `issuer:<issuer>` und `newValue` gleich [minBits] trägt.
 *
 * Fehler als [BlfException]: `NOT_INITIALIZED`; lässt sich die Kette nicht lesen, `PERSISTENCE_UNAVAILABLE`, nie ein
 * Wert.
 */
interface IssuerKeyRecordPort {
    fun isRecorded(tenantId: TenantId, issuer: String, minBits: Int): Boolean
}
