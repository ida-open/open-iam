# Slice slice-304: Vollständige BusinessLogicRuntime produktiv anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-025 · SPEC-027 · SPEC-029 · SPEC-033 · SPEC-041 · SPEC-042 · SPEC-238 ·
SPEC-288 · SPEC-292 · SPEC-442 · SPEC-456 · SPEC-460 · SPEC-461.
Träger der übernommenen Lastenheft-Produktpositionen nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md).
Träger der Produktpositionen `SPEC-025`, `SPEC-029`, `SPEC-033` nach
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
und `SPEC-456` nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
([ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die vollständige `BusinessLogicRuntime` stellt die vier nach SPEC-025/033 geschuldeten
Operationen gemeinsam am regulären produktiven, initialisierten Eingang bereit. Die lesende Laufzeit
bindet den bestätigten Mandantenkatalog, die normierten Schema-/Regel- und Entscheidungsauswertungen,
die echte Simulation und die typisierte Gleichheitsauswahl.

**Abgrenzung**

- [Slice 302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) liefert den
  Validierungsregelpfad am schreibenden Objekt- und Relationsweg,
  [slice-696](../done/slice-696-validierungen-am-prozessbefehl-auswerten.md) den am Prozessweg; [Slice
  303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) liefert die produktiven Entscheidungswirkungen im
  Prozess. Ihre gemeinsamen Fachkerne werden am öffentlichen Runtime-Eingang wiederverwendet. Alle ursprünglichen
  öffentlichen Aufrufnachweise aus 302, 303 und 696 werden hier vollständig abgenommen.
- Der Gegenstand von [Slice 305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md) einschließlich aller
  Such-/Audit-/Schlüssel- und E2E-/SEC-Belege ist der
  dritte Lieferpunkt dieses Slice. Die schreibende Pflege der Formen und Indizes verwendet den Bestand
  aus registriertem Schema, Persistenzbindung und Slice 314; Transportadapter kommen mit deren Anbindung.
- Die öffentliche Signatur von `BusinessLogicRuntime` bleibt vollständig. SPEC-025/033, SPEC-456 und die
  normierten gemeinsamen Vorbedingungen gelten für jede Operation. Das erweiterte Betriebsprofil mit
  bestätigten Engine-Limits und SEC-05 trägt Slice 290 nach diesem vollständigen Runtime-Anschluss;
  die weitere Komposition und vollständige Parität bleiben in 512. Die bestehende Fach-/Fehlersemantik
  aller vier Operationen ist bereits hier vollständig geschuldet. `analyzeDependencies` liest keine
  Fachobjekte und liefert keine Attributwerte oder Ausdrücke (SPEC-456 Nr. 7).

**Übernimmt:** [Slice 305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md) — vollständiger Gegenstand
und alle Abnahmepflichten in §2/§3.
Bei der freigegebenen Gegenstandsübernahme zählt dieser Gegenstand allein in 304; die 305-Kennung
bleibt über dessen `Gegenstand:`-Zeile auflösbar.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die reale produktive `BusinessLogicRuntime` bindet `validate` und `evaluate` einschließlich der
      gemeinsamen Vorbedingungen und des vollständigen schreibfreien/simulierenden Vertrags nach SPEC-025,
      SPEC-029, SPEC-033, SPEC-042 h), SPEC-456 Nr. 1–6 und SPEC-041 i). `validate` liefert Schema- und
      Regelbefunde, darunter Typbefunde, unabhängige Auswertungsfehler, Kardinalität, Relationsziele
      und alle aktiven Validierungen nach SPEC-456 Nr. 2 b). Aufrufform, vorgeschriebene Prüfreihenfolge,
      Leserechte der Regeleingaben und pseudonymisierte Gleichheits-/Auditpflichten sind am tatsächlichen
      PG-Aufruf belegt. `evaluate` prüft ebenfalls die Kennungsform nach E2E-039, die Berechtigung vor
      Versions- und Existenzprüfung, die Leserechte vor Auswertung, den wertfreien Decision Trace mit
      passenden Regelkennungen und Wirkungen in Paketreihenfolge, samt `effects` je zutreffender Regel (`SPEC-461` Nr.
      5) und dem Kern dafür; slice-303 liefert ihn nicht, weil der Prozess allein Treffer und `decisionId` hält. Die
      echte Simulation meldet lesbare betroffene Objekte, Modellgrenze und `persisted = false`. PostgreSQL belegt den
      korrekten strukturierten Ergebniswert, die ausbleibende Fachmutation, Outbox und Aufträge. Gescheiterte
      Paketladeversuche beider Operationen erreichen je den vorgesehenen Auditpfad.
