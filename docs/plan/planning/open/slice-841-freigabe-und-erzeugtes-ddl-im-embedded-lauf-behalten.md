# Slice slice-841: Freigabe und erzeugtes DDL im Embedded-Lauf behalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-019-pruefregeln-und-pruefwerkzeuge` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) ·
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) ·
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

**Berührte Spec-Stellen:** `SPEC-542` Anm. 10 Nr. 1, „Ausführung von `make e2e-embedded`“ und „Freigabe für zwei
Gruppen“ a), b) und d). Der Slice baut sie und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Runner fährt `make e2e-embedded` auch nach dem Abmelden mit zwei Gruppen, solange die Eingänge der
Freigabe gleich sind, und jeder Testprozess erzeugt gleiches DDL nur einmal.

**Anlass.** Der [Runner](../../adr/belege/0241/embedded.py) legt die Freigabe für zwei Gruppen unter `XDG_RUNTIME_DIR`
ab. Dieses Verzeichnis löscht das System beim Abmelden. Nach `SPEC-542` a) gilt die Freigabe bis zum Systemstart, wenn
die übrigen Eingänge gleich bleiben. Drei Läufe am 2027-01-01 meldeten `keine Freigabe` und brauchten seriell 3.020,
3.715 und 4.282 s, unter fremder Last. Am Stand dieser Läufe hatte sich mit `slice-827` zudem `tools/repo/gradle.sh`
geändert; auch eine erhaltene Freigabe hätte dort nicht gegolten. Mit zwei Gruppen waren es am 2026-12-31 und
2027-01-01 zwischen 1.007 und 1.227 s. Ein Lauf auf `1ce453386` startete den Schemagenerator 231-mal, zweimal davon
für die gemeinsame Datenbank. Von den 219 Aufrufen von `schema generate` in den Tests haben 164 einen im selben
Prozess schon benutzten Schlüssel, bei zwei Gruppen 144 bis 154
([Planreview](../../../reviews/2027-01-01-slice-841-plan-review.md), Zählung am Quelltext).

**Ausdrücklich NICHT in diesem Slice**

- Kein Test fällt weg, wechselt die Stufe oder wird übersprungen, und keine Pflicht zu einem Lauf ändert sich. Ein
  gemeinsamer Lauf mehrerer Slices, feinere Stempel und eine eigene Teststufe brauchen je eine angenommene ADR.
- Keine Ablage des erzeugten DDL über das Ende des Testprozesses hinaus und keine gemeinsame Ablage beider Gruppen. Nach
  `SPEC-542` hat jede Gruppe getrennte schreibbare Testdaten, und jeder Lauf soll den Generator weiter selbst benutzen.
- Keine Wiederverwendung bei `schema migrate`. Diese Aufrufe haben mehrere Ein- und Ausgaben und Berichte, die ihre
  Fälle prüfen; ihre Zahl ist klein.
- Keine Änderung an `tools/repo/durchstich-schema.sh`: Die gemeinsame Datenbank entsteht in jedem Lauf neu, und ihre
  zwei Generatorstarts braucht die Messprüfung des Runners.
- Keine engere Bindung der Freigabe: `SPEC-542` a) nennt die Eingänge als ganze Dateien. §3 begründet je Eingang, was
  er für Speicher und CPU bedeutet, und benennt die Entscheidung dazu.
- Sperre, Buchungen und Warteliste bleiben unter `XDG_RUNTIME_DIR`. Sie gehören zu lebenden Prozessen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Freigabe.** Sie übersteht das Abmelden und gilt weiter nur am selben Rechner, im selben Systemstart und bei
      gleichen übrigen Eingängen nach `SPEC-542` a).
- [ ] **B. Erzeugtes DDL.** Die Hilfen der E2E benutzen das Ergebnis von `schema generate` im selben Testprozess wieder.
      Der Schlüssel umfasst das neutrale Schema, das Image des Generators mit Digest und die Argumente seines Aufrufs.
      Ändert sich eines davon, erzeugt der Generator neu.
- [ ] **C. Messung und neue Freigabe.** Generatorstarts und Laufzeit sind nach §3 mit dem früheren Lauf
      verglichen. Die sortierte Liste der bestandenen Fälle ist in beiden Läufen des Freigabelaufs gleich und
      weicht vom früheren Lauf nur um im Messbericht erklärte Fälle ab. Ein neuer Freigabelauf am Übernahmestand
      endet mit Exit 0.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün; `startprobe.py` Exit 0. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre
      Meldung.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure` und läuft mit zwei Gruppen. §7 nennt Exit, Commit, Rechnerprofil,
      Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] Bauanleitung, Sensor und Messbericht sind nachgezogen. Die Bauanleitung und `.claude/commands/implement-slice.md`
      verlangen: Ändert ein Slice einen Eingang der Freigabe, fährt er nach dem letzten Merge von `main`
      `embedded.py qualify` vor seinen Abschlussläufen.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste Welle-Closure prüft die
      drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0241/embedded.py` | update | A: Ort von `PROFILE`, Anlegen des Verzeichnisses nur für den eigenen Benutzer |
