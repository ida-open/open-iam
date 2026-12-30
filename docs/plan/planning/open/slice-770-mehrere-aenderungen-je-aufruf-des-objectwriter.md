# Slice slice-770: Mehrere Änderungen je Aufruf des ObjectWriter

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)

**Berührte Spec-Stellen:** `SPEC-440` Nr. 5 und Nr. 6 a) und b) · `SPEC-386` Nr. 4 und Nr. 6 · `SPEC-441` Nr. 4 a) —
gelesen, nicht geändert.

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

**Ziel:** Ein Aufruf von `ObjectWriter` schreibt mehrere Änderungen ganz oder gar nicht, und die Prüfung auf eigene
Vorteile sieht sie zusammen. Niemand umgeht sie, indem er eine Änderung aufteilt.

**Herkunft:** Nr. 11 der Tabelle in
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md), Teil „mehrere
Änderungen“; geschnitten aus
[slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) nach
dem [Planreview](../../../reviews/2026-12-25-slice-568-569-plan-review.md) (F-2).

**Ist, gelesen am 2026-12-25:** Der Vertrag führt Änderungen als Liste. `EngineObjectWriter` nimmt genau eine an, und
slice-568 hält das als Grenze im KDoc fest. Die ersten Aufrufer mit mehreren Änderungen entstehen in `wave-005-iam`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Entfernen einer Beziehung und kein `NONE` — [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md),
  das unmittelbar folgt und an derselben Schnittstelle baut.
- Keine mehreren Handelnden und keine übrigen Vorbedingungen —
  [slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md).
- Keine Aufrufer mit mehreren Änderungen — die Slices, die ihre Wege bauen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Schreiben:** Mehrere Änderungen eines Aufrufs werden zusammen geschrieben oder gar nicht, je mit Ereignis, Audit
      und Ergebnis in ihrer Folge (M1, M2).
- [ ] **Prüfung:** Rechteprüfung und Wächter erhalten alle Änderungen eines Aufrufs in einer Frage, und der Rechtezähler
      folgt der strengsten (M3, M4).
- [ ] **Sperren:** Die Objekte sind in der Sperrreihenfolge gesperrt, gleich in welcher Folge sie genannt sind (M5).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ObjectWriter.kt` | update | KDoc ohne die Grenze aus slice-568 |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt`, `ObjectMutationRights.kt` | update | Mehrere Änderungen in `prepare`, `open`, Prüfung und `apply` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt`, `ObjectProcessObjectCommands.kt` | update, soweit betroffen | Handle und Ergebnis als Liste |
| `blf/core/blf-engine/src/test/` | update / neu | M1 bis M5 |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Sperrfolge zu M5 a) |
| `tools/repo/process-proof/soll.tsv`, `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Sollform, Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | Anlage und Änderung in einem Aufruf | beide geschrieben, je ein Ereignis und Audit, ein Ergebnis je Änderung in ihrer Folge | Unit | allein die erste geschrieben |
| M2 | die zweite scheitert an Version, Form oder Eindeutigkeit, auch gegen die erste | keine von beiden geschrieben | Unit | die erste bleibt |
| M3 | zwei Änderungen, jede für sich ohne Vorteil, zusammen zu Gunsten des Handelnden | `OWN_ADVANTAGE_REJECTED`, nichts geschrieben | Unit | je Änderung einzeln geprüft |
| M4 | allein die zweite ändert eine rechterelevante Eingabe | Rechtezähler erhöhend gesperrt | Unit | Sperrart nach der ersten bestimmt |
| M5 | a) Objekte in absteigender Folge genannt; b) doppelte Nennung nach `SPEC-440` Nr. 6 b): zwei Änderungen am selben Objekt, mit gleichen und mit verschiedenen Werten; Gegenprobe: zwei verschiedene Objekte desselben Typs | a) aufsteigend gesperrt; b) `IllegalArgumentException` in `prepare` und `open`, ohne Kennung, Code und Audit, kein Zugriff auf den Speicher; Gegenprobe gelingt | Unit; a) auch Integration | a) Folge der Nennung; b) die letzte Nennung gewinnt; erst nach dem Lesen abgewiesen; Vergleich allein nach `typeId` |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-440` Nr. 6 b): mehrere Änderungen sind keine Verletzung | M1 |
| `SPEC-440` Nr. 5: Form, Version, Eindeutigkeit, ohne Teilzustand | M2 |
| `SPEC-386` Nr. 4: Vergleich über die ganze Änderung | M3 |
| `SPEC-386` Nr. 6: Rechtezähler und Sperrreihenfolge | M4, M5 |
| `SPEC-440` Nr. 6 a): Ergebnis je Änderung | M1 |
| `SPEC-440` Nr. 6 b), doppelte Nennung eines Objekts | M5 b) |
| ebenda, Relation in zwei Änderungen entfernt; entfernt und angelegt | Ausnahme: [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) V3, V4 |
| ebenda, Löschen eines Objekts und Anlegen einer Relation als eigene Änderung | Ausnahme: der Slice, der diese Änderungsarten am `ObjectWriter` baut; heute kennt `ObjectWriteChange` allein `Create` und `Update` ohne Relationen |
| Verletzte Vorbedingungen | Ausnahme: [slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) SV-1 |
| DoD Schreiben / Prüfung / Sperren | M1, M2 / M3, M4 / M5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `SPEC-440` Nr. 6 b) mit der doppelten Nennung steht auf `main`.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-568](../in-progress/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)
liegt in `done/`. Kein Slice in
`in-progress/` ändert den Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/`). Ein Planreview dieses
Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die gemeinsame Prüfung (M3, M4) geht dem Schreiben als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Zwei Änderungen eines Aufrufs hängen voneinander ab, und die Spezifikation nennt
  die Reaktion nicht; der Architect entscheidet.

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

- Eine Prüfung über viele Änderungen kann die Aufwandsgrenze überschreiten; der ganze Aufruf wird dann abgewiesen. —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine` und den KDoc
in `blf-api`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
