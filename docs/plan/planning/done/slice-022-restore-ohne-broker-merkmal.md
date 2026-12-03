# Slice slice-022-restore-ohne-broker-merkmal: Restore auf einen Stand ohne Broker-Merkmal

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
[LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md),
[ADR-0079](../../adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md),
[ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md).

**Berührte Spec-Stellen:** `SPEC-428` (Nr. 3 d), Nr. 3 h), Nr. 4, Nr. 6, Nr. 7, Nr. 9), `SPEC-492` (Nr. 7 a), d), e),
Nr. 9) und `SPEC-202` Nr. 6; neu `E2E-051`, `E2E-052`, `SEC-101`, `THR-079`; `DF-20`; `SPEC-053` c) und die
Rückverfolgbarkeit der Zeilen [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
und
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
`spec/architecture.md` (Ablauf der Initialisierung). Der Pflichtfall `E2E-047` bleibt unverändert: Er prüft die
Initialisierung ohne Restore-Angabe.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-022`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach einem Restore auf einen Stand ohne Broker-Merkmal stellt kein Prozess ohne Messaging-Adapter Ereignisse
im Prozess zu, die ein Prozess mit Adapter beim Anwenden der Ablage erzeugt. Dazu gehört die Angabe von Restore und
Rückkehr in einer Initialisierung, die der Review von `slice-019` (Befund I-1) keinem der beiden Slices zuwies.

Befund U-1 aus `2026-11-30-slice-012-nachschau-3.md` (Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`): Das Merkmal entsteht als letzter Schritt der
Initialisierung, die Ablage wird davor angewendet; ein schon bereiter Prozess ohne Adapter stellt diese Zeilen dann im
Prozess zu, und der Broker erhält sie nie. Der Satz in
[ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md), der Prozess schreibe nichts fest, während andere noch
im Prozess zustellen dürfen, trifft dann nicht zu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Betreiberhandlung zum Zurücksetzen des Merkmals — Gegenstand von `slice-019`; hier allein ihr Zusammenwirken mit
  der Restore-Angabe.
- Eine Prüfung des Brokers oder der Reihenfolge der Starts durch das Framework — es erkennt nicht, ob die Installation
  einen Broker nutzt, wenn das Merkmal fehlt; die Reihenfolge ist Pflicht des Betreibers.
- Eine Änderung oder Ausnahme des Lastenhefts — Entscheid des Operators-Teams (w1):
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
  gilt unverändert, eine gescheiterte oder abgebrochene Initialisierung ändert nichts; die Spezifikation nimmt das beim
  Restore angelegte Merkmal deshalb zurück.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Reihenfolge von Anwenden der Ablage und Broker-Merkmal ist so festgelegt, dass der Fall aus U-1 nicht
      eintritt, und die Angabe von Restore und Rückkehr in einer Initialisierung ist geregelt.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-022-verifikation.md),
      Tabelle „DoD Zeile für Zeile“ Nr. 1, bestätigt auf `6fce21d5`; die Commits danach
      (`735dfcfa`, `5eec07d2`) schärfen L-2, L-3, L-5 nach und haben kein Nach-Review und keine Nach-Verifikation.
- [ ] Pflichtfälle prüfen den Restore mit parallel laufendem Prozess ohne Adapter und Restore mit Rückkehr, je mit
      Negativfällen. **Nicht abgehakt:** `E2E-051` und `E2E-052` sind Soll-Fälle; kein Code fährt sie, sie laufen mit
      der Roadmap-Zeile `wave-007-kompositionen`. Abzuhaken ist allein, dass sie festgelegt sind.
- [ ] Die Bedrohung `THR-079` und ihr Rest tragen ihren Ausgang. **Nicht abgehakt:** Die Hinnahme des Rests steht in
      [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md), und die ist `Proposed`;
      „hingenommen“ gilt erst mit ihrer Annahme durch den Operator; die offene Zeile hält die Closure zurück.
- [x] `make gates` grün. Beleg: im Closure-Lauf auf `51890846` mit der Closure im Arbeitsbaum Exit 0 (§7); die
      Verifikation fuhr nur `make docs-check-host`; kein Durchstich gefahren, der Slice ändert allein Markdown.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Beleg: [Review](../../../reviews/2026-12-03-slice-022.md). Die Einarbeitung bis `6fce21d5` las die
      Verifikation; die Commits danach hat niemand gelesen.
