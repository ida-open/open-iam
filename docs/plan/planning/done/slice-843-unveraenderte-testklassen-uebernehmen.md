# Slice slice-843: Unveränderte Testklassen der Integration übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md) ·
[ADR-0221](../../adr/0221-ausnahme-nennt-den-aufloesenden-slice.md)

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 4 und 6, dazu neu Nr. 12 (Aufzeichnung) und Nr. 13
(Klasseneinträge); `SPEC-540` Anm. 9 Nr. 1 und 3; `SPEC-513` Anm. 6 Nr. 1. Den Text schreibt der Architect mit der ADR
zu Ergebnissen je Testklasse der Integration (§4).

**Verantwortlich:** pt9912, Zweig `slice-843`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Jeder Lauf einer freigegebenen Integrationseinheit zeichnet den Eingang je Testklasse auf, und eine
Testklasse mit unverändertem Eingang und beobachtetem `PASS` läuft nicht erneut.

**Anlass.** Erst das Überspringen spart Zeit. Die Aufzeichnung kostet Zeit und lohnt sich nur zusammen mit ihm; deshalb
hängen beide an derselben Freigabe, und eine Grenze auf die gesamte Zeit misst beides zusammen.

**Auf `main` ausgeschaltet.** Dieser Slice liefert Code und Proben. Die Freigabe misst
[slice-844](../open/slice-844-aufzeichnung-in-jedem-lauf-einschalten.md): Er ändert gemeinsame Dateien,
an denen sie hängt, und eine Messung hier wäre danach ungültig. Dem hat der Nutzer am 2027-01-02 zugestimmt: Die
Integration wird nur einmal gemessen, in `slice-844`. Bis dahin nennt `freigabe.tsv` keine Einheit.

**Ausdrücklich NICHT in diesem Slice**

- Keine Freigabe einer Einheit und keine Messung dafür. Eingebaute Fehler, Laufzeitgrenze, Anteil unbestimmter Eingänge
  und die fünf Mutationen der Verifikation mit echten Läufen gehören zu `slice-844`, weil dort eingeschaltet wird.
- Kein Überspringen je Testklasse an Welle-Closure, Release-Kandidat und Release. Ist das Überspringen je Testklasse
  freigegeben, fährt jede Testklasse, und keine wird übernommen. Ohne Freigabe gelten die Stempel der Einheiten. Der
  volle Lauf sichert ab, was die Auswahl übersehen könnte. Ein Messlauf fährt immer jede Testklasse.
- Kein E2E-Target. Die Übernahme dort baut
  [slice-844](../open/slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) auf der Aufzeichnung aus
  [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md).
- `make test` bleibt, wie es ist; der Unit-Lauf ist je Projekt gestempelt.
- Keine Übernahme von einem anderen Rechner. Die Einträge nennen Umgebung und Werkzeuge dieses Rechners.
- Kein allgemeiner Zweifel als Grund für einen Lauf. Es gilt die geschlossene Liste aus
  [slice-842](../done/slice-842-eingang-je-testklasse-aufzeichnen.md) §3, ergänzt um `WECHSELND` (§3).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [x] **A. Auswahl mit Begründung.** Gilt die Freigabe der Einheit, zeichnet ein Lauf ohne weitere Angabe auf, fährt
      jede Klasse mit geändertem Eingang oder einem Grund der Liste und übernimmt die übrigen. Er nennt je gelaufener
      Klasse die konkrete Ursache, je Ursache Klassenzahl und Laufzeit und je übernommener Klasse den Commit ihres
      `PASS`. Dauerhaft ausgenommene Klassen stehen mit Grund, Ursache und auflösendem Slice in der Liste, und ein
      Gate prüft sie. Ein Fehler der Aufzeichnung wird gemeldet und ändert weder Testergebnis noch Exit; allein ein
      Unterschied ohne Grund endet mit Exit 2 (A4). Den Beleg mit Freigabe liefern hier die Proben.
      **Beleg:** `klassenauswahl-probe.sh` lief am 2027-01-02 von 10:20 bis 11:28 ganz: 269 Läufe, jede Erwartung trifft
      zu, Exit 0. `build-logic/`, `tools/` und `gradle/` waren dabei dateigleich mit `6175986a6`. Die Verifikation
      bestätigt A unter dieser Bedingung.
- [x] **Ausgeschaltet auf `main`.** `freigabe.tsv` nennt keine Einheit. Ohne Freigabe fährt jede Klasse, der Lauf nennt
      den Grund, und die Einheit bekommt nach beobachtetem `PASS` ihren Stempel (`SPEC-542` Anm. 10 Nr. 12 h)).
      **Beleg:** 33 Aufrufe der [Verifikation, Teil 2](../../../reviews/2027-01-02-slice-843-verifikation-r2.md) und
      „Lauf ohne Freigabe“ in §7.
- [x] **Übernahme ohne Änderung.** Ein Freigabelauf am unveränderten Stand übernimmt alle 46 Testklassen der Persistenz
      (46 von 46); §7 nennt Commit und Dauer. **Beleg:** `536ff3748`, 434 s und 29 s, §7 „Freigabemessung“.

**An [slice-844](../open/slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) übergeben**, mit Zustimmung des
Nutzers vom 2027-01-02. Hier sind sie weder Liefer-Punkt noch Bedingung der Closure:

- **B. Sicherheitsnachweis:** Je eingebautem Fehler aus §3 ist belegt, dass keine Testklasse zu Unrecht übersprungen
  wird.
- **C. Messbares Ziel:** höchstens 50 % der Laufzeit der vollen Läufe, mindestens drei Änderungen gefahren; höchstens
  2 % der Klassenzeit für unbestimmte Eingänge. Die Grenzen gelten dort unverändert.
- **Freigabe der Persistenz** mit ihrer Zeile in `freigabe.tsv`, A1 und A14 am echten Lauf mit Freigabe.
- **Fünf Mutationen der Verifikation** mit echten Läufen.

### Pflichtläufe und Abschluss

- [x] `make aufzeichnung-probe` weist ein Muster ab, das allein ein Stück eines üblichen Werts trifft, und zählt ein
      Archiv mit gleichen Eintragsnamen und anderem Inhalt als geändert. Beide Mutationen sind rot. Ohne beides
      bekommt keine Einheit eine Freigabe. **Beleg:** `PASS` in der Verifikation, Teil 2; `N5-woerter` und
      `T-archivinhalt` in `mutationen.tsv` sind rot.
- [x] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung. **Beleg:** Der
      Nachweis deckt den Dateibaum von `3a54a12ad`; danach kamen drei Stempel der Integration, §7 und `mutationen.tsv`
      hinzu. 176 Mutationen, alle rot.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)). **Beleg:** Exit 0 in der
      Verifikation, Teil 2; die Stempel aus `make integration-test` stehen in `d72769dfd`.
- [x] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
      **Beleg:** Exit 0 beider Läufe, §7 „E2E-Läufe an der Closure“.
- [x] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor:
      [Review](../../../reviews/2027-01-02-slice-843-review.md),
      [Nachschau](../../../reviews/2027-01-02-slice-843-review-nachschau.md),
      [Verifikation](../../../reviews/2027-01-02-slice-843-verifikation.md),
      [Teil 2](../../../reviews/2027-01-02-slice-843-verifikation-r2.md). Das Review erfasst `458532dcd`, `dba2b4ecb`
      und `536ff3748` nicht (V-5); zum Ausgang siehe §7.
- [x] Bauanleitung, Sensor-Beschreibungen, die Target-Zeilen in `harness/README.md` und die Rollen-Anweisungen zu den
      Pflichtläufen sind nachgezogen. **Beleg:** Verifikation, Teil 2; V-4 ist behoben (§7).
