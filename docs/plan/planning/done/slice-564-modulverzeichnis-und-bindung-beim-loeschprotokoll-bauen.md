# Slice slice-564: Modulverzeichnis und Bindung beim Löschprotokoll bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, Nr. 6
(allein die Pflicht der Ports aus `requiredPorts`) und Nr. 7 ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md).

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1 und Nr. 8 mit a) und b) · `SPEC-446` Nr. 5 (`blf_installation_module`) ·
`SPEC-125` g) (8) und (9) · `SPEC-301` Nr. 5 b) · `SPEC-309` Nr. 8 f) · `SPEC-341` Nr. 1 i) (Tabelle `requiredPorts`,
ohne die Zeilen
zu `RestrictionLogArchive` und `IamRestrictionLedger`) · `SPEC-362` Nr. 5 a) · `SPEC-411` Nr. 1 ·
`SPEC-061` · `SPEC-076` · `SPEC-082` · `SPEC-107` · `SPEC-110` · `SPEC-513` Anm. 6 Nr. 3 · `SPEC-542` Anm. 10 Nr. 1.

**Verantwortlich:** Codex (Implementer), Zweig slice-564.

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Bau-Träger der Folgepflicht von
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7,
festgelegt in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3,
Zeile F01c.

**Bedrohung, im Wortlaut**
([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3): Ein
Prozess ohne `open-iam-provisioning` wendet einen Eintrag des Löschprotokolls an und verwirft den offenen Auftrag einer
gelöschten Identität nicht; ihre Werte bleiben im Auftrag
([LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Ein Löschlauf eines Mandanten
ohne ein Modul erreicht dessen Tabellen nicht.

**Ziel:**

- Die Datenhaltung führt das Modulverzeichnis `blf_installation_module`. Jede Initialisierung trägt vor dem ersten
  Schreiben jedes Modul ihrer Komposition ein, das eine Schemaressource liefert oder Typen registriert.
- Ist im Mandanten ein Eintrag des Löschprotokolls anzuwenden, ist jedes Modul des Verzeichnisses Pflicht; ein nicht
  lesbares Verzeichnis lässt die Initialisierung scheitern (fail-closed). Die Typregel nach Objekttypen entfällt.
- Der Kern entscheidet aus dem Modulverzeichnis, ob der Prozess für den Löschlauf alle Module bindet.
  Bei fehlenden Modulen benennt er die Artefakte, bei unlesbarem Verzeichnis die Leseursache.
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
  bindet die Entscheidung vor dem ersten Schreiben an den produktiven Worker und belegt dessen Ausgänge.
- `ModuleRegistry.deregister(artifactName): DEREGISTERED | IN_USE` trägt ein Modul aus, wenn keine seiner Tabellen
  und keiner seiner Typen in irgendeinem Mandanten einen Datensatz führt.
- Die Pflicht der Ports folgt aus `requiredPorts` der Teilnehmer (`SPEC-341` Nr. 1 i)), nicht aus dem Namen eines
  registrierten Typs.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `replayDeletion` und das Anwenden des Löschprotokolls selbst —
  [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md);
  dieser Slice prüft die Bindung davor, und
  slice-315 wendet danach an (§4 dort).
- Bindung beim Einschränkungsprotokoll, `keepsRestrictionLog`, `keeps_restriction_log`, die Zeilen zu
  `RestrictionLogArchive` und `IamRestrictionLedger` und das Wiederanwenden als `unknown`
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5 und 6) —
  [slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md), weil das
  Einschränkungsprotokoll erst slice-534 baut.
- Eine technische Sperre des Austragens gegen laufende Prozesse —
  [slice-560](../in-progress/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md);
  hier hält sie die Betreiberanleitung
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Konsequenzen,
  Grenze).
- DDL beim Austragen — das Framework führt kein DDL aus (`SPEC-256`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Verzeichnis und Bindung: `blf_installation_module` in beiden Persistenzadaptern, Eintragen vor dem ersten
      Schreiben. Initialisierungsfall: Eine Komposition mit `open-iam-provisioning` initialisiert und legt einen
      Auftrag zu O an, der Mandant führt kein `account`; Löschprotokoll mit O, Komposition ohne
      `open-iam-provisioning`: `InitializationFailed` `PORT_NOT_CONFIGURED` ohne Schreiben; ebenso ohne jeden Datensatz
      des Moduls im Mandanten und mit nicht lesbarem Verzeichnis. Gegenprobe: Bei gleichem anzuwendendem Eintrag
      lässt die Bindungsprüfung dieselbe Komposition zur Anwendung zu, wenn das Verzeichnis das Modul nicht
      nennt und die übrigen Bindungen
      bestehen. Ohne offenen Eintrag kann die Komposition initialisieren. Die erfolgreiche Initialisierung mit
      tatsächlicher Anwendung und anschließendem READY belegt 315 §2. Für die Verzeichnisbindung der
      Wiederanwendung und die dauerhafte Registrierung vor Modulschreiben gilt der vollständige konstruktive
      Nachweis nach SPEC-428 Nr. 8 g) und [ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md).
      Der tatsächlich gespeicherte Objekttyp und die tatsächlich beteiligten
      Relationsarten bleiben auch bei kleinerer Registrierung feststellbar. Vor einer Wiederanwendung prüft die
      Komposition das unter Sperre gelesene Ergebnis nach
      [ADR-0136](../../adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).
- [x] Modulbestand und Austragen: Bei vollständiger Komposition gibt der Kern den Lauf frei; fehlt ein Modul oder
      ist das Verzeichnis unlesbar, gibt er ihn mit der jeweiligen Ursache nicht frei. Der Entscheid schreibt nichts.
      Mit einem Datensatz in irgendeinem Mandanten oder einer nicht lesbaren Tabelle ergibt Austragen `IN_USE`, der
      Eintrag bleibt. Sind alle Tabellen leer, folgt `DEREGISTERED`, und der Entscheid gibt den Lauf auch ohne dieses
      Modul frei. Für die Vollständigkeit und den Fehlerausgang der lesenden Bindungsentscheidung sowie die
      vollständige Tabellenprüfung beim Austragen gilt der vollständige konstruktive Nachweis nach
      SPEC-428 Nr. 8 g) und [ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md).
      510 §2 belegt den anschließenden Löschlauf und seine Signale.
