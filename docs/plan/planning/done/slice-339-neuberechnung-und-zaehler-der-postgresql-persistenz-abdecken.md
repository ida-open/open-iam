# Slice slice-339: Neuberechnung und Zähler der PostgreSQL-Persistenz abdecken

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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6.

**Berührte Spec-Stellen:** `SPEC-001` (portable Wertformen) · `SPEC-004` j) (Berechnungsstand) ·
`SPEC-254` Nr. 5 (Unicode-Skalarwerte) · `SPEC-300` Nr. 5 und 6 · `SPEC-441` Nr. 2 c), d), g), Nr. 3 a) bis c),
Nr. 4 d), Nr. 6 h) und i), Nr. 9 (Vertragsfälle) · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Codex · Zweig: `slice-339`.

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel.** Unit-Fälle belegen die Adapterlogik für Berechnungsstände, den Codec der Ausgangswerte in
Neuberechnungsvermerken und die Rechte- und Paketzähler. Die vorhandene PostgreSQL-Integration belegt die Wirkung
auf echte Zeilen und den technischen Schemaübergang des Berechnungsstands. Die Werkzeuge zur Messung beziehen die
Untergrenze allein auf `make test`.

**Ist und Ziel der Messung.** Die Vorabmessung der Persistenz steht in
[slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md#1-ziel-und-abgrenzung).
Nach der Closure von
[slice-349](../done/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md)
steht in §3 die neue Startmessung mit Commit, Modulstand, Untergrenze und ungedeckten Zeilen je Klasse. Dieser Slice
hält den aus der Sperrklinke folgenden Wert von 60 %. Die Reihe bis
[slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
trägt das Ziel von 80 %.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Auswahl, Lease-CAS und fachliche Zustände der Aufträge sowie Persistenz von Aktivierung, offenen Urhebern und
  Vermerkzeilen liegen in
  [slice-349](../done/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md).
  Dort liegen auch CAS, Seiten und die Wahl des skalaren oder portablen Vermerkports. Hier liegen die direkte
  Abbildung des Ausgangswerts in `RecalculationBaselineJson` und der Markerspeicher.
- Gepinnter Paketstand, Vorrang bei der Auswertung, Wirksamkeit des Rückschreibens, Lease-Abschluss und Policy
  gehören dem Kern. [slice-286](../done/slice-286-vorrang-von-berechnungsstaenden-sichern.md) trägt den atomaren
  Zusammenschluss. Der Adapterfall hält die Portzusage über Marker, deren Schlüssel und den Konfliktausgang.
- Datensatzsperren und die Zähler von IAM-Fachmodulen im `RecordStore` folgen `SPEC-441` Nr. 3 b) und
  [slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md).
  Der `CounterStore` trägt `RIGHTS` und `PACKAGE(packageId)`. Objektspeicher und ihre Löschpfade liegen in
  [slice-338](../done/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md) und
  [slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md).
  Hier liegt der Markernachweis zur gemeinsamen Entfernung mit dem Objekt. Die Mandantentilgung läuft über den
  registrierten Objektspeicher. Der Legacy-Speicher bindet die Markerentfernung an seine reguläre Objektlöschung.
- Die SQL-Wirkung, physischer Sperrerwerb, Transaktionsfreigabe, Datenbank-Constraints und die DDL hält der jeweilige
  PostgreSQL-Träger in §3. `PostgresRecalculationStandUpgrade` bleibt ein betrieblicher Übergang mit bestehender
  Integrationsprüfung. Der Test-Slice ergänzt keine Migration, Startbedingung, DDL oder neue Laufzeitentscheidung.
- Hauptcode trägt nur die in §3 benannten Testnähte nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Fälle laufen gegen Fakes schmaler
  Modulinterfaces. Ihre Erwartungen folgen den Zusagen und den isolierten Beobachtungen in §3. Unbelegte Zeilen
  behalten ihre Grenze mit Träger. `make durchstich-abdeckung` dient der Diagnose.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Berechnungsstände. Unit-Fälle belegen den vollständigen Schlüssel, leere und belegte Ergebnisse,
      die Fortschreibung einer Attributmenge und den Abbruch bei unvollständigem Schreibergebnis. PostgreSQL belegt
      Wiederholung gleicher Folgen, Ablehnung älterer Folgen ohne Teilcommit und den Löschbezug zum Objekt. §3
      benennt die vorhandenen Träger und die Grenze des Schemaübergangs.
- [x] Ausgangswerte. Unit-Fälle belegen die Abbildung abwesender, skalarer und portabler Formen am Codec, die
      fachliche Gleichheit zulässiger Dezimalformen und die Abweisung ungültiger bzw. unbestimmter Werte.
      Die Satztabelle trennt gespeicherte Form, fachlichen Wert und die Ausgänge der Vermerkports.
- [x] Zähler. Unit-Fälle belegen je Schlüsselart die Sperranforderung und ihre Reihenfolge, Anfangsstand,
      Vergleich von `expected` vor dem Schreiben, Erhöhung mit Rückgabe des neuen Stands sowie die begrenzte
      Mandantenbereinigung. Die Zustands- und Satztabellen in §3 ordnen jeder Zusage einen Fall, einen vorhandenen
      Integrationsträger oder eine begründete Grenze zu.
- [x] Untergrenze. `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` führen denselben Regelwert der
      Sperrklinke für `blf-persistence-postgresql` nach
      [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
      Der Operator hat den Abschluss mit 60 % bei gemessenen 63,3 % genehmigt. `make coverage-check` bestätigt
      den Wert. Eine Änderung der Untergrenze schreibt auch die Spezifikationshistorie fort.
- [x] Normative Erwartungen folgen dem Lastenheft oder der Spezifikation. Der Fall nennt die belegte
      `LH-*`- oder `SPEC-*`-Stelle im KDoc. Die technischen Bestandsproben zur ungültigen Codec-Form und zum
      Löschlimit null haben ihre Prüfgrenze in §3.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] Reiner Test-Slice. §7 belegt den Diff zum Ausgangscommit. Der Umfang folgt der Datei-Tabelle in §3.
      Dort steht auch die bedingte Folgepflicht bei der ersten tatsächlich ausgenommenen JDBC-Klasse.
- [x] Jeder neue oder geänderte Fall mit normativem Orakel führt die tatsächlich belegte Stelle als `@spec`
      am Fall oder an seiner Klasse ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
      Nr. 1 und 5; [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)). Die technischen Proben
      in §3 führen ihre Grenze. `make spec-abdeckung` endet mit Exit 0 ohne Formbefund. Die nach dem letzten
      Merge von `main` erzeugte Matrix ist committet.
