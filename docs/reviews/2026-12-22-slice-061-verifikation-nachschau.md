# Verifikation slice-061 — gezielte DoD-Nachschau

**Verifikationsart:** DoD- und Entscheidungs-Konformität, gezielte Nachschau V-1 bis V-4.

**Prüfstand:** `3d2571db4`, Diff `2c47ef128..3d2571db4`, Produktstand `95d8b47f5` unverändert.
Hauptzweig `2edfba701` ist über `282f3da86` integriert.

**Datum:** 2026-12-22 · **Modell:** Codex · **Rolle:** Verifier.

**Eingang:** [DoD-Vorabgleich](2026-12-22-slice-061-verifikation-vorab.md),
[R2-Code-Nachschau](2026-12-22-slice-061-r2-code-nachschau.md), slice-061 §1–3 und §5–6,
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), SPEC-004 j), SPEC-081, SPEC-253 Nr. 10 c),
SPEC-299 Nr. 6, SPEC-304 Nr. 1, SPEC-340, SPEC-386 Nr. 9 a), SPEC-402 Nr. 7, SPEC-406, SPEC-440, SPEC-441 Nr. 4 g)/9.
AGENTS.md, `.claude/agents/verifier.md` und v7.0.0 · `regelwerk/modul-11-verification.md`.
Gelesen wurden die unveränderlichen Commit-Dateien und die tatsächlich erzeugten Reports. Keine eigene
Produktänderung, Mutation oder Ausführung eines Durchstichs in der Verifikation.

## Gezielte Nachschau

| Befund | Ausgang | Tatsächlicher Orakelträger und Stand |
|---|---|---|
| V-1 | Orakel vollständig, E2E zur Closure | `StandCauseUpgradePostgresTest` führt nach bestätigtem produktivem Einrichtungscommit einen gewöhnlichen Update am tatsächlich installierten PostgreSQL-Store aus. Der Fall beobachtet die neue Version und Historie, die Vereinigung der geänderten Position mit der erhaltenen Unbekannt-Kennzeichnung, den unveränderten Nachbarn und Anker. Wiederkehr prüft denselben geschriebenen Bestand, genau ein CAUSES_UNKNOWN-Audit und einmalige Telemetrie. R10 hat den vollständigen Durchstichquellsatz kompiliert. |
| V-2 | Adapterbeleg PASS, E2E zur Closure | `StandCauseStoreContract.typedRemoval` prüft neben dem Anker tatsächlich vorhandene Attribut- und Kantenmengenträger, entfernt den ganzen eigenen Bestand und hält das typisierte Nachbarobjekt, dessen Historie und Träger. Beide Adapter führen denselben erweiterten Vertragsfall aus. Der normale `ObjectDeletionCleanupDurchstichTest` beobachtet vor der Löschung vorhandene Standträger, danach ausschließlich den verbleibenden Bestand samt unveränderten Nachbarzeilen und die vollständige Entfernung beider Objekte am Ende. Die bisherigen Rollback-/Replay-Orakel umfassen die neue Tabelle im regulären Snapshot. R10 hat den Durchstichquellsatz kompiliert. |
| V-3 | geschlossen | `KontoEigentumTest` liest vor/nach der regulären reinen Verifikation ohne Kontoschreibung die Anker- und Attributstände. Die zuvor tatsächlich gespeicherten Standmengen tragen OPERATION; der gewöhnliche verifizierte Auftrag trägt davon getrennte COMMAND-Ursachen. Das Orakel überprüft deren exakte unveränderte Menge und die unveränderte Objektversion. Der getrennte SEC-103 h)-Fall der verlangten Gleichwertschreibung bleibt bestehen. Der erweiterte Fall ist auf beiden JDKs tatsächlich gelaufen und grün. |
| V-4 | geschlossen | `RelationPathRecalculationTest` liest vollständige CauseSets nach neuer Version für jede Ausgabe, mit nicht gewähltem Zweig und tatsächlich leerer Kantenmenge. Eine nachfolgende reguläre Bestätigungsberechnung mit getrennt fortgeschriebenen Eingangs- und Kantenmengen prüft beide gespeicherten Ergebnisursachen unabhängig, die unveränderte Version, vollständige Historie, unveränderte Ereignisse und COMPLETED. Ein anderes Objekt bleibt hinsichtlich seiner Ergebnisstandmenge unverändert. Der erweiterte Fachfall ist auf beiden JDKs tatsächlich gelaufen und grün. |

