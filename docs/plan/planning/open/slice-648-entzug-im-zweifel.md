# Slice slice-648: Entzug im Zweifel ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7 ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 1, 4 und 5

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (5) und (7), d) bis f), h) dritter Fall und zwölftens ·
`SPEC-124` (`results`) · `SPEC-441` Nr. 4 f) · `SPEC-462` Nr. 3 und 4 · `SPEC-123` (`REVOKED_IN_DOUBT`) —
gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Hätte die Ereignisgrundlage O bei irgendeinem Wert der offenen Position zu einem Entzug geführt, entzieht
der Prozess, statt zu enden. Eine Person kann einen fälligen Entzug damit nicht verhindern, indem sie danach eine
Eingabe löscht oder ändert. Das Audit nennt den Grund `REVOKED_IN_DOUBT`.
Das gilt auch, wenn N ein unbestimmtes Attribut liest und schon am `EVALUATE_RULE`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine anderen Befehle im Zweifel: Ein `UPDATE_OBJECT` wirkt nicht im Zweifel, auch wenn es etwas einschränkt
  (`SPEC-401` Nr. 4 a) (5)).
- Keine offenen berechneten Attribute — [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md);
  hier entsteht die offene Position aus einer direkten Eingabe, auch neben einem unbestimmten Attribut auf N.
