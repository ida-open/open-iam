# Verifikation: slice-363 — 2026-12-13

**Gegenstand:** slice-363, Zweig `slice-363`, Stand `77fda4ffb` auf der Basis `f667c39ad`. Der Stand enthält die
Nacharbeit zum Review (`92d12ba89` bis `393058d8a`) und die Nachschau (`77fda4ffb`).

**Prüfgrundlage:** DoD, §1, §3 (Matrix J1 bis J9, K1 bis K11, P1, Benannt statt gebaut, Nacharbeit) und §6 des Plans;
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md);
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7;
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4; `SPEC-387` Nr. 9 b) (1) bis (4) und
Nr. 10 c) und d), `SPEC-384` Nr. 1 und Nr. 4, `SPEC-539`;
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); das Review von slice-363 mit F-1 bis F-5 und der
Nachschau mit N-1 und N-2.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Gradle-Läufe liefen in einem Wegwerf-Arbeitsbaum auf `77fda4ffb` mit `MemoryMax=6G`, je Lauf
`:blf-policy:test` mit `ModelPackageReadTest`, `ModelCaseReadTest` und `ModelViolationReportTest`. Der Arbeitsbaum ist
entfernt. Parallel liefen die Closures von slice-342 und slice-409.

- **V-M0, Grundlauf:** Exit 0. Die drei Klassen liefen mit 20, 22 und 26 Fällen, ohne Fehler und ohne Übersprung.
- **V-M1 „nur der erste“ im Bericht:** `TenantModelPolicy.invalid` gibt nach dem Ordnen allein den ersten Verstoß
  aus (`take(1)`). Exit 1. Rot sind zwölf Fälle, darunter J1 „Verstoesse mehrerer Regeln und eines Prueffalls stehen
  geordnet im Bericht“, J2 und J3.
- **V-M2 „nur der erste“ im Sammler:** `ModelViolations.add` nimmt nur den ersten Verstoß auf. Exit 1, dieselben
  zwölf Fälle sind rot.
- **V-M3 bis V-M12, je Pflichtfeld „optional mit gültigem Ersatzwert“:** `testCases`, `identities`, `principals`,
  `objects`, `relations`, `roles`, `records` sowie `undetermined`, `systemRoles` und `owners` werden beim Fehlen als
  leere Liste gelesen, jedes Feld in einem eigenen Lauf. Jeder Lauf endet mit Exit 1. Rot ist jeweils genau ein Fall:
  für `testCases` „jedes Pflichtfeld des Modells fehlt und wird abgewiesen“, für die übrigen neun „jedes Pflichtfeld
  des Pruefalls fehlt und wird abgewiesen“. Die Logs zeigen Testfehler, keinen Übersetzungsfehler.
- **V-M13 (N-2):** Das Doppel der Beziehungen vergleicht auch ohne Wert von `objects` (`ModelCaseReader.edges`).
  Exit 0, die Mutation überlebt. Damit ist N-2 bestätigt.
- **V-P1, Probe zu N-1** (Test ohne Zusicherung, der den Bericht ausgibt): Die Regel hat `relation.create`, die
  Ressource `typed("nope")` und `relationTypes` `document_unit`. Mit `target.condition` unbekannter Funktion, mit
  `target.path` unbekanntem Schritt und mit `target.typeId` `nope2` nennt der Bericht jeweils allein
  `….resource.typeId`. Eine Regel mit `object.read`, unbekanntem Typ der Ressource und unbekannter Funktion in
  `condition` bzw. unbekanntem Schritt in `path` nennt dagegen auch `….condition.op` bzw. `….path[0].relation`. Damit
  ist N-1 bestätigt, siehe auch V-3.
- **Gesamtlauf:** `:blf-policy:test` vollständig (312 Fälle, ohne Fehler), `:blf-testing:test` mit
  `ModellKatalogTest` (6 Fälle, ohne Fehler) und `:referenzanwendung:compileDurchstichKotlin` enden mit Exit 0. Die
  geänderten Modelle der E2E übersetzen; gefahren sind die E2E nicht.
