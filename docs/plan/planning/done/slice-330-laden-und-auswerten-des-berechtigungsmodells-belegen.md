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
Kriterien von [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), zu
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) und zu `SPEC-385` belegt, mit dem
Testaufbau aus slice-343. Die übrigen Kriterien dort (Erklärung, Listen) erreicht `PolicyPort` nicht; er führt allein
`decide`, `decideBatch`, `decideInstallation` und `deleteTenant`.

**Ist und Ziel:** `blf-policy` 15,1 % (179 von 1182 Zeilen, Untergrenze 15) im Bericht von `make coverage-check` auf
`main` am 2026-12-10; ungedeckt im Gegenstand rund 405 Zeilen. Das Ist beim Start misst der Lauf neu, weil ein Slice
derselben Module davor liegt. Ziel: `blf-policy` hebt seine Untergrenze nach der Sperrklinke; 80 % erreicht es mit
[slice-331](../in-progress/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md). Gemessen wird allein
`make test`; die Durchstiche zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zum Lesen von Modellpaket und Prüffällen und keiner zu Wächter und Änderungsvergleich — die tragen
  [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) und
  [slice-331](../in-progress/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md).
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

- [x] Auswerten: `ModelEvaluation`, `ModelRules`, `ModelRelations` und `ModelPath` haben Fälle zu `SPEC-385` und den
      Kriterien Happy, Boundary und Negative von
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); zu
      [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) allein b) über `decideBatch`, beide
      Hälften. Erklärung und Listen (a), c) bis g)) bietet `PolicyPort` nicht; sie gehören den Berechtigungsabfragen
      nach `SPEC-387`.
- [x] Mandant: `TenantModelPolicy` und `ModelCaseState` haben Fälle zu
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
      [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation): kein Recht über die Grenze des
      Mandanten, ein fehlendes Modell entscheidet nach `SPEC-385`.
- [x] Untergrenze: Die Zeilen von `blf-policy` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der
      Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes
      Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der
      Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-policy/src/test/`,
      `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein
      die Testnähte aus §3.
- [x] `make gates` grün. Die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
  Änderungsvergleich). Welche Zweige der Auswertung ohne Fall bleiben, steht nach der Prüfung gegen Anfrage und Sicht
  im Absatz **Lauf** darunter.
- Testnähte: keine. Kein Hauptcode ändert sich.
- Mutationsproben laufen nach dem Commit der Fälle in einem eigenen Arbeitsbaum auf diesem Commit, je Probe
  `:blf-policy:test` mit den neuen Klassen. Gegenstand sind die Bedingungen in `ModelEvaluation.kt` (`ModelRules`,
  `ModelEvaluation`), `ModelPath.kt` (ohne `ends`), `ModelCaseState.kt` und in `TenantModelPolicy` `check`,
  `checkCandidate` (Mandant), `decide`, `decideForAuthorization`, `decideFromActive`, `checkedActive`,
  `checkedEnvelope`, `decideBatch`, `decideInstallation`, `checkScope`, `attempt`; je Bedingung jedes Glied, jeder
  Vergleich, jede Grenze um eins und der Mandanten-Schlüssel fest auf einen Wert.

**Lauf (2026-12-11).** 64 Fälle in vier Klassen (Fixture `DecisionFixture`), Commits efb3e53f7, 3eb3c9aec und
a43c25c2a; kein Hauptcode geändert. Fünf Proben gegen die Spezifikation liefen als nicht eingecheckte Fälle auf
efb3e53f7 und sind rot gegen das Ist: Sie stehen in §6, keine schreibt das Ist fest. `decideInstallation` verweigert,
weil das Profil kein Modell der Installation führt; dieses Modell trägt `wave-005-iam` (Mandantenverwaltung), wie
[slice-294](../done/slice-294-signiertes-mandantenmodell-und-policy-lesesicht.md) festhält. Derselbe Träger gilt für
`check` und `checkCandidate` im Geltungsraum der Installation: Sie werfen dort `ScopeViolation`, `SPEC-388` Nr. 1 c)
sagt einen Bericht zu; kein Fall hält das Ist fest.

Erreichbarkeit der Zweige ohne Fall, je Zweig gegen Modell, Anfrage und Sicht geprüft (Nachschau zum Code-Review):

- Quellen `principal.*` nach `SPEC-384` Nr. 2 d) und `SPEC-385` Nr. 3, je Quelle gegen den Leser geprüft (Nachschau
  r2 zum Code-Review): `principal.issuer` nimmt der Leser an; Lesen und Fehlen nach Nr. 3 belegt der Fall
  `ohne principal ist eine Bedingung mit principal unbekannt`. `principal.principalId`, `principal.principalType` und
  `principal.systemRoles` weist der Parser in `blf-model` ab, weil `IDENTIFIER` keine Großbuchstaben zulässt; ihre
  Zweige in `read` und der Zweig von `principal.principalType` in `missingSource` sind unerreichbar. Diese Abweichung
  trägt [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md). Eine Quelle, die der Leser annimmt
  und die Spezifikation anders behandelt, gibt es nicht.
- `PseudonymizedValue` aus der Sicht: Die Sicht liefert eine Form allein für ein pseudonymisiertes Attribut
  (`SPEC-388` Nr. 7 b)), und eine Bedingung darüber weist der Leser ab; Träger
  [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Rest `TENANT` bzw. `RECORD` in `path`: unerreichbar. `Resource` lässt bei `TENANT` und `RECORD` keinen Typ zu, eine
  Regel mit Typ passt deshalb nicht; `path` bei `TENANT` weist der Leser ab (`SPEC-384` Nr. 3), eine Regel mit
  `recordKind` nimmt er nicht an ([slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md)).
- Fehlerzweig unbekannter Operatoren in `apply`: unerreichbar. Der Operator kommt allein aus dem Modell, und der Leser
  nimmt nur Operatoren an, die `operation` oder `apply` führen.
- Korrektur: `proposedProtected` mit `exists` und `isNull` erreicht eine Anfrage `NEW`; den Zweig belegt der Fall
  `NEW mit geschuetztem Vorschlag kennt das Dasein und nicht den Wert` (`SPEC-385` Nr. 8 c)). Der Fehlerzweig der
  Vergleiche erreicht ein Wert der Sicht gegen die Signatur; ihn belegt der Fall
  `Typfehler ueber einen Wert der Sicht ergibt FAILED` (`SPEC-385` Nr. 6).

**Ist nach dem Lauf (2026-12-11).** `make gates` auf eac46f9b4: `blf-policy` deckt 920 von 1208 Zeilen (76,16 %,
beim Start 846, 70,0 %), Zweige 965 von 1509, Abstand zum Ziel 3,9 Prozentpunkte. Die Regel nach
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ergibt 75; so stehen
`untergrenzen.txt` und `SPEC-539`. Ungedeckt bleiben im Gegenstand (JaCoCo je Quelldatei aus der Messdatei unter
`stempel/`, auf eac46f9b4): `TenantModelPolicy` 39, davon 33 in den Zusammenfassungen für `SPEC-386` und 2 im
Konstruktor mit Standardargument; `ModelEvaluation` 8 in den oben genannten Zweigen ohne erreichbares Modell;
`ModelPath` 3 in `ends`; `ModelRelations` 4 in `malformed`. `ModelCaseState` ist ganz gedeckt. Außerhalb von §1 bleiben
`ModelRightsChangeGuard` 134, `MutationModelComparison` 37 und `MutationCondition` 30 für slice-331.
Nach der Nachschau (`make gates` auf b3370f3aa, 68 Fälle): 923 von 1208 Zeilen (76,41 %), Zweige 973 von 1509. Die
Regel ergibt weiter 75; Untergrenze und `SPEC-539` bleiben.

