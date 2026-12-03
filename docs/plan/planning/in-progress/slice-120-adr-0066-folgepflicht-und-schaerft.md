# Slice slice-120: ADR-0066 nennt Folgepflicht gegenüber ADR-0018 und ADR-0026 und schärft vollständig

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md).

**Berührte Spec-Stellen:** — (nur gelesen; `Schärft:` der ADR zeigt auf `SPEC-505` bis `SPEC-509`, `SPEC-358`,
`SPEC-225`, `SPEC-452`, `SPEC-450`, `SPEC-359`,
`SPEC-125`, `SPEC-137`, `SPEC-451`, `SPEC-212`, `ARC-113`, `ARC-114`)

**Verantwortlich:** w3 (Zweig slice-120)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`) trägt die Folgepflicht, die
ihre Annahme auslöst: Welche Nummern von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (Nr. 1,
Nr. 31) und [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) (Nr. 2, 4, 8) sie für das Ziel `successfactors`
qualifiziert, und dass dies bei einer vorher angenommenen ADR durch Folge-ADR geschieht. Ihr `Schärft:`-Feld nennt
jede Stelle der Spezifikation, die die ADR festlegt.
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) nennt die Pflicht heute allein von ihrer Seite.

Befunde: Nachverifikation `slice-037` I-3; Review `docs/reviews/2026-12-02-adr-paket-iam.md` I-4. Rolle: Architect.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Annahme von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) — sie hängt an der Entscheidung E1
  des Menschen (Inventur `docs/reviews/2026-12-03-nacharbeit-inventur.md`); der Status bleibt `Proposed`.
- Die Rücknahme oder Bestätigung der Abschwächungen von
  [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) — E1, Änderung des Lastenhefts.
- Eine Änderung des Wortlauts von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) oder
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) — sie nennen die Ausnahmen nicht und treffen sie nicht;
  ein Wortlaut ändert sich nach der Annahme allein durch Folge-ADR.
- Spec-Befunde der SuccessFactors-Stellen — `slice-102`.

## 2. Definition of Done

- [x] Die Konsequenzen von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) nennen die Folgepflicht
      gegenüber [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und
      [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) mit den Nummern oben und sagen, was bei Annahme vor
      oder nach den beiden zu tun ist.
- [x] `Schärft:` von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) stimmt mit den Stellen der
      Spezifikation überein, die die Entscheidungen Nr. 1 bis Nr. 7 festlegen (Maßstab: die Stelle sagt, was eine Nummer
      der ADR bestimmt; eine Stelle, die nur auf die Festlegung verweist, sie aufzählt oder aus ihr folgt, zählt
      nicht); ein Abgleich in der Closure-Notiz nennt je Stelle den Beleg.
- [x] Der ADR-Index (`docs/plan/adr/README.md`) bleibt stimmig.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen, siehe §7.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md` | update | Konsequenzen und `Schärft:`; Status `Proposed`, Wortlaut änderbar |
| `docs/plan/adr/README.md` | keine Änderung | Zeile 0066 (Titel, Status, Bezug) bleibt stimmig |
| `docs/reviews/<datum>-slice-120-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

**Gelesen und festgestellt (Architect):**

| Punkt | Ergebnis | Ort |
|---|---|---|
| Status [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) | beide `Proposed`; [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) `Proposed`; keine Hard-Rule-Wirkung heute | Kopf der drei ADRs |
| Zeiger in [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) | nennen Pflicht und Nummern schon ([ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1, 31; [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) Nr. 2, 4, 8), keine Änderung nötig | [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) §Kontext, [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) §Kontext |
| Folgepflicht in [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) | Nummern mit je einem Satz und Regel „vorher angenommen: Folge-ADR“ ergänzt | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) §Konsequenzen |
| `Schärft:` ergänzt | SPEC-450 Nr. 1 und 3 (`writtenFields`), Nr. 2 (`runDate`), SPEC-359 Nr. 8 (`runDate` des Laufs), SPEC-125 i) (4) (Löschen) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| SPEC-231 | nicht aufgenommen: [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) legt keine Zeitzone fest, sie nennt allein den Tag des Laufs und des Versuchs | — |
| `Schärft:` ergänzt, zweite Runde | [SPEC-137](../../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 10 (Zeile SuccessFactors: allein ändern, nie löschen, nie aktivieren oder deaktivieren = Nr. 4 der ADR; „zuordnen“ und das Anlegen eines fehlenden Satzes trägt [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a), nicht die ADR), [SPEC-451](../../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 4 (Ausnahme hängt allein am `targetType` des Paars = Nr. 5 der ADR) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| `Schärft:` ergänzt, dritte Runde | [SPEC-212](../../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers) Zeile SuccessFactors (Pflichtkonfiguration „OAuth-Client an die technische Identität binden“ und Ansichtsrecht auf `hiringNotCompleted` = Nr. 2 und Konsequenzen der ADR; die Stelle trägt keine eigene Nr. 4, die Tabelle ist gemeint) | [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) Kopf |
| SPEC-138 Nr. 1, gelesen, nicht aufgenommen | `personIdExternal` steht dort als Verweis auf SPEC-507 Nr. 4, die Stelle ist schon geschärft; SPEC-138 legt es nicht fest | — |
| SPEC-453 Nr. 2, gelesen, nicht aufgenommen | Vorbehalt der `targetType` der ausgelieferten Connectoren ist eine allgemeine Regel; [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) setzt sie voraus | — |
| SPEC-121 Nr. 5 a), gelesen, nicht aufgenommen | Die geschlossene Menge der Zielkennungen legt nicht [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) fest; sie liefert nur ein Ziel dazu | — |
| SPEC-365 Nr. 3, gelesen, nicht aufgenommen | `ownershipMarker = NONE` für SuccessFactors folgt aus „keine Anlage“ (Nr. 4 der ADR); die ADR legt den Eigentumsnachweis nicht fest | — |
| SPEC-363 Nr. 4, gelesen, nicht aufgenommen | Gegenstand der Bestandsaufnahme verweist auf SPEC-506 Nr. 3 (schon geschärft); die ADR nennt die Grundmenge nur für Lesen und Schreiben | — |
| SPEC-239 Nr. 2 d), gelesen, nicht aufgenommen | verweist auf SPEC-225 Nr. 8 (schon geschärft); eigene Festlegung zum Tresor, nicht von der ADR | — |
| SPEC-359 Nr. 7 a), gelesen, nicht aufgenommen | Austritt trotz Validierung bei einem Datensatz mit `defect` regelt den Lauf; die ADR legt nur das Feld `defect` fest (SPEC-358, schon geschärft); Nr. 8 steht drin, weil dort der Tag des Laufs (`runDate`) gilt, den die ADR festlegt | — |

**Gegenprobe zu §6 (grep „successfactors“, `SF-E2E`, `personIdExternal` in `spec/specification.md` und
`spec/architecture.md`, jede Fundstelle einem Abschnitt zugeordnet).**

- Aufgenommen: SPEC-505 bis SPEC-509, SPEC-358, SPEC-225, SPEC-452, SPEC-450, SPEC-359, SPEC-125, SPEC-137, SPEC-451,
  SPEC-212; ARC-113, ARC-114.
- Gelesen, nicht aufgenommen, oben begründet: SPEC-231, SPEC-138, SPEC-453, SPEC-121, SPEC-365, SPEC-363, SPEC-239.
- Gelesen, nicht aufgenommen, Aufzählung oder Verweis ohne eigene Festlegung: SPEC-057 (Prüffälle SEC-84, SEC-85),
  SPEC-113 (Risikoregister), SPEC-110 (Artefaktmatrix), SPEC-150 (Artefaktliste), SPEC-155, SPEC-234, SPEC-242,
  SPEC-279, SPEC-280 (Rückverfolgung), SPEC-307, SPEC-357 (`location`, Verweis auf SPEC-506), SPEC-141, SPEC-500
  (Vertragsfall `SRC-CT-02`) und die Verfeinerungen zu
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) und
  [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel), die auf SPEC-505
  bis SPEC-509 verweisen.
- `spec/architecture.md`: ARC-113 und ARC-114 sind aufgenommen; ARC-017, ARC-099 und die Diagramme nennen
  SuccessFactors in einer Aufzählung.
- Die Abschnitte der Historie (Nr. 19) nennen SuccessFactors als Protokoll und sind keine Stelle.

## 4. Trigger

**Start** (`next` → `in-progress`): [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) steht auf
`Proposed` (beobachtbar im Kopf der ADR); wäre sie angenommen, gilt die Hard Rule (`AGENTS.md` §3.5), und der Punkt
wird Folge-ADR.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Die ADR wird vor dem Start angenommen — der Nachzug braucht eine Folge-ADR,
  nicht diesen Slice.
- `in-progress` → `next` (zu groß): Der Abgleich von `Schärft:` ergibt mehr als drei fehlende Stellen — der Rest
  wird ein eigener Slice.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Die Entscheidung E1 fällt gegen die Abschwächungen, und die Folgepflicht entfällt — **Ausgang:** weiter offen. Die
  Folgepflicht und `Schärft:` gelten erst mit der Annahme von
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`); Träger ist E1 der Inventur
  (`docs/reviews/2026-12-03-nacharbeit-inventur.md`, Entscheidung des Menschen) und die Zeile `wave-006-adapter` der
  Roadmap, deren Start die Annahme verlangt. Fällt E1 gegen die Abschwächungen, sagt der Nachzug, dass keine
  Qualifikation nötig ist.
