# Slice slice-661: Eigene Datensätze externer Module über den Arbeitsbereich

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ·
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md), teils abgelöst durch
[ADR-0215](../../adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-446` Nr. 1, Nr. 2, Nr. 5 und Nr. 7 · `SPEC-256` Nr. 1, Nr. 5 und Nr. 11 · `SPEC-386`
Nr. 6 · `SPEC-222` Nr. 5 (a), (c) und (g) · `SPEC-428` Nr. 2 und Nr. 8 b) · `SPEC-441` Nr. 9 · `SPEC-061`, `SPEC-085`,
`SPEC-123` · `SPEC-682` (`PRV-CT-104`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein Modul außerhalb des Frameworks führt eigene Datensätze je Mandant, schreibt sie mit eigenem Audit in einer
Transaktion und erkennt nach einem Restore, dass eine früher erteilte Genehmigung nicht mehr gilt.

**Herkunft:** [ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md), vom Operator am 2026-12-23 angenommen.
Der Vertrag braucht die Provisionierungsbibliothek nicht; deshalb liegt er vor
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) statt darin.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Datensatz und Bedarf in einer Transaktion und der Bezug zur Freigabe im `OrderStore` (`PRV-CT-103`) —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und für den Bezug zur
  Freigabe [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md); beides braucht
  `DesiredStateRecorder` und `OrderStore`.
- Lesen und Schreiben eigener Datensätze in der Transaktion der Rückrufe der Bibliothek (`SPEC-446` Nr. 7 b) und d))
  — `OrderStore` in slice-541 und slice-673, `RestoreHold` in
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md), `DriftHandler` in
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) nach
  [ADR-0220](../../adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md). Hier nimmt der Arbeitsbereich die
  Transaktion eines Vertrags an (W-12); der Vertrag ist dafür nicht auf `MutationGuard` und `MutationParticipant`
  beschränkt.
- Schreiben während des Anwendens der Ablage (`SPEC-428` Nr. 3 f), Teil von `E2E-067` (b)) —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), der
  `applyRestrictionLog` baut. Bis dahin weist `execute` während der ganzen Initialisierung ab.
- Zeitsteuerung des Löschlaufs —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md). Hier ruft der Test das Entfernen
  des Mandanten.
- Eigene Typen erweitern — [slice-662](slice-662-eigene-typen-fuer-erweiterungen-freigeben.md), ein anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Arbeitsbereich:** `ModuleWorkspace` in `blf-api` und `blf-engine`, Schemaressource unter `ext_<kürzel>_`, Audit
      mit `DOMAIN_RECORD_CHANGE`; die Zellen W-1 bis W-12 sind grün, ihre Mutationen rot.
- [ ] **Stand nach einem Restore:** `blf_restore` in der Transaktion des Ereignisses `AUDIT_RESTORE` und
      `lastRestoreId`; die Zellen W-13 bis W-19 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Eine Fachdomäne kann Schemaressource, Arbeitsbereich, Audit und den Verbrauch einer
      Genehmigung nach der Anwenderdokumentation umsetzen; der Betreiber findet dort, dass jeder Restore eine neue
      `restoreId` braucht.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: Die Vertragsfälle von `RecordStore` und `LifecycleParticipant` und `AustrittUeberAlleModuleTest` bleiben
      unverändert grün.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert Start und Initialisierung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ModuleWorkspace.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `ModuleWorkspace`, `ModuleAuditEvent` (`SPEC-446` Nr. 7); `PrincipalRef` liegt seit [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) in `blf-api` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/` | update / neu | Umsetzung mit Zustand des Frameworks und des Mandanten, Sperrreihenfolge, Wiederholung, Audit als letztem Schritt; `blf_restore` mit `position` in der Transaktion des Ereignisses `AUDIT_RESTORE` |
| `blf/core/blf-engine/src/main/resources/META-INF/open-iam/schema/` | update | `blf_restore` (`SPEC-256`) |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresSchema.kt`, neutrales Schema und DDL der Integration | update | Präfix, Kürzel und Mandant einer Ressource beim Binden prüfen (`SPEC-446` Nr. 2) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/RecordStoreContract.kt` | update | `PERS-CT-36` |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/RecordDeclarations.kt` | update | dieselben Regeln im Double |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ModulArbeitsbereichTest.kt` <!-- d-check:ignore (geplante Datei) --> mit Testmodul | neu | `E2E-067`, `PRV-CT-104` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | update | je Modul eine Instanz an dessen Ressource binden |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/komposition.md`, `docs/user/betrieb-restore.md` | update | Arbeitsbereich, Verbrauch einer Genehmigung, neue `restoreId` je Restore |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | neue Fälle in `make e2e-embedded` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Bau-Zellen** (E = `make e2e-embedded`, C = Vertragslauf in `make test` gegen das Double und in
`make integration-test-blf-persistence-postgresql`):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| W-1 Eigene Tabelle | C, `PERS-CT-36` | Eigene Tabelle bedient, Mandanten getrennt | Mandant nicht im Filter |
| W-2 Form der Ressource | C, `PERS-CT-36` | Falscher Präfix, zwei Kürzel in einer Ressource, gleiches Kürzel zweier Module, Tabelle ohne Mandant: je Ausnahme beim Binden | je Regel: Prüfung fehlt |
| W-3 Allein eigene Tabellen | E, `E2E-067` (a) | Fremde, `blf_`- und `iam_`-Tabellen und `eraseTenant` abgewiesen, ohne Zugriff | `records` reicht jede Tabelle durch |
| W-4 Zustand des Mandanten | E, `E2E-067` (b) | Mandant gesperrt: `TENANT_SUSPENDED`, `work` läuft nicht | Zustand nicht geprüft |
| W-5 Zustand des Frameworks | E, `E2E-067` (b) | Vor `initialize`, während Schritt d) mit `RestoreNotice` und nach `shutdown`: `NOT_INITIALIZED`, `work` läuft nicht | Zustand nicht geprüft |
| W-6 Konflikt | E, `E2E-067` (b) | `work` läuft erneut, ein Ergebnis und ein Audit-Ereignis | Ereignisse des ersten Laufs bleiben gesammelt |
| W-7 Verschachtelt | E, `E2E-067` (b) | Ausnahme ohne Fehlercode | Zweites `execute` öffnet eine eigene Transaktion |
| W-8 Audit und Datensatz | E, `E2E-067` (b) | Ausnahme in `work` nach `audit`: weder Datensatz noch Audit; Anhängen scheitert: kein Datensatz; Commit scheitert: kein Audit | `audit` schreibt in eigener Transaktion |
| W-9 Form des Ereignisses | E, `E2E-067` (b) | Freitext in `code`: Ausnahme | Form nicht geprüft |
| W-10 Löschen eines Mandanten | E, `E2E-067` (c) | Alle Zeilen des Mandanten entfernt, keine eines anderen | Entfernen übergeht `ext_`-Tabellen |
| W-11 Austragen | E, `E2E-067` (d) | Erst `IN_USE`, nach dem Leeren `DEREGISTERED` | Belegung liest `ext_`-Tabellen nicht |
| W-12 Transaktion eines Vertrags | C, Zusatz nach `SPEC-446` Nr. 7 b) | `records` und `lastRestoreId` nehmen die Transaktion aus `MutationGuard` und `MutationParticipant`; `audit` außerhalb von `execute` ist eine Ausnahme | Fremde Transaktion abgewiesen; `audit` dort angenommen |
| W-13 Genehmigung nach Restore | E, `PRV-CT-104` | Nicht verwendbar, nach erneuter Erteilung verwendbar | `lastRestoreId` liefert nie einen Wert |
| W-14 Zweiter Restore | E, `PRV-CT-104` | Sicherung enthält den ersten, `restoredAt` früher: wieder nicht verwendbar | Auswahl nach `restoredAt` statt `position` |
| W-15 Gesperrter Mandant | E, `PRV-CT-104` | Beim Restore gesperrt, danach aufgehoben: nicht verwendbar | Zeile allein für `ACTIVE` geschrieben |
| W-16 Eine Transaktion | E, `PRV-CT-104` | Abbruch nach dem Schreiben der Zeile, vor dem Commit des Ereignisses `AUDIT_RESTORE`: weder Zeile noch Ereignis; die Wiederholung ergibt je genau eines | Zeile entsteht in eigener Transaktion |
| W-17 Signaturausfall beim Restore | E, `PRV-CT-104` | Verbrauch vor dem Nachholen des Prüfpunkts: Die Genehmigung gilt nicht; das Nachholen ergibt keine zweite Zeile, `lastRestoreId` bleibt gleich | Zeile entsteht erst mit dem Prüfpunkt; Nachholen legt eine zweite an |
| W-18 Zweiter Restore bei ausstehendem Prüfpunkt | E, `PRV-CT-104` | Zweiter Restore mit früherem `restoredAt`, Prüfpunkt des ersten steht aus: `lastRestoreId` nennt den zweiten | Auswahl nach `restoredAt` oder nach der Nummer des Prüfpunkts |
| W-19 Mandant in `DELETED` | Unit, Zusatz nach `SPEC-446` Nr. 5 | Restore mit einem Mandanten in `DELETED`: keine Zeile, auch bei bestehender Kette | Zeile für jeden Mandanten |

**Fitness Function von** [ADR-0215](../../adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md),
alle Zeilen in `make e2e-embedded`:

| Mutation | Zelle |
|---|---|
| Zeile entsteht erst mit dem Prüfpunkt | W-17 |
| Nachholen legt eine zweite Zeile an | W-17 |
| `lastRestoreId` wählt nach `restoredAt` oder nach der Nummer des Prüfpunkts | W-14, W-18 |
| Zeile entsteht in eigener Transaktion | W-16 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Framework | nicht initialisiert · Initialisierung mit · ohne Restore-Angabe · `READY` · beendet |
| Mandant | `ACTIVE` · `SUSPENDED` · `DELETION_PENDING` · `DELETED` · unbekannt |
| Tabelle | eigene · eines anderen Moduls · `blf_` · `iam_` |
| Transaktion | gelingt · Konflikt und Wiederholung · Ausnahme in `work` · Audit scheitert · Commit scheitert |
| Restore seit der Erteilung | keiner · einer · zwei · ohne Angabe (nicht erkennbar); Prüfpunkt entstanden · steht aus |

Paar mit Rangfolge: Framework × Mandant (`NOT_INITIALIZED` vor dem Code des Mandanten).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-004-kern](../wave-004-kern.md) und
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe)
liegen in `done/`,
kein Slice in `in-progress/` nennt in §3 `PostgresSchema.kt` oder die Initialisierung in `blf-engine`, und der
Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Erfassung des Restores braucht für `blf_restore` einen
  Umbau der Initialisierung; dann geht der zweite Liefer-Punkt in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Restore ohne `RestoreNotice` ist nicht erkennbar; eine Genehmigung gilt dann weiter. Das ist die Grenze aus
  [ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md); die Betriebsdokumentation nennt sie. —
  **Ausgang:** bei der Closure.
- Der Teil von `E2E-067` (b) zum Anwenden der Ablage bleibt nach diesem Slice ohne Beleg, bis slice-534 geschlossen ist.
  — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). `BEO-ALL/schluessel-ohne-dimension-des-datenmodells` gilt hier für den
Mandanten in jeder `ext_`-Tabelle.

Alle berührten Sub-Areas GF.
