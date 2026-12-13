# Slice slice-347: Datensätze und Sperren der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-441` (Persistenz-Ports, Sperren und Zähler) · `SPEC-256` ·
[LH-FA-36.a](../../../../spec/specification.md#lh-fa-36a--mandantenkontext-und-isolation) · `SPEC-539` (Untergrenzen).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Datensatzspeicher mit Spalten, Werten und Sperren in `blf-persistence-postgresql` ist mit Unit-Tests gegen
Fakes schmaler Interfaces zu `SPEC-441` belegt. Der Slice zieht die ersten Nähte ein und legt den Testaufbau der Fakes
an, den die weiteren Slices der Persistenz nutzen. Als erster Slice der Welle mit JDBC-Rand trägt er die Folgepflicht
„erster Slice, der eine JDBC-Klasse ausnimmt“ aus [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md):
Nimmt er eine Klasse aus, baut er die Ausnahme je Klasse nach Nr. 8 (§3); sonst geht die Folgepflicht an den nächsten
Slice der Reihenfolge, der eine ausnimmt ([Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten)).

**Ist und Ziel:** `blf-persistence-postgresql` 23,3 % (740 von 3179 Zeilen, Untergrenze 20) im Bericht von
`make coverage-check` auf `main` am 2026-12-10; ungedeckt im Gegenstand rund 335 Zeilen. Ziel:
`blf-persistence-postgresql` hebt seine Untergrenze nach der Sperrklinke; 80 % erreicht es mit
[slice-350](slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md). Gemessen wird allein
`make test`; die Läufe mit Testumgebung zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer den Testnähten — Testnaht nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7: Die Logik im Gegenstand (§3) greift selbst auf
  JDBC zu; der Slice legt diesen Zugriff hinter schmale Interfaces des Moduls, die je eine Klasse ohne Verzweigung mit
  JDBC umsetzt. §3 nennt jede Naht mit Grund vor dem Code; eine Naht darüber hinaus ist eine Plan-Änderung und geht
  zurück zur Zerlegung.
- Kein Fall zu registrierten Objekten, Objekten, Relationen, Befehlen, Neuberechnung, Zählern, Audit, Tresor und Ausgang
  — die tragen [slice-348](slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md),
  [slice-338](slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md),
  [slice-349](slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md),
  [slice-339](slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md),
  [slice-340](slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) und
  [slice-350](slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
- Kein Nachweis der Semantik von PostgreSQL — Sperren, Isolation und Constraints der Datenbank belegt die
  Integrationseinheit der Persistenz; der Unit-Test belegt, was die Logik über dem Interface anfragt und wie sie
  Ergebnis und Fehler abbildet.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Datensätze: `PostgresRecordStore` und `PostgresRecordValues` haben Fälle zu `SPEC-441`: Lesen, Schreiben,
      Versionskonflikt und Abbildung jedes Fehlers; der Testaufbau der Fakes liegt im Testquellsatz.
- [ ] Spalten und Sperren: `RecordColumn` und `RecordLocks` haben Fälle zu `SPEC-441` und `SPEC-256`, darunter die
      Sperre vor dem Schreiben und der Mandant je Verbindung
      ([LH-FA-36.a](../../../../spec/specification.md#lh-fa-36a--mandantenkontext-und-isolation)).
- [ ] Ausnahme je JDBC-Klasse, nur wenn der Slice eine Klasse ausnimmt: Eintrag, Auswertung, Exit 2 und Fälle nach
      [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 wie in §3, Festlegung in `SPEC-537` und
      `SPEC-539`. Nimmt er keine aus, nennt §7 das, und die Folgepflicht geht nach Welle §5 weiter.
- [ ] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [ ] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur
      `blf/adapters/driven/blf-persistence-postgresql/src/test/`, `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein die Testnähte aus §3 und, nimmt der Slice eine
      JDBC-Klasse aus, die Dateien der Ausnahme je Klasse aus §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün. Die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), parallel zum Review.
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
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` | update | Testnähte nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 (§1): schmale Interfaces und die Klassen, die sie mit JDBC umsetzen |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `PostgresRecordStore` (223), `RecordColumn` (51), `PostgresRecordValues` (33), `RecordLocks` (28). Die Liste
  ist der Ausgang, nicht die Grenze: §1 hält die Abgrenzung, die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Läufe mit Testumgebung über
  `make test` hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung
  der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Nähte hinter schmalen Interfaces und Fakes, JDBC-Klassen ohne Verzweigung zählen nicht mit
  ([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und Nr. 8). Je Klasse des Gegenstands, deren
  Logik selbst auf JDBC zugreift: ein schmales Interface des Moduls, eine Klasse, die es ohne Verzweigung mit JDBC
  umsetzt, und ein Fake im Testquellsatz; die Fälle laufen gegen den Fake. Keine neue Abhängigkeit und keine
  eingebettete Datenbank — beides bräuchte Pin und Herkunft nach `AGENTS.md` §3.1 und eine Entscheidung.
- Ausnahme je JDBC-Klasse nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8: Nimmt dieser
  Slice die erste Klasse aus, baut er die Ausnahme je Klasse: Eintrag mit Pfad und „trägt die Integrationseinheit“
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6) in der Konfiguration des Gates, Auswertung ohne
  die Klasse, Exit 2 bei einem Zweig der Klasse, bei einem Eintrag ohne übersetzte Klasse und außerhalb der drei Module,
  Fälle in `make coverage-fixtures`, Festlegung in `SPEC-537` und `SPEC-539`. Die bestehenden Fälle gegen Doubles von
  JDBC aus `java.lang.reflect.Proxy` (`PostgresAuditLogTest`, `PostgresUnitOfWorkTest` und weitere) bleiben erlaubt; ob
  er sie auf Fakes umzieht, entscheidet dieser Slice.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Sperre ohne `FOR UPDATE`; Mandant der Verbindung
  nicht gesetzt; Versionskonflikt als Erfolg gemeldet; in jeder Bedingung der Abbildung jedes Glied einzeln.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-337](slice-337-prozesskern-belegen.md) liegt in `done/`; kein anderer Slice dieser Welle hält `in-progress/`;
keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-317), liegt in `in-progress/`. slice-342 ist keine
Bedingung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.
- Ein Fall gegen den Fake prüft die Form der Anfrage statt einer Zusage; dann hält er das Ist fest. Erwartet
  wird, was `SPEC-441` und die genannten Stellen zusagen (Mandant je Verbindung, Sperre, Abbildung der Fehler), nicht
  der Wortlaut der Anweisung.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet die
Folge-ADR aus slice-328 vor den Fällen; `BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — das Verhalten der Datenbank
zeigt erst der Durchstich; der Unit-Test belegt den Adapter; verkörpert und weiter zu beachten:
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
