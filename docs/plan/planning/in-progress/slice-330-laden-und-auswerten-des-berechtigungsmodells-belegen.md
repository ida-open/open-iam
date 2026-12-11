# Slice slice-330: Laden und Auswerten des Berechtigungsmodells belegen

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
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-385` (Auswertung der ausgelieferten Policy) · `SPEC-387` · `SPEC-388` · `SPEC-539`
(Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-330`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Laden des Berechtigungsmodells je Mandant und seine Auswertung in `blf-policy` sind mit Unit-Tests zu den
Kriterien von [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) und zu `SPEC-385` belegt, mit dem Testaufbau
aus slice-343.

**Ist und Ziel:** `blf-policy` 15,1 % (179 von 1182 Zeilen, Untergrenze 15) im Bericht von `make coverage-check` auf
`main` am 2026-12-10; ungedeckt im Gegenstand rund 405 Zeilen. Das Ist beim Start misst der Lauf neu, weil ein Slice
derselben Module davor liegt. Ziel: `blf-policy` hebt seine Untergrenze nach der Sperrklinke; 80 % erreicht es mit
[slice-331](../open/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md). Gemessen wird allein `make
test`; die Durchstiche zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zum Lesen von Modellpaket und Prüffällen und keiner zu Wächter und Änderungsvergleich — die tragen
  [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) und
  [slice-331](../open/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md).
- Keine Änderung der Zuteilung der Policy — `slice-073` aus `wave-004-kern` ändert sie; die Fälle hier prüfen den
  Vertrag nach `SPEC-385`.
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

- [ ] Auswerten: `ModelEvaluation`, `ModelRules`, `ModelRelations` und `ModelPath` haben Fälle zu `SPEC-385` und den
      Kriterien Happy, Boundary und Negative von
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
      [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).
- [ ] Mandant: `TenantModelPolicy` und `ModelCaseState` haben Fälle zu
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
      [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation): kein Recht über die Grenze des
      Mandanten, ein fehlendes Modell entscheidet nach `SPEC-385`.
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
  Klasse): `TenantModelPolicy` (136), `ModelEvaluation` (123), `ModelRules` (55), `ModelRelations` (39), `ModelPath`
  (32), `ModelCaseState` (20). Die Liste ist der Ausgang, nicht die Grenze: §1 hält die Abgrenzung, die Zahlen misst der
  Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Durchstiche über `make test`
  hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet.
- Hinweis aus slice-343 (Code-Review F-7): Der Fall `geschuetztes Attribut ergibt beim Lesen sein onDenied` in
  `ModelCaseReadTest` prüft über `checkCandidate` schon die Auswertung nach `SPEC-385` Nr. 7 a); ein Fall hier prüft
  einen anderen Weg dorthin, statt ihn zu doppeln.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Pfadauflösung über eine Relation bricht nach dem
  ersten Schritt ab; Mandant des Modells ungeprüft; fehlendes Modell erlaubt; in jeder Regel mit mehreren Gliedern jedes
  Glied einzeln.

**Plan des Laufs (2026-12-11, vor dem ersten Fall).**

- Ist beim Start: `make test` und `make coverage-check` auf be01da063 melden für `blf-policy` 846 von 1208 Zeilen (70,0
  %, Untergrenze 65, Hinweis auf 70). Ungedeckt je Datei (JaCoCo je Quelldatei aus der Messdatei unter `stempel/`):
  `TenantModelPolicy` 76, `ModelEvaluation` 28, `ModelPath` 16, `ModelRelations` 4, `ModelCaseState` 3; außerhalb von §1
  `ModelRightsChangeGuard` 134, `MutationModelComparison` 37, `MutationCondition` 30 (slice-331). Die vier Zeilen von
  `ModelRelations` werfen in `malformed` und zählen bei JaCoCo nie als ausgeführt; die Fälle von slice-343 führen sie
  aus.
- Zwei Eingänge. Die Entscheidung prüfen die Fälle über `PolicyPort.decide` einer `TenantModelPolicy`, deren Katalog je
  Mandant einen Stand in kanonischer Form liefert (`CatalogView.activeModel`, `SPEC-388` Nr. 7 e)), mit einer Lesesicht
  aus `ModelCaseState` und einer Anfrage nach `SPEC-382` Nr. 1. Nur so sind Code und `model` der Entscheidung,
  `explicit`, Lesesichten mit Fehlern und zwei Mandanten beobachtbar; ein Prüffall trägt sie nicht. `ModelCaseState`
  prüfen Fälle über seine Sicht nach `SPEC-388` Nr. 7. Erwartungen folgen `SPEC-385`, `SPEC-382` Nr. 1 a), b) und k),
  `SPEC-384` Nr. 7 und `SPEC-388` Nr. 1 c), Nr. 7.
