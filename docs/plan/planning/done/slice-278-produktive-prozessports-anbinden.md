# Slice slice-278: Produktive Prozessports anbinden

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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-124` · `SPEC-454` Nr. 1–4, 7, 9–12 · `SPEC-491` · `SPEC-462` ·
`SPEC-486` · `SPEC-126` · `SPEC-288` · `SPEC-300`.

**Verantwortlich:** Codex (Zweig `slice-278`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** `blf-process` liefert gezieltes Fortschalten über `ProcessStepPort` und mandantengebundenes
Lesen über `ProcessInstanceQueryPort` aus demselben persistenten Prozesszustand.

**Abgrenzung:** Die Prozess-Engine und ihr Adapter bleiben eigener Lieferumfang. `advance` ist der interne
Rückruf des Prozess-Adapters. Die benannten Szenarien `REG-E2E-018`, `SEC-95`, `E2E-040` und `SEC-93`
bindet [slice-153](../in-progress/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
an die Kernports.
Den Rollen-Dispatch zum Prozesseingang trägt
[slice-277](../done/slice-277-produktiven-nachrichteneingang-anbinden.md). Die gemeinsame Aufnahme und
Vormerkung wartender Ereignisse nach SPEC-462 Nr. 6 gehört zum Prozesskern dieses Slice.

## 2. Definition of Done

- [x] `advance` prüft genau die referenzierte Instanz und führt höchstens einen fälligen Schritt aus.
      Tests prüfen `WAIT` mit `Clock`-Dauer, Timer, passende Warteereignisse, gültige Lease und Wiederanlauf.
      Für eine bereits abgebrochene Instanz liefert der Aufruf `DONE`. Den Aktivierungsabbruch trägt Slice 289.
- [x] `get` und `list` nutzen `process.read` und den Mandanten des Aufrufers. Tests belegen `ACCESS_DENIED`
      für fremde und unbekannte Kennungen, bedingte Sicht auf `subjectId`, UND-Filter und geordnete Pagination.
      `get` und `list` lassen Zustand und Audit unverändert.
- [x] Der lokale `PROCESS_STEP`-Pfad und `advance` nutzen dieselbe Schrittausführung. Die Komposition mit
      `ProcessExecution` liefert den dauerhaften `PROCESS_WAKE`-Pfad nach Commit und führt lokal keine Schritte aus.
      Die Vormerkung verbindet beide Konfigurationen mit derselben Korrelationssperre. Die Fälle belegen
      die Ankunft vor Instanzanlage, die passende wartende Instanz, den Fall ohne vorgezogene Instanz
      sowie Wiederholung und Ablauf. Der Dispatcher verarbeitet `WAKE` und `CANCEL` nach Commit und
      erhält einen neueren Auftrag beim verspäteten Abschluss. Slice 289 erzeugt produktiv `CANCEL`.
- [x] `make gates` grün.
- [x] Unabhängiger Review und Verifikation unter `docs/reviews/` mit geprüftem Commit.
- [x] Dokumentation angepasst, soweit ein öffentlicher Vertrag oder seine Bedienung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [ ] Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-process`: `ProcessKernel` und lokaler `ProcessWorker` | Update | Bestehendes Fencing, Wiederholungen und Schrittlogik wiederverwenden. Zieladressiertes `advance` und lokaler Batch brauchen dieselbe Schrittausführung und unterschiedliche Aufrufgrenzen. |
| `blf-process`: Instanzabfragen und Komposition | neu / Update | Lesesicht aus `blf_process_instance` über vorhandene Persistenz-, Kontext- und Policy-Ports, registriert als der vorhandene öffentliche Query-Port. |
| `blf-process`: Kern- und Porttests | Update / neu | Gezielter Einzelaufruf neben anderer fälliger Instanz, Wartefrist, veraltete Lease, Aufruf nach Abbruch, Policy-Abweisung und reine Lesesicht. |

