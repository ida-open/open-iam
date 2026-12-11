# Slice slice-331: Rechtewächter und Änderungsvergleich der Policy belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-386` (Änderungen rechterelevanter Beziehungen und Attribute) · `SPEC-388` Nr. 1 d) ·
`SPEC-389` · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-331`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Wächter gegen Änderungen zu eigenen Gunsten (`ModelRightsChangeGuard`) und der Vergleich der Mutation
gegen das Modell (`MutationModelComparison`, `MutationConditionReader`) sind mit Unit-Tests zu `SPEC-386` belegt.

**Ist und Ziel:** `blf-policy` 15,1 % (179 von 1182 Zeilen, Untergrenze 15) im Bericht von `make coverage-check` auf
`main` am 2026-12-10; ungedeckt im Gegenstand rund 202 Zeilen. Das Ist beim Start misst der Lauf neu, weil ein Slice
derselben Module davor liegt. Ziel: `blf-policy` erreicht mit diesem Slice mindestens 80 % der Zeilen aus `make test`.
Gemessen wird allein `make test`; die Durchstiche zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall, den `slice-321` bis `slice-325` aus `wave-004-kern` als Beleg einer Anforderung liefern — diese Slices
  prüfen das Zusammenwirken über die Engine; hier geht es um die Einheit. Liegt einer von ihnen in `done/`, liest §3
  seine Fälle vor dem ersten eigenen.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Wächter: `ModelRightsChangeGuard` hat Fälle zu `SPEC-386` und
      [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md): Änderung zu eigenen Gunsten abgewiesen, dieselbe
      Änderung durch einen Dritten zugelassen, Aufwandsgrenze nach `SPEC-386` Nr. 5.
- [x] Vergleich: `MutationModelComparison` und `MutationConditionReader` haben Fälle zu jeder rechterelevanten Art der
      Änderung (Attribut, Relation hinzu, Relation weg) mit Fehlercode nach `SPEC-389`.
- [x] Vorschau im Wächter (aus slice-326 §6, Review F-5), Erwartungen aus `SPEC-388` Nr. 1 d) und `SPEC-386` Nr. 4
      und 5, je Zelle ein Fall: Ergebnis der Vorschau `Values`, `MissingInput` und `LimitExceeded` — `MissingInput`
      ergibt `POLICY_UNAVAILABLE`, `LimitExceeded` ergibt `POLICY_LIMIT_EXCEEDED`; der gemeldete `effort` geht in das
      Budget der Prüfung ein, `remainingEffort` ist der unverbrauchte Rest, und die Summe genau an der Grenze und eins
      darüber ist je ein Fall; `MutationModelComparison` wählt `all` und `withoutDormant` richtig, mit und ohne
      erreichte ruhende Beziehung, wobei sich beide Sichten im Ergebnis unterscheiden. Die Proben M3 des Code-Reviews
      von slice-326 (Fehlerkennungen vertauscht), Aufwand nicht verbucht, Vorschau übersprungen und Sichten vertauscht
      sind rot.
- [x] Untergrenze: Die Zeilen von `blf-policy` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
      `blf-policy` liegt bei mindestens 80 % und Untergrenze 80, oder §7 nennt die Spec-Lücke mit Träger, die es
      verhindert.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-policy/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein
      die Testnähte aus §3.
- [x] `make gates` grün. Die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `ModelRightsChangeGuard` (115), `MutationModelComparison` (57), `MutationConditionReader` (30). Die Liste ist
  der Ausgang, nicht die Grenze: §1 hält die Abgrenzung, die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Durchstiche über `make test`
  hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Wächter vergleicht Akteur und Begünstigten
  nicht; Relation weg zählt nicht als rechterelevant; Grenze nach `SPEC-386` Nr. 5 um eins verschoben; in der Bedingung
  des Wächters jedes Glied einzeln.

**Plan des Laufs (2026-12-11, vor dem ersten Fall).**

- Ist beim Start: Messdatei `stempel/test-blf-policy-jdk21.abdeckung` auf 5ca89f22a, ausgewertet mit JaCoCo je
  Quelldatei: `blf-policy` 923 von 1208 Zeilen (76,41 %); ungedeckt `ModelRightsChangeGuard` 134 von 141,
  `MutationModelComparison` 37 von 121, `MutationCondition` 30 von 64, `TenantModelPolicy` 39 (darunter die
  Zusammenfassungen für `SPEC-386`, die der Wächter ruft). Für 80 % fehlen 44 Zeilen.
- Eingang ist `RightsChangeGuard.open` und `check` einer `ModelRightsChangeGuard` mit einer `TenantModelPolicy` über
  einem Katalog je Mandant (wie `DecisionFixture`), einer Lesesicht aus `ModelCaseState` und Doubles für
  `PrincipalIdentity.identitiesOfActors`, `CalculatedValuePreview`, `EffectiveRoleSource.unended` und
  `PlannedRelationSource`. Nur so sind Code, Positionen, Sperre und Vorschau beobachtbar. Die dreiwertige Logik prüfen
  Fälle zusätzlich an `MutationConditionReader` direkt, weil dort der Restausdruck selbst beobachtbar ist.
- Zustandsmatrix aus der DoD, je Zelle Erwartung und Spec-Stelle; jede Zelle hat einen Fall oder steht darunter als
  Ausnahme mit Grund.

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| W1 | eigene Person, Änderung zu Gunsten | `Reject(OWN_ADVANTAGE_REJECTED)` | `SPEC-386` Nr. 3 bis 5 |
| W2 | dieselbe Änderung durch einen Dritten | `Allow({0})` | `SPEC-386` Nr. 3, `SPEC-388` Nr. 1 a) |
| W3 | zwei gleiche Einträge eines Dritten; Dritter und eigene Person | `Allow({0, 1})`; `Reject(OWN_ADVANTAGE_REJECTED)` | `SPEC-388` Nr. 1 a) |
| W4 | ohne aktives Modell | `Allow(∅)` | `SPEC-386` Nr. 1, `SPEC-388` Nr. 1 a) |
| W5 | Handle einer anderen Instanz oder Umsetzung, einer anderen Transaktion desselben Mandanten, zweite Nutzung | `IllegalArgumentException` ohne Kennungen vor jedem Datenzugriff | `SPEC-388` Nr. 1 a) |
| W6 | `open` und `check` in der Transaktion eines anderen Mandanten; Objekt eines anderen Mandanten im Delta, vorher oder allein nachher | `ScopeViolation` ohne Kennungen vor jedem Datenzugriff | `SPEC-388` Nr. 1 |
| W7 | `open` | nimmt den Zähler der Zuordnungen des Mandanten | `SPEC-386` Nr. 6 |
| W8 | Grenze 0, Prüfung braucht Schritte | `Reject(POLICY_LIMIT_EXCEEDED)` | `SPEC-386` Nr. 5 |
| W9 | Beenden einer Zuweisung (Verarbeitung): Name eines Verbots entfällt an eigener Identität; dasselbe an einem Dritten; Name ohne Verbot | `OWN_ADVANTAGE_REJECTED`; `Allow`; `Allow` | `SPEC-386` Nr. 7 b) |
| W10 | Typfehler eines Werts der Sicht in einer Bedingung | `Reject(POLICY_UNAVAILABLE)` | `SPEC-386` Nr. 5, `SPEC-385` Nr. 6, `SPEC-389` |
| W11 | Grenze ohne Angabe | `POLICY_CHANGE_CHECK_EFFORT` = 100000 | `SPEC-392` |
| W12 | `TransactionFailed` beim Lesen durch die Sicht | erreicht den Aufrufer | `SPEC-388`, `SPEC-441` Nr. 2 |
| W13 | Beenden einer Zuweisung an einer Identität, die der Person allein vorher zugeordnet ist | `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 3, 7 b) |
| W14 | Beenden einer Zuweisung mit dem Namen eines Verbots, daneben eine offene Anfrage `ASSIGN` mit demselben Namen | `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 7 |
| W15 | Eintrag ohne zugeordnete Identität vorher und nachher, Änderung zu Gunsten | `Allow`, Positionen ungeprüft (§6) | `SPEC-386` Nr. 3 |
| W16 | Zurückschreiben (`RECALCULATION_WRITE`): `score` steigt über 3; sinkt | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 |
| A1 | Attribut eines Objekts: Erlaubnis wird möglich; Erlaubnis entfällt | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4, 4 d), `SPEC-389` |
| A2 | Attribut: Verbot vorher sicher, nachher nicht sicher; Verbot kommt hinzu | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 |
| A3 | Relation hinzu: Weg zur Identität entsteht unter Erlaubnis; unter Verbot | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 d) |
| A4 | Relation weg: Verbotsweg entfällt; Erlaubnisweg entfällt | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 d) |
| A5 | Relation einer Art, die kein Weg nennt | `Allow` | `SPEC-386` Nr. 1 |
| A6 | Wert `subject.*` an der eigenen Identität | `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 4 b) |
| A7 | offene Anfrage `ASSIGN` mit dem Berechtigungsnamen; ohne | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 c) |
| A8 | vorgemerkter Zugriff schließt den Weg zur eigenen Identität; ohne | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 c) |
| A9 | Regel mit `process` | für die eigene Identität kein Vorteil, `Allow` | `SPEC-385` Nr. 1 |
| A10 | in der Änderung angelegte Identität der eigenen Person gewinnt eine Erlaubnis | `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 3, 4 b), e) |
| A11 | Relation hinzu, Bedingung mit offenem Teil: unter Erlaubnis; unter Verbot | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 a), d) |
| A12 | Relation hinzu, Menge der Enden vorher und nachher gleich, 1 und 20 Objekte unter dem Knoten | gleiche kleinste Grenze | `SPEC-386` Nr. 4 d) |
| A13 | Wert eines Objekts geändert, 1 und 20 weitere Objekte an der Identität | gleiche kleinste Grenze | `SPEC-386` Nr. 4 d), f) |
| A14 | Relation hinzu, 20 Objekte unter dem Knoten, Vorteil am ersten in aufsteigender Reihenfolge; allein an einem späteren | je `OWN_ADVANTAGE_REJECTED`, die kleinste Grenze ist im ersten Stand kleiner | `SPEC-386` Nr. 4 d) |
| A15 | Weg eines `target` entsteht an der eigenen Identität unter Erlaubnis; unter Verbot; `target.*` wird unter Erlaubnis wahr; unter Verbot falsch | `OWN_ADVANTAGE_REJECTED`; `Allow`; `OWN_ADVANTAGE_REJECTED`; `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 1, 4 d), `SPEC-385` Nr. 1 |
| A16 | angelegtes Dokument mit Weg zur eigenen Identität erfüllt eine Erlaubnis; angelegte Identität einer anderen Person als `x` | `Allow`; `Allow` | `SPEC-386` Nr. 4 e) |
| A17 | gelöschtes Dokument mit Verbot gegen die eigene Identität | `Allow` | `SPEC-386` Nr. 4 e) |
| A18 | allein das Ruhen der Beziehung zur eigenen Identität endet, Erlaubnis | `OWN_ADVANTAGE_REJECTED` | `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 a) |
| A19 | Relation hinzu, Bedingung über `principal.*`: unter Erlaubnis; unter Verbot | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 a) |
| A20 | Berechtigungsname allein aus einer noch nicht begonnenen Zuweisung, Erlaubnis wird möglich | `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 4 c), 7 |
| L1 | `false and offen`, `offen and false`, `true or offen`; `true and offen`, `false or offen` | falsch; falsch; wahr; offen; offen | `SPEC-386` Nr. 4 a) |
| L2 | Verbot mit `call.*`: gleicher Restausdruck vorher und nachher; geänderter | `Allow`; `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 4 a) |
| L3 | fehlender Wert in `exists`, `isNull`, `coalesce` und außerhalb, auch neben einem bestimmten Glied (ohne Kurzschluss); `exists` über eine leere Liste | bestimmt in den drei Funktionen, sonst unbekannt; falsch | `SPEC-386` Nr. 4 a), `SPEC-385` Nr. 4, `SPEC-460` Nr. 10 c) |
| L4 | unbekannt im Verbot vorher, nachher falsch; unbekannt in der Erlaubnis | `OWN_ADVANTAGE_REJECTED`; nicht möglich | `SPEC-386` Nr. 4 a) |
| L5 | `eq` bis `ge` je Art: Text nach Codepunkten, Zeitpunkt, Dezimal (zwei Kodierungen desselben Werts), ganze Zahl; ganze Zahl gegen Dezimal | Ordnung und Gleichheit der Werte; `1.0` gleicht `1` | `SPEC-186` Nr. 3 und 7, `SPEC-460` Nr. 6 (Zeitpunkt, mit `SPEC-001`), 7 und 8, `AGENTS.md` §3.9 |
| L6 | `containsItem` über eine Liste mit n Elementen | 3 Knoten und n Schritte | `SPEC-172`, `SPEC-386` Nr. 5 |
| L7 | arithmetischer Operator (`add`), den das Modell zulässt | ausgewertet nach `SPEC-460` Nr. 7 | `SPEC-186` Nr. 3 und 7, `SPEC-460` Nr. 7 |
| V1 | `Values` mit einem Wert zu Gunsten; derselbe ohne Änderung | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 f), `SPEC-388` Nr. 1 d) |
| V2 | `MissingInput` | `Reject(POLICY_UNAVAILABLE)` | `SPEC-388` Nr. 1 d) |
| V3 | `LimitExceeded` | `Reject(POLICY_LIMIT_EXCEEDED)` | `SPEC-388` Nr. 1 d) |
| V4 | `remainingEffort` | Grenze minus Verbrauch davor: bei Grenze gleich Verbrauch null, eins darunter keine Vorschau und `POLICY_LIMIT_EXCEEDED` | `SPEC-388` Nr. 1 d) |
| V5 | Summe aus übriger Prüfung und `effort` genau an der Grenze; eins darüber | `Allow`; `POLICY_LIMIT_EXCEEDED` | `SPEC-386` Nr. 4 f) und 5, `SPEC-388` Nr. 1 d) |
| V6 | ohne erreichte ruhende Beziehung, `all` gleich `withoutDormant`, zu Gunsten | `OWN_ADVANTAGE_REJECTED` | `SPEC-388` Nr. 1 d), `SPEC-386` Nr. 4 a) |
| V7 | Weg nur über ruhende Beziehung: `all` zu Gunsten, `withoutDormant` ohne Änderung; umgekehrt | `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 d) |
| V8 | berechneter Wert `subject.*`, gespeichert falsch, nachher wahr | Regel bleibt in der Vorprüfung, `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 4 f), g) |
| V9 | Regel durch die Vorprüfung ausgeschlossen: ohne Berechtigungsnamen, `subject.*` vorher und nachher falsch, kein Wegende an der Identität | keine Auswahl an die Vorschau | `SPEC-386` Nr. 4 f) |
| V10 | Wegende allein über einen vorgemerkten Zugriff | Auswahl an die Vorschau | `SPEC-386` Nr. 4 c), f) |
| V11 | Bedingung des Ziels über `subject.*` falsch; wahr | keine Auswahl; Auswahl | `SPEC-386` Nr. 4 f) |
| V12 | Weg in beiden Sichten, daneben eine erreichte ruhende Beziehung; `all` ohne Änderung, `withoutDormant` zu Gunsten | `OWN_ADVANTAGE_REJECTED` | `SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 d) |
| V13 | Vorprüfung schließt alle Regeln aus (kein Wegende an der Identität) | `Allow({0})`, keine Auswahl | `SPEC-388` Nr. 1 a) |
| V14 | gelesener berechneter Wert des geänderten Objekts | steht in `pendingCandidates` | `SPEC-386` Nr. 4 g), `SPEC-388` Nr. 1 d) |
| T1 | `mutationModel` über Regeln mit Weg, Weg des Ziels, `resource.*`, `subject.*`, `target.*` und `call.*`; ohne Modell; Transaktion eines anderen Mandanten | Relationsarten beider Wege, Attribute je Typ ohne `call.*`; `null`; `ScopeViolation` | `SPEC-386` Nr. 1 und 6 |
| T2 | `activeReadReferences` über `resource.*` und `call.*`; ohne Modell | `name` am Dokument; `null` | `SPEC-386` Nr. 1 |

