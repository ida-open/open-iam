# Review: Nachtrag „Nachverifikation“ zu wave-009-spec-review — 2026-12-02

**Reviewer hat nicht gebaut.** Der Abschnitt wurde von einem planner-Subagenten von w2 geschrieben (Commit `ee0bdb0`);
dieser Lauf hat nichts davon erstellt und in einem frischen Kontext gelesen. Rolle: Reviewer
(`.harness/skills/reviewer.md`, Version 8). Geprüft wird gegen Plan, Entscheidungen und Hard Rules, nicht gegen die DoD.
Kein `make gates`; `make docs-check-host` ist für diese Datei im Arbeitsbaum zu fahren.

**Gegenstand:** Abschnitt „Nachtrag (Nachverifikation)“ samt „Paarungen“, „HIGH-Auflösung in `slice-031`“ und „Zuordnung
Teil → Welle“ in
[wave-009-spec-review-results.md](../plan/planning/done/wave-009-spec-review-results.md) (Zeilen 158 bis 289).

**Eingang:** die Nacharbeitsliste vom 2026-12-02 (entfernt; ihr Stand: die
[Inventur](2026-12-03-nacharbeit-inventur.md); Zeilen zu 014 bis 017 und 031, Paket P1, P2), die fünf Berichte
[slice-014](2026-12-02-slice-014-verifikation.md), [slice-015](2026-12-02-slice-015-verifikation.md),
[slice-016](2026-12-02-slice-016-verifikation.md), [slice-017](2026-12-02-slice-017-verifikation.md),
[slice-031](2026-12-02-slice-031-verifikation.md), `AGENTS.md` §3.7, die Baseline-Module 4, 5 und 6.

## Urteil

Der Nachtrag ist in der Zählung und bei den HIGH richtig und in der Form sauber. Seine Schwäche liegt bei dem, was er
als „Träger“ oder „Satz“ führt, obwohl noch kein Artefakt trägt: kein HIGH, vier MEDIUM, fünf LOW, drei INFO.

## Zählung

| Prüfung | Ergebnis |
|---|---|
| (a) 53 Einheiten, je ein Ausgang | Summe stimmt (10 + 5 + 5 + 18 + 10 + 5); jeder Befund der fünf Berichte (10, 11, 9, 10, 13 Einheiten) steht in genau einer Rubrik, eine Ausnahme: L-2 |
| (a) Träger in `open/` | alle fünf Pläne liegen und nennen den Befund (M-1, M-3) |
| (a) akzeptiert | zehn INFO, Begründung trägt und deckt den Bericht; I-1 |
| (b) HIGH in `slice-031` | 29 = 26 + 2 + 1 stimmt mit dem Bericht zu `slice-031`; `slice-034` als Träger belegt |
| (c) Paarungen, Welle-Closure | Folge-Slice und Register stimmen mit den Berichten; ein Satz trägt nicht (M-4) |
| (d) Ausgang „Träger ausstehend“ | kein Ausgang der geschlossenen Menge (M-1) |
| (e) Archive, Konjunktiv, Chronik | keine Archivänderung; drei Zeitwörter (L-5) |
| (f) Kennungen, Zeilen | `LH-*`, `ADR-*`, `MR-*` als Link, keine Zeile über 120; `slice-*` ohne Link, wie im Bestand |

## Findings

### HIGH

Keine.

### MEDIUM