- [x] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/java/openiam/aufzeichnung/` | update | A: Auswahl und Übernahme aus der Vorschau, dauerhafte Ablage je Rechner, wechselnde Ergebnisse |
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts` | update | A: Aufzeichnung ohne Schalter und Filter der Klassen an `integrationTest` |
| `tools/repo/integration-test.sh`, `tools/repo/stempel.sh` | update | A: Stempel der Einheit aus gelaufenen und übernommenen Klassen; voller Lauf auf Angabe im Aufruf und seine Prüfung in `make stempel-check` |
| `tools/repo/aufzeichnung/ausnahmen.tsv`, `tools/repo/aufzeichnung-probe.sh`, `repo.mk`, `Makefile` | update | A: Gate für die Ausnahmeliste in `make gates`, Proben |
| `tools/repo/d-check-gestempelt.sh` | update | A: auflösender Slice noch offen, auch bei einem reinen Doku-Stand |
| `freigabe.tsv` unter `tools/repo/aufzeichnung/` | create | A: Form der Freigabe je Einheit mit Commit, Messwerten und Prüfsummen; ohne Zeile, die erste schreibt `slice-844` |
| `tools/repo/aufzeichnung-freigabe.sh`, `repo.mk` | create, update | A: Freigabelauf; gemessen wird damit in `slice-844` |
| `build-logic/src/main/kotlin/openiam.integration.gradle.kts`, `tools/repo/gradle.sh`, `ArchiveTestumgebung.kt`, `PersistenzTestumgebung.kt`, `KeycloakTestumgebung.kt` | update | A: Vorgabe der Auswahl vor Docker; den Abbau macht allein das Laufskript |
| `sonde/Sonde.java`, `sonde/Beobachter.java`, `Aufzeichnung.java`, `tools/repo/aufzeichnung-probe.sh` samt Testquellen | update | A: Zuordnung dessen, was JUnit vor einer Testklasse lädt, aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) übernommen und berichtigt |
| `tools/repo/integration-probe.sh`, `tools/repo/stempel-probe.sh`, `tools/repo/lokaler-stempel-probe.sh` | update | A: Eingang des Stempels, voller Lauf, abgewiesene Läufe |
| `docs/developer/bauen-und-testen.md`, `AGENTS.md` §3.8, `harness/README.md`, Sensor-Beschreibungen, `.claude/agents/`, `.claude/commands/` | update | Verhalten, Grenze, Pflichtläufe |

**Schnitt: erst der Kern.** Auswahl, Einträge, Freigabe, Gegenprobe und Gate der Listen entstehen zuerst und ohne
Bezug auf die Integration, damit [slice-844](../open/slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) sie mit
eigenem Regelsatz benutzt. Danach folgt der Anschluss der Integration.

| Datei des Kerns | Aufgabe |
|---|---|
| `Klassenauswahl`, `Auswahl`, `Anlass` in `openiam.aufzeichnung` | Einstieg; Entscheidung je Testklasse; Gründe samt `WECHSELND` |
| `Eingang`, `Gegenwart`, `Vorgabe`, `Geheimnis` | gespeicherter Eingang, sein Vergleich mit dem Stand, Werte der Test-JVM vor dem Start; was je Lauf wechselt, ersetzt `sonde/Wechselnd` aus `slice-842` |
| `Reihenfolge` | Vergleich zweier Läufe gleicher und eines umgekehrter Reihenfolge |
| `Eintrag`, `Eintraege`, `Ergebnisse`, `Bestand` | Ablage mit Sperre und Prüfsumme; Fälle aus den JUnit-Berichten; Testklassen, wie JUnit sie findet |
| `Regelsatz`, `Freigabe` | Regeln je Gruppe von Zielen; Freigabezeile und ihre Belege |
| `openiam.klassenauswahl.gradle.kts` | Vorgabe schreiben, übernommene Klassen am Test-Task auslassen |
| `tools/repo/klassenauswahl.sh`, `tools/repo/klassenauswahl-probe.sh` | Schnittstelle für Laufskripte; Proben |
| `tools/repo/aufzeichnung/listen-pruefen.sh`, `integration.regelsatz`, `wechselnd-integration.tsv`, `freigabe.tsv` | Gate `make klassenauswahl-listen` und seine Listen |

**Abweichung durch den Sofortbau.** Die eingebauten Fehler zu B1 und B2 kamen erst nach dem Kern in diesen Plan, obwohl
die ADR sie vor dem Bau verlangt. Bis `slice-844` sie gemessen hat, nennt `freigabe.tsv` keine Einheit, und jede
Testklasse fährt.

**Eingebaute Fehler der Persistenz** zu B1 und B2; Pfad, Text und Ersatz stehen in
`tools/repo/aufzeichnung/fehler-blf-persistence-postgresql.tsv`.
Gefahren werden sie in `slice-844`; einer ohne rote Klasse wird dort ersetzt.

| Name | Kennung | Datei und Zeile | Fehler |
|---|---|---|---|
| `spaltentyp` | `SCHEMA` | `SnapshotSchemaTables.kt`, Zeile 139 | B1: Spalte `version` abgeleiteter Tabellen als `text`; DDL neu abgeleitet |
| `methode-ausgefuehrt` | `METHODE` | `PostgresTimestamp.kt`, Zeile 12 | Nanosekundenrest immer 0 |
| `methode-abweisung` | `METHODE` | `PostgresCatalogDigest.kt`, Zeile 18 | Abweisung am Anfang der Methode |
| `methode-konstante` | `METHODE` | `PostgresOutboxStore.kt`, Zeile 17 | Nanosekunden je Mikrosekunde 10 statt 1000 |
| `methode-einmalige-hilfe` | `METHODE` | `PostgresUnitOfWork.kt`, Zeile 294 | Je Klasse einmal berechnete Liste nennt allein `Wrapper` |
| `aufbau-ueberschreiber` | `AUFBAU` | `Audit.kt`, Zeile 9 | Neue Überschreiber `equals` und `hashCode` |
| `aufbau-testmethode` | `AUFBAU` | `DezimallistenIntegrationTest.kt`, Zeile 38 | Neue Testmethode, die JUnit über Reflexion findet |
| `ressource-altform` | `RESSOURCE` | `audit-writer-legacy.sql`, Zeile 1 | Andere Tabelle in der Altform |
| `ressource-diensteintrag` | `RESSOURCE` | `java.sql.Driver`, neue Datei | Diensteintrag `java.sql.Driver` mit fehlender Klasse |
| `einrichtung-vorlage` | `EINRICHTUNG` | `PersistenzTestumgebung.kt`, Zeile 26 | Dienst angelegt, nicht gestartet |
| `bibliothek-treiber` | `BIBLIOTHEK` | `build.gradle.kts`, Zeile 10 | JDBC-Treiber fehlt im Klassenpfad |
| `dienst-nur-lesen` | `DIENST` | `compose.yaml`, Zeile 6 | Datenbank nimmt nur lesende Transaktionen an |
| `jvm-prozessstart` | `JVM` | `build.gradle.kts`, Zeile 19 | Argument der Test-JVM lässt keinen Prozess starten |
| `umgebung-docker` | `UMGEBUNG` | `build.gradle.kts`, Zeile 19 | `DOCKER_HOST` zeigt ins Leere |

**Nachgezogen im Kern: schwankende Läufe.** `RuleActivationProcessTest` erreicht je Lauf andere Methoden. Ein Eintrag
führt deshalb auch, was allein ein früherer gespeicherter bestandener Lauf der Testklasse benutzte. Der übrige Eingang
muss dafür nicht gleich sein: Sonst entfiele die Angabe bei jeder Änderung, und gerade dann wird sie gebraucht. Die
Angabe endet mit dem Eintrag, der sie beobachtet hat. Eine noch nie erreichte Methode deckt das nicht ab.

**Nachgezogen im Kern: Einträge mehrerer Zweige.** Der passende Eintrag kennt nicht, was ein späterer Lauf eines anderen
Zweigs erreichte. Der Vergleich mit dessen Werten wäre falsch, weil sie den anderen Zweig zeigen. Jeder Eintrag nennt
deshalb den übersetzten Stand seines Laufs, und die Methode des anderen Eintrags zählt, wenn sie sich seit diesem Stand
geändert hat.

**Nachgezogen im Kern: Vergleich der Reihenfolgen.** Ein einzelner umgekehrter Lauf trennt Schwankung und einmalige
Arbeit nicht. Der Freigabelauf fährt deshalb zweimal dieselbe und einmal die umgekehrte Reihenfolge. Eine Methode, die
mit der Reihenfolge die Testklasse wechselt, verhindert die Freigabe, bis sie in der Liste einmaliger Arbeit steht.

**Nachgezogen im Kern: Dateien, die kein Stand nennt.** Die Sonde nennt ihre Art: Bei `Datei` und `Programm` zählt der
Inhalt, bei einem Verzeichnis zählen die Namen, bei `Archiv` die Einträge ohne Zeiten, bei `Klassenpfad` einer weiteren
JVM ebenso ohne die Klassen der Projekte. Der Kern hält den gelesenen Inhalt gegen den nach dem Lauf; weicht er ab,
fährt die Testklasse im nächsten Lauf mit `UNGUELTIG`. Erwartung je Zelle (Probe, Abschnitt „Datei ausserhalb“):

