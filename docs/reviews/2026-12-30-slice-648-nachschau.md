# Review-Report: slice-648 — Nachschau vom 2026-12-30

**Review-Art:** Unabhängige Nachschau der sechs Befunde und des Korrekturdiffs

**Gegenstand:** slice-648, Basis `f0f58b843` auf `main`, nach Zusammenführung mit slice-312 und
slice-789. Neuer Archivabzug einschließlich „Gelaufene Wege, Regelresultate und alle direkten Urheber
beim Entzug sichern“ sowie „Bestätigte Stempel und Abdeckungsmatrix zur Nachschau übernehmen“.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

**Eingangs-Kontext**

- Erstbericht zu slice-648, Korrekturübergabe und §§1 bis 3 des Plans, dazu O18 aus slice-641.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-004, ARC-086, ARC-087,
  SEC-53, [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md).
- `AGENTS.md`, `.claude/agents/reviewer.md`, `.claude/commands/implement-slice.md`, `harness/README.md`.
  Die ergänzende Suche in der Spezifikation nach `BRANCH`, `Weg`, `EVALUATE_RULE`, `Urhebermenge`,
  `neueste`, `Stand`, `Schritte`, `ENGINE_MAX_STEPS` und `SPEC-401` umfasst SPEC-124, SPEC-172,
  SPEC-401 Nr. 4 a), d) bis f), SPEC-402 Nr. 7 b), d) und e) sowie SPEC-462 Nr. 1 bis 3.

## Ausgang je Befund des Erstberichts

| ID | Ausgang | Nachschau |
|---|---|---|
| F-1 | geschlossen | `extend` unterscheidet den gelaufenen Anfang vor der Auswahl. Die Fälle mit Schreibung und Meldung bestätigen den Wechsel am späteren Branch, die einmalige Wirkung und die Folgeinstanz zu Version 5. |
| F-2 | geschlossen | Ein fehlendes Ergebnis ergibt `false`. Der Weg zum Entzug führt über `zusatz`, dessen tatsächliche Auswertung und Entscheidung der Fall prüft. |
| F-3 | geschlossen | Die erste unterscheidende Verzweigung bindet die offene Antwort. Der widersprüchliche Weg entfällt vor der Vorbereitung. |
| F-4 | teilweise behoben, HIGH bleibt offen | Beide Fälle mit mehreren Einträgen von O sind grün. Die Klasse „Urheberverlust bei offener Lesung“ betrifft auch die Urheber der neuesten Stände, die allein O liest. |
| F-5 | geschlossen | In der Fallliste steht der Z1-Durchstich unter [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-123 und SPEC-401. Die erzeugte Matrix enthält beide zusätzlichen E2E-Zuordnungen. |
| F-6 | geschlossen | Die Zählung am gesamten Diff von slice-648 findet in den neuen und geänderten Kotlin-Zeilen unter `src/main` keine Zeile über 120 Zeichen. `git diff --check` meldet keinen Befund. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | HIGH | Nur O erreicht eine zweite Regel, die eine direkte Position und danach eine offene liest. U ist allein im neuesten Stand der ersten Position belegt, sodass der Rückgriff auf Einträge und N nach dem Abbruch U bei der Prüfung des Entzugs zugunsten von U auslässt. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-401 Nr. 4 a) (3) und (5), SPEC-402 Nr. 7 d) und e), SEC-53 | `OpenRevocations.kt` · `it.attributeId in openReads[key].orEmpty()` | nein, die neuen Fälle belegen den Eintrag | Urheberverlust bei offener Lesung |
| F-7 | HIGH | Liegt eine weitere Verzweigung je offener Regel erst hinter dem nächsten Befehl, hält die Suche bei jeder Zusammenführung sämtliche bisherigen Antwortkombinationen. Bei 25 aufeinanderfolgenden Verzweigungen entstehen vor der Vorbereitung über 33 Millionen Wege mit eigenen Listen und Antworttabellen, die den verfügbaren Speicher erschöpfen können. | SPEC-401 Nr. 4 a) (5), Z16 b), O18 a) | `OpenRevocations.kt` · `route.answers.filterKeys { it in remaining }` | nein, der Test zählt Aufrufe der Auswertung | Suche je Weg trotz Zusammenlauf |

