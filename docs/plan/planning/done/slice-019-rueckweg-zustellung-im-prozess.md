# Slice slice-019-rueckweg-zustellung-im-prozess: Rückweg zur Zustellung im Prozess

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung);
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md).

**Berührte Spec-Stellen:** `SPEC-492` samt Pflichtfall `E2E-048`; `SPEC-428`, `SPEC-354`, `SPEC-123`, `SPEC-222`,
`SPEC-352`, `SPEC-120`, `SPEC-350`, `SPEC-101`, `SPEC-202`; `SEC-86`, `THR-063`, `TB-12`/`DF-20` mit der
Rückverfolgbarkeit (`SPEC-280`); `spec/architecture.md` (ein Absatz im Ablauf zur Zustellung im Prozess).

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-019`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Installation, die als Broker nutzend gilt, lässt sich durch eine ausdrückliche, protokollierte Handlung
des Betreibers wieder auf die Zustellung im Prozess stellen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein selbsttätiges Zurücksetzen — der sichere Default bleibt, dass ein Prozess ohne Messaging-Adapter nicht zustellt.
- Das Nachliefern schon als zugestellt geführter Ereignisse an den Broker — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Betreiberhandlung ist festgelegt: wer sie auslösen darf, was sie voraussetzt und welches Audit-Ereignis
      entsteht.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-019-verifikation.md), Tabelle „DoD Zeile für Zeile“
      Nr. 1, bestätigt auf `9a6a9470`.
- [x] Ein Pflichtfall prüft die Handlung und ihre Abweisung.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-019-verifikation.md) Nr. 2; die Lücke L-1
      (Fehlercode beim Anhängen) ist in `d0caff67` geschlossen.
- [ ] Die Bedrohung `THR-063` und die Fehlbedienung bei offenem Ausgang tragen ihren Ausgang. **Nicht abgehakt:** Die
      Hinnahme steht in
      [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md), und die ist
      `Proposed`; „hingenommen“ gilt erst mit ihrer Annahme durch den Operator (§7).
      `THR-063` steht seit `d0caff67` im Bedrohungsregister (Verifikation H-1); die Hinnahme bleibt offen.
- [x] `make gates` grün. Beleg: im Closure-Lauf auf `d0caff67` mit der Closure im Arbeitsbaum Exit 0
      (`solid-check: 7 Befund(e), davon 0 FAIL`, `stempel-check: Selbstprobe und Stempel gueltig`); die
      Verifikation fuhr nur
      `make docs-check-host`; kein Durchstich gefahren, der Slice ändert allein Markdown.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Beleg: [Review](../../../reviews/2026-12-03-slice-019.md). Die Einarbeitung bis `9a6a9470` las die
      Verifikation; `d0caff67` hat kein Nachreview.
- [x] Doku-Update in `docs/user/`.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-019-verifikation.md) Nr. 6 (`betrieb-messaging.md`,
      `komposition.md`).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
      (§7).
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
      (§7: sechs Klassen, davon eine neu).
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
      (§7).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).
      Beleg (§7): Anker — kein Feld `liegt in`, nichts verkörpert; Folge-Slice — slice-127 Punkt C, slice-022;
      Register — sechs Dateien `evidence/slice-019.md`.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-492` Nr. 7 e), `SPEC-428`, `SPEC-123`, `SPEC-222`, `SPEC-352` Nr. 6, `SPEC-354`, `SPEC-120`, `SPEC-350`) | update | Betreiberhandlung: Angabe bei der Initialisierung, Abweisung mit vorhandenen Codes, Audit-Ereignis |
| `spec/specification.md` (`E2E-048`, `SEC-86`, `THR-063`, `TB-12`/`DF-20`, Rückverfolgbarkeit) | update | Pflichtfall zu Handlung, Abweisung und Atomarität von Entfernen und Audit; Bedrohung mit Ausgang gemindert; Vertrauensgrenze und Datenfluss der Angabe |
| `spec/specification.md` (`SPEC-101`, `SPEC-202` Nr. 6) | update | Pflicht, den Aufruf der Rückkehr zu sichern, steht bei den Pflichten der Anwenderdokumentation und des Betreibers, auf die `SPEC-492` verweist |
| `spec/architecture.md` (Ablauf zur Zustellung im Prozess) | update | Sicht: statt „kein Weg zurück“ die ausdrückliche Rückkehr des Betreibers, ohne Verweis auf ADR oder Slice |
| `docs/plan/adr/0079-…`, `docs/plan/adr/0055-…`, `docs/plan/adr/README.md` | neu / update | Entscheidung (Proposed), Nachzug des Weges zurück in der Vorgängerin, Index |
| `docs/user/betrieb-messaging.md`, `docs/user/komposition.md` | update | Pflichten des Betreibers, Verweis statt „kein Weg zurück“ |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Handlung verlangt Nachlieferung an den Broker.
- `in-progress` → `open` (blockiert — Carveout?): Die Berechtigung der Handlung ist nicht entschieden.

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

