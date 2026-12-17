# Slice slice-303: Entscheidungswirkungen an die produktive Laufzeit anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) · [ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).
· Träger der Positionen
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
Happy,
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
Happy, [LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** SPEC-025 · SPEC-029 · SPEC-033 · SPEC-041 · SPEC-456 · SPEC-457 · SPEC-460 · SPEC-461 ·
SPEC-462 — Träger von `SPEC-025`, `SPEC-029` und `SPEC-033` nach slice-491 (Klasse Produkt).
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-456`
— gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der produktive Laufzeiteinstieg `evaluate` und der Prozessschritt tragen die angeforderten
`DECIDE`- und `REQUEST_ACTION`-Wirkungen aus dem gebundenen Paketstand.

**Abgrenzung**

- Die Wirkung `REQUEST_ACTION` ist eine Entscheidungsausgabe. Der Aufrufer verwendet den Effekt nach
  seinem Anwendungsfall. Die Auswertung selbst erzeugt weder Mutation noch Auftrag.
- [Slice 302](slice-302-validierungsregeln-am-objektpfad-anbinden.md) liefert die gemeinsame Regelvalidierung.
  [Slice 304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) bindet `analyzeDependencies`,
  [Slice 305](slice-305-typisierte-gleichheitsauswahl-anbinden.md) bindet `findByAttribute`.
- Dieser Slice belegt die Entscheidungswirkungen mit den hier benötigten Ausdrücken. Weitere Typen, Funktionen
  und Operatoren folgen den Verträgen aus SPEC-186 und SPEC-460.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Gültige `DECIDE`- und `REQUEST_ACTION`-Regeln sind im signierten Paket und Prozessschritt
      verwendbar. Die Typprüfung weist ungültige Effekte mit Regelkennung und Feldpfad ab. Eine fehlende
      oder falsche Bedingung trifft nicht zu.
- [ ] Der produktive `evaluate`-Einstieg prüft die Kennungsform nach SPEC-042 h) und E2E-039 sowie
      die Berechtigung vor Versions- und Existenzprüfung.
      Die Leserechte an den Regeleingaben gelten vor der Auswertung. Der wertfreie Decision Trace meldet passende
      Regelkennungen und Wirkungen in Paketreihenfolge. Der Prozessfall bindet das Regelergebnis an die Instanz
      nach SPEC-462.
- [ ] Die echte Simulation meldet lesbare betroffene Objekte, Modellgrenze und `persisted = false`.
      PostgreSQL belegt ausbleibende Mutation, Outbox und Aufträge. Ein gescheiterter Paketladeversuch
      erreicht den vorgesehenen Auditpfad.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Positionen
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
      Happy,
  [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
      Happy, [LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) sowie die Stellen
      `SPEC-025`, `SPEC-029`, `SPEC-033` und `SPEC-456` tragen je mindestens
      einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren Wortlaut prüft; die
      mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht
      mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`, `blf-model`, `blf-rules` | Update | Runtime-evaluate, Decision Trace und beide angeforderten Wirkungen. |
| `blf-process` und Komposition | Update | Produktiver Prozessschritt, gebundener Stand und Zulassungsprüfung. |
| PostgreSQL-Durchstich | Update | Paketannahme, bedingte Wirkung, Autorisierung, Simulation und Ladefehler. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der produktive Schrittpfad aus Slice 278 und der signierte Paketkatalog
sind auf PostgreSQL bindbar. Die Validierungs- und Vorschaugrundlage aus Slice 302 ist verfügbar.

**Rückführungen**

- `in-progress` → `next`: Der Runtime-Port benötigt eine eigenständige vorausgehende Simulationsgrundlage.
- `in-progress` → `open`: Prozessschritt, Paketlesung oder Objektleseentscheidung sind nicht produktiv bindbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Simulation könnte ein Objekt nennen, für das der Aufrufer kein Leserecht besitzt.
  **Ausgang:** bei Closure.
- Ein angeforderter Ergebniseffekt könnte neben der Antwort eine Fachwirkung auslösen.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
