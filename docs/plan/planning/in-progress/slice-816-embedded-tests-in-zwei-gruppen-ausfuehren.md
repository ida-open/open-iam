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

- [ ] **A. Start und Isolation.** Der Runner wählt vor dem Start das belegte Profil, reserviert gemeinsam RAM und
      trennt die Testumgebungen beider Forks bis zum geprüften Abbau. Bei Platz oder Freigabe nur für eine Gruppe
      läuft Embedded vollständig seriell. Die Messung mit Agent bleibt seriell.
- [ ] **B. Fallbestand.** Ein `durchstichTest` verteilt alle ausgewählten Klassen des aktuellen Stands einschließlich
      neuer Klassen. Je Gruppe prüft er Methoden, registrierte Fälle und Ergebnisse auf Vollständigkeit
      und Eindeutigkeit.
- [ ] **C. Nachweis.** Der gemeinsame Beleg stimmt mit der seriellen Kontrolle überein. Fehler, Abbruch, Zeitablauf
      und unvollständiger Abbau verhindern Erfolg und automatischen Neustart. Die Proben und der Messbericht aus §3
      belegen die Freigabe am geprüften Rechner.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün am Übergabestand. `make stempel-check` nennt bei Verifikation keine fehlenden oder ungültigen
      Integrations- oder Generatorstempel. Andernfalls `make integration-test` fahren und erzeugte Stempel einchecken
      (`SPEC-542` Anm. 10 Nr. 5 und 6 a)).
- [ ] `make e2e-embedded` und `make keycloak-e2e-embedded` laufen an der Closure nacheinander mit Exit 0 am
      Übernahmestand nach dem letzten Merge von `main` und vor dem Merge nach `main` (`SPEC-542` Anm. 10 Nr. 1,
      6 b) und 7). Jede weitere Änderung außerhalb der Ausnahme erfordert beide Läufe erneut. §7 belegt je Target
      Exit, Commit, Rechnerprofil, Limits, gleichzeitig laufende Targets, Wartezeit ab erster Anfrage und Laufzeit.
- [ ] Unabhängiges Review mit Bericht unter `docs/reviews/`, Verifikation der DoD und der Entscheidungen.
- [ ] Sensor, Index und Bauanleitung beschreiben Auswahl, Voraussetzungen, Nachweis und Fehlerwege.
- [ ] Entscheidung nach §6 angenommen, Closure-Notiz mit Lerneintrag, Register und Risikoausgängen geschrieben.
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
[slice-572](slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).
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

Offen bis zu den Belegen aus §§2 und 3.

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
