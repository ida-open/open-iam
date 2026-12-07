# Verifikation von slice-236 — 2026-12-07

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `70b03cb31f99d922e72c32fca1cb035f6096f39d` gegen den integrierten Stand `6a1596cb`.
Die Audit-Quellen aus `ba452238` und `8aee13c9` sind im geprüften Stand unverändert. `cd8de23f` enthält
ausschließlich die 44 erzeugten Stempel- und Berichtsdateien.

## Eingangs-Kontext

- `slice-236` §§1–7 und [AGENTS.md](../../AGENTS.md) §6.
- [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) und
  [SPEC-352](../../spec/specification.md#spec-352--audit-der-installation).
- [Code-Review](2026-12-07-slice-236-code-review.md) und [Nachprüfung](2026-12-07-slice-236-code-review-r2.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | `.harness/state/gates-passed.head` nennt exakt `70b03cb31f99d922e72c32fca1cb035f6096f39d`. Das Protokoll `open-iam-slice-236-70b03cb3-gates.log` meldet Gradle-Erfolg in 10 min 45 s, 44 frisch gelaufene Einheiten, Dokumentation mit 1.786 Dateien und 0 Befunden, Architektur und SOLID mit 0 Befunden, beide Fixture-Sätze bestanden, Stempelprobe 254 ohne Abweichung und abschließendes `stempel-check` gültig. Der Prozess-Exit der ursprünglichen Shell war bei der Übergabe nicht mehr abrufbar. |
| Gemeinsamer Vertragsbericht und Modulberichte | 541 `PASS` und 0 `FAIL`, davon 396 BLF und 145 IAM frisch. Alle Berichtszeilen stimmen vollständig mit dem archivierten Lauf auf `6a1596cb` überein. JSON und Vertrags-JUnit-XML stimmen je Port und Fall einschließlich Teil-Kennzeichnung überein. Beide Modulberichte sind bytegleich mit den abgelegten Berichten in `cd8de23f`. |
| JDK 21 und 25 | Je 66 BLF-API-, 16 BLF-Security-, 3.823 BLF-Testkit- und 1.506 IAM-Testkit-Tests ohne Fehler, Fehlschläge oder Auslassungen. Je zwölf `AuditEventDraftTest`- und 16 `SecurityTest`-Namen entsprechen exakt dem Quellstand. Die Namensmultisets der beiden Testkits entsprechen je JDK vollständig dem vorherigen Lauf. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten je mit Exit 0 auf `70b03cb3`. Gradle meldete Erfolg in 88 s, 20 s und 13 s. Logs `open-iam-slice-236-70b03cb3-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 6a1596c cd8de23f` endete mit Exit 0 und leerer Ausgabe. |

## Abgleich mit der Definition of Done

| Feldgruppe | Beleg |
|---|---|
| `evaluations` und `decisionId` | Die Auswertungsstände sind von der übergeordneten Entscheidungskennung getrennt. Mehrere Stände bleiben erhalten. Die befüllte Liste folgt Paketkennung und Version. Das Orakel verwirft Leere und falsche Reihenfolge. Beide Felder sind optional und aktionsübergreifend. |
| `allowlistChange` und `ruleApproval` | Die Allowlist führt alle drei Schlüssellisten bei `ALLOWLIST_CHANGE` mit `EXECUTED`. Die Regelpaketangaben unterscheiden `RECEIVED`, `ACTIVATED` und abgewiesenes `LOADED` ohne Unterzeichner. Abgewiesene Regelpaketoperationen tragen einen Grund. Die Tests verwerfen eine fremde Aktion und unzulässige Kombinationen. [SPEC-336](../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel) · [SPEC-041](../../spec/specification.md#spec-041--regelpaket-freigabenachweis). |
| `archiveChange` und `messagingChange` | Der gemeinsame Entscheidungsverweis gehört zu den festgelegten ausgeführten Installationsaktionen. Die Formtests prüfen Bindung, Geltungsraum und Verweisformat. [SPEC-411](../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter) · [SPEC-492](../../spec/specification.md#spec-492--zustellung-ohne-messaging-adapter). |
| `chainMaintenance` | Die Aufbewahrung trägt Überführung und Entfernung, bei Entfernung mit letztem Hash. Die entfernte Kette wird in der Installation erfasst. Restore trägt Kennung, Lücke und gegebenenfalls den Kopf. Die Tests prüfen getrennte Feldformen, unzulässige Kombinationen und den Hash in Kleinbuchstaben. [SPEC-222](../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel). |
| `rejectionSummary` und `confirmation` | Das Ausstellerfenster wird in der Installation mit `REJECTED` ohne Einzelgrund zusammengefasst. Die Bestätigung trägt die Kennung des berechneten Attributs im Mandanten. Die Tests verwerfen jeweils fremde Aktion und fremden Geltungsraum. [SPEC-352](../../spec/specification.md#spec-352--audit-der-installation) · [SPEC-403](../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte). |
| Review und Doku | Die unabhängige Nachprüfung bestätigt F-1 bis F-3 auf `8aee13c9`. Adapter-Anleitung und Sensorzeile bilden die öffentlichen Typen und die Schreibgrenze ab. [Adapter-Anleitung](../user/eigenen-adapter-schreiben.md) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |

Bei Bestandsaufrufen bleiben alle neun neuen Felder abwesend. Die reflektierenden Tests instanziieren beide
öffentlichen JVM-Konstruktoren mit 13 beziehungsweise 17 Parametern. Sie rufen auch die bisherige synthetische
17-Parameter-Form mit Bitmaske und `DefaultConstructorMarker` auf und prüfen die gesetzten Vorgabewerte.

Der lokale Bytecodevergleich mit `javap` bestätigt die drei bisherigen Konstruktordeskriptoren und die Änderung
der generierten Kopiermethoden. `copy` hat jetzt 26 JVM-Parameter (zuvor 17). `copy$default` hat 29 (zuvor 20)
einschließlich Empfänger, Bitmaske und abschließendem `Object`. Die neun neuen Typen folgen auf die bisherigen
Felder. Verglichen wurden die lokal erzeugten Klassen des Vorgängerlaufs `b09b039d` und von `70b03cb3`.

Der Bestandsschreiber verwirft jede der sechs neuen mandantenfähigen Gruppen einzeln bei direkter Hash-Bildung
und als zweiten Eintrag nach einem gültigen Draft vor dem ersten Append. Die drei installationsgebundenen Gruppen
liegen außerhalb seiner Mandantenkodierung. Die beiden bisherigen festen Hash-Vektoren und die Tests zu
`governance` und `drift` bestanden. Die produktive Erzeugung und kanonische Kodierung der neuen Felder trägt
`wave-004-kern`. Der Signaturstand der Ports liegt bei `slice-147`.

## Verdikt

Die fachlichen Lieferpunkte, der unabhängige Review und die Pflichtläufe sind belegt. Die Planner-Closure
dokumentiert die beiden Risikoausgänge, den Lerneintrag und die Folgearbeiten.