- [ ] Der produktive `analyzeDependencies`-Einstieg prüft Mandant, Kennungsform und `schema.read`.
      REG-E2E-017 belegt aktive Pakete, gezielt gewählte und frühere Stände, die nie aktivierte Fassung,
      `rulePackageVersion` ohne Paket, fehlende Berechtigung und den zweiten Mandanten. Der Teil von SEC-93
      mit `schema.read` belegt ohne Recht `ACCESS_DENIED` ohne Wirkung, mit Recht den erfolgreichen
      Aufruf. Der Graph enthält weder Werte noch Ausdrücke; der PostgreSQL-Fall belegt, dass die
      Katalogabfrage keine Fachobjekte liest (SPEC-456 Nr. 7).
      Je Regel liefert die geordnete Projektion die tatsächlich gelesenen Attributkennungen samt Typ und
      Relationspfad sowie bei Berechnung das geschriebene Attribut. Der Fall unterscheidet zwei Pfade
      zum gleichen Attribut und hält Objektbestand, Outbox und Aufträge unverändert. Ein fehlgeschlagener
      Ladevorgang belegt den Fehler und genau ein korreliertes Audit-Ereignis ohne Graph-Ergebnis (R-20).
- [ ] `findByAttribute` prüft die Korrelationskennungen aus Aufrufkontext und Anfrage vor Datenzugriff.
      Fehlerform, Policy-Reihenfolge und Version/Typ folgen SPEC-042 h), SPEC-238 Nr. 3 und SPEC-288.
      E2E-039 belegt den produktiven Port. Normale und pseudonymisierte Suche verwenden die vorhandene
      typisierte Gleichheit. SEC-29 belegt die lesbaren Treffer in Kennungsreihenfolge und den Folgecursor
      nach dem letzten lesbaren Treffer. Die regulären Gegenfälle prüfen Attributleserechte, Adressverwendung
      und fehlenden Index. Die pseudonymisierte Gleichheitsauswahl berücksichtigt die lesbaren Schlüssel
      und hat keine Nebenwirkung am Tresor. PostgreSQL belegt das festgeschriebene Ereignis vor Antwort
      bzw. die Fehlerantwort bei Ausfall des Auditpfads. Die Antwort und das Audit nennen weder Suchwert
      noch Gleichheitsform.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Der vollständige vorhandene Testkit-Vertragslauf `RuntimeScenarios.run` mit `RuntimeSubject` am
      regulären produktiven Port (einschließlich `RuntimeReadScenarios`) besteht mit dem tatsächlich
      erzeugten Vertragsbericht und dokumentiertem Teilvermerk nach SPEC-081. BLR-SC-01 belegt den gemeinsamen
      Lebenszyklus einschließlich der normierten Abweisung vor READY und ordnungsgemäßen Aufrufen aller vier
      Operationen danach. Die vom Testkit ausdrücklich ausgegrenzten normierten Inhalte, insbesondere die
      speziellen Schema-/Relations-/Kardinalitäts-/Berechtigungs-/Gleichheits-/Auditfälle, Policy- und
      Persistenzfehler, die Vereinigung mehrerer Regelpakete, Regelauswahl je Typ, lesbare betroffene
      Objekte mit Neuberechnungsfolgen und eindeutige Decision-IDs, sind am realen PostgreSQL-Port nach
      den drei Lieferpunkten zusätzlich nachgewiesen. Der Kontextadapter behält seine eigenen geschuldeten
      Fälle; ein Testkit-Teilvermerk gilt ausschließlich für dessen nachweislich ausgeführten Umfang.
