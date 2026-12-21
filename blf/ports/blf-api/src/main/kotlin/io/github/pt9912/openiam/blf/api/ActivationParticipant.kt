package io.github.pt9912.openiam.blf.api

/** Transaktionale Prozessbeteiligung an der Aktivierung eines Mandantenpakets (SPEC-440 Nr. 6 g)). */
interface ActivationParticipant {
    /** Deklarationen für Übergabe- und Aktivierungsprüfung (SPEC-457 Nr. 3). */
    fun declarations(): ProcessDeclarations

    /** Hält Wirkbeginn und Abbruchentscheidungen im Commit der Aktivierung fest (SPEC-005 Nr. 4 und Nr. 6). */
    fun activated(publication: RegularPublication)
}
