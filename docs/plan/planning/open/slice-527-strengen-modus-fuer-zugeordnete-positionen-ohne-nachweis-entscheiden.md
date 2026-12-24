# Slice slice-527: Strengen Modus für zugeordnete Positionen ohne Nachweis entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** SPEC-545 — gelesen; geändert nur, wenn die Entscheidung einen Befund einführt.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet, was der erste Re-Evaluierungs-Trigger von
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) verlangt. Der Trigger ist mit der
Ergebnisnotiz von `wave-015-restabdeckung` eingetreten: Jede der 488 Positionen unter *Ohne Nachweis* hat eine Klasse
nach Nr. 4 der ADR und einen Träger (Zuordnungstabellen von slice-490, slice-491 und slice-492). Zu entscheiden ist
(a), ob Gate, Verfahren und Zurückgezogen eine Liste bekommen, die die Matrix liest (Alternative C2 der ADR), und (b),
ob eine neue Position unter *Ohne Nachweis* ohne Klasse ein Befund wird. Ergebnis ist eine Folge-ADR oder die
begründete Bestätigung der [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)
mit fortgeschriebenem Trigger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau einer Liste oder eines Befunds — ein Gate braucht erst die Entscheidung (`AGENTS.md` §3.6); der Bau ist
  ein eigener Implementer-Slice, den die Entscheidung anlegt, falls sie eine Prüfung wählt.
- Kein Bau des Prüfziels für Aktualität und Form der Matrix — das trägt
  [slice-495](slice-495-pruefziel-fuer-aktualitaet-und-form-der-abdeckungsmatrix.md) nach Nr. 1, 2 und 6 der ADR.
- Keine neue Zuordnung einer Position — die Zuordnung steht in den Tabellen der drei Zuordnungs-Slices; dieser Slice
  liest sie als Bestand.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Folge-ADR oder die begründete Bestätigung nach
      [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) ist `Accepted` und
      beantwortet (a) und (b) aus §1 mit mindestens drei Alternativen und Fitness Function oder benannter Grenze.
- [ ] Wählt die Entscheidung eine Prüfung, liegt ihr Bau-Slice als Datei in `open/`, und SPEC-545 zieht nach, soweit
      die Entscheidung sie ändert; sonst nennt die Closure-Notiz, dass nichts nachzieht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der nächsten Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Folge-ADR unter `docs/plan/adr/` oder Bestätigung in der Closure-Notiz | neu | Antwort auf (a) und (b) aus §1; die Nummer vergibt der ADR-Index beim Anlegen |
| [ADR-Index](../../adr/README.md) | update | Zeile der Folge-ADR, Status von [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md), falls sie teils abgelöst wird |
| [Spezifikation](../../../../spec/specification.md) SPEC-545 | update, nur bei einer Prüfung | Befund und Liste nach der Entscheidung; sonst keine Änderung |

**Eingang der Entscheidung.** Die Zuordnung am Closure-Stand der Welle: 488 Positionen, davon Test 29, Produkt 440,
Gate 9, Verfahren 5, Spec-Lücke 4, Zurückgezogen 1 (Summen der Klassen aus §7 von slice-490, slice-491 und
slice-492). Gelesen werden §3 und §7 dieser drei Slices, Nr. 3 und 4 der
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) und SPEC-545 Anm. 12.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-495](slice-495-pruefziel-fuer-aktualitaet-und-form-der-abdeckungsmatrix.md)
liegt in `done/`; erst mit dem Prüfziel gibt es einen Lauf, an dem eine Liste oder ein Befund hängen kann.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung verlangt eine Messung am Bestand, die kein
  Lauf des Repos liefert.
- `in-progress` → `open` (blockiert — Carveout?): Ein laufender Slice ändert `tools/repo/spec-abdeckung.sh` oder
  SPEC-545.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Entscheidung ist `Accepted`, die Verifikation bestätigt die DoD, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Zuordnung altert bis zum Start: Neue Festlegungen kommen ohne Klasse unter *Ohne Nachweis*, Träger schließen
  Positionen. — **Ausgang:** offen bis zur Closure; der Slice misst die Liste am Start neu und nennt die Differenz zur
  Zuordnung.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice entscheidet über ein Werkzeug
der Entwicklung, keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — eine Prüfung über den 488 Positionen misst den
  Bestand vor dem Einhängen; die Entscheidung nennt das als Start-Bedingung ihres Bau-Slice.
- `BEO-ALL/empfehlung-auf-ungepruefter-annahme` (verkörpert) — die Wahl an den Menschen rechnet jede Zahl ihrer
  Optionen am Bestand nach.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