- Weitere Stellen der Spezifikation tragen das Ziel `successfactors` — **Ausgang:** eingetreten, im Slice behoben:
  Die Gegenprobe fehlte beim ersten Stand (Review F-1); `Schärft:` trägt jetzt sechs ergänzte Stellen, alle übrigen
  Fundstellen führt §3 mit Grund. Ein Rest-Slice entfällt. Die Gegenprobe hat die Form der Suchbegriffe; eine Stelle
  ohne sie liest die Closure in §7 gegen weitere Begriffe der ADR.
- Der Abgleich von `Schärft:` findet eine Stelle, die die ADR nicht festlegt — **Ausgang:** eingetreten, im Slice
  behandelt: Acht Stellen sind gelesen und nicht aufgenommen, bei `SPEC-137` Nr. 10 trägt
  [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) einen Teil, je
  mit Grund in §3; die Reaktion war der Plan, ein Carveout oder Folge-Slice entfällt. Weiter offen ist allein die
  Lesart von `SPEC-359` Nr. 7 a) (Verifikation F-4 b) und von `SPEC-408` Nr. 5 a); Träger: Roadmap, Zeile
  `wave-006-adapter`.

## 7. Closure-Notiz

**Belege.** [Review](../../../reviews/2026-12-03-slice-120.md) (`7bbfb464`; 0 HIGH, 1 MEDIUM, 5 LOW, 3 INFO) und
[Verifikation](../../../reviews/2026-12-03-slice-120-verifikation.md) (`452ec676`; 0 HIGH, 0 MEDIUM, 2 LOW, 3 INFO),
beide von w3-Subagenten in frischem Kontext: **gleiche Maschine, anderer Kontext** (Baseline-Regelwerk
`modul-08-agentenrollen.md`). `make gates` fuhr die Closure im Arbeitsbaum außerhalb des Repos auf `63fdccaf`, grün
(Exit 0, kein Docker außer a-check); es ist ein reiner Doku-Slice, die Durchstiche nach
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) entfallen. Geliefert in `1d04e9d3`,
`52407e2e`, den Einarbeitungen `b568b639`, `2c295ba6`, `4379d1b2` und `63fdccaf`.

