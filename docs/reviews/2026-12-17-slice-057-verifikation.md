# Review-Report: slice-057 Verifikation — 2026-12-17

**Review-Art:** Verifikation (Modul 11) — Konformität gegen die Definition of Done von Teil a) „Instanzgrundlage“ und
die Entscheidungen des Plans (§1, §2, §3, §6), dazu Plan gegen Code; nicht der Diff gegen Plan und Hard Rules, den das
Review trägt.

**Gegenstand:** slice-057, Zweig `slice-057`, Stand `445c3296c` (letzter Merge von `main` = `5ef13f637`). `main` steht
inzwischen auf `ee8e28ce8`; den Merge macht die Closure.

**Skill:** keiner — Rollen-Typ `.claude/agents/verifier.md`, frischer Kontext
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- slice-057 (Plan am Stand `445c3296c`: §1, DoD, §3 mit Satztabelle, „Sperrfolge je Weg“, „Ereignisversion, streng
  gelesen“, „Nicht lesbarer Inhalt am Prozesskern“, „Rest zu …“, §6)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse); `SPEC-003`, `SPEC-124`,
  `SPEC-386` Nr. 6, `SPEC-429` Nr. 6, `SPEC-454` Nr. 11, `SPEC-456` Nr. 5 a), `SPEC-465` Nr. 1 und Nr. 4, `SPEC-542`
  Anm. 10 Nr. 1 und Nr. 7
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1,
  [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5,
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15, slice-543
- Hauptcode: `ProcessKernel`, `ProcessInstances`, `EventTrigger`, `UnreadableEvent`, `BrokerMessageIntake`,
  `BrokerIntakeBinding`, `CalculationEvent` (zum Vergleich), Schema `blf-process.yaml`, Migrationspaar
  `process-start-key-upgrade`, Nachschritt `postgresql-process-start-key.sql`
- Testquellen: `ProcessKernelGrundlageTest`, `ProcessInstancesTest`, `EventTriggerTest`, `ProcessBrokerIntakeTest`,
  `NeutralesUpgradeIntegrationTest`, `PostgresRecordMigrationIntegrationTest`, die Umschläge unter
  `referenzanwendung/src/durchstich/`
- Reviews vom 2026-12-09 und 2026-12-17 (Code-Review und Nachschau N-1 bis N-4)

---

## Findings

Form nach §Output-Schema des Reviewer-Skills, je Finding als Liste (die Tabelle der Vorlage hielte die Zeilengrenze
von 120 Zeichen nicht).

**V-1 · LOW · Ein geänderter Integrationsfall prüft den Startschlüssel ohne `@spec`**

- quelle: DoD von slice-057, Abnahmepflicht „Tags“ („Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft“)
- pfad: `PostgresRecordMigrationIntegrationTest.kt` · Fall
  `Vorschritt und neutrales Prozessupgrade ergeben den Katalog einer Neuinstallation`
- befund: Der Diff ändert den Rumpf: Er fährt beide Prozess-Hinwege mit dem Nachschritt und prüft
  `assertEquals("""["ordinary","test","$TRIGGER"]""", migratedProcess["start_key"])` sowie SQL-NULL der neuen Spalten,
  also `SPEC-454` Nr. 11. Die Datei trägt kein einziges `@spec`; der Fall hat kein KDoc. `make spec-abdeckung` meldet
  dazu keinen Befund, weil ein fehlender Tag keiner ist.
- verifizierbar: ja — `grep -c '@spec'` auf die Datei ergibt 0
- klasse: Geänderter Fall ohne Tag

**V-2 · LOW · Die committete Matrix ist älter als die letzten Stempel**

- quelle: DoD von slice-057, Abnahmepflicht „Tags“ (Matrix „erzeugt nach dem letzten Merge von `main`“); Nachschau N-4
- pfad: `docs/developer/spec-abdeckung.md` am Stand `445c3296c` (erzeugt in `e9463d3b1`) · Abschnitt der
  Integrationseinheiten
- befund: Die Matrix zeigt `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`
  und `integration-open-iam-connector-keycloak-jdk21` als „nicht bewertet · Eingangshash weicht ab“. Nach ihr kamen
  `59984416c` (Hauptcode `EventTrigger`) und die Stempel `daaa76570`, `445c3296c`. `make spec-abdeckung` am Stand
  `445c3296c` ändert genau diese drei Zeilen zu „Einheit PASS“ mit Stempel und sonst nichts. Dazu steht der Merge von
  `main` (`ee8e28ce8`, 44 Commits, darunter `spec/specification.md`) noch aus; nach ihm ist die Matrix ohnehin neu zu
  erzeugen.
- verifizierbar: ja — `make spec-abdeckung` am Stand `445c3296c`, danach `git diff docs/developer/spec-abdeckung.md`
- klasse: Matrix vor den letzten Stempeln erzeugt

**V-3 · LOW · Die Prozessrolle nimmt eine UUID in Großschreibung an, die Neuberechnung weist sie als `unreadable` ab**

- quelle: `SPEC-429` Nr. 6; Nachschau N-2 (verlangte Abdeckung der Klasse: „derselbe Ausgang wie bei der Rolle
  `recalculation`“)
- pfad: `EventTrigger.kt` · `if (!id.toString().equals(text, ignoreCase = true)) throw UnreadableEvent(field)`;
  zum Vergleich `CalculationEvent.kt` · `if (id.toString() != text) reject(IntakeRejection.UNREADABLE)`
- befund: Für `aggregateId` eines `ObjectChanged.v2` mit Hexziffern in Großschreibung legt die Rolle `process` eine
  Instanz an, die Rolle `recalculation` quittiert dieselbe Nachricht als nicht lesbar. `SPEC-465` Nr. 1 legt die
  Schreibweise im Umschlag nicht fest; über `OutboxEventWriter` entsteht so eine Zeile nicht, und der Prüfwert bindet
  die Nachricht an die Zeile. Erreichbar ist der Weg nur über einen Fehler des Schreibers, wie das Szenario von N-2.
- verifizierbar: ja — Fall in `EventTriggerTest` mit `aggregateId` in Großschreibung, erwartet `UnreadableEvent`
- klasse: Fehlerweg am Eingang uneinheitlich zwischen zwei Rollen (wiederkehrend: Review F-2, Nachschau N-2)

**V-4 · INFO · Kopf und Datei-Tabelle des Plans nennen nicht alles, was der Diff berührt**

- quelle: Plan gegen Code
- pfad: Plan von slice-057 · „Berührte Spec-Stellen“ und §3-Tabelle
- befund: Der Kopf nennt `SPEC-124`, `SPEC-454` Nr. 11, `SPEC-462` Nr. 2, `SPEC-386` Nr. 6 und `ARC-004`; der Code
  führt seit N-2 auch `SPEC-465` Nr. 1 und Nr. 4 und `SPEC-429` Nr. 6 aus, und §3 nennt sie im Text. Die §3-Tabelle
  nennt `BrokerIntakeBinding.kt` nicht; der Diff ändert dort allein das KDoc von `receive`.
- verifizierbar: ja — `git diff --stat 5ef13f637...445c3296c`
- klasse: Kopf des Plans nach Nachschau nicht nachgezogen

**V-5 · INFO · Ein Fall mit `@spec SPEC-456 Nr. 5 a)` baut eine Grundlage, die Nr. 5 a) ausschließt**

