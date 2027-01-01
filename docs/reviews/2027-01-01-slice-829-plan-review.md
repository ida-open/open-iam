# Review-Report: slice-829, Plan und Spezifikation — 2027-01-01

**Review-Art:** Plan, dazu die geänderten Stellen von Spezifikation und Sicht — gegen Lastenheft, Spezifikation, ADRs
und den Code.

**Gegenstand:** Diff `c97c531f7..0e271538a`: Plan von slice-829, Änderungen an slice-626, Welle und Roadmap;
`SPEC-041` f) (4), (5) und i), `SPEC-005` Nr. 4, `SPEC-461` Nr. 2 a), `SPEC-463` Nr. 5, `SPEC-044`, `REG-E2E-021`,
[LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4

**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- Pläne slice-829, slice-626, slice-642
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)
- Code, nur gelesen: `RulePackageCatalog.kt`, `PackageContentReader.kt`, `PackageApprovals.kt`, `PackageLoad.kt`,
  `CatalogPublicationProof.kt`, `RuleActivationWork.kt`, `ProcessActivation.kt`, `RuleChecker.kt`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`, `MR-005`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SPEC-005` Nr. 4 übernimmt für frühere Stände die ganze Bestimmung aus `SPEC-041` f) (4), also auch „nicht typprüfbar“ und „Ereignistyp nicht mehr deklariert“. Heute liest `PackageContentReader.historical` frühere Stände allein strukturell, ohne Deklarationen und Typprüfung. Nach dem neuen Satz belegt ein unveränderter früherer Stand seine Definition nicht mehr, sobald die Anwendung einen Typ oder ein Ereignis entfernt. Ein `processAborts` dafür, heute zulässig, endet dann mit `RULE_SNAPSHOT_UNAVAILABLE`. RP-13 und RP-14 nennen die Art des Nichtladens nicht und decken das nicht auf. | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Abbruch auch für einen Prozess, den der Stand nicht mehr enthält); `SPEC-005` Nr. 7 a) | `spec/specification.md` · „Ein früherer Stand, der nicht lädt (SPEC-041 f) (4)), belegt keine `definitionId`“ | ja — ein Fall in `make test` | Bestimmung auf einen zweiten Gegenstand übertragen |
| F-2 | MEDIUM | §3 führt keine Zuordnung je Aufrufstelle und Art der Ausnahme. RP-5 löst allein `TransactionFailed` beim Lesen von P1 aus. Ohne Fall sind Fehler der Datenhaltung beim Lesen von Q und der früheren Stände, `BlfException` mit `PERSISTENCE_UNAVAILABLE`, eine Ausnahme der Schlüsselquelle sowie `openActivations` und `updateActivation`. Weil RP-3 das Dulden einer `BlfException` ohne Stand verlangt, bleibt eine Umsetzung, die jede `BlfException` duldet, in allen Zellen grün und aktiviert trotz eines Fehlers der Datenhaltung. | `implement-slice`, Zuordnung je Aufrufstelle; Register `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` | slice-829 §3 · „beim Lesen von P1 `TransactionFailed`, je Konflikt und Verbindungsverlust“ | ja — Mutation in `make test` | Ausnahme des Adapters außerhalb der Abbildung |
| F-3 | LOW | §4 zählt die mit slice-642 gemeinsamen Dateien auf und nennt `Basiskomposition.kt` und `BlfModelComposition.kt` nicht. Beide stehen in §3 beider Pläne. | Maintainability | slice-829 §4 · „Gemeinsam sind“ | nein | Aufzählung gemeinsamer Dateien unvollständig |
| F-4 | LOW | Die Abhilfe bei mehreren nicht ladenden Paketen nennt Inhalt und Typen. Ein Stand lädt auch bei fehlender Entgegennahme, verändertem Nachweis, fehlender Schlüsselhistorie oder geänderter `INSTALLATION_ID` nicht; die letzten beiden treffen viele Pakete zugleich. Eine Anleitung gibt es noch nicht. Erneutes `submit` stellt den Inhalt nicht wieder her, weil es bei einem bekannten Stand allein Unterschriften ergänzt. Der Plan legt für die Anwenderdoku die Schritte nicht fest. | `SPEC-041` d), g) | `spec/specification.md` · „dafür stellt der Betreiber den gespeicherten Inhalt oder die Typen wieder“ | nein | Abhilfe deckt nicht jede Ursache |
| F-5 | LOW | Lädt ein früherer Stand mit offenem Auftrag nicht, der aktive aber doch, hält dieser Auftrag jüngere des Mandanten weiter auf, und keine neue Version behebt es. §6 nennt das, die Spezifikation und die geplante Anwenderdoku nicht. | [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 | slice-829 §6 · „Ein offener Auftrag eines schon früher abgelösten Stands“ | nein | Grenze allein im Plan |
| F-6 | LOW | RP-15 (`REG-E2E-021`) gehört zu keinem Liefer-Punkt in §2. | Reviewer-Skill, Prüfungen im Plan-Review | slice-829 §2 · „(RP-10 bis RP-14)“ | nein | Zelle ohne Liefer-Punkt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lastenheft | geprüft, kein neuer Satz nötig: [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) lässt einen Stand durch einen späteren enden und lehnt allein den manipulierten ab |
| ADR | geprüft, keine nötig: [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) Nr. 2 bis Nr. 4 gelten unverändert; keine Schranke entfällt |
| Umgehung einer Prüfung | geprüft, ohne Befund: Der neue Stand braucht weiter beide Unterschriften, höhere `sequence`, Inhalts- und Typprüfung und die gemeinsame Prüfung mit allen anderen aktiven Ständen. `highest_sequence` steht im Zustand des Pakets und hängt nicht vom Inhalt des alten Stands ab |
| Audit | geprüft, ohne Befund: je nicht ladendem Stand ein Ereignis nach i). Ohne Regel eines berechneten Attributs und ohne offenen Auftrag wird der alte Stand nicht geladen; dann gibt es nichts abzuweisen |
| Abschluss offener Aufträge | geprüft, ohne Verlust: Führt der neue Stand ein Attribut nicht mehr, ließe der Vorrang nach `SPEC-004` j) das Ergebnis des alten Auftrags ohnehin aus; jedes noch geführte Attribut deckt der neue Auftrag seines Typs |
| Laufender Worker | geprüft, ohne Befund: `RuleActivationWork` hält den Rechtezähler geteilt, die Aktivierung ausschließlich; beide laufen nacheinander |
| Ältester Auftrag hält jüngere auf | am Code bestätigt: `runTenant` nimmt den kleinsten nach `version`, `sequence`, `typeId`; die Abweisung in `verifiedStand` beendet den Durchlauf, ohne den Auftrag zu ändern. Jüngere mit kleinerer `version` laufen noch, bis sie ihn einholen |
| `abortWitnesses` endet am ersten beschädigten Stand | am Code bestätigt: `readHistorical` wirft in der Schleife. Die Lesefolge ist die des Schlüssels; findet sich jeder Beleg vorher, gelingt die Aktivierung |
| Wirkbeginn und Abbruch im Prozesskern | geprüft, ohne Befund: `ProcessActivation` liest den neuen Stand und gespeicherte Zeilen, nicht den alten Inhalt |
| Mehrere nicht ladende Pakete | geprüft: als benannte Grenze vertretbar, der heutige Code weist ebenso ab; zur Abhilfe F-4 |
| Startbedingung | geprüft: Kein Slice in `in-progress/` ändert den Katalog; der Start neben slice-642 ist möglich, siehe F-3 |
| slice-626, Welle, Roadmap, Sicht, Decken-Regel | geprüft, ohne Befund |

