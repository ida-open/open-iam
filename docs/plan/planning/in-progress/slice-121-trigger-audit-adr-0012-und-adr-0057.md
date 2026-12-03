# Slice slice-121: Trigger-Audit von ADR-0012 und ADR-0057

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[LH-QA-16](../../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität),
[LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md).

**Berührte Spec-Stellen:** — (nur gelesen)

**Verantwortlich:** w3 (Zweig slice-121)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Re-Evaluierungs-Trigger von [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) und
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) (beide `Accepted`) sind am heutigen Bestand gelesen; je
ADR steht fest: bestätigt, oder eingetreten mit Folge-ADR. Kein Trigger-Audit einer Welle-Closure hat sie geprüft;
der Nachtrag in `done/wave-010-durchstich-results.md` überlässt es dem „nächsten Audit“, ohne dass ein Artefakt ihn
trägt.

Befunde: Nachverifikation `slice-038` I-4. Rolle: Architect.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Wortlauts einer `Accepted`-ADR — die Hard Rule (`AGENTS.md` §3.5); ein eingetretener Trigger
  führt zur Folge-ADR mit `Supersedes`, der Slice schreibt sie nur, wenn der Trigger eintrat.
- Trigger, die Netz, Release oder Betrieb brauchen (etwa der Anteil unveränderter Artefakte zweier Releases von
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md)) — sie sind ohne Release nicht messbar; der
  Ausgang nennt sie „nicht prüfbar, Bedingung: erstes Release“.
- Der Bau von `blf-micronaut` — `wave-007-kompositionen`.

## 2. Definition of Done

- [ ] Je Trigger beider ADRs eine Zeile in der Closure-Notiz: Messgröße, gelesener Bestand, Ergebnis (bestätigt ·
      eingetreten · nicht prüfbar mit Bedingung).
- [ ] Ist ein Trigger eingetreten, liegt die Folge-ADR vor; sonst nennt die Closure-Notiz „bestätigt, soweit prüfbar“;
      nicht prüfbare Trigger tragen ihre Bedingung und einen Träger.
- [x] Der Satz zu `slice-038` I-4 in `done/wave-010-durchstich-results.md` nennt `slice-121` statt „nächster Audit“.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/planning/done/wave-010-durchstich-results.md` | update | Satz zu `slice-038` I-4 nennt den Träger |
| `docs/plan/adr/NNNN-….md` | neu, nur bei eingetretenem Trigger | Folge-ADR mit `Supersedes`, Index nachziehen |
| `docs/reviews/<datum>-slice-121-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

### Audit am Bestand vom 2026-12-03

Gelesen auf `20c0f9e6`; nur Gelesenes steht hier. Start-Bedingung (§4) hält: Keine ADR unter `docs/plan/adr/` nennt
im Kopf ein `Supersedes` auf [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) oder
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md). Das Ergebnis je Trigger ist eines von: nicht
eingetreten · eingetreten · nicht prüfbar mit Bedingung.

**[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md)**, vier Trigger:

| Nr. | Trigger (Messgröße) | Gelesener Bestand | Ergebnis |
|---|---|---|---|
| 1 | Anteil unveränderter, neu veröffentlichter Artefakte über der Hälfte in zwei aufeinanderfolgenden Releases | `git tag` und `git ls-remote --tags origin` liefern nichts; kein Release-Manifest, kein Gate dafür im `Makefile` | nicht prüfbar; Bedingung: Releases. Der Anteil braucht je Release einen Vorgänger, zwei Werte also drei Releases |
| 2 | `breakingChanges` von `make api-compatibility-check` für ein Artefakt in zwei aufeinanderfolgenden Releases | `make -n api-compatibility-check`: „No rule to make target“; kein Release | nicht prüfbar; Bedingung: das Gate (`wave-008-release`) und zwei aufeinanderfolgende Releases |
| 3 | Consumer-Konflikt im `make consumer-smoke`, nur durch Pinnen einer Drittanbieter-Version im BOM lösbar | `make -n consumer-smoke`: „No rule to make target“; `blf/bom/blf-bom/build.gradle.kts` trägt allein das Plugin `openiam.bom`, `openiam.bom.gradle.kts` nutzt `java-platform` ohne Constraints | nicht prüfbar; Bedingung: `consumer-smoke`, Träger: Zeile `wave-008-release`. Heute pinnt das BOM nichts Fremdes |
| 4 | `SPEC-200` oder `SPEC-199` trägt ein Artefakt nicht im gemeinsamen Release-Train | `gradle/jvm-targets.properties:5-7`: `supported=21,25`, `default=21`, eine Ausnahme `blf-micronaut=25`; `openiam.library.gradle.kts` bricht den Build, wenn ein Ziel nicht in `supported` steht; `spec/specification.md` führt die Ausnahme in `SPEC-199` namentlich | nicht eingetreten: Auch die Ausnahme steht im Train, ihre Zeile trägt die Supportmatrix |

