# Verifikation von slice-825 am Stand 285a8abbd — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `b38555e25..285a8abbd` auf dem Zweig `slice-825`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-825 mit RF-1 bis RF-9, Zuordnung und Satztabelle
- `SPEC-004` h), `SPEC-382` Nr. 1 b), `SPEC-388` Nr. 1 a) und Nr. 7 e), `SPEC-401` Nr. 3 e), `SPEC-441` Nr. 2,
  `SPEC-461` Nr. 6, `SPEC-513` Anm. 6, `SPEC-542` Anm. 10
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- Belege des Implementers: Gate-Nachweis, Stempel, Protokolle der Läufe und der 38 Mutationen

Selbst gefahren, in einem eigenen Klon von `285a8abbd`: vier Unit-Klassen ohne Änderung, sieben eigene Mutationen gegen
Unit-Tests, `RechtepruefungLesefehlerIntegrationTest` gegen PostgreSQL ohne Änderung und mit zehn Mutationen, dazu
eine eigene Probe mit echten Serverfehlern. `make gates`, `make stempel-check`, `make spec-abdeckung` und E2E fuhr die
Verifikation nicht; zu den ersten drei las sie die Protokolle.

---

## Verdikt

**Nicht bestanden an `285a8abbd`.** Die drei Liefer-Punkte sind gebaut. Der Diff verschlechtert aber einen Weg
außerhalb der Rechteprüfung: Ein Konflikt am Modulverzeichnis beendet das Wiederanwenden archivierter Löschungen, statt
wiederholt zu werden (V-3). Außerdem fehlt für den Prozessschritt (RF-8) der Beleg am ausgelieferten Handler (V-1).

Der Zweig lief während der Verifikation weiter. `f44d03da0` korrigiert V-3; eine Ergänzung dazu ist angekündigt. Beides
ist nicht verifiziert und Gegenstand der Nachschau.

| DoD | Verdikt | Beleg |
|---|---|---|
| **Wächter und Vorschau** (RF-1 bis RF-3) | bestätigt | Integration grün und unter eigenen Mutationen rot; Probe mit beendeter Sitzung und Sperrzeitgrenze; Mutationen am Kern im Protokoll |
| **Entscheidung** (RF-4, RF-5) | bestätigt | wie zuvor; Probe mit echtem Ablauf der Frist, die Transaktion liest danach weiter |
| **Wirkung am Anwendungsfall** (RF-6, RF-7, RF-9) | bestätigt | Fälle gelesen und grün; Mutationen im Protokoll rot |
| **Wirkung**, Neuberechnung (RF-8) | bestätigt | eigene Mutation V4 rot |
| **Wirkung**, Prozessschritt (RF-8) | Verhalten bestätigt, Beleg unvollständig: V-1 | Kern belegt; V1 bis V3 an den Handlern bleiben grün |
| Jede Zelle rot, Satztabelle stimmt | bestätigt bis auf V-1 | 38 Mutationen im Protokoll rot; danach ändert sich im Hauptquelltext allein `ModuleOriginProof.kt` |
| Zuordnung je Aufrufstelle | unvollständig: V-3 | gegen den Code gelesen; `ModuleRegistry.requireReplayBinding` fehlt |
| `@spec` und Matrix | bestätigt | Tags an den neuen Fällen, Matrix im Diff fortgeschrieben; Protokoll von `make spec-abdeckung` |
| `make stempel-check` | bestätigt für diesen Stand | Protokoll: „Selbstprobe und Stempel gueltig“; der Stempel der Persistenz nennt den Eingangs-Hash des Integrationslaufs |
| E2E | kein Auslöser im Diff | siehe „Offen für die Closure“ |
| `make gates` | bestätigt für den Code ab `9379438f2` | Nachweis und Protokoll; danach ändern sich allein Matrix und ein Stempel. Auf dem Stand für `main` neu |
| Review, Closure-Notiz, Register, Risiken aus §6, Paarungen | offen | Closure |

**Einstufung.**

| Punkt | Stufe | Geschützte Eigenschaft und Folge |
|---|---|---|
| RF-1 bis RF-5 | korrektheitskritisch | Eine zulässige Handlung wird nicht wegen eines Konflikts abgewiesen; beide Ausgänge verweigern, eine unzulässige Erlaubnis entsteht nicht |
| RF-6, RF-7, RF-9 | korrektheitskritisch | Genau eine Wirkung nach der Wiederholung, keine nach dem Ende |
| RF-8 | sicherheitskritisch am Entzug | Gälte der Konflikt am Wächter als Abweisung, könnte ein Entzug im Prozess ausbleiben. Deshalb verlangt V-1 den Rot-Beleg am Handler |
| Matrix, Sensor-Texte | unkritisch | ändern keine Entscheidung |

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „Ausdrücklich NICHT“ steht.

