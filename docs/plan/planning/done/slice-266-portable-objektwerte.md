# Slice slice-266: Portable Objektwerte nach registriertem Datentyp

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

**Berührte Spec-Stellen:** `SPEC-001` · `SPEC-253 Nr. 5` · `SPEC-254` · `SPEC-255 Nr. 1` ·
`SPEC-364 Nr. 3` · `SPEC-382 Nr. 1 h)` · `SPEC-386 Nr. 9` · `SPEC-388` · `SPEC-403` · `SPEC-405` ·
`SPEC-440 Nr. 1 und 2` ·
`SPEC-441 Nr. 4` · `SPEC-443 Nr. 3` · `SPEC-450 Nr. 2` · `SPEC-452 Nr. 2` · `SPEC-456` ·
`SPEC-465 Nr. 3` · `SPEC-532`.

**Verantwortlich:** Codex (Zweig slice-266).

**Autor:** Codex (Architect und Planungsentwurf). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Objekt trägt an den öffentlichen Objektgrenzen den vollständigen portablen Wert seines
registrierten Attributtyps und der vorhandene Objekt-Portpfad belegt den Wert und seine Validierung.

Die Registry-Abbildung für PostgreSQL, Live-/Historienwerte, native Suche, Formen und Löschgrenzen trägt
[slice-257](../in-progress/slice-257-objekt-und-relationsspeicher-am-abgeleiteten-schema.md). Slice 181 trägt die
allgemeinen Objekt- und Relationspfade. Der vorhandene Objekteingang nutzt in diesem Slice die vollständigen
`propertyDefinitions`. Die Träger für die Regelsprache, für berechnete Werte und für den Transport stehen in §3.
Der skalare Zielvertrag und seine mehrwertige Differenzform folgen SPEC-364 und SPEC-450.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die öffentliche Objektwertform umfasst DECIMAL, DATE, DATETIME, ENUM und beide LIST-Elementtypen nach
      SPEC-001 und SPEC-254. Vorhandene Skalare und Schutzformen bleiben verwendbar. Die Signaturen der
      skalaren Zielwerte und der Recordspeicherwerte behalten ihre Bedeutung.
- [x] Vertragstests am vorhandenen Objekt-Port belegen Snapshotprüfung, neues und bestehendes Werteverhalten
      sowie Digest-Replay. Verbrauchertests belegen `ValidationRequest`, `ObjectStore.pageByValue` und die
      skalare Korrelationsgrenze mit den in §3 genannten Orakeln.
