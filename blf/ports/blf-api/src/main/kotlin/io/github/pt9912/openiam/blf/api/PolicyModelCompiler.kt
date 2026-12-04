package io.github.pt9912.openiam.blf.api

/**
 * Vertrag der Inhaltsprüfung und der Prüffälle eines Berechtigungsmodells (SPEC-388 Nr. 1, SPEC-384 Nr. 3 bis Nr. 5),
 * Umsetzung `blf-policy`. Die Signatur ist eine Lesart von SPEC-388 Nr. 1: Die Zeile nennt Inhalt, keine Form.
 */
interface PolicyModelCompiler {
    /**
     * Inhaltsfehler, Ergebnisse der Prüffälle und rechterelevante Kennungen des Stands [packageRef] im Geltungsraum von
     * [tenantId], gelesen in [tx]. Einen Stand, den es dort nicht gibt, auch einen mit anderem `digest` oder aus einem
     * anderen Mandanten, nennt der Vertrag mit `null`.
     */
    fun check(tx: Transaction, tenantId: TenantId, packageRef: PackageRef): ModelCheckReport?
}
