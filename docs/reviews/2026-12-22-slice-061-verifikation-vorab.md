# Verifikation slice-061 — DoD-Abgleich vor Closure

**Verifikationsart:** DoD- und Entscheidungs-Konformität, Plan-vs-Code-Abgleich durch frischen Kontext.

**Prüfstand:** `95d8b47f5` (Produkt), eingehend `282f3da86` aus main `2edfba701`, R9-Läufe im Abschluss.

**Datum:** 2026-12-22 · **Modell:** Codex · **Rolle:** Verifier.

**Eingang:** slice-061 §1–3, §5–6,
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), SPEC-004 j), SPEC-081, SPEC-253 Nr. 10 c),
SPEC-299 Nr. 6, SPEC-304 Nr. 1, SPEC-340, SPEC-386 Nr. 9 a), SPEC-402 Nr. 7, SPEC-406, SPEC-440, SPEC-441 Nr. 4 g)/9.
AGENTS.md, `.claude/agents/verifier.md` und v7.0.0 · `regelwerk/modul-11-verification.md`.
Gelesen wurden die unveränderlichen Commit-Dateien, die tatsächlichen Laufreports und die vorangegangenen
unabhängigen Review- und Nachschauberichte. Diese Rolle führt hier keine Produktmutation oder eigenen schweren Lauf aus.

## Konkrete Befunde im Vorabgleich

