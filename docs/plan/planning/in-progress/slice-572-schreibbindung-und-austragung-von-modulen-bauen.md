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

**Berührte Spec-Stellen:** `SPEC-256` Nr. 1 · `SPEC-386` Nr. 6 · `SPEC-428` Nr. 2 b) und 3 bis 8 ·
`SPEC-441` Nr. 2 i) und 9 · `SPEC-446` Nr. 1, 2 und 5 · `SPEC-480` Nr. 6 f) (1) · `SPEC-514` ·
`SPEC-203` · `SPEC-542` Anm. 10 — gelesen, nicht geändert.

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

- [x] **Bindung:** Beide Kompositionen binden ihre Module vor dem Eintragen und schützen jede schreibende Transaktion
      vor der Facharbeit. Nach dem Verlust schreibt die Instanz nichts; jede weitere Transaktion ist `UNAVAILABLE`,
      und Driving Ports melden `NOT_INITIALIZED`. Den Übergang nach `CLOSED` und den neuen Versuch derselben
      Komposition baut [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- [x] **Austragen:** Der Werkzeuglauf erwirbt zuerst den Ausschluss und prüft darunter den Nachweis aus
      [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md). Die
      Anleitung nennt Verbindungsbudget, Stilllegung alter Schreiber vor dem ersten Einsatz, `IN_USE` und technische
      Fehler.
- [x] **Aufwand:** `make skalierungsmessung` nennt im selben Profil Durchsatz und Sitzungen vor und nach dem Schutz.
- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün. Nennt `make stempel-check` eine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Danach ist keine solche Einheit offen.
- [x] Wegen der Änderungen unter `referenzanwendung/` fährt die Closure alle E2E-Targets nach `SPEC-542` Anm. 10
      Nr. 1 und 7 nacheinander nach dem letzten Merge von `main` auf dem Lieferstand
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). §7 nennt je Target
      Commit, Exit, Rechnerprofil, Limits, gleichzeitig laufende Targets, Wartezeit ab erster Anfrage und Laufzeit.
      Überlappungen mit anderen Slices verlangen den Nachweis nach
      [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md). Für RAM-Buchung und CPU-Limits gilt
      [ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder
      eine weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine
      Beobachtung angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

**Gelesen wurden** auf `main` bei `c8ce827ac` zusätzlich `SPEC-446` Nr. 1 und 2 sowie die folgenden Wege.
Der ergänzende Abgleich am 31.12.2026 auf `272f27a37` umfasst die folgenden drei Stellen.

- `SPEC-446` Nr. 5. K4 und K10 prüfen am dedizierten Verzeichniszugang die gemeinsamen Schlüssel
  und die Quellen der Tabellen. `ModuleWriteIntegrationTest.kt` kennzeichnet die Fälle mit Nr. 5.
- `SPEC-480` Nr. 6 f) (1). `IssuerKeyRecordPort.isRecorded` ist ein Driving Port. K3 prüft den
  aufbewahrten Empfänger vor dem Zugriff auf die Kette. Der Fall in `KompositionsStartTest` trägt
  die Kennung von Nr. 6 f).
- `SPEC-428` Nr. 2 b). K3 prüft bei fehlender Bereitschaft auch die Betreiberübergabe und den
  Broker. Die Driving Ports weisen mit `NOT_INITIALIZED` ab, der `MessageIntakePort` antwortet
  `RETRY`. Der Verlustfall in `KompositionsStartTest` trägt die Kennung von Nr. 8 a).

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
| `SPEC-428` Nr. 2 b) und `SPEC-480` Nr. 6 f) (1) | K3 mit Betreiberübergabe, Broker und ausgegebenem Ausstellerport |
| `SPEC-446` Nr. 5 | K3, K4 und K10 mit Registrierung, gemeinsamem Schlüssel, Lesung und Austragen |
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
  Ergebnisse stehen in §7. **Ausgang:** weiter offen. Die Messung trennt den Anteil der Bestätigung
  nicht von den übrigen Kosten. Die Diagnose trägt
  [slice-819](../open/slice-819-skalierung-der-neuberechnung-mit-bestaetigter-modulbindung-eingrenzen.md).
- Ein Einstieg kann die Hülle umgehen. K3 verfolgt jeden Weg, auch nach der Übergabe.
  **Ausgang:** entfallen. Die Nachverifikation prüfte die Empfänger und Fabriken nach F-2 und V-1.
  Bei beiden Befunden blieb die Schreibsperre wirksam. Die Abweisung nach erkanntem Verlust ist korrigiert.
  Die getrennte Lücke beim Bestandsnachweis betrifft K4, K7, K10 und K11 in §7.
- Eine Übernahme kann Fälle oder Sensorangaben der Vorgänger verdrängen oder Stempel entwerten.
  §3 B gleicht die gemeinsamen Nachweise ab, §2 verlangt die Läufe auf dem Lieferstand.
  **Ausgang:** entfallen. Die Nachverifikation bestätigt den Abgleich von §3 B und §4 nach slice-304,
  slice-562 und slice-699 sowie die Übergaben zu slice-567, slice-776 und slice-816. Die gemeinsamen
  Nachweise, die abgeglichene Matrix und die gültigen Stempel auf dem Lieferstand stehen in §7.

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

**Abschluss am 31.12.2026.** Auf `272f27a37` bestanden alle 493 Fälle der beiden Abschlussläufe.

### Lieferung und Grenzen

- **Was hat funktioniert:** Für beide Kompositionen belegt je eine eigene Sitzung die nichtleere
  Modulmenge. Erst die bestätigte Registrierung gibt die Arbeit frei. Die Hülle schützt die Transaktion
  vor der Facharbeit. Bereits erworbene Sperren bestehen bis zum Transaktionsende. Eine neue Bindung
  kann der alten Instanz nach Sitzungsverlust keine Schreibberechtigung zurückgeben.
- Beim Verlust während eines protokollpflichtigen Aufrufs scheitert die Transaktion mit `UNAVAILABLE`.
  Die Abbildung kann `PERSISTENCE_UNAVAILABLE` ergeben. Nach erkanntem Verlust melden die Driving Ports
  `NOT_INITIALIZED`, der `MessageIntakePort` meldet `RETRY`. Die interne Übernahme `process.claim` meldet
  vor `CLOSED` `PERSISTENCE_UNAVAILABLE`.
- Das Werkzeug schließt den Namen vor der Prüfung aus, auch ohne Verzeichniszeile. Es prüft die aktiven
  und installierten Tabellen einschließlich früherer Layouts. Die Erfolgsmeldung folgt dem bestätigten Commit.
  Die [Anleitung](../../../user/betrieb-restore.md) nennt die Stilllegung alter Schreiber, das Sitzungsbudget,
  belegte Namen und technische Fehler.
