# Slice slice-541: Provisionierung als optionale BLF-Bibliothek herauslösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a)–i), alle
Akzeptanzkriterien außer der automatischen IAM-Erstübernahme (slice-507) und dem Teil von `iam` (slice-660) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a) bis
k), Happy, Boundary, Negative · Folgeänderungen aus Lastenheft 0.105.0 und 0.105.1:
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
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md) (gemeinsamer Commit),
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)

**Berührte Spec-Stellen:** `SPEC-119` (Zustandsmaschine der Aufträge) · `ARC-005` (Provisioning-Komponente) · `ARC-043`
(Provisionierungszustandsmaschine) · `SPEC-532` (Signaturstand) ·
[`LH-FA-62.a`](../../../../spec/specification.md#lh-fa-62a--fachdomänenunabhängige-provisionierung), `SPEC-674` bis
`SPEC-682` · `SPEC-428` Nr. 3 (`checkBindings`) · `ARC-222`, `ARC-223`. Die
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
Schreibsperren, Verifikation durch Lesen, Quarantäne und eine Sperre nach einem Restore je Fachdomäne. `iam` läuft
unverändert auf dem heutigen Code; die Extraktion entscheidet
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), die Technik steht in `SPEC-674` bis
`SPEC-682`.

Die gemeinsame Bibliothek liefert außerdem die vollständige Situationsklassifikation aus
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), ihre verbindlichen
Mindestaktionen im regulären Abgleich, die Dokumentation und die zugehörigen vollständigen Fallbelege. Der
Spec-Slice [slice-573](../done/slice-573-situationsklassifikation-des-vorab-abgleichs-festlegen.md) legt die
technische
Verkörperung seriell nach 559 fest. Die bereits bestehenden Verträge und fachlichen Zusagen der IAM-Provisionierung
und -Bestandsaufnahme bleiben gültig.

**Schnitt:** Der Operator hat am 2026-12-23 sechs Teile freigegeben, zunächst allein das Anlegen der Pläne. Jeder Teil
setzt den vorigen voraus: (1) dieser Slice mit der Bibliothek, (2)
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) mit dem Umzug von `iam`, (3)
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md), (4)
[slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), (5)
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md), (6)
[slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md). Der Vertrag von `blf-provisioning-api` ist erst mit
Teil 6 vollständig; davor gibt es kein Release, auch nicht des Umzugs. Berührt ein Fall zwei Teile, trägt ihn der
spätere. Nennt ein Fall die Beispiel-Fachdomäne und `iam`, trägt dieser Slice den Teil der Beispiel-Fachdomäne (Träger
B) und [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) den von `iam` (Träger I).

**Zwei Umsetzungen im Übergang:** Bis [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) in
`done/` liegt, führt `open-iam-provisioning` seine Aufträge mit der heutigen Zustandsmaschine aus, daneben besteht die
Bibliothek. Beide verwalten nie dasselbe Ziel: Keine Komposition mit `iam` bindet die Bibliothek ein (G-4), und ohne
Quelle für Zugangsdaten schreibt die Bibliothek nirgends (G-1). Die Prüfung auf Überschneidung allein genügt dafür
nicht, weil die Bindungen von `iam` bis zum Umzug nicht in `blf_prov_binding` stehen.

**Grenze bis Teil 4:** Bis [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) in `done/` liegt, schreibt
keine Fachdomäne außer `iam` in ein Zielsystem: Für sie gibt es keine Zuordnung der Zugangsdaten. Woran das geprüft
wird, steht in §3 „Schreibgrenze“.

**Herkunft:** Lastenheft 0.105.0 und 0.105.1, angenommener Antrag
[CR — Fachdomänenunabhängige Provisionierung](../../cr/CR-fachdomaenenunabhaengige-provisionierung.md). Der Slice ist
ein Schnitt mit Entscheidungsgegenstand; zeigen die Festlegungen mehr als drei Liefer-Punkte, gilt die Rückführung nach
§4.

Bestand am Basis-Commit `6fbf9d408`: Die Zustandsmaschine liegt in `open-iam-provisioning` (`ProvisioningOrder.kt`,
`OrderProcessor.kt`) und ihr Port in `open-iam-api` (`ProvisioningOrders.kt`); `ARC-005` führt die Provisionierung als
IAM-Komponente.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umzug von `iam` auf die Bibliothek mit `RestoreHold` für `iam`, Übertragung ihrer Zielbindungen, Migration der API und
  Entfernen der heutigen Zustandsmaschine — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Neue Connectoren — [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
  [slice-505](slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) und die übrigen Connector-Slices;
  sie bauen gegen den Connector-Vertrag nach `SPEC-678`.
- Fachliche Ableitung des Sollzustands einer Nicht-IAM-Fachdomäne
  ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d)) — Sache der
  Anwendung; die Abnahme nutzt eine Beispiel-Fachdomäne im Test.
- Veröffentlichung der Bibliothek als Artefakt — `wave-008-release`; dieser Slice legt das Modul im BOM an.

- Leseoperationen des `DomainProvisioningPort` (`resource`, `binding`, `bindings`, `bindingResources`) mit `READ`,
  `bindingFindings` im Bericht und der Start bei fehlendem Connector einer Bindung außer `iam` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md). Bis dahin scheitert die
  Initialisierung bei fehlendem Connector für jede Fachdomäne mit `PORT_NOT_CONFIGURED`.
- Zuordnung der Zugangsdaten außer `iam` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md).
- Angaben, nach denen Entfernen erweitert, und das Zurückhalten je Bindung —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md). Bis dahin gilt jedes Entfernen als
  einschränkend; ohne Schreibzugriff anderer Fachdomänen (§3 „Schreibgrenze“) öffnet das keinen Zugang.
- Ablösung und Stilllegung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Entfernen eines Teils aus dem Umfang (`PRV-CT-110`) —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md). Bis dahin ist eine Vorlage, der ein bisheriger Teil
  fehlt oder die `leftParts` nennt, `SCHEMA_VALIDATION_FAILED`.
- Arbeitsbereich für eigene Datensätze einer Fachdomäne —
  [slice-661](slice-661-eigene-datensaetze-externer-module.md) davor; hier liegt allein der gemeinsame Commit mit
  Bedarf und Auftrag (`PRV-CT-103`).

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
      Quarantäne und Restore-Sperre ohne IAM-Typen, mit dem Stand je Inhalt nach
      [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md), dem Entzug nach unbekanntem Ausgang
      (`PRV-CT-130` bis `PRV-CT-132`, `PTC-CT-15`) und dem gemeinsamen Commit nach `PRV-CT-103`; Fälle zu den
      Kriterien von
      [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) mit einer
      Beispiel-Fachdomäne ohne IAM-Abhängigkeit. Sie enthält die sechs eindeutigen Situationen mit vollständiger
      Rangfolge, tatsächlichen Eingangsbelegen und verpflichtenden Mindestaktionen, einschließlich Sperr- und
      Meldefolgen, geteilter und verwaister Ressourcen, Eigentumsnachweis, freigegebener Behandlung und sicherer
      Wiederaufnahme. Die Klassifikation setzt die bestehenden Port- und Connector-Verträge voraus. Die vollständigen
      Kriterien aus [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
      sind durch die Bau- und Abnahmezellen nach §3 und 573 regulär belegt, soweit sie nicht slice-660 oder slice-507
      trägt; die Situationsterminologie und
      Mindestaktionen sind dokumentiert.

- [ ] **Vertrag `RestoreHold`:** Vertrag `RestoreHold` mit `HoldState` und `HoldSplit` in `blf-provisioning-api` anlegen
      (`SPEC-674` Nr. 3 d)), Aufrufer der Prüfung f) im Worker von `blf-provisioning` (`SPEC-677` Nr. 2 f)): ohne
      Umsetzung prüft er nach `SPEC-680` Nr. 2, mit Umsetzung teilt er den Versuch; `kind` eines gemischten Auftrags aus
      `split` (`SPEC-677` Nr. 1 d)). Die Umsetzung für `iam` trägt
      [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md). Fälle: Beispiel-Fachdomäne ohne
      `RestoreHold` mit getrennten Aufträgen je Art; eine Umsetzung von `RestoreHold` im Test mit gemischtem Auftrag
      nach dem Restore, Entzug gesendet und verifiziert, erlaubender Teil `HELD`, Compare-and-Set bei beendeter Sperre
      nach `PENDING`, `kind = EXTENDING` bei nicht leerem `permitting`.

- [ ] **Umfang und Konfiguration einer Zielbindung:** Teile, vorgelegte Fassung und Prüfwert der Konfiguration nach
      [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md) und
      [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md); die Zellen zu
      `PRV-CT-105` bis `PRV-CT-109`, `PRV-CT-111`, `PTC-CT-08`, `PTC-CT-13` und `PTC-CT-14` in §3 sind grün, ihre
      Mutationen rot. Die Anwenderdokumentation nennt die Bedingungen des Vertragsmoduls, die Bildung des Prüfwerts und
      die Pflicht, frühere Fassungen der Konfiguration vorzuhalten.

### Abnahme- und Closure-Pflichten

- [ ] Die nach 573 abschließend ausgefüllten Klassifikations- und Abnahmezellen in §3 referenzieren jeden Satz der
      neuen fachlichen und technischen Festlegung, die vollständigen Zustandsachsen und Fallträger, beobachtbare
      Orakel und die vorgeschriebene unabhängige Nachweisform. Bestehende Port-/Connector-Vertrags-, Signatur-,
      Integrations- und E2E-Abnahmen sind erhalten. Die Klassifikation erfordert keine zusätzliche Testumgebung.

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und jeden Satz der zitierten Kriterien
      und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder Ausnahme mit Grund, dazu jede Zeile der
      Fitness Function der zitierten ADRs mit ihrer Teststufe.
- [ ] Prüfung des neuen Port-Moduls: `make port-signaturen-check` und `make architecture-check` erfassen
      `blf-provisioning-api`; die Zellen dazu in §3 sind grün, ihre Mutationen rot. Teile 2 bis 6 und G-2 bauen darauf.
- [ ] Schreibgrenze und Übergang: G-1 bis G-4 (§3) sind grün, die Mutationen dort rot.
- [ ] Schleife, wartender Auftrag und Bestandslauf: Die Zellen dazu in §3 sind grün, ihre Mutationen rot.
- [ ] Der Slice ändert Start und Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Konfliktsperre entfernt, Schreibbestätigung als
      Verifikation gewertet, Sperre bei unbekanntem Ausgang aufgehoben, Restore-Sperre der Fachdomäne entfernt, Prüfung
      f) mit `RestoreHold` als Abweisung vor dem Schreibaufruf, IAM-Typ in der Bibliothek referenziert (a-check), dazu
      die Mutationen der Zellen zu Abweichung und gewollter Änderung; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert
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

