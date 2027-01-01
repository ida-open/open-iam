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
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) (Teil von `iam`),
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Teil A für `iam` ohne `contested` und frühere Bereiche, Teil B),
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md)
(`iam` bleibt ausgenommen),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md) (`iam` mit leerer Liste),
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) und
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md) (`iam` bleibt
ausgenommen),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Übersetzung und Rang),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) und
[ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) (`iam` bleibt ausgenommen),
[ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) und
[ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md) (`iam` bleibt ausgenommen),
[ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) und
[ADR-0201](../../adr/0201-warten-auf-ein-belegtes-ziel.md) (`iam` bleibt ausgenommen),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) und
[ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) (`iam` unverändert) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) (TLS je
Ziel am Keycloak-Connector) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (`iam` bleibt ausgenommen) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (Grenze: `iam` ausgenommen) ·
[ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md) (Grenze: `iam` ausgenommen) ·
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Form am Adapter) ·
[ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md) (`iam` bleibt ausgenommen) ·
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md) (`iam` bleibt ausgenommen)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 1 b), Nr. 2, Nr. 3 a), c), d) und Nr. 4 · `SPEC-675` Nr. 1 und Nr. 3 ·
`SPEC-676` Nr. 1 f) · `SPEC-677` Nr. 1 d), e), Nr. 2 e) und f), Nr. 9 c) · `SPEC-166` · `SPEC-680` Nr. 4 · `SPEC-119`
Nr. 3, auch „Nicht lesbarer Auftrag“ · `SPEC-678` Nr. 1 (Zeitgrenze), `SPEC-135`, `SPEC-013`, `SPEC-162` bis `SPEC-164`,
`SPEC-210`, `SPEC-428` Nr. 3 a) · `SPEC-082`, `SPEC-202` Nr. 6, `SPEC-357` Nr. 2 und Nr. 3, `SPEC-440` Nr. 6 l),
`SPEC-386` Nr. 6, `SPEC-428` Nr. 1, `SPEC-453` Nr. 1, `SPEC-137` Nr. 11, `SPEC-677` Nr. 3 · `SPEC-451`, `SPEC-531` ·
`ARC-005`, `ARC-043` · gelesen für `RestoreHold`: `SPEC-137` Nr. 11 a), `SPEC-988` Nr. 3 · `SPEC-681`, `SPEC-682` (darin
`PRV-CT-225`, Form am Adapter, `PRV-CT-227`, Fachdomäne `iam`, und `PRV-CT-229`) · `SPEC-139` (`BINDING_VIOLATION`),
`SPEC-267` Nr. 11 c), `SPEC-450` Nr. 10 (`TGT-CT-07`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Die IAM-Provisionierung läuft als Fachdomäne `iam` auf `blf-provisioning` und behält jede Zusage; ihre
bisherige Zustandsmaschine und ihr bisheriger Worker sind entfernt.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Schnitt am
2026-12-23 freigegeben, zunächst allein das Anlegen der Pläne.

**Reihenfolge:** Der Umzug liegt direkt nach
[slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) und vor
[slice-679](slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md) und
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
- Frühere Bereiche mit ihrem Ende und Sperre einer Bindung wegen eines anderen Mandanten (`contested`; `PRV-CT-136`
  außer U-29, `PRV-CT-137` und `PRV-CT-138` für `iam`, U-8b, U-8c und U-13) —
  [slice-679](slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md), direkt danach. Bis dahin gelten
  die zwei Übergangsfälle in §3.
- Korrektur des heutigen Connectors: Rang mehrerer Ausgänge und `failure` bei `STOPPED` —
  [slice-680](../done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md), davor.
- Bau der Zeitgrenze des Connectors über den ganzen Aufruf samt Text; hier kommt allein der Vertragsfall hinzu (ZG-8) —
  [slice-714](../done/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md), davor.
- Begründung, Bericht und Audit-Ereignis einer TLS-Abweichung — geliefert mit
  [slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md); ZG-11 belegt allein die Trennung je
  Ziel.
- `iam` ohne `PTC-CT-29` und `PTC-CT-30` (`PRV-CT-212`) —
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-14); vorher gibt es die Regel nicht, von
  der `iam` ausgenommen ist.
- Zeiten eines Auftrags — [slice-810](slice-810-zeiten-eines-auftrags-in-der-lesesicht.md) ergänzt sie am Auftrag und
  am `OrderStore` von `iam`: `createdAt` nach `SPEC-451`, die übrigen ohne Wert.
- Änderung an `open-iam-api` — `SPEC-674` Nr. 4: `ProvisioningTarget`, `ProvisioningOrderPort` und ihre Typen bleiben.
- Release — nicht vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md); das gilt auch für diesen Umzug.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **IAM-Provisionierung auf der Bibliothek:** `open-iam-provisioning` nutzt die Bibliothek, Signaturstand und
      Migration der API nach `SPEC-674` Nr. 3; die bestehenden Vertrags- und E2E-Fälle der Provisionierung laufen
      unverändert grün ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
      l)). `LC-E2E-014` und `PROV-E2E-004` laufen in der Fassung der Spezifikation. Die in
      [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) und e)
      erhaltenen IAM-Spezialregeln, darunter die individuellen Bestandsaufnahme-Zusagen und ohne die automatische
      Erstübernahme (§1), sind am integrierten regulären IAM-Pfad belegt. Die Zellen zu
      [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md), ZG-8, ZG-9, ZG-11, ZG-12, ZG-16 und
      ZL-6 sind grün, ihre Mutationen rot.
