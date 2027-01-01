# Slice slice-842: Eingang je Testklasse aufzeichnen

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
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md)

**Berührte Spec-Stellen:** keine geänderte. Der Slice hält `SPEC-540` Anm. 9, `SPEC-542` Anm. 10 und `SPEC-513` Anm. 6
ein.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Lauf von `make integration-test` oder `make e2e-embedded` mit eingeschalteter Aufzeichnung hält je
Testklasse fest, wovon ihr Ergebnis abhängt. Eine Vorschau sagt danach für eine Änderung, welche Klassen laufen müssten
und warum.

**Anlass.** Jede Änderung an einer beteiligten Datei lässt heute die ganze Integrationseinheit und alle E2E-Klassen
laufen. Wie viel davon nötig ist, ist nur hochgerechnet: In der Integration der Persistenz 29 % der Klassenläufe, bei
E2E 65 bis 70 % der Laufzeit, aus 15 von 99 Klassen und 24 Slices. Dieser Slice misst es.

**Kein allgemeiner Zweifel.** Eine Klasse gilt nur als betroffen, wenn ein benannter Eingang sich geändert hat oder ein
Grund der geschlossenen Liste in §3 zutrifft. Alles andere ist ein Fehler des Werkzeugs und endet mit Exit 2.

**Ohne neue ADR zulässig.** Der Schalter ist aus. Kein Pflichtlauf ändert sich, kein Ergebnis wird übernommen, keine
Schwelle sinkt. Aufgezeichnet wird in zusätzlichen Läufen.

**Ausdrücklich NICHT in diesem Slice**

- Kein Test wird übersprungen. Das baut [slice-843](slice-843-unveraenderte-testklassen-uebernehmen.md) nach einer
  eigenen ADR.
- Die Aufzeichnung läuft nicht in jedem Lauf mit.
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 lässt einen Lauf mit Agent nicht als
  Pflichtlauf gelten. Das Einschalten baut [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) nach einer
  kurzen ADR.
- Keine eigene JVM je Testklasse: Sie kostet 5 bis 20 s mehr je E2E-Klasse.
- Kein JaCoCo als Messagent: Seine Messpunkte liegen hinter den Aufrufen. Eine Methode, deren erster Aufruf wirft,
  gilt dort als nicht ausgeführt, und Abweisungen sind ein Hauptgegenstand dieser Tests.
- `make test` zeichnet nichts auf; seine Einheiten sind je Projekt gestempelt.
- Kein Gate in `make gates`: Solange nichts übernommen wird, schützt es nichts. Es kommt mit `slice-843`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Aufzeichnung.** Mit Schalter liegt nach dem Lauf je Testklasse ihr Eingang nach §3 vor, dazu der gemeinsame
      Eingang mit allem, was vor den Testprozessen aus dem Stand entsteht. Fälle, Ergebnisse und Exit sind dieselben wie
      ohne Schalter. Ohne Schalter läuft kein Agent, und nichts wird abgelegt.
- [ ] **B. Vorschau mit Gründen.** Sie nennt je betroffener Klasse die konkrete Methode, Klasse, Ressource oder Tabelle,
      den Aufruf oder den Wert, bei gemeinsamen Eingängen die auslösende Datei, sonst den Grund der Liste. Summen je
      Grund nennen Klassenzahl und Laufzeit. Eine betroffene Klasse ohne Angabe beendet sie mit Exit 2.