- quelle: `AGENTS.md` §3.7, letzter Absatz; `SPEC-456` Nr. 5 a)
- pfad: `ProcessKernelGrundlageTest.kt` · `Entscheidungsgrundlage, Wegwechsel und Rueckwechsel ueberstehen Schritt und
  neue Uebernahme` · `ProcessDecisionBasis(ProcessDecisionBasis.Candidate.N, 5, listOf(...OwnOverlay(6, ...)), 7)`
- befund: Nach Nr. 5 a) ist bei N `ownOverlays` leer und `inputObjectVersion` die gesperrte Version; der Fall setzt
  N mit einer Überlagerung und 5 gegen gesperrt 7. Belegt ist, dass die gespeicherte Grundlage Schritt und neue
  Übernahme übersteht (`SPEC-124`), nicht die Form nach Nr. 5 a); die trägt `ProcessInstancesTest` mit O.
- verifizierbar: nein — die Persistenz prüft die Form nicht
- klasse: Testdaten verletzen die getaggte Festlegung

**V-6 · INFO · An der Closure laufen beide E2E-Targets**

- quelle: DoD von slice-057 („fährt die Closure jedes E2E-Target nach Nr. 1“); `SPEC-542` Anm. 10 Nr. 1 und Nr. 7
- pfad: Diff unter `referenzanwendung/src/durchstich/` (`ProzessTest.kt`, `ProzessArbeitsTest.kt`)
- befund: Der Diff ändert einen Auslöser nach Nr. 7. Die E2E-Targets nach Nr. 1 sind `make e2e-embedded` und
  `make keycloak-e2e-embedded`; der Auftrag an diese Verifikation nennt allein das erste.
