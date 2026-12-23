# Slice slice-618: Neu geschriebene Eingaben eines Vermerks festhalten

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
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 a) (1) und (2), Nr. 9 c) · `SPEC-402` Nr. 7 c) (2) und Nr. 8 · `SPEC-348`
Nr. 5 · `SPEC-399` (`POL-E2E-047`, letzter Teil) — gelesen, nicht geändert.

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

**Ziel:** Ist ein berechneter Wert wegen eines Vorteils unbestimmt, wird er wieder bestimmt, sobald Unbeteiligte alle
Eingaben des Vermerks neu geschrieben haben. Dafür setzt jede Änderung an einer solchen Eingabe die Angabe `rewritten`
in derselben Transaktion.

**Herkunft:**
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), Zelle E5
und §6. Der Hauptcode liest und speichert `rewritten`, setzt es aber nirgends auf wahr. Ein Vermerk mit Eingaben endet
deshalb heute allein, wenn die Berechnung wieder den letzten bestimmten Wert ergibt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ende des Vermerks selbst —
  [slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) baut die
  Prüfung nach Nr. 9 a) (2); hier entsteht allein ihre Eingangsangabe.
- Kein Bestätigen unbestimmter Werte — eigener Rückweg,
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Kein Vermerk des Verwerfens — er hat keine Eingaben,
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md).
- Nicht das ganze Szenario `POL-E2E-047` — Kampagne und Austritt entstehen später,
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
- Keine Änderung der Spezifikation — die Fragen in §6 beantwortet der Architect vor dem Start.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Setzen:** Eine festgeschriebene Änderung einer Eingabe auf einen anderen Wert und das Anlegen oder Entfernen
      der genannten Relation setzen `rewritten`, wenn kein Handelnder dieselbe Person wie ein Urheber des Vermerks ist.
      Das gilt auf jedem Schreibweg der Engine und in derselben Transaktion.
- [ ] **Zurücknehmen:** Ändert danach ein Urheber des Vermerks die Eingabe, ist `rewritten` wieder falsch. Derselbe Wert
      ändert nichts.
- [ ] **Nachweis:** In `make e2e-embedded` werden B, D, E und F aus `POL-E2E-047` nach dem Neuschreiben aller Eingaben
      wieder bestimmt; die Urhebermenge behält `unknown`. Dazu eine rote Mutation.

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectMutationHooks.kt` | update | gemeinsame Stelle aller Schreibwege, dort die Angabe setzen und zurücknehmen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationBlockNotes.kt`, `RecalculationBlockAccess.kt` | update | Vermerke zu einer geänderten Eingabe finden und mit Versionsvergleich schreiben |
| `blf/core/blf-engine/src/test/`, `blf/testing/blf-testing/src/test/` (`RecalculationBlockJobsTest.kt`, `BlockBaselineWorld.kt`) | update | Zellen N, R und S |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Zelle S2 |
| `referenzanwendung/src/durchstich/` | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| N1 | Unbeteiligter ändert ein Eingabeattribut auf einen anderen Wert | `rewritten` wahr | Angabe wird nicht gesetzt | U |
| N2 | Unbeteiligter schreibt denselben Wert, auch in anderer Kodierung | unverändert | jeder Schreibvorgang zählt | U |
| N3 | Relation derselben Quelle zum selben Ziel angelegt; entfernt; zu einem anderen Ziel | wahr; wahr; unverändert | Ziel wird nicht verglichen | U |
| N4 | Handelnder ist Urheber: derselbe Principal, zweiter Principal derselben Person, Dienstidentität derselben Person | unverändert | allein der Principal wird verglichen | U |
| N5 | Mehrere Handelnde, einer davon Urheber | unverändert | allein der erste wird geprüft | U |
| N6 | Schreibwege: Objektbefehl, Relationsbefehl, Prozessbefehl, Zurückschreiben eines berechneten Attributs, erneut angewendete Löschung | je Weg wie N1 bzw. N3 | ein Weg übergeht die Angabe, je Weg eine | U |
| N7 | Zwei Vermerke mit derselben Eingabe; Vermerk an einem anderen Objekt; anderer Mandant | jeder betroffene Vermerk; der fremde Mandant nicht | allein der erste Vermerk; Mandant übergangen | U |
| N8 | Pseudonymisierte Eingabe: gleicher und anderer Wert, auch nach einem Schlüsselwechsel | unverändert; wahr | gespeicherte Formen werden verglichen | U |
| R1 | Nach N1 ändert ein Urheber des Vermerks die Eingabe | wieder falsch | einmal wahr bleibt wahr | U |
| R2 | Nach R1 ändert erneut ein Unbeteiligter | wieder wahr | falsch ist endgültig | U |
| R3 | Zwei Eingaben nacheinander neu geschrieben, dazwischen läuft die Berechnung | nach Antwort auf Frage 1 in §6 | nach Antwort | U |
| R4 | Handelnder der Änderung ist unbekannt | nach Antwort auf Frage 2 in §6 | nach Antwort | U |
| S1 | Rollback der Änderung; gleichzeitige Änderung des Vermerks | Angabe unverändert; Konflikt und neuer Versuch | Versionsvergleich entfällt | U |
| S2 | N1 und R1 gegen PostgreSQL | wie U | Angabe wird nicht gespeichert | I |
| D1 | B, D, E und F aus `POL-E2E-047`, alle Eingaben neu geschrieben | bestimmt, kein Vermerk; Urhebermenge behält `unknown` | wie N1 | D |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, aus dem dann geltenden Wortlaut.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegt in
`done/`, die Antworten auf die Fragen in §6 stehen auf `main` in `SPEC-386` Nr. 9 a), und kein Slice in `in-progress/`
nennt in §3 `ObjectMutationHooks.kt` oder `RecalculationBlockNotes.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) beginnt; dort läuft `POL-E2E-047` als
Ganzes.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Schreibweg läuft nicht über die gemeinsame Stelle; er geht in einen eigenen
  Slice.
- `in-progress` → `open` (blockiert): Die Vermerke zu einer Eingabe lassen sich mit dem heutigen Port nicht vollständig
  finden (Frage 3 in §6 verneint oder offen geblieben).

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

1. Zwei Eingaben werden nacheinander neu geschrieben, dazwischen läuft die Berechnung. Sie besteht mit den bisherigen
   Urhebern nicht, und nach `SPEC-386` Nr. 9 a) (2) kommen die Urheber des neuen Auftrags in den Vermerk. Damit ist der
   Unbeteiligte selbst Urheber. Zählt seine erste Änderung noch, und zählt seine zweite? Nach dem Wortlaut kann der
   Vermerk sonst nie enden; `POL-E2E-047` verlangt das Ende.
2. Gilt eine Eingabe als neu geschrieben, wenn die Urheber der Änderung unbekannt sind?
3. Der Port sucht Vermerke nach Objekt, nicht nach Eingabe. Genügt es, die von der Änderung abhängigen Objekte zu lesen,
   oder braucht er eine eigene Suche? Eine Eingabe, die nicht mehr auf dem Weg liegt, fände der erste Weg nicht.

Risiken:

- Die Antwort auf Frage 1 ändert auch das Ergänzen des Vermerks aus slice-582 — **Ausgang:** bei der Closure.
- Jede Änderung liest zusätzlich Vermerke; bei Eingaben mit vielen abhängigen Objekten kostet das Zeit unter der Sperre
  — **Ausgang:** bei der Closure.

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
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle N6).

Alle berührten Sub-Areas GF.
