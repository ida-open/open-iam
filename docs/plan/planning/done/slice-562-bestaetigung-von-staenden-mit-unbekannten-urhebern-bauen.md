# Slice slice-562: Speichervertrag für die Bestätigung von Ständen mit unbekannten Urhebern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 ·
[ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-994` Nr. 1, 2, 7 und 11 (`CNF-03`) · `SPEC-402` Nr. 2 (`CAUSES_CONFIRMATION`) und Nr. 7
b), d) und h) · `SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) · `SPEC-457` Nr. 5 a) ·
`SPEC-542` Anm. 10 Nr. 6 b) und 7 · `SPEC-544` Anm. 11. Die Spezifikation bleibt unverändert.

**Verantwortlich:** Codex (slice-562)

**Autor:** Claude (Planner). **Datum:** 2026-12-19. Parallelstart geplant am 2026-12-30 (Codex, Planner).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Speicher der Urhebermengen kennt den Ausgang aus `unknown`. Er nennt die Gegenstände und Stände, deren
Urheber unbekannt sind, sperrt sie für eine Bestätigung, ersetzt `unknown` durch die Bestätigenden und nennt sie. Wer
danach einen älteren Wert verwendet, liest weiter `unknown`.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-562-plan-review.md), F-4): Port,
Vorlage, Vorschau und Rechte trägt
[slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md),
die Bindung in der Referenzanwendung
[slice-793](../open/slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md).
Kein Slice der Welle 4 wartet auf
sie; beide liegen in `wave-005-iam`, vom Nutzer nach Angabe des Koordinators am
2026-12-25 bestätigt. Bis zur Bindung hat die Referenzanwendung keinen Weg zur Bestätigung.
Ein Recht entsteht aus der Speicherung der Menge nicht.

**Entscheidung des Architects** (F-1, F-2; `SPEC-441` Nr. 4 g) (7), der Text steht auf `main`): `StandCauseStore` erhält
`unknownSubjects` und `unknownStands`, dieses mit `members`, den Attributen und Relationsarten des Typs. `read` verlangt
`usedVersion` als Pflichtangabe; `null` heißt „aktueller Stand“. Fehlt der Träger einer Position und ist ihre
Ersatzmenge die von `$id`, gilt dessen `confirmedFrom`. Eine gemerkte Menge gilt je Version. Zuweisungs- und
Verknüpfungslagen ohne Träger nennt der Speicher nicht; sie ergänzt
[slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Driving Port, keine Vorschau, keine Vorlage, keine Rechte —
  [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md).
  Nur die Prüfungen rufen in diesem Slice `confirm` auf.
- Keine Bindung des Bestätigungsports in der Referenzanwendung und kein `POL-E2E-003` —
  [slice-793](../open/slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md).
- Die Stände selbst und die Ersatzmengen — `slice-061`, `slice-315`, `slice-566`,
  [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) (`Offers`) und
  [slice-563](../done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) (`Protection`).
- Kein Bestätigen des unbestimmten Werts selbst —
  [slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md),
  der `confirmers` aus diesem Slice liest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Bestätigen:** `lockForConfirm`, `confirm` und `confirmers` in beiden Adaptern (B1 bis B5).
- [x] **Finden:** Gegenstände und Stände mit `unknown`, über Träger und Ersatzmengen nach der Ausnahme in §1 (B6, B7).
- [x] **Ab Version:** Eine Lesung einer älteren Version enthält `unknown` (B8, B9).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Die Aufrufer unter `referenzanwendung/` lösen nach `SPEC-542` Anm. 10 Nr. 6 b) und 7 alle bestehenden
      E2E-Targets aus. Die Closure fährt sie nacheinander nach dem letzten Merge von `main` auf dem Stand für
      `main`. §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig laufende Targets, Wartezeit
      ab erster Anfrage und Laufzeit. Ändert sich Start oder Verdrahtung der Komposition, fährt der Implementer
      zusätzlich vor dem Review `make e2e-embedded`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### Ist-Abgleich und Tests vor dem Bau

Auf `fd878a861` führt `StandCauseStoreContract.kt` die in A genannten Aufbauten in `baseCases` und seinen
Unterfällen. `StandCauseConfirmationFixture.kt` fehlt. `MemoryContracts` und `PersistenzVertragsfaelleTest`
rufen denselben Vertrag auf. Kein Fall entfällt oder wechselt den Quellsatz. Der Teilvermerk von `PERS-CT-29`
lautet „ohne Bestätigung (562)“. A verschiebt die Schreibschritte zwischen den Abfragen in den gemeinsamen
Aufbau. Die Sollmengen bildet der Vertrag weiter selbst mit `union`. Beim zweiten `recordSetup` bleibt
`code` Mitglied und hat keinen eigenen Träger. `later` bleibt außerhalb des Einrichtungsstands.

Gelesen wurden insbesondere `SPEC-402` Nr. 7 h) und j), `SPEC-441` Nr. 4 g) und Nr. 9 und `SPEC-994` Nr. 1 und 7.
Die Übergaben aus slice-561 und slice-563 betreffen die Bestätigung im Speicher. Die Schreiber der Angebots-
und Schutzlage bleiben bei den Vorgängern. Der Abgleich mit §1 und den Lieferpunkten in §2 ergibt für
**Bestätigen** die Operationen des Speichers, für **Finden** B6/B7 mit der Ausnahme der trägerlosen
Zuweisungs- und Verknüpfungslagen und für **Ab Version** B8/B9. Keiner dieser Punkte umfasst die Vorlage,
die Freigabe am Port (slice-792), die Bindung (slice-793) oder die Bestätigung des Werts (slice-583).

### Benannt statt gebaut

Die Tabelle ordnet jedes Boundary- und Negativkriterium von
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) dem Weg aus §3 zu.
Die rechte Spalte nennt die Verbote und Grenzen, die dieser Slice außerhalb der ausdrücklich genannten
Zellen nicht prüft. Für „früherer Wert“ prüfen B8 und B9 den ganzen Weg vom gespeicherten Stand zur Zuweisung.

