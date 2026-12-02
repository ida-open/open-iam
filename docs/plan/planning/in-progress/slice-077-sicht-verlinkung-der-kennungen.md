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

- [x] **Spezifikations-Kennungen.** Jede `SPEC-*`-Nennung der Sicht außerhalb der Diagramme ist auf ihren Abschnitt
  der Spezifikation verlinkt, und unter jedem Diagramm stehen die Abschnitte, die es zeigt, als Links.
- [x] **Sicht-Kennungen.** Jede `ARC-*`-Definition der Sicht hat eine Sprungmarke, und jede Nennung außerhalb der
  Diagramme verlinkt sie.
- [x] **Auflösung der Links.** Ein einmaliger Lauf (§3) belegt, dass jeder neue Link auf eine vorhandene Datei und einen
  vorhandenen Anker zeigt; die Closure-Notiz nennt Zahl der Links und Zahl der Befunde.
- [x] `make gates` grün — Verifikation (`docs/reviews/2026-12-02-slice-077-verifikation.md`), Stand `35ac9fe`.
- [x] Review durchgeführt, Report unter `docs/reviews/2026-12-02-slice-077.md` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/` — entfällt in der Sache: Der Diff berührt allein die Sicht in `spec/`, keinen
  öffentlichen Vertrag und keine Anwenderdoku (Verifikation, Zeile 11).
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

- **Was hat funktioniert:** Der Einmal-Lauf belegte die Zuordnung, die das Gate nicht hält: 623 SPEC-Links auf
  `### SPEC-<NNN> — …` tragen den Anker der eigenen Kennung, die 18 Links auf 13 Tabellen-Kennungen zeigen auf den
  Abschnitt, der die Zeile führt. Die Mutationsprobe (zwei Anker auf andere vorhandene Abschnitte: Gate grün, Lauf rot)
  machte die Grenze der Prüfung messbar, bevor sie in §3 und §6 stand. Die Verifikation (w3) zählte unabhängig: 1276
  Links, 108 Sprungmarken, 45 Mermaid-Blöcke byte-gleich, Text nach Entfernen der Links wortgleich (25231 Wörter).
  `make gates` lief auf `35ac9fe` grün, `make docs-check` ohne Befund.
- **Was ging anders als geplant:** Zahlen des Einmal-Laufs auf dem Stand nach Review F-1: 1276 Links, davon 1 vorher
  vorhanden: 1275 neue (642 SPEC, 634 ARC; 1201 im Text, 74 unter Diagrammen) auf 296 verschiedene Kennungen, 108
  Sprungmarken, 0 Befunde; Abweichungen siehe §3. Zuordnungsprobe: Mutation zweier Anker auf andere vorhandene
  Abschnitte: `make docs-check` grün, Einmal-Lauf rot (2 Befunde). (1) Review F-1 (MEDIUM): Der Plan führte sechs
  Diagramme ohne Abschnitt der Spezifikation und ordnete nach der Überschriftsebene; für fünf nannte der umschließende
  Abschnitt die `SPEC-*`, nachgezogen; ein Diagramm (Parität der Kompositionen) bleibt ohne Zuordnung, sie ist nicht
  erfunden. (2) F-2 (MEDIUM): Das Gate hält die Existenz eines Ankers, nicht seine Zuordnung; §3 und §6 nennen die
  Grenze. (3) F-3 (LOW) und V-1 (LOW): Zahlen des Plans ohne Lauf („632 Umbrüche“; 69 statt 75 Zeilen), durch die
  Zählregel ersetzt und gegen den Diff gezählt (+314 = 20 + 75 + 18 + 201). Review: 0 HIGH, 2 MEDIUM, 1 LOW, 2 INFO;
  Verifikation: 0 HIGH, 0 MEDIUM, 1 LOW, 2 INFO.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke, ohne Sensor, und eine geschärfte Regel für künftige Pläne.
  1. Das Doku-Gate hält, dass ein Link der Sicht auf einen vorhandenen Anker zeigt, nicht dass der Anker zur Kennung
     des Linktexts gehört; `SPEC-023` schließt die Auflösung von `SPEC-*`- und `ARC-*`-Kennungen aus. Zusage
     (Architektur-Review und Durchsetzung):
     [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln);
     Träger der Zuordnung ist der Reviewer, Zielort die Grenze in §3 und §6 dieses Plans; ein Träger im Gate ist
     nicht beschlossen (siehe Folge-Slices).
  2. Geschärfte Regel für künftige Pläne: Eine Verlinkung, die das Gate nur auf Existenz prüft, bekommt den Einmal-Lauf
     mit Zuordnung (Slug beginnt mit der Kennung, Tabellen-Kennung im Abschnitt) samt Mutationsprobe, und der Plan nennt
     die Grenze, bevor ein Review sie findet. Ein Plan ordnet Diagramme nach ihrem Gegenstand zu, nicht nach der
     Überschriftsebene (F-1). Das Register führt die zweite Hälfte, noch nicht verkörpert, als
     [`BEO-ALL/zuordnung-nach-position-statt-gegenstand`](../observations/BEO-ALL/zuordnung-nach-position-statt-gegenstand/observation.md)
     (1×).
