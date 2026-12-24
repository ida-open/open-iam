# Slice slice-572: Schreibbindung und Austragung von Modulen bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** `SPEC-101`, `SPEC-256` Nr. 1, `SPEC-279`, `SPEC-299`, `SPEC-386` Nr. 6, `SPEC-428` Nr.
2–8, `SPEC-441` Nr. 2 und 9, `SPEC-446`, `SPEC-514`, `SPEC-063`, `SPEC-079`, `SPEC-532` und `SPEC-203`. `ARC-008`,
`ARC-009` und `ARC-103`.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-20.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Beide Referenzkompositionen schützen Modulschreibvorgänge bis zum Transaktionsende. Der Betreiber kann ein
nachweislich leeres Modul austragen, sobald seine letzte Bindung und sein letzter aufgenommener Schreibvorgang
enden.

**Abgrenzung:**
[slice-560](../done/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md)
entscheidet den öffentlichen Vertrag.
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) liefert das
Verzeichnis und das bestehende Werkzeug. Die Wiederanwendung der beiden Protokolle liegt bei ihren eigenen
Aufrufern. Der Betreiber führt DDL nach `SPEC-256` aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `ModuleUseStore` und sein über ein veröffentlichtes Testkit ausführbarer Fall `PERS-CT-30` liefern die
      Ausgänge in §3 am Speicherdouble und am PostgreSQL-Adapter. Der Port- und Signaturstand folgt `SPEC-532`, die
      Adaptermigration und der Vergleich gegen die letzte Freigabe folgen `SPEC-063` und `SPEC-079`.
- [ ] An allen schreibfähigen Einstiegen beider regulären Kompositionen gelten Bindung, erneute Registrierung,
      Verlust und Abschalten nach §3. Der Betriebsnachweis enthält Sitzungskosten und Durchsatz im geschützten
      Schreibprofil nach `SPEC-203`.
- [ ] Das Betreiberwerkzeug entscheidet unter derselben Transaktionssperre anhand des belegten Installations- oder
      Wiederherstellungsstands. Die Fälle und roten Gegenproben in §3 belegen den Schutz der Verzeichniseinträge und
      den erfolgreichen Leerfall. Die Betriebsanleitung erklärt Verbindungsbudget, Nachweis der Layoutzuordnung,
      Restore, Stilllegung alter Schreiber vor dem ersten Einsatz und den Umgang mit `IN_USE` und technischen Fehlern.