| Zelle | Gleich: keine weitere Klasse fährt | Geändert |
|---|---|---|
| Datei | gleicher Inhalt | die lesende, `RESSOURCE` |
| Datei, nach dem Lesen geschrieben | – | die lesende, `UNGUELTIG` |
| Verzeichnis | anderer Inhalt einer Datei darin | neuer Name: die lesende, `RESSOURCE` |
| Archiv eines eigenen Klassenladers | andere Zeit eines Eintrags | anderer Inhalt: jede, `RESSOURCE` |
| Klassenpfad einer weiteren JVM | andere Zeit, neue Klasse der Projekte | anderer Inhalt: die startende, `RESSOURCE` |
| Datei aus einmaliger Arbeit, die eine andere Testklasse durch den offenen Strom füllt oder durch ein Programm an Ort und Stelle überschreibt | ohne deren Schreiben: keine weitere | die lesende, `UNGUELTIG` |
| Antwort auf eine Frage nach Art, Größe oder wirklichem Ort | gleiche Antwort bei anderem Inhalt | die fragende, `RESSOURCE` |

**Nachgezogen: Programme und einmalige Dateien.** Eine Liste der Programme mit ihrer Wirkung hinge an der Pflege und
sagte nicht, welche Datei ein `docker`- oder `sh`-Aufruf wirklich schreibt. Die Sonde prüft deshalb jede Datei, die
allein einmalige Arbeit schrieb, vor und nach dieser Arbeit und beim Wechsel der Testklasse. Ist sie ohne gesehenes
Schreiben anders, zählt ihr Inhalt für jede lesende Testklasse; ebenso, wenn zugleich mit dem gesehenen Schreiben ein
Programm startete. Legte eine weitere JVM die Datei an, genügt jeder spätere Programmstart. Rote Mutationen: keine
Prüfung nach einmaliger Arbeit, keine beim Wechsel der Testklasse, Programmstart nicht vermerkt, Datei der weiteren JVM
übergangen. Bestand: In der Integration starten allein die Testumgebungen
Programme; die E2E-Klassen starten `docker` und `java`, beides zählt nach derselben Regel.

**Entschieden: `PersistenzVertragsfaelleTest` bleibt am ganzen Archiv `blf-testing.jar`.** Der
[Messbericht](../../adr/belege/0070/messbericht-eingang-je-testklasse.md) weist ihr über ein Zehntel der Laufzeit allein
unter `RESSOURCE` zu, bei vier Slices 25,7 %. Der Vorschlag, die Ressource als Datenstrom zu lesen, ändert daran
nichts: `ClassLoader.getResourceAsStream` des gepinnten JDK öffnet dieselbe Adresse wie `getResource(…).readText()`.
Die Sonde müsste das Lesen eines benannten Eintrags vom Auflisten des Archivs unterscheiden; irrt sie darin, fällt
ein Eingang still weg. Die Testklasse fährt so höchstens zu oft, und der Anteil liegt unter der Grenze von 50 %.

**Entschieden: offener Strom einer anderen Testklasse bleibt eine Grenze.** In der Integration schreiben Testklassen
allein den Bericht der Vertragsfälle, und keine liest ihn; alles Übrige schreiben die Testumgebungen. Für die E2E
entscheidet [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) vor der ersten Übernahme.

**Nachgezogen nach dem [Code-Review](../../../reviews/2027-01-02-slice-843-review.md).** Erwartung je Zelle:

| Befund | Zelle | Erwartung | Rote Mutation |
|---|---|---|---|
| F-1 | Roter Lauf ohne Freigabe, abgeschaltet, voll, mit ausgefallenem Dienst, Messlauf der Abdeckung, Probelauf | Danach fährt die rote Testklasse wieder; der nächste Lauf ist rot | Je Weg das Verwerfen entfernt |
| F-1 | Abbruch durch Signal oder Fehler vor dem Urteil | Exit 130, 143 oder der des Fehlers; kein Eintrag des Ziels bleibt | Falle entfernt |
| F-2 | `stempel.sh` mit Freigabelauf, vollem Lauf, unbekanntem Modus, eigener Ablage, Messlauf der Abdeckung | Exit 2, kein Stempel | Je Zelle ihre Abweisung entfernt |
| F-3 | Regeln, Name und Ziel der Zeitzone, Betriebssystem, Architektur je geändert | jede Testklasse, `JVM` | Angabe nicht in der Vorgabe |
| F-3 | Unbekannte Art, JVM-Angabe, Argument, Regel einer Variable, Zeile | `UNGUELTIG`, die Angabe genannt | Unbekanntes verworfen |
| F-4 | Regelsatz, jede seiner Listen, `klassenauswahl.sh`, Auswertung, Plugin je geändert | Freigabe gilt nicht; jede Testklasse fährt | Datei fehlt in der Aufzählung |
| F-4 | Aufzählung ohne eine Liste des Regelsatzes; Liste fehlt | Exit 2 mit der Liste | Menge nicht verglichen |
| F-5 | Liste oder Regelsatz im Arbeitsbaum während des Freigabelaufs geändert | Die Zeile nennt die Prüfsummen des Klons | Aus dem Arbeitsbaum gelesen |
| F-6 | Regelsatz, Liste, Skript oder Auswertung nach dem Stempel geändert | Die Einheit fährt | Datei fehlt im Eingang des Stempels |
| F-7 | Fremder Wert von `OPENIAM_KLASSENAUSWAHL` beim Lauf ohne Auswahl | Gradle bekommt ihn nicht | Wert bleibt stehen |
| V-1 | Reihenfolge von Feldern, Schnittstellen, Record-Komponenten, inneren und erlaubten Klassen, Ausnahmen, Annotationen an Klasse, Feld, Methode, Parameter, Komponente und Typ getauscht | fährt, `AUFBAU` ([SPEC-542](../../../../spec/specification.md) Anm. 10 Nr. 13 b)) | Reihenfolge nicht aufgenommen |
| V-1 | Annotation an einer Record-Komponente entfernt; Parametername; Quelldatei umbenannt; Typargument eines Felds | fährt, `AUFBAU` | Je Angabe ihr Besucher entfernt |
| V-1 | Zwei Werte einer Annotation gegen einen gleich aussehenden; Surrogat ohne Partner als Konstante und im Rumpf | fährt, `AUFBAU`, im Rumpf `METHODE` | Länge oder Nummer des Zeichens entfernt |
| V-1 | Typ unverändert; allein Zeilennummern verschoben | keine Testklasse fährt | — |
| VL-1 | A hinterlässt Daten, B rot, Lauf mit `aus` und mit `voll`, am Kern und am Target der Integration | Danach fahren A und B, B bleibt rot; was nach B lief, ist übernommen (beim Target mit `aus` fährt alles) | Vorgängerinnen nicht festgehalten, je Weg |
| VL-2 | B ohne Ergebnis; B rot bei ausgefallenem Dienst | Danach fährt jede Testklasse des Laufs wieder | Verwerfen entfernt, je Ursache |

**Nachgezogen nach der Nachschau.** Erwartung je Zelle:

| Zelle | Erwartung | Rote Mutation |
|---|---|---|
| `SIGKILL` während der Testklassen, mit und ohne Auswahl, mit Fehler | Der nächste Lauf fährt sie und ist rot, der Grund nennt den Abbruch | Vermerk nicht geschrieben; nicht gelesen |
| `SIGKILL` ohne Fehler | Der nächste Lauf fährt sie, der übernächste nicht | Vermerk bleibt nach dem Lesen |
| Geordnetes Ende, auch nach `SIGTERM` | Kein Vermerk bleibt | Vermerk nicht gelöscht |
| Nachlauf | Auch dessen Testklassen sind vorgemerkt | Zweites Vormerken entfernt |
| Vermerk eines laufenden Prozesses; eines früheren Rechnerstarts, anderer Startzeit, nicht lesbar, leer | Der erste wirkt nicht, jeder andere wie ein Abbruch | Prüfung des Prozesses entfernt |
| Vermerk nicht schreibbar | Exit 2 vor dem ersten Testprozess | Fehler nicht beachtet |
| N-1: Laufskript oder Build-Skript der Integration nach der Freigabe geändert | Freigabe gilt nicht; jede Testklasse fährt | Datei fehlt in der Aufzählung |
| Temporärer Ordner der Testprozesse mit Auswahl | Je Aufruf von Gradle neu, leer und im Arbeitsverzeichnis | Eigenschaft nicht gesetzt |
| Fremde Erweiterung lädt über die Hilfsklassen von JUnit, im Konstruktor und in `beforeAll`, beide Reihenfolgen | Die geladene Klasse zählt zu jeder Testklasse | Fremder Rahmen auf dem Stapel nicht beachtet |
| JUnit lädt selbst, gestartet vom Testprozess von Gradle oder vom Starter der Probe | Die Klasse zählt allein zur nächsten Testklasse | Starter nicht benannt |
| Gefahrene Testklasse ohne Ergebnis: mit `voll`, mit Auswahl, als Ausnahme, die danach entfällt | Sie verliert ihr bestandenes Ergebnis und fährt wieder | Verwerfen ohne Ergebnis entfernt |
| Testprozess endet rot, keine Testklasse ist rot: `voll`, Auswahl, Ausnahme | Alle gefahrenen Testklassen fahren wieder | Abfrage im Laufskript entfernt |
| Testprozess endet rot, eine Testklasse ist rot; mit `voll` bei geändertem Eingang | Allein sie fährt wieder | Jedes rote Ende verwirft alle; rote Testklassen nicht genannt |
| Wechselnde Testklasse, danach ein roter Lauf ohne Auswahl oder ohne rote Testklasse | Sie fährt weiter in jedem Lauf | Verwerfen löscht jeden Eintrag |

