# Verifikation für Slice 528 vom 2026-12-19

**Review-Art:** Verifikation, gegen DoD, Plan, Spezifikation (Zielbild) und Entscheidungen (`v7.0.0` ·
`regelwerk/modul-11-verification.md`).

**Gegenstand:** `6c39ccbff` auf Zweig `slice-528`, Diff gegen die Basis `8dde550b4`; der Merge von `main` steht noch
aus. Gesondert der Spec-Commit `94aafba23` (SPEC-401 Nr. 4 h)).

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-19.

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

**Eingangs-Kontext:**

- Plan slice-528 am Endstand: §1 mit „Ausdrücklich NICHT“, §2 DoD mit a) bis e), §3 Datei-Tabelle, Matrix U1 bis K4,
  „Sätze ohne Fall“, Rechnung der Fallback-Probe, §4, §6 mit dem akzeptierten Negativ H19.
- Review mit Nachschau: `docs/reviews/2026-12-19-slice-528-review.md` (`55876e75b`, `ccf156287`); N-1 ist in
  `d1d7220e6` geschlossen.
- `spec/specification.md`: SPEC-401 Nr. 1 a), e) (1) bis (5), Nr. 2, Nr. 3 a), b), e), Nr. 4 c), d), h); SPEC-440
  Nr. 2 c), d); SPEC-441 Nr. 4 b), c); SPEC-382 Nr. 5 f); SPEC-123 e); SPEC-542 Anm. 10 Nr. 1 und Nr. 7.
- `spec/lastenheft.md`: [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ und g).
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Sensor-Belege des Implementers: Gate-Protokolle `gates1` bis `gates8` (das letzte auf `d1d7220e6`, Exit 0),
  `make spec-abdeckung` (0 Befunde), Mutationsprotokolle M1 bis M24.

## Läufe dieser Verifikation

Alle Läufe in der Wegwerfkopie `../open-iam-528-verif` (eigener Zweig, Stand `6c39ccbff`), Gradle unter
`systemd-run` mit `MemoryMax=8G`; keine E2E.

| Lauf | Ergebnis |
|---|---|
| `make stempel-check` | Exit 0; nennt drei Integrationseinheiten ohne gültigen Stempel (V-2) |
| Gradle `:blf-engine:test` (`ObjectProcessObjectCommandsTest`), `:blf-rules:test` (`ObjectCommandCheckTest`), `:referenzanwendung:test` (`ProzessBefehleKompositionTest`) am unveränderten Stand | grün, 17, 6 und 2 Fälle |
| 13 eigene Mutationen V1 bis V13 (Tabelle unten) | zwölf rot, eine äquivalent |
| Abgleich der Mutationsmuster M1 bis M24 mit dem Endstand (`perl -0` ohne Testlauf) | Tabelle unten |

