# Slice slice-816: Embedded-Tests in zwei Gruppen ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Die DoD erfasst die Freigabe und den Nachweis für dieses eine Target.

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) mit der Änderung aus
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

**Angenommene Entscheidung:** [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md), §6.

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1, 5, 6 a) und b), 7 · `SPEC-054` · `SPEC-086` · `SPEC-088` ·
`SPEC-089` · `SPEC-121` Nr. 4 · `SPEC-283` Nr. 4 · `SPEC-540` Anm. 9 · `SPEC-076` und `SPEC-082` (Build-Sollform).

**Verantwortlich:** Codex (slice-816)

**Autor:** OpenAI Codex (Planner). **Datum:** 2026-12-30.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Aufruf von `make e2e-embedded` prüft auf einem geeigneten Rechner den vollständigen Bestand in zwei
isolierten Gruppen und weist jeden Fall am selben Stand in einem gemeinsamen Lauf nach.

**Anlass und Messbasis.** Auf `8c6d855eca7d4f68b2701ccfc7def1be6aca660f` dauerte die
[serielle Referenz](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-304.md)
42 min 59 s. Im Versuch vom 30.12.2026 dauerten beide Gruppen zusammen 27 min 11 s. Alle 470 Fälle in 90 Klassen
bestanden in beiden Varianten. Die Filter in zwei Arbeitskopien änderten den Stand. Die Zahlen begründen den
Versuch. Die Abnahme braucht einen neuen Vergleich am selben unveränderten Stand.

**Ausdrücklich NICHT in diesem Slice**

- Fachliche Szenarien und Fristen bleiben gleich, damit die serielle Kontrolle und die Gruppen vergleichbar sind.
- Keycloak bleibt beim bisherigen Ablauf. Der Versuch erfasste allein Embedded ohne die Tags `keycloak` und
  `ganzer-weg`. Eine Freigabe für parallele Targets verschiedener Slices braucht einen eigenen Paarversuch.
- Das Laufzeitziel der Abdeckung und eine feste Ersparnis liegen außerhalb des Auftrags. Eine Messung pro
  Variante unter unterschiedlicher Hintergrundlast erlaubt keine Zusage über kommende Läufe.

## 2. Definition of Done

- [x] **A. Start und Isolation.** Der Runner wählt vor dem Start das belegte Profil, reserviert gemeinsam RAM und
      trennt die Testumgebungen beider Forks bis zum geprüften Abbau. Bei Platz oder Freigabe nur für eine Gruppe
      läuft Embedded vollständig seriell. Die Messung mit Agent bleibt seriell.
- [x] **B. Fallbestand.** Ein `durchstichTest` verteilt alle ausgewählten Klassen des aktuellen Stands einschließlich
      neuer Klassen. Je Gruppe prüft er Methoden, registrierte Fälle und Ergebnisse auf Vollständigkeit
      und Eindeutigkeit.
- [x] **C. Nachweis.** Der gemeinsame Beleg stimmt mit der seriellen Kontrolle überein. Fehler, Abbruch, Zeitablauf
      und unvollständiger Abbau verhindern Erfolg und automatischen Neustart. Die Proben und der Messbericht aus §3
      belegen die Freigabe am geprüften Rechner.

### Pflichtläufe und Abschluss

- [x] `make gates` grün am Übergabestand. `make stempel-check` nennt bei Verifikation keine fehlenden oder ungültigen
      Integrations- oder Generatorstempel. Andernfalls `make integration-test` fahren und erzeugte Stempel einchecken
      (`SPEC-542` Anm. 10 Nr. 5 und 6 a)).
- [x] `make e2e-embedded` und `make keycloak-e2e-embedded` laufen an der Closure nacheinander mit Exit 0 am
      Übernahmestand nach dem letzten Merge von `main` und vor dem Merge nach `main` (`SPEC-542` Anm. 10 Nr. 1,
      6 b) und 7). Jede weitere Änderung außerhalb der Ausnahme erfordert beide Läufe erneut. §7 belegt je Target
      Exit, Commit, Rechnerprofil, Limits, gleichzeitig laufende Targets, Wartezeit ab erster Anfrage und Laufzeit.
