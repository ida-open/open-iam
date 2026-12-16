# Verifikation zu Slice 470 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-470`, veröffentlichte Anspruchsbasis `c1a8fd43b5bde9546e8496b37363ccbe41fa0f39`,
technischer Prüfstand `475f59a46b045a6ae64df670c4adec0ccb9a2dbc`.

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

- Slice 470 §1–3 und §5–7, Welle 011 §3 und §5. `SPEC-008` zum Lifecycle,
  `SPEC-027` zum Regelpaketstand, `SPEC-255` zum Snapshot, `SPEC-542` Anm. 10 Nr. 6 und 7 und
  `SPEC-545` Anm. 12 zur Fallmatrix.
- Beide Boundary-Sätze aus
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich).
- Stempel, Abdeckung, Kennungen und Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Lifecycle.** Der reguläre Übergabefall vergleicht den Status je Paketkennung, Version und
  Digest. Nach Übergabe sind beide Stände `DRAFT`. Die erste und zweite Aktivierung ergeben
  `PUBLISHED/DRAFT` und `RETIRED/PUBLISHED`. Nach der zurückgewiesenen Rückaktivierung mit
  `RULE_PACKAGE_SUPERSEDED` behält der Katalog den zweiten aktiven Stand und die Lifecycle-Werte.
  Die kanonische Schemaform des Fixture-Snapshots ist bei allen beobachteten Übergängen bytegleich
  und enthält kein `status`-Feld. Der unveränderte Begleitfall `SnapshotFormTest` vergleicht
  die kanonische Form und den SHA-256-Versionswert eines registrierten Snapshots.
- **Schemavergleich.** Der Release-Wechsel von nullbar zu Pflicht meldet `INCOMPATIBLE`
  für Typ `release`, Feld `a` und Merkmal `required`. Die fünf Änderungen von Datentyp,
  Pflichtfeld, Wertebereich, entferntem Feld und Pseudonymisierung liefern je einen vollständigen
  inkompatiblen Bericht. Das neue nullbare Feld liefert einen vollständigen kompatiblen Bericht.
  Für jeden dieser Vergleiche prüft der Helfer die unveränderten Versionen und kanonischen Bytes
  beider Eingaben. Der gleich gebliebene Release-Stand erfüllt weiterhin den Vergleich ohne Änderungen.
- **Matrix.** Die beiden Methoden halten ihre Unit-Zuordnungen aus den regulär bestandenen Läufen.
  Der Vergleich der beiden Git-Bestände weist exakt zwei Abgänge und keinen Zugang aus.
- **Unit-Läufe und Sensoren.** Beide JDKs führen die zwei erweiterten Methoden und
  `SnapshotFormTest` erfolgreich aus. Sensorindex und Beschreibung nennen Lifecycle und
  vollständige Snapshot-Berichte mit ihrer Beobachtungsgrenze.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **Slice-E2E.** Der Nettodiff umfasst die beiden Katalog-Unit-Dateien sowie Sensor-, Matrix-
  und Stempeldateien. Keiner dieser Pfade gehört zur geschlossenen Auslöserliste in
  `SPEC-542` Anm. 10 Nr. 7. Der Plan hält die Prüfung des Auslösers in §7 fest.
- **Berichte und Closure.** Reviewer und Verifier prüfen getrennt. §7 verankert die beiden
  Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge. Die drei Paarungen prüft
  die Wellen-Closure.

Die Lifecycle-Suite beobachtet den regulären Katalog mit speicherinternem Records-Träger.
Der Schemavergleich arbeitet auf abgeleiteten Snapshots. Der native Regelpaketwechsel und dessen
Transaktionswirkung gehören zum PostgreSQL-Träger. Die erneute Framework-Initialisierung gehört
zum entsprechenden Happy-Path-Kriterium. Die Matrixzuordnungen gelten für die Unit-Orakel aus §3.

## Messung und Laufbelege