`make gates` lief in dieser Verifikation nicht selbst. Beleg ist das Protokoll des Implementers auf `d1d7220e6`
(Exit 0); `11b64a326` und `6c39ccbff` ändern danach allein `stempel/` und `docs/developer/spec-abdeckung.md`, die
dieser Lauf geschrieben hat. `make stempel-check` am Endstand bestätigt die Stempel der Test-Tasks.

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Klasse |
|---|---|---|---|---|---|
| V-1 | HIGH | Die beiden neuen Fälle in `MutationRightsBackgroundPostgresTest` erwarten den ganzen Bestand des Mandanten, nicht den Zuwachs. `MutationRightsFixture.seed()` legt über `setup.commands.create` fünf Objekte an, darunter `ids.resource` vom Prüftyp `rights_probe` mit `name` `vorher`; jede Anlage schreibt `OBJECT_CREATE` `EXECUTED` (`ObjectComponent` hängt das Audit jeder Wirkung an). `probeNames()` liest alle Objekte des Prüftyps über `objects.page`. Gerechnet: Im Fall „zugunsten einer anderen Person“ ist `(names - probe).values` `[vorher, angelegt]` statt `[angelegt]` und `audit("OBJECT_CREATE")` sechsmal `EXECUTED` statt einmal; im Fall „zugunsten der auslösenden Person“ ist `probeNames()` `{resource: vorher, probe: vorher}` und `audit("OBJECT_CREATE")` fünfmal `EXECUTED` statt leer. Beide Fälle enden an der Closure in `make e2e-embedded` rot. Die Fallback-Probe misst dagegen Zuwächse und ist davon frei. | DoD Liefer-Punkt Durchstich | `MutationRightsBackgroundPostgresTest.kt` · `assertEquals(listOf(TypedValue.Text(MutationRightsModel.CREATED_NAME)), (names - probe).values.toList())`, `assertEquals(emptyList<Any>(), test.audit("OBJECT_CREATE"))`; `MutationRightsFixture.kt` · `val resource = setup.commands.create(context, ObjectCreation("seed-object", TYPE, ...` | Erwartung über den Bestand des Mandanten statt über den Zuwachs des Falls |
| V-2 | MEDIUM | `make stempel-check` am Endstand nennt `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` mit ungültigem Stempel; der Typwechsel in `blf-api` ändert ihren Eingang. Die DoD verlangt dann `make integration-test` an der Closure und die Stempel im Commit ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Kein Fehler im Code, eine offene Closure-Pflicht. | DoD, Punkt `make stempel-check` | `make stempel-check` · `Stempel ungueltig (… ) — make integration-test` | — |
| V-3 | LOW | Drei übergebene Sätze stehen beim Träger nicht konkret. slice-317 nennt den Weg der Prozessbefehle nicht: einen neuen Wert eines pseudonymisierten Attributs über `UPDATE_OBJECT`/`CREATE_OBJECT` (heute `PSEUDONYMIZATION_UNAVAILABLE`, H8) und die Abweisung erst in `apply` nach der Standwahl (Review F-7). slice-308 nennt nicht, dass `properties` mit seinen Typen `DATE`, `DATETIME` und `ENUM` setzbar wird und der Satz der Nutzerdoku „setzt `properties` noch nicht“ dann fällt. Die Zeile `wave-005-iam` der Roadmap nennt die Frage an den Port bei geschützten Merkmalen (SPEC-382 Nr. 5 f), [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 4) nicht, die §3 „Sätze ohne Fall“ ihr zuweist; mit `UPDATE_OBJECT` ist sie erstmals für Attribute bestehender Objekte erreichbar, sobald ein Merkmal geschützt ist (heute schützt kein Hauptquelltext eines, slice-380 §1). Rolle: Planner. | Plan §1 und §3 „Sätze ohne Fall“ | Plan slice-528 §3 · „Träger die Zeile `wave-005-iam` der Roadmap“ | Übergabe ohne konkreten Satz beim Träger |
| V-4 | LOW | Der Plan verweist auf „Liefer-Punkt 2“ und „Liefer-Punkt 3“; die DoD hat zwei Liefer-Punkte (Handler und Fälle; Durchstich). §1 sagt, `AssignmentGate` „bleibt unberührt“, der Diff ändert dort den Typ der Felder (Zeile der Nutzer-Gruppe in §3). | Modul 9 §Rücksprungkanten-Regeln | Plan slice-528 §3 · „Fälle aus der Matrix, Liefer-Punkt 2“, „Liefer-Punkt 3“ | Plan-Tabelle nicht nachgezogen |
| V-5 | INFO | Das KDoc von `ObjectProcessObjectCommands` zählt die Abweisungen mit Ereignis auf und nennt `POLICY_UNAVAILABLE` eines aktiven Modells ohne gebundene Prüfung nicht ausdrücklich; der Code erfasst dafür ein Ereignis, der Fall „ohne gebundene Pruefung weist ein aktives Modell eine Aenderung ab“ prüft es. | `AGENTS.md` §3.7 | `ObjectProcessObjectCommands.kt` · „Ein Ereignis `REJECTED` tragen `CAUSES_MISSING`, …“ | — |
| V-6 | INFO | Die eigene Prüfung `OBJECT_NOT_FOUND` in `prepare` ist äquivalent zur Prüfung in `EngineObjectWriter.currentObject` (V4 bleibt grün mit demselben Code und Ereignis); keine Lücke der Fälle. | — | `ObjectProcessObjectCommands.kt` · `?: throw rejection.of(ErrorCode.OBJECT_NOT_FOUND)` | — |

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| a) `fields` allein `typeId`/`objectId`, `properties` Pflicht und nicht leer, Prüfung mit `blf-rules` gegen den Snapshot | bestätigt | `DECLARATIONS`; `RulePackageReader.properties`; `RuleChecker.propertyError`; Fälle in `ObjectCommandCheckTest` (U1 bis U9), „ein Stand mit properties laedt nach einer Schemaaenderung nicht“ (U12); Mutationen M4, M5n, M6n, M11, M12n, M13n, V9, V10 rot |
| b) Übergabeform `properties.<attributeId>`, `Map<name, ObjectValue>`, `Integer` an `DECIMAL`, Abweisung von `PseudonymizedValue`/`UndeterminedValue` | bestätigt | `Process.kt`, `ProcessCandidates.kt`, Signaturstand; „gleich ist der Wert des Attributtyps …“, „eine unpassende Wertform …“; M1b, V2 rot |
| c) kein Entfernen, berechnet, pseudonymisiert nie `NO_EFFECT`, `expectedVersion` unter der Sperre, `schemaVersion` des Snapshots | bestätigt | `EngineObjectWriter.open(…, processCommand)`; Fälle H1, H2, H7, H13; M3, V3, V6, V7 rot |
| d) jedes Attribut ein Feld, auch in `fieldDependencies` | bestätigt | `ProcessStepEvaluationTest` „Objektbefehl nennt je Attribut ein Feld …“; M19 rot |
| e) E2E-055 nennt `title` unter `properties` | bestätigt (Satz der Spec); formaler Bericht bei slice-463 | SPEC-085 E2E-055; `OBJECT_NOT_FOUND` im Fall H10 |
| Liefer-Punkt Handler und Fälle in `make test` | bestätigt | eigene Klasse `ObjectProcessObjectCommands`, `ObjectComponent` gibt weiter; Komposition bindet beide (`ProzessBefehleKompositionTest`, V1 rot); Matrix H1 bis H24 und K1 bis K3 mit Fall; K4 (`FAILED` ohne Wiederholung) ist Kernverhalten für jeden Code (`ProcessKernelTest`) |
| Liefer-Punkt Durchstich | **nicht bestätigt** | V-1; Fallback-Probe gerechnet und stimmig (unten) |
| Zustands- und Satztabelle vor dem Code | bestätigt | `3d6e3c786` vor `b8ffa855e` |
| Tags, `make spec-abdeckung` Exit 0, Matrix nach dem letzten Merge von `main` | Tags bestätigt; Matrix offen | Matrix in `6c39ccbff` vor dem Merge von `main`; nach dem Merge an der Closure neu erzeugen |
| Nutzerdoku `properties`, Beispiel `UPDATE_OBJECT`, Grenze in `harness/sensors/durchstich.md` | bestätigt | Beispiel wortgleich im Fall „das Beispiel mit UPDATE_OBJECT aus der Nutzerdokumentation …“; Sätze gegen SPEC-401 Nr. 1 e) und SPEC-463 Nr. 5 gelesen |
| `make stempel-check` ohne Integrationseinheit ohne Stempel | **offen** | V-2 |
| E2E-Targets an der Closure | offen (Closure) | Auslöser unten |
| `make gates` grün | bestätigt am Beleg | `gates8` auf `d1d7220e6`, Exit 0 |
| Review mit Report | bestätigt | Report mit Nachschau; N-1 geschlossen in `d1d7220e6` (M23, M24 rot) |
| Doku-Update öffentlicher Vertrag | bestätigt | `tools/repo/ports/signaturstand.txt`, `make port-signaturen-check` in `make gates` |
| Closure-Notiz, Register, Risiken, Paarungen | offen (Closure) | — |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger:** Keine DoD-Zeile sagt zu, was §1 ausschließt
(Activity, Standwahl-Positionen, Writer der Pseudonymisierung, Operatoren, Validierungsregeln, Urheber über
Relationspfade, formaler E2E-Bericht). Der Durchstich-Punkt übernimmt die Fallback-Probe aus slice-543 ausdrücklich.