- [x] Unabhängiges Review mit Bericht unter `docs/reviews/`, Verifikation der DoD und der Entscheidungen.
- [x] Sensor, Index und Bauanleitung beschreiben Auswahl, Voraussetzungen, Nachweis und Fehlerwege.
- [x] Entscheidung nach §6 angenommen, Closure-Notiz mit Lerneintrag, Register und Risikoausgängen geschrieben.
      Die nächste Welle-Closure prüft Anker, Folge-Slices und Register.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Unterverzeichnis 0241 in `docs/plan/adr/belege/` | neu | A, C. Budget-Runner mit Profilen und Reservierung aus `docs/plan/adr/belege/0239/budget.py`, Start- und Fehlerproben, Vergleich und Messbericht |
| `tools/repo/durchstich.sh` | Änderung | A, C. Eine Laufkennung, Einrichtung und geprüfter Abbau der Umgebungen vor Erfolg |
| `tools/repo/e2e-lauf.sh` | Änderung | C. Embedded prüft die Kopie der Berichte. Bei Überwachung bestätigt der Runner den Erfolg nach der letzten Restprüfung. |
| `tools/repo/durchstich-schema.sh` und `DerivedSchemaProbe.kt` | Änderung | A. Generatorcontainer dem Embedded-Lauf zuordnen und ihren Bedarf in die Reservierung aufnehmen |
| `tools/repo/gradle.sh` | bei Bedarf | A. Daten der Gruppen an den bestehenden Embedded-Task reichen |
| `referenzanwendung/build.gradle.kts` | Änderung | A, B, C. Testauswahl, Forks, Abgleich und gemeinsamer JUnit-Bericht |
| `tools/repo/architecture-referenzanwendung.gradle.kts` und `tools/repo/architecture/beispiele/baum/referenzanwendung/build.gradle.kts` | Änderung | Sollform und Gegenbeispiel B41 synchron halten, allein die Testkante bleibt verschieden |
| `referenzanwendung/src/durchstich/` | neu | A, B. Launcher-Listener mit Registrierung und Hilfen für Gruppenzuordnung, Prozessumgebung und Prüfung der Fälle |
| `EmbeddedResultCheck.kt` und `EmbeddedResultCheckTest.kt` im Quellsatz test der Referenzanwendung | neu | B, C. Abgleich der Ereignisse mit Auswahl und Berichten, eigene Gegenfälle für beide Betriebsarten |
| `ArchivePostgresFixture.kt` und `ReferenzStartarchiv.kt` im Quellsatz durchstich | Änderung | A. Archiv, eigenständige Archivdienste und Verzeichnisse je Fork |
| Weitere Hilfen für die Ausführung unter `referenzanwendung/` | bei Bedarf neu | B, C. Soll vor der Verteilung erheben und mit den Ergebnissen abgleichen |
| `harness/README.md`, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `docs/developer/bauen-und-testen.md` | Änderung | A bis C. Bedienung und Grenzen des Targets |

Der Budget-Runner ruft das bestehende Target auf. Der Make-Aufruf und die Skripte unter `tools/repo/` brauchen
dafür kein Python. Kein neuer Eintrag in der Laufliste, keine feste Klassenliste und kein zweiter Test-Task.
`make architecture-check` und `make architecture-fixtures` prüfen Sollform und Gegenbeispiel. Die Ablage
`stempel/` ändern ausschließlich die zuständigen Läufe.

### Satztabelle und rote Mutationen

Die Zeilen decken die Fitness Functions der Entscheidungen im Kopf ab. E2E meint `make e2e-embedded` unter
dem Runner. Die Proben verändern jeweils nur den genannten Eingang oder Wächter in einer Wegwerfkopie des
committeten Stands. Bei einem erwarteten Fehler zählen die Ursache und der fehlende Erfolg im Laufbeleg.
Der Exit von `make` allein unterscheidet Fehlerklassen des Skripts nicht.

