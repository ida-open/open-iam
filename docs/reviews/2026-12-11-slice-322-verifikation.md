# Verifikation zu slice-322 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation, mit Plan-vs-Code-Diff.

**Gegenstand:** `slice-322`, Zweig `slice-322`, Basis `main` `be01da063`, verifizierter Stand `8056821e4` (neun Commits,
der Zweig ist aktuell gegen `main`). Netto gegen `main` berührt: vier Dateien unter `referenzanwendung/src/durchstich/`,
`harness/sensors/durchstich.md`, Plan, Code-Review, drei Dateien unter `stempel/`. Kein Hauptcode.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Plan `slice-322` §1 bis §6 (DoD in §2, Aufbau, Fälle und zwei Mutationstabellen in §3, vier Einträge in §6); §7 ist
  leer.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ und „Negative
  (Anlegen zu eigenen Gunsten)“.
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 1 bis 3, Konsequenzen und Tabelle der
  hingenommenen Bedrohungen; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a);
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md);
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Trigger T3.
- `SPEC-386` Nr. 4, `SPEC-346` Nr. 1 a), `SPEC-348` Nr. 5 und Nr. 9.
- Code-Review `2026-12-11-slice-322-code.md` (F-1 bis F-3, INFO) auf `3b0f25478`. Danach kamen `e938e374b` (18 Fälle
  an Vorgesetzten und Abteilung), `3695cedbe` (Plan §3 und §6) und `8056821e4` (Stempel). Die 18 Fälle hat kein
  Reviewer gesehen; dieser Bericht liest sie mit Review-Blick mit (Abschnitt unten).
- Hauptcode gelesen, nicht im Diff: `MutationModelComparison.compareRule`, `changedPathRoots` und `advantage`
  (`blf-policy`), `RecordIdentityDirectory.personIds` und `members` (`open-iam-identity`).
- Sensor-Belege des Implementers: Mutationstabellen in §3 (Wegwerfkopien auf `a5004d883` und `e938e374b`), Stempel auf
  `8056821e4`. Alle Sensoren unten hat der Verifier selbst gefahren.
- AGENTS.md §3.1 bis §3.9, §4, §6.

---

## Eigene Läufe

Strikt nacheinander im Arbeitsbaum des Zweigs, `make gates` und die Durchstiche je unter
`systemd-run --user --scope -p MemoryMax=12G`. Vor dem ersten Durchstich und vor jeder Probe zeigte `docker ps` allein
die Registry von k3d; nach jedem Lauf hatten die Skripte ihre Container selbst entfernt, auch nach dem letzten Lauf lief
nur die Registry.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `8056821e4` | 0 | 84 s | — | 46 Einheiten übernommen, zwei Stichproben `PASS` (`test-open-iam-testing-jdk21`, `test-referenzanwendung-jdk25`); kein Diff unter `stempel/`, deshalb kein Stempel-Commit und kein zweiter Lauf; `.harness/state/gates-passed.head` = `8056821e4`; `coverage-check` 22 Module, 0 unter der Untergrenze |
| `make durchstich` | `8056821e4` | 0 | 715 s | `durchstichTest` 432, 0 Fehlschläge, 0 Fehler, 0 ausgelassen; darin `MutationRightsSourcesPostgresTest` 54 und `MutationRightsPostgresTest` 16 | |
| `make durchstich-keycloak` | `8056821e4` | 0 | 65 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `8056821e4` | 0 | 56 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`, je Lauf gesichert; die Logs zeigen
den jeweiligen Test-Task als ausgeführt. Der Diff ändert Kotlin-Dateien unter `referenzanwendung/src/durchstich/`; der
Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist Pflicht, die
drei Läufe oben sind er.

**Trigger T3 von [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md):** Die drei Durchstiche zusammen
dauern 836 s (13 min 56 s), unter 20 min. `make durchstich` allein trägt 715 s; die 54 neuen Fälle mit je eigener
Mandanten-Fixture sind daran ein sichtbarer Teil (H-2).

**Untergrenzen:** `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind im Diff nicht berührt; keine Untergrenze
sinkt. `make coverage-check` meldet Hinweise für `blf-policy` (Regel 70, Untergrenze 65), `open-iam-access` (60/55) und
`open-iam-identity` (10/5); keines der drei Module ändert dieser Slice.

