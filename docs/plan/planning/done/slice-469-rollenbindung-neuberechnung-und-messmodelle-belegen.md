# Slice slice-469: Rollenbindung, Neuberechnung und Messmodelle belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 c) und e) (1), `SPEC-386` Nr. 6, `SPEC-453` Nr. 1,
`SPEC-387` Nr. 9 b), `SPEC-511`, `SPEC-512`, `SPEC-538`, `SPEC-539`, `SPEC-542` Anm. 10 Nr. 6 und 7.

**Verantwortlich:** Codex · Zweig: `slice-469`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Referenzanwendung belegt Rollen- und Standbindung, Worker-Aufbau und eingebettete Messmodelle
mit regulären Unit-Fällen. Die Untergrenze der Referenzanwendung steigt auf 80 % nach `SPEC-539`.

Die Komposition bindet weiterhin die produktiven Rollen-, Modell- und Zielquellen. Validiert werden nur
Anreicherung und Projektion im gebundenen Lesestand, Worker-Konfigurationsgrenzen, die ungebundene Zugriffslesesicht
und die erzeugten Modellpakete. Für aktive Autorisierung, Sperren, Katalogaktivierung, laufende Worker und
Adapterwirkung gelten die bestehenden fachlichen und nativen Träger aus §3. Weitere Module liegen außerhalb dieses
Referenzschnitts. Der [Wellen-Closure-Trigger](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt)
prüft die übrigen Module und die Matrix separat.

## 2. Definition of Done

- [x] Die Rollenquelle erhält dieselbe Lesetransaktion, Mandantenkennung, Identität und entweder die Aufrufzeit
      oder die Uhrzeit bei fehlendem Aufruf. Der defensive interne Fall ohne Identität leert auch vorbefüllte Rollen
      ohne Beobachtung von Quelle oder Uhr. Das übrige Anfrageobjekt bleibt gleich. Die Rechteprojektion erhält
      Modellstand, Attribute je Typ und Zielversion je Mandant, auch Ziele ohne aktives Modell.
- [x] Die lokale Worker-Factory akzeptiert die Vorgaben und die kleinste geprüfte gültige Konfiguration. Fadenzahl
      0 und Nullwartezeit werden einzeln abgewiesen. Der gültige Worker wird vor dem Start geschlossen. Im normalen
      Profil ohne registrierten Zugriff meldet `accessReads()` `PORT_NOT_CONFIGURED` vor einer Verbindungsleihe.
- [x] Die unveränderten Kontroll- und Folgemodellbytes enthalten die fest erwarteten Eingaben ihrer Prüffälle.
      Der produktive Kandidatenprüfer liefert mit registriertem Snapshot die vollständigen erwarteten Fallberichte
      ohne Inhaltsfehler. Kennung, Version und der unabhängig berechnete SHA-256 stimmen mit dem Paketkopf überein.
- [x] `make test` belegt die zehn Fälle auf JDK 21 und 25. `make coverage-check` belegt mindestens 80 % Zeilen
      aus Unit-Tests, und die fällige Untergrenze steht in Konfiguration und Spezifikation. `make spec-abdeckung`
      erzeugt die Matrix ohne Befund. Änderungen der Testbindung stehen im Sensorindex und der Sensorbeschreibung.
- [x] `make gates` und der Stempelabgleich sind für den Lieferstand belegt. Bei fehlenden oder ungültigen
      Integrations- oder Generatorstempeln fährt `make integration-test` nach bestehender Bindung.
- [x] `make e2e-embedded` und `make keycloak-e2e-embedded` laufen je einmal und nacheinander nach dem letzten
      Abgleich mit `main` und vor dem Merge nach `main`. §7 nennt den Laufstand, Exit 0 und die Berichte aus §5.
      Weitere Eingangsänderungen lösen die Wiederholung nach `SPEC-542` aus.
- [x] Reviewer und Verifier prüfen in getrennten Kontexten und verankern ihre Berichte in `docs/reviews/`.
      §7 enthält den Lerneintrag, den Ausgang der Registersichtung und je Risiko einen belegten Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Die Kotlin-Zeilen der Dateitabelle sind relativ zu