- [x] Doku-Update in `docs/user/`.
      Beleg: [Verifikation](../../../reviews/2026-12-03-slice-022-verifikation.md)
      Nr. 6 (`betrieb-restore.md`, `betrieb-messaging.md`, `komposition.md`); L-1 ist in
      `6e2bceed` nachgezogen, ohne Nach-Verifikation.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
      (§7).
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
      (§7: fünf Klassen, davon eine neu).
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
      (§7).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).
      Beleg (§7): Anker — kein Feld `liegt in`, nichts verkörpert; Folge-Slice — slice-128 Punkt C und Punkt D-c;
      Register — fünf Dateien `evidence/slice-022.md`.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-428` Nr. 3 d), Nr. 3 h), Nr. 4, Nr. 6, Nr. 7, Nr. 9; `SPEC-492` Nr. 7 a), d), e), Nr. 9; `SPEC-202` Nr. 6) | update | Mit Restore-Angabe und Adapter entsteht das Merkmal als erster Schritt des Restores und wird bei Scheitern oder Abbruch zurückgenommen; Restore und Rückkehr in einer Anfrage, die Rückkehr zuletzt; Code beim Scheitern des Anhängens; Pflicht zur Reihenfolge der Starts |
| `spec/specification.md` (`E2E-051`, `E2E-052`, `SEC-101`, `THR-079`, `DF-20`, `SPEC-053` c), Rückverfolgbarkeit) | neu / update | Pflichtfälle mit Negativfällen, Sicherheitsfall, Bedrohung mit Rest; Zuordnung der Kompositionen; Zeilen von [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) |
| `spec/architecture.md` (Ablauf der Initialisierung: Diagramm, Fehlerfälle, Absatz zur Zustellung im Prozess; `ARC-103`, `ARC-057` im Text, Zeilen unverändert) | update | Sicht: Merkmal vor den Schritten des Restores bzw. als letzter Schritt, Rückkehr nach dem Restore; ohne Verweis auf ADR oder Slice |
| `docs/plan/adr/0084-…`, `docs/plan/adr/0055-…`, `docs/plan/adr/README.md` | neu / update | Entscheidung (`Proposed`) mit dem hingenommenen Rest, Zeiger in der Vorgängerin, Index |
| `docs/user/betrieb-restore.md`, `docs/user/betrieb-messaging.md`, `docs/user/komposition.md` | update | Ist-Zustand: Merkmal beim Restore, Reihenfolge der Starts, Grenze ohne Restore-Angabe, Rückkehr zusammen mit dem Restore |

Kein Code, keine Testdatei; geprüft wird mit `make gates`. Festgelegt sind Spezifikation, Sicht, Entscheidung und
Anleitung; der Plan ist bis `make gates`, Review und Verifikation nicht abgeschlossen. Die Reihenfolge ist die gesamte
Mechanik: kein neuer Port, kein Fehlercode, kein Audit-Ereignis; die Rückführung nach `next` aus §4 greift nicht.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-009-spec-review` liegt in `done/`, oder der Nutzer zieht den Slice vor.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Lösung verlangt neue Mechanik über die Reihenfolge hinaus.
- `in-progress` → `open` (blockiert — Carveout?): Eine Grenze im Lastenheft ist nötig und nicht entschieden.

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

- Bis zur Umsetzung können nach einem solchen Restore Ereignisse den Broker nicht erreichen. — **Ausgang:** weiter
  offen; festgelegt ist es in `SPEC-428` Nr. 3 d) mit `SPEC-492` Nr. 7 a), gefahren wird `E2E-051` mit `SEC-101` erst,
  wenn Code besteht; Träger: Roadmap-Zeile `wave-007-kompositionen`. Der Rest ist die Bedrohung unten.
- Die Angabe von Restore und Rückkehr in einer Initialisierung (Befund I-1 des Reviews von `slice-019`). —
  **Ausgang:** entfallen; Träger: `SPEC-492` Nr. 7 e) (Reihenfolge, Ereignis hinter `AUDIT_RESTORE`, Stand ohne Merkmal
  `NONE_RECORDED`, Scheitern, Wiederholung); `E2E-052` ist Soll-Fall, Träger des Laufs ebenfalls
  `wave-007-kompositionen`.
- Der Fehlercode beim Scheitern des Anhängens des Ereignisses der Rückkehr stand nur im Pflichtfall `E2E-048`
  (Verifikation von `slice-019`, L-1). — **Ausgang:** entfallen; `SPEC-492` Nr. 7 e) nennt `PERSISTENCE_UNAVAILABLE`.
