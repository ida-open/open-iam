# Verifikation zu Slice 476 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-476`, veröffentlichte Anspruchsbasis `d12718ce89f2479461a0620549c123689954fea5`,
technischer Prüfstand `e64c3e35d1f358d00ddd9766ed843fa1eafc0d67`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 476 §1–3 und §5–7, Welle 011 §3 und §5 und
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
- `SPEC-004`, `SPEC-027`, `SPEC-461` Nr. 2 a) und b), `SPEC-011`, `SPEC-542` Anm. 10 Nr. 6 und 7 und
  `SPEC-545` Anm. 12.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Anzeigenamen-Neuberechnung.** Das vorhandene Engine-Orakel aktiviert eine Regel über Vor- und Familienname
  und führt den regulären Worker aus. Die Änderung der E-Mail lässt die Auftragszahl gleich. Die anschließende
  Familiennamensänderung liefert einen ausstehenden Auftrag mit `causeVersion = 4`. Der nächste Worker-Lauf
  speichert `Ada Byron` in Version 5. Der Engine-Diff ergänzt ausschließlich die Zuordnung zu Happy.
- **Direkter Zyklus.** Der produktive Katalog übernimmt und aktiviert das ursprüngliche Paket. Der Nachfolger
  mit Selbstbezug des berechneten Feldes wird beim Einreichen mit `RULE_CYCLE_DETECTED` abgewiesen. Der Test
  vergleicht den aktiven Stand und die gespeicherten Katalogdatensätze mit dem Zustand davor.
- **Paketübergreifender Zyklus.** Drei aktivierte Pakete bilden die durch `sort_name`, `search_name` und
  `display_name` laufende lineare Kette. Der für sich azyklische Nachfolger wird zunächst als Entwurf übernommen.
  Erst seine Aktivierung schließt den Dreierzyklus. `RULE_CYCLE_DETECTED` und der unveränderte Zustand ab der
  Entgegennahme belegen die Abweisung der Aktivierung. Beide Katalogfälle prüfen Gleichheit der Standdaten samt
  Version, Digest und Sequenz und der kanonischen Bytes. Jeder ausgelesene Paketstand muss zum aktiven Zeiger
  passen. Die Test-Fixture hält unveränderliche Map-Stände durch ersetzende Schreiboperationen.
- **Quellenscope und Sensoren.** Der Lieferdiff umfasst drei Unit-Quellen, Sensor- und Matrix-Markdown sowie
  Unit-Stempel und Messdateien. Der zusätzliche Snapshot-Parameter der Katalog-Fixture hat den bisherigen
  Snapshot als Default. Die ausgeführten Orakel sind im Sensorindex und in der Beschreibung der Unit-Prüfung
  abgebildet. Der direkte Vorfahr des Quellcommits `40d96767` ist die veröffentlichte Anspruchsbasis `d12718ce8`.
  Slice 474 gehört weder zur Commit-Linie noch zum Lieferdiff.
- **Integrationsstempel und E2E.** Beide DDL-Stempel und alle drei Integrationsstempel sind zur Anspruchsbasis
  bytegleich. Die drei Integrationszeilen stehen nach der Matrixerzeugung auf `Einheit PASS`. Der Nettodiff
  enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Broker-Doppelzustellung und E2E-018 behalten ihre
  eigenen Nachweisbindungen.
- **Berichte und Closure.** Reviewer und Verifier arbeiten getrennt. §7 verankert die beiden Berichte,
  Risikoausgänge, die Registersichtung und den Steering-Loop-Lerneintrag. Die drei Paarungen prüft die Wellen-Closure.

## Laufbelege

- `make solid-check coverage-check spec-abdeckung` endete auf der von `d12718ce8` abgeleiteten Quellbasis `40d96767` am
  16. Dezember um 17:35:41 MEZ mit Exit 0. Die XML-Suiten belegen auf JDK 21 und JDK 25 je 30 Fälle aus
  `RecalculationTest` und zwei aus `RulePackageCycleTest`, ohne Fehlschläge, Fehler und Auslassungen.
  Die Test- und Sensorquellen des technischen Commits sind bytegleich mit diesem Stand.
- Die archivierten Matrixdateien entsprechen den Git-Ständen `d12718ce8` und `e64c3e35d`. Der unabhängige
  Zeilenvergleich bestätigt 495 auf 493 Einträge in *Ohne Nachweis*, nur den Abgang von Happy und Negative zu
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  null Zugänge und null Formbefunde. Die Fallliste weist ein direktes bestandenes Happy-Orakel und zwei direkte
  bestandene Negative-Orakel aus.
- Der Vertragslauf im Vollgate auf `e64c3e35d` meldet 558 bestandene Fälle. Davon stammen 406 aus dem gültig
  übernommenen `blf-testing`-Bericht und 152 aus der `open-iam-testing`-Stichprobe.
- `make gates` lief von 17:35:42 bis 17:42:24 MEZ auf dem sauberen Technikstand `e64c3e35d` und endete mit Exit 0.
  Das Doku-Gate prüfte 2.819 Dateien ohne Befund. `make stempel-check` meldete gültige Selbstprobe und Stempel.
  Der unabhängig erneut ermittelte Inhalts-Hash
  `4e4551b340d4812f8ec6b875f299dd7b1448b587a955c44e6a68ac480e41472e` und der unveränderte HEAD stimmen
  mit beiden Gate-Quittungen überein. Das Vollgate hinterließ einen sauberen Arbeitsbaum einschließlich der Stempel.

## Empfindlichkeit der Orakel

Die getrennte Gegenprobenkopie auf `f5f66416dab327cf306d76567f4c16b149234a5f` verwendet zur regulären Quellbasis
`40d96767` bytegleiche Kotlin- und Buildquellen. Beide Stände unterscheiden sich nur in der Sensorbeschreibung.
Die Prüfkopie ändert genau drei erwartete Testwerte. `make test` endete um 17:21:44 MEZ mit Exit 2. Die vier
archivierten XML-Suiten enthalten auf beiden JDKs je drei gezielte `org.opentest4j.AssertionFailedError`.
Die übrigen 29 Fälle je JDK bestanden. Laufzeitfehler und Auslassungen traten in diesen Suiten nicht auf.

| Orakel | Geänderter Sollwert | Beobachtung auf beiden JDKs |
|---|---|---|
| Neu berechneter Anzeigename | `Ada Lovelace` | Der Worker hat `Ada Byron` gespeichert. |
| Direktzyklus bei Übergabe | `RULE_PACKAGE_REJECTED` | Der Katalog meldet `RULE_CYCLE_DETECTED`. |
| Dreierzyklus bei Aktivierung | `RULE_PACKAGE_REJECTED` | Der Katalog meldet `RULE_CYCLE_DETECTED`. |

## Verdikt

Die technische DoD ist auf `e64c3e35d` bestätigt. Dazu gehören die fachlichen Orakel auf beiden JDKs, die zwei
Matrixabgänge, Gegenproben, gültige native Stempel, der Vertragslauf und das Vollgate. Die formale Closure hält
Berichte, Risikoausgänge, Registersichtung, Lerneintrag und den Lieferabgleich in §7 fest.
