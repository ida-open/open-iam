# Slice slice-182: Lücken der Policy-Abfragen: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-387` · `SPEC-382` · `SPEC-288` · `SPEC-304` · `SPEC-441`

**Verantwortlich:** open-iam-w1 (Zweig slice-182)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-177` bei den Abfragen von `PolicyQueryPort` benannt statt gebaut hat, stehen in
`SPEC-387` fest, und die Szenarien in `blf-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der
Architect entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)); wo es schweigt, schärft `SPEC-387` und
kennzeichnet die Lesart. Die Lücken:

1. `POSSIBLE` und `complete` einer abwesenden Identität, wenn keine Regel `call.*` oder `principal.*` liest (Nr. 2
   „`complete` ist falsch, statt `ALLOW` steht `POSSIBLE`“, Nr. 7 a) „`complete` allein, ob alle Regeln berücksichtigt
   sind“).
2. `unconsidered` einer Liste über Kandidaten mit verschiedenen Typen: die Szenarien führen Kandidaten eines Typs.
3. `matched.permission`, die Reihenfolge von `matched` und ob eine unberücksichtigte Regel darin steht.
4. Die Richtung von `fromId` und `toId` bei einem Schritt `REVERSE` (das Szenario liest beide als Menge),
   `limits.depth` bei verzweigtem Weg und `limits.effort` genau.
5. `check` und `explain` ohne `attributeId` bei `attribute.*`: Fehler des Eintrags oder des Aufrufs.
6. Die Reihenfolge von Form, `limit` und `policy.query` bei den Listen.
7. `identities` ohne aktives Modell: `ACCESS_DENIED` oder leere Liste (Nr. 9 f) (1) nennt allein die Liste über den
   Aufrufer).
8. `reason` und `complete` bei `FAILED` und bei `NOT_ACTIVE`.
9. Eine nicht aktive eigene Identität des Aufrufers bei `SELF` (`SPEC-382` Nr. 2 c) `ACCESS_DENIED` ohne den Port zu
   fragen gegen `DENY`).
10. `SPEC-387` Nr. 7 a) verweist für `limit` auf `SPEC-288`, ohne die Abweisung von `limit` unter 1 und über der Grenze
    mit `SCHEMA_VALIDATION_FAILED` zu wiederholen. Die Verifikation von `slice-177` (F-5) fand, dass `PQP-SC-26` und
    `PQP-SC-33` den Verweis schon als Übernahme lesen; der Architect bestätigt diese Lesart oder legt anders fest. Ein
    neues Szenario entsteht daraus nur, wenn er anders festlegt.
11. **Aktiver Stand je Geltungsraum** von `PolicyQueryPort`: Ein Double, das auf den aktiven Stand eines anderen
    Geltungsraums zurückfällt, lässt alle Szenarien grün. Isolationsfälle gibt es für `PolicyPort`, `PolicyDataSource`,
    `SystemRoleProvider` und `CursorKeyProvider` (`slice-163`), nicht für `PolicyQueryPort`; ein Träger fehlte bisher.
    Der Architect legt fest, ob und mit welcher Kennung die Isolationsfälle von `SPEC-304` Nr. 1 den Port aufnehmen.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-177` (Szenarien der vier Operationen und Vollständigkeit
von `rightsRelevant`) führt die Szenarien, die die Lücken nicht lesen, und nennt sie in §6; `slice-163` trägt den
aktiven Stand je Geltungsraum nicht für `PolicyQueryPort`; `slice-173` und `slice-180` nennen keine dieser Lücken.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Szenarien, die `SPEC-387` heute schon festlegt — `slice-177`; dieser Slice trägt nur, was dort mangels
  Festlegung fehlt.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.
- Umsetzung von `PolicyQueryPort` in `blf-policy` — `wave-004-kern`; dieser Slice baut Szenarien und Doubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Lücken 1 bis 11 stehen in `SPEC-387` bzw. `SPEC-304` fest (Entscheid des Architect, Lastenheft zuerst, mit
      Lesart-Kennzeichnung); Lücke 10 ist als gelesen bestätigt oder anders festgelegt.
- [ ] Je Festlegung, die am Port sichtbar ist, ein Szenario in `blf-testing` mit einer Verletzung, die es und nur die
      Szenarien färbt, die dieselbe Zusage prüfen; was am Port nicht sichtbar ist, steht als Teil-Vermerk.
- [ ] Doku und Register: Teil-Vermerke von `PQP-SC-21` und `PQP-SC-22` nachgezogen, die Zeile von `make contract-test`
      in `harness/README.md` bei geänderter Bindung.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-387`, `SPEC-288` und `SPEC-304`; nicht dieser Lauf |
