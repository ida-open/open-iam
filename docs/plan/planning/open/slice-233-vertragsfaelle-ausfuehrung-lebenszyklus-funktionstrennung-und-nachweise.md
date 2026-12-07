# Slice slice-233: Produktive Vertragsfälle für Governance-Lebenszyklus, Funktionstrennung und Nachweise

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-310` Nr. 6 und 9 · `SPEC-311` · `SPEC-312` Nr. 5 und 8 · `SPEC-299`

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prüflauf gegen die produktive IAM-Zusammensetzung belegt Ausführung, Beteiligte und Zustandswechsel
bei Anfragen und Kampagnen. Er prüft ihre vorgeschriebenen Audit- und Outbox-Einträge.

**Herkunft:** `slice-199` §3 („Benannt statt gebaut“ und Architect-Fragen).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Funktion selbst und fehlende Fehlercodes liefert `wave-005-iam`. Die Fälle beobachten den
  produktiven Weg und setzen dessen Ergebnisse nicht über die Fixture.
- Friststeuerung ohne Lebenszyklusblockade führt `slice-232`. Vertretung, Ausnahme und allgemeiner Bericht
  bleiben bei `slice-200` und `slice-201`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Bei Anfragen sind genehmigte Ausführung und Fehler, Austritt, Sperre oder Wechsel der
      Vorgesetzten mit entfallender Zustimmung sowie verarbeitungsseitige Anträge im Kern prüfbar.
- [ ] Die zuständigen Prüfpunkte für Funktionstrennung und die Folgen von Mandantensperre und Restore
      sind an den beiden Ports einschließlich einer Gegenprobe nachgewiesen. Soweit ein Fall zwei
      Datenräume braucht, liefert die Fixture den Aufbau mit `forTenant(B)`.
- [ ] Audit und Outbox der beiden Ports werden über die lesenden Fixture-Mittel geprüft. Je Fall werden
      die vorgeschriebenen Ereignisse oder ihr Ausbleiben an den beobachtbaren Übergängen belegt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei geändertem öffentlichem Vertrag oder geänderter Sensorbindung.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Produktives IAM / Testinstanz | prüfen | Vorhandene Use Cases, Ausführungswege und Zustandswechsel anbinden |
| `open-iam-testing` und öffentliche Fixture-Mittel | update | Nachweise für die beiden Ports und lesende Sichten |
| [Harness](../../../../harness/README.md#sensors-feedback-gates) und Entwicklerdokumentation | update | geänderte Fallbindung und dokumentierter Aufbau |

Vorhandene `GOV-E2E-002`, `-006`, `-007`, `-013`, `-015`, `-037`, `-041` und
`-052` fachlich abgleichen und für ihre zugesagten Aussagen verwenden. Der Fixture-Aufbau liest
Audit, Outbox und Zustand über `FixtureReads`. Suspendieren, Lebenszyklus und Wiederherstellung
laufen über die fachlichen Wege. Je Test ist erkennbar, welche Änderung aus welcher Operation stammt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-199` liegt in `done/`, `wave-005-iam` ist eröffnet und die jeweils
zuständigen
IAM-Implementierungen einschließlich der geprüften Fehlercodes stehen bereit. Die öffentliche Fixture
stellt beobachtbare Audit-, Outbox- und Zustandsdaten sowie die für betroffene Fälle nötigen
Mandantenmittel bereit.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die abnehmbaren Ergebnisse brauchen getrennte fachliche
  Träger.
- `in-progress` → `open` (blockiert): Ein vorausgesetzter fachlicher Entscheid oder ein benanntes Mittel fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, unabhängiger Review und Verifikation liegen vor, `make gates` ist grün,
und die Closure-Notiz enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fixture-Mittel erzeugt den bereits geprüften Zustand selbst oder liest den falschen Mandanten —
  **Ausgang:** bei Closure.
- Die produktiven Pfade reifen getrennt. Falls sich die Nachweise nicht als gemeinsame fachliche Lieferung
  prüfen lassen, sind sie vor der Arbeitsaufnahme nach ausführbarem Portpfad zu schneiden — **Ausgang:** bei Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/benannt-statt-gebaut-ohne-traeger` begründet den
verlinkten Träger.
`BEO-ALL/tragende-stelle-ohne-fall` betrifft die Gegenproben je neu zugänglichem Verhalten.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
