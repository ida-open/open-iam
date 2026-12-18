# Slice slice-391: Auswertung der Bedingungen im Änderungsvergleich angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 1, 4 a), 4 g) und 5 · `SPEC-385` Nr. 4 und 6 · `SPEC-460` Nr. 7 ·
`SPEC-186` Nr. 3 und 7 · `SPEC-388` Nr. 1 a) und d).

**Verantwortlich:** Claude (Zweig `slice-391`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet eine Bedingung im Vorher-/Nachher-Vergleich nach
denselben Regeln aus wie die Entscheidung: fehlende und unbestimmte Werte ohne Kurzschluss (`SPEC-385` Nr. 4, über
`SPEC-386` Nr. 4 a)), Zahlen nach ihrem Zahlenwert und die arithmetischen Operatoren nach `SPEC-460` Nr. 7, ein
Typfehler als `POLICY_UNAVAILABLE` (`SPEC-385` Nr. 6, `SPEC-386` Nr. 5). Eine eigene Änderung, die ein Verbot
aufhebt, das vorher unbekannt und damit sicher war, wird als Vorteil abgewiesen.

**Herkunft:**
[slice-331](../done/wave-011-testabdeckung/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md) §6,
[Code-Review](wave-011-testabdeckung/archive.zip) F-1 (HIGH). `MutationConditionReader` weicht an vier
Gliedern von `ModelEvaluation` und vom Wortlaut ab; die Proben P1 bis P4 aus slice-331 §3 liefen rot gegen das Ist:

- **L3:** `and` und `or` werten mit Kurzschluss, gegen `SPEC-385` Nr. 4. P2c: Verbot `and(eq(name, "x"),
  eq(rank, 1))`, `name` „y“, `rank` fehlt, dann 2 — Ergebnis `Allow` statt `OWN_ADVANTAGE_REJECTED`.
- **L5:** Eine ganze Zahl gegen eine Dezimalzahl ist ungleich bzw. `ClassCastException`, gegen `SPEC-460` Nr. 7 (P3a,
  P3b, P3c).
- **L7:** `add` ergibt `POLICY_UNAVAILABLE`, gegen `SPEC-186` Nr. 3 und 7 und `SPEC-460` Nr. 7 (P4).
- **W10:** Ein Typfehler verlässt `check` als `ClassCastException`, gegen `SPEC-385` Nr. 6 und `SPEC-386` Nr. 5 (P1);
  `check` fängt allein `BlfException`.

Dazu aus der [Verifikation](wave-011-testabdeckung/archive.zip) V-1 und der Satztabelle in
slice-331 §3 drei Teilsätze des Vertrags `RightsChangeGuard`, deren Proben rot liefen:

- **P5:** Fehlt eine für die Änderung erforderliche, bereits bestehende Referenz in der Mandantensicht, ist das Ergebnis
  `Allow` statt `Reject(POLICY_UNAVAILABLE)` (`SPEC-388` Nr. 1 a)): eine neue Relation `identity_unit` auf eine
  Einheit, die die Sicht nicht führt (P5a), und die Änderung eines Dokuments, das in der Sicht fehlt, mit Weg zur
  eigenen Identität (P5b). `validateScope` prüft Mandant und Kennung, nicht das Vorliegen in der Sicht.
- **P8:** `activeReadReferences` nennt allein die als `resource.*` gelesenen Attribute; `SPEC-386` Nr. 1 zählt auch die
  als `subject.*` und `target.*` gelesenen zu den rechterelevanten. `mutationModel` nennt sie.
- **P9:** Die Auswahl der Vorschau nennt als Kandidaten für ausstehende Neuberechnung allein die berechneten Werte der
  Objekte mit Vorherbild im Delta und der Identitäten aus `P`, nicht die eines `x`, das der Vergleich über eine
  geänderte Beziehung erreicht und dessen Wert er liest (`SPEC-386` Nr. 4 g), `SPEC-388` Nr. 1 d)).

**Bedrohung:** Eine Person hebt mit einer eigenen Änderung ein Verbot gegen sich auf, und der Wächter lässt sie zu
(L3). Ausgang mit diesem Slice: *offen*, Träger ist diese Datei; nach der Closure *gemindert* über
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) mit dem Fall aus P2c (Baseline-Regelwerk
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang).

**Bedrohung (P5):** Eine Person ändert Rechte zu eigenen Gunsten über eine Referenz, die in der Mandantensicht fehlt,
weil sie unbekannt ist oder allein einem anderen Mandanten gehört, und der Wächter lässt die Änderung zu, statt sie mit
`POLICY_UNAVAILABLE` abzuweisen. Ausgang mit diesem Slice: *offen*, Träger ist diese Datei; nach der Closure
*gemindert* über [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) mit den Fällen der Zelle E6.

**Bedrohung (P8, P9):** Ein Vorteil über einen berechneten Wert bleibt unerkannt, weil die Neuberechnung einen als
`subject.*` oder `target.*` gelesenen Wert nicht als rechterelevant führt (P8) oder weil der Vergleich an einem über
eine neue Beziehung erreichten Objekt einen gespeicherten Wert mit ausstehender Neuberechnung liest (P9). Ausgang mit
diesem Slice: *offen*, Träger ist diese Datei; nach der Closure *gemindert* über
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) mit den Fällen der Zellen E7 und E8.

**Architect-Durchgang zu Beginn** — vier Fragen, beantwortet vor dem ersten Code:

