**Vorgang:** slice-361
**Fund:** Der Satz zum nicht eindeutigen Zieltyp in `SPEC-384` Nr. 2 f) hat zwei Glieder; belegt war allein „`target.*`
  verlangt genau einen“. Mutation V1 (der Anfang von `target.path` ohne `typeId` um den Typ der Ressource erweitert)
  blieb in `blf-policy` und `blf-testing` grün (V-1). Behoben mit Zelle T4 und dem Fall „Weg des Ziels ohne Zieltyp
  beginnt an einem Zieltyp der Regel“ in `feb7c079d`; V1 ist dort rot (`fa49ac998`).
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-13-slice-361-verifikation.md) V-1.
