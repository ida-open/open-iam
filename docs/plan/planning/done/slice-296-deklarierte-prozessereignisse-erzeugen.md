# Slice slice-296: Deklarierte Ereignisse aus einem Prozess erzeugen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0006](../../adr/0006-transaktionale-outbox.md) · [ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-005` Nr. 4–6 · `SPEC-124` · `SPEC-214` · `SPEC-386` Nr. 6 und 8 ·
`SPEC-401` Nr. 4 a) (7) · `SPEC-402` Nr. 2, 3 und 7 e) · `SPEC-440` Nr. 6 h) · `SPEC-454` Nr. 3, 4 und 7 ·
`SPEC-457` Nr. 1 und 3 · `SPEC-462` Nr. 1, 2, 6–8 und Schritttabelle · `SPEC-465` ·
`SPEC-492` Nr. 3 a) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-296.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `EMIT_EVENT` erzeugt einen von der Anwendung deklarierten Ereignistyp im Commit des fälligen Prozessschritts.

**Abgrenzung**

- Der bestehende `EventWriter` und die Broker-Anbindung behalten ihre Verträge. Die neue Wirkung beginnt am
  deklarierten Schritt.
- `trigger` auf einen deklarierten Typ baut dieser Slice nicht: Slice 061 ist ohne ihn geschlossen, und der Auslöser
  wäre ein vierter Liefer-Punkt. Ihn trägt
  [slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)
  (T1 bis T10 und K1 bis K10), samt der Regel gegen Kreise (`SPEC-005` Nr. 5 d)).
- `trigger` auf die übrigen Framework-Ereignisse trägt
  [slice-738](../open/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md).
- Die übrigen Teilfälle von `POL-E2E-033` trägt
  [slice-737](../in-progress/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md):
  Fünf davon brauchen kein `EMIT_EVENT` ([Plan-Review](../../../reviews/2026-12-24-slice-296-plan-review.md), A-5).
  Hier bleibt P3, der Teilfall über `EMIT_EVENT`.
- Das Vormerken wartender Instanzen nach dem Commit (`SPEC-492` Nr. 3 a)) baut
  [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md).
  Dieser Slice ändert weder das Vormerken noch den Vergleich der eigenen Instanz; seine Zellen W1, W3, P3 und die Reste
  von E13 und R1 warten darauf, und er schließt erst danach.
- Die Registrierung und Ausführung von Activities folgen ihrem eigenen Plan. Die Ablaufverträge aus
  [Slice 278](../done/slice-278-produktive-prozessports-anbinden.md)
  und die Deklarationsbindung aus
  [Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
  werden wiederverwendet.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Paketübergabe und Aktivierung lassen `EMIT_EVENT` für einen von der Komposition deklarierten Typ zu.
      Ein Framework- oder unbekannter Ereignistyp ergibt `PROCESS_DEFINITION_INVALID` am Schrittpfad.
      Doppelte Deklaration ergibt `EVENT_CONFIGURATION_INVALID` vor der Initialisierung (E2E-013).
- [x] Der fällige Schritt schreibt genau ein fachliches Ereignis und seinen Ausgang in derselben Transaktion.
      PostgreSQL belegt den Umschlag und Schlüssel aus SPEC-465, Objektversion bzw. 1 nach dem Löschen des Objekts,
      `definitionId`, `instanceId`, `typeId?`, Korrelation und Urheber in der persistenten Outbox-Zeile.
      Der Nutzinhalt enthält keine Attribute und keine auslösenden Personen.
- [x] Ausfall vor Commit, verlorene Bestätigung und doppelte Fortsetzung belegen Rollback bzw. genau eine
      festgeschriebene Ereigniswirkung. Lokaler Worker und `advance` benutzen dieselbe Schrittausführung.
      — Beleg zu den drei Liefer-Punkten: Zellen in §3 und Verifikation mit Nachtrag, siehe §7.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] **E2E-Szenario:** P3, der Teilfall „über `EMIT_EVENT`“ von `POL-E2E-033`, läuft in `make e2e-embedded` und wird
      unter seiner Mutation rot; sein `@spec`-Tag nennt die Kennung. Die übrigen Teilfälle trägt slice-737 (§1).
- [x] `make gates` grün. — Exit 0 auf `2ea2ea2e3` und auf `main` nach dem Merge (`5331c5129`).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### Abgleich mit dem heutigen Stand (2026-12-24, Basis `4ce502cbe`)

| Befund am Code | Folge für diesen Slice |
|---|---|
| `RulePackageReader` weist `EMIT_EVENT` ab; `Step` kennt die Schrittart nicht | neue Schrittart und jede erschöpfende Verzweigung über `Step` |
| Die Komposition hat keinen Eingang für eigene Ereignistypen; `PROZESS_DEKLARATIONEN` ist eine Konstante, die Regelstände, Prozesskern, Brokereingang und Freigabewerkzeug lesen | Eingang vor `initialize`, Formprüfung, dieselbe Menge an allen vier Stellen |
| `ProcessKernel` bindet keinen `EventWriter` und kein Lesen der Objektversion | beide Verträge bestehen in `blf-api` (`EventWriter.append`, `ObjectStoreReads.typeOf` und `find`); kein neuer Portvertrag, die Rückführung aus §4 greift nicht |
| `EventWriter.append` ruft ohne Broker `ProcessStarter` in derselben Transaktion; der merkt dabei auch wartende Instanzen vor, auch die eigene. `applyStep` vergleicht danach mit `lockUnchanged` den ganzen Stand der eigenen Instanz | wartet die eigene Instanz später auf den erzeugten Typ, endet jeder Versuch mit `CONFLICT`; derselbe Ausgang ist für `APPLY_COMMAND` im [Plan-Review](../../../reviews/2026-12-24-slice-296-plan-review.md) rot gesehen. Der Code weicht hier von `SPEC-492` Nr. 3 a) ab: Vormerken gehört in `EVENT_PROCESSING` nach dem Commit, [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md). Dieser Slice ändert es nicht |
| `ProcessStandwahl.revocation` sucht den nächsten Befehl allein über `ApplyCommand` | die Suche endet auch an einem noch nicht ausgeführten `EMIT_EVENT` (V1 bis V3) |
| `trigger` auf einen deklarierten Typ weist der Reader ab, und `EventTrigger` nennt für ihn kein Objekt. Slice 061 und Slice 566 sind geschlossen, ohne ihn zu liefern | abgetrennt, Zellen T1 bis T10 und K1 bis K10: [slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md); die übrigen Framework-Ereignisse: [slice-738](../open/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) |