| `docs/plan/adr/belege/0241/startprobe.py` | update | A: Fälle A1 bis A6 |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/GeneratedDdl.kt` | create | B: Schlüssel und Ablage im Speicher; neben `EmbeddedResultCheck.kt`, damit `make test` sie ohne Docker prüft |
| `GeneratedDdlTest.kt` im selben Verzeichnis | create | B: Fälle B1 bis B6 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/DerivedSchemaProbe.kt` | update | B: `generatePostgresDdl` benutzt die Ablage, `runSchemaGenerator` bleibt ohne sie |
| `docs/plan/adr/belege/0241/messbericht.md` | update | C: neuer Abschnitt, ältere bleiben |
| `dienstmessungen-841.tsv` neben dem Messbericht | create | C: Messwerte je Dienst zum Freigabelauf |
| `docs/developer/bauen-und-testen.md` | update | A: Ort der Freigabe, Verhalten beim Abmelden, Freigabelauf bei geändertem Eingang |
| `.claude/commands/implement-slice.md` | update | A: Freigabelauf bei geändertem Eingang |
| `einmalig-e2e.tsv` aus `slice-845` | update | B: die Methode, die die Ablage füllt |
| `harness/sensors/durchstich.md` | update | A und B: Freigabe über das Abmelden, Wiederverwendung und ihre Grenze |

**A.** Die Freigabe liegt unter `$XDG_STATE_HOME/adr239-host/embedded.proof`; ohne gesetzten Wert gilt
`~/.local/state`. Den Systemstart bindet weiter der Eintrag `boot` mit der Kennung des Kernels. Sie ist je Rechner und
Start eindeutig, auch wenn mehrere Rechner dasselbe Benutzerverzeichnis benutzen. Eine Freigabe am bisherigen Ort liest
der Runner nicht.

**B.** Die Ablage ist eine Abbildung im Speicher des Testprozesses. Jede Gruppe hat ihren eigenen Prozess und damit ihre
eigene. Der Schlüssel enthält die Werte selbst und keine Prüfsumme. Auch bei einem Treffer stehen `schema.yaml` und
`schema.sql` im Arbeitsverzeichnis des Aufrufers, weil Fälle sie von dort lesen. Alle Aufrufer von
`generatePostgresDdl` bleiben unverändert.

**C. Ablauf der Messung**, alle Läufe ohne zeitgleiches E2E-Target und ohne weiteren schweren Lauf am Rechner:

1. Vorher: der vorhandene serielle Lauf auf `1ce453386` mit 231 Starts, seiner Fallliste und seiner Laufzeit.
2. Nachher: der Freigabelauf `embedded.py qualify` am Übernahmestand, in einem frischen Arbeitsbaum ohne `build/`. Seine
   serielle Kontrolle ist der Vergleich zu 1, sein Lauf mit zwei Gruppen der Wert für den Alltag.
3. Der Messbericht nennt je Lauf Commit, Exit, Zahl der Dateien unter `build/e2e/embedded/durchstichTest/generators/`,
   Laufzeit, Wartezeit, Zahl und SHA-256 der sortierten Fallliste und die fremde Last, zu 2 je Testprozess Aufrufe,
   verschiedene Schlüssel und Starts von `schema migrate`. Die Zahl der Starts ist der Beleg der Wirkung, weil die
   Laufzeit von der Last abhängt.

**Eingänge der Freigabe nach Wirkung.** „Unmittelbar“ heißt: Eine Änderung kann Speicher, CPU oder Trennung der Gruppen
verändern. „Vorsorglich“ heißt: Die Datei ist ganz gebunden, obwohl nur ein Teil oder nichts davon so wirkt.

