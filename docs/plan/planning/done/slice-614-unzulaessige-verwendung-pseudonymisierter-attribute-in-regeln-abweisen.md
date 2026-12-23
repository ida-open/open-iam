# Slice slice-614: Unzulässige Verwendung pseudonymisierter Attribute in Regeln und Prozessen abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Boundary,
Regeln) · [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (angenommen; ihre
Fitness-Tests trägt ein anderer Slice, §3) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) (Sollform der
Typentscheidung)

**Berührte Spec-Stellen:** `SPEC-238` Nr. 1 · `SPEC-186` Nr. 5 · `SPEC-460` Nr. 1 und Nr. 5 · `SPEC-401` Nr. 1 e) ·
`SPEC-041` d) · `PSEUDO-E2E-005` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-614.

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Paket, das den Wert eines pseudonymisierten Attributs anders verwendet als mit `exists`, `isNull` oder
`eq`/`ne` gegen dasselbe Attribut, wird bei Übergabe und Aktivierung abgewiesen. Das gilt für Bedingungen, berechnete
Attribute und Prozessfelder.

**Herkunft:** Befund des Architects aus
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md), am Code bestätigt auf
`8e8e14c2b` und auf `main` (`979674db7`): Dort fragte `RuleChecker.attrType` `pseudonymization` allein bei einem
Relationspfad ab, und `ValueType` trug nicht, von welchem Attribut ein Wert stammt. `lower(geheim)` und
`eq(geheim, "Literal")` wurden deshalb veröffentlicht. Es gibt noch kein Release.

**Warum ein eigener Slice:** Die Abweisung ist eine Prüfung bei der Übergabe und hängt nicht an den Gleichheitsformen.
Sie kann vor [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) gebaut werden.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Freigabe der Relationspfade: Die Sperre in `attrType` bleibt, auch für die zulässigen Formen, weil der
  Evaluator noch nicht über Gleichheitsformen vergleicht —
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md),
  im `when` von `DECIDE` und in Befehlsfeldern
  [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
- Keine Änderung am Evaluator —
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md).
- Keine Prüfung von `REJECT` — [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) führt
  sie; er übernimmt beim Einarbeiten von `main` die Prüfung von hier und behält eine einzige.
- Keine Ausgabe in `REQUEST_ACTION` und keine Werte in `DECIDE` — die Regelsprache des Codes kennt `REQUEST_ACTION`
  nicht, und `DECIDE` trägt nur feste Texte;
  [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md)
  bindet die Wirkungen an und benutzt diese Prüfung.
- Keine Prüfung der Parameter von `INVOKE_ACTIVITY` — das Lesen des Pakets weist diesen Schritt heute ab;
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) lässt ihn zu und benutzt diese
  Prüfung.
- Keine Prüfung von `result` in Prozessausdrücken —
  [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md).
- Keine Änderung am Berechtigungsmodell — `ModelExpressionTypes` hält die Regel dort bereits.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Regeln:** In `when` und im Ausdruck eines berechneten Attributs ist der Wert eines pseudonymisierten Attributs
      ohne Pfad nur in den drei zulässigen Formen möglich. Alles andere endet mit `RULE_PACKAGE_REJECTED` und dem
      Ausdruckspfad; der aktive Stand bleibt, wie er war. Die Meldung nennt kein Literal der Regel.
- [x] **Prozessausdrücke:** Dieselbe Prüfung gilt für die Felder von `APPLY_COMMAND` samt `properties.*`; ein Verstoß
      endet mit `PROCESS_DEFINITION_INVALID` und dem Ausdruckspfad. Ein pseudonymisiertes Attribut als Ziel eines
      zulässigen Werts bleibt erlaubt.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | `ValueType` führt das geschützte Attribut (Typ und `attributeId`); Prüfung an jedem Aufruf, am Ergebnis von `SET_CALCULATED` und an Prozessfeldern; KDoc |