- [x] Der Signaturstand und seine Prüfung erfassen die betroffenen Ports. Der Vergleich dokumentiert
      Kotlin-/Java-Nutzbarkeit, den auslösbaren Versionsentscheid und gegebenenfalls Bump und Migrationsnotiz.

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update für den öffentlichen Objektwertvertrag.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. Ein neuer Beleg liegt in `evidence/` des
      zugehörigen Eintrags. §7 nennt den Beleg oder hält fest, dass keine Beobachtung angefallen ist.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die Wellen-Closure prüft die drei Paarungen aus Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` und `blf-api` | update | portable Objektwertform gemäß Snapshot und explizite Beziehung zur skalaren Zielform |
| `ObjectComponent`, `ValidationRequest`, `ObjectStore` und Wertkodierung | update | vollständiger Snapshot am vorhandenen Eingang, typisierte Übergabe und ein gemeinsamer Zeitwert |
| `DesiredStateRecorder`, öffentliche Port-Signaturen, Testkit und Anwenderdokumentation | update | kompatible Korrelation, unveränderte Schutzgrenzen und prüfbarer Objektwertvertrag |

`ObjectValue` hält die bisherigen Objektwerte von `TypedValue` sowie die zusätzlichen Objektvarianten.
Der ENUM-Wert bleibt der im Snapshot deklarierte Konstantenname. UUID behält die kanonische Textform des
bestehenden Objektvertrags. Eine Liste von Texten bzw. Ganzzahlen trägt den deklarierten Elementtyp.
`ObjectComponent` prüft `properties` gegen `propertyDefinitions`. Der Objekteingang kürzt `DATETIME`
nach SPEC-001 und SPEC-443 Nr. 3 einheitlich auf Mikrosekunden für Vergleiche, Digest, Portwerte und Rückgabe.
Slice 257 prüft dieselbe Auflösung in PostgreSQL für Live-Wert, Historie und Suche.

**Orakel in diesem Slice**

- `ObjectComponentTest` treibt den vorhandenen `ObjectCommandPort` und `ObjectQueryPort` mit einem registrierten
  Fixture-Typ und dem angepassten `InMemoryObjects`. Fälle belegen Anlegen, Ändern und Lesen der Wertarten,
  leere Liste gegenüber Entfernen, falsche Listenart und fremden Enum-Namen mit unverändertem Stand.
  Der vorherige Befehlsinhalt ergibt dieselbe Digest-Bytefolge. Zwei Zeitpunkte im selben UTC-Mikrosekundenintervall
  ergeben beim identischen Befehl denselben Digest und denselben Rücklesewert. Eine weitere Mikrosekunde ändert
  den Digest. Eine identische Wiederholung mit `[a,b]` liefert das vorherige Ergebnis. Die Liste `[b,a]` mit
  derselben Command-ID ergibt `COMMAND_ID_CONFLICT` und lässt das Objekt unverändert.
  Eine aufzeichnende Policy sieht neue ungeschützte Objektwerte in `Resource.proposed` bei Anlage und Replay.
  Vorgeschlagene pseudonymisierte Attribute erscheinen allein in `proposedProtected` (SPEC-382 Nr. 1 h)).
  Im vorhandenen Regellauf führt eine tatsächlich ausgewertete native Wertart zur Abweisung, bis der
  zugeordnete Laufzeitpfad die Wertart unterstützt.
- Das Fallpaar für `ValidationRequest.properties` (SPEC-456) übergibt gültige und typfremde Objektwerte an
  dieselbe reine Snapshot-Prüfung wie `ObjectComponent`. Der bestehende Laufzeit-Port wird als Signatur geprüft.
  Die produktive Bindung von `BusinessLogicRuntime.validate` trägt `wave-004-kern`. Der Adapter-Vertragstest für
  `ObjectStore.pageByValue` (SPEC-441 Nr. 4) hält verschiedene Dezimal-, Datums- und Zeitwerte im Speicher,
  prüft Gleichheit, Nichttreffer und `after`. LIST bleibt nach SPEC-254 außerhalb der Gleichheitssuche.
  Der PostgreSQL-Nachweis gehört zu Slice 257. Die Bindung von `BusinessLogicRuntime.findByAttribute`
  einschließlich typisierter `AttributeQuery` und der bestehenden Schutzpfade folgt in `wave-004-kern`
  (SPEC-025, SPEC-238 Nr. 3).
- Die feste Bindung in `Basiskomposition` prüft das Quellattribut der Korrelation im registrierten Snapshot.
  Eine inkompatible feste Bindung ergibt `CONNECTOR_CONFIGURATION_INVALID` mit Feldpfad und ohne Quellwert.
  `DesiredStateRecorder` übernimmt einen kompatiblen Wert unverändert und behandelt einen vorhandenen
  inkompatiblen Wert als eigenen Fehlerfall der festen Bindung. Abwesenheit und Unbestimmtheit folgen
  SPEC-450 Nr. 2 a2). `SollzustandTest` hält kompatible, fehlende und inkompatible Werte auseinander und
  belegt, dass die feste Bindung bei inkompatiblem Wert keinen Auftrag schreibt. Der skalare
  `TargetObject.matchValue` bleibt prüfbar. Ein Outbox-Fall in `ObjectComponentTest` belegt, dass
  `ObjectChanged.v2` die neuen Werte nicht ausgibt (SPEC-465 Nr. 3).

**Anschlussstellen**

- `wave-004-kern` bindet `BusinessLogicRuntime.validate` an die gemeinsame Snapshot-Prüfung und trägt vor der ersten
  Berechnung mit erweiterten Werten die Prüfung und Auswertung in `RuleChecker` und `Evaluator`. Das umfasst
  Objektwerte aus `EvaluationRequest.change`, die Typkenntnis der Abhängigkeitsanalyse
  (SPEC-456, `DependencyRequest` ) und den berechneten Objektpfad in `ObjectComponent` und
  `RecalculationPreparation` .
  Dazu gehören `PreviewValues` (SPEC-388),
  `UndeterminedPreview` (SPEC-403), `RecalculationBlock.baseline` (SPEC-386 Nr. 9) und deren PostgreSQL-Codec
  in `PostgresRecalculationData`. Das Replay-Orakel im PostgreSQL-Durchstich liest Bestandswerte und einen neuen
  bestimmten Baseline-Wert. In dieser Welle wird auch `schemaVersion` im Ereignis aus `slice-145` gebunden.
- `slice-247` in `wave-005-iam` belegt die Abweisung inkompatibler Korrelationsabbildungen beim Vorlegen und
  Freigeben
  (`CONNECTOR_CONFIGURATION_INVALID` mit Feldpfad), den dauerhaft abgewiesenen Anlage- bzw. Änderungsauftrag
  mit wirksamer Alt-Abbildung (`MAPPING_VIOLATION`) und den weiter möglichen Entzug (SPEC-137 Nr. 11).
- `wave-006-adapter` bindet die REST-Objektwerte und Vorschauen vor der ersten Freigabe der Endpunkte an
  die gültige Typversion (SPEC-017, SPEC-018, SPEC-215, SPEC-253 Nr. 5, SPEC-405). Die REST-Probe prüft
  typgerechtes JSON mit Array für LIST und den Inhalt einer Vorschau mit einem neuen Werttyp.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 059 liefert seine physische RecordStore-Wertgrundlage auf
`main`. Die technische Objektwert-Präzisierung ist geprüft und der Vergleichsstand der öffentlichen
Signaturen benannt.

- `in-progress` → `next`: Ein für den Nachweis nötiger Verbraucher verlangt eine eigenständige
  Erweiterung der Regelsprache oder der Objektanwendungsfälle.
- `in-progress` → `open`: Eine festgestellte Inkompatibilität mit einem veröffentlichten Port
  braucht den Versionsentscheid nach SPEC-079.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Objektwert- und Kompatibilitätsorakel, der unabhängige Review und der Nachweis auf `main` liegen
vor. Slice 257 nennt diesen Stand als Voraussetzung für die produktive Adapterbindung.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein gemeinsamer Typ zieht Listen in den skalaren Zielvertrag oder RecordStore-Werte in die
  Objektpopulation. Signaturvergleich und Fall mit falscher Wertfamilie halten die Grenze.
  **Ausgang:** entfallen. Die Signaturen halten den RecordStore und die skalare Zielkorrelation getrennt.
- Eine neue Kodierung ändert einen vorhandenen Command-Digest. Der Fall mit einem bestehenden
  Befehlsinhalt beobachtet die bisherige Bytefolge. **Ausgang:** eingetreten für neue Wertformen im Review.
  Bestehende Digests und getrennte Typfamilien sind durch Gegenproben belegt.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der Objektport führt die portablen Wertfamilien über Snapshotprüfung,
  Objektsicht und Replay. Die bestehenden Byteformen für skalare Werte und MACs sind geprüft.
  Die Referenzkomposition hält die Zielkorrelation auf den unterstützten skalaren Formen.
  [Verifikation](../../../reviews/2026-12-08-slice-266-verifikation.md).
- **Was ging anders als geplant:** Die Nachschau hat Typkollisionen bei leeren Listen und Datumswerten,
  die Summe expandierter Dezimalwerte und einzelne Surrogate im Replay erkannt. Getrennte
  Gegenproben halten die Fehlerzuordnungen und Grenzen fest.
- **Steering-Loop-Eintrag:** Digest-Proben unterscheiden Wertart, Reihenfolge und Unicode-Form und
  beobachten zugleich, dass ein Konflikt keine erneute Policy-Frage auslöst.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall`, mit dem reproduzierbaren
  Textlisten-Replay-Konflikt.
- **Folge-Slice:** [slice-257](../in-progress/slice-257-objekt-und-relationsspeicher-am-abgeleiteten-schema.md)
  bindet den PostgreSQL-Objektspeicher produktiv an das abgeleitete Registry-Schema.
- **Risiken aus §6:** Beide mit Signaturvergleich, bestehenden Replay-Digests und gezielten
  Gegenproben geprüft.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Default-Sub-Area `*` des Repos trägt den Vertrag.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft die
unabhängigen Wert- und Digest-Orakel.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
