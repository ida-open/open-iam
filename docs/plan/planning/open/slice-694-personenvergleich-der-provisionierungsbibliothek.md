# Slice slice-694: Personenvergleich der Provisionierungsbibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), i) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) ·
[ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md) Teil B,
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md)

**Berührte Spec-Stellen:** `SPEC-341` Nr. 1 · `SPEC-346` Nr. 10 · `SPEC-348` Nr. 3 bis Nr. 5, Nr. 8 und Nr. 13 ·
`SPEC-675` Nr. 5 · `SPEC-679` Nr. 3 · `SPEC-681` · `SPEC-682` (`PRV-CT-176`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Verlangt die Bibliothek zwei Personen, genügt es bei eingebundener Identitätsverwaltung nicht, dass jemand
sein zweites Anmeldekonto benutzt. Ohne sie vergleicht die Bibliothek wie bisher die Anmeldekonten.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md) angelegt. Er liegt nach slice-698, weil erst
dann alle sechs Stellen bestehen, die zwei Personen verlangen: Vorlage mit neuer Fassung (slice-541, 663) und
Nachfolgerin (slice-659), Aufgeben und Übernehmen (slice-682), Abwesenheit (slice-686), Löschen bei verlorener Kennung
(slice-693), Stilllegung mit Rest (slice-697, 698). So bleibt der Fall ungeteilt. Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Regeln je Stelle bei gleichem Principal — die Slices, die sie bauen (`PRV-CT-77`, `PRV-CT-109`, B-16, AB-9, BE-6,
  SR-6).
- `iam` — Vorlage und Freigabe prüft dort das Framework schon nach `SPEC-348`.
- Zwei nicht zugeordnete Anmeldekonten eines Menschen — für die Bibliothek nicht erkennbar
  ([ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md)); die Dokumentation nennt die Prüfung durch die
  Fachdomäne.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Vergleich mit Identitätsverwaltung:** früherer und heutiger Stand an jeder Stelle, Reihenfolge mit einer
      Zuordnung; PV-1 bis PV-10 und PV-15 sind grün, ihre Mutationen rot.
- [ ] **Vergleich ohne sie, Sichten und Löschumfang:** PV-11 bis PV-14 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die Stellen mit zwei Personen, den Unterschied mit und ohne
      Identitätsverwaltung und die Prüfung durch die Fachdomäne mit `expectedVersion`.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün. Den Übergangsfall „Personenvergleich bis slice-694“ aus
      slice-541 ersetzt PV-1; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
