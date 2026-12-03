# Slice slice-122: Erkennung überschneidender LDAP-Basen mehrerer Mandanten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (`Proposed`; Trigger und Grenze in der Zeile
zu `THR-060` der hingenommenen Bedrohungen).

**Berührte Spec-Stellen:**
[SPEC-501](../../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen) ·
[SPEC-357](../../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) ·
[SPEC-156](../../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele)

**Verantwortlich:** w1 (Zweig slice-122)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das System erkennt, wenn die Basen der Verweisfunktionen zweier Bindungen verschiedener Mandanten dasselbe
Verzeichnis überschneiden, und meldet es, bevor ein Principal des einen Mandanten `memberUid`-Verweise des anderen
entfernen kann. Das ist die Minderung der Grenze „gemeinsame LDAP-Gruppe zweier Mandanten“ (`THR-060`), die
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) heute **akzeptiert**, mit dem Trigger „ein
Betreiber nutzt ein Verzeichnis für mehrere Mandanten, oder die Erkennung überschneidender Festlegungen wird billig“.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Verschärfung des Lastenhefts — Entscheidung des Operators:
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
  bleibt, wie es ist; die Grenze ist eine Grenze der Lösung, keine Zusage.
- Eine Änderung einer `Accepted`-ADR — [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) steht auf
  `Proposed`; ihre Annahme ist nicht Gegenstand dieses Slice, und ein eingetretener Trigger nach Annahme führt zur
  Folge-ADR mit `Supersedes` (`AGENTS.md` §3.5).
- Verweise nach Namen bei anderen Zielfamilien — die Grenze ist die des LDAP-Verweises (`memberUid` trägt keinen
  Mandanten); andere Familien haben keine gemeinsame Gruppe über Mandanten.

## 2. Definition of Done

- [ ] Die Festlegung der Erkennung (was als Überschneidung zweier Basen gilt, wie der Connector es beantwortet, welche
      Meldung entsteht) steht in der Spezifikation; Rolle Architect.
- [ ] Der Code erkennt eine Überschneidung bei der Bindung und weist den Entfernen-Aufruf mit einer eindeutigen
      Fehlerkennung ab, bis der Betreiber sie ausdrücklich bestätigt.
- [ ] Pflichtfälle: Überschneidung erkannt, getrennte Basen unberührt, Bestätigung des Betreibers.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Verweisfunktionen, Bindung, Bedrohungsregister) | update | Festlegung der Erkennung; Zeile `THR-060` nennt die Minderung |
| LDAP-Connector und Bindung der Verweisfunktionen | update | Erkennung bei der Bindung, Abweisung des Entfernens |
| Pflichtfälle der LDAP-Integrations-E2E | update | drei Fälle der DoD |
| `docs/reviews/<datum>-slice-122-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

## 4. Trigger

**Start** (`open` → `next`): Der Trigger von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) ist
eingetreten (ein Betreiber nutzt ein Verzeichnis für mehrere Mandanten, oder die Erkennung überschneidender
Festlegungen wird billig) **oder** der Operator entscheidet den Beginn.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Erkennung braucht einen Vergleich der Bindungen über Mandanten, den kein
  Port heute trägt — dann ein eigener Slice für den Port.
- `in-progress` → `open` (blockiert): [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) wird
  abgelöst, bevor der Slice endet.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Die Erkennung meldet Überschneidungen, die der Betreiber bewusst will (gemeinsame Gruppe) — **Ausgang:** bei
  Closure; die ausdrückliche Bestätigung der DoD ist der Weg.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
