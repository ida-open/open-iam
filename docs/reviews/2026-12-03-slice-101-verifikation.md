# Verifikation slice-101: Zähler und Kriterium des Entzugs bei Tresorausfall — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung). Gegenstand sind die Commits `626a687c`, `6b7638d9`,
`242d053b`, `e664bd0e`, `4bd61499` (erster Lauf), `d68f70cf`, `d49ba398`, `9db5cdcc`, `724e7b17`, `5886b98c`,
`8746a79d` und `d617c592` (zweiter Lauf, Nacharbeit nach Review und Nachschau); das Review
[`2026-12-03-slice-101.md`](2026-12-03-slice-101.md) und die Nachschau
[`2026-12-03-slice-103-nachschau.md`](2026-12-03-slice-103-nachschau.md) Teil A sind Eingang, nicht Beleg.

**Vorbehalt:** gleiche Maschine, anderer Kontext. Bau, Review und Verifikation liefen auf Maschine w2 durch Subagenten
(gleiches Modell), die Verifikation in einem eigenen Arbeitsbaum (`ver-101`) in frischem Kontext. Es hat kein anderer
Mensch gebaut, gelesen oder geprüft; das ist kein unabhängiger Prüfer im Sinn von Modul 8, und diese Verifikation
ersetzt keinen. Ein blinder Fleck, den das Modell teilt, kann allen drei Läufen entgehen. Keine Aussage des Plans, der
Commit-Nachrichten, des Reviews oder der Nachschau ist ohne eigenes Lesen am Text übernommen. Es lag kein Sensor-Beleg
des Implementers vor; gefahren ist `make docs-check-host`.

**Stand:** `d617c592` (`origin/main`). Der Arbeitsbaum trägt zwei ignorierte Symlinks unter `.harness/state/` (nicht
committet).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die drei Liefer-Punkte der DoD sind im Stand erfüllt, die zehn Funde des Reviews und die Funde A-1 bis
A-3 und A-5 der Nachschau sind am Text eingearbeitet, das Lastenheft ist unberührt. Die Nacharbeit führt einen
Widerspruch ein, den weder Review noch Nachschau sehen konnten: `SPEC-239` Nr. 2 e) (1) nennt ein
`DETERMINISTIC`-Attribut
als nicht rückführbare nötige Form, `d)` macht nur `TOKENIZED`-Attribute nötig (V-1, MEDIUM). Dazu sechs LOW und drei
INFO. Offen bleibt, was erst die Closure liefert, und die Lesart-Frage an den Operator.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 6 | 3 |

