# Verifikation: slice-128 — 2026-12-03

**Rolle:** Verifier (gleiche Maschine, anderer Kontext, Modul 8 und Modul 11). Frage: Bauen wir es richtig, gemessen an
DoD, Plan und der Entscheidung des Operators — nicht: Ist der Diff gut (Review), nicht: Ist es das Richtige
(Validierung). Nichts ist repariert; der Bericht geht an den Planner.

**Gegenstand:** Zweig `slice-128` nach Rebase auf `main`, Stand `eb7f4566`; Lastenheft-Commits `9698aa4b` und
`545de974`, Slice und Roadmap `4588b6a5` und `eb7f4566`. Code im Diff: keiner (Lastenheft, Slice, Roadmap, Wellen-Plan,
Reports, Slices `slice-134` bis `slice-147` aus dem Basisstand).

**Eingang:**
[Plan](../plan/planning/in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md) (§1 bis
§6), Entscheidung des Operators 2026-12-03 (C ja, D1 und D-c, E-a, Bump 0.94.0, im
Plan §4 nachgetragen), [Review-Report](2026-12-03-slice-128.md) und
[Zweitlesen](2026-12-03-slice-128-lastenheft-zweitlesen.md), `git diff main...slice-128 -- spec docs/plan`.

**Selbst gefahren (Belege nicht übernommen):**

- `.harness/state/bin/d-check`: 1193 Dateien, 0 Befunde.
- `make gates` im Arbeitsbaum `/Development/open-iam-slice-128` auf `eb7f4566`: Exit 0 (letzte Zeile
  `stempel-check: Selbstprobe und Stempel gueltig`); der Lauf lässt den Arbeitsbaum sauber.
- Durchstich-Targets: nicht gefahren; der Slice ändert keine Datei außerhalb von `docs/`, `spec/` und Markdown
  ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht).
- Suche im hinzugefügten Text von `spec/lastenheft.md`: keine ADR-, Slice-, Wellen-, `SPEC-`-, `ARC-`-, `LF-`-,
  `THR-`- oder `SEC-`-Kennung und kein Wort „Spezifikation“ (Decken-Regel). Fließtext-Zeilen höchstens 120 Zeichen.

## Zusammenfassung

| Stufe | Zahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 4 |

## DoD-Zeilen gegen den Stand

| DoD-Zeile | Befund |
|---|---|
| C: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und Glossar nennen die Rückkehr | bestätigt; Wortlaut der Freigabe, Glossar führt zusätzlich [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) |
| D: [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) nennt den erklärten Verbraucher | bestätigt; D1 wortgleich; D-c abweichend, siehe MEDIUM-1 und MEDIUM-2 |
| E: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | bestätigt; Vorgabe und [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) wortgleich, Nachweis erweitert, MEDIUM-1 |
| Kopf 0.94.0, Historienzeile, keine Slice-/ADR-/Spec-Nennung | bestätigt (Kopf, Datum 2026-12-03, vier Spalten, `LH-*`) |
| `make docs-check` und `make gates` grün | bestätigt durch eigenen Lauf (d-check 0 Befunde, `make gates` Exit 0) |
| Review durchgeführt, Report liegt vor | Häkchen offen; Report liegt vor, gilt aber für den Vorstand, MEDIUM-3 |
| Closure-Notiz, Beobachtungs-Register, Risiken §6, Paarungen | offen, Planner (§7 trägt „offen bis zur Closure“) |

Die Closure-Notiz muss nach dem Plan die Folge für `SPEC-492` Nr. 8 (unverändert bei D1) und `SPEC-042` h)
(unverändert bei E-a) nennen; beide Antworten stehen unten unter „Nachzug in der Spezifikation“.

## Wortlaut gegen §1 und die Entscheidung