| `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/PseudonymizedAttributeUseTest.kt` | neu | Zellen R1 bis R8 und P1 bis P4 |
| `blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalogTest.kt` | update | Zelle K1 |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RuleStandsLoadCheckTest.kt` | update | Zelle K2 |
| `tools/repo/process-proof/soll.tsv`, `tools/repo/process-proof/ExpressionProofPolicy.java`, `harness/sensors/process-proof-check.md` | update | Der Nachweis führt `RuleChecker` samt seinen Klassen als Sollform; die Auswahl nimmt `resultType` und `validateProtectedArguments` auf, weil die Typentscheidung jetzt über sie läuft. Das Delta wird vor dem Fortschreiben gelesen |
| `docs/user/regelpakete.md` | update | Zulässige Verwendung pseudonymisierter Attribute und Fehlercodes |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/test.md`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen; die Zeile von `make test` in `harness/README.md` §Sensors verlinkt die Beschreibung und bleibt, ihre Zelle ist an der Längengrenze |

**Gemeinsame Dateien:** `RuleChecker.kt` ändern auch
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) und
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md). 566 liegt auf `main`; dieser
Slice geht vor 302 nach `main`. Der Zweig von 302 führt den passenden Aufbau
(`ValueType.protectedAttribute`, `validateProtectedArguments`) schon für `REJECT`; der Implementer liest ihn und baut
denselben Aufbau für alle Ausdrücke.

