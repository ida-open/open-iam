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
`SPEC-457` Nr. 1 und 3 · `SPEC-462` Nr. 1, 2, 6–8 und Schritttabelle · `SPEC-465` — gelesen, nicht geändert.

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
- `trigger` auf einen deklarierten Typ und auf die übrigen Framework-Ereignisse baut dieser Slice nicht: Slice 061 ist
  ohne sie geschlossen, und der Auslöser wäre ein vierter Liefer-Punkt. Träger ist offen (§3, Schnittvorschlag).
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

- [ ] Paketübergabe und Aktivierung lassen `EMIT_EVENT` für einen von der Komposition deklarierten Typ zu.
      Ein Framework- oder unbekannter Ereignistyp ergibt `PROCESS_DEFINITION_INVALID` am Schrittpfad.
      Doppelte Deklaration ergibt `EVENT_CONFIGURATION_INVALID` vor der Initialisierung (E2E-013).
- [ ] Der fällige Schritt schreibt genau ein fachliches Ereignis und seinen Ausgang in derselben Transaktion.
      PostgreSQL belegt den Umschlag und Schlüssel aus SPEC-465, Objektversion bzw. Rückfall ohne Objekt,
      `definitionId`, `instanceId`, `typeId?`, Korrelation und Urheber in der persistenten Outbox-Zeile.
      Der Nutzinhalt enthält keine Attribute und keine auslösenden Personen.
- [ ] Ausfall vor Commit, verlorene Bestätigung und doppelte Fortsetzung belegen Rollback bzw. genau eine
      festgeschriebene Ereigniswirkung. Lokaler Worker und `advance` benutzen dieselbe Schrittausführung.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] **E2E-Szenarien:** `POL-E2E-033` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `EventWriter.append` ruft ohne Broker `ProcessStarter` in derselben Transaktion; `markWaiting` ändert dabei jede laufende Instanz der Korrelation, auch die eigene. `applyStep` vergleicht danach mit `lockUnchanged` den ganzen Stand der eigenen Instanz | wartet die eigene Instanz später auf den erzeugten Typ, endet jeder Versuch mit `CONFLICT` (am Code gelesen, noch nicht als roter Fall gesehen). Dieselbe Stelle trifft nach dem Code auch `APPLY_COMMAND` vor einem `WAIT_FOR_EVENT` auf das Ereignis des Befehls. W3 und W4 halten beides |
| `ProcessStandwahl.revocation` sucht den nächsten Befehl allein über `ApplyCommand` | die Suche endet auch an einem noch nicht ausgeführten `EMIT_EVENT` (V1 bis V3) |
| `trigger` auf einen deklarierten Typ weist der Reader ab, und `EventTrigger` nennt für ihn kein Objekt. Slice 061 und Slice 566 sind geschlossen, ohne ihn zu liefern | ohne Träger; Schnittvorschlag unten, Zellen T1 bis T6 |

### Reihenfolge im Schritt

1. Wie bisher: Rechtezähler geteilt, Mandant, Lease, Paketsperre, Abbruchprüfung.
2. Objekttyp und Version des Objekts der Instanz ohne Sperre lesen; `aggregateVersion` ordnet deklarierte Typen nicht
   (`SPEC-465` Nr. 5), und die Lesung ist eine technische ohne Urheber (`SPEC-402` Nr. 7 e)).
3. Urheber bilden: `causes` der Instanz vereinigt mit den Mengen der Regelresultate jedes `BRANCH` auf dem Weg.
4. `EventWriter.append`. Ohne Broker sperrt er dabei die Korrelation und danach Instanzen (`SPEC-462` Nr. 6 d)).
5. Eigene Instanz sperren. Verglichen wird ihr Stand ohne die Vormerkungen, die Schritt 4 angehängt hat.
6. Schrittausgang per Compare-and-Set. Verliert er, rollt die Transaktion das Ereignis mit zurück.

### Satztabelle