- [x] Verlangte Ports: `requiredPorts` je Teilnehmer nach der Tabelle in `SPEC-341` Nr. 1 i), ohne die Zeilen des
      Einschränkungsprotokolls. Die Referenzkomposition bindet DurableMarkLedger aus Identity und UnapprovedAssignments
      aus Access. Die Fälle prüfen ausstehende Einträge und ClosedMark in der Anlass-Transaktion sowie nicht beendete
      DIRECT- und RULE-Zuweisungen mit Berechtigung und optionaler Identitätsmenge.
      Initialisierungsfall: `open-iam-identity` mit eingeschalteter Ablage ohne
      `DurableMarkArchive`, `open-iam-provisioning` mit registriertem `identity` ohne `IdentityDirectory` bzw. ohne
      `DurableMarkLedger`, je weitere Zeile ein Fall ohne einen ihrer Ports: `PORT_NOT_CONFIGURED` mit dem Namen des
      Ports. Für die vollständige Pflichtportdeklaration gilt im Geltungsbereich dieses Lieferpunkts
      der vollständige konstruktive Nachweis nach SPEC-428 Nr. 8 g) und
      [ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [x] Doku-Update: Die Betreiberanleitung nennt das Austragen und verlangt, jeden anderen Prozess mit dem Modul vorher
      zu beenden.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung ist ebenfalls eine Antwort in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Der Bestandsnachweis folgt
[ADR-0136](../../adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).
Die Bereitstellung führt im PostgreSQL-Grundschema ein Installationsinventar der Objekt- und Relationstabellen
mit fachlicher Kennung und physischem Layout. Die Referenzmigration vergleicht bei älteren Sicherungen die
zu übernehmende Zuordnung mit dem unabhängigen Inventar des gesicherten Standes. Prüfung, Tabellenumstellung und
Freigabe erfolgen unter Schreiberausschluss. Der Betriebsleitfaden nennt die Unterlagen und die Wiederherstellung.
Die Objekt- und Relationsinstanzen bleiben in ihren Fachtabellen. Registrierte und ältere Referenzlayouts benutzen
dieselben installierten Zuordnungen auch bei später eingeschränkter Registrierung.

Persistence.kt, die Speicherimplementierungen und das öffentliche Testkit führen den transaktionsgebundenen
Bestandsaufruf. PERS-CT-22 verwendet zwei eigenständig konfigurierte Leser über denselben festgeschriebenen Zeilen.
Der PostgreSQL-Integrationsfall prüft Tupelsperre, Rollback, beide Richtungen, Selbstbezug, Mandant und fehlende
Registrierung. Er trennt lesbaren unfertigen Nachweis, technisch unlesbaren Katalog und tatsächlich fehlendes Objekt.
Der Start plant aus der Vorablesung, nimmt Teilnehmersperren und vergleicht den gesperrten Stand vor jeder Wirkung.
Verschwinden rollt vorbereitete Änderungen zurück. Ein neu vorgefundener Typ erzwingt neue Planung innerhalb des
bestehenden Versuchslimits. Das vollständige Anwenden bis READY belegt weiterhin 315. Signaturvergleich und
Sensorbeschreibungen führen den erweiterten Adaptervertrag mit.
Vor der ersten Freigabe führen blf-api und blf-testing keine freigegebene ABI-Referenz. Weder der lokale
Tagbestand noch der Abgleich der Tags mit dem Projekt-Remote führt ein Release. Der Release-Vergleich liegt
in [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md). Die neue abstrakte Operation
und das Pflichtargument der Testkit-Factory erfordern eine Quellmigration der Adapter. Der öffentliche Textstand
nach SPEC-532 wird in 564 erzeugt und geprüft. Die Regel für einen Bruch gegenüber einem veröffentlichten Artefakt
steht in [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und SPEC-079.


| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [specification.md](../../../../spec/specification.md), [Lifecycle.kt](../../../../blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Lifecycle.kt), [Types.kt](../../../../blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Types.kt) | lesen | Schritte und Fehler der Initialisierung, vorhandenes requiredPorts und registrierte Typklassen. Die Komposition ordnet den gebundenen Providern und Ressourcen ihre Artefaktnamen zu. |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ModuleRegistry.kt`, `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ParticipantPorts.kt` | neu | Verzeichnis, Eintragen, Bindungsentscheid und transaktionales Austragen über die gebundene Tabellenprüfung. Der Kern vergleicht die verlangten Ports mit den gebundenen Verträgen. |
| `blf/core/blf-engine/src/main/resources/META-INF/open-iam/schema/blf-engine.yaml` | neu | Neutrale Schemadeklaration der Installationstabelle mit module_name als Schlüssel. |
| [PostgresSchema.kt](../../../../blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresSchema.kt), [SnapshotSchemaTables.kt](../../../../blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/SnapshotSchemaTables.kt), [RecordDeclarations.kt](../../../../blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/RecordDeclarations.kt) | lesen | Ableitung der deklarierten Tabellen und Typtabellen, installationsweiter Bestand. |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresInstallationModules.kt`, `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryInstallationModules.kt` | neu | Tabellenprüfung der lokalen Bindung: alle deklarierten Modul- und Typtabellen installationsweit in der Transaktion der Kernoperation prüfen. Die Komposition bindet die Funktion über die vorhandenen API-Typen. |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/types/TypeRegistry.kt`, `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ReferenceModuleRegistry.kt` | ändern / neu | Registrierte Typen und Erweiterungen ihrem Provider zuordnen und die Artefakte der konkreten Komposition mit ihren Tabellenprüfungen binden. |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ModulstartDatenbank.kt` | neu | Die Startproben zählen die Leihe für die Registrierung und prüfen die festgeschriebenen Artefaktnamen. |
| [Referenzschema.kt](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Referenzschema.kt), [Basiskomposition.kt](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt), [BlfModelComposition.kt](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelComposition.kt), [IdentityArchiveStartup.kt](../../../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityArchiveStartup.kt) | ändern | Schemaressource mitführen; an den Startpunkten vollständige Artefaktzuordnung ausgeben und vor Modulschreiben eintragen. Prüfen vor den Wirkungen der Wiederanwendung. Allgemeine Startprüfungen bewahren. |
| `iam/application/open-iam-identity/src/main/kotlin/io/github/pt9912/openiam/iam/identity/IdentityInitializationPorts.kt`, `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AccessInitializationPorts.kt`, `iam/application/open-iam-governance/src/main/kotlin/io/github/pt9912/openiam/iam/governance/GovernanceInitializationPorts.kt`, `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningInitializationPorts.kt` | neu | Die gebundenen IAM-Teilnehmer deklarieren die Portpflichten in den unten genannten Zuständen. Governance verlangt IdentityDirectory, AssignmentRevision und AccessGate. |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/engine/ModuleRegistryTest.kt`, `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/InstallationModulesIntegrationTest.kt`, `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ModuleRegistryPostgresTest.kt` | neu | Verzeichnisentscheid und Transaktion in beiden Bindungen sowie registrierter und ausgelassener Teilnehmer an der produktiven Initialisierung. |
| [IdentityArchiveStartupTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityArchiveStartupTest.kt), [BlfModelCompositionTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelCompositionTest.kt), [ReferenzschemaTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ReferenzschemaTest.kt) | ändern | Frühe Abweisung sowie korrekte Registrierung im jeweiligen Profil. |
| [betrieb-restore.md](../../../../docs/user/betrieb-restore.md), [README.md](../../../../harness/README.md), [test.md](../../../../harness/sensors/test.md), [integration-test.md](../../../../harness/sensors/integration-test.md), [durchstich.md](../../../../harness/sensors/durchstich.md) | ändern | Werkzeuglauf, Ergebnis, Beenden weiterer Prozesse vor Austragen und Reichweite der Sensoren. |
| `Persistence.kt`, `PostgresReplayInventory.kt`, `PostgresReplayCatalogSetup.kt`, `ReplayCatalogReader.kt`, `MemoryObjectAndRelationStores.kt`, `ReplaySubjectBinding.kt` und `replay-catalog-upgrade.sh` | ändern / neu | Der gespeicherte Bestand liefert Objekt- und Relationsarten für die erneute Planung unter Sperre. |
| `RecordDurableMarkLedger.kt`, `open-iam-identity.yaml`, `RecordEffectiveRoles.kt`, `AccessReadStore.kt` | ändern / neu | Identity führt ausstehende und abgeschlossene Vermerke. Access liest nicht beendete Zuweisungen. |
| `referenzanwendung/src/durchstich/`, `durchstich-keycloak.sh`, `durchstich-schema.sh` | ändern | Die Tests des Legacy-Einstiegs verwenden ihren eigenen Archive- und Lookup-Bestand. |
| `referenzanwendung/src/messung/`, `referenzanwendung/src/messhilfe/`, `compose-messung-identity.yaml`, `tools/repo/messarchiv*`, `messbelege.sh`, `skalierungsmessung*.sh` | ändern / neu | Die beiden Messprofile, Rechte- und Laufzeitprüfung sowie der getrennte Abbau sind im Messbericht belegt. |
| `tools/repo/coverage/untergrenzen.txt`, `harness/sensors/coverage-check.md` | ändern | Governance führt Hauptcode und erhält seine erste aus dem regulären Testlauf abgeleitete Untergrenze. |
| [spec-abdeckung.md](../../../../docs/developer/spec-abdeckung.md) | ändern (erzeugt) | Matrix auf dem integrierten Stand, zugehörige Stempel entstehen aus den Läufen. |

Die Komposition bindet RecordDurableMarkLedger an den RecordStore von Identity. Ein CLEAR schreibt den ausstehenden
Vermerk und ClosedMark atomar. Die PostgreSQL-Ableitung führt iam_mark_pending und iam_closed_mark.
Access liest für UnapprovedAssignments den Stand der Zuweisungen und die Berechtigungen der Rolle in derselben
Transaktion. Die Fälle unterscheiden DIRECT, RULE, genehmigte und beendete Zuweisungen, Mandant, Berechtigung und
Identitätsfilter. Die leere Ablage lässt das vollständig gebundene Identity-/Rollenprofil starten.

### Nacharbeit aus dem Code-Review

Der [Reviewbericht](../../../reviews/2026-12-21-slice-564-code-review.md) prüft den Stand vor der
Integration von Slice 377. Die Referenzfactory ordnet ihre eigenen Typ-Erweiterungen ihrem Artefakt zu.
Weitere Anbieter brauchen einen ausdrücklichen Eigentümer. Dessen Deklaration bestimmt, ob das Artefakt
einen Mutationsteilnehmer umsetzt. Die Bindungsprüfung vergleicht diese Deklaration mit den tatsächlich
vorhandenen Teilnehmern. Die Gegenfälle halten denselben installierten Bestand bei verkleinerter
Anbietermenge und bei fehlender Teilnehmerbindung.

Die Basiskomposition bindet die Identity-Schemaressource auch ohne registrierten Objekttyp `identity`.
Ihre Teilnehmerpflichten und die Prüfung der Archive gelten deshalb auch im kleineren Profil. Der eigene
Modellaufbau des Messprofils B bleibt der Typkomposition des Frameworks zugeordnet. Die Referenzanwendung
benutzt die unterstützte Konfiguration mit beiden Archiven. Die ausdrückliche installationsweite Abschaltung
mit ihren eigenen Audit- und Berichtspflichten trägt
[Slice 316](../open/slice-316-explizite-archivabschaltung-anbinden.md).

Der Startfall in §2 verwendet die Referenzkomposition mit und ohne das Ressourcenschema der Provisionierung.
Die vollständige Variante bindet den RecordStore, DesiredStateRecorder und OrderProcessor der Provisionierung.
Die kleinere Variante bindet diese drei Komponenten und ihre Ziele nicht. Ohne `account` entfällt der durch
SPEC-341 Nr. 1 i) bedingte Sollzustandsteilnehmer. Mit `account` fordert die Komposition die betroffenen Ports.
Der bisherige Access-Konstruktor mit Pflichtteilnehmer bleibt im JVM-Aufruf erhalten. Der öffentliche
Textvergleich für die beiden Portmodule prüft unveränderte Schnittstellen. Die Referenzanwendung wird nach ihrer
Buildkonfiguration nicht veröffentlicht. Der Aufruf ohne zusätzliche Profilwahl nutzt weiterhin die Provisionierung.
Das Modulverzeichnis liest die Artefaktnamen aus den tatsächlich aufgebauten Ressourcenspeichern. Der echte
Sollzustandsschreiber erzeugt im vollständigen Aufbau einen Auftrag zu einer vorhandenen Identität. Der
Neustart ohne Provisionierung liest den offenen Eintrag und lässt den Auftrag und das Objekt unverändert.
Der mit `make test` gebundene Fall verwendet die Memory-Adapter und denselben Ressourcenspeicheraufbau und
Archivstart wie die Referenzkomposition. Der Keycloak-Durchstich führt den Fall zusätzlich über deren öffentlichen
Konstruktor mit beiden PostgreSQL-Datenbanken aus. Bei offenem Eintrag ohne Moduldaten und bei unlesbarer
Verzeichnisquelle läuft der Memory-Fall über denselben produktiven Start. Der vollständige Aufbau trägt ein völlig
leeres Modul regulär aus. Für denselben Eintrag erreicht der kleinere Aufbau danach die Grenze `ArchiveRestore`.
Im Lauf von `make test` am 21. Dezember 2026 liefen die drei Fälle von `ProvisioningModuleStartTest` auf JDK 21
und 25 jeweils vollständig durch. Der ursprüngliche Auftragsfall mit Zielregel `ENTITLED` und ohne zugeordnete
Rolle legte keinen Auftrag an. Die grüne Fixture verwendet die Zielregel `ALL` im Testmandanten und vergleicht den
vollständigen PENDING-Auftrag, das vorhandene Objekt und den Archiveintrag nach dem Startfehler.

Die Startproben und die betroffenen Durchstichfixtures binden die Betreiberports auch bei kleinerer Registry.
Die Unit-Proben verwenden die vorhandene Prüfsitzung des PostgreSQL-Archivadapters, die Durchstiche den
eigenen PostgreSQL-Testbestand. Die Sensoren unterscheiden die fehlende Angabe vom ausdrücklich deklarierten
Artefakt ohne Teilnehmer. Der Zeilenabgleich folgt dem statischen Review.

### Nacharbeit zur Test-Fixtures-Kante nach dem normativen Abgleich

**Abgleich `6469ae6a9`.** Der unabhängige
[Review der Testkante](../../../reviews/2026-12-21-slice-564-testkante-review.md)
führt F-1 HIGH. Die von beiden Slices gemeinsam reviewte und angenommene Entscheidung
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) ist auf diesem Zweig übernommen. Sie gestattet
genau die zusätzliche Test-Fixtures-Kante des Referenz-Testtasks für eine speichergebundene Kompositionsprobe.
Der bisherige `ProvisioningModuleStartTest` verwendet diese Bindung. Der Nachzug belegt ihre tatsächliche
erlaubte Form, die unveränderte Produktions- und Messbindung und die tatsächliche fachliche Speicherprobe.

Der gemeinsame Architekturteil liegt auf Slice 545 in `b8af11aa9` vor. Die Architekturquellen dieses Zweigs
entsprechen vor dem Nachzug dessen Ausgangsstand. Die Sollform der 564-Build-Datei wird aus dem tatsächlichen
Buildstand dieses Slice erzeugt. Er enthält bereits die zusätzlichen Archiv-Testausgaben, Governance im Testtask
und den Messhilfe-Quellsatz mit eigenen Tasks und Klassenpfaden. Eine gemeinsame Übernahme dieser Regel hält
die tatsächliche 564-Endform einschließlich der bestehenden Mess- und Testanweisungen. Gemeinsame Sensor-Dateien
werden erst nach der Schreibübergabe aus 545 übernommen und später gegen den gemeinsamen Lieferstand abgeglichen.

| Datei / Komponente | Änderungs-Art | Begründung und beobachtbarer Ausgang |
|---|---|---|
| `.a-check.yml`, `tools/repo/architecture-fixtures.sh`, `tools/repo/stempel.sh` | ändern | Gemeinsam reviewte Referenz-Sollformregel, Fixture-Diffprüfung, vollständige Eingänge nach SPEC-513 Anm. 6 Nr. 3 aus der gebauten 545-Fassung übernehmen; Projektquellen bleiben außerhalb des Fixture-Hashes. |
| `referenzanwendung/build.gradle.kts` (lesen), `tools/repo/architecture-referenzanwendung.gradle.kts` | lesen / neu | Bytegleiche Sollform des bestehenden 564-Skripts einschließlich Archiv-Testausgabe, Governance, einziger zulässiger Test-Fixtures-Kante, Messhilfe-Quellsatz und seiner Aufgabenbindung. Keine Änderung des bestehenden Buildskripts. |
| `tools/repo/architecture/beispiele/baum/referenzanwendung/build.gradle.kts`, `tools/repo/architecture/beispiele/erwartet.txt` | neu / ändern | Dasselbe neutrale B41-Beispiel (`ARCH-NEG-33`) auf der tatsächlichen 564-Sollform. Ausschließlich der Konfigurationsname der Zusatzkante weicht im isolierten Beispiel ab; erwarteter `shape-differs`-Anker aus tatsächlichem Lauf. |
| `harness/README.md`, `harness/sensors/architecture-check.md`, `harness/sensors/test.md` | ändern | Gemeinsame Architektur-Sensorzeilen und geprüfte Referenz-Sollformbeschreibung mit verlinkter Entscheidung; branchspezifische übrige Sensoren erhalten und die vorhandene Speicherprobe der neuen Unit-Bindung zuordnen. |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ProvisioningModuleStartTest.kt` | lesen | Vorhandene drei Startfälle mit echter Ressourcenauswahl, Provisionierungs-Auftragsschreiber und Archivinitialisierung sowie ihren gemeinsam gebundenen Speicherports. Kein neuer Fachfall oder Schutzänderung für diesen Nachzug. |

Die Testprobe nutzt `MemoryDatabase`/`MemoryUnitOfWork`, `MemoryObjectStore`, `MemoryRelationStore`,
`MemoryRecordStore`, `MemoryTenantRegistry`, `MemoryCounterStore` und `MemoryAuditLog`, deren Speicherverträge
`MemoryContracts` über die entsprechenden unabhängigen Vertragsfälle führt. `MemoryLookupKeys`,
`MemoryDeletionLog` und `MemoryMarkArchive` tragen `LookupKeyContract`, `DeletionLogContract` und
`MarkArchiveContract` über `PseudonymContracts`. Die tatsächliche Tabellenprüfung von
`MemoryInstallationModules` ist Gegenstand der vorhandenen `ModuleRegistryTest`-Fälle und des konkreten
Startfalls. Ein Test der einmaligen speichergebundenen Initialisierung bestätigt die Wirkung dieser Bindung;
der PostgreSQL-Nachweis und die übrigen Closure-E2Es bleiben Pflichtaufgaben.

| Vertragsstelle und Zustand | Ausgang und Träger |
|---|---|
| SPEC-061, SPEC-107, SPEC-110: tatsächliche Test- und übrige Klassenpfade des bestehenden Moduls | Review der tatsächlich aufgelösten Klassenpfade: Fixture-Variante nur in erlaubter Testbindung einschließlich des erbenden Durchstich-Testquellsatzes. Haupt-, Mess- und Messhilfe-Klassenpfade behalten ihre legitimen Bibliotheksbindungen; die bisherige `blf-testing`-Hauptartefaktbindung der Messhilfe ist keine Test-Fixtures-Kante. |
| SPEC-076, SPEC-082, `ARCH-NEG-33`: erlaubte Referenz-Sollform und neutral abweichende Fixture-Form | `make architecture-check` grün am vorhandenen erlaubten Build; `make architecture-fixtures` meldet die erwartete Befundmultimenge einschließlich B41. Konkreten Anker aus dem Lauf übernehmen. Bewahrter genauer Diff gegen die eigene Sollform. |
| SPEC-513 Anm. 6 Nr. 3: Fixture-Eingang und Stempel | Beide versionierten Sollformen und die vollständigen bisherigen Fixture-Eingänge tragen den Lauf; `make stempel-check` bestätigt seine gültigen Ergebnisse. Kein übernommener handgeschriebener oder kopierter PASS-Stempel. |
| SPEC-542 Anm. 10 Nr. 1: tatsächlich gebundene Speicher-Unit | `make test` auf beiden JDKs führt die bestehenden drei Fälle von `ProvisioningModuleStartTest` aus. Die vorhandenen Vertragsfälle der gebundenen Speicheradapter bleiben über `make contract-test` belegt. Keine neue Teststufe und kein Ersatz der realen E2E- und Integrationsbelege. |

Der unabhängige Nachschau-Beleg zu F-1 nennt den tatsächlich reviewten Buildstand, seine Testbindung,
die gebauten Architektur-Prüfläufe und das Vollgate. Die Behebung gehört ganz in diesen Slice. V-1 aus der
vorliegenden Verifikation bleibt unverändert offen. Es entsteht keine Änderung an Produkt- oder Schutzregeln.


### Satz- und Fallmatrix

| Satz und Eingaben | Erwartung und unterscheidende Gegenprobe |
|---|---|
| SPEC-428 Nr. 1/8 a), SPEC-446 Nr. 5. Gebundene Artefakte mit nur Schemaressource, nur registriertem Typ oder beidem. Zwei Initialisierungen, auch auf verschiedenen Replikaten. | Je Artefakt genau eine persistente Zeile vor dem ersten Modulschreiben, gleichnamige Einlieferung wird idempotent behandelt. Ein später anders zusammengesetzter Prozess lässt frühere Einträge bestehen. Die kleinere Komposition erkennt ein früher genutztes Modul nach Neustart; nach Restore entspricht das Verzeichnis den mitgesicherten Daten. Eine nur beim Start im Speicher gebildete Liste würde den früheren Eintrag verlieren. |
| SPEC-125 g) (8), SPEC-428 Nr. 8, SPEC-362 Nr. 5 a), SPEC-411 Nr. 1. Mandant mit anzuwendendem Eintrag, Verzeichnis mit Provisionierung, gebundene Zusammensetzung mit/ohne sie. Einmal Auftrag zu O ohne account, einmal keine Moduldaten im Mandanten. | Fehlt das Modul oder sein vorgesehener Mutationsteilnehmer, ist die Initialisierung vor dem ersten Anwenden ohne Fachschreiben `InitializationFailed(PORT_NOT_CONFIGURED)`; ebenso bei unlesbarem Verzeichnis. Ein gleich benannter Typ einer unabhängigen Anwendung verlangt kein IAM-Modul. Die Verzeichnisregel funktioniert auch ohne jeden Datensatz dieses Moduls im Mandanten. |
| Derselbe Eintrag, Verzeichnis ohne das fortgelassene Modul, vollständige übrige Bindungen. Zusätzlich kein anzuwendender Eintrag. | Im ersten Fall lässt 564 die Fortsetzung zur Anwendung zu. 315 belegt die fachlich wirksame Anwendung und READY. Im zweiten verlangt die Verzeichnisregel kein fremdes Modul wegen eines Löschprotokolleintrags. Die normalen Portbedingungen gelten in beiden Fällen. |
| SPEC-125 g) (8)/(9). Je vorhandenem Objekt vor replayDeletion sind sein Typ und jede beteiligte Relationsart registriert bzw. einzeln nicht registriert. | Fehlende Registrierung beendet vor der Wiederanwendung mit PORT_NOT_CONFIGURED und typ- bzw. artbezogenen Fehlerdaten nach (8). Eine vollständige Registrierung lässt bei passenden Bindungen die Fortsetzung zu. Ursachenmenge, Korrelation und fachliche Wirkungen des Replay aus (9) belegt dessen Träger 315. |
| SPEC-301 Nr. 5 b). Verzeichnis vollständig gebunden, ein oder mehrere Module fehlen, Lesen nicht möglich, gleicher Bestand nach Austragen des letzten fehlenden Moduls. | Der reine Entscheid in 564 gibt nur den vollständigen Bestand bzw. den Bestand nach wirksamem Austragen frei. Andernfalls benennt er die fehlenden Artefakte bzw. das nicht lesbare Verzeichnis und schreibt nichts. Der prüfende Worker mit WARN je fälligem Mandanten, Metrik und den Endzuständen steht bei 510 §2. |
| SPEC-428 Nr. 8 b). Werkzeug mit gebundenem Modul. Je eine Modultabelle und eine registrierte Typtabelle mit einem Satz allein in einem weiteren Mandanten, unlesbare Tabelle, alle Tabellen leer. Danach Initialisierung mit dem ausgetragenen Modul. | Die Prüfung hält die Modulzeile exklusiv und entscheidet in einer Transaktion. Jeder Datensatz und jede nicht lesbare Tabelle ergibt IN_USE ohne Änderung. Nur im Leerfall wird die Modulzeile entfernt, DEREGISTERED gemeldet und der Artefaktname auf INFO geloggt. Die Tabellen bestehen weiter. Ein neuer Start mit dem Modul trägt es erneut ein. |
| SPEC-341 Nr. 1 i), Identity. Immer MutationGuard der Identitäten, PrincipalIdentity, LookupKeyProvider; bei eingeschalteter Ablage zusätzlich DurableMarkArchive; bei registriertem account DesiredStateParticipant. | Je Bedingung erfüllt mit allen Ports erfolgreich und mit jeweils fehlendem Pflichtport InitializationFailed mit PORT_NOT_CONFIGURED und dessen Namen. Ohne Ablage bzw. ohne account entfällt nur die zugehörige Bedingung. |
| SPEC-341 Nr. 1 i), Access und Governance. Access immer IdentityDirectory und AssignmentRevision, bei account MultiUserTargetPermissions und DesiredStateParticipant. Governance immer IdentityDirectory, AssignmentRevision und AccessGate. | Je Teilnehmer und Bedingung prüfen: alle verlangten Ports vorhanden bzw. einer fehlt. Der Fehler nennt den einzelnen fehlenden Port. Ein nicht gebundenes Modul gibt keine Anforderung ab. |
| SPEC-341 Nr. 1 i), Provisionierung. Bei identity DurableMarkLedger und IdentityDirectory, bei role UnapprovedAssignments, bei account MutationGuard der Provisionierung und DerivedEffectGuard. | Je registriertem Typ positiver Lauf und fehlender Port mit benanntem PORT_NOT_CONFIGURED; für identity beide fehlenden Ports einzeln. Bei mehreren erfüllten Bedingungen gilt die Vereinigung. Der Kern entscheidet die Bindung über die Teilnehmerangaben. |

