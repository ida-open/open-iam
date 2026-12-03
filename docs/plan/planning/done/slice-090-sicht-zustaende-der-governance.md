# Slice slice-090-sicht-zustaende-der-governance: Zustände der Governance in der Sicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte).

**Berührte Spec-Stellen:** `SPEC-309` Nr. 2 · `SPEC-424` · `SPEC-311` · `SPEC-312` · `SPEC-412` · `SPEC-310` Nr. 2 ·
`ARC-076` · `ARC-077` · `ARC-078` · `ARC-079` · `ARC-109` · `ARC-111` · `SPEC-309` Nr. 1 b) und c), Nr. 5 und Nr. 6 ·
`SPEC-315` Nr. 3 bis Nr. 6 · `SPEC-311` Nr. 4 c) und e), Nr. 6 · `SPEC-312` Nr. 2 b), Nr. 3, Nr. 4, Nr. 5, Nr. 7 und
Nr. 8 c) · `SPEC-412` Nr. 3 c), Nr. 4 und Nr. 5 · `SPEC-424` Nr. 1, Nr. 4 und Nr. 6 · `SPEC-125` h) · `SPEC-401` ·
`SPEC-317` (`GOV-E2E-008`, `GOV-E2E-010`, `GOV-E2E-026`)

**Verantwortlich:** w1 (Zweig slice-090).

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustände der Governance: Zuweisung und Zugriff, Ausnahme von der Funktionstrennung,
Kampagne und Position der Rezertifizierung und Vertretung; das Zustandsdiagramm der Zugriffsanfrage trägt auch die
Kante, die `SPEC-310` Nr. 2 für den Entfall einer Zustimmung aus `REQUESTED` festlegt.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke; die Sicht führt für diesen Gegenstand kein Diagramm. Das Zustandsdiagramm der Zugriffsanfrage deckt die Kante
`APPROVAL_LAPSED` aus `REQUESTED` nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein Diagramm, das etwas zeichnet, was die Spezifikation nicht sagt — die Sicht ist abgeleitet. Eine Lücke der
  Spezifikation, die beim Zeichnen auffällt, schließt der Slice in `spec/specification.md` (Regel „Lücke in der
  Spezifikation schließen“, nicht Gegenstand der Sicht); sie steht in §3 als Lücke, nicht im Diagramm.
- Die Verlinkung der `SPEC-*`- und `ARC-*`-Nennungen — Gegenstand von `slice-077-sicht-verlinkung-der-kennungen`; die
  Prosa unter den neuen Diagrammen folgt der dort gesetzten Form.
- Zustandsmaschinen und Abläufe, die dieser Slice nicht nennt — sie stehen im Abgleich von
  `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` und tragen je einen eigenen Slice.
- Inhaltliche Änderungen an der Sicht über die Diagramme dieses Slice hinaus — anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] **Zuweisung und Zugriff.** Zustandsdiagramme der Zuweisung (`ARC-076`, `SPEC-309` Nr. 2) und des Zugriffs
  (`ARC-109`, `SPEC-424`) mit `SCHEDULED`, `ACTIVE` und `ENDED`.
- [x] **Ausnahme, Kampagne, Vertretung.** Zustandsdiagramme der Ausnahme (`ARC-078`, `SPEC-311`), der Kampagne und
  ihrer Positionen (`ARC-079`, `SPEC-312`) und der Vertretung (`ARC-111`, `SPEC-412`).
