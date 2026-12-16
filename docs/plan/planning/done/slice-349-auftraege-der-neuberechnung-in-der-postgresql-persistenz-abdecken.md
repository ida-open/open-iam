# Slice slice-349: Aufträge der Neuberechnung in der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 c), d), g) und Nr. 6 · `SPEC-004` b), i), j) und l) · `SPEC-300` Nr. 5 ·
`SPEC-386` Nr. 8 e) und Nr. 9 a) · `SPEC-402` · [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation)
Nr. 4 und 5 · `SPEC-539` (Untergrenze) · `SPEC-542` Anm. 10 Nr. 6 und 7 · `SPEC-545` Anm. 12 (Matrix).

**Verantwortlich:** Codex · Zweig: `slice-349`.

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle belegen die Adapterlogik für Aufträge, Aktivierungsaufträge, offene Urheber und Vermerke der
Neuberechnung in `blf-persistence-postgresql`. Fälligkeit, Lease-CAS und Reihenfolge folgen `SPEC-441` Nr. 6 und
`SPEC-004` j). Die vorhandenen PostgreSQL-Fälle in §3 belegen die Wirkung der Abfragen und Sperren.

**Ist und Ziel:** Die Vorabmessung des Moduls liegt im
[Plan zu 347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md#1-ziel-und-abgrenzung).
Nach der Closure von
[slice-338](../done/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md)
misst der Lauf mit `make coverage-check` Modulwert, Untergrenze und ungedeckte Zeilen der Klassen aus §3 auf dem
dann gültigen `main` und trägt sie mit Commit in §3 ein. Das Modul hebt seine Untergrenze nach der Sperrklinke an.
Die Reihe bis [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
trägt das Ziel von 80 % aus `make test`. `make durchstich-abdeckung` dient der Diagnose.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Speicher setzt die Fälligkeit und das übergebene `limit` um. `SPEC-510` begrenzt die Übernahmegruppe der Engine,
  die den Auftrag in einer Transaktion übernimmt und ihn danach verarbeitet. Objektrückschreiben, Backoff,
  Versuchszähler, Fencing des Workers und Aktivierungsgruppen tragen die Engine-Fälle in
  [slice-346](../done/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md). Die Auswahl nach
  Abhängigkeitsgraph, Zustellung und Nachholen gehören zu
  [slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md) und
  [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md). Der Prozessneustart mit Datenhaltung,
  Outbox und Queue ist der eigene Nachweis der Messmethode von
  [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- `SPEC-489` bindet Berechtigung, gefilterte Sicht und `nextCursor`, Befehle `resume` und `discard`, Audit und
  Fehlermeldungen an den Driving Port der Engine. Hier gilt die rohe Speicherseite mit
  `status`, `objectId`, `after` und `limit` nach `SPEC-441` Nr. 6 c). Der Vermerkspeicher erhält den gelieferten
  Wert samt Eingaben und Urhebern. Die Entscheidung, wann ein Vermerk entsteht, endet oder `rewritten` wechselt,
  bleibt in der Engine (`SPEC-386` Nr. 9 a)).
- Berechnungsstände, ihre Migration und Zählersperren sowie das Kodekformat von `RecalculationBaselineJson` trägt
  [slice-339](../in-progress/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md).
  Hier bleibt die Bindung des
  vorhandenen Kodeks am Vermerk. Satzspeicher und Schlüsselsperren liegen bei slice-347, registrierte Objekte und
  deren Wertzuordnung bei
  [slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md),
  Objekt-, Relations- und Befehlsspeicher bei slice-338. Der Slice führt die vorhandene Transaktionsklammer weiter.
- Der Hauptcode dieses Slice trägt die Testnähte gemäß §3 und
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Filter, konkurrierende Schreiben und atomare
  Sperren bleiben in PostgreSQL. Die Unit-Fälle belegen die Entscheidungen über der Naht. Die PostgreSQL-Fälle in §3
  belegen die Datenbankwirkung.
- Das Ziel misst ausgeführte Zeilen in `make test`. Ein Fall braucht eine Zusage, die sein Orakel prüft
  ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)). Weicht der Bestand von
  dieser Zusage ab, bekommt die Abweichung einen benannten Träger. Das erwartete Ergebnis folgt dem geltenden Vertrag.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Aufträge: Die Fallmatrix in §3 belegt im Adapter Lesen, Einfügen und Wiederholung, die Rückgabe des
      Lease-CAS sowie getrennte Zustände, Fälligkeitsgrenzen und Sortierkriterien. Die PostgreSQL-Träger belegen
      tatsächliche Sperrwirkung, konkurrierende Einfügung und atomare Aktualisierung.
- [x] Aktivierungen und offene Urheber: Die Fallmatrix in §3 belegt die Schlüssel und Werte, den Aktivierungs-CAS
      sowie die Auswahl ungebundener Einträge. `attachJobs` und `completeJob` erhalten verbleibende Einträge,
      `eraseTenant` hält Mengenlimit und Anzahl vollständiger Datensätze.
- [x] Vermerke: Die Fallmatrix in §3 belegt Schlüssel, Portformen, unveränderte Felder, exklusiven Seitenanker und
      Compare-and-Set. Der skalare Leser unterscheidet einen fehlenden Ausgangswert vom vorhandenen portablen Wert,
      den er nach `SPEC-441` Nr. 6 i) als Fehler behandeln muss.

