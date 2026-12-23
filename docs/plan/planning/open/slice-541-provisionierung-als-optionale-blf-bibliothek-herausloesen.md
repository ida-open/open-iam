# Slice slice-541: Provisionierung als optionale BLF-Bibliothek herauslösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a)–i),
alle Akzeptanzkriterien ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a) bis l), Happy,
Boundary, Negative · Folgeänderungen aus Lastenheft 0.105.0 und 0.105.1:
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Abgrenzung der IAM-Provisionierung),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (dauerhafte Absicht
und Worker), [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) und
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) (Publikation,
Kompatibilität und Migration der API),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d),
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d) und k),
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-16](../../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), abgelöst in Nr. 1 durch
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0156](../../adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md),
[ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md),
[ADR-0172](../../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-119` (Zustandsmaschine der Aufträge) · `ARC-005` (Provisioning-Komponente) · `ARC-043`
(Provisionierungszustandsmaschine) · `SPEC-532` (Signaturstand) ·
[`LH-FA-62.a`](../../../../spec/specification.md#lh-fa-62a--fachdomänenunabhängige-provisionierung), `SPEC-674` bis
`SPEC-682` · `SPEC-428` Nr. 1 und Nr. 3 (`checkBindings`, `bindingFindings`) · `SPEC-357` und `SPEC-440`
Nr. 6 (Zuordnung der Zugangsdaten), `SPEC-446`, `SPEC-451` Nr. 4 · `ARC-222`, `ARC-223`, `ARC-103`, `ARC-090` · gelesen
für die minimale Umsetzung von `RestoreHold` für `iam`: `SPEC-451`, `SPEC-137` Nr. 11 a), `SPEC-988` Nr. 3. Die
Zustandsmaschine liegt nach `SPEC-119` Nr. 3 und `SPEC-674` Nr. 2 in `blf-provisioning`.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Kotlin/JVM-Anwendung ohne IAM-Abhängigkeit bindet die Provisionierung als optionale, versionierte
BLF-Bibliothek ein, definiert eigene Ressourcentypen, Sollzustände und Zieloperationen und erhält Konflikt- und
Schreibsperren, Verifikation durch Lesen, Quarantäne und eine Sperre nach einem Restore je Fachdomäne; die
IAM-Provisionierung behält jede Zusage; die Extraktion entscheidet
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), die Technik steht in `SPEC-674` bis
`SPEC-682`.

Die gemeinsame Bibliothek liefert außerdem die vollständige Situationsklassifikation aus
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), ihre verbindlichen
Mindestaktionen im regulären Abgleich, die Dokumentation und die zugehörigen vollständigen Fallbelege. Der
Spec-Slice [slice-573](../done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md) legt die
technische
Verkörperung seriell nach 559 fest. Die bereits bestehenden Verträge und fachlichen Zusagen der IAM-Provisionierung
und -Bestandsaufnahme bleiben gültig.

**Minimale Umsetzung von `RestoreHold` für `iam`:** Damit zwischen diesem Slice und
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) kein Stand
entsteht, in dem die Fachdomäne `iam` gemischte Aufträge ohne Umsetzung von `RestoreHold` bildet (`SPEC-677` Nr. 1 d))
oder unter die Sperre nach `SPEC-680` Nr. 1 bis Nr. 3 fällt (`SPEC-680` Nr. 4), setzt dieser Slice `RestoreHold` für
`iam` in `open-iam-provisioning` minimal um: `state` liefert `NONE`, weil vor slice-535 weder `RestartHold` noch
`TargetPair.retainedHold` bestehen; `split` teilt die Operationen eines Auftrags nach `SPEC-451` nach `SPEC-674` Nr. 3
d), sodass `kind` eines gemischten Auftrags aus `split` folgt (`SPEC-677` Nr. 1 d)) und die Prüfung f) über
`RestoreHold` läuft, nicht nach `SPEC-680` Nr. 2. Ob diese Lesart `SPEC-674` Nr. 3 d), `SPEC-677` und `SPEC-680` Nr. 4
trägt, prüft der Architect vor dem Code (§3 *Teil A*).

**Herkunft:** Lastenheft 0.105.0 und 0.105.1, angenommener Antrag [CR — Fachdomänenunabhängige
Provisionierung](../../cr/CR-fachdomaenenunabhaengige-provisionierung.md). Der Slice ist ein Schnitt mit
Entscheidungsgegenstand und bleibt deshalb ein Slice; zeigen die Festlegungen mehr als drei Liefer-Punkte, gilt die
Rückführung nach §4.

Bestand am Basis-Commit `6fbf9d408`: Die Zustandsmaschine liegt in `open-iam-provisioning` (`ProvisioningOrder.kt`,
`OrderProcessor.kt`) und ihr Port in `open-iam-api` (`ProvisioningOrders.kt`); `ARC-005` führt die Provisionierung als
IAM-Komponente.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Ausbau der minimalen Umsetzung von `RestoreHold` für `iam` zur vollen (`state` mit `ACTIVE` aus `RestartHold`
  und `RETAINED` aus `TargetPair.retainedHold`) und die Wiederanlaufsperre der IAM-Provisionierung (`RestartHold`,
  `HELD` in `ProvisioningOrderState`, `listHeld`, `releaseHeld`) —
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md), der nach
  diesem Slice startet und die Umsetzung aus diesem Slice übernimmt;
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) lässt die Sperre bei
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore).
- Neue Connectoren — [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
  [slice-505](slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) und die übrigen Connector-Slices;
  sie bauen gegen den Connector-Vertrag nach `SPEC-678`.
- Fachliche Ableitung des Sollzustands einer Nicht-IAM-Fachdomäne
  ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d)) — Sache der
  Anwendung; die Abnahme nutzt eine Beispiel-Fachdomäne im Test.
- Veröffentlichung der Bibliothek als Artefakt — `wave-008-release`; dieser Slice legt das Modul im BOM an.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

Die Festlegungen stehen vor diesem Slice: [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md)
(Accepted, löst [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1 im Ort der Zustandsmaschine
ab; Fitness Functions `ARCH-NEG-38` und `ARCH-NEG-39`); Module und Migration `SPEC-674`, Ressourcen und
Verwaltungsbereiche `SPEC-675`, Sollzustand und Konflikte `SPEC-676`, Auftrag und Schreibsperre `SPEC-677`,
Connector-Vertrag `SPEC-678`, Bestand und Audit `SPEC-679`, Restore-Sperre `SPEC-680`, Fehlercodes `SPEC-681`, Fälle
`PRV-CT` und `PTC-CT` in `SPEC-682`; Sicht `ARC-222`, `ARC-223`, `ARC-005`, `ARC-043`. Connector-Identität und
-Version in der Zielbindung legt
[slice-559](../done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md)
vor diesem Slice fest; er zieht §3 dieses Plans mit den Bau-Zellen nach.

- [ ] **Bibliothek:** Module `blf-provisioning-api` und `blf-provisioning` mit Zustandsmaschine, Sperren, Verifikation,
      Quarantäne und Restore-Sperre ohne IAM-Typen; Fälle zu den Kriterien von
      [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) mit einer
      Beispiel-Fachdomäne ohne IAM-Abhängigkeit. Sie enthält die sechs eindeutigen Situationen mit vollständiger
      Rangfolge, tatsächlichen Eingangsbelegen und verpflichtenden Mindestaktionen, einschließlich Sperr- und
      Meldefolgen, geteilter und verwaister Ressourcen, Eigentumsnachweis, freigegebener Behandlung und sicherer
      Wiederaufnahme. Die Klassifikation setzt die bestehenden Port- und Connector-Verträge voraus. Die
      vollständigen Kriterien aus
      [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
      sind durch die Bau- und Abnahmezellen nach §3 und 573 regulär belegt; die Situationsterminologie und
      Mindestaktionen sind dokumentiert.

- [ ] **Vertrag `RestoreHold`:** Vertrag `RestoreHold` mit `HoldState` und `HoldSplit` in `blf-provisioning-api`
      anlegen (`SPEC-674` Nr. 3 d)), Aufrufer der Prüfung f) im Worker von `blf-provisioning` (`SPEC-677` Nr. 2 f)):
      ohne Umsetzung prüft er nach `SPEC-680` Nr. 2, mit Umsetzung teilt er den Versuch; `kind` eines gemischten
      Auftrags aus `split` (`SPEC-677` Nr. 1 d)). Minimale Umsetzung für die Fachdomäne `iam` in
      `open-iam-provisioning` nach §1 und §3 *Teil A*: `state` gleich `NONE`, `split` nach `SPEC-674` Nr. 3 d) auf dem
      Auftrag nach `SPEC-451`, gebunden an die Fachdomäne `iam`; den Ausbau trägt
      [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md).
      Fälle: Beispiel-Fachdomäne ohne `RestoreHold` mit getrennten Aufträgen je Art; eine Umsetzung von `RestoreHold`
      im Test mit gemischtem Auftrag nach dem Restore, Entzug gesendet und verifiziert, erlaubender Teil `HELD`,
      Compare-and-Set bei beendeter Sperre nach `PENDING`, `kind = EXTENDING` bei nicht leerem `permitting`; Fachdomäne
      `iam`: gemischter Auftrag mit `kind` aus `split`, Prüfung f) über `RestoreHold` ohne Zurückhalten, keine
      `ProvisioningRestoreLock` für `iam` nach einem Restore mit Angabe.
- [ ] **IAM-Provisionierung auf der Bibliothek:** `open-iam-provisioning` nutzt die Bibliothek, Signaturstand und
      Migration der API nach `SPEC-674` Nr. 3; die bestehenden Vertrags- und E2E-Fälle der Provisionierung laufen
      unverändert grün ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)).
      Die in [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
      d) und e) erhaltenen IAM-Spezialregeln, darunter die zulässige vorab freigegebene automatische Erstübernahme
      und die individuellen Bestandsaufnahme-Zusagen, sind am integrierten regulären IAM-Pfad belegt.

### Abnahme- und Closure-Pflichten

- [ ] Die nach 573 abschließend ausgefüllten Klassifikations- und Abnahmezellen in §3 referenzieren jeden Satz der
      neuen fachlichen und technischen Festlegung, die vollständigen Zustandsachsen und Fallträger, beobachtbare
      Orakel und die vorgeschriebene unabhängige Nachweisform. Bestehende Port-/Connector-Vertrags-, Signatur-,
      Integrations- und E2E-Abnahmen sind erhalten. Die Klassifikation erfordert keine zusätzliche Testumgebung.

- [ ] Teil A: Der Architect hat die Lesart der minimalen Umsetzung nach §3 *Teil A* bestätigt oder die Spezifikation
      vor dem ersten Code-Commit präzisiert; der Beleg steht in §7.
- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Konfliktsperre entfernt, Schreibbestätigung als
      Verifikation gewertet, Sperre bei unbekanntem Ausgang aufgehoben, Restore-Sperre der Fachdomäne entfernt,
      Prüfung f) mit `RestoreHold` als Abweisung vor dem Schreibaufruf, `permitting` der Fachdomäne `iam` leer, IAM-Typ
      in der Bibliothek referenziert (a-check); je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen (`SPEC-674`
      bis `SPEC-682`) bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst das Spec-Review der Festlegungen und *Teil A*, dann Matrix und Satztabelle hier, dann Code. Die
Module nennt `SPEC-674`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `blf/core/blf-provisioning/` | neu | Zustandsmaschine, Sperren, Verifikation (`SPEC-674` Nr. 1) |
| `blf/core/blf-provisioning/` | neu | Gemeinsame interne Klassifikation, tatsächliche Belege und Mindestaktionen im regulären Auftragspfad; konkrete Dateipfade aus 573. |
| `blf/testing/blf-testing/`, Tests der neuen Bibliothek | update / neu | Vollständige Klassifikations- und Abnahmezellen nach 573 mit Beispiel-Fachdomäne und vorhandenen Connector-Fakten. |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/README.md` | neu / update | Anwenderdokumentation der Bibliothek: sechs Situationsnamen, verbindliche Mindestaktionen, Erweiterungssperre neben einer Schutzmaßnahme mit Ende allein durch die Fachdomäne, Eingangs- und Vertragsgrenzen. Ablage nach [MR-002](../../../../harness/conventions/MR-002-dokumentation-nach-zielgruppe.md) für Anwender des Frameworks. |
| `blf/ports/blf-provisioning-api/` | neu | Port `TargetConnector` und Verträge der Bibliothek, darunter `RestoreHold`, `HoldState` und `HoldSplit` (`SPEC-674` Nr. 1 und Nr. 3 d)) |
| `blf/ports/blf-api/`, `blf/core/blf-engine/` | update | `InitializationReport.bindingFindings`, `BindingFinding`, `InitializationParticipant.checkBindings` und ihr Aufruf nach `SPEC-428` Nr. 3 e) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/OperatorBindings.kt` | update | Art `DOMAIN_TARGET` mit `domainId`, `OperatorDeclarations.domainTargetAccess` (`SPEC-357`) |
| `blf/core/blf-security/`: `OperatorBindingValidation.kt`, `AdoptOperatorBindings.kt`, `OperatorBindingChanges.kt`, `OperatorBindingRecords.kt`, `OperatorBindingCodec.kt`, `blf-security.yaml` | update | Prüfung, Belegung über Mandanten, Übernahme, Audit und Zugangskennung in `blf_operator_access` (`SPEC-357`, `SPEC-446`) |
| `blf/ports/blf-provisioning-api/` | neu | `RETIRED`, `replaces`, `confirmationMaxAge`; Angaben zur Wirkung des Entfernens an Klasse, Mitgliedern und Feld; `ExtensionHold`, `HoldReason`; `TargetSession.endpoints`; `retireBinding`, `holdExtensions`, `releaseExtensions`, `confirmEnvironment` und ihre Werte in `AuthorityOperation` (`SPEC-675`, `SPEC-677` Nr. 6, `SPEC-678` Nr. 1) |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | neu / update | Ablösung, Übersetzung alter Angaben, Prüfung der Zuordnung, Einstufung am Istzustand, Leeren vor Löschen, `blf_prov_extension_hold` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | neu | zusätzlich Ablösung und Stilllegung, Ersatz einer Ressource, deren Löschen öffnet, Zurückhalten und Höchstalter mit der Voraussetzung gleich gehender Uhren |
| Betreiberanleitung der Release-Dokumentation | update | Zuordnung der Zugangsdaten je Zielbindung, Wechsel der Referenz, rein lesende Zugangsdaten der Fachdomäne außerhalb der Bibliothek ([ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md)) |
| Betreiberanleitung der Release-Dokumentation | update | Zielbindung ohne Connector: Bericht, Audit und Log auswerten, dauerhaftes Anhalten mit `blockBinding` und Rückkehr mit `BINDING_REOPEN` ([ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md)) |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/ProvisioningOrders.kt` | update | Migration nach `SPEC-674` Nr. 3 |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt`, `OrderProcessor.kt` | refactor | auf die Bibliothek |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/IamRestoreHold.kt` | neu | minimale Umsetzung von `RestoreHold` für `iam` und ihre Bindung an den Worker (§1, *Teil A*; `SPEC-674` Nr. 3 d), `SPEC-677` Nr. 1 d), `SPEC-680` Nr. 4) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `settings.gradle.kts`, BOM, a-check-Regeln | update | neue Module, Abhängigkeitsrichtung, `ARCH-NEG-38` und `ARCH-NEG-39` |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | update | Vertrag gegen die Bibliothek |
| Testdateien des neuen Moduls | neu | Kriterien in **Bezug** |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Bau-Zellen zur verbindlichen Connector-Identität und -Version** (SPEC-674 Nr. 3/4, SPEC-675 Nr. 3/5,
SPEC-677 Nr. 2 a)/3, SPEC-678 Nr. 1/2, SPEC-681, SPEC-682;
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md)):

