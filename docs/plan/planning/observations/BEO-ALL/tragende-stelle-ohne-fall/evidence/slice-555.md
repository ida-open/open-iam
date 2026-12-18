**Vorgang:** slice-555
**Fund:** Vier Sicherungen der Folgeinstanz hielten zunächst ohne Fall: Die Mutation „Bestehen über abgefangene
  Einfügung“ blieb am Ersatz-Speicher ohne eindeutigen Index grün (Spec-Review F-1); die Textform des Folgeschlüssels
  im Nachschritt war nicht an die des Kerns gebunden (F-4); der Mandant in `DISTINCT ON` und `NOT EXISTS` des
  Nachschritts hatte keinen Fall (Code-Review F-4, Verifikation F-4); eine `follow_up_of` ohne `instanceId` setzte
  `start_key` auf SQL-NULL (Code-Review F-3). Geschlossen im Slice: Index samt Abbruchzustand im Ersatz-Speicher,
  Zelle 8 gegen `CanonicalJson`, Zellen 15 und 16 mit je roter Mutation.
**Quelle:** [Spec-Review](../../../../../../reviews/2026-12-18-slice-555-spec.md) F-1, F-4;
  [Code-Review](../../../../../../reviews/2026-12-18-slice-555-code.md) F-3, F-4;
  [Verifikation](../../../../../../reviews/2026-12-18-slice-555-verifikation.md) F-4.
