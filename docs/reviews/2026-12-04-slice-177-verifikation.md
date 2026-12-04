# Review-Report: slice-177 (Verifikation) — 2026-12-04

Die Datei `docs/reviews/2026-12-04-slice-177.md` ist ein Auftrag für diesen Lauf. Dieser Bericht ist der Text dazu und
wurde nicht geschrieben.

**Review-Art:** Code (Modul 11, Verifikation) — gegen DoD, Plan §1 bis §3 und §6, `SPEC-387`, `SPEC-385`, `SPEC-386` Nr.
1 und `AGENTS.md`. Das ist keine Code-Review (die liegt vor), sondern ein Abgleich der Zusagen mit dem Code.

**Gegenstand:** `slice-177`, Zweig `slice-177`, Spitze `7ab644ad` (lokal, nicht gepusht). Basis `26665f44`. Bau-Commits
`b3ae4a78`, `ad446afa` und `5c3e31c6` liegen auf `origin/main`. Die Einarbeitung `744ea334`, `7ebb1677`, `2ce492a5` und
`7ab644ad` liegt nicht auf `origin/main`.

**Skill:** `.harness/skills/reviewer.md` (Output-Schema) · **Modell:** Sonnet 5.5 · **Datum:** 2026-12-04

**Vorbehalt: gleiche Maschine, anderer Kontext** (Bau, Review und Verifikation sind Subagenten von w1). Die DoD-Häkchen
bleiben bis zur Closure bewusst offen.

**Eingangs-Kontext:**