- **Was ging anders als geplant:** K4 erfasst die Namen des alten und neuen Bestands. Für einen zulässigen
  Altwechsel mit unbestimmbarer Namensmenge verlangt die
  [Auslegung des Architects](../../../reviews/2026-12-31-slice-572-auslegung-k4.md) zu
  [ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 6 einen sicheren Ausschluss.
  Dafür versucht der Adapter die installationsweite Sperre exklusiv und ohne Warten. Die Sperre belegt
  keine Herkunft. Bei bekannt leerer Menge entfällt der exklusive Modulausschluss.
- **Steering-Loop-Eintrag:** Zwei Prüfungen können beide `IN_USE` liefern. Die erste K10-Probe ohne
  installierte Leerheitsprüfung blieb grün, weil bereits der aktive Nachweis fehlte. K10 stellt das aktive
  Layout bereit und zählt den folgenden Aufruf. Der Fall prüft zusätzlich die Rücknahme des Probeeintrags.
  Ohne die zweite Prüfung meldet die Variante `DEREGISTERED`. Die Probe zur verfrühten Erfolgsmeldung
  beobachtet den Logger des Empfängers. Der Messweg zählt in `Verbindungen.kt` die Bestätigungen je
  Replikat und erlaubt den Abgleich mit den Schreib-Commits.

### Planabgleich und Prüfungen

Der [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md) führte zur Aufteilung mit
[slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) und
[slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md).
Die Nachschau umfasst die Grenze zu slice-522, frühere Layouts, die Schreibwege und die Fallmatrix.
Der [Parallelstart](../../../reviews/2026-12-30-slice-572-plan-review-parallel.md) und die
[Ergänzung zu K3 und K4](../../../reviews/2026-12-30-slice-572-plan-review-b.md) wurden getrennt geprüft.

| Prüfweg | Beobachtung |
|---|---|
| A1 bis A3 | Je JDK 21 und 25 acht grüne Fälle in Installations- und Mandantenraum. 14 Mutationen ergaben je 46 Fehlschläge. |
| K1 bis K3 und K10 | Die Wiederholung der Unit-Proben ergab je JDK 32 Fehlschläge in elf Varianten. Die Umgehung der Schreibsitzung führte je JDK zu vier weiteren Fehlern. |
| Prozessformen und Verträge vor der Übernahme von slice-816 | Je JDK 4.056 geprüfte Formen nach Abgleich beider Konstruktoren. Der Vertragsbericht nennt 637 PASS. |
| PostgreSQL-Adapter | 277 PASS und 126 Vertragsbefunde einschließlich `PERS-CT-30`. Die Gegenprobe ergab fünf Fehlschläge, drei für K4 und je einen für K9 und K11. |
| Gemeinsamer Stand mit slice-816 | `make docs-check-host`, `make test`, `make contract-test` und `make integration-test` mit Exit 0. Archiv und Keycloak liefen gegen die Dienste. PostgreSQL hatte denselben geprüften Eingang. Alle fünf Integrations- und Generatoreinheiten PASS. |
| Matrix und Gates mit slice-816 | `make spec-abdeckung` mit 5.017 Fällen mit Kennung, 565 Festlegungen ohne Nachweis und null Befunden. `make gates` mit Exit 0. |
| Erster vollständiger Vorabtest | `make e2e-embedded` auf `2cbbde5ff` vor der Übernahme von slice-816, ohne Filter. 478 Fälle, 473 PASS, fünf Fehlschläge, keine Auslassung. Gradle-Exit 1, Make-Exit 2. |
| Gezielte Positivkontrolle | `make e2e-embedded` auf Basis `e71445c7a` mit Auswahl von `PseudonymPurgeDurchstichTest` im Prüfbaum. Alle sechs Fälle bestanden, Gradle- und Make-Exit 0. |
| Korrektur und Stempel | Dokuprüfung, `make test`, `make contract-test` und `make spec-abdeckung` mit Exit 0. 637 PASS im Vertragsbericht. Matrix unverändert. `5a7c121bb` enthält die Teststempel der Referenzanwendung für JDK 21 und 25 samt Messdatei für JDK 21. |
| Gates nach der Korrektur | Auf `5a7c121bb` endete `make gates` mit Exit 0. Stempel gültig, 4.056 geprüfte Formen je JDK und null Befunde der Umzugsbilanz gegen `24c68a5bf`. |
| Zweiter vollständiger Vorabtest | `make e2e-embedded` auf `5a7c121bb`, ohne Filter. 469 entdeckte Methoden, 478 registrierte, gestartete und erfolgreiche Fälle, keine Auslassung. Make- und Runner-Exit 0. |
| Gegenprobe der Komposition | Auf Basis `e71445c7a` scheiterten zwei Fälle für K3, vier für K4 einschließlich der fehlenden Formtabelle und je einer für K5 bis K8 sowie K11. Elf erwartete Fehler, fünf erfolgreiche Kontrollen, Gradle-Exit 1 und Make-Exit 2. |

**Wiederherstellung einer Formtabelle.** Im ersten vollständigen Vorabtest blieb die Formtabelle nach dem
Quarantänefall in `PseudonymPurgeDurchstichTest` gelöscht. K4 sperrte die Übernahme bei laufenden
Bindungen mit „Modulbestand belegt“. Auf derselben Datenbank scheiterten vier weitere Fälle.
Die Sicherung aus einer eigenen Quelldatenbank bestand. Der korrigierte Fall prüft die Abweisung,
beendet beide Instanzen und wiederholt die vorbereitete Migration. Eine neue Instanz gibt den
quarantänisierten Lauf unter derselben Kennung frei. Der Fall prüft `COMPLETED` und die Bereinigung
der Altformen. Für die Positivkontrolle grenzten allein die Testauswahl und das erwartete Inventar
im Prüfbaum den Lauf auf diese Klasse ein. Der Beleg trägt `sauber=nein`.

Die Laufzeiten stehen getrennt von den Wartezeiten ab der ersten Anfrage. Alle Zeitfenster in §7
gelten für den 31.12.2026 in MEZ.

| Aufruf | Kennung | Zeitfenster | Wartezeit | Laufzeit |
|---|---|---|---|---|
| Erster Vorabtest | `openiam-durchstich-3063524-23371` | 04:59:06–05:39:28 | 0,388 s | 2.422 s |
| Positivkontrolle der sechs Fälle | `openiam-durchstich-4082181-395` | 05:39:39–05:44:25 | 0,183 s | 286 s |
| Zweiter Vorabtest | `openiam-durchstich-4115327-26084` | 05:44:32–06:28:01 | 0,004 s | 2.609,47 s |
| Gegenprobe K3 bis K8 und K11 | `openiam-durchstich-924340-12490` | 06:28:09–06:31:43 | 0,217 s | 214 s |

Die gemeinsame Fassung mit slice-816 erhält die Generatorgrenzen und die Zuordnung der Dienste.
`replay-locks.sql` läuft vor `durchstich.sql` und `replay-layouts.sql` in derselben Transaktion.
Der zweite Vorabtest lief seriell in einer Gruppe mit 8,25 GiB Buchung und 2 GiB Hostreserve.
Make und Gradle hatten 4 GiB und 300 % CPU, PostgreSQL 1 GiB und 200 %, vier Archivplätze je
512 MiB und 100 %, der Generator 1 GiB und 100 %, die Steuerung 256 MiB und 100 %.
Der Runner bestätigte die Messwerte und den Abbau. In dieser Zeit liefen Offlineprüfungen in
getrennten Arbeitsbäumen, darunter für slice-791 und slice-799. Kein anderer E2E-Lauf überschnitt sich.

### Review und Gegenproben

Das [Code-Review](../../../reviews/2026-12-31-slice-572-code.md) von `5a7c121bb` gegen
`24c68a5bf` nennt zwei HIGH und drei MEDIUM. Alle fünf Befunde blockierten die Übernahme.
Die Änderungen in `fe3707d97` und `dd21eb7bc` und ihre isolierten Gegenproben stehen in §3 B.

| Befund | Korrektur | Ergebnis ohne Korrektur |
|---|---|---|
| F-1, K3 | Die Modellkomposition prüft den zweiten Start vor der Rücknahme und synchronisiert `initialize`, `attach` und `close`. | Nach abgewiesenem zweiten `attach` scheiterte die nächste Arbeit der ersten Instanz mit `UNAVAILABLE`. |
| F-2, K3 | Der bereits ausgegebene Betreiberempfänger prüft bei `apply` die Betriebsbereitschaft. `applyRestore` bleibt beim Start möglich. | Nach erkanntem Verlust erhielt der gespeicherte Empfänger `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED`. Die Schreibsperre blieb wirksam. |
| F-3, K4 | Die Formübernahme erwirbt die Veröffentlichungssperre vor der ersten Lesung des physischen Bestands. | Während dieser Lesung gelang eine konkurrierende Veröffentlichung. |
| F-4, K9 | Die Lesesicht prüft die Mandantenzeile über eine zweite Verbindung mit `FOR UPDATE NOWAIT` und SQLSTATE 55P03. Die Fälle prüfen auch das Zeitbudget der Policy und die Löschfunktion des Tresors. | Ohne Zeilensperre gelang der zweite Zugriff, ohne Weitergabe der Prüfung das Update. Ohne Schutz der Löschfunktion erreichte der Aufruf den Tresorspeicher. |
| F-5, K4 | Text- und Urheberwechsel setzen den Suchpfad vor der Herkunftslesung. Der Adapter vergleicht die aufgelösten Namen für Nachweis und Bestandskatalog mit `public`, jeweils mit und ohne öffentliche Tabelle. | Drei Fälle lasen die abweichende Herkunftsquelle. Beim temporären Namenszwilling erreichte der Zugriff die verdeckende Tabelle. |

| Gegenprobe | Zeitfenster | Ergebnis |
|---|---|---|
| F-2, Unit auf Basis `fe3707d97` | 06:40:02–06:54:10 | Je JDK genau ein Fehler in 346 Referenzfällen. Make-Exit 2. |
| F-3 bis F-5, Adapter mit den Fällen von `dd21eb7bc` | 06:49:01–06:55:33 | Fünf erwartete Fehler, davon drei zu F-4, 276 PASS, keine Auslassung. Make-Exit 2. |
| F-1 und F-5, E2E auf Basis `dd21eb7bc` | 06:55:33–06:59:40 | Ein Fehler zu F-1, drei Fehler zu F-5 und drei erfolgreiche Kontrollen in sieben Fällen. Gradle-Exit 1 und Make-Exit 2. Laufzeit 246 s unter `openiam-durchstich-1567710-25606`. |

Die letzte Gegenprobe wartete ab 06:54:12 insgesamt 81,738 s. Die Buchung der negativen
Adapterprüfung enthielt keine Kennzeichnung als `kind=check`. Die Steuerung wartete deshalb
auch bei ausreichendem Speicher bis zum bestätigten Abbau dieser Prüfung. Für die Planung paralleler
Läufe sind die tatsächliche Prüfart und ihre Kennzeichnung im Buchungssystem gemeinsam zu prüfen.
Die Wartezeit misst den gesamten Zeitraum ab Anfrage. Einen isolierten Zeitgewinn belegt sie nicht.

### Integration und Prüfstand

| Stand und Zeitfenster | Wartezeit | Beobachtung |
|---|---|---|
| `fe3707d97`, 06:37:09–06:44:18 | 0,025 s | Doku, SOLID, JVM und 637 Vertragsfälle erfolgreich. `make process-proof-check` fand je JDK eine abweichende JVM-Form, Make-Exit 2. Beide Konstruktorvergleiche belegen die Übergabe der Bereitschaft. `9b6a16cfb` zieht die gemeinsame Sollform und die Sensorbeschreibung nach. |
| `fe3707d97`, 06:39:13–06:48:56 | 0,026 s | `make integration-test-blf-persistence-postgresql` im getrennten Prüfbaum, Eingang `e62d8194`, 280 PASS und 126 Vertragsnachweise, Exit 0. |
| `9b6a16cfb`, 06:48:33–06:54:45 | 204,171 s | `make integration-test` mit allen fünf Integrations- und Generatoreinheiten sowie 637 Vertragsfällen im gemeinsamen Prüflauf. PostgreSQL lief erneut auf `e62d8194` mit 280 PASS, Exit 0. |
| `dd21eb7bc`, 06:55:35–07:02:40 | 0,040 s | `make docs-check-host`, `make test`, `make contract-test` und `make integration-test` mit Exit 0. Vier frische und 49 übernommene JVM-Einheiten, 637 Vertragsfälle und fünf Integrations- und Generatoreinheiten erfolgreich. PostgreSQL lief wegen des geänderten Eingangs `bb388cf6` neu mit 281 PASS und 126 Vertragsnachweisen. |
| `dd21eb7bc`, 07:02:55–07:03:28 | 0,034 s | `make spec-abdeckung` mit 5.021 Fällen mit Kennung, 565 Festlegungen ohne Nachweis, null Befunden und Exit 0. Je zwei neue Integrationsfälle zu `SPEC-256` und `SPEC-386`. |
| `d0a537760`, 07:03:49–07:07:12 | 0,028 s | Matrix und sieben erzeugte Stempeldateien auf `dd21eb7bc`. `make gates` mit Exit 0. Beide JDKs mit je 4.056 geprüften Formen ohne Abweichung. Gültige Stempel. Die Umzugsbilanz gegen `24c68a5bf` ergab bei 5.412 und 5.435 Fällen null Befunde. |

**Lerneintrag zur Prüfzeit.** Die beiden ersten Integrationsläufe überlappten sich in getrennten
Arbeitsbäumen. Beide führten dieselbe PostgreSQL-Einheit für `e62d8194` aus. Der zweite Prüfbaum
hatte beim Start noch keinen vom ersten Lauf erzeugten Stempel. Bei gleichem Eingang lässt sich
die Doppelarbeit durch Übergabe des vom ersten Lauf erzeugten Stempelcommits vor der zweiten
Prüfung vermeiden. Die Einheit entscheidet anhand des Eingangshashes über die Übernahme. Beim
Wechsel zu `bb388cf6` war eine neue Prüfung erforderlich. Die beiden ersten Läufe bleiben als
tatsächliche Ausführungen erfasst.

### Erster Verifikationsstand und Nachschau

Der dritte vollständige Vorabtest lief am 31.12.2026 von 06:59:40 bis 07:36:30 MEZ.
`make e2e-embedded` auf dem sauberen Stand `dd21eb7bc` endete ohne Filter mit Exit 0.
Von 469 entdeckten Methoden gingen 478 registrierte Fälle aus. Alle 478 starteten und bestanden.
Darunter waren alle 16 Fälle der fünf Klassen zu den E2E-Gegenproben. Der Lauf wartete 0,008 s
und dauerte 2.209,84 s, davon 2.209,76 s Prozesszeit. Die Steuerung wählte eine Gruppe.
Die Dienstmessung und der Abbau waren erfolgreich. Einzelne Meldungen zu bereits entfernten
Containern traten beim erneuten Prüfen ihrer Kennungen auf.

- Laufkennung `openiam-durchstich-1693742-5422`.
- Erzeugnis `sha256:ad71a0857de457e46dbb2a341ccd26c30c60ea5b889ce2c6bd9e45a2da521f15`.

Parallel dazu liefen in einem getrennten Arbeitsbaum die Prüfungen des KDoc und des Lieferstands.
`08a7bd5dd` präzisiert in `PostgresValueFormUpgrade.install`, dass die Bestandsprüfung erst dann
entfällt, wenn die erste Lesung unter der Veröffentlichungssperre alle Tabellen vorfindet.

| Stand und Zeitfenster | Wartezeit | Ergebnis |
|---|---|---|
| `08a7bd5dd`, 07:11:08–07:17:07 | 0,032 s | JVM-, Vertrags- und Integrationsprüfung mit Exit 0. Vier frische und 49 übernommene JVM-Einheiten, 637 Vertragsfälle und fünf Integrations- und Generatoreinheiten bestanden. PostgreSQL lief mit Eingang `ca098c87` neu, 281 PASS und 126 Vertragsnachweise. |
| `08a7bd5dd`, 07:17:17–07:17:52 | 0,031 s | `make spec-abdeckung` mit Exit 0 und unveränderter Matrix. |
| `427fcfb6b`, 07:18:07–07:21:03 | 0,027 s | `make gates` mit Exit 0, 637 PASS der Verträge, 4.056 geprüften Formen ohne Abweichung je JDK und gültigen Stempeln. Umzugsbilanz gegen `24c68a5bf` mit 5.412 und 5.435 Fällen ohne Befund. |
| `427fcfb6b`, 07:31:30–07:32:05 | 0,028 s | `make integration-test spec-abdeckung` in 35,647 s mit Exit 0. Alle 53 JVM-Einheiten und fünf Integrations- und Generatoreinheiten mit gültigem Eingang. Unverändert 5.021 Fälle mit Kennung, 565 Festlegungen ohne Nachweis und null Befunde. |

Der vollständige Vergleich von `dd21eb7bc` bis `427fcfb6b` ergibt neun geänderte Dateien.
Neben der Matrix und sieben Stempeldateien änderten sich allein die sechs KDoc-Zeilen 31 bis 36.
Die Prüfsummenlisten der 263 kompilierten Kotlin-Hauptklassen des PostgreSQL-Adapters sind gleich.
Beide Listen haben den SHA-256-Wert `a979f9d6be029d5572c3f3faa0989acc0316a5efd5ba7f0bc183b5bbb7fc2ec6`.

Die [unabhängige Nachschau](../../../reviews/2026-12-31-slice-572-code-nachschau.md) hat die
33 Dateien im Korrekturdelta seit `5a7c121bb` geprüft. F-1 bis F-5 sind behoben. Die Nachschau
ergab keine neuen Befunde. Gegenüber dem Hauptzweig-Vorgänger `24c68a5bf` umfasst der Stand 111 Dateien.

### Erste Verifikation und Korrekturen

Die [Verifikation](../../../reviews/2026-12-31-slice-572-verifikation.md) auf `427fcfb6b`
blockierte die Übernahme wegen dreier weiterer Befunde. Die Nachschau zu F-1 bis F-5 bleibt auf
deren Gegenbeispiele beschränkt. Die Präzisierungen in §3 und §4 halten die zusätzliche Prüfung fest.

| Befund | Auswirkung auf die Nachweise | Gegenprüfung |
|---|---|---|
| V-1, MEDIUM | K3. Ein ausgereichter `IssuerKeyRecordPort` erreichte trotz bereits erkanntem Verlust die gesperrte Transaktion. Bei externer Bereitschaft erhielt der Aufrufer `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED`. | Beide Bereitschaftszustände an allen aufbewahrbaren Empfängern prüfen. Die Sperre verhindert die Facharbeit bereits im Befundstand. |
| V-2, MEDIUM | K11. Die PostgreSQL-Probe ordnete Ressource und früheren Typ verschiedenen Artefakten zu. | Dasselbe Artefakt mit Daten nur in der Ressource, nur im früheren Bestand oder seiner Historie, mit vollständiger Leere und mit fehlender Herkunft bei Leere prüfen. |
| V-3, HIGH | K4, K7, K10, K11. Trotz richtiger Namenssperre konnten beide Leerheitsprüfungen eine andere Historie sehen. Eine temporäre Herkunftstabelle konnte beim Prozesswechsel den Nachtrag zur öffentlichen Zuordnung verhindern. | Den tatsächlich geschützten Bestand bei Ersteinrichtung, Übernahme, Migration, Aktivierung und Austragen mit den jeweiligen Quellen und Zielen abgleichen. |

Die [Neubewertung](../../../reviews/2026-12-31-slice-572-architekt-trigger-v3.md) bestätigt
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) und
[ADR-0144](../../adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md).
Beide Auslöser sind eingetreten. Die statisch hergeleiteten Gegenbeispiele zu V-3 belegen
weder einen unzulässigen Commit noch Datenverlust. Die Korrektur nutzt die bestehenden
Transaktionseinstiege. Die Bedingung für die Rückführung in §4 liegt damit nicht vor.