- [x] **Anfrage.** Das Zustandsdiagramm der Zugriffsanfrage (`ARC-077`) trägt die Kante `APPROVAL_LAPSED` aus
  `REQUESTED`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update in `docs/user/` — nicht anwendbar, Begründung in §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/architecture.md` | update | Zustandsdiagramme der Governance samt Verweisen auf die Abschnitte |
| `spec/specification.md` | update | vier Lücken der Zustände geschlossen (Anfangszustände, anderweitig beendete Position), in drei Spec-Commits außerhalb der DoD; Lücken unten |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

**Stand der Umsetzung:** Die sechs Diagramme stehen in `spec/architecture.md`, je im Abschnitt ihrer Komponente:
Zuweisung, Ausnahme, Kampagne und Position in Governance (nach dem Diagramm der Rolle, vor dem Ablauf der
Zugriffsanfrage), Zugriff und Vertretung in Zugriffsangebote, Bestellkatalog und Vertretung (nach dem Diagramm des
Angebots). Das Diagramm der Zugriffsanfrage trägt die Kante `beantragt → beantragt` für `APPROVAL_LAPSED`; die Kante
`genehmigt → beantragt` stand dort schon. Die Prosa unter jedem Diagramm verlinkt die Abschnitte in der Form von
`slice-077`. Der Frische-Marker `Letzte Änderung` steht auf `2026-12-03`. Vier Lücken der Spezifikation schlossen drei
Spec-Commits außerhalb der DoD (Lücke 1 bis 3 und Lücke 4 unten); die Datei-Tabelle nennt die Spezifikation. Der
Aufbau von `GOV-E2E-010` (zwei Aufbauten) und das Wort „Kennzahl“ in `SPEC-312` Nr. 5 sind im Commit nachgezogen, der
diesen Plan nachzieht.

Kanten und ihre Stütze in der Spezifikation:

- Zuweisung (`ARC-076`): Anfangszustände, `SCHEDULED → ACTIVE` und „`ENDED` ist terminal“ in `SPEC-309` Nr. 2;
  `endReason` in Nr. 1 a); `REVOKED` in Nr. 5 (Entzug aus `SCHEDULED` oder `ACTIVE`); `LIFECYCLE` in Nr. 6 (auch noch
  nicht begonnene); `EXPIRED` in `SPEC-315` Nr. 4 und Nr. 5 c); `RECERTIFICATION` in `SPEC-312` Nr. 3 b). Dass ein
  Entzug durch Anfrage `REVOKED` trägt, folgt aus der geschlossenen Menge (Nr. 1 a)) und aus Nr. 5 („dieselbe
  Schranke“), nicht aus einem Satz mit dem Grund.
- Zugriff (`ARC-109`): Zustandsmenge und `endReason` in `SPEC-424` Nr. 1 a); Anfangszustände aus der Ausführung in Nr.
  4; die direkt angelegte Beziehung ist `ACTIVE`, weil eine vorgemerkte nicht direkt angelegt wird (Nr. 3) und bei
  `ACTIVE` die Beziehung besteht (Nr. 1 b), c)); Beginn und `EXPIRED` in Nr. 4 und `SPEC-315` Nr. 5 c); `REVOKED` in Nr.
  1 d) und Nr. 4 a) (vorgemerkt oder bestehend); `LIFECYCLE` für `origin.kind` `REQUEST` in Nr. 6 a); `TARGET_DELETED`
  in Nr. 6 c); `RECERTIFICATION` in `SPEC-312` Nr. 3 b). Aus `ENDED` nennt die Spezifikation keinen Übergang, das
  Diagramm zeichnet keinen.
- Ausnahme (`ARC-078`): Zustandsmenge in `SPEC-311` Nr. 4; `ACTIVE` bei der Genehmigung nach Nr. 4 c) (Lücke 1);
  `EXPIRED` mit `validUntil` in Nr. 4 c) und `SPEC-315` Nr. 4; `ENDED` in Nr. 4 e) (Austritt, Personenwechsel).
- Kampagne (`ARC-079`): Zustandsmenge in `SPEC-312` Nr. 1; `DRAFT` beim Anlegen nach Nr. 2 (Lücke 2); `START` in Nr. 2
  b); die sechs Zeilen der Tabelle in Nr. 7; Fristende nach Nr. 4 (`ESCALATED`, `CLOSED`); `CLOSED` ohne offene Position
  nach Nr. 4 b); Restore nach Nr. 7 e).
- Position (`ARC-079`): Statusmenge in `SPEC-312` Nr. 1; `OPEN` beim Übergang nach `RUNNING` (Nr. 2 b)); `CONFIRM` und
  `REVOKE` in Nr. 3 b); `REVOKED` am Fristende (`decidedBy` System), `OVERDUE` und `LAPSED` in Nr. 4; Entscheidung der
  Position `OVERDUE` durch den Security Officer in Nr. 3 und Nr. 4 a); `LAPSED` bei der Entscheidung in Nr. 3 a).
- Vertretung (`ARC-111`): Zustandsmenge und `endReason` in `SPEC-412` Nr. 1; `ACTIVE` beim Festlegen nach Nr. 3 (Lücke
  3); `TERMINATED` in Nr. 4 a); `LIFECYCLE` in Nr. 4 b) und e); `MANAGER_CHANGED` in Nr. 4 d); `EXPIRED` in Nr. 4 c).
- Anfrage (`ARC-077`): `APPROVAL_LAPSED` von `REQUESTED` und von `APPROVED` nach `REQUESTED` in der Tabelle von
  `SPEC-310` Nr. 2 und in Nr. 9 d).

Lücken der Spezifikation (nicht Diagramminhalt):

1. `SPEC-311` Nr. 4 nannte den Zustand einer neuen Ausnahme nicht: in der Spezifikation geschlossen (Spec-Commit, ohne
   Träger-Slice); das Diagramm zeichnet `[*] → ACTIVE`.
2. `SPEC-312` nannte den Zustand einer angelegten Kampagne nicht: in der Spezifikation geschlossen; das Diagramm
   zeichnet `[*] → DRAFT`.
3. `SPEC-412` Nr. 3 nannte den Zustand einer festgelegten Vertretung nicht: in der Spezifikation geschlossen; das
   Diagramm zeichnet `[*] → ACTIVE`.
4. `SPEC-312` Nr. 5 nannte nicht, ob eine anderweitig beendete Zuweisung auch eine entschiedene Position trifft: in der
   Spezifikation geschlossen und nach dem Review auf die Lesart von
   [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d) gestellt: auch eine `CONFIRMED` Position
   wird `LAPSED`, ihre Entscheidung bleibt im Bericht; eine `REVOKED` bleibt `REVOKED`, weil die Kampagne den Entzug
   bewirkte; `LAPSED` zählt nicht als überfällig, `overdueAt` bleibt. Das Diagramm der Position zeichnet die Kante
   `CONFIRMED → LAPSED`.

Gelesen wurden `SPEC-309` Nr. 1 bis Nr. 8, `SPEC-310` Nr. 1 bis Nr. 9, `SPEC-424` Nr. 1 bis Nr. 7, `SPEC-425` Nr. 1 bis
Nr. 3, `SPEC-311` Nr. 1 bis Nr. 7, `SPEC-312` Nr. 1 bis Nr. 8, `SPEC-412` Nr. 1 bis Nr. 6, `SPEC-315` Nr. 1 bis Nr. 8,
`SPEC-125` h), `SPEC-401` (`END_ASSIGNMENT`) und die Pflichtfälle `GOV-E2E-004` und `GOV-E2E-008` bis `GOV-E2E-011`,
`GOV-E2E-026`, `GOV-E2E-030`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-077-sicht-verlinkung-der-kennungen` liegt in `done/`, weil die Prosa unter
den neuen Diagrammen die Abschnitte verlinkt; die Reihenfolge unter den wellenlosen Folge-Slices steht im Drift-Log
der Roadmap.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Abschnitt der Spezifikation trägt mehr Zustände, als ein
  Lauf prüfen kann; der Diff ist nicht in *einer* Review-Sitzung prüfbar. Der Schnitt dann je Zustandsmaschine.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich zu einem Zustand oder Übergang;
  die Auflösung braucht eine Änderung an `spec/specification.md`.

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

