# Verifikation von slice-180 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `6bb85616aa19914f780b48b92e2024c05b6ad212` im festgeschriebenen Arbeitsbaum.
Die Planbasis ist `814cd93f`. `7d5a4478` und `5955d6a9` tragen die Vor-Code-Pläne.
`76417b6e`, `2101ebdc`, `20ddcbea`, `d749cc7f` und `84796eaa` tragen die geprüften Änderungen.
Die gemeinsamen Laufbelege umfassen vier Slices. Der fachliche Abgleich dieses Berichts gilt `slice-180`.

## Eingangs-Kontext

- `slice-180` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. `25a54333` bindet die Objekt-Festlegungen,
  `a140beeb` die Speicher-Festlegungen. Maßgeblich sind `SPEC-299` Nr. 7, `SPEC-440` und `SPEC-441` Nr. 4.
- Der Erstreview fand zwei MEDIUM-Befunde. R2 bestätigt die unterscheidbaren Kontrollen zur Ziellesbarkeit
  und den Vergleich nicht enthüllender Diagnosen. Die unabhängige Katalog-Nachschau bestätigt die Zuordnung
  von `QRY_RELATION_SOURCE_UNREADABLE_ACCEPTED` zu `OQP-SC-05` und `OQP-SC-06`.
  [Erstreview](2026-12-08-slice-180-code-review.md) · [R2](2026-12-08-slice-180-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6bb85616`, bestätigt durch den vollständigen Commit im Gate-Marker. Die Dokumentationsprüfung meldet 1.834 geprüfte Dateien und 0 Befunde. Architektur und SOLID melden 0 Befunde. Die Stempelprobe meldet 254 Prüfungen ohne Abweichung. 0 von 44 Einheiten wurden übernommen. Log `open-iam-wave-002-batch-6bb85616-gates.log`. |
| Vertragsberichte | 541 `PASS`, davon 396 BLF und 145 IAM. Die Fallkennungen stimmen mit der verifizierten vorangehenden Wellenbasis überein. JSON und Vertrags-JUnit-XML stimmen für Fallkennung, Adapter, Port und Teil-Markierung überein. |
| JDK 21 und 25 | Je 3.972 BLF-Testkit-, 1.519 IAM-Testkit- und 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. `ObjectPortViolationTest` führt je JDK 509 Ausführungen und `ContractViolationTest` 637. Die Probe `QRY_RELATION_SOURCE_UNREADABLE_ACCEPTED` verlangt genau `OQP-SC-05` und `OQP-SC-06`. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `6bb85616` je mit Exit 0. Die Gradle-Läufe dauerten 27s / 21s / 10s. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Logs `open-iam-wave-002-batch-6bb85616-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 67d77395 6bb85616` endete mit Exit 0. Die Zuordnung der oben genannten Commits wurde gegen die Planbasis `814cd93f` geprüft. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| KDoc, Szenarien und Doku | Die Objektbefehle und Abfragen beschreiben Form, Rechte, Diagnose und Cursor passend zu den Beschlüssen. Doku und Sensorzeile führen die für Adapter beobachtbaren Zusagen nach. [Adapteranleitung](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| G-1 bis G-3 · Endpunkttyp, Rangfolge und Seiten | `OCP-SC-08` prüft falsche, jeweils lesbare Quell- und Zieltypen getrennt. `OQP-SC-04` und `OQP-SC-06` trennen formale Abweisung, fehlendes Recht und fachliche Deklaration. Die Listenfälle platzieren unsichtbare Relationen vor und nach lesbaren Treffern in beiden Richtungen. Sie verlangen volle sichtbare Seiten und einen Folgecursor nur für einen weiteren lesbaren Treffer. |
| G-4 und G-5 · Sichtschutz und Rechte beim Schreiben | `OCP-SC-05` vergleicht unbekannte, einer anderen Quelle zugeordnete und mandantenfremde Relationen. Nach Austausch der angefragten UUID bleibt die Diagnose innerhalb derselben Leserechtsstufe gleich. Die Tests lesen den unveränderten Stand. Beim expliziten Anlegen, Entfernen oder Löschen wird die Ziellesbarkeit geprüft. Update und `OCP-SC-09` unterscheiden unsichtbares Ziel mit fehlendem Löschrecht von sichtbarem Ziel mit fehlendem Löschrecht. |
| G-6 und G-7 · Löschvertrag und Kennungen | `OCP-SC-07` beobachtet die automatische Entfernung der vorbereiteten Relationen und die leere `relations`-Projektion. Der Teil-Vermerk begrenzt die Aussage zur tatsächlichen Berechtigungsentscheidung. Vorhandene Fallkennungen verweisen widerspruchsfrei auf `SPEC-299` Nr. 7. |
| G-8 und G-9 · Integrität und Cursor | `PERS-CT-04` weist ausgehende Relationen und einen fehlenden Quellendpunkt in den Speicherfällen ab. `OQP-SC-02`, `OQP-SC-06`, `PERS-CT-20` und der Isolationsfall des Relationsspeichers akzeptieren einen formal gültigen unbelegten Cursor als exklusive Grenze. Die Kataloge trennen Verstöße für Quellen, Ziele, Rechte und Sichtbarkeit sowie Speicherintegrität und Cursor. |


Der Vertragsbericht weist bei `OQP-SC-01` bis `OQP-SC-07` besonders die Grenzen zu Attributschutz und
Ausfallkanälen aus. Die Ableitung produktiver Berechtigungsentscheidungen und die Implementierung der
Objektkomponente stehen bei `wave-004-kern` beziehungsweise `slice-181`. Die
Prüfung der realen PostgreSQL-Speicher gehört zu `wave-003`. Diese Grenzen stehen bei der Closure in §7.

## Verdikt

Die objektbezogenen Lieferpunkte, die Adapterdoku, der unabhängige Review und die Pflichtläufe sind belegt.
Der Planner hält bei der Closure die Prüfgrenzen in §7, den Steering-Loop-Lerneintrag,
den Beobachtungsbeleg oder dessen Ausbleiben und die Risikoausgänge fest. Die Wellen-Closure prüft
die drei Paarungen.