| Eingang | Bindung | Begründung |
|---|---|---|
| CPU-Kapazität, nutzbarer RAM, Grenzen der Gruppen | unmittelbar | Sie bestimmen, ob zwei Gruppen Platz haben |
| Systemstart | vorsorglich | Ein Neustart kann Kernel und Docker wechseln; gleiche Versionen vorausgesetzt ändert er nichts |
| Befehl des Targets, `durchstich.sh` | unmittelbar | Startet die Umgebungen und Gruppen und setzt ihre Grenzen |
| `durchstich-schema.sh` | unmittelbar | Setzt Speicher und CPU des Generators; seine SQL-Teile wirken nicht |
| `compose.yaml`, `compose-archive.yaml` | unmittelbar | Images, Grenzen und Ports der Dienste |
| `gradle.properties` | unmittelbar | Speicher des Gradle-Prozesses |
| `gradle.sh` | vorsorglich, größter Teil | Nur der Aufruf für die E2E und seine JVM-Werte wirken. `slice-827` änderte allein die Ablage der Vorabversionen und hob die Freigabe trotzdem auf |
| `referenzanwendung/build.gradle.kts` | vorsorglich, größter Teil | Zahl der Testprozesse und Werte von `durchstichTest` wirken; Abhängigkeiten und andere Tasks nur über den Umfang der Übersetzung |
| `openiam.library.gradle.kts` | vorsorglich | Übersetzung und Voreinstellungen der Test-Tasks; sie wirken allein, soweit sie `durchstichTest` erreichen |
| `e2e-lauf.sh` | vorsorglich | Schreibt den Laufnachweis |
| `EmbeddedInventory.kt`, `EmbeddedResultCheck.kt` | vorsorglich | Auswahl und Abgleich der Fälle; beides prüft jeder Lauf selbst |
| `budget.py`, `embedded.py` | unmittelbar, teils vorsorglich | Grenzen, Buchung und Überwachung wirken; Meldungen und Ablageorte nicht |
| Dateien des Quellsatzes `durchstich` mit `"docker"` oder `openiam.embedded` | unmittelbar | Starten Dienste und Generatoren mit ihren Grenzen oder richten die Gruppe ein |

Die meisten Änderungen vom 2026-12-30 und 2026-12-31 gehören zum Bau der zwei Gruppen selbst. Aus dem übrigen Betrieb
kommen Änderungen vor allem an `gradle.sh` und der Build-Datei der Referenzanwendung. Gerade diese zwei sind
größtenteils vorsorglich gebunden.

**Offene Entscheidung, nicht Teil dieses Slice.** Die Freigabe könnte statt dieser Dateien die wirksamen Werte binden:
Zahl und Speicher der Testprozesse, Argumente des Gradle-Aufrufs und der JVM, Grenzen und Images der Dienste.
`e2e-lauf.sh`, `EmbeddedInventory.kt` und `EmbeddedResultCheck.kt` fielen weg. Das verlangt eine Änderung der
`SPEC-542` Anm. 10 Nr. 1 a); der Architect prüft, ob auch eine ADR nötig ist. **Vorschlag:** entscheiden, sobald die
Freigabe nach diesem Slice ein zweites Mal durch eine Änderung ohne Wirkung auf diese Werte verfällt; der Runner nennt
die Datei in der Zeile `Profil`. Messort ist §7 des Slice, der sie ändert.