- V4 und V5 messen den Verbrauch vor der Vorschau aus `remainingEffort` und den der ganzen Prüfung als kleinste Grenze,
  bei der sie mit `effort` null besteht; dass `effort` ihn um genau seinen Wert erhöht, folgt aus der Spezifikation.
  Kein Fall nennt eine Schrittzahl des Ist: Die Spezifikation zählt Beziehungen und Ausdrucksknoten, legt aber nicht
  fest, ob die Sicht ohne ruhende Beziehungen ohne erreichte ruhende Beziehung erneut zählt.
- Ausnahmen ohne Fall: Die Kontexte `PROCESS_REQUEST_DECISION` und `CONFIRM_UNDETERMINED` sowie Rollen-, Zuweisungs-
  und Datensatzdeltas im unmittelbaren Befehl weist der Wächter mit `POLICY_UNAVAILABLE` ab, in der Verarbeitung jedes
  Zuweisungsdelta außer dem Beenden (P6, P7); die Wege nach `SPEC-386` Nr. 2 außerhalb von `ObjectCommandPort` trägt
  die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md). Kein Fall schreibt die Abweisung fest.
- Testnähte: keine. Kein Hauptcode ändert sich.

**Satztabelle.** Jeder Satz und Teilsatz der Spec-Stellen, die Matrix, Proben und KDoc zitieren, gegen die Matrix
gehalten; die Liste der Stellen kommt aus einer Suche nach `SPEC-` über die Testquellen von `blf-policy` und diesen
Plan. Ausgang je Zeile genau einer: **Zelle** (mit Fall), **Probe** (rot gegen das Ist, mit Träger), **Ausnahme** (mit
Träger) oder **Grund** (gehört nicht zum Gegenstand: Wächter `ModelRightsChangeGuard`, Vergleich, Zusammenfassungen
der Rechtewirkung in `TenantModelPolicy`). Zellen aus `AssignmentEndComparisonTest` liegen seit slice-300 vor.

