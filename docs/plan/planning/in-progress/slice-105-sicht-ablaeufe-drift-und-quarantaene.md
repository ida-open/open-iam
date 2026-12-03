# Slice slice-105-sicht-ablaeufe-drift-und-quarantaene: Drift-Behandlung und Entscheidung über Quarantäne in der Sicht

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
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-182` · `SPEC-183` · `SPEC-531` · `SPEC-138` Nr. 6 · `SPEC-219` ·
`SPEC-483` · `SPEC-123` · `ARC-005` · `ARC-006` · `ARC-008` · `ARC-043`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-105`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt als Sequenzdiagramme zwei Abläufe, die die Spezifikation festlegt und die kein Diagramm
führen: die Drift-Behandlung mit `DRIFT_POLICY` (`RECONCILE_MANAGED` und `REPORT_ONLY`) und die manuelle Entscheidung
über einen quarantänierten Auftrag (Wiederaufnahme, Verwerfen, Neustellen, Sammel-Wiederaufnahme).

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` führt sie als
A22 und A23; `slice-092` trägt bereits drei Liefer-Punkte. Das Worker-Bild der Sicht zeigt für A22 nur die Kante
`DRIFT_CHECK`, für A23 liegen Zustandsdiagramme und Prosa an `ARC-003` und `ARC-043`, keine Sequenz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet; wo die Spezifikation etwas offen lässt, steht das
  als Lücke im Plan und führt zu einem eigenen Slice, nicht in das Diagramm.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen — Gegenstand von `slice-077-sicht-verlinkung-der-kennungen`; die
  Prosa unter den neuen Diagrammen folgt der dort gesetzten Form.
- Die Abläufe A17 bis A21 — sie gehören `slice-092-sicht-ablaeufe-ohne-sequenzdiagramm`; ein zweiter Träger derselben
  Zeile ließe zwei Slices dieselben Stellen der Sicht ändern.
- Zustandsmaschinen und Abläufe, die dieser Slice nicht nennt — sie stehen im Abgleich von
  `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` und tragen je einen eigenen Slice.
- Die Zustandsdiagramme der Aufträge (`ARC-003`, `ARC-043`) — ihre Lücken gehören `slice-091`; die Sequenz ergänzt
  sie und ändert sie nicht.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Drift.** Ein Sequenzdiagramm der Drift-Behandlung (`ARC-008`, `ARC-005`, `SPEC-531`, `SPEC-183`): Prüfung je
  Paar aus Ziel und Abbildung, `RECONCILE_MANAGED` mit `DRIFT_DETECTED` und neuem Auftrag in `PENDING`, `REPORT_ONLY`
  ohne Auftrag, Zielobjekte außerhalb der Abbildung nur als `DRIFT_REPORTED` (`SPEC-119` Nr. 3, `SPEC-182`,
  `SPEC-138` Nr. 6).
- [ ] **Entscheidung.** Ein Sequenzdiagramm der Entscheidung über einen quarantänierten Auftrag (`ARC-043`, `ARC-006`):
  Berechtigung, Abweisung mit `REJECTED`, Wiederaufnahme über `RECONCILING`, Verwerfen, Neustellen mit `RENEWED` und
  Sammel-Wiederaufnahme, jeweils mit `PROVISIONING_DECISION` (`SPEC-119` Nr. 3 a) bis f), `SPEC-219`, `SPEC-123`).
- [ ] **Abgleich.** Beide Diagramme gegen den Abschnitt der Spezifikation gelesen; was dieser offen lässt, steht als
  Lücke in §6 und nicht im Diagramm.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/architecture.md` | update | Sequenzdiagramme von Drift-Behandlung und Quarantäne-Entscheidung, samt Verweisen |

Kein Code, keine Testdatei, kein Eingriff in `spec/specification.md` und `spec/lastenheft.md`; geprüft wird mit
`make gates`. Die Sicht nennt weder ADR noch Slice.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

