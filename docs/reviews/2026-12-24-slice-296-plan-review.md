# Review-Report: Plan von `slice-296` und Entwürfe des Architects (Spezifikation, Kreis-Regel, Vormerken) — 2026-12-24

**Review-Art:** Plan und Design — Plan und Entwürfe gegen Spezifikation, Lastenheft, angenommene ADRs, Hard Rules und
den heutigen Code.

**Gegenstand:** Teil A: Plan von `slice-296`, `45f69d83f`, noch ohne Code. Teil B: `s296-spec.patch`.
Teil C: `s296-kreis-option-a.patch`. Teil D: Befund zum `CONFLICT` und Schnitt aus `slice-711`. B bis D gelesen gegen
`main`, `af0bb60fd`; beide Patches lassen sich dort anwenden.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-296`, Plan von `slice-711`, beide Patches, Befundtext des Architects
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- SPEC-005, SPEC-124, SPEC-386 Nr. 6, SPEC-401 Nr. 4, SPEC-402 Nr. 7, SPEC-440 Nr. 6 h), SPEC-454, SPEC-457,
  SPEC-462, SPEC-465, SPEC-486, SPEC-492, `E2E-013`, `POL-E2E-033`; Sequenz „Zustellung ohne Messaging-Adapter“ der
  Sicht
- [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md)
- Code in `blf-process`, `blf-engine`, `blf-model`, `blf-rules`, Basiskomposition
- Entscheidungen laut Auftrag: `slice-296` ohne `trigger` (T1 bis T6 im Folge-Slice); ein erneut erreichter
  `EMIT_EVENT` erzeugt ein weiteres Ereignis

**Selbst gefahren**, in einem Klon von `45f69d83f` außerhalb des Repos, danach gelöscht: ein Test in `:blf-process` auf
`ProcessKernelFixture`. Eine Instanz führt `APPLY_COMMAND` aus. Der Handler ruft dabei `ProcessKernel.start` mit einem
Ereignis derselben Korrelation, so wie es ohne Broker `EventWriter.append` tut.

| Standwahl | Danach `WAIT_FOR_EVENT` auf dieses Ereignis | Ausgänge der Schritte | Aufrufe des Handlers | Instanz |
|---|---|---|---|---|
| nein | nein | `STEPPED` | 1 | `COMPLETED` |
| ja | nein | `STEPPED` | 1 | `COMPLETED` |
| nein | ja | siebenmal `RETRY`, dann `FAILED` | 40 | `FAILED` |
| ja | ja | siebenmal `RETRY`, dann `FAILED` | 40 | `FAILED` |

Der gemeldete Fehler besteht also schon heute, ohne `EMIT_EVENT`. Weitere Läufe gab es nicht; alles andere ist gelesen.

---

## Teil A — Plan von `slice-296`

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| A-1 | MEDIUM | Bricht der Prozess im letzten Versuch eines `EMIT_EVENT` ab und läuft die Lease ab, ruft `verifyExpiredLease` bei der nächsten Übernahme `StepEvaluation` für jede Schrittart. Für `EMIT_EVENT` verbietet SPEC-457 Nr. 1 den Aufruf. Bleibt `ProcessStepEvaluation` bei der Behandlung der übrigen Schrittarten, wirft es dort `IllegalStateException`; sie wird nicht gefangen und bricht die Übernahme im Mandanten bei jedem Lauf ab, die Instanz bleibt `RUNNING`. Mit `maxAttempts` 1 genügt ein Absturz. Keine Zelle deckt die Lage, und die Datei fehlt in der Liste. | SPEC-457 Nr. 1, SPEC-454 Nr. 11 | §3, E11, R6, R9, Dateien; `ProcessClaimPlanner.kt` | ja, Unit | fehlende Randlage |
| A-2 | MEDIUM | W3, W4, W7 und die Schritte 4 und 5 der Reihenfolge halten das Vormerken im Commit des Schreibers fest und passen den Vergleich der eigenen Instanz an. Nach SPEC-492 Nr. 3 a) gehört das Vormerken nicht dorthin (Teil D). So gebaut, müsste der Umbau danach wieder entfernt werden. | SPEC-492 Nr. 3, SPEC-440 Nr. 6 h) | §3, „Reihenfolge im Schritt“, W3, W4, W7 | ja, Unit | Plan gegen Spezifikation |
| A-3 | MEDIUM | D9 erwartet einen gescheiterten Versuch. Die Definition wird aber schon bei der Übernahme geladen; dann bleibt die Instanz unverändert, und kein Versuch zählt. Der Fall würde am richtigen Verhalten rot. Außerdem lädt ohne Broker jeder Schreibvorgang mit Objekt alle aktiven Stände: Fehlt die Deklaration nach dem Neustart, scheitern im Mandanten auch fremde Änderungen mit `RULE_SNAPSHOT_UNAVAILABLE`. Der Betreiber muss das wissen. | SPEC-005 Nr. 4 a) und Nr. 5 c) | §3, D9 | ja, Unit | falsche Erwartung |
| A-4 | MEDIUM | P7 trifft den Wortlaut nicht. „Über `APPLY_COMMAND`“ meint die Auslösung: Der Befehl eines ersten Prozesses erzeugt das Ereignis, das den zweiten auslöst. P7 stellt den Befehl hinter `EMIT_EVENT` in dieselbe Instanz. Seine Mutation lässt sich nicht an einer Stelle herstellen, weil beide Schritte in getrennten Transaktionen laufen. | `POL-E2E-033`, SPEC-402 Nr. 7 | §3, P7 | ja, E2E | Zelle am Wortlaut vorbei |
| A-5 | MEDIUM | `POL-E2E-033` ist mit sieben E2E-Zellen ein eigener Gegenstand: P1, P2, P4, P5 und P6 brauchen kein `EMIT_EVENT`. Zusammen mit drei Liefer-Punkten und 42 weiteren Zellen ist der Slice zu groß. | Baseline v7.0.0, `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | §2, P1 bis P7 | ja, am Plan | Umfang |
| A-6 | LOW | SPEC-462 Nr. 1 a) fehlt in der Satztabelle. Die Suche nach `CREATE_OBJECT` im Rückkehrbereich muss über `EMIT_EVENT` hinweggehen, mit `next` und mit impliziter Folge. | SPEC-462 Nr. 1 a) | §3, Satztabelle; `RuleChecker.kt` | ja, Unit | fehlender Satz |
| A-7 | LOW | E3 (Instanz ohne Objekt) lässt sich heute allein mit einem direkt eingesetzten Datensatz herstellen, denn `accept` legt ohne Objekt nichts an. Der zweite Liefer-Punkt verspricht dafür einen Beleg in PostgreSQL. | SPEC-465 Nr. 4 | §2, zweiter Punkt; E3 | ja, am Plan | Zusage ohne Weg |
| A-8 | LOW | R4 mischt zwei Lagen. Ist die Lease neu vergeben, halten weitere Prüfungen und das Compare-and-Set; die Mutation „Lease nach dem Anhängen nicht geprüft“ bleibt dort grün. Rot macht sie allein „abgelaufen, nicht neu vergeben“. | Reviewer-Skill | §3, R4 | ja, Unit | Mutation ohne Wirkung |
| A-9 | LOW | R5 nennt eine Mutation, die der Code nicht hergibt: Worker und `advance` rufen dieselbe Funktion. W2, W5 und W6 prüfen Wartelogik, die nicht vom Typ abhängt und schon Fälle hat. | Baseline, Schnitt nach Lieferwert | §3, R5, W2, W5, W6 | ja, am Plan | überflüssige Zelle |
| A-10 | INFO | E11 verlangt Unabhängigkeit von der Schlüsselverwaltung. `ObjectStoreReads.find` liefert die ganze Instanz mit Werten; ob die gebundene Umsetzung dafür Schlüssel braucht, habe ich nicht geprüft. E11 sollte deshalb die gebundene Lesung einschließen, nicht allein `StepEvaluation`. | SPEC-457 Nr. 1 | §3, E11 | ja, E2E | Reichweite der Zelle |

