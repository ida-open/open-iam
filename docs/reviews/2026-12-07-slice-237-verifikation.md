# Verifikation von slice-237 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `589051804446e059fbc4813a79f7c9f780e7dde4`. Der Prüfstand enthält den technischen Stand
`49304f43` von `slice-239`. Die geprüften Audit-Änderungen aus `4f14cc13` und `430d11b7` sind
unverändert integriert. `a0b5ea85` enthält ausschließlich die 42 erneuerten JVM-Stempel.

## Eingangs-Kontext

- `slice-237` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) als Quelle der Audit-Feldgruppen.
- [Code-Review](2026-12-07-slice-237-code-review.md) und [Nachprüfung](2026-12-07-slice-237-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `58905180`, Log `open-iam-slice-237-integrated-gates.log`. Gradle meldete Erfolg in 10 min 53 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.806 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde. Beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht und Modulberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Der gemeinsame Bericht übernimmt exakt die 541 vollständigen Zeilen der verifizierten `slice-239`-Baseline. Beide frischen Modulberichte sind in JSON und JUnit XML bytegleich mit den Berichten auf `011c9601`. |
| JDK 21 und 25 | Je 76 API-, 16 Security-, 3.836 BLF-Testkit- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. Die vollständigen Namensmultisets stimmen mit der verifizierten Baseline einschließlich der `slice-239`-Zugänge überein. Neu sind genau zehn Ausführungen in `AuditIdentityChangesTest` je JDK. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `58905180`. Gradle meldete Erfolg in 99 s, 23 s und 11 s. Logs `open-iam-slice-237-58905180-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 011c9601 a0b5ea85` endete mit Exit 0 und leerer Ausgabe. Gegenüber `011c9601` liegen die Quelldifferenzen ausschließlich in den fünf Audit-Dateien des Slice. |

## Abgleich mit der Definition of Done

| Feldgruppe | Beleg |
|---|---|
| `organisation` und `zoneChange` | Die Organisationsgruppe bindet die vier vorgesehenen Aktionen an Objekt- und Mandantenbezug und typisiert die vorgesehenen Kennungen einschließlich Quelle als UUID. Die Zeitzonengruppe verwendet `ZoneId` beim Lebenszyklus-Einstellungsbezug. [SPEC-341](../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) · [SPEC-340](../../spec/specification.md#spec-340--ruhende-beziehungen). |
| `principalLink` und `principalOpening` | Bindung, Antragszustände und Kontextabweisung haben eigene Formen. Der Kontextfall verlangt einen fachlichen Principal, Mandantbezug, `REJECTED` und einen vorgesehenen Grund. Bootstrap-Aktivitäten tragen den Bootstrap-Bezug des Mandanten und den Systemakteur ihrer Phase. [SPEC-349](../../spec/specification.md#spec-349--principal-zuordnung-ports-berechtigungen-audit-und-datensätze). |
| `reidentification` und `pseudonymizationRun` | Die Rückführung bindet Zweck, Bezug und Ergebnis an die Phase. Die beiden technischen Phasen prüfen ihren jeweiligen Systemakteur und weisen jeweils eine Freigabekennung ab. Der Lauf bindet den Fortschritt an seine UUID, bildet Wiederaufnahme mit `RESUMED` ab und lässt bei Abweisung fehlende Fortschrittsdaten zu. [SPEC-239](../../spec/specification.md#spec-239--rückführung) · [SPEC-241](../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung). |
| `rightsChange` und `referenceRemoval` | Die Rechtegruppe führt Attribut- und Relationstypkennungen und weist Kettenwartungs- und reine Leseaktionen ab. Die Referenzgruppe bindet Start und Abschluss an einen fachlichen Principal und an die jeweilige Anzahl. `NOT_FOUND` lässt einen Abschluss mit null entfernten Referenzen zu. Eine Abweisung kann ohne Suchwerte erfasst werden. [SPEC-388](../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz) · [SPEC-501](../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen). |
| Gemeinsame Form, Review und Doku | Alle acht Gruppen sind optional. Befüllte Gruppen verlangen eine Mandantenkette. Formtests prüfen je Gruppe eine unzulässige Aktion und eine Installationskette. Die Nachprüfung bestätigt auf `430d11b7` die Behebung von F-1 bis F-6. Adapter-Anleitung und Sensorzeile bilden die öffentliche Form ab. [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Die JVM-Tests rufen die bisherigen 13-, 17- und 26-Parameter-Konstruktoren sowie die beiden bisherigen
synthetischen Defaultformen auf. Beim neuen Konstruktor beobachten sie Vorgabewerte auf beiden Seiten der
32-Parameter-Grenze. `javap` bestätigt die Legacy-Deskriptoren und die neue 34-Parameter-Form mit zwei
Masken im Default-Stub. Bei den generierten Methoden steigen lokal `copy` von 26 auf 34 und `copy$default`
von 29 auf 38 JVM-Parameter. Der letztere Deskriptor enthält Empfänger, zwei Masken und `Object`.
Die Vergleichswerte stammen aus dem lokalen Bytecode-Beleg von `slice-236`.

Der Bestandsschreiber verwirft jede der acht neuen Gruppen beim direkten Hash-Aufruf und vor dem ersten Append
eines Stapels, wenn ein befüllter Draft auf einen gültigen folgt. Die beiden festen Hash-Vektoren bestanden.
Die Roadmap trägt die produktive kanonische Kodierung bei `wave-003-persistenz`.
[Roadmap](../plan/planning/in-progress/roadmap.md#nächste-wellen).

`slice-187` trägt die genaue Organisationsmatrix mit Übergangscodes, Feldkombinationen und `linkRef` sowie
`outcome` und einen etwaigen `reasonCode` beim Ende in Quarantäne. `slice-238` trägt die Quellen- und Zielfelder.

Der Veröffentlichungsmerge übernimmt die auf `main` abgelegte Planner-Closure von `slice-239`.

## Verdikt

Die öffentliche Typfamilie, die Form- und Writer-Prüfungen, die unabhängige Nachprüfung und die Pflichtläufe
sind belegt. Die Planner-Closure ordnet die offenen Fachformen und die produktive Kodierung ihren Trägern zu.
