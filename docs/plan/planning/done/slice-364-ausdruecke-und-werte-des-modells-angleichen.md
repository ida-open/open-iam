# Slice slice-364: Ausdrücke und Werte des Modells angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-384` Nr. 2 d) und Nr. 4 · `SPEC-186` Nr. 2, 3, 5 und 7 · `SPEC-460` Nr. 2, 4, 5, 6, 7
und 10 · `SPEC-385` Nr. 4 und 6 · `SPEC-386` Nr. 4 a) · `SPEC-387` Nr. 9 b) (1).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-364`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die `condition` eines Modells nimmt die Operatoren und Funktionen nach `SPEC-186` Nr. 2 und 3 an, wie
`SPEC-384` Nr. 2 d) es sagt, und die Auswertung trägt sie, außer den Familien Sammlung und Datum (Planänderung unten);
das Literal `UUID` und Attribute der Typen `UUID`, `DATE`, `ENUM` und `LIST<TEXT>`; `containsItem` über jede Liste nach
`SPEC-460` Nr. 6. Pseudonymisierte Attribute sind in `exists`, `isNull` und im Vergleich mit demselben Attribut
zulässig (`SPEC-186` Nr. 5). Ein `BOOLEAN` im Prüffall ist der JSON-Wert nach `SPEC-460` Nr. 4, nicht die Zeichenkette
`"true"`. `eq` und `ne` über einen Wert der Sicht, der nicht zur Signatur passt (Text gegen Zahl), sind ein Typfehler
nach `SPEC-385` Nr. 6 (Spec-Lücke aus
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) §7, gelesen als
Abweichung des Codes: `SPEC-385` Nr. 6 legt den Typfehler fest).

Abweichungen aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6
(Verifikation A-2): Der Code nimmt nur die Operatoren der Policy an; eine Probe auf `00674a911` zeigte `startsWith` und
`if` mit passender Signatur abgewiesen. Die Mutationen P73, P89, C77 und C87 bis C89 in slice-343 §3 blieben grün. Der
Slice gleicht den Code an die Spezifikation an; kein Architect-Durchgang.

**Bündelung:** Alle Punkte liegen in der Typprüfung des Ausdrucks in `ModelPackageReader`, in der Auswertung in
`ModelEvaluation` und im Lesen der Werte nach `SPEC-460` Nr. 4 in `ModelCaseReader`, über dieselbe Tabelle aus Typen und
Signaturen. Aus demselben Punkt „Profil des Modells“ in slice-343 §6 trägt
[slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) die Aktionen und Datensätze, weil sie die
Struktur
der Regel nach `SPEC-383` betreffen, nicht den Ausdruck; die Quellen `principal.*` trägt
[slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md), weil ihre Ursache im Parser von `blf-model`
liegt.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Betroffen sind die angenommenen Operatoren und Typen und die pseudonymisierten Attribute
unter `exists`, `isNull` und `eq`/`ne` desselben Attributs (`SPEC-186` Nr. 5), für die slice-391 keine Erwartung setzt;
ebenso Frage 4 von slice-391, wenn erst `if` einen Restausdruck mit einem Zahlenwert ergibt.

**Planänderung 2026-12-18** (Implementer, vor dem ersten Code): Die Messung in §3 zeigt, dass die Familien Sammlung
und Datum und die Literale `DATE`, `ENUM` und `LIST<…>` am Leser des Ausdrucks in `blf-model` hängen, der sie heute
abweist (`RulePackageReader`, `NOT_SUPPORTED` und `literal`); sie baut
[slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md) bzw.
[slice-309](../open/slice-309-datums-regelausdruecke-anbinden.md), deren DoD die Policy schon nennt. Nach der
Rückführung in §4 („blockiert“) gingen damit alle Familien zurück nach `open/`; der Slice liefert stattdessen, was ohne
sie lieferbar ist, und gibt die beiden Familien mit Satz an ihre Träger (Liste unten). Gegenstand und übrige
Liefer-Punkte bleiben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Quellen `principal.principalId`, `principal.principalType`, `principal.systemRoles` —
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).
- Keine Aktionen außerhalb des heutigen Profils und keine Datensätze —
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md).
- Keine neuen Operatoren der Regelsprache — die Familien Text, Sammlungen und Datum bauen slice-307, slice-308 und
  slice-309 in dieser Welle; dieser Slice nimmt an, was `SPEC-186` schon festlegt.
- Keine Familie Sammlung außer `containsItem` (`in`, `size`, `isEmpty`, `distinct`) und keine Literale `ENUM` und
  `LIST<…>` in der Bedingung des Modells —
  [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md): Der Leser in `blf-model` weist sie ab, und
  slice-308 bindet sie „von der Paketannahme bis zur Auswertung“ in Regel und Policy.
- Keine Familie Datum (`dateAdd`, `dateDiff`) und kein Literal `DATE` in der Bedingung des Modells —
  [slice-309](../open/slice-309-datums-regelausdruecke-anbinden.md): derselbe Leser; slice-309 belegt die Semantik
  „an einer Zeitbedingung“ der Policy. Attribute vom Typ `DATE` und ihr Vergleich liegen hier (§3).
- Kein Vergleich zweier pseudonymisierter Werte über ihre Gleichheitsformen (`SPEC-238` Nr. 1) in der Auswertung: Die
  Lesesicht liefert allein die Form (`PseudonymizedValue`), keine Gleichheitsformen unter den lesbaren Schlüsseln.
  `eq` und `ne` zweier solcher Werte bleiben unbekannt (eine Erlaubnis trifft nicht zu, ein Verbot zu). Wie die Policy
  die Gleichheitsformen erreicht, ist eine Entscheidung über Port und Sicht (Architect), keine Angleichung; Träger:
  [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md)
  (§3 „Benannt statt gebaut“).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Typprüfung: `ModelPackageReader` nimmt jeden Operator und jede Funktion nach `SPEC-186` Nr. 2 und 3 mit passender
      Signatur an, außer den Familien Sammlung (bis auf `containsItem`) und Datum (§1, slice-308 und slice-309), dazu
      das Literal `UUID` und Attribute der Typen `UUID`, `DATE`, `ENUM` und `LIST<TEXT>`; pseudonymisierte Attribute
      nach `SPEC-186` Nr. 5; je Familie ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und für Nr. 5 zu
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), mit Gegenfall
      unpassender Signatur.
- [x] Auswertung: `ModelEvaluation` wertet jeden angenommenen Operator aus, ein Wert der Sicht außerhalb der Signatur
      ist ein Typfehler (`SPEC-385` Nr. 6), auch bei `eq` und `ne` über Text und Zahl; je Familie ein Prüffall mit
      `ALLOW` und `DENY` über `checkCandidate`. `eq` und `ne` zweier pseudonymisierter Werte bleiben unbekannt (§1).
- [x] Werte im Prüffall: `BOOLEAN` als JSON-Wert, `UUID`, `DATE`, `ENUM` und `LIST<TEXT>` in ihrer Textform nach
      `SPEC-460` Nr. 4; die Proben C87 bis C89 aus slice-343 §3 werden rot; jedes Glied einzeln mutiert in einem
      eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelEvaluation`, `ModelCaseReader`) | update | Typprüfung, Auswertung, Werte; `ModelCaseReader` führt den Wert eines pseudonymisierten Attributs als Form |
