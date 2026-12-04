# Review-Report: slice-197 — Verifikation (Modul 11) — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 2, LOW 4, INFO 2.

**Rolle und Kontext:** Verifier, gleiche Maschine (w1), anderer Kontext. Bau, Review und Verifikation laufen als
Subagenten von w1. Das Zweitlesen der Spezifikation kam von der anderen Maschine w3. Kein Self-Review.

**Review-Art:** Verifikation nach Modul 11. Geprüft wurde gegen DoD, Lastenheft, Spezifikation, Plan und die Listen
„Benannt statt gebaut“ und „Ausdrücklich NICHT“, nicht der Diff gegen den Plan.

**Gegenstand:** `slice-197`, Stand `origin/main` = `72eec29b`.

- Spezifikation: `ec88d624` (im Auftrag als `e3973cf2` genannt, das ist der Plan-Commit) und `dd88705a`.
- Plan: `e3973cf2` und `99f73dd7`.
- Code: `1f78bd55`, `bdd25a76` und die Nacharbeit `0fda50ab`, `6a7057cc`, `72eec29b`.
- Träger: `slice-202` in `open/`.

**Nachtrag zum Stand:** Die Befunde V-1 und V-6 sind in `1ddb40b3` behoben (Implementer). Diese Nacharbeit hat der
Verifier nicht nachverifiziert; der Vorbehalt steht in §7 des Slice. Der Bericht beschreibt den Stand `72eec29b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 (Maßstab der Klassen, nicht als Rolle benutzt) ·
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

- Plan `slice-197` §1 bis §8 und `slice-202` §1 bis §4.
- `slice-183` (Lücke 5), `wave-002-ports`, Roadmap.
- [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) a) bis g) samt Kriterien,
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) und
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) c). Die Anforderung ist erst durch das
  Nachlesen dazugekommen.
- `SPEC-126`, `SPEC-288`, `SPEC-299`, `SPEC-308`, `SPEC-309`, `SPEC-313`, `SPEC-314`, `SPEC-315`, `SPEC-423`,
  `SPEC-424`.
- Review `2026-12-04-slice-197` (F-1 bis F-12) und Zweitlesen `2026-12-04-slice-197-spec-zweitlesen` (F-1 bis F-7).
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- `AGENTS.md` (Hard Rules) §3.2, §3.3, §3.4, §3.6, §3.7, §3.8, §4, §6.

**Eigener Lauf:**

- Ich arbeitete im Wegwerf-Worktree `../open-iam-ver197`, detached auf `origin/main`.
- Dort lief `bash tools/repo/gradle.sh contract`, je Lauf allein, ohne Docker und ohne `make gates`.
- Der Worktree ist entfernt, es wurde nichts committet.

| Lauf | Änderung am Double (`src/test/…/memory/`) | Ergebnis |
|---|---|---|
| Ausgang | keine | BUILD SUCCESSFUL, 671 Tests, 6 min. `ContractGateTest` und die Mengengleichheit der `ViolationTests` gelten. |
| M1 | `ChangeEngine.missing`: `approve` macht den Vorschlag lesbar | rot: `ROL-SC-07`, `OFR-SC-07` („decide eines unbekannten Vorschlags ohne Lesen … OBJECT_NOT_FOUND, erwartet ACCESS_DENIED“) |
| M2 | `MemoryRoleAssignments.listed`: beendete Zuweisungen stehen in der Liste | rot: `ASG-SC-03`, `ASG-SC-07` |
| M3 | `MemoryAccessOffers`: abweichende `relationTypeId` bei `UPDATE` nur abgewiesen, wenn zugleich doppelt | rot: `OFR-SC-10`, Fall „andere Beziehungsart“ |
| M4 | `MemoryAccessGrants.revoke`: Versionskonflikt nur bei `found.version < expectedVersion` | **grün, die Mutation überlebt** (V-6) |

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
| V-1 | MEDIUM | `SPEC-314` Nr. 8 e) legt `limit` fest: `SCHEMA_VALIDATION_FAILED` kommt nach der Berechtigung und vor Existenz und Auswertung. Das Double prüft `limit` zuletzt: bei `assignments` steht `checkKnown` davor, und eine unbekannte Identität mit `limit` 0 ergibt `OBJECT_NOT_FOUND`. Kein Szenario probiert die Reihenfolge, weder `limit` ohne Berechtigung noch `limit` bei unbekannter Identität. Die Teil-Vermerke von `ASG-SC-07`, `ROL-SC-08` und `OFR-SC-08` nennen sie nicht. | DoD Punkt 2 (je Festlegung ein Fall oder Vermerk); `SPEC-314` Nr. 8 e), `SPEC-288` | `MemoryRoleAssignments.kt` · „checkKnown(context, identityId)“ vor „limits.pageSize(limit, rest.size)“; `ChangeScenarios.kt` · „checksTheLimit“ probiert nur einen Leser mit bekannter Identität | ja: Lesen, und der grüne Ausgangslauf trotz abweichender Reihenfolge | Neue Festlegung ohne Fall und ohne Vermerk, Double hält sie nicht |
| V-2 | MEDIUM | Der Träger der Entscheidung zu Lücke 1 ist nicht verankert. Plan §3 und `slice-202` §4 sagen, Lücke 1 werde „gemeinsam mit Lücke 5 von `slice-183`“ entschieden. `slice-183` nennt weder Lücke 1 noch `slice-197` noch `slice-202`; `grep` auf `slice-183` liefert nichts. Seine Lücke 5 betrifft Principal, Mandant, Aussteller und `IssuerRejectionPort` für `ISO-09`. Mittel, den Zustand zu lesen, eine verstellbare Uhr und `IamBackgroundWorkPort` im Aufbau der vier Ports nennt sie nicht. `slice-202` baut die Reste, entscheidet aber ausdrücklich nicht. Die Zusage der DoD („Lücke 1 offen“) ist ehrlich. Wer die Form festlegt, steht in keinem Artefakt. | `BEO-ALL/spec-luecke-ohne-traeger` (Plan §8 nennt sie); Zweitlesen F-1 | `slice-183-*.md` §3 Punkt 5 und §1 · kein Verweis; `slice-202-*.md` §1 · „dieser Slice entscheidet ihn nicht“ und §4 · „gemeinsam mit Lücke 1 von `slice-197`“ | ja: `grep -n 'slice-197\|slice-202\|Lücke 1' open/slice-183-*.md` ohne Treffer | Benannter Rest, dessen Entscheid keinen Träger trägt |
| V-3 | LOW | `SPEC-308` Nr. 2 f) legt fest: Wer allein `role.change.approve` hat, erhält für eine unbekannte `changeId` `ACCESS_DENIED`. Für eine bekannte `changeId` entscheidet derselbe Principal ohne `role.read` ganz normal, und `ROL-SC-02` fährt genau das. Damit unterscheidet er Vorhandensein von Fehlen. `SPEC-126` Absatz „Existenzaussagen“ sagt: Ein Objekt, das der Principal nicht lesen darf, wird nie mit einem anderen Code als `ACCESS_DENIED` beantwortet. Der Satz „wer `role.read` hat, liest den Vorschlag ohnehin“ deckt nur den Lesenden. Die Festlegung ist als Lesart gekennzeichnet, das Spannungsverhältnis zu `SPEC-126` steht nicht dabei. | `SPEC-126`, `SPEC-308` Nr. 2 f), [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f) | `spec/specification.md` · „Wer allein freigeben darf, erhält für eine unbekannte `changeId` `ACCESS_DENIED`“; `ChangeScenarios.kt` · „val applied = ops.decide(approving(), created.changeId“ | ja: Lesen, Szenario `ROL-SC-02` gegen `ROL-SC-07` | Lesart gegen den Wortlaut einer Querstelle |
| V-4 | LOW | DoD Punkt 3 sagt weiter: jeder andere Eintrag stehe „im Teil-Vermerk mit seinem Träger“. Die gebauten Teil-Vermerke nennen keinen Träger. `AGENTS.md` §3.7 verbietet Slice-Nummern im Code. Der Träger steht nur in der Tabelle von Plan §3. Review F-2 hat die Zeile nur für Lücke 1 geändert. Wörtlich abgehakt wäre die Zeile falsch, umgedeutet verliert sie ihren Wortlaut. | Reviewer-Skill (DoD-Zeile gegen Plan); `AGENTS.md` §3.7 | `slice-197-*.md` §2 · „mit seinem Träger (`wave-005-iam`; für die Reste von Lücke 1 der Slice, den §3 nennt)“; `AccessCast.kt` · „CODE_NOT_LISTED“ nennt keinen Träger | ja: Lesen DoD gegen Code | DoD-Zeile sagt zu, was der Code verbietet |
| V-5 | LOW | `AGENTS.md` §6: Ein Beleg vor einem Rebase nennt den Vorgänger auf dem Hauptzweig und die Dateien bis zum belegten Stand. Die Durchstiche (`make durchstich`, `-keycloak`, `-ganzer-weg`) sind im Repo nicht belegt. §7 steht auf „offen“, und kein Report nennt sie. Der Beleg liegt allein als Logdateien im Scratchpad des Implementers, ohne Commit und ohne Exit-Zeile, nur `BUILD SUCCESSFUL`. **Ich habe sie nicht gefahren**, weil kein Docker erlaubt war. Die Logs sind vom 17:19 bis 17:20 Uhr, also nach `7953a9ff` (17:18) und vor beiden Rebases. `7953a9ff` liegt nicht auf dem Hauptzweig. `git diff --stat 7953a9ff 72eec29b` zeigt sechs Dateien: den Entwurf von [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md), `docs/plan/adr/README.md`, die Roadmap, `slice-203`, `wave-002-ports.md` und `spec/specification.md`. Das sind keine Code-Dateien und keine Stempel, das Trigger-Kriterium ist für diese Dateien nicht erfüllt. Der Beleg trägt damit auf dem Code-Stand von `72eec29b`, ist aber ein Bericht, kein Artefakt. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 (Beleg mit Commit) | `slice-197-*.md` §7 · „Risiken aus §6: offen bis zur Closure“; Scratchpad-Logs `durchstich*.log` | nein, ohne Docker: `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf dem Stand sind der Beleg | Behauptung ohne Bestätigung im Repo |
| V-6 | LOW | Mutation M4 überlebt: `AccessGrantPort.revoke` mit einem `expectedVersion`, der kleiner ist als die `version`, wird nicht probiert. `GRT-SC-04` probiert allein `version + 1`. Die Festlegung „`version` ist `expectedVersion` von `revoke`“ (`SPEC-424` Nr. 1 f)) trägt damit einen einseitigen Fall. Der akzeptierte Negativ-Eintrag im Plan deckt „kein Fall wäre mehr als diese Probe“, nicht die Gegenrichtung. | Maintainability (tragende Stelle ohne Fall); `SPEC-424` Nr. 1 f) | `AccessGrantContract.kt` · „expectRejected("revoke mit falscher Version") { run.revoke(grant, version = version + 1) }“ | ja: M4 | Tragende Stelle ohne Fall |
| V-7 | INFO | `### SPEC-367` steht weiter doppelt. Der Plan führt das als „akzeptiertes Negativ“, es ist aber ein Befund ohne Träger. Er ist vorbestehend und liegt im Gebiet der Bestandsaufnahme. Er liegt als `BEO-ALL/uebergebener-befund-ohne-traeger` (`evidence/slice-175.md`) im Register, kein Slice trägt ihn. | Maintainability; Review F-12 | `spec/specification.md` · „### SPEC-367“ gefolgt von „### SPEC-367 — Quellen und Bestandsaufnahme“ | ja: `grep -oE '^### SPEC-[0-9]+' | sort | uniq -d` | Doppelte Kennung ohne Träger |
| V-8 | INFO | Zwei Lesarten sind gekennzeichnet und verengen das Lastenheft nicht, tragen aber neue Zusagen. (1) `SPEC-308` Nr. 2 c) lässt allein `requestedBy` zurückziehen. [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f) nennt nur „der Ändernde kann“. (2) `SPEC-308` Nr. 2 d) weist einen Wert ab, der nicht stehen soll. Das Lastenheft hat dafür kein Kriterium. Beides steht als Lesart und im Plan unter den akzeptierten Negativen. Wer es zusagen will, braucht ein Kriterium per Change Request. | [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f); Review F-10 | `spec/specification.md` · „zurückziehen darf allein derselbe“, „ein Wert, der nicht stehen soll, wird nicht ignoriert“ | nein | Lesart mit neuer Zusage ohne Kriterium |