### Fertiger Wortlaut

**Zu A-1**, neue Zelle und Datei:

```markdown
| R10 | Absturz im letzten Versuch eines `EMIT_EVENT` (`maxAttempts` 1 und 8), Lease abgelaufen; daneben eine zweite fällige Instanz | `FAILED` ohne Zeile, `StepEvaluation` nicht gerufen; die zweite Instanz läuft im selben Lauf weiter (`SPEC-457` Nr. 1, `SPEC-454` Nr. 11) | Unit | Leseprobe der Übernahme ohne Ausnahme für `EMIT_EVENT` |
```

`ProcessClaimPlanner.kt` kommt in die Zeile „ebenda `ProcessKernel.kt`, …“ der Dateitabelle.

**Zu A-2**, Schritte 4 und 5 der Reihenfolge:

```markdown
4. `EventWriter.append`. Ein deklarierter Typ löst noch keine Definition aus; das Anhängen ändert deshalb keine Instanz.
   Es steht vor Schritt 5, weil die Anlage einer Instanz die Korrelation vor der eigenen Instanz sperrt
   (`SPEC-462` Nr. 6 d)).
5. Eigene Instanz sperren und wie bisher ganz vergleichen.
```

W3 bleibt als Zelle hier, mit neuer Mutation „Vormerken im Commit des Schreibers“. W4 und W7 ziehen in den
vorgezogenen Slice (Teil D). `ProcessInstances.kt` entfällt aus der Dateitabelle.