**M-1 · „Träger ausstehend“ ist ein sechster Ausgang ohne Artefakt**
- quelle: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken;
  `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang
- pfad: [Ergebnisnotiz](../plan/planning/done/wave-009-spec-review-results.md) ·
  „Offen, Träger ausstehend (Slice noch nicht geschnitten“
- befund: Ein Befund hat einen Ausgang aus einer geschlossenen Menge, und „offen“ heißt „wenigstens ein Slice in
  `open/`“. Die fünf Einheiten (014 V-6, 017 V-3, 017 V-10, 031 N-L-3, die Gruppe 031 N-M-3 und weitere) tragen als
  Träger ein „Paket“ einer Liste in `docs/plan/planning/`, kein Artefakt des Lifecycles, Registers oder einer ADR.
- failure-szenario: Fällt die Liste weg oder bleibt Paket P2, P6 oder P7 ungeschnitten, steht der Widerspruch M-3 zu
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) nirgends mehr als offener Punkt; die
  Lücke ist an der Form nicht erkennbar, weil sie wie ein Ausgang heißt. P6 und P7 sind ein neuer Slice je Befund,
  schneidbar ohne Wartebedingung; der Zustand ist eine Lücke, kein dritter Ausgang.
- verifizierbar: nein · klasse: Ausgang außerhalb der geschlossenen Menge

**M-2 · „Nachtrag mit Satz“ trägt bei 016 V-2 ausstehende Arbeit**
- quelle: Baseline-Regelwerk `modul-06-roadmap.md` §Beobachtungs-Register
- pfad: Ergebnisnotiz · „Zwölf von fünfzehn Finding-Klassen des Laufs stehen nicht im Register;
  das Nachziehen ist Paket P1“
- befund: Der Satz verschiebt die Arbeit („liegt im Register, nicht in dieser Notiz“), sie ist nicht getan: Unter
  `docs/plan/planning/observations/BEO-ALL/` liegt kein Verzeichnis zu „Abschließende Liste unvollständig“ oder
  „Prüfumfang eines Gates kleiner als die Zusage“. Der Zustand gleicht dem Ausgang aus M-1, steht aber in der Rubrik
  „Nachtrag“.
- failure-szenario: Die zwölf Klassen zählen bei Wiederauftreten von null; die Rubrik meldet sie als erledigt.
- verifizierbar: ja (Verzeichnis-Listing) · klasse: ausstehende Arbeit unter Erledigt-Rubrik

**M-3 · „Gates, Release, Lieferkette“ trägt wave-008 nicht**
- quelle: Baseline-Regelwerk `modul-05-planning-harness.md` (Träger ist Slice oder Carveout)
- pfad: Ergebnisnotiz · „das trägt den Teil „Gates, Release, Lieferkette“ dort“
- befund: Die Roadmap führt `threat-model-check`, `dependency-check`, `library-first-e2e`,
  `release-evidence-check` unter keiner Welle (Suche in `roadmap.md`: kein Treffer; die Zeile von `wave-008-release`
  nennt nur BOMs, Publikation, ABI-Vergleich, SBOM, Lieferkette); der Nachtrag übernimmt die Aussage aus dem Bericht
  zu `slice-016` (V-8) ungeprüft.
  Eine Welle ist kein Träger, und die MEDIUM des Teils (016 M-1 bis M-5, M-8 bis M-10; 017 M-1, M-4; 031 N-M-3, N-M-9)
  betreffen Festlegungen in `spec/`, nicht die Lieferung der Gates. Der Nachtrag führt N-M-3 und N-M-9 zugleich als
  „ausstehend“, also als ohne Zuordnung.
- failure-szenario: Die Closure von `wave-008-release` gilt als Träger, ohne dass ein Plan die Befunde nennt.
- verifizierbar: ja (`grep` in der Roadmap) · klasse: Zuordnung aus Bericht übernommen, nicht gegen die Quelle gehalten

**M-4 · „Die Lücken selbst sind durch die Korrekturen geschlossen“ ist zu weit**
- quelle: Bericht zu `slice-031` (Abschnitt „Die drei Paarungen“, M-1); `AGENTS.md` §3.7 (beschreibt, was da ist)
- pfad: Ergebnisnotiz · „Die Lücken selbst sind durch die Korrekturen geschlossen“
- befund: Der Satz gilt für die Einträge zu `slice-014` bis `slice-017`. Der Eintrag zu `slice-031` nennt als Spec-Lücke
  die Objektklassen neuer LDAP-Einträge (`slice-032`); der Plan liegt in `open/`, die Lücke ist offen. Der Bericht zu
  `slice-031` sagt zur Anker-Paarung allein „nicht getragen“.
- failure-szenario: Die Closure liest die fünf Paarungen als Mangel der Form und lässt eine offene Spec-Lücke ungezählt.
- verifizierbar: ja · klasse: Aussage über den Bericht hinaus

### LOW

**L-1 · Stand der Pläne falsch beschrieben.** Der Satz „der Plan nennt den Befund noch nicht; die Erweiterung ist Paket
P2“ gilt am Stand des Nachtrags nicht: Commit `a702f6d` (09:24) trägt die Befunde in `slice-009`, `slice-051`,
`slice-060`, `slice-065` und `slice-069` ein, der Nachtrag (`ee0bdb0`, 09:26) folgt zwei Minuten später. Die Einheit ist
ein Träger, die Begründung dazu ist falsch und in Zeitform („noch nicht“). quelle: `AGENTS.md` §3.7 · klasse: Zustand
statt Zustandsaussage.

**L-2 · `slice-015` V-9 trägt zwei Ausgänge.** Die Einheit steht bei „Träger in `open/`“ (M-6, N-M-8) und mit N-I-2
bei „Träger ausstehend“. Die Gruppe „031 N-M-3, N-M-9, N-M-10, N-I-1“ zählt als eine Einheit; die Summe 53 hängt an
dieser Gruppierung. quelle: Baseline-Regelwerk `modul-05-planning-harness.md` (genau ein Ausgang) ·
klasse: Doppelzählung.

**L-3 · Rubrik weicht von der Liste ab.** Die Liste führt die Paarungs-Einheiten 014 V-3, 015 V-1, 016 V-4, 017 V-5 als
„nur benennen (nicht nachholbar)“ (Z-15, Z-19, Z-32, Z-40); der Nachtrag führt sie als „Nachtrag mit Satz“ und holt die
Prüfung nach. Der Nachtrag ist die bessere Form, aber er sagt es nicht. Zugleich fehlen 014 V-3 und 017 V-5 in der
Liste „Lerneintrag ohne `LH-*`-Kennung“ unter „nicht nachholbar“, auf die der Paarungs-Absatz verweist. klasse: Rubrik
und Quelle ohne Vermerk verschieden.

**L-4 · Pakete als Adresse.** „Paket P1, P2, P6, P7“ und „E4“ lösen nur in der Liste auf, die nicht im Lifecycle liegt
und im Nachtrag als Pfad in Backticks, ohne Link, steht. Der Verweis hat keinen Vermerk, dass er mit der Liste
verfällt. quelle: Baseline-Regelwerk `modul-04-adrs.md` §Nachzug ist keine Überschreibung.

**L-5 · Zeitwörter.** „inzwischen vollständig behoben“, „am selben Tag nach der Notiz“, „noch nicht geschnitten“
erzählen den Vorgang statt den Zustand (`AGENTS.md` §3.7, Zustandsfelder). Ein Konjunktiv über eine verworfene
Alternative steht nicht darin.

### INFO

- I-1: Alle zehn akzeptierten Einheiten sind INFO der Berichte; die Gründe decken sich mit den Berichten. Die Annahme
  trifft der Planner ohne Re-Evaluierungs-Trigger; bei INFO genügt das.
- I-2: Die HIGH-Zählung (b) bestätigt sich: 4 + 8 + 14 + 3; 014 H-4 bleibt offen, Träger `slice-009` ohne
  Verantwortlichen, wie Bericht und Nachtrag sagen.
- I-3: Für 014 H-4 sagt der Nachtrag „getragen“ und führt N-L-2 (`SPEC-356` Nr. 3 f)) bei `slice-009` als Träger;
  das stimmt, seit `a702f6d` `SPEC-356` in den Spec-Stellen des Plans steht.

## Geprüft, ohne Befund

- `docs/plan/planning/done/wave-009-spec-review-results.md` Zeilen 158 bis 289: keine Zeile über 120 Zeichen; keine
  Kennung `LH-*`, `ADR-*`, `MR-*` ohne Link; keine Archivdatei geändert (Commit `ee0bdb0` berührt allein diese Datei).
- Paarungen: Folge-Slice und Register stimmen mit allen fünf Berichten.
- HIGH-Zählung und Verweis auf `slice-034`.
- Träger in `open/`: `slice-009`, `slice-051`, `slice-060`, `slice-065`, `slice-069` liegen und nennen den Befund;
  `slice-018`, `slice-032` liegen.
- „Ausstehend“ ohne Träger bestätigt: kein Plan nennt `X-1` oder „Teilweise ausgeführt“.

## Nicht geprüft

- Der Inhalt der Berichte selbst (Verifier-Aufgabe); nur ihre Zuordnung zu den Ausgängen.
- Die Roadmap-Zeilen von `wave-003-persistenz` bis `wave-007-kompositionen` auf „liest vor dem Bauen“.
