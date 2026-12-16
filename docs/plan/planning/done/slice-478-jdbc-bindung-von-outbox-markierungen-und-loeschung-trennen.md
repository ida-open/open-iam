# Slice slice-478: JDBC-Bindung von Outbox-Markierungen und Löschung trennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** [SPEC-441](../../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)
Nr. 2 g), Nr. 4 d) und Nr. 5. [SPEC-537](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 8 Nr. 5 a) regelt die Klassenausnahme.
[SPEC-542](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 regelt den Lieferstand.

**Verantwortlich:** Codex (Zweig `slice-478`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Outbox-Markierungen `markHandled` und `markSent` sowie die Löschoperationen `purgeSent` und
`eraseTenant` trennen ihre fachlichen Rückgabe- und Begrenzungsregeln von der physischen JDBC-Ausführung.

Der öffentliche `PostgresOutboxStore` bleibt der parameterlose Einstieg mit den bestehenden JVM-Deskriptoren
und Konstanten. `tx.jdbc(tenantId)` bindet den Mandanten auf der Aufrufertransaktion in den zulässigen
Geltungsräumen `TENANT` und `INSTALLATION`.
Ereignisanlage und Lesen bleiben am veröffentlichten Stand von
[Slice 474](../done/slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md#7-closure-notiz).
Dieser eigenständige Umbau hält die Moduluntergrenze bei 65 %.
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger)
behält seinen Starttrigger und sein Modulziel von 80 %.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die öffentliche JVM-Oberfläche und die bestehende Mandanten- und Transaktionsbindung sind belegt.
      Der Bindung folgt bei beiden Löschaufrufen die Prüfung `limit > 0` vor dem ersten Statement.
      Die vier bestehenden SQL-Anweisungen behalten Prädikate, Parameter, Reihenfolge und Ressourcenlebensdauer.
- [x] Unit-Fälle belegen auf JDK 21 und JDK 25 Markierungsrückgabe, Zeit- und Kennungsweitergabe,
      Mandantenbindung, Löschgrenzen und Rückgabe der tatsächlichen Löschzahl. Der native PostgreSQL-Lauf
      belegt Markierung, Nutzlastaussonderung, Nanosekundengrenze, Löschbudget und Rollback. Die vorhandenen
      Keyset-Fälle bleiben als Regressionsnachweis grün.
- [x] `make coverage-check` verankert Ausgang, Technikstand mit der JDBC-Klasse im Nenner und gegebenenfalls
      den Stand mit separater JDBC-Zählung. Eine Ausnahme setzt die eindeutige übersetzte Klasse mit
      null JaCoCo-Zweigen und den bestandenen nativen PostgreSQL-Träger auf dem betreffenden Stand voraus.
- [x] Sensorindex und Beschreibung der tatsächlich geänderten Prüfung folgen der Fallbindung.
      `make gates` und `make stempel-check` sind auf dem exakten Lieferstand grün. Die Integration
      bestätigt die PostgreSQL-Einheit und die gültigen Generator- und Integrationsstempel.
- [x] Getrennte Reviewer- und Verifier-Berichte liegen in `docs/reviews/`.
- [x] §7 verankert Laufbelege, Risikoausgänge, Registersichtung und Steering-Loop-Lerneintrag.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Alle Kotlin-Einträge beziehen sich auf das bestehende Paket `io.github.pt9912.openiam.blf.persistence.postgresql`
im Modul `blf-persistence-postgresql`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `src/main/…/PostgresOutboxStore.kt` | refactor | Die vier API-Wege an den internen Schreibzugriff binden und bestehende JVM-Deskriptoren und Konstanten erhalten. |
| `src/main/…/OutboxWrites.kt` | neu | Interner typisierter Schreibzugriff mit Testschnitt. Bindung, positive Löschgrenze und Abbildung der Markierungszahl liegen auf dem fachlichen Pfad. |
| `src/main/…/JdbcOutboxWriteAccess.kt` | neu | Physische feste Statements, Parameterbindung und Antwortzahl unverändert über dieselbe Connection führen. |
| `src/test/…/PostgresOutboxWriteTest.kt` | neu | Unit-Fälle mit typisierten Ports nach SPEC-441 Nr. 2 g), Nr. 4 d) und Nr. 5. |
| `src/integration/…/PostgresOutboxStoreIntegrationTest.kt`, `OutboxUndNeuberechnungsspeicherIntegrationTest.kt` und `PersistenzVertragsfaelleTest.kt` | vorhandene Träger, Ergänzung bei Beleglücke | Native SQL-Wirkung, Nanosekunden und Keyset, Purge, Mandanten-Löschgrenze und Rollback. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Neue Unit-Fallbindung ausweisen. Ein ergänzter nativer Fall zieht den [Integrationssensor](../../../../harness/sensors/integration-test.md) nach. |
| [JDBC-Ausnahmeliste](../../../../tools/repo/coverage/jdbc-ausnahmen.tsv) | bedingt | Genau die im exakten Lauf qualifizierte physische Klasse eintragen, mit Quellpfad und Begründung „trägt der Durchstich“. |
| [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) | erzeugt | Nur bei einer tatsächlich beobachteten Änderung der Fallbindung. |
| `stempel/` | Läufe schreiben | Aktuelle, ausschließlich vom bestandenen Target erzeugte Einheiten liefern. |

