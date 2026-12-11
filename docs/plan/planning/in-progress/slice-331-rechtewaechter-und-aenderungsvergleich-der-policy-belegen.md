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

- [ ] Wächter: `ModelRightsChangeGuard` hat Fälle zu `SPEC-386` und
      [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md): Änderung zu eigenen Gunsten abgewiesen, dieselbe
      Änderung durch einen Dritten zugelassen, Aufwandsgrenze nach `SPEC-386` Nr. 5.
- [ ] Vergleich: `MutationModelComparison` und `MutationConditionReader` haben Fälle zu jeder rechterelevanten Art der
      Änderung (Attribut, Relation hinzu, Relation weg) mit Fehlercode nach `SPEC-389`.
- [ ] Vorschau im Wächter (aus slice-326 §6, Review F-5), Erwartungen aus `SPEC-388` Nr. 1 d) und `SPEC-386` Nr. 4
      und 5, je Zelle ein Fall: Ergebnis der Vorschau `Values`, `MissingInput` und `LimitExceeded` — `MissingInput`
      ergibt `POLICY_UNAVAILABLE`, `LimitExceeded` ergibt `POLICY_LIMIT_EXCEEDED`; der gemeldete `effort` geht in das
      Budget der Prüfung ein, `remainingEffort` ist der unverbrauchte Rest, und die Summe genau an der Grenze und eins
      darüber ist je ein Fall; `MutationModelComparison` wählt `all` und `withoutDormant` richtig, mit und ohne
      erreichte ruhende Beziehung, wobei sich beide Sichten im Ergebnis unterscheiden. Die Proben M3 des Code-Reviews
      von slice-326 (Fehlerkennungen vertauscht), Aufwand nicht verbucht, Vorschau übersprungen und Sichten vertauscht
      sind rot.
- [ ] Untergrenze: Die Zeilen von `blf-policy` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
      `blf-policy` liegt bei mindestens 80 % und Untergrenze 80, oder §7 nennt die Spec-Lücke mit Träger, die es
      verhindert.
- [ ] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-policy/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein
      die Testnähte aus §3.
- [ ] `make gates` grün. Die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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

- V4 und V5 messen den Verbrauch vor der Vorschau aus `remainingEffort` und den der ganzen Prüfung als kleinste Grenze,
  bei der sie mit `effort` null besteht; dass `effort` ihn um genau seinen Wert erhöht, folgt aus der Spezifikation.
  Kein Fall nennt eine Schrittzahl des Ist: Die Spezifikation zählt Beziehungen und Ausdrucksknoten, legt aber nicht
  fest, ob die Sicht ohne ruhende Beziehungen ohne erreichte ruhende Beziehung erneut zählt.
- Ausnahmen ohne Fall: Die Kontexte `PROCESS_REQUEST_DECISION` und `CONFIRM_UNDETERMINED` sowie Rollen-, Zuweisungs-
  und Datensatzdeltas im unmittelbaren Befehl weist der Wächter mit `POLICY_UNAVAILABLE` ab; die Wege nach `SPEC-386`
  Nr. 2 außerhalb von `ObjectCommandPort` trägt die Zeile `wave-005-iam` der
  [Roadmap](roadmap.md). Kein Fall schreibt die Abweisung fest.
- Testnähte: keine. Kein Hauptcode ändert sich.

**Lauf (2026-12-11).**

- Die Zeilen W12, A7 bis A10 und V9 kamen im Lauf zur Matrix, nachdem die Messung Zweige der Vorprüfung und der
  Identitäten als ungedeckt zeigte; W13, A11, V10, V11 und die leere Liste in L3 nach der ersten Runde der
  Mutationsproben; A12, A13 und „ohne Kennungen“ in W5 und W6 nach dem Code-Review. Ihre Erwartungen stehen in
  derselben Spec-Stelle wie die übrigen Zellen. Die Matrix hat 44 Zellen.