## Spezifikation, Lastenheft und ADRs

- **Spec-Commit `94aafba23`:** Er ändert allein SPEC-401 Nr. 4 h) und die Historie, ohne ADR-, Slice- oder
  Wellenbezug. Gegen [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary (Hintergrundverarbeitung)“
  keine neue Zusage und kein Widerspruch: Abweisung von N und gleicher Commit wie O allein gelten für jede Befehlsart;
  dass N ohne die Prüfung `NO_EFFECT` wäre, ist an `ASSIGN_ROLE` gebunden. Er stimmt mit SPEC-386 Nr. 4.
- **[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)**
  „Boundary (Hintergrundverarbeitung)“ nennt einen Prozess, der eine Beziehung anlegt; die Objektfälle tragen
  dieselbe Kennung als Schwesterfall mit rechtewirksamem Attribut. Das wörtliche Kriterium halten die Beziehungsfälle
  aus slice-380. Kein Befund.
- **[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md):**
  Der Rechtevergleich läuft in `prepare` vor `NO_EFFECT` (M2 rot, V13 rot); ohne gebundene Prüfung gilt H19 als
  akzeptiertes Negativ.
- **[ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md)**
  Nr. 4: Die Befehle nennen den Typ, die Übergabe prüft Namen und Typen der Attribute; die Frage an den Port bei
  geschützten Merkmalen ist nicht gebaut (V-3).
- **[ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md):**
  Signaturstand nachgezogen.
- **[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md):**
  Tags gegen Rumpf gelesen, ohne Befund.

## Pflichtfälle Schritt für Schritt

**Durchstich, zugunsten einer anderen Person** (`background-object-other`): Aufbau mit fünf Objekten über den Port
(siehe V-1), Prüfobjekt `vorher` mit `LINK` auf die zweite Identität. Der Handelnde setzt `x_department` der zweiten
Identität (`OBJECT_UPDATE` 1); die erste Instanz liest das noch unberechnete `x_display_name` und endet `COMPLETED`.
Die Neuberechnung schreibt `x_display_name` zurück (`OBJECT_UPDATE` 2) und löst die zweite Instanz mit dem Handelnden
als Urheber aus. `UPDATE_OBJECT` setzt `name` auf `TEAM_VALUE`: Leserecht für die zweite Identität, keines für den
Handelnden, `EXECUTED` (`OBJECT_UPDATE` 3). `CREATE_OBJECT` legt ein Objekt ohne `LINK` an, `EXECUTED`. Status,
`OBJECT_UPDATE` und `name` des Prüfobjekts stimmen; `probeNames` und `OBJECT_CREATE` nicht (V-1).

**Durchstich, zugunsten der auslösenden Person** (`background-object-own`): wie oben mit `LINK` auf die Identität des
Handelnden. `UPDATE_OBJECT` gäbe ihm das Leserecht: `OWN_ADVANTAGE_REJECTED`, ein `OBJECT_UPDATE` `REJECTED`, Instanz
`FAILED` ohne Wiederholung (SPEC-401 Nr. 3 e) (3)); O und N sind gleich, es gibt keinen Rückgriff; `CREATE_OBJECT`
wird nicht erreicht. Status und `OBJECT_UPDATE` stimmen; `probeNames` und `OBJECT_CREATE` nicht (V-1).