| Satz | Zelle |
|---|---|
| `SPEC-005` Nr. 5: Menge aus Ereignissen der gebundenen Module und vor `initialize` deklarierten Typen | D6, D7 |
| `SPEC-005` Nr. 5 a): Form, eindeutig, kein Ereignis des Frameworks, sonst `EVENT_CONFIGURATION_INVALID` | D5, D6 |
| `SPEC-005` Nr. 5 b): `EMIT_EVENT` allein deklarierte Typen | D1, D2, D8 |
| `SPEC-005` Nr. 5 b): `WAIT_FOR_EVENT` nennt Typen der Menge | D8, W1 |
| `SPEC-005` Nr. 5 b): `trigger` nennt Typen der Menge | T1, T2 (Schnittvorschlag) |
| `SPEC-005` Nr. 5 c): alle Prozesse führen dieselbe Menge; kein Vergleich | D9; der Vergleich ist ausdrücklich nicht zugesagt |
| `SPEC-005` Nr. 4 b) und c): abgebrochene Instanz führt keinen Schritt aus | R8 |
| `SPEC-005` Nr. 6: Wirkbeginn gegen `occurredAt` der Outbox-Zeile | T4 (Schnittvorschlag); für wartende Instanzen W6 |
| `SPEC-462`, Schritttabelle: `EMIT_EVENT` mit `eventType`, `next` | D1, D3 |
| `SPEC-462` Nr. 1: Sprung allein nach hinten, ohne `next` der nächste Schritt, danach `END` | D3, E8 |
| `SPEC-462` Nr. 1: Wegwechsel kann einen Teil des Wegs erneut erreichen | E10 (Frage 4) |
| `SPEC-462` Nr. 2 a) und b): `typeId` bei deklarierten Ereignissen, feststehender Typ | T1 bis T3 (Schnittvorschlag) |
| `SPEC-462` Nr. 6: Ereignisse der Instanz tragen ihre `correlationId` weiter | E1, W1 |
| `SPEC-462` Nr. 6: zählt nicht vor `triggerOccurredAt`; das auslösende zählt nicht | W6 |
| `SPEC-462` Nr. 6 a) und b): Vormerken an jeder laufenden Instanz, jedes erfüllt höchstens einen Schritt | W1, W3, W5 |
| `SPEC-462` Nr. 6 c): Festhalten vor der Instanz | W2 |
| `SPEC-462` Nr. 6 d): Korrelation vor jeder Prozessinstanz | W3, W7 |
| `SPEC-462` Nr. 7 mit `SPEC-214`, `SPEC-166`: Versuche, Backoff, Frist je Schritt | R1, R6 |
| `SPEC-462` Nr. 8: Verstoß ergibt `PROCESS_DEFINITION_INVALID` mit Fehlerpfad | D2, D3, D8 |
| `SPEC-457` Nr. 1: für `EMIT_EVENT` ruft niemand `StepEvaluation` | E11 |
| `SPEC-457` Nr. 3: Prüfung gegen `ProcessDeclarations`, ohne Teilnehmer allein Struktur | D2, D4 |
| `SPEC-465` Nr. 1: Umschlag | E1 |
| `SPEC-465` Nr. 3: keine Werte, Formen, Namen, Begründungen, Urheber | E6 |
| `SPEC-465` Nr. 4, Zeile deklarierter Typ: Objekt und Version beim Schritt, ohne Objekt `instanceId`, ohne bestehendes 1, Nutzinhalt, Schlüssel | E1 bis E5 |
| `SPEC-465` Nr. 4, Spalte Objekt der Zeile deklarierter Typ | T1, T3 (Schnittvorschlag) |
| `SPEC-465` Nr. 5: `eventId` je Ereignis eindeutig, bei erneuter Zustellung gleich | E8, W8 |
| `SPEC-440` Nr. 6 h): Anhängen allein über `EventWriter`, ohne Adapter mit `ProcessStarter` | E12, W1, W8 |
| `SPEC-124`, `SPEC-386` Nr. 8 c), `SPEC-402` Nr. 2 und Nr. 3: Ereignis trägt die `causes` der Instanz weiter | E7, P3 |
| `SPEC-402` Nr. 7 e): Vereinigung mit den Regelresultaten jedes `BRANCH` auf dem Weg | E7 |
| `SPEC-386` Nr. 6: Sperrfolge | W7 |
| `SPEC-454` Nr. 3 a): gesperrter Mandant wartet | R7 |
| `SPEC-454` Nr. 3 c): Versuch vor dem Schritt, Ausgang allein mit gültiger Lease | R1, R4 |
| `SPEC-454` Nr. 4 und Nr. 7: lokaler Worker und `advance` | R5 |
| `SPEC-401` Nr. 4 a) (7): nächster Befehl zählt nicht hinter `EMIT_EVENT` | V1 bis V3 |
| `SPEC-401` Nr. 4 a) (5), Entzug im Zweifel | Z13 in [slice-648](../open/slice-648-entzug-im-zweifel.md) |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary (Absturz) | R1 bis R4, R9 |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative (unbekannter Ereignistyp) | D2, D8 |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Negative (Inhalt der Ereignisse) | E6; Scanner über alle Typen und Broker: `REG-E2E-011` in [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) |
| `E2E-013`: `EMIT_EVENT` mit Framework-Typ, unbekannter Typ, doppelte Deklaration | D6, D8; `INVOKE_ACTIVITY` in [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) |
| `POL-E2E-033` | P1 bis P7 |