- [x] `make gates` und `make stempel-check` sind auf dem Prüfstand grün, alle Integrations- und Generatorstempel
      gültig. Nennt die Stempelprüfung eine Einheit ohne gültigen Stempel, fährt der Implementer `make contract-test`
      und `make integration-test` und committet die erzeugten Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand, der nach `main` geht. §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).

- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` | neu | `PostgresRecalculationStandsTest`, `RecalculationBaselineJsonTest` und `PostgresCounterStoreTest` mit Fakes der benötigten Modulnähte |
| `RegistryObjectPortIntegrationTest.kt` im Integrationsquellsatz des Persistenzadapters | update | Begrenzte Tilgung liest Berechnungsstände für entferntes Objekt, übrigen Bestand und zweiten Mandanten |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/integration-test.md` | update | Unit-Fälle und tatsächliche Wirkung der registrierten Tilgung an ihre Targets binden |
| `PostgresRecalculationStands.kt` im Hauptquellsatz des Persistenzadapters | update | Testnaht zwischen Schlüssel- und Ergebnisauswertung und physischem Lesen bzw. Fortschreiben |
| `PostgresCounterStore.kt` im Hauptquellsatz des Persistenzadapters | update | Testnaht zwischen Zähleroperation und physischer Sperre, Lese-, Schreib- und Löschoperation |
| `RecalculationBaselineJson.kt` und `PostgresRecalculationStandUpgrade.kt` | Bestand | Den Codec prüfen direkte Fälle. Den Upgrade-Einstieg hält `BerechnungsstandUpgradeIntegrationTest`. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` (`SPEC-539`) | prüfen | Die Sperrklinke ergibt auf dem Abschlussstand in beiden Trägern 60 %. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Messdateien aus den beobachteten Läufen |
| `tools/repo/coverage/`, `spec/specification.md` (`SPEC-537`, `SPEC-539`), Sensorbeschreibung und Sensor-Zeile | bedingt | Nur der erste tatsächliche JDBC-Klassenausschluss löst die Folgepflicht nach Nr. 8 aus. |

**Startmessung auf `89be67754`.** Das Liefergate des veröffentlichten Vorgängers enthält `make test` und
`make coverage-check`. Es misst für `blf-persistence-postgresql` 61,9 % Zeilen (1925/3106) und
60,2 % Zweige (1189/1974) bei 60 % Untergrenze. Die Klassenauswertung nutzt dieselben bestandenen
Messdateien und erfasst Binnenklassen und Dateifassaden. Alle Persistenzklassen bleiben im Nenner.

| Klassenfamilie | Zeilen gedeckt / gesamt | Zeilen ungedeckt | Zweige gedeckt / gesamt | Vorhandenes Orakel |
|---|---:|---:|---:|---|
| `PostgresRecalculationStands` | 1 / 33 | 32 | 0 / 6 | `PERS-CT-18/25` und `RecalculationPriorityPostgresTest` tragen echte Markerfolge, Geltungsraum und Objektschlüssel. |
| `RecalculationBaselineJson` | 25 / 49 | 24 | 22 / 71 | `PERS-CT-25`, `PortableRecalculationBlocksIntegrationTest` und `PostgresRecalculationIntegrationTest` tragen den Speicher-Rundlauf. |
| `PostgresRecalculationStandUpgrade` | 0 / 44 | 44 | 0 / 18 | `BerechnungsstandUpgradeIntegrationTest` trägt die technischen Vorbedingungen und den erfolgreichen Schemaübergang. |
| `PostgresCounterStore` | 0 / 103 | 103 | 0 / 58 | `PERS-CT-01/02/15/18` und `PostgresCounterStoreIntegrationTest` tragen Sperrfolge, Rollback und Geltungsraum in PostgreSQL. |

Die PostgreSQL-Persistenzeinheit meldete im Vorgänger 142 bestandene Fälle. Die reguläre Objektlöschung trägt
`ObjektUndRelationsspeicherIntegrationTest` für den Altpfad und `RecalculationPriorityPostgresTest` für den
registrierten Speicher. Der neue Fall in `RegistryObjectPortIntegrationTest.kt` liest nach begrenzter
registrierter Mandantentilgung die Marker des entfernten und des übrigen Objekts sowie des zweiten Mandanten.
Zu den Teständerungen gehören die Sensorbindungen in `harness/README.md`, `harness/sensors/test.md` und
`harness/sensors/integration-test.md`.

**Schmale Modulnähte.** Die Adapterlogik öffnet den modul-lokalen Zugriff mit `Transaction` und Mandant. Allein
die JDBC-Umsetzung bindet die Verbindung über `tx.jdbc(tenantId)`. Diese Bindung prüft den Scope vor
jeder Datenhaltungsoperation, auch bei einer leeren Attributmenge. Der Fake liefert den gebundenen Zugriff und
zeichnet Schlüssel, Reihenfolge und Werte der Moduloperationen auf. Die Scope-Prüfung der wirklichen Transaktion
bleibt ein Integrationsorakel.

- Marker. Die Naht liefert rohe Attribut-/Folgezeilen zum vollständigen Schlüssel sowie die Anzahl der vom
  Fortschreibungsbefehl betroffenen Zeilen. Gruppierung, die ausgeschlossene leere Änderung und die Abbildung einer
  unvollständigen Fortschreibung auf `CONFLICT` liegen an der Adapterlogik. SQL trägt Auswahl und atomare Schreibgrenze.
  Die vorhandenen Aufrufer von `removeRecalculationStands` bleiben im Löschpfad des jeweiligen Objektspeichers.
- Zähler. Die Naht nimmt den getypten Zählerschlüssel mit Mandant und den angeforderten Sperrmodus, liefert
  `Long?` aus der Leseoperation, nimmt den neuen Stand für den Schreibauftrag und liefert die Zahl gelöschter
  Zeilen. Fehlende Zeile, Vergleich und Erhöhung, Rückgabestand und Restlimit bleiben oberhalb von JDBC.
  Die bestehende Sperre vor der Lesetransaktion in `withSharedRights` bleibt an `PostgresUnitOfWork` gebunden.
  Vorab gehaltene Rechte-Sperren werden nur für den bereits geteilten `RIGHTS`-Zugriff wiederverwendet.
- Codec. Der direkte Unit-Aufruf genügt. Die gespeicherten skalaren Altformen dienen als unabhängige Lesefälle.
  Physische Vermerkspalten und der Port-Rundlauf hält die Integration aus der Tabelle.
- Upgrade. `PostgresRecalculationStandUpgrade` ist ein eigener, vom Betreiber aufgerufener Transaktionspfad.
  Dessen abgegrenztes technisches Orakel hält die Integration. Die Tabellenwahl, Abfragegestalt, Sperrart und
  Fehlertexte des Einstiegs werden im Unit-Quellsatz nicht zu einem Portvertrag.

**Erster Schnitt.** `PostgresRecalculationStandsTest.kt` im Unit-Paket des Adapters beobachtet
Mandant, Objekt und Paket bei der Bindung sowie die Zuordnung der Attributfolgen beim Lesen. Beim Schreiben
hält er Attributmenge und Folge, die leere Menge nach der Bindung und `CONFLICT` bei weniger betroffenen Zeilen.
Die gewöhnliche Scope-Abweisung durch die gebundene Naht lässt den Auftragsmitschnitt leer. Den echten
Transaktionsgeltungsraum trägt `PERS-CT-18`, die SQL-Wirkung und die Wiederholung der Folge tragen `PERS-CT-25`.
Im registrierten PostgreSQL-Fall behalten zwei Objekte im zweiten Mandanten die Kennungen und Marker. Aus
dem gelesenen Bestand ergibt sich das entfernte Objekt. Das Orakel setzt keine Auswahlreihenfolge voraus.

Die fünf Markerfälle bestanden auf JDK 21 und JDK 25 am 2026-12-16 um 06:35 MEZ auf `f65fcc1ff`.
`make coverage-check` misst dort 62,2 % Zeilen (1939/3117) und 1193/1974 Zweige. Vertragsbericht, Matrix und
Dokumentationsprüfung endeten mit Exit 0. Der reguläre Tilgungsfall ist dem Integrationslauf zugeordnet.

Die sechs Codec-Fälle bestanden auf JDK 21 und JDK 25 am 2026-12-16 um 06:37 MEZ auf `4ee7128dc`.
`make coverage-check` misst dort 62,9 % Zeilen (1961/3117) und 62,5 % Zweige (1234/1974).
Matrix und Dokumentationsprüfung endeten mit Exit 0. Die anschließende Nachschau begrenzt den positiven
Zeitwert auf Mikrosekunden und führt interne JSON-Fehlerformen als technische Bestandsprobe.

Die acht Zählerfälle und die nachgezogenen Codec-Fälle bestanden auf beiden JDKs am 2026-12-16 um 06:40 MEZ
auf `5aab782c3`. Der Vertragsbericht nennt 558 PASS. Die Persistenz erreicht 63,3 % Zeilen (1985/3133) und
63,6 % Zweige (1258/1976). Die Sperrklinke ergibt 60 %. Bei diesem Nenner fehlen 52 gedeckte Zeilen
für einen Istwert oberhalb von 65 %. Der Operator hat die Untergrenze von 60 % für den Abschluss am 2026-12-16
bestätigt. Die folgende Persistenzreihe prüft die nächste Anhebung.

### Zustandsraum und Satztabelle

| Stelle | Eingänge und getrenntes Orakel der Adapterlogik | Integration und Grenze |
|---|---|---|
| `SPEC-300` Nr. 5 und 6, `SPEC-441` Nr. 2 g) | Der Fake beobachtet die übergebene Transaktion, den Aufrufmandanten und die Schlüssel ihrer Aufträge. Eine abgewiesene Bindung lässt Lese- und Schreibmitschnitt leer. Eine zulässige Bindung kann einen leeren Stand liefern. | `PERS-CT-18` der Zähler und von `RecalculationStore` läuft auf dem Grundschema. Der reale Aufruf für B in `TENANT(A)` meldet `ScopeViolation` ohne Mandantenkennung, auch bei leerem Markerauftrag. Die dort aufgerufenen Operationen für B gelingen in `INSTALLATION`, für A in `TENANT(A)`. `PERS-CT-25` trägt die nichtleeren Fortschreibungen und die Trennung der gespeicherten Markerschlüssel. |
| `SPEC-441` Nr. 6 h), erster Satz | Zur Kombination A/Objekt/Paket fehlen Zeilen oder liegen verschiedene Attributfolgen vor. Je ein Nachbar variiert allein Mandant, Objekt, Paket oder Attribut. Der Fake prüft alle Schlüssel und die gelieferte Zuordnung. | `PERS-CT-25` in `PersistenzVertragsfaelleTest` führt `RecalculationStandCases` mit PostgreSQL aus und liest getrennte Stände für diese Dimensionen. |
| `SPEC-441` Nr. 6 h), Fortschreibung und Konflikt, `SPEC-004` j) (Standanteil) | Attributmenge leer/eins/mehrere; neu, höher, gleich und älter, auch älter neben neuem Attribut. Geprüft werden unveränderte Folge und Attributmenge im Auftrag, vollständiges Ergebnis und `CONFLICT` bei zu kleinem Zeilenergebnis. Der Fake erhält bei leerer Menge keinen Schreibauftrag. | `PERS-CT-25` hält echte Wiederholung und den Konflikt ohne sichtbare Teilwirkung. Fehlender Anfangsmarker und Worker-Vorrang bei zwei konkurrierend vorbereiteten Aufträgen stehen im vorhandenen `RecalculationPriorityPostgresTest`. Die Kernentscheidung bleibt außerhalb des Adapterschnitts. |
| `SPEC-441` Nr. 6 h), Löschsatz, und Nr. 4 d) | Objektlöschung mit passender bzw. abweichender Version und registrierte Mandantentilgung mit begrenzter Batch-Größe sind getrennte Fälle. Der Marker gehört zum Objekt und bleibt außerhalb der Zählung der Auftragszeilen nach Nr. 6 f). | `RecalculationPriorityPostgresTest` liest den Marker nach erfolgloser und erfolgreicher regulärer Löschung im registrierten Speicher. `PERS-CT-22` prüft die Objektanzahl bei der registrierten Tilgung. Die offene Adapterprobe liest nach Tilgung die Marker des entfernten Objekts leer, die des übrigen Bestands und des anderen Mandanten unverändert. |
| `SPEC-441` Nr. 6 i), bestimmter bzw. abwesender Ausgangswert, `SPEC-001` | Abwesend, Text, Bool, Integer, Pseudonymform, Dezimal, Datum, Zeitpunkt und jede der drei Listen. Leere Listen haben weiterhin Wert und Typ. Bool, Integer, Text und Pseudonymform mit trennscharfen Daten; leere und mehrgliedrige Listen mit Wiederholung und Reihenfolge. Eine gespeicherte Pseudonymform bleibt von gleichlautendem Text unterschieden. | `PERS-CT-25` und `PortableRecalculationBlocksIntegrationTest` prüfen portablen Rundlauf im Speicher; `PostgresRecalculationIntegrationTest` trennt Form und Klartext. |
| `SPEC-001`, `SPEC-441` Nr. 6 i), Wertsemantik; `SPEC-254` Nr. 5 (Unicode-Gültigkeit) | Zwei zulässige Skalierungen desselben Dezimalwerts und derselben Dezimalliste liefern fachlich gleiche Werte. Reihenfolge und Länge der Liste bleiben beobachtbar. Gültiger Unicode mit Zusatzebenen und U+0000 bleibt erhalten. Unbestimmt beim Schreiben und ungültiger gespeicherter Wert beim Lesen bleiben Fehler. Gegenfälle variieren Formatkennung, fehlenden bzw. zusätzlichen Schlüssel, Werttyp und jedes Listen-Elementformat einzeln. Der genaue Fehlertext und die interne Tag-Schreibweise sind keine Zusagen. | Die vorhandenen Tests `zwei Dezimaldarstellungen gelten gleich und ungültige Form bleibt ein Fehler` und `skalarer Objekttext erfordert gültige Unicode-Codepunkte` halten konkrete Zeilen und Ablehnungen. Die kanonische Text- und Dezimallistenform der Objektspalte und Objekt-Historie nach `SPEC-254` Nr. 5 und 6 liegt bei den Objektspeichern. |
| `SPEC-441` Nr. 6 i), übrige Sätze, und Nr. 6 d) bis f) | Gemeinsame Vermerkidentität, Geltungsbereich der Schlüssel, CAS, Seitengrenze, Löschung und Ablehnung durch skalare Leser liegen bei [slice-349](../done/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md). Die jeweiligen Engine-Aufrufer und `POLICY_UNAVAILABLE` gehören dem Kern. | `PERS-CT-25`, `PERS-CT-26` und `PortableRecalculationBlocksIntegrationTest` halten den angegebenen Speicher-Teil. |
| `SPEC-441` Nr. 3 a) und (1), Nr. 2 c) und d) | Je `RIGHTS` und `PACKAGE`: fehlender/vorhandener Stand, je `READ`, `SHARED`, `EXCLUSIVE`, `ADVANCE`; `expected` fehlt, ist passend, kleiner oder größer. `READ` liest ohne Sperrauftrag, die beiden Sperrmodi sperren vor dem Lesen, `ADVANCE` sperrt exklusiv und schreibt genau einmal `Stand + 1`. Ein Konflikt schreibt nichts. Der Fehler bei `Long.MAX_VALUE` hat keine eigene öffentliche Form; der Stand darf durch den Überlauf nicht durch einen kleineren Wert ersetzt werden. | `PERS-CT-01`, `PERS-CT-02`, `PERS-CT-15` setzen beide Zählerschlüssel bzw. beide Transaktionen auf PostgreSQL ein. `PostgresCounterStoreIntegrationTest` prüft Vorrang, Wiedereintritt, Unabhängigkeit und Rollback. Die Fälle tragen kein Überlauf-Orakel im Datenbanksatz. |
| `SPEC-441` Nr. 3 b) und c), Nr. 4 d) | Schlüssel variieren in Zählerart, Mandant und Paket. Die Auswahl der Sperren für fachliche Vorgänge liegt beim Aufrufer. Bereinigung mit positivem Limit trifft null oder eine Rechtezeile und Paketzeilen unterhalb, am oder oberhalb des Restlimits. Geprüft werden Restlimit, Gesamtsumme und die unveränderten Zeilen des anderen Mandanten. Die Reihenfolge zwischen Paketzeilen ist kein Port-Orakel. | `ISO-01`, `ISO-03` sowie `Zählerschlüssel bleiben mandantengebunden und Löschen hält die Batch-Grenze` halten Lesen, Änderungsgrenzen und Mandantenisolation. `TenantRegistry` nach Nr. 3 d) bis f) gehört [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md). |

**Schemaübergang im Bestand.** [slice-286](../done/slice-286-vorrang-von-berechnungsstaenden-sichern.md) §3
beschreibt die technische Prüfung vor der Tabellenanlage. `BerechnungsstandUpgradeIntegrationTest` prüft unter
PostgreSQL getrennt den Konflikt bei älterem offenem Auftrag und bei einem noch relevanten Aktivierungscursor,
fehlende historische Quittung, leere vorinstallierte Zieltabelle und bereits vorhandenen Zielnamen. Der Positivfall
installiert das abgeleitete DDL nach dem Cursor-Fortschritt und liest die Aufträge unverändert sowie die Marker leer.
`RecalculationStandUpgradePostgresTest` trägt den weiteren Weg über den Worker.
[slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) §7 führt
die Upgrade-Wächter als technische Bestandsfälle ohne eigene Stelle. Die fachliche Klausel `SPEC-004` j) trägt den
Worker-Vorrang; sie gibt dem Einstieg keine eigene Prüfung für Quittung, Zielname oder Cursoranzeige vor.

**Technische Bestandsproben.** Der direkte Codec-Fall zu ungültiger JSON-Kennung, Feldform und
Listenelementen hält die Abweisung des gespeicherten Werts. `SPEC-441` Nr. 6 i) trägt die Abweisung eines
gültigen portablen Werts am skalaren Port. Der Zählerfall mit Löschlimit null prüft die Adaptergrenze vor
dem ersten Löschauftrag; Nr. 4 d) begrenzt die zulässige Löschmenge.

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Gegenprobe, die den
zugesagten Fehlerausgang am richtigen Träger beobachtet. Bereits beobachtete Gegenproben behalten ihren
Prüfstand als Beleg. Für eine ausgewählte Code-Mutation gilt der getrennte Prüfstand nach `AGENTS.md` §6.

### Beobachtete Gegenproben und Prüfstände

Die Unit-Zeilen beziehen sich auf `5aab782c3`. Alle 19 Fälle liefen auf JDK 21 und JDK 25 mit PASS.
`make integration-test` endete auf `d56dd991b` am 2026-12-16 um 06:43 MEZ mit Exit 0.
Die PostgreSQL-Stichprobe führte 143 Fälle in 30 Suiten aus. Vier weitere gültige Stempel wurden übernommen.
Der Lauf schrieb `integration-blf-persistence-postgresql-jdk21` mit dem Hash
`66d91648e17b3fed091d1d5a9017f945c37300f1a061289e792dfbafe2a9d05c`.

| Gegenstand | Fall und beobachteter Ausgang | Prüfstand |
|---|---|---|
| Falscher Markerschlüssel | „Lesen unterscheidet Mandant Objekt Paket und Attribut“ erhält Schlüssel und je Attribut gelieferte Werte. Der fehlende Objektschlüssel liefert die leere Zuordnung. `PERS-CT-25` hält dieselbe Trennung an gespeicherten Zeilen. | Unit und PostgreSQL |
| Fehlendes Attribut oder andere Folge beim Schreiben | „Fortschreibung übergibt die vollständige Menge und unveränderte Folge“ beobachtet den einzelnen Auftrag samt Schlüssel, Menge und Folge. | Unit |
| Leere Attributmenge | „Leere Fortschreibung bindet die Transaktion und lässt den Schreibauftrag aus“ beobachtet den Bindungsauftrag und einen leeren Schreibmitschnitt. | Unit |
| Abgewiesene Mandantenbindung | „Abgewiesene Bindung hinterlässt keinen Lese- oder Schreibauftrag“ und „Abgewiesene Bindung hinterlässt keinen Zählerauftrag“ beobachten den Bindungsauftrag und den leeren Mitschnitt. `PERS-CT-18` beobachtet am realen Transaktionsraum `ScopeViolation` ohne fremde Kennung. | Unit und PostgreSQL |
| Unvollständige Fortschreibung | „Unvollständige Fortschreibung meldet Konflikt“ liefert `CONFLICT` bei nur einer betroffenen Zeile für zwei Attribute. `PERS-CT-25` beobachtet bei älterer Folge den Fehler und den erhaltenen Bestand. | Unit und PostgreSQL |
| Falscher Löschumfang | „Begrenzte registrierte Tilgung entfernt Marker allein am gelöschten Objekt“ prüft Rückgabe 1, den leeren Marker am entfernten Objekt, den unveränderten Marker am übrigen Objekt und beide unveränderten gleichnamigen Objekte und Marker im zweiten Mandanten. | PostgreSQL |
| Abwesenheit und skalare Wertform | „Abwesende und skalare Ausgangswerte erhalten ihre Form“ unterscheidet Abwesenheit, Bool, Integer, Text und Pseudonymform mit gleichem Wortlaut. | Unit |
| Portabler Typ oder leere Liste | „Portable Ausgangswerte erhalten Typ Reihenfolge und leere Listen“ liest gespeicherte Formen, liest und schreibt den Zeitpunkt auf Mikrosekunden und erhält Typ, Listenlänge, Reihenfolge und Wiederholung. | Unit |
| Dezimalskalierung und Reihenfolge | „Zulässige Dezimaldarstellungen gelten gleich und Listenpositionen bleiben erhalten“ beobachtet gleiche skalare und Listenwerte bei anderer Skalierung und verschiedene Werte bei geänderter Reihenfolge oder Länge. | Unit |
| Unicode-Zeichen | „Text und Textliste bewahren Nullzeichen und Zeichen der Zusatzebene“ erhält den vollständigen Wert aus gültiger gespeicherter Darstellung und beim Codec-Rundlauf. | Unit |
| Unbestimmt oder ungültiger UTF-16-Text | „Unbestimmte Werte und ungültiges Unicode im Text werden abgewiesen“ beobachtet die Abweisung beim Schreiben und das Lesefehlergebnis für ungültigen Text. | Unit |
| Ungültige gespeicherte JSON-Form | „Ungültige Kennung Feldform und Listenelemente werden getrennt abgewiesen“ meldet die jeweilige Form als technischen Codec-Fehler ohne eigenen Spec-Tag. | Unit |
| Zählerschlüssel und Sperrfolge | „Lese- und Sperrmodi erhalten Schlüssel und Reihenfolge“ beobachtet lesenden, geteilten und ausschließlichen Zugriff je Schlüssel. Die Integrationsfälle „Paketsperren gelten je Paketkennung“ und „wartender Exklusivzugriff hat Vorrang und der Halter kann erneut eintreten“ halten die effektive Sperrwirkung. | Unit und PostgreSQL |
| Vorgehaltener geteilter Rechtezugriff | „Vorgehaltener Rechtezugriff erspart allein den geteilten Rechte-Sperrauftrag“ beobachtet den Leseauftrag bei vorhandener Rechtebindung und den Sperrauftrag bei Paketbindung oder ausschließlichem Rechtezugriff. | Unit |
| Anfangsstand und Erhöhung | „Erhöhung vergleicht den alten Stand und gibt den geschriebenen Nachfolger zurück“ liefert 0 bei fehlender Zeile, 1 beim ersten und 5 beim Fortschreiben von 4. Der Integrationsfall „Erhöhungen vergleichen den Vorzustand und bleiben bei Rollback aus“ trägt die Wirkung am Speicher. | Unit und PostgreSQL |
| Abweichender Vorzustand | „Abweichender Erwartungswert meldet Konflikt für beide Zählerschlüssel“ beobachtet `CONFLICT` und einen leeren Schreibmitschnitt bei kleinerem oder größerem Erwartungswert. | Unit |
| Numerische Obergrenze | „Obergrenze bricht die Erhöhung vor dem Schreibauftrag ab“ beobachtet den Fehler vor dem Schreibauftrag bei `Long.MAX_VALUE`. | Unit |
| Falsches Löschbudget | „Tilgung verwendet das verbleibende Limit und summiert beide Zählerarten“ beobachtet Aufträge und Restlimit. „Zählerschlüssel bleiben mandantengebunden und Löschen hält die Batch-Grenze“ trägt gespeicherte Zählergrenzen. | Unit und PostgreSQL |
| Löschlimit null | „Null als Löschlimit hinterlässt keinen Löschauftrag“ beobachtet an der technischen Adaptergrenze die Abweisung und einen leeren Mitschnitt. | Unit |

Die abschließende Klassenauswertung mit den Unit-Messdateien zählt für die Markerfamilie 15/44 Zeilen,
für den Codec 47/49, für den Upgrade-Einstieg 0/44 und für die Zählerfamilie 24/119. Die fachliche
Markerklasse hat 14/14 Zeilen, die fachliche Zählerklasse 23/26. Die verbliebenen JDBC-Klassen für
Marker und Zähler weisen kompilierte Zweige auf. Die Löschfunktion liegt in der Dateifassade der
Marker-Quelldatei und umfasst fünf Zeilen. Der Upgrade-Einstieg hat seinen technischen PostgreSQL-Träger.

**Bedingte JDBC-Ausnahme.** [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 setzt eine
konkret übersetzte JDBC-Klasse ohne JaCoCo-Zweig und einen vollständigen realen Integrationsträger ihrer Operationen
voraus. Klassen mit Logik, Kotlin-Zweig oder fehlendem Beleg bleiben in der Messung.
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 bindet die jetzige Integrationseinheit.
Greift hier die erste Ausnahme, liefert der Slice Eintrag mit Quellpfad und Träger, klassengenaue Auswertung,
Exit 2 für Zweig, fehlende Klasse oder falsches Modul, `make coverage-fixtures` und beide Spec-Stellen.
Ändert sich dadurch die Bindung eines Targets, folgen seine Sensor-Zeile und Beschreibung im selben Commit.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`). [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/` und seine Folge-[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`.
[slice-349](../done/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md)
liegt in `done/`, der
Modul-WIP-Platz nach [§5 der Welle](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei, und keiner der
Kern-Slices mit diesem Persistenzgegenstand (slice-289, slice-290, slice-304) liegt in `in-progress/`.
§3 enthält die Startmessung und nennt den tatsächlichen Träger der Integration. Für eine geplante JDBC-Ausnahme
steht dort, ob `main` die Auswertung für Klassenausnahmen trägt. Für den ersten Ausschluss gilt die Zuweisung aus
[Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Bis dahin bleibt die Klasse in der Abdeckung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß). Die Startmessung oder Fallmatrix zeigt einen Gegenstand außerhalb der beiden
  vorbereiteten Modulnähte, etwa zusätzliche Änderungen an den Objektspeichern, an der Upgrade-DDL oder am
  E2E-Rahmen. Dann schneidet der Planner den Nachweisbedarf vor dem Code neu.
- `in-progress` → `open` (blockiert). Ein Kern-Slice ändert diese Persistenzpfade gleichzeitig oder ein Vertragsfall
  deckt einen Produktionswiderspruch auf, der zuerst eine benannte Korrektur braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün und die Untergrenze entspricht dem gemessenen Regelwert. Die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Messung kann einen ungedeckten technischen Pfad ohne normatives Orakel zeigen, etwa einen Upgrade-Wächter
  oder den Fehlertyp beim Zählerüberlauf. §7 nennt die genaue Grenze samt bestehendem Träger oder einem Folge-Slice
  bei Bedarf.
- SQL-Text im Fake kann eine fachliche Prüfung vortäuschen. Die Unit-Orakel beobachten Schlüssel, Ausgänge und
  Reihenfolge der Moduloperationen. §7 nennt explizit den realen Prüfträger für jede beanspruchte SQL-Wirkung.
- Die Abdeckung eines dünnen JDBC-Pfads kann vom realen Träger oder von einem Compilerzweig abhängen. Erfüllt die
  Klasse die Bedingungen aus §3 nicht, bleibt sie im Nenner. §7 nennt den Ausgang der Folgepflicht.
- Die registrierte Marker-Tilgung nach `SPEC-441` Nr. 6 h) und Nr. 4 d) braucht ein eigenes Orakel. Der
  benannte E2E-Fall belegt die reguläre Objektlöschung. Der Startabgleich prüft, ob der Nachweis aus §3
  im Adapter inzwischen vorliegt. Für eine ausgenommene JDBC-Klasse muss jede ausgelagerte Operation belegt sein.
  §7 nennt den Beleg oder den auflösbaren Träger für die offene Integrationsprobe.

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