Die Bibliothek, ihr Testkit und der IAM-Adapter tragen die folgende zusätzliche Verpflichtung im bestehenden
Liefer-Punkt Bibliothek bzw. Integration. Der erste Signaturstand enthält die beiden Deskriptor- und
Bindungsfelder sowie die Bindungsfreigabefelder. Öffentliche IAM-Signaturen bleiben erhalten.

| Stelle | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|
| 675 Nr. 3 b), `PRV-CT-28` | Identität/Version gebunden, Wechselbefund mit Sperre; übrige Gründe bleiben | Abweichungsbefund fehlt oder trifft falsche Bindung |
| 677 Nr. 2 a), `PRV-CT-29` | Regulärer Worker erhält den eindeutig priorisierten Mandanten-, Bindungs- oder Versionsbefund, Versionsabbruch vor Versand ohne zusätzlichen Versuch, bei Versionssperre Quarantäne und bei allein lokal abweichendem Stand Wiederaufnahme | Maßgeblicher Befund, Meldung, Auftragszustand oder Versuchszählung ist falsch |
| 674 Nr. 3/4 c), 675 Nr. 5, `PRV-CT-30/31` | Erneute Vorlage mit gültigem Revisionsstand, Zustimmung anderer Person und unveränderten Referenzen; bei unabhängiger Überlappungs- oder manueller Sperre Behebung nachgewiesen bzw. gesondert autorisiert, andernfalls Sperrgrund, Vorlage und Revision erhalten, korrekter Befund | Falsche Revision/Person/Referenz oder falscher Befund einer unabhängig geprüften Sperre |
| 674 Nr. 4 e), `PRV-CT-32` | Betreiberkomposition übernimmt gültige neue IAM-Version, erhält die Bindung und tritt mit Befund in Betrieb | Referenz, Bindungszustand oder Bericht weicht ab |
| 678 Nr. 1, `PRV-CT-33` | Eindeutige Zuordnung, Startfehler bei Mehrdeutigkeit oder ungültiger Beschreibung | Fehlercode oder Zuordnungsbefund fehlt |
| 675 Nr. 3 a), `PRV-CT-34` | Gemeinsame Abgrenzung und Nachweis der Koordination, auch fachdomänenübergreifend | Bereichsbefund weicht von freigegebener Zuordnung ab |
| 677 Nr. 2 a)/f), `PRV-CT-35` | Gültig gebundener Entzug läuft unter Restore-Sperre; fehlende technische Freigabe sichtbar unerledigt mit eindeutigem Auftragsbefund und zusätzlich geschuldeter Sicherheitsmeldung in Audit, Outbox und Metrik | Priorisierter Auftragsbefund, Sicherheitsmeldung oder gültiger Entzug fehlt |
| 677 Nr. 3, `PRV-CT-36` | Aufrufkontext über Wechsel persistent, Nachweis sicherer Fortsetzung gebunden | Aufrufkontext oder Sperrgrund im Ergebnis fehlt |
| 678 Nr. 2, `PRV-CT-37` | Ausführungsgrundlage an tatsächlich nachgewiesenen Kontext gebunden | Diagnose der Fähigkeit bzw. nachgewiesene Ergebnisform weicht ab |
| 677 Nr. 2 a), `PRV-CT-38` | Mehrteiliger regulärer Auftrag mit bestätigter erster Teilwirkung: legitime zwischenzeitliche Bindungssperre hat neue Revision; nächste reguläre Ausführungsprüfung liefert `BINDING_NOT_ACTIVE`, Audit und erhält Teilwirkung, kein weiterer Zielaufruf, kein `VERIFIED` | Revision oder zugehöriger regulärer Auftragsbefund stimmt mit dem tatsächlichen Bindungsstand nicht überein |
| 675 Nr. 5 b), 677, `PRV-CT-39` | Regulär offener Auftrag ohne unbekannten Ausgang: nach Neufreigabe derselben Bindung tatsächlicher Vorab-Abgleich der freigegebenen Umsetzung vor erstem Schreiben, aktueller Befund berücksichtigt und vollständige Verifikation | Vorab-Abgleich oder seine Reihenfolge bzw. sein berücksichtigter Befund fehlt im beobachteten regulären Ablauf |
| 678 Nr. 1/2, `PTC-CT-06/07` | Identität, Version und Nachweiszuordnung der Connector-Fälle vollständig | Versions-/Kontextangabe ist ungültig oder fehlt |

Die regulären Testkit-Fälle und der Signaturvergleich tragen die Festlegung. `blf_prov_binding` und der
bestehende persistente Ressourcensperrkontext erhalten die spezifizierten Felder. Bei versionsübergreifender
sicherer Fortsetzung bleiben frühere Nachweise, Aufträge, Eigentumsbelege und die aktuelle Freigabe nachvollziehbar.
Die Betreiberanleitung belegt die koordinierte Einführung, die Versionsevidenz und die gemeinsame Bereichsprüfung.
Die neuen Fälle gehören vollständig in die Abnahme von Slice 541; Slice 559 ist ausschließlich ihre Spec-Festlegung.

**Bau-Zellen zu Lesesichten und Bericht** (`SPEC-675` Nr. 5 f), `SPEC-674` Nr. 3 und Nr. 4 c), `SPEC-428` Nr. 1 und
Nr. 3 e), `SPEC-288`; festgelegt in
[slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md)). Träger B ist die Bibliothek, I der
IAM-Anschluss:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Sperrgründe vollständig | B, `PRV-CT-69` | `findings` nennt beide Sperrgründe in Rangfolge | allein `blockedCode` |
| Mandant des Kontexts | B, `PRV-CT-69` | Eine Bindung eines anderen Mandanten ergibt kein Ergebnis und steht in keiner Seite | Filter fehlt |
| Fachdomäne | B, `PRV-CT-69` | Eine Bindung einer anderen Fachdomäne ergibt mit `READ` kein Ergebnis | `domainId` nicht gegen die Bindung geprüft |
| Offene Aufträge | B, `PRV-CT-70` | `openOrders` nennt jeden Auftrag außer in `VERIFIED` und `DISCARDED` | `HELD` oder `QUARANTINED` fehlt |
| Zurückgehaltenes und Verwaistes sichtbar | B, `PRV-CT-70` | `removalWithheld` ist wahr; `openOnly` nennt die zurückgehaltene Entfernung und die verwaiste Ressource mit ausstehender Behandlung | `openOnly` lässt sie weg; `removalWithheld` stets falsch |
| Autorisierung | B und I, `PRV-CT-70` | Ohne `READ` und für `iam` ist jede Leseoperation `ACCESS_DENIED` | `READ` nicht gefragt, je Operation |
| Keine Existenzaussage | B, `PRV-CT-70` | Ohne `READ` dieselbe Antwort für vorhandene und unbekannte Kennung und bei `limit` 0 | Suche der Kennung vor `READ`; Prüfung von `limit` vor `READ` |
| Bericht für `iam` | I, `PRV-CT-71` | `bindingFindings` nennt die Überschneidung und den Versionsbefund von `iam` | `iam` ausgelassen |
| Fortbestehende Sperre | B, `PRV-CT-71` | Die zweite Initialisierung nennt die weiter gesperrte Bindung erneut, ohne neues Audit-Ereignis | allein neue Sperren gemeldet |
| Reihenfolge | B, `PRV-CT-71` | `AUDIT_RESTORE` steht vor dem Ereignis der Sperre | Prüfung vor dem Restore |
| Seiten | B, `PRV-CT-69` | Jede eigene Bindung steht über alle Seiten genau einmal | Die letzte Kennung einer Seite steht auch auf der nächsten; eine Kennung an der Seitengrenze fehlt |
| Gelesener Stand | B, `PRV-CT-69`, `PRV-CT-70` | Neuvorlage und `decide` gelingen mit der gelesenen `version` | `OrderSummary.version` nennt `desiredVersion` |
| Nichts offengelegt | B, `PRV-CT-70` | Kein Zugriff auf Ziel oder Zugangsdaten, kein Feldwert in der Sicht | Sicht liest das Ziel; Sicht nennt einen Sollwert |
| `conflict` und `openOnly` | B, `PRV-CT-70` | `conflict` ist auch unter der Erweiterungssperre wahr; `openOnly` lässt die ohne Offenes und die mit `RETAIN` weg | allein die Konfliktsperre zählt; `openOnly` ohne Wirkung |
| Grenze der Seite | B, `PRV-CT-70` | Mit `READ` sind `limit` 0 und 1001 `SCHEMA_VALIDATION_FAILED` | `limit` still gekürzt |
| Abgewiesenes Lesen im Audit | B, `PRV-CT-70` | Je Abweisung genau ein Ereignis, bei `bindings` ohne `bindingId`, bei unbekannter `resourceId` auch ohne `domainId` | Ereignis fehlt bei `bindings`; Ereignis fehlt bei unbekannter `resourceId` |
| Unauffällige Bindung | B, `PRV-CT-71` | `bindingFindings` nennt sie nicht | jede Bindung gemeldet |