- Die Diagramme veralten, wenn sich Zustände oder Abläufe in der Spezifikation ändern. — **Ausgang:** eingetreten und
  behoben: `73230b9b` änderte `SPEC-312` Nr. 5 nach dem Review, und das Diagramm der Position zeichnet seither die
  Kante `CONFIRMED → LAPSED`; `3c14de90` änderte die Spezifikation danach ohne Folge für ein Diagramm. Kein
  Folge-Slice; die Gefahr bleibt dieselbe und trägt die Register-Klasse
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`.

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

- **Was hat funktioniert:** Die sechs Diagramme und die Kante der Zugriffsanfrage tragen: Verifikation und Review lasen
  die 60 Kanten je gegen die Stelle der Spezifikation, keine ist erfunden, keine Kante aus einem Endzustand, kein
  Übergang der Spezifikation fehlt. DoD (1) bis (3), `make gates` (Exit 0) und der Review sind bestätigt;
  `make docs-check-host` meldet 0 Befunde. Drei Lücken schloss die Spezifikation selbst (Anfangszustände von Ausnahme,
  Kampagne und Vertretung), die vierte (anderweitig beendete Position) nach Entscheidung des Reviews.
- **Was ging anders als geplant:** Der Plan sagte, Spec-Änderungen seien nicht Gegenstand; die Lücken wurden in der
  Spezifikation geschlossen, §1 ist nachgezogen (Verifikation V-3). Der Architect fasste die Lücke 4 zuerst enger als
  [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d) (eine bestätigte Position behalte ihren
  Status); der Review fand es (F-1), `73230b9b` stellte die Spezifikation auf den Wortlaut des Lastenhefts. Der Aufbau
  von `GOV-E2E-010` ließ sich nicht herstellen (Verifikation V-1: offene und überfällige Position nie zugleich); er
  besteht nun aus zwei Aufbauten (`3c14de90`). Offen und ohne Handlung bleiben INFO-Befunde: Mermaid nicht gerendert
  (kein Renderer, kein Gate), „Fristende“ meint in `SPEC-312` Nr. 4 und Nr. 5 zwei Dinge (V-5), zwei Kanten sind
  Schlüsse aus der Zustandsmenge (V-7).
- **Zweitleser der Spec-Commits nach dem Review** (`implement-slice.md` Schritt 21): w2 hat `73bb937d`, `3542c7d3`,
  `73230b9b` und `3c14de90` zweitgelesen (zu `73230b9b`: 0 HIGH, 1 MEDIUM, 2 LOW); der Bericht liegt nicht in diesem
  Repo, die Zeile stützt sich auf die Auskunft im Auftrag dieser Closure. Aus dem MEDIUM folgte `39f716e5` (`SPEC-312`
  Nr. 5 gilt nur, solange die Kampagne nicht `CLOSED` ist; Gegenprobe in `GOV-E2E-010`; die Kante `CONFIRMED → LAPSED`
  trägt die Bedingung): **ohne zweiten Leser einer anderen Maschine; das Zweitlesen zu `39f716e5` steht aus.** Dieser
  Commit lag nach der Verifikation und ist weder vom Review noch von ihr gelesen. Die Closure fragt nicht selbst; der
  Operator fragt über NATS. Für `3c14de90` gilt zusätzlich: w2 hat gelesen, w3 nicht.
- **Lesart der Lücke 4 (Verifikation V-4), weiter offen:** `SPEC-312` Nr. 5 folgt dem Wortlaut von
  [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d): Auch eine bestätigte Position wird bei
  späterem Ende der Zuweisung `LAPSED`, ihre Entscheidung bleibt im Bericht. Die Abstimmung mit dem Operator fehlt.
  **Träger: Operator-Entscheidung.** Bestätigt er die Lesart, entfällt der Vermerk; weicht er ab, ist es ein Change
  Request am Lastenheft (eigener Lastenheft-Slice, hier nicht angelegt) und zieht Nr. 5, `GOV-E2E-010`, das Diagramm der
  Position und den Satz zur Kante `CONFIRMED → LAPSED` nach.
- **Doku-Update in `docs/user/`:** nicht anwendbar. Die Sicht zeichnet Zustände nach und ändert kein Verhalten; die
  Spec-Änderungen schließen Lücken, die die Anleitung nicht berührt. Geprüft: `docs/user/zugriffe-verwalten.md` nennt
  Vertretung (endet mit Frist, Beenden, Austritt, Löschen, Wechsel der Vorgesetzten, Sperre der Festlegenden), Ausnahme
  (läuft ab, endet mit Austritt oder Personenwechsel, lebt nicht auf), befristete Zuweisung, Kampagne mit Zustimmung
  und Fristende und den Bericht („bestätigt, entzogen, überfällig oder entfallen“; überfällige Position „gilt dann als
  entfallen“) so, dass es weder der Sicht noch `SPEC-312` Nr. 5 widerspricht; „bestätigte Position bleibt bestätigt“
  steht dort nicht. Dass eine bestätigte Position bei späterem Ende `LAPSED` wird, steht dort nicht; es wird bis zur
  Entscheidung über V-4 nicht aufgenommen, damit die Anleitung keine ungestützte Lesart festschreibt. Bestätigt der
  Operator die Lesart, gehört ein Satz dazu in „Ergebnis lesen“ (`docs/user/zugriffe-verwalten.md`); Träger wie oben:
  Operator-Entscheidung.
- **Steering-Loop-Eintrag:** Keine neue Regel, kein neuer Sensor, eine benannte Spec-Lücke offen (V-4). Drei Fälle
  tragen vorhandene Klassen: (1) Ein Pflichtfall, dessen Aufbau sich nicht herstellen lässt, belegt das Orakel nicht:
  `BEO-ALL/zusage-ohne-prueffall` (Verifikation V-1); die Klasse ist verkörpert, hier trug allein der Lauf der
  Verifikation. (2) Eine Entscheidung der Spezifikation, die enger ist als der Wortlaut des Lastenhefts, wurde zuerst
  getroffen und erst im Review korrigiert (F-1): `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`, Stand offen, nun
  zwei Belege. (3) Fünf Spec-Commits nach dem Review, `39f716e5` ohne zweiten Leser:
  `BEO-ALL/spec-commit-nach-dem-review`
  (verkörpert in `implement-slice.md`; die Regel trug hier, weil der Bericht den Commit mit Hash nennt). Kein Eintrag
  erreicht mit diesem Slice erstmals 3×; `spezifikation-ueber-das-lastenheft-gebaut` steht bei 2.
- **Beobachtungs-Register (`../observations/`):** drei Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/zusage-ohne-prueffall`, `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`,
  `BEO-ALL/spec-commit-nach-dem-review`; je eine Datei `evidence/slice-090.md`.
- **Folge-Slices:** keiner angelegt. V-4 trägt die Operator-Entscheidung; ein Change Request am Lastenheft bekäme bei
  abweichender Lesart einen eigenen Lastenheft-Slice.
- **Risiken aus §6:** siehe dort, Ausgang gesetzt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Kein Treffer auf den Gegenstand dieses Slice (die Titel der offenen
Beobachtungen sind gesichtet).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
