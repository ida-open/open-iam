# Review-Report: slice-123, Zweitlesen — 2026-12-03

**Review-Art:** Spec- und Doku-Diff gegen Plan, Entscheidungen und Hard Rules. Die DoD ist nicht geprüft; das ist die
Frage der Verifikation.

**Vorbehalt:** zweiter Leser einer anderen Maschine als der Bauer (Bauer w2, Leser w3-Subagent in frischem Kontext);
kein Umbau. Keine Einschätzung des Bauers ist ungeprüft übernommen. Gefahren: `make docs-check-host` im Wegwerfbaum (0
Befunde), `uniq -d` auf die Kennungen des Registers (leer), Suche nach ADR-, Slice-, Wellen- und Hash-Nennungen in den
hinzugefügten Zeilen von `spec/` (keine). Nicht gefahren: `make gates`, jede Mutation.

**Gegenstand:** `b442a9ba`, `24546b19`, `96564f73` (liegen auf `origin/main`).

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:**
[LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates), Lastenheft zu Zwischenspeicher
und Offenlegung, [ADR-0086](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md)
(Proposed),
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
Plan slice-123 §6, Roadmap.

---

## Urteil je Commit

- `b442a9ba`: Spec-Straten gewahrt (keine ADR-, Slice-, Wellen- oder Hash-Nennung; Historie-Zeile hat zwei Zellen und
  Datum; Lastenheft unberührt), Register und `previewDigest` konsistent, aber die Zusage „jede Antwort“ hat keinen
  Lastenheft-Anker und nur drei Fälle (M-1, M-3), und der Rest von `THR-083` hat keinen Ausgang (M-2).
- `24546b19`: Orakel von `SEC-102` herstellbar und im Indikativ, fünf Zellen, Historie-Zeile mit zwei Zellen und Datum;
  ohne eigenen Befund, die Reichweite bleibt bei M-1.
- `96564f73`: Der Halbsatz in `wave-006-adapter` trägt Kennung (`THR-084`, reserviert), Trigger (Start des Slice von
  `blf-process-temporal`) und Ausgang, widerspricht dem Plan nicht; die Wellenzeilen sind Tabellenzeilen, das Doku-Gate
  meldet keinen Befund.

## Findings

### HIGH

Keine.

### MEDIUM

**M-1**
- kategorie: MEDIUM
- quelle: Maintainability (Skill: Tragende Stelle ohne Fall; Prüffrage 4)
- pfad: `spec/specification.md` · „Jede Antwort des REST-Driving-Adapters, auch eine Fehlerantwort, trägt
  `Cache-Control: no-store`“ (SPEC-129)
- befund: Die Zusage nennt jede Antwort des Adapters; `SEC-102` prüft drei (Vorschau an O2, `GET /v1/objects/{id}` an
  O2, Fehlerantwort der Vorschau an O1), und das nur in der weiteren Komposition. Fehlt der Kopf an der Antwort von
  `confirm`, der Liste, einer 500 oder einer anderen Route, wird kein Fall rot.
- verifizierbar: ja (Mutation: Kopf an einer Route weglassen, `SEC-102` und `E2E-054` bleiben grün)
- klasse: Allquantor ohne Fall je Gegenstand

**M-2**
- kategorie: MEDIUM
- quelle: Modul 4 §Bedrohung, Grenze, Ausgang;
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
- pfad: `spec/specification.md` · „Nicht verhindert: ein Client oder Zwischenspeicher, der `no-store` missachtet“
  (THR-083)
- befund: `THR-083` steht auf Hoch und trägt einen Rest ohne Ausgang: Für den Rest gibt es keine ADR mit Warum und
  Trigger, und die Hoch-Liste des Release-Gates in der Zeile `wave-008-release` nennt `THR-082`, nicht `THR-083`; kein
  Träger für die Entscheidung des Security Owners zu `residualRisk`. Wahrscheinlich ist die Zeile `THR-048` ebenso
  geführt (auch nicht in der Roadmap), dann ist es ein Muster, kein Einzelfall.
