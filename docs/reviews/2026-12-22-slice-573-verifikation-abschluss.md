# Verifikation slice-573 — Abschluss vor der Closure

**Verifikationsart:** DoD- und Entscheidungs-Konformität mit Plan-gegen-Inhalt-Abgleich eines Spec-Slice.

**Prüfstand:** `e1ed16e02443d73954dd559df9eab4f641fe56b0`, Zweig `slice-573`, Basis `main` `b1b3d53e0` (enthalten).
Unversioniert lag allein der Bericht der parallelen Annahme-Nachschau im Arbeitsbaum.

**Datum:** 2026-12-22 · **Rolle:** Verifier · **Modell:** claude-opus-5-6

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein. Er zitiert Kennungen statt
> Adressen: `slice-<Kennung>` statt des Lifecycle-Pfads, `make <target>` statt
> eines Links auf die Sensor-Datei, eine Baseline-Stelle als Tag und Pfad.

**Eingangs-Kontext:**

- Plan `slice-573` §2, §3, §5 und §6; Bauanschluss in `slice-541` §2 bis §4.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) (Accepted) und ADR-Index.
- [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) bis i), Kriterien;
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), wo die Reviews sie nennen.
- Der ganze Diff von `spec/specification.md` und `spec/architecture.md`; SPEC-542 Anm. 10 Nr. 7; SPEC-677 im Volltext.
- Die sechs Spec-Review-Berichte zu `slice-573` vom 2026-12-22 (R1, R2, R3, zwei Nachträge, Annahme).
- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, Rolle `verifier`,
  v7.0.0 · `regelwerk/modul-11-verification.md`.

---

## DoD-Abgleich

| DoD-Punkt (§2) | Ausgang | Beleg |
|---|---|---|
| Liefer-Punkt 1: ADR | **erfüllt** | Vier Alternativen mit Pro und Contra, `Schärft:`, Konsequenzen, zwei Fitness Functions mit `make`-Target, Re-Evaluierungs-Trigger. Der Index führt sie als Accepted. Entscheidung Nr. 2 nennt die Erweiterungssperre für die ganze Ressource, die Geschichte die Wahl des Menschen. |
| Liefer-Punkt 2: Spezifikation und Sicht | **erfüllt** | Zuordnung a) bis i) unten; Matrixzeile, Historie-Zeile, `PRV-CT-40` bis `PRV-CT-68`; die Sequenz in ARC-222 bestimmt die Situation vor `apply`. Die Satztabelle steht in §3; §7 muss sie noch verankern (V-2). |
| Liefer-Punkt 3: Bau-/Abnahmeanschluss | **offen, V-1** | Alle 29 Kriterien haben Träger, Fall und Orakel. Vier neue Normsätze haben keinen Fall. |
| Satztabelle vor der Spec-Änderung | **erfüllt, mit V-2** | `f1da45651` liegt vor der ersten Normänderung `8430b1c44`. Einzelne Zellen beschreiben den Endstand nicht mehr. |
| Spec-Review nach MR-005, höchstens eine Nachschau, menschliche Freigabe | **erfüllt, mit V-4** | Sechs Berichte; der letzte ohne blockierenden Befund. Die Zahl der Nachschauen liegt über der Zusage. |
| Unabhängige Verifikation | **erbracht** | Dieser Bericht; V-1 ist vor dem Häkchen zu schließen. |
| `make spec-abdeckung` | **erfüllt** | `/tmp/573-spec-abdeckung.log`: 3043 Fälle mit Kennung, 589 Festlegungen ohne Nachweis, 0 Befunde. Danach ist die Matrix unverändert und führt die neue Anforderung weiter als Lücke. |
| E2E-Auslöser | **erfüllt, kein Lauf geschuldet** | Abschnitt „E2E-Auslöser“; die Dateiliste muss noch nach §7. |
| `make stempel-check` | **erfüllt** | `/tmp/573-stempel-check.log`: „Selbstprobe und Stempel gueltig“; keine Integrations- oder Generator-Einheit ohne Stempel genannt. Alle fünf Stempel tragen `ergebnis PASS`. |
| `make gates` | **offen** | Läuft nach Auftrag erst auf dem Closure-Stand. |
| Closure-Notiz, Beobachtungs-Register, Ausgang je Risiko | **offen** | §7 ist leer; die vier Punkte in §6 tragen keinen Ausgang; im Diff liegt kein Registerbeleg. |
| Paarungen der Wellen-Closure | **später fällig** | Gehört zur Closure der Welle. |

