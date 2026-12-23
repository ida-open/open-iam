# Slice slice-713: Zielobjekte aus Anwendungstypen bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) a) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)

**Berührte Spec-Stellen:** `SPEC-225` Nr. 3 und Nr. 7 b) bis d) · `SPEC-451` Nr. 4 · `SPEC-452` Nr. 2 a) und f), Nr. 4
(`SUBJ-E2E-001`) · `SPEC-125` e) · `SPEC-408` Nr. 5 · `SPEC-348` Nr. 3 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Quellobjekt, das keine Identität ist, bekommt sein Zielobjekt: Anlage und Änderung werden im Ziel
verifiziert, sein Löschen beendet die Verwaltung, ohne das Ziel anzufassen. Ohne Identitätsverwaltung gilt das für
jedes Quellobjekt.

**Befund:** `identity` ist an drei Stellen fest verdrahtet: `DesiredStateRecorder`,
`ProvisioningMutationParticipant.applied` und `ProvisioningOrder.SUBJECT_TYPE_ID`. Die Spezifikation reicht für den
Bau; das hat der Architect am 2026-12-23 bestätigt.

**Reihenfolge:** nach [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), der
`DesiredStateRecorder.kt` und `ProvisioningOrder.kt` umbaut; nach
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md), der Vorlegen und Freigeben einer
Abbildung baut, ohne die Prüfung von `ENTITLED` für diese Subjekte zu nennen; vor
[slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md), dessen Zelle G-8 ein
Quellobjekt ohne Lebenszyklus voraussetzt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Deaktivieren oder Löschen eines solchen Zielobjekts — `SPEC-225` Nr. 7 d) schließt es aus.
- Zuordnungen für Subjekte ohne Lebenszyklus — Rollen werden allein Identitäten zugewiesen (`SPEC-225` Nr. 7 b)).
- Die Regel „keine Identität auf eine Gruppenklasse“ (`SPEC-452` Nr. 2 h)) — sie betrifft Identitäten und gehört zu
  [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md).
- Kein Umbau der Bibliothek `blf-provisioning` — die Ableitung des Sollzustands liegt bei der Fachdomäne
  ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Sollzustand:** Anlegen und Ändern eines Quellobjekts jedes abgebildeten Typs erzeugt je Ziel einen Auftrag,
      Löschen verwirft die offenen (Q1 bis Q9).
