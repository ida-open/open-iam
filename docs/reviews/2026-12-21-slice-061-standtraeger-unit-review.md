# Review: slice-061, Standträger-Unit- und Planfälle — 2026-12-21

**Rolle:** Reviewer · **Prüfstand:** `043297f48` · **Diff:** `8f6095eb4..043297f48`.
Gegenstand ist allein der neue reguläre Unit-Testumfang für Standträger, Einrichtungsplan und Legacy-Inventur.
Normen: SPEC-402 Nr. 7 h)/j), SPEC-441 Nr. 4 g), SPEC-256 Nr. 2 b), SPEC-299, SPEC-539 und AGENTS.md §3.6/§4.
Eingänge: der feste Diff, Version 12 des Reviewer-Skills und die tatsächlichen Protokolle
`/tmp/061-coverage-r12.log` und `/tmp/061-coverage-binding-r13.log`. Keine eigenen Läufe oder Änderungen.

## Fachlicher Aussagewert der neuen Fälle

| Testbereich | Beobachtetes Orakel |
|---|---|
| `JdbcStandCausesTest` · `Ersttraeger und Vereinigung binden die jeweiligen Positionsschluessel` | Tatsächlich erzeugte reguläre Kennungs-, Attribut- und Zuweisungsschlüssel und erwartete Urheber der Anlage bzw. Vereinigung. Explizite erwartete Schlüsseltexte, SQL-Aufträge, Parameterwerte und zurückgelesene Menge. |
| `Lesen ohne Traeger folgt Anlage und Einrichtungssatz` | Die Ersatzmenge folgt je Stand dem gelesenen Anker bzw. Typ-Einrichtungsstand. Die reguläre erste Vereinigung einer Kantenmenge erhält den gelesenen Altbestand und fügt die neuen Urheber hinzu. |
| `Einrichtung kennzeichnet Bestand und Wiederkehr laesst ihn unveraendert` | Tatsächlich angefragte Seitenanker, derselbe Tx/Mandant/Typ, markierter Kennungsträger, kanonischer Mitgliederstand und Wirkungslosigkeit bei wiederholter Einrichtung. |
| `Objektentfernung bindet den gelesenen Schluessel vor dem Loeschen` | Der konkrete reguläre JDBC-Auftrag bindet Typ, Kennung und Mandant an beide Objektbezüge. Die gelesene Schlüsselmenge wird vor dem Löschauftrag gesperrt. |
| `Begrenzte Tilgung gibt das Restlimit an die zweite Tabelle weiter` | Regulärer öffentlicher Standport, zwei gebundene JDBC-Löschaufträge, Restgrenze und Gesamtsumme. |
| `Katalog bindet die Tabellenmenge und den tatsaechlichen geordneten Inhalt` | Gelesene physische Tabellenmenge und gebundene Katalogauswahl, Digest über die tatsächlich gelieferten geordneten Zeilen und Freigabe des JDBC-Array-Parameters. |
| `Einrichter mit bestaetigtem Abschluss liest den gebundenen Erweiterungskatalog` | Regulärer Wiederkehrweg, vollständiger Abschlussbeleg, tatsächliche gebundene Erweiterungskataloglesung und Rückgabe 0 ohne erneute Einrichtung. |
| `StandCauseUpgradePlanTest` · `Modellprofil bindet Quelle Ziel und Erweiterung mit ihren wirklichen Inventaren` | Aus tatsächlich neutral abgeleitetem Modell- und Erweiterungsschema gebildeter Plan, geschlossene Mitgliedsmenge, Datei-/DDL-Digests, tatsächliche Aufrufe des externen Plan-Einstiegs und zurückgelesene Bindung beider Kataloge und der Erweiterung; Freigabe der Verbindungen und Array-Parameter. |
| `Legacyprofil liest die vollstaendige historische Positionen und Relationsinventur` | Die tatsächliche neutrale historische Layoutressource führt die vollständige Dreitypenmenge. Explizite unabhängige Sollmengen der historischen Positions- und Aliasnamen sowie Relationsarten je Typ und Setup-Version. |

Die sieben lokalen PostgreSQL-Unitfälle beobachten reguläre JDBC-Aufträge und die tatsächlichen öffentlichen
Standport-Aufrufe, wo sie sie beanspruchen. Das vorhandene Integrationstestniveau belegt weiterhin den realen
PostgreSQL-Zustand und seine Transaktionswirkung. Die beiden Referenzfälle prüfen reguläre tatsächlich gebundene
Plan-/Inventurwerte. Der neue Testumfang ergänzt damit substantielle neue 061-Vertragsgrenzen.

## Finding

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| T-1 | MEDIUM | Die neue Legacy-Layoutressource wird aus dem bestehenden neutralen Durchstich-Ressourcenverzeichnis für den Unit-Test kopiert. Der geltende exakte Referenz-Buildvertrag trägt den neuen Testressourceneintrag noch nicht und stimmt daher in der tatsächlich geprüften Buildform mit `referenzanwendung/build.gradle.kts` nicht überein. | SPEC-279, SPEC-081; AGENTS.md §3.6/§4, bestehende exakte Referenz-Buildform | `referenzanwendung/build.gradle.kts` · `include("recalculation-job-legacy.sql", "registry-text-v2.yaml", "stand-cause-legacy-layouts.yaml")`; `tools/repo/architecture-referenzanwendung.gradle.kts` · korrespondierende unveränderte Testresource-Deklaration | ja, `make architecture-check` | Tatsächliche Buildform und gebundene Sollform divergieren |

Die neue Ressource gehört fachlich zum regulären Unit-Test. Der konkrete vollständige Abgleich ihrer vorhandenen
Testressourcen-Bindung ist erforderlich. Die bestehende geschlossene Architekturregel gilt weiterhin. Der Befund
wurde Implementer und koordinierendem Agent unmittelbar übergeben.

## Negativbefunde und Laufbelege

- Kein Produkt-Hauptquelltext, keine Coverage-Schwelle oder JDBC-Ausnahme, kein Architektur-Regelwerk und kein
  Formprüfungsvertrag wurden im Diff geändert. Die Änderungen an `harness/README.md` und Sensorbeschreibung
  tragen den erweiterten normalen Unit-Fallumfang.
- R12 beobachtet tatsächliche Läufe der beiden neuen Unit-Testträger auf beiden JDKs (Zeilen 738–739 und
  770–771). Die gemessenen Zeilennenner sind unverändert, PostgreSQL steigt auf 2998/3903 (76,8 %), die
  Referenzanwendung auf 1309/1571 (83,3 %). Die bestehenden Untergrenzen 75 % bzw. 80 % werden erreicht.
  Alle 23 Module PASS (Zeilen 1553, 1571, 1582).
- R13, Zeile 774: 596 tatsächliche gemeinsame Vertragsfälle PASS. Zeilen 836–837: regulärer tatsächlicher
  PostgreSQL-Integrationslauf PASS mit dem eingecheckten Stempelhash
  `8b621095c97c2f14ea48b54d1c0343102a5a8936664d2f273b2410fe10487d3b`; DDL-Beleg gültig. Die Matrix meldet
  3030 Fälle mit Kennung und 0 Formbefunde (Zeile 1611).

**Verdikt:** Die fachlich substantiellen neun neuen Unit-Fälle und die tatsächlichen Coverage-/Integrationsbelege
sind bestätigt. T-1 betrifft die noch ausstehende konkrete Testressourcen-Buildbindung. Nach deren Nachführung
bleiben die reguläre Gesamtabnahme und die bestehenden Sensoren vollständig verbindlich.
