# Review-Report: Nachschau zur Umsetzung der Operator-Entscheidungen vom 2026-12-17 — 2026-12-17

**Review-Art:** Nachschau, die einzige zum Report `docs/reviews/2026-12-17-cr-entscheidungen-review.md`. Sie prüft, ob
die behobenen Findings geschlossen sind, und sucht neue Widersprüche im Korrektur-Diff. Die Nachschau steht in einer
eigenen Datei: Der Reviewer-Skill verlangt für einen Folgelauf eine neue Datei statt einer Überschreibung, und
[MR-005](../../harness/conventions/MR-005-spec-review.md) verlangt für die Nachschau einen eigenen Bericht. Der
Vor-Report bleibt als Lauf-Beleg unverändert.

**Gegenstand:** Zweig `cr-entscheidungen`, `git diff 2cd01693a..d1f1d9cc9`, fünf Commits: `bcbd53754` (Spezifikation),
`3995a20b1` (Lastenheft 0.107.1), `c3883fedc` (Nachtrag §7 in beiden Anträgen), `f7cd8d556` (Roadmap), `d1f1d9cc9`
(slice-534, slice-538, slice-540).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext:** Vor-Report F-1 bis F-9. Folgende Stellen am Stand `d1f1d9cc9`:

- Lastenheft: [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) mit Kriterien,
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) mit Kriterien,
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) mit Kriterien,
  [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) und die Historie.
- Spezifikation: `SPEC-300` Nr. 2 und Nr. 3 f), `SPEC-382` Nr. 5 h), `SPEC-348` Nr. 1, `TB-12`, `DF-20`, `THR-025`, die
  Tabelle der Ursachen-Kategorien und die Historie.
- Beide Anträge mit §7; Roadmap; slice-534 §6, slice-538 und slice-540 mit Bezug und DoD.

---

## Ausgang je Finding des Vor-Reports

| Finding | Ausgang | Beleg |
|---|---|---|
| F-1 HIGH | geschlossen | `SPEC-300` Nr. 3 f) führt den Eingang des Betreibers als Ausnahme, Port und Form „noch nicht fest“. Der Verweis aus Nr. 2 trägt damit mit. `SPEC-382` Nr. 5 h) verweist auf f), `TB-12` und `DF-20` nennen den Notfallentzug, `THR-025` den Auslöser aus dem Protokoll. Klasse geprüft: Im Gebiet des Diffs schließt keine weitere geschlossene Menge die Zusagen aus 0.106.0/0.107.0 aus. Die Ursachen-Kategorien außerhalb des Gebiets stehen in N-2. |
| F-2 MEDIUM | geschlossen | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) „Negative (Auslöser nicht prüfbar)“ mit Gegenprobe gegen die Lesart „kein Auslöser“; Pflichtfall in [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) |
| F-3 MEDIUM | offen, korrekt geführt | Antrag „Auslöser …“ §7 legt die Frage dem Operator vor. slice-534 §6 führt sie als offenes Risiko mit Bauweise bis zur Antwort und Rückführung nach §4. |
| F-4 MEDIUM | geschlossen | Trigger von `wave-008-release` nennt `wave-016` in `done/`. Kante `W16 --> W8` im Graph. M5 verlangt „M6 ist erreicht“. Der Eintrag im Drift-Log ist eine Umplanung. |
| F-5 LOW | geschlossen | DoD von slice-538 nennt die Reichweite, den Eingang des Betreibers und die vier Fälle. DoD von slice-540 nennt beide Fälle zur Reichweite. Der Bezug von slice-540 nennt [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e). |
| F-6 LOW | geschlossen | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) „Negative (Reichweite des Betreibers)“, [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) „Boundary (Reichweite eines Vertrauensankers)“ |
| F-7 LOW | unverändert, nicht beauftragt | — |
| F-8, F-9 INFO | unverändert | — |

## Prüfung von Lastenheft 0.107.1

- **Nur Prüfform:** Die drei neuen Kriterien und der Pflichtfall prüfen Sätze, die 0.106.0 und 0.107.0 schon zusagen.
  Das sind die Abweisung bei nicht prüfbarer Angabe in
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), die Wirkung „in jedem
  Mandanten, für den der Vertrauensanker … gilt“ in
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) und „auch gegenüber …
  einem Vertrauensanker“ in [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  k). - Keine Zusage ist neu oder weiter gefasst, und der Inhalt der Entscheidungen bleibt unverändert. - „Form ungültig
  oder Schlüssel nicht verfügbar“ in Gegeben stellt den Fall her und sagt keinen Weg zu.