- Das Ereignis `MESSAGING_DELIVERY_RETURN` in der Kette der Installation braucht eine Zeile in
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und im Glossar. —
  **Ausgang:** weiter offen; Träger: Punkt C von
  [slice-128](../in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md).
  Dieser Slice führt
  kein weiteres Ereignis ein und braucht keinen weiteren Punkt im Lastenheft.
- Der Absturz des Prozesses vor der Rücknahme des Merkmals ist ein Abbruch im Sinn von
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) („eine gescheiterte
  oder abgebrochene Initialisierung ändert daran nichts“); das Merkmal besteht dann bis zur Rückkehr, und das Lastenheft
  sagt nicht, dass der Absturz davon ausgenommen ist. — **Ausgang:** weiter offen; Träger: Punkt D-c von
  [slice-128](../in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md)
  (Klarstellung, die
  der Operator freigibt); bis dahin trägt die Hinnahme in
  [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) (`Proposed`) ihn nicht.
- Überschneidung mit `slice-020` (`SPEC-492` Nr. 7 und Nr. 8, `E2E-049`, Historie der Spezifikation): Der spätere Merge
  rebased auf `main` und löst Konflikte in diesen Absätzen. — **Ausgang:** bei Closure; Träger: der Implementer-Lauf
  dieses Slice beim Rebase, geprüft am `docs-check`.

**Bedrohung `THR-079`** (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang; sie steht im Register der
Spezifikation, nicht hier): Ausgang **gemindert** für den Restore mit Restore-Angabe und gebundenem Adapter (`SEC-101`,
`E2E-051`). Der Rest — Zurücksetzen ohne Restore-Angabe, ein Prozess ohne Adapter, der nach dem Restore vor dem Prozess
mit Adapter startet, und der Absturz des Prozesses vor der Rücknahme des Merkmals — ist als **hingenommen**
vorgeschlagen in [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md). Die ADR ist
`Proposed`; die Hinnahme gilt erst mit ihrer Annahme durch den Operator, und bis dahin hat der Rest keinen gültigen
Ausgang. Träger der Reihenfolge der Starts ist die Pflicht des Betreibers (`SPEC-202` Nr. 6) und die Anleitung.
Der Absturz vor der Rücknahme ist ein Abbruch im Sinn von
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
der Wortlaut-Vorschlag dazu steht in
[slice-128](../in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md)
Punkt D (D-c), Träger
bis zur Freigabe des Operators.

**Security-Impact-Bewertung** (Form `SPEC-040`; der Reviewer trägt `reviewer` und `reviewedAt` ein, der Lauf schreibt
sie nicht selbst):

| Feld | Wert |
|---|---|
| `changeId` | `slice-022` |
| `changedFlows` | `DF-20` (die Restore-Angabe wirkt zusätzlich auf das Merkmal des Brokers) |
| `changedBoundaries` | `TB-12` (Angaben des Betreibers bei der Initialisierung), kein neuer Fluss, keine neue Grenze |
| `changedPermissions` | keine; kein Principal, keine Policy, keine Systemrolle |
| `modelUpdateRequired` | ja: `THR-079`, `SEC-101` |
| `rationale` | Die Restore-Angabe legt das Merkmal an, bevor die Ablage Zeilen erzeugt, damit kein Prozess ohne Adapter sie dem Broker entzieht; dieselbe Angabe und dieselbe Grenze, eine neue Wirkung |
| `reviewer` | offen |
| `reviewedAt` | offen |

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr. Die Commits nach der Verifikation
(`735dfcfa`, `5eec07d2`, `6e2bceed`, `33ec057d`, `51890846`: L-1 bis L-5, M-1) hat weder ein Review noch eine
Nach-Verifikation gelesen.

- **Ergebnis:** Spezifikation, Sicht,
  [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) (`Proposed`) und Anleitung
  legen die Reihenfolge fest: Mit Restore-Angabe und Adapter entsteht das Merkmal als erster Schritt des Restores und
  wird bei Scheitern oder Abbruch zurückgenommen; Restore und Rückkehr in einer Anfrage sind geregelt. Das
  Lastenheft ist unberührt. Kein Produktcode im Diff; die Durchstiche nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 entfallen. Review
  ([w3](../../../reviews/2026-12-03-slice-022.md), 2 HIGH, 3 MEDIUM, 2 LOW, 2 INFO) und Verifikation
  ([Bericht](../../../reviews/2026-12-03-slice-022-verifikation.md) auf `6fce21d5`, 0 HIGH, 1 MEDIUM, 5 LOW, 3 INFO)
  liegen unter `docs/reviews/`. `make gates` fuhr die Closure im eigenen Arbeitsbaum auf `51890846` (Hauptzweig):
  Exit 0.