**Bau-Zellen zum fehlenden Connector** (`SPEC-675` Nr. 3 b), `SPEC-677` Nr. 2 a), `SPEC-678` Nr. 1, `SPEC-428` Nr. 3
a), `SPEC-679` Nr. 2; [ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Start trotz fehlender Umsetzung | B, `PRV-CT-72` | `READY`; der Entzug der anderen Fachdomäne ist `VERIFIED` | Initialisierung wirft `PORT_NOT_CONFIGURED` |
| Keine gespeicherte Sperre | B, `PRV-CT-73` | Bindung bleibt `ACTIVE` mit gleicher `version`; die zweite Instanz führt den Auftrag nach gestellter Uhr aus | Initialisierung setzt `BLOCKED` |
| Kein Versuchsverbrauch, keine Quarantäne | B, `PRV-CT-72` | `RETRYABLE` mit `PORT_NOT_CONFIGURED`, `attempts` unverändert, nächster Versuch nach der Höchstwartezeit | Versuch zählt; Zustand `QUARANTINED` |
| Meldung einmal | B, `PRV-CT-72` | Über drei Runden eine Abweisung im Audit und ein `PROTECTIVE_MEASURE_BLOCKED` | Ereignis je Runde |
| Audit und Log beim Start | B, `PRV-CT-72` | Je angehaltener Bindung ein Audit-Ereignis und ein `WARN`-Eintrag, für die andere keiner | Audit-Ereignis fehlt; `WARN`-Eintrag fehlt; Eintrag auch für die unauffällige Bindung |
| Vorrang | B, `PRV-CT-73` | Bei manueller Sperre bzw. `BINDING_OVERLAP` ist der Auftragscode `BINDING_NOT_ACTIVE`, `blockedCode` bleibt | Befund vor manueller Sperre |
| `iam` | I, `PRV-CT-72` | Für `iam` scheitert die Initialisierung mit `PORT_NOT_CONFIGURED` | Ausnahme gilt auch für `iam` |
| Bericht nennt den Befund | B, `PRV-CT-72`, `PRV-CT-73` | `bindingFindings` nennt die Bindung mit `ACTIVE` und `PORT_NOT_CONFIGURED`, neben einem Sperrgrund beide | `checkBindings` liefert allein gespeicherte Sperrgründe |
| Kein Zugriff | B, `PRV-CT-72` | Weder Ziel noch Zugangsdaten werden angesprochen | Zugangsdaten vor der Prüfung der Umsetzung aufgelöst |
| Rückkehr | B, `PRV-CT-73` | Gleiche Umsetzung: Entzug ohne Freigabe; andere Version: Versionssperre; Schreibsperre aus unbekanntem Ausgang besteht fort | Rückkehr verlangt eine Freigabe; Version nicht verglichen; Schreibsperre mit der Rückkehr gelöst |

**Bau-Zellen zu Ablösung und Stilllegung** (`SPEC-675` Nr. 3, Nr. 5 und Nr. 7, `SPEC-676` Nr. 1 d) und g), `SPEC-677`
Nr. 2, `SPEC-451` Nr. 4; [ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Vorgängerin bis zur Freigabe wirksam | B, `PRV-CT-74` | Zwischen Vorlage und Freigabe schreibt die Vorgängerin; danach ist sie `RETIRED`, die Nachfolgerin `ACTIVE`, und kein Aufruf läuft mehr über die Vorgängerin | Vorlage setzt die Vorgängerin `BLOCKED` |
| Übernahme samt Eigentum | B, `PRV-CT-74` | Gleiche `resourceId`, Bedarfe, `desiredVersion`, Eigentum, Beleg und `RemovalRelease`; für die umbenannte Klasse ohne Offenes entsteht kein Auftrag | Neue `resourceId`; `RemovalRelease` verworfen; Umbenennung erzeugt einen Auftrag |
| Umfang einer übernommenen Ressource | B, `PRV-CT-74` | Bei `ADOPTED` bleibt ein neues Feld der Klasse `FIELD_NOT_MANAGED` | Umfang der neuen Klasse gilt auch bei `ADOPTED` |
| Verwaistes bleibt | B, `PRV-CT-74` | Verwaist mit `RETAIN`, neue Klasse mit `REMOVE`: kein Löschauftrag ohne Löschfreigabe | Behandlung der neuen Klasse gilt ohne Löschfreigabe |
| Auftrag zieht unverändert um | B, `PRV-CT-74` | Der wartende Entzug läuft mit derselben `orderId` unter der Nachfolgerin nach dem Vorab-Abgleich und wird `VERIFIED` | Auftrag verworfen und neu abgeleitet; Auftrag behält die alte `bindingId` |
| Audit beider Bindungen | B, `PRV-CT-74` | Je ein Ereignis für Vorgängerin und Nachfolgerin | Ereignis der Vorgängerin fehlt |
| Schreibsperre bleibt | B, `PRV-CT-75` | Schreibsperre, `RECONCILING` und Aufrufkontext bleiben; ohne gemeinsamen Nachweis kein Schreibaufruf, bei einer Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED` | Freigabe löscht die Sperre; Freigabe löscht den Aufrufkontext |
| Quarantäne bleibt | B, `PRV-CT-75` | Quarantänisiertes `REMOVE_MEMBER` und `ADD_MEMBER` behalten Zustand, Code und Versuche und schreiben erst nach `RESUME` | Freigabe setzt `QUARANTINED` auf `PENDING`; ebenso allein für Entzüge |
| Übrige Sperren und Verwaistes | B, `PRV-CT-75` | Konfliktsperre, Erweiterungssperre, zurückgehaltene Entfernung und die Löschfreigabe einer verwaisten Ressource bleiben | je Art: entfällt mit der Freigabe |
| Abweisungsgründe | B, `PRV-CT-76` | Je Grund (1) bis (5) und bei (1) je Art des Offenen: `BINDING_IN_USE`, beide Bindungen, Ressourcen und Aufträge unverändert, auditiert | je Grund und je Art des Offenen: Prüfung fehlt |
| Geänderte Angaben der Klasse | B, `PRV-CT-76` | Bei offener Ressource weist jede geänderte Angabe ab, darunter `onLastDemand`, `grants` und eine nicht mehr freigegebene Operation; ein hinzugekommenes Feld gelingt | je Angabe: nicht verglichen; jede Änderung der Klasse weist ab |
| Vier Augen | B, `PRV-CT-77` | Freigabe durch die vorlegende Person ist `FOUR_EYES_VIOLATION` | Personenvergleich fehlt für eine Ablösung |
| Abgrenzung | B, `PRV-CT-77` | Eine dritte Bindung im selben Bereich ist `BINDING_OVERLAP`; anderer Container, andere Fachdomäne und anderer Mandant sind abgewiesen | Ausnahme von der Überschneidung gilt für jede Bindung der Fachdomäne; je Angabe: nicht verglichen |
| Höchstens eine Nachfolgerin | B, `PRV-CT-77` | Zweite vorgelegte Nachfolgerin und eine Vorgängerin in `RETIRED` sind abgewiesen; von zwei gleichzeitigen Freigaben gelingt eine, die andere ist `OBJECT_VERSION_CONFLICT` | Prüfung fehlt, je bei Vorlage und bei gleichzeitiger Freigabe |
| Gesperrte Vorgängerin | B, `PRV-CT-77` | Manuell gesperrte Vorgängerin ohne `BINDING_REOPEN`: `BINDING_NOT_ACTIVE` | Ablösung umgeht die manuelle Sperre |
| Atomar | B, `PRV-CT-77` | Abbruch vor dem Commit lässt Bindungen, Ressourcen und Aufträge unverändert | Aufträge ziehen in eigener Transaktion um |
| Stilllegung nur ohne Offenes | B, `PRV-CT-78` | Je lebendem Bedarf, jeder Art des Offenen und vorgelegter Nachfolgerin: `BINDING_IN_USE` | je Bedingung: Prüfung fehlt |
| Stilllegung wirkt | B, `PRV-CT-78` | `RETIRED` ohne Zielzugriff, auditiert; danach ist eine neue Bindung im selben Bereich freigebbar | Audit fehlt; stillgelegte Bindung bleibt in der Überschneidungsprüfung |
| Kein Betrieb nach der Stilllegung | B, `PRV-CT-78` | Bestandslauf und neuer Bedarf sind `BINDING_NOT_ACTIVE`, der Bedarf mit Rollback der fachlichen Änderung | Bestandslauf beginnt; fachliche Änderung bleibt bestehen |
| `RETIRED` ist endgültig | B, `PRV-CT-78` | Vorlage, Freigabe, Sperre und erneute Stilllegung sind `BINDING_NOT_ACTIVE`, auditiert, Zustand unverändert | je Operation: gelingt an einer stillgelegten Bindung |
| Kein Befund für Stillgelegtes | B, `PRV-CT-78` | `findings` ist leer, der Bericht der Initialisierung nennt die Bindung nicht, auch ohne Zuordnung | `findings` nennt `BINDING_VIOLATION` in `RETIRED` |
| Ersatz für `iam` | I, `PRV-CT-79` | Die neue Bindung wird `ACTIVE`, der offene Entzug unter ihr `VERIFIED`, die Schreibsperre besteht fort; die Rückkehr zur alten `bindingId` gelingt | Entfernte Bindung bleibt in der Überschneidungsprüfung; Aufträge behalten die alte `bindingId`; Schreibsperre entfällt |
| Bereich nach entferntem Ziel | I, `PRV-CT-79` | Mit unbekanntem Ausgang ist eine Bindung eines anderen Mandanten im selben Bereich `BINDING_OVERLAP`, ohne ihn `ACTIVE` | Bereich trotz unbekanntem Ausgang frei; Bereich nie frei |
| Operationen für `iam` | I, `PRV-CT-79` | `retireBinding` und eine Vorlage mit `replaces` sind `ACCESS_DENIED` | je Operation: für `iam` zugelassen |
| Restore vor der Ablösung | B, `PRV-CT-80` | Kein Schreibaufruf der Vorgängerin; nach wiederholter Ablösung läuft der Entzug sofort, der erweiternde Auftrag bleibt `HELD` | Ablösung hebt die Restore-Sperre auf |
| Zurückgenommene Wirkung unter der Restore-Sperre | B, `PRV-CT-80` | Nimmt eine Klasse `membersGrant` zurück, ist die Freigabe bis zum Ende der Restore-Sperre `BINDING_IN_USE` | Grund (6) fehlt |
| Abwesenheit nach der Ablösung | B, `PRV-CT-81` | Trifft der neue Schlüssel kein Objekt, sind `DELETE` und Entzug `WRITE_LOCKED` und gemeldet, nie `VERIFIED`, ohne Anlage; zeigt ein Lesen das Objekt unter der belegten Kennung, laufen sie | `ABSENT` zählt als Zielabwesenheit; ein vollständiger Bestandslauf ohne die Kennung zählt als Zielabwesenheit |
| Anlage ohne Eigentumsnachweis | B, `PRV-CT-81` | `CREATE` in `APPLIED` ohne Nachweis: nach `RESUME` keine zweite Anlage | `APPLIED` ohne Eigentum ausgenommen |
| Ausnahme von der Mehrdeutigkeit | B, `PRV-CT-81` | Verifiziert Gelöschtes und eine als nicht gewirkt geklärte Anlage lassen sich anlegen; eine neue Schutzmaßnahme ist erfüllt | Ausnahme fehlt, je für verifiziert gelöscht und für geklärte Anlage |
| Nachweis der Nachfolge | B, `PRV-CT-81` | Ohne `PTC-CT-08` für das Paar ist die Freigabe `CAPABILITY_MISSING` | Freigabe ohne Nachweis |
| Laufende Freigabe | B, `PRV-CT-82` | Erfassung, Auftrag aus `RESTORE` und `releaseRemoval` warten und werden danach übersetzt; ein Worker mit älterem Lesestand schreibt nichts mehr | `FOR SHARE` fehlt, je Weg: Erfassung, `RESTORE`, `releaseRemoval`, Übernahme durch den Worker; `leaseVersion` unverändert |
| Übersetzung alter Angaben | B, `PRV-CT-82` | Nach einer und nach zwei Ablösungen wird ein Bedarf mit der ersten Bindung übersetzt und unter der letzten `VERIFIED`; eine neue Ressource erhält neue Klasse und neuen Schlüssel; ohne Nachfolgeklasse `BINDING_NOT_ACTIVE` mit Rollback | Bedarf mit abgelöster Bindung abgewiesen; allein eine Ablösung verfolgt; fehlende Nachfolgeklasse still übergangen |
| Vertrag der Nachfolge | Connector-Vertrag, `PTC-CT-08` | Die neue Umsetzung liest dieselbe stabile Zielkennung, dieselben Feldwerte und Mitglieder | Fake-Connector bildet unter neuem Schlüssel eine andere Kennung |

**Bau-Zellen zur Zuordnung der Zugangsdaten** (`SPEC-357`, `SPEC-674` Nr. 4, `SPEC-675` Nr. 5 f), `SPEC-677` Nr. 2 a)
und e), Nr. 3, `SPEC-678` Nr. 1; [ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Gleiche Referenz im Mandanten | B, `PRV-CT-83` | Beide Aufträge `VERIFIED`; der Connector erhält genau die zugeordneten Referenzen, Gegenstellen und die Workload-Identität, auch allein mit ihr und mit zwei Referenzen | Belegung je Bindung; `endpoints` oder Workload-Identität nicht übergeben |
| Belegung über Mandanten | B, `PRV-CT-83` | Dieselbe Referenz im zweiten Mandanten, je als `DOMAIN_TARGET`, `TARGET` und Quelle: `OPERATOR_BINDING_INVALID`, Stand unverändert, der andere Mandant nicht genannt | `DOMAIN_TARGET` nicht in der Belegung; Vergleich je Art; Fehler nennt den Mandanten |
| Form der Zuordnung | B, `PRV-CT-83` | `domainId` `iam`, weder Referenz noch Workload-Identität, `targetId` und `settings` sind je abgewiesen | je Regel: Prüfung fehlt |
| Eindeutige Kennung | B, `PRV-CT-83` | Punkt in `bindingId` und Kennung einer anderen Fachdomäne sind bei der Vorlage `SCHEMA_VALIDATION_FAILED`, bei der Übergabe `OPERATOR_BINDING_INVALID` | Form oder andere Fachdomäne nicht geprüft, je für Vorlage und Übergabe |
| Vorbehalt der Kennungen | B, `PRV-CT-83` | `targetKind` gleich der Kennung eines ausgelieferten Adapters ist angenommen | Vorbehalt gilt auch für `DOMAIN_TARGET` |
| Prüfung vor dem Zugriff | B, `PRV-CT-84` | Ohne passende Zuordnung, je fehlend, mit anderem Port, anderem `adapterType` und anderer Fachdomäne, werden weder `SecretProvider` noch Connector gerufen | `SecretProvider` vor der Prüfung gerufen; je Angabe: nicht verglichen |
| Nur diese Bindung | B, `PRV-CT-84` | `READY`; Bindung bleibt `ACTIVE` mit gleicher `version`, ihr Auftrag `RETRYABLE` mit `BINDING_VIOLATION` und unveränderten `attempts`; die andere Bindung arbeitet | Initialisierung scheitert; Bindung wird `BLOCKED`; Auftrag wird `QUARANTINED`; Versuch zählt |
| Meldung einmal | B, `PRV-CT-84` | Über drei Runden eine Abweisung im Audit und bei einer Schutzmaßnahme ein `PROTECTIVE_MEASURE_BLOCKED` | Ereignis je Runde |
| Sicht und Bestandslauf | B, `PRV-CT-84` | `findings` nennt `BINDING_VIOLATION`, ein Bestandslauf beginnt nicht | Befund fehlt in der Sicht; Bestandslauf beginnt |
| Log nach der Übergabe | B, `PRV-CT-84` | Je ein `WARN` für die Bindung ohne Zuordnung und für eine Zuordnung mit unbekannter `bindingId`, keiner für die passende | `WARN` fehlt, je für Bindung und Zuordnung; Eintrag auch für die passende Bindung |
| Nachgereichte Zuordnung | B, `PRV-CT-84` | Nach der Übergabe läuft der Entzug ohne Freigabe und ohne weiteres Warten | Übergabe setzt den Auftrag nicht fällig; Freigabe verlangt |
| Ablösung braucht die Zuordnung | B, `PRV-CT-84` | Allein die Zuordnung der Vorgängerin: Freigabe `BINDING_VIOLATION`, beide Bindungen unverändert; mit der der Nachfolgerin gelingt sie | Freigabe ohne Zuordnung der Nachfolgerin gelingt |
| Wechsel ohne Freigabe | B, `PRV-CT-85` | Bindung bleibt `ACTIVE` mit gleicher `version`; der offene Entzug läuft mit der neuen Referenz; genau ein `OPERATOR_BINDING_CHANGE` mit `bindingId` | Bindung wird `PROPOSED` oder `BLOCKED`; Ereignis fehlt |
| Zugangskennung | B, `PRV-CT-85` | Neu bei neuer Referenz, gleich bei neuem Wert, dieselbe bei Rückkehr, je Fachdomäne verschieden | Aus der Referenz berechnet; bei Rückkehr neu; über Fachdomänen gleich; neuer Wert ergibt neue Kennung |
| Wechsel zwischen zwei Aufrufen | B, `PRV-CT-85` | Kein weiterer Aufruf mit der alten Session, danach Vorab-Abgleich und `VERIFIED` | Zugangskennung je Aufruf nicht geprüft |
| Nichts offengelegt | B, `PRV-CT-85` | Weder Referenz noch Wert noch Hash in Lesesicht, Audit, Fehler, Log, Trace und Metrik | Referenz im Audit oder in der Lesesicht |
| Unbekannter Ausgang | B, `PRV-CT-86` | Ohne Nachweis über beide Konten kein Schreibaufruf, für die Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED`; mit Nachweis oder nach Rückkehr läuft der Entzug | Zugangskennung nicht im Aufrufkontext |
| Abwesenheit unter neuem Zugang | B, `PRV-CT-86` | `ABSENT` unter B erfüllt keinen Entzug und führt zu keiner Anlage, auch beim zweiten Mal; nach einem `FOUND` unter B zählt ein späteres | `ABSENT` unter neuem Zugang zählt; ein früheres `ABSENT` gilt als vorgefunden |
| Nie gelesene Anlage | B, `PRV-CT-86` | Nach `APPLIED` ohne Lesen ist ein Entzug bei `ABSENT` nicht erfüllt; eine übernommene, nie beschriebene Ressource wird nicht angelegt | Ein Schreibaufruf genügt auch für einen Entzug; Bedingung gilt ohne jeden Schreibaufruf als erfüllt |
| Kein dauerhafter Stillstand | B, `PRV-CT-86` | Eine Anlage mit Timeout ohne Wirkung wird unter demselben Zugang fortgesetzt; verifiziert Gelöschtes ist unter B neu anlegbar | Schreibaufruf genügt auch für die Anlage nicht; Ausnahme fehlt, je für verifiziert gelöscht und für geklärte Anlage |
| Unsichtbarer Inhalt | B, `PRV-CT-86` | Der Entzug eines unter B fehlenden Mitglieds oder Feldwerts sendet genau einen Aufruf, auch nach abgebrochenem Versuch; bei `REJECTED` `QUARANTINED` | Entzug ohne Aufruf `VERIFIED`; Regel nur beim ersten Lesen; `REJECTED` gilt als erfüllt |
| Restore und Neustart | B, `PRV-CT-87` | Mit und ohne Restore-Angabe vor der Übergabe kein Zugriff auf Ziel oder Zugangsdaten; danach läuft der Entzug, der erweiternde Auftrag bleibt nach Restore `HELD` | Stand der Sicherung gilt; Auftrag vor der Übergabe übernommen |
| Startfenster | B, `PRV-CT-87` | Übergabe kurz nach `READY` ohne Meldung und ohne Höchstwartezeit; ohne Übergabe je Auftrag eine Meldung und höchstens drei Übernahmen über drei Höchstwartezeiten | Meldung bleibt ganz aus; Übergabe setzt ihn nicht fällig; gemeldeter Auftrag wird ohne Grenze übernommen |
| Zwei Instanzen | B, `PRV-CT-87` | Die Instanz mit Übergabe führt auch einen von der anderen gemeldeten Auftrag ohne Wartezeit aus; zu einem Auftrag, der bei ihr vorübergehend scheitert, meldet die andere nichts | Gemeldeter Auftrag wartet auch dort; `claim` mit dem aktuellen Zeitpunkt |
| Gesperrter Mandant | B, `PRV-CT-87` | Kein Zugriff auf Ziel oder Zugangsdaten | Mandantensperre vor dem Zugriff nicht geprüft |
| Leserecht | Connector-Vertrag, `PTC-CT-09` | Ohne Leserecht `UNREADABLE`; das Entfernen eines unsichtbaren Mitglieds ist `REJECTED` | `ABSENT` statt `UNREADABLE`; kürzere Menge; `APPLIED` für ein unsichtbares Mitglied |
| Gegenstelle | Connector-Vertrag, `PTC-CT-10` | Zu einer Gegenstelle außerhalb von `endpoints` entsteht keine Verbindung; der Token-Abruf innerhalb gelingt | Weiterleitung verfolgt; Token-Abruf abgewiesen |

**Bau-Zellen zum Entfernen, das einen Zugang erweitert** (`SPEC-675` Nr. 1, `SPEC-676` Nr. 1 e) und Nr. 3, `SPEC-677`
Nr. 1; [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Öffnendes Löschen | B, `PRV-CT-89` | Unter der Restore-Sperre sind die Einträge sofort entfernt und verifiziert, das `DELETE` ist `HELD` ohne Versuchsverbrauch und läuft nach der Freigabe; `DISABLE` ebenso | `DELETE` bzw. `DISABLE` mit `absenceGrants` als einschränkend eingestuft |
| Andere Klassen | B, `PRV-CT-89`; V, `make port-signaturen-check` | Die Klasse mit `absenceGrants = false` ist sofort gelöscht; die Angabe hat keine Voreinstellung | Klasse mit `absenceGrants = false` wird zurückgehalten; `absenceGrants` erhält eine Voreinstellung |
| Leeren vor Löschen | B, `PRV-CT-89` | Auch ohne Restore wird vor dem Löschen geleert; Leeren `REJECTED`: `QUARANTINED`, kein `DELETE` | Leeren fehlt; Leeren im erweiternden Auftrag; `DELETE` trotz abgelehnten Leerens |
| Abweisen vor Zurückhalten | B, `PRV-CT-89` | Ohne Eigentum `OWNERSHIP_MISSING`, ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`, nie `HELD`, nichts geleert | `HELD` vor der Prüfung von Eigentum oder Löschfreigabe; Leeren ohne Löschfreigabe |
| Ersatz | B, `PRV-CT-89` | Die alte Ressource behält alle Einträge, bis die neue `VERIFIED` und die Löschfreigabe erteilt ist | Leeren oder Löschen ohne Löschfreigabe, sobald der Bedarf entfallen ist |
| Letzter Eintrag eines Felds | B, `PRV-CT-90` | `LAST`: `{a}` nach `{b}` ist ein Aufruf, `{a, c}` nach `{b, c}` erst `{c}`, dann `{b, c}`; `ALWAYS`: erst `{a, b}`, dann `{b}` | Schnittmenge auch, wenn sie leer ist; `LAST` wie `NEVER`; `LAST` wie `ALWAYS`; einschränkender Schritt entfällt bei mehreren Einträgen |
| Reihenfolge bei Mitgliedern | B, `PRV-CT-90` | `ADD_MEMBER` vor `REMOVE_MEMBER`; ist es `REJECTED`, folgt kein `REMOVE_MEMBER`, die Teilwirkung ist erfasst, nichts wird kompensiert | Entfernung zuerst; Entfernung trotz gescheiterter Operation; Kompensation |
| Neutraler Auftrag davor | B, `PRV-CT-90` | Ist er nicht `VERIFIED`, auch `DISCARDED`, folgt keine erweiternde Entfernung | `DISCARDED` des neutralen Auftrags genügt |
| Teil unter der Restore-Sperre | B, `PRV-CT-90` | `{a, b}` nach `{c}` und nach leer: sofort ein Aufruf mit einem der beiden, der Rest `HELD`, auch bei Mitgliedern | Ganzer Auftrag `HELD`; sofort geleert |
| Rückführung einer Abweichung | B, `PRV-CT-92` | `RESTORE` unter der Restore-Sperre: zusätzlicher Eintrag sofort entfernt, fehlender `HELD` | `UNION` als Ganzes verglichen |
| Rangfolge der Werte | B, `PRV-CT-92` | `[DENY, ALLOW]`: `ALLOW` nach `DENY` läuft sofort, umgekehrt und bei einem Wert außerhalb der Liste `HELD` | Rangfolge nicht gelesen; Rangfolge umgekehrt; Wert außerhalb gilt als verengend |
| Einstufung am Istzustand | B, `PRV-CT-92` | Erweitert die Operation erst am gelesenen Istzustand, wird sie nicht gesendet und ein erweiternder Auftrag entsteht | Art allein aus der Ableitung |
| Beleg | B, `PRV-CT-93` | Ohne Vollständigkeitsbeleg keine erweiternde Entfernung; fällt er vor dem Schreibaufruf weg, `REMOVAL_NOT_AUTHORIZED` | Ohne Beleg abgeleitet; Beleg beim Schreiben nicht geprüft |
| Schutzmaßnahme `ABSENT` neben einem Bedarf | B, `PRV-CT-93` | Geleert ohne `DELETE`; ohne leerbaren Inhalt `PROTECTIVE_MEASURE_BLOCKED`; nach Entfall des Bedarfs läuft das `DELETE` | `DELETE` unter Konflikt; keine Meldung ohne leerbaren Inhalt |
| Schutzmaßnahme gegen das einzige Mitglied | B, `PRV-CT-93` | Bei `LAST` bleibt das Mitglied, je unter Restore-Sperre, Erweiterungssperre und Sperre der Bindung, mit genau einer Meldung; nach dem Ende entfernt | Meldung nur bei `ABSENT`; keine Meldung bei `HELD`; Mitglied trotz Sperre entfernt |
| Nicht verwalteter Inhalt | B, `PRV-CT-93` | Bei einer übernommenen Ressource mit nicht verwaltetem Feld läuft das Löschen | Leeren verlangt ihn mit |
| Regeln der Vorlage | B, `PRV-CT-93` | Je Regel aus `SPEC-675` Nr. 1 ist die Vorlage `SCHEMA_VALIDATION_FAILED`, auch ohne `presenceGrants` | je Regel: Prüfung fehlt; Prüfung nur mit `presenceGrants` |
| `iam` unverändert | I, `PRV-CT-93` | Einstufung und Reihenfolge aller bestehenden Fälle bleiben | Neue Einstufung gilt auch für `iam` |
| Ersatz in einem Aufruf | Connector-Vertrag, `PTC-CT-11` | Zu keinem Zeitpunkt fehlt das Objekt oder ein fortbestehender Eintrag, ein ersetztes Feld ist nie leer; sonst `CAPABILITY_MISSING` | Fake-Connector löscht und legt neu an; Nachweis nicht verlangt |

**Bau-Zellen zum Zurückhalten von Erweiterungen je Bindung** (`SPEC-677` Nr. 1 und Nr. 6, `SPEC-675` Nr. 5 f),
`SPEC-679` Nr. 2; [ADR-0172](../../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Nur Erweiterungen | B, `PRV-CT-94` | `ADD_MEMBER` ist `HELD` ohne Schreibaufruf; `REMOVE_MEMBER` und ein neutraler Auftrag werden `VERIFIED`; eine zweite Bindung arbeitet ganz | Entzug bzw. neutraler Auftrag wartet; Sperre gilt der ganzen Fachdomäne |
| Prüfung je Aufruf | B, `PRV-CT-94` | Sperre zwischen zwei Aufrufen: Der zweite beginnt nicht, `results` bleiben | Nur beim Übernehmen geprüft; ohne `FOR SHARE` |
| Kein Sperrgrund | B, `PRV-CT-94` | Bindung bleibt `ACTIVE` mit gleicher `version` | Bindung wird `BLOCKED`; `version` steigt |
| Unbekannter Ausgang | B, `PRV-CT-94` | Schreibsperre bleibt, `HELD` erst nach der Klärung | `HELD` vor der Klärung |
| Entzug überholt | B, `PRV-CT-94` | Neue Sollversion mit Entzug läuft, der alte Auftrag endet `DISCARDED` | Alter Auftrag in `HELD` hält den Entzug auf |
| Gemischter Auftrag | B, `PRV-CT-94` | Mit `RestoreHold` werden die Entzüge gesendet, danach ist der Auftrag `HELD` | Ganzer Auftrag `HELD` |
| Lesesicht | B, `PRV-CT-94` | `holds` nennt `BINDING_HOLD`, `causes` nennt `ENV_CHANGED`, `code` des Auftrags ist leer | Ursache als Auftragscode; Ursache fehlt in der Sicht |
| Versuche | B, `PRV-CT-94`, `PRV-CT-95` | `attempts` bleiben beim Zurückhalten; Setzen und Beenden nach jedem gescheiterten Versuch endet nach `PROVISIONING_MAX_ATTEMPTS` in `QUARANTINED` | Beim Zurückhalten auf 0 gesetzt; Zurückhalten zählt als Versuch |
| Wiederanlauf | B, `PRV-CT-95` | Nach dem Ende läuft der Auftrag mit dem geltenden Soll, auch bei Ende während des Übergangs und nach Prozessabbruch | Übergang liest nicht erneut; kein Abgleich im Arbeitslauf; alter Sollzustand |
| Mehrere Gründe | B, `PRV-CT-95` | Restore-Sperre, gesetzte Sperre und mehrere Ursachen in jeder Reihenfolge: `HELD` bis zum letzten Ende | Ende eines Grunds gibt alle frei; zweite Ursache ersetzt die erste |
| Erwarteter Stand | B, `PRV-CT-95` | `releaseExtensions` mit altem Stand ist `OBJECT_VERSION_CONFLICT`, die Sperre bleibt | Stand nicht geprüft |
| Berechtigung | B und I, `PRV-CT-95` | Mit `ENVIRONMENT_CONFIRM` allein gelingt die Bestätigung, `releaseExtensions` ist `ACCESS_DENIED`; ohne Berechtigung und für `iam` jede Operation, je auditiert | `releaseExtensions` fragt `ENVIRONMENT_CONFIRM`; je Operation: für `iam` zugelassen |
| Audit | B, `PRV-CT-95` | Setzen und Beenden nennen Person und `cause`, keine Werte | Ereignis oder `cause` fehlt, je für Setzen und Beenden |
| Höchstalter | B, `PRV-CT-96` | Ohne gültige Bestätigung `HELD` mit `CONFIRMATION_DUE`, der Entzug läuft; nach 10 Minuten erneut `HELD` | Höchstalter nicht geprüft; Entzug wartet |
| Neustart | B, `PRV-CT-96` | Start einer von zwei Instanzen lässt die Bestätigung gelten; stehen beide länger als das Höchstalter, ist sie abgelaufen | Start einer Instanz löscht die Bestätigung |
| Zeitpunkt der Beobachtung | B, `PRV-CT-96` | Das Alter zählt ab `observedAt`; ein älterer Wert ist ohne Wirkung; bis 60 s nach `now` gilt `now`, danach `SCHEMA_VALIDATION_FAILED` | Zeitpunkt der Meldung statt der Beobachtung; ohne die 60 s; ohne Grenze danach; älterer Wert überschreibt |
| Bestätigung beendet keine Sperre | B, `PRV-CT-96` | Bei gesetzter Sperre bleibt der Auftrag `HELD` | Bestätigung beendet die gesetzte Sperre |
| Reine Erneuerung | B, `PRV-CT-96` | Kein Audit-Ereignis | Ereignis je Bestätigung |
| Restore | B, `PRV-CT-97` | Die Bestätigung der Sicherung gilt nicht, die gesetzte Sperre besteht fort | Bestätigung der Sicherung gilt; Restore löscht die gesetzte Sperre |
| Neue Freigabe | B, `PRV-CT-97` | Die Bestätigung ist gelöscht, die gesetzte Sperre bleibt | `approveBinding` behält die Bestätigung; `approveBinding` löscht die Sperre |
| Ablösung | B, `PRV-CT-97` | Die Ursachen beider Bindungen stehen an der Nachfolgerin, die Bestätigung nicht; an der abgelösten ist jede Operation `BINDING_NOT_ACTIVE` | Ursachen einer der beiden Bindungen gehen verloren; Bestätigung geht über |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Sollzustand je Ressource | einer freigegeben · Konflikt · priorisierte Schutzmaßnahme · Schutzmaßnahme mit ausstehendem erweiterndem Auftrag, mit und ohne Vollständigkeitsbeleg |
| Form der Schutzmaßnahme | Mitglied entfernen · `ABSENT` · `DISABLE`; je vorrangig mit Beleg · vorrangig ohne Beleg · nicht vorrangig (Z-01 bis Z-10, Z-28, Z-29) |
| Bedarf | mehrere · einer entfällt · letzter entfällt |
| Ausgang des Schreibaufrufs | bestätigt und gelesen · nur bestätigt · unbekannt · verspätet wirksam |
| Älterer Auftrag der Ressource | keiner · ausstehend · Schreibaufruf läuft · Ausgang unbekannt |
| Zielfähigkeit | Wiederholung sicher · nicht sicher |
| Umsetzung des Connectors in der Instanz | freigegebene · andere Identität oder Version · fehlt, je außer `iam` und für `iam` |
| Initialisierung | mit Restore-Angabe · ohne |
| `RestoreHold` der Fachdomäne | nicht umgesetzt · umgesetzt mit `NONE` · `ACTIVE` · `RETAINED` · `iam` minimal (`NONE`) |
| Operationen eines gemischten Auftrags je Stand von `RestoreHold` | alles zulässig · erlaubender Teil unzulässig; `NONE` (Z-30) · `ACTIVE` und `RETAINED` (Z-27) |
| Operationen eines Auftrags von `iam` | allein einschränkend · allein erlaubend · gemischt · allein andere Attribute |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED` · `RETIRED`; ohne Ablösung · Vorgängerin mit vorgelegter Nachfolgerin · Nachfolgerin nach einer · nach zwei Ablösungen |
| Offenes an der Ressource bei Ablösung oder Stilllegung | nichts · jede Art aus `SPEC-675` Nr. 7 b) (1); Klasse unverändert · geändert |
| Zuordnung der Zugangsdaten | noch nicht übergeben · fehlt · passt nicht · passt; seit dem letzten Aufruf unverändert · gewechselt · zurückgekehrt |
| Wirkung des Entfernens | einschränkend · erweiternd als Ganzes (`absenceGrants`) · erweiternd beim letzten Eintrag (`LAST`) · bei jedem (`ALWAYS`) |
| Gründe des Zurückhaltens | keiner · Restore-Sperre · gesetzte Sperre mit einer · mit mehreren Ursachen · Bestätigung fällig; einzeln und zusammen |
| Komposition | ohne IAM · mit IAM |

Messbefehl für den Bestand: `git ls-files iam/application/open-iam-provisioning | grep -c '\.kt$'` und `grep -rn
'open-iam' --include=*.kts blf | head`.

### Teil A — Lesart der minimalen Umsetzung für `iam` (Architect, vor dem Code)

Der Architect prüft gegen den Wortlaut und hält das Ergebnis vor dem ersten Code-Commit fest; verlangt eine Antwort eine
Präzisierung, steht sie mit Historie-Zeile in `spec/specification.md`:

1. Trägt `SPEC-674` Nr. 3 d) eine Umsetzung für `iam`, deren `state` `NONE` liefert, solange weder `RestartHold` noch
   `TargetPair.retainedHold` bestehen, oder verlangt der Satz „`ACTIVE` aus `RestartHold`, `RETAINED` aus
   `TargetPair.retainedHold`“ beide Quellen schon mit der ersten Umsetzung?
