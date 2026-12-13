# Verifikation: slice-361 — 2026-12-13

**Gegenstand:** slice-361, Zweig `slice-361`, Stand `b5bc279fa` auf der Basis `5d097ef9e`. Der Stand enthält die
Nacharbeit zum Review (F-1 bis F-5) in `8b5e565c6`, `d689e8f50` und `3a3dbc991`. `main` ist nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 (samt „Ausdrücklich NICHT“ und den Übernahmen aus slice-360 und slice-363), §3
(Entscheidung des Architects je Punkt, Matrix O1 bis K3, Mutationsproben, „Fall → Ziel“, „Benannt statt gebaut“), §4
bis §6 des Plans; [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md);
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b); `SPEC-384` Nr. 1, 2 b), 2 f), 3, 5,
`SPEC-385` Nr. 7 a), `SPEC-387` Nr. 9 b) (1), `SPEC-542` Anm. 10 Nr. 6 und Nr. 7; slice-411 und slice-362 als
Träger der Übergaben; das Review von slice-361.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe in Wegwerf-Arbeitsbäumen von `b5bc279fa` neben dem Repo (danach entfernt), mit
`systemd-run --user --scope -p MemoryMax=…` und `timeout`, höchstens zwei schwere zur selben Zeit.

- **`make test`** (8G): Exit 0. 46 von 48 stempelbaren Einheiten übernommen, darunter `test-blf-policy-*` und
  `test-blf-testing-*`; Stichprobe `test-blf-archive-postgresql-jdk21` und `test-blf-persistence-postgresql-jdk21`,
  beide `PASS`. Der Arbeitsbaum blieb danach unverändert, die eingecheckten Stempel passen also zum Stand.
- **`:blf-policy:test` und `:blf-testing:test` mit `--rerun`** (6G), weil `make test` beide übernahm: Exit 0.
  `blf-policy` 320 Fälle, `blf-testing` 4473, ohne Fehler und ohne Auslassung; `ModelPackageReadTest` 33,
  `ModelDecisionTest` 32, `ModellKatalogTest` 8.
- **`make stempel-check`** (8G, ohne Docker): Exit 0 mit „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit wird mit fehlendem oder ungültigem Stempel genannt
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Die drei Stempel `integration-*`, die
  der Slice ändert, sind damit gültig.
- **`make coverage-check`**: Exit 0, 22 Module, keines unter der Untergrenze. `blf-policy` 97,0 % Zeilen (1462/1507).
- **`make umzugsbilanz`**: Exit 0, Basis `5d097ef9e`, bilanzpflichtig 1, Befunde 0, Hinweis „Ziel haelt alles“ für den
  umbenannten Fall.
- **Mutationen** (6G), je ein Lauf des Test-Tasks des Moduls. Ausgewählt habe ich drei Glieder, die weder §3 noch das
  Review mutiert:

  | Mutation | Änderung | Läufe | Ergebnis |
  |---|---|---|---|
  | V1 | `restrictedTarget`: ohne `typeId` beginnt `target.path` auch an `document` (`candidates?.plus("document")`) | `:blf-policy:test`, `:blf-testing:test` | **grün** — V-1 |
  | V2 | `ModelRelations.targets`: zählt auch Relationsarten, deren Ziel der Typ der Ressource ist | `:blf-policy:test` | grün; im Bestand der Fälle bis auf `identity` gleichwertig — V-3 |
  | V3 | `validateModel`: `listOf` statt `listOfNotNull`, die Meldung nennt `null` statt keiner `ruleId` | `:blf-catalog:test`, `:blf-testing:test` | grün; mit dem Satz vereinbar — V-3 |

  Zu V1 habe ich die Unterscheidbarkeit belegt: Ein Probefall (Regel `relation.create` an `document`, `target` ohne
  `typeId` mit `path` `[document_unit FORWARD, identity_unit REVERSE]`, erwartet Verstoß an
  `….target.path[0].relation`) ist unter V1 rot und auf dem unveränderten Code grün.
- **`make docs-check-host`** auf dem Stand mit diesem Bericht: Exit 0.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `.harness/state/gates-passed.head` im Arbeitsbaum des Zweigs nennt `b5bc279fa`, den verifizierten Stand.
- Die Mutationstabelle in §3 (28 Proben auf `80de9c131`, die drei Proben in `RulePackageCatalog` erneut auf
  `d689e8f50`) und M1 bis M3 sowie P1 des Reviews.

Nicht gefahren habe ich `make gates`, `make integration-test` und die E2E-Targets. Der Diff ändert keinen Auslöser
nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter `referenzanwendung/`, keines der dort genannten Skripte, nichts am
Rahmen.

