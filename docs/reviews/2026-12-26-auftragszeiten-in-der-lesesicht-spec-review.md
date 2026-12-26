# Review-Report: Entwurf „Zeiten eines Auftrags in der Lesesicht“ — 2026-12-26

**Review-Art:** Spec — gegen Lastenheft, ADR, Spezifikation und Konventionen.

**Gegenstand:** Entwurf mit Patch gegen `7bdf09ac2`, gelesen gegen `af2233627`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-26

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v7.0.0` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v7.0.0` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- Entwurf und Patch, dazu die Abstimmung mit der Fachdomäne Open NET als Bedarf
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Löschumfang),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
- SPEC-119 Nr. 3, SPEC-451, SPEC-483, SPEC-674, SPEC-675, SPEC-677, SPEC-678 Nr. 1, SPEC-679, SPEC-682
- `AGENTS.md` (Hard Rules)

Der Lauf hat den Patch in einem eigenen Klon auf `af2233627` angewendet, die Historie-Zeile von Hand angehängt und
d-check über den ganzen Baum gefahren: keine Befunde. Code gibt es zu dem Entwurf noch nicht.

---

## Findings

- **F-1 · MEDIUM · Zusage zur Seitenfolge stimmt nicht**
  - Befund: SPEC-675 Nr. 5 f) sagt, durch die Ordnung nach `desiredVersion` und `orderId` erscheine ein neuer Auftrag
    „nie hinter einem schon gelesenen“. Zu derselben `desiredVersion` können weitere Aufträge entstehen (SPEC-677
    Nr. 1 f), Nr. 7 d) und f), Nr. 9 a)). Ihre `orderId` ist nicht geordnet; ein solcher Auftrag kann vor oder hinter
    dem `cursor` liegen.
  - Folge: Nichts erscheint doppelt und kein vorhandener fehlt. Ein während des Lesens angelegter kann aber in diesem
    Durchlauf fehlen, ohne dass die Spezifikation es sagt.
  - Verifizierbar: ja, zwei Aufträge gleicher `desiredVersion` mit `limit` 1
- **F-2 · MEDIUM · Stand nach gescheitertem erstem `read` ist nicht geprüft**
  - Befund: Der Text speichert `firstTargetCallAt` auch dann. `PRV-CT-228` liest die Zeiten nach `UNREADABLE` aber erst,
    wenn eine zweite Übernahme gelungen ist. Eine Umsetzung, die die Zeiten bei offenem Auftrag erst später
    schreibt, bliebe grün. Genau diesen Stand braucht Open NET.
  - Verifizierbar: ja, Lesen zwischen erstem Ende und zweiter Übernahme
- **F-3 · LOW · Gehaltene Zeiten bei gescheiterter Transaktion**
  - Befund: „schreibt sie mit der nächsten Transaktion“ lässt offen, was gilt, wenn diese zurückgerollt wird oder ihr
    Ausgang unbekannt ist (SPEC-677 Nr. 2 h), SPEC-253 Nr. 10 c)). Möglich wären verlorene oder doppelt gezählte
    Dauern bei wahrem `timesComplete`.
  - Verifizierbar: ja, zurückgerollte Transaktion nach dem ersten `read`
- **F-4 · LOW · Deutung der Differenz gilt nur bei vollständigen Zeiten**
  - Befund: SPEC-675 Nr. 5 f) nennt die Zeit von `createdAt` bis `closedAt` ohne `targetTime` „alles außerhalb des
    Connectors“. Ist `timesComplete` falsch oder fehlen nach einem Restore Aufrufe, enthält sie auch Zeit im Connector.
  - Verifizierbar: ja, am Text
- **F-5 · LOW · Fremde Beendigung ohne Fall**
  - Befund: `timesComplete` wird auch falsch, wenn eine andere Transaktion eine laufende Bearbeitung beendet, etwa die
    Stilllegung mit Rest (SPEC-675 Nr. 7 f) (3)). `PRV-CT-228` prüft allein die abgelaufene Lease.
  - Verifizierbar: ja, Stilllegung während eines `read`
- **F-6 · LOW · Patch passt am Dateiende nicht**
  - Befund: Zehn Bereiche passen, der letzte (Historie) nicht, weil `af2233627` dort Zeilen angehängt hat.
  - Verifizierbar: ja, `git apply --check`
- **F-7 · INFO · `createdAt` liegt kurz vor dem Commit**
  - Befund: [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
    misst ab dem Commit. Der Unterschied ist die Restdauer der Transaktion; der Entwurf benennt ihn.
    `createdAt` ist keine Messung nach dieser Anforderung. Keine Änderung nötig.

### Vorschläge

**F-1**, SPEC-675 Nr. 5 f), statt „bei gleicher nach `orderId`; … gelesenen.“:

> bei gleicher aufsteigend nach `orderId` (SPEC-441 Nr. 4 e)). Kein Auftrag erscheint in einem Durchlauf doppelt, und
> keiner, der bei dessen Beginn bestand, fehlt; ein währenddessen angelegter kann fehlen.

`PRV-CT-228`, statt „ein zwischen zwei Seiten angelegter verdoppelt und verdrängt keinen“:

> zwischen zwei Seiten entsteht, je eigener Lauf, ein Auftrag mit höherer `desiredVersion`, einer mit der des `cursor`
> und kleinerer `orderId` und einer mit dieser und größerer `orderId`: Die drei zuvor angelegten erscheinen in jedem
> Lauf genau einmal, von den neuen allein der letzte

