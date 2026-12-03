# Slice slice-091-sicht-zustaende-der-laeufe: Zustände der Läufe in der Sicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

**Berührte Spec-Stellen:** `SPEC-359` Nr. 2, Nr. 3 und Nr. 4 · `SPEC-360` · `SPEC-363` Nr. 2, Nr. 8 und Nr. 9 ·
`SPEC-357` Nr. 4 · `SPEC-356` Nr. 6 · `SPEC-368` · `SPEC-408` Nr. 7 d) · `SPEC-241` Nr. 2 · `QUE-E2E-007` ·
`QUE-E2E-008` · `QUE-E2E-010` · `BES-E2E-004` · `BES-E2E-009` · `POL-E2E-055` · `POL-E2E-056` ·
`PSEUDO-E2E-009` · `ARC-093` · `ARC-095` · `ARC-096` · `ARC-061`

**Verantwortlich:** w1 (Zweig slice-091)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustände der Läufe, die ein Worker führt: Lauf einer führenden Quelle, Lauf der
Bestandsaufnahme, Neuableitung nach einer Zielfreigabe mit ihren Fehleinträgen und Lauf der Pseudonymisierung; die
Verweise nennen die Abschnitte, die sie festlegen.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke; die Sicht führt für diesen Gegenstand kein Diagramm.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` über je einen Satz zu einer Lücke der Zustände samt Pflichtfall hinaus —
  die Sicht ist abgeleitet; wo die Spezifikation eine Verhaltensentscheidung offen lässt, steht das als Lücke im Plan
  und führt zu einem eigenen Slice, nicht in das Diagramm.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen — Gegenstand von `slice-077-sicht-verlinkung-der-kennungen`; die
  Prosa unter den neuen Diagrammen folgt der dort gesetzten Form.
- Zustandsmaschinen und Abläufe, die dieser Slice nicht nennt — sie stehen im Abgleich von
  `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` und tragen je einen eigenen Slice.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Quelle und Bestand.** Zustandsdiagramme des Laufs einer Quelle (`ARC-093`, `SPEC-359`, `SPEC-360`) und der
  Bestandsaufnahme (`ARC-095`, `SPEC-363`).
- [x] **Neuableitung.** Zwei Zustandsdiagramme, Neuableitung und Fehleintrag (`ARC-096`, `SPEC-408`).
- [x] **Pseudonymisierung.** Ein Zustandsdiagramm des Laufs der Pseudonymisierung (`ARC-061`, `SPEC-241`) mit
  `PENDING`, `RUNNING`, `COMPLETED` und `QUARANTINED`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/` — berichtigt in `138432fe`, Begründung in §7.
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
| `spec/architecture.md` | update | Zustandsdiagramme der Läufe samt Verweisen auf die Abschnitte |
| `spec/specification.md` | update | Anfangszustand der fünf Maschinen, Ziel entfernt während der Bestandsaufnahme, Probelauf zählt nicht als Lauf: je ein Satz, dazu Pflichtfälle |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

**Stand der Umsetzung:** Fünf Zustandsdiagramme stehen in `spec/architecture.md`, je im Abschnitt ihrer Komponente: der
Lauf einer Quelle in Führende Quellen (nach dem Diagramm des Vorschlags), die Bestandsaufnahme in Bestandsaufnahme und
Zielkonfiguration (nach Punkt d, vor dem Ablauf der Zielkonfiguration), die Neuableitung und ihr Fehleintrag im selben
Abschnitt (nach dem Diagramm der Änderung der Zielkonfiguration) und der Lauf der Pseudonymisierung in Pseudonymisierung
(nach dem Diagramm der Rückführung). Der Frische-Marker `Letzte Änderung` steht auf `2026-12-03`. Die Prosa unter jedem
Diagramm verlinkt die Abschnitte in der Form von `slice-077`. Plan-Änderung gegenüber dem Stand beim Anspruch: Die
Spezifikation trägt je einen Satz zu den Lücken 1 bis 8, und die Pflichtfälle tragen die Aussage im Aufbau und im Orakel
(Lücke 6 in `BES-E2E-009`, Lücke 7 in `QUE-E2E-007`, `QUE-E2E-008` und
`QUE-E2E-010`, Lücke 8 in `POL-E2E-055`); ein Folge-Slice entfällt; die Beauftragung des
Operators nennt das Schließen dieser Lücken in der Spezifikation, und §1 ist entsprechend gefasst. Das Diagramm der
Bestandsaufnahme trägt die Kante von `RUNNING` nach `FAILED` beim Entfernen des Ziels. Die Neuableitung und ihr
Fehleintrag stehen als zwei Diagramme unter einer Überschrift, weil ein `[*]` je Rahmen nur eine Maschine trägt.
Kennung `slice-130`: Entwurf entfallen, nicht neu vergeben; die Betreffzeilen zweier Commits nennen sie.