| # | Stelle | Satz oder Teilsatz | Ausgang |
|---|---|---|---|
| S1 | `SPEC-386` Kopf | Mit eigener Umsetzung entfällt die Prüfung; Zähler, Urheber, Vermerk gelten bei jeder | Grund: andere Umsetzungen, Persistenz und Engine |
| S2 | `SPEC-386` Nr. 1 | Relationsarten der Wege, auch der Ziele, sind rechterelevant | Zelle A3, A5, A15, T1 |
| S3 | `SPEC-386` Nr. 1 | bei `roleOwner` das Attribut `owners`, bei `reviewer` die Prüfenden | Ausnahme · Träger `wave-005-iam` ([Roadmap](../in-progress/roadmap.md), Wege nach `SPEC-384` Nr. 2 c)) |
| S4 | `SPEC-386` Nr. 1 | Attribute, die eine Bedingung als `subject.*`, `resource.*`, `target.*` liest | Zelle A1, A6, A15, T1; Probe P8 (`activeReadReferences`) · Träger slice-391 E7 |
| S5 | `SPEC-386` Nr. 1 | Berechtigungsnamen, die eine Regel nennt | Zelle A7, W9 |
| S6 | `SPEC-386` Nr. 1 | bei berechneten Attributen alles, was ihre Berechnung laut `dependencyGraph` liest | Grund: bestimmt die Vorschau in `blf-engine` (`SPEC-388` Nr. 1 d)); der Wächter nimmt ihr Ergebnis (V1) |
| S7 | `SPEC-386` Nr. 1 | `checkModel` nennt sie | Grund: Modellprüfung, slice-330 |
| S8 | `SPEC-386` Nr. 1 | Ohne aktives Modell ist nichts rechterelevant | Zelle W4, T1, T2 |
| S9 | `SPEC-386` Nr. 2 | Geschützte Änderung unterliegt der Policy des Ports und ist auditiert | Grund: Anwendungsfall des Ports |
| S10 | `SPEC-386` Nr. 2 | geprüft: Objekt- und Relationsports | Zelle W1, A1 bis A5 |
| S11 | `SPEC-386` Nr. 2 | geprüft: Organisationsbefehle, `IdentityPort.create`, `assignResponsible`, Rollenänderung, Beenden oder Verkürzen durch eine Person, Zugriffsanfragen und -angebote, Bestätigen ruhender Beziehungen und unbestimmter Werte | Ausnahme · Träger `wave-005-iam` ([Roadmap](../in-progress/roadmap.md), übrige Wege aus `SPEC-386` Nr. 2); Probe P6 |
| S12 | `SPEC-386` Nr. 2 | geprüft: jede Verarbeitung nach `SPEC-382` Nr. 5 f) | Zelle W9, W16 |
| S13 | `SPEC-386` Nr. 2 | Konten und Zuordnungen in Zielen: `SPEC-404` | Grund: anderer Vertrag |
| S14 | `SPEC-386` Nr. 2 | Wer zu `actors` gehört | Grund: stellt der Anwendungsfall zusammen (`SPEC-388` Nr. 1 b)); jeder Eintrag zählt (W3) |
| S15 | `SPEC-386` Nr. 2 | Läufe führender Quellen, zeitgesteuerte Übergänge | Grund: Anwendungsfall und Engine |
| S16 | `SPEC-386` Nr. 3 | `P`: Identitäten der Personen vor oder nach der Änderung | Zelle W13, A10 |
| S17 | `SPEC-386` Nr. 3 | darunter verantwortete Dienstidentitäten | Grund: Antwort von `identitiesOfActors` (`SPEC-348` Nr. 7) |
| S18 | `SPEC-386` Nr. 3 | auch eine in derselben Änderung angelegte | Zelle A10 |
| S19 | `SPEC-386` Nr. 3 | ein Urheber zählt nur, soweit er für `i` auslösend ist | Grund: Auswahl der Einträge durch den Anwendungsfall |
| S20 | `SPEC-386` Nr. 3 | Ein Principal ohne zugeordnete Identität hat keine | Zelle W15; Positionen: Spec-Lücke §6 · Träger slice-391 E5 |
| S21 | `SPEC-386` Nr. 4 | Erlaubnis nachher möglich und vorher nicht sicher | Zelle W1, A1, A3, A11 |
| S22 | `SPEC-386` Nr. 4 | Verbot vorher möglich und nachher nicht sicher | Zelle A2, A4, L4 |
| S23 | `SPEC-386` Nr. 4 | Ausnahme für Zustimmende (`SPEC-425` Nr. 3 f)) | Ausnahme · Träger `wave-005-iam` (Zugriffsanfragen) |
| S24 | `SPEC-386` Nr. 4 | beide offen mit gleichem Restausdruck: kein Vorteil | Zelle L2 |
| S25 | `SPEC-386` Nr. 4 | Verglichen nur, wo die Änderung Weg oder Wert ändert, den `r` liest | Zelle A5, A13 |
| S26 | `SPEC-386` Nr. 4 | geänderte Berechtigungsnamen folgen Nr. 7 | Zelle W9 |
| S27 | `SPEC-386` Nr. 4 a) | dreiwertig; `call.*` und `principal.*` offen | Zelle L1, L2, A19 |
| S28 | `SPEC-386` Nr. 4 a) | offene Teile nach den drei Werten | Zelle L1, A11 |
| S29 | `SPEC-386` Nr. 4 a) | fehlende und unbestimmte Werte wie `SPEC-385` Nr. 3 und 4 | Zelle L3, L4; Probe P2 · Träger slice-391 B1 bis B4 |
| S30 | `SPEC-386` Nr. 4 a) | möglich: wahr oder offen; sicher: wahr; beim Verbot auch unbekannt | Zelle L4, A11 |
| S31 | `SPEC-386` Nr. 4 a) | Restausdruck aus `permission`, Weg, `condition`, `target`, allein nach drei Werten vereinfacht | Zelle L1, L2 |
| S32 | `SPEC-386` Nr. 4 a) | gleich nur bei gleichen Operatoren, Werten und Typen, ohne Umformung | Zelle L2; Zahlen: Frage 4 · Träger slice-391 B6 |
| S33 | `SPEC-386` Nr. 4 a) | gleich allein, was in beiden Sichten vorher und nachher gleich ist | Zelle V7, V12, A18 |
| S34 | `SPEC-386` Nr. 4 b) | `subject.*` an `i` geändert: `resource.*`, `target.*` und Weg offen, sofern `permission` zutrifft | Zelle A6 |
| S35 | `SPEC-386` Nr. 4 b) | ein `x` braucht dafür keines | Zelle A6 (ohne Objekt) |
| S36 | `SPEC-386` Nr. 4 b) | bei neu angelegtem `i` war vorher nichts möglich | Zelle A10 |
| S37 | `SPEC-386` Nr. 4 c) | alle nicht beendeten Zuweisungen, auch noch nicht begonnene | Zelle A20 |
| S38 | `SPEC-386` Nr. 4 c) | offene Anfragen `ASSIGN` wie Zuweisungen | Zelle A7 |
| S39 | `SPEC-386` Nr. 4 c) | vorgemerkte Zugriffe und Anfragen auf Zugriffe wie bestehende Beziehungen | Zelle A8, V10 |
| S40 | `SPEC-386` Nr. 4 c) | auch für die vorab bestimmten Werte, ohne Rücksicht auf ihren Zustand | Grund: Vorschau in `blf-engine` und Quelle `PlannedRelationSource` |
| S41 | `SPEC-386` Nr. 4 c) | mit den ruhenden Beziehungen nach `SPEC-385` Nr. 9 | Zelle V7, V12, A18 |
| S42 | `SPEC-386` Nr. 4 d) | geänderter Wert eines Objekts: allein dieses | Zelle A1, A13 |
| S43 | `SPEC-386` Nr. 4 d) | gleiche Enden vorher und nachher: keine Wirkung, keine Objektsuche | Zelle A12 |
| S44 | `SPEC-386` Nr. 4 d) | sonst rückwärts, je `x` aufsteigend nach Typ und Kennung, Abbruch beim ersten Vorteil | Zelle A14 |
| S45 | `SPEC-386` Nr. 4 d) | Weg mit `beneficiary`, `requestedRole`, `requestedTarget` | Ausnahme · Träger `wave-005-iam` ([Roadmap](../in-progress/roadmap.md)) |
| S46 | `SPEC-386` Nr. 4 d) | Weg eines `target`: `x` ist das Ziel, die Quelle offen | Zelle A15 |
| S47 | `SPEC-386` Nr. 4 d) | Aufwand für Unbeteiligte unabhängig von der Zahl der Objekte | Zelle A12 |
| S48 | `SPEC-386` Nr. 4 e) | angelegtes `x` zählt nicht, auch keine angelegte Identität als `x` | Zelle A16 |
| S49 | `SPEC-386` Nr. 4 e) | angelegte Identität aus `P` zählt als `i` | Zelle A10 |
| S50 | `SPEC-386` Nr. 4 e) | aus der Anlage erstmals berechnetes Attribut zählt beim Zurückschreiben als angelegt | Grund: Darstellung im Delta durch den Anwendungsfall der Neuberechnung (Urheber nach Nr. 8 b)); die Anlage selbst ist A16 |
| S51 | `SPEC-386` Nr. 4 e) | gelöschtes Objekt zählt nicht als `x`, auch mit Verbot | Zelle A17 |
| S52 | `SPEC-386` Nr. 4 e) | übrige `x` über entfernte Beziehungen oder berechnete Werte nach d) und f) | Zelle A4, V1 |
| S53 | `SPEC-386` Nr. 4 f) | Befehl bestimmt betroffene berechnete Attribute über `CalculatedValuePreview` und prüft samt Werten | Zelle V1, V2, V3 |
| S54 | `SPEC-386` Nr. 4 f) | Vorfilter, Vorschau und Vergleich teilen die Grenze | Zelle V4, V5 |
| S55 | `SPEC-386` Nr. 4 f) | Vorfilter ohne Objektsuche: `permission`, `subject.*`, Beziehung am Ende des Wegs | Zelle V8, V9, V10, V11, A13 |
| S56 | `SPEC-386` Nr. 4 f) | bestimmt werden die Werte, die eine so mögliche Regel liest | Zelle V1, V9 |
| S57 | `SPEC-386` Nr. 4 f) | daneben die nach `SPEC-404` Nr. 3 | Grund: anderer Vertrag |
| S58 | `SPEC-386` Nr. 4 f) | für gelesene Werte mit ausstehender Neuberechnung gilt g) | Zelle V14; Probe P9 · Träger slice-391 E8 |
| S59 | `SPEC-386` Nr. 4 f) | bei blockiertem Wert ist `baseline` der Stand vorher | Grund: Vorschau (`SPEC-388` Nr. 1 d)) |
| S60 | `SPEC-386` Nr. 4 f) | über der Grenze auch bei Unbeteiligten abgewiesen | Zelle W8 |
| S61 | `SPEC-386` Nr. 4 f) | zu Gunsten: Befehl ohne Zustandsänderung abgewiesen, Lauf unterbleibt | Grund: Anwendungsfall |
| S62 | `SPEC-386` Nr. 4 f) | geschrieben allein von der Neuberechnung | Grund: Engine |
| S63 | `SPEC-386` Nr. 4 f) | scheitert eine Regel im Speicher, zählt der bisherige Wert | Grund: Vorschau |
| S64 | `SPEC-386` Nr. 4 f) | Aktivierung und zeitgesteuerte Übergänge prüft erst die Berechnung | Grund: Engine |
| S65 | `SPEC-386` Nr. 4 f) | eine Zuweisung weist diese Prüfung nicht ab | Ausnahme · Träger `wave-005-iam` (Zuweisungsdeltas im Befehl) |
| S66 | `SPEC-386` Nr. 4 g) | wann eine Neuberechnung aussteht | Grund: Datenhaltung und Vorschau (`pending`) |
| S67 | `SPEC-386` Nr. 4 g) | liest die Prüfung, auch der Vorfilter, einen solchen Wert, bestimmt sie ihn im Speicher; zählt zur Grenze | Zelle V8, V14, V5; Probe P9 · Träger slice-391 E8 |
| S68 | `SPEC-386` Nr. 4 g) | gilt auch für `SPEC-404` Nr. 3 und 10; blockierter Wert nach Nr. 9 | Grund: anderer Vertrag bzw. Vorschau |
| S69 | `SPEC-386` Nr. 5 | zu Gunsten ist `OWN_ADVANTAGE_REJECTED` | Zelle W1 |
| S70 | `SPEC-386` Nr. 5 | mehr als `POLICY_CHANGE_CHECK_EFFORT` ist `POLICY_LIMIT_EXCEEDED` | Zelle W8, W11, V4, V5 |
| S71 | `SPEC-386` Nr. 5 | nicht auswertbares Modell ist `POLICY_UNAVAILABLE` | Zelle V2; Probe P1 · Träger slice-391 E1 |
| S72 | `SPEC-386` Nr. 5 | Abweisung ohne Zustandsänderung, ohne Auftrag, mit Audit | Grund: Anwendungsfall |
| S73 | `SPEC-386` Nr. 5 | direkte Rechte sind Beziehungen | Zelle A3 |
| S74 | `SPEC-386` Nr. 6 | Rechtezähler, Erhöhung, geteilte Sperre, Sperrreihenfolge, Deadlock | Grund: Persistenzadapter und Anwendungsfall |
| S75 | `SPEC-386` Nr. 6 | Sperre vorab aus dem aktiven Modell bestimmt | Zelle T1 |
| S76 | `SPEC-386` Nr. 6 | die Prüfung nimmt den Zähler der Zuordnungen | Zelle W7 |
| S77 | `SPEC-386` Nr. 7 | Namen aus nicht beendeten Zuweisungen, auch noch nicht begonnenen, je Zeitraum | Zelle A20; `AssignmentEndComparisonTest` (noch nicht begonnene Zuweisung) |
| S78 | `SPEC-386` Nr. 7 | ein Name kommt hinzu oder entfällt je Zeitraum | Zelle `AssignmentEndComparisonTest` (Lücke im Zeitraum) |
| S79 | `SPEC-386` Nr. 7 | Hinzukommen: auch offene Anfragen `ASSIGN` | Zelle A7 |
| S80 | `SPEC-386` Nr. 7 | Entfallen: allein Zuweisungen | Zelle W14 |
| S81 | `SPEC-386` Nr. 7 | Zeitraum ab `at`; allein vor `at` weder hinzu noch weg | Zelle `AssignmentEndComparisonTest` (Lücke allein vor dem Zeitpunkt) |
| S82 | `SPEC-386` Nr. 7 a) | Rollenänderung | Ausnahme · Träger `wave-005-iam` (Rollendeltas) |
| S83 | `SPEC-386` Nr. 7 b) | Beenden: Vorteil, wenn ein Name eines Verbots entfällt | Zelle W9, W13 |
| S84 | `SPEC-386` Nr. 7 b) | Verkürzen | Probe P6 · Ausnahme, Träger `wave-005-iam` |
| S85 | `SPEC-386` Nr. 7 b) | erfasste Wege außer `END_ASSIGNMENT` | Ausnahme · Träger `wave-005-iam` |
| S86 | `SPEC-386` Nr. 7 b) | Beenden durch einen Prozess (`END_ASSIGNMENT`) | Zelle W9 |
| S87 | `SPEC-386` Nr. 7 b) | eine Verlängerung verkürzt nicht | Probe P7 · Ausnahme, Träger `wave-005-iam` |
| S88 | `SPEC-388` Nr. 1 | Vertragstabelle, `PORT_NOT_CONFIGURED`, Bindung in der Komposition | Grund: Komposition |
| S89 | `SPEC-388` Nr. 1 | fremder Mandant in Instanz oder Geltungsraum: `ScopeViolation` vor Datenzugriff ohne Kennungen | Zelle W6 |
| S90 | `SPEC-388` Nr. 1 | `TransactionFailed` erreicht den Aufrufer | Zelle W12 |
| S91 | `SPEC-388` Nr. 1 | Listen vollständig | Grund: Quellen |
| S92 | `SPEC-388` Nr. 1 a) | `open` nach dem Rechtezähler und vor dem ersten Lesen | Grund: Aufrufer |
| S93 | `SPEC-388` Nr. 1 a) | `open` bindet die Mandantensicht | Zelle W5, W12 |
| S94 | `SPEC-388` Nr. 1 a) | Handle für genau eine Prüfung in derselben Instanz und Transaktion | Zelle W5 |
| S95 | `SPEC-388` Nr. 1 a) | `check` bindet den Mandanten aus dem Handle, prüft vor dem Schreiben, verbraucht das Handle | Zelle W5, W6 |
| S96 | `SPEC-388` Nr. 1 a) | abweichender Geltungsraum: `ScopeViolation` | Zelle W6 |
| S97 | `SPEC-388` Nr. 1 a) | fremdes oder verbrauchtes Handle: `IllegalArgumentException` vor Datenzugriff ohne Kennungen | Zelle W5 |
| S98 | `SPEC-388` Nr. 1 a) | ein erneuter Versuch eröffnet erneut | Grund: Aufrufer |
| S99 | `SPEC-388` Nr. 1 a) | `Allow` oder `Reject` mit drei Codes | Zelle W1, W8, V2 |
| S100 | `SPEC-388` Nr. 1 a) | `evaluatedActorIndexes`: genau die Positionen mit gelaufener und bestandener Prüfung | Zelle W2, W3; ohne Identität: Spec-Lücke §6 · Träger slice-391 E5 |
| S101 | `SPEC-388` Nr. 1 a) | Vorprüfung, die alle Regeln ausschließt, zählt | Zelle V13 |
| S102 | `SPEC-388` Nr. 1 a) | Eintrag und Position unterscheidbar bei gleicher Person | Zelle W3 |
| S103 | `SPEC-388` Nr. 1 a) | ohne aktives Modell leer | Zelle W4 |
| S104 | `SPEC-388` Nr. 1 a) | gescheiterte Berechnung zählt nicht als bestanden | Zelle V2 |
| S105 | `SPEC-388` Nr. 1 a) | Anwendungsfall verwendet die Positionen | Grund: Anwendungsfall (`SPEC-402` Nr. 9 c)) |
| S106 | `SPEC-388` Nr. 1 a) | fehlende bestehende Referenz in der Mandantensicht: `POLICY_UNAVAILABLE` | Probe P5a, P5b · Träger slice-391 E6 |
| S107 | `SPEC-388` Nr. 1 a) | gleich für unbekannte und allein fremd bekannte Kennung | Probe (Teil von P5) · Träger slice-391 E6; die Welt führt keine Sicht je Mandant |
| S108 | `SPEC-388` Nr. 1 a) | Existenzaussagen trifft der Driving Port | Grund: Anwendungsfall |
| S109 | `SPEC-388` Nr. 1 a) | `open` und `check` schreiben nicht | Grund: Der Wächter erhält allein lesende Verträge und die Sperre (W7); es gibt keinen Schreibweg, den ein Fall beobachten könnte |
| S110 | `SPEC-388` Nr. 1 a) | Änderungen und Audit gehören dem Anwendungsfall | Grund: Anwendungsfall |
| S111 | `SPEC-388` Nr. 1 b) | Überlagerung der Lesesicht; unveränderte Einträge aus ihr | Zelle A1 bis A4 |
| S112 | `SPEC-388` Nr. 1 b) | jede Kennung höchstens einmal; wenigstens eine Seite; Typ und Kennung bleiben | Grund: Vorgabe an den Aufrufer, eine Antwort des Wächters sagt die Stelle nicht zu |
| S113 | `SPEC-388` Nr. 1 b) | fehlender Eintrag bedeutet Anlage bzw. Wegfall | Zelle A3, A4, A16, A17 |
| S114 | `SPEC-388` Nr. 1 b) | Mandant bleibt vorher und nachher | Zelle W6 |
| S115 | `SPEC-388` Nr. 1 b) | Tripel; vorgemerkte Beziehungen; Änderung allein des Ruhens | Zelle A8, A18 |
| S116 | `SPEC-388` Nr. 1 b) | vollständiger Delta-Ausschnitt; Rollen, Zuweisungen, Datensätze | Grund: Aufrufer; Rollen- und Datensatzdeltas Ausnahme · Träger `wave-005-iam` |
| S117 | `SPEC-388` Nr. 1 b) | Zugriffsantrag: Tripel in `planned`, `excludedRequestId` | Ausnahme · Träger `wave-005-iam` |
| S118 | `SPEC-388` Nr. 1 b) | `at` ist der Prüfzeitpunkt | Zelle W9; `AssignmentEndComparisonTest` |
| S119 | `SPEC-388` Nr. 1 b) | `actors`, `exemptAt`, Vorgabe für fehlende Urheber, `accessException` | Grund: Aufrufer; `exemptAt` und `accessException` Ausnahme · Träger `wave-005-iam` |
| S120 | `SPEC-388` Nr. 1 b) | Personen und Identitäten je Eintrag von `identitiesOfActors`, auch neue | Zelle W13, A10 |
| S121 | `SPEC-388` Nr. 1 b) | ohne Identitätsverwaltung keine Personen | Grund: Komposition; der leere Eintrag ist W15 |
| S122 | `SPEC-388` Nr. 1 b) | `context` und Zweig nach `SPEC-402` Nr. 9 | Zelle W9, W16, W1; übrige Kontexte Ausnahme · Träger `wave-005-iam` |
| S123 | `SPEC-388` Nr. 1 b) | Konten und Zuordnungen: `SPEC-404` | Grund: anderer Vertrag |
| S124 | `SPEC-388` Nr. 1 c) | Modellprüfung, jeder Satz | Grund: `PolicyModelCompiler`, slice-330 |
| S125 | `SPEC-388` Nr. 1 d) | einziger Vertrag der Vorschau; Form der Werte; `MissingInput` allein bei fehlender Referenz | Grund: Umsetzung der Vorschau |
| S126 | `SPEC-388` Nr. 1 d) | Aufrufer wählt Attributdefinitionen und Kandidaten | Zelle V1, V9 bis V11, V14; Probe P9 · Träger slice-391 E8 |
| S127 | `SPEC-388` Nr. 1 d) | betroffene Werte, je Schlüssel ein Eintrag, ohne Reihenfolge; `pending` im Vorherstand | Grund: Vorschau |
| S128 | `SPEC-388` Nr. 1 d) | `all` und `withoutDormant` sind die Werte der beiden Sichten | Zelle V6, V7, V12 |
| S129 | `SPEC-388` Nr. 1 d) | ohne erreichte ruhende Beziehung beide Paare gleich; `null`, unbestimmt, blockiert, gescheitert | Grund: Vorschau; V1 und V6 nehmen gleiche Paare als Eingang |
| S130 | `SPEC-388` Nr. 1 d) | `remainingEffort` ist der unverbrauchte Teil der Grenze | Zelle V4 |
| S131 | `SPEC-388` Nr. 1 d) | Verbrauch über Vorschau und übrige Prüfung addiert der Aufrufer | Zelle V5 |
| S132 | `SPEC-388` Nr. 1 d) | `effort` in seinen Grenzen; zweite Auswertung bei ruhender Beziehung | Grund: Vorschau |
| S133 | `SPEC-388` Nr. 1 d) | `LimitExceeded`: der Aufrufer meldet `POLICY_LIMIT_EXCEEDED` | Zelle V3 |
| S134 | `SPEC-388` Nr. 1 d) | `MissingInput`: `POLICY_UNAVAILABLE` | Zelle V2 |
| S135 | `SPEC-388` Nr. 1 d) | die Vorschau schreibt nicht | Grund: Vorschau |
| S136 | `SPEC-385` Nr. 1 | Regel mit `process` passt allein auf die Frage ihres Prozesses | Zelle A9 |
| S137 | `SPEC-385` Nr. 1 | jede Regel vollständig, ohne Abbruch beim ersten Treffer | Grund: Entscheidung; der Vergleich bricht nach `SPEC-386` Nr. 4 d) ab (A14) |
| S138 | `SPEC-385` Nr. 1 | bei `relation.*` gehört `target` zur Regel | Zelle A15 |
| S139 | `SPEC-385` Nr. 3 | ohne Identität, ohne `call`, ohne `principal` | Grund: im Vergleich ist `i` eine Identität, `call.*` und `principal.*` sind offen (`SPEC-386` Nr. 4 a)); der Eintrag ohne Identität ist W15 |
| S140 | `SPEC-385` Nr. 4 | unbekannt bei unbestimmtem Wert | Zelle L3, L4 |
| S141 | `SPEC-385` Nr. 4 | fehlender Wert außerhalb `exists`, `isNull`, `coalesce`, ohne Kurzschluss | Probe P2 · Träger slice-391 B1 |
| S142 | `SPEC-385` Nr. 4 | bei unbekannt trifft eine Erlaubnis nicht zu und ein Verbot zu | Zelle L4 |
| S143 | `SPEC-385` Nr. 6 | jede Beziehung und jeder Knoten zählt | Zelle L6, W8, V4 |
| S144 | `SPEC-385` Nr. 6 | Wertgröße `ENGINE_MAX_VALUE_BYTES` | Ausnahme · Träger slice-391 Frage 1 |
| S145 | `SPEC-385` Nr. 6 | Auswertungsfehler ist `POLICY_UNAVAILABLE` | Probe P1 · Träger slice-391 E1, E3 |
| S146 | `SPEC-385` Nr. 6 | nicht registrierte Kennung im Stand | Grund: Laden des Modells, slice-330 |
| S147 | `SPEC-385` Nr. 6 | nicht lesbare Datenhaltung | Zelle W12; andere Ausnahme: Spec-Lücke §6 · Träger slice-391 E4 |
| S148 | `SPEC-385` Nr. 6 | Dauer über `POLICY_MAX_DURATION` | Grund: `SPEC-386` Nr. 5 nennt für den Vergleich allein die Grenze |
| S149 | `SPEC-385` Nr. 9 | mit allen und ohne die ruhenden Beziehungen | Zelle V7, V12, A18 |
| S150 | `SPEC-389` | Codes `OWN_ADVANTAGE_REJECTED`, `POLICY_LIMIT_EXCEEDED`, `POLICY_UNAVAILABLE` | Zelle W1, W8, V2 |
| S151 | `SPEC-392` | `POLICY_CHANGE_CHECK_EFFORT` ist 100000 | Zelle W11 |
| S152 | `SPEC-172` | Zählung der Knoten und Elemente | Zelle L6 |
| S153 | `SPEC-186` Nr. 3 und 7 | arithmetische Operatoren der Bedingung | Probe P4 · Träger slice-391 B7 |
| S154 | `SPEC-460` Nr. 6 | Ordnung über Zahlen, `TEXT`, `DATETIME`; `eq` über Werte desselben Typs | Zelle L5; `DATE`: Grund, slice-364 |
| S155 | `SPEC-460` Nr. 7 | verglichen wird der Zahlenwert | Probe P3 · Träger slice-391 B5 |
| S156 | `SPEC-460` Nr. 7 a), b) | Ränder, Rundung von `div` | Ausnahme · Träger slice-391 B7, E3 |
| S157 | `SPEC-460` Nr. 7 c) | `precision` und `scale` eines berechneten Werts | Grund: Berechnung, nicht Bedingung |
| S158 | `SPEC-460` Nr. 8 | `eq` und Ordnung nach Codepunkten | Zelle L5 |
| S159 | `SPEC-460` Nr. 8 | Textfunktionen | Grund: slice-364 |
| S160 | `SPEC-460` Nr. 10 c) | `exists`, `isNull`, `coalesce` | Zelle L3 |
| S161 | `SPEC-001` | `DATETIME` ist ein Zeitpunkt in UTC | Zelle L5 |
| S162 | `SPEC-441` Nr. 2 | `TransactionFailed` erreicht den Aufrufer | Zelle W12 |
| S163 | `SPEC-382` Nr. 1 b) | Ausnahme der Sicht bei `decide` ist `POLICY_UNAVAILABLE` | Grund: `decide`; für den Wächter Spec-Lücke §6 · Träger slice-391 E4 |
| S164 | `SPEC-402` Nr. 9 c) | `checked` allein an einem Eintrag mit Identität | Grund: Anwendungsfall; begrenzt die Lücke der Positionen (§6) |
| S165 | `SPEC-539` | Untergrenze `blf-policy` | Grund: Festlegung aus dem Lauf, kein Fall; `make docs-check` hält `untergrenzen.txt` und `SPEC-539` gleich |