Der technische Lieferdiff `aa37f7574..fd15ee96b` umfasst nach `git diff --stat` 18 Dateien. Die Unit-Fälle
belegen Berechnungsstände, Ausgangswerte und Zähleroperationen mit den geprüften Ergebnissen an den Modulnähten.
Die bestehende PostgreSQL-Einheit trägt die SQL-Wirkung und den technischen Schemaübergang. Ihre Ergänzung
beobachtet die begrenzte registrierte Mandantentilgung für entferntes Objekt, übrigen Bestand und zweiten Mandanten.

Die abschließenden Unit-Fälle liefen auf `5aab782c3` mit 19 bestandenen Fällen je JDK und 558
bestandenen Verträgen. `make integration-test` endete auf `d56dd991b` nach 144 s mit Exit 0. Die
PostgreSQL-Stichprobe führte 143 Fälle in 30 Suiten ohne Fehler oder Auslassung aus. Der neue Fall in
`RegistryObjectPortIntegrationTest` meldete PASS. Der Persistenzeingang beginnt mit `66d91648e1`. Alle
fünf Integrations- und Generator-Einheiten waren gültig. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7
ergab null E2E-Auslöser.

Die neue Matrix meldet auf `fd15ee96b` 2.240 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0
Formbefunde. Alle drei nativen Integrationseinheiten erscheinen mit `Einheit PASS`.