Auf `0411455de` lesen beide Leerheitsprüfungen in `public`. Verzeichnis und Herkunft prüfen
die Identität der Relationen. Auf `9257adadf` führt auch die Verzeichnislesung bei der Übernahme
neuer Zuordnungen über den dedizierten Store und den gemeinsamen Schlüssel derselben Transaktion.
K4 prüft den Bestand nach übergebener Wertform-DDL erneut. Bei vorhandenen Modultabellen liegt
die Veröffentlichungssperre vor der Identitätsprüfung.

[ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) bleibt bestätigt.
Erneut nachzuweisen sind Wiederanwendungsbindung, Registrierung, Vollständigkeit und Fehlerausgang der
lesenden Bindungsentscheidung sowie die Leerheitsprüfung beim Austragen. Dazu gehören die Strukturprüfung
beider JDKs und PERS-CT-31 bis PERS-CT-33 in Memory und PostgreSQL. Die weitergehenden Nachweise zu
historischen Layouts und Laufzeitbindung einschließlich PERS-CT-30 bleiben eigenständig.

### Nachschau des Verifikationsstands

Auf `9257adadf` ergaben sich bei der Nachschau drei weitere Befunde.
Die [Nachschau](../../../reviews/2026-12-31-slice-572-code-nachschau-verifikation.md)
prüft die 29 Dateien von `427fcfb6b` bis `272f27a37` und bestätigt die Korrekturen von
V-1 bis V-4 sowie F-6 bis F-8.