| Satz | Stufe und Beleg | Rote Mutation oder Gegenprobe |
|---|---|---|
| A. Gemeinsames RAM-Budget unter Startsperre | Startprobe mit Host und übergeordneten Kontrollgruppen, Reserve, Steuerung, Build, Diensten, laufenden Reservierungen und verfügbarem RAM | Letzten Platz doppelt vergeben, RAM eines Dienstes auslassen, nur den Host prüfen oder Swap mitzählen |
| A. Vor dem Start zwei Gruppen, eine oder warten | Startprobe und E2E mit protokolliertem Grund, knapp unter und genau auf der Grenze, auch mit zusätzlichem Dienst | Nur eine Gruppe passt oder zweite Freigabe fehlt und es starten zwei. Passt keine, sind Start bei belegtem Budget und fehlende Fehlbedarfsmeldung am zu kleinen freien Rechner rot |
| A. Direkter Einstieg | Direkter Aufruf von `make e2e-embedded` ohne Runner sowie mit abgelaufener, fremder oder fehlender Reservierung | Zwei Gruppen beginnen allein aufgrund einer Umgebungsvariable oder eines alten Freigabebelegs |
| A. Vorrang und Warten | Belegtes Budget, wartender Abschluss, neuer Vorabtest und anschließende Freigabe. Unter der Startsperre erneut messen | Abweisung statt Warten, veralteter Messwert oder der Vorabtest erhält den freien Platz vor dem wartenden Abschluss |
| B. Tatsächliche Parallelität | Beginn und Ende einzelner Testfälle beider Gruppen belegen eine positive zeitliche Überschneidung über die Prozessgrenze | Zwei vorbereitete Umgebungen führen ihre Testfälle nacheinander aus oder nur die Einrichtung überschneidet sich |
| A. CPU-Limits je Scope und Dienst | Startprobe mit Überbuchung einzeln, neben laufender Arbeit und durch zusätzlichen Dienst, Messung wirksamer Grenzen | Allein die Summe sperrt oder ein fehlendes Limit erlaubt Parallelstart |
| A. Isolation und Lebensdauer | E2E mit getrennten Prozessen, Compose-Projekten, PostgreSQL, Archiven, Ports, Netzen, Volumes, temporären Dateien und Ergebnissen | Gemeinsames Volume oder Schreibziel bleibt unentdeckt, verwaister Dienst gibt Reservierung frei, Abbruch entfernt fremden Dienst |
| A. Agent vor Gruppenwahl | `make durchstich-abdeckung` nach `make test`, ein serieller Embedded-Lauf mit einer Messdatei | Trotz Agent zwei Forks, Messdatei fehlt oder enthält keine Klassen |
| B. Soll vor Verteilung | E2E mit Discovery des ungeteilten Targets und denselben Tag-Filtern, neue Klasse ohne Messwert enthalten | Klasse ohne Laufzeit fehlt, ausgeschlossene Methode läuft mit oder Soll stammt nur aus den Gruppen |
| B. Jede Klasse samt Methoden genau einer Gruppe zugeordnet | E2E mit zwei nicht leeren Gruppen, Ausführung je Gruppe gegen Vorgabe | Leere Gruppe, getauschte Gruppe, fehlende Methode trotz vollständiger Klassenliste, doppelte Klasse |
| B. Fallinstanzen einzeln | E2E mit Registrierung zur Laufzeit und Abgleich mit den frischen JUnit-Ergebnissen nach Identität und Häufigkeit | Parameterinstanz fehlt, ist doppelt oder übersprungen, fremdes Ergebnis gleicht die Gesamtzahl aus |
| C. Gleicher Stand und gleiche Ergebnisse | E2E seriell und parallel am selben Commit und Digest, Vergleich aller Fälle, Häufigkeiten und Status | Geänderter Stand, abweichender Status oder fremder Bericht bleibt unerkannt |
| C. Ein Nachweis für `durchstichTest` | `make e2e-report` nach `make spec-abdeckung` und beiden Targets am selben sauberen Stand, eine gemeinsame `runId` für Embedded | Alter Erfolg bleibt stehen, Nachweis fehlt, ist doppelt oder ohne frische JUnit-Ergebnisse lesbar |
| C. Fehler und Abbau | E2E mit Assertion, Gruppenabbruch, Zeitablauf und Abbaufehler jeweils einzeln | Erfolg vor Abbau, automatischer serieller Wiederanlauf, weiterer Abbau nach erstem Fehler unterlassen |
| C. Rechnerfreigabe | Messbericht mit Profil, Limits, Wartezeit, Gesamtlaufzeit einschließlich Aufbau, Prüfung und Abbau, Fallvergleich und Abbruchprobe | Übernahme eines fremden Profils oder einer Messung ohne Abbruchprobe |
| A, C. Überschneidung mit anderem Slice | Nur bei eigener Freigabe des Target-Paars für diese Betriebsarten. Paarversuch mit seriellen Kontrollen und weiterlaufendem Fremdlauf bei Abbruch | Fehlender Paarbeleg erlaubt Überschneidung oder der zweite Lauf bricht mit ab |