**Mutationsproben** (eigene, in der Wegwerfkopie `git worktree add --detach ../open-iam-verify-322 8056821e4` mit
kopiertem `.harness/state/tools` und `bin`, `make durchstich` mit `--tests "*MutationRights*"` in der Kopie von
`tools/repo/gradle.sh`, je `MemoryMax=8G`, nacheinander; danach mit `git worktree remove --force` entfernt). Ein erster
Anlauf brach in allen drei Proben vor dem Testlauf ab, weil der Werkzeug-Link in der Kopie fehlte; er fuhr keinen Fall
und zählt nicht. Die Basis ohne Mutation ist der `make durchstich` oben (70 von 70 grün).

| Nr. | Stelle | Mutation | Erwartet | Ergebnis |
|---|---|---|---|---|
| W1 | `MutationModelComparison.advantage` | keine Änderung zählt als Vorteil | jeder der 42 abgewiesenen Fälle rot, die 12 der anderen Person grün | rot 42 von 54, genau die 42 abgewiesenen; dazu 5 der 16 alten Fälle (deren Abweisungen) |
| W2 | `advantage`, Verbot | der Wegfall eines Verbots zählt nie als Vorteil | 22 (Punkt 1: 7, Punkt 3: 15) | rot 22 von 54, genau die 22 Verbotsfälle; dazu 2 alte Verbotsfälle |
| W3 | `RecordIdentityDirectory.members` und `MutationRightsFixture.seed` | Dienstidentitäten fehlen unter den Identitäten der Person (M7) und die Zuordnung von `operator-zweit` fehlt (P2) | 20: die zehn zugunsten von `S` und die zehn über `operator-zweit`; die zehn über `operator-dienst` grün | rot 20 von 54, genau diese; alle 16 alten Fälle grün |

W1 belegt, dass kein abgewiesener Fall aus einem anderen Grund als dem Vergleich vorher und nachher grün ist,
auch keiner der 18 neuen. W2 wiederholt M2 aus der ersten Tabelle in §3 (auf `a5004d883` 13 von 36) und wächst auf
22 von 54; W3 wiederholt M7 und P2 aus der zweiten Tabelle (je 10 auf `e938e374b`) und stimmt auf `8056821e4` überein.

## Was der Diff ändert

| Bereich | Netto gegen `main` |
|---|---|
| `referenzanwendung/src/durchstich/` | `MutationRightsSourcesPostgresTest` (neu, 54 Fälle), `MutationRightsFixture` und `MutationRightsModel` (Aufbau, Prüftypen, Regel je Quelle), `MutationRightsPostgresTest` (`probes` zu `objects`, sonst unverändert) |
| `harness/sensors/durchstich.md` | ein Absatz zur Probe der Quellen |
| `docs/plan/planning/in-progress/`, `docs/reviews/` | Plan, Code-Review |
| `stempel/` | beide Einheiten der Referenzanwendung samt Messdatei |

**Hauptcode:** `git diff main..8056821e4 -- '*/src/main/*'` ist leer. §3 sagt: „Code im Objektpfad ändert der Slice
nur, wenn ein Fall eine Lücke zeigt“; kein Fall zeigte eine.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Modell leitet Rechte aus Gruppe, Vorgesetzten und Abteilung ab; je Quelle Gewinn und Wegfall des Handelnden abgewiesen und auditiert, am Objektbefehl alle drei, bei Gruppe und Vorgesetzten zusätzlich `createRelation`, `deleteRelation`, `delete` | erfüllt | 12 Fälle (5 + 5 + 2); `assertRejected` verlangt `OWN_ADVANTAGE_REJECTED`, unveränderten Bestand samt Zähler, Aufträgen, Outbox und Aufzeichnung, genau ein Audit `REJECTED`; W1 und W2 rot |
| 2 — dieselbe Änderung für eine andere Person gelingt je Quelle und Befehl; rot, wenn jede rechtewirksame Änderung abgewiesen wird | erfüllt | 12 Fälle mit `Party.OTHER`; `assertExecuted` verlangt Zähler +1, neue Outbox, mit Aufträgen außer bei `delete`, Aufzeichnung, Audit `EXECUTED`; M8 und P1 aus §3 färben genau diese zwölf, W1 lässt sie grün |
| 3 — Änderung über einen zweiten Principal derselben Person und zugunsten einer verantworteten Dienstidentität abgewiesen: Gewinn am Objektbefehl und an `createRelation`, Wegfall an `deleteRelation` und `delete` | erfüllt | 30 Fälle: je Lesart (`operator-zweit`, `operator-dienst`, zugunsten von `S`) Gruppe 4, Vorgesetzte 4, Abteilung 2; W1 bis W3 rot wie erwartet. Zu den Lesarten unten |
| `make gates` grün | erfüllt | eigener Lauf auf `8056821e4` |
| Review, Report liegt vor | erfüllt mit Auflage | Code-Review auf `3b0f25478`, ohne blockierendes Finding; die Fälle aus `e938e374b` hat dieser Bericht mit Review-Blick gelesen (unten), ein eigenes Review fehlt (A-5) |
| Doku-Update bei öffentlichem Vertrag | entfällt | kein öffentlicher Vertrag berührt; Sensor-Beschreibung nachgezogen (V-2) |
| Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten; Auflagen A-1 bis A-6 |