- Fälle, neu unter `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/`: `GuardFixture`
  (Welt mit Sicht, Katalog und Doubles), `RightsChangeGuardTest` (W), `ChangeKindGuardTest` (A), `GuardPreviewTest`
  (V), `MutationConditionReaderTest` (L). Die Zellen W10, L3 (Glied neben einem bestimmten, ohne Kurzschluss), L5
  (ganze Zahl gegen Dezimal) und L7 haben keinen eingecheckten Fall: Sie sind rot gegen das Ist und stehen in §6.
- Proben gegen das Ist, nicht eingecheckt, je rot gelaufen am Stand der Fälle:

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

- Abdeckung nach `make gates` auf 94d306f4c: `blf-policy` 1136 von 1208 Zeilen (94,0 %), Zweige 81,1 %. Die
  Untergrenze steigt nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7
  von 75 auf 90, in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie. Auf
  fcb4c7dae, mit den Fällen der zweiten Runde: 1138 von 1208 Zeilen (94,2 %), Zweige 82,1 %; `make gates` grün, die
  Stempel liegen in ba2a5c9c1.
- Durchstiche: Der Diff ändert Dateien außerhalb von `docs/`, `spec/`, `stempel/` und Markdown (Testquellen von
  `blf-policy`, `tools/repo/coverage/untergrenzen.txt`), also gilt der Pflichtlauf nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). Die Referenzanwendung
  hängt allein an `:blf-policy` main (`implementation(project(":blf-policy"))`), keine ihrer Quellen liest die
  Testquellen; die Ausnahme der ADR nennt diesen Fall nicht, deshalb liefen alle drei einmal auf ba2a5c9c1:
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`, je Exit 0.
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

- Runde 3 nach dem Code-Review auf 4c5c8faf1, in einem neuen Wegwerf-Arbeitsbaum, danach entfernt. Die Klasse
  „Aufwand unabhängig von der Zahl der Objekte“ ist an jeder Zusage der Matrix zum Aufwand geprüft: `SPEC-386`
  Nr. 4 d) (gleiche Enden, A12; allein das geänderte Objekt, A13) und Nr. 4 f) (Vorprüfung ohne Objektsuche, A13).
  W8, W11, V4, V5 und L6 halten Grenze und Zählung je Knoten und Element an festen Ständen; eine Zusage, die den
  Aufwand von der Zahl der Objekte löst, tragen sie nicht.
- Runde 4 nach der Nachschau auf 94b7e7725, in einem neuen Wegwerf-Arbeitsbaum, danach entfernt: `withoutIds` prüft
  in W5 und W6 jede Kennung der Eingabe von `open` und `check` (Mandanten, Issuer, `principalId`, Identität und
  Person der Handelnden, Kennung, Typ und Mandant der Objekte, Art und Enden der Relationen) und die Form einer UUID.
  `ScopeViolation` hat einen festen Text; eine Kennung kann allein die `IllegalArgumentException` tragen, deshalb
  zielen M38 und M40 bis M42 auf sie.
- Dateien seit fb2070f19, Endstand: unter `blf/core/blf-policy/src/test/` `ChangeKindGuardTest.kt`,
  `MutationConditionReaderTest.kt` und `RightsChangeGuardTest.kt`; dieser Plan; die Pläne slice-364, slice-365,
  slice-366, slice-375, slice-378 und slice-391 in `open/` und `wave-004-kern.md`; die Review-Berichte
  `2026-12-11-slice-331-code.md` und `2026-12-11-slice-331-nachschau.md`; unter `stempel/` Stempel und Messdateien
  von `blf-policy` und der Referenzanwendung. Außerhalb der Testquellen sind das allein Markdown und `stempel/`, die
  Durchstiche laufen deshalb nicht neu; ihr Beleg auf ba2a5c9c1 bleibt.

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
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.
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
  [slice-391](../open/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md). Er trägt die ganze
  Klasse, je Zelle mit Fall und Mutation. Die Änderung ist Hauptcode und gehört nicht in diesen Slice (§1).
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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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
