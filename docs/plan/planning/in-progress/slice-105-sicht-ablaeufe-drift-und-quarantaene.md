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

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-123` g) · `SPEC-138` Nr. 6 und Nr. 7 · `SPEC-140` · `SPEC-182` ·
`SPEC-183` · `SPEC-219` · `SPEC-348` · `SPEC-408` Nr. 1 · `SPEC-442` · `SPEC-450` Nr. 8 · `SPEC-483` Nr. 5 und
Nr. 6 · `SPEC-531` · `PROV-E2E-003` · `PROV-E2E-006` · `PROV-E2E-007` · `PROV-E2E-016` · `SF-E2E-016` · `ARC-003` ·
`ARC-005` · `ARC-006` · `ARC-008` · `ARC-017` · `ARC-043` · `ARC-049` · `ARC-056` · `ARC-089` · `ARC-098`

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

- Ein Diagramm, das etwas zeichnet, was die Spezifikation nicht sagt — die Sicht ist abgeleitet. Eine Lücke der
  Spezifikation, die beim Zeichnen auffällt, schließt der Slice in `spec/specification.md` (Regel „Lücke in der
  Spezifikation schließen“, nicht Gegenstand der Sicht) mit je einem Satz und einem Pflichtfall; sie steht in §6 als
  Lesart, nicht im Diagramm. Was sich nur mit einer Änderung des Lastenhefts entscheiden ließe, steht dort als
  Lesart-Frage.
- Eine Sequenz der Entscheidung über quarantänierte Neuberechnungsaufträge (`SPEC-004` f) und l), Berechtigung
  `recalculation.resume`) — A23 des Abgleichs von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie`
  nennt `SPEC-119` Nr. 3 und `SPEC-219`, nicht `SPEC-004`; die Entscheidung steht in der Prosa von `ARC-003`.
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

- [x] **Drift.** Ein Sequenzdiagramm der Drift-Behandlung (`ARC-008`, `ARC-005`, `SPEC-531`, `SPEC-183`): Prüfung je
  Paar aus Ziel und Abbildung, `RECONCILE_MANAGED` mit `DRIFT_DETECTED` und neuem Auftrag in `PENDING`, `REPORT_ONLY`
  ohne Auftrag, Zielobjekte außerhalb der Abbildung nur als `DRIFT_REPORTED` (`SPEC-119` Nr. 3, `SPEC-182`,
  `SPEC-138` Nr. 6).
- [x] **Entscheidung.** Ein Sequenzdiagramm der Entscheidung über einen quarantänierten Auftrag (`ARC-043`, `ARC-006`):
  Berechtigung, Abweisung mit `REJECTED`, Wiederaufnahme über `RECONCILING`, Verwerfen, Neustellen mit `RENEWED` und
  Sammel-Wiederaufnahme, jede Entscheidung und jede Abweisung der Berechtigung, der Bedingung und nach c) mit
  `PROVISIONING_DECISION`, die Abweisung wegen Version oder Zustand ohne (`SPEC-119` Nr. 3 a) bis f), `SPEC-219`,
  `SPEC-483` Nr. 5, `SPEC-123`).
- [x] **Abgleich.** Beide Diagramme gegen den Abschnitt der Spezifikation gelesen; was dieser offen lässt, steht als
  Lücke in §6 und nicht im Diagramm.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/architecture.md` | update | Sequenzdiagramme von Drift-Behandlung und Quarantäne-Entscheidung, samt Verweisen |
| `spec/specification.md` (`SPEC-119` Nr. 3, `SPEC-123` g), `SPEC-138` Nr. 6, `SPEC-450` Nr. 8, `SPEC-483` Nr. 6 f), `PROV-E2E-003`, `PROV-E2E-006`, `PROV-E2E-007`, `PROV-E2E-016`, `SF-E2E-016`) | update | die Lücken in §6, in der Spezifikation geschlossen (Regel „Lücke in der Spezifikation schließen“, §1) |
| `docs/user/ziele-und-quellen.md` | update | Ereignisse bei `REPORT_ONLY`, Lesefehler, Grenze der Meldung |

Kein Code, keine Testdatei und kein Eingriff in `spec/lastenheft.md`; die Änderung an `spec/specification.md` betrifft
allein die Lücken in §6; geprüft wird mit `make gates`. Die Sicht nennt weder ADR noch Slice.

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
Änderung` steht auf `2026-12-03`; das Lastenheft ist unberührt. Die Lücken aus §6 sind in `spec/specification.md`
geschlossen, die Sicht folgt ihnen; die Nachrichten der Diagramme zeichnen eine Reihenfolge, und wo die Spezifikation
sie nicht sagt, steht in §6, welche Lesart sie trägt.

