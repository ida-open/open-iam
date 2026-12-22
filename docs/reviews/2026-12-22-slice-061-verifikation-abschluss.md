# Verifikation slice-061 — Abschlussbelege

**Verifikationsart:** Abschließende DoD- und Entscheidungs-Konformität nach den regulären Closure-Läufen.

**Prüfstand:** `872cda42b25d0c34f56bfd7a69087b205b88bd3b`, Arbeitsbaum sauber.
Gepushter Hauptzweig `2edfba701` ist über `282f3da86` integriert.

**Datum:** 2026-12-22 · **Modell:** Codex · **Rolle:** Verifier.

**Eingang:** [DoD-Vorabgleich](2026-12-22-slice-061-verifikation-vorab.md),
[gezielte DoD-Nachschau](2026-12-22-slice-061-verifikation-nachschau.md),
[R2-Code-Nachschau](2026-12-22-slice-061-r2-code-nachschau.md),
[E2E-Korrekturreview](2026-12-22-slice-061-e2e-korrektur-review.md),
[E2E-Zielprüfung R15](2026-12-22-slice-061-e2e-zielpruefung-r15.md),
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), SPEC-402 Nr. 7, SPEC-441 Nr. 4 g)/9.
AGENTS.md, `.claude/agents/verifier.md` und v7.0.0 · `regelwerk/modul-11-verification.md`.
Gelesen wurden feste Commit-Dateien, tatsächlich erzeugte Laufberichte, Zeitdateien und JUnit-Ergebnisse.
Die Verifikation hat keine Produktänderungen oder eigenen schweren Läufe ausgeführt.

## Tatsächlich gebundene Abschlussbelege

`git rev-parse HEAD`, der Inhalt von `.harness/state/gates-passed.head`,
`/tmp/061-closure-e2e-head.txt` und alle drei tatsächlichen E2E-Laufnachweise ergeben denselben vollständigen
Commit. `git status --porcelain` war leer. Die drei `lauf.tsv`-Dateien unter `build/e2e/embedded/` melden
jeweils `sauber ja`, `gradle-9.9.3-bin`, Exit 0, und denselben Artefaktdigest:
`sha256:2c96383af7a9ab373ea9f5d4fd538894f16d9b09842179be2ac7b53391488f61`.

| Target / tatsächliche Einheit | Suites | Fälle | PASS | FAIL | ERROR | Skip | JUnit-Zeit (s) | Run-ID |
|---|---:|---:|---:|---:|---:|---:|---:|---|
| `make e2e-embedded`, `durchstichTest` | 48 | 209 | 209 | 0 | 0 | 0 | 480,162 | openiam-durchstich-698173-17004 |
| `make keycloak-e2e-embedded`, `keycloakTest` | 1 | 14 | 14 | 0 | 0 | 0 | 24,343 | openiam-keycloak-817309-29207 |
| `make keycloak-e2e-embedded`, `ganzerWegTest` | 1 | 1 | 1 | 0 | 0 | 0 | 8,081 | openiam-keycloak-836088-31792 |
| Summe | 50 | 224 | 224 | 0 | 0 | 0 | 512,586 | |

Die unabhängige Summierung aller tatsächlichen JUnit-`testsuite`-Köpfe ergab diese Werte.
`/tmp/061-closure-e2e-embedded.log` und `/tmp/061-closure-keycloak-e2e-embedded.log` enden mit
`BUILD SUCCESSFUL`. `/tmp/061-closure-e2e-duration.tsv` meldet beide Target-Wrapper mit Exit 0:

| Target | Beginn Epoch | Ende Epoch | Wandzeit (s) | Exit |
|---|---:|---:|---:|---:|
| e2e-embedded | 1797917970 | 1797918503 | 533 | 0 |
| keycloak-e2e-embedded | 1797918503 | 1797918667 | 164 | 0 |

Die unmittelbar anschließenden Intervalle belegen die serielle Ausführung. Die erfolgreiche gemeinsame
Abnahme dauerte 697 s. Die JUnit-Summe erfasst die Testlaufzeiten innerhalb der drei Umgebungen.

## Frühere rote Läufe und ihre abgeschlossene Nachprüfung

| Stand | Fälle | PASS | FAIL | ERROR / Skip | Wandzeit (s) | Target-Exit |
|---|---:|---:|---:|---|---:|---:|
| `ab254a46c`, R11 Embedded | 206 | 188 | 18 | 0 / 0 | 561 | 2 |
| `3027edee8`, R14 Embedded | 209 | 207 | 2 | 0 / 0 | 526 | 2 |
| `872cda42b`, R15 Embedded | 209 | 209 | 0 | 0 / 0 | 533 | 0 |

Tatsächliche Quellen der beiden früheren Serien sind die gesicherten `lauf.tsv`, Zeitdateien, Logs und JUnit-
Dateien in `/tmp/061-closure-e2e-r11-fail` und `/tmp/061-closure-e2e-r14-fail`; Suite-Köpfe unabhängig aufsummiert.
Die Wrapper meldeten Exit 2, die zugehörigen einzelnen Durchstich-Laufnachweise Exit 1. Die kumulierte Embedded-
Wandzeit beträgt 1620 s, mit der erfolgreichen seriellen Keycloak-Abnahme insgesamt 1784 s.
Die Korrekturen nach R11 und R14 sowie die Testbilanzverschiebung sind durch die oben verlinkten unabhängigen
zielgerichteten Reviews nachvollziehbar. Diese dokumentieren keine offenen Findings und bestätigen die
Erhaltung der zuvor geschuldeten Orakel. Der Vergleich der Produktdateien seit `95d8b47f5` zeigt keine
Änderung der produktiven Hauptquellen. Die einzige Änderung unter `src/main` liegt im Testkit-Vertragsbestand
`StandCauseStoreContract.kt` und ergänzt den gemeinsam ausgeführten Tilgungsbeleg.
Der tatsächliche R15-Lauf zeigt die vollständige Abnahme inklusive der beiden R14-Restfälle.