2. Erfüllt `split` nach `SPEC-674` Nr. 3 d) auf dem Auftrag nach `SPEC-451` (`restricting` nach `SPEC-137` Nr. 11 a),
   `permitting` nach `SPEC-988` Nr. 3) die Bedingung von `SPEC-677` Nr. 1 d) für die gemischten Aufträge von `iam`?
3. Hält der Zwischenstand `SPEC-680` Nr. 4 ein, wenn ein Restore mit Angabe für `iam` weder `ProvisioningRestoreLock`
   noch `RestartHold` setzt, bis slice-535 `RestartHold` nach `SPEC-988` Nr. 2 baut?

### Klassifikations- und Abnahmezellen nach slice-573

Der folgende Zustandsraum und die vollständigen Fallzellen tragen den Spezifikationsentwurf aus dem Spec-Slice
573 auf Grundlage des Lastenheft-Drafts 0.113.0. Der Spec-Slice
[slice-573](../done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md) vervollständigt ihn
auf dem
integrierten Stand von 559 und verankert die konkreten normierten Sätze, einzelnen Fallkennungen und Dateiträger
in §3 vor dem Start dieses Bau-Slice. Die Zellen ergänzen sämtliche bisher geplanten Fälle.

| Achse | Stände |
|---|---|
| Zielbestandsfakt | vorhanden eindeutig · bestätigt abwesend · nicht lesbar · widersprüchlich / nicht bestimmbar; Inventur vollständig · unvollständig |
| Verwaltung | innerhalb · eindeutig außerhalb · unbestimmbar |
| Identität und Eigentum | stabile Kennung passend · widersprüchlich · unbestimmbar; tragfähiger lokaler Beleg derselben Bindung · fehlt · anderer Bezug; eigene Marker · fehlende eigene Marker mit nachgewiesen nicht widersprechenden Merkmalen · widersprechende Merkmale · unbestimmbar; Markerunterstützung vorhanden · fehlt |
| Fachlicher Bedarf | vollständige Ermittlung mit Bedarf · letzter Bedarf entfällt · verbleibender Bedarf; unvollständige Ermittlung mit bzw. ohne nachgewiesenen lebenden Bedarf |
| Vorgang am Vollständigkeitsbeleg | die zehn Zeilen der Tabelle in `SPEC-676` Nr. 1 g), je für die Beispiel-Fachdomäne und `iam` |
| Entfernung | belegter Entzug von Inhalt · belegtes Deaktivieren · Löschen · gefolgerte Entfernung |
| Bisherige Einstufung | erster Abgleich · bestätigt · verwaist; aktuelle Schutzfakten tragen frühere Einstufung · ändern sie |
| Freigegebener Sollzustand | Anwesenheit · Abwesenheit; Operation und Felder freigegeben · fehlen oder liegen außerhalb des Umfangs |
| Behandlung | keine Freigabe · fachlich autorisierte und freigegebene Behandlung · ausdrücklich freigegebene Entfernung; individuelle generische Erstübernahme · individuelle IAM-Zuordnung · bereits freigegebene IAM-Automatik |
| Auftragsausgang / Beleg | bekannt · unbekannt; konkrete Wirkung belegbar · allgemeines Eigentum ohne Auftragsbezug · unbestimmbar |
| Garantien der sicheren Wiederaufnahme | nachgewiesener Idempotenzschlüssel · bedingtes Schreiben · `CONVERGENT_SET` · keine; tatsächliche Garantie passend zur Connector-Bindung · nicht nachgewiesen; Wirkungsfrist erreicht · offen; erneuter Istzustand entspricht Soll · weicht ab |

