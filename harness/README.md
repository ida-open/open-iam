# Harness

---

## Purpose

Dieser Harness verbindet bestehende Spezifikationen, ADRs,
Planning-Dokumente und Gates. Er ist **kein Ersatz** für `spec/` oder
`docs/`, sondern ein **Einstiegspunkt** für Menschen und AI-Code-Agenten.

Wenn diese Datei einer kanonischen Quelle widerspricht, **gewinnt die
kanonische Quelle**, und diese Datei wird angepasst.

Strukturregeln (Verzeichniskonvention, ID-Schemata, Modus-Deklarationen
pro Sub-Area, Zusatzklassen für Sensors-Bindung) sowie Adaptionen ggü.
der adoptierten Baseline leben in [`conventions.md`](conventions.md).
Diese Datei dupliziert sie nicht.

## Source precedence

| Rang | Datei | Charakter |
|---|---|---|
| 1 | [`spec/lastenheft.md`](../spec/lastenheft.md) | vertraglich abnahmebindend |
| 2 | [`spec/specification.md`](../spec/specification.md) | technisch fortschreibbar |
| 3 | [`spec/architecture.md`](../spec/architecture.md) | Komponenten/Sequenzen, meilensteinfrei |
| 4 | [`docs/plan/adr/`](../docs/plan/adr/) | Architekturentscheidungen |
| 5 | [`docs/plan/planning/in-progress/roadmap.md`](../docs/plan/planning/in-progress/roadmap.md) | Wellen-Sequenz |
| 6 | `docs/user/*` *(falls vorhanden)* | Operations, Quality, Releasing | <!-- d-check:ignore (Verzeichnis optional; entlinkt, da im frischen Repo selten vorhanden) -->
| 7 | [`README.md`](../README.md) | Projekt-Überblick |
| 8 | [`AGENTS.md`](../AGENTS.md) | Agent-Briefing |
| 9 | diese Datei | Harness-Einstieg |

> Die Ränge 1–3 sind die **drei Spec-Straten** — Vertrag, Technik, Sicht —,
> und alle drei sind obligatorisch (Baseline-Regelwerk
> `grundlagen-referenz-richtung.md` §Spec-Straten). **Adaption ist die
> Zwei-Straten-Form, nicht die Drei-Straten-Form**: Wer Rang 2 streicht,
> deklariert das als `MR-<NNN>` in [`conventions.md`](conventions.md) und
> nummeriert neu (dann acht Ränge).

## Guides (Feedforward-Quellen)



| Quelle | Inhalt |
|---|---|
| [`spec/lastenheft.md`](../spec/lastenheft.md) | Anforderungen, IDs, Akzeptanzkriterien |
| [`spec/specification.md`](../spec/specification.md) | technische Details, Defaults |
| [`spec/architecture.md`](../spec/architecture.md) | Komponenten, Schichten, Constraints |
| [`docs/plan/adr/`](../docs/plan/adr/) | Architekturentscheidungen |
| [`docs/plan/planning/`](../docs/plan/planning/) | Slice-Pläne und Roadmap |
| [`AGENTS.md`](../AGENTS.md) | Hard Rules, Source Precedence, Workflow |
| [`conventions.md`](conventions.md) | repo-lokale Strukturregeln, Adaptions-Block (`MR-*`), Modus-Deklarationen |
| `.harness/skills/reviewer.md` | Reviewer-Skill: HIGH-Liste, Kategorien-Regeln, Negativbefund-Pflicht, Output-Schema (Modul 10) — nächste Rolle nach Schritt 8 des Minimal Agent Workflow, nicht Teil der Implementer-Eingabe |
| `.harness/baseline/<tag>/regelwerk/` (vendored; `README.md` = Index) | adoptiertes Betriebsregelwerk in Agenten-Kurzform — **präsente nachschlagbare Vertiefung**, pro Entscheidung abschnittsweise (siehe [`AGENTS.md`](../AGENTS.md) §1); derivativ, Stand/Tag siehe [`conventions.md`](conventions.md) §Baseline |
| `.harness/baseline/<tag>/templates/` (vendored, parallel) | Referenz-Form der Skelette, auf die das Regelwerk mit `../templates/…` als „Ziel-Form" verweist (netzlos, weil parallel zu `regelwerk/`); Vorlagen zum Kopieren-und-Ausfüllen |