| `blf/core/blf-policy/src/main/kotlin/…/policy/ModelExpressionTypes.kt` | create | Typprüfung der Bedingung als eigene Klasse aus `ModelPackageReader`; der Typ trägt die Attributbindung für `ENUM` und pseudonymisierte Werte |
| `blf/core/blf-policy/src/main/kotlin/…/policy/ExpressionValues.kt` | update | gemeinsame Auswertung (slice-391 Frage 1): `if`, `containsItem` über Zahlenlisten, Ordnung von `DATE`, Typfehler, pseudonymisierte Werte unter `exists` und `isNull` |
| `blf/core/blf-policy/src/main/kotlin/…/policy/MutationCondition.kt` | update | `if` mit fehlendem Argument wie die Rechenfunktionen; pseudonymisierte Werte über `ExpressionValues` |
| `blf/domain/blf-model/src/main/kotlin/…/model/RulePackage.kt` | update | `if` in den Operationen der Policy (`POLICY_OPERATIONS`); der Leser nimmt es für Regeln schon an |
| `blf/core/blf-policy/src/test/` (`ModelExpressionTypesTest`, `ModelExpressionValuesTest` neu; `MutationConditionReaderTest`, `ModelFixture` mit Typ `ticket`, KDoc von `ModelDecisionTest`) | update | Fälle je Zelle der Matrix |
| `docs/user/autorisierung-einrichten.md` | update | Ausdrücke einer Bedingung und Grenze (öffentlicher Vertrag) |
| `docs/plan/planning/open/slice-308-…`, `open/slice-309-…` | update | übernommener Satz aus §1 |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: klären, ob die Auswertung die Operatoren der Regelsprache aus `blf-model` mitnutzt oder eigene trägt;
  §3 nennt den Weg je Familie.