Gesucht in der Spezifikation: `SPEC-041`, „nicht lad“, „nicht typprüfbar“, `Aktivierungsauftr`, `processAborts`,
„historisch“, `RULE_SNAPSHOT_UNAVAILABLE`, `RULE_ACTIVATION`, `REG-E2E-020`.

Gelesen ohne eigene Läufe; die mit P gekennzeichneten Proben des Plans sind nicht wiederholt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Bestimmung auf einen zweiten Gegenstand übertragen · Ausnahme des Adapters außerhalb
der Abbildung · Aufzählung gemeinsamer Dateien unvollständig · Abhilfe deckt nicht jede Ursache · Grenze allein im
Plan · Zelle ohne Liefer-Punkt

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2 vor dem Bau beheben. F-3 bis F-6 sind Textkorrekturen und blockieren nicht.

**Übergabe:** an den Architect als Verfasser; danach eine Nachschau zu F-1 und F-2.

## Nachschau

**Gegenstand:** `93e106820..904f6845f` · **Datum:** 2027-01-01 · die einzige Nachschau. Gelesen, ohne eigene Testläufe.

| ID | Ausgang |
|---|---|
| F-1 | behoben: `SPEC-005` Nr. 4 liest frühere Stände allein auf ihren Aufbau, wie `PackageContentReader.historical` ohne Deklarationen und Typprüfung. Ein Stand, der allein an Typen oder Ereignistypen scheitert, belegt seine Definitionen. RP-13 prüft das, RP-14 nennt die Art je Fall. Der Weg in zwei Schritten setzt die Entgegennahme voraus, passend zu Nr. 4 a) |
| F-2 | behoben: Die Tabelle je Aufrufstelle deckt P1, den neuen Stand, andere Pakete, frühere Stände, Aufträge, Teilnehmer und Audit. Geduldet wird nach Herkunft, nicht nach Code. RP-5, RP-16 und RP-17 lösen die Fehler an diesen Stellen aus, und die Mutation „jede `BlfException` wird geduldet“ wird rot |
| F-3 | behoben: §4 nennt beide Kompositionen |
| F-4 | behoben: `SPEC-041` f) (5) nennt jede Ursache und die Grenze der erneuten Übergabe; §3 legt die Schritte der Anwenderdoku fest |
| F-5 | behoben: Grenze in `SPEC-041` f) (4), Schritt 4 der Anwenderdoku |
| F-6 | behoben: RP-15 steht beim dritten Liefer-Punkt |

**Fehlende Entgegennahme eines früheren Stands:** am Code bestätigt. `readHistorical` wirft `RejectedRulePackageLoad`
außerhalb von `checkedLoad`; die Abweisung ist deshalb nicht in `LoadRejections` vermerkt, und `Rejection.unless` bildet
das Ereignis nach `SPEC-041` h) statt nach i). Der Plan führt die Stelle, RP-14 hat dafür eine eigene Mutation.

**Neue Befunde:** keine, die blockieren.

**Beim Bau mitzunehmen (INFO):** Der Zugang des Katalogs zu den Aufträgen ist heute optional, und ein fehlender endet
mit `PORT_NOT_CONFIGURED`, sobald ein Auftrag anzulegen ist. Die Tabelle je Aufrufstelle nennt diesen Ausgang für
`openActivations` und `updateActivation` nicht. Er gilt dort ebenso, wenn P1 nicht lädt: Die Aktivierung wird
abgewiesen, der Abschluss nicht still übergangen. Eine Zeile in der Tabelle und ein Aufbau in RP-17 genügen.

**Merge-blockierend:** nein. Der Plan ist startreif.
