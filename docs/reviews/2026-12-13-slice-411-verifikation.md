# Verifikation: slice-411 — 2026-12-13

**Gegenstand:** slice-411, Zweig `slice-411`, Kopf `04a49e5fb`, Basis `ae930860a`. Der Stand enthält die Nacharbeit zum
Review und dessen Nachschau. `main` ist nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 (samt „Ausdrücklich NICHT“ und „Auflage der Nachschau“), §3 (Zustandsraum, Zellen-Matrix R
und C, Satztabelle, Fälle mit geänderter Erwartung, Nacharbeit, „Benannt statt gebaut“, Mutationsergebnisse), §5 und §6
des Plans; [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4;
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); `SPEC-387` Nr. 9 b) (1) bis (4) und Nr. 10 c),
`SPEC-539`, `SPEC-542` Anm. 10 Nr. 7, `SPEC-545` Anm. 12; die Nachbarn slice-361, slice-362, slice-363, slice-365 und
slice-415 (Grenzen); das Review von slice-411 samt Nachschau (F-1 bis F-5, I-1 bis I-4).

**Modell:** claude-sonnet-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `systemd-run --user --scope -p MemoryMax=…` und `timeout`, höchstens einer zur selben Zeit; vor dem
Start 18 GB verfügbar. Kein `make gates`, kein E2E, kein Push.

- **`make test`** im Arbeitsbaum des Zweigs (8G): Exit 0. 46 von 48 stempelbaren Einheiten übernommen, Stichprobe
  `test-open-iam-domain-jdk21` und `test-referenzanwendung-jdk25`, beide `PASS`. Die vier neuen Klassen liefen dabei
  nicht, weil der Stempel von `blf-policy` und `blf-model-tests` übernommen wurde; sie liefen im Grundlauf unten.
- **Grundlauf** `:blf-policy:test` und `:blf-model-tests:test` im Wegwerf-Arbeitsbaum des Kopfs (6G): grün, 421 Fälle
  beider Test-Tasks. Aus den Berichten: `ModelRuleReadingTest` 17, `ModelCaseReadingTest` 10,
  `ModelDuplicateReadingTest` 4, `PolicyExpressionPartsTest` 5, `ModelViolationReportTest` 22 Fälle, keine Auslassung,
  kein Fehler.
