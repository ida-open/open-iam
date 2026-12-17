# Verifikation zu Slice 350 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Plan (Rolle Verifier).

**Gegenstand:** `slice-350`, Basis `e1bb8d1f4`, Prüfstand `edc46612c` (Diff `e1bb8d1f4..edc46612c`, Zweig
`slice-350`).

**Rolle:** `.claude/agents/verifier.md` @ `3ec2742b8` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan slice-350: §1, §2 (DoD), §3 „Zuschnitt nach
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md)“, „Startabgleich nach
  [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md)“, „Umgesetzte Nähte und
  Fälle“, „Gemessener Stand“, „Integrationsbeleg der Ausnahmen“, Zustands- und Satztabelle, Datei-Tabelle; §4; §6.
  Die datierten Abschnitte davor sind als Protokoll gelesen.
- [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1.
- `spec/specification.md`: `SPEC-537` Anm. 8 Nr. 5 bis 7 und 9, `SPEC-538`, `SPEC-539`, `SPEC-294` Anm. 3,
  `SPEC-441` Nr. 2, 3 und 5, `SPEC-446` Nr. 3 i), `SPEC-388` Nr. 7, `SPEC-514`, `SPEC-542` Anm. 10 Nr. 7,
  `SPEC-513` Anm. 6 Nr. 3.
- `AGENTS.md` §3.6, §3.7, §3.8, §4 und §6.

**Selbst gefahrene Sensoren** (im Arbeitsbaum des Zweigs auf `edc46612c`, `git status` danach sauber):

- `tools/repo/coverage-check.sh` direkt, Bericht ins Scratchpad (das Target `make coverage-check` hängt per
  Ordnungskante an `make test` und lief deshalb nicht): Exit 0. `blf-persistence-postgresql: Zeilen 75.4 %
  (2396/3175), Zweige 74.2 % (1478/1990), Untergrenze 75 %, Abstand zum Ziel 75 %: 0.0 PASS`; JSON
  `"untergrenze":75,"ziel":75,"abstandZiel":0.0,"regelUntergrenze":null`. Herkunft: Messdatei
  `stempel/test-blf-persistence-postgresql-jdk21.abdeckung` mit Kopf-Hash `ddbedd0a…`, gleich dem Stempel.
- `tools/repo/stempel.sh check` direkt (Target hängt an `make test`): Exit 0, „Selbstprobe und Stempel gueltig“.
  `tools/repo/stempel.sh integration-hash integration-blf-persistence-postgresql-jdk21` ergibt `72447d86…`, gleich dem
  committeten Stempel.
- `tools/repo/coverage-fixtures.sh` direkt, ohne Stempelübernahme (das Target würde über `make test` laufen): Exit 0,
  alle Fälle einschließlich der sieben `ziel-*`-Fälle. `tools/repo/stempel.sh satz fixtures-coverage-check`:
  „uebernommen PASS“, der committete Stempel passt zum Eingang.
- `tools/repo/integration-test.sh integration blf-persistence-postgresql …` mit `OPENIAM_DURCHSTICH_ABDECKUNG` ins
  Scratchpad (Agent), Docker: Exit 0. Ausgewertet mit `openiam.abdeckung.Abdeckung auswerten` gegen
  `build/stempel/abdeckung/module` und `tools/repo/coverage/jdbc-ausnahmen.tsv`: `JdbcRecordSql` 19/19,
  `JdbcObjectDeletionLogWrites` 18/18, `JdbcRecalculationStandWrites` 15/15, `JdbcCommandBatch` 14/14,
  `JdbcRecalculationAccess` 11/11 Zeilen, je 0/0 Zweige.
- `tools/repo/umzugsbilanz.sh`: PASS, Basis `e1bb8d1f4`, bilanzpflichtig 0. Kein Testfall entfällt.
- Nicht gefahren, wie beauftragt: `make test`, `make gates`, E2E.

---

## Bestätigung je DoD-Zeile