**Matrix nach Klassen** (alle Zellen in `make test`; R und P je für `DETERMINISTIC` und `TOKENIZED`):

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| R1 | `exists(a)`, `isNull(a)`, `eq(a, a)`, `ne(a, a)` ohne Pfad, in `when` und im berechneten Attribut, auch verschachtelt: `if(exists(a), …)`, `if(eq(a, a), …)`, `coalesce(eq(a, a), false)`, `and` | angenommen; Graph nennt das gelesene Attribut | jede Verwendung wird abgewiesen; `coalesce(eq(a, a), false)` gilt als Weitergabe des Werts |
| R2 | `eq`/`ne` mit Literal, je Argumentstelle | abgewiesen, Pfad des geschützten Arguments; die Meldung nennt das Literal nicht | nur das erste Argument wird geprüft; die Meldung gibt den Ausdruck aus |
| R3 | `eq`/`ne` mit anderem pseudonymisierten Attribut, mit gewöhnlichem Attribut gleichen Typs | abgewiesen | Vergleich „beide geschützt“ statt „dasselbe Attribut“ |
| R4 | Ordnung `lt`, `le`, `gt`, `ge` mit demselben Attribut | abgewiesen | Ausnahme gilt für jeden Vergleich |
| R5 | Je Familie jede Operation, die `TEXT` annimmt: Text, `toText`, `toNumber`, `in` mit Literalliste, `containsItem`, die Einheit von `dateAdd` und `dateDiff`; dazu `isNull(lower(a))` | abgewiesen; die Menge kommt aus der Liste der Operationen, nicht aus dem Prüfer | eine Familie ist ausgenommen |
| R6 | `if` und `coalesce`: geschützter Wert je Zweig bzw. Argument, etwa `if(exists(a), a, "x")` und `coalesce(a, "x")`, auch mit demselben Attribut | abgewiesen | Schutz geht am Ergebnis verloren und niemand meldet ihn |
| R7 | Wert als Ergebnis von `SET_CALCULATED` | abgewiesen, Pfad `effect.value` | Ergebnis wird nicht geprüft |
| R8 | Zulässige und unzulässige Form über einen Relationspfad; `eq` mit einer Seite über einen Pfad; `size`, `distinct`, `isEmpty` über einen Pfad | alle abgewiesen wie bisher | Sperre entfällt |
| P1 | Feld eines Befehls liest den geschützten Wert unmittelbar oder in einer Funktion | `PROCESS_DEFINITION_INVALID`, Pfad des Felds | nur Regeln werden geprüft |
| P2 | `properties.*` bei `CREATE_OBJECT` und `UPDATE_OBJECT` liest ihn, auch für dasselbe Zielattribut | `PROCESS_DEFINITION_INVALID` | gleiches Attribut gilt als zulässig |
| P3 | `properties.*` setzt ein pseudonymisiertes Ziel mit Literal oder gewöhnlichem Attribut | angenommen | Ziel wird wie eine Lesung behandelt |
| P4 | Feld vom Typ `BOOLEAN` mit `exists(a)` bzw. `eq(a, a)`; `if` mit einem davon als Bedingung | angenommen | Schutz geht auf das Ergebnis `BOOLEAN` über |
| K1 | Übergabe und Aktivierung eines unzulässigen Pakets bei aktivem Vorgänger | abgewiesen und auditiert; aktiver Stand und gespeicherte Stände unverändert | Prüfung nur bei der Übergabe oder nur bei der Aktivierung |
| K2 | Laden eines schon gespeicherten unzulässigen Stands mit gültigem `digest` | `RULE_SNAPSHOT_UNAVAILABLE`, kein Abweisungsereignis | Laden überspringt die Prüfung |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-238` Nr. 1: nur `exists`, `isNull`, `eq`/`ne` mit demselben Attribut | R1, R3; über Pfade [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md), im `when` von `DECIDE` und in Befehlsfeldern [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| Nr. 1: jede Ausdrucksfunktion, jeder andere Operator | R4, R5, R6 |
| Nr. 1: Vergleich mit Text-Literal | R2 |
| Nr. 1: Eingabe eines berechneten Attributs | R7, R5, R6; zulässig sind Ausdrücke, die `a` nur in R1 lesen |
| Nr. 1: Ausgabe in `DECIDE` oder `REQUEST_ACTION` | Ausnahme: im Code nicht ausdrückbar — [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) |
| Nr. 1: `RULE_PACKAGE_REJECTED` mit Ausdruckspfad bei der Veröffentlichung | R2 bis R7, K1 |
| Nr. 1: Vergleich über Gleichheitsformen, `EVALUATION_ERROR` | Ausnahme: Laufzeit — [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| Nr. 1: Die Positivliste der Funktionen wird nicht erweitert | R5: Die Menge der Operationen im Fall ist die der Regelsprache; der Slice ergänzt keine |
| Nr. 1: Bedingung eines Berechtigungsmodells | Ausnahme: gebaut, `blf-policy` |
| Nr. 1: Formen `T1` ohne Gleichheitsformen verglichen; Vorschau der Policy | Ausnahme: Laufzeit — [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| Nr. 1 a) bis f): Leseweg, Sichtbarkeit, gesetzte Werte, Formen, Ausfall | Ausnahme: Laufzeit — [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md), [slice-630](../in-progress/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md), [slice-631](../open/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md) und [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md); gesetzte Werte [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, alle Zeilen | Ausnahme: Keine prüft die Übergabe. Komposition, Werte, Sicht und Ausfall der Engine: [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md); `PDS-CT-07`: [slice-630](../in-progress/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) und [slice-631](../open/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md); Ausfall im Prozesskern: [slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); Start und a-check: [slice-634](../open/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md); frühere Version: [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md); E2E: [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function „Regelpaket-Prüfung“ (`make rule-package-check`): ungültige Ausdrücke vor der Veröffentlichung abgelehnt | K1, R2 bis R7 in `make test`; das genannte Target gibt es nicht. Zyklische Ausdrücke: Ausnahme, gebaut und hier unverändert |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function „Security-Negativtest“ (`make security-negative-test`): ungültige Regelpakete abgelehnt | K1 in `make test`; das genannte Target gibt es nicht. Ressourcenerschöpfung: Ausnahme, die Grenzen der Auswertung ändern sich nicht |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function „Regel-E2E“: `REG-E2E-003` bis `REG-E2E-007`, `REG-E2E-014` | Ausnahme: Kein Szenario verwendet ein pseudonymisiertes Attribut; E2E zu diesem Gegenstand ist `PSEUDO-E2E-005`, [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), Fitness Function, Zeile 1 (gebaute Form der Hauptartefakte nach `SPEC-082`) | `make process-proof-check` in `make gates`: `resultType` und `validateProtectedArguments` in der Auswahl, Sollform neu, kein Eintrag entfällt ersatzlos |
| [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), Fitness Function, Zeile 2 (Portvertrag und regulärer Nachweis: `make test`, `make contract-test`, `make integration-test`, `make gates`, E2E der Closure) | R1 bis K2 in `make test`; die übrigen Targets bleiben grün. Ausnahme E2E: Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 |
| `SPEC-186` Nr. 5: gilt in allen Ausdrücken, die Menge ist geschlossen | R5, P1, P2 |
| `SPEC-186` Einleitung, `SPEC-460` Nr. 5, `SPEC-401` Nr. 1 a): Verstoß in einer Definition ist `PROCESS_DEFINITION_INVALID`, mit Pfad nach `SPEC-460` | P1, P2 |
| `SPEC-460` Nr. 1: Regeln, Felder und Parameter einer Prozessdefinition verwenden denselben Ausdruck | R1 bis R8, P1 bis P4 über dieselbe Prüfung; Parameter von `INVOKE_ACTIVITY`: Ausnahme, [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md); `condition` eines Modells: gebaut, `blf-policy` |
| `SPEC-401` Nr. 1 e) (5): ein `PseudonymizedValue` passt nicht zum Typ des Attributs | P2 |
| `SPEC-401` Nr. 1 e): Zielattribut darf pseudonymisiert sein | P3 |
| `SPEC-461`: `when` und Ausdruck je Wirkung | R1 bis R6 am `when` von `DECIDE` und am Wert von `SET_CALCULATED`, das kein `when` führt; `when` von `REJECT`: [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md), von `REQUEST_ACTION`: [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) |
| `SPEC-041` d): Inhalt beim Laden nicht mehr gültig | K2 |
| `PSEUDO-E2E-005`: Pakete mit `concat`, `lower`, Literal, berechnetem Attribut; aktiver Snapshot unverändert | R2, R5, R7, K1; der Lauf als E2E mit [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| `PSEUDO-E2E-005`, übrige Teile: Typdeklarationen; Anfrage an die Policy; Vergleich ohne gemeinsamen Schlüssel | Ausnahme: anderer Gegenstand — Prüfung der Typdeklaration und Policy sind gebaut; der Vergleich mit [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| DoD Regeln / Prozessausdrücke | R1 bis R8, K1, K2 / P1 bis P4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Produktstand von
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt auf `main` (erfüllt mit
`979674db7`). Die Freigabe des Operators hat der Koordinator am 2026-12-23 mitgeteilt. Fehlercode und Lesart hat der
Architect am 2026-12-22 bestätigt (§3, Satztabelle).
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) müssen nicht fertig sein; dieser
Slice geht vor 302 nach `main`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Prozessfelder gehen in einen eigenen Slice; die Regeln bleiben hier.
- `in-progress` → `open` (blockiert): Ein ausgeliefertes oder in einer Testkomposition benutztes Paket verwendet ein
  pseudonymisiertes Attribut unzulässig, und seine fachliche Aufgabe ist mit den zulässigen Formen nicht lösbar.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bekannte Lücke bis
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md), im
  Prozessschritt bis [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md):
  Nach der Vernichtung eines Schlüssels liefert der Evaluator für `eq(a, a)` noch „wahr“ und für `ne(a, a)` „falsch“;
  `SPEC-238` Nr. 1 verlangt ohne Gleichheitsform unter einem lesbaren Schlüssel `EVALUATION_ERROR` — **Ausgang:** weiter
  offen. Träger ist
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
  (Zellen V6 und C1), im Prozessschritt
  [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) (Zelle P2).
- Ein schon gespeicherter unzulässiger Stand lädt danach nicht mehr und hält seinen Mandanten an. Ohne Release gibt es
  keinen Bestand im Betrieb; betroffen sein können Fixtures und Testpakete. Auf `main` (`979674db7`)
  verwenden zwei Testpakete so deklarierte Attribute, beide zulässig: `ProzessUrheberDurchstichTest` mit
  `exists` (wie R1), `ObjektFallbackFixture` als Ziel eines Literals (wie P3) —
  **Ausgang:** entfallen. Außer den neuen Fällen und zwei Testklassen in `blf-rules` (`RuleCheckerRelationspfadTest` mit
  erwarteter Abweisung, `ObjectCommandCheckTest` als Ziel eines Literals) verwenden allein diese beiden Pakete solche
  Attribute, beide in zulässiger Form (gelesen; ihre E2E-Targets fährt dieser Slice nicht). Einen Bestand im Betrieb
  gibt es nicht.
- [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) führt auf seinem Zweig eine
  zweite, auf `REJECT` beschränkte Prüfung; bleiben beide stehen, laufen sie auseinander — **Ausgang:** weiter
  offen. Träger ist [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md), §1:
  Seine zweite Prüfung entfällt beim Einarbeiten von `main`.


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

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Ein Paket, das den Wert eines pseudonymisierten Attributs anders verwendet als mit
  `exists`, `isNull` oder `eq`/`ne` gegen dasselbe Attribut, wird bei Übergabe und Aktivierung abgewiesen. Das gilt in
  Bedingungen, berechneten Attributen und Befehlsfeldern samt `properties`. Ein schon gespeicherter unzulässiger Stand
  lädt nicht. Die Meldung nennt die Stelle, nicht das Literal.
- **Was ging anders als geplant:** Das Review fand, dass kein Fall die Einheit von `dateAdd` und `dateDiff` prüfte,
  obwohl KDoc und Sensor-Beschreibung jede Argumentstelle mit Text zusagten (F-1). Der Code wies sie schon ab; der Fall
  ist ergänzt (`232c832a5`). Beim Vorbereiten der Closure fehlte der übergebene Satz in den Plänen von slice-297,
  slice-302, slice-303 und slice-312; er steht jetzt dort.
  Die Satztabelle war beim Start unvollständig; die Zeilen zur Fitness Function der Prozessübergänge, `SPEC-460` Nr. 1,
  Positivliste und Laufzeit sind vor der Verifikation nachgetragen (`ca42d973d`).
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-614-review.md) mit Fix-Nachweis;
  [Verifikation](../../../reviews/2026-12-23-slice-614-verifikation.md): abschlussreif, V-1 bis V-5 mit der Closure
  behoben.
- **Mutationen:** jede Zelle unter ihrer Mutation rot, 34 vor dem Review; nach F-1 vier weitere zur Einheit der
  Datumsoperationen, alle rot (Fix-Nachweis im Review-Bericht).
- **Läufe an der Closure:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make test` | `8da526ae6` | 0 |
  | `make process-proof-check` | `ca42d973d` | 0 |
  | `make contract-test` | `ca42d973d` | 0 |
  | `make spec-abdeckung` | `ca42d973d` | 0 |
  | `make stempel-check` | `ca42d973d` | 0 |
  | `make gates` | `cebd58301` | 0 |

  Von `8da526ae6` bis `cebd58301` ändern sich nur Dokumente, Spezifikation und Stempel; `make gates` lief auf dem
  Endstand. Die Matrix aus `make spec-abdeckung` ist `cebd58301`.

  E2E läuft nicht: Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, weder `referenzanwendung/` noch den
  Rahmen noch ein Skript eines E2E-Targets.
