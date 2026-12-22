# Review-Report: slice-315 — 2026-12-22 (Nachschau R5 zu ADR-0157 und Spezifikation) <!-- d-check:ignore -->

**Review-Art:** gezielte unabhängige Nachschau des ADR-/Spec-/Plan-Entwurfs (MR-005, Modul 10).

**Gegenstand:** ADR-0157 Proposed, Entwurf R5 auf `a6b834c2d`, allein die Differenz zu R4. <!-- d-check:ignore -->
Patch `315-adr0157-r5.patch`, SHA-256 `156f00dd70c16b0ac4dd0a63bca61f84f43d920e8aaccf5a6430d9b887edc381`
(nachgerechnet).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** Claude Opus 5.6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [R4-Bericht](2026-12-22-slice-315-adr-0157-spec-r4-nachschau.md) (R4-1 bis R4-5), `r4-r5.diff`, Übergabe des
  Verfassers (als Behauptung gelesen).
- Entscheidungen des Operators vom 2026-12-22, wie im Auftrag wiedergegeben.
- Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und p),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) bis e)
  samt Kriterien.
- Spezifikation mit angewandtem R5: SPEC-138 Nr. 3, 7 und 8, SPEC-139, SPEC-363 Nr. 6 und 7, SPEC-364, SPEC-365 Nr. 1
  und 2, SPEC-366 Nr. 11, SPEC-368, SPEC-450 Nr. 1. Dazu die Basis von SPEC-364 und SPEC-368.
- Pläne slice-315 (§3) und slice-510, soweit R5 sie ändert; ADR-Index.
- `AGENTS.md` (Hard Rules).
- Suchausdrücke: `matchFailure`, `matchVerifiable`, `exempt`, `EXEMPTION_INVALID`, `PRINCIPAL_KEY_UNAVAILABLE`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in einer eigenen Kopie angewandt.

---

## Ausgang der R4-Findings

| [R4](2026-12-22-slice-315-adr-0157-spec-r4-nachschau.md) | Ausgang | Fundstelle |
|---|---|---|
| R4-1 MEDIUM (Ausweg bei `UNAVAILABLE`) | **behoben, wie gemeldet** | SPEC-364 Nr. 8 führt jede Ursache aus Nr. 5 c) mit Anzeichen und Ausweg; Zelle A-18. Der dabei festgelegte Fehler von `exempt` ist R5-1. |
| R4-2 MEDIUM (Ableitung als entschieden dargestellt) | **behoben** | ADR: eigener Absatz „Treffer allein über den Abgleichswert am verwalteten Konto“ mit „Hier ist nichts ungeklärt“ und der bekannten Folge. | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| R4-3 MEDIUM (Codemenge im Code) | **behoben** | Plan slice-315 §3: `OrderWriter.kt` und `AuditTest.kt` mit roter Mutation; A-8 prüft das Audit. |
| R4-4 LOW (Historie) | **behoben mit dem Einbau** | Zeile in der Übergabe vorbereitet; Lücken in R5-3. |
| R4-5 INFO (Zellen) | **behoben** | A-17 für „Übernahme, Abgleichswert nicht bestimmbar“. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R5-1 | HIGH | `exempt` weist dauerhaft ab, wenn der Connector keine Vergleichsform liefert oder der Abgleichswert des Kontos nicht bestimmbar ist. Das Lastenheft erlaubt das Ausnehmen an jedem nicht verwalteten Konto und kennt diese Bedingung nicht. Ein Konto ohne frühere Ausnehmung bleibt damit ohne den verlangten Schutz, obwohl ein Treffer über die Kennung jedes Schreiben aufhielte. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) und Happy Path; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) | `spec/specification.md`, SPEC-364 Nr. 8 d): „weist `exempt` mit `EXEMPTION_INVALID` ab“; SPEC-368; ADR-0157, „Ursache und Ausweg des Betreibers“; Plan slice-510, rote Mutation „`exempt` ohne Vergleichsform eine Ausnehmung ohne `MATCH`-Suchwert anlegt“ | nein — der Fall in slice-510 schreibt das beanstandete Verhalten fest | Zugesagte Handlung durch technische Bedingung verweigert | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| R5-2 | LOW | Eine vorübergehende Störung (`matchKey` liefert `RETRYABLE`) endet bei `exempt` mit demselben Code wie eine ungültige Eingabe. Gibt es am Ziel noch keine Ausnehmung, erfährt der Betreiber die Ursache erst aus einer gescheiterten Bestandsaufnahme. | SPEC-368; SPEC-364 Nr. 8 d) | `spec/specification.md`, SPEC-364 Nr. 8 d) | nein | Fehlercode unterscheidet die Ursache nicht |
| R5-3 | INFO | Der vorbereiteten Historie-Zeile fehlen SPEC-450 Nr. 6 b) und, wegen der geänderten Ablage, [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit). Die Übergabe nennt für den Index von ADR-0155 eine kürzere Form als die ADR selbst. | `Schärft:` und Konsequenzen der ADR | Übergabe, „Historie-Zeile der Spezifikation“ | nein | Historie unvollständig | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->

