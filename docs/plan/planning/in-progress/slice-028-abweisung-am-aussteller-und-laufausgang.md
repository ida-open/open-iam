# Slice slice-028-abweisung-am-aussteller-und-laufausgang: Audit der Abweisung am Aussteller und Ausgang des Laufs

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:**
[`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`MR-004`](../../../../harness/conventions/MR-004-bedrohungsregister.md).

**Berührte Spec-Stellen:** `SPEC-300`, `SPEC-301`, `SPEC-352`, `SPEC-213`, `SPEC-241`, Bedrohungsregister;
`ARC-056`, `ARC-082`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-028.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die drei MEDIUM der zweiten Nachschau zu `slice-013`
(`2026-11-30-slice-013-nachschau-2.md` (Archiv `docs/plan/planning/done/wave-009-spec-review/archive.zip`)) haben einen
Ausgang in der Spezifikation.

**Szenarien je Finding:**

- **NS2-M-1, Bedrohung ohne Ausgang.** Ein Principal eines konfigurierten Ausstellers, ohne jede Berechtigung, ruft
  wiederholt für einen Mandanten auf, für den sein Aussteller nicht gilt. Jeder Aufruf erzeugt ein Ereignis
  `ISSUER_TENANT_REJECTED` in der einen Kette der Installation, mindestens 12 Monate aufbewahrt, ohne regulatorische
  Frist unbegrenzt. Die Kette wächst ohne Grenze, und am Kettenkopf stauen sich auch die Ereignisse der
  Initialisierung und der Aufbewahrung. Das Bedrohungsregister nennt dafür keinen Ausgang; `SPEC-300` Nr. 11 nennt
  allein geteilte Betriebsmittel.
- **Kette der Installation, Klasse NS2-M-1, ohne Eintrag im Bedrohungsregister.**
  Abgewiesene Aufrufe gegen nicht vorhandene Mandanten lassen die Kette der
  Installation unbegrenzt wachsen: Jede abgewiesene Aktion der Mandantenverwaltung gegen einen nicht vorhandenen
  Mandanten erzeugt ein `TENANT_CHANGE` mit `REJECTED` in der Kette der Installation (`SPEC-301` Nr. 4, `SPEC-352`
  Nr. 6), mindestens 12 Monate aufbewahrt, ohne regulatorische Frist unbegrenzt (`SPEC-123`). Grenze: `ARC-056`
  (Audit-Komponente) und `ARC-082` (Autorisierungsschritt, der die Aktion abweist). Beide Wege tragen einen Ausgang:
  Die Entscheidung der Minderung (Aggregation, Begrenzung, Aufbewahrung nach
  [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) trifft dieser Slice mit
  dem Architect; eine Hinnahme per ADR trägt nicht, weil die Kette ohne Grenze wächst.
- **NS2-M-2, abschließende Ausnahmeliste.** Das Lastenheft führt abschließend, welche Aufrufe eines Driving Ports ohne
  Mandantenkontext in Eingabe und Sicherheitskontext sind. Ein Driving Adapter erfasst eine Abweisung über
  `IssuerRejectionPort.record`, ohne Sicherheitskontext und mit wahlfreiem Mandanten; die Liste nennt diesen Aufruf
  nicht, Spezifikation und Sicht führen ihn.
- **NS2-M-3, erwarteter Zwischenzustand zählt als Fehlversuch.** Während der Umstellung übernimmt ein Worker, der den
  erfassten Schlüssel nicht als aktiven führt, eine Gruppe von `REKEY_VAULT` und beendet den Versuch mit Fehler. Nach
  8 Versuchen mit zusammen wenigen Minuten Backoff steht der Lauf in `QUARANTINED`, obwohl die zugelassene Umstellung
  den Fehler selbst behebt. Das Lastenheft unterbricht einen Lauf allein durch Fehler, die die Wiederholung nicht
  behebt; weder Anleitung noch Pflichtfall nennen den Ausgang.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- NS2-H-1 (Siegeln unter einem früheren Schlüssel) — in `slice-013` behoben.
- Die LOW der Berichte zu `slice-013` — sie bleiben nach dem Leitfaden in den Berichten.
- Code und Testdateien — dieser Slice ändert allein Verträge und Anleitung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ausgang je Bedrohung der Klasse „Kette wächst ohne Grenze“ (NS2-M-1): Das Bedrohungsregister führt
      jede mit einem der drei Ausgänge (gemindert, akzeptiert mit ADR, offen); bei „gemindert“ mit Pflichtfall.
- [ ] NS2-M-2: Die Ausnahmeliste von
      [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und die
      Verträge nennen dieselben Aufrufe ohne Mandantenkontext.
- [ ] NS2-M-3: Spezifikation und Anleitung nennen, was ein Versuch auf einer noch nicht umgestellten Instanz für den
      Lauf bedeutet, mit Pflichtfall.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`, soweit sich beschriebenes Verhalten ändert.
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
| `spec/specification.md` | update | NS2-M-1 (Register, Abweisung), NS2-M-2, NS2-M-3 samt Pflichtfällen |
| `spec/lastenheft.md` | update | NS2-M-2; NS2-M-1 und NS2-M-3 allein, soweit eine Zusage es verlangt |
| `spec/architecture.md`, `docs/plan/adr/`, `docs/user/` | update | soweit eine Korrektur in `spec/` sie berührt |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-013` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine Minderung zu NS2-M-1 verlangt eine neue Funktion.
- `in-progress` → `open` (blockiert — Carveout?): Der Ausgang zu NS2-M-1 braucht eine Entscheidung des Nutzers, die
  nicht vorliegt.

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

- Eine Begrenzung der Ereignisse zu NS2-M-1 verliert Nachweise von Zugriffsversuchen, die
  [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) zusagt. —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zugesagte-handlung-ohne-port` liegt im Umfeld von
NS2-M-2.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
