# Verifikation zu Slice 474 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-474`, Anspruchsbasis `9518a1e21`, Unit-Prüfstand `d12718ce8` mit archiviertem Quellendiff,
erster Technikstand `33e486599485abf04c235edcab34747e1b6394c4`, feste SQL-Pfade auf `c0e7d400f` und technischer
Lieferstand `505e76353e7498636c111c8d6587a090ec222ebd` nach Übernahme des veröffentlichten Stands `223f855ee`.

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

- Slice 474 §1–3 und §5–7, `SPEC-441` Nr. 5, `SPEC-537` Anm. 8 Nr. 5 a) und `SPEC-542` Anm. 10 Nr. 6 und 7.
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) und
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8.
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Gemeinsame Lesenaht.** `unsent`, `unhandled` und `trace` gehen über die typisierte interne Lesenaht.
  Die öffentliche parameterlose Erzeugung bindet den internen `OutboxReader` an den JDBC-Leser der vorhandenen
  Transaktion und den übergebenen Mandanten. Der JDBC-Leser schließt `ResultSet` und Statement erst nach dem
  Cursor-Callback.
  Das Interface liefert typisierte Werte und Cursoroperationen. `Connection`, `PreparedStatement` und
  `ResultSet` gehören ausschließlich zur JDBC-Seite. Die fachliche Schleife prüft das Limit vor `next()` und
  liest bei übersprungenen Ursprüngen keine Projektion der restlichen Spalten.
- **SQL und Schreibscope.** Die zwei Selects, Filter, Keyset-Ordnung, Bindereihenfolge und `fetchSize`-Obergrenze
  entsprechen dem Bestand. Die wiederverwendete Zeitbindung arbeitet mit UTC-Mikrosekunden und demselben
  Nanosekundenrest. Schreibmethoden verwenden dieselbe Zeitbindung und dieselbe SQL-Ordnung. Die vorhandenen
  Schreib-, Markierungs- und Löschoperationen bleiben fachlich gleich. Der Wechsel `9518a1e21` zu `d12718ce8`
  ändert Wellen- und Slice-Markdown. Im Quellendiff bleiben E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 aus.
- **Orakel.** Der Fortsetzungsfall prüft Mandant und Keyset an der Naht, Überspringen ohne Payloadzugriff, genau
  zwei nutzbare Zeilen, die Cursorschrittzahl und die gelesenen Werte. Der Bearbeitungsfall prüft JSONB-Ursprünge
  und beide Headerformen bei Bytea. Der Spurenfall prüft Daten nach Versand, fehlende Ursachen und eine
  fehlende Zeile. Der Limitfall prüft Transaktionsbindung vor der Limitprüfung sowie das Ausbleiben des Cursors.
- **Öffentliche JVM-Oberfläche.** Der erste Entwurf erzeugte an der öffentlichen Store-Klasse einen für Java
  sichtbaren `(Function2)V`-Konstruktor und entfernte die bisherigen JVM-Felder `MAX_FETCH_SIZE` und `EVENT_ORDER`.
  Die korrigierte Klasse behält den parameterlosen Einstieg und delegiert an den internen `OutboxReader`.
  Gepinntes JDK-21-`javap -public -s -constants` liefert auf Ausgang und Korrektur gleiche öffentliche
  Deskriptoren und Konstantenwerte nach Weglassen der zuvor erzeugten zwei `ACC_SYNTHETIC`-`access$…`-Getter
  und leerer Zeilen. `javap -v` bestätigt die Compiler-Flags der beiden bisherigen Getter. Die Ausgaben und
  der leere normalisierte Vergleich stehen in `messung-3/abi-vergleich.*` und `messung-3/abi-*.javap`.
  Die Basis-Store-Datei ist zwischen `9d56d077f`, `9518a1e21` und dem für die Vergleichsklasse verwendeten
  Basisworktree auf `40d96767` bytegleich.

## Messung und Laufbelege

Die Rohberichte aus der Ausgangsbilanz, `messung-2` und `messung-3` bestätigen die Zahlen ohne neue JDBC-Ausnahme.
Die Untergrenze bleibt 65 %. Der Vergleich zum nativen Eingang zeigt bytegleiche Kotlin- und Sensor-Diffs.
Die zusätzliche Matrix und die generierten Unit-Stempel gehören zur Unit-Messung.