Der Messbericht nennt Spitzenverbrauch, CPU-Nutzung und Drosselung je Scope und Dienst, Zeitfehler und
Speicherabbrüche. Wartezeit und Laufzeit stehen getrennt. Messung mit Agent und uninstrumentierte E2E-Läufe
erhalten getrennte Belege. Ein Vorversuch ersetzt keinen Pflichtlauf. Ändert der Diff Start oder Verdrahtung
der Komposition, belegt der Implementer zusätzlich vor dem Review `make e2e-embedded` mit Exit und Commit.

**Benannt statt gebaut.** Der Slice hält den Ausführungs- und Nachweisweg für Embedded. Zustandsbasiertes
Warten in fachlichen Szenarien, fachliche Unterschiede einschließlich fehlender Audit- und Outbox-Wirkungen,
Vergleich der Kompositionen, Vollständigkeit der Anforderungsmatrix und Bausteinnachweise im Release bleiben
Gegenstand der jeweiligen Szenarien und der Abnahme nach `SPEC-088`, `SPEC-089` und `SPEC-307`. Die Gegenproben
dieses Slice betreffen ausgelassene, nicht ausgeführte, fehlgeschlagene und unbelegte Fälle des Embedded-Laufs.
Die Kontrolle der Matrix auf fehlende Szenarien und Zeilen bleibt bei `make e2e-report-selbsttest`.

## 4. Trigger

**Start** (`next` → `in-progress`). `SPEC-542` Anm. 10 Nr. 1 legt die interne
Gruppenausführung fest. Die Freigabe zur Vorabimplementierung und Prüfung ist in §6 dokumentiert.
Ein eigener Lauf mit freiem WIP-Platz übernimmt den Slice.
Das [Planreview mit Nachschau](../../../reviews/2026-12-30-slice-816-plan-review.md) hat keine offenen Befunde.
Der Abgleich der laufenden Zweige und der Pläne in §3 und §4 lässt die Runner-Pfade frei. Die gemeinsamen
Sensor- und Dokumentationsdateien erhalten nur die Änderungen am Embedded-Lauf.

**Abgrenzung mit 572 am 2026-12-31.** In `tools/repo/durchstich-schema.sh` gehören die Grenzen
und die Kennungen der Generator-Container an den beiden Aufrufen von `docker run` zu 816.
Der Zusammenbau der SQL-Anweisungen im Abschnitt mit `BEGIN` liegt bei
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).
Vor der Übernahme sind beide Abschnitte und die Eingänge des lokalen Freigabeprofils abzugleichen.
Nach einer Änderung dieser Eingänge erfordert der Gruppenlauf eine erneute Rechnerprüfung.

**Rückführungen**

- `in-progress` → `next`, wenn zusätzlich der Berichtvertrag oder die Wahl der Targets geändert werden muss und
  damit ein vierter Lieferpunkt entsteht.