**Vorbehalte.** (1) Kein Reviewer der eigenen Notiz: diese Closure und der Abgleich unten sind die Lesung des Planners.
(2) Die Nacharbeiten nach der Verifikation (`4379d1b2`, `63fdccaf`: der `Supersedes`-Satz nach der strengeren Lesart,
die Zahl in §6 gestrichen, `ARC-113` und `ARC-114` im Kopf, die Grenzfälle (a) und (b) in
[ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) und §3) hat kein zweiter Leser gelesen; das Verfahren
dafür steht nur für Spec-Commits (`implement-slice.md`, Schritt 21), und dieser Slice ändert keine Spec.
(3) Die Gegenprobe der Fundstellen lasen Review und Verifikation mit denselben Suchbegriffen wie der Bauer.

- **Was hat funktioniert:** Der Schnitt hielt: Der Diff berührt allein
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`) und den Plan;
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md), der Index und `spec/` sind unberührt (Review, Prüffrage 1;
  Verifikation §4). Die Qualifikationen stimmen mit dem Wortlaut der Nummern überein (Review, Prüffrage 2). Die
  Zuordnung je Fundstelle (Gegenprobe in §3) ließ den Verifier mit eigener Suche keine Fundstelle ohne Zuordnung finden.
- **Was ging anders als geplant:** (1) Review F-1 (MEDIUM): Die Gegenprobe fehlte, fünf Stellen standen weder im Feld
  noch in §3; `SPEC-212` kam hinzu, vier sind mit Grund draußen. `Schärft:` wuchs damit in drei Runden um sechs Stellen
  (`SPEC-450`, `SPEC-359`, `SPEC-125`, `SPEC-137`, `SPEC-451`, `SPEC-212`). (2) Der Rückführungs-Auslöser aus §4
  („mehr als drei fehlende Stellen“) ist damit dem Wort nach überschritten. **Entscheid w3 (Architect):** Der Satz ist
  eine Schnitt-Regel, keine Feld-Regel: Er führt zurück, wenn der Rest den Slice über den Schnitt trägt; jede Stelle
  war eine Zeile in einer Datei, der Schnitt (eine ADR, ein Plan) blieb. Die Lesart ist nicht vom Operator bestätigt
  und der Wortlaut von §4 bleibt stehen. (3) Review F-2 (die Gleichung zu `SPEC-137` Nr. 10 gilt nur zum Teil), F-4
  (Platzhalter „Nr. n“, Maßstab fehlte), F-5 (Klammer), F-6 (Quelle der Qualifikation), F-8 (Nummer des Typs): behoben.
  (4) Verifikation F-1: Die Einarbeitung von Review F-7 widersprach dem Index und `AGENTS.md` §3.5; die Folgepflicht
  sagt jetzt „Folge-ADR mit `Supersedes`, die die Nummern aufführt“. F-2: eine falsche Zahl in §6 gestrichen. F-3:
  `ARC-113` und `ARC-114` im Kopf. F-4 a): Die Grundlage der Qualifikation von
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 31 (Nr. 4 und Nr. 5) steht in der ADR.
  (5) Review F-9 und Verifikation F-5 („bei Closure“ als Ausgang) setzt §6.
- **Abgleich (DoD, zweite Zeile):** Maßstab: Die Stelle sagt, was eine Nummer von
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) bestimmt; eine Stelle, die nur verweist, aufzählt
  oder folgert, zählt nicht. Quelle der Belege: Review, Prüffrage 3; Verifikation §3; Plan §3 (Gegenprobe).

  | Stelle | Nummer der ADR | Beleg |
  |---|---|---|
  | `SPEC-505` bis `SPEC-509` | Nr. 1 bis 7 (Titel: Zugang und Felder, Quell-Adapter, Connector, Testumgebung, Kreislauf) | Verifikation §3, erste Zeile |
  | `SPEC-358`, `SPEC-225` Nr. 8, `SPEC-452` | Nr. 3 und 5 (Port der Quelle mit `defect`, Ausnahme des Lebenszyklus, Abbildung) | Verifikation §3, zweite Zeile |
  | `SPEC-450` Nr. 1 bis 3 | Konsequenz: `writtenFields` (Typ Nr. 1, Bedeutung Nr. 3), `runDate` (Nr. 2) | Review, F-8 |
  | `SPEC-359` Nr. 8 | Konsequenz: Quelle mit dem `runDate` des Laufs | Review und Verifikation |
  | `SPEC-125` i) (4) | Nr. 5: Konten des Ziels hindern das Löschen nicht | Review und Verifikation |
  | `SPEC-137` Nr. 10, Zeile SuccessFactors | Nr. 4 (allein ändern); „zuordnen“ trägt [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a), nicht die ADR | §3, zweite Runde; Review F-2 |
  | `SPEC-451` Nr. 4 | Nr. 5: Ausnahmen hängen am `targetType` des Paars | Review und Verifikation |
  | `SPEC-212`, Zeile SuccessFactors | Nr. 2 und Konsequenz: Bindung des OAuth-Clients, Ansichtsrecht | §3, dritte Runde |
  | `ARC-113`, `ARC-114` | Nr. 1 und Nr. 5 (Quell-Adapter, Connector) | Review; die Sicht nennt keine ADR |

  Nicht aufgenommen, je mit Grund in §3 und gegen den Text gelesen (Verifikation §3): `SPEC-231`, `SPEC-138`,
  `SPEC-453`, `SPEC-121`, `SPEC-365`, `SPEC-363`, `SPEC-239`, `SPEC-359` Nr. 7 a). **Lesung des Planners über weitere
  Begriffe der ADR** (`fieldKeys`, `runDate`, `writtenFields`, `SourceRequest`, `hiringNotCompleted`, `targetType`,
  `isPrimary`, `upsert`, `Kreislauf` in `spec/specification.md`): zusätzliche Treffer sind `SPEC-120` (Fehlercode, nennt
  `targetType` allgemein), `SPEC-255` und `SPEC-440` (`targetTypeId`, anderer Gegenstand), `SPEC-501` (der Port der
  LDAP-Verweise), `SPEC-500` (Vertragsfall, in §3 genannt) und `SPEC-408` Nr. 5 a). Die letzte steht in keiner Liste
  des Plans: „bei `MAPPING` auch der Kreislauf nach `SPEC-509`; `APPROVE` prüft ihn erneut“ ist ein Verweis auf
  `SPEC-509` (Nr. 6) mit eigener Stelle in der Prüfreihenfolge. Nach dem Maßstab zählt sie nicht; entschieden ist das
  nicht, der Architect entscheidet es bei der Annahme (Träger siehe Folge-Slices).
- **Annahme von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`):** Keine DoD-Zeile hängt
  an ihr (Verifikation, §1; hier nachgelesen: Zeile 1 verlangt den Text der Folgepflicht, Zeile 2 die Übereinstimmung
  des `Proposed`-Textes mit der Spezifikation). Bis zur Annahme **steht voraus**: die Folgepflicht selbst (die
  Qualifikation von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1 und 31 und
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) Nr. 2, 4, 8), die Verbindlichkeit von `Schärft:` für eine
  Suche aus der Spezifikation heraus und das Urteil von E1 über die Abschwächungen. Bis dahin ändert eine Nacharbeit
  den Wortlaut; danach gilt allein die Folge-ADR.