**Gegenlesen der Kanten** (jede Nachricht gegen ihre tragende Stelle):

| Ablauf | Kanten | Tragende Stelle |
|---|---|---|
| Drift | `runDue DRIFT_CHECK`, Prüfung je Paar aus Ziel und Abbildung | `SPEC-531` Tabelle und Nr. 1, `SPEC-183` |
| Drift | `readState` je Paar mit verifiziertem Auftrag, `listAccounts` als Vollinventar, Teilmenge nie Istzustand | `SPEC-450` Nr. 8, `SPEC-140` c) |
| Drift | `DRIFT_REPORTED` für Konten und Zuordnungen außerhalb der Abbildung bei jeder Ausprägung, Zielobjekte unverändert; fremde Gruppen als Objekte ungelesen | `SPEC-138` Nr. 6, `SPEC-450` Nr. 8, `SPEC-182`, `SPEC-123` g) |
| Drift | Lesen einer Seite scheitert: kein Auftrag, kein Ereignis, kein Fehlercode | `SPEC-450` Nr. 8, `SPEC-140` c) (Lesart 4) |
| Drift | `RECONCILE_MANAGED`: neuer Auftrag in `PENDING` mit neuer Command-ID und `DRIFT_DETECTED` in einer Transaktion, Rückführung über `RECONCILING` mit `apply` | `SPEC-119` Nr. 3 (Schluss), `SPEC-182`, `SPEC-123` g) (Lesart 3) |
| Drift | `REPORT_ONLY`: `DRIFT_DETECTED` mit der Abbildung, kein Auftrag | `SPEC-119` Nr. 3 (Schluss), `SPEC-182`, `SPEC-123` g) (Lesart 1 und 2) |
| Entscheidung | Berechtigung `provisioning.order.decide`, `ACCESS_DENIED` mit `REJECTED` bei vorhandenem Auftrag | `SPEC-483` Nr. 1 und Nr. 5, `SPEC-119` Nr. 3 a) |
| Entscheidung | Version, dann Zustand, ohne Audit-Ereignis | `SPEC-483` Nr. 5 |
| Entscheidung | Bedingung entscheidender Handlungen, eigene Person, bei `RESUME` `PROVISIONING_RESUME_REJECTED`, je `REJECTED` | `SPEC-119` Nr. 3 b), c), e), `SPEC-348` Nr. 2 und Nr. 3 |
| Entscheidung | `RESUME` nach `RECONCILING`, beide Zähler zurück, zuerst lesen; `DISCARD`; `RENEW` mit `RENEWED`; je Zustandswechsel und Ereignis in einer Transaktion | `SPEC-119` Nr. 3 (Übergänge, b), f)), `SPEC-123` e) (Lesart 5) |
| Entscheidung | `resumeTarget`: Berechtigung zuerst, je Auftrag, Menge `RETRIES_EXHAUSTED`, überholt `REJECTED` mit Ereignis, verfehlte Bedingung mit Code ohne `ResumeResult`, `ResumeResult` | `SPEC-483` Nr. 6, `SPEC-119` Nr. 3 b) und d), `SPEC-219` (Lesart 6) |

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
- **Lücken der Spezifikation**, die die Zeichnung und der Review gefunden haben. — **Ausgang:** entfallen: Der Slice hat
  sie in `spec/specification.md` geschlossen, je mit einem Satz und einem Pflichtfall, und die Sicht folgt ihnen. Die
  **Lesart** ist die dem Lastenheft nächste; die Closure-Notiz übernimmt sie:
  1. **Ereignis bei `REPORT_ONLY` und verwaltetem Zielobjekt:** `DRIFT_DETECTED` ohne Auftrag, mit der abgeglichenen
     Abbildung als `objectRef` (`SPEC-123` g), `SPEC-119` Nr. 3). Grund: Das Kriterium „Boundary (Drift)“ von
     [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) verlangt in beiden Ausprägungen „erkannt und
     als Audit-Ereignis erfasst“; `DRIFT_REPORTED` trägt `finding` aus drei Werten, und keiner nennt eine Abweichung
     eines verwalteten Zielobjekts. Pflichtfälle `PROV-E2E-006`, `SF-E2E-016`.
  2. **Feld `drift`:** steht allein bei `DRIFT_REPORTED`, so wie `SPEC-123` a) es sagt und die Menge der `finding` es
     trägt; `DRIFT_DETECTED` trägt es nicht.
  3. **Transaktion und Handelnder:** `DRIFT_DETECTED` entsteht in der Transaktion, die den Auftrag anlegt (sein
     `objectRef` setzt ihn voraus); `actor` beider Drift-Ereignisse ist der Systemkontext der Provisionierung wie in
     e1).
  4. **Lesen scheitert bei `DRIFT_CHECK`:** Für das Paar entstehen weder Auftrag noch Ereignis, der Aufruf endet ohne
     Fehlercode, die Prüfung gilt als nicht ausgeführt und liest beim nächsten Aufruf erneut (`SPEC-450` Nr. 8,
     `SPEC-140` c)). Grund: Eine Teilmenge gilt nie als Istzustand, und ohne vollständiges Lesen gibt es nichts zu
     erfassen. Pflichtfall `PROV-E2E-006` (dritter Lauf).
  5. **Atomarität bei `RESUME` und `DISCARD`:** Zustandswechsel und `PROVISIONING_DECISION` entstehen in einer
     Transaktion und gelingen gemeinsam oder gar nicht (`SPEC-119` Nr. 3 b)), wie bei `RENEW`; die Quarantäne nach
     [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) verlässt kein Auftrag ohne Audit. Pflichtfall
     `PROV-E2E-003` (Fehlerinjektion).
  6. **Sammel-Wiederaufnahme:** Ein überholter Auftrag trägt `PROVISIONING_DECISION` mit `REJECTED` wie bei der
     Einzel-Wiederaufnahme (`SPEC-119` Nr. 3 c) und d)); eine verfehlte Bedingung nach `SPEC-348` Nr. 2 beendet den
     Aufruf mit `IDENTITY_CONTEXT_MISSING` bzw. `ACCESS_DENIED`, ohne `ResumeResult` und mit `REJECTED` je Auftrag
     (`SPEC-483` Nr. 6 f)), weil die Bedingung den Principal betrifft und nicht den einzelnen Auftrag. Pflichtfälle
     `PROV-E2E-003`, `PROV-E2E-016`.
  7. **Grenze der Meldung (F-1):** `SPEC-450` Nr. 8 (fremde Gruppen werden nicht gemeldet) und `SPEC-138` Nr. 6 samt
     `PROV-E2E-007` („nicht verwaltetes Zielobjekt“) sagten Verschiedenes. Die Spezifikation hält die Grenze und sagt in
     `SPEC-138` Nr. 6, was gemeldet wird: Konten, die die Prüfung liest, und Zuordnungen verwalteter Objekte zu
     Zielobjekten außerhalb der Positivliste, auch zu einer Gruppe. Grund: Das Kriterium „Boundary (Fremdbestand)“ von
     [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) sagt „höchstens gemeldet“, die Grenze
     widerspricht ihm nicht, und `listAccounts` liest allein Konten. Das ist nicht die Lesart „im Zweifel die Prüfung
     meldet“: Sie verlangte, jede Gruppe jedes Ziels zu lesen, was der Vertrag des Ports nicht kennt. Pflichtfall
     `PROV-E2E-007` (fremde Gruppe als Objekt bei Keycloak).
