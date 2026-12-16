# Slice slice-470: Zwei Katalognachweise in der Matrix verankern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-008` (Status und Vorwärtsübergänge), `SPEC-545` Anm. 12 (Fall und Matrix),
`SPEC-542` Anm. 10 Nr. 6 und 7 (Auslöser der Pflichtläufe).

**Verantwortlich:** Codex · Zweig: `slice-470`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zwei bestehende Unit-Methoden im `blf-catalog` belegen den Lifecycle der Regelpaketstände und beide
Boundary-Kriterien des Schemavergleichs. Je eine bestätigte Zuordnung steht in der Matrix bei den Unit-Fällen.

Der Quelltextdiff umfasst Orakel und KDoc dieser Methoden im Testquellsatz. Der Comparator arbeitet auf
abgeleiteten Snapshots. Die erneute Framework-Initialisierung, Datenhaltung und der native Regelpaketwechsel
gehören zu ihren eigenen Nachweisen. Die `Happy Path`- und `Negative`-Zeilen des Lastenhefts liegen außerhalb
beider Zuordnungen. Die bestehenden Assertions zum kompatiblen Release-Standsvergleich sind Bestandteil des Falls.

## 2. Definition of Done

- [ ] Der Katalogfall belegt `DRAFT`, `PUBLISHED` und `RETIRED` je Paketkennung, Version und Digest.
      Der abgewiesene Rückaktivierungsversuch erhält den aktiven Stand und die Lifecycle-Werte. Die kanonische
      Snapshotform bleibt beim Paketwechsel gleich und enthält kein Feld `status`. Der unveränderte Begleitfall
      `SnapshotFormTest` hält die vollständige kanonische Form und die Version eines registrierten Snapshots.
- [ ] Der Vergleichsfall belegt beide Boundary-Sätze aus
      [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich).
      Der Wechsel von nullbar zu Pflicht meldet Inkompatibilität mit Typ und Feld bei unveränderten Snapshots.
      Die fünf benannten inkompatiblen Änderungen und das kompatible neue nullbare Feld ergeben je den
      vollständigen Bericht. Der Vergleich hält pro Aufruf beide Versionen und kanonischen Bytes fest.
- [ ] Die erzeugte Matrix enthält `SPEC-008` und das Boundary-Kriterium mit regulär bestandenen Unit-Nachweisen.
      Der Vergleich vor und nach dem Lauf belegt die beiden Abgänge aus *Ohne Nachweis*, den Fallbezug und
      0 Befunde. Die Zuordnung der übrigen Kriterien folgt dem bestehenden Bestand.
- [ ] `make test` belegt beide Methoden und die Begleitfälle auf JDK 21 und 25. `make coverage-check`,
      `make spec-abdeckung` und `make gates` sind auf dem Prüfstand belegt. `make stempel-check` bestätigt
      die gültigen Integrations- und Generatorstempel. Bei einem fehlenden oder ungültigen Stempel fährt
      `make integration-test` nach bestehender Bindung. §7 belegt den Diffabgleich für den E2E-Auslöser.
- [ ] Getrennte Reviewer- und Verifierberichte liegen in `docs/reviews/`. §7 nennt den Steering-Loop-Lerneintrag,
      die Registersichtung und je Risiko einen belegten Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Die Kotlin-Pfade sind relativ zu
`blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RulePackageCatalogTest.kt` | update | Lifecycle, aktiver Stand und kanonische Snapshotform im vorhandenen Übergabefall verknüpfen. Ein Tag auf `SPEC-008`. |
| `snapshot/SnapshotComparatorTest.kt` | update | Im bestehenden Release-Vergleich beide Boundary-Ausgänge vollständig prüfen. Ein Boundary-Tag, dazu ein lokaler Vergleichshelfer. |
| `snapshot/SnapshotFormTest.kt` | lesen | Vorhandene vollständige kanonische Form und feste Version des registrierten Snapshots als Begleitbeleg lesen. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | update | Bei erweiterter Sensorbindung Katalog-Lifecycle und Snapshot-Vergleich mit ihrer Prüfreichweite aufführen. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Stempel aus gültigen Läufen auf dem abgeglichenen Stand. |
| Wellenplan, Roadmap, `docs/reviews/` und Beobachtungs-Register | ergänzen | Reihenfolge, Messstand, getrennte Berichte und fällige Evidence verankern. |