### Zellen

Klassen: D Deklaration und Paket, E Ereignis, R Wiederanlauf, W Warten und Sperren, V Entzug, P `POL-E2E-033`.
„E2E“ läuft in `make e2e-embedded`, „Unit“ in `make test`.

| Zelle | Lage | Erwartung (Stelle) | Teststufe | Rote Mutation |
|---|---|---|---|---|
| D1 | `EMIT_EVENT` mit deklariertem Typ, mit und ohne `next`, als erster und letzter Schritt | gelesen; kanonische Form trägt `eventType` (`SPEC-462`) | Unit | Schrittart bleibt in der Menge der nicht unterstützten |
| D2 | `eventType` ist `ObjectChanged.v2`, ein gebundener Framework-Typ, ein unbekannter | je `PROCESS_DEFINITION_INVALID` an `steps[i].eventType` (`SPEC-005` Nr. 5 b)) | Unit | Prüfung ohne `declared`: der Framework-Typ geht durch |
| D3 | `eventType` fehlt oder leer; fremdes Feld `payload`, `change`; `next` auf sich, nach vorn, unbekannt | je `PROCESS_DEFINITION_INVALID` mit Pfad (`SPEC-462` Nr. 1 und 8) | Unit | je Feld bzw. Sprung: Prüfung entfällt |
| D4 | Übergabe ohne Teilnehmer | Struktur geprüft, Typ nicht (`SPEC-457` Nr. 3) | Unit | fehlende Deklarationen gelten als leere Menge |
| D5 | Namen an der Grenze: `A.v1`, `Abc1.v10` zulässig; leer, ohne `.v`, ohne Zahl, Unterstrich, Leerraum, Zeilenende, zweites `.v` unzulässig | `EVENT_CONFIGURATION_INVALID` für die unzulässigen (`SPEC-005` Nr. 5 a)) | Unit | Muster sucht statt ganz zu vergleichen |
| D6 | derselbe Typ zweimal; Name eines gebundenen und eines nicht gebundenen Framework-Ereignisses | `EVENT_CONFIGURATION_INVALID` vor der Initialisierung, keine Anfrage angenommen (`E2E-013`) | Unit, E2E | Menge statt Liste verschluckt das Doppel; Vergleich allein mit gebundenen Modulen |
| D7 | ein deklarierter Typ in der Komposition | Katalog, Regelstände, Prozesskern, Brokereingang und Freigabewerkzeug führen ihn als `declared` | Unit | je Stelle: sie liest weiter die Konstante |
| D8 | Paket mit `EMIT_EVENT` auf Framework-Typ, mit `WAIT_FOR_EVENT` und `EMIT_EVENT` auf unbekannten Typ, übergeben und aktivieren | `PROCESS_DEFINITION_INVALID` mit Fehlerpfad; die aktive Definition bleibt (`E2E-013`) | E2E | Prüfung bei der Aktivierung entfällt |
| D9 | aktiver Stand mit `EMIT_EVENT`, Neustart ohne die Deklaration, danach mit ihr | Versuch scheitert mit `RULE_SNAPSHOT_UNAVAILABLE` ohne Ereignis; mit ihr läuft die Instanz weiter | Unit | Laden ohne Prüfung gegen die Deklarationen |
| E1 | fälliger Schritt an einem Objekt, das nach dem Auslöser geändert wurde; Korrelation in Token-Form | genau eine Outbox-Zeile: Objekt, Version beim Schritt, Schlüssel gleich Objekt, `payload` genau `definitionId`, `instanceId`, `typeId`; `correlationId` der Instanz; Ausgang im selben Commit (`SPEC-465` Nr. 1 und 4) | Unit, E2E | Version des Auslösers statt der heutigen; Schlüssel ist `instanceId` |
| E2 | Objekt vor dem Schritt gelöscht | Objekt bleibt `aggregateId`, Version 1; der Schritt gelingt (`SPEC-465` Nr. 4) | Unit, E2E | letzte Version plus 1; Schritt scheitert |
| E3 | Instanz ohne Objekt | `aggregateId` und Schlüssel `instanceId`, Version 1, ohne `typeId`, kein `null` | Unit | `typeId` mit `null` |
| E4 | Auslöser `RelationChanged.v2`, mit und ohne `relationTypeId` | Objekt ist die Quelle, `typeId` ihr Typ | Unit | `typeId` allein aus dem Auslöser |
| E5 | Auslöser `RoleAssignmentChanged.v1` | Objekt ist die Identität, `typeId` `identity` | Unit | Objekt ist die Zuweisung |
| E6 | Objekt mit gewöhnlichem, `DETERMINISTIC`, `TOKENIZED` und geschütztem Attribut und synthetischen Personendaten; auslösende Person bekannt | Rumpf, Header und Schlüssel enthalten weder Wert noch Form noch Person; die Urheber stehen allein in `causes` der Zeile (`SPEC-465` Nr. 3) | E2E | Rumpf nimmt ein Attribut bzw. einen Urheber auf |
| E7 | Regel liest einen Stand von W, `BRANCH` führt zu `EMIT_EVENT`; je ohne `BRANCH`, mit `unknown`, nach verbrauchtem Ereignis von V | `causes` sind die der Instanz samt V, vereinigt mit W allein bei `BRANCH` auf dem Weg; `unknown` bleibt (`SPEC-402` Nr. 7 e)) | Unit | allein die `causes` der Instanz |
| E8 | zwei `EMIT_EVENT` nacheinander, desselben und verschiedener Typen, der zweite endet die Instanz | je Schritt ein Commit und eine Zeile, verschiedene `eventId`, danach `COMPLETED` | Unit, E2E | `eventId` aus Instanz und Typ; beide in einem Schritt |
| E9 | `EMIT_EVENT` in beiden Zielen eines `BRANCH` | allein das gewählte Ziel erzeugt | Unit | beide Ziele laufen |
| E10 | `ObjectChanged.v2`, Wegwechsel nach ausgeführtem `EMIT_EVENT`, das neue Ziel führt wieder über denselben Schritt | der erneut erreichte Schritt erzeugt ein weiteres Ereignis mit eigener `eventId` (Frage 4) | Unit | Schritt gilt als erledigt; `eventId` wiederholt sich |
| E11 | jeder `EMIT_EVENT` | `StepEvaluation` wird nicht gerufen, auch bei gelöschtem Objekt und Ausfall der Schlüsselverwaltung | Unit | Schritt wertet das Objekt aus |
| E12 | Prozesskern mit deklariertem Typ ohne `EventWriter` bzw. ohne Objektlesung | `PORT_NOT_CONFIGURED` beim Bau; ohne deklarierten Typ gelingt er | Unit | Pflicht entfällt bzw. gilt immer |
| E13 | zwei Mandanten mit gleicher Korrelation, gleicher Definition und wartender Instanz in B | Zeile allein in A; die Instanz in B bleibt ohne Vormerkung | Unit, E2E | Suche der Instanzen ohne Mandant |
| R1 | Fehler nach dem Anhängen, vor dem Commit; dann Wiederholung | keine Zeile, keine Vormerkung, Schritt unverändert, Versuch gezählt; danach genau eine Zeile | Unit, E2E | Anhängen in eigener Transaktion |
| R2 | Commit scheitert mit `CONFLICT` und mit `UNAVAILABLE` | nichts festgeschrieben; Wiederholung ergibt eine Zeile | Unit | Zeile vor dem Commit sichtbar |
| R3 | Commit gelingt, Bestätigung geht verloren (`OUTCOME_UNKNOWN`) | kein zweites Ereignis; die Instanz steht am nächsten Schritt | Unit | Wiederholung ohne Vergleich des Schritts |
| R4 | zwei Worker, zwei `advance`, abgelaufene und neu vergebene Lease | eine Zeile; der überholte Versuch hinterlässt keine | Unit, E2E | Lease nach dem Anhängen nicht geprüft |
| R5 | derselbe Prozess über lokalen Worker und über `advance` | gleiche Zeile bis auf Kennungen, gleicher Ausgang | Unit | `advance` überspringt den Schritt |
| R6 | dauerhafter Fehler: ohne `retryPolicy`, mit `maxAttempts` 1; Schritt über `stepTimeoutSeconds` | `FAILED` nach 8 bzw. 1 Versuch, Backoff dazwischen, keine Zeile (`SPEC-462` Nr. 7) | Unit | `retryPolicy` gilt für die Schrittart nicht |
| R7 | Mandant gesperrt, dann wieder aktiv | kein Ereignis, kein Versuch; danach genau eines (`SPEC-454` Nr. 3 a)) | Unit | Zustand des Mandanten nicht gelesen |
| R8 | Abbruch der Definition aktiviert, bevor der Schritt läuft | `ABORTED` mit Audit, keine Zeile (`SPEC-005` Nr. 4) | Unit | Abbruchprüfung nach dem Anhängen |
| R9 | Prozessende nach dem Commit des Schritts, Neustart der Komposition | Instanz läuft am nächsten Schritt weiter, eine Zeile | E2E | Schrittausgang in eigener Transaktion |
| W1 | andere Instanz derselben Korrelation wartet auf den Typ, zwei wartende zugleich | jede läuft einmal weiter, ihre `causes` enthalten die des Ereignisses | Unit, E2E | deklarierte Typen lösen keine Vormerkung aus |
| W2 | Ereignis entsteht vor der wartenden Instanz, nach deren auslösendem Ereignis | bei der Anlage vorgemerkt, einmal verbraucht | Unit | Eintrag nur bei wartender Instanz |
| W3 | eigene Instanz: `EMIT_EVENT` X, später `WAIT_FOR_EVENT` X | der Schritt gelingt beim ersten Versuch; X erfüllt den Warteschritt (Frage 2) | Unit, E2E | Vergleich des ganzen Stands: `CONFLICT` je Versuch |
| W4 | eigene Instanz: `APPLY_COMMAND`, später `WAIT_FOR_EVENT` auf das Ereignis des Befehls | wie W3; eine andere Änderung der Instanz bleibt `CONFLICT` | Unit | wie W3; Vergleich entfällt ganz |
| W5 | zwei `WAIT_FOR_EVENT` X nacheinander, ein X | der zweite wartet und endet nach seiner Frist in `FAILED` | Unit | Verbrauch wird nicht vermerkt |
| W6 | andere Korrelation; `occurredAt` vor, gleich und nach `triggerOccurredAt` | allein gleich und nach zählen | Unit | Vergleich mit `<=` bzw. ohne Korrelation |
| W7 | zwei Instanzen derselben Korrelation erzeugen zugleich, jede wartet danach auf den Typ der anderen | beide enden in `COMPLETED`, je eine Zeile, kein Versuch durch Verklemmung verbraucht | E2E | eigene Instanz vor der Korrelation gesperrt |
| W8 | mit Broker und Rolle `process`; Nachricht zweimal zugestellt | der Schritt hängt allein an; die Zustellung weckt die wartende Instanz einmal | E2E | Typ fehlt im Brokereingang |
| V1 | `EVALUATE_RULE`, Attribut allein durch die Änderung eines anderen Objekts unbestimmt, O führt zum Entzug hinter `EMIT_EVENT` (Folgelauf unten) | Versuch scheitert; weder Ereignis noch Entzug (`SPEC-401` Nr. 4 a) (7)) | Unit | Suche geht über `EMIT_EVENT` hinweg |
| V2 | wie V1 am Befehl | wie V1 | Unit | wie V1 |
| V3 | `EMIT_EVENT` ist schon ausgeführt, der Entzug folgt unmittelbar bzw. hinter einem Warteschritt | der Entzug wirkt | Unit | Suche endet an jedem `EMIT_EVENT` des Wegs |
| P1 | `POL-E2E-033`: andere und begünstigte Person lösen über ein Ereignis aus; Modell ohne Erlaubnis | für die andere besteht die Beziehung; für die begünstigte keine Änderung, Audit `REJECTED`, Instanz `FAILED` | E2E | Prüfung auf eigene Vorteile entfällt |
| P2 | dasselbe, ausgelöst über die Neuberechnung des Attributs | wie P1 | E2E | Ereignis der Neuberechnung ohne Urheber des Auftrags |
| P3 | dasselbe über `EMIT_EVENT`: Instanz A der jeweiligen Person erzeugt X; Instanz B, von einer unbeteiligten Person mit gleicher Korrelation ausgelöst, wartet auf X und führt den Befehl aus | wie P1 | E2E | X ohne die Urheber von A |
| P4 | dasselbe über `WAIT_FOR_EVENT`: die jeweilige Person löst allein das zweite Ereignis aus | wie P1 | E2E | verbrauchtes Ereignis bringt keine Urheber mit |
| P5 | Command der begünstigten Person, der über das berechnete Attribut zu ihren Gunsten wirkt; derselbe für eine andere | abgewiesen, auditiert, Zustand unverändert; der andere wirkt | E2E | Vorschau ohne berechnetes Attribut |
| P6 | Modell nicht auswertbar, dann wieder auswertbar | Wiederholung ohne gezählten Versuch, danach Ausgang wie P1 | E2E | Ausfall zählt als Versuch |
| P7 | `APPLY_COMMAND` hinter `EMIT_EVENT` in derselben Instanz, je Person | wie P1; das Ereignis davor bleibt in beiden Fällen bestehen | E2E | der abgewiesene Befehl rollt den früheren Schritt zurück |