| Befund | Abgleich |
|---|---|
| F-6, HIGH | Eine leere temporäre Kopie von `pg_class` konnte den Nachweis der Herkunft trotz richtig aufgelöster Modultabellen verdecken. Beim Prozesswechsel konnte `extendResources` die Fortschreibung auslassen. Die Bindung der technischen Katalogquellen gehört deshalb zum Nachweis aus V-3. |
| F-7, MEDIUM | Fehlten Verzeichnis oder Sperrtabelle beim ersten Zugriff, konnte die Schlüsselermittlung vor der Fehlerbehandlung mit `IllegalArgumentException` abbrechen. Das Werkzeug erhielt kein `IN_USE`. Die Prüfung umfasst auch die beiden technischen Kataloge `pg_index` und `pg_attribute`. |
| F-8, LOW | Drei neue Kotlin-Zeilen in `ModuleOriginProof.kt` und `PostgresReplayCatalogSetup.kt` hatten 123, 123 und 130 Zeichen. |

`df335dc6e` bindet die technischen Quellen für Herkunft und Struktur an `pg_catalog`.
`PostgresRecordStore` qualifiziert die Schlüsselabfragen der reservierten Verzeichnistabellen.
`lockDirectory` legt die Sperrzeilenlesung und `inspect` die Verzeichnislesung in den Bereich,
der den Fehler auf `ManifestUnreadable` abbildet. Die drei beanstandeten Zeilen sind umgebrochen.

