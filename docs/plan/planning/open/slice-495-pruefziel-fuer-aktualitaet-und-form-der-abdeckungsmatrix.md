# Slice slice-495: Prüfziel für Aktualität und Form der Abdeckungsmatrix

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD. `wave-015-restabdeckung` schließt den Bau des Gates in
ihrem §6 aus.

**Bezug:** [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

**Berührte Spec-Stellen:** SPEC-545 (Anm. 12 Nr. 4 bis 6 und die Zeile in der Tabelle von §7).

**Verantwortlich:** —

**Autor:** Claude (Architect). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make gates` wird rot, wenn die eingecheckte
[Matrix](../../../developer/spec-abdeckung.md) ohne ihren Integrationsblock nicht dem Stand von Quelltext,
Lastenheft und Spezifikation entspricht oder ein Formbefund vorliegt — nach Nr. 1, 2 und 6 von
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md). Auslöser ist
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (sechs Belege).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein strenger Modus für Festlegungen ohne Nachweis — Nr. 3 der ADR schließt ihn aus; sein Trigger ist die
  vollständige Zuordnung der Positionen.
- Keine Liste der Klassen nach Nr. 4 der ADR im Werkzeug — die Zuordnung steht in den Plänen, die sie vornehmen
  (Alternative C2 ist verworfen).
- Kein Vergleich des Blocks *Integrationsnachweis je Einheit* — Nr. 1 b) der ADR nimmt ihn aus.
- Keine Änderung an `make e2e-report` — es liest weiter die Fallliste und verlangt den sauberen Arbeitsbaum.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Vor dem Einhängen in `make gates` misst der Lauf den Bestand nach Nr. 6 der ADR: Exit und Befundzeilen des
      Prüfmodus auf dem Startstand, mit Commit in §7. Eine veraltete Matrix erzeugt er mit `make spec-abdeckung` neu;
      ein Formbefund geht vor dem Einhängen an den Menschen (Rückführung in §4).
- [ ] Prüfmodus und Target nach Nr. 1 a) bis c) und Merge-Treiber nach Nr. 2 der ADR; `make gates` fährt das Target
      nach `make test`. Der Selbsttest trägt die Beispiele und Mutationen nach Nr. 1 d), auch den Linkbefund
      ohne erzeugte Matrix mit genauer Befundmenge ohne `matrix-veraltet`; jede Mutation macht ein Beispiel rot.
- [ ] `SPEC-545` (Anm. 12 Nr. 4 bis 6, Tabelle in §7, Historienzeile), die Zeile in `harness/README.md` §Sensors und
      `harness/sensors/spec-abdeckung.md` stehen im selben Commit wie das Target.

### Abnahme- und Closure-Pflichten

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben: `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`
      bekommt den Stand `verkörpert` mit dem Target. §7 nennt den Beleg.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der nächsten Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/spec-abdeckung.sh` | update | Prüfmodus: Matrix unter `build/spec-abdeckung/`, Vergleich ohne Integrationsblock, Befund `matrix-veraltet` |
| `repo.mk` | update | Target des Prüfmodus, in `GATE_CHECKS`, nach `test` wie `spec-abdeckung` |
| `.gitattributes` | update | Matrix mit dem Merge-Treiber von `stempel/` |
| `tools/repo/spec-abdeckung/beispiele.sh`, `tools/repo/spec-abdeckung-selbsttest.sh` | update | Beispiele und Mutationen nach Nr. 1 d) |
| [Spezifikation](../../../../spec/specification.md) | update | `SPEC-545` nach dem Bau, mit Historienzeile |
| [Gate-Index](../../../../harness/README.md) und [Sensor](../../../../harness/sensors/spec-abdeckung.md) | update | Neue Zeile §Sensors; Vertrag, Grenze und Ausgänge des Prüfmodus |

Der Stempel `fixtures-spec-abdeckung-selbsttest` entsteht neu, weil sich sein Hash-Eingang ändert; ihn schreibt allein
der Lauf (`AGENTS.md` §3.8).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-485](../done/wave-015-restabdeckung/slice-485-strengen-modus-der-abdeckung-der-festlegungen-entscheiden.md) liegt in `done/`,
und kein Slice in `in-progress/` ändert `tools/repo/spec-abdeckung.sh` oder `SPEC-545`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Prüfmodus braucht einen Umbau des Erzeugers über die
  Ablage der Matrix und den Vergleich hinaus — etwa weil die Matrix ohne Integrationsblock nicht byte-gleich entsteht.
- `in-progress` → `open` (blockiert — Carveout?): Die Bestandsmessung nach §2 zeigt einen Formbefund. Dann entscheidet
  der Mensch über Korrektur im Bestand oder Ausnahme, bevor das Target in `make gates` geht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Das Target steht in `make gates`, `make gates` ist auf dem Closure-Stand grün, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Matrix entsteht auf einem anderen Rechner nicht byte-gleich (Sortierung, Locale, Pfade), und das Prüfziel ist
  dort rot, ohne dass sich ein Eingang änderte. Der Erzeuger setzt `LC_ALL=C`; ein Beispiel mit anderer Locale im
  Aufrufer hält es. — **Ausgang:** siehe §7.
- Ein Merge auf `main` zwischen Bestandsmessung und Einhängen veraltet die Matrix erneut. Der Lauf misst auf dem
  Stand, den er nach `main` bringt, ein zweites Mal. — **Ausgang:** siehe §7.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt ein Werkzeug der
Entwicklung, keinen Produktcode.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (geplant, 6×) — Gegenstand dieses Slice.
- `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bestandsmessung in §2 steht vor dem
  Einhängen.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
