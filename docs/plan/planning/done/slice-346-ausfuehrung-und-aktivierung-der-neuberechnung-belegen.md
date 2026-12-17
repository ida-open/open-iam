# Slice slice-346: Ausführung und Aktivierung der Neuberechnung belegen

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
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) ·
[LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle) ·
`SPEC-004` · `SPEC-428` · `SPEC-486` · `SPEC-510` · `SPEC-511` · `SPEC-512` · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Codex (Zweig `slice-346`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ausführung der Neuberechnung und Aktivierungsarbeit in `blf-engine` sind mit Unit-Tests zu
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation), `SPEC-428` und
[LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle) belegt.

**Ist und Ziel.** Am Start hält `blf-engine` bei 87,5 % (2.801 von 3.201 Zeilen) die Untergrenze von 85 %. Der
Closure-Stand entscheidet nach der Sperrklinke über eine höhere Untergrenze. Gemessen wird mit `make test` nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Die Änderungen liegen in den Unit-Tests, der Dokumentation und den Abdeckungsbelegen. Die Fälle nutzen
  die Test-Fixtures der Speicher in den Runner- und Aktivierungsfällen im Test-Task von `blf-testing` nach
  [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b).
  Die übrigen Fälle prüfen ihre Übergänge in `blf-engine`.
- Planung, Nachholen und Erstberechnung trägt
  [slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md). Den Broker-Eingang trägt
  [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md).
- Die Annahme eines Regelpakets und die atomare Anlage von Aktivierungsaufträgen liegen am Katalog und im
  Durchstich `E2E-053`. Die Unit-Fälle setzen bei festgeschriebenen Aktivierungsaufträgen an.
- Keine Messung der Dauer oder des Durchsatzes — sie trägt `make skalierungsmessung` nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ausführung: `RecalculationRunner`, `RecalculationWorker`, `CalculationEvent` und `LifecycleWorkAdmission` haben
      Fälle zu [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) und `SPEC-428`. Dazu gehören
      Gruppengröße der Übernahme, Zahl der Fäden und Leerlaufwartezeit (`SPEC-004` j), `SPEC-510`,
      `SPEC-511` und `SPEC-512`, aus
      [slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md)) und der Cache-Schlüssel von
      `RuleStands` (§3, aus slice-438).