`make test` prüft am Initialisierungseinstieg für ein fehlendes Pflichtmodul oder dessen fehlenden
Mutationsteilnehmer den betroffenen Vertrag und den Mandanten in den Fehlerdaten nach SPEC-125 g) (8).
Die Prüfung beobachtet die Abweisung vor der Archivwiederanwendung und dass diese keine Wirkung ausführt.
Beim Austragen prüft ein weiterer Fall eine Komposition ohne das betroffene Modul. Sie kann dessen Registerzeile
nicht entfernen. Der Fall liest anschließend das Verzeichnis und bestätigt den weiterhin vorhandenen Eintrag.

Im Bestandsprofil bindet die Referenzkomposition den registrierten Identity-Typ an Suchschlüsselverwaltung,
PrincipalIdentity, MutationGuard und MutationParticipant. Der Aufrufer übergibt die Betreiberverwahrung und beide
Archivbindungen über die vorhandenen Konstruktorargumente. Der Startfall prüft die fehlenden Bindungen vor der ersten
Verbindung. Der Durchstich verwendet die getrennte PostgreSQL-Ablage, löst einen Principal auf und führt den
Vermerkabschluss aus. Die betroffenen Bestandsfälle provisionieren die Schlüssel ihrer fiktiven Mandanten je Lauf.