Reihenfolge: erst das Spec-Review der Festlegungen, dann Matrix und Satztabelle hier, dann Code. Die Module nennt
`SPEC-674`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `blf/core/blf-provisioning/` | neu | Zustandsmaschine, Sperren, Verifikation (`SPEC-674` Nr. 1) |
| `blf/core/blf-provisioning/` | neu | Gemeinsame interne Klassifikation, tatsächliche Belege und Mindestaktionen im regulären Auftragspfad; konkrete Dateipfade aus 573. |
| `blf/testing/blf-testing/`, Tests der neuen Bibliothek | update / neu | Vollständige Klassifikations- und Abnahmezellen nach 573 mit Beispiel-Fachdomäne und vorhandenen Connector-Fakten. |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/README.md` | neu / update | Anwenderdokumentation der Bibliothek: sechs Situationsnamen, verbindliche Mindestaktionen, Erweiterungssperre neben einer Schutzmaßnahme mit Ende allein durch die Fachdomäne, Eingangs- und Vertragsgrenzen. Ablage nach [MR-002](../../../../harness/conventions/MR-002-dokumentation-nach-zielgruppe.md) für Anwender des Frameworks. |
| `blf/ports/blf-provisioning-api/` | neu | Port `TargetConnector` und Verträge der Bibliothek, darunter `RestoreHold`, `HoldState` und `HoldSplit` (`SPEC-674` Nr. 1 und Nr. 3 d)) |
| `blf/ports/blf-api/`, `blf/core/blf-engine/` | update | `InitializationParticipant.checkBindings` mit `BindingFinding`, darin `overlaps` mit `BindingKey` (`SPEC-428` Nr. 1), und ihr Aufruf nach `SPEC-428` Nr. 3 e); das Feld im Bericht trägt slice-656 |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Work.kt` | update | Arbeiten `DOMAIN_PROVISIONING_ORDER` und `DOMAIN_INVENTORY_RUN` (`SPEC-486`) |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/adapter/driving/DomainProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Schleife, die beide Arbeiten über `BackgroundWorkPort` anstößt (`SPEC-279` Nr. 2 b), `SPEC-674` Nr. 2) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` und sein Lauf gegen `blf-provisioning` | update | `BGW-SC` für beide Arbeiten (`SPEC-486` Nr. 4) |
| `docs/developer/auftraege-und-warteschlangen.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Beide Arbeiten, wartender Auftrag bei gesperrter Bindung, Bindung der Schleife in der Komposition |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `tools/repo/ports/port-signaturen.sh`, `tools/repo/ports/signaturprobe.sh` | update | `blf-provisioning-api` in Modulliste und Selbstprobe (`SPEC-532`) |
| `harness/README.md` §Sensors, Zeilen `make port-signaturen-check` und `make port-signaturen-schreiben` | update | Drei Port-Module statt zwei |
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, Sensor-Beschreibung `harness/sensors/architecture-check.md` | update | `blf-provisioning-api` als Port-Modul (`HEX-05`, `ARCH-NEG-17`), Paket `adapter.driving` von `blf-provisioning` als eigene Zone mit Verbotsliste (`ARCH-NEG-23`); `RestrictionLogArchive`, `StandCauseStore` und `DerivationStore` in allen Verbotslisten; Beispiele nach `SPEC-082` |
| `settings.gradle.kts`, BOM, a-check-Regeln | update | neue Module, Abhängigkeitsrichtung, `ARCH-NEG-38` und `ARCH-NEG-39` |
| Testdateien des neuen Moduls | neu | Kriterien in **Bezug** |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Bau-Zellen zur verbindlichen Connector-Identität und -Version** (SPEC-674 Nr. 3/4, SPEC-675 Nr. 3/5,
SPEC-677 Nr. 2 a)/3, SPEC-678 Nr. 1/2, SPEC-681, SPEC-682;
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md)):

Die Bibliothek und ihr Testkit tragen die folgende zusätzliche Verpflichtung im bestehenden Liefer-Punkt Bibliothek. Der
erste Signaturstand enthält die beiden Deskriptor- und Bindungsfelder sowie die Bindungsfreigabefelder. Öffentliche
IAM-Signaturen bleiben erhalten.

| Stelle | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|
| 675 Nr. 3 b), `PRV-CT-28` | Identität/Version gebunden, Wechselbefund mit Sperre; übrige Gründe bleiben | Abweichungsbefund fehlt oder trifft falsche Bindung |
| 677 Nr. 2 a), `PRV-CT-29` | Regulärer Worker erhält den eindeutig priorisierten Mandanten-, Bindungs- oder Versionsbefund, Versionsabbruch vor Versand ohne zusätzlichen Versuch, bei Versionssperre Quarantäne und bei allein lokal abweichendem Stand Wiederaufnahme; `BINDING_NOT_ACTIVE` nach den Zellen „Wartender Entzug“ und „Freigabe weckt“ | Maßgeblicher Befund, Meldung, Auftragszustand oder Versuchszählung ist falsch |
| 674 Nr. 3/4 c), 675 Nr. 5, `PRV-CT-30/31` | Erneute Vorlage mit gültigem Revisionsstand, Zustimmung anderer Person und unveränderten Referenzen; bei unabhängiger Überlappungs- oder manueller Sperre Behebung nachgewiesen bzw. gesondert autorisiert, andernfalls Sperrgrund, Vorlage und Revision erhalten, korrekter Befund | Falsche Revision/Person/Referenz oder falscher Befund einer unabhängig geprüften Sperre |
| 678 Nr. 1, `PRV-CT-33` | Eindeutige Zuordnung, Startfehler bei Mehrdeutigkeit oder ungültiger Beschreibung | Fehlercode oder Zuordnungsbefund fehlt |
| 675 Nr. 3 a), `PRV-CT-34` | Gemeinsame Abgrenzung und Nachweis der Koordination, auch fachdomänenübergreifend | Bereichsbefund weicht von freigegebener Zuordnung ab |
| 677 Nr. 2 a)/f), `PRV-CT-35` | Gültig gebundener Entzug läuft unter Restore-Sperre; fehlende technische Freigabe sichtbar unerledigt mit eindeutigem Auftragsbefund und zusätzlich geschuldeter Sicherheitsmeldung in Audit, Outbox und Metrik | Priorisierter Auftragsbefund, Sicherheitsmeldung oder gültiger Entzug fehlt |
| 677 Nr. 3, `PRV-CT-36` | Aufrufkontext über Wechsel persistent, Nachweis sicherer Fortsetzung gebunden | Aufrufkontext oder Sperrgrund im Ergebnis fehlt |
| 678 Nr. 2, `PRV-CT-37` | Ausführungsgrundlage an tatsächlich nachgewiesenen Kontext gebunden | Diagnose der Fähigkeit bzw. nachgewiesene Ergebnisform weicht ab |
| 677 Nr. 2 a), `PRV-CT-38` | Mehrteiliger regulärer Auftrag mit bestätigter erster Teilwirkung: legitime zwischenzeitliche Bindungssperre hat neue Revision; nächste reguläre Ausführungsprüfung liefert `BINDING_NOT_ACTIVE`, Audit und erhält Teilwirkung, kein weiterer Zielaufruf, kein `VERIFIED` | Revision oder zugehöriger regulärer Auftragsbefund stimmt mit dem tatsächlichen Bindungsstand nicht überein |
| 675 Nr. 5 b), 677, `PRV-CT-39` | Regulär offener Auftrag ohne unbekannten Ausgang: nach Neufreigabe derselben Bindung tatsächlicher Vorab-Abgleich der freigegebenen Umsetzung vor erstem Schreiben, aktueller Befund berücksichtigt und vollständige Verifikation | Vorab-Abgleich oder seine Reihenfolge bzw. sein berücksichtigter Befund fehlt im beobachteten regulären Ablauf |
| 678 Nr. 1/2, `PTC-CT-06/07` | Identität, Version und Nachweiszuordnung der Connector-Fälle vollständig | Versions-/Kontextangabe ist ungültig oder fehlt |

Die regulären Testkit-Fälle und der Signaturvergleich tragen die Festlegung. `blf_prov_binding` und der bestehende
persistente Ressourcensperrkontext erhalten die spezifizierten Felder. Bei versionsübergreifender sicherer Fortsetzung
bleiben frühere Nachweise, Aufträge, Eigentumsbelege und die aktuelle Freigabe nachvollziehbar. Die Betreiberanleitung
belegt die koordinierte Einführung, die Versionsevidenz und die gemeinsame Bereichsprüfung. Diese Fälle gehören in die
Abnahme dieses Slice, `PRV-CT-32` in die von [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md);
Slice 559 ist ausschließlich ihre Spec-Festlegung.

**Worker und Anstoß:** Mit dem Worker von `blf-provisioning` braucht ein Worker des Kerns Arbeiten außerhalb der
bisherigen geschlossenen Menge von `BackgroundWorkPort`. Damit tritt der Re-Evaluierungs-Trigger von
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) zu Nr. 6 ein. Ausgang: bestätigt, ohne neue ADR.
Nr. 6 verwarf die Erweiterung für IAM, weil Namen der IAM-Module in den Kern kämen; `blf-provisioning` gehört zum Kern.
Die Arbeiten brauchen weder Sicherheitskontext noch Policy und lösen allein Fälliges früher aus. Begründung:
[Review der Spec-Lücken](../../../reviews/2026-12-23-spec-luecken-vor-slice-541-und-660-review.md), zu Worker und
Anstoß.

