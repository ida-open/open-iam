# Review-Report: slice-129 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Lastenheft-Änderung und Plan gegen DoD, Freigabe des Operators und Plan §1;
Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung. Keine DoD-Kästchen gesetzt (Sache der Closure).

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8). Der Verifier-Subagent liest in frischem Kontext; Zusagen des
Implementers sind gegen Belege gelesen, Sensoren selbst gefahren.

**Gegenstand:** Zweig `slice-129`, Spitze `9a2836ef` (gleich `origin/slice-129`; `origin/main` ist Vorfahr); Lastenheft
0.98.0 bis 0.100.0; Review-Report `2026-12-04-slice-129`, Zweitlesen `2026-12-04-slice-129-lastenheft-zweitlesen`.

**Skill:** keiner (Verifier-Rolle) · **Modell:** `claude-sonnet-5-5` · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen, `make <target>` und Baseline-Stellen als Tag + Pfad
> in
> Inline-Code (`v7.0.0` · `regelwerk/modul-11-verification.md`). Das Feld `Pfad` nennt den Stand des Laufs. Der Report
> `2026-12-03-slice-129` (Teil (a)) ist ein Zeitdokument des Standes 0.97.0 auf 0.98.0 und wird nicht fortgeschrieben.

**Eingangs-Kontext:**

- Slice-Plan slice-129 (§1 bis §4, §6), `slice-097`, `slice-028`
- Freigabe des Operators: (a) Option 1; (b) Option 1 (Obergrenze je Aussteller und Zeitfenster, bis N einzeln, darüber
  Sammelereignis und Zähler, dieselbe Regel für die Mandantenverwaltung, N = 100 und 1 h in die Spezifikation, keine
  Summen-Obergrenze); (c) Option 2 mit 1 % und Gegenprobe
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance), Glossar „Audit der Installation“, Historie
- `spec/specification.md`, `spec/architecture.md`, `docs/user/` nur als Gegenprobe der Folge
- `AGENTS.md` (§3.4, §3.7, §4)

**Läufe dieses Verifiers (Worktree `open-iam-slice-129`):**

- `make docs-check-host` Exit 0: 1406 Dateien, 0 Befunde.
- `make gates` Exit 0 (`contract-test` 197 Fälle PASS, `stempel-check` gültig); danach Arbeitsbaum sauber, keine neuen
  Stempel.
- `git diff origin/main...slice-129 -- spec/lastenheft.md` Zeichen für Zeichen gegen die Freigabe gelesen.
- `grep` über die hinzugefügten Zeilen und über das ganze Lastenheft nach `ADR`, `slice`, `SPEC-`, `ARC-`, `LF-`, Welle,
  Hash, `THR-`, `SEC-`, `E2E-`: kein Treffer.
- Durchstich-Targets: nicht verlangt und nicht gefahren; der Diff ändert außerhalb von `docs/`, `spec/` nichts, und jede
  geänderte Datei ist Markdown
  ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht).

---

## DoD, Punkt für Punkt (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| (a) Ausnahmeliste | bestätigt | Klausel in [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) wortgleich mit Option 1 („die Erfassung einer Abweisung am Aussteller, die ohne Sicherheitskontext den Mandanten, soweit der Aufrufer einen nennt, als Eingabe nimmt“); Glieder sonst unverändert bis auf Zeichensetzung (V-4) |
| (b) Obergrenze, Option 1 | bestätigt, mit Vorbehalt LF-129-1 bis -5 | Satz in [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) trägt je Aussteller und Zeitfenster, bis zur festgelegten Zahl einzeln, darüber Sammelereignis mit Anzahl und Zeitbereich, Zähler als Metrik, beide Wege (Aussteller, Mandantenverwaltung); keine Zahl, keine Summen-Obergrenze; Negative in FA-36 verweist auf f) und lässt n) stehen; Glossar trägt das Sammelereignis |
| (c) Fehlerrate, Option 2 | bestätigt | Anforderung und Gegenprobe in [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) wortgleich mit der Freigabe, Zahl 1 % |
| Kopf und Historie | bestätigt | Kopf 0.100.0 und 2026-12-04; Folge 0.97.0 (Hauptzweig) → 0.98.0 (2026-12-03) → 0.99.0 → 0.100.0, je eine Zeile mit Datum, Änderung, Kennungen, Verweis-Spalte `—`; je Bump ein Commit; Lastenheft nennt weder Slice noch ADR noch Spec |
| `make docs-check` und `make gates` grün | bestätigt, selbst gefahren | siehe Läufe |
| Review durchgeführt, Report liegt vor | bestätigt | Review (0 HIGH, 1 MEDIUM, 4 LOW) und Zweitlesen (0 HIGH, 2 MEDIUM, 6 LOW) unter `docs/reviews/`; Verifikation ist diese Datei |
| Closure-Notiz, Beobachtungs-Register, Risiko-Ausgänge, Paarungen | offen, erwartet | §7 steht auf „offen bis zur Closure“; Sache der Closure (V-1 für den Träger der Spec-Folge) |

