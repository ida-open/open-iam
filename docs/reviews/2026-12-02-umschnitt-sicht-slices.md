# Review-Report: slice-076 — 2026-12-02

**Review-Art:** Plan — Review eines Slice-Umschnitts: Ging beim Zusammenlegen von slice-024, slice-025, slice-026 und
slice-027 zu slice-076 etwas verloren? Geprüft wird gegen die Pläne selbst, die Baseline-Regeln zu Slice-Größe und
Übernahme, Spezifikation, Lastenheft und die Hard Rules in `AGENTS.md` §3. Nicht geprüft wird gegen die DoD
(Verifier); wo unten „DoD“ steht, ist der Plan-Text gemeint.

**Gegenstand:** `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` (`open/`) und die vier Geber
`slice-024-sicht-zustandsmaschinen`, `slice-025-sicht-verlinkung`, `slice-026-sicht-ablaeufe`,
`slice-027-sicht-telemetrie` (alle `open/`; der Übergang nach `done/` steht aus). Commits `345513b` (slice-076
angelegt), `4cc0b12` (Gegenstand der vier Geber übergeben, Fassungen davor mit `git show 4cc0b12^:` gelesen), `7afda8d`
(Drift-Log), `cc7470c` (Nachtrag zur Closure-Notiz von `wave-001-geruest-und-gates`). Arbeitsbaum: detached auf
`cc7470c`.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Eingangs-Kontext:**