### Betreiberports der Skalierungsmessung

Für das bestehende Ziel aus §2 bindet die Messumgebung die drei Konstruktorargumente
`identityLookupKeys`, `identityDeletionArchive` und `identityMarkArchive`. Eine gemeinsame
Mess-Factory übergibt je A-JVM einen lesenden Lookup-Adapter und **dieselbe** lokale
`PostgresArchive`-Instanz für beide Archivargumente. Die Factory lässt Verbindungsquelle,
Poolgröße, `lease` und `workerCatalog` beim jeweiligen Aufrufer. Sie gehört in
`referenzanwendung/src/messung/`. Sie erreicht `Steuerung.laden`, den Zweig `legacy` in
`Replikat.aufbau`, `MarkenVorprobe` und `Sperrenprobe`. Das schließt die direkten
Replikatstarts der Shell-Vorprobe ein. Der Zweig `modell` und `Steuerung.modellLaden`
verwenden weiter `BlfModelComposition`.

| Schritt | Verantwortlicher und Zustand |
|---|---|
| Anlegen | Jeder Aufruf besitzt ein eindeutiges Compose-Projekt und einen privaten Laufpfad außerhalb des nach `/arbeit` gemounteten Baums (0700, umask 077). Bevor `repo.mk` Elternverzeichnisse anlegt oder die Protokoll-Pipeline des Skripts startet, beansprucht der Launcher für Protokoll `p` die gesamte Belegmenge: `p`, `p.rechte.csv`, `p.katalog.csv`, `p.laeufe.tsv` und den Teilbaum `p.marken`. Auch das Speichern des TSV beim Abbau geschieht unter dieser Reservierung. |
| Belegziele reservieren | Alle Aufrufe desselben Nutzers auf dem Messrechner verwenden dasselbe private Reservierungsverzeichnis (pro UID, unabhängig von Checkout und Laufpfad). In einem einzigen kurzen kritischen Abschnitt (atomarer `mkdir`-Mutex mit Frist) Kandidaten mit allen laufenden Reservierungen vergleichen und bei Konflikt den Aufruf vor jedem Ausgabezugriff mit Status 2 beenden, sonst einen Anspruch je Lauf atomar hinterlegen. Pfade über ihre existierenden Vorfahren einschließlich Symlinks kanonisieren und fehlenden Rest normalisieren. Gleiche Pfade, gleiche bestehende Datei unter zwei Namen (Gerät/Inode) oder Vorfahr-/Nachfahrverhältnisse über Pfadkomponenten kollidieren. Auch gegen die eigenen übrigen Ziele und den Verwaltungsbereich prüfen. Bei unklarem Zustand abbrechen. Disjunkte Mengen können gleichzeitig laufen. Cleanup ab der ersten Ressource einrichten und nur den eigenen Anspruch nach dem letzten Ausgabeschritt freigeben. |
| Betrieb vorbereiten | Vor `laden` einmal je Gesamtaufruf provisionieren. Für `t-messung` pro unterstütztem `LookupPurpose` aktiven Schlüssel mit eigenständigen 256 Zufallsbits via JCA anlegen. Geschützte Datei mit Zuordnung Mandant/Zweck/ID, aktiver ID, allen lesbaren IDs und Material atomar fertigstellen. IDs innerhalb eines Mandanten zweckübergreifend eindeutig halten, weil `mac(tenantId,keyId,input)` keinen Zweck annimmt. Im Leser Mandant und ID gemeinsam auflösen, aktiven Bestand validieren, fehlende, fremde oder doppeldeutige Einträge abweisen. JCA `Mac(HmacSHA256)` pro Operation. Leser erzeugen keine Schlüssel. |
| Archiv starten | Langlebiger Testhelfer im gepinnten JDK im internen Compose-Netz `messung` besitzt je Aufruf seine `TestPki`. Steuerung/Replikate für A und der separate Archiv-PostgreSQL-Dienst teilen **nur dessen Netzwerk-Namensraum** (`network_mode: service:<Testhelfer>`). So erreichen ihre unabhängigen JVMs das Archiv auf `127.0.0.1:5432` mit dessen IP-SAN und die im Blatt und Zwischenzertifikat genannten Loopback-OCSP-/CRL-Endpunkte. Der Testhelfer bleibt bis nach dem letzten A-Client online. Fach-PostgreSQL behält seinen eigenen Namensraum und ist über `postgres:5432` erreichbar. Keine veröffentlichten Ports. Steuerung, Datenbank und Replikate behalten ihre vorgesehenen CPU-/Speichergrenzen. Den Testhelfer getrennt vom Workerpack bauen (`blf-testing` allein für die Test-PKI). |
| Installieren | Ein Archiv-Volume je Projekt, getrennt vom Fach-Volume. Vor Freigabe DDL aus `PostgresArchive.schema()` mit dem bereits gepinnten d-migrate erzeugen und unter der Eigentümerrolle installieren. Writer und Purger mit separaten frischen SCRAM-Zugängen und Rechten wie in `ArchivePostgresFixture.install` für die gelieferten Tabellen. Eigner-/Serverdateien nur für Archiv/Einrichtung, Writer-/Purger-JSON, öffentlicher CA-Anker und Lookup-Datei für A-Clients read-only (Secretdateien 0600, UID passend zu `MESSUNG_NUTZER`). Admin-Zugang, Serverschlüssel und CA-Privatschlüssel bleiben den Clients entzogen. Passwortübergabe über geschützte Dateien bzw. Standardeingabe, der Launcher reicht nur Schrittkennung und Exit weiter und schreibt keine rohe Einrichtungs-Ausgabe in eine temporäre Logdatei. Rollenbefehle und Fehlermeldungen enthalten auch im PostgreSQL-Log kein Passwort. Secretwerte und Schlüsselmaterial stehen allein in den zugeordneten Dateien und im Speicher der zuständigen Prozesse. |
| Verbinden | A liest den Anker als Zertifikat in einen Truststore, übergibt `ArchiveTlsProfile(anchors)`, `ArchiveDatabaseConfiguration("127.0.0.1",5432,"archive","abl",writerRef,purgerRef)` und `DateiSecretProvider` mit zwei `CLIENT_CREDENTIALS` an `PostgresArchive`. Erst wenn echte Clientverbindung und bestehende Initialisierungsprüfung gelingen, dürfen Seed bzw. Replikate starten. Alle verbundenen A-Prozesse sehen dieselben Schlüssel und dieselbe zunächst leere Ablage über das Anlegen jeder Fachkopie und jeden Client-Neustart hinweg. Bei fehlender Bereitstellung technischer Abbruch vor dem Messfenster. |
| Messen und abbauen | Eins-/Zweireplikat-Raster, gemeinsamer Ausgangsbestand je Profil, Pool-/Worker-Einstellungen und Messgrenzen nach SPEC-203 Nr. 2 bleiben maßgebend. Vorproben/Bootstrap liegen außerhalb des Zeitfensters. B startet als eigene Compose-Clientvariante ohne A-Mounts oder Abhängigkeit von den A-Diensten. Am Laufende, auch nach Teilstart, Fehler oder behandelbarem Abbruch, alle eigenen One-off- und Dienstcontainer beenden, projektgebundene Volumes einschließlich der Fachkopien und das Netz entfernen, dann geschützte Dateien und eigene Ausgabesperre entfernen. Cleanup versucht alle Schritte auch bei Einzelfehler, meldet unvollständigen Abbau mit Projektkennung und Exit 2. Die fachlichen Belegdateien bleiben erhalten. |