## Wortlaut gegen die Freigabe

- (a): Klausel wortgleich. Die Umformung der zwei vorangehenden Glieder (je ein „und“ weniger, Semikolon-Kette mit „;
  und“ am Schluss) ändert keinen Inhalt und steht nicht in der Freigabe (V-4).
- (b): jedes Glied der Freigabe da, nichts darüber hinaus; „festgelegte Zahl“ statt Wert (Muster 0.95.0); keine
  Summen-Obergrenze; „Zähler zählt die Abweisungen“ ohne Einschränkung.
- (c): zwei Sätze, Zeichen für Zeichen gleich der Freigabe (Gegenprobe: „Ein Lauf, in dem jede Anfrage schnell
  scheitert, lässt das Gate fehlschlagen.“).
- Seit dem Zweitlesen (`9c687519`) ändert sich am Lastenheft allein die Zeichensetzung des Glossars (`cf47814d`, das
  zweite „und“ vor dem letzten Glied); kein neuer Wortlaut über die Freigabe.

## Review-Findings und Zweitlesen: tatsächlich behoben oder geführt?

| Finding | Urteil | Beleg |
|---|---|---|
| Review LOW-1 (Reichweite der Zahl) | geführt | `LF-129-1`, Plan §6, Drift-Log-Zeile |
| Review LOW-2 (Zeitpunkt, Ausfall, n)) | geführt | `LF-129-2`, Plan §6, Drift-Log-Zeile |
| Review LOW-3 (doppeltes „und“ im Glossar) | behoben | `cf47814d`, ein „und“ im Glossar |
| Review LOW-4 (Versionsstand 0.93.0, ADR 0088) | behoben | Plan §1, §3, §4 nennen 0.100.0 und „eine ADR, deren Nummer noch nicht vergeben ist“ |
| Review MEDIUM-1 / Zweitlesen F-9 (Spec-Folge ohne Träger) | teilweise | §6 benennt vier Stellen und die Werte; ein Träger-Slice besteht nicht (V-1) |
| Review INFO-1, INFO-2 | geführt | §6, Träger `slice-097` |
| Review INFO-3 (Hintergrundarbeit) | geführt | §6 |
| Zweitlesen F-1 | geführt | `LF-129-3`, Plan §6, Drift-Log-Zeile |
| Zweitlesen F-2 | geführt | `LF-129-4`, Plan §6, Drift-Log-Zeile |
| Zweitlesen F-3 | geführt | `LF-129-1` |
| Zweitlesen F-4, F-5 | geführt | `LF-129-2`, `LF-129-1` |
| Zweitlesen F-6 | geführt | `LF-129-5`, Plan §6, Drift-Log-Zeile |
| Zweitlesen F-7 | behoben | `cf47814d` |
| Zweitlesen F-8 | behoben | siehe Review LOW-4 |
| Zweitlesen F-10 | geführt | §6, `slice-097` |
| Zweitlesen F-11 | geführt als V-4 | Zeichensetzung |
| Zweitlesen F-12 | erledigt | `make docs-check-host` grün, selbst gefahren |