### Abnahme und Closure

- [x] Zustands- und Satztabelle: Jede Zusage in §3 hat den erwarteten Ausgang pro Eingangsstand, bei zugesagter
      Rangfolge auch pro Paar. Der Stand nennt je Zelle den Unit-Fall, einen vorhandenen Integrationsträger oder
      die begründete Grenze.
- [x] Eine JDBC-Klassenausnahme erfüllt §3 und §4. Nutzt der Slice sie erstmals, liegen Gate-Bindung, beide
      Festlegungsstellen und Gegenproben vor. Führt er die Klasse im Nenner, wandert eine ausstehende Folgepflicht
      nach §5 der Welle an den ersten tatsächlichen Ausschluss.
- [x] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur
      `blf/adapters/driven/blf-persistence-postgresql/src/test/`, die Fälligkeits- und Bereichsproben aus §3,
      `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt`, `docs/developer/spec-abdeckung.md` und `stempel/`, dazu die Testnähte
      und die Testbindungen in `harness/README.md`, `harness/sensors/test.md` und `harness/sensors/integration-test.md`.
      Bei einem ersten JDBC-Klassenausschluss kommen die in §3 benannten Änderungen hinzu.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Der Unit-Bestand steht in
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)
      §3. Neue Kennungen reichen jeweils bis zum beobachteten Orakel.
