# Review-Report: Planreview slice-304 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-304 auf `main` `c37425f98`; verglichen mit den Zweigen von slice-296
`2ea2ea2e3`, slice-434 `97dd47135`, slice-775 `8273a25b9` und slice-280 `aa7b9acee`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-025, SPEC-033, SPEC-057, SPEC-085, SPEC-238, SPEC-456, SPEC-461, SPEC-466;
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md); Pläne slice-280, -290, -303, -305, -312,
-512, -606, -615, -635, -704, -707, -740, -764, -766, -789; Wellenplan 004. SPEC-041 i) und SPEC-042 h) habe ich nicht
im Volltext gelesen.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:**

| Teil | Stand |
|---|---|
| Port und Typen (`Runtime.kt` in `blf-api`), Testkit BLR-SC-01 bis BLR-SC-12, Double `MemoryRuntime` | auf `main` |
| Bausteine: `RuleStands` mit `LoadedStand.graph`, `ObjectValidations`, `ValidationRules`, `RuleGraphCalculationPreview`, `ObjectListings`, `PostgresRegisteredObjectStore.pageByValue` | auf `main` |
| Produktive Umsetzung von `BusinessLogicRuntime` | fehlt, auch auf den vier Zweigen |
| Kern für `REQUEST_ACTION` und `effects` (`SPEC-461` Nr. 5) | Leser in slice-303, `effects` allein hier |
| Vergleich pseudonymisierter Werte in Validierungen | slice-615, danach slice-704 |
| E2E-010, -019, -020, -039; SEC-29, -73, -79; REG-E2E-012, -017; PSEUDO-E2E-004, -016 | kein Fall, kein anderer offener Plan (allein der REST-Teil von PSEUDO-E2E-004 liegt bei slice-512) |

Nichts entfällt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der Slice ist zu groß: vier Operationen mit eigenen Rechten, Fehlern und Audits, sechs E2E-Szenarien, vier weitere benannte Szenarien, zwei Security-Fälle und der ganze Vertragslauf. Zwei Teile warten ohne Grund auf slice-303 und slice-704. | Modul 5, Ziel-Form Slice | Plan §2, §4 | ja — Review | Schnitt |
| F-2 | HIGH | Matrix und Satztabelle fehlen. Der Plan verlangt sie selbst vor `in-progress/`, führt aber keine Zelle. | Modul 5, Ziel-Form Slice | Plan §3 | ja — Review | Matrix fehlt |
| F-3 | HIGH | Zwei Eingaben des Ports nehmen nur `TypedValue`, also Text, Ganzzahl und Wahrheitswert: `AttributeQuery.value` und `ProposedChange.properties`. `@Indexed` und `@Unique` sind an jedem Datentyp außer `LIST` zulässig, und die Suche in der Persistenz nimmt schon `ObjectValue`. Nach einem Datum, Zeitpunkt oder Dezimalwert lässt sich nicht suchen, und eine Änderung daran lässt sich nicht simulieren. `ValidationRequest.properties` nimmt schon `ObjectValue`. | SPEC-025; SPEC-456 Nr. 5; SPEC-238 Nr. 3 | `Runtime.kt` · „data class ProposedChange“, „data class AttributeQuery“ | ja — Q3, E5 | Portvertrag |
| F-4 | MEDIUM | `BusinessLogicRuntime` hat vier Operationen ohne Vorgabe. Wird geteilt, braucht der Plan eine Regel, was bis zum letzten Teil gebunden ist. | SPEC-025 | `Runtime.kt` · „interface BusinessLogicRuntime“ | ja — L1 | Teilbindung |
| F-5 | MEDIUM | slice-615 fehlt im Start. §3 benutzt seinen Vergleich, §4 nennt allein slice-704. | Modul 5, Trigger | Plan §4 | ja — Review | Entflechtung |
| F-6 | LOW | `E2E-020` (Mandantenkontext) und der größte Teil von `E2E-010` prüfen Objektport, Mandantenverzeichnis und Verbraucher, nicht die Laufzeit. Sie hängen hier an einem Slice, der sie nicht baut. | SPEC-085 | Plan §2 | ja — Review | Schnitt |

## Empfohlener Schnitt

Der Planner vergibt die Kennungen. slice-304 behält Teil C, weil slice-290, -303, -606, -615, -635, -704, -740, -764,
-766 und -789 mit ihren Verweisen die Auswertung meinen; bei slice-740 geht der Verweis auf Teil B.