## DoD-Nachschau anhand konkreter regulärer E2E-Ergebnisse

| Prüfabschnitt | Tatsächlich beobachtete Suite am finalen Stand | Ausgang |
|---|---|---|
| V-1 Einrichtung, spätere gewöhnliche Objektfortschreibung, Stand, Audit, Wiederkehr | `StandCauseUpgradePostgresTest` 2/2 PASS | geschlossen |
| V-2 vollständige Objektträgerentfernung, erhaltener Bestand | `ObjectDeletionCleanupDurchstichTest` 1/1 PASS, gemeinsame Adapter-Fälle PASS | geschlossen |
| V-3 reine Verifikation ohne Standfortschreibung, V-4 getrennte Standmengen auch bei Gleichwertbestätigung | beide JDK-Tests und gemeinsamer DoD-Nachschau-Bericht am festen Prüfstand, tatsächliche R15-/Gate-Unit-Belege | geschlossen |
| H-1 reguläre Konto-Nachführung im Legacy-Profil | `KeycloakDurchstichTest` 14/14 PASS, neuer Fachfall `verifiziertes Ziel schreibt ein vorhandenes historisches Legacy-Konto nach()` PASS | geschlossen |
| R14-Restfälle | `MutationRightsBackgroundPostgresTest` 7/7 PASS, `RegistryLegacyDurchstichTest` 1/1 PASS | geschlossen |
| Vorbestehender Standwahl-/Worker-/Rechts-/Kompositionsnachweis | `ProzessStandwahlPostgresTest` 10/10 PASS, `ProzessRechtePostgresTest` 7/7 PASS, `ModelRecalculationPostgresTest` 9/9 PASS, gesamte Embedded-Suite und `ganzerWegTest` PASS | erhalten und ausgeführt |

## Abschluss der gesamten DoD-Zuordnung

Die übrige Zuordnung des [DoD-Vorabgleichs](2026-12-22-slice-061-verifikation-vorab.md) und der
[Nachschau](2026-12-22-slice-061-verifikation-nachschau.md) bleibt durch den finalen Produkt- und Teststand bestätigt:
StandCauseStore in beiden Adaptern, geschlossene öffentliche Katalog-/Testkitbindung, P1–P4 gemäß freigegebener
Schreibmengennorm, normale Objekt-/Relations-/Zuweisungs-/Ruhe- und Kontofortschreibung, tatsächliche
Objekt-/Mandantenträgerentfernung samt Rollback, Isolation, tatsächliche Einrichtung, Audit und dokumentierte
Anwenderfolgen. Die tatsächliche erneute Abnahme schließt die zuvor noch ausstehenden Durchstich-Orakel.

Unabhängig gelesen wurden die tatsächlichen Laufreports und das gültige Gates-HEAD. `/tmp/061-r2-final-gates.log`
meldet 596 Vertragsfälle PASS/0 FAIL, 23 Module ohne Unterschreitung, 3531 geprüfte Formen/0 Befunde je JDK,
0 SOLID FAIL, 0 Dokumentationsbefunde, `stempel-check: Selbstprobe und Stempel gueltig`. Der aufgezeichnete
PASS-Stempel stimmt mit dem konkreten HEAD überein. R15 meldet fünf gültige Integrationseinheiten, mit dem
PG-Einheitenhash `1aeffe8b9f8fdf51da9c5c65e2372d5d16c303faeee8e39ee3e00dd48b343a2c`
im festen Commit. Die tatsächliche erzeugte Matrix enthält 3043 markierte Fälle, 0 Formbefunde.
Die realen Memory-/PostgreSQL-Berichte führen `PERS-CT-29 (Teil)` als PASS und den exakten Teilvermerk
`ohne Link (315), Offers (561), Protection (563), Bestätigung (562)`; PERS-CT-18 und ISO-01/03 sind ebenfalls
im gemeinsamen normalen Vertragsbestand bestanden. Der vollständige PERS-CT29-Nachweis aller Standarten bleibt
entsprechend der bewussten Slice-Zuordnung offen, ohne die Lieferpunkte dieses Slice einzuschränken.
Die Prozesslesung und ihre vollständige Wirkungsursprungsbindung liegen weiterhin bei 566, die ausdrücklich
zugeordneten Bestands- und Folgepfade bleiben in den jeweiligen Folgeslices.

## Verdikt

**0 offene fachliche Verifikationsbefunde.** Die tatsächliche DoD-Lieferung ist einschließlich beider serieller
Closure-E2E-Targets auf dem festen sauberen HEAD bestätigt. Der Planner kann Closure-Notiz, Risikoausgänge nach
§6, Beobachtungs-Register, Paarungen und den reinen Lifecycle-Move abschließen. Report- und reine
Dokumentationsänderungen nach dem Prüfstand werden durch den vollständigen Gate-Lauf auf exakt dem schließlich
zu pushenden HEAD gedeckt. Der Produkt-E2E-Beleg ist auf dem oben genannten tatsächlichen Stand eingefroren.
