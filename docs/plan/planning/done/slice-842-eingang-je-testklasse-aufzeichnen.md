# Slice slice-842: Eingang je Testklasse der Integration aufzeichnen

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
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)

**Berührte Spec-Stellen:** keine geänderte. Der Slice hält `SPEC-540` Anm. 9, `SPEC-542` Anm. 10 und `SPEC-513` Anm. 6
ein.

**Verantwortlich:** pt9912, Zweig `slice-842`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Lauf von `make integration-test` mit eingeschalteter Aufzeichnung hält je Testklasse fest, wovon ihr
Ergebnis abhängt. Eine Vorschau sagt danach für eine Änderung, welche Klassen laufen müssten und warum.

**Anlass.** Jede Änderung an einer beteiligten Datei lässt heute die ganze Integrationseinheit laufen. Wie viel davon
nötig ist, ist nur hochgerechnet: in der Persistenz 24 bis 28 % der Klassenlaufzeit. Dieser Slice misst es und liefert
das Werkzeug, auf dem [slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md) unmittelbar
aufsetzt.

**Kein allgemeiner Zweifel.** Eine Klasse gilt nur als betroffen, wenn ein benannter Eingang sich geändert hat oder ein
Grund der geschlossenen Liste in §3 zutrifft. Alles andere ist ein Fehler des Werkzeugs und endet mit Exit 2.

**Ohne neue ADR zulässig.** Der Schalter ist aus. Kein Pflichtlauf ändert sich, kein Ergebnis wird übernommen, keine
Schwelle sinkt. Aufgezeichnet wird in zusätzlichen Läufen.

**Ausdrücklich NICHT in diesem Slice**

