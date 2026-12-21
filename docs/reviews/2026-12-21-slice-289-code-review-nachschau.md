# Review-Report: slice-289 — Nachschau — 2026-12-21

**Review-Art:** Gezielte Nachschau der Produkt- und Testträgerbefunde F-1 bis F-9.

**Gegenstand:** `796c8715d8514f5439d26137e7684d1ba2132ee1`, Änderungen seit den beiden Code-Reviews.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- [Produktreview auf `3a38f85a1`](2026-12-21-slice-289-code-review.md) und
  [Ergänzung auf `b63750911`](2026-12-21-slice-289-code-review-ergaenzung.md).
- `slice-289` §3, freigegebener Metadatenvertrag R2 in `31f969938`,
  [Nachschau des neuen Vertrags](2026-12-21-slice-289-sequenz-spec-plan-nachschau.md).
- SPEC-005, SPEC-041 i), SPEC-386 Nr. 6, SPEC-440 Nr. 6 g), SPEC-441 Nr. 3, SPEC-454 Nr. 11,
  SPEC-463, SPEC-486 Nr. 1, ARC-004.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [ADR-0021](../plan/adr/0021-workflow-engine.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md); AGENTS.md §§3–6.
- [Unabhängiger WorkResult-Vorzustandsbeleg](2026-12-21-slice-289-workresult-vorzustandsbeleg.md) und
  [Zwischenverifikation](2026-12-21-slice-289-verifikation-zwischenstand.md) mit ihren separaten Nachweisfragen.
- Eingefrorener Commit, gelesen über `git show`, `git diff` und eine temporäre Kopie ausgewählter Quellen.
  Der Implementer berichtet grüne Gates, fünf Integrations-Einheiten, neu erzeugte Matrix und Stempel.
  Die E2E-Träger sind kompiliert. Diese Nachschau ist statisch und hat keine Testläufe ausgelöst.

---

## Findings