1. **Mitbenutzung:** Kann der Vergleich die Auswertung der Werte aus `ModelEvaluation` mitbenutzen (Operatoren,
Gleichheit, Ordnung, Arithmetik über `NumericExpressions`), sodass im Reader allein die Schicht der offenen Teile und
des Restausdrucks nach `SPEC-386` Nr. 4 a) bleibt, statt die Auswertung ein zweites Mal zu führen? Zu entscheiden ist
dabei auch, ob die Grenzen der Wertgröße und der Stellen, die `ModelEvaluation` je Knoten prüft (`checkSize`,
`checkDigits`), im Vergleich gelten; der Reader prüft sie heute nicht, und eine Mitbenutzung legte das mit fest. Die
Zählung je Knoten (`SPEC-385` Nr. 6, `SPEC-386` Nr. 5) bleibt in jeder Antwort gleich. 2. **Ausnahmen des Adapters:**
Für `decide` macht `SPEC-382` Nr. 1 b) aus einer Ausnahme beim Lesen durch die Sicht `POLICY_UNAVAILABLE`; für
`RightsChangeGuard.check` nennt `SPEC-388` allein `TransactionFailed` und `ScopeViolation`. Was gilt für jede andere
Ausnahme der Sicht? 3. **Positionen ohne Identität** (Probe M28 aus slice-331): Gehört die Position eines Eintrags ohne
zugeordnete Identität zu den Positionen in `Allow`, „für deren Einträge die Rechteprüfung … tatsächlich lief und
bestand“ (`SPEC-388` Nr. 1 a))? 4. **Zahlen im Restausdruck:** Trägt ein Zahlenwert im Restausdruck den Typ nach der
Umwandlung von `INTEGER` nach `DECIMAL` (`SPEC-460` Nr. 5) oder den gelesenen? `SPEC-386` Nr. 4 a) sagt „gleichen Werten
und Typen … ohne jede weitere Umformung“, nennt die Umwandlung aber nicht. Dazu: Ergibt eine Bedingung, die das Modell
heute lädt, überhaupt einen Restausdruck mit einem Zahlenwert? Die offenen Quellen `call.*` und `principal.*` sind
`TEXT`, `LIST<TEXT>` und `DATETIME` (`SPEC-460` Nr. 3 b), `SPEC-384` Nr. 2 d)); eine Zahl bliebe neben einem offenen
Teil allein unter `if` stehen, das erst
[slice-364](../in-progress/slice-364-ausdruecke-und-werte-des-modells-angleichen.md)
annimmt.

Die Antwort zu 1 steht mit Grund in §3, als ADR, wenn sie Architektur-Wirkung hat. Die Antworten zu 2 und 3 stehen
in `SPEC-388`, die zu 4 in `SPEC-386`, je mit Zeile in der Historie.

**Bündelung:** Die vier Glieder sind eine Klasse — Auswertung der Ausdrücke im Änderungsvergleich — in
`MutationCondition.kt` und der Fangstelle von `ModelRightsChangeGuard.check`. Frage 2 gehört hierher, weil W10 genau
diese Fangstelle ändert: Ohne Festlegung entschiede der Fix still, was mit jeder anderen Ausnahme geschieht. P5, P8
und P9 sind Teilsätze desselben Vertrags (`SPEC-388` Nr. 1 a) und d), `SPEC-386` Nr. 1) an derselben Prüfung; die
Verifikation von slice-331 hat sie hierher gegeben, damit die Abweichungen des Wächters einen Träger haben. Frage 3
ist ein Vertragsschnitt ohne eigene Zusage und mit kleinem Diff am selben Vertrag `RightsChangeGuard` in derselben
Welle; ihre Folge ist begrenzt, weil `checked` nach `SPEC-402` Nr. 9 c) allein an einem Eintrag mit Identität
gesetzt wird.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Lesart von „außerhalb von `exists`, `isNull` und `coalesce`“ für geschachtelte Ausdrücke — das legt
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md) für
  `ModelEvaluation` fest. Dieser Slice nimmt allein ein fehlendes Argument direkt in diesen drei Funktionen, das der
  Wortlaut eindeutig sagt. Ebenso legt slice-375 fest, ob die Grenze von 38 Stellen (`SPEC-460` Nr. 7 a)) für einen
  gelesenen Wert gilt (`checkDigits`); Frage 1 legt allein fest, ob der Vergleich dieselbe Prüfung führt wie die
  Entscheidung. Benutzt der Vergleich nach Frage 1 die Auswertung mit, gelten beide Festlegungen von slice-375 danach in
  beiden.
- Keine Operatoren, Funktionen und Typen, die `ModelEvaluation` heute nicht auswertet (`SPEC-186` Nr. 2, Text,
  Sammlungen, Datum, `UUID`, `DATE`, `ENUM`, `if`) —
  [slice-364](../in-progress/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) und slice-307 bis slice-309;
  dieser
  Slice gleicht den Vergleich an das an, was die Entscheidung schon auswertet.
- Keine Erwartung für pseudonymisierte Attribute — sie sind nach `SPEC-340` Nr. 7 nicht unbestimmt, und `SPEC-186`
  Nr. 5 lässt `exists`, `isNull` und `eq`/`ne` desselben Attributs zu; beide Auswertungen machen sie heute
  unbestimmt. Die Angleichung trägt slice-364 für Entscheidung und Vergleich zusammen.