`ProcessKernel.claim` beansprucht derzeit einen Mandanten-Batch und `step` liefert interne Ergebnisse.
`advance` braucht einen eigenen gezielten Claim und die spezifizierte Zuordnung zu `CONTINUE`, `WAIT` und
`DONE`. Der Startabgleich hält insbesondere Warte- und Branch-Semantik sowie `executionPending`
gegen die vorhandene Zustands- und Schemasicht. Die Lesesicht gibt nur die Felder aus `SPEC-491` aus.
`subjectId` folgt einer eigenen Objektleseentscheidung. `get` und `list` verändern den Zustand nicht.

**Startabgleich.** `ProcessKernel` führt `EVALUATE_RULE` und `APPLY_COMMAND` aus. `BRANCH` wird beim Einstieg
oder Schrittausgang aufgelöst. `advance` und der lokale Worker verwenden dieselbe Schrittausführung. Der gezielte Claim
ändert allein die angefragte Instanz. Lease, Versuch und Fälligkeit bleiben am Instanzdatensatz.
`BRANCH`, `WAIT_FOR_EVENT` und `WAIT_FOR_TIMER` verbrauchen keinen Versuch und brauchen keine Lease.
Der Prozesskern dieses Slice ergänzt beide Wartearten im Paketleser, im gebundenen Regelstand und in der Laufzeit.
`wait_until` hält ihre Frist und `awaited`
die vorgemerkten Ereignisse samt Verbrauch. Die neutrale Schemaressource `blf-process.yaml` erhält außerdem
`execution_pending`, den Index dafür, den Index `(correlation_id, status)` sowie die Tabellen für `ExpectedEvent`
und Korrelationssperren. Der
[Upgrade-Weg](../../../referenzanwendung/registry-text-upgrade.md#prozesswartezeiten-und-aufträge-nachrüsten)
vergleicht den mit d-migrate ergänzten Altbestand gegen den Katalog derselben Tabellen nach einem Neuaufbau.
Der `RecordStore` liefert Schlüssel- und Zeilensperre, bedingtes Schreiben, Einfügen je
Schlüssel und begrenzte Abfragen und Löschung. Die Vorsortierung der Kandidaten und die Sperrfolge gelten auch
bei der Instanzanlage und bei der Wiederaufnahme. Die Instanzabfrage nutzt den Primärschlüssel in UUID-Ordnung
und bindet Cursor und UND-Filter an dieselbe Anfrage.

Die Komposition hält `WAKE` und `CANCEL` persistent und ruft die Engine erst nach Commit auf. `PROCESS_WAKE`
wiederholt den offenen Aufruf mit Backoff und räumt allein den bestätigten Auftrag ab. Ein inzwischen auf
`CANCEL` umgestellter Auftrag bleibt erhalten. Der Kern setzt `WAKE` bei Anlage, bei passender Warteinstanz und
bei Initialisierung einer laufenden Instanz.
[Slice 289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
trägt die Abbruchentscheidung der Aktivierung, den Übergang nach `ABORTED` mit Audit und `PROCESS_ABORT`.
Er verwendet denselben Dispatcher für `CANCEL`. `advance` liefert für beendete und unbekannte Instanzen `DONE`.
Für einen unbekannten oder gelöschten Mandanten gilt `DONE`, für einen gesperrten Mandanten `WAIT` mit Backoff.
Die Herkunfts- und Kandidatenwahl bleibt bei Slice 057 nach Slice 295, die Relationenlektüre und weitere Auslöser
bei Slice 061. Slice 057 braucht für seine Verifikation das produktive `advance` und den konsumierten
Warteereignispfad aus diesem Slice.

Der Paketleser weist `EMIT_EVENT` und `INVOKE_ACTIVITY` derzeit ab. Ausführung und Nachweis liegen in
[Slice 296](../open/slice-296-deklarierte-prozessereignisse-erzeugen.md) und
[Slice 297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
Die Deklarationsbindung liegt bei Slice 289.

Der gemeinsame Prozesseingang merkt `ExpectedEvent` auch ohne wartende Instanz vor. Der kanonische
Sperrpfad ordnet Korrelationsschlüssel vor Instanzzeilen und trägt auch die Wiederaufnahme bei späterer
Instanzanlage. Bereits vorgemerkte Ereignisse lösen keine zweite dauerhafte Wirkung aus. Die Aufbewahrung
läuft über `PROCESS_CLEANUP` nach SPEC-462 Nr. 6 e). Die Fälle unterscheiden vorgemerkte Ereignisse von
den Instanzen, deren `nextRunAt` vorgezogen wird, und belegen den `PROCESS_WAKE`-Pfad mit Adapter.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet. Zustandsfelder und benötigte Persistenzoperationen sind
gegen die referenzierte Spezifikation abgeglichen. Der Plan benennt die vorhandenen und fehlenden Schrittarten,
Wartezustände, Abbruch und dauerhafte `wake`-/`cancel`-Aufrufe samt ihren Trägern.

**Rückführungen:**

- `in-progress` → `next`: Der Abgleich ergibt fehlende Zustands- oder Schrittlieferungen, die nicht mit den Ports
  zusammen lieferbar sind.
- `in-progress` → `open`: Ein zugesagter Zustandsübergang oder eine erforderliche Persistenzoperation hat keinen
  verfügbaren Träger.

## 5. Closure-Trigger

Beide Ports und die Produktionsbindung liegen auf dem Hauptzweig. Unabhängige Prüfung und grüne Gates
belegen Zustandswechsel und Lesesicht. §7 enthält den Lerneintrag. Die Ports stehen
[slice-153](../in-progress/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
für die dort genannten Szenarien zur Verfügung.

## 6. Risiken und offene Punkte

- Die bestehende Batch-Ausführung zählt bei gezieltem Wiederaufruf einen zusätzlichen Versuch.
  **Ausgang:** entfallen. PostgreSQL belegt Lease, Wiederaufnahme und die unveränderte Nachbarinstanz.
- Filter oder Cursor umgehen die Mandanten- oder Objektsicht.
  **Ausgang:** entfallen. Lesefälle belegen Mandantensicht, Objektleserecht und den an die Abfrage gebundenen Cursor.

## 7. Closure-Notiz

- **Was hat funktioniert:** Gezieltes Fortschalten und lokaler Worker verwenden denselben Schrittkern.
  Der Adapterpfad übernimmt WAKE und CANCEL nach dem Commit. Die Lesefälle belegen Filter, Sicht und Cursor.
- **Was ging anders als geplant:** Eine Kennung mit Generation trennt spätere Abschlüsse von einer neueren
  WAKE- oder CANCEL-Arbeit. Eingangsprüfung und Vormerkung teilen die Aufbewahrungsfrist.
  Prozess- und Nachholworker erhalten denselben Bereinigungsabstand aus der Referenzkomposition. Die neutrale
  Prozessmigration erhält die alte Zeile. Der neue Katalog entspricht einem frischen Aufbau.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-278-code.md),
  [Nachschau R9](../../../reviews/2026-12-09-slice-278-code-r2.md),
  [Nachschau R10](../../../reviews/2026-12-09-slice-278-code-r3.md),
  [Nachschau R11](../../../reviews/2026-12-09-slice-278-code-r4.md),
  [Merge-Nachschau](../../../reviews/2026-12-09-slice-278-code-r5.md) und
  [Migrationsnachschau](../../../reviews/2026-12-09-slice-278-code-r6.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-278-verifikation.md).
- **Steering-Loop-Eintrag:** Aufbewahrung und Bereinigungsabstand am gemeinsamen Aufbau mit abweichenden Werten
  prüfen. Für verspätete Quittungen die Wirkung auf den neueren Auftrag und dessen nächsten Termin prüfen.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-278.md).
- **Folge-Slices:**
  [Slice 153](../in-progress/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
  trägt die Port-Szenarien.
  [Slice 289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
  trägt die produktive Abbruchanforderung.
- **Risiken aus §6:** Lease und gezielter Wiederaufruf erhalten den Versuchszähler. Fremde und unbekannte Kennungen
  sowie fehlender Objektlesezugriff sind durch die lesenden PostgreSQL-Fälle belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`).
Pfade und Zusagen berühren den bestehenden Scope des BLF-Kerns.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
(ein Beleg). Die Porttests prüfen daher Eingabebindung, Fehlerfolgen und Wirkungen am realen Kernport.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
