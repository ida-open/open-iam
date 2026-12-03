# Verifikation slice-028: Abweisung am Aussteller und Ausgang des Laufs — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
den Report des Reviews (`docs/reviews/2026-12-03-slice-028.md`, Stand `04caecba`, F-1 bis F-12), das Lastenheft
([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) und Baseline-Regelwerk
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang. Gegenstand sind die Spec-Commits `fe2cc105` und `98b8c2f5`, die Plan-
Commits bis `f8e4fe89` und `slice-129` in `open/` (`dd93251a`, `f8e4fe89`).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Es gibt keinen Produktcode im Gegenstand; die Aussagen
„gemindert“ und „offen“ sind gegen `SPEC-241`, `SPEC-236`, `SPEC-004`, die Pflichtfälle, die Anleitung und das
Lastenheft selbst gelesen, nicht aus dem Review übernommen. Es lag kein Sensor-Beleg des Implementers vor; gefahren
ist `make docs-check-host`. Kein Fall von `PSEUDO-E2E-014` oder `-017` ist gelaufen (der Fall braucht Code und
Testumgebung); ein Rot-Beleg („Bewusstes Brechen“) ist deshalb nicht möglich, und der Plan sagt das in §3
(„Gesehen wurde das nicht“).

**Stand:** `f8e4fe89`, zugleich `origin/main`. Arbeitsbaum detached, außerhalb des Repos.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die Liefer-Punkte der DoD sind im Stand erfüllt, soweit sie zusagen: NS2-M-3 hat Festlegung, Vorrang,
Übergang, benannte Grenze, Pflichtfälle und Anleitung; NS2-M-1 und NS2-M-2 stehen im Plan mit dem Ausgang „offen“ und
dem Träger `slice-129`, und keine DoD-Zeile sagt Ungebautes zu. Von F-1 bis F-8 ist keiner offen geblieben; F-1 trägt
einen Rest (L-2). Ein MEDIUM: §1 des Plans (Ziel, Abgrenzung, Szenario) ist hinter dem Stand von §3 zurückgeblieben.
Kein HIGH.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 3 | 6 |

## Findings

| # | Stufe | Pfad · Anker | Befund |
|---|---|---|---|
| M-1 | MEDIUM | `slice-028-…md` §1 · „haben einen Ausgang in der Spezifikation“, „trifft dieser Slice mit dem Architect“, „Ausdrücklich NICHT“ | §1 ist nicht auf den Stand von §3 nachgezogen: Das Ziel sagt, die drei MEDIUM hätten „einen Ausgang in der Spezifikation“ (zwei haben ihn in `slice-129`), das Szenario zur Kette sagt, die Entscheidung der Minderung treffe „dieser Slice mit dem Architect“ (sie ist getroffen, Option 1, und liegt bei `slice-129`), und „Ausdrücklich NICHT“ nennt Lastenheft-Änderung, Register-Einträge und die Spec-Änderung zu NS2-M-1/-2 nicht — sie stehen nur in §3 und der DoD. Wer §1 liest, erwartet sie als Lieferung. Die DoD selbst sagt nichts Ungebautes zu. |
| L-1 | LOW | `slice-028-…md` §3 · „(die Stelle nennt `SPEC-004` b) nicht beim Namen“ | Die Aussage ist falsch: `SPEC-241` Nr. 2 b) schreibt „(Ausnahme zu SPEC-004 b) für diesen Lauf)“, und die Historie-Zeile vom 2026-12-03 nennt „Ausnahme zu SPEC-004 b)“. Der Plan beschreibt die Spec falsch (Festlegung selbst ist in Ordnung). |
| L-2 | LOW | `spec/specification.md` · `PSEUDO-E2E-017` (g), erster Teil | F-1 verlangte „VAULT V1/V2 und Siegelzeile“. V1/V2 stehen; die Zeile (`SPEC-236` Nr. 7) nennt (g) nicht. Die Festlegung macht den Schlüssel der Zeile zum Maß des Zwischenzustands, der Fall sagt nur „während allein Instanzen V1 als aktiven nennen“ und nicht, wie die Zeile auf V2 kommt, wenn keine Instanz V2 aktiv führt (der Abgleich schreibt die Zeile nur auf den Schlüssel seiner Sicht, `SPEC-236` Nr. 7 d)). Aufbau des Falls lässt zwei Lesarten. |
| L-3 | LOW | `slice-028-…md` §6; `SPEC-241` Nr. 2 b) | Der Auftrag fragte, ob §6 „zählt weiter als Versuch, kein eigener Fall“ für Providerfehler und Siegelungsgrenze als Grenze führt: Er führt es nicht (§6 hat drei Punkte, keiner nennt sie; `grep` nach „Provider“, „Siegelungsgrenze“, „kein eigener Fall“ im Plan: kein Treffer). Die Spec sagt „zählen als Versuch“, und kein Fall prüft es (Review F-11, INFO). Ein Risiko ohne Zeile bleibt ohne Ausgang. |
| I-1 | INFO | Plan §3 „Nummernblock“ | Beleg zu F-10 nachgeholt: `THR-090` bis `THR-094`, `SEC-111` bis `SEC-115`, `E2E-056` bis `E2E-058` stehen in `spec/` nicht (`E2E-056` nur als `POL-E2E-056`, anderes Präfix); `THR-095`/`SEC-116` (und `-096`/`-117`) trägt `slice-029`, die Blöcke grenzen ohne Überlappung. ADR 0087 liegt in der Lücke unter `0089` (`slice-029`); kein Plan in `open/`, `next/`, `in-progress/` nennt 0084 bis 0088. Der Plan sagt „keine Nummer ist vergeben“ — stimmt. |
| I-2 | INFO | `PSEUDO-E2E-014`, Erwartung | Der Vorrang (fehlender gebrauchter Schlüssel geht vor) ist für `VAULT` mit Erwartung „zählt“ gepinnt (`-017` (g), zweiter Teil), für `MAC` nicht: Die Erwartung für „S2 fehlt in `keys`“ sagt „enden“, nicht „zählt“. |
| I-3 | INFO | `slice-028-…md` §8 | Überschneidung mit `slice-029` (ändert `SPEC-241` Nr. 2 und Nr. 3, `SPEC-236` Nr. 7 e)) steht nicht in §8 (Review F-9 unverändert). Widerspruch gesucht, keiner gefunden: siehe unten. |
| I-4 | INFO | `roadmap.md` | Die Roadmap nennt weder `slice-028` noch `slice-129` noch NS2-M-1/-2/-3 (`grep`); beide Slices sind ohne Welle, eine Pflicht dazu steht nicht. |
| I-5 | INFO | Plan §3 · „Gegenbeispiel zu NS2-M-3“ | Beide Gegenbeispiele sind nicht ausgeführt; der Plan sagt es. Belegt ist allein die Annahme durch das Doku-Gate. |
| I-6 | INFO | Plan §3/§6 · Grenze Dauer-Nichtnennen | Der Trigger „ein Betreiber meldet stehendes `processed`“ steht allein im Slice (§3, §6), nicht in Spezifikation oder Anleitung; mit der Closure geht das Zeitdokument nach `done/`. Als Spec-Festlegung ohne ADR trägt das (Technik ist fortschreibbar, die Grenze ist in Spec und Anleitung benannt); wer die Grenze als akzeptierte Bedrohung liest, braucht nach Modul 4 eine ADR mit Trigger. Urteil des Architects; hier nicht entschieden. |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. In der Datei ist kein
Kästchen gesetzt, nichts liegt in `done/`.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Ausgang je Bedrohung „Kette wächst ohne Grenze“ (NS2-M-1): Plan führt jede als „offen“ mit Träger `slice-129` (Punkt b); Register und Lastenheft-Gleichstand weiter offen | §3 Tabelle „Ausgang je Finding“: Zeile „NS2-M-1 (Aussteller) und Klasse NS2-M-1“, „weiter offen, Träger `slice-129` (Punkt b)“, „nicht umgesetzt“; `slice-129` §1 Liefer-Punkt 2 (b). Register unberührt (`THR-090`, `THR-091` fehlen in `spec/`), Lastenheft unberührt (Version 0.93.0, kein Commit von `slice-028` dort). Die Zeile sagt nichts Ungebautes zu: Das Ungebaute steht in ihr als „weiter offen“ | ja (eingeschränkt, wie die Zeile sagt); gegen §1 siehe M-1 |
| (2) | NS2-M-2: Plan führt Ausnahmeliste und Verträge mit Ausgang „offen“, Träger `slice-129` (Punkt a); Lastenheft-Gleichstand weiter offen | §3 Tabelle, Zeile NS2-M-2; `slice-129` Liefer-Punkt 1 (a) mit den drei Optionen und Empfehlung Option 1; Ausnahmeliste in [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) unverändert; `SPEC-300` Nr. 3 f) führt `IssuerRejectionPort` weiter | ja (eingeschränkt) |
| (3) | NS2-M-3: Spezifikation und Anleitung nennen, was ein Versuch auf nicht umgestellter Instanz bedeutet, mit Pflichtfall | `SPEC-241` Nr. 2 b) (Zählregel je Zweck, Vorrang, Übergang `RUNNING` nach `PENDING`, Rückführung per Compare-and-Set, `nextRunAt`, Grenze); `PSEUDO-E2E-014`, `-017` (g); `docs/user/pseudonymisierung.md` Schritt 3 deckt sich mit der Spec; Historie-Zeilen vom 2026-12-03 (zwei Zellen) | ja, mit L-1, L-2, I-2 |
| (4) | `make gates` grün | nicht gefahren. Geändert sind allein Markdown-Dateien unter `docs/` und `spec/` (jede Datei der `slice-028`-Commits geprüft: `spec/specification.md`, `docs/user/pseudonymisierung.md`, Plan-Dateien, Review); damit gilt die Ausnahme der Durchstich-Pflicht ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): kein Durchstich-Beleg verlangt. `make docs-check-host` Exit 0, 855 Dateien, 0 Befunde | teils (nicht gefahren) |
| (5) | Review durchgeführt, Report liegt vor, kein Self-Review | `docs/reviews/2026-12-03-slice-028.md` (Skill Version 9, Review w2, 0 HIGH, 6 MEDIUM, 2 LOW, 4 INFO; die Zählung deckt die Tabelle: F-1 bis F-6 MEDIUM, F-7, F-8 LOW, F-9 bis F-12 INFO) | ja |
| (6) | Doku-Update in `docs/user/`, soweit sich Verhalten ändert | `docs/user/pseudonymisierung.md` Schritt 3 (Zwischenzustand, Dauer-Nichtnennen, Vorrang) | ja |
| (7) | Closure-Notiz mit Steering-Loop-Lerneintrag | §7 „offen bis zur Closure“ in allen Feldern | nein (offen) |
| (8) | Beobachtungs-Register fortgeschrieben oder „keine“ in §7 | kein Eintrag unter `observations/` zu `slice-028` (`grep`); §7 offen | nein (offen) |
| (9) | Jedes Risiko aus §6 trägt einen Ausgang | drei Punkte, je mit Ausgang („weiter offen, Träger `slice-129`“ zweimal, „gemindert“ einmal); L-3 für den fehlenden Punkt zu Providerfehler/Siegelungsgrenze | teils (L-3; Ausgang der Punkte ist „weiter offen“, nicht abgeschlossen) |
| (10) | Paarungen (Anker · Folge-Slice · Register) | Folge-Slice: `slice-129` liegt; Register: offen; Anker: Closure steht aus | nicht prüfbar vor der Closure |

