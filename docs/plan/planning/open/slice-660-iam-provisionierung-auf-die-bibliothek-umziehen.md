# Slice slice-660: IAM-Provisionierung auf die Bibliothek umziehen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d), e) außer der
automatischen Erstübernahme · [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md) (Ersatz und Entfernen einer Bindung von
`iam`), [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) (`iam` bleibt unverändert),
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md) und
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) (Teil von `iam`)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 1 b), Nr. 2, Nr. 3 a), c), d) und Nr. 4 · `SPEC-675` Nr. 3 · `SPEC-676` Nr. 1
f) · `SPEC-677` Nr. 1 d), e), Nr. 2 e) und f) · `SPEC-680` Nr. 4 · `SPEC-119` Nr. 3 · `SPEC-082`, `SPEC-202` Nr. 6,
`SPEC-357` Nr. 3, `SPEC-428` Nr. 1, `SPEC-453` Nr. 1, `SPEC-137` Nr. 11, `SPEC-677` Nr. 3 · `SPEC-451`, `SPEC-531` ·
`ARC-005`, `ARC-043` · gelesen für `RestoreHold`:
`SPEC-137` Nr. 11 a), `SPEC-988` Nr. 3 · `SPEC-681`, `SPEC-682`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die IAM-Provisionierung läuft als Fachdomäne `iam` auf `blf-provisioning` und behält jede Zusage; ihre
bisherige Zustandsmaschine und ihr bisheriger Worker sind entfernt.

**Herkunft:** zweiter von sechs Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Schnitt am
2026-12-23 freigegeben, zunächst allein das Anlegen der Pläne.

**Reihenfolge:** Der Umzug liegt direkt nach
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und vor
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) bis
[slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), aus drei Gründen:

- [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) lässt andere Fachdomänen schreiben. Die Prüfung auf
  Überschneidung (`SPEC-675` Nr. 3 a)) sieht die Ziele von `iam` erst, wenn ihre Bindungen in `blf_prov_binding` stehen;
  das leistet dieser Slice.
- [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md),
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) und
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) tragen Teilfälle von `iam` an der Bibliothek.
- Die Zeit mit zwei Zustandsmaschinen bleibt kurz.

**`RestoreHold` für `iam`:** Bis
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) bestehen
weder `RestartHold` noch `TargetPair.retainedHold`. Dieser Slice setzt `RestoreHold` für `iam` minimal um: `state`
liefert `NONE`; `split` teilt die Operationen eines Auftrags nach `SPEC-451` nach `SPEC-674` Nr. 3 d), sodass `kind`
eines gemischten Auftrags aus `split` folgt und die Prüfung f) über `RestoreHold` läuft, nicht nach `SPEC-680` Nr.
2. Ob die Spezifikation das trägt, prüft der Architect vor dem Code (§3 *Teil A*).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Volle Umsetzung von `RestoreHold` für `iam` (`ACTIVE`, `RETAINED`), `RestartHold`, `HELD` in `ProvisioningOrderState`,
  `listHeld` und `releaseHeld` —
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md), der
  danach startet.
- Bericht mit `bindingFindings`, auch für Bindungen von `iam` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- `retireBinding` und `replaces`, auch ihre Abweisung für `iam` —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Automatische Erstübernahme (`PRV-CT-59` und der Teil dazu aus Z-21) —
  [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md), der Einstellung,
  Freigabe und Schreibpfad baut und nach diesem Slice startet. Bis dahin endet ein nicht verwalteter Fund wie heute mit
  `SCOPE_VIOLATION` (`PRV-CT-60`).
- Änderung an `open-iam-api` — `SPEC-674` Nr. 4: `ProvisioningTarget`, `ProvisioningOrderPort` und ihre Typen bleiben.
- Release — nicht vor [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md); das gilt auch für diesen Umzug.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **IAM-Provisionierung auf der Bibliothek:** `open-iam-provisioning` nutzt die Bibliothek, Signaturstand und
      Migration der API nach `SPEC-674` Nr. 3; die bestehenden Vertrags- und E2E-Fälle der Provisionierung laufen
      unverändert grün ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)).
      `LC-E2E-014` und `PROV-E2E-004` laufen in der Fassung der Spezifikation.
      Die in [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) und e)
      erhaltenen IAM-Spezialregeln, darunter die individuellen Bestandsaufnahme-Zusagen und ohne die automatische
      Erstübernahme (§1), sind am integrierten regulären IAM-Pfad belegt. Die Zellen zu
      [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) sind grün, ihre Mutationen rot.
- [ ] **Zielbindungen von `iam`:** Übertragung bei Upgrade, Übergabe, Ersatz und Entfernen nach `SPEC-674` Nr. 4 a), b),
      d) und e); U-3 bis U-8, U-11 bis U-13, U-15 bis U-25 und die Zelle zu `PRV-CT-32` sind grün, ihre Mutationen
      rot. Der Betreiber kann `lateEffectBound` je Ziel nach der Dokumentation berechnen, setzen und nachtragen.
- [ ] **Eine Umsetzung:** `RestoreHold` für `iam` ist an den Worker der Bibliothek gebunden, und die bisherige Umsetzung
      ist entfernt; U-1, U-2, U-9, U-10, U-14 und Z-30 sind grün, ihre Mutationen rot. Fachdomäne `iam`: gemischter
      Auftrag mit `kind` aus `split`, Prüfung f) über `RestoreHold` ohne Zurückhalten, keine `ProvisioningRestoreLock`
      nach einem Restore mit Angabe.

