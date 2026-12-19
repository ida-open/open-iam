# Slice slice-570: Abweichungen zwischen Fällen und Festlegungen von `blf-security` angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-222` Nr. 2 c) · `SPEC-440` Nr. 6 d) · `SPEC-314` Nr. 4 c) · `SPEC-382` Nr. 1 b) und
Nr. 2 f) · `SPEC-128`.

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)).
**Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Nummern **9 bis 12** der Liste in §1 von
[slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
(Festlegungen F58 bis F61 in
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3), geschnitten bei der
Einsortierung am 2026-12-19 (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 448b). Frage, Lesarten und
Festlegung stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Hauptcode und Fälle von `blf-security` stimmen mit F58 (Long-Darstellung der Prüfpunkte), F59 (I-JSON-Werte,
Kettengeltungsraum, `before`/`after` des Audits), F60 (Feldwerte des Abbruchs im Log) und F61 (werfender Handler des
Loggers) überein; je Nummer trägt der Fall den Tag der festgelegten Stelle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Nummern —
  [slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  (Nr. 2, 4, 13, 14, 15, 18) und
  [slice-571](slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md) (Nr. 1, 3, 5 bis 8, 16, 17, 19 bis 21).
- Keine Fälle über die hinaus, die die Festlegung je Nummer nennt, und keine Änderung der Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Angleichung: Hauptcode und Fälle von `blf-security` stimmen für Nr. 9 bis 12 mit F58 bis F61 überein; je Nummer
      trägt der Fall den Tag der festgelegten Stelle; eine Mutation je geänderter Reaktion wird in einem eigenen
      Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [ ] Tags: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5).
- [ ] `make gates` grün; die Stempel sind committet. `make stempel-check` nennt keine Integrations- oder
      Generator-Einheit ohne gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a));
      ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Festlegungen F58 bis F61 stehen |
| `blf/core/blf-security/src/test/` (`AuditCheckpointSignaturesTest`, `ChainedAuditWriterTest`, `SecurityTest`) | update | die Fälle der Nummern 9 bis 12, ihre KDocs und Tags |
| `blf/core/blf-security/src/main/` | update | Hauptcode nach der Spalte „Erwartung für den Bau“ von F58 bis F61; vor dem Code nennt §3 je Nummer die Datei |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

Vor `next → in-progress` nennt §3 je Nummer die Zustandsmatrix aus dem Wortlaut der Festlegung (etwa Nr. 12: Handler
wirft · wirft nicht × Ausgang des Befehls) mit Erwartung und Mutation je Zelle und die Satztabelle der zitierten
Stellen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): kein Slice in `in-progress/` ändert Haupt- oder Testquelltext von `blf-security`
(Ort: die Pläne in `in-progress/`). Die Festlegungen stehen seit
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) auf `main`; dieser Slice
teilt keine Datei mit
[slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md) oder
[slice-571](slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung an einem Port in `blf-api` nach sich; sie geht in
  einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des
  Lastenhefts verlangt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der Nummern 9 bis 12 hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist
grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Festlegung ändert das Ist des Hauptcodes von `blf-security`; dann ändern sich die Stempel jeder Einheit, die das
  Modul im Klassenpfad nennt. — **Ausgang:** bei Closure.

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

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
