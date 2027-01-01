# Slice slice-803: Verlangte Verträge je Fachdomäne prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a) und e) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0234](../../adr/0234-verlangte-vertraege-je-fachdomaene-pruefen.md) ·
[ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1 und Nr. 3 a) · `SPEC-674` Nr. 3 h) · `SPEC-677` Nr. 2 a) und c) · `SPEC-120`
· `SPEC-681` · `SPEC-682` (`PRV-CT-224`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Fehlt einer Fachdomäne ein Vertrag, den ihr Modul verlangt, scheitert der Start und nennt Vertrag und
Fachdomäne, auch wenn eine andere Fachdomäne derselben Installation den Vertrag bindet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Pflicht eines Vertrags, den kein Modul verlangt — ein solcher darf fehlen (`SPEC-674` Nr. 3 h)).
- Nicht `TargetConnector` — er ist je Bindung und nicht je Fachdomäne gebunden.
- Nicht `iam` — seine Module nennen keine `domainId` und keinen solchen Vertrag (`SPEC-428` Nr. 1).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfung je Fachdomäne:** `InitializationParticipant.domainId()` und die Bindung je Fachdomäne; der Fehler nennt
      beides (P-1 bis P-5, P-9, P-10).
- [ ] **Ohne `ReleaseCheck`:** Der Auftrag wartet, statt zu schreiben oder verworfen zu werden (P-6 bis P-8).
- [ ] **Anleitung:** Komposition: Vertrag nennen, Fachdomäne nennen, Fehler lesen.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf
      dem
      Stand für `main`; §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [ ] Der Slice ändert Start und Verdrahtung: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem
      Review.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Lifecycle.kt`, `InitializationPortBindings.kt` ebenda, `tools/repo/ports/signaturstand.txt` | update | `domainId()`, Bindung mit Fachdomäne, Bedeutung von `parameter` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ParticipantPorts.kt` | update | Vergleich nach Name und Fachdomäne; zweite Umsetzung als `PORT_NOT_CONFIGURED` statt als Programmfehler |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/LifecycleParticipationFixture.kt`, `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryLifecycleParticipation.kt` | update | vorhandene Verträge tragen eine Fachdomäne |
| `blf/core/blf-provisioning/` <!-- d-check:ignore (geplante Datei) --> | update | kein Schreibaufruf ohne `ReleaseCheck`, Code, Meldung, nächster Versuch; auch die Fehler zur zweiten Umsetzung nennen die `domainId` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> und sein Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector | update | `PRV-CT-224` |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ParticipantPortsTest.kt` | update | Bestand ohne `domainId` bleibt grün |
| `docs/user/komposition.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa zwölf Kotlin-Dateien (Schätzung), 10 Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P-1 | `PRV-CT-224`: je Vertrag ein Lauf, gebunden allein für Y, X verlangt ihn | `PORT_NOT_CONFIGURED`; `port` nennt den Vertrag, `parameter` X | Unit | Vergleich allein nach Namen; `parameter` leer |
| P-2 | Teilnehmer von X ohne `domainId`, alle Verträge für X gebunden | ebenso, `parameter` leer | Unit | ohne `domainId` genügt irgendeine Bindung; Teilnehmer wird übergangen |
| P-3 | Zeitpunkt des Fehlers in P-1 und P-2 | vor jedem Zugriff auf Datenhaltung und Ziel; `state` bleibt `CREATED` | Unit | Prüfung erst in `checkBindings` |
| P-4 | alle für X und Y gebunden | `READY` | Unit | Prüfung gegen die erste Fachdomäne |
| P-5 | zwei Umsetzungen für X, je Vertrag aus `SPEC-674` Nr. 3 h) | `PORT_NOT_CONFIGURED` mit Vertrag und X | Unit | zweite ersetzt die erste |
| P-6 | X nennt keinen Vertrag, `ReleaseCheck` allein für Y; je Entzug, Erweiterung und Schutzmaßnahme | `READY`; in X kein Schreibaufruf und kein Aufruf der Umsetzung von Y, `RETRYABLE` mit `PORT_NOT_CONFIGURED`, beide Zähler gleich, nächster Versuch nach der Höchstwartezeit; in Y alle `VERIFIED` | Unit | Fehlen gilt als `RELEASED`; `DISCARDED` mit `RELEASE_WITHDRAWN`; Umsetzung von Y gerufen |
| P-7 | wie P-6 über zwei Übernahmen | je Auftrag ein Audit-Ereignis, für die Schutzmaßnahme genau einmal `PROTECTIVE_MEASURE_BLOCKED` | Unit | keine Meldung; Meldung je Übernahme |
| P-8 | danach `ReleaseCheck` für X gebunden, neue Initialisierung | alle `VERIFIED` ohne Entscheidung | Unit | Auftrag in `QUARANTINED` |
| P-9 | die Teilnehmer von `iam` und die übrigen ohne `domainId` | starten wie bisher; ein fehlender installationsweiter Vertrag bleibt `PORT_NOT_CONFIGURED` ohne `parameter` | Unit | `domainId` für jeden Teilnehmer verlangt |
| P-10 | Vertrag, den eine andere Stelle verlangt, gebunden allein für Y, von keinem Teilnehmer genannt; je ein Lauf: X führt `restrictions` ohne `InitializationHoldCheck`; X hat einen `DeferredConnector` ohne `ConnectorAdmission` | `PORT_NOT_CONFIGURED`; `port` nennt den Vertrag, `parameter` X | Unit | `parameter` leer; Bindung von Y genügt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-428` Nr. 1: `domainId`; Bindung für genau diese Fachdomäne | P-1, P-2, P-4 |
| Nr. 1: ein Teilnehmer je Fachdomäne; `iam` ohne `domainId` | P-4; P-9 |
| Nr. 3 a), `SPEC-120`: `port` und `parameter`; Zeitpunkt | P-1, P-2; P-3 |
| `SPEC-674` Nr. 3 h): höchstens eine Umsetzung; allein die eigene | P-5; P-6 |
| Nr. 3 h): zulässig fehlender Vertrag; ohne `ReleaseCheck` | P-6; P-6 bis P-8 |
| Nr. 3 h): Vertrag, den eine andere Stelle verlangt, mit `domainId` im Fehler | P-10; zweite Umsetzung: P-5 |
| `SPEC-677` Nr. 2 a) und c), `SPEC-681` | P-6, P-7 |
| [ADR-0234](../../adr/0234-verlangte-vertraege-je-fachdomaene-pruefen.md), Fitness Function: Bindung einer anderen; ohne `domainId`; `parameter`; zweite Umsetzung; ohne `ReleaseCheck`; Meldung, je `make contract-test` | P-1; P-2; P-1; P-5; P-6; P-7 |
| DoD Prüfung je Fachdomäne / Ohne `ReleaseCheck` / Anleitung | P-1 bis P-5, P-9, P-10 / P-6 bis P-8 / Review der Anleitung gegen `SPEC-674` Nr. 3 h) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-689](slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md)
(`ConnectorAdmission`) liegt in `done/`, und mit ihm
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) (`InitializationHoldCheck`),
[slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (`DriftHandler`) und
[slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md). Kein Zweig eines Slice in `in-progress/` ändert
gegenüber `main` `blf-provisioning`, `Lifecycle.kt` oder `ParticipantPorts.kt`
(`git diff --name-only main...<zweig>`), und kein Plan dort nennt sie in §3. Der Nutzer hat den Bau noch nicht
freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md) beginnt.
`domainId()` gehört in den Signaturstand vor dem ersten Release; es gibt keines vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Warten ohne `ReleaseCheck` (P-6 bis P-8) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Ein Vertrag aus `SPEC-674` Nr. 3 h) wird nicht je Fachdomäne gebunden, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Vertrag, den kein Teilnehmer nennt, fehlt weiter unbemerkt, soweit ihn keine andere Stelle verlangt; die Anleitung
  sagt, welche der Teilnehmer nennen soll — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
die Provisionierungsbibliothek und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag`,
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
