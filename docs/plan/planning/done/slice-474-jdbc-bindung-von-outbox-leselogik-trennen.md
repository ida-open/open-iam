# Slice slice-474: JDBC-Bindung von der Outbox-Leselogik trennen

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
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6.

**Berührte Spec-Stellen:** [SPEC-441](../../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)
Nr. 5 als bestehender Outbox-Vertrag.
[SPEC-537 und SPEC-542](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
als bestehende Nachweisregeln.

**Verantwortlich:** Codex (Zweig `slice-474`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Auswertung vorhandener Outbox-Zeilen lässt sich in ausstehenden Leseseiten und bei der
Einzelspur mit fachlichen Eingaben prüfen. Der schmale PostgreSQL-Zugriff kommt als physische Klassenausnahme
in Betracht, wenn der konkrete Klassenpfad alle bestehenden Nachweisbedingungen erfüllt.

Die PostgreSQL-Persistenz verwendet bereits lokale Nähte aus Slice 338, 339, 340, 347, 348 und 349.
Das Inventar in §3 erfasst Statement-Aufrufe über das Modul. Der erste Schnitt liefert eine funktionierende
Beispielstruktur für Kundennutzen und Testbarkeit an zwei zusammengehörigen Lesepfaden der Outbox.

**Abgrenzung**

- Die Änderung zieht bestehende Auswahl, Zeit- und Wertabbildung aus dem JDBC-Lesecode heraus. SQL-Aussagen,
  Schema, Portvertrag, Verbindungsherkunft, Transaktionsgrenzen und Fehlerausgänge folgen dem Bestand.
- Einfügen, Versand- und Bearbeitungsmarken sowie Löschzugriffe verbleiben im Bestand. Sie haben eigene
  fachliche Orakel und würden den vorbereitenden Leseschnitt ausweiten.
- Eine JDBC-Klassenausnahme richtet sich nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 sowie SPEC-537 Anm. 8 Nr. 5 a). Fachliche
  Logik zählt in der Unit-Messung, die Moduluntergrenze folgt dem Bestand. Das 80-%-Ziel und der Starttrigger von
  [Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger)
  gelten.
- Die modulweite Umstellung ist ein separater Planungsgegenstand. Der Schnitt liefert ein überprüftes Muster.
  [Welle 011 §6](../wave-011-testabdeckung.md#6-out-of-scope-für-diese-welle) begrenzt die Welle auf ihre Testarbeit.
  Die Freigabe umfasst den eigenständigen Pilot außerhalb dieser Welle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ausstehende und noch nicht bearbeitete Seiten sowie die Einzelspur verwenden ein typisiertes internes
      Kotlin-Interface. Die JDBC-Implementierung führt den bestehenden Zugriff aus und liefert Rohwerte.
      Fachliche Auswahl, Grenz- und Wertabbildung bleiben in reinen, ohne JDBC ausführbaren Regeln.
- [x] Unit-Fälle belegen die Übernahme zulässiger Zeilen bis zum fachlichen Limit, das Fortsetzen beim bestandsmäßig
      übersprungenen Ursprungswert, die Abbildung der Bestandsformate und die vorhandene Spur oder `null`.
      `make coverage-check` hält Vorher- und Nachherwerte auf der bestehenden Messbasis fest. Der Verifier
      prüft für eine mögliche Ausnahme den eindeutigen Klassenpfad, tatsächlich null JaCoCo-Zweige und den
      konkreten nativen Träger. Bei fehlender Qualifikation bleibt die Klasse im Modulzähler.
- [x] Die echte PostgreSQL-Integration bestätigt bestehende Datenbankwirkungen für Keyset, Unter-Mikrosekunden,
      Altformate und Einzelspur nach dem Versand. Die betroffenen Operationen nutzen dieselbe mandantengebundene,
      vom Aufrufer gehaltene Transaktionsverbindung. Cursor- und Ressourcenlebensdauer entsprechen dem Bestand.
- [x] `make gates` ist auf dem exakten Lieferstand grün.
      Unit-Stempel und alle Integrations- und Generatorstempel sind gültig.
- [x] Eigenständige Review- und Verifier-Berichte liegen in `docs/reviews/`.
- [x] Die Sensoren weisen geänderte Fallbindungen im selben Commit aus. Die öffentliche Schnittstelle bleibt stabil.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag und dem Ausgang der Registerprüfung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang. Die drei Paarungen prüft die nächste zuständige Wellen-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Alle Kotlin-Pfade in der Tabelle beziehen sich auf das Modul `blf-persistence-postgresql` und sein bestehendes
Paket `io.github.pt9912.openiam.blf.persistence.postgresql`. Neue Dateinamen sind Vorschläge für den Architect.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `src/main/…/PostgresOutboxStore.kt` | refactor | Parameterlosen Einstieg und bestehende JVM-Felder erhalten. `unsent`, `unhandled` und `trace` an den internen Reader delegieren. |
| `src/main/…/OutboxReadAccess.kt` und `src/main/…/JdbcOutboxReadAccess.kt` | neu | Internes Kotlin-Interface mit festen Zugriffen für erste unversandte Seite, Fortsetzung, unbehandelte Seite und Einzelspur. Die JDBC-Klasse hält die gemeinsame Ausführung und bindet nur die Parameter des jeweiligen Selects. |
| `src/main/…/OutboxReadValues.kt` | neu | `OutboxReader` wählt den Zugriff für die erste Seite oder Fortsetzung und wertet Rohwerte für Zeit, Ursprünge und Bestandsformate aus. |
| `src/test/…/PostgresOutboxReadTest.kt` | neu | Reiner Fake der Lesenaht und eigenständige Orakel für die bestehende Auswahl und Abbildung nach SPEC-441 Nr. 5. |
| `src/integration/…/PostgresOutboxStoreIntegrationTest.kt` und `PersistenzVertragsfaelleTest.kt` | bei Beleglücke ergänzen | Vorhandene native Keyset-, Altformat- und Versandfälle sowie den Vertragsfall zum Filter für unbehandelte Zeilen ausführen. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Neue Fallbindung dokumentieren. Wird ein nativer Fall ergänzt, zusätzlich den [Integrationssensor](../../../../harness/sensors/integration-test.md) nachziehen. |
| `stempel/` | Läufe schreiben | Aktuelle, ausschließlich vom bestandenen Target erzeugte Einheiten liefern. |

| Bestehender Eingang | Unit-Orakel | PostgreSQL-Orakel |
|---|---|---|
| Seite ohne Cursor oder Fortsetzung, zulässige Zeile und übersprungener Ursprungswert, Limit 0 und positives Limit | Reihenfolge, Filterergebnis und exakte Abbruchgrenze auf typisierten Werten prüfen. | Der Keyset-Bestandsfall beobachtet Zeit- und UUID-Reihenfolge. Portfälle prüfen den vorhandenen Filter für auszuwählende Zeilen. |
| Einzelspur fehlt oder ist nach dem Versand noch vorhanden | Abwesendes Ergebnis, vorhandene fachliche Ursprünge, exakte Zeitwerte und persistierten Digest prüfen. | Der Versand-Bestandsfall beobachtet den vorhandenen Spurbestand mit entferntem Nutzinhalt. |
| Gültiges Text-, JSONB- oder Bytea-Bestandsformat der jeweiligen Spalten | Gültige Nutzwerte und vorhandene Regeln für die Herkunftsabbildung aus Rohwerten prüfen. | Bestehende JSONB-/Bytea-Läufe lesen die tatsächlichen PostgreSQL-Spaltentypen einschließlich der bestehenden Konvertierung. |

Das Interface bietet feste Leseoperationen mit typisierten Eingaben und Rohwerten an. Die Fortsetzung verlangt
einen Anker, dessen Zeit und Kennung der JDBC-Zugriff zusätzlich zum Mandanten bindet. Der parameterlose
`PostgresOutboxStore` bindet den internen `OutboxReader` an die JDBC-Implementierung und die Verbindung der
laufenden Transaktion. Die Unit-Fälle für Auswahl und Abbildung binden denselben Reader an typisierte Rohwerte
aus der Fixture. Der Fall zur Limitprüfung prüft auch den öffentlichen Store-Einstieg. `Connection`,
`PreparedStatement` und `ResultSet` bleiben auf JDBC-Seite.
Der Architect bestätigt den Zuschnitt auf `6c55333b8`. Ein Callback hält den typisierten Cursor an den
Ressourcenbereich von Statement und Resultset gebunden. Nach Erreichen des Limits wird kein weiterer
Cursorschritt angefordert. Die Schleife liest zuerst den Ursprungsrohwert und bildet die übrigen Spalten
bei einem gültigen Ursprungswert ab. SQL, Parameterreihenfolge, `fetchSize`, Fehlerabbildung und
Transaktionsbindung folgen dem Bestand. Die Verbindung wird auch bei Limit 0 oder einem negativen Limit
vor der Limitprüfung aus der vorhandenen Transaktion bezogen.

`PostgresOutboxStoreIntegrationTest` beobachtet `unsent` und `unhandled` im Keyset-Fall, `trace` nach dem Versand
und die historischen JSONB- und Bytea-Zeilen. Der bestehende Outbox-Vertragsfall in `PersistenzVertragsfaelleTest`
beobachtet den physischen Filter für unbehandelte und unversandte Zeilen mitsamt Reihenfolge und Limit.

**Bestandsinventar.** Auf dem veröffentlichten Stand `4fab466a3` verwenden 17 Kotlin-Hauptquelldateien im
konkreten Adapterpaket einen der drei Statement-Aufrufe. Die Suchtreffer zählen auch schon getrennte
JDBC-Implementierungen und belegen keine Eignung für Ausnahmen.

```bash
git grep -lE '[.](prepareStatement|createStatement|prepareCall)\(' 4fab466a3 -- \
  blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql
```

**Mögliche JDBC-Klassenausnahme.** Der Pfadname `JdbcOutboxReadAccess.kt` ist ein Plankandidat. Eine Aufnahme in
die bestehende Liste verlangt den eindeutigen repo-relativen Hauptquellpfad und den dazu passend aufgelösten
vollständigen JVM-Namen. JaCoCo weist der tatsächlich übersetzten Klasse null Zweige zu. Der Reviewer bestätigt,
dass sie den physischen Zugriff und die Zuordnung der Spalten trägt und fachliche Bedingungen oberhalb der Naht
gemessen werden. Der Verifier bindet den tatsächlich bestandenen PostgreSQL-Lauf mit Testmethode und Operation pro
ausgenommener Klasse. Die Messung hält Zeilen und Zweige je Klasse mit und ohne Ausschluss getrennt fest.

Sobald mehr als zehn JDBC-Klassen ausgenommen wären oder eine ausgenommene Klasse mehr als 50 gemessene Zeilen
hätte, ist die Reevaluierung nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) fällig.
Der Nachweis für die aufgelöste JDBC-Ausführungsklasse steht in §7.

Der freigegebene Pilot besitzt `unsent`, `unhandled`, `trace`, ihre Lesenaht und die zugehörigen Pilot-Tests.
Der [Pfadabgleich mit Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#pfadabgleich-mit-slice-474)
hält dessen verbleibende fachliche Orakel, übrige Outbox-Operationen und eigene Coverage-Abnahme. Slice 350
liegt in `open/`. Sein archivierter kumulativer Versuch wird vor der nächsten Messung gegen den veröffentlichten
Pilotschnitt abgeglichen. Die sechs lokalen Nähte aus den bereits abgeschlossenen Slices dienen als Beispiele.

Der lokale 350-Versuch mit 2.282 von 3.206 Zeilen (71,1 %) und einem Rest von 283 Zeilen ist ein separater
Messstand. Darin sind sechs Versuchsklassen mit 92 ungedeckten Zeilen und null Zweigen getrennt erfasst.
Die Differenz von 74 zum Zielrest mit diesen Zeilen im Modulzähler ist im Rest 283 bereits enthalten.
§7 hält für den Pilotschnitt Deckungszähler, Nenner, Untergrenze und verbleibende Zeilen bis 80 % fest.

**Messbasis.** `make coverage-check spec-abdeckung` endete auf `9d56d077f` um 17:01:26 MEZ mit Exit 0.
PostgreSQL-Persistenz erreicht 2.166 von 3.230 Zeilen (67,0 %) bei 65 % Untergrenze. Bis 80 % fehlen 418.
`6c55333b8` ändert danach Plan-Markdown. Die Matrix des Ausgangslaufs führt die native Persistenzeinheit als PASS.
Der bisherige Integrationsbeleg steht in
[Slice 475 §7](../done/slice-475-abweisung-fehlender-und-nicht-typpruefbarer-regelstaende-belegen.md#7-closure-notiz).
Die erneute PostgreSQL-Stichprobe auf `6c55333b8` endete um 17:06:08 MEZ mit Exit 0. Die Integration lieferte
143 bestandene Fälle, darunter alle sieben Fälle von `PostgresOutboxStoreIntegrationTest`.

**Pilotmessung.** §7 vergleicht den veröffentlichten Ausgang und den Pilot mit und ohne JDBC-Ausnahme.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Priorisierung als eigenständiger Slice liegt vor. Der Architect hat den
Leseschnitt gegen den veröffentlichten Bestand bestätigt. Die bestehende Outbox-Integration liefert einen
grünen Ausgangsbeleg und die erzeugte Coverage-Messung liefert Zähler, Nenner und Untergrenze desselben
Hauptzweigstands. Der Pfad- und Orakelabgleich mit Slice 350 ist verlinkt; kein beanspruchter Lauf schreibt auf
denselben Pfaden.

**Rückführungen**

- `in-progress` → `next`: Die JDBC-Naht lässt sich nur mit geänderter SQL-, Cursor- oder Transaktionssemantik
  bilden, oder ein weiterer fachlicher Pfad wird zur Voraussetzung. Der Planner und Architect schneiden erneut.
- `in-progress` → `open`: Eine nicht klassifizierte Differenz zum Ausgangsverhalten blockiert den Nachweis, oder
  der vorgesehene Bestandsträger ist fachlich ungeeignet. Ursache und Rückführungsbedingung in §6 festhalten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle drei Lieferpunkte sind belegt. `make test` und `make coverage-check` liefern die Unit- und Modulmessung.
Die PostgreSQL-Persistenzeinheit in `make integration-test` prüft die echten Zugriffe.
Vorher und nachher stehen Zähler, Nenner, Untergrenze, beobachtete Testmethoden, Exit und Commits in §7.
Für jede eingetragene Klassenausnahme nennt §7 zusätzlich den Klassenpfad, die übersetzten JaCoCo-Werte und
den nativen Träger.
Das exakte Vollgate und der Stempelabgleich sind grün. `make integration-test` erneuert ungültige Stempel
der Integrations- und Generator-Einheiten nach SPEC-542 Anm. 10 Nr. 6 a). E2E-Pflichten folgen dem finalen Diff
nach SPEC-542 Anm. 10 Nr. 7. Nach unabhängiger Review und Verifikation schließt §7 mit einem Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine vorgezogene Projektion könnte SQL-Reihenfolge, Auswahlgrenze oder die Cursor-Lebensdauer verändern.
  Native Keyset-Fälle und Datei-Review prüfen die tatsächliche Abfolge. **Ausgang** · siehe §7.
- Die Formate der Bestandszeilen unterscheiden sich in der physischen Spaltenbindung. Native Altformat-Fälle
  binden die Interpretation an dieselben fachlichen Werte. **Ausgang** · siehe §7.
- Ein Messbericht kann die Wirkung bereits eingerechneter Versuchsausnahmen doppelt zuschreiben. Der getrennte
  Vorher-Nachher-Vergleich führt den Zähler, Nenner und die Einträge je Messstand. **Ausgang** · siehe §7.
- Eine Überschneidung mit Slice 350 würde dieselbe Änderung zweimal beanspruchen. Der Pfad- und Orakelabgleich
  vor dem Start hält die Zuständigkeit fest. **Ausgang** · siehe §7.

## 7. Closure-Notiz

**Lieferung.** Der öffentliche `PostgresOutboxStore` delegiert Lesezugriffe an den internen `OutboxReader`.
Er wählt zwischen der ersten unversandten Seite, dem Fortsetzen, den unbearbeiteten Einträgen und der
Einzelspur. `JdbcOutboxReadAccess` führt feste Abfragen auf der vorhandenen Transaktionsverbindung aus.
Der Reader prüft Ursprünge vor dem Lesen der Nutzdaten und hält das fachliche Limit ein. Der Cursor lebt
innerhalb von Statement und Resultset.

**Unit-Zeilenabdeckung.** `make coverage-check` vergleicht den veröffentlichten Ausgang mit dem Pilot.
Die beiden Pilotzeilen beruhen auf denselben kompilierten Kotlin-Quellen. Der zweite Lauf berücksichtigt
den Eintrag in `tools/repo/coverage/jdbc-ausnahmen.tsv`.
Die Moduluntergrenze beträgt 65 %. Die Tabelle gibt die Gate-Anzeige wieder.

| Messstand | Gedeckte Zeilen | Zeilen gesamt | Anteil | Gedeckte Zweige | Zweige gesamt | Fehlende Zeilen bis 80 % |
|---|---:|---:|---:|---:|---:|---:|
| Ausgang `9d56d077f` | 2.166 | 3.230 | 67,0 % | 1.304 | 1.990 | 418 |
| Pilot mit JDBC-Klasse im Nenner | 2.227 | 3.269 | 68,1 % | 1.339 | 1.990 | 389 |
| Pilot `505e76353` mit JDBC-Ausnahme | 2.227 | 3.247 | 68,5 % | 1.339 | 1.990 | 371 |

Die Ausnahme trifft `io.github.pt9912.openiam.blf.persistence.postgresql.JdbcOutboxReadAccess` mit
0 gedeckten von 22 Zeilen und null JaCoCo-Zweigen. `JdbcOutboxCursor` bleibt mit seinen neun Zweigen Teil
der Messung. Die Klasse ist der zweite Eintrag in der JDBC-Ausnahmeliste. Der Pilot deckt 61 zusätzliche
Zeilen und verkleinert den Abstand zum 80-%-Ziel um 47 Zeilen. Slice 350 behält seinen eigenen Starttrigger.

**Unit, Verträge und PostgreSQL.** `PostgresOutboxReadTest` besteht auf JDK 21 und 25 mit je fünf Fällen.
`make contract-test` bestätigt 558 Vertragsfälle. `make integration-test` endete um 17:41:24 MEZ
mit Exit 0. Die erneuerte PostgreSQL-Persistenzeinheit besteht mit 143 Fällen, darunter sieben in
`PostgresOutboxStoreIntegrationTest`. Keyset mit und ohne Fortsetzungsanker, die unbearbeitete Seite,
Unter-Mikrosekunden, JSONB und Bytea, Versand und Trace sowie der Outbox-Portvertrag tragen das Verhalten
auf dem JDBC-Pfad. `make stempel-check` ist grün.

**Gegenproben.** Zwei getrennte Prüfbäume belegen rote Assertions auf beiden JDKs. Die erste Fassung
deckt Reihenfolge, Altformat-Header, Limitfehler und Versandzeit ab. Der feste SQL-Stand belegt die
aufgezeichnete JDBC-Operation der ersten Seite ohne Anker. Die Berichte binden die regulären Quellen
an die jeweiligen abweichenden Sollwerte.

**Prüfbelege.** [Review](../../../reviews/2026-12-16-slice-474-abschluss-review.md) und
[Verifikation](../../../reviews/2026-12-16-slice-474-abschluss-verifikation.md) bestätigen `505e76353`.
`make gates` endete um 17:53:49 MEZ auf dem Technikstand mit Exit 0. Der Abschluss ergänzt danach
Markdown, das der Pre-push-Hook über `make docs-check-host` prüft. Der Diff berührt keinen Auslöser
aus SPEC-542 Anm. 10 Nr. 7.

**Validierung:** entfällt. Der Pilot erhält das bestehende Produktverhalten.

**Risikoausgänge.** Die native Keyset-Prüfung bestätigt Reihenfolge und Grenze. Die Nutzung des Cursors
bleibt auf den Statement-Block begrenzt. Native Formatfälle belegen Text-, JSONB- und Bytea-Werte.
Der Vergleich verwendet denselben kompilierten Piloten für beide Nenner. Der §3-Pfadabgleich ordnet
die Leser diesem Pilot zu. Der kumulative Slice-350-Versuch hat seinen eigenen Messstand.

**Steering-Loop.** Kotlin-`internal` erzeugte im ersten Entwurf einen öffentlichen JVM-Konstruktor.
Die Testnaht liegt in der internen Reader-Klasse. Der Verifier vergleicht die kompilierten öffentlichen
Deskriptoren und die vorhandenen Konstanten gegen die Ausgangsklasse. Die Laufberichte führen synthetische
Compiler-Zugriffe separat.
[Beobachtung zum Messbeleg](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/evidence/slice-474.md)

### Nachlauf der Klassenmessung

Am 2026-12-16 um 18:16:38 MEZ bindet `2072bcb56` zwei Coverage-Messdateien an ihre Testeingänge.
Bei `test-blf-testing-jdk21` stammt der Beleg bei gleichem Eingang aus `223f855ee`.
Bei `test-blf-persistence-postgresql-jdk21` bestätigt der erneuerte JaCoCo-Beleg die Kennung
`3461421ea43db672` des kompilierten `PostgresOutboxStore`. Der vorige Beleg enthielt für diese
Klasse die Kennung `55dcb418543acc8e`. Die unabhängige Nachprüfung auf `a334715c2` bestätigt
die Klassenkennung um 18:20:12 MEZ und misst 2.227 von 3.247 gedeckten Zeilen sowie 1.339
von 1.990 gedeckten Zweigen. Bis 80 % fehlen auf dieser Basis 371 Zeilen.

Mit den zusätzlichen Referenz-Unit-Fällen von Slice 477 misst der kombinierte Technikstand
`78bdac9ba` 2.234 von 3.247 gedeckten Unit-Zeilen und 1.342 von 1.990 Zweigen. Bis 80 % fehlen 364 Zeilen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Repo-Sub-Area `*` (ALL) umfasst die Adapterpfade und die bereits
gebundenen Unit- und Integrationsprüfungen. Ports, Architektur und Sensorbindung bleiben Teil derselben Sub-Area.
Die einzige vorgesehene Änderung in der Sensorbeschreibung führt die neuen Fälle.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/verhalten-erst-im-ganzen-weg`](../observations/BEO-ALL/verhalten-erst-im-ganzen-weg/state.md) ist offen
und führt einen Beleg. Die Beobachtung bindet die Datenbankwirkung an den nativen Lauf. Die bereits verkörperte
Regel
[`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/state.md)
führt die Orakel für den bestehenden Zustand und seine Bedingungen.

Alle Sub-Areas sind GF gemäß [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
