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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md).

**Berührte Spec-Stellen:** `SPEC-256` Nr. 1 · `SPEC-386` Nr. 6 · `SPEC-428` Nr. 3 bis 8 · `SPEC-441` Nr. 2 i) ·
`SPEC-441` Nr. 9 · `SPEC-514` · `SPEC-203` · `SPEC-542` Anm. 10 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-572)

**Autor:** Codex (Planner). **Datum:** 2026-12-20. Parallelstart geplant am 2026-12-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Beide Referenzkompositionen schützen Modulschreibvorgänge bis zum Transaktionsende. Der Betreiber kann ein
nachweislich leeres Modul austragen, sobald seine letzte Bindung und sein letzter aufgenommener Schreibvorgang enden.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md)): Den Nachweis der
Tabellen baut [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md), Port
und Vertragsfall [slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md);
hier werden
beide gebunden. Den Vertrag entscheidet
[slice-560](../done/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md), Verzeichnis und Werkzeug
liefert [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md).

**Reihenfolge.** A baut und prüft den Schutz einer Transaktion mit einer bereits erworbenen Bindung.
Der Port und sein Speicherdouble liegen mit slice-772 auf `main`. Die Zuordnung zu den Startphasen und
Schreibwegen beider Kompositionen, das Werkzeug und die Messung folgen gemeinsam in B nach §4.
Die Hülle allein erreicht keinen produktiven Einstieg. Erst beide Teile zusammen gehen nach `main`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Rückkehr nach `CREATED`, kein neuer Versuch derselben Komposition, kein Übergang nach `CLOSED` —
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) baut den Lebenszyklus.
- Kein Löschlauf eines Mandanten —
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Kein DDL durch die Laufzeit. Der Betreiber führt es nach `SPEC-256` aus. K4 schützt die Bereitstellung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Bindung:** Beide Kompositionen binden ihre Module vor dem Eintragen und schützen jede schreibende Transaktion
      vor der Facharbeit. Nach dem Verlust schreibt die Instanz nichts; jede weitere Transaktion ist `UNAVAILABLE`,
      und Driving Ports melden `NOT_INITIALIZED`. Den Übergang nach `CLOSED` und den neuen Versuch derselben
      Komposition baut [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- [ ] **Austragen:** Der Werkzeuglauf erwirbt zuerst den Ausschluss und prüft darunter den Nachweis aus
      [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md). Die
      Anleitung nennt Verbindungsbudget, Stilllegung alter Schreiber vor dem ersten Einsatz, `IN_USE` und technische
      Fehler.
- [ ] **Aufwand:** `make skalierungsmessung` nennt im selben Profil Durchsatz und Sitzungen vor und nach dem Schutz.
- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün. Nennt `make stempel-check` eine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Danach ist keine solche Einheit offen.
- [ ] Wegen der Änderungen unter `referenzanwendung/` fährt die Closure alle E2E-Targets nach `SPEC-542` Anm. 10
      Nr. 1 und 7 nacheinander nach dem letzten Merge von `main` auf dem Lieferstand
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). §7 nennt je Target
      Commit, Exit, Rechnerprofil, Limits, gleichzeitig laufende Targets, Wartezeit ab erster Anfrage und Laufzeit.
      Überlappungen mit anderen Slices verlangen den Nachweis nach
      [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md). Für RAM-Buchung und CPU-Limits gilt
      [ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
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

### A. Schutz innerhalb der laufenden Transaktion

**Abgleich vor A** auf `main` bei `b49f5dfac` am 2026-12-30. Der Implementer hat §4 auf den
Arbeitsbäumen von 304 samt beiden Prüfbäumen, 562, 699, dem Hauptzweig und dem eigenen Zweig wiederholt.
Beide neuen Pfade sind frei. `Persistence.kt` und `ModuleUseStore.kt` legen dieselben Verträge fest.
`MemoryDatabase.kt` in 562 ergänzt die Sperren für Urheberbestätigungen unabhängig von der Modulbindung.
`blf-testing` bindet die Engine im Testquellsatz ein. Vorhandene Fälle bleiben am Ort.

**Gelesen wurden** auch `SPEC-441` Nr. 2 a), b) und e). In `MemoryModuleUseStore.kt` nimmt
`Binding.protect` die geteilten Sperren auf die Arbeitstransaktion und prüft dann den Zustand der Bindung.
`Binding.close` gibt deren eigene Sperren frei. In `MemoryDatabase.kt` gibt `MemoryUnitOfWork.execute` die
Sperren der Arbeitstransaktion im `finally` frei. Deshalb prüft A3 nach dem Schließen beide Namen zunächst
bei laufender Arbeit und erneut nach der Rückkehr bzw. der Ausnahme.

**Benannt statt gebaut.** Von den Lieferpunkten prüft A den Transaktionsschutz innerhalb der Bindung.
Start und Anschluss aus 316 und 564, Austragen mit dem Nachweis aus 771, Einbindung des Ports aus 772
und Aufwand aus 560 folgen in B gemäß Satztabelle. Die Ausschlüsse in §1 gelten für beide Teile.
Die folgenden Grenzen berühren keine weitergehende Zusage der DoD.