Die abschließende Unit-Messung umfasst 1.985 von 3.133 Zeilen (63,3 %). Das Modul gewann in diesem Slice
60 gedeckte Zeilen bei 27 zusätzlichen Zeilen im Nenner. Die Messung umfasst alle Klassen der Persistenz.
Die Sperrklinke ergibt 60 %. Der Operator hat den Abschluss mit diesem Wert genehmigt. Die nächste Prüfung der
Anhebung liegt bei der weiteren Persistenzfolge. Das Modulziel bleibt 80 %.

Das Vollgate auf `fd15ee96b` endete nach 350 s mit Exit 0. Die Stempelprüfung und alle 22 Modulprüfungen
waren grün. Der Doku-Lauf prüfte 2.747 Dateien ohne Befund. Der Gate-Inhaltshash ist
`393d438fb40ece5a952618945d9a0e3325a86471047a7275b5ab09d98169cdc0`.

Das [Code-Review](../../../reviews/2026-12-16-slice-339-abschluss-review.md) und die unabhängige
[Verifikation](../../../reviews/2026-12-16-slice-339-abschluss-verifikation.md) bestätigen die Fallzuordnungen.
Die Closure setzt die Operatorentscheidung zur Zwischenuntergrenze in Plan und Welle um. Die beiden Berichte
und Registerbelege ergänzen den technischen Lieferdiff. Der öffentliche Speichervertrag liegt im geprüften
Bestand. Ein separater Validator war für den internen Testschnitt ohne neue Anwenderwirkung nicht anwendbar.

