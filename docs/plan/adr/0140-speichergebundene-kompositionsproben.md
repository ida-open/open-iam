# ADR-0140: Speichergebundene Kompositionsproben der Referenzanwendung

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0108](0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 c) und die Fitness Function zur Test-Fixtures-Kante teilweise, durch die zusätzliche Bindung in Nr. 1 und 2
unten, sowie [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 1 a) teilweise, durch die ergänzende
Ausprägung der Unit-Stufe. Ferner [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 und der
fortgeltende Teil von Nr. 5 sowie die zugehörige Folgepflicht zu den Regelquellen, jeweils allein über die
abschließende Aufzählung der Sollform-Dateien und deren Aufnahme in die Prüfeinheit. Nr. 3 unten fügt die genaue
Sollform der Referenz-Build-Datei hinzu. Die übrigen Festlegungen dieser ADRs gelten fort.

**Bezug:** [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

**Schärft:** [SPEC-061](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[SPEC-076](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[SPEC-107](../../../spec/specification.md#spec-107--blf-modulmatrix),
[SPEC-110](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[SPEC-513](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Nr. 3,
[SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 1 a) und d),
[SPEC-082](../../../spec/specification.md#spec-082--negative-architecture-fixtures) `ARCH-NEG-33`.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die bisherige Unit-Bindung der Module trägt Fachlogik mit vertragsgeprüften Doubles. Ein Nachweis über tatsächliche
Zusammenarbeit mehrerer Kern- und IAM-Module benötigt ihren realen gemeinsamen Aufruf und die festgeschriebene
Wirkung. Die Referenzanwendung kennt diese Teilnehmer bereits. Die Doubles mit dem gemeinsamen Speicher liegen in
nicht veröffentlichten Test-Fixtures. ADR-0108 begrenzt die nutzenden Testkanten auf die IAM-Anwendungsmodule und
hält deren Fälle am Modul. Die heutigen Integrations- und E2E-Stufen verlangen jeweils ihre Testumgebungen. Für einen
solchen gemeinsamen speichergebundenen Nachweis fehlt die erlaubte Bindung und die Zuordnung zur Stufe.

Die Zusatzprobe soll die gemeinsam tatsächlich ausgeführte Logik früher prüfbar machen. Ein Beispiel ist ein
regulärer Prozess mit freigegebenen Regeln, legitimer Rollenvergabe und gebundenem gemeinsamen Speicher. Der
Nachweis soll den korrelierten tatsächlichen Vorgang von der Fachauswertung über die Teilnehmer bis zur
festgeschriebenen
Wirkung tragen. PostgreSQL und andere reale Adapterumgebungen, die E2E-Matrix, die Pflichtläufe an der Closure und die
bisherigen fachlichen und sicherheitsbezogenen Abnahmeforderungen bleiben maßgeblich.

## Entscheidung

1. Die Referenzanwendung darf im eigenen Test-Task eine eigene speichergebundene Kompositionsprobe binden, wenn
   der Prüfgegenstand die tatsächliche fachliche Zusammenarbeit der dort gebundenen Kern- und IAM-Teilnehmer ist.
   Die zusätzlich erlaubte Gradle-Kante ist ausschließlich
   `testImplementation(testFixtures(project(":blf-testing")))` in `referenzanwendung/build.gradle.kts`.
   Sie verwendet die bestehenden Test-Fixtures. Die Modulgrenzen der Produktionsquellen, die vorhandenen
   Testkanten der Module und die Publikationsgrenze der Test-Fixtures gelten weiter. Die Kompositionsprobe führt
   die tatsächliche Logik der gebundenen Teilnehmer aus und bindet für getriebene Ports ausschließlich vorhandene
   vertragsgeprüfte In-Memory-Adapter sowie Fakes der neutralen Ports. Soweit das Testkit Vertragsfälle führt,
   besteht das jeweilige Double diese Fälle. Die Probe erfasst die Wirkung in dem tatsächlich gebundenen Speicher.
2. Die speichergebundene Kompositionsprobe ist eine Ausprägung der Stufe Unit. Sie läuft im vorhandenen Test-Task
   der Referenzanwendung über `make test` ohne Docker, Netz oder laufenden externen Dienst. Die Regeln zu
   Stempeln, Abdeckung und Fehlerfolge der Unit-Stufe gelten. Die Probe mit einem echten Adapter gegen seine
   Testumgebung und die bisherige E2E-Zuordnung bleiben nach ADR-0102 Nr. 1 b) und c) bestehen. Die bereits
   vorgesehene Abnahme der Prozesswirkungen und der Schutzregeln über die realen Testumgebungen bleibt verbindlich.
   Die Speicherprobe ist ein zusätzlicher Beleg über ihre tatsächlich gebundene Komposition.
3. Die Build-Datei der Referenzanwendung erhält unter `shapes` in `.a-check.yml` eine genaue normalisierte Sollform
   nach dem bereits verwendeten a-check-Verfahren `mode: exact`. Die zusätzliche, versionierte Regelquelle
   `tools/repo/architecture-referenzanwendung.gradle.kts` enthält die genaue Sollform des Buildskripts mit
   den vorhandenen erlaubten Anweisungen und der in Nr. 1 erlaubten Testkante. Änderungen am Buildskript
   und an der Sollform gehen gemeinsam durch Review. Der bisherige Satz der Modulregeln gilt unverändert.
   `ARCH-NEG-33` erhält eine Probe mit genau der unzulässigen produktiven Gradle-Konfiguration der Zusatzkante
   in einer isolierten Fixture-Build-Datei. Der erlaubte Stand ist Gegenprobe. Die neue Regel und ihr Fixture
   tragen die bestehenden Architektur-Sensoren nach ADR-0070 und ADR-0073. Die neue Sollform ist Eingang des
   Fixture-Satzes neben der bestehenden Settings-Sollform. Die bisherige Eingangsregel des Fixture-Satzes gilt
   im Übrigen fort.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — heutige Bindungen beibehalten | Bestehende Regeln der Modul- und Teststufen gelten ohne Änderungen. | Ein tatsächlicher gemeinsamer Speicherbeleg kann in keiner heutigen Unit-Bindung laufen. Die vollständige reale E2E-Umgebung steht für ihre vorgesehene Abnahme an der Closure bereit. |
| B — neues Testmodul für vollständige Komposition | Eigener Testträger mit klarer Aufgabe. | Zusätzliche Gradle-Projektstruktur, eigene Kanten und eigene Bindung zu allen realen Teilnehmern. Die Referenzanwendung hat die Teilnehmer bereits. |
| **C — begrenzte Test-Fixtures-Kante der Referenzanwendung (gewählt)** | Vorhandener Test-Task, vorhandene Double-Verträge, vorhandene Teilnehmer und Formprüfung. | Änderung der Teststufenzuordnung. Die Form der Build-Datei der Referenzanwendung wird genauer gehalten und braucht bei Änderungen eine gemeinsam geprüfte Sollform. |

Die Formprüfung der gewählten Variante verwendet den bestehenden Prüfer. Die vollständige Sollform bleibt bei dem
Buildskript mit mehreren Quellsätzen und Konfigurationen nachvollziehbar. Ihre Änderungen sind im Review sichtbar.

## Konsequenzen

- Die beteiligten realen Kern- und IAM-Komponenten können in einer gemeinsamen speichergebundenen Referenzprobe
  denselben tatsächlichen Vorgang und seine festgeschriebene Wirkung belegen.
- Auswahl und Bindung der Ports, Vollständigkeit des Belegs, Vertragstreue der Doubles sowie die tatsächlich
  beobachtete Wirkung prüft das Review am jeweiligen Fall. Die fachliche Aussage ist auf diese Bindung begrenzt.
  Die Vertragstests der realen Adapter und deren systemgebundene Eigenschaften bleiben eigene Nachweise.
- Die zusätzliche Testkante liegt in der nicht veröffentlichten Referenzanwendung. Öffentliche Typen und Ports,
  produktive Abhängigkeitsmatrizen und Veröffentlichungsvarianten bleiben unverändert. Der Klassenpfad des
  Referenz-Test-Tasks wächst um die bestehenden Test-Fixtures. Sein Stempel hält den damit gebundenen Eingang.
- Jede Änderung am Referenz-Buildskript erfordert den Abgleich mit der Sollform. Beim Zusammenführen paralleler
  Änderungen am Buildskript prüft der Lauf die gemeinsame erlaubte Endform.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check, `shapes` mit genauer Sollform | Die Referenz-Build-Datei hat die überprüfte Form einschließlich der allein testweisen Zusatzkante. Die Modulregeln des bisherigen Bestands gelten. | `make architecture-check` |
| Architektur-Fixture-Satz | Der unzulässige produktive Konfigurationsname in der zusätzlichen Test-Fixtures-Kante ergibt den erwarteten Befund. Der versionierte zulässige Aufbau besteht die Formprüfung. | `make architecture-fixtures`, `make architecture-check` |
| Speichergebundene Referenzprobe | Die tatsächlich gebundenen Fachkomponenten führen einen regulären fachlichen Vorgang vollständig aus. Die Probe prüft seine tatsächlichen Auswertungsbelege und festgeschriebenen fachlichen Wirkungen im gemeinsamen Speicher, ohne externe Testumgebung. | `make test` |
| Review der Testbindung | Die Probe führt die reale Fachlogik aus; getriebene Ports sind die vertragsgeprüften Speicheradapter und neutralen Fakes. Die Aussagen über reale Adapter und der bisherige E2E-Abnahmevertrag gelten weiter. | Review, kein Gate |

## Re-Evaluierungs-Trigger

Eine Referenzprobe soll einen weiteren externen Dienst oder ein weiteres Test-Fixtures-Projekt binden oder die
vollständige Formprüfung des Referenz-Buildskripts kann mit dem gepinnten a-check nicht mehr ausgeführt werden.

## Geschichte

| Datum | Ereignis | Verweis |
| 2026-12-21 | Proposed | slice-545 |
| 2026-12-21 | Accepted. Der Operator nimmt die Entscheidung und die Spezifikation in Fassung R2 an. | [Design-Review](../../reviews/2026-12-21-slice-545-adr-0140-review.md) und [Nachschau](../../reviews/2026-12-21-slice-545-adr-0140-nachschau.md) |
