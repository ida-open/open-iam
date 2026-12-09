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

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

**Ziel:** `blf-process` liefert gezieltes Fortschalten über `ProcessStepPort` und mandantengebundenes
Lesen über `ProcessInstanceQueryPort` aus demselben persistenten Prozesszustand.

**Abgrenzung:** Die Prozess-Engine und ihr Adapter bleiben eigener Lieferumfang. `advance` ist der interne
Rückruf des Prozess-Adapters. Die benannten Szenarien `REG-E2E-018`, `SEC-95`, `E2E-040` und `SEC-93`
bindet [slice-153](slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md) an die Kernports.
Den Rollen-Dispatch zum Prozesseingang trägt
[slice-277](../in-progress/slice-277-produktiven-nachrichteneingang-anbinden.md). Die gemeinsame Aufnahme und
Vormerkung wartender Ereignisse nach SPEC-462 Nr. 6 gehört zum Prozesskern dieses Slice.

## 2. Definition of Done

- [ ] `advance` prüft genau die referenzierte Instanz und führt höchstens einen fälligen Schritt aus.
      Tests prüfen `WAIT` mit `Clock`-Dauer, `DONE`, gleichzeitige Aufrufe, gültige Lease, Abbruch und Wiederanlauf.
- [ ] `get` und `list` nutzen `process.read` und den Mandanten des Aufrufers. Tests belegen `ACCESS_DENIED`
      für fremde und unbekannte Kennungen, bedingte Sicht auf `subjectId`, UND-Filter und geordnete Pagination.
      `get` und `list` lassen Zustand und Audit unverändert.
- [ ] Der lokale `PROCESS_STEP`-Pfad und `advance` nutzen dieselbe Schrittausführung. Die Komposition mit
      `ProcessExecution` liefert den dauerhaften `PROCESS_WAKE`-Pfad nach Commit und führt lokal keine Schritte aus.
      Die Vormerkung verbindet beide Konfigurationen mit derselben Korrelationssperre. Die Fälle belegen
      die Ankunft vor Instanzanlage, die passende wartende Instanz, den Fall ohne vorgezogene Instanz
      sowie Wiederholung und Ablauf.
- [ ] `make gates` grün.
- [ ] Unabhängiger Review und Verifikation unter `docs/reviews/` mit geprüftem Commit.
- [ ] Dokumentation angepasst, soweit ein öffentlicher Vertrag oder seine Bedienung berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [ ] Jedes Risiko aus §6 trägt genau einen Ausgang.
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

Der gemeinsame Prozesseingang merkt `ExpectedEvent` auch ohne wartende Instanz vor. Der kanonische
Sperrpfad ordnet Korrelationsschlüssel vor Instanzzeilen und trägt auch die Wiederaufnahme bei späterer
Instanzanlage. Bereits vorgemerkte Ereignisse lösen keine zweite dauerhafte Wirkung aus. Die Aufbewahrung
läuft über `PROCESS_CLEANUP` nach SPEC-462 Nr. 6 e). Die Fälle unterscheiden vorgemerkte Ereignisse von
den Instanzen, deren `nextRunAt` vorgezogen wird, und belegen den `PROCESS_WAKE`-Pfad mit Adapter.

## 4. Trigger

**Start** (`next` → `in-progress`): Die Welle ist eröffnet. Zustandsfelder und benötigte Persistenzoperationen sind
gegen die
referenzierte Spezifikation abgeglichen. Der Plan benennt die vorhandenen und fehlenden Schrittarten,
Wartezustände, Abbruch und dauerhafte `wake`-/`cancel`-Aufrufe samt ihren Trägern.

**Rückführungen:**

- `in-progress` → `next`: Der Abgleich ergibt fehlende Zustands- oder Schrittlieferungen, die nicht mit den Ports
  zusammen lieferbar sind.
- `in-progress` → `open`: Ein zugesagter Zustandsübergang oder eine erforderliche Persistenzoperation hat keinen
  verfügbaren Träger.

## 5. Closure-Trigger

Beide Ports und die Produktionsbindung liegen auf dem Hauptzweig. Unabhängige Prüfung und grüne Gates
belegen Zustandswechsel und Lesesicht. §7 enthält den Lerneintrag. Die Ports stehen
[slice-153](slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
für die dort genannten Szenarien zur Verfügung.

## 6. Risiken und offene Punkte

- Die bestehende Batch-Ausführung zählt bei gezieltem Wiederaufruf einen zusätzlichen Versuch.
  **Ausgang:** bei Closure.
- Filter oder Cursor umgehen die Mandanten- oder Objektsicht. **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** [slice-153](slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md).
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`).
Pfade und Zusagen berühren den bestehenden Scope des BLF-Kerns.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
(ein Beleg). Die Porttests prüfen daher Eingabebindung, Fehlerfolgen und Wirkungen am realen Kernport.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