Die Entscheidungstabelle verknüpft die Achsen nach der Rangfolge aus
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a). Sie belegt
insbesondere die Paare der vorrangigen aktuellen Schutzfakten mit Bedarfsvollständigkeit und bisheriger
Einstufung, die Eigentums-/Identitätsfakten mit Verwaltungsgrenze und Markerfähigkeiten sowie Soll, Freigabe,
Auftragsbeleg und Wiederaufnahmegarantie. Bei vollständiger und unvollständiger Bestandsaufnahme gelten die
jeweils geschuldeten Beleggrenzen. Die Satztabelle ordnet jede Zelle auf dem finalen Normstand zu; bestehende
Zustands- und Vertragszellen werden weitergeführt.

**Planbasis für die regulären Testzellen:** Der Träger B ist der Bibliotheks-Unit-/Vertragslauf in `make test` mit
reiner Beispiel-Fachdomäne und kontrollierten, vertragskonformen Doubles. Träger I sind die geltenden IAM-Unit-,
Vertrags- und E2E-Fälle. Träger V sind die bereits geschuldeten Vertrags-/Signatur- und Qualitätsprüfungen.
Die konkreten Fallkennungen `PRV-CT-40` bis `PRV-CT-68` folgen den bereits festgelegten Fällen aus 559. Die
bestehenden `PRV-CT-01` bis `PRV-CT-39`, `PTC-CT-01` bis `PTC-CT-07` und regulären IAM-Fälle bleiben erhalten.
Zu jedem Fall ist der tatsächliche Ausgang angegeben:
Klassifikation, beobachtete Zielwirkung oder Schreibgrenze, Meldung, Sperre und Verifikation, soweit geschuldet.

