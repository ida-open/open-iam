# Verifikation von slice-435 am 2026-12-20

**Prüfstand:** Hauptzweig-Vorgänger `f80f31f2d`. Geprüft wurden die Änderungen an OrderProcessor,
OrderStateMachine, den fünf Testklassen, Matrix, Sensorbeschreibungen, Stempeln, Plan und beiden Reviewberichten.
Rolle Verifier, GPT-6, unabhängiger Kontext.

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

## Lieferpunkte und Entscheidungen

**Zustand und Wiederanlauf.** SPEC-119 Nr. 3 und SPEC-253 Nr. 10 c) bestimmen, ob eine Wirkung im Ziel möglich
ist. Nach bestätigtem Rollback verwendet die Folgetransaktion den letzten gespeicherten Auftrag, dessen Lease und
den Schreibstatus dieses Versuchs. Auf ein Zielschreiben folgt `RECONCILING`, auf den Vorab-Abgleich ohne
Schreiben aus `IN_PROGRESS` folgt `RETRYABLE`. Ein bereits abgleichender Auftrag bleibt bei erneutem Rollback in
`RECONCILING`. Der dauerhafte Fehler führt erst bei der ersten Überschreitung der Lesegrenze zur Quarantäne mit
`RETRIES_EXHAUSTED`. Die Tests prüfen Zähler, Leseaufrufe und die unveränderte Zahl der Zielschreiben.

**Plan und Abgrenzung.** Beide Produktionsdateien und die fünf Testklassen erfüllen die Zustandsmatrix aus §3.
Die vorhandenen Doubles tragen die Fälle. Für die abhängige Referenzanwendung aktualisierte der Lauf ebenfalls die
Stempel. Das Lastenheft und die Spezifikation bleiben auf dem Stand der bereits getroffenen Entscheidung F43.
Erstbericht und Nachschau dokumentieren die Korrekturen am lokalen Konfliktbudget, an der Meldung von
`PERSISTENCE_UNAVAILABLE` und am Testnamen für `ACCOUNT_REPLACED`. Die Vergleichsprüfung mit Lease und Version
sichert weiterhin die Folgepersistenz. Bei unbestätigtem Commit meldet der Port den Ausfall direkt.

## Laufbelege

- Die regulären JUnit-XML-Dateien aus `test` und `testJdk25` enthalten in den fünf Klassen je JDK 74 bestandene
  Fälle. Die Mutation der Zustandswahl ergibt in den JUnit-Berichten der Wegwerfkopie für den Kontoaufbau
  `RETRYABLE` statt `RECONCILING` und für das schon passende Ziel die umgekehrte Abweichung, jeweils auf beiden JDKs.
- Die zweite Wegwerfkopie meldet auf beiden JDKs vier rote Konfliktfälle und den roten Ausfallfall. Die beiden
  Budgetgrenzen zeigen jeweils einen Versuch, erwartet waren fünf und zwei. Der Worker zählte nach Ausfall einen
  bearbeiteten Auftrag, erwartet waren null.
- Der aufgezeichnete Gate-Lauf und der lokale HEAD-Nachweis decken den Stand vor der Nachschau. Bis zum Prüfstand
  kam ausschließlich der Nachschaubericht hinzu. Der Matrixlauf meldete 2826 Fälle mit Kennung und null Befunde.
  Die eingecheckte Matrix entspricht dem Lauf. Die fehlenden fachlichen Zuordnungen sind unten einzeln benannt.
- Der Verifier fuhr `make stempel-check` am Prüfstand. Exit 0, Selbstprobe und Stempel gültig. Keine Integrations- oder
  Generator-Einheit wurde beanstandet.
- Kein Pfad im Slice-Diff gehört zur geschlossenen Liste in SPEC-542 Anm. 10 Nr. 7. Die geänderten Stempel der
  Referenzanwendung liegen unter `stempel/`. An der Slice-Closure ist kein E2E-Lauf fällig.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Beide geänderten Auditfälle prüfen den Wechsel nach RECONCILING. Die erzeugte Fallliste ordnet keinen davon SPEC-253 Nr. 10 c) zu. Auch beim bestätigten UNAVAILABLE-Rollback fehlt SPEC-441 Nr. 2 d) und e) für den eigens geprüften Fehlercode. | Slice-DoD §2, zweiter Lieferpunkt | AuditTest · „erschöpfte Wiederholungen enden“ und „scheitert das Anfügen des Ereignisses von VERIFIED“; FehlerwegeKontoTest · „ein bestätigter Rollback“ | Ja, Assertions und KDoc gegen die Fallliste von `make spec-abdeckung` halten. | Geprüfte Festlegung fehlt am Fall |
| V-2 | LOW | §8 nennt Testkommentare im Quellsatz durchstich als berührte Quellen. Die Änderung liegt im Produktions- und Unit-Testquellsatz der Provisionierung. | Slice-Plan §3 und §8 | Slice-Plan · „Testquellen des Quellsatzes `durchstich`“ | Ja, Pfade im Diff. | Sub-Area-Begründung nennt fremden Prüfgegenstand |

## Verdikt

Der erste Lieferpunkt ist belegt. Der zweite bleibt bis zur Korrektur von V-1 mit neu erzeugter Matrix offen.
Vor dem Übergang nach `done/` stehen der Ausgang zum Risiko aus §6, der Steering-Eintrag, die Fortschreibung
des Beobachtungsregisters und der DoD-Abgleich an. Die Paarungsprüfung gehört an die Wellen-Closure.

**Übergabe:** Implementer zur Nacharbeit der Tags und des Planbefunds. Danach Nachverifikation anhand von Matrix,
Fallliste und Laufnachweisen.
