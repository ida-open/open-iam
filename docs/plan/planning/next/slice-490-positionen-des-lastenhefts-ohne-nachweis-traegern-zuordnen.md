# Slice slice-490: Positionen des Lastenhefts ohne Nachweis Trägern zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 · die Kriterien der
`LH-FA` und die `LH-QA` des [Lastenhefts](../../../../spec/lastenheft.md) unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis); die Liste ergibt der Messbefehl in §3.

**Berührte Spec-Stellen:** — (gelesen, nicht geändert).

**Verantwortlich:** Claude · Zweig `slice-490`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Position des Lastenhefts unter „Ohne Nachweis“ der
[Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) bekommt genau einen Träger. Positionen sind die
Kriterien Happy, Boundary und Negative einer `LH-FA` und jede `LH-QA`; am Planstand `0fef4057d` sind es 185 (147 und
38). Die Klassen und ihre Trägerform legt
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)
Nr. 4 fest: Test, Produkt und Spec-Lücke mit einem Slice als Träger, Gate mit seinem Target, Verfahren mit der
Stelle, die die Handlung vorschreibt, und Zurückgezogen ohne Träger, mit Status. Ein Slice ist Träger erst, wenn seine
Datei die Position annimmt; fehlt einer, entsteht er per `cp` aus der Vorlage als Datei in `open/`. Target und Stelle
nennt die Tabelle mit Kennung; sie müssen bestehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle und kein Produktcode — die Träger bauen; dieser Slice ordnet nur zu (§6 der Welle).
- Keine Änderung an Lastenheft oder Spezifikation — eine Spec-Lücke bekommt einen Träger, der Wortlaut ändert sich
  erst dort, beim Lastenheft nur per Change Request.
- Keine Positionen der Spezifikation — sie tragen
  [slice-491](../open/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md) und
  [slice-492](../open/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md).
- Keine Änderung der Matrix von Hand — `make spec-abdeckung` erzeugt sie; eine Position verlässt „Ohne Nachweis“
  erst mit einem getaggten Fall.
- Keine neue Welle — ein neuer Produkt-Slice bekommt eine offene Welle oder eine Zeile unter „Nächste Wellen“ der
  [Roadmap](../in-progress/roadmap.md#nächste-wellen).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Die Zuordnungstabelle in §3 führt je Position der Startmessung genau eine Zeile: Position, Klasse nach Nr. 4 der
      ADR, Träger als Link oder Kennung und Grund. Der Mengenvergleich der Positionsliste aus dem
      Messbefehl mit der ersten Spalte der Tabelle ist in beide Richtungen leer; §7 nennt Befehl und Ergebnis.
- [ ] Jeder Slice als Träger nimmt seine Positionen an: Ein bestehender Slice nennt sie in **Bezug** oder **Berührte
      Spec-Stellen** und in seiner DoD; ein neuer Slice liegt per `cp` aus der Vorlage in `open/`, mit `Welle:` auf
      eine offene Welle oder eine Zeile unter „Nächste Wellen“.
      Ein Target (Gate) und eine vorschreibende Stelle (Verfahren) stehen mit Kennung in der Tabelle und bestehen;
      eine zurückgezogene Position nennt den Status statt eines Trägers.
- [ ] Eine Position der Klasse Spec-Lücke nennt den fehlenden Satz; trägt ein Satz des Lastenhefts oder der
      Spezifikation sie schon, steht sie in einer anderen Klasse.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel.
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| dieser Plan, §3 (Zuordnungstabelle) | update | Position, Klasse, Träger und Grund je Position |
| `docs/plan/planning/open/slice-*.md` (bestehende Träger) | update | Position in Bezug oder Berührten Spec-Stellen und in der DoD annehmen |
| `docs/plan/planning/open/` (neue Träger) | neu | Per `cp` aus der Vorlage, je fehlendem Träger eine Datei |
| [Roadmap](../in-progress/roadmap.md) „Nächste Wellen“ | update, bedingt | Ein neuer Produkt-Slice wird zu einem der wichtigsten Slices einer Zeile |

**Startmessung.** Auf dem Stand von `main` nach dem letzten Merge:

```bash
make test && make spec-abdeckung
awk '/^## Ohne Nachweis/{f=1;next} /^## /{f=0} f && /^\| \[/' docs/developer/spec-abdeckung.md \
  | grep 'LH-' > build/positionen-lastenheft.txt
wc -l < build/positionen-lastenheft.txt
```

Am Planstand `0fef4057d` zählt die eingecheckte Matrix 185 Zeilen. Die Liste ist die Eingangsmenge der Tabelle;
Positionen, die bis zum Start in „Festlegungen mit Fällen“ wechseln, fallen heraus.

**Zuordnungstabelle.** Entsteht im Lauf, eine Zeile je Position, sortiert wie die Matrix:

| Position | Klasse | Träger | Grund |
|---|---|---|---|

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-485](../done/slice-485-strengen-modus-der-abdeckung-der-festlegungen-entscheiden.md) liegt in `done/`, und
seine
Entscheidung ist `Accepted`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung braucht mehr als 15 neue Träger-Dateien —
  jeder trägt den vollen Prozess; der Planner teilt dann nach Kapiteln des Lastenhefts. Die Zahl steht in der
  Datei-Tabelle in §3.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung von slice-485 legt keine Klasse fest, in die eine
  Position fällt; dann braucht sie eine Folge-Entscheidung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Mengenvergleich aus §2 ist leer, jeder Slice als Träger nimmt seine Positionen an, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Kriterium einer `LH-FA` hängt an Produktpfaden mehrerer Wellen; ein einziger Träger deckt es nicht. Der Lauf
  wählt den Slice, dessen Bau das Kriterium zuletzt vollständig macht, und nennt die übrigen im Grund.
  — **Ausgang:** siehe §7.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Planungsdokumente,
keinen Code.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (offen, 2×) — Prüfpunkt der Klasse Spec-Lücke (§2); ein drittes
  Auftreten in diesem Slice macht den Eintrag zur Lücke mit eigenem Slice.
- `BEO-ALL/abgleich-ohne-vollstaendigkeit` (offen, 2×) — die Vollständigkeit hält der Mengenvergleich in §2, nicht
  die Durchsicht.
- `BEO-ALL/zuordnung-nach-position-statt-gegenstand` (offen, 1×) — der Träger folgt dem, was das Kriterium zusagt,
  nicht dem Kapitel, in dem es steht.
- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (verkörpert) — deshalb nimmt jeder Träger seine Positionen in
  der eigenen Datei an.

Alle berührten Sub-Areas GF.