- Kein Test wird übersprungen, und die Aufzeichnung läuft nicht in jedem Lauf mit. Beides baut `slice-843` nach einer
  eigenen ADR; bis dahin lässt [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 einen Lauf mit
  Agent nicht als Pflichtlauf gelten.
- Kein E2E-Target. Das liefert [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md), damit
  `slice-843` nicht
  auf die langen Läufe wartet. Was die Sonde dafür können muss, entsteht schon hier und ist ohne Docker geprüft: Agent
  im Kindprozess, getrennte Ablage je Testprozess und benannter Abschnitt. Sonst höbe `slice-845` mit jeder Änderung
  der Sonde die Freigabe aus `slice-843` auf.
- Keine Änderung an `tools/repo/gradle.sh`: Die Datei gehört zur Freigabe für zwei Gruppen, und die Build-Logik liest
  den Schalter selbst aus der Umgebung.
- Keine eigene JVM je Testklasse: Die Persistenz teilt eine Testumgebung, die sonst je Klasse neu entstünde.
- Kein JaCoCo als Messagent: Seine Messpunkte liegen hinter den Aufrufen. Eine Methode, deren erster Aufruf wirft,
  gilt dort als nicht ausgeführt, und Abweisungen sind ein Hauptgegenstand dieser Tests.
- `make test` zeichnet nichts auf; seine Einheiten sind je Projekt gestempelt.
- Kein Gate über Aufzeichnung oder Vorschau in `make gates`: Solange nichts übernommen wird, schützt es nichts. Es
  kommt mit `slice-843`. Ausgenommen ist `make aufzeichnung-werte-check`: Eine Liste wechselnder Werte, die ein
  Geheimnis lesbar ablegt, schadet schon im ersten Lauf.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [x] **A. Aufzeichnung.** Mit Schalter liegt nach dem Lauf je Testklasse ihr Eingang nach §3 vor, dazu der gemeinsame
      Eingang mit allem, was vor den Testprozessen aus dem Stand entsteht. Fälle, Ergebnisse und Exit sind dieselben wie
      ohne Schalter. Ohne Schalter läuft kein Agent, und nichts wird abgelegt. Der Bericht jeder Einheit nennt, ob die
      Aufzeichnung an war.
- [x] **B. Vorschau mit Gründen.** Sie nennt je betroffener Klasse die konkrete Methode, Klasse, Ressource oder Tabelle,
      den Aufruf oder den Wert, bei gemeinsamen Eingängen die auslösende Datei, sonst den Grund der Liste. Summen je
      Grund nennen Klassenzahl und Laufzeit. Eine betroffene Klasse ohne Angabe beendet sie mit Exit 2.
- [x] **C. Messung.** `make integration-test` ist vollständig mit Schalter gefahren, je einmal in gewohnter und in
      umgekehrter Reihenfolge der Testklassen, und ausgewertet. Der Messbericht ersetzt die Hochrechnung: Rest der
      Laufzeit je Slice, Anteil jedes Grunds, Mehrkosten an Zeit und Speicher.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
      **Nicht ganz erfüllt:** `make gates` ist grün, 153 von 157 Mutationen sind rot. Vier sind grün: Der Code ist
      richtig, der Probe fehlt je ein Fall. Träger sind `slice-843` und `slice-845` mit je zwei Fällen, siehe §7.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [x] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor:
      [Code-Review](../../../reviews/2027-01-01-slice-842-review.md),
      [Verifikation](../../../reviews/2027-01-02-slice-842-verifikation.md),
      [Teil 2](../../../reviews/2027-01-02-slice-842-verifikation-teil-2.md),
      [Nachtrag](../../../reviews/2027-01-02-slice-842-verifikation-nachtrag.md).
- [x] Bauanleitung, Sensor-Beschreibung und die Zeilen in `harness/README.md` §Sensors sind nachgezogen.
- [x] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6.
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/java/openiam/aufzeichnung/` | create | A: Agent, Prüfsummen, Format; B: Vorschau |
| `build-logic/src/main/java/openiam/aufzeichnung/sonde/` | create | A: Sonde und Listener, auch im Kindprozess und je Testprozess, ohne fremde Abhängigkeit außer JUnit; die Liste einmaliger Arbeit ist ein Argument |
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts`, `openiam.integration.gradle.kts` daneben | create, update | A: baut das Agent-JAR; hängt es mit `OPENIAM_AUFZEICHNUNG` in der Umgebung an `integrationTest` |
| `tools/repo/integration-test.sh` | update | A: Dienste und Einrichtung festhalten, Ablage abschließen; zusammen mit `OPENIAM_DURCHSTICH_ABDECKUNG` Exit 2; B: Vorschau rufen |
| `tools/repo/aufzeichnung/einmalig.tsv` | create | A: Methoden, deren Arbeit je JVM einmal geschieht, je mit Grund; der Agent öffnet und schließt dort den Abschnitt. Beim Anlegen: Aufbau von `PersistenzTestumgebung` und `ArchiveTestumgebung`, dazu nach A5 dessen Aufruf in `MitPersistenzUmgebung` und der `ClassValue` in `JdbcTransaction`. Jede Zeile nennt ihre Einheit; eine Zeile ohne ihre Klasse oder Methode und eine unbekannte Einheit sind Exit 2 |
| `tools/repo/stempel.sh` | update | A: `integration` fährt mit Schalter jede Einheit und schreibt keinen Stempel |
| `tools/repo/aufzeichnung/probe/quelle/` | create | Probeklassen in Java und Kotlin |
| `tools/repo/integration-probe.sh` | update | A13 und A15: Agent allein mit Schalter, Probelauf lässt `stempel/` byte-gleich |
| `gradle/libs.versions.toml`, `build-logic/build.gradle.kts` | update | A: ASM in der schon geprüften Version 9.10.1 und die Launcher-Schnittstelle von JUnit 6.1.3 ausdrücklich erklärt; beide aus `mavenCentral`, `asm`, `asm-tree` und `asm-commons` schon über `org.jacoco.core` mit Prüfsumme eingetragen. `verification-metadata.xml` bleibt unverändert; eine Signatur prüft der Build nicht |
| `tools/repo/aufzeichnung-probe.sh`, `repo.mk` | create, update | Proben ohne Docker, eigenes Target |
| `tools/repo/aufzeichnung/werte-check.sh`, `repo.mk` | create, update | A: Gate über die Listen wechselnder Werte; ein Geheimnis unter `wert` oder `verzeichnis` ist ein Befund |
| `tools/repo/aufzeichnung/ausnahmen.tsv` | create | B: dauerhafte Ausnahmen, beim Anlegen leer |
| `messbericht-eingang-je-testklasse.md` und `eingang-je-testklasse/` unter `docs/plan/adr/belege/0070/` | create | C: Messwerte und Auswertung je Slice |
| `aufzeichnung.md` unter `harness/sensors/`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | create, update | Aufruf, Ablage, Grenze |

**Sonde.** Ein eigener kleiner Agent setzt an den Anfang jeder Methode der Klassen unter `io.github.pt9912.openiam`,
auch der Testquellen, eine Sonde. ASM 9.10.1 steht über `org.jacoco.core` schon mit Prüfsumme im Build; eine neue
Abhängigkeit entsteht nicht. ASM liegt in einem eigenen Klassenlader. Ein Listener wechselt den Abschnitt mit jeder
Testklasse oberster Ebene, `@BeforeAll`, `@AfterAll` und `@Nested` eingeschlossen. Die Testquellen bleiben unverändert
und kennen die Sonde nicht.

| Abschnitt | Inhalt | Zählt für |
|---|---|---|
| `klasse` | Methoden aller Fäden zwischen Beginn und Ende der Testklasse | diese Testklasse |
| `init` | Methoden in einer statischen Initialisierung oder im Initialisierer eines `by lazy` an einem `object`, einem `companion object` oder auf Dateiebene, auch mittelbar | jede Testklasse, die die Klasse der Methode benutzt |
| `einmalig` | Arbeit der Methoden aus `einmalig.tsv` und alles außerhalb der Testklassen | jede Testklasse der JVM |

**Kindprozess.** Startet Projektcode ein `java`, bekommt es denselben Agenten und schreibt seine Treffer in eine
eingeblendete Datei, die auch ein hartes Ende übersteht. Sie zählen zur startenden Testklasse. Ohne lesbare
Trefferdatei erhält diese den Grund `KIND-UNVOLLSTAENDIG`. In der Integration startet keine Testklasse eine JVM; geprüft
wird mit einem kleinen Kindprozess im eigenen Testlauf der Proben.

**Testprozesse.** Jeder Testprozess hat seine eigene Ablage mit eigenem `init` und `einmalig`; die Auswertung führt sie
zusammen.

**Abschnitt `initialisierung`.** Trägt eine Zeile der Liste diesen Namen, zählt die Arbeit der Methode wie eine
statische Initialisierung: für jede Testklasse, die die Klasse der Methode benutzt, auch wenn eine andere sie auslöste.
Das gilt für einen Wert, den ein statisches Objekt ab dem ersten Aufruf behält.

**Benannter Abschnitt.** Eine Zeile der Liste kann statt `einmalig` einen Namen tragen. Was in dieser Methode lief,
zählt weiter zur Testklasse und ist zusätzlich mit dem Namen gekennzeichnet. `slice-845` misst damit den Aufbau der
Komposition.

**Dateien und Namen.** Jede Datei und jedes Verzeichnis hält die Sonde dort fest, wo das JDK sie öffnet oder auflistet:
`FileInputStream`, `RandomAccessFile`, Kanäle und Verzeichnislisten, dazu jede Frage nach Art, Größe, Ziel oder Ort
eines Pfads; die Tabelle „Dateioperationen“ nennt jeden Aufruf. Damit zählt auch, was eine fremde Bibliothek oder
das JDK selbst liest. Ein Pfad im Arbeitsbaum ergibt `DATEI` mit diesem Pfad. Auf dem Klassenpfad ist er eine
Ressource, auch als Wurzel, Paket oder ganzes Archiv. Ein Pfad außerhalb des Arbeitsbaums zählt mit seinem Inhalt bei
der Testklasse, die ihn benutzt, als `RESSOURCE`; aus `init` und `einmalig` bei jeder. Was nicht zählt,
steht mit Grund in der Tabelle „Nicht gezählt“. An
`Class.forName` und `ClassLoader.loadClass` hält die Sonde jeden gesuchten Namen samt Ergebnis fest. Ein vergeblich
gesuchter Name zählt als Eingang; gibt es die Klasse später, ist der Grund `AUFBAU`. Diensteinträge unter
`META-INF/services/` und `junit-platform.properties` aus Projekten des Klassenpfads zählen gemeinsam, weil JUnit sie für
die ganze JVM liest.

**Angabe im Bericht.** Der Bericht einer Einheit unter `build/reports/integration-test/` nennt `Aufzeichnung an` oder
`Aufzeichnung aus`. Ein Lauf mit Schalter ist ein Probelauf und kein Nachweis.

**Eingang je Testklasse:** Rumpf jeder gezählten Methode ohne Zeilennummern, Aufbau jeder benutzten Klasse, gelesene und
vergeblich gesuchte Ressourcen. Diensteinträge der Projekte zählen gemeinsam. Aufbau sind Oberklasse, Schnittstellen,
innere Klassen, Felder, Signaturen, Zugriff und Annotationen; `kotlin.Metadata` zählt nur, wenn die JVM eine Klasse der
Kotlin-Reflexion geladen hat. Konstanten und `inline`-Funktionen stehen im Rumpf des Aufrufers.

**Benutzte Klassen.** Eine JVM lädt und initialisiert eine Klasse nur einmal; wer das auslöste, sagt nicht, wer sie
braucht. Eine Testklasse benutzt eine Projektklasse, wenn sie

1. sie selbst ist,
2. sie in ihrem Abschnitt lädt oder über ihren Namen sucht,
3. eine ihrer Methoden ausführt,
4. sie in einer ausgeführten Methode nennt: Aufruf, Feldzugriff, auch auf ein statisches Feld, Erzeugen, Prüfen und
   Umwandeln eines Typs, Klassenliteral, `catch`, Deskriptor, Lambda.

Dazu kommen zu jeder benutzten Klasse Oberklasse, Schnittstellen, innere und umgebende Klassen und die in Feldern,
Signaturen und Annotationen genannten Projektklassen. Methoden aus `init` zählen für die Testklasse, wenn sie deren
Klasse benutzt; was eine so gezählte Methode nennt, benutzt die Testklasse nach Nr. 4 ebenfalls. Beides wird wiederholt,
bis nichts hinzukommt.

Für jede Testklasse der JVM zählen:

- `einmalig` mit allem, was seine Methoden nennen, auch wenn eine dieser Methoden innerhalb einer Initialisierung lief,
  ohne Klassen, die allein die Suche nach Testklassen vor dem ersten Test lud. Lief bei dieser Suche eine Methode einer
  Projektklasse, zählt sie;
- jede Projektklasse, die in `init` über `Class.forName` oder `ServiceLoader` gesucht oder von einer Bibliothek über
  einen Klassenlader geladen wird, als benutzte Klasse, ebenso eine, die nach der Suche eine Bibliothek für sich selbst
  über den Namen holt;
- jeder vergeblich gesuchte Name aus `init` und `einmalig`;
- Ressourcen, Dateien und Kindprozesse aus `init`: Die Sonde hält die lesende Klasse nicht fest.

**Wirkung nach außen.** Ändert eine Initialisierung einen Zustand außerhalb ihrer Klasse, den eine andere Testklasse
lesen kann (gemeinsames Verzeichnis, Systemeigenschaft, Datenbank), steht sie mit Grund in `einmalig.tsv`; die Liste
geht `init` vor. Ein Name statt `einmalig` ist an einer Initialisierung ein Fehler.

Durchgesehen sind die Initialisierungen aller drei Einheiten mit Testprozess, je am übersetzten Rumpf jeder Methode aus
`init`: Persistenz 996 Methoden in 532 Klassen, Archiv 78 in 45, Keycloak 77 in 38. Keine schreibt ein Feld einer
anderen Klasse, ändert eine Sammlung einer anderen Klasse, setzt eine Systemeigenschaft, meldet sich bei einem
Verzeichnis des JDK an, startet einen Faden oder einen Prozess oder spricht mit der Datenbank. Eine Zeile in der Liste
kommt deshalb nicht hinzu.

Dass die Suche oder `init` eine Klasse lud, zählt für sich nicht. Der Prüfer der JVM lädt auch Klassen aus Rümpfen, die
nie laufen; ihre Änderung wirkt erst, wenn ein Rumpf läuft, der sie nennt, oder eine Klasse, die von ihnen erbt. Alle
Klassen eines Stands kommen aus einer Übersetzung, ein Widerspruch zwischen ihnen entsteht nicht. Ein Aufruf von
`ClassLoader.loadClass` aus Projektcode in `init` ist vom Laden durch die JVM nicht zu unterscheiden; nennt ein Rumpf
aus `init` ihn, endet der Abschluss mit Exit 2 und nennt die Methode.

**Gemeinsamer Eingang**, so eng wie bestimmbar:

| Punkt | Gezählt wird | Betroffen und warum |
|---|---|---|
| Build-Rahmen | was beim Testprozess ankommt: Klassenpfad, Argumente, Umgebung, Systemeigenschaften, je mit Prüfsumme; „nicht gesetzt“ ist ein Wert; nicht die Build-Datei selbst | alle: Sie gelten für die ganze JVM, und welcher Wert wen erreicht, ist nicht aufgezeichnet. Eine Änderung ohne Wirkung auf den Testprozess zählt nicht |
| Laufskripte | jeder Aufruf von `docker` und `psql` zur Einrichtung mit Argumenten und Eingabe, ohne Ports und Laufkennungen | alle: Die Einrichtung baut die Datenbank, die jede Testklasse des Targets benutzt |
| Schema und DDL, auch der gemeinsamen Datenbank | das erzeugte Ergebnis je Tabelle | alle: Welche Tabelle eine Testklasse berührt, ist noch nicht aufgezeichnet. Bestimmbar über Zugriffszähler der Datenbank; der Messbericht beziffert, ob sich das lohnt |
| Fremde Bibliotheken | Archive, aus denen die JVM oder eine weitere JVM eine Klasse lud; jedes Archiv, das hinzukommt, wegfällt oder andere Klassennamen trägt; jede andere Ressource eines Archivs einzeln | alle: Die Sonde setzt nur in Projektklassen an, und ein Archiv mit anderen Klassennamen kann jede Suche anders beantworten. Ein Archiv ohne geladene Klasse zählt bei gleichen Klassennamen nicht; eine Ressource daraus zählt wie jede andere |
| Dateien und Programme außerhalb des Arbeitsbaums | Inhalt jeder Datei, die der Testprozess dort liest, und jedes Programms, das er startet | die Testklasse, die sie benutzt; aus `init` und `einmalig` jede |
| Dienste | die Compose-Datei mit den Dateien, auf die sie zeigt, und ihren Image-Digests | alle: Jede Testklasse der Einheit benutzt ihre Testumgebung |
| JDK, Betriebssystem, Architektur | Version | alle: Jede Testklasse läuft darauf |

Die Vorschau gibt diesen Satz beim Grund mit aus.

**Werte.** Werte der Umgebung und der Systemeigenschaften, Zuweisungen in Argumenten und Aufrufen und Inhalte fremder
Dateien stehen in keiner Datei und keiner Ausgabe im Klartext, ebenso das Wort hinter einer Option wie `--password`. Die
Sonde legt je Wert eine Prüfsumme mit einem zufälligen Schlüssel ab (HMAC-SHA-256); die Vorschau nennt den Namen und
`neu`, `entfallen` oder `geändert`. Der Schlüssel liegt als `.schluessel` neben den Aufzeichnungen unter
`build/aufzeichnung/`, lesbar allein für den Besitzer, und steht in keiner Ausgabe. Zwei Aufzeichnungen mit
verschiedenem Schlüssel sind nicht vergleichbar: `UNGUELTIG`.

**Wechselnde Werte.** Was erst der Lauf vergibt, steht in einer Liste je Einheit statt im Code: Name, Regel, Muster,
Ersatz, Grund. `teil` ersetzt im Wert eines Namens jeden Treffer des Musters, `wert` den ganzen Wert überall, wo er
vorkommt, `verzeichnis` zusätzlich den Pfad jeder Datei darin, die mit ihrem Inhalt zählt. Ersetzt wird allein, was das
Muster trifft; ein Muster, das in leerem Text oder üblichen Wörtern, Zahlen und Pfaden trifft, beendet den Testprozess
vor dem ersten Test. Ein Wert unter sechs Zeichen wird allein unter seinem Namen ersetzt. Ohne Liste gilt für die
Integration allein der Name des Compose-Projekts. Die Zeilen der E2E liefert `slice-845`; `Wechselnd` ist die einzige
Stelle, die Regeln liest und anwendet.

**Wer liest.** Eine Datei oder ein Programm zählt bei der Testklasse, wenn Projektcode sie öffnet, auch über Teile des
JDK oder Kotlins, die sie nur durchreichen, und wenn JUnit je Testklasse aufräumt. Liest eine Bibliothek oder eine
statische Initialisierung des JDK oder Kotlins für sich, behält sie das Gelesene womöglich: Es zählt für jede
Testklasse. Ausgenommen sind `PgPassParser` und `PgServiceConfParser`; sie lesen je Verbindung neu und behalten nichts.
Ein Archiv, das ein eigener Klassenlader außerhalb des Klassenpfads öffnet, bleibt offen und zählt für jede
Testklasse, mit seinen Einträgen ohne Zeiten.

**Dateioperationen.** Gemeldet wird dort, wo das JDK das Betriebssystem ruft; `Files`, `File`, Ströme, Kanäle und
Verzeichnisströme kommen alle dort an. Die Probe hält die Aufrufe des gepinnten JDK gegen ihre Liste: Kommt einer hinzu,
ist sie rot, und er bekommt hier eine Zeile.

| Operation | Aufruf des JDK | Erfasst als | Fall |
|---|---|---|---|
| Lesen: `FileInputStream`, `Files.newInputStream`, `readString`, Kanal, auch asynchron und abgebildet, `Scanner`, Archive | `FileInputStream.open`, `open`, `ZipFile` | Inhalt | B8, B12 |
| `RandomAccessFile` | `RandomAccessFile.open` | `r`: Inhalt; `rw`: Inhalt und Schreiben | B8, B12 RandomAccessFile schrieb |
| Schreiben: `FileOutputStream`, `Files.write`, Kanal; `truncate` und `setLength` brauchen ihn offen | `FileOutputStream.open`, `open` | Schreiben, nach dem Gelingen | B12 andere schrieb, Schreiben scheiterte |
| Auflisten: `File.list`, `Files.list`, `walk`, `walkFileTree`, `find` | `File.normalizedList`, `opendir`, `open` | Namen | B8, B12 baum, Wege |
| `SecureDirectoryStream`: lesen, schreiben, auflisten, löschen, umbenennen, Angaben | `openat`, `unlinkat`, `renameat`, `fstatat` | wie ohne ihn | B12 fragen, Wege |
| Anlegen: `createFile`, `createDirectory`, `File.createNewFile`, `mkdir` | `open`, `mkdir`, `createFileExclusively`, `createDirectory` | Schreiben, nach dem Gelingen | B12 selbst, eigene Namen, andere schrieb |
| Löschen: `Files.delete`, `File.delete`, auch ein Ordner | `unlink`, `rmdir`, `UnixFileSystem.delete` | Schreiben; fehlt der Name durch einen anderen, zählt die Liste | B12 Wege entfallen, neu, selbst |
| Umbenennen, Verschieben | `rename`, `UnixFileSystem.rename` | Schreiben am neuen Namen, Löschen am alten | B12 umbenannt vorher da, Wege |
| Kopieren | `open`, `mkdir`, `readlink`, `symlink` | Lesen der Quelle, Schreiben des Ziels | je Aufruf oben |
| Symbolischer Verweis, zweiter Name | `symlink`, `link` | Schreiben des Namens; der Inhalt dahinter zählt | B12 Verweis, Wege |
| Schreiben oder Löschen über einen anderen Namen derselben Datei | Erkennung der Datei, Ordner ohne Verweise | Schreiben an der Datei selbst | B12 Wege, umweg, link, symlink |
| Rechte ändern | `chmod`, `fchmod`, `setPermission`, `setReadOnly` | Schreiben: Sie entscheiden, ob ein anderer lesen kann | B12 Wege |
| Gibt es ihn, was ist er, darf ich: `exists`, `isDirectory`, `isReadable`, `isExecutable`, `canRead` | `stat`, `stat2`, `lstat`, `access`, `hasBooleanAttributes`, `checkAccess`, `getLastModifiedTime` | `Abfrage`: Art, Ausführbarkeit, Ziel des Verweises | B12 fragen |
| Größe: `Files.size`, `readAttributes`, `walkFileTree`, `find`, `File.length` | `stat`, `lstat`, `fstatat`, `getLength` | `Größe`: dazu die Länge | B12 fragen, suchen |
| Verweis lesen, wirklicher Ort: `readSymbolicLink`, `toRealPath`, `getCanonicalPath` | `readlink`, `realpath`, `canonicalize` | `Abfrage` mit Ziel, `Ort` | B12 fragen |
| Native Bibliothek laden | `NativeLibraries.loadLibrary` | Inhalt | B12 fragen |
| Angaben einer offenen Datei: Länge, Stelle, Sperre, `force` | `fstat`, `length`, `size`, `lock` | nicht gezählt: Das Öffnen zählt schon mit dem Inhalt | B8 |
| Zeiten, Eigentümer, erweiterte Attribute setzen oder lesen | `utimes`, `chown`, `getpwuid`, `fgetxattr` und verwandte | nicht gezählt: git und Gradle übertragen sie nicht | B12 fragen, Alter |
| Freier Platz, Art des Dateisystems, `WatchService`, Arbeitsordner | `statvfs`, `getSpace`, `getmntent`, `inotify`, `getcwd` | nicht gezählt: Zustand des Rechners; der Arbeitsordner ist der des Projekts | keine |
| `mknod` | nur beim Kopieren eines Geräts | nicht gezählt: keine Datei eines Stands | keine |
| Lesen und Schreiben eines offenen Stroms | `read`, `write`, `map`, `transferTo` | nicht gezählt: Das Öffnen entscheidet; Grenze beim Strom eines anderen | „Nicht gezählt“ |

**Wer schrieb.** Die Sonde hält je Pfad mit Zeit fest, welche Abschnitte ihn anlegten, leerten, weiter beschrieben,
umbenannten, verknüpften oder löschten, sobald das gelang, auch in einer weiteren JVM. Die zählt zu den Abschnitten, die
sie startete, und zu dem, der lief, als sie schrieb. Eine gelesene Datei zählt nicht, wenn sie zuvor entstand oder
geleert wurde und seitdem für jedes Schreiben allein der Lesende oder `einmalig` in Frage kommt. Sonst zählt ihr Inhalt
bei jedem Lesen: wenn eine andere Testklasse beteiligt sein kann, der Erzeuger unbekannt ist, etwa ein Programm oder ein
Skript vor dem Lauf, unter dem Pfad eine andere Datei oder ein Verweis liegt, oder vorhandener Inhalt blieb. Bei einem
Verzeichnis gilt das je Name. Eine Initialisierung gilt als fremder Schreiber, weil ihr Code nicht für jede Testklasse
zählt. Für Dateien unter `build/`, die niemand in diesem Lauf schrieb, bleibt `DATEI`.

**Grenze: Programm als Schreiber.** Was ein gestartetes Programm schreibt, sieht die Sonde nicht. Sie erkennt es allein
daran, dass unter dem Pfad eine andere Datei liegt oder niemand sie anlegte. Überschreibt das Programm an Ort und
Stelle eine Datei, die die Testklasse oder einmalige Arbeit angelegt hat, gilt der alte Erzeuger weiter; bei einmaliger
Arbeit zählt die Datei dann auch für andere Testklassen nicht. In den Quellsätzen `integration` starten allein
`PersistenzTestumgebung` und `ArchiveTestumgebung` Programme. `slice-843` entscheidet vor der ersten Übernahme, ob die
Grenze fallen muss.

**Nicht gezählt.** Jede Stelle in Sonde, Ablage, Auswertung und Vorschau, die etwas verwirft, filtert oder nur bei
beidseitigem Vorhandensein vergleicht. Was hier nicht steht, zählt für alle.

| Stelle | Was verworfen wird | Warum es kein Eingang ist oder wo es zählt | Probe |
|---|---|---|---|
| Sonde, Umgebung | `OPENIAM_AUFZEICHNUNG*`, `PWD`, `OLDPWD`, `SHLVL`, `_`, solange kein Code sie beim Namen liest | nennen den Aufruf der Shell, nicht den Stand | A12 |
| Sonde, Umgebung | übrige Variablen, die kein Code liest und deren Namen das JDK, die C-Bibliothek, Docker, PostgreSQL oder das Repository nicht kennt | ungelesen ohne Wirkung; `System.getenv()` als Ganzes zählt jede, auch aus einer Bibliothek in eigenem Faden | B2 ungelesen, ganze Umgebung, B12 umfeld |
| Sonde, Umgebung | `System.getenv()` ohne Projektcode auf dem Stapel, gerufen von Gradle (mit `net.rubygrapefruit`) oder JUnit, oder vor dem ersten Test | Ablauf des Testprozesses; in einer weiteren JVM gilt allein die erste Hälfte | B12 gradle, junit, vor dem ersten Test |
| Sonde, Umgebung | `ProcessBuilder.environment()` | Grenze, in der Sensor-Beschreibung genannt | keine |
| Sonde, Umgebung | `System.getenv()` aus `PgPassParser` und `PgServiceConfParser` des PostgreSQL-Treibers: alles außer `PGPASSFILE`, `PGSERVICEFILE`, `PGSYSCONFDIR` | der Bytecode des gepinnten Treibers sucht in der Abbildung allein diese Namen; die Liste ist geschlossen | B2 Treiber, Treiber gelesen |
| Vorschau, Umgebung | Variable, die allein der neue Lauf liest | keine Testklasse der alten Aufzeichnung las sie; der lesende Code ist geändert und zählt als `METHODE` | A8 |
| Sonde, Eigenschaften | `user.home`, `user.dir`, `user.name`, `java.io.tmpdir` | Ort und Benutzer des Laufs; was in den ersten beiden gelesen wird, zählt als Datei, der temporäre Ordner steht unten | A12, B2 benutzer, B12 heim, B8 |
| Sonde, Eigenschaften | `java.class.path` | steht im Stand, Eintrag für Eintrag mit Reihenfolge | B2 Archiv, zweites Archiv |
| Sonde, Eigenschaften | `sun.java.command`, `org.gradle.test.worker` | Startklasse und laufende Nummer des Testprozesses | A14 |
| Sonde, Eigenschaften | `java.vm.compressedOopsMode`, `sun.management.compiler` | die JVM leitet sie aus Speichergrenze und Version ab; beide zählen als `JVM` | A12, B2 argument, B12 Version |
| Sonde, Eigenschaften | was das JDK oder ein Test nach dem Start setzt | folgt aus Code und gezählten Werten; die Zeitzone des Rechners zählt eigens | B2 user.timezone, B12 Zeitzone |
| Sonde, Argumente | `-D…`, der eigene Agent | `-D…` steht als Eigenschaft; der Agent liest nur | B2 eigenschaft |
| Sonde, Werte | Pfad von JDK, Arbeitsbaum, Benutzerordner, temporärem Ordner, Port im Wert, dazu jeder Treffer der Liste wechselnder Werte | nennen den Ort des Laufs; die Version des JDK zählt; je Zeile der Liste steht ihr Grund | A12, B11, B12 Version |
| Sonde, Dateien | JDK, `/proc`, `/sys`, `/dev` | Version des JDK zählt; der Rest sind Sichten des Kerns, keine Dateien eines Stands | B8 Keine, B12 Version |
| Sonde, Dateien | Ordner für temporäre Dateien, außer einem Verzeichnis der Liste wechselnder Werte | entsteht im Lauf | B8 Keine, B11 |
| Sonde, Dateien | Alter, Eigentümer, erweiterte Attribute, freier Platz, `WatchService` | git und Gradle übertragen sie nicht; sie beschreiben den Rechner und den Lauf; Existenz und Größe zählen | B12 fragen |
| Sonde, Dateien | was ein Aufruf zum Anlegen, Löschen, Kopieren oder Umbenennen vorfindet | er stellt den Zustand selbst her; der Rest eines früheren Laufs steht in keinem Stand | B12 fragen |
| Sonde, Dateien | Frage eines Klassenladers, eines Archivs, von Gradle oder JUnit für sich | was sie danach lesen, steht schon da | A14, B12 lader-klassenpfad |
| Sonde, Dateien | Größe bei `Files.walk` | der Aufrufer bekommt allein Pfade; nach `Files.find` zählt sie | B12 gehen, suchen |
| Sonde, Schreiben | Schreiben durch einen Strom, den einmalige Arbeit oder eine andere Testklasse öffnete | Grenze, in der Sensor-Beschreibung genannt: Als Schreiber gilt, wer öffnet | keine |
| Vorschau, Dateien | Angabe, die allein der neue Lauf nennt, wenn die Testklasse schon einen Grund hat | ihr Code ist geändert; ohne eigenen Grund zählt die Angabe als „neu“ | B12 Wege neu |
| Sonde, Dateien | Datei, Verzeichnis oder Name darin, die der Lesende samt seiner weiteren JVM oder einmalige Arbeit zuvor erzeugt hat | der Inhalt folgt aus Eingängen, die für ihn schon zählen; Regel unter „Wer schrieb“ | B8 Keine, B12 selbst, eigene Namen, Wege selbst, einmalig schrieb, kind liest, kind schrieb; gezählt: andere schrieb, kind einer anderen schrieb, kind der anderen schrieb spaeter, Programm schrieb, Programm ersetzte, vorher gelesen, vorher da, umbenannt vorher da, Faden oder kind aus einmaliger Arbeit schrieb, RandomAccessFile schrieb, Faden der anderen schrieb, Schreiben scheiterte, Verweis, Wege entfallen und neu |
| Sonde, Dateien | allein zum Schreiben geöffnet | kein Eingang | B8 Keine |
| Sonde, Dateien | `.cache-gradle/` Ordner der Archive und der Gradle-Distribution | der Pfad nennt Version oder Prüfsumme | B8 Keine |
| Sonde, Dateien | übriges `.cache-gradle/`, gelesen von Gradle oder JUnit ohne Projektcode auf dem Stapel oder vor dem ersten Test | Gradle liest es für sich; seine Archive zählen als `BIBLIOTHEK` | A14, B12 gradle-lader |
| Sonde, Dateien | was ein Klassenlader des JDK von einem Eintrag des Klassenpfads öffnet, auch ein eigener des Tests | zählt als Klasse, gesuchter Name, Ressource oder Archiv; von jedem anderen Ort zählt die Datei | B3, B12 lader-klassenpfad; B12 lader-archiv, lader-ordner, lader-arbeitsbaum, adresse |
| Sonde, Dateien einer weiteren JVM | Klassen der Projekte auf einem Klassenpfad, den kein Stand nennt | zählen je Methode; die übrigen Einträge zählen | A10 Kind, B12 kind Klasse, kind |
| Sonde, Archive außerhalb des Klassenpfads | Zeiten und Reihenfolge der Einträge | Gradle packt `gradle-worker.jar` je Cache neu; der Inhalt zählt | A12 Archivzeit und Archivinhalt, B12 Zeit |
| Sonde, Dateien | Ablage und Archive der Aufzeichnung | gehören nicht zum Test | A10 eigene Dateien |
| Sonde, Klassen | Klassen und Module des JDK, zur Laufzeit erzeugte Klassen ohne Quelle, Stellvertreter | Version des JDK zählt; Erzeugtes folgt aus gezähltem Code | A12, B12 Version |
| Sonde, Fäden | Fäden, die Gradle und JUnit vor dem ersten Test starten | tragen keinen Projektcode; einer aus Projektcode zählt zu `einmalig` | A6 vor dem ersten Test |
| Sonde, Namen | vergeblich gesuchte Klassen außerhalb des Pakets der Projekte | neue Klassennamen eines Archivs oder Projekts zählen für alle | B2 neues Archiv, B8 fremde Klasse |
| Sonde, Prozesse | Argumente eines Programms, das eine Testklasse außerhalb der Einrichtung startet | kommen aus ihrem Code, gezählten Werten und gelesenen Dateien | A10 Keine, A8, B2 umgebung, A10 Datei |
| Stand, Klassen | Zeilennummern, lokale Namen, `SourceDebugExtension`, `DebugMetadata`; `kotlin.Metadata` ohne geladene Reflexion | ohne Wirkung auf die Ausführung | A8, A16 |
| Stand, Klassen | zweite Klasse gleichen Namens | die JVM lädt die erste; eine andere Reihenfolge zählt für alle | B2 |
| Stand, fremde Archive | Rumpf einer Klasse aus einem Archiv, aus dem keine JVM lud | lief nicht | B2 Archiv ohne Klasse |
| Stand, Compose | Zeilen allein aus Kommentar | ohne Wirkung | B2 |
| Stand, Compose | absoluter Pfad, Pfad außerhalb des Arbeitsbaums | Grenze, in der Sensor-Beschreibung genannt | keine |
| Stand, Schema | Kommentarzeilen und Leerraum zwischen Anweisungen | ohne Wirkung; bleibt dabei kein Unterschied je Tabelle, zählt die Datei als `RESSOURCE` | B1 |
| Stand, Build-Rahmen | Dateien unter `build/` und mit Punkt am Anfang | der Rahmen nennt allein die Ursache; gezählt wird, was beim Testprozess ankommt | B2 ohne Wirkung |
| Ablage | Klasse und Name, die allein die Suche oder `init` lud oder fand | „Benutzte Klassen“ | A19 bis A22 |
| Vorschau, Klassen | geänderter Rumpf, den es am Stand der Aufzeichnung nicht gibt | lief dort nicht; der Bericht nennt ihn | B9 |
| Vorschau, zwei Stände ohne zweiten Lauf | Umgebung, Argumente, Einrichtung, Dateien außerhalb | kein Lauf nennt den neuen Wert; die Ausgabe gilt für den Code, `slice-843` braucht dafür den Vergleich vor dem Lauf | keine |
| Kopf | Kennung, Commit, Zustand des Arbeitsbaums, Ergebnis des Laufs | beschreiben den Lauf; das Ergebnis je Testklasse zählt | A11 |

**Gründe, geschlossene Liste.** Benannte Änderungen sind `METHODE`, `AUFBAU`, `RESSOURCE`, `SCHEMA`, `EINRICHTUNG`,
`BIBLIOTHEK`, `DIENST`, `JVM` und `UMGEBUNG`, je mit dem geänderten Gegenstand und bei den sieben letzten, soweit aus
einer Datei, mit ihr. Daneben gibt es nur diese Gründe:

| Kennung | Bedeutung | Warum der Eingang nicht bestimmbar ist | Was ihn bestimmbar macht |
|---|---|---|---|
| `NEU` | Die Testklasse hat noch keine Aufzeichnung | Es gab keinen Lauf, der ihn zeigt | ein Lauf |
| `NICHT-BESTANDEN` | Ihr letztes Ergebnis ist nicht `PASS` | Ein abgebrochener Fall führte nicht alles aus | beheben, ein Lauf |
| `UNGUELTIG` | Die Aufzeichnung ist beschädigt, von anderer Formatversion oder mit einem anderen Schlüssel entstanden, oder der Agent konnte eine Klasse nicht lesen | Der gespeicherte Eingang ist unvollständig; die Meldung nennt die Stelle | ein Lauf; bei einem Fehler des Agenten dessen Korrektur |
| `KIND-UNVOLLSTAENDIG` | Die Testklasse startete eine weitere JVM, und deren Trefferdatei fehlt oder ist nicht lesbar | Der dort ausgeführte Code ist unbekannt | Kindprozess mit dem Agenten starten; ein Lauf |
| `DATEI` | Die Test-JVM oder eine weitere JVM liest eine Datei des Arbeitsbaums außerhalb des Klassenpfads, selbst oder über eine Bibliothek; der Pfad ist genannt | Die Datei gehört nicht zum Klassenpfad; ihr Inhalt ist nicht in der Aufzeichnung | die Datei als Ressource bereitstellen |

Reflexion, `ServiceLoader`, Konstanten, neue Überschreiber, mehrere Fäden und die geteilte Testumgebung sind kein Grund:
Ausgeführtes sieht die Sonde, den Rest decken Aufbau, Ressourcen und die Abschnitte `init` und `einmalig`.

**Dauerhafte Ausnahmen** nennen Testklasse, Kennung aus der zweiten Tabelle, Ursache und den offenen Slice, der sie
auflöst, nach den Regeln der `SPEC-080` zum auflösenden Slice. Die Vorschau endet bei einer fehlerhaften Zeile mit
Exit 2.

**Ablage** unter `build/aufzeichnung/<Lauf>/`, Text in Byte-Ordnung, ohne Rechner, Pfad und Zeit, nicht eingecheckt und
nie unter `stempel/`. Sie entsteht unter einem Zwischennamen und wird am Ende umbenannt. Das Format im Einzelnen
beschreibt die neue Sensor-Beschreibung.

**Vergleich.** Die Vorschau erhält eine Aufzeichnung und zwei Stände, je als übersetzte Klassen und Ressourcen mit
ihrem erzeugten Schema. Sie bildet für beide dieselben Prüfsummen und wendet den Unterschied auf die Aufzeichnung an.
Nach einem Lauf mit Schalter ist der erste Stand der Kopf der vorigen Aufzeichnung, der zweite der laufende.
Einrichtung und Umgebung vergleicht sie allein zwischen zwei Aufzeichnungen.

**Messung C.** An einem Stand läuft `make integration-test` vollständig, einmal ohne Schalter, einmal mit und einmal
mit Schalter in umgekehrter Reihenfolge, ohne weiteren schweren Lauf dieses Repositorys. Der Lauf ohne Schalter ist der
Pflichtlauf für die Stempel: Die Änderung an `build-logic/` hat alle ungültig gemacht, er fährt deshalb jede Einheit.
Die Läufe mit Schalter stehen in einer Wegwerfkopie. Der Messbericht nennt Commit, Exit, gesamte Laufzeit,
Speicherspitze und fremde Last.

Die Vorschau rechnet dann jeden der 24 Slices der Hochrechnung gegen diese Aufzeichnung, je Abschnitt seiner eigenen
Commits am Code: Ein Abschnitt reicht über Commits, deren Betreff zuerst diesen Slice nennt und zwischen denen kein
fremder Commit den Code änderte. Vom ersten zum letzten Commit eines Slice lägen bis zu viertausend fremde. Eine
Wegwerfkopie übersetzt den Stand vor und nach jedem Abschnitt, ohne Testlauf; eine Testklasse läuft, wenn ein Abschnitt
sie trifft. Geänderte Methoden und Klassen, die es am Stand der Aufzeichnung nicht mehr gibt, nennt der Bericht je Slice
mit ihrer Zahl; sie zählen nicht als betroffen. Übersteigen sie ein Zehntel der Änderungen eines Slice, steht er
getrennt und nicht in der Summe. Für jeden Slice stehen betroffene Klassen, Laufzeit und die Summe je Grund im Bericht,
am Ende die Häufigkeit jedes Grunds. Ein Grund mit mehr als einem Zehntel der Laufzeit, die ohne ihn entfiele, trägt
dort Ursache und Vorschlag zur Beseitigung.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Trennung | Zwei Testklassen in einer JVM rufen je eine eigene Methode: jede allein bei ihrer Klasse | Abschnitt nicht zurückgesetzt | Probe ohne Docker |
| A2 Abbruch am Anfang | Eine Methode, deren erster Aufruf wirft, ist verzeichnet | Sonde am Ende der Methode | Probe |
| A3 Initialisierung | Klasse 1 initialisiert K, Klasse 2 benutzt K: Methoden in `init`, in beiden Reihenfolgen | Statische Initialisierung nicht gezählt | Probe |
| A3 Vorher selbst gerufen | Eine Testklasse ruft eine Methode erst selbst und löst dann eine Initialisierung aus, die sie ebenfalls ruft; eine zweite liest allein den Wert: Die Methode steht auch in `init`, ihr Rumpf trifft beide | Schneller Weg bleibt bei offener Initialisierung an | Probe |
| A4 Erster Zugriff | Wert aus `by lazy` an einem `object`, einem `companion object` und auf Dateiebene, Aufzählungswerte: Der Code zählt für beide Klassen | Zuordnung allein zur ersten | Probe |
| A5 Geteilte Arbeit | Fünf Klassen der Persistenz, allein und gemeinsam gefahren: Jede allein ausgeführte Methode steht gemeinsam bei der Klasse, in `init` oder `einmalig`. Dazu ein voller Lauf mit umgekehrter Reihenfolge der Testklassen: Je Testklasse ist die Vereinigung aus `klasse`, `init` und `einmalig` in beiden Läufen gleich. Jede Abweichung steht im Messbericht; ist sie nicht durch Zeitablauf erklärt, kommt die Methode in `einmalig.tsv` | Ein Eintrag der Liste entfernt | Integration |
| A6 Fäden | Ein Faden der Klasse zählt zu ihr. Lebt er über ihr Ende hinaus, zählt sein Code für sie und für jede Klasse, in der er noch läuft | Sonde allein für den Testfaden; Zuordnung allein zur laufenden Klasse | Probe |
| A7 `@BeforeAll`, `@Nested` | Zählen zur Klasse oberster Ebene | Abschnitt erst mit dem ersten Fall begonnen | Probe |
| A8 Rumpf | Geänderter Rumpf: andere Prüfsumme allein dieser Methode. Leerzeile: alle gleich. Geänderte Konstante und `inline`-Funktion: andere Prüfsumme beim Aufrufer | Zeilennummern eingerechnet; Konstante allein an ihrer Klasse gezählt | Probe |
| A9 Aufbau | Neues Feld, andere Oberklasse, Signatur oder Annotation, neuer Überschreiber: anderer Aufbau. Reflexion über einen Namen und Aufzählung der Methoden: Änderung am Ziel trifft die Klasse. Zwei Testklassen einer JVM lesen denselben Typ allein über Reflexion, einmal als Klassenliteral, einmal über den Namen: Ein neues Feld oder eine andere Annotation trifft beide, in beiden Reihenfolgen. | Je Angabe weggelassen; Aufbau allein bei der ladenden Testklasse gezählt | Probe |
| A10 Kindprozess | Kleine Kind-JVM im Testlauf der Proben, einmal regulär und einmal hart beendet: ihre Methoden stehen bei der Testklasse. Ohne lesbare Trefferdatei: `KIND-UNVOLLSTAENDIG`. `docker` und `keytool`: kein Grund und kein Agent. Archiv, Variable, Datei, Programm und Aufruf von `docker` allein in der Kind-JVM: Änderung trifft; Fehler des Agenten dort: `UNGUELTIG`; volle Trefferdatei: `KIND-UNVOLLSTAENDIG` | Kind-JVM nicht erkannt; Treffer erst am Ende geschrieben; jeder Prozess als Kind-JVM gezählt; je Angabe der Kind-JVM weggelassen | Probe |
| A11 Ablage | Abbruch: keine gültige Aufzeichnung. Datei des Arbeitsbaums im Lauf geändert: ebenso, Datei genannt. Roter Lauf: gültig, rote Klasse `NICHT-BESTANDEN` | Direkt in den Zielpfad geschrieben; Stand nur am Anfang geprüft | Probe |
| A12 Gleicher Stand | Andere Ports und Pfade: gemeinsamer Eingang und Klassen byte-gleich | Pfad nicht ersetzt | Probe |
| A13 Ohne Schalter | Kein Agent, keine Ablage. Der Bericht nennt `Aufzeichnung aus`, mit Schalter `Aufzeichnung an`. Zusammen mit dem Schalter der Abdeckung: Exit 2 vor dem ersten Test | Agent immer angehängt; Angabe fest oder fehlt; beide Agenten zugleich | Probe |
| A14 Gleiche Tests | `make integration-test` mit und ohne Schalter: gleiche Fälle, Häufigkeiten, Ergebnisse, Exit; je Testklasse eine Datei | Listener nicht angemeldet | Integration |
| A15 Stempel | Gültiger Stempel und Schalter: Die Einheit läuft mit Aufzeichnung, `stempel/` bleibt byte-gleich. Ungültiger Stempel und Schalter: ebenso, der Stempel bleibt ungültig | Stempel übernommen; Stempel geschrieben | Probe |
| A16 Kette der Typen | Testklasse benutzt K1, ein Feld von K1 hat den Typ K2, eines von K2 den Typ K3: Ein neues Feld in K3 trifft sie. `kotlin.Metadata` allein geändert: keine Klasse; mit geladener Kotlin-Reflexion trifft es | Kette endet nach einer Stufe; Metadaten immer oder nie gezählt | Probe |
| A17 Zwei Testprozesse | Zwei Prozesse zugleich: getrennte Ablage, jede Testklasse genau einmal, `init` und `einmalig` je Prozess | Beide schreiben in dieselbe Ablage | Probe |
| A18 Benannter Abschnitt | Methode läuft einmal in und einmal außerhalb der benannten Methode: allein die erste trägt den Namen, beide zählen zur Testklasse | Name fehlt; Methode zählt nicht mehr zur Testklasse | Probe |
| A19 Suche | Neue Testmethode oder neue `@Nested`-Klasse in einer Testklasse: allein sie. Eine bei der Suche geladene Klasse ändert ihren Aufbau: betroffen ist, wer nur ihr statisches Feld liest, von ihr erbt, ihr Literal nennt, ihren Namen sucht oder sie als innere oder umgebende Klasse findet; eine unbeteiligte Testklasse nicht. Holt sie im Lauf eine Bibliothek über den Namen: jede | Nennung zählt nicht; Obertypen, innere oder umgebende Klassen zählen nicht; Suche zählt für alle | Probe |
| A20 Initialisierung je Klasse | `K.<clinit>` ruft `H.rechnen()`, `L.<clinit>` liest `K.wert`, `U` erbt von `K`. Testklasse 1 führt eine Methode von K aus, 2 liest allein `K.wert`, 3 allein `L.wert`, 4 erzeugt ein `U`, 5 liest allein ein eigenes statisches Feld von `U`, 6 führt allein eine Methode von `K$Innen` aus, 7 liest allein einen Wert, den `M.<clinit>` über eine Schnittstelle aus `Impl.rechnen()` bildet, 8 benutzt `object B` mit `by lazy`, dessen Initialisierer erst `K` auslöst, 9 nennt nichts davon. Anderer Rumpf von `H.rechnen()`: 1 bis 6 und 8 mit `METHODE`, von `Impl.rechnen()`: 7; 9 nie; in beiden Reihenfolgen | Allein Klassen mit ausgeführter Methode zählen; Ende nach einer Stufe; Obertypen zählen nicht: 5 wird übernommen, denn in 4 läuft der Konstruktor von K; umgebende Klassen zählen nicht; was eine gezählte Methode nennt, zählt nicht; `init` zählt für alle | Probe |
| A21 Name in der Initialisierung | `N.<clinit>` sucht `Z` über einen zusammengesetzten Namen und erzeugt es, ebenso über `ServiceLoader` und über eine gestellte Bibliothek im Paket `kotlin.`, die `loadClass` ruft. Anderer Rumpf dort: jede Testklasse der JVM. In `init` gelesene Ressource, Kindprozess und von der JVM vergeblich gesuchte Klasse: ebenso. `ClassLoader.loadClass` und `URLClassLoader.loadClass` aus einem Projektrumpf in `init`: Exit 2 mit der Methode | Name aus `init` weggelassen; Bibliothek als Laden durch die JVM gewertet; Ressource, Kindprozess oder vergeblicher Name weggelassen; Prüfung auf `loadClass` weggelassen | Probe |
| A22 Allein gefahren | Jede Testklasse aus A20 läuft einmal allein in einer JVM. Ihre Methoden samt `init` und `einmalig` stehen alle in ihrem Eingang aus dem gemeinsamen Lauf | wie A20, die ersten drei: fehlende Methoden, mit Namen | Probe |
| A23 Wirkung nach außen | `P.<clinit>` trägt einen Wert in `Verzeichnis` ein und steht in der Liste. Testklasse 1 löst `P` aus, 2 liest allein `Verzeichnis`. Anderer Rumpf von `P.<clinit>`: beide, in beiden Reihenfolgen | Zeile fehlt | Probe |
| A24 Liste in der Initialisierung | `Q.<clinit>` ruft die gelistete Methode `E.starten()`. Anderer Rumpf von `E.starten()`: jede Testklasse, auch eine, die weder `Q` noch `E` nennt; ebenso ein gelisteter Initialisierer von `by lazy`. Benannte Zeile an einer Initialisierung: ungültige Aufzeichnung mit der Klasse | `init` geht vor; Liste an Initialisierungen übergangen; Name angenommen | Probe |
| B1 Schema | Falscher Spaltentyp im eingecheckten DDL der Persistenz: Vorschau nennt `SCHEMA` mit Tabelle und Datei, und die Klasse, die diese Spalte prüft, ist darunter und im Lauf rot | DDL nicht aufgenommen | Integration |
| B2 Übrige gemeinsame Eingänge | Anderer Digest, andere Datei, auf die die Compose-Datei zeigt, anderes JVM-Argument, andere Systemeigenschaft, anderes Archiv, anderer Aufruf der Einrichtung, andere Umgebung: je der eigene Grund mit Name und Datei. Variable oder Eigenschaft neu gesetzt und entfallen: ebenso. Fremdes Archiv neu oder mit anderen Klassennamen: jede Testklasse. Ressource eines fremden Archivs: wer sie las. Änderung an `gradle.sh` ohne Wirkung auf den Testprozess: keine Klasse. Archiv ohne geladene Klasse geändert, gleiche Klassennamen: keine Klasse | Je Art weggelassen; Datei statt Wirkung gezählt; Datei nicht genannt | Probe |
| B3 Ressourcen | Geänderte Ressource: `RESSOURCE` allein bei den Klassen, die sie lasen, auch über eine `jar:`-Adresse. Eine vergeblich gesuchte Ressource wird angelegt: ebenso. Neuer Diensteintrag eines Projekts: `RESSOURCE` bei allen Klassen, Datei genannt | Ressourcen gemeinsam gezählt; Diensteintrag nicht oder allein bei der lesenden Klasse gezählt; vergebliche Suche nicht verzeichnet | Probe |
| B4 Jeder Grund der Liste | Je Kennung ein Beispiel, genau diese Kennung; der Agentfehler nennt die Klasse, das Testergebnis bleibt | Je Kennung ihre Erkennung entfernt | Probe |
| B5 Kein Auffanggrund | Nicht zuzuordnender Unterschied oder unbekannte Kennung: Exit 2 mit Klasse. Klasse ohne Grund: „wäre übernommen“ | Auffanggrund „sonst“ | Probe |
| B6 Summen | Klasse mit zwei Gründen: bei beiden gezählt, in der Gesamtsumme einmal; Laufzeiten stimmen mit den Zeilen überein | Doppelt in der Gesamtsumme | Probe |
| B7 Ausnahmeliste | Ohne oder mit unbekanntem Grund, ohne Ursache, unbekannte Klasse, abgeschlossener oder fehlender Slice, doppelte Zeile: Exit 2 mit Zeile | Je Prüfung weggelassen | Probe |
| B8 Dateien und Namen | `DATEI` mit Pfad je Weg: Strom, Kanal, `RandomAccessFile`, `Scanner`, XML-Parser des JDK, fremde Bibliothek, Verzeichnisliste, Pfad aus einer Variablen. Datei unter `build/` aus dem Bau: ebenso. Pfad im temporären Verzeichnis, selbst Geschriebenes unter `build/`, Archiv im Cache: kein Grund. Aufgelistete Wurzel der Ressourcen, aufgelistetes Paket der Klassen, selbst geöffnetes Archiv: `RESSOURCE`, sobald sich Namen oder Inhalt ändern. Vergeblich gesuchte Klasse wird angelegt: `AUFBAU`. Geänderter Diensteintrag für JUnit: alle, Datei genannt | Allein Aufrufstellen der Projektklassen erfasst; je Weg nicht erfasst; Archive des Klassenpfads als `DATEI` gezählt | Probe |
| B10 Werte | Ein Geheimnis als Variable, Eigenschaft, Argument der JVM und Argument von `docker`, auch in einer Kind-JVM: in keiner Datei des Laufs und keiner Ausgabe; gleicher Wert ohne Grund, anderer mit Name. Schlüssel allein für den Besitzer lesbar und in keiner Ausgabe; offener Schlüssel: Der Testprozess startet nicht; anderer Schlüssel: `UNGUELTIG` | Wert im Klartext; einfache Prüfsumme; Rechte oder Kennung des Schlüssels nicht geprüft | Probe |
| B11 Wechselnde Werte | Zwei Läufe mit anderem Ordner, Projektnamen, Nummer, Geheimnis, Port und anderer Containerkennung am selben Stand, samt Kind-JVM und Aufruf von `docker`: dieselbe `gemeinsam.tsv`. Ohne je eine Zeile der Liste: verschieden. Anderer Datenbankname: allein `JVM`; anderer Inhalt einer Datei im Ordner des Laufs: allein diese Datei. Fehlerhafte Zeile: Der Testprozess startet nicht und nennt sie | Zeile der Liste weg; Ersatz für den ganzen Wert; Werte nicht an die Kind-JVM gegeben; Ordner des Laufs wie ein temporärer behandelt | Probe |
| B12 Wer liest | Je Weg zwei Testklassen und eine unbeteiligte: Bibliothek mit statischem Feld, Initialisierung im Paket von Kotlin, Programm einer Bibliothek, Protokoll des JDK: jede. `Files.walk` und Aufräumen durch JUnit: allein die lesende. Umgebung als Ganzes aus dem Faden einer Bibliothek: jede; aus Gradle und JUnit: keine. Eigener Klassenlader und `jar:`-Adresse außerhalb des Klassenpfads: die Datei. Jede Zeile „zählt anderswo“ der Tabelle „Nicht gezählt“ hat ihren Fall. | Je Zeile der Tabelle ihre Regel entfernt oder ihre Zählung an der anderen Stelle | Probe |
| B9 Vergleich zweier Stände | Gestellte Stände mit einer geänderten, einer am Stand der Aufzeichnung fehlenden und einer gleichen Methode: genau die erste trifft, die zweite steht mit ihrer Zahl im Bericht | Fehlende Methode übergangen; gleiche Methode gezählt | Probe |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1 bis A12, A16 bis A24, B8, B10, B11; „was vor den Testprozessen … entsteht“: B1, B2 |
| DoD A, zweiter Satz | A14 |
| DoD A, dritter und vierter Satz | A13 |
| DoD B, erster und zweiter Satz | B1 bis B4, B6 bis B9 |
| DoD B, dritter Satz | B5 |
| DoD C | Messbericht, A5, B9 |
| `SPEC-540` Anm. 9 Nr. 1 und 3, Messung der Abdeckung und ihr Agent | `integration-test.sh` weist beide Schalter zugleich ab; A13 |
| `SPEC-513` Anm. 6 Nr. 2, einen Stempel schreibt allein der Lauf seiner Einheit | A15 |

## 4. Trigger

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 freigegeben, nach bestandenem Planreview. Der E2E-Teil des
freigegebenen Umfangs liegt seit demselben Tag in `slice-845`.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Die Nachschau zum [Planreview](../../../reviews/2027-01-01-slice-842-plan-review.md) ist ohne offenen blockierenden
  Befund.
- Kein Slice in `in-progress/` ändert `tools/repo/stempel.sh` oder `tools/repo/integration-test.sh`.

Er wartet auf keine ADR.

**Reihenfolge:** Er nimmt einmalig den nächsten frei werdenden Platz von `wave-004-kern`. Unmittelbar danach folgt dort
`slice-843`. Während er läuft, entstehen die Vorarbeiten aus `slice-843` §3.

**Betriebsart:** Der Slice ändert keinen Eingang der Freigabe für zwei Gruppen. Ohne gültige Freigabe laufen seine
Abschlussläufe seriell; einen Freigabelauf schuldet er nicht.

- Misslingt A10 oder A18, blockiert das den Slice nicht: Er liefert ohne diesen Teil, `KIND-UNVOLLSTAENDIG` gilt für
  jede gestartete JVM, und §7 nennt es als Gegenstand für `slice-845`.
- `in-progress` → `open`, wenn A4, A5 oder A6 sich nicht zuordnen lässt, B1 die rote Klasse nicht nennt oder der
  vollständige Lauf eine Abhängigkeit zeigt, die weder Eingang noch Grund der Liste ist. Dann entscheidet der Architect
  neu.

## 5. Closure-Trigger

Der Messbericht enthält die vollständigen Läufe und die Auswertung der 24 Slices mit Summen je Grund. Review und
Verifikation bestätigen §2. §7 hält den Lerneintrag fest und nennt die Werte, aus denen `slice-843` seine Grenzen
übernimmt.

## 6. Risiken und offene Punkte

- Ein Versuch mit fünf E2E-Klassen kostete 16 % mehr Zeit. Für die Integration ist die Mehrzeit nicht gemessen; sie
  zählt in `slice-843` gegen die Ersparnis. **Ausgang:** eingetreten. Gemessen sind 19 bis 30 % mehr CPU-Zeit, unter
  Last ([Messbericht](../../adr/belege/0070/messbericht-eingang-je-testklasse.md)); `slice-843` rechnet sie gegen.
- Die Änderung an `build-logic/` macht alle Stempel einmal ungültig; der erste Lauf danach fährt jede Einheit.
  **Ausgang:** eingetreten und erledigt. `make gates` und `make integration-test` fuhren jede Einheit, die Stempel sind
  committet.
- Liest ein Aufruf außerhalb der JVM eine Datei des Arbeitsbaums, sieht die Sonde das nicht; ebenso, wenn ein statisches
  Objekt einen Wert behält, den die erste Testklasse außerhalb einer Initialisierung berechnet hat. Die
  Sensor-Beschreibung nennt die Grenze. **Ausgang:** weiter offen, samt dem Programm als Schreiber (§3). `slice-843`
  entscheidet vor der ersten Übernahme.
- Die Sonde greift in Klassen des JDK ein, die Dateien öffnen. Nach einem Wechsel der JDK-Version können die Stellen
  anders heißen; B8 zeigt es. **Ausgang:** entfallen als stilles Risiko. Fehlt eine Stelle, startet der Testprozess
  nicht; kommt ein nativer Aufruf hinzu, wird B12 Dateioperationen rot.
- Agent und Trefferdatei im Kindprozess sind nicht erprobt (§4). **Ausgang:** entfallen. A10 belegt beides mit
  einer echten Kind-JVM.

## 7. Closure-Notiz

**Mutationen.** 157 liefen in Wegwerfkopien am Code von `7cb90dd2c`, 153 sind rot, vier grün. Zelle und Meldung je
Mutation stehen in [`mutationen.tsv`](../../adr/belege/0070/eingang-je-testklasse/mutationen.tsv).

78 liefen einzeln, 79 in elf Sammelläufen mit Mutationen an verschiedenen Stellen. Eine Mutation gilt dort nur als
rot, wenn ihre Zelle mit einer Meldung rot wird, die zu keiner anderen der Gruppe passt. Wo sich zwei verdeckten oder
die Zuordnung offen blieb, lief die Mutation noch einmal allein.

**Grün, Fall fehlt.** Alle vier Mutationen blieben auch allein grün. Der Code ist in allen vier richtig, die Probe
unterscheidet ihn nur nicht vom mutierten. Je zwei Fälle liefern
[slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md) und
[slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); beide führen sie in §2. Die Tabelle hier
ersetzt für `N3-kind` und `N3-adresse` Träger und Grund aus `mutationen.tsv`.

| Mutation | Zelle | Was sie entfernt | Warum die Probe grün bleibt | Fehlender Fall | Träger |
|---|---|---|---|---|---|
| `N5-woerter` | B11 das Muster trifft | Ein Muster ist auch zu weit, wenn es nur einen Teil eines üblichen Werts trifft | jedes geprüfte Muster trifft auch einen ganzen Wert | ein Muster, das nur einen Teil trifft, etwa `ech` in `rechner` | `slice-843` |
| `T-archivinhalt` | A12 Archivinhalt | Von einem Archiv zählt der Inhalt der Einträge | das geänderte Archiv hat einen Eintrag mehr, schon die Namen unterscheiden sich | ein Archiv mit gleichen Namen und anderem Inhalt | `slice-843` |
| `N3-kind` | B12 kind | Ein Archiv auf dem Klassenpfad einer weiteren JVM zählt, das schon vor dem Agenten offen ist | das Kind liest aus dem Archiv der Probe eine Ressource über die `jar:`-Adresse, deshalb zählt es auch ohne die entfernte Stelle | ein Archiv auf dem Klassenpfad des Kindes, aus dem es keine Ressource liest | `slice-845` |
| `N3-adresse` | B12 adresse | Ein Archiv außerhalb des Klassenpfads zählt schon bei seiner `jar:`-Adresse | die Probe öffnet das Archiv beim Lesen neu, und das Öffnen zählt auch | ein Archiv, das beim Lesen über die Adresse schon offen ist | `slice-845` |

**Zu N-10** (weitere JVM und fremde Fäden) sind es vier Mutationen, alle rot:

| Mutation | Zelle | Statt „LeseEins und LeseZwei betroffen“ gefunden |
|---|---|---|
| `N10-irgendeiner` | B12 Faden aus einmaliger Arbeit schrieb | allein LeseEins |
| `N10-irgendeiner2` | B12 Faden der anderen schrieb | allein LeseEins |
| `N10-verlauf` | B12 kind aus einmaliger Arbeit schrieb | allein LeseEins |
| `N10-raf` | B12 RandomAccessFile schrieb | allein LeseEins |

### Messung C

Alle drei Läufe endeten mit Exit 0 und denselben 322 Fällen. Der
[Messbericht](../../adr/belege/0070/messbericht-eingang-je-testklasse.md) nennt Werte und Last.

**Abweichung, angenommen.** §3 verlangt Läufe ohne weiteren schweren Lauf dieses Repositorys. Alle drei hatten solche
neben sich, auch Mutationsläufe und E2E dieses Slice und Probeläufe seiner Verifikation. Die Mehrkosten von 19 bis
30 % CPU-Zeit sind deshalb eine Messung unter Last. Aus der Laufzeit folgt keine Aussage. Unberührt sind der Vergleich
der Fälle und der beiden Reihenfolgen. Eine Wiederholung gibt es in diesem Slice nicht.

### E2E-Läufe an der Closure

Beide Targets liefen nacheinander auf `7cb90dd2c` in einem eigenen Arbeitsbaum; der Stand enthält `main` bis
`971c27a15`. Danach änderte der Zweig allein Dateien unter `docs/` und `harness/sensors/`, kein Testergebnis hängt an
ihnen. `make gates` ist auf `1959effd2` grün; danach kamen allein
Markdown-Dateien unter `docs/` hinzu.

| Target | Zeit am 2027-01-02 | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | 01:28 bis 02:15 | 0 | 518 | 0,006 s | 2860 s |
| `make keycloak-e2e-embedded` | 02:15 bis 02:20 | 0 | 16 | nicht erfasst | 257 s |

- **Betriebsart:** `make e2e-embedded` lief über den Runner (`auto --closure`) in einer Gruppe mit 99 Klassen und 509
  Methoden. Grund nach seiner Ausgabe: „keine Freigabe: kein Freigabelauf“.
- **Limits:** Build höchstens 300 % CPU und 3 GiB, PostgreSQL 200 % und 1 GiB, sechs weitere Grenzen mit je 100 % und
  256 oder 384 MiB. `make keycloak-e2e-embedded` lief mit höchstens 300 % CPU und 6 GiB für den aufrufenden Prozess
  und seine Kinder; die Container fallen nicht darunter.
- **Rechner:** 20 CPU-Kerne, 31 GiB RAM, davon beim Start 13,4 GiB verfügbar.
- **Zeitgleich:** bis 01:40 die Messung C, sonst zwei Mutationsläufe dieses Slice und Läufe anderer Slices. Deren
  Targets und Zeiten sind nicht erfasst.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Die Sonde verträgt beide Reihenfolgen der Testklassen: Der Eingang je Klasse ist gleich.
  Die Proben laufen ohne Docker.
- **Was ging anders als geplant:** Viermal fehlte still ein Eingang: im Review, in der Nachschau, im Nachtrag und in
  der Verifikation. Jede Runde schloss den gefundenen Fall und fand den nächsten.
- **Lerneintrag, neuer Sensor:** Statt Fall für Fall steht jetzt in §3 eine Tabelle aller Dateioperationen des JDK,
  jede erfasst mit Fall oder nicht gezählt mit Grund. Die Probe liest die nativen Aufrufe des gepinnten JDK und wird
  rot, sobald einer fehlt. liegt in: `tools/repo/aufzeichnung-probe.sh` `B12 Dateioperationen` · seit slice-842
- **Folge-Slices:** `slice-843` ergänzt die Fälle zu `N5-woerter` und `T-archivinhalt`, `slice-845` die zu `N3-kind`
  und `N3-adresse`.
- **Hinweise für `slice-843` und `slice-845`:**
  Aufzeichnungen älterer Fassungen der Sonde nicht mit neuen vergleichen.
  Die Grenzen „Programm als Schreiber“ und offener Strom eines anderen (§3) vor der ersten Übernahme entscheiden.
  `PersistenzVertragsfaelleTest` hängt am ganzen Archiv `blf-testing.jar`; Ursache und Vorschlag stehen im Messbericht.
- **Beobachtungs-Register:** `evidence/slice-842.md` in
  [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md) (jetzt 4 Belege)
  und [dod-messung-auf-anderem-weg-erhoben](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/observation.md)
  (jetzt 7).
- **Risiken aus §6:** jedes mit Ausgang in §6. Die drei Paarungen prüft die nächste Welle-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Build-Logik und
Testwerkzeuge. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md), 3 Belege, offen:
  Das ist die Hauptgefahr dieses Gegenstands; A2 bis A10 und B1 bis B3 suchen gezielt nach fehlenden Eingängen.
- [messwert-nahe-an-seiner-grenze](../observations/BEO-ALL/messwert-nahe-an-seiner-grenze/observation.md), 1 Beleg,
  offen: Der Agent braucht Speicher in einem knappen Rahmen; C misst ihn.
- [dod-messung-auf-anderem-weg-erhoben](../observations/BEO-ALL/dod-messung-auf-anderem-weg-erhoben/observation.md),
  6 Belege, offen: §3 legt Gegenstand und Weg der Messung vor dem ersten Lauf fest.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
