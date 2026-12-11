# Slice slice-383: Durchstich-Fälle nach Teststufe inventarisieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (§Übergang, Schritt 2; Nr. 7) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** — (das Ergebnis steht in diesem Plan, nicht in der Spezifikation).

**Verantwortlich:** Claude (Zweig `slice-383`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede Datei des Quellsatzes `durchstich` der Referenzanwendung hat ihre Stufe nach Nr. 1 von
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) mit einem Satz Grund, die Fixtures, die ein Fall außerhalb
seiner Stufe liest, sind gelistet, und jeder offene Plan, der neue Fälle im Quellsatz `durchstich` plant, nennt deren
Stufe. Das Ergebnis steht in §3 dieses Plans und bestimmt die Schnitte von `slice-384`, `slice-385`, `slice-387`,
`slice-388` und `slice-389`. Der Slice ist ein Planner-Durchgang ohne Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Umzug eines Tests und keine Änderung an Code oder Testdatei — die Umzüge tragen `slice-384`, `slice-385`,
  `slice-387`, `slice-388` und `slice-389`; getrennt bleiben Zuordnung und Umzug je für sich prüfbar.
- Keine Zuordnung in der Spezifikation — die ADR legt das Ergebnis in den Slice-Plan; es ist ein Zeitstand, der mit den
  Umzügen verschwindet.
- Keine Bewertung der Fälle über die Stufe hinaus (Lücke, Doppelung, schwache Zusicherung) — die Abdeckung der
  Festlegungen trägt `slice-342`; ein Befund steht in §6 mit Träger, nicht als Änderung.
- Keine Dauer als Schwelle — die Messung beschreibt den Ausgangsstand für den Trigger-Audit der ADR, sie entscheidet
  nichts.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zuordnung: Die Tabelle in §3 nennt je Datei des Quellsatzes `durchstich` die Stufe (Unit mit Modul · Integration
      mit Adapter · E2E) oder, bei einer Hilfsklasse, die Klassen, die sie nutzen; je Zeile ein Satz Grund nach Nr. 1
      der ADR. Eine Klasse mit Fällen verschiedener Stufen ist je Methode geteilt. Summen je Stufe: Zahl der `@Test` und
      Dauer aus den JUnit-Berichten eines Laufs der drei Durchstich-Targets auf dem genannten Startstand.
- [ ] Kanten: §3 listet jedes Fixture, das ein Fall außerhalb seiner Stufe liest (Dateien unter `src/test/` eines
      Moduls, Testtypen, Compose- und Schemadateien), mit lesendem Fall, und jeden Adapter mit Integrationsfällen außer
      Archiv, Persistenz und Keycloak; für jeden solchen Adapter liegt ein Folge-Slice dieser Welle in `open/`, oder §3
      begründet, warum seine Fälle E2E sind.
- [ ] Angleichung nach Nr. 7 der ADR (Folgepflicht des Planners): Jeder Plan in `open/` und `next/`, der neue Fälle im
      Quellsatz `durchstich` plant, nennt in §1 und §3 deren Stufe; ein Adapterfall vor der Umstellung seines Adapters
      ist dort als „Integration“ markiert. §7 listet die angeglichenen Pläne.
- [ ] Befund R-5 aus `docs/reviews/2026-12-11-slice-382-review-r3.md`: §3 nennt für `POL-E2E-019` (`SPEC-399`) die Stufe
      nach seiner Bindung.
- [ ] Befund R-6 aus `docs/reviews/2026-12-11-slice-382-review-r3.md`: §3 ordnet einen Test mehrerer Module ohne
      Testumgebung und einen Test zweier Adapter ohne Core einer Stufe zu und meldet dem Architect, was `SPEC-542` Anm.
      10 Nr. 1 dafür braucht.
- [ ] `make gates` grün. Der Diff ändert allein Dokumente; die Closure fährt keine Durchstiche
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt für Diffs außerhalb
      der Doku). Der Messlauf des ersten Liefer-Punkts ist Messung, kein Closure-Beleg.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| dieser Plan, §3 | update | Zuordnungstabelle, Kanten, Summen je Stufe |
| Pläne in `docs/plan/planning/open/` und `next/` mit neuen Durchstich-Fällen | update | §1 und §3 nach Nr. 7 der ADR |
| `docs/plan/planning/open/` | neu | Folge-Slices für weitere Adapter mit Integrationsfällen, falls die Inventur welche findet |

- Gegenstand ist `referenzanwendung/src/durchstich/` am Startstand, Commit in §3; Dateien, die bis zur Closure
  dazukommen, trägt der Lauf nach. Kandidaten nach Namen beim Planen: Archiv (`ArchiveDurchstichTest`), Persistenz
  (`Postgres*DurchstichTest`, `Registry*`, Speicher-Tests), Keycloak (`KeycloakDurchstichTest`,
  `BetreibergebundenesKeycloakZielTest`), E2E (`GanzerWegTest`, `DurchstichTest`). Der Name entscheidet nicht; Nr. 1 der
  ADR sagt, dass die Stufe folgt aus dem, was der Test bindet.
- Die Zählung der `@Test` und die Dauern stammen aus einem einzigen Lauf der drei Durchstich-Targets; Einzelwerte je
  Klasse kommen aus den JUnit-Berichten dieses Laufs.
- Plan-Angleichung: Kandidaten sind die Pläne, deren Text den Quellsatz `durchstich` oder einen Durchstich-Fall nennt;
  die Suche läuft über den Text, die Liste steht in §7.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ist `Accepted`
(erfüllt). Läuft neben `slice-382`; keine weitere Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als ein Viertel der Klassen braucht eine Teilung je
  Methode, und die Zuordnung passt nicht in einen Lauf; dann teilt der Planner nach Adaptern und Core.
- `in-progress` → `open` (blockiert): Nr. 1 der ADR trägt die Stufe eines Falls nicht (etwa ein Fall über zwei Adapter
  ohne Komposition); dann entscheidet der Architect, bevor die Zeile entsteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make docs-check` ist auf `main` grün, und die Closure-Notiz nennt die Summen je Stufe und die
angeglichenen Pläne. Danach starten `slice-384` und `slice-385`.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall prüft Logik des Core nur über ein Verhalten der Datenbank (Sperre, Transaktion); seine Zuordnung zu Unit
  verlöre die Zusicherung, seine Zuordnung zu Integration bräuchte den Core im Klassenpfad, den Nr. 1 b) ausschließt.
- Helfer und Fixtures werden von Fällen mehrerer Stufen genutzt; ihr Umzug zieht die Fälle anderer Slices mit.
- Ein offener Plan, der heute neue Durchstich-Fälle plant, startet vor seiner Angleichung.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — die Zuordnung nennt je Fall, was er bindet, damit der
Umzug es behält; `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — ein Fall, dessen Wirkung erst mit allen Workern
auftritt, ist E2E; `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (offen, 2×) — der Messlauf gibt die Dauer je
Stufe; verkörpert und zu beachten: `BEO-ALL/bestandszahl-ohne-pruefung` — die Summen stehen im Plan, keine Zahl in einer
Sensor-Zeile.

Alle berührten Sub-Areas GF.