**Failure-Szenario R5-1:** An einem Ziel ist die automatische Erstübernahme eingeschaltet, und es gibt noch keine
Ausnehmung. Der Connector kann die Vergleichsregel des gebundenen Felds nicht belegen. Der Betreiber will ein
Administrationskonto ausnehmen, dessen Abgleichsmerkmal eine Identität trifft; `exempt` weist ab. Danach läuft ein
Auftrag für diese Identität. Ohne eine einzige Ausnehmung ist die Prüfung `trifft nicht`, denn „Für jede Ausnehmung
ist beides verneint“ gilt leer. Der Auftrag übernimmt das Konto nach SPEC-365 Nr. 2 d) und schreibt darauf.

**Einordnung R5-1:**

- Dasselbe trifft ein einzelnes Konto mit nicht bestimmbarem Abgleichswert, auch wenn der Connector sonst arbeitet.
- Der Text „die bisherige Ausnehmung schützt weiter“ trägt nur, wo es eine gibt.
- Milderung: Ohne automatische Erstübernahme, der Voreinstellung, endet der Auftrag ohnehin nach SPEC-365 Nr. 2 e). Das
  Ausschalten „wirkt ohne Freigabe sofort“ (SPEC-365 Nr. 1), gilt aber für das ganze Ziel.
- Nicht Teil des Befunds sind vorübergehende Ursachen: eine Störung des Connectors und ein fehlender Schlüssel.

## Antworten auf die Prüfaufträge

**1. R4-1 bis R4-5 sind im gemeldeten Umfang behoben.** Die drei Entscheidungen stehen richtig und getrennt in der ADR:
Option E im Absatz „Der Rest wartet bei ungeklärter Prüfung“, Option J im eigenen Absatz danach, die Restore-Grenze
unter „Akzeptierte Grenzen“ (1). Die Geschichte führt sie in zwei Zeilen.

**2. Die vier Änderungen über die Entscheidungen hinaus:**

| Änderung | Vereinbar mit dem Lastenheft? |
|---|---|
| `matchFailure` in `exemptions` | Ja. Es nennt allein einen Code, keinen Wert; Lesen verlangt `inventory.read`. |
| `exempt` weist mit `EXEMPTION_INVALID` ab | Nein, soweit die Ursache dauerhaft ist (R5-1). |
| Vorrang des Fehlers von `matchKey` | Ja. Entzüge laufen in jedem Fall, der Rest unterbleibt in jedem Fall; es ändert sich allein der genannte Grund. |
| `matchVerifiable` fehlt ohne freigegebene Abbildung | Ja. Ohne sie gibt es keine Vergleichsform, mit der verglichen würde. |

Zu `exempt` im Einzelnen:

