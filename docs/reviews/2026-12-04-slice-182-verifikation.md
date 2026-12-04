# Review-Report: slice-182 — Verifikation (Modul 11) — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 2, LOW 4, INFO 3.

**Rolle und Kontext:** Verifier, gleiche Maschine, anderer Kontext, kein Self-Review. Das Zweitlesen der
Spezifikation durch w2 (andere Maschine) habe ich als Eingang gegen den Stand auf `main` geprüft. Die Frage lautet
„Bauen wir es richtig?“, gegen Plan, DoD, Lastenheft und Spezifikation. Ich ändere nichts.

**Review-Art:** Verifikation (Modul 11): DoD je Zeile, Lastenheft zuerst, Plan-gegen-Code, Beleg-Form.

**Gegenstand:** `slice-182`, verifizierter Stand `8711653a` (= `origin/main`).

- Spezifikation: `9f63fcc7`, `25775bbb` (Zweitlesen w2).
- Plan: `9a71bacd`, `6e2a09e2`, `a53bb648`.
- Code: `be80e585`, `1294aa70`, `c5045a20`, `b5285d7a`, `db092d73`, `d54a176a`.
- Stempel: `3fbbd0ad`, `a4dad44c`, `719757b3`, `8711653a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Plan `slice-182` §1 bis §8; Review `docs/reviews/2026-12-04-slice-182.md` (F-1 bis F-10).
- Lastenheft zuerst: [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) a) bis g),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) d), g),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- [SPEC-387](../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 1 bis Nr. 11,
  [SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 5 und 6, `SPEC-288`,
  [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1,
  [SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
  [SPEC-384](../../spec/specification.md#spec-384--berechtigungsmodell-struktur-prüffälle-und-aktivierung).
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4, §6;
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Der Implementer nennt als Durchstich-Beleg `bb3be955` (Exit 0 je Target, von w1 gefahren).

**Eigener Lauf:**

- Wegwerf-Arbeitsbaum `../open-iam-ver182`, detached auf `origin/main`. `.harness/state/bin` kopiert, `tools` als
  Symlink. Nach dem Lauf entfernt. Kein Docker, kein `make gates`, nichts committet oder gepusht.
- `bash tools/repo/gradle.sh test` auf unverändertem Stand: Exit 0. `test-blf-testing-jdk21` und `-jdk25` sowie
  `test-open-iam-testing-jdk21` und `-jdk25` sind `uebernommen PASS`. Der Stempel auf `main` deckt also den Stand.
  Rotiert zur Stichprobe wurden `test-blf-model-jdk21` und `test-referenzanwendung-jdk25` (beide PASS).
- Einzelsensoren: `make docs-check-host` mit 0 Befunden (1652 Dateien), `make solid-check` mit 0 Befunden
  (477 Kotlin-Dateien).
- Zeilenlänge der geänderten Kotlin-Dateien: keine Zeile über 120 Zeichen.
- Menge der Verletzungen: `PolicyQueryAnswerDefect` 130 Einträge (vor dem Slice 90), `PolicyQueryDefect` 69 (vorher
  66). Jede Verletzung steht in `PolicyQueryAnswerViolationTest` bzw. `PolicyQueryViolationTest`, und der Test prüft
  `assertEquals` auf Mengengleichheit der gefärbten Szenarien. Dazu der Test „jede eingespielte Verletzung ist
  verbaut“ und der Test „jedes Szenario ab PQP-SC-14 und ISO-10 ist durch eine Verletzung gedeckt“.

Vier Mutationen im Testdouble (`src/test`), je ein eigener Lauf von `gradle.sh test`. Der Aufruf nimmt keinen Filter,
und die geänderte Einheit läuft. Danach `git checkout`:

| Probe | Stelle | Ergebnis |
|---|---|---|
| M1 | `PathSearch.search`: `limits.depth` als `maxOf(objectSide, identitySide)` statt Summe | rot: allein `PQP-SC-43` („limits.depth bei zwei Schritten ist 4, erwartet 5“) |
| M2 | `activeOf`: der Stand von B wird nicht gefunden (Rückfall auf Fremdstand nach dem ersten Eintrag) | rot: allein `ISO-10` („check unter B: … model=null, erwartet … dB“) |
| M3 | `skippedRules`: auch für den Handelnden werden `call.*`-Regeln in `unconsidered` geführt | rot: `PQP-SC-50` („Erklärung bei FAILED über Self: unconsidered [c-update], erwartet []“) neben 14, 15, 20 und 24, die dieselbe Zusage lesen |
| M4 | `meeting`: längster statt kürzester Weg bei mehreren | grün (Exit 0). Das ist der erwartete Ausgang: der Teil-Vermerk „kürzester Weg nur dort, wo allein einer besteht“ ist ehrlich. |

**Nachtrag (nach dem Lauf, Stand `f440a7a0` auf `main`).**

- V-2 und V-3 sind behoben in `8cf935b3` (Architect): `ISO-10` in der Spezifikation trägt alle sechs Operationen, das
  Beispiel zur Tiefe beide Seiten.
- V-4 ist behoben in `0f6913cb`.
- V-5 und V-6 sind behoben in `4fa44755` (Implementer: `PQP-SC-10` liest `complete` an `draft` und `active`,
  `ISO-10` trägt einen Teil-Vermerk). Diese Nacharbeit habe ich **nicht nachverifiziert**; sie steht unter Vorbehalt
  (Plan §7).
- V-1: Die Durchstiche liefen von w1 auf `main` `eedf5d53`, je Exit 0. Die Dateiliste bis `f440a7a0` steht im Plan §3.

Die Findings unten bleiben im Wortlaut des Laufs.

---

## DoD je Zeile

| DoD-Zeile | Stand | Befund |
|---|---|---|
| 1. Lücken 1 bis 11 in `SPEC-387`/`-304`/`-288` festgelegt, mit Lesart-Kennzeichnung; Lücke 10 bestätigt | erfüllt (bei V-2 und V-3 nachzuziehen) | Nr. 11 a) bis j) führen alle zehn Festlegungen. Lücke 2 steht in b), Lücke 10 in Nr. 7 a) und `SPEC-288`. ISO-10 steht in `SPEC-304` Nr. 1. Das Lastenheft ist unberührt (`spec/lastenheft.md` nicht im Diff). Jede der zehn Nr. 11-Festlegungen trägt „Lesart der Spezifikation“. |
| 2. Je sichtbare Festlegung ein Szenario mit Verletzung, die genau die Szenarien färbt, die dieselbe Zusage prüfen | erfüllt, ohne Befund an der Zuordnung | Zuordnung: a) `-38`/`-39`/`-40`/`-10`, c) `-41`, d) `-42`/`-43`, e) `-44`, f) `-45`/`-46`/`-47`, g) `-48`/`-49`, h) `-50`, i) `-51`, j) `ISO-10`. Mengengleichheit ist maschinell geprüft. |
| 3. Doku und Register: Teil-Vermerke `PQP-SC-21`/`-22`, Zeile `make contract-test` | erfüllt | `SEEN_LIMITS` und `SEEN_PATH` sind nachgezogen. `bauen-und-testen.md` nennt `ISO-10` ohne Zahl aus dem Bestand (`AGENTS.md` §4). Die Zeile in `harness/README.md` trägt [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) und
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) schon, die Bindung ändert sich nicht. |
| 4. `make gates` grün | von mir nicht gefahren (Vorgabe) | Der Stempel auf `main` deckt den Stand: der Testlauf ist `uebernommen PASS`. `docs-check-host` und `solid-check` allein: 0 Befunde. Der Lauf von `make gates` selbst liegt in `.harness/state/` und ist im Repo nicht belegt. |
| 5. Review-Report liegt vor | erfüllt | `docs/reviews/2026-12-04-slice-182.md`, 0 HIGH, 3 MEDIUM, 5 LOW, 2 INFO. Alle zehn Befunde sind behoben, in Plan §6 geführt oder bestätigt (siehe unten). |
| 6. Closure-Notiz, Register, Risiken §6, Paarungen | offen bis Closure | Plan §7 ist „offen bis zur Closure“. §6 führt drei Risiken, je mit „Ausgang: bei Closure“. Häkchen bleiben offen. |

## Review-Findings F-1 bis F-10 gegen den Stand

| Finding | Stand | Beleg |
|---|---|---|
| F-1 (Nr. 11 h) gegen [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f)) | behoben | Nr. 11 h) nennt `unconsidered` bei `FAILED` und `NOT_ACTIVE` für eine abwesende Identität und kennzeichnet es als „Lesart zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) a) und f)“. `PQP-SC-50` liest `unconsidered` je Frage (`c-update` bei `FAILED`, `c-read` bei `NOT_ACTIVE`, leer über den Handelnden). M3 färbt es. `SEEN_FAILED` nennt die Grenze ehrlich. |
| F-2 (`limits.depth` Summe) | behoben | `PQP-SC-43` hat einen zweiten Aufbau mit beiden Seiten (Tiefe 4 + 1 = 5, drei Wegeinträge). M1 färbt allein `-43`. Ich habe den Aufbau von Hand gegen `SPEC-385` Nr. 5 gerechnet: Der erste Schritt steht bei 2 gegen 2 (Gleichstand, die Seite des Objekts erweitert, Tiefe 4). Beim zweiten Schritt stehen 3 Beziehungen der Seite des Objekts gegen 2 der Seite der Identität, die Identität erweitert (Tiefe 1). Die Summe ist 5. Das stimmt. |
| F-3 (ISO-10 jede Operation) | behoben | Unter B und unter C je sechs Operationen. Je Operation eine eigene Verletzung (`ACTIVE_FALLS_BACK_CHECK/_EXPLAIN/_OBJECTS/_IDENTITIES`, `CHECK_MODEL_FALLS_BACK`, `SIMULATE_FALLS_BACK`), jede färbt allein `ISO-10`. |
| F-4 | behoben | Nr. 11 a): `complete` ist wahr bei `process`, falsch bei `identities` auch mit dem Aufrufer als einzigem Kandidaten. `PQP-SC-10` liest `draft.complete`, `PQP-SC-40` den Fall „Aufrufer allein“. |
| F-5 | behoben | Nr. 11 f) legt fest, dass Schritt (1) auch dem „vor allem anderen“ von Nr. 10 a) vorausgeht. Die Klammer sagt jetzt „eine Berechtigung, die der Aufruf als Ganzes braucht“. |
| F-6 | behoben | `SPEC-304` Nr. 1 nimmt `ISO-10` vom Satz „Jeder eigene Adapter besteht sie“ aus und verweist auf `SPEC-387` Nr. 1. |
| F-7 | behoben | b), e), g), j) tragen jetzt „Lesart der Spezifikation“. |
| F-8 | behoben | Keine Zeile über 120 Zeichen; der KDoc-Umbruch steht sauber. |
| F-9 | behoben | Plan §6 führt die Kopplung zu `slice-193` (`model` bei `DENY` in `ISO-10`, `FAILED`-Zweig in `PQP-SC-50`) als drittes Risiko. |
| F-10 | bestätigt | `StepSeed.repeated` (Default `false`) und `ContractTenants.C` sind additiv. Außerhalb von `blf-testing` gibt es keinen Nutzer von `StepSeed`, `PolicyQueryFixture` oder `PolicyQuerySubject`. Der Gesamtlauf von `gradle.sh test` auf dem Stand ist grün (Szenarien von `slice-163`, `-177`, `-195`, `-194`, `-197` bestehen, soweit sie in diesem Lauf fahren). |

## Lastenheft zuerst

Geprüft gegen [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

| Festlegung | Verengt oder erweitert eine Zusage? |
|---|---|
| Nr. 11 a) `complete` | Nein. [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f) „erscheint nie als vollständig“ für abwesende Identitäten ist wörtlich übernommen. Die Wahrheit für den Handelnden und für `process` ist Lesart und gekennzeichnet. |
| Nr. 11 h) `unconsidered` bei `FAILED`/`NOT_ACTIVE` | Nein, nach der Änderung deckt sie f) („nennt sie“, auch als Erklärung). Keine Verengung, solange der Stand die Regeln liefert. Die Ausnahme „Stand liefert sie nicht“ ist als Lesart gekennzeichnet und in `SEEN_FAILED` als ohne Aufbau geführt. |
| Nr. 11 h) „kein `matched`/`reason` bei `FAILED`“ | Nein. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) verlangt `DENY` auch bei gefundener Erlaubnis. Lesart gekennzeichnet. |
| Nr. 11 e), f), g), i), j) | Keine Erweiterung; i) setzt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) d) („wird verweigert“) um. |
| Gekennzeichnete Lesarten b), e), g), h)-Rest, j) | Ja, alle gekennzeichnet (siehe F-7). |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v<X.Y.Z>` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill
— Tag einsetzen, denn diese Zeile wandert in den eingefrorenen Report.