- **`make stempel-check`** im Arbeitsbaum des Zweigs, ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“; 46 von
  48 stempelbaren Einheiten übernommen, die Stichprobe (`test-open-iam-access-types-jdk21`,
  `test-open-iam-provisioning-jdk25`) mit `PASS`. Ungültig sind die Stempel von
  `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21` und
  `integration-open-iam-connector-keycloak-jdk21` (V-1).
- **`make coverage-check`:** Exit 0, 22 Module, keines unter der Untergrenze. `blf-policy`: Zeilen 96.9 %
  (1455/1501), Untergrenze 95 %.
- **`make docs-check-host`:** Exit 0, 0 Befunde, `pinsync` mit 3 Pins geprüft.

Nicht gefahren habe ich `make gates`, die E2E-Targets und `make integration-test`. Sie gehören der Closure.

Gelesen habe ich die Belege des Implementers, ohne sie zu wiederholen: das Ergebnis der 28 Mutationsproben auf
`99e0219cc` und der 38 Proben der Nacharbeit auf `61c6badcb` und `1034d325f` in §3 des Plans,
`.harness/state/gates-passed.head` mit `1034d325f`. Zwischen `1034d325f` und `393058d8a` ändern sich allein die Stempel
aus diesem Gate-Lauf und sechs Zeilen des Plans, danach allein der Review-Report. Die Stempel halten auf `77fda4ffb`
(`make stempel-check`), die Doku-Prüfung fuhr ich selbst.

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 bis F-4 | geschlossen, wie die Nachschau sagt. Die Fälle „jede Lese-Regel …“ sind im Grundlauf grün. | V-M0 |
| F-5 INFO | angenommen, in §6 mit Träger geführt | Plan §6 |
| N-1 MEDIUM | bestätigt, offen. Geht mit N-2 in einen Folge-Slice, den die Closure anlegt. | V-P1 |
| N-2 MEDIUM | bestätigt, offen | V-M13 |

**Klasse:** N-1 und N-2 gehören zu den Klassen „Lese-Regel aus (4) im Code nicht umgesetzt“ und „Lese-Regel ohne
Fall“, die schon F-1 und F-2 trugen. Diese Verifikation findet keinen weiteren Fall der Klassen über N-1 und N-2
hinaus, sie bestätigt beide. Die Forderung der Nachschau gilt weiter: Der Folge-Slice deckt die Klasse vollständig ab,
in beiden Richtungen je Lese-Regel. V-3 gehört dazu.

## DoD

- **Je Verstoß:** erfüllt.
  - `checkCandidate` sammelt jeden Verstoß (`ModelViolations`) und ordnet ihn nach Nr. 10 c) ohne Doppel
    (`TenantModelPolicy.invalid`).
  - Fälle mit zwei und mehr Verstößen in einem Paket nennen alle, etwa J1 bis J4 und J9.
  - Die Mutation „nur der erste“ ist rot, in zwei Formen (V-M1, V-M2) und beim Implementer.
  - `rejected` vergleicht die ganze Liste mit Code, `ruleId` und Feldpfad und verlangt leere `testResults`, wie §3 es
    vor dem Code festlegt.
  - Grenze: Den Rand, an dem der Bericht Verstöße unter einem `target` ohne Wert verschweigt (N-1), nennt die DoD nicht
    eigens. Ihre prüfbaren Kriterien sind erfüllt. N-1 ist offener Punkt der Closure, kein Befund an der DoD.
- **Pflichtfelder:** erfüllt.
  - Jedes der zehn Felder aus §1 fehlt einzeln in den Pflichtfeld-Fällen. `testCases` steht in
    `ModelPackageReadTest`, die übrigen stehen in `ModelCaseReadTest`. Jeder Fall wird mit allein dem fehlenden Feld
    abgewiesen.
  - Die Mutation „optional mit gültigem Ersatzwert“ ist je Feld rot, in einem Wegwerf-Arbeitsbaum (V-M3 bis V-M12).
