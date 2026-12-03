# Verifikations-Report: slice-090 — 2026-12-03

**Vorbehalt.** Gleiche Maschine (open-iam-w1), anderer Kontext, eigener Arbeitsbaum (detached auf `73230b9b`, dem Stand
von `origin/main` beim Start). Der Lauf übernimmt keine Aussage des Implementers und keine des Review-Reports ungeprüft:
Die Kanten der sechs Diagramme, die vier Lücken und die drei Pflichtfälle sind selbst gegen die Spezifikation gelesen.
Die Trennung ist Kontext-Trennung, keine Maschinen-Trennung (Baseline-Regelwerk `modul-08-agentenrollen.md`). Der Lauf
repariert nichts.

**Frage:** Bauen wir es richtig — gegen Plan und DoD (Baseline-Regelwerk `modul-11-verification.md`). Nicht Gegenstand:
ob das Richtige gebaut wird (Validierung) und der Diff gegen Plan und Hard Rules (Review, Report
[2026-12-03-slice-090.md](2026-12-03-slice-090.md)).

**Gegenstand:** `slice-090-sicht-zustaende-der-governance`, `in-progress/`, Closure-Notiz offen. Commits `73bb937d`,
`3dcebc1c`, `2433c49c`, `3542c7d3`, `73230b9b` (Review-Report `8cd3da99`); Anspruch und Moves `a94e8182`, `7520d879`,
`ccf17c3c`, `3ca2a38c`. Alle liegen auf `origin/main`.

