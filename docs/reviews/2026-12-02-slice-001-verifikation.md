# Verifikation: slice-001 (Prototyp zur Leistung von Autorisierung und Audit-Kette), Nachverifikation

**Vorbehalt:** Verifier hat den Slice weder gebaut noch reviewt; Nachverifikation nach Abschluss. Der Slice liegt
seit der Closure in `done/` und ist mit `wave-001-geruest-und-gates` archiviert; die Slice-Datei im Archiv ist
eingefroren, ihre Kästchen sind nicht gesetzt worden.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5. **Datum:** 2026-12-02.
**Stand:** `main` auf `7b184e2`. Geprüft ist die Zusage (DoD §2, Closure-Pflichten, §3, §6, §7) gegen das Repo.

**Eingang:** Slice-Datei aus dem Archiv `docs/plan/planning/done/wave-001-geruest-und-gates/archive.zip` (entpackt in
eine Wegwerfablage), die drei Review-Berichte `2026-11-30-slice-001-stufe-1.md`, `2026-12-01-slice-001-stufe-2.md`
und `2026-12-01-slice-001-nachschau.md` aus demselben Archiv, die Results-Notiz
`docs/plan/planning/done/wave-001-geruest-und-gates-results.md`, die Belege unter `docs/plan/adr/belege/0023/`.

## Ergebnis

**DoD teilweise bestätigt.** Die Liefer-Punkte (Messung, Bericht je Zusage, Review, Doku, Closure-Notiz) tragen und
sind an den Protokollen nachgerechnet. Nicht bestätigt ist der Risiko-Ausgang: drei von fünf Ausgängen in §6
(Risiko 1, 3, 4) tragen nicht oder nur in anderer Bedeutung; `make gates` ist am Stand der Closure nicht belegt, nur
mittelbar über den Lauf der Welle. Die Closure fand ohne Verifikation statt, entgegen dem Ablauf des Repos.

## DoD-Punkte (§2 und Closure-Pflichten)

Spalte „bestätigt“: ja · teilweise · nein · nicht prüfbar. Die Belege stehen unter der Tabelle.

| Nr | DoD-Punkt | Beleg | bestätigt |
|---|---|---|---|
| D1 | Serieller Anteil und Skalierung, 10.000 Aufträge, 1 und 2 Worker, 5 Läufe | B1 | ja |
| D2 | Bericht: je Zusage hält/hält nicht; Alternative und Preis | B2 | ja, mit F-4 |
| D3 | `make gates` grün | B3 | teilweise |
| D4 | Review, Report unter `docs/reviews/`, kein Self-Review | B4 | ja |
| D5 | Doku-Update, falls ein öffentlicher Vertrag berührt ist | B5 | ja |
| D6 | Closure-Notiz mit Steering-Loop-Lerneintrag | B6 | ja |
| D7 | Beobachtungs-Register fortgeschrieben | B7 | ja, mit F-6 |
| D8 | Jedes Risiko aus §6 trägt einen Ausgang | B8 | teilweise |
| D9 | Die drei Paarungen prüft die Closure der Welle (offen) | B9 | ja, durch die Welle |

