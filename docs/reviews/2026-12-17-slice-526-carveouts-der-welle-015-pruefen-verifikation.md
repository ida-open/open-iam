# Verifikation zu Slice 526 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Plan (Rolle Verifier).

**Gegenstand:** `slice-526` (Carveout-Audit von `wave-015-restabdeckung`), Commits `b3d79d20c` (Plan) und
`ca1a5c7ef` (Akten, Index, §7); am Plan ändern außerdem `89d318062` (Kästchen der Paarungen) und die reinen Moves.
Prüfstand: `main` auf `3d53d788d`. Geprüfter Stand des Audits: `69a700f04`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan slice-526 §1 bis §8, besonders DoD (§2), Datei-Tabelle (§3) und Auditblock (§7).
- Die Akten CO-002 und CO-008, der Carveout-Index `docs/plan/carveouts/README.md` und `docs/plan/carveouts/done/`.
- Die Ergebnisnotiz `wave-015-restabdeckung-results.md` §Trigger-Audit.
- [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md).
- `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Carveout-Audit-Slice und §Ziel-Form: Carveout.
- `AGENTS.md` §3.3, §3.7 und §6.

**Selbst gefahrene Sensoren** (nachgerechnet, nicht aus §7 übernommen):

- **49 Kennungen in CO-008:** `grep -cE '^\| R-[0-9]+b? \|'` über die Akte ergibt 49 Zeilen (R-1 bis R-46 mit
  Lücken, dazu R-6b, R-10b, R-14b, R-31b, R-34b, R-41b), keine Dublette. Bestätigt.
- **Code nur in `blf-persistence-postgresql`:** Die im Auftrag genannte Basis `3fc7ea0d2` ist nicht die Eröffnung der
  Welle, sondern der Move von slice-350 nach `done/`; `git diff --stat 3fc7ea0d2..69a700f04 -- '*.kt'` ist leer.
  Eröffnet wurde die Welle mit `2109e4222` (slice-489, erste Datei `wave-015-restabdeckung.md`). Die Diffs
  `2109e4222..69a700f04`, `2109e4222^..69a700f04` und `ada0ed7ed..69a700f04` (Basis des Plans, letzter Audit)
  ergeben dieselben 30 Kotlin-Dateien, alle unter `blf/adapters/driven/blf-persistence-postgresql/`, 17 davon unter
  `src/main`. `git log ada0ed7ed..69a700f04 -- '*.kt'` nennt allein drei Commits von slice-350. Außerhalb von
  Dokumenten und `stempel/` ändern sich nur `.d-check.yml`, Werkzeuge der Abdeckung unter `tools/repo/` und ein
  Beleg `docs/plan/adr/belege/0116/KlassenAbdeckung.java`; kein `.kts`, kein `.sql`. Bestätigt.
- **R-7 als einzige Zeile in `blf-persistence-postgresql`:** `grep persistence` über die 49 Zeilen trifft allein R-7,
  Folge-Spalte „aufgelöst mit `slice-059`“. Der Diff ändert `PostgresStores.kt`, die Code-Stelle von R-7; das berührt
  keinen offenen Punkt. Die Klassen aus R-46 (`blf-engine`, `blf-catalog`, `blf-process`) ändert der Diff nicht.
- **Kein Folge-Slice eines offenen Punkts neu in `done/`:** `ls docs/plan/planning/*/slice-<N>-*` je Träger der
  24 offenen Zeilen und von CO-002: in `open/` 057, 073, 246, 247, 250, 296, 297, 354, 381, 488; in `in-progress/`
  454; in `done/` 055, 062, 118, 125, 141, 145, 152, 244, 300, 310. Neu nach `done/` gekommen sind seit `ada0ed7ed`
  (`git diff --name-status -M`, Quelle außerhalb von `done/` bzw. neu angelegt): slice-350, slice-485 und
  slice-489 bis slice-492. Keiner davon ist Träger eines offenen Punkts. Die zehn Träger in `done/` lagen dort schon
  vor dem letzten Audit. Bestätigt.
- **slice-250, slice-454, slice-488:** slice-250 in `open/`, slice-454 in `in-progress/`, slice-488 in `open/`, wie
  §7, die Akten und die Ergebnisnotiz sagen. slice-454 hat seit `ada0ed7ed` nur Verweis-Nachzüge der Archivierung von
  wave-011 erhalten.
- **Prüfdatum 2026-12-17:** `**Letzte Prüfung:** 2026-12-17.` in CO-002 Z. 5 und CO-008 Z. 5; beide Zeilen der
  Index-Tabelle tragen 2026-12-17. Beide Akten tragen eine neue Auditzeile vom 2026-12-17 mit Link auf slice-526 §7.
- **Index:** zwei aktive Akten, sechs aufgelöste (CO-001, CO-003 bis CO-007), deckungsgleich mit `ls` der Verzeichnisse
  `docs/plan/carveouts/` und `docs/plan/carveouts/done/`.
- **Auditblock in der Ergebnisnotiz:** `done/wave-015-restabdeckung-results.md` §Trigger-Audit trägt auf `3d53d788d`
  den Block mit beiden Akten, inhaltlich gleich §7; die Welle liegt noch in `docs/plan/planning/`, also vor dem Move.
- **`make stempel-check`** ohne Docker auf `3d53d788d`: Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49
  stempelbaren Einheiten übernommen, die zwei übrigen als Stichprobe gewählt; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel genannt.

Nicht selbst gefahren: `make gates` (Closure, laut Auftrag nicht in diesem Lauf). E2E entfällt: Der Diff des Slice
ändert allein Dokumente unter `docs/plan/`, keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | siehe unten | Modul 7 | slice-526 §7 | ja | Träger als Slice behauptet |
| F-2 | INFO | siehe unten | Modul 7 | CO-008 R-14, R-31b | ja | aufgelöster Punkt offen geführt |

Quelle beider Findings: `v7.0.0` · `regelwerk/modul-07-carveouts.md` §Carveout-Audit-Slice und §Regeln gegen typische
Fehlannahmen („Folge-Slice mit ID“).

**F-1 (LOW).** §7 sagt zu CO-008: „die Träger stehen in `open/` und Slice 454 in `in-progress/`“. Neun offene Zeilen
nennen keinen Slice, sondern eine Roadmap-Zeile oder die Anschlussbedingungen der Kernwelle: R-6b, R-19, R-34b, R-37,
R-39, R-40, R-41b, R-44, R-45 (R-6b, R-34b und R-41b mit „kein Slice“). Für sie stimmt der Satz nicht; ihr Träger ist
eine Welle, kein Slice. Die Ergebnisnotiz der Welle übernimmt den Satz nicht. Verifizierbar per
`awk -F'|'` über die Folge-Spalte: Zeilen ohne „aufgelöst“ und ohne `slice-`/`Slice `-Bezug. Kein Gate prüft das.

**F-2 (INFO).** R-14 nennt in der Abweichung „aufgelöst für `validFrom` …, Rest als R-14b“, R-14b ist aufgelöst mit
`slice-071`; R-31b sagt „slice-244 belegt die Auflösung“. Beide Folge-Spalten beginnen nicht mit „aufgelöst mit“,
beide Träger liegen schon vor dem letzten Audit in `done/`. Das Audit zählt sie unter den 49 Kennungen ohne
Unterscheidung. Nicht neu in dieser Welle, betrifft nicht den Ausgang „weiter aktiv“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD 1: Prüfstand, Trigger und Träger je Akte | geprüft, ohne Befund außer F-1 |
| DoD 1: gleiches Prüfdatum in Akten und Index | geprüft, ohne Befund |
| DoD 2: Statusausgang je Akte, Auditblock in §7 | geprüft, ohne Befund |
| DoD 3: Auditblock in der Ergebnisnotiz vor dem Move | geprüft, ohne Befund |
| CO-002: Trigger 3 nicht eingetreten | geprüft, ohne Befund (Connector im Diff unberührt) |
| CO-008: R-46 Starttrigger vs. Auflösung | geprüft, ohne Befund (`wave-004-kern` offen) |
| Modul 7: Status-Übergänge, Datum ≤ heute | geprüft, ohne Befund |
| Modul 7: Akten > 2 Wellen aktiv ausdrücklich bestätigt | geprüft, ohne Befund |
| Modul 7: Akte mit eingetretenem Trigger nach `done/` | geprüft, ohne Befund (keiner eingetreten) |
| Modul 7: Gate-Ausnahme mit `CO-*` im Output | entfällt; keine Akte nimmt ein Gate aus |
| DoD gegen „Ausdrücklich NICHT“ | geprüft, ohne Befund |
| Plan §3 gegen Diff von `ca1a5c7ef` | geprüft, ohne Befund (drei Dateien plus Plan) |
| §6: Ausgang je Risiko | geprüft, ohne Befund („entfallen“ mit Grund) |
| `AGENTS.md` §3.3: Moves rein | geprüft, ohne Befund (`ba575facf`, `2625e7e94`) |

Nicht geprüft, weil außerhalb des Audits: ob CO-008 als Sammel-Carveout nach Modul 7 §Werkzeug-Wahl eine
BF-Markierung sein müsste; die Form ist eine frühere Entscheidung und nicht Gegenstand dieses Slice.

Zum Auftrag: `21733ab3d` ändert den Plan von slice-526 nicht (Architect-Typ, Implementer-Ablauf, drei
`state.md`, neuer slice-527); am Plan ändert `89d318062` das Kästchen der Paarungen in der DoD.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Träger als Slice behauptet · aufgelöster Punkt offen geführt

## Verdikt je DoD-Punkt

| DoD-Punkt | Verdikt |
|---|---|
| Liefer-Punkt 1 (Prüfung je Akte, gleiches Prüfdatum) | bestätigt; F-1 betrifft einen Satz in §7 |
| Liefer-Punkt 2 (Statusausgang je Akte, Auditblock §7) | bestätigt |
| Liefer-Punkt 3 (Auditblock in der Ergebnisnotiz vor dem Move) | bestätigt auf `3d53d788d` |
| `make gates` und `make stempel-check` | `stempel-check` bestätigt; `make gates` an der Closure |
| Getrennte Review- und Verifier-Berichte | dieser Bericht; Review parallel |
| Closure-Notiz, Register, Steering-Loop | Closure |
| Drei Paarungen | angekreuzt von der Wellen-Closure (`89d318062`) |

## Verdikt

**Merge-blockierend:** nein. F-1 ist eine ungenaue Aussage im Auditblock des Slice; die Akten und die Ergebnisnotiz
sind richtig, und der Ausgang „weiter aktiv“ hängt nicht daran. F-2 ist älter als die Welle.

**Übergabe:** an den Planner. Plan-vs-Code-Diff: keine Abweichung. `ca1a5c7ef` ändert genau die drei Dateien aus §3
und den Plan.