| `blf/testing/blf-testing/src/main`, `src/test` | update | Szenarien `PQP-SC-38` bis `-51` und `ISO-10`, Fälle, Doubles und Katalog der Verletzungen |
| `docs/developer/bauen-und-testen.md` | update | die Zeile von `make contract-test` nennt `ISO-10` |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Gelesen wurden `SPEC-385` Nr. 5 und Nr. 6 (Seitenwahl und Tiefe des Beispiels in `SPEC-387` Nr. 11 d)), `SPEC-384` und
`SPEC-299` Nr. 2.

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

**Entscheide des Architect** (Lücken 1 bis 11 stehen in `SPEC-387` Nr. 11, `SPEC-304` Nr. 1 und `SPEC-288`; Lesarten
sind dort gekennzeichnet): Ein Szenario bekommen `complete` ohne Regel mit `call.*` (Nr. 11 a)), `matched` (c)), die
Richtung von `fromId` und `toId`, `limits.depth` bei Verzweigung (d), mit Beispiel), die Form von `check` und `explain`
(e)), die Reihenfolge von `policy.query`, Form und `limit` (f)), `identities` ohne Modell (g)), `FAILED` und
`NOT_ACTIVE` in der Erklärung (h)), die nicht aktive Identität des Aufrufers (i)) und der Fall `ISO-10` (j)). Lücke 2
trägt kein Szenario (eine Liste hat Kandidaten eines Typs), Lücke 10 ist als Übernahme bestätigt (kein neues Szenario),
und `limits.effort` genau bleibt Teil-Vermerk von `PQP-SC-21`.

**Nachbesserung nach Review und Zweitlesen** (Fälle, die der Implementer nachzieht; Befunde im Review-Report):

- `unconsidered` bei `FAILED` und `NOT_ACTIVE` über eine abwesende Identität (Nr. 11 h)): Die Regeln nach Nr. 10 e)
  stehen darin, leer ist es nur beim Handelnden und wenn der Stand sie nicht liefert. `PQP-SC-50` liest bisher „leer“
  und ist umzustellen; die Verletzung dazu zieht mit.
- `complete` bei einem Eintrag von `simulate` mit `process`: wahr (Nr. 11 a)); `PQP-SC-10` liest `draft.complete`. Bei
  `identities` mit dem Aufrufer als einzigem Kandidaten: falsch; ein Szenario, wo der Aufbau es herstellt, sonst
  Teil-Vermerk.
- Review F-2 (Mutation M1): Der Aufbau von `PQP-SC-43` gibt der Seite der Identität eine Tiefe über 0 (der Schritt wird
  von beiden Seiten erweitert, SPEC-385 Nr. 5), sodass `limits.depth` als Summe beider Seiten von der Tiefe der Seite
  des Objekts allein verschieden ist; eine Verletzung „Tiefe der Seite des Objekts allein“ färbt `PQP-SC-43` und nur die
  Szenarien, die `limits.depth` lesen. Bleibt der Aufbau nicht herstellbar, steht die Summe in `SEEN_DEPTH`.
- Review F-3 (Mutation M2): `ISO-10` fragt unter B und unter C jede Operation, die die Spezifikation nennt (`check`,
  `explain`, `objects`, `identities`, `checkModel`, `simulate`): unter B mit dem Stand von B, unter C ohne aktiven Stand
  (`explain` ist `DENY` ohne `model`, `objects` über `SELF` leer ohne `model`, `identities` `ACCESS_DENIED`). Die
  Verletzung „Rückfall auf den Stand eines anderen Geltungsraums“ je Operation färbt `ISO-10`.
- Review F-8: die KDoc-Zeile über 120 Zeichen umbrechen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken 1 bis 11, `slice-177` liegt in
`done/`, und kein Slice, der dieselben Dateien in `blf-api` oder `blf-testing` ändert, liegt in `in-progress/`. Der
Slice geht `slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei Familien
  (Auswertung, Erklärung, Listen); der Slice teilt sich dann nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Szenario von
  `slice-177` sie liest, und ändert damit eine `SPEC-*` des Ports.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als `slice-177` sie liest; Szenarien und Doubles von `slice-177` sind
  dann nachzuziehen — **Ausgang:** bei Closure.
- Eine Festlegung ist am Port nicht sichtbar (etwa `limits.effort` genau oder die Lesbarkeit der Knoten); sie steht als
  Teil-Vermerk statt als Szenario — **Ausgang:** bei Closure.
- Kopplung zu
  [`slice-193`](../open/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md): Entscheidet der
  Architect dort G-163-3 so, dass `model` bei `DENY` nicht zum Vertrag gehört, sind `ISO-10` (Spezifikation und
  Fall) und die Orakel mit `model` bei `DENY` nachzuziehen; entscheidet er G-163-2 anders als die Lesart von `FAILED` in
  Nr. 11 h), gilt dasselbe für `PQP-SC-50` — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-177` stehen hier, nicht als „Vorschlag“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
