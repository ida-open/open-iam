# Slice slice-854: Ablage und Restore der Basiskomposition herauslösen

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
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-125` g) · `SPEC-222` Nr. 5 · `SPEC-362` · `SPEC-411` · `SPEC-428` Nr.
3, Nr. 7 und Nr. 8. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ablage, Wiederanwendung und Restore sind ein eigener Baustein. Zehn E2E-Klassen starten damit
nur die Teile, deren Zeilen sie prüfen, darunter fünf Klassen, deren Fälle mehrere Teile berühren.

**Anlass.** Heute fragt jeder Start die Ablage ab, auch wenn kein Fall sie prüft. Die Klassen zu Ablage,
Restore und Modulverzeichnis prüfen bestimmte Teile und nicht deren Gesamtheit.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ablage und Restore am Ganzen: [slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md).
- `ReplayStartupPostgresTest`: Ein Fall wendet eine Ausnehmung für Konten an; Tabelle und
  Wiederanwendung gehören zur Provisionierung. Er steht in
  [slice-859](slice-859-test-am-ganzen-abschliessen.md).
- Die Pflicht zur Ablage in der Basiskomposition bleibt, wie sie ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Baustein.** Transport, Wiederanwendung, Restore-Schritt, Vermerke und Zustand der Ablage
      liegen in einer eigenen Klasse. Startfolge, Fehlercodes und Abschaltfolge der Basiskomposition
      bleiben gleich.
- [ ] **B. Umstellung.** Die zehn Klassen der Tabelle starten schmal. Die Aussage jedes Falls hat danach
      einen benannten Ort und eine rote Mutation.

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
| `K/Ablage.kt` | create | A |
| `K/Identitaet.kt` | update | A: Beitrag zu Lieferung, Rückstand und Anwenden der Vermerke |
| `K/Basiskomposition.kt`, `K/IdentityArchiveStartup.kt`, `K/ArchiveTransport.kt` | update | A |
| `T/komposition/AblageTest.kt` | create | A: Zugang im Ausschnitt, Zellen A1, A2 und A5 |
| Die zehn Testklassen der Tabelle | update | B |
| `tools/repo/process-proof/soll.tsv` | update | A |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Ablage.** Eingang: Datenhaltung, Objekte, Modulverzeichnis, Speicher von `blf-engine`,
Typstände, beide Archive, Einstellungen, Restore-Angabe, Schlüssel der Audit-Prüfpunkte, Beobachtung und
je gewähltem Teil dessen Mutations- und Startteilnehmer. Ausgang: Bericht, Rückstand, Prüfung der
Ketten, Transport. Ohne Ablage trägt der Ausschnitt seine Module ein und gibt die Bereitschaft frei,
ohne sie zu fragen. Ohne Identität gibt es kein Vermerkbuch: Transport und Rückstand laufen dann allein
für Löschungen. Vermerke in der Ablage bleiben liegen, und die Initialisierung meldet jede gefundene
Kategorie wie bei einem nicht gebundenen Modul. Lieferung, Rückstand und Anwenden der Vermerke gibt das
jeweilige Modul als fertigen Beitrag; der Baustein nennt keinen Typ aus `iam.identity` oder
`iam.provisioning`.

**Muss vorher stehen:** Objektkomponente, alle Mutationsteilnehmer, das Modulverzeichnis mit ihnen, die
Beiträge zu den Vermerken und, mit Restore-Angabe, die Betreiberbindungen und Startteilnehmer. Die
Prüfung der Einstellungen steht vor der Datenhaltung. Der Prozesskern muss erst zum Wiederherstellen der
Ausführungen nach dem Anwenden bereit sein; der Transport beginnt nach `READY`.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `ArchiveSettings` | `archiveConfiguration`, `archivePolicy`, Kennung der Installation, Angabe je Archiv; die Prüfung bleibt vor der ersten Verbindung |
| `ArchiveState` | `DH`, Speicher von `blf-engine`, Bindung der Kette an die Installation, Kennung der Installation, `archiveObservability` |
| `ReplaySubjectBinding`, `ArchiveDeletionReplay`, `IdentityArchiveStartup` | `DH`, Archiv der Löschungen, Archiv der Vermerke, Modulverzeichnis, Objektspeicher, Objektkomponente, Mutationsteilnehmer der gewählten Teile, Typstände, `archiveObservability` |
| `SourceMarkArchiveReplay` | fertiger Beitrag der Identität aus `DH`, Archiv der Vermerke, ihrem Speicher, Urheberständen, `archiveObservability` |
| `AccountExemptionArchiveReplay` | fertiger Beitrag der Provisionierung aus `DH`, Archiv der Vermerke, ihrem Speicher, Vermerkbuch der Identität, `archiveObservability` |
| `ArchiveTransport` mit `DeletionArchiveDelivery` | `DH`, Objektspeicher, Archiv der Löschungen, `archiveObservability`; fertiger Beitrag der Identität: `MarkArchiveDelivery` aus `DH`, Vermerkbuch und Archiv der Vermerke |
| `StoredAuditRecovery`, `StoredAuditVerifier`, `RestoreInitialization` | `DH` samt schreibfreiem Lesebild, `auditKeys`, Kennung der Installation, `archiveObservability`; allein mit Restore-Angabe |
| `RestoreStep` | Restore-Angabe, Startteilnehmer der gewählten Teile, Betreiberbindungen |
| Rückstand der Ablage | `DH`, offene Löschungen des Objektspeichers; Beitrag Identität: offene Vermerke |
| Startfolge | Modulverzeichnis, Startteilnehmer, Restore-Schritt, Anwenden der Löschungen und Vermerke, Erfassen der Einstellungen |

**Fünf Klassen über mehrere Teile.** Keiner ihrer Fälle prüft das Zusammenspiel aller Teile. Je Fall:

| Fall | Ziel | Rote Mutation |
|---|---|---|
| `ArchivabschaltungPostgresTest`, Wiederanschluss und Zurücksetzen | bleibt, schmal | Ausstehendes beim Abschalten löschen |
| dieselbe, Sperre bleibt nach ihrem Ende beendet | bleibt, schmal | Vermerk der Beendigung nach der Anwendung schreiben |
| dieselbe, Restore ohne Ablage | bleibt, schmal | Abschaltung vor dem Restore erfassen |
| dieselbe, gleichzeitige Instanzen | bleibt, schmal | Zeile ohne Sperre schreiben |
| dieselbe, Ausfall im Betrieb | bleibt, schmal | Ausfall schaltet die Ablage ab |
| dieselbe, Datenhaltung als Archiv | bleibt, schmal | Prüfung nach dem Eintragen der Module |
| `ArchivwiederanwendungPostgresTest`, alle fünf Fälle | bleiben, schmal | je Fall: Vermerk zweimal anwenden; beendeten Vermerk wieder setzen; vorgemerkten Zugriff auslassen; unbekannten Ereignistyp zulassen; keine Instanz je Zugriff |
| `RestoreAngabePostgresTest`, alle vier Fälle | bleiben, schmal | Restore vor der Prüfung der Ablage erfassen; zweite Instanz erfasst erneut; Prüfpunkt ohne Angabe nachholen; Kettenkopf nicht lesen |
| `ModuleRegistryPostgresTest`, vollständiges Rollenprofil | bleibt, schmal; der Satz „führt alle Artefakte“ der Basiskomposition steht in Schritt W1 von `GanzerWegTest` | fehlenden Teilnehmer eines Typs nicht melden |
| dieselbe, Austragen | bleibt, schmal | Leere nur im ersten Mandanten prüfen |
| dieselbe, Bestandsaufbau | bleibt, schmal | Vermerke ohne Archivbindung annehmen |
| `AustrittUeberAlleModuleTest` | bleibt, schmal: Speicherliste aus `referenceModuleStores` ohne Start einer Anwendung; dass die Basiskomposition diese Liste führt, steht in Schritt W1 | einen Speicher aus der Liste nehmen |

Kein Fall fällt weg. Den ersten Fall von `ModuleRegistryPostgresTest` benennt der Slice um, weil er
danach nicht mehr alle Artefakte nennt. Die Zeile für die Umzugsbilanz
([ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md)) steht hier vor dem Bau mit dem endgültigen neuen
Namen. Schritt W1 liegt seit [slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md) vor.

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `PseudonymPurgeDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Ablage |
| `PseudonymRekeyDurchstichTest` | Datenhaltung, Katalog, Objekte, Pseudonyme, Ablage |
| `UnknownCausesRestorePostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Ablage |
| `RelationStandPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Ablage |
| `GuardStandPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse, Ablage |
| `ArchivabschaltungPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Ablage |
| `ArchivwiederanwendungPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse, Ablage |
| `RestoreAngabePostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Ablage |
| `ModuleRegistryPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Ablage |
| `AustrittUeberAlleModuleTest` | Datenhaltung, Speicherliste, Ablage der Vermerke |

Ein Ausschnitt mit Ablage bekommt je Fixture genau die Teile, deren Tabellen der Fall prüft. Zeigt der
Bau, dass ein Fall einen weiteren Teil braucht, steht der Teil mit der Zeile, die ihn verlangt, in §7.

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| A1 Startfolge | volle Anwendung mit und ohne Restore-Angabe (vorhandene Fälle) | Erreichbarkeit, Eintragen, Restore, Einstellungen, Anwenden, Prüfen in dieser Folge | zwei Schritte vertauschen | Unit |
| A2 Ende | Ende der vollen Anwendung, laufende Lieferung | Annahme endet zuerst, Transport vor Modulverzeichnis und Vorrat | Transport nach dem Vorrat schließen | Unit |
| A3 Vollständigkeit | volle Anwendung | alle Artefakte im Modulverzeichnis, alle Speicher in `recordStores` | je eines weglassen | E2E (W1) |
| A4 Vorhandene Fälle | alle Fälle der zehn Klassen | unverändert grün | Tabelle oben; für die fünf übrigen Klassen: unbekannte Urheber beim Anwenden nicht setzen; Restore-Fall ohne neue Läufe | E2E |
| A5 Ohne Identität | Ausschnitt mit Ablage ohne Identität; in der Ablage liegen ein Löscheintrag und ein Vermerk | Löschung angewendet; Vermerk unverändert, seine Kategorie einmal gemeldet | Vermerke nicht abfragen | Unit |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest, bei Klassen mit dem Teil Ablage auch deren Datenbank; kein Code eines anderen Teils |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Datenbank je Klasse oder Fall; `AustrittUeberAlleModuleTest` eigene Mandanten in der gemeinsamen Datenbank |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus A4: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-428` Nr. 3 und Nr. 7 | A1, A2 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U2 |
| `SPEC-125` g), `SPEC-222` Nr. 5, `SPEC-362`, `SPEC-411` | A4 |
| `SPEC-428` Nr. 8, `SPEC-362` Nr. 6 d) | A3, A4, A5 |
| DoD B | A3, A4, M1 |
| Fitness Function der [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) | `make umzugsbilanz` in `make gates` |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: U2, Unit, je Ausschnitt ein Fall. Nr. 2, Nr. 4, Nr. 5 und Bericht: slice-849, slice-859, slice-861 |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`):

- [slice-851](slice-851-pseudonyme-der-basiskomposition-herausloesen.md),
  [slice-852](slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md),
  [slice-853](slice-853-prozesse-der-basiskomposition-herausloesen.md) und
  [slice-861](../in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md) liegen in `done/`.
- Das [Planreview](../../../reviews/2027-01-01-slice-849-862-plan-review.md) ist ohne offenen
  blockierenden Befund.

**Nebeneinander.** Er läuft neben [slice-855](slice-855-messaging-der-basiskomposition-herausloesen.md),
[slice-856](slice-856-provisionierung-der-basiskomposition-herausloesen.md) und
[slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md). Mit slice-855 und slice-856 teilt
er `Basiskomposition.kt` an getrennten Stellen, mit slice-857 keine Datei. Den Beitrag der
Provisionierung zu den Ausnehmungen baut bis dahin die Zusammensetzung; der spätere der Zweige 854 und
856 zieht ihn in `K/Provisionierung.kt`.

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: Die fünf Klassen über mehrere Teile gehen in einen eigenen Slice, wenn der
  Umfang für ein Review zu groß wird.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Die Wiederanwendung verlangt Teilnehmer aller eingetragenen Module. Im Ausschnitt sind weniger
  eingetragen; die Abweisung bei fehlendem Teilnehmer prüft allein `ModuleRegistryPostgresTest`.
  **Ausgang:** offen bis zur Closure.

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