**B1 (D1).** Die Hauptreihe liegt in
`docs/plan/adr/belege/0023/neuberechnung-kotlin-pg19/protokoll/hauptreihe.txt`: 24 Läufe, alle `pruefung=OK`, je
Konfiguration fünf Läufe mit 10.000 Aufträgen, Plan `plan-hauptreihe.txt`. Nachgerechnet aus den `ERGEBNIS`-Zeilen:
Mediane 126,12 s gegen 95,78 s (Quote 1,32, nicht rechterelevant) und 137,28 s gegen 111,26 s (1,23,
rechterelevant), je 0 von 5 Paaren ab 1,6. Die Kettentabelle in §5 des Messberichts stimmt in der Stichprobe (Commit-
Latenz p50 3,03 und p95 4,28 aus den fünf Läufen mit einem Worker, Anteil 0,26). Alle fünf geforderten Größen sind
ausgewiesen: Commit-Latenz, Wartezeit am Kettenkopf, serielle Append-Zeit, Anteil, Quote gegen
`SCALING_MIN_SPEEDUP` (1,6, `SPEC-190`). Die Lauf-Zählung des Berichts (158 Läufe der drei Protokolle der Stufe 2,
64 in `buendel.txt`, alle `OK`) stimmt: 24 + 118 + 16 und 64. Die Zahlen der §7-Stufen und der Alternativen A bis C
(1,61, 1,87, 1,98, 1,69, 1,76, 1,42, 1,37) und die Bündelreihen (1,59, 1,26, 0,99, 1,04, 0,85, 0,96) stimmen mit
`stufen.txt`, `nachtrag.txt` und `buendel.txt`. Die Gegenprobe der Bündelung endet mit `unsichtbar=10`, `FEHL`. Die
Umgebung folgt `SPEC-188` (3 vCPU für Datenbank und Worker, Steuerung auf eigenem Kern, `ZUTEILUNG` und `RECHNER` im
Protokoll). Grenze: nicht neu gemessen, nicht gebaut; die Zahlen sind gegen die Protokolle gehalten, nicht gegen einen
frischen Lauf.

**B2 (D2).** §10 des Messberichts `docs/plan/adr/belege/0023/messbericht-slice-001.md` nennt je Zusage, ob sie
hält: [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) und
[LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) — alle Bezüge des Slice sind abgedeckt. Für
die nicht haltende Zusage stehen die Alternativen A bis E mit Preis; die Preise von A (`synchronous_commit=off`) und
D (Bündel) sind benannt, C als Widerspruch zu `SPEC-386` Nr. 6.

**B3 (D3).** Weder die Closure-Notiz noch einer der drei Reports nennt einen Lauf von `make gates` mit Commit; die
Reports schließen `make gates` ausdrücklich aus ihrem Umfang aus. Mittelbar: Die Verifikation der Welle nennt
`make gates` Exit 0 auf zwei frischen Klonen von `18eff96`; `7c5d6cb` (letzter inhaltlicher Commit des Slice) liegt
davor, der Messbericht ist seit `18eff96` unverändert. Das deckt den Stand, nicht die Closure des Slice.

**B4 (D4).** Drei Reports im Archiv: Stufe 1 (Stand `d6d29cd`), Stufe 2 (Stand `1762d32`) und Nachschau (`0df6d4d`
gegen `1762d32`). Jeder trägt „Rolle: Reviewer, frischer Kontext“, jeder hat ein Verdikt und Befunde mit Quelle. Die
Dateien hat nach eigener Angabe die ausführende Session wortgleich abgelegt; dass der Reviewer-Lauf ein anderer
Kontext war, folgt aus dem Text, ist von hier nicht unabhängig prüfbar. Die HIGH/MEDIUM-Befunde haben einen Ausgang
(Tabelle R unten).

**B5 (D5).** Alle Commits des Slice ändern allein Dateien unter `docs/` und `harness/conventions/`, kein `spec/`, kein
Target. Nachgezogen sind die Verweise und der Ablageort der Belege in `docs/plan/adr/belege/0023/README.md`,
`docs/plan/adr/belege/README.md` und
[MR-001](../../harness/conventions/MR-001-belege-der-adrs.md) (`7c5d6cb`). Eine Zeile in `harness/README.md`
§Sensors braucht der Slice nicht; §3 des Plans sagt „ein Target gibt es dafür nicht“, und das Makefile führt keines.

**B6 (D6).** §7 trägt Was funktioniert hat, Was anders lief, Ergebnis, Reviews, den Steering-Loop-Eintrag (benannte
Spec-Lücke: Arbeit je Auftrag, Rechterelevanz, Fäden je Replikat, Zahl der Mandanten), Register, Folge-Slice
`slice-036`. Die Lücke ist geschlossen: `SPEC-203` Nr. 2 a) bis e) legt Parallelisierbarkeit, Datensatz, Mandanten,
Arbeit je Auftrag und Worker-Einstellung fest (Commit `ec86c43`, 2026-12-01, nach der Closure des Slice).

