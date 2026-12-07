package io.github.pt9912.openiam.blf.api

/** Lesende Inhaltsprüfung und Prüffälle eines Berechtigungsmodells (SPEC-388 Nr. 1 c)). */
interface PolicyModelCompiler {
    /**
     * Prüft einen entgegengenommenen Modellstand im Geltungsraum der Transaktion. Fehlt der Stand unter der
     * vollständigen Referenz einschließlich Digest in diesem Raum, liefert die Operation `null`.
     */
    fun check(tx: Transaction, scope: TransactionScope, packageRef: PackageRef): ModelCheckReport?

    /** Prüft die kanonische UTF-8-Form eines Kandidaten im Geltungsraum seiner vorgesehenen Entgegennahme. */
    fun checkCandidate(
        tx: Transaction,
        scope: TransactionScope,
        packageRef: PackageRef,
        canonicalContent: String,
    ): ModelCheckReport
}