- `slice-177` (§1 bis §3, §6, §8) und der Review-Bericht `2026-12-04-slice-177` (0 HIGH, 6 MEDIUM, 3 LOW, 4 INFO)
- `SPEC-387` ganz, `SPEC-385` Nr. 2, 5 und 6, `SPEC-386` Nr. 1, `SPEC-288`
- [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4 und §6 (Belege mit Commit)

**Läufe dieser Verifikation** (Wegwerf-Worktree `../open-iam-ver177` auf `7ab644ad`, danach entfernt; Hauptbaum und
Worktree `slice-177` blieben unverändert):

- Läufe ohne Mutation: `tools/repo/gradle.sh contract`, mit Filter auf `ContractGateTest` und
  `PolicyQueryAnswerViolationTest` (Filter nur in der Wegwerf-Kopie des Skripts). Ergebnis Exit 0: `ContractGateTest` 5
  Tests, `PolicyQueryAnswerViolationTest` 179 Tests, 0 Fehler, 0 Fehlschläge. Der Test hält 89 Verletzungen gegen 89
  Konstanten und deckt jedes Szenario ab `PQP-SC-14`; auch die drei neuen Verletzungen sind verbaut.
- Vier Mutationen am Double (`src/test`, nicht über die Verletzungsliste), je allein, nur mit Filter `ContractGateTest`:

| Gruppe | Mutation | Ergebnis |
|---|---|---|
| check | M1 `PolicyQueryDecisions.decide`: ein Verbot mit `call.*` bleibt für Abwesende berücksichtigt | rot: `PQP-SC-15`, `-24`, `-31` |
| explain | M2 `limitsOf`: `effort` zählt die Beziehungen des Wegs nicht | rot: `PQP-SC-21` |
| objects | M3 `PolicyQueryListings.objects`: die eigene Identität (`Identity(own)`) zählt als abwesend | **grün, kein Szenario rot** (F-1) |
| identities | M4 `PolicyQueryListings.identities`: die Frage ohne Kandidaten gilt als nicht abwesend, `complete` bleibt wahr | rot: `PQP-SC-31` |

- Nicht gelaufen, auftragsgemäß: `make gates`, die drei Durchstiche und alles mit Docker. Der Beleg der Durchstiche ist
  deshalb nicht nachgefahren. Nicht nachgerechnet sind die Hashes unter `stempel/`: ein Nachrechnen bräuchte `make
  test`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Mutation M3 lässt `ContractGateTest` grün. `objects` über die eigene Identität des Aufrufers (`Identity(own)`) liest kein Szenario: `ObjectsKind` führt für den Aufrufer keine Identität, und die Liste über den Handelnden läuft allein über `SELF`. `SPEC-387` Nr. 2 verlangt für „`SELF` und die Identität des Aufrufers“ die vollständige Auswertung. Der Plan benennt den Rand nicht als nicht gebaut. | `SPEC-387` Nr. 2; `BEO-ALL/tragende-stelle-ohne-fall` (Plan §8) | `PolicyQueryListings.kt` · `val other = subject is QuerySubject.Identity && support.isOther(context, subject.identityId)`; `PolicyQueryListCases.kt` · `is ObjectsKind -> expectPage("Handelnder", kind.list(ListCall(self = true))` | ja — Mutation M3 mit `tools/repo/gradle.sh contract` | Rand der Zusage (eigene Identität) für eine der zwei Listen ohne Fall |
| F-2 | MEDIUM | Der Beleg der Einarbeitung nennt Commits, die nicht auf dem Hauptzweig liegen (`744ea334`, `7ebb1677`). `origin/main` steht auf `3c42241d` und ist seit der Basis `26665f44` um vier Commits von `slice-151` gewachsen. Diese ändern `blf-testing` (u. a. `ContractGateTest.kt`, `RecordStore*.kt`, `Defect.kt`), `referenzanwendung/src/durchstich/` (acht Dateien), `harness/README.md` (Zeile `make durchstich`) und alle Stempel. Der Plan nennt weder den Vorgänger auf dem Hauptzweig noch die Dateien, die sich bis zum belegten Stand ändern. Ein grünes `make gates` und drei Durchstiche gelten damit für einen Stand, der so nie auf `main` liegt. `.harness/state/gates-passed.head` nennt `3c42241d`, nicht die Spitze `7ab644ad`. | `AGENTS.md` §6 („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“); [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | `slice-177` §3 „Belege der Einarbeitung des Reviews“ · „Noch nicht auf `main` (Push gestoppt)“ | ja — `git merge-base --is-ancestor 7ebb1677 origin/main` endet mit 1; nach Rebase `make gates` und die drei Durchstiche | Beleg auf einem Stand, der nicht der des Hauptzweigs ist |
| F-3 | LOW | Die DoD-Zeile 2 sagt für `objects` und `identities` „`model` fehlt ohne aktives Modell“. Gebaut ist es allein für `objects` über `SELF` und für `check` (`PQP-SC-37`). `identities` ohne aktives Modell trägt Lücke 7 in §6 (ohne Szenario), die DoD-Zeile schränkt es nicht ein. | Skill „DoD-Zeile sagt zu, was der Plan nicht baut“; `SPEC-387` Nr. 9 f) (1) | `slice-177` §2 Zeile 2 · „`model` fehlt ohne aktives Modell“ gegen §3 Tabelle `PQP-SC-37` · `objects`, `check` und §6 Lücke 7 | nein | DoD-Zeile weiter als das Gebaute (nach der Einschränkung eine Zeile) |
| F-4 | LOW | §3 sagt, die DoD-Zeilen 1 und 2 nennten als nicht gebaut auch `limits.effort` (nur Untergrenze), `limits.depth` (nur ohne Verzweigung) und die Richtung `REVERSE` (nur als Menge). Die DoD-Zeilen nennen diese drei nicht, nur Nr. 2, 3, 5, 6 und 7 c). Die Teil-Vermerke im Bericht (`SEEN_LIMITS`, `SEEN_PATH`) tragen sie. Die DoD-Zeile 1 sagt „`limits` und `path`“ ohne Einschränkung, und „Rückwärts-Auflösung des Wegs“ steht unter „Ausdrücklich NICHT“. | Skill „DoD-Zeile sagt zu, was der Plan als benannt statt gebaut führt“; `AGENTS.md` §3.7 (die Aussage stimmt mit der Stelle überein) | `slice-177` §3 „Die DoD-Zeilen 1 und 2 nennen diese Teile als nicht gebaut“ gegen §2 Zeile 1 | nein | Aussage im Plan über die DoD stimmt mit der DoD nicht überein |
| F-5 | INFO | §6 führt Lücke 10 unter „kein Szenario liest sie“. `PQP-SC-26` und `-33` lesen sie: `expectInvalid` für `limit` 0, -1 und `maxLimit + 1`, und die Verletzungen `LIMIT_ZERO_ACCEPTED`, `LIMIT_NEGATIVE_ACCEPTED`, `LIMIT_ABOVE_MAX_ACCEPTED` färben beide. Der Plan sagt im selben Punkt, der Fall lese den Verweis als Übernahme. Die Kopfaussage der Liste stimmt für Nr. 10 nicht. | `AGENTS.md` §3.7; `SPEC-387` Nr. 7 a), `SPEC-288` | `slice-177` §6 „Lücken der Spezifikation … (kein Szenario liest sie)“, Punkt 10 · `PolicyQueryListCases.kt` · `for (limit in listOf(0, -1, kind.setup.fixture.maxLimit + 1))` | ja — Lauf von `PolicyQueryAnswerViolationTest` (`LIMIT_ZERO_ACCEPTED` rot in `PQP-SC-26`, `-33`) | Lückenliste sagt „nicht gelesen“, Szenario liest den Verweis |
| F-6 | INFO | Die Mengen der roten Szenarien je Verletzung stammen laut Plan aus einem Lauf mit allen Verletzungen („lieferte die Menge je Konstante“), nicht aus einer unabhängigen Herleitung. Der Test fängt die Rückwärts-Drift (jede Menge ist gleich, nicht Teilmenge), aber nicht, ob eine Kopplung gewollt ist. Das KDoc des Tests nennt die Kopplungen. | Maintainability | `PolicyQueryAnswerViolationTest.kt` · `v(PolicyQueryAnswerDefect.LIST_DESCENDING, 23, 24, 25, …)` | nein | Erwartungsmenge aus dem Ist abgeleitet (dokumentiert) |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD Zeile 1 (`check`, `explain`) gegen Code und `SPEC-387` Nr. 2, 4, 6, 9 d), e), 10 e) bis g): Handelnder und Abwesende (`PQP-SC-14`, `-15`), `unconsidered` aufsteigend und nur Aktion und Typ der Frage, `DENY` bei allein unberücksichtigter Erlaubnis, `POSSIBLE` bei allein unberücksichtigtem Verbot neben berücksichtigter Erlaubnis, `policy.query` je Eintrag (`-16`), Stapel, leere Liste, Grenze und Grenze plus eins (`-17`), nicht aktive Identität mit allein `identityStatus` (`-18`), `matched` und `NO_PERMIT` (`-19`), Abwesender bei `explain` (`-20`), `limits` mit `depth` gleich `POLICY_MAX_DEPTH` und `effort` gleich `POLICY_MAX_EFFORT` (`-21`), `path` (`-22`) | geprüft, ohne Befund außer F-3 und F-4 (Überhang der Zusage) |
| DoD Zeile 2 (`objects`, `identities`): Kandidaten aufsteigend, `restrictedToReadable`, `complete`, `nextCursor` auch bei leerer Seite (`PQP-SC-27`), `FAILED` ohne Teilergebnis (`-28`), Form und `policy.query` (`-29`), Lesbarkeit vor Entscheidung, keine Entscheidung für nicht lesbare Kandidaten | geprüft, ohne Befund außer F-1 (Rand `Identity(own)` bei `objects`) und F-3 |
| DoD Zeile 3 (`rightsRelevant`): `PQP-SC-01` liest `owners` und `roleOwner`, `reviewer` (nur Relationsart), die transitive Hülle aus `dependencyGraph` und die Auslassung eines nicht gelesenen berechneten Attributs; die sieben Verletzungen `RIGHTS_*` färben allein `PQP-SC-01` (Test grün) | geprüft, ohne Befund |
| Szenarien lesen nur, was die Spezifikation sagt: neun Lücken (1 bis 9) gegen `PQP-SC-14` bis `-37` gelesen. Kein Szenario liest `complete` ohne Regel mit `call.*`, `matched.permission` oder die Reihenfolge von `matched` (Vergleich als Menge), `unconsidered` über verschiedene Typen, `attributeId`-Pflicht bei `check` und `explain` (`ask` füllt sie), `identities` ohne aktives Modell, `reason` und `complete` bei `FAILED` und `NOT_ACTIVE`, nicht aktive eigene Identität bei `SELF` | geprüft, ohne Befund (Lücke 10 siehe F-5) |
| Teil-Vermerke `SEEN_CHECK`, `SEEN_LIMITS`, `SEEN_PATH`, `SEEN_LIST`: nennen `limits.effort` als Untergrenze, `limits.depth` ohne Verzweigung, `REVERSE` als Menge, die Lesbarkeit der Knoten (`undisclosed` ohne Fall), Cursor, Lesestand | geprüft, ohne Befund (Review F-6 behoben) |
| Review-Findings F-1 bis F-9 und F-11 bis F-12 behoben: F-1 (`PQP-SC-21`, `-22` führen `object.read` für Knoten und Identitäten), F-2 (`a-elsewhere`, `PATH_END_NOT_CHECKED` färbt allein `PQP-SC-22`), F-3 (`PQP-SC-15`, `-24`, `-31`, Verletzung `UNCONSIDERED_PROHIBITION_KEEPS_ALLOW`), F-4 (`callerIs(3)`, `LIST_CALLER_IDENTITY_AS_ABSENT` färbt allein `PQP-SC-31`), F-5 (DoD-Zeilen eingeschränkt), F-7 (KDoc nennt die abwesende Identität), F-8 (kein Träger im KDoc), F-9 (Bindung nennt [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)), F-12 (Zeile umbrochen) | geprüft, ohne Befund bei Code und Text; F-10 hingenommen (Soll-Liste aus dem Katalog; die Deckungsprobe des Tests fängt ein gestrichenes Szenario) |
| `AGENTS.md` §3.2: keine Inline-Suppression in den geänderten Dateien | geprüft, ohne Befund |
| `AGENTS.md` §3.6: kein Schwellenwert, keine Ausnahme und keine Konfiguration geändert (`.a-check.yml`, `gradle/`, `tools/repo/solid/`, `spec/` im Diff unberührt) | geprüft, ohne Befund |
| `AGENTS.md` §3.7: keine Konjunktive, keine abwesende Fassung und keine Meilenstein-Kennung in den hinzugekommenen Kotlin-Zeilen; keine Zeile über 120 Zeichen in den Kotlin-Dateien von `PolicyQuery*` | geprüft, ohne Befund |
| `AGENTS.md` §3.8: die vier Stempel der Einarbeitung liegen in `744ea334`, zusammen mit dem Code; ob die Hashes zum Stand passen, ist nicht nachgerechnet (`make test` nicht gelaufen) | nicht geprüft, Grenze des Auftrags |
| `AGENTS.md` §4: die Zeile `make contract-test` in `harness/README.md` und die in `docs/developer/bauen-und-testen.md` führen keine Zahl aus dem Bestand; die Bindung nennt [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | geprüft, ohne Befund |
| Durchstich-Beleg ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)): der Slice ändert Kotlin außerhalb der Ausnahmepfade, der Plan nennt Exit 0 der drei Targets (`ad446afa`, `7ebb1677`); der Unterschied von `7ebb1677` zu `7ab644ad` ist allein der Slice-Plan | Beleg gelesen, nicht nachgefahren (kein Docker nach Auftrag); Befund F-2 |
| Plan §1 „Ausdrücklich NICHT“ gegen §3: kein Szenario für Cursor-Authentisierung, `undisclosed`, Lesestand, `limits` bei anderem `FAILED`, Rückwärts-Auflösung oder leeren Weg | geprüft, ohne Befund |
| Liefer-Punkte ≤ 3 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Beleg auf einem Stand, der nicht der des Hauptzweigs ist · Rand der Zusage (eigene
Identität) für eine der zwei Listen ohne Fall · DoD-Zeile weiter als das Gebaute · Aussage im Plan über die DoD stimmt
mit der DoD nicht überein · Lückenliste sagt „nicht gelesen“, Szenario liest den Verweis · Erwartungsmenge aus dem Ist
abgeleitet

