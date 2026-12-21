# Verifikation slice-564 — konstruktiver Nachweis nach ADR-0144

**Datum:** 2026-12-21 · **Rolle:** Verifier (OpenAI Codex)
**Geprüfter Produktstand:** `f6f9340dd4967803c1a40fa1ff4b38abeb41be04`
**Vertragsgrundlage:** Slice-DoD §2, konstruktive Nachweiskette §3,
[ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) Nr. 1–6,
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3/6/7,
[ADR-0136](../plan/adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md),
SPEC-428 Nr. 8, SPEC-446 Nr. 5, SPEC-341 Nr. 1 i),
SPEC-125 g) (8), SPEC-301 Nr. 5 b), SPEC-076.
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
Baseline v7.0.0 · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

Die Prüfung beruht auf `git show` des festen Commits, den tatsächlichen R5-Testausgaben und vorhandenen
JUnit-Dateien sowie dem unabhängigen Review vom 21. Dezember. Der nachfolgende Vertrags- und Integrationslauf
ist in diesem Bericht mit seinem tatsächlichen Ergebnis ausgewertet. Die Arbeit am Implementer-Arbeitsbaum
bleibt beim Implementer.

## Sechs eigenständige Kausalaussagen

| Gegenstand von V-1 | Geschlossene fachliche Relation und tatsächliche produktive Bindung | Normale Beobachtung und technische Prüfbarkeit |
|---|---|---|
| Verzeichnisgebundene Wiederanwendung | `ReferenceModuleRegistry.kt` vereinigt die tatsächlichen Ressourcenartefakte mit den Providerzuordnungen registrierter Typen. Der erforderliche Bestand kommt ausschließlich aus `InstallationManifestStore.read(tx).readComplete()`. Für die Wiederanwendung schränkt `replayArtifacts()` den gebundenen Wert zusätzlich auf Artefakte mit erforderlicher tatsächlicher Teilnehmerinstanz ein. `IdentityArchiveStartup` fragt den tatsächlichen gebundenen Kern bei anwendbarem Löschprotokoll. | `ProvisioningModuleStartTest`: Auftrag ohne Kontotyp, leeres registriertes Modul, reguläre Austragung und kleinere Komposition ohne Anwendungspflicht. Verglichen werden Auftrag, Objekt und Archiveintrag. `ReferenceModuleBindingTest`: tatsächlicher fehlender Teilnehmer des installierten Artefakts. PERS-CT-31 beobachtet registrierte Namen installationsweit über mehrere Seiten, auch im Mandantenscope. |
| Eintragen vor erstem Schreiben | Beide Adapter verwenden die gemeinsame Verzeichnissperre für Schreiben und Lesen, tragen additiv ein und lesen denselben vollständigen Nachzustand. `ModuleRegistry.register` prüft die exakte deklarierte Teilnehmermenge und den registrierten Nachzustand innerhalb der Installationstransaktion. Die private `Registration` entsteht nach Rückkehr aus `UnitOfWork.execute`. `start` verbraucht die Freigabe desselben Registry-Objekts einmalig. `Basiskomposition` und `BlfModelComposition` hängen tatsächliche Startwirkungen an diesen Empfänger. | `ModuleRegistryTest`: fehlende Teilnehmerkonfiguration ohne Verzeichniswirkung, bestätigter Rücklauf vor Start, einmalige Startwirkung. `ReferenceModuleBindingTest`: technischer Commitfehler mit Ursache und unverändertem Verzeichnis, erfolgreicher anschließender Start. PERS-CT-32 beobachtet Rollback, Commitfehler, additive Registrierung und Wiederholung. `ManifestWiringTest` prüft die tatsächlichen privaten Erzeuger und den vollständigen produktiven Aufruferkreis. |
| Fehlende Menge und Resultat | `ModuleBindingKernel.missing` konstruiert aus den erforderlichen und tatsächlich gebundenen Namen die exakte Differenz. Für jeden Namen gilt Mitgliedschaft im Ergebnis genau bei Mitgliedschaft in der ersten Menge und fehlender Mitgliedschaft in der zweiten. Die Konstruktion liefert keine zusätzlichen Namen. `activeBinding` verbraucht die tatsächlichen `DirectoryFacts.artifactNames` und gibt die disjunkten Formen `Complete` und `Missing` anhand der Leerheit zurück. | Die 16 Kombinationen zweier neutraler Namen über beide Eingabemengen prüfen die elementweise Relation und den Wertebereich. Die attribuierte Java-Form hält die Standard-JDK-Symbole, die genau diese allgemeine Set-Relation implementieren. Der normale Registry-Fall beobachtet `Complete`, konkrete fehlende Namen, Eintragung durch weitere Replikate und erneute Freigabe nach legitimer Austragung. |
| Unlesbares Verzeichnis | `DirectoryFacts` hält unveränderliche eindeutige Namen bei bestätigter Kardinalität. Beide Adapter lesen count und alle Cursor-Seiten unter demselben transaktionsgebundenen Schlüssel und prüfen Fortschritt, Einmaligkeit und Kardinalität. Technische Fehler beenden die reguläre Lesung. `ModuleRegistry.binding` bzw. `requireReplayBinding` liefern den disjunkten Unreadable-Ausgang mit Ursache; die konkrete Startprüfung übersetzt diese Ursache in den geschuldeten Initialisierungsfehler. | PERS-CT-31 beobachtet den realen vollständigen Bestand und die regulär unlesbare Quelle. `ManifestValueLawsTest` prüft unabhängige Kardinalitäts- und Immutabilitätsgesetze. `ModuleRegistryTest` und `ProvisioningModuleStartTest` prüfen den fehlenden Leseweg mit Vertragsname, betroffenem Mandant und unveränderter Fachwirkung. Die tatsächliche Empfängerprüfung erfasst das gebaute `activeBinding` und die Fehlerresultat-Erzeuger. |
| Austragen nach vollständiger Tabellenprüfung | PostgreSQL bildet die Tabellendomäne aus `PostgresSchema.recordModuleTables` und `SnapshotSchemaTables.derive`, Memory bildet die logischen Satzarten aus der Ressourcen-/Typdeklaration. `TableFacts` hält erwartete Domäne und Beobachtungen. Die geschlossene `ManifestFactsKernel.completeEmpty`-Relation verlangt Gleichheit der Domänen, eindeutige Beobachtung jedes Namens und lesbare Leerheit. Die API-Fabrik verlangt dieselbe Wertrelation. Der Store entfernt nur mit dem in diesem aktiven Zugang gespeicherten Beobachtungswert und erneut verglichener Registry-Zeile. | Die beiden Adaptersollmengen benennen unabhängig elf Ressourcen-, Objekt-, Historien-, Relations- und Formentabellen. PERS-CT-33 beobachtet vollständige aktuelle Layoutquelle, reguläres Austragen und festgeschriebenen Bestand. Endliche Wertetabelle: vier erwartete Domänen mal 16 Beobachtungsvarianten, zusätzlich doppelte Beobachtung. Unit- und Integrationsfälle prüfen belegte Modultabelle und Typtabelle im zweiten Mandanten sowie nicht lesbare Layoutquelle. Der spätere Schutz gegen laufende Altschreiber und historische nicht zugeordnete Layouts liegt in 560, entsprechend der ausdrücklichen Abgrenzung. |
| Geforderte Ports | Jeder der vier IAM-Teilnehmer bildet seine unveränderliche Sollstruktur aus tatsächlicher Konfiguration vor Instanzauflösung. `requiredPorts()` projiziert sie vollständig. `ManifestPortKernel.active` fasst Grundpflichten und aktive Gruppen zusammen; die Bindungsfabrik vergleicht diesen Wert mit der Sollstruktur und löst jede geforderte typisierte Instanz auf. `ModuleRegistry` hält die genaue Teilnehmeridentität und prüft die Bindung vor Registrierung und Start. | `ParticipantPortsTest` vergleicht die vollständigen vier Identity-, zwei Access-, eine Governance- und acht Provisioning-Konfigurationen mit der unabhängigen Tabelle. Für jede auflösbare Pflicht enthält die Probe die normale Fehlerantwort beim fehlenden Port; der noch nicht implementierte DerivedEffectGuard hat den geschuldeten Startfehler. `ManifestKernelLawsTest` prüft die vier Kombinationen zweier neutraler Gruppen. `ModuleRegistryTest` verknüpft tatsächlich deklarierte Teilnehmer und konkrete Portinstanzen vor dem bestätigten Start. |

