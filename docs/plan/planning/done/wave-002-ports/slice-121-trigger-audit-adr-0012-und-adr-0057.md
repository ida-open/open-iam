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

- [x] Je Trigger beider ADRs eine Zeile in der Closure-Notiz: Messgröße, gelesener Bestand, Ergebnis (bestätigt ·
      eingetreten · nicht prüfbar mit Bedingung).
- [x] Ist ein Trigger eingetreten, liegt die Folge-ADR vor; sonst nennt die Closure-Notiz „bestätigt, soweit prüfbar“;
      nicht prüfbare Trigger tragen ihre Bedingung und einen Träger.
- [x] Der Satz zu `slice-038` I-4 in `done/wave-010-durchstich-results.md` nennt `slice-121` statt „nächster Audit“.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/planning/done/wave-010-durchstich-results.md` | update | Satz zu `slice-038` I-4 nennt den Träger |
| `docs/plan/adr/NNNN-….md` | neu, nur bei eingetretenem Trigger | Folge-ADR mit `Supersedes`, Index nachziehen |
| `docs/reviews/<datum>-slice-121-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |
| `docs/plan/planning/in-progress/roadmap.md` | update | Träger der offenen Messungen: Halbsätze in `wave-007-kompositionen`, `wave-008-release`; Closure: Release ohne Welle, Zeile im Drift-Log |
| `docs/plan/planning/observations/BEO-ALL/<Klasse>/evidence/slice-121.md` | neu | Closure: fünf Belege, siehe §7 |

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

- Ein Trigger ist eingetreten, und die Folge-ADR ändert eine Zusage — **Ausgang: entfallen.** Kein Trigger ist
  eingetreten, keine Folge-ADR entstand; beide ADRs stehen unverändert auf `Accepted`.
