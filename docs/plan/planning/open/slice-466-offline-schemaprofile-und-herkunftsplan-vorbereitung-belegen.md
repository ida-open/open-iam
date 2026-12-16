# Slice slice-466: Offline-Schemaprofile und Herkunftsplan-Vorbereitung belegen


**Lifecycle:** Das Verzeichnis zeigt den Zustand dieses Slice. Ein reines `git mv` wechselt ihn.
Maßgeblich ist das Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-256` Nr. 2 (Tabellenform), Nr. 2 c) (neutrale Herkunftsspalte) und
Nr. 6 (Bytes und Digest) · `SPEC-538` · `SPEC-539` · `SPEC-542` Anm. 10 Nr. 6 und 7.

**Verantwortlich:** Codex · Zweig: `slice-466`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Vier reguläre Unit-Fälle belegen die vom Anwendungseinstieg geschriebenen neutralen Schemaartefakte
der Profile `legacy`, `modell` und `recalculation-stand` sowie die Vorbereitung eines passenden
Herkunftsplans bis zum Quellverbindungslieferanten. Für den Standardaufruf prüft der Legacy-Fall
zusätzlich die Auswahl desselben Profils.

[Slice 353](../done/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
belegt bereits neutrale Legacy-Tabellen am Ableitungsobjekt, den fehlenden DDL-Eingang und die
neutrale Herkunftsprojektion. Hier kommen geschriebene Dateien am regulären Profileinstieg und die
Erreichbarkeit des Quelllieferanten bei passenden Planartefakten hinzu.
[Slice 465](../done/slice-465-lokalen-start-der-referenzkompositionen-belegen.md) belegt die lokalen
Konstruktorpfade und 814 von 1.187 gedeckte Unit-Zeilen. Die Etappe setzt daran an. Das Modulziel von
80 % bleibt in [Welle 011 §3](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).

Die Unit-Fälle lesen und schreiben temporäre Dateien. Die Vorbereitung erhält eine kontrollierte
`SQLException` vom Quelllieferanten, bevor eine Verbindung bereitsteht. PostgreSQL-Installation,
integrierter Ausgangs- und Zielkatalogvergleich, DDL-Wirkung, Erhalt vorhandener Historienzeilen
und Rollback haben ihre bestehenden Träger. Die Etappe ergänzt allein Testquellen und ihre
Prüf- und Messnachweise.

## 2. Definition of Done

- [ ] Die reguläre Profilwahl erzeugt die drei neutralen Artefakte. Ohne Profil und mit explizitem `legacy`
      entstehen gleiche Bytes an unterschiedlichen Ausgabepfaden. `modell` ergibt bytegleich wiederholbare
      Objekt- und Historientabellen mit den erwarteten Messpersonenattributen und Primärschlüsseln.
      `recalculation-stand` schreibt bytegleich die eingecheckte Ein-Tabellen-Datei mit ihrem erwarteten
      Schlüssel. Die Fälle berechnen den SHA-256-Digest jeweils unabhängig aus den geschriebenen Bytes.
- [ ] Die Projektion einer Messpersonenhistorie unterscheidet Quelle und Ziel genau um die nullbare
      JSON-Herkunftsspalte in `obj_blf_messperson_history.columns`. Ein Bericht mit genau einer Hinzufügung und das
      DDL-Artefakt lassen `prepare` den Quellverbindungslieferanten einmal aufrufen. Der Fall beobachtet
      dessen identische Ausnahme, den ausbleibenden Zielaufruf und die noch fehlende `upgrade.properties`.
- [ ] `make test` belegt die vier regulären Fälle auf JDK 21 und 25. Die Satz- und Zustandsmatrix
      ordnet die Tags den wirklich beobachteten Zusagen zu. Matrix und erneuerte Stempel stammen
      aus bestandenen Läufen. Sensorindex und Beschreibung nennen die neue Bindung.
- [ ] Der Lieferstand belegt per `make coverage-check` die gedeckten und gesamten Modulzeilen, den Gewinn
      und den Rest bis 80 %. Die Untergrenze nach `SPEC-539` stimmt in Spezifikation, Historie und
      Gate-Konfiguration überein. Die Vorabmessung belegt 70 % als erwarteten Wert am Messstand.
- [ ] `make gates` und `make stempel-check` sind für den Lieferstand belegt. Fehlende oder ungültige
      Integrations- beziehungsweise Generatorstempel werden nach der geltenden Regel über
      `make integration-test` erzeugt und eingecheckt.
- [ ] Der neue Pfad unter `referenzanwendung/` löst Slice-E2E aus. Die derzeitigen Targets
      `make e2e-embedded` und `make keycloak-e2e-embedded` laufen je einmal und nacheinander nach
      dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. §7 nennt je Target
      Exit 0 und Commit. Weitere Eingangsänderungen lösen die Wiederholung nach `SPEC-542` aus.
- [ ] Reviewer und Verifier prüfen den Slice aus getrennten Kontexten. Beide Berichte unter
      `docs/reviews/` nennen den geprüften Stand. Die Verifikation belegt Fallgrenzen, Gegenproben,
      Matrix, Stempel und Vollgate. Die Closure trägt die E2E-Belege nach der benannten ADR.
- [ ] §7 trägt den Lerneintrag, den Ausgang der Registersichtung und je Risiko einen belegten Ausgang.
      Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Die beiden neuen Testdateien liegen unter
`referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ReferenzschemaOfflineProfileTest.kt` | neu | Drei reguläre Profile am öffentlichen Anwendungseinstieg. |
| `ObjectVersionProvenanceUpgradePlanTest.kt` | neu | Neutrale Projektion und Vorbereitung bis zum Quellbezug. |
| `harness/README.md` §Sensors, `make test` | update | Neue Referenz-Testbindung. |
| `harness/sensors/test.md` §Testbindung der Referenzkomposition | update | Profil-Orakel und Vorbereitungsgrenze. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Stempel aus beobachtetem PASS. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` | bei Anhebung | Untergrenze und Spec-Historie. |
| Wellenplan und Roadmap | bei Anlage | Reihenfolge, Messbasis und Zielrest verankern. |
| `docs/reviews/` und Beobachtungs-Register | ergänzen | Getrennte Berichte und fällige Evidence. |

