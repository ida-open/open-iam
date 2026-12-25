# Review-Report: slice-642 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-642 (Neuberechnung vor der Standwahl abwarten), Commit `e13b88804`; Code am Zweig
slice-296, Commit `24e32c67d`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-401 Nr. 4 a), g) und h), SPEC-124, SPEC-004, SPEC-128, SPEC-386 Nr. 8 e) und Nr. 9 a), SPEC-441 Nr. 6,
  SPEC-454 Nr. 3 c), SPEC-684, SPEC-1000
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md)
- wave-004-kern; Pläne zu slice-434, slice-615, slice-625, slice-627, slice-629, slice-641, slice-643, slice-648,
  slice-652, slice-699; Zweig slice-280
- Code: `ProcessKernel.kt`, `ProcessStandwahl.kt`, `ProcessCommandStep.kt`, `OriginalStateValues.kt`,
  `StepDeferralSignals.kt`, `StepFailure.kt`, `RecalculationRunner.kt`, `RecalculationScheduler.kt`,
  `RecalculationPreparation.kt`, `Persistence.kt`, `Catalog.kt`, `RulePackageCatalog.kt`, `postgresql-base.yaml`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen zu Mutationen und Nebenläufigkeit folgen
aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | W4 ist nicht baubar: Nirgends steht, womit der letzte Durchlauf eines Auftrags endete. `RecalculationJob` führt kein solches Feld, weder in der Spezifikation noch in Port oder Tabelle. `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` hinterlassen denselben Auftrag in `PENDING`; auf den einen wartet der Schritt, auf den anderen nicht. Nötig sind Feld, Spalte, Vertragsfall und DDL-Stände. slice-652 braucht dieselbe Angabe. | SPEC-401 Nr. 4 a) (4); SPEC-004 | Plan §3, Zelle W4 und Dateitabelle; `RecalculationRunner.kt` · `recordFailure`; `postgresql-base.yaml` · `blf_recalculation_job` | ja — Suche in Port und Schema | Angabe fehlt im Datenmodell |
| F-2 | MEDIUM | Mehrstufige Berechnung fehlt. Schreibt der Prozess `s`, wird `m` aus `s` und `k` aus `m` berechnet, ist der Auftrag aus der eigenen Schreibung fertig, bevor der für `k` entsteht. Dieser stammt aus der Änderung von `m`, deren Version keine eigene ist; auch innerhalb eines Pakets rechnet ein Auftrag allein mit gespeicherten Werten. Der Schritt entschiede mit dem alten `k`. Ob ein solcher Auftrag „daraus“ ist, lässt sich ohne `contributions` (slice-627) nicht von einer fremden Änderung an `m` trennen. | SPEC-401 Nr. 4 a) (4); SPEC-386 Nr. 8 e) | Plan §3, Zellen W1 und W5; `RecalculationScheduler.kt` · `schedule`; `RecalculationPreparation.kt` · `calculate` | nein — Entscheidung | Reaktion ohne Festlegung |
| F-3 | MEDIUM | Ob eine Aktivierung die Regel eines Attributs ändert, lässt sich nicht ablesen. `CatalogView` nennt aktive Stände und den Inhalt zu einer genannten Version, aber keinen vorigen Stand; der Aktivierungsauftrag nennt nur Paket, `sequence` und Typ. Der Plan führt das als Rückführung während des Baus. Es steht schon jetzt fest und gehört vor den Start. | SPEC-401 Nr. 4 a) (4); SPEC-440 Nr. 6 | Plan §3, Zellen W2 und W5, §4; `Catalog.kt` · `CatalogView`; `Persistence.kt` · `ActivationJob` | nein — Entscheidung | Angabe fehlt im Datenmodell |
| F-4 | MEDIUM | Der Regelschritt ist nur für ein unbestimmtes Attribut abgedeckt (W11). Liest `EVALUATE_RULE` einen alten, aber bestimmten Wert, hält der Kern das Ergebnis fest; führt der `BRANCH` danach ans Ende, folgt kein Befehl, der neu wählt, und ein Entzug bleibt aus. Der Regelschritt liest ohne Objektsperre: Fragt er den offenen Auftrag erst nach dem Wert ab, kann die Neuberechnung dazwischen fertig werden, und der alte Wert gilt als aktuell. | SPEC-401 Nr. 4 a) (4) und (7) | Plan §3, Zellen W1 und W11; `ProcessKernel.kt` · `decided` | ja — Fälle unten | Zustand ohne Zelle |
| F-5 | MEDIUM | W4 erwartet „wie W3“, das trifft nicht zu. Nach `POLICY_LIMIT_EXCEEDED` ist das Attribut unbestimmt; N hat keinen Befehl, und es gilt (7). Mit einem Eintrag in `originalState` schließt der Code diesen Weg bis slice-643 aus; der Versuch zählt dann. | SPEC-386 Nr. 9 a); SPEC-401 Nr. 4 a) (7) | Plan §3, Zelle W4; `ProcessStandwahl.kt` · `revocation` | ja — Fall unten | Erwartung passt nicht zum Zustand |
| F-6 | LOW | Dateien fehlen oder sind falsch benannt: `RecordedCauses` liegt in `OriginalStateValues.kt`; `StepDeferralSignals.kt` und `StepFailure.kt` fehlen. Fälle zum Wiederholen ohne Versuch gibt es schon in `ProcessStepDeferralTest` und `ProcessDeferralWorld`. „Eintrag im Outbox“ in W1 meint den offenen Eintrag in `RecalculationStore`. `RecalculationRunner` hat keinen Zugang zu `ObservabilityPort`; beide Kompositionen bauen ihn. | Maintainability | Plan §3, Dateitabelle und Zelle W1 | ja — Suche im Quelltext | Ist-Angabe veraltet |
| F-7 | LOW | §4 nennt keine Slices, neben denen dieser nicht laufen darf. slice-641, slice-648 und slice-699 ändern `ProcessStandwahl.kt`, slice-615 und slice-629 `RecalculationRunner.kt`, slice-434 und slice-561 den Hauptquelltext von `blf-engine`. | wave-004-kern | Plan §4 | ja — Vergleich der Pläne | Berührung nicht genannt |