**Liste „Benannt statt gebaut“ / „Ausdrücklich NICHT“ gegen die DoD** (Register-Klasse
`BEO-ALL/dod-sagt-ungebautes-zu`): Die DoD sagt kein Lastenheft-Update, keinen Register-Eintrag und keine Spec-Änderung
zum Wachstum zu; sie führt sie ausdrücklich als „weiter offen“. Die zwei Spec-Zeilen des Plans-Kopfs („Berührte
Spec-Stellen“) nennen `SPEC-241` (geändert) und die Fälle: stimmt mit den Commits. Der Befund liegt in §1, nicht in der
DoD (M-1). Die Vorgänger-Grenzen (`slice-008`: Wachstum der Kette der Installation ohne `THR`-Kennung offen bei
`slice-028`) trägt jetzt `slice-129`; der Vorgänger sagt „bei `slice-028`“, `slice-028` sagt „Träger `slice-129`“ — die
Kette ist lückenlos, die Verweise zeigen auf existierende Dateien.

## Review-Befunde: wirklich behoben?

| Befund | Beleg | Ergebnis |
|---|---|---|
| F-1 (`MAC` und `VAULT`) | `SPEC-241` Nr. 2 b): „seines Zwecks (`MAC`: SPEC-236 Nr. 4 b); `VAULT`: der Schlüssel der Zeile nach SPEC-236 Nr. 7)“; `PSEUDO-E2E-017` (g) mit V1/V2, Anleitung ebenso | behoben; Rest L-2 (Zeile im Fall nicht genannt) |
| F-2 (Vorrang) | Spec: „Fehlt ein als gebraucht erfasster Schlüssel in `keys`, geht das vor: Der Versuch zählt“; (g) zweiter Teil: „der fehlende Schlüssel geht dem nicht genannten aktiven vor“; Anleitung „auch wenn sie den neuen nicht als aktiven nennt“ | behoben; I-2 für `MAC` |
| F-3 (Dauer-Nichtnennen) | Spec „bleibt der Lauf ohne Quarantäne in `PENDING`; ein Signal dafür gibt es allein im stehenden `processed` (Grenze)“; Anleitung „unbegrenzt `PENDING` … meldet es nicht“; Plan §3 und §6 mit Trigger; `ADR 0088` nirgends mehr (siehe unten) | behoben; I-6 zum Ort des Triggers |
| F-4 (Träger `slice-129`) | `in-progress/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md` liegt, Bezug [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)/[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), `ARC-056`, `ARC-082`; Plan nennt es in §3, DoD, §6; NS2-M-2 ist „weiter offen“, nicht „gemindert“ | behoben |
| F-5 (DoD gegen „nicht umgesetzt“) | DoD (1), (2) neu gefasst als „führt … mit Ausgang offen“, Gleichstand „weiter offen“; §3-Tabelle `spec/lastenheft.md` „nicht geändert“ | behoben |
| F-6 (Rate statt Summe) | Plan §3 „begrenzt die Rate je Fenster, nicht die Summe … höchstens (N+1) … rund 885.000 Ereignisse im Jahr“ (101 × 8.760 = 884.760); `slice-129` §1 Option 1 ebenso, mit dem Verlust des Angreifer-Nachweises und „welche, entscheidet der Operator“ | behoben, ehrlich geführt |
| F-7 (Zitat) | Plan §3 und `slice-129` nennen „Negative (Aussteller eines anderen Mandanten)“; Lastenheft Zeile 3073 trägt den Satz in diesem Kriterium | behoben (der Plan nennt an anderer Stelle „a) und Boundary“ nur als gelesen) |
| F-8 (`PENDING`/`RUNNING`) | Spec „der Lauf geht von `RUNNING` in `PENDING` zurück“; Anleitung ebenso; Zustandsmenge der Nr. 2 (`PENDING`, `RUNNING`, `COMPLETED`, `QUARANTINED`) | behoben |
| F-9 (INFO) | siehe I-3 | offen, INFO |
| F-10 (INFO) | siehe I-1 | Beleg nachgeholt |
| F-11 (INFO) | siehe L-3 | §6 führt es nicht |
| F-12 (INFO, ADR) | Plan §3: „Für den Zwischenzustand … keine ADR“; die Nummer 0088 als ADR in `docs/plan`, `spec/`, `docs/user/`: kein Treffer (`0089` ist die ADR von `slice-029`); ADR 0087 nur als Vorschlag zum Wachstum (§3, `slice-129` §1), nicht geschrieben | konsistent; Urteil zu „Ausnahme ohne ADR“ siehe I-6 |

