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
| [`make docs-check`](sensors/docs-check.md) | Referenzen außerhalb der Laufablagen, Zeilenlänge (`SPEC-286`), gepinnte Werte (`SPEC-294`), Review-Zusagen (`SPEC-504`); Gate `make docs-check-host`, lokal gestempelt, davor Ausnahmen (`SPEC-080`) | [ADR-0033](../docs/plan/adr/0033-zeilenlaenge-der-dokumente-als-gate.md), [ADR-0065](../docs/plan/adr/0065-pruefung-der-review-zusagen.md), [ADR-0025](../docs/plan/adr/0025-testinstanz-der-scim-integrations-e2e.md), [ADR-0211](../docs/plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md), [ADR-0221](../docs/plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) |
| `make d-check-verify` | Version des abgelegten d-check ist die in `d-check.mk` gepinnte (`SPEC-487`) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen) |
| `make environment-check-repo` | Werkzeuge der Repo-Skripte vorhanden (`SPEC-487`; [Sensor](sensors/environment-check.md)) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen) |
| `make build-tools-verify` | Werkzeuge aus `tool-pins.txt` inkl. JDK-`javac`/`javap` und Gradle melden die gepinnte Version, ohne Netz, lokal gestempelt (`SPEC-487`; [Sensor](sensors/environment-check.md)) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen), [ADR-0211](../docs/plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) |
| [`make test` (Abweisung jeder ändernden Operation der Driving Ports aus einer Activity an Kern und Double, Einordnung der Ports und ihrer Umsetzungen, Leserechtsfolge vor dem Ändern, Attributfragen und Sperrfolge der lesenden Aufrufe, Standardtext von `OBJECT_REFERENCED` im Double, Bestätigungsfehler im Ausstelleraufruf, Startfehler bei fehlenden Verzeichnisschlüsseln, Modulschutz in der Arbeitstransaktion A1 bis A3, Bindung samt Schutz beim Altwechsel, Sperre vor Commit und nach Verlust, Start- und Archivfaden, Prozessports, Bereitschaft der Ausstellerprüfung, Betreiberübergabe und direkte Übernahme, Systemkatalog und Namensprüfung vor Prozess-Upgrade, Rücknahme nach Lesefehler und Austragemeldung nach Commit K1 bis K3 und K10, Ergebnisabgleich der Embedded-Testgruppen mit Methoden- und Instanzprüfung, geteilte Mandantenkette, Audit-Kette mit bisheriger und ausgelassener Prozessauswahl, Urheberbestätigung bei unbestimmtem Wert, eigene Ausnahme des Adapters, Transaktionsausfall und Ausnahme am falschen Aufruf bei der Bestätigung, unbekannte Herkunft vor und nach dem Rollenwechsel, gespeicherte Zeitpunkte, Urhebermengen je Kandidatenversion, Rollenwahl mit beiden Operandenfolgen am Rückpfad und berechnetem Eintrag, lokale Simulation einer Rollenzuweisung, Prüfung von Mandantenkennung und Zustand vor der Sperrwahl bei Objekt- und Relationsbefehlen an gebundenen Speicherports, Wiederholung, Zählerrollback, zweite Prüfung samt Antwortkennung vor dem Versionsvergleich und Mandantenprüfung bei Personen- und Organisationsanlage, Prüfung und Simulation am Laufzeitport mit geprüften Speicherports, Altwertrechten, Eingabegröße ohne Nebenfelder, Rechten an verschiedenen Pfadzielen vor Byte-, Schritt- und Tiefengrenze, Dezimalgrenze, ruhender Beziehung, verborgenen Relationszielen, UUID-Form, Enumeration und Vergleich trotz Typbefunds, Fortsetzung nach einem Fehler auf N und O, fremdes Ziel nach Änderung von Hand, offene ausgelassene Regelposition auch bei Auswertungsfehlern und Urheber am gescheiterten Weg, Weicheneingaben bei Erfolg und Fehler, Vorschaugrenze bei Eigenschreibungen, Versuch bei abgewiesenem Entzug, Grenzen bei Relationsänderung und fehlender Ereignisversion, Wegwechsel, Auslassen, Fehlerzählung, bisherige Beziehung und gespeicherte Kennzeichen, Archivabschaltung und Kettenbindung, Audit der Vorteileprüfung bei Lesefehlern einschließlich IOException und bei Neuberechnung, E2E-042, Restore, Ereignistabelle, Ausstellerfenster, Mandantentrennung bei Kommandoaufzeichnung und Schlüsselnachweis, Wiedergabe für Prozess und Quellenlauf, Cursor aus fremden Zeilen, doppelte eigene Auditkennungen und erlaubte gleiche Kennungen über die Seitengrenze, fremde Zeilen bei Standwahl, Ereignisschritt, Rückführung und Tresorumstellung, Verknüpfung, Broker/Ziel/Quelle/Export, Teilvermerk, Vormerkungsende, Digest, Tresorumstellung mit Abbruch und Reparatur, Historie, Schutzlage, Angebote, Rückführung, Aufrufzähler, Replay, Laufport an Double und Kern, Pseudonyme in Validierung und Ereignisgrundlage, Frist für `keys` im Regelvergleich, fremdes Schreibziel, Portformen und -texte, Voreinstellungen, Sperre nach Konflikt, AD-Konto, letzter und weiterer Versuch, REQUEST_ACTION mit Grenzen je Sicht, Vergleich auf O mit Schlüsselwechsel und Entscheidung im Audit, Entzug bei unbestimmtem Attribut, Entzug und Schreibverbot im Zweifel bei offener Rollenkennung, offenen Regelresultaten, Zusammenläufen und mehreren Eingaben mit neuesten Trägern, Kantenmengen, Auswahl auf getrennten und zusammenlaufenden Wegen und Vorrang bei gleichen Sprungzielen, Regelresultate in Befehlsfeldern mit Urhebern, Belegen und Prüfung der Feldzuordnung, Fehlerpriorität und Abbruch im Mandantenlauf, Einzelübernahme und Abschluss nach abgelaufener Lease, Folgeaufruf nach dem Abschalten, Rest hinter voller Gruppe bei belegtem Platz, Zählung je Lease, Verzweigung und Fehler der Aufschubmeldung, Fadenwechsel und Stopp je Arbeit, parallele Fehler beim Warten, Platzfrist ab Prüfungsbeginn, Sperre nach Rollback, Rückruf und Sperre im Replikat an jeder Worker-Fabrik)](sensors/test.md) | Katalog/Policy/Engine/Regeln/Prozessstart/-rücknahme/Rechte/Module/Audit/IAM/Sperrfolge/Prozessdiff/Löschgruppen/Sicht/resume/Quellschutz/Archiv/Vermerke/Outbox/Manifest/Skala/Mandantenausfall/Backoff | [ADR-0140](../docs/plan/adr/0140-speichergebundene-kompositionsproben.md), [ADR-0099](../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0057](../docs/plan/adr/0057-laufzeitversionen-je-baustein.md), [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0210](../docs/plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) |
| `make compose-pin-check` | Jedes `image:` der versionierten Compose-Dateien trägt `@sha256:` mit 64 Hex-Zeichen ([Skript](../tools/repo/compose-pin-check.sh)) | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make a-check-verify` | Image von a-check liegt unter dem Digest aus `a-check.mk` und meldet die dort gepinnte Version, ohne Netz (`SPEC-487`; [Sensor](sensors/environment-check.md)) | [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [MR-003](conventions.md#aktive-adaptionen) |
| [`make architecture-check` (inkl. Ereignistabelle)](sensors/architecture-check.md) | a-check prüft Importe, Namen, Schicht je Quelldatei, Textmuster und Build-Form samt Referenz-Testressourcen und JDK-Quellbindung. Befund `pfad:zeile: regel` (`SPEC-076`, `SPEC-279`, `SPEC-081`) | [ADR-0074](../docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md), [ADR-0140](../docs/plan/adr/0140-speichergebundene-kompositionsproben.md), [ADR-0069](../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md), [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0001](../docs/plan/adr/0001-hexagonale-kotlin-module.md), [LH-QA-04](../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-15](../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make architecture-fixtures` (Referenz-Build mit Ereignistabelle)](sensors/architecture-check.md#beispiele) | Vergleich der Befundmultimenge samt Referenz-Build-Form, grüne Gegenproben zu Ports und Importliste. Schlüsselprobe nach `SPEC-080` Exit 2 je Prüfung (`SPEC-082`); Stempel (`SPEC-513`) | [ADR-0074](../docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md), [ADR-0140](../docs/plan/adr/0140-speichergebundene-kompositionsproben.md), [ADR-0069](../docs/plan/adr/0069-a-check-allein-als-architektur-pruefer.md), [ADR-0073](../docs/plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [LH-QA-15](../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make solid-check`](sensors/solid-check.md) | Inline-Suppression, Wanduhr in Testquellen (`SOLID-ZEIT-01`), Schwellen `SPEC-178` bis `SPEC-181`; Ausnahmen mit offenem Slice (`SPEC-080`); Bericht JSON und JUnit XML | [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0106](../docs/plan/adr/0106-steuerbare-uhr-im-testkit.md), [ADR-0221](../docs/plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md), [LH-FA-20](../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make solid-fixtures`](sensors/solid-check.md#beispiele) | `ARCH-NEG-32`, Befundmenge und Berichtsfelder (`SPEC-081`); Exit 2 bei ungültigen Eingängen, auch ohne offenen Slice; Grenzprobe mit eigenem Gradle-Cache und langen Pfaden. Gestempelt. | [ADR-0014](../docs/plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0106](../docs/plan/adr/0106-steuerbare-uhr-im-testkit.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0221](../docs/plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md), [LH-FA-20](../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make process-proof-check` (Eingang des Prozessschritts mit Bereitschaft und Activity-Sperre, Modulbindung, Mandantenregistry am Objektport und Betreiberbereitschaft im Konstruktor, Bereitschaft bei Katalogaktivierung, Ausschluss vor Prozess-DDL, Regelschritt, Standwahl, Vorschaugrenze bei Eigenschreibungen und Prüfung des gespeicherten Wegs, getrennte Fehlerzählung und Auswahl nach einer Abweisung, Konstruktor mit Archivangaben und Laufzeitport, Paketleser, REQUEST_ACTION, Befehlskontext und Regelresultate, Auswahl und Buchung der Übernahmegruppe und Prüfung nach der letzten Lease)](sensors/process-proof-check.md) | JVM/Java, `REJECT`, offene Positionen, Entzug, Befehlseingaben, Gleichheit auf O, Listen ohne Treffer, Neutralfälle je JDK, Erasure, Zuweisungs- und Wächterbindung, Startprüfungen, Ressourcenarten. | [ADR-0237](../docs/plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md), [ADR-0164](../docs/plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), [ADR-0145](../docs/plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), [LH-FA-04](../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [ADR-0149](../docs/plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), [LH-FA-03](../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-50](../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| `make port-signaturen-check` | Normalisierter Kotlin-Hauptquelltext beider Port-Module mit Selbstprobe und Diff, Exit 0/1/2 (`SPEC-532`) | [ADR-0091](../docs/plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) |
| `make port-signaturen-schreiben` | Schreibt den abgeleiteten Kotlin-Textstand (`SPEC-532`) | Schreibtarget außerhalb von `make gates` |
| [`make contract-test` (Leserecht an Objekt, Attribut und Relationsziel vor dem Ändern, `OCP-SC-07` ohne Kennungen der Referenzierer, Audit-Kette mit bisheriger und ausgelassener Prozessauswahl, Urheberbestätigung bei unbestimmtem Wert, Sperre, Zuordnung der Abweisung zum Aufruf, Programmfehler nach Konflikt, Ausfall der Transaktion, Bestätigende je Träger und Versionsgrenze, unzulässige Regelwahl, Entscheidungsverweis der Abschaltung, Stände von Vorschau und Wächter, Lauffortschritt an Double und Kern, Sammelarbeit, Adapterfehler, Rückführung an Double und Kern mit Rechtewechsel, Export, Schutzlage, Ziel-/Brokerprobe, Teilvermerk und PRS-CT-01)](sensors/contract-test.md) | Pseudonymisierung, Mandantenausfall, Fremdaudit, Anlage/Kanten, Archiv, Angebote, Versionsherkunft, Zähler, PK-Bereich, Manifest, Modulbindung, Lesung, Wertformen, Betreiber, Policy, Vorschauzeit. | [ADR-0094](../docs/plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), [LH-FA-05](../spec/lastenheft.md#lh-fa-05--provisionierung), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0060](../docs/plan/adr/0060-kern-ports-und-transaktionsfuehrung.md), [ADR-0044](../docs/plan/adr/0044-vertrag-des-policy-ports.md), [LH-FA-02](../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [ADR-0092](../docs/plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md), [LH-FA-21](../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-38](../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-52](../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), [LH-FA-39](../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-43](../spec/lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-50](../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-FA-09](../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-03](../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-36](../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-QA-20](../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-07](../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-33](../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [Rückführungskontext](../docs/developer/bauen-und-testen.md#tests) |
| [`make coverage-check`](sensors/coverage-check.md) | Zeilen aus `make test` je Modul gegen Untergrenzen, ausgenommene JDBC-Klassen separat, Abstand zum Ziel je Modul (`SPEC-538`). Exit 0/1/2, JSON und JUnit XML (`SPEC-537`, `SPEC-539`). | [ADR-0099](../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0101](../docs/plan/adr/0101-abdeckungsziel-allein-an-make-test.md), [ADR-0116](../docs/plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md), [ADR-0160](../docs/plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) |
| [`make coverage-fixtures`](sensors/coverage-check.md#beispiele) | Beispiele von `coverage-check` für Untergrenzen, Ziele, Herkunft, Messdateien und JDBC-Klassenausnahmen (`SPEC-537`). Stempel (`SPEC-513`). | [ADR-0099](../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0101](../docs/plan/adr/0101-abdeckungsziel-allein-an-make-test.md) |
| [`make umzugsbilanz`](sensors/umzugsbilanz.md) | Ein Testfall, der gegenüber der Basis (Vorfahr mit `main`, auf `main` `HEAD^1`) wegfällt oder umzieht, steht in „Fall → Ziel“ eines Plans im Diff mit Ziel und Rest (`SPEC-544`) | [ADR-0109](../docs/plan/adr/0109-umzugsbilanz-als-gate.md) |
| [`make umzugsbilanz-fixtures`](sensors/umzugsbilanz.md#beispiele) | Beispiele als gestellte git-Repositorys: Exit und genaue Befundmenge je Beispiel, jeder Grund mit rotem Beispiel (`SPEC-544`); Stempel (`SPEC-513`) | [ADR-0109](../docs/plan/adr/0109-umzugsbilanz-als-gate.md), [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [`make spec-abdeckung-selbsttest`](sensors/spec-abdeckung.md#beispiele) | Tag-Stellen, Vertragskennungen, fehlende Adapterläufe, Matrixziele und Integration an Testbäumen. Bytegleiche Ausgaben und rote Mutationen (`SPEC-545`). Einzelaufruf ohne Gradle. | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0111](../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [ADR-0113](../docs/plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md), [ADR-0114](../docs/plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md), [ADR-0115](../docs/plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) |
| [`make e2e-report-selbsttest`](sensors/e2e-report.md#beispiele) | Abgleich der Laufliste in jedem Lauf. Danach Gegenproben von `make e2e-report` an gestellten Läufen, Laufnachweis, jede Mutation rot (`SPEC-283` Nr. 4). Stempel (`SPEC-513`). | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), [LH-QA-21](../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [`make stempel-check`](sensors/stempel-check.md) | Selbstprobe; je Stempel eine Einheit des letzten `make test` mit `PASS`; Testkit-Berichte regulär und nichtleer; Messdateien mit der Prüfsumme ihres Stempels (`SPEC-513`) | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0160](../docs/plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) |
| [`make stempel-probe`](../tools/repo/stempel-probe.sh) | Kernprobe von `stempel.sh` je Lauf. Danach Fälle zu Bericht, Messung, Satz, [Integration](sensors/integration-test.md#beispiele), lokalem Stempel, Ausnahmen. Drei Stempel (`SPEC-513`). Ohne Docker. | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0210](../docs/plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md), [ADR-0094](../docs/plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), [ADR-0099](../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0160](../docs/plan/adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md), [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung), [ADR-0211](../docs/plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md), [ADR-0221](../docs/plan/adr/0221-ausnahme-nennt-den-aufloesenden-slice.md) |
| `make gates` | alle inneren Gates | — |

**Werkzeuge — genannt, weil der Lauf sie braucht, aber kein Gate:**

| Target | Tut was | Bindung |
|---|---|---|
| `make build-fetch` | Gradle-Distribution, Plugins und Bibliotheken holen, mit Prüfsummen, ohne Testlauf; braucht Netz | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make a-check-fetch` | Image von a-check unter dem gepinnten Digest holen; braucht Netz | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `make build-checksums` | Prüfsummen in `gradle/verification-metadata.xml` nach geänderten Abhängigkeiten ergänzen; braucht Netz | [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| [`make e2e-embedded` (Attributfragen, Leserecht vor dem Ändern und Lesestand je Aufruf bei eigener Policy und Modell, Ausschluss vor DDL, Bindung nach doppeltem Start, Bindungsverlust bei Objekt, Worker, Audit und gespeicherten Empfängern von Katalog und Neuberechnung, Sperre der Altwechsel bei vorangestelltem Fremdschema und Übernahme der Formtabellen nach Stilllegung, Modulaustragung mit zwei Instanzen und Zeilenvergleich, Neubindung und Löschprotokoll, Laufzeitvertrag, vollständige Testauswahl und Abgleich der isolierten Gruppen und Prüfung der Buchung, Dienstmessungen und kopierten Berichte, Verbindungssperre vor READY, Simulation mit Altwertschutz, Zustandsbild bei unzulässiger Korrelation, HIDE und DENY an Regelpfaden mit und ohne Simulation, Archivabschaltung und Wiederanschluss, Regel der Vorschau im Audit, Aussteller und Uhrversatz, Beziehungsentzug bei Zugriffsende, Signale vor der Puffergrenze beim Schlüsselwechsel, Formsuche beim stabilen Wechsel, Tresorumstellung mit Gruppenfortschritt, Wiederaufnahme und Suche nach Vernichtung, Rückführung mit Klartext- und Tokensuche, Vormerkungsende, Audit-ID, Pfad, Formsuche, Datum, Schutzlage, Verknüpfung, Quellsperre, Angebote, Validierung mit Pseudonymen, Regelvergleich bei Wechsel, Ausfall und konkurrierender Tokenvergabe mit Signalprüfung, Fortsetzung nach Kollision, Versetzung mit hinzugekommener Identität und Auditfolge, Rollenzuweisung und Entzug nach Neustart, Prozessentscheidung im Audit, Rollenentzug nach Tokenvergleich und nach Löschung des Pfadziels mit Änderung durch U, STOP, AD-Konto, Anlagebeleg und Rollenzuweisung nach Regelresultat mit Prüfung des eigenen Vorteils, Mandantenkontext und Mandantengrenze an den Objektports mit Mitschnitt der Anweisungen, Leserechte der Rollenmatrix)](sensors/durchstich.md) | E2E-042/SEC-05/Audit/Migration/Kopie/Aktivierung/Wertschutz/Modell/Sperren/Tresor/Broker/Restore/Start/Module/Ledger/Austritt/Kandidatensuche/Formlöschung/Listen/Freigaben/Regeln/Prozessstart/-vorteil | [LH-FA-02](../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-03](../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-04](../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-07](../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [LH-FA-06](../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-36](../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-38](../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-50](../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-08](../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-QA-34](../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [LH-FA-33](../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-14](../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) |
| `make keycloak-e2e-embedded` | PostgreSQL und Keycloak, Sperre vor DDL, Provisionierung/Modulwechsel, Entzug/Ausfall/Mandant, Legacy-Konto-Nachführung; ganzer Weg bis Audit ([Skript](../tools/repo/durchstich-keycloak.sh)); Docker | [LH-FA-05](../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-06](../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-25](../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [LH-FA-36](../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-QA-24](../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), [ADR-0037](../docs/plan/adr/0037-aufbau-der-referenzanwendung.md), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) |
| [`make audit-chain-verify`](../docs/referenzanwendung/audit-pruefung.md) | Prüft PostgreSQL-Auditketten im schreibfreien Lesebild und weist Befunde je Geltungsraum aus. | [LH-FA-06](../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) |
| `make registry-text-upgrade-plan` | Bindet die Generator-DDL an die Schemaartefakte und Prüfkataloge. | [Registry-Text-Upgrade](../docs/referenzanwendung/registry-text-upgrade.md) |
| `make registry-text-upgrade` | Installiert das gebundene Registry-Upgrade in einer PostgreSQL-Transaktion. | [Registry-Text-Upgrade](../docs/referenzanwendung/registry-text-upgrade.md) |
| `make module-origin-upgrade` | Richtet den Nachweis der Modultabellen aus getrennten Unterlagen des Ausgangsstands und der Migration in einer Transaktion ein. | [Nachweis der Modultabellen](../docs/referenzanwendung/registry-text-upgrade.md#nachweis-der-modultabellen) |
| `make module-origin-migrate` | Installiert das DDL eines Schemapaars und schreibt einen bestehenden Nachweis der Modultabellen in derselben Transaktion fort. | [Nachweis der Modultabellen](../docs/referenzanwendung/registry-text-upgrade.md#nachweis-der-modultabellen) |
| `make replay-catalog-upgrade` | Ältere Sicherung mit unabhängigem Installationsinventar und passender Migration übernehmen. | [Bestandskatalog](../docs/referenzanwendung/registry-text-upgrade.md#bestandskatalog-der-installierten-tabellen) |
| `make recalculation-stand-upgrade` | Prüft offene Aufträge und Aktivierungsgruppen und installiert die aus neutralen Daten erzeugte Berechnungsstand-Tabelle. | [Versionswechsel](../docs/referenzanwendung/registry-text-upgrade.md#versionswechsel-mit-berechnungsständen) |
| `make recalculation-block-upgrade` | Installiert die aus neutralen Daten erzeugte Spalte der beitragenden Aufträge an den Vermerken; wiederholbar. | [Vermerke](../docs/referenzanwendung/registry-text-upgrade.md#vermerke-mit-beitragenden-aufträgen) |
| `make value-form-upgrade` | Prüft den angehaltenen Bestand, legt die fehlenden Formtabellen der Werte aus der Schemadatei der Anwendung an und füllt sie in einer Transaktion. | [Formtabellen der Werte](../docs/referenzanwendung/registry-text-upgrade.md#formtabellen-der-werte-füllen) |
| `make process-activation-upgrade` | Prüft den angehaltenen Entwicklungsaltbestand und installiert beide neutral abgeleiteten Prozessaktivierungstabellen atomar. | [Prozessaktivierung](../docs/referenzanwendung/registry-text-upgrade.md#prozessaktivierung-im-entwicklungsaltbestand) |
| `make stand-cause-confirmation-upgrade` | Ergänzt bei vorhandenen Urheberträgern beide Angaben zur Bestätigung in einer Transaktion. | [Bestätigungsfelder](../docs/referenzanwendung/registry-text-upgrade.md#bestätigungsfelder-vorhandener-urheberträger) |
| `make stand-cause-upgrade-plan` | Erzeugt die neutrale Ergänzung und bindet Kataloge, Snapshot und Revision des Einrichtungsplans. | [Urheberträger](../docs/referenzanwendung/registry-text-upgrade.md#einrichtung-der-urheberträger-im-entwicklungsaltbestand) |
| `make stand-cause-upgrade` | Richtet die Urheberträger mit Audit und gebundenem Abschluss in einer Installationstransaktion ein. | [Urheberträger](../docs/referenzanwendung/registry-text-upgrade.md#einrichtung-der-urheberträger-im-entwicklungsaltbestand) |
| `make object-version-provenance-upgrade-plan` | Erzeugt die neutrale Historienergänzung und bindet Ausgangs- und Zielkatalog. | [Versionsherkunft-Upgrade](../docs/referenzanwendung/registry-text-upgrade.md#upgrade-der-versionsherkunft) |
| `make object-version-provenance-upgrade` | Prüft die vollständige Historienmenge unter Sperre und installiert die gebundene Ergänzung in einer PostgreSQL-Transaktion. | [Versionsherkunft-Upgrade](../docs/referenzanwendung/registry-text-upgrade.md#upgrade-der-versionsherkunft) |
| [`make integration-test` (Bestandsfälle zu verdeckten und sichtbaren Tabellen ohne Zuordnung, Verzeichnisschlüssel bei Übernahme, fehlende Pflichtquellen beim Lesen, Eintragen und Austragen, Verzeichnislesung, temporäre Systemkataloge, Namensprüfung nach Form-DDL, verdeckte Installations- und Modultabellen, Ressource und frühere Historie desselben Artefakts, Sperre vor der ersten Formkataloglesung, Rechte-Lesesicht bei Policy und Tresor, Ausschluss vor dem DDL bei Übernahme, Modul- und Katalogwechsel, beide Leerheitsnachweise, Audit-Kette mit bisheriger und ausgelassener Prozessauswahl, Bestätigung unbekannter Urheber bei unbestimmtem Wert, Abweisung am geprüften Aufruf und Transaktionsausfall bei der Bestätigung, gespeicherte Zeitpunkte und Schemawechsel, Prozesskennzeichen, konkurrierende Belegung und Audit eines ausgelassenen Prozessbefehls, Nachrüstung des Abschaltzustands, Versuch nach Sperre, Tresorlauf, Ausstellerfenster, Keycloak-Probe und Audit bei fremder Kennung oder fehlendem Mandanten)](sensors/integration-test.md) | Audit (Position ≤ 0), Integration und Generator mit Archivzeitresten, SQL-NULL, Schutzlage, dauerhaften Positionsmengen, Manifestvertrag und Formlöschung in PostgreSQL. Docker (`SPEC-542`) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), [ADR-0213](../docs/plan/adr/0213-keine-stichprobe-bei-make-integration-test.md), [LH-QA-20](../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) |
| `make integration-test-blf-archive-postgresql` | Generator- und Integrationseinheit des Archivs mit Mandantenbindung der Bestandsabfrage und Zeitresten; Docker (`SPEC-542`) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) |
| `make integration-test-open-iam-connector-keycloak` | Keycloak-Connector mit Vertragsfällen und Testinstanzprobe, Rechtegrenze, Fehlerantworten, Realm `master`, kodierter Name, nicht geführter längster Name, Selbsttest; Docker (`SPEC-542`) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), [LH-FA-25](../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) |
| `make integration-ddl-schreiben-blf-archive-postgresql` | Neutrales Schema und DDL der Integration des Archivs neu schreiben; Docker (`SPEC-542`) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) |
| [`make integration-test-blf-persistence-postgresql` (Bestandsfälle zu verdeckten und sichtbaren Tabellen ohne Zuordnung, Verzeichnisschlüssel bei Übernahme, fehlende Pflichtquellen beim Lesen, Eintragen und Austragen, Verzeichnislesung, temporäre Systemkataloge, Namensprüfung nach Form-DDL, verdeckte Installations- und Modultabellen, Ressource und frühere Historie desselben Artefakts, Rechte-Lesesicht bei Policy und Tresor, Zeilensperre, Ersteinrichtung, Formkataloglesung, Übernahme, Modul- und Katalogwechsel, frühere Historie in beiden Leerheitsnachweisen und Austragen unter Ausschluss)](sensors/integration-test.md) | DDL, Bestätigungszeit, Abweisung, Ausfall, Prozesskennzeichen, Konkurrenz, Audit, Sperren, Lease, Zähler, Tresor, Archiv, Erasure und [weitere Fälle](sensors/integration-test.md) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) |
| `make integration-ddl-schreiben-blf-persistence-postgresql` | Neutrale Schemas aus dem Snapshot und DDL der Persistenz mit Bestätigungsfeldern, Abschaltzustand, Ausstellerfenster, Tresorlauf und Auftragsmigration neu schreiben; Docker (`SPEC-542`) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), [LH-QA-34](../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) |
| `make stempel-treiber` | Merge-Treiber für `stempel/` einrichten, ein Konflikt behält die eigene Seite; läuft mit `make hooks-install` | [ADR-0070](../docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| `make contract-test-probe` | Exit-Zweige für Abschlussstatus, Belegentzug, Herkunft, Berichte und Kataloge mit zusätzlichen Adapterläufen ([Skript](../tools/repo/contract-test-probe.sh)); ohne Netz und Docker | [LH-FA-21](../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) |
| `make pre-push-probe` | Proben des pre-push-Hooks und des Stop-Hooks samt Doku-Weg gegen temporäre git-Repos, mit echtem `git push`, ohne Netz und Docker ([Skript](../tools/repo/pre-push-probe.sh)) | [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| `make pre-push-traeger` | `.githooks/pre-push` liegt und ist ausführbar; läuft mit `make hooks-install` | [LH-QA-19](../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [`make durchstich-abdeckung`](sensors/durchstich-abdeckung.md) | Nach `make test` Integration und E2E mit Agent. Zeilen und Zweige je Modul allein und mit `make test`, JDBC-Klassen separat. Ohne Schwelle und Stempel. Docker (`SPEC-540`). | [ADR-0099](../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), [ADR-0101](../docs/plan/adr/0101-abdeckungsziel-allein-an-make-test.md) |
| [`make spec-abdeckung`](sensors/spec-abdeckung.md) | Fallliste und [Matrix](../docs/developer/spec-abdeckung.md) nach `make test`. Prüft Tag-Stellen, Vertragskennungen, vollständige Adapterläufe, Matrixziele und Integrationsstempel (`SPEC-545`). | [ADR-0111](../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [ADR-0113](../docs/plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md), [ADR-0114](../docs/plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md), [ADR-0115](../docs/plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) |
| [`make e2e-report`](sensors/e2e-report.md) | Nach `make spec-abdeckung` aus den Laufnachweisen der E2E-Targets Bericht je Lauf und Fall (`SPEC-089`) und Matrix LH-FA → Szenario je Komposition (`SPEC-283` Nr. 4) | [ADR-0102](../docs/plan/adr/0102-teststufen-unit-integration-e2e.md), [ADR-0111](../docs/plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [LH-QA-21](../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| `make skalierungsmessung` | Prüft Ausschluss vor DDL, Modulbindung, Neuberechnung, Ereignisse und logische Textwerte in A und B mit Identity-Archiv in A. [Aufruf, JFR und Gegenproben](sensors/skalierungsmessung.md). | [LH-QA-06](../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), [ADR-0063](../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0071](../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) |

Für `:blf-model-tests` prüft `make architecture-check` die Sollform der Projekte und die exakten Build-Statements.
Die einzige Projektkante des internen Testprojekts ist `testImplementation(project(":blf-model"))`. Gradle
weist Dateien im Hauptquellsatz und Projektabhängigkeiten auf `:blf-model-tests` bei der Konfiguration ab.

`make gates` fährt die Gates der Tabelle. Für die Integrationseinheiten und E2E-Targets gelten die
Closure-Kriterien der Slices und Wellen. Docker dient in `make gates` dem Architekturcheck ohne Netz.
Der Laufstatus pro Commit steht in CI.

Nach `make hooks-install` prüft der [Pre-Push-Hook](../.githooks/pre-push) den Stand für
`main` und den dazugehörigen Gate-Nachweis. Der [Stop-Hook](../.claude/hooks/stop-require-gates.sh) prüft ihn am Ende
eines Agentenlaufs. Für einen reinen Doku-Stand verlangt keiner von beiden `make gates`; beim Push läuft
`make docs-check-host`. Die Menge der Doku-Dateien steht in [`doku-weg.sh`](../tools/repo/doku-weg.sh), die Regel in
`SPEC-054`. `make pre-push-probe` belegt das Verhalten beider Hooks.

**Grenze nach der Archivierung:** `make doc-trace` führt archivierte Slices nicht in der Spalte „Slices“.

**Targets der Werkzeug-Fragmente:** [`mk/ai-harness-init.md`](mk/ai-harness-init.md) — der Teil dieses Index, den
`ai-harness-init` bei jedem Lauf neu schreibt; was das Repo über eines dieser Targets entscheidet, steht in dieser
Zeile.

### Sensor-Belege

- Der
  [Rollenfall](../iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakIntegrationTest.kt)
  in `make integration-test-open-iam-connector-keycloak` prüft die tatsächlichen Rollen des Service-Accounts; der
  [Kopplungsfall](../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/RealmRechteKopplungTest.kt)
  in `make test` hält Rollen und Gruppen des Service-Accounts im Realm der Referenzanwendung gleich · seit slice-058.
- Die BLF-Testeinheiten führen die
  [Engine-Fälle](../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/EngineContractsTest.kt)
  und die Sollmenge der gezielt
  [eingespielten Verletzungen](../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/EngineContractViolationTest.kt)
  · seit slice-139.
- Das [Beispiel über der Grenze](sensors/solid-check.md#beispiele) in `make solid-fixtures` belegt, dass
  `make solid-check` Kotlin-Pfade über der Grenze eines einzelnen Arguments der Befehlszeile prüft · seit slice-371.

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
6. Repo-weiten Gate-Lauf vor Handoff (`make gates`); für einen reinen Doku-Stand genügt `make docs-check-host`.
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
