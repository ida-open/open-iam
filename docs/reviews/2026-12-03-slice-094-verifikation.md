# Verifikationsbericht: slice-094 — 2026-12-03

**Vorbehalt:** Gleiche Maschine, anderer Kontext: Gebaut hat der Implementer-Lauf von w2, geprüft hat der
Verifier-Lauf in frischem Kontext (Vorbehalt nach Modul 8). Keine Behauptung des Plans oder der Historie ist
ungeprüft übernommen.

**Frage:** Bauen wir es richtig? — DoD, Plan gegen Diff, Entscheidungen. Nicht die Frage des Reviews (Diff gegen
Plan) und nicht die der Validierung.

**Gegenstand:** Plan
`docs/plan/planning/in-progress/slice-094-spec-luecken-aus-dem-review-identitaeten-und-governance.md`,
Stand `16c16dc3` (Kopf von `main` beim Start; `origin/main` ist inzwischen auf `bc13703a`, vier Dokumente ohne
Bezug zu diesem Slice: `slice-114`, `slice-125`, `CO-008`, Roadmap-Zeile). Commits mit „slice-094“: `61a486c6`,
`d1792b08`, `02714eca`, `fc2c0dc2`, `0d9fe4e9`, `04840734` (Review-Bericht), `a158e3f8`, `16c16dc3`; dazu `f1d2cbfc`
(„slice-133“, in `16c16dc3` wieder entfernt). Grundlage der Funde: `docs/reviews/2026-12-03-slice-094.md`.

**Arbeitsweise:** Wegwerfkopie `/Development/open-iam-ver094` (losgelöst, `16c16dc3`); das Hauptverzeichnis blieb
unberührt. Gefahren und gelesen sind die Belege selbst, nicht die Zusage des Implementers.

## Sensor-Belege (selbst gefahren)

- `make gates` in der Kopie: Exit 0 (680 Zeilen Ausgabe; zuletzt `stempel-check` gültig, `solid-check` 7 Befunde, 0
  FAIL). Die Kopie trug keine Werkzeug-Ablage; die Ablage des Hauptverzeichnisses war per Verweis eingebunden.
  Zusätzlich deckt `.harness/state/gates-passed.diffsha` des Hauptverzeichnisses den Baum von `16c16dc3` (gleicher
  Hash wie `tools/harness/working-tree-hash.sh` in der Kopie).
- `make docs-check-host` allein: `environment-check` bricht ab (d-check fehlt in der Kopie); stattdessen
  `/Development/open-iam/.harness/state/bin/d-check .` gegen die Kopie: 1140 Dateien, 0 Befunde (vor diesem Bericht).