- Keine Änderung am Ergebnis von `decide` — slice-330 belegt es. Ein Fall, den eine Mitbenutzung nach Frage 1 in
  `decide` rot färbt, ist eine Plan-Änderung und geht zurück an den Architect.
- Keine Änderung an Wegen, Relationen und deren Aufwand —
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md); Vorschau und Restausdruck
  belegt slice-331.
- Keine Wege nach `SPEC-386` Nr. 2 außerhalb von `ObjectCommandPort` — die Zeile `wave-005-iam` der
  [Roadmap](../in-progress/roadmap.md).
- Keine fehlende Quelle nach `SPEC-385` Nr. 3 — im Vergleich ist `i` eine Identität, und `call.*` und `principal.*`
  sind offen (`SPEC-386` Nr. 4 a)); der Stand tritt dort nicht auf.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Festlegungen: Der Architect-Durchgang hat die vier Fragen aus §1 vor dem ersten Code beantwortet; die Antwort zu
      Frage 1 steht in §3 mit Grund oder als ADR, die zu Frage 2 und 3 in `SPEC-388`, die zu Frage 4 in `SPEC-386`, je
      mit Zeile in der Historie, ohne ADR-, Slice- oder Commit-Verweis.
- [x] Auswertung: `MutationConditionReader` ergibt in jeder Zelle B1 bis B8 der Matrix in §3 die Erwartung aus dem
      Wortlaut, mit einem Fall je Zelle direkt am Reader und je Glied L3, L5 und L7 aus §1 einem Fall durch
      `RightsChangeGuard.check`, darunter P2c mit `OWN_ADVANTAGE_REJECTED`; B6 nach der Festlegung zu Frage 4. Ohne
      offene Teile ergeben Reader und
      `decide` in B1 bis B3, B5 und B7 denselben Wert — durch die Mitbenutzung nach Frage 1 oder durch einen Fall-Satz,
      der beide gegen dieselben Zellen fährt.
- [x] Ergebnis von `check` und der Zusammenfassungen: In jeder Zelle E1 bis E8 der Matrix in §3 ist das Ergebnis die
      Erwartung aus der Spec-Stelle der Zelle und den Festlegungen zu Frage 2 und 3, je Zelle ein Fall; W12 aus
      slice-331 bleibt grün.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Jede Mutation aus §3 und jedes Glied einer neuen oder geänderten Bedingung im Gegenstand ist
      einzeln mutiert und mit einem roten Fall beobachtet, in einem eigenen Arbeitsbaum des committeten Stands
      (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht in §3. Eine Mutation, die grün bleibt,
      bekommt einen Fall, einen Äquivalenzbeleg oder steht in §7 als Spec-Lücke mit Träger.
- [x] `make gates` grün, darunter `make coverage-check` mit `blf-policy` nicht unter seiner Untergrenze. Der Hauptcode
      ändert sich, also fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls die Festlegung zu Frage 2 einen öffentlichen Vertrag in `blf-api` berührt.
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
| `blf/core/blf-policy/src/main/kotlin/…/policy/MutationCondition.kt` | update | B1 bis B8: Logik ohne Kurzschluss, Zahlen, Arithmetik, Typfehler |
| `blf/core/blf-policy/src/main/kotlin/…/policy/ModelRightsChangeGuard.kt` | update | E1 bis E5: Fangstelle in `check`, Positionen in `Allow`; E6: Referenzen in der Sicht; E8: Kandidaten der Vorschau |
| `blf/core/blf-policy/src/main/kotlin/…/policy/TenantModelPolicy.kt` | update | E7: `activeReadReferences` |
| `blf/core/blf-policy/src/main/kotlin/…/policy/ModelEvaluation.kt` | refactor, nur nach Frage 1 | gemeinsame Auswertung der Werte; ihr Ergebnis in `decide` bleibt |
| `blf/core/blf-policy/src/main/kotlin/…/policy/ExpressionValues.kt` | neu | gemeinsame Auswertung bestimmter Werte nach Frage 1 |
| `blf/core/blf-policy/src/main/kotlin/…/policy/MutationModelComparison.kt` | update | E8: erreichte `x` vor der Vorschau |
| `spec/specification.md` (`SPEC-388`, `SPEC-386`, Historie) | update | Festlegungen zu Frage 2, 3 und 4 |
| `blf/core/blf-policy/src/test/kotlin/…/policy/` (`MutationConditionMatrixTest` und `ChangeEvaluationGuardTest` neu, `RightsRelevanceTest`, `GuardFixture`) | update | Zellen B1 bis B8 und E1 bis E8 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und den Spec-Stellen der Matrix |
| `blf/ports/blf-api/src/main/kotlin/…/api/RightsChangeGuard.kt` | update | KDoc von `check` nach den Festlegungen zu Frage 2 und 3 |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Eingang der Fälle ist die Welt aus slice-331 (`GuardFixture`); P1 bis P4 aus slice-331 §3 werden Fälle, ihre
  Erwartungen stehen dort mit Spec-Stelle.
- Testnähte: keine erwartet. Eine Naht über Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung.

**Zustandsmatrix aus dem Wortlaut.** Ein Glied einer Bedingung hat fünf Stände: wahr (W), falsch (F), offen (O),
fehlend (M) und unbestimmt (U). Jeder Stand ist mit einer Bedingung herstellbar, die das Modell lädt:

- O ist ein Glied über eine offene Quelle (`SPEC-386` Nr. 4 a)), etwa `eq(principal.issuer, "x")` oder
  `containsItem(call.permissions, "y")`; offene Quellen sind `TEXT`, `LIST<TEXT>` und `DATETIME` (`SPEC-460` Nr. 3 b),
  `SPEC-384` Nr. 2 d)), nie eine Zahl.
