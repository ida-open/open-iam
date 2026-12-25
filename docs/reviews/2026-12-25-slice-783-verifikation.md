# Verifikations-Report: slice-783 — Fremde Zeilen in der Neuberechnung verwerfen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-783`, Zweig `slice-783`, Stand `678e64b24`, Diff gegen `main` ab `9fc83bcbd`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-783` §1 bis §8, Code-Review vom 2026-12-25, Nacharbeit `570bf7bf0`
- Protokolle der Läufe und Mutationen des Implementers, Gate-Nachweis
- [SPEC-300](../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 5,
  [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 1 a), Nr. 4 a) und Nr. 6,
  [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 6 und 7
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Verwerfen fremder Zeilen (Q1 bis Q3, Q6): sicherheitskritisch.** Bricht es, geht ein fremder Urheber in die
  Prüfung der Rechte ein, oder ein fremder Auftrag wird im falschen Mandanten geschrieben.
- **Eigene Aufträge laufen weiter, Q5 und Q7: korrektheitskritisch.** Bricht es, bleibt ein berechneter Wert veraltet
  oder der Lauf endet nicht.
- **Logeintrag (Q4): sicherheitskritisch**, soweit er keine Kennung nennt, sonst Diagnose.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Neuberechnung (Q1 bis Q7) | erfüllt | jede Lesung der Aufrufertabelle geht durch die Hülle; Fälle grün; eigene Proben und Mutationen unten |
| Jede Zelle mit Fall in ihrer Stufe, rot unter ihrer Mutation; Satztabelle stimmt | erfüllt | Protokolle des Implementers gelesen, alle rot; die von der Nacharbeit berührten sind dort oder hier auf dem neuen Code wiederholt |
| `@spec` und Matrix ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) | erfüllt | jeder neue Fall trägt ein Tag; `make spec-abdeckung` mit 0 Befunden |
| Gültige Stempel der Integrations- und Generator-Einheiten | erfüllt | Hash der fünf Einheiten auf `678e64b24` selbst berechnet, alle gleich dem Stempel; `make stempel-check` nennt keine |
| E2E an der Closure ([ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)) | erfüllt, kein Lauf fällig | siehe „E2E“ |
| `make gates` | erfüllt auf `678e64b24` | Protokoll Exit 0; der Nachweis nennt den Commit, sein Baum ist der des Commits |
| Review | erfüllt | frei; F-1 bis F-3 sind umgesetzt |
| Closure-Notiz, Register, Ausgang des Risikos | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der nächsten Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Das Verdoppeln in `due` sperrt auch eigene Aufträge über die Gruppengröße hinaus, ohne sie zu liefern. §6 nennt allein die fremden | Plan §6, „Aufwand“ | Plan | ja, Lesen | Grenze nicht genannt |

Einen Fehler im Code habe ich nicht gefunden.

**Zu V-1 genügt ein Satz in §6.** Der Fall setzt einen Adapter voraus, der fremde Zeilen in einer vollen Antwort
liefert. Die Übernahme ist eine eigene kurze Transaktion ohne Berechnung. Die Aufträge bleiben unverändert fällig, ein
anderer Worker überspringt sie bis zum Commit und findet sie im nächsten Lauf. Wortlaut, am Ende des Risikos „Aufwand“
vor „— **Ausgang:**“:

> Beim Verdoppeln sperrt `due` ebenso eigene Aufträge über die Gruppengröße hinaus, ohne sie zu liefern; sie bleiben
> unverändert fällig, und andere Worker überspringen sie bis zum Ende der Transaktion.

## Nacharbeit `570bf7bf0`

**Cursor in `ownPage`.** Die Prüfung weist keine zulässige Folge ab.

- Die Position der letzten Zeile steigt bei einem vertragsgemäßen Speicher mit jeder Lesung streng; sie kann also nicht
  schon in der Menge stehen, auch nicht gleich dem übergebenen Cursor sein.
- Eine leere Antwort hat keine Position und wird nicht geprüft; die Schleife endet mit ihr.
- Beim Wiederaufsetzen beginnt die Menge mit dem übergebenen Cursor. Sie lebt je Aufruf, ein späterer Aufruf ab
  derselben Stelle ist frei.
- Der Cursor hinter einer fremden Zeile trägt den eigenen Mandanten. Zwei Zeilen fielen nur zusammen, wenn sie sich
  allein im Mandanten unterscheiden; auch sie hätten denselben Schlüssel, die Folge wäre nicht aufsteigend.

**Cursor in `RecalculationCatchup.select`.** Ebenso: Jeder Aufruf beginnt von vorn, einen gespeicherten Stand gibt es
nicht, und die leere Seite am Ende ist ausgenommen. Ein Kreis endet mit `PERSISTENCE_UNAVAILABLE`; im Lauf über alle
Mandanten kommen die übrigen dennoch an die Reihe.

