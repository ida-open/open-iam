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

**Berührte Spec-Stellen:** `SPEC-236`, `SPEC-241`, `SPEC-386`, `SPEC-441`, `SPEC-446`, `SPEC-484`, `SPEC-252`,
`SPEC-242`, `SPEC-057`, `SPEC-113`; als Zuordnung nachgezogen `SPEC-053`, `SPEC-250`, `SPEC-280`.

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

**Ziel:** Der Betreiber kann den Zeitpunkt erkennen, ab dem er den alten Tresorschlüssel vernichten darf, auch nach
mehreren Wechseln der Zeile, und der Wechsel der Zeile kommt unter überlappenden Schreibern zustande, solange die
Transaktionen enden, die die Zeile halten.

Befunde aus `2026-11-30-slice-013-nachschau-3.md` (Archiv `docs/plan/planning/done/wave-009-spec-review/archive.zip`):
- NS3-M-1: `SPEC-241` Nr. 3 erlaubt die Vernichtung erst nach Läufen ab dem Wechsel der erfassten Zeile, und den
  Wechsel sieht der Betreiber über keinen Port; die Anwenderdokumentation weist deshalb an, den alten Tresorschlüssel zu
  behalten.
- NS3-M-2: Für die ausschließliche Sperre der Zeile ist kein Vorrang zugesagt, und sie fehlt in der Sperrreihenfolge
  `SPEC-386` Nr. 6.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Befunde NS2-M-1 bis M-3 — Gegenstand von `slice-028`.
- Ein Wechsel der Zeile binnen einer Frist, wenn eine Transaktion sie unbegrenzt hält: keine Frist, ein Eingriff in die
  Transaktion verletzte ihre Isolation; Grenze mit Trigger „gemeldete Wartezeit des Abgleichs“
  ([ADR-0089](../../adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md)), kein Fall
  prüft sie.
- Das Erzwingen der Vernichtungsbedingung und die Sicherungen des Betreibers: Die Vernichtung geschieht hinter dem Port
  ([LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c)), Alternative B
  der ADR bräuchte eine Änderung des Lastenhefts.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Der Wechsel der erfassten Zeile ist über einen Port lesbar, und Spezifikation und Anwenderdokumentation nennen
      dieselbe Vernichtungsbedingung.
- [ ] Die Sperre steht in der Sperrreihenfolge, und der Wechsel unter überlappenden Schreibern, solange die
      Transaktionen enden, die die Zeile halten, ist festgelegt samt Pflichtfall, auch für den Wiedereintritt eines
      Halters (ohne Frist: Grenze mit Trigger „gemeldete Wartezeit des Abgleichs“, §1); der Beleg am Adapter steht aus
      (`PERS-CT-09`, Träger Roadmap `wave-003-persistenz`).