### Fachliche Belege

**F-4.** Die erste offene Regel führt N unmittelbar zur Vergabe und O über eine zweite Regel zum möglichen
Entzug. Die Betroffenheit sperrt die Vergabe. Nur die zweite Regel liest `eq(bekannt, offen)`.
U hat nach dem Auslöser allein `bekannt` geschrieben, auch eine Schreibung ohne Wertänderung zählt
nach SPEC-402 Nr. 7 b). Die Instanz hat keinen Eintrag für `bekannt`. N liest diese Position nicht.

Bei der Lesung von `offen` endet `ProcessStepEvaluation.evaluateWithCauses` vor `reads.causes`.
`OpenRoutes.decide` sammelt die Namen der direkten Eingaben. `OpenRevocations.original` gewinnt daraus
allein die Mengen aus `originalState` und nimmt die von N und der Instanz dazu. U fehlt am Handler.
Die wiederkehrende Klasse verlangt die vollständige Abdeckung aller fachlich gelesenen Stände,
einschließlich der direkten Positionen, des Objektbezugs und der über Pfade gelesenen Positionen und
Kantenmengen. Der Ablauf braucht kein berechnetes oder unbestimmtes Attribut.

**F-7.** Die Struktur aus Z16 b) hat je Stufe eine neue offene Regel, eine Verzweigung und zwei
Ziele, die am nächsten Schritt wieder zusammenlaufen. Hinter dem gemeinsamen Befehl darf jede dieser
Regeln erneut in einem Branch stehen. Bis zum Befehl hat `remaining` dann für jede der bereits
verwendeten Regeln noch mindestens einen Eintrag. Keine der Antwortkombinationen fällt durch
`distinctBy` heraus. Die Schleife über die Wege verdoppelt deren Anzahl je Stufe. Der Zähler der
Regelauswertungen bleibt dabei unverändert. Schon die letzte Menge hat 2 hoch 25 Wege, obwohl der
Inhalt der Fortsetzung hinter dem Befehl für die aktuelle Auswahl keine Rolle spielt. Dies ist eine
Herleitung am Korrekturdiff. Ein Versuch bis zur Speichererschöpfung erfolgte nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process` · F-1 bis F-3 sowie F-6 | geprüft, ohne Befund |
| `referenzanwendung/src/durchstich` · Z1 und Anforderungstags | geprüft, ohne Befund |
| `docs/developer` · Fallliste gegen Matrix | geprüft, ohne Befund |
| `docs/plan/planning` · Ergänzung der sechs Gegenfälle | geprüft, ohne Befund |
| `harness` und `harness/sensors` · Bindung der geänderten Fälle | geprüft, ohne Befund |
| `stempel` · Zuordnung zum Korrekturlauf | geprüft, ohne Befund |

Die JUnit-Berichte zeigen vor der Korrektur sechs Fehler in 28 Fällen, danach 28 bestandene Fälle.
Alle sechs gezielten Gegenproben sind rot, alle 28 Kontrollfälle grün. Geprüft wurden die einzelnen
Fehler und die Umschaltungen im Mutationsdiff. Das Protokoll des Implementers vom 30. Dezember,
10.49 bis 10.56 Uhr MEZ, belegt `make -k test contract-test integration-test spec-abdeckung stempel-check gates`
mit Exit 0. Die Nachschau wertete die vorhandenen Läufe aus. Volle E2E-Läufe gehören zur Closure.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Urheberverlust bei offener Lesung · Suche je Weg trotz Zusammenlauf

## Verdikt

**Merge-blockierend:** ja, F-4 und F-7.

**Übergabe:** Beide Befunde liegen dem Implementer und der Koordination vor. Die Finding-Klassen
gehen an die Closure. Der Bericht enthält kein Urteil zur DoD.