### Satz- und Zustandsmatrix

| Eingang und Gegenstand | Orakel im Unit-Fall | Tragende Stelle oder Grenze |
|---|---|---|
| Kein Profilargument und explizit `legacy` | Verschiedene Ausgabepfade, gleiche Bytes. | `SPEC-256` Nr. 6. |
| `legacy`, Dateiinhalt | Modultabellen und keine `obj_*`. Digest aus Bytes. | Inventar in Slice 353. |
| `modell`, wiederholte Ableitung | Gleiche Bytes und Digest bei zwei regulären Aufrufen. | `SPEC-256` Nr. 6. |
| `modell`, Projektionsform | Zwei Objekttabellen, vier Attributspalten und beide Primärschlüssel. | `SPEC-256` Nr. 2. |
| `recalculation-stand`, Wiederholung | Gleiche Bytes, eigener Digest, Fixture-Gleichheit. | `SPEC-256` Nr. 6. |
| `recalculation-stand`, Dateiform | Nur `blf_recalculation_stand` mit Schlüssel. | Installation bleibt nativ. |
| Neutrale Herkunftsprojektion | Die Dateien unterscheiden sich in der Herkunftszeile. Die geparsten Spalten unterscheiden sich um `provenance` mit `type: json`. | `SPEC-256` Nr. 2 c), Satz 1. |
| Passender Herkunftsplan | Quellaufruf einmal, Zielaufruf und Manifest bleiben aus. | Grenze vor Katalogzugriff. |
| Installation und Kataloge | Integrierte DB-Orakel der vorhandenen Durchstiche. | Installation, SQL-NULL, Rollback. |

Für die Tags ist die Reichweite des jeweiligen Orakels maßgeblich. Die Legacy-Probe prüft
`iam_provisioning_order` und `blf_command`; das Tabelleninventar hält `ReferenzschemaTest`.
Die Modellprobe prüft die
genannten Tabellennamen, Attributnamen und Schlüssel aus Nr. 2. Typ- und Pflichtfeldsemantik
sowie physische Wirkung behalten ihre bestehenden Träger. Der Herkunfts-Tag belegt die neutrale
Spaltendeklaration aus Nr. 2 c). Der kontrollierte Abbruch belegt die Erreichbarkeit des
Quellverbindungslieferanten für ein passendes Artefaktpaar. Aussagen über Syntaxerzeugung,
physischen Katalogvergleich, Planmanifest, Bestandswerte und Installation behalten ihre
bestehenden Träger, darunter `ObjectVersionProvenancePostgresTest` für die Herkunft und
`RecalculationStandUpgradePostgresTest` für den Berechnungsstand.

Gezielte Gegenproben in einer separaten Kopie halten die Profilauswahl oder die erwartete
Dateiabbildung sowie die Reihenfolge der Lieferanten gegen die jeweiligen Orakel. Der Verifier
ordnet jede ausgeführte Gegenprobe einer Aussage und einem beobachteten Ergebnis zu. Ein
abweichender Digest und eine abweichende Projektion werden am jeweils passenden Testträger
gelesen; der reguläre Vorbereitungstest benutzt einen zusammenpassenden Bericht und DDL-Text.