- die fünf Pläne, jeweils §1 bis §8; die alten Fassungen von slice-024 bis slice-027 vor `4cc0b12`
- `slice-015` (Archiv von `wave-009-spec-review`, per `python3 -I` mit `zipfile` gelesen) und `slice-020` (`open/`)
- `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt und
  §Ziel-Form: Slice; `regelwerk/modul-04-adrs.md` §Kernidee (Gate-Erweiterung); `regelwerk/modul-06-roadmap.md`
  (Drift-Log)
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) (Bezug von slice-076)
- `SPEC-023`, `SPEC-004`, `SPEC-005`, `SPEC-026`, `SPEC-119`, `SPEC-124`, `SPEC-239`, `SPEC-454`, `SPEC-455`,
  `SPEC-486`, `SPEC-491`, `SPEC-492` (Existenz und Abschnittstitel); `ARC-003`, `ARC-004`, `ARC-043`, `ARC-057`,
  `ARC-058` (Existenz); `spec/architecture.md` (Bestand an Diagrammen und Kennungen)
- [ADR-0065](../plan/adr/0065-pruefung-der-review-zusagen.md) (Grund dieses Berichts)
- `AGENTS.md` §3, die Beobachtungen `BEO-ALL/umschnitt-verliert-entschiedenes` und
  `BEO-ALL/uebergebener-befund-ohne-traeger`

**Methode.** Jede Zeile der alten Pläne (Kopf, §1 Ziel und Ausschlüsse, §2 DoD, §3, §4 Start und beide Rückführungen,
§6 Risiken, §8) gegen slice-076 gelesen und die Zuordnungstabelle in §3 von slice-076 Zeile für Zeile gegen die alte
DoD gehalten. Die Kennungen des Kopfs gegen `spec/specification.md` und `spec/architecture.md` aufgelöst. Die Aussage
zu slice-015 gegen das Archiv und gegen `git log -S"ARC-043"` geprüft. Die Größe der Verlinkung am Bestand gezählt
(Python, `-I`, Markdown ohne umzäunte Blöcke). `make docs-check-host` im Arbeitsbaum gefahren (siehe Negativbefunde);
`make gates` nicht (Arbeitsbaum ohne `.harness/state` des Hauptbaums, auftragsgemäß).

---

## Ergebnis nach den sechs Prüffragen

**1. Verlustfreiheit.** Kein Verlust an Liefer-Punkten, Zielen, Ausschlüssen, Triggern oder Risiken. Die zehn Zeilen der
Tabelle „Herkunft der Liefer-Punkte“ decken die zehn Punkte der alten DoD (slice-024: 3, slice-025: 3, slice-026: 3,
slice-027: 1) vollständig; der Wortlaut der Punkte ist übernommen, nicht verkürzt. Im Einzelnen, soweit die Tabelle sie
nicht führt:

| Element | slice-024 | slice-025 | slice-026 | slice-027 | in slice-076 |
|---|---|---|---|---|---|
| Bezug (LH) | FA-03, FA-04, FA-33 | — | FA-08, FA-10 | QA-03 | alle sechs im Kopf |
| Berührte Spec-Stellen | `SPEC-004/005/124/239/454/491`, `ARC-003/004`, Pseudonymisierung | Sicht im Ganzen | `SPEC-026/492`, `ARC-057`, Sequenzdiagramme | `SPEC-455`, `ARC-058` | alle; zusätzlich `SPEC-119`, `SPEC-486`, `ARC-043` aus dem DoD-Text |
| Ausschluss | `specification.md` ändern; Verwerfen (slice-020) | Verlinkung in `specification.md`; Mermaid; inhaltliche Änderung der Sicht | `specification.md` ändern; Zustandsmaschinen (slice-024, slice-015); Verlinkung (slice-025) | `specification.md` ändern; übrige Abläufe (slice-026) | übernommen oder, wo der Gegenstand jetzt im Slice liegt, entfallen (Zustandsmaschinen, Verlinkung, übrige Abläufe); „inhaltliche Änderung“ auf „über die Diagramme hinaus“ gefasst |
| Rückführung → `next` | weitere fehlende Diagramme | Zeilenlänge mit Links | mehr Lücken als ein Slice trägt | Diagramm verlangt Änderung der Spezifikation | alle vier |
| Rückführung → `open` | Abschnitt widerspricht sich zu Zustand oder Übergang | Gate verlangt Entscheidung | Ablauf widersprüchlich | `SPEC-455` widerspricht der Sicht | alle vier, zusammengezogen |
| Risiko (§6) | Zustände veralten | Zeilenlängen-Gate zählt Linkziele | Abläufe veralten | Diagramm veraltet mit dem Port | alle vier, plus das Größen-Risiko |

Verwässerung im Kleinen: I-1 (Ziel von slice-026), I-2 (Start-Trigger). Neu entstanden durch den Umschnitt: F-1, F-3.

**2. Zählregel (Modul 5).** Siehe die Bewertung unter den Findings (F-2). Kurz: Die drei Zeilen sind eine Gliederung,
die zehn Akzeptanzkriterien bleiben; die Baseline sagt ausdrücklich, dass die Übernahme die Größenregel nicht ändert.

**3. Form der vier Geber.** Jeder trägt in §7 die Zeile `Gegenstand:` mit der Kennung von slice-076; jedes der vier
Risiken aus §6 trägt einen Ausgang (*entfallen* mit Grund, dass das Risiko gleichlautend in §6 von slice-076 steht — der
Wortlaut stimmt, geprüft); die Liefer-Punkte der DoD sind leer, die vier Closure-Pflichten abgehakt; das Register nennt
die Entscheidung des Operators als Herkunft und „keine Beobachtung“. Die Zeilen „make gates grün“, „Review durchgeführt“
und „Doku-Update in `docs/user/`“ bleiben offen (I-6). slice-076 nennt in §1 `Übernimmt:` die vier Kennungen, ist nicht
geschlossen und trägt keine Welle: Bedingungen 1 und 3 der Baseline erfüllt, Bedingung 2 durch die vier Ausgänge.

**4. Referenz-Richtung und Strata.** Die Verweise der Pläne zeigen aufwärts (Slice → Spezifikation, Sicht, Lastenheft).
Kein Satz in §2 oder §3 legt fest, dass ein ADR, ein Slice oder eine Welle in die Sicht gelangt; die Diagramme verweisen
auf `SPEC-*` (aufwärts), die Sprungmarken sind Adressen innerhalb der Sicht. `spec/` ist in den drei Commits unverändert
(`git show --stat`). Kein Befund zu AGENTS.md §3.4. Offen bleibt die Kollision von DoD 3 c) mit §1 (F-1).

**5. Aussage zu slice-015.** Sie stimmt nicht (F-3). slice-015 liegt im Archiv von `wave-009-spec-review` (geschlossen
2026-11-30), ist ein reiner Prüf-Slice („Neue Zusagen und Funktionen — ein Review prüft den Bestand“) und nennt in
Plan und Bericht (`docs/reviews/2026-11-30-slice-015.md` im Archiv) keine Zustandsmaschine der Sicht. Sein früherer
Punkt „`ARC-043` erhält ein Zustandsdiagramm der Provisionierungsaufträge nach `SPEC-119` Nr. 3“ ist mit Commit
`c070842` in den DoD von slice-024 gewandert und steht jetzt in slice-076 §2, Punkt 1 a).

**6. Hard Rules, Doku-Gate.** `make docs-check-host`: 0 Befunde. `AGENTS.md` §3.3: kein `git mv` in den drei Commits
(Inhalt zuerst, Move folgt als eigener Commit, wie die Commit-Message sagt). §3.4, §3.5, §3.6: nicht berührt. §3.7: kein
Kommentar der Klassen „verworfene Alternative“ oder „abwesender Text“ in den fünf Plänen. §3.1: siehe I-5.
Traceability: die drei Commit-Messages nennen `LH-*` und `slice-*`-Kennungen.

---

## Bewertung der Zählregel (Frage 2)

*Befund.* slice-076 §2 führt drei Zeilen. Punkt 1 trägt sechs Unterpunkte a) bis f), Punkt 2 einen, Punkt 3 drei
Unterpunkte a) bis c): zehn Akzeptanzkriterien, jedes einzeln prüfbar, und rund acht neue Diagramme (zwei
Zustandsdiagramme der Auftragsarten, zwei zu `ARC-004`, eines zur Rückführung, eines zur Zustellung, eines zur
Hintergrundarbeit, eines zur Telemetrie). Die Baseline zählt „die Artefakte und Akzeptanzkriterien dieses Slice“ und
sagt zur Übernahme: „Die Übernahme ändert die Größenregel nicht.“ Nach dieser Zählung hat der Nehmer zehn, nicht drei.
Der Plan sieht das selbst (§6, fünftes Risiko: „die Zählung der Größenregel zeigt weniger, als ein Lauf zu prüfen hat“)
und benennt in §4 die Rückführung samt Schnitt „Diagramme einerseits, Verlinkung andererseits“.

*Mehr als formale Erfüllung?* Nein. Die Gliederung in drei Überschriften erfüllt den Wortlaut „≤ 3 Zeilen“, nicht den
Zweck der Regel (ein Slice, dessen Diff eine Review-Sitzung trägt). Das Schichten-Kriterium hält: es ist eine Schicht
(Dokumentation, dazu eine Konfigurationsdatei des Gates), und der Plan verlangt keinen Code. Gefährdet ist das dritte
Kriterium, die Prüfbarkeit in einer Sitzung.

*Zugunsten eines Slice.* Dieselbe Datei `spec/architecture.md`; die Reihenfolge Abgleich → Diagramme → Verlinkung
ist vorgegeben, weil die Verlinkung „nach den Diagrammen“ läuft und „danach kein Diagramm mehr Zeilen ändert“; zwei
Slices an derselben Datei können nicht gleichzeitig laufen. Der Operator hat den einen Slice am 2026-12-02 entschieden
(Punkt 4 der Closure-Notiz von `wave-001-geruest-und-gates`).

*Zugunsten zweier Slices (Diagramme / Verlinkung).* (a) Der Bestand: außerhalb umzäunter Blöcke tragen 588 Zeilen von
`spec/architecture.md` (1.219 Zeilen ohne Code-Blöcke, 2.203 insgesamt) eine `SPEC-*`- oder `ARC-*`-Nennung, zusammen
522 `SPEC-*` und 737 `ARC-*`; nur drei Zeilen verlinken heute auf `specification.md`. Die Verlinkung ist ein
mechanischer Diff in der Größe des halben Dokuments, die Diagramme sind ein Inhalts-Diff gegen die Spezifikation. In
einem Diff verschwindet der zweite im ersten; die Zielgröße „eine Review-Sitzung“ ist so am ehesten gefährdet. (b) Die
Reihenfolge spricht *für* den Schnitt, nicht dagegen: Die Verlinkung ist ohnehin der letzte Schritt und bleibt es als
eigener Slice; das Risiko der Doppelarbeit entsteht nur bei umgekehrter Reihenfolge (Verlinkung vor den Diagrammen), die
der Plan ausschließt. (c) Die Rückgabe-Kante von 3 c) (Gate ändern oder Begründung) und das Zeilenlängen-Risiko hängen
allein an der Verlinkung; ein Rückschlag dort hielte sonst die fertigen Diagramme fest. (d) Jeder der beiden ist einzeln
lieferbar: Die Diagramme brauchen keine Links, die Verlinkung erfasst die vorhandenen Diagramme in einem Lauf.

*Ergebnis.* Der Schnitt in zwei Slices passt dem Gegenstand besser; er ist keine Voraussetzung für den Übergang der vier
Geber nach `done/`, wohl aber ein Befund am Nehmer (F-2), den der Planner vor `next → in-progress` entscheidet.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Liefer-Punkt 3 c) verlangt, dass das Doku-Gate die Links der `SPEC-*`- und `ARC-*`-Nennungen der Sicht erzwingt, und §1 schließt „Änderungen an `spec/specification.md`“ ohne Ausnahme aus. `SPEC-023` (Abschnitt „Festlegungen der Harness-Werkzeuge“) legt fest, dass `make docs-check` die Auflösung dieser Kennungen „nicht prüft“; eine neue Regel in `.d-check.yml` macht diese Zeile falsch, und eine neue Prüf-Klasse ist nach der Baseline ein ADR-Anlass („im Zweifel: ADR“). §3 nennt weder eine Änderung von `SPEC-023` noch eine ADR. Der Ausschluss stammt aus slice-024, slice-026 und slice-027; slice-025, das den Punkt trug, kannte ihn nicht. Szenario: Der Lauf baut die Regel und lässt `SPEC-023` stehen (Gate und Spezifikation widersprechen sich), oder er hält §1 ein und nimmt den zweiten Zweig von 3 c) („begründet, warum es das nicht kann“), ohne dass der Plan sagt, welcher Zweig gilt. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee (Gate-Erweiterung: neue Fehlerklasse braucht eine ADR); `SPEC-023`; Maintainability | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „c) das Doku-Gate erzwingt a) und b) für die Sicht, oder die Closure-Notiz begründet, warum es das nicht kann“ und „Änderungen an `spec/specification.md` — die Sicht ist abgeleitet.“ | nein | Ausschluss des Nehmers kollidiert mit einem übernommenen Liefer-Punkt |
| F-2 | MEDIUM | Zehn Akzeptanzkriterien (und rund acht neue Diagramme samt einer Verlinkung von 588 Zeilen der Sicht) stehen in drei Zeilen der DoD; die Baseline zählt Artefakte und Akzeptanzkriterien und lässt die Größenregel bei einer Übernahme unverändert. Szenario: Der Diff mit den Diagrammen und der mechanischen Verlinkung ist in einer Review-Sitzung nicht prüfbar; der Review bestätigt die Links und übersieht eine Abweichung eines Diagramms von `SPEC-004` oder `SPEC-239`. Der Plan nennt das Risiko selbst (§6) und hat die Rückführung benannt (§4); der Operator hat den einen Slice entschieden, die Einstufung bleibt. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (Zu groß: mehr als drei Liefer-Punkte, nicht in einer Review-Sitzung prüfbar) und §Ein Slice, dessen Gegenstand ein anderer übernimmt, Bedingung 1 („Die Übernahme ändert die Größenregel nicht“) | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „Der Slice trägt zehn Zusagen aus vier Slices in drei Liefer-Punkten“ | nein | Größenregel formal erfüllt, zehn Kriterien in drei Zeilen |
| F-3 | MEDIUM | Der Ausschluss „Zustandsmaschinen über die in §2 genannten hinaus — Gegenstand von `slice-015`“ nennt eine Adresse, die nichts annimmt: slice-015 ist geschlossen (2026-11-30, Archiv von `wave-009-spec-review`), prüft nur und schließt „neue Zusagen und Funktionen“ aus; sein Zustandsdiagramm zu `ARC-043` wanderte mit `c070842` nach slice-024. Der Verweis stand schon in slice-026 und wurde dort nicht nachgezogen; slice-076 hat ihn in neuem Wortlaut übernommen. Szenario: Der Abgleich 1 f) findet eine weitere Zustandsmaschine; §1 sagt, sie gehöre slice-015, 1 f) sagt, die Lücke führe einen Slice in `open/` — der Lauf folgt der einen Zeile, und die Maschine hat entweder keinen Träger oder keinen Slice. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice (Ausschluss Klasse 1: „Ein Folge-Slice, der … vor dem verweisenden schließt, ist keine [Adresse]“) | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „Zustandsmaschinen über die in §2 genannten hinaus — Gegenstand von `slice-015`“ | nein | Ausschluss verweist auf einen Slice, der den Punkt nicht führt |
| I-1 | INFO | Das Ziel von slice-026 hatte eine zweite Hälfte („für die übrigen Abläufe der Spezifikation steht fest, welche ein Sequenzdiagramm haben“); das Ziel von slice-076 nennt nur die Zustellung und die Hintergrundarbeit. Der Punkt 1 f) trägt die Prüfung aller Abläufe weiter; verloren geht der Satz im Ziel, nicht die Prüfung. Zuständig: Planner. | Maintainability | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „die Abläufe (Zustellung ohne Messaging-Adapter, Hintergrundarbeit)“ | nein | Ziel nach Umschnitt kürzer als die übernommene DoD |
| I-2 | INFO | Die Start-Bedingung der alten Slices hatte eine zweite Hälfte („oder der Nutzer zieht den Slice vor“); slice-076 nennt allein `wave-009-spec-review` in `done/` (erfüllt) und die Reihenfolge im Drift-Log. Die Bedingung ist erfüllt, der Wegfall ohne Folge, aber der Plan sagt nicht, dass er gewollt ist. | Maintainability | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „`wave-009-spec-review` liegt in `done/` (erfüllt)“ | nein | Alternative Start-Bedingung ohne Vermerk entfallen |
| I-3 | INFO | Die Baseline sagt, wellenlose Arbeit erscheine in der Roadmap nicht, „für sie trägt §7 allein“; das Drift-Log führt dennoch die Zeile „`slice-024` bis `slice-027` in `slice-076` aufgegangen (wellenlos, kein Welle-Plan betroffen)“. `modul-06-roadmap.md` nennt „ein Slice in einem anderen aufgegangen“ als Inhalt des Drift-Logs; die zwei Stellen der Baseline lesen sich verschieden. Ohne Wirkung, zwei Orte für dieselbe Aussage. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt, Bedingung 3; `regelwerk/modul-06-roadmap.md` §Drift-Log | `docs/plan/planning/in-progress/roadmap.md` · „`slice-024` bis `slice-027` in `slice-076` aufgegangen“ | nein | Umplanung wellenloser Arbeit an zwei Orten geführt |
| I-4 | INFO | Die Tabelle „Herkunft der Liefer-Punkte“ und §3 adressieren die Punkte der DoD als „1 a)“, „2“, „3 b)“ und „Punkt 1 f)“; die DoD selbst führt unnummerierte Aufzählungspunkte, die Nummer ergibt sich aus der Position. Ein Einschub vor Punkt 1 verschöbe alle Adressen still. | `AGENTS.md` §3.7 (Kennung statt Zählung) | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „| `slice-024` | Zustandsdiagramme beider Auftragsarten (`ARC-003`, `ARC-043`) | 1 a) |“ | nein | Adresse über Position statt über Kennung |
| I-5 | INFO | §3 sagt, Links und Sprungmarken seien „per Skript erzeugt“, und führt keine Skript-Datei in der Tabelle. Das Inventar der Umgebungsprüfung (`tools/repo/environment-inventory.txt`) und `tools/repo/tool-pins.txt` kennen kein `python3`; ein eingechecktes Skript bräuchte nach `AGENTS.md` §3.1 Pin oder Prüfform, ein Einmal-Skript des Laufs nicht. Der Plan sagt nicht, welches von beiden gilt. | `AGENTS.md` §3.1 | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „Links und Sprungmarken, per Skript erzeugt, nach den Diagrammen“ | nein | Werkzeug eines Skripts im Plan nicht festgelegt |
| I-6 | INFO | In den vier Gebern bleiben „make gates grün“, „Review durchgeführt“ und „Doku-Update in `docs/user/`“ offen, die Closure-Pflichten sind abgehakt. Die Baseline lässt allein die Liefer-Punkte leer; die drei Zeilen sind keines von beiden. Dieser Bericht erfüllt die Zusage für das Doku-Gate ([ADR-0065](../plan/adr/0065-pruefung-der-review-zusagen.md)); ob die Zeile „Review durchgeführt“ danach abgehakt wird, gehört zur Closure, nicht zu diesem Lauf. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt | `docs/plan/planning/done/slice-024-sicht-zustandsmaschinen.md` · „Review durchgeführt, Report unter `docs/reviews/` liegt vor“ | ja — `make docs-check-host` (Modul `reviews`) | Zeilen der DoD zwischen Liefer-Punkt und Closure-Pflicht |
| I-7 | INFO | F-3 ist ein weiterer Fall des Musters aus `BEO-ALL/umschnitt-verliert-entschiedenes` (ein Umschnitt lässt einen Verweis oder eine Entscheidung unangepasst); der Plan zählt die Beobachtung „1×“ und kündigt den Eintrag zur Closure an. Das Register führt allein `evidence/slice-015.md`. Zuständig: Planner bei der Closure. | `BEO-ALL/umschnitt-verliert-entschiedenes` | `docs/plan/planning/in-progress/slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie.md` · „Treffer `BEO-ALL/umschnitt-verliert-entschiedenes` (1×)“ | nein | Umschnitt zieht einen Verweis nicht nach |
| I-8 | INFO | Die Zusage der Prüfung wird in `cc7470c` und im Auftrag als „Bericht, der seine Nummer nennt“ gelesen; `SPEC-504` (Anm. 5) ordnet über den **Dateinamen** zu, und eine Datei deckt genau eine Nummer. Probe in einer Kopie des Arbeitsbaums mit den vier Gebern in `done/`: `2026-12-02-slice-076.md` (die vier Nummern im Text) deckt keinen der vier (4× `review-missing`); ein Name `…-slice-024-und-slice-025.md` deckt allein 024, `…-slice-076-fuer-slice-026.md` keinen, `2026-12-02-slice-027.md` deckt 027. Der Übergang der Geber bleibt für das Gate rot, bis vier Dateien mit je einer führenden Nummer im Namen vorliegen. | `SPEC-504`; [ADR-0065](../plan/adr/0065-pruefung-der-review-zusagen.md) | `docs/plan/planning/done/wave-001-geruest-und-gates-results.md` · „einen Bericht verlangt, der seine Nummer nennt“ | ja — `make docs-check-host` nach dem `git mv` der vier Geber | Zuordnung eines Berichts über den Text statt über den Dateinamen gelesen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Tabelle „Herkunft der Liefer-Punkte“ (slice-076 §3), zehn Zeilen gegen die alte DoD von slice-024, slice-025, slice-026, slice-027 | geprüft, ohne Befund: je Zeile Wortlaut und Ziel-Punkt stimmen, kein Punkt der alten DoD fehlt, keiner doppelt |
| Ziele der vier Geber gegen §1 von slice-076 | geprüft, bis auf I-1 ohne Befund |
| Bezug und „Berührte Spec-Stellen“ der vier Geber gegen den Kopf von slice-076; Auflösung der Kennungen in `spec/specification.md` und `spec/architecture.md` | geprüft, ohne Befund (alle 11 `SPEC-*` und alle 5 `ARC-*` des Kopfs lösen auf) |
| Ausschlüsse „Ausdrücklich NICHT“ der vier Geber (zehn Punkte) gegen §1 von slice-076; Adresse `slice-020` für das Verwerfen von Neuberechnungsaufträgen | geprüft, bis auf F-3 ohne Befund (slice-020 `open/`, führt das Verwerfen in Ziel und DoD) |
| Trigger: Start und beide Rückführungen je Geber (acht Bedingungen) gegen §4 von slice-076 | geprüft, bis auf I-2 ohne Befund |
| Risiken §6 der vier Geber gegen §6 von slice-076 und gegen die Ausgänge in den Gebern | geprüft, ohne Befund (vier Risiken übernommen, fünftes ergänzt, vier Ausgänge *entfallen* mit zutreffendem Grund) |
| Form der vier Geber nach `4cc0b12` (§7 `Gegenstand:`, Risiko-Ausgänge, Liefer-Punkte leer, Closure-Pflichten) | geprüft, bis auf I-6 ohne Befund |
| Bedingungen der Baseline an den Nehmer (`Übernimmt:` in §1, Nehmer nicht geschlossen, Wellen-Zugehörigkeit) | geprüft, ohne Befund |
| Referenz-Richtung und Strata (`AGENTS.md` §3.4): kein ADR, Slice, Welle in der Sicht durch den Plan; `spec/` in den drei Commits unverändert | geprüft, ohne Befund |
| `AGENTS.md` §3.3 (`git mv` und Inhalt getrennt), §3.5, §3.6, §3.7 in den fünf Plänen und drei Commit-Messages | geprüft, ohne Befund |
| Roadmap, Drift-Log (`7afda8d`) und Closure-Notiz von `wave-001-geruest-und-gates` (`cc7470c`): Zahl, Kennungen und Nummer der Entscheidung („Entscheidung 4“) | geprüft, bis auf I-3 ohne Befund |
| Verweise anderer Pläne und Dokumente auf slice-024 bis slice-027 | geprüft, ohne Befund (allein Closure-Notiz der Welle und Drift-Log; sie nennen die Geber als Adresse für den Hop zu slice-076) |
| Zeilen und Verweise: `make docs-check-host` auf `cc7470c` ohne und mit diesem Bericht | grün, Exit 0 (493 Dateien, 0 Befunde); mit den vier Gebern in `done/` in einer Kopie des Arbeitsbaums: rot, siehe I-8 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 8 |

**Finding-Klassen dieses Laufs:** Ausschluss des Nehmers kollidiert mit einem übernommenen Liefer-Punkt · Größenregel
formal erfüllt, zehn Kriterien in drei Zeilen · Ausschluss verweist auf einen Slice, der den Punkt nicht führt · Ziel
nach Umschnitt kürzer als die übernommene DoD · Alternative Start-Bedingung ohne Vermerk entfallen · Umplanung
wellenloser Arbeit an zwei Orten geführt · Adresse über Position statt über Kennung · Werkzeug eines Skripts im Plan
nicht festgelegt · Zeilen der DoD zwischen Liefer-Punkt und Closure-Pflicht · Umschnitt zieht einen Verweis nicht
nach · Zuordnung eines Berichts über den Text statt über den Dateinamen gelesen

## Verdikt

**Merge-blockierend:** nein für den Übergang der vier Geber nach `done/`; ja für den Start von slice-076
(`next → in-progress`) bis F-1 bis F-3 entschieden sind.

Der Übergang von slice-024, slice-025, slice-026 und slice-027 nach `done/` ist vertretbar: Die zehn Liefer-Punkte, die
Ausschlüsse, Trigger und Risiken stehen in slice-076 oder sind begründet entfallen; die Form der vier Geber entspricht
der Baseline (`Gegenstand:`, Ausgänge, leere Liefer-Punkte); ein Verlust ist nicht entstanden. Die drei MEDIUM liegen im
Nehmer, nicht in den Gebern, und ändern keinen der vier Pläne (F-3 steht in slice-026 unverändert als Altlast und friert
dort ein). Die Verifikation der Pläne gegen die DoD ist nicht Gegenstand dieses Berichts.

Voraussetzung für das Doku-Gate nach dem Übergang (I-8): Das Modul `reviews` ordnet einen Bericht über den Dateinamen
zu, genau eine Nummer je Datei. Dieser Bericht trägt `slice-076` im Namen und deckt die vier Geber nicht; für slice-024,
slice-025, slice-026 und slice-027 braucht es je eine Datei unter `docs/reviews/`, deren Name die Nummer nennt.

**Übergabe:** Die Findings gehen an den Planner (Rückkante Review → Plan bei Plan-Defekt); die Finding-Klassen gehen in
die Closure von slice-076 §7. Wer F-1 entscheidet, braucht den Architect, wenn die Prüf-Klasse eine ADR trägt. Dieser
Bericht ersetzt keine Verifikation.
