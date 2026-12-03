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

- [x] Die Festlegung der Erkennung (was als Überschneidung zweier Basen gilt, welche Meldung entsteht) steht in der
      Spezifikation; Rolle Architect.
- [x] Die Spezifikation legt fest, dass die Übernahme eine Überschneidung erkennt und als `WARN` je betroffener
      Bindung meldet; `remove` und `find` bleiben unberührt, keine Fehlerkennung. Den Code gibt es
      nicht: Der LDAP-Connector und die Bindung der Verweisfunktionen sind noch nicht gebaut (Bau: `wave-006-adapter`);
      Träger des Codes: [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md).
- [ ] Pflichtfälle der Spezifikation: Überschneidung erkannt (`LDAP-E2E-021`), getrennte Basen und Alias-Grenze
      (`LDAP-E2E-022`), Randformen der Erkennung (`LDAP-E2E-023`), je mit herstellbarem Aufbau ohne zweite Testinstanz;
      sie laufen mit dem Code (`slice-132`). *Benannt statt gebaut, Träger slice-132: Die Fälle sind festgelegt, kein
      Lauf hat sie gesehen. Die Verifikation bestätigte `-021` und `-022` und fand `-023` widersprüchlich (V-1);
      `846b8bbd` fasst es neu, und diese Fassung hat allein der Architect gelesen (§7).*
- [x] `make gates` grün (Exit 0 im Arbeitsbaum der Closure, ohne Pipe gelesen).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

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

**Benannt statt gebaut:** Code der Erkennung (Hinweis) (kein LDAP-Connector, keine Bindung der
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
  Überschneidung wieder — **Ausgang:** weiter offen, Träger
  [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md). Die Spezifikation meldet ein
  bestehendes Paar nicht erneut und ein früher überschnittenes Paar neu (`SPEC-501` Nr. 10 c), `LDAP-E2E-023` (8) und
  (9)); wie oft ein Betreiber es erlebt, zeigt erst der Lauf mit dem Code. Er verhindert nichts, eine Abweisung wäre
  ein Change Request.
- Die Lesart zu [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c)
  (Vergleich über Betreiberdaten der Installation, kein Principal sieht den Hinweis) ist nicht vom Operator bestätigt —
  **Ausgang:** weiter offen, Träger Operator-Entscheidung; verwirft er sie, entfällt der Vergleich über Mandanten, und
  `SPEC-501` Nr. 10 geht auf die Grenze zurück. `slice-132` nennt die Lesart in §1 und startet nicht davor.
- [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), letzter Satz: Die
  Spezifikation liest ihn als Verhalten ohne Abweisungsgrund (ein berechtigter Principal entfernt auch Verweise anderer
  Mandanten) — **Ausgang:** weiter offen, Träger Operator-Entscheidung; ein Verhindern bräuchte einen Change Request
  am Lastenheft mit Version-Bump.
- Die DoD-Zeile zum Code verlangte, was nicht baubar ist (kein Code des LDAP-Ziels): auf die Spezifikation
  eingeschränkt — **Ausgang:** eingetreten, Folge-Slice
  [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md).
- `THR-060` (gemeinsame LDAP-Gruppe zweier Mandanten): **Ausgang** nach Modul 4: gemindert durch
  [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md), bis dahin akzeptiert nach
  [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (`Proposed`) — gilt erst mit deren Annahme;
  keine DoD-Zeile dieses Slice hängt daran.
- Die Einarbeitung der Funde erzeugt eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:**
  eingetreten (Verifikation V-1, `LDAP-E2E-023`), im Slice mit `846b8bbd` behoben; die Fassung ist nicht
  von einem zweiten Leser gelesen.
- Zweitleser fehlen für `c03d1560`, `691c682a`, `6234d151` und `846b8bbd` (Verifikation V-3) — **Ausgang:** weiter
  offen; die Anfrage an eine andere Maschine geht über den NATS-Kanal des Operators, ein Träger mit Kennung besteht
  nicht (§7).

## 7. Closure-Notiz

**Vorbehalt:** Bau, Review, Verifikation und diese Closure liefen als Läufe derselben Maschine (w1) in getrennten
Kontexten; kein unabhängiger Mensch hat gebaut, gelesen oder geprüft. **Review und Verifikation = gleiche Maschine,
anderer Kontext** ([Review](../../../reviews/2026-12-03-slice-122.md),
[Verifikation](../../../reviews/2026-12-03-slice-122-verifikation.md)); ein blinder Fleck des gemeinsamen Modells kann
allen Läufen entgehen. **Die Nacharbeit hat keinen zweiten Leser einer anderen Maschine:** `c03d1560` (Spezifikation),
`691c682a` (Anwenderdoku) und `6234d151` (Plan, `slice-132`) las allein die Verifikation, die kein Review ist.
`846b8bbd` (Spezifikation: `LDAP-E2E-021` bis `-023` je Teilfall mit eigenem Paar, Festlegung zur Zählung in `SPEC-501`
Nr. 10 c)) behebt V-1 und V-2 und **hat nur der Architect gelesen**; weder Verifikation noch ein anderer Kontext
prüfte sie. Die Closure hat die Rechnung von `-023` (1) bis (9) gegen Nr. 10 b) und c) einmal nachgelesen und stimmig
gefunden; das ist kein Review. Die Haken der DoD tragen den Stand der Verifikation (`5c58ddc1`); Zeile 3 bleibt offen.

