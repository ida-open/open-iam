# Verifikation: slice-332 — 2026-12-12

**Gegenstand:** slice-332, Zweig `slice-332`, Stand `ed96fc086` auf der Basis `67b398d61`. Der Stand enthält die
Nacharbeit zum Review (`5d98fbea1` bis `ed96fc086`). `main` ist noch nicht hineingemergt. Dazu slice-408 in `open/`.

**Prüfgrundlage:** DoD, §1, §3 (Plan des Laufs, Matrix, Lesart zu V9, Klasse, E1 bis E10, Untergrenze, Mutationen)
und §6 des Plans; [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 und §Übergang,
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b) und c); `SPEC-357` Nr. 1 bis 7, `SPEC-368`, `SPEC-441` Nr. 2 e) und g), `SPEC-445`, `SPEC-506` Nr. 1,
`SPEC-537` Anm. 8 Nr. 4 und 8, `SPEC-538`, `SPEC-539`; das Review von slice-332 mit F-1 bis F-5;
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Gradle-Läufe liefen in einem Wegwerf-Arbeitsbaum auf `ed96fc086` neben dem Repo, mit `MemoryMax=6G`, je Probe
`:blf-security:test` und `:blf-testing:test` mit dem Filter `*OperatorBinding*`. Der Arbeitsbaum ist entfernt.
Parallel lief ein `make gates` eines anderen Laufs.

- **V-M0, Grundlauf:** 29 Fälle, alle grün.
- **V-M1 bis V-M14**, eigene Mutationen an Stellen, die §3 als gehalten führt; alle rot:

| Probe | §3 | Stelle | Mutation | Rot |
|---|---|---|---|---|
| V-M1 | M1 | V `valid` | `scope` der `SecretRef` nicht geprüft | V1 |
| V-M2 | M10 | V `JUSTIFICATION` | `{0,128}` statt `{1,128}` | V3 |
| V-M3 | M14 | V `validSuccessFactors` | Gleichheit von Autorität und Host nicht geprüft | V4, `OBP-SC-04` |
| V-M4 | M17 | V `check` | Form allein der Kennungen in `bindings` geprüft | V7 |
| V-M5 | M8 | V `validTarget` | Klasse gegen jede zulässige Klasse | V3, `OperatorBindingAdoptionTest` |
| V-M6 | M22 | K `read` | fehlende `referenceSecretRefs` als leere Liste | K1 (getrennte Gruppen), B3, P2 und weitere |
| V-M7 | M28 | A `activeTarget` | Stand der Version 0 gilt | Z1 |
| V-M8 | M33 | A `requireActiveTenant` | `DELETION_PENDING` als aktiv | M1 |
| V-M9 | M35 | A `retryConflicts` | `>` statt `>=` | W1, W3 |
| V-M10 | M41 | A `releaseClaims` | Prüfung des Geltungsraums entfernt | B2 |
| V-M11 | M30 | A `unavailable` | lokale Freigabe nicht entzogen | Z3, Z4 |
| V-M12 | M46 | R `stand` | allein die erste Seite gelesen | P2 |
| V-M13 | M42 | R `releaseClaims` | Grenze plus 1 | B1 |
| V-M14 | M48 | C `declarationChanges` | gleiche Erklärung schreibt `CHANGED` | R2 |

- **`make stempel-check`** im Arbeitsbaum des Zweigs, ohne Docker: Exit 0. Ungültig sind die Stempel von
  `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21` und
  `integration-open-iam-connector-keycloak-jdk21` (V-6).
- **`tools/harness/working-tree-hash.sh`** im Arbeitsbaum des Zweigs auf `ed96fc086`: `3d5ff94b…` gleich
  `.harness/state/gates-passed.diffsha`. Der Nachweis des Gate-Laufs gilt damit für den Inhalt von `ed96fc086`, obwohl
  `gates-passed.head` noch `e0c984475` nennt: `ed96fc086` committet genau, was dieser Lauf geschrieben hat.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `gates3.log` (18:56): Die Gate-Kette läuft ohne Abbruch durch. `coverage-check` meldet für `blf-security` „Zeilen
  94.9 % (966/1017) … Untergrenze 90 % … PASS“ ohne Hinweis auf eine höhere Untergrenze, „22 Module, davon 0 unter der
  Untergrenze“; `contract-test` „Status PASS, 556 Faelle PASS“; `umzugsbilanz` „PASS … Befunde 0“; d-check
  „0 Befund(e)“. Die Stempel von `blf-security` und `blf-testing` in `ed96fc086` tragen die Hashes, die der Lauf
  übernimmt. Die Zeile „test-blf-testing-jdk21 offener Belegentzug; Stempel … geloescht“ steht gleich in `gates.log`
  und `gates2.log` und gehört zur Ausgabe der gestellten Läufe der Probe; der Stempel liegt im Arbeitsbaum.