Kanten und ihre Stütze in der Spezifikation:

- Lauf einer Quelle (`ARC-093`): `[*] → RUNNING` nach `SPEC-359` Nr. 2 (Lücke 1); `RUNNING → HELD` nach `SPEC-360` Nr. 5
  mit den Gründen aus Nr. 4; `RUNNING → APPLYING` nach `SPEC-360` Nr. 3 d) (die Transaktion setzt „auf `HELD` oder
  `APPLYING`“) und `SPEC-359` Nr. 7; `RUNNING → PROBED` nach `SPEC-359` Nr. 9, ein Probelauf endet nicht in `HELD`;
  `RUNNING → FAILED` nach Nr. 5 a); `HELD → APPLYING` nach `SPEC-360` Nr. 7 und Nr. 7 a); `HELD → EXPIRED` mit
  `HOLD_PERIOD` nach `SPEC-360` Nr. 8, `DATA_DELETED` nach Nr. 10, `SOURCE_REMOVED` nach `SPEC-356` Nr. 6, `RESTORE`
  nach `SPEC-366` Nr. 8 (dort auch `RUNNING` und `APPLYING`); `HELD → SUPERSEDED` nach `SPEC-359` Nr. 3 für einen
  angeforderten Lauf, nicht für einen Probelauf (Nr. 9); `APPLYING → APPLIED` und `APPLYING → FAILED` nach Nr. 8.
  Kein Übergang aus den fünf Endzuständen: keine der gelesenen Nummern nennt einen.
- Bestandsaufnahme (`ARC-095`): `[*] → RUNNING` nach `SPEC-363` Nr. 2 (Lücke 2); `COMPLETED` nach Nr. 8, `FAILED`
  nach Nr. 3, für einen Lauf in `RUNNING` nach `SPEC-366` Nr. 8 (Restore; die Kante nennt keinen Code, die Nummer
  nennt keinen) und beim Entfernen des Ziels nach `SPEC-357` Nr. 4 d) (Lücke 6).
- Neuableitung (`ARC-096`): `[*] → RUNNING` nach `SPEC-408` Nr. 7 d) (Lücke 3); `COMPLETED` und `INCOMPLETE` nach (6);
  `INCOMPLETE → RUNNING` durch `resumeDerivation` nach (6); `SUPERSEDED` aus `RUNNING` und `INCOMPLETE` nach (4) mit
  den drei Auslösern; „bei `AUTO_ADOPT` das Ausschalten, auch durch einen Restore“ gilt für die Neuableitung der Art
  `AUTO_ADOPT`, ausgeschrieben in `SPEC-408` Nr. 7 d) (4) („Das Ausschalten betrifft nur die Art `AUTO_ADOPT`“).
- Fehleintrag (`ARC-096`): `[*] → PENDING` nach (5) (Lücke 4); `PENDING → QUARANTINED` nach `MAX_RECALC_ATTEMPTS` (5);
  `QUARANTINED → PENDING` durch `resumeDerivation` (6), ausgenommen die Fehleinträge der eigenen Person; Entfallen mit
  dem Erfolg (5) und mit `SUPERSEDED` (4).
- Lauf der Pseudonymisierung (`ARC-061`): `[*] → PENDING` und die Übernahme der Übergänge von `SPEC-004` b) bis f) nach
  `SPEC-241` Nr. 2 (Lücke 5); `RUNNING → PENDING` ohne Versuch nach `SPEC-241` Nr. 2 b), wenn kein gebraucht erfasster
  Schlüssel fehlt; `QUARANTINED → PENDING` nach `SPEC-484` Nr. 4. Lesart: `PENDING → QUARANTINED` und `RUNNING →
  COMPLETED` stehen in `SPEC-004` e) und c), und `SPEC-241` Nr. 2 verweist dafür; sie sind nicht in `SPEC-241` selbst
  ausgeschrieben.

