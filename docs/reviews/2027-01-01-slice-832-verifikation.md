# Verifikation: slice-832 — 2027-01-01

**Review-Art:** Verifikation — Umsetzung gegen DoD, Plan und Spezifikation.

**Gegenstand:** slice-832, `55c02e04c..66e76e95a`; dazu gelesen `4f93ceab9` (ein Kommentar), der Merge `a09469b72`
mit slice-829 und der vorbereitete Abschluss `3b4db9e1c`

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — die Slice-Kennung statt des
> Lifecycle-Pfads, der Name eines Targets statt eines Links auf die
> Sensor-Datei, eine Baseline-Stelle als Tag und Pfad in Inline-Code statt als
> Link.

**Eingangs-Kontext:** Plan slice-832,
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
`SPEC-235` Nr. 1 bis 5, `SPEC-236`, `SPEC-366` Nr. 1 a),
`SPEC-386` Nr. 6, `SPEC-440` Nr. 5, `SPEC-542` Anm. 10, `harness/conventions.md`, Protokolle des Implementers.

**Selbst gefahren** in einem eigenen Klon auf `66e76e95a`, JDK 21, mit dem JUnit-Launcher statt Gradle: 212 Fälle der
engen Auswahl ohne Änderung grün, danach 17 Mutationen; die vier überlebenden erneut mit 2562 Fällen aus `blf-engine`
und `blf-testing`. Nicht gefahren: `make gates`, `make integration-test`, E2E. Deren Stand ist aus Protokollen gelesen.

## Verdikt

**Bestanden.** Beide Liefer-Punkte sind erfüllt. Kein Befund blockiert. Die Closure-Pflichten sind noch offen; ihre
Läufe stehen unten.

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| Form am Wächter | bestätigt | `guardedPlan` setzt für jeden gesetzten Wert die neue oder bei gleichem Klartext die gespeicherte Form; Anlage, Anlage durch ein Modul und Änderung laufen durch `applyWrite`. A1, A1u, A2, A2u, A4, A6, A7, A11 und S3 rot; siehe V-1 |
| Reihenfolge und Fehler | bestätigt | Folge `proposeVersion`, Wächter, MAC, Eindeutigkeit, Regeln, `record` nach `SPEC-440` Nr. 5 i), j), l). A5, A5p, S1, S2 rot |
| §3 mit Ausgang und Mutation je Zelle, Satztabelle | bestätigt | Spalten gefüllt, jede geänderte Datei steht in der Tabelle; Stand der Mutationen: V-2 |
| `@spec` und Matrix | teilweise | Tags vorhanden, Matrix im Diff; auf dem Endstand neu zu erzeugen |
| `make stempel-check` ohne Integrationseinheit ohne Stempel | offen | grün auf dem Stand vor dem Merge laut Protokoll; auf dem Endstand neu |
| E2E-Targets | offen | der Diff ändert `referenzanwendung/`, kein Lauf auf diesem Stand |
| `make gates` | offen | Exit 0 auf dem Stand vor dem Merge laut Protokoll; auf dem Endstand neu |
| Review und Verifikation | erfüllt, sobald dieser Bericht im Repo liegt | Review vom selben Tag: bestanden |
| Closure-Notiz, Paarungen | offen | Notiz vorbereitet, Ergebnisse stehen aus |
| Register, Risiken | bestätigt | drei Risiken mit Ausgang, neue Beobachtung angelegt |

Keine DoD-Zeile sagt zu, was unter „Ausdrücklich NICHT“ steht.

## Einstufung

| Punkt | Stufe | Geschützte Eigenschaft und Folge einer Verletzung |
|---|---|---|
| Form am Wächter | sicherheitskritisch | Der Klartext bliebe nicht im Kern: Ein Wächter einer fremden Anwendung könnte ihn speichern oder protokollieren |
| Reihenfolge und Fehler | sicherheitskritisch | Eindeutigkeit vor dem Wächter verriete einen anderen Träger; ein Rest im Tresor verfälschte Verweise und Löschung |
| Matrix, Sensortexte, Anwenderdoku | unkritisch | Darstellung ohne Einfluss auf Entscheidung und Wirkung |

## Eigene Mutationen

| Mutation | Rote Fälle |
|---|---|
| A1 Klartext allein im letzten von mindestens zwei gesetzten Attributen | 3 |
| A1u wie A1, allein bei Änderung | 1 |
| A2 Klartext allein bei Anlage | 4 |
| A2u Klartext allein bei Änderung | 8 |
| **A3 Klartext allein in der Wiederholung nach einem Konflikt** | **0** |
| A4 erster Wächter mit Klartext, Form erst danach | 8 |
| A5 `PSEUDONYMIZATION_UNAVAILABLE` verschluckt | 4 |
| A5p wie A5, Attribut fehlt im Nachher | 7 |
| A6 gespeicherte Form trotz geändertem Klartext | 5 |
| A7 gespeicherte Form ohne Ergebnis des Vergleichs | 5 |
| **A8 Klartext allein bei Anlage durch ein führendes Modul** | **0** |
| **A9 Klartext allein bei Schreiben mit Beziehungen** | **0** |
| A11 Klartext bei Änderung, wenn vorher kein Wert stand | 2 |
| **A13 Gleichheitsformen fehlen am Wächter** | **0** |
| Stichprobe S1 Eindeutigkeit vor dem Wächter | 1 |
| Stichprobe S2 `record` vor den Wächtern | 14 |
| Stichprobe S3 neue Form bei gleichem Klartext | 5 |