**„Zwei Ereignisse in einem Schritt“** gibt es nach dem Vertrag nicht: Ein `EMIT_EVENT` nennt einen Typ und erzeugt ein
Ereignis. E8 hält die Folge zweier Schritte, W1 ein Ereignis, das in einem Commit zwei Instanzen weckt.

**Schleife:** Ein deklariertes Ereignis legt ohne Auslöser keine Instanz an, und jede Definition läuft allein nach
hinten. In diesem Schnitt entsteht durch `EMIT_EVENT` keine Schleife. Mit dem Auslöser entsteht sie (T5, Frage 3).

### Schnittvorschlag (nicht entschieden)

Der Auslöser auf deklarierte Typen ist ein vierter Liefer-Punkt neben den drei aus §2. Vorschlag: eigener Slice nach
diesem, mit den Zellen T1 bis T6. Bis dahin bleibt die Abweisung im Reader und ihre Grenze im KDoc.

| Zelle | Lage | Erwartung (Stelle) |
|---|---|---|
| T1 | `trigger` auf deklarierten Typ mit `typeId`, passend und nicht passend | Instanz am Objekt der erzeugenden Instanz bzw. keine (`SPEC-462` Nr. 2 a)) |
| T2 | `trigger` auf unbekannten Typ; mit `change` bzw. `relationTypeId` | `PROCESS_DEFINITION_INVALID` |
| T3 | `EVALUATE_RULE` oder `resource` ohne `typeId`; Ereignis ohne Objekt | `PROCESS_DEFINITION_INVALID` (`SPEC-462` Nr. 2 b)); ohne Objekt siehe Frage 5 |
| T4 | `occurredAt` vor, gleich und nach dem Wirkbeginn; zweimal zugestellt | keine, eine, eine; je Ereignis genau eine Instanz |
| T5 | Definition mit Auslöser X, die X erzeugt | je Ereignis eine neue Instanz in eigenen Schritten, keine Rekursion im Commit (Frage 3) |
| T6 | Urheber der neuen Instanz; anderer Mandant | `causes` der Zeile; keine Instanz im anderen Mandanten |

