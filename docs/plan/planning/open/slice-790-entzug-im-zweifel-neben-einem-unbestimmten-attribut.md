# Slice slice-790: Entzug im Zweifel neben einem unbestimmten Attribut ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Slice liegt vor dem
ersten Release in `done/`; `wave-004-kern` schließt ohne ihn, und er wartet nicht auf deren Closure.

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7 ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 1, 4 und 5

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (4) und (7) und h) zwölftens · `SPEC-124` (`results`) · `SPEC-441` Nr. 4
f) · `SPEC-462` Nr. 3 und 4 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liest der gesperrte Stand N ein unbestimmtes berechnetes Attribut und die Ereignisgrundlage O daneben eine
offene Position, entzieht der Prozess im Zweifel wie sonst auch, statt den Versuch scheitern zu lassen; ebenso schon am
`EVALUATE_RULE`.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-648-plan-review.md), F-1): aus
[slice-648](../done/slice-648-entzug-im-zweifel.md), dazu C15 aus
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md). Ob O das Attribut aus der Ereignisversion
trägt, sagt erst die Abfrage aus [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md).

**Ist:** Bei einem unbestimmten Attribut neben eigenen Schreibungen scheitert der Versuch; ein Recht entsteht nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Entzug im Zweifel ohne unbestimmtes Attribut und keine Suche nach möglichen Wegen —
  [slice-648](../done/slice-648-entzug-im-zweifel.md).
- Kein berechnetes Attribut, das selbst auf O offen ist, und keine Quellmengen —
  [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).
- Kein Warten auf eine Neuberechnung selbst — [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md)
  baut es; hier geht es dem Entzug im Zweifel vor (Z18).
- Keine Urheber je Beitrag eines Vermerks und kein Warten mit Frist —
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Wert auf O:** O trägt das Attribut aus der Ereignisversion, wenn keine von der Instanz geschriebene Position in
      es eingeht (C15).