- **Gegenstand:** Spezifikation (`SPEC-501` Nr. 10, `SPEC-357`, `SPEC-152` mit `LDAP-E2E-021` bis `-023`),
  Anwenderdoku, Plan und Träger sind geliefert; der Slice liegt in `done/` mit **einer offenen DoD-Zeile** (3, Läufe
  der Pflichtfälle). *Benannt statt gebaut:* Es gibt keinen LDAP-Connector und keine Bindung der Verweisfunktionen im
  Repo; Träger der Zeile ist [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md)
  (`wave-006-adapter`), das auch die ADR zum Vertrag des Vergleichs über Mandanten vor dem ersten Code verlangt.
- **Ergebnis:** Die Erkennung ist ein Hinweis: `WARN` je betroffener Bindung bei der Übernahme, keine Abweisung von
  `remove` oder `find`, keine Fehlerkennung, kein Hinweis an einen Principal. Review: 0 HIGH, 6 MEDIUM, 3 LOW, 4 INFO;
  Verifikation: 1 HIGH (V-1), 2 LOW, 3 INFO. Das Lastenheft, `spec/architecture.md` und jede ADR sind unberührt.
  Durchstiche entfallen ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), nur
  Markdown). `make gates` und `make docs-check-host` fuhr die Closure im eigenen Arbeitsbaum.
- **Was hat funktioniert:** Das Review las gegen den Wortlaut des Lastenhefts und fand, dass die erste Fassung
  (Abweisung bis zur Bestätigung) dort keinen Grund hat; die Rücknahme auf den Hinweis hielt das Lastenheft unberührt.
  Die Verifikation rechnete die Pflichtfälle einzeln nach und fand V-1, den das Review nicht sehen konnte, weil der Text
  erst nach ihm entstand.
- **Was ging anders als geplant:**
  - Die erste Fassung der Spezifikation traf eine Entscheidung gegen den Wortlaut von
    [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) (Abweisung) und nannte die
    Lesarten nicht (Review F-1 bis F-3); sie ist zurückgenommen, die Lesarten stehen in §1.
  - Die Einarbeitung von F-5 und F-6 erzeugte V-1: `LDAP-E2E-023` teilte Konto-Basis und Namen der Gegenstelle über
    alle Mandanten, die Bindungen überschnitten sich untereinander, und das Orakel folgte nicht aus Nr. 10 b). Der
    Aufbau war damit, wie in `slice-090`, `slice-092` und `slice-103`, nicht so herstellbar, wie das Orakel ihn zählte.
  - V-4 (Historie nennt `REFERENCE_SCOPE_OVERLAP` der ersten Fassung): **kein Befund**, ein Protokoll wird nicht
    rückwirkend geändert. V-5 steht als `THR-060` in §6, V-6 ist begründet (keine Fehlerkennung, kein Sicherheitsfall).
- **Ausgang je Befund:**
  - Review F-1 bis F-3: Lesarten benannt (§1, §6); die Fragen an den Operator stehen **weiter offen**, Träger
    Operator-Entscheidung. F-4 sowie F-5 bis F-9: eingearbeitet (die Verifikation las F-1 bis F-9 stichprobenhaft).
  - F-10 (Port des Vergleichs): geführt, Träger `slice-132`, erste DoD-Zeile. F-11 (Mandantenzustand): `SPEC-501` Nr. 10
    b) nennt, welche Stände nicht eingehen (Löschlauf, `RestoreNotice`); ein gesperrter Mandant ist nicht genannt, sein
    Stand geht ein. Kein Bericht hat diese Lesart gegen die Absicht gelesen; Träger: `slice-132`, das den Vergleich
    vor dem Code liest. F-12 (Bestätigung gilt je Basis): INFO, die Betreiberanleitung nennt es.
  - V-1, V-2: behoben mit `846b8bbd`, nur vom Architect gelesen. V-3: **weiter offen** (Zweitleser, siehe Vorbehalt).
