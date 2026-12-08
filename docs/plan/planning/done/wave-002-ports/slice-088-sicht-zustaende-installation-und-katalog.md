# Slice slice-088-sicht-zustaende-installation-und-katalog: Zustände von Installation und Katalog in der Sicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung).

**Berührte Spec-Stellen:** `SPEC-301` Nr. 1 und Nr. 2 · `SPEC-027` · `SPEC-008` · `SPEC-347` Nr. 2 d) · `ARC-073` ·
`ARC-025` · `ARC-090` · `SPEC-041` f) und g) · `SPEC-301` Nr. 3 d), Nr. 5 und Nr. 7 · `SPEC-347` Nr. 3 bis Nr. 6

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-088.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Sicht zeigt als Zustandsdiagramme den Mandanten (`ARC-073`), den Lifecycle eines Regelpakets (`ARC-025`)
und die Öffnung des Startzustands (`ARC-090`) und verweist auf die Abschnitte, die sie festlegen.

**Herkunft:** Der Abgleich in §3 von `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` fand die
Lücke; die Sicht führt für diesen Gegenstand kein Diagramm. Bis dahin sagt die Sicht zu `ARC-073`, die Zustände eines
Mandanten stünden in der Spezifikation.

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

- [x] **Mandant.** Ein Zustandsdiagramm an `ARC-073` zeigt `ACTIVE`, `SUSPENDED`, `DELETION_PENDING` und `DELETED` mit
  den Übergängen der Tabelle in `SPEC-301` Nr. 2 und nennt den Abschnitt.
- [x] **Regelpaket.** Ein Zustandsdiagramm an `ARC-025` zeigt `DRAFT`, `PUBLISHED` und `RETIRED` mit den Übergängen
  nach `SPEC-027` und `SPEC-008`.
- [x] **Öffnung.** Ein Zustandsdiagramm an `ARC-090` zeigt `OPEN` und `CLOSED` der Öffnung des Startzustands nach
  `SPEC-347`.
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
| `spec/architecture.md` | update | drei Zustandsdiagramme samt Verweisen auf die Abschnitte |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

- Vor jedem Diagramm wird der Abschnitt der Spezifikation vollständig gelesen; was er zu einem Zustand, Übergang oder
  Anfangszustand offen lässt, ist eine Lücke und kein Diagramminhalt.
- Die Diagramme folgen der Form der vorhandenen Zustandsdiagramme und Sequenzen der Sicht (Mermaid, Zeilen ≤ 120
  Zeichen).

**Stand der Umsetzung:** Die drei Diagramme stehen in `spec/architecture.md`: der Mandant im Abschnitt
Mandantenfähigkeit (vor dem Sequenzdiagramm der Mandantenverwaltung), das Regelpaket als eigener Unterabschnitt vor dem
Weg der Telemetrie, die Öffnung im Abschnitt Identitäten (nach dem Sequenzdiagramm der Zuordnung). Gelesen wurden
`SPEC-301` Nr. 2 bis Nr. 5, `SPEC-027`, `SPEC-008`, `SPEC-041` f) und g) sowie `SPEC-347` Nr. 2 bis Nr. 6; die Prosa
unter jedem Diagramm verlinkt sie in der Form von `slice-077`.

- Mandant: `CREATE`, `SUSPEND`, `RESUME`, beide `REQUEST_DELETION`, `CANCEL_DELETION` und `DELETE_DUE` mit ihren
  Bedingungen aus der Tabelle in `SPEC-301` Nr. 2; `DELETED` bleibt ohne Ausgang, wie die Spezifikation es führt.
- Regelpaket: `DRAFT` entsteht mit der Entgegennahme (`SPEC-027`, `SPEC-041` g)), `PUBLISHED` mit `activate`, `RETIRED`
  durch die Aktivierung eines späteren Stands; kein weiterer Übergang gezeichnet.