**Messung vor dem Code (2026-12-18, Stand `1abb074ea`).** `RulePackageReader.POLICY_OPERATIONS` führt `eq`, `ne`,
`and`, `or`, `not`, `coalesce`, `exists`, `isNull`, `containsItem`, die Rechen- und Ordnungsfunktionen aus
`NumericExpressions` und die Textfunktionen aus `TextExpressions` (slice-307); `if` steht in `OPERATIONS` der Regeln,
nicht in denen der Policy. `NOT_SUPPORTED` weist `size`, `isEmpty`, `containsItem` (für Regeln), `distinct`, `dateAdd`,
`dateDiff` und `in` auf jedem Weg ab; `literal` weist `DATE`, `ENUM` und `LIST<…>` ab und liest `UUID` als
`Literal(UUID)`. `ModelPackageReader.expressionType` weist das Literal `UUID` ab („Literaltyp im Profil unzulässig“) und
Attribute außer `TEXT`, `BOOLEAN`, `DATETIME`, `INTEGER`, `DECIMAL`, `LIST<INTEGER>` und `LIST<DECIMAL>` ab, jedes
pseudonymisierte Attribut an jeder Stelle; `containsItem` nimmt allein `LIST<TEXT>` mit `TEXT`. `ModelCaseReader.value`
liest `BOOLEAN` als Zeichenkette und weist `UUID`, `DATE`, `ENUM` und `LIST<TEXT>` ab. `ExpressionValues` wertet kein
`if` aus, ordnet kein `DATE`, prüft `containsItem` allein über `TextList` und vergleicht `eq` über Text und Zahl als
ungleich; `ModelEvaluation` und `MutationConditionReader` machen aus einem pseudonymisierten Wert einen unbestimmten,
auch unter `exists` und `isNull`. Die Probe aus slice-343 (`startsWith` abgewiesen) gilt auf diesem Stand nicht mehr:
slice-307 nahm die Textfunktionen in die Policy auf.

**Weg je Familie** (mitbenutzt wird `blf-model`, wo es die Funktion schon führt; ausgewertet wird in `ExpressionValues`,
das Entscheidung und Änderungsvergleich teilen):

| Familie | Typprüfung | Auswertung |
|---|---|---|
| Logik `and`, `or`, `not` | unverändert | unverändert |
| Vergleich `eq`, `ne`, `lt`, `le`, `gt`, `ge` | dazu `UUID` und `ENUM` (allein dasselbe Attribut, `SPEC-460` Nr. 5) bei `eq`/`ne`, `DATE` auch geordnet | `DATE` geordnet; ungleiche Wertarten außer zwei Zahlen sind ein Typfehler |
| Bedingung `if` | `BOOLEAN`, zwei Zweige desselben Typs (wie `coalesce` und der Leser der Regeln in `blf-rules`) | alle Argumente ausgewertet, ein unbestimmtes macht es unbestimmt, ein fehlendes fehlend (`SPEC-460` Nr. 10 a) und b)) |
| `attr`, `exists` | dazu die Typen aus §1; pseudonymisiert nach `SPEC-186` Nr. 5 | ein pseudonymisierter Wert ist unter `exists` vorhanden, unter `isNull` nicht null, sonst unbestimmt |
| Text (slice-307) | unverändert, `UUID` und `ENUM` sind kein `TEXT` | unverändert |
| Zahl | unverändert | unverändert |
| Sammlung | `containsItem` über `LIST<TEXT>`, `LIST<INTEGER>`, `LIST<DECIMAL>` mit Element passenden Typs, Zahlen gemischt; übrige an slice-308 | Zahlen nach Zahlenwert (`1.0` gleicht `1`) |
| Datum | an slice-309 | an slice-309 |
| Typ und Null | `toText` nimmt die neuen Skalare | unverändert |