- **Offen für den Operator (Lesart-Fragen, nicht entschieden):**
  1. [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c): Ist der
     Vergleich der Bindungen über Mandanten eine Auswertung über Betreiberdaten der Installation (Ausnahme a)), und
     bleibt der Hinweis ohne Principal als Empfänger? Lesart 1 ist die der Spezifikation; Lesart 2 (die Bindung gehört
     „genau einem Mandanten“, c) verbietet den Vergleich) ließe den Vergleich entfallen.
  2. [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), letzter Satz: Das Entfernen
     fremder Verweise ist Verhalten ohne Abweisungsgrund; Verhindern bräuchte einen Change Request am Lastenheft.
  Träger beider: Operator-Entscheidung. Kein Haken der DoD verlangt die Antwort; entscheidet er anders, sind
  `SPEC-501` Nr. 10, Anwenderdoku und `slice-132` nachzuziehen.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Eine Festlegung in der Spezifikation,
  die ein Verhalten des Lastenhefts bindet oder abweist (hier das Entfernen in h)), wird gegen den Wortlaut gelesen,
  bevor sie im Plan steht; die erste Fassung traf die Entscheidung gegen ihn, und erst das Review korrigierte sie. Die
  Regel steht schon (`implement-slice.md` Schritt 18, „seit slice-091“); sie trug nicht, weil die Benennung der Lesart
  im Plan fehlte, und dieser Lauf zählt einen weiteren Beleg dazu
  (`BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`). **Zweite Lehre, gezählt:** Ein Pflichtfall, dessen Aufbau
  Mandanten oder Bindungen teilt, wird je Teilfall mit einem eigenen Paar gebaut und gegen die Festlegung gezählt, bevor
  der Aufbau zählt (`LDAP-E2E-022`, `-023`, V-1); die Klasse „Aufbau nicht herstellbar“ trägt
  `BEO-ALL/zusage-ohne-prueffall` weiter. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
  **Benannte Spec-Lücke:** Der Vertrag des Vergleichs über Mandanten (Port) fehlt (Review F-10), Träger `slice-132`;
  die zwei Lesart-Fragen stehen oben.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-122.md`, kein Zähler gesetzt:
  - `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut` (Review F-1 bis F-3)
  - `BEO-ALL/zusage-ohne-prueffall` (F-5, F-6; Aufbau nicht herstellbar, V-1; eine neue Klasse legt diese Closure nicht
    an, die vorhandene trifft wie in `slice-103`)
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (V-1, V-3)
  - `BEO-ALL/spec-commit-nach-dem-review` (`c03d1560`, `846b8bbd`; `691c682a`, `6234d151` als Begleiter)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-9, V-2)
  - `BEO-ALL/zugesagte-handlung-ohne-port` (F-10)
  Nicht angefallen: `dod-sagt-ungebautes-zu` (die Zeile zum Code war vor der Closure auf die Spezifikation
  eingeschränkt, §6), `tragende-stelle-ohne-fall` (kein Code). F-4 (ADR-Wortlaut hinter der Spezifikation), F-7 und F-8
  (Satzbezug, Zählung im Orakel) haben keine Klasse im Register und treten einmal auf; es wird keine neue angelegt.
  F-3 (Überschrift „Kein Hinweis auf den anderen“) zählt nicht zu `kommentar-beschreibt-nicht-den-code`: Gegenstand ist
  ein Satz der Spezifikation, kein Kommentar im Code.
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice:
  [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md) liegt in `open/`; (c) Register: die
  sechs Verzeichnisse oben, jedes mit `evidence/slice-122.md`.
- **Folge-Slices:** [slice-132](../open/slice-132-code-der-erkennung-ueberschneidender-ldap-basen.md) (Code, ADR zum
  Vertrag, Läufe von `LDAP-E2E-021` bis `-023`). **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig,
  interne Spezifikation ohne End-Nutzer-Wert.
- **Risiken aus §6:**
  1. Hinweis bei bewusst gewollter Überschneidung: **weiter offen**, Träger `slice-132`.
  2. Lesart [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und c):
     **weiter offen**, Träger Operator-Entscheidung.
  3. Lesart [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), letzter Satz:
     **weiter offen**, Träger Operator-Entscheidung.
  4. DoD-Zeile zum Code: **eingetreten**, Folge-Slice `slice-132`.
  5. `THR-060`: **gemindert durch `slice-132`, bis dahin akzeptiert nach
     [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) (`Proposed`)**; gilt erst mit der Annahme.
  6. Neue Lücke durch die Einarbeitung: **eingetreten** (V-1), mit `846b8bbd` behoben, ungelesen außer vom Architect.
  7. Zweitleser fehlen: **weiter offen**; Anfrage über NATS, kein Träger mit Kennung.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