## Die drei nachgefragten Zusagen

- **RF-9 c), umformuliert:** belegt. Die Auswertung kennt keinen Kurzschluss; ein Pfad bleibt allein ungelesen, wenn ein
  früherer Fehler sie beendet. „Der Befehl gelingt“ war im Objektbefehl nicht erreichbar. Der neue Wortlaut entspricht
  `SPEC-461` Nr. 6; `UnreadPathFailureTest` und `CheckedStoresTest` halten ihn.
- **RF-8, Neuberechnung, allein Wächter:** belegt. Beim Schreiben der Neuberechnung ruft der Wächter keine Vorschau, und
  `authorize` gehört nicht zum Weg. Der Wächter ist dort die einzige Lesung der Rechteprüfung.
- **RF-8, Prozessschritt ohne ausgelieferten Handler:** am Kern belegt, am Handler nicht; siehe V-1.

## Eigene Mutationen

Ohne Änderung: `PendingValueRightsTest` 8, `RightsReadFailureTest` 5, `UnreadPathFailureTest` 2,
`PostgresReadFailureTest` 2 Fälle, `RechtepruefungLesefehlerIntegrationTest` 5 Fälle, alle grün. V1, V2, V3 und V7
liefen zusammen in einem Lauf, V4 bis V6 in einem zweiten. Jeder Integrationslauf trug mehrere Mutationen; genannt ist
die Lesung, an der der Fall scheitert.

**Unit**, gegen alle Fälle von `blf-testing`, dazu `blf-engine` und `open-iam-access` (V1 bis V3) bzw. `blf-security`
(V4 bis V6); V7 allein gegen `PostgresReadFailureTest`:

| Nr. | Mutation | Ergebnis |
|---|---|---|
| V1 | Beziehungsbefehl im Prozess meldet den Lesefehler des Wächters als `POLICY_UNAVAILABLE` | **grün** |
| V2 | Objektbefehl im Prozess, ebenso | **grün** |
| V3 | `AssignmentGate`, ebenso | **grün** |
| V4 | Neuberechnung hält den Lesefehler als Abweisung | rot, zwei Fälle in `RightsReadFailureTest` |
| V5, V6 | Siegelzeile und Gleichheitsformen melden `TransactionFailed` als `PSEUDONYMIZATION_UNAVAILABLE` | rot, 17 Fälle; einzeln nicht getrennt |
| V7 | `get` der Datensätze stuft allein die Katalogabfrage ein | grün in der Unit-Klasse, rot in der Integration |

**Integration** gegen PostgreSQL:

| Lauf | Einstufung entfällt an | Rot |
|---|---|---|
| A | `get` der Datensätze (V7), Objekt, `unfinished` | RF-1 „get“, RF-2 „Objekt“, RF-3 „unfinished“ |
| B | Zähler, Zahl der Beziehungen, `blocksOf`; in der Frist wird jeder Fehler eingestuft | RF-1 „Sperre“, RF-2 „Zahl der Beziehungen“, RF-3 „blocksOf“, RF-5 „Objekt 57014“ |
| C | `valueEqualityForms`, `openCauses`; zugleich am Ende der Frist | RF-2 und RF-4 „Gleichheitsformen je Wert“, RF-3 „openCauses“ |

In C war RF-4 erst dort rot, wo Lesung und Ende der Frist beide nicht einstufen; an den übrigen Lesungen der Sicht
genügt die Einstufung der Lesung. Die Mutation allein am Ende der Frist ist nach dem Protokoll des Implementers in
`PostgresAbortedTransactionTest` rot.

**Probe mit echten Serverfehlern.** Die Fälle des Slice lassen den Server einen gewählten Zustand melden; die Sitzung
lebt dabei weiter. Die Probe beendete die Sitzung (`57P01`), ließ das Statement-Limit an einer gesperrten Tabelle
ablaufen und überschritt die Sperrzeitgrenze am Rechtezähler (`55P03`). Die Ausgänge waren `UNAVAILABLE` ohne und mit
Frist, `POLICY_UNAVAILABLE` mit weiter lesbarer Transaktion und `CONFLICT`, jeweils schon an der Lesung. Beim Ende der
Sitzung in der Frist gilt der erste Fehler, das gescheiterte Zurückrollen ist unterdrückt.

## Befunde

### V-1 — Kein Fall hält den Ausgang am ausgelieferten Prozessbefehl (MEDIUM, Test, vor der Closure)

