# Slice slice-226: Verträge für Rechteprüfung, Modellprüfung und Zugriffsdaten festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 · `SPEC-386` · `SPEC-440` Nr. 5 · `SPEC-384` Nr. 5 ·
`SPEC-387` Nr. 9 · `SPEC-341` Nr. 1 h) · `SPEC-348` Nr. 7 · `SPEC-304` Nr. 1 · `SPEC-299` Nr. 2 ·
`SPEC-078` · `ARC-083` · `ARC-085`

**Verantwortlich:** Codex (Architect), Zweig slice-226

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation legt die sechs öffentlichen Modulverträge aus `SPEC-388` Nr. 1 mit Signaturen,
Mandanten- und Transaktionsbindung, Fehlerverhalten und verbindlichen Isolationsfällen fest.

Der [Plan-Review von Slice 191](../../../reviews/2026-12-07-slice-191.md#findings) hält in F-1 fest, dass
die Deklarationen im Entwurfszweig auf einem offenen Vertragsstand beruhen. Dieser Slice übernimmt die
Festlegung der Fragen G-191-1 bis G-191-6. Die sechs Modulverträge bleiben außerhalb der geschlossenen
Liste der Adapter-Ports nach `SPEC-279` Nr. 1.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- API-Deklarationen, Testkit-Einstiege und Fallausführung sind eine gemeinsame Lieferung von
  [`slice-191`](../done/slice-191-isolationsfaelle-der-vertraege-mit-daten-nach-der-spezifikation.md).
- Den Signaturstand, den vollständigen Abgleich der Port- und Vertragsverzeichnisse und die Anwenderdokumentation
  je Adapter-Port liefert
  [`slice-147`](../in-progress/slice-147-signaturstand-und-vollstaendigkeit-des-pruefaufbaus.md).
- Produktive Umsetzungen und Verdrahtung gehören zu `wave-004-kern` und `wave-005-iam`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `SPEC-388` Nr. 1 legt Operationen, Parameter, Ergebnis- und Fehlertypen, Geltungsraum und Lebensdauer
      für alle sechs Verträge fest. Die fachlichen Querverweise halten dieselben Aufrufphasen und Eingaben fest.
- [x] `SPEC-304` Nr. 1 hält die anwendbaren Fälle mit Orakeln und Gegenproben je Vertrag. `SPEC-299` Nr. 2
      und `SPEC-078` halten Registrierung und Berichtskennung der Modulverträge fest.
- [x] `make gates` grün.
- [x] Fachlicher Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [Spezifikation](../../../../spec/specification.md) | update | Vertragsform, fachliche Querverweise und Fallzuordnung |
| [Architektursicht](../../../../spec/architecture.md) | update bei Bedarf | Komponenten und Aufrufphasen angleichen |

- Beim Guard frühes Öffnen und späten Vergleich in derselben Transaktion sowie Personenauflösung und
  Änderungsprojektionen für Objekt-, Rollen-, Zuweisungs- und Zugriffsänderungen festlegen.
- Beim Compiler die Entgegennahme eines Kandidaten und den bereits entgegengenommenen Modellstand in
  Mandant und Installation bestimmen. Für die Vorschau die vorberechneten Werte und die gemeinsame
  Aufwandsgrenze des Aufrufers festlegen.
- Für die drei Zugriffsquellen Eingaben, fachliche Datentypen, Abwesenheit und den Umfang von Zahl und
  Ruhekennzeichen festlegen. Fälle für Bindung an A und B und für fremde gegenüber unbekannten Kennungen
  zuordnen. Die Schreibfreiheit der Vorschau erhält ein eigenes Orakel. `ISO-10` bleibt beim `PolicyQueryPort`.
- Die Vertragskennungen erhalten eine eigene Registrierung im gemeinsamen Prüfaufbau. Der Fehler bei fehlender,
  doppelter oder falsch zugeordneter Kennung ist je Verzeichnis festgelegt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Zuschnitt aus F-1 ist durch die Aufnahme dieses Slices in
`wave-002-ports` festgelegt. Die Zuständigkeit für den Architect-Auftrag ist benannt, und der WIP-Platz ist frei.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen brauchen voneinander unabhängige
  Architekturentscheidungen und lassen sich nicht gemeinsam fachlich prüfen.
- `in-progress` → `open` (blockiert): Der fachliche Review ergibt einen Konflikt mit einer verbindlichen
  Vorgabe für einen Verbraucher, und die dafür nötige Entscheidung steht aus.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die verbindlichen Festlegungen liegen mit fachlichem Review auf `main`. DoD und Gate-Nachweis sind vollständig,
und die Closure-Notiz enthält den Lerneintrag. Der Wiederantritt von `slice-191` setzt diesen Slice in `done/` voraus.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Änderungsprojektion, Akteursauflösung oder Aufwandsbudget lassen sich am Verbraucherpfad nicht eindeutig
  ablesen — **Ausgang:** entfallen. `SPEC-388` Nr. 1 a), b) und d) sowie `SPEC-348`, `SPEC-386` und
  `SPEC-404` legen Projektionen, prüfbare Urhebereinträge und das gemeinsame Budget fest. Die fachliche
  [Verifikation](../../../reviews/2026-12-07-slice-226-verifikation.md#dod-konformität) belegt die Kopplungen.
- Die Registrierung der Modulverträge lässt die Vollständigkeit des Adapter-Port-Katalogs mehrdeutig werden —
  **Ausgang:** entfallen. `SPEC-388` Nr. 1 f) und `SPEC-299` Nr. 2 binden getrennte Verzeichnisse und Exit `2`.
  Die [Nachschau](../../../reviews/2026-12-07-slice-226-review-r2.md#negativbefunde) belegt die Zuordnung im
  Bericht. Die Implementierung des vollständigen Verzeichnisabgleichs liegt bei `slice-147`.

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

- **Was hat funktioniert:** Die Spezifikation bindet die sechs Verträge an die Aufrufphasen ihrer Verbraucher.
  Die Fallzuordnung hält `ISO-01` je Modulvertrag, `CVP-CT-01` für die Schreibfreiheit der Vorschau und
  `ISO-10` beim `PolicyQueryPort`. ARC-083 und ARC-085 zeigen die Komponenten und Aufrufphasen.
- **Was ging anders als geplant:** Der Erstreview fand fehlenden Prüfstatus je Urhebereintrag, unvollständige
  Scope-Gegenproben und eine mehrdeutige Berichtskennung. Der Spec-Commit `04e3b926` schließt F-1 bis F-3.
  Die unabhängige Nachschau nennt ihn, und der Verifier-Nachtrag schließt V-1 nach Workflow-Stand `39d98b65`.
- **Beleg:** `make gates` Exit 0 auf dem verifizierten Spec-Commit `04e3b926` mit Vorgänger `0be9abda`
  und nach Integration auf `main` `536010c8`. Die Vertragsprüfung auf dem Spec-Stand übernahm vorhandene
  Berichte aus Stempeln. Die neuen Fälle führt `slice-191` aus.
  Für den Spezifikations- und Dokumentationsdiff gilt die Ausnahme nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
  Eine Endnutzer-Validierung einer ausführbaren Implementierung ist für die Spec-Lieferung nicht anwendbar.
- **Berichte:** [Erstreview](../../../reviews/2026-12-07-slice-226-review.md),
  [Nachschau](../../../reviews/2026-12-07-slice-226-review-r2.md),
  [Verifikation](../../../reviews/2026-12-07-slice-226-verifikation.md) und
  [Verifikation, Nachtrag](../../../reviews/2026-12-07-slice-226-verifikation-r2.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Wo ein Vertrag einen
  widersprüchlichen Transaktions- und Mandantenkontext vor dem ersten Datenzugriff abweist, hält sein Pflichtfall
  beide Angaben bewusst gegeneinander. Das Orakel hält Fehlertyp, Abweisung ohne Kennungen und den
  ausbleibenden Datenzugriff.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt den Beleg zu F-2.
  F-1 und F-3 sind als behobene Einzelfunde in Review und Nachschau belegt.
  [Registerbeleg](../observations/BEO-ALL/pflichtfall-widerspricht-der-zusage/evidence/slice-226.md)
- **Folge-Slices:** `slice-191` liefert die API, Fixtures und Vertragsfälle. `slice-147` liefert den vollständigen
  Verzeichnisabgleich und den Signaturstand. Die ersten produktiven Anschlüsse behalten ihre Träger in
  `wave-004-kern` und `wave-005-iam`.
- **Risiken aus §6:** Beide entfallen auf der Ebene des Spezifikationsvertrags. Die zugehörigen ausführbaren
  Nachweise tragen die genannten Folge-Slices.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` und `BEO-ALL/plan-nach-code`
betreffen die Reihenfolge. Die Lücken haben hier einen Träger, und die technische Festlegung ist Voraussetzung
für die Wiederaufnahme des Entwurfszweigs. `BEO-ALL/lesart-ohne-kennzeichnung-im-text` betrifft Kandidaten,
Orakel und Fehlerformen. Der fachliche Review prüft die Festlegungen vor der Bindung der API.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
