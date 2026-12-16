# Slice slice-476: Anzeigenamen-Neuberechnung und Zyklusabweisung belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** [SPEC-004](../../../../spec/specification.md#spec-004--recalculation-job)
und [SPEC-027](../../../../spec/specification.md#spec-027--regelpaket) als Bestandsverträge,
[SPEC-461](../../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 2 a) und b) sowie
[SPEC-011](../../../../spec/specification.md#4-fehler-codes-und-logging-felder). SPEC-542 Anm. 10 und
SPEC-545 Anm. 12 regeln Prüfstand und Matrix.

**Verantwortlich:** Codex (Zweig `slice-476`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die regulären Unit-Tests belegen, dass eine Änderung des gelesenen Familiennamens einen
nachvollziehbaren Neuberechnungsauftrag und einen deterministischen Anzeigenamen ergibt und dass ein Zyklus
bei der Übergabe oder Aktivierung einen bereits gültigen aktiven Stand bestehen lässt.

Der Testquellumfang umfasst eine KDoc-Zuordnung am unveränderten Engine-Orakel, zwei Katalogfälle in
einer neuen Testklasse und den zusätzlichen Snapshot-Parameter der vorhandenen Katalog-Fixture. Die
Katalogfälle verwenden die regulären Übergabe- und Aktivierungspfade.
Der Engine-Fall verwendet einen gültigen aktiven Stand als Voraussetzung.
Der Slice führt nur die Matrixzeilen Happy und Negative. Die doppelte Broker-Zustellung und das
eigenständige E2E-Szenario E2E-018 folgen ihren bestehenden Nachweispflichten. Produktion und Untergrenzen
bleiben auf dem Bestand.

## 2. Definition of Done

- [x] Der bestehende Engine-Fall zeigt einen gültigen aktiven Stand und die Auswertung zweier Textfelder.
      Eine Änderung des ungelesenen E-Mail-Felds lässt die Auftragszahl gleich. Der geänderte Familienname
      erzeugt einen ausstehenden Auftrag mit `causeVersion = 4`. Der reguläre Worker speichert
      `Ada Byron` in Objektversion 5.
- [x] Der direkt zyklische Nachfolgeentwurf ergibt beim Einreichen `RULE_CYCLE_DETECTED`. Der für sich
      azyklische zweite Entwurf wird als Entwurf übernommen. Bei der Aktivierung ergibt der Zyklus über
      drei berechnete Textfelder `RULE_CYCLE_DETECTED`. Je Fall bleiben der Katalogbestand seit dem
      abgewiesenen Schritt sowie aktive Stände, Versionen, Digests, Sequenzen und kanonische Bytes gleich.
      Jeder ausgelesene Paketstand entspricht seinem aktiven Zeiger.
- [x] `make test` belegt die getaggten Unit-Fälle auf JDK 21 und JDK 25. `make spec-abdeckung` bindet exakt
      Happy und Negative an die bestandenen Unit-Fälle. Gegen die veröffentlichte Matrix gehen allein
      diese beiden Schlüssel ab. Zugangs- und Befundlisten bleiben leer.
- [x] `make contract-test`, `make gates` und der Stempelabgleich belegen den exakten Technikstand. Ungültige
      Integrations- oder Generator-Einheiten werden nach der geltenden Stempelregel erneuert.
- [x] Sensorindex und Beschreibung der Unit-Prüfung folgen der neuen Fallbindung.
- [x] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`; §7 enthält die Berichte,
      Risikoausgänge, die Registersichtung und den Steering-Loop-Lerneintrag.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-catalog` · Unit-Test `RulePackageCycleTest.kt` im Paket `io.github.pt9912.openiam.blf.catalog` | neu | Produktive Katalogaufrufe und Vergleich der zuvor aktiven Paketstände für Negative. |
| [`CatalogFixture.kt`](../../../../blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/CatalogFixture.kt) | update | Weiteren typisierten Snapshot für den Dreierzyklus zulassen, bestehende Aufrufe verwenden den bisherigen Default. |
| [`RecalculationTest.kt`](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationTest.kt) | KDoc | Bestehendes Happy-Orakel unmittelbar der Matrix zuordnen. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Fallbindung für Katalog und Engine am Sensor nachziehen. |
| [`docs/developer/spec-abdeckung.md`](../../../developer/spec-abdeckung.md) | erzeugt | Regulären Matrixlauf und Vergleich mit veröffentlichtem Ausgang festhalten. |
| `stempel/` | Läufe schreiben | Geprüfte Einheiten samt tatsächlichen Berichten und Messdateien liefern. |

| Satz aus dem Kriterium | Einstieg und beobachtbarer Ausgang |
|---|---|
| Happy: Änderung eines gelesenen Textfelds legt einen Auftrag an, aktualisiert den Zielwert und benennt die auslösende Version. | „allein die Aenderung eines gelesenen Attributs rechnet neu“ prüft den gezielt ausstehenden Auftrag, dessen Ursachenversion, den gespeicherten Anzeigenamen und die Objektversion. |
| Negative: Ein direkt zyklischer Entwurf wird mit eindeutiger Fehlerkennung abgelehnt und lässt den gültigen Stand aktiv. | „Direkter Zyklus wird bei Übergabe abgewiesen und hält den aktiven Stand“ veröffentlicht einen gültigen Stand und reicht danach seinen Nachfolger mit Selbstbezug des berechneten Feldes ein. |
| Negative: Eine mittelbare zyklische Abhängigkeit wird bei angeforderter Veröffentlichung mit derselben eindeutigen Fehlerkennung abgelehnt. | „Paketübergreifender Dreierzyklus wird erst bei Aktivierung abgewiesen“: Der Katalog führt drei gültige Pakete mit der Kette aus `sort_name`, `search_name` und `display_name`. Der für sich azyklische Entwurf wird entgegengenommen. Bei der Aktivierung wird der Dreierzyklus abgewiesen. Der Zustand nach der Entgegennahme bleibt erhalten. |

**Bestand.** Das vorhandene Engine-Orakel verwendet das bereits gebundene Regelpaket und den regulären Worker.
Das vorhandene Checker-Orakel kennt direkte und mittelbare Abhängigkeiten. Die neue Klasse schließt die Lücke
des erhaltenen gültigen Katalogstands über die regulären produktiven Katalogaufrufe. Die reguläre Fixture
erhält im Test ein drittes berechnetes Textfeld. Der Vergleich beim Dreierzyklus erfolgt nach der erlaubten
Entgegennahme und umfasst den Katalogbestand. Die Prüfung dieses Bestands ist vom separaten Abweisungsaudit
abgegrenzt. `make solid-check coverage-check spec-abdeckung` endete auf Vorabbasis `6c55333b8` um 17:10:44 MEZ
mit Exit 0. Beide JDKs belegen je 30 Fälle in `RecalculationTest` und zwei in `RulePackageCycleTest` ohne Fehler
oder Auslassungen. Aus dem Matrixrest von 495 auf 493 gehen genau Happy und Negative zu
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ab.
Zugangs- und Befundlisten sind leer. Alle drei nativen Prüfeinheiten stehen auf PASS.

**Parallelarbeit.** Die Testquellen von Slice 476 liegen in `blf-catalog` und `blf-engine`. Slice 474 führt
den Outbox-Leseschnitt im PostgreSQL-Adapter. Sensorindex, erzeugte Matrix und Prüfartefakte beanspruchen
eine gemeinsame Lieferreihenfolge. Beide Slices übernehmen diese Dateien nacheinander. Wechselt der
veröffentlichte Hauptstand, setzt der liefernde Lauf seinen Zweig durch Rebase auf den aktuellen `main`,
prüft den zusammengeführten Diff und
bindet die neu erzeugte Matrix und Stempel an genau diesen Stand durch das Vollgate. Prüfartefakte stammen
aus bestandenen Läufen der jeweiligen Einheiten.

Der vorgesehene Diff betrifft Katalog- und Engine-Unit-Tests, Markdown und erzeugte Stempel.
Der Lieferdiff nach dem letzten Abgleich mit `main` entscheidet über E2E nach SPEC-542 Anm. 10 Nr. 7.
Liegt ein Auslöser vor, laufen nach Nr. 6 b) alle E2E-Targets nacheinander auf diesem Stand vor der
Zusammenführung nach `main`. Für E2E-018 gilt die eigenständige Nachweispflicht aus §1.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 475](../done/slice-475-abweisung-fehlender-und-nicht-typpruefbarer-regelstaende-belegen.md) ist
veröffentlicht abgeschlossen. Der reguläre Vorablauf belegt Happy und Negative auf beiden JDKs und genau
die vorgesehenen Matrixabgänge. Testquellen, Sensor- und Veröffentlichungspfade sind mit den aktiven
Läufen abgeglichen. Die WIP-Regel der Modulfolge gilt.