**Zu A-3:**

```markdown
| D9 | aktiver Stand mit `EMIT_EVENT`, Neustart ohne die Deklaration, danach mit ihr | Die Übernahme scheitert mit `RULE_SNAPSHOT_UNAVAILABLE`; Instanz und `stepAttempts` unverändert, kein Ereignis. Mit der Deklaration läuft die Instanz weiter | Unit | Laden ohne Prüfung gegen die Deklarationen |
```

Satz für `docs/user/komposition.md`:

```markdown
Entfernen Sie eine Deklaration erst, wenn kein aktiver Stand sie nennt und keine laufende Instanz sie braucht. Sonst
scheitern im Mandanten auch Änderungen an Objekten, die mit dem Prozess nichts zu tun haben.
```

**Zu A-4 und A-5:** `POL-E2E-033` geht in einen eigenen Slice in `open/`, mit P1, P2, P4, P5, P6 und dieser Zelle statt
P7. P3 bleibt hier, weil es die Urheber des erzeugten Ereignisses belegt. Den Haken in §2 ersetzt P3.

```markdown
| P7 | Ein erster Prozess ändert auf ein Ereignis der jeweiligen Person mit `APPLY_COMMAND` ein Objekt; dessen Ereignis löst den zweiten Prozess aus, der die Beziehung anlegt | wie P1 | E2E | Ereignis des Befehls ohne die Urheber der ersten Instanz |
```

**Zu A-6 und A-8:**

```markdown
| D10 | `CREATE_OBJECT` hinter `EMIT_EVENT` am Ziel eines `BRANCH`, je mit `next` und mit impliziter Folge; Anlage vor dem `BRANCH` | je `PROCESS_DEFINITION_INVALID`; die Anlage davor bleibt zulässig (`SPEC-462` Nr. 1 a)) | Unit | die Suche endet an `EMIT_EVENT` |
| R4 | (a) Lease läuft während des Schritts ab, nicht neu vergeben; (b) neu vergeben, zwei Worker, zwei `advance` | (a) keine Zeile; (b) genau eine | Unit, E2E für (b) | (a) Ablauf nach dem Anhängen nicht geprüft; (b) Compare-and-Set ohne `leaseVersion` |
```

**Zu A-7:** Im zweiten Liefer-Punkt „Objektversion bzw. Rückfall ohne Objekt“ durch „Objektversion bzw. 1 nach dem
Löschen des Objekts“ ersetzen; E3 bleibt in der Stufe Unit.

