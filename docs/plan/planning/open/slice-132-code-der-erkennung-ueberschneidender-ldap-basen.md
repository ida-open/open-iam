# Slice slice-132: Code der Erkennung überschneidender LDAP-Basen mehrerer Mandanten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** `wave-006-adapter` (mit dem LDAP-Connector; Träger der Fälle `LDAP-E2E-021` bis `LDAP-E2E-023`).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (`Proposed`).

**Berührte Spec-Stellen:**
[SPEC-501](../../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)
(Nr. 10) ·
[SPEC-357](../../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)
(Nr. 2, Nr. 5) ·
[SPEC-440](../../../../spec/specification.md#spec-440--objekt--und-relationsports) (Nr. 6, `OperatorDeclarations`)

**Verantwortlich:** —

**Autor:** Claude Code (Implementer, aus `slice-122`). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Code trägt, was `SPEC-501` Nr. 10 festlegt: Die Übernahme einer Zielbindung erkennt die Überschneidung der
Basen mit denen eines anderen Mandanten und meldet sie dem Betreiber als `WARN`; `remove` und `find` bleiben
unberührt. Die Pflichtfälle `LDAP-E2E-021` bis `LDAP-E2E-023` laufen mit dem LDAP-Connector.

**Voraussetzung vor dem Code:** Der Vergleich zweier Basen ist `TargetReferences.within` (IAM-Modul `open-iam-api`),
die übernommenen Stände aller Mandanten führt `blf-security`, das keinen Distinguished Name zerlegt und den IAM-Port
nicht kennt. Welcher Vertrag (`blf-api`, Umsetzung `open-iam-provisioning`, im Stil von `TargetRemovalParticipant`)
den Vergleich über Mandanten trägt, hat Architektur-Wirkung und braucht eine ADR; sie entsteht vor dem ersten Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — Entscheidung des Operators; die Lesarten zu
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) stehen in §1 von `slice-122`.
- Ein Verhindern des Entfernens (Abweisung, Bestätigung, Fehlerkennung) — das Lastenheft führt es in h) als Verhalten.
- Eine Änderung einer `Accepted`-ADR — [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) steht auf
  `Proposed` (`AGENTS.md` §3.5).
- Die Sicht (`spec/architecture.md`) — sie folgt der ADR zum Vertrag, nicht umgekehrt.

## 2. Definition of Done

- [ ] ADR zum Vertrag des Vergleichs über Mandanten liegt vor (Entscheidung des Operators über die Annahme).
- [ ] Der Code erkennt die Überschneidung bei der Übernahme und meldet sie nach `SPEC-501` Nr. 10 c); `remove` und
      `find` hängen nicht davon ab, und der Hinweis erreicht keinen Principal.
- [ ] `LDAP-E2E-021` bis `LDAP-E2E-023` laufen grün gegen die Testinstanz; Mutationen benannt und rot gesehen.
- [ ] `make gates` grün; die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Vertrag des Vergleichs in `blf-api` und seine Umsetzung | neu | nach der ADR |
| Übernahme der Bindungen in `blf-security` | update | Vergleich und Meldung |
| `open-iam-connector-ldap` | update | Beantwortung von `within` für den Vergleich; `remove` bleibt unberührt |

## 4. Trigger

**Start** (`open` → `next`): `wave-006-adapter` beginnt mit dem LDAP-Connector, und die ADR zum Vertrag ist angenommen.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die bestehenden E2E-Targets sind grün.

## 6. Risiken und offene Punkte

- Der Name der Gegenstelle als Maß für „dasselbe Verzeichnis“ erkennt Alias und Lastverteiler nicht (`SPEC-501` Nr. 10
  f)) — **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
