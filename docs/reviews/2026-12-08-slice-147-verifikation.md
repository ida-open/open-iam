# Verifikationsbericht · slice-147 — 2026-12-08

**Review-Art:** Verifikation von DoD und Spec mit Plan-vs.-Code-Abgleich.

**Gegenstand:** `slice-147` auf `d6a8cb647806b8d7b8afc18d7f8115c672719790`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

## Maßstab für den Lieferabgleich

- `slice-147` §§1–4 und §6, `wave-002-ports` §§3–4. Die sechs Modulverträge folgen der Festlegung
  in `slice-226` und der Lieferung in `slice-191`. `slice-243` übergibt den Laufzeit-Verbrauchernachweis.
- Die geschlossene Driven-Menge stammt aus SPEC-279 Nr. 1 und SPEC-299 Nr. 1 b) und 6.
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
  tragen den Umfang. SPEC-299 Nr. 2 und SPEC-388 Nr. 1 f) regeln das Katalogverzeichnis der sechs
  Modulverträge. Berichte und Herkunft folgen SPEC-081 und SPEC-513. Exit-Codes folgen SPEC-121 Nr. 4.
- SPEC-532 und [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)
  regeln den normalisierten Textstand und seine Prüfung. Nach dem ersten Release misst SPEC-079 die ABI
  gegen die letzte freigegebene Version. Der Release-Vergleich samt OWN-ADAPTER-03 und dem intern
  erreichbaren SecretProvider aus OWN-ADAPTER-05 gehört zum W008-Plan.
- SPEC-299 Nr. 2 und 5 sowie [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) und
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) regeln öffentliche
  Testkits, deren Bericht und den externen Nachweis. Die Grenzen des Policy-Nachweises folgen
  `slice-137` §3 und der Zuordnung aus W002. Der Aufruf der entscheidenden Handlung braucht `slice-160`.
  POL-CT-06 einschließlich des Nachzugs im externen JAR-Verbraucher trägt `slice-161`.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und AGENTS.md §§3.8, 4 und 6
  regeln Werkzeuge, Stempel und unabhängige Verifikation. Die drei Durchstiche sind nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) für diesen
  Code-Slice erforderlich.

## Sensoren und ausgewertete Rohbelege

- `make gates` endete auf `d6a8cb64` mit Exit 0. Der Marker `gates-passed.head` nennt die Revision.
  Die Testabschlüsse samt Verbraucher-Assertion belegen je JDK 4.229 BLF- und 1.604 IAM-Tests.
  Alle vier Läufe meldeten 0 Fehler und 0 übersprungene Tests. Der Vertragsbericht von diesem Lauf
  enthält 556 PASS-Fälle, davon 404 im BLF-Testkit und 152 im IAM-Testkit. Die Herkunft nennt für beide
  Komponenten `gelaufen PASS`. `stempel-check` bestätigt die Stempel.
- Der echte Vertragslauf mit `make contract-test` auf `1b8433fa` endete mit Exit 0. Die Rohberichte nennen
  zusammen 556 PASS-Fälle, davon 404 im BLF-Testkit und 152 im IAM-Testkit. Der Abgleich der XML- und JSON-
  Kennungen bestätigt 29 Driven Ports, sechs Modulverträge gemäß ihrer Pflichtfälle und 31 Driving-Kataloge.
- Auf `a18b5810` erhielt die tatsächliche `Runtime.kt` in einer Wegwerfkopie eine neue öffentliche
  Schnittstelle. Das Signaturskript lieferte Exit 1 mit den erwarteten Pluszeilen und der Schreibanweisung.
  Nach der Erzeugung bestand dieselbe Probe mit Exit 0. Auf `b116ad97` dauerten die eingebauten
  Signatur-Selbstproben 0,432 s, der unveränderte Stand war bytegleich, die fehlende Selbstproben-Datei
  führte zu Skript-Exit 2.
- Der Leser auf `d8fd4f6d` wies eine wiederholte SRC-Fixture unter zweiter Adapterkennung mit Exit 2 ab.
  Eine zusätzliche unbekannte Driving-Kennung ergab auf `a18b5810` Exit 0. Auf `07c7c4f4` führt dieselbe
  Gegenprobe zu Exit 2 mit Bezeichnung der fremden Kennung. `make contract-test-probe` bestand 75 Fälle.
- Mit den echten Modulberichten von `1b8433fa` arbeitete der Leser auf `07c7c4f4` ohne Katalogmutation
  mit Exit 0. Jede von 29 einzelnen Entfernungen des Port-Katalogs und seiner Fälle lieferte Exit 2 mit
  genau der Diagnose des fehlenden Ports. Jede von 29 einzelnen Entfernungen der Fälle bei erhaltener
  Registrierung lieferte Exit 2 und die Diagnose des leeren Katalogs.
