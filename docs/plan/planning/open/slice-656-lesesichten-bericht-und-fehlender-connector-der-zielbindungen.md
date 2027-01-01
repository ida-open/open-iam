# Slice slice-656: Lesesichten, Bericht und fehlender Connector der Zielbindungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), k),
l) · [ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md),
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Lesesicht und Bericht),
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md)
(Lesesicht),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md)
(Lesesicht),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) und
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md) (Lesesicht),
[ADR-0192](../../adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md) (ohne Ablösung und
Stilllegung),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) (Lesesicht),
[ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (Lesesicht und Bericht),
[ADR-0233](../../adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) (`outcomeUnknown` und `results`),
[ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md) (`removalWithheld`) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (Lesesicht)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3 b), Nr. 5 a) und Nr. 5 f) · `SPEC-674` Nr. 3 und Nr. 4 c) bis e) ·
`SPEC-677` Nr. 2 a) · `SPEC-678` Nr. 1 · `SPEC-428` Nr. 1 und Nr. 3 · `SPEC-679` Nr. 2 und Nr. 3 · `SPEC-288` ·
`ARC-103`, `ARC-223` · `SPEC-681`, `SPEC-682`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne liest ihre Zielbindungen, Ressourcen und offenen Aufträge über den `DomainProvisioningPort`,
der Bericht der Initialisierung nennt jede Bindung mit Sperrgrund oder Befund, und ein fehlender Connector hält
außerhalb von `iam` allein die betroffene Bindung an.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Schnitt am
2026-12-23 freigegeben, zunächst allein das Anlegen der Pläne.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zugangskennung in `BindingView` und Befund `BINDING_VIOLATION` —
  [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md).
- `BindingView.peerTrust` — [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (`tls`) und
  [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) (`ssh`).
- `peerSecurity` — [slice-729](slice-729-absicherung-einer-eigenen-lesung-der-fachdomaene.md).
- Befund eines fehlenden Nachweises der Transportabsicherung in `findings` und Bericht (`PRV-CT-212`) —
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-11); hier entsteht der Weg für
  `CAPABILITY_MISSING`.
- `extensionHold`, `holds` und `causes` in den Sichten —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- `absenceUnconfirmed` und `absenceStatedBy` —
  [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md).
- `RETIRED` in den Sichten — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Zeiten eines Auftrags und `orders` für abgeschlossene Aufträge (`PRV-CT-228`) —
  [slice-810](slice-810-zeiten-eines-auftrags-in-der-lesesicht.md), direkt danach.
