# Review-Report: slice-545 — Invariantenprüfung vom 2026-12-21

**Review-Art:** Code, statischer Abgleich ergänzender defensiver Belege gegen Plan und Konventionen.

**Gegenstand:** `c539136bc149adffd135639913a05eab0a3b8811` auf `slice-545`, sauber.
Der Vergleich der existierenden E2E-Belege bezieht sich auf `2e1f4b794`.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** gpt-6.2-sol · **Datum:** 2026-12-21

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

- slice-545 §2 Lieferpunkt 3 und §3, SPEC-401 Nr. 4 h), SPEC-441 Nr. 4 f).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- `AGENTS.md` (Hard Rules)
- [Verifikation F-1](2026-12-20-slice-545-verifikation.md),
  [Nachverifikation der regulären Rollenvergabe](2026-12-20-slice-545-rollenvergabe-nachverifikation.md).

---

## Findings

Keine neuen Codebefunde im geprüften Bereich. Die beiden ergänzenden Belege zur Schutz- und Herkunftsinvariante
wurden im frischen Kontext mit den maßgeblichen Stellen und den vorhandenen Testergebnissen verglichen.

## Bedingte Schutzgarantie

Die Beschreibung der Schutzentscheidung vor der Rollenwirkung und der Bindung von geprüftem Eingang und
persistierter Wirkung an dieselbe Transaktion stimmt mit `AssignmentGate.kt`, `AssignmentPeople.kt`,
`RecordPrincipalIdentity.kt`, `ProcessKernel.kt` und der produktiven Komposition überein. Die Beschreibung der
Herkunftsbelege in `ProcessStepEvaluation.kt`, `ProcessFieldEvidence.kt`, `EngineObjectWriter.kt`,
`ProcessHistoricalWrite.kt`, `ProcessVersionHistory.kt` und `ProcessStandwahl.kt` ist im betrachteten Umfang
nachvollziehbar. Sie ergibt eine kompositionale Invariante unter der Voraussetzung vollständiger und zutreffender
Herkunft sowie vertragstreuer Adapter. Die semantische Vollständigkeit des Eingangs bleibt eine eigenständige
Beweisobligation.

## Laufbelegzuordnung

Der archivierte `durchstichTest/lauf.tsv` nennt `e2e-embedded`, den sauberen Stand
`2e1f4b794c29be9cc610f596c77c2c58d2c5a469`, die Run-ID `openiam-durchstich-533667-27889` und Exit 0.
Die im Verifikationsverlauf erhaltenen JUnit-Berichte wurden erneut gelesen.

| Suite (JUnit-XML des bezeichneten Namens) | Ergebnis | Belegquelle |
|---|---|---|
| `ProzessRechtePostgresTest` | 6/6 PASS | `durchstichTest/junit/`, archiviert zu `2e1f4b794` |
| `ObjectVersionProvenancePostgresTest` | 4/4 PASS | `durchstichTest/junit/`, archiviert zu `2e1f4b794` |
| `ProzessStandwahlPostgresTest` | 9/9 PASS | `durchstichTest/junit/`, archiviert zu `2e1f4b794` |
| `ProcessOwnWritesTest` | je 9/9 PASS | `blf-process`, `test` und `testJdk25` |
| `ObjectVersionProvenanceIntegrationTest` | 3/3 PASS | `blf-persistence-postgresql`, `integrationTest` |

Alle aufgeführten XML-Berichte weisen null Fehler, Fehlschläge und Auslassungen aus. Für die Unit- und
Integrationsberichte gelten die ursprünglichen Laufstände gemäß der vorangegangenen Verifikation. Die lokale
Dateiablage belegt die erneute Sichtung dieser Berichte. Ein Lauf auf `c539136bc` fand durch dieses Review nicht
statt. Die geprüften und oben benannten Produktionsdateien sind gegenüber `2e1f4b794` inhaltlich unverändert.
Der übrige Produktionsdiff betrifft auch `ModelPath.kt`, `ModelRelations.kt` und `ChainedAuditWriter.kt`.
Die archivierten E2E-Ergebnisse bleiben ihrem ursprünglichen Laufstand zugeordnet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `open-iam-access`, `open-iam-identity` | Schutzentscheidung und Transaktionsbindung geprüft, ohne Befund. |
| `blf-process`, `blf-engine` | Herkunftsinvariante im betrachteten Umfang geprüft, ohne Befund. |
| Referenzkomposition und PostgreSQL-Laufbelege | Quellstellen und Standzuordnung geprüft, ohne Befund. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Der bereits dokumentierte Verifikationsbefund F-1 bleibt offen.

## Verdikt

**Merge-blockierend:** ja, aufgrund des ausstehenden F-1 aus der Verifikation. Die ergänzenden Belege stützen
die bedingte Schutzinvariante. Der geforderte gemeinsame Laufbeleg am gespeicherten Rollenbestand gemäß der
Fitness Function von [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
Lieferpunkt 3 fehlt. Die dafür erforderliche semantische Vollständigkeit bleibt die unbewiesene Voraussetzung
der kompositionalen Invariante.

**Übergabe:** Dieser Reviewbericht ist ein Zusatzbeleg zur bestehenden Verifikation. Die Bewertung von F-1
bleibt unverändert. Aus den vorhandenen Belegen folgt kein weiterer isolierter regulärer Testlauf, der allein
diese Beleglücke schließen würde. Der Review hat keine Tests ausgeführt und das Programm nicht verändert.
