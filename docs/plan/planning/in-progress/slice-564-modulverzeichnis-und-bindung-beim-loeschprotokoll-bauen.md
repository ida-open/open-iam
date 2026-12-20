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
(allein die Pflicht der Ports aus `requiredPorts`) und Nr. 7.

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1 und Nr. 8 mit a) und b) · `SPEC-446` Nr. 5 (`blf_installation_module`) ·
`SPEC-125` g) (8) und (9) · `SPEC-301` Nr. 5 b) · `SPEC-309` Nr. 8 f) · `SPEC-341` Nr. 1 i) (Tabelle `requiredPorts`,
ohne die Zeilen
zu `RestrictionLogArchive` und `IamRestrictionLedger`) · `SPEC-362` Nr. 5 a) · `SPEC-411` Nr. 1.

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
  [slice-560](../open/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md);
  hier hält sie die Betreiberanleitung
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md), Konsequenzen,
  Grenze).
- DDL beim Austragen — das Framework führt kein DDL aus (`SPEC-256`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Verzeichnis und Bindung: `blf_installation_module` in beiden Persistenzadaptern, Eintragen vor dem ersten
      Schreiben. Initialisierungsfall: Eine Komposition mit `open-iam-provisioning` initialisiert und legt einen
      Auftrag zu O an, der Mandant führt kein `account`; Löschprotokoll mit O, Komposition ohne
      `open-iam-provisioning`: `InitializationFailed` `PORT_NOT_CONFIGURED` ohne Schreiben; ebenso ohne jeden Datensatz
      des Moduls im Mandanten und mit nicht lesbarem Verzeichnis. Gegenprobe: Bei gleichem anzuwendendem Eintrag
      lässt die Bindungsprüfung dieselbe Komposition zur Anwendung zu, wenn das Verzeichnis das Modul nicht
      nennt und die übrigen Bindungen
      bestehen. Ohne offenen Eintrag kann die Komposition initialisieren. Die erfolgreiche Initialisierung mit
      tatsächlicher Anwendung und anschließendem READY belegt 315 §2. Rot unter „Bindung allein nach Objekttypen“
      und „Initialisierung trägt nicht ein“. Der tatsächlich gespeicherte Objekttyp und die tatsächlich beteiligten
      Relationsarten bleiben auch bei kleinerer Registrierung feststellbar. Vor einer Wiederanwendung prüft die
      Komposition das unter Sperre gelesene Ergebnis nach ADR-0136.
- [ ] Modulbestand und Austragen: Bei vollständiger Komposition gibt der Kern den Lauf frei; fehlt ein Modul oder
      ist das Verzeichnis unlesbar, gibt er ihn mit der jeweiligen Ursache nicht frei. Der Entscheid schreibt nichts.
      Mit einem Datensatz in irgendeinem Mandanten oder einer nicht lesbaren Tabelle ergibt Austragen `IN_USE`, der
      Eintrag bleibt. Sind alle Tabellen leer, folgt `DEREGISTERED`, und der Entscheid gibt den Lauf auch ohne dieses
      Modul frei. Gegenproben: fehlendes Modul als gebunden bewertet, unlesbares Verzeichnis als leer behandelt,
      Austragen ohne Prüfung der Tabellen. 510 §2 belegt den anschließenden Löschlauf und seine Signale.
- [ ] Verlangte Ports: `requiredPorts` je Teilnehmer nach der Tabelle in `SPEC-341` Nr. 1 i), ohne die Zeilen des
      Einschränkungsprotokolls. Die Referenzkomposition bindet DurableMarkLedger aus Identity und UnapprovedAssignments
      aus Access. Die Fälle prüfen ausstehende Einträge und ClosedMark in der Anlass-Transaktion sowie nicht beendete
      DIRECT- und RULE-Zuweisungen mit Berechtigung und optionaler Identitätsmenge.
      Initialisierungsfall: `open-iam-identity` mit eingeschalteter Ablage ohne
      `DurableMarkArchive`, `open-iam-provisioning` mit registriertem `identity` ohne `IdentityDirectory` bzw. ohne
      `DurableMarkLedger`, je weitere Zeile ein Fall ohne einen ihrer Ports: `PORT_NOT_CONFIGURED` mit dem Namen des
      Ports. Rot unter „Teilnehmer nennt den Port nicht in `requiredPorts`“.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] Doku-Update: Die Betreiberanleitung nennt das Austragen und verlangt, jeden anderen Prozess mit dem Modul vorher
      zu beenden.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung ist ebenfalls eine Antwort in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Neue Dateinamen bezeichnen geplante Träger.
Der Bestandsnachweis folgt
[ADR-0136](../../adr/0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).
Die Bereitstellung führt im PostgreSQL-Grundschema ein Installationsinventar der Objekt- und Relationstabellen
mit fachlicher Kennung und physischem Layout. Die Referenzmigration vergleicht bei älteren Sicherungen die
zu übernehmende Zuordnung mit dem unabhängigen Inventar des gesicherten Standes. Prüfung, Tabellenumstellung und
Freigabe erfolgen unter Schreiberausschluss. Der Betriebsleitfaden nennt die Unterlagen und die Wiederherstellung.
Die Objekt- und Relationsinstanzen bleiben in ihren Fachtabellen. Registrierte und ältere Referenzlayouts benutzen
dieselben installierten Zuordnungen auch bei später eingeschränkter Registrierung.