- verifizierbar: nein (Review)
- klasse: Hoch-Zeile mit Rest ohne Träger für die Entscheidung des Security Owners

**M-3**
- kategorie: MEDIUM
- quelle: Maintainability (Skill: Anforderung am falschen Ort; Prüffrage 3),
  [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) (Lesart LF-123-1
  beim Operator)
- pfad: `spec/specification.md` · „sie kann Attributwerte tragen, die nicht bleiben sollen“ (SPEC-129)
- befund: Das Lastenheft sagt weder zu `no-store` noch zu Zwischenspeichern etwas; die Spezifikation macht aus einem
  Kopf an einer Antwort eine Regel für jede Antwort des Adapters (auch Fehler). Ob das eine Präzisierung der
  Offenlegungs-Zusagen oder eine Erweiterung ist, hängt an der Lesart des Operators; als HIGH nicht eingestuft, weil
  die Regel eine technische Festlegung am Transport ist und eine Schutzwirkung vor die Zusage legt.
- verifizierbar: nein
- klasse: Technische Festlegung ohne Anker im Vertrag

### LOW

**L-1**
- kategorie: LOW
- quelle: Maintainability (AGENTS.md §3.7, Aussage gegen die Stelle)
- pfad: `docs/user/autorisierung-einrichten.md` · „jede Antwort der Schnittstelle trägt `Cache-Control: no-store`“
- befund: Im Abschnitt der unbestimmten Werte liest „der Schnittstelle“ sich als die der drei Routen; die Spezifikation
  sagt: des REST-Driving-Adapters, also jede Route.
- verifizierbar: nein
- klasse: Reichweite einer Zusage im Anwendertext enger als in der Spezifikation

### INFO

- **I-1** `SCHEMA_VALIDATION_FAILED` steht in der Fehlertabelle unter `SPEC-010` (SPEC-013 ist `CONNECTOR_RETRYABLE`);
  der Code existiert, Bezug auf SPEC-443 Nr. 1 und SPEC-129 (422) stimmt.
- **I-2** Das Register springt von `THR-083` auf `THR-085`; `THR-084` ist nur in Plan und Roadmap als reserviert
  geführt, ohne Eintrag in `spec/` (Spezifikation darf Roadmap nicht nennen). Wer vor dem Start des Slice von
  `blf-process-temporal` eine neue Kennung zieht, kann `THR-084` belegen.
- **I-3** Mit `THR-082` auf Hoch und
  [ADR-0086](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md) auf Proposed bleibt
  der Weg nach [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) offen; das ist
  so geführt (Träger: Zeile `wave-008-release`, Hoch-Liste nennt `THR-082`). Stufe, Weg, 90 Tage und Release-Gate stehen
  in der ADR wie in
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md);
  keine Person und kein Datum gesetzt, wie dort. Die Annahme liegt beim Operator.

## Geprüft, ohne Befund

- `spec/specification.md` Register `THR-082`, `THR-083`: je sieben Zellen, Stufe Hoch gegen die Begründung (Folge wie
  `THR-079`, Offenlegung wie `THR-048`) vertretbar; `uniq -d` auf `THR|SEC|E2E|PERS-CT|PSEUDO-E2E` leer.
- `SEC-102`: fünf Zellen, Ausgangszustand herstellbar (O1 bis O5, Personen P und Q), Orakel im Indikativ.
- `E2E-054` (b)/(c): `previewDigest` fehlt gleich `SCHEMA_VALIDATION_FAILED`, früherer Digest gleich
  `UNDETERMINED_VALUE_CHANGED`; die Auditierung der Abweisung hält `POL-E2E-044`.
- `previewDigest` in `spec/architecture.md` (Kampagnenstart) und `docs/user/zugriffe-verwalten.md`: andere Ports, keine
  Berührung.
- `spec/architecture.md` Spaltenkopf: nur eine Bedingung ergänzt, keine ADR-Nennung.
- Historie-Zeilen der beiden Spec-Commits: zwei Zellen, Datum.
- Lastenheft: unberührt.
