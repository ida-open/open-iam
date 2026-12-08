# Verifikation von slice-200 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `6bb85616aa19914f780b48b92e2024c05b6ad212` im festgeschriebenen Arbeitsbaum.
Die Planbasis ist `c51fd7ae`. `fe70c5ec` und `2d415904` tragen die Vor-Code-Pläne. `0786664e` und
`27d2fdd7` tragen die geprüften Änderungen.
Die gemeinsamen Laufbelege umfassen vier Slices. Der fachliche Abgleich dieses Berichts gilt `slice-200`.

## Eingangs-Kontext

- `slice-200` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. `39c584c7` und `e47df09f` halten die Festlegungen
  und die eindeutige Überschrift `SPEC-367` fest. Die fachliche Prüfung folgt `SPEC-412`, `SPEC-311`,
  `SPEC-313`, `SPEC-314` und `SPEC-288` sowie der Personenzurechnung aus `SPEC-348` Nr. 5.
- R2 schließt die Befunde zu Objekt- und Typrecht, eigenständigem Beendigungsrecht und der unteren
  Versionsgrenze. [Erstreview](2026-12-08-slice-200-code-review.md) ·
  [R2](2026-12-08-slice-200-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6bb85616`, bestätigt durch den vollständigen Commit im Gate-Marker. Die Dokumentationsprüfung meldet 1.834 geprüfte Dateien und 0 Befunde. Architektur und SOLID melden 0 Befunde. Die Stempelprobe meldet 254 Prüfungen ohne Abweichung. 0 von 44 Einheiten wurden übernommen. Log `open-iam-wave-002-batch-6bb85616-gates.log`. |
| Vertragsberichte | 541 `PASS`, davon 396 BLF und 145 IAM. Die Fallkennungen stimmen mit der verifizierten vorangehenden Wellenbasis überein. JSON und Vertrags-JUnit-XML stimmen für Fallkennung, Adapter, Port und Teil-Markierung überein. |
| JDK 21 und 25 | Je 3.972 BLF-Testkit-, 1.519 IAM-Testkit- und 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. `ViolationTests` führt je JDK 1.514 Ausführungen. Die vier zusätzlichen R2-Mutanten bestehen mit den exakten betroffenen Fallmengen: Objekt-als-Typ-Leserecht bei `DEP-SC-03` bzw. `DEP-SC-07`, fehlendes Beendigungsrecht und veraltete Version jeweils bei `DEP-SC-07`. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `6bb85616` je mit Exit 0. Die Gradle-Läufe dauerten 27s / 21s / 10s. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Logs `open-iam-wave-002-batch-6bb85616-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 67d77395 6bb85616` endete mit Exit 0. Die Zuordnung der oben genannten Commits wurde gegen die Planbasis `c51fd7ae` geprüft. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Vertretung · Sichtschutz und Rangfolge | `DEP-SC-03` prüft unbekannte Kennungen für beide Seiten der Vertretung mit abgestuften Leserechten. `DEP-SC-07` staffelt alleinige Lese- und Beendigungsrechte, Objekt- und Typ-Leserecht. Erst Beendigungsrecht mit uneingeschränktem Leserecht ergibt `OBJECT_NOT_FOUND`. Die Positivprobe liest eine bekannte Vertretung mit Objektgrant. `DEP-SC-08` prüft unter anderem die Rangfolge von Form und Leserecht. |
| Vertretung · Zeit und Version | `DEP-SC-05` beobachtet rückdatierten Start und tatsächlichen Erfassungszeitpunkt. `DEP-SC-01` und `DEP-SC-10` bis `DEP-SC-12` belegen Startversion und Fortschreibung. `DEP-SC-07` erwartet bei einer aktiven Vertretung für veraltete und zu hohe Version `OBJECT_VERSION_CONFLICT` und liest den unveränderten Stand danach. Für die Endstellung wird der Rang der Zustandsprüfung beobachtet. |
| Funktionstrennung · Zurechnung und Ausnahme | `SOD-SC-01` belegt den einen PERSON-Anker, das zugerechnete SERVICE-Konto und die erste Version. `SOD-SC-02` belegt die Wirkung einer autorisierten Ausnahme mit den Rechten der Fixture. |
| Berichte · Ordnung und Sichtschutz | `RPT-SC-04` prüft Leserecht vor Erkennbarkeit der Kennung einschließlich Mandantengrenze. `RPT-SC-06` verlangt ACCESS vor ROLE über Seitengrenze und Export. `RPT-SC-09` prüft PREEXISTING mit dem vorhandenen Treffer und ohne Version. Frage 7 gehört zum Vertrag aus `slice-183`. |
| Gegenproben und Doku | Die Governance-Gegenproben trennen Objekt-als-Typ-Recht beim Bestellen und Beenden, Lese- statt Beendigungsrecht sowie das Durchlassen veralteter Versionen. Teil-Vermerke und Sensorzeile benennen die durch die Fixture beobachtbaren Wirkungen. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |


Im Vertragsbericht entfallen die Teil-Markierungen in `DEP-SC-08` und `RPT-SC-06`. Für `DEP-SC-07`
benennt der Bericht den fehlenden Zustandscode und die Grenzen beim Audit und Ereignis.
Weitere Grenzen betreffen die rückwirkende Behandlung abgeschlossener Vorgänge und die Version abgelaufener
oder beendeter Funktionstrennungsausnahmen.
Die produktive Bindung der Ausnahme an die Security-Officer-Policy bleibt beim Produktionsvertrag.

## Verdikt

Die Spezifikations- und Lieferpunkte, die Dokumentation, der unabhängige Review und die Pflichtläufe sind
belegt.
Der Planner hält bei der Closure die Prüfgrenzen in §7, den Steering-Loop-Lerneintrag,
den Beobachtungsbeleg oder dessen Ausbleiben und die Risikoausgänge fest. Die Wellen-Closure prüft
die drei Paarungen.
