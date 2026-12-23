# Nachschau: slice-061, Einrichtungs-Kompositionswurzel — 2026-12-21

**Rolle:** Reviewer · **Prüfstand:** `8f6095eb4` · **Diff:** `0f31153b2..8f6095eb4`.
Gegenstand ist allein die Verlagerung der tatsächlichen Einrichtungs-Kompositionswurzel nach `komposition/`.
Normen: AGENTS.md §3.3, SPEC-402 Nr. 7 j), SPEC-441 Nr. 2, SPEC-222 Nr. 1 und der bestehende
Architektursensor einschließlich Audit-Schreiber-Grenze. Gelesen wurden nur die festen Commits und das
vorhandene Protokoll `/tmp/061-upgrade-composition-r10.log`. Eigene Läufe oder Änderungen fanden nicht statt.

## Konkreter Vergleich

| Gegenstand | Ergebnis |
|---|---|
| Reiner Move | `e1422e46f` ist ein R100-Rename von `StandCauseUpgrade.kt` in das Paketverzeichnis `komposition/`; kein Inhalt wurde in diesem Move-Commit verändert. |
| Zweiter Commit | Der Paketname und die Imports der Kompositionswurzel werden angepasst. Die beiden Typdefinitionen `StandCauseUpgradeProfile` und `StandCauseSetupType` stehen bytegleich in `StandCauseUpgradePlan.kt` im bisherigen Paket. |
| Ausführender Körper | Vom KDoc der ausführenden Kompositionswurzel bis zum Datei-Ende ist `StandCauseUpgrade` zwischen beiden Prüfständen bytegleich. Die gebundene Planlesung, UnitOfWork, Geltungsraum, DDL-Einrichter, Setup-Aufrufe, Audit in derselben Transaktion sowie Zählung nach bestätigtem Commit sind identisch. |
| Regulärer Einstieg | `Referenzschema.installStandCauses` hat den Import der neuen Kompositionswurzel. Der Aufruf und der tatsächliche CLI-Einstieg `stand-cause-upgrade` bleiben funktional identisch. Die vorhandenen Profile und Plan-/Setup-Typen werden unverändert verwendet. |
| Architektur- und Formregel | Die Kompositionswurzel liegt jetzt in der bestehenden `komposition/`-Zone für die Bindung der Audit-Adapter. Die geltenden Architektur- und Formregeln bleiben bytegleich. |

## Vorhandene Laufbelege

- Protokoll R10, Zeilen 550, 709, 759–760: Durchstichquellen übersetzt, tatsächlicher erfolgreicher Build und
  tatsächlich gelaufene Referenztests auf JDK 21 und 25. Die auf `8f6095eb4` eingetragenen Teststempel tragen
  dieselben beobachteten Hashes und PASS.
- Zeilen 1525–1528: 596 gemeinsame Vertragsfälle PASS, 0 FAIL, zwei gültige übernommene DDL-/PG-
  Integrationsbelege. Der Lauf verwendet weiterhin die bestehenden Architekturprüfungen, die
  Architektur-Fixture-Prüfung ist als PASS beobachtet; das Protokoll enthält nach der Verlagerung keinen
  Architektur-Befund.
- Zeilen 2400–2401: Je gepinntem JDK 3531 tatsächlich geprüfte Quell- und JVM-Formen, 0 Befunde.
  Zeile 2413: Dokumentationsprüfung ohne Befund.

**Verdikt:** Die Kompositionskorrektur ist fachlich und technisch bestätigt. Die Routine und ihre tatsächliche
Transaktions-, Audit-, DDL- und Telemetriebindung sind erhalten. Die regulären Closure-Läufe bleiben Bestandteil
der Gesamtabnahme. Kein neuer Befund am geprüften Move-Diff.