- **Quelle:** DoD „Wirkung am Anwendungsfall“, RF-8; `SPEC-401` Nr. 3 e); `SPEC-388` Nr. 1 a)
- **Stellen:** `ObjectProcessRelationCommands.prepare`, `ObjectProcessObjectCommands.prepare`, `AssignmentGate`
- **Befund:** Der Fall in `RightsReadFailureTest` ruft den Wächter aus einem Teststellvertreter des Handlers. Wandelt
  einer der drei ausgelieferten Handler `TransactionFailed` des Wächters in `POLICY_UNAVAILABLE`, bleibt jeder gefahrene
  Test grün (V1 bis V3). Der Code ist richtig: Keiner der drei fängt die Ausnahme.
- **Fehlender Fall:** je Handler ein Wächter, dessen `check` mit `CONFLICT` und mit `UNAVAILABLE` endet; `prepare`
  reicht dieselbe Ausnahme weiter und schreibt nichts. Am Entzug der Zuweisung ist er am wichtigsten.

### V-3 — Konflikt am Modulverzeichnis wird nicht wiederholt (MEDIUM, Code, vor der Closure)

- **Quelle:** `SPEC-441` Nr. 2 e)
- **Stelle:** `ModuleRegistry.requireReplayBinding` in der Transaktion des Eintrags
- **Befund:** Die Stelle fängt `RuntimeException`. Vor dem Diff lief die `SQLException` daran vorbei, und der Eintrag
  wurde wiederholt. Jetzt endet `CONFLICT` als `InitializationFailed` mit `PORT_NOT_CONFIGURED`, ohne Wirkung.
- **Herkunft:** Gefunden hat es das Review (F-1). Diese Verifikation hatte die Fangstellen zuvor gelesen und die Stelle
  übersehen; die zweite, vollständige Suche bestätigt sie und findet keine weitere.

### V-2 — Dateitabelle in §3 weicht vom Diff ab (LOW, Plan; an `1d2fa073a` behoben)

- **Quelle:** Plan §3, Dateitabelle
- **Befund:** `PostgresPolicyDataSource.kt` steht als geändert, der Diff berührt sie nicht. `ModuleOriginProof.kt` ist
  geändert und steht allein in der Zuordnung.

## Plan gegen Diff

| Gegenstand | Ergebnis |
|---|---|
| Einstufung an der lesenden Operation, Schreibwege unverändert | wie geplant |
| Fangstellen in Wächter, Vorschau und Autorisierungsschritt | unverändert, wie geplant |
| `RelationExpressionReads` | wie `SPEC-461` Nr. 6 |
| `ModuleOriginProof` gibt wieder `SQLException` | im Plan genannt; hält den bisherigen Ausgang außerhalb von `execute` |
| Lesefehler ist jetzt eine `RuntimeException` | Fangstellen für `RuntimeException` und `Exception` im Hauptquelltext gelesen: Allein `requireReplayBinding` verdeckt ihn (V-3) |
| RF-9 c) | Wortlaut mit dem Bau geändert; der Planner bestätigt ihn an der Closure |
| Start und Verdrahtung | unverändert; kein zusätzlicher Lauf von `make e2e-embedded` vor dem Review |

## Offen für die Closure

- **Nachschau:** Korrektur zu V-3 samt Ergänzung und RF-10 mit roter Mutation; Testfälle zu V-1.
- **Läufe:** Der Zweig enthält inzwischen `main` mit slice-827, das den Rahmen nach `SPEC-513` Anm. 6 Satz 3 ändert. Der
  Gate-Nachweis gilt weiter für `9379438f2`, also für einen Stand davor. Nötig sind auf dem Stand für `main`
  `make integration-test-blf-persistence-postgresql`, `make gates` und ein `make stempel-check`, das keine Integrations-
  oder Generator-Einheit nennt. Code und Tests zu V-1 und V-3 gehören davor.
- **E2E:** kein Lauf geschuldet. Der Diff gegen `main` enthält an `88d9d6e1a` keinen Auslöser nach `SPEC-542` Anm. 10
  Nr. 7, also nichts unter `referenzanwendung/` und `referenzanwendung-typen/`, nichts am Rahmen und kein
  Durchstich-Skript. Bringt die Ergänzung eine solche Datei, auch einen Test, fahren alle E2E-Targets nacheinander auf
  dem Stand für `main`, und §7 nennt je Target Exit und Commit. Sie belegen dann, dass Start, Objektbefehl,
  Neuberechnung und Prozess in der echten Komposition unverändert enden.
- Bestätigung von RF-9 c) durch den Planner, Closure-Notiz, Paarungen der Welle