**Zu A-9:** R5 behält den Vergleich beider Wege ohne eigene Mutation oder entfällt. W2, W5 und W6 entfallen hier; W1
belegt, dass die Wartelogik auch deklarierte Typen erfasst.

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Mandantentrennung (E13) | geprüft, ohne Befund |
| Geschützte und pseudonymisierte Werte, Personen in der Nutzlast (E6) | geprüft, ohne Befund |
| Urheber über `BRANCH` und verbrauchte Ereignisse (E7) | geprüft, ohne Befund |
| Ereignis und Schrittausgang in einem Commit, Wiederholung (R1 bis R3, R9) | geprüft, ohne Befund |
| Entzug hinter `EMIT_EVENT` (V1 bis V3) gegen SPEC-401 Nr. 4 a) (7) | geprüft, ohne Befund |
| Wirkbeginn | hier ohne Gegenstand; T4 im Folge-Slice |
| Weg mit Broker (W8) | geprüft, ohne Befund; hängt nicht an Teil D |
| Portverträge | `EventWriter`, `typeOf` und `find` genügen; kein neuer Vertrag |

**Verdikt Teil A:** blockierend, bis A-1 bis A-5 im Plan stehen. Die unten genannten Zellen dürfen vorher beginnen.

---

## Teil B — Klarstellungen in SPEC-005, SPEC-462 und SPEC-465

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| B-1 | LOW | Der Satz zu `typeId` verweist auf SPEC-462 Nr. 2 b). Dort steht der Typ aber nur für Definitionen fest, die `resource` lesen oder `EVALUATE_RULE` führen. Für eine Definition auf `RoleAssignmentChanged.v1` ohne Regel bleibt nach dem Löschen offen, ob `identity` steht oder das Feld fehlt. | SPEC-462 Nr. 2 b) | SPEC-465 Nr. 4 | ja, Unit | Verweis enger als gemeint |
| B-2 | LOW | Der Patch ändert drei Festlegungen ohne Zeile in der Historie der Spezifikation. | Baseline v7.0.0, `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | Historie | ja | fehlende Historie |
| B-3 | INFO | Alle Framework-Namen sind reserviert, auch künftige. Führt ein Release einen Namen ein, den eine Anwendung schon deklariert, startet sie danach nicht. Das folgt aus der Regel und gehört in die Anwenderdokumentation. | SPEC-005 Nr. 5 a) | Nr. 5 a) | nein | Folge für Upgrades |

### Fertiger Wortlaut

**Zu B-1**, letzte Sätze des Absatzes:

```markdown
Bei einem deklarierten Typ ist `typeId` der Typ des Objekts der Instanz: der des bestehenden Objekts, nach dessen
Löschen der, den der `trigger` ihrer Definition festlegt (`typeId`, die Quelle von `relationTypeId` oder der feste Typ
des Ereignisses). Legt er keinen fest oder hat die Instanz kein Objekt, fehlt `typeId`.
```

E2 und E4 brauchen dazu je einen Fall mit und ohne feststehenden Typ.

**Zu B-2:**

```markdown
| 2026-12-24 | Klargestellt, deklarierte Ereignisse: Form des Namens ohne führende Null und Vorrang aller Namen des Frameworks, auch nicht eingebundener Module; ein erneut erreichter `EMIT_EVENT` erzeugt ein weiteres Ereignis; ein selbst erzeugtes Ereignis erfüllt einen späteren Warteschritt; `typeId` nach dem Löschen des Objekts (SPEC-005 Nr. 5 a), SPEC-462 Nr. 1 und Nr. 6, SPEC-465 Nr. 4 und Nr. 5) ([LH-FA-04](lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)) |
```

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Muster `[A-Za-z0-9]+\.v[1-9][0-9]*` gegen „Buchstaben und Ziffern“ | geprüft, ohne Befund; es engt nur ein, und deklarierte Typen gibt es noch nicht |
| Eigenes Ereignis erfüllt den Warteschritt, gegen SPEC-462 Nr. 6 und [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | geprüft, ohne Befund; ausgeschlossen bleibt allein das auslösende |
| Erneut erreichter `EMIT_EVENT` gegen SPEC-401 Nr. 4 e) | geprüft, ohne Befund |
| Decken-Regel, ADR- und Slice-Verweise | geprüft, ohne Befund |
| Prüfform | `E2E-013` und die Zellen D5, D6, E2, E4, E10, W3 |

**Verdikt Teil B:** nicht blockierend. Kein Widerspruch zu Lastenheft oder ADR. B-1 und B-2 vor dem Einbau nachziehen.

---

## Teil C — Regel gegen Kreise deklarierter Ereignisse

**Trägt die Regel?** Ja, für das, was sie zusagt. Jede unbegrenzte Folge von Instanzen, die allein über deklarierte
Ereignisse entsteht, läuft in einem endlichen Graphen mehrfach durch dieselbe Definition und enthält damit einen Kreis.
`WAIT_FOR_EVENT` legt keine Instanz an und braucht keine Kante. Kreise über Objektänderungen, Activities und fremde
Verbraucher erkennt sie nicht; der Entwurf sagt das.

**Wen trifft sie zu Unrecht?**

1. **Prozesse für verschiedene Objekttypen.** Die neue Instanz läuft am Objekt der erzeugenden. Der Objekttyp bleibt
   über die ganze Kette gleich. Ein Kreis, in dem ein `trigger` `group` und ein anderer `identity` verlangt, kann sich
   nie schließen; „gleich welche `typeId`“ weist ihn trotzdem ab.
2. **Gewollte Wiederholung.** Schritte laufen nur nach hinten. „Alle 30 Tage erneut prüfen“ geht innerhalb der
   Prozesse nur mit `WAIT_FOR_TIMER` und einem Ereignis, das den Prozess neu beginnt. Die Regel verbietet das ganz,
   ebenso eine Wiederholung, die ein `BRANCH` begrenzt.
3. **Das zweite Paket.** Schließt erst ein anderes Paket den Kreis, wird dessen Aktivierung abgewiesen, auch wenn der
   Fehler im ersten liegt.

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| C-1 | MEDIUM | Die neue Zusage im Lastenheft hat kein Kriterium, und die Spezifikation nennt kein Szenario. Damit ist sie eine Zusage ohne Prüfform. | Reviewer-Rolle, seit `slice-382`; Baseline v7.0.0, `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse); SPEC-005 Nr. 5 d) | ja | Zusage ohne Prüfform |
| C-2 | MEDIUM | Die Kante ohne Rücksicht auf `typeId` weist Pakete ab, die nie im Kreis laufen können (Punkt 1). Der Betreiber kann sie nur durch weitere Ereignistypen umgehen. | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „im Kreis beginnen lassen“ | SPEC-005 Nr. 5 d) | ja, Unit | Regel weiter als die Zusage |
| C-3 | MEDIUM | Die Regel nimmt eine Fähigkeit weg (Punkt 2). Das ist eine Entscheidung über den Umfang des Produkts und keine Klarstellung. | Lastenheft, Status Draft: eigene, geprüfte Änderung | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | nein, Entscheidung | Nutzerentscheidung |
| C-4 | LOW | Version und Historie des Lastenhefts und die Historie der Spezifikation fehlen im Patch. | Baseline v7.0.0, `regelwerk/modul-03-spec.md` | Kopf, Historie | ja | fehlende Historie |