## Beobachtete technische Belege

- `/tmp/564-manifest-combined-r5-test.log`: `BUILD SUCCESSFUL in 36s`, beide Referenz-Testeinheiten tatsächlich
  PASS. Die erneuerte reguläre Testmatrix nach dem kleinen Vertragsfixture-Delta liefert die jüngsten
  JUnit-Dateien für die unveränderten Kernfälle.
- JUnit auf JDK 21 und 25: `ManifestKernelLawsTest` 2/2, `ModuleBindingLawsTest` 1/1,
  `ManifestStructureTest` 2/2, `ManifestValueLawsTest` 2/2, `ModuleRegistryTest` 8/8, `ManifestWiringTest` 4/4,
  `ReferenceModuleBindingTest` 2/2, `ParticipantPortsTest` 4/4, `ProvisioningModuleStartTest` 3/3;
  jeweils null Fehler, Fehlschläge und übersprungene Fälle. `ContractGateTest` 12/12 und
  `ContractViolationTest` 687/687 auf beiden BLF-Testkit-JDKs.
- `ManifestStructureTest` führt die gleiche attribuierte Formabbildung auf tatsächlichen Hauptquellen und
  neutralen Java-Quellformen aus. Sechs unabhängige grammatische Abweichungen werden vom Strukturvergleich
  unterschieden; die normale Form bleibt gleich. `ManifestWiringTest` beobachtet die tatsächliche produktive
  Klassenpfadbindung, private Belegerzeuger, Verbraucher und symbolische Reihenfolgen. Die neutralen Fälle
  beobachten dort die erwarteten Assertion-Fehler für unpassenden Empfänger, Reihenfolge und Resultatform.