### Reihenfolge im Schritt

1. Wie bisher: Rechtezähler geteilt, Mandant, Lease, Paketsperre, Abbruchprüfung.
2. Objekttyp und Version des Objekts der Instanz ohne Sperre lesen; `aggregateVersion` ordnet deklarierte Typen nicht
   (`SPEC-465` Nr. 5), und die Lesung ist eine technische ohne Urheber (`SPEC-402` Nr. 7 e)).
3. Urheber bilden: `causes` der Instanz vereinigt mit den Mengen der Regelresultate jedes `BRANCH` auf dem Weg.
4. `EventWriter.append`. Ein deklarierter Typ löst noch keine Definition aus. Es steht vor Schritt 5, weil die Anlage
   einer Instanz die Korrelation vor der eigenen Instanz sperrt (`SPEC-462` Nr. 6 d)).
5. Eigene Instanz sperren und wie bisher ganz vergleichen.
6. Schrittausgang per Compare-and-Set. Verliert er, rollt die Transaktion das Ereignis mit zurück.

### Satztabelle

| Satz | Zelle |
|---|---|
| `SPEC-005` Nr. 5: Menge aus Ereignissen der gebundenen Module und vor `initialize` deklarierten Typen | D6, D7 |
| `SPEC-005` Nr. 5 a): Form, eindeutig, kein Ereignis des Frameworks, sonst `EVENT_CONFIGURATION_INVALID` | D5, D6 |
| `SPEC-005` Nr. 5 b): `EMIT_EVENT` allein deklarierte Typen | D1, D2, D8 |
| `SPEC-005` Nr. 5 b): `WAIT_FOR_EVENT` nennt Typen der Menge | D8, W1 |
| `SPEC-005` Nr. 5 b): `trigger` nennt Typen der Menge | T1, T2 ([slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)) |
| `SPEC-005` Nr. 5 c): alle Prozesse führen dieselbe Menge; kein Vergleich | D9; der Vergleich ist ausdrücklich nicht zugesagt |
| `SPEC-005` Nr. 4 b) und c): abgebrochene Instanz führt keinen Schritt aus | R8 |
| `SPEC-005` Nr. 6: Wirkbeginn gegen `occurredAt` der Outbox-Zeile | T5 ([slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)); für wartende Instanzen Bestand, die Wartelogik hängt nicht am Typ |
| `SPEC-462`, Schritttabelle: `EMIT_EVENT` mit `eventType`, `next` | D1, D3 |
| `SPEC-462` Nr. 1: Sprung allein nach hinten, ohne `next` der nächste Schritt, danach `END` | D3, E8 |
| `SPEC-462` Nr. 1 a): kein `CREATE_OBJECT` im Rückkehrbereich eines `BRANCH`, auch hinter anderen Schritten | D10 |
| `SPEC-462` Nr. 1: Wegwechsel kann einen Teil des Wegs erneut erreichen | E10 |
| `SPEC-462` Nr. 2 a) und b): `typeId` bei deklarierten Ereignissen, feststehender Typ | T1 bis T4 ([slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)) |
| `SPEC-462` Nr. 6: Ereignisse der Instanz tragen ihre `correlationId` weiter | E1, W1 |
| `SPEC-462` Nr. 6: zählt nicht vor `triggerOccurredAt`; das auslösende zählt nicht | Bestand; die Wartelogik hängt nicht am Typ |
| `SPEC-462` Nr. 6 a) und b): Vormerken an jeder laufenden Instanz, jedes erfüllt höchstens einen Schritt | W1, W3; Verbrauch und Frist: Bestand |
| `SPEC-462` Nr. 6 c): Festhalten vor der Instanz | [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) (I1, I3) |
| `SPEC-462` Nr. 6 d): Korrelation vor jeder Prozessinstanz | Schritt 4 vor Schritt 5 der Reihenfolge; Gleichlauf mit dem Vormerken: [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) (I8) |
| `SPEC-492` Nr. 3 a): wartende Instanzen nach dem Commit | [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md); W1, W3, P3 warten darauf |
| `SPEC-462` Nr. 7 mit `SPEC-214`, `SPEC-166`: Versuche, Backoff, Frist je Schritt | R1, R6 |
| `SPEC-462` Nr. 8: Verstoß ergibt `PROCESS_DEFINITION_INVALID` mit Fehlerpfad | D2, D3, D8 |
| `SPEC-457` Nr. 1: für `EMIT_EVENT` ruft niemand `StepEvaluation` | E11, R10 |
| `SPEC-457` Nr. 3: Prüfung gegen `ProcessDeclarations`, ohne Teilnehmer allein Struktur | D2, D4 |
| `SPEC-465` Nr. 1: Umschlag | E1, E14 |
| `SPEC-465` Nr. 3: keine Werte, Formen, Namen, Begründungen, Urheber | E6 |
| `SPEC-465` Nr. 4, Zeile deklarierter Typ: Objekt und Version beim Schritt, ohne Objekt `instanceId`, ohne bestehendes 1, Nutzinhalt, Schlüssel | E1 bis E5 |
| `SPEC-465` Nr. 4, Spalte Objekt der Zeile deklarierter Typ | T4, T8 ([slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)) |
| `SPEC-465` Nr. 5: `eventId` je Ereignis eindeutig, bei erneuter Zustellung gleich | E8, W8 |
| `SPEC-440` Nr. 6 h): Anhängen allein über `EventWriter`, ohne Adapter mit `ProcessStarter` | E12, W1, W8 |
| `SPEC-124`, `SPEC-386` Nr. 8 c), `SPEC-402` Nr. 2 und Nr. 3: Ereignis trägt die `causes` der Instanz weiter | E7, P3 |
| `SPEC-402` Nr. 7 e): Vereinigung mit den Regelresultaten jedes `BRANCH` auf dem Weg | E7, E15 |
| `SPEC-386` Nr. 6: Sperrfolge | Reihenfolge im Schritt; Gleichlauf: [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) (I8) |
| `SPEC-454` Nr. 3 a): gesperrter Mandant wartet | R7 |
| `SPEC-454` Nr. 3 c): Versuch vor dem Schritt, Ausgang allein mit gültiger Lease | R1, R4 |
| `SPEC-454` Nr. 11: abgelaufene Lease des letzten Versuchs | R10 |
| `SPEC-454` Nr. 4 und Nr. 7: lokaler Worker und `advance` | R4 (b), R6 am Weg `advance`; beide rufen dieselbe Funktion |
| `SPEC-401` Nr. 4 a) (7): nächster Befehl zählt nicht hinter `EMIT_EVENT` | V1 bis V3, V5 |
| `SPEC-401` Nr. 4 a) (5), Entzug im Zweifel | Z13 in [slice-648](../open/slice-648-entzug-im-zweifel.md) |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary (Absturz) | R1 bis R4, R9 |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative (unbekannter Ereignistyp) | D2, D8 |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative (Inhalt der Ereignisse) | E6; Scanner über alle Typen und Broker: `REG-E2E-011` in [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) |
| `E2E-013`: `EMIT_EVENT` mit Framework-Typ, unbekannter Typ, doppelte Deklaration | D6, D8; `INVOKE_ACTIVITY` in [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) |
| `POL-E2E-033` | P3; die übrigen Teilfälle [slice-737](../in-progress/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md) |