## DoD Zeile für Zeile

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | `SPEC-119` Nr. 3, Versuche b), `SPEC-210`, `SPEC-382` Nr. 7: ausgeführter Entzug bei nicht auswertbarer Policy zählt als Versuch, der Fehler weder als Versuch noch gegen die lesenden Wiederholungen; `PSEUDO-E2E-018` (g) bis (i) | `SPEC-119` Nr. 3 („Policy nicht auswertbar“): Entzug zählt als Versuch, Zustand und letzter Versuch wie `SPEC-239` Nr. 2 c) (2); Versuche b) und `SPEC-210` nennen den Policy-Fehler als Ausnahme; `SPEC-382` Nr. 7: „Hat der Versuch … einen Entzug ausgeführt, zählt dieser als Versuch“. (g) nennt die Zahl („mehr Wiederholungen, als `PROVISIONING_MAX_READ_RETRIES` und `PROVISIONING_MAX_ATTEMPTS` zusammen erlauben“), (h) den Weg zu `VERIFIED` mit zwei Versuchen, (i) ohne Entzug mit gleicher Zahl. `grep` „Fehler vor dem ersten schreibenden Aufruf“: alle Stellen in `spec/specification.md` tragen die Ausnahme oder betreffen einen Fehler eines Familienabschnitts vor dem ersten schreibenden Aufruf ohne Policy (Zeile 8887) | ja |
| (2) | Alle Stellen, die `VERIFIED` aus „Istzustand entspricht“ erreichen, führen den Vorbehalt; `PSEUDO-E2E-019` (g), Gegenprobe (f); `SPEC-239` Nr. 2 d) ohne Änderung des Kriteriums | Vorbehalt in `SPEC-119` Nr. 3 (beide Übergänge, Versuche c)), Neustellen, `SPEC-138` Nr. 5, `SPEC-137` Nr. 11 c) (4); die Ausnahme „verschwundenes Konto“ (`SPEC-450` Nr. 2 g) (1)) deckt die Zeilen mit `VERIFIED` ohne schreibenden Aufruf in den Keycloak-Anmerkungen. Sicht: Zustandsdiagramm, Sequenz, Prosa; Fälle (f) und (g) stehen. Lastenheft: `git diff 4066e27f..HEAD --stat -- spec/lastenheft.md` leer. Die Frage, ob damit das Kriterium nicht erweitert ist, steht offen in §6 | ja, mit V-2, V-6, V-7 |
| (3) | `SPEC-239` Nr. 2 e), `PSEUDO-E2E-022`; `PSEUDO-E2E-019` (h) bis (k) | e) (1) bis (3) stehen; `PSEUDO-E2E-022` (a) bis (f) mit Gegenprobe (c); (h) einschränkendes Feld, (i) Gegenprobe, (j) erster Auftrag, (k) verschwundenes Konto je Deaktivieren und Entziehen stehen | ja, mit V-1, V-3, V-4 |
| — | `make gates` grün | nicht gefahren: Der Diff ändert allein Markdown unter `spec/` und `docs/`; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt dafür keinen Beleg der Durchstiche. Gefahren ist `make docs-check-host`: 1041 Dateien, 0 Befunde | teilweise (Doku-Gate ja, `make gates` ungefahren) |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-101.md` (Reviewer-Subagent auf w2, Skill Version 9); die Funde F-1 bis F-10 siehe unten | ja |
| — | Doku-Update, falls ein öffentlicher Vertrag berührt ist | `docs/user/ziele-und-quellen.md`: „Policy nicht auswertbar“ und „Rückführung verweigert oder nicht möglich“, ohne ADR, Slice, Welle, Hash; deckt `SPEC-119` Nr. 3 und `SPEC-239` Nr. 2 e) bis auf V-1 | ja |
| — | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| — | Beobachtungs-Register fortgeschrieben | §7 offen; §8 nennt zwei Treffer der Sichtung, setzt keinen Zähler | nein (offen) |
| — | Jedes Risiko aus §6 trägt einen Ausgang | §6: erstes Risiko „eingetreten und behoben“, zweites „weiter offen“ mit Trigger, drittes „akzeptiertes Negativ“ mit Grund; die Bestätigung gehört in die Closure | offen |
| — | Drei Paarungen getragen | von der nächsten Welle-Closure | offen |

Die DoD sagt zu, was §1 „Ausdrücklich NICHT“ und §6 nicht ausschließen: keine Zeile ändert das Lastenheft oder die
Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p); das Zusammentreffen von Tresorausfall und
nicht auswertbarer Policy über den Zähler hinaus bleibt ausgenommen (die Fälle der Rückführung allein stehen in A-5).
Die DoD hat drei Liefer-Punkte (höchstens drei). Vorgänger-Grenzen: Die Verifikation von `slice-035` wird nicht neu
entschieden; das
Lastenheft bleibt, die Lesart steht als Frage.

## Prüfungen im Einzelnen

**1. Die Funde des Reviews am Text.**

| Fund | Stand im Text | bestätigt |
|---|---|---|
| F-1 (MEDIUM) Gegenstellen des Zählers | `SPEC-119` Versuche b): „ein Fehler `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED` zählt weder als Versuch noch dagegen“; `SPEC-210`: „ein Policy-Fehler zählt nicht, SPEC-382 Nr. 7“; beide gleich `SPEC-382` Nr. 7 | ja |
| F-2 (MEDIUM) Gegenprobe ohne Schwelle | `PSEUDO-E2E-018` (g) und (i) tragen die Zahl beider Höchstzahlen zusammen; Orakel (g) „auch nicht über beide Höchstzahlen hinaus“. Eine Umsetzung, die den Fehler gegen den Lesezähler zählt, scheitert in (i) ab der neunten Wiederholung | ja |
| F-3 (MEDIUM) Träger der Schärfung | Plan §6: „Weiter offen: Lesart-Frage … an den Operator“, mit Trigger (Antwort des Operators, Bestätigung oder Schärfung mit Version-Bump), Ausgang in Closure-Notiz bzw. Lastenheft; „w1“ ist weg. Das Ziel in §1 sagt „ohne das Kriterium … zu ändern oder zu erweitern“. Kein Slice in `open/`: V-9 | ja |
| F-4 (LOW) weitere `VERIFIED`-Stellen | `SPEC-119` Versuche c) („mit dem Vorbehalt der Übergänge nach `VERIFIED`“), Neustellen (Absatz zur manuellen Entscheidung f)), `SPEC-138` Nr. 5 („bei nicht verfügbarem Tresor nach SPEC-239 Nr. 2 d)“), `SPEC-137` Nr. 11 c) (4) | ja |
| F-5 (LOW) Sicht | Sequenz: `alt Istzustand = Sollzustand, keine nötige Auflösung offen`; Zustandsdiagramm: Kante nach `RETRYABLE` „Zielwirkung allein ausgeführter Entzüge“, beide Kanten nach `VERIFIED` mit „keine nötige Auflösung offen“; Zeile zur Policy nennt den ausgeführten Entzug. Der `else`-Zweig der Sequenz sagt weiter „ohne Zielwirkung“: V-7 | ja, mit V-7 |
| F-6 (LOW) Wortlaut | `grep` „Versuch ohne schreibenden“: kein Treffer in der Spezifikation; Doku und `PSEUDO-E2E-018` sagen „Wiederholung“ bzw. „jede weitere Wiederholung setzt keinen schreibenden Aufruf ab“ | ja |
| F-7 (LOW) akzeptiertes Negativ | Plan §6: Begründung allein „dieselbe Regel über den Verweis“; ausdrücklich, dass der Zweig „letzter Versuch, `RETRIES_EXHAUSTED`“ auch für den Tresor keinen Fall hat und (e) mit `VERIFICATION_MISMATCH` endet | ja |
| F-8 (LOW) Haken | alle Kästchen der DoD offen | ja |
| F-9 (INFO) Verweis | Das Zitat „ein Aufruf je Versuch“ ist aus §1 entfernt; getragen von `SPEC-239` Nr. 2 b) | ja |
| F-10 (INFO) Aufzählung | `SPEC-382` Nr. 7: Satz „Hat der Versuch eines Provisionierungsauftrags zuvor einen Entzug ausgeführt, zählt dieser als Versuch“ steht für sich | ja |

**2. Die Funde der Nachschau (Teil A) am Text.**

| Fund | Stand im Text | bestätigt |
|---|---|---|
| A-1 (MEDIUM) einschränkendes Feld | `PSEUDO-E2E-019` (h), Gegenprobe (i); Orakel (h): Zuordnung entzogen, einschränkendes Feld unverändert, „im Journal kein Aufruf dafür“; stimmt mit `SPEC-239` Nr. 2 c) („auch ein einschränkendes Feld bleibt unverändert“) und `SPEC-137` Nr. 11 e) überein | ja |
| A-2 (MEDIUM) Timeout mit Wirkung | `PSEUDO-E2E-019` (g); Vorbehalt in `SPEC-137` Nr. 11 c) (4) und in beiden Übergängen von `SPEC-119` Nr. 3; Historie nennt `SPEC-137` Nr. 11 c) (4) | ja |
| A-3 (LOW) erster Auftrag, verschwundenes Konto | (j) erster Auftrag ohne `lastVerified`; (k) Deaktivieren und Entziehen bei Austritt, je `VERIFIED` ohne schreibenden Aufruf; `SPEC-450` Nr. 2 g) (1) gilt für `DISABLED` und `DELETED` | ja |
| A-4 (MEDIUM) Strenge ohne Satz im Lastenheft | nicht Gegenstand dieses Slice; Plan §6 führt die Frage mit Trigger | ja (als offene Frage) |
| A-5 (MEDIUM) Ergebnis bei Verweigerung, Eintrag, Teilausfall | `SPEC-239` Nr. 2 e) (1) bis (3); `PSEUDO-E2E-022`; Doku-Absatz „Rückführung verweigert oder nicht möglich“. Randformen: V-1, V-3, V-4 | ja, mit V-1, V-3, V-4 |
| A-6 (LOW) Doku-Sätze | „Entzüge unterbleiben nur“ und „nehmen Sie die Aufträge wieder auf“ sind in der Nacharbeit nicht Gegenstand; Satz zum verschwundenen Konto gegen `PSEUDO-E2E-019` (c) nicht neu geprüft | nicht geprüft |
| A-7 (LOW) Historie | Keine Zeile ersetzt: `git show` der sieben Commits mit Historie zeigt keine entfernte Zeile; die Zeile vom 2026-12-01 steht wie sie war; sieben Zeilen dazu, je zwei Zellen | ja |

**3. Zusammenspiel `SPEC-239` Nr. 2 b) bis e) mit `SPEC-119` Nr. 3, `SPEC-382` Nr. 7, `SPEC-165`, `SPEC-139`.**

- c) (1) und (2) gegen `SPEC-119` Nr. 3 und Versuche a) bis c): stimmt (Entzug zählt als Versuch, lesende Wiederholung
  nur ohne schreibenden Aufruf, letzter Versuch nach `QUARANTINED`).
- `MAPPING_VIOLATION` als dauerhaftes Ergebnis nach verweigerter Rückführung: `SPEC-139` (Audit-Ergebnis
  `PERMANENT_FAILURE`, `lastErrorCode` `CONNECTOR_PERMANENT_FAILURE`), Anm. 1 nennt „nicht rückführbar oder von der
  Policy verweigert“ (`SPEC-239` Nr. 2); `SPEC-119` Nr. 3 führt `IN_PROGRESS → QUARANTINED`
  für einen dauerhaften Fehler;
  `SPEC-137` Nr. 11 c) (1) („der andere Teil beendet den Auftrag erst, wenn kein Entzug mehr aussteht“) stimmt mit
  „nach den Entzügen“ überein. Die Wiederaufnahme führt über `RECONCILING` zurück; Anm. 1 schließt sie nicht aus.
  Stimmt;
  Randform V-4.
- e) (2) gegen `SPEC-382` Nr. 7 und Versuche b): kein Zähler, Wiederholung ohne Höchstzahl: stimmt; die
  Übergangsbedingungen
  nennen für diesen Fall allein den Tresor: V-2.
- `SPEC-165`, `SPEC-210`: der Wert des Zählers „nach Erschöpfung `QUARANTINED` mit `RETRIES_EXHAUSTED`“ ist für den
  Tresor mit der Ausnahme des Policy-Fehlers vereinbar.
- `PSEUDO-E2E-018`, `-019`, `-022` untereinander und gegen `PSEUDO-E2E-007`: die Aufbauten sind in sich stimmig;
  (g) und (i) sind eine Gegenprobe mit gleicher Zahl; `-019` (f) und `-022` (c) sind Gegenproben ohne Ausfall; die
  Orakel sind herstellbar mit Fehlerinjektion (`SPEC-087`) und Effektjournal, mit der Einschränkung V-4 für (e) und (f).
- Gegen `slice-102` (`SF-E2E-011`, `-015`, Abschnitt `SPEC-225` Nr. 8): kein Widerspruch zu e), weil dort kein
  pseudonymisiertes Attribut vorkommt; die Ausnahmeliste von d) kennt den Weg nicht: V-6.

## Befunde

| # | Kat. | Befund | Rolle |
|---|---|---|---|
| V-1 | MEDIUM | `SPEC-239` Nr. 2 e) (1) führt „das Attribut ist `DETERMINISTIC`“ als Fall einer „nötigen Form“, die nicht rückführbar ist; d) macht aber allein die Auflösung „jeder Form eines `TOKENIZED`-Attributs, das die versionierte Abbildung nennt“ nötig. Ein `DETERMINISTIC`-Attribut ist keine nötige Form, die Klammer in e) (1) ist für den Entzug allein nicht erreichbar oder sie weitet d). Zwei Lesarten mit verschiedenem Ergebnis: Eine Sicherheitssperre bei unverändertem `DETERMINISTIC`-Attribut endet nach d) wie sonst `VERIFIED`, nach e) (1) mit `MAPPING_VIOLATION`. Dasselbe für ein `TOKENIZED`-Attribut, das die Abbildung nicht nennt. §1 des Plans führt „nicht rückführbare Form (fehlender Tresoreintrag, vernichteter Schlüssel)“ ohne `DETERMINISTIC`; `PSEUDO-E2E-022` kennt nur `TOKENIZED` unter V1 und V2. Kein Fall prüft die Lesart | Architect (Klammer streichen oder d) ausdrücklich erweitern, Fall in `PSEUDO-E2E-022`) |
| V-2 | LOW | Der Fall „Policy nicht auswertbar, Entzug allein, `TOKENIZED`-Attribut unverändert“ steht in e) (2), aber nicht in `SPEC-119` Nr. 3: Der Absatz „Policy nicht auswertbar“ spricht von der Entscheidung „für das Anlegen oder eine andere Änderung“, und die Bedingungen der Übergänge nach `VERIFIED` (`SPEC-119` Nr. 3 zweimal, Neustellen, `SPEC-138` Nr. 5, `SPEC-137` Nr. 11 c) (4)) nennen allein „bei nicht verfügbarem Tresor“. Wer nur diese Stellen liest, kann den Auftrag nach dem Lesen `VERIFIED` enden lassen, obwohl e) (2) „nie `VERIFIED`“ sagt; `PSEUDO-E2E-022` (b) prüft es | Architect |
| V-3 | LOW | `SPEC-239` Nr. 2 e) (1) belegt `REIDENTIFICATION_NOT_POSSIBLE` (Tresoreintrag fehlt, Schlüssel vernichtet) mit „`SPEC-236` Nr. 5“. Dort steht die Verfügbarkeit (`PSEUDONYMIZATION_UNAVAILABLE`, auch „ein Schlüssel fehlt in `keys`“, also temporär); die Rückführung regelt `SPEC-237` Nr. 5, so führt es die Zeile des Fehlercodes (Zeile `REIDENTIFICATION_NOT_POSSIBLE`: „SPEC-237 Nr. 5, SPEC-240 Nr. 3“). Wer dem Verweis folgt, liest die Gegenseite von e) (1) | Architect |
| V-4 | LOW | e) (3) erste Klausel („unterbleibt ein Entzug allein, wenn er nach a) eine Form braucht, die nicht aufzulösen ist“) hat keinen Fall: `PSEUDO-E2E-022` (e) und (f) setzen „der Entzug wirkt, er braucht keine Auflösung“ voraus, ohne das Ziel (Teiländerung oder nur Ersetzen) im Aufbau zu nennen; der Fall mit ersetzendem Ziel und nicht aufzulösender Form steht allein für den Tresor in `PSEUDO-E2E-019` (e). Dauerhaft nicht rückführbar und Entzug unterbleibt: `SPEC-137` Nr. 11 c) (1) sagt, ein anderer Teil beende den Auftrag erst, wenn kein Entzug mehr aussteht; e) (1) endet mit `MAPPING_VIOLATION` ohne diesen Entzug. Nicht geregelt, ob das der Ausgang ist | Architect |
| V-5 | LOW | Plan-Kopf „Berührte Spec-Stellen“ nennt `SPEC-119`, `SPEC-382`, `SPEC-239` Nr. 2 d), `PSEUDO-E2E-018`/`-019`, `ARC-043`, die Doku. §3 und die DoD tragen daneben `SPEC-210`, `SPEC-137` Nr. 11, `SPEC-138` Nr. 5, `SPEC-239` Nr. 2 e), `PSEUDO-E2E-022`, die Historie und die Sequenz unter `ARC-005`. Der Kopf deckt den Diff nicht | Planner |
| V-6 | LOW | `SPEC-239` Nr. 2 d) nennt als einzige Ausnahme das verschwundene Konto. `SPEC-225` Nr. 8 lässt einen Auftrag mit Sollzustand `DISABLED` oder `DELETED` bei `successfactors` ohne Aufruf des Connectors `VERIFIED` enden („nichts verlangt, nichts gelesen“). Trägt ein solcher Auftrag über `lastVerified` ein `TOKENIZED`-Attribut, sagt d) „nie `VERIFIED`“, `SPEC-225` Nr. 8 sagt „`VERIFIED`“; kein Fall, keine Ausnahme, nur lesbar als „nötig heißt: der Versuch schreibt oder vergleicht“ | Architect (bei Gelegenheit, mit `slice-102`) |
| V-7 | LOW | Sicht: Der `else`-Zweig „temporärer Fehler ohne Zielwirkung“ der Sequenz (`ARC-005`) bleibt, während die Kante des Zustandsdiagramms (`ARC-043`) „Zielwirkung allein ausgeführter Entzüge“ sagt; der Fall „Istzustand = Sollzustand, Auflösung offen“ hat in der Sequenz keinen Zweig. Das ist die Klasse von F-5 (Diagramme untereinander) | Architect |
| V-8 | INFO | d) sagt „er wird nach c) wiederholt“, e) (1) „ohne Wiederholung“; e) sagt, d) gelte „für jede nötige Auflösung“. Gemeint ist erkennbar, dass e) (1) vorgeht; der Wortlaut sagt es nicht | — |
| V-9 | INFO | Die Lesart-Frage steht in §6 mit Trigger und Träger Operator; es gibt keinen Slice in `open/` dazu (Modul 4 fordert ihn für Bedrohungen, nicht für eine Frage an den Operator). Trägt nur, solange die Closure-Notiz die Antwort aufnimmt | Planner |
| V-10 | INFO | `POL-E2E-034` führt „deaktivieren, löschen, Zuordnung entziehen“ bei nicht auswertbarer Policy, sagt aber nicht, dass ein Entzug allein bei einem Auftrag mit unverändertem `TOKENIZED`-Attribut nie `VERIFIED` endet (e) (2)); kein Widerspruch, `PSEUDO-E2E-022` (b) prüft es | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | durch diesen Slice unberührt: `git diff 4066e27f..HEAD --stat -- spec/lastenheft.md` leer, `git log 4066e27f..HEAD -- spec/lastenheft.md` leer |
| ADR-, Slice-, Wellen-, Hash-Kennung in den hinzugefügten Zeilen unter `spec/` und `docs/user/` der neun Spec-Commits | gesucht, nicht gefunden |
| Doppelte Kennungen `THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E`, `SC`, `PERF-GATE`, `SF-E2E` | `uniq -d` leer |
| Historie | sieben Zeilen des Slice, je zwei Zellen; keine Zeile ersetzt oder entfernt |
| Commit-Nachrichten | keine `SPEC-`/`ARC-`-Kennung, [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (der Commit `d617c592` trägt sie am Ende), letzte Zeile `Co-Authored-By` |
| Zeilenlänge, Anker, `d-check` | `make docs-check-host`: 1041 Dateien, 142 Zeilen mit einem Wort über der Grenze ausgenommen, 0 Befunde |
| ADR, Gate, Schwelle, Suppression, Stempel, `git mv` | nicht berührt; keine ADR im Diff des Slice |
| [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) (Proposed), [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) | „diese Fehler zählen nicht als Versuch“ (Nr. 4) bleibt wahr; der Entzug ist kein Fehler; kein Widerspruch |
| Durchstiche | nicht verlangt: Der Diff ändert keine Datei außerhalb von `docs/` und `spec/` (alle Markdown); [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) |
| Gesucht, nicht gefunden | ein Widerspruch zwischen `SPEC-239` Nr. 2 c) und e) (2) beim Zähler; ein zweiter Zählweg für den Policy-Fehler; eine Stelle mit `VERIFIED` aus Istzustand ohne Vorbehalt außerhalb der Ausnahme verschwundenes Konto |

## Grenzen dieser Verifikation

- `make gates` und die Durchstiche sind nicht gefahren (nur Markdown; Docker nicht gestartet). Das Doku-Gate ist
  gefahren.
- Es gibt keinen Code; die Fälle `PSEUDO-E2E-018`, `-019`, `-022` sind gegen den Text, nicht gegen einen Lauf gelesen.
- Gelesen sind `SPEC-119`, `SPEC-137` Nr. 11, `SPEC-138` Nr. 5, `SPEC-139`, `SPEC-210`, `SPEC-225` Nr. 8,
  `SPEC-236` Nr. 5, `SPEC-237` Nr. 5, `SPEC-239`, `SPEC-240` Nr. 3, `SPEC-382` Nr. 7, `SPEC-450` Nr. 2 g), die Fälle
  `SF-E2E-011`, `POL-E2E-009`, `-033`, `-034`; nicht jede Zeile mit `VERIFIED` in den Familienabschnitten (Keycloak,
  LDAP,
  JDBC) ist neu gelesen.
- Kein anderer Mensch hat gelesen (Vorbehalt oben). Die Closure-Punkte der DoD sind offen und gehören der Closure.

## Summary

0 HIGH, 1 MEDIUM, 6 LOW, 3 INFO. Die drei Liefer-Punkte der DoD sind erfüllt; die zehn Funde des Reviews und die Funde
A-1 bis A-3 und A-5 der Nachschau stehen am Text, das Lastenheft ist unberührt, das Doku-Gate ist grün. Nicht
bestätigt ist `make gates` (nicht gefahren, Markdown), und offen sind die Closure-Punkte und die Lesart-Frage. Die
Nacharbeit führt mit der `DETERMINISTIC`-Klammer in `SPEC-239` Nr. 2 e) (1) eine zweite Lesart ein (V-1), die ein Fall
prüfen sollte, bevor der Slice schließt.