- Auf `3cf1247a` entfernte eine Änderung der echten Runner-Registrierung `Clock`, registrierte
  `ProcessExecution` doppelt und legte die Modulverträge in `driven` ab. Der reguläre
  `make contract-test` führte die Testmatrix zu `BUILD SUCCESSFUL` und `laufstatus=0`. Das Make-Ziel
  und das direkt aufgerufene Leserskript endeten jeweils mit Exit 2 und den drei einschlägigen Diagnosen.
  Der Katalogleser auf `d6a8cb64` wies genau diese erzeugten Rohberichte erneut mit Exit 2 ab.
- Die gezielte Maven-Matrix bestand in 71 Sekunden unter JDK 21 und 25. Die fünf build- und
  testrelevanten Änderungen am Diagnoseklon auf `2ea59efb` waren bytegleich mit `d6a8cb64`.
  Die vier tatsächlich ausgeführten Kind-Tasks lieferten je ein positives JUnit-Ergebnis ohne Skip.
  Die Consumer-Tests prüften Laufzeitversion und kanonischen `java.home` gegen den ausgewählten
  Launcher aus der gepinnten Pfadliste. Ohne die Weitergabe der Pfade scheiterte der JDK-25-
  Gegenlauf an der Toolchain-Auflösung. Die JAR- und POM-Belege auf `1d43aed0` zeigten sechs
  lokale Maven-Koordinaten und die transitiven Kanten mit intakten Klassenarchiven. Auf dem abschließenden
  Gate-Stand stimmten die sechs POM/JAR-Paare und die XML sowie die Ergebnisdateien der vier Kind-Tasks.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf
  `d6a8cb64` jeweils mit Exit 0. Die XML der drei tatsächlich gefahrenen Tasks belegen in dieser
  Reihenfolge 73, 13 und einen bestandenen Test ohne Fehler und Skip.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Textstand und Driftprüfung | Das Manifest enthält alle 84 Kotlin-Hauptquellen der beiden Port-Module in der festgelegten Reihenfolge und die Deklarationen der sechs Modulverträge. Die Ausgabe beginnt mit `format 1`. Das Signaturziel hängt in `make gates`. Die Selbstproben und die zusätzliche Quellmutation belegen die Ausgänge. |
| Vollständigkeit des Driven-Katalogs | Die 29 Kennungen folgen der Spezifikation, davon 26 in BLF und drei in IAM. Beide Testkit-Berichte und die Summe stimmen in XML und JSON nach Portkennung, Fixture und Adapter überein. Je Eintrag liegt ein ausgeführter Fall vor. Entfernen und Leeren werden je Port mit der richtigen Namensdiagnose abgewiesen. |
| Sechs Modulverträge | Die Kennungen und Fallmengen sind erfüllt. Doppelte und fremde Kennung, falsches Verzeichnis, doppelter und fehlender Pflichtfall sind getrennt als Fehler des Prüfaufbaus belegt. Der echte Runner-Mutant löst die Verzeichnisdiagnose über den regulären Sensorpfad aus. |
| OWN-ADAPTER-01/02/04/06 | Getrennte Maven-Verbraucher bestehen mit den Positivaufbauten und jeweils genau SPV-CT-03, BLR-SC-06, POL-CT-05 und SRC-CT-03 im Gegenlauf. Der BLF-Verbraucher bindet das BLF-Testkit. Der IAM-Verbraucher bindet beide Testkits. Die veröffentlichungsähnliche Auflösung prüft Maven-POMs, JARs, Strict und Offline. POL-CT-06 folgt mit dem echten Autorisierungsschritt in `slice-161`. |
| Anwender- und Sensordokumentation | 29 Driven-Zeilen und 45 Driving-Zeilen mit Art, Modul und Vertragslink gegen den Source-Bestand abgeglichen. Der öffentliche Einstieg für `SecretProvider` und die Auswertung mit `ContractReport.assertPassed()` stehen im Beispiel. Das Signaturziel, das Vertragsgate samt Katalogen und die Verbraucher sind in der Sensor-Tabelle gebunden. |
| Repo-Gates und Durchstiche | Das vollständige Gate ist auf `d6a8cb64` belegt. Die drei Durchstiche von derselben Revision sind mit Ausgängen, ausführenden Tasks und XML belegt. |

Die Regelauswahl je Typ und weitere Grenzen der Laufzeitszenarien stehen in ihren Teil-Vermerken.

## Befunde und Übergabe

Die Nachschauen zu Signatur, Katalog und Verbraucher bestätigen die Korrekturen. Der zusätzliche
Verifier-Fund zur unbekannten Driving-Kennung ist auf `07c7c4f4` behoben und als Gegenprobe belegt.

**Verdikt:** Die fachlichen Lieferpunkte sind bestätigt. Die unabhängige Verifikation meldet keine
weiteren blockierenden Befunde.

Der Planner übernimmt Review- und Verifikationsberichte, Abschlussnotiz, Risikoausgänge und Beobachtungsbelege.
Der Lifecycle-Wechsel und der Nachweis auf `main` folgen auf die Integration. Die Wellen-Closure trägt die drei
Paarungen und den Carveout-Audit.
