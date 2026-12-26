# Review-Report: SPEC-428 Nr. 7, Abschalten bei übernommenen Prozessschritten — 2026-12-26

**Review-Art:** Design (Spezifikation) — Entwurf gegen Lastenheft, benachbarte Festlegungen und den Plan von
`slice-567`; dazu der eingebaute Text.

**Gegenstand:** Entwurf `abschalten-uebernahmen.md` gegen `main` `339d8eb89`, für `slice-784` der Zweigstand
`f146bb1ad`, gelesen am 2026-12-25; Einbau `2942908e1`, gelesen am 2026-12-26

**Skill:** `.harness/skills/reviewer.md` @ `530ba0573` · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-26

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-004, SPEC-428 Nr. 7, SPEC-434, SPEC-454 Nr. 3 c), SPEC-486 Nr. 5 e)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d)
- Pläne von `slice-567` und `slice-784`
- `AGENTS.md` (Hard Rules)

**Verfahren:** gelesen, kein Testlauf. Die Befunde K-1 bis K-4 stammen vom 2026-12-25 und sind sachlich unverändert;
ihre Kategorien kamen mit der Übertragung in diese Form hinzu („muss“ ist MEDIUM, „soll“ ist LOW).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| K-1 | MEDIUM | Der Entwurf sagt für jede nicht begonnene Einheit „nie den letzten“ Versuch zu. Das gilt nur für Einheiten, die hinter einer anderen warten: Eine allein übernommene verliert ihn, wenn die Frist zwischen Übernahme und Beginn endet. „War es ihr letzter Versuch, endet sie“ ist zudem zu allgemein, etwa nach einer Mandantensperre oder bei ungewissem Schreiben eines Provisionierungsauftrags. | SPEC-454 Nr. 3 c), SPEC-434, SPEC-486 Nr. 5 e) | Entwurf, Text zu SPEC-428 Nr. 7 | nein, Review | Zusage weiter als die Regel |
| K-2 | MEDIUM | Der Entwurf verweist für das Abschalten auf SPEC-486 Nr. 5 e). Dort stehen nur a), b) und der Absturz. | SPEC-486 Nr. 5 e) | `spec/specification.md` · „Das gilt nach a), nach b) und nach einem Absturz.“ | nein, Review | Verweis auf Regel ohne den Fall |
| K-3 | MEDIUM | Der neue Lauf in W4 gilt dem Wortlaut nach auch für `RECALCULATION`. `RecalculationWorker.close` wartet ohne Frist, der Fall ist dort erst mit `slice-522` herstellbar. Hingenommener Rest, Satztabelle und berührte Spec-Stelle fehlen. | Entwurf; SPEC-428 Nr. 7 | Plan von `slice-567`, §1 und §3 | nein, Review | Zelle nicht herstellbar |
| K-4 | LOW | „Nicht begonnener Schritt: nein“ im Entwurf ist zu weit, aus demselben Grund wie K-1. Die Anleitung braucht nach `slice-567` einen neuen Text. | K-1 | Entwurf; `docs/user/komposition.md` | nein, Review | Zusage weiter als die Regel |

### Antworten auf die Fragen des Auftrags

| Frage | Antwort |
|---|---|
| SPEC-486 Nr. 5 e): nie den letzten Versuch? | **Für wartende Einheiten ja:** Vor ihrem letzten Versuch steht keine Einheit hinter einer anderen. **Für eine allein übernommene nein:** Zwischen dem Commit der Übernahme und der ersten Transaktion des Schritts kann die Frist enden, sofort bei Frist 0, die SPEC-434 zulässt, oder der Prozess beendet werden. Dann ist der Versuch verloren, ohne dass der Schritt begann |
| Zwei Fäden (`slice-784`)? | Ändert nichts: Jeder Faden hat seine eigene Übernahme, die Grenze hängt allein an der Instanz. Das Fenster besteht je Faden |
| `stepMaxAttempts` 1? | Jede Instanz wird allein übernommen, keine wartet. Es bleibt dasselbe Fenster; dort endet sie `FAILED` ohne jeden Lauf |
| „Höchstens einen“? | Je Übernahme. Endet ein Versuch dazwischen mit Ausgang, kann dieselbe Instanz später erneut einen verlieren, nie den letzten |
| Deckt `slice-567` es ab? | Den Bau ja (Dateien, W4, W14). Der neue Lauf und die Zuordnung brauchen K-3 |
| Rest klar benannt? | Im Entwurf ja, aber nur für begonnene Schritte. In SPEC-428 und im Plan fehlte er (K-1, K-3) |

