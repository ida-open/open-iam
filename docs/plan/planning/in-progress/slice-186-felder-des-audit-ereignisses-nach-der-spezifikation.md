# Slice slice-186: Felder des Audit-Ereignisses nach der Spezifikation (`lifecycle`, `policyChange` u. a.)

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-300` · `SPEC-352` · `SPEC-222` · `SPEC-481` · `SPEC-299`

**Verantwortlich:** Codex (Zweig `slice-186`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `AuditEvent` und `AuditEventDraft` in `blf-api` führen die Felder, die `SPEC-123` nach `eventHash` benennt
und `slice-135` nicht gebaut hat (Lücke G-7 aus `slice-136`): `lifecycle`, `policyChange`, `tenantChange` und die
übrigen optionalen Gruppen der Spezifikation, soweit ihr Typ in der Spezifikation steht; und die Ereignisse der
Installation, die statt `tenantId` die `installationId` tragen (`SPEC-123` a), `SPEC-352`) — heute ist
`AuditEventDraft.tenantId` nicht nullbar, ein Ereignis der Installation ist nicht ausdrückbar.

`AuditEntry` (`slice-136`) trägt den Typ unverändert; ohne die Felder sind die geschützten Angaben nach `SPEC-481` Nr.
4 darin nicht ausdrückbar und kein Fall von `IssuerKeyRecordPort` (`policyChange` bei `SECURITY_POLICY_RELAXED`)
bildbar. Der Slice ist die Voraussetzung von `slice-185`.

Steht der Typ einer Gruppe nur in Prosa oder in einer fremden `SPEC-*`, deren Abschnitt ihn nicht festlegt, baut der
Slice sie nicht, sondern nennt eine Lücke (Träger: `slice-187`); erfunden wird kein Typ.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schreiber und Leser der Felder in `blf-security`, `blf-engine` und den IAM-Modulen sowie der kanonische Inhalt der
  Hash-Berechnung in der Umsetzung — `wave-004-kern`; hier allein der Typ, ein Vorgabewert hält jeden Aufrufer
  übersetzbar.
- Szenarien der Driving Ports, die die Felder lesen — `slice-185`.
- Änderung der Spezifikation (`SPEC-123`) — sie ist fortschreibbar und gehört dem Architect; der Slice ändert keine
  Stelle von `spec/`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `AuditEvent` bzw. `AuditEventDraft` führen die Felder von `SPEC-123` mit den Typen, die sie festlegt;
      `tenantId` ist für ein Ereignis der Installation ersetzt durch `installationId`; eine Form, die die Spezifikation
      offen lässt, steht als benannte Lücke.
- [ ] Die Form der Felder ist in `blf-api/src/test` geprüft (Pflichtgruppe zur Aktion, nur ein Mandant oder die
      Installation); `make contract-test` und die vorhandenen Fälle von `AuditChainStore` laufen unverändert grün.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/ports/blf-api/src/main` (`Audit.kt`, ggf. neue Datei je Gruppe) | update, neu | optionale Felder und ihre Typen; `installationId` für Ereignisse der Installation |
| `blf/ports/blf-api/src/test` | neu | Form: Gruppe nur zur zugehörigen Aktion, Mandant oder Installation |
| `blf/testing/blf-testing` | update, falls nötig | Doubles und Fabrik des Ereignisses, soweit sie den Konstruktor aufrufen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Tabelle der Felder (Feld, Aktion, Typ, Quelle) nach seiner Lesung von `SPEC-123`,
`SPEC-227`, `SPEC-267`, `SPEC-301` Nr. 4, `SPEC-352`, `SPEC-480` Nr. 6; was dort keinen Typ hat, steht als Lücke.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-136` liegt in `done/` (`AuditEntry` trägt den Typ), und kein Slice, der
`Audit.kt` in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht `slice-185` und `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Gruppen der Felder wachsen über eine Familie hinaus
  (mehr als etwa zehn Typen mit eigener Form); der Slice teilt sich dann nach den Quellen (`SPEC-123` a) in Gruppen je
  Fachbereich.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-123` oder eine der Stellen, die einen Typ festlegen, wird
  geändert.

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

- Der Slice wächst an der Aufwandsgrenze, weil `SPEC-123` mehr als dreißig optionale Gruppen nennt; erreicht
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie eine Lücke und braucht einen eigenen Slice —
  **Ausgang:** bei Closure.
- Ein Typ steht in der Spezifikation nur in Prosa; er wird als Lücke benannt, nicht erfunden — **Ausgang:** bei
  Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen:
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (offen): die Zähler-Stände zählt die Sichtung bei Start;
`BEO-ALL/feld-ohne-leser` (Register): ein Feld ohne Leser im Typ wird als Zusage der Umsetzung benannt, nicht als
Fall; `BEO-ALL/spec-luecke-ohne-traeger` (offen): jede Lücke trägt einen Slice in `open/`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