| DoD-Zeile | Urteil | Beleg |
|---|---|---|
| Liefer-Punkt Ausgang | bestätigt | Weitergabe von Lesen, Schreiben, Markierung und Löschung über die Naht (`PostgresOutboxReadTest`, `PostgresOutboxWriteTest`), Trace mit ungültigem Urheber-JSON; Leseauswahl, Seitenschlüssel und Markierung tragen die Fälle aus slice-474 und slice-478; die PostgreSQL-Träger der Zustandstabelle bestehen in meinem Integrationslauf. |
| Liefer-Punkt Mandanten und Transaktion | bestätigt, mit F-1 | Löschbudget (`RecordErasureTest`, `PostgresRecordStoreTest`), Sperrliste und Sperrschlüssel (`PostgresTenantRegistryTest`, `AdvisoryLockKeysTest`), Geltungsraum von `list`. Abschluss, Rollback und Fehlergrenzen der Arbeitseinheit tragen die bestehenden vier Fälle in `PostgresUnitOfWorkTest` und `PERS-CT-01`/`PERS-CT-03`; die Unit-Orakel der Zustandstabelle dafür gibt es nicht (F-1). |
| Liefer-Punkt Policy-Daten und Schema | bestätigt, mit F-1 | Gebundene Transaktion, Objektseiten, Zählung je Richtung, ruhend je Relation in `PostgresPolicyDataSourceTest`; Schemafälle; Versionsbereich, Herkunftswert und Audit-Kopf aus den Vorgänger-Slices. Die Restfrist je Zugriffstyp hat keinen Unit-Fall, ihr Träger ist `TenantPolicyGraphDurchstichTest` (F-1). |
| Zustands- und Satztabelle | Befund F-1 | Jede Zeile nennt einen Integrationsträger; die Spalte „Unit-Orakel“ sagt für Transaktionsklammer und Budget Fälle zu, die der Diff nicht baut. |
| Abdeckung ≥ 75 % | bestätigt | 2396/3175 = 75,46 %; `ceil(0,75 × 3175) = 2382` ≤ 2396. Regel nach `SPEC-539`: größtes Vielfaches von 5 unter 75,46 ist 75; `SPEC-539`, Konfiguration und Historienzeile führen 75; `regelUntergrenze` ist `null`, der Sensor meldet keinen höheren Wert. |
| Ziel je Modul im Gate | bestätigt, mit F-4 | Zeile `ziele: blf-persistence-postgresql 75`; Ausgabe `Abstand zum Ziel <Ziel> %:`, JSON `ziel`/`abstandZiel` je Befund, `null` bei `testkit` (`SPEC-537` Anm. 8 Nr. 7). Exit 2 für ohne Modul, an `testkit`, über 100, gleich 80, außer Ordnung, doppelt, zwei Zeilen (Nr. 5, 6) mit je einem Beispiel (Nr. 9); Fixture-Lauf grün. |
| Zuschnitt Nr. 4 (Pin) | bestätigt | Pin `coverage-line-target` in `.d-check.yml`, Muster auf den Code-Span in `SPEC-538` und die Zeile der Konfiguration; `SPEC-294` Anm. 3 nennt ihn; `make docs-check-host` grün (unten). |
| Zuschnitt Nr. 5 (Wert 80) | bestätigt | Exit 2, festgelegt in `SPEC-537` Anm. 8 Nr. 5 und 6, eigener Spec-Commit `25627ac22`. Sein Nachreview liegt im Diff noch nicht vor (offen für die Closure). |
| JDBC-Klassenausnahme | bestätigt | Fünf neue Einträge, je eigene Datei nach dem Klassennamen, je 0 Zweige, zehn Klassen insgesamt, die größte 29 Zeilen ([ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Nr. 2). Jede Operation hat den Träger aus §3; mein Agentenlauf deckt jede Zeile der fünf Klassen. Integrationsstempel gültig. |
| Nachweise nach Welle §5 | bestätigt, mit F-1 | Wie Zustands- und Satztabelle. |
| Scope-Diff in §7 | offen für die Closure, mit F-1 | §7 ist leer; der Diff liegt in der Datei-Tabelle, nur `PostgresUnitOfWork.kt`, `PostgresPolicyBudget.kt` und `PostgresUnitOfWorkTest.kt` stehen als „update“ ohne Änderung. Ports und öffentliche Konstruktoren unverändert, neue Konstruktoren sind `internal`. |
| Tags | Befund F-2, F-3, F-5 | Neue Fälle ohne `@spec`, deren Orakel eine Festlegung prüft. Die Matrix ist auf der Basis `e1bb8d1f4` erzeugt; `main` hat seitdem 13 Commits, der Merge vor der Closure steht aus. |
| `make gates` grün, `make stempel-check` | Teil bestätigt | `stempel.sh check` Exit 0; keine Integrations- oder Generator-Einheit ohne gültigen Stempel. `make gates` habe ich nicht gefahren; es läuft an der Closure auf `main`. |
| E2E-Auslöser | kein Auslöser | Der Diff berührt nichts unter `referenzanwendung/`, keinen Rahmen nach `SPEC-513` Anm. 6 Nr. 3 und kein Skript `tools/repo/durchstich*.sh` (`SPEC-542` Anm. 10 Nr. 7). |
| Review, Doku, Closure-Notiz, Register, Risiken, Paarungen | offen für die Closure | §7 ist leer; die drei Risiken aus §6 haben noch keinen Ausgang. Nach dem Messstand ist R1 entfallen (75,4 % erreicht) und R2 entfallen (alle Operationen der fünf Klassen im Integrationslauf gedeckt); R3 bleibt beim Abgleich mit slice-448. |

**Abgleich mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“:** Keine Liefer-Zeile sagt zu, was §1 ausschließt.
`PostgresConnectionPool`, `PostgresJfr` und `PostgresMessmarken` bleiben unverändert; die Konstruktor-Nähte in
`PostgresOutboxStore`, `PostgresPolicyDataSource` und `PostgresRecordStore` liegen im Rahmen des Testnähte-Punkts.

**Pflichtfälle (gegen Spec und Code nachgerechnet):**

1. `RecordErasureTest` · Restbudget: `RecordErasure.erase` vergibt `limit − removed` je Tabelle in der Folge aus
   `of` (Fremdschlüssel, Gleichstand nach Namen) und bricht bei `removed == limit` ab. Mit 2/5/1 Zeilen und Budget 4
   ergeben sich die Aufrufe `child 4`, `middle 2` und die Summe 4. Das entspricht `SPEC-446` Nr. 3 i), „höchstens
   `limit` … verweisende vor den Datensätzen, auf die sie verweisen, und nennt ihre Zahl“. Siehe F-3 zum Namen.