Persistence.kt, die Speicherimplementierungen und das öffentliche Testkit erhalten den transaktionsgebundenen
Bestandsaufruf. PERS-CT-22 verwendet zwei eigenständig konfigurierte Leser über denselben festgeschriebenen Zeilen.
Der PostgreSQL-Integrationsfall prüft Tupelsperre, Rollback, beide Richtungen, Selbstbezug, Mandant und fehlende
Registrierung. Er trennt lesbaren unfertigen Nachweis, technisch unlesbaren Katalog und tatsächlich fehlendes Objekt.
Der Start plant aus der Vorablesung, nimmt Teilnehmersperren und vergleicht den gesperrten Stand vor jeder Wirkung.
Verschwinden rollt vorbereitete Änderungen zurück. Ein neu vorgefundener Typ erzwingt neue Planung innerhalb des
bestehenden Versuchslimits. Das vollständige Anwenden bis READY belegt weiterhin 315. Signaturvergleich und
Sensorbeschreibungen führen den erweiterten Adaptervertrag mit.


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
| `iam/application/open-iam-identity/src/main/kotlin/io/github/pt9912/openiam/iam/identity/IdentityInitializationPorts.kt`, `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AccessInitializationPorts.kt`, `iam/application/open-iam-governance/src/main/kotlin/io/github/pt9912/openiam/iam/governance/GovernanceInitializationPorts.kt`, `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningInitializationPorts.kt` | neu | Die gebundenen IAM-Teilnehmer deklarieren die Portpflichten in den unten genannten Zuständen. Governance hat auf dem Ausgangsstand noch keinen produktiven Teilnehmer. |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/engine/ModuleRegistryTest.kt`, `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/InstallationModulesIntegrationTest.kt`, `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ModuleRegistryPostgresTest.kt` | neu | Verzeichnisentscheid und Transaktion in beiden Bindungen sowie registrierter und ausgelassener Teilnehmer an der produktiven Initialisierung. |
| [IdentityArchiveStartupTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/IdentityArchiveStartupTest.kt), [BlfModelCompositionTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/BlfModelCompositionTest.kt), [ReferenzschemaTest.kt](../../../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ReferenzschemaTest.kt) | ändern | Frühe Abweisung sowie korrekte Registrierung im jeweiligen Profil. |
| [betrieb-restore.md](../../../../docs/user/betrieb-restore.md), [README.md](../../../../harness/README.md), [test.md](../../../../harness/sensors/test.md), [integration-test.md](../../../../harness/sensors/integration-test.md), [durchstich.md](../../../../harness/sensors/durchstich.md) | ändern | Werkzeuglauf, Ergebnis, Beenden weiterer Prozesse vor Austragen und Reichweite der Sensoren. |
| [spec-abdeckung.md](../../../../docs/developer/spec-abdeckung.md) | ändern (erzeugt) | Matrix auf dem integrierten Stand, zugehörige Stempel entstehen aus den Läufen. |

Die Komposition bindet RecordDurableMarkLedger an den RecordStore von Identity. Ein CLEAR schreibt den ausstehenden
Vermerk und ClosedMark atomar. Die PostgreSQL-Ableitung führt iam_mark_pending und iam_closed_mark.
Access liest für UnapprovedAssignments den Stand der Zuweisungen und die Berechtigungen der Rolle in derselben
Transaktion. Die Fälle unterscheiden DIRECT, RULE, genehmigte und beendete Zuweisungen, Mandant, Berechtigung und
Identitätsfilter. Die leere Ablage lässt das vollständig gebundene Identity-/Rollenprofil starten.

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

Die Bindung des Einschränkungsprotokolls einschließlich RestrictionLogArchive, IamRestrictionLedger und
keeps_restriction_log hat ihren Träger in 565. Die Betreiberanleitung verlangt vor dem Austragen, jeden anderen
Prozess mit diesem Modul zu beenden. Am getesteten Stand der Closure Matrix und Stempel durch die zuständigen
Läufe erzeugen, die tatsächlich berührten E2E-Auslöser nach SPEC-542 ausweisen.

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

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Fälle aus §2 sind grün und unter ihren Mutationen rot, `ModuleRegistry.deregister` liegt im Hauptquelltext von
`blf-engine`, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
  beschreibt die Bindung noch „nach Objekten des
  Mandanten“ ([ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) Nr. 7 a));
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 ersetzt sie
  durch das Verzeichnis. Startet slice-315 vor diesem Slice, baut er die abgelöste Regel. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks).

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** und die **vier Pflichtkriterien**.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation` (offen) — der Kern prüft keinen Modul- oder
Typnamen, die Pflicht folgt aus Verzeichnis und `requiredPorts`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