| Kriterium | Grenze des Nachweises |
|---|---|
| Verbot und fehlender Wert | Kein Erlauben trotz Verbot oder fehlender Bedingung. |
| Wirksamwerden | Keine veraltete Erlaubnis nach Entzug oder Änderung. |
| Grenze und Zyklus | Kein Erlauben über der Aufwandsgrenze, kein Recht aus dem Zyklus selbst. |
| Simulation | Keine Änderung der geltenden Entscheidung durch Simulation. |
| erstes Modell | Keine Erlaubnis vor Aktivierung oder ohne passende Berechtigung danach. |
| Sicherheitskontext | Kein Recht aus einer Berechtigung ohne Modellregel. |
| Identität | Kein Zugriff über eine fehlende, inaktive oder austrittsfällige Identität. |
| Aktivierung | Kein Aktivieren ungeprüfter, fehlerhafter oder nicht freigegebener Modelle oder eines Skripts. |
| nicht auswertbar | Keine Zustandsänderung bei Ausfall der Policy oder doppelte Wirkung nach Wiederholung. |
| Beziehung | Keine Änderung ohne Erlaubnis. |
| Mandant | B10 trennt Träger. Kein Recht und keine Sicht auf Objekte über die Mandantengrenze. |
| alter Stand und Freigabe | Keine Aktivierung alter oder unzureichend unterzeichneter Stände. |
| keine Aussperrung | Keine Blockade des zulässigen Modellwechsels durch die Policy. |
| eigene Vorteile | Kein eigenes Recht und kein Wegfall eines Verbots durch eigene Pflege. |
| Anlegen zu eigenen Gunsten | Kein eigenes Recht an Bestehendem oder Zielauftrag durch Anlage. |
| zeitgesteuerter Übergang | Keine Blockade durch die Policy und kein automatisches Zugriffsrecht. |
| zeitgesteuert ohne Berechtigung | Keine unberechtigte Terminsetzung oder spätere Wirkung. |
| Mandantenverwaltung | Keine Erlaubnis aus dem Mandantenmodell oder ohne Installationsmodell. |
| Vertrag des Ports | Kein Bestehen des Policy-Vertrags mit Zulassung inaktiver Identitäten. |
| Ziel einer Beziehung | Keine Beziehung zum fremden Ziel und keine Aktivierung ohne Zielangabe. |
| eigene Rolle als Weg | Kein eigener Vorteil durch Entzug, Verkürzung oder Rollenänderung. |
| Entzug eines eigenen Zugriffs | Keine Beseitigung des Verbots durch Antrag oder Entzug. |
| Angebotsänderung zu eigenen Gunsten | Keine Freigabe zum Vorteil der Vorschlagenden oder Freigebenden. |
| Hintergrundverarbeitung | Keine Policy-Hürde für erlaubte Verarbeitung und kein Vorteil der Auslösenden. |
| Entzug ohne Erlaubnis | Keine Blockade der Rückführung und keine Ausweitung im Ziel. |
| auslösende Person | Keine Selbstzuweisung, eigene Genehmigung oder Änderung des Merkmals ohne Erlaubnis. |
| Wechsel durch Prozess | Kein Entzug fremder Zuweisungen und kein Überschreiben der bestehenden neuen Rolle. |
| Scheitern durch spätere Änderung | Kein vereitelter Entzug, neuer Vorteil oder Überschreiben der späteren Änderung. |
| Anfrage für die auslösende Person | Keine eigene Genehmigung. |
| Zuordnung im Ziel | Keine eigene Zuordnung oder Beauftragung durch Attributpflege. |
| unbestimmter Wert | B1/B7 erhalten den Wert. Kein Umgehen des Verbots oder unzulässiges Bestätigen des Werts (slice-583). |
| nicht feststellbarer Auslöser | B1/B6/B7 prüfen die Mengen. Keine Zuweisung vor Bestätigung, keine Freigabe ohne Vorschau und Audit (slice-792, slice-793). |
| Bestätigung durch Betroffene oder dieselbe Person | B4 prüft den Mengenvergleich. Keine unzulässige oder veraltete Freigabe am Port (slice-792). |
| früherer Wert | B8/B9 (`CNF-03`) werden rot, wenn die Bestätigung von B auch A erfasst und aus A die Rolle folgt. |
| Sicherheitssperre | Keine Aufhebung oder Änderung ihres Auslösers durch Bestätigung. |
| eigene genehmigte Anfrage | Kein Ausschluss wegen des eigenen Antrags und kein Vorteil der Genehmigenden. |
| Aktivierung eines Regelpakets | Kein Ausschluss allein wegen Unterschrift bei zwei Personen mit Identität. |
| Abbildung für alle | Kein Ausschluss der Vorlegenden oder Freigebenden allein wegen dieser Handlung. |
| Zusammenwirken | Kein Verlust der Ausnahmen durch Kombination oder Reihenfolge. |
| Aktivierung ohne zwei Personen | Keine Begünstigung bei fehlender zweiter Person mit Identität. |

### A. Daten für den Speichervertrag

Nur die beiden Dateien im Paket `io.github.pt9912.openiam.blf.testing` unter
`blf/testing/blf-testing/src/main/kotlin/` gehören zum Parallelstart.

| Datei | Art | Aufgabe |
|---|---|---|
| `StandCauseConfirmationFixture.kt` | neu | Gemeinsamer Aufbau über `StandCauseStoreSubject` mit `legacyObject`, `recordSetup`, `unite` und regulären Objekt- und Relationsschreibern |
| `StandCauseStoreContract.kt` | ändern | Die laufenden Fälle von `PERS-CT-29` beziehen ihre Eingänge aus diesem Aufbau. Die Sollmengen bleiben unabhängig davon im Vertragsfall. |

Der Aufbau liefert die Position mit bekanntem Schreiber und `unknown`, die Nachbarposition ohne eigenen Träger,
das Mitglied außerhalb des Einrichtungsstands und die Kantenmenge. Für Identität und Rolle stellt er die
Zuweisungs- und Verknüpfungslagen bereit, für Relationsart und Mitglied die Angebots- und Schutzlage in A und B.
`baseCases`, `relationWrites`, `assignmentRemoval`, `linkCases`, `offerCases` und `protectionCases` prüfen diese
Eingänge an beiden Adaptern. Die Fallfolge, Transaktionsgrenzen, Abfragen, Zusicherungen, Kennungen und der
Teilvermerk bleiben erhalten. Nur bereits aufgerufene Aufbauten werden herausgelöst. In B verwenden die
Bestätigungsfälle B1, B2, B6 bis B8 und B10 dieselben Aufbauten.

Der Implementer prüft den committeten Stand in einer Wegwerfkopie mit `make test`, `make contract-test` und
`make integration-test-blf-persistence-postgresql`. Er vergleicht die Berichte für `stand-cause-store` einschließlich
des Teilvermerks. Gegenproben lassen beim Aufbau den bekannten Schreiber oder die Vereinigung mit `unknown` an
`Offers` weg. Die vorhandenen Mengenprüfungen müssen an beiden Adaptern rot werden. Die Läufe und die geprüften
Dateien hält er in §3 fest. Er übernimmt weder Stempel noch andere Erzeugnisse aus der Kopie. A bleibt auf dem
eigenen Zweig und erfüllt für sich keinen Lieferpunkt.

**Nachweis A am 2026-12-30.** Geprüft wurde der committete Stand in einer Wegwerfkopie mit eigenem
Gradle-Cache. Gegenüber `fd878a861` auf `main` ändern sich dieser Plan und die beiden Dateien aus §3 A.
`StandCauseConfirmationFixture.kt` richtet die Eingänge ein, `StandCauseStoreContract.kt` liest die Stände
und prüft die Sollmengen. Weder Stempel noch andere Erzeugnisse der Kopie gehen in den Zweig ein.

| Prüfung | Beobachtung |
|---|---|
| `make test` | Exit 0. `ContractGateTest` am Memory-Adapter auf JDK 21 und 25 gelaufen. |
| `make contract-test` | Exit 0. Die JSON-Ergebnisse von `stand-cause-store` stimmen mit denen aus dem Ausgangsstand überein. |
| `make integration-test-blf-persistence-postgresql` | Exit 0. Integration auf JDK 21 gelaufen, DDL-Stempel übernommen. |
| Berichtsvergleich | `PERS-CT-29`, `PERS-CT-18`, `ISO-01`, `ISO-03` je Adapter `PASS`. Die JSON-Zeilen unterscheiden sich allein im Adapter. `PERS-CT-29` trägt „ohne Bestätigung (562)“ und in beiden XML-Berichten „(Teil)“. |

**Gegenproben.** Jeweils genau eine Zeile des Aufbaus entfiel in der Kopie. Die Prüfungen im Vertrag
blieben unverändert. `make integration-test-blf-persistence-postgresql` und `make test` meldeten jeweils
den folgenden Fehler von `PERS-CT-29` in `PersistenzVertragsfaelleTest` bzw. `ContractGateTest`.

| Ausgelassener Aufruf | Memory (JDK 21 und 25) | PostgreSQL (JDK 21) |
|---|---|---|
| `unite(A, position, writer)` | „erste Vereinigung erhält die unbekannte Ersatzmenge“ | derselbe Fehler |
| `unite(A, offers, unknown)` | „eigene Vereinigung“ in `offerCases` | derselbe Fehler |