- [ ] **C. Messung.** `make integration-test` und `make e2e-embedded` sind vollständig mit Schalter gefahren, je
      einmal in gewohnter und in umgekehrter Reihenfolge der Testklassen, und ausgewertet. Der Messbericht ersetzt die
      Hochrechnung: Rest der Laufzeit je Slice, Anteil jedes Grunds, Mehrkosten an Zeit und Speicher.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Vor dem Review läuft `make e2e-embedded` einmal zusätzlich ohne Schalter, weil der Slice den Start der
      Testprozesse ändert.
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor-Beschreibung und die Zeilen in `harness/README.md` §Sensors sind nachgezogen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/java/openiam/aufzeichnung/` | create | A: Agent, Prüfsummen, Format; B: Vorschau |
| `build-logic/src/main/java/openiam/aufzeichnung/sonde/` | create | A: Sonde und Listener, ohne fremde Abhängigkeit außer JUnit |
| `build-logic/src/main/kotlin/openiam.aufzeichnung.gradle.kts` | create | A: baut das Agent-JAR; hängt es bei gesetzter Eigenschaft `openiam.aufzeichnung` an `durchstichTest`, `keycloakTest`, `ganzerWegTest` und `integrationTest` |
| `tools/repo/gradle.sh` | update | A: reicht `OPENIAM_AUFZEICHNUNG` weiter; zusammen mit `OPENIAM_DURCHSTICH_ABDECKUNG` Exit 2 |
| `tools/repo/durchstich.sh`, `tools/repo/durchstich-keycloak.sh`, `tools/repo/integration-test.sh` | update | A: Dienste, Schema und Einrichtung festhalten, Ablage abschließen; B: Vorschau rufen |
| `tools/repo/aufzeichnung/einmalig.tsv` | create | A: Methoden, deren Arbeit je JVM einmal geschieht, je mit Grund; der Agent öffnet und schließt dort den Abschnitt. Beim Anlegen: Aufbau von `ReferenzStartarchiv`, `LegacyIdentityFixture.archive`, `PersistenzTestumgebung` und `ArchiveTestumgebung` |
| `tools/repo/stempel.sh` | update | A: `integration` fährt mit Schalter jede Einheit und schreibt keinen Stempel |
| `gradle/libs.versions.toml`, `build-logic/build.gradle.kts` | update | A: ASM in der schon geprüften Version 9.10.1 und die Launcher-Schnittstelle von JUnit ausdrücklich erklärt; `verification-metadata.xml` bleibt unverändert |
| `tools/repo/aufzeichnung-probe.sh`, `repo.mk` | create, update | Proben ohne Docker, eigenes Target |
| `tools/repo/aufzeichnung/ausnahmen.tsv` | create | B: dauerhafte Ausnahmen, beim Anlegen leer |
| `messbericht.md` in einem eigenen Ordner unter `docs/plan/adr/belege/` | create | C: Messwerte und Auswertung je Slice |
| `aufzeichnung.md` unter `harness/sensors/`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | create, update | Aufruf, Ablage, Grenze |

**Sonde.** Ein eigener kleiner Agent setzt an den Anfang jeder Methode der Klassen unter `io.github.pt9912.openiam`,
auch der Testquellen, eine Sonde. ASM 9.10.1 steht über `org.jacoco.core` schon mit Prüfsumme im Build; eine neue
Abhängigkeit entsteht nicht. ASM liegt in einem eigenen Klassenlader. Ein Listener wechselt den Abschnitt mit jeder
Testklasse oberster Ebene, `@BeforeAll`, `@AfterAll` und `@Nested` eingeschlossen. Die Testquellen bleiben unverändert
und kennen die Sonde nicht.

| Abschnitt | Inhalt | Zählt für |
|---|---|---|
| `klasse` | Methoden aller Fäden zwischen Beginn und Ende der Testklasse | diese Testklasse |
| `init` | Methoden in einer statischen Initialisierung, auch mittelbar | jede Testklasse der JVM |
| `einmalig` | Arbeit der Methoden aus `einmalig.tsv` und alles außerhalb der Testklassen | jede Testklasse der JVM |

Startet Projektcode ein `java`, bekommt es denselben Agenten und schreibt seine Treffer in eine eingeblendete Datei, die
auch ein hartes Ende übersteht. Sie zählen zur startenden Testklasse. Je Methode hält die Sonde fest, ob sie im Aufbau
der Komposition lief; der Messbericht zeigt damit, wie viel daran hängt.

An Aufrufstellen in Projektklassen hält die Sonde außerdem fest: jeden Pfad, den `java.nio.file.Files`,
`FileInputStream`, `FileReader`, `RandomAccessFile`, `FileChannel` oder die Kotlin-Erweiterungen von `File` und `Path`
lesen oder auflisten, und jeden Namen, der an `Class.forName` oder `ClassLoader.loadClass` geht, samt Ergebnis. Ein
Pfad im Arbeitsbaum außerhalb von `build/` ergibt `DATEI` mit diesem Pfad. Ein vergeblich gesuchter Name zählt als
Eingang; gibt es die Klasse später, ist der Grund `AUFBAU`. Dateien unter `META-INF/services/` und
`junit-platform.properties` aus Projekten des Klassenpfads zählen gemeinsam, weil JUnit und andere fremde Bibliotheken
sie lesen.

**Eingang je Testklasse:** Rumpf jeder ausgeführten Methode ohne Zeilennummern; Aufbau jeder Klasse, die in ihrem
Abschnitt geladen wurde oder die der Rumpf einer von ihr ausgeführten Methode nennt, dazu deren Oberklassen,
Schnittstellen und die in Feldern, Signaturen und Annotationen genannten Projektklassen, fortgesetzt bis nichts
hinzukommt; gelesene Ressourcen und Diensteinträge. Aufbau sind Oberklasse, Schnittstellen, Felder, Signaturen,
Zugriff und Annotationen außer `kotlin.Metadata`. Genannt ist eine Klasse auch als Klassenliteral und in
`invokedynamic`. Klassen, die in `init` oder `einmalig` geladen oder genannt sind, zählen für jede Testklasse der JVM.
Einen Zugriff über den Namen hält die Sonde am Aufruf fest. Konstanten und `inline`-Funktionen stehen im Rumpf des
Aufrufers.

**Gemeinsamer Eingang**, so eng wie bestimmbar:

| Punkt | Gezählt wird | Betroffen und warum |
|---|---|---|
| Build-Rahmen | was beim Testprozess ankommt: Klassenpfad, Argumente, Umgebung; nicht die Build-Datei selbst | alle: Argumente und Umgebung gelten für die ganze JVM, und welcher Wert wen erreicht, ist nicht aufgezeichnet. Eine Änderung ohne Wirkung auf den Testprozess zählt nicht |
| Laufskripte | jeder Aufruf von `docker` und `psql` zur Einrichtung mit Argumenten und Eingabe, ohne Ports und Laufkennungen | alle: Die Einrichtung baut die Datenbank, die jede Testklasse des Targets benutzt |
| Schema und DDL, auch der gemeinsamen Datenbank | das erzeugte Ergebnis je Tabelle | alle: Welche Tabelle eine Testklasse berührt, ist noch nicht aufgezeichnet. Bestimmbar über Zugriffszähler der Datenbank; der Messbericht beziffert, ob sich das lohnt |
| Fremde Bibliotheken | nur Archive, aus denen die JVM eine Klasse lud | alle: Die Sonde setzt nur in Projektklassen an. Im Klassenpfad zählt ein Archiv ohne geladene Klasse nicht |
| Images | je Dienst der Digest | Testklassen, die den Dienst benutzen; die Datenbank benutzen alle |
| JDK, Betriebssystem, Architektur | Version | alle: Jede Testklasse läuft darauf |

Die Vorschau gibt diesen Satz beim Grund mit aus.

**Gründe, geschlossene Liste.** Benannte Änderungen sind `METHODE`, `AUFBAU`, `RESSOURCE`, `SCHEMA`, `EINRICHTUNG`,
`BIBLIOTHEK`, `DIENST`, `JVM` und `UMGEBUNG`, je mit dem geänderten Gegenstand und bei den sieben letzten, soweit aus
einer Datei, mit ihr. Daneben gibt es nur diese Gründe:

| Kennung | Bedeutung | Warum der Eingang nicht bestimmbar ist | Was ihn bestimmbar macht |
|---|---|---|---|
| `NEU` | Die Testklasse hat noch keine Aufzeichnung | Es gab keinen Lauf, der ihn zeigt | ein Lauf |
| `NICHT-BESTANDEN` | Ihr letztes Ergebnis ist nicht `PASS` | Ein abgebrochener Fall führte nicht alles aus | beheben, ein Lauf |
| `UNGUELTIG` | Die Aufzeichnung ist beschädigt oder von anderer Formatversion, oder der Agent konnte eine Klasse nicht lesen | Der gespeicherte Eingang ist unvollständig; die Meldung nennt die Stelle | ein Lauf; bei einem Fehler des Agenten dessen Korrektur |
| `KIND-UNVOLLSTAENDIG` | Ein Kindprozess endete ohne lesbare Trefferdatei | Sein ausgeführter Code ist unbekannt | Agent im Kindprozess |
| `DATEI` | Der Test liest eine Datei des Arbeitsbaums außerhalb des Klassenpfads; der Pfad ist genannt | Die Datei gehört nicht zum Klassenpfad; ihr Inhalt ist nicht in der Aufzeichnung | die Datei als Ressource bereitstellen |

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

**Messung C.** An einem Stand laufen beide Targets vollständig, je einmal ohne Schalter, einmal mit und einmal mit
Schalter in umgekehrter Reihenfolge, ohne weiteren schweren Lauf am Rechner, E2E seriell. Der Lauf der Integration
ohne Schalter fährt jede Einheit; dafür fehlen in seiner Wegwerfkopie die Stempel der Integration. Der Messbericht
nennt Commit, Exit, gesamte Laufzeit, Speicherspitze und fremde Last.

Die Vorschau rechnet dann jeden der 24 Slices der Hochrechnung gegen diese Aufzeichnung. Dafür übersetzt eine
Wegwerfkopie den Stand vor seinem ersten und nach seinem letzten Commit, ohne Testlauf. Geänderte Methoden und
Klassen, die es am Stand der Aufzeichnung nicht mehr gibt, nennt der Bericht je Slice mit ihrer Zahl; sie zählen nicht
als betroffen. Übersteigen sie ein Zehntel der Änderungen eines Slice, steht er getrennt und nicht in der Summe. Für
jeden Slice stehen betroffene Klassen, Laufzeit und die Summe je Grund im Bericht, am Ende die Häufigkeit jedes
Grunds. Ein Grund mit mehr als einem Zehntel der Laufzeit, die ohne ihn entfiele, trägt dort Ursache und Vorschlag zur
Beseitigung.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Trennung | Zwei Testklassen in einer JVM rufen je eine eigene Methode: jede allein bei ihrer Klasse | Abschnitt nicht zurückgesetzt | Probe ohne Docker |
| A2 Abbruch am Anfang | Eine Methode, deren erster Aufruf wirft, ist verzeichnet | Sonde am Ende der Methode | Probe |
| A3 Initialisierung | Klasse 1 initialisiert K, Klasse 2 benutzt K: Methoden in `init`, in beiden Reihenfolgen | Statische Initialisierung nicht gezählt | Probe |
| A4 Erster Zugriff | Wert aus `by lazy` in einem `object`, Aufzählungswerte: Der Code zählt für beide Klassen | Zuordnung allein zur ersten | Probe |
| A5 Geteilte Arbeit | Fünf E2E-Klassen und fünf der Persistenz, allein und gemeinsam gefahren: Jede allein ausgeführte Methode steht gemeinsam bei der Klasse, in `init` oder `einmalig`. Dazu ein voller Lauf jedes Targets mit umgekehrter Reihenfolge der Testklassen: Je Testklasse ist die Vereinigung aus `klasse`, `init` und `einmalig` in beiden Läufen gleich. Jede Abweichung steht im Messbericht; ist sie nicht durch Zeitablauf erklärt, kommt die Methode in `einmalig.tsv` | Ein Eintrag der Liste entfernt | E2E, Integration |
| A6 Fäden | Ein Faden der Klasse zählt zu ihr. Lebt er über ihr Ende hinaus, zählt sein Code für sie und für jede Klasse, in der er noch läuft | Sonde allein für den Testfaden; Zuordnung allein zur laufenden Klasse | Probe |
| A7 `@BeforeAll`, `@Nested` | Zählen zur Klasse oberster Ebene | Abschnitt erst mit dem ersten Fall begonnen | Probe |
| A8 Rumpf | Geänderter Rumpf: andere Prüfsumme allein dieser Methode. Leerzeile: alle gleich. Geänderte Konstante und `inline`-Funktion: andere Prüfsumme beim Aufrufer | Zeilennummern eingerechnet; Konstante allein an ihrer Klasse gezählt | Probe |
| A9 Aufbau | Neues Feld, andere Oberklasse, Signatur oder Annotation, neuer Überschreiber: anderer Aufbau. Reflexion über einen Namen und Aufzählung der Methoden: Änderung am Ziel trifft die Klasse. Zwei Testklassen einer JVM lesen denselben Typ allein über Reflexion, einmal als Klassenliteral, einmal über den Namen: Ein neues Feld oder eine andere Annotation trifft beide, in beiden Reihenfolgen | Je Angabe weggelassen; Aufbau allein bei der ladenden Testklasse gezählt | Probe |
| A10 Kindprozess | Kind-JVM hart beendet: ihre Methoden stehen bei der Testklasse. `docker` und `keytool` erzeugen keinen Eintrag | Treffer erst am Ende geschrieben; jeder Prozess als Kind-JVM gezählt | Probe |
| A11 Ablage | Abbruch: keine gültige Aufzeichnung. Datei des Arbeitsbaums im Lauf geändert: ebenso, Datei genannt. Roter Lauf: gültig, rote Klasse `NICHT-BESTANDEN` | Direkt in den Zielpfad geschrieben; Stand nur am Anfang geprüft | Probe |
| A12 Gleicher Stand | Andere Ports und Pfade: gemeinsamer Eingang und Klassen byte-gleich | Pfad nicht ersetzt | Probe |
| A13 Ohne Schalter | Kein Agent, keine Ablage. Zusammen mit dem Schalter der Abdeckung: Exit 2 vor dem ersten Test | Agent immer angehängt; beide Agenten zugleich | Probe |
| A14 Gleiche Tests | Beide Targets mit und ohne Schalter: gleiche Fälle, Häufigkeiten, Ergebnisse, Exit; je Testklasse eine Datei | Listener nicht angemeldet | Integration, E2E |
| A15 Zwei Testprozesse | Zwei Prozesse zugleich: getrennte Ablage, jede Testklasse genau einmal, `init` und `einmalig` je Prozess | Beide schreiben in dieselbe Ablage | Probe |
| A16 Stempel | Gültiger Stempel und Schalter: Die Einheit läuft mit Aufzeichnung, `stempel/` bleibt byte-gleich. Ungültiger Stempel und Schalter: ebenso, der Stempel bleibt ungültig | Stempel übernommen; Stempel geschrieben | Probe |
| B1 Schema | Falscher Spaltentyp in `PostgresSchema`: Vorschau nennt `SCHEMA` mit Tabelle und Datei, und `PostgresSchemaDurchstichTest` ist darunter und im Lauf rot | Erzeugtes Schema nicht aufgenommen | E2E |
| B2 Übrige gemeinsame Eingänge | Anderer Digest, anderes JVM-Argument, anderes Archiv, anderer Aufruf der Einrichtung, andere Umgebung: je der eigene Grund mit Wert und Datei. Änderung an `gradle.sh` ohne Wirkung auf den Testprozess: keine Klasse. Archiv ohne geladene Klasse geändert: keine Klasse | Je Art weggelassen; Datei statt Wirkung gezählt; Datei nicht genannt | Probe |
| B3 Ressourcen | Geänderte Ressource und neuer Diensteintrag: `RESSOURCE` allein bei den Klassen, die sie lasen | Ressourcen gemeinsam gezählt; `ServiceLoader` nicht erfasst | Probe |
| B4 Jeder Grund der Liste | Je Kennung ein Beispiel, genau diese Kennung; der Agentfehler nennt die Klasse, das Testergebnis bleibt | Je Kennung ihre Erkennung entfernt | Probe |
| B5 Kein Auffanggrund | Nicht zuzuordnender Unterschied oder unbekannte Kennung: Exit 2 mit Klasse. Klasse ohne Grund: „wäre übernommen“ | Auffanggrund „sonst“ | Probe |
| B6 Summen | Klasse mit zwei Gründen: bei beiden gezählt, in der Gesamtsumme einmal; Laufzeiten stimmen mit den Zeilen überein | Doppelt in der Gesamtsumme | Probe |
| B7 Ausnahmeliste | Ohne oder mit unbekanntem Grund, ohne Ursache, unbekannte Klasse, abgeschlossener oder fehlender Slice, entfallener Grund: Exit 2 mit Zeile | Je Prüfung weggelassen | Probe |
| B8 Dateien und Namen | Pfad aus einer Variablen im Arbeitsbaum: `DATEI` mit Pfad; Pfad im temporären Verzeichnis: kein Grund. Vergeblich gesuchte Klasse wird angelegt: `AUFBAU`. Geänderter Diensteintrag für JUnit: alle, Datei genannt | Je Art nicht erfasst | Probe |
| B9 Vergleich zweier Stände | Gestellte Stände mit einer geänderten, einer am Stand der Aufzeichnung fehlenden und einer gleichen Methode: genau die erste trifft, die zweite steht mit ihrer Zahl im Bericht | Fehlende Methode übergangen; gleiche Methode gezählt | Probe |

**Satztabelle.**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | A1 bis A12, A15, B8; „was vor den Testprozessen … entsteht“: B1, B2 |
| DoD A, zweiter Satz | A14 |
| DoD A, dritter Satz | A13 |
| DoD B, erster und zweiter Satz | B1 bis B4, B6 bis B9 |
| DoD B, dritter Satz | B5 |
| DoD C | Messbericht, A5, B9 |
| `SPEC-540` Anm. 9 Nr. 1 und 3, Messung der Abdeckung und ihr Agent | `gradle.sh` weist beide Schalter zugleich ab; eigene Zeile in A13 |
| `SPEC-513` Anm. 6 Nr. 2, einen Stempel schreibt allein der Lauf seiner Einheit | A16 |
| Fitness Function der [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) | vorhandener Abgleich je Lauf, unverändert |

## 4. Trigger

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 freigegeben, nach bestandenem Planreview.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Die Nachschau zum [Planreview](../../../reviews/2027-01-01-slice-842-plan-review.md) ist ohne offenen blockierenden
  Befund.
- Kein Slice in `in-progress/` ändert `tools/repo/durchstich*.sh`, `tools/repo/gradle.sh`,
  `tools/repo/stempel.sh` oder `tools/repo/integration-test.sh`.

Er wartet auf keine ADR.

**Reihenfolge:** Er nimmt einmalig den nächsten frei werdenden Platz von `wave-004-kern`, vor
[slice-833](slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) und vor
[slice-841](slice-841-freigabe-und-erzeugtes-ddl-im-embedded-lauf-behalten.md). Beide ändern Eingänge der Freigabe für
zwei Gruppen. Deshalb fährt allein `slice-841`, unmittelbar danach, den Freigabelauf für beide; die Abschlussläufe
dieses Slice laufen bis dahin seriell.

- `in-progress` → `next`, wenn A4, A5 oder A6 sich nicht zuordnen lässt. Der Slice liefert dann allein die Integration.
- `in-progress` → `open`, wenn B1 die rote Klasse nicht nennt oder der vollständige Lauf eine Abhängigkeit zeigt, die
  weder Eingang noch Grund der Liste ist. Dann entscheidet der Architect neu.

## 5. Closure-Trigger

Der Messbericht enthält beide vollständigen Läufe und die Auswertung der 24 Slices mit Summen je Grund. Review und
Verifikation bestätigen §2. §7 hält den Lerneintrag fest und nennt die Werte, aus denen `slice-843` seine Grenzen
übernimmt.

## 6. Risiken und offene Punkte

- Der Versuch mit fünf E2E-Klassen kostete 16 % mehr Zeit. Für die ganze Suite und den Speicher ist nichts gemessen.
  **Ausgang:** offen bis zur Closure.
- Agent und Trefferdatei im Kindprozess sind nicht erprobt. Misslingt es, tragen zwei E2E-Klassen den Grund
  `KIND-UNVOLLSTAENDIG`, zusammen 22 von 1.858 s. **Ausgang:** offen bis zur Closure.
- Bei E2E bleibt der Rest hoch, weil fast jede Klasse die ganze Komposition aufbaut. Ob sich das Überspringen dort
  lohnt, zeigt erst die Messung. **Ausgang:** offen bis zur Closure.
- Die Änderung an `build-logic/` macht alle Stempel einmal ungültig; der erste Lauf danach fährt jede Einheit.
  **Ausgang:** offen bis zur Closure.
- Liest eine fremde Bibliothek eine Datei des Arbeitsbaums über einen übergebenen Pfad, sieht die Sonde das nicht.
  Die Sensor-Beschreibung nennt die Grenze. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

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