**Closure-Trigger (§5):** offen. Der Inhalt liegt noch nicht auf `main`, `make gates` steht aus, und §7 fehlt.

**Abgleich mit den Ausschlüssen:** Keine DoD-Zeile sagt zu, was §1 ausschließt. Die Historie und die Matrix behaupten
keine gebaute Klassifikation.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Vier neue Normsätze haben weder in einem Fall noch in einer Bau-Zelle ein Orakel (Liste unten). Der Plan verlangt den Träger für jede normative Anforderung. | `slice-573` §2, Liefer-Punkt 3 und erste Abnahmepflicht | `slice-541` §3, Bau-Zellen zum Vollständigkeitsbeleg; SPEC-676 Nr. 3, SPEC-677 Nr. 2 e) (3) | ja, Abgleich Satz gegen Zelle | Zusage ohne Prüffall |
| V-2 | LOW | Zellen der Satztabelle widersprechen dem Endstand und sind nicht als überholt markiert: „`PRV-CT-01`–39 … unverändert erhalten“ (05 und 19 sind geändert), „bestehende Matrixzeile … erhalten“ (`PRV-CT-48` kam hinzu), SPEC-680 „Nr. 1–4 … vollständig erhalten“ (Nr. 2 ergänzt; nur die Zeile N-1 sagt es). Der Zusatz in SPEC-679 Nr. 1 zu `RESTORE` unter der Erweiterungssperre fehlt ganz. | `slice-573` §2, Satztabelle | `slice-573` §3, Zeilen zu SPEC-280, SPEC-679 Nr. 1, SPEC-680, SPEC-682 | ja | Zwei Stellen derselben Festlegung ohne Abgleich |
| V-3 | LOW | `slice-541` nennt den Pfad der Anwenderdokumentation „in 573 festgelegt“; keiner der beiden Pläne nennt ihn. Die Entscheidung [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) fehlt in `slice-541` ganz. Für `PRV-CT-05` und `PRV-CT-19` ist keine Testdatei genannt. | `slice-573` §2, Liefer-Punkt 3 „konkreten Datei- und Komponentenpfade“ | `slice-541` **Bezug**, §3 Zeile `docs/developer/` und „Konkrete Dateiträger“ | ja | Verweis auf nicht getroffene Festlegung |
| V-4 | INFO | Zugesagt war höchstens eine gezielte Nachschau; es gab fünf. Jede hatte einen Anlass, die Abweichung steht aber nirgends. | `slice-573` §2, Spec-Review | `slice-573` §7 (leer) | ja | Abweichung vom Plan nicht festgehalten |

**V-1, fehlende Orakel:**

1. **Neutraler Auftrag unter der Erweiterungssperre** (SPEC-676 Nr. 3 b), SPEC-677 Nr. 1). `PRV-CT-19` und `PRV-CT-48`
   beobachten allein `ADD_MEMBER`. Eine Umsetzung, die neutrale Änderungen weiter schreibt, bliebe grün, obwohl der
   Mensch gerade die Sperre der ganzen Ressource entschieden hat.
2. **Nicht vorrangige Schutzmaßnahme mit widersprechendem Bedarf** (SPEC-676 Nr. 3): Konfliktsperre, kein Entzug,
   `PROTECTIVE_MEASURE_BLOCKED`. Beide Fälle setzen eine vorrangige Maßnahme voraus.
3. **Ende der Sperre durch ausdrücklichen Entfall der Maßnahme** (SPEC-676 Nr. 3 c)). Geprüft ist allein das Ende durch
   Beleg und gelösten Widerspruch.
4. **Unbestimmbare Eigentumsfakten für `iam` ohne mehrdeutigen Treffer** (SPEC-677 Nr. 2 e) (3)): `WRITE_LOCKED` in
   `RETRYABLE`, danach `RETRIES_EXHAUSTED`. `PRV-CT-62` nennt für `iam` allein den Lesefehler.

