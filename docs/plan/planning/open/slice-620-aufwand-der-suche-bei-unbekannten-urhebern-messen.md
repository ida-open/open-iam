# Slice slice-620: Aufwand der Suche bei unbekannten Urhebern in großen Mandanten messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), l) und m) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 3, 5 und 6, Nr. 9 a) (3) · `SPEC-392` (`POLICY_CHANGE_CHECK_EFFORT`) ·
`SPEC-382` Nr. 7 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Gemessen ist, was eine Berechnung mit unbekannten Urhebern in einem großen Mandanten kostet: der gezählte
Aufwand, die Zahl der Portabfragen und die Zeit, in der sie den Rechtezähler hält. Danach ist entschieden, ob die
Prüfung so bleiben kann.

**Herkunft:** Code-Review zu
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), F-3.
`UnknownCauseSearch` bildet für jede Identität des Mandanten zuerst Rollen und vorgemerkte Beziehungen, mindestens zwei
Portabfragen, und filtert danach. Gezählt wird dafür ein Schritt. Ein Auftrag an der Grenze wird wiederholt und kostet
jedes Mal dasselbe.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine großen Änderungen mit bekannten Urhebern — sie misst
  [slice-359](slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md). Dort geht es um Löschen und
  Relationen am Objektpfad und allein um den gezählten Aufwand; hier geht es um die Zahl der Identitäten und um Zeit
  unter der Sperre.
- Keine andere Suche und keine neue Portabfrage — ob sie nötig ist, folgt erst aus der Messung (Liefer-Punkt 3).
- Keine Änderung der Grenze oder der Zählweise — das legt der Architect in `SPEC-392` bzw. `SPEC-386` Nr. 5 fest.
- Keine Zusage zur Dauer — Lastenheft und Spezifikation nennen für diese Prüfung keinen Wert; der Slice liefert die
  Zahlen dafür.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Aufwand und Abfragen:** Für die Zellen Z1 bis Z4 nennt §3 je Mandantengröße den gezählten Aufwand und die Zahl
      der Portabfragen, dazu die kleinste Zahl von Identitäten, ab der die Prüfung mit `POLICY_LIMIT_EXCEEDED` endet.
      Ein Fall in `make test` hält Aufwand und Abfragen je Identität fest.
- [ ] **Zeit unter der Sperre:** Gegen PostgreSQL nennt §3 je Mandantengröße, wie lange die Berechnung den Rechtezähler
      hält und wie lange ein gleichzeitiger Befehl wartet, auch bei Wiederholungen an der Grenze (Zellen M1 bis M3).
- [ ] **Ausgang:** §7 nennt das Ergebnis und eine von zwei Folgen: Die Prüfung bleibt, mit Begründung; oder ein Slice in
      `open/` trägt die Änderung, nach einer Festlegung des Architects.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/test/` | neu | Zellen Z1 bis Z4 mit zählenden Doubles für `EffectiveRoleSource` und `PlannedRelationSource` |
| `referenzanwendung/src/messung/`, `tools/repo/skalierungsmessung.sh` | update | eigener Diagnosemodus für M1 bis M3; der bestehende Vergleich mit einem und zwei Replikaten bleibt unverändert |
| `harness/sensors/skalierungsmessung.md`, `harness/README.md` §Sensors | update | Beschreibung des neuen Modus |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, M ist `make skalierungsmessung` im neuen Modus). Mandantengrößen:
1.000, 10.000 und 100.000 Identitäten; die größte entspricht den Beständen, die das Lastenheft für Messungen nennt.

| Zelle | Klasse | Zu nennen bzw. Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| Z1 | Regel mit Weg, der zu einer Identität führt | Aufwand, Abfragen, Größe an der Grenze | Suche zählt gelesene Identitäten nicht | U |
| Z2 | Regel ohne Weg, die auf niemanden zutrifft | wie Z1 | wie Z1 | U |
| Z3 | Regel ohne Weg, die auf viele zutrifft | wie Z1 | wie Z1 | U |
| Z4 | Das geänderte Attribut liest keine Regel | keine Abfrage je Identität | Suche läuft auch ohne lesende Regel | U |
| M1 | Eine Berechnung je Größe, daneben ein Befehl desselben Mandanten | Haltezeit und Wartezeit, Median und größter Wert | entfällt, Messung ohne Schwelle | M |
| M2 | Größe über der Grenze, mit Wiederholungen | Haltezeit je Versuch und Zahl der Versuche | entfällt | M |
| M3 | Befehl eines anderen Mandanten daneben | wartet nicht auf den Rechtezähler | entfällt | M |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, aus dem dann geltenden Wortlaut.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegt in
`done/`, und kein Slice in `in-progress/` nennt in §3 `referenzanwendung/src/messung/` oder `UnknownCauseSearch.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der neue Modus verlangt einen Umbau der bestehenden Messung; die Zeitmessung geht
  dann in einen eigenen Slice, und die Zellen Z1 bis Z4 bleiben hier.
- `in-progress` → `open` (blockiert): Ein Bestand mit 100.000 Identitäten lässt sich mit den Mitteln der Messung nicht
  aufbauen; §3 nennt dann den Grund und die größte erreichte Größe.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Zeiten hängen vom Rechner ab; §3 nennt ihn und die Zahl der Läufe — **Ausgang:** bei der Closure.
- Bis zur Messung ist offen, wie oft nach einem Restore Werte allein wegen der Grenze unbestimmt werden —
  **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Tests von `blf-policy` und
die Messung der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`.

Alle berührten Sub-Areas GF.