Die Tabelle hat 165 Zeilen. Ausgänge nach dem ersten Eintrag der Zeile: 98 Zelle, 49 Grund, 10 Ausnahme mit Träger,
8 Probe mit Träger. In 10 Zeilen mit Zelle trägt ein Teilsatz daneben eine Probe, eine Ausnahme oder eine Spec-Lücke
mit Träger; eine Probe nennen 15 Zeilen. Neu als Zelle aus der
Tabelle: W14 bis W16, A14 bis A20, V12 bis V14, T1 und T2; neu als Probe: P5 bis P9.

**Lauf (2026-12-11).**

- Die Zeilen W12, A7 bis A10 und V9 kamen im Lauf zur Matrix, nachdem die Messung Zweige der Vorprüfung und der
  Identitäten als ungedeckt zeigte; W13, A11, V10, V11 und die leere Liste in L3 nach der ersten Runde der
  Mutationsproben; A12, A13 und „ohne Kennungen“ in W5 und W6 nach dem Code-Review. Ihre Erwartungen stehen in
  derselben Spec-Stelle wie die übrigen Zellen. Nach der Verifikation kamen W14 bis W16, A14 bis A20, V12 bis V14,
  T1 und T2 aus der Satztabelle darunter. Die Matrix hat 59 Zellen.