### Offene Fragen mit Empfehlung

1. **Schnitt:** Auslöser auf deklarierte Typen abtrennen. Empfehlung: ja, wie oben.
2. **Eigenes Ereignis:** Erfüllt ein selbst erzeugtes Ereignis einen späteren Warteschritt derselben Instanz?
   `SPEC-462` Nr. 6 schließt allein das auslösende Ereignis aus. Empfehlung: ja, nach dem Wortlaut (W3, W4).
3. **Schleife über Instanzen:** Kein Satz verbietet oder begrenzt sie. Empfehlung: im Folge-Slice nicht erfinden,
   sondern dem Architect vorlegen; dieser Slice hängt nicht daran.
4. **Erneut erreichter Schritt nach einem Wegwechsel:** `SPEC-462` Nr. 1 a) verbietet das allein für `CREATE_OBJECT`.
   Empfehlung: Der Schritt erzeugt erneut, mit eigener `eventId` (E10).
5. **`typeId` nach dem Löschen:** Bei `RelationChanged.v2` ist der Typ eines gelöschten Objekts nicht mehr lesbar.
   Empfehlung: `typeId` stammt aus dem gespeicherten Objekt, sonst aus dem Auslöser, sonst fehlt es (E2, E4).
6. **Form des Namens:** „Buchstaben und Ziffern“ nennt kein Alphabet. Empfehlung: `A` bis `Z`, `a` bis `z`, `0` bis
   `9`, wie jeder Name im Bestand; beide Teile nicht leer (D5).