- Der isolierte Vorablauf auf `484e042c2` mit dem festgehaltenen Quelldiff endete um
  14:21:36 MEZ mit Exit 0. Die offizielle reguläre Messung auf
  `aa023b1704ef508c5b0ed250378c6e136b5f3448` endete um 14:25:25 MEZ mit Exit 0.
  Die archivierten regulären JUnit-Suiten belegen je JDK 13 Katalog-, 17 Vergleichs- und 11 Formfälle
  ohne Fehler, Fehlschläge oder Auslassungen.
- Auf dem offiziellen Quellstand laufen die Unit-Einheiten von `blf-catalog`, `blf-testing`
  und `referenzanwendung` auf beiden JDKs tatsächlich und melden jeweils `PASS`. Die
  Messdateien führen die Eingabekennung ihrer JDK-21-Stempel. `475f59a46` übernimmt Matrix,
  Unit-Stempel und Messdateien bei bytegleichen Unit-Quellen.
- Das Coverage-Gate bestätigt 1.296/1.350 gedeckte Zeilen (96,0 %) und 919/1.048 Zweige
  (87,6 %) für `blf-catalog`. Es hält die Untergrenze von 95 %.
- Die offiziellen Vorher-/Nachher-Dateien sind bytegleich mit den Git-Matrixständen auf
  `c1a8fd43b` und `475f59a46`. Ein unabhängiger Zeilenvergleich des Blocks *Ohne Nachweis*
  bestätigt 504 vor und 502 nach dem Lauf. Genau `SPEC-008` und das Boundary-Kriterium aus
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
  sind abgegangen. Die Fallliste weist die beiden einschlägigen Methoden mit `Unit` und `PASS` aus.
  Die offizielle Matrix nennt 2.353 getaggte Fälle und null Formbefunde.
- Das Vollgate lief am 16. Dezember von 14:26:07 bis 14:30:39 MEZ auf dem sauberen Stand
  `475f59a46` und endete mit Exit 0. Das Doku-Gate prüfte 2.798 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `cf71f6b2025dc7f20563428a70f848ed1a433f788c628f384ee3bfb61ec6e780`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Die drei Integrationsstempel und die zwei
  DDL-Stempel sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `475f59a46`. Die beiden Varianten ändern allein Erwartungen im
Unit-Quellsatz. Der Lauf `make test` endete um 14:32:11 MEZ mit dem erwarteten Exit 2.
Die archivierten XML-Suiten belegen je JDK genau zwei gezielte `org.opentest4j.AssertionFailedError`
und 41 weiterhin bestandene Fallnamen aus den drei regulären Suiten einschließlich `SnapshotFormTest`.
Beide JDKs melden in diesen Suiten null Laufzeitfehler und null Auslassungen.

- **Lifecycle.** In Zeile 91 von `RulePackageCatalogTest` der Prüfkopie erwartet die Status-Map
  für die zweite übergebene Version vor Aktivierung `PUBLISHED`. Der Katalog liefert `DRAFT`
  für beide Versionen. Paketkennung, Version, Digest und der erste Statuswert stimmen überein.
- **Schemavergleich.** Der Bericht zu Typ `release`, Feld `a` und Merkmal `required`
  erwartet `COMPATIBLE`. Die aus den registrierten Release-Typen abgeleiteten Snapshots liefern
  `INCOMPATIBLE` in Bericht und Änderungseintrag. Beide XML-Stacks zeigen den Aufruf aus
  Zeile 438 von `SnapshotComparatorTest`.

## Befund am Plan und Verdikt

§2 des Prüfstands verwendet „pro Aufruf“ für den Erhalt der Eingabesnapshots. Der unveränderte
Vergleich ohne Änderungen beobachtet die Ergebnisgleichheit. Die neuen Boundary-Vergleiche
halten zusätzlich die Version und Bytes beider Eingaben fest. Der Closure-Inhaltscommit ordnet
das stärkere Unverändertheitsorakel ausdrücklich den Boundary-Vergleichen zu und führt die
Gleichheitsprobe als Begleitfall.

**Verdikt.** Die technische DoD und die beiden Matrixzuordnungen sind bestätigt.
Der unabhängige Code-Review prüfte dieselben Unit-Quellen. Der Closure-Inhaltscommit
verankert die Planpräzisierung, die beiden Berichte, den Lerneintrag und die Risikoausgänge.
Die E2E-Auslöserprüfung folgt
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
