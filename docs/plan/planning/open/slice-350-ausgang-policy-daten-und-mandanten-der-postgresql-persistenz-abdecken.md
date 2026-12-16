# Slice slice-350: Ausgang, Policy-Daten und Mandanten der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6.

**Berührte Spec-Stellen:** `SPEC-026` · `SPEC-094` (lokaler Commit) · `SPEC-300` Nr. 5 und 6 ·
`SPEC-301` Nr. 1 d) und e) · `SPEC-402` Nr. 3 · `SPEC-441` Nr. 2, Nr. 3 d) bis f), Nr. 4 d) und Nr. 5 ·
`SPEC-385` Nr. 6, 10 und 11 · `SPEC-388` Nr. 7 · `SPEC-537` (bedingt) · `SPEC-539` (Untergrenzen).

**Verantwortlich:** —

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
Transaktionsklammer sowie zur gebundenen Policy-Lesesicht. Die Integration beobachtet die tatsächliche
Datenbankwirkung der Transaktion, Sperren, Prädikate, Seitengrenzen und der befristeten SQL-Lesefrist.

**Ist und Ziel:** Die Vorabmessung in §1 von
[slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md#1-ziel-und-abgrenzung)
nennt den Ausgang der PostgreSQL-Reihe. Der Slice ist ihr letzter Messpunkt.
Nach [slice-340](slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) erfasst er in §3 den Modulwert,
die Untergrenze und die ungedeckten Zeilen des eigenen Gegenstands neu. Das Ziel von 80 % misst allein `make test`
nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md). Die Untergrenze folgt der Empfehlung aus
`make coverage-check` gemäß [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
Nr. 7. §§3 und 4 binden die Erreichbarkeit an diese Startmessung und die tatsächlichen Portzusagen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Anwendungsfall führt Mutation, Audit, Aufträge und Outbox im Transaktionsskript; `OutboxPublisher` und die
  Provisionierung tragen Zustellung und Wiederholung nach `SPEC-026` und `SPEC-094`. Der Speicher hält dieselbe
  bestätigte Transaktion und die definierten Lese- und Markierungsoperationen. Die Lifecycle-Übergänge aus
  `SPEC-301` entscheiden die Mandanten-Anwendungsfälle; hier liest und schreibt der Adapter den vorgegebenen
  Mandantensatz.
- Registrierte Objekte und Relationen bleiben bei
  [slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) und
  [slice-338](../in-progress/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md).
  Satzspeicher, Aufträge, Berechnungsstände/Zähler, Audit und Tresor bleiben in ihren Modul-Slices der Reihe.
  Hier gelten diese Speicher als Bindungen der Lesesicht oder Transaktionsbelege. Die Policy wertet Regeln, Pfade,
  Modell und deterministischen Aufwand in `blf-policy` aus. Der PostgreSQL-Adapter begrenzt die blockierende
  Datenlesung nach `SPEC-388` Nr. 7 e).
