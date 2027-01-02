# Slice slice-855: Messaging der Basiskomposition herauslösen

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
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-429` Nr. 5 d) und Nr. 9 · `SPEC-440` Nr. 6 h) · `SPEC-492` Nr. 6. Der
Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Brokereingang mit seinen Rollen ist ein eigener Baustein. Sechs E2E-Klassen starten
schmal.

**Anlass.** Ohne Messaging-Adapter baut die Basiskomposition diesen Teil heute nicht; seine Klassen
starten trotzdem alles Übrige.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Broker in `GanzerWegTest`: Nach `SPEC-086` läuft die Basiskomposition ohne Broker. Die Bindung
  mit Broker hält die Unit-Zelle N1.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein.** Eingang, Brokerprüfung und die Rollen für Neuberechnung und Prozesse liegen in
      einer eigenen Klasse. Jede Rolle entsteht allein, wenn ihr Teil gewählt ist.
- [ ] **B. Umstellung.** Die sechs Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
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
| `K/Messaging.kt` | create | A |
| `K/Basiskomposition.kt`, `K/CalculationMessaging.kt` | update | A |
| `T/komposition/MessagingTest.kt` | create | A: Zugang im Ausschnitt, Zellen N1 und N2 |
| `D/CalculationGraphFixture.kt` | update | B: Ausschnitt statt voller Anwendung |
| Die sechs Testklassen der Tabelle | update | B |
| `tools/repo/process-proof/` | update | A: Einträge mit `$processBrokerHandler$` |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Messaging.** Eingang: Datenhaltung, Objekte samt Outbox und Planung, Deklarationen,
`CalculationMessaging`, wahlweise die Prozesse. Er sagt den Objekten, dass der Broker die Planung
übernimmt, und der Outbox, dass kein Auslöser im selben Commit läuft. Start und Ende liegen an den
bisherigen Stellen der Folge.

**Muss vorher stehen:** Datenhaltung, `Objektspeicher` und Planung der Neuberechnung. Ob ein Broker
gebunden ist und wie lange Ereignisse aufbewahrt werden, steht schon vor dem Baustein Objekte fest;
beides kommt aus `CalculationMessaging`, nicht aus dem fertigen Empfang. Den Prozesskern ruft die Rolle
`process` erst bei einer Nachricht.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `CalculationMessaging` | Publisher, Beobachtung, Aufbewahrung in Tagen, Dauerhaftigkeit; Beobachtung und Aufbewahrung sind heute auch Vorgabe für Kern, Nachholen und Ablage und bleiben es in der Zusammensetzung |
| `ReferenceBrokerReception` | `DH`, Kennung der Installation, Deklarationen der gewählten Teile, Rollen, Outbox |
| `CalculationBrokerRole` | `DH`, Objektspeicher, Planung der Neuberechnung |
| Handler der Rolle `process` | Zähler, Prozesskern; Beitrag Prozesse |
| Angaben an andere Teile | Planung durch den Broker an die Neuberechnung, kein Auslöser an die Outbox, Broker gebunden an die Fortsetzung |
| Start und Ende | Brokerprüfung und Annahme nach dem Wiederherstellen der Prozesse; Annahmestopp und Schluss in der Abschaltfolge |

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `CalculationMessagingDurchstichTest` | Datenhaltung, Katalog, Objekte, Messaging |
| `RecalculationCatchupDurchstichTest` | Datenhaltung, Katalog, Objekte, Messaging |
| `ProzessBrokerDurchstichTest` | Datenhaltung, Katalog, Objekte, Prozesse, Messaging |
| `ProzessKorrelationDurchstichTest` | Datenhaltung, Katalog, Objekte, Prozesse, Messaging |
| `CatchupScenarioDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse, Messaging |
| `TenantContextPostgresTest` | Datenhaltung, Katalog, Objekte, Messaging; Mandantenmodell |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| N1 Rollen | volle Anwendung mit Adapter (vorhandener Fall) | beide Rollen abonniert | Rolle `process` weglassen | Unit |
| N2 Ohne Prozesse | Ausschnitt ohne Prozesse | allein die Rolle der Neuberechnung | Rolle ohne Empfänger abonnieren | Unit |
| N3 Übergang | gebaute Klassen | Kante vom Handler zum Prozesskern gehalten | Handler bestätigt ohne Prozesskern | `make process-proof-check` |
| N4 Vorhandene Fälle | alle Fälle der sechs Klassen | unverändert grün | Nachricht vor dem Commit bestätigen; Mandant aus der Nachricht ungeprüft übernehmen | E2E |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest; kein Code eines anderen Teils. Den Broker ersetzt ein Testadapter im Prozess, ein Dienst kommt nicht hinzu |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Datenbank je Klasse oder Fall |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus N4: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-429` Nr. 5 d) und Nr. 9 | N1, N2, N3 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U2 |
| `SPEC-440` Nr. 6 h), `SPEC-492` Nr. 6 | N4 |
| DoD B | N4, M1 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: U2, Unit, je Ausschnitt ein Fall. Nr. 2, Nr. 4, Nr. 5 und Bericht: slice-849, slice-859, slice-861 |
| Fitness Function der [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | `make process-proof-check` mit vollständiger Sollform |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md) und
  [slice-853](slice-853-prozesse-der-basiskomposition-herausloesen.md) liegen in `done/`.
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er läuft neben
[slice-854](slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md),
[slice-856](slice-856-provisionierung-der-basiskomposition-herausloesen.md) und
[slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md).

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: `CatchupScenarioDurchstichTest` braucht einen Teil, der noch fehlt; die
  übrigen fünf bleiben.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Klassen mit und ohne Broker teilen `CalculationGraphFixture`. Ein Aufbau für beide Fälle kann den
  Unterschied verdecken; N2 und N4 fahren beide. **Ausgang:** offen bis zur Closure.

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
