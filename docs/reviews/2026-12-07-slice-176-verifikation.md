# Verifikation von slice-176 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `a5c21e614a1fb60bb89fe080458391867b22036b` gegen den veröffentlichten Stand `f99d4eb1`.
`cbf4640e` enthält die 42 vom Lauf erzeugten JVM-Stempel und die zwei erneuerten BLF-Vertragsberichte.

**Eingangs-Kontext**

- `slice-176` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-239](../../spec/specification.md#spec-239--rückführung) Nr. 3 g) und Nr. 4 sowie Nr. 5 von
  [SPEC-411](../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter).
- [Spec-Review](2026-12-07-slice-176-spec-review.md) und
  [Spec-Nachprüfung](2026-12-07-slice-176-spec-review-r2.md).
- [Code-Review](2026-12-07-slice-176-code-review.md),
  [Nachprüfung](2026-12-07-slice-176-code-review-r2.md) und
  [Schlussprüfung](2026-12-07-slice-176-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `a5c21e61`, Log `iam176-gates-r3-root-final.log`. Gradle meldete Erfolg in 9 min 37 s. Alle 44 stempelbaren Einheiten liefen frisch. Dokumentation prüfte 1.777 Dateien mit 0 Befunden. Architektur und SOLID meldeten 0 Befunde, beide Fixture-Sätze bestanden. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. |
| Gemeinsamer Vertragsbericht und Modulberichte | 516 `PASS` und 0 `FAIL`, davon 371 BLF und 145 IAM frisch. Alle 514 Bestandszeilen sind inhaltlich unverändert. Neu sind genau `PSEUDO-E2E-006.23` und `PSEUDO-E2E-006.24` am Port `reidentification`. JSON und Vertrags-JUnit-XML stimmen in beiden Modulen je Port und Fall einschließlich Teil-Kennzeichnung überein. Die frischen BLF-Berichte sind bytegleich mit den Berichten in `cbf4640e`. |
| JDK 21 und 25 | Je 3.682 BLF- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. In `PseudonymViolationTest` stimmen je 583 Namen mit ihren Häufigkeiten exakt mit dem Katalog überein. 13 neue Verletzungen ergeben 26 zusätzliche Ausführungen. Die Bestandszuordnungen bleiben erhalten und 13 davon erhalten zusätzliche Zielfälle. `KennungOrderTest` besteht je drei Tests. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `019514b6`. Gradle meldete Erfolg in 55 s, 20 s und 11 s. Logs `open-iam-slice-176-019514b6-durchstich*.log`. Bis `a5c21e61` änderten sich ausschließlich `PseudonymViolationTest.kt`, Planungsdokumentation und Spezifikation. Die Durchstichquellen bleiben damit identisch. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check f99d4eb1 cbf4640e` endete mit Exit 0 und leerer Ausgabe. Der Code-Stand der Schlussprüfung `d3812a03` ist unter `blf/`, `iam/` und `referenzanwendung/` bytegleich mit `a5c21e61`. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| KDoc und Signaturen | `Archives.kt` und `Reidentification.kt` unterscheiden sich vom Basisstand nur in KDoc. `DeletionLogArchive.list` und `DurableMarkArchive.list` nennen den vollständigen Sortierschlüssel und die Byteordnung am Seitenübergang. `ReidentificationPort.read`, `decide` und `execute` nennen Autorisierung, Fristprüfung und den endgültigen Status. |
| G-166-1 · Archivfolge am Port | `DLA-CT-01` prüft Zeitgleichstand, leeren Schlüssel, UUID-Text und Übergang über den Cursor. `DMA-CT-01` unterscheidet vorzeichenlose UTF-8-Byteordnung, UTF-16-Ordnung und Normalisierung. Der Fall prüft `CLEAR` vor `SET` sowie die Ordnung nach Payload-Digest über Seitengrenzen. Eine neue Gegenprobe prüft die Löschablage, fünf prüfen die Vermerkablage. |
| G-166-2 · Autorisierung und Ablauf am Port | Fall `.23` prüft, dass Abweisungen vor der Fristprüfung den Ablauf bei `read`, `decide` und `execute` nicht feststellen. Fall `.24` nutzt unabhängige Freigaben für erlaubtes Lesen, `APPROVE`, `REJECT` und `execute`. Die zurückgestellte Uhr macht eine rein berechnete Fristsicht sichtbar. Sieben neue Gegenproben prüfen die Reihenfolge oder die dauerhafte Sichtbarkeit des beobachteten Ablaufs. |
| Prüfumfang | `KennungOrderTest` belegt die Ordnung der UUID-Bytefolge und ihres Textes. Die Archiv-Portfälle belegen freie Texte und die Fortsetzung über den Cursor an Speicher-Doubles. Die PostgreSQL-Collation und das physische Speichern des Endzustands sind Adapterfragen für `wave-003-persistenz`. Beide neuen Rückführungsfälle führen die bestehenden Ausschlüsse für Ereignisse, Scanner und `SEC-24` im Teil-Vermerk. |
| Doku, Review und Closure | Entwickleranleitung und Sensorzeile führen die Portabdeckung. Die Nachprüfung bestätigt F-1 bis F-3. Die Schlussprüfung auf `d3812a03` bestätigt die genaue Zuordnung von `REID_IDENTITY_CHECKED_UNBOUND` zu den zwei neuen Fällen zusätzlich zum Bestand. Die Planner-Closure dokumentiert die delegierten Prüfungen, Risikoausgänge und den Lerneintrag. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

## Befunde

Keine offenen Verifikationsbefunde. Der Zwischenlauf auf `019514b6` meldete einen Fehler in der erwarteten
Fallmenge des Mutationskatalogs. Der korrigierte Katalog berücksichtigt die beiden zusätzlichen Aufbauten
mit einem berechtigten Principal ohne eingebundene Identitätsverwaltung. Die frischen JDK-Berichte auf
`a5c21e61` belegen die vollständige Menge einschließlich dieser Gegenprobe.

## Verdikt

Die fachlichen Lieferpunkte, der unabhängige Review und die Pflichtläufe sind belegt. Die Planner-Closure
integriert beide belegten Stände mit ihrer bestehenden Historie auf `main`.