**B7 (D7).** Das Register-Verzeichnis `BEO-ALL/messaufbau-legt-offene-entscheidung-fest/` liegt vor, mit
`observation.md`, `state.md` und `evidence/slice-001.md` (`c78d514`); §8 sichtet
`BEO-ALL/urheberregeln-oeffnen-ketten`. Vollständigkeit: siehe F-6.

**B8 (D8).** Jedes der fünf Risiken trägt eine Zeile `Ausgang:` mit einem der drei Wörter, in der Form also ja. Ob die
Ausgänge tragen (Modul 5: „Urteil bleibt, ob der eingetragene Ausgang trägt“), steht in F-1. Risiko 2 (entfallen) und
Risiko 5 (weiter offen, Register) tragen; Risiko 1, 3 und 4 nicht oder nur in anderer Bedeutung.

**B9 (D9).** Die Results-Notiz hält unter Verifikation die drei Paarungen fest, und die Proben tragen: (a) Anker —
jeder `liegt in`-Zielort der Welle trägt `seit wave-001-geruest-und-gates` (`AGENTS.md` §3.1 und §4,
`.claude/commands/implement-slice.md`, `.claude/commands/plan-welle.md`); für `slice-001` selbst gibt es keinen, der
Lerneintrag ist eine Spec-Lücke ohne Zielort. (b) Folge-Slice — `slice-036` liegt als Datei in
`docs/plan/planning/done/wave-001-geruest-und-gates/`; die vier genannten Folge-Slices der Welle (`slice-049`,
`slice-064`, `slice-069`, `slice-070`) liegen in `open/`. (c) Register — jedes Verzeichnis unter
`docs/plan/planning/observations/BEO-ALL/` trägt ein nicht leeres `evidence/`. Das Kästchen bleibt im eingefrorenen
Archiv offen; der Slice weist es als Aufgabe der Welle aus, die Welle hat sie erledigt.

## Review-Befunde und ihr Ausgang (Tabelle R)

| Befund | Stufe | Ausgang | belegt in |
|---|---|---|---|
| M1 bis M3 (Stufe 1) | MEDIUM | Messbericht Stufe 1 berichtigt (`c4fbff3`) | `messbericht-slice-001-stufe-1.md` |
| M1, M2, M3 (Stufe 2) | MEDIUM | behoben, Nachmessung §8, `min(2, 1/f)` | Nachschau, Zeile je Finding |
| N1 (Nachschau) | MEDIUM | Nachtrag im Messbericht, „nicht entschieden“ | Nachtrag, 1. Punkt (siehe F-4) |
| L1 bis L4, I1 bis I4 (Stufe 1) | LOW/INFO | Stichprobe L2, L3, L4: im Bericht eingearbeitet oder als Grenze | Stufe-1-Bericht §1, §3, §8 |
| L1, L2, L3 (Stufe 2) | LOW | behoben; L3 zur Hälfte, Rest in F-1 | Nachschau |
| N2, N3 (Nachschau) | LOW | Nachtrag, README „Zwei Stände“ | Nachtrag; `1762d32` liegt auf `main` |

Kein HIGH in den drei Berichten. Jedes MEDIUM hat einen Ausgang. Der offene Rest von Stufe 2 L3 (zwei Risiken der
Latenzmessung in §6 ohne Ausgang) ist der Gegenstand von F-1.

## Plan-vs-Code-Diff (§3)

| Zeile der Datei-Tabelle | Heute | Abweichung |
|---|---|---|
| Wegwerf-Prototypen mit Protokollen unter `docs/plan/adr/belege/0023/` | vorhanden: `audit-kette-pg19/`, `neuberechnung-kotlin-pg19/` mit `src/`, Plänen, Protokollen | keine |
| Messbericht unter `docs/plan/planning/` | liegt unter `docs/plan/adr/belege/0023/` | ja, siehe F-5 |