### Verbleib der Review-Befunde (12) und der Zweitlesen-Befunde (7)

| Befund | Ausgang |
|---|---|
| Review F-1 (`decide`-Orakel) | behoben: `SPEC-308` Nr. 2 f), Szenario `checksTheExistenceOfAProposal`, neue Verletzungen. M1 färbt genau `ROL-SC-07` und `OFR-SC-07`. Zur Spannung mit `SPEC-126` siehe V-3. |
| F-2 (DoD und Start-Trigger) | behoben für Lücke 1 in §2 und §4. Der Rest in DoD Punkt 3 bleibt als V-4. |
| F-3 (Reste ohne Träger) | `slice-202` liegt in `open/`, `slice-197` §7 verlinkt es, `wave-002-ports` und Roadmap tragen es. Es deckt alle vier Reste. Der Entscheid dazu bleibt offen (V-2). |
| F-4 (nicht freigegebene Rolle) | Teil-Vermerk in `ASG-SC-02`. Die Fixture stellt keinen offenen Vorschlag her. Ehrlich. |
| F-5 (KDoc-Reihenfolge) | behoben. Zwei Proben (nur `role.read`, nur `object.read` bei beiden unbekannt) und Verletzung `UNKNOWN_ROLE_CHECKED_FIRST`. `SPEC-309` Nr. 3 nennt die Reihenfolge ausdrücklich („in dieser Reihenfolge“). |
| F-6 (`issuer` der Urheberschaft) | behoben. Member `elsewhere` und Verletzung `WITHDRAW_AUTHOR_IGNORES_ISSUER`. |
| F-7 (`SPEC-288`) | behoben. Die Zeile nennt die Listen der Governance-Ports und die Reihenfolge. |
| F-8 (Namensabbildung `SPEC-423` Nr. 2) | behoben: `access.offer.change.approve`, `access.offer.read`, `ACCESS_OFFER_CHANGE_PENDING`. |
| F-9 (`assignments` wie der Bericht) | behoben. `access.report.read` allein entscheidet, `SPEC-313` Nr. 1 und `SPEC-314` Nr. 2 stimmen überein. |
| F-10 (Lesart „Wert, der nicht stehen soll“) | akzeptiert, als Negativ im Plan geführt (V-8). |
| F-11 (Zahl „vier Ports“) | behoben: `harness/README.md` und Entwicklerdoku nennen die Ports statt der Zahl. |
| F-12 (`### SPEC-367`) | weiter offen, ohne Träger (V-7). |
| Zweitlesen F-1 (Lücke 1 nicht in der Spec) | Die Spec darf keinen Slice nennen. Träger `slice-202`, aber Entscheid offen (V-2). |
| Zweitlesen F-2 bis F-5 | behoben in `dd88705a`: Existenz des Vorschlags, `assignments` wie der Bericht, `limit` in `SPEC-288`, Bezugswort „die Bedingung“. |
| Zweitlesen F-6, F-7 (INFO) | als akzeptierte Negative im Plan. `ACCESS_OFFER_INVALID` steht als Teil-Vermerk in `OFR-SC-10`. |