- **`make stempel-check`** ohne Docker (8G): Exit 0, „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit wird ohne gültigen Stempel genannt
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make coverage-check`** (8G): Exit 0, 22 Module, keines unter der Untergrenze. `blf-policy` 97,4 % Zeilen
  (1479/1517) bei Untergrenze 95; `blf-model` 90,3 % Zeilen (1302/1441) bei Untergrenze 85. Die Datei der Untergrenzen
  ist im Diff unverändert.
- **`make architecture-check`**: Exit 0, 0 Befunde. **`make port-signaturen-check`**: Exit 0.
- **`make umzugsbilanz`** gegen die Basis `ae930860a` (`git merge-base HEAD main`): PASS, Fälle der Basis 2178, des
  Arbeitsbaums 2214, bilanzpflichtig 0, Befunde 0.
- **Beleg von `make gates`:** `.harness/state/gates-passed.head` nennt `7559a5f5e`, `gates-passed.diffsha` den Hash des
  Arbeitsbaums. Der Hash von `tools/harness/working-tree-hash.sh` am Stand `b571d4c42` (7559a5f5e plus die Stempel)
  ist `141e3934…a3828` und gleich dem Wert der Datei. Seit `b571d4c42` ändert allein der Review-Bericht den Baum.
- **`make docs-check-host`** auf dem Stand mit diesem Bericht: Exit 0.

### Mutationen im Wegwerf-Arbeitsbaum (6G, ganzer Treiber, danach entfernt)

Je ein Lauf von `:blf-policy:test` und `:blf-model-tests:test`. Der Grundlauf ohne Änderung war grün. Die Mutationen
M1 bis M3 sind aus Klassen, die weder der Implementer (Plan §3) noch das Review (U1 bis U10, V2 bis V4, N1 bis N7)
gefahren hat; M4 sucht die Klasse von F-5 an einer dritten Stelle.

| Probe | Mutation | Ergebnis |
|---|---|---|
| M1 | `partsBelow` zählt die Tiefe nicht weiter (`level` statt `level + 1`) | rot: `PolicyExpressionPartsTest` · „jenseits der Tiefe gibt es keine Teile“ |
| M2 | Ein einziger Teilbaum unter einem Verstoß gilt als die ganze Bedingung (`takeIf` auf den Pfad entfernt) | rot: `ModelRuleReadingTest` · „Ausdruck liest die Typen der Argumente und des obersten Knotens“ |
| M3 | Der Weg unter `target` liest `typeId` nicht (`candidates` fällt bei Verstoß an `typeId` auf `possible` zurück) | rot: `ModelRuleReadingTest` · „path und condition von target lesen den Typ“ |
| M4 | `assignedTo` einer Rolle prüft die Identität allein mit Wert von `permissions` | **überlebt**: alle 421 Fälle grün |

## Zustand der DoD

| Punkt der DoD | Stand | Beleg |
|---|---|---|
| Lesart (V-3, `fieldPath`, V-2) | erfüllt | `SPEC-387` Nr. 9 b) (4): zwei Prüfungen bei Schritt von `path` und `target.typeId`, eine bei Eintrag von `relationTypes`, `relationTypeId` der Anfrage und der vorgeschlagenen Beziehung; Nr. 10 c): Feldpfad ist Zusage jeder Umsetzung; zwei Zeilen der Historie (die zweite löst die erste ab); Nutzerdoku nennt den Wert nach entfallener Prüfung und die Regel unter einem Knoten mit unbekannter Funktion. Die neuen Zeilen nennen keine ADR, keinen Slice, keine Welle, keinen Commit. Die einzige Erzeugung von `ModelContentError` im Hauptcode setzt `it.path` (`TenantModelPolicy`). |
| Code (N-1, N-3, Rest) | erfüllt | `ruleTarget` ruft `restrictedTarget` ohne Wert von `resource`; `possible` und `checkEmpty` hängen an `resource`; `readPolicyExpressionParts` liefert die größten Teilbäume ohne Verstoß; `condition()` prüft die Typen darin. M1 bis M3 sind rot. |
| Fälle zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | erfüllt, siehe V-1 | Zustandsraum (vier Stände), Zellen-Matrix R01 bis R32 und C01 bis C27, Satztabelle und Nacharbeit R33 bis R36, D01 bis D04 liegen in §3; je Zelle ein `Reading` oder Fall mit Namen der Zelle. Mutation je Lese-Regel in beiden Richtungen: nach der Definition des Plans (Abhängigkeit entfernt; eine freie Prüfung entfällt ohne den Wert) rot oder begründet gleichwertig. Eigener Arbeitsbaum: ja. |
| `make gates` grün, E2E, `make stempel-check` | erfüllt | Beleg von `make gates` am Hash des Stands (oben); `make stempel-check` Exit 0. E2E: kein Auslöser, siehe unten. |
| Review durchgeführt, Report vorhanden | erfüllt | `docs/reviews/2026-12-13-slice-411-review.md` mit Nachschau; F-1 bis F-4 geschlossen. |
| Doku-Update bei Änderung eines öffentlichen Vertrags | erfüllt | `docs/user/autorisierung-einrichten.md` gegen Spezifikation und Code gelesen (siehe unten). |
| Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Ausgang je Risiko, Paarungen | offen | Closure-Pflichten, die nach dieser Verifikation folgen. §7 ist leer, §6 trägt keinen Ausgang, `observations/` ist nicht fortgeschrieben. |

Keine Zeile der DoD sagt zu, was die Listen „Ausdrücklich NICHT“ (Kopf der Datei, Abweisung durch `RulePackageCatalog`,
Form des Feldpfads) und „Benannt statt gebaut“ (Aktionen, Doppel innerhalb eines Eintrags, dritter Schlüssel der
Ordnung) ausschließen, und keine Zeile steht gegen die Grenzen von slice-361, slice-362, slice-363, slice-365 und
slice-415. `git diff` berührt `RulePackageCatalog`, den Kopf der Datei und die Form des Feldpfads nicht.

## Sätze der Spezifikation gegen den Code

Glied für Glied gelesen, jede Quantifizierung gegen die Stelle, die sie trägt:

- **„jede andere liest allein das Feld, an dem sie steht“ und „jede andere läuft“:** Gegen `ModelPackageReader`,
  `ModelRelations` und `ModelCaseReader` gelesen; kein Pfad, in dem eine Prüfung entfällt, ohne dass ein Feld, das
  der Satz nennt, keinen Wert hat. Die Kette „die Prüfung entfällt, das Feld, an dem sie steht, hat keinen Wert“ trägt
  der Code an `held`, `field` und `checked`; an `ModelRelations.path` setzt ein Schritt mit Verstoß `current` auf
  `null`, damit entfallen Anschluss der Folgeschritte und Ende bei `identity`, wie „liest die Schritte vor ihm“ und
  „liest alle Schritte“ sagen.
- **„Alles andere unter `target` liest `resource` und `actions` nicht“ (bekannter Typ, jeder Schritt von `path`, jede
  Prüfung von `condition` ohne Quelle `resource` und ohne Typ von `target.*`):** Der Code ruft `restrictedTarget` ohne
  Wert von `resource` und von `actions`; `targetType` meldet „unbekannter Typ“ ohne `possible`, `relations.path` prüft
  `relation` jedes Schritts ohne Herkunftstyp, `sourceType` gibt `null` allein für `resource` und `target.*`. Der Satz
  trägt.
- **„ob es leer sein darf, `resource` und `effect`“ und „ob `target` fehlen darf, außerdem `effect`“:** `checkEmpty`
  läuft hinter `resource?.let` und liefert `null` ohne Wert von `effect`; `missingTarget` verlangt `resource`,
  `actions` und `effect`. Der Satz trägt.
- **„`process` liest `resource`, `actions`, `permission`, `path`, `condition` und `target`“:** `ProcessReads` führt
  genau diese sechs; `processRule` prüft allein, wenn jede einen Wert hat.
- **Ausdruck („ein Verstoß der Form an einem Knoten nimmt ihm und jedem Knoten darüber den Typ, den Teilen daneben
  nicht“):** `condition()` liefert `null` mit einem Verstoß der Form und prüft die Typen der Teile; `partsBelow` liefert
  nichts unter unbekannter Funktion und jenseits der Tiefe. Der Code geht über „daneben“ hinaus (V-3).
- **Prüffall („liest `typeId` und `objectId` jedes Eintrags von `objects`“ und die übrigen Glieder):** `objectKeys` ist
  allein mit vollständigen Kennungen von `objects` und `identities` gesetzt; die Enden einer Beziehung lesen einander
  nicht (`edge`); `objectId` der Ressource, `targetRef` und `targetId` lesen den Typ bzw. `relationTypeId`;
  `attributeId`, `relationTypeId` und `action` laufen wie der Satz sagt. Das Doppel von Beziehungen läuft allein, wenn
  jedes Ende einen Wert hat, was die Kette „die Prüfung entfällt, das Feld hat keinen Wert“ verlangt.
- **Nr. 10 c) („Jede Umsetzung nennt zu jedem Verstoß einen `fieldPath`“):** `TenantModelPolicy.invalid` ist die einzige
  Stelle im Hauptcode, die `ModelContentError` bildet, und sie setzt `it.path`. Der Satz trägt.

Keine Quantifizierung des Wortlauts geht weiter, als der Code trägt. Die Befundklasse „Satz quantifiziert weiter als
sein Träger“ aus den Schwesterslices tritt hier nicht auf.

**Erwartung `ModelViolationReportTest`:** Der Fall „target liest resource“ nennt `role` statt `nope`. Bei unbekanntem
`resource` meldet (4) dritter Punkt den Verstoß an `resource.typeId` allein, weil die Passung `resource` liest und ein
bekannter Typ unter `target` nichts weiter verletzt. Die Änderung folgt (4); der Plan führt genau diesen Fall.

**`@spec`-Tags der vier neuen Klassen:** Jede trägt `@spec SPEC-387 Nr. 9 b) (4)`. `ModelRuleReadingTest` und
`ModelCaseReadingTest` prüfen durchweg Lese-Regeln aus (4); `ModelDuplicateReadingTest` prüft den Satz zum Doppel,
`PolicyExpressionPartsTest` den zu den Teilen eines Ausdrucks, beide Sätze stehen in (4). Der Tag nennt die Festlegung,
die die Klasse prüft; der Freitext `Nr. 9 b) (4)` gehört nach `SPEC-545` Anm. 12 Nr. 1 c) nicht zum Schlüssel.

**Nutzerdoku:** Die neuen Sätze stimmen mit (4) und dem Code überein. Das Beispiel „ist der Typ der Ressource einer
Regel unbekannt, entfallen die Prüfung ihrer Attribute und die des Anschlusses von `path`, nicht aber die eines
unbekannten Typs oder Schritts unter `target` und einer unzulässigen Funktion in dessen Bedingung“ gibt R01, R07, R15,
R19 und den Fall „Bedingung des Ziels“ wieder.

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

Kein Auslöser: `git diff --name-only ae930860a..HEAD` ohne `stempel/` nennt Hauptcode unter `blf/core/blf-policy` und
`blf/domain/blf-model`, Tests, Plan, Review, Nutzerdoku und Spezifikation, aber nichts unter `referenzanwendung/`,
keines der Skripte `tools/repo/durchstich*.sh` und nicht den Rahmen nach `SPEC-513` Anm. 6. Zur Einordnung: Die
Komposition der Referenzanwendung hängt von `:blf-model` und `:blf-policy` ab
(`referenzanwendung/build.gradle.kts`); der geänderte Hauptcode läuft damit in den E2E-Targets. Nach Nr. 7 löst das
nichts aus, die Closure fährt sie nicht.

## Rückführung nach `main`

`git merge-tree --write-tree HEAD main`: Exit 0, kein Konflikt. `main` ist seit der Basis 37 Commits voraus. Berührt
sind `blf-engine`, `blf-testing`, Plan- und Register-Dateien, `tools/repo/coverage/untergrenzen.txt` (nur `blf-engine`
von 70 auf 80) und `spec/specification.md` an vier Stellen (Engine-Vermerke bei Zeile 1409 und 1536, Zeile `SPEC-539`,
zwei Zeilen der Historie am Ende). Nicht berührt sind `blf-model`, `blf-policy`, `blf-api` und die Stellen von
`SPEC-387`. Die Historie beider Seiten steht im Ergebnis hintereinander; erwarteter Konflikt: keiner. Nach der
Rückführung bleibt der Pin `SPEC-539` gegen `untergrenzen.txt` gleich, weil allein `main` ihn ändert.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM, nicht blockierend | F-5 bestätigt und erweitert. M4 überlebt: `assignedTo` einer Rolle prüft die Identität nur mit Wert von `permissions`, kein Fall ist rot. Mit N4 und N6 des Reviews sind es drei Stellen im Prüffall; die Ursache liegt im Zustandsraum, nicht an den Zellen: Die vier Stände stellen nie eine lesende Prüfung neben einen Verstoß an einem Nachbarfeld des Eintrags, der die Zelle nicht gehört (Stand „mit Wert, liest“ trägt allein den Verstoß der lesenden Prüfung, Stand „ohne Wert, liest nicht“ entfernt sie). Jede Abhängigkeit der lesenden Prüfung von einem Nachbarfeld bleibt damit unsichtbar. | `SPEC-387` Nr. 9 b) (4) „jede andere liest allein das Feld, an dem sie steht“; Plan §1 „Auflage der Nachschau“ | `ModelReadings.kt` · `assertReadings`; `ModelCaseReader.kt` · `roles` (`assignedTo`), `principals` (`identityId`), `read` (`call`) | ja — Mutation M4 im Wegwerf-Arbeitsbaum, `:blf-policy:test` | Gegenseite einer Lese-Regel ohne die Eingabe, die sie freistellen soll |
| V-2 | LOW | Die Satztabelle des Plans führt die Zellen der Nacharbeit nicht: In der Zeile „unter `target` ohne Wert von `resource` oder `actions`“ fehlt R33 (die Bedingung des Ziels, das erste Beispiel von N-1), in der Zeile „Doppel“ fehlen D01 bis D04, und die Datei-Tabelle nennt `ModelDuplicateReadingTest` nicht; sie stehen allein in der Tabelle „Nacharbeit nach dem Review“. Die Kennungen D01 bis D04 und D7 bis D10 (slice-362) unterscheiden sich nur in der Schreibweise. | Plan §2 „die Satztabelle: jeder Satz von (4) mit Zelle und Fall“ | Plan §3 · Satztabelle, Datei-Tabelle | ja — Lesen des Plans | Tabelle ohne Nachzug der Nacharbeit |
| V-3 | INFO | Der Wortlaut „den Teilen daneben nicht“ in (4) und „die Typen der Teile daneben“ in der Nutzerdoku sagt weniger, als der Code tut: `partsBelow` und R36 prüfen auch die Teile *unter* einem Knoten mit gültiger Funktion und einem Verstoß an sich (unbekanntes Feld, falsche Argumentzahl). Der Code deckt sich mit der allgemeinen Regel „jede andere läuft“ und dem ersten Punkt, der allein unbekannte und unzulässige Funktion und die Tiefe als „nichts darunter“ nennt. | `SPEC-387` Nr. 9 b) (4) letzter Satz zu Ausdrücken | `spec/specification.md` · „den Teilen daneben nicht“; `RulePackage.kt` · `partsBelow` | ja — Lesen | Wortlaut enger als der Träger |
| V-4 | INFO | Der dritte Schlüssel der Ordnung (`code`) hat im Testkit keinen unterscheidenden Fall: Die Seeds in `PolicyQueryModelCases` stellen `POLICY_RELATION_TARGET_MISSING` und `RULE_PACKAGE_REJECTED` am selben Feldpfad in der Eingabe-Reihenfolge, die schon der Ordnung folgt. Das Review nennt die Stelle (I-2) und der Plan führt sie unter „Benannt statt gebaut“; sie liegt außerhalb des Diffs. | `SPEC-387` Nr. 10 c) | `PolicyQueryModelCases.kt` · `reportsContentErrorsWithoutValues` | ja — Lesen der Seeds; Mutation U10 des Reviews | Tie-Break in sortierender Operation ohne Fall |

## F-5 gegen DoD und Spezifikation

Die Frage war, ob F-5 mehr ist als ein Thema für einen Folge-Slice. Antwort: nein, aber der Umfang ist größer als im
Review genannt.

- **Keine Zeile der DoD und kein Satz der Spezifikation ist verletzt.** Der Code liefert für `identityId` eines
  Principals, `call` und `assignedTo` den Bericht, den (4) verlangt: Die Prüfungen lesen allein die Felder, die der Satz
  nennt; das habe ich an den Stellen gelesen, nicht allein an der Mutation. Es fehlt ein Fall, kein Verhalten.
- **Die DoD verlangt je Lese-Regel „die Mutation in beiden Richtungen rot“.** Der Plan legt B als „über die Regel
  hinaus ausgedehnt (eine freie Prüfung entfällt ohne den Wert)“ fest; dafür steht je Zelle der Stand „ohne Wert,
  liest nicht“ (C05: `systemRoles[0]` neben `identities[0].identityId`; C06: `permissions[0]`). N4, N6 und M4 sind eine
  andere Mutation: die *lesende* Prüfung bekommt eine Abhängigkeit von einem Nachbarfeld. Diese liest der Plan nicht
  als B, und die Auflage der Nachschau („einen Fall in jeder Richtung“) meint die zwei Richtungen der Zelle. Nach der
  Fassung des Plans ist die DoD erfüllt; nach der strengeren Lesart („Abhängigkeit über die Regel hinaus“ auch als
  zusätzliches Nachbarfeld) wäre sie es nicht — dann ist die Fassung des Plans zu eng, ein Befund an der DoD, nicht am
  Code.
- **Die Klasse ist die des Reviews, nicht eine neue.** Review erster Lauf (F-1 bis F-3), Nachschau (F-5), diese
  Verifikation (V-1): dieselbe Klasse „Gegenseite einer Lese-Regel ohne die Eingabe, die sie freistellen soll“. Nach der
  Regel dieses Repos verlangt der Bericht ihre **vollständige** Abdeckung statt der Einzelkorrektur von N4 und N6, und
  die Abdeckung folgt aus der Ursache: Jedes `Reading` bekommt einen fünften Stand, in dem die lesende Prüfung mit
  Wert des gelesenen Felds neben einem Verstoß an einem Nachbarfeld des Eintrags läuft („mit Wert, liest, und frei“),
  für die Regeln (`ModelRuleReadingTest`) wie für den Prüffall (`ModelCaseReadingTest`). Der Stand liegt in
  `assertReadings` und gilt damit für jede Zelle zugleich.

## Verdikt

**Slice erfüllt die DoD, soweit sie Liefer-Punkte nennt; die Closure-Pflichten (Notiz, Register, Risiken, Paarungen)
stehen aus.** Kein HIGH, kein blockierender Befund. Die drei Liefer-Punkte sind belegt: Lesart in Spezifikation,
Historie und Nutzerdoku; Code für N-1 und N-3; Fälle in beiden Richtungen je Lese-Regel mit Mutationen, die rot sind
(M1 bis M3 aus neuen Klassen, dazu die Läufe des Reviews). `make test`, `make stempel-check`, `make coverage-check`,
`make architecture-check`, `make port-signaturen-check` und `make umzugsbilanz` sind grün; `make gates` ist am Hash des
Stands belegt; kein E2E-Auslöser; Rückführung nach `main` ohne Konflikt.

**Übergabe an den Planner:**

1. V-1 geht als Folge-Slice nach `open/`, mit dem fünften Stand in `assertReadings` für Regeln und Prüffall
   (vollständige Abdeckung der Klasse, nicht N4, N6 und M4 einzeln). Über die Aufnahme in die Welle entscheidet die
   Welle-Closure.
2. **Wahl für den Menschen** (die Klasse kehrt in einer Nachrunde wieder, dies ist die zweite): *weiterarbeiten* — der
   fünfte Stand kommt vor der Closure in diesen Slice, danach eine Nachschau, die allein ihn prüft — oder *den Rest als
   Slice in `open/`*, wie vorgeschlagen. Empfehlung: Folge-Slice. Der Code ist nach der Lesung richtig, das Ergebnis
   ungeprüft; die Lage ändert nichts an der Auslieferung.
3. V-2 behebt der Planner beim Nachzug des Plans in der Closure (Satztabelle und Datei-Tabelle um R33 bis R36 und D01
   bis D04); V-3 und V-4 sind Hinweise ohne Pflicht.
4. Die **Finding-Klassen** gehen in die Closure-Notiz §7 und in den Zähler von
   `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` und `BEO-ALL/tragende-stelle-ohne-fall`: „Gegenseite einer
   Lese-Regel ohne die Eingabe, die sie freistellen soll“ (dritter Lauf in diesem Slice) und „Tabelle ohne Nachzug der
   Nacharbeit“.