## Ausgang je Bedrohung (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang)

| Bedrohung | Ausgang | Zuhause | Befund |
|---|---|---|---|
| NS2-M-3, Zwischenzustand zählt als Fehlversuch (Quarantäne durch die Umstellung selbst) | gemindert | Eigenschaft in `SPEC-241` Nr. 2 b) und Fälle `PSEUDO-E2E-014`, `-017` (g); Grenze benannt | trägt; Fall nicht gelaufen (I-5) |
| NS2-M-1, Kette wächst ohne Grenze (Aussteller und Mandantenverwaltung) | offen | `slice-129` in `open/`, `ARC-056` und `ARC-082`, Start-Trigger: Operator hat (a) und (b) entschieden **und** der Version-Bump ist freigegeben, ≤ 3 Liefer-Punkte (zwei) | trägt; die Hinnahme per ADR trägt nach Plan nicht (Kette ohne Grenze) |
| NS2-M-2, Ausnahmeliste | offen | `slice-129` Punkt a, `ARC-082` | trägt |

Ein ADR ist nicht nötig, solange keine Bedrohung „akzeptiert“ wird; die ADR-Vorschläge (0087) sind Folge der
Freigabe. Gegenprobe zu den drei Zuhausen: `grep` nach `THR-090`, `THR-091` in `spec/` (kein Treffer: der Plan führt sie
als „nicht umgesetzt“, richtig), ein Eintrag im Register zu einer Bedrohung, die der Plan als gemindert führt, existiert
nicht — die Minderung von NS2-M-3 ist eine Festlegung und ein Fall, keine `THR`-Zeile.