## Negativbefunde

<!--
Eine Zeile pro betrachtetem Bereich. Ohne diesen Block ist "keine
Findings" nicht von "nicht geprüft" unterscheidbar (Modul 10
§Reviewer berichtet auch, was er nicht gefunden hat).
-->

| Bereich | Ergebnis |
|---|---|
| DoD Punkt 1 (Lücken 2 bis 4, 6 bis 12, 14 fest, Lücke 1 offen) | geprüft, ohne Befund. Jede Stelle steht in `SPEC-308`, `-309`, `-313`, `-314`, `-423`, `-424` oder `-288`. Die Lesarten sind gekennzeichnet; Lücken 8 und 11 sind laut Plan keine Lücke und stehen ohne Lesart-Etikett. |
| DoD Punkt 2 (Fall je Festlegung mit Verletzung) | geprüft, Befund V-1 und V-6. Der Katalog hat je Lücke Verletzungen: Zurückziehen, Version bei `propose` und `withdraw`, `baseVersion`, `change`, `version` von Zuweisung und Zugriff, `causes`, Existenzen, nicht beendete Liste, `limit` und Form je Art. |
| DoD Punkt 3 (Liste „In Punkt 1“) | geprüft, Befund V-4. Eigene Rolle des Freigebenden (`ROL-SC-14`, `OFR-SC-11`) und Selbstzuweisung (`ASG-SC-02`) sind gebaut. `AssignmentGate` entfällt. Alle anderen Einträge stehen mit Träger in Plan §3 und mit Teil-Vermerk. |
| „Ausdrücklich NICHT“ und „Benannt statt gebaut“ | geprüft, ohne Befund. Der Lauf ändert weder Lastenheft noch ErrorCodes. Er baut nichts von `slice-194` und `slice-195`. Die Spec-Änderung vor Start ist vom Plan so vorgesehen. |
| Lastenheft zuerst | geprüft. `spec/lastenheft.md` und `spec/architecture.md` unverändert. Keine Lesart widerspricht [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f), [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) oder [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) c). Zurückziehen allein durch `requestedBy` ist „der Ändernde“; `assignments` mit `access.report.read` ist die Berichts-Berechtigung nach c). Das Lastenheft wird nicht verengt, nur V-8 trägt neue Zusagen. |
| Szenarien lesen nur die Spec | geprüft. `decide` ohne `*.read` ergibt `ACCESS_DENIED`; `withdraw` prüft Berechtigung, Existenz, Urheberschaft (`issuer` und `principalId`), Version, Zustand; `assignments` entscheidet allein `access.report.read`. Ohne Befund über V-1 und V-3 hinaus. |
| Teil-Vermerke | geprüft, ehrlich bis auf V-1 und V-4. `harness/README.md` und Entwicklerdoku führen die Ports statt einer Zahl. Keine Slice-Nummer im Code, `CODE_NOT_LISTED` nennt keinen Träger. |
| Spec-Straten | geprüft, ohne Befund. In den hinzugefügten Zeilen von `ec88d624` und `dd88705a` steht kein ADR, kein Slice, keine Welle, kein Hash. Die Historie-Zeile ist zweizellig. Keine neue `SPEC-*`, Verweise lösen auf, `grep '^### SPEC-' | uniq -d` findet nur V-7. |
| `AGENTS.md` §3.2, §3.3, §3.4, §3.6 | geprüft, ohne Befund. Kein `@Suppress`, kein `git mv` im Code-Diff, keine Schwelle gesenkt. Eine 121-Zeichen-Kotlin-Zeile in `GovernanceFixture.kt` stammt aus `slice-194`, nicht aus diesem Slice. |
| `AGENTS.md` §3.7 | geprüft, ohne Befund über V-4 hinaus. KDocs nennen den Zustand im Indikativ; die Reihenfolge des KDoc von `refusesUnknownTargets` hat jetzt Fälle. |
| `AGENTS.md` §3.8 und `make stempel-check` | geprüft: `git diff 7953a9ff 72eec29b -- stempel/` ist leer. `make stempel-check` nicht gefahren. Der Stempel gilt als Behauptung des Laufs. |
| `AGENTS.md` §4 | geprüft, ohne Befund. Die Zeile von `make contract-test` nennt keine Zahl mehr. |
| `make docs-check-host` | nicht geprüft: Im Wegwerf-Worktree meldet `environment-check` d-check als fehlend (wie im Zweitlesen). Ich habe die Links und Anker nur von Hand gelesen. |
| `make gates` | nicht gefahren (Anweisung). Der Stempel `72eec29b` ist die Behauptung des Implementers. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Neue Festlegung ohne Fall und ohne Vermerk · Benannter Rest, dessen Entscheid
keinen Träger trägt · Lesart gegen den Wortlaut einer Querstelle · DoD-Zeile sagt zu, was der Code verbietet ·
Behauptung ohne Bestätigung im Repo · Tragende Stelle ohne Fall · Doppelte Kennung ohne Träger · Lesart mit neuer
Zusage ohne Kriterium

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