### Bestandsabgleich vor der Zuordnung

Auf Ausgang `484e042c2` verzeichnen die Testdateien die folgenden Fallannotationen und Kennungs-Tags. Der
Startabgleich wiederholt die Messung am veröffentlichten Stand und verankert die Vorabmessung im Plan.

| Datei | Fallannotationen | Kennungs-Tags | Erwartete zusätzliche Fallzuordnung |
|---|---:|---:|---|
| `RulePackageCatalogTest.kt` | 13 | 23 | `SPEC-008` an der Methode „Uebergabe vergibt sequence und speichert, Aktivierung macht den Stand aktiv“. |
| `snapshot/SnapshotComparatorTest.kt` | 17 | 1 | [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) Boundary an „zwei Release-Stände der Typen - ein neues nullbares Feld ist kompatibel, ein neues Pflichtfeld nicht“. |
| `snapshot/SnapshotFormTest.kt` | 11 | 11 | Vorhandene Begleitzuordnungen zur kanonischen Form und Version, keine zusätzliche Matrixzeile. |

```bash
basis=blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog
for pfad in "$basis/RulePackageCatalogTest.kt" "$basis/snapshot/SnapshotComparatorTest.kt" \
    "$basis/snapshot/SnapshotFormTest.kt"; do
    git ls-files -- "$pfad"
    rg -c '^\s*@(Test|TestFactory|ParameterizedTest)(\b|\()' "$pfad"
    rg -c '@spec\s+(SPEC|LH)-' "$pfad"
done
```

### Satz- und Zustandsmatrix

| Festlegung / Satz | Orakel | Grenze und Begleitträger |
|---|---|---|
| `SPEC-008` · `DRAFT` für Regelpaketstände | Beide normal übernommenen Stände sind vor Aktivierung `DRAFT`. Der aktive Satz ist leer. | Regulärer Katalog mit speicherinternem Records-Träger. |
| `SPEC-008` · Übergänge durch Aktivierung, nur vorwärts | Aktivierung des ersten Stands liefert `PUBLISHED`/`DRAFT`, Aktivierung des späteren `RETIRED`/`PUBLISHED`. Jeweils Vergleich nach Paketkennung, Version und Digest. Rückaktivierung liefert `RULE_PACKAGE_SUPERSEDED`, aktiver Satz und Lifecycle bleiben erhalten. | `RuleActivationPostgresTest` trägt aktiven Stand und reale Transaktionswirkung. |
| `SPEC-008` · Snapshot ohne Status | Geparste kanonische Schemaform des Fixture-Snapshots ohne `status` und bytegleich über alle Übergänge hinweg. | `SnapshotFormTest` prüft die vollständige kanonische Form und den SHA-256-Versionswert eines registrierten Snapshots. Die Version der Lifecycle-Fixture ist leer. |
| [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) · Boundary nullbar zu Pflicht | Aus Release-Typen abgeleitete Stände liefern `INCOMPATIBLE`, genau Typ `release`, Feld `a` und Merkmal `required`. Version und kanonische Bytes jeder Eingabe vor und nach dem Aufruf gleich. | Reiner Schemavergleich. |
| [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) · Boundary Änderungsarten | Je eigener zweiter Stand für Datentyp, neues Pflichtfeld, engeren Wertebereich, entferntes Feld, geänderte Pseudonymisierung und neues nullbares Feld. Fünf `INCOMPATIBLE`, letzteres `COMPATIBLE`. Je Aufruf vollständiger Bericht und unveränderte Eingabesnapshots. | Genau diese sechs Varianten. Die Matrix fasst beide Boundary-Sätze unter demselben Kriterium zusammen. |

Die Vorabmessung fährt den regulären Unit-Einstieg und die Matrix auf einem festen veröffentlichten Ausgang
mit separatem Testdiff. §3 übernimmt vor dem Anspruch den Laufstand, die Endquittung, beide JDK-Ergebnisse, die
Ausgangs- und Folgematrix samt Differenz und die belegten Fälle. Vorbereiteter Ort ist der Messbelegordner
`matrix-katalog-nachweis-entwurf`. Die erwartete Differenz betrifft genau diese zwei *Ohne Nachweis*-Zeilen.

### Bestandene Vorabmessung