**Übernommen aus der Verifikation von slice-842.** Erwartung je Zelle:

| Zelle | Erwartung | Rote Mutation |
|---|---|---|
| Ein Programm oder eine weitere JVM überschreibt eine Datei aus einmaliger Arbeit an Ort und Stelle, auch zugleich mit einer Testklasse | die lesende, `UNGUELTIG` | Programmstart oder weitere JVM zählt nicht |
| Ein offener Strom überschreibt sie vor oder nach dem Lesen | die lesende, `UNGUELTIG` | Prüfung beim Wechsel der Testklasse oder danach entfernt |
| Zugleich legt eine andere Testklasse einen Verweis auf die Datei an | die lesende, `UNGUELTIG` | keine: Ohne die Ausnahme für Verweise bleibt der Fall grün, denn das Anlegen zählt schon als fremdes Schreiben |
| Die lesende Testklasse schreibt selbst über einen zweiten Namen | keine `UNGUELTIG`, ihr Code zählt | Allein der eigene Name zählt (`B12 Wege selbst`) |
| Muster trifft allein ein Stück eines üblichen Werts („ech“ in „rechner“) | Der Testprozess endet vor dem ersten Test | Das Muster muss den ganzen Wert treffen |
| Archiv mit gleichen Eintragsnamen und anderem Inhalt | `BIBLIOTHEK` und `RESSOURCE`, das Archiv genannt | Allein die Namen zählen |

**Nachgezogen im Kern: Methoden, die allein nach Vorgängerinnen laufen.** In den E2E führt eine Testklasse eine Methode
aus, wenn frühere Testklassen Daten hinterließen, und allein nicht. Erwartung je Zelle:

| Zelle | Erwartung | Rote Mutation |
|---|---|---|
| Neun Läufe mit Auswahl nach einem mit allen | Der Eintrag des Laufs mit allen bleibt; eine Änderung der Methode lässt die Testklasse fahren | Er fällt wie jeder andere weg; jeder Lauf gilt als einer mit allen |
| Ein Lauf mit Auswahl und gleichem Eingang ersetzt ihn | Der neue gilt weiter als Eintrag eines Laufs mit allen | Kennzeichen geht beim Ersetzen verloren |
| Vergleich der Reihenfolge, Lauf ohne Vorgängerin da | Fehlt die Methode dort, ist die Abweichung erklärt und genannt; lief sie dort, ist sie ungeklärt | Jede Abweichung gilt als erklärt |
| Die Methode wandert zu einer anderen Testklasse | Ungeklärt, auch mit einem Lauf ohne Vorgängerin | Wandern wird nicht geprüft |
| Freigabelauf | Je genannter Testklasse ein Lauf mit ihr an erster Stelle, danach zweiter Vergleich | Andere Folge |

**Nachgezogen im Kern: Laufverzeichnis und erzeugte Dateien.** Ohne diese Zellen führe jede E2E-Testklasse immer, weil
sie Dateien aus dem Verzeichnis des Laufs liest. Was das Laufskript vor der Auswahl dort ablegt, zählt mit seinem
Inhalt, wechselnde Teile nach der Liste. Was erst ein gestartetes Programm schreibt, steht in der Liste erzeugter
Dateien.

| Zelle | Erwartung | Rote Mutation |
|---|---|---|
| Anderer Ordner und Anschluss, gleicher Inhalt, eine oder zwei Gruppen | keine weitere Klasse fährt | Orte oder Regeln für den Inhalt nicht angewandt |
| Anderer Inhalt | die lesende, `RESSOURCE` | wie A2 |
| Inhalt je Gruppe verschieden | die lesende, `UNGUELTIG` | Eine Gruppe entscheidet |
| Ungültige Zeile in `orte` | Exit 2 | Form nicht geprüft |
| Erzeugte Datei ohne Liste | die lesende, `UNGUELTIG` | – |
| Gelistet, Image mit Digest, Aufruf und Quelle aufgezeichnet | keine weitere; anderes Image: jede, `DIENST` | Liste nicht gelesen |
| Gelistet, Image, Digest, Aufruf oder Quelle fehlt in der Aufzeichnung | die lesende, `UNGUELTIG`, der fehlende Eingang genannt | Eingänge nicht geprüft |
| Eine Testklasse lässt erzeugen, eine andere liest; Aufruf und Quelle allein bei der ersten | die lesende, `UNGUELTIG`, der fehlende Eingang genannt | Die Zeile genügt ohne Blick in ihren Eingang |
| Gate: Feld, Grund, Ersatz im Pfad, Digest, Dienst, Methode, Ressource, doppelte Zeile | Exit 2 mit Zeile | je Regel ihre Prüfung entfernt |

**Nachgezogen im Kern: Dienste, Listen und Gruppen der E2E.** Erwartung je Zelle:

| Zelle | Erwartung | Rote Mutation |
|---|---|---|
| Zweite Compose-Datei, von ihr eingebundene Datei, startendes Skript je geändert | jede Klasse, `DIENST` | Allein die erste Datei zählt |
| Die Aufzeichnung nennt eine solche Datei, die Auswahl nicht | Exit 2 mit der Datei | Menge nicht verglichen |
| Zwei Listen einmaliger Arbeit, Liste erzeugter Dateien: je eine geändert | Die Freigabe gilt nicht mehr | Allein die erste Liste zählt; Liste nicht verglichen |
| Anderer Anschluss in Variable und Systemeigenschaft; andere Datenbank | keine weitere; jede | Regel nicht unter dem Namen der Eigenschaft gesucht |
| Zwei Testprozesse eines Tasks, rote Klasse in einer Gruppe | Es fahren allein ihre Vorgängerinnen derselben Gruppe | Folge des Tasks statt der Ereignisse |
| Ereignisse ohne Folge oder mit unbekannter Testklasse | Exit 2 | Fehler übergangen |

**Nachgezogen im Kern: gemeinsamer Eingang bei Teilauswahl.** Variablen, Archive und Aufrufe der Einrichtung zählen für
jede Testklasse, auch wenn eine weitere JVM sie benutzt. Fährt die Testklasse nicht mit, die diese JVM startet, fehlt
ihr Anteil in der Aufzeichnung. Übernommene behalten ihren Eintrag; ein neuer führt die Angaben früherer bestandener
Läufe fort. Ein fehlender Aufruf der Einrichtung ist deshalb keine Ursache, ein neuer oder geänderter ist eine.

**Nachgezogen im Kern: Zeitgrenze je Regelsatz.** `grenze-zeit` ist eine Zahl oder `keine`. Für die Integration bleibt
sie 50.

**Nachgezogen nach dem dritten Freigabelauf: Aufruf von Gradle und Abbruch der Messung.** Pfade, die erst der Lauf
vergibt, stehen mit festem Namen im gemeinsamen Eingang (Anm. 10 Nr. 13 c)); ohne Übernahme belegt ein roter Lauf mit
Auswahl nichts (Nr. 13 a)).

| Zelle | Erwartung | Rote Mutation |
|---|---|---|
| Laufskript mit echter Werteliste, neuer temporärer Ordner je Aufruf | keine Testklasse fährt | Zeile `java.io.tmpdir` der Liste entfernt |
| Derselbe Ordner unter anderem `TMPDIR` | wie ohne Wechsel | Muster ohne den Pfad davor |
| Testprozess mit dem Speicher, den der Task nennt | keine Testklasse fährt | `maxHeapSize` am Task entfernt |
| Freigabelauf: ohne Änderung fährt eine nicht ausgenommene Testklasse | Exit 2 vor dem ersten Fehler, Testklasse genannt | Prüfung entfernt |
| Ohne Änderung fährt allein eine ausgenommene | Exit 0 | Ausnahmen nicht gelesen |
| Der Bericht nennt keine Testklasse | Exit 2 | Prüfung auf eine Übernahme entfernt |
| Mit Fehler nichts übernommen, eine Testklasse ohne dessen Kennung | Exit 2, Testklasse genannt | Prüfung entfernt |
| Mit Fehler nichts übernommen, jede nennt dessen Kennung | Exit 0 | Kennung nicht gelesen |