| Teil | Gegenstand | Nachweis | Vorgänger |
|---|---|---|---|
| A | `analyzeDependencies` | REG-E2E-017, Teil von SEC-93, BLR-SC-09 | keiner aus dieser Kette; startbar, sobald die Kompositionsdateien frei sind |
| B | `findByAttribute`, Gegenstand von slice-305 | PSEUDO-E2E-004 ohne REST, PSEUDO-E2E-016, SEC-73, SEC-29, E2E-039 am Laufzeitport, Gleichheitsauswahl aus E2E-010, BLR-SC-11 und -12 | slice-434 (Objektpfade); F-3 |
| C (slice-304) | `validate` und `evaluate` samt Simulation; Bindung des Ports | REG-E2E-012, E2E-019, SEC-79, BLR-SC-01 bis -08 und -10, `RuntimeScenarios.run` ganz | slice-303, -615, -704, A, B; F-3 |
| D | E2E-020 und der Rest von E2E-010 | beide Szenarien | keiner; bietet sich neben slice-707 an |

Wird C mit seinen Zellen zu groß, geht `validate` mit SEC-79 und E2E-019 als eigener Slice voraus.

## Fragen an den Architect, mit Empfehlung

**Frage 1 (F-3): Welche Wertform tragen Suchwert und vorgeschlagene Änderung?** Empfehlung: `ObjectValue`, wie in
`ValidationRequest`. Es gibt noch keine Umsetzung und kein Release; später bräche die Änderung den Vertrag.
Satz für `SPEC-025`:

> `ValidationRequest.properties`, `ProposedChange.properties` und `AttributeQuery.value` tragen dieselbe Wertform wie
> das Objekt (`ObjectValue`), also jeden Datentyp nach SPEC-001. Eine Liste als Suchwert ist `TYPE_MISMATCH`
> (SPEC-456 Nr. 2 b)).

Der Signaturstand (`tools/repo/ports/signaturstand.txt`), Testkit und Double folgen im ersten Teil, der baut.

**Frage 2 (F-4): Was ist gebunden, solange Teile fehlen?** Empfehlung: Die Teile A und B entstehen als eigene
Komponenten in `blf-engine` und werden über die Basiskomposition als diese Komponenten geprüft. Den Port
`BusinessLogicRuntime` bindet allein Teil C. So gibt es nie einen Port, der eine Operation abweist, die der Vertrag
zusagt. Ein Satz der Spezifikation ist nicht nötig; §1 der Teile A und B sagt:

> `BusinessLogicRuntime` ist nach diesem Slice noch nicht gebunden. Die Komponente ist über die Basiskomposition
> erreichbar; den Port bindet slice-304, wenn alle vier Operationen gebaut sind.

## Matrix je Teil

Jede Zelle hat eine rote Mutation. „O“ ist das Objekt, „P“ das Paket.

**Teil A**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | aktive Pakete ohne Angabe; gewählter aktiver, früherer und nie aktivierter Stand | die Graphen, geordnet nach `packageId` und `ruleId`; nie aktivierter Stand `RULE_SNAPSHOT_UNAVAILABLE` | Unit, E2E | früherer Stand fehlt; nie aktivierter gilt |
| A2 | `rulePackageVersion` ohne `packageId`; unzulässige Kennung; ohne Mandanten | `SCHEMA_VALIDATION_FAILED`, Kontextfehler nach `SPEC-300` Nr. 3; je vor jedem Datenzugriff | Unit | Prüfung nach dem Laden |
| A3 | ohne `schema.read`; zugleich eine unbekannte Version | `ACCESS_DENIED`, auch für die unbekannte Version | Unit, E2E | Version vor Recht geprüft |
| A4 | zwei Pfade zum gleichen Attribut; Regel je Wirkung | beide Pfade getrennt; `writes` allein bei `SET_CALCULATED_ATTRIBUTE` | Unit, E2E | Pfade fallen zusammen; `writes` an `DECIDE` |
| A5 | zweiter Mandant mit gleichem `packageId` | allein der eigene Stand | E2E | Mandant fehlt in der Auswahl |
| A6 | Laden scheitert an der Integrität | Fehler ohne Graph, genau ein Audit mit der Korrelation | E2E | Audit fehlt oder rollt zurück |
| A7 | Aufruf mit Bestand | keine Lesung an Objekten; Objekte, Outbox und Aufträge gleich; kein Ausdruck, kein Wert | E2E | Objektspeicher wird gelesen |

