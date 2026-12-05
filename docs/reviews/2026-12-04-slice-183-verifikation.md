# Verifikationsbericht: slice-183 — 2026-12-04

**Rolle:** Verifier (Modul 11), gleiche Maschine, anderer Kontext. Das Zweitlesen der Spezifikation lief auf einer
anderen Maschine (w3). Ich habe nichts repariert.

**Review-Art:** Verifikation (Modul 11) gegen DoD, Plan, Spezifikation und Hard Rules. Sie ist weder Code-Review noch
Validierung.

**Gegenstand:** `slice-183` (Lücken der IAM-Vertragsfälle: Architect-Entscheid, danach Fälle).

- Stand `origin/main` = `373300ce`, Wegwerf-Worktree detached.
- Bau: `bad23388`, `c81de362`, `1f6530fd`, `463a824f`, Nacharbeit `2943efc9`, dazu Stempel.
- Alle Bau-Commits liegen auf `main`. `eedf5d53` ist Vorfahr von HEAD und enthält `bad23388`, `c81de362`,
  `1f6530fd`, `463a824f`, `d6ce1ff6`. Es enthält nicht `2943efc9`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 (Berichtsform nach Review-Report-Vorlage)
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

- Plan `slice-183` §1 bis §8 (DoD offen bis Closure).
- Lastenheft zuerst gelesen: [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
  (Boundary „eigener Adapter“), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität).
  `spec/lastenheft.md` ist im Diff nicht berührt.
- `SPEC-299` Nr. 2 d) und e), `SPEC-300` Nr. 2 e), `SPEC-304` Nr. 1, `SPEC-358` Nr. 1, `SPEC-500`, `SPEC-450` Nr. 5, 6
  und 10, `SPEC-501` Nr. 4 c), 5, 6 und 11, `SPEC-181`.
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (beide `Proposed`),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Review `2026-12-04-slice-183` (0 HIGH, 2 MEDIUM, 0 LOW, 5 INFO) und Zweitlesen w3
  `2026-12-04-slice-183-spec-zweitlesen` (0/1/4/2).
- `AGENTS.md` §3.2, §3.6, §3.7, §3.8, §4, §6 (Hard Rules).

**Eigene Läufe** (Wegwerf-Worktree, `.harness/state/bin` kopiert, `tools` verlinkt, kein Docker, kein `make gates`):

| Lauf | Ergebnis |
|---|---|
| `bash tools/repo/gradle.sh test`, unverändert | grün (Exit 0, 42 von 44 Einheiten aus Stempel übernommen) |
| `make stempel-check` | grün |
| `make solid-check` | 0 Befunde, ohne Ausnahme und ohne Schwellenänderung (`git diff` auf `tools/repo/solid` und `.a-check.yml` ist leer) |
| `make docs-check-host` | 0 Befunde |
| M-A: Positionsprüfung aus `SRC-CT-01` entfernt (beide Stellen) | rot, genau `POSITION_FROM_ZERO`, `POSITION_GAP`, `POSITION_DUPLICATE_AT_END` |
| M-B: `ALREADY_PRESENT`-Orakel aus `TGT-CT-06` entfernt | rot, genau `CREATION_TAKES_OVER`, `CREATION_REPORTS_ACCEPTED`, `RETRY_REPORTS_ACCEPTED` |
| M-D: `runIamCases` wieder in `open-iam-testing/src/main` angelegt | rot, genau `OneRunnerTest` (der Test ist rot-fähig) |
| M-E: OID-gegen-Name-Fall aus `REF-CT-03` entfernt | rot, genau `WITHIN_OID_RESOLVED` |

Alle Mutationen liefen allein und ohne Filter, danach verworfen. Nicht gelaufen: `make gates`, `make architecture-check`
(a-check braucht Docker) und die drei Durchstiche (Docker).