**Bau-Zellen zu Schleife, wartendem Auftrag und Bestandslauf** (`SPEC-279` Nr. 2 b), `SPEC-428` Nr. 1, `SPEC-486`,
`SPEC-674` Nr. 2, `SPEC-675` Nr. 3 a), `SPEC-677` Nr. 2 a), `SPEC-679` Nr. 1). Die Fälle binden Quelle und Schleife
allein im Test. Den Teil mit `iam` aus `PRV-CT-114` trägt
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), das Wecken durch eine Nachfolgerin
(`PRV-CT-74`) [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Schleife führt aus | B, `PRV-CT-114` | Komposition ohne IAM-Module: Allein die gebundene Schleife führt einen fälligen Auftrag zu `VERIFIED` | Schleife nicht gebunden: Auftrag bleibt `PENDING` |
| Startsignal | B, `PRV-CT-114` | Vor dem Startsignal ruft die Schleife nichts auf | Startsignal nicht beachtet: Aufruf vor `READY` |
| Zwei Instanzen | B, `PRV-CT-114` | Ein Auftrag, ein Schreibaufruf | Übernahme ohne Compare-and-Set |
| `HELD` nach Ende des Grundes | B, `PRV-CT-114` | Der Auftrag läuft nach dem Ende des Grundes | Arbeit übernimmt `HELD` nicht |
| Abgebrochener Bestandslauf | B, `PRV-CT-114` | Nach Abbruch der Bearbeitung endet der Lauf mit genau einem Bericht | Lauf wird nicht wieder aufgenommen und bleibt `RUNNING`; jeder Versuch schreibt einen Bericht |
| Bestandslauf bei gesperrter Bindung | B, `PRV-CT-114` | Bindung nach `run` und vor der Bearbeitung gesperrt: Der Lauf endet `INCOMPLETE` mit `BINDING_NOT_ACTIVE` | Lauf bleibt `RUNNING` |
| Wartender Entzug | B, `PRV-CT-29` | Gesperrte Bindung, zwei Durchgänge: `RETRYABLE`, `attempts` unverändert, nicht `QUARANTINED`, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` | `BINDING_NOT_ACTIVE` verbraucht einen Versuch; Meldung bei jedem Durchgang |
| Freigabe weckt | B, `PRV-CT-29` | Mit der Freigabe der Bindung ist der Entzug bei unveränderter Uhr fällig und wird `VERIFIED` | Freigabe setzt nicht auf fällig |
| Überschneidung im Befund | B, Zusatz nach `SPEC-428` Nr. 1 | `checkBindings` nennt bei `BINDING_OVERLAP` in `overlaps` jede überschneidende Bindung, auch die eines anderen Mandanten und einer anderen Fachdomäne; bei jedem anderen Code ist die Liste leer | Allein Bindungen des eigenen Mandanten genannt; `overlaps` stets leer |
| Je `ACTIVE` | B, Zusatz nach `SPEC-675` Nr. 3 a) | `blf_prov_binding` hält fest, dass eine Bindung `ACTIVE` war, auch nach Sperre und erneuter Vorlage; eine nur vorgelegte trägt das Merkmal nicht. Die Wirkung für `iam` prüft slice-660 (U-12) | Erneute Vorlage löscht das Merkmal; Vorlage setzt es |
| Anstoß | B, `BGW-SC` je Arbeit | Die Szenarien nach `SPEC-486` Nr. 4 laufen gegen den Worker von `blf-provisioning`; bei `DOMAIN_INVENTORY_RUN` höchstens ein Lauf je Mandant und Aufruf | `more` stets falsch; gelöschter Mandant bearbeitet |
| Schleife allein über den Port | V, `ARCH-NEG-23` | Das Beispiel im Paket `adapter.driving` von `blf-provisioning` ist ein Befund `forbidden-construct` | `UnitOfWork` in der Schleife importiert; Zeile `blf-provisioning` fehlt in der Verbotsliste, Beispiel ohne Befund |

**Schreibgrenze und Übergang:** Bis [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) gibt es außerhalb von
`iam` keine Quelle für Zugangsdaten. `blf-provisioning` baut eine `TargetSession` allein aus einer gebundenen Quelle,
und das Modul liefert keine. Die Quelle wird an genau einer Stelle je Fachdomäne gebunden; außerhalb von Tests verwendet
diese Stelle allein `open-iam-provisioning` ab slice-660, und nur für `iam`. Ohne Quelle ruft der Worker weder
`SecretProvider` noch Connector. Die Vertragsfälle mit Beispiel-Fachdomäne binden ihre Quelle allein im Test.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| G-1 | B, Fall „ohne Quelle“ | Komposition ohne `iam` über die öffentlichen Einstiege mit einer Fachdomäne, deren Bindung `ACTIVE` ist und je einen fälligen Entzug und einen erweiternden Auftrag hat: kein Aufruf von `SecretProvider` oder Connector für sie, auch kein lesender, kein Auftrag `VERIFIED` | Worker ruft den Connector ohne Quelle |
| G-2 | V, `make port-signaturen-check` und `make architecture-check` | Kein Port in `blf-api` und `blf-provisioning-api` nimmt je Bindung außer `iam` Zugangsdaten entgegen; `TargetSession` baut allein `blf-provisioning`. Die Stelle zum Binden der Quelle verwendet keine Hauptquelle außerhalb von `blf-provisioning` | Port nimmt eine `SecretRef` je Bindung an; Hauptquelle eines anderen Moduls bindet eine Quelle |
| G-3 | V, `make architecture-check` | Keine Hauptquelle und keine veröffentlichte Abhängigkeit verwendet die Testquelle; `make architecture-fixtures` führt dazu ein rotes Beispiel | Komposition bindet die Testquelle |
| G-4 | V, `make architecture-check` | Weder ein Modul unter `iam/` noch die Referenzanwendung hat eine Projektkante auf `blf-provisioning` oder `blf-provisioning-api`; die Build-Form in `.a-check.yml` lässt sie dort nicht zu | Projektkante aus `open-iam-provisioning` oder der Referenzanwendung |

G-4 endet mit [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md). G-1 bis G-3 gelten bis
[slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), der sie durch die Prüfung der Zuordnung ersetzt.

**Bau-Zellen zum neuen Port-Modul** (`SPEC-532`, `SPEC-279`): Skript, Selbstprobe und Textstand ändern sich in dem
Commit, der `blf-provisioning-api` anlegt; vorher endete die Prüfung mit Exit 2, weil das Modul keine Quelldatei hat.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Stand mit drei Modulen | V, `SIG-01` | Der Textstand führt `blf-api`, `blf-provisioning-api` und `open-iam-api` in dieser Folge und gleicht dem Soll-Text | Modul fehlt in der Modulliste; andere Folge |
| Voreinstellung in einem Konstruktor | V, `SIG-04` | `absent: Boolean = false` statt `absent: Boolean` in `Klasse` endet mit Exit 1 | Normalisierung entfernt Voreinstellungen |
| Modul ohne Quelldatei | V, `SIG-06` | `blf-provisioning-api` ohne Hauptquelldatei endet mit Exit 2 | Leeres Modul wird übergangen |
| Port außerhalb der Port-Module | V, `HEX-05`, `ARCH-NEG-17` | Das Beispiel in `blf-provisioning` deklariert die fünf Port-Namen aus `blf-provisioning-api`; Befund ist jede der Zeilen 3 bis 7. Dieselben Ports in `blf-provisioning-api` bleiben ohne Befund | je Port-Name: fehlt im Muster; `blf-provisioning-api` fehlt in der Liste der Port-Module |
| Kanten der zwei Module | V, `ARCH-NEG-38`, `ARCH-NEG-39` | Je Modul ist ein Import aus IAM ein Befund, ebenso `blf-model` in `blf-provisioning-api`, `blf-policy` in `blf-provisioning` und `blf-provisioning-api` in `blf-engine`; die erlaubten Kanten bleiben ohne Befund | je Kante: in der Allowlist erlaubt |

**Bau-Zelle zum Übergang bei fehlender Umsetzung** (§1; in
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) ersetzt `PRV-CT-72`
den Fall):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Fehlende Umsetzung bis slice-656 | B, Übergangsfall ohne Kennung | Initialisierung mit einer `ACTIVE`-Bindung ohne Umsetzung scheitert mit `PORT_NOT_CONFIGURED`; kein Auftrag läuft | Initialisierung übergeht die fehlende Umsetzung |

**Bau-Zellen zu Abweichung und gewollter Änderung** (`SPEC-677` Nr. 1 f), Nr. 4 und Nr. 7, `SPEC-679` Nr. 1 und Nr. 2;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)): Der Stand je Inhalt gehört in
diesen Slice, weil er Auftrag, Verifikation und `DriftHandler` bestimmt. Teilfälle, deren Gegenstand ein späterer Teil
baut, stehen dort: `inSync` und die übrigen Lesesichten in
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md), der Wechsel des Zugangs in
[slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), Rangfolge der Werte, `LAST`, die Sperre der
Bindung und das Leeren vor dem Löschen in
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md), Ablösung und Stilllegung
in [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), der Nachweis für `iam` in
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Keine stille Rückkehr | B, `PRV-CT-98` | Soll `{a, b, c}`, b fehlt im Ziel, Antwort `REPORT_ONLY`, neues Soll `{b, c}`: Das Journal zeigt genau `REMOVE_MEMBER` a, der Auftrag ist `VERIFIED`, b fehlt weiter; `DriftHandler` erhält zur neuen `desiredVersion` `missingMembers` `{b}` und leere `additionalMembers`. Ohne Bestandsaufnahme davor ebenso. Danach `{b, c, d}`: genau `ADD_MEMBER` d, b erneut vorgelegt. b kommt erst nach `RESTORE` zurück | Operationen aus Soll gegen Istzustand; `REPORT_ONLY` gilt über die Sollversion hinaus |
| Ganze Listenfelder | B, `PRV-CT-98`, `PRV-CT-100` | Feld mit `UNION`: Geschrieben werden `{c}`, dann `{c, d}`, nie b; ein zusätzliches x bleibt | Soll geschrieben; Schnittmenge aus Istzustand und Soll geschrieben |
| Verifikation des Teils | B, `PRV-CT-98` | Der Entzug ist neben einer Abweichung `VERIFIED`, aber erst nach dem Lesen seines Teils | Ganzes Soll verlangt; Teil ungeprüft `VERIFIED` |
| Geschuldetes bleibt | B, `PRV-CT-99` | Nach gescheitertem Hinzufügen von b fügt die nächste Version b ohne Vorlage hinzu. Nach gescheitertem Entzug von a entfernt die nächste Version a vor `ADD_MEMBER` d | Operationen allein aus zwei Sollversionen; Stand mit dem Auftrag verworfen; Fehlendes immer Abweichung |
| Ende des Entzugs | B, `PRV-CT-99` | a entfällt, bevor es bestätigt ist, und steht nach verspäteter Wirkung im Ziel: a wird entfernt. Hinzufügen mit unbekanntem Ausgang, a entfällt, ein Lesen zeigt a nicht, danach wirkt der Aufruf: a wird ohne Vorlage entfernt. a gelesen weg, c vorübergehend gescheitert, a wieder eingefügt: Der nächste Versuch entfernt a | Allein bestätigte Inhalte werden zu entfernen; Lesen unter der Schreibsperre ändert den Stand; „zu entfernen“ endet mit dem ersten Lesen |
| Fehlende Ressource | B, `PRV-CT-99` | Der Entzug ist `VERIFIED` ohne Schreibaufruf; ein neues Mitglied endet `QUARANTINED` mit `DRIFT_DETECTED`, ohne Anlage; nach `RESTORE` Anlage mit ganzem Soll | Anlage ohne `RESTORE` |
| Einzelwert entfällt | B, `PRV-CT-99` | Ein von Hand geändertes Feld ohne `UNION` ist nach dem Entfall leer | Von Hand geänderter Wert bleibt stehen |
| Antworten | B, `PRV-CT-100` | `RESTORE`: x entfernt, dann b hinzugefügt; `RESTRICT`: allein x entfernt; `REPORT_ONLY`: kein Auftrag. Neues Soll mit d vor dem Schreiben der Rückführung: b und d kommen; neues Soll ohne b: b nicht. Ohne Vollständigkeitsbeleg bleibt x auch bei `RESTORE` | `RESTRICT` wie `RESTORE`; Rückführung geht mit der neuen Version verloren; x ohne Beleg entfernt |
| Früher Verlangtes | B, `PRV-CT-100` | War x früher verlangt und bestätigt entfernt, ist es wieder eingefügt eine Abweichung und wird vorgelegt | Früher Verlangtes wird ohne Vorlage entfernt |
| Angaben der Vorlage | B, `PRV-CT-100` | `missingMembers` `{b}`, `additionalMembers` `{x}`; Feld mit `UNION`: `LESS`, `MORE`, `BOTH`; Feld mit `EXCLUSIVE` ohne Rangfolge und Feld mit `secret`: `UNKNOWN`. Audit, Log und Metrik nennen weder Namen von Mitgliedern noch Feldwerte | Fehlend und zusätzlich vertauscht; Richtung statt `UNKNOWN` geraten; Name im Audit |
| Feld ohne Rangfolge | B, `PRV-CT-100` | Bei `RESTRICT` kein Aufruf | Leeres Feld geschrieben |
| Häufigkeit der Vorlage | B, `PRV-CT-100` | Neues Soll mit d, b fehlt; der erweiternde Auftrag erhält `REPORT_ONLY` und scheitert vorübergehend: Der nächste Versuch fügt d hinzu, und `decide` läuft in dieser `desiredVersion` genau einmal zu b. Danach zwei Bestandsaufnahmen bei unverändertem Soll: je eine weitere Vorlage zu b | Jeder Versuch des Auftrags legt dieselbe Abweichung erneut vor; die Bestandsaufnahme überspringt eine in dieser `desiredVersion` schon beantwortete |
| Vorlage scheitert oder fehlt | B, `PRV-CT-100` | Wie `REPORT_ONLY`: Der laufende Auftrag wird `VERIFIED`; die Vorlage steht mit `DRIFT_DETECTED` im Audit (`SPEC-679` Nr. 2) | Auftrag bricht ab; gilt als `RESTORE`; Audit-Ereignis fehlt |
| Geheimes Listenfeld | B, `PRV-CT-100` | Entfällt ein Eintrag eines Felds mit `UNION` und `secret`, enthält der geschriebene Wert ihn nicht | Kein Auftrag beim Entfall eines Eintrags |
| Unbekannter Ausgang | B, `PRV-CT-101`, Connector ohne bestandenen Fall `PTC-CT-15`, je `CONVERGENT_SET`, `IDEMPOTENCY_KEY`, `CONDITIONAL_WRITE` | Schreiben ohne a endet `UNKNOWN`, danach entfernt der Test b. Nach nachgewiesener Fortsetzung: Ist a weg, `VERIFIED` ohne weiteren Aufruf; steht a noch, enthält der nächste Aufruf weder a noch b. Bei `IDEMPOTENCY_KEY` trägt er einen neuen Schlüssel und beginnt erst, wenn der erste Ausgang feststeht | Alter Inhalt erneut gesendet; neuer Inhalt mit altem Schlüssel; Beginn vor feststehendem Ausgang |
| Lebende Schutzmaßnahme | B, `PRV-CT-102` | Von Hand eingefügtes x wird ohne Vorlage entfernt, auch beim zweiten Mal nach einer Bestandsaufnahme, b bleibt weg; nach dem Ende der Maßnahme ist x eine Abweichung | Wartet auf eine Antwort; wirkt allein in ihrer ersten Sollversion |
| Aktivsein | B, `PRV-CT-102` | `onLastDemand = DISABLE` und eine Schutzmaßnahme mit `DISABLE`: je genau ein `DISABLE`, `VERIFIED`. Von Hand wieder aktiviert: Abweichung mit `activeDiffers` ohne `presenceDiffers`; Ressource gelöscht: umgekehrt | Aktivsein nicht geführt; als `presenceDiffers` gemeldet |
| Letzter Bedarf mit `RETAIN` | B, `PRV-CT-102` | Alles bestätigt: kein Aufruf. Danach neuer Bedarf allein mit b und mit Vollständigkeitsbeleg: a ohne Vorlage entfernt. Anlage dauerhaft gescheitert und verworfen: kein Löschauftrag | Bestätigtes gilt als entfallen; Bestätigtes gilt auch nach dem neuen Bedarf als verlangt; nie hergestellte Anwesenheit ist zu entfernen |
| Sperren | B, `PRV-CT-102` | Erweiterungssperre und `RESTORE`: x entfernt, b erst nach ihrem Ende. Nach einem Restore mit Angabe kein Aufruf für ein bestätigtes, fehlendes a; nach `RESTORE` `HELD` bis zur Freigabe; ein Entzug läuft sofort | Erweiternder Auftrag unter der Erweiterungssperre; Rückführung läuft unter der Restore-Sperre |
| Nur das genannte Mitglied | Connector-Vertrag am Fake-Connector, `PTC-CT-12` | Allein das genannte Mitglied ändert sich, wenn ein früheres fehlt und ein fremdes zusätzlich steht; mit `VERSION_TAG` wird bei einer Änderung zwischen Lesen und Schreiben nicht geschrieben oder neu gelesen | Gemerkte Liste geschrieben; trotz geändertem Stand geschrieben |

**Bau-Zellen zum Entzug und zur Wiederholung nach unbekanntem Ausgang** (`SPEC-677` Nr. 3, `SPEC-678` Nr. 2;
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)). Der Fake-Connector wirkt
steuerbar verspätet, die Frist ist 10 Minuten, die Uhr gestellt. Den Teil von `iam` trägt
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), Zugang und Ablösung tragen
[slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) und
[slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Entzug sofort | B, `PRV-CT-130` | `ADD_MEMBER` a `UNKNOWN`, neues Soll ohne a und mit b: älterer Auftrag `DISCARDED`, Entzug von a sofort gesendet, b nicht hinzugefügt | Entzug wartet auf die Frist; Erweiterung läuft mit |
| Erst nach der Frist bestätigt | B, `PRV-CT-130` | Der Entzug ist vor der Frist nicht `VERIFIED`; wirkt der alte Aufruf, folgt ein zweiter Entzug; nach der Frist und einem Lesen ohne a `VERIFIED`, danach b | `VERIFIED` nach dem ersten Lesen; zurückgekehrtes Recht nicht erneut entzogen; offener Aufruf endet mit dem Verwerfen des Auftrags |
| Anlage ohne Treffer | B, `PRV-CT-130` | Anlage `UNKNOWN`, neues Soll deaktiviert, Lesen ohne Treffer: nicht `VERIFIED`; das Konto erscheint und wird deaktiviert | Kein Treffer erfüllt den Entzug |
| Mitgeschriebene Werte | B, `PRV-CT-130` | Connector schreibt die Mitglieder als Ganzes, Entzug von a `UNKNOWN`, danach Entzug von c: vor der Frist nicht `VERIFIED` | `removesOnly` allein aus der Art der Operation |
| Worker endet ohne Ergebnis | B, `PRV-CT-130` | Nach dem Senden von `ADD_MEMBER` a endet der Worker; nach Ablauf der Lease wird a entzogen, `VERIFIED` erst nach der Frist ab der Übernahme | Offener Aufruf erst mit dem Ergebnis gespeichert; Frist ab dem Senden |
| Zählung der Versuche | B, `PRV-CT-130` | `attempts` steigt allein mit Schreibaufrufen | Erneutes Lesen zählt |
| Derselbe Auftrag | B, `PRV-CT-131` | `ADD_MEMBER` a ohne Wirkung: nach einem Lesen sofort erneut gesendet und `VERIFIED`; die späte Wirkung ändert nichts | Derselbe Auftrag wartet auf die Frist |
| Neuer Bedarf nach Entzug | B, `PRV-CT-131` | `REMOVE_MEMBER` a `UNKNOWN`, Lesen ohne a: sofort `VERIFIED`. Neuer Bedarf mit a und ein neutraler Auftrag warten mit `WRITE_LOCKED` in `RETRYABLE`, `attempts` gleich, eine Meldung, und laufen nach der Frist | Neuer Bedarf läuft vor der Frist; Warten zählt oder endet `QUARANTINED` |
| Ohne sichere Wiederholung | B, `PRV-CT-131` | `NONE`: keine Wiederholung, `QUARANTINED` | `NONE` gilt wie `CONVERGENT_SET` |
| Ohne Beleg | B, `PRV-CT-132`, letzter Satz | Connector ohne bestandenen Fall `PTC-CT-15`: Entzug nicht gesendet, `PROTECTIVE_MEASURE_BLOCKED` | Entzug ohne Beleg gesendet |
| Wiederholbare Aufrufe | Connector-Vertrag am Fake-Connector, `PTC-CT-15` | Jede einschränkende Operation zweimal, für `CONVERGENT_SET` auch jede andere samt Anlage: gleicher Endzustand, kein dauerhafter Fehler, kein zweites Objekt | Zweites Entfernen `REJECTED`; zweite Anlage erzeugt ein Objekt |

**Bau-Zellen zu den Teilen einer Zielbindung und zur neuen Fassung** (`SPEC-675` Nr. 1, Nr. 3 und Nr. 5, `SPEC-678`,
`SPEC-679`; [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md)). `BindingScope`, `ScopePart`, `leftParts` und
`partField` stehen im ersten Signaturstand. Der Teil von `iam` liegt in slice-660, `proposed` in slice-656, `accessId`
in slice-657, `causes` und `confirmedAt` in slice-658, die vorgelegte Nachfolgerin in slice-659.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Form des Umfangs | B, `PRV-CT-106` | Jede unzulässige Form ist `SCHEMA_VALIDATION_FAILED`, genau an der Grenze gelingt; `*` gilt wörtlich; andere Reihenfolge ergibt dieselbe Ablage | je Regel: Prüfung fehlt; Muster ausgewertet |
| Überschneidung | B, `PRV-CT-106` | Gegen einen anderen Mandanten und eine andere Fachdomäne: letzter Teil gleich, Alias, enthaltend, enthalten, ohne Aussage: `BINDING_OVERLAP` ohne Namen; getrennt nach Aussage je Art gelingt | Allein der erste Teil verglichen; ohne Aussage getrennt |
| Aussage je Art | B, `PRV-CT-106` | Verletzte Form ist `SCHEMA_VALIDATION_FAILED`; Aliasse neben der Aussage und `Prod` gegen `prod` ohne Form sind `BINDING_OVERLAP` | Aussage je Art geht einem Alias vor; Aussage ohne Form trennt |
| Gleichzeitige Freigabe | B, `PRV-CT-106` | Zwei Freigaben mit gemeinsamem Teil: eine gelingt | Prüfung ohne Sperre |
| Teil im Ziel außerhalb | B, `PRV-CT-107` | Erweiterung, `REMOVE_MEMBER` und `DELETE` ohne Aufruf, `QUARANTINED` mit `FIELD_NOT_MANAGED`, die beiden letzten gemeldet; nach Entfall und `RESUME` `VERIFIED` | Nur die Teile des Solls geprüft; einschränkende Operation übergeht die Prüfung; Entzug nicht gemeldet |
| Teile nicht bestimmbar | B, `PRV-CT-107` | Feld fehlt oder Verhältnis unbekannt: `WRITE_LOCKED`; leere Liste mit Soll in p1 gelingt; Anlage ohne nachgewiesene Bestimmung `CAPABILITY_MISSING` ohne Aufruf | Fehlendes Feld gilt als leer |
| Abweisung durch den Connector | B, `PRV-CT-107` | `FIELD_NOT_MANAGED` bzw. `WRITE_LOCKED`: `QUARANTINED` mit diesem Code, beim Umhängen gemeldet | Abweisung gilt als vorübergehend |
| Bedarf außerhalb | B, `PRV-CT-107` | Wechsel von p1 nach p2 gelingt; Bedarf mit p9 `FIELD_NOT_MANAGED`, fachliche Änderung zurückgerollt | Erfassung prüft Teile nicht |
| Nicht lesbarer Teil | B, `PRV-CT-108` | Lauf `INCOMPLETE`, nichts abwesend oder verwaist, keine Entfernung; danach lesbar `COMPLETE` | Nicht lesbarer Teil übersprungen |
| Geltende neben vorgelegter | B, `PRV-CT-109` | `state`, `version` und Umfang gelten weiter, Entzug und Erweiterung `VERIFIED`, Bedarf im neuen Teil abgewiesen; gleiche Person `FOUR_EYES_VIOLATION` | Vorlage setzt die Bindung auf `PROPOSED` |
| Freigabe zwischen zwei Aufrufen | B, `PRV-CT-109` | Zweiter Aufruf nicht mit alter Session, `attempts` gleich, danach `VERIFIED`; `bindingId`, `resourceId`, Eigentum und Schreibsperre gleich. Ebenso bei allein geändertem `configurationDigest` | Alte Session behalten |
| Stände der Fassungen | B, `PRV-CT-109` | Ersetzte, mit dem Inhalt der geltenden verworfene und nach `blockBinding` oder Versionssperre entfallene Vorlage: Freigabe `OBJECT_VERSION_CONFLICT`, keine `version` doppelt; danach gelingt eine neue. Geänderte Klasse `SCHEMA_VALIDATION_FAILED` | Vorlage überdauert die Sperre; Vorlage verlangt den höchsten statt den geltenden Stand |
| Restore und Schweigen | B, `PRV-CT-111` | Restore vor die Freigabe eines Teils: Umfang der Sicherung gilt, Entzug läuft, Erweiterung `HELD`. Kein Name eines Teils in Audit, Fehlern, Logs und Metriken der Fälle dieses Slice; der Datensatz je `version` zeigt ihre Teile | Audit nennt einen Teil |
| Teile am Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-14` | Wie in `SPEC-682`: je Teil eigene `externalKey`, `UNREADABLE` ohne Leserecht, Teil außerhalb genannt, Anlage und Wechsel mit p9 `REJECTED` ohne schreibenden Aufruf | `externalKey` ohne Teil; Teile bei der Anlage nicht geprüft; Teile außerhalb weggelassen; nicht lesbarer Teil übersprungen |
| Entfallender Teil bis slice-659 | B, Übergangsfall ohne Kennung | Vorlage ohne einen bisherigen Teil und Vorlage mit `leftParts`: `SCHEMA_VALIDATION_FAILED`, geltende Fassung unverändert. In slice-659 ersetzt `PRV-CT-110` den Fall | Vorlage angenommen |

**Bau-Zellen zur Konfiguration des Connectors** (`SPEC-674` Nr. 1, `SPEC-675` Nr. 3 b) und Nr. 5 b), `SPEC-678` Nr. 1
und Nr. 2; [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md)). `configurationDigest` steht im
ersten Signaturstand. Befund in Lesesicht und Bericht prüft slice-656, `accessId` slice-657, `iam` slice-660.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Prüfwert | Connector-Vertrag am Fake-Connector, `PTC-CT-13` | Fehlende, nicht erreichbare, unter gleichem Wert veränderte Konfiguration und Bindung ohne Wert: `CONNECTOR_CONFIGURATION_INVALID` ohne Zielaufruf; andere Adresse in der Konfiguration ohne Wirkung; Ausfall nach dem ersten Zielaufruf nie `RETRYABLE` | Adresse aus der Konfiguration; Name statt SHA-256; Schlüssel und Werte ohne Trennung aneinandergehängt; `RETRYABLE` nach einem Teilschritt |
| Nachweis je Konfiguration | B, `PRV-CT-105` | Zwei Bindungen mit verschiedenen Werten: je Session der eigene, Garantien je Wert; falsche Form `SCHEMA_VALIDATION_FAILED` | Nachweise allein nach `connectorVersion` |
| Freigabe eines anderen Werts | B, `PRV-CT-105` | Ohne Nachweis oder ohne `PTC-CT-08` für das Paar, auch von leer zu einem Wert: `CAPABILITY_MISSING`, die geltende Fassung führt den Entzug aus. Bis zur Freigabe gilt der alte, danach der neue Wert | Freigabe ohne `PTC-CT-08`; Vorlage sperrt die geltende |
| Paar zweier Konfigurationen | Connector-Vertrag am Fake-Connector, `PTC-CT-08` | Die neue Konfiguration liest dieselbe stabile Zielkennung, dieselben Feldwerte und Mitglieder; für einen Rückwechsel nach Restore auch umgekehrt. Das Paar einer Ablösung trägt slice-659 | Andere Schreibweise der Mitglieder; Rückwechsel ohne eigenen Nachweis |
| Abwesenheit nach dem Wechsel | B, `PRV-CT-105` | `ABSENT` erfüllt keinen Entzug und legt nichts an, bis ein `FOUND` vorliegt, auch bei einer gesendeten, unbeantworteten Anlage. Mit `RETRYABLE` beantwortete und nie gesendete Anlagen laufen | `ABSENT` zählt sofort; mehrdeutig auch für nie Angelegtes; unbeantwortet gilt als nie gesendet; abgewiesene Anlage bleibt mehrdeutig |
| Zwei Instanzen | B, `PRV-CT-105` | Instanz ohne Nachweis oder mit `CONNECTOR_CONFIGURATION_INVALID`, bei `read` und `apply`: `RETRYABLE`, `attempts` gleich, keine Sperre; die andere führt aus. Meldet erst der zweite Aufruf den Code nach `UNKNOWN`, bleiben Schreibsperre und Kontext | Fehlender Nachweis endet `QUARANTINED`; nicht verwendbare Konfiguration gilt als mehrdeutig |
| Grenze der Spätwirkung | B, `PRV-CT-105` | Deskriptor 10 s, Nachweis 60 s: gesperrt bis 60 s nach dem Ende, auch nach Freigabe eines Werts mit 10 s | Grenze aus dem Deskriptor; neue Grenze gilt für den alten Aufruf |
| Version und Wert zugleich | B, `PRV-CT-105` | Erneute Vorlage der gesperrten Bindung gelingt; Rückwechsel als neue Fassung | Erneute Vorlage weist den anderen Wert ab |
| Restore auf früheren Wert | B, `PRV-CT-105` | Entzug wartet mit `CAPABILITY_MISSING`, keine Anlage, kein Bestandslauf; auch nach Freigabe des mittleren von drei Werten; nach der des spätesten `VERIFIED`. Umkehrung belegt oder geltender Wert erneut freigegeben: läuft | Späterer Wert nicht beachtet; allein der nächste Wert zählt; jede Freigabe beendet das Kennzeichen |