| Prüfstand | Zeilen | Zweige | Zielzeilen bei 80 % | Rest |
|---|---:|---:|---:|---:|
| Ausgangsbilanz auf `9d56d077f` | 2.166/3.230 | 1.304/1.990 | 2.584 | 418 |
| `d12718ce8` mit Schnitt und Zeitbindung | 2.223/3.259 | 1.337/1.994 | 2.608 | 385 |
| `d12718ce8` mit Schnitt, Zeitbindung und ABI-Korrektur | 2.223/3.264 | 1.337/1.994 | 2.612 | 389 |
| `33e486599` mit festen SQL-Pfaden und bisheriger Ausnahmeliste | 2.227/3.269 | 1.339/1.990 | 2.616 | 389 |
| Dieselben festen SQL-Pfade mit der qualifizierten JDBC-Klassenausnahme | 2.227/3.247 | 1.339/1.990 | 2.598 | 371 |

- Der reguläre `make coverage-check spec-abdeckung` endete um 17:15:48 MEZ mit Exit 0. Die XML-Suiten belegen
  die vier genannten Fälle auf beiden JDKs ohne Fehlversuche, Fehler oder Auslassung. Gegenüber dem Ausgang
  sind 57 zusätzliche Zeilen gedeckt und 29 zusätzliche Zeilen in der Messbasis. Der Zielabstand sinkt um 33.
- Die JaCoCo-Klassenauswertung um 17:16:29 MEZ zeigt bei `JdbcOutboxReadAccess` 0/19 Zeilen und 0/6 Zweige sowie
  bei `JdbcOutboxCursor` 0/25 Zeilen und 0/9 Zweige. Die beiden Klassen bleiben im Modulzähler nach der Regel für
  Zweigfreiheit. Die Ausschlussliste und die einzige bestehende Ausnahme im Archivmodul sind bytegleich.
- `make contract-test` endete um 17:16:49 MEZ mit Exit 0. Das Protokoll weist 558 bestandene Fälle aus beiden
  übernommenen gültigen Testkit-Berichten aus. `make integration-test` endete um 17:20:04 MEZ mit Exit 0.
- Die neu gelaufene PostgreSQL-Persistenzeinheit enthält 143 Fälle in 30 XML-Suiten ohne Fehlschläge, Fehler
  oder Auslassung. `PostgresOutboxStoreIntegrationTest` beobachtet Keyset und Unter-Mikrosekunden, JSONB und Bytea
  aus dem Bestand und die Einzelspur nach dem Versand. `PersistenzVertragsfaelleTest` führt den gebundenen
  Outbox-Vertrag gegen PostgreSQL aus. Der `gelaufen PASS`-Hash der Einheit entspricht dem archivierten Stempel.
- Die neu erzeugte Matrix um 17:20:41 MEZ weist für die Persistenzeinheit `Einheit PASS` aus. Sie enthält
  drei zusätzliche Unit-Zuordnungen zu `SPEC-441`, weiterhin 495 offene Festlegungen und null Formbefunde.
  `make stempel-check` endete um 17:21:13 MEZ mit Exit 0 und meldete gültige Selbstprobe und Stempel.
- Der korrigierte `make coverage-check spec-abdeckung` endete um 17:23:01 MEZ mit Exit 0. Die frischen XML-Suiten
  belegen erneut vier Fälle je JDK ohne Fehlschläge, Fehler oder Auslassung. 2.223 von 3.264 Zeilen entsprechen
  68,1 %. Der Zielrest sinkt in dieser Fassung gegenüber dem Ausgang um 29 Zeilen.
- Der `OutboxReader` trägt 12/12 Zeilen und 14/14 Zweige zur Messung bei. Der korrigierte
  `JdbcOutboxReadAccess` zählt 0/21 Zeilen und 0/6 Zweige, der Cursor 0/25 Zeilen und 0/9 Zweige.
  Die Klassenausnahme bleibt wegen der Zweige unzulässig.
- `make contract-test` auf der korrigierten Fassung endete um 17:23:31 MEZ mit Exit 0 und weist erneut 558
  Fälle in beiden gültig übernommenen Berichten aus. Kotlin und Sensor-Diff stimmen zwischen den Unit- und
  Integrationsläufen bytegleich überein.
- `make integration-test` endete auf der korrigierten Fassung um 17:25:52 MEZ mit Exit 0. Die 30 archivierten
  XML-Suiten enthalten erneut 143 bestandene PostgreSQL-Fälle ohne Auslassungen. Protokoll und erneuerter
  Persistenzstempel tragen denselben Hash `b8676e088107d4001acedf473a7dcb4bfca0f383f6a3c80e23758c54198cc7f8`.
  Die erneute Matrix endete um 17:26:30 MEZ mit Exit 0 und bestätigt die Einheit als `Einheit PASS` sowie
  weiterhin 495 offene Festlegungen und null Formbefunde.
- `make stempel-check` endete auf der korrigierten Fassung um 17:27:27 MEZ mit Exit 0 und meldete eine
  gültige Selbstprobe und gültige Stempel.