- `in-progress` → `open`, wenn eine geänderte Entscheidung der Ausführung die Grundlage entzieht und eine neue
  Festlegung aussteht.

## 5. Closure-Trigger

Die Entscheidung ist angenommen, Review und Verifikation bestätigen den geprüften Übernahmestand. Die Belege
der Pflichtläufe und der Fitness Function liegen vor. Der Planner trägt in §7 den Lerneintrag, die
Registerentscheidung und die Ausgänge aller Risiken ein, bevor er den Plan nach `done/` verschiebt.

## 6. Risiken und offene Punkte

- **Vorabfreigabe.** Am 30.12.2026 um 20:23 Uhr hat der Auftraggeber die vorgezogene Arbeit mit
  „Ja, vorab implementieren und testen“ freigegeben. Am 31.12.2026 hat er
  [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) unverändert angenommen.
  Die Annahme und die Festlegung in der Spezifikation stehen auf `main` in `de9187cc7`.
- **Unvollständige Ausführung.** Eine verlorene Methode oder Parameterinstanz kann bei gleicher Fallzahl
  unbemerkt bleiben. Die Gegenproben in B prüfen Identität und Häufigkeit.
- **Abbruch.** Ein Fehler beim Aufräumen kann weitere Dienste und die Reservierung hinterlassen. Die Proben
  in A und C prüfen beide Umgebungen und die Sperre bei Restbeständen.
- **Laufzeit.** Profilwechsel und konkurrierende Arbeit können das Ergebnis verändern. Der Freigabebeleg in C
  gilt für das gemessene Profil. Bei rein parallelem Zeitfehler oder abweichendem Ergebnis bleibt es bis zum
  erneuten Nachweis gesperrt.

## 7. Closure-Notiz

**31.12.2026 · Übernahmestand.** Nach der Integration von `main` bis `761c08470` liefen beide Pflichtprüfungen
nacheinander auf dem sauberen Commit `31455fdb31bbbae00c62f8e1ba640998ace3697c`. Der
[Lieferstand](../../adr/belege/0241/lieferstand.tsv) nennt die Abweichungen des Messstands `5dde43b9c` von
dieser Basis. Hinzu kamen diese Liste, die Dienstmessungen und der
[Messbericht](../../adr/belege/0241/messbericht.md) zum Lieferstand. Die Eingänge des Rechnerprofils blieben gleich.
Der Abgleich mit slice-572 auf `2cbbde5ff` bestätigt die Trennung aus §4. Beide Generatoraufrufe tragen Grenzen
und Kennungen. Der SQL-Abschnitt mit `BEGIN` bleibt durch slice-816 unverändert.

### Nachweise und Auslöser

Das [Planreview](../../../reviews/2026-12-30-slice-816-plan-review.md) und die
[Nachschau](../../../reviews/2026-12-30-slice-816-review-code-r2.md) zum
[Code-Review](../../../reviews/2026-12-30-slice-816-review-code.md) schließen die Befunde.
[Integration](../../../reviews/2026-12-31-slice-816-review-merge.md) und
[Lieferstand](../../../reviews/2026-12-31-slice-816-review-lieferstand.md) sind unabhängig geprüft.
Auf die [Vorprüfung](../../../reviews/2026-12-30-slice-816-verifikation-vorab.md) und die
[Prüfung mit Agent](../../../reviews/2026-12-31-slice-816-verifikation-agent.md) folgen die
[Verifikation von A bis C](../../../reviews/2026-12-31-slice-816-verifikation-lieferstand.md) und die
[Verifikation der Abschlussläufe](../../../reviews/2026-12-31-slice-816-verifikation-abschluss.md).
Sensorindex, Beschreibungen und Bauanleitung stimmen mit dem Lieferstand überein.
Validation entfällt für diese interne Testinfrastruktur ohne neue Funktion für Endnutzer.

