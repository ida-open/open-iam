# Verifikation von slice-226 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** `04e3b926` auf `slice-226`, Diff gegen den Vorgänger `0be9abda` auf `main`.

**Eingang:** Slice-Plan §§1–3 und §§5–7, `AGENTS.md` §6, `.claude/commands/implement-slice.md` Schritte 21–25,
Erstreview `d6ce4ea2` auf Basis von `84ab8778` und Nachschau zu `04e3b926`.
Die Verifikation verwendet die committeten Stände und liest die Sensor-Ausgabe des Implementers.

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `04e3b926`, im isolierten Implementer-Arbeitsbaum. Das eingesehene Log `/tmp/open-iam-slice-226-review-fix-gates.log` zeigt null Befunde bei Architektur- und SOLID-Prüfung, `make contract-test` mit Status `PASS` sowie erfolgreiche Stempelprüfungen. `make contract-test` übernahm beide Berichtsteile aus Stempeln. |
| `git diff --check 0be9abda 04e3b926` | Im Verifier-Kontext Exit 0 und leere Ausgabe. `git merge-base --is-ancestor 0be9abda main` bestätigt den Vorgänger auf `main`. |
| Durchstich-Targets | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nimmt diesen Diff von der Slice-Pflicht aus. Alle drei Dateien liegen unter `spec/` oder `docs/`. |

## DoD-Konformität

| DoD aus §2 | Befund |
|---|---|
| Sechs Verträge mit Signaturen, Geltungsraum, Lebensdauer und übereinstimmenden Querverweisen | Inhaltlich belegt. SPEC-388 Nr. 1 a)–e) definiert die Formen und die gemeinsamen Regeln für Transaktion und Fehler. SPEC-440, SPEC-402 und ARC-085 binden den Guard an die beiden Aufrufphasen. SPEC-341 und SPEC-348 binden die Personenauflösung an dieselbe Lesesicht. SPEC-384 und SPEC-387 trennen die Prüfung des Kandidaten vom Prüfen des entgegengenommenen Modellstands. SPEC-386 und SPEC-404 schließen die Vorschau in die jeweilige gemeinsame Aufwandsgrenze ein. |
| Anwendbare Fälle mit Orakeln und Gegenproben, Registrierung und Berichtskennung | Inhaltlich belegt. SPEC-304 Nr. 1 konkretisiert `ISO-01` für alle sechs Verträge einschließlich Transaktionsbindung und ergänzt `CVP-CT-01` für Schreibfreiheit. `ISO-10` bleibt `PolicyQueryPort` zugeordnet. SPEC-388 Nr. 1 f) und SPEC-299 Nr. 2 regeln Katalog, Pflichtfälle und Exit `2`. SPEC-078 und SPEC-081 halten die Zuordnung zum Vertrag und zur Umsetzung im Bericht fest. Die Ausführung der neuen Fälle gehört zu `slice-191`. |
| `make gates` grün | Auf `04e3b926` belegt. |
| Fachlicher Review, Report unter `docs/reviews/` | Der Erstreview steht unter `docs/reviews/2026-12-07-slice-226-review.md` und benennt F-1 bis F-3. Die lokale Nachschau `/tmp/open-iam-slice-226-review-r2.md` bestätigt deren Behebung am Commit `04e3b926`. Der nach Schritt 21 vorgeschriebene Bericht eines zweiten Lesers auf einer anderen Maschine fehlt für diesen Commit. Die formale Review-Freigabe für die Closure ist offen. |
| Doku-Update bei öffentlichem Vertrag | Belegt durch die Fortschreibung der technischen Spezifikation einschließlich Änderungsübersicht und der Komponenten- und Aufrufphasen in ARC-083 und ARC-085. Anwenderdokumentation je Adapter-Port ist `slice-147` zugeordnet. |
| Closure-Notiz mit Steering-Loop-Lerneintrag | Offen, §7 führt den Platzhalter. Planner-Closure. |
| Beobachtungs-Register mit Beleg oder Angabe in §7 | Offen, §7 führt den Platzhalter. Planner-Closure. |
| Ausgang für jedes Risiko aus §6 | Offen, für beide Risiken steht der Ausgang aus. Planner-Closure. |
| Anker, Folge-Slices und Register verknüpft | Offen. §7 nennt `slice-191` und `slice-147`. Die Verknüpfung mit Closure-Anker und Register ist Teil der Planner-Closure. |

## Plan gegen Diff und Entscheidungen

Der Diff liefert die beiden in §3 geplanten Änderungen unter `spec/` und das fachliche Review. Die DoD der
Lieferung deckt die normative Vertragsform und Fallzuordnung ab. Deklarationen, Testkit-Einstiege und Fallausführung
gehören zu `slice-191`. Der vollständige Katalogabgleich und der Signaturstand gehören zu `slice-147`. Die produktive
Umsetzung liegt bei `wave-004-kern` und `wave-005-iam`. Die Policy-Ports aus `slice-163` und `ISO-10` aus `slice-182`
behalten ihre Zuordnung. Der Diff enthält keine Quell-, Gate- oder Stempeländerungen.

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) | Die sechs Modulverträge bleiben getrennt von der geschlossenen Adapter-Port-Liste aus SPEC-279 Nr. 1. Komposition, Aufruf der ausgelieferten Policy und Zuständigkeit für den Regelstand passen zur Port-Grenze. |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) | Frühes Öffnen unter dem Rechtezähler und später Vergleich in der Transaktion stimmen mit der Prüfung auf eigene Vorteile überein. `evaluatedActorIndexes` bindet das Ergebnis an die einzelnen Urhebereinträge. Der Aufrufer setzt `checked` unter den Voraussetzungen von SPEC-402 Nr. 9 c). |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) | Der Anwendungsfall führt die Transaktion und hält Schreib- und Audit-Zuständigkeit. Die Modulverträge verwenden dessen Transaktion. |

## Finding

| ID | Kategorie | Befund | Quelle | Nachweis | Klasse |
|---|---|---|---|---|---|
| V-1 | MEDIUM | `04e3b926` schärft nach dem Erstreview den Ergebnistyp des Guards, Fallorakel und Berichtsform. Ein Bericht eines zweiten Lesers von einer anderen Maschine, der diesen Commit mit Hash nennt, liegt nicht vor. | `.claude/commands/implement-slice.md` Schritt 21 | `git log 0be9abda..04e3b926`, `git show 04e3b926` und lokale Nachschau | Zweitleserbeleg für Spec-Commit fehlt |

## Verdikt

Die fachlichen Lieferpunkte sind auf `04e3b926` belegt. Der Slice ist **nicht bereit für die Closure**. Schritt 21
verlangt für `04e3b926` den dokumentierten Zweitleser auf einer anderen Maschine. Danach bleiben §5 (Festlegungen
mit fachlichem Review auf `main`) und die ausgewiesenen Planner-Pflichten aus §2 offen. Der Bericht bestätigt
keine Validator-Abnahme und keinen Gate-Stand nach einer Integration auf `main`.
