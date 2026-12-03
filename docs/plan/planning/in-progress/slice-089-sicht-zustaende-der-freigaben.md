# Slice slice-089-sicht-zustaende-der-freigaben: Zustände der Freigaben in der Sicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung).

**Berührte Spec-Stellen:** `SPEC-308` Nr. 2 · `SPEC-423` · `SPEC-408` · `SPEC-356` · `SPEC-346` Nr. 5 · `ARC-075` ·
`ARC-109` · `ARC-096` · `ARC-093` · `ARC-089` · `SPEC-308` Nr. 3 c) und e) und Nr. 5 · `SPEC-348` Nr. 12 ·
`SPEC-357` Nr. 4 b) · `SPEC-366` Nr. 8 · `SPEC-346` Nr. 7 und Nr. 8

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-089.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt die Zustände der Vorgänge, die eine zweite Person freigibt: Änderung des Rollenkatalogs,
Änderung eines Zugriffsangebots, Änderung von Abbildung und Erstübernahme eines Ziels, Änderung einer führenden Quelle
und Anforderung der Zuordnung eines Principals; die Verweise nennen die Abschnitte, die sie festlegen.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke; die Sicht führt für diesen Gegenstand kein Diagramm.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen an `spec/specification.md` — die Sicht ist abgeleitet; wo die Spezifikation etwas offen lässt, steht das
  als Lücke im Plan und führt zu einem eigenen Slice, nicht in das Diagramm.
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

- [x] **Rollen und Angebote.** Zustandsdiagramme der Änderung eines Rollenkatalogs (`ARC-075`, `SPEC-308` Nr. 2) und
  eines Zugriffsangebots (`ARC-109`, `SPEC-423`) mit den Übergängen der Spezifikation.
- [x] **Abbildung und Quelle.** Zustandsdiagramme der Freigabe von Abbildung und Erstübernahme (`ARC-096`, `SPEC-408`)
  und der Änderung einer Quelle (`ARC-093`, `SPEC-356`).
- [x] **Zuordnung.** Ein Zustandsdiagramm der Anforderung zur Zuordnung eines Principals (`ARC-089`, `SPEC-346` Nr. 5)
  mit den Zuständen `OPEN`, `APPLIED`, `REJECTED`, `WITHDRAWN`, `EXPIRED` und `LAPSED`.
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
| `spec/architecture.md` | update | Zustandsdiagramme der Freigaben samt Verweisen auf die Abschnitte |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

**Stand der Umsetzung:** Die fünf Diagramme stehen in `spec/architecture.md`, je im Abschnitt ihrer Komponente: die
Rolle in Governance (nach dem Diagramm der Zugriffsanfrage), das Angebot in Zugriffsangebote (nach dem Ablauf des
Antrags), die Zuordnung in Identitäten (nach dem Ablauf der Zuordnung, vor der Öffnung des Startzustands), die Quelle in
Führende Quellen (nach dem Ablauf) und die Zielkonfiguration in Bestandsaufnahme und Zielkonfiguration (nach dem
Ablauf). Der Frische-Marker `Letzte Änderung` steht auf `2026-12-03`. Der Nachzug zur Verifikation (`5a6f25a5`,
Verifikation F-1 und I-1) zeichnet die Anfangskante `[*] → PENDING` der Quelle nach `SPEC-356` Nr. 4 und fasst die
Beschriftung der Kante `OPEN → LAPSED` für die andere wirksame Änderung enger („Änderung der Zuordnung des Principals
oder der Zeile“, `SPEC-346` Nr. 5 g)); die drei Lücken 1 bis 3 schloss die Spezifikation in `44e566e1`.
Die Prosa unter jedem Diagramm verlinkt die Abschnitte in der Form von `slice-077`.

Kanten und ihre Stütze in der Spezifikation:

- Rolle (`ARC-075`): `PROPOSE` (— → `PENDING`), `APPROVE`, `REJECT` und `WITHDRAW` (nur `requestedBy`) stehen in der
  Tabelle von `SPEC-308` Nr. 2; „Jeder andere Übergang ist `ROLE_CHANGE_STATE_INVALID`“ steht in Nr. 2 a) und ist die
  Stütze der Aussage in der Prosa; keine andere Nummer von `SPEC-308` führt einen weiteren Übergang (gegen Nr. 1 bis
  Nr. 8 gehalten). Die abgewiesene Freigabe lässt `PENDING`: Nr. 3 c) und e), `SPEC-348` Nr. 12 (dort auch: `REJECT`
  und `WITHDRAW` prüfen nicht).
- Angebot (`ARC-109`): `SPEC-423` Nr. 2 setzt Zustände und Übergänge „wie `SPEC-308` Nr. 2“, zurückziehen darf nur
  `requestedBy`, jeder andere Übergang ist `ACCESS_OFFER_CHANGE_STATE_INVALID`; Wirkung erst mit `APPLIED`: Nr. 4;
  abgewiesene Freigabe: Nr. 3 c) und `SPEC-348` Nr. 12.