**Trägt Liefer-Punkt 3 das Kriterium in allen Lesarten, auch nach F-1?** Das Kriterium nennt als Begünstigte „seine
Identität oder eine von ihm verantwortete Dienstidentität“ und als Weg „auch über einen zweiten Principal“. Nach
`e938e374b` liegen alle drei Lesarten an allen drei Quellen: zweiter Principal derselben Identität, Principal der
Dienstidentität zugunsten von `A`, `A` zugunsten von `S`, an der Abteilung auch mit `i` gleich `S` nach `SPEC-386`
Nr. 4. Die Lücke aus F-1 ist damit geschlossen. Ohne Fall bleibt die Kreuzung beider Teile, also `S` als Begünstigte
über `operator-zweit` oder über `operator-dienst` (V-1). Sie ist durch Zusammensetzung gedeckt: `P` entsteht je Person
aus dem Principal (W3 zeigt die Auflösung des Principals und die Mitgliedschaft der Dienstidentität getrennt rot), und
keine Stelle im gelesenen Code verknüpft beides anders. Den Wegfall eines Verbots am Objektbefehl über die zweiten
Principals sagt die DoD nicht zu; das Kriterium trägt ihn über `deleteRelation` und `delete` und an der Abteilung.
Ausgenommen sind eine nicht wirksame Verantwortung und eine zweite `PERSON` desselben Menschen; dazu §6 unten.

**DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und die Grenzen der Vorgänger.** Keine DoD-Zeile sagt die
Relation eines Wegs oder das Anlegen zu eigenen Gunsten zu (slice-291, slice-321), keine das Löschen
teilnehmerpflichtiger Typen (Gruppe und Unterstellung sind es nicht, jeder Löschfall verlangt
`OWN_ADVANTAGE_REJECTED`), keine `identity_manager`, `identity_unit` oder einen Sollzustand nach `SPEC-404`. Der
Durchstich modelliert Vorgesetzte über Prüfrelationen, wie `SPEC-348` Nr. 9 es verlangt. Liefer-Punkte, die mit dem
Umfang wachsen: drei. Ohne Befund an der DoD selbst.

## §6: Träger der Einträge

| Eintrag | Träger | Urteil |
|---|---|---|
| Mehrere Quellen im selben Modell | Je Fall ein Modell mit genau einer Regel mit Berechtigung (`activateSource`); Review-Negativbefund und W1 | tragfähig; Ausgang „entfallen“ |
| Löschfall grün durch `POLICY_UNAVAILABLE` | `assertRejected` verlangt den Code `OWN_ADVANTAGE_REJECTED`; Gruppe und Unterstellung sind nicht teilnehmerpflichtig | tragfähig; Ausgang „entfallen“ |
| Dienstidentität mit nicht wirksamer Verantwortung | Slice in `open/` | tragfähig. `personIds` und `members` lesen keinen Lebenszyklus; die Zusage aus `SPEC-348` Nr. 5 („auch während die Verantwortung nicht wirksam ist“) hält heute die Form des Codes, kein Fall. Der Folge-Slice nennt als günstigere Alternative einen Fall in `RecordIdentityDirectoryTest` (`make test`) neben dem Durchstich-Fall, der eine Regel ohne Berechtigung braucht. Ausgang „weiter offen“ mit Kennung |
| Zweite `PERSON` desselben Menschen | Slice in `open/`, der die Bedingung der ADR beobachtbar macht | **nicht tragfähig als Slice** (V-3) |