- [ ] Die Positionen
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
      Happy,
  [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
      Happy, [LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) sowie die Stellen
      `SPEC-025`, `SPEC-029`, `SPEC-033` und `SPEC-456` tragen je mindestens
      einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren Wortlaut prüft; die
      mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht
      mehr unter „Ohne Nachweis“.
- [ ] **E2E-Szenarien:** `E2E-010`, `E2E-019`, `E2E-020`, `PSEUDO-E2E-004`, `PSEUDO-E2E-016`, `REG-E2E-012` laufen
      vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein
      `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht. Von
      `PSEUDO-E2E-004` fehlt der REST-Teil; ihn trägt
      [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- [ ] **Gleichheitsauswahl nach einem Schlüsselwechsel:** Liegt
      [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) bzw.
      [slice-740](slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) schon in `done/`, fährt dieser Slice die
      Auswahl nach K aus `PSEUDO-E2E-015` bzw. aus `PSEUDO-E2E-014` und der Zelle M1 dort, je mit roter Mutation. Sonst
      fährt sie der andere Slice, sobald `findByAttribute` in `done/` liegt.
- [ ] **Security-Fälle:** `SEC-73`, `SEC-79` (`SPEC-057`) laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht.
- [ ] `make gates` grün; beide regulären Closure-E2Es nacheinander nach SPEC-542 Anm. 10 Nr. 7.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`: neue gemeinsame Runtime-Implementierung, gemeinsame per 302/303 bestätigte Validierungs-/Entscheidungswirkung, `RuleStands.kt`, `Evaluator.kt`, `RelationExpressionReads.kt`, `RuleGraphCalculationPreview.kt`, `MutationReadView.kt` | update / neu | Getypte, schreibfreie Prüfung und Simulation am tatsächlichen Bild, Standauswahl, lesbare betroffene Objekte. |
| `blf-catalog`: `RulePackageCatalog.kt`, `blf-engine`: `RuleStands.kt` und `LoadedStand.graph` | Abgleich / update | Autorisierter aktiver/historischer Graph, konkrete Typ-/Pfadprojektion und normierter Ladeaudit. |
| `blf-api`: bestehendes `Runtime.kt`, Objekt-/Gleichheitsverträge; `blf-engine`: produktive Suchkomponente, vorhandene Objekt-Lesebindung; `blf-persistence-postgresql`: bestehender `PostgresRegisteredObjectStore.pageByValue` | Abgleich / update | Vollständiger unveränderter Portvertrag, echte Typ-/Formsuche, lesebezogene Seiten und bestätigter Audit. |
| `referenzanwendung`: `Basiskomposition.kt`, `BlfModelComposition.kt` und produktive Bindungsfälle, neuer Runtime-PG-Träger mit `RuntimeScenarios`/`RuntimeSubject` | update / neu | Ein tatsächlicher Runtime-Eingang, gemeinsame Initialisierung, vier Operationen, kompletter PG-Vertrags- und Ergänzungsnachweis. |
| `referenzanwendung/src/durchstich/`: neue reguläre Runtime-Fälle mit bestehendem `RegistryObjectPortDurchstichTest.kt`, `ProzessLadeauditDurchstichTest.kt`, `SourcePseudonymEqualityDurchstichTest.kt`, `MultiRelationPathDurchstichTest.kt` als Aufbaumuster; `blf-testing`: vorhandene Runtime-Verträge | update / neu / Abgleich | Alle ursprünglichen `validate`-/`evaluate`-/Katalog-/Suchpflichten, E2E-039, REG-E2E-017, SEC-29, SEC-93, tatsächliche Abdeckung und normierte Fehler-/Auditbelege. |
| `tools/repo/process-proof/`, `tools/repo/ports/signaturstand.txt`, `harness/README.md`, betroffene `harness/sensors/`, `docs/developer/spec-abdeckung.md` | update / Abgleich | Erhalt der Auswertungs-/Prozessformen, tatsächliche öffentliche Vertragsbindung, Sensoren/Signaturen/Matrix nach main-Abgleich. |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

**Planpräzisierung 2026-12-21 (Planner):** 302 und 303 liefern eigenständig die regulär bereits aufrufbaren
Schreib- bzw. Entscheidungswirkungen, 696 die Validierungen am Befehl eines Prozesses. 304 übernimmt sämtliche
ursprünglichen Verpflichtungen ihrer öffentlichen Runtime-Aufrufe und den vollständigen Gegenstand von [Slice
305](../done/slice-305-typisierte-gleichheitsauswahl-anbinden.md). Die drei Lieferpunkte ergeben den ganzen öffentlichen
Port. Die allgemeinen Testkit-Fälle und alle zusätzlichen PG-/Audit-/Security-/Release-Belege sind verbindlich;
Beobachtung des Produkts über den vollständigen tatsächlich gebundenen Runtime-Eingang.

**Planänderung 2026-12-23** (Planner, [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)):
`validate` und `evaluate` benutzen den Vergleich aus
[slice-615](slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md). Neue Zellen: Für
einen Wert, den `validate` oder `change` von `evaluate` vorgibt, vergleicht die Engine mit den Formen aus
`Pseudonymizer.equalityForms`, ohne Tresoreintrag (`SPEC-238` Nr. 1 c); rote Mutation: Formen des gespeicherten
Werts). Ein solcher Wert eines `TOKENIZED`-Attributs ohne Eintrag ist sich selbst gleich und jeder gespeicherten Form
ungleich (rote Mutation: `EVALUATION_ERROR`). Für Validierungen übernimmt er die Bindung aus
[slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md). Die Leserechte und `pseudonym.query` nach
`SPEC-456` Nr. 6 bleiben Bedingung des Aufrufs (`SPEC-238` Nr. 1 b); rote Mutation: Das Recht wird nicht geprüft).

