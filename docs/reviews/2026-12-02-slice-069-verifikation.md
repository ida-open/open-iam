# Verifikation slice-069: Feldmenge der Gate-Berichte — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und
die Zusagen von `SPEC-074`, `SPEC-079`, `SPEC-081`, `SPEC-090`, `SPEC-111`, `SPEC-498` Nr. 5 mit
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung), nicht
gegen den Diff; den hat das [Review](2026-12-02-slice-069.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-069 w1, reviewt hat w2 (0 HIGH, 3 MEDIUM,
1 LOW, 5 INFO, Stand `d7b9625`); die Einarbeitung steht in `2b72041`, `be350c0`, `6904be9`, `29032d9`. Eine
Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge, §3 des Plans und der Review-Report.
Keine Aussage daraus ist ohne eigenen Lauf übernommen.

**Stand:** `29032d9`, Vorfahre von `origin/main`. Der Arbeitsbaum `/Development/open-iam-verif-069` (detached) war nach
allen Läufen und Mutationen sauber (`git status`: leer; `.harness/state` ignoriert). `docker ps` war vor jedem
Durchstich leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** Alle Liefer-Punkte der DoD sind bestätigt. `make solid-fixtures` (19 Beispiele, 36 Befunde), `make gates`
und die drei Durchstiche enden mit Exit 0. Von acht eigenen Mutationen sind fünf rot und drei grün; die drei grünen
liegen alle auf der benannten Grenze der Zählung. Befunde: 0 HIGH, 0 MEDIUM, 2 LOW, 2 INFO. Offen sind die
Closure-Punkte. slice-069 ist aus Sicht der Verifikation verifiziert, bis auf die Closure.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 2 | 2 |

## DoD Zeile für Zeile

| DoD-Zeile (§2) | Ergebnis | Beleg (eigener Lauf) |
|---|---|---|
| `SPEC-081` und `SPEC-111` nennen dieselbe Feldmenge, eine per Verweis; `SPEC-079` und `SPEC-074` führen die Felder von `SPEC-498` Nr. 5 und `SPEC-090`; eigener Commit an `spec/` | bestätigt, siehe V-2 | `SPEC-081` trägt `gate`, `status`, `befunde[]` mit `ruleId`, `modul`, `ergebnis`, `exceptionId`, im Quelltext `datei`, `zeile`, dazu `commit`/`artifactDigest` für ausgewiesene Gates; `SPEC-111` schließt mit „Berichte sind JUnit XML und JSON mit der Feldmenge von SPEC-081“ (Verweis). `SPEC-079` `ApiCompatibilityReport` führt `commit`, `artifactDigest`, `approvalAnchorDigest?`, `approvalMode?`, `approvalJustification?`, `approvals?`, `status`; `breakingChanges` heißt im Bericht `befunde[]`. `SPEC-074` `SupplyChainGateResult` führt `commit`, `artifactDigest` und die Genehmigungsfelder. `260aacb` und `2b72041` ändern allein `spec/specification.md` |
| JSON-Bericht von `make solid-check` führt jedes Feld; ein Fall in `make solid-fixtures` wird rot, wenn ein Feld fehlt | bestätigt | `bash tools/repo/solid-fixtures.sh` Exit 0: „19 Beispiele, 36 Befunde wie erwartet; 8 Ausnahme-, 10 Konfigurationsfälle und Prüfmenge ohne Kotlin Exit 2 vor den Werkzeugen, fremde Regel Exit 2 danach“ (Lauf mit Werkzeugen, 20 s). Fehlt ein Schlüssel, wird es rot (Mutationen unten) |
| `make gates` grün | bestätigt | Exit 0, 54 s. 28 von 30 stempelbaren Test-Einheiten übernommen, 2 als Stichprobe gefahren (`test-blf-rules-jdk25`, `test-open-iam-provisioning-jdk25`); `fixtures-architecture-check` und `fixtures-solid-check` mit passendem Stempel übernommen (Hash `a303931b…` gleich dem Stempel im Stand); `solid-check`: 7 Befunde, 0 FAIL; `stempel-check` gültig |
| Review durchgeführt, Report liegt vor | bestätigt | `docs/reviews/2026-12-02-slice-069.md`, w2, Stand `d7b9625` (Eingang des Reviews: F-1 bis F-9) |
| Doku-Update: `harness/sensors/solid-check.md` nennt die Felder des Berichts | bestätigt | Abschnitt Bericht: `gate`, `status`, `befunde[]`, je Befund `ruleId`, `modul`, `datei`, `zeile`, `ergebnis`, `exceptionId` (`null` ohne Ausnahme); Beispiele-Abschnitt und Grenze-Abschnitt nennen die Zählung und ihre Grenze. Sie entsprechen dem Verhalten (Mutationen M10, M12, M17) |
| Closure-Notiz mit Steering-Loop-Lerneintrag | offen | §7 trägt „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ in §7 | offen | steht in §7 nicht |
| Jedes Risiko aus §6 trägt einen Ausgang | offen | vier Risiken, alle mit „Ausgang: bei Closure“ |
| Die drei Paarungen prüft die nächste Welle-Closure | offen | Zusage an die Welle, nicht jetzt prüfbar |

Alle Kästchen in §2 stehen auf `[ ]`, auch die der bestätigten Zeilen; abzuhaken ist Sache der Closure.

## Mutationen

Gefahren in dem eigenen Arbeitsbaum an `tools/repo/solid-check.sh` (Zeilen 276 bis 285), je danach
`git checkout`; Lauf jeweils `bash tools/repo/solid-fixtures.sh` mit Werkzeugen. Die Grenze, an der gemessen wird:
Kopfkommentar, Sensor-Beschreibung und README-Zeile sagen übereinstimmend, die Zählung zähle je Schlüssel die
Vorkommen im ganzen Bericht, ordne keines einem Befund zu und prüfe weder Werte, Typen noch Aufbau.

| Mutation | Lauf | Meldung / Einordnung |
|---|---|---|
| `modul` → `komponente` (Befundfeld) | rot, Exit 1 | „fuehrt das Feld modul 0-mal, erwartet je Befund einmal (36)“ |
| `exceptionId` → `ausnahme` (Befundfeld; w1-Mutation) | rot, Exit 1 | „Feld exceptionId 0-mal … (36)“ |
| `status` → `state` (Kopffeld; w1-Mutation) | rot, Exit 1 | zwei Meldungen: die ältere Prüfung „traegt nicht status FAIL“ und die neue Zählung „Feld status 0-mal, erwartet einmal“ |
| `gate` → `tor` (Kopffeld) | rot, Exit 1 | ebenso zwei Meldungen; die neue Zählung „Feld gate 0-mal“ |
| `befunde` → `funde` (Kopffeld) | rot, Exit 1 | „Feld befunde 0-mal, erwartet einmal“; allein die neue Zählung fängt es (die ältere Prüfung liest nur bis `"status":"FAIL",`) |
| M10: zusätzlicher Schlüssel `extra` je Befund | grün, Exit 0 | benannte Grenze („ein zusätzlicher Schlüssel fällt nicht auf“) |
| M12: JSON ohne schließende Klammer (`]` statt `]}`) | grün, Exit 0 | benannte Grenze („prüft nicht den Aufbau“; im Sensor-Dokument ausdrücklich genannt) |
| M17: erster Befund ohne `exceptionId`, zweiter mit doppeltem | grün, Exit 0 | benannte Grenze („gleichen sich aus“). Eine erste, grobe Fassung (jeder Befund doppelt) war rot (72 statt 36); die gemeinte Fassung des Reviews gleicht sich aus |

Beschreibung gegen Verhalten: Der Kopfkommentar von `solid-fixtures.sh` nennt den Ausgleich und den zusätzlichen
Schlüssel als unbemerkt, das Sensor-Dokument zusätzlich den falschen Wert oder Typ, das JSON ohne schließende Klammer
und den Bericht mit Status `PASS` oder `ERROR`; die README-Zeile nennt „ohne Zuordnung, Werte, Typen“. Alle drei
Stellen stimmen mit dem Verhalten überein; die README-Zeile ist die kürzeste und nennt Aufbau und zusätzlichen
Schlüssel nicht, behauptet aber nichts Falsches.

## Spec-Seite

- **Widerspruch:** keiner. `SPEC-081` (Menge, Zusatzmenge, „Eine Artefaktversion trägt die Menge nicht“), `SPEC-079`
  (Versionen im Bericht, `breakingChanges` = `befunde[]`), `SPEC-074` (`commit`, `artifactDigest`), `SPEC-090`
  (Berichte „mit `commit` und `artifactDigest` des Release“), `SPEC-111` (Verweis auf `SPEC-081`) und `SPEC-498` Nr. 5
  (`approvalAnchorDigest`, `approvalMode`, `approvalJustification`, `approvals[]` mit `recordType`, `recordId`,
  `principals[]`, `keyIds[]`, `selfApproval`) widersprechen sich nicht. `SPEC-079` führt `gate` nicht im Typ, verweist
  für den JSON-Bericht aber auf die Feldmenge von `SPEC-081`; das ist gedeckt.
- **Straten:** Die geänderten Sätze nennen nur `SPEC-*`; keine Welle, kein ADR, kein Slice. `make docs-check-host`
  läuft vor dem Push (siehe Commit).
- **N-M-2 aus slice-031:** Die Verifikation von slice-031 hält fest, `SPEC-079` führe kein `approvalMode` und kein
  `approvals[]`, während `SPEC-090` es verlange (Lücke L-3, ohne Träger). Der Stand `29032d9` führt beides in
  `SPEC-079`, `commit`/`artifactDigest` in `SPEC-079` und `SPEC-074`. Die Lücke ist in der Spezifikation geschlossen;
  die Folgefragen (V-1, §6 des Plans) bleiben benannt.

## Pflichtlauf nach ADR-0071 Nr. 3

Der Diff ändert `tools/` (außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, keine Markdown-Datei);
die Ausnahme Nr. 3 a) greift nicht. Auf `29032d9`, `docker ps` vor jedem Lauf leer, nacheinander:

| Target | Exit | Fälle (aus `build/test-results`) |
|---|---|---|
| `make durchstich` | 0 | 33 (DurchstichTest 7, NeuberechnungTest 11, Provisionierungsspeicher 4, ProzessTest 11), 0 Fehlschläge |
| `make durchstich-keycloak` | 0 | 10 (KeycloakDurchstichTest), 0 Fehlschläge |
| `make durchstich-ganzer-weg` | 0 | 1 (GanzerWegTest), 0 Fehlschläge |

## Plan gegen Code (§3, §6)

- **§3 gegen den Diff seit dem Anspruchs-Commit (`f70b727`):** `spec/specification.md`, `tools/repo/solid-check.sh`
  (nur Kommentar), `tools/repo/solid-fixtures.sh`, `harness/sensors/solid-check.md`, `harness/README.md`,
  `stempel/fixtures-solid-check`, `tools/repo/environment-inventory.txt`, dazu Plan, Review und Verweis-Nachzüge in
  vier Planungsdokumenten. Die ersten fünf stehen in §3; Stempel ist Lauf-Erzeugnis (`AGENTS.md` §3.8). Das Inventar
  steht nicht in §3 (V-3). Der Code von `solid-check.sh` ändert sich nicht, wie §3 zusagt.
- **„Benannt statt gebaut“:** `contract-test` und `api-compatibility-check` führt die DoD nicht als geprüft; beide
  Targets stehen weder im Makefile noch in der README-Tabelle. Die DoD sagt nichts zu, was §1 oder §3 ausschließt
  (keine Berichte der beiden Targets, kein Text von `architecture-check`, kein Lastenheft).