- [ ] Die Ausgänge „akzeptiert“ je Rest gelten: nach der Entscheidung des Operators sind
      [ADR-0089](../../adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) und die
      ADRs, auf die sie baut, [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) und
      [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
      angenommen (alle `Proposed`). Die Zeile bleibt bis dahin offen.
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
| `spec/specification.md` — `SPEC-241` Nr. 2 und Nr. 3, `SPEC-484`, `SPEC-252` | update | `sealKeyId` am Lauf `REKEY_VAULT` und in seiner Sicht; die Vernichtungsbedingung von V ist je Attribut an einem Lauf mit späterem `sealKeyId`, den Läufen mit V oder früherem und den Läufen des Wechsels ablesbar, auch bei der Folge V0, V1, V2; die Rückführung von `attempts` als Ausnahme zu `SPEC-004` b) steht seit `96c7ad61` in Nr. 2 b), der Zwischenzustand der Umstellung gilt dort je Zweck |
| `spec/specification.md` — `SPEC-236` Nr. 7 e), `SPEC-386` Nr. 6, `SPEC-446` Nr. 3 d) | update | Vorrang der wartenden ausschließlichen Sperre, Wiedereintritt des Halters, Zeile in der Sperrreihenfolge, Objektzeilen geordnet |
| `spec/specification.md` — Register (`THR-095`, `THR-096`), `SEC-116`, `SEC-117`, `PSEUDO-E2E-020`, `-021`, `PERS-CT-09` (`SPEC-441`) | update | Pflichtfälle je gemindertem Punkt; der Fall V0, V1, V2, der Weg in die Quarantäne, der Wiedereintritt und die Korrelationskennungen unter Last |
| `spec/specification.md` — Zuordnung (`SPEC-280`, `SPEC-250`, `SPEC-053`) | update | `SEC-116`, `SEC-117`, `PERS-CT-09` und `THR-095` stehen in der Zuordnung von [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und im Abgleich mit Art. 32 |
| `docs/user/pseudonymisierung.md` | update | dieselbe Vernichtungsbedingung wie `SPEC-241` Nr. 3, mit der Folge V0, V1; der Zwischenzustand der Umstellung nennt den erfassten Schlüssel als Maßstab |
| `docs/plan/planning/in-progress/roadmap.md` | update | Zeile `wave-003-persistenz`: Vorrang und Zeilensperren je Schlüssel mit `PERS-CT-09`; Zeile `wave-008-release`: Entscheidung des Security Owners zu `THR-095` |

Kein Code, keine Testdatei; geprüft wird mit `make gates`. Die Pflichtfälle laufen mit dem Code, den ein späterer Slice
liefert; dieser Slice legt sie fest. `PERS-CT-09` trägt die Roadmap-Zeile von `wave-003-persistenz` (Adaptercode).

**Tests-Zeile:** gemessen an
[`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
c) (Wechsel des Schlüssels, Boundary rückführbar) und an `SPEC-241` Nr. 3; Fälle `PSEUDO-E2E-020` (Folge V0, V1, V2)
und `-021` (Wiedereintritt), `SEC-116`, `SEC-117`, `PERS-CT-09`.

**Ausgang je Punkt** (Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; Grenze: `ARC-061`, Vertrauensgrenze der
Verwahrung des Zusatzwissens, DF-18):

| Punkt | Bedrohung | Ausgang | Träger |
|---|---|---|---|
| NS3-M-1 | `THR-095` | **gemindert** | `SPEC-241` Nr. 2 und Nr. 3 (`sealKeyId`), `SPEC-484`, `PSEUDO-E2E-020`, `SEC-116` |
| NS3-M-1, Rest | `THR-095` „Nicht verhindert“ | **akzeptiert**, gilt mit der Annahme der ADR (`Proposed`) | ADR-Vorschlag unten, Trigger dort |
| NS3-M-1, Rest | `THR-095` (inhärent „Hoch“): `residualRisk` oder befristete Risikoakzeptanz | **weiter offen** | ADR-Vorschlag unten (Abschnitt „Stufe und Weg“), Roadmap-Zeile `wave-008-release` |
| NS3-M-2 | `THR-096` | **gemindert**, soweit `PERS-CT-09` am Adapter besteht | `SPEC-446` Nr. 3 d), `SPEC-236` Nr. 7 e), `SPEC-386` Nr. 6, `PERS-CT-09`, `PSEUDO-E2E-021`, `SEC-117`; Adapter: Roadmap-Zeile `wave-003-persistenz` |
| NS3-M-2, Rest | `THR-096` „Nicht verhindert“ | **akzeptiert**, gilt mit der Annahme der ADR (`Proposed`) | ADR-Vorschlag unten |

**Beleg des Vorrangs:** [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) belegt ihn nur für
die Zählersperre, eine Advisory-Sperre (`docs/plan/adr/belege/0023/messbericht-slice-001.md`); für Zeilensperren je
Schlüssel ist er am Adapter zu prüfen. Trigger: `PERS-CT-09` scheitert an einer unterstützten Datenhaltung.

Ein Lastenheft-Change ist nicht nötig (`SPEC-241` ist fortschreibbar, das Lastenheft nennt den Wechsel „über den Port
gemeldet“ und verlangt die Vernichtung nicht vom Framework). Offen bleiben die Annahme der ADR, die Entscheidung des
Security Owners zu `THR-095` und der Adapterbeleg; §6 nennt ihre Träger.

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
  `ARC-061`, `SPEC-113`, `SPEC-057`, `SPEC-236`, `SPEC-241`, `SPEC-242`, `SPEC-252`, `SPEC-386`, `SPEC-441`, `SPEC-446`,
  `SPEC-484` (nur die geschärften Stellen, nicht die Zuordnungen); Hinnahme je
  Zeile: `THR-095` (Vernichtung trotz Anzeige, aufbewahrte Sicherungen) und `THR-096` (Wartezeit hinter haltenden
  Transaktionen).

**Überschneidung mit `slice-028`:** Beide Slices haben `SPEC-241` und `SPEC-236` geändert (dieser den Absatz vor a)
von Nr. 2 und Nr. 7 e), `slice-028` Nr. 2 b)); die Historie-Tabelle der Spezifikation trägt beide Zeilen, kein
Widerspruch im Wortlaut.

**Gelesen wurden:** `AGENTS.md`; `harness/README.md`; `harness/conventions.md` und `MR-004`; Baseline-Regelwerk
`modul-04-adrs.md` §Bedrohung, Grenze, Ausgang, `modul-03-spec.md` (Straten, Sicht), `modul-09-implementierung.md`;
dieser Slice; der Bericht `2026-11-30-slice-013-nachschau-3` (aus `wave-009-spec-review`); `SPEC-236`, `SPEC-241`,
`SPEC-484`, `SPEC-242`, `SPEC-252`, `SPEC-386` Nr. 6, `SPEC-441` Nr. 3, `SPEC-446` Nr. 3, `SPEC-004` b), e), f), h),
`SPEC-057`/`SPEC-113` (Register); der Bericht `2026-12-03-slice-029`; der Messbericht zu
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md);
[`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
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
- Die Ausgänge „akzeptiert“ zu `THR-095` und `THR-096` gelten erst mit der Annahme von
  [ADR-0089](../../adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md), die auf
  [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) und
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  baut (alle `Proposed`). — **Ausgang:** weiter offen bis zur Annahme durch den Operator; die dritte DoD-Zeile bleibt
  bis dahin offen. Träger: die Entscheidung über die drei ADRs.
- `THR-095` steht inhärent auf „Hoch“; ob `residualRisk` nach dem Fall sinkt oder eine befristete Risikoakzeptanz gilt,
  entscheidet der Security Owner, sonst blockiert das Release-Gate. — **Ausgang:** weiter offen. Träger:
  [ADR-0089](../../adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) (Abschnitt
  „Stufe und Weg“) und die Zeile `wave-008-release` der Roadmap.
- Der Vorrang der wartenden ausschließlichen Sperre ist für Zeilensperren je Schlüssel nicht gemessen; `THR-096` ist
  „gemindert“ erst mit dem Adapterbeleg. — **Ausgang:** weiter offen. Träger: die Zeile `wave-003-persistenz` der
  Roadmap (Vertragsfall `PERS-CT-09`); Trigger der ADR: `PERS-CT-09` scheitert am Adapter.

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
