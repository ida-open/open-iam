# Slice slice-518: Security-Negativtests mit Runner, Fixtures und Bericht bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[SPEC-050](../../../../spec/specification.md#spec-050--security-negativtests) ·
[SPEC-051](../../../../spec/specification.md#spec-051--gemeinsamer-security-fixture-vertrag) ·
[SPEC-052](../../../../spec/specification.md#spec-052--security-test-harness-und-orakel) ·
[SPEC-053](../../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen) ·
[SPEC-055](../../../../spec/specification.md#spec-055--security-report-und-provenienz) ·
[SPEC-057](../../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) ·
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md) ·
[ADR-0015](../../adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** — (gelesen, nicht geändert; eine Änderung ist ein eigener Schritt des Architects).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Target für Security-Negativtests, das dieser Slice anlegt, führt den Katalog `SEC-*` aus `SPEC-057` in den
Läufen seiner Spalte „Lauf“ aus: Fixtures nach dem versionierten Schema unter `tests/security/fixtures/`, ein Runner mit
isolierter Ausgangslage, Test-PKI und Orakel über Zustand, Audit, Outbox und Snapshot, ein Bericht je Test nach
`tests/security/report.schema.json` und ein Report-Checker, der Vollständigkeit und Abdeckung der Kompositionen prüft.

**Herkunft:**
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht je Position der
Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau der Fachpfade, die ein `SEC-*` angreift — sie tragen die Fachslices, und die Fälle entstehen dort; hier
  laufen sie gesammelt mit Bericht; ein Fall gegen einen ungebauten Pfad meldet `BLOCKED`, nicht `PASS`.
- Keine weitere Komposition — sie baut slice-512; der Lauf `distributed` setzt sie voraus.
- Keine Release-Gates (Gate des Threat Models, Release-Nachweis) — sie trägt slice-513.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Das Target der Security-Negativtests steht in `make help` und mit Zeile in `harness/README.md` §Sensors;
      Fixtures werden vor dem Lauf gegen das versionierte Schema validiert, ein unbekanntes Feld und ein `null` an
      Stelle eines Nachweises werden abgelehnt (`SPEC-051`).
- [ ] Der Runner erzeugt je Test eine isolierte Ausgangslage mit Test-PKI und prüft alle Zustandsdeltas; ein
      Fehlercode allein besteht nicht, ein nicht erreichbarer Aufbau ist `ERROR` (`SPEC-052`). Bericht und
      Report-Checker folgen `SPEC-055`, die Läufe der Matrix `SPEC-053` und `SPEC-057`.
- [ ] Jede Position aus **Bezug** hat mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis)
      führt keine von ihnen mehr unter „Ohne Nachweis“. Gemeint sind die Stellen, die dieser Slice nach der Zuordnung
      in slice-491 trägt; die Anforderungen in **Bezug** nennen den Rahmen, ihre Positionen tragen nach slice-490
      andere Slices.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tests/security/` (Fixtures, Schemas, Runner) | neu | Fixture-Vertrag, Runner, Bericht und Report-Checker |
| `repo.mk` | update | Target der Security-Negativtests |
| `harness/README.md` §Sensors und `harness/sensors/` | update | Zeile und Sensor-Beschreibung des neuen Targets |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` aus dem geprüften Stand neu erzeugt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-512 liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Runner und Katalog passen nicht in einen Slice; der Planner
  teilt dann in Runner mit Fixture-Vertrag und Katalog je Gruppe von `SEC-*`.
- `in-progress` → `open` (blockiert — Carveout?): Ein Orakel aus `SPEC-057` lässt sich an keiner öffentlichen Grenze
  beobachten; §6 nennt es, und der Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt keine Position aus **Bezug** unter „Ohne Nachweis“, die DoD ist bestätigt, und
die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Teil der `SEC-*` greift Pfade an, die bei Start noch nicht gebaut sind, und der Lauf meldet sie als `BLOCKED`.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice legt Testwerkzeug und ein
Target an.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17, ohne Treffer für Security-Tests.

Alle berührten Sub-Areas GF.
