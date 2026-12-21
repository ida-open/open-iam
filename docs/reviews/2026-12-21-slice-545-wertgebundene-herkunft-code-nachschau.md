# Review-Report: slice-545 – Code-Nachschau zur wertgebundenen Herkunft – 2026-12-21

**Review-Art:** Gezielte Code-Nachschau und erstmals geprüfter zusätzlicher regulärer PostgreSQL-Träger.

**Gegenstand:** `95055e7b1..2488756aa` auf dem vollständigen Produktstand `2488756aa`, einschließlich des
abschließenden rein lesenden Nachtrags zur konkreten regulären PostgreSQL-Korrelation.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- `slice-545` §3, verbindlicher Bau- und Nachweisplan zur Wiederaufnahme, freigegebener R2-Entwurf und H3-Nachtrag.
- [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- SPEC-401 Nr. 3 und 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5.
- `AGENTS.md`, Harness-Konventionen und
  [Code-Zwischenreview](2026-12-21-slice-545-wertgebundene-herkunft-code-review-zwischenstand.md).

---

## Findings

Die drei ursprünglichen Code-Reviewbefunde auf `95055e7b1` sind geschlossen. Für den erstmalig geprüften
regulären PostgreSQL-Träger ist die konkrete C-Korrelation im abschließenden Stand nachvollziehbar definiert.

- **F-1 – geschlossen.** `CauseSet.immutableSnapshot` kopiert beide Mengen in abgelöste unveränderliche Sets.
  Die Graphdarstellung, `CheckedHistoryOrigin` und `CheckedCandidateCauses` verwenden diesen Snapshot sowohl
  bei getrennten Fremdbeiträgen als auch beim ausgehend vom vorhandenen Kontext gebundenen Kandidaten. Der
  neutrale Test `gebundene Beitraege und Ursprungssammlung sind abgeloest` prüft die tatsächliche Abtrennung
  vom Eingabebestand, den leeren Beitrag und die Urhebervereinigung ohne Fachwirkung.
- **F-2 – geschlossen.** `CheckedProcessCandidate.checkBinding` und `requireBinding` liefern nun für aktuelle
  Bindungsabweichungen eine `BlfException` mit `EVALUATION_ERROR`. `CheckedCandidateBindingTest` hält den
  tatsächlichen `StepSourceFailure`-Kanal und die fachliche Fehlerkennung. Die historische fehlende erforderliche
  Herkunft behält ihren bestehenden eigenen Abschluss in `ProcessVersionHistory`.
- **F-3 – geschlossen.** `assertConstructionSites` prüft die tatsächlichen Konstruktoraufrufe der beiden
  geprüften Typen einschließlich der im Bytecode vorhandenen synthetischen Formen, sowie den zusätzlichen
  `CandidateValue`-Erzeuger. Die tatsächlichen Factory-/Vorbereitungsgrenzen bleiben geprüft. Die neutrale
  Selbstprobe unterscheidet nun zusätzlich den Besitzer sowie fehlende und mehrfache Aufrufstellen.

## Produkt- und Nachweiskonformität

Die neu ergänzten `HistoryFactsTest`-Fälle prüfen den tatsächlichen historischen lokalen Auflöser anhand
unabhängig determinierter Versions- und Positionsdaten. Relevante und irrelevante Berührung, Weitergabe,
moderne und gültige eindeutige historische Textform, ein bestätigter eigener Feldbezug und der vorhandene
Fehlerausgang bei fehlender benötigter Herkunft sind einbezogen. Die tatsächlichen Reauswertungs- und
Pseudonym-/Wegfälle bleiben in ihren bestehenden fachlichen Vertragsträgern. Der lokal mechanische Graphprüfer
prüft mit den ergänzten technischen Orakeln den exakten Abschluss, getrennte Beiträge, Gültigkeit und
Unveränderlichkeit. Die neue Engine-Auswertung und der geschlossene checked-candidate-Übergang bleiben nach
Abgleich mit dem vorher geprüften Produktstand erhalten.

In der bestehenden regulären PostgreSQL-Rollenprobe ermitteln die neuen Abfragen die Urheber der gebundenen
Prozessgrundlage, der regulär geschaffenen Version und der tatsächlichen gespeicherten Zuweisung. Der Vergleich
mit der aus den beiden Eingangsbeständen gebildeten Sollursachenmenge ist unabhängig von der tatsächlich
gespeicherten Zuweisung. Die tatsächliche Rollenwirkung wird weiterhin über Empfänger, Regelentscheidung,
Ausführungsaudit und Prozessstatus zugeordnet. Die beiden schon zuvor vorhandenen normalen Eingangsaktionen
verwenden denselben fachlichen Auslöser. Die erwartete Urhebervereinigung kann dadurch der ursprünglichen
Urhebermenge entsprechen. Die Aussage des neuen Orakels ist die beobachtete konkrete gespeicherte Menge.

Die abschließende Ergänzung in `2488756aa` vergleicht den tatsächlichen gespeicherten Feldbeleg der Eigenkopie
vollständig gegen die unabhängig vor Ausführung gelesene Eingabeversion. Der Vergleich bindet die konkret
benötigte Leseposition am auslösenden Objekt mit Typ, Objektkennung und Version sowie Instanz- und
Schrittkennung. Die zugehörigen leeren Entscheidungs- und Wegbezüge entsprechen der bereits vorhandenen
regulären Schrittdefinition. Die ausgeschriebene erwartete Struktur entspricht `ObjectVersionProvenanceJson`;
`JsonReader` liefert die Versionszahl als `Long`. Die bisherige reguläre Fachhandlung, ihre Identitäten und ihre
Prüfrolle sind unverändert. Die Unterscheidung verschiedener Fremdbeiträge tragen die unabhängigen lokalen
Historienfälle und die speichergebundene Kompositionsprüfung, wie der nachgezogene Plan korrekt festhält.
Die konkrete tatsächliche Ausführung und ihre Zuordnung zum finalen Produktstand bleiben Verifikationspflicht.

Der Plan führt die korrigierten Befunde und die begrenzte Aussage des regulären PostgreSQL-Trägers sachgerecht.
Der eingefrorene Zwischenreview hat allein zwei zuvor fehlende ADR-Links und Zeilenumbrüche erhalten. Seine
fachlichen Befunde sind unverändert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Abgelöster geprüfter Herkunfts-/Urheberwert | F-1 geschlossen |
| Normativer Fehlerausgang der aktuellen Eingangsbindung | F-2 geschlossen |
| Tatsächliche JVM-Strukturprüfung und neutrale Selbstprobe | F-3 geschlossen |
| Lokale tatsächliche historische Klassifikation | geprüft, ohne Befund |
| Regulärer PostgreSQL-Träger und konkretes C-Orakel | geprüft, ohne Befund am Testcode |
| Plan- und formaler Report-Nachzug | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. F-1 der ursprünglichen Slice-Verifikation weiterhin offen.

## Verdikt

**Merge-blockierend:** nein für die Korrekturen und den geprüften neuen Produkt- und Testcode. Alle drei
Code-Zwischenreviewbefunde sind geschlossen. Der zusammenhängende technische Konstruktions- und Nachweisauftrag
ist im geprüften Code mit den zusätzlich spezifizierten regulären Prüfformen nachvollziehbar umgesetzt. Die
vollständige tatsächliche Herleitung, die ausgeführten Belege am zusammengeführten Endstand und ihre fachliche
Gleich- oder Höherwertigkeit zur bisherigen besonderen Abnahme beurteilt der unabhängige Verifier.
Der ursprüngliche fachliche Schutzdurchstich und die vorgeschriebene kausale Abnahme behalten ihre Geltung.

**Übergabe:** Verifier erhält die Bestätigung aller korrigierten Befunde und des konkret ausgeführten
Produktzuschnitts sowie die begrenzte Aussage des neuen regulären PostgreSQL-Trägers. Die noch ausstehenden
regulären E2E-Läufe und deren unabhängige Verifikation bleiben erforderlich. Keine Tests ausgeführt und keine
Produktdateien geändert.