## Konsistenz Plan · `slice-129` · Roadmap · `slice-029`

- `slice-028` §3, §6 und DoD nennen `slice-129` je gleich (Punkt a: NS2-M-2, Punkt b: Wachstum); `slice-129` §1 Ziel
  und Liefer-Punkte nennen dieselben zwei, Optionen, Empfehlung und die Rate-Zahl stimmen wörtlich überein. §3 des
  Plans nennt als Reihenfolge „Spec-Änderung nach der Freigabe in eigenem Lauf, `slice-028` trägt sie, bis sie liegt“;
  der Plan von `slice-028` §3 nennt dafür die Freigabe als Start-Trigger in `slice-129`. Kein Widerspruch.
- Roadmap: keine Nennung (I-4).
- `slice-029` gegen `slice-028`: `SPEC-241` Nr. 2 ändert `slice-029` nur um `sealKeyId` (Absatz vor a)), Nr. 2 b) bleibt
  von `slice-028`; `SPEC-236` Nr. 7 a) ist unverändert, Nr. 7 e) trägt `slice-029`. `grep` nach „Zählregel“,
  „zählt nicht“, `PSEUDONYM_KEY_CHECK_INTERVAL` in `slice-029` und in der Spec: kein zweiter Wortlaut. `PSEUDO-E2E-020`
  und `-021` (von `slice-029`) liegen in der Reihe hinter `-017`; die Zählung (siehe unten) ist 21. Kein Widerspruch.