## DoD

- **Entscheidung des Architects:** erfüllt.
  - Jeder Punkt aus §1 hat eine Zeile in der Entscheidungstabelle und einen Satz: `SPEC-384` Nr. 1 (Form von
    `ruleId` und `process.definitionId`, `actions`, `protectedAttributes`, `onDenied`), Nr. 2 b) (leerer `path`),
    Nr. 2 f) (Zieltypen, leerer `path` im `target`, `target.*`), Nr. 3 (Aufzählung der neuen Verstöße), Nr. 5 (Code
    bei mehreren Inhaltsfehlern), `SPEC-385` Nr. 7 a) und `SPEC-387` Nr. 9 b) (1) (Feldpfade der Doppel, `attr` mit
    Quelle `target`). Kein Punkt wird frei. Eine ADR entfällt mit Begründung im Plan.
  - Die neue Zeile der Historie nennt weder ADR noch Slice, Welle oder Commit, allein `SPEC-*`-Stellen und den Link
    auf [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b).
  - **`onDenied` präzisiert [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b), es erweitert
    nicht.** b) verlangt, dass das Modell je geschütztem Attribut zwischen Ausblenden und Verweigern entscheidet. Nach
    `SPEC-384` Nr. 1 kann jedes Attribut eines Typs einen Eintrag tragen, und ein Eintrag macht es nach `SPEC-385`
    Nr. 7 geschützt; das Modell kann also für jedes geschützte Attribut entscheiden. Der Ersatz `HIDE` greift nur, wo
    das Modell nicht entscheidet, gibt den Wert nicht preis und entspricht der bisherigen Lesung „ohne Angabe `HIDE`“.
    Eine Pflicht, jedes mit `explicit` geschützte Attribut aufzuführen, wäre nicht erfüllbar: Ob das Framework mit
    `explicit` fragt, steht nicht im Modell. `ModelEvaluation.result` folgt dem Satz (Eintrag, sonst `HIDE`, beim
    Schreiben `DENY`).
- **Leser und Fälle:** erfüllt bis auf V-1.
  - Jede Zelle der Matrix hat ihren Fall mit genauer Erwartung (`rejected` auf die ganze Liste, `emptyList()` für die
    Annahme, Code und Meldung bei K1 bis K3). Den Leser habe ich je Satz gegen den Code gelesen, Tabelle unten.
  - Die Proben P12, P21, P50, P64, P65, P115, R02 und R17 aus slice-343 sind nach §3 rot; R02 an `document` allein
    hält W1 mit `identity` auseinander. Unbelegt ist ein Glied des Satzes zum nicht eindeutigen Zieltyp (V-1).
- **`make gates`, E2E:** erfüllt. `gates-passed.head` nennt `b5bc279fa`; `make test`, `make stempel-check`,
  `make coverage-check` und `make umzugsbilanz` habe ich selbst gefahren. Kein Auslöser, also keine E2E an der
  Closure.
- **Review:** liegt vor. F-1 bis F-5 sind nachgearbeitet: K3 nennt allein geordnete Berichte; `SPEC-384` Nr. 5 sagt
  „soweit der Eintrag sie hat“; die Nutzerdoku begrenzt „mindestens einen Schritt“ auf `path` der Regel; in den
  Testquellen kommt „`onDenied` des Modells“ nicht mehr vor; `SPEC-384` Nr. 1 nennt die Stütze der Lesart.
- **Doku:** erfüllt. `docs/user/autorisierung-einrichten.md` folgt den neuen Sätzen.
- **Closure-Notiz, Register, Ausgang des Risikos, Paarungen:** stehen aus und gehören zur Closure. Für das Risiko in §6
  trägt der Stand den Ausgang „entfallen“: Kein Punkt wurde frei, der Leser nimmt keine Form an, die er abwies.
- **DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und die Grenzen der Vorgänger:** ohne Befund. Keine Zeile
  verlangt Prüffälle (slice-362), eine Form des Berichts (slice-360), Erweiterungen von Aktionen oder Ausdrücken
  (slice-364, slice-365), eine Änderung des Lastenhefts oder Lese-Regeln aus `SPEC-387` Nr. 9 b) (4) (slice-411).

## Entscheidungs-Konformität

- **[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md):** Der Port bleibt unverändert; `PolicyModelCompiler`
  und `ModelContentError` sind nicht berührt. Der Vertreter in `ModellWelt` delegiert an die echte Policy und
  ersetzt allein `contentErrors` (Review F-6).