### Zellen

Klassen: D Deklaration und Paket, E Ereignis, R Wiederanlauf, W Warten, V Entzug, P `POL-E2E-033`. Nicht vergebene
Nummern gehören zu Zellen, die das Plan-Review entfallen ließ oder abtrennte. W1, W3, P3 und die
Teile „wartende Instanz“ in E13 und „keine Vormerkung“ in R1 setzen den Hauptcode von slice-735 voraus und entstanden
nach dessen Einmischen.
„E2E“ läuft in `make e2e-embedded`, „Unit“ in `make test`.

| Zelle | Lage | Erwartung (Stelle) | Teststufe | Rote Mutation |
|---|---|---|---|---|
| D1 | `EMIT_EVENT` mit deklariertem Typ, mit und ohne `next`, als erster und letzter Schritt | gelesen; kanonische Form trägt `eventType` (`SPEC-462`) | Unit | Schrittart bleibt in der Menge der nicht unterstützten |
| D2 | `eventType` ist `ObjectChanged.v2`, ein gebundener Framework-Typ, ein unbekannter | je `PROCESS_DEFINITION_INVALID` an `steps[i].eventType` (`SPEC-005` Nr. 5 b)) | Unit | Prüfung ohne `declared`: der Framework-Typ geht durch |
| D3 | `eventType` fehlt oder leer; fremdes Feld `payload`, `change`; `next` auf sich, nach vorn, unbekannt | je `PROCESS_DEFINITION_INVALID` mit Pfad (`SPEC-462` Nr. 1 und 8) | Unit | je Feld bzw. Sprung: Prüfung entfällt |
| D4 | Übergabe ohne Teilnehmer | Struktur geprüft, Typ nicht (`SPEC-457` Nr. 3) | Unit | fehlende Deklarationen gelten als leere Menge |
| D5 | Namen an der Grenze: `A.v1`, `Abc1.v10` zulässig; leer, ohne `.v`, ohne Zahl, führende Null, Umlaut, nicht-ASCII-Ziffer, Unterstrich, Leerraum, Zeilenende, zweites `.v` unzulässig | `EVENT_CONFIGURATION_INVALID` für die unzulässigen (`SPEC-005` Nr. 5 a)) | Unit | Muster sucht statt ganz zu vergleichen |
| D6 | derselbe Typ zweimal; Name eines gebundenen und eines nicht gebundenen Framework-Ereignisses | `EVENT_CONFIGURATION_INVALID` beim Bau der Komposition, vor der ersten Verbindung (`E2E-013`) | Unit | Menge statt Liste verschluckt das Doppel; Vergleich allein mit gebundenen Modulen |
| D7 | ein deklarierter Typ in der Komposition | Katalog, Regelstände, Prozesskern, Brokereingang und Freigabewerkzeug führen ihn als `declared` | Unit für den Prozesskern, E2E für die übrigen Stellen | je Stelle: sie liest weiter die Konstante |
| D8 | Paket mit `EMIT_EVENT` auf Framework-Typ, mit `WAIT_FOR_EVENT` und `EMIT_EVENT` auf unbekannten Typ, übergeben und aktivieren | `PROCESS_DEFINITION_INVALID` mit Fehlerpfad; die aktive Definition bleibt (`E2E-013`) | E2E | Prüfung bei der Aktivierung entfällt |
| D9 | aktiver Stand mit `EMIT_EVENT`, Neustart ohne die Deklaration, danach mit ihr | Die Übernahme scheitert mit `RULE_SNAPSHOT_UNAVAILABLE`; Instanz und `stepAttempts` unverändert, kein Ereignis. Mit der Deklaration läuft die Instanz weiter | Unit | Laden ohne Prüfung gegen die Deklarationen |
| D10 | `CREATE_OBJECT` hinter `EMIT_EVENT` am Ziel eines `BRANCH`, je mit `next` und mit impliziter Folge; Anlage vor dem `BRANCH` | je `PROCESS_DEFINITION_INVALID`; die Anlage davor bleibt zulässig (`SPEC-462` Nr. 1 a)) | Unit | die Suche endet an `EMIT_EVENT` |
| E1 | fälliger Schritt an einem Objekt, das nach dem Auslöser geändert wurde; Korrelation in Token-Form | genau eine Outbox-Zeile: Objekt, Version beim Schritt, Schlüssel gleich Objekt, `payload` genau `definitionId`, `instanceId`, `typeId`; `correlationId` der Instanz; Ausgang im selben Commit (`SPEC-465` Nr. 1 und 4) | Unit, E2E | Version des Auslösers statt der heutigen; Schlüssel ist `instanceId` |
| E2 | Objekt vor dem Schritt gelöscht, mit und ohne vom Auslöser festgelegten Typ | Objekt bleibt `aggregateId`, Version 1; `typeId` der festgelegte Typ, sonst fehlt es; der Schritt gelingt (`SPEC-465` Nr. 4) | Unit, E2E | letzte Version plus 1; Schritt scheitert |
| E3 | Instanz ohne Objekt | `aggregateId` und Schlüssel `instanceId`, Version 1, ohne `typeId`, kein `null` | Unit | `typeId` mit `null` |
| E4 | Auslöser `RelationChanged.v2`, mit und ohne `relationTypeId`, Objekt besteht bzw. ist gelöscht | Objekt ist die Quelle, `typeId` ihr Typ; gelöscht und ohne `relationTypeId` fehlt es | Unit | `typeId` allein aus dem Auslöser |
| E5 | Auslöser `RoleAssignmentChanged.v1` | Objekt ist die Identität, `typeId` `identity` | Unit | Objekt ist die Zuweisung |
| E6 | Objekt mit gewöhnlichem, `DETERMINISTIC`, `TOKENIZED` und geschütztem Attribut und synthetischen Personendaten; auslösende Person bekannt | Rumpf, Header und Schlüssel enthalten weder Wert noch Form noch Person; die Urheber stehen allein in `causes` der Zeile (`SPEC-465` Nr. 3) | E2E | Rumpf nimmt ein Attribut bzw. einen Urheber auf |
| E7 | Regel liest einen Stand von W, `BRANCH` führt zu `EMIT_EVENT`; je ohne `BRANCH`, mit `unknown`, nach verbrauchtem Ereignis von V | `causes` sind die der Instanz samt V, vereinigt mit W allein bei `BRANCH` auf dem Weg; `unknown` bleibt (`SPEC-402` Nr. 7 e)) | Unit | allein die `causes` der Instanz |
| E8 | zwei `EMIT_EVENT` nacheinander, desselben und verschiedener Typen, der zweite endet die Instanz | je Schritt ein Commit und eine Zeile, verschiedene `eventId`, danach `COMPLETED` | Unit, E2E | `eventId` aus Instanz und Typ; beide in einem Schritt |
| E9 | `EMIT_EVENT` in beiden Zielen eines `BRANCH` | allein das gewählte Ziel erzeugt | Unit | beide Ziele laufen |
| E10 | `ObjectChanged.v2`, Wegwechsel nach ausgeführtem `EMIT_EVENT`, das neue Ziel führt wieder über denselben Schritt | der erneut erreichte Schritt erzeugt ein weiteres Ereignis mit eigener `eventId` | Unit | Schritt gilt als erledigt; `eventId` wiederholt sich |
| E11 | jeder `EMIT_EVENT` | `StepEvaluation` wird nicht gerufen; die gebundene Objektlesung braucht keinen Schlüssel, auch bei gelöschtem Objekt und Ausfall der Schlüsselverwaltung | Unit | Schritt wertet das Objekt aus |
| E12 | Prozesskern mit deklariertem Typ ohne `EventWriter` bzw. ohne Objektlesung | `PORT_NOT_CONFIGURED` beim Bau; ohne deklarierten Typ gelingt er | Unit | Pflicht entfällt bzw. gilt immer |
| E13 | zwei Mandanten mit gleicher Korrelation, gleicher Definition und wartender Instanz in B | Zeile allein in A; die Instanz in B bleibt ohne Vormerkung | Unit, E2E | Suche der Instanzen ohne Mandant |
| E14 | der Schritt läuft 90 Sekunden nach dem Auslöser | `occurredAt` in Rumpf und Zeile ist der Zeitpunkt des Schritts (`SPEC-465` Nr. 1) | Unit | Zeitpunkt des Auslösers |
| E15 | zwei `EVALUATE_RULE` mit verschiedenen Urhebern und je einem `BRANCH` vor dem Ereignis | `causes` nennt die der Instanz und beider Regeln (`SPEC-402` Nr. 7 e)) | Unit | allein das erste bzw. allein das letzte `BRANCH` zählt |
| R1 | Fehler nach dem Anhängen, vor dem Commit; dann Wiederholung | keine Zeile, keine Vormerkung, Schritt unverändert, Versuch gezählt; danach genau eine Zeile | Unit, E2E | Anhängen in eigener Transaktion |
| R2 | Commit scheitert mit `CONFLICT` und mit `UNAVAILABLE` | nichts festgeschrieben; Wiederholung ergibt eine Zeile | Unit | Zeile vor dem Commit sichtbar |
| R3 | Commit gelingt, Bestätigung geht verloren (`OUTCOME_UNKNOWN`) | kein zweites Ereignis; die Instanz steht am nächsten Schritt | Unit | Wiederholung ohne Vergleich des Schritts |
| R4 | (a) Lease läuft während des Schritts ab, nicht neu vergeben; (b) neu vergeben, zwei Worker, zwei `advance` | (a) keine Zeile; (b) genau eine | Unit, E2E für (b) | (a) Ablauf nach dem Anhängen nicht geprüft; (b) Compare-and-Set ohne `leaseVersion` |
| R6 | dauerhafter Fehler: ohne `retryPolicy`, mit `maxAttempts` 1; Schritt über `stepTimeoutSeconds` | `FAILED` nach 8 bzw. 1 Versuch, Backoff dazwischen, keine Zeile (`SPEC-462` Nr. 7) | Unit | `retryPolicy` gilt für die Schrittart nicht |
| R7 | Mandant gesperrt, dann wieder aktiv | kein Ereignis, kein Versuch; danach genau eines (`SPEC-454` Nr. 3 a)) | Unit | Zustand des Mandanten nicht gelesen |
| R8 | Abbruch der Definition aktiviert, bevor der Schritt läuft | `ABORTED` mit Audit, keine Zeile (`SPEC-005` Nr. 4) | Unit | Abbruchprüfung nach dem Anhängen |
| R9 | Prozessende nach dem Commit des Schritts, Neustart der Komposition | Instanz läuft am nächsten Schritt weiter, eine Zeile | E2E | Schrittausgang in eigener Transaktion |
| R10 | Absturz im letzten Versuch eines `EMIT_EVENT` (`maxAttempts` 1 und 8), Lease abgelaufen; daneben eine zweite fällige Instanz | `FAILED` ohne Zeile, `StepEvaluation` nicht gerufen; die zweite Instanz läuft im selben Lauf weiter (`SPEC-457` Nr. 1, `SPEC-454` Nr. 11) | Unit | Leseprobe der Übernahme ohne Ausnahme für `EMIT_EVENT` |
| W1 | andere Instanz derselben Korrelation wartet auf den Typ, zwei wartende zugleich | jede läuft einmal weiter, ihre `causes` enthalten die des Ereignisses | Unit, E2E | deklarierte Typen lösen keine Vormerkung aus |
| W3 | eigene Instanz: `EMIT_EVENT` X, später `WAIT_FOR_EVENT` X | der Schritt gelingt beim ersten Versuch; X erfüllt den Warteschritt | Unit, E2E | Vormerken im Commit des Schreibers |
| W8 | mit Broker und Rolle `process`; Nachricht zweimal zugestellt | der Schritt hängt allein an; die Zustellung weckt die wartende Instanz einmal | E2E | Typ fehlt im Brokereingang |
| V1 | `EVALUATE_RULE`, Attribut allein durch die Änderung eines anderen Objekts unbestimmt, O führt zum Entzug hinter `EMIT_EVENT` (Folgelauf unten) | Versuch scheitert; weder Ereignis noch Entzug (`SPEC-401` Nr. 4 a) (7)) | Unit | Suche geht über `EMIT_EVENT` hinweg |
| V2 | wie V1 am Befehl | wie V1 | Unit | wie V1 |
| V3 | `EMIT_EVENT` ist schon ausgeführt, der Entzug folgt unmittelbar bzw. hinter einem Warteschritt | der Entzug wirkt | Unit | Suche endet an jedem `EMIT_EVENT` des Wegs |
| V5 | wie V3, `EMIT_EVENT` nennt mit `next` den Entzug, dazwischen steht eine Zuweisung, die mit `END` endet | der Entzug wirkt (`SPEC-401` Nr. 4 a) (7), `SPEC-462` Nr. 1) | Unit | `next` am Ereignis bei der Standwahl nicht beachtet |
| P3 | `POL-E2E-033`, Teilfall `EMIT_EVENT`; Modell ohne Erlaubnis für die Beziehung. Instanz A der begünstigten bzw. einer anderen Person erzeugt X; Instanz B, von einer unbeteiligten Person mit gleicher Korrelation ausgelöst, wartet auf X und legt die Beziehung an | für die andere besteht die Beziehung; für die begünstigte keine Änderung, Audit `REJECTED`, Instanz B `FAILED` | E2E | X ohne die Urheber von A |