**Matrix der Stände** (Erwartung je Zelle mit Spec-Stelle; Fall in Klammern):

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| T1 | `if(BOOLEAN, T, T)` für `TEXT`, Zahl, `BOOLEAN` | angenommen | `SPEC-460` Nr. 6 |
| T2 | `if` mit Bedingung `TEXT`; Zweige `TEXT` und `INTEGER`; Zweige `INTEGER` und `DECIMAL` | Verstoß am Knoten von `if` | `SPEC-460` Nr. 6, `SPEC-387` Nr. 9 b) (1) |
| T3 | Literal `UUID`; `eq` zweier `UUID`; `UUID` gegen `TEXT` | angenommen; Verstoß am Knoten | `SPEC-460` Nr. 4, 6 |
| T4 | `DATE`-Attribut unter `eq` und `lt`; `DATE` gegen `DATETIME` | angenommen; Verstoß | `SPEC-460` Nr. 6 |
| T5 | `ENUM` gegen dasselbe Attribut; gegen ein anderes `ENUM`; gegen `TEXT`; unter `lt` | angenommen; Verstoß, Verstoß, Verstoß | `SPEC-460` Nr. 5 |
| T6 | `LIST<TEXT>`-Attribut unter `containsItem` mit `TEXT`; mit `INTEGER`; unter `eq` | angenommen; Verstoß; Verstoß | `SPEC-460` Nr. 6 |
| T7 | `containsItem` über `LIST<INTEGER>` mit `DECIMAL`, über `LIST<DECIMAL>` mit `INTEGER`; mit `TEXT` | angenommen; Verstoß | `SPEC-460` Nr. 5, 6 |
| T8 | pseudonymisiert unter `exists`, `isNull`, `eq`/`ne` mit demselben Attribut (auch `subject.*` gegen `resource.*` desselben Typs) | angenommen | `SPEC-186` Nr. 5 |
| T9 | pseudonymisiert gegen Literal, gegen ein anderes pseudonymisiertes Attribut, in `concat`, in `if`, in `coalesce` | Verstoß am Argument | `SPEC-186` Nr. 5 |
| T10 | Textfunktion mit Argument falschen Typs (`concat`, `lower`, `length`, `startsWith`); mit falscher Zahl; `add` mit `TEXT` | Verstoß am Knoten; an `args`; am Argument | `SPEC-387` Nr. 9 b) (1), `SPEC-460` Nr. 2 |
| A1 | Prüffall je Familie (`if`, `UUID`, `DATE`, `ENUM`, `LIST<TEXT>`, `containsItem` über Zahlen) mit `ALLOW` und `DENY` | jeder besteht | `SPEC-384` Nr. 4 |
| A2 | `if` mit unbestimmtem Wert im nicht gewählten Zweig; mit fehlendem Zweig unter `isNull` | unbekannt (Erlaubnis `DENY`); fehlend (`isNull` wahr) | `SPEC-460` Nr. 10 a), b) |
| A3 | `exists` und `isNull` über einen pseudonymisierten Wert der Sicht; `eq` zweier | `ALLOW` bzw. `DENY` nach Wert; unbekannt | `SPEC-186` Nr. 5, §1 |
| A4 | `eq`/`ne` über Text und Zahl der Sicht; `containsItem` über eine Textliste mit einer Zahl der Sicht | `FAILED` mit `POLICY_UNAVAILABLE` | `SPEC-385` Nr. 6 |
| A5 | Änderungsvergleich: `if` mit offener Bedingung; mit fehlendem Zweig | Restausdruck; fehlend | `SPEC-386` Nr. 4 a) |
| W1 | `BOOLEAN` im Prüffall: JSON `true`, `false`; Zeichenkette `"true"` | gelesen; Verstoß | `SPEC-460` Nr. 4 |
| W2 | `UUID`: Kleinschreibung; Großschreibung; keine UUID | gelesen; Verstoß; Verstoß | `SPEC-460` Nr. 4 |
| W3 | `DATE`: `2026-02-28`; `0000-01-01`; `2026-02-30`; `2026-2-1` | gelesen; Verstoß; Verstoß; Verstoß | `SPEC-460` Nr. 4 |
| W4 | `ENUM`: Konstante der Liste; fremde Konstante | gelesen; Verstoß | `SPEC-460` Nr. 4, `SPEC-384` Nr. 4 d) |
| W5 | `LIST<TEXT>`: Liste aus Zeichenketten; Element keine Zeichenkette; Zahl außerhalb von `@Size` | gelesen; Verstoß am Element; Verstoß am Attribut | `SPEC-460` Nr. 4, `SPEC-384` Nr. 4 e) (4) |

**Fälle je Zelle** (T: `ModelExpressionTypesTest`, V: `ModelExpressionValuesTest`, R: `MutationConditionReaderTest`):
T1, T2 „if verlangt boolesche Bedingung …“; T3, T4 „UUID und DATE …“; T5 „ENUM …“; T6, T7 „containsItem verlangt …“;
T8 „pseudonymisiertes Attribut unter exists …“; T9 „… an anderer Stelle ist ein Verstoss am Argument“; T10
„Textfunktion nennt bei falschem Argumenttyp ihren Knoten“ — alle in T.
A1 V „je Familie ein Pruefall …“ (`ENUM` über `toText`, weil es kein Literal `ENUM` gibt); A2 V „if ist mit
unbestimmtem Argument …“; A3 V „pseudonymisierter Wert ist vorhanden …“ und „Pruefall liest einen pseudonymisierten
Wert als Form“; A4 V „Werte der Sicht ausserhalb der Signatur …“; A5 R „if bleibt mit offener Bedingung stehen …“ und
„pseudonymisierter Wert ist im Vergleich …“; W1 bis W5 V „Werte im Pruefall in der Textform ihres Typs“, W1 zusätzlich
„BOOLEAN im Pruefall traegt seinen Wert“. W3 nimmt `-0001-01-01` hinzu: Ohne die Form `JJJJ-MM-TT` läse
`LocalDate.parse` ein Jahr mit Vorzeichen.

