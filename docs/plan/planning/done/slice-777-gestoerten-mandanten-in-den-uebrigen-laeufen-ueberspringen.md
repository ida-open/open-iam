# Slice slice-777: Gestörten Mandanten in den übrigen Läufen überspringen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-486` Nr. 1 a) bis c), Nr. 3, Nr. 4 und Nr. 5 · `SPEC-531` Nr. 1 · `SPEC-492` Nr. 3 e) ·
`SPEC-455` Nr. 2 b) · `SPEC-128` · `SPEC-1011` · `SPEC-1012` — vor dem Bau festgelegt, im Slice nicht geändert.

**Verantwortlich:** Codex (slice-777)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Scheitert die Hintergrundarbeit eines Mandanten in der Neuberechnung, beim Nachholen, bei der Aktivierung, der
Verarbeitung von Ereignissen, der Pseudonymisierung oder der Provisionierung, laufen die übrigen Mandanten weiter,
und der Betreiber erfährt es.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-775-plan-review.md)): Teil aus
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md), das den Prozesskern
trägt.

**Ist, gelesen am 2026-12-25** auf `main` und auf dem Zweig von
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md): Jeder Lauf fängt je Mandant
allein `PERSISTENCE_UNAVAILABLE`; jeder andere Fehler verlässt die Schleife.

| Lauf | Befund |
|---|---|
| `RECALCULATION_CATCHUP` | betroffen: lädt die aktiven Stände des Mandanten, dieselbe Schleife; auch `RULE_PACKAGE_INTEGRITY_FAILED` |
| `RECALCULATION` | Auftrag selbst nicht, sein Fehler wird gebucht; betroffen allein die Prüfung nach dem letzten Versuch bei einem Code, den sie nicht kennt |
| `RULE_ACTIVATION`, `EVENT_PROCESSING`, `PROVISIONING_ORDER` | ein nicht ladbarer Stand hält sie nicht an; dieselbe Schleife |
| `PSEUDONYMIZATION_RUN` ([slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)) | betroffen allein bei einem Code außer `PERSISTENCE_UNAVAILABLE`: dieselbe Schleife. Ein Ausfall des Schlüsselanbieters ist abgefangen. |

Die Umsetzungen in `blf-engine`, `blf-security` und `open-iam-provisioning` rufen `TenantRun` aus `blf-model`
([slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md)); ihre eigenen Schleifen
entfallen. Kein
Modul bildet Drossel, Ursache oder Abbruch selbst.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Lauf des Prozesskerns und keine nicht ladbare Instanz —
  [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md).
