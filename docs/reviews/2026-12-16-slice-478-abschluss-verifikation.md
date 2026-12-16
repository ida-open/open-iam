# Verifikation zu Slice 478 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** Slice 478 mit Anspruchsbasis `fd91fa72ff01761f2d153e70af08bb4d67e0f8a6`, dem archivierten
Quellendiff der regulären Messung, dem Quellstand `81e2bd2079dd3fd3b24806414a0fb36d3b51de5e` und dem
technischen Lieferstand `17cf49d33a2aa1946fc98b50f2af8766ce417df9`.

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

- Slice 478 §1–3 und §5–7, [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)
  Nr. 2 g), Nr. 4 d) und Nr. 5, [SPEC-537](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
  Anm. 8 Nr. 5 a) sowie [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 7.
- [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 sowie
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4, `AGENTS.md` §4 und §6.
- `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- Der parameterlose `PostgresOutboxStore` bindet bei jedem der vier Schreibaufrufe `tx.jdbc(tenantId)` aus der
  Aufrufertransaktion. Erst danach prüft `OutboxWriter` bei beiden Löschaufrufen die positive Grenze. Die
  Markierung meldet genau eine geänderte Zeile als `true`. Beide Löschaufrufe reichen die tatsächlich geänderte
  Zeilenzahl zurück. Der produktive Adapter nutzt den typisierten internen Port. Die Kotlin-Diffs der
  Ereignisanlage und der Lesefunktionen sind leer.
- `JdbcOutboxWriteAccess` führt vier feste SQL-Anweisungen aus. Der Abgleich mit der Basis bestätigt
  Markierungs- und Mandantenprädikate, Payload-Aussonderung beim Versand, die inklusive Versandzeitgrenze,
  CTE-Auswahl und Sperrordnung der Löschpfade, die Parameterreihenfolge und die bisherigen `use`-Grenzen auf
  derselben JDBC-Verbindung. Die bestehende Zeitbindung zerlegt den vollständigen `Instant` weiterhin in
  UTC-Mikrosekunden und den Nanosekundenrest. Ein Textvergleich der vier kompilierten SQL-Konstanten mit den
  zusammengesetzten Anweisungen auf `fd91fa72f` liefert vier bytegleiche SQL-Texte.
- Gepinntes `javap -public -s -constants` direkt auf dem archivierten Basis-Classfile und dem im ersten
  regulären Lauf erzeugten Classfile liefert bytegleiche Ausgaben. Der parameterlose Konstruktor, die
  Methodendeskriptoren und die öffentlichen Konstanten `MAX_FETCH_SIZE`, `EVENT_ORDER` und `SENT_ORDER`
  stimmen exakt überein.
- Die drei produktiven Kotlin-Diffabschnitte von `fd91fa72f` bis `81e2bd207` entsprechen bytegleich
  dem archivierten Eingangs-Diff der nativen SQL-Prüfung. Die erneuerte Test-KDoc und Sensorzeile bilden
  die anschließend umgesetzte Review-Korrektur.
- Die drei Unit-Orakel beobachten beide Markierungen mit vollständiger Zeit, Ereigniskennung, Mandant und
  Transaktion, beide Löschpfade mit positiven Grenzen und tatsächlicher Löschzahl sowie die vorherige Bindung
  und ausbleibende Löschanweisung bei null und negativem Limit. Der dritte Fall ruft zusätzlich beide produktiven
  Store-Einstiege mit einer ungebundenen Testtransaktion auf und beobachtet den Bindungsfehler vor der Limitprüfung.
- Das Produktdelta bleibt bei den vier Outbox-Schreibaufrufen. Schnittstellen von Aufrufern, Schema,
  fachliche Semantik und die Startbedingung von Slice 350 bleiben auf dem veröffentlichten Stand. Die bis hier
  geprüften Quell-, Test-, Sensor-, Matrix- und Stempelpfade fallen außerhalb der E2E-Auslöser nach
  `SPEC-542` Anm. 10 Nr. 7.

## Messung und Laufbelege

| Prüfstand | Zeilen | Zweige | Zielzeilen bei 80 % | Rest |
|---|---:|---:|---:|---:|
| Ausgang auf `fd91fa72f` | 2.234/3.247 | 1.342/1.990 | 2.598 | 364 |
| Neue Schreibpfade mit bisheriger Ausnahmenliste | 2.242/3.254 | 1.346/1.988 | 2.604 | 362 |
| Neue Schreibpfade mit klassengenauer JDBC-Ausnahme | 2.242/3.233 | 1.346/1.988 | 2.587 | 345 |

- Die Ausgangsmessung endete um 18:41:12 MEZ mit Exit 0. Die reguläre Unit-, Coverage- und Matrix-Messung mit
  den neuen Schreibpfaden endete um 18:42:42 MEZ mit Exit 0. Die drei archivierten Unit-Fälle je JDK weisen
  null Fehlschläge, Fehler und Auslassungen aus. Die Modulzeilen decken 68,9 % bei der bestehenden Untergrenze
  von 65 %. Die Basismessung und diese Messung verwenden dieselbe Ausnahmenliste.
- Die Klassenmessung endete um 18:42:43 MEZ mit Exit 0. Sie weist für
  `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcOutboxWriteAccess` 0/21 Zeilen und 0/0 Zweige aus.
  `OutboxWriter` trägt 7/7 Zeilen und 4/4 Zweige. Die gemessene Zahl für die physische Klasse ist eine
  Bedingung der vorgesehenen Klassenausnahme.
- Die unabhängig aus den regulär kompilierten Dateien berechneten JaCoCo-Kennungen stimmen mit der
  PostgreSQL-Unit-Messdatei überein. Sie lauten `de0ca3b6036888e9` für `JdbcOutboxWriteAccess`,
  `47e5a92a9a334a15` für `OutboxWriter` und `55283bde72c76837` für `PostgresOutboxStore`.
- `make contract-test` endete um 18:43:09 MEZ mit Exit 0. Der Bericht weist 558 bestandene Fälle aus
  gültig übernommenen Testkit-Einheiten aus.
- `make integration-test` endete um 18:46:07 MEZ mit Exit 0. Die 30 archivierten XML-Suiten enthalten 143
  PostgreSQL-Fälle ohne Fehlschläge, Fehler und Auslassungen. Der native Aufbewahrungsfall deckt bestätigten
  Versand mit Payload-Aussonderung und inklusive Nanosekundengrenze ab. Der Löschfall erwartet 2, 1 und 0
  entfernte Zeilen bei Limit 2 und prüft den Bestand eines zweiten Mandanten. Der Keyset-Fall behält die
  Ordnung nach Unter-Mikrosekunden und UUID bei.
- Das grüne native XML-Orakel `OutboxStore erfüllt den Persistenzvertrag` führt `OutboxStoreContract` mit
  dem produktiven PostgreSQL-Adapter aus und prüft dessen Gesamtergebnis. `PERS-CT-01` rollt alle vier
  Schreibaufrufe einzeln zurück. `PERS-CT-05` und `PERS-CT-13` halten die Markierungsregeln fest.
  `PERS-CT-18` prüft alle Outbox-Aufrufe im Mandanten- und Installationsscope. `PERS-CT-23` deckt die
  inklusive Aufbewahrungsgrenze und fehlende oder fremde Kennungen ab.
- Der native Lauf schreibt den Persistenzstempel mit dem Eingabehash
  `cd1a3f99d0afe80bd31703065ca932b7ac0e0edff055c744085009f6e566d09c`. Der unmittelbar folgende
  `make stempel-check` endete um 18:46:40 MEZ mit Exit 0.
- Die Messung mit klassengenauer Ausnahme endete um 18:47:27 MEZ mit Exit 0. Die Konfigurationsdatei
  enthält genau einen neuen Eintrag für den konkreten Hauptquellpfad `JdbcOutboxWriteAccess.kt` mit Grund
  „trägt der Durchstich“. Sein Rohbericht weist separat 0/21 Zeilen und 0/0 Zweige aus. Genau diese 21
  ungedeckten Zeilen entfallen aus dem Nenner. Die Zweigzähler bleiben gleich. Die 2.242 von 3.233 Zeilen
  ergeben 69,3 %. Die drei Ausnahmen bleiben mit je höchstens 29 Zeilen unter den Schwellen aus
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8. Das Modul-Gate steht bei 65 %.
- Die durch das Review ergänzte KDoc-Zuordnung benennt Versandlöschung nach `SPEC-441` Nr. 5 a) und
  Mandantenlöschung nach Nr. 4 d) getrennt am vorhandenen Orakel. Der Unit-Sensor nennt die Outbox-Fälle.
  Beide PostgreSQL-Unit-JDKs liefen auf diesem Eingang erneut mit PASS. Die erzeugte Matrix enthält zwei
  zusätzliche Unit-Zuordnungen zu `SPEC-441` bei weiterhin 492 offenen Festlegungen und null Formbefunden.

## Unabhängige Klassenreproduktion

- Der separate Prüfworktree auf `81e2bd207` kompilierte PostgreSQL-Persistenz und Referenzanwendung
  neu. Ihre gezielten JDK-21-Stichproben bestanden. Die Coverage-Auswertung endete um 18:50:39 MEZ
  mit Exit 0 und reproduzierte 2.242/3.233 Zeilen, 1.346/1.988 Zweige und 0/21 Zeilen sowie 0/0 Zweige
  für die ausgenommene JDBC-Klasse. Die unabhängige Klassenmessung endete um 18:50:40 MEZ mit Exit 0.
- `JdbcOutboxWriteAccess` und `OutboxWriter` sind zwischen den beiden Kompilierungen bytegleich.
  `PostgresOutboxStore` hat im frisch kompilierten Prüfworktree die JaCoCo-Kennung `096ebf266e6b5efb`.
  Beide kalt erzeugten Messdateien unterscheiden sich von `81e2bd207` ausschließlich in diesem
  Klasseneintrag. Der Bytecodeunterschied betrifft die inlinierte `messmarke` im unveränderten
  `append`-Pfad. Der kalte Bytecode führt dort Status und Zähler in Kotlin-Referenzobjekten. Die
  vier Schreibmethoden haben gleiche Methodenkörper. `javap` bestätigt auch auf dem kalt erstellten
  Store die öffentliche JVM-Oberfläche bytegleich zum veröffentlichten Ausgang.
- Der technische Lieferzweig wechselte in den frisch kompilierten Arbeitsbaum. Seine beiden Messdateien
  entstanden dort aus den tatsächlichen Stichproben. Der native Nachlauf im älteren Arbeitsbaum wurde
  um 18:52:19 MEZ mit Exit 143 beendet, bevor er ein Ergebnis belegen konnte.

## Empfindlichkeit der Orakel

Die getrennte Arbeitskopie auf `81e2bd207` ändert ausschließlich je eine erwartete Rückgabe in drei
Unit-Orakeln. `make test` endete um 18:54:16 MEZ mit Exit 2. Die archivierten XML-Berichte weisen für
JDK 21 und JDK 25 jeweils genau drei `AssertionFailedError` ohne Laufzeitfehler und Auslassungen aus.

| Reguläres Orakel | Bewusst abweichender Erwartungswert | Beobachtung auf beiden JDKs |
|---|---|---|
| Eine bestätigte Markierung meldet Erfolg. | `false` | `true` |
| Versandbereinigung gibt die beobachtete Löschzahl zurück. | `3` | `2` |
| Das nichtpositive Löschlimit wird nach der Bindung abgewiesen. | `anderer Limitfehler` | `limit muss positiv sein` |

## Nativer Nachlauf im kalt kompilierten Lieferbaum

- `make contract-test integration-test` endete um 18:57:08 MEZ mit Exit 0. Die 558 Vertragsfälle bestanden.
  Die 30 nativen XML-Suiten enthalten 143 PostgreSQL-Fälle ohne Fehlschläge, Fehler und Auslassungen.
  Nanosekunden und Versand, das Löschbudget, der Keyset-Fall und der native Outbox-Portvertrag sind in
  der neu erzeugten XML-Sammlung belegt.
- Der native PostgreSQL-Lauf schrieb den Stempel mit dem Eingabehash
  `e4d4b471c78e0632a72786705a3d512f7fa9f8cd1566c40c12d0444f020d2d10`. Archiv und Lieferbaum enthalten
  dieselben Stempelbytes. Der kalt kompilierte Arbeitsbaum bindet diesen Lauf an die Klassenreproduktion.
- `make spec-abdeckung stempel-check` endete um 18:57:41 MEZ mit Exit 0. Die Matrix weist alle drei
  Integrationen als `Einheit PASS` aus, darunter PostgreSQL-Persistenz mit dem neu geschriebenen Stempel.
  Sie enthält 492 offene Festlegungen und null Befunde. Die Stempelprüfung meldet eine gültige
  Selbstprobe und gültige Stempel.

## Abgleich des technischen Lieferstands

- Der Nachlaufcommit `17cf49d33` enthält genau die erzeugte Matrix, den PostgreSQL-Integrationsstempel
  und beide im kalten Lauf erzeugten JDK-21-Messdateien. Alle vier Dateien sind mit ihren archivierten
  Laufbelegen bytegleich. Die beiden DDL-Stempel und die zwei anderen Integrationsstempel entsprechen
  der veröffentlichten Basis `fd91fa72f`. Die Kotlin-Quellen und die Coverage-Ausnahmeliste
  entsprechen dem Quellstand `81e2bd207`.
- Die ursprüngliche Matrix auf `81e2bd207` kennzeichnete den vor der KDoc-Korrektur erzeugten
  PostgreSQL-Stempel als nicht anwendbar. Der kalte Nachlauf und die erneuerte Matrix belegen den
  maßgeblichen Eingang. Der Gesamtpfaddiff bis `17cf49d33` fällt außerhalb der E2E-Auslöser nach
  `SPEC-542` Anm. 10 Nr. 7.
- `make gates` lief von 18:57:41 bis 19:04:06 MEZ auf `17cf49d33` und endete mit Exit 0.
  Die Dokumentationsprüfung meldete 2.828 Dateien ohne Befund. Der Vertragsnachweis meldete
  558 bestandene Fälle. Die Coverage-Prüfung meldete für 22 Module gültige Messungen oberhalb
  oder auf der Untergrenze. `make stempel-check` meldete gültige Selbstprobe und Stempel.
- Der unabhängig erneut ermittelte Inhalts-Hash
  `7b802c5cbf1c63fdaf845fdb74fc1bae97770fbbbce1e7951c431624dfe84895` und die unveränderte Commit-ID
  stimmen mit beiden Gate-Quittungen überein. Das Vollgate hinterließ einen sauberen Arbeitsbaum.

## Verdikt

Die technische DoD von Slice 478 ist auf `17cf49d33` bestätigt. Die vier Outbox-Schreibaufrufe
bewahren ihre SQL- und Transaktionssemantik sowie die öffentliche JVM-Oberfläche. Beide Unit-JDKs,
die getrennten Gegenproben, die native PostgreSQL-Prüfung, die kalte Klassenreproduktion, die
klassengenaue JDBC-Ausnahme, die Stempelprüfung und das Vollgate sind belegt. Die formale Closure
verankert beide Rollenberichte, Risikoausgänge, Registersichtung und Steering-Loop-Lerneintrag.