`cd8948732` verwendet `withDirectoryMetadata` auch beim ersten Eintragen. Der technische
Startfehler führt zu `InitializationFailed` mit `PERSISTENCE_UNAVAILABLE` und dem Parameter
`blf_installation_module`. Beim Austragen folgt nach Rücknahme `IN_USE`. Ein unbekannter Commit
bleibt ein technischer Fehler.

**V-4.** Die Sichtbarkeitsprüfung allein übersah eine nicht zugeordnete Tabelle in `public`
hinter einer temporären Sicht. `3c8e6a0db` prüft bei der Veröffentlichung die normalen und
partitionierten Tabellen des öffentlichen Schemas sowie die weiteren sichtbaren Tabellen.
Beide Gegenfälle prüfen auch das Ausbleiben des Katalogeintrags.

| Variante | Verdeckte öffentliche Tabelle | Sichtbare fremde Tabelle |
|---|---|---|
| Vollständige Prüfung auf `3c8e6a0db` | PASS | PASS |
| Nur sichtbare Tabellen, wiederholte Kataloggegenprobe | Fehler | PASS |
| Nur `public`, einzelne Gegenprobe | PASS | Fehler |

Die einzelne Gegenprobe vom 31.12.2026 lief nach 357,185 s Wartezeit von 08:31:57 bis 08:43:20 MEZ.
Der JUnit-Bericht enthält zwei Fälle mit einer ausbleibenden `SQLException`. Der Testfilter
schloss die Vertragssuite aus. Der fehlende Vertragsbericht führte zu `ERROR` beim Stempellauf.
Der Make-Exit 2 allein belegt den Gegenfall nicht.

### Gegenproben und Prüfungen nach der Verifikation

- Die beiden Varianten zu V-1 lieferten auf beiden JDKs beim jeweils betroffenen Aufruf
  `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED`. Das Übergehen der Ressource bzw. der
  Historien ergab sechs bzw. fünf Fehler unter je 16 Fällen. Der getrennte Eingriff an H13 und
  der Formübernahme traf zwei von 18 Fällen, darunter den gemeinsamen Schlüssel mit SQLSTATE 55P03.
- Der erste Katalogversuch erreichte PostgreSQL nicht. Auf JDK 25 konnte ein paralleler Archivzugriff
  den ersten Bindungsverlust vor der Ausstellerprobe erkennen. Das ältere Integrations-XML blieb
  unberücksichtigt. `bee61ff91` beschränkt den simulierten ersten Ausfall auf den anfragenden Faden.
  Der erkannte Verlust gilt für die gesamte Komposition.
- Im zweiten Katalogversuch blieb `provenEmpty` wirksam. Die gemeinsame Variante mit alten SQL-Zugriffen
  und ausgelassenen Verzeichnisprüfungen traf elf von 298 Fällen. Die Prüfung der einzelnen Fehler
  belegt die jeweilige Wirkung. Nach einem Abbruch der Schleife sind spätere Durchgänge nicht belegt.

Alle nachstehenden Zeiten beziehen sich auf den 31.12.2026 MEZ.

| Stand und Zeitfenster | Wartezeit | Ergebnis |
|---|---:|---|
| `df335dc6e`, 08:15:39–08:23:35 | 42,048 s | Frische PostgreSQL-Prüfung mit erfolgreichen Katalogvergleichen für Prozessaktivierung, Veröffentlichung, physischen Katalog sowie Registrierung und bestätigte Lesung. |
| `3c8e6a0db`, 08:24:03–08:31:55 | 0,052 s | Exit 0. 298 PostgreSQL-Fälle, darunter 29 in `ModuleWriteIntegrationTest`, 15 Startfälle je JDK, 637 Vertragsfälle und 80 erwartete Ergebnisse der Vertragsgegenproben. PERS-CT-30 bis PERS-CT-33 in Memory und PostgreSQL. Fünf Integrations- und Generatoreinheiten bestanden. |
| Kataloggegenprobe auf Basis von `e88ef6e7b`, 08:24:35–08:31:57 | 0,040 s | Elf erwartete Fehlschläge in der gemeinsamen Variante. |
| `081b37623`, 08:32:19–08:36:11 | 3,045 s | `make gates` mit Exit 2. `make solid-check` meldete einmal die Klassengröße und dreimal die zyklomatische Komplexität in den JDBC-Proben. Je JDK 4.056 geprüfte Formen, Umzugsbilanz 5.412 zu 5.454 Fällen ohne Befund. |
| `272f27a37`, 08:36:14–08:37:26 | 3,044 s | `make solid-check` mit Exit 0 und null Befunden bei 1.754 Kotlin- und zehn Java-Dateien. |

`081b37623` ergänzt sieben erzeugte Stempeldateien und die Matrix mit 5.040 gekennzeichneten Fällen,
565 Festlegungen ohne Nachweis und null Befunden. Die 19 zusätzlichen Fälle verteilen sich auf
zwei JVM-Fälle und 17 Integrationsfälle. Das Delta danach bis `272f27a37` umfasst sechs Dateien.
15 Fälle bleiben in `ModuleWriteIntegrationTest`, 14 liegen in `ModuleInventoryIntegrationTest`.
Gemeinsame Umgebung, Namen, Kennungen, Fallkörper und Zusicherungen bleiben erhalten.
Die JDBC-Doppel trennen Bindungsbestätigung, Metadatenabfrage und Sperranforderung in Hilfsfunktionen.
Das Delta betrifft nur Tests und zugehörige Dokumentation. Produktivcode und Schwellen bleiben gleich.

