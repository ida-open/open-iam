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

**Berührte Spec-Stellen:** `SPEC-256` Nr. 1 · `SPEC-386` Nr. 6 · `SPEC-428` Nr. 3 bis 8 · `SPEC-441` Nr. 2 i) ·
`SPEC-203` — gelesen, nicht geändert.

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
nachweislich leeres Modul austragen, sobald seine letzte Bindung und sein letzter aufgenommener Schreibvorgang enden.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md)): Den Nachweis der
Tabellen baut [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md), Port
und Vertragsfall [slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md);
hier werden
beide gebunden. Den Vertrag entscheidet
[slice-560](../done/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md), Verzeichnis und Werkzeug
liefert [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Rückkehr nach `CREATED`, kein neuer Versuch derselben Komposition, kein Übergang nach `CLOSED` —
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) baut den Lebenszyklus.
- Kein Löschlauf eines Mandanten — [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Keine DDL — der Betreiber führt sie nach `SPEC-256` aus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Bindung:** Beide Kompositionen binden ihre Module vor dem Eintragen und schützen jede schreibende Transaktion
      vor der Facharbeit. Nach dem Verlust schreibt die Instanz nichts; jede weitere Transaktion ist `UNAVAILABLE`,
      und Driving Ports melden `NOT_INITIALIZED`. Den Übergang nach `CLOSED` und den neuen Versuch derselben
      Komposition baut [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ModuleRegistry.kt`, `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ReferenceModuleRegistry.kt` | update | Bindung vor dem Eintragen, Werkzeuglauf unter Ausschluss |
| `Basiskomposition.kt`, `BlfModelComposition.kt` ebenda | update | Hülle um jede schreibende Transaktion, an einer Stelle |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresUnitOfWork.kt` | update | `rightsSnapshot` weist schreibende Operationen ab |
| Upgrade-Targets und Schemabereitstellung (`StandCauseUpgrade.kt`, `PostgresValueFormUpgrade.kt`, `PostgresReplayCatalogSetup.kt` mit `adopt`, `adoptModules`, `migrate` und `migrateModules`, `ProcessActivationInstallation.java` und die übrigen) | update | Ausschluss ohne Warten |
| `ModuleRegistryTest.kt`, `InstallationModulesIntegrationTest.kt`, `ModuleRegistryPostgresTest.kt`, Start- und Abschaltfälle beider Kompositionen; `ManifestStructureTest.kt`, `ManifestWiringTest.kt` | update / neu | K1 bis K9; `ManifestStructureTest.kt`, `ManifestWiringTest.kt`: erlaubte Form mit Ausschluss vor dem Lesen; ein Gegenbeispiel ohne Ausschluss wird abgewiesen |
| `docs/user/betrieb-restore.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Anleitung, Beschreibung der Läufe und der Messung, Sollform, Matrix, Stempel |

**Schreibwege:**

| Weg | Behandlung |
|---|---|
| `unitOfWork` beider Kompositionen, auch Worker, Hintergrundarbeit, Broker-Eingang und Start | geschützt, an einer Stelle umhüllt |
| `PostgresUnitOfWork.rightsSnapshot` | bleibt ohne Modulschutz, wird dafür nachweislich nicht schreibfähig: Der Adapter weist in dieser Betriebsart jede schreibende Operation vor der Anweisung als Programmfehler ab. `READ ONLY` scheidet aus, weil der Leseweg den Mandantensatz mit `FOR SHARE` sperrt |
| `PostgresUnitOfWork.readOnlySnapshot` | nur lesend, unverändert |
| Upgrade-Targets und Schemabereitstellung | erwerben den Ausschluss der betroffenen Artefakte, ohne zu warten, und enden bei Belegung ohne Änderung; der Erwerb liegt vor dem DDL und vor `LOCK TABLE` in `ModuleOriginProof.publication`, das auf laufende Schreiber wartet. Betroffen sind die Artefakte der Zuordnung davor und danach |

**Aufbau der E2E-Fälle:** Ohne Nachweis der Modultabellen endet jedes Austragen mit `IN_USE`. K5, K7 und K8 richten
ihn deshalb ein (`installDerivedSchema` mit `modules` aus `Referenzschema.moduleInventory`); sonst wäre K7 aus dem
falschen Grund grün.

Schreibt heute ein Weg über `rightsSnapshot`, stellt der Implementer ihn auf `unitOfWork` um und nennt ihn hier.

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| K1 | leere Modulmenge ohne Port; nichtleere ohne Port | Start ohne Sitzung; `PORT_NOT_CONFIGURED` mit `ModuleUseStore` | Unit | Port immer bzw. nie verlangt |
| K2 | Binden scheitert; Bestätigen beim Eintragen scheitert | `PORT_UNAVAILABLE`, kein Eintrag, keine Sperre bleibt | Unit | Eintragen vor der Bindung |
| K3 | je Schreibweg der Tabelle eine Transaktion nach dem Verlust | `UNAVAILABLE` ohne Fachwirkung | Unit, dazu E2E für Objektbefehl und Worker | ein Weg ohne Hülle |
| K4 | Upgrade-Target bei laufender Komposition | endet ohne Änderung | Integration | Ausschluss nicht verlangt |
| K5 | zwei Instanzen, eine beendet; Werkzeug; danach die zweite beendet | `IN_USE`, dann bei Leere `DEREGISTERED` | E2E | eine Bindung genügt nicht zum Halten |
| K6 | Werkzeug prüft, während eine Instanz startet | Der Start scheitert mit `PORT_UNAVAILABLE` und schreibt nichts; nach dem Ende des Werkzeugs gelingt ein neuer Start und trägt das Modul neu ein | E2E | Ausschluss nur auf der Verzeichniszeile |
| K7 | Modul mit Daten, alle Instanzen beendet | `IN_USE`, Eintrag und Merkmal unverändert | E2E | Leerheit nicht geprüft |
| K8 | Austragen, danach Mandanten löschen bzw. Löschprotokoll anwenden ohne das Modul | gelingt ohne das Modul; mit Daten wäre das Austragen abgewiesen (K7) | E2E, Löschprotokoll; Löschlauf Ausnahme: [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) | Eintrag bleibt nach `DEREGISTERED` |
| K9 | schreibende Operation in einer Transaktion aus `rightsSnapshot` | Programmfehler vor der Anweisung; Lesen samt Sperre des Mandantensatzes gelingt | Integration | Prüfung der Betriebsart entfernt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-428` Nr. 3 c): Portpflicht, Ausfall beim Binden | K1, K2 |
| `SPEC-428` Nr. 8 a): Bindung vor dem Eintragen, Schutz jeder Transaktion | K2, K3 |
| `SPEC-428` Nr. 8 a): Verlust vor bzw. in `READY`, `CLOSED`, neuer Versuch | K3 für das Schreiben; Ausnahme: übrige Teile [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) |
| `SPEC-428` Nr. 8 b): Ausschluss, Leerheit, `IN_USE`, Meldung nach Commit | K5, K6, K7; unbekannter Ausgang des Commits: Unit am Werkzeug |
| `SPEC-256` Nr. 1: Ausschluss während einer Schemaänderung | K4; Nachweis Ausnahme: [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) |
| `SPEC-441` Nr. 2 i): Port und Sitzung | Ausnahme: [slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md) |
| `SPEC-386` Nr. 6: Schutz vor dem Rechtezähler | K3; `rightsSnapshot` schreibt nicht, K9 |
| DoD Bindung / Austragen / Aufwand | K1 bis K3, K9 / K4 bis K8 / Messlauf |

**Messung:** Sie nennt für dasselbe schreibende Profil Stand, Arbeitsvorrat, Replikate, zusätzliche Sitzungen und
Durchsatz vor und nach dem Schutz; der Lauf erreicht die Bestätigung der Bindung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-772](../done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md) und
[slice-316](../in-progress/slice-316-explizite-archivabschaltung-anbinden.md) liegen in `done/`, und kein Slice in `in-progress/`
ändert `Basiskomposition.kt`. Das [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md) ist eingearbeitet,
die Nachschau bestanden. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-772
und slice-316.

**Berührungen:** [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
[slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
[slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-316](../in-progress/slice-316-explizite-archivabschaltung-anbinden.md) ändern `Basiskomposition.kt` und gehen voraus.
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) zieht
`BlfModelComposition.kt` um, [slice-607](slice-607-gemeinsame-bausteine-der-referenzanwendung-als-eigenes-projekt.md)
`ReferenceModuleRegistry.kt`; wer später startet, arbeitet am neuen Ort.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) beginnt.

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
