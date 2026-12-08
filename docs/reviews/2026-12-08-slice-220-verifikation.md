# Verifikation von slice-220 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `057a012e74ab54081b6fc14cd4d35f1aa234dcdf` auf der Basis von `597b1246`.
Die Nacharbeiten `46cc1972` und `20f9ae9a` sind Vorfahren des Prüfstands.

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

## Eingangs-Kontext

- `slice-220` §§1–7, der Fixture-Entscheid aus `slice-183` und die Übergaben aus `slice-204` und `slice-205`.
- `SPEC-363` Nr. 2, 3 und 8, `SPEC-364` Nr. 1–7, `SPEC-366` Nr. 2, 3 und 11 sowie `SPEC-299`.
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und
  [AGENTS.md](../../AGENTS.md) §6.
- [Erstreview](2026-12-08-slice-220-code-review.md) und
  [Nachschau](2026-12-08-slice-220-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | `GATES_EXIT=0` und Gate-Marker auf exakt `057a012e`. Doku, Architektur und SOLID melden null Befunde. Die Stempel-Selbstprobe meldet 254 Fälle ohne Abweichung. Protokoll `open-iam-wave-002-int-220-057a012e-gates.log`. |
| Vertragsberichte | 549 PASS im Gesamtbericht, 397 BLF und 152 IAM. In den sieben Fällen `INV-SC-01` bis `INV-SC-07` meldet das Testdouble `memory` durchgängig PASS und je einen Teil-Vermerk. |
| JDK 21 und 25 | Je 1.603 IAM-Testkit-Tests ohne Fehler, Fehlschläge und Auslassungen. In beiden JUnit-Berichten stehen alle 41 benannten Inventargegenproben. Der Matrix-Test fordert `FAIL` genau für die im Katalog benannten Fälle und `PASS` für die übrigen. Die drei gemeinsamen Paging-Gegenproben vergleichen zusätzlich die gekoppelten Szenarien `INV-SC-02/-07`. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` haben auf `7d880266` je Exit 0. Die XML-Summen sind 73, 13 und 1 ohne Fehler, Fehlschläge und Auslassungen. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). |
| Verifier-Diff | `git diff --check 597b1246 057a012e` und der Vorfahrenvergleich `7d880266` → `057a012e` waren erfolgreich. |

Der belegte Durchstichstand `7d880266` ist Vorfahr von `057a012e`. Der Pfaddelta umfasst:

- In `iam/testing/open-iam-testing/src/main` die vier Quellen `InventoryAssignmentScenarios.kt`,
  `InventoryContract.kt`, `InventoryExemptionScenarios.kt` und `InventoryFixture.kt`.
- In `iam/testing/open-iam-testing/src/test` die vier Testquellen `InventoryCatalog.kt`,
  `MemoryInventoryAssignments.kt`, `MemoryInventoryExemptions.kt` und `MemoryInventoryWorld.kt`.
- `stempel/test-open-iam-testing-jdk21`, `stempel/test-open-iam-testing-jdk21.bericht.json` und
  `stempel/test-open-iam-testing-jdk25`.
- `docs/developer/bauen-und-testen.md`, `harness/README.md`, der Slice-220-Plan und
  `docs/reviews/2026-12-08-wave-002-adr-annahme-nachschau.md`.

Laufzeitquellen, Durchstichquellen und Build-/Compose-Konfiguration sind auf beiden Ständen gleich. Die geänderten
Testkit-Quellen für die Nacharbeit sind durch das exakte Gate auf dem jüngeren Stand abgedeckt.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Aufbau | `InventorySubject` enthält den Port und eine Fixture nach dem Mittel-Entscheid aus `slice-183`. Die Fixture setzt Uhr, berechtigte Principals, Ziel und Abbildung, Zielkonten, Laufberichte und Ausnehmungen. Die Fälle beobachten getrennt Laufbestand, Sollversion, Auftrag, Zuordnung und Audit. Die Positivläufe benutzen je einen frischen Adapteraufbau. |
| Laufanfrage und Bericht | `INV-SC-01` trennt das eigene Ziel von einem anderen laufenden Ziel, prüft den tatsächlich angelegten Lauf samt Auslöser, Abbildungsversion und einmaligem Audit und beobachtet die Wiederholung nach Abbildungswechsel. `INV-SC-02` liest aus alten und jüngeren Läufen den jüngsten vollständigen Bericht, prüft drei nummerierte Seiten und vergleicht dieselbe Attributsicht mit und ohne Leserecht. `REQUEST_REPLAY_AS_NEW` und `REPORT_NEWEST_RUN` färben ihre jeweils zugeordneten Fälle. |
| Vorschau und Bestätigung | `INV-SC-03` verfolgt Reihenfolge, mehrwertige und verdeckte Attributwerte, Entzug und Löschvorschau. Für sechs Digest-Eingänge trennen die Szenarien jeweils den Ausgangsstand von der Variation. `INV-SC-04` prüft Abweisung ohne bleibende Teilwirkung und liest je erfolgreicher Zuordnung Auftrag, Sollversion, Audit und tatsächlich gespeicherte Änderungsposten. `DIGEST_IGNORES_ACCOUNT_CHANGE` färbt Vorschau und Bestätigung, die vier isolierten Versionsmutanten nur die Vorschau. `ASSIGN_PARTIAL_BATCH` und `ASSIGN_DROPS_CHANGES` färben die Bestätigung. |
| Ausnehmen und Aufheben | `INV-SC-05` beobachtet Grenzen für Grund und Befristung, den zweiten Principal derselben Person, Wiederholung und Erfolgs-Audit mit Kennung ohne die Kontonummer und Begründung. `INV-SC-06` liest nach erfolgreichem Aufheben ohne PERSON den beendeten Datensatz ohne seinen Grund und prüft Version, Erfolgs-Audit und Wiederholung. Die Varianten für Selbstausschluss, Löschung und Grundbestand sind den jeweiligen Fällen zugeordnet. |
| Ausnehmungen lesen | `INV-SC-07` vergleicht dieselbe belegte eigene Zielkennung mit Leserecht und mit drei Konstellationen ohne Leserecht. Ein eigenes anderes und ein fremdmandantliches Ziel grenzen die Auswahl ab. Vorzeichenlose UUID-Ordnung, Seiten und die vorgegebene wiederhergestellte Sicht werden beobachtet. `EXEMPTIONS_SKIPS_OWN_PERMISSION` und `EXEMPTIONS_EXISTENCE_BEFORE_PERMISSION` färben diesen Fall auf beiden JDKs. |
| Teil-Vermerke und Sensor | `harness/README.md`, die Entwicklerdokumentation und die sieben Teil-Vermerke binden Fall und tatsächlichen Aufbau zusammen. Fehlercodes außerhalb der vorhandenen Enumeration erscheinen als Teil-Vermerk. Der produktive ID-/MATCH-Abgleich trägt die verbleibende Digest-Probe für den Ausnehmungsstand in `wave-005-iam`; dort folgen auch Ausführung, Ablage und andere als produktiv benannte Nachweise. |
| Unabhängiger Review und Gate | Die Nachschau dokumentiert die Ausgänge aller vier MEDIUM-Befunde. Das integrierte Gate und die Durchstichbelege sind oben geprüft. |

## Verdikt

**Merge-blockierend:** nein. Die fachlichen Lieferpunkte, der unabhängige Review, die Sensor-Dokumentation und
die Pflichtläufe sind belegt. §7, Risikoausgänge, Registerbeleg und die konkrete Roadmap-Übergabe für den
produktiven Ausnehmungsabgleich gehören zur Planner-Closure. Die drei Paarungen prüft die Wellen-Closure.