- **[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:** `blf-policy` hat
  97,0 %; das größte Vielfache von 5 darunter ist 95, die geltende Untergrenze in
  `tools/repo/coverage/untergrenzen.txt`.
  Sie bleibt, ein Hinweis entsteht nicht. `blf-testing` führt die Ausnahme `testkit`.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4:** Stempel der Integrationseinheiten gültig
  (a)); kein Auslöser (b)).
- **[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md):** Der umbenannte Fall „Verbot neben benannter Erlaubnis
  ergibt onDenied des Modells“ steht in „Fall → Ziel“ mit Ziel „… des Eintrags“ und „Ziel hält alles“. Der Diff ändert
  an ihm allein Name und KDoc; `make umzugsbilanz` ist grün.
- **Hard Rules:** kein `@Suppress`, keine Wanduhr, kein Move. Jede Betreffzeile nennt `slice-361`, keine
  Commit-Nachricht nennt `SPEC-` oder `ARC-`.

## Plan gegen Code

Jede Zeile der Tabelle in §3 hat ihre Änderung im Diff, keine Datei außerhalb. Die Stichprobe je neuem Satz:

| Satz | Codestelle | Ergebnis |
|---|---|---|
| Nr. 1 `ruleId`, `definitionId` | `RULE_ID`, `POLICY_DEFINITION_ID` = `[a-z][a-z0-9_]{0,63}` | folgt |
| Nr. 1 `actions` nicht leer, ohne Doppel; (1) `actions[<Index>]` | `actions()`: leer an `actions`, Doppel am späteren Eintrag; eine unzulässige Aktion zählt nicht zum Vergleich ((4)) | folgt |
| Nr. 1 Paar höchstens einmal; (1) späterer Eintrag | `read`: Schlüssel nur mit Wert beider Felder, Verstoß an `entry.path` | folgt |
| Nr. 1 „jedes Attribut eines Typs“ kann Eintrag tragen | `protected` → `property`: jedes Attribut des Typs | folgt; V-2 |
| Nr. 2 b) mindestens ein Schritt | `ModelRelations.path`: „leerer Beziehungsweg“ an `path` | folgt |
| Nr. 2 f) leerer `path` im `target` wie fehlend | `restrictedTarget`/`checkEmpty` | folgt |
| Nr. 2 f) Zieltypen aus `relationTypes` bzw. allen Relationsarten des Typs | `targets`: Quelle = Typ der Ressource, gefiltert nach `relationTypes` | folgt; V-3 |
| Nr. 2 f) `typeId` ist einer davon; Verstoß an `target.typeId` | `restrictedTarget`: `malformed(id.path)` innerhalb `checked` | folgt |
| Nr. 2 f) ohne `typeId` beginnt `path` an einem davon | `relations.path(steps, candidates)` mit `candidates = possible` | folgt, **ohne Fall** — V-1 |
| Nr. 2 f) `target.*` verlangt genau einen | `Sources(…, candidates?.singleOrNull())`, Verstoß am `attr` | folgt |
| Nr. 5 Code des ersten Eintrags, Meldung soweit vorhanden | `validateModel`: `firstOrNull`, `listOfNotNull(ruleId, fieldPath)` | folgt |
| `SPEC-385` Nr. 7 a) | `ModelEvaluation.result`: `denied ?: HIDE` beim Lesen | folgt |
| Nutzerdoku, neue Absätze | wie die Sätze darüber | folgt |

Keiner der neuen Sätze sagt mehr zu, als der Code tut. Die Klasse „quantifiziert weiter als sein Träger“ hat in diesem
Stand keinen Treffer mehr.

**Übergaben:**

- An slice-411: die Lese-Regeln nach (4) für die neuen Verstöße (§1 „Ausdrücklich NICHT“). slice-411 liegt in `open/`;
  seine DoD verlangt je Lese-Regel aus (4) einen Fall in beiden Richtungen und nennt in V-3 die Passung von
  `target.typeId`. Die neuen Verstöße stehen dort nicht einzeln, sie fallen unter diese Klasse. slice-411 nennt
  umgekehrt slice-361 als Träger des Codes bei mehreren Verstößen, und `SPEC-384` Nr. 5 trägt ihn jetzt.
- An slice-362: doppelte `caseId` (P14). slice-362 liegt in `open/` und nennt P14, die doppelte `caseId` und den
  Feldpfad `testCases[<Index>].caseId`.

## Befunde

### V-1 — LOW: Ein Glied des Satzes zum nicht eindeutigen Zieltyp hat keinen Fall

