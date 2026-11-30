# Slice slice-031-korrekturen-spec-review: Korrekturen aus den Spec-Reviews

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-009-spec-review.

**Bezug:** die Anforderungen aus §Bezug von `slice-014` bis `slice-017`.

**Berührte Spec-Stellen:** die in den Berichten genannten Stellen.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die HIGH der Berichte von `slice-014` bis `slice-017` sind behoben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- MEDIUM, LOW und INFO — sie bleiben in den Berichten; die Welle-Closure entscheidet.
- Neue Messungen an Zielsystemen oder Werkzeugen — sie gehören in den Slice, der das Teil baut.
- Ein zweites volles Review — der Leitfaden sieht eine Nachschau der behobenen Findings vor.

**Teil des Gegenstands** sind die vier Vault-Befunde aus dem Commit `bedfefc`.

**Entschieden (2026-11-29): Vault-Variante N** nach `docs/plan/adr/belege/0018/vault-varianten-2.2.2/`:

- Policies stehen unmittelbar am Objekt; Gruppen legt und ändert das System allein unter einem festen Namenspräfix.
- Die Pflicht-Policy verbietet der technischen Identität ihre eigene Entity über Kennung und Namen.
- Der Betreiber stellt sicher, dass keine von ihr änderbare Gruppe eine nicht gelistete Policy trägt oder in einer
  privilegierten Gruppe hängt und dass keine Policy Rechte aus den `metadata` einer Entity ableitet.
- Trägt ein Objekt eine nicht gelistete Policy, scheitert auch der Entzug; das System meldet ihn nie als ausgeführt.

Diese Änderungen an `spec/`, auch an Zusagen, gehören zu diesem Slice.

**Entschieden (2026-11-30, Nutzer)** — je Befund der Berichte:

| Befund | Entscheidung |
|---|---|
| 015 H-1 | Entzug und Deaktivieren laufen immer, auch wenn ein anderer Teil des Auftrags scheitert. |
| 015 H-2 | Änderungen je gemeinsamem Zielobjekt laufen nacheinander. |
| 015 H-3 | Betreiberpflicht: Das Verzeichnis zieht Verweise nach (`refint`); sonst eigener Connector. |
| 015 H-5 | Feste Ausschlussliste je Ziel für Status- und rechtewirksame Felder. |
| 015 H-7 | Als Grenze der Zusage nennen: Ein entfernter Eintrag kann beim Zurückschreiben zurückkehren. |
| 016 H-4 | Ein Befund ohne CVSS-3.1-Wert blockiert bis zur Bewertung oder Ausnahme. |
| 016 H-5 | Eine Disposition ist eine befristete Ausnahme des Security Owners. |
| 016 H-6 | Genehmigungen sind durch eine Signatur mit eigenem Vertrauensanker nachgewiesen. |
| 016 H-8 | Herkunft und Unversehrtheit des Advisory-Snapshots werden geprüft. |
| 016 H-9 | Nach der Veröffentlichung werden die Dateien gegen das Release-Manifest geprüft. |
| 016 H-10 | Die Verträglichkeit der Modulversionen wird beim Start geprüft. |
| 017 H-1 | Mittlere Schwere braucht eine Ausnahme; Messmethode des Lastenhefts anpassen. |

Der Befund 015 H-8 ist mit der Vault-Variante N entschieden. 014 H-4 führt `slice-009`, 016 H-12 `slice-005`;
016 H-13 und 017 H-2 haben dieselbe Ursache.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Jedes HIGH der vier Berichte ist behoben oder führt einen Slice in `open/`.
- [ ] Die Vault-Variante N ist in `spec/` eingearbeitet.
- [ ] Der Bericht der Nachschau allein der behobenen Findings liegt unter `docs/reviews/`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`, falls eine Korrektur ein dort beschriebenes Verhalten berührt.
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
| `spec/` | update | allein die HIGH der Berichte und die Vault-Variante |
| `docs/plan/adr/`, `docs/user/` | update | soweit eine Korrektur sie berührt |
| `docs/reviews/<Datum>-slice-031-nachschau.md` | neu | Nachschau |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-014` bis `slice-017` liegen in `done/`.

**Budget:** die zweite Hälfte der Budgets aus `slice-014` bis `slice-017`; nach der Nachschau wird nichts mehr
korrigiert.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die HIGH übersteigen, was eine Korrektur trägt.
- `in-progress` → `open` (blockiert — Carveout?): Ein HIGH verlangt eine Entscheidung des Nutzers, die nicht vorliegt.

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

- Eine Korrektur öffnet eine neue Lücke, die nach der Nachschau nicht mehr behoben wird. — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` (2×).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