**Mutationen** (in einer Wegwerfkopie des committeten Stands, je eine rot gesehen): `if` aus `POLICY_OPERATIONS`
(T1); Typprüfung von `if` ohne Bedingung bzw. ohne Zweiggleichheit (T2); Literal `UUID` abgewiesen (T3); `DATE` aus
den geordneten Typen (T4, A1); `ENUM` ohne Attributgleichheit (T5); `LIST<TEXT>` abgewiesen (T6); `containsItem`
ohne Zahlen (T7, A1); pseudonymisiert unter `exists` abgewiesen bzw. gegen anderes Attribut angenommen (T8, T9);
`if` wählt den falschen Zweig, ignoriert den unbestimmten Zweig, liefert bei fehlendem Zweig unbestimmt (A1, A2,
A5); pseudonymisiert unter `exists` unbestimmt (A3); Typfehler in `eq` entfernt (A4); Zahl in `containsItem` nach
Darstellung statt Wert (A1); `BOOLEAN` als Zeichenkette (W1, C87 bis C89); je Form eines Werts die Prüfung entfernt
(W2 bis W5); Verstoß von `if` bzw. einer Textfunktion am Argument statt am Knoten (T2, T10).

**Mutationsproben (gelaufen 2026-12-18, Wegwerf-Arbeitsbaum, je Probe `:blf-policy:test` auf JDK 21).** Lauf auf
`57d48295d`; M16, W5b und A3c liefen nach `2ae347e4b` neu, dazwischen ändert sich allein `ModelExpressionValuesTest`
(Zahlen 20 gegen 20.0, Listenelement `true`). Der unveränderte Stand lief beide Male grün.
T: `ModelExpressionTypesTest`, V: `ModelExpressionValuesTest`, R: `MutationConditionReaderTest`,
P: `ModelPackageReadTest`.

| Probe | Stelle | Mutation | roter Fall |
|---|---|---|---|
| M1 | `RulePackage.POLICY_OPERATIONS` | ohne `if` | T „if verlangt …“, T „… Verstoss am Argument“, V „if ist mit …“, V „je Familie …“ |
| M2 | `ModelExpressionTypes.callType` | Bedingung von `if` ungeprüft | T „if verlangt …“ |
| M3 | ebenda | Zweige von `if` ungeprüft | T „if verlangt …“ |
| M4 | `ModelExpressionTypes.type` | Literal `UUID` als `TEXT` | T „UUID und DATE …“, V „je Familie …“ |
| M5 | `ORDERED_TYPES` | ohne `DATE` | T „UUID und DATE …“, V „je Familie …“ |
| M6 | `attributeType` | `ENUM` ohne Attributbindung | T „ENUM vergleicht sich …“ |
| M7 | `LIST_ELEMENTS` | ohne `TEXT` | T „containsItem verlangt …“, V „je Familie …“, V „Werte der Sicht …“ |
| M8 | `contains` | Listen aus Zahlen abgewiesen | T „containsItem verlangt …“, V „je Familie …“ |
| M9a | `protectedOutside` | pseudonymisiert unter `exists` abgewiesen | T „… unter exists isNull …“, V „Pruefall liest …“, V „pseudonymisierter Wert …“ |
| M9b | ebenda | anderes pseudonymisiertes Attribut gleichen Typs angenommen | T „… Verstoss am Argument“, P „Ausdruck ausserhalb der Signaturen …“ |
| M10 | `callType` | Verstoß am Argument nicht gemeldet | T „… Verstoss am Argument“, P „Ausdruck ausserhalb der Signaturen …“ |
| M11 | `ExpressionValues.operation` | `if` wählt den anderen Zweig | V „if ist mit …“, V „je Familie …“, R „if bleibt …“ |
| M12 | ebenda | unbestimmtes Argument von `if` übergangen | V „if ist mit …“ |
| M13 | `YIELDS_MISSING` | ohne `if` | V „if ist mit …“, R „if bleibt …“ |
| M14 | `operation` | pseudonymisiert vor `exists` unbestimmt | V „Pruefall liest …“, V „pseudonymisierter Wert …“, R „pseudonymisierter Wert …“ |
| M15 | `equal` | ungleiche Art ungleich statt Typfehler | V „Werte der Sicht …“ |
| M16 | `numberIn` | `equals` statt Zahlenwert | V „je Familie …“ |
| M17 | `compare` | `DATE` stets gleich | V „je Familie …“ |
| W1 | `ModelCaseReader.value` | `BOOLEAN` als Zeichenkette `"true"` | V „BOOLEAN im Pruefall …“, V „je Familie …“, V „Werte im Pruefall …“ |
| C87 | ebenda | `BOOLEAN` stets falsch | V „BOOLEAN im Pruefall …“, V „je Familie …“, V „Werte im Pruefall …“ |
| C88 | ebenda | `BOOLEAN` stets wahr | V „BOOLEAN im Pruefall …“, V „je Familie …“, V „Werte im Pruefall …“ |
| C89 | ebenda | Nicht-Wahrheitswert als wahr | V „Werte im Pruefall …“ |
| W2 | ebenda | Form der `UUID` ungeprüft | V „Werte im Pruefall …“ |
| W3a | `date` | Jahr 0000 angenommen | V „Werte im Pruefall …“ |
| W3b | ebenda | Form `JJJJ-MM-TT` ungeprüft | V „Werte im Pruefall …“ |
| W3c | ebenda | ungültiger Tag als 1970-01-01 | V „Werte im Pruefall …“ |
| W4 | `constant` | fremde Konstante angenommen | V „Werte im Pruefall …“ |
| W5a | `listValue` | `@Size` ungeprüft | V „Werte im Pruefall …“ |
| W5b | ebenda | Element außerhalb von `TEXT` als leerer Text | V „Werte im Pruefall …“ |
| A3c | `attributes` | pseudonymisierter Wert als Klartext | V „Pruefall liest …“ |
| A3e | `ModelEvaluation.readAttribute` | pseudonymisierter Wert unbestimmt | V „Pruefall liest …“, V „pseudonymisierter Wert …“ |
| A5a | `MutationConditionReader.evaluate` | pseudonymisiert neben offenem Teil als Rest | R „pseudonymisierter Wert …“ |
| A5b | ebenda | fehlendes Argument stets unbestimmt | R „if bleibt …“, `MutationConditionMatrixTest` „offener Teil neben …“ |
| A5c | `readAttribute` | pseudonymisierter Wert unbestimmt | R „pseudonymisierter Wert …“ |
| N1 | `callType` `if` | nicht boolesche Bedingung am Argument `.args[0]` statt am Knoten (auf `9696ca452`) | T „if verlangt boolesche Bedingung …“ |
| N2 | `callType` Text | Typfehler einer Textfunktion am Argument statt am Knoten (auf `932c30bf6`) | T „Textfunktion nennt bei falschem Argumenttyp …“ |

