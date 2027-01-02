# Slice slice-853: Prozesse der Basiskomposition herauslösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-020-basiskomposition-in-bausteinen](../wave-020-basiskomposition-in-bausteinen.md).

**Bezug:**
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 1, Nr. 3 b) und Nr. 4 · `SPEC-428` Nr. 7 · `SPEC-440` Nr. 6 h)
· `SPEC-454`. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Prozesskern, Auswertung, Fortsetzung und Prozess-Worker sind ein eigener Baustein, der ohne
Identität und Zugriff läuft. Drei E2E-Klassen starten damit schmal.

**Anlass.** 27 weitere Klassen brauchen Prozesse. Der Baustein entsteht deshalb neben Identität und
Zugriff und nicht erst danach.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Klassen mit Prozessen und Zugriff:
  [slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md); sie brauchen beide Bausteine.
- `ProzessTest`: Er prüft Aufträge der Provisionierung und steht in
  [slice-859](slice-859-test-am-ganzen-abschliessen.md).
- Der Anschluss an den Broker: [slice-855](slice-855-messaging-der-basiskomposition-herausloesen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein.** Prozesskern, Abfragen, Schrittport, Fortsetzung, Worker und der Teilnehmer der
      Aktivierung liegen in einer eigenen Klasse. Befehle anderer Teile kommen als Liste; sie darf leer
      sein. Der Nachweis der autoritativen Übergänge bleibt vollständig.
- [ ] **B. Umstellung.** Die drei Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
      entfällt.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Der Slice ändert die Verdrahtung: Je ein zusätzlicher Lauf von `make e2e-embedded` über den Runner
      und von `make keycloak-e2e-embedded` ist vor dem Review grün.
- [ ] Der Diff ändert keinen Eingang der Freigabe für zwei Gruppen (`BOUND`, `MARKS` im
      [Runner](../../adr/belege/0241/embedded.py)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt
      es eine, läuft `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6
      a)).
- [ ] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm.
      10 Nr. 6 b) und Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach
      `main`. `make e2e-embedded` startet über den Runner im Modus `auto` mit `--closure`. §7 nennt
      Exit, Commit, Rechnerprofil, Limits, zeitgleiche Targets, Wartezeit, Laufzeit, Betriebsart und
      deren Grund.
- [ ] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste
      Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

`K` steht für `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, `T` und `D`
für dasselbe Paket ohne `komposition/` unter `src/test/` und `src/durchstich/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `K/Prozesse.kt` | create | A |
| `K/Basiskomposition.kt` | update | A |
| `K/Referenzwerte.kt` | update | A: Deklarationen je Teil; die volle Liste entsteht in der Basiskomposition |
| `T/komposition/ProzesseTest.kt` | create | A: Zugang im Ausschnitt, Zellen P1 bis P3 |
| Die drei Testklassen der Tabelle | update | B |
| `tools/repo/process-proof/`, `harness/sensors/process-proof-check.md` | update | A |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Prozesse.** Eingang: Datenhaltung, Katalog, Autorisierung, Objekte samt Auswertung und
Befehlsbuch, Speicher des Moduls, Liste der Befehlshandler, Ereignistypen, `ProcessExecution`, Versuche
je Transaktion, Zahl der Fäden, Gruppengröße und Abstand, zwei Beobachtungen, `WorkerBinding`. Die
Auswertung bleibt im Baustein Objekte, weil der Objektport ihre Validierungen nutzt. Der Kern meldet an
`archiveObservability`, die Fortsetzung an `engineObservability`; beide bleiben getrennte Eingänge. Der
Baustein liefert den Auslöser für die Outbox und den Teilnehmer der Aktivierung. Deklarationen von
Befehlen und Ereignissen nennt jeder Teil für sich; die Basiskomposition vereinigt sie zur heutigen
Liste.

**Muss vorher stehen:** Objektkomponente samt Auswertung und Ereignisschreiber, Regelkatalog,
Befehlsbuch und, falls gewählt, der Zugriff mit seinen Befehlen. Regelkatalog, Ereignisschreiber und
Broker-Rolle stehen früher und rufen den Prozesskern erst bei der Arbeit; er entsteht deshalb wie heute
beim ersten Zugriff. `ProcessStepAudit` braucht allein den Audit-Schreiber und steht schon vor
Provisionierung und Zugriff; die Zusammensetzung legt ihn an.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `ProcessKernel` | `DH` samt Zustand der Bereitschaft, Speicher von `blf-process`, Katalog, Auswertung, Objekte samt Versionsherkunft, Befehlsbuch, Ereignisse, `eventCausesCleanupBatchSize`, `processTransactionAttempts`, Ereignistypen, Aufbewahrung der Ereignisse (Beitrag Messaging oder Vorgabe), `ProcessExecution`, `archiveObservability` |
| Befehlshandler und `ProcessCommandModes` | Befehle der Objektkomponente; Beiträge Zugriff: Zuweisung und Ende, Identität: Vergleich der Personen |
| `ProcessStepAudit` | Audit-Schreiber; Eingang, den auch Zugriff und Provisionierung nehmen |
| `ProcessInstanceQueries` | `DH`, Speicher von `blf-process`, Autorisierung, Objektspeicher der Registry oder einer über den Typständen des Katalogs |
| `EventProcessing` | `DH`, Outbox, Gruppengröße, `engineObservability`; Beitrag Messaging: Broker gebunden |
| `ProcessWorker` | Prozesskern, Wartezeit, mit oder ohne Adapter, `eventCausesCleanupInterval`, `processWorkerThreads`, `WorkerBinding`; die Abschaltfolge erhält die Liste |
| Auslöser, Teilnehmer der Aktivierung, `restoreExecutions` | Prozesskern; gehen an Outbox, Katalog und Startfolge |

**Ende.** Zahl der laufenden Aufrufe, Frist und Reihenfolge bleiben in der Abschaltfolge der
Basiskomposition. Der Baustein liefert ihr seine Worker.

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `ProzessAktivierungDurchstichTest` | Datenhaltung, Katalog, Objekte, Prozesse |
| `KandidatenLesestandDurchstichTest` | Datenhaltung, Katalog, Objekte, Prozesse |
| `ReadBeforeChangePostgresTest` | Datenhaltung, Katalog, Objekte, Prozesse; Mandantenmodell |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| P1 Ohne fremde Befehle | Ausschnitt mit Objektbefehlen, ohne Zugriff | Prozess läuft bis zum Ende | leere Liste als Fehler behandeln | Unit |
| P2 Volle Liste | Deklarationen und Handler der vollen Anwendung | gleich der heutigen Liste | Deklarationen des Zugriffs weglassen; einen Handler weglassen | Unit |
| P3 Ende | Abschalten mit angehaltenen Schritten (vorhandene Fälle) | Zahl, Frist und Folge wie bisher | Worker des Bausteins nicht melden | Unit |
| P4 Übergänge | gebaute Klassen | Sollform erfüllt, kein Eintrag entfallen | Aktivierung umgeht den Prozesskern | `make process-proof-check` |
| P5 Vorhandene Fälle | alle Fälle der drei Klassen | unverändert grün | Instanz außerhalb des Commits der Outbox anlegen | E2E |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest; kein Code eines anderen Teils |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Datenbank je Klasse oder Fall |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutation aus P5: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-401` Nr. 1, Nr. 3 b) | P1, P2, P4 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U2 |
| `SPEC-428` Nr. 7 | P3 |
| `SPEC-440` Nr. 6 h), `SPEC-454` | P5 |
| Fitness Function der [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | P4 |
| DoD B | P5, M1 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: U2, Unit, je Ausschnitt ein Fall. Nr. 2, Nr. 4, Nr. 5 und Bericht: slice-849, slice-859, slice-861 |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-850](../done/slice-850-objekte-und-regeln-der-basiskomposition-herausloesen.md) liegt in `done/`
  (erfüllt).
- [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) ist angenommen, und die
  Ergänzung von `SPEC-283` Nr. 2 liegt auf `main` (erfüllt).
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er läuft neben [slice-851](slice-851-pseudonyme-der-basiskomposition-herausloesen.md)
und [slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md).

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `open`: Der Nachweis lässt sich am neuen Ort nicht in gleicher Strenge halten; dann
  entscheidet der Architect.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Sollform des Nachweises ist lang; ein verlorener Eintrag fällt im Vergleich kaum auf. Das Review
  zählt die gehaltenen Körper je Klasse vorher und nachher. **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Offen bis zur Closure. Sie nennt je umgestellter Klasse die Zahl der Fälle vorher und nachher und beide
Zahlen zu M1.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [test-belegt-nicht-was-sein-name-sagt](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md),
  verkörpert: Name und Beschreibung eines geänderten Falls nennen, was er danach belegt.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.
