# Design-Review vor Annahme, Stand 5593df3. `git status` war zu Beginn und am Ende sauber.

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
wortgleich bis auf verlinkte Kennungen, umbrochene Zeilen und die Pfade in den Überschriften abgelegt.

Keine Datei geschrieben, kein Commit, kein Netz, kein Container. Der Skill verlangt einen Report unter
docs/reviews/ (und die Review-DoD von slice-003 ersetzt dieser Lauf nicht); auftragsgemäß steht er nur hier.
"Zu klären" nennt, was aufzulösen ist, nicht die Lösung (Skill: keine Lösungsvorschläge).

## Verdikt

| ADR | Verdikt | HIGH | MEDIUM | LOW |
|---|---|---|---|---|
| [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md) | nicht annahmefähig | 0 | 1 | 0 |
| [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) | nicht annahmefähig | 1 | 1 | 2 |
| [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) | nicht annahmefähig | 0 | 1 | 3 |
| [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) | nicht annahmefähig | 0 | 2 | 1 |
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | nicht annahmefähig | 0 | 2 | 1 |

Zusätzlich: slice-003 §4 verlangt auch [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) auf
Accepted. [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) war nicht im Auftrag und ist
ungeprüft; ohne sie tritt der Start-Trigger nicht ein.

## [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md)

F1 MEDIUM | quelle: SPEC-279 Nr. 4, SPEC-082 | verifizierbar: nein | klasse: veraltete Aufzählung in ADR
- Anker: "`HEX-03` mit `ARCH-NEG-15`, `HEX-04` mit `ARCH-NEG-16`" (Fitness Function).
- Befund: Die ADR gibt die Liste als "Prüfmatrix von SPEC-279 Nr. 4" aus; dort steht für HEX-03
  `ARCH-NEG-15` und `ARCH-NEG-20`. `ARCH-NEG-20` fehlt.
- Szenario: slice-004 baut die Fixtures nach der unveränderlichen ADR; der verbotene Import von
  `ProcessStepPort` durch einen REST-Adapter bleibt ungeprüft.
- Zu klären: Gleichstand mit SPEC-279, oder keine eigene Fixture-Liste in der ADR.

Ohne Befund: Liste der Module mit zweiter Rolle (10 Module, deckt sich mit SPEC-279 Nr. 2 b)), Rollen der
Integrationen, Bezug/Schärft (Links und Anker lösen auf), Re-Evaluierungs-Trigger, keine Slice-/Wellen-Nennung.

## [ADR-0008](../plan/adr/0008-generischer-framework-kern.md)

F2 HIGH | quelle: SPEC-440 Nr. 6, SPEC-357, SPEC-348 Nr. 7, SPEC-107 (`blf-api`) | verifizierbar: nein
klasse: Entscheidung widerspricht heutigem Port-Zuschnitt
- Anker: "IAM-Typen kommen in Kern-Ports nicht vor" (Zeile 47 f.).
- Befund: Die Spezifikation legt in `blf-api` IAM-Begriffe in Kern-Verträge:
  - `Caller { ... identity? { identityId, kind: PERSON | SERVICE, active } }` (specification.md um Zeile 816)
  - `TargetRemovalParticipant { targetsNaming ... }` (um Zeile 818)
  - `OperatorBindingPort`/`OperatorBinding { kind: SOURCE | TARGET, targetId, technicalAccounts[],
    referenceScope { searchBaseDns[], accountBaseDns[] } }` (SPEC-357 Nr. 1, um Zeile 14834)
  - `PrincipalIdentity` (SPEC-348 Nr. 7, um Zeile 14581)
- Szenario: Nach der Annahme verletzt jede spec-treue Umsetzung von `blf-api` die ADR (Reviewer: HIGH
  ADR-Verstoß), oder eine ADR-treue Umsetzung lässt spezifizierte Verträge weg. Korrektur nur per Folge-ADR.
- Zu klären: Reichweite des Satzes (verbotene Modul- und Typabhängigkeit gegenüber verbotenen Fachbegriffen)
  gegen SPEC-440/357/348, auch gegen "kennt kein IAM" in SPEC-279 Nr. 1.
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) (Proposed) baut
  darauf auf.