- Der normale `ContractViolationTest` enthält die reine neutrale Sensorprobe `MANIFEST_NEUTRAL_VALUES`. Der
  tatsächlich erfolgreiche dynamische Katalogfall verlangt exakt drei konkrete Vertragsbefunde PERS-CT-31,
  PERS-CT-32 und PERS-CT-33 mit den jeweiligen normativen Fehlertexten. Die Probe besitzt keine produktive
  Speicherwirkung.
- Die symbolische Aufrufprüfung trägt Typen, Empfänger und Reihenfolge. Die fachliche Daten- und Kontrollbindung
  ist in den obigen sechs Ketten am tatsächlichen Code gelesen und mit den regulären Beobachtungen verbunden.
  Die Aussage gilt für die hier betroffenen Konstruktions- und Wirkungsklassen. Die vollständigen regulären
  Laufbelege sind Bestandteil des Nachweises.

## Ergänzender Vertrags- und PostgreSQL-Beleg

**Vollständiger Prüfstand der sechs Nachweisketten:** `4ad56fe3ceaeb6ad174f1c5738b5648b5e9abbfb`.
Der Diff seit `f6f9340dd` berührt den technischen Commitfehlerträger der PostgreSQL-Integration,
PERS-CT-32, den regulären Modulregistrierungsfall, die Sollzahl des Portregisters, Berichte und
Laufstempel. Die geprüften autoritativen Datenflüsse, Kernrelationen, Schema- und Layoutquellen,
Produktverbraucher und Strukturprüfungen sind unverändert. PERS-CT-32 prüft zusätzlich die exakte
Fehlerart eines Konflikts und eines unbekannten Commitrücklaufs, bei letzterem die atomare vollständige
oder unterbliebene Registrierung. Das Portregister führt den normativ deklarierten 27. BLF-Driven-Port;
die geschlossene Sollzahl bildet diesen Bestand ab.