Rote Mutation: Seite über einen Versatz statt über den `cursor`.

**F-2**, `PRV-CT-228`, neuer Lauf:

> **Gescheiterter erster Aufruf:** je ein Auftrag, dessen erster `read` `UNREADABLE` mit `CONNECTOR_RETRYABLE` bzw. mit
> `CONNECTOR_PERMANENT_FAILURE` liefert, und einer, dessen erster `apply` `STOPPED` bzw. `UNKNOWN` liefert: Nach dem
> Ende dieser Bearbeitung und vor jeder weiteren Übernahme nennen `orders` und `openOrders` den Zeitpunkt des ersten
> Aufrufs, die bisherige `targetTime` und `timesComplete` wahr, `closedAt` ist leer

Rote Mutationen: Zeiten allein nach gelungenem Aufruf gespeichert; erst mit dem ersten `PROCEED`; erst mit der nächsten
Übernahme.

**F-3**, SPEC-674 Nr. 3, Punkt „Speichern“, am Ende:

> Gespeichert sind sie erst mit dem Commit. Scheitert die Transaktion, hält der Worker sie für die nächste; ist ihr
> Ausgang unbekannt, stellt er ihn vorher am gespeicherten Auftrag fest. Keine Dauer zählt doppelt.

Fall: Die erste schreibende Transaktion nach dem `read` wird zurückgerollt, die nächste gelingt; `firstTargetCallAt` ist
der des `read`, seine Dauer zählt einmal. Rote Mutationen: Werte vor dem Commit verworfen; Dauer erneut addiert.

**F-4**, SPEC-675 Nr. 5 f), Satzanfang:

> Ist `timesComplete` wahr, ist die Zeit von `createdAt` bis `closedAt` ohne `targetTime` alles außerhalb des Connectors

und am Ende des Restore-Satzes: „zeigt `timesComplete` nicht, und die Differenz kann dann Zeit im Connector enthalten.“

**F-5**, `PRV-CT-228`:

> **Fremdes Ende:** Eine Stilllegung mit Rest verwirft den Auftrag während eines `read` in `RECONCILING`; der Worker
> kehrt danach zurück: `closedAt` ist der Zeitpunkt der Stilllegung, `timesComplete` falsch, und nichts ändert sich mehr

Rote Mutation: Kennzeichen allein bei der Übernahme gesetzt.

**F-6:** Historie-Zeile hinter die heute letzte Zeile setzen, Datum der Übernahme eintragen. Der noch offene Entwurf zum
Abschalten hängt an derselben Stelle an; wer als Zweiter übernimmt, setzt seine Zeile neu.

## Negativbefunde

- **Bedarf:** gedeckt. Eine Summe, kein eigener Speicher nötig,
  Seiten je Ressource, offene Aufträge lesbar, ein lesender
  erster Aufruf zählt, nach einem Absturz genügt `timesComplete`.
- **Erster Aufruf auf jedem Ausgang:** `RETRYABLE`, `OUTCOME_UNKNOWN` (Zustand `RECONCILING`), `QUARANTINED`,
  `STOPPED` und
  belegtes Ziel schreiben den Auftrag ohnehin unter der Lease; die Zeit ist damit gespeichert. Nach verlorener Lease
  fehlt sie, und `timesComplete` ist falsch.
- **Keine zusätzliche Transaktion, keine weitere Sperre:** trifft zu; dieselbe Zeile in denselben Transaktionen.
- **SPEC-119, 451, 483, 674, 675, 677, 679:** kein Widerspruch. Tabellen und Sicht von `iam` bleiben unverändert.
- **Löschumfang:** Zeitpunkte bleiben nach
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
  ausdrücklich; `targetTime` trägt keinen Wert des Objekts.
- **Berechtigung und Offenlegung:** `orders` fragt vor der Prüfung von `limit`; unbekannte, fremde und nicht erlaubte
  Ressourcen antworten gleich mit `ACCESS_DENIED`. Der `cursor` wird erst danach geprüft.
- **Index:** Die Spezifikation legt für diese Tabelle keinen fest; der Entwurf nennt ihn unter Kosten. Er gehört in den
  Slice-Plan.
- **`iam`:** `timesComplete` falsch ist richtig, weil dort nichts gemessen wird; `orders` ist für `iam` verweigert.
- **Lastenheft und ADR:** keine Änderung nötig. Es entsteht keine neue Zusage an den Betrieb und keine neue Grenze.
- **Seit `7bdf09ac2`:** In `spec/` änderte allein `af2233627` etwas, zur Audit-Kette der Installation; nichts davon ist
  berührt. slice-771, slice-784 und slice-785 änderten die Spezifikation nicht.
- **Decken-Regel und Kennung:** kein Verweis auf ADR oder Slice; `PRV-CT-228` ist frei.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 1 |

## Verdikt

Kein Befund blockiert: kein Widerspruch zu Lastenheft oder ADR, kein Verstoß gegen die Decken-Regel, keine Zusage ganz
ohne Prüfform. F-1 bis F-6 gehen an den Verfasser und sollten vor der Übernahme eingearbeitet sein. Ob der Entwurf
aufgenommen wird, entscheidet der Nutzer.