F3 MEDIUM | quelle: SPEC-025, SPEC-279 Nr. 1 | verifizierbar: nein | klasse: veralteter Verweis
- Anker: "über die Ports aus [`SPEC-025`]".
- Befund: SPEC-025 führt allein `BusinessLogicRuntime` (validate, evaluate, analyzeDependencies,
  findByAttribute). Objektmodell, Metadaten und Prozesse laufen heute über andere Ports (u. a. SPEC-440,
  SPEC-255, SPEC-454).
- Szenario: Die unveränderliche ADR nennt als Kern-Schnittstelle eine, die den größten Teil des
  aufgezählten Umfangs nicht trägt; wer danach `blf-api` schneidet, findet die Ports dort nicht.
- Zu klären: Verweis und Schärft-Feld auf den heutigen Port-Bestand.

F4 LOW | quelle: SPEC-106 | klasse: falsches Gate zugeordnet
- Anker: Fitness Function, Zeile "Architekturtest | Keine Rückkante BLF → IAM ... (SPEC-106".
- Befund: SPEC-106 beschreibt `make dependency-check` (aufgelöste Abhängigkeitsbäume); die ADR ordnet die
  Regel allein `make architecture-check` zu und nennt `dependency-check` nicht.

F5 LOW | quelle: Maintainability | klasse: doppelter Absatz
- Anker: Kontext, zweiter Satzblock "macht den IAM-domänenunabhängigen Kern zur Anforderung".
- Befund: Der Kontext gibt
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  zweimal hintereinander wieder.

Ohne Befund: Alternativen, Re-Evaluierungs-Trigger, Modulliste des Kerns (über SPEC-061), Links, keine
Slice-/Wellen-Nennung.

## [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md)

F6 MEDIUM | quelle: innerer Widerspruch; SPEC-059, SPEC-110 | verifizierbar: nein
klasse: Geltungsbereich der ADR widersprüchlich
- Anker: "diese ADR gilt nur für die BLF-Familie" (Entscheidung 2).
- Befund: Dieselbe Entscheidung legt IAM-Artefakte fest: Nr. 3 ("Kern, IAM-Module, ... sind getrennte
  Artefakte"), Nr. 7 ("jedes Artefakt steht unter MIT"), Nr. 8 (Versionsprüfung, Folge: IAM-Release mit
  neuer Spanne). Nr. 3 nennt als Zuschnitt aber nur SPEC-059/107/109, nicht SPEC-110.
- Szenario: Bei `open-iam-*` ist nicht entscheidbar, ob Nr. 3 ("ausgelassen wird keines") und Nr. 8 binden
  oder ob dafür eine eigene ADR gilt; slice-003 führt
  [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) für beide Matrizen als tragend.
- Zu klären: ein Geltungsbereich, der zu Nr. 3, 7 und 8 passt.

F7 LOW | quelle: SPEC-065 (h), (i) | klasse: veraltete Aufzählung in ADR
- Anker: Fitness Function, Zeile "Publikation | Pflichtchecks tatsächlich ausgeführt".
- Befund: Es fehlen (h) alle Artefakte beider Matrizen im Kandidaten und BOM und (i) Versionsangabe je JAR.
  Das sind die Prüfungen zu Entscheidung 3 und 8; für Nr. 8 nennt die Tabelle damit keine.

F8 LOW | quelle: SPEC-062 | klasse: Wortlaut weiter als Spec
- Anker: "Jedes JAR trägt eine Versionsangabe".
- Befund: SPEC-062 nimmt `-sources.jar` und `-javadoc.jar` aus; eigene Adapter und Typmodule tragen keine.

F9 LOW | quelle: SPEC-067 | klasse: Trigger-Messgröße nicht ablesbar
- Anker: "gemessen am Release-Manifest nach".
- Befund: `ReleaseArtifact` führt kein Merkmal "ohne Quelländerung"; aus `sha256`/`buildId` folgt es nicht.

Ohne Befund: BOM-Regeln gegen SPEC-060/108, Lizenz und Veröffentlichungsweg gegen SPEC-062/065/201,
Schärft-/Bezug-Links, keine Artefaktzahl und keine Modulliste in der ADR, keine Slice-/Wellen-Nennung.

## [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md)

F10 MEDIUM | quelle: Maintainability, [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)
(Maven-Verbraucher); Beleg 0057 | verifizierbar: nein
klasse: Werkzeugaussage ohne Beleg
- Anker: "sodass ein Build mit älterem JDK beim" (Entscheidung 4, "Auflösen scheitert").
- Befund: Kein Beleg. belege/0057 zeigt nur `org.gradle.jvm.version` in Gradle-Modulbeschreibungen. Nach
  meinem Kenntnisstand (hier nicht erprobt) prüft Maven beim Auflösen keine JDK-Version.
