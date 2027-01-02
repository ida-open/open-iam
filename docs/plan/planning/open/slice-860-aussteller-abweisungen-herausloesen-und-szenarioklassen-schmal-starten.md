# Slice slice-860: Aussteller-Abweisungen herauslösen und Szenarioklassen schmal starten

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
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 2 · `SPEC-352` Nr. 7 · `SPEC-382` Nr. 10 · `SPEC-386` Nr. 6 ·
`SPEC-536`. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Acht E2E-Klassen mit Szenarien zu Ausdrücken, Regelpaketen und Leserechten starten ohne
Identität, Zugriff, Prozesse, Provisionierung und Ablage. Die Zähler abgewiesener Aussteller sind ein
eigener Baustein, und `IssuerRejectionPostgresTest` startet nur ihn. Klassen, die keine Anwendung
starten, hängen nicht mehr an `Basiskomposition`.

**Anlass.** Die Bausteine der acht Klassen liegen mit
[slice-850](../done/slice-850-objekte-und-regeln-der-basiskomposition-herausloesen.md) vor; `SPEC-283` Nr. 2 d)
lässt für Szenarien einen Ausschnitt zu. Die Abweisungen brauchen allein die Datenhaltung.

**Klassen ohne Anwendung.** Betroffen sind die Klassen, deren aufgezeichneter Eingang `Basiskomposition`
enthält. Direkt rufen sie `BrokerIntakePostgresTest`, `PostgresPseudonymVaultDurchstichTest`,
`PseudonymKeyStoreDurchstichTest` und über `TenantPolicyGraphFixture` die beiden `TenantPolicy`-Klassen;
über den Vorgabewert von `Freigabe` `ModelRecalculationPostgresTest` und `TenantModelPostgresTest`. Die
sechs übrigen ändert der Slice nur, wenn die Aufzeichnung die Klasse bei ihnen zeigt. Liegt die
Aufzeichnung aus `slice-845` noch nicht auf `main`, gelten die Namen in den Klassendateien.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Klassen: Sie stehen in den Slices ihrer Bausteine.
- `ReadBeforeChangePostgresTest` und `TenantContextPostgresTest`: Sie übergeben seit slice-850 den
  vollen Aufbau ausdrücklich und folgen in slice-853 und slice-855.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein Aussteller.** `IssuerRejections`, ihr Worker und der Nachweis der
      Ausstellerschlüssel entstehen in einer eigenen Klasse aus der Datenhaltung. Die Basiskomposition
      verhält sich wie vorher.
- [ ] **B. Umstellung.** Die acht Szenarioklassen und `IssuerRejectionPostgresTest` starten schmal; kein
      Szenario, kein Fall und keine Prüfung entfällt.