| Normativer Satzteil und Zustandsraum | Unit-Orakel | Nativer Träger |
|---|---|---|
| SPEC-441 Nr. 2 g) · Bindung vor Datenzugriff | Dieselbe Transaktion und denselben Mandanten beim internen Binden beobachten. Bei den Löschwegen die vorhandene Prüfreihenfolge gegenüber der Limitprüfung erhalten. | `PERS-CT-18` im PostgreSQL-Outbox-Portvertrag. |
| SPEC-441 Nr. 5 · Erste Markierung, erneute/fehlende Markierung, Versand und Nutzinhalt | Beide Markierungen reichen Mandant, UUID und exakten `Instant` weiter. Eine Zeile ergibt `true`, null ergibt `false`. | `PERS-CT-05`, `PERS-CT-13` und `PERS-CT-23`. `PostgresOutboxStoreIntegrationTest` beobachtet den ersten Versand, exakte Zeitwerte, Payload-Aussonderung und gesperrte weitere Markierung. |
| SPEC-441 Nr. 5 a) · Purge bei Versandzeit vor, auf und nach der Grenze und bei unversandter Zeile | Frist einschließlich Restnanosekunden und Limit erreichen den richtigen Port. Bei null und negativer Grenze stellt er keinen Löschauftrag. Bei positivem Limit kommt die tatsächliche Löschzahl zurück. | `PERS-CT-23` und der native Aufbewahrungsfall prüfen inklusive Frist, unveränderte spätere und unversandte Zeilen sowie Budget und Rückgabe. |
| SPEC-441 Nr. 4 d) · `eraseTenant` bis zum Limit | Bei null oder negativer Grenze bindet der Aufruf ohne Löschauftrag. Bei positivem Limit wird nur der gebundene Mandant mit diesem Limit beauftragt. Die tatsächliche Zahl einschließlich null wird weitergegeben. | `OutboxUndNeuberechnungsspeicherIntegrationTest` prüft die Folge 2, 1, 0 bei Limit 2 und den erhaltenen Bestand des anderen Mandanten. |
| Transaktionsrücknahme und beibehaltene Leseordnung | Unit-Fälle prüfen die Transaktionsweitergabe. | `PERS-CT-01` prüft im echten PostgreSQL-Adapter Rücknahme nach allen vier Schreibaufrufen. `PostgresOutboxStoreIntegrationTest` hält Keyset, Reihenfolge bei Unter-Mikrosekunden und UUID sowie den Trace nach Versand. |