**Anschluss der Integration.** `integration-test.sh` entscheidet vor Docker, welche Testklassen fahren, und startet die
Testumgebung nicht, wenn keine fährt. Es prüft nach den Tests und vor dem Abbau jeden Dienst der Compose-Datei; ein
Ausfall oder eine gescheiterte Einrichtung ergibt weder Eintrag noch Vermerk. Den Abbau macht allein das Skript, damit
sein Fehler bekannt ist. Die Klasse der Vertragsfälle legt ihren Bericht als Beigabe in den Eintrag. `stempel.sh` nimmt
Auswahl, Regelsatz, Listen und Auswertung in den Eingang der Einheit auf und fährt auf `VOLLER_LAUF=welle-closure`,
`release-kandidat` oder `release` ohne Stempel, Einträge und Aufzeichnung.

**Nachgezogen im Kern: Vorgängerinnen.** Nach einem roten Lauf fahren die Testklassen mit, die in derselben Gruppe vor
der roten liefen, bis sie einmal nach ihnen bestanden hat. Der Regelsatz schaltet das je Gruppe von Zielen ein. Für die
Integration steht er auf `ja`; die geschlossene Liste kennt den Grund `VORGAENGER`. Möglich ist der Fall dort: In der
Persistenz bekommt jeder Testfall eine frische Datenbank, aber `PostgresPseudonymVaultIntegrationTest`,
`PostgresSchemaIntegrationTest` und `PersistenzVertragsfaelleTest` legen Rollen an, die für den ganzen Datenbankserver
gelten. Archiv und Keycloak haben je eine Testklasse.

**Vorarbeiten während `slice-842`.** Sie ändern keine Datei, die `slice-842` ändert, und verkürzen den Weg danach:

| Vorarbeit | Wer | Ergebnis |
|---|---|---|
| ADR und Text der Spezifikation entwerfen, gegenlesen, dem Nutzer mit E-1 bis E-4 vorlegen | Architect | Annahme vor Ende von `slice-842` |
| Die Fehler aus B1 und B2 in Wegwerfkopien einbauen und je voll fahren | Planner mit eigenem Lauf | Liste mit Datei, Zeile und roten Klassen in diesem Plan; ein Fehler ohne rote Klasse wird ersetzt |
| Gate der Ausnahmeliste als Entwurf mit den Beispielen aus A9 und A10 | Implementer, nach der Baufreigabe, auf eigenem Zweig | Skript und Proben, die erst mit diesem Slice nach `main` gehen |
| Zellen zu jedem geänderten Satz der Spezifikation und jeder Zeile der Fitness Function | Planner | Satztabelle vollständig |
| Nachschau zu H-1 bis H-3 des [Reviews zum Neuschnitt](../../../reviews/2027-01-01-slice-842-bis-845-neuschnitt-review.md) | Reviewer | kein offener blockierender Befund |

Auf `slice-842` warten allein Auswahl, Ablage und Übernahme, weil sie auf dessen Format und Vorschau bauen, und die
Messung zu C.

**Freigabe der Einheit.** Übernommen und aufgezeichnet wird in einer Einheit erst mit Freigabe. Sie verlangt den vollen
Lauf in umgekehrter Reihenfolge aus `slice-842`, die eingebauten Fehler aus B1 und B2 und beide Grenzen aus C. Ändert
sich Sonde, Auswertung oder eine Datei der gemeinsamen Aufzählung, gilt sie nicht mehr; der Lauf sagt es
und gilt wie vor diesem Slice. Sie gilt wieder, wenn Reihenfolge und eingebaute Fehler am neuen Stand belegt sind.

**Freigabelauf.** Die Belege entstehen in einem eigenen Target, das allein auf ausdrücklichen Aufruf in einer
Wegwerfkopie läuft. Es zeichnet auf und übernimmt dort ohne Freigabe, aus einer eigenen, anfangs leeren Ablage,
schreibt weder Stempel noch Laufnachweis und gilt nicht als Pflichtlauf. Es fährt umgekehrte Reihenfolge und eingebaute
Fehler und schreibt die Freigabedatei. Auch die echten Läufe mit Auswahl zu C1 sind Freigabeläufe.

**Ablage der Einträge.** Außerhalb von Arbeitsbaum und git, je Rechner und Benutzer. Nachweis bleibt der eingecheckte
Stempel der Einheit. Der Bericht nennt je Klasse `gelaufen` oder `uebernommen` und ob Aufzeichnung und Übernahme an
waren.

**Liste der Ausnahmen.** Jede Zeile nennt Testklasse, Kennung, Ursache und den offenen Slice, der sie auflöst. Das Gate
endet mit Exit 2 bei fehlendem oder unbekanntem Grund, leerer Ursache, unbekannter Klasse, doppelter Zeile und
fehlendem oder abgeschlossenem Slice.

**Neuer Grund der Liste**, mit der ADR:

| Kennung | Bedeutung | Warum der Eingang nicht bestimmbar ist | Was ihn bestimmbar macht |
|---|---|---|---|
| `WECHSELND` | Bei gleichem Eingang gab es `PASS` und Fehlschlag | Das Ergebnis hängt an etwas, das die Aufzeichnung nicht zeigt, etwa Zeit oder Last | Ursache beheben; mit geändertem Eingang endet der Grund |