- Bis zur Umsetzung hat ein versehentlicher Start mit Broker keinen vorgesehenen Ausweg. — **Ausgang:** entfallen;
  Träger: die Angabe `deliveryReturn` (`SPEC-492` Nr. 7 e)), geprüft von `E2E-048`.
- Die Lastenheft-Zeile „Eine Rückkehr zur Zustellung im Prozess ist nach Beginn der Nutzung nicht zugesagt“
  ([LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)) steht neben einer
  Handlung, die sie ausführt. — **Ausgang:** entfallen für
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen): Der Architect
  bestätigt, dass „nicht zugesagt“ ein Freiraum der Spezifikation ist (Lesart A), kein Change an
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) nötig. `E2E-048` in
  der Release-Stufe prüft eine Festlegung der Spezifikation, keine Zusage des Lastenhefts. Lesart A steht in diesem
  Plan und im Kontext von
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md), nicht in der
  Spezifikation; so bleibt sie (Verifikation L-2): `SPEC-492` ist „Technische Ausführung“ und behauptet keine Zusage.
- Das Ereignis `MESSAGING_DELIVERY_RETURN` steht in der Kette der Installation; die abschließende Liste der Ereignisse
  der Installation in [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und im
  Glossar „Audit der Installation“ nennt es nicht. — **Ausgang:** weiter offen; Träger: Lastenheft-Change in
  [slice-127](../open/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md) Punkt C
  (Entscheid des Architects/Operators: der Change ist nötig). Das Ereignis bleibt bis dahin unverändert.
- Ob die Anleitung dem Betreiber einen messbaren Weg gibt, den Ausgang vor der Rückkehr zu prüfen: Die Spezifikation
  führt dafür keine Kennzahl, die Anleitung nennt die Grenze. Der Trigger von
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) greift erst nach einer
  Meldung des Betreibers. — **Ausgang:** weiter offen, akzeptiert ohne Folge-Slice (Entscheid des Architects): Die
  Kennzahl gehört zur Observability des Prozess-Adapters; Träger ist die Zeile `wave-006-adapter` der
  [Roadmap](../in-progress/roadmap.md); der Trigger steht in
  [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md).
- Überschneidung mit offenen Slices, hier nur vermerkt, die Slices bleiben unverändert:
  [slice-022](../open/slice-022-restore-ohne-broker-merkmal.md) ändert Ablage und Merkmal im selben Absatz der
  Spezifikation (`SPEC-428` Nr. 3 h), `SPEC-492` Nr. 7 a)); der neue Satz zum Entfernen nennt den Restore, die Angabe
  von Restore und Rückkehr in einer Initialisierung regelt keiner der beiden.
  [slice-018](../in-progress/slice-018-bedrohungsmodell-zustellung-ports.md)
  führt die Bedrohung des versehentlich gebundenen
  Adapters mit dauerhaft stehender Zustellung; die Rückkehr beantwortet deren zweiten Halbsatz, `THR-063` ist die
  Folge der Rückkehr. — **Ausgang:** weiter offen; Träger: die beiden genannten Slices.

Bedrohungen stehen nicht hier (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang): `THR-063` ist
gemindert (`SEC-86`, `E2E-048`). Die Fehlbedienung des Betreibers bei offenem Ausgang ist als hingenommen vorgeschlagen
in [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md); die ADR ist `Proposed`,
die Hinnahme gilt erst mit ihrer Annahme durch den Operator, und bis dahin hat diese Bedrohung keinen gültigen Ausgang.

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

- **Was hat funktioniert:** Plan, Spezifikation und Entscheidung sind vor jedem Code geschnitten; der Diff enthält
  keinen Produktcode. Review ([Review](../../../reviews/2026-12-03-slice-019.md)) und Verifikation
  ([Verifikation](../../../reviews/2026-12-03-slice-019-verifikation.md)) liefen als eigene Rollen, nicht im Kontext
  des Baus. Die Handlung folgt Zeile für Zeile dem Muster von `MESSAGING_DURABILITY_DEVIATION`; es entstand kein neuer
  Fehlercode. Die Verifikation fand, was der Review durch Zählen der Kennungen nicht fand.