Die Wiederholung auf `272f27a37` wartete 408,724 s und lief von 08:43:21 bis 08:52:09 MEZ,
528,174 s bis Exit 0. Vier der 53 JVM-Einheiten liefen neu. Die PostgreSQL-Einheit mit Eingang
`f3784979` bestand alle 298 Fälle einschließlich der 15 und 14 Fälle der beiden Klassen.
Die fünf Integrations- und Generatoreinheiten, 637 Verträge und 80 Gegenproben bestanden.
Die Matrix nennt weiterhin 5.040 Fälle mit Kennung, 565 Festlegungen ohne Nachweis und null Befunde.
Nach Angleichung allein des zweiten Klassennamens stimmen die sortierten 8.032 Zeilen der
Matrix samt Kopf und die 1.976 Fallnamen aus den archivierten JUnit-Berichten je Stand überein.
Beide Vertragsberichte bestätigen PERS-CT-30 bis PERS-CT-33.
`f521936f7` übernimmt ausschließlich sieben vom Lauf erzeugte Stempeldateien.

### Lieferstand und Validierung

`make gates` lief am 31.12.2026 auf `f521936f7beea27796bbf7787442cef0f1cda412` nach
0,054 s Wartezeit von 08:52:31 bis 08:58:14 MEZ in 343,877 s mit Exit 0.
Alle 53 Testeinheiten wurden übernommen. `make stempel-check` bestätigte die Stempel.
Die Strukturprüfung erfasste je JDK 4.056 Formen ohne Befund. `make solid-check` ergab null
Befunde. Die Umzugsbilanz gegen `24c68a5bf` nennt 5.412 und 5.454 Fälle ohne bilanzpflichtigen Fall.

Der [ergänzende Abgleich](../../../reviews/2026-12-31-slice-572-code-nachschau-belege.md)
bestätigt alle sieben Stempeldateien und 68 Prüfsummen der JUnit-Berichte. Unter den
1.976 Fallnamen der archivierten Klassen stammen 1.612 aus früheren Berichten der übernommenen
Einheiten. 66 JVM-Fälle und 298 PostgreSQL-Fälle liefen neu. Das Codeurteil bleibt unverändert.

Die [Validierung](../../../reviews/2026-12-31-slice-572-validierung.md) bestätigt am selben
Git-Baum den Betreiberbedarf für Bindung und Austragen. Der Betrieb benötigt das vollständige
Inventar einschließlich früherer Layouts, die dokumentierte Stilllegung aller alten Schreiber und
je Bindung eine eigene physische Sitzung ohne Wiederverbindung. Bei `IN_USE` bleiben Eintrag und
Zuordnung erhalten. Bei unbekanntem Commit prüft der Betrieb das Verzeichnis.
Die Validierung stützt sich auf die Betriebsanleitung und die geprüften Fälle. Sie umfasst
weder eine Befragung im Produktivbetrieb noch einen vollständigen Lösch- und Restore-Nachweis.
Sie belegt auch keine Leistungskennzahl oder Freigabe zur Veröffentlichung.

Die [Nachverifikation](../../../reviews/2026-12-31-slice-572-nachverifikation.md) bestätigt K1 bis K11
und die Behebung von V-1 bis V-4 sowie F-1 bis F-8. Sie prüft zu den fünf betroffenen Aussagen aus
[ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) die Quellen, die Empfänger
und die Gegenproben. Beide Vertragsberichte belegen `PERS-CT-30` bis `PERS-CT-33`.
Die wiederholte Messung und ihre Rohbelege erfüllen die Messpflicht aus §§2 und 3.

### Abschlussläufe

Von `272f27a37` bis `f521936f7` änderten sich ausschließlich die sieben Stempeldateien der erneut
ausgeführten Einheiten. `e0462d1cf` trägt die sieben Dateien des ergänzten Messarchivs unter `docs/`.
Beide Änderungen fallen unter die Ausnahme nach SPEC-542 Anm. 10 Nr. 6.
Auf diesem Archivstand lief `make gates` mit `make stempel-check` am 31.12.2026 nach 0,049 s Wartezeit
von 09:13:42 bis 09:17:27 MEZ in 225,229 s mit Exit 0. Die Selbstprobe und alle Stempel waren gültig.
Auch die drei Integrationen und beide Generatoren waren vollständig belegt.
Die Umzugsbilanz gegen `24c68a5bf` bestätigt 5.412 und 5.454 Fälle ohne bilanzpflichtigen Fall.

Der erste Vorabtest scheiterte. Die gezielten Proben sind gefiltert und der zweite Vorabtest liegt
vor den Korrekturen. Der dritte Vorabtest lief auf einem anderen Stand als die Prüfung der Gates.
Schon die nachfolgenden Änderungen an den Stempeln schließen eine Anrechnung nach
[ADR-0242](../../adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md) aus.
Der erste Abschlussversuch auf `427fcfb6b` begann am 31.12.2026 um 07:39:28 MEZ ohne Anrechnung.
Nach den Verifikationsbefunden stoppte die Koordination `make e2e-embedded` um 07:44:01 MEZ per
SIGTERM über den Runner. Das Rezept meldete 143. Container, Volumes und Netz des Projekts
`openiam-durchstich-3108485-28990` wurden abgebaut. Der Keycloak-Lauf begann nicht.
Dieser Versuch zählt weder für die Freigabe noch für die Summe der beiden Abschlussläufe.

Die neue Abschlussfolge auf `272f27a37c175ab08ff1d5840473b31080a3d59d` wurde um 08:37:48 MEZ
angefragt. Der erste Lauf startete um 08:39:31 MEZ. Das Profil reservierte eine Umgebung für
`openiam-durchstich-3964396-25136`. Bei 20 logischen CPUs und 33.362.550.784 Byte RAM blieben nach
2 GiB Reserve 31.215.067.136 Byte für Buchungen. Die serielle Buchung von 8,25 GiB umfasst
4 GiB und 300 % CPU für Make und Gradle, 1 GiB und 200 % für PostgreSQL, vier Archivplätze
mit je 512 MiB und 100 %, 1 GiB und 100 % für den Generator sowie 256 MiB und 100 % für die Steuerung.

Beim Start liefen `make skalierungsmessung` für den zweiten Nachlauf und die einzelne Gegenprobe zu V-4.
Die drei Buchungen beanspruchten zusammen 29 GiB. Zwischen 08:43:21 und 08:52:09 folgten parallel
`make docs-check-host`, `make test`, `make contract-test`, `make contract-test-probe`, `make integration-test`
und `make spec-abdeckung` auf dem Stand der aufgeteilten Fälle. Die beiden Gateläufe auf `f521936f7` und
`e0462d1cf` überschnitten sich ebenfalls mit Embedded. Die Prozessstichproben zeigen weitere Last aus
anderen Projekten, darunter `a-check`, `verify-core`, `review-core` und `dsp-analyser`.

