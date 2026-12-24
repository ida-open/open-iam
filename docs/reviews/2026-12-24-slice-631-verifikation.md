# Verifikations-Report: slice-631 — Gleichheitsformen je Wert über die Lesesicht lesen — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-631`, Zweig `slice-631`, Basis `12d9f4fea`, drei Stände:

- `2a5261597`: Hauptgegenstand, alle Prüfungen unten, soweit nicht anders genannt.
- `fd438948a`: Nachtrag während der Verifikation, ändert allein `ReadableEqualityFormsTest.kt`. Gelesen und mit
  Mutationen geprüft.
- `acec7a367`: allein Plan §3, `slice-615` und der Review-Report. Gelesen.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-631` §1 bis §8, Pläne von `slice-615`, `slice-630` und `slice-635`, soweit sie die Operation nennen
- SPEC-388 Nr. 7, 7 a), 7 b), 7 d), 7 f) mit `PDS-CT-07`, SPEC-238 Nr. 1, SPEC-236 Nr. 3 a), SPEC-393,
  SPEC-542 Anm. 10 Nr. 7
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten
- Logs, Berichte und Gate-Nachweis des Implementers; der Review-Report vom selben Tag erst nach den eigenen Läufen

---

## Kritikalität

Beide Liefer-Punkte sind **sicherheitskritisch**. Eine Verletzung der Operation könnte Formen oder das Bestehen eines
Objekts eines anderen Mandanten zeigen
([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Eine Verletzung des Filters
ließe einen Vergleich über einen vernichteten Schlüssel zu
([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c)). Die Mutationen zu L3,
L4, L4a, L7 bis L10a und L11 sind deshalb selbst gefahren. L2, L12 und L13 sind lesend geprüft.

## DoD

| Punkt | Stand | Beleg |
|---|---|---|
| Liefer-Punkt Operation | erfüllt | PostgreSQL und Double setzen `valueEqualityForms` um. `PDS-CT-07` steht mit `PASS` im Bericht von `make contract-test` (Modul `memory`) und im Bericht der Integrationseinheit (Modul `postgresql`); im eigenen Lauf der Einheit ebenfalls grün |
| Liefer-Punkt Filter | erfüllt | Code richtig auf beiden Ständen. Auf `2a5261597` fehlte der Beleg, dass die Menge lesbarer Schlüssel je Sicht gilt (V-1); auf `fd438948a` ist er vorhanden |
| Jede Zelle mit Fall, rot unter ihrer Mutation | erfüllt mit `fd438948a` und `acec7a367` | Tabellen unten. Die Grenzen zu L1 und L6 nennt der Nachtrag in §3 |
| Satztabelle stimmt mit dem Stand überein | erfüllt | Abschnitt „Sätze der Festlegung“ |
| `@spec` und Matrix | erfüllt auf `2a5261597` | Erneute Erzeugung in der Kopie ändert die Matrix nicht, die Fallliste ist bytegleich. `fd438948a` bringt einen Fall mehr: Matrix **neu erzeugen** |
| `make stempel-check` ohne ungültige Integrations- oder Generator-Einheit | erfüllt auf `2a5261597` | Im Klon selbst gefahren, ohne Docker: „Selbstprobe und Stempel gueltig“, keine Einheit genannt. Für den Stand auf `main` **erneut nötig** |
| E2E bei Auslöser | **ausstehend, Auslöser bestätigt** | Abschnitt „E2E-Auslöser“ |
| `make gates` grün | erfüllt auf `2a5261597` | Abschnitt „Gate-Nachweis“. Für `fd438948a` und den Stand nach dem Merge **ausstehend** |
| Review | erfüllt der Sache nach | Report liegt mit `acec7a367` vor, nicht blockierend; F-1 ist mit `fd438948a` behoben |
| Closure-Notiz, Beobachtungs-Register, Ausgang des Risikos | **ausstehend** | §6 und §7 „bei der Closure“ |
| Drei Paarungen | **ausstehend** | Sache der Wellen-Closure |

Keine Zeile der DoD sagt etwas zu, das §1 oder `slice-630` ausschließt. Im Produktivcode rufen allein der Dekorator und
die Lesesicht von PostgreSQL die neue Operation; Engine und Policy rufen sie nicht, wie §1 es verlangt.

## Sätze der Festlegung

| Satz | Code | Fall |
|---|---|---|
| SPEC-388 Nr. 7: Signatur, Ordnung nach `keyId`, `null` ohne Objekt | Port wie vorgegeben; `ORDER BY … COLLATE "C"` | L1, L4, L11 |
| 7 a): liest eigene Schreibvorgänge der Transaktion | Zugriff über `transaction` der Sicht, kein gehaltener Stand | L5, auch mit eigener Verbindung selbst rot gefahren |
| 7 b): Formen unter `form`, auch wenn nicht der geltende Wert; sonst leere Liste bzw. `null` | Objekt und Formen aus einer Anweisung | L1, L3, L4 |
| 7 b): anderer Mandant ist wie unbekannt; SPEC-238 Nr. 1 b) | Mandant am Objekt und an den Formen gebunden, Geltungsraum vor der Anweisung geprüft | L4, L4a, L11 |
| 7 b): allein lesbare `MAC`-Schlüssel, ab der Vernichtung; SPEC-236 Nr. 3 a) | Filter über Zweck, `destroyedAt` und Bestand in `keys`, je Sicht | L8, L10, L10a |
| 7 b): `INSTALLATION` ergibt `null`, ohne `keys` | erster Schritt des Filters | L7 |
| 7 b): Ausfall und Frist werfen, nie eine verkürzte Liste, nicht gehalten; SPEC-393 | `POLICY_UNAVAILABLE`, auch wenn die Quelle `null` nennt | L9, L9a |
| 7 b): Der Persistenzadapter filtert nicht | keine Kenntnis von `keys` | `PDS-CT-07` läuft ohne Dekorator |
| 7 b): Klartext nie | `EqualityForm` führt allein `keyId` und `form` | Ausnahme im Plan begründet |
| `PDS-CT-07`, Aufbau und Orakel | jeder Teil im Rumpf des Falls vorhanden; dazu anderer Typ, anderes Attribut und Mandant B mit drittem Schlüssel | L1 bis L6, L4a |

Die sechs Mutationen der Zeile `PDS-CT-07` in
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) haben alle einen roten Fall: die früheren
Zeilen entfernen am Double (lesend), die übrigen fünf in der Integration (unten).

## Selbst gefahren

Klon außerhalb des Repos, danach gelöscht. Die Mutationen sind in der Kopie umschaltbar eingebaut; ein zusätzlicher Fall
fährt die Testklassen bzw. den ganzen Vertrag `policy-data-source` je Mutation einzeln. Ohne Mutation war jeder Lauf
grün. Fünf Gradle-Läufe, davon einer mit `make integration-test-blf-persistence-postgresql`.

### Objektspeicher und Lesesicht in PostgreSQL, Stand `2a5261597`

| Zelle | Mutation | Unit | `PDS-CT-07` gegen PostgreSQL |
|---|---|---|---|
| L4a | Mandant an den Formen entfernt | rot | rot, A nennt die Form unter dem dritten Schlüssel |
| L4, L4a | Mandant am Objekt entfernt | rot | rot |
| L3 | Objekt in der Bedingung der Formen entfernt | rot | rot |
| L1 | Ablageform nicht gebunden | rot | rot |
| L4 | leere Liste statt `null` | rot | rot, „für eine unbekannte Kennung“ |
| L3 | `JOIN` statt `LEFT JOIN` | rot | rot |
| L11 | Geltungsraum nicht geprüft | rot | grün, der Vertrag bildet diesen Aufruf nicht |
| L11 | Mandant entfernt, Attribut ohne Formtabelle | rot | **grün** (V-2) |
| L11 | Typ nicht geprüft | rot | grün, der Vertrag kennt keinen nicht registrierten Typ |
| L1, L11 | ohne `ORDER BY` | rot | grün, Grenze des Belegs |
| L1 | absteigende Ordnung | rot | rot |
| L5 | Lesen aus eigener Verbindung | nicht gefahren | rot, „nach der Rückkehr des Werts in derselben Transaktion“ |
| L6 | `removeForms` nur am geltenden Stand | rot | rot |
| L6 | Formen je Wert beim Löschen stehen gelassen | rot | rot, `OBJECT_REFERENCED` |

### Dekorator, `ReadableEqualityFormsTest`

| Zelle | Mutation | `2a5261597` | `fd438948a` |
|---|---|---|---|
| L8 | Filter fehlt an der neuen Operation | rot | rot |
| L8 | `destroyedAt` ungeprüft | rot | rot |
| L8 | Zweck ungeprüft; Schlüssel, der in `keys` fehlt, bleibt | beide rot | — |
| L7 | `INSTALLATION`: Formen der Quelle; `keys` gerufen; leere Liste | alle drei rot | — |
| L9 | Ausfall als leere Menge; Ausfall gehalten; ungefiltert bei Ausfall | alle drei rot | — |
| L9a | `keys` allein bei gefundenem Objekt | rot | — |
| L10 | zweites Lesen in einer Sicht; `null` wird zur leeren Liste | beide rot | — |
| L4a | `keys` eines anderen Mandanten gelesen | rot | — |
| L10a | Menge im Dekorator gehalten, gemeinsam für alle Mandanten; nur neue Operation, beide Operationen | **beide grün** (V-1) | beide rot |
| L10a | Menge im Dekorator gehalten, je Mandant; nur neue Operation, beide Operationen | **beide grün** (V-1) | beide rot |

„—“: auf `fd438948a` nicht wiederholt; Produktivcode und die betroffenen Fälle sind unverändert.

### Lesend geprüft

- **L2:** Verletzung „nur die Formen der ersten Mutation“ am Double, mit eigener Meldung zum zweiten Objekt.
- **L12:** Vorher- und Nachherbild reichen Typ, Objekt, Attribut und Form durch; der Fall prüft Antwort und Argumente.
- **L13:** `ModelCaseState`, `NoPolicyData` und `BlfObjectPolicyData` liefern leere Liste oder `null`, `null` bzw.
  `PORT_NOT_CONFIGURED`; je ein Fall.
- **Double:** neun Verletzungen der Lesesicht und sechs des Objektspeichers verlangen genau `PDS-CT-07` als roten Fall
  und die passende Meldung.

## Vom Implementer genannte Lücken

| Lücke | Bewertung | Im Slice zu schließen? |
|---|---|---|
| Ordnung in PostgreSQL nur im Unit-Fall rot | Bestätigt. Ohne `ORDER BY` liefert der Primärschlüssel zufällig geordnet, ein Integrationsfall dazu wäre nicht verlässlich. Die absteigende Ordnung wird in der Integration rot, der Fall misst die Ordnung also | nein; als Grenze in §3 nennen, im Nachtrag geschehen |
| Löschfall endet am Fremdschlüssel | Bestätigt und unschädlich. Der Fremdschlüssel lässt keine Formzeile ohne Objekt zu, der Vertragsfall ist rot. Die Zählung wird am Double rot | nein; Grenze in §3, im Nachtrag geschehen |
| L5 mit eigener Verbindung nicht gefahren | **Geschlossen:** hier gefahren, rot an der erwarteten Stelle | nein; der Nachtrag kann diesen Lauf als Beleg nennen |
| Fremder Geltungsraum ohne Mutation | **Geschlossen:** im Review und hier rot in `rejectsForeignScopesBeforeAnyStatement` | nein |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM, **behoben mit `fd438948a`** | Auf `2a5261597` zeigt kein Fall, dass die nächste Sicht desselben Dekorators `keys` neu liest. Vier Mutationen, die die Menge im Dekorator halten, bleiben grün; die Komposition hält einen Dekorator über die ganze Laufzeit. Unabhängig vom Review gefunden, dort F-1. Der neue Fall L10a färbt alle vier rot und prüft auch den zweiten Mandanten | SPEC-388 Nr. 7 b); DoD Filter | `ReadableEqualityFormsTest.kt`, `decorated` | ja | Fall baut den Gegenstand neu statt ihn weiterzubenutzen |
| V-2 | LOW | `PDS-CT-07` fragt ein Attribut ohne Gleichheitsformen allein am eigenen Objekt ab. Nennt ein Adapter für ein solches Attribut die leere Liste zu einem Objekt eines **anderen** Mandanten, verrät er dessen Bestehen, und der Vertrag bleibt grün. In PostgreSQL hält es der Unit-Fall zu L11; ein fremder Adapter hat allein den Vertrag. Eine Zeile genügt: `onlyB` mit Attribut `name` erwartet `null` | SPEC-388 Nr. 7 b); [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | `PolicyValueFormsCase.kt`, `run` | ja, Mutation oben | Vertragsfall prüft die Trennung nur auf einem Zweig |
| V-3 | INFO | Das KDoc zum Fristfall sagt „endet nach `POLICY_MAX_DURATION`“. Belegt ist, dass der Aufruf endet, nicht der Wert 1000 ms außerhalb einer Entscheidung. Der bestehende Fall zu `equalityForms` hat dieselbe Grenze, der Weg im Code ist derselbe | SPEC-393 | `ReadableEqualityFormsTest.kt`, „wartet hoechstens die Frist“ | nein | Grenze eines Belegs nicht benannt |

V-2 ist nicht blockierend, gehört aber in diesen Slice: Der Fall ist hier neu, und die Closure fährt Vertrag und
Integration wegen des Merges ohnehin neu.

## Plan gegen Code

| Bereich | Ergebnis |
|---|---|
| Dateien aus §3 | geprüft: Alle Kotlin-Dateien des Diffs stehen in der Tabelle und umgekehrt. `harness/README.md` nennt §3, der Diff ändert sie nicht; die Zeile zu `make contract-test` führt „Formen je Wert“ bereits, kein Nachzug nötig |
| Sensor-Beschreibungen | geprüft, ohne Befund: im selben Commit wie die Fälle, Aussagen stimmen |
| `docs/user/eigenen-adapter-schreiben.md` | geprüft, ohne Befund: leere Liste und `null` richtig getrennt |
| Ausschlüsse aus §1 | geprüft, ohne Befund: `equalityForms` verhält sich unverändert |
| Nachtrag zu `slice-615` (W3) | geprüft, ohne Befund: `afterEqualityForms` geht vor, passt zu SPEC-238 Nr. 1 c) |

## Gate-Nachweis, Stempel, Signaturstand

| Gegenstand | Ergebnis zu `2a5261597` |
|---|---|
| Gate-Nachweis | nennt Commit `2a5261597` und dessen Tree `5d23f5e72`; der Hash des Arbeitsbaums stimmte, selbst nachgerechnet. Mit `fd438948a` ist der Nachweis **überholt** |
| Log von `make gates` | 53 von 53 Test-Einheiten übernommen; letzter Schritt `stempel-check` grün; `umzugsbilanz` ohne bilanzpflichtigen Fall |
| Herkunft der Stempel | Der erste Lauf von `make test` war rot (Meldung einer Verletzung am Double), der zweite nach dem Commit `4b2b82c7f` grün; die Hashes seines Logs stehen in den Stempeln |
| Integration | drei Integrationseinheiten gefahren, zwei Generator-Einheiten; „5 Einheit(en) PASS“ |
| Signaturstand | Prüfung im Klon selbst gefahren, Exit 0; genau eine Zeile mehr |

## E2E-Auslöser

**Bestätigt.** SPEC-542 Anm. 10 Nr. 7 nennt jede Datei unter `referenzanwendung/`. Der Diff ändert dort
`BlfObjectPolicyData.kt`, `NoPolicyData.kt` und `PolicyLesesichtTest.kt`. Die Closure fährt `make e2e-embedded` und
`make keycloak-e2e-embedded` nacheinander auf dem Stand für `main`; andere E2E-Targets nennt `make help` nicht. Hier ist
kein E2E gefahren.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1, behoben |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Fall baut den Gegenstand neu statt ihn weiterzubenutzen · Vertragsfall prüft die
Trennung nur auf einem Zweig · Grenze eines Belegs nicht benannt

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte sind mit `fd438948a` belegt, im Produktivcode ist kein Fehler gefunden.
Die Closure ist noch nicht erfüllt.

**Vorschlag für den Ausgang von §6** (Testsicht reicht ungefiltert weiter): weiter offen, an `slice-615`. Heute ruft
weder Engine noch Policy die Operation, das Risiko kann nicht eintreten. Mit `slice-615` lesen Testsichten wie
`GuardFixture` und `DecisionFixture`, die `equalityForms` stellen, `valueEqualityForms` still aus der inneren Sicht.

**Ausstehend für die Closure:**

1. V-2 mit einer Zeile in `PDS-CT-07` schließen oder in §7 begründet ablehnen.
2. Diesen Report unter `docs/reviews/` ablegen.
3. `main` einarbeiten: `slice-633` ändert Persistenz-Fixtures und Prozesskern. Ein Probe-Merge meldet allein in
   `docs/developer/spec-abdeckung.md` einen Konflikt; die Matrix neu erzeugen, nicht von Hand auflösen.
4. Danach `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung`, `make gates`; Stempel
   committen, soweit die Läufe sie schreiben. Die Stempel beider Seiten passen nach dem Merge nicht zum gemeinsamen
   Eingang.
5. Beide E2E-Targets einmal auf dem Stand für `main`, Exit und Commit in §7.
6. §7 mit Lerneintrag (Klasse aus V-1), Ausgang in §6, Beobachtungs-Register, Häkchen in §2.
7. Reiner Move nach `done/` als eigener Commit.
