# Welle wave-001-geruest-und-gates: Gerüst, Gates und Messung vor dem Bau

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt flach unter `docs/plan/planning/`; bei
Closure wandert sie per `git mv` nach `done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld.

**Zielmeilenstein:** M1.

**Verantwortlich:** — (noch nicht benannt). **Datum:** 2026-11-28.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Nach dieser Welle bauen alle Sessions auf demselben Modulgerüst, `make gates` weist verbotene Abhängigkeiten und
Inline-Suppression ab, und vor dem ersten Baustein von Persistenz und Audit ist gemessen, ob die Leistungs- und
Skalierungszusagen ([LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) tragen.

Beobachtungs-Register bei der Eröffnung gesichtet: ein Eintrag, `BEO-ALL/urheberregeln-oeffnen-ketten` (1×). Er
berührt den Messgegenstand von `slice-001` und steht dort als Risiko; die Schwelle erreicht er mit dieser Welle nicht.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- Auf `main` trägt [`spec/lastenheft.md`](../../../spec/lastenheft.md) mindestens die Version 0.75.0; Spezifikation
  und Sicht, darunter die Modulmatrizen (`SPEC-107`, `SPEC-110`), gehören zu diesem Stand.

Die Slices haben eigene Start-Trigger (jeweils dort §4): `slice-001` braucht allein diesen Stand, `slice-003` zusätzlich
die Annahme der ADRs, die das Gerüst tragen, `slice-004` und `slice-005` den Abschluss von `slice-003`, `slice-045` die
Annahme von [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `slice-046` den Abschluss von `slice-045`
und `slice-004`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- Auf einem frischen Klon ohne Netz (nach dem Holen der gepinnten Images und Abhängigkeiten) ist `make gates` grün und
  führt dabei `make test`, `make architecture-check`, `make architecture-fixtures` und `make solid-check` aus; keines
  davon ruht unter einem Carveout.
- Zwei Klone auf demselben Rechner fahren gleichzeitig `make gates`, ohne einander zu stören (keine festen Container-,
  Netz- oder Volume-Namen).
- Die Messberichte aus `slice-001` und `slice-036` liegen vor, und jede Zusage, die nach ihm nicht hält, hat eine
  entschiedene Folge auf
  `main`: ADR auf `Accepted`, geänderte Anforderung oder Carveout.
- Kennt das Makefile `make gates-full`, ist es auf demselben frischen Klon grün: Jede gestempelte Einheit läuft, und
  kein passender Stempel steht einem roten Ergebnis gegenüber
  ([ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8).
- Closure-Notiz `wave-001-geruest-und-gates-results.md` liegt in `done/`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

| Slice | Titel | Bezug |
|---|---|---|
| slice-001 | Prototyp zur Leistung von Autorisierung und Audit-Kette | [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance), [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), [LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) |
| slice-036 | Latenzen von Autorisierung und Audit im Lastprofil | [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance), [LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) |
| slice-003 | Build-Gerüst der Module und `make test` | [LH-FA-16](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom), [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-RB-01](../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) |
| slice-004 | Architektur-Gate `make architecture-check` | [LH-FA-20](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| slice-005 | Suppression- und SOLID-Gate `make solid-check` | [LH-FA-20](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| slice-047 | Architektur-Gate allein mit a-check | [LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| slice-045 | Stempel für die Test-Tasks mit `make stempel-check` und `make gates-full` | [LH-QA-20](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme); [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| slice-046 | Stempel für `architecture-check` und je Fixture von `architecture-fixtures` | [LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung); [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: `wave-002-ports` (Modulgerüst, Gates und die Entscheidungen aus der Messung können die Port-Verträge
  ändern).
- Wird blockiert von: keiner Welle.
- Innerhalb der Welle: `slice-004` und `slice-005` setzen das Gerüst aus `slice-003` voraus; `slice-001` läuft
  unabhängig daneben. `slice-045` wartet auf die Annahme von
  [ADR-0070](../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `slice-046` zusätzlich auf `slice-004`; wird die
  ADR abgelehnt, gehen beide ohne Arbeit nach `done/` (Gegenstand entfallen), und die Welle schließt ohne sie.
- [ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0045](../adr/0045-aenderungen-zu-eigenen-gunsten.md) bleiben `Proposed`, bis der Messbericht vorliegt; danach
  wäre eine Korrektur nur als Folge-ADR möglich.
- Wer die Modulmatrix ändert, ändert Gerüst (`slice-003`) und Regeln (`slice-004`).
- `slice-047` startet mit der Annahme von [ADR-0069](../adr/0069-a-check-allein-als-architektur-pruefer.md) und
  entfernt den Ausnahmevertrag aus `slice-004`; `slice-005` trägt ihn für `solid-check` selbst und startet nach
  `slice-047`. Die Stempel der Beispiele folgen in `slice-046`.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Port-Signaturen, Typregistratur, Port-Contract-Fixtures und `make contract-test`: `wave-002-ports`.
- Fachlogik und Adapter: spätere Wellen der Roadmap.
- ABI-Vergleich, Publikation, BOM-Inhalt, SBOM und Lieferketten-Gates: `wave-008-release`; es gibt noch keinen
  freigegebenen Stand und keinen Release-Kandidaten.
- Das Release-Gate `make performance-test`: `slice-001` misst an einem Prototyp, der verworfen wird.
- Änderungen an Lastenheft oder Spezifikation: eigene, reviewte Änderungen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Offen; Ergebnis und Zeiger auf das Beobachtungs-Register entstehen bei der Closure.