- **`make gates` grün:** belegt für `1034d325f` mit `gates-passed.head`. Die Stempel daraus halten auf `77fda4ffb`.
  Der Diff ändert `referenzanwendung/src/main/` und `src/durchstich/`, also einen Auslöser nach `SPEC-542` Anm. 10
  Nr. 7. Deshalb fährt die Closure die E2E-Targets und `make integration-test` (V-1).
- **Review-Report:** erfüllt, `docs/reviews/2026-12-13-slice-363-review.md` mit Nachschau.
- **Doku bei öffentlichem Vertrag:** erfüllt.
  - `docs/user/autorisierung-einrichten.md` nennt die Pflichtfelder der Ausgangslage wie `SPEC-384` Nr. 4:
    `systemRoles` ohne `?`, `principalType` und `identityId` wahlweise, und die sechs Teile von `state` auch als leere
    Liste.
  - Sie nennt den Bericht je Verstoß mit der Ordnung nach Nr. 10 c), die Form der Datei als einzigen Verstoß und den
    Kopf vor dem Abgleich.
  - Grenze: V-2.
- **Closure-Notiz, Register, Risiken und Paarungen:** stehen aus und gehören der Closure.
- **DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und Vorgänger:** ohne Befund.
  - Keine Zeile der DoD sagt eine Pfadform oder eine `ruleId` außerhalb einer Regel zu. Beides trägt slice-360.
  - Keine Zeile sagt weitere Felder oder die Annahme von Datensätzen zu. Letztere trägt slice-365, und der Code
    weist einen nicht leeren `records` weiter ab.
  - Keine Zeile sagt die Abweisung durch `RulePackageCatalog` mit mehr als dem ersten Eintrag zu.

## Entscheidungs- und Spec-Konformität

- **`SPEC-387` Nr. 9 b) (4):** Der Code folgt dem Satz, außer an N-1. Die Ordnung nach UTF-8-Bytes mit fehlendem
  Wert zuerst und `distinct` stehen in `TenantModelPolicy`. Die Kopfprüfung nennt jeden Verstoß an `formatVersion`,
  `packageId` und `version` und endet danach vor dem Abgleich (J5).
- **`SPEC-384` Nr. 1 und Nr. 4:** Jedes Feld ohne `?` aus §1 liest der Leser als Pflicht. Das belegen V-M3 bis
  V-M12.
- **[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md):** Der Port `checkCandidate` behält seine Signatur.
  `contentErrors` trägt jetzt mehrere Einträge, wie der Vertrag sie zulässt. `checkedActive` scheitert weiter am
  ersten Verstoß.
- **[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7:** Für
  `blf-policy` gibt die Regel bei 96.9 % die 95. Die geltende Untergrenze ist 95, also wird nicht angehoben.
  `SPEC-539` und die Konfiguration führen beide `blf-policy 95`, und `pinsync` hält sie gleich. Hinweis ohne Befund:
  `coverage-check` nennt für `blf-model`, das der Diff in `RulePackage.kt` berührt, nach der Regel 90 statt 85. Nr. 7
  macht das zum Hinweis mit Exit 0. Sechs weitere Module tragen denselben Hinweis.
- **Historie der Spezifikation:** Die neue Zeile vom 2026-12-13 nennt allein `SPEC-387` Nr. 9 b) (4), weder ADR noch
  Slice noch Welle. Auch der Text von (4) nennt nur `SPEC-*`. Lastenheft und Sicht sind unverändert.