7. **Namen nicht gebundener Module:** `SPEC-005` Nr. 5 a) sagt „keinem Ereignis des Frameworks“, ohne Einschränkung auf
   gebundene. Empfehlung: Die feste Liste aus `SPEC-465` Nr. 4 liegt in der Komposition und wird dort verglichen, damit
   der Kern keine Namen der Fachmodule führt (D6).

### Dateien

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` | update | Schrittart `EmitEvent`, Lesen, Sprünge, KDoc der Grenze |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt`, `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update | erschöpfende Verzweigungen über `Step` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/`: neue Datei für den Schritt | neu | Inhalt, Version und Urheber des Ereignisses, Anhängen |
| ebenda `ProcessKernel.kt`, `ProcessInstances.kt`, `ProcessStandwahl.kt`, `ProcessPathWrite.kt`, `ProcessReadBinding.kt` | update | Bindung der Ports samt früherer Parameterform, Schrittausführung, Vergleich der eigenen Instanz, Ende der Suche, Verzweigungen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`: neue Datei für die deklarierten Typen | neu | Formprüfung, Doppel, Vergleich mit den Framework-Namen |
| ebenda `Basiskomposition.kt` | update | Parameter am Ende, Regelstände, Kern, Brokereingang, Bindung der Ports |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Freigabe.kt` | update, falls D7 es verlangt | nimmt die Deklarationen schon als Parameter |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/RulePackageReaderTest.kt` | update | D1 bis D4 |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/`: neue Klasse, `ProcessKernelFixture.kt`, `ProcessUndeterminedAttributeTest.kt` | neu / update | D9, E, R, W, V in der Stufe Unit |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`: neue Klasse, `BasiskompositionTest.kt` | neu / update | D5 bis D7 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`: zwei neue Klassen, `ProzessBrokerDurchstichTest.kt` | neu / update | E2E-Zellen zu D, E, R, W; Klasse zu `POL-E2E-033` |
| `docs/user/komposition.md`, `docs/user/regelpakete.md` | update | Eingang der Deklaration, Namensregel, Grenze beim Auslöser |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `stempel/` | update | Beschreibung der neuen Fälle, Stempel aus den Läufen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