- **Steering-Loop-Eintrag:** **Gezählt, nicht verkörpert:** Es entsteht keine Regel und kein Sensor, deshalb steht kein
  Feld `liegt in`. (a) `BEO-ALL/abgleich-ohne-vollstaendigkeit`: ein Abgleich, dessen Suchform die Begriffe der
  Fundstelle sind, lässt eine Stelle aus, die nur andere Begriffe der ADR trägt (Review F-1; `SPEC-408` Nr. 5 a));
  mit diesem Slice zwei Belege, unter der Schwelle. (b) Klassen, die schon verkörpert sind, traten trotzdem auf:
  `kopf-des-plans-hinter-diff-und-dod` (Review F-3, Verifikation F-3; der Kopf wurde nach den Runden des Feldes
  nicht neu gegen den Diff gelesen), `bestandszahl-ohne-pruefung` (Verifikation F-2), `korrektur-erzeugt-neue-luecke`
  (Verifikation F-1 und F-2: die Einarbeitung schuf den nächsten Befund). Dass sie auftraten, obwohl die Regel im
  Kontext des Laufs stand, ist die Aussage; ob die Regeln zu schärfen sind, entscheidet diese Notiz nicht. (c) Der
  Rückführungs-Auslöser „mehr als drei fehlende Stellen“ zählte etwas, das zwei Lesarten trägt (Felder oder Umfang des
  Schnitts); keine Klasse des Registers trifft das, es ist ein Einzelfall. (d) **Benannte Spec-Lücke:** Weder der
  ADR-Index noch die Vorlage noch `modul-04-adrs.md` sagen, ob ein `Supersedes` einzelne Nummern einer ADR ablöst;
  Träger: Beleg in `BEO-ALL/folgepflicht-einer-adr-ohne-traeger`, entschieden bei der Annahme der Paket-ADRs.
  Der Index bleibt unverändert.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-120.md`, kein Zähler gesetzt:
  - `BEO-ALL/abgleich-ohne-vollstaendigkeit` (Review F-1; `SPEC-408` Nr. 5 a)): zwei Dateien, offen
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (Review F-3, Verifikation F-3)
  - `BEO-ALL/bestandszahl-ohne-pruefung` (Verifikation F-2)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (Verifikation F-1, F-2)
  - `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (die Folgepflicht der ADR selbst, die offene Frage zu `Supersedes`)
  - Keine Klasse trifft: `dod-sagt-ungebautes-zu` (kein „Benannt statt gebaut“ im Plan, keine Zeile sagt Ungebautes zu;
    Verifikation, §1), Review F-5 (Klammer), F-6, F-8 und Verifikation F-4 (Einzelfälle, INFO oder behoben).
  - **Schwelle 3:** Die vier schon verkörperten Klassen liegen über der Schwelle und stehen auf `verkörpert`; kein
    Lese-Schritt fällig. `abgleich-ohne-vollstaendigkeit` hat zwei Dateien: kein Eintrag erreicht sie
    unverkörpert.