- **Lerneintrag, neuer Sensor:** Eine neue Operation der Regelsprache macht `make test` rot, bis der Test sie als
  Operation mit Text, ohne Text oder mit eigenem Fall einordnet. So bleibt keine ohne Entscheidung zu geschützten
  Werten. Er hält die Einordnung, nicht ihre Richtigkeit: `dateAdd` und `dateDiff` standen zuerst bei „ohne Text“.
  liegt in `harness/sensors/test.md §Testbindung pseudonymisierter Attribute in Ausdrücken` · seit slice-614
- **Beobachtungs-Register:**
  [Kommentar gegen Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-614.md),
  [Benannt statt gebaut ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-614.md).
- **Finding-Klassen ohne eigene Beobachtung:** F-2 (Relationspfad bleibt gesperrt) trägt slice-615, im `when` von
  `DECIDE` und in Befehlsfeldern slice-635. F-3 (`attrType` außerhalb der Auswahl des Nachweises) halten zwei Mutationen
  in `make test`. F-4 (Matrix im Merge) ist mit dem
  Neuerzeugen erledigt.
- **Folge-Slices:** slice-615 (Vergleich über Gleichheitsformen, Relationspfade), slice-635 (Prozessschritt samt
  Relationspfaden), slice-636 (E2E zu `PSEUDO-E2E-005`), slice-297, slice-302, slice-303 und slice-312 (Prüfung an ihren
  Ausdrücken).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-rules` und Fälle
in `blf-catalog` und `blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-22, beim Start am 2026-12-23 gegen das
[Register](../observations/README.md) wiederholt: `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (die Sperre galt
nur für Pfade) und `BEO-ALL/abschliessende-liste-unvollstaendig` (Menge der Operationen in R5);
beim Start kam `BEO-ALL/tragende-stelle-ohne-fall` hinzu (jede Zelle nennt ihre Mutation).

Alle berührten Sub-Areas GF.