**Rückführungen**

- `in-progress` → `next`, wenn das Orakel neue Produktlogik oder einen weiteren fachlichen Schnitt verlangt.
- `in-progress` → `open`, wenn der Vorabbeleg auf der Anspruchsbasis ausbleibt oder die Quellpfade belegt sind.

## 5. Closure-Trigger

Auf dem technischen Nachweisstand sind alle drei Unit-Fälle je JDK bestanden. Die Matrixdifferenz hält
genau beide Schlüssel fest. Vollgate, echte Stempel, getrennte Rollenberichte und E2E-Triggerprüfung liegen
vor. §7 verankert die Laufbelege, Risikoausgänge, Registersichtung und den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein bereits bei der Übergabe abgewiesener Entwurf würde den gemeinsamen Graphen bei der Aktivierung
  nicht erreichen. Der zweite Test übernimmt zuerst erfolgreich den für sich gültigen Entwurf.
  **Ausgang** · siehe §7.
- Ein gleichzeitig publizierter Slice kann die gemeinsame Matrix oder Stempelbasis verändern.
  Die Lieferfolge bindet die erzeugten Dateien und das Vollgate an den zusammengeführten Stand.
  **Ausgang** · siehe §7.

## 7. Closure-Notiz

**Lieferung.** Der reguläre Worker übernimmt den geänderten Familiennamen, speichert `Ada Byron`
in Objektversion 5 und führt `causeVersion = 4` am Auftrag. Die Änderung der ungelesenen E-Mail-Adresse
lässt die Auftragszahl gleich. Der Katalog weist den Selbstbezug beim Einreichen mit
`RULE_CYCLE_DETECTED` ab. Beim paketübergreifenden Fall übernimmt er zunächst den für sich azyklischen
Entwurf. Dessen Aktivierung schließt die Kette `sort_name → search_name → display_name → sort_name`.
Die Abweisung erhält den jeweiligen Katalogbestand und die aktiven Stände einschließlich Version,
Digest, Sequenz und kanonischer Bytes. Das Orakel vergleicht jeden gelesenen Paketstand
mit seinem aktiven Zeiger.