Die Portbindung bleibt paketintern. Die Tests setzen den typisierten Schreibzugriff ein. Der
parameterlose öffentliche Store verwendet weiterhin `tx.jdbc(tenantId)` vor der Prüfung des
Löschlimits. Die JDBC-Klasse besitzt die gebundene Verbindung für die Dauer des Aufrufs.
Sie nutzt die bestehende Zeitbindung, feste SQL-Prädikate, Ereignis- und Versandordnung, denselben
`FOR UPDATE`-Bereich und dieselben Statement-`use`-Grenzen. Die öffentliche JVM-Sicht wird
auf den kompilierten Ständen einschließlich Konstruktor und Konstanten verglichen.

**Messung.** Das archivierte Vorhaben `vorabmessung-bb5eb8433-283/belege/coverage-roh.txt` aus
dem Slice-350-Worktree-Archiv weist für den damaligen JDBC-Schreibentwurf 0/25 Zeilen und
0/0 Zweige aus. Das belegt die historische Machbarkeit auf dieser Versuchsquelle.
Die Lieferung misst den veröffentlichten Ausgang nach Slice 477 und den neuen Technikstand zuerst
mit der Klasse im Nenner. Bei nachgewiesener Qualifikation folgt dieselbe Technikfassung mit
separater JDBC-Zählung. §7 nennt je Messstand Commit, belegte und gesamte Zeilen sowie Zweige,
für die Klasse ihren vollständigen JVM-Namen und die gemessenen Zweige. Die Gate-Untergrenze
bleibt 65 %. Die Welle-011-Zielrechnung gehört weiterhin zu Slice 350.

Die native Prüfung nutzt `make integration-test-blf-persistence-postgresql` und prüft die XMLs
der konkreten PostgreSQL-Fälle. Für Unit, Vertrag und Zählung laufen `make test`,
`make contract-test`, `make coverage-check` sowie das Vollgate. Die E2E-Auslöserprüfung bezieht
sich auf den Lieferdiff nach dem letzten Abgleich mit `main`.
Bei einem Auslöser nach SPEC-542 Anm. 10 Nr. 7 gelten die Pflichtläufe nach Nr. 6 b).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Abschluss von
[Slice 477](../done/slice-477-ablehnungen-am-objektport-belegen.md) ist veröffentlicht und
[Slice 474](../done/slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md) liefert den abgeschlossenen
Lesezuschnitt. Die veröffentlichte Ausgangsmessung der Persistenz ist der Bezugspunkt in §3.
Der Komponentenabgleich weist freie PostgreSQL-Outbox-Schreibpfade aus. Slice 477 bearbeitet Referenz-Unit-Tests.
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
steht während des eigenständigen 478-Laufs weiter in `open/`. Seine kumulative Messung hält eine eigene Basis.

**Rückführungen**

- `in-progress` → `next`: Der Schreibschnitt braucht neue Fachlogik oder einen weiteren Adapterpfad.
- `in-progress` → `open`: Ein laufender Slice belegt dieselbe Persistenzkomponente oder die vorhandene
  native Prüfung deckt eine geänderte Schreibwirkung nicht.
- Zeigt die neu übersetzte JDBC-Klasse Zweige oder fehlt ihr konkreter nativer Träger, bleibt sie
  im Modulzähler. Der fachliche Schnitt kann mit der regulären Messung im Nenner geliefert werden.

## 5. Closure-Trigger

Die beiden Unit-JDKs und die konkrete native PostgreSQL-Einheit sind auf dem Verifikationsstand grün.
Die gemessenen Zähler und Nenner sind getrennt dokumentiert. Die ABI ist verglichen. Eine eingetragene
Klassenausnahme ist an den nativen Träger und die tatsächlich zweiglose Klasse gebunden. Vollgate,
gültige Stempel, E2E-Auslöserprüfung, getrennte Rollenberichte und Steering-Loop-Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Verlagerung der Zeitbindung kann die Frist auf Mikrosekunden verkürzen. Die native Inklusivgrenze
  mit Restnanosekunden und das Unit-Orakel für den vollen `Instant` decken diesen Pfad.
  **Ausgang** · siehe §7.
