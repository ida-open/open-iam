# Verifikation von slice-193 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `bc1006899636655e0172cea6eb0bcb1c5d60473d` im festgeschriebenen Arbeitsbaum.
Die Prüfung ordnet dem Slice die Commits `2963d5af`, `af00537a`, `f1530c39`, `25a721be` und `8bcd6aef`
zu. Die Planbasis ist `5cef02d0`. Der gemeinsame Lauf umfasst auch die schon verifizierte Rückführung aus
`slice-240`. Die dortige Änderung fällt aus der fachlichen Bewertung von `slice-193`.

## Eingangs-Kontext

- `slice-193` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- `703dffad` bindet fehlende Cursor-Schlüssel und die Gleichheit der Abweisungen. `8c314d7d` trägt die
  Ausfallfestlegung. Maßgeblich sind `SPEC-382` Nr. 1 b) und k), `SPEC-385` Nr. 6 und 10, `SPEC-387` Nr. 7 c),
  `SPEC-441` Nr. 2 und `SPEC-087`. [Spec-Nachreview](2026-12-07-slice-193-spec-review-g163-2-r2.md).
- Der Erstreview fand zwei MEDIUM-Befunde. R2 deckt die fachliche Abweisung und die Herkunft des Modellstands.
  R3 trennt die Gegenproben für Mandantenisolation und Lesefehler.
  [Erstreview](2026-12-08-slice-193-code-review.md) · [R2](2026-12-08-slice-193-code-review-r2.md) ·
  [R3](2026-12-08-slice-193-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `bc100689`, bestätigt durch den vollständigen Commit im Gate-Marker. Architektur und SOLID meldeten 0 Befunde. Die Dokumentationsprüfung meldete 1.829 geprüfte Dateien und 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. 0 von 44 Einheiten wurden übernommen. Log `open-iam-slice-193-bc100689-gates.log`. |
| Vertragsberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM. Die Fallkennungen stimmen mit der bereits verifizierten Rückführungsbasis überein. Die veröffentlichte Fallmenge und ihre Teil-Vermerke stimmen in Gesamt- und Modulberichten mit der Rückführungsbasis überein. JSON und Vertrags-JUnit-XML melden dieselben Fallkennungen und Teil-Markierungen. |
| JDK 21 und 25 | Je 3.887 BLF-Testkit-, 1.506 IAM-Testkit-, 89 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. `PolicyViolationTest` führt je JDK 262 Ausführungen. Die Probe auf fehlenden Schlüssel erwartet genau `ISO-01` als `FAIL` und eine leere `ERROR`-Menge. Die R3-Gegenprobe erwartet nur `ISO-01`, auf `25a721be` färbte sie auch `POL-CT-02` rot. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `bc100689` je mit Exit 0. Die Gradle-Läufe dauerten 110 s, 22 s und 13 s. Logs `open-iam-slice-193-bc100689-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 5cef02d0 bc100689` endete mit Exit 0. Der Commitvergleich bestätigt die genannten fünf Slice-Commits. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Öffentliche Portverträge | `SystemAccess.kt` dokumentiert für `CursorKeyProvider.current` die Ausnahme ohne Schlüsselmaterial und ohne Erzeugung eines Schlüssels. `byId` hatte bereits die passende Null-Zusage. `Authorization.kt` hält die vollständige Abweisung und die Herkunft von `model` fest. `PolicyData.kt` ergänzt an `PolicyReadView` die Grenze zwischen Lesefehler und Transaktionsvertrag. Der Diff in `blf-api` enthält KDoc-Änderungen. `PolicyFindFailureControl` und `PolicyModelPlacement` sind additive Testkit-Facetten. |
| G-163-1 · Schlüssel | `CKP-CT-02` prüft `byId` für unbekannte und fremde Kennungen. `ISO-01` ruft `current` bei fehlendem Schlüssel zweimal auf und verlangt je eine Ausnahme. Gegenproben für Schlüsselersatz, erste implizite Anlage, Schlüsselmaterial in der Diagnose und `Error` bleiben fachlich unterscheidbar. `CKP-CT-03` behält beim gewöhnlichen Ausfall sein `ERROR`-Orakel für `Error`. |
| G-163-2 · Lesefehler | `PDS-CT-01` liest aus einer geöffneten Sicht zunächst das vorbereitete Objekt und verlangt dort nach Injektion eine gewöhnliche Ausnahme. `POL-CT-02` belegt `ALLOW` vor der Störung, bei gewöhnlicher Lesestörung den Ausfallkanal und bei `TransactionFailed`, `ScopeViolation` und `Error` die Weitergabe derselben Instanz. `POL-CT-18` behält sein gezieltes Laufzeitfehler-Orakel. Die Katalogproben verlangen je die genaue Fehlermenge, bei den gezielten Fehlern zusätzlich den zugehörigen Meldungsteil. |
| G-163-3 · Abweisung und Modell | Das Policy-`ISO-01` vergleicht vollständige Entscheidungen für unbekannte und nur im anderen Mandanten bekannte Kennungen in A, im Stapel und erneut nach Anfragen in B. Mit Modellsteuerung gelten zwei verschiedene vorbereitete Stände. Das Orakel überprüft bei Einzel- und Stapelentscheidungen den Stand des Geltungsraums. Gegenproben verändern getrennt `code`, `model` und den in beiden A-Antworten gleichlautend fremden Modellstand. Der Bestandsaufbau besteht mit dem verlangten Teil-Vermerk. |
| Prüfgrenzen und Dokumentation | Ohne die jeweilige Facette kennzeichnet der Testkit-Bericht die fehlende Beobachtung bei Modellherkunft oder injizierbarem Lesefehler. Die Entwickleranleitung erklärt `PolicyModelPlacement`, und die Sensorzeile hält den Scope des Vertragslaufs nach. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Der Plan weist die produktspezifische Cursor-Kodierung `wave-004-kern` zu. Die bestehende Abfrage-Fixture bietet
keinen Schlüsselprovider für den neuen Folgecursor. Auslöser des Nachweises für `POLICY_UNAVAILABLE` ist der Bau
der produktiven Berechtigungsabfrage mit Cursor-Kodierung. Die produktive Ausnahmekante am Autorisierungsschritt
bleibt bei `slice-160`. Die getrennten Aussagen am `PolicyQueryPort` aus `slice-182` und die Vertragsgrenzen
aus `slice-191`, `slice-192` und `slice-215` sind mit dem geprüften Diff vereinbar.

Die Nachschau zur Formulierung von `SPEC-087` bestätigt die Unterscheidung zwischen dem Aufruf mit
gewöhnlichem Ausfall und dem Aufruf mit einem eigenen fachlichen Orakel. Der Planner übernimmt diese
Präzisierung im Closure-Stand. Die ausgeführten Prüfpfade bleiben dafür gleich.

Der Kotlin-Compiler meldet in zwei neuen Testkit-Helfern einen Rücksprung aus einem Ausdrucksrumpf ohne expliziten
Rückgabetyp. Die Meldungen sind in `PolicyDataSourceContract.kt:124` und `PolicyEntryCases.kt:73` sichtbar und
werden mit Kotlin-Sprachversion 2.5 zum Fehler. Am gepinnten Stand laufen die Prüfungen.

## Verdikt

Die beiden fachlichen Lieferpunkte, der unabhängige Review, die Doku und die Pflichtläufe sind belegt.
Der Planner hält bei der Closure die beiden produktiven Prüfgrenzen, den Lerneintrag zur Trennung der
Gegenproben, den Beobachtungsbeleg und je einen Ausgang der drei Risiken fest. Die Wellen-Closure prüft
die drei Paarungen.