**Stand der Umsetzung:** Zwei Sequenzdiagramme stehen in `spec/architecture.md` unter „4. Sequenz-Diagramme“, nach der
Sequenz der Provisionierung und vor `ARC-004`, je als Abschnitt `Use-Case` zu
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Drift-Prüfung und Drift-Policy;
Entscheidung über einen quarantänierten Auftrag), ohne neue Kennung. Das Worker-Bild von `ARC-008` und die Prosa von
`ARC-043` verweisen mit je einem Satz auf sie; die Kante `DRIFT_CHECK` und die Zustandsdiagramme bleiben unverändert.
Die Prosa unter den Diagrammen verlinkt die Abschnitte in der Form von `slice-077`. Der Frische-Marker `Letzte
Änderung` steht auf `2026-12-03`; `spec/specification.md` und das Lastenheft sind unberührt.

**Gegenlesen der Kanten** (jede Nachricht gegen ihre tragende Stelle):

| Ablauf | Kanten | Tragende Stelle |
|---|---|---|
| Drift | `runDue DRIFT_CHECK`, Prüfung je Paar aus Ziel und Abbildung | `SPEC-531` Tabelle und Nr. 1, `SPEC-183` |
| Drift | `readState` je Paar mit verifiziertem Auftrag, `listAccounts` als Vollinventar, Teilmenge nie Istzustand | `SPEC-450` Nr. 8, `SPEC-140` c) |
| Drift | `DRIFT_REPORTED` außerhalb der Abbildung bei jeder Ausprägung, Zielobjekte unverändert | `SPEC-138` Nr. 6, `SPEC-182`, `SPEC-123` g) |
| Drift | `RECONCILE_MANAGED`: neuer Auftrag in `PENDING` mit neuer Command-ID, `DRIFT_DETECTED`, Rückführung über `RECONCILING` mit `apply` | `SPEC-119` Nr. 3 (Schluss), `SPEC-182`, `SPEC-123` g) |
| Drift | `REPORT_ONLY`: nur auditiert, kein Auftrag | `SPEC-119` Nr. 3 (Schluss), `SPEC-182` |
| Entscheidung | Berechtigung `provisioning.order.decide`, `ACCESS_DENIED` mit `REJECTED` bei vorhandenem Auftrag | `SPEC-483` Nr. 1 und Nr. 5, `SPEC-119` Nr. 3 a) |
| Entscheidung | Version, dann Zustand, ohne Audit-Ereignis | `SPEC-483` Nr. 5 |
| Entscheidung | Bedingung entscheidender Handlungen, eigene Person, bei `RESUME` `PROVISIONING_RESUME_REJECTED`, je `REJECTED` | `SPEC-119` Nr. 3 b), c), e), `SPEC-348` Nr. 2 und Nr. 3 |
| Entscheidung | `RESUME` nach `RECONCILING`, beide Zähler zurück, zuerst lesen; `DISCARD`; `RENEW` in einer Transaktion mit `RENEWED` | `SPEC-119` Nr. 3 (Übergänge, b), f)), `SPEC-123` e) |
| Entscheidung | `resumeTarget`: Berechtigung zuerst, je Auftrag, Menge `RETRIES_EXHAUSTED`, überholt `REJECTED`, `ResumeResult` | `SPEC-483` Nr. 6, `SPEC-119` Nr. 3 d), `SPEC-219` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` und
`slice-077-sicht-verlinkung-der-kennungen` liegen in `done/`, weil die Prosa unter den neuen Diagrammen die Abschnitte
verlinkt und `slice-077` selbst erst nach `slice-076` startet; die Reihenfolge unter den wellenlosen Folge-Slices steht
im Drift-Log der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Abschnitt der Spezifikation trägt mehr Zustände, als ein
  Lauf prüfen kann; der Diff ist nicht in *einer* Review-Sitzung prüfbar. Der Schnitt dann je Zustandsmaschine.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich zu einem Zustand oder Übergang;
  die Auflösung braucht eine Änderung an `spec/specification.md`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Diagramme veralten, wenn sich Zustände oder Abläufe in der Spezifikation ändern. — **Ausgang:** weiter offen,
  ohne Träger im Slice: Das Risiko ist die Pflege der Sicht, die Regel „ein Diagramm der Sicht wird nach jeder Änderung
  der Spezifikation gegen deren Stelle gelesen“ (`.claude/commands/implement-slice.md`) hält sie.
- `slice-091` ändert die Zustandsdiagramme der Aufträge, auf die die Sequenz der Entscheidung verweist. — **Ausgang:**
  entfallen: `slice-091` liegt in `done/`; die Sequenz ist gegen `ARC-043` in seinem Stand gelesen
  (`QUARANTINED → RECONCILING`, `QUARANTINED → DISCARDED`).
- **Lücken der Spezifikation**, die die Zeichnung gefunden hat; keine steht im Diagramm, keine ändert die Sicht, und die
  Spezifikation bleibt unberührt. — **Ausgang:** weiter offen, Träger ist ein Punkt für den Operator und `w1` (kein
  neuer Slice aus diesem Lauf; Nummern vergibt `w1`):
  1. **Ereignis bei `REPORT_ONLY` und verwaltetem Zielobjekt:** `SPEC-119` Nr. 3 sagt „bleibt es bei der
     Auditierung“, `SPEC-123` g) nennt `DRIFT_DETECTED` allein mit dem neuen Auftrag als `objectRef`, den es hier nicht
     gibt, und `DRIFT_REPORTED` allein mit der Abbildung. Welches Ereignis die Abweichung trägt, ist offen; das
     Diagramm schreibt „nur auditiert“.
  2. **Feld `drift` bei `DRIFT_DETECTED`:** `SPEC-123` a) sagt, `drift` stehe nur bei `DRIFT_REPORTED`, g) gibt
     `drift { ... }` für beide Ereignisse. Das Diagramm nennt das Feld nicht.
  3. **Atomarität und Handelnder der Drift-Ereignisse:** Ob `DRIFT_DETECTED` und das Anlegen des neuen Auftrags in einer
     Transaktion entstehen und wer `actor` ist, sagt `SPEC-123` g) nicht (e1 deckt a) bis e)). Das Diagramm zeigt
     keine Reihenfolge.
  4. **Ausgang der Drift-Prüfung bei gescheitertem Lesen:** `SPEC-140` c) sagt, eine Teilmenge gelte nie als Istzustand;
     was mit dem Aufruf von `DRIFT_CHECK` danach geschieht (erneut fällig, Befund), legt `SPEC-531` nicht fest.
  5. **Zwei Bedeutungen von „Paar“:** `SPEC-531` Nr. 1 meint „Paar aus Ziel und Abbildung“, `SPEC-450` Nr. 8 „Paar mit
     verifiziertem Auftrag“ (Identität und Ziel). Das Diagramm führt beide Wörter getrennt.
  6. **Atomarität von `PROVISIONING_DECISION` bei `RESUME` und `DISCARD`:** Für `RENEW` steht „in einer Transaktion“;
     für die beiden anderen sagt `SPEC-123` e) es nicht ausdrücklich (die Einleitung von „Ergebnis-Audit“ sagt
     „atomar mit der Zustandsänderung“ für Ausgänge von Aufträgen). Das Diagramm schreibt „eine Transaktion“
     allein bei `RENEW`.
  7. **Sammel-Wiederaufnahme, Einzelheiten:** Ob für einen überholten Auftrag ein `PROVISIONING_DECISION` mit `REJECTED`
     entsteht (`SPEC-119` Nr. 3 d) nennt nur die Antwort), und welchen Fehlercode je Auftrag eine verfehlte Bedingung
     nach `SPEC-348` Nr. 2 trägt (`SPEC-483` Nr. 6 c) nennt drei Codes ohne `IDENTITY_CONTEXT_MISSING`). Das Diagramm
     nennt das Ereignis für den überholten Auftrag nicht.
  8. **Neuberechnungsaufträge:** Wiederaufnahme und Verwerfen eines quarantänierten Neuberechnungsauftrags (`SPEC-004`
     f) und l), Berechtigung `recalculation.resume`, `RECALCULATION_DECISION`) zeigt dieser Slice nicht als Sequenz; sie
     stehen in der Prosa von `ARC-003`, und die Sequenz folgt dem Plan (`ARC-043`, `ARC-006`, `PROVISIONING_DECISION`).
     Ob sie eine eigene Sequenz bekommen, entscheidet der Operator.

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

**Vorgelagert — offene Beobachtungen sichten:** Kein Treffer auf den Gegenstand dieses Slice (die Titel der offenen
Beobachtungen sind gesichtet).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