## Schnittvorschlag

| Teil | Inhalt | Beginn |
|---|---|---|
| A, bleibt slice-642 | Urheber eines Eintrags über berechnete Attribute (W8, W9) und `blf.recalculation.deferred` mit Logeintrag (W7, zweiter Teil) | nach slice-296 und slice-434, ohne Entscheidung |
| B, neuer Slice in wave-004-kern | Warten am `APPLY_COMMAND` und `EVALUATE_RULE` mit Signal `RECALCULATION_PENDING` (W1 bis W6, W7 erster Teil, W10 bis W17) und das Feld aus F-1 | nach A und nach den Festlegungen zu F-1 bis F-3 |

A schließt die Sicherheitslücke zuerst: Niemand erhält eine Rolle aus eigener Angabe, auch ohne Warten. B verhindert
Entscheidungen mit altem Wert und ausbleibende Entzüge. slice-643 und slice-652 folgen auf B, slice-530 bleibt an W2.

## Wortlaut

**F-1 bis F-3: Entscheidungen des Architects, mit Vorschlag.** Der Wortlaut geht vor dem Bau von Teil B durch Review
und Freigabe.

*F-1, `SPEC-004`:* In der Struktur nach `leaseUntil` „`, lastCode?`“, dazu:

> `lastCode` nennt `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`, wenn der letzte beendete Durchlauf ohne Versuch
> damit endete, sonst fehlt es. Es entsteht im Commit, der den Auftrag zurücksetzt; die Übernahme lässt es stehen, jeder
> andere Ausgang und die Wiederaufnahme entfernen es. Fehlt es im Bestand, gilt kein solcher Ausgang.

*F-2, `SPEC-401` Nr. 4 a) (4), nach „Die Neuberechnung steht aus, solange …“:*

> Geht die geschriebene Position über ein anderes berechnetes Attribut des auslösenden Objekts ein, steht die
> Neuberechnung auch aus, solange die dieses Zwischenwerts aussteht oder sein offener Eintrag noch keine Aufträge nennt
> oder ein Auftrag daraus für das Objekt in `PENDING` oder `IN_PROGRESS` steht, in jeder Stufe. Führt der Eintrag eines
> Zwischenwerts keine `contributions`, zählt er als aus der eigenen Schreibung entstanden.