- **Lesart-Frage `LF-105-1` zu [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary
  (Drift)“:** Wann `DRIFT_CHECK` für ein Paar fällig ist, hält die Spezifikation als Abstand `DRIFT_CHECK_INTERVAL`
  (`SPEC-183`), aber kein Datensatz sagt, woran der Abstand gemessen wird (Zeitpunkt des letzten vollständig gelesenen
  Laufs je Ziel und Abbildung). Eine Festlegung brauchte einen Datensatz im Schema der Persistenz und ist ohne
  Entscheidung des Operators nicht klein. — **Ausgang:** weiter offen, Frage an den Operator mit Kennung `LF-105-1`;
  **Trigger:** der erste Slice mit Code für `DRIFT_CHECK` oder eine Änderung des Persistenzschemas der Aufträge;
  **Träger:** die Zeile `wave-005-iam` der Roadmap (dort stehen Kennung und Trigger); die Frage steht in §7.
- **Wortwahl „Paar“:** `SPEC-531` Nr. 1 („Paar aus Ziel und Abbildung“) und `SPEC-450` Nr. 8 („Paar mit verifiziertem
  Auftrag“) meinen dasselbe Paar mit verschiedener Menge; kein Verhalten hängt daran. — **Ausgang:** entfallen: keine
  Lücke der Spezifikation, das Diagramm führt beide Wörter.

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

- **Was hat funktioniert:** Beide Sequenzen (Drift-Prüfung mit `DRIFT_POLICY`, Entscheidung über einen quarantänierten
  Auftrag) stehen in `spec/architecture.md`; die Verifikation (`docs/reviews/2026-12-03-slice-105-verifikation.md`) las
  jede Kante gegen die Spezifikation und bestätigte Drift, Entscheidung und Abgleich ohne Widerspruch; `make
  docs-check-host` meldete 0 Befunde. Der Review (`docs/reviews/2026-12-03-slice-105.md`) fand die Grenze von `SPEC-450`
  Nr. 8 in der Sicht (F-1), die fehlenden Träger (F-2) und die DoD-Zeile, die mehr sagte als §6 (F-3); die Lücken
  schloss der Slice selbst in `spec/specification.md`, wie `slice-089` es verlangt (Präzedenz `slice-090`, `slice-091`,
  `slice-092`), und die Sicht folgt ihnen. Das Doku-Update liegt in `docs/user/ziele-und-quellen.md` (`40863857`:
  Ereignisse bei `REPORT_ONLY`, Lesefehler, Grenze der Meldung).
- **Was ging anders als geplant:** Der Plan führte die Lücken zuerst mit dem Träger „Operator und w1“ ohne Kennung
  (F-2); der Slice schloss sie in der Spezifikation und liest sie nun als Lesarten (§6). Die Korrekturen brachten zwei
  neue Lücken: die Kennung `LF-105-1` ohne Leser außerhalb des Plans (Verifikation LOW-1, Träger jetzt die Roadmap) und
  zwei Stellen im Plan-Kopf (INFO-1, jetzt nachgetragen). **Review der Korrekturen:** Die Korrekturen nach dem Review
  (`40863857` Spezifikation und Anwenderdoku, `799997e0` Sicht, `8bf3f576` Plan) hat noch kein zweiter Review gelesen;
  gelesen hat sie die Verifikation, ein Kontext derselben Maschine (w2), und die Closure (Planner) las sie nach. Das ist
  ein Leser weniger als bei einem Review der Korrekturen; kein unabhängiger Prüfer einer anderen Maschine. Die Closure
  fragt nicht selbst; der Operator fragt über NATS, wenn er einen Zweitleser will.
- **Lesarten des Lastenhefts** (`implement-slice.md` Schritt 18; je dem Wortlaut nächste, in der Spezifikation
  festgelegt, Frage an den Operator; Change Request nur bei dessen abweichender Lesart):
  1. [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“ verlangt in beiden
     Ausprägungen „erkannt und als Audit-Ereignis erfasst“: Bei `REPORT_ONLY` entsteht `DRIFT_DETECTED` ohne Auftrag,
     mit der Abbildung als `objectRef`.
  2. Das Feld `drift` steht allein bei `DRIFT_REPORTED` (Spezifikation, kein Satz des Lastenhefts berührt).
  3. `DRIFT_DETECTED` entsteht in der Transaktion, die den Auftrag anlegt; `actor` ist der Systemkontext (Spezifikation,
     kein Satz des Lastenhefts berührt).
  4. Scheitert das Lesen bei `DRIFT_CHECK`, entstehen weder Auftrag noch Ereignis, und der Aufruf endet ohne Fehlercode;
     [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) sagt dazu nichts, eine Teilmenge gilt nie als
     Istzustand.
  5. Zustandswechsel und `PROVISIONING_DECISION` von `RESUME` und `DISCARD` gelingen gemeinsam oder gar nicht, weil die
     Quarantäne nach [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) kein Auftrag ohne Audit
     verlässt ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit): Audit jeder
     Entscheidung).
  6. Bei der Sammel-Wiederaufnahme trägt ein überholter Auftrag `REJECTED` mit Ereignis, und eine verfehlte Bedingung
     beendet den Aufruf ohne `ResumeResult` (`SPEC-119` Nr. 3 c) und d), `SPEC-483` Nr. 6 f)); keine Erweiterung des
     Wortlauts von [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und
     [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
  7. **Grenze der Meldung (F-1):** `SPEC-450` Nr. 8 bleibt (fremde Gruppen als Objekt werden nicht gelesen und nicht
     gemeldet), `SPEC-138` Nr. 6 sagt, was gemeldet wird. Grund: „höchstens gemeldet“ in
     [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Fremdbestand)“ trägt es; `w1` hat
     zugestimmt. Nicht die Lesart „im Zweifel meldet die Prüfung“, die jede Gruppe jedes Ziels zu lesen verlangte, was
     der Vertrag des Ports nicht kennt.
- **Frage an den Operator (`LF-105-1`), weiter offen:** Woran misst `DRIFT_CHECK_INTERVAL` (`SPEC-183`) den Abstand
  ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“): am Zeitpunkt des letzten
  vollständig gelesenen Laufs je Ziel und Abbildung, oder anders? Die Antwort ist ein Datensatz im Schema der Aufträge
  und damit keine kleine Festlegung. **Träger:** die Zeile `wave-005-iam` der Roadmap mit Trigger (der erste Slice mit
  Code für `DRIFT_CHECK` oder eine Änderung des Persistenzschemas der Aufträge). Zweite Frage: Bestätigt der Operator
  die Lesarten 1, 4, 5, 6 und 7? Bei abweichender Lesart folgt ein Change Request am Lastenheft oder ein Slice, der
  `SPEC-119`, `SPEC-123`, `SPEC-138` und `SPEC-450` nachzieht.
- **Steering-Loop-Eintrag:** Keine neue Regel, kein neuer Sensor; eine benannte Spec-Lücke, die weiter offen ist
  (`LF-105-1`, oben, Träger in der Roadmap), dazu die Lesarten 1, 4, 5 und 6, die Festlegungen ändern und einen Slice
  mit Code als Folge brauchen (Verifikation LOW-2; Träger: Roadmap, `wave-005-iam`). Sechs Fälle tragen vorhandene,
  verkörperte Klassen, je eine Datei `evidence/slice-105.md`; keine erreicht mit diesem Slice erstmals 3×, jede lag
  schon darüber, und kein Lese-Schritt wird ausgelöst. (1) Lücken ohne Träger mit Kennung, die Grenze der Spezifikation
  fehlte in der Sicht: `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt`, nun 5 Belege; die Regel „seit slice-089“
  trug im Review. (2) Die Korrektur erzeugte neue Lücken (LOW-1, INFO-1): `BEO-ALL/korrektur-erzeugt-neue-luecke`, nun
  42 Belege. (3) Plan-Kopf hinter dem Diff: `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`, nun 28 Belege. (4) DoD-Zeile
  weiter als §6: `BEO-ALL/dod-sagt-ungebautes-zu`, nun 15 Belege. (5) Spec-Commit nach dem Review ohne Zweitleser:
  `BEO-ALL/spec-commit-nach-dem-review`, nun 22 Belege. (6) Diagramm weiter als die Festlegung:
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`, nun 4 Belege.
- **Beobachtungs-Register (`../observations/`):** sechs Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt`, `BEO-ALL/korrektur-erzeugt-neue-luecke`,
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`, `BEO-ALL/dod-sagt-ungebautes-zu`, `BEO-ALL/spec-commit-nach-dem-review`,
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`.
- **Befunde der Verifikation:** LOW-1 behoben (Kennung und Trigger in der Roadmap, `wave-005-iam`); LOW-2 mit Träger
  (Roadmap, `wave-005-iam`, Code der Lesarten 1, 4, 5 und 6); INFO-1 behoben (Plan-Kopf nennt `SPEC-442` und `SPEC-483`
  Nr. 5). INFO-2 (`SPEC-182`, `SPEC-119` Nr. 3 und `SPEC-138` Nr. 6 Satz 1 sagen „nur gemeldet“ ohne die Grenze) und
  INFO-3 (Umbruch in `SPEC-450` Nr. 8) **hingenommen, nicht behoben:** Die Grenze steht in `SPEC-138` Nr. 6 Satz 2 und
  `SPEC-450` Nr. 8, und jede weitere Änderung der Spezifikation nach Review und Verifikation wäre ein Spec-Commit ohne
  zweiten Leser (`BEO-ALL/spec-commit-nach-dem-review`, `BEO-ALL/korrektur-erzeugt-neue-luecke`); kein Träger, beide
  INFO.
- **Folge-Slices:** keiner angelegt. Der Code der Lesarten 1, 4, 5 und 6 und die Antwort zu `LF-105-1` hängen an der
  Zeile `wave-005-iam` der Roadmap (Welle-Datei und Slice entstehen mit der Eröffnung der Welle); eine abweichende
  Lesart des Operators bekäme einen eigenen Slice.
- **Risiken aus §6:** (1) Veralten der Diagramme: weiter offen, gehalten von der Regel „seit slice-089“, Register
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`. (2) `slice-091`: entfallen, liegt in `done/`. (3) Lücken der
  Spezifikation, Lesarten 1 bis 7: entfallen, in `spec/specification.md` geschlossen; ihr Code hat den Träger
  `wave-005-iam`. (4) `LF-105-1`: weiter offen, Träger Roadmap `wave-005-iam` mit Trigger. (5) Wortwahl „Paar“:
  entfallen, keine Lücke.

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
