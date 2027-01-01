# Review-Report: slice-842 — 2027-01-01

**Review-Art:** Plan, vor dem Bau.

**Gegenstand:** neuer Plan slice-842 samt Roadmap, auf `6c10d2f2c` mit der Planung von slice-841; dazu der technische
Schnitt des Architect.

**Skill:** `.harness/skills/reviewer.md` @ Version 19
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- `SPEC-513` Anm. 6, `SPEC-540` Anm. 9, `SPEC-542` Anm. 10,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md)
- Findings aus dem Entwurfsreview zu feinen Stempeln vom selben Tag, hier „E-F-…“
- `stempel.sh`, `integration-test.sh`, `durchstich.sh`, `durchstich-abdeckung.sh`, `build-logic/`, Testquellen

Gelesen, nicht gebaut. Kein Gradle-, Gate-, Integrations- oder E2E-Lauf.

---

## Findings

| # | Kategorie | Befund |
|---|---|---|
| F-1 | MEDIUM | Der Aufbau einer Klasse zählt für die Testklasse, die sie lädt. Eine JVM lädt jede Klasse nur einmal. Eine spätere Testklasse, die denselben Typ nur über Reflexion benutzt, verliert ihn. |
| F-2 | MEDIUM | Der Grund `DATEI` ist nicht erkennbar: Nach seiner eigenen Begründung sieht die Sonde solche Zugriffe nicht. §6 nimmt Dateizugriffe und vergeblich gesuchte Klassen als Grenze ohne Spur hin. Damit fehlen Eingänge still, entgegen „Alles andere … endet mit Exit 2“. Ressourcen, die fremder Code liest, fehlen ebenfalls. |
| F-3 | MEDIUM | Arbeit, die nur die erste Testklasse leistet, prüft A5 an zehn nicht benannten Klassen. Der Weg der Kennzeichnung fehlt: Ruft eine Testhilfe die Sonde auf, braucht sie diese auch ohne Schalter. Die geteilten Testumgebungen der Integration stehen nicht in der Dateitabelle. |
| F-4 | MEDIUM | `make integration-test` mit Schalter übernimmt Einheiten mit gültigem Stempel und zeichnet dann nichts auf. Fährt es eine Einheit, schreibt es ihren Stempel, obwohl ein Lauf mit Agent kein Pflichtlauf ist. Die Satztabelle verweist dafür auf das Review, eine Zelle fehlt. |
| F-5 | MEDIUM | Offen ist, welche zwei Stände die Vorschau vergleicht und woher sie für die 24 abgeschlossenen Slices die geänderten Methoden nimmt. DoD C ist so nicht nachrechenbar. |
| F-6 | MEDIUM | In der Tabelle der gemeinsamen Eingänge steht fünfmal „alle“ ohne Begründung. Der Nutzer verlangt sie für jeden Lauf ohne nachgewiesene Abhängigkeit. |
| F-7 | LOW | Der Agent benutzt ASM direkt, erklärt ist allein `org.jacoco.core`. Katalog und Build-Datei von `build-logic` fehlen in der Dateitabelle. |

### Szenario und Ersatztext

**F-1.** Mehrere E2E-Klassen registrieren dieselben Testtypen. Die Registratur liest Felder und Annotationen; eine
Methode des Typs läuft dabei nicht. Ändert sich eine Annotation am Typ, nennt die Vorschau allein die Testklasse, die
zuerst lief. Die Methode, die den Typ nennt, ist unverändert.

- §3, „Eingang je Testklasse“: „Aufbau jeder Klasse, die in ihrem Abschnitt geladen wurde oder die der Rumpf einer von
  ihr ausgeführten Methode nennt, dazu deren Oberklassen, Schnittstellen und die in Feldern, Signaturen und Annotationen
  genannten Projektklassen, fortgesetzt bis nichts hinzukommt. Genannt ist eine Klasse auch als Klassenliteral und in
  `invokedynamic`. Klassen, die in `init` oder `einmalig` geladen oder genannt sind, zählen für jede Testklasse der JVM.
  Einen Zugriff über den Namen hält die Sonde am Aufruf fest (F-2).“
