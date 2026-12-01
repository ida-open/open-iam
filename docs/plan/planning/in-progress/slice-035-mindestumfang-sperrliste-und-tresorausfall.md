# Slice slice-035-mindestumfang-sperrliste-und-tresorausfall: Mindestumfang der Feldsperre und Entzug bei Tresorausfall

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-119`, `SPEC-239`, `SPEC-452`.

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

**Ziel:** Das Lastenheft nennt, welche Felder mindestens gesperrt sind, und der Entzug bei Tresorausfall ist
eindeutig und geprüft.

Befunde N-M-1 und N-M-2 (beide MEDIUM) aus `docs/reviews/2026-11-30-slice-033-und-slice-034-nachschau.md`.

- N-M-1: Die Zusage gilt nur noch für die je Ziel festgelegten Felder; die Liste steht allein in der Spezifikation.
  Auch Kernfelder wie `userPassword` sind im Lastenheft nicht mehr zugesagt. **Entschieden vom Nutzer am
  2026-12-01:** Das Lastenheft nennt die Kernfelder je Zielschema als Mindestumfang.
- N-M-2: Bei nicht verfügbarem Tresor schreibt der Versuch Entzüge, soll aber „ohne Zielwirkung“ zählen; kein
  Pflichtfall prüft das.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die LOW der Nachschau — sie bleiben im Bericht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Das Lastenheft nennt den Mindestumfang der gesperrten Felder, samt Pflichtfall.
- [x] Zustand, Zähler und Pflichtfall des Entzugs bei Tresorausfall sind eindeutig.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/`, falls dort Betroffenes steht.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/`, `docs/plan/adr/`, `docs/user/` | update | Mindestumfang, Zählung, Pflichtfälle |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Entscheidung zu N-M-1 liegt vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zählung verlangt neue Zustände des Auftrags.
- `in-progress` → `open` (blockiert — Carveout?): Der Nutzer entscheidet N-M-1 nicht.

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

- Bis dahin kann eine Fortschreibung der Spezifikation Kernfelder freigeben, ohne das Lastenheft zu ändern. —
  **Ausgang:** entfallen: Das Lastenheft nennt die Kernfelder als Mindestumfang.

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

- **Was hat funktioniert:** Eine Entscheidung des Nutzers, ein Lauf, ein Review, eine Nachschau.
- **Was ging anders als geplant:** Eine Vorgabe der ausführenden Session (kein Quarantäne-Ausgang beim reinen Entzug
  trotz ausgefallenem Tresor) führte zu einem Erfolg ohne Vergleich (N-H-1 der Nachschau). Die Regel ist
  zurückgenommen und durch „nie `VERIFIED`“ ersetzt; diese letzte Änderung ist nicht reviewt.
- **Zusagen:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)
  führt eine neue, enge Ausnahme (Entzug, der ohne das Zusatzwissen nicht möglich ist); die
  Kernfelder je Ziel sind zugesagt, `BYPASSRLS` und `REPLICATION` eingeschlossen.
- **Reviews:** `docs/reviews/2026-12-01-slice-035.md`, `docs/reviews/2026-12-01-slice-035-nachschau.md`. Ein eigener
  Verifikationslauf fand nicht statt.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Bei nicht auswertbarer Policy zählt ein Auftrag nach ausgeführtem
  Entzug weder als Versuch noch als Wiederholung (Bericht des Bearbeiters, nicht geprüft).
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-035.md` ergänzt in
  `BEO-ALL/korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine.
- **Risiken aus §6:** entfallen, siehe §6.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