- **Was hat funktioniert:** Review und Verifikation lasen als eigene Rollen und fanden, was der Bauer beim Schreiben
  nicht sah: den Widerspruch zu
  [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und die Doppelten.
  Der Konflikt-Pfad lief als Sequenz: Der Architect entschied F-1 (Rücknahme statt Lastenheft-Ausnahme), die
  Spezifikation folgte. Die Verifikation zählte Kennungen je Reihe mit `uniq -d` über alle Tabellen statt nur die der
  eigenen Zeilen und las die Spec-Commits nach dem Review als zweiter Leser. Die Soll-Fälle `E2E-051` und `E2E-052`
  und die Hinnahme sind in der DoD ehrlich als nicht abgehakt geführt; kein Befund zu `dod-sagt-ungebautes-zu`.
- **Was ging anders als geplant:**
  - Review F-1 (HIGH): Plan, [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) und
    Spezifikation behaupteten, das Lastenheft sage zur gescheiterten Initialisierung nichts; es sagt „eine
    gescheiterte oder abgebrochene Initialisierung ändert daran nichts“. Der Entscheid des Operators-Teams (w1): keine
    Lastenheft-Ausnahme, die Spezifikation nimmt das beim Restore angelegte Merkmal zurück (`ea9d056c`, `5bf9f74c`,
    `f2b345ec`, `daabbecd`, `6fce21d5`). Die Rücknahme ließ den Absturz vor ihr offen (Verifikation M-1): ein Abbruch
    im Sinn des Lastenhefts, den das Framework nicht zurücknimmt.
  - F-2 (HIGH): Vier Zeilen fremder Slices (`THR-095`, `THR-096`, `SEC-116`, `SEC-117`) standen doppelt, in der älteren
    Fassung. Ursache: mein Konfliktfehler beim Cherry-pick auf `main`; behoben in `57939d02`. Kein Gate liest Kennungen
    auf Doppelte (`docs-check` war grün); Beobachtung `kennung-doppelt-ohne-gate`.
  - F-3 bis F-9 und Verifikation L-1 bis L-5: `komposition.md` nennt die zweite Ausnahme (F-3), der Zeigersatz in
    [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) steht an Nr. 5 (F-4), der Haltepunktfall ist
    eindeutig (F-5), Verweis auf Nr. 5 (f) (F-6), die Annahme ist ein Träger in der DoD (F-7), „bis die Wiederholung
    gelingt“ ist gestrichen (F-8, L-1), „allein“ in `SPEC-492` Nr. 7 a), Zeile h) der Sicht und `THR-066` nennen die
    Ausnahme (L-2, L-3, L-5; `735dfcfa`, `5eec07d2`), §3 führt `komposition.md` (L-4).
  - M-1 (MEDIUM): [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) nennt den
    Absturz als abgebrochene Initialisierung im Sinn des Lastenhefts (`33ec057d`), Träger der Folge ist
    [slice-128](../in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md) Punkt D-c
    (`f0364d28`); §6 trägt es (`51890846`).
  - **Offen geblieben:** (a) [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) und
    [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) sind `Proposed`; die Hinnahme der drei Reste
    von `THR-079` gilt mit der Annahme durch den Operator, bis dahin hat der Rest keinen gültigen Ausgang. (b) Der
    Absturz vor der Rücknahme steht neben der Zusage des Lastenhefts, bis der Operator Punkt D-c freigibt. (c) Die
    Commits nach der Verifikation hat niemand gelesen. (d) `E2E-051`, `E2E-052` und `SEC-101` sind Soll, kein Code fährt
    sie. (e) `Security-Impact-Bewertung` in §6: `reviewer` und `reviewedAt` sind nicht eingetragen.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-022.md),
  [Verifikation](../../../reviews/2026-12-03-slice-022-verifikation.md).