## Sensors (Feedback-Gates)



| Target | Vertrag | Bindung |
|---|---|---|
| [`make docs-check`](sensors/docs-check.md) | Doku-Referenzen, Zeilenlänge (`SPEC-286`), gepinnte Werte (`SPEC-294`), Review-Zusagen (`SPEC-504`); Gate ist `make docs-check-host` | [ADR-0033](../docs/plan/adr/0033-zeilenlaenge-der-dokumente-als-gate.md), [ADR-0065](../docs/plan/adr/0065-pruefung-der-review-zusagen.md), [ADR-0025](../docs/plan/adr/0025-testinstanz-der-scim-integrations-e2e.md) |
| `make d-check-verify` | Version des abgelegten d-check ist die in `d-check.mk` gepinnte (`SPEC-487`) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen) |
| `make environment-check-repo` | Werkzeuge der Repo-Skripte vorhanden (`SPEC-487`; [Sensor](sensors/environment-check.md)) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen) |
| `make build-tools-verify` | Jedes Werkzeug aus `tool-pins.txt` und Gradle melden die gepinnte Version, ohne Netz (`SPEC-487`; [Sensor](sensors/environment-check.md)) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen) |
| `make test` | Netzlos je JDK. Modell, Audit-Felder/I-JSON, Suchwertkopien, Writer, JVM, Schema, Rechtezähler, Autorisierung, Abweisungen, Replay, Keycloak-PKI. [Stempel](../docs/developer/bauen-und-testen.md) | [ADR-0057](../docs/plan/adr/0057-laufzeitversionen-je-baustein.md), [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| `make compose-pin-check` | Jedes `image:` der versionierten Compose-Dateien trägt `@sha256:` mit 64 Hex-Zeichen ([Skript](../tools/repo/compose-pin-check.sh)) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make a-check-verify` | Das Image von a-check liegt lokal unter dem Digest aus `a-check.mk` | [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| [`make architecture-check`](sensors/architecture-check.md) | a-check allein, ohne Gradle: Importe, Textmuster, Worker-Bindung, Allowlists der Build-Dateien und Sollform der Modulliste; je Befund `pfad:zeile: regel` (`SPEC-076`, `SPEC-279`, `SPEC-081`) | [ADR-0069](../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md), [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0001](../docs/plan/adr/0001-hexagonale-kotlin-module.md), [LH-QA-04](../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-15](../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make architecture-fixtures`](sensors/architecture-check.md#beispiele) | Die Beispiele in einem a-check-Lauf über eine Kopie des Baums, Befundmenge gegen die erwartete; Schlüsselprobe mit `allow` Exit 2 (`SPEC-082`); passender Stempel wird übernommen (`SPEC-513`) | [ADR-0069](../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md), [ADR-0073](../docs/plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [LH-QA-15](../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make solid-check`](sensors/solid-check.md) | Inline-Suppression und Schwellen `SPEC-178` bis `SPEC-181` mit Detekt und Konsist; Ausnahmen nach `SPEC-080` in `tools/repo/solid/ausnahmen.txt`; Bericht JSON und JUnit XML | [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [LH-FA-20](../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make solid-fixtures`](sensors/solid-check.md#beispiele) | Beispiele von `solid-check` in einem Lauf, Befundmenge, Schlüsselzahl der Feldmenge (`SPEC-081`; ohne Zuordnung, Werte, Typen); ungültige Ausnahme, Konfiguration Exit 2 (`SPEC-080`); Stempel | [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [LH-FA-20](../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| `make port-signaturen-check` | Normalisierter Kotlin-Hauptquelltext beider Port-Module mit Selbstprobe und Diff, Exit 0/1/2 (`SPEC-532`) | [ADR-0091](../docs/plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) |
| `make port-signaturen-schreiben` | Schreibt den abgeleiteten Kotlin-Textstand (`SPEC-532`) | Schreibtarget außerhalb von `make gates` |
| `make contract-test` | JSON/XML 0–2; Port- und Modulvertragsfälle (auch portable COLUMN-Objektwerte und Installationstabellen), geschlossene Kataloge und Maven-Verbraucher | [ADR-0094](../docs/plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), [LH-FA-05](../spec/lastenheft.md#lh-fa-05--provisionierung), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0060](../docs/plan/adr/0060-kern-ports-und-transaktionsfuehrung.md), [ADR-0044](../docs/plan/adr/0044-vertrag-des-policy-ports.md), [LH-FA-02](../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [ADR-0092](../docs/plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md), [LH-FA-21](../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-38](../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-52](../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), [LH-FA-39](../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-43](../spec/lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-50](../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-FA-09](../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-03](../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-36](../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-QA-20](../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-07](../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-33](../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [Rückführungskontext](../docs/developer/bauen-und-testen.md#tests) |
| `make stempel-check` | Selbstprobe; `PASS` je Stempel einer Einheit des letzten `make test`; Testkit-Berichte regulär und nichtleer ([Skript](../tools/repo/stempel.sh)) | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [`make stempel-probe`](../tools/repo/stempel-probe.sh) | Gestellte Läufe für Übernahme, Stichprobe, Fehlabschluss, ausstehenden Entzug bei Ablagefehlern, Wiederholung und Herkunft; Berichts-Zweige seit slice-203; ohne Docker | [ADR-0094](../docs/plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| `make gates` | alle inneren Gates | — |

**Werkzeuge — genannt, weil der Lauf sie braucht, aber kein Gate:**

| Target | Tut was | Bindung |
|---|---|---|
| `make build-fetch` | Gradle-Distribution, Plugins und Bibliotheken holen, mit Prüfsummen, ohne Testlauf; braucht Netz | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make a-check-fetch` | Image von a-check unter dem gepinnten Digest holen; braucht Netz | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make build-checksums` | Prüfsummen in `gradle/verification-metadata.xml` nach geänderten Abhängigkeiten ergänzen; braucht Netz | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make durchstich` | PG/IAM-Schema und Bestandsmigration, RecordStore-Werte und -Sperren, TLS-Ablage/Tresor, [weitere Datenbankfälle](#postgresql-durchstich). [Skript](../tools/repo/durchstich.sh) | [LH-FA-02](../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-03](../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-04](../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-06](../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-36](../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-38](../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-QA-34](../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [LH-FA-33](../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) |
| `make stempel-treiber` | Merge-Treiber für `stempel/` einrichten, ein Konflikt behält die eigene Seite; läuft mit `make hooks-install` | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| `make durchstich-keycloak` | Rolle/Gruppe/Entzug/Konto/Kennzeichen/Antwortverlust/Wiederholung/Ausfall/Pflichtrolle/Mandant/Dienstkonto; Dateizugang und Modulschema ([Skript](../tools/repo/durchstich-keycloak.sh)); Docker | [LH-FA-05](../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [LH-FA-36](../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-QA-24](../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), [ADR-0037](../docs/plan/adr/0037-aufbau-der-referenzanwendung.md), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) |
| `make contract-test-probe` | Proben der Exit-Zweige mit Abschlussstatus, offenem Belegentzug, Herkunft, Berichten und Katalogen ([Skript](../tools/repo/contract-test-probe.sh)); ohne Netz und Docker | [LH-FA-21](../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| `make pre-push-probe` | Proben des pre-push-Hooks gegen temporäre git-Repos, mit echtem `git push`, ohne Netz und Docker ([Skript](../tools/repo/pre-push-probe.sh)) | [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| `make pre-push-traeger` | `.githooks/pre-push` liegt und ist ausführbar; läuft mit `make hooks-install` | [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| `make skalierungsmessung` | Neuberechnung je Replikatkonfiguration (SPEC-203 Nr. 2), Modulschema, Protokoll und `<Protokoll>.rechte.csv` mit Sperrversuchen. [Skript](../tools/repo/skalierungsmessung.sh), Docker. | [LH-QA-06](../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) |
| `make durchstich-ganzer-weg` | Anlegen, Regel, Prozessrolle mit Ledger, Schranke, Provisionierung, Entzug und Audit; PostgreSQL-Modulschema, Keycloak, Dateizugang ([Skript](../tools/repo/durchstich-keycloak.sh)); Docker | [LH-FA-05](../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-06](../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-24](../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), [ADR-0037](../docs/plan/adr/0037-aufbau-der-referenzanwendung.md), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) |

Für `:blf-model-tests` prüft `make architecture-check` die Sollform der Projekte und die exakten Build-Statements.
Die einzige Projektkante des internen Testprojekts ist `testImplementation(project(":blf-model"))`. Gradle
weist Dateien im Hauptquellsatz und Projektabhängigkeiten auf `:blf-model-tests` bei der Konfiguration ab.

**Aktueller Lauf-Status:** CI-Badge bzw. lokal `make help` / `make gates`.
**Rote Gates:** keine; ein rotes Gate bekäme einen Carveout, der in der Bindung-Spalte verlinkt ist (Modul 7).
**Nicht behauptet:** Die Tabelle führt nur Targets, die das Makefile kennt. `make test` übersetzt alle Artefakte und
fährt die vorhandenen Tests; die Fälle, die `SPEC-024` nennt, kommen mit ihrem Code. Das API-Kompatibilitäts-Gate legt
`spec/specification.md` in seinem Gate-Abschnitt fest; als Gate dieses Repos behauptet die Tabelle es nicht. Die
Suppression prüft `make solid-check`. `make architecture-check` prüft `HEX-06` nicht; seine weiteren Grenzen nennt die
[Sensor-Beschreibung](sensors/architecture-check.md#grenze--was-das-grün-nicht-abdeckt).
`make contract-test` fährt nichts. Er liest den Bericht der Fälle der Ports und der Modulverträge (`SPEC-388`
Nr. 1, `ISO-01` je Vertrag und `CVP-CT-01` für die Vorschau), die `blf-api` und `open-iam-api` deklarieren.
Der Bericht nennt `ruleId`, `portId`, `modul` und ggf. einen Teil-Vermerk. Die vorhandenen Fälle
laufen gegen Testdoubles (der Test-Task des Testkits fährt sie in
`make test`, `herkunft` nennt die Herkunft je Modul). `laufstatus` hält den aktuellen Testabschluss fest. Erst bei
Exit 0 des Testlaufs prüft der Leser je Driven Port und Modulvertrag Registrierung, Linie und Fälle, bevor er die
Modulberichte zusammenführt. Der Test-Task bindet die Vertragsbeispiele in einem Maven-Verbraucher mit den aktuellen
Prüfarbeitsartefakten. Ein übernommener Bericht gilt für den Eingang des Hashes.
Eingänge außerhalb des Hashes können bei einer Stichprobe in `make test` sichtbar werden.
`DeputyPort` prüft die Existenzaussage bei objektgebundenem Leserecht und die Abweisung beider Versionsränder.
Die Wiederholungsfälle der Pseudonymisierung prüfen `commandId`. `ObjectCommandPort` prüft Fehleraufrufe von
Provider und Tresor, die Wahl aus der Siegelzeile, das verbrauchte Seal-Budget nach Rückabwicklung, die erneute
Ausführung bei doppeltem Suchschlüssel und Replay mit vernichtetem MAC-Schlüssel der Aufzeichnung.
Die optionale Pseudonym-Fixture beobachtet auch, dass eine gesperrte Siegelzeile die Tresorsuche verhindert.
`PKP-CT-05` vergleicht die Aktivierung unter und an der Mindestlänge.
Die Audit-Fälle lesen getrennte Ketten für
Mandanten- und Installationsereignisse. `BackgroundWorkScenarios` beobachtet `ISSUER_REJECTION_SUMMARY` mit fälligen
Zählerzeilen der Installation. `BGW-SC-04` prüft ruhende Läufe und mit zusätzlicher Fixture den getrennt vorbereiteten
Schlüsselabgleich. Mit der Konfigurations-Fixture beobachtet `FLC-SC-04` die getrennten Fehler von Ablage und
Broker-Verbrauchern. `FLC-SC-08` prüft den Bericht bei einer Erklärung ohne Broker-Bindung.
`ALW-SC` prüft Startversionen, DER-Schlüssel, Installations-Scope und Fehlschreiber mit erfolgreicher Wiederholung.
`OBP-SC` prüft Listenvergleich, CSV und SuccessFactors-HTTPS, Entfernungskennungen für mehrere Ziele und Fehlschreiber.
`OBP-SC-11` prüft die neutrale Abweisung einer Bindung mit abweichender Mandantenkennung.
`BLR-SC` prüft den Vorrang für Initialisierung, Recht, Schemaversion, Existenz und Adressverwendung. Die Fälle
vergleichen Regelkennungen und Wirkungen in Paketfolge, unterscheiden die Form von Versionskennungen und
beobachten leere Entscheidungen bei der Validierung und leere Abweisungen bei Auswertung ohne Simulation.
`RuntimeTypeReadFixture` unterscheidet objektbezogenes Lesen und `ALL_OF_TYPE` bei Existenzaussagen.
`BLR-SC-07` prüft Pfad und Code zweier Schema-Befunde. `UVP-SC` prüft den Cursor aus UUID und Attributkennung,
die Sortierung lesbarer Einträge und getrennte Aktionen für Vorschau und Bestätigung. `UVP-SC-04` prüft die
Textform des Vorschau-Digests. Die produktive Anbindung in `wave-004-kern` beobachtet auch den Audit-Akteur,
Initialisierung, weitere Mandantenzustände und getrennte Policy-Leserechte am Objekt und am Attribut.
Die Hintergrundarbeit führt Fälle für `GOVERNANCE_DUE`, `ASSIGNMENT_DUE`, `ROLE_RECALCULATION` und
`ISSUER_REJECTION_SUMMARY`.
Von `TGT-CT` trägt der Bericht die Fälle, die der Port von `open-iam-api` heute trägt
(`TGT-CT-07`, `-08`, `-09`, `-10`, `-13` und `-15` stehen aus,
`-11`, `-12` und `-14` laufen als Teil-Fälle); die Szenarien von `BusinessLogicRuntime`, `AllowlistPort`,
`OperatorBindingPort` und `UndeterminedValuePort` tragen im Bericht je einen Teil-Vermerk mit dem, was sie nicht
prüfen (Regelsprache, Engine und Identitätsverwaltung). Bei `BusinessLogicRuntime` umfasst der Teil-Vermerk
unter anderem die Regelauswahl je Typ, die Gleichheitsauswahl nach einem pseudonymisierten Attribut und den
Mandantenclaim mit mehreren Werten. Die Use-Case-Szenarien von `open-iam-api` umfassen `RoleCatalogPort`,
`RoleAssignmentPort`,
`AccessOfferPort`, `AccessGrantPort`, `DeputyPort`, `SodExceptionPort`, `AccessReportPort`, `AccessRequestPort`,
`RecertificationPort`, `ProvisioningOrderPort`, `TargetMappingPort` und `TargetAdoptionPort`, mit Teil-Vermerken,
wo ein Szenario etwas nicht prüft, für die übrigen keine; bei den Ports von Zugriff und Rollen prüfen die Szenarien
weder
Audit, Ereignisse, Neuberechnungsaufträge und Zeitsteuerung, solange die Form des Aufbaus für einen Driving Adapter
nicht festliegt, noch Fälle, die einen Code verlangen, den `ErrorCode` nicht führt; bei `DeputyPort`,
`SodExceptionPort` und `AccessReportPort` fehlen Audit, Ereignisse, Zeitsteuerung, die Wirkung des Lebenszyklus, die
Zuteilung allein an die Systemrolle, die Berichtsfelder `identityAttributes`, `responsible`, `lastRecertification` und
`exceptions`, eine zweite Identität der Art `PERSON` derselben Person (Lesart offen) und Fälle mit einem Code, den
`ErrorCode` nicht führt (Träger `slice-201`); bei `AccessRequestPort` und `RecertificationPort` fehlen Audit,
Ereignisse, die Zeitsteuerung der Fristen, die Ausführung genehmigter Anfragen, Bestellkatalog, Anfragen auf Zugriffe,
Sammelanfragen, der Start einer Kampagne mit `autoRevoke`, die Entscheidung in Vertretung mit wirksamer Vertretung und
Fälle mit einem Code, den `ErrorCode` nicht führt (Träger offen, Plan von `slice-199` §3); bei Provisionierung und
Zielkonfiguration belegen die Fälle den Prüfvorrang, Rechte je Quelltyp und Objekt, Versionsschritte, die Reihenfolge
bei Wiederaufnahme und die Menge der Kontofreigaben. Der Bericht weist produktives Audit, Ereignisse,
Fehleinträge der Neuableitung, Systemkontext und noch nicht verfügbare Codes als Teil-Vermerke aus. Die optionale
Lesesicht prüft den vollständigen Bestätigenden, Zielbindung, Paarversion, Kennungen und die Grundfelder des Kontos.
Bei der Bestandsaufnahme belegen die `INV-SC`-Fälle Laufanfrage, angezeigten Bericht, Vorschau und Bestätigung der
Zuordnung sowie Anlegen, Aufheben und Lesen der Ausnehmungen. Der Bericht hält die fehlenden produktiven Nachweise,
zusätzlichen Zustandsvarianten und die Codes der späteren Umsetzung als Teil-Vermerke. Datenbankfälle haben eigene
Lieferträger.
`make gates` fährt keinen Durchstich und keinen Test mit Testumgebung; die drei Durchstich-Targets laufen an der
Closure eines Slice mit Code und jeder Welle, gehalten von Verifikation bzw. Ablauf, nicht von einem Gate. Docker
braucht `make gates` allein für a-check (`docker run --network none`), dazu weder Netz noch Testumgebung. Dass eine
Änderung erst nach grünem `make gates` in den Hauptzweig kommt
([LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)), halten der
Stop-Hook am Ende eines Agentenlaufs, nach `make hooks-install` der Hook `.githooks/pre-push` und die Definition of
Done jedes Slice. Der Hook ist ein Stolperdraht: Er weist einen Push auf `main` ab, dessen Stand nicht HEAD ist,
dessen Arbeitsbaum nicht sauber ist, bei dem sich seit der Basis ein Dateimodus, ein Symlink oder ein Gitlink geändert
hat oder dessen Inhalt der Nachweis des letzten grünen Laufs nicht deckt. Auf dem ersten Weg prüft er den Modus nur,
wenn der Commit aus `gates-passed.head` im Repo liegt; sonst entscheidet der Hash allein (ein `chmod +x` bei
gelöschtem `gates-passed.head` geht durch). Deckt der Nachweis ihn nicht oder liegt
keiner vor (ein Worktree ohne eigenen Gate-Lauf), geht der Push durch, wenn seit dem Stand von `main` auf dem Remote,
ersatzweise seit dem gestempelten HEAD, allein Markdown-Dateien unter `docs/` und `spec/` und Markdown-Dateien der
Wurzel geändert sind und `make docs-check-host` grün ist; jede andere Datei dort, etwa eine Compose-Datei unter
`docs/`, liest ein Gate aus `make gates`. Code aus einem Worktree ohne eigenen Gate-Lauf bleibt abgewiesen. `git push
--no-verify` umgeht den Hook, ein Klon ohne `make hooks-install` trägt ihn nicht, ein Hook ohne Ausführbit im
Arbeitsbaum läuft nicht (git meldet nur einen Hinweis), ein Commit oder Merge auf dem lokalen `main` bleibt möglich,
und er prüft Inhalt, Modus und HEAD, nicht, welche Gates liefen; wer die Nachweis-Dateien unter `.harness/state/`
schreibt, kommt durch. Seine Fälle fährt `make pre-push-probe`, kein Gate.

**Grenze nach der Archivierung:** `make doc-trace` führt archivierte Slices nicht in der Spalte „Slices“.

**Targets der Werkzeug-Fragmente:** [`mk/ai-harness-init.md`](mk/ai-harness-init.md) — der Teil dieses Index, den
`ai-harness-init` bei jedem Lauf neu schreibt; was das Repo über eines dieser Targets entscheidet, steht in dieser
Zeile.

### PostgreSQL-Durchstich
Die Datenbankfälle für `make durchstich` prüfen Adapter-CHECKs, Record-Verletzungen, Sperren unbelegter
Schlüssel über Transaktionsscopes der Installation, Mandantensperren und -fristen, Ledger, Rechtezähler,
Audit-Feldgruppen in Kette und Archiv, Aussteller, Outbox, Neuberechnung und Prozess-CAS. Die Betreiberübernahme
prüft installationsweite Claims, unbekannte Mandanten über Restore hinweg, Audit-Rollback, den Rechtezähler und die
lokale Reihenfolge der Freigabe. Die aktive Bindungsabfrage prüft die Entwertung durch Restore in einem anderen
Replikat. Der Keycloak-Zugang prüft eine individuelle Datei-Referenz und unterscheidet fehlende lokale Übernahme,
leeren Erststand, unzulässige Zielkonfiguration und fremden Zielmandanten vor der Secret-Auflösung.

### Sensor-Belege

- Der
  [Rollenfall](../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/KeycloakDurchstichTest.kt)
  in `make durchstich-keycloak` prüft die tatsächlichen Rollen des Service-Accounts · seit slice-058.
- Die BLF-Testeinheiten führen die
  [Engine-Fälle](../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/EngineContractsTest.kt)
  und die Sollmenge der gezielt
  [eingespielten Verletzungen](../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/EngineContractViolationTest.kt)
  · seit slice-139.

## Traceability rules

- Commits **müssen** mindestens eine `LH-*`-, `ADR-*`-, `MR-*`- oder `slice-*`-Kennung nennen und **dürfen**
  keine Struktur-ID (`SPEC-*`, `ARC-*`) nennen; der `commit-msg`-Hook (`.githooks/commit-msg`) prüft beides nach
  `make hooks-install`, ausgenommen die Betreffzeilen, die git für Merge und Revert bildet.
- Neue oder geänderte Anforderungen brauchen einen Beleg: Test, Gate, Demo oder ADR.
- Neue ADRs müssen im ADR-Index ergänzt werden.
- Änderungen an Planning-Dokumenten müssen die Lifecycle-Regeln beachten (open → next → in-progress → done; reine `git
  mv`-Commits siehe AGENTS.md §3.3).

## Safety and scope boundaries



- Die drei Spec-Straten referenzieren nur aufwärts: das Lastenheft nur `LH-*`, Spezifikation und Sicht nie ADR, Slice,
  Welle oder Commit-Hash (AGENTS.md §3.4).
- Das Lastenheft ist Draft: Änderungen daran sind erlaubt, aber eine eigene, reviewte Änderung — nicht Nebenprodukt
  eines Slice.
- `.harness/baseline/` ist vendored und wird nicht von Hand geändert; `make baseline-verify` hält es gegen `SHA256SUMS`.
- `harness/mk/` und `harness/mk/ai-harness-init.md` schreibt das Werkzeug neu; eigene Targets gehören nach `repo.mk`.
- Die Gates laufen am Rechner und ohne Netz; er braucht die Werkzeuge der Inventare, das mit `make dcheck-fetch`
  abgelegte d-check, alle Werkzeuge aus `tools/repo/tool-pins.txt` und das mit `make build-fetch` Geholte.
  `.viper.sh` legt alles an. `make docs-check` kommt ohne die Build-Werkzeuge aus.
  Testumgebungen laufen mit Docker Compose. Keine Zugangsdaten, Schlüssel oder Tokens im Repo.

## Minimal agent workflow

1. Diese Datei lesen.
2. Relevante kanonische Quelle lesen.
3. Betroffene IDs identifizieren.
4. Kleinste Änderung planen.
5. Engsten nützlichen Sensor laufen lassen.
6. Repo-weiten Gate-Lauf vor Handoff (`make gates`).
7. Doku/Indizes aktualisieren, falls ein öffentlicher Vertrag berührt.
8. Ausgeführte Sensors und verbleibende Risiken berichten.

Dieser Workflow deckt ausschließlich die Implementer-Rolle ab. Schritt 8
ist der Rollenwechsel, kein Abschluss: Bericht → Handoff an Reviewer
(`.harness/skills/reviewer.md`, siehe §Guides) → Verifier. Kein
Self-Review — anderer Kontext findet andere Findings, derselbe Kontext
dieselben blinden Flecken (Baseline-Regelwerk `modul-08-agentenrollen.md`).

## Leseordnung

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-harness-dateien.md`
§harness/README.md als Einstiegspunkt — die Menschen-Hälfte des Einstiegs:
drei bis fünf **geordnete** Zeiger, was ein neuer Mensch zuerst liest und was
bei Bedarf; eine Leseordnung, die alles nennt, ist keine.

1. [`AGENTS.md`](../AGENTS.md) §3 Harte Regeln
2. [`spec/lastenheft.md`](../spec/lastenheft.md) — was zugesagt ist
3. [`spec/specification.md`](../spec/specification.md) — wie genau (`SPEC-*`)
4. [`spec/architecture.md`](../spec/architecture.md) — Komponenten und Sequenzen (`ARC-*`)
5. bei Bedarf [`conventions.md`](conventions.md)
