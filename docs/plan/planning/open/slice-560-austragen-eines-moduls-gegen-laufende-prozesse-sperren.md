# Slice slice-560: Austragen eines Moduls gegen laufende Prozesse sperren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) (Löschen eines Mandanten),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten);
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7 und
Re-Evaluierungs-Trigger („ein laufender Prozess lässt sich technisch gegen das Austragen sperren“).

**Berührte Spec-Stellen:** `SPEC-428` Nr. 8 a) und b) (Modulverzeichnis, Austragen, Grenze) · `SPEC-446` Nr. 5
(`blf_installation_module`) · `SPEC-301` Nr. 5 b) (Löschlauf eines Mandanten, gelesen).

**Verantwortlich:** Codex (Architect), Zweig slice-560.

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Review CR-Abgleich von
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md), Finding N-3
(`docs/reviews/2026-12-19-slice-558-review-cr-abgleich.md`). `ModuleRegistry.deregister` entfernt den Eintrag eines
Moduls aus `blf_installation_module`, wenn keine seiner Tabellen in irgendeinem Mandanten einen Datensatz führt
(`SPEC-428` Nr. 8 b)). Ob ein anderer laufender Prozess das Modul bindet, prüft der Lauf nicht; gehalten ist das allein
durch die Betreiberanleitung. Schreibt ein solcher Prozess nach der Prüfung, nennt das Verzeichnis das Modul nicht mehr,
und ein Löschlauf ohne das Modul erkennt dessen Daten nicht (fail-open gegen
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

**Ziel:** Das Austragen eines Moduls scheitert technisch, solange ein anderer Prozess mit diesem Modul läuft, und ein
Prozess mit dem Modul schreibt nach dem Austragen nicht, ohne das Modul wieder einzutragen. Der Architect legt den Weg
in `SPEC-428` Nr. 8 fest, als Folge-Entscheidung zu
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7, wenn er die
Entscheidung ändert. Das Review nannte zwei Wege als Vorschlag, nicht bindend: eine geteilte Sperre der Initialisierung
auf der Zeile des Moduls, solange der Prozess läuft; oder eine Frist, seit der keine Initialisierung die Zeile bestätigt
hat. Danach baut der Slice den Weg mit Fall und roter Mutation.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau des Modulverzeichnisses und von `ModuleRegistry.deregister` selbst — sie baut
  [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) nach
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md); dieser Slice
  setzt sie voraus (§4).
- Kein DDL beim Austragen — das Framework führt kein DDL aus (`SPEC-256`); die leeren Tabellen entfernt der Betreiber.
- Keine Änderung am Lastenheft — [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) und
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) tragen die Sperre schon.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung: `SPEC-428` Nr. 8 b) nennt statt der Grenze den Weg, der das Austragen gegen einen laufenden Prozess
      mit dem Modul sperrt, mit Ausgang (`IN_USE` oder eigener Ausgang) und Verhalten eines Prozesses, der nach dem
      Austragen schreiben will; die Zelle in §3 nennt Erwartung für den Bau und rote Mutation. Ändert der Weg
      [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7, liegt
      eine Folge-ADR vor und ist angenommen, bevor Code entsteht.
- [ ] Bau mit Fällen: Austragen bei laufendem Prozess mit dem Modul ändert nichts; nach dessen Ende trägt es aus; ein
      Prozess mit dem Modul, der nach dem Austragen schreibt, trägt es vorher wieder ein oder scheitert. Rot unter
      „Austragen ohne Prüfung laufender Prozesse“.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; kein Zähler wird gesetzt, er folgt aus den Dateien. Keine Beobachtung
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
| `spec/specification.md` | update | `SPEC-428` Nr. 8 b), bei Bedarf `SPEC-446` Nr. 5 (Spalte für Sperre oder Frist) |
| `docs/plan/adr/` | neu, falls der Weg Nr. 7 ändert | Folge-ADR zu Nr. 7 der ADR aus dem Kopf |
| `blf/core/blf-engine` | update | `ModuleRegistry.deregister` und Initialisierung nach der Festlegung |
| Testdatei in `blf/core/blf-engine` | neu / update | Fälle nach §2, rote Mutation „Austragen ohne Prüfung laufender Prozesse“ |

Die Datei-Tabelle schärft der Architect mit der Festlegung, vor `next` → `in-progress`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)
liegt in `done/`; mit ihm stehen
das Modulverzeichnis und `ModuleRegistry.deregister` im Hauptquelltext von `blf/core/blf-engine`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der gewählte Weg verlangt neben `blf-engine` eine Änderung an
  einem Port in `blf-api`; dann gehen Festlegung und Bau in zwei Slices.
- `in-progress` → `open` (blockiert): Die Folge-ADR ist nach ihrem Review nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`SPEC-428` Nr. 8 b) nennt keine Grenze „prüft der Lauf nicht“ mehr, die Fälle nach §2 sind grün und ihre rote Mutation
belegt, der Re-Evaluierungs-Trigger von
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) ist geprüft, und §7
enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine geteilte Sperre je laufendem Prozess hält eine Verbindung für die Laufzeit des Prozesses offen; eine Frist lässt
  ein Fenster, in dem ein Prozess zwischen zwei Bestätigungen schreibt. Die Festlegung nennt, welches Fenster bleibt.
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

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` — 1, offen; die Sperre gegen laufende Prozesse gehört zu dieser Klasse, und
die Festlegung nennt ihren Träger im Vertrag.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