### Abnahme- und Closure-Pflichten

- [ ] Teil A: Der Architect hat die Lesart der minimalen Umsetzung nach §3 *Teil A* bestätigt oder die Spezifikation vor
      dem ersten Code-Commit präzisiert; der Beleg steht in §7.
- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: Kein Vertrags-, Integrations- oder E2E-Fall der Provisionierung entfällt; umziehende Fälle stehen in
      „Fall → Ziel“ (`make umzugsbilanz`). `make port-signaturen-check` zeigt `open-iam-api` unverändert. G-1
      bis G-3 aus slice-541 bleiben grün, G-2 mit der Ausnahme für `iam`.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird, dazu `permitting`
      der Fachdomäne `iam` leer.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert Start und Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Reihenfolge: *Teil A*, dann Matrix und Satztabelle, dann Code. Die Pfade der Bibliothek legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an; vor `next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt`, `OrderProcessor.kt`, `OrderWriter.kt`, `DesiredStateRecorder.kt` | refactor | auf die Bibliothek (U-9) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderStateMachine.kt`, bisheriger Worker der Aufträge | delete | `SPEC-674` Nr. 2 |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/target/IamTargetConnector.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Adapter von `ProvisioningTarget` auf `TargetConnector` (`SPEC-674` Nr. 4); `ApplySession` ist allein in diesem Paket erlaubt (`ARCH-NEG-44`) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/IamRestoreHold.kt` | neu | minimale Umsetzung von `RestoreHold` für `iam` und ihre Bindung an den Worker (§1, *Teil A*; `SPEC-674` Nr. 3 d), `SPEC-677` Nr. 1 d), `SPEC-680` Nr. 4) |
| `iam/application/open-iam-provisioning/src/main/` | update | `OrderStore` über die Datensätze nach `SPEC-451`, `ProvisioningAuthority`, Übertragung der Bindungen des Betreibers (`SPEC-674` Nr. 3 a), Nr. 4 b) bis e)) |
| `iam/application/open-iam-provisioning/src/main/`, `.a-check.yml` | update | Quelle der Zugangsdaten für `iam` aus der Zielbindung des Betreibers (`SPEC-678` Nr. 1) binden; G-2 lässt allein diese Verwendung zu |
| `blf/ports/blf-provisioning-api/`, `blf/core/blf-provisioning/` | update | Zustand `RETIRED` für entfernte Bindungen von `iam`, Übergang des Bestands bei einem Ersatz (`SPEC-674` Nr. 4 b)) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/OperatorBindings.kt`, `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/AdoptOperatorBindings.kt` | update | Jede Übergabe, auch eine unveränderte, ruft in ihrer Transaktion `open-iam-provisioning` über einen Vertrag in `blf-api`, weil `blf-security` keine Kante auf ein IAM-Modul hat; Name und Form nach der geplanten ADR mit der Nummer 0184, Teil B (§6, Frage 4). Heute ruft sie allein beim Entfernen `TargetRemovalParticipant`, und eine unveränderte endet vorher (`SPEC-357` Nr. 3) |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | update | Vertrag gegen die Bibliothek |
| `iam/application/open-iam-provisioning/build.gradle.kts`, `.a-check.yml`, `tools/repo/architecture/beispiele/` | update | Projektkanten auf die zwei Module der Bibliothek; G-4 aus slice-541 entfällt; Regel und Beispiele zu `ARCH-NEG-44`, dazu `harness/sensors/architecture-check.md` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | update | Worker, Schleife und Teilnehmer der Bibliothek binden, dazu den Vertrag der Übergabe |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | IAM-Anschluss für `PRV-CT-20`, `PRV-CT-27`, `PRV-CT-32`, `PRV-CT-34`, `PRV-CT-79`, `PRV-CT-112` ohne das Stilllegen (slice-659), `PRV-CT-113`, die Teile von `iam` aus `PRV-CT-105`, `PRV-CT-106`, `PRV-CT-130` und `PRV-CT-132` und die Teilfälle von `iam` aus `PRV-CT-102` und `PRV-CT-114` |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakIntegrationTest.kt` | update | `PTC-CT-12` und `PTC-CT-15` am echten Ziel |
| Betreiberanleitung der Release-Dokumentation, `docs/user/ziele-und-quellen.md` | update | Übergang beim Upgrade: alle alten Instanzen vorher beenden, danach keine mehr starten, Ziele von `iam` vorher mit den Bindungen anderer Fachdomänen abgleichen (`SPEC-202` Nr. 6, `SPEC-674` Nr. 4 d)); überschneidende Ziele und ihre Lösung, Ersatz und Entfernen eines Ziels |
| `docs/user/komposition.md`, `docs/user/ziele-und-quellen.md`, Betreiberanleitung | update | `lateEffectBound` je Ziel: Bedeutung, Berechnung für Keycloak (`SPEC-137` Nr. 11), kein Standardwert; Upgrade-Schritt: Angabe vor der ersten Initialisierung setzen, für ein entferntes Ziel nachtragen |
| `iam/application/open-iam-provisioning/src/main/` (`TargetConfiguration`) | update | `lateEffectBound` (`SPEC-453` Nr. 1), Prüfung des Werts |
| `tools/repo/ports/signaturstand.txt` | update | `RETIRED`; `open-iam-api` unverändert |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger I ist der IAM-Anschluss in `make test`, B die Bibliothek mit Beispiel-Fachdomäne, V eine Prüfung am Quelltext
oder Build. Zellen, die [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) für B führt,
stehen hier mit dem Teil von `iam`.