**Empfehlung zur zweiten `PERSON`.** Kein Slice. Die Bedrohung hat ihren Ausgang schon:
[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) nimmt sie in der Tabelle der hingenommenen Bedrohungen
mit Grenze `ARC-085`, Begründung und Erneut-prüfen-Bedingung hin; das ist der Ausgang „akzeptiert“ nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang. Dort steht auch: Eine Bedrohung ist kein Risiko des Slices,
und steht sie unter den Risiken, zieht sie mit ihrem Ausgang aus. Ein Slice in `open/` wäre ein zweiter Ausgang
derselben Bedrohung, der gegen die ADR driftet. Er hätte auch keinen Gegenstand mit Zusage: Das Lastenheft verlangt
keine Erkennung zweier `PERSON` desselben Menschen; nach `SPEC-348` Nr. 5 ist eine andere `PERSON` eine andere Person.
Ein Fall, der das Ist festhält, würde eine gelingende Selbstbegünstigung als erwartet festschreiben. Ein Fall, der die
Abweisung verlangt, widerspräche der Spezifikation. Beobachtbar wird die Bedingung „eine Person über zwei Principals,
die das Framework nicht als dieselbe erkennt, verschafft sich ein Recht“ im Betrieb, nicht im Durchstich. Ihr Zähler
ist eine Beobachtung, wenn ein solcher Fall auftritt, nicht ein Slice. §7 gibt dem Eintrag den Ausgang „entfallen als
Slice-Risiko — Bedrohung, akzeptiert in der ADR“. Soll eine Erkennung zugesagt werden, ist das ein Change Request am
Lastenheft und danach eine Folge-ADR, kein Folge-Slice dieser Welle.

## Wirkung auf die 16 Fälle aus slice-321

Alle 16 grün auf `8056821e4` und unter W3. Der gemeinsame Aufbau gibt der zweiten Identität `O` und der Dienstidentität
`S` die Berechtigung und legt `S` mit `identity_responsible` auf `A` an. Damit liegt `S` in `P` jedes alten Falls.
Keines der alten Modelle liest `S`, `E`, `x_department` oder die Prüfrelationen, also kann kein alter Fall durch
`S` abgewiesen werden oder grün werden. W1 färbt genau die fünf alten Abweisungen, W2 die beiden alten Verbotsfälle. Die
zulässigen alten Fälle mit Relation an die zweite Identität belegen jetzt eine Änderung zugunsten einer berechtigten
anderen Person; sie sind dadurch stärker, nicht schwächer. Der Diff in `MutationRightsPostgresTest` benennt allein
`probes` in `objects` um.

## Fälle aus `e938e374b` mit Review-Blick

- **Bedingung je Fall:** Jeder der 18 Fälle ruft `edge` bzw. `department` mit `rejected = true`. Die Rot-Bedingungen
  sind belegt: W1 färbt alle 18, W2 die neun Verbotsfälle darunter, W3 die zwölf zugunsten von `S` oder über
  `operator-zweit`. Die sechs Fälle über `operator-dienst` färbt M6 aus §3 (Person der Dienstidentität ist sie
  selbst).
- **Abteilung mit `i` gleich `S`:** `department(…, Party.SERVICE, …)` ändert `x_department` von `S`. `S` trägt die
  Berechtigung, `S` liegt nach der Änderung in `roots`, und `compareRule` vergleicht ohne Objekt; rot unter W3 (M7),
  wie §3 sagt.
- **KDoc gegen Code:** Die 18 Fälle tragen kein eigenes KDoc, ihre Namen sagen Begünstigte, Weg und Befehl, und jeder
  Name stimmt mit den Argumenten überein. Das KDoc von `edge` („über den Principal
  [principalId] …, ohne ihn über `operator`“) und von `department` gilt unverändert. Das Klassen-KDoc nennt die Fälle
  der Dienstidentität und der zweiten Principals nicht; es sagt weniger, nicht mehr als der Code.
- **Indikativ:** alle Namen im Indikativ. Vier Namen der Vorgesetzten setzen zwei finite Verben hintereinander
  („Vorgesetztenverbot … entfällt über delete … wird abgewiesen“); das ist sprachlich holprig, sagt aber nichts Falsches
  (H-1).
- **Sensor-Beschreibung:** V-2.

## Entscheidungs-Konformität