Jede der fünf Lesart-Fragen trägt Plan-§6-Ausgang („weiter offen“, Träger Operator, Trigger Antwort) und eine Zeile im
Drift-Log der Roadmap; der Lastenheft-Wortlaut bleibt dabei unverändert.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Spec-Folge zu (b) hat keinen Träger als Artefakt: §6 nennt „ein Slice, den der Planner bei der Closure anlegt“; kein Slice in `open/` oder `next/` und keine Drift-Log-Zeile trägt sie. Die Review-Forderung (benannter Träger) ist damit nur teilweise erfüllt; bis zur Anlage hängt die Folge an der Closure dieses Slice. | Review MEDIUM-1; Zweitlesen F-9; `AGENTS.md` §3.7 | `slice-129` §6 „weiter offen bis zur Anlage des Träger-Slice“ | nein — Verzeichnislisting `open/`, `next/` | Spec-Folge ohne Träger |
| V-2 | MEDIUM | Die Liste der Spec-Folge in §6 ist nicht vollständig. Unbenannt und im Widerspruch oberhalb der festgelegten Zahl oder vom neuen Ereignis nicht gedeckt: `docs/user/komposition.md` („sie steht im Audit der Installation (`ISSUER_TENANT_REJECTED`)“; Tabelle „die Abweisung steht im Audit der Installation“), `docs/user/mandanten-verwalten.md` („steht im Audit der Installation“); `SPEC-123`, Liste der Ereignisarten („die Liste ist abschließend“): das Sammelereignis ist keine der genannten Arten. Die Spezifikation führt außerdem `ISSUER_TENANT_REJECTED` in `SPEC-222` und `SPEC-352` als Ereignis der Kette; der Plan nennt `SPEC-352` nur im Kopf. | Source Precedence; Plan §6 | `spec/specification.md` Z. 2348 „die Liste ist abschließend“; `docs/user/komposition.md` Z. 447 bis 449, 531; `docs/user/mandanten-verwalten.md` Z. 21 bis 22 | nein — `grep ISSUER_TENANT_REJECTED` | Folgestelle der Zusage nicht benannt |
| V-3 | LOW | Plan §4 „Stand (2026-12-03)“ führt auch die Entscheidung vom 2026-12-04; Zustandsfeld mit zwei Daten. | `AGENTS.md` §3.7 | `slice-129` §4 „Stand (2026-12-03)“ | nein | Zustandsfeld mit gemischtem Datum |
| V-4 | INFO | Die Änderung zu (a) formt zwei bestehende Glieder der Ausnahmeliste um (Zeichensetzung, kein Inhalt); der Plan §3 nennt es nicht. Ebenso `cf47814d` nach dem Bump 0.100.0 ohne eigene Historienzeile (reine Zeichensetzung im Glossar der Änderung 0.99.0). | Zweitlesen F-11 | `spec/lastenheft.md` · „; und die Erfassung einer Abweisung am Aussteller“ | nein | Umformung bestehender Glieder |
| V-5 | INFO | `SPEC-203` Nr. 1 führt die Fehlerrate noch ohne Zielwert und ohne Pflichtfall; widerspricht [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) 0.100.0, der Träger `slice-097` (`open/`) ist benannt, dessen Stand nach (c) zieht die Closure nach. | Plan §1 „Ausdrücklich NICHT“ | `spec/specification.md` Z. 7978 | nein | Spezifikation sagt weniger als das Lastenheft |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wortlaut (a), (b), (c) gegen die Freigabe | geprüft, ohne Befund |
| Decken-Regel im ganzen Lastenheft | geprüft, ohne Befund |
| Versionsfolge, Kopf, Historie 0.97.0 bis 0.100.0 | geprüft, ohne Befund |
| `spec/architecture.md` | geprüft, ohne Befund (`ARC-055`, `ARC-056` sagen nichts über „jede“ Abweisung) |
| ADRs 0087 bis 0089 | geprüft, ohne Befund |
| Vorgänger-Reports (Review, Zweitlesen) | gegen den Stand gelesen; Zusammenfassungen stimmen (0/1/4 und 0/2/6) |
| Report `2026-12-03-slice-129` | Zeitdokument des Teils (a), nicht fortgeschrieben, kein Befund |
| Lesart-Fragen `LF-129-1` bis `-5` | je Plan-§6-Ausgang und Drift-Log-Zeile vorhanden; kein neuer Wortlaut |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Spec-Folge ohne Träger · Folgestelle der Zusage nicht benannt · Zustandsfeld mit
gemischtem Datum · Umformung bestehender Glieder · Spezifikation sagt weniger als das Lastenheft

## Verdikt

**Verdikt: Lastenheft bestätigt, Slice nicht merge-reif.** Der Lastenheft-Wortlaut deckt die Freigabe in (a), (b) und
(c) Zeichen für Zeichen; Decken-Regel, Kopf und Historie tragen; `make docs-check-host` und `make gates` sind grün.
Das MEDIUM betrifft den Plan, nicht das Lastenheft.

**Merge-blockierend:** ja für V-1 und V-2 (Plan-Änderung, kein Eingriff ins Lastenheft; ein Absatz in §6 und ein
Träger).

**Offene DoD-Punkte:** Closure-Notiz (§7), Beobachtungs-Register, Risiko-Ausgänge aus §6, die drei Paarungen; Stand von
`slice-097` nach (c). Alle sind Sache der Closure.

**Reihenfolge der Merge-Reife:**

1. Der Operator entscheidet `LF-129-1` bis `LF-129-5` (oder nimmt sie als offen mit in die Closure); ändert er den
   Lastenheft-Wortlaut, folgt ein eigener Bump mit Review. Ohne Antwort bleiben sie als Fragen mit Trigger stehen und
   blockieren den Merge nicht, wenn die Closure ihnen einen Ausgang gibt.
2. Der Planner legt den Träger der Spec-Folge zu (b) an und ergänzt V-2 (Dokumente, `SPEC-123`, `SPEC-222`, `SPEC-352`).
3. Danach Closure; die Verifikation dieses Berichts gilt für den Stand `9a2836ef`.