- Schreibzugriff einer Fachdomäne außer `iam`: Die Grenze aus
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und
  [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md), je §3, gilt weiter (G-1 bis G-3),
  ebenso U-1 aus [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Lesesichten:** `resource`, `binding`, `bindings` und `bindingResources` mit `READ` in
      `blf-provisioning-api` und `blf-provisioning`; die Zellen zu `PRV-CT-69` und `PRV-CT-70` und zu
      [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) sowie zu `PRV-CT-109` und zur
      Lesesicht aus `PRV-CT-115`, `PRV-CT-116`, `PRV-CT-121`, `PRV-CT-136`, `PRV-CT-141`, `PRV-CT-156`, `PRV-CT-158`,
      `PRV-CT-164` bis `PRV-CT-167`, `PRV-CT-174`, `PRV-CT-175`, `PRV-CT-211` und die zu `PRV-CT-159` sind grün, ihre
      Mutationen rot.
- [ ] **Bericht:** `InitializationReport.bindingFindings`; die Zellen zu `PRV-CT-71` und zu den Bestandsfällen sowie zu
      `PRV-CT-105`, `PRV-CT-113`, `PRV-CT-132`, `PRV-CT-136`, `PRV-CT-139` und `PRV-CT-167` sind grün, ihre Mutationen
      rot.
- [ ] **Fehlender Connector:** Start und Aufträge nach
      [ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md); die Zellen zu `PRV-CT-72` und
      `PRV-CT-73` sind grün, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: `PRV-CT-28`, `PRV-CT-29`, `PRV-CT-31`, `PRV-CT-33` und `PRV-CT-35` bleiben grün, ebenso `PRV-CT-98` bis
      `PRV-CT-102`, G-1 bis G-3 aus slice-541 und 839 und U-1 aus slice-660. Den Übergangsfall „Fehlende Umsetzung“ aus
      slice-541 ersetzt `PRV-CT-72`; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert Start und Initialisierung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/` | update | Leseoperationen, `Page`, `BindingView`, `ResourceView` mit `undeclaredContent`, `OrderSummary` mit `code`, `reasonCode`, `attempts`, `readRetries`, `waitingSince`, `outcomeUnknown` und `results`, `READ` in `AuthorityOperation` |
| `blf/ports/blf-api/`, `blf/core/blf-engine/` | update | `InitializationReport.bindingFindings`, Übernahme aus `checkBindings` |
| `blf/core/blf-provisioning/` | update | Lesesichten, Befund der Umsetzung, `RETRYABLE` ohne Versuch, Audit und `WARN`; `approveBinding` setzt `approvedVersion` in seiner Transaktion; `binding` liest geltende Fassung, vorgelegte und `approvedVersion` in einer Abfrage |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Spalte für `approvedVersion` in `blf_prov_binding`; Angabe `undeclared` des letzten eindeutigen Lesens an der Ressource (`SPEC-679` Nr. 3) |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | Lesesichten und Bericht. `inSync` ist falsch, solange die Ressource offen ist. Bei `RETAIN` und nach `KEEP` kann es wahr sein, obwohl kein Bedarf sie verlangt; das zeigt `orphaned` (`SPEC-675` Nr. 5 f)). Nach dem Aufgeben eines Entzugs bleibt es falsch, bis ein Lesen den Sollzustand zeigt. `unguardedClasses` und seine Folge. Dass der Zugang beendet ist, sagt nicht schon ein Entzug in `VERIFIED`; dazu gehören `inSync` und `undeclaredContent = NONE`, auch dann ohne Aussage über ein geändertes Anmeldegeheimnis und die Ausnahmen des Connectors. Ausgang eines `approveBinding` ohne Antwort an `approvedVersion` erkennen, mit der Grenze nach einem Restore |
| Betreiberanleitung der Release-Dokumentation | update | Zielbindung ohne Connector: Bericht, Audit und Log auswerten, dauerhaftes Anhalten mit `blockBinding` und Rückkehr mit `BINDING_REOPEN` ([ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Vertragsfälle `PRV-CT-69` bis `PRV-CT-73` und `PRV-CT-159` ohne Ablösung und Stilllegung, Teilfälle der Lesesichten aus `PRV-CT-98`, `PRV-CT-100`, `PRV-CT-102`, `PRV-CT-115`, `PRV-CT-116`, `PRV-CT-121`, `PRV-CT-141`, `PRV-CT-156` und `PRV-CT-158`, Bericht-Teilfälle zu `PRV-CT-27`, `PRV-CT-28`, `PRV-CT-32` und `PRV-CT-112`; Teilfälle der Lesesicht aus `PRV-CT-164` bis `PRV-CT-166`; Lesesicht und Bericht aus `PRV-CT-167`; Lesesicht aus `PRV-CT-174` und `PRV-CT-175` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector; Haltepunkt im Lesen von `blf_prov_binding` (Zelle „Gleichzeitige Freigabe“) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für `PRV-CT-70` bis `PRV-CT-72` und die Bericht-Teilfälle für `iam`, darunter die aus `PRV-CT-136` und `PRV-CT-139` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, I der
IAM-Anschluss, V eine Vertrags- oder Signaturprüfung.

**Bau-Zellen zu Lesesichten und Bericht** (`SPEC-675` Nr. 5 f), `SPEC-674` Nr. 3 und Nr. 4 c), `SPEC-428` Nr. 1 und Nr.
3 e), `SPEC-288`; festgelegt in [slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md)). Träger
B ist die Bibliothek, I der IAM-Anschluss:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Sperrgründe vollständig | B, `PRV-CT-69` | `findings` nennt beide Sperrgründe in Rangfolge | allein `blockedCode` |
| Mandant des Kontexts | B, `PRV-CT-69` | Eine Bindung eines anderen Mandanten ergibt kein Ergebnis und steht in keiner Seite | Filter fehlt |
| Fachdomäne | B, `PRV-CT-69` | Eine Bindung einer anderen Fachdomäne ergibt mit `READ` kein Ergebnis | `domainId` nicht gegen die Bindung geprüft |
| Offene Aufträge | B, `PRV-CT-70` | `openOrders` nennt jeden Auftrag außer in `VERIFIED` und `DISCARDED` | `HELD` oder `QUARANTINED` fehlt |
| Ursache offener Aufträge | B, `PRV-CT-70` | `openOrders` nennt je Auftrag `code`, `reasonCode`, `attempts`, `readRetries`, `waitingSince`, `outcomeUnknown` und `results` wie gespeichert, geprüft an fünf Aufträgen in `RETRYABLE`. Den Stand von `results` schreibt der Test über den `OrderStore`; nach welchen Regeln die Bibliothek ihn schreibt, belegt [slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md). Mit `CONNECTOR_RETRYABLE`: (1) belegtes Ziel ohne früheren Fehlversuch, (2) belegtes Ziel nach einem Fehlversuch, (3) Fehlversuch vor und (4) nach dem ersten `PROCEED`. (5) Mit `CONNECTOR_CONFIGURATION_INVALID` und `CONNECTOR_NOT_ADMITTED`; diesen Stand schreibt der Test bis slice-689 über den `OrderStore`. Allein (1) und (2) tragen `waitingSince`. Bei (1) und (5) sind beide Zähler 0, bei (2) zählt der frühere Fehlversuch weiter, bei (3) ist `readRetries` über 0 und `attempts` 0, bei (4) umgekehrt | `reasonCode` bleibt leer; `waitingSince` bleibt leer; `waitingSince` aus „beide Zähler 0“ abgeleitet; `attempts` und `readRetries` vertauscht; `attempts` nennt die Summe; `outcomeUnknown` ist immer falsch; `results` bleibt leer |
| Nicht belegt gespeichert | B, Zusatz nach `SPEC-675` Nr. 5 f) und `SPEC-677` Nr. 4 | `openOrders` nennt einen Auftrag in `RETRYABLE` mit `reasonCode` `NOT_PERSISTED` und `waitingSince`; die Dokumentation liest es als „wirkt, nicht belegt gespeichert“ | Grund fehlt in der Sicht; als gescheitertes Schreiben beschrieben |
| Zähler nach der Wiederaufnahme | B, Zusatz nach `SPEC-675` Nr. 5 f) | Auftrag nach erschöpften lesenden Wiederholungen und, eigener Lauf, nach erschöpften Versuchen in `QUARANTINED`: Der erschöpfte Zähler steht in der Sicht. Nach `RESUME` sind beide 0, nach einem weiteren Fehlversuch zählt allein dieser | Zähler laufen über `RESUME` hinweg weiter; allein einer wird zurückgesetzt |
| Angaben vor dem nächsten Ausgang | B, Zusatz nach `SPEC-675` Nr. 5 f) | Während der erneuten Übernahme eines Auftrags in `RETRYABLE` nach belegtem Ziel (`IN_PROGRESS`, Haltepunkt) und nach `RESUME` (`RECONCILING`) stehen `code`, `reasonCode` und `waitingSince` des letzten Ausgangs. Ein neuer Auftrag in `PENDING` ohne früheren Ausgang: alle drei leer | Die Übernahme leert die Angaben; `RESUME` leert sie; ein neuer Auftrag trägt die des überholten |
| Zurückgehaltenes und Verwaistes sichtbar | B, `PRV-CT-70` | `removalWithheld` ist wahr; `openOnly` nennt die zurückgehaltene Entfernung und die verwaiste Ressource mit ausstehender Behandlung. Für eine öffnende Entfernung, die eine Schutzmaßnahme verlangt: slice-658 (O-3) | `openOnly` lässt sie weg; `removalWithheld` stets falsch |
| Autorisierung | B und I, `PRV-CT-70` | Ohne `READ` und für `iam` ist jede Leseoperation `ACCESS_DENIED` | `READ` nicht gefragt, je Operation |
| Keine Existenzaussage | B, `PRV-CT-70` | Ohne `READ` dieselbe Antwort für vorhandene und unbekannte Kennung und bei `limit` 0 | Suche der Kennung vor `READ`; Prüfung von `limit` vor `READ` |
| Bericht für `iam` | I, `PRV-CT-71` | `bindingFindings` nennt die Überschneidung von `iam` mit jeder überschneidenden Bindung in `overlaps` und den Versionsbefund von `iam` mit leerem `overlaps` | `iam` ausgelassen; `overlaps` leer |
| Fortbestehende Sperre | B, `PRV-CT-71` | Die zweite Initialisierung nennt die weiter gesperrte Bindung erneut, ohne neues Audit-Ereignis | allein neue Sperren gemeldet |
| Reihenfolge | B, `PRV-CT-71` | `AUDIT_RESTORE` steht vor dem Ereignis der Sperre | Prüfung vor dem Restore |
| Seiten | B, `PRV-CT-69` | Jede eigene Bindung steht über alle Seiten genau einmal | Die letzte Kennung einer Seite steht auch auf der nächsten; eine Kennung an der Seitengrenze fehlt |
| Gelesener Stand | B, `PRV-CT-69`, `PRV-CT-70` | Neuvorlage und `decide` gelingen mit der gelesenen `version` | `OrderSummary.version` nennt `desiredVersion` |
| Nichts offengelegt | B, `PRV-CT-70` | Kein Zugriff auf Ziel oder Zugangsdaten, kein Feldwert in der Sicht | Sicht liest das Ziel; Sicht nennt einen Sollwert |
| `conflict` und `openOnly` | B, `PRV-CT-70` | `conflict` ist auch unter der Erweiterungssperre wahr; `openOnly` lässt die ohne Offenes und die mit `RETAIN` weg | allein die Konfliktsperre zählt; `openOnly` ohne Wirkung |
| Grenze der Seite | B, `PRV-CT-70` | Mit `READ` sind `limit` 0 und 1001 `SCHEMA_VALIDATION_FAILED` | `limit` still gekürzt |
| Abgewiesenes Lesen im Audit | B, `PRV-CT-70` | Je Abweisung genau ein Ereignis, bei `bindings` ohne `bindingId`, bei unbekannter `resourceId` auch ohne `domainId` | Ereignis fehlt bei `bindings`; Ereignis fehlt bei unbekannter `resourceId` |
| Unauffällige Bindung | B, `PRV-CT-71` | `bindingFindings` nennt sie nicht | jede Bindung gemeldet |
| Bericht zu Bestandsfällen | B und I, `PRV-CT-27`, `PRV-CT-28`, `PRV-CT-32`, `PRV-CT-112` | `bindingFindings` nennt die Überschneidung aus `PRV-CT-27`, je mit der anderen in `overlaps`, die aus `PRV-CT-112` mit der Bindung der anderen Fachdomäne in `overlaps`, die Versionssperre aus `PRV-CT-28` und den Versionsbefund aus `PRV-CT-32`, beide mit leerem `overlaps`; Sperre, Audit und Bindungszustand dieser Fälle tragen slice-541 (`PRV-CT-28`) und slice-660 (`PRV-CT-27`, `PRV-CT-32`, `PRV-CT-112`) | Bericht weicht vom Stand der Bindung ab; `overlaps` nennt allein Bindungen von `iam` |

**Bau-Zellen zum fehlenden Connector** (`SPEC-675` Nr. 3 b), `SPEC-677` Nr. 2 a), `SPEC-678` Nr. 1, `SPEC-428` Nr. 3 a),
`SPEC-679` Nr. 2; [ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md)):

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

**Bau-Zellen zu Abweichung und gewollter Änderung** (`SPEC-677` Nr. 4 und Nr. 7, `SPEC-675` Nr. 5 f);
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| `inSync` | B, `PRV-CT-98` | Falsch bei gemeldeter Abweichung trotz `VERIFIED`; nach `RESTORE` und Lesen wahr | `inSync` folgt dem Auftragszustand |
| `openOnly` | B, Zusatz zu `PRV-CT-98` nach `SPEC-675` Nr. 5 f) | Nennt auch eine Ressource, bei der allein `inSync` falsch ist | Filter ohne `inSync` |
| `inSync` und Offenes | B, `PRV-CT-70`; `KEEP` als Zusatz nach `SPEC-675` Nr. 5 f) | Nach einem Lesen ohne Abweichung allein bei der Ressource ohne Offenes und der verwaisten mit `RETAIN` oder nach `KEEP` wahr, dort neben `orphaned`; falsch bei Schreibsperre, Konflikt, Erweiterungssperre, `removalWithheld`, offenem Auftrag und verwaist mit `REMOVE` ohne Freigabe | `inSync` folgt allein dem letzten Lesen |
| Fremder Teil | B, `PRV-CT-141`; Bestandslauf als Zusatz nach `SPEC-677` Nr. 4 | Nach einem gelesenen fremden Teil ist `inSync` falsch, nach dem Entzug auch bei `VERIFIED`, ebenso, wenn erst ein Bestandslauf ihn zeigt | `inSync` bleibt wahr; allein das Lesen nach einem Schreibaufruf zählt |
| Lebende Schutzmaßnahme | B, `PRV-CT-102` | Entzug `VERIFIED`, sonst keine Abweichung: `inSync` ist wahr | Inhalt bleibt nach `VERIFIED` zu entfernen |
| Bedarf mit `DISABLED` | B, `PRV-CT-156` | Die Ressource fehlt: `inSync` wahr, auch wenn der Bedarf Felder und Mitglieder nennt. Ohne Beleg: `removalWithheld` | Fehlen gilt als Abweichung; `removalWithheld` stets falsch |
| Allein eine Schutzmaßnahme lebt | B, `PRV-CT-156` | m mit `absentMembers`, e entfallen: `orphaned`, auch wenn m erst danach erfasst wurde; ohne Beleg nicht. m mit `ABSENT` ohne Freigabe: `inSync` falsch | Lebende Schutzmaßnahme zählt als letzter Bedarf; `orphaned` ohne Beleg; `inSync` wahr bei gesperrter Maßnahme |
| Aufgegebener Entzug | B, `PRV-CT-158`, `PRV-CT-156` | Nach `DISCARD` ist `inSync` falsch, und `openOnly` nennt die Ressource, ebenso bei gelöschtem Quellobjekt neben einer lebenden Schutzmaßnahme; zeigt eine Bestandsaufnahme den Sollzustand ohne Abweichung: `inSync` wahr | `inSync` wird mit `DISCARD` wahr; das Kennzeichen endet allein mit einem neuen Bedarf |
| Ersetztes Objekt | B, `PRV-CT-164`, `PRV-CT-165` | Klasse, deren Kennung das Ziel vergibt: Nach dem Lesen des ersetzten Kontos ist `identityChanged` wahr, nach `releaseOwnership` falsch; bei neuem Objekt nach eigenem `DELETE` falsch. Die Kennung steht nicht in der Sicht | `identityChanged` bleibt nach dem Aufgeben wahr; Ersatz nach eigenem `DELETE` gemeldet; Sicht nennt die Kennung |
| Umbenanntes Objekt | B, `PRV-CT-165` | Klasse wie zuvor: `previousFoundElsewhere` ist wahr, sobald der Bestandslauf das bisherige Konto unter anderem Namen zeigt, und bleibt es nach einem nicht lesbaren Lauf; falsch nach Löschen und Lauf in `COMPLETE` und nach der Übernahme als eigene Ressource | Trotz Umbenennungsbefund falsch; bleibt nach dessen Ende wahr |
| Beleg aufgegeben | B, `PRV-CT-166` | Klasse wie zuvor, nach `releaseOwnership`: `removalRelease` leer, `inSync` falsch bis zum Ende des Vermerks | `inSync` wahr; beendete Löschfreigabe genannt |
| Nicht deklarierter Inhalt | B, `PRV-CT-211`, `PRESENT`, `UNDETERMINED`, `NONE`, Entzug | Je eine Klasse mit und ohne `fullyManaged`, Soll bestätigt: Die Sicht zeigt die gemeldete Angabe, auch nach einem Neustart. `inSync` mit `fullyManaged` allein bei `NONE` wahr, ohne sie bei allen drei; neben einem Entzug in `VERIFIED` mit `PRESENT` falsch. Vor dem ersten eindeutigen Lesen `UNDETERMINED` (Zusatz nach `SPEC-675` Nr. 5 f)) | `PRESENT` bei `fullyManaged` lässt `inSync` wahr; `UNDETERMINED` zählt wie `NONE`; Angabe nicht gespeichert |
| Teilweise übernommen | B, `PRV-CT-211`, Teilweise übernommen; `partField` als Zusatz nach `SPEC-675` Nr. 1 | Klasse mit `fullyManaged`, `managedFields` ohne ein Feld der Klasse, `NONE` gemeldet: `UNDETERMINED`, `inSync` falsch; nach erneuter Übernahme mit allen Feldern `NONE` und wahr. Fehlt allein ein `partField` mit `written = false`: `NONE` | `managedFields` bleibt unbeachtet; beobachtetes `partField` zählt mit |
| Ohne Nachweis zu `undeclared` | B, `PRV-CT-211`, Ohne Nachweis | Connector ohne `PTC-CT-31` meldet `NONE`: Die Sicht zeigt `UNDETERMINED`, mit `fullyManaged` ist `inSync` falsch. Freigabe und Operationen: slice-684 (NN-19) | Angabe gilt ohne Nachweis |
| Übernahme und Löschfreigabe | B, `PRV-CT-174`, `PRV-CT-175` | Nach der Aufnahme von `adopt` ist `removalRelease` leer, auch nach einer gescheiterten Übernahme; nach einem abgewiesenen `adopt` steht sie unverändert | Sicht nennt eine beendete Freigabe; sie ist nach einer Abweisung leer |
| Keine Namen | B, `PRV-CT-100` | Namen von Mitgliedern und Feldwerte stehen in keiner Lesesicht | Sicht nennt abweichende Mitglieder |

**Bau-Zellen zu vorgelegter Fassung und fehlendem Nachweis** (`SPEC-675` Nr. 5 f), `SPEC-428` Nr. 1;
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Vorgelegte Fassung | B, `PRV-CT-109` | `proposed` zeigt die Vorlage mit eigener `version`, die geltende bleibt daneben; ohne Vorlage leer | Sicht zeigt die vorgelegte als geltende |
| Offene Klassen | B, Zusatz nach `SPEC-675` Nr. 3 zu `PRV-CT-141` | `binding` und `proposed` nennen je ihre eigene `unguardedClasses`: Die geltende nennt die Klasse, die nach hinzugekommenem Nachweis vorgelegte nicht | `proposed` zeigt die Liste der geltenden Fassung; Liste fehlt in der Sicht |
| Nicht nachgewiesene Operationen | B, `PRV-CT-167` | Die zweite Person liest die Liste unter `proposed`; die geltende Fassung zeigt daneben ihre eigene. Allein genannte Operationen ohne Nachweis: kein Befund | `proposed` zeigt die Liste der geltenden; genannte Operation steht dauernd in `findings` |
| Entfallener Nachweis einer Operation | B, `PRV-CT-167` | Nach der Freigabe entfallen: `ACTIVE`, Liste unverändert, `findings` und nach erneuter Initialisierung `bindingFindings` nennen `CAPABILITY_MISSING` | Befund fehlt in `findings`; er fehlt im Bericht |
| Fehlender Nachweis der Konfiguration | B, `PRV-CT-105` | `findings` und Bericht der Instanz ohne Nachweis nennen `CAPABILITY_MISSING`, ebenso nach Restore auf einen früheren Wert | `findings` übergeht den Nachweis |
| Fehlende Angabe `lateEffectBound` | I, `PRV-CT-132` | Der Bericht nennt die Bindung von `iam` mit `ACTIVE` und `CAPABILITY_MISSING` | Bericht nennt allein gesperrte Bindungen |
| Fehlender Nachweis der vorherigen Fassung | I, `PRV-CT-113` | Der Bericht nennt den Befund | Befund fehlt |

**Bau-Zellen zur wirksamen Freigabe** (`SPEC-675` Nr. 5 a) und f), `SPEC-679` Nr. 3;
[ADR-0192](../../adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md)). Der Test verwirft die
Antwort von `approveBinding` und prüft allein über `binding`. v und w sind Stände von Vorlagen. Die übrigen Teilfälle
von `PRV-CT-159` trägt [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Erste Freigabe | B, `PRV-CT-159` | Vorgelegt: `approvedVersion` leer. Freigegeben: v, nicht die `version` danach | `approvedVersion` wird schon beim Vorlegen gesetzt; es nennt die `version` nach der Freigabe |
| Sperre danach | B, `PRV-CT-159` | Je eigener Lauf `blockBinding` und Versionssperre bei der Initialisierung: weiter v, `proposedBy` und `approvedBy` unverändert | `blockBinding` leert `approvedVersion`; `blockBinding` leert `approvedBy`; Versionssperre leert `approvedBy` |
| Erneute Vorlage nach der Sperre | B, `PRV-CT-159` | `approvedBy` leer, `approvedVersion` v; nach deren Freigabe ihr Stand | Erneute Vorlage leert `approvedVersion` |
| Neue Fassung wirksam freigegeben | B, `PRV-CT-159` | w neben `ACTIVE`, vorgelegt und freigegeben von denselben Personen wie v, danach `blockBinding`: w | Freigabe einer neuen Fassung lässt den früheren Wert stehen |
| Neue Fassung nicht freigegeben | B, `PRV-CT-159` | w vorgelegt von einer dritten Person, danach `blockBinding`: v, `proposed` leer, `proposedBy` und `approvedBy` die der Freigabe von v; eine nachgeholte Freigabe von w ist `OBJECT_VERSION_CONFLICT`. Eigener Lauf: dasselbe unter dem Kennzeichen nach einem Restore mit einer Fassung gleichen Inhalts | Entfallen der vorgelegten Fassung leert die Freigabepersonen der geltenden; es ersetzt sie durch die der entfallenen |
| Abgewiesene Freigabe | B, `PRV-CT-159` | Je eigener Lauf `FOUR_EYES_VIOLATION` und `CAPABILITY_MISSING`: v, `proposed` mit Stand w. Vorlage mit dem Inhalt der geltenden: v, `proposed` leer, Personen unverändert | Abgewiesene Freigabe setzt `approvedVersion` |
| Gleichzeitige Freigabe | B, `PRV-CT-159`; Haltepunkt: Der Test hält das Lesen von `binding` an der Datenhaltung an, einmal vor und einmal nach der ersten Abfrage auf `blf_prov_binding`, schreibt die Freigabe von w fest und gibt es dann frei | Halt davor: w mit leerem `proposed`. Halt danach: v mit `proposed` w. Der Lauf ist nur gültig, wenn der Haltepunkt erreicht und die Freigabe vor dem Weiterlesen festgeschrieben ist | `proposed` und `approvedVersion` werden in zwei Lesungen bestimmt: Beim Halt danach entsteht ein Paar aus zwei Ständen |
| Restore | B, `PRV-CT-159` | Restore auf den Stand vor der Freigabe von w: v | `approvedVersion` übersteht den Restore außerhalb der Datenhaltung |
| `iam` | I, Zusatz nach `SPEC-675` Nr. 5 f) | `approvedVersion` ist leer, auch nach einer Übergabe des Betreibers | Übergabe setzt den Wert |

**Bau-Zellen zur Überschneidung über Mandanten** (`SPEC-675` Nr. 5 f), `SPEC-428` Nr. 1, `SPEC-674` Nr. 4 b);
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Vermerk vor dem Festschreiben | I, `PRV-CT-136`; die `ProvisioningAuthority` des Tests erlaubt `READ` für `iam` (§6) | Nach der Übergabe in B und vor jeder Transaktion von A zeigen `state`, `blockedCode` und `findings` der Bindung von A `BLOCKED` und `BINDING_OVERLAP`; in Bestand und Auditkette von A ist keine Zeile neu | Lesesicht liest `contested` nicht; das Lesen schreibt die Sperre fest |
| Bericht über zwei Mandanten | I, `PRV-CT-136` | `bindingFindings` nennt je die andere in `overlaps`, auch bei der ersten Initialisierung mit beiden Zielen, in der A vor B übertragen wird | Befunde entstehen je Mandant vor der Übertragung der übrigen |
| Nicht genannte Bindung nach Restore | I, `PRV-CT-139` | Der Bericht der nächsten Initialisierung nennt sie mit `BLOCKED` und `BINDING_NOT_ACTIVE` | Bericht übergeht eine Bindung, die der Stand des Betreibers nicht nennt |

**Bau-Zellen zu Löschfreigabe und Löschumfang in der Sicht** (`SPEC-675` Nr. 5 f), `SPEC-679` Nr. 4 f);
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Geltende Freigabe | B, `PRV-CT-115` | `removalRelease` nennt die Freigabe auch ohne Beleg und ohne Auftrag; nach `VERIFIED` ist sie leer | Sicht nennt eine beendete Freigabe |
| Verengte Freigabe | B, `PRV-CT-116` | Freigabe `{d1, m}`, danach d2: Die Sicht nennt allein m und `RETAIN` | Sicht zeigt die auf m verengte Freigabe als volle |
| Ausstehend nach dem Löschen | B, `PRV-CT-121` | Solange etwas aussteht, nennt die Sicht die Ressource mit `orphaned` und ohne Bedarf außer lebenden Schutzmaßnahmen; ohne Beleg nicht als `orphaned` | `orphaned` auch ohne Beleg; Ressource fehlt in der Sicht, bevor nichts mehr aussteht |
| Entfallene Ressource | B, Zusatz nach `SPEC-675` Nr. 5 f) | `resource` ist leer; mit einem erhaltenen Auftrag wird `READ` für dessen Fachdomäne gefragt, ohne ihn ist die Antwort die einer unbekannten | `READ` nicht gefragt; eigene Antwort für Entfallenes |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Leserecht | mit `READ` · ohne · `iam` |
| Kennung | eigene · eigener Mandant, andere Fachdomäne · anderer Mandant · unbekannt |
| Umsetzung des Connectors | freigegebene · fehlt, je außer `iam` und für `iam` |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`, je mit keinem, einem und zwei Sperrgründen |
| Wirksame Freigabe | keine · Stand der geltenden Fassung; daneben nichts vorgelegt · erneut vorgelegt · neue Fassung vorgelegt, abgewiesen, entfallen, freigegeben, gleichzeitig freigegeben |
| Sperre durch einen anderen Mandanten | keine · vermerkt · festgeschrieben |
| Fassung und Nachweis | ohne · mit vorgelegter Fassung; Nachweis vorhanden · fehlt, je für Konfiguration, `lateEffectBound` und vorherige Fassung |
| Initialisierung | erste · erneute; mit Restore-Angabe · ohne |
| Sollzustand der Ressource | vollständig gelesen · Abweichung gemeldet · zurückgeführt · lebende Schutzmaßnahme · fremder Teil gelesen · Entzug aufgegeben; Entfernung zurückgehalten · verwaist |
| Nicht deklarierter Inhalt | `NONE` · `PRESENT` · `UNDETERMINED` · noch nicht gelesen; mit · ohne `fullyManaged`; Nachweis bestanden · fehlt; ganz · teilweise übernommen |
| Löschfreigabe in der Sicht | keine · geltend · verengt · `KEEP` · beendet |
| Quellobjekt | besteht · gelöscht, etwas steht aus, mit · ohne Beleg · Ressource entfallen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-679](slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md) (`contested`) liegt in
`done/`; [slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md) (Festlegung) liegt dort schon.
Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder `open-iam-provisioning`, und der Operator hat den Bau
freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-810](slice-810-zeiten-eines-auftrags-in-der-lesesicht.md) beginnt;
kein Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bau verlangt eine Änderung, die jeder gebaute Connector
  umsetzen muss; dann trägt ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- `bindingResources` liest je Seite bis zu 1000 Ressourcen und deren Aufträge über `byResource`. Der Aufwand ist nicht
  gemessen (Herkunft: [slice-654](../done/slice-654-zielbindungen-und-ihren-bestand-lesbar-machen.md) §6). —
  **Ausgang:** bei der Closure.
- [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) verlangt `ResourceView.inSync`. —
  **Ausgang:** entfallen: Sie ist seit 2026-12-23 angenommen, die Zellen stehen in §3.
- `contested` steht allein an Bindungen von `iam` (`SPEC-674` Nr. 4 b)), und `READ` ist für `iam` immer
  `ACCESS_DENIED` (Nr. 4 c)). Die Lesesicht aus `PRV-CT-136` belegt eine
  `ProvisioningAuthority` des Tests. — **Ausgang:** entfallen: Die Spezifikation legt seit 2026-12-23 fest, dass der
  Betreiber die Sperre aus Logeintrag und Bericht erfährt (`SPEC-675` Nr. 5 f)).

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