**Herkunft der Grenzen.** Hochgerechnet bleiben 24 bis 28 % der Klassenlaufzeit der Persistenz, über 23 Slices. Dazu
kommen Übersetzen, Aufzeichnung, Vergleich und Auf- und Abbau der Testumgebung; daher die Hälfte. Eine eigene Grenze für
die Mehrzeit der Aufzeichnung gibt es nicht: Sie zählt in derselben Summe. Die 2 % folgen aus dem Bestand: In der
Integration der Persistenz startet keine Klasse eine JVM, und keine liest bekanntermaßen eine Datei des Arbeitsbaums.
`NEU` und `NICHT-BESTANDEN` zählen nicht dazu, weil dort kein Ergebnis zum Übernehmen besteht; der Bericht weist sie
eigens aus. Die Messung aus `slice-842` darf jede Grenze vor dem Start senken. Anheben kann sie nur der Nutzer.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Nichts geändert | Zweiter Lauf am selben Stand: keine Klasse läuft, Exit 0, jede übernommene mit Commit; Docker startet nicht | Auswahl ignoriert | Probe ohne Docker; am echten Lauf ein Freigabelauf ohne Änderung, mit Freigabe in `slice-844` |
| A2 Je Eingangsart | Jede Änderung aus den Zellen A2 bis A9, B1 bis B3 und B8 von `slice-842`: genau die vorhergesagten Klassen laufen, mit konkreter Ursache. Eine geänderte Methode, die keine Klasse ausführte: keine läuft | Je Eingangsart ihr Vergleich entfernt | Probe |
| A3 Je Grund | Je Kennung der Liste, auch `WECHSELND`, ein Fall, der läuft, mit genannter Kennung, und einer, der übernimmt | Kennung führt zur Übernahme | Probe |
| A4 Lauf ohne Ursache | Unterschied ohne Grund der Liste: Exit 2, Klasse und Unterschied genannt, nichts übernommen, kein Stempel, kein Eintrag | Auffanggrund mit Exit 0 | Probe |
| A5 Gemeinsamer Eingang | Auslösender Gegenstand, Klassenzahl, Laufzeit und der Satz, warum er jede Klasse trifft | Meldung ohne Gegenstand oder Satz | Probe |
| A6 Bestand der Klassen | Neue und umbenannte laufen als `NEU`; die gelöschte erscheint nicht als übernommen | Auswahl aus den Einträgen statt aus dem Bestand | Probe |
| A7 Wechselndes Ergebnis | Ein Fehlschlag löscht die Einträge der Klasse mit diesem Eingang und vermerkt ihn. Danach `PASS` mit demselben Eingang: `WECHSELND`, kein Eintrag, gemeldet, bis der Eingang sich ändert; ein späteres `PASS` genügt nicht | Letztes `PASS` genügt; Eintrag nicht gelöscht | Probe |
| A8 Roter Lauf | Andere Klassen mit `PASS` bekommen ihren Eintrag, wenn der Abbau gelang; sonst keine. Kein Eintrag nach Abbruch, bei geändertem Eingang während des Laufs und im Probelauf | Abbau nicht geprüft; Eingang nur am Anfang geprüft; Probelauf schreibt | Probe |
| A9 Ausnahmeliste | Je Fehler der Liste ein Beispiel: Exit 2 mit Zeile. Gültige Zeile: Exit 0, Klasse läuft | Je Regel ihre Prüfung entfernt | Probe, Gate |
| A10 Auflösender Slice | Der genannte Slice geht nach `done/`: Gate und `make docs-check-host` rot | Nur `make gates` prüft | Probe |
| A11 Volle Läufe | Welle-Closure, Release-Kandidat und Release, mit Angabe im Aufruf: jede Einheit, die Einträge benutzt, fährt alle Klassen ohne Stempel, Einträge und Aufzeichnung, ebenso die in `STICHPROBE_INTEGRATION` genannte Einheit. Der Bericht nennt Angabe und Commit. `make stempel-check` mit derselben Angabe endet ohne einen solchen Bericht am geprüften Commit mit Exit 1, auch wenn allein ein Nachweis mit Aufzeichnung oder Übernahme vorliegt. Messlauf der Abdeckung: Aufzeichnung aus | Angabe wirkungslos; Nachweis ungeprüft angenommen; Commit nicht verglichen | Probe |
| A12 Beschädigter Eintrag | Unlesbar, fremdes Format, falsche Prüfsumme, symbolischer Link: `UNGUELTIG`, Klasse läuft | Lesefehler gilt als passend | Probe |
| A13 Zwei Läufe zugleich | Zwei Arbeitsbäume mit verschiedenen Ständen: kein Eintrag vermischt, keiner verloren | Ablage ohne Sperre | Probe |
| A14 Aufzeichnung im Pflichtlauf | Mit Freigabe zeichnet der Aufruf ohne Angabe auf und schreibt bei `PASS` den Stempel; der Bericht nennt je Klasse `gelaufen` oder `uebernommen`. Ablage nicht beschreibbar oder Agent wirft: Ergebnis und Exit unverändert, Meldung genannt, Klassen danach `UNGUELTIG` oder `NEU` | Vorgabe aus; Stempel fehlt; übernommene als gelaufen genannt; Fehler bestimmt den Exit; Fehler verschluckt | Probe; Integration in `slice-844` |
| A15 Freigabe | Je einzeln anders: Sonde, Auswertung, `einmalig.tsv`. Aufzeichnung und Übernahme sind aus, der Lauf nennt den Grund, jede Klasse läuft, der Stempel entsteht wie vorher. Keine Datei und Abschalten im Aufruf: ebenso | Erloschene Freigabe gilt weiter; je Prüfsumme nicht verglichen | Probe |
| A16 Gleiche Ergebnisse | Bestandener, roter und übersprungener Fall und ein Fall, der Felder und Methoden aufzählt: gleich mit und ohne Sonde | Sonde fügt ein Feld hinzu | Probe |
| A17 Freigabelauf | Ohne Freigabe: übernimmt allein aus eigener Ablage; `stempel/` und die Einträge des Rechners bleiben byte-gleich. Ein nicht gefundener eingebauter Fehler: keine Freigabedatei | Gemeinsame Ablage; Datei trotz Fehlschlag | Probe |
| A18 Ausfall der Testumgebung | Dienst der Testumgebung im Lauf beendet oder Einrichtung gescheitert: kein Eintrag und kein Vermerk, der Dienst ist genannt; nach dem nächsten grünen Lauf ist keine Klasse `WECHSELND` | Ausfall als Fehlschlag jeder Klasse vermerkt | Probe |
| A19 Vertragsfälle | Übernommene Klasse mit Vertragsfällen: Der Vergleich nach `SPEC-542` Anm. 10 Nr. 2 liest gelaufene und übernommene und ist vollständig. Fehlt ein Vertragsfall im Eintrag: Einheit nicht `PASS`, kein Stempel | Vergleich liest allein gelaufene; fehlender Vertragsfall übergangen | Probe |
| B1 Spaltentyp | Falscher Spaltentyp in `PostgresSchema`: Die Ableitung des eingecheckten DDL folgt ihm, und die Klasse, die die Spalte prüft, läuft und ist rot | Schema nicht im Eingang | Integration, in `slice-844` |
| B2 Weitere Fehler | Je Art der Änderung mindestens einer. `METHODE`: ausgeführte Methode, Abweisung am Methodenanfang, Konstante, einmalige Hilfe; `AUFBAU`: neuer Überschreiber, Ziel einer Reflexion; `RESSOURCE`: Ressource, Diensteintrag; `EINRICHTUNG`, `BIBLIOTHEK`, `DIENST`, `JVM`, `UMGEBUNG`: je einer. Mit Auswahl dieselben roten Klassen wie im vollen Lauf. Der volle Lauf meldet für jeden Fehler mindestens eine rote Klasse; sonst ist er ungeeignet und wird ersetzt. Die Liste der Fehler mit Datei und Zeile steht im Plan, bevor die Auswahl gebaut ist. Der Kindprozess hat in der Integration keine Testklasse; eine gestellte mit Fehler im Kind läuft wegen `METHODE` und ist rot | Je Fehler der zugehörige Eingang entfernt | Integration, in `slice-844`; Kindprozess: Probe |
| B3 Gegenprobe | Ein voller Lauf widerspricht einem Eintrag mit gleichem Eingang: Exit 1, alle Einträge der Einheit gelöscht, Klasse genannt | Widerspruch nur gemeldet | Probe |
| C1 Gesamtzeit | Je Einheit: je Slice aus dem Messbericht gerechnet; drei davon als echte Läufe mit Auswahl und voll | entfällt, Messung | Integration, in `slice-844` |
| C2 Anteil der Gründe | Der Bericht rechnet den Anteil aus und nennt über 2 % einen Befund; mit ihm ist C nicht erfüllt | Grenze nicht geprüft | Probe; Messung in `slice-844` |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1 bis A3, A6 bis A8, A11 bis A19 |
| DoD A, zweiter Satz | A1 bis A5 |
| DoD A, dritter Satz; `SPEC-080`, Absatz zum auflösenden Slice | A9, A10 |
| DoD A, vierter Satz | A14 |
| DoD, ausgeschaltet auf `main` und Übernahme ohne Änderung | A15; A1 als Freigabelauf |
| übergebener Punkt B | Ausnahme: B1, B2 in `slice-844`; B3 als Probe hier |
| übergebener Punkt C | Ausnahme: C1 und die Messung zu C2 in `slice-844`; C2 als Probe hier |
| `SPEC-542` Anm. 10 Nr. 6 c) und d), Welle-Closure und Release | A11 |
| `SPEC-542` Anm. 10 Nr. 12 a) Geltung, b) Wirkung | A14, A15, A17; A16, A11 |
| Nr. 12 c) Inhalt, d) einmalige Arbeit, e) Vorschau, f) Probelauf und Freigabelauf, g) Ablage, h) Proben | Zellen von `slice-842`; dazu A4, A8 und A17 |
| Nr. 12 i) und Nr. 13 j), Grenzen | Ausnahme: Sie nennen, was nicht gesehen wird; Sensor-Beschreibung und B3 |
| Nr. 13 a) Freigabe | A15, A17; B1, B2, C1, C2 in `slice-844` |
| Nr. 13 b) eigener, c) gemeinsamer Eingang, i) Proben | A2, A5; B1, B2 in `slice-844` |
| Nr. 13 d) Eintrag, f) wechselnde Klasse | A7, A8, A12, A13, A18 |
| Nr. 13 e) Gründe | A3 bis A5, A9, A10, C2 |
| Nr. 13 g) Ergebnis der Einheit | A1, A14, A19 |
| Nr. 13 h) ohne Einträge | A11, B3 |
| `SPEC-540` Anm. 9 Nr. 1 und 3 | A11 |
| Fitness Function der ADR zu Ergebnissen je Testklasse der Integration | A3, A4, A8, A9, A11, A15 bis A17, B3 |

Die Zeilen zu Nr. 12 und 13 folgen dem Entwurf des Architects. Vor `next → in-progress` gleicht der Planner sie Satz
für Satz mit dem angenommenen Text ab.

**Entscheidungen vor dem Start**

| Nr. | Frage | Vorschlag | Wer |
|---|---|---|---|
| E-1 | Läuft eine Testklasse der Integration nicht erneut, wenn sich nichts geändert hat, was sie laut Aufzeichnung benutzt? Ein nicht erkannter Eingang bliebe bis zu einem vollen Lauf unbemerkt auf `main` | Ja, übernehmen | Nutzer mit der ADR |
| E-2 | Zeichnet jeder Pflichtlauf einer freigegebenen Einheit auf und gilt er so an der Slice-Closure? Die Sonde könnte einen zeitabhängigen Fehler verdecken | Ja, solange die Freigabe der Einheit gilt | Nutzer mit der ADR |
| E-3 | Fährt die Integration am Ende jeder Welle und vor jedem Release voll, ohne Stempel, Einträge und Aufzeichnung? [ADR-0213](../../adr/0213-keine-stichprobe-bei-make-integration-test.md) Nr. 1 lässt an der Welle-Closure heute gültige Stempel gelten | Ja, als Gegenprobe zur Auswahl | Nutzer mit der ADR |
| E-4 | Zählen bestandene Klassen eines roten Laufs weiter, und gelten je Einheit die Grenzen 50 % der Gesamtzeit und 2 % für nicht bestimmbare Gründe? | Ja, wenn der Abbau gelang; die Messung darf die Grenzen vor dem Start nur senken | Nutzer mit der ADR |