**Klasse:** „tragende Stelle ohne Fall“ (`BEO-ALL/tragende-stelle-ohne-fall`). Die Entscheidungstabelle in §3 nennt
beim Punkt „nicht eindeutiger Zieltyp“ den Satz „ohne `typeId` beginnt `path` an einem der Zieltypen, und `target.*`
verlangt genau einen“, und `SPEC-384` Nr. 2 f) schreibt ihn so. Belegt ist allein die zweite Hälfte (U1 bis U3,
R17, `firstOrNull`). Mutation V1 erweitert den Anfang des Wegs ohne `typeId` um einen fremden Typ. Sie bleibt in
`blf-policy` und `blf-testing` grün, obwohl ein Modell sie unterscheidet (Probefall oben). Die DoD verlangt je Punkt
einen Fall und jedes Glied einzeln mutiert. Der Code ist richtig, unbelegt ist das Glied.

Die übrigen Glieder der Entscheidungstabelle haben eine rote Probe in §3, im Review oder oben. Weitere Treffer
der Klasse habe ich nicht gefunden.

**Verlangt vor der Closure:** ein Fall in `ModelPackageReadTest`, der einen `target.path` ohne `typeId` an einem Typ
beginnen lässt, der kein Zieltyp der Regel ist, mit Verstoß an `….target.path[0].relation`. Dazu V1 als Zeile der
Mutationsprobe in §3, rot. Eine Nachverifikation braucht das nicht: Die Mutation in §3 mit Exit 1 belegt es.

### V-2 — INFO: „eines Typs des Modells“ lässt den Bereich offen

`SPEC-384` Nr. 1 sagt: „Einen Eintrag kann jedes Attribut eines Typs des Modells tragen“. Der Leser nimmt jedes
Attribut jedes registrierten Typs an (`type` → `snapshot`), auch eines Typs, den keine Regel nennt. „Typ des
Modells“ ist sonst nicht bestimmt, und eine engere Lesung, nach der ein Typ in einer Regel vorkommen muss, verbietet
der Satz nicht. Er verspricht nichts, was der Code nicht hält, und die Lesart weicht nur nach der strengeren Seite ab.
Eine Änderung braucht es nicht; wer die Stelle das nächste Mal anfasst, kann „eines registrierten Typs“ schreiben.

### V-3 — INFO: Zwei Mutationen bleiben grün, ohne Lücke an der Zusage

- V2 nimmt Relationsarten hinzu, deren Ziel der Typ der Ressource ist. In der Testwelt ändert das allein die
  Zieltypen von `identity` (um `identity`); `document` und `org_unit` bleiben gleich. „Relationsarten des Typs der
  Ressource“ meint die Relationsarten, die der Typ führt, und `relation.*` fragt an der Quelle der Relation
  (`SPEC-383` Nr. 3). Der Satz ist damit eindeutig. Ein Fall an `identity` würde V2 töten, verlangt ist er nicht.
- V3 schreibt `null` an die Stelle einer fehlenden `ruleId`. Der Satz „mit dessen `ruleId` und Feldpfad in der
  Meldung, soweit der Eintrag sie hat“ schließt zusätzlichen Text nicht aus. Die Mutation ist mit ihm vereinbar.

### V-4 — INFO: §3 nennt für `stempel/` allein `make gates`

Die Zeile `stempel/` in der Tabelle von §3 sagt „Stempel, die `make gates` schreibt“. Der Diff ändert auch drei
Stempel `integration-*`, die nach `AGENTS.md` §3.8 allein `make integration-test` schreibt. Gültig sind sie
(`make stempel-check`). Die Closure-Notiz nennt den Lauf, der sie schrieb.

## Verdikt

**Die DoD ist bis auf V-1 und die Pflichten der Closure erfüllt. Kein Befund blockiert den Merge.**

- Jeder Punkt aus §1 ist durch einen Satz entschieden, und der Leser folgt ihm. Die Präzisierung zu `onDenied` bleibt
  innerhalb von [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b). Die Historie nennt weder
  ADR noch Slice. Die Untergrenze von `blf-policy` bleibt nach
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 bei 95. Die
  Umzugsbilanz ist grün, und die Übergaben haben in slice-411 und slice-362 ihren Träger.
- Eigene Läufe: `make test`, die beiden Test-Tasks des Slice, `make stempel-check`, `make coverage-check`,
  `make umzugsbilanz`, `make docs-check-host`, alle grün. Mutation V1 deckt V-1 auf; V2 und V3 bleiben ohne Lücke an
  der Zusage grün.

Offen für die Closure sind:

- V-1: der Fall zum Anfang von `target.path` ohne `typeId` und V1 als rote Probe in §3;
- V-4: den Lauf der Integrationsstempel in der Closure-Notiz nennen;
- die Pflichten der Closure aus der DoD: Notiz mit Lerneintrag (Klasse aus V-1), Register, Ausgang des Risikos aus §6
  („entfallen“), Paarungen an der Wellen-Closure.