### Risikoausgänge

- **Eingetreten und abgegrenzt.** Der technische Schemaübergang hat sein reales Orakel in
  `BerechnungsstandUpgradeIntegrationTest`. Der Überlauf-Fall beobachtet den Abbruch vor dem Schreibauftrag
  an der Modulnaht. Der fachliche Vertrag legt für diesen Rand keinen eigenen Fehlertyp fest.
- **Entfallen.** Die Unit-Fälle lesen aufgezeichnete Schlüssel, Ausgänge und Reihenfolgen der Moduloperationen.
  Die Satztabelle ordnet echte SQL-Wirkungen den ausgewiesenen PostgreSQL-Fällen zu.
- **Entfallen.** Die Marker- und Zähler-JDBC-Klassen haben kompilierte Zweige. Die Persistenzklassen bleiben in
  der Messung. Die Archivabdeckung erfüllt ihre Untergrenze von 80 %.
- **Entfallen.** Der registrierte Tilgungsfall beobachtet nach Limit 1 den fehlenden Marker am gelöschten Objekt
  und unveränderte Marker im übrigen und mandantenfremden Bestand. Der Fall ermittelt die gelöschte ID aus
  den gelesenen Objekten und braucht dafür keine vorgegebene Auswahlreihenfolge.

### Lerneintrag und Beobachtungs-Register

Beim Test eines begrenzten Löschauftrags liest das PostgreSQL-Orakel den Bestand nach dem Lauf. Es beobachtet
sowohl am gelöschten als auch am verbliebenen Objekt die Wirkung. Am Codec beschreibt `@spec` die portable
Wertform und Präzision des Vertrags. Interne Fehlformen stehen mit ihrer Prüfgrenze im Plan.

- [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-339.md)
- [Reichweite des Abdeckungstags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-339.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen.** Das Repo führt eine Sub-Area (`*`). Der Slice berührt die Unit-Quellen
der Persistenz, ihre Modulnähte und die Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten.** Einschlägige Klassen sind
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` und `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`.
§3 bindet Einzelproben an Orakel aus dem Wortlaut und hält technische Betriebsbedingungen mit eigenem Beleg.
§6 führt die Grenze an der realen Datenhaltung und die verbleibende Messpflicht.

Alle berührten Sub-Areas GF.