**Benannt statt gebaut** (die DoD sagt es nicht zu):

- `eq`/`ne` zweier pseudonymisierter Werte über Gleichheitsformen (`SPEC-238` Nr. 1); Ausgang unbekannt (§1). Träger:
  [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md).
- `in`, `size`, `isEmpty`, `distinct`, Literale `ENUM` und `LIST<…>` → slice-308; `dateAdd`, `dateDiff`, Literal `DATE`
  → slice-309.
- Größe eines `UUID`-Werts nach `SPEC-460` Nr. 4 (16 Byte): Die Auswertung zählt seine UTF-8-Bytes wie bei `TEXT`, weil
  der Wert der Sicht ein `TypedValue.Text` ist. Unterhalb von `ENGINE_MAX_VALUE_BYTES` ohne Wirkung.

**Kriterien der `LH-*` im Bezug gegen den Weg:**
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary (Verbot und fehlender Wert): A2 und
A3 halten fehlend und unbekannt unter den neuen Funktionen. Negative (nicht auswertbar): A4. Die übrigen Kriterien
dieser Anforderung berührt der Weg nicht (Wege, Aktivierung, Mandant, Vorteile).
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary (Regeln):
T8 und T9 für die Annahme im Modell; das „reproduzierbare Ergebnis“ des Vergleichs zweier Werte steht oben als
benannt. Negative (Wert für die Policy): unberührt, `proposedProtected` bleibt wie es ist.

**Lesart:** `if` verlangt zwei Zweige genau desselben Typs, ohne Umwandlung `INTEGER` nach `DECIMAL` — wie `coalesce`
im Modell und `if` im Leser der Regeln (`blf-rules`). So bleibt der Typ eines Restausdrucks statisch, wie
slice-391 Frage 4 für `SPEC-386` Nr. 4 a) voraussetzt.
Das ist eine Lesart, keine Festlegung: `SPEC-460` Nr. 5 nennt die Umwandlung `INTEGER` nach `DECIMAL`, Nr. 6 sagt
nicht, ob sie für `T, T` von `if` gilt. Frage an den Architect in §6.

**Gelesen wurden:** `SPEC-186` Nr. 1 bis 7, `SPEC-460` Nr. 1 bis 11, `SPEC-384` Nr. 1 bis 4, `SPEC-385` Nr. 1 bis 11,
`SPEC-238` Nr. 1, slice-391 §3 und §7, slice-343 §3 und §6 (Archiv), slice-308 und slice-309 §1 und §2.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) liegt in `done/`,
weil seine Frage 1 festlegt, wo dieser Slice den Vergleich angleicht. Kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`; aus `wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Familien passen nicht in einen Lauf; dann teilt der
  Planner nach Familien.
- `in-progress` → `open` (blockiert): Die Auswertung einer Familie braucht slice-307, slice-308 oder slice-309, der
  noch nicht in `done/` liegt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Neue Operatoren in der Auswertung des Modells erweitern, was eine Regel erlauben kann; ein Fehler dort gewährt ein
  Recht. Jede Familie braucht deshalb einen `DENY`-Fall.