**Bau-Zellen zum Übergang**

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| U-1 | I, Fall „ohne Quelle“ | Komposition mit `iam` und einer Fachdomäne ohne IAM, deren Bindung `ACTIVE` ist und einen fälligen Auftrag hat: `iam` schreibt; für die andere kein Aufruf von `SecretProvider` oder Connector | Quelle von `iam` gilt für jede Fachdomäne |
| U-2 | I, `SPEC-674` Nr. 2 | `PROVISIONING_ORDER` stößt allein den Worker der Bibliothek an; ein fälliger Auftrag von `iam` wird genau einmal übernommen, und `ProvisioningTarget.apply` wird allein über `IamTargetConnector` gerufen | Bisheriger Worker bleibt zusätzlich gebunden |
| U-3 | I, `PRV-CT-27` | Erste Initialisierung: Zwei getrennte Ziele sind `ACTIVE` und schreiben nach dem Start ohne weitere Freigabe mit ihren bestehenden Aufträgen und `bindingId` | Übertragene Bindung wird `PROPOSED`; Aufbau des Bedarfs wird verlangt |
| U-4 | I, `PRV-CT-27` | Zwei überschneidende Ziele sind `BLOCKED` mit `BINDING_OVERLAP`, `checkBindings` nennt je die andere in `overlaps`; ihre Aufträge bleiben offen mit `BINDING_NOT_ACTIVE` ohne Schreibzugriff, ein wartender Entzug ist einmal gemeldet; nach einer Übergabe mit getrenntem `container` in `settings` (je ein Teil der Art `container`, `SPEC-674` Nr. 4 a)) sind sie `ACTIVE` und laufen | Überschneidung wird für `iam` nicht geprüft; Übergabe scheitert; Aufträge werden abgeschlossen; `overlaps` ist leer |
| U-5 | I, `PRV-CT-27` | Eine zweite Initialisierung überträgt nichts erneut | Zweite Übertragung ändert `version` oder Zustand |
| U-6 | I, `PRV-CT-27` | `proposeBinding`, `approveBinding`, `blockBinding` und `BINDING_REOPEN` sind für `iam` `ACCESS_DENIED`; jede andere Operation gelingt nur mit der Aktion nach `SPEC-674` Nr. 4 c) | je Operation: für `iam` zugelassen oder auf eine andere Aktion abgebildet |
| U-7 | I, `PRV-CT-20`, `PRV-CT-34` | Die Freigabe einer Bindung einer anderen Fachdomäne im Bereich eines übertragenen Ziels von `iam` ist `BINDING_OVERLAP` | Bindungen von `iam` fehlen in der Prüfung |
| U-8a Ersatz für `iam` | I, `PRV-CT-79` | Die neue Bindung wird `ACTIVE`, der offene Entzug unter ihr `VERIFIED`, die Schreibsperre besteht fort; die Rückkehr zur alten `bindingId` gelingt | Entfernte Bindung bleibt in der Überschneidungsprüfung; Aufträge behalten die alte `bindingId`; Schreibsperre entfällt |
| U-8b Bereich nach entferntem Ziel | I, `PRV-CT-79` | Offener Aufruf eines verworfenen und, eigener Lauf, eines zuvor `VERIFIED` beendeten Auftrags: Eine Bindung eines anderen Mandanten im selben Bereich ist `BINDING_OVERLAP`; nach der Frist und erneuter Übergabe `ACTIVE`, ohne Zielaufruf. Zwei offene Aufrufe: erst nach dem späteren Ende. Ohne offenen Aufruf sofort `ACTIVE` | Bereich über die Frist hinaus gehalten; vor dem Ende frei; frühestes statt spätestes Ende |
| U-8c Entferntes Ziel ohne Angabe | I, `PRV-CT-79` | Ohne `lateEffectBound` weiter `BINDING_OVERLAP`; mit nachgetragener Angabe für das entfernte Ziel nach der Frist `ACTIVE`. Mit Angabe gilt die Frist auch bei `NONE` und bei einem Aufruf der vorherigen Fassung ohne Nachweis | Ohne Angabe frei; Nachtrag gilt nicht für ein entferntes Ziel; `NONE` ohne Frist |
| U-9 | V, `ARCH-NEG-44`, dazu Messung | Übernahme, Prüfung, Schreibaufruf, Verifikation, Wiederholung und Quarantäne eines Auftrags liegen allein in `blf-provisioning`: `OrderStateMachine.kt` und die Ausführung in `OrderProcessor.kt` sind gelöscht, `git grep` findet keine Verwendung. In `open-iam-provisioning` findet die Suche nach jeder Zuweisung eines Auftragszustands allein die Anlage in `PENDING`, das Verwerfen beim Löschen des Quellobjekts (`SPEC-125` e)) und die Abbildung des `OrderStore`; das Verwerfen überholter Aufträge läuft über die Bibliothek. §7 nennt jede Fundstelle. `make architecture-check` hält die Regel danach; einen Zustandsübergang unter anderem Namen und einen Worker, der allein Auftragszustände schreibt, hält das Review | Bisherige `OrderProcessor.kt` wieder eingesetzt; `DesiredStateRecorder` verwirft überholte Aufträge weiter selbst |
| U-10 Regel gegen eine zweite Ausführung | V, `make architecture-fixtures`, `ARCH-NEG-44` | Befund: Klasse außerhalb von `target` mit Import von `ApplySession`, Klasse in `open-iam-access` mit ausgeschriebenem Namen, `object OrderStateMachine`, Import im Paket `targetx`. Ohne Befund: Import im Paket `target`, Name im Kommentar | Muster `ApplySession` aus der Konfiguration genommen; Zone als `target*` statt als ganzes Paketsegment; Muster der Deklaration entfernt |
| U-11 Überschneidung mit anderer Fachdomäne | I, `PRV-CT-112` | `ACTIVE`-Bindung einer anderen Fachdomäne, danach erste Initialisierung mit `iam`, je mit offenem Entzug: Bindung von `iam` `BLOCKED` mit `BINDING_OVERLAP`, ihr Entzug offen mit `BINDING_NOT_ACTIVE`, kein Schreibaufruf, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`; die andere bleibt `ACTIVE` mit gleicher `version`, ihr Entzug wird `VERIFIED`; `checkBindings` nennt sie in `overlaps`. Den Bericht prüft slice-656, das Stilllegen der anderen slice-659 | Übertragung vergleicht nur Bindungen von `iam`; beide werden gesperrt; wartender Entzug ohne Meldung; `overlaps` nennt die andere nicht |
| U-12a Nur vorgelegte Bindung | I, `PRV-CT-112`, eigener Lauf | Eine nur vorgelegte Bindung im selben Bereich sperrt die von `iam` nicht; ihre Freigabe danach ist `BINDING_OVERLAP` | Vorgelegte Bindung zählt |
| U-12b Früher freigegebene Bindung | I, `PRV-CT-112`, je eigener Lauf | Die Bindung der anderen war `ACTIVE` und ist bei der ersten Initialisierung mit `iam` manuell gesperrt bzw. nach einer Versionssperre erneut vorgelegt (`PROPOSED`): Die von `iam` ist `BLOCKED` mit `BINDING_OVERLAP` | Die Prüfung liest den jetzigen Zustand statt, ob die Bindung je `ACTIVE` war |
| U-13 Unveränderte Übergabe | I, Zusatz nach `SPEC-357` Nr. 3 und `SPEC-674` Nr. 4 b) | Die Bindung ist allein wegen des entfernten Ziels eines anderen Mandanten mit unbekanntem Ausgang gesperrt (U-8b). Nach dem Ende der Frist und einer unveränderten Übergabe: `ACTIVE`, ihr Entzug `VERIFIED`, Stand der Übergabe gleich, kein `OPERATOR_BINDING_CHANGE` | Unveränderte Übergabe prüft nicht erneut; sie schreibt einen neuen Stand |
| U-14 Zwei Arbeiten | I, `PRV-CT-114`, Teil mit `iam` | `PROVISIONING_ORDER` und `DOMAIN_PROVISIONING_ORDER` lassen je die Aufträge der anderen unverändert | `DOMAIN_PROVISIONING_ORDER` übernimmt auch `iam`; `PROVISIONING_ORDER` übernimmt auch andere Fachdomänen |
| U-15 Aufträge einer beendeten Instanz | I, `PRV-CT-113` | Bestand der vorherigen Fassung mit zwei Aufträgen in `IN_PROGRESS` ohne gesendeten Schreibaufruf: Der mit abgelaufener Lease läuft nach dem Start, der mit laufender erst nach ihrem Ablauf | Übernahme ohne Prüfung der Lease |
| U-16 Unbekannter Ausgang der vorherigen Fassung | I, `PRV-CT-113` | Offener Entzug, Auftrag in `QUARANTINED` und beim Löschen des Quellobjekts verworfener Auftrag mit `outcomeUnknown`, zwei solche an einer Ressource, je danach ein neuer Entzug: sofort gesendet, `VERIFIED` erst nach der Frist ab der Übertragung; eine neue Zuordnung wartet bis dahin | Allein offene Aufträge übertragen; Sperre endet mit dem ersten geklärten Aufruf; Lesen vor der Frist hebt sie auf |
| U-17 Ohne Nachweis der vorherigen Fassung | I, `PRV-CT-113` | Entzug läuft, Zuordnung wartet; den Bericht prüft slice-656 | Entzug wartet ohne Nachweis |
| U-18 Entzug für `iam` | I, `PRV-CT-130` | Zellen zu `PRV-CT-130` aus slice-541 mit `iam` und der Zielvorgabe eines `apply` | `removesOnly` allein aus der Art der Operation; Erweiterung läuft mit |
| U-19 Ohne `lateEffectBound` | I, `PRV-CT-132` | Bindung `ACTIVE`; Entzug nach `UNKNOWN` sofort, bleibt offen, Lesen je 300 s über die lesenden Wiederholungen hinaus ohne `QUARANTINED`; andere Zuordnung wartet; `checkBindings` nennt `CAPABILITY_MISSING` | Standardwert eingesetzt; erneutes Lesen zählt |
| U-20 Angabe nachgetragen oder geändert | I, `PRV-CT-132` | Nachtrag: nach Ablauf beide `VERIFIED` ohne Entscheidung einer Person. Kleinerer Wert: längere Frist gilt. Entfernt: Wert beim Aufruf gilt weiter. Null: `CONNECTOR_CONFIGURATION_INVALID` | Nachtrag gilt allein für neue Aufrufe; entfernte Angabe beendet die Frist |
| U-21 Getrennte Ziele ohne Aussage | I, `PRV-CT-106` | Zwei bisher getrennte Ziele von `iam`: beide `ACTIVE` | Zwei Ziele von `iam` brauchen eine Aussage |
| U-22 Andere Fachdomäne gegen `iam` | I, `PRV-CT-106` | Freigabe im Teil eines Ziels von `iam`: `BINDING_OVERLAP` ohne Namen | `iam` fehlt in der Prüfung |
| U-23 Nachweis je Ziel | I, `PRV-CT-105` | Einstellungen außerhalb des Nachweises: Garantie `NONE`; anderer Host mit erfassten Einstellungen: Garantie gilt | Garantie ohne Fälle gilt; Nachweis gilt für jede Einstellung; Nachweis gilt allein für dieses Ziel |
| U-24 `iam` ohne Prüfwert | I, `PTC-CT-13`, Gegenprobe | Ziel mit `settings` und ohne Wert: Zugriff läuft | Auch `iam` braucht einen Wert |
| U-25 Wiederholbare Aufrufe am echten Ziel | Integrationseinheit des Keycloak-Connectors, `PTC-CT-15` | Jeder Entzug zweimal: gleicher Endzustand, kein dauerhafter Fehler | Fehler des zweiten Entzugs gilt als dauerhaft |

U-8b, U-8c und U-16 bis U-20 folgen aus
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md), U-21 bis U-24 aus
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md) und
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md). `KC-E2E-004` und
`KC-E2E-009` laufen unverändert in `make keycloak-e2e-embedded`; `LC-E2E-014` und `PROV-E2E-004` folgen der Fassung in
der Spezifikation.

**Bau-Zellen zu Abweichung und gewollter Änderung** (`SPEC-677` Nr. 4 und Nr. 7;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| `iam` unverändert | I, `PRV-CT-102` | Mit `REPORT_ONLY` stellt ein neuer Auftrag wie bisher das ganze Soll her; `VERIFIED` verlangt das Lesen des ganzen Solls; ein Stand je Inhalt wird für `iam` nicht geführt | Stand je Inhalt gilt auch für `iam`; Verifikation des Teils gilt auch für `iam` |
| Nur das genannte Mitglied | Integrationseinheit des Keycloak-Connectors, `PTC-CT-12` | Allein das genannte Mitglied ändert sich, wenn ein früheres fehlt und ein fremdes zusätzlich steht. Der Teil mit `VERSION_TAG` gilt, wenn der Connector die Fähigkeit beschreibt | Gemerkte Liste geschrieben |

**Bau-Zellen zum IAM-Anschluss**

| Stelle | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|
| 674 Nr. 4 e), `PRV-CT-32` | Betreiberkomposition übernimmt gültige neue IAM-Version, erhält die Bindung und tritt mit Befund in Betrieb | Referenz oder Bindungszustand weicht ab |
| `SPEC-676` Nr. 1 f), Anschluss `iam` | Auftrag von vor dem Upgrade, `DISABLED`, Entzug nach Restore und nach Einschränkungsprotokoll laufen als bestätigt; gescheiterte Neuableitung ohne Entfernung | Für `iam` wird ein Aufbau verlangt; `DISABLED` zählt nicht als lebender Bedarf |
| `SPEC-677` Nr. 2 d), e) (1), Anschluss `iam` | Zweiter Auftrag liest erneut und endet mit `MATCH_AMBIGUOUS`, nach Aufklärung läuft er | Gespeicherte Situationssperre weist vor dem Lesen mit `WRITE_LOCKED` ab |

| Fall | Träger | Kennung | Erwartung |
|---|---|---|---|
| Negative (mehrdeutig) | I | `PRV-CT-42` | Entsprechende bestehende IAM-Mehrdeutigkeitsfälle behalten `MATCH_AMBIGUOUS` und Audit `QUARANTINED` ohne `lastErrorCode`. Sperre und Situationsmeldung ohne Zieländerung; gesperrter Schutzauftrag zusätzlich mit `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. Ein zweiter Auftrag liest erneut: bei fortbestehender Mehrdeutigkeit `MATCH_AMBIGUOUS` und nicht `WRITE_LOCKED`, bei eindeutigem Befund läuft er. |
| Boundary (außerhalb-der-Verwaltung) | I | `PRV-CT-44` | Regulärer IAM-Geltungsbereichsverstoß: `SCOPE_VIOLATION`, `CONNECTOR_PERMANENT_FAILURE`, Audit `PERMANENT_FAILURE` und keine Wiederaufnahme, ohne Zieländerung. Unzulässige autorisierte Schutzwirkung zusätzlich mit `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; der Auftragsausgang bleibt. |
| Boundary (unvollständige Bedarfsermittlung) | I | `PRV-CT-48` | Jede Zeile der Tabelle nach SPEC-676 Nr. 1 g) für `iam`: Beleg, Auftrag und Zielwirkung wie dort. `iam`: Auftrag von vor dem Upgrade, `DISABLED` und Entzug einer Zuordnung laufen als bestätigt; eine gescheiterte Neuableitung erzeugt keine Entfernung und hemmt den vorhandenen Auftrag nicht; das Einschränkungsprotokoll erzeugt einen neuen Auftrag. |
| Boundary (Erstübernahme) | I | `PRV-CT-58` | Individuelle Vorschau und Freigabe von `iam`, `adopt` und Auftrag über den `OrderStore` von `iam`: dieselben Bezüge, Freigabebelege und Abweisungen wie in der Zelle zu `PRV-CT-58` in slice-541. |
| Negative (Erstübernahme ohne Freigabe) | I | `PRV-CT-60` | IAMs tatsächliche unzulässige Erstübernahme bzw. Änderung fremden Bestands behält `SCOPE_VIOLATION`, `CONNECTOR_PERMANENT_FAILURE`, Audit `PERMANENT_FAILURE` und Wiederaufnahmeausschluss. Rein lesender IAM-Fremdbestand, zulässige Sonderfälle und vorher geltende Zielgrenzen halten ihre bisherigen Ergebnisse. Unzulässige autorisierte Schutzwirkung zusätzlich mit `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. |
| Negative (nicht lesbar und nicht klassifizierbar) | I | `PRV-CT-62` | Regulärer IAM-Lesefehler liefert seinen bisherigen temporären/dauerhaften Fehler und dessen Auftragsfolge, kein erfundener mehrdeutiger Treffer und kein UNKNOWN nach rein lesender Operation. Nicht eindeutig bestimmbare Information: mehrdeutig, Sperre, Meldung, unverändert. |
| Negative (Portgrenze und Kundenlogik) | V | `PRV-CT-68` | `open-iam-api` nach dem Umzug unverändert: `make port-signaturen-check` ohne Unterschied, die bestehenden Vertragsfälle von `ProvisioningTarget` und `ProvisioningOrderPort` grün. |

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation als Abweichung vom Soll |
|---|---|---|---|---|
| Z-11 | `SPEC-676` Nr. 3 d) letzter Satz | I, `PRV-CT-48` | Einschränkung und danach eine erlaubende Änderung desselben Paars: Der erlaubende Auftrag entsteht und läuft, der Bestand führt keine Erweiterungssperre | Bibliothek setzt die Sperre auch für `iam` |
| Z-17 | `SPEC-677` Nr. 1 e) letzter Satz | I, `LC-E2E-014`, `IDN-E2E-011` und Fall im IAM-Vertragslauf | Reihenfolge je Paar nach `SPEC-225` Nr. 3, auch über die Bibliothek: Ein Löschauftrag vor einer Reaktivierung läuft zu Ende, der jüngere beginnt danach | Regel e) ersetzt `SPEC-225` Nr. 3 d): Der Löschauftrag endet `DISCARDED` |
| Z-20 | `SPEC-677` Nr. 2 e) (3) (unbestimmbar) | I, `PRV-CT-62` | Nicht sicher bestimmbare Eigentumsfakten ohne mehrdeutigen Treffer und ohne Lesefehler: keine Zieländerung, Ressource gesperrt und gemeldet, Auftrag `RETRYABLE` mit `WRITE_LOCKED`; nach der regulären Wiederholungsgrenze `QUARANTINED` mit `RETRIES_EXHAUSTED`; werden die Fakten vorher bestimmbar, läuft er | Ausgang ist `MATCH_AMBIGUOUS` oder sofort `QUARANTINED`; `WRITE_LOCKED` wird Ursachencode der Quarantäne; Auftrag wird ohne Grenze wiederholt |
| Z-21 | `SPEC-677` Nr. 2 e) (2) und (3) (IAM-Ursachen) | I, `PRV-CT-44`, `PRV-CT-60`, `PRV-CT-62` | `PRIVILEGE_EXCEEDED`, `BINDING_VIOLATION` und `SCOPE_VIOLATION` behalten Ursache und Folge, bei `SCOPE_VIOLATION` ohne Wiederaufnahme; fremd und außerhalb-der-Verwaltung sind im Befund unterscheidbar; temporärer Lesefehler vor dem ersten Schreiben endet `RETRYABLE`, dauerhafter `QUARANTINED`, keiner in `RECONCILING`; lesender Fremdbestand und der Abschluss nach `SPEC-450` Nr. 2 g) (1) bleiben; die automatische Erstübernahme trägt slice-507 | Situationscode ersetzt die IAM-Ursache; Lesefehler führt nach `RECONCILING`; Wiederaufnahme nach `SCOPE_VIOLATION` gelingt |
| Z-22 | `SPEC-677` Nr. 2 e) (Aufklärung) | I, `PRV-CT-42`, `PRV-CT-53` | Ressource mit mehrdeutigem Befund und zugleich Schreibsperre wegen unbekannten Ausgangs: Ein eindeutiger Befund beendet allein die Situationssperre, kein Schreibaufruf bis zum Nachweis nach Nr. 3, ausgenommen nach Nr. 3 d) und e) | Eindeutiger Befund hebt jede Sperre der Ressource auf |
| Z-23 | `SPEC-677` Nr. 2 e) (ohne eigenes Zielobjekt) | I, `PRV-CT-41`, `PRV-CT-43`, `PRV-CT-47`, `PRV-CT-58` | Schreiben ohne nachgewiesenes eigenes Zielobjekt allein bei belegter Abwesenheit mit freigegebener Anlage und bei freigegebener Erstübernahme; nicht lesbares Ziel, unvollständiger Bestand und Fremdtreffer ohne Freigabe: kein `CREATE`, keine Änderung | Nicht lesbar zählt als abwesend; Erstübernahme läuft ohne Freigabe |
| Z-26 | `SPEC-677` Nr. 2 e) (Sicherheitsmeldung), `SPEC-676` Nr. 3 Absatz 1 | I, `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60`, `PRV-CT-62` | Autorisierte Schutzmaßnahme, gesperrt durch mehrdeutig, fremd, außerhalb-der-Verwaltung oder fehlenden Beleg, auch bei schon bestehender Situationssperre: `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik neben unverändertem Situationsbefund und Auftragscode; ohne Auftrag allein die Meldung | Meldung nur beim ersten Befund; Meldung ersetzt den Auftragscode; einer der drei Wege fehlt |
| Z-30 | `SPEC-677` Nr. 2 Satz 1, e) letzter Satz und f), Nr. 4 (gemischter Auftrag bei `NONE`) | I, `PROV-E2E-019` und Fall im IAM-Vertragslauf | Gemischter Auftrag, `state` ist `NONE`. (1) Alles zulässig: Beide Teile werden gesendet, nie `HELD`, `VERIFIED` nach dem Lesen des ganzen Solls. (2) Der erlaubenden Operation fehlt die Fähigkeit: Der Entzug wird gesendet und verifiziert, die erlaubende nicht; `QUARANTINED` mit `CAPABILITY_MISSING`. Für `iam` gelten in beiden Fällen Reihenfolge und Ausgang nach `SPEC-137` Nr. 11 a) bis c). | Prüfungen werten den ganzen Auftrag und halten den Entzug auf; der Auftrag geht bei `NONE` nach `HELD`; `kind` folgt nicht aus `split` |

**Dateiträger dieser Fallzellen**

| Komponente / Dateipfad | Norm- und Prüfform |
|---|---|
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningClassificationContractTest.kt` | Regulärer IAM-Anschluss für `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-58`, `PRV-CT-60`, `PRV-CT-62` mit den Teilfällen des Trägers I aus Z-11, Z-20 bis Z-23 und Z-26, bestehende Ziel-, Inventur-, Vorschau-, Erstübernahme- und E2E-Fälle einschließlich tatsächlich unzulässiger IAM-Aufträge und ihrer Fehler-/Auditfolgen. <!-- d-check:ignore --> |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | IAM-Vertragslauf für Z-17 und den Teilfall des Trägers I aus Z-30; die dort genannten `LC-E2E-014`, `IDN-E2E-011` und `PROV-E2E-019` behalten ihre E2E-Träger. |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Operationen eines Auftrags von `iam` | allein einschränkend · allein erlaubend · gemischt · allein andere Attribute |
| Ziele von `iam` | getrennt · überschneidend untereinander · überschneidend mit einer anderen Fachdomäne, deren Bindung `ACTIVE` · nur vorgelegt · früher `ACTIVE` und jetzt gesperrt · früher `ACTIVE` und erneut vorgelegt ist |
| Übergabe des Betreibers | geändert · unverändert, je mit und ohne gesperrte Bindung von `iam` |
| Bindung von `iam` | übertragen `ACTIVE` · `BLOCKED` · ersetzt · entfernt `RETIRED` · erneut übergeben |
| Aufträge beim Umzug | keiner · `PENDING` · `RETRYABLE` · `IN_PROGRESS` ohne gesendeten Aufruf mit abgelaufener · mit laufender Lease · Ausgang unbekannt, je offen · in Quarantäne · verworfen · `QUARANTINED` |
| `lateEffectBound` | gesetzt · fehlt · nachgetragen · verkleinert · entfernt; Ziel in der Liste · entfernt |
| Vorgang am Vollständigkeitsbeleg | die zehn Zeilen der Tabelle in `SPEC-676` Nr. 1 g) für `iam` |
| Initialisierung | erste mit der Bibliothek · zweite; mit Restore-Angabe · ohne |
| Komposition | allein `iam` · `iam` und eine andere Fachdomäne |