Der isolierte Lauf `make coverage-check spec-abdeckung` auf `484e042c2` mit `versuchsquellen.diff`
endete am 16.12.2026 um 14:21:36 MEZ mit Exit 0. Die Katalog-, Vergleichs- und Formfälle bestanden auf
JDK 21 und 25. `unit-ende.tsv` und die JUnit-Berichte im Messbelegordner tragen den Ausführungsstand.
Die Vorabmatrix weist 2.348 Fälle mit Kennung, 502 Festlegungen ohne Nachweis und 0 Befunde aus.
`matrix-abgaenge.txt` weist genau `SPEC-008` und das Boundary-Kriterium aus
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) als
Abgänge aus. `matrix-zugaenge.txt` ist leer. Die zwei Nachweise gehören zu vorhandenen Testmethoden.

Review hält die Tags gegen die vollständigen Satzorakel, den bestehenden Begleitfall und den geschlossenen
E2E-Auslöser aus `SPEC-542` Anm. 10 Nr. 7. Der Verifier kann an getrennten Testdaten bzw. Erwartungen eine
falsche Lifecycle-Zuordnung und ein falsches Klassifikations- oder Änderungsmerkmal pro Probe einbringen.
§7 nennt Soll, tatsächlichen Ausgang und Basis der gefahrenen Gegenproben. Der Diff unter `blf-catalog/src/test`
und seinen Doku- und Stempelpfaden trifft keinen E2E-Auslöser. Die Integrationspflicht folgt dem Stempelabgleich.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 469](../done/slice-469-rollenbindung-neuberechnung-und-messmodelle-belegen.md) liegt auf veröffentlichtem
`main` in `done/`. Der Vorablauf nach §3 belegt auf überprüfbarem Stand beide JDK-Ergebnisse und genau die beiden
beabsichtigten vollständigen Matrixzuordnungen. Der Startabgleich hält die Testdateien, Fallzahlen und gemeinsamen
Schreibpfade gegen den veröffentlichten Stand.

**Rückführungen**

- `in-progress` → `next`, falls eine Matrixzuordnung weitere Kriterien, Produktlogik oder einen neuen Träger braucht.
- `in-progress` → `open`, falls der reguläre Nachweis ausbleibt oder die geplanten Schreibpfade belegt sind.

## 5. Closure-Trigger

Die beiden Orakel sind auf dem zusammengeführten Stand durch reguläre Unit-Läufe und einen reproduzierbaren
Matrixabgleich belegt. Vollgate, Stempelabgleich, unabhängige Rollenberichte und E2E-Triggerprüfung liegen vor.
§7 nennt Lerneintrag, Registersichtung und die belegten Risikoausgänge.

## 6. Risiken und offene Punkte

- Ein Tag deckt allein einen Teil der Festlegung. Review und Verifier prüfen je Satz den tatsächlichen Träger.
  **Ausgang** · bei Closure eintragen.
- Die Zuordnung hängt an Testsortierung, Statusreihenfolge im Speicher oder einem Teilvergleich des Berichts.
  Die Orakel vergleichen Schlüssel bzw. vollständige Fachwerte. **Ausgang** · bei Closure eintragen.
- Der veröffentlichte Ausgang verändert die Matrixbasis. Der abgeglichene Lauf zählt die tatsächlichen
  Zuordnungen und prüft die betreffenden Zeilen. **Ausgang** · bei Closure am gültigen Stand festhalten.

## 7. Closure-Notiz

- **Liefermessung und Matrix** · Stand, beide Unit-Quittungen, Fallbezug und Zeilendifferenz.
- **Review, Verifikation und Gates** · Berichte, Gegenproben, gültige Stempel und Diffprüfung zum E2E-Auslöser.
- **Steering-Loop-Eintrag, Registersichtung und Risikoausgänge** · bei Closure belegen.
- **Drei Paarungen** · Prüfung durch die Wellen-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Der Schnitt liegt in einem Modul und einer Unit-Bindung. Doku und Stempel erfassen dieselben Nachweise.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist offen (32 Evidence-Dateien bei Sichtung). Die Satzmatrix hält den Umfang pro Tag gegen Eingänge und Orakel.
[Fall schreibt das Ist fest](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/state.md)
ist verkörpert (20 Evidence-Dateien bei Sichtung). Schlüssel und fachliche Änderungen bestimmen den Vergleich.
§7 verankert etwaige Evidence.

**Modus Greenfield.** Für alle berührten Pfade gilt der deklarierte Default-Modus.