A4 braucht mehr als `LoadedStand.graph`: Der Graph führt allein Berechnungen, `validationReads` allein `REJECT`. Die
Lesewege einer Regel `DECIDE` verwirft `RuleChecker` heute („mutableSetOf()“ im Zweig `Effect.Decide`); sie sind zu
ergänzen. BLR-SC-09 verlangt schon einen Eintrag je Regel `DECIDE`. `RuleChecker.kt` gehört damit in die
Dateitabelle, und Teil A läuft nicht neben slice-303, -312, -615 oder -635.

**Teil B**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q1 | Korrelation im Kontext und in der Anfrage unzulässig oder verschieden | Fehler vor jedem Datenzugriff | Unit, E2E | Prüfung nach der Policy |
| Q2 | je Schritt der Prüfreihenfolge aus `SPEC-238` Nr. 3 zwei Fehler zugleich | der frühere Schritt entscheidet | Unit | zwei Schritte vertauscht |
| Q3 | Suchwert je Datentyp; je falscher Typ; Liste | Treffer; `TYPE_MISMATCH` | Unit, E2E | Datum oder Dezimalwert nicht suchbar |
| Q4 | Dezimalwert `1.0` und `1.00`, Zeitpunkt in zwei zulässigen Schreibweisen | derselbe Treffer | E2E | Vergleich der Schreibweise |
| Q5 | Attribut ohne Index und ohne Eindeutigkeit | Fehler nach `SPEC-238` Nr. 3, kein Durchsuchen | Unit | Tabelle wird durchsucht |
| Q6 | drei Treffer, der mittlere nicht lesbar; letzter Treffer nicht lesbar | lesbare in Kennungsreihenfolge; Cursor nach dem letzten lesbaren, allein bei einem weiteren lesbaren | E2E | Cursor verrät den nicht lesbaren |
| Q7 | pseudonymisiert, mit und ohne `pseudonym.query` | Treffer; `ACCESS_DENIED` ohne Lesung | E2E | Recht nicht geprüft |
| Q8 | pseudonymisiert, Schlüssel aktiv und noch lesbar | Treffer unter beiden; kein neuer Eintrag im Tresor | E2E | allein der aktive Schlüssel; Suche legt einen Eintrag an |
| Q9 | Audit `PSEUDONYM_QUERY`; Audit fällt aus | festgeschrieben vor der Antwort; bei Ausfall Fehler ohne Treffer | E2E | Antwort vor dem Audit |
| Q10 | Antwort, Audit und Log nach der Suche | weder Suchwert noch Gleichheitsform | E2E | Suchwert im Audit |
| Q11 | Adressverwendung nach `SPEC-288`, je mit und ohne Berechtigung | wie dort | Unit, E2E | Verwendung nicht geprüft |

Die Bedingung zum Schlüsselwechsel aus §2 (slice-280, slice-740) geht unverändert hierher.

**Teil C**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | Port vor READY, danach alle vier Operationen | Abweisung nach `SPEC-456` Nr. 1; danach Antwort je Operation | E2E | Port vor READY benutzbar |
| E1 | je Schritt der Vorbedingungen zwei Fehler zugleich | Rechte vor Version vor Existenz | Unit | Existenz vor Recht |
| E2 | `validate` mit Typfehler, fehlender Pflichtangabe, Kardinalität, falschem Relationsziel und zwei Regeln `REJECT` | alle Befunde zugleich in der Ordnung nach `SPEC-456` Nr. 2 | Unit, E2E | Abbruch beim ersten Befund |
| E3 | eine Validierung scheitert in der Auswertung, eine zweite trifft zu | beide Befunde | Unit | Fehler verdeckt den zweiten |
| E4 | Regel liest ein Attribut ohne Leserecht, am Objekt und über einen Pfad | `ACCESS_DENIED` ohne Auswertung und ohne Namen des Werts | Unit, E2E | Pfad nicht geprüft |
| E5 | `evaluate` mit `change` je Datentyp, ohne `change`, mit Relation | Ergebnis am gedachten Stand, `persisted = false`; Bestand, Version, Outbox und Aufträge gleich | Unit, E2E | Auswertung am gespeicherten Stand; Schreiben |
| E6 | ohne `ruleId`, mit `ruleId`, mit unbekannter `ruleId`; aktiver und früherer Stand | nach `SPEC-456` Nr. 3 | Unit | `ruleId` ohne Wirkung |
| E7 | je Wirkung eine zutreffende und eine nicht zutreffende Regel, zwei Pakete | `effects` nach `SPEC-461` Nr. 5 in Paketreihenfolge, eigene `decisionId`, kein Wert | Unit, E2E | Wirkung einer nicht zutreffenden Regel; Ordnung nach Regelkennung über Pakete |
| E8 | Simulation mit abhängigen Berechnungen an lesbaren und nicht lesbaren Objekten | `affectedObjects` allein die lesbaren, `restrictedToReadable` wahr | E2E | nicht lesbares Objekt genannt |
| E9 | pseudonymisierter Wert in `change` bzw. `validate`: gleich einem gespeicherten; `TOKENIZED` ohne Eintrag; ohne `pseudonym.query` | Vergleich über die Formen des vorgegebenen Werts, kein Tresoreintrag; sich selbst gleich; `ACCESS_DENIED` | Unit, E2E | Formen des gespeicherten Werts; `EVALUATION_ERROR`; Recht nicht geprüft |
| E10 | Laden scheitert, je Operation | Fehler und genau ein Audit | E2E | Audit fehlt bei einer Operation |
| E11 | Validierung über den Port und derselbe Befehl am Objektport | gleiche Regeln, gleicher Code | E2E | eigener Kern im Port |