- `mut-alle.log`, `mut-M25-M26-M27.json` und `mut-M4-M6-M7-M18-M19-M24.json`: Sie belegen die Tabelle in §3 Zeile für
  Zeile; M18 und M19 sind nach dem Entfernen des Falls zu E9 grün, wie §3 sagt.
- Review-Verzeichnis `rev332/`: D1 bis D7 wie im Review-Report.

Nicht gefahren habe ich `make gates`, die Durchstiche und `make integration-test`.

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 MEDIUM | **Behoben, Weg b).** `b56d3890e` nimmt `19974356d` vollständig zurück: `git diff eec5651f3 b56d3890e -- blf` ist leer. Der Helfer `port()` übergibt `profiles` wieder immer, die Zeile des Defaults läuft in keinem Fall. Die Untergrenze 90 folgt aus [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: 966/1017 sind 94,99 %, das größte Vielfache von 5 *unter* diesem Ist ist 90, nicht 95. Das Gate hält sie mit Spielraum (96 600 ≥ 91 530 nach `SPEC-537` Anm. 8 Nr. 4). `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` sind Zeichen für Zeichen gleich, beide `blf-security 90`; die Historie trägt „`blf-security` 90“ ohne ADR, Slice oder Welle. Der Default `sourceProfiles = emptyMap()` trägt keine Zusage: `SPEC-357` Nr. 2 legt die Kennungen der ausgelieferten Adapter und die Erlaubnis eigener Kennungen fest, nicht einen Wert für eine Komposition ohne Angabe. Die einzige Komposition im Hauptcode (`Basiskomposition`) übergibt `sourceProfiles` ausdrücklich; erreicht wird der Default nur aus Tests. | `gates3.log`; `git diff` |
| F-2 MEDIUM | **Teilweise behoben.** V8 ist entfernt, V9 prüft allein `location`, V6 allein die leere Zeichenkette; slice-408 führt E6, E9 und E10, und sein §1 sagt nicht mehr, kein Fall schreibe das Ist fest. Die Durchsicht der Klasse über alle Zellen von V und K ist aber nicht vollständig: K2 und V7 gehören weiter in sie, und V9 hängt an einer Lesart, die slice-408 nicht als anzupassen führt (V-1). | Lesen gegen `SPEC-357` Nr. 1, 2, 2 a) und 3 |
| F-3 LOW | **Behoben.** §Bezug nennt [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung). | Plan, Kopf |
| F-4 LOW | **Behoben mit Bedingung.** §3 sagt, der Zweig werde nicht rebased und gehe mit `--no-ff` nach `main`; dann liegen `fe7bce1f5`, `eec5651f3` und `5c0c2936e` auf dem Hauptzweig. Die Bedingung trägt die Closure (Nachtrag 4). | Plan §3 „Mutationen“ |
| F-5 INFO | **Erledigt bis auf die Folge an der DoD.** M29 und M45 nennen ihre Annahme. D7 steht als „offen, weder gehalten noch Lücke“; die DoD verlangt für eine grüne Mutation aber einen Fall oder eine Spec-Lücke in §7 (V-2). | Plan §3 |

## Prüfung der Klasse „Fall schreibt das Ist fest, wo die Spezifikation schweigt“

Jede Zelle von V und K gelesen gegen ihre Stelle; „Folge“ heißt, die Stelle nennt das geprüfte Ergebnis.

| Zelle | Ergebnis |
|---|---|
| V1 | Folge: `SPEC-357` Nr. 2 verlangt `scope` und `name` je `SecretRef` in beiden Listen, ein Verstoß ist `OPERATOR_BINDING_INVALID`. |
| V2, V3 | Folge: Nr. 7 a) zählt Quellbindung, andere Klasse, anderen `adapterType` und fehlende oder ungültige `justification` als `OPERATOR_BINDING_INVALID` auf; die Grenzen 1 und 128 und die Zeichenmenge stehen dort. |
| V4 | Folge: Nr. 2 verlangt bei `successfactors` die Form aus `SPEC-506` Nr. 1, `https://<Host in Kleinbuchstaben>/<companyId>`; Abfrage, Fragment, Benutzerangabe, Port, fehlender und nicht lesbarer Host passen nicht in sie. |
| V5 | Folge: Ein Pfad mit U+0000 ist kein Dateipfad; Nr. 2 verlangt einen absoluten. |
| V6 | Folge: Eine leere Zeichenkette nennt weder `adapterType` noch `targetId` (Nr. 2). Leerzeichen sind E10. |
| V7 | **Lesart ohne Kennzeichnung.** Nr. 2 legt die Form für `bindingId` fest und sagt zugleich: Eine Kennung in `removedBindingIds` ohne übernommenen Stand, die kein Ziel nennt, „bleibt … ohne Wirkung“. `a.b` und die leere Kennung haben keinen Stand und nennen kein Ziel. Der Fall verlangt `OPERATOR_BINDING_INVALID`, das KDoc nennt die Form als Zusage von Nr. 2. |
| V9 | Lesart, in §3 gekennzeichnet: `SPEC-357` Nr. 2 a) bildet den Schlüssel aus kanonischem JSON, nennt aber keine Folge für einen Wert ohne kanonische Form. E6 führt allein die übrigen Felder; legt slice-408 die Folge anders fest, wird V9 rot. |
| K1 | Folge: Lesen nach Schreiben liefert dieselbe Bindung (Nr. 1). Die zweite Zusicherung, ein anderes Feld ergebe eine andere Form, folgt aus dem Rundweg: Eine Kodierung, die zwei Werte gleich schreibt, liest einen davon falsch. |
| K2 | **Ist festgeschrieben.** Die Gleichheit der Werte ist Gleichheit einer Kotlin-`Map` und prüft keinen Code. Die gleiche gespeicherte Form verlangt keine Stelle: Nr. 3 vergleicht nach `bindingId`, und `OperatorBindingChanges` vergleicht die gelesenen Werte, nicht die Texte. Das KDoc nennt Nr. 3 als Zusage für die gleiche Form. |