- M ist ein nicht gesetztes Attribut eines vorhandenen Objekts über `resource.*` oder `subject.*` (`SPEC-460` Nr. 10).
- U ist ein berechnetes Attribut mit `UndeterminedValue` (`SPEC-340` Nr. 7); ein pseudonymisiertes Attribut ist kein
  U (§1, Abgrenzung).

Die Rangfolge setzt der Wortlaut: M und U machen die Bedingung unbekannt „ohne Kurzschluss“ (`SPEC-385` Nr. 4, auf den
`SPEC-386` Nr. 4 a) für fehlende und unbestimmte Werte verweist); jedes Argument wird ausgewertet, ein Fehler in ihm
zählt (`SPEC-460` Nr. 10 b)); vor O gilt die Absorption der drei Werte (`false and offen` ist falsch, `SPEC-386` Nr. 4
a)). Zahlen vergleicht die Auswertung nach dem Wert (`SPEC-460` Nr. 7), den Restausdruck nach Wert und Typ ohne
Umformung; wie beide zusammengehen, ist Frage 4.

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| B1 | `and`, `or` über jedes Paar aus {W, F, O, M, U}, beide Reihenfolgen | mit M oder U unbekannt; sonst nach drei Werten (`and`: F absorbiert, `or`: W absorbiert, mit O offen) | `SPEC-386` Nr. 4 a), `SPEC-385` Nr. 4 |
| B2 | `not` über W, F, O, M, U | F; W; offen; unbekannt; unbekannt | `SPEC-386` Nr. 4 a), `SPEC-385` Nr. 4, `SPEC-340` Nr. 7 |
| B3 | M und U direkt in `exists`, `isNull`, `coalesce(·, x)` | M: falsch, wahr, `x`; U: unbekannt in allen drei | `SPEC-460` Nr. 10 c) und d), `SPEC-340` Nr. 7 und 7 b), `SPEC-385` Nr. 4 |
| B4 | Verbot vorher unbekannt (M neben F, P2c), nachher F; Verbot vorher F, nachher unbekannt; Erlaubnis vorher unbekannt, nachher W; Erlaubnis vorher W, nachher unbekannt | `OWN_ADVANTAGE_REJECTED`; `Allow`; `OWN_ADVANTAGE_REJECTED`; `Allow` | `SPEC-386` Nr. 4 und 4 a) |
| B5 | `eq`, `ne`, `lt`, `le`, `gt`, `ge` über (INTEGER, INTEGER), (DECIMAL, DECIMAL), (INTEGER, DECIMAL), (DECIMAL, INTEGER), je kleiner, gleich, größer; gleich je in zwei Kodierungen (`1` und `1.0`, `1.5` und `1.50`) | Ordnung und Gleichheit nach dem Zahlenwert | `SPEC-460` Nr. 7, `AGENTS.md` §3.9 |
| B6 | Verbot mit einem Restausdruck, der vorher einen `INTEGER` und nachher denselben Zahlenwert als `DECIMAL` trägt; derselbe Typ vorher und nachher | nach der Festlegung zu Frage 4; ist der Stand mit dem geladenen Modell nicht herstellbar, entfällt die Zelle, und Frage 4 geht mit ihrer Festlegung an slice-364 | `SPEC-386` Nr. 4 a), `SPEC-460` Nr. 5 |
| B7 | `add`, `sub`, `mul`, `div` über (INTEGER, INTEGER), (INTEGER, DECIMAL), (DECIMAL, DECIMAL) in einem Vergleich, Argumente aus Literalen und aus Attributen über `resource.*`; `div` mit genau der Hälfte an der 19. Nachkommastelle, positiv und negativ; ein Argument M, U | Wert nach `SPEC-460` Nr. 7 und 7 b); der Vergleich unbekannt; unbekannt | `SPEC-186` Nr. 3 und 7, `SPEC-460` Nr. 7 und 10 a), e), `SPEC-340` Nr. 7 |
| B8 | `and(false, X)` und `or(true, X)`, X aus einem und aus drei Knoten | die kleinste Grenze zählt jeden Knoten von X | `SPEC-460` Nr. 10 b), `SPEC-385` Nr. 6, `SPEC-386` Nr. 5 |
| E1 | Typfehler aus einem Wert der Sicht, dessen Typ nicht der Typ seines Attributs ist: Vergleich Text gegen INTEGER, Zeitpunkt gegen Zahl; `not`, `and`, `or` über einen Wert, der kein Wahrheitswert ist; `containsItem` über einen Wert, der keine Liste ist; Arithmetik über Text; je vorher und nachher | `Reject(POLICY_UNAVAILABLE)` | `SPEC-385` Nr. 6, `SPEC-386` Nr. 5 |
| E2 | Typfehler neben einem absorbierenden Glied (`and(false, ·)`, `or(true, ·)`) und neben O | `Reject(POLICY_UNAVAILABLE)` | `SPEC-460` Nr. 10 b), `SPEC-385` Nr. 6 |
| E3 | INTEGER-Ergebnis `2^63 - 1` und eins darüber, `-2^63` und eins darunter; DECIMAL-Ergebnis mit 38 und 39 Stellen; Division durch null | je Wert, dann `Reject(POLICY_UNAVAILABLE)`; Wert, dann `Reject(POLICY_UNAVAILABLE)`; `Reject(POLICY_UNAVAILABLE)` | `SPEC-460` Nr. 7 a), `SPEC-385` Nr. 6, `SPEC-386` Nr. 5 |
| E4 | Ausnahme der Sicht beim Lesen: `TransactionFailed`; `ScopeViolation`; eine andere `RuntimeException` | erreicht den Aufrufer; erreicht den Aufrufer; nach der Festlegung zu Frage 2 | `SPEC-388` |
| E5 | Eintrag ohne zugeordnete Identität neben einem mit Identität, Prüfung besteht | Positionen in `Allow` nach der Festlegung zu Frage 3 | `SPEC-388` Nr. 1 a) |
| E6 | Bestehende Referenz der Änderung fehlt in der Mandantensicht: Objekt mit Vorherbild im Delta (P5b), Ende einer neuen und einer entfernten Beziehung (P5a), je mit einer überall unbekannten Kennung und einer, die allein ein anderer Mandant führt; daneben eine im selben Delta angelegte Referenz | `Reject(POLICY_UNAVAILABLE)`, für beide Kennungen gleich; die angelegte Referenz fehlt nicht, das Ergebnis folgt `SPEC-386` | `SPEC-388` Nr. 1 a) und b) |
| E7 | `activeReadReferences` über Bedingungen mit `resource.*`, `subject.*` und `target.*` | nennt je Typ jedes gelesene Attribut: das der Ressource, der Identität und des Ziels | `SPEC-386` Nr. 1 |
| E8 | Vergleich liest einen berechneten Wert an einem über eine neue Beziehung erreichten `x` (P9); an einem Objekt mit Vorherbild im Delta; an einer Identität aus `P` | der Wert steht in jedem Stand in `pendingCandidates` | `SPEC-386` Nr. 4 g), `SPEC-388` Nr. 1 d) |