`referenzanwendung/src/{main,test}/kotlin/io/github/pt9912/openiam/referenzanwendung/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `main` · `ReferencePolicyRoles.kt` | neu | Internes Rollenanreichern mit derselben Rollenquelle (`SPEC-388` Nr. 1 e) (1)). |
| `main` · `ReferenceRecalculationRights.kt` | update | Interne gemeinsame Projektion aus bestehender Modell- und Zielquelle (`SPEC-386` Nr. 6, `SPEC-453` Nr. 1). |
| `main` · `komposition/Basiskomposition.kt` | update | Die Komposition übergibt die produktiven Quellen und denselben Lesestand an die beiden internen Funktionen. |
| `main` · `BlfModelMeasurement.kt` | update | Zustandsfreie Erzeugung derselben Paketbytes im vorhandenen Companion, mit interner Sichtbarkeit für den Generator. |
| `test` · `ReferencePolicyRolesTest.kt` | neu | Drei Fälle zu Zeitvorrang, gebundener Uhr und fehlender aufgelöster Identität. |
| `test` · `ReferenceRecalculationRightsTest.kt` | neu | Drei Fälle zu modellgebundenen Ständen, Zielversion ohne Modell und leerer Projektion im ungebundenen Mandanten. |
| `test` · `KompositionsStartTest.kt` | update | Je ein Fall zu den Factory-Grenzen (`SPEC-511`, `SPEC-512`) und zum ungebundenen Zugriff. |
| `test` · `BlfModelMeasurementTest.kt` | neu | Kontroll- und Folgemodell mit produktivem Parser und Kandidatenprüfer (`SPEC-388` Nr. 1 c), `SPEC-387` Nr. 9 b)). |
| `harness/README.md` §Sensors, `make test`, und `harness/sensors/test.md` §Testbindung der Referenzkomposition | update | Testbindung und beobachtete Grenzen der neuen regulären Fälle erfassen. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` | update | `referenzanwendung` 80 in gepinnter Untergrenze, `SPEC-539` und Historie. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Stempel ausschließlich aus den gültigen Läufen. |
| Wellenplan und Roadmap | update | Modulfolge und belegten Abdeckungsstand verankern. |
| `docs/reviews/`, Beobachtungs-Register | ergänzen | Getrennte Berichte und fällige Evidence verankern. |

### Satz- und Zustandsmatrix

| Eingang und Gegenstand | Orakel der regulären Fälle | Träger und Reichweite |
|---|---|---|
| Rollenquelle · Identität mit Aufrufzeit, Identität einer vertretenen Person ohne Aufruf, fehlende Identität mit vorbefüllter Liste | Beide Identitätspfade übergeben dieselbe Transaktion und genau Mandant und Identität, mit vorhandener Aufrufzeit ohne Uhrzugriff oder genau einem Uhrzugriff. Ohne Identität bleiben Uhr und Quelle unberührt, die Rollenliste wird leer. Vergleich der gesamten Anfrage. | `SPEC-388` Nr. 1 e) (1), Anreicherung vor der Policy. Gültigkeitsintervalle, tatsächliche Entscheidung und Datenbanklesestand bleiben beim Access-Vertrag und `TenantPolicyGraphDurchstichTest`. |
| Stände der Neuberechnung · Modell und zwei Ziele, kein Modell bei konfiguriertem Ziel, Mandant ohne beide | Je ein Modell- und Zielzugriff im selben Lesestand und Mandanten. Das Orakel zählt und bindet beide Zugriffe ohne Reihenfolgevorgabe. Stand und Attribute je Typ sowie Zielkennung und Version sind genau gebunden. Ohne Modell bleibt das Ziel erhalten. Im ungebundenen Mandanten sind beide Teile leer. | `SPEC-386` Nr. 6, Eingaben für den Versionsvergleich. `SPEC-453` Nr. 1, Mandantenzuordnung. Sperre, Wiederholung, Modellwechsel und Zielwirkung tragen `ModelRecalculationPostgresTest`, `BetreibergebundenesKeycloakZielTest` und `KeycloakDurchstichTest`. |
| Worker · Vorgaben, ein Faden mit 1 ms, null Fäden, `Duration.ZERO` bei gültigem jeweils anderem Argument | Gültige Fabriken schließen vor dem Start ohne Leihe. Ungültige Werte werden einzeln mit `IllegalArgumentException` abgewiesen. | `SPEC-511` und `SPEC-512`, untere Grenzen beim Aufbau. Laufende Threads, Wartezeit und Auftragswirkung belegen `RecalculationWorkerTest` und der Neuberechnungsdurchstich. |
| Zugriffslesesicht · lokales Profil ohne Registrierung | `accessReads()` meldet `PORT_NOT_CONFIGURED` vor der ersten Leihe. | Fehlende Bindung am öffentlichen Einstieg. Den registrierten Pfad trägt `AccessReadDurchstichTest`. |
| Messpakete · `messung-kontrollmodell` und `messung-folgemodell`, beide `1.0.0` | Feste Paketdaten und unabhängig berechneter SHA-256 stimmen mit dem geparsten Kopf überein. Die Lesefälle tragen `x_display_name` mit `Vorname1 Familie1` bzw. `Anderer Name`. Leere Inhaltsfehler und vollständiger Bericht: `anlage` und `richtiger_name` je `ALLOW`, `anderer_name` `DENY`, je `passed`. | Fachliche Herkunft `SPEC-388` Nr. 1 c) und `SPEC-387` Nr. 9 b). Die Unit-Fälle belegen die konkreten Pakete. Fehlerbreite und Formregeln aller Kandidaten trägt der Compilervertrag. `ModelRecalculationPostgresTest` trägt Aktivierung und Wirkung am Bestand. |
| Unit-Ziel, Sperrklinke und E2E-Auslöser | Gemessener Zähler gegen Nenner, dazu Untergrenze in der Konfiguration und in `SPEC-539`. Pflichtläufe auf dem abgeglichenen Stand belegen die Änderung unter `referenzanwendung/`. | `SPEC-538`, `SPEC-539`, `SPEC-542` Anm. 10 Nr. 6 und 7. Bericht und konkrete JUnit-Sätze statt Prüfung durch einen Unit-Fall. |

