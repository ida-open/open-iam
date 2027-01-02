# Slice slice-857: Prozess- und Zugriffsklassen schmal starten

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
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 2 · `SPEC-386` · `SPEC-401` · `SPEC-402` · `SPEC-454`. Der
Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** 24 E2E-Klassen mit Prozessen, Zugriff oder Pseudonymen starten ohne Provisionierung, Messaging
und Ablage.

**Anlass.** Die Bausteine liegen vor; es fehlt allein die Umstellung. Darunter ist die langsamste Klasse
der letzten Messung, `ProzessUrheberDurchstichTest`. Der Slice ändert nur Testcode.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ProzessTest`: Er prüft Aufträge und Ziele und braucht die Provisionierung; er steht in
  [slice-859](slice-859-test-am-ganzen-abschliessen.md).
- Kein Produktcode.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Umstellung.** Die 24 Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
      entfällt.

### Pflichtläufe und Abschluss

- [ ] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Die umgestellten Klassen sind vor dem Review in einem Lauf von `make e2e-embedded` über den Runner
      grün.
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
| `D/ProzessRechteFixture.kt`, `D/ObjektFallbackFixture.kt`, `D/MutationRightsFixture.kt`, `D/ProzessUrheberFixture.kt`, `D/ProzessPseudonymFixture.kt` | update | bauen ohne Angabe den Ausschnitt |
| Die 24 Testklassen der Tabelle | update | Ausschnitt statt voller Anwendung |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

Die Sollmeldung an die Provisionierung fehlt in diesen Klassen; keiner ihrer Fälle prüft einen Auftrag.
`ProzessPseudonymFixture` bindet heute einen leeren Empfänger der Meldung, um die Provisionierung
stillzulegen. Im Ausschnitt entfällt er.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `ProzessArbeitsTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessEreignisDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessLadeauditDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessMandantensperreDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessWorkerStoerungDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `EreignisverarbeitungDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessRechtePostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessStandwahlPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessValidierungPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `MutationRightsBackgroundPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessEreignisVorteilDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `FehlendeWerteDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `MultiRelationPathDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse |
| `ProzessUrheberDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `ProzessEreignisgrundlageDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `ProzessHindernisDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `ProzessPseudonymDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `ProzessfortsetzungDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `PseudonymProzessvergleichDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `ReidentificationPostgresTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `ValidierungDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff, Prozesse |
| `SourcePseudonymEqualityDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität |
| `PseudonymAdvantageDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff |
| `PseudonymPolicyDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Identität, Zugriff |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| Q1 Fälle ohne Pseudonyme | alle Fälle der 13 Klassen ohne den Teil Pseudonyme | unverändert grün | je Fixture und je eigenem Aufbau eine: eigenen Vorteil nicht abweisen; gesperrten Mandanten übernehmen; Ladeabweisung ohne Audit; Auswahl auf dem Ereignisstand statt auf dem gesperrten | E2E |
| Q3 Fälle mit Pseudonymen | alle Fälle der elf Klassen mit dem Teil Pseudonyme | unverändert grün | je Fixture und je eigenem Aufbau eine: Urheber der Vorstufe auslassen; Partner allein unter dem neuesten Schlüssel suchen; Quellwächter nicht binden; eigenen Vorteil über die Gleichheitsform nicht erkennen | E2E |
| Q2 Keine Aufträge | Zuweisung und Entzug im Ausschnitt | gespeichert, kein Auftrag | fehlende Provisionierung als Fehler behandeln | E2E |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest; kein Code eines anderen Teils |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Datenbank je Klasse oder Fall; `ProzessArbeitsTest`, `ProzessLadeauditDurchstichTest` und `ProzessMandantensperreDurchstichTest` eigene Mandanten in der gemeinsamen Datenbank |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus Q1 bis Q3: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD; `SPEC-401`, `SPEC-402`, `SPEC-454` | Q1, Q3 |
| `SPEC-386` | Q3 |
| `SPEC-283` Nr. 2 in der ergänzten Fassung | Q2, M1 |
| Fitness Function der [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: M1 und der Unit-Fall je Ausschnitt aus den Slices der Bausteine (U2); eine Zusammenstellung, die dort fehlt, bekommt ihn hier. Nr. 2, Nr. 4, Nr. 5 und Bericht: slice-849, slice-859, slice-861 |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-851](slice-851-pseudonyme-der-basiskomposition-herausloesen.md),
  [slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md) und
  [slice-853](slice-853-prozesse-der-basiskomposition-herausloesen.md) liegen in `done/`.
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund. Was
  es unter `slice-858` nennt, steht jetzt hier.

**Nebeneinander.** Er läuft neben
[slice-854](slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md),
[slice-855](slice-855-messaging-der-basiskomposition-herausloesen.md) und
[slice-856](slice-856-provisionierung-der-basiskomposition-herausloesen.md) und teilt mit ihnen keine
Hauptquelle. `MutationRightsFixture` ändert allein er; slice-854 und slice-855 übergeben ihr den Aufbau
aus ihren Testklassen. Die Klasse liegt nahe an der Grenze aus `SPEC-180`; der Umbau braucht dort Platz und lagert
Hilfen ohne Zustand aus.

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: Eine Klasse zeigt einen Produktfehler; er bekommt einen eigenen Slice, die
  übrigen Klassen bleiben. Ist der Umfang für ein Review zu groß, gehen die elf Klassen mit Pseudonymen
  in einen eigenen Slice.
- `in-progress` → `open`: Eine Klasse lässt sich nur mit geändertem Produktcode schmal starten.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Eine Klasse stützt sich unbemerkt auf einen Teil, den kein Fall nennt. Q1, Q3 und der Vergleich der
  geladenen Klassen zeigen es. **Ausgang:** offen bis zur Closure.
- Der Quellwächter hängt an Identität und Pseudonymen zugleich. Fehlt der Anschluss im Ausschnitt, prüft
  `SourcePseudonymEqualityDurchstichTest` nichts; seine Mutation in Q3 zeigt es. **Ausgang:** offen bis
  zur Closure.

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