- Ein Trigger ist nur mit einem Release prüfbar — **Ausgang: weiter offen.** Träger sind die Zeilen
  `wave-007-kompositionen` ([ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 3) und `wave-008-release`
  (`consumer-smoke`; jede Release-Closure liest [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md)
  Nr. 1 und 2 und [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 4) in der
  [Roadmap](../in-progress/roadmap.md).
  Grenze: Die Messung von
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Trigger 1 hat kein Gate;
  sie ist ein Vergleich der Quellverzeichnisse von Hand.
- Ein Release nach `wave-008-release` ohne Welle hat keine Closure, die das Trigger-Audit liest — **Ausgang: weiter
  offen.** Grenze: Für dieses Release ist der Träger offen. Trigger: das erste Release nach `wave-008-release` ohne
  Welle; dann braucht das Trigger-Audit einen Slice oder eine Zeile der Roadmap.

## 7. Closure-Notiz

- **Was hat funktioniert:** Das Lesen am Bestand mit einer Fundstelle je Trigger trug: Reviewer und Verifier öffneten
  dieselben Stellen erneut und fanden keine, die vom Plan abweicht (Review Prüffrage 2; Verifikation Nr. 3). Die
  Antwort „nicht prüfbar, Bedingung und Träger“ statt „bestätigt“ bei den Release-gebundenen Triggern hielt. Die Hard
  Rule hielt: Beide ADRs sind unverändert (Verifikation Nr. 4).
  **Ergebnis je Trigger** (Messgröße, Fundstellen und gelesener Bestand stehen in §3, Stand `20c0f9e6`):
  - [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 1, Anteil unveränderter
    Neuveröffentlichungen über der Hälfte in zwei aufeinanderfolgenden
    Releases: **nicht prüfbar**; Bedingung: drei Releases, heute weder Tag noch Manifest; Träger: Zeile
    `wave-008-release`.
  - [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 2, `breakingChanges` für ein Artefakt in
    zwei aufeinanderfolgenden Releases: **nicht
    prüfbar**; Bedingung: das Gate `api-compatibility-check` und zwei Releases; Träger: Zeile `wave-008-release`.
  - [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 3, Consumer-Konflikt nur durch Pinnen im
    BOM lösbar: **nicht prüfbar**; Bedingung:
    `consumer-smoke`; Träger: Zeile `wave-008-release`; das BOM pinnt heute nichts Fremdes.
  - [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 4, ein Artefakt nicht im Release-Train:
    **nicht eingetreten**
    (`gradle/jvm-targets.properties:5-7`; auch die Ausnahme steht in der Supportmatrix).
  - [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 1, die ältere JDK-LTS erreicht die Version der
    Ausnahme: **nicht eingetreten** (21 gegen 25).
  - [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 2, ein Artefakt außerhalb der Integrationen braucht
    eine höhere Version: **nicht
    eingetreten** (eine Ausnahmezeile, `blf-micronaut`, kein Artefakt hängt von ihm ab).
  - [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 3, `blf-micronaut` verlangt Kotlin über der
    vorherigen Minor: **nicht eingetreten für
    Micronaut 5.2.26** (P2 mit Kotlin 2.3.21); die Prüfung vor der ersten Übersetzung steht aus, Träger: Zeile
    `wave-007-kompositionen`.
  - [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 4, Verbraucher-Nachweis mit dem älteren JDK: **nicht
    prüfbar** für den Fall, es liegt keiner
    vor; die Gradle-Hälfte ist nicht eingetreten (P2), die Maven-Hälfte braucht das erste Release mit
    `blf-micronaut`; Träger: Zeile `wave-008-release`.
  **Ausgang:** bestätigt, soweit prüfbar (vier von acht:
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 4,
  [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 1 bis 3, Nr. 3
  mit ausstehender Prüfung); nicht prüfbar vier ([ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md)
  Nr. 1 bis 3, [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md) Nr. 4). Eingetreten
  ist keiner, eine Folge-ADR entsteht nicht. Belege: Review `e01aba8d`
  ([Report](../../../reviews/2026-12-03-slice-121.md)), Nacharbeit `e3250472`, Verifikation `23d5b1d5`
  ([Report](../../../reviews/2026-12-03-slice-121-verifikation.md)).
- **Was ging anders als geplant:** Der Plan nannte als Träger der offenen Messungen „die Closure von
  `wave-008-release`“, und die Roadmap trug keinen der drei (Review F-1 bis F-3): weder die Kotlin-Prüfung vor der
  ersten Übersetzung noch `consumer-smoke` noch eine Lesung je Release. Die Nacharbeit schrieb Halbsätze in die Zeilen
  `wave-007-kompositionen` und `wave-008-release`. Dazu F-4 (die DoD-Zeile verlangte „bestätigt“ ohne Einschränkung,
  obwohl §1 die Messung mit Release ausschließt), F-5 (der Bezug nannte nicht die Anforderungen der Trigger von
  [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md)), F-6 (der Nachtragssatz „trägt ihn“ nannte eine
  Handlung statt des Stands); alle vier sind
  eingearbeitet. Die Verifikation (kein HIGH, kein MEDIUM) fand V-1 (LOW): Die Zeile von `wave-008-release` sagt „jede
  Release-Closure“, aber ein Release nach dem ersten hat ohne Welle keine Closure, die das Audit liest; die Closure
  nennt das als Grenze mit Trigger (§6, Roadmap). V-2 (INFO): M5 nennt `consumer-smoke` nicht; die Roadmap behauptet
  nicht, dass es gebaut wird, die Zeile bleibt. V-3 und V-4 sind ohne Befund. Die Dateitabelle §3 führte die Roadmap
  nicht, die der Diff ändert; die Closure zieht sie nach. Review und Verifikation lasen den Stand vor der Closure; die
  Zeilen der Roadmap und §3, §6 und §7 dieses Plans entstanden mit ihr und haben keinen dritten Leser.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Ein Trigger einer ADR, den ein Audit
  „nicht prüfbar“ nennt, trägt als Träger eine Zeile der Roadmap, die seine Messung nennt, bevor das Audit schließt;
  „die Closure der Welle liest ihn“ ist keiner, solange die Zeile ihn nicht nennt. Die Regel steht schon
  (`implement-slice.md` Schritt 18, Folgepflicht einer ADR, „seit slice-047“); sie trug nicht, weil der Plan den Träger
  als Welle nannte, nicht als Zeile, und dieser Lauf zählt einen weiteren Beleg
  (`BEO-ALL/folgepflicht-einer-adr-ohne-traeger`). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
  **Benannte Lücke des Prozesses:** Das Trigger-Audit läuft in der Closure einer Welle (Modul 6); ein Release ohne Welle
  hat keine. Sie steht als Grenze mit Trigger in §6 und in der Zeile `wave-008-release`; ein Träger entsteht erst mit
  dem ersten solchen Release.
  **Nicht gezählt:** Der Reviewer ordnete F-2 `trigger-nicht-beobachtbar` zu. Die Klasse meint eine Bedingung, die nie
  eintreten kann; die Trigger der ADRs sind beobachtbar (Review Prüffrage 3), es fehlte ihr Träger. F-2 zählt deshalb
  zu `folgepflicht-einer-adr-ohne-traeger`. Nach dem Label des Reviewers stünde `trigger-nicht-beobachtbar` bei drei;
  die Zuordnung ist hier entschieden und gehört dem Architect, falls er anders liest.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-121.md`, kein Zähler gesetzt:
  - `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (F-1 bis F-3, V-1)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-5)
  - `BEO-ALL/beleg-nennt-handlung-statt-stand` (F-6)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (Verifikation Nr. 5, die Roadmap fehlte in §3)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (F-4, vor der Verifikation behoben)
  Lese-Schritt: Die vier Klassen mit mindestens drei Belegen stehen schon auf `verkörpert`; keine Klasse erreicht mit
  diesem Slice neu die Schwelle (`beleg-nennt-handlung-statt-stand` hat zwei, `trigger-nicht-beobachtbar` zwei).
  F-7 und F-8 (INFO) haben keine eigene Klasse; es wird keine angelegt.
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice: keiner
  genannt, die Träger sind Zeilen der [Roadmap](../in-progress/roadmap.md), leer erfüllt; (c) Register: die fünf
  Verzeichnisse oben, jedes mit `evidence/slice-121.md`.
- **Folge-Slices:** keiner. **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig, interne
  Dokumentation ohne End-Nutzer-Wert.
- **Risiken aus §6:**
  1. Folge-ADR ändert eine Zusage: **entfallen**, kein Trigger eingetreten.
  2. Trigger nur mit Release prüfbar: **weiter offen**, Träger die Zeilen `wave-007-kompositionen` und
     `wave-008-release`; Grenze: Trigger 1 von [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md) hat
     kein Gate.
  3. Release ohne Welle: **weiter offen**; Trigger: das erste Release nach `wave-008-release` ohne Welle.
- **Belege und Vorbehalte:** `make gates` lief im Closure-Arbeitsbaum auf dem Stand dieses Inhalts: grün. Durchstiche
  entfallen (reiner Doku-Diff, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
  Review und Verifikation: gleiche Maschine, anderer Kontext (Bauer, Reviewer und Verifier waren w3-Subagenten, Modul
  8); die Nacharbeit nach dem Review hat die Verifikation gelesen. Kein Reviewer dieser Notiz.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
