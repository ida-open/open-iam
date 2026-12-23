package io.github.pt9912.openiam.blf.model

/**
 * Kennzeichen in `TransactionFailed.cause`: Der `CONFLICT` stammt aus der Pseudonymisierung, vom Anlegen der Zeile des
 * Siegelschlüssels oder von einem Suchschlüssel des Tresors. Beide teilen sich die eine Wiederholung der Mutation
 * (SPEC-237 Nr. 4). Es trägt weder Wert noch Kennung.
 */
class PseudonymConflict : RuntimeException("PSEUDONYM_CONFLICT", null, false, false)