- `PostgresConnectionPool` bleibt die vorhandene Verbindungsquelle. Neue Transaktionsfälle beobachten Leihe,
  Rückgabe und fehlgeschlagene Leihe an der Klammer. `PostgresJfr` und `PostgresMessmarken` tragen die Messung der
  Welle §6. Technische Bestandsform der Outbox-Zeitspalten, konkrete SQLSTATE-Zuordnungen und besondere Poolzweige
  haben ihre Klärung in
  [slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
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

- [ ] Ausgang: Die Fallmatrix in §3 belegt unveränderte Nachricht/Urheber/Prüfwert, Leseauswahl und Seitenschlüssel,
      Markierung mit definiertem Ergebnis, Trace und begrenzte Aufbewahrung bzw. Löschung. Die reale Integration
      bestätigt atomaren Rollback und die Mandanten- und DB-Grenzen.
- [ ] Mandanten und Transaktion: Die Fallmatrix belegt Port-Geltungsräume, Mandantensatz einschließlich Zeitwerten
      und Sperrintervallen, Versionsvergleich sowie den Abschluss, Rollback und die Fehlergrenzen der Arbeitseinheit.
      Die Integration hält Sperrkonkurrenz, tatsächlichen Commit und den gemeinsamen Rollback.
- [ ] Policy-Daten: Die Fallmatrix belegt gebundenen Scope, Objekte, Lesegrenzen, beide Relationsrichtungen, ruhende
      Relationen und die Restfrist mit Wiederherstellung. §3 benennt die Adapterfälle für die Speicherlesung und die
      E2E-Fälle für den kompositionsweiten Lesestand und die blockierte Graphlesung.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt pro Satz und Grenzpaar den Unit-Fall, einen bestehenden Integrationsträger
      oder die begründete Grenze. Die Erwartungen folgen Lastenheft und Spezifikation.
- [ ] Abdeckung: §7 enthält die Messung auf dem Closure-Stand mit Zielabstand 0 oder den konkret vermessenen Rest mit
      getragener Spec-Lücke. `SPEC-539` und `tools/repo/coverage/untergrenzen.txt` führen dieselbe bestätigte
      Untergrenze. Sie folgt der Sperrklinke gemäß
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7. Eine Erhöhung
      hat eine Zeile in der Spec-Historie und der Sensor meldet danach keinen höheren Wert.
- [ ] Eine JDBC-Klassenausnahme erfüllt §3. Ihr erster tatsächlicher Eintritt trägt Gate-Bindung,
      Festlegungsstellen und Gegenproben. Ohne Eintritt bleibt die Klasse im Nenner.
- [ ] Mutationsproben: Jede tragende Bedingung, jedes Glied und jede Grenze im Gegenstand erhält einen einzeln
      beobachteten roten Fall im eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
      §3 enthält Stelle, Mutation und Ausgang einschließlich eines Trägers für eine offene Spec-Lücke.
- [ ] Scope-Diff in §7: Testquellen, geplante Modulnähte, Messkonfiguration und zugehörige Dokumente, Matrix
      sowie die im Lauf geschriebenen Stempel folgen der Dateitabelle. Ports und öffentliche Konstruktoren behalten
      den Vertrag; eine erste JDBC-Ausnahme hat den bedingten Dokumentations- und Gate-Diff aus §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, deren Aussage sein Orakel prüft
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5).
      `make spec-abdeckung` endet ohne Formbefund; die Matrix ist nach dem letzten Merge von `main` erzeugt und
      committet. Den Unit-Bestand hat
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) abgeglichen.
- [ ] `make gates` ist grün; `make stempel-check` meldet gültige Integrations- und Generatorstempel. Bei einer
      ungültigen Einheit laufen `make contract-test` und `make integration-test`; der Lauf committet die erzeugten
      Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — die Datei-Tabelle liefert die Pfad-Kandidaten für §8.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (Outbox, TenantRegistry, UnitOfWork, Policy-Lesesicht und Lesefrist) | neu, update | Vertragsorakel aus der Zustands- und Satztabelle |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | bedingt | Fehlendes PostgreSQL-Orakel für einen ausgelagerten Zugriff im Gegenstand |