**Mutationstabelle (2026-12-11).** Gelaufen im eigenen Arbeitsbaum open-iam-mut-330 mit Kopien von
`.harness/state/bin` und `.harness/state/tools`, je Probe `:blf-policy:test` (alle Klassen des Moduls), der
Arbeitsbaum ist danach entfernt. Der erste Durchgang lief auf 3eb3c9aec. Jede grüne Probe und die eine, die nicht
übersetzte, lief ein zweites Mal auf a43c25c2a mit gelöschtem Übersetzungsstand (`:blf-policy:clean`); a43c25c2a fügt
allein Zusicherungen hinzu, ein roter Fall des ersten Durchgangs bleibt rot. Jede Probe ersetzt genau eine Stelle; rot
heißt: mindestens ein Fall schlägt fehl, genannt sind höchstens zwei Fälle dieses Slice und die Zahl aller roten.
Eine grüne Probe nennt ihre Äquivalenz oder den Punkt aus §6.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| E01 | `ModelEvaluation.kt` | Zweiter Durchlauf auch ohne ruhende Beziehung | grün (auch mit gelöschtem Übersetzungsstand); äquivalent: ohne erreichte ruhende Beziehung gleichen sich beide Durchläufe, die Probe fügt allein einen Durchlauf mit eigenen Grenzen hinzu (Nr. 9) |
| E02 | `ModelEvaluation.kt` | gleiche Ergebnisse beider Durchläufe nicht übernommen | rot: `ruhende Beziehung ohne Wirkung laesst ALLOW und Grenzen gelten je Durchlauf` |
| E03 | `ModelEvaluation.kt` | DENY mit ruhenden Beziehungen nicht beachtet | rot: `ruhende Beziehung im Verbot verweigert` |
| E04 | `ModelEvaluation.kt` | DENY ohne ruhende Beziehungen nicht beachtet | rot: `ruhende Beziehung allein erlaubt nicht` |
| E05 | `ModelEvaluation.kt` | abweichende Durchläufe ergeben ALLOW statt HIDE | rot: `ruhende Beziehung im Verbot verweigert` |
| E06 | `ModelEvaluation.kt` | inaktive Identität nicht abgewiesen | rot: `inaktive Identitaet ergibt DENY` |
| E07 | `ModelEvaluation.kt` | Identität, die die Sicht nicht kennt, als fehlende Identität | grün (auch mit gelöschtem Übersetzungsstand); Spec-Lücke §6: Identität mit `active` wahr, die die Sicht nicht kennt |
| E08 | `ModelEvaluation.kt` | unbekanntes Objekt mit leeren Werten | rot: `fremde und unbekannte Kennung liefern dieselbe Entscheidung` |
| E09 | `ModelEvaluation.kt` | Relationsprüfung: Teil Aktion `relation.*` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (65) |
| E10 | `ModelEvaluation.kt` | Relationsprüfung: Teil unbekannte Relationsart | grün (auch mit gelöschtem Übersetzungsstand); äquivalent: eine unbekannte Relationsart hat keinen Zieltyp, die nächste Zeile weist mit derselben Entscheidung ab |
| E11 | `ModelEvaluation.kt` | Relationsprüfung: Teil fehlendes Ziel | rot: `Relationsfrage ohne bekanntes Ziel wird nicht erlaubt` |
| E12 | `ModelEvaluation.kt` | unbekanntes Ziel als vorhanden ohne Werte | rot: `Relationsfrage ohne bekanntes Ziel wird nicht erlaubt` |
| E13 | `ModelEvaluation.kt` | `OBJECT` liest die vorgeschlagenen statt der gespeicherten Werte | rot: `Ordnung von Text vergleicht Codepunkte`, `Scheitern einer Regel ergibt FAILED auch neben Erlaubnis und Verbot` u. a. (11) |
| E14 | `ModelEvaluation.kt` | Regel ohne Prüfung, ob sie passt | rot: `Regel des Mandanten passt allein auf die Frage nach dem Mandanten`, `Regel greift allein bei genannter Aktion und gleichem Typ` u. a. (8) |
| E15 | `ModelEvaluation.kt` | Regel ohne Prüfung, ob sie zutrifft | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (37) |
| E16 | `ModelEvaluation.kt` | Aktion der Regel ungeprüft | rot: `Regel greift allein bei genannter Aktion und gleichem Typ`, `Verbot schlaegt Erlaubnis und ohne Erlaubnis ist es DENY` u. a. (4) |
| E17 | `ModelEvaluation.kt` | Ressource der Regel ungeprüft | rot: `Regel des Mandanten passt allein auf die Frage nach dem Mandanten`, `Regel greift allein bei genannter Aktion und gleichem Typ` |
| E18 | `ModelEvaluation.kt` | `attributes`: Teil Regel ohne `attributes` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (63) |
| E19 | `ModelEvaluation.kt` | `attributes`: Teil Attribut der Frage | rot: `attributes und relationTypes begrenzen die Regel` |
| E20 | `ModelEvaluation.kt` | `relationTypes`: Teil Regel ohne `relationTypes` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (68) |
| E21 | `ModelEvaluation.kt` | `relationTypes`: Teil Relationsart der Frage | rot: `attributes und relationTypes begrenzen die Regel` |
| E22 | `ModelEvaluation.kt` | `process`: Teil gleicher Prozess | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (64) |
| E23 | `ModelEvaluation.kt` | `process`: Teil Verbot ohne Prozess | rot: `Regeln mit process passen allein auf die Frage desselben Prozesses` |
| E24 | `ModelEvaluation.kt` | `process`: Teil Verbot | rot: `Regeln mit process passen allein auf die Frage desselben Prozesses` |
| E25 | `ModelEvaluation.kt` | `process`: Teil ohne `process` | rot: `Regeln mit process passen allein auf die Frage desselben Prozesses` |
| E26 | `ModelEvaluation.kt` | `permission`: Teil Regel ohne `permission` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (54) |
| E27 | `ModelEvaluation.kt` | `permission`: Teil Identität vorhanden | rot: `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` |
| E28 | `ModelEvaluation.kt` | `permission`: Teil Berechtigung der Rolle | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` |
| E29 | `ModelEvaluation.kt` | Regel zutreffend: Teil `permission` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (5) |
| E30 | `ModelEvaluation.kt` | Regel zutreffend: Teil `path` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (11) |
| E31 | `ModelEvaluation.kt` | Regel zutreffend: Teil `condition` | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (13) |
| E32 | `ModelEvaluation.kt` | Regel zutreffend: Teil `target` | rot: `target pruefen Typ Weg und Bedingung` |
| E33 | `ModelEvaluation.kt` | Objektfrage: Teil nicht `attribute.read` | rot: `attributes und relationTypes begrenzen die Regel`, `explicit schuetzt ein Attribut beim Lesen` u. a. (5) |
| E34 | `ModelEvaluation.kt` | Objektfrage: Teil nicht `attribute.write` | rot: `geschuetztes Attribut verlangt beim Schreiben eine benannte Erlaubnis`, `nicht geschuetztes Attribut folgt dem Objekt bis auf ein Verbot` |
| E35 | `ModelEvaluation.kt` | `explicit`: Teil Relationsfrage | grün (auch mit gelöschtem Übersetzungsstand); Spec-Lücke §6: `explicit` an einer Frage außerhalb von `relation.*` und `attribute.*` |
| E36 | `ModelEvaluation.kt` | `explicit`: Teil `explicit` | rot: `Regeln mit process passen allein auf die Frage desselben Prozesses`, `Relation mit explicit verlangt relationTypes` u. a. (4) |
| E37 | `ModelEvaluation.kt` | Relation mit `explicit` ohne `relationTypes` erlaubt | rot: `Relation mit explicit verlangt relationTypes` |
| E38 | `ModelEvaluation.kt` | Objektfrage: Teil kein Verbot | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (12) |
| E39 | `ModelEvaluation.kt` | Objektfrage: Teil Erlaubnis | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (28) |
| E40 | `ModelEvaluation.kt` | geschützt: Teil `explicit` | rot: `explicit schuetzt ein Attribut beim Lesen`, `geschuetztes Attribut verlangt beim Schreiben eine benannte Erlaubnis` |
| E41 | `ModelEvaluation.kt` | geschützt: Teil `protectedAttributes` | rot: `Verbot neben benannter Erlaubnis ergibt onDenied des Modells`, `geschuetztes Attribut verlangt beim Schreiben eine benannte Erlaubnis` u. a. (3) |
| E42 | `ModelEvaluation.kt` | geschützt erlaubt: Teil kein Verbot | rot: `Verbot neben benannter Erlaubnis ergibt onDenied des Modells`, `explicit schuetzt ein Attribut beim Lesen` |
| E43 | `ModelEvaluation.kt` | geschützt erlaubt: Teil Erlaubnis nennt `attributes` | rot: `explicit schuetzt ein Attribut beim Lesen`, `geschuetztes Attribut verlangt beim Schreiben eine benannte Erlaubnis` |
| E44 | `ModelEvaluation.kt` | geschützt verweigert: Schreiben wie Lesen | rot: `geschuetztes Attribut verlangt beim Schreiben eine benannte Erlaubnis` |
| E45 | `ModelEvaluation.kt` | geschützt verweigert: ohne `onDenied` DENY statt HIDE | rot: `explicit schuetzt ein Attribut beim Lesen` |
| E46 | `ModelEvaluation.kt` | Verbot eines Attributs: Schreiben wie Lesen | rot: `nicht geschuetztes Attribut folgt dem Objekt bis auf ein Verbot` |
| E47 | `ModelEvaluation.kt` | Regel des Mandanten passt auf jede Ressource | rot: `Regel des Mandanten passt allein auf die Frage nach dem Mandanten` |
| E48 | `ModelEvaluation.kt` | Typ der Regel ungeprüft | rot: `Regel des Mandanten passt allein auf die Frage nach dem Mandanten`, `Regel greift allein bei genannter Aktion und gleichem Typ` |
| E49 | `ModelEvaluation.kt` | Regel ohne `path` trifft nicht | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (51) |
| E50 | `ModelEvaluation.kt` | Weg ohne Identität trifft | rot: `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` |
| E51 | `ModelEvaluation.kt` | `ALL_OF_TYPE`: Weg trifft immer | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen` |
| E52 | `ModelEvaluation.kt` | `ALL_OF_TYPE`: Weg trifft nie | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen` |
| E53 | `ModelEvaluation.kt` | `ANY_OF_TYPE`: Weg trifft immer | rot: `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` |
| E54 | `ModelEvaluation.kt` | `ANY_OF_TYPE`: Weg trifft nie | rot: `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` |
| E55 | `ModelEvaluation.kt` | `NEW`: Teil Verbot | rot: `NEW liest vorgeschlagene Werte und Erlaubnis mit Weg trifft nicht` |
| E56 | `ModelEvaluation.kt` | `NEW`: Teil vorgeschlagene Beziehungen | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`, `Summe der Beziehungen laeuft nicht ueber` u. a. (4) |
| E57 | `ModelEvaluation.kt` | Zieltyp: Teil ohne `typeId` | rot: `target pruefen Typ Weg und Bedingung` |
| E58 | `ModelEvaluation.kt` | Zieltyp: Teil gleicher Typ | rot: `target pruefen Typ Weg und Bedingung` |
| E59 | `ModelEvaluation.kt` | Ziel ohne `path` trifft nicht | rot: `target pruefen Typ Weg und Bedingung` |
| E60 | `ModelEvaluation.kt` | Zielweg: Teil Identität vorhanden (`identity!!`) | rot: `target pruefen Typ Weg und Bedingung` |
| E61 | `ModelEvaluation.kt` | Ziel: Teil Typ | rot: `target pruefen Typ Weg und Bedingung` |
| E62 | `ModelEvaluation.kt` | Ziel: Teil Weg | rot: `target pruefen Typ Weg und Bedingung` |
| E63 | `ModelEvaluation.kt` | Ziel: Teil Bedingung | rot: `target pruefen Typ Weg und Bedingung` |
| E64 | `ModelEvaluation.kt` | Regel ohne Bedingung trifft nicht | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` u. a. (45) |
| E65 | `ModelEvaluation.kt` | `resource.*` nur, wenn jeder Name ihn liest | rot: `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` |
| E66 | `ModelEvaluation.kt` | `ALL_OF_TYPE` mit `resource.*` umgekehrt | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen` |
| E67 | `ModelEvaluation.kt` | `ANY_OF_TYPE` mit `resource.*` umgekehrt | rot: `ANY_OF_TYPE zaehlt Erlaubnisse mit Weg und Ressource und Verbote ohne sie` |
| E68 | `ModelEvaluation.kt` | fehlende Quelle umgekehrt | rot: `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt`, `ohne call ist eine Bedingung mit call unbekannt` u. a. (3) |
| E69 | `ModelEvaluation.kt` | fehlende Quelle ungeprüft | rot: `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt`, `ohne call ist eine Bedingung mit call unbekannt` u. a. (4) |
| E70 | `ModelEvaluation.kt` | unbekannte Bedingung umgekehrt | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt`, `unbestimmter Wert macht die Bedingung unbekannt` u. a. (3) |
| E71 | `ModelEvaluation.kt` | fehlende Identität für `subject.*` ungeprüft | rot: `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` |
| E72 | `ModelEvaluation.kt` | fehlendes Ziel für `target.*` ungeprüft | grün (auch mit gelöschtem Übersetzungsstand); äquivalent: `target.*` liest allein die Bedingung eines `target`, und eine Relationsfrage ohne bekanntes Ziel endet vorher |
| E73 | `ModelEvaluation.kt` | fehlendes `call` ungeprüft | rot: `ohne call ist eine Bedingung mit call unbekannt` u. a. (3) |
| E74 | `ModelEvaluation.kt` | unbestimmter Wert reicht nicht weiter | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt`, `unbestimmter Wert macht die Bedingung unbekannt` |
| E75 | `ModelEvaluation.kt` | `coalesce` liefert das erste Argument | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt` |
| E76 | `ModelEvaluation.kt` | `exists` wahr bei leerer Sammlung | rot: `exists ist bei leerer Sammlung falsch` |
| E77 | `ModelEvaluation.kt` | `isNull` umgekehrt | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt`, `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` |
| E78 | `ModelEvaluation.kt` | Rechnung mit fehlendem Argument unbestimmt statt fehlend | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt` |
| E79 | `ModelEvaluation.kt` | Rechnung mit fehlendem Argument ungeprüft | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt` |
| E80 | `ModelEvaluation.kt` | Vergleich mit fehlendem Argument fehlend statt unbestimmt | grün (auch mit gelöschtem Übersetzungsstand); Abweichung §6: Funktion mit fehlendem Argument unbestimmt statt fehlend |
| E81 | `ModelEvaluation.kt` | Vergleich mit fehlendem Argument ungeprüft | rot: `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt` u. a. (3) |
| E82 | `ModelEvaluation.kt` | leere Textliste hat einen Wert | rot: `exists ist bei leerer Sammlung falsch` |
| E83 | `ModelEvaluation.kt` | leere Zahlenliste hat einen Wert | rot: `exists ist bei leerer Sammlung falsch` |
| E84 | `ModelEvaluation.kt` | leere Dezimalliste hat einen Wert | rot: `exists ist bei leerer Sammlung falsch` |
| E85 | `ModelEvaluation.kt` | `eq` und `ne` vertauscht | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen`, `NEW liest vorgeschlagene Werte und Erlaubnis mit Weg trifft nicht` u. a. (8) |
| E86 | `ModelEvaluation.kt` | `not` ohne Negation | rot: `Vergleich und Verknuepfung liefern ihren Wahrheitswert` |
| E87 | `ModelEvaluation.kt` | `and` als `or` | rot: `Vergleich und Verknuepfung liefern ihren Wahrheitswert` |
| E88 | `ModelEvaluation.kt` | `or` als `and` | rot: `Vergleich und Verknuepfung liefern ihren Wahrheitswert` |
| E89 | `ModelEvaluation.kt` | `containsItem` zählt keine Elemente | rot: `Aufwand bis 10000 erlaubt und darueber Grenze`, `Aufwand zaehlt ueber alle Regeln der Entscheidung` u. a. (7) |
| E90 | `ModelEvaluation.kt` | `containsItem` umgekehrt | rot: `Vergleich und Verknuepfung liefern ihren Wahrheitswert`, `ohne call ist eine Bedingung mit call unbekannt` u. a. (8) |
| E91 | `ModelEvaluation.kt` | Zeitpunkte umgekehrt verglichen | rot: `Zeitpunkte sind geordnet` |
| E92 | `ModelEvaluation.kt` | Text mit vorzeichenbehafteten Bytes verglichen | rot: `Ordnung von Text vergleicht Codepunkte` |
| E93 | `ModelEvaluation.kt` | Text nach UTF-16 verglichen | rot: `Ordnung von Text vergleicht Codepunkte` |
| E94 | `ModelEvaluation.kt` | Aufwand `>=` statt `>` | rot: `Aufwand bis 10000 erlaubt und darueber Grenze`, `Aufwand zaehlt ueber alle Regeln der Entscheidung` u. a. (6) |
| E95 | `ModelEvaluation.kt` | Aufwand 10001 | rot: `Aufwand bis 10000 erlaubt und darueber Grenze`, `Grenze einer Regel schlaegt eine Erlaubnis` u. a. (6) |
| E96 | `ModelEvaluation.kt` | Text nach Zeichen statt UTF-8-Bytes gemessen | rot: `Wertgroesse bis 1 MiB erlaubt und darueber Grenze` |
| E97 | `ModelEvaluation.kt` | Zahlenliste mit 7 Bytes je Element | rot: `Wertgroesse bis 1 MiB erlaubt und darueber Grenze` |
| E98 | `ModelEvaluation.kt` | Dezimalliste mit 7 Bytes je Element | rot: `Wertgroesse bis 1 MiB erlaubt und darueber Grenze` |
| E99 | `ModelEvaluation.kt` | Textliste nach Zeichen gemessen | rot: `Liste von Texten misst die Summe ihrer Bytes` |
| E100 | `ModelEvaluation.kt` | Wertgröße `>=` statt `>` | rot: `Liste von Texten misst die Summe ihrer Bytes`, `Wertgroesse bis 1 MiB erlaubt und darueber Grenze` |
| E101 | `ModelEvaluation.kt` | Wertgröße 1048577 | rot: `Liste von Texten misst die Summe ihrer Bytes`, `Wertgroesse bis 1 MiB erlaubt und darueber Grenze` |
| P01 | `ModelPath.kt` | Gleichstand erweitert die Seite der Identität | rot: `Gleichstand erweitert die Seite des Objekts und sonst die mit weniger Beziehungen`, `Zyklus endet und ein erreichtes Paar loest die Grenze nicht aus` |
| P02 | `ModelPath.kt` | Seite mit mehr Beziehungen zuerst | rot: `Gleichstand erweitert die Seite des Objekts und sonst die mit weniger Beziehungen`, `Summe der Beziehungen laeuft nicht ueber` u. a. (6) |
| P03 | `ModelPath.kt` | Tiefe der Seite des Objekts nicht fortgeschrieben | rot: `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst` |
| P04 | `ModelPath.kt` | Tiefe der Seite der Identität nicht fortgeschrieben | rot: `Tiefe zaehlt beide Seiten wenn die Seite des Objekts zuletzt waechst` |
| P05 | `ModelPath.kt` | Weg nur, wenn jeder Knoten geteilt ist | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`, `target pruefen Typ Weg und Bedingung` u. a. (9) |
| P06 | `ModelPath.kt` | `NEW`: erster Schritt `REVERSE` folgt der vorgeschlagenen Beziehung | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen` |
| P07 | `ModelPath.kt` | `NEW`: Art der vorgeschlagenen Beziehung ungeprüft | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen` |
| P08 | `ModelPath.kt` | `NEW`: erster Schritt `ONCE` wiederholt | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen` |
| P09 | `ModelPath.kt` | `NEW`: erster Schritt nie wiederholt | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen` |
| P10 | `ModelPath.kt` | `NEW`: vorgeschlagene Beziehung ohne Tiefe | rot: `vorgeschlagene Beziehung zaehlt zur Tiefe` |
| P11 | `ModelPath.kt` | Zählung ohne Typprüfung des Knotens | grün (auch mit gelöschtem Übersetzungsstand); äquivalent: ein Knoten anderen Typs ist nie Ende einer Beziehung dieser Art, seine Zahl ist 0 |
| P12 | `ModelPath.kt` | negative Zahl angenommen | rot: `negative Zahl der Datenhaltung ist POLICY_UNAVAILABLE` |
| P13 | `ModelPath.kt` | Summe läuft über | rot: `Summe der Beziehungen laeuft nicht ueber` |
| P14 | `ModelPath.kt` | `ZERO_OR_MORE` ohne Ausgangsknoten | rot: `Wiederholung folgt ihrem Mass` |
| P15 | `ModelPath.kt` | jeder Schritt behält die Ausgangsknoten | rot: `Wiederholung folgt ihrem Mass` |
| P16 | `ModelPath.kt` | Erweiterung: Teil Typ des Knotens | grün (auch mit gelöschtem Übersetzungsstand); äquivalent wie P11: ein solcher Knoten hat keine Beziehung dieser Art |
| P17 | `ModelPath.kt` | Erweiterung: Teil Paar schon erweitert | rot: `Zyklus endet und ein erreichtes Paar loest die Grenze nicht aus`, `ein Paar wird je Seite hoechstens einmal erweitert` |
| P18 | `ModelPath.kt` | Grenze: Teil unbesuchtes Paar | rot: `Zyklus endet und ein erreichtes Paar loest die Grenze nicht aus` |
| P19 | `ModelPath.kt` | Grenze `>=` statt `>` | rot: `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst`, `Tiefe zaehlt beide Seiten wenn die Seite des Objekts zuletzt waechst` u. a. (4) |
| P20 | `ModelPath.kt` | Grenze ohne Tiefe der anderen Seite | rot: `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst`, `Tiefe zaehlt beide Seiten wenn die Seite des Objekts zuletzt waechst` |
| P21 | `ModelPath.kt` | `POLICY_MAX_DEPTH` 17 | rot: `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst`, `Tiefe zaehlt beide Seiten wenn die Seite des Objekts zuletzt waechst` u. a. (3) |
| P22 | `ModelPath.kt` | Wiederholung: Teil nicht `ONCE` | rot: `Wiederholung folgt ihrem Mass` |
| P23 | `ModelPath.kt` | Wiederholung: Teil Knoten unbesucht | grün (auch mit gelöschtem Übersetzungsstand); äquivalent: ein schon erweiterter Knoten wird beim Entnehmen übersprungen |
| P24 | `ModelPath.kt` | ruhende Beziehung nicht gemerkt | rot: `ruhende Beziehung allein erlaubt nicht` |
| P25 | `ModelPath.kt` | ruhende Beziehung: Teil Durchlauf mit ruhenden | rot: `ruhende Beziehung im Verbot verweigert` |
| P26 | `ModelPath.kt` | ruhende Beziehung: Teil nicht ruhend | rot: `ruhende Beziehung ohne Wirkung laesst ALLOW und Grenzen gelten je Durchlauf` |
| P27 | `ModelPath.kt` | Seite mit genau `PAGE_SIZE` Beziehungen beendet | rot: `Schritt folgt jeder Beziehung eines Knotens` |
| P28 | `ModelPath.kt` | kurze Seite beendet nicht | grün (auch mit gelöschtem Übersetzungsstand); äquivalent: nach einer kurzen Seite liefert die Sicht eine leere, die beendet und keinen Aufwand zählt |
| P29 | `ModelPath.kt` | leere Seite beendet nicht | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`, `target pruefen Typ Weg und Bedingung` u. a. (14) |
| P30 | `ModelPath.kt` | anderes Ende vertauscht | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`, `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` u. a. (18) |
| P31 | `ModelPath.kt` | Ende eines Schritts vertauscht | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`, `ohne Identitaet treffen permission und path nicht zu und subject ist unbekannt` u. a. (19) |
| T01 | `TenantModelPolicy.kt` | `check` ohne Prüfung des Geltungsraums | rot: `check loest den Stand allein im Geltungsraum auf` |
| T02 | `TenantModelPolicy.kt` | `checkCandidate` ohne Prüfung des Geltungsraums | rot: `check loest den Stand allein im Geltungsraum auf` |
| T03 | `TenantModelPolicy.kt` | `decide` ohne `rejectedStand` | rot: `abgewiesener Stand ergibt FAILED mit rejectedStand` |
| T04 | `TenantModelPolicy.kt` | Geltungsraum der Sicht ungeprüft | rot: `fremder Geltungsraum ist ScopeViolation vor jedem Lesen` |
| T05 | `TenantModelPolicy.kt` | Transaktion der Sicht ungeprüft | rot: `fremder Geltungsraum ist ScopeViolation vor jedem Lesen` |
| T06 | `TenantModelPolicy.kt` | Mandant der Anfrage fest `t1` | rot: `Modell eines Mandanten wirkt nur in ihm`, `fremde und unbekannte Kennung liefern dieselbe Entscheidung` |
| T07 | `TenantModelPolicy.kt` | Sicht mit Frist wie ohne | rot: `Sicht mit Frist fuehrt die Entscheidung samt Katalog in der Frist aus` |
| T08 | `TenantModelPolicy.kt` | Frist der Sicht 5000 ms | rot: `Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE`, `Sicht mit Frist fuehrt die Entscheidung samt Katalog in der Frist aus` |
| T09 | `TenantModelPolicy.kt` | `POLICY_MAX_DURATION` 5000 ms | rot: `Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE` |
| T10 | `TenantModelPolicy.kt` | ohne Modell ALLOW | rot: `Modell eines Mandanten wirkt nur in ihm`, `ohne aktives Modell ist es DENY ohne Stand` |
| T11 | `TenantModelPolicy.kt` | Entscheidung ohne Stand | rot: `Entscheidung nennt den ausgewerteten Stand`, `Modell eines Mandanten wirkt nur in ihm` u. a. (4) |
| T12 | `TenantModelPolicy.kt` | Katalog fest mit Mandant `t1` gefragt | rot: `Modell eines Mandanten wirkt nur in ihm` |
| T13 | `TenantModelPolicy.kt` | Stand: Teil `packageId` | rot: `Inhalt eines anderen Stands wird nicht ausgewertet` |
| T14 | `TenantModelPolicy.kt` | Stand: Teil `version` | rot: `Inhalt eines anderen Stands wird nicht ausgewertet` |
| T15 | `TenantModelPolicy.kt` | Stand: Teil Digest | rot: `Inhalt eines anderen Stands wird nicht ausgewertet` |
| T16 | `TenantModelPolicy.kt` | Stand: Teil kanonische Form | rot: `Inhalt eines anderen Stands wird nicht ausgewertet` |
| T17 | `TenantModelPolicy.kt` | `decideBatch` in umgekehrter Reihenfolge | rot: `decideBatch gleicht decide je Anfrage in der Reihenfolge` |
| T18 | `TenantModelPolicy.kt` | `decideInstallation` ALLOW | rot: `decideInstallation verweigert ohne Modell der Installation` |
| T19 | `TenantModelPolicy.kt` | Dauer `>=` statt `>` | grün (auch mit gelöschtem Übersetzungsstand); äquivalent im Lauf: die Dauer ist auf die Nanosekunde nicht steuerbar; die Frist belegen T08, T09 und T20 |
| T20 | `TenantModelPolicy.kt` | Dauer ungeprüft | rot: `Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE` |
| T21 | `TenantModelPolicy.kt` | `RejectedModelLoad` als `FAILED` gefangen | rot: `abgewiesener Stand ergibt FAILED mit rejectedStand` |
| T22 | `TenantModelPolicy.kt` | `ScopeViolation` als `FAILED` gefangen | rot: `Ausfall der Sicht ergibt FAILED und Programmfehler erreichen den Aufrufer` |
| T23 | `TenantModelPolicy.kt` | `TransactionFailed` als `FAILED` gefangen | rot: `Ausfall der Sicht ergibt FAILED und Programmfehler erreichen den Aufrufer` |
| T24 | `TenantModelPolicy.kt` | jeder Code einer `BlfException` übernommen | rot: `Scheitern einer Regel ergibt FAILED auch neben Erlaubnis und Verbot`, `Ausfall der Sicht ergibt FAILED und Programmfehler erreichen den Aufrufer` |
| T25 | `TenantModelPolicy.kt` | `POLICY_LIMIT_EXCEEDED` als `POLICY_UNAVAILABLE` | rot: `Aufwand bis 10000 erlaubt und darueber Grenze`, `Aufwand zaehlt ueber alle Regeln der Entscheidung` u. a. (12) |
| T26 | `TenantModelPolicy.kt` | `java.lang.Error` als `FAILED` gefangen | rot: `Ausfall der Sicht ergibt FAILED und Programmfehler erreichen den Aufrufer` |
| T27 | `TenantModelPolicy.kt` | `check` fragt fest den Mandanten `t1` | rot: `check loest den Stand allein im Geltungsraum auf` |
| C01 | `ModelCaseState.kt` | Objekt fest im Mandanten `t1` | rot: `find liefert das Objekt im Mandanten der Sicht`, `page liefert aufsteigend nach Kennung hinter after` |
| C02 | `ModelCaseState.kt` | Beziehung fest im Mandanten `t1` | rot: `relations liefert je Art und Ende nach relationId hinter after` |
| C03 | `ModelCaseState.kt` | `page`: Teil Typ | rot: `page liefert aufsteigend nach Kennung hinter after` |
| C04 | `ModelCaseState.kt` | `page`: Teil ohne `after` | rot: `page liefert aufsteigend nach Kennung hinter after` |
| C05 | `ModelCaseState.kt` | `page`: `after` eingeschlossen | rot: `page liefert aufsteigend nach Kennung hinter after` |
| C06 | `ModelCaseState.kt` | `page` nach vorzeichenbehafteter UUID sortiert | rot: `page liefert aufsteigend nach Kennung hinter after` |
| C07 | `ModelCaseState.kt` | `page` unsortiert | rot: `page liefert aufsteigend nach Kennung hinter after` |
| C08 | `ModelCaseState.kt` | `page` ohne `limit` | rot: `page liefert aufsteigend nach Kennung hinter after` |
| C09 | `ModelCaseState.kt` | `count`: Teil Art | rot: `count zaehlt je Art und Ende`, `Zyklus endet und ein erreichtes Paar loest die Grenze nicht aus` u. a. (3) |
| C10 | `ModelCaseState.kt` | `count`: Teil Knoten und Ende | rot: `count zaehlt je Art und Ende`, `Zyklus endet und ein erreichtes Paar loest die Grenze nicht aus` u. a. (4) |
| C11 | `ModelCaseState.kt` | `relations`: Teil Art | rot: `relations liefert je Art und Ende nach relationId hinter after`, `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst` u. a. (7) |
| C12 | `ModelCaseState.kt` | `relations`: Teil Knoten und Ende | rot: `Verbot mit Weg beginnt bei NEW mit den vorgeschlagenen Beziehungen`, `Tiefe zaehlt beide Seiten wenn die Seite der Identitaet zuletzt waechst` u. a. (9) |
| C13 | `ModelCaseState.kt` | `relations`: `after` eingeschlossen | rot: `relations liefert je Art und Ende nach relationId hinter after` |
| C14 | `ModelCaseState.kt` | `relations` ohne `limit` | rot: `relations liefert je Art und Ende nach relationId hinter after` |
| C15 | `ModelCaseState.kt` | `dormant` immer falsch | rot: `relations liefert je Art und Ende nach relationId hinter after`, `ruhende Beziehung allein erlaubt nicht` u. a. (3) |
| C16 | `ModelCaseState.kt` | Ende einer Beziehung vertauscht | rot: `count zaehlt je Art und Ende`, `relations liefert je Art und Ende nach relationId hinter after` u. a. (20) |

**Mutationen der Nachschau (2026-12-11).** Q1, Q7 und Q8 sind die Proben des Code-Reviews; Q9 bis Q12 treffen die
neu belegten Zweige. Gelaufen im eigenen Arbeitsbaum open-iam-mut-330 auf 53d28ebbe, Q11 ein zweites Mal auf
a7199defb mit gelöschtem Übersetzungsstand; a7199defb fügt allein Zusicherungen hinzu. Q13 und Q14 sind die Proben der
Nachschau r2 (Q13 entfernt in `missingSource` die Zeile `principal.`, Q14 liest für `principal.issuer` die
`principalId`); sie liefen im selben Arbeitsbaum auf 4111811e0. Der Arbeitsbaum ist danach entfernt.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| Q1 | `ModelPath.kt` | Warteschlange allein nach Kennung statt nach Tiefe, dann Kennung | rot: `Tiefe zaehlt auf dem kuerzesten Weg` |
| Q7 | `TenantModelPolicy.kt` | `PackageFormatException` aus `reader.read` in `checkedActive` als kein Modell | rot: `Stand mit nicht registrierter Kennung ist POLICY_UNAVAILABLE` |
| Q8 | `ModelEvaluation.kt` | Ordnungsvergleich ohne Zahl, Text, Zeitpunkt ergibt `0` | rot: `Typfehler ueber einen Wert der Sicht ergibt FAILED` |
| Q9 | `ModelEvaluation.kt` | `exists` über `proposedProtected` falsch | rot: `NEW mit geschuetztem Vorschlag kennt das Dasein und nicht den Wert` |
| Q10 | `ModelEvaluation.kt` | `isNull` über `proposedProtected` wahr | rot: `NEW mit geschuetztem Vorschlag kennt das Dasein und nicht den Wert` |
| Q11 | `ModelEvaluation.kt` | Wert aus `proposedProtected` nicht unbestimmt | auf 53d28ebbe grün; rot auf a7199defb: `NEW mit geschuetztem Vorschlag kennt das Dasein und nicht den Wert` |
| Q12 | `ModelEvaluation.kt` | `not` über einen Nicht-`BOOLEAN` als falsch statt Typfehler | rot: `Typfehler ueber einen Wert der Sicht ergibt FAILED` |
| Q13 | `ModelEvaluation.kt` | Fehlen nicht geprüft | rot: `ohne principal ist eine Bedingung mit principal unbekannt` |
| Q14 | `ModelEvaluation.kt` | liest `principalId` | rot: `ohne principal ist eine Bedingung mit principal unbekannt` |

**Mutationen nach der Verifikation (2026-12-11).** V04 ist die Probe des Verifikationsreports, V04b dieselbe Frage für
`or`, V04c die Probe der Nachverifikation r2. Zuletzt gelaufen im eigenen Arbeitsbaum open-iam-mut-330 auf 56dca9383,
danach entfernt. Die Regel nach `SPEC-385` Nr. 4 und `SPEC-460` Nr. 10 steht je Funktion in der Matrix unten: Ohne
Kurzschluss zählt jeder fehlende Wert, außer bei `exists`, `isNull` und `coalesce`, und jeder Fehler bei jeder Funktion,
auch hinter dem Glied, das das Ergebnis schon entscheidet, und in jeder Schachtelung. Der Fall zum Kurzschluss nimmt
deshalb neben `and` unter einem Verbot und `or` unter einer Erlaubnis die Proben P1 (`not(and(falsch, fehlend))` unter
einer Erlaubnis) und P2 (`not(or(wahr, fehlend))` unter einem Verbot) auf: Sie tragen mehr, weil kein anderer Fall `not`
über einem unbekannten Argument prüft. Die Probe P3 ist der Fall `ein Fehler hinter einem fehlenden Argument ergibt
FAILED`.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| V04 | `ModelEvaluation.kt` | `and` hört nach dem ersten `false` auf | rot: `ohne Kurzschluss zaehlt ein fehlender Wert hinter dem entscheidenden Glied` |
| V04b | `ModelEvaluation.kt` | `or` hört nach dem ersten `true` auf | rot: derselbe Fall und `fehlender Wert macht die Bedingung ausserhalb von exists isNull und coalesce unbekannt` |
| V04c | `ModelEvaluation.kt` | jede Funktion außer `exists`, `isNull`, `coalesce` hört nach dem ersten fehlenden oder unbestimmten Argument auf | rot: `ein Fehler hinter einem fehlenden Argument ergibt FAILED` |

**Plan nach der Nachverifikation r3 (2026-12-11, vor den Fällen).** Grundlage ist der Report
`docs/reviews/2026-12-11-slice-330-verifikation-r3.md`. Die Regel ohne Kurzschluss wird nicht mehr in einem Satz,
sondern je Funktion und Argumentstelle festgehalten, in der Matrix unten. Ein neuer Testfall
`ModelConditionMatrixTest` prüft sie in wenigen Schleifen: Jede Zeile wird an vier Ständen ausgewertet (Wert
vorhanden, fehlt, unbestimmt, Fehler im Argument), und der Stand „vorhanden“ ist zugleich die Kontrolle ohne Fehler.
Den Wert einer Bedingung liest der Fall aus zwei Modellen ab: Eine Erlaubnis allein mit ihr trifft bei „wahr“ zu, ein
Verbot neben `read_all` bei „falsch“ nicht; „unbekannt“ verweigert in beiden, ein Fehler ergibt `FAILED` mit
`POLICY_UNAVAILABLE`. Das Argument ist `div(amount, d)` über das `DECIMAL`-Attribut `amount` mit dem Wert 4: Mit
`d` = 1 liefert es 4, mit `d` = 0 scheitert es an der Division (Auswertungsfehler, kein Typfehler); ein boolesches
Argument ist `eq(div(amount, d), 4)`. Eine Funktion mit Zahlenergebnis steht unter `isNull`, damit „fehlt“ von
„unbekannt“ unterscheidbar ist. Eine zweite Schleife setzt je zweistelliger Funktion an die andere Stelle ein fehlendes
Argument (`add(rank, 0)` bzw. `eq(rank, 1)` mit fehlendem `rank`): Der Fehler dahinter und davor zählt. Danach laufen
V04 bis V04d und je Funktionsgruppe eine Mutation „hört nach dem ersten entscheidenden Argument auf“ im eigenen
Arbeitsbaum.

Matrix nach `SPEC-460` Nr. 10 über die Funktionen von `SPEC-186` Nr. 2 und 3. Kürzel: „10 a)“ ist `SPEC-460` Nr. 10
a), „7 b)“ `SPEC-340` Nr. 7 b), „385/2“ `SPEC-385` Nr. 2 und 6. „unbekannt“ heißt: Eine Erlaubnis trifft nicht zu, ein
Verbot zu (`SPEC-385` Nr. 4). Ein Fehler zählt bei jeder Funktion und an jeder Stelle, auch hinter dem Argument, das
`and`, `or` oder `coalesce` schon entscheidet (10 b)); ausgenommen sind `exists`, `isNull` und `coalesce` allein beim
fehlenden Wert (10 a), c)).

| Funktion | Stelle | Wert fehlt | Wert unbestimmt | Fehler im Argument |
|---|---|---|---|---|
| `and`, `or` | jede, auch hinter `false` bzw. `true` | Ergebnis fehlt, unbekannt (10 a), e), 385/4) | unbekannt (7 b)) | `FAILED` (10 b), 385/2) |
| `not` | 0 | unbekannt (10 a), e)) | unbekannt, auch verneint (7 b)) | `FAILED` (10 b)) |
| `eq`, `ne`, `lt`, `le`, `gt`, `ge` | 0, 1 | unbekannt (10 a), e)) | unbekannt (7 b)) | `FAILED` (10 b)) |
| `containsItem` | 0 (`call.permissions`, `principal.systemRoles`) | `call.permissions`: Quelle fehlt, unbekannt (`SPEC-385` Nr. 3); `principal.systemRoles` fehlt nie | keine der Quellen trägt einen | `FAILED` aus dem `attr`-Knoten: Größenlimit, `POLICY_LIMIT_EXCEEDED` (`SPEC-385` Nr. 6) |
| `containsItem` | 1 | unbekannt (10 a), e)) | unbekannt (7 b)) | `FAILED` aus dem `attr`-Knoten: Größenlimit (`SPEC-385` Nr. 6) |
| `add`, `sub`, `mul`, `div` | 0, 1 | Ergebnis fehlt (10 a)) | unbekannt (7 b)) | `FAILED` (10 b)) |
| `abs`, `floor`, `ceil`, `round` | 0 (bei `round` 1 allein Literal) | Ergebnis fehlt (10 a)) | unbekannt (7 b)) | `FAILED` (10 b)) |
| `min`, `max` | 0, 1 | Ergebnis fehlt (10 a)) | unbekannt (7 b)) | `FAILED` (10 b)) |
| `min`, `max` | 0 als Liste | Liste fehlt oder ist leer: fehlt (10) | unbekannt (7 b)) | `FAILED` aus dem `attr`-Knoten: Größenlimit (`SPEC-385` Nr. 6), 38 Stellen (Lücke in §6) |
| `toNumber` | 0 | Ergebnis fehlt (10 a)) | unbekannt (7 b)) | `FAILED` aus dem `attr`-Knoten: Größenlimit (`SPEC-385` Nr. 6); ein nicht lesbarer Text ist `FAILED` (`SPEC-460` Nr. 7 a)) |
| `coalesce` | 0, 1, auch hinter dem gewählten | übersprungen; fehlen alle, fehlt das Ergebnis (10 c)) | unbekannt, auch hinter dem gewählten (7 b)) | `FAILED`, auch hinter dem gewählten (10 b)) |
| `isNull` | 0 | wahr (10 c)) | unbekannt (7) | `FAILED` (10 b)) |
| `exists` | 0 (`attr`-Knoten) | falsch (10 c)) | unbekannt (7); bei `NEW` mit geschütztem Vorschlag wahr (`SPEC-385` Nr. 8 c)) | `FAILED` aus dem `attr`-Knoten: Größenlimit (`SPEC-385` Nr. 6), 38 Stellen (Lücke in §6) |
| `in`, `if`, Text, `size`, `isEmpty`, `distinct`, `dateAdd`, `dateDiff`, `toText` | jede | wie oben nach 10 a) bis c); `if` wertet den nicht gewählten Zweig aus (10 b)) | unbekannt (7 b)) | `FAILED` (10 b)) |

Die letzte Zeile ist nicht erreichbar: Der Leser nimmt diese Funktionen nicht an; die Abweichung trägt
[slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md). Der Fehler aus einem `attr`-Knoten ist
`FAILED` mit `POLICY_LIMIT_EXCEEDED`; ihn decken die Grenzfälle `Wertgroesse bis 1 MiB erlaubt und darueber Grenze` und
`Liste von Texten misst die Summe ihrer Bytes` am `attr`-Knoten. Zwei Stände nebeneinander regelt die Paarmatrix unten.

**Ergebnis der Matrix (2026-12-11).** `ModelConditionMatrixTest` prüft jede Zelle der Einzelmatrix bis auf den Fehler
aus dem `attr`-Knoten, den die Grenzfälle decken; alle sind auf e255e32d1 grün, der Code weicht von keiner ab. Die
bekannte Abweichung A1 in §6 betrifft ein fehlendes Ergebnis von Logik und Vergleich unter `isNull` und `coalesce`; die
Matrix prüft Logik und Vergleich deshalb allein auf oberster Ebene. Die Mutationen liefen im eigenen Arbeitsbaum
open-iam-mut-330 auf e255e32d1, danach entfernt; „hört auf“ heißt: wertet die übrigen Argumente nicht mehr aus.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| V04 | `ModelEvaluation.kt` | `and` hört nach dem ersten `false` auf | rot: `Logik und Vergleich zaehlen jedes Argument` und der Fall zum Kurzschluss |
| V04b | `ModelEvaluation.kt` | `or` hört nach dem ersten `true` auf | rot: dieselben, `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle` u. a. |
| V04c | `ModelEvaluation.kt` | jede Funktion außer `exists`, `isNull`, `coalesce` hört nach dem ersten fehlenden oder unbestimmten Argument auf | rot: `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle`, `ein Fehler hinter einem fehlenden Argument ergibt FAILED` |
| V04d | `ModelEvaluation.kt` | `coalesce` hört nach dem ersten vorhandenen Argument auf | rot: `coalesce zaehlt Fehler und unbestimmte Werte auch hinter dem gewaehlten Argument` |
| V04e | `ModelEvaluation.kt` | `and` und `or` hören nach dem ersten fehlenden oder unbestimmten Argument auf | rot: `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle` |
| V04f | `ModelEvaluation.kt` | Vergleiche und `containsItem` hören nach dem ersten fehlenden oder unbestimmten Argument auf | rot: derselbe Fall und `ein Fehler hinter einem fehlenden Argument ergibt FAILED` |
| V04g | `ModelEvaluation.kt` | Rechenarten, `min`, `max`, `round`, `toNumber` u. a. hören nach dem ersten fehlenden oder unbestimmten Argument auf | rot: `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle` |
| V04h | `ModelEvaluation.kt` | `coalesce` hört nach dem ersten vorhandenen, nicht unbestimmten Argument auf | rot: `coalesce zaehlt Fehler und unbestimmte Werte auch hinter dem gewaehlten Argument` |
| V04i | `ModelEvaluation.kt` | `coalesce` wählt vor der Prüfung auf unbestimmt | rot: derselbe Fall |
| V04j | `ModelEvaluation.kt` | `coalesce`, `exists` und `isNull` vor der Prüfung auf unbestimmt | rot: `Rechnen und isNull zaehlen jedes Argument`, `Stellen ohne erzeugbaren Fehler folgen fehlendem und unbestimmtem Wert` u. a. |
| V04k | `ModelEvaluation.kt` | `and`, `or` und `not` hören nach dem ersten unbestimmten Argument auf | rot: `neben einem fehlenden Argument zaehlt der Fehler an jeder Stelle` |

Einstellige Funktionen (`not`, `abs`, `floor`, `ceil`, `toNumber`, `isNull`) haben kein Argument hinter einem
entscheidenden; für sie gibt es diese Mutation nicht.

**Plan nach der Nachverifikation r4 (2026-12-11, vor den Fällen).** Grundlage ist der Report
`docs/reviews/2026-12-11-slice-330-verifikation-r4.md`. Die Einzelmatrix oben prüft jeden Stand eines Arguments allein;
die Paarmatrix prüft zwei Argumente in allen 16 Paaren der Stände vorhanden, fehlt, unbestimmt und Fehler, damit auch
beide Reihenfolgen. Rangfolge der Stände nach `SPEC-460` Nr. 10 a) bis d), `SPEC-385` Nr. 2 und 4 und `SPEC-340` Nr. 7
b), in dieser Ordnung angewandt:

1. **Fehler:** Scheitert die Auswertung eines Arguments, an jeder Stelle und neben jedem anderen Stand, ist die
   Entscheidung `FAILED` (Nr. 10 b): jedes Argument wird ausgewertet; `SPEC-385` Nr. 2: eine gescheiterte Auswertung
   geht dem Verbot vor).
2. **Unbestimmt:** Sonst ist eine Bedingung, die einen unbestimmten Wert nennt, unbekannt, bei jeder Funktion, auch
   bei `exists`, `isNull` und `coalesce` und neben einem fehlenden Wert (`SPEC-340` Nr. 7 b), Nr. 10 d)). Ausnahme
   nach `SPEC-385` Nr. 8 c): Bei `NEW` ist `exists` über einem Attribut in `proposedProtected` wahr und `isNull`
   falsch.
3. **Fehlt:** Sonst gilt Nr. 10 a) und c): Das Ergebnis fehlt, außer bei `exists` (falsch), `isNull` (wahr) und
   `coalesce` (erstes nicht fehlendes Argument); ein fehlendes Ergebnis der Bedingung ist unbekannt (Nr. 10 e)).
4. **Vorhanden:** Sonst der Wert der Funktion.

Paarmatrix, je Paar in beiden Reihenfolgen. Die Argumente sind `div(amount, d)` und `div(rank, d)` mit `amount` = 4
und `rank` = 7 (`d` = 0 beim Stand Fehler); Rechenarten und `min`/`max` stehen unter `isNull`, `coalesce` unter
`isNull` und unter `eq(·, 4)`.

| Paar | Logik `and`, `or` | Vergleich `eq` bis `ge` | Rechenarten unter `isNull` | `coalesce` | `min`, `max` unter `isNull` |
|---|---|---|---|---|---|
| vorhanden, vorhanden | Wert (Kontrolle) | Wert (Kontrolle) | falsch (Kontrolle) | erstes Argument (Kontrolle) | falsch (Kontrolle) |
| vorhanden, fehlt | unbekannt (Regel 3) | unbekannt (Regel 3) | wahr: fehlt (Regel 3) | das vorhandene (Regel 3) | wahr: fehlt (Regel 3) |
| fehlt, fehlt | unbekannt | unbekannt | wahr | fehlt: `isNull` wahr, `eq` unbekannt | wahr |
| unbestimmt neben vorhanden, fehlt oder unbestimmt | unbekannt (Regel 2) | unbekannt | unbekannt | unbekannt | unbekannt |
| Fehler neben jedem Stand | `FAILED` (Regel 1) | `FAILED` | `FAILED` | `FAILED` | `FAILED` |

Fälle: je Gruppe ein Durchlauf über alle 16 Paare in `ModelConditionMatrixTest`. Die Erwartung jeder Zelle bildet die
Rangfolge oben, die Gruppe trägt allein den Wert bei „vorhanden“ und „fehlt“. Gelesen wird der Wert über Erlaubnis und
Verbot wie bisher. Mutationen: R4b und R4c des Reports und je Gruppe eine, die zwei Stände der Rangfolge vertauscht,
im eigenen Arbeitsbaum.

**Ergebnis der Paarmatrix (2026-12-11).** Fünf Fälle in `ModelConditionMatrixTest` prüfen je Gruppe alle 16 Paare:
`Paarmatrix der Logik` 128 Paare (`and` und `or` mit wahren, falschen und gemischten Gliedern), `Paarmatrix der
Vergleiche` 192 (sechs Vergleiche in beiden Argumentfolgen), `Paarmatrix der Rechenarten` 128 (vier Rechenarten in
beiden Argumentfolgen unter `isNull`), `Paarmatrix von coalesce` 64 (unter `isNull` und `eq`, beide Folgen), `Paarmatrix
von min und max` 96; zusammen 608 Paare, je Fall gegen die Zahl geprüft. Alle sind auf 799523073 grün; der Code weicht
von keiner Zelle der Paarmatrix ab. Paarmatrix, Einzelmatrix und Grenzfälle am `attr`-Knoten tragen jede erreichbare
Zelle auf oberster Ebene; die Schachtelung trägt die Schachtelungsmatrix unten. Die Mutationen liefen im eigenen
Arbeitsbaum open-iam-mut-330 auf 799523073, danach entfernt.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| R4b | `ModelEvaluation.kt` | Vergleiche, Rechenarten, `min`, `max` hören nach dem ersten unbestimmten Argument auf (Report r4) | rot: `Paarmatrix der Vergleiche`, `Paarmatrix der Rechenarten`, `Paarmatrix von min und max` |
| R4c | `ModelEvaluation.kt` | Rechenarten liefern „fehlt“ vor der Prüfung auf unbestimmt (Report r4) | rot: `Paarmatrix der Rechenarten`, `Paarmatrix von min und max` |
| R4L | `ModelEvaluation.kt` | Logik: unbestimmt vor Fehler (`and`, `or` hören nach dem ersten unbestimmten Argument auf) | rot: `Paarmatrix der Logik` u. a. |
| R4V | `ModelEvaluation.kt` | Vergleich: unbestimmt vor Fehler | rot: `Paarmatrix der Vergleiche` |
| R4V2 | `ModelEvaluation.kt` | Vergleich: fehlt vor Fehler | rot: `Paarmatrix der Vergleiche` u. a. |
| R4R | `ModelEvaluation.kt` | Rechenarten: unbestimmt vor Fehler | rot: `Paarmatrix der Rechenarten` |
| R4C | `ModelEvaluation.kt` | `coalesce`: fehlt-Ausnahme vor unbestimmt (wählt vor der Prüfung auf unbestimmt) | rot: `Paarmatrix von coalesce` u. a. |
| R4M | `ModelEvaluation.kt` | `min`, `max`: fehlt vor unbestimmt | rot: `Paarmatrix von min und max` |

**Plan nach der Nachverifikation r5 (2026-12-11, vor den Fällen).** Grundlage ist der Report
`docs/reviews/2026-12-11-slice-330-verifikation-r5.md`. Der Befund Z-1 (R5a: ein unbestimmter Vergleich wird unter
`isNull` oder `coalesce` zu „fehlt“) wird an der ganzen Klasse geschlossen: jeder Stand des Arguments einer inneren
Funktion aus Logik, Vergleich und `containsItem`, geschachtelt unter `isNull`, `coalesce` an beiden Stellen und `not`.

Schachtelungsmatrix. Innen stehen `and`, `or`, `not`, `eq`, `ne`, `lt`, `le`, `gt`, `ge` über dem Argument
`div(amount, d)` und `containsItem(call.permissions, name)` über `name`, jede mit einem Wert wahr und einem Wert falsch,
damit die Weitergabe sichtbar ist. Das zweite Argument von `coalesce` ist das Gegenteil des inneren Werts. Der Stand
Fehler ist bei `div(amount, d)` die Division durch null (`POLICY_UNAVAILABLE`), bei `name` ein Text über 1 MiB
(`POLICY_LIMIT_EXCEEDED`, `SPEC-385` Nr. 6).

| Stand des inneren Arguments | `isNull(innen)` | `coalesce(innen, x)` | `coalesce(x, innen)` | `not(innen)` |
|---|---|---|---|---|
| vorhanden | falsch (Nr. 10 c)) | Wert von innen (Nr. 10 c)) | `x` (Nr. 10 c)) | verneinter Wert |
| fehlt | wahr (Nr. 10 a), c)); Abweichung A1 | `x` (Nr. 10 a), c)); Abweichung A1 | `x` (Nr. 10 c)); Abweichung A1 | unbekannt (Nr. 10 a), e)) |
| unbestimmt | unbekannt (`SPEC-340` Nr. 7 b), Nr. 10 d)) | unbekannt (ebenda) | unbekannt (ebenda) | unbekannt, auch verneint (`SPEC-340` Nr. 7 b)) |
| Fehler | `FAILED` (Nr. 10 b), `SPEC-385` Nr. 2) | `FAILED` (ebenda) | `FAILED`, auch hinter dem gewählten (ebenda) | `FAILED` (ebenda) |

„Nr.“ ohne Präfix ist `SPEC-460`. Die drei Zellen „fehlt“ unter `isNull` und `coalesce` sind die Abweichung A1 in §6:
Der Code macht das innere Ergebnis unbekannt statt fehlend. Sie bekommen keinen Fall, der das Ist festschreibt; A1
gilt allein für den fehlenden Wert. Jede andere Zelle prüft der Fall `Schachtelungsmatrix unter isNull coalesce und
not` in einem Durchlauf, mit dem Stand vorhanden als Kontrolle. Mutationen in der Wegwerfkopie: R5a des Reports und je
Wrapper eine, die den inneren Stand falsch weiterreicht (`isNull` wertet unbestimmt als fehlend, `coalesce` überspringt
unbestimmt, `not` verneint unbestimmt, jeder der drei verschluckt einen Fehler).

**Ergebnis der Schachtelungsmatrix (2026-12-11).** Der Fall `Schachtelungsmatrix unter isNull coalesce und not` in
`ModelConditionNestingTest` prüft 14 innere Funktionen unter vier Wrappern in vier Ständen, ohne die 42 Zellen von A1:
182 Zellen, gegen die Zahl geprüft. Alle sind auf 76174c452 grün; außer A1 weicht der Code von keiner Zelle ab. Die
Mutationen liefen im eigenen Arbeitsbaum open-iam-mut-330 auf 76174c452, danach entfernt; jede ist rot auch durch
diesen Fall.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| R5a | `ModelEvaluation.kt` | Logik, Vergleich und `containsItem` liefern bei unbestimmtem Argument „fehlt“ (Report r5) | rot: `Schachtelungsmatrix unter isNull coalesce und not` |
| R5i | `ModelEvaluation.kt` | `isNull` wertet unbestimmt als fehlend (wahr) | rot: derselbe Fall, `Rechnen und isNull zaehlen jedes Argument` u. a. |
| R5c | `ModelEvaluation.kt` | `coalesce` überspringt unbestimmt wie fehlend | rot: derselbe Fall, `Paarmatrix von coalesce` u. a. |
| R5n | `ModelEvaluation.kt` | `not` verneint unbestimmt zu falsch | rot: derselbe Fall, `Logik und Vergleich zaehlen jedes Argument` u. a. |
| R5ei | `ModelEvaluation.kt` | `isNull` verschluckt einen Fehler als fehlend | rot: derselbe Fall, `Rechnen und isNull zaehlen jedes Argument` u. a. |
| R5ec | `ModelEvaluation.kt` | `coalesce` verschluckt einen Fehler als fehlend | rot: derselbe Fall, `Paarmatrix von coalesce` u. a. |
| R5en | `ModelEvaluation.kt` | `not` verschluckt einen Fehler als unbestimmt | rot: derselbe Fall, `Logik und Vergleich zaehlen jedes Argument` |

**Plan der Nachschau zum Code-Review (2026-12-11, vor den Fällen).** Grundlage ist der Report
`docs/reviews/2026-12-11-slice-330-code.md` mit F-1 bis F-7.

- F-1: Ein Fall in `ModelPathDecisionTest` hält die Tiefe auf dem kürzesten Weg (`SPEC-385` Nr. 5). Ein kurzer Weg
  führt über einen Knoten mit großer Kennung, ein längerer Zweig über Knoten mit kleineren Kennungen zum selben
  Knoten. Von dort reicht eine Kette genau bis zur Summe 16. Erwartet ist `ALLOW`, mit einer Beziehung mehr die Grenze.
- F-2: Ein Fall in `TenantModelPolicyTest` belegt je Art, dass ein aktiver Stand mit einer nicht registrierten Typ-,
  Attribut- oder Relationskennung `FAILED` mit `POLICY_UNAVAILABLE` ergibt (`SPEC-385` Nr. 6). Für `rejectedStand`
  legt Nr. 6 nichts fest; der Fall prüft es nicht.
- F-3: Ein Fall in `ModelDecisionTest` belegt einen Typfehler über die Werte der Sicht (`SPEC-385` Nr. 6): `lt` über
  `name` mit einem `INTEGER` der Sicht und `not` über `open` mit einem `TEXT` der Sicht ergeben `FAILED` mit
  `POLICY_UNAVAILABLE`. Die Aussagen „unerreichbar“ in §3 werden je Zweig gegen Anfrage und Sicht geprüft, nicht allein
  gegen den Leser. Ein Zweig, den eine Anfrage erreicht, bekommt einen Fall nach der Spezifikation oder einen Punkt in
  §6. Das betrifft `proposedProtected` (`SPEC-385` Nr. 8 c)) und `TENANT` bzw. `RECORD` mit Typ.
- F-4: §6 führt den Abgleich des Digests als Abweichung (`SPEC-041` d) und e), `SPEC-382` Nr. 1 b)); Paket, Version
  und kanonische Form bleiben Lücke, soweit der Wortlaut sie nicht nennt.
- F-5: Jede der 64 KDoc-Stellen wird gegen den Wortlaut gelesen und korrigiert, wo die Stelle die Aussage nicht trägt.
- F-6: Der Verweis im KDoc nennt slice-330 §6.
- F-7: `SPEC-460` Nr. 7 a) spricht von Ergebnissen; ein gelesener `DECIMAL` über 38 Stellen bekommt einen Punkt in §6.
- Mutationen Q1, Q7 und Q8 des Reports laufen nach dem Commit der Fälle in einem eigenen Arbeitsbaum; jede ist rot.

**Planänderung nach der Verifikation (2026-12-11, vor den Fällen).** Grundlage ist der Report
`docs/reviews/2026-12-11-slice-330-verifikation.md`.

- V-2: DoD Punkt 1 und §1 engen [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) auf b)
  ein. `PolicyPort` hat weder Erklärung noch Liste; a) und c) bis g) gehören den Berechtigungsabfragen (`SPEC-387`),
  die nicht Gegenstand sind. Der Fall zu `decideBatch` nennt b) und belegt beide Hälften: Jede Entscheidung gleicht
  der einzelnen, und eine, die sich nicht treffen lässt, ist mit ihrer Fehlerkennung ausgewiesen, ohne die übrigen zu
  ändern.
- V-1: Ein Fall in `ModelDecisionTest` belegt „ohne Kurzschluss“ (`SPEC-385` Nr. 4) für `and` unter einem Verbot. Die
  übrigen Operatoren der Bedingung werden auf dieselbe Frage geprüft; der Fall nimmt jeden auf, an dem ein Kurzschluss
  eine Entscheidung ändern kann. Die Probe V04 läuft danach in einem eigenen Arbeitsbaum.
- V-3: Das Klassen-KDoc von `ModelDecisionTest` nennt die Prüfung von `principal.*`.
- V-4, V-5, V-6: §6 nimmt V05 und V06 als Lücke auf und vermerkt zu A1 die Lesart; §3 nennt den Träger für `check` und
  `checkCandidate` der Installation.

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
  tragen oder nur bei einem Fehler des Werkzeugs laufen. **Ausgang:** weiter offen. `blf-policy` steht bei 76,4 % (923
  von 1208 Zeilen), Untergrenze 75; die 80 % trägt
  [slice-331](../in-progress/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md).
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. **Ausgang:** eingetreten. Vier Abweichungen und sieben Lücken unten, jede mit Träger in `open/`.

**Spec-Lücken und Abweichungen aus dem Lauf (2026-12-11).** Keiner dieser Punkte hat einen Fall, der das Ist
festschreibt; die Proben der Abweichungen liefen nicht eingecheckt auf efb3e53f7. Jeder nennt seinen Träger. Den
Digest führt die Nachschau zum Code-Review als Abweichung; Paket, Version und Form bleiben Lücke.

Abweichungen (die Spezifikation sagt es, der Code tut anderes):

- Funktion mit fehlendem Argument: Nach `SPEC-460` Nr. 10 a) fehlt das Ergebnis, `isNull` ist dann wahr, und `coalesce`
  liefert das nächste Argument (Nr. 10 c)); `SPEC-385` Nr. 4 macht nur einen fehlenden Wert außerhalb dieser drei
  unbekannt. Der Code macht einen Vergleich und jede andere Funktion außer den Rechenarten mit fehlendem Argument
  unbestimmt. Probe: `isNull(eq(rank, 1))` und `coalesce(eq(rank, 1), true)` mit fehlendem `rank` ergeben `DENY` statt
  `ALLOW`; Mutation E80 bleibt grün. Die Abweichung hängt an der Lesart von „außerhalb von `exists`, `isNull` und
  `coalesce`“ in Nr. 4: als „nicht darin geschachtelt“ gilt `SPEC-460` Nr. 10 a), und der Code weicht ab; als „von einer
  anderen Funktion gebraucht“ ist er konform. Der Träger legt zuerst die Lesart fest und gleicht erst dann den Code an.
  Träger:
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md).
- `NEW` mit erstem Schritt `ZERO_OR_MORE`: `SPEC-385` Nr. 8 c) wertet die vorgeschlagenen Beziehungen als Anfang der
  Kette. Bei `[document_parent ZERO_OR_MORE, document_editor]` und der vorgeschlagenen Beziehung `document_editor` zur
  Identität beginnt die Kette ohne Wiederholung mit dieser Beziehung; der Code nimmt als Anfang allein vorgeschlagene
  Beziehungen der Art des ersten Schritts. Probe: `ALLOW` statt `DENY`. Träger:
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).
- Digest des geladenen Stands: `SPEC-041` d) prüft beim Laden den `digest`, e) nennt einen falschen
  `RULE_PACKAGE_INTEGRITY_FAILED`, und `SPEC-382` Nr. 1 b) setzt `rejectedStand`, wenn die Prüfung eines gespeicherten
  Stands beim Laden scheitert; ohne die Angabe entsteht kein Audit-Ereignis nach `SPEC-041` i). Liefert der Katalog
  einen Stand, dessen Inhalt nicht zu seinem Digest passt, ist `decide` `FAILED` mit `POLICY_UNAVAILABLE` ohne
  `rejectedStand`. Probe: `rejectedStand` fehlt. Der Fall `Inhalt eines anderen Stands wird nicht ausgewertet` prüft
  `rejectedStand` nicht. Träger:
  [slice-376](../open/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md).
- Ausfall der Sicht mit `POLICY_LIMIT_EXCEEDED`: Nach `SPEC-382` Nr. 1 b) ist ein Ausfall beim Lesen durch die Sicht
  `FAILED` mit `POLICY_UNAVAILABLE`. Wirft die Sicht eine `BlfException` mit `POLICY_LIMIT_EXCEEDED`, übernimmt
  `TenantModelPolicy` diesen Code. Probe: `POLICY_LIMIT_EXCEEDED` statt `POLICY_UNAVAILABLE`. Träger:
  [slice-376](../open/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md).

Lücken (die Spezifikation sagt nichts, der Code entscheidet):

- `rejectedStand` bei Paket, Version und Form: Liefert der Katalog einen Stand, dessen Inhalt ein anderes `packageId`
  oder eine andere `version` nennt oder nicht kanonisch ist, ist `decide` `FAILED` mit `POLICY_UNAVAILABLE` ohne
  `rejectedStand`. `SPEC-041` d) nennt beim Laden den `digest`, `installationId`, `scope` und die Unterschriften; ob
  diese Abgleiche zur Prüfung beim Laden zählen und `rejectedStand` tragen, legt der Wortlaut nicht fest. Der Fall
  `Inhalt eines anderen Stands wird nicht ausgewertet` prüft `rejectedStand` nicht. Den Bericht von `checkCandidate`
  dafür trägt [slice-360](../open/slice-360-bericht-der-modellpruefung-festlegen.md). Träger:
  [slice-376](../open/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md).
- Identität mit `active` wahr, die die Sicht nicht kennt: `SPEC-382` Nr. 1 c) setzt `active` nur für eine vorhandene
  Identität. Was die Policy bei dieser Anfrage entscheidet, legt die Spezifikation nicht fest; der Code ergibt `DENY`,
  die Behandlung als fehlende Identität nach `SPEC-385` Nr. 3 bleibt grün (E07). Träger:
  [slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md).
- `explicit` an einer Frage außerhalb von `attribute.*` und `relation.*`: `SPEC-385` Nr. 7 nennt `explicit` allein für
  Attribute und Relationen; der Code beachtet es bei anderen Fragen nicht, die Probe, die es dort wie bei einer
  Relation wirken lässt, bleibt grün (E35). Träger:
  [slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md).
- Relationsfrage ohne Ziel oder mit einem Ziel, das die Sicht nicht kennt: Ob das Ergebnis `DENY` oder `FAILED` ist,
  legt die Spezifikation nicht fest; der Fall lässt beides zu, der Code ergibt `DENY`. Träger:
  [slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md).
- Aufwand einer ruhenden Beziehung im Durchlauf ohne sie: `SPEC-385` Nr. 6 zählt jede geprüfte Beziehung, Nr. 9 wertet
  „ohne die ruhenden“ aus; ob eine ruhende Beziehung, die der zweite Durchlauf liest und überspringt, als geprüft
  zählt, legt der Wortlaut nicht fest. Der Code bucht sie; die Mutation V05 der Verifikation, die das unterlässt,
  bleibt grün. Träger: [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).
- Aufwand einer vorgeschlagenen Beziehung anderer Art: Bei `NEW` bucht der Code allein vorgeschlagene Beziehungen der
  Art des ersten Schritts (`SPEC-385` Nr. 6 und Nr. 8 c)); ob die übrigen als geprüft zählen, legt der Wortlaut nicht
  fest. Die Mutation V06, die jede bucht, bleibt grün. Träger:
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md).
- `DECIMAL` über 38 Stellen aus der Sicht: `SPEC-460` Nr. 7 a) nennt ein `DECIMAL`-Ergebnis mit mehr als 38 Stellen
  `EVALUATION_ERROR`; für einen gelesenen Wert legt die Spezifikation nichts fest. Der Code prüft jeden Wert
  (`checkDigits`) und ergibt `FAILED`; die Mutation Q6 des Code-Reviews, die diese Prüfung entfernt, bleibt grün.
  Träger: [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md).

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

- **Was hat funktioniert:** Die Fälle liefen allein über `PolicyPort` und die Fixture aus slice-343, ohne Testnaht und
  ohne Hauptcode. Sieben Testdateien mit 82 Fällen, darunter die Einzel-, die Paar- und die Schachtelungsmatrix.
  `blf-policy` steigt von 825 auf 923 von 1208 Zeilen (76,4 %). Die Untergrenze ist nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 von 65 auf 75 angehoben,
  in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich, mit Zeile in der Historie. Jede Mutation der Tabellen
  in §3 ist rot oder mit Äquivalenz begründet. Ohne Äquivalenz grün bleiben allein E80 (Abweichung A1), E07, E35, V05,
  V06 und Q6; jede ist in §6 als Lücke oder Abweichung mit Träger benannt.
- **Was ging anders als geplant:** Nach zwei Review-Runden brauchte die Verifikation sechs Runden. Fünf davon fanden
  dieselbe Klasse, „Glied einer Bedingung ohne roten Fall“: V-1 (`and` ohne Kurzschluss), W-2 (Abbruch nach einem
  fehlenden Argument), X-1 (Fehler unter `exists`, `isNull`, `coalesce`), Y-2 (fehlend neben unbestimmt) und Z-1
  (Logik und Vergleich unter `isNull`, `coalesce`, `not`). Jede Korrektur schloss die gemeldete Zelle, die nächste
  Runde fand eine Nachbarzelle. Erst die Matrix aller Stände, ihrer Paare nach der Rangfolge und ihrer Schachtelung
  schloss die Klasse (r6). Die DoD nannte den Zustandsraum nicht, nur „jedes Glied einzeln mutiert“.
- **Reiner Test-Slice** (Auflage A-6): Start ist `be01da063` auf `main`, der Vorgänger des ersten Slice-Commits.
  `git diff --stat be01da063 cd352b557 -- . ':!stempel' ':!docs'` nennt 24 Dateien, 2938 Zeilen hinzu, 62 entfernt.
  Davon brachten die Merges von `main` (`c53fae10a`, `7dbd71d29`, zuletzt `71c504bc9`) 15 Dateien mit 755 hinzu und
  60 entfernt: `.claude/agents/`, `harness/`, die Durchstich-Fälle von slice-322 unter
  `referenzanwendung/src/durchstich/` und `make solid-check` aus slice-371
  (`git diff --stat be01da063 71c504bc9` mit denselben Ausschlüssen). Der Anteil dieses Slice ist
  `git diff --stat 71c504bc9 cd352b557 -- . ':!stempel' ':!docs'`: neun Dateien, 2183 Zeilen hinzu, 2 entfernt.
  Das sind sieben Testdateien unter `blf/core/blf-policy/src/test/`, `spec/specification.md` (`SPEC-539` und eine
  Zeile der Historie) und `tools/repo/coverage/untergrenzen.txt`. Dazu kommen sechs Dateien unter `stempel/`, die
  Stempel und Messdateien von `blf-policy` und der Referenzanwendung. Kein `src/main/` ändert sich seit `be01da063`
  (`git diff --stat be01da063 cd352b557 -- '**/src/main/**'` ist leer); Testnähte gibt es keine. Nach `cd352b557`
  ändern die Commits allein `docs/` und, was `make gates` schreibt, `stempel/`. Alle genannten Commits liegen auf
  `main` oder erreichen ihn mit dem Zweig; nach einem Rebase gilt `AGENTS.md` §6 („Ein Beleg mit Commit …“).
- **Doku-Update:** entfällt, kein öffentlicher Vertrag berührt.
- **Review:** [Code](../../../reviews/2026-12-11-slice-330-code.md) ·
  [Nachschau](../../../reviews/2026-12-11-slice-330-code-r2.md).
- **Verifikation:** [r1](../../../reviews/2026-12-11-slice-330-verifikation.md) ·
  [r2](../../../reviews/2026-12-11-slice-330-verifikation-r2.md) ·
  [r3](../../../reviews/2026-12-11-slice-330-verifikation-r3.md) ·
  [r4](../../../reviews/2026-12-11-slice-330-verifikation-r4.md) ·
  [r5](../../../reviews/2026-12-11-slice-330-verifikation-r5.md) ·
  [r6](../../../reviews/2026-12-11-slice-330-verifikation-r6.md). Verdikt r6: DoD in den Punkten der Verifikation
  erfüllt, nicht Merge-blockierend; offen blieben allein die Auflagen A-2, A-6, A-7 und A-21, erfüllt in dieser Notiz.
- **Belege mit Commit** (Auflage A-21): Auf `cd352b557` liefen `make gates` (Exit 0, 368 s, Verifikation r6) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) `make durchstich` (Exit 0,
  432 Fälle, 716 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 58 s) und `make durchstich-ganzer-weg` (Exit 0,
  1 Fall, 48 s), je ohne Fehlschlag. Zusammen 822 s, der Messwert für den Trigger von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) in
  [Welle §3](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt). Der letzte Merge (`7dbd71d29`) liegt vor
  diesem Beleg; danach ändern die Commits allein `docs/` und `stempel/`, die Durchstiche laufen nicht neu.
- **Finding-Klassen r1 bis r6 mit Ausgang** (Auflage A-7):
  - Code-Review: Glied einer Bedingung ohne roten Fall (F-1) · Spec-Abweisung ohne Fall (F-2) · Unerreichbarkeit ohne
    Beleg behauptet (F-3) · Abweichung als Spec-Lücke geführt (F-4) · KDoc schreibt der Spec-Stelle eine Zusage zu,
    die sie nicht trägt (F-5) · Rang-Zeiger ohne auflösbare Kennung (F-6) · grüne Mutation ohne Nennung im Plan (F-7)
    · Commit löst auf `main` nicht auf (F-8). F-1 bis F-7 behoben laut Nachschau; F-8 löst der Merge.
  - Nachschau: Unerreichbarkeit ohne Beleg behauptet (R2-1, behoben mit Fall zu `principal.issuer`) · Teilaussage im
    KDoc ohne Stelle (R2-2, behoben) · zeitabhängige Messdatei in `stempel/` (R2-3, kein Befund am Slice, Register) ·
    Commit löst auf `main` nicht auf (R2-4, wie F-8).
  - r1: Glied einer Bedingung ohne roten Fall (V-1) · DoD sagt zu, was der Gegenstand nicht trägt (V-2) · Kommentar
    sagt anderes als der Code (V-3) · grüne Mutation ohne Nennung im Plan (V-4) · Abweichung mit Träger außerhalb des
    Plans (V-5) · Lesart der Abweichung offen (V-6). V-1 bis V-3 behoben; V-4 und V-6 in §6, Träger slice-377 und
    slice-375; V-5 trägt nach §3 das Installationsmodell aus slice-294.
  - r2: Kommentar sagt mehr als der Code (W-1) · Glied einer Bedingung ohne roten Fall (W-2) · Gate hängt am Pfad des
    Klons (W-3). W-1 und W-2 behoben; W-3 trägt
    [slice-371](../done/slice-371-solid-check-unabhaengig-von-pfadlaenge-und-dateizahl.md).
  - r3: Glied einer Bedingung ohne roten Fall (X-1) · Fall belegt seine Ursache nicht (X-2). Beide behoben.
  - r4: Lücke benannt, wo der Wortlaut trägt (Y-1) · Glied einer Bedingung ohne roten Fall (Y-2) · Behauptung gegen
    den eigenen Fall (Y-3) · Verweis auf die falsche Stelle (Y-4). Alle behoben.
  - r5: Glied einer Bedingung ohne roten Fall (Z-1) · Beleg nicht auf dem verifizierten Stand (Z-2) · Text gegen den
    Stand (Z-3) · Regel ohne ihre Ausnahme (Z-4). Alle geschlossen laut r6.
  - r6: keine.
- **Spec-Lücken und Abweichungen nach `cd352b557`** (grüne Mutationen in Klammern): Funktion mit fehlendem Argument
  (E80; Lesart von `SPEC-385` Nr. 4, 42 Zellen der Schachtelungsmatrix ausgenommen) und `DECIMAL` über 38 Stellen aus
  der Sicht (Q6) →
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md) · Digest,
  Paket, Version und Form beim Laden ohne `rejectedStand`, `POLICY_LIMIT_EXCEEDED` der Sicht →
  [slice-376](../open/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md) · `NEW` mit erstem Schritt
  `ZERO_OR_MORE`, Aufwand ruhender und vorgeschlagener Beziehungen (V05, V06) →
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md) · unbekannte aktive Identität
  (E07), `explicit` außerhalb von Attribut und Relation (E35), Relationsfrage ohne Ziel →
  [slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md).
- **Bündelung der Folge-Slices** (Auflage A-2): je Stelle im Code ein Slice, Abweichung und Lücke derselben Stelle
  zusammen, weil die Lücke dort zuerst die Lesart braucht, an der die Abweichung hängt. Auswertung des Ausdrucks in
  `ModelEvaluation` (slice-375), Laden des Stands in `TenantModelPolicy` (slice-376), Wege in `ModelPath` und
  `ModelRelations` (slice-377), Anfrage ohne festgelegte Antwort (slice-378). slice-360 trägt den Bericht von
  `checkCandidate`, nicht das Laden für `decide`; slice-364 gleicht ohne Architect-Durchgang an, was die Spezifikation
  schon festlegt. Beide passen darum nicht. Die Begründung je Bündel steht in §1 des Slice; alle vier liegen in
  `wave-004-kern` §4.
- **Steering-Loop-Eintrag (geschärfte Regel, verkörpert):** Die DoD eines Test-Slice nennt den Zustandsraum, den der
  Wortlaut der Spezifikation aufspannt: je Argument seine Stände und, wo die Spezifikation eine Rangfolge setzt, ihre
  Paare. §3 trägt die Matrix mit der Erwartung je Zelle vor dem ersten Fall (V-1, W-2, X-1, Y-2, Z-1).
  — liegt in `.claude/agents/{planner,implementer}.md`, je „In diesem Repo“ · seit slice-330.
- **Steering-Loop-Eintrag (geschärfte Regel, verkörpert):** Ein Befund wird an der ganzen Klasse geschlossen, zu der
  seine Zelle gehört, mit Fall und Mutation je Zelle. Kehrt die Klasse in einer Nachrunde wieder, verlangt der Bericht
  ihre vollständige Abdeckung; nach der dritten Nachrunde entscheidet der Mensch (r3 bis r5).
  — liegt in `.claude/agents/{implementer,reviewer,verifier}.md`, je „In diesem Repo“ · seit slice-330.
- **Beobachtungs-Register** (Auflage A-7): `BEO-ALL/dod-sagt-ungebautes-zu` (V-2;
  [Beleg](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-330.md); verkörpert) ·
  `BEO-ALL/tragende-stelle-ohne-fall` (F-1, F-2, F-3, V-1, W-2, X-1, Y-2, Z-1;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-330.md); verkörpert) ·
  `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (F-4, Y-1;
  [Beleg](../observations/BEO-ALL/zusage-als-spec-luecke-gefuehrt/evidence/slice-330.md); 2×) ·
  `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (F-5, R2-2, Y-4;
  [Beleg](../observations/BEO-ALL/rang-zeiger-traegt-aussage-nicht/evidence/slice-330.md); 4×) ·
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-3 → R2-1, R2-1 → V-3, Y-1 → Z-3;
  [Beleg](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-330.md); verkörpert) ·
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (V-3, W-1;
  [Beleg](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-330.md); verkörpert) ·
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Z-2;
  [Beleg](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/evidence/slice-330.md); verkörpert) ·
  `BEO-ALL/auslassung-ohne-benennung` (F-7, V-4;
  [Beleg](../observations/BEO-ALL/auslassung-ohne-benennung/evidence/slice-330.md); verkörpert) · neu
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (V-1, W-2, X-1, Y-2, Z-1;
  [Beleg](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-330.md); 1×, die Regel
  dagegen ist schon verkörpert, siehe Steering-Loop-Eintrag) · neu `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing`
  (R2-3; [Beleg](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/evidence/slice-330.md); 1×). W-3 zählt
  slice-371 unter `BEO-ALL/gate-ergebnis-haengt-an-der-wurzel-des-arbeitsbaums`. Ohne Register-Eintrag, weil sie
  keine Klasse über den Befund hinaus zeigen: F-6 (Verweis im KDoc ohne Kennung), F-8 und R2-4 (Commit des Zweigs,
  löst nach dem Merge auf), V-5 (Träger außerhalb des Plans), V-6 (Lesart, Träger slice-375), X-2 (Gegenprobe
  fehlte), Y-3 (Plan-Satz gegen den eigenen Fall), Z-4 (Ausnahme fehlte in der Regel). Lese-Schritt:
  `rang-zeiger-traegt-aussage-nicht` stand schon bei 3× und wartet auf die Closure von
  [wave-011-testabdeckung](../wave-011-testabdeckung.md); kein weiterer Eintrag überschreitet mit diesem Slice die
  Schwelle, die übrigen darüber sind verkörpert.
- **Folge-Slices:**
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md),
  [slice-376](../open/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md),
  [slice-377](../open/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md) und
  [slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md) in `wave-004-kern`.
- **Risiken aus §6:** eines weiter offen (80 %, Träger slice-331), eines eingetreten (Träger slice-375 bis slice-378),
  siehe §6.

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