- verifizierbar: ja — an der Closure
- klasse: Hinweis an die Closure

## Negativbefunde

Je Bereich ein Punkt (die Tabelle der Vorlage hielte die Zeilengrenze nicht).

- **Liefer-Punkt 1 Felder der Instanz — bestätigt.** `ProcessInstance` führt `triggerObjectVersion`, `triggerCauses`,
  `pathChanges`, `branchReturns`, `followUpOf` und `results[].processBasis`; `blf-process.yaml` die Spalten nach
  `SPEC-454` Nr. 11 in `snake_case` (`branch_returns`, `follow_up_of` als `json`). `accept` schreibt bei
  `ObjectChanged.v2` `trigger_object_version` = `aggregateVersion` des Umschlags und `trigger_causes` = die Urheber
  des Auslösers, `path_changes` 0, `branch_returns` `[]`, kein `follow_up_of`; bei anderen Typen beide Grundlagen ohne
  Wert (`takeIf`), Gegenfall `RoleAssignmentChanged.v1` mit `aggregateVersion` 3 im Umschlag. Fälle: Verbrauch eines
  Ereignisses mit weiterem Urheber (`causes` wächst, `triggerCauses` und Version bleiben), abgelaufene Lease mit neuer
  Übernahme (Felder unverändert), Doppelzustellung (Zeile unverändert), Bestandszeile ohne `path_changes` liest 0.
  `blf-api` ist im Diff nicht berührt; `ProcessExecutionRef` und `ProcessAdvance` tragen keines der Felder.
- **`aggregateVersion` nach `SPEC-465` Nr. 1 und `SPEC-003` — bestätigt.** Ganzzahl ab 1, Pflicht, aus dem Umschlag;
  `EventTriggerTest` weist fehlend, 0, −1, Text und 9.5 ab und liest 1 und 9. Alle Erzeuger in `make test`
  (`Events`, `ProcessWorld`) und unter `src/durchstich/` tragen das Feld (N-1 geschlossen: `ProzessTest`,
  `ProzessArbeitsTest`); die übrigen Durchstiche bauen ihre Zeilen über `OutboxEventWriter` oder geben sie nicht an
  den Prozesskern.
- **Abweisung `unreadable` nach `SPEC-429` Nr. 6 — bestätigt.** `UnreadableEvent` aus dem Handler einer Kernrolle
  wird in der Empfangstransaktion zu `reject(UNREADABLE)`: Rollback, `signals.rejected("unreadable", UNREADABLE)`,
  `ACKNOWLEDGE` — derselbe Weg wie `CAUSES_MISSING` aus `verify`. `ProcessBrokerIntakeTest` prüft Quittung, Zähler
  `blf.events.rejected` mit `code` und `event_type` `unreadable` und den zurückgerollten Zählerstand; dieselbe Zeile
  mit Feld wird verarbeitet. Der direkte Weg `processes.start` wirft weiter. Die Lesart steht in §3, die
  Spezifikation bleibt unverändert und deckt sie im Wortlaut („eine nicht lesbare Nachricht“). Rest: V-3.