`make -j1 gates stempel-check` endete um 04:14:43 mit Exit 0. Die drei Integrations- und zwei DDL-Stempel
sind gültig. Damit entfällt der zusätzliche Integrationslauf. `make spec-abdeckung` meldete null Befunde.
Der geänderte Durchstich löst beide E2E-Targets nach `SPEC-542` Anm. 10 Nr. 7 aus. Für den Abschluss folgen
nur Markdown-Dateien unter `docs/` nach Nr. 6 b). Keine Rückführung nach §4 greift. Der Berichtvertrag und die
Wahl der Targets bleiben gleich. Die Entscheidung aus §6 gilt.

Nach den Änderungen an `repo.mk` und dem Quellsatz `durchstich` wurde das Profil erneut geprüft.
Die Gruppen mit 225 und 251 Fällen liefen 1.327,45 s mit 639,663 s Überschneidung der Fallintervalle.
Die serielle Kontrolle dauerte 2.155,31 s. Bei gleichem Artefaktdigest stimmen alle 476 Kennungen und
Häufigkeiten überein. Kein Speicherabbruch, gegenseitiger Einfluss oder allein paralleler Zeitfehler ist belegt.
Die Freigabe gilt für dieses Embedded-Profil. Ein Wechsel der Profileingänge verlangt erneute Prüfung.
Eine Paarfreigabe für verschiedene Targets und eine feste Ersparnis lassen sich daraus nicht ableiten.

### Pflichtläufe

Für beide Zeilen gilt der Übernahmestand oben auf `legion7i16` mit 20 logischen CPUs und 33.362.550.784 Bytes RAM.
Nach 2 GiB Reserve bleiben 31.215.067.136 Bytes für Buchungen. Die Wartezeit beginnt mit der ersten Anfrage.

| Target | Wartezeit | Laufzeit | Zeitgrenze | Buchung | Exit | PASS |
|---|---:|---:|---:|---:|---:|---:|
| `make e2e-embedded` | 0,059 s | 2.150,48 s | 5.400 s | 8,25 GiB | 0 | 476 |
| `make keycloak-e2e-embedded` | 0,210 s | 204 s | 3.600 s | 8,75 GiB | 0 | 14 und 1 |

Je Target galten für Gradle 300 % CPU, 4 GiB und kein Swap, für PostgreSQL 200 % und 1 GiB und je Archiv
100 % und 512 MiB. Beide Buchungen enthalten 256 MiB für die Steuerung und 1 GiB für die Schemaerzeugung.

- **Embedded.** Beim Start waren 16,25 GiB gebucht. Weitere 16,25 GiB hätten das Budget überschritten.
  Der Runner wählte vorab den vollständigen seriellen Lauf mit vier Archivplätzen. Für die Generatoren galten
  100 % und 1 GiB. Messungen liegen für alle 220 Kennungen vor. Parallel lief bis 04:53 Uhr
  `make skalierungsmessung` in `open-iam-572-nach`. Die 476 Kennungen aus 467 Methoden in 91 Klassen stimmen
  mit beiden vollständigen Läufen der Rechnerprüfung überein.
- **Keycloak.** Zwei Archivplätze und Keycloak mit 200 % und 1,5 GiB. Grenzen und Messungen sind für den
  Gradle-Scope und die Compose-Dienste belegt. Für den einmaligen Schema-Hilfscontainer sind 1 GiB reserviert.
  Eine eigene Messung oder durchgesetzte Einzelgrenze ist für diesen Generator nicht belegt.

Neben beiden Läufen lief zeitweise `make -k -j1 gates` in `odata-recorder`. Die Protokolle zeigen keinen
gleichzeitigen E2E-Lauf eines anderen Slice. Alle 491 Fälle bestanden ohne Fehler und Auslassungen.

### Zusatzbericht und offene Zuständigkeiten

`make e2e-report` las den gemeinsamen Nachweis und blieb rot (Skript 1, Make 2).
Die [410 Befunde des Erstvergleichs](../../../reviews/2026-12-30-slice-816-befunde-erstvergleich.md) sind in
den [412 Befunden des Abschlusslaufs](../../../reviews/2026-12-31-slice-816-befunde-abschlusslauf.md) enthalten.
Zwei weitere Fälle aus `ProzessfortsetzungDurchstichTest` haben keine Szenariokennung.
Das Gate prüft den Selbsttest. Die Vollständigkeit der Szenariomatrix für die Release-Abnahme bleibt offen.