Der selbst gelesene Laufbeleg `/tmp/564-manifest-pg-contract-r2.log` endet für
`make -j1 test contract-test integration-test-blf-persistence-postgresql` erfolgreich.
Testmatrix `BUILD SUCCESSFUL in 22s`, Vertragsbericht 592 PASS und 0 FAIL (440 BLF, 152 IAM), Katalogprobe 78 Fälle
mit 0 Abweichungen. Die PostgreSQL-DDL-Einheit und PostgreSQL-Integration sind tatsächlich gelaufen und beide PASS;
Integrationsbuild `BUILD SUCCESSFUL in 2m 2s`. Der nach dem Lauf erzeugte Commit enthält deren Stempel.

| Konkretes Ergebnisartefakt | Beobachtung |
|---|---|
| `build/reports/contract-test/contract-test.json` | PERS-CT-31, PERS-CT-32 und PERS-CT-33 für `memory` jeweils PASS. |
| `build/reports/integration-test/integration-blf-persistence-postgresql-jdk21/contract-test.json` | PERS-CT-31, PERS-CT-32 und PERS-CT-33 für `postgresql` jeweils PASS. |
| PostgreSQL-JUnit `InstallationModulesIntegrationTest` | 2 Tests, 0 Fehler/Fehlschläge/Skip. Tatsächlicher Ressourcensatz und registrierter Typ in zweitem Mandanten. |
| PostgreSQL-JUnit `PersistenzVertragsfaelleTest` | 16 Tests, 0 Fehler/Fehlschläge/Skip, darunter der tatsächliche Manifestvertrag mit vollständigem neutralen Bestand, gehaltenem Sperrbezug, regulärem Commit-/Fehlernachweis und vollständiger Layoutdomäne. |

## Gleich- oder Höherwertigkeitsverdikt zu V-1

**Die sechs konstruktiven Nachweisketten sind auf dem Prüfstand `4ad56fe3c` fachlich und technisch bestätigt.**

Für die sechs konkreten bisher abnahmebindenden Kausalaussagen ist der hier tatsächlich gebaute und geprüfte
konstruktive Nachweis gleich- oder höherwertig. Das Urteil verbindet je Aussage die autoritative Quelle,
die allgemeine fachliche Relation, den geschlossenen Wert bzw. tatsächlichen transaktionsgebundenen Empfänger,
die unabhängige lokale Strukturprüfung einschließlich tatsächlich beobachteter neutraler Ablehnung und
die gewöhnlichen konkreten Wirkungs- und Adapterbelege. Der komplette tatsächliche lokale Lauf und die
beiden regulären Adaptervertragsläufe bestätigen diesen Zusammenhang. Die Prüfung umfasst die sechs
bestimmten Fehlerklassen der Slice-DoD und der bisherigen Fitness-Bedingungen. Die verbleibenden Träger
für tatsächliche Wiederanwendung bis READY, Löschworker, Einschränkungsprotokoll und weitergehende
historische bzw. laufende Schreiberbindung entsprechen der Abgrenzung des Plans.

Die Aussage gilt als Grundlage für eine gesondert vorzulegende präzise normative Entscheidung nach
[ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) Konsequenzen.
Die ausdrücklich geltenden bisherigen Fitness-Bedingungen und der bisherige
V-1-Eintrag bleiben bis zu deren ausdrücklicher Annahme abnahmebindend. Die vollständige Repo-Gatefolge,
übrige Integrations-/Matrix-/Stempelprüfung sowie die regulären Closure-E2Es am abschließenden Lieferstand
werden in der weiteren Slice-Closure tatsächlich belegt. Dieses positive Teilverdikt umfasst die sechs
konkreten Kausalaussagen und entscheidet deren technische Gleich- oder Höherwertigkeit; die gesamte
Slice-DoD liegt weiterhin im laufenden Abschlussverfahren.