- Durchstich-Targets ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)):
  nicht verlangt. Die Commits mit „slice-094“ ändern nur Markdown unter `docs/` und `spec/`; keine Datei außerhalb
  von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` ohne Endung `.md`. Kein Befund.
- Zellenzahl der Prüftabellen: je Zeile der dreizehn Fälle `GOV-E2E-040` bis `GOV-E2E-043`, `GOV-E2E-051` bis
  `GOV-E2E-053`, `IDN-E2E-051`, `IDN-E2E-052`, `QUE-E2E-051`, `QUE-E2E-052`, `BES-E2E-051`, `BES-E2E-052` genau
  3 Zellen; die Historie-Zeilen 2 Zellen.
- `uniq -d` über Kennungen der Prüffälle (`IDN`, `GOV`, `QUE`, `BES`), `SPEC`, `ARC`, `LH`, `SEC`, `THR`, `POL`,
  `REF-CT` und über die Überschriften `SPEC-*`/`ARC-*`: leer.
- Hinzugefügte Zeilen in `spec/` (alle vier Spec-Commits, 102 Zeilen): kein `ADR-`, `slice-`, `wave-`, kein Hash;
  keine Zeile außerhalb von Tabellen über 120 Zeichen.
- Lastenheft: kein Commit mit „slice-094“ berührt `spec/lastenheft.md`; `git diff` gegen den Stand: leer.
  Letzte Änderung der Datei: `80acba0a`.
- `slice-133` im Repo (`grep` ohne `.git`): Datei und Verzeichniseintrag entfernt; Treffer nur in Berichten als
  Protokoll (`docs/reviews/2026-12-03-slice-094.md`, `docs/reviews/2026-12-03-slice-123-verifikation.md` Zeile 90) —
  keine lebende Quelle (Plan, Roadmap, Spec) verweist darauf.
- Commit `16c16dc3`: Kennung
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten), keine `SPEC-`/`ARC-` in der Message,
  letzte Zeile `Co-Authored-By`.

## DoD, Punkt für Punkt

Quelle: §2 des Plans. Haken gelesen gegen ihren Beleg.

| Nr. | DoD-Zeile | Haken | Urteil |
|---|---|---|---|
| 1 | Punkt 1, Festlegungen M-1, M-2, M-3, L-2 | ja | bestätigt; Beleg zeigt auf `SPEC-312` Nr. 2 a), s. V-3 |
| 2 | Punkt 2, Pflichtfälle M-4 bis M-9 (+ M-1, M-2, Vorrang) | ja | bestätigt: neun Fälle vorhanden |
| 3 | Punkt 3, M-10, I-1, I-2, L-1 mit Ausgang | nein | Haken fehlt zu Recht; Wortlaut s. V-1 |
| 4 | `make gates` grün | ja | bestätigt (eigener Lauf, Exit 0) |
| 5 | Review durchgeführt, Report liegt vor | nein | Bericht liegt vor, Haken fehlt: Closure-Schritt |
| 6 | Doku-Update | ja | bestätigt, Randbefund V-4 |
| 7 | Closure-Notiz mit Lerneintrag | nein | §7 „offen bis zur Closure“ — erwartet |
| 8 | Beobachtungs-Register fortgeschrieben | nein | erwartet; `BEO-ALL/...` im Plan benannt |
| 9 | Risiken aus §6 mit Ausgang | nein | erwartet; Stand je Risiko steht in §6 |
| 10 | Drei Paarungen getragen | nein | erwartet, Welle-Closure |

Punkt 1: `SPEC-359` Nr. 7 a) (1), `SPEC-363` Nr. 8, `SPEC-312` Nr. 2 d) und `SPEC-314` Nr. 4 a) tragen die
Fassungen; die Buchstaben a) bis d) stehen in Dateifolge (a, b, c, d gelesen am Text, Zeilen 14503 bis 14535 der
Spezifikation). Punkt 2: `GOV-E2E-051`, `GOV-E2E-052`, `GOV-E2E-053`, `BES-E2E-052`, `QUE-E2E-052`, `IDN-E2E-051`,
dazu `QUE-E2E-051`, `BES-E2E-051`, `IDN-E2E-052`; jeder nennt eine Anforderung des Kriteriums, die gelesenen
Buchstaben tragen die Prüfung ([LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) f),
[LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) c),
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l),
[LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)).

## Plan gegen Diff

- Tabelle §3 des Plans gegen die Dateien der acht Commits: `spec/specification.md`, `spec/architecture.md`,
  `docs/user/zugriffe-verwalten.md`, `docs/plan/planning/in-progress/roadmap.md` — alle genannt, keine fremde
  Datei im Diff. Hinzu kommen Plan, Review-Bericht und die Entfernung von `slice-133` (kein Produktcode, keine
  Änderung des Lastenhefts).
- „Ausdrücklich NICHT“ (§1): Lastenheft unverändert; kein Widerruf der Ausnahme der Funktionstrennung, kein Abbruch
  eines Laufs gebaut (Suche nach Widerruf/Abbruch im Diff: nur die Lesart-Fragen `LF-094-3`, `LF-094-4`); H-1 bis
  H-4 nicht berührt. Bestätigt, mit der Abweichung V-1 am Ausgang dieser beiden Punkte.
- Vorgänger-Grenzen: `SPEC-224` Nr. 3 (Befehle bei fälligem Austritt) gegen `IDN-E2E-051` gelesen — der Satz
  steht schon (Zeilen 13226 bis 13229), der Fall belegt ihn und führt Gegenproben (C, D) und die Sperre (E, F).
  Kein Widerspruch zu `SPEC-308`, `SPEC-311`, `SPEC-386`.
- Decken-Regel: `spec/` ohne ADR-, Slice-, Wellen-Kennung und Hash in den hinzugefügten Zeilen.

## Funde des Reviews je Nummer

Bezug: `docs/reviews/2026-12-03-slice-094.md`. „ohne neue Lücke“ heißt: der Nachzug ist gegen die Nachbarstellen
gelesen.

| Fund | Stand | Beleg |
|---|---|---|
| F-1 Vorrang | behoben | `SPEC-312` Nr. 2 d) (Selbstbenennung, dann `ACCESS_DENIED`, dann c)), Nr. 2 a) verweist auf d); `SPEC-314` Nr. 4 a) auf Nr. 2 d); Sicht-Text; `IDN-E2E-052`; `SPEC-348` Nr. 10 und `SEC-50` unverändert und gleich; Lücke V-2 |
| F-2 Wortlaut | behoben | `SPEC-363` Nr. 8 sagt Klartext „wie es [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) wörtlich sagt“; `BES-E2E-051`; Gegenlesart nur in `LF-094-1` |
| F-3 Klammer | behoben | `SPEC-359` Nr. 7 a) (1): „INVALID nach Nr. 5 e) oder durch Schema oder Eindeutigkeit nach Nr. 5 h)“; Nr. 5 h) (Ausnahme Nr. 7 a)) gelesen; weiterer Grund neben der Validierung gilt |
| F-4 Aufbau | behoben | `QUE-E2E-051`, `QUE-E2E-052` nennen ersten Lauf, `LEAVE`, Schwellen, verschwundenen Datensatz |
| F-5 Gegenproben | behoben | `IDN-E2E-051` (A, B, C, D, E, F), `GOV-E2E-052` (zweite Identität bleibt) |
| F-6 Operator-Frage als Slice | behoben | `slice-133` entfernt; `LF-094-1` bis `LF-094-4` mit Trigger in Plan §6 und Roadmap-Zeile 160 |
| F-7 Satz gegen Fall | behoben | `SPEC-361` Nr. 2: „ein Wert ohne Rechtewirkung wirkt nie zu ihren Gunsten“; `QUE-E2E-052` wendet ihn an |
| F-8 Anforderungsverweise | behoben | `GOV-E2E-051` nennt [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) f) und `SPEC-313` Nr. 3, `QUE-E2E-052` [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h), `IDN-E2E-051` `SPEC-224` Nr. 3 |
| F-9 Distinguished Name | behoben | `LF-094-1` nennt Kontoname und Distinguished Name; `BES-E2E-051` führt beide |
| F-10 `ARC-*` am Slice | entfallen | Der Slice `slice-133` besteht nicht mehr; die Frage hat keinen Träger-Slice |
| F-11 Haken auf Entwurf | behoben | Punkt 3 nicht gehakt; Beleg-Zeile nennt den Grund |
| F-12 Reihenfolge ohne Fall | behoben | `IDN-E2E-052`, Fall 1 (Frist) und Fall 5 (ohne Zuordnung) vor `ACCESS_DENIED` |
| F-13 Aufzählung | behoben | `QUE-E2E-051`: Pflichtattribut, `CONFLICT`, doppelter Grund ergänzt; acht Fälle, Orakel „die ersten acht“ stimmt |
| I-1 Folge der Lesart | behoben | Plan §6, M-1: akzeptiertes Negativ mit Grund und Re-Evaluierungs-Trigger |
| I-2 Nummernlücke | behoben | Plan §6, Risiko „Nummern ab 051“: Ausgang entfallen, mit Erklärung |

## Funde der Verifikation

Kein HIGH. Zwei MEDIUM, drei LOW.

### MEDIUM

**V-1 — DoD Punkt 3, §1 und §4 nennen eine Ausgangs-Menge, die der Plan selbst verlassen hat.**
- Fundstelle: Plan §2 Punkt 3 („Ausgang (Fassung · eigener Slice in `open/` · entfällt)“), §1 „Ausdrücklich NICHT“
  zweiter Punkt („höchstens den Ausgang ‚eigener Slice in `open/`‘ oder ‚entfällt‘“), §4 Rückführung `in-progress` →
  `next` („der Punkt geht als eigener Slice nach `open/`“) gegen §6 und §7 (Ausgang „weiter offen, Träger
  Operator-Entscheidung“; M-10, I-1, I-2 als Lesart-Fragen).
- Befund: Die Frage zu M-10 und I-2 hat weder Slice noch „entfällt“, sondern „weiter offen“. Punkt 3 lässt sich
  nach seinem Wortlaut nie haken; wer §7 mit „gilt mit der Closure“ übernimmt, hakt gegen eine Menge, die er nicht
  trägt. Das ist ein Befund an der DoD, nicht am Code (Modul 4: *offen* ist ein Slice in `open/`; die Entscheidung des
  Operators, keinen Slice vor der Antwort zu führen, steht in `16c16dc3` und in Plan §6).
- Folge: Der Planner passt Punkt 3, §1 und §4 an („Lesart-Frage mit Trigger“ als vierte Form), bevor er haken kann.

**V-2 — `IDN-E2E-015` nennt den Anlegenden nicht; eine Lesart widerspricht dem Vorrang.**
- Fundstelle: `spec/specification.md` Zeile 15769, „Kampagne mit ihm als Prüfendem anlegen“ und Orakel „Der
  Principal mit Dienstidentität erhält `ACCESS_DENIED`, auch bei der Kampagne (`SPEC-312` Nr. 2 d))“.
- Befund: Steht der Principal der Dienstidentität selbst als Anlegender und Prüfender, trifft er sich als Principal
  selbst (`SPEC-348` Nr. 10: „noch sich selbst als Principal“) — nach dem neuen Vorrang in `SPEC-312` Nr. 2 d) ist
  das `SELF_APPOINTMENT_REJECTED` vor `ACCESS_DENIED`.
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)
  (Negative) sagt „eine Kampagne mit ihm als Prüfendem angelegt wird“, also von einem anderen Anlegenden;
  der Aufbau des Falls sagt es nicht. Der Fall trägt zwei Lesarten, eine davon liefert den anderen Code. Eingeführt
  mit `a158e3f8` (Vorrang), nicht vom Review benannt.
- Folge: Aufbau des Falls nennt den Anlegenden (eine dritte Person), oder das Orakel trennt die beiden Lesarten.

### LOW

**V-3 — DoD Punkt 1 zeigt auf die Stelle, die den Satz nicht mehr trägt.** Plan §2 Punkt 1 (Text und Beleg): „`SPEC-312`
Nr. 2 a)“ für die Angleichung zu M-3; sie steht seit `a158e3f8` in Nr. 2 d), Nr. 2 a) verweist nur dorthin. Der
Entwurf in §7 nennt richtig Nr. 2 d).

**V-4 — Anwenderdoku nennt `ACCESS_DENIED` ohne die Ausnahme.** `docs/user/zugriffe-verwalten.md` Zeile 522:
„`ACCESS_DENIED`, wenn ein Prüfender eine Dienstidentität ist.“ Nennt der Anlegende eine von ihm verantwortete
Dienstidentität, ist es nach `SPEC-312` Nr. 2 d) `SELF_APPOINTMENT_REJECTED`; der Abschnitt führt diesen Code nur
bei „Prüfende“ (Zeile 511) und sagt dort „nicht der Anlegende“. Widerspruch in der Reichweite, kein Falschsatz für
fremde Dienstidentitäten. Sonst widerspruchsfrei: `grep` nach `CAMPAIGN_INVALID`, `SELF_APPOINTMENT_REJECTED`,
`ACCESS_DENIED` in `docs/`: keine zweite Stelle zur Kampagne.

**V-5 — Das Sequenzdiagramm der Sicht kennt den Schritt der Dienstidentität nicht.** `spec/architecture.md` Zeile
2682 („Eingaben prüfen, danach prüfen, dass kein Prüfender der Anlegende selbst ist“); der Text darunter
(Zeile 2720 bis 2725) nennt `ACCESS_DENIED` an der richtigen Stelle. Kein Widerspruch, aber das Bild trägt weniger
als der Satz. Außerdem fehlt in `IDN-E2E-052` ein Fall mit beiden Arten zugleich (S und T benannt: erwartet
`SELF_APPOINTMENT_REJECTED`).

## Urteil

**Nicht bestätigt.** Die gehakten Punkte 1, 2, 4 und 6 tragen ihren Beleg; alle Funde des Reviews (F-1 bis F-13,
I-1, I-2) sind behoben oder entfallen, der Vorrang ist in Spezifikation, Sicht, Pflichtfall und Anwenderdoku gleich
gelesen, das Lastenheft ist unverändert, `spec/` ist frei von ADR, Slice, Welle und Hash. Offen sind V-1 und V-2:
die DoD kann Punkt 3 mit ihrem Wortlaut nicht tragen, und der Pflichtfall `IDN-E2E-015` hat eine Lesart gegen den
neuen Vorrang. Beides ist vor der Closure zu beheben (V-1 Plan, V-2 Spezifikation); V-3 bis V-5 dürfen mit
einem Ausgang in der Closure-Notiz stehen.
