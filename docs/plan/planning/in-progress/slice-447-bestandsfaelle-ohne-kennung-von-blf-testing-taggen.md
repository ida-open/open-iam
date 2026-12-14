# Slice slice-447: Bestandsfälle ohne Kennung von blf-testing taggen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1 und Nr. 5) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts.

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Zweig `slice-447`).

**Autor:** Claude (Planner, Closure von
[slice-420](../done/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jeder Bestandsfall von `blf-testing`, den ein Satz der Spezifikation trägt und der nach slice-420 keinen Tag
trägt, steht in der Tag-Form nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, mit der Nummer, die der
Wortlaut der Festlegung trägt; ein Fall, den kein Satz trägt, steht mit Grund in §7. Der Bestand nach slice-420: 71 von
262 Fällen ohne Tag (Messung am Start gegen die Quellen: 262 Fälle nach dem Fallmuster von
`tools/repo/umzugsbilanz.sh`, darunter ein Fall in `AuditDrivingViolationTest` mit voll qualifizierter Annotation, den
die 261 des Vorgängers nicht zählten; der Lauf misst beim Start neu). Davon gehören nicht in diesen Slice: vier Fälle,
die ein Ist ohne Festlegung festschreiben (Träger
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md):
„ein Altbestand mit Objekt-Subject …“, „unbekannte Quellprofile …“ und die zwei Fälle der Zahl der Lesungen in
`TenantAllowlistCatalogTest`); es bleiben 67: 48 in zwölf Dateien, deren Kommentar der Basis von slice-420 keine
Kennung nannte, und 19 in Dateien mit Kennung. Das Verbraucher-Projekt unter `blf/testing/blf-testing/verbraucher`
(1 Fall) bleibt außen: Die Herkunft der Verbraucher-Projekte entscheidet
[slice-442](../open/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md).

Kandidaten, nach Dateiname und Fallname gelesen (Stand slice-420), **nicht** gegen die Rümpfe; der Lauf liest jeden
Rumpf, bevor er den Tag setzt, und sucht die Stelle nach Stichwort, Fehlercode und Operation:

- `ManualContractClockTest` (5): Uhr der Fälle und Abwesenheitsbeweis ohne Wandzeit (`SPEC-087`, `SPEC-299` Nr. 2 d)).
- `EngineContractsTest` (8), `ObjectPortKernelContractTest` (1), `TypedOnlyStoreContractTest` (1): Vertragsfälle der
  Engine-Ports und der Fixture-Kennungen (`SPEC-299` Nr. 2 und die Festlegung des jeweiligen Ports).
- `MemoryDoublesTest` (5): mandantengebundene Doubles (`SPEC-300` Nr. 3, `SPEC-301` Nr. 6, `SPEC-441` Nr. 2).
- `ObjectPortMutationBoundaryTest` (16), `ObjectCommandBoundaryTest` (2), `LocalRelationSchedulingTest` (1),
  `RelationPathRecalculationTest` (2), `NumericRecalculationTest` (3): Objektpfade (`SPEC-440` Nr. 5, `SPEC-441` Nr. 4
  und Nr. 6, `SPEC-386`, `SPEC-388`).
- `AuditDrivingViolationTest` (3), `ModuleScopeViolationTest` (1): Selbstprüfung der Verletzungstests (`SPEC-299`
  Nr. 2).
- Die 19 Fälle in Dateien mit Kennung: 13 Selbstprüfungen der Verletzungstests („jede eingespielte Verletzung ist in
  einem Port verbaut“, „der Port einer Verletzung folgt dem Präfix“), drei in `ContractGateTest` (Portkataloge,
  doppelte Modulvertragskennung, Adapter mit Prüfung des Geltungsraums), je einer in `ObjectPortDeletionReplayTest`
  (Rollback der Löschung, `SPEC-440` Nr. 5), `BrokerMessageIntakeTest` (gleichzeitige Brokerprüfungen, `SPEC-402`
  Nr. 3) und `KennungOrderTest` (Kontrollfall zur Ordnung, `SPEC-441` Nr. 4 e)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5); Lücken zeigt die Matrix.
- Kein Tag für einen Fall, dessen Rumpf eine Festlegung nicht prüft, und keiner für einen Fall, der das Ist
  festschreibt, wo die Spezifikation schweigt — der Fall bleibt ohne Tag und steht mit Grund in §7; die Entscheidung
  darüber trägt der Architect (slice-446 für die vier Fälle oben).
- Keine neuen Sätze in der Spezifikation — eine Lücke der Spezifikation ist Sache des Architects; der Slice nennt sie
  in §7 mit Träger.
- Kein Tag für die Selbstprüfungen der Verletzungstests („jede eingespielte Verletzung ist verbaut“), wo `SPEC-299`
  Nr. 2 sie nicht nennt — sie prüfen das Gerüst der Probe, nicht eine Festlegung; steht der Satz doch dort, trägt der
  Fall den Tag.
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung folgt der Closure des letzten
  Nachtag-Slice.
- Kein Umbenennen von Fällen — ein umbenannter Fall wäre für `make umzugsbilanz` ein Wegfall.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zuordnen: Jeder Fall der Gegenstandsliste in §3 (67 Fälle) trägt einen `@spec`-Tag mit der Nummer, die der
      Wortlaut der Festlegung trägt, oder steht in §7 mit Grund (kein Satz trägt ihn · der Rumpf prüft ihn nicht); die
      Liste der Kandidaten aus §1 ist abgearbeitet.