- Szenario: Ein Maven-Verbraucher mit JDK 21 bindet `blf-micronaut` ein, die Auflösung gelingt, der Fehler
  kommt erst beim Übersetzen oder Starten; die entschiedene Sichtbarkeit ist nicht erfüllbar.
- Zu klären: Reichweite (Gradle) oder Beleg für beide Build-Werkzeuge.

F11 MEDIUM | quelle: [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle), SPEC-199,
SPEC-064 | verifizierbar: nein | klasse: Achse nicht entschieden
- Anker: "deren Anwendungsframework eine höhere verlangt. Micronaut 5" (Kontext).
- Befund: [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) erlaubt die Ausnahme
  für "JDK- oder Kotlin-Version"; die ADR entscheidet nur JDK. Ihr
  eigener Beleg nennt unter "Was nicht belegt ist", Micronaut 5 verlange laut Hersteller Kotlin 2.3.
- Szenario: Liegt 2.3 über der vorherigen Minor-Version, kann `blf-micronaut` eine zugesagte Kotlin-Achse
  nicht bedienen; weder Entscheidung noch Trigger decken das, "Die Versionsnummern und die Ausnahmen" bleibt offen.
- Zu klären: Kotlin-Achse entscheiden oder ausdrücklich als offen mit Trigger führen.

F12 LOW | quelle: SPEC-199, SPEC-432 Nr. 6, [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
klasse: Ablageort widersprüchlich benannt
- Anker: "eine Datei der Build-Konfiguration".
- Befund: Die Spezifikation nennt "Harness-Konfiguration"; JDK-Versionen stehen zudem schon in
  tools/repo/tool-pins.txt. "Ein Ort" ist damit nicht eindeutig.

Ohne Befund: Übersetzungsziel und Ausnahme gegen SPEC-199/432, JDK-21/25-Pins vorhanden, JDK-Beleg für
Micronaut 5.2.26 (Java 25) vorhanden, Re-Evaluierungs-Trigger vorhanden, slice-003 kann Nr. 1 bis 3 erfüllen.

## [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)

F13 MEDIUM | quelle: AGENTS.md §3.1, SPEC-487 Anm. 4,
[ADR-0013](../plan/adr/0013-sbom-und-software-supply-chain-security.md) Nr. 4 (Proposed) | verifizierbar: nein
klasse: Pin-Regel deckt Gerüst-Werkzeuge nicht
- Anker: "die Werkzeuge für Build und Tests mit" (Version, Adresse, SHA-256 in tool-pins.txt).
- Befund: tool-pins.txt führt weder Gradle noch Kotlin; `.viper.sh` bricht bei unbekanntem Namen ab.
  slice-003 §3 plant einen Gradle-Wrapper mit eigener Prüfsumme; Kotlin-Compiler, Detekt, ArchUnit kommen
  als Build-Abhängigkeiten ([ADR-0013](../plan/adr/0013-sbom-und-software-supply-chain-security.md): Gradle
  Dependency-Verification). Die ADR sagt dazu nichts.
- Szenario: Wörtlich gelesen verletzt das Gerüst die ADR, sobald ein Build-Werkzeug über Wrapper oder
  Plugin kommt; eng gelesen (Host-Programme) ist offen, wo Gradle gepinnt ist. Zwei Lesarten, nach Accept fest.
- Zu klären: was "Werkzeug" umfasst und wo Gradle und Build-Plugins gepinnt sind. SPEC-487 Anm. 4 trägt
  denselben Satz und ist mitzulesen.

F14 MEDIUM | quelle: SPEC-086, [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)
(Nachweis), [ADR-0024](../plan/adr/0024-testumgebungen-der-cloud-ziele.md) Nr. 1 | verifizierbar: nein
klasse: Entscheidung enger als Spec
- Anker: "Sie starten mit Docker Compose aus per Digest gepinnten Images" (Entscheidung 4).
- Befund: SPEC-086 verlangt je Release ein Kubernetes-Deployment "mit Kind/k3d oder gleichwertiger
  Umgebung". Kind und k3d starten nicht über Compose und stehen weder in Pins noch Inventaren. Attrappen
  ohne Image (SPEC-086: HTTP-/Event-Testdoubles) sind ebenfalls nicht abgegrenzt.
- Szenario: Der spec-erlaubte Kind-Lauf ist ein ADR-Verstoß.
- Zu klären: Geltung von Nr. 4 gegenüber Cluster-Umgebung und In-Prozess-Attrappen.

F15 LOW | quelle: innerer Widerspruch | klasse: Annahme gegen Konsequenz
- Anker: "der diesem Projekt allein dient" gegen "Die Verknüpfungen gelten für alle Projekte des Rechners."
- Befund: Beide Sätze setzen Verschiedenes voraus. Zudem hat Nr. 4 (Digest-Pins) keine Fitness Function,
  und Schärft nennt für die Testumgebungen keine Spec-Stelle (nur SPEC-487).

Ohne Befund: d-check.mk, .viper.sh, repo.mk und die drei Make-Targets decken sich mit Nr. 1 bis 3;
Re-Evaluierungs-Trigger vorhanden; keine Slice-/Wellen-Nennung.

## INFO (Planner, nicht ADR-blockierend)

- I1: [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) "Folgepflicht: ein Gate, das die Versionen
  ... vergleicht, sobald Build und Tests laufen" hat in
  slice-003 (DoD, Plan) keinen Träger; ein anderer Träger wurde nicht gesucht.
- I2: slice-003 §6 spricht von "mehr als eine Toolchain im Image"; nach
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) gibt es kein Build-Image.
- I3: [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), 0008 und 0012 sind verkettet (0008 bezieht 0001, 0012
  bezieht 0008, 0057 bezieht 0012);
  die Annahme sollte keine Accepted-ADR auf eine Proposed-ADR stützen.