- [x] Aktivierung: `RuleActivationWork` hat Fälle zu
      [LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle) und
      [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4.
      Festgeschriebene Aktivierungsaufträge erzeugen Objektaufträge ihres gepinnten Stands in Gruppen. Weist das
      Laden den Stand ab, entstehen keine Objektaufträge und der Aktivierungsauftrag bleibt offen.
- [x] Untergrenze: Die Zeilen von `blf-engine` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand gleich. Eine höhere Untergrenze steht in der
      Historie der Spezifikation. `make coverage-check` meldet für `blf-engine`
      keinen Hinweis auf eine höhere Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit. Neben Plan und Review
      ändern sich die Testquellen von `blf-engine` und `blf-testing`, der Gate-Index und die Sensorbeschreibung aus §3,
      die erzeugte Abdeckungsmatrix, `stempel/` und bei höherer Sperrklinke `spec/specification.md`
      (`SPEC-539`, Historie) sowie `tools/repo/coverage/untergrenzen.txt`.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` auf `main` grün. Die Closure prüft die Integrations- und Generatorstempel nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a). Ändert der Diff einen Auslöser
      nach `SPEC-542` Anm. 10 Nr. 7, fährt sie alle bestehenden E2E-Targets je einmal und nacheinander nach der
      letzten Zusammenführung mit `main` und vor dem Merge nach `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 und 2).
      §7 belegt die Anwendung auf diesen Diff.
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
| [RecalculationWorkFixture.kt](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RecalculationWorkFixture.kt) | neu in `blf-testing` | Gebundene Speicher und nach Mandant getrennte Ausgangsbestände für Ausführung und Aktivierung |
| [RecalculationRunnerClaimTest.kt](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RecalculationRunnerClaimTest.kt) | neu in `blf-testing` | Fälligkeit, Übernahmegrenze und Lease nach `SPEC-004`, `SPEC-486`, `SPEC-510` |
| [RecalculationWorkerTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationWorkerTest.kt) | neu in `blf-engine` | Aufruf und Wartebedingungen der Fäden nach `SPEC-004`, `SPEC-486`, `SPEC-511`, `SPEC-512` |
| [LifecycleWorkAdmissionTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/LifecycleWorkAdmissionTest.kt) | neu in `blf-engine` | Gemeinsamer Zustand und Serialisierung nach `SPEC-428` Nr. 1 und 7 |
| [CalculationEventTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/CalculationEventTest.kt) | neu in `blf-engine` | Fachliche Ursache und Hüllenformat nach [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 bis 3 und `SPEC-465` |
| [RuleStandsTenantCacheTest.kt](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RuleStandsTenantCacheTest.kt) | neu in `blf-engine` | Ladeprüfung je Mandant nach `SPEC-027`, `SPEC-041`, `SPEC-300` Nr. 7 |
| [RuleActivationWorkTest.kt](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RuleActivationWorkTest.kt) | neu in `blf-testing` | Aktivierungsaufträge materialisieren, fortsetzen und bei Ladefehler erhalten, nach [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und [LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle) |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Fälle zur Engine-Neuberechnung in beiden Testeinheiten, Persistenzaufbau im BLF-Testkit |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update bei höherer Sperrklinke | Gemessene Untergrenze nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7; Pin in `make docs-check` |
| `docs/developer/spec-abdeckung.md` | update | Matrix aus `make spec-abdeckung` mit Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien aus den nachgewiesenen Läufen |

**Ausgangsmessung.** Auf `2cecd5774` meldete `make coverage-check` für `blf-engine` 2.801 von 3.201 Zeilen (87,5 %)
und 1.903 von 2.584 Zweigen (73,6 %), Untergrenze 85 %, ohne Hinweis auf eine höhere Untergrenze.
Die vereinigte JaCoCo-Messung meldet offene Zeilen für RuleActivationWork (105 von 110), CalculationEvent (37 von 37),
RecalculationWorker (34 von 57), RecalculationRunner (11 von 234), RuleStands (5 von 32) und LifecycleWorkAdmission
(1 von 10). Die Zahlen enthalten die inneren Klassen. `make durchstich-abdeckung` misst den Zusatz aus der Testumgebung.

**Gelesen wurden** die Kriterien der Anforderungen im Bezug, `SPEC-026`, `SPEC-125`, `SPEC-185`, `SPEC-301`,
`SPEC-386` Nr. 6 und 8 e), `SPEC-402` Nr. 3, `SPEC-420`, `SPEC-441` Nr. 2, 3 und 6, `SPEC-442` Nr. 3,
`SPEC-461`, `SPEC-463` Nr. 1 bis 6, `SPEC-465` und `SPEC-486`; die Architektur-Sicht `ARC-003`, `ARC-008`,
`ARC-025`. Runner- und Aktivierungsfälle verwenden die gebundenen Speicher aus `EngineWorld`. Die Tests beider
Module laufen unter den gemeinsamen Zielen in `gradle/jvm-targets.properties` und tragen die Herkunft ihrer Testeinheit.

### Zustandsmatrix

| Pfad | Erreichbarer Zustand oder Eingabe | Beobachtete Folge | Stelle |
|---|---|---|---|
| Runner | Je 0, 1, 2 und 3 fällige Aufträge mit Übernahmelimit 2, daneben ein bei `now + 1` fälliger Auftrag | `claim` liefert je 0, 1, 2 und 2 festgeschriebene Leases. Jeder übernommene Auftrag zählt einen Versuch, behält seine Fälligkeit und hat erhöhte Lease-Version; alle anderen bleiben `PENDING`. `runDue` mit drei Fälligen liefert zuerst zwei Abschlüsse mit Rest und danach einen Abschluss ohne Rest. | `SPEC-004` b), c), j), `SPEC-486` Nr. 1, `SPEC-510` |
| Runner | Fälliger Auftrag in zwei aktiven Mandanten; Arbeit in `SUSPENDED` und `DELETION_PENDING`; unbekannter oder gelöschter Mandant; fremde Arbeit bzw. `INSTALLATION` | Je eigener aktiver Mandant verarbeitet eine Gruppe, ruhende bleiben unverändert, direkter unbekannter/gelöschter Mandant ergibt `TENANT_UNKNOWN`, ungebundene Arbeit und Geltungsraum ergeben `SCHEMA_VALIDATION_FAILED`. | `SPEC-004`, `SPEC-301` Nr. 6 a), `SPEC-486` Nr. 1 und 3 |
| Worker | Regulärer Durchlauf, jeweils Aktivierung, Nachholen und Neuberechnung liefern „keine weitere Arbeit“ oder genau einer meldet Rest | Aufrufe verwenden jeweils `ALL_TENANTS`. Jeder bearbeitbare Rest führt zum nächsten Durchlauf; ohne Rest ist der Faden im konfigurierten Leerlauf. | `SPEC-004` j), `SPEC-486` Nr. 1 a), `SPEC-512`, [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und 5 |
| Worker | Konfiguration mit 0 bzw. 1 Faden und Wartezeit 0, negativ bzw. positiv; Neuberechnung wirft einmal einen Ausfall | Die Grenze akzeptiert einen Faden und positive Wartezeit. Der nächste Aufruf ist nach dem Ausfall erreichbar. Die Tests beenden alle gestarteten Fäden. | `SPEC-511`, `SPEC-512`, `SPEC-486` Nr. 3, [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) |
| Koordination | `CREATED → INITIALIZING → READY → SHUTTING_DOWN → CLOSED` und Rückkehr nach fehlgeschlagener Initialisierung | Zustandsleser und koordinierter Aufruf sehen denselben gesetzten Zustand. Zwei koordinierte Aufrufe und der Zustandswechsel nutzen dieselbe Serialisierung. | `SPEC-428` Nr. 1, 3 h), 4 und 7 |
| Ereignis | Gültige Hülle für Objektanlage, -änderung und -löschung; betroffene bzw. andere Objekte, Ursachen und Versionen | Anlagen passen zu offenen Eingaben ohne Attribut, Änderungen zu offenen Attribut-Eingaben. Das Löschen selbst liefert keine Berechnungsursache; seine Effekte folgen den entfernten Relationen. | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 bis 3, `SPEC-465` Nr. 4 |
| Ereignis | Gültige Anlage und Entfernung einer Relation; je einzelne Abweichung von Quellobjekt, Ursachenkennung, Version, Relationstyp oder Ziel im offenen Eintrag | Die Ursache führt Relation und Version sowie Quelltyp, Quell- und Zielobjekt. Der offene Eintrag passt nur bei Übereinstimmung der fachlichen Schlüssel. | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 bis 3, `SPEC-386` Nr. 8 e), `SPEC-291`, `SPEC-465` Nr. 4 |
| Ereignis | Je ein abweichender Umschlagwert von Typ, Mandant und Ereigniskennung, Relationkennung oder -version widerspricht dem Umschlag; ungültige Typen der Hülle, Version 0 und gültige Version 1 | Eine ungültige Hülle wird abgewiesen, die kleinste gültige Version liefert die Ursache. Die Tests an diesem Übergang prüfen keine Quittungsfolge. | `SPEC-465` Nr. 1, 2 und 4 |
| Regelstand | A und B haben getrennt entgegengenommene Stände mit übereinstimmenden deklarierten Metadaten; A lädt gültige Bytes, B hat nachträglich veränderte gespeicherte Bytes | Der warme Cache von A umgeht beim aktiven sowie beim referenzierten Lesen weder die Mandantenauswahl noch die Digestprüfung von B. Der Fehler nennt den abgewiesenen Stand. | `SPEC-027`, `SPEC-041` d), e), i), `SPEC-300` Nr. 7, `SPEC-463` Nr. 4 und 6 e) |
| Aktivierung | Vor Initialisierung; aktiver, gesperrter/vorgemerkter, gelöschter oder unbekannter Mandant; fremdes `work` oder `scope`; kein Auftrag | Erste Prüfung ist `NOT_INITIALIZED`, ruhende Arbeit bleibt stehen. Der aktive Mandant ohne Auftrag liefert `WorkResult(0, false)`. Direkter unbekannter/gelöschter Mandant und ungebundene Arbeit liefern die Fehler nach `SPEC-486`. | `SPEC-428` Nr. 2, `SPEC-486` Nr. 1 und 3 |
| Aktivierung | Aufträge mit 0, 1, 2 und 3 betroffenen Objekten, Gruppengröße 2; ein anderer Typ und ein fremder Mandant | Nur die betroffene Gruppe bekommt Aufgaben. Bei drei Objekten endet die erste Gruppe am zweiten Objekt; ein frischer Worker fährt mit dem gespeicherten Cursor fort. Bei genau zwei endet der Auftrag mit der ersten Gruppe. Die Aufträge sind initial `PENDING`, enthalten gepinnten Paketstand, Typ, Mandant, `ACTIVATION` und `sequence`. | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4, `SPEC-004` i), k), `SPEC-402` Nr. 1, `SPEC-486` Nr. 1 |
| Aktivierung | Zwei freigegebene Stände desselben Pakets haben Aufträge gleichzeitig offen. Stand des älteren Auftrags im Katalog vorhanden, abwesend, falsche Kennung/Sequenz bzw. Ergebnis der Integritätsprüfung ist Abweisung. | Gültige Aufträge bleiben je Stand getrennt und benutzen ihren gepinnten Stand. Bei Fehler bleibt der Auftrag unverändert und erzeugt keine Objektaufträge. Die Integritätsabweisung hat einen Ladeauditnachweis. | [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4, [LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle), `SPEC-041` i), `SPEC-442` Nr. 3 |
| Aktivierung | Zwei aktive Mandanten, der erste mit abgewiesener Datenhaltung; zweiter gültig | Der zweite wird verarbeitet, danach antwortet der Aufruf insgesamt mit `PERSISTENCE_UNAVAILABLE`. | `SPEC-486` Nr. 1 a), b) |