---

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
| V-1 | LOW | Der Plan setzt `slice-147` als Träger der offenen Frage, ob der ABI-Vergleich `blf-testing` erfasst (Zweitlesen F-5, Plan §3 „Offen“). Der Plan von `slice-147` nennt diese Frage nicht. Der Gegenstand hat dort keinen Träger. Er steht nur im Re-Evaluierungs-Trigger von [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und in dessen Konsequenzen („Offen bleibt“). | `AGENTS.md` §6, Plan §3; BEO `benannt-statt-gebaut-ohne-traeger` | Plan `slice-183` §3 · „Offen (F-5, Träger `slice-147`)“ gegen `slice-147` (kein Treffer auf `slice-183`, [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md), `blf-testing` als ABI-Gegenstand) | ja, durch Suche belegt | Träger benannt, Träger weiß es nicht |
| V-2 | LOW | Die Operator-Fragen („alle“ mit leerer oder Leerraum-Begründung auch bei eigenem Adapter; OID gegen Name falsch; `position` ab 1) stehen allein in Plan §3. Plan §6 führt nur zwei Risiken, keines davon „Lesart fällt“. Code, Pflichtfälle, Verletzungen und die Anwenderdoku binden die Lesarten, während [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) `Proposed` sind. Closure kann sie nicht als Risiko mit Ausgang auflösen, solange sie keines sind. | DoD „Jedes Risiko aus §6 trägt einen Ausgang“; Review F-6; Zweitlesen F-4, F-6 | Plan `slice-183` §6 (unverändert seit `bad23388`; `git diff 463a824f..HEAD` zeigt nur die Zeile zu `eigenen-adapter-schreiben.md`) | nein | Offene Bestätigung ohne Ausgang im Plan |
| V-3 | LOW | Die Wiederholung der Anlage nach verlorener Antwort („Sie trifft das eigene Objekt wie jedes vorhandene und endet mit `ALREADY_PRESENT`“) ist neuer Text in `SPEC-450` Nr. 6 a) ohne „Lesart der Spezifikation“. Lücke 8 war nach dem Plan eine Lücke, die Stelle trug den Satz vorher nicht. Der Plan verlangt die Kennzeichnung wörtlich („steht ‚Lesart der Spezifikation‘ im Wortlaut der Stelle“). Alle übrigen Lücken tragen sie. Das ist die dritte Belegstelle der offenen Beobachtung (dort `slice-175`, `slice-182`). | Plan `slice-183` §3 (Kopf der Entscheid-Tabelle); BEO `lesart-ohne-kennzeichnung-im-text` | `spec/specification.md` · „Das gilt auch für die Wiederholung einer Anlage, deren Antwort verloren ging“ | nein | Lesart ohne Kennzeichnung im Text |
| V-4 | LOW | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) führt in der Fitness-Zeile „Test in `blf-testing` … die Kopie `IamCases.kt` entfällt“ unter `make test`. Den Schutz gegen eine zweite Fassung trägt der neue `OneRunnerTest` in `open-iam-testing`, und die ADR-Zeile nennt ihn nicht. `HelpersVisibilityTest` prüft allein Modifikatoren. Review F-2 ist im Code behoben (M-D rot), in der ADR-Zeile nicht. Die ADR ist `Proposed`, also änderbar. | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Fitness Function; Review F-2 | `docs/plan/adr/0095-…md` · „die Kopie `IamCases.kt` entfällt“ | ja, durch Lesen und M-D | Fitness-Zeile folgt dem Träger der Prüfung nicht |
| V-5 | LOW | Der Pflichtfall `REF-CT-01` verlangt, dass `find` einen Eintrag mit anderer Groß-/Kleinschreibung der Werte von `ou` und `dc` als Fund führt. `SPEC-501` Nr. 4 c) erlaubt einem Connector, eine unbekannte Matching-Rule zeichengleich zu lesen. Die Zeile `REF-CT-01` der Spec nennt „Groß- und Kleinschreibung“ ohne Attribute. Die KDoc des Falls räumt ein, dass ein Adapter mit kleinerer Regeltabelle den Fall nicht besteht. Das ist ein Widerspruch zwischen Spec-Prosa und Fall-Zeile. Das Review führt es als INFO F-3. Ich werte es höher, weil [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Boundary eigener Adapter) fordert, dass die Fälle bei Erfüllung des Vertrags bestehen. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); BEO `pflichtfall-widerspricht-der-zusage` | `TargetReferencesContract.kt` · „OTHER_SPELLING“; `spec/specification.md` · `REF-CT-01` und Nr. 4 c) | nein, erst ein Connector mit eigener Regeltabelle zeigt es | Pflichtfall strenger als die Prosa der Spec |
| V-6 | LOW | DoD-Zeile 2 sagt „je Festlegung, die am Port sichtbar ist, ein Fall … mit einer Verletzung“. Die Mittel (`FixtureClock`, `FixtureReads`, `FixtureTenants`, `FixtureRights`, `work`, `deputyship`, `leave`) sind festgelegt. Sie haben in diesem Slice weder Fall noch Verletzung noch Double. Der Ausschluss steht allein in Plan §3, Umsetzung Nr. 4, nicht in der „Ausdrücklich NICHT“-Liste von §1. Gelesen als Zusage der DoD ist das ein Befund an der DoD, nicht am Code. | Verifier-Regel (DoD gegen „Ausdrücklich NICHT“); Plan §1 und §3 | Plan `slice-183` §2 Zeile 2 gegen §3 „4. Lücke 5, Teil Mittel … nicht in diesem Slice“ | nein | DoD-Wortlaut weiter als die Lieferung |
| V-7 | LOW | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) verlangt als Folgepflicht, dass die Anwenderdokumentation „je Port Aufbau und Mittel“ nennt. Dieser Slice ändert den Aufbau des Driving Adapters (`DrivingAdapterSubject(adapter, rejections)`, `RecordingIssuerRejections`, `AdapterCall.correlationId`). `docs/user` nennt keinen dieser Namen. Plan §3 nimmt nur „Pflichten, die die Fälle jetzt verlangen“ auf. Dass kein Aufbau je Port dokumentiert ist, war schon vorher so. Für die Folgepflicht fehlt jetzt ein Träger. | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Folgepflicht; [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) („Die Anwenderdokumentation beschreibt, wie“) | `docs/user/eigenen-adapter-schreiben.md` · Abschnitt „Den Adapter mit dem Testkit nachweisen“ (nennt Mittel allgemein) | ja, durch Suche belegt | Folgepflicht der ADR ohne Träger |
| V-8 | INFO | Der offene Plan `slice-199` führt in §3 `IamCase` unter den Hilfen, die „alle Szenarien ziehen“. `IamCase` und `runIamCases` entfallen mit diesem Slice. Folgepläne verlangen, `slice-183` Lücke 5 zu beachten, ziehen aber die Namen nicht nach. `slice-199`, `-201` und `-202` nennen die Teil-Interfaces und `MAX_FUNCTIONS_PER_INTERFACE` nicht. Der Weg dorthin steht in Spec Nr. 2 d) (1) und in Plan §3 von `slice-183`. | Plan `slice-199` §3 | `docs/plan/planning/open/slice-199-…md` · „(`Cast`, `Member`, `IamCase`, `expectCode`“ | ja, durch Suche belegt | Folgeplan trägt entfallenen Namen |
| V-9 | INFO | `HelpersVisibilityTest` hat eine KDoc-Zeile mit 121 Zeichen (Grenze 120). `src/test` liegt außerhalb der Beobachtung `kotlin-zeile-ueber-120-zeichen`, die allein `src/main` führt. Das Review führt die KDoc-Behauptung als F-7 und die Nacharbeit korrigiert sie. | `AGENTS.md` §4 (Gate-frei, Review liest) | `blf/testing/blf-testing/src/test/kotlin/…/HelpersVisibilityTest.kt` · „nichts: Eine `internal`-Klasse“ | ja, `awk`/`wc -m` | Zeile über 120 Zeichen außerhalb der Beobachtung |
| V-10 | INFO | Kein Adapter außer den Testdoubles läuft gegen die geänderten Fälle. `KeycloakTarget` ist nicht an `ProvisioningTargetContract` gebunden. Die Aussage „bestehen bei Erfüllung des Vertrags“ von [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ist hier nur an den Doubles belegt. Das ist die Grenze von `slice-152`/`wave-005-iam`, keine Lücke dieses Slice. Sie gehört in die Closure-Notiz. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität); Plan §1 | — | nein | Grenze des Belegs |

Ich konnte die Läufe von w1 nicht selbst prüfen (kein Docker), nur ihre Zusage.

Die Review-Findings stehen wie folgt:

- **F-1 (MEDIUM, Doku):** behoben. Die Nacharbeit `2943efc9` nennt in `eigenen-adapter-schreiben.md` `matches` ohne
  `failure`, `position` ab 1, `SOURCE_UNAVAILABLE`, `KEPT`/`RETRYABLE`, `ALREADY_PRESENT` und „alle“ mit leerer oder
  Leerraum-Begründung. Eine Suche nach `MATCH_AMBIGUOUS` in `docs/user` und `docs/developer` trifft nur noch die
  korrigierte Stelle und zwei Fehlercode-Tabellen.
- **F-2 (MEDIUM, Fitness):** im Code behoben (`OneRunnerTest`, M-D rot), in der ADR-Zeile nicht (V-4).
- **F-3 bis F-7 (INFO):** F-3 siehe V-5; F-4 offen als Randform (nur `" \t "` geprüft); F-5 offen (`expectCode` steht
  noch zweimal); F-6 siehe V-2; F-7 behoben (KDoc nennt ehrlich, was nur für Funktionen gilt).
- **w3 F-1 (MEDIUM, Teil-Interfaces):** Spec Nr. 2 d) (1) und Plan §3 legen sie fest. `AccessFixture` hat 10
  Funktionen, `GovernanceFixture` 5 und mit `deputyship`, `leave`, `changeManager` dann 8. `make solid-check` ist grün,
  keine Ausnahme, keine Schwelle gesenkt. Die Teile sind noch nicht gebaut; den Bau tragen die Folge-Slices.