- **Was ging anders als geplant:**
  - Review F-1 bis F-9 (5 MEDIUM, 4 LOW): die Zuordnung des Ereignisses gegen die abschließende Liste in
    [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) (F-1), die Sicht mit
    „kein Weg zurück“ (F-2), eine Hinnahme allein in einer `Proposed`-ADR (F-3), der Fall zur Atomarität (F-4), der
    Verweis auf `SPEC-101`/`SPEC-202` (F-5), die Messgröße der Anleitung (F-6),
    [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md)
    (F-7), der Kopf des Plans (F-8), der Träger der Deutung von
    [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (F-9);
    eingearbeitet in `13e9796b`, `6d4a8be0`, `9a6a9470`, F-1 und F-6 als „weiter offen“ mit Träger.
  - Verifikation H-1 (HIGH): `THR-063` stand in der Tabelle der Security-Tests statt im Bedrohungsregister; die
    Zählung „lückenlos“ trog, weil Kennungen gezählt wurden, nicht Zeilen je Tabelle. Behoben in `d0caff67`, dort auch
    L-1 (Fehlercode beim Scheitern des Anhängens in `E2E-048`).
  - L-2 (Lesart A nur in Plan und ADR) bleibt so, ausdrücklich benannt in §6; L-3 (Kopf und §3 gegen den Diff)
    ist nachgezogen, `ARC-057`/`ARC-103` stehen nicht mehr in §3, weil die Sicht nur einen Absatz des Ablaufs ändert.
  - **Offen geblieben:** (a) [ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)
    ist `Proposed`; die Annahme liegt beim Operator, die Hinnahme der Fehlbedienung gilt bis dahin nicht. (b) Die
    Einarbeitung des Reviews (`13e9796b` bis `9a6a9470`) hat die Verifikation gelesen; `d0caff67` (H-1, L-1) hat kein
    Nachreview und keine Nachverifikation. (c) Die Fälle `E2E-048` und `SEC-86` sind Soll, kein Code fährt sie.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-019.md) (0 HIGH, 5 MEDIUM, 4 LOW, 4 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-019-verifikation.md) (1 HIGH, 0 MEDIUM, 3 LOW, 4 INFO). Die Closure
  ist von einem Planner geschrieben, der seine eigene Notiz nicht reviewt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine neue Zeile
  eines Registers (Bedrohung, Pflichtfall) wird nach Tabelle gezählt, nicht nach Kennung: Kopf der Tabelle, in der die
  Zeile steht, gegen die Zellen der Zeile und gegen das Register, das sie tragen soll (H-1). Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-019.md`, kein Zähler gesetzt:
  - `BEO-ALL/zeile-in-fremder-tabelle-gezaehlt-nach-kennung` (neu; H-1)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-8, L-3)
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-3; Hinnahme allein in `Proposed`)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-1, F-9, I-2: Träger war eine Rolle oder fehlte)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-4 führte zu L-1, die Zeile zu H-1)
  - `BEO-ALL/spec-commit-nach-dem-review` (`13e9796b`)
  Nicht gezählt: F-2 (Sicht mit „kein Weg zurück“ nicht nachgezogen) gleicht
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`, betrifft aber Prosa eines Ablaufs, kein Diagramm; die Klasse
  bleibt bei zwei Belegen, ob F-2 dazugehört, entscheidet der Architect.
- **Folge-Slices:**
  [slice-127](../open/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md)
  Punkt C (Ereignis der Rückkehr in der Liste der Installation in
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und im Glossar);
  [slice-022](../open/slice-022-restore-ohne-broker-merkmal.md) (Überschneidung im Absatz zu Ablage und Merkmal;
  Restore und Rückkehr in einer Initialisierung regelt keiner).
- **Carveouts:** keiner.
- **Validation:** nicht nötig. Der Slice ändert Spezifikation und Dokumente; Wert für End-Nutzer entsteht mit dem
  Code der Fälle.
- **Risiken aus §6:** (1) Start mit Broker ohne Ausweg: entfallen, Träger `deliveryReturn`, geprüft von `E2E-048`.
  (2) Lastenheft-Zeile „nicht zugesagt“: entfallen (Lesart A), kein Change an
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen). (3) Ereignis
  nicht in der Liste der Installation: weiter offen, Träger slice-127 Punkt C. (4) Kennzahl der offenen Zeilen: weiter
  offen, als Negativ akzeptiert, Träger die Zeile `wave-006-adapter` der
  [Roadmap](../in-progress/roadmap.md). (5) Überschneidung mit slice-018 und slice-022: weiter offen, Träger beide
  Slices.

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