- Öffnung: `OPEN` mit `open`, `CLOSED` mit `close` und mit dem Restore nach `SPEC-347` Nr. 6. Der Ablauf von `until`
  ist kein Übergang des Datensatzes, den die Spezifikation nennt; er steht als Wirkungsende in der Prosa, nicht im
  Diagramm.
- Der Zustand des Datensatzes nach `until` ist in `SPEC-347` Nr. 6 festgelegt: Er bleibt `OPEN`, bis `close` oder der
  Restore ihn auf `CLOSED` setzt. Die Sicht zeichnet keinen Übergang für den Ablauf; er steht als Wirkungsende in der
  Prosa. Nachgezogen nach dem Review: der Restore-Übergang des Mandanten (`SPEC-301` Nr. 7) und das Wirkungsende der
  Öffnung; der Frische-Marker der Sicht steht auf dem Tag der Änderung.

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

- Die Diagramme veralten, wenn sich Zustände oder Abläufe in der Spezifikation ändern. —
  **Ausgang:** weiter offen. Im Review und in der Verifikation sind zwei Fälle dieser Art
  aufgefallen (F-1, F-2) und eingearbeitet; kein Gate liest Zustände oder Kanten. Das trägt
  das Beobachtungs-Register mit `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation`.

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

- **Was hat funktioniert:** Der Abgleich jeder Kante gegen die Tabelle in `SPEC-301` Nr. 2, `SPEC-027` und
  `SPEC-347` im Review und in der Verifikation; alle drei Liefer-Punkte sind bestätigt, `make architecture-check` und
  `make docs-check-host` melden 0 Befunde. Die Lücke zum Zustand nach `until` schloss die Spezifikation selbst, nicht
  die Sicht.
- **Was ging anders als geplant:** Die Sicht war an zwei Stellen schmaler oder weiter als die Spezifikation: Der
  Restore-Übergang des Mandanten (`SPEC-301` Nr. 7) fehlte und die Prosa schloss ihn aus (Review F-1, Verifikation V-1:
  Bedingung zu eng); die Prosa zur Öffnung machte den Neustart zum Ende der Wirkung (F-2). Der Kopf des Plans blieb
  zweimal hinter dem Diff (F-5, V-2). Alle Befunde sind eingearbeitet. V-3 (INFO, „Installationsverwalter“ ohne
  Definition in der Spezifikation) bleibt als Altbestand-Begriff der Sicht stehen, ohne Träger: Er trägt keine
  Aussage, die die Spezifikation anders sagt.
- **Doku-Update in `docs/user/`:** nicht anwendbar. Die Sicht zeichnet Zustände nach, die die Spezifikation schon
  festlegt, und ändert kein Verhalten; die Nutzerdokumentation hat nichts nachzuziehen.
- **Steering-Loop-Eintrag:** Geschärfte Regel, nicht verkörpert: Wer eine Aussage der Form „nur diese Übergänge“ in die
  Sicht schreibt, hält sie gegen *alle* Nummern des Abschnitts der Spezifikation, nicht gegen die Tabelle allein; und
  der Kopf des Plans (Bezug, Berührte Spec-Stellen) wird mit §3 „Gelesen wurden“ abgeglichen, bevor der Slice
  in Review geht. Die Klasse „Kopf des Plans hinter dem Diff“ tritt zum dritten Mal auf (`slice-076` F-4 und F-5,
  hier F-5 und V-2); der Zähler des Registers zählt Dateien und steht nach dieser Closure auf zwei, die Schwelle 3
  ist nach dem Register nicht erreicht. Kein Eintrag nach `state.md`, kein Zähler gesetzt.
- **Beobachtungs-Register (`../observations/`):** drei Belege nach vorhandenen Klassen, keine neue:
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-5, V-2),
  `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation` (F-1, F-2, V-1),
  `BEO-ALL/spec-luecke-ohne-traeger-diagramm-schweigt` (F-3; die Lücke ist durch die Spezifikation geschlossen).
  Je eine Datei `evidence/slice-088.md`.
- **Folge-Slices:** keiner; kein Befund bleibt offen.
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
