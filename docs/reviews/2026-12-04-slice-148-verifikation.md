# Review-Report: slice-148 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen.

**Gegenstand:** slice-148 (Testkit-Modul `open-iam-testing`), Stand `d29fbbab`; Bauer `05920f79`.

**Skill:** keiner (Verifier-Rolle) · Verifier-Subagent (`.claude/agents/verifier`), frischer Kontext
**Modell:** nicht im Bericht genannt · **Datum:** 2026-12-04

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


**Zählung: HIGH 0, MEDIUM 2, LOW 3, INFO 3.**

**Verifikation:** Maschine w1, nicht die Maschine des Bauers (Bauer und Review: Subagenten von w3). Verifier-Subagent
(`.claude/agents/verifier`), frischer Kontext.

**Stand:** `d29fbbab` (Spitze von origin/main nach `git pull`; Vorfahr von main). Am Ende der Verifikation stand das
lokale `main` auf `0615a937`, einem Nachfolger von `d29fbbab`. Seit `d29fbbab` ändert sich nur Nicht-Markdown außerhalb
von `docs/`, `spec/`, `stempel/`, `.claude/` und `.harness/`: `iam/ports/open-iam-api/**` (Slice-143-Signaturen). Das
berührt keine Datei von slice-148, und die Spezifikation änderte `5303ae80` (siehe F-V3).

**Bauer:** `05920f79`. Review: `2026-12-04-slice-148-review` (0 HIGH, 3 MEDIUM, 2 LOW, 4 INFO).