**Unverändert:** `blf-api` und damit `tools/repo/ports/signaturstand.txt`, Schemas und DDL.

**Gemeinsame Dateien:** `Basiskomposition.kt` mit
[slice-634](slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md). Jener ändert die Startprüfung der Ports und
die Bindung der Policy-Quellen, dieser hängt einen Parameter an und ändert Regelstände, Kern und Brokereingang. Berühren
können sich das Ende der Parameterliste und der `init`-Block. Die Formprüfung liegt deshalb in einer eigenen Datei; wer
als Zweiter integriert, führt die beiden Stellen zusammen und fährt `BasiskompositionTest` neu.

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

- **Planänderung 2026-12-24** (Implementer, vor dem ersten Code): Abgleich mit dem heutigen Stand, Satztabelle, Zellen,
  Schnittvorschlag, offene Fragen und Dateien ergänzt; §1 nennt den Auslöser statt Slice 061. Die Liefer-Punkte in §2
  bleiben unverändert.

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
  **Ausgang:** bei Closure.
- Das eigene Ereignis merkt sich an der eigenen Instanz vor und lässt den Schritt an ihrem Vergleich scheitern (W3, W4).
  **Ausgang:** bei Closure.
- Ein wiederholter Aufruf nach verlorenem Commit legt ein zweites Ereignis an. **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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