- [ ] **Konfiguration:** Vorlegen und Freigeben weisen `ENTITLED` für jedes Subjekt ohne Lebenszyklus ab (F1 bis F3).
- [ ] **Szenario:** `SUBJ-E2E-001` läuft gegen Keycloak, auch ohne Identitätsverwaltung (X1 bis X4).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Die Anwenderdokumentation nennt, dass ein solches Zielobjekt nach dem Löschen des Quellobjekts im Ziel bleibt.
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/DesiredStateRecorder.kt`, `ProvisioningMutationParticipant.kt`, `ProvisioningOrder.kt`, `OrderWriter.kt` | update | Typ des Subjekts aus der Abbildung statt fest `identity`; Stand der Dateien nach [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) |
| Umsetzung von `TargetMappingPort` aus [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) | update | Prüfung von `ENTITLED` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Provisionierung ohne Identitätsverwaltung einbindbar |
| `iam/application/open-iam-provisioning/src/test/`, `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | Fälle je Teststufe |
| `docs/user/ziele-und-quellen.md`, `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Grenze aus `SPEC-225` Nr. 7 d); Matrix und Beschreibung |

**Größe:** etwa 6 Kotlin-Dateien im Hauptcode, keine Tabelle.

**Zustandsraum:** Typ (`identity`, Anwendungstyp, nicht abgebildet) × Identitätsverwaltung (eingebunden, nicht) ×
Vorgang (Anlage, Änderung mit und ohne Wirkung auf die Abbildung, Löschen) × Auftrag (keiner, offen, mit unbekanntem
Ausgang) × Kontoregel (`ALL`, `ENTITLED`, mit `conditionAttributeId`).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q1 | Anlage eines Anwendungsobjekts, ein und zwei Ziele | je Ziel ein Auftrag `ACTIVE` mit den Attributen der Abbildung, ohne Zuordnungen; `subjectTypeId` nennt den Typ | Unit | Typ fest `identity` |
| Q2 | Änderung eines abgebildeten und eines nicht abgebildeten Attributs | ein Auftrag mit höherer `desiredVersion`; keiner | Unit | jede Änderung erzeugt einen Auftrag |
| Q3 | Typ ohne `ObjectMapping` | kein Auftrag | Unit | erste Abbildung gilt für jeden Typ |
| Q4 | Löschen ohne offenen Auftrag | kein Auftrag; Paar und Eigentumsnachweis entfallen | Unit | Auftrag `DISABLED` oder `DELETED` |
| Q5 | Löschen mit offenem Auftrag | verworfen und auditiert, kein neuer; Paar entfällt | Unit | offener Auftrag läuft weiter |
| Q6 | Löschen, während ein Auftrag einen unbekannten Ausgang hat | verworfen; die Sperre der Ressource folgt weiter `SPEC-451`, kein neuer Zielaufruf für das Subjekt | Unit | Sperre fällt mit dem Paar |
| Q7 | `conditionAttributeId` wahr, falsch, unbestimmt | Konto verlangt; nicht verlangt; nach `SPEC-340` Nr. 7 d) | Unit | unbestimmt gilt als wahr |
| Q8 | ohne Identitätsverwaltung: Objekt des Typs `identity` | wie Q1, Q2 und Q4, ohne Blick auf einen Lebenszyklus | Unit | Lebenszyklus verlangt |
| Q9 | mit Identitätsverwaltung: Identität in jedem Zustand | wie vor diesem Slice, Zuordnungen und `DISABLED` eingeschlossen | Unit | Identität als Subjekt ohne Lebenszyklus behandelt |
| F1 | Abbildung eines Anwendungstyps mit `ENTITLED`, vorlegen und freigeben | je `CONNECTOR_CONFIGURATION_INVALID` mit Feldpfad; nichts geändert | Unit | Prüfung allein beim Vorlegen |
| F2 | ohne Identitätsverwaltung: `identity` mit `ENTITLED` | wie F1 | Unit | Ausnahme für `identity` immer |
| F3 | mit Identitätsverwaltung: `identity` mit `ENTITLED`; Anwendungstyp mit `ALL` | beide angenommen | Unit | `ENTITLED` immer abgewiesen |
| X1 | `SUBJ-E2E-001`: Anlage und Änderung | je im Ziel gelesen und `VERIFIED` | E2E, `make keycloak-e2e-embedded` | Recorder am Objektport nicht eingebunden |
| X2 | `SUBJ-E2E-001`: Löschen, ohne und mit offenem Auftrag | kein Zielaufruf danach, Zielobjekt unverändert, Paar entfernt | E2E, `make keycloak-e2e-embedded` | Löschen erzeugt einen Auftrag |
| X3 | `SUBJ-E2E-001`: dieselbe Abbildung mit `ENTITLED` | `CONNECTOR_CONFIGURATION_INVALID` | E2E, `make keycloak-e2e-embedded` | Prüfung nicht eingebunden |
| X4 | X1 bis X3 in einer Komposition ohne Identitätsverwaltung | wie dort; nie ein Auftrag mit `DISABLED` oder `DELETED` | E2E, `make keycloak-e2e-embedded` | Start verlangt die Identitätsverwaltung |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-225` Nr. 7 b) Subjekt ohne Lebenszyklus, `ACTIVE`, ohne Zuordnungen | Q1, Q2, Q8 |
| Nr. 7 b) nie `DISABLED` oder `DELETED` | Q4, X4 |
| Nr. 7 c) Löschen | Q4, Q5, Q6, X2 |
| Nr. 7 d) Grenze | Ausnahme: Zusage, nichts zu tun; steht in `docs/user/ziele-und-quellen.md`, X2 belegt das unveränderte Zielobjekt |
| `SPEC-452` Nr. 2 a) höchstens eine Abbildung je Typ | Q3; die Prüfung selbst trägt [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) |
| Nr. 2 f) Kontobedarf, allein `ALL` | Q7; F1 bis F3 |
| Nr. 4 `SUBJ-E2E-001` | X1 bis X4 |
| `SPEC-451` Nr. 4 Paar ohne `account` | Q1, Q4 |
| [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) IAM bleibt unverändert | Q9 |
| DoD Sollzustand / Konfiguration / Szenario | Q1 bis Q9 / F1 bis F3 / X1 bis X4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet,
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegt in `done/`, und
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) liegt in `done/` (bei einem Schnitt
der Teil mit der Zielkonfiguration). Kein Slice in `in-progress/` ändert den Auftragsfluss von `open-iam-provisioning`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-577](slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md) beginnt, und vor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das den Fall verteilt wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): X4 mit dem Start ohne Identitätsverwaltung geht in einen eigenen Slice mit
  derselben Bindung zu [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- `in-progress` → `open` (blockiert): Q6 widerspricht dem Umgang der Bibliothek mit unbekannten Ausgängen; der
  Architect entscheidet.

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

- Die Basiskomposition macht `DerivedEffectGuard` von den registrierten Typen abhängig; einen Start mit Provisionierung
  und ohne Identitätsverwaltung hat noch kein Fall gefahren. Der Planner liest den Start nach
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) gegen die Spezifikation — **Ausgang:** bei
  der Closure.
- Keycloak legt Benutzer an; ein Anwendungsobjekt als Benutzer ist fachlich ungewöhnlich, belegt aber den Weg. Gruppen
  als Zielobjekte tragen die Connectoren mit Gruppenklasse — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` (Festlegung und Szenario standen in der Spezifikation und in keinem
Plan).

Alle berührten Sub-Areas GF.
