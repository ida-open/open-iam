# Verifikations-Bericht: slice-077 (Sicht: Verlinkung der Kennungen) — 2026-12-02

**Vorbehalt.** Der Auftraggeber (Maschine w3) hat slice-077 weder gebaut (w2) noch reviewt (w1). Er hat slice-076
reviewt, auf dem die Verlinkung aufbaut. Alle Zahlen sind mit eigenen Einmal-Skripten gegen die Datei gezählt
(Scratchpad, nicht im Repo), nicht gegen die Behauptung des Plans.

**Gegenstand:** `docs/plan/planning/in-progress/slice-077-sicht-verlinkung-der-kennungen.md` §2, Stand `6effbe8`
(detached auf origin/main). Vorstand der Sicht: `66be183^`.
**Frage:** Bauen wir es richtig, gegen Plan und DoD (nicht: das Richtige; nicht: Diff-Review).

## Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check` | Exit 0, 1 s, 591 Dateien, 0 Befunde |
| `make gates` | Exit 0, 53 s |
| Durchstich-Targets | nicht verlangt: der Diff berührt nur `spec/architecture.md` und Markdown (`git diff --name-only 66be183^..HEAD`: Sicht, Plan, Review) |

## DoD und Prüfaufträge

| # | Punkt | Befund |
|---|---|---|
| 1 | Jede `SPEC-*`/`ARC-*`-Nennung außerhalb der Diagramme verlinkt | bestätigt. Ungelinkt außerhalb der Fences: 116 Treffer, davon 108 Definitionen (ID-Zelle mit Sprungmarke bzw. `### ARC-…`-Überschrift), 4 Nennungen `ARC-020`, `-021`, `-065`, `-068` (Z. 282, „nicht vergeben“) und 4 in zwei Pfeilketten in Inline-Code (Z. 1592, 1595). Sonst 0. Die Ausnahmen stimmen. |
| 2 | 108 Sprungmarken; `ARC`-Nennungen verlinkt | bestätigt. 108 verschiedene `<a id="arc-…">` = 108 verschiedene Definitionen (99 Tabellen-ID-Zellen, 9 eigene Zeilen vor `### ARC-041` bis `-048`, `-069`); keine Definition ohne Marke, keine Marke ohne Definition; 634 ARC-Links, 0 mit falschem oder fehlendem Ziel. |
| 3 | Gate erzwingt, oder die Notiz begründet | teilweise, wie geplant. Mutationen auf Wegwerfkopie (Baum per `git ls-files`, Basis grün): Anker um ein Zeichen gekürzt: rot (`anchor-missing`); Sprungmarke `arc-041` entfernt: rot (2 Befunde); SPEC-Link auf einen anderen vorhandenen Abschnitt und ARC-Link auf andere vorhandene Marke gebogen: grün. Die Grenze in §3/§6/§7 (Existenz ja, Zuordnung nein, Tabellen-Kennungen eingeschlossen) stimmt. Die Begründung samt Entscheidung über eine Prüfung im Gate steht erst in der Closure-Notiz (offen, §5 verlangt sie). |
| 4 | Zuordnung Link ↔ Kennung | bestätigt. 1276 Links (642 SPEC, 634 ARC; 296 Kennungen). 623 SPEC-Links auf `### SPEC-n — …`: Anker beginnt jeweils mit der eigenen Kennung (Vollabgleich, 0 Fehlzuordnungen). 18 Links auf 13 Tabellen-Kennungen (`009`, `019`, `030`, `031`, `036`, `044`, `045`, `047`, `166`, `207`, `213`, `247`, `259`): je eine Tabellenzeile im Abschnitt, auf den der Anker zeigt. Dazu 32 Stichproben (Satz der Sicht neben Titel der Spec) von Hand: kein Fund. |
| 5 | Textgleichheit | bestätigt. Nach Entfernen von Link-Syntax, `<a id>` und den 20 Absätzen „Spezifikation zum Diagramm“ sind Alt und Neu wortgleich (25231 Wörter); 45 Mermaid-Blöcke byte-gleich. |
| 6 | Fünf Diagramme (F-1) | bestätigt. 45 Diagramme: 24 mit Links im Text darunter, 20 mit Zeile „Spezifikation zum Diagramm“, 1 ohne (Parität der Kompositionen, Z. 805). Die fünf nachgezogenen passen zum Inhalt: Datenfluss `SPEC-112` (zeigt DF-01 bis DF-24 ohne DF-12 bis -16; `SPEC-115` fehlt zu Recht), Lebenszyklus-Fluss `SPEC-224`, `-225`, `-226`, Zugriffsanfrage Zustandsmaschine und Sequenz `SPEC-310`, `-425`, Publikations- und Testgrenze `SPEC-102`. §3 sagt „fünf … ein Diagramm“; „sechs“ kommt im Plan nicht mehr vor. |
| 7 | Sicht-Stratum | bestätigt. In den hinzugefügten Zeilen keine Welle, kein Slice, kein Hash, keine ADR, kein „muss“/„darf nicht“/„soll“. |
| 8 | Kein Eingriff | bestätigt. Geändert sind nur Sicht, Plan und Review-Report; Spezifikation, Lastenheft, `.d-check.yml` und Diagramme unberührt. |
| 9 | Review und F-1 bis F-3 | bestätigt. Report liegt vor (0 HIGH, 2 MEDIUM, 1 LOW, 2 INFO). F-1: eingearbeitet (siehe 6). F-2: §6 Risiko 3 und §3 nennen die Grenze (Umbenennung rot, Fehlzuordnung grün), deckt sich mit der Mutation. F-3: Abweichungen in §3 markiert, „632 Umbrüche“ durch Zählregel ersetzt. Ausgänge der §6-Risiken stehen noch auf „bei Closure“ (offen, Closure-Zeit). |
| 10 | Beobachtungs-Register | keine Lücke des Slice. `BEO-ALL/umschnitt-verliert-entschiedenes` steht auf `offen` (Belege slice-015, slice-076); §8 überträgt das Ergebnis ausdrücklich der Closure. Die drei Liefer-Punkte von `slice-025` (Herkunftstabelle in slice-076 §3) finden sich in §2 wieder, also kein Verlust zu melden. Offener Punkt der Closure. |
| 11 | Doku-Update `docs/user/` | Begründung trägt. Der Diff berührt keinen öffentlichen Vertrag; slice-076 begründete denselben Fall gleich. Abhaken mit diesem Grund bleibt Closure-Handlung. |