## Straten

| Prüfung | Ergebnis |
|---|---|
| ADR, `slice-`, `wave-`, Commit-Hash in den Zeilen, die `fe2cc105` und `98b8c2f5` in `spec/` hinzufügen | kein Treffer |
| `grep -i 'slice-[0-9]\|wave-[0-9]\|ADR-[0-9]\|ADR [0-9]'` über `spec/specification.md`, `architecture.md`, `lastenheft.md` | kein Treffer |
| Historie der Spezifikation (drei Zeilen zu `REKEY_VAULT` vom 2026-12-03) | zwei Zellen je Zeile (Spaltenzählung), kein ADR, kein Slice, kein Hash |
| `spec/lastenheft.md`, `spec/architecture.md` | von keinem `slice-028`-Commit berührt; Lastenheft 0.93.0 unverändert |
| `fe2cc105` und `98b8c2f5`: Kennungen in der Message | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); die Message von `fe2cc105` nennt `slice-028` (zulässig), keine `SPEC-`/`ARC-`-Kennung |

## Die zwei Spec-Commits, je ein Satz

- `fe2cc105`: Ein Versuch auf einer Instanz, die den erfassten aktiven Schlüssel nicht nennt, setzt `attempts` zurück
  und verschiebt `nextRunAt`, der Lauf `REKEY_VAULT` bleibt `PENDING`; die Fälle und die Anleitung folgen im Stand.