- Die Sicht der Welt (`GuardFixture`) führt seit der Verifikation die Identitäten, das Dokument und die Einheit der
  Fälle. Ohne sie fehlte in fast jedem Fall eine bestehende Referenz der Änderung in der Mandantensicht, und nach
  `SPEC-388` Nr. 1 a) wäre das Ergebnis `POLICY_UNAVAILABLE`; die Fälle hielten damit das Ist von P5 fest. Alle Fälle
  bleiben mit der vollständigen Sicht grün.
- Fälle, neu unter `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/`: `GuardFixture`
  (Welt mit Sicht, Katalog und Doubles), `RightsChangeGuardTest` (W), `ChangeKindGuardTest` (A), `GuardPreviewTest`
  (V), `MutationConditionReaderTest` (L). Die Zellen W10, L3 (Glied neben einem bestimmten, ohne Kurzschluss), L5
  (ganze Zahl gegen Dezimal) und L7 haben keinen eingecheckten Fall: Sie sind rot gegen das Ist und stehen in §6.
- Proben gegen das Ist, nicht eingecheckt, je rot gelaufen am Stand der Fälle; P5 bis P9 aus der Satztabelle am Stand
  2562f179f, mit der Probeklasse der Verifikation für P5:

| Probe | Zelle | Stand | Erwartet | Ist |
|---|---|---|---|---|
| P1 | W10 | `gt` mit Text aus der Sicht gegen ganze Zahl | `Reject(POLICY_UNAVAILABLE)` | `ClassCastException` verlässt `check` |
| P2a | L3 | `and(false, eq(fehlend, …))` | unbekannt | falsch |
| P2b | L3 | `or(true, eq(fehlend, …))` | unbekannt | wahr |
| P2c | L3, L4 | Verbot `and(name == "x", rank == 1)`, `name` „y“, `rank` fehlt, dann 2 | `OWN_ADVANTAGE_REJECTED` | `Allow` |
| P3a | L5 | `eq(1, 1.0)` | wahr | falsch |
| P3b | L5 | `lt(1, 1.5)` | wahr | `ClassCastException` |
| P3c | L5, W10 | Bedingung `score < 1.5` im Wächter | Ergebnis nach `SPEC-386` | `ClassCastException` verlässt `check` |
| P4 | L7 | `add(score, 1)` in einer Bedingung | ausgewertet | `Reject(POLICY_UNAVAILABLE)` |
| P5a | S106 | neue Relation `identity_unit` von der eigenen Identität auf eine Einheit, die die Sicht nicht führt | `Reject(POLICY_UNAVAILABLE)` | `Allow({0})` |
| P5b | S106 | Änderung eines Dokuments, das in der Sicht fehlt, mit Weg zur eigenen Identität | `Reject(POLICY_UNAVAILABLE)` | `Allow({0})` |
| P6 | S84 | Verkürzen einer Zuweisung (Verarbeitung), Name eines Verbots entfällt ab dem neuen Ende | `OWN_ADVANTAGE_REJECTED` | `Reject(POLICY_UNAVAILABLE)` |
| P7 | S87 | Verlängern einer Zuweisung mit dem Namen eines Verbots | `Allow` | `Reject(POLICY_UNAVAILABLE)` |
| P8 | S4 | `activeReadReferences` über eine Bedingung mit `subject.department` | `identity` nennt `department` | leere Abbildung |
| P9 | S58 | Relation hinzu, Regel liest `score` des erreichten Dokuments | `score` des Dokuments in `pendingCandidates` | fehlt |