| ID | Kategorie | Befund | Quelle | Träger |
|---|---|---|---|---|
| V-1 | MEDIUM | Die produktive Einrichtung mit späterem gewöhnlichen Schreiben ist in §3 ausdrücklich zugesagt. Beide regulären Einrichtungsdurchstiche lesen nach bestätigter Installation und bei Wiederkehr nur den Bestand. `recordSetup` gefolgt von `unite` im gemeinsamen Vertrag ist getrennt von der tatsächlich ausgeführten externen Einrichtung. | slice-061 §3, SPEC-402 Nr. 7 b)/h)/j) | `StandCauseUpgradePostgresTest`, `StandCauseUpgradeIntegrationTest` |
| V-2 | MEDIUM | Die vollständige Entfernung der zugehörigen Träger ist zugesagt. Der gemeinsame typgebundene Löschfall beobachtet den Anker und der Zuweisungslage-Fall beide Enden; die Attribute und Kantenmengen im regulären Löschumfang werden dort nicht direkt beobachtet. Der ausdrücklich genannte Produktlöschdurchstich erfasst die Standträger-Tabelle noch nicht. | slice-061 §2/3, SPEC-441 Nr. 4 g)/9 | `StandCauseStoreContract.typedRemoval`, `ObjectDeletionCleanupDurchstichTest` |
| V-3 | MEDIUM | Der bestehende reguläre reine Verifikationsfall ohne geschuldetes Konto-Schreiben beobachtet Wert und Objektversion, die zugesagte unveränderte Standursachenmenge bleibt ohne direkte Beobachtung. | slice-061 §3, [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Nr. 4 | `KontoEigentumTest` |
| V-4 | MEDIUM | Die reguläre Zwei-Ausgaben-/Relationspfadprobe beobachtet die getrennten Mengen nach einer neuen Version und die einzelne Gleichwertprobe eine Ergebnisausgabe. Die ausdrücklich geplante direkte Beobachtung der vollständigen getrennten Ergebnismengen auch bei Gleichwertbestätigung fehlt. | slice-061 §3, [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Fitness Function | `RelationPathRecalculationTest`, `RecalculationRunnerClaimTest` |

Alle vier Befunde unmittelbar an Implementer/Parent übergeben. Die vorhandenen Liefergrenzen bleiben erhalten.

## DoD- und Entscheidungsabgleich

| Gegenstand | Tatsächlicher Code-/Prüfträger | Ausgang vor Korrektur/Closure |
|---|---|---|
| `StandCauseStore` in PG und Memory, Katalog/öffentliches Testkit | `StandCauseStore.kt`, `PostgresStandCauseStore`, `JdbcStandCauses`, `MemoryStandCauseStore`, `StandCauseStoreContract.run`, `tools/repo/ports/driven.tsv` | Tatsächliche gemeinsame Speicherung, Ersatzmenge, Vereinigung, Wiederkehr, Installation, Nebenläufigkeit, Rollback und begrenzte Tilgung nachgewiesen. |
| PERS-CT29 einschließlich Isolation und Teilvermerk | `MemoryContracts`, `PersistenzVertragsfaelleTest`, gemeinsame Fälle PERS-CT29, PERS-CT18, ISO-01/03. | Tatsächlich erzeugte R9-Memory- und PG-Berichte jeweils PASS, XML `PERS-CT-29 (Teil)`, JSON mit `ohne Link (315), Offers (561), Protection (563), Bestätigung (562)`. Korrekt abgegrenzt. PG-Lauf meldete den konkreten PASS-Stempel; gesamter R9-Integrationsausgang und finaler Wiederholungslauf nach den Korrekturen bleiben zu prüfen. |
| P1 vollständige benannte Speicherbindung | `Persistence.kt`, `StoredObjectWrite`, `PostgresStores`, `PostgresRegisteredObjectStore`, Memory-Adapter, `StandCauseStoreContract.creation/objectUpdate/rejectedObjectUpdates`, Dezimallistenintegration und Port-Unit-Fälle. | Reguläre geschriebenen Werte, vollständige gültige Eingabe und Nachzustand, Wertgleichheit (auch Dezimallisten), historische Version, Nachbar, Version/CAS und Rücklauf durch die tatsächlich ausgeführten Unit/PG-Adapterfälle abgedeckt. R2-Review H-1/M-1/M-2 gezielt geschlossen. |
| P2 Objektgleichwert und Versionsherkunft | `EngineObjectWriter`, `EngineObjectWriterTest.equalOrdinaryPropertyUnitesOnlyItsOwnStandWithoutVersion`, bisherige 545-Fälle, `RegistryObjectPortDurchstichTest`, `ObjectVersionProvenancePostgresTest`. | Normierte Schreibmenge und Ursprungsfortschreibung bei regulärem NO_EFFECT, Version und erhaltenem Nachbar im Unit-Satz geprüft. Bisherige Durchstiche tatsächlich an der Closure erneut ausführen. |
| Relation/Ruhe und Zuweisungslage | `PostgresRelationStore`, Memory-RelationStore, `ObjectRelationWriter`, `DormantRelationWriter`, `AssignmentGate`, `StandCauseStoreContract.relationWrites/assignmentRemoval`, `DormancyTest`, `AssignmentGateTest`, `ProzessHerkunftSpeicherTest`. | Reguläre Anlage/Entfernung, Ursprungsvereinigung und Rollback; tatsächlicher gebundener APPLIED-/NO_EFFECT-Zuweisungsweg samt unveränderter Fachwirkung und gespeicherter Standmenge durch die frühere gezielte Nachschau bestätigt. |
| Objekt-/Mandantenträgerentfernung | `JdbcStandCauses.removeObject/eraseTenant`, `MemoryStandCauseStore.removeObject/eraseTenant`, `RecordErasure.standCauses`, gemeinsamer Vertrag (typisiert, beide Zuweisungsenden, begrenzt, Isolation). | Normale Tilgung und typgebundene Löschung umgesetzt; V-2 hält die vollständige Beobachtung auch der Attribut-/Kantenmengenträger und des tatsächlich gebundenen Produktlöschdurchstichs offen. Worker für Mandantentilgung bleibt in 510. |
| P3 je Ergebnis gebundene Eingänge, Marker und Abschluss | `RecalculationPreparation`, `RelationExpressionReads`, `RecalculationRunner`, `RecalculationRightCheck`, `ObjectWriteBack`, `RelationPathRecalculationTest`, `RecalculationRunnerClaimTest`, `ObjectWriteBackTest`. | Tatsächliche Eingangs-/Kantenbeobachtungen, neue Version, separate Gleichwertschreibung, Vermerk/Ende, Retry, fortbestehender Marker mit anderer Ausgabe, CAS/Audit sowie per-Ausgabe-Fehlerbindung in den regulären Unitfällen. R9-Ausgabefehlerfall lief auf beiden JDKs grün. V-4 bleibt offen. Verwerfen/Bestätigen und Überholungsentscheidung ausdrücklich später 522/417/512/174. |
| P4 Konto-VERIFIED | `Accounts.write/verified`, `OrderProcessor`, `KontoTest`, `KontoEigentumTest`, `KeycloakDurchstichTest` mit H-1-Korrektur. | Tatsächliche Anlage, Nachführung, Gleichwert, entfernte optionale Position und erhaltener Nachbar an normaler gebundener Memory-Komposition. H-1 Legacy-Schreibumfang korrigiert, tatsächlicher PG-/Keycloak-Fachfall kompiliert und zur Closure geschuldet. V-3 bleibt als direkte No-Write-Standbeobachtung offen. |
| Einrichtung und Wiederkehr | `Referenzschema`, `StandCauseUpgrade` in `komposition/`, `PostgresStandCauseUpgrade`, `StandCauseUpgradeIntegrationTest`, `StandCauseUpgradePostgresTest`, tatsächliche Einrichtungs-/Katalog-/Layout-/Audit-/Rollback-Belege. | Setup der tatsächlichen historischen Typen und vorheriger Layouts, Bestandskennzeichnung, spätere neue Position, Wiederkehr, Transaktions-/Katalogbindung und gültiger Abbruch nach früherem Review und aktuellem PG-Test belegt. Audit-/Metrikbeobachtung der regulären Referenz-E2E geschuldet. V-1 hält den konkreten späteren normalen Fachschreiberbeleg offen. |
| Anwender-/Vertragsdoku | `docs/referenzanwendung/registry-text-upgrade.md`, `docs/user/betrieb-restore.md` (§Urhebermengen bei automatisierten Wirkungen), öffentliche Portsignaturen, Sensorbeschreibungen. | Folgen, Setup und Wartungsablauf dokumentiert. Tatsächlicher finaler Doku-/Signaturlauf mit den Closure-Änderungen zu bestätigen. |
| Tags/Matrix/Formen | R7 real 3035 Fälle/0 Befunde, 3531 Formen/0 Befunde je JDK, frühere gesonderte Formnachschauen zum konkreten Erasure-/Kompositionsdelta. | R7 vor Review-Korrekturen, erneuter tatsächlicher kompletter Lauf auf finalem Stand erforderlich. Keine ungeprüfte Formfortschreibung. |
| Review-/Closure-Pflichten | Frühere Basis-/Einrichtungs-/Relations-/Anlage-/Form-/Unit-/Kompositionsreviews samt gezielten Nachschauen und R2-Code-Review/Nachschau. | R2-Nachschau H-1/M-1/M-2 geschlossen. V-1–V-4 in diesem unabhängigen DoD-Abgleich, die finalen Sensor-/Closure-Ausgänge und deren Report bleiben offen. Closure-Notiz, Register, Risikoausgänge und Paarungen gehören in die Planner-Closure. |

## Tatsächlich gelesene Laufbelege bis R9

- R6 `make test`: `/tmp/061-r2-tests-r6.log`, Build erfolgreich, beide JDKs. Produktcommit `f4a32ce9a`.
- R7 `make integration-test`: `/tmp/061-r2-integration-r7.log`, fünf PASS-Einheiten. R7 `make contract-test` 596 PASS.
  R7 Matrix 3035/0, tatsächliche Formprüfung 3531/0 je JDK (`/tmp/061-r2-form-r7.log`). Diese Ausgaben liegen vor
  den isolierten Review-Korrekturen.
- R8 `make test`: `/tmp/061-r2-tests-r8.log`, tatsächlicher Erfolg 2m38s, beide JDKs, Korrekturcommit `95d8b47f5`.
  Die gezielte R2-Code-Nachschau bestätigt H-1/M-1/M-2.
- R9 `make test`: `/tmp/061-r2-tests-r9.log` erfolgreich 2m34s. Tatsächliche XMLs beider JDKs führen
  `ObjectWriteBackTest.standInputFailureBelongsOnlyToItsOwnWrittenOutput` und
  `RecalculationRunnerClaimTest.keepsAnUnchangedMarkerWhileAnotherResultIsWritten`.
- R9 `make contract-test`: `/tmp/061-r2-contract-r9.log` meldet 596 PASS, 0 FAIL. Die tatsächlich erzeugten XML-/JSON-
  Berichte des Memory- und PG-Vertrags tragen die oben genannten Teilvermerke und Basis-/ISO-Fälle. R9 PG-Protokoll
  meldet `integration-blf-persistence-postgresql-jdk21 ... PASS` mit Hash
  `173570bc92fc4a390cb8ce1e431d9c1d250e1f714a53d90071fb531f34ca58bd`.
  R9-Gesamtintegration lief beim Vorabgleich noch aus.

## Abgrenzung und weiteres Verfahren

Die DoD-Zeilen entsprechen den in §1 verabredeten Grenzen. Der produktive Prozesslesungs-/Wirkungsursprungsvertrag
und SEC-53 bleiben bei 566, die anderen Standarten und Bestätigung bei 315/561/563/562; der bestehende Teilbericht
bildet dies korrekt ab. Das vorläufige Ergebnis ist noch kein vollständiges PERS-CT29-PASS für alle Standarten.
Der neue verbindliche Portvertrag und seine tatsächlichen regulären Schreiber sind im Scope 061.

**Verdikt vor Closure:** tatsächliche Lieferbindung im geprüften Stand nachvollziehbar, V-1–V-4 sind konkrete
noch zu schließende Orakelbelege. Vollständiges Gate auf integriertem, finalem HEAD, tatsächliche gültige
Integrations-/Generatorstempel und die endgültige Matrix müssen vor Planner-Handoff vorliegen. Die regulären
seriellen E2E-Abnahmen werden gemäß vorhandener Closure-Regel auf dem Stand ausgeführt, der nach main geht.
Die Verifikation fährt diese Durchstiche nicht selbst. Risikoausgänge §6 (Mengenwachstum und Befundklasse) und
Closure-/Register-Nachweise sind in der Planner-Closure einzutragen. Kein DoD-Häkchen vor dem tatsächlichen Nachweis.
