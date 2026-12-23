# Review-Report: Plan zu slice-680, unbekannter Ausgang am Keycloak-Connector — 2026-12-23

**Review-Art:** Plan-Review, zugleich Startreview — gegen Spezifikation, angenommene ADRs und den Bestand auf `main`.

**Gegenstand:** slice-680 am Commit `8c2cc6632448b8aba5cf6b2ea2de74822236e8cb` auf `plan-start`, seither unverändert.
Code am Commit `871f36d684d3ec4f2d182497a526910231758de5` auf `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p)
- SPEC-137 Nr. 11, SPEC-220 Nr. 5, SPEC-225 Nr. 3, SPEC-450 Nr. 6, 7 und 10, SPEC-542 Anm. 10
- [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md) und der Report `2026-12-23-adr-0188-review`
- Report `2026-12-23-plaene-slice-541-673-bis-678-review` (F-4)
- `Rejections.kt`, `KeycloakTarget.kt`, `OrderProcessor.kt`, `OrderStateMachine.kt`, `DesiredStateRecorder.kt`, das
  Testkit und die Tests dazu

**Vorgehen:** Code, Tests und Texte gelesen. Kein Test und keine Mutation gefahren. „Rot“ und „grün“ unten folgen aus
dem Code, bei F-1 zusätzlich aus einem bestehenden Test.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert den Start | Der zweite Punkt beschreibt am Worker einen Fehler, den es nicht gibt. `beforeWrite` speichert vor dem ersten schreibenden Aufruf `outcomeUnknown`. Nach `STOPPED` wählt `OrderStateMachine.stopped` deshalb `RECONCILING`, sobald in diesem Versuch ein Aufruf gesendet wurde, auch ohne `failure`. Der nächste Lauf liest zuerst, und eine neue Sollversion verwirft den Auftrag nicht vorher. W-3, W-4 und der zweite Teil von W-5 sind heute grün, nicht rot; „Rot vor Grün“ ist für W-3 und W-4 nicht erfüllbar. Der erste Teil von W-5 („ohne `failure` wie bisher `RETRYABLE`“) stimmt allein ohne gesendeten Aufruf. Nach ihm und seiner Mutation gebaut, ginge ein Auftrag nach gesendetem Aufruf ohne Lesen weiter; das schwächt den Bestand. | SPEC-450 Nr. 6 g), SPEC-225 Nr. 3 b) (3) | slice-680 §1, §2, §3 (`OrderProcessor.kt`, W-3 bis W-5), §6 | ja, `AusnehmungsschutzTest`, „eine Ausnehmung nach dem ersten Schreiben hält jedes weitere auf“ | Behauptung über den Bestand nicht am Code geprüft |
| F-2 | LOW | Das Ziel sagt „immer, gleich welche Fehler davor oder danach kamen“. §1 nimmt den Abbruch wegen fehlender Anmeldung oder ungesicherter Verbindung aus; er verdeckt einen früheren unbekannten Ausgang weiterhin. | SPEC-137 Nr. 11 d) | slice-680 §1 „Ziel“ | ja, Lesen | Ziel weiter als Umfang |

## Wortlaut zu den Befunden

**F-1,** §1 „Herkunft“, zweiter Punkt:

> - `KeycloakTarget.apply` liefert nach `STOP` `STOPPED` ohne `failure`, auch wenn vorher ein Aufruf unbekannt endete.
>   Das weicht von `SPEC-450` Nr. 6 b) ab. Am heutigen Worker hat es keine Folge: Er geht nach jedem gesendeten Aufruf
>   mit `RECONCILING` weiter und liest zuerst. Der Adapter aus slice-660 braucht die Angabe.

Der Satz davor heißt dann „Der erste verliert den unbekannten Ausgang, der zweite verschweigt ihn“; „Folge“ gilt allein
für den ersten Punkt. Der Hinweis auf eine Bestätigung im Review zu
[ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md) gilt ebenfalls nur für ihn: Dieses Review sagt, dass
sich `main` nach `STOP` richtig verhält.

**F-1,** §2, zweiter Liefer-Punkt:

> **`STOP` nach unbekanntem Ausgang:** `STOPPED` nennt ihn in `failure`; K-6 und K-7 sind grün, ihre Mutationen rot. Der
> Worker bleibt unverändert; W-3 bis W-5 halten sein Verhalten.

„Rot vor Grün“ nennt K-1 (429 vor 503) und K-6.

**F-1,** §3: Die Zeile zu `OrderProcessor.kt` entfällt. W-1 und W-2 behalten ihren Text; die übrigen W-Zellen:

> | W-3 `STOPPED` nach gesendetem Aufruf | W, `SPEC-450` Nr. 6 b) und g) | `STOPPED` mit `OUTCOME_UNKNOWN` und, eigener
> Lauf, ohne `failure`: `RECONCILING` mit `outcomeUnknown`; der nächste Lauf liest zuerst | grün | `STOPPED` führt
> immer nach `RETRYABLE` und setzt `outcomeUnknown` zurück |
>
> | W-4 Überholt während des Aufrufs | (Erwartung unverändert) | grün | wie W-3 |
>
> | W-5 `STOPPED` ohne gesendeten Aufruf | W, `SPEC-450` Nr. 6 g) | `RETRYABLE`, kein Versuch gezählt. Eine Ausnehmung,
> die zwischen zwei Entzügen entsteht, nach unbekanntem erstem: `RECONCILING`, nicht ihr Grund | grün | Jedes `STOPPED`
> führt nach `RECONCILING`; Grund der Ausnehmung geht vor |

In §4 entfällt `OrderProcessor.kt` aus der Startbedingung; an seine Stelle tritt `open-iam-provisioning`, weil dort
Tests geändert werden. In §6 entfällt der erste Punkt.

**F-2,** §1 „Ziel“:

> Hat ein Entzug am Keycloak-Ziel einen unbekannten Ausgang, erfährt es der Auftrag auch dann, wenn andere Entzüge
> desselben Aufrufs scheitern oder er angehalten wird.

## Antworten auf die Fragen

**1. Stimmt der Fehler?** Der erste ja: `Collected.outcome()` nimmt bei 429 vor 503 die 429. Der Worker setzt
`outcomeUnknown` zurück und geht nach `RETRYABLE`; `DesiredStateRecorder` verwirft den Auftrag dann schon in der
Transaktion der neuen Sollversion. Die beschriebene Folge ist erreichbar. Der zweite nur zur Hälfte (F-1).

**2. Zweiter Punkt hinein oder abtrennen?** Die Hälfte am Connector bleibt: dieselben zwei Dateien, derselbe
Vertragsfall, wenige Zeilen. Die Hälfte am Worker entfällt ganz; abzutrennen ist nichts.

**3. Tests heute rot begründet?** K-1 (429 vor 503), K-2, wo 429 vor 503 kommt, und K-6 ja. K-3, K-4, K-5 und K-7 sind
richtig als grün genannt. W-1 und W-2 sagen richtig, dass allein der Rang des Doubles sie rot macht; den Beleg am echten
Connector gibt K-1. T-1 ist am echten Ziel herstellbar: Der Aufbau entzieht zwei Gruppen in getrennten Aufrufen und
bildet beide Fehlerklassen auf 429 und 500 ab.

**4. Richtiger Ort?** Ja, mit F-1: Der Rang gehört in `Rejections.kt`, die Angabe bei `STOPPED` in `KeycloakTarget.kt`.

**5. Trennung zu slice-660?** Sauber. slice-660 führt U-50 und U-55 als Bestand über den Adapter, ändert `Rejections.kt`
nicht und startet erst nach slice-680. `lockShared` (U-56) bleibt dort.

**6. E2E-Auslöser?** Richtig beurteilt. Die Liste in SPEC-542 Anm. 10 Nr. 7 ist geschlossen und nennt weder Connector
noch Worker; der Plan ändert keine Datei unter `referenzanwendung/`, `referenzanwendung-typen/` oder eines der
E2E-Skripte. Geschuldet ist die Integrationseinheit des Connectors, und die nennt der Plan.

**7. Gemeinsame Quelldateien?** Keine. slice-302 (Zweig) und slice-617 (Zweig und nicht committeter Stand) ändern weder
den Connector noch `open-iam-provisioning` noch `open-iam-testing`; slice-650 nennt in §3 keine davon. Gemeinsam sind
`docs/developer/spec-abdeckung.md` und `stempel/`, wie der Plan sagt.

## Grenze dieses Reviews

- Ob die Mutationen rot werden, zeigt erst der Bau.
- slice-650 ist nur nach seinem Plan verglichen, weil es noch keinen Zweig hat.

## Negativbefunde

- Kein Verlust an einer dritten Stelle: Nach einem unbekannten Entzug folgt kein neues Recht, und ein Lesefehler danach
  verdeckt ihn nicht.
- Keine Änderung an einem Port; der Signaturstand bleibt.
- Kein Satz der zitierten Stellen ohne Zelle oder begründeten Ausschluss.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

## Verdikt

**Nach Einarbeitung von F-1 startbereit.** Der Fehler im Rang ist echt und die Korrektur richtig geschnitten. Mit dem
Wortlaut oben wird der Slice kleiner, und ein weiteres Review braucht es nicht. Die Frage nach der Baufreigabe geht
danach an den Operator und beschreibt eine Änderung allein am Connector, ohne Änderung am Worker.