Embedded endete um 09:24:42 MEZ. Das Protokoll erfasst 469 Methoden und 478 registrierte,
gestartete und bestandene Fälle. Die 478 Einträge stimmen nach Sortierung bytegleich mit
dem dritten Vorabtest überein. Die Liste hat die Prüfsumme
`d728e79cb87ee3b42dd6c70682f7f379e141debfa29787c46afabab425b66633` (SHA-256).
Container, Volumes und Netz waren abgebaut, als Keycloak um 09:24:43 MEZ startete.

Am selben Rechner `legion7i16` reservierte Keycloak 9,75 GiB. Für den Scope galten 5 GiB
und 300 % CPU, für PostgreSQL 1 GiB und 200 %, für Keycloak 1,5 GiB und 200 %, für zwei
Archivplätze je 512 MiB und 100 %, für den Generator 1 GiB und 100 %, für die Steuerung
256 MiB und 100 %. Der Runner erfasste Ports, Netze und Volumes je Projekt.
Für die Generatoren prüfte der separate Beobachter die wirksamen CPU- und RAM-Grenzen,
die Nutzungs- und Drosselungswerte und den Exit jedes Prozesses.

| Abschlusslauf | Commit, Exit und Fälle | Rechnerprofil, Limits, gleichzeitig laufende Targets | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|
| `make e2e-embedded` | `272f27a37`, Exit 0, 478 PASS | Seriell, Profil und Mitläufer oben | 102,081 s | 2.711,39 s |
| `make keycloak-e2e-embedded` | `272f27a37`, Exit 0, 14 und 1 PASS | Seriell, Profil oben, gleichzeitig `make test` und `make gates` | 0,294 s | 184 s |

Der zweite Lauf endete um 09:27:47 MEZ. Die Berichte für `keycloakTest` und `ganzerWegTest`
nennen `openiam-keycloak-1809320-14810` und `openiam-keycloak-1841529-20694`.
Der Runner bestätigte die Grenzen der Generatoren und den Abbau beider Projekte.
Die drei Berichte nennen denselben sauberen Stand, `gradle-9.9.3-bin` und denselben Artefaktdigest.
Kein Fall wurde übersprungen. Die Targets liefen nacheinander ohne weiteren parallelen E2E-Lauf.

Die Summe ohne Wartezeiten beträgt gerundet 2895 Sekunden. Sie überschreitet die Schwelle von
1200 Sekunden. Die [Welle](../wave-004-kern.md) prüft T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut.

### Messung und Neubewertung

Der [Messbericht](../../adr/belege/0137/messbericht-slice-572.md) und die
[Rohbelege](../../adr/belege/0137/README.md) ordnen die ersten beiden Aufrufe von
`make skalierungsmessung` den Messständen zu. Die Durchsätze in Aufträgen pro Sekunde beruhen auf
dem Median von fünf Läufen zu je 10.000 Aufträgen je Profil und Replikatzahl.

| Stand | A, ein und zwei Replikate | Quote A | Kontrolle B, ein und zwei Replikate | Zusätzliche Bindungssitzungen je Replikat |
|---|---|---|---|---|
| Vorlauf `d5a7ba804`, 01:51:49–03:10:14 | 50,05 und 76,81 | 1,53459254 | 35,96 und 42,60 | 0 aus dem Quellstand |
| Nachlauf `2cbbde5ff`, 03:38:20–04:53:00 | 60,31 und 81,28 | 1,34783763 | 33,63 und 47,50 | 1 zusätzlich zum Vorrat von zehn Arbeitsverbindungen |

Je Messreihe bestanden alle 20 Ergebnisprüfungen, 49 Gegenproben und die Archivprüfung. Die 30 Replikatwerte
des Nachlaufs belegen zusammen 200.000 bestätigte Rückschreibungen mit Outbox. In beiden Reihen erklärt
allein die verfehlte Quote 1,6 für A aus
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
den Sensorstatus 1 und den Make-Exit 2. B hat kein Quotenziel.

Der Messauslöser aus [ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
ist eingetreten. Das [Messurteil](../../../reviews/2026-12-31-slice-572-architekt-messung.md)
vom 31.12.2026 bestätigt die Entscheidung unverändert.
Bei wechselnder Fremdlast und einem Faden je Replikat bleibt die Ursache offen.
Die lokale Messung liegt nach
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4
außerhalb von `make gates`. Die verfehlte Quote erfordert hier keinen Gate-Carveout und gibt kein Release frei.

**Standbezug nach den Reviewkorrekturen.** Die Zeitfenster reichen vom Start bis zum Make-Exit.
Der Vorlauf wartete 219,118 s und lief 4.704,783 s, der Nachlauf wartete 168,115 s und lief 4.480,420 s.
Die Zahlen gehören zu den beiden archivierten Messständen. Die Messquellen, der Worker und die
Bestätigung auf der Bindungssitzung sind gegenüber dem Nachlauf unverändert. `Laufmessung.kt` misst
vom frühesten Ausleihwunsch bis zum letzten Schreib-Commit. Das schließt Ausleihen beim Start ein.
In A ändert F-2 die Übergabe der Bereitschaft an den Betreiberempfänger. In B synchronisiert F-1
unter anderem das einmalige, konkurrenzfreie `attach`. Die Schritte des erfolgreichen Aufbaus und
die geschützte Verarbeitung durch `recalculation.runDue` bleiben fachlich gleich. Der Worker ruft
weder die Betreiberübergabe noch die betroffenen Upgrades auf. F-4 ergänzt die Integrationsfälle.
Die Gradle-Änderung von slice-816 betrifft den Durchstich. Die Skalierungsmessung verwendet ebenfalls
`durchstich-schema.sh`. Dessen zusätzliche Docker-Optionen greifen nur mit
`OPENIAM_EMBEDDED_PROJECT` im Embedded-Lauf.

Das Urteil zur Messpflicht gilt bis zum ersten Verifikationsstand `427fcfb6b`. Die unveränderte Reihenfolge
der Ausleihen und der Schutzschritte erlaubt keine Aussage über identische Laufzeiten.

**Zweiter Auslöser.** Der Architect wertet F-3 und F-5 auf `5a7c121bb` als eingetretenen Auslöser
bei der Bereitstellung. Die Sperrmenge konnte einen betroffenen Eigentümer auslassen. Entscheidend
ist die erreichbare Änderung ohne vollständigen Ausschluss. Die Gegenproben belegen keinen
unzulässigen Commit. In der Laufzeit zeigen die Befunde keine Umgehung von `protect`.
K4 schützt die vorhandenen Änderungstransaktionen. Damit entfällt die Rückführung aus §4.
Das [ergänzende Urteil](../../../reviews/2026-12-31-slice-572-architekt-trigger.md) bestätigt
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) auch für diesen
Auslöser unverändert. Die Nachschau bestätigt die Korrekturen an `427fcfb6b`.

