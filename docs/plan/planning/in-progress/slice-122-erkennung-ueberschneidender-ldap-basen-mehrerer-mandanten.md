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
Verzeichnis überschneiden, und weist den Betreiber bei der Übergabe darauf hin (Logeintrag `WARN`). Es verhindert
nichts: `remove` und `find` bleiben unberührt. Das ist eine Minderung der Grenze „gemeinsame LDAP-Gruppe zweier
Mandanten“ (`THR-060`), die [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) heute
**akzeptiert**, mit dem Trigger „ein Betreiber nutzt ein Verzeichnis für mehrere Mandanten, oder die Erkennung
überschneidender Festlegungen wird billig“: Ausgang offen → gemindert, getragen von slice-132.

**Lesarten des Lastenhefts** (Entscheidung des Architects, Review F-1 bis F-3):

- [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), letzter Satz: nach dem
  Wortlaut. Das Lastenheft sagt, dass ein berechtigter Principal auch Verweise anderer Mandanten findet und entfernt;
  das Entfernen wird wegen einer Überschneidung nicht abgewiesen. Eine Abweisung mit Bestätigung (erste Fassung der
  Spezifikation) gilt nicht; das Lastenheft sticht.
- [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c), „keine
  mandantenübergreifende Auswertung“: Der Vergleich läuft über Betreiberdaten der Installation (die Bindungen,
  Ausnahme nach a)), nicht über Daten eines Mandanten, und wird keinem Principal ausgegeben. Das ist eine Lesart der
  Spezifikation (`SPEC-501` Nr. 10 a)); der Operator ist gefragt und bestätigt oder verwirft sie.
- [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation): Der Hinweis erreicht keinen Principal
  (kein Code, keine Antwort, kein Audit eines Mandanten); damit entsteht kein Existenz-Bit über einen anderen Mandanten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Verschärfung des Lastenhefts — Entscheidung des Operators:
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
  bleibt, wie es ist; die Grenze ist eine Grenze der Lösung, keine Zusage.
- Das Verhindern des Entfernens über die Grenze eines Mandanten (Abweisung, Bestätigung, Fehlerkennung): Das
  Lastenheft führt das Entfernen in h) als Verhalten; ein Verhindern bräuchte einen Change Request.
- Eine Änderung einer `Accepted`-ADR — [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) steht auf
  `Proposed`; ihre Annahme ist nicht Gegenstand dieses Slice, und ein eingetretener Trigger nach Annahme führt zur
  Folge-ADR mit `Supersedes` (`AGENTS.md` §3.5).
- Verweise nach Namen bei anderen Zielfamilien — die Grenze ist die des LDAP-Verweises (`memberUid` trägt keinen
  Mandanten); andere Familien haben keine gemeinsame Gruppe über Mandanten.

## 2. Definition of Done

- [ ] Die Festlegung der Erkennung (was als Überschneidung zweier Basen gilt, welche Meldung entsteht) steht in der
      Spezifikation; Rolle Architect.
- [ ] Die Spezifikation legt fest, dass die Übernahme eine Überschneidung erkennt und als `WARN` je betroffener
      Bindung meldet; `remove` und `find` bleiben unberührt, keine Fehlerkennung. Den Code gibt es
      nicht: Der LDAP-Connector und die Bindung der Verweisfunktionen sind noch nicht gebaut (Bau: `wave-006-adapter`);
      Träger des Codes: [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md).
- [ ] Pflichtfälle der Spezifikation: Überschneidung erkannt (`LDAP-E2E-021`), getrennte Basen und Alias-Grenze
      (`LDAP-E2E-022`), Randformen der Erkennung (`LDAP-E2E-023`), je mit herstellbarem Aufbau ohne zweite Testinstanz;
      sie laufen mit dem Code (`slice-132`).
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
| `spec/specification.md` (`SPEC-501` Nr. 9, 10; `SPEC-357` Nr. 2, 5; `SPEC-113`) | update | Festlegung des Hinweises; die Vertragsfälle rücken von Nr. 10 auf Nr. 11 (Verweise darauf bestanden nicht); Zeile `THR-060` nennt die Minderung; `SPEC-129`, `SPEC-368` und `SEC-83` tragen nichts dazu, weil keine Fehlerkennung entsteht |
| `spec/specification.md` (`SPEC-152`: `LDAP-E2E-021` bis `LDAP-E2E-023`; Historie) | update | drei Pflichtfälle der DoD, herstellbarer Aufbau, Randformen je mit Fall |
| `docs/user/ziele-und-quellen.md` | update | Absatz zu Überschneidungen: Hinweis, keine Abweisung |
| [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) | unberührt | Ihr Satz „Überschneidungen erkennt das System nicht“ gilt für das Verhindern, das bleibt akzeptiert; der Hinweis ist die Minderung nach Modul 4 (offen → gemindert durch slice-132). Ob der Vertrag des Vergleichs über Mandanten eine Folge-ADR braucht, entscheidet der ADR-Vorschlag von slice-132 |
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

- `in-progress` → `next` (zu groß): Der Vergleich der Bindungen über Mandanten braucht einen Port, den keine
  Spezifikation heute festlegt — den Port und den Code trägt
  [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md); ein weiterer Slice entsteht nicht.
- `in-progress` → `open` (blockiert): [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) wird
  abgelöst, bevor der Slice endet.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün.

## 6. Risiken und offene Punkte

- Der Hinweis meldet Überschneidungen, die der Betreiber bewusst will (gemeinsame Gruppe), bei jeder neuen
  Überschneidung wieder — **Ausgang:** bei Closure; er verhindert nichts, eine Abweisung wäre ein Change Request.
- Die Lesart zu [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c)
  (Vergleich über Betreiberdaten) ist nicht vom Operator bestätigt — **Ausgang:** weiter offen bis zu seiner Antwort;
  verwirft er sie, entfällt der Vergleich über Mandanten, und `SPEC-501` Nr. 10 geht auf die Grenze zurück.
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