| `PostgresOutboxStore.kt` und lokale Naht im Adapterpaket | update | Nach Mandant und Transaktion gebundene Einfüge-, Lese-, Markierungs- und Löschoperationen; rohe Spaltenwerte vom Zugriff trennen |
| `PostgresStores.kt` (allein `PostgresTenantRegistry`) und lokale Naht | update | Mandantensatz, erwartete Version, Setzen der Sperranforderung und Auswahl des Zustandsfilters |
| `PostgresUnitOfWork.kt` und lokale Transaktionsnaht | update | Aufruf-/Commit-/Rollback-Klammer, Ergebnisabbildung, Geltungsraum und Lebensdauer des Tokens |
| `PostgresPolicyDataSource.kt`, `PostgresPolicyBudget.kt` und lokale Nähte | update | Vorhandene Speicherleser, befristete SQL-Lesefrist, Wiederherstellung und Ergebnisabbildung |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` (`SPEC-539`, Historie) | update | Gleiche Untergrenzen aus der Messung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Messdateien aus den beobachteten Läufen |
| `tools/repo/coverage/`, `spec/specification.md` (`SPEC-537`, `SPEC-539`), Sensor-Zeile und Sensorbeschreibung | bedingt | Erste tatsächliche JDBC-Klassenausnahme |

**Startabgleich.** Auf dem Hauptzweigstand nach dem Merge von slice-340 hält §3 den Commit, gedeckte und gemessene
Modulzeilen, Untergrenze und Abstand zum Ziel aus `make coverage-check` fest. Der Bericht weist Modulwerte aus.
Die ungedeckten Zeilen im Schnitt ermittelt der Lauf aus denselben JaCoCo-Messdateien und übersetzten Klassen
des Modulstands. `PostgresStores.kt` enthält weitere Speicher; daraus betrachtet §3 allein `PostgresTenantRegistry`.
Aus den Modulwerten folgt bei unverändertem Nenner die Lücke `ceil(0,8 × gemessene Zeilen) − gedeckte Zeilen`,
mindestens 0. Der Lauf gleicht sie mit den **vertraglich belegbaren** ungedeckten Zeilen im Schnitt ab. Änderungen der
Klassen und zulässige Ausnahmen können den Nenner ändern. Das Ziel belegt der Abschlussbericht mit Zielabstand 0.
Liegt die erforderliche Zahl oberhalb des belegbaren Gegenstands, prüft der Planner §4 vor dem ersten Fall.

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
- Transaktion: Die Naht leiht einen lokalen Transaktionsträger und erlaubt Beginn, Commit, Rollback und Rückgabe.
  Verifikation der Scope-Weitergabe, Ablauf, Fallunterscheidung und Fehleridentität bleibt über ihr. Die
  physische Verbindung einschließlich der Snapshot-Modi bleibt an der vorhandenen JDBC-Klammer. Die Poolregeln
  nach `SPEC-441` Nr. 2 h) (1) bis (3) tragen die vorhandenen Fälle, soweit deren Orakel sie beobachten.
- Policy: Die Lesesicht verwendet die gebundenen Objekt-/Relationsleser und den vorhandenen Restricted-Port.
  Unit-Fakes beobachten Scope, Richtung und Seitengrenze auf diesem lokalen Vertrag. Die Budgetlogik erhält eine
  monotone Zeitquelle und eine Naht für Savepoint, Frist, Wiederherstellung und Rückgabe gebundener Leser.
  JDBC-Proxy und Metadatenbindung bleiben als physische Zugriffsgrenze. Bestehende JDBC-Proxy-Tests aus 419
  bleiben Bestandsprüfungen, die neuen Verzweigungsfälle laufen gegen die lokalen Nähte.

### Zustands- und Satztabelle

| Stelle und Eingangszustände | Unit-Orakel | Reale Probe oder Grenze |
|---|---|---|
| `SPEC-026`, `SPEC-094` (lokaler Teil), `SPEC-441` Nr. 2 a/c/e/f), Nr. 5. Rückkehr, Wurf oder fehlende Commit-Bestätigung. | `work` läuft einmal auf dem gebundenen Träger. Ergebnis erst nach Commit; Wurf unverändert, Rollback und Rückgabe. Outbox-Append verwendet genau die übergebene Transaktion mit unveränderten Nachrichtendaten. | `PERS-CT-01` (`UnitOfWorkContract`, `OutboxStoreContract` in `PersistenzVertragsfaelleTest`) beobachtet Rücknahme. Gemeinsamen Zustellablauf tragen Anwendungsfälle. |
| `SPEC-441` Nr. 2 b/d/g/h), `SPEC-300` Nr. 5 und 6. Passender und fremder Mandant, Installation, laufendes, verschachteltes und beendetes Token. Leihe fehlt, Konflikt, Verbindungsfehler vor bzw. während Commit. | Je Eingang den Scope und den einzigen Träger beobachten. Falsche Mandantenpaarung erzeugt `ScopeViolation` ohne Kennung und ohne Speicherzugriff. `CONFLICT`, `UNAVAILABLE` und `OUTCOME_UNKNOWN` über getrennte Ereignisse ohne Ergebnis prüfen. Leihfehler ruft `work` nicht auf. | `PERS-CT-03` nutzt `CommitFehler` mit PostgreSQL; `PERS-CT-18` der Outbox und des Registers halten die Geltungsräume. Die Gültigkeit im ausführenden Faden ist Vertragsgrenze ohne zugesagten Fehlertyp. Treiber-SQLSTATE und besondere Poolzweige bleiben bei 448 Nr. 17. |
| `SPEC-441` Nr. 3 d/e/f), `SPEC-301` Nr. 1 d/e). Fund fehlt oder besteht, drei Sperrmodi, alle vier Zustände und ungefiltert. Version passt, ist alt oder fehlt. Offene und geschlossene Sperrintervalle, optionale Zeit-/Schlüsselwerte fehlen oder sind gesetzt. | Sperrmodus, Filter und Schreibwerte getrennt beobachten. `list` nur in `INSTALLATION`. Versionswert für CAS bleibt getrennt vom zu schreibenden. Bei null Treffern folgt `false`. Kanonischer Mandantensatz behält die optionalen Werte und alle Intervalle. | `TenantRegistryContract` (`PERS-CT-01/11/18`, `ISO-07`) und der Präzisionsfall in `PersistenzVertragsfaelleTest`; Vorrang und Wiedereintritt in `PostgresTenantLockIntegrationTest`. `PersistenzSignaturenIntegrationTest` hält den Zustandsfilter und die UTF-8-Byteordnung. |
| `SPEC-441` Nr. 5, `SPEC-402` Nr. 3 b/g). Ohne Bearbeitung/Versand, bearbeitet, versandt, unbekannte oder nur in B vorhandene Kennung. Älteres, gleiches und neueres `occurredAt`; gleicher Zeitpunkt mit unterschiedlichen Kennungen und Anker. | `unhandled` liest ohne beide Markierungen, `unsent` akzeptiert bearbeitet und erhält die Bearbeitungszeit. `after` und Limit gehen gemeinsam an den Zugriff. Markierung liefert Ergebnis des ersten CAS. Trace liefert vorhandene Prüfwerte und optional `causes`; fehlende oder ungültige Urheber bleiben in der Trace-Antwort abwesend. | `OutboxStoreContract` (`PERS-CT-05/13/18/23`, `ISO-01/03/06`), `PostgresOutboxStoreIntegrationTest` für genaue Seiten-/Zeitwerte, unveränderte Inhalte bis zur Bestätigung und entfernte Nutzdaten danach. |
| `SPEC-441` Nr. 5 a/b) und Nr. 4 d). Versandzeit vor, auf und nach Fristgrenze bzw. nicht vorhanden. Limit unter Bestand, Rest oder leer. Gleiche fachliche Schlüssel in A und B. | Zeitgrenze, Mandant und Limit an die zuständige Löschoperation reichen. Rückgabe folgt der Löschanzahl. `trace` und wiederholtes Markieren unterscheiden unbekannte und nur fremd vorhandene Kennungen im Ergebnis nicht. | `PERS-CT-23`, `PostgresOutboxStoreIntegrationTest` (exakte Grenze), `OutboxUndNeuberechnungsspeicherIntegrationTest` (begrenztes `eraseTenant` und Trace). Physische Teilspalten und Legacy-Form als technische Integrationsbelege aus 426. |
| `SPEC-388` Nr. 7 a) bis d), `SPEC-385` Nr. 10 und 11. Mandant A/B mit gleicher Kennung, ungleicher Scope, Installation, unbekannter Typ oder Datensatz, beide Enden, Seite mit/ohne Quelle ruhender Relationen. | Nur die gebundene Transaktion und ihren Mandanten weiterreichen. Installation liefert leeren Objekt-/Relationsbestand. `count` und `relations` erhalten dieselbe Richtung, Anker und Limit bleiben am Seitenaufruf. Ruhend-Markierung gehört der gelieferten Relation. Abbildung erhält `UndeterminedValue` und die Pseudonymform. | `PDS-CT-01` bis `PDS-CT-05` und `ISO-01` über `PolicyDatenSicht` in `PersistenzVertragsfaelleTest`. Der echte Lesestand bei konkurrierendem Commit ist in `TenantPolicyGraphDurchstichTest` beobachtet. |
| `SPEC-388` Nr. 7 e), `SPEC-385` Nr. 6. Positive Restfrist bzw. Ablauf, kürzere Aufruferfrist, Katalog/Metadaten und Datenlesung, erfolgreiche und abgebrochene Lesung, Transaktionskonflikt. | Ein Budget auf derselben Transaktion begrenzt jeden der drei Zugriffstypen mit seiner Restfrist. Kürzere vorhandene Frist gilt. Bei Ablauf `POLICY_UNAVAILABLE`; Savepoint und Frist sind danach wiederhergestellt. Das Signal des Transaktionsträgers bleibt bei Konflikt erhalten. | `TenantPolicyGraphDurchstichTest` belegt blockierte Graphlesung, kürzere Frist, wieder nutzbare Transaktion und Konflikt. §3 unten nennt die Grenze der Adapterfälle. Fachliche Aufwandszählung bleibt im Policy-Kern. |

Im Mandantenregister belegen die `list`-Fälle die Byteordnung an Großbuchstaben, `_` und Kleinbuchstaben, die als
Kennungen nach `SPEC-301` Nr. 1 a) zulässig sind. `PERS-CT-11` prüft zusätzlich die Reihenfolge der gefilterten Liste.
Die Pflichtfälle `PDS-CT-01` bis `PDS-CT-05` beobachten die Speicherlesung in der PostgreSQL-Integration.
`PolicyDatenSicht` delegiert die Speicherleser über `PolicyReadView`. Einen Adapterfall für `withinPolicyBudget`
liefern diese Fälle nicht. Der kompositionsweite Fall beobachtet die Frist der Graphlesung. Für Katalog- und
Metadatenoperationen prüfen die Unit-Proben je Zugriff die Restfrist; ein PostgreSQL-Adapterorakel ist für diese
Zugriffe bei einer JDBC-Klassenausnahme nach der folgenden Regel nötig.

**Einzelproben vor Review.** Die Proben ändern je einen tragenden Teil: Mandant oder Scope je Zugriffspfad,
Weitergabe des Transaktionsträgers, Commit vor `work`, Ergebnis trotz fehlender Bestätigung, veraltete
Mandantenversion, Verlust eines gespeicherten Optionalfelds, `SOURCE` oder `TARGET` an der falschen Leserbindung,
verlorenes Ruhend-Kennzeichen, eine Ablaufbedingung der Budgetfrist oder übergangene Rücksetzung.
Für die DB-Sätze beobachten die echten Träger jede einzelne relevante Markierbedingung, Mandantenprädikat,
Frist um eine Nanosekunde und beide Schlüssel des Seitenvergleichs. Die Seitenprobe enthält jeweils zwei
Mandanten. Der Fake rekonstruiert keine PostgreSQL-Ordnung und keine Konkurrenzwirkung.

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
Für den ersten Ausschluss gilt die Zuweisung aus [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`). [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/` und [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-340](slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) liegt in `done/` und der Modul-WIP-Platz
nach Welle §5 ist frei. Die konkurrierenden Arbeiten
[slice-073](slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) und
[slice-279](slice-279-produktive-rueckfuehrung-anbinden.md) liegen außerhalb von `in-progress/`. Der Startabgleich
in §3 nennt Commit, Messwerte, Rest und belastbare Integrationsträger.

**Rückführungen vorab:**

- `in-progress` → `next`. Die belegbaren Zeilen im Schnitt reichen rechnerisch nicht für den Modulrest oder eine
  notwendige Naht überschreitet die in §3 benannte Grenze. Der Planner schneidet anhand von Zeilen, Portzusagen
  und Testträger neu. Eine konkret benannte Spec-Lücke mit Träger wird nach §5 ausgewiesen; ein allgemeiner
  Hinweis auf ungedeckte Zeilen trägt die Closure nicht.
- `in-progress` → `open`. Ein paralleler Slice aus `wave-004-kern` ändert die Adapterkomponente. Der Lauf wartet
  auf deren Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für `blf-persistence-postgresql`
den Zielabstand 0 oder §7 nennt den vermessenen Rest und die getragene Spec-Lücke. Die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst. Jedes Risiko erhält genau einen Ausgang.

- Die Startmessung weist mehr Modulrest aus, als der Schnitt mit tatsächlich belegbaren Zeilen erreichen kann.
  §3 nennt Restgröße und Klassen. §4 löst die Rückführung aus, soweit kein konkreter Spec-Träger die Grenze belegt.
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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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