Der Reviewer prüft unveränderte Standardbindung, Aufrufreihenfolge und die Aussagegrenze jedes Tags.
Der Verifier verwendet getrennte Prüfläufe. Gezielte Abweichungen an Testdaten und Orakeln können
Aufrufzeit und Uhr vertauschen, eine Zielversion ändern, eine ungültige Wartezeit als gültig behandeln oder
eine Fallwirkung im erwarteten Paketbericht abändern. §7 nennt für die tatsächlich gefahrenen Proben Soll und Ist.

### Vorabmessung und Zielrest

| Stand | Gedeckte Unit-Zeilen | Untergrenze beim Lauf | Rest bis 80 % |
|---|---:|---:|---:|
| Technischer Stand von Slice 468 `7a94687d6` | 924/1.212 (76,2 %) | 75 % | 46 |
| Lauf auf `7a94687d6` mit Rollen-, Stand- und Worker-Fällen | 947/1.218 (77,7 %) | 75 % | 28 |
| Gemeinsamer Lauf auf `7a94687d6` mit `rollen-worker-messmodell.diff` | 982/1.218 (80,6 %) | 75 % | 0 |

`make coverage-check spec-abdeckung` endete im gemeinsamen Lauf am 16.12.2026 um 13:49:15 MEZ mit Exit 0.
`kombiniert-unit-ende.tsv`, `kombiniert-unit.log` und der Diff liegen im ignorierten Messbelegordner
`referenz-rollen-modell-messung-7a94687d6`. Der Lauf weist bestandene Unit-Tasks für JDK 21 und 25, 470/749 Zweige,
2.353 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und 0 Befunde aus. Der Diff enthält vier Haupt- und vier
Testdateien. Zehn Fälle sind in den Testdateien an `@Test` abzählbar. Gegenüber dem technischen Ausgang steigen der
Zähler um 58 und der Nenner um sechs. Ab 975 gedeckten Zeilen gilt das Ziel für diesen Nenner als erreicht.
Die größte Fünfergrenze unter dem Messwert beträgt 80 %. §7 nennt den bestätigten Lieferwert.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 468](../done/slice-468-audit-cli-brokerbindung-und-schemaprojektion-belegen.md) liegt auf veröffentlichtem
`main` in `done/`. Sein technischer Stand ist `7a94687d6`. Die kombinierte Vorabmessung aus §3 erreicht 80 %.
Der Referenz-Modulplatz nach [Welle 011 §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. Der Pfadabgleich
umfasst die acht Kotlin-Dateien und die gemeinsamen Nachweise.

**Rückführungen**

- `in-progress` → `next`, falls der Nachweis eine neue öffentliche Testoption oder einen Eingriff in native
  Wirkung braucht.
- `in-progress` → `open`, falls der Modulplatz belegt ist oder der zusammengeführte Stand das Unit-Ziel verfehlt.

## 5. Closure-Trigger

Die drei Lieferpunkte sind am zusammengeführten Stand mit regulären Unit-Fällen, Untergrenze 80 %, Vollgate, Matrix,
gültigen Stempeln, getrenntem Review und separater Verifikation belegt. §7 enthält die E2E-Quittungen je Target und
bezeichnet die nativen `TenantPolicyGraphDurchstichTest`, `ModelRecalculationPostgresTest`, `AccessReadDurchstichTest`,
`BetreibergebundenesKeycloakZielTest` und `KeycloakDurchstichTest` im jeweiligen JUnit-Satz. Lerneintrag,
Registersichtung und Risikoausgänge liegen vor.

## 6. Risiken und offene Punkte

- Die interne Trennung verändert Bindung oder Auswertungsreihenfolge einer Quelle. Review und die bestehenden
  Durchstiche prüfen die Produktpfade. **Ausgang** · bei Closure eintragen.
- Ein Tag oder Paketorakel beansprucht mehr als die beobachtete Bindung oder den tatsächlichen Fallbericht.
  Review und Verifier prüfen die Satzmatrix. **Ausgang** · bei Closure eintragen.
- Nach dem Zusammenführen ändern sich Messzähler oder Nenner. Der reguläre Lieferlauf prüft 80 % als fällige
  Untergrenze. **Ausgang** · bei Closure am gültigen Messstand festhalten.

## 7. Closure-Notiz

**Lieferung.** Drei Rollenfälle prüfen je Anfrage den gebundenen Mandanten, die Transaktion und Identität,
den Vorrang der Aufrufzeit sowie die Uhr bei einer Frage über eine vertretene Person. Ohne aufgelöste Identität
leert die interne Projektion die vorbefüllte Rollenliste ohne Zugriff auf Quelle oder Uhr. Das Orakel beobachtet
allein diese Projektion. Die drei Neuberechnungsfälle prüfen Modellstand, Attribute je Typ und Zielversion je
Mandant. Ein konfiguriertes Ziel bleibt ohne aktives Modell erhalten. Die Standprobe zählt je einen Modell- und
Zielzugriff im selben Lesestand. Worker-Aufbau und Zugriffslesesicht belegen Grenzwerte und den Ausgang vor
Verbindungsleihe. Die geparsten Eingaben der beiden Messmodelle tragen feste Sollwerte, und der produktive
Kandidatenprüfer meldet die drei erwarteten Fallwirkungen ohne Inhaltsfehler.

**Messung.** Anspruch auf veröffentlichtem `484e042c2`. Der reguläre Nachlauf auf
`34590bd1ce3fb5880eaa9830643e57316ef08d03` endete am 16.12.2026 um 13:58:31 MEZ mit Exit 0
(`technik-unit-ende.tsv`). Je JDK 21 und 25 bestanden die zehn neuen Unit-Fälle. `technik-unit.log` belegt
982/1.218 Zeilen (80,6 %), 470/749 Zweige, 80 % Untergrenze und 2.353 Fälle mit Kennung, 504 Festlegungen
ohne Nachweis und 0 Befunde. Gegenüber dem Technikstand von Slice 468 `7a94687d6` steigen Zähler und Nenner
um 58 und sechs. Für das [80-%-Ziel](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt) sind
975 Zeilen nötig. Die Referenzanwendung liegt sieben gedeckte Zeilen über der Zielmarke. `SPEC-539`,
Spezifikationshistorie und Gate-Konfiguration führen 80 % für das Modul. Der technische Kandidat
`ae435def0` übernimmt Matrix und echte Stempel des Nachlaufs bei unveränderten Quell- und Testdateien.

### Prüfbelege

- [Review](../../../reviews/2026-12-16-slice-469-abschluss-review.md) · F-1 bis F-3 auf `ae435def0` geschlossen.
- [Unabhängige Verifikation](../../../reviews/2026-12-16-slice-469-abschluss-verifikation.md)
  · technische DoD auf `ae435def0` bestätigt.
- `make gates` · `ae435def0`, 14:03:38 MEZ, Exit 0 (`technik-gates-ende.tsv`). `technik-gates.log` belegt
  gültige Selbstprobe und Stempel.
- Lieferstand und Gate-Prüfmarker · Pre-Push prüft Gate-Marker und Inhalts-Hash am finalen Liefercommit.

| E2E-Target | Commit, Ende und Exit | Native Prüfberichte |
|---|---|---|
| `make e2e-embedded` | Exit 0 auf `ae435def0` um 14:10:03 MEZ | 172 bestandene Fälle |
| `make keycloak-e2e-embedded` | Exit 0 auf `ae435def0` um 14:12:48 MEZ | 12 Keycloak-Fälle und 1 ganzer Weg bestanden |

Die Laufbelege stehen in `e2e-exits.tsv`, den drei `*-lauf.tsv`, `e2e-junit.tsv` und `e2e-referenz-junit.tsv`.
Im jeweiligen Satz tragen die Originaldateien den Präfix `TEST-io.github.pt9912.openiam.referenzanwendung.`
vor dem Klassennamen und die Endung `.xml`. Das Archiv hält fünf Prüfberichte mit `e2e-`-Präfix fest.

- `e2e-TenantPolicyGraphDurchstichTest.xml` · `ae435def0`, 5 bestanden. Produktive Rollenentscheidung und PostgreSQL.
- `e2e-ModelRecalculationPostgresTest.xml` · `ae435def0`, 8 bestanden. Aktivierung und Neuberechnungswirkung.
- `e2e-AccessReadDurchstichTest.xml` · `ae435def0`, 3 bestanden. Registrierter Zugriffslesepfad.
- `e2e-BetreibergebundenesKeycloakZielTest.xml` · `ae435def0`, 2 bestanden. Tatsächlicher gebundener Betreiberstand.
- `e2e-KeycloakDurchstichTest.xml` · `ae435def0`, 12 bestanden. Zielwirkung mit laufendem Connector.

### Gegenproben

Die isolierte Prüfkopie verwendet `ae435def0`. Die vier Varianten betreffen allein Testwerte und die
Assertions im Testquellsatz. `make test` endete um 14:05:11 MEZ mit dem erwarteten Exit 2 (`orakel-ende.tsv`).
Auf beiden JDKs blieben die zehn regulären Fälle grün und die vier Proben wurden rot.
Belege sind `orakel-test.log` und die JUnit-Sätze für `test` und `testJdk25`.

| JUnit-Suite | Gezielte Abweichung im Unit-Test | Beobachtung auf JDK 21 und 25 |
|---|---|---|
| `ReferencePolicyRolesTest` | Die erwartete Ersatzzeit ist 09:31 UTC statt 09:30 UTC. | Die Assertion meldet die tatsächlich gelesene Ersatzzeit 09:30 UTC. |
| `ReferenceRecalculationRightsTest` | Die erwartete Version von `archiv-portal` ist 8 statt 7. | Die Assertion meldet die tatsächlich projizierte Version 7. |
| `KompositionsStartTest` | Das Abweisungsorakel erhält den gültigen Worker mit einem Faden und 1 ms. | Die erwartete Ausnahme bleibt aus. |
| `BlfModelMeasurementTest` | Der erwartete Anlagefall nennt `DENY/passed=false`. | Der tatsächliche Bericht für `anlage` lautet `ALLOW/passed=true`. |

### Risikoausgänge zu §6

- **Quellbindung und Auswertungsreihenfolge · entfallen.** F-2 hält die Bindung an je einen
  Zugriff im identischen Lesestand fest. Review und native Läufe tragen die tatsächliche Produktbindung.
- **Überdehnte Prüfaussage · entfallen.** F-1 prüft feste Eingabewerte und Ergebnissätze unabhängig.
  F-3 grenzt das defensiv geleerte Rollenfeld auf die interne Projektion ein.
  Die getrennten Gegenproben trafen je JDK die erwarteten Assertions.
- **Abweichender Zähler oder Nenner · entfallen.**
  Vollgate auf `ae435def0` bestätigt 982/1.218 und 80 % Untergrenze.

### Steering-Loop und Beobachtungs-Register

Ein eingebetteter Prüffall braucht feste Eingangswerte und eine eigene Ergebniserwartung. Der Bericht aus dem
Kandidatenprüfer und die geparsten Paketbytes sind zwei getrennte Orakel. Bei unabhängigen Quellen prüft die
Standprojektion Aufrufanzahl, Transaktion und Mandant. Die Absicherung einer internen Projektion bei fehlender
Identität belegt ihr lokales Ergebnis. Der Durchstich trägt die Aussage zur tatsächlichen Rollenentscheidung.

- [F-1 · Messmodelleingaben](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-469.md)
- F-2 · [Zugriffe](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-469.md)
- F-3 · [Defensive Rollenprojektion](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/evidence/slice-469.md)

**Drei Paarungen.** Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Die acht Kotlin-Dateien teilen Modul und Testbindung. Die Doku- und Stempelpfade erfassen denselben Gegenstand.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist offen (31 Evidence-Dateien bei Sichtung). Der Plan benennt pro Tag den beobachteten Teil der Festlegung.
[Fall schreibt das Ist fest](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/state.md)
ist verkörpert (19 Evidence-Dateien). Die Rollenanfrage, der strukturierte Rechtewert und der Kandidatenbericht
haben fachliche Sollwerte. Die Standprojektion prüft je einen Zugriff ohne Vorgabe zur Reihenfolge.
[Messaussage und Messumfang](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
ist verkörpert (9 Evidence-Dateien). Unit-Wert, native Wirkung und Wellen-Closure bleiben in §3 nachvollziehbar.

**Modus Greenfield.** Für alle berührten Pfade gilt der deklarierte Default-Modus.