**Einstufung V-1:** Nr. 1 bis 3 halten eine Schutzwirkung und ihre Meldung, sind also sicherheitskritisch nach
`harness/conventions.md`. MEDIUM statt HIGH, weil die Norm eindeutig ist, noch nichts gebaut ist und `slice-541` vor dem
ersten Code eine Zuordnung jedes Satzes verlangt. Die Klasse kam schon in R1 als F-4 vor. Verlangt ist deshalb der
Abgleich aller Sätze von SPEC-676 Nr. 3 und SPEC-677 Nr. 1 e) und Nr. 2 e) gegen die Zellen, nicht nur dieser vier.
Bau-Zellen mit roter Mutation in `slice-541` genügen; die Spezifikation muss sich dafür nicht ändern.

## Zuordnung der Anforderung

| [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) | Ausführung | Ergebnis |
|---|---|---|
| a) Situationen und Rangfolge | SPEC-675 Nr. 6, Ränge 1 bis 7 | deckt (1) bis (5) in gleicher Reihenfolge; genau eine Situation |
| b) Fakten ohne Zusatzaufruf, Ports unverändert | SPEC-675 Nr. 6, SPEC-678 Nr. 1 | gedeckt |
| c) Eigentumsnachweis und Marker | SPEC-675 Nr. 4 a) bis c), SPEC-678 Nr. 1 und 2 | gedeckt |
| d) Fremd und Erstübernahme | SPEC-675 Nr. 5 c) bis e) | gedeckt, die IAM-Wege getrennt |
| e) Bedarf und Verwaistheit | SPEC-675 Nr. 2, SPEC-676 Nr. 1 | gedeckt, Beleg je Ressource |
| f) Abwesenheit und Wiederaufnahme | SPEC-677 Nr. 2 e), Nr. 3 a) bis c), Nr. 4 | gedeckt, alle drei Wege |
| g) Gemeinsame Bibliothek | SPEC-674 Nr. 1 und 2, SPEC-675 Nr. 6 | gedeckt |
| h) Mindestaktionen, Tests, Dokumentation | SPEC-675 Nr. 6, SPEC-679, SPEC-682 Nr. 3 | gedeckt; Pfad der Dokumentation siehe V-3 |
| i) Kein ausführbarer Kundencode | SPEC-675 Nr. 6, `PRV-CT-68` | gedeckt |

**Spätere Änderungen im Endstand:** Der Beleg je Ressource, der Restore ohne Entzug des Belegs, die Erweiterungssperre
und das Warten auf den laufenden älteren Schreibaufruf stehen in SPEC-676, SPEC-677, SPEC-679 und SPEC-680 ohne
gefundenen Widerspruch. Die ADR beschreibt die ersten drei im Text. Das Warten deckt sie allein über `Schärft:`
(SPEC-677 Nr. 1); das genügt, weil es eine Regel verdeutlicht, die für `iam` schon in SPEC-225 Nr. 3 steht.

## Blockierende Review-Befunde

| Befund | Am Inhalt geprüft | Ausgang |
|---|---|---|
| F-1 Freigabebindung der Übernahme | SPEC-675 Nr. 5 c) (1) bis (3), d); `PRV-CT-58` | geschlossen |
| F-2, N-2 Herkunft des Vollständigkeitsbelegs | SPEC-676 Nr. 1 a) bis d), für `iam` f); `PRV-CT-48` mit Trägern B und I | geschlossen |
| F-3 IAM-Fehlerfolgen | SPEC-677 Nr. 2 e) (1) bis (3), Vorrang in SPEC-681 | geschlossen |
| N-1 Restore gegen sofortigen Entzug | SPEC-676 Nr. 1 d), SPEC-680 Nr. 2; Bau-Zelle mit Mutation an `applyRestore` | geschlossen |
| Q-1 Erweiterung neben zurückgehaltener Schutzmaßnahme | SPEC-676 Nr. 3 a) bis d), SPEC-677 Nr. 1; `PRV-CT-19`, `PRV-CT-48` | geschlossen; Rest der Prüfform in V-1 |

