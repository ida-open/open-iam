# Verifikation: slice-564 — Test-Fixtures-Kante — 2026-12-21

**Review-Art:** Verifikation des begrenzten Nachzugs gegen Plan, DoD und Entscheidungen (Modul 11).

**Gegenstand:** Norm `6469ae6a9`, Plan `cd26ba53c`, Architekturstand `1c1297f6c`, Planformkorrektur `08a6b7104`.
Korrigierter Prüfstand `09f8d217a0fc01528af58de246f8c2f5f7d2b10f`.

**Rolle:** Verifier (`.claude/agents/verifier.md`) · **Modell:** GPT-6.2-sol · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- `slice-564` §3, Nacharbeit zur Test-Fixtures-Kante nach dem normativen Abgleich.
- [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) Nr. 1–3 und Fitness Function.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- SPEC-061, SPEC-076, SPEC-082 (`ARCH-NEG-33`), SPEC-107, SPEC-110, SPEC-513 Anm. 6 Nr. 3,
  SPEC-542 Anm. 10 Nr. 1; [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- [Ursprünglicher Testkanten-Review](2026-12-21-slice-564-testkante-review.md) und
  [Nachschau](2026-12-21-slice-564-testkante-nachschau.md).
- [Bisherige Verifikation mit V-1](2026-12-21-slice-564-verifikation.md).
- `AGENTS.md` (Hard Rules)

---

## DoD- und Entscheidungskonformität des Nachzugs

| Zusage | Nachweis am Architekturstand `1c1297f6c` |
|---|---|
| Spezifische Referenz-Sollform | Inhalt des vorhandenen Buildskripts und seiner neuen Sollform bytegleich. |
| Test-Fixtures-Kante | Die zusätzliche Kante steht in der vorgesehenen Testkonfiguration. |
| Architektur-Sensor | Regulärer Lauf enthält 0 Befunde. |
| B41 | Isolierte Formprobe mit erwarteter Meldung `shape-differs` an Z. 16. |
| Testklassenpfad | Tatsächliche Test-Worker beider JDKs führen die Test-Fixtures. |
| Produktions-/Messbindung | Buildskript unverändert, Messklassenpfade des vorhandenen Laufs erhalten. |
| Speicherprobe | Drei ausgeführte Fälle je JDK, 0 Fehler und 0 übersprungene Fälle. |
| Verträge und Integration | 589 Vertragsfälle PASS, fünf Integrationseinheiten PASS. |
| Abdeckung | 2873 gekennzeichnete Fälle, 592 Festlegungen ohne Nachweis, 0 Formbefunde. |

Das unveränderte `referenzanwendung/build.gradle.kts` und `tools/repo/architecture-referenzanwendung.gradle.kts`
haben den identischen SHA-256 `6f53327eb2be8703831af4d5187cadeff8a9b531ac81926d2d8ca738ed645461`.
Die genaue Referenz-Sollform ist als zusätzliche Regelquelle in `.a-check.yml` und in
`tools/repo/stempel.sh` für die Architektur-Fixtures gebunden. Die übrigen Modulregeln und der Build des
Slice enthalten weiterhin ihre Archiv-, Governance- und Mess-Erweiterungen.
Die Formprobe im isolierten B41-Beispiel und der reguläre Architektur-Check belegen gemeinsam
die Wirksamkeit der zusätzlichen Sollformregel. Das Fixture-Skript hält den einzelnen vorgesehenen Diff
gegen die Sollform. Der Architektur-Fixture-Stempel stimmt mit dem tatsächlichen PASS-Lauf überein.

Die Test-Worker-Klassenpfadbelege vom 21. Dezember enthalten Test- und Hauptausgaben der Referenzanwendung
sowie `blf-testing-test-fixtures.jar`. Der Durchstich erbt die Testkonfiguration. Messung und Messhilfe
erben die produktive Konfiguration; die Messhilfe hat ihre bisherige Hauptartefaktbindung. Die bestehende
Messklassenpfadauflösung vom 20. Dezember führt keine Test-Fixtures. Die Build-Datei blieb beim Nachzug
unverändert. Eine neue Haupt- oder Messklassenpfadauflösung ist damit nicht behauptet.

Die tatsächlichen Laufbelege liegen in `/tmp/564-0140-belege.StCn47`. Beide JUnit-XMLs
von `ProvisioningModuleStartTest` weisen je drei Fälle ohne Fehler oder Skip aus. Die protokollierten
PASS-Hashes für Referenz-Unit, Architektur-Fixture sowie beide Generator- und drei Integrationseinheiten
stimmen mit `1c1297f6c` überein. Das Vertragsprotokoll nennt 437 BLF- und 152 IAM-Vertragsfälle PASS.
Die Matrix weist dieselben 2873 Fälle mit Kennung aus, weil kein fachlicher Testfall im Nachzug hinzugekommen ist.

## Befunde der Verifikation

**N-V1 · HIGH · Gebundenes Double ohne vorhandenen Vertragsbeleg.** Auf `08a6b7104` verwendet
`ProvisioningModuleStartTest.kt` mit `Clock { now }` (Z. 72) und einem eigenen `SecretProvider` (Z. 102)
zwei separat erstellte Doubles für Ports, deren vertraglich geprüfte In-Memory-Adapter existieren.
Der vorhandene `MemoryContracts`-Lauf belegt die dort gebundenen Doubles. Die Zusage des Nachzugsplans und
Nr. 1 der angenommenen Architekturentscheidung erfordern diese Vertragstreue auch für die konkrete Probe.

**Behebung auf `09f8d217a`:** Geprüfter Commitdiff bindet `MemoryClock` mit demselben festen Zeitpunkt
und `MemorySecrets` mit einem transparenten Aufrufzähler. Der Observer reicht Anfragen unverändert an den
vertragsgeprüften Provider weiter. `@AfterEach` verlangt null tatsächlich beobachtete Auflösungen und
erhält damit die Zusage, dass die Speicherprobe keinen Zugriff auf Zielgeheimnisse ausführt.
Es werden keine Geheimnisse in den Test eingebracht. Die fachlichen Assertions sind unverändert.
Die sieben übrigen geänderten Dateien des Korrekturcommits sind reguläre Stempel und Abdeckungsbelege.
Die beiden neuen JUnit-Berichte zeigen je drei PASS ohne Fehler oder Skip (JDK 21 08:10:08 UTC,
JDK 25 08:10:12 UTC). Ihre Stempel stimmen mit den tatsächlichen PASS-Hashes im Korrekturlauf überein.
Die erneuerten tatsächlichen Test-Worker-Klassenpfade führen weiterhin die Test-Fixtures des Testkits.
`make spec-abdeckung` meldet erneut 2873/592/0. N-V1 ist im korrigierten Teststand behoben.

Die übrigen im Plan benannten Speicher- und Archivbindungen sind den vorhandenen `MemoryContracts`
und `PseudonymContracts` zugeordnet. Die produktiven Modul- und Archivteilnehmer bleiben gebunden.
Die Nachschau des früheren F-1 bestätigt den Architekturteil und den rein formalen Planumbruch `08a6b7104`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 (behoben) |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Gebundenes Double ohne vorhandenen Vertragsbeleg

## Verdikt

Der Schlusslauf `make -j1 gates` auf `09f8d217a0fc01528af58de246f8c2f5f7d2b10f` endete mit Exit 0.
Der vom Lauf geschriebene HEAD-Marker stimmt mit dem tatsächlich ausgecheckten Commit überein.
Der Arbeitsbaum war bei der Prüfung sauber. Matrix-Selbstprobe 75/118 und Berichts-Selbstprobe
60/76 meldeten PASS. Die Stempelprüfung meldete gültige Selbstprobe und Stempel. Die 20 Prüfsummen
des Belegarchivs stimmen überein. Das Protokoll des vorangegangenen, zur Portkorrektur kontrolliert
abgebrochenen Gate-Laufs auf `08a6b7104` dokumentiert Exit 143; der Erfolg beruht auf dem Schlusslauf.

**Verdikt:** F-1 (Test-Fixtures-Kante) aus der Nachschau ist behoben. Der neue Befund N-V1 ist behoben.
Im geprüften Umfang sind keine weiteren Befunde offen. V-1 der ursprünglichen Verifikation und die
regulären Closure-E2Es sind weiterhin offen. Die unabhängige Prüfung hat die tatsächlichen Laufbelege
und den committeten Stand gelesen. Eigene Testläufe oder Änderungen am Repository erfolgten nicht.