A3, A8, A9 und A13 blieben auch mit 2562 Fällen grün.

## WF-3 bei `TOKENIZED` und WF-6

- **WF-3: keine Lücke.** Gleicher Klartext findet denselben Tresoreintrag und ergibt dasselbe Token; gespeicherte und
  neue Form sind dort gleich, die Mutation ändert nichts. Die Wahl hängt nicht am Verfahren. Den Unterschied prüfen
  `OCP-SC-20` nach einem Schlüsselwechsel und `GuardedPseudonymTest`; S3 wird dort rot.
- **WF-6: keine Lücke, die vor der Closure zu schließen ist.** Der Kern schreibt vor der Abweisung nichts und beendet
  die Transaktion vor dem Audit; das prüft der Unit-Fall. Dass PostgreSQL die Sperre eines Tresoreintrags beim Abbruch
  freigibt, prüft `VLT-CT-07` in `make integration-test-blf-persistence-postgresql`. Abbrüche des ganzen Objektports an
  PostgreSQL fährt `ProtectedValuesDurchstichTest`. Kein Fall verbindet die Abweisung eines Wächters mit PostgreSQL;
  die Sensor-Beschreibung nennt, dass die Sperren die des Speicher-Doubles sind.

## Befunde

### V-1 — Drei Wege zum Wächter ohne Fall mit geschütztem Wert (LOW, Test)

- **Quelle:** DoD „Form am Wächter“; `v7.0.0` · `regelwerk/modul-11-verification.md`
- **Befund:** A3, A8 und A9 bleiben grün: Kein Fall bindet einen Wächter und prüft die Form bei einer Wiederholung nach
  `CONFLICT`, bei der Anlage durch ein führendes Modul oder bei einem Schreiben mit Beziehungen. Der Code ist dort nach
  Lesung richtig: Alle drei Wege rufen dasselbe `guardedPlan`, das weder Versuch noch Weg kennt. Ein Leck entstünde
  erst durch eine neue Verzweigung.
- **Empfehlung:** Die drei Fälle in `ObjectPseudonymGuardTest` noch in diesem Slice ergänzen, vor dem ohnehin nötigen
  Lauf von `make gates`. Der Abschluss hängt nicht daran.

### V-2 — Stand der Mutationsläufe fehlt (LOW, Plan)

- **Quelle:** `AGENTS.md` §6, Beleg mit Commit
- **Befund:** §7 nennt „14 Mutationen“, jede rot, ohne den Stand. Sie liefen auf einer Fassung vor `66e76e95a`.
- **Empfehlung:** Den Stand nennen. S1 bis S3 bestätigen drei davon auf `66e76e95a`.

### V-3 — Gleichheitsformen am Wächter des Objektports ohne Fall (INFO, Test)

- **Befund:** A13 bleibt grün. Der Vertrag von `PlannedObjectChange.afterEqualityForms` gilt auch am Wächter; geprüft
  ist er dort allein für den Prozessbefehl. Die DoD sagt dazu nichts zu, und Klartext wird nicht sichtbar.

Die Sperrfolge über zwei Durchgänge (Review F-1) sehe ich nach Lesung ebenso: Ein Abbruch endet als `CONFLICT` und wird
ohne Teilzustand wiederholt. Sie steht in §6 und im Register und ist kein Verstoß gegen die Spezifikation.

## Plan gegen Diff

| Gegenstand | Ergebnis |
|---|---|
| `propose` vor den Wächtern, `record` beim Schreiben | wie geplant |
| `form` und `formVersion` entfallen, Bindung bleibt | wie geplant; Start und Verdrahtung unverändert, ein zusätzlicher E2E-Lauf vor dem Review war nicht verlangt |
| Wächterzellen in `OCP-SC-20` und `OCP-SC-21` statt neuer Kennungen | im Plan begründet |
| `tools/repo/process-proof/soll.tsv` | vom Slice nicht geändert; nach dem Merge gleich der Fassung von slice-829 und `main`. `make process-proof-check` laut Protokoll 4125 Formen, 0 Befunde |

## Nötige Läufe an der Closure

Auf dem Stand, der nach `main` geht, nach der letzten Änderung am Code:

1. `make gates`, auch für die Stempel von `blf-engine` und `blf-testing` nach Merge und Kommentaränderung.
2. `make stempel-check`. Nennt es eine Integrations- oder Generator-Einheit, `make integration-test` fahren und die
   Stempel committen; nach dem Merge von slice-829 ist das zu erwarten.
