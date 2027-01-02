# Slice slice-856: Provisionierung der Basiskomposition herauslösen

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
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-301` Nr. 6 · `SPEC-357` · `SPEC-451` Nr. 6 ·
`SPEC-531`. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zielbindungen, Sollzustand, Aufträge und ihr Worker sind ein eigener Baustein. Zwei
E2E-Klassen starten ohne Ablage und ohne Prozesse.

**Anlass.** Mit diesem Baustein sind alle Teile der Basiskomposition herausgelöst, die nicht zur Ablage
gehören.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `KeycloakDurchstichTest`: Ein Fall braucht auch die Ablage; er steht in
  [slice-859](slice-859-test-am-ganzen-abschliessen.md).
- Umzug auf `blf-provisioning`:
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein.** Betreiberbindung der Ziele, Sollzustand, Teilnehmer, Auftragsverarbeitung und
      Worker liegen in einer eigenen Klasse. Ohne Provisionierung verhält sich die Basiskomposition wie
      heute mit `provisioningEnabled = false`.
- [ ] **B. Umstellung.** Die zwei Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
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
| `K/Provisionierung.kt`, `K/Betreiberbindung.kt` | create | A |
| `K/Basiskomposition.kt` | update | A |
| `T/komposition/ProvisionierungTest.kt` | create | A: Zugang im Ausschnitt, Zellen V1 bis V3 |
| `D/AuftragssperrfolgeDurchstichTest.kt`, `D/BetreibergebundenesKeycloakZielTest.kt` | update | B |
| `tools/repo/process-proof/soll.tsv` | update | A |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Provisionierung.** Eingang: Datenhaltung, Katalog, Objekte, Identität, Zugriff, Speicher von
`blf-security` und des Moduls, Zielkonfigurationen, `SecretProvider`, `LookupKeyProvider`, Beobachtung,
`WorkerBinding`. Er liefert dem Zugriff den Empfänger der Meldungen und den Objekten seinen Teilnehmer.
Die Prüfung der Ziele ohne Verbindung bleibt vor dem Vorrat.

**Muss vorher stehen:** für die gebundenen Ziele Zielprüfung, Datenhaltung, Speicher von `blf-security`
und Betreiberbindungen. Ziele und Zielrechte stehen vor der Planung im Baustein Objekte. Der Sollzustand
braucht dazu `Objektspeicher`, Verzeichnis der Identität und `ProcessStepAudit` und steht vor dem
Zugriff. Der Teilnehmer folgt auf den Regelkatalog und steht vor der Objektkomponente. Die nicht
genehmigten Zuweisungen des Zugriffs braucht erst die Startfolge.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `binden` | Zielkonfigurationen, `SecretProvider`, `provisioningEnabled`; bleibt vor der ersten Verbindung |
| `AdoptOperatorBindings` | `DH`, Speicher von `blf-security`, `sourceProfiles`, `targetRemoval`; eigene Klasse `Betreiberbindung`, weil es sie auch ohne Provisionierung für Quellen gibt; Ausgang für Ziele und Restore-Schritt |
| `BetreibergebundenesZiel` | Ziel, Referenz, Betreiberbindungen |
| `DesiredStateRecorder` | Objekte, Beziehungen, Speicher von `open-iam-provisioning`, Uhr, Audit-Schreiber der Prozessschritte, gebundene Ziele, Zuweisungen in der Registry; aus der Identität das Verzeichnis |
| `ProvisioningMutationParticipant` | Speicher, Beziehungen, Katalog, Sollzustand, Uhr, Audit-Schreiber; Beitrag an die Objekte |
| `OrderProcessor` | `DH`, Speicher, Objekte, Beziehungen, gebundene Ziele, Urheberstände, `LookupKeyProvider`, `engineObservability` |
| `ProvisioningWorker` | Auftragsverarbeitung mit Bereitschaft, `WorkerBinding` |
| `ReferenceRecalculationRights` | gebundene Ziele; Zielrechte als Beitrag an die Objekte |
| Startteilnehmer | Vermerkbuch und Verzeichnis der Identität, nicht genehmigte Zuweisungen des Zugriffs |

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `AuftragssperrfolgeDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Provisionierung |
| `BetreibergebundenesKeycloakZielTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Provisionierung |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| V1 Prüfung vor Verbindung | unzulässige Ziele (vorhandene Fälle) | bisheriger Fehler, keine Verbindung | Zielprüfung hinter den Vorrat verschieben | Unit |
| V2 Meldung | Zuweisung in der vollen Anwendung | genau ein Auftrag im selben Commit | Empfänger nicht an den Zugriff übergeben | Unit |
| V3 Ohne Provisionierung | volle Anwendung ohne sie (vorhandene Fälle) | kein Auftrag, Zugriff läuft | Empfänger trotzdem binden | Unit |
| V4 Vorhandene Fälle | alle Fälle beider Klassen | unverändert grün | Auftrag vor dem Paar sperren; Ziel innerhalb der Transaktion rufen; gesperrten Mandanten übernehmen | E2E |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest; kein Code eines anderen Teils |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Mandanten in der gemeinsamen Datenbank, bei `AuftragssperrfolgeDurchstichTest` mit zufälliger, bei `BetreibergebundenesKeycloakZielTest` mit fester, nur dort benutzter Kennung |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus V4: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-357`, `SPEC-451` Nr. 6, `SPEC-531` | V1, V2, V3 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U2 |
| `SPEC-119` Nr. 3, `SPEC-301` Nr. 6 | V4 |
| DoD B | V4, M1 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: U2, Unit, je Ausschnitt ein Fall. Nr. 2, Nr. 4, Nr. 5 und Bericht: slice-849, slice-859, slice-861 |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md) liegt in `done/`.
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er läuft neben
[slice-854](slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md),
[slice-855](slice-855-messaging-der-basiskomposition-herausloesen.md) und
[slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md), und er wartet nicht auf slice-851
und slice-853.

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `open`: `slice-660` beginnt vorher; dann schneidet der Planner neu.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- `slice-660` zieht die Provisionierung auf eine Bibliothek um und trifft dieselben Stellen. Wer zuerst
  beginnt, liefert dem anderen den Stand. **Ausgang:** offen bis zur Closure.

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