- **w3 F-2 bis F-7:** F-3 (Berichtswert `teil`) steht in Spec Nr. 2 c). F-7 (Ort `RecordingIssuerRejections` in
  `open-iam-testing`) ist umgesetzt. F-5 siehe V-1. F-4 siehe V-2. F-6 ist im Plan §3 benannt und nach V-2 nicht in §6.

## DoD je Zeile (alle Häkchen offen bis Closure, wie der Auftrag sagt)

| DoD-Zeile | Behauptung | Beleg | Urteil |
|---|---|---|---|
| 1. Lücken 1 bis 10 stehen fest | Entscheid-Tabelle §3 | Spec-Stellen gelesen: 1 bis 4, 6 bis 9 gekennzeichnet; 8 ohne Kennzeichnung (V-3); 5 in Nr. 2 d) (1) bis (4) und `SPEC-300` Nr. 2 e); 10 in Nr. 2 e) und [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 6. Das Lastenheft schweigt zu allen und ist unberührt. | erfüllt, mit V-3 |
| 2. Fall je sichtbarer Festlegung, Verletzung, Teil-Vermerke, Sichtbarkeit | Code `1f6530fd` | M-A, M-B, M-D, M-E rot an genau den erwarteten Stellen; ein Test gegen Mengengleichheit im Katalog; `REF-CT-03` ohne Teil-Vermerk; `ISO-09` nennt allein Ereignis und Sammelereignis; `TGT-CT-04` unverändert (`teil`). | erfüllt für Fälle; Mittel-Bau ausgenommen (V-6) |
| 3. Doku und Register | `463a824f`, `2943efc9` | `bauen-und-testen.md` stimmt mit den Teil-Vermerken des Codes überein, ohne neue Zahl; die Zeile `make contract-test` in `harness/README.md` trägt die geänderten Vermerke nicht. | erfüllt |
| 4. `make gates` grün | Stempel-Commits | `gradle test`, `stempel-check`, `solid-check`, `docs-check-host` grün auf dem Stand. Volles `make gates` nicht gefahren. | nicht selbst belegt |
| 5. Review | Report liegt vor | `docs/reviews/2026-12-04-slice-183.md`, Zweitlesen liegt vor | erfüllt |
| 6 bis 9. Closure, Register, Risiken, Paarungen | — | stehen aus | offen |

## Durchstich-Beleg ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)

Der Slice ändert Kotlin-Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/` und `.harness/`, also verlangt
die Verifikation den Beleg. `eedf5d53` liegt auf `main` und enthält alle Code-Commits des Slice. Die Läufe von w1 (je
Exit 0) habe ich nicht selbst gesehen. Sie sind eine Zusage und gehören mit Commit und Dateiliste in die
Closure-Notiz (`AGENTS.md` §6).

`git diff --name-only eedf5d53..HEAD` ohne Markdown, `docs/`, `spec/` und `stempel/` nennt:

- `blf/ports/blf-api/src/main/…/Errors.kt` und `ErrorCodeTest.kt`. Das ist ein neuer Wert
  `IDENTITY_CONTEXT_MISMATCH` am Ende des Enums, eingebracht von `slice-218`. Diese Datei liegt als Einzige im Pfad
  der Referenzanwendung, die von `blf-api` abhängt. Der Wert hat keinen Verbraucher in Produktivcode, und der volle
  Übersetzungslauf ist grün. Ein ordinal-, `values`- oder `entries`-basierter Zugriff auf `ErrorCode` in Produktivcode
  findet sich nicht.
- Dateien unter `blf/testing/`, `iam/testing/` und weitere Testdateien (`slice-217`, `-218`, `-204`, `-182`,
  `-183`-Nacharbeit). Die Referenzanwendung hat keine Abhängigkeit auf `blf-testing` oder `open-iam-testing`
  (`referenzanwendung/build.gradle.kts`).

Ergebnis: Nichts liegt im Weg der Durchstiche. Die Dateiliste muss in §7 stehen, `Errors.kt` mit Verweis auf den Beleg
von `slice-218`.

## Negativbefunde

<!--
Eine Zeile pro betrachtetem Bereich. Ohne diesen Block ist "keine
Findings" nicht von "nicht geprüft" unterscheidbar (Modul 10
§Reviewer berichtet auch, was er nicht gefunden hat).
-->

| Bereich | Ergebnis |
|---|---|
| Lastenheft zuerst, Lesarten (OID-Paar, `position` ab 1, `SOURCE_UNAVAILABLE`, `KEPT`/`RETRYABLE`, leere „alle“-Begründung auch bei eigenem Adapter) | geprüft, ohne Befund: jede ist gekennzeichnet, ausgenommen Lücke 8 (V-3); das Lastenheft schweigt dazu. Die „alle“-Lesart steht in `SPEC-300` Nr. 2 e) mit „ein eigener Adapter weist mindestens diese beiden ab“ und im `ISO-09`-Text mit „Lesart nach SPEC-300 Nr. 2 e)“. |
| Decken-Regel in `spec/specification.md` (Zusätze, Historie-Zeile) | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein Hash. `lastenheft.md` und `architecture.md` nicht berührt. |
| Szenarien lesen nur, was die Spec sagt (`SRC-CT-01/03/04`, `TGT-CT-01/04/06`, `REF-CT-01/02/03`, `ISO-09`) | geprüft, ohne Befund außer V-5. `ISO-09` verlangt „je Aufruf einmal“, den Test auf `record == genau eine Liste` prüft. |
| Teil-Vermerke | geprüft, ohne Befund: `REF-CT-01` („Namen in anderer Schreibweise nicht geprüft“, mit der ehrlichen Annahme zu `cn`, `ou`, `dc`), `ISO-09` (Ereignis, Sammelereignis), `TGT-CT-04` (`teil` bei einem Aufruf). |
| Öffentliche API und Aufrufer | geprüft, ohne Befund: je eine `fun oracle`, `fun runCases`, `class ContractCase`, öffentlich. `git grep` nach `IamCase`, `runIamCases`, `IamCases` trifft nur Prosa (ADRs, Pläne, `OneRunnerTest`), mit der Ausnahme der Pläne in V-8. Der Bruch von `DrivingAdapterSubject` und `AdapterCall` hat den einzigen Aufrufer `MemoryContracts`, die Referenzanwendung hängt nicht daran, und [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) nimmt ihn vor 1.0 an. |
| Entsperrung `slice-199`, `-201`, `-202`, `-197` Lücke 1 | geprüft: Die Startbedingungen („Die Spezifikation auf `main` legt die Form fest“) sind erfüllt, Plan §3 „Form der Mittel“ und „Was danach baubar ist“ nennen je Slice die Mittel; Lücke 1 von `slice-197` ist als beantwortet geführt. Restpunkte V-8 und der Hinweis, dass die drei Pläne die Teil-Interfaces nicht nennen. |
| `AGENTS.md` §3.2, §3.6 | geprüft, ohne Befund: kein `@Suppress`, keine `ausnahmen.txt`-Zeile, keine Schwelle gesenkt. |
| `AGENTS.md` §3.3 | geprüft, ohne Befund: `IamCases.kt` entfällt, `IamCaseHelpers.kt` ist neuer, kleinerer Inhalt (19 gegen 85 Zeilen, keine Rename-Erkennung). |
| `AGENTS.md` §3.7 | geprüft, ohne Befund: keine Slice-, ADR- oder Wellen-Kennung in den geänderten Kotlin-Zeilen, kein Konjunktiv über Verworfenes; der KDoc von `HelpersVisibilityTest` beschreibt jetzt ehrlich die Grenze. |
| `AGENTS.md` §3.8 | geprüft, ohne Befund: `make stempel-check` grün, mein eigener Lauf hat keine Stempel verändert (Arbeitsbaum nach Läufen sauber). |
| `AGENTS.md` §4 | geprüft, ohne Befund: Die Zeile von `make contract-test` führt keine geänderte Zahl und keinen geänderten Vermerk; die Doku-Zeile nennt keine Zahl aus dem Bestand. |
| [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) gegen MADR | geprüft, ohne Befund außer V-4: `Proposed`, `Schärft:` aufwärts, Index-Zeile vorhanden, Re-Evaluierungs-Trigger vorhanden, keine `Accepted`-ADR überschrieben. |
| Teil-Interfaces und `SPEC-181` | geprüft, ohne Befund: Schwelle und Ausnahmen unverändert, `solid-check` 0 Befunde. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 7 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Träger benannt, Träger weiß es nicht · Offene Bestätigung ohne Ausgang im Plan ·
Lesart ohne Kennzeichnung im Text · Fitness-Zeile folgt dem Träger der Prüfung nicht · Pflichtfall strenger als die
Prosa der Spec · DoD-Wortlaut weiter als die Lieferung · Folgepflicht der ADR ohne Träger · Folgeplan trägt entfallenen
Namen · Zeile über 120 Zeichen außerhalb der Beobachtung · Grenze des Belegs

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

**Merge-blockierend:** nein. Es gibt keinen HIGH oder MEDIUM. Der Code ist gegen die Spec konform. Vier eigene
Mutationen und die Mutationen aus dem Review färben genau die vorgesehenen Fälle. Die zwei MEDIUM aus dem Review und
das MEDIUM aus dem Zweitlesen sind behoben oder (Teil-Interfaces) durch Spec und Plan festgelegt.

**Closure-Vorbehalte, bevor `slice-183` nach `done/` geht:**

1. **V-2 und V-3:** Die Operator-Fragen brauchen einen Ausgang (bestätigt oder weiter offen mit Träger). Der Satz zu
   Lücke 8 in `SPEC-450` Nr. 6 a) bekommt „Lesart der Spezifikation“. Das ist eine Spec-Änderung des Architect.
2. **V-1 und V-7:** Träger für die ABI-Frage und für die Folgepflicht der Anwenderdoku in §7 `Folge-Slices:`
   eintragen.
3. **V-6:** §7 nennt ausdrücklich, dass der Bau der Mittel von Zugriff, Rollen und Governance nicht Lieferung dieses
   Slice ist (`slice-199`, `-201`, `-202`).
4. **Durchstich-Beleg:** In §7 die Läufe von w1 auf `eedf5d53` mit Dateiliste bis zum verifizierten Stand eintragen;
   `Errors.kt` mit Verweis auf den Beleg von `slice-218`. `make gates` auf dem Closure-Stand ist dazu nachzuweisen. Ich
   habe es nicht gefahren.
5. **V-10:** Die Grenze „nur gegen Doubles belegt“ gehört in die Closure-Notiz.

**Übergabe:**

- **Planner:** V-1, V-2, V-6, V-7, V-8.
- **Architect:** V-3, V-4, V-5.
- **Operator:** die offenen Lesarten und die Annahme von
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) und
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).
- **Implementer:** V-9.

Die **Finding-Klassen** gehen in die Slice-Closure §7. `lesart-ohne-kennzeichnung-im-text` erreicht damit drei
Belegstellen. Dieser Report ersetzt weder Review noch Validierung. Er ist ein Lauf-Beleg.