3. `make spec-abdeckung`, danach eine geänderte Matrix committen.
4. `make e2e-embedded` über den Budget-Runner im Modus `auto` mit `--closure`, danach `make keycloak-e2e-embedded`
   (`SPEC-542` Anm. 10 Nr. 7). §7 nennt je Target Commit und Exit, für das erste auch Betriebsart und Grund.

Verlangt ist Exit 0 des ganzen Targets, keine Auswahl. Für diesen Diff tragen besonders:

- **Geänderter Aufbau:** `ObjectVersionProvenancePostgresTest`
- **Objektport mit Tresor und Abbrüchen:** `ProtectedValuesDurchstichTest`, `PostgresPseudonymVaultDurchstichTest`
- **Gleichheit und Schlüsselwechsel:** `SourcePseudonymEqualityDurchstichTest`, `PseudonymRekeyDurchstichTest`,
  `PseudonymSchluesselabgleichDurchstichTest`, `TresorumstellungDurchstichTest`
- **Wächter, Rechte, Prozess:** `GuardStandPostgresTest`, `PseudonymPolicyDurchstichTest`,
  `PseudonymAdvantageDurchstichTest`, `ProzessPseudonymDurchstichTest`
- **Sperren und Löschen:** `ObjectMutationLockDurchstichTest`, `ObjectDeletionCleanupDurchstichTest`,
  `PseudonymPurgeDurchstichTest`
- **Keycloak:** `KeycloakDurchstichTest`, `GanzerWegTest`

## Nachschau zu V-1 bis V-3

**Gegenstand:** `5425da259`, allein V-1 bis V-3 · **Datum:** 2027-01-01 · **Modell:** claude-opus-5-6

**Ergebnis:** V-1, V-2 und V-3 sind geschlossen. Kein neuer Befund.

**Selbst gefahren** in einem eigenen Klon auf `5425da259`, JDK 21, mit dem JUnit-Launcher: 86 Fälle aus
`ObjectPseudonym*Test`, `ObjectPortKernelContractTest` und `ObjectTokenWriteTest`, ohne Änderung grün. Danach fünf
eigene Mutationen; jede macht genau den zuständigen Fall rot, an der fachlichen Prüfung:

| Mutation | Zelle | Roter Fall |
|---|---|---|
| N1 Klartext allein in der Wiederholung und allein für `pin` | WF-12 | „auch bei einer Wiederholung nach Konflikt …“ |
| N5 Die Wiederholung zeigt dem Wächter die Formen des ersten Durchlaufs | WF-12 | derselbe |
| N2 Klartext allein beim führenden Modul und allein für `mail` | WF-13 | „bei der Anlage durch ein fuehrendes Modul …“ |
| N3 Klartext allein bei entfernter Beziehung | WF-14 | „beim Schreiben mit Beziehungen …“ |
| N4 Der Wächter erhält nur die erste von zwei Gleichheitsformen | WF-15 | „der Waechter erhaelt die Gleichheitsformen …“ |

| Befund | Ausgang | Beleg |
|---|---|---|
| V-1 | geschlossen | Wiederholung, führendes Modul und Beziehungen haben je einen Fall mit beiden Verfahren. Der Fall zu Beziehungen prüft Anlage, Entfernen und Hinzufügen und dass dieselbe Änderung die Beziehung nennt |
| V-2 | geschlossen | §7 nennt den Stand der 14 Mutationen und der sechs neuen. Vom Kern des Slice ändert sich nach `66e76e95a` allein ein Kommentar; das bestätigt der Diff |
| V-3 | geschlossen | Der Fall vergleicht mit den gespeicherten Formen unter zwei Schlüsseln; rückführbarer und nicht genannter Wert fehlen darin, wie `SPEC-388` Nr. 1 b) es festlegt |

Die KDocs der vier Fälle sagen, was die Fälle prüfen, und nicht mehr. Plan (Zellen, Satztabelle, DoD) und
`harness/sensors/test.md` stimmen damit überein.

**Grenze:** Die 14 Mutationen liefen auf einer nicht committeten Fassung. Dass sie sich von `341c223b0` allein in
`ObjectComponentTest.kt` unterscheidet, ist eine Angabe des Implementers; git kann sie nicht zeigen. S1 bis S3 und die
eigenen Mutationen auf `66e76e95a` tragen die Zusage auch ohne sie.

**Offen für die Closure:** die E2E-Läufe wie im Bericht, das Nachtragen ihrer Ergebnisse in §7 und die Paarungen der
Welle.

**Nachtrag zu `fd47fb0c9`** (2027-01-01, claude-opus-5-6): Bestanden — der Merge mit slice-825 (`b9a65cf41`) behält bei
den zwei Konflikten in `harness/README.md` und der Matrix beide Seiten, die Matrix nach ihrer Neuerzeugung auf
`fd47fb0c9`, und WF-16 belegt samt KDoc beide Ausgänge: Meldet der Kern eine gescheiterte Lesung des Wächters als
Zulassung, wird der Fall rot, bei jeder Art an `UNAVAILABLE` und allein bei `CONFLICT` an der fehlenden Wiederholung.
