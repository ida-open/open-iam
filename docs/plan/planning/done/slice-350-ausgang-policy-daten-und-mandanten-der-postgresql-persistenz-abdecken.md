# Slice slice-350: Ausgang, Policy-Daten und Mandanten der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md). Die Nachweisregeln aus „Welle §5“ stehen im
archivierten Plan von `wave-011-testabdeckung` und gelten nach §5 der neuen Welle als DoD weiter.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md).

**Berührte Spec-Stellen:** `SPEC-026` · `SPEC-094` (lokaler Commit) · `SPEC-300` Nr. 5 und 6 ·
`SPEC-301` Nr. 1 d) und e) · `SPEC-402` Nr. 3 · `SPEC-441` Nr. 2, Nr. 3 d) bis f), Nr. 4 d) und Nr. 5 ·
`SPEC-385` Nr. 6, 10 und 11 · `SPEC-386` Nr. 6 · `SPEC-388` Nr. 7 · `SPEC-441` Nr. 3 a) · `SPEC-446` Nr. 3 i) ·
`SPEC-256` Nr. 3, 4 und 11 · `SPEC-441` Nr. 4 f) und Nr. 7 · `SPEC-470` Nr. 5 b), 6 und 9 ·
`SPEC-537` Anm. 8 Nr. 5, 6, 7 und 9 · `SPEC-538` · `SPEC-539` (Untergrenzen) · `SPEC-294` Anm. 3 (Pin).

**Verantwortlich:** Claude · Zweig `slice-350`

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Zusagen des PostgreSQL-Adapters zur Outbox, zum Mandantenregister und zur
gebundenen Policy-Lesesicht; für Transaktionsklammer und Lesefrist nennt §3 die bestehenden Träger. Zum
Gegenstand gehören das gemeinsame Löschbudget für deklarierte Mandantentabellen, der Ablauf des Lesestands bei
gemeinsam gehaltenen Rechten und die Schlüssel- und Indexableitung des Adapters. §3 betrachtet außerdem die
Weitergabe der Versionsherkunft und die Wertabbildung des Audit-Kopfs am jeweils bestehenden Zugriff. Die Integration
beobachtet die Datenbankwirkung der Transaktion, Sperren, Prädikate, Seitengrenzen und der befristeten SQL-Lesefrist.

**Ist und Ziel:** Die Vorabmessung in §1 von
[slice-347](../done/wave-011-testabdeckung/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md)
nennt den Ausgang der PostgreSQL-Reihe. Der Slice ist ihr letzter Messpunkt.
Nach [slice-340](../done/wave-011-testabdeckung/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md)
erfasst er in §3 den Modulwert,
die Untergrenze und die ungedeckten Zeilen des eigenen Gegenstands neu. Das Ziel des Moduls misst allein `make test`
nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md);
sein Wert ist der aus §2. Die Untergrenze folgt der Empfehlung aus
`make coverage-check` gemäß [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
Nr. 7. §§3 und 4 binden die Erreichbarkeit an diese Startmessung und die tatsächlichen Portzusagen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Anwendungsfall führt Mutation, Audit, Aufträge und Outbox im Transaktionsskript; `OutboxPublisher` und die
  Provisionierung tragen Zustellung und Wiederholung nach `SPEC-026` und `SPEC-094`. Der Speicher hält dieselbe
  bestätigte Transaktion und die definierten Lese- und Markierungsoperationen. Die Lifecycle-Übergänge aus
  `SPEC-301` entscheiden die Mandanten-Anwendungsfälle; hier liest und schreibt der Adapter den vorgegebenen
  Mandantensatz.
- Registrierte Objekte und Relationen bleiben bei
  [slice-348](../done/wave-011-testabdeckung/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) und
  [slice-338](../done/wave-011-testabdeckung/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md)
  (beide archiviert). Die bestehende Abdeckung für Satzspeicher, Aufträge, Berechnungsstände/Zähler, Audit und Tresor
  tragen ihre
  Modul-Slices. Dieser Schnitt ergänzt das tabellenübergreifende Löschbudget, die Bindung der Lesesicht und
  die in §3 benannten Orakel an den Fassaden für Versionsherkunft und Audit-Kopf.
  Die Policy wertet Regeln, Pfade,
  Modell und deterministischen Aufwand in `blf-policy` aus. Der PostgreSQL-Adapter begrenzt die blockierende
  Datenlesung nach `SPEC-388` Nr. 7 e).
- `PostgresConnectionPool` bleibt die vorhandene Verbindungsquelle. Neue Transaktionsfälle beobachten Leihe,
  Rückgabe und fehlgeschlagene Leihe an der Klammer. `PostgresJfr` und `PostgresMessmarken` tragen die Messung der
  Welle §6. Technische Bestandsform der Outbox-Zeitspalten, konkrete SQLSTATE-Zuordnungen und besondere Poolzweige
  haben ihre Klärung in
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 8 und 17. Gleichheit bzw. exakte Reihenfolge der fachlichen Zeitwerte bleibt prüfbar.
- Die Fälle für das Abdeckungsziel laufen mit Fakes der schmalen Modulnähte. Die bestehenden PostgreSQL-Fälle
  belegen die Datenbankwirkung je §3. `make durchstich-abdeckung` dient der Diagnose.
- Der Hauptcode dieses Slice trägt die Testnähte aus §3 nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Bei einer Abweichung des Ist vom Vertrag
  benennt §7 den konkreten Träger. Das Testorakel folgt dem geltenden Vertrag.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — höchstens drei Liefer-Punkte. Die Abnahme- und Closure-Pflichten zählen getrennt.

### Liefer-Punkte

- [x] Ausgang: Die Fallmatrix in §3 belegt unveränderte Nachricht/Urheber/Prüfwert, Leseauswahl und Seitenschlüssel,
      Markierung mit definiertem Ergebnis, Trace und begrenzte Aufbewahrung bzw. Löschung. Die reale Integration
      bestätigt atomaren Rollback und die Mandanten- und DB-Grenzen.
- [x] Mandanten und Transaktion: Die Fallmatrix belegt Port-Geltungsräume, Mandantensatz einschließlich Zeitwerten
      und Sperrintervallen, Versionsvergleich, das Löschbudget über deklarierte Tabellen sowie Abschluss, Rollback
      und Fehlergrenzen der Arbeitseinheit über ihre bestehenden Unit- und Integrationsträger. Die Integration hält
      Löschung, Sperrkonkurrenz und Transaktionswirkung.
- [x] Policy-Daten und Schema: Die Fallmatrix belegt gebundenen Scope, Lesestand, Objekte, Lesegrenzen, beide
      Relationsrichtungen, ruhende Relationen und Restfrist mit Wiederherstellung, diese über ihre bestehenden
      Träger. Die Schemafälle prüfen die zusammengesetzten Schlüssel und Indizes. Die zusätzlichen Port-Orakel
      belegen den Versionsbereich, den weitergereichten Herkunftswert und die Werte des Audit-Kopfs. §3
      benennt die Träger der Datenbankwirkung.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt pro Satz und Grenzpaar den Unit-Fall, einen bestehenden Integrationsträger
      oder die begründete Grenze. Die Erwartungen folgen Lastenheft und Spezifikation.
- [x] Abdeckung: `make coverage-check` bestätigt auf dem Closure-Stand für `blf-persistence-postgresql` mindestens
      75 % Unit-Zeilenabdeckung, das Ziel des Moduls nach
      [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md). §7 nennt Messwert und Ziel.
      `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` führen dieselbe bestätigte Untergrenze.
      Sie folgt der Sperrklinke gemäß
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
      Eine Erhöhung hat eine Zeile in der Spec-Historie und der Sensor meldet danach keinen höheren Wert.
- [x] Ziel je Modul im Gate: `make coverage-check` liest die Zeile `ziele:` aus `tools/repo/coverage/untergrenzen.txt`
      mit `blf-persistence-postgresql 75` und nennt Ziel und Abstand je Projekt nach `SPEC-537` Anm. 8 Nr. 5, 6, 7
      und 9;
      `make coverage-fixtures` trägt die Beispiele, die Sensor-Beschreibung nennt das Ziel je Modul, und der Pin
      oder die benannte Grenze nach Zuschnitt Nr. 4 und die Festlegung zum Wert 80 nach Nr. 5 liegen vor.
- [x] Eine JDBC-Klassenausnahme erfüllt §3. Ihr erster tatsächlicher Eintritt trägt Gate-Bindung,
      Festlegungsstellen und Gegenproben. Ohne Eintritt bleibt die Klasse im Nenner.
- [x] Nachweise gemäß [Welle §5](../done/wave-011-testabdeckung/wave-011-testabdeckung.md). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] Scope-Diff in §7: Testquellen, geplante Modulnähte, Messkonfiguration und zugehörige Dokumente, Matrix
      sowie die im Lauf geschriebenen Stempel folgen der Dateitabelle. Ports und öffentliche Konstruktoren behalten
      den Vertrag; eine erste JDBC-Ausnahme hat den bedingten Dokumentations- und Gate-Diff aus §3.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, deren Aussage sein Orakel prüft
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5).
      `make spec-abdeckung` endet ohne Formbefund; die Matrix ist nach dem letzten Merge von `main` erzeugt und
      committet. Den Unit-Bestand hat
      [slice-419](../done/wave-011-testabdeckung/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) abgeglichen.
- [x] `make gates` ist grün; `make stempel-check` meldet gültige Integrations- und Generatorstempel. Bei einer
      ungültigen Einheit laufen `make contract-test` und `make integration-test`; der Lauf committet die erzeugten
      Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — die Datei-Tabelle liefert die Pfad-Kandidaten für §8.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (Outbox, TenantRegistry, Policy-Lesesicht, Löschbudget, kleine Klassen) | neu, update | Vertragsorakel aus der Zustands- und Satztabelle |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | bedingt | Fehlendes PostgreSQL-Orakel für einen ausgelagerten Zugriff im Gegenstand |