**Spec-Entscheide:** [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (Proposed), `7a51af6f`,
`37ea12ec`.

**Beleg des Bauers:** `make gates` grün auf `d29fbbab`. Ich habe `make gates` nicht gefahren, weil es den gemeinsamen
Nachweis überschriebe. Der Beleg ist unbestätigt, die Einzel-Sensoren unten sind bestätigt.

**Umgebung:** Wegwerf-Worktrees `open-iam-ver148` und `open-iam-ver148b`, mit `.harness/state/bin` und dem Symlink
`tools`. Beide sind entfernt, der Hauptbaum blieb unberührt. Kein Commit, kein Push, keine Durchstiche.

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan `slice-148`, §1 bis §3 und §6.
- Bezug: [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene);
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Spec-Stellen: SPEC-107, -110, -279, -299, -076 h), -082, -081, -307.
- Träger-Slices `slice-147` und `slice-152`, beide in `open/`.
- Der Review-Bericht liegt vor.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-V1 | MEDIUM | Der Plan hält das Gebaute nicht fest. DoD Zeile 2 sagt „Zeile in der Prüfmatrix von `SPEC-279` Nr. 4“ zu, und Zeile 5 sagt „das Modulpaket in der Tabelle von `SPEC-279` Nr. 2 f) (`kein Code` bleibt, bis das Modul Code trägt)“. §3 sagt weiter „Der Slice ändert die Matrix nicht“ und „lässt die Zeile“. Dagegen steht die Spezifikation seit `37ea12ec` auf dem Gegenteil: Das Modulpaket steht in der Tabelle, `kein Code` ist nicht mehr bei `open-iam-testing`. Die Matrix führt die Zeile. Beides geschah durch den Architect, nicht durch den Slice. Die „Spec-Lücken“ und der Träger „Architect (w1), Trigger: seine Antwort“ (§3, §6) sind damit erledigt, stehen aber als offen. Die Rückverfolgbarkeits-Frage zu [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ist mit `5303ae80` auf main nachgetragen und steht im Plan weiter offen. Die DoD-Klammer „`kein Code` bleibt“ widerspricht der geltenden Spezifikation. Auch F-3 des Reviews bleibt damit offen. | Plan §3, DoD; AGENTS.md §3.7 und §4; `v7.0.0` · `regelwerk/modul-05-planning-harness.md`, DoD sagt zu, was nicht gebaut oder gegenteilig geliefert ist | `slice-148` Z. 74, 82 gegen Z. 157–173 und Z. 225; `spec/specification.md` SPEC-279 Nr. 2 f) und Nr. 4 | ja (Leseprobe Plan gegen Spec) | Befund an der DoD, nicht am Code |
| F-V2 | MEDIUM | Ein Durchstich-Beleg des Slice fehlt. Der Slice ändert Nicht-Markdown außerhalb der ausgenommenen Verzeichnisse (Modul, `.a-check.yml`, `tools/repo/*.sh`, Build-Dateien). Nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und dem Hinweis in `harness/README.md` §Sensors verlangt das Exit 0 aller drei Durchstich-Targets auf dem verifizierten Stand. Weder §3 noch §7 von slice-148 nennt einen Lauf (`grep -i durchstich` findet nichts). Ein verwertbarer Beleg liegt in `slice-162` §3: alle drei Targets Exit 0 auf `1fe164b5`. `1fe164b5` ist Vorfahr von `d29fbbab`, enthält den Code von slice-148 (`29ba20dd`) und ist von `d29fbbab` nur um `tools/repo/gradle.sh` (Kommentar-Zeilen) und `tools/repo/contract-test-probe.sh` (Probe, kein Weg der Durchstiche) entfernt. Ich habe die Durchstiche nicht gefahren, wie beauftragt. Das ist Beleg-Zitat, kein bestätigter Lauf. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); Verifier-Regel des Repos; AGENTS.md §6, Beleg mit Commit auf dem Hauptzweig | `slice-148` §3 und §7 gegen `slice-162` §3 Z. 185 | ja, zu schließen durch Zitat mit Delta oder Neulauf | Verifier-only |
| F-V3 | LOW | Die Probe belegt den Zweig „Bericht eines früheren Laufs“ nicht. `contract-test.sh` löscht den Berichtsordner am Anfang (`rm -rf "$bericht"`). Der Probe-Fall `ALT` legt vor dem Lauf nur JSON ab, kein XML. Wird die Zeile entfernt (Mutation P7), bleibt Exit 2 aus einem anderen Grund erhalten (XML fehlt), und die Probe bleibt 0 anders. Der Fall schützt das Löschen nicht, obwohl der Kopf der Probe „einen Bericht aus einem früheren Lauf“ als gedeckt führt. Ein vollständiger Altbericht beider Dateien wäre wirklich ein Fehlpass. | Kopf-Zusage von `contract-test-probe.sh`; AGENTS.md §3.7 | `tools/repo/contract-test-probe.sh` Z. 68–71, 109 | ja (Mutation P7) | Zweig ohne wirksame Probe |
| F-V4 | LOW | Die Zählattribute im XML (`tests=`, `failures=`, `errors=`) des zusammengeführten Berichts sind ungeprobt. Die Probe zählt die `testcase`-Zeilen, nicht das Attribut. Mutation P6 (`tests` immer `0`) überlebt. | `SPEC-081` (JUnit XML); Probe-Kopf „Zahl der testcase im zusammengeführten JUnit XML“ | `tools/repo/contract-test.sh` Z. 69; `contract-test-probe.sh` | ja (Mutation P6) | Zweig ohne Probe |
| F-V5 | LOW | `make architecture-check` allein erfasst nicht, wenn die Zeile unter `shapes` eines neuen Moduls entfällt (Mutation M5: Exit 0, 0 Befunde). Erst `make architecture-fixtures` (B31 rot) fängt es. Das ist als Grenze bekannt und im Plan §6 benannt. Der Befund ist, dass die Grenze im Sensor-Text (`harness/sensors/architecture-check.md`) für das neue Modul nicht eigens genannt ist. Das reicht als LOW. | `AGENTS.md` §4; Plan §6 | `.a-check.yml` Z. 386 | ja (M5) | Grenze nicht eigens genannt |
| F-V6 | INFO | `.a-check.yml` führt die Kante `iam-werkzeug` → `iam-types`, `SPEC-076` h) nennt Typmodule nicht (Review F-6 unverändert). Die Kante wirkt nicht, weil weder `open-iam-api` noch `open-iam-domain` Typmodule führen. Gedeckt durch [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) Nr. 2, Rang: Spezifikation vor ADR. | `SPEC-076` h), [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) Nr. 2 | `.a-check.yml` Z. 138 | ja | Kante weiter als Spec-Wortlaut |
| F-V7 | INFO | Die Zone der Sperrliste für `iam/testing/` lockert JDK-Technik und `System` für das Modul. Ohne den Eintrag wird der Import rot (Mutation M4 gegen Kontrolle M4-ctl), gedeckt durch [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (Proposed). Das ist unverändert gegenüber Review F-7. | AGENTS.md §3.6 | `.a-check.yml` Z. 337–338 | ja | Lockerung nur über Proposed-ADR |
| F-V8 | INFO | `--continue` bleibt unbelegt, wie benannt. Mutation M13 nicht gefahren. Der Träger ist „der nächste Slice, der `contract-test.sh` ändert“. Die Mutation M12 (zweites Modul aus `gradle.sh` entfernt) wird von Exit 2 gefangen. | Plan §3 | `tools/repo/gradle.sh` Z. 143 | nein | benannt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.a-check.yml` Schicht, Kanten, Zone, Wurzel und `shapes` (Z. 41, 75–79, 138, 337/338, 386, 435) | geprüft, ohne Befund außer F-V6 und F-V7. |
| B30/B31 gegen `SPEC-082` und `erwartet.txt` | Aufbau, Gegenprobe und Befundzeile stimmen überein, keine Abweichung. |
| `settings.gradle.kts` und Sollform | identisch (`exact`). |
| `contract-test.sh` | Zusammenführung, Summenregel und Exit-Codes stimmen mit `SPEC-081` und `SPEC-299` Nr. 2 überein. Ein Modul ohne Fall ist kein Fehler, solange die Summe Fälle trägt. |
| Keine Überzusage von slice-148 gegenüber `slice-147` | Der Plan sagt die Vollständigkeit der Portliste nicht zu. |
| `harness/README.md` | Zeilen von `make contract-test` und `make contract-test-probe` ohne Zahl aus dem Bestand. |
| Hard Rules `AGENTS.md` §3.1 (keine neue Fremdabhängigkeit, kein neuer Pin), §3.2, §3.3, §3.7 und §3.8 | ohne Befund. |
| Spezifikation | kein ADR-, Slice- oder Wellen-Verweis in den berührten Spec-Stellen. |

## Gelaufene Sensoren (eigene Läufe)

Alle liefen auf `d29fbbab` im Wegwerf-Worktree.

| Target | Ergebnis |
|---|---|
| `make architecture-check` | Exit 0, `gesamt: 0 Befund(e)` |
| `make architecture-fixtures` | Exit 0, Stempel übernommen, 31 Beispiele |
| `make contract-test-probe` | 18 Fälle, 0 anders als erwartet |
| `make contract-test` | Exit 0, `Status PASS, 223 Faelle PASS, 0 FAIL; blf-testing: 223 Faelle; open-iam-testing: 0 Faelle` |
| `make solid-check` | 0 Befunde |
| `make docs-check-host` | 0 Befunde, 1472 Dateien |
| `make stempel-check` | grün |
| `make test` | grün, Stempel übernommen bzw. gelaufen |

Der Bericht von `make contract-test` trägt `modul` je Befund (`"modul":"memory"`, die `adapterId`, SPEC-081). Im JUnit
XML stehen `tests="223"` und `failures="0"`. Die Berichte der Module liegen unter `blf-testing/` und
`open-iam-testing/`. Der Bericht von `open-iam-testing` hat Status `ERROR` ohne Befund, die Summe ist `PASS`.

## Bestätigte DoD-Zeilen und Review-Ausgang

1. **Modul angelegt: bestätigt.**
   - `iam/testing/open-iam-testing/build.gradle.kts` nutzt das Plugin `openiam.library` und hat genau fünf Kanten:
     `open-iam-api`, `open-iam-domain`, `blf-api`, `blf-model`, `blf-testing`.
   - `settings.gradle.kts` und `tools/repo/architecture-settings.gradle.kts` führen `iam/testing` und `open-iam-testing`
     an Zeile 110/111, identisch.
   - `.a-check.yml` führt die Schicht `iam-werkzeug` mit Rolle `app` (Z. 41) und Kanten nach innen (Z. 75–79, 138), die
     Zone der Sperrliste (Z. 337/338), die Wurzel unter `resolution` (Z. 435) und die Zeile unter `shapes` (Z. 386,
     Allowlist der fünf Kanten).
   - Das Modulpaket `io.github.pt9912.openiam.iam.testing` stimmt mit `SPEC-279` Nr. 2 f) überein.
2. **Beispiele B30/B31: bestätigt.**
   - B30 ist `ARCH-NEG-27`, B31 ist `ARCH-NEG-28`. Jedes hat Aufbau und Gegenprobe in derselben Build-Datei, die
     Befundzeile steht in `erwartet.txt` (Zeile 35/36).
   - `beispiele_soll=31`, und `SPEC-082` stimmt mit den Dateien überein.
   - Die Prüfmatrix `HEX-01` in `SPEC-279` Nr. 4 trägt `ARCH-NEG-27` und `ARCH-NEG-28`. Das kam mit `37ea12ec`, nicht
     mit dem Slice-Diff.
3. **`make contract-test` über beide Module in einem Lauf: bestätigt.**
   - `gradle.sh contract` fährt `--continue :blf-testing:test :open-iam-testing:test`.
   - `contract-test.sh` führt die Berichte zu einer JSON- und einer XML-Datei zusammen. `status` folgt der Summe (ERROR
     vor FAIL vor PASS, ohne Befund ERROR), wie `SPEC-081` es fasst.
   - Exit 2 gilt bei fehlendem Bericht eines Moduls (JSON oder XML) und bei unbekanntem Statuskopf, Exit 1 bei FAIL oder
     rotem Gradle, Exit 0 bei PASS.
   - Der Slice sagt keine Vollständigkeit der Portliste zu. Er verweist ausdrücklich auf `slice-147`, und `slice-147`
     führt sie (Plan Z. 38, 68). `OWN-ADAPTER-06` liegt ebenfalls dort bzw. bei `slice-152`. Eine Überzusage gibt es
     nicht.
   - `contract-test-probe` deckt den Zweig „ein Modul rot“ ab, je Modul und mit Gradle grün bzw. rot.
4. **Review durchgeführt: bestätigt.** Der Report liegt vor und folgt dem Skill.
5. **Doku-Update: bestätigt, mit F-V1 und F-V2 zu den DoD-Klammern.**
   - `docs/developer/bauen-und-testen.md` führt das Modul (Z. 117), und die Zeile `make contract-test` (Z. 33) sagt
     jetzt „Gate-Test … sein Bericht gilt auch ohne Fall“. Review-Befund F-4 ist damit behoben.
   - `harness/README.md` Z. 74 und 88 nennen keine ungehaltene Zahl (AGENTS.md §4). Die Probe-Zeile nennt keine
     Fallzahl.
6. **Nicht prüfbar vor Closure.** Closure-Notiz, Beobachtungs-Register und Risiko-Ausgänge (§7) stehen auf „offen bis
   zur Closure“. Das ist für `in-progress` vor Closure regelkonform.

**Hard Rules:**
- `ContractGateTest.kt` hat keine Zeile über 120 Zeichen.
- `src/main` des neuen Moduls ist leer.
- Es gibt keine Suppression (`@Suppress`, `noqa`, `nolint`) im Diff.
- Die Kommentare in `contract-test.sh`, `contract-test-probe.sh` und `gradle.sh` nennen Zustand und Grenze im Indikativ
  (§3.7).
- Stempel wurden nicht von Hand geschrieben (§3.8). Die hand-gelegte Fremddatei `stempel/test-open-iam-testing-jdk99`
  weist `make stempel-check` ab.

**[ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md), Fitness Function:**
- Die Zeilen Allowlist, Schichten und Kanten, Sollform und Beispiele sind gebaut und belegt (Mutationen unten).
- Die Zeilen „Port ohne Fall: Exit 2“ und `OWN-ADAPTER-06` sind laut Plan Zeile für Zeile an `slice-147` und `slice-152`
  gegeben.
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) ist noch `Proposed`. Das Risiko
  `BEO-ALL/abweichung-gedeckt-von-proposed-adr` steht in §6.

**Träger mit Kennung (`git grep`):**
- `slice-152` trägt `TGT-CT`, `REF-CT`, `SRC-CT-01..05` und `ISO-08`/`ISO-09`.
- `slice-147` trägt die Vollständigkeit „Port ohne Fall“ (Exit 2) und `OWN-ADAPTER-01/-02/-04/-05`.
- Die Kennungen stehen im Plan von `slice-148` und in den Closure-Notizen von `slice-141` und `slice-142`.

**Review-Befunde:**

| Review-Befund | Stand |
|---|---|
| F-1 (MEDIUM, DoD sagt Ungebautes zu) | Spezifisch behoben: Zeile `HEX-01` und Modulpaket stehen seit `37ea12ec` in der Spezifikation. Die DoD-Klammer und §3 sind noch alt, siehe F-V1. |
| F-2 (Beleg `--continue`) | behoben: der Kommentar nennt den Schalter unbelegt (`gradle.sh`, Probe). Mutation M13 nicht gefahren, der Plan führt ihn ausdrücklich als unbelegt. |
| F-3 (Träger der Lücken) | Träger nachgetragen, aber „Architect (w1), Trigger: seine Antwort“ ist eine Rolle und ein Ereignis, kein Artefakt, und die Antwort ist gegeben (F-V1). |
| F-4 (Doku nennt Fälle) | behoben. |
| F-5 (XML-Zweig ohne Probe) | behoben: Fälle „XML von open-iam-testing fehlt“ und „JSON von blf-testing fehlt“. Mutation P2 schlägt an. |
| F-6, F-7 (INFO) | unverändert INFO, siehe F-V4 und F-V5. |
| F-8 (Rückverfolgbarkeit [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)) | Von `5303ae80` auf main nachgetragen, nach `d29fbbab`. Der Plan führt die Frage noch offen, siehe F-V1. |
| F-9 (Risiko-Ausgang) | offen bis Closure, regelkonform. |

## Mutationen

Alle in Wegwerfkopien. Jede Mutation wurde vor der nächsten zurückgesetzt.

| # | Mutation | Sensor | Ergebnis |
|---|---|---|---|
| M1 | `blf-testing`: Kante auf `open-iam-api` in der Build-Datei | architecture-check | Exit 2, `shape-unlisted` — gefangen |
| M2 | `open-iam-testing`: Kante auf `open-iam-identity` | architecture-check | Exit 2, `shape-unlisted` — gefangen |
| M3 | Import `iam.identity` in `open-iam-testing` (`src/main`) | architecture-check | `wrong-direction` iam-werkzeug → iam-app — gefangen |
| M3b | Import `iam.api` in `blf-testing` (`src/main`) | architecture-check | `wrong-direction` werkzeug → iam-port — gefangen |
| M4 | Zone ohne `iam/testing/`, mit `java.nio`-Import | architecture-check | 1 Befund — gefangen (Kontrolle M4-ctl mit Zone: Exit 0) |
| M5 | Zeile unter `shapes` für `open-iam-testing` entfernt | architecture-check | Exit 0 — überlebt; erst `architecture-fixtures` meldet B31 rot (F-V5) |
| M5f | wie M5 | architecture-fixtures | Befundmenge weicht ab, B31 fehlt — gefangen |
| M6 | Kante `iam-werkzeug` → `iam-port` entfernt, Import `iam.api` | architecture-check | `wrong-direction` — gefangen (Kontrolle M6-ctl: Exit 0) |
| M7 | Allowlist von `open-iam-testing` erlaubt `open-iam-identity` | architecture-fixtures | Befundmenge weicht ab, B31 fehlt — gefangen |
| M7b | Allowlist von `blf-testing` erlaubt `open-iam-api` | architecture-fixtures | Befundmenge weicht ab, B30 fehlt — gefangen |
| M8 | `B30` aus `erwartet.txt` entfernt | architecture-fixtures | Befundmenge und Kennungen weichen ab — gefangen |
| M9 | B30 ohne Kante (Gegenprobe entfernt) | architecture-fixtures | B30-Befund fehlt — gefangen |
| M10 | `beispiele_soll=30` | architecture-fixtures | „erwartet.txt führt nicht genau B01 bis B30“ — gefangen |
| P1 | leere Summe `ERROR` → `PASS` | contract-test-probe | 2 anders — gefangen |
| P2 | XML-Prüfung eines Moduls entfernt | contract-test-probe | 1 anders — gefangen |
| P3 | FAIL-Zweig mit Exit 0 statt 1 | contract-test-probe | mehrere anders — gefangen |
| P4 | nur `blf-testing` in der Modulliste | contract-test-probe | mehrere anders — gefangen |
| P5 | ERROR-Zweig der Summe entfernt (FAIL vor ERROR) | contract-test-probe | 1 anders — gefangen |
| P6 | `tests=` im XML immer `0` | contract-test-probe | 0 anders — **überlebt** (F-V4) |
| P7 | `rm -rf "$bericht"` entfernt | contract-test-probe | 0 anders — **überlebt** (F-V3) |
| P8 | Exit 2 des ERROR-Zweigs → 1 | contract-test-probe | 2 anders — gefangen |
| P9 | Gradle-Exit bei PASS ignoriert | contract-test-probe | 1 anders — gefangen |
| P10 | Statuskopf nicht geprüft | contract-test-probe | 2 anders — gefangen |
| M12 | `:open-iam-testing:test` aus `gradle.sh contract` entfernt | `contract-test.sh` mit echtem Gradle | Exit 2, „kein Bericht des Moduls open-iam-testing“ — gefangen |
| S1 | fremder Stempel `test-open-iam-testing-jdk99` | stempel-check | rot — gefangen |
| S2 | Kommentarzeile in `ContractGateTest.kt` (Stempel-Eingang) | make test | beide JDK-Einheiten von `open-iam-testing` „gelaufen“ statt „übernommen“ — gefangen |

27 Mutationen, 25 gefangen, 2 überlebt (P6, P7), eine mit eigenem Sensor-Hinweis (M5). M13 (`--continue` entfernen)
nicht gefahren: Der Plan führt den Schalter als unbelegt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 (F-V1, F-V2) |
| LOW | 3 (F-V3, F-V4, F-V5) |
| INFO | 3 (F-V6, F-V7, F-V8) |

**Finding-Klassen dieses Laufs:** Befund an der DoD, nicht am Code · Verifier-only · Zweig ohne wirksame Probe · Zweig
ohne Probe · Grenze nicht eigens genannt · Kante weiter als Spec-Wortlaut · Lockerung nur über Proposed-ADR · benannt

## Verdikt

**Verdikt: nicht frei von Befunden, aber ohne Befund am Code.** Der Bau hält seine Zusagen: Modul, Allowlist, Schicht,
Beispiele B30/B31 und der gemeinsame Lauf von `make contract-test` mit zusammengeführtem Bericht sind bestätigt. Die
Mutationen am Gate fallen aus der Probe und den Fixtures. Was offen bleibt, sind zwei Befunde an der DoD und am Beleg,
keiner am Code:

1. **F-V1 (Plan nachziehen):** Die DoD-Klammer „`kein Code` bleibt“, die Zeilen der „Spec-Lücken“ in §3 und die
   Träger-Formulierung in §3 und §6 beschreiben einen Stand vor `37ea12ec` und `5303ae80`. Der Planner zieht sie nach.
   Der Architect hat die Lücken geschlossen, das ist der Ausgang.
2. **F-V2 (Durchstich-Beleg):** Der Slice trägt keinen Durchstich-Beleg. Der Planner oder der Operator zitiert den Beleg
   von `slice-162` (`1fe164b5`) mit dem Delta (`tools/repo/gradle.sh` Kommentar, `contract-test-probe.sh`) oder lässt
   die drei Targets auf dem Stand der Closure neu laufen. Ich habe sie auftragsgemäß nicht gefahren.

F-V3 bis F-V5 sind Nacharbeit an Probe-Fällen (ein Fall mit vollständigem Altbericht, ein Fall mit dem Zählattribut) und
am Sensor-Text und blockieren nicht. Der Beleg des Bauers (`make gates` grün auf `d29fbbab`) ist von mir nicht
bestätigt, aber die Einzel-Sensoren aus `make gates`, die ich fuhr, sind grün.

**Übergabe an den Planner:** F-V1 und F-V2 vor der Closure schließen, F-V3 bis F-V5 als Nacharbeit oder mit Träger
führen, die Finding-Klassen („DoD sagt zu, was nicht oder gegenteilig geliefert ist“, „Beleg fehlt“, „Zweig ohne
wirksame Probe“) in die Closure-Notiz §7 übernehmen. Der Bericht liegt als diese Datei vor.