Für den Cache sind `packageId`, Version, Digest und Sequenz zwischen Mandanten identisch zulässig, weil der Katalog
die Sequenz je Mandant vergibt und der Mandant in den signierten Metadaten steht. Die Unterschrift je Mandant liegt
vor dem getesteten Lesepfad. Das Testdouble verfälscht anschließend nur die Bytes des in B gespeicherten Stands.

### Satztabelle

| Zusage am beobachteten Übergang | Testdatei / Orakel | Tragende Gegenprobe |
|---|---|---|
| Übernahme schneidet fällige Arbeit an der Gruppengröße ab und zählt Versuch sowie Lease vor Ausführung. | RecalculationRunnerClaimTest, 0/1/2/3 fällige Aufträge und ein künftiger Auftrag, getrennte Abfrage des gespeicherten Zustands | Limit +1 und −1, Versuch/Lease +1 entfallen jeweils, Fälligkeit um eins beginnen |
| Eine Gruppe mit Rest meldet bearbeitbaren Rest, eine Teilgruppe am Ende meldet keinen. | RecalculationRunnerClaimTest, 3→2→1→0 und der Startzustand jeder Lease | `more = false` bzw. `more = true` |
| Verarbeitung arbeitet je aktivem Mandanten im eigenen Scope und hält ruhende Arbeit auf. | RecalculationRunnerClaimTest, direkte Scope-Gegenfälle, `ALL_TENANTS` über getrennte Mandanten | Zustandsvergleich entfällt, Scope/Arbeit-Arm wird durchgereicht |
| Die Worker rufen je Arbeit ohne Mandantenkennung auf, nach einem Ausfall folgt weitere Arbeit. | RecalculationWorkerTest, aufgezeichnete Arbeit und Scope sowie synchronisierter zweiter Aufruf | Scope als Einzelmandant, Fehler entweicht aus Faden |
| Faden wartet genau wenn kein gebundener Arbeitspfad weiteren Bedarf meldet. | RecalculationWorkerTest, Leerlaufthread in `TIMED_WAITING`, je eine aktive Restmeldung bei anderen ohne Rest | Je Glied der Leerlaufbedingung neutralisieren; Vergleich der Konfigurationsgrenzen um eins |
| Arbeitsaufnahme und Zustandswechsel sehen denselben serialisierten Lebenszyklus. | LifecycleWorkAdmissionTest, Zustandsfolge und blockierender koordinierter Aufruf | Zustand nicht fortschreiben, Monitor umgehen |
| Urheber beziehen sich auf dieselbe Änderung und die von ihr betroffene Eingabe. | CalculationEventTest, Objekt- und Relationsfälle mit je einzelner Schlüsseleingabe | Je Vergleich von Objekt, Ursachenkennung, Version, Relation und Ziel entfallen; je Alternative für Attribut, Anlage und Relation entfallen |
| Objektlöschung wirkt über entfernte Relationen. | CalculationEventTest, `DELETED` liefert für Objekt keine eigene Ursache und für Relation eine Ursache | Löschzweig entfernt oder auf Relationen ausgedehnt |
| Geprüfte Nachricht hat konsistenten Umschlag und zum Typ passenden Inhalt. | CalculationEventTest, Abweichungen einzeln bei ansonsten gültiger Nachrichtenform | Je Abgleich von Ereigniskennung, Mandant, Typ, Änderung, Relationskennung und -version entfällt; Version ab 0 bzw. ab 2 |
| Laden eines Stands prüft seine Integrität im jeweiligen Mandanten. | RuleStandsTenantCacheTest, A warm, B manipuliert, je aktives und referenziertes Laden | Mandant gemeinsam von Cache-Nachschlagen und -Ablegen weglassen |
| Der Aktivierungsworker materialisiert genau die fällige Gruppe und setzt an ihrem Cursor fort. | RuleActivationWorkTest, 0/1/2/3, ausgegrenzter Typ und Mandant | Gruppengröße ±1, Cursor nicht übernehmen, Abschlussgrenze wechseln, Restprobe entfernen |
| Die Aufgaben tragen die Ursache des gepinnten Stands. | RuleActivationWorkTest, zwei nacheinander berechtigt aktivierte Stände mit offenen Aufträgen | Paket, Version, Typ, Mandant, Sequenz und Urheber je einzeln aus anderer Quelle |
| Der Stand muss zum Auftrag passen und bei Ladeabweisung bleibt der Auftrag offen. | RuleActivationWorkTest, fehlender Stand, je ein abweichendes Schlüsselfeld und Integritätsabweisung | Paket- und Sequenzvergleich je einzeln weglassen; Ladeaudit auslassen |
| Uninitialisierte, ungebundene oder ruhende Aktivierungsarbeit hat keine Wirkung. | RuleActivationWorkTest, je Zustand aus der Matrix; für AllTenants unabhängiger Erfolg trotz Ausfall | Initialisierungsprüfung, Zustand, Scope oder Fehlerfortsetzung je einzeln umgehen |

### Nacharbeit nach Review

Der Bericht auf `d229e85cd` nennt die Befunde F-1 bis F-8. Die Nacharbeit hält die folgenden Fälle und Grenzen fest.