- Zielkonfiguration (`ARC-096`): `PROPOSE`, `APPROVE`, `REJECT`, `WITHDRAW` in der Tabelle von `SPEC-408` Nr. 4;
  `EXPIRED` über `DISABLE` (Nr. 4 a), nur die Art `AUTO_ADOPT`), `TARGET_REMOVED` (Nr. 8, `SPEC-357` Nr. 4 b)) und
  `RESTORE` (Nr. 8, `SPEC-366` Nr. 8); Zustandsmenge und `expiredBy` in Nr. 2 a); höchstens eine Änderung `PENDING` über
  beide Arten: Nr. 2 d); Abweisungen lassen die Änderung unverändert: Nr. 5. Die Neuableitung (`TargetDerivation`,
  Nr. 7 d)) ist eine eigene Zustandsmaschine und steht außerhalb von §1.
- Quelle (`ARC-093`): Zustandsmenge in `SPEC-356` Nr. 1; `approve` und `reject` setzen `PENDING` voraus (Nr. 4 a)),
  die Rücknahme durch den Vorschlagenden steht in Nr. 4, `LAPSED` mit dem Entfernen der Quelle in Nr. 6. Anfangskante
  `[*] → PENDING` nach Nr. 4 (Lücke 1, in der Spezifikation geschlossen).
- Zuordnung (`ARC-089`): `REQUEST`, `APPROVE`, `REJECT`, `WITHDRAW`, `EXPIRE` (`now` ≥ `dueAt`) und `LAPSE` in der
  Tabelle von `SPEC-346` Nr. 5; Auslöser von `LAPSE`: Nr. 5 g) (Sicherheitssperre des Anfordernden; andere wirksame
  Änderung, Lücke 2), Nr. 7 (Löschen einer betroffenen Identität) und Nr. 8 (Restore); Verfall durch den Worker:
  Nr. 5 f); „alle Endzustände sind endgültig“ und „jeder andere Übergang ist `PRINCIPAL_REQUEST_STATE_INVALID`“: unter
  der Tabelle.

Lücken der Spezifikation (nicht Diagramminhalt): Lücke 1 bis 3 sind in der Spezifikation geschlossen (Stand 2026-12-03),
ohne Träger-Slice; der Plan führt sie nicht fort. Lücke 4 ist gestrichen (siehe dort).

1. `SPEC-356` Nr. 4 nannte den Zustand nicht, in dem ein Vorschlag einer Quellenkonfiguration entsteht, und die
   Zielzustände von `approve`, `reject` und Rücknahme: in der Spezifikation geschlossen (Stand 2026-12-03). Das Diagramm
   zeichnet jetzt die Anfangskante `[*] → PENDING` und die vier Übergänge.
2. `SPEC-346` Nr. 5 g) nannte für „eine andere wirksame Änderung“ den Auslöser nicht: in der Spezifikation geschlossen
   (Stand 2026-12-03); er ist die Änderung der Zuordnung des Principals oder der Zeile.
3. `SPEC-408` Nr. 8 und `SPEC-357` Nr. 4 b) nannten bei `TARGET_REMOVED` die Art der offenen Änderung nicht: in der
   Spezifikation geschlossen (Stand 2026-12-03); jede offene Änderung des Ziels wird `EXPIRED`, gleich welcher Art. Das
   Diagramm zeichnet die Kante ohne Einschränkung auf eine Art.
4. Gestrichen (Review I-1, Verifikation F-2): Das war keine Lücke der Spezifikation. Eine Spezifikation, die einen
   Übergang nicht nennt, hat ihn nicht; ein Restore stellt den Stand der Sicherung wieder her, und ein Vorschlag von
   Rolle, Angebot oder Quelle bleibt, was er dort war (`SPEC-366` Nr. 8: „Eine im Verlustfenster geänderte
   Quellenkonfiguration gilt wieder im früheren Stand“). Anders als bei Zuordnung (`SPEC-346` Nr. 8) und
   Zielkonfiguration (`SPEC-408` Nr. 8) setzt die Spezifikation hier nichts aktiv; das Diagramm zeichnet deshalb
   keine Kante, und ein Träger entfällt.

Gelesen wurden `SPEC-308` Nr. 1 bis Nr. 8, `SPEC-423` Nr. 1 bis Nr. 6, `SPEC-408` Nr. 1 bis Nr. 11, `SPEC-356` Nr. 1 bis
Nr. 7, `SPEC-346` Nr. 1 bis Nr. 11, `SPEC-347` Nr. 1 bis Nr. 7, `SPEC-348` Nr. 1 bis Nr. 13, `SPEC-349` Nr. 1 bis Nr. 6,
`SPEC-357` Nr. 2 bis Nr. 4, `SPEC-366` Nr. 3 und Nr. 8, `SPEC-360` Nr. 4 und das Lastenheft zu
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) bis h).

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
  behoben: `44e566e1` änderte die Spezifikation nach dem Review, die Verifikation fand die fehlende Anfangskante, und
  `5a6f25a5` zog das Diagramm nach; kein Folge-Slice. Die Gefahr bleibt dieselbe und trägt die Register-Klasse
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