### Fertiger Wortlaut

**Zu C-2**, SPEC-005 Nr. 5 d), erste Sätze:

```markdown
   - d) **Kein Kreis über deklarierte Typen:** Von einer Definition führt eine Kante zu jeder, deren `trigger` einen
     Typ nennt, den ein `EMIT_EVENT` der ersten nennt, gleich welcher Weg. Das Objekt bleibt über eine solche Kette
     dasselbe. Ein Kreis zählt deshalb allein, wenn alle `typeId`, die seine `trigger` nennen, gleich sind; ein
     `trigger` ohne `typeId` passt zu jeder. Über die aktiven Stände aller Pakete eines Mandanten gibt es keinen
     solchen Kreis; auch eine Kante auf sich selbst ist einer.
```

**Zu C-1**, Kriterium für [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse):

```markdown
- **Negative (Kreis deklarierter Ereignisse):** Gegeben: Ein aktiver Prozess, der auf Ereignis A beginnt und B erzeugt,
  und ein Paket mit einem Prozess für denselben Objekttyp, der auf B beginnt und A erzeugt; dazu ein Prozess, der sein
  eigenes Auslöseereignis erzeugt. Wenn: die Pakete veröffentlicht werden. Dann: Jede dieser Veröffentlichungen wird mit
  einem konkreten Validierungsfehler abgewiesen, der bisherige Stand bleibt aktiv, und es entsteht keine Instanz. Gilt
  der zweite Prozess für einen anderen Objekttyp, wird sein Paket wirksam.
```

