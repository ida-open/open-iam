# Slice slice-077-sicht-verlinkung-der-kennungen: Kennungen der Sicht verlinken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** —

**Berührte Spec-Stellen:** `spec/architecture.md` im Ganzen; die Abschnitte der Spezifikation, auf die ihre Nennungen
zeigen; `SPEC-023` als Stand des Doku-Gates (nicht geändert).

**Verantwortlich:** open-iam-w2 (Agent), Zweig `slice-077`

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** In der Sicht führt jede `SPEC-*`- und `ARC-*`-Nennung außerhalb der Diagramme als Link zu ihrer
Definition, und ein einmaliger Lauf belegt, dass jeder dieser Links auflöst.

**Herkunft:** Gegenstand von `slice-025`. Er ging an `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie`
und von dort weiter an diesen Slice (dort §3, Herkunft der Liefer-Punkte); der Vorgänger liefert die Diagramme.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet.
- Die Verlinkung innerhalb von `spec/specification.md` — der Diff träfe jeden laufenden Review-Slice.
- Kennungen in Mermaid-Diagrammen — sie tragen keine Links.
- Inhaltliche Änderungen an der Sicht — anderer Vorgang.
- Eine Prüfung der Auflösung im Doku-Gate, also eine neue Regel in `.d-check.yml` — `SPEC-023` legt fest, dass
  `make docs-check` die Auflösung von `SPEC-*`- und `ARC-*`-Kennungen nicht prüft; die Regel machte die Zeile falsch,
  wäre eine neue Fehlerklasse des Gates und braucht eine eigene Entscheidung samt Änderung der Spezifikation. Die
  Closure-Notiz legt dafür einen Slice an oder begründet, warum keinen (§7, Folge-Slices).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Spezifikations-Kennungen.** Jede `SPEC-*`-Nennung der Sicht außerhalb der Diagramme ist auf ihren Abschnitt
  der Spezifikation verlinkt, und unter jedem Diagramm stehen die Abschnitte, die es zeigt, als Links.
- [ ] **Sicht-Kennungen.** Jede `ARC-*`-Definition der Sicht hat eine Sprungmarke, und jede Nennung außerhalb der
  Diagramme verlinkt sie.
- [ ] **Auflösung der Links.** Ein einmaliger Lauf (§3) belegt, dass jeder neue Link auf eine vorhandene Datei und einen
  vorhandenen Anker zeigt; die Closure-Notiz nennt Zahl der Links und Zahl der Befunde.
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
| `spec/architecture.md` | update | Links der Nennungen und Sprungmarken der `ARC-*`-Definitionen |

Kein Code, keine Testdatei; geprüft wird mit `make gates` und dem einmaligen Lauf.

- Werkzeug: Ein Einmal-Skript des Laufs aus `bash`, `awk`, `grep` und `sed` setzt Links und Sprungmarken und prüft sie;
  alle vier stehen in `tools/repo/environment-inventory.txt`. Es wird nicht eingecheckt, und `tools/repo/` bekommt keine
  Datei; ein eingecheckter Helfer bekäme Pin oder Prüfform (`AGENTS.md` §3.1).
- Prüfung der Auflösung (einmaliger Lauf, kein Gate): Zu jedem neuen Link wird die Zieldatei gelesen und der Anker mit
  der Überschrift oder Sprungmarke verglichen, auf die er zeigt. Für die Spezifikation geschieht das ohne Änderung an
  ihr und ohne Regel in `.d-check.yml`; die Zahlen stehen in der Closure-Notiz, das Skript nicht.