- [ ] Der Slice ändert die Schleife in der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | `ActorRecord` der ersten Handlung je Vorlage, Vermerk, erster Bestätigung und Löschfreigabe; Vergleich über `PrincipalIdentity`, sonst über den Principal; Zähler der Zuordnungen vor jeder Sperre |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-176`, mit und ohne gebundene `PrincipalIdentity` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. P1 und
P2 gehören derselben Identität, P3 einer von ihr verantworteten Dienstidentität, P4 einer anderen Person, P5 keiner.
„Abgewiesen“ heißt `FOUR_EYES_VIOLATION` ohne Wirkung.

**Mit Identitätsverwaltung** (`SPEC-675` Nr. 5, `SPEC-348` Nr. 5):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| PV-1 Dieselbe Person | B, `PRV-CT-176` | Vorlage durch P1: Freigabe durch P1, P2 und P3 je abgewiesen | Allein Principals verglichen; Dienstidentität nicht mitgezählt |
| PV-2 Andere Person | B, `PRV-CT-176` | Vorlage durch P1: Freigabe durch P4 und, eigener Lauf, durch P5 gelingt | Ein Principal ohne Identität wird abgewiesen |
| PV-3 Vorlegender umgeordnet | B, `PRV-CT-176` | P2 legt vor und wird danach einer anderen Identität zugeordnet: Freigabe durch P1 abgewiesen | Allein der heutige Stand zählt |
| PV-4 Freigebender umgeordnet | B, `PRV-CT-176` | P1 legt vor, danach wird P4 dessen Identität zugeordnet: Freigabe durch P4 abgewiesen | Allein der Stand der ersten Handlung zählt, auch für den Freigebenden |
| PV-5 Erst danach zugeordnet | B, `PRV-CT-176` | P5 legt vor und wird danach der Identität von P4 zugeordnet: Freigabe durch P4 abgewiesen | Allein der Stand der ersten Handlung zählt für den Vorlegenden |
| PV-6 Neue Fassung und Nachfolgerin | B, `PRV-CT-176` | Je eigener Lauf wie PV-1 und PV-3 | Vergleich allein bei der ersten Vorlage; `ActorRecord` je Bindung statt je Fassung |
| PV-7 Aufgeben und Übernehmen | B, `PRV-CT-176` | `releaseOwnership` durch P1, `adopt` durch P2: abgewiesen | `adopt` vergleicht Principals |
| PV-8 Abwesenheit | B, `PRV-CT-176` | `confirmAbsence` durch P1, danach durch P2: abgewiesen | `confirmAbsence` vergleicht Principals |
| PV-9 Löschen bei verlorener Kennung | B, Zusatz nach `SPEC-675` Nr. 4 g) und Nr. 5 | `releaseRemoval` durch P1, `confirmRemoval` durch P2: abgewiesen; durch P4 gelingt es | `confirmRemoval` vergleicht Principals |
| PV-15 Stilllegung mit Rest | B, Zusatz nach `SPEC-675` Nr. 5 und Nr. 7 f) | `abandonBinding` durch P1, danach durch P2: abgewiesen; durch P4 gelingt es. Eigener Lauf mit `lateEffectsExcluded` an einer stillgelegten Bindung: gleich | `abandonBinding` vergleicht Principals |
| PV-10 Gleichzeitige Zuordnung | B, `PRV-CT-176` | Zuordnung und Freigabe gleichzeitig, Haltepunkt je vor und nach dem Vergleich: nacheinander, nie eine Freigabe durch dieselbe Person. Der Lauf ist nur gültig, wenn der Haltepunkt erreicht ist | Vergleich ohne Zähler der Zuordnungen |

**Ohne Identitätsverwaltung, Sichten und Löschumfang** (`SPEC-675` Nr. 5, `SPEC-679` Nr. 3):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| PV-11 Principals | B, `PRV-CT-176` | P1 und P1 abgewiesen, P1 und P2 gelingt | Fehlende Identitätsverwaltung verhindert die Freigabe |
| PV-12 Anderer Aussteller | B, `PRV-CT-176` | Gleiche `principalId` mit anderem `issuer` gelingt | Allein `principalId` verglichen |
| PV-13 Sichten | B, `PRV-CT-176` | In beiden Läufen zeigen sie `PrincipalRef` | Sicht nennt die Identität |
| PV-14 Ende des `ActorRecord` | B, Zusatz nach `SPEC-679` Nr. 3 | Er entfällt mit der Fassung, dem Vermerk, der Bestätigung einer Abwesenheit oder Stilllegung und der Löschfreigabe | je Stelle: Er bleibt stehen |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Identitätsverwaltung | eingebunden · nicht |
| Erste und zweite Handelnde | derselbe Principal · dieselbe Identität · verantwortete Dienstidentität · andere Person · ohne Identität; gleicher · anderer `issuer` |
| Zuordnung zwischen den Handlungen | unverändert · erste · zweite Handelnde umgeordnet · erstmals zugeordnet · gleichzeitig mit der zweiten Handlung |
| Stelle | Vorlage · neue Fassung · Nachfolgerin · Aufgeben und Übernehmen · Abwesenheit · Löschfreigabe und Bestätigung · Stilllegung mit Rest |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat PV-1 bis PV-15 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md) beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vergleich geht nicht an allen Stellen in einem Review
  durch; die Naht liegt zwischen PV-6 und PV-7.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zu diesem Slice genügt an jeder Stelle ein zweites Anmeldekonto derselben Person. Verhindert ist die Folge
  dadurch, dass es davor kein Release gibt. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
