# Review-Report: slice-785 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-785 (Provisionierungsaufträge in der festgelegten Sperrfolge bearbeiten) mit P1 bis P13,
Commit `708d596e4` auf dem Zweig plan-start; Code von `open-iam-provisioning` auf `main`, Commit `2c653cfc4`. Die Texte
zu Spezifikation und Lastenheft sind noch Entwürfe: `s-prov-sperrfolge-r2`, `lh-0136-mandantensperre` und
`s-prov-mandantensperre-r2`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Planwortlaut und Review zu den Sperren im Abschluss einer Activity samt beiden Nachträgen
- SPEC-119 Nr. 3, SPEC-301 Nr. 1 f) und Nr. 6 a), SPEC-386 Nr. 6, SPEC-441 Nr. 2, SPEC-446 Nr. 7 d), `SEC-31`
- Pläne zu slice-190, slice-568, slice-660, slice-745, slice-777
- Code: `OrderProcessor.kt`, `OrderWriter.kt`, `Accounts.kt`, `OrderStateMachine.kt`, `DesiredStateRecorder.kt`,
  `ProvisioningMutationParticipant.kt`, `ObjectComponent.kt`, `PostgresUnitOfWork.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Datenbank. Der Deadlock ist nicht nachgestellt; er folgt aus
dem Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Slice trägt zwei Änderungen mit verschiedenen Voraussetzungen. Die Sperrfolge braucht allein `s-prov-sperrfolge-r2`. P11 bis P13 brauchen zusätzlich das Lastenheft 0.136.0 und seine Freigabe. Ungeschnitten wartet die Sperrfolge darauf. Der Plan sieht den Schnitt erst als Rückführung vor. | `modul-05-planning-harness.md`, Ziel-Form Slice | Plan §2, §4 | nein — Schnitt | Schnitt verzögert die Abhilfe |
| F-2 | MEDIUM | P5 und P6 sind so nicht ausführbar. Beide Seiten sollen nach ihrer ersten Zeilensperre anhalten. Im behobenen Stand wollen beide zuerst dieselbe Zeile: Die zweite wartet in der Datenbank und erreicht ihren Haltepunkt nie, der Fall hängt. | Plan §3, P5 und P6 | `OrderProcessor.kt` · `claim`; `DesiredStateRecorder.kt` · `record` | ja — Fall unten | Zelle nicht ausführbar |
| F-3 | MEDIUM | Der Rechtezähler macht die Lease-Prüfung unsicher. `beforeWrite` liest die Uhr vor der Transaktion und prüft damit den Rest der Lease. Künftig kann die Transaktion lange auf den Rechtezähler warten, etwa hinter einer Aktivierung. Danach gibt sie den Aufruf mit einem veralteten Zeitpunkt frei: Der Rest reicht nicht mehr, und die neue Lease endet zu früh. Ein zweiter Worker kann übernehmen, während der erste noch schreibt. | SPEC-119 Nr. 3, „Reicht ihr Rest … nicht“ | `OrderProcessor.kt` · `beforeWrite`; ebenso `claim` | ja — Fall unten | Neue Wartezeit nicht bedacht |
| F-4 | MEDIUM | Zwei Stellen der Sperrfolge fehlen in der Dateitabelle. `DesiredStateRecorder.kt` nimmt die Ziele in der Reihenfolge der Konfiguration, nicht nach `targetId`. Drei Relationswege in `blf-engine` sperren die Paare vor den Ereignissen. Beides nennt der Nachtrag des Spezifikationsreviews. | SPEC-386 Nr. 6 (Entwurf); SPEC-440 Nr. 5 l) | Plan §3, Dateitabelle, P4; `DesiredStateRecorder.kt` · `changed`; `ObjectComponent.kt` · `createRelation`, `deleteRelation` | ja — P4 | Umfang fehlt im Plan |
| F-5 | LOW | P5, P6 und P10 stehen als „Integration mit PostgreSQL“, die Fälle liegen aber unter `referenzanwendung/src/durchstich/`. Das ist die Stufe E2E. `open-iam-provisioning` hat keine Integrationseinheit. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) | Plan §3 | ja — Lesen | Teststufe falsch benannt |
| F-6 | LOW | P13 prüft allein lesende Wiederholungen. Der Entwurf sagt auch zu, dass ein unterbrochener letzter Versuch nicht verbraucht ist. | SPEC-301 Nr. 6 a) (1) (Entwurf) | Plan §3, P13 | ja — Fall unten | Satz ohne Zelle |
| F-7 | LOW | Zu P9 fehlt der Ort. Ein Messlauf für Provisionierungsaufträge besteht nicht; `make skalierungsmessung` misst sie nicht. | Maintainability | Plan §3, P9 | ja — Suche | Umfang fehlt im Plan |
| F-8 | LOW | `OrderProcessor` bekommt den `CounterStore`. Rund 25 Testaufrufe bauen die Klasse. Mit einem Vorgabewert liefe der Worker still ohne Sperre weiter. | SPEC-386 Nr. 6 | Plan §3, Dateitabelle | ja — Suche | Stilles Unterlassen |

## Schnitt

| Teil | Inhalt | Beginn |
|---|---|---|
| slice-785, Sperrfolge | P1 bis P10 mit den Ergänzungen unten | sobald `s-prov-sperrfolge-r2` auf `main` steht; vor slice-777 |
| Neuer Slice, Sperre des Mandanten im laufenden Versuch | P11 bis P13, `OrderStateMachine.kt` | nach slice-785, sobald Lastenheft 0.136.0 und `s-prov-mandantensperre-r2` auf `main` stehen |

P10 bleibt in slice-785: SPEC-301 Nr. 6 a) verlangt schon heute, dass im gesperrten Mandanten keine Übernahme
stattfindet. Der gemeinsame Eingang für ändernde Transaktionen entsteht dort; der neue Slice ergänzt ihn um die Prüfung
des Mandanten. Beide liegen vor slice-660.

Die drei Relationswege aus F-4 gehen an slice-568. So berührt slice-785 `blf-engine` nicht und wartet nicht auf dessen
Reihe.

## Wortlaut

**F-1:** in slice-785 P11 bis P13, die Zeile zu `OrderStateMachine.kt`, den Absatz „Sperre des Mandanten während eines
laufenden Versuchs“, die „Grenze“, die Zeilen zu SPEC-301 Nr. 6 a) (1) bis (3) und SPEC-210 und die zweite Bedingung der
Einplanung in den neuen Slice verschieben. Dritter Liefer-Punkt in slice-785:

> - [ ] **Zielaufruf und Übernahme:** Kein Zielaufruf hält eine Sperre, und im gesperrten Mandanten beginnt keine
>       Übernahme. P7 und P10 sind belegt, ihre Mutationen rot.

In der Zeile zu `OrderProcessor.kt` bleibt für slice-785: `claim` sperrt nach dem Rechtezähler den Mandantensatz
geteilt. In P4 steht der Mandantensatz dann allein bei der Übernahme.

**F-2, Absatz unter der Matrix ersetzen:**

> P5 und P6 halten allein die erste Seite an, nach ihrer ersten Zeilensperre. Die zweite startet danach. Sobald sie ihre
> zweite Zeilensperre anfordert oder die Datenbank sie als wartend meldet (`pg_blocking_pids`), läuft die erste weiter;
> der Fall wartet auf dieses Signal, nicht auf eine Zeit. Jede Folge ist ein eigener Lauf.

In P5 „beide halten nach ihrer ersten Zeilensperre an, in beiden Folgen“ ersetzen durch „eine hält nach ihrer ersten
Zeilensperre an, in beiden Folgen“. Unter der Mutation hält jede Seite eine Zeile und fordert die der anderen: Das ist
der Deadlock.

**F-3, neue Zelle in slice-785:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P14 | eine andere Transaktion hält den Rechtezähler ausschließlich, während der Worker (a) übernimmt, (b) einen schreibenden Aufruf freigibt; die Uhr läuft dabei weiter, bei (b) einmal bis der Rest der Lease gerade reicht, einmal darüber hinaus | (a) und (b) Lease ab dem Zeitpunkt nach der Sperre; (b) darüber hinaus `STOP`, kein Aufruf | Unit | Uhr vor der Sperre gelesen |

Unter der Matrix:

> Jede Transaktion liest die Uhr, nachdem sie den Rechtezähler hält. `beforeWrite` prüft den Rest der Lease dort, nicht
> davor.

P14 in Satztabelle (`SPEC-119` Nr. 3) und im ersten Liefer-Punkt ergänzen.

**F-4, §3, Dateitabelle:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `DesiredStateRecorder.kt` | update | Ziele je Identität aufsteigend nach `targetId`; je Paar danach sein Auftrag |

P4: Klasse „; Überholen einer Identität mit zwei Zielen in umgekehrter Folge der Konfiguration“; Mutation „; Ziele
in der Folge der Konfiguration“. Beim Löschen des Quellobjekts die `account` ausnehmen: Sie stehen erst danach fest,
und die Transaktion erhöht den Rechtezähler.

An slice-568, Dateitabelle und Matrix:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| RE-1 | Anlegen und Löschen einer Relation über den Objektport, Relationsbefehl eines Prozesses, je mit einem Teilnehmer, der sperrt | die Ereignisse sind angehängt, bevor der Teilnehmer läuft (`SPEC-440` Nr. 5 l)) | Unit | Teilnehmer zuerst, je Weg |

**F-5:** in P5, P6 und P10 „Integration mit PostgreSQL“ durch „E2E, `make e2e-embedded`“ ersetzen.

**F-6, P13 im neuen Slice ergänzen:** Klasse „; `attempts` auf der Höchstzahl, Sperre zwischen zwei schreibenden
Aufrufen eines Entzugs“; Erwartung „; danach `VERIFIED`, der zweite Entzug wirkt einmal“; Mutation „; der weitere
Versuch entfällt“.

**F-7, §3, Dateitabelle:** `referenzanwendung/src/messung/`, neu, „Messlauf zu P9; kein Gate, kein Stempel“, samt Aufruf
in `harness/sensors/skalierungsmessung.md`.

**F-8,** in der Zeile zu `Basiskomposition.kt` ergänzen: „`CounterStore` ist Pflicht, ohne Vorgabewert; die Testaufrufe
ziehen nach“.

## Berührung mit anderen Slices

| Slice | Ergebnis |
|---|---|
| slice-777 | ändert `runDue` und den Konstruktor derselben Klasse; nacheinander. slice-785 zuerst: slice-777 wartet noch auf slice-775, slice-434 und slice-280 |
| slice-660 | danach; die Zellen aus beiden Teilen gehen in seine Matrix, die Ausnahme in seinem §4 nennt dann beide Slices |
| slice-745 | ändert `open-iam-provisioning` nicht; gemeinsam ist allein `Basiskomposition.kt` |
| slice-190 | Welle 5, danach; die Erweiterung von `ObjectWriter.prepare` steht dort |

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Deadlock im heutigen Code | besteht: Die Übernahme sperrt Auftrag, dann Paar; das Überholen Paar, dann Auftrag |
| Paar vor dem Auftrag bekannt | ja; der Kandidat nennt Ziel und Identität, die Kennung des `account` folgt daraus. Die Rückführung dazu tritt nicht ein |
| Warten statt Abbruch | die Transaktionen laufen mit `READ COMMITTED`; wer wartet, liest danach den neuen Stand, ohne `CONFLICT` |
| Erhöhung bei Änderung am Konto | nötig und ausreichend, auch für die Sperre der Identität beim Anlegen von `account_of` |
| Prüfung am Anfang von `read` | alle Aufrufer enden danach ohne Schreiben, sobald der Versuch als verloren gilt |
| `matchKey` im gesperrten Mandanten | kein Zielaufruf nach seinem Vertrag |
| Kennung einer Anlage nach der Sperre | `recordDelivered` schreibt Nachweis und Paar getrennt vom Auftrag; P12 passt |
| Löschen des Quellobjekts | erhöht den Rechtezähler; kein Kreis |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen:** Schnitt verzögert die Abhilfe (1) · Zelle nicht ausführbar (1) · Neue Wartezeit nicht bedacht (1) ·
Umfang fehlt im Plan (2) · Teststufe falsch benannt (1) · Satz ohne Zelle (1) · Stilles Unterlassen (1)

## Verdikt

**Baubar nach dem Schnitt.** slice-785 mit der Sperrfolge, sobald der Wortlaut eingearbeitet ist und
`s-prov-sperrfolge-r2` auf `main` steht. Der neue Slice danach, sobald Lastenheft 0.136.0 freigegeben ist und beide
Texte auf `main` stehen. Eine Nachschau ist nicht nötig, wenn der Wortlaut unverändert übernommen wird; ändert
die Freigabe den Text zu SPEC-301 Nr. 6 a), sind P11 bis P13 dagegen zu lesen.

**Übergabe:** Der Planner schneidet und arbeitet den Wortlaut ein.
