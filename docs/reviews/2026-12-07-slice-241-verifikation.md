# Verifikation von slice-241 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `b5a14e8bd8fe63db49074c682b5dd6987308218f`. Der gemeinsam mit `slice-238` geprüfte Stand
enthält den unabhängig geprüften Quellstand `ef34d426`.
`39c08d30` enthält ausschließlich 42 erneuerte JVM-Stempel und den neu erzeugten BLF-JSON-Bericht.

## Eingangs-Kontext

- `slice-241` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- G-8 aus `slice-173` und [SPEC-489](../../spec/specification.md#spec-489--port-der-neuberechnungsaufträge) Nr. 1–3.
- [Code-Review](2026-12-07-slice-241-code-review.md) und [Nachprüfung](2026-12-07-slice-241-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `b5a14e8b`, Log `open-iam-wave-002-238-241-gates.log`. Gradle meldete Erfolg in 10 min 48 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.815 Dateien. Dokumentation, Architektur und SOLID meldeten 0 Befunde. Beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht und Modulberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Fallkennungen und Reihenfolge entsprechen `slice-237`. Im JSON änderte sich allein `teil` in den elf Fällen `RJP-SC-01` bis `RJP-SC-11`. Die gemeinsame und beide modulbezogenen JUnit-XML-Dateien sind bytegleich mit den Berichten von `slice-237`. |
| JDK 21 und 25 | Je 89 API-, 16 Security-, 3.854 BLF-Testkit- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. Gegenüber `slice-237` kamen genau 13 Namen in `AuditSourceAndTargetChangesTest` und 18 Ausführungen in `EntryViolationTest` hinzu. Die übrigen Testnamen und ihre Häufigkeiten stimmen überein. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `b5a14e8b`. Gradle meldete Erfolg in 90 s, 19 s und 11 s. Logs `open-iam-wave-002-238-241-b5a14e8b-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Quellabgleich | `git diff --check cab52cdd b5a14e8b` war leer und endete mit Exit 0. Die Testkit-Dateien des Prüfstands sind gegenüber `ef34d426` bytegleich. |

## Abgleich mit der Definition of Done

| Zusage | Beleg |
|---|---|
| Status in der ungefilterten Liste | `RJP-SC-01` legt verschiedene Zustände und Mandanten an. Der eigene verworfene Auftrag steht hinter der vorzeichenlosen Seitengrenze. Ein verworfener Auftrag des anderen Mandanten mit erlaubter Objektkennung bleibt außerhalb der Liste. |
| Listenfilter und beide Objektrechte | `RJP-SC-03` prüft `DISCARDED` allein und zusammen mit dem Objektfilter. Ein fremder Auftrag teilt seine Objektkennung mit einem eigenen. Je ein Kontext hat am zweiten Objekt nur `recalculation.resume` oder nur `object.read`. `RJP-SC-04` prüft Ausblendung, `restrictedToReadable` und die Cursorgrenze in der Liste ohne Statusfilter. |
| Sicht nach `discard` | `RJP-SC-07` beobachtet den ausgeführten Übergang erst in der Fixture und dann über den Port. Ein erneutes `discard` oder `resume` wird abgewiesen. Das Testdouble verwaltet einen Zustand im Auftrags-View. Die isolierte Gegenprobe liefert nur im Listenpfad noch den alten Status. |
| Festes Katalogformat und Doku | Das bestehende Fixture und die elf Kennungen `RJP-SC-01` bis `RJP-SC-11` bleiben im Einsatz. Das KDoc, die Entwickleranleitung und die Sensorzeile nennen die nun beobachtete Listensicht. Die Teil-Vermerke führen weiterhin Audit, Metrik, Neuberechnung sowie die weiteren ausgeschlossenen Fehler- und Wiederholungsnachweise. [Entwickleranleitung](../developer/bauen-und-testen.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die Gegenproben für Auslassung ohne Statusfilter melden exakt `RJP-SC-01`, `RJP-SC-03`, `RJP-SC-04`
und `RJP-SC-07`. Ein alter Listenstatus nach `discard` meldet allein `RJP-SC-07`. Auslassung bei
gesetztem Statusfilter und die drei abweichenden Filterpfade für Mandant und die beiden Einzelrechte
melden jeweils allein `RJP-SC-03`. Das Orakel überprüft bei jeder Gegenprobe die vollständige Menge
der fachlichen Abweichungen und verlangt eine leere Fehlermenge für unbeobachtbare Fälle.

Die produktive Ausführung von `discard`, Folgezustand berechneter Attribute, Audit und Metrik trägt
`wave-004-kern`. Der Signaturstand folgt in `slice-147`. Der Closure-Ausgang zum Risiko eines abweichenden
Sichtstatus stützt sich auf die Gegenprobe, die allein die Portantwort verändert.

## Verdikt

Die Listen- und Übergangsfälle belegen die zugesagte Sicht auf verworfene Aufträge. Die unabhängige
Nachprüfung, die Gegenproben auf beiden JDKs und die Pflichtläufe sind belegt.