**Gelesen:** Plan `slice-090` §1 bis §8; `spec/architecture.md` (die sechs neuen Diagramme samt Prosa, das Diagramm der
Zugriffsanfrage); `SPEC-309` Nr. 1 bis 6, `SPEC-310` Nr. 2 (Tabelle) und Nr. 9 d), `SPEC-424` Nr. 1 bis 6, `SPEC-311`
Nr. 4 und Nr. 5, `SPEC-312` Nr. 1 bis 8 vollständig, `SPEC-412` Nr. 1 bis 6, `SPEC-315` Nr. 3 bis 7, `SPEC-125` h),
`SPEC-317` (`GOV-E2E-008`, `-010`, `-026`),
[LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) a) bis h);
die Diffs der drei Spec-Commits und von `73230b9b`;
der Review-Report.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` (Stand `73230b9b`) | Exit 0, 1014 Dateien, 0 Befunde |
| `make gates` (Stand `73230b9b`) | Exit 0; `solid-check` 7 Befunde, davon 0 FAIL; Stempel gültig |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | **nicht gefahren, entfallen:** Der Slice ändert allein Markdown unter `spec/` und `docs/plan/`; kein Code, kein Skript, keine Compose-Datei ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht) |
| Mermaid-Renderer | **nicht gefahren:** keiner im Repo, kein Netz; Syntax von Hand (siehe DoD-Zeile 1 und 2) |

Der Arbeitsbaum war nach `make gates` sauber (`git status` leer).

---

## Definition of Done, Zeile für Zeile

| # | Zeile | Urteil | Beleg |
|---|---|---|---|
| 1 | Zuweisung (`ARC-076`) und Zugriff (`ARC-109`) mit `SCHEDULED`, `ACTIVE`, `ENDED` | **erfüllt** | Siehe Kantenprüfung unten; 11 Kanten Zuweisung, 14 Zugriff, alle drei Zustände je Diagramm |
| 2 | Ausnahme (`ARC-078`), Kampagne und Position (`ARC-079`), Vertretung (`ARC-111`) | **erfüllt** | 4, 14, 9 und 6 Kanten, je gegen die Stelle gelesen |
| 3 | Anfrage (`ARC-077`) trägt `APPROVAL_LAPSED` aus `REQUESTED` | **erfüllt** | Kante `beantragt --> beantragt : Entfall einer Zustimmung (System)` neben der bestehenden `genehmigt --> beantragt`; Tabelle in `SPEC-310` Nr. 2 („`REQUESTED` oder `APPROVED` → `REQUESTED`“) und Nr. 9 d) |
| 4 | `make gates` grün | **erfüllt** | eigener Lauf, Exit 0; Durchstiche entfallen (oben) |
| 5 | Review durchgeführt, Report liegt vor | **erfüllt** | `docs/reviews/2026-12-03-slice-090.md`; F-1, F-2, F-3 und die INFO-Beschriftungen sind behandelt (unten); eine Abstimmung bleibt offen (V-4) |
| 6 | Doku-Update in `docs/user/` | **offen** | Kein Commit des Slice berührt `docs/user/`. Ob die Lücke 4 (Verhalten der Rezertifizierung) eine Anwender-Aussage trägt, entscheidet die Closure; ein Treffer auf `LAPSED`, „entfallen“ im Sinn der Position steht dort nicht |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | **offen** | §7 trägt „offen bis zur Closure“; bewusst vor der Closure |
| 8 | Beobachtungs-Register fortgeschrieben | **offen** | wie 7 |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | **offen** | wie 7 |
| 10 | Drei Paarungen getragen | **offen** | wie 7 |

Die Zeilen 6 bis 10 sind die Closure-Pflichten; sie gehören der Closure, nicht diesem Lauf. **Die drei Liefer-Punkte
(Zeile 1 bis 3), `make gates` und der Review sind erfüllt.** Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“ oder
„Benannt statt gebaut“ ausschließt (Zeile für Zeile verglichen): keine Zeile verlangt eine Änderung an der
Spezifikation, keine verlinkt Kennungen (Gegenstand von `slice-077`), keine nennt eine nicht genannte Zustandsmaschine.
Die Spec-Commits stehen außerhalb der DoD und kollidieren mit §1 — das ist ein Befund am Plan, nicht an der DoD (V-3).

### Kantenprüfung (selbst, Kante für Kante)

Gezählt: 60 Kantenzeilen in den sieben Diagrammen (Zuweisung 11, Ausnahme 4, Kampagne 14, Position 10, Zugriff 14,
Vertretung 6, Anfrage 1). Die Position trägt nach `73230b9b` zehn Kanten (die Kante `CONFIRMED → LAPSED` kam hinzu; der
Review zählte neun).

* **Zuweisung.** `[*] → SCHEDULED` bzw. `ACTIVE`, `SCHEDULED → ACTIVE` mit erster Aktivierung, „`ENDED` terminal“:
  `SPEC-309` Nr. 2. `REVOKED` aus beiden Zuständen: Nr. 5 (Entzug durch Anfrage und Prozess „über dieselbe Schranke“,
  `END_ASSIGNMENT`). `EXPIRED` aus beiden: `SPEC-315` Nr. 4 („`ACTIVE` oder `SCHEDULED`“). `LIFECYCLE`: Nr. 6 beendet
  „auch noch nicht begonnene“; das Löschen verlangt, dass keine Zuweisung `ACTIVE` ist (`SPEC-125` h)), beendet also nur
  noch nicht begonnene — die Beschriftung `oder Löschen der Identität` steht richtig allein an der Kante aus
  `SCHEDULED`. `RECERTIFICATION`: `SPEC-312` Nr. 3 b). Keine Kante aus `ENDED`. Trägt.
* **Zugriff.** Zustandsmenge, `endReason`, „`ACTIVE` ⇔ Beziehung“: `SPEC-424` Nr. 1 a), b). Anfangszustände: Nr. 4;
  die direkt angelegte Beziehung als `ACTIVE`: Schluss aus Nr. 1 b), c) und Nr. 3 (eine vorgemerkte wird nicht direkt
  angelegt), nicht gesagt. `REVOKED`: Nr. 1 d), Nr. 4 a). `EXPIRED`: Nr. 4, `SPEC-315` Nr. 5 c). `LIFECYCLE` nur
  `origin.kind` `REQUEST`: Nr. 6 a). `TARGET_DELETED`: Nr. 6 c). `RECERTIFICATION`: `SPEC-312` Nr. 3 b). Trägt.
* **Ausnahme.** `[*] → ACTIVE` (`SPEC-311` Nr. 4 c), geschlossene Lücke 1); `ACTIVE → EXPIRED` (`validUntil`, Nr. 4 c));
  zwei Kanten `ACTIVE → ENDED` (Austritt, Personenwechsel; Nr. 4 e)). Nr. 4 e) setzt allein `ACTIVE`-Ausnahmen auf
  `ENDED`; aus `EXPIRED` keine Kante, richtig. Trägt.
* **Kampagne.** Sechs Zeilen der Tabelle in `SPEC-312` Nr. 7 sind sechs Kanten (`START` mit `autoRevoke`, `APPROVE`,
  `REJECT`, `WITHDRAW`, Restore, Verfall am Fristende); `DRAFT → RUNNING` und `→ CLOSED`, `PENDING → CLOSED`: Nr. 2 b),
  Nr. 7 Tabelle („ohne Position `CLOSED`“); `RUNNING → ESCALATED` und `→ CLOSED` am Fristende: Nr. 4; `RUNNING →
  CLOSED` vor `deadline` und `ESCALATED → CLOSED`: Nr. 4 b). `[*] → DRAFT`: Nr. 2 (Lücke 2). Kein weiterer Übergang der
  Kampagne in Nr. 1 bis 8; Sperre und Restore setzen nur `autoRevokeBlocked` (Nr. 8). Der Satz „in der Tabelle der
  Vorlage … jeder andere Übergang `CAMPAIGN_STATE_INVALID`“ gibt Nr. 7 a) wieder und ist auf die Tabelle
  begrenzt. Trägt.
* **Position.** `[*] → OPEN` beim Übergang nach `RUNNING`: Nr. 2 b). `OPEN → CONFIRMED`/`REVOKED` vor `deadline`,
  `OVERDUE → CONFIRMED`/`REVOKED` durch den Security Officer: Nr. 3, Nr. 4 a). `OPEN → REVOKED` am Fristende mit
  `autoRevoke` ohne `autoRevokeBlocked`, `decidedBy` System, und `OPEN → OVERDUE` mit `overdueAt`: Nr. 4.
  `OPEN → LAPSED`, `OVERDUE → LAPSED`, `CONFIRMED → LAPSED`: Nr. 5 in der Fassung von `73230b9b`, Nr. 3 a).
  Aus `REVOKED`
  und `LAPSED` keine Kante; Nr. 5 hält `REVOKED` fest. Die Beschriftungen („bei Ereignis, Entscheidung, Fristende oder
  Bericht“; für `OVERDUE` ohne Fristende, weil nach dem Fristende keine Position mehr `OPEN` ist) stimmen mit Nr. 4 und
  Nr. 5 überein. Trägt.
* **Vertretung.** `[*] → ACTIVE` (`SPEC-412` Nr. 3, Lücke 3); `EXPIRED` (Nr. 4 c)); `TERMINATED` (Nr. 4 a)); zwei
  `LIFECYCLE` (Nr. 4 b); Sicherheitssperre der festlegenden Person Nr. 4 e)); `MANAGER_CHANGED` mit „Wechsel der
  Vorgesetzten, Austritt oder Löschen der Festlegenden“ (Nr. 4 d), nur `MANAGER`). Die Sperre einer Dienstidentität
  beendet keine Vertretung und steht in der Prosa. Trägt.
* **Anfrage.** Siehe Zeile 3.

**Mermaid von Hand:** alle 60 Zeilen haben die Form `A --> B : Text` (Regex), genau ein Doppelpunkt, kein `;`, `{`, `}`,
`#`, `"` im Text; sechs Blöcke tragen dieselbe `init`-Zeile und denselben Rahmen `state " " as BGBOX { … }` wie die
Vorgänger, je mit schließender `}`; parallele Kanten zwischen denselben Zuständen und zwei `[*] → …` je Diagramm sind in
`stateDiagram-v2` gültig. Nicht gerendert (V-6).