- [ ] **C. Feste Werte.** Die betroffenen Klassen ohne Anwendung rufen `Referenzwerte`.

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
| `D/AusdruckFixture.kt`, `D/TenantIsolationFixture.kt`, `D/ReadRightsFixture.kt` | update | bauen ohne Angabe den Ausschnitt; der Typ `role` entfällt in den beiden letzten |
| `K/Ausstellerabweisungen.kt` | create | A |
| `K/Basiskomposition.kt`, `K/Referenzwerte.kt` | update | A: reicht durch; C: feste Werte, soweit diese Klassen sie rufen |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Freigabe.kt` | update | C: Vorgaben aus `Referenzwerte` |
| `Referenzschema.kt` daneben | update | C: falls die Aufzeichnung es zeigt |
| `T/komposition/AusstellerabweisungenTest.kt` | create | A |
| Die acht Szenarioklassen, `D/IssuerRejectionPostgresTest.kt` | update | B |
| Die betroffenen Klassen ohne Anwendung, `D/TenantPolicyGraphFixture.kt` | update | C |
| `tools/repo/process-proof/soll.tsv` | update | A |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

`TenantIsolationFixture` und `ReadRightsFixture` nutzen auch `ReadBeforeChangePostgresTest` und
`TenantContextPostgresTest`; dieser Slice ändert beide Dateien nicht.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch. Baustein Aussteller-Abweisungen:

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `IssuerRejections` | `DH`, Speicher von `blf-security`, Kennung der Installation, `issuerRejectionLimits`, `eventCausesCleanupBatchSize`, `engineObservability` |
| `IssuerRejectionWorker` | `IssuerRejections`, `WorkerBinding`; endet an der bisherigen Stelle |
| `AuditIssuerKeyRecord` | Arbeitstransaktion, Audit-Kette, Versuche, Bereitschaft der Anwendung und des Aufrufers |

**Muss vorher stehen:** Datenhaltung, Speicher von `blf-security` und `WorkerBinding`. Kein anderer
Baustein braucht ihn beim Bau.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `AusdruckWerteDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `AusdruckAbweisungDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `RegelpaketeDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `RegelpaketAbloesungDurchstichTest` | Datenhaltung, Katalog, Objekte |
| `TenantBoundaryPostgresTest` | Datenhaltung, Katalog, Objekte; Mandantenmodell |
| `ObjectReadRightsPostgresTest` | Datenhaltung, Katalog, Objekte; Mandantenmodell |
| `AttributeQuestionsPostgresTest` | Datenhaltung, Katalog, Objekte; Mandantenmodell |
| `ReadStandPostgresTest` | Datenhaltung, Katalog, Objekte; Mandantenmodell |
| `IssuerRejectionPostgresTest` | Datenhaltung, Aussteller-Abweisungen |
| `BrokerIntakePostgresTest` | keine, schon heute ohne Anwendung |
| `PostgresPseudonymVaultDurchstichTest` | keine, schon heute ohne Anwendung |
| `PseudonymKeyStoreDurchstichTest` | keine, schon heute ohne Anwendung |
| `TenantPolicyGraphDurchstichTest` | keine, schon heute ohne Anwendung |
| `TenantPolicyRuleDurchstichTest` | keine, schon heute ohne Anwendung |
| `AuditVerifierDurchstichTest` | keine, schon heute ohne Anwendung |
| `OperatorBindingPostgresTest` | keine, schon heute ohne Anwendung |
| `PostgresSchemaDurchstichTest` | keine, schon heute ohne Anwendung |
| `ProvenanceUpgradeCatalogTest` | keine, schon heute ohne Anwendung |
| `RegistryTextUpgradeDurchstichTest` | keine, schon heute ohne Anwendung |
| `StandCauseUpgradePostgresTest` | keine, schon heute ohne Anwendung |
| `ModelRecalculationPostgresTest` | keine, schon heute allein `BlfModelComposition` |
| `TenantModelPostgresTest` | keine, schon heute allein `BlfModelComposition` |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| T1 Szenarien | alle Fälle der acht Szenarioklassen | unverändert grün | je Fixture und je eigenem Aufbau eine: Ausdruckswert ohne Typprüfung annehmen; abgelöstes Paket weiter anwenden; Mandant im Modell nicht prüfen; Leserecht am Attribut nicht prüfen; zweiter Lesestand im selben Aufruf | E2E |
| B1 Zähler und Sammelereignis | die Fälle von `IssuerRejectionPostgresTest` | unverändert | Sammelarbeit ohne Prüfung der Bereitschaft; Fensterende um 1 ms verschoben | E2E |
| C1 Kein Name | Eingang der 13 Klassen ohne Anwendung | keiner enthält `Basiskomposition`, ausgenommen `const`-Werte | eine Klasse ruft `Basiskomposition.registry()`; `Freigabe` mit Vorgabe aus `Basiskomposition` | Messung M1 |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest; kein Code eines anderen Teils. Für die 13 Klassen ohne Anwendung enthält er auch `Basiskomposition` nicht |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Datenbank je Klasse oder Fall; `PostgresSchemaDurchstichTest` liest allein das angelegte Schema der gemeinsamen Datenbank |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus T1 und B1: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 und C1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-352` Nr. 7, `SPEC-536` | U1, U2, B1 |
| DoD B; `SPEC-382` Nr. 10, `SPEC-386` Nr. 6 | T1, B1, M1 |
| DoD C | C1 |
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
  blockierenden Befund. Was
  es unter `slice-862` nennt, steht jetzt hier.

**Nebeneinander.** Er läuft neben
[slice-851](slice-851-pseudonyme-der-basiskomposition-herausloesen.md),
[slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md) und
[slice-853](slice-853-prozesse-der-basiskomposition-herausloesen.md); in `Basiskomposition.kt` ändert er
eigene Stellen, eine Testdatei teilt er mit ihnen nicht.

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: Eine Klasse zeigt einen Produktfehler, oder ein fester Wert lässt sich nicht
  ohne Teile der Anwendung bilden; diese Klasse bleibt zurück.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Ohne den Typ `role` bindet der Ausschnitt das Mandantenmodell auf eigenem Weg. Die Mutation zum
  Mandanten im Modell zeigt, dass es wirkt. **Ausgang:** offen bis zur Closure.
- Ein fester Wert an zwei Orten kann auseinanderlaufen. `Basiskomposition` reicht deshalb an
  `Referenzwerte` durch und hält keine eigene Fassung. **Ausgang:** offen bis zur Closure.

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