- Abdeckung nach `make gates` auf 94d306f4c: `blf-policy` 1136 von 1208 Zeilen (94,0 %), Zweige 81,1 %. Die
  Untergrenze steigt nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7
  von 75 auf 90, in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie. Auf
  fcb4c7dae, mit den Fällen der zweiten Runde: 1138 von 1208 Zeilen (94,2 %), Zweige 82,1 %; `make gates` grün, die
  Stempel liegen in ba2a5c9c1.
- Durchstiche: Der Diff ändert Dateien außerhalb von `docs/`, `spec/`, `stempel/` und Markdown (Testquellen von
  `blf-policy`, `tools/repo/coverage/untergrenzen.txt`), also gilt der Pflichtlauf nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). Die Referenzanwendung
  hängt allein an `:blf-policy` main (`implementation(project(":blf-policy"))`), keine ihrer Quellen liest die
  Testquellen; die Ausnahme der ADR nennt diesen Fall nicht. Beleg ist der Lauf auf f0d73f4e6, dem Stand nach dem
  Merge von `main`: `make durchstich` (`durchstichTest` 434 Fälle), `make durchstich-keycloak` (`keycloakTest` 13) und
  `make durchstich-ganzer-weg` (`ganzerWegTest` 1 Fall), je Exit 0.
- Mutationsproben in einem Wegwerf-Arbeitsbaum neben dem Repo auf 94d306f4c, je Probe `:blf-policy:test`; Runde 2
  mit den Fällen W13, A11, V10, V11 und der leeren Liste in L3 für die Proben, die Runde 1 überlebten.
  `ModelRightsChangeGuard` ist G, `MutationModelComparison` C, `MutationConditionReader` R.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| M1 | G | Codes von `MissingInput` und `LimitExceeded` vertauscht | rot: V2, V3 |