„Ansatz“ gegen die Lieferung: Umgebung nach `SPEC-188` und Zuteilungen ✓; Skalierung mit einem und zwei Replikaten,
je Rückschreibung ein Ereignis an der Kette des Mandanten ✓ (Prüfung „Kette lückenlos“ in jedem Lauf); Driving Ports,
Target und Messbestand über Ports liegen bei `slice-036` ✓. Stufe 1 (SQL, ohne Target, Beleg unter `belege/0023/`) ✓,
Stufe 2 (Kotlin, 10.000 Aufträge) ✓. Das Budget (60 und 120 Agentenminuten) ist nicht prüfbar; die Closure-Notiz
nennt allein die Wartezeit von rund neun Stunden. Spätere Änderungen anderer Slices: `MR-001` nennt den Ablageort der
Messberichte seit `7c5d6cb`; `slice-043` legt mit `skalierung-slice-043/` eine vierte Probe in dasselbe Verzeichnis;
beides ist keine Abweichung des Slice.

## ADR-Konformität der Bezüge (§1)

- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md): `Proposed`, damals und heute.
  `d6d29cd` hat einen Abschnitt „Belege“ ergänzt, während sie `Proposed` war; das ist keine Überschreibung einer
  Accepted-ADR (`AGENTS.md` §3.5). Die Messung stützt die Entscheidung nach dem eigenen Wortlaut nicht; der Bericht
  reicht die Frage an den Architect. Heutiger Stand: Der Abschnitt führt vier Messungen.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md): `Proposed`. Der Bericht nennt den Trigger (§10);
  die ADR führt ihn heute zur Spezifikation `SPEC-203` Nr. 2 a). Keine Verletzung.
- [MR-001](../../harness/conventions/MR-001-belege-der-adrs.md): Ablage der Belege folgt der Adaption (Skripte,
  Protokolle, Messberichte, `README.md` mit Image-Digest je Probe). Kein `@Suppress`, keine Zugangsdaten gefunden.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): Der Diff ändert allein
  Dateien unter `docs/` und eine Markdown-Datei; der Beleg der drei Durchstich-Targets ist nicht verlangt. Die
  Closure-Notiz führt keinen, und das ist richtig.

## Befunde

Kein HIGH, 2 MEDIUM, 4 LOW, 4 INFO.

### F-1 MEDIUM — Drei von fünf Risiko-Ausgängen tragen nicht

- **Zusage:** §2 „Jedes Risiko aus §6 trägt einen Ausgang“; Modul 5 §Offene Risiken: drei geschlossene Ausgänge,
  *eingetreten* nennt Carveout oder Folge-Slice mit Kennung, *weiter offen* wandert ins Register, und „Urteil bleibt,
  ob der eingetragene Ausgang trägt“.
- **Beleg:**
  - Risiko 3 („Große Änderungen … an der Aufwandsgrenze abgewiesen“) und Risiko 4 („Das Laden des Bestands dauert so
    lange …“) tragen „eingetreten: slice-036 (dorthin übergeben, nicht gemessen)“. Eingetreten ist nichts: `slice-036`
    §7 führt Risiko 1 als *entfallen* („Der Bestand lud in einem Lauf in 39 Minuten“) und Risiko 2 als *weiter offen*,
    „Nicht eingetreten: Gemessen ist es nicht (Messbericht §8)“.
  - Das Register hält Risiko 3 als `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`, Stand `offen`, Beleg
    `evidence/slice-001.md`: „Risiko in §6, ungemessen an `slice-036` übergeben“. Der Ausgang im Slice sagt
    *eingetreten*, das Register *offen*.
  - Risiko 1 („Serialisierung je Mandant begrenzt den Durchsatz der Mutationen unter den Zielwert“) trägt
    „eingetreten … die Skalierung ist bei rechterelevanten Werten verfehlt“. Verfehlt ist die Quote nach
    [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung); die Mutation hält ihren
    Zielwert nach `slice-036` (Messbericht §7: p95 14,3 ms gegen 500 ms,
    [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance)). Der Ausgang beantwortet ein anderes Risiko als das
    genannte.
