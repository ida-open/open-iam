# Slice slice-029-schluesselwechsel-vernichtung-sperre: Vernichtungsbedingung und Sperre beim Schlüsselwechsel

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

**Berührte Spec-Stellen:** `SPEC-236`, `SPEC-241`, `SPEC-386`, `SPEC-446`, `SPEC-484`, `SPEC-252`, `SPEC-242`,
`SPEC-057`, `SPEC-113`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-029.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Betreiber kann den Zeitpunkt erkennen, ab dem er den alten Tresorschlüssel vernichten darf, und der
Wechsel
kommt auch unter Dauerlast zustande.

Befunde aus `2026-11-30-slice-013-nachschau-3.md` (Archiv `docs/plan/planning/done/wave-009-spec-review/archive.zip`):
- NS3-M-1: `SPEC-241` Nr. 3 erlaubt die Vernichtung erst nach Läufen ab dem Wechsel der erfassten Zeile, und den
  Wechsel sieht der Betreiber über keinen Port; die Anwenderdokumentation weist deshalb an, den alten Tresorschlüssel zu
  behalten.
- NS3-M-2: Für die ausschließliche Sperre der Zeile ist kein Vorrang zugesagt, und sie fehlt in der Sperrreihenfolge
  `SPEC-386` Nr. 6.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Befunde NS2-M-1 bis M-3 — Gegenstand von `slice-028`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Wechsel der erfassten Zeile ist über einen Port lesbar, und Spezifikation und Anwenderdokumentation nennen
      dieselbe Vernichtungsbedingung.
- [ ] Die Sperre steht in der Sperrreihenfolge, und der Wechsel kommt unter Dauerlast zustande; ein Pflichtfall prüft
      es.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` — `SPEC-241` Nr. 2 und Nr. 3, `SPEC-484`, `SPEC-252` | update | `sealKeyId` am Lauf `REKEY_VAULT` und in seiner Sicht: der Wechsel der Zeile ist am Port lesbar |
| `spec/specification.md` — `SPEC-236` Nr. 7 e), `SPEC-386` Nr. 6, `SPEC-446` Nr. 3 d) | update | Vorrang der wartenden ausschließlichen Sperre, Zeile in der Sperrreihenfolge |
| `spec/specification.md` — Register (`THR-095`, `THR-096`), `SEC-116`, `SEC-117`, `PSEUDO-E2E-020`, `-021`, `PERS-CT-09` | update | Pflichtfälle je gemindertem Punkt |
| `docs/user/pseudonymisierung.md` | update | dieselbe Vernichtungsbedingung wie `SPEC-241` Nr. 3 |

Kein Code, keine Testdatei; geprüft wird mit `make gates`. Die Pflichtfälle laufen mit dem Code, den ein späterer Slice
liefert; dieser Slice legt sie fest.

**Tests-Zeile:** gemessen an
[`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
c) (Wechsel des Schlüssels, Boundary rückführbar) und an `SPEC-241` Nr. 3; Fälle `PSEUDO-E2E-020` und `-021`,
`SEC-116`, `SEC-117`, `PERS-CT-09`.

**Ausgang je Punkt** (Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; Grenze: `ARC-061`, Vertrauensgrenze der
Verwahrung des Zusatzwissens, DF-18):

| Punkt | Bedrohung | Ausgang | Träger |
|---|---|---|---|
| NS3-M-1 | `THR-095` | **gemindert** | `SPEC-241` Nr. 2 und Nr. 3 (`sealKeyId`), `SPEC-484`, `PSEUDO-E2E-020`, `SEC-116` |
| NS3-M-1, Rest | `THR-095` „Nicht verhindert“ | **akzeptiert** | ADR-Vorschlag unten, Trigger dort |
| NS3-M-2 | `THR-096` | **gemindert** | `SPEC-446` Nr. 3 d), `SPEC-236` Nr. 7 e), `SPEC-386` Nr. 6, `PERS-CT-09`, `PSEUDO-E2E-021`, `SEC-117` |
| NS3-M-2, Rest | `THR-096` „Nicht verhindert“ | **akzeptiert** | ADR-Vorschlag unten |