- **Modelle der Referenzanwendung:** Sie passen zu `SPEC-384` Nr. 4.
  - `BlfModelMeasurement`, `ModelWritePermissionFixture`, `MutationRightsModel`, `ProzessRechteFixture`,
    `TenantModelPostgresTest`, `TenantPolicyRuleDurchstichTest` und `TenantPolicyGraphModel` führen jede der sechs
    Listen von `state`.
  - Jedes Objekt hat `undetermined`, und der verknüpfte Principal in `TenantPolicyGraphModel` hat `systemRoles`.
    Rollen führten `owners` schon vorher.
  - Eine eigene Suche nach `"caseId"` in Kotlin, JSON und Markdown findet kein weiteres Modell. Die JSON-Dateien unter
    `referenzanwendung/src/main/resources/regelpakete/` sind Regelpakete ohne Prüffälle.
  - Ob die Modelle aktiviert werden, zeigen erst die E2E an der Closure. Übersetzt sind sie (Gesamtlauf).
- **Hard Rules:** Die Commits nennen keine `SPEC-`/`ARC-`-Kennung. Die Stempel stammen aus dem Gate-Lauf und halten
  (§3.8).

## Befunde

| ID | Kategorie | Befund | Beleg | Übergabe |
|---|---|---|---|---|
| V-1 | MEDIUM | `make stempel-check` nennt drei Integrationseinheiten ohne gültigen Stempel: `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`, `integration-open-iam-connector-keycloak-jdk21`. Ihr Eingang hat sich geändert, weil der Diff `blf-model` berührt. Nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) ist das ein Befund an der Closure, nicht am Code. | `make stempel-check` | Closure: `make integration-test` und die E2E-Targets auf dem Stand, der nach `main` geht, und die Stempel committen |
| V-2 | LOW | Die Nutzerdoku fasst die Folgeverstöße enger als (4). Sie sagt „eine Prüfung, die ein Feld mit Verstoß liest, entfällt“. Nach (4) hat aber auch ein Feld keinen Wert, dessen eigene Prüfung entfallen ist. Ein Beispiel ist `relationTypeId` ohne Typ der Ressource. Ebenso fehlt die Regel unter einem Knoten mit unbekannter Funktion. Das Verhalten ist davon nicht berührt. | `docs/user/autorisierung-einrichten.md` · `und eine Prüfung, die ein Feld mit Verstoß liest, entfällt` | Folge-Slice von N-1 und N-2 |
| V-3 | INFO | (4) legt nicht fest, ob die Prüfung, dass eine Relation oder ein Typ bekannt ist, dieselbe Prüfung ist wie die, ob der Schritt oder `target.typeId` zum Typ passt. Gelesen wird der Satz „ein Schritt liest den Typ, an dem der Weg beginnt“. In einer Regel ohne Wert von `resource` meldet der Code einen unbekannten Schritt in `path` (V-P1), liest also nur die Passung als abhängig. Unter `target` meldet er nichts (N-1). Der Folge-Slice muss die Körnung in (4) festlegen, bevor er N-1 mit genauen Berichten belegt. Sonst hält ein Fall eine der beiden Lesarten fest. | `SPEC-387` Nr. 9 b) (4) vierter Punkt, V-P1 | Folge-Slice von N-1 und N-2 |

## Offene Punkte der Closure

- N-1 und N-2 aus der Nachschau (bestätigt durch V-P1 und V-M13), dazu V-2 und V-3. Sie gehen in den Folge-Slice in
  `open/`, den die Closure anlegt, mit der Forderung, die Klasse vollständig abzudecken.
- F-5 bekommt in §6 seinen Ausgang.
- V-1, E2E-Targets und `make integration-test` an der Closure (`SPEC-542` Anm. 10 Nr. 7,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)).

## Verdikt

**DoD erfüllt** für die Liefer-Punkte „Je Verstoß“, „Pflichtfelder“, Review und Doku. Jedes prüfbare Kriterium ist
mit eigenem Lauf belegt. „`make gates` grün“ ist für den Code-Stand belegt, mit dem Vorbehalt aus V-1 für die Closure.
Die übrigen Punkte gehören der Closure. Keine Abweichung von
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md), `SPEC-384` oder der Regel aus
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
Die Untergrenze von `blf-policy` bleibt 95.

**Merge-blockierend:** nein. V-1 ist eine Pflicht der Closure. V-2 und V-3 gehen mit N-1 und N-2 in den Folge-Slice.
