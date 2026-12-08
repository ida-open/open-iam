# Slice slice-241: Verworfene Neuberechnungsaufträge in der Liste prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-489` Nr. 1–3 · `SPEC-299` Nr. 2 b) und c)

**Verantwortlich:** Codex (Zweig `slice-241`)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Port-Sicht von `RecalculationJobPort.list` enthält berechtigte Aufträge in
`DISCARDED` sowohl ohne Statusfilter als auch mit dem passenden Filter (SPEC-489 Nr. 2).

**Übernimmt:** G-8 aus
[Slice 173](../in-progress/slice-173-luecken-der-einstiegs-ports-architect-entscheid-danach-faelle.md).
Die Festlegung liegt mit `67ac02a1` vor; der Enum-Wert ist vorhanden.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Übrige Entscheidungsfragen der Einstiegs-Ports — `slice-173` trägt die getrennten Festlegungen und Fälle.
- Produktive Ausführung von `discard`, Folgezustand berechneter Attribute, Audit oder Metrik — `wave-004-kern`.
  Der Slice belegt den lesbaren Port-Vertrag und die Konsistenz des Testdoubles.
- Vollständiger Signaturstand — `slice-147` legt ihn nach den Port-Slices ab.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die bestehenden Listen- und Übergangsfälle belegen `DISCARDED` in der unbeschränkten
      Liste, mit ausdrücklich gesetztem Statusfilter und nach einem erfolgreichen `discard`.
      Berechtigung, Mandant, Sortierung und kombinierte Filter gelten auch für verworfene Aufträge.
- [x] Fixture, Testdouble und einzeln beobachtbare Gegenproben belegen die Zusagen. Das Testdouble
      hält genau einen Zustand je Auftrag. Die vorhandenen Fixture-Kennungen bleiben erhalten.
- [x] `make gates` und die nach der Repo-Regel erforderlichen drei Durchstiche grün.
- [x] Unabhängiger Review und Verifikation unter `docs/reviews/`, jeweils mit geprüftem Commit.
- [x] Sensor- und Entwicklerdoku sowie KDoc und Teil-Vermerke stimmen mit dem Nachweis überein.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [x] Die drei Paarungen prüft die nächste Welle-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main`, `RecalculationJobs.kt` | update | KDoc-Grenze folgt der beobachteten Sicht; vorhandener Enum und API bleiben verwendbar |
| `blf/testing/blf-testing/src/main`, `RecalculationJobScenarios.kt` | update | `RJP-SC-01`, `RJP-SC-03`, `RJP-SC-04`, `RJP-SC-07` sowie Teil-Vermerk |
| `blf/testing/blf-testing/src/test`, `MemoryRecalculationJobs`, `EntryDefect`, `EntryViolationTest` | update | gemeinsamer Zustand und exakte rote Fallmengen |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Listen-Nachweis des Testkits |
| `stempel/` | update | erzeugt der Lauf der betroffenen Einheit |

| Zusage und Quelle | Orakel und Gegenprobe |
|---|---|
| `SPEC-489` Nr. 1 und 2: Mandant, Ordnung, Seiten ohne Statusfilter | `RJP-SC-01` führt einen eigenen verworfenen Auftrag über die Seitengrenze bis zur letzten Seite. Ein gleich berechtigter fremder Auftrag bleibt abwesend. Gegenproben lassen `DISCARDED` weg, mischen Mandanten oder verletzen die Ordnung. |
| `SPEC-489` Nr. 2: expliziten Status und Objekt zugleich filtern | `RJP-SC-03` vergleicht die verworfenen Aufträge zweier Objekte mit den Ergebnissen des kombinierten Filters. Gegenproben lassen Verworfene im expliziten Filter weg oder lockern einen Filter. |
| `SPEC-489` Nr. 1 und 2: beide Rechte am Objekt | `RJP-SC-04` legt verworfene Aufträge mit jeweils nur einem Recht an. Die Liste enthält je Seite allein die berechtigten Aufträge und weist fehlende aus. Bestehende Gegenproben lockern je ein Recht oder den Seitenzeiger. |
| `SPEC-489` Nr. 3: Sicht nach erfolgreichem `discard` | `RJP-SC-07` liest den Auftrag mit `status = DISCARDED` über den Port und hält die Abweisungen bei erneutem `discard` und `resume`. Die neue Gegenprobe verändert allein den über den Port ausgegebenen Status. |

Gelesen wurden `SPEC-004` a) und l) für den Übergang, `SPEC-288` für Seiten und `SPEC-443` für die vorhandenen
Wiederholungsfälle. Die Port-Sicht, das Testdouble und die gezielten Verletzungen tragen die beiden Liefer-Punkte.
Audit, Metrik, Neuberechnung und policy- oder speicherabhängige Fehler bleiben in den Teil-Vermerken.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-140` und `slice-150` liegen in `done/`.
`SPEC-489` Nr. 2 trägt die Listenform, und kein anderer Slice ändert gleichzeitig diese Dateien
in `blf-api` und `blf-testing`. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Ein Nachweis benötigt einen eigenständigen Liefergegenstand am produktiven Worker.
- `in-progress` → `open`: Eine Änderung von `SPEC-489` öffnet die Rollen- oder Filterform wieder.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, unabhängige Berichte und grüne Laufbelege liegen vor, und §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der sichtbare Status und der interne Zustand laufen auseinander.
  **Ausgang:** entfallen. Die Gegenprobe liefert nach `discard` einen veralteten Status über den Port.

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