| Datei oder Bindung | Überarbeiteter Zustand und Orakel | Gegenprobe |
|---|---|---|
| `RecalculationWorkFixture.kt`, `RecalculationRunnerClaimTest.kt`, `RuleActivationWorkTest.kt` (F-1, F-2, F-6) | Objekt- und Auftragskennungen sind je Installation eindeutig. Der Runner liest eine erreichbare Objektfolge nach `SPEC-440` Nr. 2 a), g): Anlage mit Name bei Version 1, Erstberechnung bei Version 2 und Änderung der gelesenen Eingabe bei Version 3. Der Auftrag für Version 3 berechnet denselben Zielwert. Das Orakel liest Objektversion und Versionshistorie zusätzlich zur Outbox nach `SPEC-004` j). Die Aktivierungsstände ändern die Regel tatsächlich und haben eigene Sequenzen. Fremder Typ und fremder Mandant tragen getrennte Kennungen. | Alle bisherigen Runner- und Aktivierungsmutationen auf den geänderten Zuständen, dazu ein direktes Objektschreiben ohne Outbox-Zeile. |
| `CalculationEventTest.kt` (F-5, F-8) | Je Objektanlage, -änderung und -löschung eine eigene Ereigniskennung. Je Relationsanlage und -löschung eine eigene Kennung. Offene Eingaben führen die jeweilige Ereigniskennung als `changeId`. Der `person`-Snapshot trägt den kanonischen Digest nach `SPEC-255` Nr. 2, die Relation stammt aus derselben Typdeklaration und ihr Zieltyp ist registriert. Die Objekthüllen verwenden genau diese Snapshot-Version nach `SPEC-465` Nr. 1. Der absichtlich abweichende Umschlag verändert jeweils ein Feld des ursprünglichen Ereignisses bei unveränderter äußerer Referenz. | Alle bisherigen Ereignismutationen auf den neuen Hüllen. |
| `RecalculationWorkerTest.kt` (F-3, F-4, F-8) | Aktivierung, Nachholen und Neuberechnung protokollieren jeweils Portbindung, Arbeitskennung und `ALL_TENANTS`. Die Leerlaufmatrix prüft Rest je Bindung einzeln. Bei zwei konfigurierten Fäden bleiben alle gestarteten Fäden bis zur Zählung in einer eigenen Threadgruppe erreichbar. Der zusätzliche Wartezeitfall liest die angeforderte Dauer aus `jdk.ThreadSleep` des gepinnten JDK für die jeweiligen Worker-Fäden und zwei Werte. Der Abschluss jedes Fadens ist begrenzt und der Test nutzt den vorhandenen Close-Pfad. | Bisherige Workermutationen. Zusätzlich vertauschte Aktivierungs- und Nachholbindung, ein dritter Faden und eine fest verdrahtete Wartezeit. |
| `LifecycleWorkAdmissionTest.kt`, `RuleStandsTenantCacheTest.kt` und die übrigen Testdateien (F-8) | Jeder Tag bezeichnet die beobachtete Teilzusage. Der koordinierte Leser trägt die gemeinsame Serialisierung aus `SPEC-428` Nr. 1. Ereignislesen trägt Ursache und Hüllenfelder. Der Worker-Aufruf trägt Arbeit und Geltungsraum, die Aktivierungsabweisung die Ladeauditfolge. Die Cachefälle tragen Digests und Mandantenbindung. | Betroffene Testklassen erneut gegen ihre bisherigen Mutationen. Bei wiederverwendetem Beleg nennt der Plan die unveränderte Klasse und den Diff. |
| `harness/sensors/test.md`, `harness/README.md`, `docs/developer/bauen-und-testen.md` (F-7) | Die Sensorzeile verlinkt den Vertrag und die geänderte Fallbindung im Sensors-Verzeichnis. Die Bauanleitung zeigt auf diesen Sensor. | `make docs-check` prüft die Zeiger. |

`make spec-abdeckung` erneuert die Matrix und die Herkunft nach der Nacharbeit. `make coverage-check` prüft den
bestehenden Pin auf dem Endstand. `make gates` fährt die Unit-Matrix auf JDK 21 und 25. Meldet `make stempel-check`
ungültige Integrationseinheiten, erneuert `make integration-test` deren Stempel. Die beiden Produktabweichungen
stehen weiterhin unter „Beobachtete Läufe“.

Die Nachschau auf `3b42b6425` nennt N-1 und N-2. `RecalculationWorkFixture.kt` leitet die Snapshots
für `person` und `team` mit `SnapshotForm.derive` ab. Reguläre Objektzeilen führen deren kanonische Version
nach `SPEC-255` Nr. 2 und `SPEC-440` Nr. 2 g). Die Objektfolge bei gleicher Berechnung verwendet in allen
Versionen denselben Snapshot. `RuleActivationWorkTest.kt` ordnet die beobachtete Übernahme von `causes`
an den Objektauftrag `SPEC-402` Nr. 3 zu.

Die Gegenproben auf diesem Stand halten das stumme Objektschreiben, Übernahme und Scope beim Runner sowie
Gruppe, Cursor, gepinnten Stand und Urheberweitergabe bei Aktivierung. Die Belege für quellgleiche Klassen
bleiben am zugehörigen ursprünglichen Teststand. Die regulären Hüllen der Engine tragen weiterhin die bereits
geprüften Snapshot-Versionen. Die Nacharbeit erneuert Matrix, Abdeckung und Stempelprüfung.

### Beobachtete Läufe

- Ausgang `2cecd5774`: `make docs-check` und `make coverage-check` waren grün.
  `make durchstich-abdeckung` misst für `blf-engine` 87,5 % Zeilen mit Testumgebung, 87,5 % in `make test` und
  vereinigt 95,0 %. Die Zweige erreichen 61,7 %, 73,6 % und vereinigt 82,1 %. Für die Sperrklinke gilt `make test`.
- Teststand `3f3dfefb4`: Das Abdeckungsgate meldet für `blf-engine` 2.961 von 3.201 Zeilen (92,5 %) und 2.039 von
  2.584 Zweigen (78,9 %). Die Untergrenze von 90 % stimmt mit der Sperrklinke überein. `make spec-abdeckung` meldet
  0 Formbefunde. Die neuen Fälle gehören laut Herkunft zu den Testeinheiten von `blf-engine` und `blf-testing`.
- Gegenprobe am unveränderten Produktcode `3f3dfefb4`: Im isolierten Test `Volle letzte Claim Gruppe meldet keinen Rest`
  steht die Claim-Größe auf 2. Zwei fällige Aufträge werden `COMPLETED`. `SPEC-486` Nr. 1 erwartet
  `WorkResult(processed=2, more=false)`, der Aufruf liefert `WorkResult(processed=2, more=true)`. Die
  Größengrenze bleibt im Testbestand belegt. Die Produktkorrektur erhält ihren Träger bei der Closure.
- In den Zielklassen stieg die Abdeckung um 160 Zeilen und 136 Zweige. Die Cachefälle ergänzen einen Nachweis
  für die Mandantentrennung auf Zeilen, die schon vor dem Slice liefen.