- **DoD-Zeilen:** Zwei Zeilen sind nicht abgehakt. Die Pflichtfälle (`E2E-051`, `E2E-052`) gelten als festgelegt, nicht
  als gefahren; sie bleiben „Soll, nicht abgehakt“. Die Zeile zu `THR-079` hält die Closure beim Operator: Die Annahme
  von [ADR-0084](../../adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) steht aus; die übrigen
  Häkchen tragen Report, Verifikation oder den Lauf von `make gates`. Gegen `dod-sagt-ungebautes-zu` geprüft: Keine
  Zeile sagt zu, was §1 ausschließt; die zwei offenen sagen den Stand, nicht den Zustand nach dem Träger.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Eine Aussage über das Lastenheft in
  Plan, ADR oder Spezifikation („sagt dazu nichts“) wird gegen den Wortlaut der Zusage gelesen, einschließlich der
  Negativ-Kriterien, bevor die Abweichung als Hinnahme geführt wird (F-1); und wer Zeilen beim Cherry-pick oder Rebase
  zusammenführt, zählt die Kennungen je Reihe nach (`uniq -d`), weil kein Gate es tut (F-2). Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`. **Benannte Spec-Lücke:** Das Lastenheft sagt nicht, ob ein Absturz
  vor der Rücknahme eine abgebrochene Initialisierung ist; Träger slice-128 Punkt D-c.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-022.md`, kein Zähler gesetzt:
  - `BEO-ALL/kennung-doppelt-ohne-gate` (F-2; Datei liegt seit `57939d02`)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (M-1: Der genannte Träger trug die Folge nicht; F-7)
  - `BEO-ALL/spec-commit-nach-dem-review` (`ea9d056c`, `5bf9f74c`, `57939d02` zweitgelesen; `735dfcfa`, `5eec07d2`
    nach der Verifikation von niemandem gelesen)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (L-4, F-1 §1)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (die Rücknahme zu F-1 ließ den Absturz offen, M-1; „allein“ in
    `SPEC-492` Nr. 7 a), L-2)
  Nicht gezählt: `abweichung-gedeckt-von-proposed-adr` — die DoD-Zeile ist nicht abgehakt, der Plan führt die Hinnahme
  als `Proposed`; die Klasse tritt erst beim Übergang nach `done/` mit einer Abweichung auf, die nur eine
  `Proposed`-ADR deckt, und die Zeile hält die Closure zurück. `dod-sagt-ungebautes-zu` — F-9 nennt keinen Befund.
  **Lese-Schritt:** `kennung-doppelt-ohne-gate` steht mit diesem Slice bei 1× und ist `offen`; die vier anderen tragen
  ein verkörpertes `state.md`; keine Klasse steht mit diesem Slice unverkörpert bei 3× oder mehr.
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice:
  slice-128 Punkt C und Punkt D-c liegen in `open/`; (c) Register: die fünf Verzeichnisse liegen unter `BEO-ALL/`,
  jedes mit der Datei `evidence/slice-022.md`.
- **Folge-Slices:**
  [slice-128](../in-progress/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md)
  Punkt C (Ereignis `MESSAGING_DELIVERY_RETURN` in
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und im Glossar) und
  Punkt D-c (Absturz vor der Rücknahme als abgebrochene Initialisierung). **Carveouts:** keiner; kein Gate ist rot.
- **Validation:** nicht nötig. Der Slice ändert Spezifikation und Dokumente; Wert für End-Nutzer entsteht mit dem
  Code der Fälle.
- **Risiken aus §6:** (1) Ereignisse erreichen bis zur Umsetzung den Broker nicht: weiter offen, Träger die Zeile
  `wave-007-kompositionen` der [Roadmap](../in-progress/roadmap.md) (`E2E-051`, `SEC-101` Soll). (2) Restore und
  Rückkehr in einer Initialisierung: entfallen, Träger `SPEC-492` Nr. 7 e); `E2E-052` ist Soll, Träger des Laufs
  `wave-007-kompositionen`. (3) Fehlercode beim Scheitern des Anhängens: entfallen, `SPEC-492` Nr. 7 e) nennt
  `PERSISTENCE_UNAVAILABLE`. (4) Ereignis der Rückkehr in der Liste der Installation: weiter offen, Träger
  slice-128 Punkt C. (5) Absturz vor der Rücknahme: weiter offen, Träger slice-128 Punkt D-c. (6) Überschneidung mit
  `slice-020`: eingetreten, die Konflikte beim Rebase waren in den Absätzen zu `SPEC-492` und in der Reihe der
  Bedrohungen (F-2, behoben in `57939d02`); `uniq -d` über alle Reihen und `docs-check` sind grün.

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