- **C:** [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und das Glossar „Audit der
  Installation“ nennen „die Rückkehr eines Messaging-Brokers zur
  Zustellung im Prozess“ neben der Abweichung der Dauerhaftigkeit. Entspricht dem Vorschlag; keine weitere Zusage.
- **D1:** Der Ausnahme-Satz in
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ist wortgleich zum
  Vorschlag.
- **D-c:** Der Vorschlag lautete „Ein Absturz des Prozesses vor der Rücknahme lässt das beim Restore angelegte Merkmal
  bis zur Rückkehr bestehen.“ Der Text lautet jetzt „Stürzt der Prozess ab, bevor das Framework das beim Restore
  angelegte Merkmal des Messaging-Brokers zurückgenommen hat, besteht es bis zur Rückkehr zur Zustellung im Prozess“
  und ergänzt am Satz zur Rückkehr „eine erfolgte Rückkehr steht im Audit der Installation
  ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f))“.
  Der Sinn bleibt; der Zusatz wiederholt eine Zusage, die f) mit C schon trägt, und fügt keine hinzu.
- **E-a:** [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Vorgabe) und
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) („Inhalt der Ereignisse“) tragen
  die
  Ausnahme im Wortlaut des Vorschlags. Der Nachweis von
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nennt nach `545de974` „Ereignissen,
  Audit,
  Protokoll, Telemetrie und Fehlermeldungen“ statt „Audit, Telemetrie und Fehlermeldungen“; die Orte sind die der
  Vorgabe, also keine Erweiterung der Zusage über den Slice, aber eine Abweichung vom Wortlaut der Freigabe.
- **Keine Erweiterung:**
  [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) ist unverändert;
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) u. a. führen weiter „nur Kennungen“ mit
  Verweis auf [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (siehe LOW-1). Der Diff
  enthält keine Zusage, die §1 nicht nennt.

## Behandlung der Findings aus Review und Zweitlesen

| Finding | Behandlung | Urteil |
|---|---|---|
| Review M-1, Zweitlesen M1 (Nachweis enger als Vorgabe) | im Lastenheft angeglichen (`545de974`) | Sache gelöst; Freigabe nicht belegt, MEDIUM-1 |
| Review M-2, Zweitlesen M3 (keine Akzeptanzkriterien) | weiter offen, `LF-128-1`, Zeile im Drift-Log, §6 | angemessen, INFO-1; Lücke E-a, LOW-1 |
| Zweitlesen M2 (Begriffe des Absturz-Satzes) | D-c umformuliert, „selbsttragend“ erklärt | nicht eingelöst, MEDIUM-2 |
| Review INFO-1, Zweitlesen L2 („des Messaging-Brokers“) | in §6 als Abweichung benannt | angemessen |
| Review LOW-1, Zweitlesen L1 (Rückkehr als Handlung) | gemindert durch den Zusatz zum Audit | offen, INFO-2 |
| Review LOW-2, LOW-3, Zweitlesen I3 | kein Ausgang im Slice | LOW-1 |

## Findings

### MEDIUM-1 — Abweichung vom freigegebenen Wortlaut bei E-a unbenannt, Freigabe der Angleichung nicht belegt

- `quelle`: [Plan §4 und
  §6](../plan/planning/in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md);
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) Nachweis
- `befund`: Die Freigabe lautet „im Wortlaut des Vorschlags“, und der Vorschlag nennt „Audit, Telemetrie und
  Fehlermeldungen“. `545de974` nennt zusätzlich Ereignisse und Protokoll. §6 führt als Abweichung allein D-c; weder §4
  noch §6 noch eine Review-Notiz nennt die Angleichung oder dass der Operator sie freigab. Das Review nannte sie
  ausdrücklich eine Rückfrage an den Operator, keine stille Korrektur.
- `szenario`: Ein Leser des Plans vergleicht den Text mit dem Vorschlag und findet eine ungenannte Abweichung; ob der
  Operator sie sah, steht nirgends. Die Entscheidung des Operators ist die Quelle der Zusage.
