# Slice slice-018: Bedrohungsmodell zur Zustellung im Prozess, zu vorgemerkten Ereignissen und neuen Ports

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus
`open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD
bleiben leer.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
[LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete);
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md),
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md),
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md).

**Berührte Spec-Stellen:** `SPEC-040`, `SPEC-057`, `SPEC-112`, `SPEC-113`, `SPEC-255`, `SPEC-383`, `SPEC-456`,
`SPEC-222`, `SPEC-462`, `SPEC-489`, `SPEC-491`, `SPEC-492`; `ARC-004`, `ARC-057`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-018.

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das STRIDE-Register und die Security-Impact-Bewertung führen die Zustellung im Prozess, die vorgemerkten
Ereignisse, die neuen Ports und die Aktion `process.read`, und jede Bedrohung hat einen Ausgang.

Bedrohungen ohne Eintrag im Register:

- Ein Verbraucher im Prozess erhält die Ereignisse aller Mandanten ohne Sicherheitskontext (Zustellung im Prozess).
- Ein Verbraucher, der dauerhaft nicht annimmt, lässt die offenen Zeilen der Outbox ohne Grenze wachsen.
- Ein Prozess mit versehentlich gebundenem Messaging-Adapter setzt das Merkmal des Brokers, und die Zustellung im
  Prozess steht dauerhaft.
- Eine festgelegte andere Form der Korrelationskennung lässt Personendaten in Ereignisse, Audit und Protokoll gelangen,
  wo sie nicht löschbar sind.
- Wer die Korrelationskennung eines fremden Vorgangs wiederverwendet, lässt dort einen Warteschritt durch sein Ereignis
  erfüllen (vorgemerkte und erwartete Ereignisse).
- Der Bestand erwarteter Ereignisse wächst mit jeder Änderung und hält Urheber für die Dauer der Aufbewahrungsfrist.
- `process.read`, `schema.read` mit der Abhängigkeitsanalyse und die Liste der Neuberechnungsaufträge legen Abläufe,
  Regelstruktur und Objektkennungen offen.
- Die Wiederaufnahme eines Neuberechnungsauftrags schreibt einen Wert, an dem ein Recht hängt.
- Ein manipulierter aktiver Stand oder ein manipuliertes Berechtigungsmodell erzeugt je abgewiesenem Vorgang ein
  Audit-Ereignis ohne Obergrenze.

Aus der Closure von `wave-009-spec-review` (Re-Evaluierung von
[ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md), Befund M-7 des Berichts zu `slice-017`):
Workflow-Engine, Telemetrie-Export und Prüfpunkt-Schlüssel haben keinen eigenen Fluss bzw. keine eigene Bedrohung.

Dazu der Befund M-16 des Berichts zu `slice-017`: Die Metriken der Prüfpunkte sind die Quelle der Meldung eines
Signaturausfalls (`SPEC-222` Nr. 2 e)); ohne Observability-Adapter fällt das Signal aus, und kein Satz verlangt
ersatzweise einen Logeintrag. Die Bedrohung „Ausfall des Signals“ steht im Register mit ihrem Ausgang (erster Punkt der
DoD).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Adapter.
- Eine Änderung der entschiedenen Mechanik (Zustellung, Vormerken, Merkmal des Brokers) — dafür braucht es eine
  eigene Entscheidung; dieser Slice bewertet und führt den Ausgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Punkt der Liste in §1 steht ein Ausgang fest: gemindert (Anforderung oder Kriterium mit Prüfung, bei
      Architektur-Wirkung mit ADR), hingenommen (ADR mit Begründung und Re-Evaluierungs-Trigger) oder mit Begründung
      weiter offen in einem Folge-Slice.
- [ ] Bedrohungsregister, Datenflüsse und Negativtests entsprechen dem Ausgang.
- [ ] Die Security-Impact-Bewertung zu den Änderungen liegt vor.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Datenflüsse, Register, Negativtests |
| `spec/architecture.md` | update | Datenfluss der Zustellung im Prozess |
| `docs/plan/adr/` | neu / update | Entscheidung je hingenommener Bedrohung |
| `docs/user/` | update | Betreiberpflichten |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-012-review-objektmodell-prozesse` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Die Punkte brauchen getrennte Entscheidungen.
- `in-progress` → `open`: Ein Ausgang braucht eine Änderung des Lastenhefts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report und Closure-Notiz liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Ausgang verlangt eine Änderung der Mechanik, die dieser Slice ausschließt. — **Ausgang:** bei Closure.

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

Offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** drei Einträge in `*` (je 1×); keiner betrifft diesen Gegenstand.

Alle berührten Sub-Areas GF.