## 4. Trigger

**Freigabe:** Der Nutzer hat am 2027-01-01 angeordnet, die Stempel sofort umzusetzen. Der Bau setzt auf dem Zweig von
`slice-842` auf, auch solange dieser offen ist, und geht erst nach ihm nach `main`. Am 2027-01-02 hat er zugestimmt,
dass dieser Slice mit ausgeschalteter Übernahme nach `main` geht und die Integration nur einmal gemessen wird, in
`slice-844`. Eingeschaltet wird dort, wenn die Messwerte die Grenzen aus C erfüllen.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-842](../done/slice-842-eingang-je-testklasse-aufzeichnen.md) liegt in `done/` (erfüllt).
- Die ADR zu Ergebnissen je Testklasse der Integration ist angenommen und ihr Text der Spezifikation auf `main`. Sie
  löst den Satz der [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ab, der Stempel je Testklasse
  verwirft, lässt den Lauf mit Aufzeichnung als Pflichtlauf gelten und enthält die geschlossene Liste der Gründe, die
  Angabe der Ursache je Klasse, die Ausnahmeliste mit Gate und die Grenzen aus C.
- Jeder Grund, der in der Messung mehr als ein Zehntel der vermeidbaren Laufzeit trug, ist beseitigt oder in diesem Plan
  einzeln begründet.
- E-1 bis E-4 sind entschieden, der Nutzer hat den Bau freigegeben, und die Nachschau zum Planreview ist ohne offenen
  blockierenden Befund.
- Kein Slice in `in-progress/` ändert `tools/repo/stempel.sh` oder `tools/repo/integration-test.sh`.

**Reihenfolge:** unmittelbar nach `slice-842` auf demselben Platz von `wave-004-kern`, nach Entscheidung des Nutzers vom
2027-01-01 vor [slice-841](../open/slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md).
Er wartet weder auf `slice-845` noch auf `slice-844` noch auf `slice-841`.

**Hinderungsgründe, Stand 2027-01-01:** Es fehlen die Annahme der ADR, ihr Text der Spezifikation, die Entscheidungen
E-1 bis E-4, die Baufreigabe und die Nachschau zu H-1 bis H-3. Fehlt davon etwas, wenn `slice-842` in `done/`
liegt, meldet der Planner es dem Nutzer. Die Reihenfolge ändert allein der Nutzer.

**Betriebsart der E2E-Abschlussläufe:** Der Slice ändert keinen Eingang der Freigabe für zwei Gruppen. Ohne gültige
Freigabe laufen sie seriell; einen Freigabelauf schuldet er nicht.

- `in-progress` → `next`, wenn ein Lauf ohne Änderung eine nicht ausgenommene Testklasse fährt und die Ursache nicht in
  diesem Slice zu beheben ist. Messort ist der Bericht des Freigabelaufs.
- `in-progress` → `open`, wenn der Nutzer die Zustimmung zum ausgeschalteten Stand zurücknimmt.

Verfehlte Grenzen und ein zu Unrecht übersprungener Fehler führen `slice-844` zurück, nicht diesen Slice.

## 5. Closure-Trigger

Die Proben sind grün, ihre Mutationen rot. `freigabe.tsv` nennt keine Einheit, und `make integration-test` fährt jede
Testklasse und schreibt nach `PASS` die Stempel. Ein Freigabelauf ohne Änderung übernahm 46 von 46 Testklassen. Review
und Verifikation bestätigen §2, §7 hält den Lerneintrag fest. Eingebaute Fehler, Grenzen und Freigabe sind seit dem
2027-01-02 Closure-Trigger von `slice-844` (§4).

## 6. Risiken und offene Punkte

- Ein nicht erkannter Eingang lässt eine rote Klasse als bestanden gelten, bis ein voller Lauf sie findet. Die
  Gegenprobe an der Welle-Closure zeigt ihn nur, wenn die Klasse dort rot wird. **Ausgang:** weiter offen, hier ohne
  Wirkung, weil ohne Freigabe jede Testklasse fährt. Träger ist `slice-844` mit seinem ersten Risiko und dem
  Sicherheitsnachweis B.
- Ausgewählte Klassen laufen in anderer Nachbarschaft als im vollen Lauf. Eine Klasse, die von einer früheren abhängt,
  fällt dann auf und gehört behoben. **Ausgang:** weiter offen, hier ohne Wirkung. Träger ist `slice-844` mit seinem
  Risiko zur gemeinsamen Datenbank.
- Jede Änderung an Sonde, Auswertung, Regelsatz oder einer seiner Listen, auch der Ausnahmen, hebt
  die Freigabe auf. Was `slice-844` und `slice-845` daran noch ändern,
  etwa der Abschluss eines E2E-Laufs, misst die erste Freigabe in `slice-844` mit; bis dahin läuft die Integration voll.
  **Ausgang:** entfallen. Es gibt keine Freigabe, die verfallen kann; `slice-844` misst auf seinem Endstand (B6 dort).
- Offene Lücke aus dem Vorabreview von `slice-844`, auch hier in `Auswahl.java`: War eine Testklasse erst rot, dann mit
  einem abgeschalteten Fall nicht entschieden und besteht danach am selben Eingang, gilt sie als `PASS` statt als
  `WECHSELND`. Auf `main` bleibt das ohne Wirkung, weil ohne Freigabe jede Testklasse fährt. `slice-844` behebt es vor
  der ersten Freigabe. **Ausgang:** weiter offen, übergeben an `slice-844`; dessen §3
  führt den Fall mit roter Mutation.
- Die Ausnahmeliste wächst, um die Auswahl zu umgehen. Die Obergrenze zählt ausgenommene Klassen mit.
  **Ausgang:** nicht eingetreten, `ausnahmen.tsv` nennt keine Testklasse. Weiter offen ab der ersten Freigabe; Träger
  ist die Grenze von 2 % in DoD C von `slice-844`.

## 7. Closure-Notiz

**Mutationen.** 176 liefen in Wegwerfkopien committeter Stände dieses Zweigs, alle sind rot. Zelle und Meldung stehen
in [`mutationen.tsv`](../../adr/belege/0249/mutationen.tsv). Ein Teil lief in Sammelläufen an verschiedenen Stellen;
rot gilt dort allein, wenn eine Meldung zur Zelle der Mutation passt. Eine Mutation an einer seither unveränderten
Stelle lief nicht erneut. `form…` gehört zum Aufbau einer Klasse, `vorg…` zu den Vorgängerinnen nach einem roten Lauf,
`z…` zur Übernahme ohne Änderung, zum Abbruch der Messung und zum Lauf ohne Freigabe. Die neun `z…` liefen zwischen
`536ff3748` und dem Endstand. Dazwischen änderte sich an Auswahl, Sonde, Listen und Laufskript nichts, allein
`klassenauswahl-probe.sh` bekam die Prüfung „Aufzeichnung aus“ zum Fall ohne Freigabe.

Nicht gezählt sind drei, die keine eigene Zelle belegen:

| Mutation | Ergebnis | Warum kein fehlender Fall |
|---|---|---|
| `k11-stempel`: `skripte` fehlt in der Aufzählung, geprüft am Stempel der Einheit | grün | `build-logic/` und `integration-test.sh` stehen schon als Ganzes im Eingang des Stempels. Für die Freigabe zählt die Aufzählung, dort ist dieselbe Mutation rot (`k9-liste`). |
| Ausnahme für das Anlegen eines Verweises entfernt | grün | §3 nennt es: Das Anlegen zählt schon als fremdes Schreiben. |
| Fehlende Liste wird nicht gemeldet, geprüft an der Auswahl | nicht entschieden | Im Sammellauf war eine andere Meldung zuerst da. Am Stempel der Einheit ist sie rot (`t16-fehlt`). |

### Freigabemessung

Die Messung der Persistenz geht an `slice-844`, mit Zustimmung des Nutzers vom 2027-01-02 (§4). Hier belegt ist allein
die Übernahme ohne Änderung am Stand `536ff3748`: Der erste Lauf fuhr alle 46 Testklassen in 434 s und war grün, der
zweite übernahm 46 von 46 in 29 s. Beide sind Freigabeläufe und keine Freigabe. Sie liefen in einem Wegwerfklon, dessen
Freigabeskript auf diese zwei Läufe gekürzt war; sonst war der Stand gleich.

Archiv und Keycloak bekommen auch in `slice-844` keine Freigabe als Integrationseinheit. Beide haben genau eine
Testklasse, für keine gibt es eine Liste eingebauter Fehler, und Keycloak hat kein Schema. Sie bleiben beim Stempel je
Projekt.

**Lauf ohne Freigabe.** `make integration-test` fuhr am 2027-01-02 die drei Einheiten der Integration, die Persistenz
mit allen 46 Testklassen, jede `PASS`. Ihr Bericht nennt „keine Freigabe“ und „Aufzeichnung aus“, und jede Einheit
bekam ihren Stempel. Dieselben Zusagen halten der Fall „Lauf ohne Freigabe“ in `klassenauswahl-probe.sh` und für den
Stempel „Lauf ohne Stempel“ in `integration-probe.sh`.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Die Auswahl entstand ohne Bezug auf die Integration und lässt sich mit eigenem Regelsatz
  benutzen. Die Proben fahren echte Testklassen ohne Docker.
- **Was ging anders als geplant:** Das Review und seine Nachschauen fanden nacheinander Wege, auf denen nach einem roten
  Lauf ein bestandenes Ergebnis stehen blieb oder ein Vermerk verloren ging: ein Lauf ohne Auswahl, ein hartes Ende,
  eine Testklasse ohne Ergebnis, ein rotes Ende ohne rote Testklasse. Die Verifikation fand außerdem Änderungen am
  Aufbau einer Klasse, die die Auswahl nicht sah (V-1), etwa eine andere Reihenfolge der Annotationen.
- **Freigabelauf, erster Versuch:** Die Klassen, mit denen er die Folge der Testklassen umkehrt, lagen im Paket der
  Projekte. Sie zählten als Arbeit jeder Testklasse und hätten 46 weitere Läufe verlangt, 45 davon ohne Nutzen. Der
  Implementer beendete den Versuch deshalb selbst, ohne vorher zu fragen, im siebten von 86 Läufen; die sechs fertigen
  waren bestanden. Ihren Stand löschte er, der Versuch zählt nicht als Beleg. Die Klassen liegen jetzt außerhalb;
  übrig bleibt `StandCauseUpgradeIntegrationTest`.
- **Freigabelauf, zweiter Versuch:** Er endete auf Anweisung im ersten Lauf, weil eine Zeile in `einmalig.tsv` fehlte.
  Die Aufzeichnung rechnet das Laden einer Klasse der Testklasse zu, die es auslöst. Die Reihenfolge bestimmt damit,
  wem die Initialisierung von `StoreViolationCode` zugerechnet wird: in umgekehrter Folge zusätzlich
  `StandCauseUpgradeIntegrationTest`. Die Liste zählt sie jetzt für jede Testklasse. Ob das reicht, belegt der Vergleich
  der Reihenfolgen im dritten Versuch.
- **Freigabelauf, dritter Versuch:** Die drei Reihenfolgen wichen nicht ab. Der Lauf ohne Änderung fuhr aber alle 46
  Testklassen, damit hätte jeder Fehlerlauf mit Auswahl ohne eigenes Zutun rot geendet. Der Koordinator hielt den
  Versuch an; er zählt nicht als Beleg. Zwei Ursachen, beide im Aufruf von Gradle: Der temporäre Ordner ist je Aufruf
  neu und stand nicht in der Liste wechselnder Werte. Gradle setzt ohne Angabe am Task `-Xmx512m`, das die Vorgabe der
  Auswahl nicht kennt. Die Probe setzte beide Werte selbst fest und sah deshalb keine davon. Sie benutzt jetzt die
  echte Liste und das echte Plugin, und der Freigabelauf bricht ab, wenn ohne Änderung etwas fährt.
- **Offene Lücke, übergeben:** Rot, dann abgeschaltet, dann bestanden ergibt `PASS` statt `WECHSELND` (§6). Gefunden im
  Vorabreview von `slice-844`; dort wird sie vor der Freigabe behoben, hier bleibt der Code.
- **Lerneintrag, geschärfte Regel:** Ein Lauf entwertet vor seinem Start, was er fährt, und nimmt das erst mit einem
  Urteil zurück. Diese Umkehrung schließt die Klasse; die Aufzählung der Fehlerwege schloss je nur einen Fall. Die
  Sensor-Beschreibung [`klassenauswahl.md`](../../../../harness/sensors/klassenauswahl.md) hält sie fest.

- **Lerneintrag, neuer Sensor:** Ein Nachweis prüft auch, dass überhaupt etwas übernommen wurde. Die Messung verglich
  allein die roten Testklassen und hätte mit 0 von 46 übernommenen bestanden. Jetzt endet sie mit Exit 2, wenn der Lauf
  ohne Änderung eine Testklasse fährt, die nicht ausgenommen ist, oder keine übernimmt.
  liegt in: `tools/repo/aufzeichnung-freigabe.sh` `jede_uebernommen`, gehalten von „Freigabelauf nicht uebernommen“
  und „Freigabelauf ohne Testklasse“ in `tools/repo/klassenauswahl-probe.sh` · seit slice-843
- **V-3, behoben:** Der Plan von [slice-844](../open/slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) führt die in
  §2 übergebenen Punkte seit `c75308a96`, auch A1 und A14 am ersten echten Lauf nach der Freigabe (B13 dort). Roadmap
  und Plan von `slice-845` lassen ihn nicht mehr entfallen.
- **V-4, behoben mit `45bf9f0c5`:** Der Satz, an der Welle-Closure fahre jede Testklasse, stimmte ohne Freigabe nicht;
  dort übernahm `VOLLER_LAUF=welle-closure make integration-test` alle fünf Einheiten aus gültigen Stempeln, wie es
  `SPEC-542` Anm. 10 Nr. 13 h) vorsieht. Schritt 1 in `.claude/commands/close-welle.md` und §1 hier unterscheiden jetzt
  beide Fälle; der Nutzer hat den Wortlaut am 2027-01-02 angenommen.