- **Beobachtungs-Register (`../observations/`):** Neues Verzeichnis
  [`BEO-ALL/zuordnung-nach-position-statt-gegenstand`](../observations/BEO-ALL/zuordnung-nach-position-statt-gegenstand/observation.md)
  (F-1, 1×, offen). Weitere `evidence/slice-077.md` in
  [`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/observation.md)
  (F-2: Gate sagt Auflösung zu, hält Existenz; verkörpert) und in
  [`BEO-ALL/bestandszahl-ohne-pruefung`](../observations/BEO-ALL/bestandszahl-ohne-pruefung/observation.md)
  (F-3, V-1; verkörpert, jetzt 4×: Die Regel nennt Target- und Sensor-Zeilen, die Zahlen standen hier im Plan; für den
  Lese-Schritt der nächsten Welle-Closure: Ob der Zielort auf Pläne zu erweitern ist, entscheidet sie, nicht dieser
  Slice). Zu
  [`BEO-ALL/umschnitt-verliert-entschiedenes`](../observations/BEO-ALL/umschnitt-verliert-entschiedenes/observation.md):
  Der Verifier prüfte die drei Liefer-Punkte von `slice-025` gegen §2 (Herkunftstabelle in `slice-076` §3) und fand
  keinen Verlust; der Slice führt kein Wiederauftreten, deshalb keine Datei `evidence/slice-077.md` dort; der Stand
  bleibt `offen` (2×). Kein Zähler gesetzt; keine Klasse erreicht mit diesem Slice erstmals 3×, ein neuer Lese-Schritt
  entfällt.
- **Folge-Slices:** Keiner. Entscheidung über eine Prüfung der Auflösung im Doku-Gate: kein Slice, weil der Gegenstand
  keine Lieferung ist, sondern eine Entscheidung. `SPEC-023` legt fest, dass `make docs-check` die Auflösung von
  `SPEC-*`- und `ARC-*`-Kennungen nicht prüft; `anchors` hält allein, dass der Anker eines Inline-Links existiert, und
  macht die Umbenennung einer Überschrift rot. Eine Prüfung der Zuordnung (Slug gehört zur Kennung) wäre eine neue
  Fehlerklasse des Gates und braucht eine ADR samt Änderung von `SPEC-023`, bevor ein Slice sie baut. Der Bedarf ist
  klein: Die Fehlzuordnung entsteht nur bei einer Änderung von Sicht oder Spezifikation, und beide gehen durch Review;
  geprüft ist, dass in `open/` und `next/` kein Slice diesen Gegenstand trägt (`slice-088` bis `slice-093` und
  `slice-105` ändern Diagramme, nicht das Gate). Auflösungs-Trigger der Entscheidung: Ein Review oder eine
  Verifikation findet eine Fehlzuordnung eines Links der Sicht, die der Lauf davor nicht fand; dann ist die ADR zu
  schreiben.
- **Risiken aus §6:** (1) Das Zeilenlängen-Gate zählt Linkziele mit: eingetreten. Zeilen mit Inline-Link überschritten
  die Grenze und wurden an Leerzeichen außerhalb von Linktext und Inline-Code umbrochen (201 netto neue Zeilen, §3);
  `make docs-check` grün, die Zahl der Zeilen vor dem Umbau liegt nicht vor. (2) Der Diff ist groß: entfallen — Review
  und Verifikation prüften je in einer Sitzung, die Textgleichheit ist mechanisch belegt, die Rückführung aus §4 trat
  nicht ein. (3) Ein Link zeigt auf einen Anker, den die Spezifikation später ändert: weiter offen. Die Umbenennung
  einer Überschrift macht das Gate rot; die Fehlzuordnung und die 13 Tabellen-Kennungen hält allein der Review.
  Register:
  [`BEO-ALL/waechter-zusage-gilt-am-rand-nicht`](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/observation.md);
  Entscheidung und Trigger unter Folge-Slices.
- **Abweichung von §5:** keine. Review konform nach Nachzug der Befunde F-1 bis F-3, Verifikation ohne HIGH und
  MEDIUM, V-1 nachgezogen, `make gates` grün.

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
