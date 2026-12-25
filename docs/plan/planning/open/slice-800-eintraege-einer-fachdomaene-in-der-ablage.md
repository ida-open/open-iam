# Slice slice-800: Einträge einer Fachdomäne in der Ablage

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0231](../../adr/0231-einschraenkungen-externer-fachdomaenen.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-1013` Nr. 1, Nr. 7 und Nr. 8 · `SPEC-411` Nr. 4 bis Nr. 7 und Nr. 9 · `SPEC-299` Nr. 6
· `SPEC-304` Nr. 1 · `SPEC-500` (`DRA-CT-01` bis `DRA-CT-03`) · `SPEC-085` (`E2E-026`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ablage außerhalb der Datenhaltung nimmt Einträge einer externen Fachdomäne auf und gibt sie je Mandant und
Fachdomäne wieder. Fehlt beim Start eine Tabelle der Ablage oder ist sie nicht lesbar, nennt der Fehler sie.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht `ModuleWorkspace.restrictions`, Übertragung, Rückstand und Löschlauf —
  [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md).
- Nicht die Prüfung der neuen Tabelle beim Start: Sie hängt an einem Modul mit `restrictions` —
  [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md), B-1 und B-2.
- Nicht `blf_archive_restriction` und ihr Port —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md); er nennt seine
  Tabelle dann ebenso im Fehler.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Port und Ablage:** `DomainRestrictionArchive` mit Adapter und Tabelle; `DRA-CT-01` bis `DRA-CT-03` und die
      Isolationsfälle laufen in Double und PostgreSQL (P1 bis P9).
- [ ] **Fehler je Tabelle:** Die Initialisierung nennt die fehlende oder nicht lesbare Tabelle (B-3).
- [ ] **Anleitung:** Umstellung einer bestehenden Ablage und Lesen des Fehlers in der Betreiberanleitung.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf
      dem
      Stand für `main`; §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Archives.kt`, `tools/repo/ports/signaturstand.txt` | update | `DomainRestrictionArchive`, `DomainRestrictionEntry` |
| `blf/adapters/driven/blf-archive-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/archive/postgresql/`: `PostgresArchive.kt`, `JdbcArchiveWrites.kt`, `ArchiveSession.kt`, `ArchiveCursors.kt` | update | Umsetzung des Ports |
| ebenda, `ArchiveConnection.kt` | update | `parameter` je Tabelle in Reihenfolge nach `SPEC-411` Nr. 4 |
| `blf/adapters/driven/blf-archive-postgresql/src/main/resources/META-INF/open-iam/archive/open-iam-archive.yaml`, DDL der Integration | update | Tabelle `blf_archive_domain_restriction` mit Index und Rechten |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ArchiveContracts.kt`, `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryArchives.kt` | update | Vertragsfälle, Kennung `domain-restriction-archive`, Double |
| `blf/adapters/driven/blf-archive-postgresql/src/integration/`, `referenzanwendung/src/durchstich/` | update | Lauf gegen PostgreSQL; B-3 in `make e2e-embedded` |
| `docs/user/betrieb-restore.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Umstellung, Fehler, neuer Port für eigene Adapter |
| `harness/README.md` §Sensors, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa zwölf Kotlin-Dateien (Schätzung), 10 Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `DRA-CT-01`: derselbe Eintrag zweimal, das zweite Mal mit anderen `codes` | einmal gespeichert; der zuerst geschriebene bleibt | Unit, Integration | der zweite überschreibt den ersten; der zweite scheitert |
| P2 | `DRA-CT-01`: zwei Fachdomänen und zwei Mandanten mit gleicher `entryId` | `list` nennt je Fachdomäne und Mandant genau den eigenen | Unit, Integration | `list` ohne Bindung an die Fachdomäne; ohne Bindung an den Mandanten |
| P3 | `DRA-CT-01`: mehrere Seiten, mit und ohne `since`, Einträge mit gleichem `occurredAt` am Seitenübergang | geordnet nach `(occurredAt, entryId)`, jeder genau einmal, ab `since` einschließlich | Unit, Integration | Eintrag am Übergang fehlt; `since` ausschließlich |
| P4 | alle Felder des Eintrags, je mit und ohne `installationId` | unverändert gelesen; `codes` als kanonisches JSON gespeichert | Unit, Integration | `installationId` geht verloren |
| P5 | `DRA-CT-02`: `purge` zweimal, zwei Fachdomänen, zwei Mandanten | die Einträge des Mandanten fehlen in jeder Fachdomäne, die des anderen bleiben | Unit, Integration | `purge` lässt eine Fachdomäne aus; entfernt den anderen Mandanten |
| P6 | `DRA-CT-03`: Fehler beim Schreiben | Ausnahme, kein Eintrag | Unit, Integration | `append` meldet Erfolg vor dem Commit |
| P7 | `DRA-CT-03`: Ablage nicht lesbar, auch erst ab der zweiten Seite | Ausnahme | Unit, Integration | verkürzte Liste |
| P8 | Rechte der beiden Rollen an der neuen Tabelle | schreibende Rolle allein `SELECT` und `INSERT`, löschende allein `SELECT` und `DELETE`; kein `UPDATE` | Integration | `purge` mit der schreibenden Rolle |
| P9 | Isolationsfälle nach `SPEC-304` Nr. 1 am neuen Port | wie an den übrigen Ports der Ablage | Unit, Integration | Anweisung ohne `tenant_id` |
| B-3 | `E2E-026`: je Tabelle der Ablage, die die Initialisierung verlangt, ein Lauf ohne die Tabelle, einer ohne Leserecht, einer mit fehlender Spalte; ein Lauf mit zwei fehlenden | `ARCHIVE_CONFIGURATION_INVALID`; `parameter` nennt `<Tabelle>:MISSING`, `<Tabelle>:NOT_READABLE`, `<Tabelle>:NOT_READABLE`; bei zweien die erste nach `SPEC-411` Nr. 4 | E2E | beide Gründe vertauscht; `parameter` leer; die letzte statt der ersten genannt |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-1013` Nr. 1: Port und Typen; `append` erst mit dem Commit erfolgreich | P1 bis P7; P6 |
| Nr. 1: Pflicht des Ports | Ausnahme: [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md), A-1 |
| Nr. 7: Tabelle, Schlüssel, Index; Idempotenz, Rechte, Ordnung, Mandant | P4; P1, P8, P3, P2 |
| Nr. 7: Prüfung der Tabelle beim Start | Ausnahme: [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md), B-1 und B-2 |
| Nr. 8: `purge` | P5; Löschlauf: Ausnahme, [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md), D-1 bis D-3 |
| Nr. 9; `SPEC-299` Nr. 6; `SPEC-304` Nr. 1 | P1 bis P7, P9 |
| `SPEC-411` Nr. 7: `parameter` je Tabelle, Reihenfolge | B-3 |
| `SPEC-411` Nr. 4 a): Umstellung | dritter Liefer-Punkt; B-3 |
| [ADR-0231](../../adr/0231-einschraenkungen-externer-fachdomaenen.md), Fitness Function: `purge` lässt Einträge stehen; `list` ohne Bindung an die Fachdomäne (`make contract-test`) | P5; P2 |
| [ADR-0231](../../adr/0231-einschraenkungen-externer-fachdomaenen.md): `parameter` nennt die Tabelle nicht oder vertauscht (`make e2e-embedded`) | B-3 zu `E2E-026`; zu `E2E-069` (d): [slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md), B-1 |
| DoD Port und Ablage / Fehler je Tabelle / Anleitung | P1 bis P9 / B-3 / Review der Anleitung gegen `SPEC-411` Nr. 4 a) und Nr. 7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-004-kern](../wave-004-kern.md) ist geschlossen. Kein Zweig eines Slice in
`in-progress/` ändert gegenüber `main` `Archives.kt` oder `blf-archive-postgresql` (`git diff --name-only
main...<zweig>`), und kein Plan dort nennt sie in §3. Der Nutzer hat den Bau noch nicht freigegeben.

**Berührung:** [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md)
(Einschränkungsprotokoll) und [slice-719](slice-719-ablage-mit-dem-gemeinsamen-tls-profil.md) (TLS der Ablage) ändern
denselben Adapter; keiner läuft daneben. Wer von diesem Slice und
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) später schließt,
führt B-3 auch für `blf_archive_restriction`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): B-3 geht als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Fehlende Tabelle und fehlendes Recht lassen sich an PostgreSQL ohne Rechte am Schema nicht sicher unterscheiden (B-3)
  — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`,
`blf-archive-postgresql`, `blf-testing` und die Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/schluessel-ohne-dimension-des-datenmodells`,
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