- Die Erwartung von B6, E4 und E5 steht erst nach dem Architect-Durchgang fest; vorher bekommen sie keinen Fall.
- Ein Typfehler aus einem Literal tritt nicht auf: Das Modell prüft den Ausdruck beim Laden (`SPEC-384`). E1 nimmt
  deshalb Werte der Sicht.
- Die Welt aus slice-331 führt eine Sicht für jeden Mandanten mit denselben Objekten; die Kennung eines anderen
  Mandanten in E6 braucht eine Sicht je Mandant in `GuardFixture`. Das ist Testcode, keine Naht.

**Mutationsproben (Ausgangspunkt, je mit dem roten Fall, den sie verlangen).** Dazu laufen die Proben R1 bis R12 aus
slice-331 §3 erneut, soweit sie Code treffen, den dieser Slice ändert.

| Probe | Mutation | rot erwartet |
|---|---|---|
| K1 | absorbierendes Glied vor der Prüfung auf M und U (Kurzschluss wie im Ist) | B1, B4 (P2c) |
| K2 | M als falsch statt unbekannt | B1, B2, B4 |
| K3 | U in `exists`, `isNull` oder `coalesce` wie M | B3 |
| K4 | Glieder nach einem absorbierenden nicht ausgewertet | B8, E2 |
| K5 | Gleichheit und Ordnung nach Typ statt nach Zahlenwert | B5 (P3a, P3b) |
| K6 | Restausdruck nach Zahlenwert verglichen (entfällt mit B6) | B6 |
| K7 | arithmetischer Operator ergibt `POLICY_UNAVAILABLE` | B7 (P4) |
| K8 | Rand von 64 Bit bzw. 38 Stellen um eins verschoben | E3 |
| K9 | Fangstelle für Auswertungsfehler in `check` entfernt | E1 (P1), E3 |
| K10 | Fangstelle fängt `TransactionFailed` oder `ScopeViolation`; andere Ausnahme gegen die Festlegung | E4, W12 aus slice-331 |
| K11 | Positionen ohne Identität gegen die Festlegung | E5 |
| K12 | Prüfung des Vorliegens in der Sicht je Art der Referenz (Objekt, Ende einer Beziehung) einzeln entfernt; fremder Mandant anders als unbekannt | E6 (P5a, P5b) |
| K13 | `activeReadReferences` ohne `subject.*` bzw. ohne `target.*` | E7 (P8) |
| K14 | Kandidaten allein aus dem Delta und den Identitäten | E8 (P9) |

**Architect-Durchgang (2026-12-11, vom Operator bestätigt).**

1. **Mitbenutzung: ja.** Die Auswertung bestimmter Werte (`exists`, `isNull`, `coalesce`, Vergleiche, Logik, `not`,
   `containsItem`, Arithmetik über `NumericExpressions`, Prüfung der Wertgröße und der Stellen je Knoten) steht in
   einem internen Objekt `ExpressionValues` in `blf-policy`. `ModelEvaluation` und `MutationConditionReader` rufen es
   beide; im Reader bleibt allein die Schicht der offenen Teile, des Restausdrucks und der Absorption nach `SPEC-386`
   Nr. 4 a). Grund: Eine zweite Auswertung driftet, wie L3 bis L7 zeigen; mit einer gelten die Festlegungen aus
   slice-364 und slice-375 in beiden. Die Grenzen der Wertgröße und der Stellen gelten damit auch im Vergleich. Das
   Ergebnis von `decide` ändert sich nicht: verschoben wird Code, kein Zweig; die Fälle aus slice-330 laufen mit.
   Keine ADR: Die Entscheidung bleibt innerhalb eines Moduls ohne neue Abhängigkeit.