- A9, Zusatz: „Zwei Testklassen einer JVM lesen denselben Typ allein über Reflexion, einmal als Klassenliteral, einmal
  über den Namen: Ein neues Feld oder eine andere Annotation trifft beide, in beiden Reihenfolgen.“ Mutation: „Aufbau
  allein bei der ladenden Testklasse gezählt“.

**F-2.** Ein Test liest künftig eine Datei über einen berechneten Pfad. Sie ändert sich, und die Vorschau sagt „wäre
übernommen“. Die Sonde instrumentiert ohnehin Aufrufstellen für Ressourcen und Prozesse; dieselbe Technik deckt den
Fall ab.

- §3, nach dem Absatz zu Kindprozessen: „An Aufrufstellen in Projektklassen hält die Sonde außerdem fest: jeden Pfad,
  den `java.nio.file.Files`, `FileInputStream`, `FileReader`, `RandomAccessFile`, `FileChannel` oder die
  Kotlin-Erweiterungen von `File` und `Path` lesen oder auflisten, und jeden Namen, der an `Class.forName` oder
  `ClassLoader.loadClass` geht, samt Ergebnis. Ein Pfad im Arbeitsbaum außerhalb von `build/` ergibt `DATEI` mit diesem
  Pfad. Ein vergeblich gesuchter Name zählt als Eingang; gibt es die Klasse später, ist der Grund `AUFBAU`. Dateien
  unter `META-INF/services/` und `junit-platform.properties` aus Projekten des Klassenpfads zählen gemeinsam, weil JUnit
  und andere fremde Bibliotheken sie lesen.“
- Zeile `DATEI`, Ursache: „Die Datei gehört nicht zum Klassenpfad; ihr Inhalt ist nicht in der Aufzeichnung.“
- Neue Zelle B8: „Pfad aus einer Variablen im Arbeitsbaum: `DATEI` mit Pfad; Pfad im temporären Verzeichnis: kein
  Grund. Vergeblich gesuchte Klasse wird angelegt: `AUFBAU`. Geänderter Diensteintrag für JUnit: alle, Datei genannt.“
  Mutation: „Je Art nicht erfasst“.
- §6, letzter Punkt: „Liest eine fremde Bibliothek eine Datei des Arbeitsbaums über einen übergebenen Pfad, sieht die
  Sonde das nicht. Die Sensor-Beschreibung nennt die Grenze.“

**F-3.** Eine statische Ablage, die die erste Testklasse füllt, verbirgt den füllenden Code vor allen folgenden. Trifft
das eine Klasse außerhalb der zehn, fällt es nicht auf. slice-841 führt genau so eine Ablage ein.

- Dateitabelle: Zeile `ReferenzStartarchiv.kt` ersetzen durch „`tools/repo/aufzeichnung/einmalig.tsv` | create | A:
  Methoden, deren Arbeit je JVM einmal geschieht, je mit Grund; der Agent öffnet und schließt dort den Abschnitt. Beim
  Anlegen: Aufbau von `ReferenzStartarchiv`, `LegacyIdentityFixture.archive`, `PersistenzTestumgebung` und
  `ArchiveTestumgebung`“. Die Testquellen bleiben unverändert und kennen die Sonde nicht.
- A5, Zusatz: „Dazu ein voller Lauf jedes Targets mit umgekehrter Reihenfolge der Testklassen: Je Testklasse ist die
  Vereinigung aus `klasse`, `init` und `einmalig` in beiden Läufen gleich. Jede Abweichung steht im Messbericht; ist sie
  nicht durch Zeitablauf erklärt, kommt die Methode in `einmalig.tsv`.“ Mutation: „Ein Eintrag der Liste entfernt“.
- „Messung C“, erster Satz: „… je einmal ohne Schalter, einmal mit und einmal mit Schalter in umgekehrter Reihenfolge“.
- B8 in slice-841: „Eintrag in `einmalig.tsv` fehlt“ als Mutation.