| Kriterium des neuen Lastenhefts | Träger | Fallkennung | Regulärer Fall und Orakel |
|---|---|---|---|
| Happy Path (bestätigt) | B | `PRV-CT-40` | Eindeutig eigene stabile Ressource mit belegtem lebendem Bedarf: genau bestätigt, freigegebener Abgleich und vollständige Verifikation; ohne gültige Freigabe keine Zieländerung. |
| Boundary (ziel-fehlend) | B | `PRV-CT-41` | Nachgewiesene Zielabwesenheit und freigegebenes Anwesenheitssoll: ziel-fehlend, allein nach Freigabe eine Anlage und vollständige Verifikation; ohne Freigabe unverändert. |
| Negative (mehrdeutig) | B, I | `PRV-CT-42` | Nicht eindeutig bestimmbare aktuelle Identitäts-/Eigentumsfakten einschließlich tatsächlich beobachteter mehrerer passender Objekte: mehrdeutig, Situationsmeldung und Sperre, keine Zieländerung; keine neue Treffermengen-Form vorausgesetzt. Bei einem tatsächlich durch mehrdeutig gesperrten fachlich autorisierten Schutzauftrag werden zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik, fortbestehender Situationsbefund und maßgeblicher Auftragsausgang beobachtet. Entsprechende bestehende IAM-Mehrdeutigkeitsfälle behalten `MATCH_AMBIGUOUS` und Audit `QUARANTINED` ohne `lastErrorCode`. Ein zweiter Auftrag auf der deshalb gesperrten Ressource liest erneut: bei fortbestehender Mehrdeutigkeit derselbe Ausgang wie der erste, für `iam` `MATCH_AMBIGUOUS` und nicht `WRITE_LOCKED`; bei eindeutigem Befund endet die Situationssperre, und er läuft. |
| Negative (fremd) | B | `PRV-CT-43` | Eindeutig bestimmter Fremdtreffer ohne freigegebene Übernahme: fremd, gemeldet, unverändert. |
| Boundary (außerhalb-der-Verwaltung) | B, I | `PRV-CT-44` | Aktuell eindeutig außerhalb liegender, zuvor verwalteter Bestand: außerhalb-der-Verwaltung, Meldung, keine Übernahme oder Zieländerung. Regulärer IAM-Geltungsbereichsverstoß: `SCOPE_VIOLATION`, `CONNECTOR_PERMANENT_FAILURE`, Audit `PERMANENT_FAILURE` und keine Wiederaufnahme, ohne Zieländerung. Bei fachlich autorisierter dadurch unzulässiger Schutzwirkung zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; konkreter Auftragsausgang bleibt. |
| Boundary (verwaist, geteilte Ressource) | B | `PRV-CT-45` | Einer von mehreren Bedarfen entfällt: Ressource bleibt mit dem aus den übrigen Bedarfen abgeleiteten Soll erhalten. |
| Boundary (verwaist, letzter Bedarf) | B | `PRV-CT-46` | Vollständiger letzter Bedarfsentfall bei vorhandenem eigenem Objekt: verwaist und gemeldet unabhängig von RETAIN/DISABLE/REMOVE. Bei REMOVE ohne autorisierte Löschvorgabe oder Löschfreigabe bleibt die Ressource erhalten, `REMOVAL_NOT_AUTHORIZED`; bei RETAIN und DISABLE entsteht dieser Code nicht; erlaubte Behandlung wird auditiert. |
| Boundary (unvollständige Bestandsaufnahme) | B | `PRV-CT-47` | Unvollständige Bestandsinformationen liefern weder Verwaist- noch Abwesenheitsbeleg; keine darauf gestützte Entfernung. |
| Boundary (unvollständige Bedarfsermittlung) | B, I | `PRV-CT-48` | Jede Zeile der Tabelle nach SPEC-676 Nr. 1 g), je für die Beispiel-Fachdomäne und für `iam`: Beleg, Auftrag und Zielwirkung wie dort. Beispiel-Fachdomäne: Ermittlung aus dem eigenen regulären Bestand mit mehreren lebenden Quellen über die gebundenen Aufrufstellen derselben `record`-Signatur; leere Tabelle, abweichende Menge, Rollback, einzelne reguläre Änderung und unvollständige Seitenlesung begründen keinen Beleg. Die unvollständige Ermittlung einer Ressource lässt eine zweite belegt, deren Entfernung läuft. Ohne Beleg wird die gefolgerte Entfernung zurückgehalten, gemeldet und nach der Nachermittlung ausgeführt; ein vorher belegter Entzug eines Mitglieds läuft auf der bestätigten Ressource. Ohne Vollständigkeitsbeleg endet das Löschen einer bestätigten Ressource mit `REMOVAL_NOT_AUTHORIZED`, ohne belegten lebenden Bedarf jeder Auftrag mit `WRITE_LOCKED`, beide in `QUARANTINED`. Erweiterungssperre ohne Beleg: `ADD_MEMBER` für X und für Y stehen aus, eine Schutzmaßnahme gegen X, die unter den geführten Bedarfen als einzige die höchste `priority` trägt, wird erfasst; der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, der Fake-Connector zeichnet kein `ADD_MEMBER` auf, ein belegter Entzug von Z läuft, `PROTECTIVE_MEASURE_BLOCKED` ist gemeldet; ebenso nach einem Restore dieses Stands, auch nach Freigabe der Restore-Sperre. Mit der Nachermittlung läuft zuerst der Entzug von X; Y folgt danach, wenn kein lebender Bedarf X verlangt, sonst bleibt es gesperrt. Entfällt ohne Schutzmaßnahme der letzte geführte Bedarf für ein noch ausstehendes Mitglied, wird es nicht hinzugefügt. Restore mit Angabe: offener Entzug des Sicherungsstands sofort, ohne Aufbau. `iam`: Auftrag von vor dem Upgrade, `DISABLED` und Entzug einer Zuordnung laufen als bestätigt; eine gescheiterte Neuableitung erzeugt keine Entfernung und hemmt den vorhandenen Auftrag nicht; das Einschränkungsprotokoll erzeugt einen neuen Auftrag. Erstabgleich, zuvor bestätigt und zuvor verwaist ohne Beleg, jeweils mit und ohne lebenden Bedarf: bestätigt bei lebendem Bedarf, sonst mehrdeutig, gesperrt und gemeldet. Eine dadurch gesperrte autorisierte Schutzmaßnahme hat zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. |
| Negative (aktuelle Schutzfakten) | B | `PRV-CT-49` | Vorrang aktueller Unlesbarkeit, Widersprüche, eindeutig fremden Bestands und eindeutiger Verwaltungsgrenze vor früher bestätigt, bei unvollständigem Bedarf. Jede aktuelle Schutzsituation hat ihre Meldungs- und Schreibfolge. Fremdtreffer außerhalb erhält außerhalb-der-Verwaltung. |
| Boundary (Zielabwesenheit und letzter Bedarf) | B | `PRV-CT-50` | Nachgewiesene Abwesenheit mit entfallenem letztem Bedarf und freigegebenem Abwesenheitssoll: ziel-fehlend, Soll erfüllt, keine Zieländerung. |
| Boundary (gewünschte Abwesenheit) | B | `PRV-CT-51` | Ziel bereits abwesend und Abwesenheit Soll: erfüllt ohne Schreibzugriff. |
| Boundary (Wiederaufnahme mit Eigentumsbeleg des Auftrags) | B | `PRV-CT-52` | Tatsächlich belegbare Wirkung des konkreten ursprünglichen Aufrufs bei unbekanntem Ausgang: vollständige Sollverifikation statt erneuter Anlage; allgemeines Eigentum ohne Auftragsbezug allein genügt nicht. |
| Negative (unbestimmbarer Auftragsbeleg) | B | `PRV-CT-53` | Nur allgemeiner Eigentumsbeleg ohne Zuordnung zur konkreten Wirkung: unbekannter Ausgang bleibt. Sichere Fortsetzung nur nach gebundenem Nachweis, andernfalls Sperre oder Quarantäne; erwartete Werte allein reichen nicht. |
| Negative (Wiederholung ohne Nachweis) | B | `PRV-CT-54` | Keine nachgewiesene Wiederaufnahmegarantie: gesperrt oder quarantänisiert, keine Wiederholung allein aufgrund Schlüsselgleichheit/Zeitablauf; autorisierte auditierte Entscheidung allein unter geltenden Schutzgrenzen. |
| Boundary (Idempotenzschlüssel) | B | `PRV-CT-55` | Garantierter idempotenter Wiederaufnahmevertrag einschließlich verspäteter Wirkung: eine fachliche Wirkung und tatsächlich feststellbares Ergebnis. |
| Boundary (bedingtes Schreiben) | B | `PRV-CT-56` | Nachgewiesener bedingter Wiederaufnahmevertrag: Bedingungsausgang und Zielzustand verifiziert, keine zweite fachliche Wirkung. |
| Boundary (CONVERGENT_SET) | B | `PRV-CT-57` | Nach nachgewiesener Wirkungsfrist erneut lesen; Ist gleich Soll: verifizieren; Ist abweichend: unter geltenden Schreibprüfungen fortsetzen. Vor Frist gilt der Schutzvertrag. |
| Boundary (Erstübernahme) | B, I | `PRV-CT-58` | Tatsächliche individuelle Vorschau und konkrete autoritative Freigabe im fachdomäneneigenen Bestand, gebundener `adopt`-Aufruf über dieselbe Driving-Port-Form und tatsächliche Auftragsaufnahme über den vorhandenen fachdomäneneigenen `OrderStore`. Geprüft werden identischer stabiler Ressourcen-/Zielbezug, freigegebene `managedFields`/`managedMembers`, Soll-/Bindungsrevision und sämtliche tatsächlichen Schreiboperationen samt Feldwerten und Mitgliederwirkungen. Unterstützte freigegebene Marker plus notwendige Änderungen in derselben Übernahmeoperation, vollständige Verifikation und Neuklassifikation; offene/unbekannte Übernahme liefert keinen erfolgreichen ADOPTED-Beleg, Wiederaufnahme erzeugt keine zweite Absicht. Je einzeln fehlender/abweichender konkreter Freigabebeleg für Zielidentität, Mandanten-/Bindungsbezug, verwalteten Feld- bzw. Mitgliederumfang, Sollversion, konkreten Feldwert oder Mitgliedsentfernung lässt trotz sonst passenden erlaubten Bedingungen Aufnahme/Versand aus; tatsächliche autoritative Entscheidung, Auftragsspeicher, Zielwirkung und erneute Freigabe werden am regulären Pfad beobachtet. Auch entzogenes Freigaberecht nach Aufnahme verhindert den nächsten Versand. |
| Boundary (bereits freigegebene automatische IAM-Erstübernahme) | I | `PRV-CT-59` | Vorab freigegebene IAM-Automatik bei neuem zulässigem Fall: reguläre Felddifferenz und Verifikation ohne zusätzliche individuelle Vorschau/Freigabe; vorhandene IAM-Ausschlüsse und Abweisungen bleiben. |
| Negative (Erstübernahme ohne Freigabe) | B, I | `PRV-CT-60` | Eindeutiger Fremdtreffer mit fremden Merkmalen, ohne lokalen Beleg und ohne Freigabe: fremd, gemeldet, unverändert. Widersprechende fremde Merkmale verhindern auch eine sonst freigegebene Übernahme. IAMs tatsächliche unzulässige Erstübernahme bzw. Änderung fremden Bestands behält `SCOPE_VIOLATION`, `CONNECTOR_PERMANENT_FAILURE`, Audit `PERMANENT_FAILURE` und Wiederaufnahmeausschluss. Rein lesender IAM-Fremdbestand, zulässige Sonderfälle und vorher geltende Zielgrenzen halten ihre bisherigen Ergebnisse. Bei fachlich autorisierter dadurch unzulässiger Schutzwirkung zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; konkreter Auftragsausgang bleibt. |
| Boundary (Zuordnung ohne Treffermenge) | B | `PRV-CT-61` | Eindeutige belegbare Zuordnung mit lebendem Bedarf auch ohne Treffermenge: bestätigt; Klassifikation aus vorhandenem Eingang ohne Zusatzabfrage. |
| Negative (nicht lesbar und nicht klassifizierbar) | B, I | `PRV-CT-62` | Nicht-Lesbarkeit oder nicht eindeutig bestimmbare Information: mehrdeutig, Sperre, Meldung, unverändert. Beim dadurch verhinderten fachlich autorisierten Schutzauftrag zusätzlich beobachtete `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik, konkreter Auftragsausgang bleibt. Regulärer IAM-Lesefehler liefert seinen bisherigen temporären/dauerhaften Fehler und dessen Auftragsfolge, kein erfundener mehrdeutiger Treffer und kein UNKNOWN nach rein lesender Operation. |
| Boundary (Merkmalsnachzug) | B | `PRV-CT-63` | Stabiler lokaler Eigentumsbeleg, nachweislich fehlende eigene/keine widersprechende fremde Marker, lebender Bedarf: bestätigt; nur unterstützte und freigegebene Marker werden im selben Auftrag nachgezogen und dokumentiert. Unverwaltete Felder unverändert. |
| Boundary (ohne Markerunterstützung) | B | `PRV-CT-64` | Eindeutig identifizierte Ressource mit lebendem Bedarf und tragfähigem lokalem Eigentumsbeleg ohne Markerunterstützung: bestätigt, kein Merkmalsnachzug geschuldet. |
| Negative (unbestimmbare Markersemantik) | B | `PRV-CT-65` | Tatsächlich vorhandene Markerangabe bei lokaler Identitätsbindung unterscheidet fehlende und widersprechende Fakten nicht: mehrdeutig, Sperre und Meldung, unverändert. Keine zusätzliche Capability im Fake. |
| Negative (widersprechende Fremdmerkmale) | B | `PRV-CT-66` | Widersprechende Fremdmerkmale trotz lokalem Beleg: mehrdeutig, gesperrt, gemeldet, unverändert. |
| Boundary (gemeinsame Bibliothek und Dokumentation) | B | `PRV-CT-67` | Je Situation gültige und negative Fälle am regulären Ablauf, genau eine Situation, alle sechs dokumentierten Mindestaktionen, Meldung, Sperre und Zielwirkung beobachtet. Klassifikationsfunktion ohne zusätzlichen Connector-Aufruf/Netz; Eigentum, Wiederaufnahme und letzter bzw. unvollständig ermittelter Bedarf separat geprüft. |
| Negative (Portgrenze und Kundenlogik) | B, V | `PRV-CT-68` | Unveränderte bestehende öffentliche Port-/Connector-Verträge, zugehörige Vertrags- und Signaturprüfungen; kein ausführbarer Korrelations-/Hook-Pfad und reguläre Abweisung ausführbarer Kundenlogik. |

**Bau-Zellen zum Vollständigkeitsbeleg und zur Situationssperre** (`PRV-CT-05`, `PRV-CT-19`, `PRV-CT-42`, `PRV-CT-48`):

| Stelle | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|
| `SPEC-676` Nr. 1 a), g) Zeilen 1, 3, 4 | Beleg allein nach Aufbau oder Nachermittlung mit übereinstimmender Menge; Zurückgehaltenes danach mit neuer `desiredVersion` ausgeführt | Vergleich der Mengen entfällt; Neuableitung nach dem Beleg entfällt |
| `SPEC-676` Nr. 1 b), Zeile 5 | Reguläre Änderung erhält den Beleg und stellt keinen her | Reguläre Aufrufstelle setzt den Beleg |
| `SPEC-676` Nr. 1 c), Zeilen 6 und 7 | Genannte Ressourcen verlieren den Beleg, eine unbeteiligte behält Beleg und Entfernung; ohne Nennung verlieren ihn alle | Der Beleg entfällt stets für die ganze Fachdomäne; Aufruf ohne Nennung bleibt ohne Wirkung |
| `SPEC-676` Nr. 1 d), Zeilen 2, 8, 9, 10, `SPEC-680` Nr. 2 | Nach Restore mit Angabe läuft der Entzug des Sicherungsstands vor jedem Aufbau; Rollback ändert nichts | `applyRestore` setzt die Belege zurück |
| `SPEC-676` Nr. 1 e) | Gefolgerte Entfernung ohne Auftrag und gemeldet; belegter Entzug eines Mitglieds läuft bei später fehlendem Beleg; das Löschen endet mit `REMOVAL_NOT_AUTHORIZED`, bei mehrdeutig mit `WRITE_LOCKED`; Schutzmaßnahme ohne Beleg ohne Auftrag mit `PROTECTIVE_MEASURE_BLOCKED` | Entfall ohne Beleg erzeugt einen Auftrag; belegter Entzug wird mitgesperrt; Löschen prüft den Beleg nicht; Löschen auf der bestätigten Ressource endet mit `WRITE_LOCKED` |
| `SPEC-676` Nr. 1 e) (1) | Ausstehendes Mitglied ohne weiteren geführten Bedarf wird ohne Beleg nicht hinzugefügt | Zurückgehaltener Inhalt gilt als verlangt und wird hinzugefügt |
| `SPEC-676` Nr. 3 a) (1), b), c), `SPEC-677` Nr. 1 (`PRV-CT-19`) | Mit Beleg: ausstehendes `ADD_MEMBER` für X und Y endet `DISCARDED` mit `ORDER_SUPERSEDED`; am Fake-Connector allein der Entzug von X, Y erst nach Ende des Widerspruchs | Schutzmaßnahme neben widersprechendem Bedarf gilt nicht als Konflikt; Sperre endet mit dem verifizierten Entzug |
| `SPEC-676` Nr. 1 e) (4), Nr. 3 a) (2), b) (`PRV-CT-48`) | Ohne Beleg: kein `ADD_MEMBER` am Fake-Connector, weder für X noch für Y; belegter Entzug von Z läuft; `PROTECTIVE_MEASURE_BLOCKED` gemeldet | Erfassen erhöht `desiredVersion` nicht; erweiternder Auftrag entsteht trotz zurückgehaltener Maßnahme; Sperre hält auch den belegten Entzug auf |
| `SPEC-676` Nr. 3 c), d) (`PRV-CT-48`) | Restore und Freigabe der Restore-Sperre lassen die Sperre bestehen; nach der Nachermittlung zuerst der Entzug von X, dann Y, wenn kein Bedarf X verlangt | `ProvisioningRestorePort.release` hebt die Erweiterungssperre auf; Beleg allein beendet sie trotz widersprechenden Bedarfs |
| `SPEC-676` Nr. 1 f), Anschluss `iam` | Auftrag von vor dem Upgrade, `DISABLED`, Entzug nach Restore und nach Einschränkungsprotokoll laufen als bestätigt; gescheiterte Neuableitung ohne Entfernung | Für `iam` wird ein Aufbau verlangt; `DISABLED` zählt nicht als lebender Bedarf |
| `SPEC-677` Nr. 1 e) (`PRV-CT-05`) | `ADD_MEMBER` für X gesendet, Wirkung und Antwort am Fake-Connector zurückgehalten: Der jüngere Entzug von X ruft bis zur Antwort nichts auf und endet nicht `VERIFIED`, bevor der ältere Auftrag abgeschlossen ist; danach fehlt X im Ziel | Die Prüfung auf ältere Aufträge in `IN_PROGRESS` und `RECONCILING` entfällt: Der Entzug liest X als abwesend und endet `VERIFIED`, danach wirkt `ADD_MEMBER` |
| `SPEC-677` Nr. 2 d), e) (1) | Zweiter Auftrag liest erneut und endet für `iam` mit `MATCH_AMBIGUOUS`, nach Aufklärung läuft er | Gespeicherte Situationssperre weist vor dem Lesen mit `WRITE_LOCKED` ab |

**Ergänzende Bau-Zellen zu `SPEC-676` Nr. 3 und `SPEC-677` Nr. 1 e), Nr. 2 e).** Träger B und I wie in der Planbasis;
der genannte Fall trägt die Zelle als Teilfall. Beobachtet wird, was der Fake-Connector bzw. das IAM-Ziel aufzeichnet,
dazu Auftrag, Bestand und Meldung. Die Zuordnung Satz zu Zelle steht in §3 von 573.

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|---|---|
| Z-01 | `SPEC-676` Nr. 3 Absatz 1, b) letzter Satz | B, `PRV-CT-19` | Vorrangige Schutzmaßnahme gegen X mit Beleg, daneben zwei Bedarfe mit ungleichem `EXCLUSIVE`-Wert für ein Feld und ein belegter Entzug von Z: Der Fake-Connector zeichnet allein den Entzug von X auf; Feld und Z bleiben bis zur Auflösung unverändert, `PROVISIONING_CONFLICT` ist gemeldet | Konfliktsperre hält auch die vorrangige Maßnahme auf; Maßnahme gibt die übrigen Änderungen der Ressource frei |
| Z-02 | `SPEC-676` Nr. 3 Absatz 2 (nicht vorrangig) | B, `PRV-CT-19` | Schutzmaßnahme gegen X neben einem Bedarf, der X verlangt, je mit niedrigerer und mit gleicher höchster `priority`: kein Schreibaufruf, X bleibt im Ziel, `PROVISIONING_CONFLICT` und `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; verlangt danach kein Bedarf X mehr, läuft der Entzug | Gleichstand zählt als Vorrang; verlangtes Mitglied gegen dessen Entfernen gilt nicht als Konflikt; Sicherheitsmeldung entfällt |
| Z-03 | `SPEC-676` Nr. 3 Absatz 1 (Schreibsperre) | B, `PRV-CT-19` | Unbekannter Ausgang eines früheren Aufrufs, danach vorrangige Schutzmaßnahme: kein Schreibaufruf, `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; nach dem Nachweis sicherer Fortsetzung läuft der Entzug | Maßnahme umgeht die Schreibsperre; Meldung entfällt |
| Z-04 | `SPEC-676` Nr. 3 a) letzter Satz | B, `PRV-CT-19` | Entzug von X ist `VERIFIED`, die Maßnahme lebt; ein neuer Bedarf verlangt X und Y: Die Sperre beginnt mit dessen Transaktion, kein `ADD_MEMBER` für X oder Y, `PROVISIONING_CONFLICT` gemeldet | Sperre wird allein beim Erfassen der Maßnahme geprüft |
| Z-05 | `SPEC-676` Nr. 3 a) (2) | B, `PRV-CT-48` | Ohne Beleg verlangt kein geführter Bedarf X, einer verlangt Y: Nach der Schutzmaßnahme gegen X wird auch Y nicht hinzugefügt | Sperre verlangt einen bekannten widersprechenden Bedarf |
| Z-06 | `SPEC-676` Nr. 3 b), `SPEC-677` Nr. 1 (neutral) | B, `PRV-CT-19` und `PRV-CT-48` | In beiden Fällen nach a): Ein ausstehender neutraler Auftrag (Feld ohne `grants`) endet `DISCARDED` mit `ORDER_SUPERSEDED`; weder er noch eine neue Änderung des Felds noch `RESTORE` einer Abweichung des Felds führt zu einem Schreibaufruf; nach Ende der Sperre wird der geltende Wert geschrieben | Sperre erfasst allein `EXTENDING`; der Weg über `DriftHandler` prüft die Sperre nicht |
| Z-07 | `SPEC-676` Nr. 3 b) (offener belegter Entzug) | B, `PRV-CT-19` und `PRV-CT-48` | Der überholte Auftrag trägt einen belegten, noch nicht gesendeten Entzug von Z: Ein neuer einschränkender Auftrag entzieht Z während der Sperre, Z fehlt danach im Ziel | Entzug geht mit dem überholten Auftrag verloren |
| Z-08 | `SPEC-676` Nr. 3 c) (ausdrücklicher Entfall) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt X und Y, die Fachdomäne nennt die Maßnahme in `removed`, je mit und ohne Beleg: Die Sperre endet in dieser Transaktion mit neuer `desiredVersion`, X und Y werden hinzugefügt, das neutrale Feld wird geschrieben. Gegenproben: Eine Erfassung, die die Maßnahme nur nicht nennt, beendet die Sperre nicht; bleibt ein Konflikt nach Nr. 2, folgt kein Schreibaufruf | Sperre endet allein mit dem Beleg; nicht genannte Maßnahme gilt als entfallen; Ende der Sperre hebt auch die Konfliktsperre auf |
| Z-09 | `SPEC-676` Nr. 3 c) letzter Satz | B, `PRV-CT-19` | Vorgestellte Uhr, neu gestarteter Worker, `RESUME` und `DISCARD` eines Auftrags der Ressource: Die Sperre besteht fort, kein erweiternder Schreibaufruf | Sperre steht nur im Arbeitsspeicher; `decide` hebt sie auf; Sperre trägt eine Frist |
| Z-10 | `SPEC-676` Nr. 3 d) (Ablage) | B, `PRV-CT-48` | Der Sicherungsstand kennt die Maßnahme nicht, `ADD_MEMBER` für X steht darin aus; die Fachdomäne wendet die Maßnahme aus der Ablage erneut an: Die Sperre beginnt, X wird auch nach Freigabe der Restore-Sperre nicht hinzugefügt | Erneutes Anwenden erfasst die Maßnahme, ohne die Sperre zu setzen |
| Z-11 | `SPEC-676` Nr. 3 d) letzter Satz | I, `PRV-CT-48` | Einschränkung und danach eine erlaubende Änderung desselben Paars: Der erlaubende Auftrag entsteht und läuft, der Bestand führt keine Erweiterungssperre | Bibliothek setzt die Sperre auch für `iam` |
| Z-12 | `SPEC-677` Nr. 1 e) (`RECONCILING`, jede Art) | B, `PRV-CT-05` | Der ältere Auftrag steht nach bekanntem Ausgang wegen abweichenden Istzustands in `RECONCILING`: Ein jüngerer einschränkender, erweiternder und neutraler Auftrag ruft je nichts auf, bis der ältere den Zustand verlässt | Prüfung nennt allein `IN_PROGRESS`; Prüfung gilt allein für `RESTRICTING` |
| Z-13 | `SPEC-677` Nr. 1 e) (überholter Auftrag) | B, `PRV-CT-05` | Älterer Auftrag mit zwei Schreibaufrufen, der jüngere entsteht während des ersten: Der zweite wird nicht gesendet. Der ältere endet `DISCARDED`, nie `VERIFIED`, auch wenn er nur einen Schreibaufruf hat | Aktualität wird allein zu Beginn des Versuchs geprüft; überholter Auftrag verifiziert noch und endet `VERIFIED` |
| Z-14 | `SPEC-677` Nr. 1 e) (abgelaufene Lease) | B, `PRV-CT-05` | Lease des älteren läuft ab, während sein Aufruf ohne Antwort ist: Die Ressource trägt die Schreibsperre nach Nr. 3, der jüngere Entzug schreibt nicht; ist er eine Schutzmaßnahme, wird `PROTECTIVE_MEASURE_BLOCKED` gemeldet | Ablauf der Lease gibt den jüngeren Auftrag ohne Schreibsperre frei |
| Z-15 | `SPEC-677` Nr. 1 e) (andere Zustände) | B, `PRV-CT-05` | Älterer Auftrag je in `PENDING`, `RETRYABLE` mit laufendem Backoff, `HELD` und `QUARANTINED`, je ohne unbekannten Ausgang: Der jüngere Entzug läuft ohne Vorstellen der Uhr | Jeder nicht abgeschlossene ältere Auftrag hält den jüngeren auf |
| Z-16 | `SPEC-677` Nr. 1 e) (Warten) | B, `PRV-CT-05` | Während des Wartens bleiben `attempts` und `code` des jüngeren unverändert, es entsteht keine Abweisung im Audit und keine Meldung `PROTECTIVE_MEASURE_BLOCKED` | Warten endet als `RETRYABLE` mit gezähltem Versuch oder meldet die Maßnahme als gesperrt |
| Z-17 | `SPEC-677` Nr. 1 e) letzter Satz | I, `LC-E2E-014`, `IDN-E2E-011` und Fall im IAM-Vertragslauf | Reihenfolge je Paar nach `SPEC-225` Nr. 3, auch über die Bibliothek: Ein Löschauftrag vor einer Reaktivierung läuft zu Ende, der jüngere beginnt danach | Regel e) ersetzt `SPEC-225` Nr. 3 d): Der Löschauftrag endet `DISCARDED` |
| Z-18 | `SPEC-677` Nr. 2 e) Absatz 1 | B, `PRV-CT-13`, `PRV-CT-42` bis `PRV-CT-44`, `PRV-CT-67` | Der Vorab-Abgleich liefert die Fakten, jede Situation erzwingt ihre Mindestaktion. Mehrdeutig endet mit `WRITE_LOCKED`, fremd mit `OWNERSHIP_MISSING`, außerhalb-der-Verwaltung mit `FIELD_NOT_MANAGED`, je `QUARANTINED` mit Situationsbefund, Meldung und ohne Schreibaufruf | Codes von fremd und außerhalb-der-Verwaltung vertauscht; Mindestaktion wird nur gemeldet, der Schreibaufruf folgt |
| Z-19 | `SPEC-677` Nr. 2 e) (`DELETE`) | B, `PRV-CT-09`, `PRV-CT-13`, `PRV-CT-22`, `PRV-CT-46` | Löschen mit Beleg und Löschfreigabe, je einzeln ohne freigegebene Operation, ohne Fähigkeit und ohne Eigentum: `OPERATION_NOT_RELEASED`, `CAPABILITY_MISSING`, `OWNERSHIP_MISSING`; allein ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`; je `QUARANTINED` | Jede Abweisung eines `DELETE` endet mit `REMOVAL_NOT_AUTHORIZED` |
| Z-20 | `SPEC-677` Nr. 2 e) (3) (unbestimmbar) | I, `PRV-CT-62` | Nicht sicher bestimmbare Eigentumsfakten ohne mehrdeutigen Treffer und ohne Lesefehler: keine Zieländerung, Ressource gesperrt und gemeldet, Auftrag `RETRYABLE` mit `WRITE_LOCKED`; nach der regulären Wiederholungsgrenze `QUARANTINED` mit `RETRIES_EXHAUSTED`; werden die Fakten vorher bestimmbar, läuft er | Ausgang ist `MATCH_AMBIGUOUS` oder sofort `QUARANTINED`; `WRITE_LOCKED` wird Ursachencode der Quarantäne; Auftrag wird ohne Grenze wiederholt |
| Z-21 | `SPEC-677` Nr. 2 e) (2) und (3) (IAM-Ursachen) | I, `PRV-CT-44`, `PRV-CT-59`, `PRV-CT-60`, `PRV-CT-62` | `PRIVILEGE_EXCEEDED`, `BINDING_VIOLATION` und `SCOPE_VIOLATION` behalten Ursache und Folge, bei `SCOPE_VIOLATION` ohne Wiederaufnahme; fremd und außerhalb-der-Verwaltung sind im Befund unterscheidbar; temporärer Lesefehler vor dem ersten Schreiben endet `RETRYABLE`, dauerhafter `QUARANTINED`, keiner in `RECONCILING`; lesender Fremdbestand, der Abschluss nach `SPEC-450` Nr. 2 g) (1) und die automatische Erstübernahme bleiben | Situationscode ersetzt die IAM-Ursache; Lesefehler führt nach `RECONCILING`; Wiederaufnahme nach `SCOPE_VIOLATION` gelingt |
| Z-22 | `SPEC-677` Nr. 2 e) (Aufklärung) | B, I, `PRV-CT-42`, `PRV-CT-53` | Ressource mit mehrdeutigem Befund und zugleich Schreibsperre wegen unbekannten Ausgangs: Ein eindeutiger Befund beendet allein die Situationssperre, kein Schreibaufruf bis zum Nachweis nach Nr. 3 | Eindeutiger Befund hebt jede Sperre der Ressource auf |
| Z-23 | `SPEC-677` Nr. 2 e) (ohne eigenes Zielobjekt) | B, I, `PRV-CT-41`, `PRV-CT-43`, `PRV-CT-47`, `PRV-CT-58` | Schreiben ohne nachgewiesenes eigenes Zielobjekt allein bei belegter Abwesenheit mit freigegebener Anlage und bei freigegebener Erstübernahme; nicht lesbares Ziel, unvollständiger Bestand und Fremdtreffer ohne Freigabe: kein `CREATE`, keine Änderung | Nicht lesbar zählt als abwesend; Erstübernahme läuft ohne Freigabe |
| Z-24 | `SPEC-677` Nr. 2 e) (gewünschte Abwesenheit) | B, `PRV-CT-50`, `PRV-CT-51` | Ziel abwesend und Abwesenheit freigegeben: kein Schreibaufruf, `VERIFIED` erst nach dem Lesen. Mit offenem unbekanntem Ausgang einer früheren Anlage: nicht `VERIFIED`, Schreibsperre bleibt | Abwesenheit erfüllt das Soll trotz offenen unbekannten Ausgangs; `VERIFIED` ohne Lesen |
| Z-25 | `SPEC-677` Nr. 2 e) (Bindung des Befunds) | B, `PRV-CT-21`, `PRV-CT-38`, `PRV-CT-39` | Zwischen Vorab-Abgleich und Versand ändert sich der Bindungs- oder Eigentumsstand erkennbar: Vor dem Versand liest der Auftrag erneut und entscheidet nach dem neuen Befund; die übrigen Prüfungen laufen je Schreibaufruf | Befund des ersten Lesens gilt für den ganzen Auftrag |
| Z-26 | `SPEC-677` Nr. 2 e) (Sicherheitsmeldung), `SPEC-676` Nr. 3 Absatz 1 | B, I, `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60`, `PRV-CT-62` | Autorisierte Schutzmaßnahme, gesperrt durch mehrdeutig, fremd, außerhalb-der-Verwaltung oder fehlenden Beleg, auch bei schon bestehender Situationssperre: `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik neben unverändertem Situationsbefund und Auftragscode; ohne Auftrag allein die Meldung | Meldung nur beim ersten Befund; Meldung ersetzt den Auftragscode; einer der drei Wege fehlt |
| Z-27 | `SPEC-677` Nr. 2 e) letzter Satz, Nr. 2 f) | B, `PRV-CT-25`, `PRV-CT-26` | Der erlaubenden Operation fehlt die Fähigkeit, der Entzug ist zulässig. Getrennte Aufträge: Der Entzug läuft und ist `VERIFIED`. Gemischter Auftrag der Test-Fachdomäne mit `RestoreHold` unter Sperre: Entzug gesendet und verifiziert, danach `HELD` | Prüfungen a) bis e) werten vor dem Entzug den ganzen Auftrag |
| Z-28 | `SPEC-676` Nr. 3 (Form `ABSENT`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die Ressource, eine Schutzmaßnahme verlangt `ABSENT`. (1) Vorrangig, mit Beleg, `DELETE` freigegeben und Löschfreigabe erteilt, eigene Ressource vorhanden: Der Fake-Connector zeichnet allein `DELETE` auf, `PROVISIONING_CONFLICT` ist gemeldet. (2) Vorrangig, mit Beleg, Ressource nachgewiesen abwesend, `CREATE` steht aus: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, kein `CREATE`, auch nicht aus `RESTORE` einer Abweichung. (3) Wie (1) ohne Löschfreigabe: `REMOVAL_NOT_AUTHORIZED`, kein `DELETE`; die Sperre besteht fort. (4) Ohne Beleg, je mit vorhandener und mit abwesender Ressource: weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. (5) Nicht vorrangig: Konfliktsperre, weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt in (2) das `CREATE` | Sperre vergleicht allein Mitglieder: `CREATE` läuft neben der Maßnahme; Vorrang der Maßnahme ersetzt die Löschfreigabe |
| Z-29 | `SPEC-676` Nr. 3 (Form `DISABLE`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die aktive Ressource, `ENABLE` steht aus, eine Schutzmaßnahme verlangt `DISABLE`. Vorrangig mit Beleg: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`; der Fake-Connector zeichnet allein `DISABLE` auf, wenn die Ressource aktiv ist, und kein `ENABLE`, auch nicht aus `RESTORE` einer Abweichung oder nach dem verifizierten `DISABLE`. Ohne Beleg: weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Nicht vorrangig: Konfliktsperre, weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt das `ENABLE`. Die Form, in der ein Bedarf `DISABLE` verlangt, steht vor dem Bau fest (§4) | Sperre vergleicht allein Mitglieder und Vorhandensein: `ENABLE` läuft neben der Maßnahme |
| Z-30 | `SPEC-677` Nr. 2 Satz 1, e) letzter Satz und f), Nr. 4 (gemischter Auftrag bei `NONE`) | B, `PRV-CT-26`; I, `PROV-E2E-019` und Fall im IAM-Vertragslauf | Gemischter Auftrag einer Fachdomäne mit `RestoreHold`, `state` ist `NONE`. (1) Alles zulässig: Beide Teile werden gesendet, der Auftrag wird nie `HELD` und endet `VERIFIED` nach dem Lesen des ganzen Solls. (2) Der erlaubenden Operation fehlt die Fähigkeit: Der Entzug wird gesendet und durch Lesen verifiziert, die erlaubende Operation nicht gesendet; der Auftrag endet `QUARANTINED` mit `CAPABILITY_MISSING`, nie `VERIFIED` und nie `HELD`. Für `iam` gelten in beiden Fällen Reihenfolge und Ausgang nach `SPEC-137` Nr. 11 a) bis c). Die Sendereihenfolge der beiden Teile außerhalb von `iam` legt die Spezifikation bei `NONE` nicht fest; der Fall prüft sie nicht | Prüfungen werten den ganzen Auftrag und halten den Entzug auf; der Auftrag geht bei `NONE` nach `HELD`; verifizierter Entzug meldet den ganzen Auftrag als `VERIFIED` |

