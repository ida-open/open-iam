# Verifikation: slice-362 — 2026-12-13

**Art:** Verifikation nach Modul 11, frischer Kontext, gegen DoD, Spec, Entscheidungen und den Plan gegen den Code. Das
Review ist nicht Gegenstand; seine Befunde sind gelesen, nicht wiederholt.

**Gegenstand:** slice-362, Zweig `slice-362`, Kopf `ce92a3be2`, Basis `cf21f1931`. Seit dem belegten Gate-Stand
(`5e9675b37`, Stempel in `0dc6387f1`) ändert nur der Review-Report die Dateien außerhalb von `stempel/`.

**Bezug:** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md); Spec `SPEC-384` Nr. 4 e) (1) bis (6), `SPEC-387` Nr. 9 b) (1),
Historie.

## Verdikt

**Erfüllt, keine Befunde über INFO.** Jede Liefer-Zeile der DoD hat einen Beleg, kein Quantor in e) (1) bis (6) und im
Pfadsatz von `SPEC-387` reicht über Leser oder übrige Spec hinaus, die Übergabe von `RECORD` an slice-365 trägt, und die
Feldpfade widersprechen slice-411 nicht. Offen sind allein die Closure-Pflichten, die der Planner nach der Verifikation
schreibt (unten, DoD 6 bis 9).

## Läufe

Gelaufen im Arbeitsbaum des Kopfs (Speicher je Lauf gedeckelt, kein anderer `make`-Lauf zu Beginn):

| Lauf | Ergebnis |
|---|---|
| `make test` | Exit 0; Stempel 46 von 48 übernommen, zwei per Stichprobe gefahren; Arbeitsbaum danach ohne Änderung |
| `make stempel-check` | „Selbstprobe und Stempel gueltig“ |
| `make coverage-check` | 22 Module, 0 unter der Untergrenze; `blf-policy` Zeilen 97,4 % bei Untergrenze 95 |
| `make docs-check-host` | 0 Befunde |

**Untergrenze `blf-policy` ([ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
Nr. 7):** `tools/repo/coverage/untergrenzen.txt` führt `blf-policy 95`; der Diff berührt die Datei nicht. Sie bleibt.

**`make gates`** habe ich nicht neu gefahren. Beleg ist der Gate-Nachweis `.harness/state/gates-passed.head` auf
`5e9675b37` und der Stempel-Commit `0dc6387f1`; die Läufe oben decken dieselben Gates, soweit sie freigegeben sind.

**Eigene Mutanten** (Wegwerfbaum auf dem Kopf, `:blf-policy:test` mit `ModelCaseReadTest`, `ModelViolationReportTest`,
`ModelPackageReadTest`, 6G, danach entfernt; Grundlauf grün). Alle drei sind rot:

| Mutant | Ergebnis |
|---|---|
| V1: ein Doppel nennt den ersten Eintrag statt des späteren | rot an „Ausgangslage nennt keinen Eintrag zweimal“ und „Doppel bleibt neben einer Kennung ohne Wert“ |
| V2: das Doppel der Beziehungen prüft auch Beziehungen mit Verstoß an einem Ende | rot an „Ausgangslage nennt keinen Eintrag zweimal“ und `ModelViolationReportTest` („jede Lese-Regel …“) |
| V3: das Element einer `LIST<DECIMAL>` ohne `@Decimal` | rot an „Werte halten die Grenzen ihres Attributs“ |

## DoD je Punkt

| # | Punkt | Befund | Beleg |
|---|---|---|---|
| 1 | Entscheidung des Architects legt je Punkt aus §1 Zusage oder Freiheit fest, mit Historie; ADR nur bei Architektur-Wirkung | erfüllt | `SPEC-384` Nr. 4 e) (1) bis (6) deckt jeden Punkt aus §1 (Tabelle „Punkt aus §1“ im Plan gegen den Diff gelesen); die Freiheit (Länge eines Textes) steht ausdrücklich; Historie-Zeile vom 2026-12-13 nennt weder ADR noch Slice (gegen den Diff geprüft: kein `ADR-`, `slice-`, `wave-` in den neuen Spec-Zeilen); keine ADR, und die Begründung („Form, Feldpfad, Verstoß; keine Modulgrenze“) trägt |
| 2 | Leser und Fälle folgen dem Satz; je Punkt ein Fall; Proben rot; jedes Glied einzeln mutiert | erfüllt | Fälle je Glied (1) bis (6) in `ModelCaseReadTest` mit `@spec SPEC-384 Nr. 4 e)` und Tag [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) `e)`; 38 plus 19 Proben des Implementers laut §3 (Ergebnis dort, nicht wiederholt) und meine drei Mutanten rot; `ModellKatalogTest` stimmt mit dem Leser ab (`amounts[0]`), grün in `make test` |
| 3 | `make gates` grün; E2E nur bei Auslöser | erfüllt, mit Vorbehalt | Gate-Nachweis siehe oben; Auslöser nach `SPEC-542` Anm. 10 Nr. 7: kein Pfad unter `referenzanwendung/` oder `tools/repo/` im Diff (Dateiliste gelesen), also kein E2E-Lauf nötig und keiner verlangt |
| 4 | Review mit Report | erfüllt | `docs/reviews/2026-12-13-slice-362-review.md` mit Nachschau, F-1 bis F-3 geschlossen |
| 5 | Doku-Update bei öffentlichem Vertrag | erfüllt | `docs/user/autorisierung-einrichten.md` führt die neuen Verstöße; jede Aussage dort gegen e) gelesen, auch „Länge eines Textes bleibt ungeprüft“ und `RECORD` ohne Festlegung |
| 6 | Closure-Notiz mit Lerneintrag | offen | §7 trägt noch keine Notiz; Sache der Closure, nicht der Verifikation |
| 7 | Beobachtungs-Register fortgeschrieben | offen | Closure; Treffer aus §8 (`tragende-stelle-ohne-fall`, `erwartungsmenge-aus-dem-ist-abgeleitet`) für die Closure-Notiz |
| 8 | Ausgang je Risiko aus §6 | offen | Das Risiko „Zusage zu `action` und Ressource macht Modelle ungültig“ trägt noch keinen Ausgang. Beleg für „entfallen“: §3 sagt, der Leser nimmt dieselbe Menge Modelle an; `ModellKatalogTest` und alle Modelle des Repos laufen grün in `make test` |
| 9 | Paarungen von der Wellen-Closure geprüft | offen | Wellen-Closure |

**Gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“:** Keine DoD-Zeile sagt zu, was dort steht. Keine Zeile
verlangt `records`, Aktionen außerhalb des Profils (slice-365), Wahrheitswerte oder Wertformen (slice-364), die
Regelstruktur (slice-361) oder Doppel innerhalb eines Eintrags (slice-415). Der Diff berührt `ModelCaseReader` an keiner
dieser Stellen.

## Stichprobe der Quantoren

Gelesen gegen `ModelCaseReader`, `ModelPackageReader`, `SPEC-383` (Tabelle), `SPEC-384` Nr. 2, `SPEC-253` Nr. 3,
`SPEC-254` Nr. 1 und 2 und `SPEC-387` Nr. 9 b) (1) und (4).

| Stelle | Quantor | Ergebnis |
|---|---|---|
| e) (1) | Leerraum = `Zs`, `Zl`, `Zp`, U+0009 bis U+000D, U+001C bis U+001F | hält: Kotlins `isBlank` zählt `Character.isWhitespace` oder `isSpaceChar`, die Vereinigung ist genau diese Menge; U+0085 (Kategorie `Cc`) ist keiner, U+00A0 über `Zs` |
| e) (1) | früherer Fall zeichengleich | hält; zwei leere `caseId` tragen ihren Verstoß je am eigenen, gleichen Pfad |
| e) (2) | die vier Arten einzeln, `RECORD` ausgenommen | hält: Der Leser weist `RECORD` an `kind` ab, danach hat `kind` keinen Wert und `typeId`, `objectId`, `proposed` und `proposedRelations` werden nicht gegen die Art gelesen (`SPEC-387` Nr. 9 b) (4)) |
| e) (3) | `TENANT` nur `T`; mit `attributeId` nur `O` mit `attributeId`, `pseudonym.query` außer bei `ALL_OF_TYPE`; mit `relationTypeId` nur `relation.*`; ohne beide nicht allein `T`, `R(art)`, Installation, `O` mit `attributeId`, Quellobjekt | hält: Der Satz zählt allein Verstöße auf. Die Aktionsmengen des Lesers (`TENANT_ACTIONS`, `ATTRIBUTE_ACTIONS`, `RELATION_ACTIONS`, `OBJECT_ACTIONS` ohne beide) sind Teilmengen dessen, was `SPEC-383` zulässt, der Leser weist strenger ab (Profil, slice-365). `organisation.read`, `access.report.read` (`O` und `T`) und `recalculation.resume` (`O`) sind kein Verstoß und der Satz nennt sie nicht |
| e) (4) | `@Range` an Zahl, `@Decimal` an `DECIMAL` und Element einer `LIST<DECIMAL>`, `@Size` an Liste, Text frei | hält gegen `SPEC-254` Nr. 1 und 2 und `acceptsNumericConstraints`. `@Range` am Element gibt es nicht und der Satz behauptet es nicht (die Tabellenzeile „`@Range`, `@Decimal` an Wert und Element“ im Plan ist weiter als der Satz, der Satz stimmt mit dem Code überein). Der Verstoß eines Elements unterdrückt die Prüfung der Zahl, das sagt der Satz mit Verweis auf (4) |
| e) (5) | sechs Doppel-Arten | hält; D8 bis D10 belegen die Richtung ohne Wert, V1 und V2 bestätigen sie |
| e) (6) | `undetermined` gegen `attributes` desselben Objekts oder frühere Einträge | hält: Ohne Wert von `attributes` oder `typeId` entfallen beide Glieder, das sagt `SPEC-387` (4) („`undetermined` liest `typeId` und `attributes`“) |
| `SPEC-387` (1) | fehlendes `objectId` bei `OBJECT`, fehlendes `typeId` bei vier Arten | hält gegen `kindAndType` und `objectReference`; der Pfad ist das fehlende Feld, wie der erste Punkt des Abschnitts es sagt |
| `SPEC-387` (1) | Doppel nennt den späteren Eintrag; Objekt `identity` gegen Identität nennt den Eintrag in `objects` | hält gegen `entries` (Pfad des Eintrags, bei Identität und Rolle das Feld der Kennung) und gegen die Regel „Eintrag, der selbst der doppelte Wert ist“ |