- Gegenprobe am unveränderten Produktcode `3f3dfefb4`: `RecalculationWorker` erhält eine Leerlaufzeit
  von 999.999 ns und keine fällige Arbeit. Der kleinste von 64 Aufrufabständen beträgt 1.148 ns.
  `idleWait.toMillis()` ergibt für dieses positive Intervall 0. Die Produktkorrektur erhält ihren Träger
  bei der Closure.
- `make integration-test` meldete fünf Einheiten als PASS. Der Docker-Lauf erneuerte die drei Stempel
  für Archiv, PostgreSQL-Persistenz und Keycloak. Die beiden DDL-Einheiten konnten ihre Stempel übernehmen.
  `make stempel-check` auf `3b07451ed` bestätigte alle Stempel. Bis zum Review bestanden 19 Fälle auf JDK 21 und 25.

- Nacharbeit auf `f3f801fc5`: Die 20 Fälle bestanden unter JDK 21 und 25. `make spec-abdeckung` meldete
  0 Formbefunde. Das Abdeckungsgate meldete für `blf-engine` erneut 2.961 von 3.201 Zeilen (92,5 %) und
  2.039 von 2.584 Zweigen (78,9 %). Die Untergrenze bleibt 90 %. Die gepinnten JDKs lieferten im Worker-Fall
  die nominalen Schlafdauern für beide Eingabewerte.
- Die Produktgegenproben liefen erneut im isolierten Arbeitsbaum von `f3f801fc5`. Der Runner meldete weiter
  `WorkResult(processed=2, more=true)` nach zwei abgeschlossenen Aufträgen. Der Worker-Aufrufabstand sank
  bei konfigurierten 999.999 ns auf 2.011 ns.
- Nach der Review-Nacharbeit bestätigte `make integration-test` erneut fünf Einheiten als PASS. Der Docker-Lauf
  erneuerte die Stempel für Archiv, PostgreSQL-Persistenz und Keycloak.
- Auf `6934dc65c` bestätigte `SnapshotForm.derive` beide Snapshot-Digests der Ereignisfixture. Die vier
  Ereignisfälle bestanden unter JDK 21 und 25. `make spec-abdeckung` meldete 1.331 Fälle mit Kennung und
  0 Formbefunde. `make coverage-check` bestätigte alle 22 Module, darunter für `blf-engine` erneut 92,5 %
  Zeilen und 78,9 % Zweige. Die Prüfeingänge aller fünf Integrationsstempel entsprechen denen ihres PASS-Laufs.

- Auf `f38766be2` bestanden alle acht Testkit-Fälle auf JDK 21 und 25. `make spec-abdeckung` bestätigte
  1.331 Fälle mit Kennung und 0 Formbefunde. Die Fallliste führt die Urheberweitergabe mit `SPEC-402` Nr. 3.
  `make coverage-check` bestätigte 22 Module, für `blf-engine` 92,5 % Zeilen und 78,9 % Zweige.
  `make integration-test` meldete fünf PASS und erneuerte die drei Stempel für Archiv, PostgreSQL-Persistenz
  und Keycloak. `make contract-test` meldete 558 PASS.

### Benannt statt gebaut