| `PostgresOutboxStore.kt` und lokale Naht im Adapterpaket | update | Nach Mandant und Transaktion gebundene Einfüge-, Lese-, Markierungs- und Löschoperationen; rohe Spaltenwerte vom Zugriff trennen |
| `PostgresStores.kt` an den in §3 benannten Einstiegen und lokale Naht | update | Mandantensatz, Sperranforderung, Zustandsfilter, Relationsfund und Löschbudget |
| `PostgresPolicyDataSource.kt` und lokale Nähte | update | Vorhandene Speicherleser und Ergebnisabbildung |
| `RecordErasure.kt` und lokale Löschnaht, `RecordErasureTest.kt` | update | Eingabe des verbleibenden Löschbudgets und Rückgabe der Löschanzahl pro deklarierter Tabelle |
| `PostgresSchemaTest.kt` | update | Öffentliche Schemaableitung für Modell, Schlüsselreihenfolge und Indexform |
| `PostgresRegisteredObjectStore.kt` und `PostgresAuditChain.kt` an den Port-Orakeln | bedingt | Übergabe der Versionsherkunft und Abbildung der Werte des Audit-Kopfs |
| `harness/README.md` §Sensors, `harness/sensors/test.md` | update | Unit-Fallbindung des Moduls im selben Commit mit den neuen Fällen |
| `harness/README.md` §Sensors, `harness/sensors/integration-test.md` | bedingt | Geänderte Integrationseinheit oder neue native Fälle im selben Commit nachziehen |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` (`SPEC-539`, Historie) | update | Gleiche Untergrenzen aus der Messung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Messdateien aus den beobachteten Läufen |
| `tools/repo/coverage/`, `spec/specification.md` (`SPEC-537`, `SPEC-539`), Sensor-Zeile und Sensorbeschreibung | bedingt | Erste tatsächliche JDBC-Klassenausnahme |
| `tools/repo/coverage-check.sh`, `tools/repo/coverage/untergrenzen.txt` (Zeile `ziele:`), `tools/repo/coverage-fixtures.sh` mit Fällen, `harness/sensors/coverage-check.md` | update | Ziel je Modul nach `SPEC-538` und `SPEC-537` Anm. 8 Nr. 5, 6, 7 und 9 ([ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md)) |
| `JdbcRecordSql.kt`, `JdbcObjectDeletionLogWrites.kt`, `JdbcRecalculationStandWrites.kt`, `JdbcCommandBatch.kt`, `JdbcRecalculationAccess.kt` (neu), `PostgresRecordSql.kt`, `PostgresObjectDeletionLog.kt`, `PostgresRecalculationStands.kt`, `PostgresCommandBatch.kt`, `PostgresRecalculationAccess.kt` | neu, update | Die fünf Klassen der Ausnahmen in Dateien nach ihrem Namen, Lesepfade bleiben ([ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Nr. 2) |
| `tools/repo/coverage/jdbc-ausnahmen.tsv` | update | Fünf Einträge |
| `PostgresStores.kt` (`PostgresObjectStore`, `PostgresRecordStore.eraseTenant`), `RecordErasure.kt`, `PostgresOutboxStore.kt`, `PostgresPolicyDataSource.kt` | update | Nähte der Logik-Fälle aus §3 |
| `spec/specification.md` (`SPEC-538`, `SPEC-537` Anm. 8 Nr. 5, 6 und 9, `SPEC-294` Anm. 3, Historie), `.d-check.yml` | update | Pin der Zeile `ziele:` und Exit 2 für den Wert 80; eigener Commit mit Nachreview |
| `AdvisoryLockKeys.kt`, `TenantLockText.kt` (neu), `PostgresCounterStore.kt`, `PostgresStores.kt` (`TenantRegistry`, Relationszählung) | update | Sperrschlüssel und Sperrliste des Mandantensatzes als reine Funktionen; Relationszählung über die Satznaht |
| `AdvisoryLockKeysTest.kt`, `PostgresTenantRegistryTest.kt` (neu), `PostgresAuditChainStoreTest.kt`, `PostgresConnectionPoolTest.kt`, `PostgresSchemaTest.kt`, `PostgresRegisteredObjectStoreTest.kt`, `PostgresRecordValuesTest.kt` | neu, update | Fälle der Fehler- und Standardzweige kleiner Klassen, Geltungsraum von Mandantenliste und Audit-Kette |

**Startabgleich.** Auf dem Hauptzweigstand nach dem Merge von slice-340 hält §3 den Commit, gedeckte und gemessene
Modulzeilen, Untergrenze und Abstand zum Ziel aus `make coverage-check` fest. Der Bericht weist Modulwerte aus.
Die ungedeckten Zeilen im Schnitt ermittelt der Lauf aus denselben JaCoCo-Messdateien und übersetzten Klassen
des Modulstands. Die betrachteten Teile von `PostgresStores.kt` sind das Mandantenregister, der Relationsfund
per Kennung und der öffentliche Einstieg für das gemeinsame Löschbudget.
Aus den Modulwerten folgt bei unverändertem Nenner die Lücke `ceil(0,75 × gemessene Zeilen) − gedeckte Zeilen`,
mindestens 0, mit dem Ziel aus §2. Der Lauf gleicht die Lücke mit den **vertraglich belegbaren** ungedeckten Zeilen
im Schnitt ab. Änderungen der Klassen und zulässige Ausnahmen können den Nenner ändern. Das Ziel belegt der
Abschlussbericht mit Zielabstand 0. Liegt die erforderliche Zahl oberhalb des belegbaren Gegenstands, prüft der
Planner §4 vor dem ersten Fall. Die datierten Abschnitte von „Erweiterung vor dem Start“ bis „Pfadabgleich mit
Slice 474“ rechnen gegen 80 %: Das ist der Stand vor der Annahme der
[ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md); ihre Zahlen sind Messungen, kein Ziel.

**Erweiterung vor dem Start.** Der Operator hat am 2026-12-16 zusätzliche fachliche Persistenzpfade bei
weiterhin verbindlichen 80 % Unit-Zeilenabdeckung für Slice 350 bestätigt (Stand vor der
[ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md); die Pfade bleiben, das Ziel ist 75 %).
`make coverage-check` misst im
Liefergate von [Slice
353](../done/wave-011-testabdeckung/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
auf `99446054f` 2.137 von 3.230 Zeilen bei Untergrenze 65 %. Bei unverändertem Nenner braucht das Ziel
2.584 gedeckte Zeilen. Der Abstand beträgt 447 Zeilen. Die sieben seit `1b4266602` zusätzlich gedeckten
Zeilen betreffen Konstruktion und JDBC-Bindung außerhalb der unten angesetzten Unit-Orakel und
JDBC-Ausnahmekandidaten. Die fünf Bereiche in der Tabelle behalten daher denselben offenen Zeilenbestand.

| Bestehender Klassenbereich | Ungedeckte Zeilen | Träger der nativen Wirkung |
|---|---:|---|
| `PostgresOutboxStore` | 128 | `PostgresOutboxStoreIntegrationTest` und Outbox-Portverträge |
| `PostgresTenantRegistry` | 76 | Registerverträge und `PostgresTenantLockIntegrationTest` |
| `PostgresUnitOfWork` | 23 | Commit-/Rollback-Vertrag auf PostgreSQL |
| `PostgresPolicyDataSource` | 30 | Fünf PostgreSQL-Vertragsfälle und der Graphlese-Durchstich |
| `PostgresPolicyBudget` | 30 | `TenantPolicyGraphDurchstichTest` mit wirklicher Frist und erneutem Zugriff |

Die fünf Bereiche enthalten 287 ungedeckte Zeilen, davon 148 überwiegend in nativ belegten JDBC-Pfaden.
Selbst die vollständige Abdeckung aller 287 Zeilen ergäbe im unveränderten Nenner 75,0 %. Die folgenden
Ergänzungen enthalten fachliche Orakel für weiteren Code. Die Schätzung ist ein Startabgleich, die Unit-Läufe
am Lieferstand entscheiden die Abnahme.

- **Mandantenbereinigung.** `RecordErasure.erase` gibt über mehrere deklarierte Tabellen das verbleibende
  Löschbudget weiter und endet bei verbrauchter Menge. Die bestehenden Unit-Fälle beobachten Reihenfolge und
  Zyklusabweisung. `PERS-CT-10` belegt die wirkliche Löschung und die Mandantengrenze nach `SPEC-446` Nr. 3 i).
- **Lesestand.** Die Arbeitsphasen für gemeinsam gehaltene Rechte sind Leihe, Sperrerwerb, Beginn des Lesestands,
  Aufruf und Freigabe. Der Unit-Fall hält Ablauf und Weitergabe bei Rückkehr und Aufruferfehler. Die nativen
  Träger für die Sperren und den konsistenten Lesestand stehen in der Zustands- und Satztabelle.
- **Schemaableitung für die gespeicherten Daten.** `PostgresSchemaTest` ergänzt auf sonst gültigen
  Modell- und Ressourcenformen die Kardinalität 1 gegenüber anderem `max` und die Abweisung bei vertauschter
  Fremdschlüsselfolge. §3 benennt die Normstellen und unterscheidet den YAML-Formbeleg von der Datenbankwirkung.

Für die drei Erweiterungen sind 17 bis 28 zusätzlich erreichbare Unit-Zeilen geschätzt. Mit allen 287 Zeilen des
bisherigen Schnitts und weiteren 28 gedeckten Zeilen ergäben sich 2.452 von 3.230 Zeilen (75,9 %).
Eine weiter gefasste Rechnung mit Prüfkandidaten zur gebundenen Audit-Kette und zu typisierten
RecordStore-Schlüsseln setzt bis zu 44 zusätzliche Zeilen an. Vor ihrer Aufnahme sind die vorhandenen Orakel
abzugleichen. Mit allen 287 Zeilen des bisherigen Schnitts und weiteren 44 gedeckten Zeilen ergäben sich
2.468 von 3.230 Zeilen (76,4 %), 116 Zeilen unter dem Ziel.

Für die JDBC-Auswertung sind fünf bereits getrennte, kompilierte Klassen mit zusammen 56 ungedeckten Zeilen
und null JaCoCo-Zweigen ermittelt. Die vorhandenen PostgreSQL-Fälle halten deren einzelne Operationen.
Die Voraussetzung eines auflösbaren gleichnamigen Quelldateipfads der bestehenden Auswertung fehlt.
Die Startmessung enthält diese Zeilen. Selbst mit deren Ausschluss und 331 zusätzlich gedeckten Unit-Zeilen
ergäben sich 2.468 von 3.174 Zeilen (77,8 %), 72 gedeckte Zeilen unter dem Ziel. Der Start bleibt an einen
belastbaren fachlichen Zuschnitt für das Ziel aus §2 gebunden.

**Abgleich möglicher weiterer Portorakel.** Die archivierten JaCoCo-Daten aus dem Liefergate von Slice 353 weisen
in den vier Bereichen unten je eine offene Quellzeile aus. Ihre Klassen und Funktionen liegen außerhalb der für
die 287 Zeilen und die Obergrenze von 44 weiteren Zeilen betrachteten Gruppen. Die vorhandenen Testnähte tragen die
geplanten Abfragen und Eingaben.

| Quellbereich | Fachliches Orakel für einen weiteren Unit-Fall | Bestehender nativer Träger |
|---|---|---|
| `PostgresStores.kt` · Relationsfund per Kennung | `SPEC-441` Nr. 4: Mandant, Relationstyp und Kennung binden den Zugriff. Ein Treffer liefert die Relation, ein fehlender Treffer bleibt leer. | `ObjektUndRelationsspeicherIntegrationTest` |
| `RegisteredObjectValues.kt` · Historienwert | `SPEC-256` Nr. 2 und `SPEC-340` Nr. 7: Der Historienwert trägt für das unbestimmte berechnete Attribut die Kennzeichnung. Bei einem fehlenden optionalen Attribut fehlt der Schlüssel. | `RegistryObjectPortIntegrationTest` |
| `RegisteredObjectValues.kt` · Spaltenwert | `SPEC-256` Nr. 2 und `SPEC-340` Nr. 7 ordnen die Kennzeichnung berechneten Attributen zu. Der Layoutfall beobachtet die Abweisung am gewöhnlichen Attribut vor dem Schreiben und den zulässigen Weg bei einem fehlenden optionalen Attribut. | `RegistryObjectPortIntegrationTest`; vorhandene Layoutprüfung |
| `PostgresRecalculationData.kt` · Urhebersatz | `SPEC-441` Nr. 6 und `SPEC-402` Nr. 1 tragen den Urhebersatz. Der Bestandsfall liest denselben fachlichen Wert aus der Textdarstellung eines älteren JSONB-Werts. | `PostgresRecalculationIntegrationTest` für beide Spaltentypen |

Die vier Zeilen sind Kandidaten aus den bereits von Slices 338, 348 und 349 getragenen Speicherfamilien.
Mit allen vier und den übrigen Annahmen ergäben sich 2.472 von 3.230 Zeilen; bis zum Ziel fehlten 112.
Mit den hypothetischen 56 JDBC-Ausnahmezeilen ergäben sich 2.472 von 3.174 Zeilen (77,9 %); bis zum Ziel
fehlten mindestens 68. Die Portorakel und die Startbedingung aus §4 bleiben für den fachlichen Neuschnitt maßgeblich.

**Methodenabgleich der nativen Zugriffe.** Für denselben veröffentlichten Modulwert und dieselben
PASS-Messdateien wurden weitere Zugriffsgruppen anhand ihrer JaCoCo-Methoden und PostgreSQL-Fälle geprüft.
Die Tabelle nennt verschiedene ungedeckte Quellzeilen von Methoden ohne lokale JaCoCo-Zweige. Die
56 hypothetischen Zeilen aus der vorstehenden Rechnung zählen in diesen Gruppen kein zweites Mal.

| Zugriffsgruppe | Ungedeckte Zeilen der betrachteten Methoden | Produktbeleg und Grenze |
|---|---:|---|
| Audit der Installation schreiben und Kopf fortschreiben | 29 | `AuditSchreibpfadIntegrationTest` prüft gespeicherte Werte, Kopf und Rücknahme; Bereichsauswahl und Zeitabbildung liegen in der bestehenden JDBC-Klasse. |
| Auditpräfix und zugehörige Checkpoints entfernen (`AuditStoreAccess`) | 11 | `AuditLesepfadIntegrationTest` und Audit-Kettenvertrag auf PostgreSQL tragen die Löschwirkung; Archivierung und Cursorauswahl enthalten Zweige. |
| Löschprotokoll schreiben und Archivierung bestätigen | 17 | `PERS-CT-22` prüft beide Wirkungen mit dem registrierten PostgreSQL-Objektspeicher. In derselben Klasse liegt das Lesen ausstehender Einträge mit Zeilenschleife. |
| Berechnungsstand fortschreiben | 14 | `PERS-CT-25` am PostgreSQL-Adapter belegt Fortschreibung und die atomare Abweisung einer älteren Folge. Die bestehende Klasse liest über einen Cursor; die Konfliktentscheidung liegt im aufrufenden Adapter. |

Der Vergleich ergibt 71 Methoden-Quellzeilen. Würden sie zusätzlich zu den bisherigen hypothetischen
Annahmen vollständig ausgenommen, ergäben sich 2.472 von 3.103 Zeilen. Zum Ziel von 2.483 gedeckten Zeilen
fehlten elf. Eine Klassenausnahme setzt eine fachlich schmale Schnittstelle, Null Zweige auf Klassenebene
und native Belege für deren Operationen voraus. Der aktuelle Modulnenner bleibt 3.230.

Die geplanten Nähte bieten auch Kandidaten für JDBC-Klassen. `PostgresOutboxStoreIntegrationTest` und
`OutboxUndNeuberechnungsspeicherIntegrationTest` beobachten beide Markierungen, die exakte Löschgrenze und
die gebundene Teillöschung. `PostgresTenantLockIntegrationTest` beobachtet die Wartewirkung beider Sperrmodi.
Für eine isolierte Zugriffsklasse wären Advisory- und Zeilensperre zusätzlich als einzelne Operationen zu belegen.
Die zugehörigen Quellzeilen sind bereits in den 287 Zeilen enthalten. Eine ausgenommene Zeile entfällt aus Zähler
und Nenner. Der Abgleich verlangt den gemessenen Zweigwert 0 sowie den Operationsbeleg aus §3.

### Startabgleich nach Slice 465

Das Liefergate von [Slice
465](../done/wave-011-testabdeckung/slice-465-lokalen-start-der-referenzkompositionen-belegen.md)
misst auf `a364faa3a` 2.165 von 3.230 Persistenzzeilen (67,0 %) bei 65 % Untergrenze. Gegenüber dem vorstehenden
Methodenzensus sind 28 zusätzliche Zeilen gedeckt. Elf davon liegen im bisherigen Kernumfang, vier in der Outbox,
fünf in der Policy-Lesesicht und je eine im Mandantenregister und in der Arbeitseinheit. Im Schema kommen für die
weiter gefasste Schätzung bis zu drei Überschneidungen hinzu. Bis zu den erforderlichen 2.584 Zeilen fehlen 419.

Die folgenden Zugriffe konkretisieren den vorhandenen Ausbau. Die ersten beiden umfassen zusammen elf derzeit
ungedeckte Quellpositionen. Darin liegt auch der Sonderpfad des Satzspeichers ohne deklarierte Tabellen. Der geplante
Löschfall belegt den regulären Aufruf bei gebundenen Tabellen. Die Kopfabbildung umfasst bis zu drei weitere Positionen
außerhalb der Audit-Reserve.

| Zugriff | Unit-Orakel | PostgreSQL-Träger |
|---|---|---|
| `PostgresRecordStore.eraseTenant` in `PostgresStores.kt` | Der beim Bau gebundene Orchestrator erhält Verbindung, Mandant und Löschbudget. Der Einstieg gibt seine Löschanzahl zurück. | `PERS-CT-10` und `RecordstoreUndMandantensatzIntegrationTest` |
| `PostgresRegisteredObjectStore.read` und `record` | Zum Historienzugriff gehen Transaktion, Mandant, Layout und Objekt. Beim Lesen bleiben beide Versionsgrenzen und die Rückgabe erhalten, beim Schreiben Version und Herkunftswert. | `ObjectVersionProvenanceIntegrationTest` |
| `PostgresAuditChain.readHead(lock: Boolean)` | Aus der gebundenen Kopfzeile entstehen Sequenz, Auditkennung und Ereignis-Hash. Das Store-Orakel hält den gelieferten und den leeren Kopf. | `AuditPruefLesebildIntegrationTest` und `AuditSchreibpfadIntegrationTest` |

Der Löschbudget-Fall folgt `SPEC-446` Nr. 3 i) und `SPEC-301` Nr. 5 b). Reihenfolge und Teilbudgets liegen
im `RecordErasure`-Orakel. Die Herkunfts- und Audit-Orakel folgen
`SPEC-441` Nr. 4 f) und Nr. 7. Der Abgleich zieht bereits erreichte Zeilen vor der Erweiterung ab. Der unveränderte
Nenner enthält die betrachteten JDBC-Klassen. Eine Umsetzung der benannten Kandidaten ist noch zu messen und der
Startabgleich muss die rechnerische Erreichbarkeit des Ziels aus §2 nach §4 belegen.

### Isolierter Machbarkeitsnachweis der JDBC-Klassen

Zwei Unit-Läufe auf dem veröffentlichten Ausgang `b79f0ce77` prüfen den reinen Dateischnitt und anschließend die
drei Klasseneinträge nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8.
Der Dateischnitt ändert die Methoden nicht. Die private Rekalkulationsklasse zieht mit ihrer Factory um.
Die Factory behält den bisherigen JVM-Eigentümer und bleibt im Modulzähler.

| Messung | Gedeckte und gemessene Zeilen | Zweige | Untergrenze |
|---|---:|---:|---:|
| Reiner Dateischnitt, Exit 0 um 13:19:38 MEZ | 2.165/3.230 (67,0 %) | 1.304/1.990 | 65 % |
| Drei Klasseneinträge in derselben Messkopie, Exit 0 um 13:20:35 MEZ | 2.165/3.199 (67,6 %) | 1.304/1.990 | 65 % |

Der Sensor löst die folgenden Klassendateien exakt auf. Jede Klasse hat null JaCoCo-Zweige und null gedeckte Zeilen.

| Klasse | Gemessene Zeilen | Nativer Träger |
|---|---:|---|
| `JdbcAuditRow.kt` | 6 | `AuditLesepfadIntegrationTest` und `AuditPruefLesebildIntegrationTest` für Ereigniswerte, Prüfpunkte und Lesestand. |
| `JdbcCommandBatch.kt` | 14 | `PostgresCommandStoreIntegrationTest` und der `CommandStore`-Vertrag für zeitlich begrenztes und mandantengebundenes Löschen. |
| `JdbcRecalculationAccess.kt` | 11 | `PERS-CT-12` und `PostgresRecalculationIntegrationTest` für die gebundene Abfrage offener Urheber. `PERS-CT-24` trägt Zählung und Abschluss. |

Auf dem kombinierten Messstand endeten `make integration-test-blf-persistence-postgresql` um 13:23:30 MEZ und
`make stempel-check` um 13:25:02 MEZ jeweils mit Exit 0. Der geprüfte PostgreSQL-Stempel stammt aus diesem Lauf.
Die fünf zugeordneten Integrationssuiten enthalten zusammen 33 bestandene Tests. Die lokalen Belege liegen unter
`.harness/state/runs/wave-011/aufsicht/slice-350-jdbc-messung-b79f0ce77/`.

Im veröffentlichten Stand fehlen 419 Zeilen. Der Versuch mit den 31 Klassenausnahmezeilen braucht für 80 %
mindestens 2.560 gedeckte Zeilen und hat einen Rest von 395. Die Versuchskonfiguration bleibt in der Messkopie.
Der Startabgleich nach §4 verlangt weiterhin eine belegbare Unit-Reichweite bis zum Ziel aus §2.

### Fachliche Reichweite der offenen Quellpositionen

Das Liefergate von [Slice
465](../done/wave-011-testabdeckung/slice-465-lokalen-start-der-referenzkompositionen-belegen.md)
misst auf `a364faa3a` 2.165 von 3.230 Zeilen. Bis zu den erforderlichen 2.584 Zeilen fehlen 419.
Die drei Klassenausnahmen mit zusammen 31 Zeilen sind allein in der Messkopie nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 erprobt. Dort ergeben
2.165 von 3.199 Zeilen bei einem Ziel von `ceil(0,8 × 3.199) = 2.560` einen gemessenen Rest von 395.

Der Abgleich verwendet die ungedeckten JaCoCo-Quellpositionen des Messstands hinter Slice 465.
Von den ursprünglich 128 offenen Outbox-Positionen sind noch 124 offen. Die fachliche Rechnung setzt davon
höchstens 57 an. Der reguläre Unit-Schnitt beobachtet Aufrufbindung, Limits, Markierungsergebnis, Trace und
Zeilenprojektion. SQL-Auswahl, CAS und die tatsächliche Löschung trägt der PostgreSQL-Adapterlauf.

- `PostgresOutboxStore.kt`, Bindung und Ergebnis: 31, 62, 65, 68, 74, 82, 89–91, 97–98, 106, 115–116, 133–136,
  145, 155. Hinzu kommen Projektion und Urheberabbildung auf 173, 176–181, 185, 187–188, 190–192, 197–206,
  208–210, 213–216, 219–223 und 226–227.
- Weitere 45 Positionen im bisherigen Modell betreffen native Mechanik. Im Mandantenregister sind das in
  `PostgresStores.kt` 68–69, 77–80, 82, 89–90, 93, 95–96, 102–106, 108, 123–127, 129 und 136–138. Im
  `PostgresPolicyBudget.kt` sind es 26–30, 32, 34–35, 38, 40–41, 45 und 48–52. In
  `PostgresUnitOfWork.kt` bleibt der tatsächliche Isolationsaufruf auf Zeile 59 beim nativen Träger.
- Weitere 16 fachliche Originalpositionen liegen außerhalb dieser und der früher angesetzten Gruppen.
  `PostgresPseudonymVault.kt` 201–206 und 208–211 projiziert JDBC-Zeilen zu einem Eintrag mit seinen
  Suchschlüsseln. `PostgresAuditChain.kt` 44–45, 49, 51 und 54–55 unterscheidet Kopf-Lesen, vorhandenen
  Kopf sperren und Einrichtung mit anschließendem Sperrlesen. Die Tresorverträge und
  `AuditPruefLesebildIntegrationTest` behalten die PostgreSQL-Wirkung.

Die großzügige historische Rechnung nach dem Outbox-Abgleich ergibt 61–64 fehlende Zeilen. Nach Abzug
der 45 nativen Positionen vom angesetzten Zuwachs und Hinzunahme aller 16 weiteren fachlichen Positionen
ergibt das Modell 90–93 fehlende Zeilen. Der Wert beschreibt die Reichweite der Planung aus Originalpositionen.
Den tatsächlich gedeckten Zuwachs und den Nenner nach einem Zuschnitt misst der reguläre Unit-Lauf.


### Isolierter Outbox-Versuch

Der getrennte Versuch auf `04d2601b4` ergänzt vier fachliche Unit-Fälle für beide Markierungen,
Seitengrenzen und Trace. Die Fälle bestehen auf JDK 21 und 25. Die zwei Seitentests halten die
Fachwerte der gelieferten Nachrichten einschließlich ihrer Body-Bytes fest. Die Probe reicht die
fertige Seite an die Fassade. Auswahl, Keyset-Ordnung, Cursor, SQL-Dekodierung und tatsächliche
Markierung bleiben beim nativen PostgreSQL-Träger.

Die Unit-Messung am 16.12.2026 um 13:54:55 MEZ endet mit Exit 0. Die Messung ergibt 2.180 von 3.244
Zeilen (67,2 %) bei 65 % Untergrenze und 1.316 von 1.994 Zweigen. Mit dem zusätzlichen Nenner liegt das
80-%-Ziel bei 2.596 gedeckten Zeilen. Der Rest fällt in der Messkopie von 419 auf 416, ein Nettogewinn
von drei Zeilen. Die drei möglichen JDBC-Klassenausnahmen gehören zu einem eigenen Versuch. Die
gemeinsame Messung mit einem zusätzlichen Audit-Fall steht im folgenden Absatz.

Der reguläre Vertragslauf endet mit Exit 0. Der PostgreSQL-Lauf auf derselben Versuchsfassung endet
um 13:59:23 MEZ mit Exit 0. Sein JUnit-Satz enthält 143 Fälle, darunter sieben in
`PostgresOutboxStoreIntegrationTest`. Der Patch und seine Messwerte liegen im lokalen Belegordner
`slice-350-outbox-vorab517`. Der veröffentlichte Messstand und der Starttrigger in §4 gelten weiter.

### Gemeinsame Unit-Messung mit den möglichen JDBC-Ausnahmen

Ein gemeinsamer Versuch auf `04d2601b4` enthält den Outbox-Zugriff, das Unit-Orakel für die
Audit-Gap-Schreibprojektion, die drei zuvor nachgewiesenen Dateischnitte und die Klassenausnahmen.
Der Unit-Lauf vom 16.12.2026 um 14:07:28 MEZ endet mit Exit 0. Die drei Klassen behalten zusammen
31 getrennt berichtete Zeilen und je null Zweige. Das Modul erreicht 2.184 von 3.213 Zeilen (67,9 %)
bei 65 % Untergrenze und 1.316 von 1.994 Zweigen. Bis zu den erforderlichen 2.571 Zeilen fehlen 387.

Der Audit-Gap-Fall liest die vorgegebenen Sequenz- und Zeitgrenzen als Werte aus der Speicherprojektion.
Die vier zusätzlich gedeckten Originalzeilen ändern den Nenner gegenüber dem Outbox-Versuch abgesehen
von den Klassenausnahmen nicht. Die signierte Projektion und der Schreibvorgang in PostgreSQL haben
weiter ihre nativen Träger. Die Versuchskonfiguration, ihre Messung und der technische Startabgleich
bleiben getrennt vom veröffentlichten Messstand. Die Abschlussbedingung aus §2 gilt weiter.

### Gemessener Zusatz der Tresor-Rohzeilenprojektion

Die Tresorprojektion baut aus null, einer oder mehreren vorgegebenen Zeilen einen Eintrag mit den
zugehörigen Schlüsselpaaren. SQL-Auswahl sowie die Rohtextwerte und ihre Umwandlung am Port haben getrennte
Träger. Die beiden neuen Unit-Fälle in `PostgresVaultRowsTest` prüfen die Rohzeilenprojektion auf beiden JDKs.
Die bestehende PostgreSQL-Integration trägt Auswahl, Mandant und Datenbankzugriff.

Die darauf erweiterte Unit-Messung am 16.12.2026 um 14:09:30 MEZ endet mit Exit 0. Sie misst 2.194 von
3.214 Zeilen (68,2 %) bei 65 % Untergrenze und 1.322 von 1.994 Zweigen. Die drei möglichen JDBC-Klassen sind
weiter separat erfasst. Der Zähler steigt um zehn und der Nenner um eine Zeile. Bis zu 80 % fehlen in
dieser Messkopie 378 Zeilen. Auf dem veröffentlichten Hauptstand fehlen weiterhin 419 Zeilen.

### Gemessener Zusatz zum Löschbudget deklarierter Tabellen

Ein erster Fall hält die vom Fremdschlüssel geforderte Kind-Eltern-Reihenfolge, das jeweilige Restbudget
und den Abbruch vor der nächsten Tabelle fest. Ein zweiter Fall beobachtet den gebundenen Mandanten und
das Transaktionstoken am internen Aufruf sowie die zurückgegebene Summe. Die native SQL-Anweisung, ihre
Wirkung und die tatsächliche Transaktionsbindung prüfen die vorhandenen PostgreSQL-Fälle.

Die Unit-Messung mit den bisherigen Kandidaten und den drei separat erfassten möglichen JDBC-Klassen
endet am 16.12.2026 um 14:13:21 MEZ mit Exit 0. Sie misst 2.204 von 3.218 Zeilen (68,4 %) bei 65 %
Untergrenze und 1.329 von 1.994 Zweigen. Die Mindestzahl für 80 % beträgt 2.575 gedeckte Zeilen.
Der Zielrest beträgt in dieser Messkopie 371 Zeilen und auf dem veröffentlichten Hauptstand 419 Zeilen.

Auf demselben Versuchsstand bestanden 558 Vertragsfälle und 143 PostgreSQL-Integrationsfälle.
`make integration-test-blf-persistence-postgresql` endete um 14:17:12 MEZ mit Exit 0.
`make stempel-check` bestätigte um 14:17:46 MEZ die gültigen Stempel und Selbstprobe.
Die Versuchsquellen, Messberichte und JUnit-Sätze sind in `slice-350-outbox-vorab517` gesichert.

### Gemessene JDBC-Schreibzugriffe nach dem kombinierten Versuch

Die Quellmessung mit drei zusätzlichen physischen JDBC-Zugriffen endete auf der Versuchsbasis
`04d2601b4` am 16.12.2026 um 14:35:29 MEZ mit Exit 0. Bei den drei zuvor separat erfassten Klassen misst
das Modul 2.204/3.230 Unit-Zeilen und 1.329/1.990 Zweige. Die drei neuen Klassen halten dieselbe gebundene
PostgreSQL-Verbindung. Auswahl der Kette, fachliches Konfliktergebnis, Limits und Rückgaben verbleiben in den Stores.

| Zusätzliche Klasse | Zeilen | JaCoCo-Zweige | Nativer Träger und Auswertung |
|---|---:|---:|---|
| `JdbcOutboxWrites.kt` | 0/25 | 0/0 | `PostgresOutboxStoreIntegrationTest` und PostgreSQL-`PERS-CT-01`, einschließlich Rücknahme von Markierungen und Batch-Löschungen. Im Versuch separat erfasst. |
| `JdbcRecalculationStandWrites.kt` | 0/19 | 0/0 | PostgreSQL-`PERS-CT-25` in `PersistenzVertragsfaelleTest`, ergänzt durch die Markerfälle in `ObjektUndRelationsspeicherIntegrationTest` und `RegistryObjectPortIntegrationTest`. Im Versuch separat erfasst. |
| `JdbcInstallationAuditInsert.kt` | 0/20 | 0/0 | `AuditSchreibpfadIntegrationTest` und `AuditLesepfadIntegrationTest`. Die inlinierte Diagnoseverzweigung ist im JVM-Bytecode vorhanden. Die Klasse bleibt im Modulzähler. |

Die optionale Konfiguration mit den ersten beiden zusätzlichen Klassen wurde am 16.12.2026 um 14:36:23 MEZ
mit Exit 0 gemessen. Sie ergibt 2.204 von 3.186 Zeilen (69,1 %) bei 65 % Untergrenze. Das Ziel von 80 %
entspricht 2.549 gedeckten Zeilen. Der Rest in der Messkopie beträgt 345 Zeilen. Im veröffentlichten Stand
fehlen 419 Zeilen. Der Starttrigger in §4 und das Abschlussziel aus §2 gelten weiter.

Auf diesem kombinierten Versuchsstand bestanden 558 Vertragsfälle und 143 PostgreSQL-Fälle. Der native
Lauf endete um 14:39:59 MEZ mit Exit 0. `make stempel-check` bestätigte um 14:40:28 MEZ die gültigen
Stempel und Selbstprobe. Die Belege liegen unter `slice-350-outbox-vorab517/weitere-jdbc-entwuerfe`.

### Gemessener Zusatz zum Löschprotokoll

Zwei native Schreiboperationen führen Aufzeichnung und Archivbestätigung auf derselben gebundenen
Verbindung aus. Die Cursorlesung bleibt im ursprünglichen Adapter. Der PostgreSQL-Vertragsfall
`PERS-CT-22` beobachtet Ersteinschreibung, Wiederholung, Bestätigung und das Ausbleiben bereits bestätigter
Einträge. Der kombinierte Versuch auf `04d2601b4` misst für `JdbcObjectDeletionLogWrites.kt` 0/17 Unit-Zeilen
und 0/0 JaCoCo-Zweige. Die Klasse wurde um 14:46:12 MEZ im getrennten JDBC-Zähler gemessen.

Die optionale Unit-Messung mit diesem Eintrag ergibt 2.204 von 3.171 Zeilen (69,5 %) bei 65 % Untergrenze.
Bis zu den für 80 % benötigten 2.537 Zeilen fehlen im Versuch 333 Zeilen. Der veröffentlichte Hauptstand
bezog sich hier auf die Messung mit 2.165 von 3.230 Zeilen und 419 Zeilen Rest.

Auf diesem Stand bestanden 558 Vertrags- und 143 PostgreSQL-Fälle. Der native Lauf endete um
14:50:09 MEZ mit Exit 0. `make stempel-check` bestätigte um 14:50:48 MEZ gültige Stempel und Selbstprobe.
Der Starttrigger in §4 und das Abschlussziel aus §2 bleiben verbindlich.

### Gemessener Zusatz zur Objekthistorie

Zwei vorhandene Unit-Fälle in `PostgresRegisteredObjectStoreTest` prüfen beim Lesen beide Bereichsgrenzen,
ursprüngliche und neue Attributwerte sowie eine Objektversion mit und eine ohne Herkunft. Beim Schreiben
prüft der Fall denselben Transaktionstoken und Mandanten, das registrierte Layout, den zuvor gemeldeten
Versionsschlüssel und den vollständigen Herkunftswert. Der native `ObjectVersionProvenanceIntegrationTest`
prüft die PostgreSQL-Wirkung und die einmalige Ergänzung des Herkunftsbelegs.

Die Unit-Messung mit diesem Zusatz und den sechs separat erfassten JDBC-Klassen endete um 15:05:25 MEZ mit
Exit 0. Sie ergibt 2.211 von 3.175 Zeilen (69,6 %) und 1.330 von 1.990 Zweigen. Bis zu den für 80 %
benötigten 2.540 Zeilen fehlen im Versuch 329 Zeilen. Beide JDKs führen je 17 Fälle der Unit-Suite ohne
Fehler. Das auf `e7c9a657c` veröffentlichte Liefergate von
[Slice 471](../done/wave-011-testabdeckung/slice-471-versionsfrage-und-objektaenderung-in-der-matrix-belegen.md)
misst 2.166 von 3.230 Zeilen (67,0 %). Bis zu den erforderlichen 2.584 Zeilen fehlen 418.

Der kombinierte Versuchsstand trägt 558 Vertrags- und 143 native PostgreSQL-Fälle. Der native
Lauf endete um 15:10:53 MEZ mit Exit 0. `make stempel-check` bestätigte um 15:11:34 MEZ die gültigen
Stempel und die Selbstprobe. Der Starttrigger in §4 und das Abschlussziel aus §2 gelten weiter.

### Gemessener Zusatz zum Audit-Kopf

Zwei zusätzliche Fälle in `PostgresAuditChainStoreTest` prüfen den fehlenden, leeren und befüllten Kopf,
den Lese- und Sperrleseauftrag, die Einrichtung vor dem Sperrleseauftrag sowie Identität und Wurzel als
Eingabe des gebundenen Prüfers. Die PostgreSQL-Abfrage für das gemeinsame Lesebild und ihre Prüfpunktfolge
sind im nativen Prüfumfang enthalten.

Die kumulative Messung auf `04d2601b4` endete um 15:16:06 MEZ mit Exit 0. Beide JDKs führen je zwölf Fälle
der Unit-Suite ohne Fehler. Die optionale Unit-Messung mit den sechs bereits aufgenommenen JDBC-Klassen
im getrennten JDBC-Zähler ergibt 2.223 von 3.184 Zeilen (69,8 %) und 1.335 von 1.992 Zweigen. Bis zu den für
80 % benötigten 2.548 Zeilen fehlen im Versuch 325. Das Liefergate auf `e7c9a657c` weist für den Hauptzweig
418 fehlende Zeilen aus.

Auf diesem Versuchsstand bestanden 558 Vertragsfälle und 143 PostgreSQL-Fälle. Der native Lauf endete um
15:19:43 MEZ mit Exit 0. `make stempel-check` bestätigte um 15:20:30 MEZ gültige Stempel und Selbstprobe.
Der Starttrigger in §4 und das Abschlussziel aus §2 gelten weiter.

### Gemessener Zusatz zum Mandantenregister, Schema und zur Policy-Lesesicht

Der kumulative Versuch auf dem veröffentlichten Hauptzweig-Vorgänger `e30a2a53b` übernimmt den
Audit-Kopf-Versuch mit denselben sechs separat gezählten JDBC-Klassen. Der Wiederholungslauf endete
um 15:59:15 MEZ mit Exit 0 und bestätigte 2.223/3.184 Unit-Zeilen sowie 325 Zeilen Zielrest.

Die drei Mandantenregister-Fälle beobachten Sperrmodi, alle Zustandsfilter, optionale Satzwerte und
getrennte Schreib- und Vergleichsversionen. Der Unit-Lauf endete um 16:02:13 MEZ mit Exit 0 und
misst mit diesem Zusatz 2.247/3.201 Zeilen (70,1 %). Der Zielrest beträgt 314 Zeilen.

Die zusätzliche Schema-Unit prüft unabhängige Primär- und Fremdschlüsselformen an der erzeugten Datei.
Der Historienfall prüft einen unbestimmten berechneten Wert sowie ein fehlendes optionales Attribut.
Die drei Policy-Lesesichtfälle beobachten die gebundene Transaktion, registrierte Typen, gerichtete
Seitenaufrufe und zugehörige Ruhend-Kennzeichen. Der kombinierte Unit-Lauf endete um 16:07:23 MEZ mit
Exit 0. Die vier betroffenen Suiten bestehen je JDK mit zusammen 34 Fällen, darunter acht zusätzliche
Methoden gegenüber dem Audit-Kopf-Versuch.

Die kumulative Messung ergibt 2.279 von 3.206 Zeilen (71,0 %) und 1.401 von 1.992 Zweigen. Bis zu den
für 80 % benötigten 2.565 Zeilen fehlen 286. Die Abdeckungsrechnung berücksichtigt sechs physische
JDBC-Klassen mit zusammen 92 Zeilen im getrennten Zähler. Im veröffentlichten Hauptstand fehlen 418.

Die Vertragsberichte liefern 558 PASS. Der neue PostgreSQL-Lauf belegt 143 Fälle ohne Auslassungen
oder Fehler und endete um 16:11:22 MEZ mit Exit 0. `make stempel-check` bestätigte um 16:11:48 MEZ die
gültigen Stempel und die Selbstprobe. Der Starttrigger in §4 und das Abschlussziel aus §2 gelten weiter.

### Gemessener Zusatz zum Relationsfund und zu Datensatzsperren

Der kumulative Versuch auf `bb5eb8433` ergänzt zwei Unit-Fälle über die bestehende `RecordSql`-Naht.
Der Relationsabruf prüft Quelle, Ziel und gespeicherte Version sowie den fehlenden Treffer. Der Sperrtest
vergleicht gleiche und verschiedene Boolean- und DATE-Schlüssel anhand der gebundenen Advisory-Parameter.
Beide Suiten liefern zusammen 17 bestandene Fälle je JDK. `make coverage-check spec-abdeckung` endete um
16:26:08 MEZ mit Exit 0. Die Messung ergibt 2.282 von 3.206 Zeilen (71,1 %) und 1.403 von 1.992 Zweigen.
Bis zu 2.565 gedeckten Unit-Zeilen fehlen 283. Die sechs separat erfassten JDBC-Klassen und der Nenner
entsprechen dem vorherigen Versuch.

`make contract-test` bestätigt 558 Vertragsfälle. Die erneut gelaufene PostgreSQL-Integration bestätigt
143 Fälle in 152 Sekunden und endete um 16:29:49 MEZ mit Exit 0. `make stempel-check` endete um 16:31:16 MEZ
mit Exit 0.

### Pfadabgleich mit Slice 474

[Slice 474](../done/wave-011-testabdeckung/slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md)
besitzt `unsent`, `unhandled` und `trace` mit ihrer Lesenaht und den Pilot-Tests. Der offene Persistenz-Zuschnitt
trägt die verbleibenden fachlichen Orakel und die Abnahme nach §2. Der Messlauf gleicht die
archivierten Outbox-Quellen und Fälle mit dem veröffentlichten Pilot ab. Die JDBC-Klassenausnahmen zählen gemäß
ihrer jeweiligen belegten Messbasis.

[Slice 478](../done/wave-011-testabdeckung/slice-478-jdbc-bindung-von-outbox-markierungen-und-loeschung-trennen.md)
trägt `markHandled`, `markSent`, `purgeSent` und `eraseTenant` separat. Die Ereignisanlage
bleibt bei Slice 350. Der neue Basisabgleich erfasst die vier Wege samt Orakeln als Lieferbestand und
lässt sie beim Übernehmen archivierter 350-Diffs aus.

[Slice 480](../done/wave-011-testabdeckung/slice-480-bestehende-persistenzpfade-mit-unit-faellen-absichern.md)
trägt die Unit-Fälle für Relationsfund und Altform-Tilgung, typisierte Sperrschlüssel, Schema-Schlüsselformen,
unbestimmte Historienwerte, Audit-Gap-Präzision, migrierte Urhebertexte und leere Policy-Sichten.
Der Startabgleich zählt ihre gemessenen Zeilen zum Lieferbestand. Bis zum Ziel von 80 % fehlen
319 weitere Unit-Zeilen bei 3.233 Zeilen im Modulnenner.


[Slice 482](../done/wave-011-testabdeckung/slice-482-jdbc-bindung-von-zaehlersitzung-und-audit-kopf-trennen.md)
führt den separaten JDBC-Umbau der Zählersitzung, Zählertilgung und Audit-Kopfprojektion. Seine Liefermessung
fließt in den Startabgleich ein. Auf `d119cf5b1` sind 2.313 von 3.240 Unit-Zeilen
abgedeckt (71,3 %). Bis 80 % fehlen 279 gedeckte Zeilen.

[Slice 483](../done/wave-011-testabdeckung/slice-483-grenzen-von-indizes-und-constraints-der-schemaableitung-belegen.md)
belegt weitere Index- und Constraint-Grenzen der Schemaableitung. Die Lieferung erreicht
2.319 von 3.240 Unit-Zeilen (71,5 %). Bis 80 % fehlen 273 gedeckte Zeilen.

### Zuschnitt nach ADR-0116

[slice-489](../done/slice-489-restweg-der-persistenz-zum-zeilenziel-entscheiden.md) misst auf `3744d2605`
2319 von 3240 Zeilen (71.5 %) und teilt die 921 ungedeckten Zeilen in 165 Logik, 50 Messung über JFR und 706 JDBC
([Messbericht](../../adr/belege/0116/messbericht-startmessung.md)). Die Versuche und Entscheidungen oben bleiben
Beleg der Messung. Ihre Rechnungen gegen 80 % und die Vorgabe des Operators vom 2026-12-16 zu 80 % sind Stand vor
der Entscheidung und kein Ziel mehr; es gilt 75 %.
[ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) ist `Accepted` mit Option C; dieser Zuschnitt gilt:

- **Option C (Ziel 75 %).** Das Ziel in §2 ist 75 %.
  1. Ausnahmen nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 für höchstens fünf
     weitere verzweigungsfreie Klassen, zusammen höchstens zehn: `JdbcRecordSql` (19 Zeilen, eigene Datei),
     Schreibteil von `JdbcObjectDeletionLogAccess` (18), Schreibteil von `JdbcRecalculationStandAccess` (15),
     `JdbcCommandBatch` (14, Datei nach dem Klassennamen), `JdbcRecalculationAccess` (11, eigene Datei); Ersatz
     `JdbcCounterSession` (10), `JdbcRecordMetadata` (6), `JdbcRegisteredObjectAccess` (4). §3 nennt vor Code je
     Operation den Fall der Integrationseinheit; die Bedingte JDBC-Ausnahme unten gilt unverändert.
  2. Unit-Fälle für Logik, zuerst die Gruppen mit bestehender oder kleiner Naht: Policy-Lesesicht (12 Zeilen),
     Weitergabe und Anlage der Outbox (12), nicht umgesetzte Operationen des Objektspeichers und Löschbudget in
     `PostgresStores.kt` (10), Fehler- und Standardzweige kleiner Klassen (16); danach Transaktionsklammer (16),
     Mandantenregister (8) und Audit-Kette (13). Mit den fünf Klassen fehlen bis 75 % 54 Zeilen, ein Drittel der 165
     Zeilen Logik, ohne sie 111.
  3. Gate: `make coverage-check` liest die Zeile `ziele:` aus `tools/repo/coverage/untergrenzen.txt` mit dem Eintrag
     `blf-persistence-postgresql 75` und nennt den Abstand zum Ziel des Moduls, mit den Fällen in
     `make coverage-fixtures` und der Sensor-Beschreibung (eigene Zeile der Dateitabelle für Skript, Konfiguration,
     Fixtures und Sensor-Beschreibung). `SPEC-537` Anm. 8 Nr. 5, 6, 7 und 9 und `SPEC-538` legen das
     schon fest; das Gate folgt ihnen. Bis dahin nennt es auch für dieses Modul den Abstand zu 80 %.
  4. Pin: Ein Pin in `.d-check.yml` nach dem Vorbild von `coverage-line-floor` hält die Zeile `ziele:` gleich zum Wert
     in `SPEC-538`; ohne Pin nennt die Sensor-Beschreibung die Grenze, und das Review hält beide gleich.
  5. Ein Eintrag mit dem Wert 80: Ob `ziele:` ihn zulässt oder als Exit 2 abweist, legt dieser Slice fest. Ändert er
     dafür die Spezifikation, bekommt der Spec-Commit ein eigenes Nachreview.
- **Option B entfällt** nach Wahl des Menschen vom 2026-12-17.

**Testnähte.** Die öffentlichen Aufrufer behalten dieselben Konstruktoren und Ports. Fakes der Modulnähte liefern
Daten und beobachtbare Zugriffe unabhängig von JDBC. Vergleiche am Unit-Orakel gelten den fachlichen Argumenten,
Rückgaben und sichtbaren Wirkungen. Die echte SQL-Auswahl, der Treiber und die Transaktionswirkung liegen auf
der Integrationsseite.

- Outbox: Die gebundene lokale Naht erhält Transaktion, Mandant, Seitenschlüssel, Markier- und Löschwerte.
  SQL trägt Sperr- und CAS-Prädikate sowie DB-Ordnung. Die Logik über der Naht erhält die rohen Werte zur
  Trace-Abbildung, Nachricht und Urhebern einschließlich der optionalen Werte und gibt die wirksame Seitenlänge aus.
- Register: Die Naht erhält den Mandanten, Sperrmodus, die ungekürzten Schreibwerte und die erwartete Version.
  Sie liefert rohe Mandantenzeilen und die Anzahl geänderter Zeilen. Sperrbestand, UTF-8-Ordnung und Filterung
  bleiben am realen DB-Träger. `list` prüft den Installationsraum vor der Naht.
- Transaktion (benannt statt gebaut, die Klammer bekam keine Naht): Eine Naht leiht einen lokalen
  Transaktionsträger und erlaubt Beginn, Commit, Rollback und Rückgabe.
  Verifikation der Scope-Weitergabe, Ablauf, Fallunterscheidung und Fehleridentität bleibt über ihr. Die
  physische Verbindung einschließlich der Snapshot-Modi bleibt an der vorhandenen JDBC-Klammer. Die Poolregeln
  nach `SPEC-441` Nr. 2 h) (1) bis (3) tragen die vorhandenen Fälle, soweit deren Orakel sie beobachten.
- Policy: Die Lesesicht verwendet die gebundenen Objekt-/Relationsleser und den vorhandenen Restricted-Port.
  Unit-Fakes beobachten Scope, Richtung und Seitengrenze auf diesem lokalen Vertrag. Benannt statt gebaut: eine
  monotone Zeitquelle und eine Naht der Budgetlogik für Savepoint, Frist, Wiederherstellung und Rückgabe gebundener
  Leser.
  JDBC-Proxy und Metadatenbindung bleiben als physische Zugriffsgrenze. Bestehende JDBC-Proxy-Tests aus 419
  bleiben Bestandsprüfungen, die neuen Verzweigungsfälle laufen gegen die lokalen Nähte.
- Mandantenbereinigung: Die lokale Löschnaht erhält deklarierte Tabelle, Mandant und verbleibende Anzahl. Sie
  liefert die tatsächlich entfernte Anzahl für die weitere Aufteilung. Tabellenwahl, Gesamtgrenze und Summe
  liegen in `RecordErasure`, die Datenbankwirkung am vorhandenen Adaptervertrag.

### Startabgleich nach ADR-0116

Stand `e1bb8d1f4` (Zweig `slice-350`, gleich `main`), eigener Arbeitsbaum: `make test` Exit 0, danach
`make coverage-check` Exit 0. `blf-persistence-postgresql`: 2319 von 3240 Zeilen (71.5 %), 1413 von 1988 Zweigen,
Untergrenze 70 %, Abstand zum Ziel 80 % im Bericht 8.5. Das ist der Stand der Startmessung der
[ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md); die Einteilung der 921 ungedeckten Zeilen in
deren Belegen gilt unverändert.

Rechnung: Mit den fünf Ausnahmen unten (77 Zeilen, alle ungedeckt) sinkt der Nenner auf 3163; 75 % verlangen
`ceil(0,75 × 3163) = 2373` gedeckte Zeilen, es fehlen 54. Die Logik-Gruppen unten setzen zusammen etwa 60 Zeilen an,
mehr als 54 und weniger als die Obergrenze von 165. Der Startabgleich hält damit die Bedingung aus §4; die
Rückführung `in-progress` → `next` greift nicht. Den tatsächlichen Zuwachs und Nenner misst der Lauf nach dem Umbau.

**Ausnahmen nach [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Nr. 2.** Jede Klasse liegt
danach in einer Datei nach ihrem Namen, trägt nur Anweisung, Bindung und Spaltenzuordnung, hat keinen Zweig und
zählt keine gedeckte Zeile aus `make test`. Mit den fünf bestehenden sind es zehn Klassen, die größte hat 22 Zeilen.

| Klasse (neue Quelldatei) | Zeilen | Operation | Fall der Integrationseinheit ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6) |
|---|---:|---|---|
| `JdbcRecordSql` (`JdbcRecordSql.kt`) | 19 | `query`, `update` | `RecordstoreUndMandantensatzIntegrationTest`, `PERS-CT-10` in `PersistenzVertragsfaelleTest` |
| | | `updateEach` | Gleichheitsformen des registrierten Objektspeichers in `RegistryObjectPortIntegrationTest` |
| | | `execute` | Schlüsselsperren in `PostgresRecordValuesIntegrationTest`, `PostgresCommandLockIntegrationTest` |
| | | `savepoint`, `release`, `rollback` | Seitensperre mit geänderter Seite (`page_changed`) in `PostgresRecordValuesIntegrationTest` |
| `JdbcObjectDeletionLogWrites` (`JdbcObjectDeletionLogWrites.kt`), Schreibteil von `JdbcObjectDeletionLogAccess` | 18 | `record`, `confirm` | `PERS-CT-22` in `PersistenzVertragsfaelleTest` |
| `JdbcRecalculationStandWrites` (`JdbcRecalculationStandWrites.kt`), Schreibteil von `JdbcRecalculationStandAccess` | 15 | `record` | `PERS-CT-25` in `PersistenzVertragsfaelleTest` |
| `JdbcCommandBatch` (`JdbcCommandBatch.kt`) | 14 | `purge`, `eraseTenant` | `PostgresCommandStoreIntegrationTest`, Löschen des Mandanten im `CommandStore`-Vertrag |
| `JdbcRecalculationAccess` (`JdbcRecalculationAccess.kt`) | 11 | `sql`, `queryObjects` | `PERS-CT-12`, `PERS-CT-24`, `PostgresRecalculationIntegrationTest` |

Der Lesepfad mit Zeilenschleife (`pending` bzw. `read`) bleibt in der bisherigen Klasse und im Nenner. Beleg der
Zuordnung ist ein Lauf der Integrationseinheit mit Agent auf dem Lieferstand: Jede der fünf Klassen hat dort jede Zeile
gedeckt; §7 nennt ihn. Fehlt einer Zeile der Fall, entsteht er in der Integrationseinheit, sonst bleibt die Klasse im
Nenner und ein Ersatz aus Nr. 2 der ADR tritt ein.

**Logik-Fälle nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7.** Fälle gegen Fakes der
Nähte des Moduls; kein neuer Fall verwendet ein Double von JDBC. Keiner der Ports dieser Gruppen ist in `make test` mit
einem gebundenen Double aus dem Testkit angebunden; die Fakes setzen interne Nähte um, nicht Ports
([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)).

| Gruppe | Naht | Zeilen (Schätzung) | Spec-Stelle des Orakels |
|---|---|---:|---|
| Nicht umgesetzte Operationen von `PostgresObjectStore` | `openAccess` statt `tx.jdbc`, die Geltungsprüfung bleibt in der JDBC-Fassung | 14 | Grenze im KDoc der Klasse, `SPEC-441` Nr. 2 g) |
| Weitergabe der Outbox | interner Konstruktor mit `OutboxReader` und `OutboxWriter` | 7 | `SPEC-441` Nr. 5 |
| Policy-Lesesicht | interner Konstruktor mit Lesern für Objekte und Relationen und mit der Budgetklammer | 12 | `SPEC-388` Nr. 7 a) bis e) |
| Löschbudget und `eraseTenant` des Satzspeichers | Löschnaht je Tabelle für `RecordErasure`, Öffner im Satzspeicher | 9 | `SPEC-446` Nr. 3 i) |
| Konstruktoren ohne Argument | keine | 4 | — (Bau ohne Orakel einer Festlegung) |
| Fehler- und Standardzweige kleiner Klassen | keine (reine Funktionen) | 12 | je Fall die Stelle des Formats |

Die Zeilenzahlen sind Schätzungen aus der Einteilung; gezählt wird nach dem Lauf. Reicht der Zuwachs nicht, kommen
Transaktionsklammer, Mandantenregister und Audit-Kette nach dem Zuschnitt hinzu.

**Gate.** `tools/repo/coverage-check.sh` liest die Zeile `ziele:` nach `SPEC-537` Anm. 8 Nr. 5, nennt je Projekt Ziel
und Abstand in Ausgabe und Bericht (`ziel` je Befund) und endet mit Exit 2 bei einem Eintrag ohne Projekt mit
Hauptcode, an einem Projekt mit `testkit`, außer Ordnung, doppelt, mit einem Wert über 100 und mit dem Wert 80.
`make coverage-fixtures` trägt dazu je einen Fall.

- Zuschnitt Nr. 4: Pin. Der Wert in `SPEC-538` steht als Code-Span in der Form der Zeile `ziele:`; ein Pin
  `coverage-line-target` in `.d-check.yml` hält beide gleich wie `coverage-line-floor`.
- Zuschnitt Nr. 5: Ein Eintrag mit 80 ist Exit 2. Die Zeile nennt allein Projekte mit einem anderen Ziel als 80 %
  (`SPEC-537` Anm. 8 Nr. 5); ein zweiter Ort für dasselbe Ziel wäre eine zweite Form desselben Zustands. Die
  Festlegung schärft Nr. 5, 6 und 9 und `SPEC-538` und steht in einem eigenen Spec-Commit mit Nachreview.

**Fall → Ziel.** Kein Fall entfällt oder zieht um; die bestehenden Fälle von `RecordErasureTest` bleiben und
rufen `erase` über die neue Naht.

**Umgesetzte Nähte und Fälle.** Die Gruppen der Tabelle oben sind umgesetzt; abweichend von der Schätzung:

| Gruppe | Naht, wie gebaut | Fälle | Spec-Stelle des Orakels |
|---|---|---|---|
| Policy-Lesesicht | interner Konstruktor mit Satz- und Objektspeicher; Zählung und Seiten der Relationen über die Satznaht (`RecordSql`), Objektseiten über `RegisteredObjectAccess`; Budgetklammer unverändert | Kennzeichen ruhend je Relation, ohne Quelle keines, abweichende Zahl der Kennzeichen, fremde Transaktion am Budget ohne Lauf, Objektseite, fehlendes Objekt der Seite, Zählung je Richtung | `SPEC-388` Nr. 7 |
| Nicht umgesetzte Operationen des Objektspeichers | `openAccess`, dann `UnsupportedOperationException` | sieben Operationen; die Geltungsverletzung des Öffners geht unverändert durch | Grenze im KDoc, `SPEC-441` Nr. 2 g) |
| Outbox | interner Konstruktor mit `OutboxReader` und `OutboxWriter` | Weitergabe von Lesen und Schreiben, ungültiges JSON der Urheber | `SPEC-441` Nr. 5 |
| Löschbudget | `TableErasure` je Tabelle, Öffner `openErasure` im Satzspeicher | Restbudget und Halt, leere Tabellen, Summe über den Satzspeicher, ohne deklarierte Tabellen | `SPEC-446` Nr. 3 i) |
| Sperren | `AdvisoryLockKeys` (Mandant, Zähler), `TenantLockText` (Spalte `locks`) | Schlüssel gegen eigene SHA-256-Rechnung, Textform und Rundweg | `SPEC-441` Nr. 3 d) |
| Kleine Klassen | keine | Geltungsraum von `list` und Audit-Kette, Ereignis ohne Zeit, Standardpool, Primärschlüssel von `blf_tenant`, doppelte Spalte, Durchreichen anderer SQL-Fehler, `bytea`, unbestimmte und pseudonymisierte Parameter | je Fall die Stelle |

Transaktionsklammer und Budgetlogik blieben ohne neue Naht; der Zuwachs reicht ohne sie.

**Gemessener Stand.** `make test` Exit 0, danach `make coverage-check` Exit 0: `blf-persistence-postgresql` 2396 von
3175 Zeilen (75.4 %), 1478 von 1990 Zweigen, Abstand zum Ziel 75 % 0.0, die zehn JDBC-Klassen ohne Zweig. Die Regel
ergibt die Untergrenze 75; Spezifikation und Konfiguration sind angehoben.

**Integrationsbeleg der Ausnahmen.** `make integration-test-blf-persistence-postgresql` Exit 0 auf `890d96e0a`. Ein
Lauf derselben Einheit mit Agent (`OPENIAM_DURCHSTICH_ABDECKUNG`, `tools/repo/integration-test.sh integration`) in
einer Wegwerfkopie von `5c66dcd2b` (Hauptquellen gleich `890d96e0a`), ausgewertet mit
`openiam.abdeckung.Abdeckung auswerten` und der Ausnahmeliste: `JdbcRecordSql` 19/19, `JdbcObjectDeletionLogWrites`
18/18, `JdbcRecalculationStandWrites` 15/15, `JdbcCommandBatch` 14/14, `JdbcRecalculationAccess` 11/11 Zeilen, je
0 Zweige. Kein Ersatz aus Nr. 2 der ADR tritt ein.

### Zustands- und Satztabelle

| Stelle und Eingangszustände | Unit-Orakel | Reale Probe oder Grenze |
|---|---|---|
| `SPEC-026`, `SPEC-094` (lokaler Teil), `SPEC-441` Nr. 2 a/c/e/f), Nr. 5. Rückkehr, Wurf oder fehlende Commit-Bestätigung. | Benannt statt gebaut: kein neuer Unit-Fall, die Transaktionsklammer bekam keine Naht. Der Bestand in `PostgresUnitOfWorkTest` hält Commit und Rollback am selben Träger aus dem Vorrat. | `PERS-CT-01` (`UnitOfWorkContract`, `OutboxStoreContract` in `PersistenzVertragsfaelleTest`) beobachtet Rücknahme. Gemeinsamen Zustellablauf tragen Anwendungsfälle. |
| `SPEC-441` Nr. 2 b/d/g/h), `SPEC-300` Nr. 5 und 6. Passender und fremder Mandant, Installation, laufendes, verschachteltes und beendetes Token. Leihe fehlt, Konflikt, Verbindungsfehler vor bzw. während Commit. | Benannt statt gebaut für die Arbeitseinheit: `OUTCOME_UNKNOWN` und die `ScopeViolation` der Arbeitseinheit haben keinen Unit-Fall. Der Bestand in `PostgresUnitOfWorkTest` hält `CONFLICT` und `UNAVAILABLE` und dass `work` ohne freie Verbindung nicht läuft. Neu geprüft ist der Geltungsraum an den Speichern: Objektspeicher, Mandantenliste und Audit-Kette weisen vor dem Zugriff ab. | `PERS-CT-03` nutzt `CommitFehler` mit PostgreSQL; `PERS-CT-18` der Outbox und des Registers halten die Geltungsräume. Die Gültigkeit im ausführenden Faden ist Vertragsgrenze ohne zugesagten Fehlertyp. Treiber-SQLSTATE und besondere Poolzweige bleiben bei 448 Nr. 17. |
| `SPEC-441` Nr. 3 d/e/f), `SPEC-301` Nr. 1 d/e). Fund fehlt oder besteht, drei Sperrmodi, alle vier Zustände und ungefiltert. Version passt, ist alt oder fehlt. Offene und geschlossene Sperrintervalle, optionale Zeit-/Schlüsselwerte fehlen oder sind gesetzt. | Benannt statt gebaut für Sperrmodus, Filter, Schreibwerte, CAS-Version und `false` bei null Treffern: das Register hat keine Naht. `PostgresTenantRegistryTest` hält `list` allein in `INSTALLATION` und die Speicherform von `locks`, `AdvisoryLockKeysTest` die Sperrschlüssel von Mandant und Zählern. | `TenantRegistryContract` (`PERS-CT-01/11/18`, `ISO-07`) und der Präzisionsfall in `PersistenzVertragsfaelleTest`; Vorrang und Wiedereintritt in `PostgresTenantLockIntegrationTest`. `PersistenzSignaturenIntegrationTest` hält den Zustandsfilter und die UTF-8-Byteordnung. |
| `SPEC-441` Nr. 5, `SPEC-402` Nr. 3 b/g). Ohne Bearbeitung/Versand, bearbeitet, versandt, unbekannte oder nur in B vorhandene Kennung. Älteres, gleiches und neueres `occurredAt`; gleicher Zeitpunkt mit unterschiedlichen Kennungen und Anker. | `PostgresOutboxReadTest` hält die Wahl des Zugriffs für erste Seite und Fortsetzung, Anker und Limit am Zugriff, das Überspringen fehlender Urheber, die Projektion von Ursprüngen und Headern, die Einzelspur ohne Nutzinhalt, ungültiges Ursprungs-JSON und die Weitergabe des Speichers; `PostgresOutboxWriteTest` beide Markierungen mit voller Zeit und gemeldeter Wirkung. Die Prädikate der Markierungen und das erste CAS trägt die Integration. | `OutboxStoreContract` (`PERS-CT-05/13/18/23`, `ISO-01/03/06`), `PostgresOutboxStoreIntegrationTest` für genaue Seiten-/Zeitwerte, unveränderte Inhalte bis zur Bestätigung und entfernte Nutzdaten danach. |
| `SPEC-441` Nr. 5 a/b) und Nr. 4 d). Versandzeit vor, auf und nach Fristgrenze bzw. nicht vorhanden. Limit unter Bestand, Rest oder leer. Gleiche fachliche Schlüssel in A und B. | `PostgresOutboxWriteTest` hält Grenze, Mandant und Limit am Löschzugriff, die tatsächliche Löschzahl und ein nichtpositives Limit ohne Anweisung. Unbekannte und nur fremd vorhandene Kennungen bei `trace` und Markierung trägt die Integration. | `PERS-CT-23`, `PostgresOutboxStoreIntegrationTest` (exakte Grenze), `OutboxUndNeuberechnungsspeicherIntegrationTest` (begrenztes `eraseTenant` und Trace). Physische Teilspalten und Legacy-Form als technische Integrationsbelege aus 426. |
| `SPEC-388` Nr. 7 a) bis d), `SPEC-385` Nr. 10 und 11. Mandant A/B mit gleicher Kennung, ungleicher Scope, Installation, unbekannter Typ oder Datensatz, beide Enden, Seite mit/ohne Quelle ruhender Relationen. | `PostgresPolicyDataSourceTest` hält leere Installationssicht, unregistrierte Typen, gebundene Transaktion und Mandant an Objektseite, Zählung und Relationsseite je Richtung mit Anker und Limit sowie `dormant` mit und ohne Quelle. `UndeterminedValue` und Pseudonymform hält `PDS-CT-04`. | `PDS-CT-01` bis `PDS-CT-05` und `ISO-01` über `PolicyDatenSicht` in `PersistenzVertragsfaelleTest`. Der echte Lesestand bei konkurrierendem Commit ist in `TenantPolicyGraphDurchstichTest` beobachtet. |
| `SPEC-388` Nr. 7 e), `SPEC-385` Nr. 6. Positive Restfrist bzw. Ablauf, kürzere Aufruferfrist, Katalog/Metadaten und Datenlesung, erfolgreiche und abgebrochene Lesung, Transaktionskonflikt. | Benannt statt gebaut: Restfrist je Zugriffstyp, kürzere Aufruferfrist und Ablauf haben keinen Unit-Fall, die Budgetlogik bekam keine Naht. `PostgresPolicyBudgetTest` hält, dass bei gescheiterter Wiederherstellung `UNAVAILABLE` und ein Verbindungsfehler als `SQLException` den Transaktionsträger erreichen; neu bricht ein Budget ohne Transaktion des Adapters vor der Arbeit ab. | `TenantPolicyGraphDurchstichTest` belegt blockierte Graphlesung, kürzere Frist, wieder nutzbare Transaktion und Konflikt. §3 unten nennt die Grenze der Adapterfälle. Fachliche Aufwandszählung bleibt im Policy-Kern. |
| `SPEC-446` Nr. 3 i). Leere und befüllte Tabellen mit Abhängigkeiten, Budget reicht ganz oder teilweise. | `RecordErasureTest` belegt im Bestand Reihenfolge und Zyklusabweisung. Neue Fälle prüfen Restbudget, Summe und Ende bei ausgeschöpftem Budget. | `PERS-CT-10` in `PersistenzVertragsfaelleTest` beobachtet tatsächliche Löschung über verweisende Tabellen. `RecordstoreUndMandantensatzIntegrationTest` belegt das wiederholte Löschen mit Limit und den Erhalt des fremden Bestands. |
| `SPEC-385` Nr. 10, `SPEC-386` Nr. 6 und `SPEC-441` Nr. 2 a/c/h), Nr. 3 a). Lesestand bei Rückkehr und Aufruferfehler. | `PostgresCounterSessionTest` hält den Sperrerwerb vor dem Lesen, die gehaltene Sperre bis nach Rücknahme und Wiederherstellung, die Freigabe und die Fehlerweitergabe bei Lese-, Freigabe- und Abbruchfehler. | `TenantModelPostgresTest` beobachtet Warten und neuen Stand nach Commit. `PostgresCounterStoreIntegrationTest` beobachtet die transaktionsgebundene Zählersperre. `TenantPolicyGraphDurchstichTest` beobachtet die Konsistenz des begonnenen Lesestands. |
| `SPEC-256` Nr. 3, 4 und 11, `SPEC-470` Nr. 5 b), 6 und 9. `max` ist 1 oder hat einen anderen Wert, die Spaltenfolge des Fremdschlüssels entspricht dem Primärschlüssel oder ist vertauscht. | `PostgresSchemaTest` hält die Folge `[tenant_id, id]` (`Schema enthält physische Typen und mandantengebundene Schlüssel`) und die Abweisung des Verweises mit vertauschter Folge (`Schemaableitung weist fehlerhafte Primär- und Fremdschlüssel der Modulressource gezielt ab`). Den eindeutigen Quellindex bei `max` 1 und den nicht eindeutigen bei anderem `max` hält `DdlFixtureTest` im bytegenauen Vergleich der Fixtures; einen eigenen Fall dafür gibt es nicht. | `DdlFixtureTest` vergleicht den neutralen YAML-Stand bytegenau. `PostgresSchemaIntegrationTest` prüft die DB-Schlüssel und den Attributindex. |

Im Mandantenregister belegen die `list`-Fälle die Byteordnung an Großbuchstaben, `_` und Kleinbuchstaben, die als
Kennungen nach `SPEC-301` Nr. 1 a) zulässig sind. `PERS-CT-11` prüft zusätzlich die Reihenfolge der gefilterten Liste.
Die Pflichtfälle `PDS-CT-01` bis `PDS-CT-05` beobachten die Speicherlesung in der PostgreSQL-Integration.
`PolicyDatenSicht` delegiert die Speicherleser über `PolicyReadView`. Einen Adapterfall für `withinPolicyBudget`
liefern diese Fälle nicht. Der kompositionsweite Fall `TenantPolicyGraphDurchstichTest` beobachtet die Frist der
Graphlesung, `TenantModelPostgresTest` (`kalter Modellkatalog verwendet nach verzögerter Metadatenabfrage nur seine
Restfrist`) die Restfrist des Katalog- und Metadatenzugriffs; einen Unit-Fall dafür gibt es nicht.

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Gegenprobe, die den
zugesagten Fehlerausgang am richtigen Träger beobachtet. Bereits beobachtete Gegenproben behalten ihren
Prüfstand als Beleg. Für eine ausgewählte Code-Mutation gilt der getrennte Prüfstand nach `AGENTS.md` §6.

**Bedingte JDBC-Ausnahme.** Die konkret übersetzte Zugriffsklasse trägt nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 nur Abfragen und Spaltenzuordnung
und hat nach JaCoCo 0 Zweige. Die Integrationseinheit von `blf-persistence-postgresql` belegt nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 jede ausgelagerte Operation. Der Adapter steht
in `SPEC-542` Anm. 10 Nr. 9 bei den umgestellten Adaptern. §3 nennt vor Code für jede geplante Ausnahme die
Quelldatei und je Operation den beobachtenden Adapterfall. Ein fehlender Fall entsteht in der Adapter-Integration,
soweit der Lauf die Ausnahme für diese Klasse benötigt. Logiktragende Klassen und Klassen ohne vollständigen
Adapterbeleg bleiben im Nenner. Der erste tatsächliche Ausschluss in der Welle trägt Eintrag samt Quelldateipfad
und Grund, Auswertung und Bericht sowie `SPEC-537` und `SPEC-539`. Der Prüfsatz hält eine gültige Klasse und
Exit 2 für eine Klasse mit Zweig, einen leeren Klassentreffer oder ein unzulässiges Modul. Der Startabgleich prüft,
ob `main` die Auswertung für Klassenausnahmen trägt. Besteht die Bindung, prüft sie den begründeten Eintrag.
Für den ersten Ausschluss gilt die Zuweisung aus [Welle §5](../done/wave-011-testabdeckung/wave-011-testabdeckung.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`).
[slice-328](../done/wave-011-testabdeckung/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/` und [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-340](../done/wave-011-testabdeckung/slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md)
liegt in `done/` und der Modul-WIP-Platz
nach Welle §5 ist frei. Die konkurrierenden Arbeiten
[slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) und
[slice-279](../open/slice-279-produktive-rueckfuehrung-anbinden.md) liegen außerhalb von `in-progress/`. Der
Startabgleich
in §3 nennt Commit, Messwerte, Rest und belastbare Integrationsträger. Der Start setzt voraus, dass der fachlich
belegbare Zuschnitt das in §2 geforderte Ziel rechnerisch erreichen kann.
[slice-489](../done/slice-489-restweg-der-persistenz-zum-zeilenziel-entscheiden.md) liegt in `done/`. Das Ziel
in §2 ist 75 % nach [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md); ihr Zuschnitt in §3 gilt.

**Rückführungen vorab:**

- `in-progress` → `next`. Die belegbaren Zeilen im Schnitt reichen rechnerisch nicht für den Modulrest oder eine
  notwendige Naht überschreitet die in §3 benannte Grenze. Der Planner schneidet anhand von Zeilen, Portzusagen
  und Testträger neu. Eine konkret benannte Spec-Lücke mit Träger wird in §7 ausgewiesen.
- `in-progress` → `open`. Ein paralleler Slice aus `wave-004-kern` ändert die Adapterkomponente. Der Lauf wartet
  auf deren Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün und `make coverage-check` bestätigt für
`blf-persistence-postgresql` mindestens 75 % Unit-Zeilenabdeckung. Die Closure-Notiz verankert Review und
Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst. Jedes Risiko erhält genau einen Ausgang.

- Die Startmessung weist mehr Modulrest aus, als der Schnitt mit tatsächlich belegbaren Zeilen erreichen kann.
  §3 nennt Restgröße und Klassen. §4 bindet den Start und die Rückführung an die rechnerische Reichweite.
- Eine Datenbankabfrage oder blockierende Leseart hat am späteren Schnitt keinen vollständigen realen Beleg.
  §3 nennt die betroffene Operation und ihren tatsächlichen Träger. Die Klasse bleibt im Nenner, solange der
  Integrationsträger die Operation nicht abdeckt.
- Eine beobachtete Abweichung widerspricht einer Zusage. §7 nennt den betroffenen Satz und den Träger.
  Beim Bestandsformat der Outbox und bei den SQLSTATE-/Pooldetails gilt der Abgleich mit slice-448 Nr. 8 und 17.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Ergebnis:** `make coverage-check` meldet auf dem Closure-Stand für `blf-persistence-postgresql` 2396 von 3175 Zeilen
(75,4 %), Untergrenze und Ziel 75 nach [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md); Start
waren 2319 von 3240 (71,5 %). Neue Unit-Fälle hinter internen Nähten (Policy-Lesesicht, Objektspeicher, Outbox,
Löschbudget, Sperrschlüssel und Sperrliste); fünf weitere JDBC-Klassen in `tools/repo/coverage/jdbc-ausnahmen.tsv`
mit je 0 Zweigen und Integrationsträger je Operation in §3, zusammen zehn, die Grenze aus Nr. 2 der ADR. Das Gate liest
die Zeile `ziele:` mit Exit 2 für jede Fehlform, auch leere Einträge, und je einem roten Beispiel.

**Belege:** [Review](../../../reviews/2026-12-17-slice-350-review.md) mit Nachreview der Spec-Commits `25627ac22`,
`5c66dcd2b` und `0c8373fc7` (ohne Befund) und Nachschau auf `94693cd8b` (nicht blockierend; N-1 bis N-3 geschlossen in
`a6aea24a0`) · [Verifikation](../../../reviews/2026-12-17-slice-350-verifikation.md) auf `edc46612c`, F-1 bis F-4
geschlossen. Mutationen je neuem Fall und je neuer Gate-Prüfung einmal rot gesehen (Bericht des Implementers in
Review und Plan §3). `make gates` grün auf `ddda35107` und auf dem Stand für `main`; `make
integration-test-blf-persistence-postgresql` PASS, Stempel committet. Der Diff ändert keinen Auslöser nach `SPEC-542`
Anm. 10 Nr. 7 (Verifikation Punkt 8); E2E-Läufe entfallen.

**Risiken:** Reichweite des Schnitts — **entfallen**, das Ziel ist erreicht. Datenbankabfrage ohne realen Beleg —
**entfallen**, jede ausgenommene Operation hat ihren Integrationsfall, der Agentenlauf deckte jede Zeile. Abweichung
gegen eine Zusage (Outbox-Format, SQLSTATE- und Pooldetails) — **weiter offen** beim Abgleich in slice-448 Nr. 8 und
17. Neu: Das Ziel ist mit Abstand 0,0 erreicht; eine weitere ungedeckte Zeile senkt den Wert unter 75, die
Untergrenze 75 hält das Gate.

**Steering-Loop:** Ein Tag nennt nur, was der Rumpf des Falls ausführt; eine Zusage über eine Methode, die der Fall
nicht ruft, steht im KDoc mit dem Fall, der sie hält. Die Regel steht schon in
`.claude/commands/implement-slice.md` Schritt 18; der Fund bestätigt sie.

**Register:** neue Belege in `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (F-1, Verifikation F-2) und
`BEO-ALL/plan-tabelle-neben-dem-code` (Verifikation F-1, N-1). Verifikation F-5: Die Konsequenz von
[ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) sagt „kein Fall prüft SQL-Text“; die Fälle der
Policy-Lesesicht prüfen über `RecordSqlProbe` den SQL-Text wie über hundert Fälle des Bestands. Die Entscheidung (Ziel
75 %, Grenze zehn Klassen) berührt das nicht; die Konsequenz prüft der Trigger-Audit der Closure von
[wave-015-restabdeckung](../wave-015-restabdeckung.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/verhalten-erst-im-ganzen-weg` führt die beobachtbare
Grenze zwischen Unit-Fall und Datenbankwirkung. `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` führt die Grenze des
tatsächlichen Orakels je Fall. Die Regel zu `BEO-ALL/tragende-stelle-ohne-fall` ist in Welle §5 verkörpert und
gilt im Slice je Bedingung, Mandant und Geltungsraum.

Alle berührten Sub-Areas GF.