2. `PostgresRecordStoreTest` · `eraseTenant` über die geöffnete Naht: Der Code öffnet `openErasure(tx, tenantId)` vor
   der Prüfung der deklarierten Tabellen. Bei echter Nutzung geht das über `tx.jdbc(tenantId)` mit Geltungsprüfung,
   in derselben Reihenfolge wie vorher. Rückgabe 2 bei Limit 5, wie in `SPEC-446` Nr. 3 i).
3. `PostgresTenantRegistryTest` · `list` aus einer Mandantentransaktion: `PostgresTenantRegistry.list` wirft
   `ScopeViolation` vor `tx.jdbc`. `SPEC-441` Nr. 3 f) sagt „`list` läuft allein im Geltungsraum `INSTALLATION`“. Der
   Fall hat kein Tag (F-2).
4. `PostgresAuditChainStoreTest` · fremder Geltungsraum: `lockHead` mit fremdem Mandanten und `readHead` mit
   Installation aus einer Mandantentransaktion enden mit `ScopeViolation`, bevor ein Zugriff erfolgt. Das ist
   `SPEC-441` Nr. 2 g); Tag, KDoc und Assertion sind deckungsgleich.
5. `PostgresConnectionPoolTest` · Standardpool: `PersistenceSettings.PERSISTENCE_CONNECTIONS = 10`, der Vorrat öffnet
   `settings.connections` Verbindungen; Assertion 10; `SPEC-514` „10“. Deckungsgleich.
6. `PostgresPolicyDataSourceTest` · ruhend je Relation: Die Quelle bekommt dieselbe Transaktion und den Mandanten der
   Sicht. Das Kennzeichen wird in der Reihenfolge der Seite zugeordnet, eine leere Seite fragt die Quelle nicht.
   Abweichende Zahl der Kennzeichen ergibt `IllegalStateException`, wie in `SPEC-388` Nr. 7.