Die Zellen der Spalte T habe ich nicht in dieser Tiefe gelesen; der Auftrag der Nachschau nennt V und K.

## Mutationen

Vierzehn Stellen aus allen fünf Klassen habe ich selbst mutiert (V-M1 bis V-M14). Jede wurde rot an der Zelle, die §3
nennt; keine Probe blieb grün. Die Äquivalenzen M29, M34, M38 und M45 und die grünen D1, D2, D4 und D7 habe ich nicht
erneut gefahren: Ihren Code habe ich gelesen, und das Review belegt sie.

## DoD

| Punkt | Ergebnis | Beleg |
|---|---|---|
| Übernahme | erfüllt. Fälle zu `CONNECTOR_CONFIGURATION_INVALID` (Z2), `PERSISTENCE_UNAVAILABLE` (Z3, Z4, W1 bis W3), `OPERATOR_BINDING_INVALID` (Z4, W3), `TENANT_UNKNOWN` und `TENANT_SUSPENDED` (M1); aus `SPEC-368` betrifft `OPERATOR_BINDING_INVALID` die Übernahme, die übrigen Codes dort Quellen und Bestandsaufnahme. Über die Grenze des Mandanten: Z2 mit der Kennung allein in B, B2, B3, dazu `OBP-SC-05` und `OBP-SC-11` aus slice-402. | `OperatorBindingOperationsTest`; V-M-Läufe |
| Datensätze und Prüfung | erfüllt. V1 bis V7 und V9 zur Prüfung, R1, R2, W4 zu `OperatorBindingChanges`, B1, B3, P2 zu `OperatorBindingRecords`; die nicht erreichbaren Konfliktzweige nennt §3 mit Grund. | Plan §3; Läufe |
| Kodierung | erfüllt mit V-1. Rundweg jedes Felds und Trennung von `null` und leer in K1. Die „Abweisung einer unzulässigen Form vor dem Vergleich“ trägt allein V9, also eine Lesart; K2 ist der Fall zu §3.9 Satz 2, prüft aber die Kodierung statt des Vergleichs. | Klasse oben |
| Untergrenze | erfüllt. 90 nach der Regel, beide Zeilen gleich, Historie, kein Hinweis. | F-1 oben |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt mit V-1. Jeder der 26 neuen Fälle trägt KDoc mit `SPEC-*`-Stelle; K2 und V7 nennen eine Zusage, die ihre Stelle nicht trägt. | Lesen |
| Mutationsproben | erfüllt mit V-2. Tabelle in §3, Läufe belegt; D7 (`distinct()` in `notifyRemoval`) ist grün und weder Fall noch Spec-Lücke in §7. | `mut-alle.log`; eigene Läufe |
| Reiner Test-Slice | erfüllt mit V-3. `git diff --stat 67b398d61..ed96fc086` nennt außer den zugelassenen Pfaden `docs/developer/bauen-und-testen.md`. Keine Testnaht, kein Hauptcode. | `git diff --stat` |
| `make gates` grün | auf dem Zweig belegt (`gates3.log`, Nachweis gleich dem Inhalt von `ed96fc086`); auf `main` und mit den Durchstichen offen bis zur Closure. | oben |
| Review | erfüllt: `docs/reviews/2026-12-12-slice-332-review.md`. | — |
| Doku-Update | erfüllt: `bauen-und-testen.md` nennt `OperatorBindingOperationsTest`. | `git diff` |
| Closure-Notiz, Register, Risiken, Paarungen | offen bis zur Closure; §7 ist leer, wie vorgesehen. | — |