Am Memory-Adapter meldete `ContractViolationTest` bei `STAND_CAUSE_REFUSES_INSTALLATION` in beiden
Gegenproben den zusätzlichen Fehler von `PERS-CT-29` neben dem erwarteten von `PERS-CT-18`.

### B. Speichervertrag und Prozesslesung nach der Übergabe von 648 und 316

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` mit `StandCauseStore.kt` und `Causes.kt`, `tools/repo/ports/signaturstand.txt` | ändern | Signaturen nach `SPEC-441` Nr. 4 g), `CauseSubject` nach `SPEC-994` Nr. 2, eigener Ursprung `CAUSES_CONFIRMATION` neben `CONFIRMATION` |
| `blf-persistence-postgresql` mit `JdbcStandCauses.kt`, `PostgresStandCauseStore.kt` und Transaktionsbindung | ändern | Sperre, Vergleich, `confirmedFrom` als Objektversion bzw. Zeitpunkt, `confirmedBy` und Finden über Träger und Ersatzmengen |
| `blf-testing` mit `MemoryStandCauseStore.kt`, `StandCauseStoreContract.kt`, Aufbau aus A, `StandCauseContractProbe.kt`, `ContractViolationTest.kt` und `ContractGateTest.kt` | ändern / prüfen | Gleiches Verhalten und vollständiger `PERS-CT-29` an beiden Adaptern, Teilvermerk erst nach vollständiger Abdeckung entfernen |
| `postgresql-base.yaml`, `DdlFixtureQuellen.kt`, `src/integration/fixtures/ddl/` der Persistenz, `JdbcStandCausesTest.kt`, `PersistenzVertragsfaelleTest.kt`, `StandCauseUpgradeIntegrationTest.kt` | ändern / ergänzen | Spalten, Bestandsmigration, Ableitungen und Integrationsfälle B1 bis B8, B10 und B11 |
| `repo.mk`, `Referenzschema.kt`, Upgrade der Urheberträger in Persistenz und Referenzanwendung, `docs/referenzanwendung/registry-text-upgrade.md` | ergänzen | Upgrade für vorhandene Träger, neues Target und Betriebsanleitung. Erstinstallation und gebundene Wiederholung mitprüfen. |
| `blf-engine` mit `ProcessStepEvaluation.kt`, `CandidateReads.kt`, `CandidateReadsTest.kt`, `blf-testing` mit `CandidateReadStandTest.kt`, `ProcessStepReadCausesTest.kt` und Prozessfall für B9 | ändern / ergänzen | Verwendete Version je Lesung und in beiden Schlüsseln der gemerkten Mengen, auch hinter offenen Bedingungen |
| `ObjectWriteBack.kt`, `ProcessCommandChecks.kt`, `ObjectMutationHooks.kt` in der Engine, `AssignmentGate.kt` in Access | ändern | Aktuelle Standlesungen einzeln gegen `SPEC-441` Nr. 4 g) (7) prüfen |
| Alle übrigen Aufrufer, Dekoratoren und Doubles von `StandCauseStore` in BLF, IAM und Referenzanwendung einschließlich Test-, Fixture-, Integrations- und Durchstichquellen | ändern | Pflichtparameter `usedVersion` ohne Default und ohne alte Überladung, auch in `InMemory.kt`, `ObjectValidationFixture.kt`, `AssignmentGateTest.kt`, `Doubles.kt`, `ProzessUrheberFixture.kt` und `ProvisioningModuleStartTest.kt` |
| `tools/repo/process-proof/`, `harness/README.md` §Sensors, `harness/sensors/` mit `test.md`, `contract-test.md`, `integration-test.md`, bei Änderung auch `process-proof-check.md` und `durchstich.md` | prüfen / ändern | Sollform für beide JDKs prüfen. Jede geänderte Target-Zeile und Beschreibung im Commit der neuen Fälle bzw. Bindung. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugen | Erzeugnisse des eigenen Zweigs. In C aus Läufen auf dem gemeinsamen Stand. |

**Abgleich nach der Übergabe.** Alle Aufrufer und Implementierungen mit `git grep` über `StandCauseStore`,
`StandKey` und die konkreten Adapter neu erfassen und gegen die Quellsätze prüfen. Die Signatur betrifft auch
die Durchstiche und Testdoubles außerhalb der beiden Adapter. `null` gilt allein für aktuelle Lesungen.
B9 prüft zusätzlich mit Z8 von slice-648, dass `OpenConditionReads` bei Abbruch alle gelesenen Positionen und
Kanten meldet. Der neueste Träger bleibt maßgeblich. Eine ältere verwendete Position bringt daneben `unknown`
mit. Gegenprobe im Unit-Fall ist der Verlust der weiteren Eingänge nach der ersten offenen Position.

**Nachweise in B.** Auf dem integrierten Stand von 648 und 316 erzeugt 562 den Signaturstand mit
`make port-signaturen-schreiben` und die DDL mit `make integration-ddl-schreiben-blf-persistence-postgresql`.
Das Delta muss die Signaturen der Vorgänger, das Archivschema und dessen Migrationspaar erhalten.
`make port-signaturen-check` und `make process-proof-check` prüfen den Zweig. In
`tools/repo/process-proof/soll.tsv` zieht 562 nur die geprüften eigenen Deskriptoren nach. §4 grenzt sie ab.

In `harness/README.md` §Sensors beschreibt 562 die eigenen Fälle von `make test`, `make contract-test`,
`make integration-test` und der Persistenz-Targets in deren Zeilen. Die zugehörigen Beschreibungen unter
`harness/sensors/` erhalten eigene Absätze zu Bestätigung, Versionslesung und Upgrade. Dasselbe gilt für
geänderte Durchstiche und Prozessnachweise. Die Angaben stehen jeweils im Commit der neuen Fälle oder Bindung
(`AGENTS.md` §4). Die Angaben von 304 zur Laufzeit bleiben bei 304. Beide Zweige erzeugen ihre Matrix
und ihre Stempel aus eigenen Läufen.

**Nacharbeit zum Review.** Für F-2 bis F-4 prüft `StandCauseConfirmationCases.kt` beide Adapter nach
einem abgefangenen Konflikt, die Bestätigenden getrennt je Schlüssel und die Seiten bei bekanntem
`$id` und unbekanntem Attribut. Die zweite Bestätigung erhält eine eigene Versionsgrenze.
Eine neu gespeicherte Nachbarposition übernimmt die Grenze von `$id`, aber keine Bestätigenden.
Für F-7 beobachten `StandCauseTimeTest.kt` und `StandCauseUpgradeIntegrationTest.kt` die gespeicherten
Zeitpunkte je Trägerart nach dem Commit.

F-1 verlegt die Versionsprobe zum vertragsgebundenen Speicher in `ProcessStepReadCausesTest.kt`.
Die Aufzeichnung delegiert jede Lesung unverändert und hält die verwendeten Versionen fest.
F-5 und F-6 binden in `ProzessHerkunftSpeicherTest.kt` den Rückpfad im selben Ausdruck und einen
regulären Objektbefehl. Auf O nennt der Befehl die auslösende Identität, auf N eine andere.
Der Prozesskern bildet aus den gespeicherten Eingaben den Eintrag mit einem zusätzlichen Urheber.
Bei Ereignisversion 1 hat der Eintrag Version 2. Die Bestätigung ab Version 2 lässt die Zuweisung zu,
die Bestätigung ab Version 3 führt zu `CAUSES_MISSING`. Bei der Rollenwahl mit Rückpfad steht der direkte
Wert links, wenn O zuerst ausgewertet wird, sonst rechts. Damit fallen beide Kürzungen der Versionsliste auf.

**Stand und Prüfpfade von B.** Ausgang ist `cee6dedbd` auf `main` mit dem Delta aus A und den
Komponenten oben. Die Trägerwerte und Ersatzmengen stehen in `StandCarrier.kt`, die Seitensuche in
`JdbcUnknownStands.kt`. Die Behandlung des Anlagekonflikts bindet `PostgresRegisteredObjectStore.kt`
und `PostgresStores.kt` an den Abbruch der Transaktion. `PostgresStandCauseConfirmationUpgrade.kt`
und `tools/repo/stand-cause-confirmation-upgrade.sh` ergänzen die beiden Felder. Die Abgrenzung des
Objekts folgt [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)
und `SPEC-300` Nr. 4 c). Die Objektkennung ist installationsweit eindeutig.
Der Fall `typedRemoval` verwendet dieselbe Kennung unter verschiedenen Typen als künstliche Probe des
Löschschlüssels. Er beschreibt keinen Fachbestand für die Suche.

`StandCauseConfirmationCases.kt` ergänzt `PERS-CT-29` im selben Vertrag für beide Adapter. Die Fälle
für B1 und B7 lesen bei `UndeterminedValue` den Stand und nach der Bestätigung Objekt und Historie.
`CauseSetTest.kt` grenzt den neuen Ursprung ab. `Defect.kt` und `StandCauseContractProbe.kt` liefern die
Gegenantworten für `ContractViolationTest.kt`. B9 verteilt sich auf `CandidateReadsTest.kt`,
`CandidateReadStandTest.kt`, `ProcessStepReadCausesTest.kt` und `ProzessHerkunftSpeicherTest.kt`.
Die Änderung der Wunschrolle läuft über `ObjectComponent.update`, damit die Folgeinstanz ihr Ereignis
erhält. Die DML-Probe in `PostgresSchemaIntegrationTest.kt` braucht für das gewöhnliche Vereinigen keine
zusätzlichen Änderungsrechte an den Bestätigungsfeldern.

`make port-signaturen-schreiben`, `make port-signaturen-check` und
`make integration-ddl-schreiben-blf-persistence-postgresql` liefen erfolgreich. Die DDL für das Archiv
und dessen Upgrade bleiben erhalten. Die Sollformen von `tools/repo/process-proof/soll.tsv` passen
unverändert zu `make process-proof-check` auf JDK 21 und 25. Die Matrix kommt aus `make spec-abdeckung`.

**Gegenproben in B.** Jede Wegwerfkopie enthält einen eigenen Gradle-Cache und die Änderungen aus
§3 A und B auf `cee6dedbd`. In den Kopien aktiviert jeweils eine zusätzliche Testmethode für die
Dauer des bestehenden Falls genau eine Mutation. Die regulären Aufrufe bleiben als Kontrolle im
gleichen Lauf. `make integration-test-blf-persistence-postgresql` meldete auf JDK 21 die folgenden
Abweichungen in `PersistenzVertragsfaelleTest` und dem Upgrade. `make test` meldete sie am Double
über `ContractGateTest` sowie in den Prozessfällen. Beide Läufe endeten wie erwartet mit Exit 2.

| Zelle | Änderung in der Kopie | Verletzte Prüfung |
|---|---|---|
| B1 | W verwerfen oder den Anker mitbestätigen | Menge der Position bzw. unveränderter Nachbar |
| B1/B7 | `UndeterminedValue` bei Bestätigung durch Text ersetzen | unveränderte Objektversion und Geschichte |
| B2 | Bei fehlendem Träger `OPERATION` zurückgeben oder die Menge vor dem Sperren lesen | Ersatzmenge je Art bzw. Menge nach wartender Sperre |
| B3 | Sperre teilen oder den Konflikt beim Anlegen weglassen | zweite Sperre wartet nicht bzw. gleichzeitiges Anlegen ohne Konflikt |
| B4 | Vergleich mit `expected` weglassen | veraltete Menge ohne Konflikt |
| B5 | Alle Urheber als Bestätigende melden | Bestätigende der Position |
| B6 | Träger der Einrichtung auslassen oder Reihenfolge umkehren | erste Seite liefert Relationsart bzw. Mitglied anstelle des Objekts |
| B7 | `members` weglassen oder nach Bestätigung keine Vereinigung mehr schreiben | fehlende Stände nach Einrichtung bzw. beim erneuten `unknown` |
| B8 | Version weglassen, Gleichheit als älter werten, Grenze von `$id` weglassen oder auf alle Attribute vererben | Versionsgrenze an `name`, an `code` bzw. außerhalb des Einrichtungsstands |
| B9 | Version weglassen oder durch Version 2 ersetzen, lokalen oder gemeinsamen Lesestand ohne Versionsschlüssel führen, Lesungen bei offener Bedingung auf einen Stand verkürzen | Grund der Ablehnung bzw. Menge der direkten Position, der Rückkehr über den Pfad oder der offenen Bedingung |
| B10 | Bestätigung ohne Mandantengrenze schreiben | anderer Mandant verändert |
| B11 | unbekannte Träger beim Upgrade löschen | Seite leer statt Relationsart `missing` |

Bei B9 zeigten JDK 21 und 25 denselben Befund. Die falsche Version und der gemeinsame Lesestand ohne
Version ließen im Fall O die Ablehnung wegen `CAUSES_MISSING` entfallen. Der mit der begünstigten Identität
verbundene W bestimmt die Wahl von O. Deshalb griff unter der Mutation die weitere Schranke mit
`OWN_ADVANTAGE_REJECTED`. Die Prüfung beobachtet den Grund und die ausbleibende Zuweisung getrennt.
Bei N sind die Rollenzuweisung, der genaue Rollenschlüssel und die Urheber W, V und F belegt.

**Prüfstand vor C.** `make test` auf JDK 21 und 25 und `make contract-test` waren einschließlich
der Prüfung des unbestimmten Werts grün. `make integration-test-blf-persistence-postgresql` lief vor
dieser Ergänzung grün. In der PostgreSQL-Kopie bestanden die regulären Kontrollfälle einschließlich
der Ergänzung neben den absichtlich roten Varianten. Die Bestätigungsfelder lagen zu diesem Zeitpunkt
bereits vor. Die folgenden Änderungen seit dem grünen Integrationslauf betreffen
`StandCauseConfirmationCases.kt`, die Reihenfolge der Prüfungen in `StandCauseUpgradeIntegrationTest.kt`,
die Sortierung der Sperrschlüssel in `MemoryStandCauseStore.kt`, eine Leerzeile in `PostgresStores.kt`,
die Sensorangaben, die Matrix und die Stempel. Die nächste Prüfung der Integration ohne Mutationen
steht in C zusammen mit dem Lauf auf dem gemeinsamen Stand.

### C. Zusammenführung nach der Übergabe von 304

Auf dem übernommenen Stand von 304 gleicht 562 die Aufrufer samt Testdoubles erneut ab. In
`harness/README.md` und den Sensorbeschreibungen, insbesondere `test.md`, `contract-test.md` und
`durchstich.md`, führt 562 die Angaben zur Laufzeit und zur Bestätigung je Target zusammen. Er prüft die
Signaturen und DDL erneut gegen ihre Quellen und die Sollform für beide JDKs gegen das gemeinsame Delta.
Die Auswertung muss die Laufzeitfälle von 304 und die offenen Bedingungen aus Z8 von 648 neben B9 tragen.
Die Verträge der Laufzeit und der Urheberträger müssen im Bericht erhalten sein.

Auf diesem Stand fährt 562 erneut `make test`, `make contract-test`, `make port-signaturen-check`,
`make process-proof-check` und `make integration-test-blf-persistence-postgresql`. Er erzeugt die Matrix
mit `make spec-abdeckung` neu. Gültige Stempel kommen allein aus den Läufen ihrer Einheiten. Alle Pflichten
aus §2 gelten auf dem gemeinsamen Stand.

**Ergänzung zu B3, B4, B8 und B9 nach der Nachschau.** `StandCauseConfirmationCases.kt` prüft
Programmfehler anhand der Ausnahme ohne Fehlercode nach `SPEC-441` Nr. 2 a) und Nr. 4 g) (7).
Für B4 liest slice-562 die fehlende Sperre in derselben Transaktion als verletzte Aufrufvoraussetzung
nach Nr. 4 g) (6), also als Programmfehler. Ein abweichendes `expected` unter der Sperre ist `CONFLICT`.
`ContractCases.kt` reicht Verletzungen des Orakels und Ausfälle der Beobachtung weiter.
`StandCauseProgramErrorTest.kt` bindet eine eigene Ausnahme über den öffentlichen Vertrag und
prüft die Unterscheidung zwischen fehlerhafter Lesung nach Abbruch und ausgefallener Beobachtung.

`ProzessHerkunftSpeicherTest.kt` und `ProcessStepReadCausesTest.kt` setzen für den Grundfall
`unknown` am Stand der ersten Version vor dem Schreiben durch W. Vor der Bestätigung trägt er W und
`unknown`. Der Rollenfall läuft mit und ohne Rückpfad. Die Zusatzvariante für den ausgerechneten
Eintrag setzt `unknown` weiterhin nach der Berechnung vor der Bestätigung.

**Ausfall der Transaktion im Vertragsfall.** `ContractCases.kt` prüft die Anzeigen nach `SPEC-087`
vor der Bewertung eines erwarteten Programmfehlers oder einer Verletzung des Geltungsraums.
`StandCauseConfirmationCases.kt` und `StandCauseStoreContract.kt` werten auch den Konflikt und die
ungültige Löschgrenze erst nach dieser Prüfung. Bei fehlerhafter Urheberzuordnung gilt der
Programmfehler nach `SPEC-441` Nr. 4 g) (2), für die Löschgrenze der Ausnahmetyp nach Nr. 4 d).
`StandCauseConfirmationFixture.kt` reicht den Ausgang eines vorzeitig beendeten Konkurrenten
weiter. Das Einspielen des Altbestands und die zweite Fabrik gelten als Mittel des Aufrufers.
`StandCauseOutageTest.kt` belegt über den öffentlichen Vertrag `ERROR` bei `UNAVAILABLE` und
`OUTCOME_UNKNOWN` bis zum Abschluss der konkurrierenden Transaktion, bei Ausfall der Fabrik
und beim Einspielen des Altbestands. Ein unerwarteter `CONFLICT` beim Öffnen ergibt `FAIL`.

**Zuordnung zum Speicheraufruf.** Nach `SPEC-441` Nr. 2 a) muss die Ausnahme des Auftrags
unverändert weitergegeben werden. `StandCauseConfirmationFixture.kt` prüft die Herkunft und Identität
der Abweisung für `confirm` ohne Sperre, das widersprüchliche `update` und die Zugriffe im fremden
Mandanten. `StandCauseConfirmationCases.kt` prüft die Abweisung des Abschlusses nach dem veralteten
Vergleich und beiden konkurrierenden Anlagen erst nach Konflikt und Folgeabfragen.
`StandCauseOperationTest.kt` verlegt die Ausnahme auf das Öffnen, die gültige Sperre, das gültige
`unite` oder den Abschluss und ersetzt sie auf dem Rückweg. Der Bericht muss `FAIL` ausweisen.
`StandCauseProgramErrorTest.kt` liefert die eigene Ausnahme für die fehlende Sperre bereits bei
`confirm` und prüft die vertragskonforme Weitergabe im gemeinsamen Fall.

**Matrix nach Klassen.** „Vertrag“ heißt: Double in `make test`, PostgreSQL in
`make integration-test-blf-persistence-postgresql`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | `confirm` nach der Sperre an einem Träger mit `unknown` und W, je Art von Stand; daneben ein zweiter Träger desselben Objekts | W, V und F, kein `unknown`, Ursprung `CAUSES_CONFIRMATION`; der zweite unverändert | Vertrag | W entfernt; alle Träger des Objekts geändert |
| B2 | `lockForConfirm` mit Trägern in anderer Reihenfolge und einem fehlenden, je Art von Stand | jeder gesperrt; der fehlende mit seiner Ersatzmenge angelegt; Mengen unter der Sperre | Vertrag | fehlender mit leerer Menge; Menge vor der Sperre gelesen |
| B3 | offener `unite`, danach `lockForConfirm`; offene Sperre, danach `unite`, `insert`, `update` und `delete`; zwei gleichzeitige Sperren; gleichzeitiges Anlegen | die zweite Transaktion wartet; beim Anlegen `CONFLICT`; keine Angabe geht verloren | Vertrag | geteilte Sperre; Anlegen ohne Konflikt |
| B4 | `confirm` mit veraltetem `expected`; ohne Sperre in dieser Transaktion | `CONFLICT` ohne Schreiben; Programmfehler vor dem Schreiben | Vertrag | Schreiben ohne Vergleich |
| B5 | `confirmers` ohne Bestätigung, nach einer, nach zweien, über mehrere Träger | leer; genau die Bestätigenden, je einmal | Vertrag | nennt alle Einträge des Trägers |
| B6 | Gegenstände mit `unknown`: Objekt mit Träger, Objekt allein über die Ersatzmenge, Relationsart, Mitglied; daneben solche ohne `unknown`; `limit` 1 über alle Seiten; Identität der Einrichtung, bei der allein eine Zuweisungslage ohne Träger besteht | jeder genau einmal, in der festgelegten Reihenfolge; die übrigen fehlen; ihr Objekt steht in der Liste | Vertrag | allein eigene Träger; Reihenfolge nach Schlüsseltext |
| B7 | Stände eines Objekts: `$id`, Position mit und ohne Träger, mit und ohne Wert, Kantenmenge mit und ohne Träger; Zuweisungslage und `Link` je mit und ohne Träger; ein Mitglied außerhalb des Einrichtungsstands; nach B1 an allen; danach ein neuer `unite` mit `unknown` | genau die mit `unknown`; Zuweisungslage und `Link` allein mit Träger; das Mitglied außerhalb fehlt; danach keiner; danach dieser eine | Vertrag | Position ohne Träger fehlt; bestätigter Stand bleibt bestätigt; `members` nicht gelesen |
| B8 | `read` mit älterer, gleicher und neuerer Version als `confirmedFrom`, ohne Version, ohne Bestätigung; Position ohne eigenen Träger nach der Bestätigung von `$id`; Version zu einer Kantenmenge; Attribut außerhalb des Einrichtungsstands ohne Träger, nach der Bestätigung von `$id` mit älterer Version | allein die ältere bringt `unknown`; ohne eigenen Träger bringt die ältere als die von `$id` `unknown`; an der Kantenmenge Programmfehler; am Attribut außerhalb `OPERATION` ohne `unknown` | Vertrag | Version nicht verglichen; gleiche Version gilt als älter; `confirmedFrom` allein am eigenen Träger; `confirmedFrom` von `$id` gilt für jeden fehlenden Träger |
| B9 | `CNF-03`: früherer Wert mit `unknown`, W schreibt, Bestätigung über den Speicher; die Instanz zum Ereignis wählt O mit dem Wert aus Version e, eine andere N; je mit O zuerst und mit N zuerst ausgewertet; dazu ein Pfad, der auf das auslösende Objekt zurückführt; dazu O mit einem ausgerechneten Wert | O: `CAUSES_MISSING`, keine Rolle für P, in beiden Reihenfolgen, auch mit dem Pfad; der ausgerechnete Wert liest mit der Version seines Eintrags und bringt die Urheber des Eintrags mit; N: Zuweisung ohne `unknown` | Unit | die Engine übergibt die Version nicht; sie übergibt die gesperrte; Menge je Stand ohne Version gemerkt |
| B10 | zwei Mandanten mit denselben Kennungen; Rollback; Löschen des Objekts; `eraseTenant`; fremder Geltungsraum | getrennt; nichts bestätigt; Angaben entfallen mit dem Träger; `ScopeViolation` | Vertrag | Schreiben ohne Mandant |
| B11 | Upgrade einer Datenbank mit Trägern mit und ohne `unknown`, zweimal | Mengen unverändert, B6 findet dieselben Gegenstände; der zweite Lauf ändert nichts | Integration | bestehende Träger mit `unknown` fehlen in der Liste |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 4 g) (6) und (7) | B1 bis B8, B10 |
| ebenda (7): Zuweisungs- und Verknüpfungslage ohne Träger ergänzt der Aufrufer | Ausnahme: [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) |
| ebenda: `null` allein beim aktuellen Stand; ausgerechneter Wert | B9; übrige Aufrufer: Review |
| `SPEC-457` Nr. 5 a): gemerkte Menge je Version | B9 |
| `SPEC-994` Nr. 1 Satz 1 und 2 | B1, B6, B7 |
| `SPEC-994` Nr. 7, `SPEC-402` Nr. 7 d) | B8, B9 |
| `SPEC-994` Nr. 2 Reihenfolge und Gegenstand | B6, B7 |
| `SPEC-994` Nr. 2 übrige Sätze, Nr. 3 bis 6, 8 bis 10; Nr. 6: Rechtezähler ausschließlich | Ausnahme: [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md); Rechtezähler C3 (`CNF-04`) |
| `PERS-CT-29`, Bestätigung, Finden und Version | B1 bis B8, B10 |
| `CNF-03` | B9 |
| übrige `CNF`-Fälle, `CAU-E2E-22` | Ausnahme: `CNF-07` und `CAU-E2E-22` [slice-793](../open/slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md), die anderen [slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) |
| [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), Fitness Function | `PERS-CT-29` B1 bis B8, B10 (Vertrag), `CNF-03` B9 (Unit). Ausnahmen wie oben für `CNF-01/02/04/05/06` (Unit) und `CNF-07`, `CAU-E2E-22` (E2E). |
| [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6 | B1 und B7 auch für eine Position mit `UndeterminedValue`. Der Wert bleibt unbestimmt. Rote Mutation ersetzt ihn bei der Bestätigung. |
| Deren Fitness Function außerhalb des Speichervertrags | Quellmengen `PERS-CT-34/35` (Vertrag und Integration) in slice-581, `TGT-CT-18` (Vertrag) in slice-586, E2E zu Tilgung (`E2E-063/064`) in slice-584/585, `POL-E2E-047` in slice-509, `PROV-E2E-023` in slice-587 |
| DoD Bestätigen / Finden / Ab Version | B1 bis B5, B10 / B6, B7, B11 / B8, B9 |

### Fall → Ziel

Die drei Methoden bleiben in ihren Klassen und Quellsätzen. `make umzugsbilanz` erkennt die
Namensänderungen als Wegfall der bisherigen Kennungen. Diese Bilanz folgt dem Befund im gemeinsamen
Lauf. Der PostgreSQL-Fall führt den erweiterten Vertrag aus. `CauseSetTest` prüft die abschließende
Anzahl einschließlich `CAUSES_CONFIRMATION` nach `SPEC-402` Nr. 2. Die Urhebermenge eines unverändert
gelesenen Stands bleibt beim zweiten Kandidaten gleich. Den Nachtrag am Anker sieht die Lesung der
neuen Version nach `SPEC-457` Nr. 5 a). Beide Vergleiche gelten für die gesamte beobachtete Menge.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PersistenzVertragsfaelleTest` „StandCauseStore erfüllt die Basisverträge der Urheberträger“ | `PersistenzVertragsfaelleTest` „StandCauseStore erfüllt die Verträge der Urheberträger“ | Ziel hält alles |
| `CauseSetTest` „die Menge der Erzeuger ist abschliessend und umfasst einundzwanzig Arten“ | `CauseSetTest` „die Menge der Erzeuger unterscheidet beide Bestaetigungen“ | Ziel hält alles |
| `CandidateReadStandTest` „eine dazwischen gewachsene Urhebermenge ist für beide Kandidaten die gelesene“ | `CandidateReadStandTest` „eine dazwischen gewachsene Urhebermenge gilt ab der nächsten gelesenen Version“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  und
[slice-563](../done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md)
liegen in `done/`: Sie ändern
`StandCauseStore.kt`, `JdbcStandCauses.kt` und die Arten von Stand. Der Text des Architects zu `SPEC-441` Nr. 4 g) (7)
steht nach Freigabe durch den Nutzer seit dem 2026-12-25 auf `main`
([Review](../../../reviews/2026-12-25-spec-994-unbekannte-urheber-review.md)).
Das [Planreview](../../../reviews/2026-12-25-slice-562-plan-review.md) ist eingearbeitet. Der Nutzer hat den Bau
nach Angabe des Koordinators am 2026-12-25 nach slice-561 und slice-563 freigegeben.

