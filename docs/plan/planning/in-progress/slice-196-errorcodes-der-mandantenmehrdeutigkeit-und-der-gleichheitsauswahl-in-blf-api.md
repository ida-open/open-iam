# Slice slice-196: Fehlercodes der Mandantenmehrdeutigkeit und der Gleichheitsauswahl in `blf-api`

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
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-302` · `SPEC-292` · `SPEC-238` · `SPEC-300` · `SPEC-299`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-196`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ErrorCode` in `blf-api` führt `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und
`PSEUDONYM_QUERY_UNSUPPORTED`, und die Szenarien von `BusinessLogicRuntime` in `blf-testing` prüfen, was ein Adapter
mit ihnen tut. Die Spezifikation legt die drei Codes fest (`SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3 und die
Fehlertabelle); es fehlt der Eintrag im Enum, nicht eine Entscheidung. Quelle: Verifikation von `slice-171` (V-1) zu
`G-171-7`, den der Plan von `slice-171` als „Architect-Frage, Träger offen“ führte; `grep` über `docs/plan` findet die
Codes außerhalb von `slice-171` nirgends, auch nicht in `slice-167`, `slice-173` und `slice-185`. Wo ein Code an der
Eingabe des Ports nicht auslösbar ist, steht er als Teil-Vermerk mit Träger statt als Fall.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung, die die Codes wirft (Mandantenkontext, Gleichheitsauswahl, Pseudonymabfragen) — `wave-004-kern`; die
  Szenarien laufen gegen Doubles des Testkits.
- Fehlercodes anderer Bereiche, die `ErrorCode` nicht führt (Governance, Zielkonfiguration, Bestandsaufnahme,
  Aufträge, Rollen, Zuweisungen) — `wave-005-iam`; die Zeile der Welle trägt sie mit Trigger, und kein Fall, der einen
  solchen Code nennt, steht vor dem Eintrag.
- Eine Änderung der Spezifikation — nicht nötig, sie entscheidet die drei Codes schon; findet der Lauf einen
  Widerspruch (Status, Auslöser, Prüfreihenfolge), nennt er ihn als Frage an den Architect statt zu wählen.
- Die übrigen Lücken aus dem Plan von `slice-171` (`G-171-1` bis `G-171-6`, `G-171-8`) — `slice-198`.

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `ErrorCode` führt `TENANT_CONTEXT_AMBIGUOUS`, `QUERY_ATTRIBUTE_NOT_INDEXED` und `PSEUDONYM_QUERY_UNSUPPORTED`
      mit KDoc, das die Stelle der Spezifikation nennt (`SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3); der Signaturstand
      nach `slice-147` führt sie, und liegt er schon, ist er nachgezogen.
- [ ] Je Code ein Szenario oder eine Schärfung eines Szenarios in `blf-testing` (`BLR-SC-02` für den Mandanten,
      `BLR-SC-12` für die Gleichheitsauswahl), grün gegen das vertragskonforme Double und rot gegen eine Verletzung, die
      es und nur die Szenarien färbt, die dieselbe Zusage prüfen oder deren Aufbau die Operation ruft; ein Code, den die
      Eingabe des Ports nicht auslösen kann, steht im Teil-Vermerk mit Träger statt als Fall.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | drei Einträge in `ErrorCode` nach `SPEC-302`, `SPEC-292`, `SPEC-238` Nr. 3 |
| `blf/testing/blf-testing/src/main` | update | `BLR-SC-02` (Mandant mehrdeutig) und `BLR-SC-12` (Gleichheitsauswahl); Teil-Vermerk des Ports |
| `blf/testing/blf-testing/src/test` | update | je Code eine Verletzung im Katalog `DrivingDefect`, Mengengleichheit in `DrivingViolationTest` |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche weitere Datei den Enum liest (Zuordnung zu einem Status, Vollständigkeitsprüfung gegen die Fehlertabelle),
ergänzt der Implementer nach `grep` auf `ErrorCode`; die Spezifikation führt die Zuordnung der drei Codes (400 bzw. 422)
in ihrer Fehlertabelle.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-171` liegt in `done/` (er ändert in `blf-testing` dieselben Szenarien und
denselben Katalog), und kein Slice, der dieselben Dateien in `blf-api` oder `blf-testing` ändert (`slice-173`,
`slice-198`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand die drei Codes
führt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Codes verlangen am Port Eingaben, Typen oder
  Signaturen, die über `Errors.kt` hinausgehen; der Slice teilt sich dann in den Enum und die Fälle.
- `in-progress` → `open` (blockiert — Carveout?): Die Spezifikation widerspricht sich bei einem der drei Codes
  (Status, Auslöser, Prüfreihenfolge); der Lauf nennt die Frage dem Architect, statt zu wählen.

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

- Ein Code lässt sich an der Eingabe des Ports nicht auslösen (etwa `PSEUDONYM_QUERY_UNSUPPORTED`, wenn die
  Gleichheitsauswahl keine Bereichs-, Teiltext- oder Sortierabfrage kennt); er steht als Teil-Vermerk statt als Fall —
  **Ausgang:** bei Closure.
- Eine Stelle, die jeden `ErrorCode` abbildet oder zählt (Zuordnung zu einem Status, Vollständigkeitsprüfung), kennt die
  drei Einträge nicht — **Ausgang:** bei Closure.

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
`G-171-7` trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): V-1 der Verifikation
von `slice-171` steht hier, nicht als „Vorschlag“; `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (offen): `G-171-7` steht
in `slice-171` als „Architect-Frage, Träger offen“ und nennt diesen Slice erst mit der Closure von `slice-171`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
