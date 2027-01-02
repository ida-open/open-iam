# Slice slice-859: Test am Ganzen abschließen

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
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-111` · `SPEC-119` Nr. 3 · `SPEC-283` Nr. 2 · `SPEC-362` Nr. 6 d) ·
`SPEC-428`. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Basiskomposition besteht allein aus Bausteinen. `GanzerWegTest` ist die einzige Klasse,
die sie startet, und hält jeden ihrer Bausteine.

**Anlass.** Mit den Bausteinen aus den übrigen Slices lässt sich prüfen, dass kein Teil der Wurzel ohne
Schritt bleibt und jede Übergabe einen Beleg hat.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Schritte für vorhandene Teile: Sie liegen mit
  [slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md) vor.
- Start als eigener Dienst mit REST-Zugang: `slice-812` bis `slice-814`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Basiskomposition.** Sie enthält nur noch die Prüfungen ohne Verbindung, die Zusammensetzung
      der Bausteine, die Startfolge und die Abschaltfolge.
- [ ] **B. Jeder Baustein belegt.** `GanzerWegTest` vergleicht die Bausteine der Wurzel mit den
      Schritten seiner Fälle. Jede Übergabe an einen Baustein ist einzeln entfernt worden, und jede
      macht `GanzerWegTest` oder einen genannten Unit-Fall rot.
- [ ] **C. Keine Ausnahme.** `KeycloakDurchstichTest`, `ProzessTest` und `ReplayStartupPostgresTest`
      starten schmal. Der Fall aus `HintergrundarbeitDurchstichTest` geht in `GanzerWegTest` auf, und die
      Klasse entfällt. Keine Prüfung geht verloren. `tools/repo/solid/ausnahmen.txt` führt keine
      Zeile zu `SOLID-E2E-01`, und `make solid-check` weist eine neue ab.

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
| `K/Basiskomposition.kt` | update | A |
| `D/GanzerWegTest.kt` | update | B |
| `D/KeycloakDurchstichTest.kt`, `D/ProzessTest.kt`, `D/ReplayStartupPostgresTest.kt` | update | C |
| `D/HintergrundarbeitDurchstichTest.kt` | delete | C: Ihr Fall läuft in `GanzerWegTest` (X13) |
| `D/` Fixtures aus slice-850 | update | C: Der Aufbau ist ohne Vorgabe; das Ganze ist dort nicht mehr wählbar |
| `tools/repo/solid-check.sh`, `tools/repo/solid/` | update | C |
| `harness/README.md`, `harness/sensors/solid-check.md` | update | C; dazu die Zeile von `make keycloak-e2e-embedded` |
| `.claude/agents/planner.md`, `.claude/commands/implement-slice.md` | update | Ein Slice, der Start oder Verdrahtung ändert, fährt vor dem Review `make keycloak-e2e-embedded`; dort läuft der Test am Ganzen |
| `tools/repo/process-proof/soll.tsv` | update | A |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Probe der Übergaben.** Vor dem Bau listet §3 jede Übergabe der Basiskomposition an einen Baustein und
zwischen zwei Bausteinen; Ausgangspunkt sind die Argumenttabellen der Baustein-Slices. Jede wird in
einer Wegwerfkopie einzeln entfernt oder durch ihre Vorgabe ersetzt. Die Zellen X2 bis X8 nennen die, die
`GanzerWegTest` selbst finden muss. Eine andere darf ein Unit-Fall halten, den §7 nennt. Eine Übergabe,
die nichts rot macht, bekommt einen Schritt oder einen Unit-Fall.

**Zwei Fälle des Wegs.** Der Weg verteilt sich auf zwei Fälle, solange die registrierte Rolle am
Sollzustand scheitert (slice-861 §3). Beide nutzen eine gemeinsame Liste der Schritte in derselben
Klasse; X1 vergleicht gegen diese Liste. Liegt `slice-246` vor, legt dieser Slice beide zusammen.

**Beispiel zur Hintergrundarbeit.** `beispiele/Hintergrundarbeit.kt` ist in `docs/user/komposition.md`
abgedruckt und nimmt die `Basiskomposition`. Es beendet Neuberechnung, Schlüsselabgleich und
Sammelarbeit; die Prozesse beendet danach `close` der Komposition. Diese Folge prüft W8 aus slice-861.
Der zweite Fall des Wegs startet seine Worker deshalb über das Beispiel und übernimmt die Prüfungen des
alten Falls samt `SPEC-026` und `SPEC-279` Nr. 2 d). Anleitung und Beispiel bleiben unverändert. Vor dem
Bau nennt §3 den alten Fall unter `Fall → Ziel` mit seiner Zielmethode (`SPEC-544`). Bis dahin trägt die
Datei eine Ausnahme zu `SOLID-E2E-01`, die diesen Slice nennt.

**Ort.** In `make e2e-embedded` startet danach keine Klasse das Ganze. `make keycloak-e2e-embedded`
läuft an jeder Closure (`SPEC-542` Anm. 10 Nr. 7).

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `GanzerWegTest` | das Ganze |
| `KeycloakDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Provisionierung; Ablage allein im Fall zum Archivstart |
| `ProzessTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse, Provisionierung |
| `ReplayStartupPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Ablage, Provisionierung |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| X1 Alle Bausteine | Bausteine der Wurzel gegen die Schritte beider Fälle | gleich | Schritt eines Bausteins entfernen | E2E |
| X2 Katalog an Prozesse | Hinweg | keine Instanz, Fall rot | Teilnehmer der Aktivierung nicht übergeben | E2E |
| X3 Objekte an Neuberechnung | Hinweg | kein Anzeigename, Fall rot | Planung nicht übergeben | E2E |
| X4 Prozesse an Zugriff | Hinweg, Rückweg | keine Zuweisung, Fall rot | Befehle der Zuweisungsschranke nicht übergeben | E2E |
| X5 Zugriff an Provisionierung | Hinweg | kein Auftrag, Fall rot | Empfänger der Sollmeldung nicht übergeben | E2E |
| X6 Betreiberbindung an Ziele | Hinweg, Wiederanlauf | Fall rot | Ziel ohne Betreiberbindung verwenden | E2E |
| X7 Identität an Objekte | Löschung | Fall rot | Teilnehmer der Identität nicht übergeben | E2E oder Unit (I3 aus slice-852) |
| X8 Schritte aus slice-861 | W1, W2, W4, W6 bis W9 | Fall rot | je Schritt die Mutation aus slice-861 erneut | E2E |
| X9 Keycloak | alle Fälle von `KeycloakDurchstichTest` | unverändert grün | Kennzeichen der Anlage nicht prüfen; verlorene Antwort als neue Anlage werten | E2E |
| X11 Prozesse mit Aufträgen | alle Fälle von `ProzessTest` | unverändert grün | Ziel eines anderen Mandanten verwenden; überholten Auftrag erst nach dem Audit ersetzen | E2E |
| X12 Start mit Wiederanwendung | beide Fälle von `ReplayStartupPostgresTest` | unverändert grün | fehlenden Typ übergehen; Ausbuchung vor `append`; Ausnehmung nicht anwenden | E2E |
| X13 Beispiel zur Hintergrundarbeit | zweiter Fall des Wegs, Worker über `Hintergrundarbeit` gestartet | vor dem Start kein Anzeigename, danach berechnet; die Fäden von Neuberechnung und Prozessen laufen; keine gemeldeten Fehler; nach `close` des Beispiels laufen allein die der Prozesse, nach `close` der Komposition keiner | Beispiel startet die Prozesse nicht; Beispiel beendet die Neuberechnung nicht; Komposition beendet die Prozesse nicht | E2E |
| X10 Keine Ausnahme | Zeile zu `SOLID-E2E-01` mit offenem Slice | Exit 2 | Regel weiter unter den ausnehmbaren führen | `make solid-fixtures` |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | `ProzessTest` und `ReplayStartupPostgresTest`: je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf. `KeycloakDurchstichTest` und `GanzerWegTest`: je Klasse ein Eintrag am Target `make keycloak-e2e-embedded`, sobald es mit [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) Ergebnisse übernimmt. Der Eintrag von `HintergrundarbeitDurchstichTest` entfällt mit der Klasse |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest, bei Klassen mit dem Teil Ablage auch deren Datenbank; kein Code eines anderen Teils; bei den zwei Klassen am Target mit Keycloak auch Keycloak mit Digest und Realm-Datei. `GanzerWegTest` hängt an jedem Teil und fährt nach fast jeder Änderung |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund. Adresse, Geheimnis und Zertifikat von Keycloak nennt dieselbe Liste |
| Daten | `ReplayStartupPostgresTest` eigene Datenbank; die übrigen eigene Mandanten in der gemeinsamen Datenbank |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) oder [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus X2 bis X13: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A | Review der Datei, X2 bis X8 |
| DoD B; `SPEC-283` Nr. 2 d) in der ergänzten Fassung, `SPEC-119` Nr. 3, `SPEC-428` | X1 bis X8 |
| DoD C; `SPEC-111`, `SPEC-362` Nr. 6 d) | X9 bis X13, M1 |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: M1 und der Unit-Fall je Ausschnitt; Nr. 2: X1, X8; Nr. 5: X10; Nr. 4 und Bericht: slice-849 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | `make process-proof-check` mit vollständiger Sollform |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-849](slice-849-test-am-ganzen-als-regel-halten.md),
  [slice-854](slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md),
  [slice-855](slice-855-messaging-der-basiskomposition-herausloesen.md),
  [slice-856](slice-856-provisionierung-der-basiskomposition-herausloesen.md),
  [slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md) und
  [slice-860](slice-860-aussteller-abweisungen-herausloesen-und-szenarioklassen-schmal-starten.md)
  liegen in `done/`.
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er läuft allein an der Basiskomposition. Danach folgen
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) und
`slice-608`.

**Rückführungen:**

- `in-progress` → `next`: Ein Schritt zeigt einen Produktfehler; er bekommt einen eigenen Slice.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Der lange Fall zeigt bei Rot nur den ersten Fehler. Jeder Schritt nennt sich deshalb in seiner
  Meldung. **Ausgang:** offen bis zur Closure.
- Ein Lauf von `make e2e-embedded` merkt einen Verdrahtungsfehler der Wurzel nicht mehr. Die geänderte
  Regel für Läufe vor dem Review fängt das. **Ausgang:** offen bis zur Closure.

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