| Anforderung | Grenz- und Negativfälle außerhalb des Wegs |
|---|---|
| [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | Über die Vertragsfälle aus 772 hinaus bleiben eigene Driving und Driven Adapter, Verstöße gegen Fehler- oder Idempotenzsemantik und ausschließlich interne Ports bei den jeweiligen Portprüfungen. Entscheid und Höhe der Versionsanhebung sowie ein ungenehmigter ABI-Bruch gehören zur Releaseprüfung. |
| [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | Die Sperre während eines Auftrags und dessen ungeklärter Ausgang, Löschfrist, Rücknahme, erneute Löschung nach Restore und ausstehende Schlüsselvernichtung bleiben bei der Mandantenverwaltung. Dasselbe gilt für fehlende Berechtigung, Datenzugriff, Sperren des eigenen Mandanten und verbotene Zustandswechsel einschließlich Kennungswiederverwendung und zu kurzer Frist. K8 betrifft das Löschprotokoll nach Austragung, der Löschlauf liegt bei slice-510. |
| [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | Payload-Scanner und Prüfung des Löschumfangs bleiben außerhalb des Modulschutzes. K7 und K11 verhindern die Austragung bei belegten Tabellen. |

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ModuleWriteUnitOfWork.kt` | neu | Der Kern umhüllt eine `UnitOfWork` mit dem `ModuleUse` derselben Installation. In `execute` erhält `protect` vor `work` exakt dessen Transaktion. |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/engine/ModuleWriteUnitOfWorkTest.kt` | neu | A1 bis A3 am Kerneinstieg mit `MemoryUnitOfWork` und `MemoryModuleUseStore` derselben `MemoryDatabase`. Der Werkzeugzugriff verwendet eine unabhängige Installationstransaktion. |
| `harness/README.md` §Sensors, `harness/sensors/test.md` | ergänzen | Im Fall-Commit allein den Hinweis auf A1 bis A3 in der Zeile von `make test` und den eigenen Absatz zu diesen Fällen aufnehmen (`AGENTS.md` §4). |

Der Aufrufer hält die Bindung über die Transaktionen hinweg. Die Hülle öffnet keine eigene Transaktion,
bindet kein Modul neu und schließt keine Bindung. Sie hat keinen Schalter für ungeschützte Arbeit.
Der Test führt `execute` über die Hülle aus. Ein mitlesender `ModuleUse` delegiert an die Bindung des
Speicherdoubles und zeichnet die übergebene Transaktion und die Reihenfolge auf.

| Zelle | Fall je in `TransactionScope.Installation` und `TransactionScope.Tenant` | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| A1 | Zwei Aufrufe derselben Hülle mit gültiger Bindung | Jeweils Schutz vor dem ersten Fachzugriff, dieselbe `tx` für Schutz und Arbeit im verlangten Raum, Ergebnis unverändert, Bindung bleibt wirksam | Unit | Schutz nur beim ersten Aufruf, nach `work` oder in einer zweiten Transaktion |
| A2 | Bindung vor dem Aufruf geschlossen, danach erneuter Versuch mit alter Hülle bei neuer Bindung desselben Namens | Beide Aufrufe liefern `TransactionFailed(UNAVAILABLE)` ohne Aufruf von `work`, über die neue Bindung gelingt die Arbeit | Unit | Schutz in einem Raum übersprungen oder Fehler übergangen |
| A3 | Bindung für zwei Namen innerhalb von `work` schließen, Ausschluss je Name versuchen, Arbeit mit Ergebnis oder eigener Ausnahme beenden | Beide Ausschlüsse scheitern bis Commit bzw. Rollback und gelingen danach. Ergebnis bzw. Ausnahme erreicht den Aufrufer ohne Wiederholung. | Unit | Schutz vor dem Aufruf in eigener Transaktion beendet, Ausnahme verschluckt oder Arbeit wiederholt |

Der Implementer prüft A mit `make test` und die Mutationen in Wegwerfkopien des committeten Stands.
Er kontrolliert die Fälle im Bericht von `blf-testing`. Erzeugnisse aus diesen Proben bleiben in den Kopien.
Die A-Fälle belegen die Hülle. K3 belegt ihren Anschluss am produktiven Einstieg.

### B. Bindung, Austragen und Nachweise auf dem übergebenen Stand

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ModuleRegistry.kt`, `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ReferenceModuleRegistry.kt` | update | Bindung vor dem Eintragen, Werkzeuglauf unter Ausschluss |
| `Basiskomposition.kt`, `BlfModelComposition.kt` und `CalculationMessaging.kt` ebenda | anbinden | Schutz aller schreibfähigen Transaktionen einschließlich Registrierung und Rücknahmen, eigene physische Sitzung für `PostgresModuleUseStore` außerhalb des Arbeitsvorrats |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresUnitOfWork.kt` und dort `PostgresPolicyBudget.kt` | update | `rightsSnapshot` weist schreibende Operationen ab |
| `blf-persistence-postgresql` mit `PostgresReplayCatalogSetup.kt` (`newInstallation`, `adopt`, `adoptModules`, `migrate`, `migrateModules`), `PostgresValueFormUpgrade.kt` und `ProcessActivationInstallation.java` | ergänzen | Ausschluss ohne Warten vor Bereitstellung und Upgrades |
| `referenzanwendung/src/main/` mit `Referenzschema.kt` und `RegistryTextUpgrade.kt` | ergänzen | Eintritt in die Bereitstellung und gemeinsame Sperre für den Text- und den Urheberwechsel |
| `blf-testing` mit `ModuleRegistryTest.kt`, `referenzanwendung/src/test/` mit `ManifestWiringTest.kt`, `ReferenceModuleBindingTest.kt`, `KompositionsStartTest.kt` und `ProvisioningModuleStartTest.kt` | ergänzen | K1 bis K3 und K10. `ManifestWiringTest` verlangt den Ausschluss vor dem Lesen und weist ein Gegenbeispiel ohne Ausschluss ab. |
| `blf-persistence-postgresql/src/integration/` mit `Modulnachweis.kt`, `Formtabellennachweis.kt`, `ReplayCatalogIntegrationTest.kt` und neu `ModuleWriteIntegrationTest.kt` | ergänzen | K4, K9 und K11 an der realen Datenhaltung |
| `referenzanwendung/src/durchstich/` mit `ModuleRegistryPostgresTest.kt`, `ModelRecalculationPostgresTest.kt`, `ProtectedValuesFixture.kt`, `PseudonymPurgeDurchstichTest.kt`, `RuntimeContractPostgresTest.kt`, `RegistryTextUpgradeDurchstichTest.kt`, `ObjectVersionProvenancePostgresTest.kt` und neu `ModuleWritePostgresTest.kt` | ergänzen | K3 und K5 bis K8 mit beiden regulären Kompositionen, K4 zusätzlich an den Upgrade-Einstiegen der Anwendung und K11 am Werkzeug |
| `referenzanwendung/src/messung/` mit `Replikat.kt` und `Verbindungen.kt`, `docs/user/betrieb-restore.md` | ergänzen | Messung und Umstieg |
| `harness/README.md` §Sensors und unter `harness/sensors/` die Dateien `test.md`, `integration-test.md`, `durchstich.md`, `skalierungsmessung.md` und `process-proof-check.md` | zusammenführen und ergänzen | Je verändertem Target im Fall- bzw. Bindungscommit die Zeile und zugehörige Beschreibung nachziehen |
| `tools/repo/process-proof/soll.tsv`, `tools/repo/process-proof/soll-jdk21.tsv`, `tools/repo/process-proof/soll-jdk25.tsv`, `docs/developer/spec-abdeckung.md`, `stempel/` | nachziehen bzw. erzeugen | Gemeinsamer Stand nach §4. Die Signaturen und das Fachschema bleiben gleich. |
| `blf-engine` mit `RecalculationRunner.kt`, `blf-catalog` mit `RulePackageCatalog.kt`, `PackageApprovals.kt`, `TenantAllowlist.kt` | ergänzen | K3 sperrt die schon veröffentlichten Empfänger `runDue`, `submit` und `activate` unmittelbar nach erkanntem Verlust. |
| `blf-security` mit `AdoptOperatorBindings.kt` | ergänzen | K3 bindet die Bereitschaft der Komposition an den veröffentlichten Empfänger der Betreiberübergabe. |
| `blf-engine` mit neu `ModuleWriteSession.kt` | ergänzen | Hält die Bindung der Komposition, schaltet ihre Arbeit nach bestätigter Registrierung frei und sperrt sie nach Verlust. |
| `referenzanwendung/src/test/` mit `ModulstartDatenbank.kt`, `TabellenDatenbank.kt`, `SperrfolgeAmPortTest.kt` und `RestoreStartReihenfolgeTest.kt` | ergänzen | JDBC-Doppel für die getrennte Sitzung und Bindung am selben Speicher wie die Prüfkomposition. |
| `docs/plan/adr/belege/0137/` mit `README.md`, `messbericht-slice-572.md`, `kerne.txt` und je `laeufe.tsv`, `pfade.txt`, `protokoll.txt`, `statistik.tsv` und `umgebung.txt` in `vorlauf/` und `nachlauf/` | neu | Der Bericht hält die Neubewertung mit beiden Messreihen und der Fremdlast fest. |
| `tools/repo/durchstich-schema.sh` (allein SQL-Zusammenbau), `docs/referenzanwendung/registry-text-upgrade.md` | ergänzen | K4 bindet das Vorskript zur Ersteinrichtung vor dem vom Generator gelieferten DDL. |
| `blf-persistence-postgresql/src/test/` mit `PostgresProcessActivationUpgradeTest.kt` | ergänzen | K4 bindet den Ausschluss in der JDBC-Probe vor der Tabellensperre. |
| `blf-persistence-postgresql` mit `PostgresModuleInventory.kt`, `AdvisoryLockKeys.kt`, `PostgresModuleUseStore.kt` und neu `ModuleSchemaExclusion.kt` | ergänzen | K4 bindet den Ausschluss an die Artefakte des Schemawechsels. |

**Abgleich nach der Übergabe.** Beide Kompositionen sind frei. Die Übergabe enthält alle in §3 B
vorausgesetzten Einstiege. Die Anwendung öffnet über `connections` frische physische Sitzungen.
Den Modulschutz erhält allein die schreibfähige Arbeit, auch beim Lesen über deren Einstieg.
Die Modellkomposition liest vor `attach` über einen Lesesnapshot. `IdentityArchiveStartup.initialize`
registriert bereits vor den weiteren Schritten. `ManifestWiringTest` prüft die JVM-Aufrufreihenfolge,
`ManifestStructureTest` die unveränderten Kernfunktionen. Der Startfall von 816 teilt mit K3 bis K8
die Hilfsfunktion in `DerivedSchemaProbe.kt`, deren vorhandener Parameter `modules` ausreicht.
Bei K4 zählen die Namen der Zuordnung vor und nach dem Wechsel. Auch bei einem Altbestand ohne
eingerichteten Nachweis liefern die beiden Inventare einer Modulmigration diese Namen.
Nur für einen zulässigen Altwechsel ohne bestimmbare Zuordnung versucht der Adapter einen
installationsweiten Ausschluss. Bindung, Schutz, Austragen und namentliche Schemawechsel halten dafür
eine gemeinsame Sperre. K4 prüft beide Richtungen. Der Ausschluss liefert keinen Herkunftsnachweis.
Für die Übernahme bleiben die vollständigen Unterlagen Pflicht. Ein widersprüchlicher Bestand hält
die Migration an. Die getrennte Übernahme aus den Unterlagen zur Sicherung bleibt bei 771.
Die Berechnungsstand- und Vermerkergänzungen sowie die Ersteinrichtung der Urheberträger ändern
nur Tabellen des Adaptergrundschemas. Ihre Wartungsbedingungen bleiben bestehen.
Der vorhandene `ReferenceBrokerReception` führt die Aufnahme über die geschützte Arbeit aus.
Das dauerhafte Brokermerkmal mit seiner Rücknahme und dem Fehler `PERSISTENCE_UNAVAILABLE` bei
gescheiterter Rücknahme gehört gemäß
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md)
zu [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
Es gibt auf diesem Stand keinen solchen Schreiber. K3 prüft die Aufnahme und die Sperre bei Verlust.
`close` endet weiterhin über den bestehenden expliziten Aufruf. Der automatische Übergang nach
`CLOSED` einschließlich Frist bleibt wie in §1 bei slice-522.
Den Eintrag prüft K7 als vollständige Verzeichniszeile. Das darin vorgesehene Merkmal
`keeps_restriction_log` gehört gemäß
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) §1 zu
[slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md).
Beide Kompositionen reichen dem direkten `RecalculationRunner` ihre `ModuleWriteSession`.
Die Prüfung am Eingang von `runDue` sperrt auch `AllTenants` vor dem Auflisten. Der Schutz beim
Eröffnen jeder Arbeit bleibt bestehen. Beide produktiven `RulePackageCatalog`-Empfänger erhalten
ihre `TenantAllowlist` mit derselben Bereitschaft wie die Objektports. `PackageApprovals` gibt
deren Zustand für `submit` und `activate` intern weiter. Die Aufrufer der übrigen Konstruktorform
nutzen die explizite Schlüsselliste ohne diese Bereitschaft. Beide Konstruktorformen bleiben bestehen.
Die gemeinsame Sensorfassung übernimmt die Beiträge aus 304, 562 und 699.
`ObjectVersionProvenanceUpgrade.install` nutzt `RegistryTextUpgrade.installBound`.
Die Prozessaktivierung erwirbt die Sperren in `ProcessActivationInstallation.java`.
Die Verteilung der Arbeit und die Freigabe nach Registrierung erfolgen in `ModuleWriteSession`.
`IdentityArchiveStartup` verwendet dieselbe geschützte Arbeit für Start und Rücknahmen.

**Abgleich.** Auf dem übernommenen Stand mit `git grep` alle Aufrufer von `UnitOfWork`, `rightsSnapshot`,
`registerForInitialization`, `ModuleRegistry`, `PostgresReplayCatalogSetup` und den Upgrade-Einstiegen samt
Doubles verfolgen. Der Abgleich erfasst auch die Startpfade mit und ohne Archiv, beide Initialisierungen von
`BlfModelComposition` sowie jede Quelle einer Arbeits- oder Bindungsverbindung. Die tatsächlich betroffenen
Dateien stehen vor der Änderung oder im selben Commit in dieser Tabelle. Das gilt auch bei Umzügen nach §4.
Die Registrierung ist bei nichtleerer Menge die erste geschützte Schreibtransaktion. Vorher sind nur Lesungen
zulässig. Erst ihr bestätigter Commit gibt weitere Schreibvorgänge frei.

**Gelesen wurden** auf `main` bei `c8ce827ac` zusätzlich `SPEC-446` Nr. 1 und 2 sowie folgende Wege.

- **K3.** Die `Basiskomposition` veröffentlicht `RuleRuntime` über `RuntimeBinding`, die
  `BlfModelComposition` gibt den Port direkt aus. K3 verfolgt `validate`, `evaluate`,
  `findByAttribute` und `analyzeDependencies` über `RuleRuntime`, `AttributeSelection` und
  `DependencyAnalysis`. Auch als Leseweg bleibt die reguläre `unitOfWork` geschützt.
  Auf eine Lesung kann eine eigene Schreibtransaktion folgen (`RuleRuntime.record`,
  `AttributeSelection.record` oder `ObjectTransactions.reject`). K3 prüft an einer
  auditpflichtigen Abfrage den Verlust zwischen Lesung und Audit. Die Schreibtransaktion
  scheitert vor dem Rechtezähler und hinterlässt kein Ereignis. Nach erkanntem Verlust
  melden alle vier Operationen in beiden Kompositionen `NOT_INITIALIZED`.
- **K4.** `Referenzschema.standCauseUpgrade` ruft für `stand-cause-confirmation-upgrade`
  `PostgresStandCauseConfirmationUpgrade.install` auf. Das erzeugte DDL (Fixture `urheberbestaetigung/up.sql`)
  ergänzt allein `confirmed_by` und `confirmed_from` in `blf_stand_cause`, einer Tabelle des
  Adaptergrundschemas für `StandCauseStore`. Es ändert weder Modultabellen noch ihre Zuordnung
  (`SPEC-256` Nr. 1). Für diesen Schritt gibt es daher keinen betroffenen Artefaktnamen für
  Belegungsfall und Mutation. Alle Schreiber bleiben für das Upgrade wie vorgeschrieben angehalten.

- **K4 an der Übernahme fehlender Formtabellen.** `PseudonymPurgeDurchstichTest` prüft das
  generierte DDL über `ValueFormUpgradeFixture.install` und `PostgresValueFormUpgrade.install`.
  Bei laufender Bindung ist die Übernahme gesperrt. Nach Stilllegung beider Instanzen richtet
  dieselbe Übernahme die fehlende Tabelle ein. Eine neu gestartete Instanz setzt genau den
  quarantänisierten Lauf nach Freigabe fort. Die Gegenprobe entfernt an diesem Einstieg
  den Ausschluss vor der Übernahme.

**Präzisierung aus dem Review vom 2026-12-31.** Die bisherigen Fälle bleiben bestehen.

- K3 umfasst den bereits gebundenen Empfänger in der Modellkomposition. Ein zweites
  `attach` scheitert unter derselben Startkontrolle wie `initialize`, ohne die bestätigte
  Bindung zu schließen. Eine weitere geschützte Arbeit muss gelingen. Die Gegenprobe
  zieht die Vorbedingung in die Rücknahme eines begonnenen Starts.
- K3 prüft nach erkanntem Verlust auch `OperatorBindingPort.apply` an der zuvor
  gespeicherten konkreten Instanz. Erwartet ist `NOT_INITIALIZED`. Die Gegenprobe
  entfernt die Übergabe der Bereitschaft, die übrigen Produktionsprüfungen bleiben wirksam.
- K4 verlangt bei der Übernahme fehlender Formtabellen den Veröffentlichungsausschluss
  vor der ersten Lesung des physischen Bestands. Eine konkurrierende Veröffentlichung
  beim ersten Lesen scheitert. Die Gegenprobe verschiebt den Ausschluss hinter die Lesung.
  Beim Text- und Urheberwechsel gilt für Herkunft, physischen Katalog und DDL dasselbe
  Schema. Ein vorangestelltes Fremdschema darf die Sperrmenge nicht ändern. Die Gegenprobe
  setzt den Suchpfad erst nach der Herkunftslesung.
  Auch eine mitgebrachte temporäre Tabelle darf weder den Modulnachweis noch den zugehörigen
  Bestandskatalog verdecken. `ModuleSchemaExclusion.forTables` weist eine abweichende Auflösung
  gegenüber `public` vor der Bestimmung der Eigentümer ab. Der Adapterfall umfasst beide Tabellen
  mit und ohne öffentliche Entsprechung. Die Gegenprobe entfernt diese Prüfung.
- K9 prüft die gemeinsame Zeilensperre mit einem unabhängigen Zugriff über
  `FOR UPDATE NOWAIT`. Das Verbot der schreibenden Anweisung gilt auch im Zeitbudget
  der Policy und für die per SELECT aufgerufene Löschfunktion des Tresors. Die
  Gegenproben entfernen die gemeinsame Zeilensperre, die Weitergabe der Prüfung oder
  den Ausschluss der Tresorfunktionen einzeln.

**Präzisierung aus der Verifikation vom 2026-12-31.** Die bisherigen Fälle bleiben bestehen.

- K3 prüft am gespeicherten Ergebnis von `Basiskomposition.issuerKeyRecord` beide
  Bereitschaftsmeldungen bei jedem Aufruf. Bei fehlender externer Bereitschaft und nach
  erkanntem Bindungsverlust trotz externer Bereitschaft gilt `NOT_INITIALIZED`.
  Der erste Verlust trifft den begonnenen Aufruf mit `PERSISTENCE_UNAVAILABLE`.
  Die Gegenproben lassen jeweils eine der Prüfungen weg.
- K11 richtet im selben Artefakt eine Ressource und den später entfallenden Typ ein.
  Unter Ausschluss prüfen beide Beobachtungen und die Entfernung zuerst die vollständige
  Leere, dann allein die Ressource und allein die frühere Historie mit Daten.
  Die Gegenproben übergehen die Ressource oder die Historie.
- K4, K10 und K11 prüfen im PostgreSQL-Adapter, dass Bereitstellung, Übernahme,
  Migration und Austragen dieselben Tabellen sehen. Ein sichtbarer Namenszwilling
  in einem vorangestellten oder temporären Schema darf weder eine fehlende Tabelle
  ersetzen noch eine bestehende verdecken. Das gilt auch für das Verzeichnis samt
  Sperrzeile, Herkunft, Bestandskatalog und die einzelnen Modultabellen.
  Die Gegenproben lassen die Prüfung vor Bereitstellung, am Verzeichnis und bei
  der unabhängigen Leerheitsprüfung aus. Der Fall am Vorskript prüft den erzeugten
  SQL-Text durch Ausführung. Ein Schemawechsel im Migrationsskript darf keinen
  abweichenden Stand veröffentlichen.

**Abgleich am 2026-12-31 mit
[ADR-0144](../../adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md)
und [ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md).**
In den übergebenen Pfaden von K4
gilt die Identität des Verzeichnisses auch für die Belegungsprüfung nach H13 von
slice-771. Die Übernahme liest das bestehende Verzeichnis in derselben offenen Transaktion
über den dedizierten Zugang unter gemeinsamem Schlüssel vor der exklusiven Tabellensperre
der Veröffentlichung. Ohne Verzeichnis gilt die Altbestandsgrenze von H13.
Die Gegenprobe übergeht den Schlüssel. Der Fall hält nur den tatsächlich ermittelten
Schlüssel eines Schreibzugangs. Zusätzlich prüft K4 nach jedem übergebenen Form-DDL
erneut dieselben Quellen und Ziele vor der Befüllung. Eine temporäre Tabelle im Skript
führt zur Rücknahme. Die Gegenprobe entfernt diese Folgeprüfung.
`ManifestStructureTest` und PERS-CT-31 bis PERS-CT-33 bleiben für die Verzeichnisketten
verbindlich, einschließlich ihrer Gegenproben. Die Pflichtports bleiben gleich.

**Katalogabgleich aus der Nachschau am 2026-12-31.** Eine temporäre Tabelle kann
auch einen Namen des Systemkatalogs verdecken. K4 und K11 verwenden dafür direkt
`pg_catalog` in den Abfragen zur Herkunft, zur Zuordnung im Veröffentlichungsskript,
zur physischen Struktur und zu den historischen Spalten. Dasselbe gilt für die
Primärschlüsselabfragen des RecordStore an den beiden reservierten Verzeichnistabellen.
Die echten Adapterfälle legen temporäre Namenszwillinge an und prüfen Prozess-DDL mit
Fortschreibung, nicht zugeordnete Tabelle im Skript, physischen Katalog sowie
Registrierung und Lesezugang. Die Gegenproben entfernen die Qualifizierung.
Gleiche Operationen am regulären Bestand verlangen weder eine andere Startfolge
noch zusätzliche Anweisungen. Der Zugriff auf andere RecordStore-Tabellen bleibt gleich.

**K10 und K11 bei fehlender Pflichtquelle.** Fehlt im PostgreSQL-Adapter das Verzeichnis
oder seine Sperrtabelle vollständig, liefert der Werkzeugweg den vereinbarten Lesefehler.
Je ein Fall verwendet einen frischen Adapter ohne bereits gelesene Schlüsselspalten und
verlangt `ManifestUnreadable`. Der Werkzeuglauf behandelt diesen Ausgang als `IN_USE`.
Gegenprobe ist die Schlüsselermittlung außerhalb der Fehlerbehandlung.

**K3 beim Registrieren ohne Pflichtquelle.** Die Übergabe für den Verzeichniszugang
gilt nach Abgleich am 2026-12-31 auch für den Start. Fehlende Schlüsselmetadaten
der Verzeichnis- oder Sperrtabelle führen beim frischen Lesen und Registrieren zum
selben Lesefehler. Der Start meldet dafür `PERSISTENCE_UNAVAILABLE`. Der echte
Adapterfall prüft beide Quellen. Der Startfall prüft die Fehlerform am Empfänger.
Die Gegenprobe lässt die erste Einfügung außerhalb der Fehlerbehandlung.
Auf dem Erfolgspfad bleiben Zahl und Reihenfolge der Datenbankzugriffe gleich.

**K4 beim Abgleich unbekannter Tabellen.** Die Übergabe für `ModuleOriginProof.kt`
umfasst auch die Auswahl der physischen Tabellen des Installationsschemas. Zusätzlich
zu den sichtbaren Tabellen prüft die Veröffentlichung sämtliche Tabellen in `public`
mit Präfix des Frameworks. Ein echter Fall verdeckt eine nicht zugeordnete Tabelle
mit einer temporären Sicht. Der zweite hält die Abweisung einer sichtbaren fremden
Tabelle fest. Die Gegenprobe beschränkt den Abgleich auf sichtbare Tabellen.

**K3 beim ersten Ausfall der Ausstellerprüfung.** In der JDBC-Probe fällt die
Bestätigung für den aufrufenden Faden aus. Ein konkurrierender Archivzugriff
darf diesen ersten Fehler vor der Ausstellerprüfung nicht auslösen. Der
anschließende Bereitschaftsverlust gilt weiterhin für alle Aufrufer.

**Struktur der Proben.** In `ModuleWriteIntegrationTest.kt` trennen
`ModuleWriteIntegrationTest` und `ModuleInventoryIntegrationTest` die Fälle zu
Sperren und Lesesichten von den Fällen zur Herkunft und physischen Zuordnung.
Die JDBC-Proben trennen die Sperranforderung von der Herkunftslesung und die
Bestätigung von der Schlüsselabfrage. Alle bisherigen Aufrufe, Zusicherungen
und die Auswahl der Testeinheiten bleiben erhalten. Die Fallnamen werden vor
und nach der Aufteilung gegeneinander geprüft.

**Schreibwege:**

| Weg | Behandlung |
|---|---|
| `unitOfWork` beider Kompositionen, auch Worker, Hintergrundarbeit, Broker-Eingang, Start und Rücknahmen | bei nichtleerer Modulmenge über die Hülle aus A geschützt |
| `PostgresUnitOfWork.rightsSnapshot` | bleibt ohne Modulschutz, wird dafür nachweislich nicht schreibfähig: Der Adapter weist in dieser Betriebsart jede schreibende Operation vor der Anweisung als Programmfehler ab. `READ ONLY` scheidet aus, weil der Leseweg den Mandantensatz mit `FOR SHARE` sperrt |
| `PostgresUnitOfWork.readOnlySnapshot` | nur lesend, unverändert |
| Upgrade-Targets und Schemabereitstellung | erwerben den Ausschluss der betroffenen Artefakte, ohne zu warten, und enden bei Belegung ohne Änderung; der Erwerb liegt vor dem DDL und vor `LOCK TABLE` in `ModuleOriginProof.publication`, das auf laufende Schreiber wartet. Betroffen sind die Artefakte der Zuordnung davor und danach |

**Aufbau der E2E-Fälle:** Ohne Nachweis der Modultabellen endet jedes Austragen mit `IN_USE`. K5 bis K8 richten
ihn deshalb ein (`installDerivedSchema` mit `modules` aus `Referenzschema.moduleInventory`); sonst wäre K7 aus dem
falschen Grund grün.

Die geprüften Aufrufer von `rightsSnapshot` benötigen allein Leseoperationen und die gemeinsame Sperre.

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| K1 | leere Modulmenge mit und ohne Port, nichtleere ohne Port | Start ohne Portaufruf, Sitzung oder Registrierungscommit bei leerer Menge, sonst `PORT_NOT_CONFIGURED` mit `ModuleUseStore` | Unit | Port immer bzw. nie verlangt, leere Menge eingetragen |
| K2 | Binden scheitert, Bestätigen beim Eintragen scheitert, Registrierungscommit bleibt unbestätigt | Bei Binde- und Bestätigungsfehler `PORT_UNAVAILABLE` ohne Eintrag. Keine weitere Schreibfreigabe ohne bestätigten Commit. Keine Sperre bleibt nach den Rücknahmen. | Unit | Eintragen vor der Bindung, Freigabe vor Commit, Bindung bleibt offen |
| K3 | je schreibfähigem Einstieg der Kompositionen vor und nach Verlust, einschließlich Registrierung, Rücknahmen, Worker und Broker | Schutz vor Facharbeit und Rechtezähler. Betroffene Transaktion `UNAVAILABLE` ohne Fachwirkung, danach Driving Ports `NOT_INITIALIZED`. Startfehler siehe K2, Rücknahme des künftigen Brokermerkmals siehe Abgleich (slice-512). | Unit, dazu E2E für Objektbefehl, Worker und Laufzeitport in `ModuleWritePostgresTest.kt` | ein Weg ohne Hülle, insbesondere beim getrennten Audit, Schutz erst nach dem Zähler, erneute Freigabe nach Verlust |
| K4 | je Upgrade und Bereitstellung mit betroffenen Artefakten bei laufender Bindung, offenem Schutz nach deren Ende oder Werkzeuglauf, je betroffener Name vor bzw. nach der Änderung, dazu freier Bestand | ohne Warten und ohne Änderung bei Belegung, sonst Schema und Nachweis gemeinsam veröffentlicht | Integration am Adapter, zusätzlich E2E für Einstiege der Anwendung | Ausschluss fehlt, kommt nach der Tabellensperre oder übergeht einen betroffenen Namen des Ausgangs- oder Zielstands |
| K5 | zwei Instanzen, eine beendet; Werkzeug; danach die zweite beendet | `IN_USE`, dann bei Leere `DEREGISTERED` | E2E | eine Bindung genügt nicht zum Halten |
| K6 | Werkzeug prüft, während eine Instanz startet, auch ohne Verzeichniszeile. Danach startet ein neues Replikat mit denselben Namen. | Der erste Start scheitert mit `PORT_UNAVAILABLE` ohne Schreiben. Nach Werkzeugende trägt das neue Replikat das Modul wieder ein und schreibt. Der Eintrag gilt auch im zweiten Mandanten. Die alte verlorene Bindung aus K3 bleibt unwirksam. | E2E | Ausschluss nur auf der Verzeichniszeile, erneutes Schreiben ohne Registrierung, alte Bindung durch neue ersetzt |
| K7 | Modul mit Daten, alle Instanzen beendet | `IN_USE`, gesamte Verzeichniszeile unverändert, Merkmal bei slice-565 | E2E | Leerheit nicht geprüft |
| K8 | Austragen, danach Mandanten löschen bzw. Löschprotokoll anwenden ohne das Modul | gelingt ohne das Modul; mit Daten wäre das Austragen abgewiesen (K7) | E2E, Löschprotokoll; Löschlauf Ausnahme: [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Eintrag bleibt nach `DEREGISTERED` |
| K9 | schreibende Operation in einer Transaktion aus `rightsSnapshot` | Programmfehler vor der Anweisung; Lesen samt Sperre des Mandantensatzes gelingt | Integration | Prüfung der Betriebsart entfernt |
| K10 | Werkzeug ohne Deklaration, belegter Name, fehlender aktiver Nachweis, Lesefehler, bestätigter oder unbekannter Commit, Eintrag vorhanden oder schon entfernt | `IN_USE` ohne Änderung bei fehlender Deklaration, Belegung oder fehlendem Nachweis, bei Lesefehler erst nach Rollback. `DEREGISTERED` und `INFO` mit Namen erst nach bestätigtem Commit, bei unbekanntem Ausgang technischer Fehler ohne Erfolgsmeldung. | Unit | erst lesen, dann ausschließen, aktiven Nachweis umgehen, Erfolg vor Commit oder bei ungewissem Ausgang melden |
| K11 | Sicherung mit Ressource und früherem Layout, Daten nur dort oder nur in der Historie, fehlende Herkunft bei Leere, belegte Leere | Adapter verweigert die Entfernung außer bei vollständig nachgewiesener Leere. Werkzeug liefert entsprechend `IN_USE` bzw. `DEREGISTERED`. | Integration an `tryExclude`, `provenEmpty` und Manifest unter derselben Sperre, E2E am Werkzeug | nur aktuelle Tabellen prüfen, fehlende Herkunft als Leere behandeln |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-428` Nr. 3 c): Portpflicht, Ausfall beim Binden | K1, K2 |
| `SPEC-428` Nr. 8 a): Bindung vor dem Eintragen, Schutz jeder Transaktion | A1 bis A3, K2, K3 einschließlich bestehender Rücknahmen, Brokermerkmal bei slice-512 |
| `SPEC-428` Nr. 8 a): Verlust vor bzw. in `READY`, `CLOSED`, neuer Versuch | K3 für das Schreiben; Ausnahme: übrige Teile [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| `SPEC-428` Nr. 8 b) bis f): Ausschluss, Sperrpunkt, aktive und installierte Nachweise, Meldung nach Commit | K5 bis K8, K10 und K11. Die Strukturprüfungen in B verwerfen den fehlenden Ausschluss. |
| `SPEC-256` Nr. 1: Ausschluss während einer Schemaänderung | K4; Nachweis Ausnahme: [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) |
| `SPEC-441` Nr. 2 i) und 9, `SPEC-514` | Port und Sitzung aus [slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md), Aufruf in A1 bis A3 und K1 bis K11, Budget in Anleitung und Messung |
| `SPEC-386` Nr. 6: Schutz vor dem Rechtezähler | K3; `rightsSnapshot` schreibt nicht, K9 |
| Fitness Function [ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md), Portfall und PostgreSQL-Integration | `PERS-CT-30` im Bericht von `make contract-test` und Sitzungsfälle aus slice-772 mit `make integration-test-blf-persistence-postgresql` erneut belegen |
| Bestandsmigration | K11 mit `make integration-test-blf-persistence-postgresql`, Werkzeug zusätzlich mit `make e2e-embedded` |
| Lebenszyklus | K1 bis K3 in `make test`. Wiederholung derselben Komposition, `CREATED`, Frist und `CLOSED` in L-1 bis L-3 von slice-522 |
| Reguläre Komposition | K3, K5 bis K8 in `make e2e-embedded` |
| DoD Bindung / Austragen / Aufwand | A1 bis A3 und K1 bis K3, K9 / K4 bis K8, K10 und K11 sowie Anleitung gegen K5 und K10 / Messlauf nach `SPEC-203` |

**Messung:** Sie nennt für dasselbe schreibende Profil Stand, Arbeitsvorrat, Replikate, zusätzliche Sitzungen und
Durchsatz vor und nach dem Schutz. Der Vorlauf verwendet den integrierten Stand vor der Verdrahtung,
der Nachlauf den Lieferstand. Die Messung belegt die Bestätigung auf der Bindungssitzung. Ein Durchlauf
ohne Bestätigung trägt den Nachweis nicht. Verfehlt das Profil sein Ziel, geht der Befund nach dem
Re-Evaluierungs-Trigger der Entscheidung an den Architect.

**Gemeinsame Nachweise.** Nach der Übergabe prüft 572 das Delta beider JDKs vor dem Nachzug der
Deskriptoren einschließlich beider Konstruktoren in `soll.tsv`. `make process-proof-check` und
`make port-signaturen-check` müssen die Vorgänger einschließlich der Urheber- und Prozesssignaturen
erhalten. Die Generator-Einheit prüft Archivschema und Migrationspaare einschließlich der Urheberbestätigung.
Erforderliche DDL erzeugt `make integration-ddl-schreiben-blf-persistence-postgresql`. Die Sensorangaben
und Berichte führen die Fälle von 304, 562 und 699 neben den neuen Fällen. Auf dem gemeinsamen Stand folgen
`make test`, `make contract-test` und `make integration-test-blf-persistence-postgresql` einschließlich
der Vertragsberichte und anschließend `make spec-abdeckung`. Vor jeder erneuten Integration gilt die
Reihenfolge der Vorläufe im [Sensor](../../../../harness/sensors/integration-test.md). Stempel entstehen
allein in den Läufen ihrer Einheiten. Alle Pflichten aus §2 gelten auf dem gemeinsamen Stand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md) und
[slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md)
liegen auf `main` in `done/`. Das [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md) ist eingearbeitet,
die Nachschau bestanden. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-772
und slice-316.

**Start von A.** Allein für die isolierte Hülle aus §3 A darf der Anspruch vor der Übergabe der
Basiskomposition erfolgen. Vorher liegen das unabhängige Planreview zum Parallelstart ohne blockierenden
Befund und der erneute Pfadabgleich vor. Der Planner prüft §3 und §4 auf `main` und allen laufenden
Zweigen, `git diff --name-only main...<zweig>` und `git status --short --untracked-files=all` in deren
Arbeitsbäumen. Er hält das Ergebnis hier fest. Niemand sonst beansprucht die beiden Kotlin-Dateien aus A
oder ändert deren vorausgesetzten Vertrag (`UnitOfWork`, `Transaction`, `ModuleUse` und `ModuleUseStore`).
Der Anspruch liegt vor dem Bau auf `main`. Ein eigener Implementer übernimmt den Slice in eigenem Zweig
und Arbeitsbaum und wiederholt den Abgleich vor dem ersten Code.

**Pfadabgleich am 2026-12-30.** Auf `main` bei `2b630e52b`, den Zweigen und Arbeitsbäumen von
[slice-304](../done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) einschließlich seiner
Prüfbäume, [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)
und [slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)
sind beide Kotlin-Pfade aus A frei. 304 belegt die beiden Kompositionen und ihre Laufzeitbindung,
562 auch `PostgresUnitOfWork.kt` und `MemoryDatabase.kt`. Die zusätzlichen Sperren zur Bestätigung
der Urheber in `MemoryTransaction` ändern den von A verwendeten Modulschutz nicht. A verwendet die
vorhandenen Testbausteine unverändert. Die Nachweise der drei Vorgänger bleiben bei den jeweiligen Läufen.
Nach dem [Planreview zum Parallelstart](../../../reviews/2026-12-30-slice-572-plan-review-parallel.md)
ohne offenen Befund hat der Planner den Abgleich auf `main` bei `2b630e52b` wiederholt. Beide Kotlin-Pfade
sind frei. Die Verträge der Transaktion und der Modulbindung sind unverändert. Die Überschneidung in
`harness/README.md` und `harness/sensors/test.md` bleibt auf die eigenen Angaben aus §3 A begrenzt.

**Sperre bis B.** Neben dem eigenen Plan darf A nur die Dateien aus §3 A im eigenen Zweig ändern.
Auf den beiden Sensorpfaden gilt das allein für die Angaben zu A1 bis A3 im Fall-Commit. Gesperrt bleiben
alle übrigen Produkt- und Testpfade, insbesondere Port, Adapter, Start, Verzeichnis, Upgrade und gesamte
Referenzanwendung. Das gilt auch für Signaturstand, `soll.tsv` einschließlich beider JVM-Konstruktoren der
Basiskomposition, DDL, gemeinsame Sensorfassung, Matrix und Stempel. Kein Teil geht vorab nach `main`.

**Start von B.** 304, 562 und 699 liegen auf `main` in `done/`. Kein anderer Slice in `in-progress/`
ändert `Basiskomposition.kt`. Der Implementer hält hier die ausdrückliche Übergabe durch die Koordination
mit integriertem Hauptzweig-Commit und übergebenen Pfaden fest. Sie umfasst beide Kompositionen samt
Konstruktoren und Laufzeitfällen aus 304, Prozesslesung, Startfälle, Persistenz und Upgrade aus 562,
Prozessfortsetzung, Audit und Tests aus 699 sowie alle zugehörigen Signaturen, Deskriptoren, Sensoren,
DDL und Erzeugnisse. Erst danach übernimmt er diesen Stand in den eigenen Zweig, wiederholt den Abgleich
für sämtliche Pfade aus §3 und führt die Sensorangaben zusammen. Vorher verleiht auch ein unveränderter
Dateistand auf einem Vorgängerzweig keinen Anspruch auf diese Pfade. Die Integration auf `main` folgt
304 → 562 → 699 → 572.

**Übergabe am 2026-12-31.** Die Koordination übergibt auf `main` bei `a49c6856ba03a388797b777d23da2dd094cb2b5c`
beide Kompositionen mit Konstruktoren und Laufzeitfällen aus 304, Prozesslesung, Startfälle, Persistenz
und Upgrade aus 562, Prozessfortsetzung, Audit und Tests aus 699 sowie die zugehörigen Signaturen,
Deskriptoren, Sensoren, DDL und Erzeugnisse an 572 B. Die drei Vorgänger liegen in `done/`.
Die Kompositionen bleiben für 799 und 567 bis zu ihrer jeweiligen Übergabe gesperrt.


**Ergänzende Übergabe am 2026-12-31.** Die Koordination übergibt 572 in
`tools/repo/durchstich-schema.sh` allein den SQL-Zusammenbau ab `BEGIN` vor dem erzeugten DDL.
Die beiden Generatoraufrufe und ihre Ressourcen und Kennungen gehören 816. Der Vergleich mit
dem Zweig von 816 bestätigt die Trennung. `DerivedSchemaProbe.kt` bleibt unverändert.

**Direkte Empfänger am 2026-12-31.** Die Koordination übergibt 572 den Einstieg von `runDue`
in `RecalculationRunner.kt` und die Bereitschaft vor `submit` und `activate` in
`RulePackageCatalog.kt`. Hinzu kommen allein die interne Abfrage von `initialized` in
`TenantAllowlist.kt` und ihre Weitergabe in `PackageApprovals.kt`. Die Änderungen von 567 liegen
außerhalb von `runDue`. Der Import und der Rumpf von `apply` in `TenantAllowlist.kt` gehören 776 A.
Im isolierten Archiv lassen sich nach der Ergänzung beide Diffs getrennt und zusammen anwenden.
In `apply` bleibt die Activity-Abweisung von 776 A nach der bisherigen Bereitschaftsprüfung erhalten.
`runDue` prüft die Freigabe vor jeder Aufteilung, die Fehlerbehandlung von 567 bleibt erhalten.

**JDK-spezifische Sollformen am 2026-12-31.** Die Übergabe der Deskriptoren aus 562 umfasst die
Quellform von `ProcessActivationInstallation.java`. Die gemeinsame Methodenform steht in `soll.tsv`.
Die unterschiedlichen Ausgaben der Java-Compiler für die gesamte Quelldatei stehen in
`soll-jdk21.tsv` und `soll-jdk25.tsv`. Die Vergleichsläufe prüfen beide Ausgaben separat.

**Übergabe des gemeinsamen Stands am 2026-12-31.** Die Koordination übergibt den Stand von 816 auf
`main` bei `aca1cb45b6eea6e52478ef47db31f1fb32bdbe9f` samt den gemeinsamen Sensorangaben, dem
Startskript und den Erzeugnissen sowie die [Messbelege](../../adr/belege/0137/README.md).
Die Generatoraufrufe und Grenzen von 816 bleiben erhalten. Im gemeinsamen Skript läuft der Ausschluss
innerhalb derselben Transaktion vor dem DDL. Beim Abgleich stimmen die Pfadlisten der beiden Messungen
mit den Unterschieden zum gemeinsamen Hauptzweig-Vorgänger `a49c6856b` überein.

**Übergabe des Wiederherstellungsfalls am 2026-12-31.** Die Koordination übergibt
`PseudonymPurgeDurchstichTest.kt` und die zugehörigen Sensorangaben. Die Installation der fehlenden
Formtabelle erfordert das Ende der Bindungen. Die geprüften Hilfen `ProtectedValuesFixture` und
`ValueFormUpgradeFixture` bieten die benötigten Aufrufe. Der Schritt ändert allein den Testablauf.

**Übergabe für die Reviewkorrekturen am 2026-12-31.** Die Koordination übergibt auf
`main` bei `24c68a5bf` die Datei `AdoptOperatorBindings.kt` für K3 und
`Formtabellennachweis.kt` für K4. Der konkrete Empfänger, der vorhandene Konstruktor und der
Port der Betreiberübergabe bleiben erhalten. Die Erweiterung betrifft allein den Aufruf
von `apply` aus dem laufenden Betrieb. Die Wiederherstellung im Start bleibt möglich.
Der Einstieg von 776 B bleibt bis zur Übergabe nach 572 gesperrt.

**Übergabe für die Verifikation am 2026-12-31.** Auf `main` bei `24c68a5bf` übergibt die
Koordination im PostgreSQL-Adapter zusätzlich `PostgresInstallationModules.kt`,
`PostgresInstallationManifestStore.kt` und `ModuleOriginProof.kt` für die Prüfung der
verwendeten Tabellen in K4, K10 und K11. Die übrigen Pfade samt JDBC-Doppeln stehen in §3.

**Übergabe für die Katalogquellen am 2026-12-31.** Die Koordination übergibt auf
`main` bei `24c68a5bf` die direkten Katalogabfragen in `PostgresCatalogDigest.kt`,
`ObjectVersionProvenanceUpgrade.kt` und `PostgresStores.kt` sowie die SQL-Probe
`JdbcStandCausesTest.kt`. Die Übergabe von `PostgresInstallationManifestStore.kt` gilt
auch für die Fehlerbehandlung beim Fehlen der Verzeichnistabellen.

**Bei Überschneidung.** Fehlt eine Übergabe, ändert sich der vorausgesetzte Vertrag oder beansprucht ein
anderer Lauf einen betroffenen Pfad, ruht die betroffene Arbeit. Der Implementer meldet das der Koordination
vor der Änderung und setzt erst nach geklärter Übergabe und erneutem Abgleich fort.

**Berührungen:** [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
[slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-316](../done/slice-316-explizite-archivabschaltung-anbinden.md)
ändern `Basiskomposition.kt` und gehen voraus.
[slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) zieht
`BlfModelComposition.kt` um,
[slice-607](../open/slice-607-gemeinsame-bausteine-der-referenzanwendung-als-eigenes-projekt.md)
`ReferenceModuleRegistry.kt`; wer später startet, arbeitet am neuen Ort.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Upgrade-Targets (K4) gehen in einen eigenen Slice.
- `in-progress` → `open`: Ein produktiver Schreibweg erreicht nachweisbar keinen vom angenommenen Vertrag
  erreichbaren Transaktionseinstieg. §3 benennt den Aufrufer und die fehlende Zusage für die Rückgabe an den
  Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fälle für beide Kompositionen ergeben die Ausgänge in §3, und jede Mutation wird an ihrem Fall rot. In §7 stehen
Messung, Integrations- und E2E-Belege, Review und Verifikation sowie der Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Bestätigung auf derselben physischen Sitzung kann den Durchsatz paralleler Schreiber begrenzen. Messprofil und
  Ergebnisse stehen bei Closure in §7. **Ausgang:** bei Closure.
- Ein Einstieg kann die Hülle umgehen. K3 verfolgt jeden Weg, auch nach der Übergabe. **Ausgang:** bei Closure.
- Eine Übernahme kann Fälle oder Sensorangaben der Vorgänger verdrängen oder Stempel entwerten.
  §3 B gleicht die gemeinsamen Nachweise ab, §2 verlangt die Läufe auf dem Lieferstand. **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten.** Das [Register](../observations/README.md) wurde am
2026-12-30 erneut gesichtet. Für `BEO-ALL/aufwand-der-modulschreibbindung-ungemessen` liegen die Belege
von slice-560 und slice-772 vor. Die Vergleichsmessung in §3 trägt das Risiko aus §6. Die Closure hält
den Messausgang in §7 und im Register fest. `BEO-ALL/start-vor-erfuelltem-trigger` betrifft §4,
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` die Transaktionseinstiege und das externe Werkzeug,
`BEO-ALL/abschalten-erreicht-nicht-jeden-eingang` K3 und die Grenze zu slice-522,
`BEO-ALL/merge-nach-main-behaelt-veralteten-integrationsstempel` die Prüfung auf dem Lieferstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