Lücken der Spezifikation (nicht Diagramminhalt):

1. `SPEC-359` nannte den Zustand nicht, in dem ein Lauf einer Quelle entsteht: in der Spezifikation geschlossen
   (Nr. 2, „in `RUNNING`, gleich welcher `kind`“). Folge: Ein Probelauf ist in der Planung `RUNNING`; ob er dann ein
   Lauf im Sinn von Nr. 3 ist, ist Lücke 7.
2. `SPEC-363` nannte den Zustand nicht, in dem eine Bestandsaufnahme entsteht: in der Spezifikation geschlossen (Nr. 2).
3. `SPEC-408` Nr. 7 d) nannte den Zustand nicht, in dem eine Neuableitung entsteht: in der Spezifikation geschlossen.
4. `SPEC-408` Nr. 7 d) (5) nannte den Zustand nicht, in dem ein Fehleintrag entsteht: in der Spezifikation geschlossen.
5. `SPEC-241` Nr. 2 nannte den Zustand nicht, in dem ein Lauf der Pseudonymisierung entsteht, und nicht, wie sich
   `RUNNING` zu `IN_PROGRESS` der Übergänge verhält: in der Spezifikation geschlossen.
6. In der Spezifikation geschlossen (`SPEC-357` Nr. 4 d), `SPEC-363` Nr. 8 und Nr. 9): Entfernt der Betreiber das Ziel,
   wird ein Lauf der Bestandsaufnahme in `RUNNING` in derselben Transaktion `FAILED` mit `INVENTORY_FAILED` und
   `failureReason` `TARGET_REMOVED`; ein später fertig werdender Lauf schreibt keinen Bericht, weil der Übergang nach
   `COMPLETED` nur aus `RUNNING` unter der `version` des Laufs geschieht. Das Diagramm zeichnet die Kante.
7. In der Spezifikation geschlossen (`SPEC-359` Nr. 3 und Nr. 4): Ein Probelauf zählt nicht als Lauf, wie
   [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) („ein
   Probelauf zählt nicht“) und f) („ohne Wirkung“) es sagen. Er blockiert weder einen angeforderten Lauf noch die
   Freigabe noch den Zeitplan und läuft ohne Wirkung neben einem Lauf; `SOURCE_RUN_ACTIVE` gilt nur für einen zweiten
   `requestRun` und für das Entfernen der Quelle neben einem Lauf, der kein Probelauf ist (`SPEC-356` Nr. 6); ein
   Probelauf in `RUNNING` endet beim Entfernen ohne Ergebnis und ohne Wirkung. Er führt keine Lease in
   `iam_source_state` und sperrt den Quellenstand nicht. Die frühere Entscheidung „Probelauf ist ein Lauf“ ist
   zurückgenommen.
8. In der Spezifikation geschlossen (`SPEC-408` Nr. 7 d) (4)): Das Ausschalten der Erstübernahme betrifft nur die
   Neuableitung der Art `AUTO_ADOPT`; eine der Art `MAPPING` setzt es nicht ab. Pflichtfall: `POL-E2E-055`.

