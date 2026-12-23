# Slice slice-619: Ereignis des Zurückschreibens mit den Ursachen seines Auftrags

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 b), d) und e) · `SPEC-402` Nr. 7 c) (2) und Nr. 9 c), d) — gelesen, nicht
geändert.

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

**Ziel:** Das Ereignis aus dem Zurückschreiben eines berechneten Werts nennt genau die Ursachen seines Auftrags. Die
Prüfung auf eigene Vorteile rechnet weiter mit allen Urhebern.

**Herkunft:**
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), Befund
neben dem Plan. `RecalculationRunner.writeCompared` übergibt an `ObjectWriteBack.write` die vereinigten Urheber der
Prüfung: Auftrag, offene Einträge und Vermerk, dazu `checked`. Dieselbe Menge geht in das Ereignis und in die
Folgeaufträge. `SPEC-386` Nr. 8 d) nennt für das Ereignis allein die Ursachen des Auftrags. Der Weg ohne Guard hält das
ein. Die Abweichung besteht seit Dezember 2026 und stammt nicht aus slice-582.

**Hinweis aus der Verifikation von slice-582 (V-5):** Weist die gemeinsame Prüfung der Attribute ohne Vermerk ab, nimmt
das Ereignis auch die Urheber der Vermerke anderer Attribute auf (`RecalculationRightCheck`, `causes()`). Kein Test hält
das: Ohne diese Urheber bleiben alle Tests grün. Zelle E7 hält das Ziel fest.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Prüfung und ihren Urhebern — sie folgt `SPEC-386` Nr. 8 b) und ist mit slice-582 belegt.
- Keine Änderung an der Urhebermenge des Attributs — sie hat eine eigene Regel (`SPEC-402` Nr. 7 c) (2)).
- Keine Korrektur schon geschriebener Ereignisse — es gibt noch kein Release, und mehr Urheber als nötig machen eine
  Prüfung strenger, nicht schwächer.
- Nicht zusammen mit [slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) — die Sache ist
  unabhängig, und jeder Slice wartet auf andere Antworten.
- Keine Änderung der Spezifikation — die Fragen in §6 beantwortet der Architect vor dem Start.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ereignis:** Das Ereignis des Zurückschreibens trägt die Einträge des Auftrags unverändert, ohne die der offenen
      Einträge, des Vermerks und der Eingaben, mit und ohne Guard gleich.
- [ ] **Folgen:** Folgeaufträge und offene Einträge aus dem Zurückschreiben tragen die Urheber nach der Antwort des
      Architects; eine Kette aus zwei Berechnungen verliert keinen Urheber, der für den Vorteil zählt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt`, `ObjectWriteBack.kt` | update | Urheber des Ereignisses und der Folgen getrennt übergeben |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRightCheck.kt` | update | `checked` am Ergebnis nach der Antwort auf Frage 2 |
| `blf/core/blf-engine/src/test/` (`ObjectWriteBackTest.kt`, `RecalculationRightCheckTest.kt`), `blf/testing/blf-testing/src/test/` (`RecalculationAuthorsTest.kt`) | update | Zellen E und K |
| `referenzanwendung/src/durchstich/` (`ModelRecalculationPostgresTest.kt`) | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, D `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| E1 | Auftrag von A, offener Eintrag von B an einer gelesenen Eingabe | Ereignis nennt A | vereinigte Menge im Ereignis | U |
| E2 | Bestehender Vermerk von C; Wert eines anderen Attributs wird geschrieben | Ereignis nennt A, nicht C | Urheber des Vermerks im Ereignis | U |
| E3 | Auftrag bekannt, offener Eintrag oder Vermerk mit `unknown` | Ereignis ohne `unknown` | `unknown` der Prüfung im Ereignis | U |
| E4 | Auftrag selbst mit `unknown`; mit `checked` und `onlyBy` am Eintrag | unverändert im Ereignis | Eintrag wird neu gebildet | U |
| E5 | Guard gebunden; kein Guard | gleiches Ereignis | nur ein Weg wird geändert | U |
| E6 | Abgewiesen: Attribut wird unbestimmt | Ereignis nennt A; Vermerk und Urhebermenge wie bisher | Vermerk verliert Urheber | U |
| E7 | Gemeinsame Prüfung weist ab; an einem anderen Attribut desselben Objekts steht ein Vermerk von C | Ereignis nennt A, nicht C; Vermerk von C unverändert | Urheber aller Vermerke im Ereignis | U |
| K1 | Attribut X fließt in Y; offener Eintrag von B an einer Eingabe von X; Y gibt B ein Recht | nach Antwort auf Frage 1, B zählt bei Y | Folgeauftrag ohne B | U |
| D1 | E1 gegen PostgreSQL, Ereignis aus der Outbox gelesen | Ereignis nennt A | wie E1 | D |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, aus dem dann geltenden Wortlaut.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegt in
`done/`, die Antworten auf die Fragen 1 und 2 in §6 stehen auf
`main` in `SPEC-386` Nr. 8 bzw. `SPEC-402` Nr. 9, und kein Slice
in `in-progress/` nennt in §3 `RecalculationRunner.kt` oder `ObjectWriteBack.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Folgen brauchen ein neues Feld am Auftrag oder am offenen Eintrag; der
  Speicherteil geht dann in einen eigenen Slice voraus.
- `in-progress` → `open` (blockiert): K1 verliert B auch mit der Antwort des Architects; dann ist die Festlegung selbst
  lückenhaft.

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

**Fragen an den Architect, vor dem Start zu beantworten:**

1. Nr. 8 d) regelt das Ereignis. Welche Urheber tragen die Folgeaufträge und offenen Einträge aus demselben
   Zurückschreiben? Tragen auch sie allein die des Auftrags, kann eine zweite Berechnung einen Urheber verlieren: Bs
   Änderung ist schon in X eingegangen, sein eigener Auftrag ändert X nicht mehr, und Y sieht ihn nicht.
2. Der Code setzt `checked` auch an Einträgen, die beim Zurückschreiben geprüft wurden. `SPEC-402` Nr. 9 c) nennt dafür
   allein die Änderung durch einen Command oder einen Lauf. Entfällt das?
3. Klarstellung zu `SPEC-004` j), aus slice-582: Der Satz nennt beim Festhalten des Berechnungsstands gesicherte und
   unbestimmt gesetzte Werte. Der Code hält ihn auch für ein Ergebnis fest, das ein Vermerk zurückhält; sonst könnte
   ein Auftrag eines älteren Stands später noch wirken (dort Zellen W13 und W14). Soll der Satz das zurückgehaltene
   Ergebnis nennen? Die Antwort ändert hier keinen Liefer-Punkt und hält den Start nicht auf; widerspricht sie dem
   Code, bekommt die Änderung einen eigenen Träger.

Risiken:

- Wird das Ereignis enger, ohne dass Frage 1 beantwortet ist, schwächt das die Prüfung auf eigene Vorteile. Der
  Start-Trigger hält das an — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dessen
Tests, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle E5).

Alle berührten Sub-Areas GF.
