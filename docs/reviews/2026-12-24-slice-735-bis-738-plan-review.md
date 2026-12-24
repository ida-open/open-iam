# Review-Report: Pläne slice-735, slice-736, slice-737 und slice-738 — 2026-12-24

**Review-Art:** Plan — Zellen, Satztabellen, Dateilisten und Trigger vor dem Code.

**Gegenstand:** die vier Pläne auf `main`, `02b13b8cf`; zum Abgleich slice-711 und der Zuschnitt `s711-schnitt.md`,
dazu slice-296 mit Plan und Code auf seinem Zweig, `f16ab925f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) in der Fassung 0.132.0
- SPEC-005 Nr. 5 und Nr. 6, SPEC-382 Nr. 7, SPEC-386 Nr. 6 und Nr. 9 b), SPEC-402 Nr. 7, SPEC-440 Nr. 6, SPEC-457
  Nr. 3, SPEC-462 Nr. 1, Nr. 2 und Nr. 6, SPEC-463 Nr. 1, SPEC-465, SPEC-492, `REG-E2E-020`, `POL-E2E-033`
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- Code: `ProcessKernel`, `ProcessCommandStep`, `ProcessEventStep` (Zweig), `EventTrigger`, `ProcessExecutionAuthority`,
  `RulePackage`, `RuleChecker`, `RulePackageCatalog`, `PostgresUnitOfWork`, `AccessMutationParticipant`,
  `MutationRightsBackgroundPostgresTest`

**Selbst gefahren:** ein Textvergleich der Zellen von slice-735 mit dem Zuschnitt (gleich). Kein Gradle, kein `make`;
keine Zelle und keine Mutation ist gefahren. Aussagen über rote und grüne Mutationen folgen aus dem Lesen des Codes.

## Findings

### slice-735

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Mutation von I8 bleibt an der genannten Erwartung grün. PostgreSQL löst eine Verklemmung mit `40P01` auf, `PostgresUnitOfWork` macht daraus `CONFLICT`, und `retrying` wiederholt die Transaktion ohne gezählten Versuch. Beide Seiten enden also auch bei falscher Sperrfolge. Der Fall muss `40P01` selbst beobachten. | DoD „wird unter ihrer Mutation rot“, SPEC-386 Nr. 6 | slice-735 §3, I8 | ja, E2E | Mutation ohne sichere Wirkung |
| F-2 | LOW | Der Kopf nennt Stellen, die in der Satztabelle fehlen: SPEC-301 Nr. 5 b), SPEC-166, SPEC-420, SPEC-441 Nr. 5, SPEC-454 Nr. 7. Die Zellen dazu gibt es. | DoD „Satztabelle stimmt“ | slice-735 §3, Satztabelle | ja, Lesen | Satztabelle unvollständig |

### slice-736

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-3 | MEDIUM | T10 kann nicht verklemmen. Nach slice-735 sperrt die Anlage im Commit die Korrelation, aber keine fremde Instanz. Sperrt jede Seite zuerst ihre eigene Instanz, wartet eine an der Korrelation und läuft nach dem Commit der anderen weiter. Der Gegner, der Instanzen unter der Korrelation sperrt, ist `EVENT_PROCESSING`. Diese Lage deckt für `EMIT_EVENT` auch slice-296 nicht: Es verweist auf I8, und I8 führt allein Befehle. Dazu gilt F-1. | SPEC-462 Nr. 6 d), SPEC-386 Nr. 6 | slice-736 §3, T10 | ja, E2E | Mutation ohne sichere Wirkung |
| F-4 | MEDIUM | Ein Ereignis ohne `typeId` hat zwei Ursachen: Die Instanz hat kein Objekt, oder ihr Objekt ist gelöscht und ihr `trigger` legt keinen Typ fest. T8 führt nur die erste. Ein Bau, der fehlendes `typeId` als „kein Objekt“ liest, besteht alle Zellen und verliert das Objekt. Unterscheidbar sind beide an `payload.instanceId`: Gleicht es `aggregateId`, gibt es kein Objekt. | SPEC-465 Nr. 4 | slice-736 §3, T8 und T9 | ja, Unit | fehlende Zelle |
| F-5 | MEDIUM | Kein Kreis in K1 bis K8 besteht allein aus Definitionen ohne `typeId`. Eine Suche je genanntem `typeId` findet ihn nicht und besteht alle Zellen. Nach der Regel ist er abzuweisen. | SPEC-005 Nr. 5 d), [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | slice-736 §3, K8 | ja, Unit | fehlende Zelle |
| F-6 | LOW | slice-296 verweist mit den alten Nummern auf slice-736: Wirkbeginn „T4“ ist dort T5, die Spalte Objekt „T1, T3“ ist T4 und T8, `typeId` und fester Typ „T1 bis T3“ sind T1 bis T4. | Traceability | slice-296 §1, §3 (Satztabelle, „Schleife“, „Abgetrennt“) | ja, Lesen | Verweis auf falsche Zelle |

### slice-737

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-7 | MEDIUM | Die Mutationen von P2 und P7 können grün bleiben. Liest der Prozess einen Wert, den die begünstigte Person geschrieben oder bewirkt hat, bringt schon der gelesene Stand sie als Urheberin mit. Dann wird auch ohne Urheber am Ereignis abgewiesen. So arbeitet die genannte Vorlage: Ihr Prozess liest das berechnete Attribut derselben Identität, deren Eingabe die Person ändert. Ohne Lesen löst dort aber schon die Eingabe den Prozess aus. Für P4 gilt dasselbe am Objekt des zweiten Ereignisses. | SPEC-402 Nr. 7 e), DoD „wird unter ihrer Mutation rot“ | slice-737 §3, „Gemeinsamer Aufbau“ | ja, E2E | Mutation ohne sichere Wirkung |
| F-8 | INFO | In der DoD steht nach dem Punkt „Tags“ eine überzählige Leerzeile. | — | slice-737 §2 | ja, Lesen | Redaktion |

### slice-738

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-9 | MEDIUM | F8 ist so nicht baubar. `AccessGrantChanged.v1` schreibt im Hauptcode allein `AccessMutationParticipant.replayDeletion`, also die erneute Anwendung des Löscharchivs. Ein anderes Ende eines Zugriffs gibt es in der Referenzanwendung nicht. Dort sind die Urheber `unknown`, wie `ArchivwiederanwendungPostgresTest` prüft; „mit den Urhebern der Änderung“ trifft nicht zu. | SPEC-465 Nr. 4, SPEC-402 Nr. 3 | slice-738 §1, §3, F8 | ja, E2E | Zelle ohne baubaren Weg |
| F-10 | LOW | §6 nennt neun Typen ohne Schreiber. Von den elf Typen hat allein `AccessGrantChanged.v1` einen; es sind zehn. | §1 desselben Plans | slice-738 §6 | ja, `grep` | Zahl widerspricht dem Bestand |
| F-11 | INFO | Der Reader setzt für `RoleAssignmentChanged.v1` ohne `typeId` den festen Typ ein, und `RuleChecker` verlangt ihn danach in `schemaRefs`. SPEC-463 Nr. 1 b) verlangt dort allein genannte Typen. Für die acht Typen mit Objekt sollte F1 sagen, ob das Paket `schemaRefs` führt. | SPEC-463 Nr. 1 b) | slice-738 §3, F1 | ja, Unit | offene Randform |

## Fertiger Wortlaut

**F-1**, I8, Ergänzung am Ende der Erwartung: „; keine Transaktion endet mit `40P01`. Der Fall zählt diesen SQL-Zustand
an der `UnitOfWork`, weil der Kern ihn als `CONFLICT` ohne Versuch wiederholt.“

**F-2**, Satztabelle, neue Zeilen:

```text
| `SPEC-301` Nr. 5 b), der Löschlauf entfernt offene Zeilen | I5 |
| `SPEC-166`, Backoff einer gescheiterten Zeile | I13 |
| `SPEC-420`, Größe einer Gruppe | I12 |
| `SPEC-441` Nr. 5, `unhandled` und `markHandled` | I2, I12 |
| `SPEC-454` Nr. 7, Anlage im Commit der Mutation | I6, I7 |
```

**F-3**, T10 neu:

```text
| T10 | Schritt `EMIT_EVENT`, dessen Ereignis eine Instanz beginnt; zugleich `EVENT_PROCESSING` für ein anderes Ereignis derselben Korrelation, auf das die erzeugende Instanz später wartet. Barriere wie in I8 (slice-735) | beide enden, keine Transaktion mit `40P01`; genau eine neue Instanz, das andere Ereignis einmal vorgemerkt, kein Versuch verbraucht (`SPEC-462` Nr. 6 d)) | E2E | eigene Instanz vor der Korrelation gesperrt |
```

**F-4**, T8, zusätzliche Lage: „Objekt gelöscht, und der `trigger` der erzeugenden Instanz legt keinen Typ fest
(`aggregateId` ungleich `instanceId`, ohne `typeId`)“. Erwartung: „es beginnt allein eine Definition ohne `typeId`, ihre
Instanz hat das gelöschte Objekt“. Mutation: „fehlendes `typeId` gilt als kein Objekt“. T9, zusätzliche Lage: „ohne
`payload.instanceId` oder mit ungültigem“.

**F-5**, K8, Lage: „Kreis über drei Pakete: alle `ticket`; `ticket`, ohne, `ticket`; alle ohne; `ticket`, ohne, anderer
Typ“. Erwartung: „die ersten drei abgewiesen, der vierte aktiv“. Zusätzliche Mutation: „Suche allein je genanntem
`typeId`“.

**F-6**, slice-296, Satztabelle: `SPEC-005` Nr. 6 → „T5“; `SPEC-462` Nr. 2 a) und b) → „T1 bis T4“; `SPEC-465` Nr. 4,
Spalte Objekt → „T4, T8“. In §1 und in der Tabelle „Abgleich“ statt „T1 bis T6“: „T1 bis T10 und K1 bis K10“. In
„Schleife“ statt „Mit dem Auslöser entsteht sie (T5)“: „Mit dem Auslöser verhindert sie die Regel gegen Kreise (K1 bis
K10 in slice-736)“. Die Tabelle unter „Abgetrennt“ entfällt; der Verweis auf slice-736 genügt.

**F-7**, slice-737 §3, nach „Gemeinsamer Aufbau“:

> In P2, P4 und P7 liest der Prozess, der die Beziehung anlegt, keinen Wert, den die jeweilige Person geschrieben oder
> bewirkt hat, weder in `EVALUATE_RULE` noch in einem Befehlsfeld; sonst bringt schon der gelesene Stand ihre Urheber
> mit (`SPEC-402` Nr. 7 e)). Ihn löst allein das Ereignis des genannten Wegs aus: In P2 liegt die Eingabe des
> berechneten Attributs an einem Objekt eines anderen Typs, in P7 ändert der erste Prozess ein Objekt eines anderen Typs
> als das seines Auslösers.

**F-9**, F8 neu:

```text
| F8 | Die erneute Anwendung des Löscharchivs beendet beim Start der Referenzanwendung den Zugriff einer Identität auf ein gelöschtes Zielobjekt; aktiver Prozess auf `AccessGrantChanged.v1`, sein Befehl begünstigt niemanden | im selben Commit eine Instanz an der Identität, ihre `causes` sind die der Zeile (`unknown`); nach `READY` läuft sie bis `COMPLETED` | E2E | Modul nennt den Typ nicht; `unknown` geht an der Instanz verloren |
```

Dazu in §1, „Keine neuen Erzeuger“, nach dem ersten Satz: „`AccessGrantChanged.v1` entsteht dabei allein bei der
erneuten Anwendung des Löscharchivs.“

**F-10**, §6: „Für zehn Typen“ statt „Für neun Typen“.

## Negativbefunde

- **slice-735, Zellen:** I1 bis I3 und I5 bis I13, zwölf Zeilen, sind wortgleich mit dem geprüften Zuschnitt.
- **slice-735, Dateien:** Die Liste trägt den Bau. `MemoryBackgroundWork` ist mit „Speicherdoppel“ gemeint.
- **slice-735, Start:** Die zwei Sätze zu SPEC-492 Nr. 5 und SPEC-440 Nr. 6 g) und h) fehlen auf `02b13b8cf` noch. Der
  Plan nennt das selbst als Bedingung. In `in-progress/` liegt allein slice-296.
- **slice-736, `REG-E2E-020`:** Jeder Teilfall hat mit K1 bis K7 eine Zelle in E2E. Die Negative aus
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
  ist mit
  K1, K2 und K4 belegt.
- **slice-736, Baubarkeit:** Die Aktivierung hält den Rechtezähler des Mandanten ausschließlich und liest die anderen
  aktiven Stände schon; K6 und K10 brauchen keine neue Sperre.
- **slice-737, Vollständigkeit:** Mit P3 aus slice-296 ist jeder Teilfall von `POL-E2E-033` belegt.
- **slice-738, Objekttabelle:** Elf Typen, Objekt und Modul stimmen mit SPEC-465 Nr. 4 überein. `AssignmentGate` ist der
  Ort der Ereignistypen von `open-iam-access`.
- **Naht zwischen den Slices:** slice-711 führt I4, den Zustellteil von I5, Z1 bis Z11 und X1 bis X4 und verweist für
  den Rest auf slice-735. W4 und W7 aus slice-296 sind I6 und I8. slice-512 nennt `REG-E2E-020` und `POL-E2E-033`.
  Offen war allein die Sperrfolge von `EMIT_EVENT` gegen `EVENT_PROCESSING` (F-3).

## Verdikt

| Slice | Verdikt |
|---|---|
| slice-735 | bestanden; F-1 vor dem Bau von I8 eintragen. Start, sobald die zwei Spec-Sätze auf `main` liegen |
| slice-736 | bestanden, sobald F-3, F-4 und F-5 eingetragen sind |
| slice-737 | bestanden, sobald F-7 eingetragen ist |
| slice-738 | bestanden, sobald F-9 eingetragen ist |

Kein Plan muss neu geschnitten werden, und kein Befund verlangt eine Änderung der Spezifikation. Wird der Wortlaut oben
übernommen, braucht es keine Nachschau.

**Summary:** 0 HIGH, 6 MEDIUM, 3 LOW, 2 INFO.

**Finding-Klassen:** Mutation ohne sichere Wirkung (F-1, F-3, F-7) · fehlende Zelle (F-4, F-5) · Zelle ohne baubaren Weg
(F-9) · Satztabelle, Verweis, Zahl (F-2, F-6, F-10). Die erste Klasse trat schon im Review des Zuschnitts von slice-735
auf. Geprüft sind deshalb alle Zellen der vier Pläne, deren Mutation eine Sperrfolge oder fehlende Urheber betrifft: I8,
T7, T10, P2, P4, P7 und F8.

**Übergabe:** an den Planner. F-6 trägt slice-296 beim nächsten Nachziehen von `main` ein.