- Kein Wiederanlauf nach `java.lang.Error` und kein Lauf der übrigen Mandanten nach einem `Error` —
  [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
- An `RULE_ACTIVATION` und `PROVISIONING_ORDER` ändert sich allein der Lauf über alle Mandanten und die Meldung; ihre
  Buchung je Einheit bleibt. `RuleActivationWork` reicht dafür den Code des nicht ladbaren Stands an `TenantRun` statt
  ihn selbst in `PERSISTENCE_UNAVAILABLE` umzusetzen; das Ereignis der Abweisung bleibt.
- Keine Trennung je Paket bei `RECALCULATION_CATCHUP`: Ein Eintrag legt die Aufgaben aller Pakete zusammen an.
- Keine Meldung je Mandant, wenn schon das Lesen der Mandantenliste scheitert; der Aufrufer erhält den Fehler.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Trennung:** Ein scheiternder Mandant hält in keinem der Läufe einen anderen auf, auch nicht durch den Abstand
      des Workers; der Aufruf endet dann mit `PERSISTENCE_UNAVAILABLE` (M7, M8, M13 und M15).
- [x] **Meldung:** Der Betreiber sieht je Lauf den scheiternden Mandanten mit Code, ohne Inhalt; auch das Log des
      `ProvisioningWorker` nennt keinen (M8, M17).
- [x] **Anleitung:** `docs/user/auftraege-und-warteschlangen.md` nennt die Meldung für alle Läufe.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RecalculationCatchup.kt`, `RecalculationRunner.kt` in `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` | update | ruft `TenantRun`; eigene Schleife über die Mandanten entfällt. Die Schleife über die Seiten in `RecalculationCatchup` bleibt samt ihrer Prüfung des Cursors aus [slice-783](../done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md) |
| `RuleActivationWork.kt` in `blf-engine`, `OrderProcessor.kt` in `open-iam-provisioning` | update | ruft `TenantRun`; eigene Schleife entfällt |
| `BackgroundWorkScenarios.kt`, `MemoryBackgroundWork.kt` und `EntryViolationTest.kt` in `blf-testing` | update | Vertragsfall nach `SPEC-486` Nr. 4 (M13) |
| `EventProcessing.kt` in `blf-engine` | update | ruft `TenantRun`; eigene Schleife entfällt |
| `Basiskomposition.kt`, `BlfModelComposition.kt` | update | Beobachtungs-Adapter an alle Läufe |
| `PseudonymKeyWork.kt`, `PseudonymizationRunWorker.kt` in `blf-security` | update | ruft `TenantRun`, eigene Schleife entfällt; derselbe Abstand |
| `ProvisioningWorker.kt` | update | Log ohne Ausnahme (M17); keine eigene Zeitsteuerung, also kein Backoff |
| `provisioningBackoff` aus `blf-engine` nach `blf-model` | Umzug | `PseudonymizationRunWorker` braucht das Backoff, und `blf-security` darf nicht von `blf-engine` abhängen |
| `RecalculationWorker.kt` | update | Backoff statt Abstand nach einem gescheiterten Aufruf (M15) |
| Klassen in `blf-engine`, `blf-security` und `open-iam-provisioning` (Tests) | neu / update | Zellen der Stufe Unit |
| `docs/user/auftraege-und-warteschlangen.md` | update | Meldung |
| `ProtectedValuesFixture.kt` unter `referenzanwendung/src/durchstich/` | update | Frist in `heldAtCommit`, siehe unten |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `tools/repo/process-proof/soll.tsv`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Sollform, Stempel aus den Läufen |

**Ergänzung der betroffenen Dateien:** In §3 gehören auch die gemeinsame Laufsteuerung in `RetryPace.kt`,
`WorkBackoff.kt` im Modell, `ProvisioningWorker` samt `IamBackgroundWorkPortTest` und
`TenantFailureChecks.kt` in `blf-testing` dazu. Die Fälle der Arbeitsschleifen verwenden die vorhandenen
Aufbauten zur Einspielung und beobachten die Meldungen über den echten Port. `EntryDefect` benennt die
Verletzungen zu `BGW-SC-07`. `AuditTest`, `FehlerwegeKontoTest` und `PseudonymLaufanlageTest` prüfen die Fehlerkette.

**Ergänzung der betroffenen Dateien:** In §3 gehören auch die gemeinsame Laufsteuerung in `RetryPace.kt`,
`WorkBackoff.kt` im Modell, `ProvisioningWorker` samt `IamBackgroundWorkPortTest` und
`TenantFailureChecks.kt` in `blf-testing` dazu. Die Fälle der Arbeitsschleifen verwenden die vorhandenen
Aufbauten zur Einspielung und beobachten die Meldungen über den echten Port. `EntryDefect` benennt die
Verletzungen zu `BGW-SC-07`. `AuditTest`, `FehlerwegeKontoTest` und `PseudonymLaufanlageTest` prüfen die Fehlerkette.

**Größe:** etwa 12 Kotlin-Dateien im Hauptquelltext, dazu zwei im Testkit (Schätzung).

**Matrix nach Klassen** (Mandanten A, B und C in `ACTIVE`, aufsteigend nach Kennung, je mit einer fälligen Einheit; die
Nummern sind die aus [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M7 | `RECALCULATION_CATCHUP`, gestört ist A, B, C, je mit abgewiesenem Inhalt und mit falschem Digest; `RECALCULATION` mit einem Code, den die Prüfung nach dem letzten Versuch nicht kennt; `RULE_ACTIVATION`, `EVENT_PROCESSING` und `PROVISIONING_ORDER`, je mit einer Ausnahme ohne Fehlercode; `PSEUDONYMIZATION_RUN` mit einem Code außer `PERSISTENCE_UNAVAILABLE` | die übrigen Mandanten werden bearbeitet; der Eintrag bzw. Auftrag des gestörten bleibt; bei `PROVISIONING_ORDER` heißt der Zähler `iam.work.tenant.failed` | Unit | je Lauf: allein `PERSISTENCE_UNAVAILABLE` gefangen |
| M8 | je Umsetzung ein Fall: B scheitert mit einem Fehlercode außer `PERSISTENCE_UNAVAILABLE`, mit `ALL_TENANTS` und `TENANT` | Ende mit `PERSISTENCE_UNAVAILABLE`, bei `ALL_TENANTS` laufen A und C; Zähler, `operation` und `tenant_id` stimmen | Unit | Umsetzung umgeht `TenantRun`; reicht den falschen Zähler |
| M8 (Zusatz) | `TENANT` mit unbekanntem Mandanten; fremde Arbeit; vor `READY`, wo der Lauf es prüft | `TENANT_UNKNOWN`, `SCHEMA_VALIDATION_FAILED`, `NOT_INITIALIZED` unverändert, keine Meldung | Unit | jeder Fehler wird `PERSISTENCE_UNAVAILABLE` |
| M8 (Code) | `RULE_ACTIVATION`: Der Stand eines Aktivierungsauftrags von B lädt nicht, je mit abgewiesenem Inhalt und ohne Stand | Zähler und Logeintrag nennen den Code der Abweisung; der Aufruf endet mit `PERSISTENCE_UNAVAILABLE`; genau ein Ereignis der Abweisung je Durchlauf bei abgewiesenem Inhalt | Unit | Code vor `TenantRun` umgesetzt; Ereignis fehlt |
| M13 | Vertragsfall `background-work`: Scheitern von B mit `PERSISTENCE_UNAVAILABLE`, anderem Code und ohne Code, je mit `ALL_TENANTS` und `TENANT` | wie M8 | Vertrag | eingespielte Verletzung je Mutation aus M8 außer `Error` und Ursache |
| M15 | `RecalculationWorker` je Arbeit, auch `RECALCULATION_CATCHUP` mit `catchupInterval` 1 h; `PseudonymizationRunWorker` mit `idleWait` 1 h; dazu `RecalculationWorker` mit zwei Fäden: Zwischen zwei Aufrufen der gescheiterten Arbeit liegt das Backoff, gleich welcher Faden sie ruft | wie M15 in [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) | Unit | wie dort; `RECALCULATION_CATCHUP` ausgenommen; jeder Faden führt sein eigenes Backoff |
| M17 | `ProvisioningWorker`: der Port scheitert mit einer Ursache, deren Text einen Prüfwert trägt | ein Logeintrag mit Arbeit und Code, ohne Text, Stapel und Ursache; `lastFailure` trägt die Ausnahme | Unit | Ausnahme an den Logger übergeben |

M8 gilt je Lauf: `RECALCULATION`, `RECALCULATION_CATCHUP`, `RULE_ACTIVATION`, `EVENT_PROCESSING`,
`PSEUDONYMIZATION_RUN` und `PROVISIONING_ORDER`. Fehlt bei M8 (Code) der Stand, ist der Code
`RULE_SNAPSHOT_UNAVAILABLE`. Drossel, Ursache und Abbruch belegt slice-775 an `TenantRun`.

M15 bindet zwei Fäden im selben Worker. Während der erste eine Gruppe bearbeitet, scheitert die Aktivierung auf dem
zweiten. Der zweite bleibt in der Neuberechnung gebunden. Der erste hat Restarbeit und muss die Frist der
gescheiterten Aktivierung bis zum erneuten Aufruf einhalten.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 b): jedes Scheitern, die übrigen bearbeitet, danach `PERSISTENCE_UNAVAILABLE` | M7, M8, M13 |
| `SPEC-486` Nr. 1 b): Backoff statt Abstand nach gescheitertem Aufruf | M15; `PROVISIONING_ORDER`: Ausnahme, der Worker hat keine eigene Zeitsteuerung |
| `SPEC-486` Nr. 1 b): Ausnahme als Ursache, in keinem Log | M17; an `TenantRun`: Ausnahme, [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) M8, M9 |
| `SPEC-486` Nr. 1 b): Abbruch des Fadens; `DELETED` während des Aufrufs | Ausnahme: [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) M16; M8 |
| `SPEC-486` Nr. 1 c), `SPEC-1011`, `SPEC-1012`: Signal; Häufigkeit | M8, M8 (Code), M7; Ausnahme: [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) M9 |
| `SPEC-486` Nr. 3: allein die genannten Codes verlassen den Port | M7, M8, M13 |
| `SPEC-486` Nr. 4: Vertragsfall | M13 |
| `SPEC-486` Nr. 5: `Error` unverändert | Ausnahme: [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) M8; Behandlung im Worker [slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) |
| `SPEC-492` Nr. 3 e): Trennung je Zeile bei `EVENT_PROCESSING` | Ausnahme: Bestand, unverändert; der Lauf über die Mandanten M7 |
| Läufe des Prozesskerns | Ausnahme: [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) |
| DoD Trennung / Meldung / Anleitung | M7, M8, M13, M15 / M8, M17 / Review |

**Frist in `heldAtCommit`,** übernommen aus der
[Nachschau](../../../reviews/2026-12-25-slice-280-775-nachschau.md) zu slice-280 und slice-775, F-1: Endet der Halter
nicht und erreicht er auch keinen Commit nach einer Schreibung, etwa weil er auf eine Sperre der Datenbank wartet, läuft
die Schleife ohne Frist. Vor die Schleife kommt
`val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS)`, die Schleife lautet dann:

```kotlin
            while (!paused.await(20, TimeUnit.MILLISECONDS)) {
                if (holder.isDone) {
                    holder.join()
                    error("Halter endete ohne Schreibung")
                }
                check(System.nanoTime() < limit) { "Halter erreicht keinen Commit" }
            }