| M2 | G | `effort` der Vorschau nicht gebucht | rot: V5 |
| M3 | G | Vorschau übersprungen | rot: V1, V2, V3, V8 |
| M4 | C | `all` und `withoutDormant` vertauscht | rot: V7 |
| M5 | G | Vorschau erhält die volle Grenze statt des Rests | rot: V4, W11 |
| M6, M7, M8 | G | Prüfung des Handles: Besitzer, Transaktion, zweite Nutzung je allein entfernt | rot: W5 |
| M9 | G | Mandant allein vorher im Delta geprüft | rot: W6 |
| M10, M11 | G | Prüfung des Geltungsraums in `check` bzw. `open` entfernt | rot: W6 |
| M12 | G | Sperre in `open` entfernt | rot: W7 |
| M13 | G | Abweisung der Kontexte außer `COMMAND` und `RECALCULATION_WRITE` entfernt | grün, Ausnahme oben (Kontexte) |
| M14 | G | Weg für beendete Zuweisungen nie gewählt | rot: W9 |
| M15 | G | ohne Modell eine Position statt leerer Menge | rot: W4 |
| M16, M17, M18 | G | Vorprüfung: Berechtigungsname, Wegende, `subject.*` je durch wahr ersetzt | rot: V9 |
| M19, M20 | G | `process` bzw. Regel ohne Berechtigungsnamen nicht beachtet | rot: A9; A2, L2 |
| M21, M22 | G | Anfrage `ASSIGN` bzw. vorgemerkter Zugriff nicht gezählt | rot: A7; A8 |
| M23 | G | vorgemerkter Zugriff im Wegende der Vorprüfung nicht gezählt | Runde 1 grün, Runde 2 rot: V10 |
| M24 | C | gleicher Restausdruck zählt als Änderung | rot: L2 |
| M25 | G | Identität außerhalb von `P` beim Beenden mitgeprüft | rot: W9 |
| M26 | G | Grenze um eins verschoben (`<=`) | rot: V4 |
| M27 | G | `POLICY_CHANGE_CHECK_EFFORT` 100001 | rot: W11 |
| M28 | G | `Allow` mit allen Positionen statt der geprüften | grün, Spec-Lücke in §6 |
| M29 | C | `false` in `combine` nicht absorbierend | Runde 1 grün, Runde 2 rot: A11 |
| M30 | C | Wurzeln eines Wegs auch bei gleichem Treffer vorher und nachher | Runden 1 und 2 grün, Runde 3 rot: A12 |
| M31 | C | Verbot vorher sicher statt möglich | rot: L2 |
| M32 | C | Erlaubnis nachher sicher statt möglich | Runde 1 grün, Runde 2 rot: A11 |
| M33 | G | Bedingung des Ziels in der Vorprüfung nicht gelesen | Runde 1 grün, Runde 2 rot: V11 |
| M34 | G | berechnete `subject.*` in der Vorprüfung bestimmt | rot: V8 |
| M35 | G | `P` beim Beenden allein nachher | Runde 1 grün, Runde 2 rot: W13 |
| M36 | G | Identitäten allein vorher | rot: A10 |
| R1 | R | `false and offen` ohne Absorption | rot: L1, V9 |
| R2 | R | unbekannt im Verbot nicht sicher | rot: L4 |
| R3 | R | offen nicht möglich | rot: L2 |
| R4 | R | unbestimmter Wert nicht weitergegeben | rot: L3 |
| R5 | R | `containsItem` ohne Schritt je Element | rot: L6 |
| R6 | R | Dezimalzahlen mit `==` statt `compareTo` | grün, äquivalent: `ObjectValue.Decimal` normalisiert den Wert |
| R7 | R | Text nach UTF-16-Einheiten | rot: L5 |
| R8 | R | Knoten ohne Schritt | rot: V4, L6, W8 |
| R9 | R | `and` aus lauter wahr nicht im Kurzschluss | grün, äquivalent: die Auswertung danach liefert denselben Wert |
| R10, R11 | R | `le` und `ge` ohne Gleichheit | rot: L5 |
| R12 | R | `exists` über eine leere Liste wahr | Runde 1 grün, Runde 2 rot: L3 |
| M37 | G | Vorprüfung zählt die Beziehungen an der Identität einzeln statt über `count` | Runde 3 rot: A13 |
| M38 | G | Ausnahme eines fremden Handles nennt den Mandanten | Runden 3 und 4 rot: W5 |
| M40 | G | Ausnahme eines Handles fremder Umsetzung nennt den `principalId` des ersten Handelnden | Runde 4 rot: W5 |
| M41 | G | Ausnahme eines fremden oder verbrauchten Handles nennt den Issuer | Runde 4 rot: W5 |
| M42 | G | Ausnahme eines fremden oder verbrauchten Handles nennt den Typ des Objekts im Delta | Runde 4 rot: W5 |
| M39 | C | jedes Objekt am Weg der Identität verglichen, nicht allein das geänderte | Runde 3 rot: A12, A13 |
| G8 | C | Vergleich allein in der Sicht mit allen Beziehungen (`listOf(true)`) | Runde 5 rot: V12, A18 |
| G9 | C | `x` absteigend statt aufsteigend nach Kennung | Runde 5 rot: A14 |
| G10 | C | kein Abbruch beim ersten Vorteil, Abweisung nach dem letzten `x` | Runde 5 rot: A14 |
| G11 | C | Weg eines `target` nicht verfolgt | Runde 5 rot: A15 |
| G12 | C | geändertes Objekt nicht als Ziel verglichen | Runde 5 rot: A15 |
| G13 | C | angelegtes Objekt zählt als `x` | Runde 5 rot: A16; Runde 5b rot allein mit dem Teil der angelegten Identität |
| G14 | C | gelöschtes Objekt zählt als `x` | Runde 5 rot: A17 |
| G15 | C | `principal.*` nicht offen | Runde 5 rot: A19 |
| G16 | G | noch nicht begonnene Zuweisung verleiht keinen Namen | Runde 5 rot: A20 |
| G17 | G | offene Anfrage hält beim Beenden den Namen | Runde 5 rot: W14 |
| G18 | G | Eintrag ohne Identität erhält die Identität des `ActorRecord` | Runde 5 rot: W15 |
| G19 | G | `RECALCULATION_WRITE` mit `POLICY_UNAVAILABLE` abgewiesen | Runde 5 rot: W16 |
| G20 | G | Position allein mit einer Regel nach der Vorprüfung | Runde 5 rot: V13 |
| G21 | G | Kandidaten leer | Runde 5 rot: V14 |
| G22 | T | `mutationModel` ohne Relationsarten des Wegs eines Ziels | Runde 5 rot: T1 |
| G23, G24 | T | `mutationModel` ohne `subject.*` bzw. ohne `target.*` | Runde 5 rot: T1 |
| G25 | T | `activeReadReferences` ohne `resource.*` | Runde 5 rot: T2 |
| G26, G27 | T | Prüfung des Geltungsraums in `mutationModel` bzw. `activeReadReferences` entfernt | Runde 5 rot: T1; G27 Runde 5 grün, Runde 5b rot: T2 |

- Runde 3 nach dem Code-Review auf 4c5c8faf1, in einem neuen Wegwerf-Arbeitsbaum, danach entfernt. Die Klasse
  „Aufwand unabhängig von der Zahl der Objekte“ ist an jeder Zusage der Matrix zum Aufwand geprüft: `SPEC-386`
  Nr. 4 d) (gleiche Enden, A12; allein das geänderte Objekt, A13) und Nr. 4 f) (Vorprüfung ohne Objektsuche, A13).
  W8, W11, V4, V5 und L6 halten Grenze und Zählung je Knoten und Element an festen Ständen; eine Zusage, die den
  Aufwand von der Zahl der Objekte löst, tragen sie nicht.
- Runde 5 nach der Verifikation auf 8b44ffd07, in einem neuen Wegwerf-Arbeitsbaum: alle Proben M1 bis M42, R1 bis
  R12 erneut, weil die Sicht der Welt jetzt jede Referenz führt, und G8 bis G27 für die neuen Zellen;
  `TenantModelPolicy` ist T. M13, M28, R6 und R9 bleiben grün mit dem Ausgang von oben, jede andere ist rot. Runde 5b
  auf 2562f179f wiederholt G13 und G27 nach der Ergänzung von A16 und T2; G13 ist auch allein mit dem Teil der
  angelegten Identität rot (Teil des Dokuments entfernt). Der Arbeitsbaum ist danach entfernt.
- Runde 4 nach der Nachschau auf 94b7e7725, in einem neuen Wegwerf-Arbeitsbaum, danach entfernt: `withoutIds` prüft
  in W5 und W6 jede Kennung der Eingabe von `open` und `check` (Mandanten, Issuer, `principalId`, Identität und
  Person der Handelnden, Kennung, Typ und Mandant der Objekte, Art und Enden der Relationen) und die Form einer UUID.
  `ScopeViolation` hat einen festen Text; eine Kennung kann allein die `IllegalArgumentException` tragen, deshalb
  zielen M38 und M40 bis M42 auf sie.
- Dateien seit dem Beleg der Durchstiche f0d73f4e6 (`git diff --name-only f0d73f4e6 HEAD`): unter
  `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/` `ChangeKindGuardTest.kt`,
  `GuardFixture.kt`, `GuardPreviewTest.kt`, `RightsChangeGuardTest.kt` und `RightsRelevanceTest.kt`; dieser Plan, der
  Plan slice-391 in `open/` und der Bericht `2026-12-11-slice-331-verifikation.md`; unter `stempel/` Stempel und
  Messdateien von `blf-policy` und der Referenzanwendung. Außerhalb der Testquellen von `blf-policy` sind das allein
  Markdown und `stempel/`; der Beleg der Durchstiche bleibt der Lauf auf f0d73f4e6.
- Abdeckung nach `make gates` auf 19ba36805: `blf-policy` 1155 von 1208 Zeilen (95,6 %), Zweige 83,4 %.
  `make coverage-check` meldet den Hinweis, nach der Regel wäre die Untergrenze 95; sie bleibt in diesem Stand 90,
  weil die Änderung von `tools/repo/coverage/untergrenzen.txt` den Beleg der Durchstiche nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) aufhöbe. Die Anhebung gehört
  zur Closure (Verifikation A-4).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) liegt
in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-330](../done/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) liegt in `done/`; kein
anderer Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-073,
slice-321 bis slice-325), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für `blf-policy` mindestens 80 % der
Zeilen oder §7 nennt die Spec-Lücke, die es verhindert, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen. **Ausgang: entfallen** — `blf-policy` 95,6 % (1155 von 1208).
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. **Ausgang: eingetreten** — die drei Befunde darunter, je mit Träger.
- **Befund aus dem Lauf (Klasse: Auswertung der Ausdrücke im Änderungsvergleich).** `MutationConditionReader` und der
  Wächter weichen an vier Zellen der Matrix vom Wortlaut ab (Proben P1 bis P4 in §3):
  - W10: Ein Typfehler aus einem Wert der Sicht verlässt `check` als `ClassCastException`, statt
    `POLICY_UNAVAILABLE` (`SPEC-385` Nr. 6, `SPEC-386` Nr. 5); der Wächter fängt allein `BlfException`.
  - L3: `and` und `or` werten mit Kurzschluss; `SPEC-385` Nr. 4 zählt jeden genannten Wert, und `SPEC-386` Nr. 4 a)
    verweist für fehlende Werte dorthin. Folge an einem Verbot (P2c): Ein Verbot, das vorher nach der Spezifikation
    unbekannt und damit sicher ist, gilt vorher als falsch; der Wegfall wird nicht als Vorteil erkannt.
  - L5: Eine ganze Zahl gegen eine Dezimalzahl ist ungleich bzw. `ClassCastException`; `SPEC-460` Nr. 7 vergleicht
    den Zahlenwert.
  - L7: Ein arithmetischer Operator, den das Modell zulässt (`SPEC-186` Nr. 3 und 7), ist `POLICY_UNAVAILABLE` statt
    ausgewertet nach `SPEC-460` Nr. 7.

  Kein Fall schreibt das Ist fest. Träger:
  [slice-391](../in-progress/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md). Er trägt die
  ganze Klasse, je Zelle mit Fall und Mutation. Die Änderung ist Hauptcode und gehört nicht in diesen Slice (§1).
  **Ausgang: eingetreten**, Folge-Slice slice-391.