- **Was hat funktioniert:** Die Listenfälle zeigen verworfene Aufträge ohne Statusfilter, mit `DISCARDED` und
  mit kombiniertem Objektfilter. Ein eigener Aufruf liest den Status nach `discard` über den Port. Das Double
  hält einen Status je Auftrag. Die vorhandenen Vertragsfallkennungen bleiben erhalten.
- **Was ging anders als geplant:** Die Nachschau ergänzte Fälle für die Mandantentrennung und beide Objektrechte
  im expliziten Statusfilter. Gezielt fehlerhafte Listenpfade belegen, dass die Fälle jede dieser Lücken erkennen.
- **Belege:** Auf `b5a14e8b` endete `make gates` mit Exit 0 und 541 bestandenen Vertragsfällen.
  Die beobachteten Prüfbelege stehen in `39c08d30`. `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` endeten auf `b5a14e8b` mit Exit 0.
  [Unabhängige Verifikation](../../../reviews/2026-12-07-slice-241-verifikation.md).
- **Steering-Loop-Eintrag:** Wenn ein Filter einen eigenen Listenpfad auslösen kann, prüft dieselbe Abfrage
  auch Mandantentrennung und beide Einzelrechte. Den nach einer Mutation sichtbaren Zustand liest der Fall am Port.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall` trägt den Nachweis für den Statusfilter.
- **Folge-Slices:** `slice-173` trägt die übrigen Festlegungen der Einstiegs-Ports, `slice-147` den Signaturstand.
  Die produktive Ausführung und ihre Audit- und Metrikbelege gehören zu `wave-004-kern`.
- **Risiken aus §6:** Die Gegenprobe verändert allein die Portprojektion eines erfolgreich verworfenen Auftrags.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft den Nachweis der
Port-Sicht nach dem Übergang. Der Abschluss benennt einen Registerbeleg, sofern eine Beobachtung anfällt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

- **Konventionen-Dichte:** `RecalculationJobScenarios` und `EntryViolationTest` geben Katalog und Gegenproben vor.
- **Phase-Reife:** Testkit und öffentliche Fixture stehen. Die Fälle schärfen den Nachweis der Port-Sicht.
- **Evidenz-/Diskrepanz-Risiko:** Fixture-Zustand und Port-Antwort werden getrennt beobachtet. Die Gegenprobe ändert
  gezielt die Antwort bei gültigem Zustand.
- **Reconciliation-Aufwand:** Vier Fälle behalten ihre Kennungen. Weitere Fälle, Module und Port-Signaturen bleiben
  außerhalb der betroffenen Stelle.