- [ ] Matrix: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün; die Stempel der berührten Einheiten sind committet (`AGENTS.md` §3.8) und `make
      stempel-check` nennt keine Einheit ohne gültigen Stempel; `make umzugsbilanz` meldet keinen Wegfall.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen hier: Der Slice schreibt keinen Fall, er formt
Kommentare um; das Review hält die Zuordnung Tag → Festlegung gegen den Wortlaut.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/test/` (die 12 Dateien ohne Kennung und die 19 Fälle in Dateien mit Kennung, siehe §1) | update | 67 Bestandsfälle: KDoc mit `@spec`, soweit ein Satz sie trägt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

- Vorgehen nach Nr. 5 der ADR, je Datei, ohne neue Fälle. Vor dem ersten Tag misst der Lauf Dateien, Fälle und Fälle
  ohne Tag aus `build/spec-abdeckung/faelle.tsv` gegen die Quellen und trägt je Datei die Zeile „Datei, Fälle ohne Tag,
  erwartete Festlegungen“ in diese Liste nach.
- Messung am Start (Quellen, `@Test`/`@TestFactory`; Festlegungen = die Kennungen, die der Lauf setzt; in Klammern die
  Fälle, die nach Lesen von Rumpf und Satz ohne Tag bleiben):
  - `ManualContractClockTest` 5 Fälle ohne Tag: `SPEC-087`.
  - `EngineContractsTest` 8: `SPEC-299`, `SPEC-454`, `SPEC-429`, `SPEC-455` (1: Fadenhygiene).
  - `ObjectPortKernelContractTest` 1: `SPEC-299`. `TypedOnlyStoreContractTest` 1: `SPEC-441`.
  - `MemoryDoublesTest` 5: `SPEC-441`, `SPEC-446`.
  - `ObjectPortMutationBoundaryTest` 16: `SPEC-440`, `SPEC-441`, `SPEC-386`, `SPEC-388`, `SPEC-125`, `SPEC-443`
    (2 ohne Tag: Tresor bei historischer Tokenreferenz, Modulteilnehmer-Folge).
  - `ObjectCommandBoundaryTest` 2: `SPEC-460`, `SPEC-254`, `SPEC-443`, `SPEC-440`.
  - `LocalRelationSchedulingTest` 1: die Verfeinerung `.a` von
    [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
  - `NumericRecalculationTest` 3: `SPEC-460`, `SPEC-004`.
  - `RelationPathRecalculationTest` 2: `SPEC-460` (1: Neulesen der Eingaben).
  - `AuditDrivingViolationTest` 3: `SPEC-299` (1: Katalog-Selbstprüfung). `ModuleScopeViolationTest` 1: `SPEC-299`,
    `SPEC-304`.
  - In Dateien mit Kennung 19: `ObjectPortDeletionReplayTest` 1 (`SPEC-441`, `SPEC-443`), `ContractGateTest` 2 von 3
    (`SPEC-299`); ohne Tag 16: 13 Selbstprüfungen der Verletzungstests, die doppelte Modulvertragskennung in
    `ContractGateTest`, `BrokerMessageIntakeTest` (gleichzeitige Prüfung) und `KennungOrderTest` (Kontrollfall).
  - Stand nach Review und Verifikation (Messbefehl aus `build/spec-abdeckung/faelle.tsv`, Fälle mit Tag): 237 im
    Bestand, davon 46 in diesem Slice neu; ohne Tag 21 aus diesem Umfang und 4 für slice-446.
- Das Review liest jeden neuen Tag gegen den Wortlaut der Festlegung und den Rumpf (`AGENTS.md` §3.7, letzter Absatz).
- Kosten der Läufe: Ein Kommentar in `src/test` ändert den Hash der Einheit des Moduls und jeder Einheit, die das
  Projekt im Klassenpfad nennt (`docs/developer/bauen-und-testen.md` §Stempel der Test-Tasks); `make gates` schreibt
  die Stempel, `make stempel-check` nennt eine Integrationseinheit ohne gültigen Stempel.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-420](../done/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md) liegt in `done/` und ist
auf `main` gemergt (Tags und KDocs der Dateien stehen dort), und kein Slice in `in-progress/` ändert Testdateien von
`blf-testing` in großem Umfang (Ort: die Pläne in `in-progress/`, insbesondere
[slice-407](../open/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md),
[slice-415](../open/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) und
[slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehr als die Hälfte der Fälle verlangt ein Urteil, das der Wortlaut nicht trägt;
  dann geht jede Stelle mit Nummer an den Architect (Ort: §7).
- `in-progress` → `open` (blockiert): Einer der Slices slice-407, slice-415 oder slice-446 ändert Testdateien aus §3 in
  großem Umfang und hält `in-progress/`.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, und `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Tag, der einen Fall für eine Festlegung zählt, die sein Rumpf nicht prüft: Die Nummern des Plans sind nach dem
  Namen gelesen, nicht gegen die Rümpfe; der Lauf liest den Rumpf zuerst, das Review jeden neuen Tag.
- Der Slice ändert den Eingang vieler Einheiten (§3, Kosten der Läufe); `make gates` fährt sie alle.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet
  (`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet`): Ein Merge-Konflikt dort wird nie von Hand gelöst, die Matrix wird
  neu erzeugt.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis` — die Klasse dieses Slice;
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von
`main` neu erzeugt.

Alle berührten Sub-Areas GF.