- [x] `make gates` ist grün. `make stempel-check` meldet auf dem Verifikationsstand gültige Integrations- und
      Generator-Stempel. Gibt es eine ungültige Einheit, fährt der Implementer `make contract-test` und
      `make integration-test` und committet die erzeugten Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Enthält der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand, der nach `main` geht. §7 verankert Exit und Commit je Target
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` | neu, update | Fälle gegen Fakes und reine Wertefunktionen aus §2 |
| `PersistenzVertragsfaelleTest.kt` im Integrationsquellsatz des Adapters | update | Bestehende Fälligkeitsprobe um Lease-Grenze und verworfenen Zustand ergänzen, JDBC-Zahlenbereich des Versuchszählers halten |
| `PostgresRecalculationStore.kt` mit interner Auftragsnaht | update | Anfragen mit Mandant, Ursache, Sperrwahl, Zeit und Limit, Abbildung der Auftragszeile, Wiederholungsentscheidung |
| `PostgresRecalculationInputs.kt` mit interner Eingangsnaht | update | Schlüssel und CAS der Aktivierung, Anheften und Entfernen, Eintragsanker und Löschbudget |
| `PostgresRecalculationBlocks.kt` mit interner Vermerknaht | update | Schlüssel, Anker, CAS-Wahl, Abbildung zwischen skalarem und portablem Port |
| `PostgresRecalculationData.kt` | update | reine Abbildung der Zeitwerte und Urheber aus gelesenen Spaltenwerten |
| `PostgresRecalculationAccess.kt` | neu | Wiederverwendete SQL-Naht und die getypte UUID-Mengenbindung |
| `PostgresRecordSql.kt` | update | Bestehenden JDBC-32-Bit-Zugriff für den Auftragsversuchszähler in der Zeilennaht anbieten |
| `harness/README.md`, `harness/sensors/test.md` und `harness/sensors/integration-test.md` | update | Testbindung der Unit-Fälle und der nativen Fälligkeitsprobe |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenze nach der Sperrklinke, gleiche Zeile in beiden Trägern |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach letztem Merge aus `make spec-abdeckung`, ausschließlich aus Läufen geschriebene Stempel |

**Startmessung auf `c773308a7`.** `make -j3 coverage-check` endete am 2026-12-16 um 05:27 MEZ mit Exit 0.
Der Bericht unter `build/reports/coverage-check/coverage-check.json` misst für `blf-persistence-postgresql`
50,7 % Zeilen (1618/3190) und 52,0 % Zweige (1018/1954) bei 50 % Untergrenze. Die Klassenauswertung nutzt
dieselben PASS-Messdateien und zählt einschließlich der Binnenklassen.

| Klassenfamilie | Zeilen gedeckt / gesamt | Zeilen ungedeckt | Zweige gedeckt / gesamt |
|---|---:|---:|---:|
| `PostgresRecalculationStore` | 0 / 137 | 137 | 0 / 58 |
| `PostgresRecalculationInputs` | 0 / 133 | 133 | 0 / 44 |
| `PostgresRecalculationBlocks` | 0 / 93 | 93 | 0 / 40 |
| `PostgresRecalculationDataKt` | 0 / 21 | 21 | 0 / 14 |

**Reihenfolge.** Zuerst Auftragsidentität, Wiederholung, Lease-CAS, Zustände, Fälligkeit, Typ und Seitenparameter.
Danach folgen Aktivierung, offene Urheber und das Löschbudget, dann skalare und portable Vermerke. Die vorhandene
`RecordSql`-Naht trägt Zeilen und Schreibzahlen. UUID-Mengen verwenden dieselbe Transaktionsverbindung und die
bestehende PostgreSQL-Arraybindung. `NeuberechnungsWerte.pruefen` ergänzt den Zeitpunkt nach Lease-Ablauf und
einen zur Abrufzeit passenden `DISCARDED`-Auftrag. Die übrigen PostgreSQL-Träger stehen in der Satztabelle.
Alle JDBC-Klassen der Persistenz zählen zur Modulabdeckung. Slice 341 trägt die gemeinsame Ausnahmeauswertung.

**Nativer Vorabbeleg.** `make integration-test-blf-persistence-postgresql` endete auf `fbe6f0f7b` am
2026-12-16 um 05:42 MEZ mit Exit 0. Die Vertragsmethode „RecalculationStore erfüllt den Persistenzvertrag
und hält exakte Werte“ enthält die Fälligkeitsprobe an Lease-Ablauf +1 ns und den zeitlich passenden
verworfenen Auftrag, der in der Auswahl fehlt. Der Lauf schrieb den Integrationsstempel.

**Prüfstand nach Zusammenführung.** `make -j3 spec-abdeckung coverage-check contract-test docs-check-host`
endete auf `78e0cc7ed` am 2026-12-16 um 06:02 MEZ mit Exit 0. Alle 23 neuen Unit-Fälle liefen auf JDK 21
und JDK 25; der Vertragsbericht enthält 558 PASS. Die Persistenz erreicht 61,9 % Zeilen (1925/3106)
und 60,2 % Zweige (1189/1974). `SPEC-539` und das Gate führen deshalb 60 % als Untergrenze der Persistenz.

**Frischer PostgreSQL-Nachweis.** `make integration-test` endete auf `694026180` am 2026-12-16
um 06:04 MEZ mit Exit 0. Die Stichprobe `integration-blf-persistence-postgresql-jdk21` lief mit
142 Fällen in 30 Suiten ohne Ausfälle oder übersprungene Fälle; alle vier übrigen Einheiten meldeten PASS
aus ihren gültigen Stempeln. Der Lauf schrieb den Persistenzstempel mit dem Eingangs-Hash
`74880629c62e9153251ba4511eedd40c2496cd20abf45e376075ba75d7d7e671`.

**Review-Nacharbeit.** Die Ursachenzuordnung variiert zusätzlich die Paketkennung. Die Abschlussprobe
beobachtet den SQL-Auftrag und seinen Schlüssel. Die Integrationsfälle tragen die atomare Wirkung.
Der numerische JDBC-Leseweg des Auftragsversuchszählers bleibt 32 Bit. Am vorhandenen Integrationsfall
belegt ein synthetischer gespeicherter Wert jenseits der Int-Grenze die bisherige Fehlerklassifikation.

`PostgresRecalculationStoreTest` beobachtet die Auftrags- und Ursachensuche, Wiederholung, Konflikt bei belegter
Auftragskennung, Mandantenargument, Lease-CAS, Fälligkeit, offene Zustände und Seitenfilter. Neun neue Fälle
bestanden auf JDK 21 und 25. Die Matrix meldet keine Befunde, der Vertragsbericht 558 PASS. Die Modulzeilen liegen
bei 54,7 % (1739/3177). Die native Lease-Probe liegt im Integrationsquellsatz.

`PostgresRecalculationInputsTest` hält Aktivierungsidentität und Versionsvergleich, Urheberschlüssel und
Mandantenabweichung, Anker und Job-Anheftung, einzelnen Abschlussauftrag und Restlimit. Sieben Fälle bestanden
auf JDK 21 und 25. Die Matrix meldet keine Befunde. Die Messung liegt bei 58,1 % Modulzeilen (1818/3128).

**Testnähte und Umfang.** Der Startabgleich zählt die ungedeckten Zeilen in
`PostgresRecalculationStore`, `PostgresRecalculationInputs`, `PostgresRecalculationBlocks` und in der
Datei-Fassade von `PostgresRecalculationData.kt`. Er hält den Umfang in §3 je Liefer-Punkt und die übersetzten
Klassen fest. Die drei operativen Nähte nehmen die vorhandene Transaktion und getypte Schlüssel, Optionen oder
ein Änderungsobjekt entgegen. Die Beobachtung im Fake sind diese Argumente, rohe Zeilenwerte oder betroffene
Zeilenzahlen. Vorhandene Port-Signaturen, öffentliche Konstruktion und Delegation an Stände bleiben erhalten.

- Die Auftragsnaht deckt Kennung, Ursachentyp, Fälligkeit und Liste sowie Einfügen und Vergleichsschreiben ab.
  Die Naht liefert rohe Zeilen bzw. das Ergebnis der Schreibanweisung. Auswahl der Ursachenspalte, Prüfung eines
  Einfüge-Wiederholungsfalls und Abbildung der Werte bleiben in der getesteten Logik. `due` bleibt eine
  PostgreSQL-Auswahl mit Sperre und Limit in derselben Transaktion.
- Die Eingangsnaht hat getrennte Anfrageformen für Aktivierungsaufträge und offene Urheber, zum Anheften von
  `jobs` oder Entfernen ungebundener Einträge und für einen begrenzten Löschschritt. Die Koordination reicht die
  Restgrenze nach der beobachteten Zeilenzahl weiter. `completeJob` bleibt atomar auf den betroffenen Urheberzeilen.
- Die Vermerknaht liest rohe Werte aus der Vermerkzeile und reicht getrennte Befehle für Neuanlage, Austausch
  und Löschen weiter. Die getestete Logik wählt anhand der erwarteten Version, prüft den Mandanten des Schlüssels und
  bildet zurück auf den gewünschten Porttyp. `RecalculationBaselineJson` bleibt der vorhandene Kodek.
- Für die Zeitzerlegung, das Zusammensetzen des Zeitwerts und das Lesen des Ursachentexts dienen die gelesenen
  Werte einschließlich der Speicherform als Parameter.
  JDBC liest die Spalten und bindet die vorbereiteten Werte. Ein Fake implementiert weder `Connection`,
  `PreparedStatement` noch `ResultSet`. SQL-Textvergleiche belegen weder atomare Konkurrenz noch Isolation.

### Zustands- und Satztabelle

| Stelle und Eingangszustände | Unit-Orakel an Naht und Port | PostgreSQL-Orakel und Grenze |
|---|---|---|
| `SPEC-441` Nr. 2 g) (1) bis (3), `SPEC-300` Nr. 5. Geltungsräume `TENANT(A)` und `INSTALLATION`, Aufruf A oder B und passender oder abweichender Argumentmandant. | Der Unit-Fall beobachtet bei `TENANT(A)` die Weitergabe von A an die Naht. Abweichende Mandanten in Auftrag, Aktivierung, Eingabe, Vermerk und Seitenanker ergeben `ScopeViolation` vor dem Speicherauftrag. | `PERS-CT-18` belegt A in `TENANT(A)`, B in `INSTALLATION`, die Abweisung des abweichenden Geltungsraums und fremder Datensätze, unveränderte Bestände und die Meldung ohne Mandantenkennung. `OutboxUndNeuberechnungsspeicherIntegrationTest` hält den Fehlertyp pro Operation. `PostgresRecalculationIntegrationTest` prüft gültige und fremde Seitenanker für A in beiden Geltungsräumen. |
| `SPEC-441` Nr. 6, `SPEC-441` Nr. 2 c/d) und `SPEC-004` i): Fund oder Fehlen, lesend oder sperrend. Neue Einfügung, Wiederholung und je ein abweichender Schlüsselteil. Gleicher Text von Änderungs-UUID und Paketkennung. | Kennung oder Objekt, Paket, Stand, typisierte Ursache und Ursachen-Version korrekt weitergeben. Die wiederholte Einfügung mit gleichem Ursachenschlüssel erhält die vorhandene Zuordnung. Eine bereits belegte `jobId` mit anderem Ursachenschlüssel ergibt `CONFLICT`. | `PERS-CT-12` (`jobIdentity`) und `PostgresRecalculationIntegrationTest` (parallele Einfügung, unzulässige gespeicherte Ursachentypen). Das Port-`findByCause` nimmt eine Änderungs-UUID. Ein zusätzlicher Suchport für Paketursachen gehört nicht zum Schnitt. |
| `SPEC-441` Nr. 6, `SPEC-004` b), j) und l): `PENDING` vor, bei und nach `now`. `IN_PROGRESS` mit Lease vor, bei und nach `now`. Übrige Zustände. Gleiche Zeit mit gegensätzlicher Kennungsordnung. Unter, auf und über `limit`. Passende und alte Lease-Version sowie unbekannte Jobkennung. | `due` reicht Zeitpunkt samt Präzision und Limit durch und verändert keinen Auftrag. `update` reicht die erwartete Lease-Version getrennt von den zu schreibenden Feldern durch und gibt Erfolg allein bei einem Treffer zurück. Zeitabbildung erhält NULL und Nanosekunden. | `PERS-CT-12` (`dueSelectsTheDueJobs`, `dueOrdersTiesByJobId`, `heldJobsAreMissing`) belegt Fälligkeit, Gleichstand, Limit und Überspringen gehaltener Zeilen. `PERS-CT-06` belegt passende und veraltete Lease-Version. `NeuberechnungsWerte.pruefen` deckt die Nanosekundenkante von `nextRunAt` beidseitig und `leaseUntil` bis zum Gleichstand ab. Die Probe erhält zusätzlich den Zeitpunkt 1 ns nach Lease-Ablauf und einen zeitlich passenden `DISCARDED`-Auftrag, den `due` auslässt. |
| `SPEC-441` Nr. 6 b/c), Nr. 4 e): Alle fünf Zustände je zwei Regelständen und Mandanten. Filter einzeln und kombiniert, Anker und Limit. | `countPending` und `countQuarantined` geben ihren eigenen Zustand weiter und bilden die vollständige Regelkennung ab. `unfinished` hält die Objektmenge. `list` reicht beide Filter, Anker und Limit unabhängig weiter. | `PERS-CT-24` und `OutboxUndNeuberechnungsspeicherIntegrationTest` prüfen echte Filter, Zählungen und Seiten. Verdichtung zu Metriken und lesbaren Driving-Port-Seiten liegt oberhalb des Speichers. |
| `SPEC-441` Nr. 6 und Aktivierung aus der Recalculation-Festlegung Nr. 4. Wiederholung und Abweichung je Teil von Mandant, Paket, Folge und Typ. Abgeschlossen oder offen. Version passt, fehlt oder weicht ab. | Schlüssel enthält alle vier Teile. CAS nutzt die erwartete Version, getrennt vom neuen Cursor, Abschlussstand, Urhebern und neuer Version. `openActivations` fragt allein offene Zeilen an. | `PERS-CT-12` (`activations`) prüft Eindeutigkeit, Typtrennung und CAS. Auswahl betroffener Typen und Fortsetzung der Aktivierung gehören zu slice-346. |
| `SPEC-441` Nr. 6 a/e), `SPEC-386` Nr. 8 e): Schlüssel gleich oder je Feld verschieden. NULL vor gesetztem Wert. Gebunden oder ungebunden. Anker entfernt oder vorhanden, hinter der Grenzseite. Leere oder gefüllte Liste beim Anheften. Abschluss unbekannt, wiederholt, letzte oder eine von mehreren Kennungen. | Vollständigen Schlüssel, leeren oder vorhandenen Anker und Limit beobachten. Leere Anheftung reicht eine Entfernung ungebundener Einträge weiter. Eine gefüllte Liste reicht die Job-Kennungen weiter. `completeJob` reicht Mandant und Auftrag an die atomare Operation, ohne Auftragsstatus zu setzen. | `PERS-CT-12` (`openCauseLifecycle`), `PERS-CT-24`, `PERS-CT-25` und die zwei Abschlüsse in `PostgresRecalculationIntegrationTest` halten Eindeutigkeit, Cursor, Restliste und Konkurrenz. Ereignisablauf des Nachholens ist Worker-Verhalten. |
| `SPEC-441` Nr. 6 d/e/i), `SPEC-386` Nr. 9 a). Vermerk fehlt oder ist vorhanden. Keine, gleiche oder abweichende Version. Anker fehlt oder wurde gelöscht. Kein Ausgangswert, skalarer oder nur portabler Wert. | Neue Zeile und Austausch separat, `false` bei ausbleibendem Treffer, Felder unverändert. Vorhandener nur portabler Ausgangswert ergibt an allen skalaren Lesepfaden `IllegalStateException`. Fehlender Ausgangswert bleibt fehlend. Eingaben einschließlich `rewritten`, Urheber, Zeitpunkt und Version bleiben in beiden Formen erhalten. | `PERS-CT-12`, `PERS-CT-25` und `PortableRecalculationBlocksIntegrationTest` prüfen CAS, Seiten, gespeichertes Format, Wertgleichheit zweier zulässiger Dezimalformen und Abweisung einer ungültigen Form. Kodek-Einzelfälle trägt slice-339. |
| `SPEC-441` Nr. 6 f) und Nr. 4 d) (1): Limit erreicht, Rest über mehrere Arten oder keine Zeile, Eintrag mit mehreren Kindern, zwei Mandanten | Nach jedem Teilergebnis wird das verbleibende Limit weitergegeben. Der Rückgabewert zählt gelöschte Datensätze. Die nächste Teiloperation entfällt bei ausgeschöpftem Budget. Das Orakel hängt nicht an einer Reihenfolge der Arten. | `PERS-CT-26`, `OutboxUndNeuberechnungsspeicherIntegrationTest` und `PortableRecalculationBlocksIntegrationTest` prüfen vollständige Zeilen und unveränderte Zeilen des anderen Mandanten. |
| `SPEC-441` Nr. 6 g/h), `SPEC-402` (Urheber): Auftrags-/Eingangs-/Vermerkwerte, unveränderte Urheber aus aktuellem Text und alter gespeicherter Darstellung | Dieselbe gültige Urhebermenge kommt aus erlaubten Darstellungen. Die Probe auf fehlende/gültige Werte bindet nur den Vertragsausgang des Kodeks. Bei Ständen nach h) trägt slice-339. | `PersistenzVertragsfaelleTest` bindet die Vertragsfälle auf das Grundschema. `AuftragsspeicherUpgradeIntegrationTest` prüft aktuelle und historische Auftragsdaten mit echtem Schema. `PostgresRecalculationIntegrationTest` prüft alte JSONB-Urheber und Text nach Umstellung. SQL-Typen und konkrete Migrationsschritte bleiben Integrationsgegenstand. |

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Gegenprobe, die den
zugesagten Fehlerausgang am richtigen Träger beobachtet. Bereits beobachtete Gegenproben behalten ihren
Prüfstand als Beleg. Für eine ausgewählte Code-Mutation gilt der getrennte Prüfstand nach `AGENTS.md` §6.

### Fallgenaue Unit-Nachweise

Die 23 Methoden bestanden auf JDK 21 und 25. `fe87fc518` enthält die ausgewerteten Testquellen. Die Messung
ergibt 61,9 % Zeilen (1925/3106) und 60,2 % Zweige (1189/1974). Der Vertragsbericht meldet 558 PASS.
`make spec-abdeckung` meldet 2221 Fälle mit Kennung und 0 Befunde.

| Unit-Klasse | Methode | Festlegung |
|---|---|---|
| `PostgresRecalculationStoreTest` | „Abweichender Mandant im Auftrag wird vor dem Schreibauftrag abgewiesen“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresRecalculationStoreTest` | „Belegte Auftragskennung meldet Konflikt je abweichendem Teil der Ursachenzuordnung“ | `SPEC-004` i) |
| `PostgresRecalculationStoreTest` | „Einfügen bindet gleichlautende Änderungs- und Aktivierungsursache an getrennte Spalten“ | `SPEC-004` i) |
| `PostgresRecalculationStoreTest` | „Fälligkeitsabfrage übergibt Zeitpunkt und Nanosekundenrest an beide Zweige“ | `SPEC-441` Nr. 6 |
| `PostgresRecalculationStoreTest` | „Lease-CAS übergibt die erwartete Version getrennt und meldet nur einen Treffer als Erfolg“ | `SPEC-441` Nr. 6 |
| `PostgresRecalculationStoreTest` | „Speicherseite reicht die Filter unabhängig und gemeinsam weiter“ | `SPEC-441` Nr. 6 c) |
| `PostgresRecalculationStoreTest` | „Suche bindet Auftragskennung und die vollständige Änderungsursache“ | `SPEC-441` Nr. 6 |
| `PostgresRecalculationStoreTest` | „Wiederholung akzeptiert denselben Ursachenschlüssel und eine bereits anderweitig zugeordnete Ursache“ | `SPEC-441` Nr. 6 |
| `PostgresRecalculationStoreTest` | „Zählungen trennen Status und Regelstand und unfertige Aufträge binden die Objektmenge“ | `SPEC-441` Nr. 6 b) |
| `PostgresRecalculationInputsTest` | „Abweichende Argumente erreichen keinen Speicherauftrag“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresRecalculationInputsTest` | „Aktivierungen binden Paket Folge und Typ und lesen offene Zeilen“ | `SPEC-441` Nr. 6 |
| `PostgresRecalculationInputsTest` | „Aktivierungs-CAS meldet nur die passende Version als erfolgreich“ | `SPEC-441` Nr. 6 |
| `PostgresRecalculationInputsTest` | „Anheften ohne Jobs räumt ungebundene Einträge auf und Abschluss adressiert allein den Auftrag“ | `SPEC-386` Nr. 8 e) · `SPEC-441` Nr. 6 a) |
| `PostgresRecalculationInputsTest` | „Einfügen behält den Schlüssel und behandelt eine leere Jobliste als wirkungslos“ | `SPEC-441` Nr. 6 e) |
| `PostgresRecalculationInputsTest` | „Seiten verwenden nur den fachlichen Anker und lesen vollständig gebundene Urheber“ | `SPEC-441` Nr. 6 e) |
| `PostgresRecalculationInputsTest` | „Tilgung gibt ein Restbudget weiter und endet genau bei verbrauchter Menge“ | `SPEC-441` Nr. 6 f) |
| `PostgresRecalculationBlocksTest` | „Fremde Zuordnung von Vermerk und Anker erreicht keinen Speicherauftrag“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresRecalculationBlocksTest` | „Historischer Versionswert wird getrennt von der neuen Vermerkversion gebunden“ | `SPEC-441` Nr. 6 d) |
| `PostgresRecalculationBlocksTest` | „Neuanlage bindet alle Felder samt fehlendem Ausgangswert und meldet eine Wiederholung“ | `SPEC-441` Nr. 6 d) |
| `PostgresRecalculationBlocksTest` | „Portabler Ausgangswert bleibt im portablen Port erhalten und wird skalar abgewiesen“ | `SPEC-441` Nr. 6 i) |
| `PostgresRecalculationBlocksTest` | „Seiten verwenden vom alten Vermerk nur den fachlichen exklusiven Anker“ | `SPEC-441` Nr. 6 e) |
| `PostgresRecalculationBlocksTest` | „Skalarer Leser behält einen vorhandenen Vermerk mit fehlendem Ausgangswert“ | `SPEC-441` Nr. 6 i) |
| `PostgresRecalculationBlocksTest` | „Älterer Urhebertext hält dieselben Werte und ungültiger Urhebertext meldet CAUSES_MISSING“ | `SPEC-402` |