### Die vier geschlossenen Lücken

| Lücke | Stelle | Urteil |
|---|---|---|
| 1 Anfangszustand der Ausnahme | `SPEC-311` Nr. 4 c), `73bb937d` | geschlossen; präzisiert, erweitert nicht (die Zustandsmenge lässt allein `ACTIVE` als Beginn zu: `EXPIRED` und `ENDED` setzen eine Gültigkeit voraus) |
| 2 Anfangszustand der Kampagne | `SPEC-312` Nr. 2 | geschlossen; jeder Übergang der Tabelle beginnt in `DRAFT`, `PENDING` oder `RUNNING` |
| 3 Anfangszustand der Vertretung | `SPEC-412` Nr. 3 | geschlossen; wie Lücke 1 |
| 4 anderweitig beendete Position | `SPEC-312` Nr. 5, `3542c7d3` und `73230b9b` | geschlossen **auf die Lesart des Lastenhefts** ([LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d): „wird als entfallen ausgewiesen und gilt nicht als überfällig“); Nr. 5, Nr. 4 und Nr. 6 stützen das Ergebnis (V-4 zur Abstimmung, V-2 zu einem Wort) |

### Pflichtfälle

* **`GOV-E2E-008`:** Orakel trägt „die Ausnahme nach der Genehmigung `ACTIVE`“; Aufbau (Genehmigung durch den Security
  Officer) erzeugt den Fall. Trägt.