Die nicht blockierenden Befunde F-4, N-3, N-4, P-1, P-2, Q-2 und S-1 bis S-3 sind ebenfalls eingearbeitet. Offen sind
P-3 und U-1 (beide INFO); sie brauchen in §7 einen Träger.

## Eigene Prüfungen und gelesene Läufe

| Prüfung | Ergebnis |
|---|---|
| Fallkennung, Kriterium und Falltext `PRV-CT-40` bis `-68`, Spezifikation gegen `slice-541` | 29 von 29 wortgleich |
| Benennung und Reihenfolge der 29 Kriterien gegen das Lastenheft | gleich |
| Bestehende 46 Fälle gegen `b1b3d53e0` | geändert allein `PRV-CT-05` und `PRV-CT-19`, wie die Historie sagt |
| Codeblöcke in SPEC-674 bis SPEC-682 gegen `b1b3d53e0` | 9 von 9 gleich, keine neue öffentliche Form |
| ADR-, Slice- oder Wellen-Kennung in neuen Spec-Zeilen | keine |
| `spec/lastenheft.md` gegen `b1b3d53e0` | unverändert |
| `/tmp/573-docs-check.log` | 3422 Dateien, 0 Befunde |
| `/tmp/573-test.log` | 47 von 49 Einheiten übernommen, zwei als Stichprobe gefahren; Stichprobe mit PASS |

Die Logs nennen keinen Commit. Test, Abdeckung und Stempel liefen nach der Dateizeit nach dem Prüfstand; beim Doku-Lauf
ist die Reihenfolge nicht erkennbar, deshalb lief er mit diesem Bericht im Arbeitsbaum erneut.

## E2E-Auslöser

**Nicht ausgelöst.** `git diff --name-only b1b3d53e0...HEAD` nennt elf Dateien: die ADR und ihren Index, die Pläne
`slice-573` und `slice-541`, fünf Berichte unter `docs/reviews/`, `spec/architecture.md` und `spec/specification.md`.
SPEC-542 Anm. 10 Nr. 7 zählt die Auslöser abschließend auf: `referenzanwendung/`, den Rahmen nach SPEC-513 Anm. 6 Satz 3
und die Skripte der E2E-Targets. Keine der elf Dateien gehört dazu. Bringt die Closure andere Pfade hinzu, ist neu zu
prüfen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) gegen den Endstand der Spezifikation | geprüft, ohne Befund |
| `Schärft:` gegen die geänderten Stellen | geprüft, vollständig |
| `spec/architecture.md`, ARC-222 und ARC-223 | geprüft, ohne Befund |
| Drei Liefer-Punkte von `slice-541` | geprüft, weiter tragfähig: Klassifikation und Beleg liegen in der Bibliothek, der IAM-Anschluss im dritten Punkt; kein vierter eigenständig abnehmbarer Gegenstand |

**Nicht geprüft:** Produktverhalten (es gibt keines), schwere Läufe und E2E. Die Freigabe des Menschen kenne ich allein
aus der Angabe des Koordinators; im Repository steht sie in der Geschichte der ADR.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage ohne Prüffall · Zwei Stellen derselben Festlegung ohne Abgleich · Verweis auf
nicht getroffene Festlegung · Abweichung vom Plan nicht festgehalten.

## Verdikt

**Noch nicht closure-reif, allein wegen V-1 und der regulär offenen Closure-Pflichten.** ADR, Spezifikation und Sicht
sind erfüllt, und alle blockierenden Review-Befunde sind geschlossen. V-2 bis V-4 blockieren nicht und lassen sich im
selben Nachtrag erledigen.

Die Closure muss noch leisten:

1. V-1 in `slice-541` §3 schließen; V-2 und V-3 in den beiden Plänen nachziehen.
2. §7 füllen: Lerneintrag, Satztabelle, Berichte, Dateiliste zum E2E-Auslöser, V-4, Träger für P-3 und U-1.
3. Jedem Punkt in §6 einen Ausgang geben und das Beobachtungs-Register fortschreiben.
4. Den Bericht der Annahme-Nachschau und diesen Bericht committen.
5. `make gates` auf dem Closure-Stand fahren und dabei neu geschriebene Stempel und Messdateien committen.
6. DoD-Häkchen setzen, dann den reinen `git mv` nach `done/`, Merge nach `main` und Push.