- `98b8c2f5`: Die Ausnahme gilt je Zweck für `MAC` und `VAULT`, der fehlende gebrauchte Schlüssel geht vor, der Übergang
  `RUNNING` nach `PENDING` und das Dauer-Nichtnennen sind benannt, `PSEUDO-E2E-017` (g) trägt beide Zweige.

## Zählungen nachgezählt

| Aussage | Nachgezählt |
|---|---|
| `PSEUDO-E2E`-Zeilen | 21 (`-001` bis `-021`), keine Doppelung; die Rückverfolgungszeile von [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nennt „`PSEUDO-E2E-001` bis `PSEUDO-E2E-021`“ |
| Fall (g) | ein Aufbau mit zwei Teilen (Zwischenzustand; V2 fehlt) in (a) bis (g), sieben Buchstaben |
| `MAX_RECALC_ATTEMPTS` 8, `PSEUDONYM_KEY_CHECK_INTERVAL` 60 s | `SPEC-007`, `SPEC-495` |
| „drei MEDIUM der zweiten Nachschau“ | NS2-M-1, -2, -3; Liefer-Punkte der DoD: drei (Grenze ≤ 3 gehalten); `slice-129`: zwei |
| 885.000 Ereignisse | 101 × 24 × 365 = 884.760, gerundet |
| Zählung des Reviews | 0 HIGH, 6 MEDIUM, 2 LOW, 4 INFO: gleich der Tabelle |

## Negativbefunde

- Gesucht, nicht gefunden: ein Verweis auf die ADR mit der Nummer 0088 in `docs/plan`, `spec/`, `docs/user/`; ein
  Spec-Dokument mit ADR, Slice, Welle oder Hash; ein Lastenheft-Commit in `slice-028`; eine Zusage in der DoD, die der
  Plan als nicht umgesetzt führt; ein zweiter Wortlaut der Zählregel in `slice-029`; ein gesetztes Kästchen vor der
  Closure; ein Register-Eintrag für `THR-090`/`THR-091`; ein Fall für Providerfehler oder Siegelungsgrenze (L-3).
- Nicht geprüft: `make gates` und `make test` (nicht verlangt, kein Code); die drei Durchstich-Targets (keine
  Nicht-Markdown-Datei außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` im Diff, Nr. 3 a) von
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  greift nicht); `slice-129` ist nicht reviewt (offen, kein Gegenstand).
- Lauf: `make docs-check-host` im Arbeitsbaum auf `f8e4fe89`, Exit 0, `d-check: 855 Datei(en) geprüft, 0 Befund(e)`,
  `build-tools-verify` und `environment-check` grün.