Messbefehl für den Bestand: `git ls-files iam/application/open-iam-provisioning | grep -c '\.kt$'` und
`grep -rn 'open-iam' --include=*.kts blf | head`.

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

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`):
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) liegt in `done/`, und §3 ist gegen
seinen Bestand gelesen.

**Start** (`next` → `in-progress`): [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
liegt in `done/`. Der Operator hat über den Vertrag entschieden, über den eine Übergabe des Betreibers die Bindungen von
`iam` überträgt,
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil B; sein Text steht in
der Spezifikation, und §3 führt Fälle und Mutationen.

Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder
`open-iam-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) und bevor ein Slice beginnt, der
`open-iam-provisioning` ändert ([Roadmap](../in-progress/roadmap.md#nächste-wellen): W005, `slice-554` aus W006,
`slice-519` aus W014).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein bestehender Vertrags- oder E2E-Fall der Provisionierung
  bleibt nur mit einer Änderung der Bibliothek grün, die den Vertrag aus
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) ändert; dann trägt ein eigener
  Slice diese Änderung.
- `in-progress` → `open` (blockiert): Die Migration der API nach
  [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) verlangt
  eine Übergangsfrist, die das Lastenheft nicht nennt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.
- `in-progress` → `open` (blockiert): *Teil A* verneint eine der Fragen nach §3, und die Präzisierung, die die minimale
  Umsetzung trägt, verlangt eine Zusage, die das Lastenheft nicht trägt; ein Antrag nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter `docs/plan/cr/` und ist
  nicht angenommen.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, die bisherige Umsetzung ist entfernt, und
