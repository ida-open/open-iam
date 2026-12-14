# Verifikation: slice-346 — 2026-12-14

**Gegenstand:** Implementer-Stand `6592dc8f2`, Diff ab `1c42bd929`. Geprüft im eigenen Arbeitsbaum des Zweigs
`verify-slice-346`. Die Verifikation bezieht sich auf diesen Stand vor der Zusammenführung an der Closure.

**Prüfgrundlage:** Slice-Plan §1 bis §3 und §5 bis §7, Grenzen aus slice-335, slice-336 und slice-438,
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) und
[LH-FA-14.a](../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle), die unten genannten Festlegungen
und ADRs, `AGENTS.md` §§3, 4 und 6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`.

**Rolle:** Verifier · **Modell:** Codex (GPT-6).

## Laufbelege

- **Abschluss-Gate des Implementers.** `gates-abschluss.log` aus `nacharbeit/nachschau/` und die Dateien
  `gates-passed.head` und `gates-passed.diffsha` gehören zu `6592dc8f2`. Der Kopf stimmt mit `git rev-parse HEAD`
  überein. `tools/harness/working-tree-hash.sh` berechnet im sauberen Prüfbaum denselben Inhaltshash
  (`8862e59642649e4cf204d6327eab10f4a061098d98d07e637964ceaf89771a54`). Das Gate meldet 558 Vertragsfälle
  mit `PASS`, keine Unterschreitung der Abdeckungs-Untergrenzen und gültige Stempel.
- **Unit-Fälle.** Die XML-Ergebnisse aus `test` und `testJdk25` enthalten je 20 Fälle mit jeweils null Fehlern und
  null Auslassungen. Je JDK sind es 12 Engine-Fälle in vier Klassen und acht Testkit-Fälle in zwei Klassen. Die
  vier Hashes der im End-Gate übernommenen Engine- und Testkit-Einheiten stimmen mit den eingecheckten Stempeln
  überein. `matrix-coverage.log` belegt die erneute Ausführung von `blf-testing` auf beiden JDKs nach N-1.
- **Eigenes `make stempel-check`, ohne Docker.** Ich habe die tatsächliche Einheitenliste und die Integrationshüllen
  des Abschlusslaufs aus `build/stempel/` im Prüfbaum verwendet. Mit `make -o` blieben die vorgelagerten Tests und
  Fixture-Sätze beim bereits belegten Lauf. Das Target endete mit Exit 0 und „Selbstprobe und Stempel gueltig“.
  Es meldet keine fehlende oder ungültige Integrationseinheit. Die Stempel von Archiv, PostgreSQL-Persistenz und
  Keycloak sowie der beiden DDL-Einheiten tragen die fünf Hashes aus `nacharbeit/nachschau/integration.log`.
- **Eigenes `make spec-abdeckung`.** Die Regeneration mit der Laufherkunft aus `build/stempel/abdeckung/` und den
  Vertragsbericht-Metadaten lieferte 1.331 Fälle mit Kennung und null Formbefunde. Die erzeugte Matrix ist bytegleich
  zum Commit. Die Fallliste führt den Aktivierungsfall mit `SPEC-402` Nr. 3 und `Unit`, `PASS`.
- **Eigenes `make docs-check-host`** auf dem Prüfbaum mit diesem Bericht endete mit Exit 0. `git diff --check` auf dem
  geprüften Implementer-Diff war ebenfalls grün. Für Unit-Ausführung, Messung und Integration gelten die oben
  bezeichneten Implementer-Läufe. Die Closure belegt die Gate-Läufe auf dem Stand nach der Zusammenführung.

## Nachschau

| Befund | Ergebnis und Beleg |
|---|---|
| F-1 bis F-8 | Die Nachschau `331dfb1d9` bestätigt die Korrekturen am Erstbericht `066f6958b`. Die beiden dort noch offenen Ausprägungen sind N-1 und N-2. |
| N-1 | Geschlossen. `SnapshotForm.derive` leitet Person- und Team-Snapshots aus den Typdeklarationen ab (`SPEC-255` Nr. 2). `newObject` speichert ihre Version nach `SPEC-440` Nr. 2 g). Beide Fortschreibungen der Person-Zeile behalten sie. `persistierter-snapshot.xml` bestätigt den Lauf der daneben abgelegten Kotlin-Probe. Sie vergleicht feste Digests mit den gespeicherten Person- und Team-Zeilen und mit jeder der drei gespeicherten Versionen der Person-Objektfolge. Die regulären Hüllen der Engine bleiben auf ihrem zuvor geprüften kanonischen Snapshot-Stand. |
| N-2 | Geschlossen. Der Aktivierungsfall vergleicht das vollständige `CauseSet` des vorgegebenen Aktivierungsauftrags an jedem daraus erzeugten Objektauftrag. Das ist die in `SPEC-402` Nr. 3 geforderte Weitergabe. Der präzisierte Tag steht in `fall-tag.tsv` und in der unabhängig erzeugten Fallliste. Die Mutation der Urheberweitergabe lässt genau diesen Fall rot werden. |

Der selbst geprüfte Quelldiff `3b42b6425..f38766be2` enthält unter `blf/` genau die in `delta-quellen.txt` genannten
Änderungen an Fixture und Aktivierungstag. Bis `6592dc8f2` sind die Testquellen unverändert. Die neun gezielten
Gegenproben auf `f38766be2` färben ihre zugeordneten Fälle rot, darunter das stumme Objektschreiben, den gespeicherten
Aktivierungscursor, die gepinnte Standversion und die Urheberweitergabe.

## Definition of Done

| DoD-Zeile | Stand und Beleg |
|---|---|
| Ausführung | `RecalculationRunnerClaimTest` beobachtet Fälligkeit, Übernahmegrenze, Lease und den Abschluss ohne Objektänderung. `RecalculationWorkerTest` hält Portbindung, Arbeitsart, Scope, Fadenzahl, positive konfigurierte Wartezeiten in Millisekunden und Fortsetzung nach einem Ausfall. `CalculationEventTest` hält Ursachen und Hüllenfelder, `LifecycleWorkAdmissionTest` gemeinsamen Zustand und Serialisierung. `RuleStandsTenantCacheTest` prüft aktives und referenziertes Laden nach vorgewärmtem Cache eines anderen Mandanten. Die Ränder bei Restmeldung und Sub-Millisekunden-Intervallen stehen als Produktbefunde unten. |
| Aktivierung | `RuleActivationWorkTest` prüft festgeschriebene Aufträge, Materialisierung in Gruppen, gespeicherten Cursor mit neuem Worker und getrennte Paketstände. Abwesende, unpassende oder beim Laden abgewiesene Stände lassen den Aktivierungsauftrag stehen und die Objektauftragsmenge leer. Die Integritätsabweisung hat einen Ladeauditnachweis. |
| Untergrenze | Der Endlauf hält 2.961 von 3.201 Zeilen (92,5 %) und 2.039 von 2.584 Zweigen (78,9 %). `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` führen `blf-engine 90`. Die Spezifikationshistorie trägt die Erhöhung, und `make coverage-check` meldet für das Modul keinen weiteren Anhebungshinweis. |
| Erwartungen | Alle 20 Fälle nennen ihre Festlegung im KDoc. Gegen die Spezifikation gelesen sind etwa der Abschluss ohne Objektversionserhöhung nach `SPEC-004` j), die Gruppen und feste Paket-/Sequenzbindung nach [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 sowie die Kombination aus Ursachenkennung und -version nach Nr. 1. |
| Mutationsproben | §3 und die Protokolle enthalten 84 unterschiedliche Mutationen. Über jede Ergebnisliste einschließlich Katalogstand und Snapshot-Nachschau habe ich Exit 2 und den jeweils genannten Testfehler im Einzelprotokoll abgeglichen. Die Ereignisproben wurden auf `6934dc65c` mit korrigierter Hülle erneuert. Die neun Nachläufe auf `f38766be2` ergänzen die belegte Änderung der Testkit-Fixture. |
| Reiner Test-Slice | `git diff --stat 1c42bd929 6592dc8f2` zeigt 41 Dateien in den geplanten Bereichen. §7 übernimmt den Nachweis für die endgültige Zusammenführung. |
| Tags | Neue Fälle liegen im Quellsatz `test` und tragen `@spec` mit den geprüften Teilzusagen. Matrix und Fallliste sind oben abgeglichen. Die Erneuerung nach der Zusammenführung gehört zur Closure. |
| Gates und Closure-E2E | End-Gate am Implementer-Kopf belegt. Fünf Integrations- und Generatorstempel sind gültig. Für den geprüften Diff greift die E2E-Pflicht nicht. Der Wortlaut der DoD-Zeile braucht die Auslöserbedingung (V-1). |
| Review | Erstbericht und Nachschau liegen in `066f6958b` und `331dfb1d9` vor. Die offenen Korrekturen sind oben verifiziert. |
| Doku-Update | Gate-Index, Sensorbeschreibung und Bauanleitung nennen die geänderte Testbindung. Die einzige Änderung der Spezifikation ist die höhere Abdeckungsuntergrenze samt Historie. |
| Closure-Notiz mit Lerneintrag | §7 wartet am Prüfstand auf Übernahme der Belege, `git diff --stat` und den Lerneintrag durch den Planner. |
| Beobachtungs-Register | Stand und Beleg gehören mit dem Lerneintrag nach §7. |
| Risiken aus §6 | Eine höhere Untergrenze ist eingetreten (90 %). Das Risiko von Abweichungen ist in zwei Fällen eingetreten. Beide erhalten bei der Closure einen benannten Träger. |
| Drei Paarungen | Die Prüfung von Anker, Folge-Slice und Register liegt bei der Wellen-Closure. |

## Plan gegen Diff und Entscheidungen

- §3 ordnet genau die sechs neuen Testklassen und die gemeinsame Testkit-Fixture zu. Dazu kommen Plan,
  Gate-Index, Sensorbeschreibung, Bauanleitung, erzeugte Matrix und Laufstempel sowie die in §3 vorgesehene
  Anhebung von `SPEC-539` und der Coverage-Konfiguration. Der Diff enthält keine Änderungen an Hauptcode, Aufbau
  der Testumgebung, Gradle-Kanten oder Quellsatz `durchstich`.
- Die DoD-Zeilen halten die fachlichen Grenzen aus §1 und §3. Objektaufträge beginnen hier mit bestehender Arbeit,
  Aktivierungsfälle mit festgeschriebenem Auftrag. Die Erzeugung am Katalog und ihr Commit, Prüfung und Freigabe am
  Katalogport, Wechsel eines laufenden Auswertungsstands sowie echter Prozessabbruch mit Wiederzustellung bleiben
  bei ihren dort benannten Trägern. Der Nachhol-Aufruf am Worker belegt die Bindung, während Planung, Nachholen und
  Erstberechnung bei slice-335 und Broker-Eingang, Deduplizierung und Quittung bei slice-336 liegen. Der aus slice-438
  übernommene Cache-Fall verwendet gleiche Standdaten zweier Mandanten und abgewiesene Bytes nur im zweiten Mandanten.
- Der Schnitt folgt [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) Nr. 2 und Nr. 4.
  Die Aktivierungstests setzen nach dem Commit an. Die Runner- und Aktivierungstests nutzen die gebundenen Speicher
  im Test-Task von `blf-testing` nach
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b). Die vier Engine-Testklassen brauchen diese Kante nicht.
- Die Sperrklinke folgt [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
  Nr. 7 und [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1. Maßgeblich sind allein die
  Messdateien aus `make test`. Die Spec-Tags und die erzeugte Matrix folgen
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Die Unit-Stufe und die gültigen Stempel entsprechen
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a) und Nr. 4 a). Von den geschlossenen
  E2E-Auslösern in `SPEC-542` Anm. 10 Nr. 7 berührt der Diff keinen Pfad. Maßgeblich für den Closure-Stand ist
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) (V-1).

## Befunde und Übergabe

**V-1 · DoD-Wortlaut.** §2 sagt E2E-Läufe „parallel zum Review“ zu. `SPEC-542` Anm. 10 Nr. 6 b) bindet sie
an die Auslöser nach Nr. 7 sowie an den Stand nach der letzten Zusammenführung mit `main`. Der Planner zieht die
DoD-Zeile bei der Closure nach. Für `6592dc8f2` ist die E2E-Pflicht mangels Auslöser entfallen.

**Produktbefunde für einen Folge-Slice.** Die Repros aus `nacharbeit/` laufen gegen unveränderten Produktcode.
`runner-grenzfall.log` belegt bei zwei abgeschlossenen Aufträgen und Claim-Größe 2 `more=true` statt `false`
(`SPEC-486` Nr. 1). `worker-grenzfall.log` belegt 2.011 ns Aufrufabstand bei konfigurierten 999.999 ns
(`SPEC-512`). §3 grenzt beide Fälle aus dem grünen Testbestand aus. §7 der Closure trägt die Kennung ihres Folge-Slice.

**Verdikt:** Die Testlieferung auf `6592dc8f2` ist verifiziert. N-1 und N-2 sind geschlossen. Für die Closure bleiben
V-1, der belegte Stand nach der Zusammenführung und die in der DoD aufgeführten Übergabepflichten offen.