- Frage an den Architect (Lesart in §3, Verifikation F-4): Gilt die Umwandlung `INTEGER` nach `DECIMAL`
  (`SPEC-460` Nr. 5) für die Zweige von `if` und die Argumente von `coalesce`? Der Code weist sie ab wie der Leser der
  Regeln. Träger:
  [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md).
- Frage an den Architect (Review F-5): `SPEC-460` Nr. 10 a) sagt für jede Funktion außer `exists`, `isNull` und
  `coalesce` ein fehlendes Ergebnis zu; `ExpressionValues` liefert es allein für Rechen- und Textfunktionen und `if`.
  Vergleich, Logik und `containsItem` mit fehlendem Argument bleiben unbestimmt, sodass `isNull(eq(x, fehlend))`
  unbekannt ist statt wahr. Ob `SPEC-385` Nr. 4 diese Lesart trägt, entscheidet der Architect; das Verhalten bestand
  vor diesem Slice. Träger:
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md).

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

**Belege:** [Code-Review](../../../reviews/2026-12-18-slice-364-code.md) (`b919a8426`),
[Verifikation](../../../reviews/2026-12-18-slice-364-verifikation.md) (`b919a8426`, eigener Kontext),
[Nachschau](../../../reviews/2026-12-18-slice-364-nachschau.md) (`96dc50db2`). Eine weitere Nachschau gibt es nicht;
die Closure hat die Korrekturen zu N-1 und N-2 selbst gelesen (unten).

**Prüfung der Closure zu N-1 und N-2** (lesend, Stand `fa4dc748b`):

- N-1, `SPEC-387` Nr. 9 b) (1): Allein `add` bis `toNumber` nennen das Argument, jede andere Funktion ihren Knoten.
  `ModelExpressionTypes.callType` meldet für `if` beide Verstöße (Bedingung, Zweige) an `path`, dem Knoten des `if`.
  Die Textfunktionen melden über den Rückruf von `TextExpressions.resultType` ebenfalls an `path`. Den Index des
  Arguments verwirft der Rückruf, die Rechenfunktionen gehen weiter über `arithmeticType`. Ein pseudonymisiertes
  Argument meldet an `.args[i]`, dem Knoten des `attr`, wie die Stelle es für `attr` sagt. T1/T2 erwarten
  `$node.args[0]`, den Knoten des `if` unter `eq`. T10 erwartet für `concat`, `lower` und `length` den Knoten der
  Funktion, für `startsWith` den Wurzelknoten, für die falsche Zahl `args` und für `add` mit `TEXT` `.args[1]`. Die
  Planmatrix T2 sagt „Verstoß am Knoten von `if`“, T10 steht in Matrix und Fällen. Mutationen N1 und N2 sind rot
  (`e2ad261fc`). **Geschlossen.**
- N-2: Die Tags, die die Commits des Slice setzen, nennen `SPEC-186` Nr. 3, 5 und 7, `SPEC-384` Nr. 4 a), d) und
  e) (4), `SPEC-385` Nr. 4 und 6, `SPEC-386` Nr. 4 a), `SPEC-387` Nr. 9 b) (1) und `SPEC-460` Nr. 2, 4, 5, 6, 7 und
  10. Jede steht im Kopf („Berührte Spec-Stellen“, geändert in `9696ca452`). **Geschlossen.**

**Läufe der Closure** (Zweig `slice-364`):

- Merge von `main` `3d249e23c` (allein Planungsdokumente und eine ADR, kein Konflikt).
- `make gates` (8 GB) auf `3d249e23c`: Exit 0, `stempel-check: Selbstprobe und Stempel gueltig`, 47 von 49
  stempelbaren Einheiten übernommen. Es entstanden keine Stempel und keine Messdateien.
- `make stempel-check` im selben Lauf nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel;
  `make integration-test` war nicht nötig
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- `make spec-abdeckung` (3 GB) nach dem Merge: Exit 0, 0 Befunde. Die Matrix ist byte-gleich mit der aus `fa4dc748b`,
  die drei Integrationseinheiten stehen auf „Einheit PASS“. Es gibt keinen neuen Commit der Matrix.
- E2E: kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Der Diff gegen `main` liegt allein unter
  `blf/core/blf-policy/`, `blf/domain/blf-model/src/main/`, `docs/` und `stempel/`. Er berührt nichts unter
  `referenzanwendung/`, nicht den Rahmen nach `SPEC-513` Anm. 6 Satz 3 (`build-logic/`, `settings.gradle.kts`,
  `build.gradle.kts`, `gradle/`) und kein Skript eines E2E-Targets. Deshalb lief kein E2E-Target.
- `make gates` und `make docs-check-host` nach den Commits der Closure: siehe Abschluss unten.

**Ausgang je Befund:**