**Zu C-3**, Frage an den Nutzer: Soll ein Prozess sich über ein eigenes Ereignis wiederholen dürfen, etwa für eine
regelmäßige Prüfung? Wenn nein, gilt die Regel mit C-1 und C-2. Wenn ja, braucht es statt des Verbots eine Grenze, etwa
eine verlangte Wartezeit im Kreis. Empfehlung: Verbot jetzt, denn es lässt sich später lockern, ohne Pakete zu brechen.

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Laufende Instanzen älterer Stände | geprüft, ohne Befund; ihre Zahl ist endlich, neue beginnen allein nach aktiven Ständen |
| Bestand | geprüft, ohne Befund; auslösende deklarierte Typen lädt heute kein Paket |
| Prüfung in der Aktivierung, je Mandant serialisiert | geprüft, ohne Befund; wie bei SPEC-461 Nr. 2 a) |

**Verdikt Teil C:** blockierend für diesen Entwurf, nicht für `slice-296`: Ohne `trigger` entsteht dort kein Kreis. Die
Regel gehört vor den Folge-Slice mit T1 bis T6 und braucht die Freigabe des Nutzers.

---

## Teil D — `CONFLICT` und Vormerken nach dem Commit

**Stimmt der Befund?** Ja, zweifach belegt. Der Fehler tritt im roten Fall oben auf. Die Festlegungen trennen die beiden
Teile: Neue Instanzen entstehen im Commit des Schreibers. Wartende verarbeitet `EVENT_PROCESSING` nach dem Commit, und
dieselbe Transaktion setzt `handledAt` (SPEC-492 Nr. 3 a), SPEC-462 Nr. 6 c), Sequenz in der Sicht). SPEC-440 Nr. 6 h)
gibt `ProcessStarter` allein die Anlage. Heute macht `ProcessKernel.start` beides. Der Code weicht ab, nicht die
Spezifikation.