- **§6:** vier Risiken, alle ohne Ausgang, „bei Closure“; das zweite (Pflichtfelder, `approvedBy?` gegen `approvals?`,
  Digest über mehrere Artefakte) deckt F-5 des Reviews, das dritte F-6, das vierte den fehlenden maschinellen Leser.
  Das erste Risiko (Artefaktversion) ist durch die Entscheidung des Architects in §3 beantwortet, steht aber ohne
  Ausgang da; die Closure schreibt ihn. Offene Träger: die Fragen nach `wave-008-release` (F-5) und das Grenzen-Trigger
  der Zählung im Sensor-Dokument.
- **Hard Rules:** `make solid-check` ohne Befund `FAIL`, 7 Befunde mit Ausnahme wie vorher; keine Inline-Suppression
  in den geänderten Skripten; `AGENTS.md` §3.4 (Straten) und §3.7 (Kommentare im Indikativ) in den neuen Kommentaren
  eingehalten; die Zeile `solid-fixtures` in `harness/README.md` nennt keine Zahl aus dem Bestand.

## Befunde

### V-1. LOW — der Bericht von `solid-check` trägt `commit`/`artifactDigest` nicht, die Grenze steht nirgends

`SPEC-081` verlangt `commit` und `artifactDigest` von „dem Bericht eines Gates, das der Release-Nachweis ausweist
(SPEC-090)“. `SPEC-090` gleicht „jedes Gate, das der Release-Nachweis als implementiert oder bestanden ausweist“
ab; `make solid-check` steht nicht in der Release-Zeile von `SPEC-088`, ob der Nachweis es ausweist, sagt keine Stelle.
Der Bericht von `solid-check` führt beide Felder nicht (§3: „trägt schon jedes Feld“), und weder §1 („Ausdrücklich
NICHT“), noch das Sensor-Dokument, noch §6 nennen das. Heute folgenlos, weil kein Release-Nachweis existiert; liest
`wave-008-release` die Menge wörtlich, entsteht entweder eine Lücke im Bericht oder eine Auslegung der Spezifikation
ohne Anker. Die DoD-Zeile „führt jedes Feld dieser Menge“ ist erfüllt, wenn „Menge“ die Kernmenge meint; die Zusatzmenge
ist bedingt. Kein Fehler am Code; eine Zeile unter „Benannt statt gebaut“ oder in §6 würde es tragen.

