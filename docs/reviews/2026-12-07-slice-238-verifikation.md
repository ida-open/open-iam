# Verifikation von slice-238 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `b5a14e8bd8fe63db49074c682b5dd6987308218f`. Der gemeinsam mit `slice-241` geprüfte Stand
enthält den für `slice-238` geprüften Quellstand `efec56fd` und die nachgezogene Sensorzeile aus `c719e4ae`.
`39c08d30` enthält ausschließlich 42 erneuerte JVM-Stempel und den neu erzeugten BLF-JSON-Bericht.

## Eingangs-Kontext

- `slice-238` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- Die neue Feldfamilie folgt [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) und
  [SPEC-366](../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze).
- [Code-Review](2026-12-07-slice-238-code-review.md), [zweiter Prüfstand](2026-12-07-slice-238-code-review-r2.md)
  und [Nachprüfung](2026-12-07-slice-238-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `b5a14e8b`, Log `open-iam-wave-002-238-241-gates.log`. Gradle meldete Erfolg in 10 min 48 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.815 Dateien. Dokumentation, Architektur und SOLID meldeten 0 Befunde. Beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht und Modulberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Fallkennungen und Reihenfolge entsprechen `slice-237`. Im JSON änderte sich allein `teil` in den elf Fällen `RJP-SC-01` bis `RJP-SC-11`. Die gemeinsame und beide modulbezogenen JUnit-XML-Dateien sind bytegleich mit den Berichten von `slice-237`. |
| JDK 21 und 25 | Je 89 API-, 16 Security-, 3.854 BLF-Testkit- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. Gegenüber `slice-237` kamen genau 13 Namen in `AuditSourceAndTargetChangesTest` und 18 Ausführungen in `EntryViolationTest` hinzu. Die übrigen Testnamen und ihre Häufigkeiten stimmen überein. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `b5a14e8b`. Gradle meldete Erfolg in 90 s, 19 s und 11 s. Logs `open-iam-wave-002-238-241-b5a14e8b-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Quellabgleich | `git diff --check cab52cdd b5a14e8b` war leer und endete mit Exit 0. Die Audit-Dateien des Prüfstands sind gegenüber `c719e4ae` bytegleich. |

## Abgleich mit der Definition of Done

| Feldgruppe | Beleg |
|---|---|
| `source` und `sourceRun` | UUIDs und Quellenherkunft werden an die Kennungen von Lebenszyklus und Organisation gebunden. Die Laufgruppe prüft ihre Aktions- und Laufreferenz, Laufzustände, Anhaltegründe und nichtnegative Zahlen. |
| `inventory` | Die Referenz unterscheidet Lauf, Identität und Ausnahme. `REPLACED` prüft Identität, Suchwert und bestätigenden Principal. Der binäre Suchwert erzwingt 32 Bytes und kopiert Ein- und Ausgabe separat. Die Gegenproben ändern beide Puffer und prüfen kürzere und längere Werte. Woher der Suchwert stammt, prüft der Produzent. [SPEC-364](../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben). |
| `targetSetting` und `targetChange` | Der Entwurf bindet Zieleinstellung oder Abbildung an Aktion und Bezug. Ein ausgeführter Abbildungsentwurf nennt die Version. Die Gegenproben lassen bei ausgeführtem `APPROVE` genau die Neuableitung weg und prüfen die dokumentierten Angaben für Fehleintrag und Wiederaufnahme separat. Die Abweisung bleibt über Fehlercode darstellbar. [SPEC-408](../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme). |
| `bindingChange` und `accountRelease` | Bindungskennungen, Mandantenbezug und Begründungsverweis werden geprüft. Eine ausgeführte Kontofreigabe nennt mindestens ein bestätigtes Ziel und einen fachlichen Principal. Die Abweisung eines Systemaufrufs kann mit Grund dargestellt werden. [SPEC-483](../../spec/specification.md#spec-483--port-der-provisionierungsaufträge). |
| Gemeinsame Form, Review und Doku | Alle sieben Gruppen bleiben optional. Je Gruppe stehen gültige Mandantenform und isolierte Gegenproben für eine falsche Aktion beziehungsweise Installationskette gegenüber. Die Nachprüfung bestätigt F-1 bis F-6. Adapteranleitung und Sensorzeile führen Form und Writer-Grenze. [Adapteranleitung](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die JVM-Tests belegen die alten Aufrufpfade und die neuen Defaults über beide Bitmasken hinweg. `javap`
zeigt die bisherigen Konstruktoren mit 13, 17, 26 und 34 Parametern sowie deren zuvor veröffentlichte
synthetische Varianten mit 19, 28 und 37 Parametern. Die neue Form hat 41 Parameter. Ihr Default-Stub
trägt mit zwei Masken und Marker 44 Parameter. Die lokal generierten `copy`- und `copy$default`-Deskriptoren
wachsen von 34 auf 41 beziehungsweise von 38 auf 45 Parameter. Vergleich ist der lokale Stand von `slice-237`.

Der Writer lehnt jede einzeln gesetzte neue Gruppe beim direkten Hash-Aufruf und vor dem ersten Append eines
Stapelentwurfs ab. Beide Hash-Vektoren halten die bestehende Kodierung fest. Die Roadmap trägt die produktive
Kodierung bei `wave-003-persistenz`. [Roadmap](../plan/planning/in-progress/roadmap.md#nächste-wellen).

`slice-187` trägt die offenen Audit-Formen für `releasedBy`, Quellenlauf, Bestandsaufnahme und Zielübergänge.
Der Produzent prüft die fachliche Herkunft des Suchwerts, stellt den Bezug zu seinem tatsächlichen Lauf her
und bestimmt die abzubildenden Angaben nach der Spezifikation. Die unbestimmten Feldkombinationen gehören
zu den Closure-Risiken. Die in `slice-186` eingeführte Unterscheidung der Geltungsräume bleibt maßgeblich.

## Verdikt

Die sieben Feldgruppen, Form- und Writer-Prüfungen, bisherigen JVM-Aufrufe und Pflichtläufe sind belegt.
Die Closure ordnet die noch offenen Audit-Formen und die produktive Kodierung ihren Trägern zu.