**Unit und Matrix.** Auf dem veröffentlichten Anspruch `d12718ce8` ändern sich die drei
geplanten Unit-Dateien, die Sensorbeschreibungen, die erzeugte Matrix und die
Unit-Prüfartefakte. Die Messung auf dem Technikvorgänger `40d96767e` endete um 17:35:41 MEZ.
`RecalculationTest` und `RulePackageCycleTest` belegen je JDK 30 und zwei bestandene Fälle
ohne Auslassung. `make spec-abdeckung` bindet genau einen Happy- und zwei Negative-Fälle an
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
Der offene Block sinkt von 495 auf 493.
Zugangs- und Befundlisten sind leer.

**Gegenproben.** Die separate Prüfkopie verwendet die regulären Testquellen des Lieferdiffs
auf dem veröffentlichten Anspruch `d12718ce8`. Je JDK melden beide Katalogfälle bei
erwartetem `RULE_PACKAGE_REJECTED` den tatsächlichen Code `RULE_CYCLE_DETECTED`. Der Engine-Fall
meldet bei erwartetem `Ada Lovelace` den gespeicherten Wert `Ada Byron`. Damit sind sechs
gezielte Assertion-Fehler belegt. Die Gegenwerte betreffen allein die erwarteten Testergebnisse.

**Prüfbelege.** [Review](../../../reviews/2026-12-16-slice-476-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-476-abschluss-verifikation.md) belegen den
Technikstand `e64c3e35d`. `make gates` einschließlich `make contract-test` und
`make stempel-check` endete um 17:42:24 MEZ mit Exit 0. Die Matrix weist alle drei
Integrationseinheiten als PASS aus. Der technische Quelldiff berührt Unit-Tests, Markdown und
Unit-Prüfartefakte. Am Lieferstand nach dem letzten Abgleich mit `main` greift der E2E-Auslöser
nach SPEC-542 Anm. 10 Nr. 7 nicht.

**Validierung.** n/a · reine Test- und Nachweisarbeit.

**Risikoausgänge.** Die erfolgreiche Entgegennahme vor dem Aktivierungsversuch stellt sicher, dass
der paketübergreifende Entwurf den produktiven Aktivierungspfad erreicht. Die Liefermessung
vergleicht ihre Matrix mit dem veröffentlichten Anspruch und das Vollgate bindet Stempel und
Matrix an den exakten Technikstand.

**Steering-Loop.** Für eine Abweisung nach erfolgreicher Entgegennahme erfasst das Orakel
Katalogbestand und aktive Zeiger am Übergang zum abzuweisenden Schritt. Die
Sichtung von
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
bindet Happy an die Neuberechnung und Negative an beide Zyklusfälle. Die Wellen-Closure
prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Repo-Sub-Area `*` (ALL) umfasst die zwei Unit-Module
und die gebundene Nachweisauswertung.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
führt im gesichteten Register 33 Belege. Die Tags benennen die beiden beobachteten Abnahmekriterien.
E2E-018 und die Broker-Doppelzustellung haben eigene Nachweise.

Alle berührten Sub-Areas sind GF.