Dazu je Teilfall von REG-E2E-012, E2E-019 und SEC-79 eine Zelle, die auf E1 bis E11 zeigt oder sie ergänzt.

**Satztabelle:** je Teil jeder Satz seiner Nummern. A: `SPEC-456` Nr. 1 und Nr. 7. B: `SPEC-456` Nr. 1 und zum Suchwert
Nr. 2 b), `SPEC-238` Nr. 3, `SPEC-288`. C: `SPEC-456` Nr. 1 bis 6, `SPEC-238` Nr. 1 b) und c), `SPEC-461` Nr. 5,
`SPEC-041` i). Ausnahme in C: Grenzen der Auswertung, slice-290.

## Dateitabelle

| Teil | Dateien |
|---|---|
| A | neue Komponente in `blf-engine`; `RuleStands.kt`; `RuleChecker.kt` (Lesewege von `DECIDE`); `Basiskomposition.kt`; neue Unit- und Durchstichklasse |
| B | neue Komponente in `blf-engine`; `Runtime.kt`, `signaturstand.txt`, Testkit und Double (F-3); `BlfModelComposition.kt`, `Basiskomposition.kt`; neue Unit- und Durchstichklasse |
| C | neue Umsetzung von `BusinessLogicRuntime` in `blf-engine`; `ObjectValidations.kt`, `ValidationRules.kt`, `RuleGraphCalculationPreview.kt`; beide Kompositionen; Bindung von `RuntimeScenarios` mit PostgreSQL; neue Unit- und Durchstichklasse |

Je Teil dazu Matrix, `harness/README.md` §Sensors, Sensor-Beschreibung und Stempel.

## Wortlaute für slice-304 (Teil C)

**§1 Ziel:**

> `validate` und `evaluate` samt Simulation antworten in der Basiskomposition über `BusinessLogicRuntime`. Der Port ist
> damit mit allen vier Operationen gebunden; `analyzeDependencies` und `findByAttribute` liegen als Komponenten vor.

**§4 Start:**

> [slice-303](../plan/planning/open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
> [slice-615](../plan/planning/done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
> [slice-704](../plan/planning/in-progress/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) und die
> Slices zu
> `analyzeDependencies`
> und `findByAttribute` liegen in `done/`. slice-312 und slice-635 sind Berührungen und laufen nicht daneben.

Die Absätze „Planpräzisierung 2026-12-21“ und „Schreibübergabe“ in §3 entfallen; die genannten Slices 061, 315, 561 und
566 sind erledigt.

## Nachträge an andere Pläne

- **`wave-004-kern.md`:** die neuen Teile in Tabelle und Kette; slice-290 aus der Kette hinter slice-304 lösen (siehe
  Planreview slice-290).
- **slice-280 und slice-740:** Verweis zur Gleichheitsauswahl auf Teil B.
- **slice-512:** REST-Teil von PSEUDO-E2E-004 verweist auf Teil B.

## Geprüft, ohne Befund

- **slice-312:** richtig als Berührung eingeordnet; `result` ist in einer Regel unzulässig.
- **slice-303:** Seine Ausnahme zu `effects` zeigt auf slice-304 und bleibt gültig.
- **Abgrenzung zu slice-290:** Die Grenzen gelten mit ihren Vorgaben schon heute an jeder Auswertung.

## Verdikt

**Nicht baubar, teilen.** HIGH 3 · MEDIUM 2 · LOW 1 · INFO 0. Teil A ist nach dem Schnitt als erster baubar und wartet
weder auf slice-303 noch auf slice-704, läuft aber nicht neben Slices an `RuleChecker.kt`. Teil B braucht die Antwort
auf Frage 1. Teil C kommt zuletzt.