- **Befund aus der Verifikation und der Satztabelle (Klasse: Teilsatz einer Zusage ohne Zelle).** Drei Teilsätze des
  Vertrags weichen ab (Proben in §3), keiner hat einen eingecheckten Fall:
  - P5 (V-1): Eine fehlende bestehende Referenz in der Mandantensicht ergibt `Allow` statt `POLICY_UNAVAILABLE`
    (`SPEC-388` Nr. 1 a)).
  - P8: `activeReadReferences` nennt die als `subject.*` und `target.*` gelesenen Attribute nicht (`SPEC-386` Nr. 1).
    `mutationModel` und der Teil `resource.*` von `activeReadReferences` haben die Fälle T1 und T2 (V-3).
  - P9: Die Kandidaten der Vorschau fehlen für ein `x`, das der Vergleich über eine geänderte Beziehung erreicht
    (`SPEC-386` Nr. 4 g), `SPEC-388` Nr. 1 d)).

  Träger: slice-391, Zellen E6 bis E8 mit Mutationen K12 bis K14 und dem Ausgang der Bedrohung in seinem §1.
  Verkürzen und Verlängern einer Zuweisung (P6, P7) weist der Wächter mit `POLICY_UNAVAILABLE` ab; sie gehören zur
  Ausnahme der Zuweisungsdeltas in §3, Träger `wave-005-iam`. **Ausgang: eingetreten**, Folge-Slice slice-391 (P5, P8,
  P9) und Zeile `wave-005-iam` der Roadmap (P6, P7).
- **Spec-Lücken aus dem Lauf, ohne Fall.**
  - Positionen ohne Identität (Probe M28): `SPEC-388` Nr. 1 a) nennt die Positionen, „für deren Einträge die
    Rechteprüfung … tatsächlich lief und bestand“. Ob sie für einen Eintrag ohne zugeordnete Identität lief, sagt der
    Wortlaut nicht; das Ist lässt die Position weg. Kein Fall schreibt das fest. Die Folge ist begrenzt: `checked`
    setzt der Anwendungsfall nach `SPEC-402` Nr. 9 c) allein an einem Eintrag, der eine Identität trägt; eine Position
    ohne Identität in `Allow` setzt dort also nichts.
  - Ausnahme des Adapters im Wächter: Für `decide` macht `SPEC-382` Nr. 1 b) aus einer Ausnahme beim Lesen durch die
    Sicht `POLICY_UNAVAILABLE`; für `RightsChangeGuard.check` nennt `SPEC-388` allein `TransactionFailed` (W12) und
    `ScopeViolation`. Das Ist lässt jede andere Ausnahme durch.
  - Träger beider: slice-391, als Fragen 2 und 3 seines Architect-Durchgangs; die Festlegung steht danach in
    `SPEC-388`. Die Ausnahme des Adapters gehört dorthin, weil die Abweichung W10 genau die Fangstelle in `check`
    ändert und ohne Festlegung still mitentschiede. Die Positionen ohne Identität sind ein Vertragsschnitt ohne eigene
    Zusage und mit kleinem Diff am selben Vertrag in derselben Welle; ein eigener Träger lohnt nicht.
  - **Ausgang: eingetreten**, Folge-Slice slice-391, Fragen 2 und 3.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Fünf Testdateien und `GuardFixture` belegen Wächter, Vergleich und Vorschau ohne Hauptcode
  und ohne Testnaht. `blf-policy` steigt auf 95,6 % (1155 von 1208 Zeilen). Die Untergrenze steigt nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 auf 95, in
  `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie (Auflage A-4).
- **Was ging anders als geplant:** Code-Review, Nachschau und Verifikation fanden dieselbe Klasse „Teilsatz einer
  Zusage ohne Zelle“ (F-5, N-3, V-1, V-2). Die Matrix nannte die Stände, nicht jeden Satz der zitierten Stellen. Erst
  die Satztabelle in §3 schloss die Klasse. Zudem legte `GuardFixture` bestehende Referenzen nicht in der Sicht an; die
  Fälle wurden so nur grün, weil der Wächter eine fehlende Referenz zulässt (P5). Die Testwelt hielt das falsche Ist
  fest, bis die Fixture die Referenzen anlegte.
- **Gate-Beleg:** `make gates` Exit 0 auf dem Closure-Stand, mit den Stempeln dieses Laufs committet; `coverage-check`
  meldet für `blf-policy` keinen Hinweis auf eine höhere Untergrenze.
- **Durchstiche:** nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) auf
  `f0d73f4e6`: `make durchstich` 434, `make durchstich-keycloak` 13, `make durchstich-ganzer-weg` 1 Fall, je Exit 0.
  Bis zum Closure-Stand ändern sich (`git diff --name-only f0d73f4e6`) fünf Testquellen unter
  `blf/core/blf-policy/src/test/`, `spec/specification.md` (`SPEC-539`, Historie),
  `tools/repo/coverage/untergrenzen.txt`, `.claude/agents/planner.md`, Planungs- und Review-Dokumente unter `docs/`
  und `stempel/`. `untergrenzen.txt` liest allein `tools/repo/coverage-check.sh`, keine Quelle der Durchstiche; der
  Beleg gilt deshalb weiter.
- **Reiner Test-Slice:** Start ist `019cbc10f`, der Anspruchs-Commit auf `main`. Der Merge `09c08d7da` brachte `main`
  bis `43e260450` mit (`Ed25519PublicPoint.kt`, `TenantAllowlistTest.kt` und Zeilen der Spezifikation aus slice-357).
  Der Anteil dieses Slice ist `git diff --stat 43e260450 HEAD -- . ':!docs' ':!stempel'` auf dem Closure-Commit:
  sechs Testdateien unter `blf/core/blf-policy/src/test/` (1465 Zeilen hinzu), `spec/specification.md` (`SPEC-539`,
  zwei Zeilen der Historie), `tools/repo/coverage/untergrenzen.txt` und `.claude/agents/planner.md` (Lerneintrag).
  Kein `src/main/` dieses Slice; Testnähte gibt es keine.
- **Doku-Update:** entfällt, kein öffentlicher Vertrag berührt.
- **Review:** [Code](../../../reviews/2026-12-11-slice-331-code.md) ·
  [Nachschau](../../../reviews/2026-12-11-slice-331-nachschau.md).
- **Verifikation:** [Verifikation](../../../reviews/2026-12-11-slice-331-verifikation.md) ·
  [Nachverifikation](../../../reviews/2026-12-11-slice-331-nachverifikation.md), bestanden; A-4 und A-6 erfüllt in
  dieser Notiz, NV-1 in der Zeile `wave-005-iam` der Roadmap („Verkürzen und Verlängern einer Zuweisung“).
- **Träger:** [slice-391](../in-progress/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md)
  für W10, L3, L5, L7 (F-1), P5 (V-1, Bedrohung an
  [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)), P8, P9 und die beiden Spec-Lücken;
  `wave-005-iam` für P6 und P7. V-3: `mutationModel` und `activeReadReferences` haben die Fälle T1 und T2, der Rest ist
  P8.
- **Steering-Loop-Eintrag (geschärfte Regel, verkörpert):** Neben der Matrix verlangt die DoD eines Test-Slice eine
  Satztabelle: jeder Satz der zitierten Spec-Stellen mit Ausgang (F-5, N-3, V-1, V-2).
  — liegt in `.claude/agents/planner.md` „In diesem Repo“ · seit slice-331.
- **Beobachtungs-Register:** `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (F-5, N-3, V-1, V-2;
  [Beleg](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-331.md); 2×) ·
  `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (Fixture ohne bestehende Referenzen, V-1;
  [Beleg](../observations/BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest/evidence/slice-331.md); verkörpert) ·
  `BEO-ALL/tragende-stelle-ohne-fall` (F-2, V-2;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-331.md); verkörpert) ·
  `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (F-3, N-4;
  [Beleg](../observations/BEO-ALL/rang-zeiger-traegt-aussage-nicht/evidence/slice-331.md);
  5×, wartet auf die Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md)). Keine neue Beobachtung;
  F-1 und N-2 sind Befunde am Hauptcode mit Träger slice-391, N-1, N-5, N-6 und NV-1 zeigen keine Klasse über den
  Befund hinaus.
- **Risiken aus §6:** eines entfallen (80 %), die übrigen eingetreten mit Träger slice-391 bzw. `wave-005-iam`,
  siehe §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