**Übergabe von `RECORD` an slice-365:** Der Satz sagt für `RECORD` ausdrücklich nichts („legen (2) und (3) nichts fest“,
Nutzerdoku ebenso). slice-365 §1 übernimmt Struktur von `RECORD` (Felder, `R(art)`-Aktion) und die Frage, ob eine
Aktion mit `O` einer bestimmten Art allein an einem Typ dieser Art passt, nennt slice-362 als Herkunft und nimmt die
Struktur der Prüffälle nur über Nr. 4 b) und `RECORD` hinaus in „Ausdrücklich NICHT“. Keine Lücke zwischen beiden
Plänen.

**Feldpfade gegen `SPEC-387` (1) und (4) und slice-411:** `resource.typeId` beim fehlenden oder fremden `typeId`,
`identityId` bzw. `roleId` des späteren Eintrags, `relations[<Index>]`, `objects[<Index>]` und `caseId` des späteren
Falls folgen den Sätzen. slice-411 widerspricht nicht: Es führt N-2 mit D7 aus slice-362 und die Gegenrichtung mit
D8 bis D10 und legt keinen Feldpfad fest.

**Zur Textlänge (I-2 des Reviews):** Plan §3 führt die Frage als entschieden: „Kein Punkt wird frei, bis auf die Länge
eines Textes, die der Leser heute nicht prüft“, mit Zeile „Länge eines Textes frei“ in der Tabelle. Die Spec sagt es
ebenso („gehört nicht dazu“), Leser und Nutzerdoku stimmen zu. Plan und Spec widersprechen sich nicht. Das Review führt
sie als „offen, nicht blockierend“, weil die Begründung allein dem Ist folgt.

## Befunde

Keine über INFO.

| ID | Stufe | Befund |
|---|---|---|
| V-1 | INFO | Plan §1 nennt für „Identität und Objekt mit gleicher Kennung“ das Feld der Kennung als Pfad, §3 entscheidet den Eintrag in `objects`. Spec, Leser und Fall stimmen mit §3 überein und mit der Regel für Doppel in `SPEC-387` (1); der Plan benennt die Abweichung von §1 nicht. Kein Eingriff nötig. |
| V-2 | INFO | Zu I-2: Der Plan führt die Textlänge als entschieden, das Review als offen für den Architect. Die Closure-Notiz hält fest, welches gilt; der Plan hat dafür keinen Ausgang in §6. Sonst wäre die Länge eines Textes ein stiller Folgepunkt. |
| V-3 | INFO | N-1 des Reviews bleibt: einzelne Arten in e) (2) (`objectId` bei `ANY_OF_TYPE`, `TENANT`; `proposed` bei `ANY_OF_TYPE`, `TENANT`) haben keinen eigenen Fall, weil der Leser allgemein `kind != OBJECT` bzw. `kind != NEW` prüft. Keine Mutation trifft eine einzelne Art; nicht blockierend. |

**Klasse „Satz quantifiziert weiter als sein Träger“:** Die Verifikation findet sie nicht wieder. Die Stichprobe oben
deckt jedes Glied von e) (1) bis (6), beide neuen Pfadsätze von `SPEC-387` und den Absatz der Nutzerdoku; die
Nachschau des Reviews hat sie als Klasse geschlossen, und kein Quantor reicht weiter als `SPEC-383`, `SPEC-384` Nr. 2
oder der Leser.

## Übergabe an den Planner

- Closure-Notiz mit Lerneintrag, Ausgang des Risikos aus §6 („entfallen“, Beleg wie in DoD 8), Register, Zeile zu V-2.
- Kein Folge-Slice nötig; V-3 bleibt Hinweis.