### Wortlaut

**K-1, SPEC-428 Nr. 7**, statt der zwei neuen Sätze des Entwurfs:

> Eine Einheit mit Lease, die so offen bleibt, zählt nach ihrem Abschnitt wie nach einem Absturz. War es ihr letzter
> Versuch, gilt statt der Wiederaufnahme, was ihr Abschnitt für diesen Fall festlegt; eine Prozessinstanz endet dann in
> `FAILED`, und ein Entzug, den sie bewirken sollte, bleibt aus. Wartete die Einheit bei `RECALCULATION` oder
> `PROCESS_STEP` hinter einer anderen derselben Übernahme auf ihren Lauf, verliert sie nach SPEC-486 Nr. 5 e) allein
> diesen Versuch, und er ist nie ihr letzter.

**K-2, SPEC-486 Nr. 5 e)**, statt „Das gilt nach a), nach b) und nach einem Absturz.“:

> Das gilt nach a), nach b), nach einem Absturz und beim Abschalten nach Ablauf der Frist (SPEC-428 Nr. 7).

**K-3, Plan von `slice-567`:**

- W4, eigener Lauf „Abschalten“, allein `PROCESS_STEP`. Die Gruppengrenze für `RECALCULATION` belegen W4 und W14.

  > eigener Lauf „Abschalten“, `PROCESS_STEP`, zwei Fäden: A, B und C sind in dieser Folge fällig, C trägt einen Entzug
  > und steht vor dem letzten Versuch; ebenso mit C bei `maxAttempts` 1. A läuft über die Frist, B wartet hinter A. Den
  > zweiten Faden hält eine Instanz eines anderen Mandanten an. Danach arbeitet ein neuer Kern nach Ablauf der Leases
  > weiter. Erwartet: C ist nicht übernommen und `stepAttempts` von C vor seinem Lauf unverändert, sein Entzug wirkt; A
  > und B haben je einen Versuch verloren und laufen je allein. Rote Mutation: Die Grenze vor dem letzten Versuch
  > entfällt, C endet `FAILED`.

- §1 „Hingenommen“, neu:

  > Beim Abschalten verliert ein Schritt seinen letzten Versuch, wenn er bis zur Frist nicht fertig ist oder wenn die
  > Frist zwischen seiner Übernahme und seinem Beginn endet; ebenso, wenn die Plattform den Prozess vorher beendet. Die
  > Instanz endet `FAILED`, und ein Entzug bleibt aus.

- Satztabelle, neue Zeile: „`SPEC-428` Nr. 7: Einheit mit Lease nach der Frist | W4, Lauf ‚Abschalten‘; Frist der
  Neuberechnung: Ausnahme, slice-522“. Berührte Spec-Stellen: `SPEC-428` Nr. 7.

**K-4, `docs/user/komposition.md`** nach `slice-567`; im Entwurf heißt es „Wartender Schritt: nein; ein allein
übernommener nur, wenn die Frist genau vor seinem Beginn endet“:

> Schritte, die hinter einem anderen warteten, verlieren dabei höchstens diesen Versuch, nie den letzten. War es für den
> laufenden Schritt der letzte erlaubte Versuch, endet die Instanz `FAILED`, und ein Entzug bleibt aus. Erlauben Sie
> deshalb mehr als einen Versuch und wählen Sie die Frist länger als den längsten Schritt; so lange muss auch Ihre
> Plattform warten.

## Einbau

Der Nutzer hat die Übernahme nach Angabe des Koordinators am 2026-12-26 freigegeben. Gelesen ist `2942908e1`; darin
liegt `slice-784` in `done/`.

| ID | Stand |
|---|---|
| K-1 | wörtlich in SPEC-428 Nr. 7, unmittelbar nach „`unfinished` zählt es“ |
| K-2 | wörtlich in SPEC-486 Nr. 5 e) |
| Historie | eine Zeile vom 2026-12-26 nennt beide Stellen und gibt sie richtig wieder; kein Verweis auf ADR oder Slice |
| K-3 | **offen**, hält den Einbau nicht auf. Der Plan führt inzwischen W15 (Abschalten hinter einem laufenden Schritt, letzter Versuch mit Entzug). Es fehlen darin: Lauf über die Frist, angehaltener zweiter Faden, `maxAttempts` 1. Ebenso fehlen der Satz unter „Hingenommen“, die Zeile der Satztabelle und die berührte Spec-Stelle |
| K-4 | **offen bis `slice-567`.** Die Anleitung beschreibt heute richtig, was gebaut ist: Auch nicht begonnene Schritte verlieren einen Versuch, und es kann der letzte sein |

W15 ersetzt den in K-3 vorgeschlagenen eigenen Lauf in W4, sobald es die drei fehlenden Angaben trägt; die Zeile der
Satztabelle nennt dann W15.

**Passung am heutigen Stand:**

- **SPEC-454 Nr. 3 c):** passt. Der Ablauf zählt als gescheiterter Versuch, nach einer Mandantensperre nicht; „nach
  ihrem Abschnitt“ nimmt diese Ausnahme mit.
- **SPEC-434:** passt. Bei Frist 0 bleibt eine allein übernommene Einheit unbegonnen; der Text sagt für sie keinen
  Schutz des letzten Versuchs zu.
- **[LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d):** passt. Eine Prozessinstanz,
  deren Retry-Policy erschöpft ist, bleibt gescheitert.
- **`slice-784`:** passt. `ProcessWorker.close` wartet höchstens die Frist, und nach `CLOSED` schreibt kein Schritt mehr
  fest; seine Lease läuft ab. Die Grenze der Gruppe nach SPEC-486 Nr. 5 e) baut erst `slice-567`. Bis dahin ist die
  Zusage für wartende Einheiten festgelegt, aber nicht erfüllt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-454, SPEC-004 | geprüft, kein Widerspruch in der Sache; zu allgemeiner Satz des Entwurfs mit K-1 behoben |
| [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | geprüft, ohne Befund; sie schweigen zur Zählung beim Abschalten |
| [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | geprüft, ohne Befund; nimmt allein die Sperre des Mandanten von der Zählung aus |
| Zwei Fäden, `stepMaxAttempts` 1 | geprüft, ohne weiteren Befund |
| Weg des Entwurfs: nicht zurückgeben, keine ADR, kein Change Request | geprüft, ohne Befund |
| Decken-Regel im Einbau | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zusage weiter als die Regel · Verweis auf Regel ohne den Fall · Zelle nicht
herstellbar

## Verdikt

**Merge-blockierend:** nein. Der Entwurf trug mit K-1 bis K-3; K-1 und K-2 sind eingebaut. K-3 ist vor dem Start von
`slice-567` in dessen Plan zu übernehmen, K-4 mit seinem Bau.

**Hingenommen:** Ein Abschalten kann einen Entzug im letzten Versuch weiter dauerhaft verhindern, bei nur einem
erlaubten Versuch schon beim ersten.

**Übergabe:** an den Planner von `slice-567` für K-3 und K-4.