- Ein Kotlin-Konstruktor oder eine verlegte Konstante kann die öffentliche Java-Sicht ändern. Der Verifier
  vergleicht die kompilierten öffentlichen JVM-Deskriptoren mit dem veröffentlichten Ausgang.
  **Ausgang** · siehe §7.
- Eine Klassenmessung auf einem anderen Compile-Stand kann eine falsche Ausnahme nahelegen. Der neue
  Lauf bindet JaCoCo-Kennung, Zähler und native PostgreSQL-Berichte an die tatsächlich gelieferte Klasse.
  **Ausgang** · siehe §7.

## 7. Closure-Notiz

**Lieferung.** Der öffentliche `PostgresOutboxStore` bindet die vier Schreibaufrufe der Outbox an
den internen `OutboxWriter`. Die bestehende Aufrufertransaktion liefert die Verbindung für den
angegebenen Mandanten. Der per Transaktion gebundene Pfad prüft beide Löschlimits vor dem ersten
Statement. Die Markierungen bilden genau eine geänderte Zeile auf `true` ab. Beim Löschen
erhält der Aufrufer die tatsächliche Zeilenzahl. Die vier physischen Anweisungen behalten
SQL-Prädikate, Parameterpositionen, Nanosekundenreste, Reihenfolge und Statement-Lebensdauer.
Der Vergleich der kompilierten öffentlichen JVM-Oberfläche auf `81e2bd207` mit `fd91fa72f`
zeigt dieselben Deskriptoren und Konstanten.

**Unit und Matrix.** Die Messung des veröffentlichten Ausgangs endete um 18:41:12 MEZ.
Der erste Unit- und Matrixlauf mit dem Schreibdiff auf `fd91fa72f` endete um 18:42:42 MEZ.
`PostgresOutboxWriteTest` belegt drei bestandene Fälle je JDK. Sie prüfen Markierungsargumente und
Rückgabe, die Bindung der Löschaufträge sowie die positive Limitgrenze vor dem Löschauftrag.
Die Fallbindung führt die Versandlöschung unter SPEC-441 Nr. 5 a) und die Mandantenlöschung
unter Nr. 4 d). Der offene Matrixblock enthält 492 Festlegungen. Die Befundliste ist leer.

**Coverage.** Die ersten beiden Zeilen vergleichen den veröffentlichten Ausgang und den
Schreibdiff mit derselben Auswertungsregel. Die dritte Zeile trennt allein die
`JdbcOutboxWriteAccess` auf dem Lieferstand `17cf49d33` von der Modulzählung.

| Messstand | Gedeckte Zeilen | Zeilen gesamt | Gedeckte Zweige | Zweige gesamt | Fehlende Zeilen bis 80 % |
|---|---:|---:|---:|---:|---:|
| Ausgang `fd91fa72f` | 2.234 | 3.247 | 1.342 | 1.990 | 364 |
| Schreibdiff mit JDBC-Schreibklasse im Nenner | 2.242 | 3.254 | 1.346 | 1.988 | 362 |
| Lieferstand `17cf49d33` mit JDBC-Schreibklasse separat | 2.242 | 3.233 | 1.346 | 1.988 | 345 |

Die separate Klasse `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcOutboxWriteAccess`
misst 0 von 21 gedeckten Zeilen und null JaCoCo-Zweige. Die Ausnahmemessung endete um
18:47:27 MEZ. Die unabhängige kalte Reproduktion auf `81e2bd207` bestätigte die
Modulzählung um 18:50:39 MEZ. Die Moduluntergrenze beträgt 65 %.