Folge, die mit zu entscheiden ist: Wer eine andere Quelle des Zwischenwerts laufend ändert, zögert bis slice-627 einen
Entzug hinaus. Ein Recht entsteht dabei nicht. Die Gegenrichtung, nicht zu warten, ließe eine Zuweisung aus einem alten
Wert zu.

*F-3, `SPEC-401` Nr. 4 a) (4):* „aus einer Aktivierung …, die seine Regel einführt oder ändert“ für das Warten ersetzen
durch:

> aus einer Aktivierung des Pakets, dessen aktiver Stand seine Regel führt

Das braucht keinen vorigen Stand. Der Schritt wartet dann auch nach einer Aktivierung, die die Regel gleich lässt, und
zwar nur, bis deren Aufträge fertig sind. Eine Aktivierung verlangt zwei Unterschriften; niemand hält so allein einen
Entzug auf. Für die Feststellung einer fremden Änderung nach (5) bleibt der Wortlaut; das baut slice-643.

**F-2, F-4 und F-5, Matrix von Teil B.** W1, W4 und W5 ersetzen, W13 bis W17 ergänzen; Stufe Unit, wo nichts steht:

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| W1 | eigene Schreibung; der offene Eintrag in `RecalculationStore` nennt noch keine Aufträge; Auftrag `PENDING`; `IN_PROGRESS`; je am `APPLY_COMMAND` und am `EVALUATE_RULE` mit altem, bestimmtem Wert | keine Wahl und kein Regelergebnis, `WAIT`; danach Ergebnis mit dem neuen Wert | je Stand: er gilt als fertig; allein `APPLY_COMMAND` wartet |
| W4 | letzter Durchlauf endete mit `POLICY_LIMIT_EXCEEDED`, auch während der Wiederholung in `IN_PROGRESS`: a) aus einer Aktivierung, ohne eigene Schreibung, O trägt einen Entzug; b) aus einer eigenen Schreibung | wartet nicht; a) Entzug nach (7); b) gezählter Versuch, keine Zuweisung; `causes` des Auftrags zählen | wartet; Ausgang bei der Übernahme gelöscht |
| W5 | ausstehende Neuberechnung aus fremder Schreibung an einer Quelle ohne Zwischenwert; für ein nicht gelesenes Attribut; für ein anderes Objekt; Aktivierung eines anderen Pakets | wartet nicht | jeder offene Auftrag hält an |
| W13 | `s` geschrieben, `m` aus `s`, `k` aus `m`; der erste Auftrag ist fertig, der Eintrag von `m` ohne Aufträge, dann der Auftrag für `k` offen; einmal in einem Paket, einmal in zweien | wartet in jedem Zustand, danach Wahl mit dem neuen `k` | nur eine Stufe |
| W14 | wie W13, `m` ändert sich nicht | wartet nur auf den ersten Auftrag | wartet auf einen Eintrag, den es nicht gibt |
| W15 | `EVALUATE_RULE`: Die Neuberechnung schreibt fest, nachdem der Schritt den Wert las und bevor er nach offenen Aufträgen fragt; dazu E2E an PostgreSQL | kein Ergebnis aus dem alten Wert | Wert vor der Abfrage gelesen |
| W16 | Regelschritt mit altem Wert, dessen `BRANCH` ans Ende führt; mit dem neuen Wert folgt `END_ASSIGNMENT` | die Rolle endet | Ergebnis ohne Warten festgehalten |
| W17 | während des Wartens wird der Mandant gesperrt und wieder freigegeben | keine Buchung, `stepDeferrals` unverändert; danach läuft der Schritt weiter | Warten im gesperrten Mandanten gebucht |

Unter der Matrix:

> Der Schritt fragt zuerst, ob eine Neuberechnung aussteht, und liest danach den Wert. Am `APPLY_COMMAND` liegt beides
> unter der Objektsperre. Das Warten hält keine Sperre: Die Transaktion rollt zurück, eine zweite bucht die
> Wiederholung. Keine Neuberechnung wartet auf einen Prozess, also entsteht kein Kreis. W15 hält den Schritt über ein
> Double an, ohne Wartezeit.

In W6 ergänzen: „war `stepDeferrals` aus einem anderen Grund schon 8, zählt der erste wartende Durchlauf“.

**F-6, Dateitabelle:**

