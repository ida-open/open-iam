# Review-Report: slice-470 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** Veröffentlichter Planstand `c1a8fd43b5bde9546e8496b37363ccbe41fa0f39` bis zum technischen
Kandidaten `475f59a46b045a6ae64df670c4adec0ccb9a2dbc`. Der Kandidat ergänzt den Quellstand
`aa023b1704ef508c5b0ed250378c6e136b5f3448` um Matrix und Unit-Stempel. Die beiden Kotlin-Blobs entsprechen
dem Vorabdiff `versuchsquellen.diff` auf `484e042c21dcc374a19fb7a39e88e268aba831ed` aus dem Belegordner
`matrix-katalog-nachweis-entwurf`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- Slice 470 §1 und §3, [Welle 011 §3](../plan/planning/done/wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).
- [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  beide Sätze des Boundary-Kriteriums.
- `SPEC-002`, `SPEC-008`, `SPEC-027`, `SPEC-255` Nr. 1 bis 3, `SPEC-513` Anm. 6, `SPEC-542` Anm. 10 Nr. 6 und 7
  und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-001` und `ARC-025` für den Typbestand und die Paketfreigabe. [Architektur](../../spec/architecture.md)
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md),
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 bis §3.9, §4 und §6 sowie die Reviews zu
  [Slice 342](2026-12-13-slice-342-review.md), [Slice 419](2026-12-13-slice-419-review.md) und
  [Slice 469](2026-12-16-slice-469-abschluss-review.md).

---

## Findings

Die Klassifikation folgt
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · LOW · Beschreibung reicht über das Orakel hinaus

- **Befund.** §2 sagt den Vorher-/Nachher-Vergleich von Versionen und Bytes „pro Aufruf“ zu. Der bestehende
  Vergleich identisch abgeleiteter Release-Stände prüft `COMPATIBLE` und den leeren Bericht. Die acht
  Änderungsvergleiche prüfen zusätzlich die Stabilität beider Eingaben.
- **Quelle.** Slice 470 §2 und Satzmatrix in §3, `AGENTS.md` §3.7.
- **Pfad.** Slice 470 §2 · `Der Vergleich hält pro Aufruf` und `SnapshotComparatorTest.kt` ·
  `SnapshotComparator.compare(one, release(ReleaseOne::class.java))`.
- **Durch ein Gate verifizierbar.** Nein. Die Reichweite der Aussage ist am Einsatz des Vergleichshelfers ablesbar.
- **Ausgang.** Die noch ausstehende Präzisierung in §2 betrifft den Wortlaut, beide Boundary-Sätze tragen am
  Kandidaten. Der engere Wortlaut für die Änderungsvergleiche ist für den Closure-Inhaltscommit vorgesehen.

### Lifecycle der Paketstände und Snapshotform

- In `RulePackageCatalogTest.kt` · `Uebergabe vergibt sequence und speichert, Aktivierung macht den Stand aktiv`
  liefert der reguläre Katalog zwei übernommene Stände. Das Orakel liest die vollständige Statusabbildung nach
  Paketkennung, Version und Digest und erwartet vorher `DRAFT`/`DRAFT` bei leerer Aktivmenge. Nach der ersten
  Aktivierung erwartet es `PUBLISHED`/`DRAFT`, nach der zweiten `RETIRED`/`PUBLISHED`. Der abgewiesene Rückversuch
  meldet `RULE_PACKAGE_SUPERSEDED` und erhält dieselbe Statusabbildung sowie den zweiten aktiven Stand.
- Der Fall liest das Wurzelobjekt der kanonischen Snapshotform und prüft das Fehlen von `status`. Die Form bleibt
  an allen vier Übergabepunkten gleich. Der Fixture-Snapshot hat eine leere Versionskennung. Der unveränderte
  Begleitfall `SnapshotFormTest` hält die vollständige kanonische Form und den SHA-256-Versionswert eines
  registrierten Snapshots. Die beiden Belege verbinden die Statusfreiheit mit dem Lebenszyklus nach `SPEC-008`.
  Die native Transaktionswirkung trägt der bestehende `RuleActivationPostgresTest`.

### Boundary des Schemavergleichs

- In `SnapshotComparatorTest.kt` · `zwei Release-Stände der Typen` belegt der Vergleich der Release-Stände zwei
  und drei `INCOMPATIBLE` samt Typ `release`, Feld `a` und Merkmal `required`. Der Fall führt sechs getrennte
  zweite Stände ein. Datentypwechsel, neues Pflichtfeld, engerer Wertebereich, entferntes Feld und andere
  Pseudonymisierung sind jeweils inkompatibel. Ein neues nullbares Feld ist kompatibel. Jeder Sollbericht
  umfasst Klassifikation und vollständige Änderungsliste einschließlich Typ, Feld, Art und Merkmal.
- Der Helfer erfasst in den Änderungsvergleichen die Versionskennung und die kanonischen Bytes beider Eingaben
  vorher und hält diese Werte danach einzeln fest. Der Tag trägt beide Boundary-Sätze. Die Happy- und die
  Negative-Zeile brauchen ihre jeweiligen Träger, einschließlich erneuter Framework-Initialisierung.
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)

### Sensorbindung und technische Reichweite

- Die beiden bestehenden Unit-Methoden behalten ihre Kennungen. `harness/README.md` §Sensors nennt „Katalog“
  in der Zeile `make test` und fasst „PostgreSQL-Adapter“ im Beschreibungsfeld als „Persistenz“ zusammen. Die
  Zelle hat 198 von höchstens 200 Zeichen. `harness/sensors/test.md` nennt die Lifecycle-Schlüssel sowie den
  vollständigen Bericht und die erhaltenen Versionen und kanonischen Bytes der Snapshot-Eingaben. Beide
  Bindungen stehen im selben Commit wie die Orakel.
- Der Quell-Diff betrifft `blf-catalog/src/test/` und zwei Markdown-Dateien des Harness. Die geschlossene
  Pfadliste aus `SPEC-542` Anm. 10 Nr. 7 enthält diese Pfade nicht. Integrations- und Generatorstempel werden
  separat technisch geprüft. [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Negativbefunde

- `blf-catalog/src/test/` ist geprüft, ohne Befund. Statusabbildung, Snapshotwerte und Tags tragen die Satzmatrix.
- `blf-catalog/src/main/` ist abgeglichen, ohne Befund. Der Produktquelltext bleibt bytegleich.
- `harness/` ist geprüft, ohne Befund. Die Sensorbeschreibung trifft die Reichweite der Orakel.
- `docs/plan/planning/` ist bis auf F-1 geprüft, ohne Befund. Die Satzmatrix in §3 trifft die Reichweite der Orakel.
- `docs/developer/` und `stempel/` sind im Kandidatendiff geprüft, ohne Befund. Der erzeugte Diff verschiebt genau
  die zwei Zeilen. Die übrigen neun Dateien gehören zu sechs protokolliert gelaufenen Unit-Einheiten. Der Prüfer
  verifiziert die Stempel separat.

## Gelesene Laufbelege

- Der Vorablauf auf `484e042c2` mit `versuchsquellen.diff` endete um 14:21:36 MEZ mit Exit 0. Die XML-Suiten
  weisen 13 Katalog-, 17 Vergleichs- und 11 Formfälle je JDK aus, jeweils ohne Fehler oder Auslassungen.
- Der Abgleich der Vorabmatrix weist 504 auf 502 Festlegungen ohne Nachweis aus und genau zwei Abgänge.
  Die beiden Falllistenzeilen für `SPEC-008` und das Boundary-Kriterium nennen die geänderten Methoden, Stufe
  Unit und `PASS`. Die Vorabmatrix meldet null Zugänge und null Formbefunde.
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
- Der technische Unit-Lauf auf `aa023b170` endete um 14:25:25 MEZ mit Exit 0. Das Protokoll weist für
  `blf-catalog` 1.296 von 1.350 Zeilen und 919 von 1.048 Zweigen aus. Der Matrixlauf auf der veröffentlichten
  Anspruchsbasis meldet 2.353 Fälle mit Kennung, 502 Festlegungen ohne Nachweis und null Formbefunde.
- Der technische Matrixabgleich hält dieselben zwei Abgänge und null Zugänge. Die abgelegten sechs XML-Berichte
  zu Katalog, Vergleich und Form bestätigen auf beiden JDKs dieselben Fallzahlen und deren Erfolg. Die beiden
  JDK-Einheiten von `blf-catalog`, `blf-testing` und `referenzanwendung` meldeten je `gelaufen PASS`.
  `git diff --check` zum technischen Kandidaten blieb leer. Der Diff zum Quellstand umfasst allein Matrix und Stempel.
- Das statische Review hält den fachlichen Diff und die gelesenen Belege fest. Die unabhängige Verifikation
  prüft technische DoD, Gate und Stempel.

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 0 | 0 |
| LOW | 1 | 1 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Beschreibung reicht über das Orakel hinaus.

## Verdikt

**Merge-blockierend:** nein. Beide Unit-Zuordnungen tragen ihre zugesagte Reichweite im Kandidaten `475f59a46`.
F-1 betrifft die noch ausstehende Präzisierung des Planwortlauts für den Closure-Inhaltscommit.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation.