**Fallback-Probe mit `UPDATE_OBJECT`:** P2 setzt `x_target` auf A (→ D), Instanz I mit {P2}; P1 ohne Identität setzt
`x_target` auf B (→ `own`), I' wird verschoben. O nennt A, N nennt B; das Befehlsobjekt von N ist keine Identität,
also wirkt N (Nr. 4 c)) mit {P2, P1}. `name` `offen` an B gibt `own` das Leserecht: `prepare` von N weist ab, ohne
Zustand. Rückgriff auf O: A Version 2, `name` `offen`, Tokenform gleich, Referenzzahl 2; B Version 1, `zu`,
Referenzzahl 1; ein `OBJECT_UPDATE` `EXECUTED`, ein Outbox-Eintrag, ein Schritt des Rechtezählers; dazu
`PROCESS_STEP_SELECTION` `EXECUTED` mit `OWN_ADVANTAGE_FALLBACK`. Der Lauf ohne Fremdänderung ergibt denselben Commit
ohne Auswahl. Die Erwartungen im Fall sind Zuwächse ab `auditsBefore`, `eventsBefore`, `rightsBefore` und stimmen
mit der Rechnung und §3. Beobachtet ist der Fall erst an der Closure.

## Mutationen

**Belege des Implementers gegen den Endstand:** M1 übersetzte nicht und ist durch M1b ersetzt; M7 ist äquivalent
(`CAUSES_MISSING` läuft als auditierte Abweisung, nicht über `WITHOUT_EVENT`) und durch M7c ersetzt; M12b ist durch
M12n ersetzt. M7b, M9 und M21 greifen am Endstand nicht mehr (Muster nach `8edda9149` bzw. der Umbenennung); ihren
Gegenstand fahren V2, V1 und V3 neu. Alle übrigen Muster greifen am Endstand und waren rot.

**Eigene Mutationen am Endstand:**