* **`GOV-E2E-026`:** Orakel trägt „Vertretung nach dem Festlegen `ACTIVE`“; der Aufbau legt sie fest. Trägt.
* **`GOV-E2E-010`:** Orakel „Kampagne nach dem Anlegen `DRAFT`“ trägt der Aufbau („anlegen“). Das Orakel zur
  anderweitig beendeten Position (bestätigte → `LAPSED` mit `decidedBy`/`decidedAt` im Bericht, überfällige zählt nicht
  mit und behält `overdueAt`, durch die Kampagne entzogene bleibt `REVOKED`) folgt `SPEC-312` Nr. 5. **Der Aufbau trägt
  es nicht vollständig:** V-1 (MEDIUM), V-2 (LOW).

### Nr. 3 a) bis 7 von `SPEC-312`, untereinander und gegen das Lastenheft

Gegenstand: `SPEC-312` Nr. 3 a), 4, 4 b), 5, 6 und 7 gegen
[LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d), e).

Gelesen und gegeneinander gehalten (Nr. 7 mit Nr. 4 b) und Nr. 8 für den Weg der Kampagne, Nr. 3 a) und Nr. 5 für die
Position):

* Nr. 3 a) (Bestand der Zuweisung vor der Entscheidung → `LAPSED`) und Nr. 5 widersprechen sich nicht:
  Die Prüfreihenfolge
  trifft den Status der Position vor dem Bestand, eine `CONFIRMED` oder `LAPSED` Position antwortet mit
  `RECERTIFICATION_ITEM_DECIDED`, eine `OPEN` oder `OVERDUE` mit beendeter Zuweisung wird `LAPSED`.
* Nr. 4 (`OPEN` mit beendeter Zuweisung → `LAPSED`; übrige → `overdueAt`) und Nr. 4 b) („`CLOSED`, sobald keine Position
  `OPEN` oder `OVERDUE`“) bleiben mit Nr. 5 verträglich: Ein `LAPSED` am Ende der letzten offenen Position schließt die
  Kampagne, das Diagramm zeichnet beides.
* Nr. 6 (Bericht: `status`, `overdueAt`, `decidedBy`, `decidedAt` je Position) hält jede Angabe, die Nr. 5 erhält
  (Entscheidung bleibt, `overdueAt` bleibt). Die Zeile „Kennzahl“ in Nr. 5 hat in Nr. 6 keinen Träger (V-2).
* Gegen
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung):
  d) („als entfallen ausgewiesen, gilt nicht als überfällig“) trifft jede anderweitig beendete
  Position, nicht allein die nicht entschiedene; Nr. 5 tut jetzt dasselbe. e) („je Zuweisung bestätigt, entzogen,
  überfällig oder entfallen, mit Principal oder System und Zeitpunkt“): Eine bestätigte, dann entfallene Position trägt
  `status` `LAPSED` und die Entscheidung in `decidedBy`/`decidedAt` — die Angabe „bestätigt“ ist als Entscheidung
  erkennbar, nicht als Status. Das ist mit e) verträglich (der Lastenheft-Text nennt keine Ausschließlichkeit der
  Werte); eine Lesart, die „bestätigt“ als `status` auch nach dem Entfall verlangt, widerspräche d). Nr. 7 (Zustimmung
  zweiter Person) berührt Nr. 5 nicht (`PENDING` kennt keine Position).

### Review-Befunde