## Aktualisierte reale Laufbelege

- `/tmp/061-r2-tests-r10.log`: Zeile 753 `BUILD SUCCESSFUL in 2m 37s`. Die tatsächlichen Tests beider JDKs
  führen die gezielt ergänzten Fälle `RelationPathRecalculationTest` und `KontoEigentumTest`. Die sechs
  tatsächlich gelaufenen Profilstempel `test-blf-testing-jdk21/25`, `test-open-iam-provisioning-jdk21/25` und
  `test-referenzanwendung-jdk21/25` stimmen bytegenau hinsichtlich Einheit, Hash und PASS mit `3d2571db4` überein.
- `/tmp/061-r2-contract-r10.log`, Zeile 763: 596 PASS, 0 FAIL. Die tatsächlich erzeugten Memory- und
  PostgreSQL-Berichte nennen `memory.stand-cause-store` bzw. `postgresql.stand-cause-store`, PERS-CT29
  mit `PASS` und Teilvermerk `ohne Link (315), Offers (561), Protection (563), Bestätigung (562)`.
  Die XMLs führen `PERS-CT-29 (Teil)`, daneben PERS-CT-18 und ISO-01/03. Die vier Folgeanteile bleiben zugeordnet.
- `/tmp/061-r2-integration-r10.log`: Zeilen 1–2, 58, 119 und 193–194 melden fünf PASS-Einheiten, einschließlich
  tatsächlich gelaufener PostgreSQL-Integration. Ihr Hash
  `1aeffe8b9f8fdf51da9c5c65e2372d5d16c303faeee8e39ee3e00dd48b343a2c`
  stimmt mit dem im festen Commit gespeicherten Integrationsstempel überein. Damit lief auch V-2 im tatsächlich
  gemeinsamen PostgreSQL-Vertrag, nicht nur in Memory.
- `/tmp/061-r2-matrix-r10.log`, Zeile 763: 3040 Fälle mit Kennung, 0 Formbefunde. Die erzeugte Matrix ist
  nach Integration des Hauptstands in `3d2571db4` gespeichert.
- `/tmp/061-r2-form-r10.log`, Zeilen 109–110: tatsächliche vollständige Formprüfung an beiden gepinnten JDKs
  mit jeweils 3531 Formen und 0 Befunden. Die zuvor unabhängig festgestellte Formmenge bleibt unverändert.
- `/tmp/061-r2-docs-r10.log`: 3372 geprüfte Dateien, 0 Befunde. Die Sensorbeschreibungen halten die in V-1–V-4
  tatsächlich ergänzten regulären Testaussagen. Der Arbeitsbaum war auf dem gemeldeten Stand sauber.

## Verdikt vor serieller Closure-E2E

V-1 bis V-4 sind auf Ebene der konkret gebauten Orakel geschlossen. Die zugrunde liegenden Produktbindungen
und alle weiteren DoD-Zuordnungen aus dem Vorabgleich bleiben bestätigt. V-1 und V-2 besitzen vollständige
gewöhnliche Produktdurchstich-Orakel, deren Ausführung entsprechend der Repository-Regel an der Closure erfolgt.
Dasselbe gilt für den mit H-1 korrigierten Legacy-PG-VERIFIED-Durchstich.

Der volle abschließende `make gates`-Lauf und der gültige `make stempel-check`-Beleg auf dem finalen integrierten
Stand bleiben vor der Closure festzuhalten. Die Planner-Closure trägt anschließend die tatsächlich erfolgreichen
seriellen `make e2e-embedded` und `make keycloak-e2e-embedded` auf dem Stand, der nach main geht, einschließlich
V-1, V-2 und H-1. Keine vorweggenommenen Test- oder Gate-Ergebnisse. Die Closure-Notiz, Risikoausgänge nach §6,
Registerfortschreibung und Paarungen gehören in die Planner-Closure.

**Offene fachliche Nachschaubefunde:** 0. Die noch ausstehenden tatsächlichen Closure-Sensoren sind Voraussetzungen
für den vollständigen Liefernachweis und den Lebenszyklusübergang.