| Entscheidung | Code und Dokumente |
|---|---|
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 1 bis 3 | Die Fälle beobachten die Abweisung mit `OWN_ADVANTAGE_REJECTED`, unveränderten Rechtezähler bei Abweisung und erhöhten bei Erfolg; kein Fall verlangt eine Zustimmung statt der Abweisung |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Konsequenzen | Kein Fall schreibt die hingenommene Schwäche (zweite `PERSON`, Principal ohne Identität) als Erwartung fest; P2 und W3 zeigen sie nur als Mutation |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | drei Durchstiche auf dem verifizierten Stand, Exit 0 |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), AGENTS.md §3.8 | Stempel aus `make gates`; der Lauf auf `8056821e4` übernimmt oder stichprobt und ändert nichts |
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) T3 | 836 s unter 20 min |
| AGENTS.md §3.2, §3.6 | kein `@Suppress`, keine Untergrenze berührt |
| AGENTS.md §3.7 | KDocs gegen die Stellen gelesen; ohne Befund außer V-2 an der Sensor-Beschreibung |
| AGENTS.md §4 | Sensor-Zeile von `make durchstich` in `harness/README.md` nennt „Rechteprüfung“ und bindet [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); `harness/sensors/durchstich.md` nennt die neuen Fälle ohne Bestandszahl |
| AGENTS.md §6, Beleg mit Commit | `a5004d883`, `3b0f25478` und `e938e374b` liegen nur auf dem Zweig; sie lösen auf `main` auf, wenn der Zweig ohne Rebase übernommen wird (A-4) |
| Commit-Messages | jeder der neun Commits nennt `slice-322`, keiner `SPEC-*` oder `ARC-*` |

## Plan-vs-Code-Diff

| Plan §3 | Diff | Abweichung |
|---|---|---|
| `MutationRightsModel` | ja | — |
| `MutationRightsFixture` | ja | — |
| `MutationRightsSourcesPostgresTest` (Fälle je Liefer-Punkt: 12 + 12 + 30) | ja, 54 | — |
| `MutationRightsPostgresTest` (`Holdings.objects`) | ja | — |
| `harness/sensors/durchstich.md` | ja | V-2 |
| Code im Objektpfad nur bei Lücke | keiner | — |
| Mutationstabellen | W1 bis W3 bestätigen M2, M3 (über W1), M7 und P2 auf dem Kopf | — |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Ohne Fall bleibt die Kreuzung beider Teile von Liefer-Punkt 3: die Dienstidentität `S` als Begünstigte über `operator-zweit` oder über ihren eigenen Principal `operator-dienst`. Die DoD verlangt sie nicht einzeln; `P` entsteht je Person, und W3 zeigt Principal-Auflösung und Mitgliedschaft der Dienstidentität getrennt rot. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“; `SPEC-348` Nr. 5 | `MutationRightsSourcesPostgresTest.kt` · »edge(MANAGER_SHAPE, Change.ADD_BY_UPDATE, Party.SERVICE, rejected = true)« | ja — ein Fall mit `Party.SERVICE` und `SECOND_PRINCIPAL` | Lesart nur in Teilen belegt |
| V-2 | LOW | Die Sensor-Beschreibung sagt: „An Gruppe und Vorgesetzten werden Objektbefehl, `createRelation`, `deleteRelation` und das Löschen … auch über den Principal der … Dienstidentität und über einen zweiten Principal … abgewiesen“. Am Objektbefehl laufen über die zweiten Principals und zugunsten von `S` nur die Fälle zum Gewinn (`ADD_BY_UPDATE`), nicht die zum Wegfall (`REMOVE_BY_UPDATE`). Der Satz sagt mehr als die Fälle. Außerdem bricht die Zeile „`x_department` der Identität. Abgewiesen mit“ den Absatz nach wenigen Wörtern um. | AGENTS.md §3.7 und §4 | `harness/sensors/durchstich.md` · »An Gruppe und Vorgesetzten werden Objektbefehl, `createRelation`, `deleteRelation` und« | nein — Lesen gegen die Fälle | Beschreibung sagt mehr als die Fälle |
| V-3 | MEDIUM | §6 legt die zweite `PERSON` desselben Menschen auf einen Slice in `open/`. Die Bedrohung hat ihren Ausgang „akzeptiert“ mit Trigger bereits in [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md). Ein Slice wäre ein zweiter Ausgang ohne Zusage im Lastenheft; ein Fall würde entweder die Selbstbegünstigung festschreiben oder `SPEC-348` Nr. 5 widersprechen. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Tabelle der hingenommenen Bedrohungen | slice-322 §6 · »Träger: die Closure legt einen Slice in `open/` an, der die Bedingung der ADR beobachtbar macht« | nein — Lesen gegen ADR und Regelwerk | Bedrohung als Slice-Risiko geführt |
| H-1 | INFO | Vier Fallnamen an den Vorgesetzten reihen zwei finite Verben („… entfällt über delete … wird abgewiesen“). | AGENTS.md §3.7 | `MutationRightsSourcesPostgresTest.kt` · »Vorgesetztenverbot entfällt über delete zugunsten der Dienstidentität wird abgewiesen« | nein | — |
| H-2 | INFO | `make durchstich` dauert 715 s, die drei Durchstiche 836 s gegen 20 min aus T3 von [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md). Je Fall eine Mandanten-Fixture ist gewollt (§3); die Reserve schrumpft mit jedem solchen Slice. | [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) T3 | Lauf `make durchstich` auf `8056821e4` | ja — Dauer der drei Läufe | — |
| H-3 | INFO | In der Ausgabe von `make gates` erscheint zwischen `contract-test` und `stempel-probe` die Zeile „stempel: test-blf-testing-jdk21 offener Belegentzug; Stempel stempel/test-blf-testing-jdk21 geloescht“. Der Stempel liegt danach unverändert, `git status` ist leer; die Zeile stammt aus einem gestellten Lauf von `make stempel-probe`. Sie liest sich wie ein Befund am echten Bestand. Außerhalb dieses Slice. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | Ausgabe von `make gates` · »offener Belegentzug; Stempel stempel/test-blf-testing-jdk21 geloescht« | ja — `make gates` | — |

