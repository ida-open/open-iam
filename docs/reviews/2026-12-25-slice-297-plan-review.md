# Review-Report: slice-297 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-297 (registrierte Prozess-Activities ausführen), Commit `742ab2c59`; Code am Zweig
slice-296, Commit `24e32c67d`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-005 Nr. 4 b), SPEC-214, SPEC-166, SPEC-386 Nr. 6, SPEC-401 Nr. 1 e), Nr. 3 und Nr. 4 a), SPEC-402 Nr. 7 e) und
  Nr. 8, SPEC-441 Nr. 2 f) und Nr. 4 f) (3), SPEC-454, SPEC-457, SPEC-462 Nr. 5, `ARCH-NEG-19`, `ARCH-NEG-40`,
  `E2E-013`, `E2E-024`, `REG-E2E-010`, `SEC-57`
- [ADR-0021](../plan/adr/0021-workflow-engine.md), [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
- wave-004-kern; Pläne zu slice-463, slice-641, slice-642, slice-653, slice-736, slice-764; Zweig slice-280
- Code: `ProcessKernel.kt`, `ProcessCommandStep.kt`, `ProcessStandwahl.kt`, `ProcessReadBinding.kt`, `Process.kt`,
  `RulePackage.kt`, `ObjectProcessObjectCommands.kt`, `PostgresUnitOfWork.kt`, `RulePackageCatalog.kt`,
  `TenantAllowlist.kt`, `AdoptOperatorBindings.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen dazu folgen aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Offen ist, wie die Activity zur Transaktion des Schritts steht. Der heutige Schrittpfad hält Rechtezähler, Mandantensatz und Paketsperre über die ganze Wirkung. Liefe die Activity darin, stünden bis zu ihrer Frist (höchstens 86400 s) Rechteänderungen und Aktivierungen des Mandanten still, und keine Aktivierung könnte während einer laufenden Activity festschreiben, wie `E2E-024` es verlangt. Ein `CONFLICT` riefe sie zudem mehrfach auf, obwohl `work` außerhalb der Transaktion keine Wirkung haben darf. Eine Transaktion je Befehl scheidet ebenso aus: Wirkungen früherer Befehle desselben Schritts müssen bei einer Abweisung entfallen. Der Plan nennt den Widerspruch nicht. | SPEC-441 Nr. 2 f); SPEC-005 Nr. 4 b); SPEC-401 Nr. 3 e) (1) | Plan §3; `ProcessKernel.kt` · `applyWithRights` | nein — Entscheidung | Reaktion ohne Festlegung |
| F-2 | MEDIUM | Die Sperre der Driving Ports ist ein eigener Umfang, den die Dateitabelle nicht nennt. Jeder Port mit ändernder Operation braucht die Prüfung; heute sind das Objekte, Regelpakete, Allowlist, Bindungen des Betreibers, `ProcessStepPort` und `BackgroundWorkPort`, künftig jeder Port der IAM-Module. `ARCH-NEG-19` ist nicht gebaut, weder Regel noch Beispiel; die DoD setzt sie voraus. | SPEC-401 Nr. 3 d); [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md), Fitness Function | Plan §2 dritter Punkt und „Security-Fall“, §3 | ja — Suche im Hauptquelltext und in den Regeln | Umfang fehlt im Plan |
| F-3 | MEDIUM | Matrix und Satztabelle fehlen; §2 verlangt sie vor dem Start. Ohne Zelle sind gerade die Sicherheitsfälle: eigener Vorteil über einen Parameter, `unknown` in den Urhebern, gefangene Ausnahmen außer `CommandRejected`, Befehl nach Ablauf der Lease, gesperrter Mandant. | wave-004-kern §4; SPEC-402 Nr. 7 e) und Nr. 8 | Plan §3 | nein — Review | Matrix fehlt |
| F-4 | MEDIUM | Die Schreibung einer Activity trägt keinen Herkunftsbeleg. `execute` übergibt keine Feldbelege, und dann entsteht kein `processWrite`; verlangt ist einer mit Instanz-, Schritt- und Befehlskennung und leerem `fields`. slice-641 (O15) führt den Fall, startet aber ohne slice-297 und kann ihn vorher nicht ausführen. | SPEC-441 Nr. 4 f) (3) | Plan §3; `ObjectProcessObjectCommands.kt` · `execute`; Plan zu slice-641 §4 | ja — Fall unten | Anforderung ohne Träger |
| F-5 | MEDIUM | Die DoD verlangt zu `SPEC-214` einen Fall „`INVOKE_ACTIVITY` mit `Retry-After`“. Diesen Weg gibt es nicht: `Retry-After` stammt aus der Antwort eines Ziels der Provisionierung, und weder `ActivityContext` noch eine Ausnahme kann ihn melden. | SPEC-214; SPEC-166; SPEC-462 Nr. 5 | Plan §2, Punkt zu `SPEC-214` | ja — Suche in der Spezifikation | Erwartung ohne Gegenstand |
| F-6 | LOW | Die Dateitabelle nennt Module statt Dateien und lässt mehreres aus: Komposition, `ProcessReadBinding.kt`, Architekturregel mit Beispielen, `soll.tsv`, Anwenderdokumentation. `AttributeType` kennt nur `TEXT`, `BOOLEAN`, `INTEGER` und `UUID`; Parameter anderer Typen lassen sich damit nicht deklarieren. „Slice 057“ als Träger der Standwahl ist überholt, sie ist gebaut. | Maintainability; SPEC-462 Nr. 5 b) | Plan §1 und §3; `Process.kt` · `FieldDeclaration` | ja — Suche im Quelltext | Ist-Angabe veraltet |

## Schnittvorschlag

| Teil | Inhalt | Beginn |
|---|---|---|
| A, neuer Slice in wave-004-kern | Ausführungskontext einer Activity, Sperre der ändernden Driving Ports, `ARCH-NEG-19` mit Beispiel und Regel im Testkit, `SEC-57` am Port | nach Bestätigung des Satzes zu Threads; unabhängig von slice-296 |
| B, bleibt slice-297 | Verträge, Registrierung, Prüfung der Pakete, Ausführung, Befehle, Abbruch, `REG-E2E-010`, `E2E-013`, `E2E-024`, `SEC-57` mit laufender Activity | nach A, nach slice-296 und der Festlegung zu F-1 |

A liegt vor B, damit keine Activity läuft, bevor die Ports sie abweisen. Bis B gebaut ist, weist der Leser
`INVOKE_ACTIVITY` weiter ab.

## Wortlaut

**F-1, neuer Punkt f) in `SPEC-462` Nr. 5 (Vorschlag, der Architect entscheidet):**

> f) **Transaktion:** Vor dem Aufruf prüft eine eigene Transaktion Lease, Mandant und Abbruch und wertet die Parameter
> aus; mit ihrem Commit ist die Activity gestartet. Während die Activity läuft, hält das Framework keine Sperre, bis sie
> den ersten Befehl gibt. Er nimmt die Sperren nach SPEC-386 Nr. 6, den Rechtezähler erhöhend, und prüft Lease, Mandant
> und Abbruch erneut. Alle Befehle des Schritts, sein Ergebnis und der Übergang der Instanz bilden eine Transaktion, die
> nach der Rückkehr festschreibt. Eine Aktivierung vor dem ersten Befehl lässt ihn abweisen, eine danach wartet auf das
> Ende des Schritts. Endet diese Transaktion mit `CONFLICT`, ruft das Framework die Activity mit derselben `commandId`
> erneut auf, höchstens nach SPEC-441 Nr. 2 e); das ist die Ausnahme zu SPEC-441 Nr. 2 f), und ihre äußere Wirkung
> trägt die Activity. Eine Ausnahme der Datenhaltung oder ein Abbruch aus einem Befehl beendet den Versuch auch, wenn
> die Activity sie fängt.

Folgen, die mit zu entscheiden sind: Der Thread der Activity belegt eine Verbindung des Vorrats, auch ohne Sperre. Ab
dem ersten Befehl warten Änderungen des Mandanten bis zur Rückkehr; die Anwenderdokumentation rät deshalb, Befehle erst
nach der äußeren Arbeit zu geben.

**F-2, Satz für `SPEC-401` Nr. 3 d), nach „… und für alle, die sie daraus startet.“:**

> Er endet mit dem Schritt. Ein Thread, den die Activity startete, gilt danach als Arbeit außerhalb des Schritts wie die
> eines bestehenden Thread-Pools.

Ohne diesen Satz bliebe ein Faden, den ein Pool der Anwendung während der Activity anlegt, dauerhaft gesperrt, auch für
spätere Anfragen anderer Personen. Die Grenze entspricht der schon hingenommenen zu Thread-Pools.

**F-2, Teil A, Dateien und Zellen:**

| Datei / Komponente | Begründung |
|---|---|
| Ausführungskontext in `blf-api` oder `blf-model`, `signaturstand.txt` | vererbt an gestartete Threads, endet mit dem Schritt |
| `ObjectComponent`, Regelpakete, Allowlist, Betreiberbindungen | Prüfung vor jeder ändernden Operation |
| `ProcessKernel.advance`, jede Umsetzung von `BackgroundWorkPort` und `IamBackgroundWorkPort` | ebenso |
| `tools/repo/architecture/`, Beispiele, `harness/sensors/architecture-check.md`, Testkit | `ARCH-NEG-19` |

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| G1 | je ändernde Operation jedes Driving Ports aus dem Kontext, mit berechtigtem Principal | `ACCESS_DENIED`, nichts geschrieben | Unit | je Port: Prüfung entfällt |
| G2 | dieselbe Operation aus einem gestarteten Plattform-Thread, einem virtuellen Thread und dessen Kind | `ACCESS_DENIED` | Unit | Kontext nicht vererbt |
| G3 | lesende Operation aus dem Kontext; ändernde Operation eines anderen Threads zur selben Zeit | beide gelingen | Unit | Kontext gilt für den ganzen Prozess; jede Operation gesperrt |
| G4 | Thread aus dem Kontext lebt nach dem Schritt weiter | die Operation folgt ihrem Principal | Unit | Kontext endet nicht |
| G5 | Modul einer Activity importiert einen Driving Port | Befund `ARCH-NEG-19` | `make architecture-fixtures` | Regel entfällt |
| G6 | ein Driving Port ohne Prüfung kommt hinzu | Fall wird rot: Er zählt die ändernden Operationen aller Ports auf | Unit | Aufzählung von Hand |

**F-3, Teil B, Matrix.** Wo die Stufe E2E steht, läuft der Fall in `make e2e-embedded`.

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| D1 | doppelte `activityId`; `activityId` und Parametername außerhalb der Form; doppelter Parametername | `ACTIVITY_CONFIGURATION_INVALID`, keine Anfrage angenommen | Unit, E2E | je Prüfung entfällt |
| D2 | Paket mit unbekannter Activity, unbekanntem, fehlendem verlangten und falsch getyptem Parameter, unzulässig verwendetem pseudonymisiertem Attribut | `PROCESS_DEFINITION_INVALID` mit Pfad; der aktive Stand bleibt | Unit, E2E | je Prüfung entfällt |
| D3 | verlangter und wahlfreier Parameter je Typ; wahlfreier nicht genannt | Werte typisiert, der wahlfreie fehlt | Unit, E2E | Wert als Text übergeben |
| D4 | genannter Parameter ohne Wert; unbestimmter Wert | gescheiterter Versuch, die Activity läuft nicht | Unit, E2E | Aufruf mit leerem Wert |
| R1 | Ausnahme, danach Erfolg; der Parameter ändert sich dazwischen | gleiche `commandId`, neuer Wert, ein gezählter Versuch | Unit, E2E | Kennung je Versuch neu; Parameter gehalten |
| R2 | Höchstzahl der Versuche; ohne `retryPolicy` | `FAILED`; Vorgabe nach `SPEC-214` | Unit | Vorgabe nicht angewandt |
| R3 | Rückkehr nach Ablauf der Frist; ein zweiter Worker hat übernommen | keine Wirkung des ersten Laufs, kein doppelter Befehl | Unit, E2E | Lease vor dem Commit nicht geprüft |
| R4 | Absturz nach der äußeren Wirkung, vor dem Commit | erneuter Aufruf mit gleicher `commandId`, ein gezählter Versuch | E2E | anderer Wert der Kennung |
| B1 | zwei Befehle, beide gelingen | beide wirken im Commit des Schritts, Kennungen mit den Ordnungszahlen 0 und 1 | Unit, E2E | eigene Transaktion je Befehl; gleiche Kennung |
| B2 | der zweite Befehl wird abgewiesen, die Activity fängt die Ausnahme und kehrt zurück | nichts wirkt, Ereignis der Abweisung erfasst, gezählter Versuch | Unit, E2E | gefangene Abweisung gilt als Erfolg |
| B3 | wie B2 mit `CONFLICT`, `PERSISTENCE_UNAVAILABLE` und Abbruch | nichts wirkt; Folge je Ursache wie ohne Fangen | Unit | allein `CommandRejected` gemerkt |
| B4 | `OWN_ADVANTAGE_REJECTED`; `POLICY_UNAVAILABLE`; `PSEUDONYMIZATION_UNAVAILABLE` aus einem Befehl | `FAILED` ohne Wiederholung; ohne Versuch wiederholt | Unit | jede Abweisung zählt gleich |
| B5 | Befehl nach dem Ende des Schritts, auch aus einem gestarteten Thread; Befehl eines zweiten Threads während des Schritts | `ACCESS_DENIED`, keine Wirkung | Unit, E2E | Zugang bleibt offen |
| B6 | Verstöße nach `SPEC-401` Nr. 1 e) an `CREATE_OBJECT` und `UPDATE_OBJECT` | `SCHEMA_VALIDATION_FAILED`, keine Wirkung | Unit | je Verstoß: als Wert annehmen |
| B7 | `UPDATE_OBJECT` aus der Activity | neue Version mit `processWrite`: Instanz, Schritt, Befehl, leeres `fields` | Unit, Integration | Beleg fehlt |
| U1 | ein Parameter liest eine Angabe, die U änderte; die Activity weist U eine Rolle zu; Gegenprobe mit X | `OWN_ADVANTAGE_REJECTED`; mit X zugewiesen | Unit, E2E | Urheber der Parameter fehlen |
| U2 | wie U1 über das Regelresultat eines `BRANCH` auf dem Weg | `OWN_ADVANTAGE_REJECTED` | Unit | Urheber des Wegs fehlen |
| U3 | `unknown` in den Urhebern der Instanz oder eines Parameters | `FAILED` mit `CAUSES_MISSING`, die Activity läuft nicht | Unit | Prüfung erst am Befehl |
| A1 | Aktivierung mit Abbruch vor dem Start; während der Activity vor ihrem ersten Befehl | kein Start; Befehl abgewiesen, `ABORTED`, ein `PROCESS_INSTANCE_ABORT` | Unit, E2E | Abbruch allein vor dem Start geprüft |
| A2 | Aktivierung nach dem ersten Befehl | wartet; der Schritt wirkt, danach `ABORTED` ohne weiteren Schritt | E2E | Paketsperre fehlt |
| A3 | während die Activity ohne Befehl läuft: Rechteänderung und Aktivierung eines anderen Pakets | beide schreiben fest | E2E | Sperren ab dem Start gehalten |
| A4 | Mandant gesperrt vor dem Start; während der Activity vor dem ersten Befehl | kein Start; keine Wirkung, die Instanz bleibt stehen und läuft nach der Freigabe weiter | Unit, E2E | Mandant allein beim Start geprüft |
| W1 | lokaler Worker und `advance` | gleiches Ergebnis | Unit | zweiter Ausführungsweg |
| V4 | Folgelauf aus slice-651, wie im Plan | wie im Plan | Unit | Suche geht über die Activity hinweg |
| V5 | Validierung aus slice-696, wie im Plan | wie im Plan | Unit | wie im Plan |

Unter der Matrix:

> Der Test hält die Activity über ein Double an, ohne Wartezeit (`SOLID-ZEIT-01`). `SEC-57`: G1 und G2 mit einer
> laufenden Activity in `make e2e-embedded`; der Import über G5; der Outbox-Eintrag ohne `CauseSet` ist Bestand am Typ.
> `E2E-004` und `E2E-005` trägt slice-463, die verteilte Komposition slice-512.

| Satz | Zellen |
|---|---|
| `SPEC-462` Nr. 5 a), b), c), d) | D1; D2 bis D4; R1; R1 bis R3, B2 |
| Festlegung zu F-1 | B1, B3, A1 bis A4 |
| `SPEC-401` Nr. 1 e), Nr. 3 a), b), c), e) | B6; U1, U2; B5, B7; B1; B2 bis B4 |
| `SPEC-401` Nr. 3 d) | G1 bis G5 (Teil A) |
| `SPEC-401` Nr. 4 a) (7) | V4 |
| `SPEC-402` Nr. 7 e) und Nr. 8 | U1 bis U3 |
| `SPEC-005` Nr. 4 b), `E2E-024` | A1, A2 |
| `SPEC-441` Nr. 4 f) (3) | B7 |
| `SPEC-214`, `SPEC-462` Nr. 7 | R2, R3; `EMIT_EVENT`: Bestand aus slice-296 |
| `SPEC-454` Nr. 3 und Nr. 7 | W1, A4 |
| `REG-E2E-010`, `E2E-013` | D1 bis D4, R1; D2 |
| `E2E-023` | ein Audit je Abbruch: A1; das Übrige wie in slice-463 zugeordnet |

**F-4, §3 und Plan zu slice-641:** B7 trägt den Beleg. In slice-641 §4 beim Start ergänzen:

> slice-297 liegt in `done/`: O7 und O15 brauchen eine ausführbare Activity und ihren Herkunftsbeleg. Sonst gehen beide
> als eigener Slice hinter slice-297.

**F-5, §2, Punkt zu `SPEC-214`:** „und `INVOKE_ACTIVITY` mit `Retry-After`“ ersetzen durch „und `INVOKE_ACTIVITY`“.

**F-6, §3, Dateitabelle von Teil B:**

| Datei / Komponente | Begründung |
|---|---|
| `blf-api`: `ProcessActivity`, `ActivityContext`, `ProcessCommands`, `ProcessCommand`, `ProcessDeclarations` | Verträge; Parametertypen über `DataType` |
| `RulePackage.kt`, `blf-rules`, `blf-catalog` | Schritt lesen und prüfen |
| `ProcessStepEvaluation.kt` in `blf-engine`, `ProcessReadBinding.kt` | Parameter und ihre Urheber |
| neue Klasse für die Ausführung in `blf-process` | Start, Befehle, Abschluss; `ProcessKernel` ruft sie allein auf |
| `ProcessStandwahl.kt` · `revocation` | Weg von O endet an `INVOKE_ACTIVITY` |
| `ObjectProcessObjectCommands.kt` | Herkunftsbeleg bei `execute` |
| beide Kompositionen | Registrierung vor `initialize` |
| `signaturstand.txt`, `soll.tsv`, Sensor-Beschreibungen | aus den Läufen |
| `docs/user/komposition.md`, `docs/user/regelpakete.md` | Transaktion, Reihenfolge der Befehle, Grenzen |

In §1 „Die Kandidatenwahl von `APPLY_COMMAND` bleibt bei Slice 057“ ersetzen durch „Die Kandidatenwahl gilt für
`APPLY_COMMAND`; ein Befehl aus einer Activity läuft über `execute`“.

**§4, Start ergänzen:**

> Teil A liegt in `done/`, und die Festlegung zu `SPEC-462` Nr. 5 f) steht auf `main`. Kein Slice in `in-progress/`
> nennt in §3 `ProcessKernel.kt`, `ProcessStandwahl.kt` oder `RulePackage.kt`; das betrifft slice-641, slice-642, den
> daraus geschnittenen Teil zum Warten, slice-648, slice-699 und slice-736.

## Antworten zu den Fragen des Auftrags

- **Schon gebaut:** Handler mit `execute`, `CommandLedger`, Abbruch vor der Wirkung, Buchung der Versuche, Fristen und
  Vorgaben. Der Leser weist `INVOKE_ACTIVITY` noch ab; Verträge und Registrierung fehlen.
- **Genau einmal:** Befehle ja, weil sie mit dem Schritt festschreiben. Die äußere Wirkung mindestens einmal; dafür ist
  die `commandId` gleich.
- **Kundenlogik als Code:** kein neuer Weg. Ein Paket nennt allein eine registrierte Activity und Ausdrücke (D2); der
  Code liegt in der Anwendung.
- **Gesperrter Mandant:** A4; beim Start ruht die Arbeit schon heute.
- **`ProcessKernel`:** nahe der Grenze von 600 Zeilen, deshalb eine eigene Klasse.
- **slice-642:** beide Teile ändern `ProcessStandwahl.kt` bzw. `ProcessKernel.kt`; nacheinander. Eine Activity, deren
  Parameter ein berechnetes Attribut liest, wartet nicht: `SPEC-401` Nr. 4 a) (4) gilt der Standwahl.
- **slice-434:** ändert die Prozessbefehle der Engine; Teil B folgt ihm.
- **slice-736:** ändert `RulePackage.kt`; nacheinander.
- **slice-641, slice-653:** folgen auf Teil B, soweit sie eine Activity brauchen.
- **slice-615, slice-280:** keine gemeinsame Stelle außer der Komposition bzw. Stempeln.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Urheber im Kontext eines Befehls | `ProcessCommandContext.causes` trägt sie; der Weg für Parameter fehlt nur in `ProcessReadBinding` |
| Kennung des ersten Befehls gegen die von `APPLY_COMMAND` | keine Kollision: verschiedene Schritte haben verschiedene `stepId` |
| `ARCH-NEG-40` | kein eigener Thread nötig: Die Activity läuft auf dem Thread des Schritts, die Frist prüft die Lease |
| `SEC-57` gegen slice-764 | kein doppelter Träger |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Reaktion ohne Festlegung (1) · Umfang fehlt im Plan (1) · Matrix fehlt (1) · Anforderung ohne
Träger (1) · Erwartung ohne Gegenstand (1) · Ist-Angabe veraltet (1)

## Verdikt

**So nicht baubar.** F-1 braucht eine Festlegung, bevor jemand den Schrittpfad ändert. Teil A ist baubar, sobald der
Satz zu Threads bestätigt ist.

**Übergabe:** Der Architect entscheidet F-1 und den Satz zu F-2. Der Planner schneidet und arbeitet den Wortlaut ein.