- **Folge:** Ein Leser der Closure-Notiz hält zwei Risiken für eingetreten, die niemand gemessen hat; die Stelle, an
  der sie offen sind (Register), kennt der Slice nicht als solche. Der Mangel liegt in der Form „übergeben“, die
  `.claude/commands/implement-slice.md` Schritt 24 seit der Closure der Welle ausdrücklich nicht als Ausgang gelten
  lässt (Folge-Slice mit Kennung oder Register).
- **Zuständig:** Planner. Die Slice-Datei ist eingefroren; eine Berichtigung bräuchte die Entscheidung, ob das
  Archiv fortgeschrieben wird oder die Results-Notiz die Ausgänge richtigstellt.

### F-2 MEDIUM — Closure ohne Verifikation

- **Zusage:** `.claude/commands/implement-slice.md` Schritt 24: „Erst wenn der Review konform **und** die Verifikation
  die DoD bestätigt hat, schließt der Planner“; Schritt 22 verlangt den Verifier für jeden Slice. Der Schritt steht
  seit dem Bootstrap vom 2026-11-21 im Ablauf.
- **Beleg:** §7 des Slice: „Ein eigener Verifikationslauf fand nicht statt.“ Die anderen Slices der Welle tragen einen
  Verifikations-Bericht (`slice-004`, `slice-005`, `slice-036`, `slice-045` bis `slice-047`); `slice-001` und
  `slice-003` nicht.
- **Folge:** F-1 und F-3 blieben bei der Closure unentdeckt; die Welle hat den Slice ohne den vorgesehenen Gegenleser
  abgeschlossen. Der Mangel ist offen benannt, nicht verdeckt. Dieser Bericht holt die Verifikation nach, setzt aber
  den Zustand der Closure nicht zurück.
- **Zuständig:** Planner (Prozess).

### F-3 LOW — `make gates` am Stand der Closure nicht belegt

- **Beleg:** B3. §7 des Slice, die Reports und die Commit-Nachrichten nennen keinen Lauf; `AGENTS.md` §6 verlangt für
  einen Beleg mit Commit einen Commit auf dem Hauptzweig.
- **Mildernd:** Die Welle-Verifikation fuhr `make gates` Exit 0 auf `18eff96`, das den Stand des Slice enthält.
- **Grenze:** Ich habe `make gates` nicht gefahren (Auftrag). Der Slice ändert nichts, was ein Gate außer dem
  Doku-Gate liest.

### F-4 LOW — Der Messbericht trägt in §1 und §10 eine Aussage, die erst der Nachtrag zurücknimmt

- **Beleg:** §1 („Bei Basisarbeit erreicht kein gemessener Schnitt … die Quote 1,6“) und die §10-Zeile zu
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) („**Nicht erreicht** bei
  Basisarbeit … gebündelt höchstens 1,59 / 1,26“) stehen unverändert. Der Nachtrag (Ende des Berichts) sagt: für nicht
  rechterelevante Werte „nicht entschieden“ (Quote 1,595, 3 von 5 Paaren ab 1,6, 2000 statt 10.000 Aufträge) und
  „diese Punkte gehen den Aussagen weiter oben vor“. Die Closure-Notiz und die Results-Notiz führen die richtige
  Fassung.
- **Folge:** Die Zusage-Tabelle, die D2 trägt, ist nur zusammen mit dem Nachtrag richtig. Das Kopfstück verweist auf
  den Nachtrag („Zur Berichtigung … siehe den Nachtrag“); deshalb LOW.

### F-5 LOW — §3 des Plans nennt für den Messbericht einen anderen Ort als die Lieferung

- **Beleg:** §3, Zeile 2: „Messbericht unter `docs/plan/planning/`“. Geliefert und in der Closure-Notiz genannt:
  `docs/plan/adr/belege/0023/messbericht-slice-001.md`, verschoben in `10911fb` nach
  [MR-001](../../harness/conventions/MR-001-belege-der-adrs.md). Die Nachschau hatte §3 vor dieser Verschiebung als
  „passt zur Lieferung“ geprüft.