- **Was hat funktioniert:** Der Abgleich jeder Kante und jedes „jeder andere Übergang“-Satzes gegen alle Nummern der
  Abschnitte im Review und in der Verifikation; die Sicht zeichnet nichts, was die Spezifikation nicht trägt. DoD (1)
  bis (3), `make gates` (Exit 0) und der Review sind bestätigt; `make docs-check-host` meldet 0 Befunde. Drei Lücken
  schloss die Spezifikation selbst (`44e566e1`, Option A des Reviews), ohne Träger-Slice.
- **Was ging anders als geplant:** Der Plan nannte als Träger der Lücken „ein eigener Slice in `open/`, den die Closure
  anlegt“; das trug nichts (Review F-1) und wich der Festlegung in der Spezifikation. Lücke 4 war keine Lücke (Review
  I-1) und ist in §3 gestrichen. Nach `44e566e1` war die Sicht schmaler als die Spezifikation: Die Anfangskante der
  Quelle fehlte (Verifikation F-1), die Beschriftung einer Kante war weiter gefasst als `SPEC-346` Nr. 5 g) (I-1);
  `5a6f25a5` zog beides nach. Offen und ohne Handlung bleiben INFO-Befunde: Mermaid nicht gerendert (kein Renderer, kein
  Gate), Prosa „einer Handlung“ enger als `SPEC-408` Nr. 4, 121 Zeichen in einer Link-Zeile, Reichweite einiger
  Stützen, und die Pflichtfall-Reichweite der Quellen-Zustände (Verifikation I-2: `APPROVED`, `LAPSED` und „entsteht
  in `PENDING`“ haben in `QUE-E2E-014` kein Orakel; keine Zusage dieses Slice, Altbestand).
- **Zweitleser des Spec-Commits `44e566e1`** (Spec-Commit nach dem Review, `implement-slice.md` Schritt 21): w3 hat ihn
  zweitgelesen, ohne Befund; ein Bericht dazu liegt nicht auf `main`, die Zeile stützt sich auf die Auskunft im Auftrag
  dieser Closure. **w2 steht aus.** Verifikation und Review liefen auf derselben Maschine (open-iam-w1), in anderem
  Kontext als der Implementer: „gleiche Maschine, anderer Kontext“ ersetzt den Zweitleser einer anderen Maschine nicht.
  Verifikation I-4: `44e566e1` hat kein eigenes Review; Lücke 3 entscheidet Verhalten (jede offene Änderung verfällt),
  ohne Entscheidung des Menschen als Beleg im Repo.
- **Doku-Update in `docs/user/`:** nicht anwendbar. Die Sicht zeichnet Zustände nach, die die Spezifikation festlegt,
  und ändert kein Verhalten. Geprüft: `docs/user/` nennt die Zustände der Freigaben nirgends so, dass es der
  Sicht widerspricht (`zugriffe-verwalten.md`: Zurückziehen nur durch den Vorlegenden, außerhalb von `PENDING`
  ein `*_STATE_INVALID`; `ziele-und-quellen.md`: höchstens eine offene Änderung je Ziel, `TARGET_CHANGE_STATE_INVALID`);
  was die Spezifikation neu festlegt (Verfall offener Änderungen beim Entfernen des Ziels, Zustand eines neuen
  Vorschlags einer Quelle), steht dort nicht, und die Nutzerdokumentation hat nichts nachzuziehen.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke, nicht verkörpert: Eine Lücke der Spezifikation, die beim Zeichnen
  auffällt, bekommt ihren Träger **vor** dem Review — eine Spec-Änderung (eigene, reviewte Änderung) oder einen Slice
  in `open/` mit Kennung in §3; „die Closure legt an“ ist keine Adresse. Die Klasse
  `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` tritt zum dritten Mal auf (`slice-076`, `slice-088`, hier Review
  F-1), und `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation` ebenso (`slice-076`, `slice-088`, hier
  Verifikation F-1:
  Kante schmaler als die Festlegung, nachdem die Spezifikation nach dem Review geändert wurde). Beide Zähler stehen nach
  dieser Closure auf drei; ob und wo der Lese-Schritt sie verkörpert, entscheidet der Operator, die Closure setzt weder
  einen Eintrag nach `state.md` noch einen Zähler.
- **Beobachtungs-Register (`../observations/`):** zwei Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` (Review F-1; die Spezifikation schloss die Lücken),
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation` (Verifikation F-1, I-1). Je eine Datei `evidence/slice-089.md`.
- **Folge-Slices:** keiner; kein Befund hat einen offenen Rest mit Handlung.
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