- **Form:** Die Berichtigung als Patch-Version folgt dem Muster von 0.105.1, das nach Review Kriterien und Grenzfälle
  ergänzte. `3995a20b1` ändert allein `spec/lastenheft.md`. - Beide Nachträge stehen in einem Commit und einer
  Historie-Zeile. Das weicht vom Muster „je Antrag ein Commit“ ab, folgt aber 0.105.1, wo eine Zeile drei Anträge
  nannte. MR-006 verlangt einen eigenen Commit allein auf das Lastenheft, nicht einen je Antrag. Kein Befund.
- **Historie:** Die Zeile 0.107.1 nennt beide Anträge mit Titel als Text, ohne Link und Pfad. Inhalt und Kriteriennamen
  stimmen mit dem Diff. Im Kopf steht Version 0.107.1.
- **Anträge:** Der zitierte Text in §7 beider Anträge entspricht dem Lastenheft, die Links sind nur ergänzt.

## Findings der Nachschau

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die neue Zeile in `SPEC-348` Nr. 1 sagt: „der Notfallentzug des Betreibers in mehreren Mandanten ist keine entscheidende Handlung“. [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) sagt „Das Auslösen ist eine entscheidende Handlung“ und „Für ihn gelten die übrigen Sätze dieses Punkts“. Das Lastenheft ersetzt für den Betreiber allein die Systemrolle und die Bedingung nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und streicht k); die Einordnung als entscheidende Handlung bleibt. Die Spezifikation verneint, was das Lastenheft dem Betreiber-Entzug zuschreibt. Eine Umsetzung nach ihr führt ihn außerhalb jeder Regel, die an entscheidende Handlungen anknüpft. | [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h); Spec-Review Prüffrage 1 | `spec/specification.md` · „ist keine entscheidende Handlung“ | nein | Spezifikation verneint eine Einordnung des Lastenhefts |
| N-2 | INFO | Die Tabelle der Ursachen-Kategorien (`OPERATION` u. a.) führt weder Notfallentzug noch Schutzoperation. Das gilt für den Security Officer seit 0.103.0/0.104.0, nicht erst für diesen Diff. Die Lücke liegt außerhalb des Gebiets; zuständig sind slice-538 und slice-540, Festlegung 1. | Spec-Review Budget Nr. 6 | `spec/specification.md` · „Öffnen und Schließen des Startzustands, Übergabe der Allowlist und der Betreiberbindungen“ | nein | Geschlossene Menge der Spezifikation schließt eine neue Lastenheft-Zusage aus |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, Lastenheft 0.107.1 | geprüft, ohne Befund — nur `LH-*`, kein `SPEC-*`, keine ADR, kein Slice |
| Decken-Regel, Spezifikation (`SPEC-300`, `SPEC-382`, `SPEC-348`, Bedrohungsregister, Historie) | geprüft, ohne Befund |
| Commit-Schnitt und Commit-Messages | geprüft, ohne Befund — Lastenheft-Commit allein auf `spec/lastenheft.md`, keine `SPEC-*`/`ARC-*` in den Messages, kein `git mv` |
| Widerspruch Lastenheft ↔ Spezifikation zu [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) und [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) | geprüft, ohne Befund |
| Roadmap und slice-534, slice-538, slice-540 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Spezifikation verneint eine Einordnung des Lastenhefts · Geschlossene Menge der
Spezifikation schließt eine neue Lastenheft-Zusage aus

## Nachschau — Verdikt

**Geschlossen:** F-1, F-2, F-4, F-5 und F-6. **Offen:** F-3 bleibt bewusst offen und ist korrekt geführt, nämlich in
Antrag „Auslöser …“ §7 und in slice-534 §6.

**Merge-blockierend:** ja, allein wegen N-1. N-1 ist ein Widerspruch der Spezifikation zum Lastenheft; nach der Regel
für Spec-Dokumente (seit slice-382) blockiert er. Die Korrektur ist ein Satz in `SPEC-348` Nr. 1. Er muss die Einordnung
als entscheidende Handlung stehen lassen und nur Bedingung und Selbstausschluss durch die Übergabe des Betreibers
ersetzen, oder ihn wie die übrigen Zeilen als „noch nicht festgelegt“ an slice-538 verweisen. Eine weitere Nachschau
folgt nicht; die Korrektur prüft der Verfasser gegen den Wortlaut von
[LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h).

N-2 geht an slice-538 und slice-540.
