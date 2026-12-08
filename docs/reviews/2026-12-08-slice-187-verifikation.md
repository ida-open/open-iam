# Verifikation von slice-187 — 2026-12-08

**Prüf-Art:** Definition of Done, Quellenabgleich und Laufbelege.
**Rolle:** Verifier · **Modell:** Codex (GPT-6).

**Gegenstand:** `6bb85616aa19914f780b48b92e2024c05b6ad212` im festgeschriebenen Arbeitsbaum.
Die Planbasis nach Ausgliederung der Cursor-Frage ist `84f0df43`. `2dc2464d` und `8c153d27` tragen
die Vor-Code-Pläne. `965e4f3d`, `d504f176` und `3824b2b1` tragen die geprüften Änderungen.
Die gemeinsamen Laufbelege umfassen vier Slices. Der fachliche Abgleich dieses Berichts gilt `slice-187`.

## Eingangs-Kontext

- `slice-187` §§1–7 und [AGENTS.md](../../AGENTS.md) §6. Die Spezifikationsfestlegungen stehen in `9dbc6f4e`,
  `75b7567c` und `b09b039d`. Für die Schlüssel und die Verifikation gelten `SPEC-458`, `SPEC-304`,
  `SPEC-222` und `SPEC-482`. `f47c2db9` weist G-10 `slice-242` zu.
- R2 schließt die Befunde zu Ausfallkanal, Verknüpfungskennung, Quarantänecode, Vollbericht und Zieländerung.
  R3 schließt den verbleibenden Befund zu Organisation und Relationsart. Die öffentliche Erweiterung von
  `AuditOrganisationChange` ist im Review eingeordnet.
  [Erstreview](2026-12-08-slice-187-code-review.md) · [R2](2026-12-08-slice-187-code-review-r2.md) ·
  [R3](2026-12-08-slice-187-code-review-r3.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` | Exit 0 auf `6bb85616`, bestätigt durch den vollständigen Commit im Gate-Marker. Die Dokumentationsprüfung meldet 1.834 geprüfte Dateien und 0 Befunde. Architektur und SOLID melden 0 Befunde. Die Stempelprobe meldet 254 Prüfungen ohne Abweichung. 0 von 44 Einheiten wurden übernommen. Log `open-iam-wave-002-batch-6bb85616-gates.log`. |
| Vertragsberichte | 541 `PASS`, davon 396 BLF und 145 IAM. Die Fallkennungen stimmen mit der verifizierten vorangehenden Wellenbasis überein. JSON und Vertrags-JUnit-XML stimmen für Fallkennung, Adapter, Port und Teil-Markierung überein. |
| JDK 21 und 25 | Je 3.972 BLF-Testkit-, 1.519 IAM-Testkit- und 94 BLF-API- und 16 BLF-Security-Tests ohne Fehler, Fehlschläge oder Auslassungen. `AuditViolationTest` führt je JDK 55 Ausführungen und `AuditDrivingViolationTest` 47. Die Proben `SIGN_UNKNOWN_KEY_ERROR` und `VERIFY_NOTICE_AS_OK` prüfen die isolierten Fehlermengen. Die API-Suites prüfen die Feldformen für Organisation, Quellen und Zieländerung. |
| Drei Durchstiche | `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten im getrennten Arbeitsbaum auf `6bb85616` je mit Exit 0. Die Gradle-Läufe dauerten 27s / 21s / 10s. Das JUnit-XML meldet 73 / 13 / 1 Tests ohne Fehler, Fehlschläge oder Auslassungen. Logs `open-iam-wave-002-batch-6bb85616-durchstich*.log`. [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) Nr. 3 a). |
| Verifier-Diff | `git diff --check 67d77395 6bb85616` endete mit Exit 0. Die Zuordnung der oben genannten Commits wurde gegen die Planbasis `84f0df43` geprüft. |

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| G-2 und G-3 · Schlüssel und Signatur | `AKP-CT-01` liest die X.509-SPKI-Kodierung für Ed25519 und P-256 zurück und prüft Signatur und Schlüssel anhand unabhängiger Kryptografie. Die Prüfungen trennen ASN.1-DER von rohem `r‖s` und enthalten gesonderte Gegenproben für fehlerhafte SPKI-Kodierung sowie eine andere Kurve. |
| G-6 · Verifikationsverdikt | `AVR-SC-02` verlangt `FINDINGS` bei einem alleinigen `NOTICE CHECKPOINT_OVERDUE`. `AVR-SC-01` und `AVR-SC-03` halten die Vergleichsverdikte sauber beziehungsweise nicht ausführbar. Der Katalog grenzt die Mutation am NOTICE-Fall von der fachlichen Bereichsprüfung ab. |
| G-8, G-9 und G-11 · Schlüsselsicht und Ordnung | `AKP-CT-04` hält Schlüsselstatus und Geltungsbereich fest. `AKP-CT-02` und `ISO-01` vergleichen die neutrale Reaktion für unbekannte und nur fremd bekannte Schlüssel. Ein `Error` an dieser Stelle ergibt `FAIL`. Der absichtlich injizierte Ausfall von `AKP-CT-03` bleibt ein Infrastrukturverdikt. `FLC-SC-08` verlangt die Sortierung der unterstützten Mandantenkennungen nach UTF-8 und den Installationsraum am Ende. |
| G-185-1 · Kennungen | Die 14 in §1 aufgelösten Fallkennungen zu Audit-Abfrage, Verifikation, Aufbewahrung und Issuer bleiben an den vorhandenen Verträgen auffindbar. Die Festlegung ordnet vorhandene Fälle zu. |
| Übernommene Audit-Feldformen | Die Draft-Prüfungen prüfen die Installationsabweisung, die Organisation und den kanonischen UUID-Text von `linkRef`, sowie die Quarantäne mit Laufgruppe und bekanntem Fehlercode oder Fallback. Quellenfreigabe, Bestandsaufnahme und Zieländerung prüfen unabhängig Referenzen, Vollberichtszähler und die zulässigen Zustände. Gegenproben prüfen unter anderem `account_of` als Organisationsart, verkürzte UUID, fehlende Nullzähler und einen Zustand ohne zugehörige Kennung. |
| Öffentliche Typen und Doku | `AuditOrganisationChange` führt `linkRef` als zusätzliches Feld. KDoc und Entwickleranleitung dokumentieren die Feldformen und die Grenzen der Audit-Fixtures. [Entwickleranleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |


Die Portvertragsfälle beobachten die Verdikte und Audit-Feldformen. Produktive Kodierung, Herkunft der
geschriebenen Werte, Transaktionskopplung sowie die Verwendung der Verdikte durch die CLI bleiben bei den
Produktions-Slices. Die Cursor- und Chain-Position ist Gegenstand von `slice-242`. Der bestehende JVM-Konstruktor
von `AuditOrganisationChange` bleibt über eine verborgene Überladung erreichbar. Die generierten JVM-Methoden
`copy` und `copy$default` haben durch `linkRef` geänderte Methodendeskriptoren. Der Release-ABI-Abgleich ist
eine eigene Prüfung nach `SPEC-079`.

## Verdikt

Die Lieferpunkte zu den Audit-Festlegungen einschließlich der Feldformen, der unabhängige Review und die
Pflichtläufe sind belegt.
Der Planner hält bei der Closure die Prüfgrenzen in §7, den Steering-Loop-Lerneintrag,
den Beobachtungsbeleg oder dessen Ausbleiben und die Risikoausgänge fest. Die Wellen-Closure prüft
die drei Paarungen.