| Grenze | Beleg / Träger |
|---|---|
| Doppelte Zustellung und Broker-Prüfwert aus [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Boundary, Broker-Admission und Quittung | [slice-336](../done/slice-336-nachrichteneingang-der-engine-belegen.md); der lokale Zustandsmonitor gehört hier zur Koordinationsprüfung. |
| Zyklusabweisung sowie Freigabe, Schlüsselwechsel und Autorisierung des Katalogports | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Negative und [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Boundary/Negative liegen am Katalog und der Lifecycle-Aktivierung. `RuleActivationWork` wird erst mit festgeschriebenem Auftrag aufgerufen. Beleg des Bestands etwa `RuleActivationRejectionTest.kt`; dieser Slice hält die Abweisung beim Laden eines Aktivierungsstands. |
| Snapshot-Bindung einer laufenden Auswertung und Audit der Freigabe bei gleichzeitigem Wechsel | [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Boundary; hier gepinnter Stand der offenen Aktivierungsarbeit, Auswertung und Freigabeaudit am Katalogweg. |
| Planung, Nachholen und Erstberechnung | [slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md); dieser Slice beobachtet den planmäßigen Aufruf des Nachholens am Worker. |
| Prozessabbruch vor/nach Commit und Wiederzustellung | Messmethode [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) mit echter Persistenz; hier Fortsetzung aus demselben gespeicherten Cursor mit neuem Worker. |
| `more` bei voller letzter Claim-Gruppe und nach übersprungenen Kandidaten | `SPEC-486` Nr. 1 verlangt weitere fällige und bearbeitbare Einheiten. `RecalculationRunner` verwendet die Zahl übernommener Einheiten als Stellvertreter. Der Nachweis steht unter „Beobachtete Läufe“. |
| Positive Leerlaufintervalle unter einer Millisekunde | `SPEC-512` verlangt mehr als null. `RecalculationWorker` rundet beim Warten auf ganze Millisekunden ab. Der Nachweis steht unter „Beobachtete Läufe“. |

### Beobachtete Mutationsproben

Alle 84 Einzelproben färbten den genannten Test in getrennten Wegwerf-Arbeitsbäumen unter JDK 21 rot.
Nach der Unterbrechung des Engine-Laufs startete `event-eingabe-ziel` erneut auf `f3f801fc5`. Die zuvor
bestätigten Ergebnisse blieben protokolliert. Alle 20 Ereignisproben liefen auf der konsistenten Katalogfixture
von `6934dc65c` erneut. `git diff --name-only f3f801fc5 6934dc65c -- blf` nennt allein
`CalculationEventTest.kt`. Die übrigen Einträge belegen die quellgleichen Fälle auf dem ersten Teststand.

Auf `f38766be2` prüfte eine isolierte Persistenzprobe beide kanonischen Typversionen in den regulären Objektzeilen
und in allen drei Versionen der Person-Objektfolge. Neun Gegenproben färbten die zugehörigen Fälle erneut rot:
stummes Objektschreiben, Gruppengröße, Rest und ruhender Mandant beim Runner sowie Gruppengröße, Cursor,
gepinnte Version, Urheberweitergabe und die Weiterarbeit im anderen Mandanten bei Aktivierung.
Der Quelldiff `3b42b6425..f38766be2` enthält unter `blf/` die Snapshot-Ableitung in der Testkit-Fixture und den
Urheber-Tag. Die übrigen Engine-Belege betreffen quellgleiche Fälle. Die weiteren Testkit-Belege dokumentieren
ihren jeweiligen früheren Teststand. Die Version der Typdeklaration lässt Fälligkeit, Lease, Scope, Auswahl
nach Typ und Kennung sowie die Regeln der Aktivierungsstände im Aufbau gleich.

| Stelle | Einzeln geänderte Bedingung | Roter Fall |
|---|---|---|
| `RecalculationWorker` | `val moreActivations = activation?.let { run(it, BackgroundWork.RULE_ACTIVATION) } ?: false` → `val moreActivations = catchup?.let { run(it, BackgroundWork.RULE_ACTIVATION) } ?: false` | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort · Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | `val workPort = catchup ?: return false` → `val workPort = activation ?: return false` | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort · Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | Aktivierung an `catchup` und Nachholen an `activation` binden | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort |
| `RecalculationWorker` | `repeat(threads)` → `repeat(threads + 1)` | `RecalculationWorkerTest`: Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit |
| `RecalculationWorker` | `Thread.sleep(idleWait.toMillis())` → `Thread.sleep(37)` | `RecalculationWorkerTest`: Leerlauf verwendet die konfigurierte Wartezeit |
| `CalculationEvent` | `input.objectId == change.source.id &&` entfällt | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `&& input.causeId == change.id` entfällt | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `&& input.causeVersion == change.version` entfällt | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `input.relationTypeId == change.relation?.relationTypeId &&` entfällt | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `&& input.targetId == change.relation?.targetId` entfällt | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `input.attributeId != null \|\|` entfällt | `CalculationEventTest`: Objektanlage und Aenderung binden die jeweiligen offenen Eingaben |
| `CalculationEvent` | `\|\| created` entfällt | `CalculationEventTest`: Objektanlage und Aenderung binden die jeweiligen offenen Eingaben |
| `CalculationEvent` | `\|\| change.relation != null` entfällt | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `body["eventId"] != event.eventId.toString() \|\|` entfällt | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `\|\| body["tenantId"] != event.tenantId.value` entfällt | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `body["type"] != event.type` → `false` | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `uuid(payload["relationId"]) != id \|\|` entfällt | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `payload["version"] != version \|\|` → `false \|\|` | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `payload["change"] !in setOf("CREATED", "DELETED")` → `false` | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `payload["change"] !in setOf("CREATED", "UPDATED")` → `false` | `CalculationEventTest`: Widerspruechliche Huelle oder Relationsreferenz weist das Lesen ab |
| `CalculationEvent` | `if (version < 1)` → `if (version < 0)` | `CalculationEventTest`: Versionsgrenze und Feldformen gelten beim Lesen des Umschlags |
| `CalculationEvent` | `if (version < 1)` → `if (version < 2)` | `CalculationEventTest`: Versionsgrenze und Feldformen gelten beim Lesen des Umschlags · Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel · Objektanlage und Aenderung binden die jeweiligen offenen Eingaben |
| `CalculationEvent` | `&& payload["change"] == "DELETED") return null` → `&& false) return null` | `CalculationEventTest`: Objektanlage und Aenderung binden die jeweiligen offenen Eingaben |
| `CalculationEvent` | `event.type == ObjectComponent.OBJECT_CHANGED && payload["change"] == "DELETED"` → `payload["change"] == "DELETED"` | `CalculationEventTest`: Relationsereignis bindet Quellobjekt Ursache Version Typ und Ziel |
| `CalculationEvent` | `throwOnInvalidSequence = true` → `throwOnInvalidSequence = false` | `CalculationEventTest`: Versionsgrenze und Feldformen gelten beim Lesen des Umschlags |
| `RuleStands` | `"$tenantId\|${stand.packageId}\|${stand.version}\|${stand.digest}\|${stand.sequence}"` → `"${stand.packageId}\|${stand.version}\|${stand.digest}\|${stand.sequence}"` | `RuleStandsTenantCacheTest`: Referenziertes Laden nutzt keinen Cacheeintrag eines fremden Mandanten · Aktives Laden prueft die gespeicherten Bytes jedes Mandanten |
| `RuleStands` | `read.digest != stand.digest \|\|` → `false \|\|` | `RuleStandsTenantCacheTest`: Referenziertes Laden nutzt keinen Cacheeintrag eines fremden Mandanten · Aktives Laden prueft die gespeicherten Bytes jedes Mandanten |
| `LifecycleWorkAdmission` | `current = state` → `current = LifecycleState.CREATED` | `LifecycleWorkAdmissionTest`: Koordinierte Arbeit sieht den gesetzten Lebenszykluszustand · Zustandswechsel wartet auf die laufende koordinierte Entscheidung |
| `LifecycleWorkAdmission` | `synchronized(monitor)` → `synchronized(Any())` | `LifecycleWorkAdmissionTest`: Zustandswechsel wartet auf die laufende koordinierte Entscheidung |
| `RecalculationWorker` | `!moreActivations &&` entfällt | `RecalculationWorkerTest`: Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | `&& !moreCatchup` entfällt | `RecalculationWorkerTest`: Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | `&& !moreRecalculations` entfällt | `RecalculationWorkerTest`: Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | `Thread.sleep(idleWait.toMillis())` → `Thread.yield()` | `RecalculationWorkerTest`: Leerlauf verwendet die konfigurierte Wartezeit · Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | `lastFailure.set(failure) false` → `throw failure` | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort |
| `RecalculationWorker` | `workPort.runDue(work, WorkScope.AllTenants)` → `workPort.runDue(work, WorkScope.Installation)` | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort |
| `RecalculationWorker` | `require(threads >= 1)` → `require(threads >= 0)` | `RecalculationWorkerTest`: Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit |
| `RecalculationWorker` | `require(threads >= 1)` → `require(threads >= 2)` | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort · Leerlauf verwendet die konfigurierte Wartezeit · Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit · Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationWorker` | `&& !idleWait.isZero` entfällt | `RecalculationWorkerTest`: Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit |
| `RecalculationWorker` | `!idleWait.isNegative &&` entfällt | `RecalculationWorkerTest`: Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit |
| `RecalculationWorker` | `repeat(threads)` → `repeat(threads - 1)` | `RecalculationWorkerTest`: Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort · Leerlauf verwendet die konfigurierte Wartezeit · Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit · Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf |
| `RecalculationRunner` | Gleichen Objektwert mit erhöhter Version ohne Ereignis schreiben | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab |
| `RecalculationRunner` | `jobs.due(tx, tenantId, now, claimSize)` → `jobs.due(tx, tenantId, now, claimSize + 1)` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `jobs.due(tx, tenantId, now, claimSize)` → `jobs.due(tx, tenantId, now, claimSize - 1)` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `jobs.due(tx, tenantId, now, claimSize)` → `jobs.due(tx, tenantId, now.plusNanos(1_000), claimSize)` | `RecalculationRunnerClaimTest`: Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `jobs.due(tx, tenantId, now, claimSize)` → `jobs.due(tx, tenantId, now.minusNanos(1_000), claimSize)` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen · Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `attempts = job.attempts + 1,` → `attempts = job.attempts,` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `leaseVersion = job.leaseVersion + 1,` → `leaseVersion = job.leaseVersion,` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `leaseUntil = now.plus(leaseDuration),` → `leaseUntil = now.plus(leaseDuration).plusNanos(1),` | `RecalculationRunnerClaimTest`: Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `status = RecalculationStatus.IN_PROGRESS,` → `status = RecalculationStatus.PENDING,` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen · Uebernahme schreibt nur die begrenzte Gruppe faelliger Auftraege fest |
| `RecalculationRunner` | `more = claimed.size >= claimSize` → `more = true` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab · Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen |
| `RecalculationRunner` | `more = claimed.size >= claimSize` → `more = false` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab |
| `RecalculationRunner` | `more = claimed.size >= claimSize` → `more = claimed.size > claimSize` | `RecalculationRunnerClaimTest`: Eine volle Gruppe mit Rest und die Teilgruppe schliessen getrennt ab |
| `RecalculationRunner` | `tenant == null \|\| tenant.state == TenantState.DELETED` → `tenant == null` | `RecalculationRunnerClaimTest`: Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen |
| `RecalculationRunner` | `if (tenant == null \|\| tenant.state == TenantState.DELETED) {` → `if (tenant == null) return@retrying null if (tenant.state == TenantState.DELETED) {` | `RecalculationRunnerClaimTest`: Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen |
| `RecalculationRunner` | `if (tenant.state != TenantState.ACTIVE) return@retrying null` → `if (tenant.state == TenantState.DELETED) return@retrying null` | `RecalculationRunnerClaimTest`: Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen |
| `RecalculationRunner` | `if (work != BackgroundWork.RECALCULATION) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")` entfällt | `RecalculationRunnerClaimTest`: Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen |
| `RecalculationRunner` | `WorkScope.Installation -> throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")` → `WorkScope.Installation -> allTenants()` | `RecalculationRunnerClaimTest`: Runner verarbeitet eigene aktive Mandanten und laesst ruhende Arbeit stehen |
| `RuleActivationWork` | `if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)` entfällt | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `if (work != BackgroundWork.RULE_ACTIVATION) {` → `if (false) {` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `WorkScope.Installation -> throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")` → `WorkScope.Installation -> allTenants()` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `if (tenant?.state != TenantState.ACTIVE) return@execute WorkResult(0, false)` → `if (tenant == null) return@execute WorkResult(0, false)` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `unknownIsError && (tenant == null \|\| tenant.state == TenantState.DELETED)` → `unknownIsError && (tenant?.state == TenantState.DELETED)` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `activation.cursor, groupSize)` → `activation.cursor, groupSize + 1)` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `activation.cursor, groupSize)` → `activation.cursor, groupSize - 1)` | `RuleActivationWorkTest`: Volle letzte Gruppen und getrennte Staende enden am richtigen Rand · Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `activation.cursor, groupSize)` → `null, groupSize)` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `cursor = cursor,` → `cursor = activation.cursor,` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `group.size < groupSize \|\|` → `group.size <= groupSize \|\|` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `\|\| objects.page(tx, tenantId, activation.typeId, cursor, 1).isEmpty()` entfällt | `RuleActivationWorkTest`: Volle letzte Gruppen und getrennte Staende enden am richtigen Rand |
| `RuleActivationWork` | `\|\| open.size > 1` entfällt | `RuleActivationWorkTest`: Volle letzte Gruppen und getrennte Staende enden am richtigen Rand |
| `RuleActivationWork` | `it.packageId == activation.packageId &&` entfällt | `RuleActivationWorkTest`: Aktivierungsarbeit materialisiert keinen fehlenden oder fremden Stand |
| `RuleActivationWork` | `&& it.sequence == activation.sequence` entfällt | `RuleActivationWorkTest`: Aktivierungsarbeit materialisiert keinen fehlenden oder fremden Stand |
| `RuleActivationWork` | `RuleVersion(stand.packageId, stand.version)` → `RuleVersion(stand.packageId, "anderer-stand")` | `RuleActivationWorkTest`: Volle letzte Gruppen und getrennte Staende enden am richtigen Rand · Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `ruleVersion, cause, activation.sequence,` → `ruleVersion, cause, activation.version,` | `RuleActivationWorkTest`: Volle letzte Gruppen und getrennte Staende enden am richtigen Rand · Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `val cause = RecalculationCause.Activation(stand.packageId)` → `val cause = RecalculationCause.Change(UUID(0, 0))` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `activation.causes, RecalculationStatus.PENDING, 0, now, 0, null,` → `activation.causes, RecalculationStatus.PENDING, 1, now, 0, null,` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `auditRejection(rejection.activation, rejection.failure)` entfällt | `RuleActivationWorkTest`: Ladeabweisung haelt den Auftrag an und die anderen Mandanten arbeiten weiter |
| `RuleActivationWork` | `if (failure.code != ErrorCode.PERSISTENCE_UNAVAILABLE) throw failure` → `throw failure` | `RuleActivationWorkTest`: Ladeabweisung haelt den Auftrag an und die anderen Mandanten arbeiten weiter |
| `RuleActivationWork` | `if (groupSize < 1)` → `if (groupSize < 0)` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `if (groupSize < 1)` → `if (groupSize < 2)` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |
| `RuleActivationWork` | `activation.causes, RecalculationStatus.PENDING` → `io.github.pt9912.openiam.blf.api.CauseSet.of(activation.causes.origins, activation.causes.actors.take(1).toSet()), RecalculationStatus.PENDING` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `RecalculationStatus.PENDING, 0, now, 0, null,` → `RecalculationStatus.PENDING, 0, now, 1, now,` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `RecalculationStatus.PENDING, 0, now, 0, null,` → `RecalculationStatus.COMPLETED, 0, now, 0, null,` | `RuleActivationWorkTest`: Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort |
| `RuleActivationWork` | `if (!jobs.updateActivation(tx, tenantId, next, activation.version))` → `if (!jobs.updateActivation(tx, tenantId, next, activation.version + 1))` | `RuleActivationWorkTest`: Volle letzte Gruppen und getrennte Staende enden am richtigen Rand · Aktivierungsarbeit setzt mit gespeichertem Cursor und gepinntem Stand fort · Ladeabweisung haelt den Auftrag an und die anderen Mandanten arbeiten weiter |
| `RuleActivationWork` | `unknownIsError && (tenant == null \|\| tenant.state == TenantState.DELETED)` → `unknownIsError && tenant == null` | `RuleActivationWorkTest`: Aktivierungsarbeit prueft Initialisierung Geltungsraum und Mandant |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-335](../done/slice-335-neuberechnung-der-engine-belegen.md) liegt in `done/`.
Kein anderer Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert
(slice-289, slice-290, slice-304), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün und die Untergrenze entspricht der Sperrklinke.
Die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Messung liegt über dem Wellenziel. Ob sie eine höhere Untergrenze trägt, entscheidet der Closure-Lauf.
  **Ausgang: entfallen.** Die zusammengeführte Messung hält 92,5 %. Die höhere Untergrenze von 90 % steht in
  `SPEC-539` und der Gate-Konfiguration, siehe §7.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation. **Ausgang: eingetreten.** Die Restmeldung bei voller letzter
  Claim-Gruppe und das Leerlaufintervall unter einer Millisekunde trägt
  [slice-454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) mit je einer DoD-Zeile.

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

- **Lieferung:** 20 Unit-Fälle in `blf-engine` und `blf-testing` belegen die Ausführung und
  Aktivierung, die Übergabe der Urheber sowie die Mandantenbindung des Regelstand-Caches. Sie bestanden im
  Abschlusslauf des Implementers auf JDK 21 und 25. Die Verifikation gleicht die 84 unterschiedlichen
  Mutationsproben mit ihren Testfehlern ab und belegt die neun Nachläufe zur korrigierten Testkit-Fixture.
- **Unabhängige Prüfung:** [Review](../../../reviews/2026-12-14-slice-346-review.md) (`066f6958b`),
  [Nachschau](../../../reviews/2026-12-14-slice-346-review-nachschau.md) (`331dfb1d9`) und
  [Verifikation](../../../reviews/2026-12-14-slice-346-verifikation.md) (`d7a5b5fd3`, importiert zusammen in
  `fd132c602`). F-1 bis F-8 sind einschließlich N-1 (kanonische Snapshot-Version in gespeicherten Testdaten)
  und N-2 (Tag zur vollständigen Urheberweitergabe nach `SPEC-402` Nr. 3) geschlossen. Der geprüfte Tree
  von `6592dc8f2` ist identisch mit `3db0ff764` im zusammengeführten Verlauf.
- **Schnittbeleg:** `git diff --stat 379a62be7 fd132c602` zeigt 43 Dateien zwischen dem letzten Hauptzweigstand
  vor der Zusammenführung und dem Lieferstand mit importierten Reports. Der Diff enthält sechs Unit-Testklassen
  und die Testkit-Fixture, Plan und Berichte, Matrix, Bauanleitung, Sensorindex und Test-Sensor, Laufstempel sowie
  `SPEC-539` mit Historie und die zugehörige Coverage-Konfiguration. Der Implementer-Diff vom Startstand
  `1c42bd929` bis `6592dc8f2` mit 41 Dateien steht in der Verifikation. Die Closure ergänzt Plan und Register.
- **Zusammengeführte Läufe:** `make spec-abdeckung` und `make coverage-check` endeten auf `84d1fd238` mit Exit 0.
  Die Matrix meldet 0 Formbefunde, die Abdeckung 22 Module PASS. `blf-engine` erreicht 2.961 von 3.201 Zeilen
  (92,5 %) und 2.039 von 2.584 Zweigen (78,9 %). Die Untergrenze beträgt 90 %, das Gate meldet für das Modul
  keine weitere Anhebung. Matrix und erneuerte Unit-Stempel liegen in `5e95ba337`. `make contract-test integration-test`
  endete auf `5e95ba337` mit Exit 0 (558 Vertragsfälle und fünf Integrations- und Generator-Einheiten PASS).
  Der Archivtest lief als Stichprobe. Keycloak lief erneut, sein Stempel liegt in `5582c31e9`.
- **E2E (V-1):** Die DoD nennt den Auslöser und den Laufstand nach
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md). Der Diff berührt keinen
  Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die Slice-Closure braucht daher keinen E2E-Lauf.
- **Validator:** n/a. Der Slice liefert interne Unit-Nachweise und die Abdeckungsuntergrenze.
- **Steering-Loop-Eintrag (geschärfte Regel):** Test-Fixtures für bereits festgeschriebene Arbeit müssen die
  Invarianten des schreibenden Pfads tragen. Die Aktivierungsfälle erzeugen deshalb fachlich verschiedene
  Paketstände, speichern kanonisch abgeleitete Typversionen und verwenden installationsweit eindeutige
  Objektkennungen. Das Orakel liest die gespeicherten Vor- und Nachzustände. Beim Worker prüfen die
  Gegenproben beide Seiten der zugesagten Grenze: einen zusätzlichen Faden ebenso wie einen fehlenden Faden
  sowie die konfigurierte Dauer ebenso wie das Ausbleiben der Pause. Die Wellen-Closure liest die Registerbelege.
- **Beobachtungs-Register:**
  [Herstellbarkeit des Aufbaus](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-346.md)
  · [Gegenproben für Faden und Wartezeit](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-346.md)
  · [Kommentar und Orakel](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-346.md)
  · [Stellenbindung der Tags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-346.md)
  · [E2E-DoD und Auslöser](../observations/BEO-ALL/dod-verlangt-mehr-als-die-spezifikation/evidence/slice-346.md).
- **Folge-Slice:** [slice-454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) in
  [wave-004-kern](../wave-004-kern.md) trägt beide Produktbefunde. `SPEC-486` Nr. 1 erwartet bei genau zwei
  abgeschlossenen Aufträgen mit Übernahmegrenze 2 `WorkResult(2, false)`, beobachtet ist `WorkResult(2, true)`.
  `SPEC-512` verlangt eine positive Wartezeit, beobachtet ist die Rundung von 999.999 ns auf 0 ms.
- **Risiken aus §6:** Die Entscheidung zur Untergrenze ist mit 90 % erledigt. Die Produktabweichungen sind
  eingetreten und tragen denselben Folgeslice.
- **Gate-Beleg auf `main`.** `make gates -j2` endete auf `a3c328c1c` mit Exit 0. `make stempel-check` bestätigte
  gültige Integrations- und Generatorstempel. Die Zeilenabdeckung von `blf-engine` beträgt 92,5 % bei 90 % Untergrenze.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slice und Register.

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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; `BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — ein Double mit
Faden endet im Fall; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