**Start von A.** Vor dem Anspruch müssen der unabhängige Planreview zum Parallelstart ohne blockierenden
Befund und der Abgleich der beiden Pfade aus §3 A vorliegen. Der Planner prüft auf `main` und den Zweigen
aller laufenden Slices jeweils §3, `git diff --name-only main...<zweig>` sowie `git status --short` in den
Arbeitsbäumen einschließlich neuer Dateien. Er hält das Ergebnis hier fest. Kein anderer Lauf beansprucht
die beiden Pfade. Kein anderer Plan in Arbeit nennt in §3 `StandCauseStore.kt`, `postgresql-base.yaml`
oder `ProcessStepEvaluation.kt`. Die einzige Ausnahme für A ist die Prozessauswertung von
[slice-648](../done/slice-648-entzug-im-zweifel.md) einschließlich ihrer Übernahme durch
[slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md) und
[slice-304](../done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
Der Anspruch liegt vor dem Bau auf `main`. Der Implementer arbeitet in eigenem Zweig und Arbeitsbaum.

**Pfadabgleich am 2026-12-30.** Auf `main` bei `56f985663` und in den Arbeitsbäumen von 648, 316 und 304
beanspruchen weder die Pläne noch die Änderungen gegenüber dem gemeinsamen Vorgänger die beiden Dateien aus
§3 A. Der Plan auf dem Zweig von 648 nennt in §3 die Prozessauswertung für Z8. Die Änderung liegt auch im
Diff von 316. Nach dem [Planreview zum Parallelstart](../../../reviews/2026-12-30-slice-562-plan-review-parallel.md)
ohne Befund hat der Planner den Abgleich auf `main` bei `d8797b25c` wiederholt. Beide Pfade aus §3 A sind
in den Plänen, Zweigdiffs und Arbeitsbäumen der drei laufenden Slices frei. Die Ausnahme für Z8 gilt allein
für A.

**Sperre bis B.** Neben dem eigenen Plan darf 562 in A allein die beiden Dateien aus §3 A ändern.
Port, Signaturen, Schema, DDL, Upgrade, Prozessauswertung und -nachweis, Referenzanwendung, Sensoren,
Matrix und Stempel bleiben unberührt. Die Integration auf `main` folgt 648 → 316 → 304 → 562.
Kein Teil geht allein nach `main`.

**Übergaben.** Für B und C hält der Implementer hier die ausdrückliche Übergabe durch die Koordination
mit integriertem Hauptzweig-Commit und übergebenen Pfaden fest. Vor der ersten Änderung übernimmt er
diesen Stand in den eigenen Zweig und wiederholt den Abgleich aus A für alle betroffenen Pfade.
Fehlt die Übergabe oder zeigt der Abgleich einen neuen Konflikt, bleibt die betroffene Arbeit gesperrt.
Der Implementer meldet die Sperre vor einer Änderung.

**Start von B.** 648 und 316 liegen auf `main` in `done/`. Die Übergabe umfasst aus 648 die Prozesslesung,
Z8 und `ProzessUrheberFixture.kt`, aus 316 die DDL-Fixtures mit Archivschema und
`ProvisioningModuleStartTest.kt`, aus beiden die Signaturen und Nachweise. Für `StandCauseStore.kt`,
`postgresql-base.yaml` und `ProcessStepEvaluation.kt` gilt die Sperre ohne Ausnahme. Kein anderer laufender
Slice darf sie in §3 nennen oder im Zweig bzw. Arbeitsbaum ändern.

**Übergabe B am 2026-12-30.** Die Koordination hat `cee6dedbdfa66862b50eec1c67d32d8533b746b3`
von `main` und `origin/main` freigegeben. Der Zweig enthält damit die Prozesslesung mit Z8 in
`ProcessStepEvaluation.kt`, `ProzessUrheberFixture.kt` (648), die DDL-Fixtures mit Archivschema,
`ProvisioningModuleStartTest.kt` (316) sowie Signaturen und Nachweise beider. Beide Pläne liegen in
`done/`. Geprüft sind §3 des laufenden Plans von 304, die Zweigdiffs gegen `main` und die Arbeitsbäume
einschließlich der Prüfbäume von 304 und neuer Dateien. Keine der drei gesperrten Dateien ist dort belegt.
Der Abgleich nach `StandCauseStore`, `StandKey` und den Adapterklassen findet in den Produktpfaden von
304 auch `Evaluator.kt`, `ObjectValidations.kt`, `RelationExpressionReads.kt`, `Basiskomposition.kt` und
`BlfModelComposition.kt`. Keine dieser Stellen ruft die geänderte Lesung auf. Sie bleiben bei 304.
Die Positionen im Prozess bekommen die Version ihres Werts, Kanten und aktuelle Lagen `null`.
Der Aufbau in A bleibt der Ausgangspunkt für die Vertragsfälle aus der Matrix.

**Grenze zu 304 in B.** Alle von 304 beanspruchten Produkt- und Testpfade bleiben bei 304, insbesondere
`Evaluator.kt`, `ObjectValidations.kt`, `ValidationRules.kt`, `RuleGraphCalculationPreview.kt`,
`ProtectedEquality.kt`, `AttributeSelection.kt`, `Basiskomposition.kt`, `BlfModelComposition.kt` und die
Laufzeitfälle im Testkit und in der Referenzanwendung. In `tools/repo/process-proof/soll.tsv` hält 304
die zugehörigen Deskriptoren einschließlich beider Konstruktoren der Basiskomposition. Auf identischen Nachweispfaden
beschränkt sich 562 in B auf die eigenen Deskriptoren, Sensorangaben und Erzeugnisse nach §3 B. Die
gemeinsame Fassung entsteht erst in C.

**Start von C.** Auch 304 liegt auf `main` in `done/`. Die Übergabe umfasst seine Laufzeitbindung,
Testfälle, Deskriptoren, Sensoren und Erzeugnisse. Erst danach führt 562 die Stände nach §3 C zusammen.

**Übergabe C am 2026-12-30.** Die Koordination hat `40285206cc482f1324ba7262f8e5ac2cdf295cfe`
mit 304 in `done/` freigegeben. Der Zweig enthält auch die anschließende Tabellenkorrektur
des Wellenplans aus `b58b3b6fe` von `main` und `origin/main`. Übernommen sind
`Basiskomposition.kt`, `BlfModelComposition.kt`, die Laufzeitbindung, die Laufzeitfälle in Testkit
und Referenzanwendung sowie die gemeinsamen JVM-Formen in `tools/repo/process-proof/soll.tsv`.
Die Sensorangaben zu Prüfung, Simulation, Durchstich und Bestätigung stehen nebeneinander.
Die Stempel und die Matrix aus 304 sind Grundlage der gemeinsamen Prüfung.

Der Abgleich vor dem Merge umfasst §3 der laufenden Pläne von 572 und 699, die Zweigdiffs gegen
`main` und die Arbeitsbäume von 304, 562, 572, 699 und dessen Prüfzweig samt neuen Dateien.
Keine der drei Sperren aus B ist anderweitig belegt. Die eigenen Dateien von 699 und Phase A von
572 bleiben dort. Gemeinsame Angaben zu Sensoren, Signaturen, Stempeln und Matrix betreffen in C
nur den übernommenen Stand und die Bestätigung. Der erneute Abgleich der Trägeraufrufe und Doubles
ergibt in den fünf bereits unter B genannten Laufzeitpfaden von 304 keine zusätzliche Positionslesung.
Im Hauptquellsatz der Referenzanwendung ändert 562 allein das eigenständige Schemawerkzeug
`Referenzschema.kt`. Start und Verdrahtung der Komposition entsprechen 304. Die E2E-Läufe aus §2
bleiben der Closure zugeordnet. Beim erneuten Abgleich auf `c329ab525` einschließlich der Planung
von 799 bleiben die drei Sperren frei. Auch mit 799 überschneiden sich nur Sensorangaben und
Erzeugnisse der Prüfungen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und
[slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md)
beginnen und bevor `wave-004-kern` schließt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Finden (B6, B7, B11) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Eine Art von Stand kommt hinzu, die `SPEC-994` Nr. 1 keinem Gegenstand zuordnet
  (Re-Evaluierungs-Trigger von [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `unknownSubjects` liest über alle Objekte der Einrichtung. **Befund B** aus `EXPLAIN ANALYZE` in
  `StandCauseUpgradeIntegrationTest.kt` für einen bekannten und einen unbekannten Träger.
  PostgreSQL wählt `Index Scan` über `ix_blf_stand_cause_related_object` mit `tenant_id` als Bedingung.
  Es filtert auf `unknown` und den Cursor. `Sort`, `Unique` und `Limit` liefern die Seite.
  Der kleine Bestand belegt den Abfrageplan des Falls. Bei großen Mandanten können Filter und Sortierung
  je Seite den ganzen Mandantenbestand betreffen. **Ausgang** · weiter offen.
  [Beleg zur Seitenabfrage](../observations/BEO-ALL/abfrageplan-bei-anderer-verteilung-offen/evidence/slice-562.md).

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

**30.12.2026** · Beide Speicheradapter sperren die Träger in Schlüsselreihenfolge.
Eine Bestätigung ersetzt `unknown` durch V und F und erhält den bisherigen Schreiber W.
`confirmers` liefert die Bestätigenden auch über mehrere Bestätigungen hinweg. Die Seitensuche findet
ein Objekt auch dann, wenn allein ein Attribut unbekannte Urheber hat. Die
[Auslegung zur Objektkennung](../../../reviews/2026-12-30-slice-562-architect.md) begründet die
eindeutige Zuordnung des Objekts zum Typ. Eine Bestätigung ändert weder den unbestimmten Wert noch seine Historie.

**Versionsgrenze.** In `CNF-03` ist die Herkunft der früheren Wunschrolle schon vor dem Schreiben durch W unbekannt.
Nach der Bestätigung erhält Kandidat O mit der alten Version in beiden Auswertungsfolgen `CAUSES_MISSING`.
Für N gelingt die Zuweisung. Der Rückpfad liest die Versionen im selben Ausdruck getrennt.
Bei einem berechneten Eintrag zählt dessen eigene Version. B10 belegt Mandantentrennung, Geltungsraum,
Rollback und Löschung. B11 prüft das wiederholte Upgrade samt Erhalt der Urhebermengen.

**Prüfungen.** Der [Erstbericht](../../../reviews/2026-12-30-slice-562.md) nennt F-1 bis F-7.
Die [erste Nachschau](../../../reviews/2026-12-30-slice-562-nachschau.md) bestätigt deren Korrekturen.
Die [zweite](../../../reviews/2026-12-30-slice-562-nachschau-2.md) bestätigt F-8 und F-9 als behoben,
die [dritte](../../../reviews/2026-12-30-slice-562-nachschau-3.md) F-10 und
die [vierte](../../../reviews/2026-12-30-slice-562-nachschau-4.md) F-11. Kein Reviewbefund bleibt offen.
Die [Verifikation](../../../reviews/2026-12-30-slice-562-verifikation.md) bestätigt alle drei Lieferpunkte
und ordnet die roten Gegenproben B1 bis B11 zu.

**Validator n/a.** Der Slice liefert den internen Speichervertrag. Nur Prüfungen rufen `confirm` auf.
[slice-792](../open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md)
trägt Vorlage, Vorschau, Berechtigungen und Freigabe. Dort gilt die Sperrfolge aus `SPEC-994` Nr. 6
mit ausschließlichem Rechtezähler und bei Objekten der Objektsperre vor der Trägersperre.
B3 belegt die Löschung bei bereits vorhandenen gesperrten Trägern. Eine andere Transaktion kann
einen neuen Träger anlegen, den eine Löschung anhand sichtbarer Schlüssel allein nicht erfasst.
[slice-793](../open/slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md)
bindet den Endnutzerweg in der Referenzanwendung und prüft `CNF-07` und `CAU-E2E-22`.
[slice-583](../open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md)
verwendet `confirmers` bei der Bestätigung des unbestimmten Werts.

### Prüfstände

Auf `7f239f617` liefen die PostgreSQL-Integration und danach `make integration-test` mit Exit 0.
Archiv und Keycloak liefen in der Gesamtprüfung, PostgreSQL und beide DDL-Einheiten hatten gültige Stempel.
Der Abgleich nach Übernahme der Planung aus `3afd3c876` auf `42e9e5243` belegt
`make gates` und `make stempel-check` mit Exit 0. Die Selbstprobe bestätigte die Stempel aller
Integrations- und Generatoreinheiten.
Der Vertragslauf meldete 637 bestandene Fälle, die Prüfung der Prozessformen je 3968 auf JDK 21 und 25.
`make spec-abdeckung` meldete 4938 Fälle mit Kennung und 565 Festlegungen ohne Nachweis.
Auf `40095d977` änderten sich allein die drei Integrationszeilen der [Matrix](../../../developer/spec-abdeckung.md).
Start und Verdrahtung der Komposition blieben unverändert.

Auf `40095d977` bestätigte `make stempel-check` mit Exit 0 die Stempel aller Integrations- und
Generatoreinheiten. Der Baum dieses Commits entspricht dem Gate-Nachweis des Zweigs.
Die Koordination prüft `make gates` auf `main` bei der Integration.

Die [Abschlussprüfungen](../../../reviews/2026-12-30-slice-562-abschluss.md) belegen beide E2E-Läufe
in Folge auf dem sauberen Arbeitsbaum des Zweigs. Alle 485 Fälle bestanden ohne Auslassungen.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit | Gleichzeitig laufende Targets |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `40095d977` | 0 | 470 | 821,266 s | 1963 s | `gates` von odata-recorder, `schema-generate`, `docs-check`, `test` |
| `make keycloak-e2e-embedded` | `40095d977` | 0 | 14 + 1 | 0,219 s | 200 s | `test` von odata-recorder |

Auf `legion7i16` mit 20 logischen CPUs und 31 GiB RAM waren 2 GiB Reserve vorgesehen.
Jeder Gradle-Scope hatte 300 % CPU und 4 GiB, PostgreSQL 200 % und 1 GiB, jeder Archivplatz
100 % und 512 MiB. Einschließlich der Beobachtung mit 100 % und 256 MiB buchte Embedded mit vier
Archivplätzen 7,25 GiB. Der zweite Lauf mit zwei Archivplätzen und exklusivem Keycloak
(200 %, 1,5 GiB) buchte 7,75 GiB. Die Scopes nutzten 700,544 bzw. 149,708 CPU-Sekunden
bei 5,498 bzw. 5,699 Sekunden Drosselung. Dienstmessungen und Isolation stehen im Abschlussbericht nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Die [Laufzeiten](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-562.md)
ergeben ohne Wartezeit 2163 Sekunden. Damit überschreiten sie die Schwelle von 1200 Sekunden.
Die [Wellen-Closure](../wave-004-kern.md) wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.

### Steering-Loop-Eintrag

**Geschärfte Prüfregel.** Ein Vertragsfall, der eine Abweisung verlangt, muss den auslösenden Aufruf
beobachten. Bei `confirm` ohne Sperre vergleicht der Fall die Ausnahme am Speicher mit der am
Transaktionsausgang. Nach einem Konflikt prüft er erst die Folgeaufrufe und dann den Abschluss.
`StandCauseOperationTest` verlegt die Ausnahme unter anderem auf das Öffnen und eine gültige Sperre.
Beides muss im Bericht `FAIL` ergeben. `UNAVAILABLE` und `OUTCOME_UNKNOWN` ergeben `ERROR`.
So lässt sich eine eigene zulässige Ausnahme des Adapters von einer zu frühen Abweisung unterscheiden.

**Register.** Für F-10 und F-11 gibt es wie bei slice-446 einen gemeinsamen Beleg zur Ausnahmezuordnung.
Das Risiko aus §6 bleibt offen. Die [Wellen-Closure](../wave-004-kern.md) prüft die drei Paarungen
und liest die beiden Einträge, die mit diesem Slice die Schwelle erreichen. Sie betreffen die zulässigen
Ausnahmen eines Adapters und die Kosten der Seitensuche.

- [Gebundenes Double](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/evidence/slice-562.md)
- [Leere Abfrage nach Abbruch](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-562.md)
- [Mengen, Rollenwahl und Zeitpunkte](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-562.md)
- [Erreichbarer Eintrag](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-562.md)
- [Eigene Ausnahme](../observations/BEO-ALL/vertragsfall-verlangt-verhalten-eines-ziels/evidence/slice-562.md)
- [Herkunft vor dem Schreiben](../observations/BEO-ALL/falltabelle-beschreibt-anderen-ablauf/evidence/slice-562.md)
- [Ausnahmezuordnung](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/evidence/slice-562.md)
- [Kosten je Seite](../observations/BEO-ALL/abfrageplan-bei-anderer-verteilung-offen/evidence/slice-562.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
die Persistenz, `blf-testing`, IAM, Referenzanwendung, Werkzeuge, Sensoren und Dokumentation.

**Vorgelagert — offene Beobachtungen sichten:** [Register](../observations/README.md) am 2026-12-30
erneut gesichtet. `BEO-ALL/start-vor-erfuelltem-trigger` betrifft die Prüfungen in §4,
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` die Aufruferliste und B2 bis B4,
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` die Satztabelle und
`BEO-ALL/kern-ohne-neue-spalte-nach-dem-upgrade` die Betriebsanleitung zu B11.

Alle berührten Sub-Areas GF.
