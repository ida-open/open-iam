# Slice slice-354: Entziehende Prozessbefehle mit unbekannten Urhebern begrenzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet); er startet am Trigger in §4, auch wenn der
erste Erzeuger in einer anderen Welle liegt.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** SPEC-402 Nr. 8 · SPEC-388 Nr. 1 b) (2) · SPEC-309 Nr. 5 · SPEC-304 (`RCG-CT-02`) ·
SPEC-399 (`POL-E2E-057` (a), (b) und (d))

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein `END_ASSIGNMENT` mit `unknown` unterbleibt bei einer Rolle mit einem Berechtigungsnamen, den ein Verbot
nennt (SPEC-402 Nr. 8, [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)); `DELETE_RELATION`
steht im selben Satz und wird mitgeprüft.

Die Festlegung steht in der Spezifikation: die Antwort des Guards bei `PROCESSING` mit `unknown` in SPEC-388 Nr. 1 b)
(2); Fehlercode, Verhalten ohne aktives Modell und mit eigener Policy in SPEC-402 Nr. 8. Der Entscheidungsvermerk des
Architects zu F-2 in [slice-300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) §3 ist damit
erledigt.

**Bindung:** Der erste Erzeuger eines `CauseSet` mit `unknown` landet nicht vor diesem Slice. Bis dahin ist das Beenden
mit `unknown` ein akzeptiertes Negativ: Kein Hauptquelltext bildet heute ein `CauseSet` mit `unknown`, der Kern reicht
es nur weiter, und ein Audit `CAUSES_UNKNOWN` schreibt niemand.

**Stand 2026-12-22:** Die Bindung ist nicht eingehalten.
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegt in `done/` und erzeugt beim
erneuten Anwenden einer Löschung nach einem Restore Einträge mit `unknown` (`ArchivedObjectDeletion`). Die
Start-Bedingung in §4 ist damit eingetreten, und das akzeptierte Negativ gilt nicht mehr. Die Neuberechnung mit
unbekannten Urhebern trägt
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md). Er führt
auch
`unknown` in `RightsChange` ein; dieser Slice nutzt die Angabe und ändert den Vertrag nicht noch einmal.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die zweite Bedingung von SPEC-402 Nr. 8 (neuer Bedarf an Konto oder Zuordnung nach SPEC-404) — sie hängt an
  `DerivedEffectGuard`, den die Referenzkomposition nicht bindet; Träger ist
  [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) mit `POL-E2E-057` (c).
- Die Erzeuger von `unknown` selbst (Fristende, `autoRevoke`, Löschen, Entzug im Ziel) — sie baut `wave-005-iam`;
  dieser Slice begrenzt nur, was ein Prozess mit `unknown` darf.
- Die Person der Identität beim Stand des Auslösens —
  [slice-355](slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `END_ASSIGNMENT` mit `unknown`: Trägt die Rolle einen von einem Verbot genannten Namen, endet die Instanz ohne
      Wirkung in `FAILED` mit `CAUSES_MISSING`; ohne solchen Namen wirkt das Beenden. Fall und Gegenfall in
      `make test` und in `make e2e-embedded`.
- [ ] `DELETE_RELATION` mit `unknown` folgt derselben Bedingung für eine Relationsart in einem Weg, den ein Verbot
      nennt, mit Fall und Gegenfall.
- [ ] `RCG-CT-02` besteht gegen das Double und gegen `ModelRightsChangeGuard`; `POL-E2E-057` (a), (b) und (d) laufen
      in `make e2e-embedded`, auch mit eigener Policy. Jede dort genannte Gegenprobe wird rot.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` SPEC-388 Nr. 1, SPEC-402 Nr. 8 | read | Festlegung steht |
| `blf-api` `RightsChange` | read | Die Angabe `unknown` bringt slice-582 |
| `blf-policy` `ModelRightsChangeGuard` | update | Verbotsbedingung bei `unknown` |
| `open-iam-access` `AssignmentGate`, Weg von `DELETE_RELATION` | update | Übergabe von `unknown` an den Guard |
| `blf/testing/blf-testing/` (`RightsChangeGuardContract.kt`, `MemoryRightsGuard.kt`, Katalog), `tools/repo/ports/module.tsv` | update | Pflichtfall `RCG-CT-02`, je Gegenprobe ein Defekt |
| `AssignmentGateTest`, PostgreSQL-Durchstich | update | Fall und Gegenfall je Befehl |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md)
liegt in `done/`; dieser Slice folgt unmittelbar, weil slice-315 `unknown` bereits erzeugt. Davor trägt §3 Matrix und
Satztabelle.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `DELETE_RELATION` braucht eine eigene Lesesicht der Wege
  eines Verbots; dann trägt ein eigener Slice Liefer-Punkt 2.
- `in-progress` → `open` (blockiert): Die Änderung des Guard-Vertrags verlangt eine ADR, die eine `Accepted`-ADR
  ablöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Spezifikation und Code nennen denselben Vertrag, die Fälle sind belegt, `make gates` und die bestehenden E2E-Targets
nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) sind grün, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Erzeuger von `unknown` landet vor diesem Slice; dann beendet ein Prozess eine Rolle, deren Wegfall ein Verbot
  aufhebt.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation, den
Port des Guards und die Zuweisungsschranke.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.