**F-4.** Am gemessenen Stand sind die Stempel gültig. Der Messlauf meldet alle Einheiten als übernommen, der Messbericht
bleibt für die Integration leer.

- §3, Dateitabelle: „`tools/repo/stempel.sh` | update | A: `integration` fährt mit Schalter jede Einheit und schreibt
  keinen Stempel“.
- Neue Zelle A16: „Gültiger Stempel und Schalter: Die Einheit läuft mit Aufzeichnung, `stempel/` bleibt byte-gleich.
  Ungültiger Stempel und Schalter: ebenso, der Stempel bleibt ungültig.“ Mutationen: „Stempel übernommen“, „Stempel
  geschrieben“. Teststufe: Probe.
- Satztabelle, Zeile `SPEC-513` Anm. 6 Nr. 2: „A16“.

**F-5.** Der Vergleich zweier Aufzeichnungen braucht zwei volle Läufe je Slice, also 48 je Target. Das ist nicht
gemeint, aber der Plan nennt keinen anderen Weg.

- §3, vor der Messung: „**Vergleich.** Die Vorschau erhält eine Aufzeichnung und zwei Stände, je als übersetzte Klassen
  und Ressourcen mit ihrem erzeugten Schema. Sie bildet für beide dieselben Prüfsummen und wendet den Unterschied auf
  die Aufzeichnung an. Nach einem Lauf mit Schalter ist der erste Stand der Kopf der vorigen Aufzeichnung, der zweite
  der laufende. Einrichtung und Umgebung vergleicht sie allein zwischen zwei Aufzeichnungen.“
- „Messung C“: „Für jeden der 24 Slices übersetzt eine Wegwerfkopie den Stand vor seinem ersten und nach seinem letzten
  Commit, ohne Testlauf. Geänderte Methoden und Klassen, die es am Stand der Aufzeichnung nicht mehr gibt, nennt der
  Bericht je Slice mit ihrer Zahl; sie zählen nicht als betroffen. Übersteigen sie ein Zehntel der Änderungen eines
  Slice, steht er getrennt und nicht in der Summe.“

**F-6.** Ersatz der letzten Spalte durch „Betroffen und warum“:

| Punkt | Betroffen und warum |
|---|---|
| Build-Rahmen | alle: Argumente und Umgebung gelten für die ganze JVM, und welcher Wert wen erreicht, ist nicht aufgezeichnet. Eine Änderung ohne Wirkung auf den Testprozess zählt nicht |
| Laufskripte | alle: Die Einrichtung baut die Datenbank, die jede Testklasse des Targets benutzt |
| Schema und DDL | alle: Welche Tabelle eine Testklasse berührt, ist noch nicht aufgezeichnet. Bestimmbar über Zugriffszähler der Datenbank; der Messbericht beziffert, ob sich das lohnt |
| Fremde Bibliotheken | alle: Die Sonde setzt nur in Projektklassen an. Im Klassenpfad zählt ein Archiv ohne geladene Klasse nicht |
| Images | Testklassen, die den Dienst benutzen; die Datenbank benutzen alle |
| JDK, Betriebssystem, Architektur | alle: Jede Testklasse läuft darauf |

Die Vorschau gibt diesen Satz beim Grund mit aus. B2, Zusatz: „Archiv ohne geladene Klasse geändert: keine Klasse.“

**F-7.** Dateitabelle: „`gradle/libs.versions.toml`, `build-logic/build.gradle.kts` | update | A: ASM in der schon
geprüften Version 9.10.1 und die Launcher-Schnittstelle von JUnit ausdrücklich erklärt; `verification-metadata.xml`
bleibt unverändert“.

## Antworten auf die Prüffragen

**Eingang vollständig?** Noch nicht, siehe F-1 bis F-3. Zu den früheren Findings:

| Früher | Stand |
|---|---|
| E-F-1, Schema vor den Tests | geschlossen: gemeinsamer Eingang und B1 mit `PostgresSchemaDurchstichTest` |
| E-F-4, weitere JVMs | geschlossen: Agent im Kind, sonst `KIND-UNVOLLSTAENDIG` |
| E-F-6, Stand während des Laufs | geschlossen: A11, A15 |
| E-F-8, `kotlin_module` | geschlossen: Allein gelesene Ressourcen zählen |
| E-F-9, Auswahl je Methode | geschlossen: Der Eingang ist je ausgeführter Methode |

**Gründe geschlossen?** Ja. Jede Kennung hat Bedeutung, Ursache und Abhilfe, B5 verbietet den Auffanggrund.
Ein verstecktes „sonst“ steckte allein im unbegründeten „alle“ (F-6) und in der stillen Grenze (F-2).

**Ohne neue ADR zulässig?** Ja, mit F-4. Schalter aus, kein Pflichtlauf, kein Ergebnis übernommen, keine Schwelle
berührt. [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5
verbietet nur, den Lauf als Pflichtlauf zu zählen.

**Zellen und Messung.** A1 bis A4, A6 bis A15 und B1 bis B7 sind entscheidbar. C ist nach F-3 und F-5 mit drei
Läufen je Target messbar.

**Agent mit ASM.** Zulässig. `build-logic/` liegt außerhalb der Architekturregeln und enthält mit der Auswertung der
Abdeckung schon ein Java-Werkzeug. ASM 9.10.1 steht samt `asm-commons` und `asm-tree` mit Prüfsumme im Build. Der
Grund gegen JaCoCo trägt.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| `kotlin.Metadata` außerhalb des Aufbaus | ohne Befund: Der Hauptcode prüft nur, ob die Annotation vorhanden ist; `kotlin-reflect` benutzt er nicht |
| Konstanten, `inline`, neue Überschreiber, Fäden über das Klassenende | ohne Befund: A6, A8, A9 |
| Abbruch am Methodenanfang | ohne Befund: A2 |
| Beide Agenten zugleich | ohne Befund: Exit 2 |
| Platz in der Roadmap | ohne Befund: einmalige Ausnahme, mit slice-841 auf demselben Platz |

## Verdikt

**Nicht bestanden, nach Korrektur annehmbar.** F-1 bis F-6 vor dem Start beheben, F-7 gleich mit. Die Richtung stimmt;
Mechanismus und Schnitt bleiben. Danach genügt eine Nachschau auf diese Stellen.

## Nachtrag: Nachschau am 2027-01-01

Geprüft ist der überarbeitete Plan allein zu F-1 bis F-7, zu B9 und zur Startbedingung. Gelesen, nicht gebaut.

| Befund | Stand |
|---|---|
| F-1 | geschlossen: Der Aufbau zählt auch für genannte Klassen; A9 prüft zwei Testklassen in beiden Reihenfolgen |
| F-2 | geschlossen: Dateizugriffe und Laden über den Namen sind erfasst, `DATEI` nennt den Pfad, B8; Restgrenze in §6 |
| F-3 | geschlossen: `einmalig.tsv`, Testquellen unverändert, voller Lauf in umgekehrter Reihenfolge in A5 und DoD C |
| F-4 | geschlossen: `stempel.sh` in der Dateitabelle, A16. Der Vergleichslauf ohne Schalter hätte gültige Stempel übernommen; der Plan nennt jetzt die Wegwerfkopie ohne Stempel der Integration |
| F-5 | geschlossen: zwei Stände und Weg für die 24 Slices sind festgelegt |
| F-6 | geschlossen: jede Zeile begründet, wen sie betrifft; die Vorschau gibt den Satz aus |
| F-7 | geschlossen |

**B9:** entscheidbar. Sie unterscheidet geänderte, fehlende und gleiche Methoden, und jede Mutation macht sie rot.

**Startbedingung:** passend, weil der Slice `stempel.sh` ändert. Kein Plan in `in-progress/` nennt am geprüften Stand
eines der vier Skripte.

**Im selben Zug berichtigt:** Die Satztabelle verwies für die Abweisung beider Schalter auf A13, dort fehlte die Probe.

**Verdikt: bestanden.** Kein offener blockierender Befund.
