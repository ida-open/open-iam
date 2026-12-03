# Verifikations-Report: slice-121 — 2026-12-03

**Vorbehalt:** gleiche Maschine, anderer Kontext — Bauer, Reviewer und Verifier waren w3-Subagenten, der Verifier in
frischem Kontext (Baseline-Regelwerk `modul-08-agentenrollen.md`). Der Report übernimmt keine Aussage des Bauers
ungeprüft: Die Fundstellen sind erneut geöffnet, die Make-Targets mit `make -n` gefragt, `make docs-check-host` ist
gefahren. Kein `make gates`, kein Docker.

**Gegenstand:** `docs/plan/planning/in-progress/slice-121-trigger-audit-adr-0012-und-adr-0057.md` auf `origin/main`
`e3250472` (Commits `4d15a7d5`, `e01aba8d`, `e3250472`); Review:
[`2026-12-03-slice-121.md`](2026-12-03-slice-121.md) (HIGH 0 · MEDIUM 4 · LOW 2 · INFO 2). Frage: Bauen wir es richtig,
gegen DoD und Plan — kein zweites Review.

**Durchstich-Pflicht** ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a):
entfällt. Die drei Commits ändern vier Dateien, alle Markdown unter `docs/`
(`git show --name-only` je Commit).

## Findings