7. `PostgresOutboxWriteTest` · Weitergabe: Ergebnisse 1/0/2/1 werden zu `true`/`false`/2/1, die Argumente kommen
   unverändert am Schreiber an, der Leser bleibt unberührt, wie in `SPEC-441` Nr. 5.

Der Umbau des Hauptcodes behält das Verhalten. `RelationStore.count` liest über `RecordSql` und `checkNotNull` statt
`getLong`, `count(*)` ist nie NULL. Sperrschlüssel und Sperrliste sind wörtlich herausgezogen, die nicht umgesetzten
Operationen öffnen über `openAccess`. Mein Integrationslauf auf `edc46612c` ist grün.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Zustands- und Satztabelle sagt Unit-Orakel zu, die kein Fall trägt: `OUTCOME_UNKNOWN` über getrennte Ereignisse, `ScopeViolation` ohne Speicherzugriff an der Arbeitseinheit, Restfrist je Zugriffstyp und kürzere Aufruferfrist. Dazu kommt der Satz „Für Katalog- und Metadatenoperationen prüfen die geplanten Unit-Fälle je Zugriff die Restfrist“. Die Datei-Tabelle führt `PostgresUnitOfWork.kt`, `PostgresPolicyBudget.kt` und `PostgresUnitOfWorkTest.kt` als „update“; §3 sagt selbst „Transaktionsklammer und Budgetlogik blieben ohne neue Naht“. | Plan §2 „Zustands- und Satztabelle“, „Scope-Diff“ | Plan §3 · Zeilen 1, 2 und 7 der Zustands- und Satztabelle, Datei-Tabelle | ja — Abgleich der Spalte „Unit-Orakel“ mit `grep` der Fallnamen in `src/test/` | Plan-Zusage nach Zuschnitt nicht nachgezogen |
| F-2 | MEDIUM | Neue Fälle, deren Orakel eine Festlegung prüft, tragen kein `@spec`. Darunter: `Mandantenliste aus einer Mandantentransaktion wird vor dem Zugriff abgewiesen` (`SPEC-441` Nr. 3 f)), beide neuen Fälle in `PostgresObjectStoreTest` (§3 nennt `SPEC-441` Nr. 2 g)), `Budget einer fremden Transaktion bricht vor der Arbeit ab` und `ohne Quelle des Kennzeichens ist keine Relation ruhend`. Letzterer nennt `SPEC-388` Nr. 7 nur im Fließtext des KDoc; gezählt wird allein eine Zeile `@spec` ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 a)). Die Klasse umfasst jeden neuen Fall ohne Tag. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1; Plan §2 „Tags“; Plan §3 „Kleine Klassen … je Fall die Stelle“ | `PostgresTenantRegistryTest.kt`, `PostgresObjectStoreTest.kt`, `PostgresPolicyDataSourceTest.kt`, `PostgresRecordStoreTest.kt`, `PostgresSchemaTest.kt`, `PostgresAuditChainStoreTest.kt`, `PostgresRecordValuesTest.kt`, `PostgresOutboxReadTest.kt`, `PostgresRegisteredObjectStoreTest.kt` | ja — `make spec-abdeckung`, Fallliste je Fall ohne Kennung | Fall ohne Tag trotz geprüfter Festlegung |
| F-3 | LOW | Der Fall `Sperrlisten kommen … unverändert zurück` trägt `SPEC-441` Nr. 3 d) mit „`insert` und `update` speichern alle Einträge von `locks` unverändert“. Geprüft wird aber allein der Rundweg von `TenantLockText`, nicht `insert`/`update`. `das Restbudget geht in deklarierter Reihenfolge …` nennt eine deklarierte Reihenfolge; geprüft ist die Fremdschlüsselfolge, und sie fällt mit der Namensfolge der Fixture zusammen. | `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`; `AGENTS.md` §3.7 | `PostgresTenantRegistryTest.kt` · „insert und update speichern“; `RecordErasureTest.kt` · „in deklarierter Reihenfolge“ | nein — Review | Tag oder Name nennt mehr als das Orakel |
| F-4 | LOW | `coverage-check.sh` nimmt `ziele: ` ohne Eintrag und `ziele: beta 60,` mit nachgestelltem Komma ohne Exit 2 an (`read -a` verwirft das leere Endfeld). Die Form nach Nr. 5 ist `<Projekt> <Zahl>` je Eintrag. Die Zeile `untergrenzen:` verhält sich schon auf der Basis genauso; keiner der beiden Fälle hat ein Beispiel. | `SPEC-537` Anm. 8 Nr. 5 | `tools/repo/coverage-check.sh` · `IFS=',' read -r -a eintraege <<<"${zeile#ziele: }"` | ja — Fall mit `ZIELZEILE="beta 60,"` in `coverage-fixtures.sh` | Randform der Konfigurationszeile ohne Exit 2 |
| F-5 | INFO | [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) nennt als Konsequenz „kein Fall prüft SQL-Text“. Die neuen Policy- und Satzfälle prüfen aber über `RecordSqlProbe.expectQuery` den genauen SQL-Text, wie schon über hundert Erwartungen auf der Basis. Die Abweichung liegt zwischen der ADR-Aussage und der geübten Naht, nicht am Slice. | [ADR-0116](../plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md) §Konsequenzen; [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 | `PostgresPolicyDataSourceTest.kt` · `sql.expectQuery("$SELECT AND source_id = ? …")` | nein — Entscheidung des Architect | ADR-Aussage weicher als die Praxis |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Messwert und Untergrenze `blf-persistence-postgresql` | geprüft, selbst gemessen, ohne Befund |
| Fünf JDBC-Ausnahmen: Datei, Zweige, Grenze zehn, Integrationsträger, Zeilendeckung im Agentenlauf | geprüft, selbst gefahren, ohne Befund |
| Gate `ziele:` gegen `SPEC-537` Anm. 8 Nr. 5 bis 7 und 9, `SPEC-538` | geprüft, ohne Befund außer F-4 |
| `make coverage-fixtures` (Skript direkt) und Stempel `fixtures-coverage-check` | geprüft, ohne Befund |
| Pin `coverage-line-target`, `SPEC-294` Anm. 3 | geprüft, ohne Befund |
| Stempel: Messdateien, Integrationsstempel der Persistenz, `stempel.sh check` | geprüft, ohne Befund |
| Verhalten des umgebauten Hauptcodes (`PostgresStores.kt`, `RecordErasure.kt`, `PostgresOutboxStore.kt`, `PostgresPolicyDataSource.kt`, Sperrschlüssel) | geprüft, ohne Befund |
| Umzugsbilanz, entfallene Fälle | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | geprüft, kein Auslöser |
| Commit-Schnitt, Spec-Straten (keine ADR- oder Slice-Kennung in `spec/`), Inline-Suppression im Diff | geprüft, ohne Befund |
| Sensor-Zeilen `harness/README.md`, `harness/sensors/coverage-check.md`, `harness/sensors/test.md` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Plan-Zusage nach Zuschnitt nicht nachgezogen · Fall ohne Tag trotz geprüfter
Festlegung · Tag oder Name nennt mehr als das Orakel · Randform der Konfigurationszeile ohne Exit 2 · ADR-Aussage
weicher als die Praxis

## Verdikt

**Merge-blockierend:** ja, bis F-1 und F-2 nachgezogen sind. Beide betreffen Plan und Testkommentare, nicht den
Hauptcode, und brauchen keinen neuen Messlauf. F-2 verlangt die ganze Klasse: Jeder neue Fall bekommt seine Kennung
oder bleibt bewusst ohne Festlegung. Eine Nachschau genügt. F-3 und F-4 können in derselben Runde mitlaufen oder in
einen Folge-Slice gehen; F-5 geht an den Architect.

**Offen für die Closure (keine Befunde):** Merge von `main` und neu erzeugte Matrix; Nachreview des Spec-Commits
`25627ac22`; Review-Report; `make gates` auf dem Stand für `main`; Ausgang der drei Risiken aus §6; Closure-Notiz.

**Übergabe:** Findings an den Planner bzw. Implementer; die Finding-Klassen in die Slice-Closure §7.