- [ ] **Zielbindungen von `iam`:** Übertragung bei Upgrade, Übergabe, Ersatz und Entfernen nach `SPEC-674` Nr. 4 a), b),
      d) und e); U-3 bis U-8a, U-11 bis U-12b, U-15 bis U-25, U-29, U-39 bis U-76, die zwei
      Übergangsfälle und die Zelle zu `PRV-CT-32` sind grün, ihre Mutationen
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
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Kein Vertrags-, Integrations- oder E2E-Fall der Provisionierung entfällt; umziehende Fälle stehen in
      „Fall → Ziel“ (`make umzugsbilanz`), darunter der Fall „ohne Rest der Lease …“ mit ZL-6 als Ziel.
      `make port-signaturen-check` zeigt `open-iam-api` unverändert. G-1 bis G-3 aus slice-541 und 839 bleiben grün, G-2
      mit der Ausnahme für `iam`.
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
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningOrder.kt`, `OrderProcessor.kt`, `OrderTransactions.kt`, `OrderWriter.kt`, `DesiredStateRecorder.kt` | refactor | auf die Bibliothek (U-9) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderStateMachine.kt`, bisheriger Worker der Aufträge | delete | `SPEC-674` Nr. 2 |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/target/IamTargetConnector.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Adapter von `ProvisioningTarget` auf `TargetConnector` (`SPEC-674` Nr. 4); `WriteGuard` in `beforeWrite`, Übersetzung der Ergebnisse; `ApplySession` ist allein in diesem Paket erlaubt (`ARCH-NEG-44`) |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/IamRestoreHold.kt` | neu | minimale Umsetzung von `RestoreHold` für `iam` und ihre Bindung an den Worker (§1, *Teil A*; `SPEC-674` Nr. 3 d), `SPEC-677` Nr. 1 d), `SPEC-680` Nr. 4) |
| `iam/application/open-iam-provisioning/src/main/` | update | `OrderStore` über die Datensätze nach `SPEC-451`, `ProvisioningAuthority`, Übertragung der Bindungen des Betreibers (`SPEC-674` Nr. 3 a), Nr. 4 b) bis e)) |
| `iam/application/open-iam-provisioning/src/main/` | update | Umsetzung von `TargetBindingParticipant`, Abgleich der Liste mit den Zielbindungen (`SPEC-674` Nr. 4 b) (1) bis (3)) |
| `iam/application/open-iam-provisioning/src/main/`, `.a-check.yml` | update | Quelle der Zugangsdaten für `iam` aus der Zielbindung des Betreibers (`SPEC-678` Nr. 1) binden; G-2 lässt allein diese Verwendung zu |
| `blf/ports/blf-provisioning-api/`, `blf/core/blf-provisioning/` | update | Zustand `RETIRED` für entfernte Bindungen von `iam`, Übergang des Bestands bei einem Ersatz (`SPEC-674` Nr. 4 b)) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/OperatorBindings.kt`, `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/AdoptOperatorBindings.kt` | update | Vertrag `TargetBindingParticipant` mit `foreign` und `adopted` (`SPEC-440` Nr. 6 l)). Jede angenommene Übergabe ruft `foreign` vor dem Schreiben des Stands und `adopted` in derselben Transaktion nach `removed`, auch eine unveränderte (`SPEC-357` Nr. 2 und Nr. 3) |
| `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/ProvisioningOrderContract.kt` | update | Vertrag gegen die Bibliothek |
| `iam/application/open-iam-provisioning/build.gradle.kts`, `.a-check.yml`, `tools/repo/architecture/beispiele/` | update | Projektkanten auf die zwei Module der Bibliothek; G-4 aus slice-541 entfällt; Regel und Beispiele zu `ARCH-NEG-44`, dazu `harness/sensors/architecture-check.md` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | update | Worker, Schleife und Teilnehmer der Bibliothek binden, dazu den Vertrag der Übergabe; statt einer Instanz von `KeycloakTarget` je Ziel eine je `targetType` mit Einstellungen je `targetId` |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | IAM-Anschluss für `PRV-CT-20`, `PRV-CT-27`, `PRV-CT-32`, `PRV-CT-34`, `PRV-CT-79` und `PRV-CT-136` ohne frühere Bereiche und `contested` (slice-679), `PRV-CT-112` ohne das Stilllegen (slice-659), `PRV-CT-113`, `PRV-CT-139` ohne `DOMAIN_TARGET` (slice-657), `PRV-CT-140`, die Teile von `iam` aus `PRV-CT-105`, `PRV-CT-106`, `PRV-CT-130` und `PRV-CT-132` und die Teilfälle von `iam` aus `PRV-CT-102` und `PRV-CT-114` |
| `referenzanwendung/src/durchstich/` | update | Träger P: Zellen dieses Slice mit „I und P“ an PostgreSQL |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/integration/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakIntegrationTest.kt` | update | `PTC-CT-12`, `PTC-CT-15`, `PTC-CT-01` mit `active`, `PTC-CT-17` und `PTC-CT-18` am echten Ziel |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/Rejections.kt` | bleibt | Rang aus slice-680; U-50 und U-55 prüfen ihn über den Adapter |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetDeadlineTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Testserver und Fälle aus slice-714 als Bestand; Lauf von `PTC-CT-28` hinter dem Adapter (ZG-8, ZG-16) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningTest.kt` | update | Fall zum Rest der Lease zieht nach ZL-6 um |
| `iam/testing/open-iam-testing/` | update | zweiter Lauf von `TGT-CT-13` (U-56); Zusatz zu `TGT-CT-07` (ZG-11, ZG-12) |
| Betreiberanleitung der Release-Dokumentation, `docs/user/ziele-und-quellen.md` | update | Übergang beim Upgrade: alle alten Instanzen vorher beenden, danach keine mehr starten, Ziele von `iam` vorher mit den Bindungen anderer Fachdomänen abgleichen (`SPEC-202` Nr. 6, `SPEC-674` Nr. 4 d)); überschneidende Ziele und ihre Lösung, Ersatz und Entfernen eines Ziels |
| `docs/user/komposition.md`, `docs/user/ziele-und-quellen.md`, Betreiberanleitung | update | `lateEffectBound` je Ziel: Bedeutung, Berechnung für Keycloak (`SPEC-137` Nr. 11), kein Standardwert; Upgrade-Schritt: Angabe vor der ersten Initialisierung setzen. Das Nachtragen für ein entferntes Ziel beschreibt slice-679 |
| `iam/application/open-iam-provisioning/src/main/` (`TargetConfiguration`) | update | `lateEffectBound` und `timeouts` (`SPEC-453` Nr. 1), Prüfung der Werte; `ConnectorBinding` je `targetType` mit einem Eintrag je Ziel (ZG-9) |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` | update | Eine Instanz für alle Ziele des Typs: `TransportSecurity`, Zeitgrenzen und eigener `HttpClient` je `targetId`; ohne Einstellungen `BINDING_VIOLATION` (ZG-9, ZG-11, ZG-12); Prüfung unmittelbar vor jedem schreibenden Senden, keine Wiederholung im HTTP-Client, Abbruch mit dem Ende von `apply` (ZG-16) |
| `tools/repo/ports/signaturstand.txt` | update | `RETIRED`; `open-iam-api` unverändert |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger I ist der IAM-Anschluss in `make test`, B die Bibliothek mit Beispiel-Fachdomäne, V eine Prüfung am Quelltext
oder Build. Zellen, die [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), slice-839,
slice-840, slice-673, slice-675 und slice-674 für B führen, stehen hier mit dem Teil von `iam`.