- [ ] `make gates` grün. `make stempel-check` nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr.
      4 a). Wegen der Änderungen unter `referenzanwendung/` fährt die Closure alle E2E-Targets nach `SPEC-542` Anm.
      10 Nr. 1 und 7 nacheinander auf dem letzten in `main` eingehenden Stand und hält Commit und Exit in §7 fest.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft Anker, Folge-Slices und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api`, `tools/repo/ports/signaturstand.txt`, `blf/testing/blf-testing` | ergänzen | Port, Fehler, externer Prüfbau für unabhängige Sitzungen und Transaktionen desselben Bestands und `PERS-CT-30`. Signaturstand erzeugen und prüfen. |
| `blf/adapters/driven/blf-persistence-postgresql` (`PostgresUnitOfWork.kt`, `PostgresInstallationModules.kt`, `PostgresInstallationManifestStore.kt`), Speicherdouble (`MemoryPersistence.kt`, `MemoryInstallationManifestStore.kt`) | ergänzen / abgleichen | Sitzungsbindung, Transaktionsschutz vor Übergabe an fachliches `work` und nichtwartender Ausschluss; der vorhandene Verzeichnisvertrag und seine aktive Nachweisbindung gelten fort. |
| Schemafreigabe und Migrationsartefakte des BLF-Schemagenerators, Release- und Restore-Inventar, PostgreSQL-Integrationsfixtures | ergänzen | Eigentümer und physische Modultabellen, Objekttypen, Relationslayouts sowie fortgeführte Alt- und Historientabellen am tatsächlichen Installationsstand zuordnen. Schemawechsel und Sperrprotokoll koordinieren. |
| `ModuleRegistry.kt`, `ReferenceModuleRegistry.kt`, `Basiskomposition.kt`, `BlfModelComposition.kt` und extern gestarteter Betreiberlauf | ergänzen | Initialisierung und Attach, alle schreibfähigen Transaktionseinstiege, Auftragsende und Werkzeug. Registrierung erhält die vorhandenen Verzeichnismerkmale. |
| `ModuleRegistryTest.kt`, `InstallationModulesIntegrationTest.kt`, `ModuleRegistryPostgresTest.kt`, reguläre Start- und Abschaltfälle beider Kompositionen | erweitern | Fälle unten, jeweils am dort bezeichneten Träger. |
| `docs/user/betrieb-restore.md`, Anleitung für externe Adapter, `harness/README.md` §Sensors und Beschreibungen für Vertragslauf, Integration, Durchstich und Messung | aktualisieren | Lieferumfang der Läufe und Umstieg für Betreiber und Adapterautoren. |

**Abgleich mit dem Lieferstand von 564:** Der zusätzliche Laufzeit- und Herkunftsvertrag ergänzt den vorhandenen
`InstallationManifestStore` mit PERS-CT-31 bis PERS-CT-33 und die in SPEC-428 Nr. 8 c) bis g) festgelegte
vollständige Bindungs-/Registrierungs-/Layoutrelation. Die vollständige konstruktive Fitness des
gelieferten aktuellen Layouts gilt weiterhin. Der vollständige Altbestand- und Laufzeitbindungsnachweis
dieses Bauplans ist zusätzlich erforderlich. Vor Anspruch werden die tatsächlichen Schreibpfade, die
konkreten Träger und der vollständige ausführbare Nachweisweg anhand des dann integrierten Stands
abgeglichen.

| Träger | Eingänge und erwarteter Ausgang |
|---|---|
| Öffentlicher Vertrag | Zwei unabhängige Bindungen desselben Artefakts blockieren einzeln, eine andere allein erlaubt den Ausschluss. Zweimaliges Schließen bleibt folgenlos für die zweite Bindung. `protect` arbeitet im Mandanten- und Installationsraum, `tryExclude` und `provenEmpty` liefern im Mandantenraum vor jedem Zugriff `ScopeViolation`. `tryExclude` liefert im Installationsraum sofort `false` bei Belegung. Ein erfolgreicher Ausschluss verhindert eine nutzbare neue Bindung bis zum Ende seiner Transaktion. |
| Leerheitsprüfung am Port | Im Installationsraum verlangt `provenEmpty` einen eigenen Ausschluss desselben Artefakts in derselben Transaktion. Ohne ihn folgt vor dem Zugriff ein Programmfehler. Bei gültigem Ausschluss ergibt belegte Leere `true`, unbekanntes Artefakt, Daten oder fehlender Nachweis `false`. Ein einzelner Lesefehler bricht die Werkzeugtransaktion ab. Erst nach Rollback meldet das Werkzeug `IN_USE`. |
| PostgreSQL | Offene geschützte Arbeit hält die Sperre auch nach Verlust der Bindung bis Commit bzw. Rollback. Anschließendes `protect` der alten Bindung liefert `TransactionFailed(UNAVAILABLE)` vor dem Fachaufruf, auch bei neuer Bindung desselben Namens. Physische Bindungssitzung und funktionierende Arbeitsverbindung getrennt, Vorrat der Größe eins, Teilerwerb und Rücknahme, mehrere Artefakte in Namensreihenfolge. |
| Komposition | Nichtleere Menge ohne Port liefert `PORT_NOT_CONFIGURED` mit Portname, Bindungs- oder Bestätigungsfehler beim Start `PORT_UNAVAILABLE`. Eine leere Menge initialisiert ohne Port, Sitzung und Registrierung. Nach Rücknahmen erreicht ein fehlgeschlagener Versuch `CREATED`, ein neuer Versuch an derselben Komposition erwirbt eine neue Bindung. Erkannter Verlust in `READY` meldet `UNAVAILABLE`, stoppt lokal weitere Übernahmen und führt nach Ablauf des Abschaltwegs zu `CLOSED`. Der Aufrufer wartet in der fehlerhaften Transaktion nicht auf sich selbst. Das Abschalten gibt nach laufender Arbeit frei, ein neuer Start registriert vor dem ersten Modulschreiben. Modellstart und Attach sowie die Basisanwendung belegen die produktiven Einstiege. |
| Werkzeug und Layout | Aktive Bindung oder offener Schreibvorgang ergibt `IN_USE`, auch bei fehlender Verzeichniszeile. Bei exklusivem Zugriff belegt je ein Fall Daten eines zweiten Mandanten, eines früheren unterstützten Layouts und einer Historientabelle. Eine fehlende, fremde, mehrdeutige, unlesbare oder standfremde Zuordnung verhindert das Austragen. Ein gemeinsames Tabellenlayout zählt zu allen belegten liefernden Artefakten. Bei Schemawechsel sind Bindung und Austragung ausgeschlossen. Ein Wechsel zu bereits ausgetragenem Eigentümer bei vorhandenen Daten scheitert. Erst physischer Abbau oder vollständige Überführung löst die alte Zuordnung. Restore und Ersteinrichtung belegen Ausgangsstand und physisches Layout. Der Nachweis bleibt nach dem Austragen erhalten. |
| Werkzeug und Verzeichnis | Nachweislich vollständige leere Zuordnung bzw. vollständiger leerer Tabellenbestand ergibt `DEREGISTERED`, ebenfalls bei schon fehlendem Eintrag unter denselben Prüfungen. Verzeichnis und vorhandene Merkmale bleiben bei Ablehnung erhalten. `INFO` folgt bestätigtem Commit. Unbekannter Commit-Ausgang bleibt technischer Fehler. |
| Gegenproben | In der Wegwerfkopie jeweils nur eine Änderung: Prüfung aktiver Bindungen auslassen, Bestätigung der ursprünglichen Bindung auslassen, oder ausschließlich aktuelle Deklarationen lesen. Jeweils scheitert der zugehörige Fall an seinem fachlichen Ergebnis. §7 nennt Test und beobachtete Abweichung. |

Der Leistungsbeleg nennt für dasselbe schreibende Profil Stand, Arbeitsvorrat, Replikate, zusätzliche Sitzungen und
Durchsatz vor und nach Einführung des Schutzes. Der Lauf muss die tatsächliche Bestätigung der Bindung erreichen.
`make contract-test`, `make integration-test-blf-persistence-postgresql` und die regulären Kompositionen belegen
jeweils ihre Teststufe.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Pläne 564 und 560 liegen in `done/`, ebenso
[slice-578](../in-progress/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md), dessen vier
Schritte des Startwegs
dieser Slice um die Bindung ergänzt. Der auf `main` angenommene Folgeentscheid zu
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7 legt Port,
Geltungsräume, Lebenszyklus und Vollständigkeitsnachweis fest. Bei abweichendem Entscheid wird dieser Plan vor dem
Start an die angenommene Fassung angepasst.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Bestandsabgleich in §3 zeigt, dass die Schemafreigabe einen eigenständig lieferbaren
  Migrationsschritt für vorhandene Installationen benötigt. Der Planner trennt dessen Lieferung mit zugehörigem
  Altstandsfall ab.
- `in-progress` → `open`: Ein produktiver Schreibweg erreicht nachweisbar keinen vom angenommenen Vertrag
  erreichbaren Transaktionseinstieg. §3 benennt den Aufrufer und die fehlende Zusage für die Rückgabe an den
  Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Vertragslauf und die Fälle für beide Kompositionen ergeben die Ausgänge in §3. Die drei Gegenproben schlagen am
jeweils benannten Orakel fehl. In §7 stehen Messung, Integrations- und E2E-Belege, Review und Verifikation sowie der
Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Unvollständige Eigentümerzuordnungen nach einem Restore können auch ein tatsächlich leeres Modul blockieren. Der
  Betriebsbeleg zeigt den Weg zum vollständigen Nachweis. **Ausgang:** bei Closure.
- Die Bestätigung auf derselben physischen Sitzung kann den Durchsatz paralleler Schreiber begrenzen. Messprofil und
  Ergebnisse stehen bei Closure in §7. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL`) umfasst gemäß `harness/conventions.md` Port, Adapter,
Referenzkompositionen und Betriebsanleitung.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` ist offen, mit Beleg
`slice-558`. Die Fälle an den regulären Transaktionseinstiegen und am externen Betreiberwerkzeug tragen diese
Beobachtung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