| Mutation | Stelle | Ergebnis |
|---|---|---|
| V1 | Sperrwahl der Objektbefehle in der Komposition entfernt | rot: „der Prozesskern bindet die Objektbefehle mit ihrer Sperrwahl“ |
| V2 | `SCHEMA_VALIDATION_FAILED` aus `WITHOUT_EVENT` | rot: „Felder ausserhalb der Form …“, „eine unpassende Wertform …“ |
| V3 | `PSEUDONYMIZATION_UNAVAILABLE` aus `WITHOUT_EVENT` | rot: „ein pseudonymisiertes Attribut ist nie NO_EFFECT“ |
| V4 | eigene Prüfung `OBJECT_NOT_FOUND` entfernt | grün, äquivalent (V-6) |
| V5 | Prüfung des verwalteten Typs entfernt | rot: „verwalteter Typ, fehlendes Objekt …“ |
| V6 | Version unter der Sperre durch 1 ersetzt | rot: drei Fälle |
| V7 | `forced` für jedes genannte Attribut | rot: vier Fälle |
| V8 | Sperrwahl stets `SHARED` | rot: „die Sperrwahl folgt den genannten Attributen“ |
| V9 | `typeId` außerhalb von `schemaRefs` zugelassen | rot: „typeId ausserhalb von Literal, Register und schemaRefs …“ |
| V10 | `properties` an anderem Befehl zugelassen | rot: „properties an einem anderen Befehl weist das Lesen ab“ |
| V11 | leeres `properties` am Handler zugelassen | rot: „Felder ausserhalb der Form …“ |
| V12 | auslösende Urheber leer | rot: zwei Fälle |
| V13 | `NO_EFFECT` nie | rot: vier Fälle |

## Frage des Implementers: `AssignmentGate`

Gegen die Spezifikation: `records.update` und `relations.delete` liefern bei abweichender Version `false` ohne Code
(SPEC-441 Nr. 4 b)); `AssignmentGate` wirft dann aus `check` eine Ausnahme ohne Code. SPEC-401 Nr. 3 e) zählt als
Abweisung allein Codes, die ein Port meldet; ein `false` ist keiner. Das ist also keine Abweisung, sondern ein
gescheiterter Versuch nach `retryPolicy`; für `APPLY_COMMAND` ist die Folge ohnehin dieselbe (Nr. 3 e) (3) letzter
Satz). Unklar ist die Spezifikation an einer Nachbarstelle: SPEC-441 Nr. 4 c) verlangt, dass die Befehle eines
Prozesses eine `StoreViolation` mit ihrem Code weitergeben, SPEC-401 Nr. 3 e) nennt aber allein den „Objekt- oder
Relationsport des Handlers“. Ob `RELATION_INVALID` oder `UNIQUENESS_VIOLATED` aus `relations.insert` bzw. eine
`RecordViolation` aus `records.insert` in `AssignmentGate.write` eine Abweisung ist, entscheidet der Architect. Es
betrifft nicht den Gegenstand dieses Slice (§1).

## E2E-Auslöser an der Closure

Der Diff ändert Dateien unter `referenzanwendung/` (Komposition `Basiskomposition.kt`, `src/test/`, Quellsatz der E2E
`src/durchstich/`), Auslöser nach SPEC-542 Anm. 10 Nr. 7. Die Closure fährt nacheinander auf dem Stand für `main`
`make e2e-embedded` und `make keycloak-e2e-embedded`
([ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
Vor `make e2e-embedded` ist V-1 zu schließen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Erwartung über den Bestand des Mandanten statt über den Zuwachs des Falls · Übergabe
ohne konkreten Satz beim Träger · Plan-Tabelle nicht nachgezogen

## Verdikt

**Nicht abschlussbereit.** Blockierend ist V-1: Der Liefer-Punkt Durchstich ist nicht bestätigt, beide neuen
Objektfälle enden gerechnet rot. Die Korrektur gehört in diesen Slice (Implementer); die Nachverifikation prüft die
ganze Klasse, also jede Erwartung der neuen Durchstich-Fälle auf Bestand des Aufbaus. V-2 ist Closure-Pflicht
(`make integration-test`, Stempel im Commit), V-3 geht an den Planner, V-4 an den Implementer; V-5 und V-6 ohne
erwartete Aktion. Die Frage zu `StoreViolation` in `AssignmentGate` geht an den Architect und blockiert nicht.