Der Adapter gibt einen Wert als Menge mit einem Eintrag weiter und ein Entfernen als leere Menge; die Commands der
Ziele bleiben unverändert. Beleg sind die bestehenden Fälle
([ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)). Als Wirkung des Entfernens gibt er für jede
Klasse `false` und zweimal `NEVER` an ([ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md)). Sein
Deskriptor nennt je Feld und für die Mitglieder `UNKNOWN`
([ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md); U-76).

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
| Früherer Bereich bis slice-679 | I, Übergangsfall ohne Kennung | Ein Ziel, das `ACTIVE` war, wird je eigener Lauf entfernt, mit anderem Endpunkt ersetzt und erhält einen anderen `container`, ohne offenen Aufruf: Der bisherige Bereich bleibt gegenüber einem anderen Mandanten und einer anderen Fachdomäne belegt (`BINDING_OVERLAP`), auch nach vorgestellter Uhr und unveränderter Übergabe. Ziele desselben Mandanten von `iam` hält er nicht auf (U-4, U-8a, U-42). In slice-679 ersetzen U-8b und U-30 bis U-33 den Fall | Bisheriger Bereich ist sofort frei; er sperrt auch die eigene Nachfolgerin |
| U-9 | V, `ARCH-NEG-44`, dazu Messung | Übernahme, Prüfung, Schreibaufruf, Verifikation, Wiederholung und Quarantäne eines Auftrags liegen allein in `blf-provisioning`: `OrderStateMachine.kt` und die Ausführung in `OrderProcessor.kt` sind gelöscht, `git grep` findet keine Verwendung. In `open-iam-provisioning` findet die Suche nach jeder Zuweisung eines Auftragszustands allein die Anlage in `PENDING`, das Verwerfen beim Löschen des Quellobjekts (`SPEC-125` e)) und die Abbildung des `OrderStore`; das Verwerfen überholter Aufträge läuft über die Bibliothek. §7 nennt jede Fundstelle. `make architecture-check` hält die Regel danach; einen Zustandsübergang unter anderem Namen und einen Worker, der allein Auftragszustände schreibt, hält das Review | Bisherige `OrderProcessor.kt` wieder eingesetzt; `DesiredStateRecorder` verwirft überholte Aufträge weiter selbst |
| U-10 Regel gegen eine zweite Ausführung | V, `make architecture-fixtures`, `ARCH-NEG-44` | Befund: Klasse außerhalb von `target` mit Import von `ApplySession`, Klasse in `open-iam-access` mit ausgeschriebenem Namen, `object OrderStateMachine`, Import im Paket `targetx`. Ohne Befund: Import im Paket `target`, Name im Kommentar | Muster `ApplySession` aus der Konfiguration genommen; Zone als `target*` statt als ganzes Paketsegment; Muster der Deklaration entfernt |
| U-11 Überschneidung mit anderer Fachdomäne | I, `PRV-CT-112` | `ACTIVE`-Bindung einer anderen Fachdomäne, danach erste Initialisierung mit `iam`, je mit offenem Entzug: Bindung von `iam` `BLOCKED` mit `BINDING_OVERLAP`, ihr Entzug offen mit `BINDING_NOT_ACTIVE`, kein Schreibaufruf, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`; die andere bleibt `ACTIVE` mit gleicher `version`, ihr Entzug wird `VERIFIED`; `checkBindings` nennt sie in `overlaps`. Den Bericht prüft slice-656, das Stilllegen der anderen slice-659 | Übertragung vergleicht nur Bindungen von `iam`; beide werden gesperrt; wartender Entzug ohne Meldung; `overlaps` nennt die andere nicht |
| U-12a Nur vorgelegte Bindung | I, `PRV-CT-112`, eigener Lauf | Eine nur vorgelegte Bindung im selben Bereich sperrt die von `iam` nicht; ihre Freigabe danach ist `BINDING_OVERLAP` | Vorgelegte Bindung zählt |
| U-12b Früher freigegebene Bindung | I, `PRV-CT-112`, je eigener Lauf | Die Bindung der anderen war `ACTIVE` und ist bei der ersten Initialisierung mit `iam` manuell gesperrt bzw. nach einer Versionssperre erneut vorgelegt (`PROPOSED`): Die von `iam` ist `BLOCKED` mit `BINDING_OVERLAP` | Die Prüfung liest den jetzigen Zustand statt, ob die Bindung je `ACTIVE` war |
| U-14 Zwei Arbeiten | I, `PRV-CT-114`, Teil mit `iam` | `PROVISIONING_ORDER` und `DOMAIN_PROVISIONING_ORDER` lassen je die Aufträge der anderen unverändert | `DOMAIN_PROVISIONING_ORDER` übernimmt auch `iam`; `PROVISIONING_ORDER` übernimmt auch andere Fachdomänen |
| U-15 Aufträge einer beendeten Instanz | I, `PRV-CT-113` | Bestand der vorherigen Fassung mit zwei Aufträgen in `IN_PROGRESS` ohne gesendeten Schreibaufruf: Der mit abgelaufener Lease läuft nach dem Start, der mit laufender erst nach ihrem Ablauf | Übernahme ohne Prüfung der Lease |
| U-16 Unbekannter Ausgang der vorherigen Fassung | I, `PRV-CT-113` | Offener Entzug, Auftrag in `QUARANTINED` und beim Löschen des Quellobjekts verworfener Auftrag mit `outcomeUnknown`, zwei solche an einer Ressource, je danach ein neuer Entzug: sofort gesendet, `VERIFIED` erst nach der Frist ab der Übertragung; eine neue Zuordnung wartet bis dahin | Allein offene Aufträge übertragen; Sperre endet mit dem ersten geklärten Aufruf; Lesen vor der Frist hebt sie auf |
| U-17 Ohne Nachweis der vorherigen Fassung | I, `PRV-CT-113` | Entzug läuft, Zuordnung wartet; den Bericht prüft slice-656 | Entzug wartet ohne Nachweis |
| U-18 Entzug für `iam` | I, `PRV-CT-130` | Zellen zu `PRV-CT-130` aus slice-674 mit `iam` und der Zielvorgabe eines `apply` | `removesOnly` allein aus der Art der Operation; Erweiterung läuft mit |
| U-19 Ohne `lateEffectBound` | I, `PRV-CT-132` | Bindung `ACTIVE`; Entzug nach `UNKNOWN` sofort, bleibt offen, Lesen je 300 s über die lesenden Wiederholungen hinaus ohne `QUARANTINED`; andere Zuordnung wartet; `checkBindings` nennt `CAPABILITY_MISSING` | Standardwert eingesetzt; erneutes Lesen zählt |
| U-20 Angabe nachgetragen oder geändert | I, `PRV-CT-132` | Nachtrag: nach Ablauf beide `VERIFIED` ohne Entscheidung einer Person. Kleinerer Wert: längere Frist gilt. Entfernt: Wert beim Aufruf gilt weiter. Null: `CONNECTOR_CONFIGURATION_INVALID` | Nachtrag gilt allein für neue Aufrufe; entfernte Angabe beendet die Frist |
| U-21 Getrennte Ziele ohne Aussage | I, `PRV-CT-106` | Zwei bisher getrennte Ziele von `iam`: beide `ACTIVE` | Zwei Ziele von `iam` brauchen eine Aussage |
| U-22 Andere Fachdomäne gegen `iam` | I, `PRV-CT-106` | Freigabe im Teil eines Ziels von `iam`: `BINDING_OVERLAP` ohne Namen | `iam` fehlt in der Prüfung |
| U-23 Nachweis je Ziel | I, `PRV-CT-105` | Einstellungen außerhalb des Nachweises: Garantie `NONE`; anderer Host mit erfassten Einstellungen: Garantie gilt | Garantie ohne Fälle gilt; Nachweis gilt für jede Einstellung; Nachweis gilt allein für dieses Ziel |
| U-24 `iam` ohne Prüfwert | I, `PTC-CT-13`, Gegenprobe | Ziel mit `settings` und ohne Wert: Zugriff läuft | Auch `iam` braucht einen Wert |
| U-25 Wiederholbare Aufrufe am echten Ziel | Integrationseinheit des Keycloak-Connectors, `PTC-CT-15` | Jeder Entzug zweimal: gleicher Endzustand, kein dauerhafter Fehler | Fehler des zweiten Entzugs gilt als dauerhaft |

U-16 bis U-20 folgen aus
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md), U-21 bis U-24 aus
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md) und
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md). `KC-E2E-004` und
`KC-E2E-009` laufen unverändert in `make keycloak-e2e-embedded`; `LC-E2E-014` und `PROV-E2E-004` folgen der Fassung in
der Spezifikation.

**Bau-Zellen zu Überschneidung über Mandanten und Übergabe** (`SPEC-674` Nr. 4 b), `SPEC-675` Nr. 3 d) und e),
`SPEC-357` Nr. 2 und Nr. 3, `SPEC-440` Nr. 6 l), `SPEC-677` Nr. 2 a);
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)). A und B sind zwei
Mandanten. Träger P sind dieselben Fälle an PostgreSQL als E2E aus `referenzanwendung/` hinter `make e2e-embedded`
(`SPEC-682`). Die Zellen ohne `iam` trägt slice-667 (O-1 bis O-16), U-26 bis U-28 und U-30 bis U-38 slice-679.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| U-29 Befund beider Mandanten | I und P, `PRV-CT-136` | `checkBindings` nennt je die andere in `overlaps`, auch bei der ersten Initialisierung, in der A vor B übertragen wird | Befunde entstehen je Mandant vor der Übertragung der übrigen |
| Sperre über Mandanten bis slice-679 | I und P, Übergangsfall ohne Kennung | Ziel in A `ACTIVE` mit offenem Entzug, Übergabe in B im selben Bereich: Allein die übergebene Bindung in B ist `BLOCKED`. A bleibt `ACTIVE`, sein Entzug wird `VERIFIED`, in Bestand und Auditkette von A entsteht durch die Übergabe keine Zeile. In slice-679 ersetzt U-26 den Fall | Übergabe in B schreibt an der Bindung von A; B wird `ACTIVE` |
| U-39 Jede Übergabe überträgt | I und P, `PRV-CT-139` | Erste Übergabe mit zwei Zielen, einem mit zwei Endpunkten: `adopted` einmal mit beiden, `ACTIVE`. Unverändert: `adopted` einmal, keine neue `version`, kein `OPERATOR_BINDING_CHANGE`. Leere Liste mit genannter Entfernung: `removed` vor `adopted`, `RETIRED`. `DOMAIN_TARGET` in der Liste prüft slice-657 | `adopted` fehlt bei unveränderter Übergabe; `adopted` läuft vor `removed` |
| U-40 Nach dem Restore nicht genannt | I und P, `PRV-CT-139` | Eine Bindung mit offenem Entzug fehlt in der Liste: `BLOCKED` mit `BINDING_NOT_ACTIVE`, Bereich belegt, ein Logeintrag, Entzug offen und einmal gemeldet, `checkBindings` nennt sie. Übergabe mit ihr: `ACTIVE`, Entzug `VERIFIED`; mit ihr in `removedBindingIds`: `RETIRED` | Bindung bleibt `ACTIVE`; sie wird `RETIRED`; Logeintrag fehlt |
| U-41 Nach dem Restore ersetzt | I und P, `PRV-CT-139` | Die Liste nennt dasselbe Ziel unter neuer Kennung: Ersatz, Entzug unter der neuen `VERIFIED`, die alte `RETIRED` | Ersatz wird allein über `removedBindingIds` erkannt |
| U-42 Vertauschte Kennungen | I und P, `PRV-CT-139` | Zwei Ziele unter vertauschten Kennungen, je mit offenem Entzug: Beide sind Ersatz, jeder Entzug wird am eigenen Ziel `VERIFIED`. Wechselt eine Kennung zu einem anderen Ziel und fehlt das bisherige: dessen Entzug offen, ohne Schreibzugriff und gemeldet | Eine Kennung mit anderer `targetId` gilt als unverändert; ihr offener Entzug wird am neuen Ziel gesendet |
| U-43 Kennung einer anderen Fachdomäne | I und P, `PRV-CT-140` | `OPERATOR_BINDING_INVALID`, `REJECTED` im Audit, `adopted` nicht gerufen, nichts geändert | `foreign` erst nach dem Schreiben des Stands; Treffer übergangen |
| U-44 Ausnahme in der Übertragung | I und P, `PRV-CT-140` | Ausnahme in `adopted`: Stand, Belegungen, Aufträge und Zielbindungen unverändert; die Wiederholung gelingt | `adopted` in eigener Transaktion |
| U-45 Übergabe trotz Überschneidung | I und P, `PRV-CT-140` | Die Übergabe gelingt, die Bindung ist `BLOCKED` | Überschneidung weist die Übergabe ab |
| U-46 Fehlender Vertrag | I und P, `PRV-CT-140` | `open-iam-provisioning` ohne gebundenen Vertrag: `PORT_NOT_CONFIGURED`. Ohne `open-iam-provisioning` startet die Komposition ohne ihn | Fehlender Vertrag bleibt unbemerkt; er ist auch ohne `open-iam-provisioning` Pflicht |
| U-47 Löschen ohne `RemovalRelease` | I, `PRV-CT-115` | Konto in `DELETED` mit `allowDelete = true`: gelöscht und `VERIFIED` ohne `RemovalRelease` | Die Prüfung vor dem Schreiben verlangt auch für `iam` eine `RemovalRelease` |
| U-48 Löschumfang von `iam` | I, Zusatz nach `SPEC-679` Nr. 4 | Löschen einer Identität mit offenen und abgeschlossenen Aufträgen: Es gilt allein `SPEC-125` e); der Teilnehmer von `blf-provisioning` ändert keinen Auftrag und keine Ressource von `iam` | `MutationParticipant.applied` der Bibliothek wirkt auch für `iam` |
| U-49 Keine offenen Klassen für `iam` | I, Zusatz nach `SPEC-675` Nr. 3 | Der Connector eines Ziels von `iam` nennt `partsGuarded` falsch: `unguardedClasses` seiner Bindung ist nach Upgrade und nach Übergabe leer; Anlage und gemischter Auftrag laufen wie bisher (Z-30) | Übertragung trägt die Klasse ein; Klasse ohne Nachweis hält auch Aufträge von `iam` an |
| U-50 Unbekannter Ausgang neben vorübergehendem Fehler | I, Keycloak-Connector und Worker der Bibliothek; `TGT-CT-14` siebter Fall, Bestand aus slice-680 | Zwei Entzüge eines `apply`, je Reihenfolge ein Lauf: 429 und 503, 503 und 429. Beide Male meldet der Connector `OUTCOME_UNKNOWN`, der Auftrag geht nach `RECONCILING`, und die Schreibsperre besteht. Folgelauf: Eine neue Sollversion erteilt das Recht wieder, der frühere Entzug wirkt im Ziel verspätet: Die Zuordnung wird erst nach dem Ende der Sperre gesendet und besteht am Schluss | Connector meldet den ersten nicht dauerhaften Fehler: Nach 429 und 503 ist der Auftrag `RETRYABLE` ohne Sperre, die neue Sollversion verwirft ihn sofort, und der verspätete Entzug nimmt das neu erteilte Recht weg |
| U-51 Keine Liste für `iam` | I, `PRV-CT-151` | Ein Bestandslauf von `iam` mit einem nicht geführten Objekt: kein Eintrag in `blf_prov_inventory_finding` | Lauf von `iam` speichert Einträge |
| U-52 Aktivsein bei `iam` | I, `PRV-CT-156` | Ziel ohne `disableConvention`, `state` fehlt im Lesen: Der Entzug einer Zuordnung läuft und ist `VERIFIED`. Inaktives Konto und Zielvorgabe ohne `state`: kein `ENABLE` | Fehlendes `active` gilt auch bei `iam` als `UNREADABLE`; fehlendes `state` der Zielvorgabe gilt als „aktiv“ |
| U-53 Verwerfen bei `iam` | I, Zusatz nach `SPEC-677` Nr. 5 | `DISCARD` eines Entzugs von `iam` gibt nichts auf: kein `REMOVAL_ABANDONED` im Audit; die nächste Sollversion entzieht ihn wie bisher | Aufgeben gilt auch für `iam` |
| U-54 `active` am echten Ziel | Integrationseinheit des Keycloak-Connectors, `PTC-CT-01` | Nach `DISABLE` ist `active` falsch, nach `ENABLE` wahr, soweit der Adapter `state` nennt | Connector meldet `active` fest |
| U-55 `STOP` nach unbekanntem Ausgang | I, Keycloak-Connector, `TGT-CT-14` vierter Fall, Bestand aus slice-680; Adapter | Nach vorübergehendem Fehler und `STOP`: kein schreibender Aufruf, `STOPPED`. Nach unbekanntem Ausgang und `STOP` nennt `failure` `OUTCOME_UNKNOWN`; der Adapter meldet `UNKNOWN`, `calls` behält den Aufruf | `STOPPED` verschweigt einen unbekannten Ausgang |
| U-56 `STOP` aus `lockShared` | I, `TGT-CT-13` zweiter Lauf am Testziel mit zwei gemeinsamen Zielobjekten, die es nacheinander sperrt; Adapter und Worker. Keycloak: `notApplicable` | Zuordnung an Gruppe 1 endet unbekannt, `lockShared` für Gruppe 2 liefert `STOP`: `STOPPED` mit `failure` `OUTCOME_UNKNOWN`, kein weiterer schreibender Aufruf, `RECONCILING`, der Aufruf steht in `calls`. Folgelauf: Der Entzug der Zuordnung ist nicht `VERIFIED`, solange der erste Aufruf noch wirken kann; wirkt er verspätet, wird sie erneut entzogen | `STOP` aus `lockShared` verschweigt einen unbekannten Ausgang: `calls` ist leer, der Entzug wird zu früh `VERIFIED`, und das Recht besteht weiter |
| U-57 Übersetzung der Ergebnisse | I, `PRV-CT-146` | Je eigener Lauf: `ACCEPTED`, `ALREADY_PRESENT`, `STOPPED` mit und ohne `failure`, `RETRYABLE`, `OUTCOME_UNKNOWN`, `PERMANENT`, `AMBIGUOUS`; `readState` mit Fehler und mit zwei Treffern: Ergebnis, `code` und Grund nach `SPEC-674` Nr. 4. `reasonCodes` nennt weder `VERIFICATION_MISMATCH` noch `RETRIES_EXHAUSTED` | `AMBIGUOUS` gilt als `RETRYABLE`; zwei Treffer gelten als `FOUND`; `reasonCodes` nennt einen Code des Frameworks |
| U-58 Codes in `QUARANTINED` | I, `PRV-CT-146` | Je Zeile der Tabelle in `SPEC-674` Nr. 4 ein Lauf: `lastReasonCode` und `lastErrorCode` wie dort; in jedem anderen Zustand außer `DISCARDED` `reasonCode` und `code` | `lastErrorCode` bei `MATCH_AMBIGUOUS` gesetzt; bei `RETRIES_EXHAUSTED` ungesetzt; Abweisung ohne Grund ohne `OPERATION_REJECTED` |
| U-59 Überholt | I, `PRV-CT-146` | `DISCARDED`, `lastReasonCode` `SUPERSEDED`, `lastErrorCode` ungesetzt | Überholter Auftrag mit `lastErrorCode` `ORDER_SUPERSEDED` |
| U-60 Abweisung neben ausstehendem Entzug | I, `PRV-CT-146` | Zwei Entzüge, einer abgewiesen, einer angenommen und noch sichtbar: `RETRYABLE`; danach nicht mehr sichtbar: `QUARANTINED` mit dem Grund der Abweisung | Abweisung beendet den Auftrag, obwohl ein Entzug aussteht |
| U-61 Grund neben behaltenem Wert | I, `PRV-CT-146`, Testziel, das einen Wert behält | Zuerst ein behaltener Wert, dann ein anderer Entzug abgewiesen: Grund des Entzugs | Grund der ersten Abweisung, auch wenn sie einen behaltenen Wert betrifft |
| U-62 Prüfung des Adapters hält an | I, `PRV-CT-146` | Ausnehmung trifft über die Kennung: `QUARANTINED` mit `SCOPE_VIOLATION`, kein schreibender Zielaufruf. Suchschlüssel nicht verfügbar: `RETRYABLE` mit `PRINCIPAL_KEY_UNAVAILABLE` | Anhalten durch die Prüfung des Adapters gilt als `STOPPED` |
| U-63 Ausnehmung nach unbekanntem Ausgang | I, `PRV-CT-146` | Die Ausnehmung entsteht zwischen zwei Entzügen, der erste mit unbekanntem Ausgang: `RECONCILING`, der Aufruf steht in `calls` | Ausgang der Prüfung geht dem unbekannten vor |
| U-64 Rückfrage am echten Ziel | Integrationseinheit des Keycloak-Connectors, `PTC-CT-17` | Zahl und Lage der `PROCEED` je schreibendem Zielaufruf, `STOP` beim ersten und zweiten, vorhandenes Objekt: `ALREADY_PRESENT`, unverändert. Keycloak kennt keinen Entwurf: „Entwurf und Commit“, (a) bis (k) und die weiteren Läufe nach Entzug des Rechts (slice-733, slice-741) stehen als `notApplicable` mit diesem Grund im Nachweis. Die Klasse in `unguardedClasses` entfällt | Rollen und Gruppen eines `apply` mit einer Rückfrage gesendet; Nachweis lässt den Grund weg |
| U-65 Grund am echten Ziel | Integrationseinheit des Keycloak-Connectors, `PTC-CT-18` | Je Fehler, den der Realm liefern kann, mit synthetischem Wert in der Antwort: Grund aus `reasonCodes` oder keiner, der Wert steht in keinem Ergebnis; `Retry-After` als `retryAfter`; Rang in beiden Reihenfolgen | Text des Ziels als Grund übernommen; `Retry-After` geht verloren |
| U-66 Ohne Nachweise der Anlage und Änderung | I, `PRV-CT-160`, `PRV-CT-167`, „Fachdomäne `iam`“, Zusatz nach `SPEC-678` Nr. 1 | Connector eines Ziels von `iam` ohne `PTC-CT-22` bis `PTC-CT-24`, je eigener Lauf ohne `PTC-CT-28` und ohne `PTC-CT-36`: Lesen, Anlage, Änderung und Entzug laufen wie bisher; `initialSecretClasses` und `unprovenOperations` sind nach Upgrade und Übergabe leer, `identityField`, `targetIdentity` und `confirmedState` sind leer | Bibliothek verlangt die Nachweise auch für `iam`: Anlage endet `CAPABILITY_MISSING`; Lesen gilt ohne `PTC-CT-36` als `UNREADABLE`; `targetIdentity` gesetzt |
| U-67 Beleg aufgeben und Fehlen bestätigen | I, `PRV-CT-165`, `PRV-CT-172` | `releaseOwnership` und `confirmAbsence` für eine Ressource von `iam`: je `ACCESS_DENIED`, auditiert, Beleg unverändert, kein Zielzugriff | Die `ProvisioningAuthority` von `iam` erlaubt `OWNERSHIP_RELEASE`; sie erlaubt `ABSENCE_CONFIRM` |
| U-68 Andere Version des Connectors | I, `PRV-CT-168`, `PRV-CT-169` | Nach dem Wechsel mit der Komposition des Betreibers erfüllt `ABSENT` den Entzug; für ein nicht gezeigtes Mitglied kein Aufruf | Regel für die ganze Ressource gilt auch für `iam`; Regel für nicht gezeigten Inhalt gilt auch für `iam` |
| U-69 Belegtes Ziel und Zulassung | I, `PRV-CT-200`, `PRV-CT-182` | `STOPPED` ohne `STOP` länger als die Höchstwartezeit: wie bisher, `waitingSince` leer, keine Meldung, beide Angaben des Ergebnisses leer. Eine `AdmissionBinding` für `iam`: `PORT_NOT_CONFIGURED`; `lockId` ist an jedem Auftrag leer | Regel zum Warten gilt auch für `iam`; Vertrag für `iam` angenommen |
| U-72 Nicht gesichertes Ziel | I, `PRV-CT-206`, `iam` | `UNREADABLE` und `REJECTED` mit `TRANSPORT_NOT_SECURED`: dauerhafter Fehler wie bisher, `QUARANTINED`, `waitingSince` leer, keine Meldung `TARGET_NOT_SECURED` | Warten nach `SPEC-677` Nr. 9 f) gilt auch für `iam` |
| U-70 Übernahme von `iam` | I, `PRV-CT-177`, `PRV-CT-179` | Individuelle Übernahme mit Entzug und Erweiterung: ein Auftrag je Paar wie bisher, kein `ADOPTION_INCOMPLETE` oder `ADOPTION_ABANDONED`, die Angabe zum Ende ist leer. Jeder Auftrag, auch der einer Übernahme, trägt `adoption` falsch. Kommt währenddessen ein Inhalt hinzu, dessen Abwesenheit eine Schutzmaßnahme verlangt, gilt der bisherige Weg | Regel zu den Aufträgen einer Übernahme gilt auch für `iam`; `adoption` ist bei `iam` wahr; der Entzug wartet auf das Ende der Übernahme |
| U-73 Wiederaufnahme bei `iam` | I, Zusatz nach `SPEC-119` Nr. 3 und `SPEC-677` Nr. 5 | `RESUME` über `ProvisioningOrderPort` bei `PRIVILEGE_EXCEEDED`, `SCOPE_VIOLATION` und einem überholten Auftrag: je `PROVISIONING_RESUME_REJECTED`, unverändert `QUARANTINED`, auditiert wie bisher | Regel für andere Fachdomänen gilt auch für `iam`: angenommen; überholter Auftrag wird `DISCARDED` |
| U-74 Nicht deklarierter Inhalt bei `iam` | I, Zusatz nach `SPEC-675` Nr. 1 und `SPEC-678` Nr. 1 | Der Adapter nennt in `read` und `list` `UNDETERMINED`, jede Klasse von `iam` führt `fullyManaged` falsch, auch nach Upgrade und Übergabe: keine Vorlage, keine Meldung | Klasse von `iam` mit `fullyManaged` wahr; Adapter nennt `NONE` |
| U-75 Dauerhafte Speicherung bei `iam` | I, `PRV-CT-221`, letzter Satz | Der Adapter nennt in `read` und `list` immer `PERSISTED`: `VERIFIED` wie bisher, kein Warten mit `NOT_PERSISTED`, `waitingSince` leer | Ein Auftrag von `iam` wartet |
| U-76 Leer im Ziel bei `iam` | B, `PRV-CT-227`, „Fachdomäne `iam`“ | Der Deskriptor nennt je Feld und für die Mitglieder `UNKNOWN`, die Klasse gibt `NEVER` an: keine Abweisung | Prüfung auch für `iam` |
| U-71 Wartezeit nach `STOP` und unbekanntem Ausgang | I, zu U-55, `SPEC-166`, `SPEC-677` Nr. 9 c); Adapter und Worker der Bibliothek, steuerbare Uhr, Jitter fest | Ein Entzug endet mit unbekanntem Ausgang, danach `STOP`: Der Adapter gibt `retryAfter` aus `failure` an `UNKNOWN` weiter, der Auftrag steht in `RECONCILING`. Je ein Lauf mit `Retry-After` unter dem Backoff, zwischen Backoff und Höchstwartezeit, über der Höchstwartezeit und ohne: Der nächste Lauf ist genau nach min(max(Backoff, r), Höchstwartezeit) fällig, ohne r nach dem Backoff, vorher übernimmt ihn kein Worker. Gegenfall vorübergehender Fehler mit `Retry-After`, danach `STOP`: `STOPPED` ohne `retryAfter`, die Folge bestimmt die Prüfung, die abwies | Nächster Lauf sofort fällig; Adapter verwirft `retryAfter`; Wartezeit ohne Höchstwartezeit; r statt des größeren Backoffs |

**Zeitgrenze und Lease** (`SPEC-678` Nr. 1, `SPEC-119` Nr. 3, `SPEC-135`). Uhr gestellt; Aufbau 5 s, Aufruf 30 s,
Lease 300 s.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZG-8 Keycloak-Connector | I, `PTC-CT-28`, Keycloak-Connector hinter dem Adapter am verstummenden Testserver in `make test` | Nach `SPEC-135`: schreibend ohne vollständige Kopfzeilen `UNKNOWN`, auch bei (d), obwohl der Aufbau noch nicht fertig war: Allgemein wäre das `RETRYABLE` (`SPEC-678` Nr. 1), am Keycloak-Connector gilt `SPEC-135`; (e) mit vollständigen Kopfzeilen gilt der Status; Lesen und Token brauchen den Text einer 2xx; Sperre und Entwurf `notApplicable` | Frist endet beim Lesen mit den Kopfzeilen; Connector wartet beim Schreiben auf den Text; abgelaufener Aufbau vor einem schreibenden Aufruf ist `RETRYABLE` |
| ZG-9 Startprüfung und Werte je Ziel | I, `PRV-CT-204` | Summe gleich der Lease, größer, 1 ms kleiner und zwei Ziele desselben `targetType`, allein das zweite verletzt, mit den Ergebnissen aus ZG-7 (slice-716); null und doppelte Einträge gelten nicht für `iam`. Dazu an der Betreiberkomposition zwei Keycloak-Ziele mit verschiedenen Zeitgrenzen am verstummenden Testserver: Jeder Aufruf endet nach der Grenze seines Ziels, und die Startprüfung rechnet mit denselben Werten | Ziele von `iam` nicht geprüft; Werte des ersten Ziels gelten für beide; Prüfung oder Connector rechnet mit den Vorgaben |
| ZG-11 TLS je Ziel | I, `TGT-CT-07`, `SPEC-267` Nr. 11 c) (2) | Zwei Keycloak-Ziele derselben Gegenstelle, deren Zertifikat von einer CA stammt, nicht selbst Anker ist und keinen prüfbaren Rückrufstand hat; `OFF` allein am ersten: Das erste gelingt, das zweite endet danach mit `TRANSPORT_NOT_SECURED`. Eigener Lauf mit einem Anker allein am ersten | Gemeinsamer `HttpClient`: Das zweite nutzt die offene Verbindung des ersten; Einstellung des ersten gilt für beide |
| ZG-12 Ziel ohne Einstellungen | I, `TGT-CT-07`, `SPEC-453` Nr. 1 | `readState` und `apply` mit einer `targetId` ohne Einstellungen: dauerhaft `BINDING_VIOLATION`, keine Verbindung, kein Aufruf von `SecretProvider` | Vorgaben gelten still |
| ZG-16 Senden am Keycloak-Connector | I, `PTC-CT-28` (f) bis (h), Aufbau wie ZG-8 | (f) und (h) wie ZG-13 und ZG-15 (slice-716), je schreibendem Aufruf: nach Ablauf der Summe keiner am Testserver, `RETRYABLE`; nach dem Trennen genau einer, `UNKNOWN`. (g) TLS-Testserver, der den Handshake erst nach dem Ende von `apply` beantwortet: kein schreibender Aufruf, Ergebnis nach `SPEC-135` `UNKNOWN` | Prüfung vor dem Senden entfällt; Zeit zählt ab der Antwort von `beforeWrite`; HTTP-Client sendet nach dem Ende von `apply` oder wiederholt nach dem Abbruch selbst |
| ZL-6 Lease für `iam` | I, `PRV-CT-05` | wie ZL-1 bis ZL-5 und ZL-7 bis ZL-13, dazu OA-1 und OA-7 aus slice-734 sowie E-28 und E-29 aus slice-666, je mit einem Fake-Connector mit Entwurf. Ein vor der Rückkehr schon bestätigter Entzug bleibt `VERIFIED`, kein neuer Auftrag entsteht; `CONNECTOR_RETRYABLE` steht als `lastErrorCode`, nach Erschöpfung mit `lastReasonCode` `RETRIES_EXHAUSTED` | wie dort, je am Weg von `iam`; bisheriges Verhalten „sofort fällig, ohne Zähler“ bleibt; Rückkehr legt für `iam` einen neuen Entzug an |

**Bestand, der sich ändert:** Heute verlängert allein `beforeWrite`, und bei zu kurzem Rest geht der Auftrag ohne
Zähler nach `RETRYABLE` (`OrderStateMachine.stopped`; `ProvisioningTest`, „ohne Rest der Lease für ein Schreiben
sendet der Versuch nichts“). Die Spezifikation verlangt jetzt Code und Zähler. Der Fall zieht nach ZL-6 um; sein Rest
ist leer.

**Satztabelle zu Zeitgrenze und Lease für `iam`:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-678` Nr. 1, Satz 1, 2 und 5 bis 10 | Zeitgrenze und Ergebnis je Art von Aufruf | ZG-8; Sperre und Entwurf gibt es am Ziel nicht (`notApplicable`) |
| Satz 3 und 4, `SPEC-453` Nr. 1 | Connector und Bibliothek erhalten je Ziel dieselben Werte | ZG-9, Lauf an der Betreiberkomposition |
| `SPEC-453` Nr. 1, `SPEC-139` | TLS-Einstellungen je `targetId`, keine Verbindung eines Ziels für ein anderes; ohne Einstellungen `BINDING_VIOLATION` | ZG-11, ZG-12 |
| Satz 11, `SPEC-135` | Keycloak: Kopfzeilen beim Schreiben, Text einer 2xx beim Lesen und am Token | ZG-8 |
| letzter Absatz, `SPEC-119` Nr. 3 | Verlängern, Übernahme, zu kurzer Rest, Code als `lastErrorCode` | ZL-6; Reihenfolge je Paar: Z-17 |
| `SPEC-678` Nr. 1, Senderegel; `SEC-539` | gilt auch für `iam` | ZG-16; Uhr: Ausnahme wie in slice-716, das Review prüft sie |
| `SPEC-678` Nr. 1, „Nachweis der Zeitgrenze“; `THR-518` | `iam` ausgenommen: Ein fehlender Nachweis hält nicht an | U-66 |
| `SPEC-678` Nr. 1, „Belegtes Leserecht“ | `iam` ausgenommen: Ein fehlender Nachweis hält nicht an | U-66 |
| `SPEC-678` Nr. 1, „Teile und Leserecht“; `PTC-CT-14` (a) bis (d) | `iam` ausgenommen | Ausnahme: Die Läufe gelten für Ziele von `iam` nicht; ob dort etwas gelten soll, klärt [slice-730](slice-730-verschwiegenes-beim-lesen-von-iam-zielen-festlegen.md) |
| `SPEC-677` Nr. 9 a) | Offener Aufruf nach `UNKNOWN` ohne `PROCEED` auch für `iam`; der Teil „Schon bestätigter Entzug“ nicht | ZL-6 |
| `SPEC-119` Nr. 3, „Verlorene Lease“; `SPEC-674` Nr. 3 | Meldung, Zähler und Kennung der Instanz auch für Aufträge von `iam` | ZL-6 |
| `SPEC-164`, `SPEC-428` Nr. 3 a) | Summe je Ziel kleiner als die Lease | ZG-9 |
| `SPEC-210`, `SPEC-013` | Zählung und Erschöpfung mit `lastReasonCode` `RETRIES_EXHAUSTED` | ZL-6 |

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
| Boundary (Erstübernahme) | I | `PRV-CT-58` | Individuelle Vorschau und Freigabe von `iam`, `adopt` und Auftrag über den `OrderStore` von `iam`: dieselben Bezüge, Freigabebelege und Abweisungen wie in der Zelle zu `PRV-CT-58` in slice-673. |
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

