# Slice slice-852: Identität und Zugriff der Basiskomposition herauslösen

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
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-341` Nr. 1 · `SPEC-386` · `SPEC-388` Nr. 1 · `SPEC-402` Nr. 7. Der
Slice ändert keinen dieser Texte.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Identität und Zugriff sind zwei eigene Bausteine. Sieben E2E-Klassen starten ohne Prozesse,
Provisionierung und Ablage.

**Anlass.** Die Prozess-, Provisionierungs- und Ablageklassen bauen auf diesen beiden Teilen auf; ohne
sie lassen sie sich nicht schmal starten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Klassen, die zusätzlich Prozesse oder die Ablage prüfen:
  [slice-857](slice-857-prozess-und-zugriffsklassen-schmal-starten.md) und
  [slice-854](slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md).
- Registrierung von Rollen und Konten in der Basiskomposition: `slice-608` und `slice-609`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] **A. Identität.** Verzeichnis, Principals, Ruhen, Wächter, Teilnehmer, Personen- und
      Organisationsanlage liegen in einer eigenen Klasse.
- [ ] **B. Zugriff.** Zuweisungsschranke, Rechtevergleich, Teilnehmer und Lesesichten liegen in einer
      eigenen Klasse. Die Meldung an die Provisionierung und die Verteilung der Befehle an Prozesse sind
      Anschlüsse, die fehlen dürfen.
- [ ] **C. Umstellung.** Die sieben Klassen der Tabelle starten schmal; kein Fall und keine Prüfung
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
| `K/Identitaet.kt`, `K/Zugriff.kt` | create | A, B |
| `K/Basiskomposition.kt` | update | A, B |
| `T/komposition/IdentitaetUndZugriffTest.kt` | create | A, B: Zugang im Ausschnitt, Zellen I1 bis I4 |
| Die sieben Testklassen der Tabelle | update | C |
| `D/LegacyIdentityFixture.kt`, `D/ReferenzStartarchiv.kt` | update | C: Schlüssel ohne Ablage erhältlich |
| `tools/repo/process-proof/` | update | A, B |
| `tools/repo/solid/ausnahmen.txt` | update | Zeilen der umgestellten Dateien zu `SOLID-E2E-01` entfallen, soweit es sie gibt |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle; was die umgestellten Klassen starten |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Identität.** Eingang: Datenhaltung, Katalog, Objektspeicher, Typen, Speicher des Moduls,
`LookupKeyProvider`, Archiv der Vermerke, Autorisierung der Zusammensetzung. Er bindet die Lesung der
Handelnden vor die Autorisierung, den Wächter und den Teilnehmer an die Objekte.

**Baustein Zugriff.** Eingang: Datenhaltung, Katalog, Objekte, Identität, Mandantenmodell,
`PolicyQuellen`, Speicher des Moduls. Ohne registrierten Typ `role` fehlt der Rechtevergleich wie
bisher. Die Zuweisungsschranke nennt ihre Befehle; sie an den Prozesskern zu geben ist Sache der
Zusammensetzung.

**Muss vorher stehen:** für die Sichten der Identität (Verzeichnis, Principals, Ruhen, Revision)
Datenhaltung, Speicher des Moduls, `Objektspeicher` und Suchschlüssel. Die Sichten selbst stehen vor
Autorisierung und Regelkatalog; Ruhen liest den Katalog erst beim Aufruf. Wächter und Teilnehmer der
Identität folgen auf den Regelkatalog. Der Zugriff folgt auf diese Sichten, den Regelkatalog,
Regelstände und Ereignisschreiber aus dem Baustein Objekte und den Empfänger der Meldung; er steht vor
der Objektkomponente und dem Prozesskern.

**Argumente der heutigen Teile.** `DH` steht für das, was die Datenhaltung liefert: Arbeitstransaktion,
Lesestand der Rechte, Mandanten, Audit-Kette, Audit-Schreiber, Zähler, Uhr, Bereitschaft. U1 geht die
Tabelle Zeile für Zeile durch.

| Heutiger Teil | Argumente und ihre Herkunft |
|---|---|
| `RecordIdentityDirectory`, `RecordPrincipalIdentity`, `RecordDormancy`, `RecordAssignmentRevision` | Speicher von `open-iam-identity`, Beziehungen, `LookupKeyProvider`, Relationen des Katalogs, Kennzeichen der Typen |
| `RecordDurableMarkLedger` | Speicher von `open-iam-identity`; Ausgang für Ablage und Provisionierung |
| `IdentityReadAuthorization` | Autorisierung der Zusammensetzung, Principal-Sicht |
| `IdentityMutationGuard`, `IdentityMutationParticipant`, `DormantRelationWriter` | Speicher, Verzeichnis, Revision, Katalog samt Quelltyp, Kennzeichen der Typen, Urheberstände, Uhr; Beitrag an die Objekte |
| `PersonCreation`, `OrganisationRootCreation` | registrierte Identität, Typ `org_unit`; Beitrag an die Objekte |
| `ReferenceIdentityReads`, Vergleich der Personen | Principal-Sicht, Ruhen, `ObjectQueryPort`; der Vergleich geht an die Prozesse |
| `AssignmentGate` | Objekte, Beziehungen, Speicher von `open-iam-access`, Ereignisse, Audit-Schreiber der Prozessschritte (ohne Prozesse der einfache), Uhr, Urheberstände, registrierter Typ `account`; aus der Identität Verzeichnis, Revision, Personen samt Sperre; Rechtevergleich; Beitrag Provisionierung oder `assignmentParticipant`: Empfänger der Meldung |
| `ModelRightsChangeGuard` mit `RuleGraphCalculationPreview` | Mandantenmodell, Vergleichs- und Vorschauquelle aus `PolicyQuellen`, Regelstände der Worker aus dem Baustein Objekte, Katalog, Objekte, Beziehungen, Aufträge; aus der Identität Principal-Sicht, Ruhen, Sperre; wirksame und geplante Rollen |
| `AccessMutationParticipant` | Zuweisungsschranke, Speicher von `open-iam-access`, Katalog, Objekte, Urheberstände, Ereignisse, Uhr |
| `ReferenceAccessReads` | Speicher von `open-iam-access`, Objekte, Principal-Sicht, Ruhen, wahlweise offene Anfragen; die Autorisierung mit Rollen liest sie erst beim Aufruf |
| `RecordEffectiveRoles` als `UnapprovedAssignments` | Speicher von `open-iam-access`, Objekte; Ausgang für die Provisionierung |
| Startteilnehmer beider Module | Identität: Wächter, Principal-Sicht, Suchschlüssel, Archiv der Vermerke, Empfänger der Meldung; Zugriff: Verzeichnis, Revision, Empfänger der Meldung |

**Startprüfung.** Die Pflicht zu Suchschlüssel und beiden Archiven gilt der Basiskomposition und bleibt
dort. Der Ausschnitt verlangt den Suchschlüssel, sobald die Identität gewählt ist, und die Archive
allein mit der Ablage.

**Zusammensetzung.** Die Basiskomposition ruft den Baustein an der Stelle, an der das Teil heute
entsteht. Öffentliche Mitglieder und Konstruktorparameter bleiben. Im Nachweis der Prozessübergänge
zieht jeder gehaltene Körper mit um; das Review vergleicht die Einträge vorher und nachher.

**Testklassen dieses Slice** mit den Teilen, die sie danach starten:

| Testklasse | Teile |
|---|---|
| `DurchstichTest` | Datenhaltung, Katalog, Objekte, Identität |
| `PrincipalIdentityDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität |
| `AccessReadDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff |
| `AccessSourcesContractDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff |
| `RegistryLegacyDurchstichTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff |
| `MutationRightsPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff |
| `DependencyAnalysisPostgresTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff |

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| U1 Übergaben | volle Anwendung, je Eingang des Bausteins ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit; ein vorhandener Fall genügt, §7 nennt ihn je Eingang |
| U2 Nichts Weiteres geladen | Ausschnitt mit diesem Teil; der Klassenlader weist `Basiskomposition` und die Teile ab, die er nicht braucht | kein abgewiesener Name | `Basiskomposition` im Baustein nennen | Unit |
| I1 Startprüfung | volle Anwendung ohne Suchschlüssel, ohne je ein Archiv (vorhandene Fälle) | bisheriger Fehler vor der ersten Verbindung | Prüfung in den Baustein Identität verschieben, hinter die Verbindung | Unit |
| I2 Handelnder vor Autorisierung | inaktive Identität liest (vorhandener Fall) | abgewiesen | Lesung der Handelnden nicht binden | E2E |
| I3 Teilnehmer | Löschung mit Zuweisung und Verknüpfung in der vollen Anwendung | Teilnehmer beider Bausteine beteiligt, Reihenfolge wie bisher | je einen nicht an die Objekte übergeben | Unit |
| I4 Ohne Provisionierung | Zuweisung im Ausschnitt ohne Empfänger der Meldung | Zuweisung gespeichert, kein Auftrag | fehlenden Empfänger als Fehler behandeln | Unit |
| I5 Vorhandene Fälle | alle Fälle der sieben Klassen | unverändert grün | eigenen Vorteil nicht abweisen; Ruhen der Rollenverantwortung nicht lesen | E2E |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung wie in slice-848 §3 |

**Stempel je Testklasse**, für alle Klassen der Tabelle:

| Angabe | Festlegung |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make e2e-embedded`, sobald es mit [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) Ergebnisse übernimmt; bis dahin fährt jede Klasse in jedem Lauf |
| Eingang | Testklasse, ihre Fixtures und die Teile aus der Tabelle oben; neutrale Schemas und die übrigen gelesenen Ressourcen; PostgreSQL und Schemagenerator mit Digest; kein Code eines anderen Teils |
| Wechselnde Werte | kein neuer. Port, Projektname und temporäre Ordner ersetzt `wechselnd-e2e.tsv` aus [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md); Uhrzeit und Zufallskennungen entstehen im Test und stehen nicht im Eingang. Zeigt die Aufzeichnung einen neuen Wert, bekommt er dort eine Zeile mit Grund |
| Daten | eigene Datenbank je Klasse oder Fall; `DurchstichTest` eigene Mandanten in der gemeinsamen Datenbank je Fall |
| Teile | Tabelle oben |
| Beleg, gleicher Stand | Übernimmt das Target schon Ergebnisse je Klasse, nennt ein zweiter Aufruf am selben Stand jede Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-844](slice-844-aufzeichnung-in-jedem-lauf-einschalten.md) belegt es für jede Klasse |
| Beleg, geänderter Eingang | Mutationen aus I2 und I5: Die betroffene Klasse fährt und ist rot, ohne weiteren Lauf. M1 zeigt, dass kein anderer Teil im Eingang steht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A; `SPEC-341` Nr. 1 | I1, I2, I3 |
| Übergaben an den Baustein; Ausschnitt ohne weitere Teile | U1, U2 |
| DoD B; `SPEC-386`, `SPEC-388` Nr. 1, `SPEC-402` Nr. 7 | I3, I4, I5 |
| DoD C | I5, M1 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt ungenannt die Stufe |
| Fitness Function der [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md) | Nr. 1: U2, Unit, je Ausschnitt ein Fall. Nr. 2, Nr. 4, Nr. 5 und Bericht: slice-849, slice-859, slice-861 |
| Fitness Function der [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | `make process-proof-check` mit vollständiger Sollform |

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
und [slice-853](slice-853-prozesse-der-basiskomposition-herausloesen.md).

Ausnahmen, Matrix, Stempel und `soll.tsv` sind allen Slices der Welle gemeinsam. Der spätere Zweig
erzeugt Matrix, Stempel und `soll.tsv` aus dem zusammengeführten Stand neu.

**Rückführungen:**

- `in-progress` → `next`: Der Zyklus zwischen Katalog, Ruhen und Rechtevergleich verlangt eine Änderung
  an einem Kernmodul; dann bleibt die Identität allein.
- `in-progress` → `open`: Eine Zelle lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Heute lösen verzögerte Werte Zyklen zwischen Katalog, Ruhen und Rechtevergleich auf. Ein Umzug kann
  sie früher auswerten. I1 bis I3 und der E2E-Lauf vor dem Review fahren diese Folge. **Ausgang:** offen
  bis zur Closure.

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