- Kotlin- und Sensor-Diff des technischen Lieferstands sind bytegleich zum archivierten nativen Eingang.
  Die eingecheckte Matrix und der erneuerte Persistenzstempel sind bytegleich mit den nativen Archivdateien.
  Die weiteren Integrationsstempel und beide DDL-Stempel sind gegenüber `d12718ce8` unverändert.
  Slice-Markdown dokumentiert die finale Messung, die bestehende Ausnahmeliste und den eingesetzten Prüfträger.
- `make gates` lief von 17:27:46 bis 17:34:49 MEZ auf `33e486599` und endete mit Exit 0. Das Doku-Gate
  prüfte 2.819 Dateien ohne Befund. `make stempel-check` meldete gültige Selbstprobe und Stempel. Die Stichprobe
  von `blf-testing` auf JDK 21 erneuerte während des Gates ausschließlich `stempel/test-blf-testing-jdk21.abdeckung`.
  Ihr Unit-Stempelhash blieb gleich. Der unabhängig erneut ermittelte Inhalts-Hash
  `32cbff32e3eaa16f793a1f57c768407e743531dc46363f26fcd4ad4d28229a23` stimmt mit der Gate-Quittung überein
  und schließt die erneuerte Messdatei ein.

## Empfindlichkeit der Orakel

Die getrennte Prüfkopie verwendet `f03edfc1addca48f076d80778d8447c523cbf300`. Der Quellendiff zur Basis
`d12718ce8` entspricht bytegleich den regulär gemessenen Kotlin-Quellen. Der Gegenwertdiff ändert pro Methode
genau eine Erwartung. `make test` endete um 17:26:17 MEZ mit Exit 2. Die archivierten XML-Berichte weisen auf
JDK 21 und 25 je vier erwartete `org.opentest4j.AssertionFailedError` aus, bei null Laufzeitfehlern und Auslassungen.

| Orakel | Gegenwert | Beobachtung auf beiden JDKs |
|---|---|---|
| Fortsetzungsseite | Die beiden passenden Ereignisse in umgekehrter Reihenfolge erwarten. | Die beobachtete Reihenfolge bleibt aufsteigend. |
| Bytea-Bestandsheader | `andere-Kennung` als Headerwert erwarten. | Die dekodierte Kennung lautet `alte=Kennung`. |
| Negative Seitengrenze | `IllegalStateException` erwarten. | Der bereits gebundene Reader weist die Grenze mit `IllegalArgumentException` ab. |
| Einzelspur nach Versand | Versandzeit um eine Nanosekunde erhöhen. | Die Spur enthält die gespeicherte Versandzeit. |

## Nachprüfung der festen SQL-Pfade und der JDBC-Ausnahme

- `OutboxReader` wählt den Zugriff für die erste Seite, Fortsetzung oder unbehandelte Seite. Jede Operation in
  `JdbcOutboxReadAccess` führt einen festen Select mit der bisherigen Bindung aus. Transaktion, Keyset-Ordnung,
  fachliches Limit und Ressourcenbereich bleiben gleich. Die Belege `messung-feste-sql/abi-vergleich.*`
  hält den erneuten `javap`-Vergleich zur veröffentlichten Store-Oberfläche fest. Der normalisierte Vergleich
  ist leer, die Store-Quelldatei der Basisklasse blieb seit der Anspruchsbasis bytegleich.
- `make coverage-check spec-abdeckung` endete um 17:37:41 MEZ mit Exit 0. Die XML-Suiten belegen fünf
  reguläre Unit-Fälle je JDK ohne Fehlschläge, Fehler und Auslassungen. Der zusätzliche Fall beobachtet den
  Zugriff für die erste unversandte Seite ohne Fortsetzungsanker, die bereits bearbeitete Zeile und den
  Abbruch nach einem Cursorschritt.
- `make contract-test` endete um 17:38:54 MEZ mit 558 bestandenen Fällen aus gültig übernommenen Berichten.
  `make integration-test` endete um 17:41:24 MEZ mit Exit 0. Der frische Persistenzstempel trägt den
  Eingabehash `a84e4fad108528c02dfef51bf112cafe8bcc824b8b8174a1970c2407371a8075`. Die 30 XML-Suiten
  enthalten 143 bestandene Fälle. Der native Keyset-Fall beobachtet erste Seite, Fortsetzung und unbehandelte
  Seite. Der native Outbox-Portvertrag beobachtet Mandantenbindung. Versandspur, JSONB und Bytea laufen im
  nativen Outbox-Test. Die Quellendiffs vor den Unit- und Integrationsläufen sind bytegleich.
- Die neu erzeugte Matrix um 17:42:40 MEZ meldet `Einheit PASS` für PostgreSQL-Persistenz, 495 offene
  Festlegungen und null Befunde. `make stempel-check` endete um 17:43:06 MEZ mit Exit 0 und gültigen Stempeln.