### Startmessung und Zielrest

| Stand | Gedeckte Unit-Zeilen | Untergrenze im Lauf | Rest bis 80 % |
|---|---:|---:|---:|
| Veröffentlichter Hauptstand `a364faa3a` | 814/1.187 (68,5 %) | 65 % | 136 Zeilen |
| Isolierter Versuch auf `a364faa3a` mit den zwei Testdateien | 857/1.187 (72,1 %) | 65 % | 93 Zeilen |

Der isolierte Lauf `make coverage-check spec-abdeckung` endete mit Exit 0. Der festgehaltene
Quellunterschied besteht aus den zwei Testdateien. Er belegt 43 zusätzliche gedeckte Unit-Zeilen
bei gleichem Nenner und 410/749 Zweige. 30 der zusätzlichen Zeilen liegen in der Herkunftsplan-Vorbereitung,
13 am Schemaeinstieg. Die Matrix meldet 2.344 Fälle mit Kennung, 504 Festlegungen
ohne Nachweis und 0 Befunde. Die Sperrklinke ergibt im Versuch 70 %. Startabgleich und
Lieferstand führen jeweils Commit, Messwerte, Rest und daraus bestimmte Untergrenze. Die
Wellen-Closure trägt weiterhin das 80-%-Ziel.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice 465 ist auf `main` veröffentlicht und liegt in `done/`.
Der Modul-WIP-Platz nach [Welle 011 §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei.
Der Pfadabgleich hält die geplanten Schreibpfade gegen die gleichzeitig laufenden Slices.
Der Startabgleich hält den aktuellen Unit-Stand und die belegbare Reichweite der zwei Lieferpunkte fest.

**Rückführungen**

- `in-progress` → `next`, wenn das Unit-Orakel eine zusätzliche fachliche Lieferstrecke braucht.
- `in-progress` → `open`, solange derselbe Modulplatz oder ein gemeinsamer Schreibpfad belegt
  ist oder die vergleichbare Startmessung fehlt.

## 5. Closure-Trigger

Die zwei Lieferpunkte sind am zusammengeführten Stand durch reguläre Unit-Fälle belegt.
Die Messung hält Gewinn, Modulrest und Untergrenze fest. Matrix, Stempelabgleich, Vollgate und
Pflicht-E2E liegen mit tatsächlichem Commit und Ausgang vor. Separater Review und unabhängige
Verifikation sind verankert. §7 trägt den Lerneintrag und die Ausgänge.

## 6. Risiken und offene Punkte

- Ein Profilfall vergleicht nur zwei Ausgaben derselben Implementierung. Die unabhängigen
  Tabellen- und Schlüsselwerte, der Bytevergleich zur Stand-Fixture und der eigene Digest
  tragen ihre jeweilige Zusage. **Ausgang** — bei Closure festhalten.
- Die Vorbereitung wird als abgeschlossener Migrationsplan oder als Katalogprüfung gelesen.
  Quellaufruf, unveränderte Ausnahme und fehlendes Manifest begrenzen das Orakel.
  **Ausgang** — bei Closure festhalten.
- Der gemessene Gewinn ändert sich nach der letzten Zusammenführung. **Ausgang** — bei Closure
  mit neuer Messung, Zielrest und fälliger Untergrenze festhalten.

## 7. Closure-Notiz

- **Lieferung, was funktionierte und was anders lief** — bei Closure eintragen.
- **Messstände, Untergrenze und Rest bis 80 %** — bei Closure mit Commit und Nenner eintragen.
- **Review, Verifikation, Gegenproben, Gate- und E2E-Belege** — bei Closure mit Stand und Exit eintragen.
- **Steering-Loop-Eintrag, Registersichtung und Risikoausgänge** — bei Closure eintragen.
- **Drei Paarungen** — Prüfung durch die Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Die zwei Lieferpunkte betreffen dieselbe Referenzanwendung und deren Unit-Sensor.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
trägt nach veröffentlichter Closure von Slice 465 29 Evidence-Dateien. Der Fall zum Quelllieferanten
hält die Grenze zwischen Planvorbereitung und physischer Prüfung im Orakel. Die inzwischen 18 Belege zur
[Festlegung des Ist](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/state.md)
haben ihren verkörperten Träger in `.claude/commands/implement-slice.md` Schritt 18. Die Profilfälle
lesen die erwartete Schemaform und die Byte-Parität am jeweils tragenden Artefakt.

**Modus Greenfield.** Für die betroffene Sub-Area gilt der deklarierte Default-Modus.