| Fall | Probe und Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|
| A1 Abmelden | Freigabe liegt vor, `XDG_RUNTIME_DIR` wird gelöscht und neu angelegt, das Modul neu geladen: zwei Gruppen. `HOME`, `XDG_STATE_HOME` und `XDG_RUNTIME_DIR` zeigen in A1, A4 und A5 auf ein Wegwerfverzeichnis; die Freigabe des Rechners bleibt unberührt | `PROFILE` wieder unter `XDG_RUNTIME_DIR` | `startprobe.py` |
| A2 Systemstart und Rechner | Gleiche Freigabe, andere Startkennung: eine Gruppe, Grund `boot` | `boot` aus `profile` entfernt | `startprobe.py` |
| A3 Übrige Eingänge | Je einzeln anders: CPU, RAM, Grenzen, Befehl des Targets, jede Datei aus `BOUND`, jede Dienstdatei. Eine Gruppe, Abweichung genannt (vorhandene Fälle am neuen Ort) | Je Eingang aus `profile` entfernt | `startprobe.py` |
| A4 Ort | `XDG_STATE_HOME` gesetzt; nicht gesetzt; leer. Die Freigabe liegt am genannten Ort, ihr Verzeichnis mit Rechten 0700 | Vorgabewert fest; Rechte nicht gesetzt | `startprobe.py` |
| A5 Alter Ort | Gültige Datei allein am bisherigen Ort: eine Gruppe, Grund `kein Freigabelauf` | Rückgriff auf den alten Ort | `startprobe.py` |
| A6 Erlöschen | Verstoß im Lauf und neuer Freigabelauf löschen die Freigabe am neuen Ort (vorhandene Fälle) | Löschen am alten Ort | `startprobe.py` |
| B1 Gleicher Aufruf | Zwei Aufrufe mit gleichem Schema, Image und gleichen Argumenten in zwei Verzeichnissen: ein Generatorstart, gleicher Text, `schema.yaml` und `schema.sql` in beiden | Ablage nie benutzt; Dateien bei einem Treffer nicht geschrieben | Unit |
| B2 Anderes Schema | Ein Byte anders: zweiter Start, eigenes Ergebnis | Schlüssel ohne Schema | Unit |
| B3 Anderes Image | Allein der Digest anders: zweiter Start | Schlüssel ohne Image; Schlüssel allein mit dem Namen | Unit |
| B4 Anderer Aufruf | Ein Argument fehlt, eines ist anders, zwei sind vertauscht: je ein Start | Schlüssel ohne Argumente; Argumente als Menge | Unit |
| B5 Gescheiterter Aufruf | Erster Aufruf endet mit Exit außer 0: der Fall scheitert mit dem Protokoll des Generators, der nächste Aufruf startet erneut | Fehlschlag oder leerer Text abgelegt | Unit |
| B6 Gleichzeitiger Aufruf | Zwei Fäden mit gleichem Schlüssel: ein Start, beide erhalten den Text | Prüfen und Ablegen getrennt | Unit |
| B7 Migration | `schema migrate` startet den Generator immer. Je Testprozess schreibt die Hilfe ins Protokoll: Aufrufe, verschiedene Schlüssel, Starts von `schema migrate`. In jedem Lauf ist die Zahl der Dateien unter `generators/` gleich 2 für die gemeinsame Datenbank plus der Summe aus verschiedenen Schlüsseln und Starts von `schema migrate` aller Prozesse | Ablage in `runSchemaGenerator` | E2E, beide Läufe des Freigabelaufs |
| B8 Eingang je Testklasse | Zwei Testklassen mit gleichem Schlüssel: Nach der Aufzeichnung aus `slice-845` zählt der Code, der den Generator startet, für beide, in beiden Reihenfolgen | Eintrag in `einmalig-e2e.tsv` fehlt | Probe ohne Docker |
| C1 Gleiche Fälle | Serielle Kontrolle und zwei Gruppen haben dieselbe sortierte Fallliste; gegen die Liste auf `1ce453386` nennt der Messbericht jeden abweichenden Fall mit dem Slice, der ihn geändert hat | entfällt, Messung | E2E |
| C2 Freigabelauf | `qualify` mit Exit 0, kein Speicherabbruch, Spitze je Einheit im Messbericht; der nächste `auto`-Lauf meldet `Freigabe` | entfällt, Messung | E2E |
| C3 Auswahl mit zwei Gruppen | Nach dem Freigabelauf je ein Lauf mit Auswahl von einer und von mehreren Klassen in zwei Gruppen: jede ausgewählte läuft genau einmal, Abgleich vollständig, kein Speicherabbruch | Klasse in beiden Gruppen | E2E |

**Satztabelle.** Die DoD-Sätze A, B und C und die Sätze der `SPEC-542` Anm. 10 Nr. 1, die der Slice berührt:

| Satz | Ausgang |
|---|---|
| DoD A; a) „solange CPU-Kapazität, nutzbarer RAM, Systemstart und Grenzen … gleich sind und jede Datei gleich ist“ | A1, A2, A3 |
| a) „Er nennt die Abweichung“ | A2, A3, A5 |
| b) Erlöschen bei Verstoß; d) neuer Freigabelauf ersetzt die Freigabe | A6 |
| c) Kontrolle nach anderem Fehler, d) Ende ohne Wirkung, e) Speicher | vorhandene Fälle der `startprobe.py`, unverändert |
| DoD B, erster Satz | B1, B6, B7, B8 |
| DoD B, zweiter und dritter Satz | B2, B3, B4; B5 für den gescheiterten Aufruf |
| „Jede Gruppe hat … getrennte schreibbare Testdaten“ | Ablage im Prozess der Gruppe; das Review prüft, dass sie keine Datei außerhalb des Arbeitsverzeichnisses schreibt |
| DoD C; „ein Freigabelauf am selben sauberen Stand: eine Abbruchprobe, ein Lauf mit zwei Gruppen und eine serielle Kontrolle mit gleichen Fällen“ | C1, C2; C3 für die Auswahl |
| Fitness Function der [ADR-0241](../../adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) | vorhandene Fälle der `startprobe.py` und Abgleich je Lauf, unverändert; die Messung des Schemagenerators verlangt weiter mindestens zwei Starts |