| Beleg am realen Einstieg | Erwartung und rote Gegenprobe |
|---|---|
| Kleiner A-Seed, zwei getrennte Clients und ein neu erzeugter Client auf der nächsten Fachkopie | Je Mandant/Zweck übereinstimmende aktive/lesbare ID und MAC für dieselbe nicht geheime Probe über JVM-Grenzen, gemeinsamer Archivstand. Den Archivnachweis per regulärem Append/List mit gesondertem Testmandanten außerhalb des Messbestands führen. Eine je JVM neu erzeugte Verwahrung oder je Client eigene Ablage macht die Probe rot. Für den Lookup-Leser zusätzlich vorhandenen `LookupKeyContract` mit frischer, beschreibbarer Testverwahrung ausführen. |
| A-Seed/Replikat einschließlich beider Vorproben, gültiger bzw. falsch zugeordneter Vertrauensanker und fehlende Lookup-Datei | Gültige Bereitstellung erreicht reguläre Start-/Bereitmarken und die vorgesehenen Ausgänge der Vorproben. Mit fremdem Anker scheitert die Archivverbindung, mit fehlender Bereitstellung scheitert der Aufbau vor Freigabe. Bei Parallelaufruf mit getrennten Belegzielen bleiben Schlüssel, DB/Archiv und Abbau isoliert; ein zweiter Aufruf mit gleichem Belegziel berührt den ersten nicht. Teilstart abbrechen, Ressourcen und erhaltene Rohbelege prüfen. |
| Parallelstart und Belege | Ersten Lauf nach Reservierung anhalten. Den zweiten mit identischem `p`, mit `p.rechte.csv` als Hauptziel und mit einem Ziel unter `p.marken/` beginnen, ebenso in umgekehrter Startreihenfolge. Ein Alias auf denselben Pfad zählt ebenfalls als Konflikt. Jeweils Exit 2 vor der ersten Änderung durch den zweiten Aufruf; Bestand, Inhalt und Anspruch des ersten bleiben gleich. Zwei disjunkte Belegmengen im selben Verzeichnis erreichen gleichzeitig ihre Bereitschaft; Abbruch des einen lässt Dienste, Schlüssel und Rohbelege des anderen nutzbar. |
| Beide Archivzugänge und Rechte | Vor der Last über den normalen Adapter für einen gesonderten Testmandanten eine Marke setzen, in einer zweiten JVM auflisten, über `DurableMarkArchive.purge` entfernen und aus einer frischen Sitzung die leere Liste bestätigen. Den Messmandanten unberührt lassen. Mit falschem Purger-Secret gelingt das Setzen, der Purge scheitert und die Marke bleibt lesbar. Für das ausgelieferte Schema explizit alle effektiven Tabellenrechte einschließlich möglicher Rechte über PUBLIC/Mitgliedschaften mit PostgreSQL-Katalogfunktionen prüfen: auch erreichbare Rollen per SET ROLE einbeziehen. Writer genau SELECT/INSERT auf Lösch- und Vermerktabelle, Purger genau SELECT/DELETE auf der Vermerktabelle und keine Rechte auf der Löschtabelle. Beide haben USAGE ohne CREATE am Schema, weder Schema-/Tabelleneigentum noch eine übernehmbare Eigentümerrolle oder Superuser-Rechte. Eine zusätzliche UPDATE-Berechtigung macht das Rechteorakel rot. |
| PKI-Rückruf aus dem A-Namensraum | Vor dem Seed bei laufenden Statusdiensten im Fenster ohne weitere A-Verbindungen den Stand von `TestPki.answered` im Helfer merken. Eine frische A-Client-JVM ohne Sitzungscache stellt mit dem regulären Archivprofil die erste TLS-Verbindung her. Im Delta müssen die Antworten `ocsp <Ausstellerindex> <Seriennummer>: good` für genau das Serverblatt und das Zwischenzertifikat stehen (Serien und Aussteller aus dieser PKI). Nur das Delta dieses Verbindungsversuchs auswerten. Fehlender Rückruf für eines der Zertifikate ergibt einen Befund auch bei erfolgreicher SQL-Verbindung. Der fremde Anker bleibt der gesonderte Fall für die Kettenprüfung. |
| Geheimnisse im Betrieb und bei Einrichtungsfehler | Einen Aufbau mit frischem Wegwerfmaterial untersuchen, während die Dienste laufen. Mountquelle/-ziel, ro/rw, UID/GID des Lesers und effektive Zugriffsrechte auf Host, in Einrichtung, Archiv und A-/B-Client feststellen. Private Stammverzeichnisse 0700 und private Quelldateien 0600; im Archiv auch die lokale Kopie `/run/postgres-tls/server.key` auf privatem tmpfs, postgres:postgres 0600. Je A-Client sind genau seine beiden Rollen-JSON, Lookup-Datei und öffentlicher Anker lesbar, weder Eignerdatei, Serverschlüssel noch CA-Privatschlüssel; B erhält keinen dieser Mounts. Der Testhelfer verwahrt CA-Privatschlüssel im Speicher. Für die PKI-Ausgabe an den Archivdienst benutzt er einen eng begrenzten Ausgabemount. Schreibbarkeit mit den tatsächlichen Client-UIDs prüfen. Eine rw-Clientbindung bzw. eine für andere lesbare Serverkopie führt zum Befund. |
| Ausgaben bei Teilfehler | Beim Einrichten mit gültig erzeugtem Wegwerfmaterial einen definierten SQL-Fehler auslösen. Befehlsausgabe dieses Schritts nur als erlaubte Statuskennung/Exit weitergeben; auch temporäre Kommandoausgaben und PostgreSQL-Logs dürfen keine Zugangsdaten enthalten. Ein privates Prüfhilfsmittel vergleicht während des Laufs und nach dem Fehler Prozessargumente und Umgebung, Container-Metadaten und -Logs, stdout/stderr, temporäre Ausgaben und exportierte Belege mit den erzeugten Secretwerten/Schlüsseldarstellungen, außerhalb der ausdrücklich zugeordneten Secretdateien. Es hält nur Prüfort, Treffer ja/nein und Ergebnis fest. Ein mit synthetischem Marker bestückter Ausgabekanal muss einen Treffer ergeben. Anschließend den Abbau und die weiter verfügbaren fachlichen Rohbelege prüfen. |
| Profil B und voller Lauf | B startet ohne A-Konfiguration, protokolliert ADVANCE und den Durchsatz ohne Quotenziel; A belegt SHARED mit unveränderter Quote. Der Vorschub des Rechtezählers bzw. die falsche Bindung der B-Komposition wird durch die bisherigen Profilprüfungen erkannt. Die Vorproben ersetzen keinen Skalierungsbeleg. Bei der Umsetzung die Sensorzeile und `harness/sensors/skalierungsmessung.md` mit der geänderten Startumgebung nachziehen. |

