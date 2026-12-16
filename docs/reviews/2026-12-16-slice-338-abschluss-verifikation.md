# Abschlussverifikation zu Slice 338 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der fachlichen Liefergrenzen.

**Gegenstand:** `slice-338` auf `ba5065527bec15d2b53156984a4451dd40aa4d56`.
Veröffentlichter technischer Stand `c1f57fcaf`, genehmigte Nachweisregel auf `5e1bb0858`.
Nachschau auf `4b5ef3c3b0d9cc491d2115f7303ee86736625b68`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 338 §1–3 und §5–7, Welle 011 §5 zu regulären Fällen und Gegenproben je Fehlerklasse.
- `SPEC-441` Nr. 2, 4, 6 und 8, `SPEC-443`, `SPEC-513` Anm. 6 Satz 3, `SPEC-539`
  und `SPEC-542` Anm. 10 Nr. 6–7.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7–8.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b), 4 und 6,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8, §4 und §6. Review und erste Verifikation der Teillieferung auf `4a8ac7367`.
  Vorgehen nach `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Findings

**V-1 · MEDIUM · offen auf `ba5065527`.** Slice 338 §1 ordnet reale Abfragen und Sperr-, Speicher- und
Constraint-Wirkungen der PostgreSQL-Einheit zu. §3 benennt drei Lücken zwischen der belegten Adapterentscheidung
und der tatsächlichen Datenbankwirkung. [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b)
ordnet solche Wirkungen der Integration zu. Die genehmigte Regel in Welle 011 §5 erfasst weiter jede testbare Zusage.

1. `SPEC-441` Nr. 4 b) bindet `forUpdate` an die Objektzeilensperre bis zum Transaktionsende. Der Unit-Fall bestätigt
   die Wahl des Sperrauftrags. `ObjektUndRelationsspeicherIntegrationTest` liest das passende Altobjekt mit `false`.
   Für den Altpfad fehlt der beobachtete Sperr- und Freigabezeitpunkt.
2. `SPEC-441` Nr. 6 h) bindet die Bereinigung des Berechnungsstands an denselben Commit wie die Objektlöschung.
   Die Unit beobachtet den Auftrag und die native Altobjektmethode den Live- und Historienstand.
   Der in Slice 339 §3 benannte native Fall prüft den Berechnungsstand des registrierten Pfads.
   Der Löschpfad des Altobjekts liegt nach Slice 339 §1 bei Slice 338 und braucht einen eigenen Datenbankbeleg.
3. `SPEC-441` Nr. 4 c) fordert `UNIQUENESS_VIOLATED` für die gewöhnliche Eindeutigkeitsverletzung.
   Die Unit prüft die Fehlerabbildung des registrierten Relationspfads. Die nativen Gegenproben zu Referenz und
   `max` 1 haben ein anderes fachliches Orakel. Der Altfall zum doppelten Schlüssel belegt den Ist-Stand und hat
   seinen eigenen Entscheidungsträger in Slice 448 Nr. 19. Für die registrierte Form fehlt ein nativer Beleg.

## Abgleich der übrigen Nachweise

- **Gezielte Gegenproben.** Die 13 Zeilen in §3 nennen jeweils Fehlerklasse, beobachteten Ausgang und Prüfstand.
  Die vorhandenen Fixtures prüfen Geltungsraum und vier Argumentabweisungen, veraltete Versionen und die
  Fehlerabbildungen. Die weiteren Zeilen prüfen fehlenden Treffer und Seitenende, Restlimit, Befehlssperre,
  Zeitgrenze, Digest-Entzug und wiederholte oder unbekannte Protokollbestätigung. `PERS-CT-04`, `PERS-CT-17`
  und `PERS-CT-22` sind über die identifizierten PostgreSQL-Vertragsmethoden belegt. V-1 betrifft reale
  Datenbankwirkungen, die zusätzlich zum beobachteten Unit-Orakel im Slice liegen.
- **Fallzuordnung.** Ein Vergleich von Klasse und Methodenname bestätigt alle 30 Unit-Zeilen in beiden
  JUnit-Berichten und alle 22 PostgreSQL-Zeilen in der nativen Ausgabe. Die Altform-Zeile unter den 22 Methoden
  hält die abgegrenzte Ist-Wirkung fest und verweist auf Slice 448. Alle JUnit-Einheiten sind ohne Fehler und Skips.
- **Liefer- und Rollenabgrenzung.** Die Änderungen des Slices am Hauptcode liegen an den fünf Dateien der
  geplanten Testnähte. Die sechs neuen Kotlin-Dateien liegen im Unit-Quellsatz. Sensorzeile und Beschreibung
  tragen die Testbindung. Alle JDBC-Klassen zählen; die erste Ausnahmepflicht bleibt bei Welle 011 §5.
  Review F-1 bis F-3 ist auf dem technischen Stand nachgeschaut.
- **E2E-Auslöser.** Der eigene Lieferdiff berührt weder `referenzanwendung/` selbst noch den Rahmen nach
  `SPEC-513` Anm. 6 Satz 3 oder ein von den E2E-Targets gerufenes Skript. Die Stempel der Referenzanwendung
  sind Laufbelege unter `stempel/`. Nach `SPEC-542` Anm. 10 Nr. 7 ist für diesen Diff kein E2E-Target zur
  Slice-Closure fällig. Die Wellen-Closure behält ihre eigene Laufpflicht.

## Prüfstände und Laufbelege

- **Unit.** Die sechs neuen Suiten enthalten 30 Fälle je JDK 21 und 25. Die Unit-Stempel des regulären Laufs
  `argumentvergleich/test.log` stimmen mit den beobachteten Hashes überein. Das Vollgate übernahm beide PASS-Belege.
- **PostgreSQL.** Der native Lauf `make integration-test-blf-persistence-postgresql` endete auf `a0292fbb4`
  mit Exit 0. JUnit enthält 139 Fälle in 30 Suiten. Der Lauf schrieb den Integrationsstempel `f173a8ae…` und
  übernahm den passenden DDL-Stempel. Die nativen Quellen und diese Stempel sind bytegleich zum Prüfstand.
- **Abdeckung, Matrix und Gate.** `make coverage-check` meldet 1618 von 3190 Zeilen (50,7 %).
  Alle 22 Modulprüfungen sind grün. Die Sperrklinke ergibt 50 %. `SPEC-539` und
  `tools/repo/coverage/untergrenzen.txt` enthalten dieselbe Untergrenzen-Zeile und die Historie nennt den Sprung.
  Die Matrix enthält die getaggten Fälle. Der technische Stand hat 558 grüne Vertragsfälle und gültige Stempel.
  `make gates` endete auf `4a8ac7367` mit Exit 0. Der veröffentlichte Stand `c1f57fcaf` hat den späteren
  Vollgate-Beleg mit Exit 0 nach 268 Sekunden.
- **Befundbindung.** Adapterquellen, betroffene Stempel, Untergrenze und Spezifikation stimmen zwischen
  `4a8ac7367` und `ba5065527` überein. Seit `c1f57fcaf` änderten sich ausschließlich die betreffenden Pläne.
  `make docs-check-host` auf `ba5065527` meldet 2728 Dateien, 0 Befunde und drei geprüfte Pins.
  `git diff --check fd4f68976..ba5065527` ist grün. Diese Verifikation las die festen Git-Objekte und vorhandenen
  Laufdateien unter `.harness/state/runs/slice-338/`.

## Nachschau zu V-1

**V-1 · behoben auf `4b5ef3c3b`.** Die Nacharbeit trägt die drei Datenbankwirkungen mit regulären
PostgreSQL-Fällen im vorhandenen Integrationsquellsatz.

1. `ObjektUndRelationsspeicherIntegrationTest` liest das Altobjekt mit `forUpdate`. Eine zweite Transaktion
   liest denselben Zustand regulär und wartet beim Schreiben. PostgreSQL meldet die erste Transaktion als
   Halter. Nach deren Commit gelingt das Schreiben und eine neue Lese-Transaktion sieht die neue Version.
2. Derselbe Testträger beobachtet Objekt und vorab gespeicherten Berechnungsstand. Die veraltete Version
   ergibt `false` und lässt beides stehen. Beim erfolgreichen Löschvorgang sieht die löschende Transaktion
   beides entfernt. Eine unabhängige Transaktion sieht beides bis zum Commit. Die nächste Transaktion sieht
   Objekt und Berechnungsstand gemeinsam entfernt.
3. `PersistenzVertragsfaelleTest` schreibt eine registrierte Relation und wiederholt ihren Schlüssel in einem
   Typ ohne `max` 1. Der echte Constraint-Konflikt meldet `UNIQUENESS_VIOLATED` mit dem Relationstyp.
   Die zuvor festgeschriebene Relation bleibt vollständig erhalten. Die Altform bleibt bei Slice 448 Nr. 19.

| Prüfstand | Beobachtung |
|---|---|
| `c93659bb9` | PostgreSQL Exit 0. Die 30 JUnit-Suiten enthalten 142 Fälle ohne Fehler oder Skips. |
| `c93659bb9` | Alle 25 benannten nativen Plan-Methoden sind im JUnit-XML eindeutig zugeordnet. |
| `4b5ef3c3b` | Matrix mit 2198 gekennzeichneten Fällen und 0 Formbefunden. Doku 2728 Dateien, 0 Befunde. |
| `4b5ef3c3b` | 558 Vertragsfälle PASS. Persistenz 1618 von 3190 Zeilen (50,7 %) bei der Untergrenze von 50 %. |

Der native Lauf schrieb den Stempel `62c67d8dcb2e2bc7cd148a2c15ad2aefcabb59f44877cca1086225b007cccfe1`.
Er stimmt mit `4b5ef3c3b` überein. Der gültige DDL-Stempel wurde übernommen. Seit dem nativen Prüfstand änderten
sich ausschließlich Plan und Integrationsstempel. Die Logs stehen unter `slice-338/native-nacharbeit/`.

§3 bindet die nativ beobachteten Fälle, Ausgänge und Prüfstände und ergänzt drei Gegenproben auf 16.
§7 verankert die Nacharbeit am veröffentlichten technischen Ausgangspunkt und am neuen nativen Beleg.
Der Plan und beide Sensorstellen decken die zwei geänderten Integrationsdateien ab. Produktions- und Unit-Quellen
sind zur Verifikation von `ba5065527` identisch. 30 Unit-Methoden sind in beiden JUnit-Ausgaben erneut abgeglichen.
Der vollständige Lieferdiff hat weiterhin keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

Diese Nachschau prüfte Git-Objekte, vorhandene JUnit-Ausgaben, Laufprotokolle und Stempel. `git diff --check`
ist grün. Das exakte Vollgate und der Stempelabgleich nach den Closure-Dokumenten erfolgen am Liefercommit.

## Verdikt

Die fachliche Definition of Done ist auf `4b5ef3c3b` bestätigt. V-1 ist behoben. Die Closure kann Review,
Verifikation sowie die Ausgänge in §7 verankern und den Lifecycle-Übergang mit dem exakten Liefergate abschließen.
