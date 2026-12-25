# Slice slice-776: Driving Ports im Kontext einer Activity sperren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md) (Ende des Kontexts)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 d) · `SPEC-082` (`ARCH-NEG-19`) · `SPEC-057` (`SEC-57`) · `SPEC-486` ·
`SPEC-531` · `SPEC-532` — gelesen, nicht geändert.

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

**Ziel:** Jede ändernde Operation eines Driving Ports weist einen Aufruf aus dem Ausführungskontext einer Activity mit
`ACCESS_DENIED` ab, bevor eine Activity laufen kann.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-297-plan-review.md)): Teil A aus
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md). Er liegt davor, damit keine Activity läuft, bevor
die Ports sie abweisen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Aufruf einer Activity und keine `ProcessCommands` —
  [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md).
- `SEC-57` mit laufender Activity in `make e2e-embedded` —
  [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md), weil hier noch keine Activity läuft.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Kontext:** Er gilt für den Thread der Activity und alle, die sie startet, und endet, wenn ihr `execute` endet.
      G2 bis G4 sind belegt, ihre Mutationen rot.
- [ ] **Sperre:** Jede ändernde Operation jedes Driving Ports prüft ihn vor jeder Wirkung. G1 und G6 sind belegt, ihre
      Mutationen rot.
- [ ] **Architektur:** `ARCH-NEG-19` mit Regel, Beispiel und Regel im Testkit; G5 ist belegt.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| Ausführungskontext in `blf-api`, `signaturstand.txt` | neu | Marke mit Ende, an gestartete Threads vererbt; die Marke selbst wird beim Ende ungültig, nicht nur der Eintrag des ersten Threads |
| `ObjectComponent`, Regelpakete, Allowlist, Betreiberbindungen | update | Prüfung vor jeder ändernden Operation |
| `ProcessKernel.advance`, jede Umsetzung von `BackgroundWorkPort` und `IamBackgroundWorkPort` | update | ebenso |
| `tools/repo/architecture/`, Beispiele, `harness/sensors/architecture-check.md`, Testkit | update | `ARCH-NEG-19` |
| `docs/user/autorisierung-einrichten.md` | update | Ende des Kontexts, Grenze zu Thread-Pools |
| neue Klassen in `blf-engine`, `blf-process`, `blf-catalog` und `blf-security` (Tests), je Port-Umsetzung | neu / update | Zellen der Stufe Unit |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | je ändernde Operation jedes Driving Ports aus dem Kontext, mit berechtigtem Principal | `ACCESS_DENIED`, nichts geschrieben | Unit | je Port: Prüfung entfällt |
| G2 | dieselbe Operation aus einem gestarteten Plattform-Thread, einem virtuellen Thread und dessen Kind, während die Activity läuft | `ACCESS_DENIED` | Unit | Kontext nicht vererbt |
| G3 | lesende Operation aus dem Kontext; ändernde eines anderen Threads zur selben Zeit | beide gelingen | Unit | Kontext gilt für den ganzen Prozess; jede Operation gesperrt |
| G4 | ein aus dem Kontext gestarteter Thread lebt weiter, nachdem `execute` zurückkehrte bzw. eine Ausnahme warf (je ein Lauf) | die Operation folgt ihrem Principal | Unit | Ende hebt allein den Eintrag des ersten Threads auf; Ende allein nach normaler Rückkehr |
| G5 | Modul einer Activity importiert einen Driving Port | Befund `ARCH-NEG-19` | `make architecture-fixtures` | Regel entfällt |
| G6 | ein Driving Port mit ändernder Operation ohne Prüfung kommt hinzu | Fall wird rot: Er zählt die Operationen aller Ports auf | Unit | Aufzählung von Hand |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 3 d): jede ändernde Operation jedes Driving Ports | G1, G6; lesende G3 |
| `SPEC-401` Nr. 3 d): Thread der Activity und gestartete | G2 |
| `SPEC-401` Nr. 3 d): Ende mit `execute`, auch nach einer Ausnahme | G4 |
| `SPEC-401` Nr. 3 d): auch nach Ablauf der Frist des Schritts gilt der Kontext bis zum Ende von `execute` | G4: Der Kontext kennt keine Frist; mit laufender Activity Ausnahme, [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) |
| `SPEC-401` Nr. 3 d): kein Import, `ARCH-NEG-19` | G5 |
| `SPEC-401` Nr. 3 d): bestehende Thread-Pools, andere Prozesse, REST | Ausnahme: hingenommene Grenze; Anwenderdokumentation |
| `SEC-57` | G1, G2 am Port, G5; mit laufender Activity: Ausnahme, [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) S1; Outbox-Eintrag ohne `CauseSet`: Bestand |
| [ADR-0229](../../adr/0229-activity-ausserhalb-der-transaktion.md), Fitness Function: „Kontext endet nicht mit der Activity, oder er gilt nicht für gestartete Threads“ (`make test`) | G4, G2; `make e2e-embedded`: [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) S1 |
| DoD Kontext / Sperre / Architektur | G2 bis G4 / G1, G6 / G5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `ProcessKernel.kt` (Ort: die Pläne in
`in-progress/`). Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den
Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `ARCH-NEG-19` mit Beispiel und Regel im Testkit (G5) geht als eigener Slice.
- `in-progress` → `open` (blockiert): Eine ändernde Operation lässt sich ohne Änderung ihres Vertrags nicht prüfen; der
  Architect entscheidet.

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

- Ein später gebauter Driving Port lässt die Prüfung aus; G6 zählt die Operationen aller Ports auf. — **Ausgang:** bei
  der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, die Umsetzungen
der Driving Ports, `open-iam-provisioning`, das Testkit und die Architekturregeln.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