- **Folge-Slices:** Keiner neu. Träger der offenen Punkte ist die Roadmap, Zeile `wave-006-adapter` (zusammen mit
  `slice-103` F-13), Trigger: die Annahme der ersten der drei ADRs: (1) die Folgepflicht gegenüber
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md), (2) die Lesart von `SPEC-408` Nr. 5 a). Eine Umplanung
  im Drift-Log nennt das. Nicht in diesem Slice und schon getragen: Die Zahl „Drei Stellen“ gegen vier Typen in der
  Konsequenz der ADR und `SPEC-359` Nr. 7 a) trägt `slice-103` F-13 in derselben Zeile.
- **Carveouts:** keine.
- **Validation:** n/a, der Slice ändert Text einer `Proposed`-ADR und den Plan; ein End-Nutzer-Wert entsteht nicht.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: keiner genannt, die Träger sind
  Zeilen der Roadmap und `slice-103`, die als Datei in `in-progress/` liegt. Register: Die Kennungen oben liegen als
  Verzeichnis im Register, und jedes trägt ein nicht leeres `evidence/`.
- **Risiken aus §6:** alle mit Ausgang: eines weiter offen mit Träger (E1, Roadmap-Zeile `wave-006-adapter`), zwei
  eingetreten und im Slice behandelt, die Lesart zweier Stellen weiter offen mit Träger.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` trifft den Gegenstand;
der Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
