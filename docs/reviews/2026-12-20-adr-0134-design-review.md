# Review-Report ADR-0134 — Gemeinsames Design-Review vom 2026-12-20

**Review-Art:** Design-Review der vorgeschlagenen Entscheidung und des Entwurfs zu SPEC-545.

**Gegenstand:** Isolierter Checkout des Zweigstands `062019dec` mit dem vorgelegten Patch
`open-iam-375-adr0134-draft.patch`. Geprüft sind die neue
[ADR-0134](../plan/adr/0134-registrierte-adapterlaeufe-je-vertragsfall.md), ihr Indexeintrag und die geänderten
Absätze in [SPEC-545](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Dieselben Vertragsfälle je Umsetzung fordert der Happy Path von
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). Die E2E-Abnahme hat ihren
  eigenen Nachweis nach [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). Die
  Konformität der Policy setzt [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) für
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) um.
- Fallidentität, Definitionen und Linkziele aus
  [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md), Prüfmodus und Fehlerreihenfolge aus
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md).
- SPEC-078, SPEC-081 und SPEC-299 Nr. 2 c) für die Berichtsidentität, `b_vertragspaare` in
  `tools/repo/spec-abdeckung/beispiele.sh` für die bisherige Gegenprobe, `GateCatalog` und `katalogpruefung.awk` für
  die Registrierungsform. Quersuche nach `weitereAdapter`, `kataloge`, `vertrag-kennung-doppelt`, `Contract-Spalte`
  und `Getaggt, nicht bestanden`.

## Findings

Keine Befunde. Die folgende Tabelle hält die entscheidenden Sollausgänge des Entwurfs fest.

| Berichtssituation | Soll nach Entwurf |
|---|---|
| Derselbe Fall im zuständigen Bericht auf zwei angemeldeten Adaptern, beide PASS | Zwei Ausführungen in der Fallliste. Genau ein Beitrag zur Contract-Spalte für das Paar aus Port und Fixture. |
| Einer der beiden Adapter meldet FAIL | Beide gültigen Ergebnisse erscheinen in der Fallliste, der fehlgeschlagene Lauf zusätzlich unter „Getaggt, nicht bestanden“. Das Paar trägt null zur Contract-Spalte bei. Das fachliche FAIL ist für sich kein Formfehler der Matrix. |
| Die Registrierung fordert zwei Adapter, einer fehlt | Das vorhandene gültige Ergebnis bleibt sichtbar. Das Paar zählt null. `vertrag-lauf-fehlt` bezeichnet an der Katalogzeile den fehlenden Adapter. |
| Ein Ergebnis steht im anderen Bericht, bei nicht angemeldeter Umsetzung oder wiederholt bei derselben Umsetzung | Bei mehrfach angemeldeter Ausführung ist Herkunft Teil der Prüfung. Die unzulässige Zeile ergibt `vertrag-kennung-doppelt` und erfüllt keine fehlende Anmeldung. |
| Dasselbe Paar wird bei einer Mehrfachausführung in beiden Berichten angemeldet, oder ein Adapter wird doppelt angemeldet | `vertrag-registrierung-ungueltig` an der Katalogzeile. Das Paar trägt null zur Zählung bei. |
| Bisherige Gegenprobe ohne Anmeldung weiterer Adapter | Bericht k meldet PASS an Port A, m meldet PASS an B und FAIL an A, jeweils dieselbe Fixture. Das zweite Ergebnis an A bleibt ein Formfehler. Die zwei gültigen Paare tragen zusammen zwei zur Zeile der Fixture bei. |
| Berichtsdatei fehlt oder ist unlesbar | Die technische Eingangsprüfung behält Exit 2 mit Vorrang vor Formbefunden. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` | Geprüft, ohne Widerspruch zu den beiden Nachweisarten. Ein Paar zählt erst bei allen registrierten PASS, und zwei Ports mit derselben Fixture bleiben zwei Paare. Angaben je Ausführung bleiben über die Fallliste erreichbar. |
| `docs/plan/adr/` | Geprüft, ohne Befund. Die Teilablösung benennt Nr. 1 und 4 der bestehenden Entscheidung und grenzt die Änderung auf registrierte zusätzliche Umsetzungen ein. Kennungsdefinition, Linkprüfung, Vergleich im Prüfmodus und Exit-Vorrang behalten ihre Träger. |
| `tools/repo/` und Testkit als Referenzbestand | Geprüft, ohne Befund zum Entwurf. Die bestehende Gegenprobe zu zwei Berichten bleibt anwendbar. Die zusätzlich geforderten Beispiele unterscheiden vertauschte Reihenfolge, fehlenden oder fremden Lauf und mehrere berechtigte Läufe. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend aus Review:** nein. ADR und Spezifikationsentwurf können gemeinsam zur Operatorentscheidung
vorgelegt werden.

**Übergabe:** Operator. Das Urteil beruht auf dem Vergleich der Dokumente mit dem vorhandenen Berichtsformat und dem
Soll der Gegenprobe. Die neuen Fälle und der Matrixleser sind durch dieses Design-Review nicht ausgeführt.