Die statisch festgestellten Produkt- und Testträgerbefunde F-1 bis F-9 sind auf dem Prüfstand behoben.
Keine neuen Findings im Gegenstand dieser Nachschau.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Sperr- und Ledgerreihenfolge | `ProcessEvents.prepareEventAborts` bereitet die Ledger-Entfernung in Instanzreihenfolge vor `awaiting.lock` und der ausschließlichen Instanzsperre vor. Die erneute Prüfung verlangt eine vorbereitete Instanz, bei einer Abweichung folgt ein Transaktionskonflikt. Der Test `Ereignisabbruch bereitet Ledger vor Korrelation und Instanz vor` beobachtet die drei Operationen in der festgelegten Reihenfolge und die Dublette ohne Ledger-Aufbereitung. Der reale PostgreSQL-Ereignisträger beobachtet die abgeschlossene Altinstanz und ihr Audit. |
| F-2 · Ladefehlerfortschreibung | `CatalogView.activatedSequence` liefert aktivierte Sequenzmetadaten zum vollständigen Schlüssel im Mandantenscope. Die Inhaltsprüfung läuft auf dem bisherigen Ladepfad. Die drei Entscheidungen `Clear`, `Marked` und `Unresolved` unterscheiden den festgelegten Abbruch, die gewöhnliche Ausführung und die ungeklärte Zuordnung. Gebundene Fehler- und Abschlussbuchung bleiben bei ungeklärter Sequenz ausführbar. Der Gruppenfall bearbeitet eindeutig betroffene Nachbarinstanzen und hält ungeklärte offen. Die neuen Tests in `RulePackageCatalogTest` und `ProcessActivationTest` enthalten die jeweiligen positiven und regulären Fehlerpfade einschließlich Load-Audit, Versuch, erschöpfter Lease, Wiederaufnahme und unverändertem Wartezustand. Die Vertragspräzisierung ist angenommen und nachgeprüft. |
| F-3 · Fälligkeitsaussage | `ProcessAborts.selectGroup` bestimmt `more` an einer weiteren tatsächlich bearbeitbaren markierten Instanz. Bei ausschließlich ungeklärten Zuordnungen ergibt die Gruppe `(0, false)` und die Vormerkung bleibt offen. Der Test prüft die erste und letzte Gruppe mit `WorkResult(1, true)` und `WorkResult(1, false)`. Der unabhängige Vorzustandsbeleg beobachtet auf beiden JDKs das alte fehlerhafte letzte Ergebnis und benennt die erfolgreiche positive Seite; der enge Kausalbeleg zu F-3 ist vorhanden. |
| F-4 · KDoc | `enqueueCancellation` beschreibt die Vormerkung für eine bereits `ABORTED` gewordene Instanz in der Transaktion des Aufrufers und deren ausschließliche Instanzsperre. |
| F-5 · Wirkbeginn-Rollback | Im PG-Träger aktiviert Stand 2 gegenüber a,b zusätzlich c. Vor dem Versuch und nach der beobachteten Abweisung bleibt das vollständige Tabellenbild erhalten; nach erfolgreichem Commit enthält die Tabelle c mit dem Aktivierungszeitpunkt und behält die früheren Wirkbeginne. Die neue Definition entfällt im Folgestand wieder. Der Fall trägt damit statisch das geforderte trennende Wirkbeginn-Orakel. |
| F-6 · Commitordnung und Lock-Beobachtung | `CommitGate` wartet am Commit der tatsächlichen schreibenden Schritttransaktion, beobachtet den Eintritt in den Aktivierungsaufruf des Rechtezählers und den erfolgreichen regulären Package-Lock samt Modus auf beiden Wegen. Die Vorbereitung des Paketzählerlesens ist mit `PostgresCounterStore.CounterSlot` abgeglichen. Der nachgelagerte Zustandsvergleich hält die Wirkung des ersten Schritts sowie den Abbruch des zweiten. Das reguläre Lock-Orakel ist im Träger konkret vorhanden; der gesonderte kausale Sperrnachweis bleibt Bestandteil der Verifikation. |
| F-7 · Persistierter Actor, Zeit und Urheber | Die PG-Abbruchmarken werden als Sequenz, Aktivierungszeit, vollständiger `Actor` und `CauseSet` gelesen und gegen die beiden regulären Aktivierungen verglichen. Die späteren Audits lesen Issuer und Principal-ID und ordnen die beiden wartenden Instanzen ihren jeweiligen ersten Festlegungen zu. Das Orakel umfasst nun die getrennten gespeicherten Werte und deren späteren Gebrauch. |
| F-8/F-9 · Timer und fortbestehende Festlegung | `faelliger Timer beendet alte Festlegung nach einem Folgestand ohne Abbruchangabe` aktiviert nach dem ersten Abbruchstand einen regulären Stand ohne neue Festlegung, beobachtet die noch laufende Altinstanz, lässt danach ihren Timer fällig werden und ruft vor der Gruppenarbeit `PROCESS_STEP` auf. Status, Schritt, Ergebniszahl und der tatsächliche Actor des Audits sind geprüft. |
| Strukturkorrekturen | `ProcessAborts` und `ProcessEvents` tragen die Abbrucharbeit und Ereignisverarbeitung hinter dem bestehenden Prozesskern. `RulePackageCatalog` delegiert die regulären Standsichten an die interne Katalogsicht und den Publikationszustand an `PackageStates`. Der Reader hält Schema- und Prozesslistenprüfungen in getrennten Funktionen. Die geänderten Kanten und Verträge sind statisch auf Erhalt der Planverpflichtungen geprüft. Keine neue normändernde Modulgrenze oder Gate-Lockerung im Diff. |
| Altbestandseinrichtung | Der zusätzliche JDBC-Test beobachtet die Reihenfolge der Vorprüfung, DDL, Commit und die Rollback-Buchung einschließlich der ursprünglichen Ausgangsausnahme. Die Trennung von JDBC-Vertrag und tatsächlichem PostgreSQL-Schema-/Datenbeleg ist im KDoc benannt. |
| Test- und Sensorbindung | Die neuen Träger verwenden die reguläre Komposition, die Testfälle und Schemaableitung des vorgesehenen Prüfwegs. Plan, Sensoren und Testträger sind gegen die genannten Aussagen abgeglichen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein aus der gezielten Code-Nachschau. Alle neun früheren Reviewbefunde sind behoben.
Das Verdikt betrifft den statischen Produkt-/Testträgerabgleich und den benannten unabhängigen engen F-3-Beleg.
Die getrennte DoD-Verifikation einschließlich vollständiger Kausalbelege und regulärer E2E-Abnahme bleibt fällig.
Die Zwischenverifikation hält V-1 bis V-4 als eigenständige Nachweisfragen fest.

**Übergabe:** Dieser Nachschau-Bericht geht an Implementer, Planner und Verifier. Keine neuen Tests, Mutationen,
Produktänderungen, DoD-Häkchen oder Lifecycle-Entscheidungen durch diese Rolle.