- **Liefer-Punkt 2 `start_key` mit Upgrade — bestätigt.** `StartKey.ordinary` und `followUp` schreiben das Array über
  `CanonicalJson`; der eindeutige Index `(tenant_id, start_key)` ersetzt den über `definition_id` und
  `trigger_event_id`. Paarkette nachgerechnet: `process-waiting-upgrade/after.yaml` ist byte-gleich zu
  `process-start-key-upgrade/before.yaml`, das Paar `process-waiting-upgrade` ist unverändert, das Ausgangsmodul
  gleicht `blf-process.yaml` von `5ef13f637`, die Modulkopie unter `referenzschema` der Ressource. Der Nachschritt
  setzt `["ordinary",definitionId,triggerEventId]` per `to_json` allein für Zeilen ohne Schlüssel;
  `NeutralesUpgradeIntegrationTest` hält das gegen `CanonicalJson` mit `"`, `\`, U+0001 und `ä` in der Definition,
  dazu SQL-NULL für Version, Urheber, Wegwechsel, Rückwechsel und Folgeanlage, die Koexistenz einer Folgeanlage mit
  derselben Triggerkennung und `blf_process_instance_start` bei wiederholter Folgeanlage und wiederholtem
  gewöhnlichen Schlüssel. Der Integrationsstempel `integration-blf-persistence-postgresql-jdk21` ist gültig (unten);
  den Docker-Lauf habe ich nicht wiederholt.
- **Liefer-Punkt 3 `EXCLUSIVE` — bestätigt, Sperrfolge je Weg nachgerechnet.** Folge nach `SPEC-386` Nr. 6:
  `claimDue` Zähler `SHARED`, Mandant `SHARED`, `clearCommands` aller terminalen Kandidaten, dann `lockUnchanged` je
  Kandidat, sortiert nach dem Text der UUID (gleich der Byteordnung von `uuid` in PostgreSQL); `advance` Zähler,
  Mandant, Lesen ohne Sperre, Schlüssel, Instanz; `finishExpiredLease` Zähler, Mandant, Lesen ohne Sperre, Schlüssel,
  Instanz, Schreiben, danach Audit; `enqueueCancellation` allein die Instanz, die Sperren davor nimmt der Aufrufer.
  `lockUnchanged` liest `EXCLUSIVE` und wirft `CONFLICT`, wenn der gesperrte Stand vom gelesenen abweicht; die drei
  Vergleichsfälle ändern allein Felder außerhalb des Compare-and-Set (`step_attempts`, `lease_until`), sodass nur der
  Vergleich sie erkennt. Die KDocs dieser Fälle nennen jetzt den gebauten Aufbau (N-3 geschlossen).
- **Mutationen — selbst gefahren** in einem eigenen Arbeitsbaum am Stand `445c3296c` außerhalb des Repos, gedeckelt
  (`systemd-run`, 6 GB), je allein `ProcessKernelGrundlageTest` (15 Fälle) und `ProcessBrokerIntakeTest`, Exit 1:
  M1 (Sortierung in `claimDue` entfernt) → rot genau
  `die Uebernahme mehrerer Instanzen sperrt sie aufsteigend nach instanceId` (Zeile 432); M2 (Fang von
  `UnreadableEvent` in `BrokerMessageIntake` auf eine fremde Ausnahme umgelenkt) → rot genau
  `ein Umschlag ohne aggregateVersion wird auf dem Brokerweg der Prozessrolle als nicht lesbar abgewiesen` (Zeile 70).
  Beide Fehlschläge sind Assertions, die Kompilation lief. Baum danach entfernt.
- **Tags gegen Rümpfe — ohne Befund außer V-1 und V-5.** `SPEC-454` Nr. 11 an Sperr- und Vergleichsfällen,
  `SPEC-386` Nr. 6 an den Fällen mit Journal und am Sortierfall, `SPEC-124` an Anlage, Doppelzustellung, Verbrauch und
  Gegenfall, `SPEC-465` Nr. 1, Nr. 4 und `SPEC-429` Nr. 6 an `EventTriggerTest` und `ProcessBrokerIntakeTest`.
- **Architektur — ohne Befund.** `UnreadableEvent` liegt in `blf-model`, ist eine `IllegalArgumentException` ohne
  Import; `blf-process` und `blf-engine` binden `blf-model` bereits per `api`, kein Build-Skript im Diff, keine neue
  Kante. Der Gate-Nachweis (`gates-passed.head` = `445c3296c`, Hash des Arbeitsbaums gleich) schließt
  `make architecture-check` ein.
- **Satztabelle — bestätigt.** Sie steht in `f3ae0e993`, vor dem ersten Code-Commit `200291fa3`; jeder Satz von
  `SPEC-124` und `SPEC-454` Nr. 11 hat Fall, Probe oder Träger, Sätze der Standwahl nennen slice-543.
- **`make stempel-check` — selbst gefahren, Exit 0,** „Selbstprobe und Stempel gueltig“; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel. `make spec-abdeckung` Exit 0, „0 Befunde“ (Matrix danach verworfen, V-2).
- **Review — liegt vor:** Code-Review und Nachschau vom 2026-12-17, dazu das Review vom 2026-12-09.
- **Doku — bestätigt.** `registry-text-upgrade.md` beschreibt die zwei Paare in Folge und den Nachschritt in derselben
  Transaktion, wie der Integrationsfall sie fährt; `harness/sensors/integration-test.md` nennt das neue Paar.
- **Rest der Instanzsperre — wörtlich getragen.** slice-543 §1 zitiert den Satz aus `SPEC-454` Nr. 11 und nennt
  `held` vor `applyStep` und `fail` sowie `ProcessDispatch`; seine DoD verlangt je Weg einen Fall. CO-008 nennt den
  Rest im Text zu R-15 und in der Protokollzeile vom 2026-12-17. Die Auflösung von R-15 in Tabelle und Protokoll
  schreibt die Closure.
- **Risiken aus §6 — Ausgang noch offen, Sache der Closure.** Alle vier stehen auf „bei Closure“. (1) Konflikte unter
  Last: Ein beobachteter Wert liegt im Slice nicht vor; ohne Messung bleibt nur „weiter offen“ mit Träger oder
  „entfallen“ mit Grund. (2) `BEO-ALL/tragende-stelle-ohne-fall`: M1 und M2 rot gesehen, die Vergleichsfälle hat die
  Nachschau nachgerechnet. (3) Erzeuger außerhalb von `make test`: Ausgang mit dem Lauf von `make e2e-embedded`.
  (4) Fehlerweg zweier Rollen: für die Felder des Prozesskerns geschlossen, Rest V-3.
- **DoD gegen „Ausdrücklich NICHT“ — ohne Befund.** `followUpOf` und `processBasis` sind Felder ohne Befüllung durch
  den Kern; Folgeanlage, Standwahl, Wegwechsel und Eigenänderungen sind nicht gebaut. Die wiederholte Folgeanlage
  im Integrationsfall ist eine Einfügung in die Tabelle, keine Anlage durch den Kern.
- **E2E — nicht gefahren.** Auslöser nach Nr. 7 liegt vor (V-6); die Läufe gehören der Closure auf dem Stand, der
  nach `main` geht.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Geänderter Fall ohne Tag · Matrix vor den letzten Stempeln erzeugt · Fehlerweg am
Eingang uneinheitlich zwischen zwei Rollen (wiederkehrend) · Kopf des Plans nach Nachschau nicht nachgezogen ·
Testdaten verletzen die getaggte Festlegung · Hinweis an die Closure

## Verdikt

**DoD von Teil a): bestätigt** für die drei Liefer-Punkte, Satztabelle, Review, Doku und Stempel; M1 und M2 rot
gesehen. Offen und Sache der Closure: Matrix nach dem Merge von `main` neu (V-2), E2E-Läufe beider Targets (V-6),
Closure-Notiz, Register, Ausgänge der vier Risiken aus §6, die drei Paarungen und die Auflösung von R-15 in CO-008.

**Merge-blockierend:** nein.

**Wiederkehrende Klasse.** V-3 ist der dritte Befund der Klasse „Fehlerweg am Eingang uneinheitlich zwischen zwei
Rollen“ (F-2, N-2, V-3). Verlangt ist ihre vollständige Abdeckung statt einer Einzelkorrektur: Jede Prüfung, die
beide Rollen am selben Feld vornehmen, endet gleich — hier die Schreibweise der UUID in `EventTrigger.uuid` wie in
`CalculationEvent`, mit einem Fall je UUID-Feld —, oder der Ausgang von Risiko (4) nennt die Abweichung mit Wortlaut
und Träger.

**Übergabe:** V-1 und V-3 an den Implementer im Slice; V-1 ändert den Hash der Integrationseinheit der Persistenz,
danach `make integration-test-blf-persistence-postgresql` und Stempel. V-2, V-4 und V-6 an die Closure, V-5 an den
Implementer, wenn er V-1 angeht (sonst an den Nachtag-Slice). Die **Finding-Klassen** gehen in die Slice-Closure §7.