**Nicht lesbarer Auftrag** (`PRV-CT-229`, `BGW-SC-10`), Aufbau, Erwartung und rote Mutation in
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md)
§3. Für `PROVISIONING_ORDER` der Fachdomäne `iam` laufen hier:

| Zellen | Inhalt | Träger |
|---|---|---|
| NP-1 bis NP-4 | übrige Aufträge laufen, Meldung mit `iam.work.row.unreadable`, Heilung, Ausfall der Datenhaltung | I, `make test` |
| NP-5 | `claim`, `byResource` und `held` am `OrderStore` von `iam` | I, Double und PostgreSQL |
| NP-7, NP-9 | jüngerer Auftrag desselben Kontos; nicht lesbarer Löschauftrag und Reaktivierung | I, `PRV-CT-229` (4) und (6) |
| NP-10, Teil Löschen | Löschen des Quellobjekts leert offene und abgeschlossene Aufträge | I, `PRV-CT-229` (7), PostgreSQL |
| NP-13, Teilfall `SPEC-483` Nr. 9 c) | Anzeige des nicht lesbaren Auftrags; Freigabe und `retainedHold`: [slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md) | I |
| NP-14, NP-15 | nicht lesbare Anlage und Sicherheitssperre; Kennung einer späten Anlage | I, `PRV-CT-229` (12) und (13) |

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
| Anderer Mandant im selben Bereich | keiner · Ziel von `iam` · früherer Bereich; gleichzeitige Vorgänge und `contested`: slice-679 |
| Früherer Bereich | keiner · nach Entfernen · Ersatz · Wechsel, je belegt ohne Ende; das Ende trägt slice-679 |
| Bestehende Bindung in der Liste | genannt · unter neuer Kennung · Kennungen vertauscht · in `removedBindingIds` · nicht genannt |
| Aufträge beim Umzug | keiner · `PENDING` · `RETRYABLE` · `IN_PROGRESS` ohne gesendeten Aufruf mit abgelaufener · mit laufender Lease · Ausgang unbekannt, je offen · in Quarantäne · verworfen · `QUARANTINED` |
| Zeitgrenze und Lease | wie in slice-839, slice-674 und slice-716, je am Weg von `iam`; Ziel mit Vorgaben · mit eigenen Zeitgrenzen · ohne Einstellungen; TLS-Einstellung zweier Ziele derselben Gegenstelle gleich · verschieden |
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