- [slice-817](../open/slice-817-parametrisierte-methoden-im-e2e-bericht-zuordnen.md) erfasst die sechs
  unerkannten Methoden mit 15 bestandenen Parameterinstanzen.
- [slice-818](../open/slice-818-offene-szenarionachweise-aus-dem-e2e-bericht-traegern-zuordnen.md) erfasst
  beide Listen für den Abgleich nach der Zuordnung der Methoden. Am Abschlussstand fehlen 43 Abdeckungen.
  Dazu kommen 363 verschiedene Meldungen ohne Szenariokennung in 81 Klassen, davon 348 für Embedded,
  14 für Keycloak und eine für den ganzen Weg.

Beide Entwürfe bleiben unbegonnen in `open/`. Das
[Planreview](../../../reviews/2026-12-31-slice-816-folgeplaene-817-818-review.md) und die
[Nachschau](../../../reviews/2026-12-31-slice-816-folgeplaene-817-818-review-r2.md) prüfen die Abgrenzung.

### Risiken aus §6 und Register

- **Vorabfreigabe entfallen.** Die angenommene Entscheidung und die Festlegung stehen in `de9187cc7`.
- **Unvollständige Ausführung entfallen.** Je Kennung liegen Registrierung, Start und Erfolg genau einmal vor.
  Gegenproben prüfen fehlende Instanzen, fremde Methoden und geteilte Klassen.
- **Abbruch entfallen.** Die echte Abbruchprobe räumte beide Umgebungen ohne Erfolgseintrag auf.
  Die Fehlerproben sperren Erfolg und automatischen Neustart auch bei Abbaufehlern und Restbeständen.
- **Laufzeit weiter offen.** Last und Profil beeinflussen die Dauer.
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` belegt zusammen 2.354,48 s ohne Wartezeit.
  Die Schwelle von 20 Minuten ist überschritten. [wave-004-kern](../wave-004-kern.md) trägt die erneute
  Abwägung von T3 nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Lerneintrag.** Die Gegenprobe in `EmbeddedResultCheckTest` führt bei einer geteilten Klasse alle Fälle
auch in derselben XML-Suite. Erst damit kann ein nachgelagerter XML-Vergleich den Ausfall der Klassensperre
nicht mehr verdecken. Die Einzelmutation schlägt auf JDK 21 und 25 an.

Weitere Belege stehen bei `BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`,
`BEO-ALL/kopf-des-plans-hinter-diff-und-dod` und `BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make`.
Die nächste Wellen-Closure prüft Anker, Folgepläne und Register auch für diesen Slice ohne Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl.** Die Testinfrastruktur für Embedded hat eine eigene Konvention (ein
Laufnachweis je Task), einen prüfbaren Bestand (ausgewählte Klassen, Methoden und registrierte Fälle)
und eigene Pfade (`referenzanwendung/src/durchstich/` und Laufskripte). Alle drei Achsen treffen zu.

**Vorgelagert — offene Beobachtungen.** Im [Register](../observations/README.md) für `ALL` betreffen den
Schnitt insbesondere folgende offene Einträge. Die Zahlen folgen aus den Dateien in `evidence/`.

- `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (36×) und
  `BEO-ALL/dod-messung-auf-anderem-weg-erhoben` (4×) tragen das Messrisiko in §6.
- `BEO-ALL/eingangsmenge-eines-werkzeugs-ungeprueft` und `BEO-ALL/soll-menge-groeber-als-ihre-festlegung`
  (je 1×) betreffen das unabhängige Soll in B.
- `BEO-ALL/aufraeumen-endet-beim-ersten-fehler`, `BEO-ALL/messprogramm-endet-nach-einer-ausnahme-nicht` und
  `BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make` (je 1×) betreffen die Fehlerproben in C.

**Modus.** Alle berührten Sub-Areas GF nach den [Konventionen](../../../../harness/conventions.md).