**Verdoppeln in `due`.**

- **Abbruch:** Die Schleife endet mit genug eigenen Aufträgen oder einer Antwort unter der Grenze. Diese wächst
  geometrisch, ein endlicher Bestand reicht also nicht unbegrenzt.
- **Überlauf:** Er verlangte eine volle Antwort mit mindestens 2^30 Zeilen im Speicher; praktisch ausgeschlossen. Die
  Aufrufer verlangen mindestens 1.
- **Höchstzahl:** `take(limit)` nach dem Filtern liefert die ersten eigenen in der Ordnung des Speichers. Ohne fremde
  Zeilen bleibt es bei einer Lesung.
- **Erneutes Lesen:** In PostgreSQL überspringt `SKIP LOCKED` die eigenen Sperren der Transaktion nicht; die zweite
  Lesung sieht die Zeilen der ersten wieder.

**Eigene Proben**, beide grün:

| Probe | Umfang |
|---|---|
| `due` und jede Seite der Hülle gegen das Soll, Seite um Seite bis zum Ende | jede Mischung eigener und fremder Zeilen bis Länge 8, Grenzen 1 bis 4 |
| Nachholen mit Anzahl und Rest gegen das Soll | jede Mischung aus fällig, nicht abgelaufen und fremd bis Länge 5, Gruppen 1 bis 3 |

## Eigene Mutationen

Wegwerfkopie von `678e64b24`, JDK 21, 160 Fälle aus `blf-engine` zu Neuberechnung, Nachweis, Vorschau und Hüllen;
unverändert grün.

| Datei | Mutation | Rot |
|---|---|---|
| `CheckedRecalculationStore.kt` | `due`: kurze Antwort ungefiltert geliefert | 2, ein fremder Auftrag geschrieben |
| `RecalculationRightCheck.kt` | Vermerke am Speicher ohne Hülle gelesen | 1 |
| `RuleGraphCalculationPreview.kt` | Vermerke am Speicher ohne Hülle gelesen | 1 |
| `CheckedStores.kt` | `ownPage`: ab der zweiten Lesung ungefiltert | 7 |
| `CheckedRecalculationStore.kt` | Hülle mit `PortableRecalculationBlocks`: Aufträge ungeprüft | 5 |
| `RecalculationCatchup.kt` | leere Seite von der Prüfung des Cursors nicht ausgenommen | 7 |
| `CheckedStores.kt` | `ownPage`: Ende nach den eigenen Zeilen (Plan, Q3) | 6 |
| `CheckedRecalculationStore.kt` | `unattachedCauses`: Cursor mit fremdem Mandanten (Plan, Q3) | 3 |
| `CheckedRecalculationStore.kt` | `blocks`: Cursor mit fremdem Mandanten (Plan, Q2) | 2 |

## Plan gegen Code

- **Aufrufertabelle:** Alle sieben Leser umhüllen den Speicher im Konstruktor. `RecalculationInputs.kt`,
  `RecalculationBlockAccess.kt`, `RecalculationBlockNotes.kt` und `RecalculationPriority.kt` sind unverändert und
  bekommen die Hülle durchgereicht.
- **Dateitabelle:** deckt den Diff; darüber hinaus ändert er nichts.
- **Mutationen „am Stand `570bf7bf0`“:** Das Protokoll nennt `0d98207ee`; dazwischen liegt allein der Review-Bericht.

## E2E

Die Einstufung „kein Auslöser“ ist richtig. Der Diff berührt `blf/core/blf-engine/`,
`blf/testing/blf-testing/src/test/`, `docs/`, `harness/sensors/test.md` und `stempel/`. Keine Datei liegt unter
`referenzanwendung/` oder `referenzanwendung-typen/`, keine gehört zum Rahmen, und kein Skript unter `tools/repo/`
ändert sich. Die Liste in [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 7 ist
geschlossen; die Stempel der Referenzanwendung liegen unter `stempel/` und zählen nicht.

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test`, `make contract-test`, `make spec-abdeckung`, `make stempel-check`, `make gates` (Implementer) | Nacharbeit bis `678e64b24` | Protokolle von `make spec-abdeckung`, `make stempel-check` und `make gates` gelesen, je Exit 0 |
| `make integration-test` (Implementer) | vor der Nacharbeit | Exit 0; die Hashes gelten auf `678e64b24` weiter |
| 160 Fälle unverändert, zwei Proben, neun Mutationen | `678e64b24` | wie oben |
| `make gates`, Integration, E2E | — | von mir nicht gefahren |

## Verdikt

**Frei: ja.**

## Ausstehend für die Closure

- V-1 in §6; Ausgang des Risikos, §7 mit Lerneintrag, Register.
- `main` einmischen: ohne Konflikt; seit `9fc83bcbd` kamen dort allein Planungsdokumente hinzu.