**Ist der Schnitt richtig?** Vorziehen ja; `slice-711` sieht ihn in §4 selbst vor. I1 bis I3 und der Instanzteil von I5
allein reichen nicht.

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| D-1 | MEDIUM | I3 erwartet für eine Zeile ohne wartende Instanz „keine Wirkung“. SPEC-462 Nr. 6 c) verlangt gerade dann den Eintrag `ExpectedEvent`. So gebaut, ginge ein Ereignis verloren, das vor der wartenden Instanz verarbeitet wird. | SPEC-462 Nr. 6 c), [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Warten auf ein Ereignis“ | `slice-711` §3, I3 | ja, Unit | falsche Erwartung |
| D-2 | MEDIUM | Mit dem neuen Worker entsteht eine echte Verklemmung: `EVENT_PROCESSING` sperrt die Korrelation und danach die Instanz. `ProcessCommandStep.candidate` sperrt die eigene Instanz vor `apply`, und legt das Ereignis des Befehls eine Instanz an, folgt danach die Korrelation. SPEC-462 Nr. 6 d) verlangt die umgekehrte Folge. Heute ist der Verstoß schon da, der Worker macht ihn häufiger. Die Datenbank bricht eine Seite ab, der Schritt verbraucht Durchläufe. | SPEC-462 Nr. 6 d), SPEC-386 Nr. 6 | `ProcessCommandStep.kt`; W7 | ja, E2E | Sperrfolge |
| D-3 | MEDIUM | Der Instanzteil von Z9 und X1 fehlt im Schnitt: Lauf nach Commit, Initialisierung und Backoff, nie vor `READY`, ohne Wirkung mit Messaging-Adapter, und Fortsetzung nach einem Neustart. Ohne den eingebundenen Worker wartet nach dem Umbau jede Instanz auf ihr Ereignis, bis ihre Frist abläuft. | SPEC-492 Nr. 6, `E2E-041` | Schnitt; `slice-711` Z9, X1 | ja, E2E | unvollständiger Schnitt |
| D-4 | LOW | Der Merker der Installation mit Broker (SPEC-492 Nr. 7 b) und c)) gilt auch für `EVENT_PROCESSING`. Ihn legt vor `slice-512` niemand an. Der vorgezogene Slice darf ihn auslassen, muss das aber in §1 nennen; Z10 bleibt in `slice-711`. | SPEC-492 Nr. 7 | Schnitt | ja, am Plan | Abgrenzung |
| D-5 | LOW | `ProcessKernel.receive` nutzt mit Broker denselben Weg für Anlage und Vormerken, und dort bleibt es so. Getrennt wird allein der Weg ohne Broker. Dafür braucht `blf-engine`, dem SPEC-486 die Arbeit zuordnet, einen Aufruf allein für wartende Instanzen; ändert das `blf-api`, gehört der Signaturstand dazu. | SPEC-429 Nr. 5 d), SPEC-486 | `ProcessKernel.kt` | ja | Größe des Slice |

### Fertiger Wortlaut

Zellen des vorgezogenen Slice. I1, I2 und I5 (Instanzteil) übernimmt er wie in `slice-711`; I4 bleibt dort, weil es
Verbraucher braucht.

```markdown
| I3 | Zeile ohne wartende Instanz; danach entsteht eine, die auf den Typ wartet und deren auslösendes Ereignis nicht später entstand | `handledAt` gesetzt und `ExpectedEvent` festgehalten, sonst keine Wirkung; die spätere Instanz merkt es bei der Anlage vor | Unit | Eintrag nur bei wartender Instanz |
| I6 | eigene Instanz: `APPLY_COMMAND`, danach `WAIT_FOR_EVENT` auf das Ereignis des Befehls; je mit und ohne Standwahl | der Schritt gelingt beim ersten Versuch, der Befehl wirkt einmal; nach `EVENT_PROCESSING` ist der Warteschritt erfüllt (bisher W4) | Unit, E2E | Vormerken im Commit des Schreibers |
| I7 | auslösendes Ereignis, dessen Instanz schon im Commit entstand | keine zweite Instanz, keine Vormerkung an ihr selbst; `handledAt` gesetzt | Unit | Verarbeitung legt auch Instanzen an; Vergleich mit `triggerEventId` entfällt |
| I8 | Befehl mit Standwahl, dessen Ereignis eine neue Instanz anlegt, zugleich `EVENT_PROCESSING` für dieselbe Korrelation | beide enden ohne Verklemmung, kein Versuch verbraucht (bisher W7) | E2E | eigene Instanz vor der Korrelation gesperrt |
| I9 | vor `READY`, nach `shutdown`, mit Messaging-Adapter | keine Wirkung, `handledAt` bleibt leer | Unit | Arbeit beginnt vor `READY` bzw. läuft mit Adapter |
| I10 | Neustart nach dem Commit des Ereignisses, vor seiner Verarbeitung | die wartende Instanz läuft danach einmal weiter | E2E | Worker nicht eingebunden |
| I11 | wartende Instanz mit festgelegtem Abbruch, passendes Ereignis | `ABORTED` mit einem Audit in der Transaktion der Verarbeitung; der Schreiber ändert die Instanz nicht (`SPEC-005` Nr. 4 c)) | Unit | Abbruch im Commit des Schreibers |
```

