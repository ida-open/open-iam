# Slice slice-670: Geschützte Typen einer externen Fachdomäne

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ·
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-253` Nr. 10 d), Nr. 12 d) und e) · `SPEC-341` Nr. 1 c) · `SPEC-366` Nr. 1 a) ·
`SPEC-423` Nr. 1 · `SPEC-428` Nr. 3 b) · `SPEC-446` Nr. 7 · `SPEC-120` · `SPEC-085` (`E2E-065` (a) bis (d), (r), (t),
(u) am Typ, (v))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne außerhalb des Frameworks schützt einen eigenen Typ: Objekte und Relationen ändern sich allein
mit einer Genehmigung, die ihr Wächter genau prüft und die im selben Commit verbraucht wird.

**Herkunft:** [ADR-0174](../../adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md), vom Operator am
2026-12-23 angenommen. Der Schutz hatte keinen Träger. Heute weist die Registrierung `@ParticipantRequired` an jedem
anderen Typ als `identity` ab.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Attribute einer Erweiterung am Wächter und (u) in einer Erweiterung —
  [slice-662](slice-662-eigene-typen-fuer-erweiterungen-freigeben.md), der eigene Typen erweiterbar macht.
- Zurückhalten eines öffnenden Entfernens nach dem Anwenden des Löschprotokolls (`E2E-065` (f) bis (q), (s), (w)) —
  [slice-672](slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md); es braucht die Angaben zur
  Wirkung des Entfernens aus slice-658. Bis dahin bindet keine Hauptquelle eine andere Fachdomäne als `iam` an die
  Bibliothek (G-1, danach G-5), und es gibt kein Release.
- Eigene Datensätze eines Moduls — [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md); hier
  nutzt die
  Testfachdomäne sie für ihre Genehmigungen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Schutz:** Wächter und Verbrauch der Genehmigung über alle Schreibwege; S-1 bis S-7, S-13 und S-14 sind grün,
      ihre Mutationen rot.
- [ ] **Einrichtung:** Registrierung, Initialisierung und Zugriffsangebote weisen Unzulässiges ab; S-8 bis S-12 sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt den Schutz eines Typs, die Pflichten von Wächter und Teilnehmer
      und die Grenzen: keine berechneten oder pseudonymisierten Attribute, Zugriffsangebote nicht möglich.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle zu `identity` und den verwalteten Typen des Frameworks bleiben grün. Der Fall, der
      `@ParticipantRequired` an einem Typ der Anwendung abweist, entfällt; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert die Initialisierung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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

Vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Mutation.kt` | update | `MutationGuard.guardedTypes`, Kennzeichen „geprüft“ in `MutationChange` (`SPEC-341` Nr. 1 c)) |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/types/TypeRules.kt`, `TypeMarkings.kt` | update | `@ParticipantRequired` außerhalb des Frameworks zulassen; `@Calculated` und `@Pseudonymized` dort abweisen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` (`ObjectComponent.kt`, `ObjectMutationHooks.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`), Initialisierung | update | Wächter auf jedem Schreibweg, Prüfung von `guardedTypes` und Teilnehmer beim Start |
| Zugriffsangebote (`SPEC-423` Nr. 1), zuerst `iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessOfferContract.kt` | update | Relation eines geschützten Typs abweisen; die produktive Stelle nennt §3 vor `next/` |
| `blf/core/blf-catalog/src/test/`, `blf/core/blf-engine/src/test/` | update | Unit-Fälle |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/GeschuetzterTypTest.kt` <!-- d-check:ignore (geplante Datei) --> mit Test-Typmodul, Wächter und eigenen Datensätzen | neu | `E2E-065` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/` | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | neuer Fall in `make e2e-embedded` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger E ist `make e2e-embedded`, U ein Unit-Test in `make test`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| S-1 Ohne passende Genehmigung | E, `E2E-065` (a) | Ohne und mit abweichender Genehmigung, je über Objektport, Relationsport, Prozessbefehl und Regelpaket: `MANAGED_TYPE_WRITE_REJECTED` mit Audit, nichts geändert | je Schreibweg: Wächter läuft nicht |
| S-2 Passende Genehmigung | E, `E2E-065` (a) | Je Schreibweg gelingt die Änderung, die Genehmigung ist im selben Commit verbraucht | Genehmigung bleibt offen |
| S-3 Zwei parallele Anlagen | E, `E2E-065` (b) | Dieselbe Genehmigung: genau eine gelingt | `applied` verbraucht ohne Vergleich des Zustands |
| S-4 Widerruf dazwischen | E, `E2E-065` (c) | Widerrufen, nachdem der Wächter gelesen hat und bevor `applied` läuft: Objekt unverändert, kein Bedarf, Genehmigung widerrufen | wie S-3 |
| S-5 Wiederholung | E, `E2E-065` (d) | Abbruch und Wiederholung mit gleicher `commandId`: eine Wirkung | Wiederholung verlangt eine neue Genehmigung |
| S-6 Nach einem Restore | E, `E2E-065` (r) | Verbrauchte Genehmigung, Restore auf den Stand davor: abgewiesen | Wächter vergleicht den festgehaltenen Restore nicht |
| S-7 Nicht geprüfte Änderung | U, Zusatz nach `SPEC-341` Nr. 1 c) und `SPEC-253` Nr. 12 e) | Beim Anwenden des Löschprotokolls läuft der Wächter nicht, `MutationChange` nennt die Änderung nicht geprüft, und `applied` läuft ohne Genehmigung | Kennzeichen fehlt; Wächter läuft auch dort |
| S-8 Wächter und Teilnehmer | E und U, `E2E-065` (t) | Wächter fehlt, doppelt, ohne Teilnehmer, je eigener Lauf: `PORT_NOT_CONFIGURED` | Installation ohne Wächter startet; je Lage: angenommen |
| S-9 Unbekannter Typ | E und U, `E2E-065` (u) | `guardedTypes` nennt einen nicht registrierten bzw. nicht geschützten Typ: `TYPE_REGISTRATION_INVALID` | Unbekannter Typ übergangen |
| S-10 Unzulässiges Attribut | E und U, `E2E-065` (u) am Typ | `@Calculated` bzw. `@Pseudonymized`: `TYPE_REGISTRATION_INVALID` mit Feldpfad, kein Snapshot | Registrierung nimmt ein pseudonymisiertes Attribut an; sie nimmt ein berechnetes an |
| S-11 Zugriffsangebot | E, `E2E-065` (v) | Relation eines geschützten Typs, je als `relationTypeId` und als `responsibleRelationTypeId`: `ACCESS_OFFER_INVALID` | Angebot prüft allein `relationTypeId` |
| S-12 Übrige Kennzeichnungen | U, `SPEC-253` Nr. 12 d) | `@Managed` und die drei Angaben an Relationen bleiben außerhalb des Frameworks abgewiesen | Freigabe gilt für jede Kennzeichnung |
| S-13 Rückrufe des Teilnehmers | U, Zusatz nach `SPEC-341` Nr. 1 c) | `removing` und `replayDeletion` liefern außerhalb der Löschung eine leere Wirkung; `rejected` erfasst kein Ereignis | Wirkung außerhalb der Löschung; zusätzliches Ereignis bei der Abweisung |
| S-14 Löschen eines geschützten Objekts | E, Zusatz nach `SPEC-253` Nr. 12 e) | Mit dem Objekt entfallen seine offenen Genehmigungen und eigenen Datensätze im selben Commit | Genehmigung bzw. Datensatz bleibt stehen |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Genehmigung | keine · abweichend · passend · widerrufen · verbraucht · aus der Zeit vor einem Restore |
| Schreibweg | Objektport · Relationsport · Prozessbefehl · Regelpaket · Löschprotokoll |
| Änderung | Anlage · Änderung · Löschung · Relation |
| Wächter | einer · keiner · zwei; mit · ohne Teilnehmer; Typ bekannt · unbekannt · nicht geschützt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat S-1 bis S-14 gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md)
(Genehmigungen in
eigenen Datensätzen) und [slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) (Bibliothek am
Quellsatz `durchstich`) liegen in `done/`. Kein Slice in `in-progress/` ändert `TypeRules.kt`, `TypeMarkings.kt` oder
die Object-Komponente, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-672](slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md) und
[slice-662](slice-662-eigene-typen-fuer-erweiterungen-freigeben.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Wächter verlangt einen Umbau der
  Schreibwege in `blf-engine`; dann trägt ihn ein eigener Slice davor.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) baut dieselbe Typregistratur um. Wer zweiter
  ist, liest seine Tabelle in §3 vor `next/` neu. — **Ausgang:** bei der Closure.
- Schützt eine Fachdomäne einen Typ nachträglich, können Zugriffsangebote auf seine Relationen bestehen. Die ADR nennt
  das als Trigger für eine neue Prüfung. — **Ausgang:** bei der Closure.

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