**Ein Freigabelauf genügt.** Runner und `DerivedSchemaProbe.kt` gehören beide zu den Eingängen der Freigabe. Deshalb
liefert der Slice A und B zusammen. Reihenfolge am Ende: Review, letztes Einbeziehen von `main`, `make gates`, Stempel
einchecken, `qualify`, danach die Abschlussläufe. Ändert sich bis dahin ein Eingang nach `SPEC-542` a), läuft
`qualify` erneut.

## 4. Trigger

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 freigegeben. Am selben Tag hat er
[slice-843](slice-843-unveraenderte-testklassen-uebernehmen.md) davor gesetzt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Das unabhängige Planreview ist bestanden
  ([Nachschau](../../../reviews/2027-01-01-slice-841-843-844-plan-review.md), erfüllt).
- `slice-843` liegt in `done/`, ebenso [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md), mit Lieferung
  oder als entfallen. Ohne Lieferung entfällt C3.
- [slice-845](slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) liegt in `done/` oder ist nach `open/` zurückgegangen;
  dann entfallen B8 und die Zeile `einmalig-e2e.tsv` in §3.
- Kein Slice in `in-progress/` ändert den Runner, `startprobe.py` oder `DerivedSchemaProbe.kt`.

**Reihenfolge:** Er folgt nach Entscheidung des Nutzers vom 2027-01-01 auf `slice-843` und `slice-844`, auf demselben
Platz von `wave-004-kern`, vor [slice-833](slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md). Hängt
`slice-843` oder `slice-844` an einer ADR oder Baufreigabe, rückt er nicht von selbst vor; das entscheidet der Nutzer.
Sein Freigabelauf gilt auch für `slice-844` und `slice-845`. Bis dahin laufen die E2E-Läufe seriell, solange
keine Freigabe gilt. Ein Slice, dessen Zweig diesen Stand noch nicht enthält, läuft weiter seriell; er
übernimmt `main` vor seinem Abschlusslauf. Ändert ein späterer Slice einen Eingang der Freigabe, etwa die Build-Datei
der Referenzanwendung, fährt er selbst einen neuen Freigabelauf.

- `in-progress` → `next`, wenn B7 zeigt, dass ein Aufruf mit schon benutztem Schlüssel den Generator erneut startet.
- `in-progress` → `open`, wenn der Freigabelauf an der Speichergrenze endet und der Nutzer über einen höheren Wert als
  nach `SPEC-542` e) entscheiden muss.

## 5. Closure-Trigger

Die Freigabe liegt auf dem Rechner am neuen Ort, und der Abschlusslauf von `make e2e-embedded` lief mit zwei Gruppen.
Der Messbericht führt beide Seiten des Vergleichs. Review und Verifikation bestätigen §2, §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Startprobe stellt das Abmelden nach. Beim ersten echten Abmelden könnte ein weiterer Gegenstand unter
  `XDG_RUNTIME_DIR` fehlen. Die nächste Anmeldung zeigt es an der Zeile `Profil`. **Ausgang:** offen bis zur Closure.
- Die Übersetzung im Freigabelauf nutzte am 2026-12-31 die Grenze von 3 GiB aus, rund 300 MiB blieben. Der Quelltext
  ist seitdem gewachsen. **Ausgang:** offen bis zur Closure.
- Weniger Generatorstarts zeigen einen Fehler, der nur bei vielen gleichzeitigen Generatoren auftritt, seltener.
  Grenzen und Überwachung je Start bleiben. **Ausgang:** offen bis zur Closure.
- Verbietet eine spätere Entscheidung die Ausgabe von `test` im Klassenpfad der E2E, zieht `GeneratedDdl.kt` mit den
  übrigen geteilten Hilfen um. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert den lokalen Runner und eine
Testhilfe. Eine feinere Teilung trägt keine eigene Regel.

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [messwert-nahe-an-seiner-grenze](../observations/BEO-ALL/messwert-nahe-an-seiner-grenze/observation.md), 1 Beleg,
  offen: Risiko zur Übersetzung in §6.
- [eingang-eines-stempels-fehlt](../observations/BEO-ALL/eingang-eines-stempels-fehlt/observation.md), 3 Belege, offen:
  Dieselbe Klasse droht dem Schlüssel; B2 bis B4 nehmen je einen Teil heraus.
- [verwaister-platz-sperrt-jeden-weiteren-lauf](../observations/BEO-ALL/verwaister-platz-sperrt-jeden-weiteren-lauf/observation.md),
  1 Beleg, offen: Buchungen bleiben deshalb unter `XDG_RUNTIME_DIR` und überstehen das Abmelden nicht.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