**Klassenreproduktion.** `JdbcOutboxWriteAccess` und `OutboxWriter` sind zwischen der ersten
und der kalten Kompilierung bytegleich. Die vollständige Store-Klasse trägt in der ersten
Kompilierung die JaCoCo-Kennung `55283bde72c76837`, in der kalten `096ebf266e6b5efb`.
Der Bytecodevergleich lokalisiert die Differenz im bestehenden Diagnosezweig von `append`.
Die inlinierte `messmarke` verwendet dort in den verglichenen Klassen JVM-Lokale beziehungsweise
Kotlin-Ref-Boxen. Der Quellstand und die Gradle-Konfiguration sind identisch.
Die öffentliche JVM-Sicht des Stores ist bytegleich mit der des veröffentlichten Ausgangs.

**Verträge und PostgreSQL.** `make contract-test` endete um 18:43:09 MEZ mit Exit 0.
Das präzisierte KDoc ändert den Projekteingang. Der native PostgreSQL-Nachlauf auf
`81e2bd207` endete um 18:57:08 MEZ mit Exit 0 und weist 143 bestandene Fälle aus.
`PERS-CT-01` trägt die Rücknahme aller vier Schreibaufrufe. `PERS-CT-05`,
`PERS-CT-13`, `PERS-CT-18` und `PERS-CT-23` tragen Markierung, Geltungsraum und Purge.
Die vorhandenen Adapterfälle belegen Keyset, die inklusive Nanosekundengrenze, Nutzlastaussonderung
und die mandantenbezogene Löschfolge 2, 1, 0 bei Limit 2.

**Gegenprobe.** Der ursprünglich warme Arbeitsbaum prüft veränderte Test-Sollwerte auf
`81e2bd207`. Je JDK melden drei Assertions
die erwartete Abweichung. Die tatsächliche Markierungsrückgabe ist `true` bei erwartetem
`false`. Der Löschaufruf gibt 2 bei erwarteten 3 zurück. Die Limitprüfung meldet
`limit muss positiv sein` bei abweichend erwartetem Fehlertext. Der Lauf endete um
18:54:16 MEZ mit Exit 2.

**Prüfbelege.** [Review](../../../reviews/2026-12-16-slice-478-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-478-abschluss-verifikation.md) belegen den
Technikstand `17cf49d33`. Der kalt kompilierte Prüfbaum übernimmt die Lieferung. Der Folgecommit
zu `81e2bd207` trägt die frisch erzeugten PostgreSQL- und Referenz-Coverage-Messdateien, den
Stempel des nativen PostgreSQL-Nachlaufs sowie die erzeugte Matrix mit `Einheit PASS`.
`make gates` endete auf `17cf49d33` um 19:04:06 MEZ mit Exit 0.
Für den geprüften Lieferdiff nach dem letzten Abgleich mit `main` greift der E2E-Auslöser
nach SPEC-542 Anm. 10 Nr. 7 nicht.

**Validierung.** n/a · technischer Umbau bestehender Persistenzoperationen mit
unverändertem Produktvertrag.

**Risikoausgänge.** Zeitbindung und inklusive Grenze sind nativ belegt. Der Bytecodevergleich
hält die öffentliche JVM-Sicht fest. Die kalte Messung auf dem Quellcommit bindet
Ausnahmeklasse und Modulzählung an die unveränderten Quellen des Lieferstands.
Die nativen Reports belegen die betroffene SQL-Wirkung.

**Steering-Loop.** Die Klassenzählung wird nach Auflösen des vollständigen JVM-Namens
und mit separat belegter SQL-Wirkung freigegeben. Die Sichtung von
[`BEO-ALL/aussage-ueber-den-messumfang-hinaus`](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
bindet die Ausnahme an den tatsächlich gemessenen Umfang. Der Pfadabgleich in
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#3-plan-vor-code)
hält die vier Schreibwege bei Slice 478. Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die deklarierte Repo-Sub-Area `*` (ALL) umfasst die
PostgreSQL-Adapterpfade und die bestehenden Unit- und Integrationsprüfungen.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/aussage-ueber-den-messumfang-hinaus`](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
führt im gesichteten Register 15 Belege. Die Messstände und die tatsächlich ausgeführte native Prüfung
begrenzen die Aussage zur Klassenausnahme.

Alle berührten Sub-Areas sind GF.