Der [Messbericht](../../adr/belege/0023/messbericht-slice-564.md) hält das vollständige Raster, die
Gegenproben beider Profile und den Abbau der getrennten Archive fest.

Die Bindung des Einschränkungsprotokolls einschließlich RestrictionLogArchive, IamRestrictionLedger und
keeps_restriction_log hat ihren Träger in 565. Die Betreiberanleitung verlangt vor dem Austragen, jeden anderen
Prozess mit diesem Modul zu beenden. Am getesteten Stand der Closure Matrix und Stempel durch die zuständigen
Läufe erzeugen, die tatsächlich berührten E2E-Auslöser nach SPEC-542 ausweisen.

### Konstruktive Produktverstärkung zur vollständigen Abnahme

Der Entwurf zu [ADR-0144](../../adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md) bindet
vollständige autoritative Quellen, tatsächliche Bindung, lokale geprüfte Mengen-/Resultatfunktion und
produktive Empfänger aneinander. Vor einem erneuten Anspruch ist der vollständige Bau-/Prüfweg dazu
unabhängig zu bestätigen und die gemeinsame Spezifikation freizugeben. Die bisherigen sechs konkreten
Fitness-Bedingungen bleiben bis zum tatsächlich nachgewiesenen gleich- oder höherwertigen technischen
Vertrag und einer gesondert ausdrücklich angenommenen Teilablösung unverändert. Kein bestehender
Test wird wegen dieses Entwurfs als bestanden erklärt.

| Datei / Komponente | Änderungs-Art | Begründung |
| --- | --- | --- |
| `spec/specification.md`, `spec/architecture.md`, `blf-api` (`Persistence.kt`, Manifest-/Nachweisvertrag) | ändern / neu | Autoritative reservierte Verzeichnisressource, gemeinsamer Transaktionssperrpunkt, konkret gebundener vollständiger Nachweis. |
| `blf-engine` (`ModuleRegistry.kt`, `ParticipantPorts.kt`, Java-Kernfunktionen, `blf-engine.yaml`) | ändern / neu | Verbindliche Mengen-/Resultatkonstruktion, erfolgreiche Registrierung nach Commit, vollständige Bindung und Leerheit, reservierte Schlüsselressource. |
| `PostgresStores.kt`, `PostgresInstallationModules.kt`, `PostgresSchema.kt`, `SnapshotSchemaTables.kt` | ändern | Exklusiver Verzeichniszugang, stabile Lesung und reale Layout-/Tabellenbefunde aus der verbindlichen Schemadeklaration. |
| `MemoryRecordStore.kt`, `RecordDeclarations.kt`, `MemoryInstallationModules.kt`, Memory-/Port- und Integrationsverträge | ändern | Gleichwertiger autoritativer Geltungsraum, Sperr-, Deklarations-, Cursor-, Kardinalitäts- und Commit-Vertrag sowie vollständige logische Layoutbefunde. |
| `ReferenceModuleRegistry.kt`, `IdentityArchiveStartup.kt`, `Basiskomposition.kt`, `BlfModelComposition.kt` | ändern | Identische tatsächliche Ressource-/Provider-/Teilnehmerdeklaration und registrierter Start. Vollständige aktuelle Layoutquelle; keine vorweggenommene 560-Historienfreigabe. |
| Die vier IAM-`*InitializationPorts.kt` | ändern | Verbindliche aktive Soll-Verpflichtungsstruktur vor Auflösung der Instanzen, erfolgreiche typisierte Bindung mit derselben Struktur. `requiredPorts()` projiziert ausschließlich sie. |
| Neue lokale Compiler-/Tree-Prüfung mit neutralen Fixtures in der tatsächlichen Teststufe, `ModuleRegistryTest`, `ModuleRegistryPostgresTest`, `InstallationModulesIntegrationTest`, `ParticipantPortsTest`, reguläre Startträger | neu / ändern | Exakte geschlossene Kernelgrammatik und Typ-/Erzeuger-/Empfänger-Fitness; vollständige reale Registry-Lesung und Commitfolge, Layout-/Lesebefunde, finite 15er-Regeltabelle und normale Produktbeobachtungen. |
| Schema-/DDL-Fixtures, Stempel, Signaturstand, Sensorbeschreibung des vorhandenen Testziels, `harness/README.md` und Betriebsdokumentation | ändern / erzeugen | Reale deklarierte Ressourcen und Adapterverträge, neue tatsächliche lokale Strukturprüfungen und deren Ausführungsbindung. |