Zu I8: `candidate` sperrt die Korrelation der eigenen Instanz, bevor es die Instanz sperrt, zusammen mit der einer
Folgeinstanz in aufsteigender Folge.

`slice-711` behält Verbraucher, I4, Z1 bis Z10 und die Szenarien. Seine Zeilen I1 bis I3 und I5 nennen danach den
vorgezogenen Slice. Ändert der vorgezogene Slice den Worker, gilt auch für ihn die Startbedingung zu `slice-567`.
Die bestehenden Fälle mit `WAIT_FOR_EVENT` erwarten das Vormerken im Commit; der Plan nennt sie als zu ändernde Dateien.

**W3, W4 und W7 im Plan 296:** W3 bleibt und wartet auf den vorgezogenen Slice. W4 wird I6, W7 wird I8.
W1 wartet ebenfalls darauf, P3 auch.

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Neue Instanzen bleiben im Commit des Schreibers | geprüft, ohne Befund; SPEC-492 Nr. 3, SPEC-454 Nr. 7 |
| Vormerken, während ein Schritt der Instanz eine Lease hält | geprüft, ohne Befund; `applyStep` liest die Instanz neu, ein Rennen endet in einem weiteren Durchlauf |
| Weg mit Broker | geprüft, ohne Befund; dort liegt das Vormerken schon in eigener Transaktion |

**Verdikt Teil D:** Der Befund stimmt, und Vorziehen ist richtig. Der Schnitt ist blockierend, bis D-1 bis D-3 darin
stehen.

---

## Zellen, die sofort gebaut werden dürfen

| Stand | Zellen |
|---|---|
| **sofort** | D1 bis D4, D7, D8, D10 (neu) · E1, E3, E5 bis E9, E11, E12 · E13 ohne den Teil zur wartenden Instanz · R1 ohne „keine Vormerkung“, R2, R3, R4 in der Fassung oben, R6 bis R9, R10 (neu) · V1 bis V3 · W8 |
| sofort in der korrigierten Fassung | D9 |
| sobald Teil B auf `main` liegt | D5, D6, E2, E4, E10 |
| nach dem vorgezogenen Slice | W1, W3, P3, der Rest von E13 und R1 |
| nicht in `slice-296` | W4 und W7 (vorgezogener Slice) · P1, P2, P4 bis P7 (eigener Slice) · T1 bis T6 (Folge-Slice, nach der Entscheidung zu Teil C) · W2, W5, W6 (Bestand) |

R5 kann entfallen. `slice-296` kann erst schließen, wenn der vorgezogene Slice auf `main` liegt.

## Summary

| Kategorie | Teil A | Teil B | Teil C | Teil D |
|---|---|---|---|---|
| HIGH | 0 | 0 | 0 | 0 |
| MEDIUM | 5 | 0 | 3 | 3 |
| LOW | 4 | 2 | 1 | 2 |
| INFO | 1 | 1 | 0 | 0 |

**Finding-Klassen dieses Laufs:** fehlende Randlage · Plan gegen Spezifikation · falsche Erwartung · Zelle am Wortlaut
vorbei · Umfang · Mutation ohne Wirkung · überflüssige Zelle · Zusage ohne Prüfform · Regel weiter als die Zusage ·
Sperrfolge · unvollständiger Schnitt · fehlende Historie

## Verdikt

**Merge-blockierend:** Teil A ja, bis A-1 bis A-5 im Plan stehen · Teil B nein · Teil C ja, für den Entwurf der
Kreis-Regel · Teil D ja, für den Schnitt, bis D-1 bis D-3 darin stehen.

**Übergabe:** Teil A an den Implementer von `slice-296`, B und C an den Architect, D an den Planner. C-3 entscheidet der
Nutzer. Dieser Report ersetzt keine Verifikation.
