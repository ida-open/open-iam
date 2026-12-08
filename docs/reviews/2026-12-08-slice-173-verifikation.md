# Verifikation von slice-173 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `3b4c6ea732b30c9044bba88053af745798844f92`. Die gemeinsame Prüfung trägt die Änderungen
aus `slice-169` und `slice-173`. Gegenstand dieses Berichts sind die Einstiegs-Ports und ihr Testkit aus
`slice-173). Die Quell- und Laufbelege lagen in getrennten Arbeitsbäumen.

## Eingangs-Kontext

- `slice-173` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. Die Festlegungen `0b7e7a52` und `a9892178`
  liegen vor dem Arbeitsbeginn. Maßstab sind `SPEC-428`, `SPEC-357`, `SPEC-403`, `SPEC-456`, `SPEC-486`,
  `SPEC-489`, `SPEC-492` und `SPEC-299`.
- [Erstbericht](2026-12-08-slice-173-code-review.md) und die Nachschauen zum
  [Basis-Restore](2026-12-08-slice-173-code-review-r3.md), zum
  [Bindungsstand](2026-12-08-slice-173-code-review-r4.md) und zur
  [Mutantenmatrix](2026-12-08-slice-173-code-review-r5.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | `GATES_EXIT=0`, Gate-Marker exakt auf `3b4c6ea7`. Das Dokumentations-Gate meldete 1.859 geprüfte Dateien und 0 Befunde. Architektur und SOLID meldeten je 0 Befunde. Die Stempelprobe meldete 254 Fälle ohne Abweichung. 0 von 44 stempelbaren Einheiten wurden übernommen. Log `open-iam-next-integration-3b4c6ea7-gates.log`. |
| Vertragsberichte | 542 `PASS`, davon 397 BLF und 145 IAM. Beide Testkit-Berichte stammen aus gefahrenen Einheiten und stimmen bytegleich mit ihren Beleggruppen überein. JSON und Vertrags-JUnit-XML stimmen für Fallkennung, Adapter, Port und Teil-Markierung überein. Gegenüber `ff79e815` kommt `OBP-SC-11` hinzu. |
| JDK 21 und 25 | Je 4.052 BLF-Testkit-, 1.519 IAM-Testkit-, 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. 17 in diesem Slice geänderte Katalogtests bestanden auf beiden JDKs. Die beiden nachgezogenen Betreiber-Gegenproben erwarten exakt `OBP-SC-03`, `-04`, `-05`, `-06` und `-11`. Die Nachschau vergleicht die vollständigen Mengen mit beiden XML-Berichten auf `3590e0a9`. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `90e7fc3c` je mit Exit 0. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Bis `3b4c6ea7` ändert sich ausschließlich die Erwartungsmenge von vier Mutanten in `ObjectPortViolationTest.kt`. Logs `open-iam-next-integration-90e7fc3c-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check ff79e815 3b4c6ea7` endete mit Exit 0. |
| Restore-Gegenprobe | Separater Arbeitsbaum auf `3b4c6ea7` mit der einzigen Quellmutation Obergrenze 64 → 65 in `Lifecycle.kt`. Der absichtlich rote `make test`-Lauf endet mit `TEST_EXIT=2`. Je JDK melden genau zwei JUnit-Tests die fehlende `IllegalArgumentException` bei 65 Zeichen. In `EntryTypesTest` ist es „restoreId ohne Zeichen und mit 65 Zeichen ist abgewiesen“, in `RestoreNoticeTest` „restoreId erlaubt die Randlängen und nur Zeichen ihrer Form“. Beide Randtests sind auf dem unveränderten Stand grün. Log `open-iam-slice-173-restore-probe.log`. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Restore · G-3, G-13 | `RestoreNoticeTest` führt unveränderte Textschlüssel einschließlich Groß- und Kleinschreibung, eine Sequenz oberhalb des Int-Bereichs und eine getrennte Installationssequenz. Die Wertkonstruktion akzeptiert 1 und 64 Zeichen und weist 0, 65 und fremde Zeichen ab. `FLC-SC-08/-09` beobachten die Berichtsfelder und getrennte Ketten. |
| Lifecycle · G-4, G-5, G-14 | Die Typformen für Bericht und Shutdown bleiben erhalten. `FLC-SC-04` prüft die Bootstrap-Diagnose und, mit Konfigurations-Fixture, getrennt die Codes für Ablage und Verbraucher. `FLC-SC-08` lässt eine Verbraucher-Erklärung im Bericht des bewusst ungebundenen Brokers aus. Die Basisfixture erhält einen reinen Restore-Request. `FLC-SC-03/-05/-07` unterscheiden die Zustandsabweisung von `InitializationFailed` und beobachten den erhaltenen Zustand. |
| Betreiberbindung · G-6 | `OBP-SC-11` weist die gesamte Liste ab. Der Standvergleich sortiert nach Bindungskennung und erhält alle Einträge. Fehler und Abweisungsereignis nennen den anderen Mandanten nicht. Fremder Stand, fremde Ereigniskette und Zielentfernungen bleiben unverändert. |
| Vertragskennungen · G-7 | Die Kataloge `background-work`, `recalculation-job` und `framework-lifecycle` verwenden die festgelegten Präfixe. Die vorhandenen registrierten Reihen sind im geparsten Vertragsbericht messbar. |
| Preview und Validation · G-9, G-10 | `UVP-SC-04/-05` prüfen 64 kleingeschriebene Hexzeichen mit und ohne Wert sowie den Bezug auf Eingaben. Die Bestätigungsfälle reichen den Digest weiter. `BLR-SC-07` prüft `UNKNOWN_ATTRIBUTE` und `TYPE_MISMATCH` zusammen mit dem Attributpfad. `blockVersion` ist weiter `Long` und die Verletzungscodes sind Strings. |
| Hintergrundarbeit · G-12, V-4 | `BGW-SC-04` vergleicht `WorkResult(0, false)` für ruhende Arbeit einschließlich `ALL_TENANTS`. Die zusätzliche Fixture stellt einen fälligen Schlüsselabgleich her. Das Orakel beobachtet `WorkResult(1, false)`, genau einen Abgleich und den weiter ruhenden Pseudonymisierungslauf in `SUSPENDED` und `DELETION_PENDING`. Der Ownership-Test beobachtet den Teil-Vermerk einer Basisfixture. |
| Gegenproben und Doku | Der Katalog prüft die genaue Menge abweichender Fälle samt Urteil. Die beiden älteren Betreiber-Mutanten reagieren zusätzlich auf `OBP-SC-11`. Die Anleitung nennt die neue optionale Fixture, die Abweisung der Betreiberbindung und die Digest-Textform. [Anwenderdoku](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die echte Ziel- und Installationskonfiguration, TLS und nicht erreichbare gebundene Ports gehören zum produktiven
Aufbau. Die Diagnose von Ziel und Mandant ist im Fixture-Lauf injiziert. Die Teil-Vermerke nennen die Grenze beim
Audit und Ereignis, den nicht am Port sichtbaren Digest-Bytepfad und weitere Hintergrundarbeit. Die kanonischen Bytes
von `previewDigest` erhalten den Nachweis beim Bau der produktiven Vorschau in `wave-004-kern`. Der OIDC-Teilnehmer
liegt bei `slice-172`, der Zustand `DISCARDED` bei `slice-241`.

## Verdikt

Die fachlichen Lieferpunkte, Dokumentation, der unabhängige Review und die Pflichtläufe sind belegt.
Der Planner hält in der Closure die Risikoausgänge, den Lerneintrag und die Behandlung des Beobachtungs-Registers
fest. Die Wellen-Closure prüft die drei Paarungen.
