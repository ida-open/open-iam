# Slice slice-174: Überholter Wert ohne Wertänderung und Nachlesen der Einarbeitung zum Verwerfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-014-nachtraege-am-kern` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md).

**Berührte Spec-Stellen:** `SPEC-004` j) und l), `E2E-050`, `SEC-100`

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-004` sagt, ob ein Auftrag in `COMPLETED`, der keinen Wert änderte, den Wert eines verworfenen Auftrags
überholt, und `E2E-050` führt den Fall; ein zweiter Kontext liest die Einarbeitung nach, die nach der Verifikation von
`slice-020` entstand.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) schließt
  den Fall nicht aus; die Spezifikation füllt einen Freiraum (Plan `slice-020` §6).
- Der Vergleich nach `ruleVersion` oder `jobId` — beide sind entschieden (nicht Teil des Vergleichs), der Slice ändert
  allein, was ein Auftrag ohne Wertänderung bedeutet. Die Urheberfortschreibung nach SPEC-004 j)/l) und SPEC-441 Nr. 4
  g) (2) gilt für die nach dem jeweils gültigen Vergleich geschuldeten Attributwirkungen; ihre Bindung lässt die
  hier zu treffende Überholungsentscheidung offen.
- Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Adapter.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `SPEC-004` j) und l) sagen ohne Widerspruch, ob ein `COMPLETED`-Auftrag ohne Wertänderung („schreibt kein
      Objekt“) den Wert überholt, der noch aus dem verworfenen Stand stammt; `E2E-050` führt den Fall mit Soll-Ausgang
      (Verifikation `slice-020` I-3).
- [ ] Ein Leser in frischem Kontext hat die Einarbeitung nach der Verifikation von `slice-020` gegen Plan und
      Spezifikation gelesen (Überholter Wert allein nach `causeId` und `causeVersion`, Sicht, Audit-Ereignis der
      Erklärung,
      [ADR-0082](../../adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md)
      und [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md));
      Befunde stehen im Report unter `docs/reviews/`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-004` j) und l), `E2E-050`) | update | Fall „`COMPLETED` ohne Wertänderung“ entscheiden und prüfen |
| `spec/architecture.md` (Zustandsmaschine, Absatz zum Verwerfen) | update, falls die Festlegung es berührt | Sicht folgt der Spezifikation |
| `docs/user/komposition.md` | update, falls die Festlegung es berührt | Anwenderdoku nennt den überholten Wert |
| `docs/reviews/` | neu | Bericht des Lesers in frischem Kontext |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer zieht den Slice vor; er hängt an keiner Welle.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung zieht eine Änderung am Lastenheft nach sich.
- `in-progress` → `open` (blockiert — Carveout?): Der Fall lässt sich nicht festlegen, ohne die Zusage von
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) zu verletzen.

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

- Die Festlegung erzeugt wie die Einarbeitung zuvor eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) —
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` (verkörpert): Der Leser
prüft die Einarbeitung nach der Verifikation auf neue Lücken.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