<!-- Kein Fließtext, kein Lösungsvorschlag im Befund — je ein Finding pro
     Zeile, 1-2 Sätze. Absichtlich (noch) nicht gate-geprüft: d-check
     `structure` (`table.column[].cell-max-chars`) könnte die Spalten
     `Befund`/`Klasse` zellenlängen-prüfen, sobald genug reale Reports
     zeigen, welche Grenze die gelebte Praxis trägt — verfrüht gesetzt,
     bricht sie am ersten gründlichen Befund. -->

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | **Durchstich-Beleg liegt nicht im Repo, Belegform fehlt.** Der Slice ändert `.kt`-Dateien außerhalb der Ausnahmen (`blf-testing`), also braucht er den Beleg der drei Durchstich-Targets ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). Der Beleg ist eine Meldung von w1 (Exit 0 je Target auf `bb3be955`); ich habe ihn ohne Docker nicht fahren können. Plan §3 und §7 tragen ihn nicht. Der belegte Stand `bb3be955` liegt auf `main`, enthält die Szenarien `be80e585`, `1294aa70`, `c5045a20` und `b5285d7a`, aber nicht die Nacharbeit `db092d73` und `d54a176a`. `AGENTS.md` §6 verlangt für diesen Fall den Vorgänger auf dem Hauptzweig und die Dateien bis zum belegten Stand, oder der Lauf läuft neu. Die Dateien `bb3be955..8711653a` außerhalb von Markdown, `docs/`, `spec/` und `stempel/`: 14 Dateien von `blf-testing` (Nacharbeit dieses Slice), 14 Dateien von `open-iam-testing` (`slice-195`), `repo.mk` und `tools/repo/stempel-probe.sh` (`slice-203`). Keine liegt im Weg der Durchstiche: `referenzanwendung/build.gradle.kts` hängt weder von `blf-testing` noch von `open-iam-testing` ab (`git grep` zeigt allein `open-iam-testing -> blf-testing`). Die Aussage ist plausibel, aber ungeschlossen. | `AGENTS.md` §6 (Beleg mit Commit); [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); Skill „Behauptung ohne Bestätigung“ | Plan `slice-182` §3, §7; `git diff --name-only bb3be955..8711653a` | nein: Docker | Beleg nur als Meldung, ohne Dateiliste bis zum verifizierten Stand |
| V-2 | MEDIUM | **`SPEC-304` `ISO-10` (Aufbau und Orakel) ist schmaler als der Fall im Testkit.** Die Tabellenzeile nennt unter B und unter C allein `check` („unter B und unter C `check` wie unter A“); C hat „keinen aktiven Stand“. Der Fall im Testkit fragt unter B und C je sechs Operationen und legt in C zusätzlich den nicht aktiven Stand `c`/1 an (`checkModel unter C mit dem Stand von C` gelingt). Er erwartet zudem unter B `checkModel` und `simulate` als `ACCESS_DENIED`, unter C `simulate` als `ACCESS_DENIED`, `identities` als `ACCESS_DENIED` und `objects` leer ohne `model`. Das ist aus Nr. 11 j), Nr. 11 g), Nr. 9 f) (1), Nr. 8 und Nr. 10 a) ableitbar, steht aber nicht in der Fallzeile. Das Review (F-3) forderte den Fall je Operation; der Architect hat `25775bbb` geschrieben, ohne die Zeile nachzuziehen. Der Fall „lies nur, was die Spezifikation sagt“ ist verfehlt: Wer `ISO-10` aus `SPEC-304` baut, baut den schmaleren Fall. | [SPEC-304](../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) Nr. 1; Plan §3 „Review F-3“; „Szenarien lesen nur, was SPEC sagt“ | `spec/specification.md` Zeile der Tabelle `ISO-10` (Aufbau: „unter B und unter C `check` wie unter A“) gegen `PolicyQueryIsolationCases.kt` `readsStandAndStockOfB`, `readsNoStandInC` | ja: Lesen | Spezifikation und Fall verschieden breit |
| V-3 | LOW | **Beispiel in Nr. 11 d) trägt nur die Seite des Objekts.** Das Beispiel (Tiefe 4, „bei `POLICY_MAX_DEPTH` von mindestens 4“) zeigt nicht die Summe beider Seiten, obwohl d) sie als Festlegung nennt. Die Fassung mit beiden Seiten (Tiefe 5, zwei Schritte `T` und `S`) steht allein im KDoc von `PQP-SC-43`. Sie braucht `POLICY_MAX_DEPTH` ≥ 5. Die Zahl habe ich nachgerechnet, sie stimmt gegen [SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 5. Die Guard-Meldung `"POLICY_MAX_DEPTH ${fixture.maxDepth} liegt unter der Tiefe"` nennt die verlangte Tiefe nicht. | [SPEC-387](../../spec/specification.md#spec-387--berechtigungsabfragen) Nr. 11 d); [SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 5 | `spec/specification.md` · „Bei `POLICY_MAX_DEPTH` von mindestens 4“; `PolicyQueryExplainDetailCases.kt` · `check(fixture.maxDepth >= DEPTH_TWO_SIDED)` | nein: Lesen und Rechnen | Orakel steht allein im Testkit, nicht im Beispiel der Spezifikation |
| V-4 | LOW | **Tippfehler in der Spezifikation:** `- - h)` (zwei Aufzählungszeichen) in `SPEC-387` Nr. 11, Zeile 4528 von `spec/specification.md`. Er entstand in `25775bbb` und wird als verschachtelter Punkt gesetzt; `h)` hängt dann unter `g)`. Das Doku-Gate (`make docs-check-host`) findet ihn nicht. | Maintainability | `spec/specification.md` · „    - - h) **`FAILED` und nicht aktive Identität“ | ja: `grep -n '^    - - '` | Formfehler in der Spezifikation |
| V-5 | LOW | **`PQP-SC-10` liest `draft.complete`, nicht `active.complete`.** Der Eintrag eines Prozesses trägt auch am `active` ein `complete`; die Verletzung `PROCESS_INCOMPLETE` setzt es für beide, der Oracle liest nur eines. Kein Teil-Vermerk nennt das (`SEEN_READS` ist `ohne die Lesbarkeit der Werte`). | Plan §2 Zeile 2 „was am Port nicht sichtbar ist, steht als Teil-Vermerk“ | `PolicyQuerySimulationCases.kt` · `oracle(result.draft.complete)`; `PolicyQueryScenarios.kt` · `SEEN_READS` | ja: Lesen | Gelesenes Feld deckt nicht beide Seiten, ohne Vermerk |
| V-6 | LOW | **`ISO-10` hat keinen Teil-Vermerk.** `ContractCase("ISO-10", …)` trägt keinen. Nicht gelesen sind die Lesbarkeit je Wert (Nr. 5, Nr. 8), die Gleichstand-Seitenwahl und der Rückfall auf den Stand der Installation allein für `check` unter C. Der Rückfall auf B oder die Installation ist nur über die Wahl des ersten Eintrags in `activeOf` gesetzt (`LinkedHashMap`, Einfügereihenfolge), also an einen Stand A gebunden. | Plan §2 Zeile 2 | `PolicyQueryIsolationCases.kt` · `val cases = listOf(ContractCase("ISO-10", ::activeStandIsPerScope))`; `MemoryPolicyQuery.kt` · `activeOf` | ja: Lesen | Fall ohne Vermerk der ungeprüften Rückfallwege |
| V-7 | INFO | `SEEN_DEPTH` sagt „Gleichstand ohne Fall“, obwohl der erste Schritt des zweiten Aufbaus von `PQP-SC-43` bei 2 gegen 2 steht. Der Teil-Vermerk bleibt ehrlich: Die Wahl der Seite bei Gleichstand ist am Port nicht beobachtbar, denn die Summe ist in beiden Richtungen 5. | `PolicyQueryScenarios.kt` `SEEN_DEPTH` | Rechnung gegen [SPEC-385](../../spec/specification.md#spec-385--auswertung-der-ausgelieferten-policy) Nr. 5 | nein | — |
| V-8 | INFO | Plan §3 nennt `ContractCases.kt`, `PolicyQueryFixture.kt` und `PolicyQueryFormCases.kt` nicht in der Dateitabelle (Pfad-Kandidaten sind `blf/testing/blf-testing/src/main` und `src/test` insgesamt). Keine Abweichung gegen §1. | Plan §3 | — | nein | — |
| V-9 | INFO | Die Diff-Zeile in `docs/developer/bauen-und-testen.md` für `make contract-test` trägt `) ; ein Bericht` (Leerzeichen vor dem Semikolon). Sie stammt aus `slice-195`, nicht aus diesem Slice. | `bauen-und-testen.md` | — | nein | Zufallsfund, nicht diesem Slice zuzurechnen |

## Negativbefunde

<!--
Eine Zeile pro betrachtetem Bereich. Ohne diesen Block ist "keine
Findings" nicht von "nicht geprüft" unterscheidbar (Modul 10
§Reviewer berichtet auch, was er nicht gefunden hat).
-->

| Bereich | Ergebnis |
|---|---|
| Lastenheft (Verengung, Erweiterung, Lesart-Kennzeichnung) | geprüft, ohne Befund über F-1 hinaus (behoben): Nr. 11 a) bis j) tragen alle „Lesart der Spezifikation“; keine Zusage von [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) oder [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ist verengt oder erweitert. |
| Decken-Regel der Straten | geprüft, ohne Befund: `git diff -U0` auf `spec/specification.md` zeigt keine ADR, keinen Slice, keine Welle, keinen Hash; Lastenheft und Sicht unverändert. |
| Szenarien lesen nur, was `SPEC-387`/`-385`/`-288`/`-304` sagen | geprüft, ohne Befund außer V-2 und V-3. Die Orakel von `PQP-SC-10`/`-40`/`-43`/`-50` sind gegen die Spezifikation nachgerechnet bzw. gelesen: `unconsidered` bei `FAILED`/`NOT_ACTIVE` (`PQP-SC-50`), `complete` bei `process` und `identities` (`-10`, `-40`), Tiefe beider Seiten (`-43`), `ISO-10` je sechs Operationen unter B und C. |
| Teil-Vermerke ehrlich | geprüft, ohne Befund über V-5/V-6 hinaus: `SEEN_FAILED`, `SEEN_DEPTH` und „kürzester Weg“ stimmen mit dem Beobachtbaren überein; M4 bestätigt den letzten (längster Weg bleibt grün). |
| Verletzungen mengengleich | geprüft, ohne Befund: 130 + 69 Einträge, Mengengleichheit `assertEquals`, „verbaut“-Test, Deckungstest; M1 bis M3 färben genau die gelesenen Szenarien. |
| Testkit-API-Kompatibilität | geprüft, ohne Befund: additive Änderungen, kein Nutzer außerhalb des Moduls; Gesamtlauf grün. |
| Kopplung zu `slice-193` | geprüft, ohne Befund: Plan §6 führt sie; `slice-193` §6 führt sie ebenfalls. |
| `AGENTS.md` §3.2 (Suppression) | geprüft, ohne Befund: keine Inline-Suppression im Diff, `make solid-check` 0 Befunde. |
| `AGENTS.md` §3.6 (Gates nicht gelockert) | geprüft, ohne Befund: keine Schwelle, Regel oder Allowlist im Diff. |
| `AGENTS.md` §3.7 (Kommentare) | geprüft, ohne Befund: kein Konjunktiv über verworfene Alternativen in den neuen KDocs. |
| `AGENTS.md` §3.8 (Stempel) | geprüft, ohne Befund: `3fbbd0ad`, `a4dad44c`, `719757b3`, `8711653a` tragen allein Dateien unter `stempel/`; der Lauf übernimmt sie (`uebernommen PASS`). |
| `AGENTS.md` §4 (Zahl aus dem Bestand) | geprüft, ohne Befund: `bauen-und-testen.md` und `harness/README.md` nennen für `ISO-10` keine Zahl. |
| Commit-Nachrichten | geprüft, ohne Befund: je `LH-*`-Kennung, keine `SPEC-*`/`ARC-*`. |
| Zeilenlänge, Referenzen, Pins | `make docs-check-host`: 0 Befunde; Kotlin-Zeilen alle ≤ 120. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Beleg nur als Meldung, ohne Dateiliste bis zum verifizierten Stand ·
Spezifikation und Fall verschieden breit · Orakel steht allein im Testkit, nicht im Beispiel der Spezifikation ·
Formfehler in der Spezifikation · Gelesenes Feld deckt nicht beide Seiten, ohne Vermerk · Fall ohne Vermerk der
ungeprüften Rückfallwege

<!--
Die Klassen-Zeile ist der Übergabepunkt in den Steering-Loop-ZÄHLER. Sie
wird bei der Slice-Closure (§7) ins Beobachtungs-Register eingetragen und
dort gezählt; bei 3x wird der Reviewer-Skill geschärft (Modul 10 §Pflege).

DIE KLASSEN-BEZEICHNUNG MUSS ÜBER LÄUFE HINWEG STABIL SEIN. Dieser Report
kennt das Register NICHT (er ist Lauf-Beleg) — die Zuordnung zur Beobachtung
passiert erst bei der Slice-Closure und braucht den wiedererkennbaren Namen.
Ab dann zitiert die Closure die Kennung; dort ist die Bezeichnung nur noch
Label. Niemand muss alte Reports lesen: die Häufung steht im Register, nicht
in einem Archiv-Scan.
-->

## Verdikt

**Verifiziert mit Auflagen, nicht closure-fähig bis V-1 und V-2 ausgeräumt sind.** Der Code hält jede DoD-Zeile 1
bis 3, und die Review-Findings F-1 bis F-9 sind behoben. Drei Mutationen färben genau die gelesenen Szenarien, die
vierte bestätigt einen Teil-Vermerk. Gesamtlauf von `gradle.sh test` auf `8711653a` grün; `docs-check-host` und
`solid-check` allein ohne Befund. Die DoD-Zeilen 4 bis 9 bleiben offen: `make gates` habe ich nicht gefahren, der Rest
folgt bei der Closure.

- **Merge-blockierend:** nein für die Spezifikation und den Code.
- **Closure-blockierend:** ja für V-1 und V-2.
  - V-1: Der Implementer trägt den Beleg mit dem belegten Stand `bb3be955`, dem verifizierten Stand `8711653a`, der
    Dateiliste bis dorthin und der Begründung in Plan §3 oder in die Closure-Notiz ein. Alternativ läuft der
    Durchstich neu.
  - V-2: Der Architect zieht die Zeile `ISO-10` in `SPEC-304` Nr. 1 auf den gebauten Fall nach (sechs Operationen
    unter B und C, Stand `c`/1 in C), oder der Implementer vermerkt den Überschuss.
- V-3 bis V-6 blockieren nicht. V-3 und V-4 gehen an den Architect; V-5 und V-6 gehen an den Implementer
  (Teil-Vermerk) und in die Closure §7 als Finding-Klassen.

**Stand nach dem Nachtrag oben:** V-2 bis V-4 behoben (Architect), V-5 und V-6 behoben (Implementer, nicht
nachverifiziert), V-1 durch Durchstiche von w1 auf `eedf5d53` je Exit 0 belegt; die Dateien bis `f440a7a0` nennt
Plan §3.

**Übergabe an den Planner:** Plan-vs-Code-Diff: Der Plan §3 beschreibt die gebauten Dateien, Lücke 2 und Lücke 10
tragen laut Plan kein Szenario und erhalten auch keines. `limits.effort` genau bleibt Teil-Vermerk von `PQP-SC-21`.
Dieser Report ersetzt weder Review noch Validierung.

**Übergabe (Format):** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieser Skill, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht. Der Report ersetzt keine
Verifikation — DoD-/Spec-Konformität prüft der Verifier separat
(Modul 11; anderes Prüf-Artefakt, anderer Eingabe-Kontext).