## Auflagen an die Closure

- **A-1** — §6: Einträge 1 und 2 „entfallen“ mit Träger wie oben. Eintrag 3 „weiter offen“ mit der Kennung des neuen
  Slice in `open/`; dieser nennt den Fall in `RecordIdentityDirectoryTest` als Alternative.
- **A-2** — §6 Eintrag 4 (V-3): kein Slice. §7 gibt dem Eintrag den Ausgang „entfallen als Slice-Risiko — Bedrohung,
  akzeptiert in [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)“. Legt der Planner trotzdem einen Slice
  an, begründet §7, welche Zusage im Lastenheft er hält.
- **A-3** — V-2: Der Satz in `harness/sensors/durchstich.md` nennt am Objektbefehl über die zweiten Principals und
  zugunsten der Dienstidentität den Gewinn, nicht beide Richtungen; der Umbruch nach „Abgewiesen mit“ wird
  zusammengezogen. Reine Markdown-Änderung, danach `make docs-check`.
- **A-4** — Die Belege in §3 (`a5004d883`, `e938e374b`) und dieser Bericht (`8056821e4`) lösen auf `main` nur auf, wenn
  der Zweig ohne Rebase übernommen wird. Sonst nennt §7 die Vorgänger auf `main` und die geänderten Dateien
  (AGENTS.md §6).
- **A-5** — Die 18 Fälle aus `e938e374b` hat kein Reviewer gesehen; §7 nennt diesen Bericht als ihre Durchsicht oder
  verankert ein Nachschau-Review.
- **A-6** — Finding-Klassen des Code-Reviews und dieses Berichts in §7; Beobachtungs-Register fortgeschrieben; V-1 und
  H-2 als Hinweise.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Bedrohung als Slice-Risiko geführt · Beschreibung sagt mehr als die Fälle · Lesart
nur in Teilen belegt

## Verdikt

**DoD erfüllt; Merge-blockierend: nein.** Belegt auf `8056821e4` sind die drei Liefer-Punkte mit 54 Fällen, `make gates`
und die drei Durchstiche. Der Diff ändert keinen Hauptcode und senkt keine Untergrenze. Die 16 Fälle aus slice-321
bleiben grün und unverändert in ihrer Aussage. Die eigenen Mutationen W1 bis W3 färben jeweils genau die erwartete
Menge. Liefer-Punkt 3 trägt das Kriterium nach `e938e374b` in allen drei Lesarten an allen drei Quellen. V-3 betrifft
nicht den Code, sondern den Ausgang eines §6-Eintrags; er wird in der Closure-Notiz gelöst (A-2), ebenso V-2 (A-3).

**Übergabe:** an den Planner (A-1, A-2, A-4 bis A-6) und den Implementer (A-3). Dieser Bericht ersetzt kein Review; er
prüft Zusage und Beleg, nicht den Diff gegen Plan und Hard Rules.