Kein Punkt bleibt offen; ein Lastenheft-Change ist nicht nötig (`SPEC-241` ist fortschreibbar, das Lastenheft nennt den
Wechsel „über den Port gemeldet“ und verlangt die Vernichtung nicht vom Framework).

**ADR-Vorschlag, Nummer 0089 (gebündelt; geschrieben als
[ADR-0089](../../adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md)):** *Die
Vernichtung eines Tresorschlüssels bleibt beim Betreiber, der Wechsel der Zeile wartet auf haltende Transaktionen.*
- Kontext: [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) legt
  nicht fest, wie Schlüssel verwahrt und vernichtet werden; die Vernichtung geschieht hinter
  `PseudonymKeyProvider` ([`ADR-0027`](../../adr/0027-pseudonymisierung-im-framework.md) Nr. 10). `THR-095` und
  `THR-096` sind gemindert, ihr „Nicht verhindert“ ist der Rest.
- Alternativen (je mit Trade-off): (A) Anzeige ohne Erzwingen, `sealKeyId` am Lauf (gewählt: kein Eingriff in die
  Verwahrung, kein neuer Port; Betreiber kann trotzdem zu früh vernichten); (B) Port-Operation, die einen einzelnen
  Schlüssel erst nach erfüllter Bedingung vernichtet (erzwingt, bräuchte aber Lastenheft-Änderung und schließt
  Verwahrungen aus, deren Vernichtung ein Mensch auslöst); (C) Audit-Ereignis für den Wechsel der Zeile statt Feld am
  Lauf (kein Lauf nötig, aber eine zweite Quelle der Bedingung und ein neuer `reasonCode`); (D) Zeile als Zähler des
  `CounterStore` statt Vorrang im `RecordStore` (Vorrang schon dort, aber Verschiebung der Zeile zwischen Modulen).
- Fitness Function: `PSEUDO-E2E-020`, `PSEUDO-E2E-021`, `PERS-CT-09`, `SEC-116`, `SEC-117` (`make
  pseudonymization-e2e-embedded`, `make contract-test`, sobald Code vorliegt).
- Re-Evaluierungs-Trigger: ein Verlust eines Eintrags durch zu frühe Vernichtung (Messgröße: ein Fall), oder das
  Lastenheft verlangt die Vernichtung einzelner Schlüssel durch das Framework, oder ein Adapter-Vertragsfall
  `PERS-CT-09` scheitert an einer unterstützten Datenhaltung.
- `Bezug:` [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [`LH-QA-12`](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates); `Schärft:`
  `ARC-061`, `SPEC-113`, `SPEC-057`, `SPEC-241`, `SPEC-446`; Hinnahme je
  Zeile: `THR-095` (Vernichtung trotz Anzeige, aufbewahrte Sicherungen) und `THR-096` (Wartezeit hinter haltenden
  Transaktionen).

**Gelesen wurden:** `AGENTS.md`; `harness/README.md`; `harness/conventions.md` und `MR-004`; Baseline-Regelwerk
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang, `modul-03-spec.md` (Straten, Sicht), `modul-09-implementierung.md`;
dieser Slice; der Bericht `2026-11-30-slice-013-nachschau-3` (aus `wave-009-spec-review`); `SPEC-236`, `SPEC-241`,
`SPEC-484`, `SPEC-242`, `SPEC-252`, `SPEC-386` Nr. 6, `SPEC-441` Nr. 3, `SPEC-446` Nr. 3, `SPEC-057`/`SPEC-113`
(Register); [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
`docs/user/pseudonymisierung.md`; [`ADR-0027`](../../adr/0027-pseudonymisierung-im-framework.md),
[`ADR-0081`](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
(Form der Hinnahme),
[`ADR-0077`](../../adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md)
(Kopf und Form von `Schärft:`).

**Mit Einordnung offen gelassen (nicht in §1):** `NS3-L-1` bis `NS3-L-4` und `NS3-I-1` bleiben im Bericht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Lösung verlangt neue Mechanik über Port und Sperre hinaus.
- `in-progress` → `open` (blockiert — Carveout?): Eine Zusage im Lastenheft ist nötig und nicht entschieden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bis zur Umsetzung behält der Betreiber jeden alten Tresorschlüssel, auch einen kompromittierten. — **Ausgang:** bei
  Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