### Gegenproben je Fehlerklasse

Die Unit-Ausgänge stammen aus `fe87fc518` und liefen mit den beiden gepinnten JDKs. Die PostgreSQL-Verträge
beobachten Datenbankwirkung und Konkurrenz an der Adaptergrenze.

| Fehlerklasse | Fall und beobachteter Ausgang | Prüfstand |
|---|---|---|
| Abweichender Mandant in einem Argument | Die Argumentfälle für Auftrag, Aktivierung, Urheber, Vermerk und Seitenanker erwarten `ScopeViolation` vor dem Speicherauftrag. | Unit JDK 21/25 PASS |
| Fremder Transaktionsgeltungsraum | Der Fall „die Neuberechnungsoperationen weisen einen fremden Transaktionsbereich ab“ in `OutboxUndNeuberechnungsspeicherIntegrationTest` beobachtet `ScopeViolation` für jede dort aufgerufene Operation. | PostgreSQL PASS · `694026180` |
| Unterschiedliche Ursachenzuordnung zur gleichen Auftragskennung | „Belegte Auftragskennung meldet Konflikt je abweichendem Teil der Ursachenzuordnung“ hält `CONFLICT` für Objekt, Regelpaket, Regelstand, Ursache und Ursachen-Version. | Unit JDK 21/25 PASS |
| Unbekannte oder veraltete Lease-Version | „Lease-CAS übergibt die erwartete Version getrennt und meldet nur einen Treffer als Erfolg“ hält `false` bei fehlender Kennung und Versionskonflikt. | Unit JDK 21/25 PASS · `PERS-CT-06` |
| Fälligkeits- und Reihenfolgegrenze | `PERS-CT-12` vergleicht fällige und spätere Termine, Gleichstand, Limit und gehaltene Zeilen. `NeuberechnungsWerte.pruefen` hält Nanosekunden und den verworfenen Zustand. | PostgreSQL PASS · `694026180` |
| Versuchszähler außerhalb des JDBC-Int-Bereichs | Der Fall „RecalculationStore erfüllt den Persistenzvertrag und hält exakte Werte“ in `PersistenzVertragsfaelleTest` liest den synthetischen Zähler und beobachtet `TransactionFailed.Kind.UNAVAILABLE` mit SQLSTATE `22003`. | PostgreSQL PASS · `694026180` |
| Unpassender Zustand oder Seitenanker | Die Listen- und Zählfälle beobachten getrennte Zustände, exklusive Anker und Objektmenge. `PERS-CT-24` belegt die Datenbankauswahl. | Unit JDK 21/25 PASS · `PERS-CT-24` |
| Nicht passende Aktivierungsversion | „Aktivierungs-CAS meldet nur die passende Version als erfolgreich“ unterscheidet Treffer, veraltete Version und fehlenden Typ. | Unit JDK 21/25 PASS · `PERS-CT-12` |
| Bereits vorhandener oder ungebundener Urheber | Die Eingangs-Unit-Fälle beobachten vollständigen Schlüssel, leere Anheftung und den einzelnen Abschlussauftrag. `PERS-CT-24` und `PERS-CT-25` beobachten Restliste und Cursor. | Unit JDK 21/25 PASS · PostgreSQL-Vertragsfälle |
| Löschbudget ausgeschöpft | „Tilgung gibt ein Restbudget weiter und endet genau bei verbrauchter Menge“ prüft 3, 1, 1 als Restbudgets und die Rückgabe 3. | Unit JDK 21/25 PASS · `PERS-CT-26` |
| Belegter Vermerk oder veraltete Version | Die Vermerkfälle halten `false` bei Wiederholung und veralteter Version; bei passender Version schreiben oder löschen sie. | Unit JDK 21/25 PASS · `PERS-CT-12` und `PERS-CT-25` |
| Portabler Ausgangswert am skalaren Port | „Portabler Ausgangswert bleibt im portablen Port erhalten und wird skalar abgewiesen“ prüft die Ausnahme in allen drei skalaren Lesepfaden. | Unit JDK 21/25 PASS · `PortableRecalculationBlocksIntegrationTest` |
| Ungültig gespeicherter Urhebertext | „Älterer Urhebertext hält dieselben Werte und ungültiger Urhebertext meldet CAUSES_MISSING“ hält `CAUSES_MISSING` bei ungültiger Form. | Unit JDK 21/25 PASS |