Die Prüfung unterscheidet den aktiven transaktionsgebundenen Lese-, Bindungs- und Leerheitsbeleg vom
bestätigten Rücklauf der Diagnose oder Registrierung. Die spätere tatsächliche Wiederanwendung und der
Löschlauf bleiben die Wirkungsgegenstände ihrer vorhandenen Trägerslices. Die konkrete Prüfung des
Modulverzeichnisses, der Registrierungsfreigabe, der aktuellen vollständigen Layoutquelle und der
initialisierenden Teilnehmer ist der Produktgegenstand von 564. Die angenommene Entscheidung auf Zweig `adr-0137`
und Slice 560 führen darüber
hinaus historische Herkunft und technische Bindung laufender Schreiber ein; vor deren erstmaliger Nutzung
muss der dortige stärkere Nachweis gelten.

Die unabhängige Verifikation belegt folgende durchgehende Prüfkette für die technische Verstärkung:

- Tatsächlicher Storevertrag einschließlich installationsweiter vollständiger Abfrage und gemeinsamer Sperre,
  realer bestätigter Registrierungsnachzustand und ausschließlicher Verzeichniseingang in beiden Adaptern.
- Lokaler geschlossener JDK-Kern, tatsächliche Typ-/Symbol-/Fabrik-/Empfängerform, unabhängige Mengen- und
  Resultatsemantik. Neutraler struktureller Fixturefehler je Prüfzusage und grüner realer Kern.
- Vollständige tatsächliche Ressource-/Provider-/Teilnehmer- und Layoutquelle; reale normale aktuelle
  Adapterlesungen vollständig nachgewiesener Tabellen, gewöhnliche Fehler- und Bestandsbeobachtungen.
- Tatsächlich aktive Sollverpflichtung vor Instanzauflösung, vollständige finite 15er-Regeltabelle für den
  hier geltenden Teil von SPEC-341 Nr. 1 i), echte Bindungs-/Startfälle und vollständiger Empfängerkreis.
- Reguläre `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung`, `make gates`
  und gültiger Signatur-/Schema-/Stempelstand. Vor Closure der integrierte Lieferstand und die in §2
  vereinbarte serielle reguläre Durchstichabnahme. Die oben beschriebenen zusätzlichen technischen Nachweise
  werden einzeln aufgeführt; noch ausstehende beobachtete Ergebnisse bleiben offen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) liegt in `done/`; die
Sätze nach [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) stehen
damit auf `main`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Eintragen verlangt eine Änderung am Port
  `InitializationParticipant` in `blf-api`; dann geht der Port in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Ein Modul schreibt in die Datenhaltung, ohne Schemaressource zu liefern oder Typen
  zu registrieren (Re-Evaluierungs-Trigger von
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)); dann folgt eine
  Festlegung vor dem Bau.

- `in-progress` → `open` (Unterbrechung des Laufs): Der Operator entscheidet nach Inkrafttreten dieses Triggers
  ausdrücklich über die Aussetzung und lässt die Priorität der Wiederaufnahme offen. Voraussetzung dafür ist,
  dass die unabhängige Verifikation V-1 als offen führt und die unabhängige Prüfung keinen vollständigen
  ausführbaren Abnahmeweg für die noch ausstehenden Belege bestätigt.
- Vor der Rückführung verankert der Planner hier den tatsächlichen Beschluss, den letzten Verifikationsbericht
  mit dessen Prüfstand, die unabhängige Beurteilung des Abnahmewegs und die erhaltene Zweigspitze. Die Berichte
  bleiben über ihren Pfad und den dazugehörigen Commit im erhaltenen Zweig auflösbar.
  Zweig, Arbeitsbaum und Belege bleiben erhalten. Die DoD und die Zuständigkeit für den Befund bleiben bei diesem
  Slice. Die Reservierung der Schreibpfade endet mit der Rückführung; der Planner setzt `Verantwortlich:` auf
  `—` und benennt die bisherige Verantwortung im Beschlussbeleg.
- Wiederaufnahme nach einer solchen Unterbrechung: Der Verantwortliche benennt einen konkret verfügbaren
  und unabhängig bestätigten vollständigen Abnahmeweg für V-1. Nach Priorisierung
  gelten der Starttrigger oben, der Abgleich der tatsächlichen Schreibpfade, ein freier Lauf und der Anspruch
  auf `main`. Die Verifikation entscheidet später am integrierbaren Stand über den Befund.

**Rückführungsgrund (2026-12-21).** Die ausdrückliche Freigabe des Operators umfasst die Umplanung
und die Rückführung nach Wirksamwerden des Trigger-Commits `61a0563f9`; die Wiederaufnahme bleibt offen.
Bisher verantwortlich: Codex (Implementer), Zweig `slice-564`, erhaltene Spitze `84d58336f`.
V-1 ist offen gemäß den Berichten im Verzeichnis `docs/reviews/` des erhaltenen Zweigs:
`2026-12-21-slice-564-verifikation.md` und
`2026-12-21-slice-564-testkante-verifikation.md` (Prüfstand `09f8d217a`, Bericht in `3d85f83c5`).
`2026-12-21-slice-564-abnahmeweg-review.md` (`84d58336f`) bestätigt die fehlende
vollständige Abnahmemöglichkeit für die ausstehenden Belege. Der Worktree bleibt für die Wiederaufnahme erhalten.

**Wiederaufnahme (2026-12-21).** Der Operator hat den gemeinsam nachgeprüften Entwurf der konstruktiven
Modulbindung R2 (Patch-SHA-256 `28c19e6cf73c8edbbe417854a1344b90b7448640ded36d446eaaea7d1463a1bf`)
und die Wiederaufnahme freigegeben. Der Bericht
`2026-12-21-slice-564-konstruktiver-nachweis-r2-nachschau.md` im Reviewverzeichnis des wiederaufzunehmenden Zweigs
bestätigt die konkrete Vor-Bau-Machbarkeit des vollständigen Bau- und Nachweisplans einschließlich des
öffentlichen Port- und Quellenanschlusses. Der erhaltene Zweig `84d58336f` übernimmt nach dem Anspruch den
aktuellen Hauptzweigstand und die freigegebene gemeinsame Norm- und Planfassung in §3.
Die bisherige Abnahmepflicht und V-1 bleiben bis zur tatsächlichen vollständigen Leistung, ihrer unabhängigen
Verifikation und einer gegebenenfalls gesondert angenommenen präzisen Teilablösung der Fitness-Bedingungen offen.
Gemeinsame Schreibpfade werden nach §5 des Wellenplans abgestimmt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fälle aus §2 sind grün. Die sechs dort benannten Kausalaussagen tragen die vollständigen konstruktiven
Nachweisketten nach SPEC-428 Nr. 8 g) mit tatsächlichen neutralen Struktur- und Vertragsgegenbelegen,
regulären fachlichen Beobachtungen und unabhängiger Bestätigung aller Prüfglieder. Die übrigen Fitness- und
Rotnachweispflichten behalten ihren Vertrag. `ModuleRegistry.deregister` liegt im Hauptquelltext von
`blf-engine`, und §7 enthält den Lerneintrag.

**Operatorfreigabe 2026-12-21:** Der Operator hat
[ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md)
und die gemeinsam geprüfte Spezifikation R2 angenommen. Die
[Stärkenachweis-Verifikation](../../../reviews/2026-12-21-slice-564-adr-0144-konstruktive-verifikation.md)
auf `4ad56fe3c` und der
[Spec-/ADR-Review](../../../reviews/2026-12-21-slice-564-adr-0147-spec-review.md) tragen die präzise Teilablösung
der sechs besonderen technischen Nachweisformen. Die regulären Closure- und Release-Nachweise und
die vollständige Verifikation des endgültigen Lieferstands sind verbindlich.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Ausgang: entfallen.** [Slice 315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) prüft
  nach §1 und §2 das Modulverzeichnis. Sein Start setzt nach §4 diesen Slice in `done/` voraus.
  Die Bindungsentscheidung folgt
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3.
  Die [Abschlussverifikation](../../../reviews/2026-12-21-slice-564-abschlussverifikation.md) bestätigt den
  konkreten vorgelagerten Modulentscheid; die tatsächliche Wiederanwendung bis READY bleibt bei Slice 315.

## 7. Closure-Notiz

### Unabhängiger Stärkenachweis und angenommene Fitness

Die [konstruktive Verifikation](../../../reviews/2026-12-21-slice-564-adr-0144-konstruktive-verifikation.md)
auf `4ad56fe3c` bestätigt die gleich- oder höherwertigen sechs vollständigen technischen Kausalketten zu V-1.
Die beide tatsächlich eingesetzten Adapter wurden für PERS-CT-31 bis PERS-CT-33 regulär geprüft. Der Operator
nahm [ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) und die gemeinsam geprüfte
Spezifikation R2 auf Basis des [Spec-/ADR-Reviews](../../../reviews/2026-12-21-slice-564-adr-0147-spec-review.md)
an. Die technisch präzise Fitness ersetzt die sechs früheren besonderen Nachweisformen in ihrem angenommenen
Geltungsbereich. Die tatsächliche unabhängige Abschlussverifikation des Lieferstands steht im anschließenden
Abschnitt.