- Vor dem Umbau wird gezählt, ob das Zeilenlängen-Gate Linkziele mitzählt (§6).
- Die Verlinkung läuft erst, wenn die Diagramme von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie`
  stehen: Der Lauf erfasst sie samt ihren Verweisen. Kennungen in Diagrammen tragen keine Links; die Folge-Slices
  `slice-088` bis `slice-093` ändern Diagramme und ändern die Verlinkung damit nicht.
- Gebaut (Stand des Laufs, Abweichungen vom Plan fett):
  - **Abweichung:** Form: Inline-Links `[SPEC-054](specification.md#…)` und `[`ARC-103`](#arc-103)`; Referenz-Links sind
    nicht nötig, weil `linelength` ein Wort über der Grenze ausnimmt und längere Zeilen an Leerzeichen außerhalb von
    Linktext und Inline-Code umbrochen sind (Text unverändert; zwei Zeilen tragen ein Wort über 120 Zeichen).
    Inline-Links prüft `anchors` mit, Referenz-Definitionen nicht.
  - Anker der Spezifikation: Überschrift-Anker der `### SPEC-<NNN> — …`; 13 Kennungen führt die Spezifikation nur als
    Tabellenzeile, ihr Link zeigt auf den Abschnitt, der die Zeile trägt (Anker: `#3-defaults-und-konstanten`,
    `#4-fehler-codes-und-logging-felder`, `#6-externe-verträge`, `#7-festlegungen-der-harness-werkzeuge`).
  - **Abweichung:** Sprungmarken: `<a id="arc-<NNN>"></a>` in der ID-Zelle der Tabellen mit Kopf „ID“ (99) und als
    eigene Zeile samt Leerzeile vor `### ARC-041` bis `### ARC-048` und `### ARC-069` (9), die keine Tabellenzeile
    führen; vor der Überschrift, weil ein Anker in der Überschrift deren Slug für `d-check` ändert und die Links der
    ADRs bräche.
  - **Abweichung:** Inline-Code, das mehr als die Kennung trägt (zwei Pfeilketten, vier Nennungen), bleibt ohne Link;
    `ARC-020`, `ARC-021`, `ARC-065`, `ARC-068` sind laut Sicht nicht vergeben und bleiben ohne Link.
  - **Abweichung:** Unter einem Diagramm, dessen folgender Text keinen `SPEC-*`-Link trägt, steht eine Zeile
    „Spezifikation zum Diagramm:“ (20 Diagramme; 24 tragen die Links im Text darunter). 15 Zeilen nennen die
    `SPEC-*` des Textes davor im selben Abschnitt; fünf nennen den Abschnitt nach dem Inhalt des Diagramms: der
    Datenfluss `SPEC-112` (`SPEC-115` nicht: seine Flüsse DF-12 bis DF-16 und DF-25 zeigt das Diagramm nicht), der
    Lebenszyklus-Fluss `SPEC-224`, `SPEC-225`, `SPEC-226`, Zustandsmaschine und Sequenz der Zugriffsanfrage
    `SPEC-310`, `SPEC-425`, die Publikations- und Testgrenze `SPEC-102` (`SPEC-103`, `SPEC-104` nicht: das Diagramm
    zeigt weder Verzeichnis noch Prüfung). Ein Diagramm, die Parität der Kompositionen (Z. 805), nennt keinen
    Abschnitt der Spezifikation; eine Zuordnung ist nicht erfunden.
  - Zählregel des Umfangs: Die Datei wächst von 2500 auf 2814 Zeilen (+314). Davon sind 20 Leerzeilen und 75 Zeilen die
    Absätze unter den Diagrammen, 18 Zeilen die neun Sprungmarken samt Leerzeile vor Überschriften; die übrigen +201
    sind der Zuwachs durch Umbruch der Prosa. Wie viele Zeilen einzeln umbrochen wurden, hält der Plan nicht fest.
  - Grenze der Prüfung: Benennt die Spezifikation eine Überschrift `### SPEC-<NNN> — …` um, macht `make docs-check` die
    Sicht rot, solange sie den alten Anker trägt (`anchors`). Ein Anker, der zu einem anderen vorhandenen Abschnitt
    gehört, bleibt grün: ein Tippfehler im Slug, der einen anderen Abschnitt trifft, oder eine der 13
    Tabellen-Kennungen, die in einen anderen Abschnitt wandert. Die Zuordnung Kennung → Abschnitt prüft allein der
    Einmal-Lauf.
  - Einmal-Lauf: Skripte (Verlinkung, Prüfung) liegen im Scratchpad des Laufs, nicht im Repo.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` liegt in
`done/`; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zeilenlänge der Sicht lässt sich mit Links nicht
  einhalten; der Diff ist nicht in *einer* Review-Sitzung prüfbar. Der Schnitt dann nach Abschnitten der Sicht.
- `in-progress` → `open` (blockiert — Carveout?): Eine Nennung löst nicht auf, weil die Spezifikation ihre Kennung nicht
  führt; das Gate verlangt eine Änderung, die eine Entscheidung braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag und unter
Folge-Slices die Entscheidung über eine Prüfung der Auflösung im Doku-Gate.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Zeilenlängen-Gate zählt Linkziele mit; das ist vor dem Umbau zu prüfen. — **Ausgang:** bei Closure.
- Die Verlinkung betrifft rund 590 Zeilen der Sicht; der Diff ist mechanisch, aber groß. — **Ausgang:** bei Closure; die
  Rückführung in §4 benennt den Schnitt.
- Ein Link zeigt auf einen Anker, den die Spezifikation später ändert: Die Umbenennung einer
  `### SPEC-<NNN> — …`-Überschrift macht `make docs-check` rot, solange die Sicht den alten Anker trägt; ein Anker, der
  zu einem anderen vorhandenen Abschnitt gehört (Tippfehler im Slug, eine Tabellen-Kennung, die in einen anderen
  Abschnitt wandert), bleibt grün (`SPEC-023`, Grenze in §3). — **Ausgang:** bei Closure.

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
- **Was ging anders als geplant:** offen bis zur Closure. Zahlen des Einmal-Laufs auf dem Stand nach Review F-1: 1276
  Links, davon 1 vorher vorhanden: 1275 neue (642 SPEC, 634 ARC; 1201 im Text, 74
  unter Diagrammen) auf 296 verschiedene Kennungen, 108 Sprungmarken, 0 Befunde; Abweichungen siehe §3.
  Zuordnungsprobe: Mutation zweier Anker auf andere vorhandene Abschnitte: `make docs-check` grün, Einmal-Lauf rot (2
  Befunde); Grenze der Prüfung in §3 und §6.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure; muss die Entscheidung über eine Prüfung der Auflösung im Doku-Gate nennen.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Treffer `BEO-ALL/umschnitt-verliert-entschiedenes` (1×): Dieser
Slice entsteht durch den Abschnitt einer Übernahme. Die Tabelle *Herkunft der Liefer-Punkte* in §3 von
`slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` führt die drei Zeilen von `slice-025` hierher; ein
Verlust zeigt sich dort. Die Closure trägt das Ergebnis ins Register ein.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