**Merge-blockierend:** Der Stand liegt bereits auf `main`. **Nicht freigegeben für die Closure**, solange V-1 und V-2
offen sind. Sie sind MEDIUM, mit Spec-Anteil.

- V-1 braucht eine von zwei Antworten: einen Fall mit Verletzung für die `limit`-Reihenfolge, oder einen Teil-Vermerk
  nebst Anpassung des Doubles an `SPEC-314` Nr. 8 e).
- V-2 braucht einen Träger. Entweder nennt `slice-183` die Lücke 1 und `slice-197`, oder ein Architect-Auftrag steht
  für die Form der Mittel der vier Ports.

V-3 ist eine Frage an den Architect (gekennzeichnete Lesart gegen `SPEC-126`). V-4 ist ein Wortlaut-Nachzug der DoD
vor dem Abhaken. V-5 ist bei der Closure nachzutragen: §7 nennt einen Hauptzweig-Commit und die Dateien bis zum
belegten Stand (6 Dateien, nur Markdown und Spec, außerhalb des Triggers), oder die drei Durchstiche laufen neu. V-6
ist ein Fall (`version - 1`). V-7 und V-8 sind Hinweise.

Die Code-Seite ist belegt: Der Ausgangslauf ist grün, und drei von vier Mutationen färben genau die erwarteten
Szenarien. Eine DoD-Verletzung im Sinn von „sagt zu, was nicht gebaut ist“ habe ich nicht gefunden. Lücke 1 steht
ehrlich offen, und alle benannten Reste haben einen Eintrag in `slice-202`. Die DoD-Häkchen bleiben bis zur Closure
offen.