**Schreibübergabe:** 304 startet nach 302/303 und neuer Bestätigung des integrierten Laufzeitbestands. 061/315
haben Vorrang bei Standursprungs-, Writer- und Initialisierungsdateien; die folgende 566/561-Kette bleibt bestehen.
Die tatsächliche Abgabe gemeinsamer Writer-/Kompositions-, Lese-/Auswertungs- und Prozess-Formdateien folgt
Wellenplan §5. Kein zweiter Autor in einer gemeinsamen Datei. Die regulären Produkt-/Vertrags-/PG-Fälle und
Sensors werden auf dem zusammengeführten Produktstand ausgeführt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Signierte aktive und frühere Paketstände sind im Produktaufbau lesbar.
[Slice 302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
[Slice 303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) liegen in `done/` auf `main`.
Ihre gemeinsamen Fachkerne stehen zur Verfügung. Ebenso liegt
[slice-704](slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) in `done/`: `validate` wertet
Validierungen mit seinem Vergleich aus.
Der registrierte Suchpfad und die Gleichheitsbindung aus 314 sind verfügbar. Die Sicherheitskontext- und
Kennungsprüfung aus 062 ist produktiv bindbar. [slice-312](slice-312-produktive-prozessausdruecke-anbinden.md) ist eine
Berührung, kein Vorgänger: In einer Regel ist `result` unzulässig, also entsteht daraus keine Abhängigkeit. Kein Slice
in `in-progress/` nennt in §3 `Evaluator.kt`, `RulePackage.kt` oder `ProcessStepEvaluation.kt` (Ort: die Pläne in
`in-progress/`).
Die übrigen betroffenen gemeinsamen Dateien sind tatsächlich übergeben. Die Runtime-Bindung ist
der Liefergegenstand dieses Slice.

**Rückführungen**

- `in-progress` → `next`: Der produktive gemeinsame Port braucht einen eigenständigen vorgelagerten Fachlieferwert.
- `in-progress` → `open`: Bestätigte Stände, typisierte Gleichheitsform oder übernommener Fachkern sind
  im regulären Produktaufbau nicht verfügbar.

## 5. Closure-Trigger

Der vollständige produktive `BusinessLogicRuntime` samt seiner vier Operationen und den tatsächlichen
Vertrags-/PG-Nachweisen liegt auf `main`. Die übernommenen Pflichten aus 302/303/305 sind verifiziert.
`make gates`, `make integration-test`, `make spec-abdeckung`, `make stempel-check` und die nach
SPEC-542 Anm. 10 Nr. 7 geschuldeten seriellen `make e2e-embedded` und `make keycloak-e2e-embedded`
bestehen. Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Projektion könnte bei einem mehrstufigen Pfad den Typ der Regel statt den Typ des Pfadziels führen.
  **Ausgang:** bei Closure.
- Ein Ladevorgang könnte bei einem beschädigten Stand einen unvollständigen Graph liefern.
  **Ausgang:** bei Closure.
- Die Simulation könnte ein Objekt nennen, für das der Aufrufer kein Leserecht besitzt.
  **Ausgang:** bei Closure.
- Ein angeforderter Ergebniseffekt könnte neben der Antwort eine Fachwirkung auslösen.
  **Ausgang:** bei Closure.
- Eine gefilterte Kandidatenzeile könnte in Seitengröße oder Folgecursor einfließen.
  **Ausgang:** bei Closure.
- Ein abgelehnter pseudonymisierter Aufruf könnte das vorgeschriebene Audit verlieren.
  **Ausgang:** bei Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