- **Folge:** Der Plan weicht vom Ort ab; die Begründung liegt in `MR-001` und im Commit, die Closure-Notiz nennt den
  richtigen Pfad. Kein Beleg geht verloren. Unter LOW wegen des nicht nachgezogenen §3.

### F-6 LOW — Das Register war zur Closure unvollständig und ist später ergänzt

- **Beleg:** §7 nennt eine neue Klasse (`messaufbau-legt-offene-entscheidung-fest`). Die Reviews tragen mindestens drei
  weitere Klassen mit Fundstelle in `slice-001`: `aussage-ueber-den-messumfang-hinaus` (Nachschau N1),
  `messung-unter-fremdlast` (Messbericht §2, Nachschau) und `beleg-und-gelaufener-stand-getrennt` (Nachschau N3); dazu
  das Risiko `grosse-aenderung-an-der-aufwandsgrenze`. `evidence/slice-001.md` dieser Klassen stammt aus den Closures
  von `slice-036` (`447f41f`) und `slice-043` (`b51c4e0`); `slice-036` §7 sagt es ausdrücklich („dort nicht
  eingetragen“).
- **Folge:** Zähler stiegen verspätet; die Schwelle 3× hätte früher erreicht sein können. Heute vollständig: Alle vier
  Klassen führen `evidence/slice-001.md`.

### INFO

- **I-1** Der Auftrag „kein Self-Review“ (D4) ist an der Rollenangabe der Berichte festgemacht; dass der Lauf in
  anderem Kontext stand, bestätigt kein Artefakt außer den Berichten selbst.
- **I-2** Die Spec-Lücke aus §7 hat heute einen Träger (`ec86c43`, `SPEC-203` Nr. 2 a) bis e)), den die frozen
  Closure-Notiz nicht nennt; die Regel „Träger als Kennung“ gilt erst seit der Closure der Welle und war bei der
  Closure des Slice nicht in Kraft.
- **I-3** Das Kästchen D9 steht im Archiv offen. Das ist so gewollt; die Welle hat die Paarungen geprüft (B9).
  Auffällig ist allein, dass die Results-Notiz in (b) nur die Folge-Slices in `open/` nennt, nicht `slice-036`.
- **I-4** `1762d32` (Stand von Hauptreihe, Stufen und Nachtrag) liegt auf `main`; der Verweis der Belege trägt.

## Grenzen — was nicht gefahren oder nicht geprüft wurde

- Kein `make gates`, kein Messlauf, kein Docker, kein Netz, kein Bau der Prototypen; die Durchstich-Targets nicht
  gefahren (nicht verlangt, siehe
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) oben).
- Protokolle sind per Auswertung gegen den Bericht gehalten (Stichproben der Quoten, Mediane der Kettentabelle,
  Lauf-Zählung), nicht Zeile für Zeile; die p95-Spalten von §6 und §7 nur zum Teil.
- Ob der abgelegte Prototyp-Code derjenige ist, der lief, ist nicht prüfbar (so schon Stufe 2 und Nachschau);
  der erste Stand liegt nur über `1762d32`.
- Das Agentenminuten-Budget der Stufen ist nicht prüfbar.
- Das Archiv wurde in eine Wegwerfablage entpackt und nicht verändert; die Slice-Datei im Repo ist die Kurzfassung.
- Die Spezifikation habe ich nur an `SPEC-188`, `SPEC-190` und `SPEC-203` gelesen.

## Prüfung des Berichts

`make docs-check-host` nach dem Schreiben: zwei Formfehler dieses Berichts (Zeilenlänge, ungelinkte Kennung) behoben,
Lauf danach `d-check: 511 Datei(en) geprüft, 0 Befund(e)`. Zwei Zeilen über 120 Zeichen tragen allein einen langen
Link-Pfad und sind vom Gate ausgenommen.