**Erneuter Nachlauf nach V-3.** Die Identitätsprüfung des Verzeichnisses auf `0411455de` ergänzt
beim Registrieren beider Profile eine SQL-Abfrage vor der Sperre. Sie fällt ins Messfenster.
Damit verlangt der Architect den erneuten Nachlauf mit beiden Profilen und Gegenproben.
Vorlauf und erster Nachlauf bleiben Belege der jeweiligen Stände. Das Delta von `0411455de`
zu `9257adadf` betrifft produktiv nur die Bereitstellung. Die Start- und Arbeitswege der
Messreplikate sind in diesen beiden Ständen gleich.
Die direkte Qualifizierung der Systemkataloge ändert bei der Registrierung die SQL-Texte für
`keyColumns` und `primaryKeyName`. Die Änderung in `df335dc6e` qualifiziert auf den beiden
reservierten Tabellen `pg_constraint`, `pg_index`, `pg_attribute` und `to_regclass`.
Die Filter, Parameter, Zwischenspeicher und Anzahl der SQL-Aufrufe bleiben gleich.
Der Fehlerfang ändert den erfolgreichen Start nicht. V-4 betrifft das Skript für den
Ausgangsbestand vor dem Start der Messreplikate.

Die PostgreSQL-Kontrolle bestätigt die Auflösung der Katalogrelationen vor und nach der
temporären Überdeckung. Der [Architect](../../../reviews/2026-12-31-slice-572-architekt-trigger-v3.md)
bestätigt die Übertragbarkeit der Messung von `0411455de` auf den Produktivcode in
`3c8e6a0db` und `081b37623`. Bis `272f27a37` kamen nur Test- und Dokumentationsänderungen hinzu.

**[Zweiter Nachlauf](../../adr/belege/0137/messbericht-slice-572-nachlauf-2.md) auf `0411455de`.**
Beginn am 31.12.2026 um 07:57:14 MEZ. Die zehn
Einzelläufe in A liefern die Mediane 177,992343840 s und 103,112099886 s je 10.000 Aufträge.
Das ergibt 56,18 und 96,98 Aufträge/s sowie die Quote 1,72620230. Alle 30 Gegenproben
waren richtig, die 15 Replikatwerte belegen 100.000 bestätigte Schreib-Commits ohne Rollback.
Die CPU-Stichproben auf den logischen Kernen 1 bis 3 liegen zwischen 49 und 75 Prozent.
Gegenüber dem ersten Nachlauf sank der Durchsatz mit einem Replikat und stieg mit zweien.
Die Quote in A liegt über dem Ziel. Der Messauslöser der ersten Nachreihe bleibt eingetreten.
Die abweichende Fremdlast und die unterschiedlichen Stände erlauben keine gemeinsame Stichprobe
und keine eindeutige Zuordnung des Unterschieds zur Bestätigung.

Für B ergeben die Mediane von 248,341815294 s und 205,376734050 s je 10.000 Aufträge
40,27 und 48,69 Aufträge/s. B hat kein Quotenziel. Alle 19 Gegenproben in B bestanden.
Insgesamt ergeben sich 20 erfolgreiche Läufe und 200.000 bestätigte Rückschreibungen mit Outbox.
Die Archivprüfung meldete `PASS`, der Sensor um 09:12:22 MEZ den Status 0. Der äußere Aufruf
wartete 0,025 s und endete um 09:12:24 MEZ nach 4.509,876 s mit Exit 0. Die Abbaukontrolle
um 09:12:28 bestätigte die freigegebene Buchung und den Abbau aller Container, Volumes und Netze.
Die [Zeitbelege](../../adr/belege/0137/nachlauf-2/umgebung.txt) nennen in A parallele Integrationsläufe
und Gegenproben. In B liefen beide Gateläufe, die erneute Integrationsprüfung und ab 08:39:31
die serielle Embedded-Prüfung. In beiden Profilen liefen weitere Prüfungen anderer Projekte.

Das [Schlussurteil](../../../reviews/2026-12-31-slice-572-architekt-nachlauf.md) bestätigt
die Messpflicht aus §§2 und 3 als erfüllt und ordnet die Reihe dem unveränderten Produktivcode
bis `f521936f7` einschließlich des E2E-Stands `272f27a37` zu. Der Messauslöser aus
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) tritt bei der
korrigierten Reihe nicht erneut ein. Die Entscheidung bleibt unverändert.

### Risiken und Träger

- **Risiken aus §6:** Der Einfluss der Bestätigung bleibt offen. Der Abgleich der
  K3-Einstiege und der gemeinsamen Nachweise nach der letzten Übernahme ist abgeschlossen.
- **Folge-Slices:**
  [slice-819](../open/slice-819-skalierung-der-neuberechnung-mit-bestaetigter-modulbindung-eingrenzen.md)
  trägt als offener Plan die Wiederholung und getrennte Zeitmessung bei aktivem Schutz. Der
  [Planreview](../../../reviews/2026-12-31-slice-819-plan-review.md) hält in F-1 fest, dass die Messung
  von `isValid` erst innerhalb der Synchronisation beginnt. Konkurrenz auf derselben Sitzung erfasst
  das Profil nicht. Die [Nachschau](../../../reviews/2026-12-31-slice-819-plan-review-zusatz.md)
  bestätigt alle drei A-Reihen und die offene Frage der Reproduzierbarkeit. Die Release-Prüfung bleibt bei
  [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md).
- [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md)
  trägt in L-1 bis L-3 den erneuten Versuch derselben Komposition, die Frist und den Übergang nach `CLOSED`.
  Das Anlegen und Entfernen des Brokermerkmals liegt bei
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md),
  das Merkmal `keeps_restriction_log` bei
  [slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md).
  K8 belegt die Wiederanwendung ohne ausgetragenes Modul. Den Löschlauf trägt
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- **Beobachtungs-Register:** `BEO-ALL/aufwand-der-modulschreibbindung-ungemessen`,
  `BEO-ALL/messung-unter-fremdlast`, `BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make` und
  `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand`.
  Den dritten Beleg zur Bindung und zum Make-Exit prüft [wave-004-kern](../wave-004-kern.md)
  §3 im Lese-Schritt.
- **Review-Klassen:** `BEO-ALL/ruecknahme-erfasst-fremden-startversuch` für F-1,
  `BEO-ALL/sperrmenge-aus-abweichendem-bestand` für F-3, F-5, V-3, V-4 und F-6 gemeinsam sowie
  `BEO-ALL/tragende-stelle-ohne-fall` für F-4, V-2 und die K10-Probe.
  F-7 gehört zu `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`, F-8 zu
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen`.
  F-2 und V-1 berühren `BEO-ALL/abschalten-erreicht-nicht-jeden-eingang`. Beide Empfänger
  meldeten nach Verlust einen anderen Fehler. Die Schreibsperre blieb wirksam. Eine Annahme
  neuer Arbeit beim Warten auf das Abschalten ist in keinem der beiden Fälle belegt.
- **Laufzeit:** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` hält den Beleg für
  T3 in [wave-004-kern](../wave-004-kern.md) §3.

**Übergabe nach §4.** Nach der Integration auf `main` steht die gesonderte Übergabe der
Basiskomposition und der gemeinsamen Nachweise an
[slice-799](../in-progress/slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md)
für §3 B an. Die Koordination prüft davor die Überschneidungen auf dem tatsächlichen Übergabestand.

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