> | Datei / Komponente | Teil | Begründung |
> |---|---|---|
> | `OriginalStateValues.kt` (`RecordedCauses`), `ProcessStandwahl.kt` | A | Urheber über berechnete Attribute |
> | Abfrage der Abhängigkeit in `blf-engine`, Port in `blf-api` | A | `dependencyGraph` der aktiven Stände |
> | `RecalculationRunner.kt`, beide Kompositionen | A | Zähler und Log nach dem Commit, auch nach `writeCompared` |
> | neue Klasse für das Warten in `blf-process` | B | Entscheidung und Signal außerhalb von `ProcessKernel` |
> | `ProcessKernel.kt`, `StepFailure.kt`, `StepDeferralSignals.kt` | B | Aufruf, Buchung ohne Versuch, Grenze |
> | `Persistence.kt`, Speicher, DDL-Stände, Vertrag, `signaturstand.txt` | B | `lastCode` |
> | `ProcessStepDeferralTest`, `ProcessDeferralWorld` | B | Zellen W6, W7, W10 und W17 erweitern den Bestand |

`ProcessKernel` steht nahe an der Grenze von 600 Zeilen (`SPEC-178` bis `SPEC-181`, `make solid-check`): Er ruft die
neue Klasse nur auf.

**F-7, §4, Start ergänzen (beide Teile):**

> slice-296 und slice-434 liegen in `done/`. Kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`,
> `ProcessCommandStep.kt`, `ProcessKernel.kt` oder `RecalculationRunner.kt` oder ändert den Hauptquelltext von
> `blf-engine`; das betrifft slice-561, slice-615, slice-629, slice-641, slice-648 und slice-699. Für Teil B liegt
> außerdem slice-280 in `done/`, weil beide DDL-Stände erzeugen.

## Antworten zu den Fragen des Auftrags

- **Schon gebaut:** Wiederholung ohne Versuch mit wachsender Wartezeit, `stepDeferrals`, Zähler und Log bei Fehlern
  (slice-633); `unfinished`, `openActivations` und `openCauses` am Speicher samt Vertragsfällen. Diese Abfragen reichen
  für die erste Stufe.
- **`EVENT_PROCESSING` und `EMIT_EVENT`:** keine Berührung. Ein `EMIT_EVENT` liest kein Attribut und wartet nicht;
  Warteschritte haben keine Lease und bleiben unverändert.
- **Verklemmung:** keine, siehe Text unter der Matrix.
- **Entzug, der hängen bleibt:** Fällt die Policy dauerhaft aus, wartet er ohne Ende; das ist festgelegt und ab dem
  neunten Durchlauf sichtbar. Neu ist die Verzögerung aus F-2, die mit zu entscheiden ist.
- **Gesperrter Mandant:** Übernahme und Buchung ruhen schon heute; W17 belegt es für das Warten.
- **Größe:** als Ganzes zu groß, sobald F-1 bis F-3 dazukommen; Schnitt oben.
- **slice-434:** ändert `RecalculationPreparation.kt` und das Zurückschreiben, nicht den Lauf der Aufträge.
  Nacheinander.
- **slice-280:** nur mit Teil B, wegen der DDL-Stände.
- **slice-643, slice-652:** Anschluss stimmt; slice-652 nutzt `lastCode` und die Abfrage aus Teil B.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| W8 und W9 gegen `RecordedCauses` | die Lücke besteht: Es zählen allein unmittelbar gelesene Positionen; N bleibt unberührt |
| W6, neunter Durchlauf | stimmt: 2 s mal 2 hoch 8 überschreitet 300 s erstmals dort |
| W12 gegen [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2 | stimmt; `blockWaits` bleibt ohne Wert |
| andere Auslöser als `ObjectChanged.v2` | keine Standwahl; (4) gilt dort nicht |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Angabe fehlt im Datenmodell (2) · Reaktion ohne Festlegung (1) · Zustand ohne Zelle (1) ·
Erwartung passt nicht zum Zustand (1) · Ist-Angabe veraltet (1) · Berührung nicht genannt (1)

## Verdikt

**So nicht baubar.** Teil A ist nach slice-296 und slice-434 baubar, sobald der Schnitt eingearbeitet ist. Teil B
wartet auf drei Festlegungen.

**Übergabe:** Der Architect entscheidet F-1 bis F-3. Der Planner schneidet und arbeitet den Wortlaut ein.