Gegen §1 „Ausdrücklich NICHT“: Keine DoD-Zeile sagt zu, was dort ausgeschlossen ist. Kein Fall zu Auditprüfung oder
Schlüsselbestand, keiner im Quellsatz `durchstich`, kein Hauptcode.

## Befunde

| ID | Kategorie | Befund | Abhilfe |
|---|---|---|---|
| V-1 | MEDIUM | Die Klasse aus F-2 ist nicht vollständig abgedeckt. §3 sagt, „jede übrige Zelle prüft eine Folge, die ihre Spec-Stelle nennt“. Das gilt nicht für K2 (gleiche gespeicherte Form) und V7 (Form der Kennungen in `removedBindingIds` gegen den Satz „bleibt … ohne Wirkung“). V9 hängt an einer gekennzeichneten Lesart, die slice-408 nicht als betroffen führt. Fehlerszenario wie bei F-2: slice-408 oder ein späterer Slice legt die Folge anders fest, und ein Fall wird rot, als wäre eine Zusage gebrochen. | Vor der Closure eines von beiden: (a) K2 prüft die Folge aus Nr. 3 (dieselbe Liste mit `settings` in anderer Reihenfolge schreibt kein Ereignis) statt der Form, und V7 entfällt; oder (b) slice-408 führt K2, V7 und V9 als Fälle, die mit der Festlegung von E6 bzw. eines neuen Punkts zu `removedBindingIds` anzupassen sind, und §3 nennt beide als Lesart. Weg b) ist Text; eine weitere Nachschau braucht er nicht. |
| V-2 | LOW | D7 bleibt grün und steht in §3 als „offen, weder gehalten noch Lücke“. Die DoD verlangt für eine grüne Mutation einen Fall oder eine Spec-Lücke in §7. Ein Ziel, das zwei Kennungen nennen, erhielte ohne `distinct()` zwei Aufrufe von `removed`, und `SPEC-357` Nr. 4 a) nennt „steigt um 1“. | §7 nennt D7 als Lücke mit Träger slice-408 (neuer Punkt), oder ein Fall mit zwei Kennungen zu demselben Ziel prüft einen Aufruf. |
| V-3 | LOW | Die Liste der Pfade im DoD-Punkt „Reiner Test-Slice“ nennt `docs/developer/bauen-und-testen.md` nicht; geändert ist er nach `AGENTS.md` §4 (Sensor-Beschreibung von `make test`). Ein Befund an der DoD, nicht am Code. | §7 nennt die Datei mit diesem Grund. |
| V-4 | LOW | §3 „Mutationen“ sagt „alle 30 Fälle der vier Klassen“. Seit `5c0c2936e` sind es 29 (V-M0). | Zahl in §3 berichtigen oder streichen. |
| V-5 | LOW | E9 nennt „eine leere Kennung“. `OperatorBindingValidation` weist mit `isBlank()` auch eine Kennung aus Leerzeichen ab, und M19 in §3 heißt „Leerzeichen als Kennung“. Dieselbe Lücke wie E10 hat `scope` und `name` einer `SecretRef` (`isNotBlank()`), die E10 nicht nennt. | E9 und E10 in §3 und slice-408 nachziehen. |
| V-6 | Befund nach §Übergang von [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) | `make stempel-check` nennt drei Integrationseinheiten mit ungültigem Stempel, nicht eine. | Die Closure fährt `make integration-test` nach dem Merge und committet die Stempel. |

## Verdikt

**DoD und Entscheidungen:** konform mit den Befunden V-1 bis V-6. Kein Befund verlangt Hauptcode, und keiner stellt die
Untergrenze in Frage. [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 und
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b) sind eingehalten.

**Merge:** nicht blockiert. **Closure:** blockiert, bis V-1 einen der beiden Wege genommen hat und V-6 erledigt ist.
V-1 ist ein Befund derselben Klasse wie F-2 in der Runde davor; nach der Regel verlangt dieser Bericht die vollständige
Abdeckung der Klasse, nicht eine Einzelkorrektur.

**Nachträge für die Closure:**

1. V-1 nach Weg a) oder b).
2. §7: D7 als Lücke mit Träger (V-2), `bauen-und-testen.md` mit Grund (V-3), Lesarten V7 und V9.
3. §3 die Zahl der Fälle (V-4), E9 und E10 in §3 und slice-408 (V-5).
4. Merge mit `--no-ff` ohne Rebase, sonst lösen die Commits der Mutationstabelle nicht auf (F-4).
5. `make integration-test` und die drei Stempel (V-6); die drei Durchstiche nach
   [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `make gates` auf `main`.
6. Die Finding-Klassen des Reviews und V-1 in den Steering-Loop-Lerneintrag.