- `klasse`: DoD-Zeile „im Wortlaut der Freigabe“ gegen den Text, Abweichung ohne Beleg
- Folge (Planner): die Angleichung in §6 als Abweichung mit Ausgang eintragen und die Freigabe des Operators
  belegen (Nachricht, Zitat in §4) — oder die Angleichung als Rückfrage führen.

### MEDIUM-2 — „Selbsttragend“ ist für den Absturz-Satz nicht eingelöst

- `quelle`: [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen); Plan §6
  (Abweichung D-c), Review-Report INFO-1, Zweitlesen M2
- `befund`: §6 und der Commit nennen den Satz „selbsttragend (ohne den Begriff Rücknahme vorauszusetzen)“. Der Text
  sagt „zurückgenommen“, führt „das beim Restore angelegte Merkmal des Messaging-Brokers“ ein und nennt „die Rückkehr“
  im selben Absatz, in dem der nächste Satz die Rückkehr „nicht zugesagt“ nennt. Im Lastenheft hat „Merkmal des
  Messaging-Brokers“ keine zweite Fundstelle; gemeint ist offenbar der Zustand „nutzend“, den der Absatz davor
  definiert. Zudem sagt der Absatz „eine gescheiterte oder abgebrochene Initialisierung ändert daran nichts“, und der
  Absturz-Satz sagt für den Abbruch durch Absturz das Gegenteil, ohne „nutzend“ zu nennen.
- `szenario`: Zwei Abnehmer lesen „Merkmal“ als Nutzungsvermerk bzw. als beliebige Marke des Brokers; die Abnahme kann
  den Satz ohne die Spezifikation nicht prüfen, und die Spezifikation darf dem Lastenheft nicht vorgreifen.
- `klasse`: Behauptung („selbsttragend“, Ausgang „entfallen“) ohne Bestätigung im Text
- Folge (Planner): Ausgang in §6 ehrlich führen (weiter offen) oder den Satz mit dem Operator schärfen.

### MEDIUM-3 — „Review durchgeführt“ gilt für einen Vorstand des Lastenhefts

- `quelle`: DoD-Zeile 6; [Review-Report](2026-12-03-slice-128.md) Kopf („Gegenstand“)
- `befund`: Der Report prüft `7938e07a` und `91129e5f`; beide liegen nach dem Rebase nicht mehr auf dem Zweig (jetzt
  `9698aa4b`, `4588b6a5`), und `AGENTS.md` §6 verlangt für einen Beleg mit Commit einen Commit auf dem Hauptzweig bzw.
  den Vorgänger samt geänderten Dateien. Das Lastenheft hat sich danach geändert (`545de974`: Nachweis von
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Absturz-Satz und neuer Zusatz in
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), Historienzeile); diesen
  Stand hat kein
  Reviewer-Lauf gelesen. Der Zweitlesen-Report trägt dasselbe (Commit `7938e07a`).
- `klasse`: DoD-Verletzung (Beleg gilt für anderen Stand)
- Folge (Planner): Review des geänderten Texts (zweite Stufe) oder ein Vermerk in der Closure, welche Zeilen die
  Verifikation gelesen hat. Diese Verifikation hat Wortlaut und Decken-Regel gelesen (siehe oben), ersetzt das Review
  nicht.

### LOW-1 — Kriterien zur Ausnahme E-a ohne Ausgang

- `quelle`: [Review](2026-12-03-slice-128.md) LOW-2 und LOW-3,
  [Zweitlesen](2026-12-03-slice-128-lastenheft-zweitlesen.md) I3; Plan §6, Roadmap `LF-128-1`
- `befund`: `LF-128-1` nennt Kriterien zu
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und zum Ereignis in
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f); die Ausnahme der
  Korrelationskennung hat dort keine Zeile: weder der Negativfall zu „Inhalt der Ereignisse“ in
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) noch
  die Scanner-Kriterien, die den Scanner nach
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nur über Verweis erben. Die Sätze
  „nur Kennungen
  ([LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten))“ stehen an mehreren Stellen ohne
  die Ausnahme.