2. **Ausnahmen in `check`:** wie `decide`. Jede `RuntimeException` beim Lesen oder Auswerten ergibt
   `Reject(POLICY_UNAVAILABLE)`; `TransactionFailed`, `ScopeViolation` und `Error` erreichen den Aufrufer. Handle und
   leeres Delta werden davor geprüft. Satz in `SPEC-388` Nr. 1 a).
3. **Positionen ohne Identität:** Das Ist gilt. Ein Eintrag ohne Identität vorher und nachher fehlt in
   `evaluatedActorIndexes`. Satz in `SPEC-388` Nr. 1 a).
4. **Zahlen im Restausdruck:** Ein Zahlenwert ist im Restausdruck herstellbar, etwa
   `gt(toNumber(principal.issuer), resource.rank)`, aber sein Typ steht statisch fest (Schematyp,
   `NumericExpressions.resultType`, `coalesce` mit gleichen Typen), und `ObjectValue.Decimal` ist normalisiert. Ein
   Wechsel von `INTEGER` nach `DECIMAL` an derselben Stelle ist nicht herstellbar: **B6 und K6 entfallen**; die
   Festlegung (Typ des Ausdrucks, `DECIMAL` über die Kodierung gleich) steht in `SPEC-386` Nr. 4 a) und gilt für
   slice-364 weiter.

**Weg je Zelle.**

- B1 bis B3, B5, B7, B8, E1 bis E3: `MutationConditionReader` wertet alle Argumente aus; sind alle bestimmt, rechnet
  `ExpressionValues` wie `decide`. Mit einem offenen Teil: in `and` und `or` macht ein fehlender oder unbestimmter Wert
  das Glied unbekannt, vor der Absorption; ein bestimmtes Glied, das kein Wahrheitswert ist, ist ein Typfehler; in
  jeder anderen Funktion macht ein unbestimmter Wert sie unbekannt, ein fehlender in der Arithmetik fehlend, sonst
  unbekannt. B4 folgt daraus über `check`.
- E1 bis E4: `check` fängt nach Frage 2. E5: unverändert, Fall und Satz.
- E6: Vor dem Vergleich prüft `check` mit aktivem Modell jedes Objekt mit Vorherbild im Delta und jedes Ende einer
  Beziehung im Delta, das nicht im Delta angelegt wird, mit `find` in der Mandantensicht; die Typen der Enden kommen
  aus den Relationsdefinitionen der Typen der Policy. Fehlt eines, ist das Ergebnis `POLICY_UNAVAILABLE`.
- E7: `activeReadReferences` nennt je Typ die Attribute aus `mutationAttributes`, also auch die als `subject.*` und
  `target.*` gelesenen.
- E8: Sind berechnete Attribute gewählt, bestimmt der Vergleich vor der Vorschau die über geänderte Beziehungen
  erreichten `x` der Regeln, deren Typ ein gewähltes Attribut trägt, und nennt sie in `pendingCandidates`; der
  Vergleich übernimmt die so bestimmten Enden, sodass der Aufwand nicht zweimal zählt.
- `eq` und `ne` über einen Text und eine Zahl aus der Sicht bleiben in beiden Auswertungen falsch bzw. wahr statt
  Typfehler; die Zelle E1 nimmt für „Vergleich“ die Ordnung. Träger: slice-364 (Werte des Modells).

**Mutationsproben (gelaufen 2026-12-11, Wegwerf-Arbeitsbaum auf 389ed34c4, je Probe die ganze Testeinheit von
`blf-policy`).** Die Fälle aus slice-331 und slice-330 liefen in jeder Probe mit. M: `MutationConditionMatrixTest`,
G: `ChangeEvaluationGuardTest`.