## Paralleler Lauf (slice-037, SAP SuccessFactors)

Noch nichts uncommittet; kein Finding hängt derzeit an fremden Änderungen. Berührungspunkte, sobald er schreibt:
- F2: slice-037 ändert SPEC-356 bis 359 und die Matrizen; SPEC-357-Zeilennummern verschieben sich, weitere
  Quell-/Zielbegriffe in `blf-api` sind möglich.
- [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md): Braucht der neue Quell-Adapter oder Connector eine zweite
  Rolle, ist die geschlossene Liste vor
  der Annahme betroffen.
- [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md): nennt keine Modulliste;
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) ("den Adapter der führenden
  Quelle (CSV-Datei") wird sich
  ändern, ohne die ADR zu berühren (nach heutigem Stand).
- F14: slice-037 plant als Testumgebung eine Attrappe; das trifft
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4.

## Negativbefund-Zeilen je Verzeichnis

- docs/plan/adr/: die fünf ADRs geprüft, Befunde oben; interne Links und Anker ohne Befund (Skriptprüfung
  mit vereinfachter Anker-Bildung); keine Slice-/Wellen-Verweise.
- docs/plan/adr/belege/0057/: README und abfrage.out geprüft, Befunde F10, F11.
- docs/plan/planning/: slice-003 und wave-001 geprüft, nur INFO; slice-037 auszugsweise.
- docs/reviews/: Suche nach den fünf ADR-Nummern ohne Treffer.
- spec/: nur die genannten Abschnitte gelesen.
- Wurzel, tools/, harness/mk/: Pins, .viper.sh, repo.mk, d-check.mk, Inventare gelesen, Befund F13.

## Ungeprüft

- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) und
  [ADR-0011](../plan/adr/0011-threat-modeling-und-security-architecture.md);
  [ADR-0013](../plan/adr/0013-sbom-und-software-supply-chain-security.md), 0015, 0016, 0024, 0049 nur per
  Stichwortsuche.
- spec/architecture.md: nur ARC-Zeilen und Schichtentabelle per Suche; keine Sequenz- oder Grenzprüfung,
  auch keine Bedrohungsprüfung an Vertrauensgrenzen.
- Lastenheft: nur [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  /16/17,
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)/15;
  [LH-QA-16](../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität)/19,
  [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
  [LH-RB-13](../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith)/15 nicht gelesen.
- ADR-Index: nur Zeilen 1 bis 37 gelesen; die Zeilen zu 0057 und 0063 nicht abgeglichen.
- Spalte "erlaubte Abhängigkeit" der Matrizen nicht auf Zyklenfreiheit oder Baubarkeit durchgerechnet.
- Werkzeugverhalten (Gradle, Maven, Micronaut, Cloudsmith) nicht erprobt. Keine Gates gefahren.