**Einplanung** (`open` → `next`): [slice-778](slice-778-auf-dauerhafte-speicherung-im-ziel-warten.md) liegt in `done/`,
und §3 ist gegen seinen Bestand gelesen. Ein Reviewer hat den Teil zu `PTC-CT-36` in U-66, U-64 und ZL-6 gegen die
Spezifikation gelesen; sie sind noch ungeprüft
([Review](../../../reviews/2026-12-24-offener-aufruf-ohne-lease-review.md)).

**Start** (`next` → `in-progress`): [slice-778](slice-778-auf-dauerhafte-speicherung-im-ziel-warten.md) liegt in
`done/`. Der Vertrag, über den eine Übergabe des Betreibers die Bindungen von `iam` überträgt, steht in der
Spezifikation ([ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil B),
und §3 führt Fälle und Mutationen. [slice-680](../done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md)
und [slice-714](../done/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md) liegen in `done/`,
ebenso [slice-717](slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) und
[slice-718](slice-718-tls-abweichungen-einstellen-berichten-und-auditieren.md).

Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder
`open-iam-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-679](slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md) und bevor ein Slice beginnt, der
`open-iam-provisioning` ändert ([Roadmap](../in-progress/roadmap.md#nächste-wellen): W005, `slice-554` aus W006,
`slice-519` aus W014). Ausgenommen sind
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
[slice-788](../done/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md):
Sie laufen davor, und dieser
Slice übernimmt Sperrfolge und Mandantensperre mit den Zellen P1 bis P14. Beginnt dieser Slice zuerst, gehen die Zellen
in seine Matrix.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein bestehender Vertrags- oder E2E-Fall der Provisionierung
  bleibt nur mit einer Änderung der Bibliothek grün, die den Vertrag aus
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), slice-839 oder slice-840 ändert;
  dann trägt ein eigener Slice diese Änderung.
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
  wird gesperrt (`SPEC-674` Nr. 4 b)); U-11 und U-12 prüfen es, die erneute
  Übergabe danach U-13 in slice-679.
- **Frage 4 an den Architect, Vertrag der Übergabe:** Die Verträge in `blf-api` nannten keinen, über den
  `open-iam-provisioning` jede Übergabe in derselben Transaktion überträgt. — **Ausgang:** entfallen:
  `TargetBindingParticipant` steht in der Spezifikation
  ([ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) Teil B), U-39 bis
  U-46 prüfen ihn.
- Fehler auf `main`, bestätigt im [Review zu ADR-0188](../../../reviews/2026-12-23-adr-0188-review.md): Der
  Keycloak-Connector verdeckt einen unbekannten Ausgang. — **Ausgang:** entfallen:
  [slice-680](../done/slice-680-unbekannten-ausgang-am-keycloak-connector-melden.md)
   behebt es vor diesem Slice; U-50 und U-55
  halten es über den Umzug.
- Umfang: Nach der Teilung trägt der Slice 59 U-Zellen neben den Zellen zu Abweichung, IAM-Anschluss, Zeitgrenze und
  Lease. U-55 bis U-65
  gehören zum Adapter und lassen sich nicht vor den Umzug legen. — **Ausgang:** bei der Closure.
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
- Zwei Replikate wählen dieselben Aufträge, je Auftrag bleibt eine Übernahme ohne Ergebnis (gemessen in
  [slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md)).
  Der Umzug prüft eine Auswahl, die gesperrte Aufträge überspringt, und wiederholt die Messung P9. — **Ausgang:** bei
  der Closure.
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
