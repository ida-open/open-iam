# Slice slice-851: Pseudonyme der Basiskomposition herauslösen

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-235` Nr. 1 · `SPEC-236` Nr. 4 und Nr. 6 · `SPEC-241` Nr. 2 ·
`SPEC-495`. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Gleichheitsformen, Rückführung, Läufe und Schlüsselabgleich sind ein eigener Baustein. Acht
E2E-Klassen starten ohne Identität, Zugriff, Prozesse, Provisionierung und Ablage.

**Anlass.** Diese Klassen laufen am längsten; in der letzten Messung über vier Minuten. Ihre Typen haben
keinen IAM-Bezug.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `PseudonymPurgeDurchstichTest` und `PseudonymRekeyDurchstichTest`: Je ein Fall startet mit
  Restore-Angabe; sie stehen in
  [slice-854](slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md).
- Klassen mit Quellwächter, Zugriffsrechten oder Prozessen:
  [slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein.** Alle vier Teile liegen in einer eigenen Klasse und schließen sich an die Objekte
      an. Ohne `PseudonymKeyProvider` fehlt der Abgleich wie bisher.
- [ ] **B. Umstellung.** Die acht Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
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
- [ ] §7 nennt für `TenantAllowlistPostgresTest`, `TenantAllowlistInstallationPostgresTest` und
      `SchemaRestartDurchstichTest` den Eingang aus der Aufzeichnung von
      [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) und ob er eine Klasse
      der Teile enthält, die sie nicht starten. Liegt die Aufzeichnung bei der Closure noch nicht auf
      `main`, geht die Aufgabe an den nächsten Slice der Welle; sein Plan nimmt sie im selben Zug auf.
- [ ] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor.
- [ ] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6. Die nächste
      Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

`K` steht für `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, `T` und `D`
für dasselbe Paket ohne `komposition/` unter `src/test/` und `src/durchstich/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `K/Pseudonyme.kt` | create | A |
| `K/Basiskomposition.kt` | update | A: Stellen zu Formen, Rückführung, Läufen und Abgleich |
| `T/komposition/PseudonymeTest.kt` | create | A: Zugang im Ausschnitt, Zellen Y1 bis Y3 |
| `D/ProtectedValuesFixture.kt`, `D/RuntimeDatabase.kt` | update | B: Ausschnitt statt voller Anwendung |
| Die acht Testklassen der Tabelle | update | B |
| `tools/repo/process-proof/soll.tsv` | update | A |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Pseudonyme.** Eingang: Datenhaltung, Katalog, Objekte samt Tresor und Befehlsbuch,
Autorisierung, Speicher von `blf-security`, Typstände, Korrelation, Beobachtung, `WorkerBinding`,
`PseudonymKeyProvider`, Abstand, Gruppengröße, Frist der Rückführung. Zwei Eingänge dürfen fehlen: der
Schlüsselanbieter und die Principal-Sicht der Identität. Ausgang: `ReidentificationPort`, Läufe,
Abgleich samt Worker. An die Objekte liefert er Formen und Gleichheit; der Quellwächter der Identität
hängt sich dort an, wenn es ihn gibt.

**Muss vorher stehen:** für die Formen Schlüsselanbieter, Tresor, Speicher von `blf-security` und, falls
gewählt, der Quellwächter. Die Formen selbst stehen vor Auswertung und Objektkomponente. Rückführung,
Läufe und Abgleich folgen auf Autorisierung, Katalog, Objektspeicher und Befehlsbuch.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `PseudonymEqualityForms`, `PseudonymWriteForms` | `PseudonymKeyProvider`, Tresor, `RecordPseudonymKeyStore` über dem Speicher von `blf-security`; Beitrag an die Objekte, entsteht vor der Objektkomponente und braucht sie nicht |
| Gleichheit quellgeführter Werte | Gleichheitsformen; Beitrag Identität: Quellwächter |
| `DefaultReidentification` | `DH`, Autorisierung, Objekte, Katalog, Befehlsbuch, Speicher von `blf-security`, Tresor, wahlweise Schlüsselanbieter, Korrelation, `engineObservability`, `reidentificationGrantTtl`; Beitrag Identität: Principal-Sicht |
| `DefaultPseudonymizationRuns` | `DH`, Autorisierung, Befehlsbuch, Speicher von `blf-security`, Korrelation |
| `PseudonymKeyWork` | `DH`, Speicher von `blf-security`, Typstände, Schlüsselanbieter, `pseudonymKeyCheckInterval`, `pseudonymRekeyBatchSize`, Objekte, Tresor, `engineObservability` |
| `PseudonymizationRunWorker` | `PseudonymKeyWork`, Wartezeit, `WorkerBinding` |
| `requirePseudonymizationStart` | bleibt mit Registry, Anbieter, Abstand und Gruppengröße vor der ersten Verbindung in der Basiskomposition |

`RuntimeDatabase` übergibt heute eine `ProcessExecution`, um zu belegen, dass die Simulation nichts nach
außen ruft. Ohne Prozesse prüft der Fall das an den Tabellen und an der Outbox; die Aussage zur
gebundenen `ProcessExecution` hält ein Unit-Fall an der vollen Anwendung.

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `ProtectedValuesDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `PseudonymSchluesselabgleichDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `PseudonymRegelvergleichDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `PseudonymRegelDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `ReidentificationDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `TresorumstellungDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `RuntimePostgresTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |
| `ModuleWritePostgresTest` | Datenhaltung, Katalog, Objekte, Pseudonyme |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| Y1 Ohne Anbieter | Ausschnitt und volle Anwendung ohne Schlüsselanbieter | kein Abgleich, Läufe lesbar | Abgleich trotzdem bauen | Unit |
| Y2 Anschluss | Anlage mit geschütztem Attribut in der vollen Anwendung | Form gespeichert, kein Klartext | Formen nicht an die Objekte übergeben | Unit |
| Y3 Nichts nach außen | Simulation in der vollen Anwendung mit gebundener `ProcessExecution` | kein Aufruf | Simulation weckt den Adapter | Unit |
| Y4 Vorhandene Fälle | alle Fälle der acht Klassen | unverändert grün | Vergleich nur mit dem neuesten Schlüssel; Lauf ohne Siegelsperre | E2E |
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
| Beleg, geänderter Eingang | Mutationen aus Y4: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-236` Nr. 4, `SPEC-495` | Y1, Y2 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U2 |
| `SPEC-235` Nr. 1, `SPEC-241` Nr. 2 | Y4 |
| DoD B | Y3, Y4, M1 |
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

**Nebeneinander.** Er läuft neben
[slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md) und
[slice-853](slice-853-prozesse-der-basiskomposition-herausloesen.md).

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: Die Rückführung verlangt die Identität auch dort, wo kein Fall sie prüft.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Simulation verliert mit der Umstellung den Beleg am gebundenen Adapter; Y3 hält ihn an der
  Unit-Stufe. **Ausgang:** offen bis zur Closure.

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