- Eine Aufzählung der Spezifikation läuft je Glied: die Ausgänge nach `SPEC-385` Nr. 2 (Scheitern, Verbot, Erlaubnis,
  sonst), die fehlenden Quellen nach Nr. 3, die Formen nach Nr. 4 (`exists`, `isNull`, `coalesce`, fehlender Wert ohne
  Kurzschluss), die Fälle a) bis c) von Nr. 7, a) bis d) von Nr. 8, die Grenzen nach Nr. 5 und Nr. 6 (Tiefe genau 16 und
  17, Aufwand genau 10000 und 10001, Größe genau `ENGINE_MAX_VALUE_BYTES` und ein Byte darüber je Art des Werts), die
  Ausnahmen nach `SPEC-382` Nr. 1 b) (`ScopeViolation`, `TransactionFailed`, `RejectedModelLoad`, `BlfException` mit
  beiden Codes, andere Ausnahme, `java.lang.Error`, Dauer).
- Mandant: zwei Mandanten mit je eigenem Stand und gleichen Kennungen; der Mandant der Anfrage, der Sicht und der
  Transaktion wird je einzeln vertauscht (`SPEC-385` Nr. 11, `SPEC-388` Nr. 1 und Nr. 4). `ModelCaseState` trägt den
  Mandanten seines Aufrufs in Objekt und Beziehung.

| Datei (neu, `blf/core/blf-policy/src/test/kotlin/…/policy/`) | Stellen |
|---|---|
| DecisionFixture.kt | Typen aus `ModelFixture` mit drei weiteren Relationen (`document_parent`, `document_editor`, `org_unit_link`, ohne Obergrenze), Stand eines Modells in kanonischer Form, Katalog je Mandant, Lesesicht aus `ModelCaseState`, protokollierende Lesesicht, Anfrage nach `SPEC-382` Nr. 1 |
| ModelDecisionTest.kt | `SPEC-385` Nr. 1 bis 4, Nr. 7 und Nr. 8 a), b), d); `SPEC-460` Nr. 7, 8, 10 in der Auswertung; [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) bis d), Boundary „Verbot und fehlender Wert“, Negative „Sicherheitskontext“ und „Identität“ |
| ModelPathDecisionTest.kt | `SPEC-385` Nr. 5, Nr. 6, Nr. 8 c), Nr. 9; [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), Boundary „Grenze und Zyklus“ |
| TenantModelPolicyTest.kt | Laden je Mandant, fehlendes Modell (`SPEC-384` Nr. 7), Stand in der Entscheidung, `SPEC-382` Nr. 1 a), b), g), k), `SPEC-388` Nr. 1 c) für `check`, Nr. 7 e) Budget, `decideInstallation` ohne Modell der Installation; [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) |
| ModelCaseStateTest.kt | `SPEC-388` Nr. 7 a) bis c) für die Sicht eines Prüffalls: Mandant, `page`, `count`, `relations` |

- Nicht Gegenstand, mit Träger: Die Zusammenfassungen des aktiven Modells für die Rechtewirkung (`activeReadReferences`,
  `mutationModel`, `mutationAttributes`, `calculatedSubjectAttributes`, `resourceReferences`) und `ModelPath.ends`
  speisen allein Sperrwahl, Neuberechnung und Änderungsvergleich nach `SPEC-386`; ihr Träger ist slice-331 (§1:
  Änderungsvergleich). `principal.*` in einer Bedingung nimmt der Leser nicht an (slice-366), ein pseudonymisiertes
  Attribut in einer Bedingung ebenso nicht (slice-364); die Zweige der Auswertung dafür (`principal.*`,
  `proposedProtected`, `PseudonymizedValue`) erreicht kein geladenes Modell und bekommen dort ihre Fälle. Den Rest
  `TENANT` bzw. `RECORD` mit `path` und den Fehlerzweig unbekannter Operatoren erreicht kein vom Leser angenommenes
  Modell; die Mutationstabelle nennt sie mit dieser Begründung.
- Testnähte: keine. Kein Hauptcode ändert sich.
- Mutationsproben laufen nach dem Commit der Fälle in einem eigenen Arbeitsbaum auf diesem Commit, je Probe
  `:blf-policy:test` mit den neuen Klassen. Gegenstand sind die Bedingungen in `ModelEvaluation.kt` (`ModelRules`,
  `ModelEvaluation`), `ModelPath.kt` (ohne `ends`), `ModelCaseState.kt` und in `TenantModelPolicy` `check`,
  `checkCandidate` (Mandant), `decide`, `decideForAuthorization`, `decideFromActive`, `checkedActive`,
  `checkedEnvelope`, `decideBatch`, `decideInstallation`, `checkScope`, `attempt`; je Bedingung jedes Glied, jeder
  Vergleich, jede Grenze um eins und der Mandanten-Schlüssel fest auf einen Wert.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) liegt
in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) liegt in `done/`; kein anderer
Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-073), liegt in
`in-progress/`. slice-342 ist keine Bedingung.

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