### V-2. LOW — der Spec-Commit nach dem Review ist nicht reviewt

Die DoD-Zeile verlangt einen „eigenen, reviewten Commit an `spec/`“. Reviewt ist `260aacb` (Stand des Reviews
`d7b9625`); `2b72041` schärft die Spezifikation danach nach (`commit`/`artifactDigest` als Zusatzmenge,
`breakingChanges` = `befunde[]`) und ist ein zweiter Commit an `spec/`, den keine Rolle außer dem Bauer gesehen hat.
Ich habe ihn gegen den Wortlaut der Befunde F-1 und F-2 und gegen die übrigen Stellen gelesen (siehe Spec-Seite) und
keinen Widerspruch gefunden; ein Review der Nachschärfung steht aus. Der Plan hält die Entscheidung des Architects
fest, was den Nachschärfungs-Inhalt trägt, nicht aber die Durchsicht des Commits.

### V-3. INFO — Plan §3 führt `tools/repo/environment-inventory.txt` nicht

Der Lauf ändert die Zeile `grep` des Inventars (`-o`, weil die Zählung es braucht). Das Review führt es als F-8 (INFO);
die Datei-Tabelle in §3 bleibt ohne die Zeile, obwohl der Commit `5408821` sie dem gebauten Stand folgen lässt.
`make environment-check-repo` lief in `make gates` grün.

### V-4. INFO — README-Zeile von `solid-fixtures` nennt weniger, als der Lauf fährt

Die Zeile nennt Befundmenge, Feldzählung und „ungültige Ausnahme je Exit 2“; Konfigurationsfälle, die Prüfmenge allein
aus Java und die fremde Regel fährt der Lauf unverändert weiter (10 Konfigurationsfälle in der Ausgabe) und das
Sensor-Dokument nennt sie. Die Zeile behauptet nichts Falsches; sie ist kürzer als der Bestand.

## Offene Closure-Zeilen (ohne Wertung)

Closure-Notiz mit Lerneintrag (§7 „Offen.“); Beobachtungs-Register oder „keine Beobachtung“; Ausgang je Risiko aus §6
(vier); Paarungen für die Welle-Closure; alle Kästchen in §2.