| Befund | Behandlung | Urteil |
|---|---|---|
| F-1 (MEDIUM, Nr. 5 enger als [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d)) | `73230b9b` stellt Nr. 5 auf den Wortlaut von d); Orakel von `GOV-E2E-010`, Diagramm, Prosa und Historie der Spezifikation nachgezogen | **behandelt**; die Abstimmung mit dem Operator ist offen (V-4) |
| F-2 (MEDIUM, `OVERDUE → LAPSED` gegen „nie überfällig“) | Nr. 5: „zählt ab dem Entfall nie als überfällig …; ein vorher gesetztes `overdueAt` bleibt als Beleg“; Sicht-Prosa wortgleich in der Sache | **behandelt** bis auf das Wort „Kennzahl“ (V-2) |
| F-3 (LOW, Plan-Kopf hinter dem Diff) | §3 nennt `spec/specification.md` in der Datei-Tabelle, „Stand“ nennt vier Lücken | **teilweise behandelt**: §1 widerspricht weiter, und „zwei Spec-Commits“ stimmt nicht (V-3) |
| I-1 (Spec-Commits ohne zweiten Leser) | `73bb937d`, `3542c7d3` vom Review gelesen; `73230b9b` hat vor diesem Lauf keinen zweiten Leser gehabt, dieser Lauf hat ihn gelesen (Diff `spec/specification.md`, `spec/architecture.md`) | behandelt |
| I-2 (`SCHEDULED → ENDED` des Zugriffs „ohne Anfrage“) | Beschriftung: „`AccessGrantPort.revoke` oder Entzug auf Anfrage“ | **behandelt** |
| I-3 (Beschriftungen schmaler) | Zuweisung `REVOKED` ergänzt um Prozess; `LIFECYCLE` aus `SCHEDULED` um das Löschen; Position „Ereignis, Entscheidung, Fristende oder Bericht“; Vertretung `MANAGER_CHANGED` um Löschen. Nicht aufgenommen: `SPEC-125` h) in der Prosa der Zuweisung (die Beschriftung steht, die Verlinkung nicht; Plan-Kopf nennt sie) | **behandelt**; Rest ohne Folge |
| I-4 (Prosa der Position liest weiter) | Satz zur Entscheidung durch Satz zu Nr. 5 ersetzt | **behandelt** |
| I-5, I-6 | kein Handlungsbedarf (Prosa gleich weit wie Nr. 7 a); Mermaid nicht gerendert) | offen gehalten (V-6) |

### Plan-Kopf gegen Diff

Bezug (fünf `LH-FA`) deckt Commit-Betreffzeilen und Diagramme. „Berührte Spec-Stellen“ enthält jede Nummer, die die
neue Prosa zitiert (stichprobenfrei verglichen: `SPEC-309` Nr. 1 b), c), 2, 5, 6; `SPEC-315` Nr. 3 bis 6; `SPEC-311`
Nr. 4 c), e), 6; `SPEC-312` Nr. 1, 2 b), 3, 4, 5, 7, 8 c); `SPEC-412` Nr. 1, 3 c), 4, 5; `SPEC-424` Nr. 1, 4, 6), dazu
`SPEC-125` h), `SPEC-401`, `SPEC-317` (die drei Fälle). Datei-Tabelle nennt beide geänderten Dateien. Abweichungen: V-3.

### Sichtregeln und Decken-Regel

* Keine Welle, kein Slice, keine ADR, kein Commit-Hash in den hinzugefügten Zeilen von `spec/` (`grep`: 0 Treffer);
  die Kennung `slice-090` steht allein in den Betreffzeilen der Commits.
* Frische-Marker `**Letzte Änderung:** 2026-12-03` im Kopf, keine Historie in der Sicht.
* Keine neue Kennung; `ARC-076`, `-077`, `-078`, `-079`, `-109`, `-111` bestehen mit Anker.
* Zeilenlänge: alle hinzugefügten Zeilen von `spec/architecture.md` ≤ 120 außer den sechs `init`-Zeilen (wie bei jedem
  Vorgänger); `make docs-check-host` grün.
* Decken-Regel in `spec/`: Die Spezifikation nennt keine ADR und keinen Slice; ihre Historie-Zeilen nennen allein
  `SPEC-*` und `LH-FA-*`.

---

## Findings