## Verdikt

**Merge-blockierend:** ja, bis F-2 aufgelöst ist (ein MEDIUM, kein HIGH). Der Code selbst trägt: Die Läufe ohne Mutation
sind grün, drei von vier Mutationen färben genau die erwarteten Szenarien rot, und die Review-Findings sind im Code
behoben. F-2 ist keine Code-Lücke, sondern eine Beleg-Lücke und wird nach dem Rebase auf `origin/main` (jetzt
`3c42241d`) behoben: `make gates` und die drei Durchstiche laufen auf dem Stand, der auf `main` kommt, oder der Beleg
nennt den Vorgänger und die geänderten Dateien. F-1 bis F-4 sind vor oder bei der Closure per Text oder per Fall
behebbar (F-1: ein Fall `Identity(own)` bei `objects`, oder ein Teil-Vermerk; F-3 und F-4: DoD-Zeile bzw. §3 anpassen).
F-5 und F-6 blockieren nicht.

**Übergabe:** Die Findings gehen an den Planner, F-2 mit dem Hinweis auf den Rebase. Die DoD-Häkchen bleiben offen bis
zur Closure. Die Finding-Klassen gehen zusätzlich in die Closure §7. Dieser Bericht ersetzt kein `make gates` und keinen
Lauf der Durchstiche. Der Wegwerf-Worktree `../open-iam-ver177` ist entfernt. Es gab keinen Commit und keinen Push.

## Nachtrag nach der Nacharbeit

Die Befunde F-1 bis F-5 sind in der Nacharbeit behoben (Commits `f26fad05` bis `3502c409`, Rebase auf `main`). `make
gates`
und die drei Durchstiche sind auf dem Stand grün, so meldet es der Implementer. Das ist **nicht nachverifiziert**: Weder
die Behebung noch der neue Beleg sind von einem Kontext außerhalb des Baus gelesen oder gefahren. Der Vorbehalt steht in
der Closure-Notiz von `slice-177` (§7). F-6 ist hingenommen.