**JDBC-Ausnahme.** Die Eignung hängt für jede konkrete JDBC-Klasse am späteren übersetzten Stand, der
JaCoCo-Verzweigungszahl 0 und einem vorhandenen PostgreSQL-Fall, der den ausgelagerten Zugriff tatsächlich prüft.
Im umgestellten Adapter trägt nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 dessen
Integrationseinheit den Beleg für jede ausgelagerte Operation. Die Klasse bleibt bis zu diesem Beleg und der
festgestellten Zweigfreiheit Teil der Messung. Vor dem ersten Eintrag plant der §4-Abgleich die Auswertung mit
Quellpfad und Begründung, die Darstellung im Bericht und die drei Exit-2-Gegenproben aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 einplanen: Zweig, keine passende übersetzte
Klasse, falsches Modul. `SPEC-537` und `SPEC-539` tragen die Regel. Besteht die Bindung auf `main` bereits, wird
allein ein zulässiger Eintrag an ihr gemessen. Keine Änderung der Untergrenze durch Ausnahmen außerhalb der ADR.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/` und [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-338](../done/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md)
liegt in `done/` auf `main`,
der Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. Keiner aus
`wave-004-kern`, der dieselbe Komponente ändert (slice-289, slice-290, slice-304), liegt in `in-progress/`.
Der Lauf trägt den gültigen Hauptzweigstand und die Startmessung in §3 ein und hält dort vor dem Code fest,
welche Naht mit welchem konkreten Integrationsträger den JDBC-Rand belegt. §3 prüft am Hauptzweig, ob die Auswertung
für Klassenausnahmen bereits vorliegt. Eine neue Ausnahme setzt den übersetzten Nachweis und die Gate-Bindung nach
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Naht ändert Transaktionsgrenzen, DDL, den öffentlichen Port, oder die
  gemessene Menge und die tragenden Gegenproben passen nicht in eine Review-Sitzung. Der Planner hält am Ist-Abgleich
  fest, ob er Vermerke vom Auftrag mit seinen Eingängen trennt oder ein eigener Slice den Umbau trägt.
- `in-progress` → `open` (blockiert): Ein paralleler Slice aus `wave-004-kern` ändert die betroffene Komponente oder
  eine notwendige Vertragsentscheidung hat einen eigenen Träger. §7 nennt den beobachtbaren Grund und den Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der vermessene Gegenstand reicht über den geplanten Schnitt. §3 zeigt die ungedeckten Klassen und die noch
  nötigen Gegenproben. Bei Eintritt greift die Rückführung in §4.
- Eine Zuordnung des Bestands trägt keine Festlegung oder widerspricht ihr. §7 nennt den genauen Satz und den
  Träger der offenen Frage. Die Quote folgt den Fällen mit haltbarem Orakel.
- Der Fake bemerkt nur die Anfrage. Sperrwirkung, Datenform und Konkurrenz zählen allein mit dem benannten echten
  PostgreSQL-Fall aus §3. Mutation und Tag richten sich nach dem jeweils beobachteten Ausgang.
- Eine dünne JDBC-Klasse hat eine Verzweigung oder ihr echter Integrationsträger deckt den Rand nicht. Die Klasse
  bleibt im Nenner. §7 hält den Ausgang der Prüfung fest.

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

### Lieferung und Prüfbelege

Der technische Lieferdiff `3e48d79a5..68b81c25c` umfasst nach `git diff --stat` 25 Dateien. Die Unit-Fälle
belegen Aufträge und Lease-CAS, Aktivierungen und offene Urheber sowie Neuberechnungsvermerke an den
modulinternen Nähten. Die native Ergänzung hält die Fälligkeit im Nanosekundenbereich, den Ausschluss
verworfener Aufträge und die Bereichsabweisung des Versuchszählers mit PostgreSQL.

Die Unit- und Vertragsmessung auf `78e0cc7ed` bestand mit 23 neuen Unit-Fällen je JDK und 558
Vertragsfällen. Die Persistenz erreichte 1.925 von 3.106 Zeilen (61,9 %) im vollständigen Klassennenner.
Die Untergrenze steht in `SPEC-539` und in `tools/repo/coverage/untergrenzen.txt` auf 60 %. Der Archivwert
beträgt 80,8 % bei einer Untergrenze von 80 %. Die Abdeckungstabellen in §3 ordnen jeder testbaren Zusage
den bestandenen Fall zu und nennen je Fehlerklasse die gezielte Gegenprobe.

`make integration-test` endete auf `694026180` nach 113 s mit Exit 0. Das Aggregat bestätigte fünf
Einheiten. PostgreSQL führte die gezielte Persistenzstichprobe frisch aus. Sie meldete 142 Fälle in 30
Suiten, ohne Fehler oder Auslassung. Ihr Eingangshash beginnt mit `74880629c6`. Die Matrix auf `68b81c25c`
meldet 2.222 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0 Formbefunde. Alle drei nativen
Integrationseinheiten erscheinen mit `Einheit PASS`. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergab
null E2E-Auslöser.

Das Vollgate auf `68b81c25c` endete nach 428 s mit Exit 0. Die Stempelprüfung war grün.
Alle 22 Modulprüfungen waren grün. Der Doku-Lauf prüfte 2.742 Dateien ohne Befund. Der Gate-Inhaltshash ist
`187a68928a2249cea521248c5941be863186abbe6ae951363618dc4e27f2ce49`.

Das [Code-Review](../../../reviews/2026-12-16-slice-349-abschluss-review.md) und die unabhängige
[Verifikation](../../../reviews/2026-12-16-slice-349-abschluss-verifikation.md) bestätigen die Fallzuordnungen.
Die Closure setzt die Auflage zur Reichweite von `PERS-CT-18` in der Satztabelle um und ergänzt zwei Berichte und
drei Registerbelege. Der Validator ist für den intern getesteten Speichervertrag ohne neue Anwenderwirkung
nicht anwendbar. Die benannten Folge-Slices tragen die Adapter- und Kompositionsgrenzen aus §1.

### Risikoausgänge

- **Entfallen.** Die Abschlussmessung bestätigt die geplante Untergrenze. Das Modulziel trägt die
  weitere Persistenzfolge ab
  [Slice 339](../in-progress/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md).
- **Entfallen.** Das Review bestätigte die fachlichen Orakel und den erhaltenen Speichervertrag. Die
  Range-Probe verankert die bestehende Fehlerklassifikation für Daten außerhalb des JDBC-Int-Bereichs.
- **Entfallen.** Die regulären PostgreSQL-Fälle belegen die zugesagte Sperr-, Speicher- und
  Konkurrenzwirkung. Unit-Fälle belegen einzelne Adapterentscheidungen und die erteilten Aufträge.
- **Entfallen.** Jede Persistenzklasse bleibt im gemessenen Nenner. Die gültige Archiv-Ausnahme ist Bestandteil
  des veröffentlichten Ausgangsstands.

### Lerneintrag und Beobachtungs-Register

Bei einer geteilten JDBC-Lesenaht gehört die Spaltenbreite zum fachlichen Ergebnis. Die Zeilenleseprobe beobachtet
den Auftrag am Fake. Der native Fall hält den tatsächlichen Bereichsfehler am JDBC-Reader und dessen Übersetzung
in den öffentlichen Transaktionsausgang. Der Kommentar eines Unit-Falls nennt die beobachtete Operation.

- [Kommentar und Fallkörper](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-349.md)
- [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-349.md)
- [Wächterzusage am Rand](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-349.md)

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

**Vorgelagert — offene Beobachtungen sichten:** Die Schnittgrenze aus
`BEO-ALL/verhalten-erst-im-ganzen-weg` führt in §3 zur Zuordnung echter PostgreSQL-Effekte. Das getrennte
Mutationsorakel folgt `BEO-ALL/fitness-mutation-wirkungslos` und `BEO-ALL/tragende-stelle-ohne-fall`.
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` und `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` binden
die Fallmatrix an die jeweilige Zusage.

Alle berührten Sub-Areas GF.
