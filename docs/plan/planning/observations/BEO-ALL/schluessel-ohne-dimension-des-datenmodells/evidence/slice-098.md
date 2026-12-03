**Vorgang:** slice-098
**Fund:** `SPEC-071` Nr. 3 legte die Ablage unter `release-nachweise/<version>.json` fest; `SPEC-200` und `SPEC-059`
  versionieren BLF und IAM getrennt, und `previousVersion` gehört je Artefakt zu einer Linie. Zwei Linien mit
  gleicher Nummer wählten dieselbe Datei, und die Prüfung der Liste war durch die Nummer der anderen Linie erfüllt.
  Das Review hatte den Schlüssel nicht gegen Linien gelesen. Behoben: Unterverzeichnis je Linie, Fall mit zwei
  Linien in `SC-17`.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-03-slice-098-verifikation.md) V-1.
