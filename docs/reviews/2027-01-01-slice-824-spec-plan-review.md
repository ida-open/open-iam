# Review-Report: slice-824 — 2027-01-01

**Review-Art:** Plan, gemeinsam mit dem Spezifikationstext vor dem Bau.

**Gegenstand:** `aa4592151..fbb413ecb` auf dem Zweig `slice-824`: `364c3b2dc` und `332ea9871` (Plan, Nachbarpläne,
Welle 016, Roadmap), `9da396107` (`spec/specification.md`), `fbb413ecb` (Plannachzug). Code liegt noch nicht vor.

**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-824; Änderungen an slice-541, 661, 669, 678, 681, 781, 823, Welle 016 und Roadmap; Plan von slice-574
- `SPEC-001`, `SPEC-087`, `SPEC-107`, `SPEC-299`, `SPEC-646`, `SPEC-647`, `SPEC-674` bis `SPEC-682`
- [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
  [ADR-0235](../plan/adr/0235-mehrere-werte-je-feld-einer-ressource.md),
  [ADR-0238](../plan/adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)
- [`LH-FA-62`](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), `AGENTS.md`,
  [MR-005](../../harness/conventions/MR-005-spec-review.md)
- Entscheidung des Nutzers vom 2027-01-01 zum vorgezogenen Schnitt, wie Plan und Roadmap sie wiedergeben
- Code: `Schema.kt`, `Catalog.kt`, `Objects.kt`, `PolicyValues.kt`, `Errors.kt`, `Authorization.kt` in `blf-api`;
  `ContractCases.kt` und `ContractReport.kt` in `blf-testing`; `.a-check.yml`

Gelesen, nicht gebaut: Mutationen sind auf Herstellbarkeit am Text beurteilt, keine lief.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | c) führt ein nicht änderbares Feld in `PTC-CT-01` als `OMITTED`, und eine solche Zeile „belegt nichts“. d) sagt, mit jedem Wert außer `OPENS`, also auch `IMMUTABLE`, sei `NOT_UNRESTRICTED` belegt; so auch die ADR. C-12 nennt für `IMMUTABLE` und `EMPTYING_REJECTED` kein Ergebnis. Szenario: Ein Feld ist nach der Anlage nicht änderbar, das Testkit führt die Zeile als `OMITTED`; die Auswertung übergeht sie nach c) und weist die Freigabe einer Klasse mit `NEVER` als `CAPABILITY_MISSING` ab, obwohl die ADR den Nachweis genügen lässt. | [ADR-0238](../plan/adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md) Nr. 7, `SPEC-678` Nr. 2 „Leeren“ | `spec/specification.md`, `SPEC-682` Nr. 2 c) · „oder ein im Ziel änderbares Feld in `PTC-CT-01`; die Zeile belegt“; Plan §3, C-12 | nein | zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | MEDIUM | Der Plan legt `PrincipalRef` nach `Authorization.kt`, also ins Paket `blf.api`. Die Spezifikation legt die Datentypen aus `SPEC-646` ins Paket `blf.api.decision`. Szenario: slice-539 baut die Datentypen nach der Spezifikation und legt einen zweiten `PrincipalRef` an oder verschiebt den ersten; `TargetBinding` und `ModuleAuditEvent` hängen dann am falschen Typ, und der Signaturstand bricht. | `SPEC-646` Nr. 1 und Nr. 3 | Plan §3 · „`PrincipalRef` mit `issuer` und `principalId` (`SPEC-646` Nr. 3)“ | nein | Plan weicht vom Ort der Spezifikation ab |
| F-3 | MEDIUM | `guarantees` ist in `ConnectorEvidence` ein Pflichtfeld. Der Plan lässt es weg und verweist auf slice-674. Dessen Plan nennt weder `EvidenceGuarantees` noch slice-824, und §1 führt den Ausschluss nicht. Szenario: 674 baut `PTC-CT-03` und `PTC-CT-15` nach seinem Plan, und der Nachweis nennt keine Garantie; die Bibliothek hat nichts, woran sie `retrySafety` prüft. | `SPEC-682` Nr. 2 a), `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Plan §3 · „`EvidenceGuarantees` kommt mit slice-674“ | nein, `grep EvidenceGuarantees` im Plan von 674 ohne Treffer | Auftrag ohne Empfänger |
| F-4 | MEDIUM | C-22 sucht Werte allein im `detail` des Nachweises. Der Bericht trägt den Text auf zwei weiteren Wegen: `CaseResult.detail` geht in `toJUnitXml` und `assertPassed`, `teil` in `toJson`. `SPEC-087` verlangt im Bericht sogar die Meldung einer unerwarteten Ausnahme. Szenario: Ein Connector wirft mit dem Fehlertext des Ziels samt Token; der Nachweis ist sauber, C-22 grün, und der Token steht im JUnit-Bericht der CI des Connectors. | [`LH-FA-62`](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), `SPEC-678` Nr. 3, `SPEC-087` | `spec/specification.md`, `SPEC-682` Nr. 2 f) · „Texte des Ziels stehen in keinem Nachweis“; Plan §3, C-22 · „in einem `detail`“ | nein | Prüfumfang kleiner als die Zusage |
| F-5 | LOW | Mehrere Pläne und die Wellen-Zeile nennen weiter slice-541 als Träger dessen, was 824 liefert. Typen des Port-Moduls, ganz oder zum Teil: slice-663, 669, 675 (`active`), 678, 681, 716. `PTC-CT-22`: slice-681, 683 und die Zeile von 541 in Welle 016. slice-667 nennt `BindingFinding.overlaps` und ist richtig, weil der Typ bei 541 bleibt. | Maintainability | slice-681 · „Die Typen und `PTC-CT-22` liegen in“; slice-683 · „(`PTC-CT-22`) — slice-541“; slice-678 · „Die Typen legt slice-541 an“; Welle 016 · „PTC-CT-22, Typen aus“ | nein | Zuständigkeit nach Abspaltung nicht überall nachgezogen |
| F-6 | LOW | `PTC-CT-38` (b) lässt die Seite von `list` lesbar, wenn das Ziel das Aktivsein nicht nennt. `PTC-CT-36` (e) verlangt `UNREADABLE`, wenn dem Konto das Leserecht auf diese Angabe fehlt. Das Orakel von 38 (b) nennt die Abgrenzung nicht. | `SPEC-678` Nr. 1 „Belegtes Leserecht“ | `spec/specification.md`, `PTC-CT-38` · „nennt das Ziel nicht, ob das Objekt aktiv ist“ | nein | Abgrenzung zweier Fälle fehlt |
| F-7 | LOW | Der Plan begrenzt die Regel aus slice-574 auf den Produktcode. Deren Text auf dem Zweig `slice-574` gilt für „neuen oder geänderten Code“, der einen Driven Port aufruft. `TargetConnectorContract.kt` ruft `TargetConnector` im Hauptquellsatz auf. Schließt 574 während des Baus, fehlt §3 die verlangte Zuordnung. Eine Startbedingung folgt daraus nicht. | slice-574, Regel in `implement-slice` Schritt 18 | Plan §4 · „Seine Regel gilt Aufrufstellen an Driven Ports im Produktcode“ | nein | Text sagt mehr als die Quelle |
| F-8 | LOW | Auf `main` liegt slice-574 in `in-progress/`. Die beiden Links im Plan auf denselben Ordner lösen nach der Übernahme nicht mehr auf. Der Merge selbst ist ohne Konflikt (`git merge-tree`). | Maintainability | Plan §1 und §4 · „`slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md`“ | ja, `make docs-check-host` nach der Übernahme | Verweis auf bewegten Plan |

## Korrekturvorschläge

Der Auftrag verlangt sie. Alle passen in diesen Slice.

- **F-1:** In c) „oder ein im Ziel änderbares Feld in `PTC-CT-01`“ ersetzen durch „oder, beim Setzen, Ändern und
  Entfernen in `PTC-CT-01`, ein im Ziel änderbares Feld“. In d) nach „ist `NOT_UNRESTRICTED` belegt (SPEC-678 Nr. 2)“
  anfügen: „Weist das Ziel das Leeren ab oder ist das Feld nicht änderbar, ist diese Zeile `PASS` mit
  `EMPTYING_REJECTED` bzw. `IMMUTABLE`, nicht `OMITTED`.“ In C-12 „nennt der Nachweis“ durch „ist die Zeile `PASS` mit“
  ersetzen und als Mutation „Zeile mit `IMMUTABLE` als `OMITTED` geführt“ ergänzen.
- **F-2:** Die Zeile der Dateitabelle auf eine neue Datei `PrincipalRef.kt` im Paket
  `io.github.pt9912.openiam.blf.api.decision` ändern. Soll der Typ allgemein in `blf.api` liegen, ändert der Architect
  vorher `SPEC-646` Nr. 1.
- **F-3:** `EvidenceGuarantees` hier mitbauen und mit `NONE`, ohne Grenze und `NONE` füllen; a) sieht das vor. C-7 prüft
  diese Werte. Im Plan von slice-674 eine Zeile ergänzen: `PTC-CT-03` und `PTC-CT-15` setzen die belegten Werte.
- **F-4:** f) ergänzen: „Dasselbe gilt für `teil` und die Meldung des Falls im Bericht; eine unerwartete Ausnahme nennt
  dort allein ihren Klassennamen, abweichend von SPEC-087.“ `SPEC-087` erhält die Ausnahme „außer `PTC-CT-*`
  (SPEC-682 Nr. 2 f))“. C-22 sucht auch in `toJson`, `toJUnitXml` und der Meldung von `assertPassed`.
- **F-5:** Nachzug über alle genannten Stellen in einem Commit. Suchausdruck:
  `grep -rnE "slice-541" docs/plan/planning/open docs/plan/planning/wave-016*`, je Treffer zu Typ, Deskriptor, Testkit
  oder `PTC-CT-*` gegen §1 von slice-824 lesen.
- **F-6:** In (b) nach „nennt das Ziel“ einfügen: „bei belegtem Leserecht“, und am Ende „fehlt das Leserecht, gilt
  `PTC-CT-36` (e)“.
- **F-7:** Den Satz ersetzen: „Der Slice ruft `TargetConnector` allein im Testkit auf; der Ausgang je Ausnahme steht in
  `SPEC-087`.“ In §3 eine Zeile ergänzen: unerwartete `Exception` ist `FAIL`, `java.lang.Error` im Ausfallaufruf und
  nicht erreichbare Infrastruktur sind `ERROR`, mit C-20 als Fall.
- **F-8:** Vor dem Bau `main` übernehmen und beide Links nachziehen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ValueType` ohne `LIST` und `DECIMAL` | geprüft, ohne Befund: Ein `TypedValue` drückt beide nicht aus, `SPEC-675` Nr. 1 nannte die fünf Typen schon, die Fitness Function von [ADR-0235](../plan/adr/0235-mehrere-werte-je-feld-einer-ressource.md) verlangt keine Abweisung; die weggefallene Prüfung ersetzt der Typ |
| `CAPABILITY_MISSING` ohne Zielaufruf | geprüft, ohne Befund: passt zu `SPEC-677`, `SPEC-681` und der Zuordnung für `iam` in `SPEC-674` Nr. 4 |
| Modulzeile, `portId`, `PTC-CT-38` in der Nachweistabelle | geprüft, ohne Befund: `SPEC-107`, `SPEC-299` Nr. 6, `SPEC-674` und `SPEC-682` stimmen überein |
| Angenommene ADRs und Decken-Regel | geprüft, ohne Befund außer F-1; keine ADR geändert, die Historie der Spezifikation nennt weder ADR noch Slice |
| Connectoren anderer Repositories | geprüft, ohne Befund: Das Port-Modul hängt allein von `blf-api` ab und ist noch nicht veröffentlicht |
| Satztabelle, Zellen, Dateitabelle, fehlende Codes und Typen | geprüft, ohne Befund außer F-1 bis F-4; die sechs Codes fehlen in `ErrorCode` tatsächlich, die Mutationen sind herstellbar |
| Umfang | geprüft, ohne Befund: drei Liefer-Punkte; groß, die Rückführungsnaht ist benannt |
| Abgrenzung zu slice-541, Startkante 541 nach 824 | geprüft, ohne Befund außer F-5 |
| Freigaben in Welle 016 und Roadmap | geprüft, ohne Befund: Die Ausnahme nennt allein slice-824; alle übrigen Produktstarts warten weiter auf `wave-004-kern` |
| Startbedingung in §4 | geprüft, ohne Befund: Die Pläne der auf `main` laufenden slice-568, 574 und 642 nennen keine der vier gesperrten Stellen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** zwei Stellen derselben Festlegung ohne Abgleich · Plan weicht vom Ort der
Spezifikation ab · Auftrag ohne Empfänger · Prüfumfang kleiner als die Zusage · Zuständigkeit nach Abspaltung nicht
überall nachgezogen · Abgrenzung zweier Fälle fehlt · Text sagt mehr als die Quelle · Verweis auf bewegten Plan

## Verdikt

**Merge-blockierend:** ja, für F-1 bis F-3 vor `next`. F-1 widerspricht der angenommenen ADR, F-2 der Spezifikation,
F-3 lässt eine Pflichtangabe ohne Träger. F-4 blockiert nach der Regel für Spec-Reviews nicht, weil die Zusage in f)
allein den Nachweis nennt; er gehört dennoch in dieselbe Korrektur, denn danach wäre das Testkit umzubauen. F-5 bis F-8
blockieren nicht.

**Startreife:** Nach der Textkorrektur kann der Bau beginnen. slice-574 ist keine Startbedingung. Eine Nachschau
genügt am Diff zu F-1 bis F-4.

**Übergabe:** Die Findings gehen an den Verfasser von Spezifikation und Plan, die Klassen in die Closure §7. Der Report
ersetzt keine Verifikation.