**E13 an der wartenden Instanz:** Im Schritt hält die Mandantenbindung der Transaktion die Zeile in A. Die Mutation
„Suche der Instanzen ohne Mandant“ setzt deshalb in der Verarbeitung an: Sie übergibt die Zeile jedem Mandanten in
dessen Transaktion und wird an der wartenden Instanz in B rot.

**Eigenes Ereignis (W3):** Die Instanz wartet auf ein Ereignis, das sie selbst mit `EMIT_EVENT` erzeugt, unmittelbar
danach und hinter einem Zeitschritt.

**„Zwei Ereignisse in einem Schritt“** gibt es nach dem Vertrag nicht: Ein `EMIT_EVENT` nennt einen Typ und erzeugt ein
Ereignis. E8 hält die Folge zweier Schritte, W1 ein Ereignis, das in einem Commit zwei Instanzen weckt.

**Schleife:** Ein deklariertes Ereignis legt ohne Auslöser keine Instanz an, und jede Definition läuft allein nach
hinten. In diesem Schnitt entsteht durch `EMIT_EVENT` keine Schleife. Mit dem Auslöser verhindert sie die Regel gegen
Kreise (K1 bis K10 in slice-736).

### Abgetrennt

Der Auslöser auf deklarierte Typen gehört in
[slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md).
Bis dahin bleibt die Abweisung im Reader und ihre Grenze im KDoc.

