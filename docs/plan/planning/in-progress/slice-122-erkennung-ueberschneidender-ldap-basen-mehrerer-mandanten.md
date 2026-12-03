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
[SPEC-113](../../../../spec/specification.md#spec-113--stride-risikoregister) (Zeile `THR-060`) ·
[SPEC-129](../../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes) ·
[SPEC-368](../../../../spec/specification.md#spec-368--fehlercodes-zu-quellen-bestandsaufnahme-und-betreiberbindung) ·
[SPEC-152](../../../../spec/specification.md#spec-152--ldap-integrations-e2e-szenarien) ·
[SPEC-057](../../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-83`) ·
Anwenderdoku `docs/user/ziele-und-quellen.md` (Verweise entfernen)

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
- [ ] Die Spezifikation legt fest, dass die Übernahme eine Überschneidung erkennt und `remove` mit einer eindeutigen
      Fehlerkennung (`REFERENCE_SCOPE_OVERLAP`) abweist, bis der Betreiber sie ausdrücklich bestätigt. Den Code gibt es
      nicht: Der LDAP-Connector und die Bindung der Verweisfunktionen sind noch nicht gebaut (Bau: `wave-006-adapter`);
      Träger des Codes: [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md).
- [ ] Pflichtfälle der Spezifikation: Überschneidung erkannt (`LDAP-E2E-021`), getrennte Basen unberührt
      (`LDAP-E2E-022`), Bestätigung des Betreibers (`LDAP-E2E-023`), je mit herstellbarem Aufbau; sie laufen mit dem
      Code (`slice-132`).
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
| `spec/specification.md` (`SPEC-501` Nr. 4, 9, 10; `SPEC-357` Nr. 2, 5; `SPEC-129`; `SPEC-368`; `SPEC-113`; `SEC-83`) | update | Festlegung der Erkennung; Zeile `THR-060` nennt die Minderung |
| `spec/specification.md` (`SPEC-152`: `LDAP-E2E-021` bis `LDAP-E2E-023`; Historie) | update | drei Pflichtfälle der DoD, herstellbarer Aufbau |
| `docs/user/ziele-und-quellen.md` | update | Absatz zu Überschneidungen, Bestätigung, Fehlerbild |
| `docs/plan/planning/in-progress/roadmap.md` (`wave-006-adapter`, Drift-Log) | update | Träger der Fälle und des Codes |
| `docs/plan/planning/open/slice-132-….md` | neu | Träger des Codes und der ADR zum Vertrag des Vergleichs über Mandanten |
| `docs/reviews/<datum>-slice-122-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

**Benannt statt gebaut:** Code der Erkennung und der Abweisung (kein LDAP-Connector, keine Bindung der
Verweisfunktionen im Repo) — Träger [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md);
Sätze in `spec/architecture.md` zum Vergleich über Mandanten — sie folgen der ADR, die `slice-132` vorab verlangt.

**Gelesen wurden** (nicht geändert): [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)
(alle Buchstaben und Kriterien),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (a) bis f), Kriterien,
Out-of-Scope), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (Option A zur Grenze, Zeile `THR-060`, Trigger),
`SPEC-453` Nr. 3, `SPEC-440` Nr. 6 (`OperatorDeclarations`), `SPEC-156`,
`SPEC-204`; `spec/architecture.md` `ARC-112` (nicht geändert:
Die Sicht nennt keinen Vergleich über Mandanten).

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
- Die DoD-Zeile zum Code verlangte, was nicht baubar ist (kein Code des LDAP-Ziels): auf die Spezifikation
  eingeschränkt, Träger [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md) — **Ausgang:**
  bei Closure.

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