die Closure-Notiz nennt Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- **Frage 1 an den Architect, Prüfform „entfernt“:** `SPEC-674` Nr. 2 sagt, dass `open-iam-provisioning` Aufträge nicht
  selbst bearbeitet. `ARCH-NEG-38` und `ARCH-NEG-39` prüfen allein die Abhängigkeiten der Bibliothek; kein Fall meldet
  eine zweite Zustandsmaschine oder einen eigenen Worker in einem IAM-Modul. — **Ausgang:** entfallen:
  `ARCH-NEG-44` steht in der Spezifikation, U-9 und U-10 führen sie.
- **Frage 2 an den Architect, alte Instanzen beim Upgrade:** `SPEC-674` Nr. 4 e) und `SPEC-675` Nr. 3 c) verlangen für
  den Versionswechsel, dass alle alten Instanzen vorher beendet sind. Für die erste Initialisierung mit der Bibliothek
  (Nr. 4 d)) steht das nicht da. Eine alte Instanz prüft weder Überschneidung noch Schreibsperre der Bibliothek. —
  **Ausgang:** entfallen: `SPEC-674` Nr. 4 d) verlangt es vom Betreiber und sagt, dass die Bibliothek eine noch laufende
  alte Instanz nicht erkennt. Die Betreiberanleitung (§3) nennt es, U-15 prüft die hinterlassenen Aufträge.