**Bau-Zellen zum gemeinsamen Commit mit eigenen Datensätzen** (`SPEC-446` Nr. 7 d), `SPEC-675` Nr. 5 c);
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Ein Commit | B, `PRV-CT-103` | Genehmigung, Bedarf und Audit in einem Commit; Fehler nach `audit` und `record`: nichts davon | `audit` schreibt in eigener Transaktion |
| Umgekehrte Reihenfolge | B, `PRV-CT-103` | Zwei gleichzeitige Transaktionen über dieselben Ressourcen: beide Ergebnisse vollständig | Konflikt nicht wiederholt |
| Bezug zur Freigabe | B, `PRV-CT-103` | Erstübernahme durch eine externe Fachdomäne: Auftrag und Bezug in einem Commit; Abbruch davor: keines | Bezug entsteht nach dem Commit des Auftrags |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Sollzustand je Ressource | einer freigegeben · Konflikt · priorisierte Schutzmaßnahme · Schutzmaßnahme mit ausstehendem erweiterndem Auftrag, mit und ohne Vollständigkeitsbeleg |
| Form der Schutzmaßnahme | Mitglied entfernen · `ABSENT` · `DISABLE`; je vorrangig mit Beleg · vorrangig ohne Beleg · nicht vorrangig (Z-01 bis Z-10, Z-28, Z-29) |
| Bedarf | mehrere · einer entfällt · letzter entfällt |
| Ausgang des Schreibaufrufs | bestätigt und gelesen · nur bestätigt · unbekannt · verspätet wirksam · Worker endet ohne Ergebnis; vor · nach der Frist |
| Älterer Auftrag der Ressource | keiner · ausstehend · Schreibaufruf läuft · Ausgang unbekannt |
| Zielfähigkeit | Wiederholung sicher · nicht sicher |
| Beleg der Wiederholung | `PTC-CT-15` bestanden · nicht; offene Aufrufe allein entfernend · auch anderes |
| Umfang der Bindung | `target` · ein Teil · mehrere; im Ziel innerhalb · außerhalb · nicht bestimmbar · nicht lesbar |
| Fassung der Bindung | allein geltende · daneben vorgelegte · ersetzt · entfallen |
| Konfiguration | keine · freigegebener Wert · anderer Wert mit · ohne Nachweis · früherer Wert nach Restore |
| Umsetzung des Connectors in der Instanz | freigegebene · andere Identität oder Version · fehlt |
| Initialisierung | mit Restore-Angabe · ohne |
| `RestoreHold` der Fachdomäne | nicht umgesetzt · umgesetzt mit `NONE` · `ACTIVE` · `RETAINED` |
| Operationen eines gemischten Auftrags je Stand von `RestoreHold` | alles zulässig · erlaubender Teil unzulässig; `NONE` (Z-30) · `ACTIVE` und `RETAINED` (Z-27) |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`; je schon einmal `ACTIVE` · nie |
| Anstoß | Schleife vor dem Startsignal · danach · zwei Instanzen · nicht gebunden |
| Bestandslauf | läuft durch · Bearbeitung abgebrochen · Bindung vor der Bearbeitung gesperrt |
| Quelle der Zugangsdaten | Test · keine (G-1) |
| Stand eines Inhalts | hinzuzufügen · bestätigt · zu entfernen; Inhalt ist Anwesenheit, Aktivsein, Mitglied, Eintrag eines Felds mit `UNION`, Wert eines anderen Felds oder ein Feld mit `secret` als Ganzes |
| Abweichung | keine · Inhalt fehlt · zusätzlich · beides · Ressource fehlt; gefunden durch Auftrag · Bestandsaufnahme |
| Antwort des `DriftHandler` | `RESTORE` · `RESTRICT` · `REPORT_ONLY` · scheitert · nicht umgesetzt |
| Komposition | ohne IAM (G-4) |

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
| Vorgang am Vollständigkeitsbeleg | die zehn Zeilen der Tabelle in `SPEC-676` Nr. 1 g) für die Beispiel-Fachdomäne |
| Entfernung | belegter Entzug von Inhalt · belegtes Deaktivieren · Löschen · gefolgerte Entfernung |
| Bisherige Einstufung | erster Abgleich · bestätigt · verwaist; aktuelle Schutzfakten tragen frühere Einstufung · ändern sie |
| Freigegebener Sollzustand | Anwesenheit · Abwesenheit; Operation und Felder freigegeben · fehlen oder liegen außerhalb des Umfangs |
| Behandlung | keine Freigabe · fachlich autorisierte und freigegebene Behandlung · ausdrücklich freigegebene Entfernung; individuelle generische Erstübernahme · individuelle IAM-Zuordnung · bereits freigegebene IAM-Automatik (slice-507) |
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
| Negative (mehrdeutig) | B | `PRV-CT-42` | Nicht eindeutig bestimmbare aktuelle Identitäts-/Eigentumsfakten einschließlich tatsächlich beobachteter mehrerer passender Objekte: mehrdeutig, Situationsmeldung und Sperre, keine Zieländerung; keine neue Treffermengen-Form vorausgesetzt. Bei einem tatsächlich durch mehrdeutig gesperrten fachlich autorisierten Schutzauftrag werden zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik, fortbestehender Situationsbefund und maßgeblicher Auftragsausgang beobachtet. Ein zweiter Auftrag auf der deshalb gesperrten Ressource liest erneut: bei fortbestehender Mehrdeutigkeit derselbe Ausgang wie der erste; bei eindeutigem Befund endet die Situationssperre, und er läuft. |
| Negative (fremd) | B | `PRV-CT-43` | Eindeutig bestimmter Fremdtreffer ohne freigegebene Übernahme: fremd, gemeldet, unverändert. |
| Boundary (außerhalb-der-Verwaltung) | B | `PRV-CT-44` | Aktuell eindeutig außerhalb liegender, zuvor verwalteter Bestand: außerhalb-der-Verwaltung, Meldung, keine Übernahme oder Zieländerung. Bei fachlich autorisierter dadurch unzulässiger Schutzwirkung zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; konkreter Auftragsausgang bleibt. |
| Boundary (verwaist, geteilte Ressource) | B | `PRV-CT-45` | Einer von mehreren Bedarfen entfällt: Ressource bleibt mit dem aus den übrigen Bedarfen abgeleiteten Soll erhalten. |
| Boundary (verwaist, letzter Bedarf) | B | `PRV-CT-46` | Vollständiger letzter Bedarfsentfall bei vorhandenem eigenem Objekt: verwaist und gemeldet unabhängig von RETAIN/DISABLE/REMOVE. Bei REMOVE ohne autorisierte Löschvorgabe oder Löschfreigabe bleibt die Ressource erhalten, `REMOVAL_NOT_AUTHORIZED`; bei RETAIN und DISABLE entsteht dieser Code nicht; erlaubte Behandlung wird auditiert. |
| Boundary (unvollständige Bestandsaufnahme) | B | `PRV-CT-47` | Unvollständige Bestandsinformationen liefern weder Verwaist- noch Abwesenheitsbeleg; keine darauf gestützte Entfernung. |
| Boundary (unvollständige Bedarfsermittlung) | B | `PRV-CT-48` | Jede Zeile der Tabelle nach SPEC-676 Nr. 1 g), für die Beispiel-Fachdomäne: Beleg, Auftrag und Zielwirkung wie dort. Beispiel-Fachdomäne: Ermittlung aus dem eigenen regulären Bestand mit mehreren lebenden Quellen über die gebundenen Aufrufstellen derselben `record`-Signatur; leere Tabelle, abweichende Menge, Rollback, einzelne reguläre Änderung und unvollständige Seitenlesung begründen keinen Beleg. Die unvollständige Ermittlung einer Ressource lässt eine zweite belegt, deren Entfernung läuft. Ohne Beleg wird die gefolgerte Entfernung zurückgehalten, gemeldet und nach der Nachermittlung ausgeführt; ein vorher belegter Entzug eines Mitglieds läuft auf der bestätigten Ressource. Ohne Vollständigkeitsbeleg endet das Löschen einer bestätigten Ressource mit `REMOVAL_NOT_AUTHORIZED`, ohne belegten lebenden Bedarf jeder Auftrag mit `WRITE_LOCKED`, beide in `QUARANTINED`. Erweiterungssperre ohne Beleg: `ADD_MEMBER` für X und für Y stehen aus, eine Schutzmaßnahme gegen X, die unter den geführten Bedarfen als einzige die höchste `priority` trägt, wird erfasst; der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, der Fake-Connector zeichnet kein `ADD_MEMBER` auf, ein belegter Entzug von Z läuft, `PROTECTIVE_MEASURE_BLOCKED` ist gemeldet; ebenso nach einem Restore dieses Stands, auch nach Freigabe der Restore-Sperre. Mit der Nachermittlung läuft zuerst der Entzug von X; Y folgt danach, wenn kein lebender Bedarf X verlangt, sonst bleibt es gesperrt. Entfällt ohne Schutzmaßnahme der letzte geführte Bedarf für ein noch ausstehendes Mitglied, wird es nicht hinzugefügt. Restore mit Angabe: offener Entzug des Sicherungsstands sofort, ohne Aufbau. Erstabgleich, zuvor bestätigt und zuvor verwaist ohne Beleg, jeweils mit und ohne lebenden Bedarf: bestätigt bei lebendem Bedarf, sonst mehrdeutig, gesperrt und gemeldet. Eine dadurch gesperrte autorisierte Schutzmaßnahme hat zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. |
| Negative (aktuelle Schutzfakten) | B | `PRV-CT-49` | Vorrang aktueller Unlesbarkeit, Widersprüche, eindeutig fremden Bestands und eindeutiger Verwaltungsgrenze vor früher bestätigt, bei unvollständigem Bedarf. Jede aktuelle Schutzsituation hat ihre Meldungs- und Schreibfolge. Fremdtreffer außerhalb erhält außerhalb-der-Verwaltung. |
| Boundary (Zielabwesenheit und letzter Bedarf) | B | `PRV-CT-50` | Nachgewiesene Abwesenheit mit entfallenem letztem Bedarf und freigegebenem Abwesenheitssoll: ziel-fehlend, Soll erfüllt, keine Zieländerung. |
| Boundary (gewünschte Abwesenheit) | B | `PRV-CT-51` | Ziel bereits abwesend und Abwesenheit Soll: erfüllt ohne Schreibzugriff. |
| Boundary (Wiederaufnahme mit Eigentumsbeleg des Auftrags) | B | `PRV-CT-52` | Tatsächlich belegbare Wirkung des konkreten ursprünglichen Aufrufs bei unbekanntem Ausgang: vollständige Sollverifikation statt erneuter Anlage; allgemeines Eigentum ohne Auftragsbezug allein genügt nicht. |
| Negative (unbestimmbarer Auftragsbeleg) | B | `PRV-CT-53` | Nur allgemeiner Eigentumsbeleg ohne Zuordnung zur konkreten Wirkung: unbekannter Ausgang bleibt. Sichere Fortsetzung nur nach gebundenem Nachweis, andernfalls Sperre oder Quarantäne; erwartete Werte allein reichen nicht. |
| Negative (Wiederholung ohne Nachweis) | B | `PRV-CT-54` | Keine nachgewiesene Wiederaufnahmegarantie: gesperrt oder quarantänisiert, keine Wiederholung allein aufgrund Schlüsselgleichheit/Zeitablauf; autorisierte auditierte Entscheidung allein unter geltenden Schutzgrenzen. |
| Boundary (Idempotenzschlüssel) | B | `PRV-CT-55` | Garantierter idempotenter Wiederaufnahmevertrag einschließlich verspäteter Wirkung: eine fachliche Wirkung und tatsächlich feststellbares Ergebnis. |
| Boundary (bedingtes Schreiben) | B | `PRV-CT-56` | Nachgewiesener bedingter Wiederaufnahmevertrag: Bedingungsausgang und Zielzustand verifiziert, keine zweite fachliche Wirkung. |
| Boundary (CONVERGENT_SET) | B | `PRV-CT-57` | Nach nachgewiesener Wirkungsfrist erneut lesen; Ist gleich Soll: verifizieren; Ist abweichend: unter geltenden Schreibprüfungen fortsetzen. Vor der Frist gilt der Schutzvertrag, ausgenommen `SPEC-677` Nr. 3 d) und e). |
| Boundary (Erstübernahme) | B | `PRV-CT-58` | Tatsächliche individuelle Vorschau und konkrete autoritative Freigabe im fachdomäneneigenen Bestand, gebundener `adopt`-Aufruf über dieselbe Driving-Port-Form und tatsächliche Auftragsaufnahme über den vorhandenen fachdomäneneigenen `OrderStore`. Geprüft werden identischer stabiler Ressourcen-/Zielbezug, freigegebene `managedFields`/`managedMembers`, Soll-/Bindungsrevision und sämtliche tatsächlichen Schreiboperationen samt Feldwerten und Mitgliederwirkungen. Unterstützte freigegebene Marker plus notwendige Änderungen in derselben Übernahmeoperation, vollständige Verifikation und Neuklassifikation; offene/unbekannte Übernahme liefert keinen erfolgreichen ADOPTED-Beleg, Wiederaufnahme erzeugt keine zweite Absicht. Je einzeln fehlender/abweichender konkreter Freigabebeleg für Zielidentität, Mandanten-/Bindungsbezug, verwalteten Feld- bzw. Mitgliederumfang, Sollversion, konkreten Feldwert oder Mitgliedsentfernung lässt trotz sonst passenden erlaubten Bedingungen Aufnahme/Versand aus; tatsächliche autoritative Entscheidung, Auftragsspeicher, Zielwirkung und erneute Freigabe werden am regulären Pfad beobachtet. Auch entzogenes Freigaberecht nach Aufnahme verhindert den nächsten Versand. |
| Negative (Erstübernahme ohne Freigabe) | B | `PRV-CT-60` | Eindeutiger Fremdtreffer mit fremden Merkmalen, ohne lokalen Beleg und ohne Freigabe: fremd, gemeldet, unverändert. Widersprechende fremde Merkmale verhindern auch eine sonst freigegebene Übernahme. Bei fachlich autorisierter dadurch unzulässiger Schutzwirkung zusätzlich `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; konkreter Auftragsausgang bleibt. |
| Boundary (Zuordnung ohne Treffermenge) | B | `PRV-CT-61` | Eindeutige belegbare Zuordnung mit lebendem Bedarf auch ohne Treffermenge: bestätigt; Klassifikation aus vorhandenem Eingang ohne Zusatzabfrage. |
| Negative (nicht lesbar und nicht klassifizierbar) | B | `PRV-CT-62` | Nicht-Lesbarkeit oder nicht eindeutig bestimmbare Information: mehrdeutig, Sperre, Meldung, unverändert. Beim dadurch verhinderten fachlich autorisierten Schutzauftrag zusätzlich beobachtete `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik, konkreter Auftragsausgang bleibt. |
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
| `SPEC-677` Nr. 1 e) (`PRV-CT-05`) | `ADD_MEMBER` für X gesendet, Wirkung und Antwort am Fake-Connector zurückgehalten: Der jüngere Entzug von X ruft bis zur Antwort nichts auf und endet nicht `VERIFIED`, bevor der ältere Auftrag abgeschlossen ist; danach fehlt X im Ziel | Die Prüfung auf ältere Aufträge in `IN_PROGRESS` und `RECONCILING` entfällt: Der Entzug liest X als abwesend und endet `VERIFIED`, danach wirkt `ADD_MEMBER` |
| `SPEC-677` Nr. 2 d), e) (1) | Zweiter Auftrag liest erneut und endet bei fortbestehendem Befund wie der erste; nach Aufklärung läuft er | Gespeicherte Situationssperre weist vor dem Lesen mit `WRITE_LOCKED` ab |

**Ergänzende Bau-Zellen zu `SPEC-676` Nr. 3 und `SPEC-677` Nr. 1 e), Nr. 2 e).** Träger ist B, der Teil von `iam` steht
in [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); der genannte Fall trägt die Zelle als
Teilfall. Beobachtet wird, was der Fake-Connector bzw. das IAM-Ziel aufzeichnet, dazu Auftrag, Bestand und Meldung. Die
Zuordnung Satz zu Zelle steht in §3 von 573.

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|---|---|
| Z-01 | `SPEC-676` Nr. 3 Absatz 1, b) letzter Satz | B, `PRV-CT-19` | Vorrangige Schutzmaßnahme gegen X mit Beleg, daneben zwei Bedarfe mit ungleichem `EXCLUSIVE`-Wert für ein Feld und ein belegter Entzug von Z: Der Fake-Connector zeichnet allein den Entzug von X auf; Feld und Z bleiben bis zur Auflösung unverändert, `PROVISIONING_CONFLICT` ist gemeldet | Konfliktsperre hält auch die vorrangige Maßnahme auf; Maßnahme gibt die übrigen Änderungen der Ressource frei |
| Z-02 | `SPEC-676` Nr. 3 Absatz 2 (nicht vorrangig) | B, `PRV-CT-19` | Schutzmaßnahme gegen X neben einem Bedarf, der X verlangt, je mit niedrigerer und mit gleicher höchster `priority`: kein Schreibaufruf, X bleibt im Ziel, `PROVISIONING_CONFLICT` und `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; verlangt danach kein Bedarf X mehr, läuft der Entzug | Gleichstand zählt als Vorrang; verlangtes Mitglied gegen dessen Entfernen gilt nicht als Konflikt; Sicherheitsmeldung entfällt |
| Z-03 | `SPEC-676` Nr. 3 Absatz 1 (Schreibsperre) | B, `PRV-CT-19` | Connector ohne bestandenen Fall `PTC-CT-15`: Unbekannter Ausgang eines früheren Aufrufs, danach vorrangige Schutzmaßnahme: kein Schreibaufruf, `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; nach dem Nachweis sicherer Fortsetzung läuft der Entzug. Mit bestandenem Fall gilt „Entzug sofort“ (unten) | Maßnahme umgeht die Schreibsperre; Meldung entfällt |
| Z-04 | `SPEC-676` Nr. 3 a) letzter Satz | B, `PRV-CT-19` | Entzug von X ist `VERIFIED`, die Maßnahme lebt; ein neuer Bedarf verlangt X und Y: Die Sperre beginnt mit dessen Transaktion, kein `ADD_MEMBER` für X oder Y, `PROVISIONING_CONFLICT` gemeldet | Sperre wird allein beim Erfassen der Maßnahme geprüft |
| Z-05 | `SPEC-676` Nr. 3 a) (2) | B, `PRV-CT-48` | Ohne Beleg verlangt kein geführter Bedarf X, einer verlangt Y: Nach der Schutzmaßnahme gegen X wird auch Y nicht hinzugefügt | Sperre verlangt einen bekannten widersprechenden Bedarf |
| Z-06 | `SPEC-676` Nr. 3 b), `SPEC-677` Nr. 1 (neutral) | B, `PRV-CT-19` und `PRV-CT-48` | In beiden Fällen nach a): Ein ausstehender neutraler Auftrag (Feld ohne `grants`) endet `DISCARDED` mit `ORDER_SUPERSEDED`; weder er noch eine neue Änderung des Felds noch `RESTORE` einer Abweichung des Felds führt zu einem Schreibaufruf; nach Ende der Sperre wird der geltende Wert geschrieben | Sperre erfasst allein `EXTENDING`; der Weg über `DriftHandler` prüft die Sperre nicht |
| Z-07 | `SPEC-676` Nr. 3 b) (offener belegter Entzug) | B, `PRV-CT-19` und `PRV-CT-48` | Der überholte Auftrag trägt einen belegten, noch nicht gesendeten Entzug von Z: Ein neuer einschränkender Auftrag entzieht Z während der Sperre, Z fehlt danach im Ziel | Entzug geht mit dem überholten Auftrag verloren |
| Z-08 | `SPEC-676` Nr. 3 c) (ausdrücklicher Entfall) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt X und Y, die Fachdomäne nennt die Maßnahme in `removed`, je mit und ohne Beleg: Die Sperre endet in dieser Transaktion mit neuer `desiredVersion`, X und Y werden hinzugefügt, das neutrale Feld wird geschrieben. Gegenproben: Eine Erfassung, die die Maßnahme nur nicht nennt, beendet die Sperre nicht; bleibt ein Konflikt nach Nr. 2, folgt kein Schreibaufruf | Sperre endet allein mit dem Beleg; nicht genannte Maßnahme gilt als entfallen; Ende der Sperre hebt auch die Konfliktsperre auf |
| Z-09 | `SPEC-676` Nr. 3 c) letzter Satz | B, `PRV-CT-19` | Vorgestellte Uhr, neu gestarteter Worker, `RESUME` und `DISCARD` eines Auftrags der Ressource: Die Sperre besteht fort, kein erweiternder Schreibaufruf | Sperre steht nur im Arbeitsspeicher; `decide` hebt sie auf; Sperre trägt eine Frist |
| Z-10 | `SPEC-676` Nr. 3 d) (Ablage) | B, `PRV-CT-48` | Der Sicherungsstand kennt die Maßnahme nicht, `ADD_MEMBER` für X steht darin aus; die Fachdomäne wendet die Maßnahme aus der Ablage erneut an: Die Sperre beginnt, X wird auch nach Freigabe der Restore-Sperre nicht hinzugefügt | Erneutes Anwenden erfasst die Maßnahme, ohne die Sperre zu setzen |
| Z-12 | `SPEC-677` Nr. 1 e) (`RECONCILING`, jede Art) | B, `PRV-CT-05` | Der ältere Auftrag steht nach bekanntem Ausgang wegen abweichenden Istzustands in `RECONCILING`: Ein jüngerer einschränkender, erweiternder und neutraler Auftrag ruft je nichts auf, bis der ältere den Zustand verlässt | Prüfung nennt allein `IN_PROGRESS`; Prüfung gilt allein für `RESTRICTING` |
| Z-13 | `SPEC-677` Nr. 1 e) (überholter Auftrag) | B, `PRV-CT-05` | Älterer Auftrag mit zwei Schreibaufrufen, der jüngere entsteht während des ersten: Der zweite wird nicht gesendet. Der ältere endet `DISCARDED`, nie `VERIFIED`, auch wenn er nur einen Schreibaufruf hat | Aktualität wird allein zu Beginn des Versuchs geprüft; überholter Auftrag verifiziert noch und endet `VERIFIED` |
| Z-14 | `SPEC-677` Nr. 1 e) (abgelaufene Lease) | B, `PRV-CT-05` | Connector ohne bestandenen Fall `PTC-CT-15`: Lease des älteren läuft ab, während sein Aufruf ohne Antwort ist: Die Ressource trägt die Schreibsperre nach Nr. 3, der jüngere Entzug schreibt nicht; ist er eine Schutzmaßnahme, wird `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Mit bestandenem Fall gilt „Worker endet ohne Ergebnis“ (unten) | Ablauf der Lease gibt den jüngeren Auftrag ohne Schreibsperre frei |
| Z-15 | `SPEC-677` Nr. 1 e) (andere Zustände) | B, `PRV-CT-05` | Älterer Auftrag je in `PENDING`, `RETRYABLE` mit laufendem Backoff, `HELD` und `QUARANTINED`, je ohne unbekannten Ausgang: Der jüngere Entzug läuft ohne Vorstellen der Uhr | Jeder nicht abgeschlossene ältere Auftrag hält den jüngeren auf |
| Z-16 | `SPEC-677` Nr. 1 e) (Warten) | B, `PRV-CT-05` | Während des Wartens bleiben `attempts` und `code` des jüngeren unverändert, es entsteht keine Abweisung im Audit und keine Meldung `PROTECTIVE_MEASURE_BLOCKED` | Warten endet als `RETRYABLE` mit gezähltem Versuch oder meldet die Maßnahme als gesperrt |
| Z-18 | `SPEC-677` Nr. 2 e) Absatz 1 | B, `PRV-CT-13`, `PRV-CT-42` bis `PRV-CT-44`, `PRV-CT-67` | Der Vorab-Abgleich liefert die Fakten, jede Situation erzwingt ihre Mindestaktion. Mehrdeutig endet mit `WRITE_LOCKED`, fremd mit `OWNERSHIP_MISSING`, außerhalb-der-Verwaltung mit `FIELD_NOT_MANAGED`, je `QUARANTINED` mit Situationsbefund, Meldung und ohne Schreibaufruf | Codes von fremd und außerhalb-der-Verwaltung vertauscht; Mindestaktion wird nur gemeldet, der Schreibaufruf folgt |
| Z-19 | `SPEC-677` Nr. 2 e) (`DELETE`) | B, `PRV-CT-09`, `PRV-CT-13`, `PRV-CT-22`, `PRV-CT-46` | Löschen mit Beleg und Löschfreigabe, je einzeln ohne freigegebene Operation, ohne Fähigkeit und ohne Eigentum: `OPERATION_NOT_RELEASED`, `CAPABILITY_MISSING`, `OWNERSHIP_MISSING`; allein ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`; je `QUARANTINED` | Jede Abweisung eines `DELETE` endet mit `REMOVAL_NOT_AUTHORIZED` |
| Z-22 | `SPEC-677` Nr. 2 e) (Aufklärung) | B, `PRV-CT-42`, `PRV-CT-53` | Ressource mit mehrdeutigem Befund und zugleich Schreibsperre wegen unbekannten Ausgangs: Ein eindeutiger Befund beendet allein die Situationssperre, kein Schreibaufruf bis zum Nachweis nach Nr. 3, ausgenommen nach Nr. 3 d) und e) | Eindeutiger Befund hebt jede Sperre der Ressource auf |
| Z-23 | `SPEC-677` Nr. 2 e) (ohne eigenes Zielobjekt) | B, `PRV-CT-41`, `PRV-CT-43`, `PRV-CT-47`, `PRV-CT-58` | Schreiben ohne nachgewiesenes eigenes Zielobjekt allein bei belegter Abwesenheit mit freigegebener Anlage und bei freigegebener Erstübernahme; nicht lesbares Ziel, unvollständiger Bestand und Fremdtreffer ohne Freigabe: kein `CREATE`, keine Änderung | Nicht lesbar zählt als abwesend; Erstübernahme läuft ohne Freigabe |
| Z-24 | `SPEC-677` Nr. 2 e) (gewünschte Abwesenheit) | B, `PRV-CT-50`, `PRV-CT-51` | Ziel abwesend und Abwesenheit freigegeben: kein Schreibaufruf, `VERIFIED` erst nach dem Lesen. Mit offenem unbekanntem Ausgang einer früheren Anlage: nicht `VERIFIED`, Schreibsperre bleibt | Abwesenheit erfüllt das Soll trotz offenen unbekannten Ausgangs; `VERIFIED` ohne Lesen |
| Z-25 | `SPEC-677` Nr. 2 e) (Bindung des Befunds) | B, `PRV-CT-21`, `PRV-CT-38`, `PRV-CT-39` | Zwischen Vorab-Abgleich und Versand ändert sich der Bindungs- oder Eigentumsstand erkennbar: Vor dem Versand liest der Auftrag erneut und entscheidet nach dem neuen Befund; die übrigen Prüfungen laufen je Schreibaufruf | Befund des ersten Lesens gilt für den ganzen Auftrag |
| Z-26 | `SPEC-677` Nr. 2 e) (Sicherheitsmeldung), `SPEC-676` Nr. 3 Absatz 1 | B, `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60`, `PRV-CT-62` | Autorisierte Schutzmaßnahme, gesperrt durch mehrdeutig, fremd, außerhalb-der-Verwaltung oder fehlenden Beleg, auch bei schon bestehender Situationssperre: `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik neben unverändertem Situationsbefund und Auftragscode; ohne Auftrag allein die Meldung | Meldung nur beim ersten Befund; Meldung ersetzt den Auftragscode; einer der drei Wege fehlt |
| Z-27 | `SPEC-677` Nr. 2 e) letzter Satz, Nr. 2 f) | B, `PRV-CT-25`, `PRV-CT-26` | Der erlaubenden Operation fehlt die Fähigkeit, der Entzug ist zulässig. Getrennte Aufträge: Der Entzug läuft und ist `VERIFIED`. Gemischter Auftrag der Test-Fachdomäne mit `RestoreHold` unter Sperre: Entzug gesendet und verifiziert, danach `HELD` | Prüfungen a) bis e) werten vor dem Entzug den ganzen Auftrag |
| Z-28 | `SPEC-676` Nr. 3 (Form `ABSENT`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die Ressource, eine Schutzmaßnahme verlangt `ABSENT`. (1) Vorrangig, mit Beleg, `DELETE` freigegeben und Löschfreigabe erteilt, eigene Ressource vorhanden: Der Fake-Connector zeichnet allein `DELETE` auf, `PROVISIONING_CONFLICT` ist gemeldet. (2) Vorrangig, mit Beleg, Ressource nachgewiesen abwesend, `CREATE` steht aus: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, kein `CREATE`, auch nicht aus `RESTORE` einer Abweichung. (3) Wie (1) ohne Löschfreigabe: `REMOVAL_NOT_AUTHORIZED`, kein `DELETE`; die Sperre besteht fort. (4) Ohne Beleg, je mit vorhandener und mit abwesender Ressource: weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. (5) Nicht vorrangig: Konfliktsperre, weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt in (2) das `CREATE` | Sperre vergleicht allein Mitglieder: `CREATE` läuft neben der Maßnahme; Vorrang der Maßnahme ersetzt die Löschfreigabe |
| Z-29 | `SPEC-676` Nr. 3 (Form `DISABLE`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die aktive Ressource, `ENABLE` steht aus, eine Schutzmaßnahme verlangt `DISABLE`. Vorrangig mit Beleg: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`; der Fake-Connector zeichnet allein `DISABLE` auf, wenn die Ressource aktiv ist, und kein `ENABLE`, auch nicht aus `RESTORE` einer Abweichung oder nach dem verifizierten `DISABLE`. Ohne Beleg: weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Nicht vorrangig: Konfliktsperre, weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt das `ENABLE`. Die Form, in der ein Bedarf `DISABLE` verlangt, steht vor dem Bau fest (§4) | Sperre vergleicht allein Mitglieder und Vorhandensein: `ENABLE` läuft neben der Maßnahme |
| Z-30 | `SPEC-677` Nr. 2 Satz 1, e) letzter Satz und f), Nr. 4 (gemischter Auftrag bei `NONE`) | B, `PRV-CT-26` | Gemischter Auftrag einer Fachdomäne mit `RestoreHold`, `state` ist `NONE`. (1) Alles zulässig: Beide Teile werden gesendet, der Auftrag wird nie `HELD` und endet `VERIFIED`, wenn ein Lesen beide Teile bestätigt. (2) Der erlaubenden Operation fehlt die Fähigkeit: Der Entzug wird gesendet und durch Lesen verifiziert, die erlaubende Operation nicht gesendet; der Auftrag endet `QUARANTINED` mit `CAPABILITY_MISSING`, nie `VERIFIED` und nie `HELD`. Die Sendereihenfolge der beiden Teile außerhalb von `iam` legt die Spezifikation bei `NONE` nicht fest; der Fall prüft sie nicht | Prüfungen werten den ganzen Auftrag und halten den Entzug auf; der Auftrag geht bei `NONE` nach `HELD`; verifizierter Entzug meldet den ganzen Auftrag als `VERIFIED` |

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
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` | Vertragsfallträger für `PRV-CT-01` bis `PRV-CT-39` außer `PRV-CT-27` und `PRV-CT-32`, mit den Teilfällen dieser Fallkennungen aus Z-01 bis Z-04, Z-06 bis Z-09, Z-12 bis Z-16, Z-18, Z-19, Z-25 und Z-27 bis Z-30; `PRV-CT-20` ohne den Teil gegen ein Ziel von `iam` (slice-660, U-7). Dazu `PRV-CT-98` bis `PRV-CT-102` ohne die Teilfälle der Slices 656 bis 660 und `PRV-CT-114` ohne den Teil mit `iam` (slice-660, U-14), `PRV-CT-103`, `PRV-CT-105` bis `PRV-CT-109`, `PRV-CT-111` und `PRV-CT-130` bis `PRV-CT-132` mit den Teilfällen der Zellen oben. <!-- d-check:ignore --> |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` | Lauf dieser Fälle gegen die Bibliothek mit Beispiel-Fachdomäne und Fake-Connector, darunter `PRV-CT-05` und `PRV-CT-19`. <!-- d-check:ignore --> |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | `PTC-CT-01` bis `PTC-CT-07`, `PTC-CT-08` für zwei Konfigurationen einer Umsetzung und `PTC-CT-12` bis `PTC-CT-15`. |
| Bestehende Signaturprüfungen, `docs/user/ressourcen-provisionieren.md` und `docs/user/eigenen-adapter-schreiben.md` <!-- d-check:ignore (erste Datei geplant) --> | `PRV-CT-67`/`PRV-CT-68`; Vertragsmodul, Prüfwert und Vorhalten früherer Fassungen; dokumentierte Situationsnamen und Mindestaktionen, unveränderte Port-/Connector-Vertragssignaturen der Klassifikation. |

Nennt eine Zelle Fälle beider Vertragsträger der Bibliothek, trägt jede Datei den Teilfall ihrer Fallkennung. Die
Zuordnung folgt der Spalte „Träger, Fall“; ändert sich diese, zieht derselbe Commit die Dateiträger nach.

Die geplanten Dateiträger werden beim Bau in §3 auf die tatsächlich gebauten Dateien nachgezogen. Die regulären
Belegpfade und zuvor gebundenen Sensoren, insbesondere `make test` und `make port-signaturen-check`, gelten vollständig;
die bestehenden IAM-Vertrags- und E2E-Fälle laufen unverändert. Die tatsächliche technische Klassifikationsfunktion und
der Auftragsvollzug werden beide geprüft. Der Fake liefert die vorhandenen `ReadResult`-/`InventoryPage`-Formen; für
einen mehrdeutigen oder unbestimmbaren Sachverhalt bleiben dessen vorhandene Fakten bewusst nicht bestimmbar. Keine
zusätzliche Treffermenge oder zusätzliche Markerfähigkeit wird unterstellt.


Die Fallzuordnung berücksichtigt den Normalpfad der Bibliothek einschließlich tatsächlicher Auftragsverarbeitung,
Zielwirkung, Abgleich und Verifikation. Die reine Klassifikation wird mit vorhandenen Fakten deterministisch geprüft.
Kritische Schutz- und Korrektheitszusagen erhalten die vollständigen unabhängigen Nachweise nach den geltenden
Harness-Konventionen. Kein Fall wird durch die zusätzliche Zuordnung als bereits erbracht gewertet. Die 541-Closure
belegt alle bisherigen und neuen Pflichtläufe auf dem integrierten Produktstand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), alle Ergebnisse stehen vorher in §6:

- Der Architect hat festgelegt, in welcher Form ein Bedarf `DISABLE` verlangt. `SPEC-676` Nr. 3 nennt `DISABLE` als
  Vorgabe einer Schutzmaßnahme; `DesiredState` in `SPEC-675` Nr. 2 kennt allein `presence` mit `PRESENT` und `ABSENT`,
  `fields` und `members`. Z-29 hängt daran.
- Der Architect hat festgelegt, was das Löschen eines Objekts für die Aufträge von `blf-provisioning` bedeutet.
  `blf_prov_order` und Bedarfe anderer Fachdomänen führen Feldwerte und Kennungen; `SPEC-675` bis `SPEC-677` und
  `SPEC-679` sagen nicht, was davon mit dem Objekt entfällt, was mit offenen Aufträgen, einem laufenden Versuch und
  ausstehenden Entzügen geschieht und was nach einem Restore gilt.
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) verlangt den Löschumfang ohne
  Beschränkung auf IAM. Grundlage ist [ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md). Die
  Festlegung steht auf `main` und bringt einen Fall in `SPEC-682` mit; der Planner trägt ihn mit Erwartung und roter
  Mutation in §3 ein, beim Träger B.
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

Die Entscheidung über Abweichung und gewollte Änderung
([ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)) ist gefallen: Der Operator hat sie am
2026-12-23 angenommen, ihr Text steht in der Spezifikation, und §3 führt ihre Fälle und roten Mutationen.

Ebenso angenommen sind [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) und
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md); §3 führt ihre Fälle.
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md) baut
[slice-661](slice-661-eigene-datensaetze-externer-module.md); er liegt in `done/`, bevor dieser Slice startet.

F-1 aus dem [Review der Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0175-0176-0177-0179-review.md)
ist behoben: Nach einem Restore prüft die Bibliothek auch einen dritten Wert der Konfiguration gegen den zuletzt
verwendeten. Die Spezifikation trägt den Satz und den Teilfall in `PRV-CT-105`, und die Zelle „Restore auf früheren
Wert“ in §3 nennt ihn mit roter Mutation.

Drei weitere Entscheidungen bestimmen den ersten Stand der Bibliothek und sind noch offen. Der Slice startet erst, wenn
der Operator über jede entschieden hat:

- Wirkung und Ende der Löschfreigabe,
  [ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md);
- den Löschumfang in der Bibliothek,
  [ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md) Teil A und Teil B;
- die Prüfung auf Überschneidung über Mandanten hinweg,
  [ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil A.

Für jede angenommene steht der Text in der Spezifikation, und der Plan, der ihren Gegenstand baut, führt Fälle und rote
Mutationen in §3; berührt ein Fall die Ablösung, ist das slice-659. Die übrigen Entscheidungen zu externen Fachdomänen
und Stellvertretungen ([ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md),
[ADR-0176](../../adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) mit
[slice-662](slice-662-eigene-typen-fuer-erweiterungen-freigeben.md) und
[ADR-0178](../../adr/0178-typartefakt-der-stellvertretungen.md)) halten den Start nicht auf.

Der eigenständige Harness-Träger
[slice-574](slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md) liegt ebenfalls in `done/`; seine
belegte, verkörperte Aufrufstellen-/Ausgangsregel gilt beim Plan-/Review-Abgleich dieses Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Review von
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) verlangt eine Änderung des
  Connector-Vertrags, die jeder gebaute Connector umsetzen muss; dann trägt ein eigener Slice die Connectoren, und
  dieser behält die Bibliothek.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Bis zum Umzug bestehen zwei Zustandsmaschinen. Ein Fehler, den der Bau hier in der heutigen findet, wird an beiden
  Stellen behoben oder als Vermerk an [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) gegeben.
  — **Ausgang:** bei der Closure.
- [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) lässt eine priorisierte
  Schutzmaßnahme trotz Konflikt zu; eine falsch priorisierte entscheidet einen fachlichen Konflikt. Die Matrix führt das
  Paar Konflikt × Schutzmaßnahme.

- Der Löschumfang in Aufträgen der Bibliothek ist nicht festgelegt (§4; Nachschau R3 der Normpatches zu slice-315,
  N-2). Ohne die Festlegung trägt ein Auftrag einer anderen Fachdomäne Werte eines gelöschten Objekts weiter.
- Die Form von `DISABLE` als Vorgabe eines Bedarfs ist in der Spezifikation nicht festgelegt (§4). Der Architect
  entscheidet sie vor dem Übergang nach `next/`; ohne sie ist Z-29 nicht herstellbar.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` (zwei Belege): Die tatsächliche Bindung und der
  persistierte Bestand folgen allen normierten Mandanten-, Ziel-, Scope- und Versionsdimensionen in den
  vorhandenen und den von 559/573 übernommenen Vertragszellen.
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`: Die geschuldeten Fehlerausgänge des regulären
  Connector-/Workerpfads werden an den wirklichen Schnittstellen beobachtet.
  Der eigenständige Harness-Träger 574 schließt die übergreifende
  Beobachtung vor dem Start dieses Slice.
- Den Aufwand von `bindingResources` (Herkunft:
  [slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md) §6) führt seit dem Schnitt
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) §6.
- Umfang (Bewertung des Planners, 2026-12-23): Zu fast allen Fällen `PRV-CT-01` bis `PRV-CT-68` und den Teilfällen aus
  `PRV-CT-98` bis `PRV-CT-102` und `PRV-CT-114` kamen mit den angenommenen ADRs 38 Zellen hinzu. Der Slice ist damit
  voraussichtlich zu groß. Die Naht ist der dritte Liefer-Punkt: Er geht als eigener Slice zwischen diesen und
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), die Datentypen bleiben hier im ersten
  Signaturstand. Der Operator entscheidet vor `next/`. — **Ausgang:** bei der Closure.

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
Spezifikation, die Sicht, zwei neue BLF-Module, `blf-api`, `blf-engine` und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (verkörpert) —
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) steht vor dem Code;
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` — umziehende Fälle stehen in „Fall → Ziel“ dieses Plans (`make
umzugsbilanz`). Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