Ausgang: bestätigt, soweit prüfbar (Nr. 4); Nr. 1 bis 3 sind ohne Release und ohne ihr Gate nicht messbar (§1, zweiter
Punkt) und bleiben mit ihrer Bedingung offen. Eine Folge-ADR entsteht nicht.

**[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md)**, vier Trigger:

| Nr. | Trigger (Messgröße) | Gelesener Bestand | Ergebnis |
|---|---|---|---|
| 1 | Die ältere der beiden JDK-LTS-Versionen erreicht die Version der Ausnahme | `gradle/jvm-targets.properties:5-6`: `supported=21,25`, `default=21`; `tools/repo/tool-pins.txt` führt `jdk21` und `jdk25` | nicht eingetreten: Die ältere Version ist 21, die Ausnahme verlangt 25 |
| 2 | Ein Artefakt außerhalb der Integrationen braucht eine höhere Version | `gradle/jvm-targets.properties:7`: genau eine Ausnahme, `blf-micronaut`; `grep -rn blf-micronaut --include=*.kts` findet nur `settings.gradle.kts:49` und `tools/repo/architecture-settings.gradle.kts:49`, kein Artefakt hängt von ihm ab | nicht eingetreten: Kein Artefakt außer `blf-micronaut` trägt ein Ziel über `default` |
| 3 | `blf-micronaut` verlangt eine Kotlin-Version über der vorherigen Minor-Version; Prüfung vor der ersten Übersetzung gegen Micronaut | `gradle/libs.versions.toml:4`: `kotlin = "2.4.21"`, vorherige Minor ist 2.3; `belege/0057/p2-micronaut-und-laufzeiten/ausgabe.txt:39-42`: Micronaut 5.2.26 übersetzt und startet mit Kotlin 2.3.21 auf JDK 25; `blf/adapters/driving/blf-micronaut/build.gradle.kts` trägt allein `api(project(":blf-api"))`, übersetzt also noch nicht gegen Micronaut | nicht eingetreten für Micronaut 5.2.26; Prüfung vor der ersten Übersetzung von `blf-micronaut` steht aus, Träger: Zeile `wave-007-kompositionen` der Roadmap. Grenze: P2 baut eine Minimalanwendung, nicht die Integration; eine andere Version prüft die Folgepflicht der ADR |
| 4 | Ein Verbraucher-Nachweis mit dem älteren JDK zeigt, dass ein Build-Werkzeug `blf-micronaut` ohne Fehler auflöst und der Hinweis nicht genügt (ein gemeldeter Fall) | `ausgabe.txt:49-53`: Gradle 9.9.3 auf JDK 21 bricht das Auflösen der Micronaut-Module ab („only compatible with JVM runtime version 25 or newer“); Maven ist nicht belegt (`belege/0057/README.md`, „Was P2 nicht belegt“); kein Release, kein Verbraucher | nicht prüfbar für den Fall: Es liegt keiner vor. Gradle-Hälfte nicht eingetreten (P2); Bedingung für Maven und gemeldete Fälle: erstes Release mit `blf-micronaut` |

Ausgang: Nr. 1 und 2 bestätigt, Nr. 3 für 5.2.26 nicht eingetreten mit ausstehender Prüfung; Nr. 4 bleibt bis zum
ersten Release mit `blf-micronaut` offen, seine Maven-Hälfte braucht dann eine Probe. Eine Folge-ADR entsteht nicht.

**Träger der offenen Messungen:** Halbsätze in den Roadmap-Zeilen `wave-007-kompositionen`
([ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 3: Prüfung vor der ersten Übersetzung) und
`wave-008-release` (`consumer-smoke`; jede Release-Closure liest
[ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 1 und 2 und
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 4 am Release). Ein eigener Slice entsteht nicht: Die
Messungen hängen an Gates und Releases, und eine Messung davor gäbe nichts her.

## 4. Trigger

**Start** (`next` → `in-progress`): Beide ADRs stehen auf `Accepted` und keine Folge-ADR zu ihnen liegt vor
(beobachtbar: keine ADR unter `docs/plan/adr/` trägt im Kopf ein `Supersedes` auf eine der beiden).

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Ein Trigger verlangt eine Messung, die kein vorhandenes Gate liefert — der
  Punkt wird ein Slice für die Messung.
- `in-progress` → `next` (zu groß): Beide Audits ergeben je eine Folge-ADR — eine ADR je Slice.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Ein Trigger ist eingetreten, und die Folge-ADR ändert eine Zusage — **Ausgang:** bei Closure; der Fall geht an
  den Operator, die Folge-ADR bleibt `Proposed`.
- Ein Trigger ist nur mit einem Release prüfbar — **Ausgang:** weiter offen; die Closure-Notiz nennt die Bedingung,
  die Closure von `wave-008-release` liest ihn.
  Grenze: Die Messung von
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Trigger 1 hat kein Gate;
  sie ist ein Vergleich der Quellverzeichnisse von Hand.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