| Probe | Stelle | Mutation | roter Fall |
|---|---|---|---|
| K1a | `ExpressionValues.operation` | `and`/`or` absorbiert vor dem unbestimmten Wert | G P2c (B4), M B1, G E1, Paarmatrix der Logik in `ModelConditionMatrixTest` |
| K1b | `MutationConditionReader.logical` | Absorption vor der Prüfung auf M und U | M offener Teil neben fehlendem Wert (B1 mit drei Gliedern) |
| K2 | `ExpressionValues.operation` | M in `and`, `or`, `not` als falsch | M B1, M B2 |
| K2b | `logical` | M neben offenem Teil nicht unbekannt | M B1, M offener Teil |
| K3 | `ExpressionValues.operation` | U in `exists`, `isNull`, `coalesce` wie M | M B3, Paarmatrizen in `ModelConditionMatrixTest` |
| K4 | `MutationConditionReader.read` | Glieder nach absorbierendem nicht ausgewertet | M B8, G E2, G P2c |
| K5a | `ExpressionValues.apply` | `eq`/`ne` nach Typ | M B5, M B7, G L5 |
| K5b | `ExpressionValues.apply` | Ordnung nur bei gleichem Typ | M B5, G L5 |
| K6 | — | entfällt mit B6 (Frage 4) | — |
| K7 | `ExpressionValues.operation` | Arithmetik ergibt `POLICY_UNAVAILABLE` | M B7, G L7, G E3 |
| K8a | `NumericExpressions` | Grenze 39 statt 38 Stellen | M E3, G E3, M Grenzen je Knoten |
| K8b | `NumericExpressions.represent` | `toLong` statt `longValueExact` | M E3, G E3 |
| K8c | `ExpressionValues.checked` | Wertgröße eins darüber | M Grenzen je Knoten, `ModelPathDecisionTest` |
| K8d | `MutationConditionReader.readAttribute` | gelesener Wert ohne `checked` | M Grenzen je Knoten |
| K9 | Fangstelle in `ModelRightsChangeGuard` | Fangstelle `RuntimeException` entfernt | G E1, G E2, G E4 |
| K10a | Fangstelle | `TransactionFailed` nicht durchgereicht | W12 in `RightsChangeGuardTest` |
| K10b | Fangstelle | `ScopeViolation` nicht durchgereicht | G E4 |
| K11 | `compare` | jede Position in `Allow` | G E5 |
| K12a | `requirePresent` | Objekte mit Vorherbild nicht geprüft | G E6 |
| K12b | `requirePresent` | Enden von Beziehungen nicht geprüft | G E6 |
| K12c | `requirePresent` | im Delta angelegte Enden nicht ausgenommen | G E6, `ChangeKindGuardTest` |
| K12d | `requirePresent` | fehlendes Objekt nicht abgewiesen | G E6 |
| K12e | `compare` | Prüfung des Vorliegens nicht gerufen | G E6 |
| K13 | `activeReadReferences` | allein Attribute des Ressourcentyps | E7 in `RightsRelevanceTest` |
| K14 | `values` | erreichte `x` nicht in `pendingCandidates` | G E8 |
| K15 | `MutationConditionReader.evaluate` | M in `coalesce` neben offenem Teil unbekannt | M offener Teil |
| K16 | `evaluate` | M in der Arithmetik unbekannt statt fehlend | M offener Teil |
| K17 | `evaluate` | U neben offenem Teil nicht unbekannt | M offener Teil |
| K18 | `logical` | Typfehler neben offenem Teil nicht erkannt | M offener Teil |
| K19 | `PathKey` | Weg der Regel und des Ziels geteilt | G erreichte x, `ChangeKindGuardTest` |
| K20 | `PathKey` | Identität nicht im Schlüssel | G erreichte x |
| K21 | `PathKey` | Ruhenssicht nicht im Schlüssel | G erreichte x, `ChangeKindGuardTest` |
| K22 | `compare` | keine erreichten `x` bestimmt | G E8 |
| K23 | `reached` | Typfilter `rule.typeId in types` entfernt | grün: äquivalent, `values` nimmt allein Kandidaten mit gewähltem Attribut ihres Typs, und der Aufwand zählt über den Schlüssel einmal |
| K24 | Fangstelle | Fangstelle `BlfException` entfernt | 32 Fälle, darunter G P2c und W12 |

Die Fangstelle steht seit dem Lauf von `make gates` unverändert in `outcome` statt in `check` (Komplexität nach
`SPEC-178`); die Proben K9, K10 und K24 trafen denselben Text. K12 „fremder Mandant anders als unbekannt“ ist keine
Mutation am Code: Der Wächter liest allein die Sicht des Mandanten des Handles; der Fall E6 belegt beide Kennungen.

Durchstiche: an der Closure.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-331 liegt in `done/` und ist auf `main`; seine Fälle sind der Ausgang
dieses Slice. Kein Slice, der `MutationCondition.kt`, `ModelRightsChangeGuard.kt` oder `ModelEvaluation.kt` ändert
(slice-073, slice-364, slice-375, slice-377), liegt in `in-progress/`. Wegen der Bedrohung aus §1 ist dieser Slice der
nächste zu startende der Welle, sobald slice-331 in `done/` liegt ([wave-004-kern](../wave-004-kern.md) §5).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Antwort zu Frage 1 verlangt einen Umbau von
  `ModelEvaluation` über eine gemeinsame Auswertung der Werte hinaus, oder sie ändert das Ergebnis von `decide`; dann
  trägt ein vorgelagerter Slice den Umbau, und dieser gleicht danach an.
- `in-progress` → `open` (blockiert): Eine Antwort zu Frage 2 oder 3 verlangt eine Änderung des Lastenhefts
  ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)); dann wartet der Slice auf die Änderung,
  B1 bis B8 und E1 bis E3 hängen nicht daran und gehen vorher als eigener Slice, wenn die Wartezeit die Bedrohung
  offen hielte.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, der Fall zu P2c ist grün und unter K1 rot, und die
Closure-Notiz verankert Review, Verifikation und den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine gemeinsame Auswertung nach Frage 1 ändert `decide` unbemerkt, etwa über die Prüfung der Wertgröße oder die
  Ordnung von Text. Die Fälle aus slice-330 laufen unverändert mit; einer, der rot wird, ist eine Plan-Änderung.
- Ohne Kurzschluss gelten Verbote mit fehlenden Werten vorher öfter als sicher; Änderungen, die bisher durchgingen,
  werden als Vorteil abgewiesen. Das folgt aus dem Wortlaut; ein Durchstich, der daran rot wird, zeigt eine Fixture
  mit fehlendem Wert und bekommt einen Befund, keine Ausnahme.
