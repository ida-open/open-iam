# Slice slice-054: Keycloak-Ziel: Vertrauensanker, Deaktivieren und Schreibbudget nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Scope);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-267` · `SPEC-137` · `SPEC-119` · `SPEC-127`

**Verantwortlich:** Claude Code auf open-iam-w3 (Zweig `slice-054`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Weg der Provisionierung zum Keycloak-Ziel hält drei Zusagen, die er auslässt, zuerst die dringende: Ein
abgewiesener Auftrag sendet allein seine Entzüge, ein verlangtes Deaktivieren eingeschlossen (`SPEC-137` Nr. 8, Nr. 11
a) und e); heute bleibt ein Konto aktiv, gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)).
Dazu führt das Framework den Trust-Manager, und die Zertifikatsprüfung ist außer dem Rückruf nicht einstellbar
(`SPEC-267` Nr. 7 a), Nr. 11 b) und e)); das Schreibbudget folgt den konfigurierbaren Zeitgrenzen (`SPEC-119` Nr. 3,
`SPEC-450` Nr. 6 g), `SPEC-127` Nr. 1).

Löst [CO-006](../../carveouts/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) auf. Befunde:
Nachschau von `slice-041` N-2 und N-3, Review von `slice-041` F-10;
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-10, bedingt R-10b.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Cipher-Suites, Gruppen und Signaturverfahren des Profils (`SPEC-267` Nr. 3 bis 6) und die Rückrufprüfung selbst —
  `wave-006-adapter`, die den Connector vollständig baut; hier allein, wer den Trust-Manager stellt.
- Mandantenbindung, Konten von Programmen und Weiterleitungen — `slice-048`.
- Konfiguration weiterer Defaults der Provisionierung über die zwei Zeitgrenzen hinaus — `wave-005-iam`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ist ein Teil vor dem Aufruf abgewiesen, ruft `OrderProcessor` `apply` allein mit den Entzügen: `state` nur
      `DISABLED` oder `DELETED`, ohne `container`, kein Aktivieren; ein verlangtes Deaktivieren ohne Rollenentzug wird
      gesendet (`SPEC-137` Nr. 11 a), e)); je Fall rot unter Mutation.
- [ ] Der Connector nimmt keinen `SSLContext` der Komposition, sondern Vertrauensanker; Kette und Servername prüft der
      Trust-Manager des Frameworks (`SPEC-267` Nr. 7, Nr. 11 e)); Fall mit einem Kontext, der alles annimmt, rot.
- [ ] `TARGET_CONNECT_TIMEOUT` und `TARGET_REQUEST_TIMEOUT` sind konfigurierbar (`SPEC-127` Nr. 1), und Schreibbudget
      und Connector lesen dieselben Werte; keine feste Kopie in `OrderStateMachine.kt` oder `KeycloakTarget.kt`. Die
      Lease wird während der Bearbeitung verlängert (`SPEC-119` Nr. 3); liegt `SPEC-531` auf `main`, folgt die
      Gruppengröße eines Laufs ihr statt der festen 50.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-connector-keycloak` (`KeycloakTarget`) | update | Vertrauensanker statt `SSLContext`; Zeitgrenzen aus der Konfiguration |
| `open-iam-provisioning` (`OrderProcessor`, `OrderStateMachine`) | update | Zielvorgabe allein der Entzüge; Schreibbudget aus der Konfiguration |
| Basiskomposition und Durchstich-Tests der Referenzanwendung | update | Vertrauensanker der Testinstanz statt eigenem `SSLContext` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md`
in `done/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): gilt nicht für den Entzug allein. Verlangt der Trust-Manager
  einen eigenen Baustein in `blf-security` oder eine Port-Deklaration, geht allein dieser Punkt in einen eigenen Slice
  (Kennung beim Koordinator); der Slice liefert den Entzug und das Schreibbudget trotzdem.
- `in-progress` → `open` (blockiert — Carveout?): `wave-002-ports` legt die Konfiguration der Zielverbindung anders
  fest, als dieser Slice sie braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine zugesagte Grenze bleibt als verstellbarer Default stehen (`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`)
  — **Ausgang:** bei Closure.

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
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-grenze-als-verstellbarer-default` als Risiko in §6;
sie ist der Anlass von N-2 und F-10.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