Gelesen wurden `SPEC-359` Nr. 1 bis Nr. 10, `SPEC-360` Nr. 1 bis Nr. 10, `SPEC-356` Nr. 4 c) bis Nr. 7, `SPEC-357`
Nr. 4, `SPEC-363` Nr. 1 bis Nr. 9, `SPEC-366` Nr. 8, `SPEC-408` Nr. 1 bis Nr. 9, `SPEC-241` Nr. 1 bis Nr. 3, `SPEC-484`
Nr. 1 bis Nr. 7, `SPEC-004` a) bis l), `SPEC-489` Nr. 3 und `SPEC-240` Nr. 1 bis Nr. 5. Nicht gelesen wurden
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) im Ganzen;
gelesen sind die Fundstellen des Probelaufs.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-077-sicht-verlinkung-der-kennungen` liegt in `done/`, weil die Prosa unter
den neuen Diagrammen die Abschnitte verlinkt; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log
der Roadmap.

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

- Die Diagramme veralten, wenn sich Zustände oder Abläufe in der Spezifikation ändern. —
  **Ausgang:** eingetreten und behoben: `5f8d82f1`, `76c9185f` und `1f7e1ffc` änderten die Spezifikation nach den
  Diagrammen, und die Sicht trägt die Beschriftungen und Kanten der Stände (die Verifikation las alle 44 Kanten gegen
  den Stand `3ba41e9e`; `1f7e1ffc` änderte keine Kante). Kein Folge-Slice; die Gefahr bleibt dieselbe und trägt die
  Register-Klasse `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`.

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

- **Was hat funktioniert:** Die fünf Diagramme tragen: Review und Verifikation lasen die 44 Kanten (Quelle 15,
  Bestandsaufnahme 5, Neuableitung 10, Fehleintrag 6, Pseudonymisierung 8) je gegen die Stelle der Spezifikation, keine
  ist erfunden, keine Kante aus einem Endzustand, kein Übergang fehlt. DoD (1) bis (3), `make gates` (Exit 0) und der
  Review sind bestätigt; `make docs-check-host` meldet 0 Befunde. Acht Lücken schloss die Spezifikation selbst
  (Anfangszustände der fünf Maschinen, Entfernen des Ziels während der Bestandsaufnahme, Probelauf, Ausschalten der
  Erstübernahme).
- **Was ging anders als geplant:** Die Entscheidung zu Lücke 7 wurde zweimal gefasst. `5f8d82f1` machte den Probelauf in
  `RUNNING` zum Lauf; der Review fand, dass das Freigabe und Zeitplan widerspricht (F-1, F-2), und
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) sagt „ein
  Probelauf zählt nicht“. `76c9185f` nahm die Entscheidung zurück: Der Probelauf zählt nicht als Lauf. Die Ränder, die
  die Verifikation fand (V-1 bis V-5), schloss `1f7e1ffc` (Entfernen neben einem Probelauf, keine Lease, Fälle zu
  Ausschalten und Zeitplan, Code der Bestandsaufnahme). Der Plan nannte „Sechs Diagramme“ und „Lücken 1 bis 7“; §3 und
  die Beschriftung der DoD sind nachgezogen. Offen und ohne Handlung bleiben INFO-Befunde: Mermaid nicht gerendert (kein
  Renderer, kein Gate), die Historie der Spezifikation nennt den Zwischenstand „Probelauf ist ein Lauf“ (Protokoll,
  nicht rückwirkend geändert).
- **Zweitleser der Spec-Commits** (`implement-slice.md` Schritt 21): **ohne zweiten Leser einer anderen Maschine; das
  Zweitlesen steht aus** für `45653eba`, `5f8d82f1`, `76c9185f` und `1f7e1ffc`. Gelesen haben sie allein Kontexte der
  Maschine w1: den Review (`45653eba`, `5f8d82f1`), die Verifikation (`76c9185f`) und keinen Lauf (`1f7e1ffc`, nach der
  Verifikation entstanden, die Befunde V-1 bis V-5 schließt er ohne Gegenlesen). Die Closure fragt nicht selbst; der
  Operator fragt über NATS.
- **Lesart des Lastenhefts (Verifikation I-2), weiter offen:**
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) („höchstens
  ein Lauf zugleich“) schweigt zum Probelauf; `SPEC-359` Nr. 3 liest ihn nicht hinein, gestützt auf e), f) und g). Wer
  c) mit dem Probelauf liest, findet Nr. 3 zu weit. **Träger: Operator-Entscheidung.** Bestätigt er die Lesart, entfällt
  der Vermerk; weicht er ab, ist es ein Change Request am Lastenheft (eigener Lastenheft-Slice, hier nicht angelegt) und
  zieht `SPEC-359` Nr. 3 und Nr. 4, `SPEC-356` Nr. 6, die Fälle `QUE-E2E-007`, `-008`, `-010` und die Prosa des
  Diagramms der Quelle nach.
- **Kennung `slice-130`:** entfallen, nie in `done/`. Der Entwurf lag nach `9e9e5a51` kurz in `open/` und wurde mit
  `5f8d82f1` gelöscht (Review F-5, Verifikation V-6); der Ausgang des Regelwerks (`git mv` nach `done/` mit
  `Gegenstand:`) wird hier nicht nachgeholt, weil die Datei nie in einem Zustand lag, den ein Verweis nennt (grep im
  Baum: 0 Treffer) und kein Gegenstand an einen anderen Slice ging: Die Lücken schloss dieser Slice selbst. Die Kennung
  bleibt unvergeben (Plan §3); zwei Betreffzeilen (`9e9e5a51`, `5f8d82f1`) nennen sie. Hingenommen vom Operator
  (Beauftragung der Closure).
- **Doku-Update in `docs/user/`:** berichtigt in `138432fe` (`docs/user/ziele-und-quellen.md`). Die Sicht ändert kein
  Verhalten, aber die Spec-Sätze präzisieren es, und die Anleitung widersprach in einem Punkt: „abgelöst … durch … das
  Ausschalten“ nannte das Ausschalten für jede Neuableitung, `SPEC-408` Nr. 7 d) (4) setzt nur die der Erstübernahme ab.
  Ergänzt sind drei Sätze, die der Spezifikation folgen: Ein Probelauf zählt nicht als Lauf (Schritte des Laufs und
  `SOURCE_RUN_ACTIVE`), und eine laufende Bestandsaufnahme endet beim Entfernen des Ziels mit `INVENTORY_FAILED`.
  Geprüft ohne Widerspruch: „Probelauf … endet in `PROBED`“, die Freigabe des angehaltenen Laufs, Zeitplan, die Läufe
  der Pseudonymisierung (`docs/user/pseudonymisierung.md`: `RUNNING` zurück auf `PENDING`, `QUARANTINED`).
- **Steering-Loop-Eintrag:** Keine neue Regel, kein neuer Sensor, eine benannte Spec-Lücke offen (Lesart des
  Lastenhefts, oben). Vier Fälle tragen vorhandene Klassen: (1) Eine Entscheidung der Spezifikation, die über das
  Lastenheft hinausging, wurde getroffen („Probelauf ist ein Lauf“ gegen
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e)) und erst im
  Review gefunden und zurückgenommen: `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`, Stand offen, nun **drei**
  Belege (`slice-004`, `slice-090`, `slice-091`) — die Zahl ist gemeldet, die Klasse ist **nicht** verkörpert; der
  Operator entscheidet. (2) Der Plan blieb hinter dem Diff (Sechs/fünf Diagramme, Ein/zwei in der DoD, Lücken 1 bis 7
  gegen 8): `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`, verkörpert seit slice-093, nun 21 Belege; die Regel trug
  nicht, weil der Abgleich nach den Spec-Commits nicht wiederholt wurde. (3) Spec-Sätze und Aufbauten ohne Fall oder
  ohne tragendes Orakel: `BEO-ALL/zusage-ohne-prueffall`, verkörpert, nun 15 Belege; hier trug allein der Lauf der
  Verifikation (V-3, V-4) und der Review (F-10, F-11). (4) Vier Spec-Commits nach oder ohne Zweitleser anderer Maschine:
  `BEO-ALL/spec-commit-nach-dem-review`, verkörpert, nun 16 Belege; die Regel trug, der Bericht nennt jeden Commit mit
  Hash. Kein Eintrag erreicht mit diesem Slice erstmals 3×, ausgenommen `spezifikation-ueber-das-lastenheft-gebaut` (3,
  offen, nicht zugewiesen).
- **Beobachtungs-Register (`../observations/`):** vier Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`, `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`,
  `BEO-ALL/zusage-ohne-prueffall`, `BEO-ALL/spec-commit-nach-dem-review`; je eine Datei `evidence/slice-091.md`.
- **Folge-Slices:** keiner angelegt. Die Lesart des Lastenhefts trägt die Operator-Entscheidung; ein Change Request am
  Lastenheft bekäme bei abweichender Lesart einen eigenen Lastenheft-Slice.
- **Risiken aus §6:** siehe dort, Ausgang gesetzt.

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
