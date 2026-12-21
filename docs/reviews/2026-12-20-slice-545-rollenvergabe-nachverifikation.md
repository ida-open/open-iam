# Nachverifikation der regulären Rollenvergabe in slice-545 am 2026-12-20

**Rolle** Verifier in frischem Kontext. **Prüfstand** `f6ce3dbbf..df3f09ed4` auf dem Zweig `slice-545`.
Die Vergleichsassertion stammt aus `f15d1ea48`. Der Folgecommit enthält den Teststempel der Referenzanwendung.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingang** Lieferpunkt 3 und §7 von slice-545, SPEC-401 Nr. 4,
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
die Verifikation vom 2026-12-20 sowie die Laufnachweise unten.

## Plan und persistenter Vergleich

| Gegenstand | Zuordnung im regulären Vorgang |
|---|---|
| Mandant und Person | Jede Variante legt einen eigenen Mandanten an, `prozess-eigenrolle-false` bzw. `prozess-eigenrolle-true`. Die Fixture erzeugt die Quellidentität und zwei Delegaten mit getrennten Objektkennungen. `running("eigenkopie", subject).single()` bestimmt die Elterninstanz über Mandant, Definition und Quellidentität. Der verknüpfte Operator hat die eigene Identität `own`. Die erwartete Empfängerkennung stammt vom ersten bzw. zweiten Delegaten. |
| Auswahl | Der Test prüft die gespeicherte Kopie `subject.x_copy` gegen den erwarteten Delegaten. Nach Abschluss liest `assignedCandidate(parent)` im JSON-Feld `blf_process_instance.results` für `pruefen` den Wert `processBasis.candidate`. Ohne Änderung erwartet er O und den ersten Delegaten, nach Änderung N und den zweiten. |
| Entscheidung | Bei der Vorbereitung von `wirken` übernimmt `ProcessCommandStep.prepare` die Entscheidungskennung des letzten Regelergebnisses des gewählten Kandidaten. Das Paket enthält genau den Regelschritt `pruefen`. Der Prozesskern speichert dessen Ergebnis einschließlich Kennung und Grundlage beim Abschluss. Der Join vergleicht diese `decisionId` im selben Mandanten mit `iam_role_assignment.origin_decision_id`. |
| Rolle und Zustand | Die Fixture legt die Rolle `ROLE` ohne Berechtigungen an. Der Rollenhandler schreibt ihre Kennung, die Empfängerkennung und die Herkunft in die Zuweisung. Die neue Abfrage filtert nach dieser Rolle und liest `identity_id`. Die bestehende Zustandsassertion verlangt im Mandanten genau eine Zuweisung mit diesem Empfänger, `ACTIVE`, leerem Endgrund und Herkunft `RULE`. |
| Audit | Der Handler übergibt die Kennung der erzeugten Zuweisung als Objektkennung an das Ausführungsaudit. Beide Kennungen liegen in diesem Fall als UUID-Text vor. Die neue Abfrage bindet `blf_audit` an Mandant und Korrelation der Elterninstanz sowie an `assignment_id`, Objektart `ROLE_ASSIGNMENT`, Aktion `ROLE_ASSIGNMENT_CHANGE` und Ausgang `EXECUTED`. Die abschließende Einzelzeilenprüfung verlangt genau einen Treffer. |

**Urteil zum Vergleich.** Für beide regulären Empfänger stimmt die neue Assertion mit den geschriebenen Daten
in Prozessinstanz, Zuweisung und Audit überein. Aus dem statischen Vergleich ergibt sich kein Korrekturauftrag.
Die gemeldeten Identitäten in `reported` stammen vom Testteilnehmer. Die persistente Zuordnung trägt die SQL-Abfrage.

## Kompilierung und Ausführung

- Das Gate-Protokoll von `f15d1ea48` führt `:referenzanwendung:compileDurchstichKotlin` aus. Auf `df3f09ed4`
  steht der Task auf `UP-TO-DATE`. Der Gate-Lauf erreicht `BUILD SUCCESSFUL` und meldet gültige Stempel.
  Für die neue Vergleichsassertion liegt damit ein Kompilierungsbeleg vor. Ihre SQL-Ausführung ist offen.
- **F-2 ist auf dem geprüften E2E-Build geschlossen.** Der archivierte Laufnachweis
  `durchstichTest/lauf.tsv` nennt den sauberen Commit `2e1f4b794`, die Run-ID
  `openiam-durchstich-533667-27889` und Exit 0. Die Pakete schreiben auf diesem Commit auf beiden Wegen
  `belegt`. Das JUnit-XML von `ProzessStandwahlPostgresTest` führt den Eigenkopiefall mit 6,914 s und
  den nur in N erreichbaren Schreibschritt mit 2,822 s. Dessen Assertion liest zunächst `belegt` und nach
  dem Rückwechsel `ereignis`. Die Testsuite meldet null Fehler und null übersprungene Fälle. Auf demselben
  Build bestand der reguläre Rollenfall in 3,447 s in seiner damaligen Fassung.
- Die Literalpakete und die beiden F-2-Fälle sind zwischen `2e1f4b794` und `df3f09ed4` unverändert.
  Die E2E-Bestätigung für den neuen Übergabestand bleibt der Closure zugeordnet.

**Reichweite.** F-1 und der Nachweis nach
§3/[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bleiben offen.
Diese Teilprüfung bestätigt die
Zuordnung im regulären Rollenfall und den archivierten Lauf zu F-2.