## Findings

| ID | Kategorie | Befund |
|---|---|---|
| V-1 | LOW | Zählregel in §3: „69 Zeilen die Absätze unter den Diagrammen“ hält gegen den Stand nicht; die 20 Absätze haben 75 Zeilen. Die Summe +314 stimmt (2814 − 2500), der Rest „+207“ ist damit um 6 zu hoch. Weder Link- noch Textaussagen betroffen. |
| V-2 | INFO | Die Closure-Pflichten sind offen (Closure-Notiz, Steering-Loop-Eintrag, Register, Ausgänge der §6-Risiken, Folge-Slice-Entscheidung, Abhaken von `docs/user/`). Das ist der erwartete Zustand vor der Closure, kein Verstoß. |
| V-3 | INFO | Kopplung: jede Umbenennung einer `### SPEC-n — …`-Überschrift macht die Sicht rot (gewollt; im Review als I-1 genannt). |

## Grenzen dieser Verifikation

Mermaid ist ungerendert (Blöcke byte-gleich zu slice-076). Der Inhalt der verlinkten Spezifikationsabschnitte wurde
nur im Titel gegen den Satz der Sicht gelesen, nicht Wort für Wort. Zeilenlängen-Risiko (§6 Nr. 1): `docs-check` grün,
103 Zeilen mit einem Wort über der Grenze ausgenommen; die Zahl vor dem Umbau liegt nicht vor.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 1 | 2 |

## Gesamturteil

**DoD bestätigt: ja**, für alle vor der Closure prüfbaren Punkte (Verlinkung, Sprungmarken, Auflösung, Gates, Review
samt Einarbeitung). Offen und nicht bestätigbar vor der Closure sind die Closure-Handlungen aus V-2. V-1 ist vor der
Closure im Plan nachzuziehen.