### Reguläre technische Abnahme und Abschlussdurchstiche

Der Gate-Lauf auf `cae81c642` meldete Exit 0, 592 Vertragsfälle PASS und fünf Integrations-/Generator-Einheiten
PASS. Die nach Übernahme von `main` (`f6e11ca8d`) erzeugten Stempel und Abdeckungsmatrix liegen in `b9aaefe37`.
`make spec-abdeckung` meldete 2949 Fälle mit Kennung, 590 Festlegungen ohne Nachweis und null Formbefunde.
`make stempel-check` auf `b9aaefe37` meldete Exit 0.

Der erste reguläre PostgreSQL-Durchstich auf `b9aaefe37` meldete 191/192 Fälle PASS und einen Fehler in
520,546 s. Die [unabhängige Nachschau](../../../reviews/2026-12-21-slice-564-vorrang-fixture-nachschau.md)
auf `e401bfce2` bestätigt den korrigierten Beobachtungszeitpunkt der Vorrang-Fixture nach vollständig
beendeter Replikainitialisierung. Die fachlichen Assertions, tatsächlichen Commitwirkungen und Wartebedingungen
sind erhalten. Der Diff betrifft ausschließlich die beiden Durchstichquellen.

| Target auf `e401bfce2` | Ausgeführte Fälle | Exit | Dauer |
|---|---|---|---|
| `make e2e-embedded` | `durchstichTest` 192 | 0 | 519,343 s |
| `make keycloak-e2e-embedded` | `keycloakTest` 13, `ganzerWegTest` 1 | 0 | 173,841 s |

Die drei tatsächlichen Laufnachweise (`lauf.tsv` unter `build/e2e/embedded/`) nennen exakt
`e401bfce2c576d8132fc7b9cdd5184c700e3e61c`, `sauber ja`, `gradle-9.9.3-bin`, Exit 0 und denselben
Artefaktdigest `sha256:3b0fcd114ef181b4c9af4bb87ef31429370b2455b795db9d17c6f82ae09f17ea`.
Die JUnit-Berichte zählen 206 ausgeführte Fälle, null Fehler, null Fehlschläge und null ausgelassene Fälle.
Die beiden regulären Modul- und Bestandsaufbau-Fälle in `ModuleRegistryPostgresTest`, die
registrierungsunabhängige Bestandslesung von `ReplayStartupPostgresTest` sowie die beiden Vorrang- und
Fortsetzungsfälle bestanden. Der reguläre `KeycloakDurchstichTest` zum Archivstart bestätigt die Startabweisung
bei fehlender Modulbindung und unveränderten Auftrag, Objekt und Archiveintrag. Der ganze Weg bestand ebenfalls.
Beide Targets zusammen dauerten erfolgreich 693,184 s. Einschließlich des zuvor fehlgeschlagenen
PostgreSQL-Durchstichs wurden 1213,730 s Laufzeit beobachtet.

Der erneute vollständige Schlusslauf auf `e25bd4ba2` bestand mit Exit 0 in 477,012 s. Der Gate-Marker
nannte exakt `e25bd4ba2`. Beide Referenz-Testeinheiten liefen erneut und bestanden. 23 Module erreichen
die geltenden Coverage-Untergrenzen; SOLID meldet 0 FAIL. Vertragsprüfung 592 PASS, fünf
Integrations-/Generator-Einheiten PASS, `make spec-abdeckung` 2949 Fälle mit Kennung, 590 Festlegungen
ohne Nachweis und null Formbefunde. Die abschließende Stempelprüfung meldet gültige Stempel.
Der Commit `a8bceff84` enthält die drei vom Lauf erzeugten Referenzanwendung-Teststempel.

Die unabhängige [Abschlussverifikation](../../../reviews/2026-12-21-slice-564-abschlussverifikation.md)
prüft die tatsächlich ausgeführten Nachweise, den Normabgleich und die unveränderten Produkt- und Testquellen
zwischen E2E- und Schlussprüfstand. Sie bestätigt alle drei Lieferpunkte, V-1 geschlossen, keine neuen Befunde.
Der unveränderte Bericht liegt in `b9879dd3d`.

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

- **Was hat funktioniert:** Die modulgebundene vollständige Verzeichnislesung, Registrierung vor Modulschreiben,
  vollständige aktuelle Layout-/Tabellenbefunde beim Austragen und die konfigurierte Pflichtportstruktur werden
  aus den tatsächlich gebundenen Quellen gebildet. Der unabhängige
  [Stärkenachweis](../../../reviews/2026-12-21-slice-564-adr-0144-konstruktive-verifikation.md)
  bestätigt die sechs Kausalketten auf `4ad56fe3c`. Der reguläre Schlussdurchstich auf `e401bfce2`
  bestand in beiden Targets 206/206 Fälle mit 0 Fehlern, Fehlschlägen und ausgelassenen Fällen.
  Die unabhängige [Abschlussverifikation](../../../reviews/2026-12-21-slice-564-abschlussverifikation.md)
  bestätigt alle Lieferpunkte, V-1 geschlossen, keine neuen Befunde.
- **Was ging anders als geplant:** Die sechs früheren technischen Kausalbelege wurden durch die tatsächlich
  verifizierte vollständige konstruktive Nachweiskette gemäß der angenommenen
  [ADR-0147](../../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) ersetzt. Die regulären Wirkungs-
  und sonstigen Abnahmepflichten sind erhalten. Die Test-Fixtures-Kante trägt die angenommene
  [ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) mit tatsächlicher
  [Nachprüfung](../../../reviews/2026-12-21-slice-564-testkante-verifikation.md). Der erste E2E-Lauf auf
  `b9aaefe37` hatte einen Fehler wegen vorzeitiger Aktivierung der Vorrang-Fixture. Die
  [Nachschau](../../../reviews/2026-12-21-slice-564-vorrang-fixture-nachschau.md) auf `e401bfce2`
  bestätigt den korrigierten Beobachtungszeitpunkt und die erhaltenen fachlichen Assertions. Beide Targets
  wurden anschließend vollständig erfolgreich ausgeführt. Der
  [Messbericht](../../adr/belege/0023/messbericht-slice-564.md) belegt auf `3b500650f` das Vollraster
  mit 20 korrekten Zellen, Profil A Faktor 1,704 bei Ziel 1,6 und Profil B 60,75 bzw. 71,55 Aufträge/s
  (ohne Quotenziel). Das Messresultat bleibt an den dokumentierten Ausgangsstand und Hostaufbau mit erfasster
  Fremdlast gebunden.
- **Steering-Loop-Eintrag:** Die vollständige fachliche Zusicherung zu Verzeichnis, Layoutdomäne und Pflichtports
  bindet die tatsächlich autoritativen Quellen und tatsächlichen Erzeuger und Empfänger an geschlossene fachliche
  Relationen. Trennende lokale technische Prüfbelege und reguläre reale Speicher-/Kompositionsbeobachtungen werden
  gemeinsam verifiziert. Jede Änderung der tatsächlichen betroffenen Quellen- oder Wirkungsbindung verlangt den
  erneuten vollständigen Nachweis dieser Kette.
  liegt in: `spec/specification.md §SPEC-428 Nr. 8 g)` · seit slice-564
- **Beobachtungs-Register:**
  [Dauer der Durchstiche](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-564.md)
  (erfolgreiche Folge 693,184 s, insgesamt mit Vorläufer 1213,730 s),
  [ursprüngliche Abnahmelücke](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-564.md)
  und [Messung unter Fremdlast](../observations/BEO-ALL/messung-unter-fremdlast/evidence/slice-564.md).
- **Folge-Slices:** [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) trägt die
  tatsächliche Wiederanwendung bei Initialisierung bis READY,
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) den produktiven
  Löschlauf einschließlich DELETED, DELETION_PENDING, WARN und Metrik,
  [slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md)
  die Bindung und Wiederanwendung des Einschränkungsprotokolls und
  [slice-560](../in-progress/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md) die weitergehende
  historische Layout-/Schreiberbindung. [slice-308](../in-progress/slice-308-sammlungs-regelausdruecke-anbinden.md)
  übernimmt den integrierten Stand und gleicht die Schreibpfade gemäß seinem §4 ab.
- **Risiken aus §6:** Entfallen. Der 315-Plan übernimmt die konkret spezifizierte Verzeichnisbindung und
  den Starttrigger. Die ursprüngliche Abnahmelücke V-1 ist geschlossen. Die nächste
  Wellen-Closure prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation` (offen) — der Kern prüft keinen Modul- oder
Typnamen, die Pflicht folgt aus Verzeichnis und `requiredPorts`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