- JaCoCo weist der aufgelösten Klasse `JdbcOutboxReadAccess` 0/22 Zeilen und 0/0 Zweige zu. Der separat
  übersetzte `JdbcOutboxCursor` bleibt bei 0/25 Zeilen und 0/9 Zweigen im Modulzähler. Der `OutboxReader`
  trägt 16/16 Zeilen und 16/16 Zweige. Die Ausnahmeliste benennt zusätzlich genau den Hauptquellpfad von
  `JdbcOutboxReadAccess` samt vorgeschriebenem Grund. Zwei Einträge und höchstens 29 gemessene Zeilen je
  ausgenommener Klasse liegen unter den Reevaluierungsschwellen der Entscheidung.
- Die Auswertung derselben Kotlin-Quellen mit der zusätzlichen Klassenausnahme endete um 17:44:03 MEZ mit
  Exit 0. Der Rohbericht weist `JdbcOutboxReadAccess` separat aus. Genau dessen 22 ungedeckte Zeilen entfallen
  aus dem Nenner. Die Zweigzähler bleiben gleich. 2.227/3.247 entsprechen 68,5 % und einem Zielrest von 371.
- Die gesonderte Gegenprobe verwendet `bd06262d9fd32ee5c078ebfe9d30560c75c89b1e` mit dem bytegleichen
  Kotlin-Diff der festen SQL-Pfade. Sie ändert ausschließlich die erwartete Startseitenoperation zu `UNHANDLED`.
  `make test` endete um 17:42:31 MEZ mit Exit 2. Beide JDKs melden je den erwarteten `AssertionFailedError`
  mit beobachtetem `UNSENT_FROM_START`, vier weitere bestandene Fälle und null Laufzeitfehler oder Auslassungen.

## Abgleich des technischen Lieferstands

- Der Technikcommit `505e76353` übernimmt `223f855ee`, den separat veröffentlichten Abschluss von Slice 476.
  Der Nettodiff über Veröffentlichungsbasis `223f855ee` umfasst die Outbox-Quellen, Prüfung und Dokumentation von
  Slice 474, den Coverage-Ausnahmeneintrag sowie erzeugte Nachweise. Katalog, Engine und Testkit-Quellpfade von
  Slice 476 bleiben gegenüber dem veröffentlichten Stand bytegleich. Die Auslöserliste aus `SPEC-542` Anm. 10
  Nr. 7 erfasst auch den Ausnahmeneintrag nicht.
- Die Auswertung nach Übernahme von `223f855ee` endete um 17:47:43 MEZ mit Exit 0. Die Rohmessung bestätigt
  2.227/3.247 Zeilen, 1.339/1.990 Zweige und exakt die eine neue Ausnahme mit 0/22 Zeilen und 0/0 Zweigen.
  Die erzeugte Matrix und die eingecheckte Matrix stimmen bytegleich überein. Aus der veröffentlichten Matrix
  bleiben 493 offene Festlegungen erhalten. Die drei Integrationszeilen stehen auf `Einheit PASS`.
- Der technische Stand übernimmt die Kotlin-Quellen und die Coverage-Ausnahmekonfiguration von `c0e7d400f`
  bytegleich. Der eingecheckte Persistenzstempel entspricht den nativen Archivbytes. Beide DDL-Stempel und die
  anderen zwei Integrationsstempel entsprechen dem veröffentlichten Ausgang `223f855ee`.
- Der Vertragslauf im Vollgate auf `505e76353` meldet 558 bestandene Fälle aus beiden gültig übernommenen
  Testkit-Berichten. Die Doku-Prüfung prüfte 2.821 Dateien ohne Befund, und `make solid-check` meldete null Fehler.
- `make gates` lief von 17:47:44 bis 17:53:49 MEZ auf dem sauberen Stand `505e76353` und endete mit Exit 0.
  `make stempel-check` meldete gültige Selbstprobe und Stempel. Der unabhängig erneut ermittelte Inhalts-Hash
  `7de3fba53f231bb476679b0dd364d2d1ac18ec8af9e3fb03de1025963afb2d80` und die unveränderte Commit-ID
  stimmen mit beiden Gate-Quittungen überein. Das Vollgate hinterließ einen sauberen Arbeitsbaum einschließlich
  der Stempel.

## Verdikt

Die technische DoD ist auf `505e76353` bestätigt. Dazu gehören die Lesenaht, der Quellenscope, die stabile
JVM-Oberfläche, die regulären Unit- und Integrationsläufe, die Gegenproben, die klassengenaue JDBC-Ausnahme und
das Vollgate. Die formale Closure verankert beide Rollenberichte, Risikoausgänge, die Registersichtung und den
Steering-Loop-Lerneintrag sowie den Lieferabgleich.