- `klasse`: Finding ohne Ausgang
- Folge (Planner): `LF-128-1` um E-a erweitern oder die Lücke in §6 als hingenommen mit Warum führen.

### LOW-2 — Doppelte Zusage zum Audit der Rückkehr

- `quelle`: [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)
- `befund`: „eine erfolgte Rückkehr steht im Audit der Installation“ steht in
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und, über C, in f).
  Zwei Fundstellen für dieselbe Zusage driften beim nächsten Change Request gegeneinander; der Satz in
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) gehört nicht zum
  freigegebenen Wortlaut (MEDIUM-1).
- `klasse`: Wiederholung statt Verweis (Kennung statt Text liegt schon am Ende des Satzes)

### INFO-1 — Offene Akzeptanzkriterien sind angemessen geführt

Das Muster stimmt: Ausgang „weiter offen“ in §6 mit Träger, Trigger und Folge; die Zeile `LF-128-1` steht im
[Drift-Log der Roadmap](../plan/planning/in-progress/roadmap.md); der Slice schließt Kriterien aus (§1), und keine neue
Slice-Datei entsteht. Die Zahl
`slice-148` stimmt: Der höchste vorhandene Slice ist `slice-147` (Wellen-Plan `wave-002-ports`, `slice-134` bis
`slice-147`), und die Roadmap-Zeile zu diesem Schnitt sagt, dass die „ab `slice-134`“-Folgen damit später beginnen.

### INFO-2 — Rückkehr „nicht zugesagt“ neben „bis zur Rückkehr“

Der Absatz bleibt lesbar, aber die Lesart „keine Zusage, dass der Weg besteht; wenn, dann auditiert“ steht nicht im
Text. Kein Widerspruch zu den Zusagen von C; zusammen mit MEDIUM-2 vom Operator zu schärfen.

### INFO-3 — Nachzug in der Spezifikation: nicht nötig, kein Widerspruch

- [`SPEC-492`](../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter) Nr. 1, 7 e) und 8: tragen D1, C
  und das Audit der Rückkehr; Nr. 7 a) nennt den Absturz („läuft
  keine Rücknahme, und der Datensatz besteht bis zur Rückkehr“) und deckt D-c.
- [`SPEC-428`](../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 3 d) und die Zeilen zum
  Absturz: dieselbe Aussage; der Lastenheft-Satz hängt nicht mehr am
  Schweigen der Spezifikation.
- [`SPEC-123`](../../spec/specification.md#spec-123--audit-ereignis) f) („nur Kennungen und keine
  Klartext-Personendaten“) nennt die Ausnahme nicht, widerspricht ihr
  aber nicht: Die Korrelationskennung ist eine Kennung.
  [`SPEC-042`](../../spec/specification.md#spec-042--security-context) h) nennt die Verantwortung des Festlegenden
  nicht (nur die Form und „der Wert steht in keinem Log“ bei ungültiger Form, das die Ausnahme nicht berührt). Beide
  Stellen dürften die Ausnahme nennen; das ist Wahl, keine Pflicht, und die Closure sagt „keine“ oder benennt sie.

### INFO-4 — Feldname im Lastenheft

„Span-Attribut `correlation_id`“ steht in
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) und
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); es ist ein Feldname der
Technik-Schicht. Wortlaut aus der Freigabe, deshalb kein Befund des Diffs; die Ebenen-Frage bleibt beim Operator.

## Offen, Planner

Closure-Notiz (§7), Beobachtungs-Register, Ausgänge der Risiken in §6, die drei Paarungen, Häkchen der DoD-Zeile
„Review durchgeführt“ und der Folgen zu MEDIUM-1 bis MEDIUM-3.