| Befund | Ausgang |
|---|---|
| Code F-1 (MEDIUM, Tags `if` und A1) | behoben vor der Nachschau; Folgebefund N-1 |
| Code F-2 (LOW, Zeilen über 120) | behoben (Nachschau: höchstens 117) |
| Code F-3 (INFO, Bedienungsdoku „unbekannt“) | weiter offen, Träger [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md); der Satz beschreibt das gebaute Verhalten wie der Satz davor die Abweisungen und sagt nichts Falsches zu; die DoD von slice-556 zieht ihn nach |
| Code F-4 (INFO, Matrix vor den Stempeln) | behoben in `96dc50db2`; nach dem Merge unverändert |
| Code F-5 (INFO, fehlender Wert in Prädikaten) | weiter offen, Träger [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md) (Satz in §1 und DoD übernommen, `abd59e233`) |
| Verifikation F-1 (LOW, Matrix) | behoben in `96dc50db2` |
| Verifikation F-2 (INFO, Gate-Nachweis) | entfallen: Der Nachweis der Closure deckt den Merge-Stand und die Commits danach |
| Verifikation F-3 (LOW, Träger fehlt) | behoben: [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md) in `abd59e233` |
| Verifikation F-4 (LOW, Lesart `if`) | weiter offen, Träger [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md) b) |
| Verifikation F-5 (INFO, DoD von slice-308) | behoben: DoD-Zeile 1 von slice-308 nennt Funktionen und Literale im Modell (`abd59e233`); slice-309 trägt die Übernahme in DoD 1 und 2 |
| Verifikation F-6 (INFO, Kopf) | behoben über N-2 |
| Nachschau N-1 (MEDIUM, Feldpfad) | behoben in `9696ca452` und `932c30bf6`, Fall T10, Mutationen N1 und N2 rot; von der Closure gelesen (oben) |
| Nachschau N-2 (INFO, Kopf gegen Tags) | behoben in `9696ca452`; von der Closure gelesen (oben) |

**Risiken aus §6:**

- Neue Operatoren gewähren ein Recht: **entfallen.** Jede neue Familie hat neben `ALLOW` einen `DENY`-Fall (A1, A3).
  Die Verifikation hat die Orakel nachgerechnet.
- Frage zu `INTEGER` nach `DECIMAL` bei `if` und `coalesce`: **eingetreten** als Spec-Lücke, Träger
  [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md).
- Frage zu `SPEC-460` Nr. 10 a) gegen den Code: **eingetreten** als Abweichung des Bestands, Träger
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md).
  Die Spezifikation ist das Zielbild. Der Code folgt ihr, oder der Architect korrigiert sie.

- **Was hat funktioniert:** Die Messung vor dem Code (§3) hat die Familien Sammlung und Datum vor dem ersten Diff an
  ihre Träger gegeben. Die Matrix der Stände trug die Fälle. Jede Probe der Mutationstabelle war rot.
- **Was ging anders als geplant:** Zwei Runden fanden dieselben zwei Klassen (Tag gegen Stelle, Kopf gegen Tags). Die
  erste Korrektur prüfte die genannten Tags, nicht jeden Tag gegen den Wortlaut seiner Stelle. Ein Feldpfad, den die
  Lesart des Plans setzte (T2 „an `.args[0]`“), widersprach `SPEC-387` Nr. 9 b) (1). Der Code folgt jetzt der Stelle.
- **Steering-Loop-Eintrag:** benannte Spec-Lücke: Gleichheit zweier pseudonymisierter Werte im Modell (`SPEC-385`
  schweigt, `SPEC-238` Nr. 1 gilt nur für Regeln) und Umwandlung `INTEGER` nach `DECIMAL` bei `if` und `coalesce`
  (`SPEC-460` Nr. 5 und 6), beide mit Träger slice-556. Dazu die Abweichung des Codes von `SPEC-460` Nr. 10 a) mit
  Träger slice-375. Gezählt, nicht verkörpert.
- **Beobachtungs-Register (`../observations/`):** je `evidence/slice-364.md` ergänzt in
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (41×), `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (24×),
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (12×), `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (11×),
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (32×), `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (10×),
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (23×), `BEO-ALL/dod-wortlaut-hinter-dem-ziel` (5×),
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (43×). Keiner erreicht mit diesem Slice genau 3×.
- **Folge-Slices:**
  [slice-556](../in-progress/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md)
  (neu); [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md),
  [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md) und
  [slice-309](../open/slice-309-datums-regelausdruecke-anbinden.md) mit übernommenem Satz.
- **Validator:** n/a. Der Slice gleicht Code an die Spezifikation an. Der Wert für Modellautoren steht in
  `docs/user/autorisierung-einrichten.md`.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (verkörpert, `AGENTS.md` §3.9) — zwei Kodierungen
eines Werts.

Alle berührten Sub-Areas GF.