- [ ] **Entzug:** Neben einem auf N unbestimmten Attribut wirkt der mögliche Entzug, ohne einen gescheiterten Versuch zu
      zählen; auch am `EVALUATE_RULE`. Steht noch eine Neuberechnung aus, wartet er (Z10 bis Z12, Z18).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessStandwahl.kt` (`blf-process`) | update | Wahl bei unbestimmtem Attribut auf N; Wert von O mit der Abfrage aus [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) |
| `ProcessCommandStep.kt`, `ProcessKernel.kt`, `ProcessStepAudit.kt`, `ProcessFieldEvidence.kt` (`blf-process`) | update | Eingang am `EVALUATE_RULE` bei nicht leerer Liste, Resultat ohne `decisionId`, Audit, Herkunft des Befehls |
| neue Klasse in `blf-process` (Tests) | neu | Zellen der Stufe Unit |
| `ProzessEreignisgrundlageDurchstichTest.kt` | update | Z10 |
| `docs/user/auftraege-und-warteschlangen.md` | update | Entzug bei unbestimmtem Attribut |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Nummern aus [slice-648](../done/slice-648-entzug-im-zweifel.md) und
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); O ist die Ereignisgrundlage, N der gesperrte
Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z10 | N liest `k` unbestimmt und ergibt keinen Befehl, O liest `k` aus der Ereignisversion und dazu eine offene direkte Position; die fremde Änderung stammt a) von der betroffenen Person, b) allein von einem Dritten; c) kein möglicher Entzug | a) und b) Entzug im Zweifel ohne gescheiterten Versuch, a) mit einer Folgeinstanz, b) ohne; c) `FAILED` mit `PROVENANCE_MISSING` | Unit; E2E für a) | der erste Ausgang nach (5) wird mit N versucht; der Versuch scheitert vorher; Folgeinstanz immer oder nie |
| Z11 | wie Z10 am `EVALUATE_RULE`; danach der `APPLY_COMMAND` (zwölftens: Ergebnis ohne `decisionId`) | Resultat des Wegs ohne `decisionId` und `processBasis`, Beleg `NOT_EVALUATED`, kein Decision Trace mit Ergebnis, `REVOKED_IN_DOUBT` am Commit; kein `PROVENANCE_MISSING`; der Befehl wertet beide Kandidaten neu aus, seine Herkunft nennt die `commandId` | Unit | eine Kennung wird erzeugt; das Resultat gilt als fehlende Herkunft oder als Grundlage der Wahl |
| Z12 | wie Z10, der Entzug höbe ein Verbot zu Gunsten einer Person auf, die allein am Vermerk von `k` steht | `FAILED`, keine Wirkung | Unit | die Urheber des Vermerks fehlen |
| Z18 | wie Z10 a), der Aktivierungsauftrag für die Regel von `k` ist offen; je am `EVALUATE_RULE` und am `APPLY_COMMAND`; danach fertig und `k` bestimmt | wartet ohne Entzug und ohne gezählten Versuch; danach Wahl mit dem neuen Wert | Unit | der Entzug im Zweifel geht dem Warten vor |
| C15 | N liest `k` unbestimmt, je am `EVALUATE_RULE` und am `APPLY_COMMAND`: a) die Instanz schrieb allein Positionen, die nicht in `k` eingehen; b) Gegenprobe: eine geschriebene Position geht ein, unmittelbar bzw. über ein Zwischenattribut | a) O trägt `k` aus der Ereignisversion, der Entzug wirkt wie bei leerer Liste, am `EVALUATE_RULE` mit `decisionId` der Auswertung auf O; b) der Versuch scheitert wie bisher, kein Entzug und kein Recht (bis [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md)) | Unit | jeder Eintrag lässt den Versuch scheitern; die Liste wird nicht geprüft; nur unmittelbare Eingänge zählen; allein `APPLY_COMMAND` gebaut |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a) (4): Attribut aus der Ereignisversion trotz eigener Schreibungen | C15; geht eine geschriebene Position ein: Ausnahme, [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) |
| (4): eine geschriebene Position geht ein | C15 b) bis [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md); danach dort |
| (7) Satz 1: „und ist nach (4) nicht zu warten“ | Z18; das Warten selbst: [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) |
| (7): N ohne Befehl, erster Punkt der Ausgänge gilt nicht, zweiter und dritter gelten; kein gescheiterter Versuch | Z10 bei offener direkter Position; bei offenem Attribut [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) C13, C14 |
| (7): Regelschritt im Zweifel, Resultat ohne `decisionId`, `NOT_EVALUATED`, kein Decision Trace mit Ergebnis, Audit; Resultat ist keine Grundlage der nächsten Wahl; `SPEC-462` Nr. 3 und 4 | Z11 |
| (7): Urheber des Vermerks für d) | Z12; je Beitrag und offenem Eintrag [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B4 |
| `SPEC-401` Nr. 4 h), zwölftens, „nennen keine `decisionId`“ | Z11 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zwölftens“, Teil „eine `decisionId` ohne Auswertung entsteht“ (`make test`) | Z11 |
| DoD Wert auf O / Entzug | C15 / Z10 bis Z12, Z18 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-648](../done/slice-648-entzug-im-zweifel.md),
[slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt) und
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) liegen in `done/`. Kein Slice in `in-progress/`
nennt in §3 `ProcessStandwahl.kt`, `ProcessCommandStep.kt` oder `ProcessKernel.kt` (Ort: die Pläne in `in-progress/`).
Das [Planreview](../../../reviews/2026-12-25-slice-790-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau
nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-648, slice-642 und slice-767.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) beginnt und bevor das erste Release erscheint.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Z11 geht als eigener Slice zum `EVALUATE_RULE`, direkt danach.
- `in-progress` → `open` (blockiert): Der Prozessnachweis (`make process-proof-check`) lässt den Weg von O nicht zu,
  ohne eine festgelegte Form zu ändern.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Entzug im Zweifel nimmt eine Rolle, die bei sofortiger Verarbeitung geblieben wäre. Das ist so entschieden; der
  Re-Evaluierungs-Trigger der
  [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) beobachtet es —
  **Ausgang:** bei der Closure.
- `SPEC-123` ließ zwei Lesarten zu, welcher Grund an einem `EVALUATE_RULE` steht, wenn erst der spätere Entzug eine
  hinzugekommene Identität betrifft (Review von slice-651, F-4). Seit dem 2026-12-24 legt `SPEC-123` es fest:
  `UNDETERMINED_ATTRIBUTE` am `EVALUATE_RULE`, `ADDED_IDENTITY` am Befehl; gebaut ist es so. Dieser Slice baut
  `REVOKED_IN_DOUBT` in dieselbe Rangfolge — **Ausgang:** entfallen, der Satz ist klargestellt.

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process` und die
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