| ID | Kategorie | Befund | Stelle |
|---|---|---|---|
| V-1 | MEDIUM | **Aufbau von `GOV-E2E-010` trägt das Orakel nicht.** Der Fall verlangt „aufgebaut mit einer bestätigten, einer offenen und einer überfälligen Position, dann endet die Zuweisung aller“. In einer Kampagne ohne `autoRevoke` gibt es eine Position `OPEN` nur vor `deadline`, eine `OVERDUE` erst nach ihr, und am Fristende wird jede `OPEN` bearbeitet (`SPEC-312` Nr. 4: `LAPSED` oder `OVERDUE`). Eine offene und eine überfällige Position stehen nie zugleich in einer Kampagne; „dann endet die Zuweisung aller“ ist so nicht herstellbar. Szenario: Der Test baut den Fall nach dem Wortlaut und scheitert am Aufbau, oder der Autor des Tests wählt zwei Kampagnen bzw. zwei Zeitpunkte und weicht von der Spalte ab, ohne dass sie es sagt. Ein Pflichtfall, dessen Aufbau nicht ausführbar ist, belegt das Orakel nicht. | `spec/specification.md` · `GOV-E2E-010`, Spalte „Aufbau“: „aufgebaut mit einer bestätigten, einer offenen und einer überfälligen Position“ |
| V-2 | LOW | **„Kennzahl der überfälligen Positionen des Berichts“ hat keinen Träger.** `SPEC-312` Nr. 5 und das Orakel von `GOV-E2E-010` nennen sie; Nr. 6 (Bericht) führt je Position `status`, `overdueAt` usw., keine Kennzahl, und keine andere Stelle der Spezifikation definiert eine (Suche nach „Kennzahl“ im Zusammenhang mit Positionen: nur diese zwei Treffer). Die Aussage ist über `status` `LAPSED` ≠ `OVERDUE` prüfbar; das Wort verweist auf etwas, das es nicht gibt. | `spec/specification.md` · „in der Kennzahl der überfälligen Positionen des Berichts“ |
| V-3 | MEDIUM | **Plan §1 schließt aus, was die Commits getan haben, und §3 zählt falsch.** §1 „Ausdrücklich NICHT“ nennt als ersten Punkt „Änderungen an `spec/specification.md` … wo die Spezifikation etwas offen lässt, steht das als Lücke im Plan und führt zu einem eigenen Slice“. Der Slice hat die Lücken in der Spezifikation geschlossen (`73bb937d`, `3542c7d3`, `73230b9b`); §3 sagt zugleich „update“ der Spezifikation, und „Stand der Umsetzung“ nennt „zwei Spec-Commits“ — es sind drei. Eine Änderung, die §1 ausschließt, ist eine Plan-Änderung und gehört vor den Code (`modul-09-implementierung.md`); §1 ist nicht nachgezogen, also widersprechen sich §1 und §3 in derselben Datei. Die DoD ist nicht betroffen (keine Zeile sagt die Spec-Änderung zu). | `slice-090` §1 „Änderungen an `spec/specification.md`“ gegen §3 Datei-Tabelle und „zwei Spec-Commits“ |
| V-4 | INFO | **Lesart der Lücke 4: Abstimmung mit dem Operator offen.** `SPEC-312` Nr. 5 folgt dem Wortlaut von [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d) (auch eine bestätigte Position wird `LAPSED`); die Verhaltensentscheidung (Review F-1) liegt bei Planner bzw. Operator, und kein Beleg im Repo zeigt sie bestätigt. Sie ist schadlos revidierbar (Spezifikation fortschreibbar, Sicht zieht nach); wird sie umgekehrt, brauchen Nr. 5, `GOV-E2E-010`, das Diagramm der Position und der Satz zur `CONFIRMED`-Kante eine Änderung. Kein Befund am Slice, ein Vermerk für die Closure. | `SPEC-312` Nr. 5 |
| V-5 | INFO | In `SPEC-312` Nr. 5 heißt „Fristende“ in der Klammer „(Entzug, Fristende, Lebenszyklus, Löschen)“ das Ende der Zuweisung (`validTo`), in Nr. 4 das Fristende der Kampagne (`deadline`); die Sicht-Prosa schreibt „bei Ereignis, Entscheidung, Fristende und Bericht“ für die Prüfung des Bestands und meint das der Kampagne. Beide Lesarten sind aus dem Zusammenhang eindeutig; ein Wort, zwei Dinge. | `SPEC-312` Nr. 4, Nr. 5 |
| V-6 | INFO | Mermaid nicht gerendert (kein Renderer im Repo, wie bei den Vorgängern); Syntax der 60 Kantenzeilen von Hand geprüft. | `spec/architecture.md` |
| V-7 | INFO | Zwei Kanten sind Schlüsse, keine Aussage der Spezifikation: Zuweisung `REVOKED` „auf Anfrage“ (aus der geschlossenen Menge `SPEC-309` Nr. 1 a) und Nr. 5 „dieselbe Schranke“) und Zugriff `[*] → ACTIVE` für die direkt angelegte Beziehung. Der Plan nennt beide als Stütze; Schluss durch Ausschluss, nicht erfunden. | `slice-090` §3 „Kanten und ihre Stütze“ |