- Kein Wiederherstellen einer im Zweifel entzogenen Rolle: Das macht die Folgeinstanz, wenn die Regel sie ergibt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entzug:** Der erste mögliche `END_ASSIGNMENT` oder `DELETE_RELATION` mit bestehendem Ziel wirkt, auch hinter
      Warteschritten, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`; Vorbereitung, Wegwechsel und
      Folgeinstanz folgen `SPEC-401` Nr. 4 d) bis f).
- [ ] **Audit:** Jeder Commit, der diesen Weg wählt oder ausführt, nennt `REVOKED_IN_DOUBT` vor jedem anderen Grund.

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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`, die Suche nach möglichen Befehlen aus [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) | update | zweiter Ausgang |
| `ProcessWegwechsel.kt`, `ProcessCommandStep.kt`, `ProcessKernel.kt`, `ProcessStepAudit.kt` (`blf-process`) | update | Weg zum Warteschritt, Ausführung, Grund |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AuditProcessSelection.kt`, `tools/repo/ports/signaturstand.txt` | update | neuer Grund |
| `ProcessStandwahlTest.kt`, `ProcessWegwechselTest.kt`; neue Klasse für Z1 bis Z13 | update / neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zelle Z1 |
| `docs/user/betrieb-audit.md`, `docs/user/auftraege-und-warteschlangen.md` | update | Bedeutung des Grunds und was zu prüfen ist |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 10 Kotlin-Dateien.

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z1 | Fall drittens aus Nr. 4 h): Pfadobjekt gelöscht, N entzieht nichts mehr, O könnte entziehen | Rolle endet, `REVOKED_IN_DOUBT`, eine Folgeinstanz | Unit, E2E | Instanz hält |
| Z2 | möglicher Entzug hinter einem Warteschritt | Weg zum Warteschritt mit diesem Grund; nach dem Ereignis Entzug mit diesem Grund, genau einmal | Unit | nur der unmittelbar nächste Befehl zählt; Grund fehlt beim zweiten Commit |
| Z3 | zwei mögliche Entzüge, der erste ohne bestehendes Ziel; beide mit Ziel | der zweite; der aus `then` | Unit | erster ohne Prüfung; `otherwise` zuerst |
| Z4 | kein möglicher Entzug mit bestehendem Ziel | `FAILED` mit `PROVENANCE_MISSING` | Unit | `REVOKED_IN_DOUBT` ohne Wirkung |
| Z5 | ein Feld des Entzugs liest die offene Position | `FAILED` | Unit | Ziel wird aus dem heutigen Wert gebildet |
| Z6 | möglicher Befehl ist `UPDATE_OBJECT` | `FAILED` | Unit | jeder einschränkende Befehl wirkt |
| Z7 | `BRANCH`, der nicht von der offenen Position abhängt, führt vom Entzug weg | kein Entzug | Unit | jeder `BRANCH` nimmt beide Ziele |
| Z8 | Entzug hebt ein Verbot zu Gunsten eines Urhebers von O bzw. allein von N auf | `FAILED`, keine Wirkung, die Abweisung im Audit | Unit | Prüfung entfällt; nur Urheber von O zählen |
| Z9 | Auditereignis zu Z1 und Z2 | `candidate` ist O, kein Wert, keine Urheberliste; Hashes bestehender Ereignisse unverändert | Unit | Grund nach c) steht darin; Wert steht darin |
| Z10 | N liest `k` unbestimmt und ergibt keinen Befehl, O liest `k` aus der Ereignisversion und dazu eine offene direkte Position; möglicher Entzug; keiner | Entzug im Zweifel ohne gescheiterten Versuch; `FAILED` mit `PROVENANCE_MISSING` | Unit, E2E | der erste Ausgang nach (5) wird mit N versucht; der Versuch scheitert vorher |
| Z11 | wie Z10 am `EVALUATE_RULE`; danach der `APPLY_COMMAND` (zwölftens: Ergebnis ohne `decisionId`) | Resultat des Wegs ohne `decisionId` und `processBasis`, Beleg `NOT_EVALUATED`, kein Decision Trace mit Ergebnis, `REVOKED_IN_DOUBT` am Commit; kein `PROVENANCE_MISSING`; der Befehl wertet beide Kandidaten neu aus, seine Herkunft nennt die `commandId` | Unit | eine Kennung wird erzeugt; das Resultat gilt als fehlende Herkunft oder als Grundlage der Wahl |
| Z12 | wie Z10, der Entzug höbe ein Verbot zu Gunsten einer Person auf, die allein am Vermerk von `k` steht | `FAILED`, keine Wirkung | Unit | die Urheber des Vermerks fehlen |
| Z13 | wie Z1, der einzige mögliche Entzug liegt hinter `INVOKE_ACTIVITY`; ebenso hinter `EMIT_EVENT`; das Ziel besteht | `FAILED` mit `PROVENANCE_MISSING`; kein Entzug, die Activity läuft nicht, kein Ereignis entsteht | Unit | die Suche läuft über eine Activity oder `EMIT_EVENT` hinweg |
| Z14 | a) beide möglichen Wege ergeben an der Position denselben Wert (O16 c) aus [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md)); b) mehrere zusammenlaufende `BRANCH` vor dem möglichen Entzug (O18 dort) | a) kein Entzug im Zweifel; b) der Entzug wird gefunden und wirkt genau einmal | Unit | a) Position gilt als offen; b) Suche je Weg |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (5) „Entzug im Zweifel“ Satz 1: bei irgendeinem Wert, auch über Warteschritte, nicht aber hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`, kein Feld liest eine offene Position | Z1, Z2, Z5, Z13 |
| Satz 2: abhängiger `BRANCH` nimmt beide Ziele, jeder andere folgt O | Z1, Z7 |
| Satz 3 und 4: Reihenfolge und bestehendes Ziel; ohne Ziel der nächste Punkt | Z3, Z4 |
| Satz 5: Vorbereitung, Wegwechsel, Folgeinstanz; Grund im Audit | Z1, Z2, Z8, Z9 |
| Satz 6: Urheber von O und N | Z8 |
| dritter Ausgang: `UPDATE_OBJECT` wirkt nicht im Zweifel; Abweisung nach d) | Z6, Z8 |
| `SPEC-401` Nr. 4 a) (5): beide Wege mit demselben Wert sind nicht offen; Suche je Schritt höchstens einmal | Z14 |
| `SPEC-401` Nr. 4 h), drittens, letzter Satz | Z1 |
| (7): N ohne Befehl, erster Punkt der Ausgänge gilt nicht, zweiter und dritter gelten; kein gescheiterter Versuch | Z10 bei offener direkter Position; bei offenem Attribut [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) C13, C14 |
| (7): Regelschritt im Zweifel, Resultat ohne `decisionId`, `NOT_EVALUATED`, kein Decision Trace mit Ergebnis, Audit; Resultat ist keine Grundlage der nächsten Wahl; `SPEC-462` Nr. 3 und 4 | Z11 |
| (7): Urheber des Vermerks für d) | Z12; je Beitrag und offenem Eintrag [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B4 |
| `SPEC-401` Nr. 4 h), zwölftens, „nennen keine `decisionId`“ | Z11 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zwölftens“, Teil „eine `decisionId` ohne Auswertung entsteht“ (`make test`) | Z11 |
| `SPEC-123`: Grund an jedem Commit, Vorrang, keine Werte, bestehende Hashes | Z2, Z9 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Möglicher Entzug hinter einem Warteschritt …“ (`make test`) | Z2, Z3, Z5, Z6 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Entzug im Zweifel hebt ein Verbot … auf“ (`make test`) | Z8 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht …“, Ausgang „möglicher Entzug von O“ (`make test`, `make e2e-embedded`) | Z1 |
| DoD Entzug / Audit | Z1 bis Z8, Z10 bis Z14 / Z1, Z2, Z9, Z11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) liegen in
`done/`, und kein Slice in `in-progress/` nennt in §3 `ProcessStandwahl.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Z2 geht als eigener Slice zum Warteschritt, vor
  [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).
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

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