| # | Kat. | Pfad · Anker | Befund |
|---|---|---|---|
| V-1 | LOW | `roadmap.md` · `wave-008-release`: „jede Release-Closure liest die Trigger 1 und 2“ | Die Zeile nennt „jede Release-Closure“, der Slice-Plan §6 nur „die Closure von `wave-008-release`“; [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 1 braucht drei, Nr. 2 zwei aufeinanderfolgende Releases, die Closure der Welle sieht höchstens das erste. Ein Release nach `wave-008` hat keine Welle und damit keine Trigger-Audit-Closure, die die Zeile bindet. F-3 des Reviews ist abgeschwächt, nicht geschlossen; der Träger für Releases nach dem ersten bleibt ein Satz ohne Besitzer. Zuständig: Planner beim Zuschnitt von `wave-008-release`; §6 und Roadmap angleichen. |
| V-2 | INFO | `roadmap.md` · M5 „Consumer-Lauf“ | M5 nennt `consumer-smoke` weiterhin nicht; die Zeile von `wave-008-release` nennt es nur als Gegenstand, dessen Befund [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 3 liest, ohne es in die Liste der Gates aufzunehmen. Es ist per [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md)/0017/0057 und `SPEC-064` gebunden; die Roadmap behauptet nicht, dass es gebaut wird, und führt keine zweite, widersprechende Aussage. |
| V-3 | INFO | Slice §2 letzte Zeile „von der nächsten Welle-Closure“ | Wortgleich zu `slice-119` §2; ein Abhaken erst durch die Welle-Closure sagt nichts Ungebautes zu. Kein Befund. |
| V-4 | INFO | Slice §3 „Gelesen auf `20c0f9e6`“ | Die gelesenen Dateien sind bis `e3250472` unverändert (Stichprobe unten); die Angabe löst auf `main` auf. |

Befunde: HIGH 0 · MEDIUM 0 · LOW 1 · INFO 3.

## 1. DoD, Zeile für Zeile

Stand der Haken im Plan: allein Zeile 3 ist abgehakt. Alle anderen stehen auf `[ ]`; kein Haken ohne Beleg
(Register-Klasse `dod-vor-review-abgehakt`: nicht verletzt).

| # | DoD-Zeile | Haken | Urteil | Beleg |
|---|---|---|---|---|
| 1 | Je Trigger beider ADRs eine Zeile in der Closure-Notiz: Messgröße, gelesener Bestand, Ergebnis | offen | **noch nicht bestätigt** (Closure-Notiz §7 „offen bis zur Closure“) | Der Inhalt liegt vollständig in §3 (acht Zeilen: 4 + 4, Messgröße, Bestand, Ergebnis; Reviewer-Prüffrage 1 hat die Wörtlichkeit gegen beide ADRs gelegt). Fällig mit der Closure; die Notiz muss die acht Zeilen tragen oder auf §3 zeigen. |
| 2 | Folge-ADR bei Eintritt, sonst „bestätigt, soweit prüfbar“; nicht prüfbare Trigger mit Bedingung und Träger | offen | **Substanz bestätigt, Closure-Notiz offen** | Kein Trigger eingetreten (Nr. 4 [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md); Nr. 1, 2 [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) nicht eingetreten; Nr. 3 für 5.2.26 nicht eingetreten, Prüfung ausstehend); also keine Folge-ADR. `grep -il 'supersedes.*00(12\|57)' docs/plan/adr/*.md`: kein Treffer. Bedingung und Träger je nicht prüfbarem Trigger stehen in §3 und in der Roadmap (siehe 2). Der Wortlaut „soweit prüfbar“ steht in der DoD (F-4 behoben). |
| 3 | Satz zu `slice-038` I-4 in `done/wave-010-durchstich-results.md` nennt `slice-121` statt „nächster Audit“ | `[x]` | **bestätigt** | Zeile 372-373: „`slice-121` liest die Trigger am Stand 2026-12-03, offene Messungen: `wave-008-release`.“ „nächster Audit“ steht dort nicht mehr. Der Satz nennt den Stand, nicht eine Handlung (F-6 behoben). |
| 4 | `make gates` grün | offen | **nicht bestätigt** | Von diesem Lauf nicht gefahren (Auftrag); `make docs-check-host` grün (siehe 6). Bleibt der Closure. |
| 5 | Review durchgeführt, Report liegt vor, kein Self-Review | offen | **Report liegt vor, Haken offen** | `docs/reviews/2026-12-03-slice-121.md` (`e01aba8d`), Reviewer ein anderer Subagent als der Bauer. Der Haken ist Sache der Closure. |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen | **nicht bestätigt** | §7 „offen bis zur Closure“. |
| 7 | Beobachtungs-Register fortgeschrieben oder „keine angefallen“ | offen | **nicht bestätigt** | §7 offen. Hinweis: Die Klassen der Review-Befunde F-1 bis F-6 sind bei der Closure gegen das Register zu sichten. |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen | **teils**: bei Closure | Risiko 1 „bei Closure“ (ehrlich, nichts eingetreten); Risiko 2 „weiter offen“ mit Bedingung und Grenze ([ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 1 ohne Gate). Der Ausgang ist zu setzen, wenn die Closure-Notiz §7 füllt (Planner). |
| 9 | Drei Paarungen getragen — von der nächsten Welle-Closure | offen | **nicht bestätigt, nicht fällig** | siehe V-3. |

Prüfung gegen „Benannt statt gebaut“ / „Ausdrücklich NICHT“ (§1) und Vorgänger-Grenzen: Keine DoD-Zeile sagt zu, was §1
ausschließt. Zeile 2 trug im Review (F-4) ein ungeschütztes „bestätigt“; sie ist auf „soweit prüfbar“ gezogen, und die
Release-gebundenen Messungen ([ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 1 bis 3,
[ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) Nr. 4 Maven) stehen als „nicht prüfbar“ mit Bedingung,
nicht
als bestätigt. Register-Klasse `dod-sagt-ungebautes-zu`: nicht verletzt.

## 2. Review-Befunde F-1 bis F-7 (Einarbeitung `e3250472`)

| Befund | Urteil | Beleg |
|---|---|---|
| F-1 (Nr. 3 Zeitpunkt ohne Träger) | **behoben** | Roadmap-Zeile `wave-007-kompositionen` trägt wörtlich: „prüft vor der ersten Übersetzung von `blf-micronaut` gegen Micronaut die Kotlin-Version nach Trigger 3 von [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md); Nachweis im Slice“. Verlinkt, deckt sich mit §3 („Träger: Zeile `wave-007-kompositionen`“); der Ausgang der §3-Zeile lautet nicht mehr „bestätigt für Nr. 1 bis 3“, sondern „Nr. 3 für 5.2.26 nicht eingetreten mit ausstehender Prüfung“. |
| F-2 (`consumer-smoke` nicht in der Roadmap) | **behoben** | Zeile `wave-008-release`: „`consumer-smoke` ([ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Trigger 3 liest seinen Befund)“; `grep consumer-smoke` trifft allein diese Zeile (Zeile 40), kein Widerspruch. Vorbehalt V-2. |
| F-3 (Träger endet vor der Messung) | **teils behoben** | Halbsatz „jede Release-Closure liest die Trigger 1 und 2 von [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) und Trigger 4 (Maven) von [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) am Release; Nachweis im Slice der Release-Closure“ steht, beide ADRs verlinkt. Siehe V-1. |
| F-4 (DoD ohne Einschränkung) | **behoben** | Siehe DoD Zeile 2. |
| F-5 (Bezug) | **behoben** | Kopf nennt jetzt [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom), [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases), [LH-QA-16](../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität), [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle), [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene); die Anker lösen auf (`docs-check-host` grün). |
| F-6 (Nachtragssatz) | **behoben** | Siehe DoD Zeile 3. |
| F-7 (INFO, Trigger 1 ohne Wächter) | **eingearbeitet** | §6 trägt: „Grenze: Die Messung von [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Trigger 1 hat kein Gate; sie ist ein Vergleich der Quellverzeichnisse von Hand.“ Die Messung selbst bleibt ohne Slice; das ist als Grenze benannt. |

Zeilenlänge: Die geänderten Roadmap-Zeilen sind Tabellenzeilen (das Gate nimmt Zeilen mit einem Wort über der Grenze
aus, `SPEC-286`); die Slice-Datei trägt keine Nicht-Tabellenzeile über 120 Zeichen
(`awk 'length>120'` trifft allein die Tabellenzeilen 78-81 und 90-93). `docs-check-host` meldet 0 Befunde. Eine
zweite, widersprechende Aussage: `grep` nach `consumer-smoke`, `api-compatibility-check`, `adr/0012`, `adr/0057` in der
Roadmap findet je die Zeilen 39/40 und das Drift-Log 132 (Eintrag der Inventur, der die Träger-Lücke benennt); kein
Widerspruch.

## 3. Fundstellen erneut geöffnet (auf `e3250472`)

| Fundstelle | Gelesen | Urteil |
|---|---|---|
| `gradle/jvm-targets.properties:5-7` | `supported=21,25`, `default=21`, `blf-micronaut=25` | stimmt zu [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) Nr. 4, [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) Nr. 1, 2 |
| `gradle/libs.versions.toml:4` | `kotlin = "2.4.21"` | stimmt (vorherige Minor 2.3) |
| `belege/0057/p2-micronaut-und-laufzeiten/ausgabe.txt:39-42` | „Micronaut, JDK 25, Kotlin 2.3.21“; Probe: „Micronaut.run zurückgekehrt; läuft: true“ | stimmt |
| `…/ausgabe.txt:49-53` | JDK 21: „only compatible with JVM runtime version 25 or newer“ für `micronaut-inject`, `-runtime`, `-http-server-netty` 5.2.26 | stimmt |
| `blf/bom/blf-bom/build.gradle.kts` | allein `id("openiam.bom")` | stimmt |
| `make -n consumer-smoke`, `make -n api-compatibility-check` | je „No rule to make target“ | stimmt |
| `git tag`; `git ls-remote --tags origin` | je 0 Tags | stimmt (kein Release) |
| `grep -rn blf-micronaut --include=*.kts` | nur `settings.gradle.kts:49`, `tools/repo/architecture-settings.gradle.kts:49` | stimmt |

Acht Stellen, alle gleich dem Plan. Die Spec-Zeilen (`SPEC-199`, `SPEC-200`) liest der Review bereits; hier nicht
erneut.

## 4. Hard Rule `AGENTS.md` §3.5

`git log --oneline origin/main -- docs/plan/adr/0012-* docs/plan/adr/0057-*` liefert als jüngste Commits `bbdf50ba` und
`9727c26c`, beide vor dem Start `20c0f9e6`; `git diff 20c0f9e6 origin/main --stat -- docs/plan/adr` ist leer. Beide ADRs
sind inhaltlich unverändert. Keine Folge-ADR liegt vor, und der Plan verlangt keine.

## 5. Plan

- §3: nur Gelesenes (Kopfsatz „nur Gelesenes steht hier“); die Dateitabelle nennt, was geändert wurde, und führt die
  Roadmap nicht auf, die der Einarbeitungs-Commit ändert. Die bedingte Folge-ADR entfiel. **Abweichung Plan-vs-Diff:**
  `docs/plan/planning/in-progress/roadmap.md` steht im Diff (zwei Zeilen), nicht in der Dateitabelle §3; der Text unter
  „Träger der offenen Messungen“ nennt die Änderung, die Tabelle nicht. Das ist eine Lücke der Tabelle, kein Eingriff
  außerhalb des Plans (§1 schließt die Roadmap nicht aus). Zeile in §3 nachziehen: Planner, mit der Closure.
- Kopf (Bezug): stimmt zum Gelesenen (F-5).
- §6: Ausgang „bei Closure“ bzw. „weiter offen“ mit Grenze; ehrlich, Planner setzt bei der Closure.
- §1 „Ausdrücklich NICHT“: Der Diff wahrt sie — keine Änderung am ADR-Wortlaut, kein Messlauf mit Netz/Release, kein
  Bau von `blf-micronaut`.

## 6. Sensor

`make docs-check-host` im Arbeitsbaum `e3250472`: `d-check: 1141 Datei(en) geprüft, 0 Befund(e)`;
`linelength` 1131 Dateien, 144 Zeilen mit einem Wort über der Grenze ausgenommen. Kein `make gates`.

## Negativbefund — gesucht, nicht gefunden

- Einen Haken ohne Beleg in §2: nicht gefunden (ein Haken, belegt).
- Eine DoD-Zeile, die ausschließt-Gebautes zusagt (Messung mit Release, Folge-ADR, Bau von `blf-micronaut`): nicht
  gefunden.
- Eine Änderung an [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) oder
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) seit dem Start: nicht gefunden.
- Eine ADR mit `Supersedes` auf eine der beiden: nicht gefunden.
- Eine zweite, widersprechende Roadmap-Aussage zu `consumer-smoke`, `api-compatibility-check`,
  [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md),
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md):
  nicht gefunden.
- Ein Release, ein Tag, ein Make-Target der Release-Gates: nicht gefunden (Plan stimmt).
- Eine Fundstelle des Audits, die vom Plan abweicht: nicht gefunden (acht geöffnet).
- Eine Änderung außerhalb von `docs/` und Markdown, die die Durchstich-Pflicht auslöst: nicht gefunden.

## Urteil

Die Einarbeitung der Review-Befunde hält; kein HIGH, kein MEDIUM. Offen sind Closure-Arbeit (DoD Zeilen 1, 4 bis 9,
§7) und V-1. Kein Befund gegen die DoD-Zusagen selbst.