---

## Negativbefunde (geprüft, ohne Befund)

| Gegenstand | Ergebnis |
|---|---|
| Zuweisung, Zugriff, Ausnahme, Kampagne, Vertretung, Anfrage: jede Kante gegen die Stelle (60 Zeilen) | geprüft, ohne Befund |
| Kante, die die Spezifikation nicht trägt (erfundener Übergang); Übergang der Spezifikation, der im Diagramm fehlt | geprüft, ohne Befund |
| Kante aus einem Endzustand (`ENDED`, `EXPIRED`, `CLOSED`, `REVOKED`, `LAPSED`) | geprüft, ohne Befund |
| Position: zehn Kanten gegen `SPEC-312` Nr. 2 b), 3, 4, 5 in der Fassung von `73230b9b` | geprüft, ohne Befund (V-2, V-5 am Wortlaut der Spezifikation) |
| Satz „jeder andere Übergang“ und „genau ein Zustand“ der Prosa gegen alle Nummern | geprüft, ohne Befund |
| `GOV-E2E-008`, `-026`: Orakel gegen die Sätze der Spezifikation und den Aufbau | geprüft, ohne Befund |
| `SPEC-312` Nr. 3 a), 4, 4 b), 5, 6, 7 untereinander | geprüft, ohne Widerspruch |
| `SPEC-312` Nr. 5 gegen [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) d), e) | geprüft, ohne Widerspruch |
| Spec-Commits: Anforderung unter `SPEC-*` neu formuliert (`muss`/`darf nicht`/`soll`) | geprüft, ohne Befund |
| ADR-, Slice-, Wellen-, Hash-Nennung in `spec/` | geprüft, ohne Befund |
| Verlinkung der Kennungen in der neuen Prosa | geprüft, ohne Befund (`make docs-check-host`) |
| Frische-Marker, keine Historie in der Sicht | geprüft, ohne Befund |
| DoD gegen „Ausdrücklich NICHT“ und „Benannt statt gebaut“ | geprüft, ohne Befund (Befund V-3 liegt am Plan, nicht an der DoD) |
| Commits: `git mv` und Inhalt getrennt (§3.3), Betreffzeilen mit `LH-*`/`slice-*` und ohne `SPEC-*`/`ARC-*` | geprüft, ohne Befund |
| Durchstiche (`make durchstich`, `-keycloak`, `-ganzer-weg`) | entfallen: nur Markdown unter `spec/` und `docs/plan/` geändert |

---

## Verdikt und Übergabe

**DoD-Urteil:** Die drei Liefer-Punkte (Zuweisung und Zugriff; Ausnahme, Kampagne und Vertretung; Anfrage), `make gates`
und der Review sind **erfüllt**. Die fünf Closure-Pflichten (Doku-Update `docs/user/`, Closure-Notiz, Register, Risiken,
Paarungen) sind **offen** und gehören der Closure. Kein HIGH.

**Vor der Closure an den Planner:**

1. **V-3** — §1 des Plans nachziehen (die Spezifikations-Änderungen als Ausnahme von „Ausdrücklich NICHT“ benennen
   oder den Ausschluss streichen) und „zwei Spec-Commits“ auf drei bringen.
2. **V-1** — den Aufbau von `GOV-E2E-010` so fassen, dass er herstellbar ist (offene Position vor dem Fristende, die
   überfällige danach, oder zwei Kampagnen); eine Änderung an der Spezifikation, nicht an der Sicht.
3. **V-2** — das Wort „Kennzahl“ in Nr. 5 und im Orakel an `status` und `overdueAt` binden oder streichen.
4. **V-4** — Abstimmung der Lesart der Lücke 4 mit dem Operator festhalten (Closure-Notiz).

V-1 bis V-3 ändern an der Sicht nichts; die Diagramme tragen. **Konflikt-Pfad:** nicht eröffnet.

Der Bericht ersetzt kein Review.