- [slice-364](../in-progress/slice-364-ausdruecke-und-werte-des-modells-angleichen.md),
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md),
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md),
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md) und
  [slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) ändern `ModelEvaluation`
  nach diesem Slice. Jeder nennt in §1 den Gleichlauf mit dem Vergleich und in §4 diesen Slice in `done/` als
  Start-Bedingung: Benutzt der Vergleich die Auswertung nach Frage 1 mit, wirkt seine Änderung auch im Wächter, und die
  Fälle dieses Slice laufen mit; sonst gleicht er `MutationConditionReader` im selben Diff an. Fällt Frage 1 gegen die
  Mitbenutzung aus, hält allein diese Pflicht den Gleichlauf.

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

- **Was hat funktioniert:** Ein gemeinsames `ExpressionValues` für `decide` und den Vergleich (Frage 1) schloss L3 bis
  L7 an der Ursache statt Zelle für Zelle. Die Fälle aus slice-330 und slice-331 liefen unverändert grün mit, und
  P2c, P5, P8 und P9 enden nicht mehr in `Allow`. Jede Mutation aus §3 ist rot, außer K6 (entfällt mit B6) und K23
  (äquivalent).
- **Was ging anders als geplant:** B6 und K6 entfallen: Ein Wechsel von `INTEGER` nach `DECIMAL` an derselben Stelle
  lässt sich mit dem geladenen Modell nicht herstellen (Frage 4). Die Fangstelle zog nach den Mutationsproben von
  `check` nach `outcome` um, wegen der Komplexität (V-2). K9, K10 und K24 trafen denselben Text.
- **Doku-Update:** KDoc von `RightsChangeGuard.check` nach Frage 2 und 3; `SPEC-386` Nr. 4 a) und `SPEC-388` Nr. 1 a)
  mit je einer Zeile in der Historie.
- **Review:** [Review](../../../reviews/2026-12-11-slice-391-review.md), nicht Merge-blockierend.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-11-slice-391-verifikation.md), fachlich konform. Ihre
  einzige Auflage V-1 (HIGH, vier unverlinkte Kennungen im Review-Bericht) ist in `00e232cca` behoben; ihr Gate-Lauf
  ist der unten.
- **Belege mit Commit:** Auf `a88b2b194`, dem letzten Merge von `main` in den Zweig, liefen `make gates` (Exit 0)
  und nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nacheinander
  `make durchstich` (Exit 0, 434 Fälle, 757 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 84 s) und
  `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 69 s), je ohne Fehlschlag. Danach ändern die Commits des Zweigs
  allein `docs/` und `stempel/`. `main` ist seit dem Merge bis `c8f4158e0` gewachsen, allein unter `docs/`.
- **Spec-Lücke mit Träger:** `eq` und `ne` über einen Text und eine Zahl aus der Sicht bleiben in Entscheidung und
  Vergleich falsch bzw. wahr statt Typfehler. Beide Seiten werten gleich, ein eigener Vorteil entsteht daraus nicht.
  Träger: [slice-364](../in-progress/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- **Risiken aus §6:**
  - Gemeinsame Auswertung ändert `decide` unbemerkt: **entfallen** — die Fälle aus slice-330 liefen unverändert grün,
    und K8c ist in `ModelPathDecisionTest` rot.
  - Verbote mit fehlenden Werten gelten öfter als sicher: **entfallen** — die drei Durchstiche sind grün, keine Fixture
    stieß darauf.
  - Spätere Änderungen an `ModelEvaluation` durch slice-364, slice-365, slice-366, slice-375 und slice-378:
    **weiter offen** bei diesen Slices; mit der Mitbenutzung wirkt ihre Änderung über `ExpressionValues` auch im
    Wächter, und die Fälle dieses Slice laufen mit.
- **Lerneintrag (benannte Spec-Lücke und geschärfte Regel):** Zwei Auswertungen derselben Ausdrücke drifteten in L3 bis
  L7 auseinander. Die Drift endete erst mit einer gemeinsamen Auswertung, nicht mit einem Fall je Zelle. Ein Wächter,
  der eine Entscheidung nachrechnet, benutzt deren Auswertung mit oder hält sie mit einem gemeinsamen Fall-Satz
  gleich. Die Pflicht für die Folge-Slices steht in ihrem §1. Benannte Spec-Lücke: `eq`/`ne` Text gegen Zahl, Träger
  slice-364.
- **Beobachtungs-Register:** neu
  [`BEO-ALL/bericht-einer-rolle-ohne-gate-lauf`](../observations/BEO-ALL/bericht-einer-rolle-ohne-gate-lauf/observation.md)
  (1×, V-1). Gesichtet und ohne neue Evidenz: `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (Frage 2
  folgt `decide`) und `BEO-ALL/fitness-mutation-wirkungslos` (Proben in eigenem Arbeitsbaum, jede rot beobachtet).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Haupt- und Testquellen
von `blf-policy` und `SPEC-388`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (offen, 1×) — Frage 2 aus §1;
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und
müssen rot werden; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — drei Liefer-Punkte. Verkörpert
und weiter zu beachten: `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (`AGENTS.md` §3.9, B5 und B6),
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/tragende-stelle-ohne-fall`. Keine offene Beobachtung erreicht mit diesem Plan 3×.

Alle berührten Sub-Areas GF.
