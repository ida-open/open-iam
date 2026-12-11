# Slice slice-343: Lesen von Modellpaket und Prüffällen belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-384` (Struktur, Prüffälle, Aktivierung) · `SPEC-388` · `SPEC-539` (Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-343`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Lesen des Modellpakets und der Prüffälle in `blf-policy` ist mit Unit-Tests zu `SPEC-384` belegt. Der
Slice legt den Testaufbau eines Modells an, den slice-330 und slice-331 weiter nutzen.

**Ist und Ziel:** `blf-policy` 15,1 % (179 von 1182 Zeilen, Untergrenze 15) im Bericht von `make coverage-check` auf
`main` am 2026-12-10; ungedeckt im Gegenstand rund 387 Zeilen. Ziel: `blf-policy` hebt seine Untergrenze nach der
Sperrklinke; 80 % erreicht es mit
[slice-331](../open/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md). Gemessen wird allein `make
test`; die Durchstiche zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zur Auswertung des Modells, zum Mandanten, zum Wächter oder zum Änderungsvergleich — die tragen
  [slice-330](../open/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) und
  [slice-331](../open/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md); die Teile haben getrennte
  Zusagen (`SPEC-384` gegen `SPEC-385` und `SPEC-386`).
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

- [ ] Modellpaket: `ModelPackageReader` hat Fälle zu `SPEC-384`: gültiges Paket und jede Abweisung der Struktur mit
      ihrem Fehlercode; der Testaufbau eines Modells liegt im Testquellsatz von `blf-policy`.
- [ ] Prüffälle: `ModelCaseReader`, `ModelCase` und `ModelField` haben Fälle zu `SPEC-384`: Prüffall mit erwartetem und
      mit abweichendem Ergebnis, jede Abweisung eines Prüffalls.
- [ ] Untergrenze: Die Zeilen von `blf-policy` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [ ] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [ ] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-policy/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein
      die Testnähte aus §3.
- [ ] `make gates` grün. Die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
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
| `blf/core/blf-policy/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `ModelCaseReader` (188), `ModelPackageReader` mit Hilfsfunktionen (177), `ModelField` (12), `ModelCase` (10).
  Die Liste ist der Ausgang, nicht die Grenze: §1 hält die Abgrenzung, die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Durchstiche über `make test`
  hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Eine Abweisung der Struktur ausgelassen; ein
  Pflichtfeld als optional gelesen; Prüffall mit abweichendem Ergebnis gilt als bestanden; in jeder Strukturprüfung mit
  mehreren Gliedern jedes Glied einzeln.

**Plan des Laufs (2026-12-11, vor dem ersten Fall).**

- Ist beim Start: Seit dem Bericht vom 2026-12-10 hat kein Commit `blf/core/blf-policy` geändert; die Messdatei
  `stempel/test-blf-policy-jdk21.abdeckung` ist der Ausgang. Das Ziel von 80 % aus dem Auftrag des Operators liegt nach
  §1 bei slice-331; dieser Lauf hält §1 und hebt die Untergrenze nach der Sperrklinke. Den Abstand nennt der Bericht.
- Eingang der Fälle ist der Vertrag `PolicyModelCompiler.checkCandidate` (`SPEC-388` Nr. 1 c)) mit dem Bericht nach
  `SPEC-387` Nr. 9 b): je Verstoß `code`, `ruleId` und Feldpfad ohne Wert, je Prüffall `passed` genau bei
  `actual = expected`, in der Reihenfolge der Fälle. Die Fälle sehen allein diesen Bericht, keine innere Klasse.
- Die Form des Feldpfads legt die Spezifikation nicht fest. Die Fälle prüfen, dass er den Schlüssel des verletzten Felds
  nennt und den Wert nicht; die Form selbst ist Spec-Lücke (§6).

| Datei (neu, `blf/core/blf-policy/src/test/kotlin/…/policy/`) | Stellen |
|---|---|
| `ModelFixture.kt` | Testaufbau eines Modells: Snapshots `identity`, `org_unit`, `document`, `role`, `account`; Bausteine für Regeln, Ausdrücke, Prüffälle und Ausgangslage; Aufruf von `checkCandidate` mit einem Stand, dessen `PackageRef` zum Inhalt gehört |
| `ModelPackageReadTest.kt` | `SPEC-384` Nr. 1 (Struktur, kein `rules`/`segregationRules` neben `policyModel`), Nr. 2 a) bis g), Nr. 3 (jede genannte Abweisung, `POLICY_RELATION_TARGET_MISSING`), `SPEC-463` Nr. 1 d) und Nr. 2 (unbekanntes Feld), `SPEC-460` Nr. 3 b), Nr. 5 und Nr. 6 (Quellen, Typprüfung, Signaturen), `SPEC-186` Nr. 5 (pseudonymisiert im Vergleich) |
| `ModelCaseReadTest.kt` | `SPEC-384` Nr. 4 a) bis d) (Kennungen als kanonische `UUID`, Werte in der Textform nach `SPEC-460` Nr. 4, genau eines von `principal` und `process`, Principal ohne Eintrag, Verweise auf nicht geführte Objekte), Ergebnis: `passed` bei gleichem und abweichendem Ergebnis, `FAILED` nicht erwartbar, Reihenfolge |

- Mutationsproben laufen nach dem Commit der Fälle in `../open-iam-mut-343` auf diesem Commit, je Probe der Test-Task
  `:blf-policy:test` mit den neuen Klassen. Gegenstand sind die Bedingungen in `ModelPackageReader.kt`
  (`ModelPackageReader`, `ModelField`, `process`, `property`), `ModelCaseReader.kt` (`ModelCaseReader`, `ModelCase`),
  den Lesefunktionen von `ModelRelations.kt` (`path`, `outgoing`, `targets`, `declared`, `permissionName`) und in
  `TenantModelPolicy` den Zweigen, die `checkCandidate` zum Bericht macht (`passed`, Code bei fehlendem Ziel, `ruleId`
  aus dem Pfad). Was die Fälle in `TenantModelPolicy` sonst ausführen (Prüfung des Stands, `rightsRelevant`,
  Auswertung), ist Gegenstand von slice-330 und slice-331 und steht in der Tabelle mit diesem Grund.
- Eine Bedingung, die eine Einschränkung ohne Spec-Stelle trägt, bekommt keinen Fall; ihre Zeile in der
  Mutationstabelle nennt die Spec-Lücke aus §6. Ein Verhalten gegen eine Spec-Stelle wird nicht festgeschrieben.
- Testnähte: keine. Kein Produktionscode ändert sich.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-329](../in-progress/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) liegt in `done/`;
kein anderer Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert
(slice-073), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Startvermerk (2026-12-11):** Der Operator lässt die Modul-Slices in eigenen Arbeitsbäumen parallel laufen
(AGENTS.md §6: das WIP-Limit zählt je Lauf). slice-343 startet deshalb neben
[slice-329](slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md); beide ändern verschiedene
Module. Die Untergrenzen in `untergrenzen.txt` und `SPEC-539` berühren beide; der zweite Merge gleicht die Zeilen ab.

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
Folge-ADR aus slice-328 vor den Fällen; verkörpert und weiter zu beachten: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`, `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