**Übergabe:** V-1, V-2, V-4, V-5 und V-6 gehen an den Implementer bzw. Planner. V-2 und V-3 gehen zusätzlich an den
Architect. Die Klassen gehören in §7 der Closure. Der Report ersetzt weder das Review noch die Validierung.

**Relevante Pfade:**

- `docs/plan/planning/` · `slice-197`, `slice-202`, `slice-183`
- `spec/specification.md` (`SPEC-308`, `SPEC-309`, `SPEC-314`, `SPEC-423`, `SPEC-424`, `SPEC-288`)
- `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/memory/MemoryRoleAssignments.kt`
  (V-1)
- `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessGrantContract.kt` (V-6)

**Nachtrag nach dem Bericht (Stand der Befunde bei der Closure):**

| Befund | Stand |
|---|---|
| V-1, V-6 | vom Implementer in `1ddb40b3` behoben; vom Verifier nicht nachverifiziert (Vorbehalt in §7 des Slice) |
| V-2 | Träger verankert: Lücke 5 von `slice-183` nennt Lücke 1 von `slice-197` und `slice-202` |
| V-3, V-8 | weiter offen, Träger ist die Entscheidung des Operators über die Lesart (§6 und §7 des Slice) |
| V-4 | DoD Punkt 3 von `slice-197` ohne den Träger im Teil-Vermerk formuliert |
| V-5 | Beleg der Durchstiche in §7 des Slice, als Bericht des Implementers benannt |
| V-7 | als Punkt in `slice-200` §1 eingetragen |