```

Die Datei ist eine Testquelle der Stufe E2E und damit ein Auslöser der E2E-Targets. Das ändert hier nichts: Der Slice
ändert mit der Komposition ohnehin einen.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `IamBackgroundWorkPortTest` „ein anderer Fehler als PERSISTENCE_UNAVAILABLE bei einem Mandanten endet ALL_TENANTS mit diesem Fehler“ | `IamBackgroundWorkPortTest` „ALL_TENANTS meldet den anderen Fehlercode des Mandanten und endet mit PERSISTENCE_UNAVAILABLE“ | Ziel hält alles |

Der Fall prüft den Code des Mandanten an der Ursache und am Signal und den Code des Aufrufs getrennt.
Die bisherigen Fälle zum fehlgeschlagenen Audit, zum fehlerhaften Übergang und zur Run-Anlage prüfen den
ursprünglichen Fehler als Ursache des Portfehlers, ihre übrigen Aussagen bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md),
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegen in `done/`; kein Slice in
`in-progress/` nennt in §3 `RecalculationRunner.kt` (Ort: die Pläne in `in-progress/`). Die
[Nachschau](../../../reviews/2026-12-25-slice-777-plan-nachschau.md)
dieses Plans ist eingearbeitet. Der Nutzer hat den
Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach dieser Nachschau.

**Berührungen:** [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md)
ändern `RecalculationRunner.kt`. slice-642
reicht dort ebenfalls den Beobachtungs-Adapter an; wer zweiter ist, nutzt ihn. slice-642 wartet nicht auf diesen Slice.
[slice-776](../in-progress/slice-776-driving-ports-im-kontext-einer-activity-sperren.md)
prüft am Anfang jeder Operation `runDue` den
Kontext einer Activity. Beide laufen nacheinander, gleich in welcher Folge; die Prüfung steht vor `TenantRun`.
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) und
[slice-788](../done/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md)
ändern `OrderProcessor.kt`;
sie laufen nicht neben diesem Slice, nach Möglichkeit liegt slice-785 davor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `open-iam-provisioning` mit M17 geht als eigener Slice danach.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die `SPEC-486` Nr. 1 b) und c) oder `SPEC-124` nicht
  nennt; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Form von `TenantRun`** — **Ausgang:** entfallen. `one` und `all` tragen die beiden Aufrufarten.
  Die Prozessarbeit nutzt dieselbe Schnittstelle.
- **Fehler eines Mandanten hält folgende Mandanten auf** — **Ausgang:** entfallen. M8 und M13 belegen den
  Durchlauf bis zum dritten Mandanten trotz des Fehlers beim zweiten. M15 belegt die gemeinsame Wartefrist.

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

**Ergebnis.** Scheitert ein Mandant, bearbeiten die Läufe die übrigen Mandanten weiter. Der Aufrufer erhält
`PERSISTENCE_UNAVAILABLE`. Zähler und Meldung nennen den ursprünglichen Fehlercode. Die
[Nachschau](../../../reviews/2026-12-28-slice-777-nachschau.md) schließt F-1, die
[Nachverifikation](../../../reviews/2026-12-28-slice-777-nachverifikation.md) schließt V-1. Die
[Validierung](../../../reviews/2026-12-28-slice-777-validierung.md) bestätigt den Betreiberbedarf.
Der [Erstbericht](../../../reviews/2026-12-28-slice-777-review.md) und die
[Verifikation](../../../reviews/2026-12-28-slice-777-verifikation.md) belegen beide Lücken.
Die persönliche Abnahme liegt beim Betreiber. Die Fehlerbehandlung bei `java.lang.Error` folgt mit
[slice-567](../in-progress/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).

Auf `main` bestand `make gates` auf `ac70df6ab` mit Exit 0.

**Abschlussläufe.** Auf `0b38c7447` endeten `make gates spec-abdeckung stempel-check` und danach
`make integration-test` mit Exit 0. Die erneute Prüfung mit `make stempel-check spec-abdeckung` bestätigte alle
Stempel. `b0eb2d31f` trägt die drei erneuerten Integrationsstempel und die Matrix.

| Target | Commit | Exit | Laufzeit |
|---|---|---|---|
| `make e2e-embedded` | `b0eb2d31f` | 0 | 1361,512 s |
| `make keycloak-e2e-embedded` | `ac70df6ab` | 0 | 184 s |

Von `b0eb2d31f` bis `ac70df6ab` änderten sich `harness/README.md` und `harness/sensors/test.md`.
Beide beschreiben die Unit-Fälle zur Mandantentrennung und zum Backoff. Damit gilt die Ausnahme
aus `SPEC-542` Anm. 10 Nr. 6.

Der Host hat 20 logische CPUs und 31 GiB RAM. Nach Abzug von zwei Kernen und 2 GiB blieben 18 Kerne und
29 GiB. Embedded prüfte 392 Fälle mit 300 % CPU, 3 GiB RAM, 0 Swap und 3600 s Zeitlimit. PostgreSQL erhielt
200 % und 1 GiB, jedes der vier Archivdienste 100 % und 512 MiB. Embedded teilte das Zeitfenster abschnittsweise
mit den Embedded-Proben von slice-736, der Integration von slice-739 und dessen Embedded-Lauf.
Die Arbeitsbäume, Gradle-Verzeichnisse und Compose-Projekte waren getrennt.
Keycloak fuhr 15 Fälle mit 300 % CPU, 3 GiB RAM, 0 Swap und 3600 s Zeitlimit. Zum Prozess kamen PostgreSQL mit
200 % und 1 GiB, Keycloak mit 200 % und 1536 MiB und zwei Archive mit je 100 % und 512 MiB. Parallel liefen
`make test` in der Mutationskopie von slice-446 und `make gates spec-abdeckung` in slice-739.
Der E2E-Beleg folgt [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
und [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md).

Die [Messung](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-777.md)
zu `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` geht in die Abwägung von T3 ein.
Die Closure von [wave-004-kern](../wave-004-kern.md) prüft T3 und die drei Paarungen.

**Steering-Loop.** Die
[Beobachtung](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-777.md)
zu `BEO-ALL/tragende-stelle-ohne-fall` betrifft die Wahl von Faden und Aufrufart.
Der Fall zu M15 bindet den zweiten Faden nach dem Fehlschlag. Nur der erste Faden kann die Arbeit erneut aufrufen.
Der Fall zu M8 löst den Schemafehler im Einzelaufruf aus und prüft Zähler, Meldung, Ursache und Portcode getrennt.

**Lerneintrag.** Die Mutation einer gemeinsamen Frist braucht einen Fehler in einem Faden und den erneuten
Aufruf im anderen. Die Mutationen von Zähler und Meldung treffen jeden Geltungsbereich einzeln.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-model`, `blf-engine`,
`blf-security`, `open-iam-provisioning`, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
