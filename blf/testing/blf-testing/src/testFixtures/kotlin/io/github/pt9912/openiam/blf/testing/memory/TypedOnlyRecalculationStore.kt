package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.RecalculationStore

/**
 * Ein Speicher der Aufträge ohne `PortableRecalculationBlocks`: Vermerke führt er allein mit einem `TypedValue` als
 * Ausgangswert (SPEC-441 Nr. 6 i)), und die Engine fällt auf den skalaren Zugang zurück. Er hält denselben Bestand
 * wie [store] und besteht den Vertragslauf von `RecalculationStore`.
 */
class TypedOnlyRecalculationStore(store: RecalculationStore) : RecalculationStore by store