- **Frage 3 an den Architect, Überschneidung mit einer anderen Fachdomäne beim Upgrade:** `SPEC-674` Nr. 4 d) nennt „die
  betroffenen Bindungen“ und beschreibt überschneidende Ziele von `iam`. Trifft ein Ziel von `iam` auf eine schon
  freigegebene Bindung einer anderen Fachdomäne, sagt Nr. 4 b), dass die von `iam` gesperrt wird; ob auch die andere
  gesperrt wird, bleibt offen, und `PRV-CT-27` prüft den Fall nicht. — **Ausgang:** entfallen: Allein die von `iam`
  wird gesperrt (`SPEC-674` Nr. 4 b)); U-11 bis U-13 prüfen es.
- **Frage 4 an den Architect, Vertrag der Übergabe:** `SPEC-674` Nr. 4 b) lässt `open-iam-provisioning` jede Übergabe in
  derselben Transaktion übertragen, und `SPEC-357` Nr. 3 verlangt die erneute Prüfung auch bei unveränderter Liste. Die
  Verträge in `blf-api` nennen dafür keinen; `TargetRemovalParticipant` kennt allein das Entfernen. Offen sind Name und
  Form; [ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil B
  entscheidet sie, §4 wartet darauf.
- `PRV-CT-59` setzt die automatische Erstübernahme am regulären Pfad voraus, die heute kein Schreibpfad führt.
  — **Ausgang:** entfallen. [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md)
  baut den Schreibpfad nach diesem Slice und trägt die Zelle.
- Der Umzug ändert Signaturstand und Pakete der Provisionierung; offene Slices, die `open-iam-provisioning` ändern
  ([slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md), die
  übrigen Provisionierungs-Slices von `wave-005-iam` nach der [Roadmap](../in-progress/roadmap.md#nächste-wellen),
  [slice-519](slice-519-fehlercodes-erschoepfter-und-voruebergehender-auftraege-setzen.md) aus
  `wave-014-nachtraege-am-kern`, Connector-Slices), starten nach diesem Slice und lesen danach andere Pfade. Der Planner
  zieht deren §3 vor ihrem Übergang nach `next/` nach.
- Übergangsfrage: Ohne Umsetzung von `RestoreHold` für `iam` widerspräche der Stand zwischen diesem Slice und
  [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) `SPEC-677`
  Nr. 1 d) (die Aufträge von `iam` sind je Paar gemischt, `SPEC-451`) und `SPEC-680` Nr. 4 (für `iam` keine Sperre nach
  Nr. 1 bis Nr. 3). — **Ausgang:** entfallen durch Entscheidung des Operators vom 2026-12-18: Dieser Slice liefert die
  minimale Umsetzung nach §1 (`state` gleich `NONE`, `split` nach `SPEC-674` Nr. 3 d)), die Lesart prüft der Architect
  in §3 *Teil A*; verneint er sie, gilt die Rückführung `in-progress` → `open` nach §4.
- `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle` (zwei Belege) und
  `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (zwei Belege): Die Migration erhält die vollständigen
  vorhandenen IAM-Vertrags-/Testträger und die tatsächlich betroffenen öffentlichen IAM-Binärsignaturen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md); die Treffer aus
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) §6 und §8 gelten auch hier.

Alle berührten Sub-Areas GF.