- **Verlangt das Lastenheft, dass das Ausnehmen möglich ist? Ja.** b) nennt als „Handlungen an einem nicht verwalteten
  Konto“ das Zuordnen, „nur bei einem zuordenbaren Konto“, und das Ausnehmen ohne eine solche Einschränkung. Nach e)
  gilt die Anforderung „für jedes Ziel nach [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) f)“.
- **Bleibt ein Konto ungeschützt? Ja**, bei eingeschalteter automatischer Erstübernahme (Szenario oben).
- **Was galt vorher?** `matchMac` war schon wahlfrei, und SPEC-368 nannte als Gründe allein „Begründung fehlt,
  Frist nicht künftig, Konto verwaltet, in Übernahme oder schon ausgenommen“. Eine Abweisung wegen der
  Vergleichsform gab es nicht; die Basis sagte aber auch nicht, was dann mit dem Suchwert geschieht.
- **Ausnehmung allein über die Kennung:** Sie erfüllt das Lastenheft. Ein Treffer über die Kennung hält jede Schreibart
  auf (SPEC-365 Nr. 2 g)), auch die Übernahme eines über das Abgleichsmerkmal gefundenen Kontos, und es entsteht kein
  zweites. Schwächer ist sie allein, wenn das Konto im Ziel eine neue Kennung erhält; das gehört dem Betreiber gesagt.
  Vorgeschrieben ist dieser Weg nicht, aber irgendeine wirksame Ausnehmung muss möglich sein.

**3. Operator:** Wird R5-1 behoben, muss er nichts davon entscheiden. Kennen sollte er dann die schwächere Ausnehmung
allein über die Kennung. Soll die Abweisung bleiben, ist das seine Entscheidung und verlangt eine Änderung des
Lastenhefts; eine ADR reicht dafür nicht. Die übrigen drei Änderungen braucht er nicht zu entscheiden.

**4. Historie-Zeile und Index:** Die Zeile ist sachlich richtig, nennt keine ADR und keinen Slice und braucht zwei
Ergänzungen (R5-3). Nach einer Korrektur von R5-1 ist auch „Fehler von `exempt` ohne Vergleichsform“ anzupassen. Die
Indexzeile zu ADR-0157 stimmt mit dem Kopf der ADR überein, <!-- d-check:ignore -->
der Nachtrag bei [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) folgt mit
der Annahme.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-364 Nr. 5 c) gegen die Tabelle in Nr. 8 | geprüft, ohne Befund: jede Ursache hat Anzeichen und Ausweg |
| SPEC-363 Nr. 6 und 7: kein Bericht ohne Vergleichsform | geprüft, ohne Befund: [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) verlangt dann das Scheitern |
| A-17 und A-18 gegen SPEC-364 Nr. 5 c) und SPEC-365 Nr. 2 g) | geprüft, ohne Befund |
| Geschlossene Codemenge in Spezifikation und Plan | geprüft, ohne Befund |
| Offenlegung durch `matchFailure` | geprüft, ohne Befund |
| Decken-Regel in den hinzugefügten Zeilen der Spezifikation | geprüft, ohne Befund |
| Anwendbarkeit des Patches | auf `a6b834c2d` ohne Befund, auch ohne Leerraumfehler |
| Unveränderte Teile aus R1 bis R4, Code | nicht erneut geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zugesagte Handlung durch technische Bedingung verweigert · Fehlercode unterscheidet
die Ursache nicht · Historie unvollständig

## Verdikt

**Freigabe-blockierend:** ja, allein wegen R5-1 (Widerspruch zum Lastenheft). Alles Übrige aus R5 trägt, auch die drei
eingetragenen Entscheidungen des Operators.

**Übergabe:** an den Architect mit R5-1; betroffen sind SPEC-364 Nr. 5 und Nr. 8 a), c) und d), SPEC-368, der Absatz
„Ursache und Ausweg des Betreibers“ der ADR und der `exempt`-Fall in slice-510. R5-2 und R5-3 gehen an den Verfasser.