### Entschiedene Fragen (2026-12-24)

- Ein selbst erzeugtes Ereignis erfüllt einen späteren Warteschritt derselben Instanz (W3).
- Ein nach einem Wegwechsel erneut erreichter `EMIT_EVENT` erzeugt ein weiteres Ereignis mit eigener `eventId` (E10).
- Ein deklarierter Name hat keine führende Null und allein ASCII-Zeichen; alle Namen des Frameworks sind vergeben, auch
  die nicht gebundener Module (`SPEC-005` Nr. 5 a); D5, D6).
- Nach dem Löschen des Objekts ist `typeId` der Typ, den der Auslöser festlegt (`SPEC-465` Nr. 4; E2, E4).

### Dateien

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` | update | Schrittart `EmitEvent`, Lesen, Sprünge, KDoc der Grenze |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt`, `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | erschöpfende Verzweigungen über `Step` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/`: neue Datei für den Schritt | neu | Inhalt, Version und Urheber des Ereignisses, Anhängen |
| ebenda `ProcessKernel.kt`, `ProcessClaimPlanner.kt`, `ProcessStandwahl.kt`, `ProcessPathWrite.kt`, `ProcessReadBinding.kt` | update | Bindung der Ports samt früherer Parameterform, Schrittausführung, Leseprobe der Übernahme, Ende der Suche, Verzweigungen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`: `DeklarierteEreignistypen.kt` | neu | Formprüfung, Doppel, Vergleich mit den Framework-Namen |
| ebenda `Basiskomposition.kt` | update | Parameter am Ende, Regelstände, Kern, Brokereingang, Bindung der Ports |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/EmitEventStepTest.kt` | neu | D1 bis D4 |
| `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/EmitEventCreationPathTest.kt` | neu | D10 |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/`: `StandwahlFixture.kt`, `ProcessUndeterminedAttributeTest.kt`, `ProcessWegwechselTest.kt` | update | V1 bis V3, V5, E10 |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/`: `ProcessEmitEventTest.kt`, `EmittedEventWaitingTest.kt`, `ProcessWorld.kt` | neu / update | D9, E, R, W in der Stufe Unit |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `DeklarierteEreignistypenTest.kt` | neu | D5 bis D7 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `ProzessEreignisDurchstichTest.kt`, `ProzessEreignisVorteilDurchstichTest.kt` (`POL-E2E-033`) samt `MutationRightsFixture.kt` und `MutationRightsModel.kt`, `ProzessBrokerDurchstichTest.kt`, `ProzessPseudonymDurchstichTest.kt` samt `CalculationGraphFixture.kt` und `ProzessPseudonymFixture.kt` | neu / update | E2E-Zellen zu D, E, R, W |
| `docs/user/komposition.md`, `docs/user/regelpakete.md` | update | Eingang der Deklaration, Namensregel, Entfernen einer Deklaration, ein Ereignis je Ausführung |
| `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `stempel/` | update | Beschreibung der neuen Fälle, Stempel aus den Läufen |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Reader-, Kern- und Schrittkörper |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

**Unverändert:** `blf-api` und damit `tools/repo/ports/signaturstand.txt`, Schemas und DDL.

**Gemeinsame Dateien:** `Basiskomposition.kt` mit
[slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md). Jener ändert die Startprüfung der
Ports und die Bindung der Policy-Quellen, dieser hängt einen Parameter an und ändert Regelstände, Kern und
Brokereingang. Berühren können sich das Ende der Parameterliste und der `init`-Block. Die Formprüfung liegt deshalb in
einer eigenen Datei; wer als Zweiter integriert, führt die beiden Stellen zusammen und fährt `BasiskompositionTest` neu.
`tools/repo/process-proof/soll.tsv` ändern auch slice-634 und slice-735 (§1). Wer als Zweiter integriert, bildet die
Sollform neu aus der Istform beider JDKs, statt die Zeilen von Hand zu mischen.

**Mutationen zu E14, E15 und V5:** Lauf am 2026-12-25 in einer Wegwerfkopie auf `a3fc4636f`, für V5 mit dem hier
berichtigten Fall. Der Grundlauf war grün, jede Mutation aus der Tabelle wurde an ihrem Fall rot. Im ersten Zuschnitt
von V5 führte die Zuweisung weiter zum Entzug, und die Mutation blieb grün; jetzt endet sie mit `END`.

### Bindung und Folgelauf

Die Deklarationen kommen über `ProcessDeclarations` des Prozess-Teilnehmers. Der Schritt verwendet den
gebundenen Stand und die Instanzursachen. Objektversion, Outbox-Append und erneute Prozessaufnahme folgen
der festgelegten Reihenfolge aus SPEC-386 Nr. 6 und der Korrelationssperre aus SPEC-462 Nr. 6. Für ein
ausgegebenes Ereignis trifft der Kern die Rollenwahl über die vorhandene Komposition.

- **Folgelauf zu V4 aus**
  [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md):
  O führt zum Entzug erst hinter `EMIT_EVENT`, und ein berechnetes Attribut wurde allein durch die Änderung eines
  anderen Objekts unbestimmt, je am `EVALUATE_RULE` und am Befehl. Erwartung nach `SPEC-401` Nr. 4 a) (7): Der Versuch
  scheitert; weder `EMIT_EVENT` noch der Entzug wirkt. Rote Mutation: Die Suche nach dem nächsten Befehl geht über
  `EMIT_EVENT` hinweg.

- **Planänderung 2026-12-25** (Implementer, nach der Verifikation): E14, E15 und V5 ergänzt (V-1 bis V-3). Die Tabelle
  „Dateien“ folgt dem Diff (V-5): `harness/README.md` ändert sich nicht. Dass deklarierte Typen noch keinen Prozess
  auslösen, steht nicht in der Anleitung, weil es ein Baustand ist; ihn trägt
  [slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md).
- **Planänderung 2026-12-25** (Implementer): Der Zweig slice-735 ist eingemischt; W1, W3, P3 und die Reste von E13 und
  R1 sind gebaut. Die Mutation zu E13 setzt in der Verarbeitung an (§3, Zellen).

- **Planänderung 2026-12-24** (Implementer, vor dem ersten Code): Abgleich mit dem heutigen Stand, Satztabelle, Zellen,
  Fragen und Dateien ergänzt; §1 nennt den Auslöser statt Slice 061. Die Liefer-Punkte in §2
  bleiben unverändert.

- **Planänderung 2026-12-24** (Implementer, nach den Klarstellungen der Spezifikation): D5, D6, E2, E4 und E10 sind frei
  und um die neuen Grenzen ergänzt; Vormerken, Auslöser und `POL-E2E-033` tragen slice-735, slice-736 und slice-737. D6
  steht allein als Unit: Der Bau scheitert vor der ersten Verbindung.

- **Planänderung 2026-12-24** (Implementer, nach dem
  [Plan-Review](../../../reviews/2026-12-24-slice-296-plan-review.md), vor dem ersten Code): A-1 bis A-10 eingearbeitet;
  `POL-E2E-033` bis auf P3 und der Auslöser abgetrennt; das Vormerken bleibt bei slice-711, unter dem Vorbehalt aus §1.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle ist eröffnet.
[Slice 278](../done/slice-278-produktive-prozessports-anbinden.md) ist abgeschlossen.
[Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
trägt die verfügbare Ereignisdeklaration am Prozess-Teilnehmer.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der gemeinsame Outbox- und Schrittausgang erfordert
  einen zusätzlichen Portvertrag.
- `in-progress` → `open` (blockiert — Carveout?): Ein Prüf- oder Sperrpfad aus Slice 278 oder 289 fehlt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Schritt ist mit seinem Paket- und PostgreSQL-Nachweis auf `main` integriert. `make gates` und
`make e2e-embedded` bestehen, unabhängiger Review und Verifikation sind verankert, §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Lokales Vormerken beim Outbox-Append kreuzt die Sperrfolge zum Fortschalten der aktuellen Instanz.
  **Ausgang:** entfallen. Seit slice-735 merkt der Commit des Schreibers nichts mehr vor. Der Schritt hängt das Ereignis
  an, bevor er die eigene Instanz sperrt (§3); den Gleichlauf mit der Verarbeitung belegen I8 und I16 dort.
- Bis zum Vormerken nach dem Commit scheitert ein `EMIT_EVENT`, auf dessen Typ die eigene Instanz später wartet (W3).
  **Ausgang:** entfallen. slice-735 ist eingemischt, W3 ist als Unit und im E2E grün und unter seiner Mutation rot.
- Ein wiederholter Aufruf nach verlorenem Commit legt ein zweites Ereignis an. **Ausgang:** entfallen.
  R3, R4 und R9 belegen je genau eine Zeile, auch nach verlorener Bestätigung, neuer Übernahme und Neustart.
- Der Lauf des Prozesskerns über alle Mandanten endet am ersten Mandanten mit einer fälligen Instanz, deren gebundener
  Stand am Inhalt scheitert (`RULE_SNAPSHOT_UNAVAILABLE`); die Mandanten danach führt er nicht aus. Das ist Bestand
  (`acrossTenants` fängt allein `PERSISTENCE_UNAVAILABLE`), aber eine entfernte
  Deklaration macht es neu erreichbar. Gesehen im E2E-Lauf vom 2026-12-25: `ProzessTest` blieb neben Mandanten mit
  `EMIT_EVENT` in derselben Datenbank stehen. `ProzessEreignisDurchstichTest` hat deshalb eine eigene; am Kern ändert
  dieser Slice nichts. **Ausgang:** eingetreten; Träger ist `slice-775` (gestörten Mandanten im Prozess-Worker
  überspringen). Er entfernt auch den Satz dazu in `docs/user/komposition.md`.
- Die vergebenen Namen in `DeklarierteEreignistypen` sind eine Abschrift von `SPEC-465` Nr. 4, und kein Lauf vergleicht
  beide (F-3 des Code-Reviews vom 2026-12-24). Vorgeschlagener Träger:
  [slice-738](../open/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md), dessen Reader alle Typen
  derselben Tabelle führt. Hier entsteht dafür nichts. **Ausgang:** weiter offen, übernommen von slice-738: Dessen DoD
  und Zelle F9 halten die Menge in beide Richtungen gegen die Spezifikation.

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

**Closure am 2026-12-25.** Ein Prozess erzeugt mit `EMIT_EVENT` ein Ereignis, dessen Typ die Anwendung
deklariert. Ereignis und Schrittausgang stehen in einem Commit, ein Ausfall hinterlässt keines oder genau eines. Die
Urheber gehen mit: Auch über ein erzeugtes Ereignis verschafft sich niemand selbst ein Recht (P3).

- **Nach dem Merge:** `make gates` auf `main` Exit 0 (`5331c5129`).
- **Review und Verifikation:** kein Fehler im Code
  ([Review mit Nachtrag](../../../reviews/2026-12-24-slice-296-review.md),
  [Verifikation mit Nachtrag](../../../reviews/2026-12-25-slice-296-verifikation.md)). V-1 schließt E14, V-2 schließt
  E15, V-3 schließt V5. V-4 schließt die neu erzeugte Matrix, V-5 die Tabelle „Dateien“ in §3. Der Nachtrag der
  Verifikation gibt die Closure frei.
- **Was hat funktioniert:** Das Plan-Review hielt den Slice vor dem Bau klein: Der Auslöser, die übrigen Teilfälle von
  `POL-E2E-033` und das Vormerken nach dem Commit wurden eigene Slices. Es fand auch die Übernahme nach dem letzten
  Versuch (A-1, jetzt R10).
- **Was ging anders als geplant:**
  - Das Vormerken im Commit des Schreibers ließ jeden Prozess scheitern, der auf sein eigenes Ereignis wartet.
    [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) ging deshalb vor;
    W1, W3, P3 und die Reste von E13 und R1 kamen danach.
  - `make e2e-embedded` war auf `24e32c67d` einmal rot: `ProzessTest` blieb stehen. Ursache war kein Testfehler, sondern
    der Lauf über alle Mandanten im Prozesskern (§6).
- **Läufe:** unten, auf dem Stand mit slice-366. `2ea2ea2e3` unterscheidet sich von `625794d91` allein in Stempeln und
  Matrix. Danach ändern sich allein Dateien unter `docs/` und `spec/`, auch durch den letzten Merge von `main`
  (`ca40907ce`). Sie lösen nach `SPEC-542` Anm. 10 Nr. 6 keinen Lauf aus; beide E2E-Läufe gelten weiter. Auf
  `ca40907ce` lief `make spec-abdeckung` erneut, die Matrix blieb gleich. `stempel.sh check` nennt keine Einheit ohne
  gültigen Stempel.
- **Lerneintrag, benannte Lücke:** Kein Fall prüfte, dass ein Mandant mit nicht ladbarem Stand die Prozessschritte der
  übrigen nicht anhält. Die Fälle je Klasse hatten einen eigenen Bestand; erst der volle Lauf stellte einen gestörten
  Mandanten neben andere. Die eigene Datenbank für die neue Klasse nimmt den Befund aus dem Lauf, deshalb steht er in §6
  und in `slice-775` und nicht allein im Aufbau des Tests.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Behebt ein Slice einen roten fremden Fall durch Trennung des
  Testaufbaus, nennt er die Ursache im Hauptcode mit Träger oder belegt, dass es keine gibt.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** Belege zu
  [Verhalten erst im ganzen Weg](../observations/BEO-ALL/verhalten-erst-im-ganzen-weg/evidence/slice-296.md) (gestörter
  Mandant), [Neuer Fall ohne Tag](../observations/BEO-ALL/neuer-fall-ohne-tag/evidence/slice-296.md) (F-1),
  [Liste ohne Prüfung](../observations/BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung/evidence/slice-296.md)
  (F-3) und
  [Erzeugte Matrix veraltet](../observations/BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet/evidence/slice-296.md).
  F-2 ohne Eintrag: im Slice behoben. `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` aus §8 trat nicht ein.
  Aus der Verifikation:
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-296.md) (V-1 bis V-3) und
  [Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-296.md) (V-5).
- **Folge-Slices:**
  - `slice-775`: gestörter Mandant im Prozess-Worker.
  - [slice-736](../in-progress/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md):
    Auslöser auf deklarierte Typen,
    Regel gegen Kreise. [slice-738](../open/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md):
    übrige Framework-Ereignisse und F-3.
  - [slice-737](../in-progress/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md):
    übrige Teilfälle von `POL-E2E-033`.
  - [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md): nimmt `SPEC-214` für `EMIT_EVENT` mit;
    die Fälle zu R6 nennen bisher allein `SPEC-462` Nr. 7.
  - [slice-073](../done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md):
  baut `MutationRightsFixture.kt`
    um und damit den Aufbau von P3.
  - [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md),
    [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
    und
    [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) folgen auf
    `main`.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Die Folge-Slices liegen vor. Die Belege im
  Register liegen vor. Die Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** drei entfallen, eines eingetreten, eines weiter offen; Ausgänge dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check` | `625794d91` | 0 |
| `make test` | `625794d91` | 0 |
| `make contract-test` | `625794d91` | 0 |
| `make integration-test` | `625794d91` | 0 |
| `make spec-abdeckung` | `625794d91` | 0 |
| `make spec-abdeckung`, nach dem letzten Merge von `main` | `ca40907ce` | 0 |
| `make gates` | `2ea2ea2e3` | 0 |
| `make e2e-embedded` | `2ea2ea2e3` | 0 |
| `make keycloak-e2e-embedded` | `2ea2ea2e3` | 0 |
| `make gates` auf `main` | `5331c5129` | 0 |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