**Konkrete Dateiträger dieser Fallzellen** (geplante Dateien; die Bauform folgt der tatsächlichen Modulstruktur):

| Komponente / Dateipfad | Norm- und Prüfform |
|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/SituationClassification.kt` | Interne vollständige Entscheidungstabelle und tatsächliche Marker-/Bedarfsfakten nach SPEC-675 Nr. 6. Keine öffentliche neue Portform. <!-- d-check:ignore --> |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` | Verbindliche reguläre Mindestaktion, aktuelle Bindung und Freigabe, Vorab-Abgleich und Verifikation; Wiederaufnahme mit tatsächlich gebundenem Aufrufbeleg. <!-- d-check:ignore --> |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ResourceOwnership.kt` | Interner stabiler Identitäts-/Eigentumsbeleg, Umfang, tatsächliche Übernahmeabsicht und Abschluss; keine Änderung von `Ownership`. <!-- d-check:ignore --> |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` | Tatsächliche autoritative Bedarfsermittlung und private bereits bestehende Recorder-Portform je gebundener Erfassungsaufgabe; transaktionaler Vollständigkeitsbeleg und konservative Behandlung unvollständiger Ermittlung. <!-- d-check:ignore --> |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DomainInventory.kt` | Tatsächlicher Inventurbefund, Situationsmeldung und unveränderte Meldungs-/Auditgrenze. <!-- d-check:ignore --> |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` | Interne Eigentums-, Identitäts-, Aufnahme-/Auftragsbelege, Vollständigkeit und Sperren unter dem gemeinsamen Ressourcen-/Mandantenbezug. <!-- d-check:ignore --> |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt`, private Komposition der Beispiel-Fachdomäne und reguläre vorhandene `OrderStore`-/`DomainProvisioningPort`-/`ReleaseCheck`-/`ProvisioningAuthority`-Adapter <!-- d-check:ignore --> | Tatsächlicher fachdomäneninterner Freigabedatensatz, exakte Übernahmezulassung und Vergleich des aufgenommenen Auftrags mit dessen konkreten genehmigten Wirkungen; kein zusätzlicher öffentlicher Port. |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContract.kt` | Gemeinsamer regulärer Vertragsfallträger für die tatsächlichen Bibliotheks- und IAM-Umsetzungen. <!-- d-check:ignore --> |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContractTest.kt` | Reguläre Bibliothek und kontrollierte Connector-Fakten, alle `PRV-CT-40` bis `PRV-CT-68` soweit fachdomänenunabhängig, mit den Teilfällen dieser Fallkennungen aus Z-05 bis Z-08, Z-10, Z-18, Z-19, Z-22 bis Z-24, Z-26, Z-28 und Z-29. Tatsächlicher Auftrags-, Bestands- und Abgleichspfad, Beobachtung der Mindestaktionen und Vollständigkeit. <!-- d-check:ignore --> |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningClassificationContractTest.kt` | Regulärer IAM-Anschluss für `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-58` bis `PRV-CT-60`, `PRV-CT-62` und `PRV-CT-68` mit den Teilfällen des Trägers I aus Z-11, Z-20 bis Z-23 und Z-26, bestehende Ziel-, Inventur-, Vorschau-, Erstübernahme- und E2E-Fälle einschließlich tatsächlich unzulässiger IAM-Aufträge und ihrer Fehler-/Auditfolgen. <!-- d-check:ignore --> |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` | Vertragsfallträger für `PRV-CT-01` bis `PRV-CT-39`, `PRV-CT-69` bis `PRV-CT-87`, `PRV-CT-89`, `PRV-CT-90` und `PRV-CT-92` bis `PRV-CT-97` (`PRV-CT-88` und `PRV-CT-91` sind nicht vergeben), mit den Teilfällen dieser Fallkennungen aus Z-01 bis Z-04, Z-06 bis Z-09, Z-12 bis Z-16, Z-18, Z-19, Z-25 und Z-27 bis Z-30. <!-- d-check:ignore --> |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` | Lauf dieser Fälle gegen die Bibliothek mit Beispiel-Fachdomäne und Fake-Connector, darunter `PRV-CT-05` und `PRV-CT-19`. <!-- d-check:ignore --> |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` | Regulärer IAM-Anschluss für die Teilfälle des Trägers I aus `PRV-CT-70` bis `PRV-CT-72`, `PRV-CT-79`, `PRV-CT-93` und `PRV-CT-95`. <!-- d-check:ignore --> |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | IAM-Vertragslauf für Z-17 und den Teilfall des Trägers I aus Z-30; die dort genannten `LC-E2E-014`, `IDN-E2E-011` und `PROV-E2E-019` behalten ihre E2E-Träger. |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | `PTC-CT-01` bis `PTC-CT-11`; `PTC-CT-08` läuft je Paar einer Ablösung. |
| Bestehende Signaturprüfungen, `docs/user/ressourcen-provisionieren.md` und `docs/user/eigenen-adapter-schreiben.md` <!-- d-check:ignore (erste Datei geplant) --> | `PRV-CT-67`/`PRV-CT-68`, dokumentierte Situationsnamen und Mindestaktionen, unveränderte Port-/Connector-Vertragssignaturen der Klassifikation. |

Nennt eine Zelle Fälle beider Vertragsträger, trägt jede Datei den Teilfall ihrer Fallkennung. Die Zuordnung folgt der
Spalte „Träger, Fall“; ändert sich diese, zieht derselbe Commit die Dateiträger nach.

Die geplanten Dateiträger werden beim Bau in §3 auf die tatsächlich gebauten Dateien nachgezogen. Die regulären
Belegpfade und zuvor gebundenen Sensoren, insbesondere `make test`, `make port-signaturen-check` und die
vorgesehenen IAM-Vertrags-/E2E-Abnahmen, gelten vollständig. Die tatsächliche technische Klassifikationsfunktion
und der Auftragsvollzug werden beide geprüft. Der Fake liefert die vorhandenen `ReadResult`-/`InventoryPage`-Formen;
für einen mehrdeutigen oder unbestimmbaren Sachverhalt bleiben dessen vorhandene Fakten bewusst nicht bestimmbar.
Keine zusätzliche Treffermenge oder zusätzliche Markerfähigkeit wird unterstellt.


Die Fallzuordnung berücksichtigt den Normalpfad der Bibliothek einschließlich tatsächlicher Auftragsverarbeitung,
Zielwirkung, Abgleich und Verifikation. Die reine Klassifikation wird mit vorhandenen Fakten deterministisch geprüft.
Kritische Schutz- und Korrektheitszusagen erhalten die vollständigen unabhängigen Nachweise nach den geltenden
Harness-Konventionen. Kein Fall wird durch die zusätzliche Zuordnung als bereits erbracht gewertet. Die 541-Closure
belegt alle bisherigen und neuen Pflichtläufe auf dem integrierten Produktstand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), alle vier Ergebnisse stehen vorher in §6:

- Der Planner hat den Umfang ausdrücklich bewertet: Tragen die drei Liefer-Punkte mit den Fallzellen, den Bau-Zellen
  (auch zu Lesesichten, fehlendem Connector, Ablösung, Zugangsdaten, erweiterndem Entfernen und Zurückhalten) und Z-01
  bis Z-30 einen Lauf und eine Review-Sitzung, oder wird geschnitten? Naheliegende Naht ist die zwischen Bibliothek und
  IAM-Anschluss. Ein Schnitt ordnet jede Zelle genau einem Träger zu.
- Der Architect hat festgelegt, in welcher Form ein Bedarf `DISABLE` verlangt. `SPEC-676` Nr. 3 nennt `DISABLE` als
  Vorgabe einer Schutzmaßnahme; `DesiredState` in `SPEC-675` Nr. 2 kennt allein `presence` mit `PRESENT` und `ABSENT`,
  `fields` und `members`. Z-29 hängt daran.
- Der Architect hat festgelegt, was das Löschen eines Objekts für die Aufträge von `blf-provisioning` bedeutet.
  `blf_prov_order` und Bedarfe anderer Fachdomänen führen Feldwerte und Kennungen; `SPEC-675` bis `SPEC-677` und
  `SPEC-679` sagen nicht, was davon mit dem Objekt entfällt, was mit offenen Aufträgen, einem laufenden Versuch und
  ausstehenden Entzügen geschieht und was nach einem Restore gilt.
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) verlangt den Löschumfang ohne
  Beschränkung auf IAM. Die Festlegung steht auf `main` und bringt einen Fall in `SPEC-682` mit; der Planner trägt ihn
  mit Erwartung und roter Mutation in §3 ein, beim Träger B.
- Ein Reviewer hat Z-28 bis Z-30 und die Zuordnung der Zellen zu den Dateiträgern (§3) gegen die Spezifikation gelesen,
  zusammen mit der Closure-Notiz (§7) von
  [slice-573](../done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md), soweit sie Träger in diesem
  Slice nennt. Beides entstand nach der
  [Verifikations-Nachschau](../../../reviews/2026-12-22-slice-573-verifikation-nachschau.md) von slice-573 und ist nicht
  unabhängig geprüft. Der Bericht liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): Die Welle `wave-016-fachdomaenenunabhaengiges-blf` ist eröffnet (ihre Welle-Datei
liegt flach unter `docs/plan/planning/` auf `main`), [wave-004-kern](../wave-004-kern.md) liegt in `done/`
(mit vollständigen Closure-Belegen), und
[slice-559](../done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md) liegt in
`done/` : Er legt
Connector-Identität, Connector-Version in der Zielbindung und die Zuordnung von Connector und Bindung fest, bevor dieser
Slice den Signaturstand von `blf-provisioning-api` festlegt. Zusätzlich liegt
[slice-573](../done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md) in `done/` ; seine
akzeptierte
Entscheidung, vollständige technische Festlegung, konkreten Bau- und Abnahmezellen sowie die Datei-/Komponentenliste
sind auf `main` integriert. Der Normstand von 559 ist darin erhalten.

[slice-578](slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe) liegt
in `done/`.

[slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md) (Lesesichten und Bericht) liegt
in `done/`.

Der Operator hat über [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) (Abweichung und
gewollte Änderung getrennt ausführen) entschieden, weil sie den ersten Signaturstand von `blf-provisioning-api` und den
Inhalt jedes Auftrags ändert. Angenommen, steht ihr Text in der Spezifikation, und §3 führt ihre Fälle und roten
Mutationen; verworfen, entsteht hier nichts.

Der eigenständige Harness-Träger
[slice-574](slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md) liegt ebenfalls in `done/`; seine
belegte, verkörperte Aufrufstellen-/Ausgangsregel gilt beim Plan-/Review-Abgleich dieses Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Review von
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) verlangt eine Änderung des
  Connector-Vertrags, die jeder gebaute Connector umsetzen muss; dann trägt ein eigener Slice die Connectoren, und
  dieser behält Bibliothek und IAM-Umzug.
- `in-progress` → `open` (blockiert): Die Migration der API nach
  [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) verlangt
  eine Übergangsfrist, die das Lastenheft nicht nennt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.
- `in-progress` → `open` (blockiert): *Teil A* verneint eine der Fragen nach §3, und die Präzisierung, die die
  minimale Umsetzung trägt, verlangt eine Zusage, die das Lastenheft nicht trägt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Der Umzug ändert Signaturstand und Pakete der Provisionierung; offene Slices, die `open-iam-provisioning` ändern
  ([slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md), die
  übrigen Provisionierungs-Slices von `wave-005-iam` nach der [Roadmap](../in-progress/roadmap.md#nächste-wellen),
  [slice-519](slice-519-fehlercodes-erschoepfter-und-voruebergehender-auftraege-setzen.md) aus
  `wave-014-nachtraege-am-kern`, Connector-Slices), starten nach diesem Slice und lesen danach andere Pfade. Der Planner
  zieht deren §3 vor ihrem Übergang nach `next/` nach.
- Übergangsfrage: Ohne Umsetzung von `RestoreHold` für `iam` widerspräche der Stand zwischen diesem Slice und
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md)
  `SPEC-677` Nr. 1 d) (die Aufträge von `iam` sind je Paar gemischt, `SPEC-451`) und `SPEC-680` Nr. 4 (für `iam` keine
  Sperre nach Nr. 1 bis Nr. 3). — **Ausgang:** entfallen durch Entscheidung des Operators vom 2026-12-18: Dieser Slice
  liefert die minimale Umsetzung nach §1 (`state` gleich `NONE`, `split` nach `SPEC-674` Nr. 3 d)), die Lesart prüft
  der Architect in §3 *Teil A*; verneint er sie, gilt die Rückführung `in-progress` → `open` nach §4.
- [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) lässt eine priorisierte
  Schutzmaßnahme trotz Konflikt zu; eine falsch priorisierte entscheidet einen fachlichen Konflikt. Die Matrix führt das
  Paar Konflikt × Schutzmaßnahme.

- Der Umfang der Abnahme ist mit slice-573 deutlich gewachsen. Die Verifikation dort hält die drei Liefer-Punkte für
  tragfähig; ob ein Lauf sie trägt, bewertet der Planner vor dem Übergang nach `next/` (§4) und hält das Ergebnis hier
  fest.
- Der Löschumfang in Aufträgen der Bibliothek ist nicht festgelegt (§4; Nachschau R3 der Normpatches zu slice-315,
  N-2). Ohne die Festlegung trägt ein Auftrag einer anderen Fachdomäne Werte eines gelöschten Objekts weiter.
- Die Form von `DISABLE` als Vorgabe eines Bedarfs ist in der Spezifikation nicht festgelegt (§4). Der Architect
  entscheidet sie vor dem Übergang nach `next/`; ohne sie ist Z-29 nicht herstellbar.
- Die gemeinsame Klassifikation berührt die existente Schutz- und IAM-Logik. 573 hält den vollständigen
  Normabgleich und die verbindlichen Zellen vor dem Bau fest. Die regulären Klassifikations- und IAM-Fälle
  dieser Closure belegen die Zusagen am integrierten Produktstand.

- `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle` (zwei Belege) und
  `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (zwei Belege): Die Migration erhält die vollständigen
  vorhandenen IAM-Vertrags-/Testträger und die tatsächlich betroffenen öffentlichen IAM-Binärsignaturen.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` (zwei Belege): Die tatsächliche Bindung und der
  persistierte Bestand folgen allen normierten Mandanten-, Ziel-, Scope- und Versionsdimensionen in den
  vorhandenen und den von 559/573 übernommenen Vertragszellen.
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`: Die geschuldeten Fehlerausgänge des regulären
  Connector-/Workerpfads werden an den wirklichen Schnittstellen beobachtet.
  Der eigenständige Harness-Träger 574 schließt die übergreifende
  Beobachtung vor dem Start dieses Slice.
- Die Freigabe einer Ablösung schreibt alle Ressourcen und offenen Aufträge der Vorgängerin in einer Transaktion um.
  Ihre Dauer bei großem Bestand ist nicht gemessen; solange sie läuft, warten Erfassung und Worker dieser Bindung.
- Der Umfang ist mit den vier Tabellen zu Ablösung, Zugangsdaten, erweiterndem Entfernen und Zurückhalten erneut
  gewachsen. Der Architect hält ihn nicht für einen Lauf tragfähig und empfiehlt einen Schnitt vor dem Übergang nach
  `next/` (§4).
- `bindingResources` liest je Seite bis zu 1000 Ressourcen und deren Aufträge über `byResource`. Der Aufwand ist nicht
  gemessen (Herkunft: [slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md) §6).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, die Sicht, zwei neue BLF-Module, `open-iam-api`, `open-iam-provisioning` und
`open-iam-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (verkörpert) —
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) steht vor dem Code;
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` — umziehende Fälle stehen in „Fall → Ziel“ dieses Plans (`make
umzugsbilanz`). Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