- **V-5, übergeben:** `458532dcd` hat die Verifikation mit eigenen Fällen geprüft. `dba2b4ecb` und `536ff3748` prüft das
  Review von `slice-844` vor der Messung.
- **Beobachtungs-Register:** `evidence/slice-843.md` in
  [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md) (jetzt 5 Belege),
  in [umschnitt-verliert-entschiedenes](../observations/BEO-ALL/umschnitt-verliert-entschiedenes/observation.md)
  (jetzt 3) und in der neuen Beobachtung
  [nachweis-besteht-ohne-wirkung](../observations/BEO-ALL/nachweis-besteht-ohne-wirkung/observation.md) (1).
- **Risiken aus §6:** jedes mit Ausgang in §6. Die drei Paarungen prüft die nächste Welle-Closure.

### E2E-Läufe an der Closure

Beide Targets laufen nacheinander auf `6175986a6`; der Stand enthält `main` bis `eea8e07cd`. Danach ändert der Zweig
allein Markdown-Dateien unter `docs/`, `spec/` und `.claude/commands/`.

| Target | Zeit am 2027-01-02 | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | 11:23 bis 12:16 | 0 | 518 | 0,003 s | 3192 s |
| `make keycloak-e2e-embedded` | 12:16 bis 12:22 | 0 | 16 | nicht erfasst | 385 s |

- **Betriebsart:** `make e2e-embedded` über den Runner (`auto --closure`). Nach seiner Ausgabe
  Gruppen: 1, mit 100 Klassen und 509 Methoden; Grund: „keine Freigabe: kein Freigabelauf“.
- **Limits (CPU und Speicher):** `make e2e-embedded` mit 300 % und 3072 MiB, 200 % und 1024 MiB, 5 mal 100 % und 256
  MiB, 100 % und 384 MiB. `make keycloak-e2e-embedded` mit 300 % und 6 GiB für den aufrufenden Prozess; die Container
  fallen nicht darunter.
- **Rechner:** 20 CPU-Kerne, 31,1 GiB RAM, davon beim Start 16,9 GiB verfügbar.
- **Zeitgleich:** Zeitgleich liefen Proben von slice-844 und während des zweiten Laufs ein Embedded-Lauf von slice-845,
  jeweils in eigenen Arbeitskopien, dazu Läufe anderer Repositorys.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md), 3 Belege, offen:
  Hier führt der fehlende Eingang zu einem übersprungenen Test; B1, B2 und die Gegenprobe B3 sind die Antwort.
- [dod-messung-auf-anderem-weg-erhoben](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/observation.md),
  6 Belege, offen: C nennt Gegenstand, Bezugswert und Umfang der Zeit.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
