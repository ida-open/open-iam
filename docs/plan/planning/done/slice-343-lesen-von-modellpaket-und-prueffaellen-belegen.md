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
[slice-331](../done/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md). Gemessen wird allein
`make test`; die Durchstiche zählen nicht (Folge-ADR aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall zur Auswertung des Modells, zum Mandanten, zum Wächter oder zum Änderungsvergleich — die tragen
  [slice-330](../done/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) und
  [slice-331](../done/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md); die Teile haben
  getrennte Zusagen (`SPEC-384` gegen `SPEC-385` und `SPEC-386`).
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

- [x] Modellpaket: `ModelPackageReader` hat Fälle zu `SPEC-384`: gültiges Paket und jede Abweisung der Struktur mit
      ihrem Fehlercode; der Testaufbau eines Modells liegt im Testquellsatz von `blf-policy`.
- [x] Prüffälle: `ModelCaseReader`, `ModelCase` und `ModelField` haben Fälle zu `SPEC-384`: Prüffall mit erwartetem und
      mit abweichendem Ergebnis, jede Abweisung eines Prüffalls.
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

- Mutationsproben laufen nach dem Commit der Fälle in open-iam-mut-343 auf diesem Commit, je Probe der Test-Task
  `:blf-policy:test` mit den neuen Klassen. Gegenstand sind die Bedingungen in `ModelPackageReader.kt`
  (`ModelPackageReader`, `ModelField`, `process`, `property`), `ModelCaseReader.kt` (`ModelCaseReader`, `ModelCase`),
  den Lesefunktionen von `ModelRelations.kt` (`path`, `outgoing`, `targets`, `declared`, `permissionName`) und in
  `TenantModelPolicy` den Zweigen, die `checkCandidate` zum Bericht macht (`passed`, Code bei fehlendem Ziel, `ruleId`
  aus dem Pfad). Was die Fälle in `TenantModelPolicy` sonst ausführen (Prüfung des Stands, `rightsRelevant`,
  Auswertung), ist Gegenstand von slice-330 und slice-331 und steht in der Tabelle mit diesem Grund.
- Eine Bedingung, die eine Einschränkung ohne Spec-Stelle trägt, bekommt keinen Fall; ihre Zeile in der
  Mutationstabelle nennt die Spec-Lücke aus §6. Ein Verhalten gegen eine Spec-Stelle wird nicht festgeschrieben.
- Testnähte: keine. Kein Produktionscode ändert sich.

**Ist nach dem Lauf (2026-12-11, nach dem Code-Review).** `make gates` mit den Fällen aus 92cb77f02: `blf-policy`
deckt 825 von 1208 Zeilen (68,29 %, beim Start 186 von 1208, 15,40 %), Abstand zum Ziel 12 Prozentpunkte. Die Regel
nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ergibt 65; so
stehen `untergrenzen.txt` und `SPEC-539`. Ungedeckt bleiben vor allem Zeilen außerhalb von §1 (JaCoCo je Datei aus
der Messdatei unter `stempel/`): `ModelRightsChangeGuard` 134, `TenantModelPolicy` 76, `MutationModelComparison` 56,
`MutationCondition` 32, `ModelEvaluation` 28; im Gegenstand `ModelCaseReader` 16, `ModelPackageReader` 17,
`ModelRelations` 4.

**Mutationstabelle (2026-12-11, nach dem Code-Review).** Gelaufen im eigenen Arbeitsbaum open-iam-mut-343 auf
92cb77f02, je Probe `:blf-policy:test` mit `ModelPackageReadTest` und `ModelCaseReadTest`. Jede Probe ersetzt genau
eine Stelle; rot heißt: mindestens ein Fall schlägt fehl. Jede grüne Probe und jede, die im ersten Durchgang an der
inkrementellen Übersetzung scheiterte, lief ein zweites Mal mit gelöschtem Übersetzungsstand; in der Tabelle steht
dieses Ergebnis. Eine grüne Probe nennt ihre Äquivalenz oder den Punkt aus §6. Ein Fall, der nur das Ist festschreiben
würde, ist nicht angelegt. Eine Probe, die nicht übersetzt, nennt ihren Ersatz.
`F*`, `G*` und `E*` machen je ein Pflichtfeld einer Struktur nach `SPEC-384` Nr. 1 und Nr. 4 bzw. `SPEC-463` Nr. 1 zu
einem optionalen Feld mit Ersatzwert: `F*` und `G*` an `ModelField.required`, beschränkt auf Schlüssel und Struktur,
`E*` am Kopf in `PackageEnvelope` (`blf-model`). Der Ersatzwert ist jeweils ein gültiger Wert des Felds, sodass der
Leser ohne Verstoß weiterliest. Die Felder, die der Code schon optional liest, stehen in §6 unter den Abweichungen und
haben keine Probe.
Ersetzt eine Probe ein fehlendes Behälterfeld (`policyModel`, `resource` einer Regel, `request` oder `resource` einer
Anfrage) dagegen durch `{}`, bleiben die Fälle grün: Der Verstoß fällt dann an einem Kindfeld, und dessen Pfad
enthält den Schlüssel des Behälters. Solange die Form des Feldpfads eine Lücke ist (§6), sind beide Abweisungen
gleichwertig.
Die Proben mit dem Vermerk 00674a911 liefen nach der Verifikation auf diesem Stand, im selben Arbeitsbaum und mit
gelöschtem Übersetzungsstand; `V*` ändern `RulePackage.kt` in `blf-model`, das den Ausdruck des Modells liest. Die
Funktionsprüfung hat zwei Stellen, Parser und Typprüfung; jede allein abgeschaltet bleibt grün, beide zusammen rot.
`TenantModelPolicy` ist hier nur mit den Zweigen des Berichts vertreten (`T*`); Prüfung des Stands,
`rightsRelevant` und Auswertung gehören zu slice-330 und slice-331.

| Probe | Datei | Mutation | Ergebnis |
|---|---|---|---|
| P01 | `ModelPackageReader.kt` | Prüfung der Felder der Wurzel entfernt | rot: `Modellpaket mit Regeln Prozessen oder Funktionstrennung wird abgewiesen`, `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P02 | `ModelPackageReader.kt` | metadata nicht mehr zulässig | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss`, `metadata und schemaRefs folgen ihrer Form` |
| P03 | `ModelPackageReader.kt` | schemaRefs nicht mehr zulässig | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P04 | `ModelPackageReader.kt` | Werte von metadata nicht als Text geprüft | rot: `metadata und schemaRefs folgen ihrer Form` |
| P05 | `ModelPackageReader.kt` | metadata ungeprüft | rot: `metadata und schemaRefs folgen ihrer Form` |
| P06 | `ModelPackageReader.kt` | schemaRefs ohne Typprüfung | rot: `metadata und schemaRefs folgen ihrer Form` |
| P07 | `ModelPackageReader.kt` | schemaRefs ungeprüft | rot: `metadata und schemaRefs folgen ihrer Form` |
| P08 | `ModelPackageReader.kt` | Felder von policyModel ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P09 | `ModelPackageReader.kt` | rules optional | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| P10 | `ModelPackageReader.kt` | doppelte ruleId angenommen | rot: `doppelte ruleId wird abgewiesen` |
| P11 | `ModelPackageReader.kt` | protectedAttributes optional | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| P12 | `ModelPackageReader.kt` | doppeltes geschütztes Attribut angenommen | grün; Spec-Lücke §6: Eindeutigkeit ohne Zusage |
| P13 | `ModelPackageReader.kt` | Prüffälle nie gelesen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (23) |
| P14 | `ModelPackageReader.kt` | doppelte caseId angenommen | grün; Spec-Lücke §6: Eindeutigkeit ohne Zusage |
| P15 | `ModelPackageReader.kt` | Felder eines geschützten Attributs ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P16 | `ModelPackageReader.kt` | Attribut des geschützten Eintrags ungeprüft | rot: `geschuetztes Attribut ausserhalb der Struktur wird abgewiesen` |
| P17 | `ModelPackageReader.kt` | Typ des geschützten Eintrags ungeprüft | rot: `geschuetztes Attribut ausserhalb der Struktur wird abgewiesen`, `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P18 | `ModelPackageReader.kt` | unbekanntes onDenied als DENY | rot: `geschuetztes Attribut ausserhalb der Struktur wird abgewiesen` |
| P19 | `ModelPackageReader.kt` | HIDE als DENY gelesen | rot: `geschuetztes Attribut ergibt beim Lesen sein onDenied` |
| P20 | `ModelPackageReader.kt` | Felder einer Regel ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P21 | `ModelPackageReader.kt` | Form der ruleId ungeprüft | grün; Spec-Lücke §6: Form von `ruleId` |
| P22 | `ModelPackageReader.kt` | Verbot als Erlaubnis | rot: `Ziel einer Relationsregel fehlt leer oder unpassend`, `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P23 | `ModelPackageReader.kt` | Erlaubnis als Verbot | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (17) |
| P24 | `ModelPackageReader.kt` | unbekannte Wirkung als Erlaubnis | rot: `Wirkung und Ressource ausserhalb der Struktur werden abgewiesen` |
| P25 | `ModelPackageReader.kt` | relationTypes ohne relation.* | rot: `relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen` |
| P26 | `ModelPackageReader.kt` | relationTypes bei gemischten Aktionen | rot: `relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen` |
| P27 | `ModelPackageReader.kt` | relationTypes ohne Prüfung der Relation | rot: `relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen` |
| P28 | `ModelPackageReader.kt` | Prozessregel: Teil resource == null | grün; äquivalent: `TENANT_ACTIONS` und `PROCESS_ACTIONS` sind disjunkt, die Aktionsprüfung weist vorher ab |
| P29 | `ModelPackageReader.kt` | Prozessregel: Teil Aktionen | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P30 | `ModelPackageReader.kt` | Prozessregel: Aktionen als any | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P31 | `ModelPackageReader.kt` | Prozessregel: Teil permission | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P32 | `ModelPackageReader.kt` | Prozessregel: Teil path | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P33 | `ModelPackageReader.kt` | Prozessregel: Teil Pfad im Ziel | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P34 | `ModelPackageReader.kt` | Prozessregel: Bedingung liest beliebig | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P35 | `ModelPackageReader.kt` | Prozessregel: Quelle der Bedingung beliebig | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P36 | `ModelPackageReader.kt` | Prozessregel: Zielbedingung liest beliebig | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P37 | `ModelPackageReader.kt` | Prozessregel: Quelle der Zielbedingung beliebig | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P38 | `ModelPackageReader.kt` | readsOnly: Attribut immer zulässig | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P39 | `ModelPackageReader.kt` | readsOnly: Aufruf nicht durchlaufen | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` |
| P40 | `ModelPackageReader.kt` | readsOnly: Literal unzulässig | rot: `Prozessfrage wird mit ihrem Prozess gelesen`, `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen` u. a. (5) |
| P41 | `ModelPackageReader.kt` | Bedingung ohne BOOLEAN angenommen | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen`, `Ziel einer Relationsregel fehlt leer oder unpassend` u. a. (3) |
| P42 | `ModelPackageReader.kt` | fehlendes Ziel: Teil !prohibited | rot: `Ziel einer Relationsregel fehlt leer oder unpassend`, `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P43 | `ModelPackageReader.kt` | fehlendes Ziel: Teil Relationsaktion | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (30) |
| P44 | `ModelPackageReader.kt` | fehlendes Ziel: Teil field == null | rot: `Prozessfrage wird mit ihrem Prozess gelesen`, `Prozessregel ausserhalb von Nr 2 g wird abgewiesen` u. a. (5) |
| P45 | `ModelPackageReader.kt` | fehlendes Ziel: any als all | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| P46 | `ModelPackageReader.kt` | target ohne relation.* | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| P47 | `ModelPackageReader.kt` | target bei gemischten Aktionen | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| P48 | `ModelPackageReader.kt` | ANY nicht erkannt | rot: `Prozessfrage wird mit ihrem Prozess gelesen`, `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P49 | `ModelPackageReader.kt` | Felder des Ziels ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P50 | `ModelPackageReader.kt` | Zieltyp passend zur Relation ungeprüft | grün; Spec-Lücke §6: Zieltyp passt nicht zur Relation |
| P51 | `ModelPackageReader.kt` | Zieltyp grenzt Kandidaten nicht ein | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P52 | `ModelPackageReader.kt` | leerer Zielpfad nicht als fehlend | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| P53 | `ModelPackageReader.kt` | Zieltyp der Bedingung nie bestimmt | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P54 | `ModelPackageReader.kt` | leeres Ziel: Teil typeId | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P55 | `ModelPackageReader.kt` | leeres Ziel: Teil path | rot: `Prozessregel ausserhalb von Nr 2 g wird abgewiesen`, `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P56 | `ModelPackageReader.kt` | leeres Ziel: Teil condition | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P57 | `ModelPackageReader.kt` | leeres Ziel eines Verbots als fehlend | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| P58 | `ModelPackageReader.kt` | leeres Ziel einer Erlaubnis als Verstoß | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| P59 | `ModelPackageReader.kt` | TENANT nicht erkannt | rot: `Aktion ausserhalb von SPEC-383 oder unpassend zur Ressource wird abgewiesen`, `Pfad ausserhalb der Typen und Relationen wird abgewiesen` u. a. (5) |
| P60 | `ModelPackageReader.kt` | Felder der Ressource ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P61 | `ModelPackageReader.kt` | Typ der Ressource ungeprüft | rot: `Wirkung und Ressource ausserhalb der Struktur werden abgewiesen`, `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| P62 | `ModelPackageReader.kt` | Aktionsmengen vertauscht | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (31) |
| P63 | `ModelPackageReader.kt` | Aktion ungeprüft | rot: `Aktion ausserhalb von SPEC-383 oder unpassend zur Ressource wird abgewiesen` |
| P64 | `ModelPackageReader.kt` | leere Aktionsliste angenommen | grün; Spec-Lücke §6: leere und doppelte Aktionen |
| P65 | `ModelPackageReader.kt` | doppelte Aktion angenommen | grün; Spec-Lücke §6: leere und doppelte Aktionen |
| P66 | `ModelPackageReader.kt` | attributes: Teil type == null | nicht übersetzbar (Smart-Cast); äquivalent: bei `TENANT` weist die Aktionsprüfung `attribute.*` vorher ab |
| P67 | `ModelPackageReader.kt` | attributes: Teil Aktionen | rot: `attributes ausserhalb von attribute-Regeln oder unbekannt wird abgewiesen` |
| P68 | `ModelPackageReader.kt` | attributes: Aktionen als any | rot: `attributes ausserhalb von attribute-Regeln oder unbekannt wird abgewiesen` |
| P69 | `ModelPackageReader.kt` | attributes ohne Attributprüfung | rot: `attributes ausserhalb von attribute-Regeln oder unbekannt wird abgewiesen` |
| P70 | `ModelPackageReader.kt` | Literal TEXT falsch typisiert | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `Identitaet wird mit Art Aktivitaet und Attributen gelesen` u. a. (5) |
| P71 | `ModelPackageReader.kt` | Literal BOOLEAN falsch typisiert | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P72 | `ModelPackageReader.kt` | Literal INTEGER falsch typisiert | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen`, `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P73 | `ModelPackageReader.kt` | Literal UUID angenommen | grün; Abweichung §6: Profil ohne `UUID`-Literal |
| P74 | `ModelPackageReader.kt` | Literal DECIMAL falsch typisiert | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P75 | `ModelPackageReader.kt` | Literal DATETIME falsch typisiert | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `zwei Kodierungen desselben Werts werden gleich gelesen` u. a. (4) |
| P76 | `ModelPackageReader.kt` | Quelle call.permissions entfernt | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` u. a. (3) |
| P77 | `ModelPackageReader.kt` | Quelle principal.systemRoles entfernt | grün; Abweichung §6: der Parser nimmt die Quelle nicht an, der Zweig ist unerreichbar |
| P78 | `ModelPackageReader.kt` | call.time falsch typisiert | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` u. a. (3) |
| P79 | `ModelPackageReader.kt` | Quelle principal.issuer entfernt | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P80 | `ModelPackageReader.kt` | Quelle principal.principalId entfernt | grün; Abweichung §6: der Parser nimmt die Quelle nicht an, der Zweig ist unerreichbar |
| P81 | `ModelPackageReader.kt` | Quelle principal.principalType entfernt | grün; Abweichung §6: der Parser nimmt die Quelle nicht an, der Zweig ist unerreichbar |
| P82 | `ModelPackageReader.kt` | subject liest die Ressource | rot: `Identitaet wird mit Art Aktivitaet und Attributen gelesen`, `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` u. a. (4) |
| P83 | `ModelPackageReader.kt` | target liest die Ressource | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen`, `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| P84 | `ModelPackageReader.kt` | Attribut der Ressource unlesbar | rot: `unbestimmter Wert wird als unbestimmt gelesen`, `zwei Kodierungen desselben Werts werden gleich gelesen` u. a. (5) |
| P85 | `ModelPackageReader.kt` | fremde Quelle liest die Ressource | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P86 | `ModelPackageReader.kt` | pseudonymisiert angenommen | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P87 | `ModelPackageReader.kt` | Attributtyp: Teil dataType | rot: `zwei Kodierungen desselben Werts werden gleich gelesen`, `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` u. a. (3) |
| P88 | `ModelPackageReader.kt` | Attributtyp: Teil elementType | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P89 | `ModelPackageReader.kt` | Attributtyp: LIST<TEXT> angenommen | grün; Abweichung §6: Profil ohne `LIST<TEXT>` |
| P90 | `ModelPackageReader.kt` | Arithmetik nicht erkannt | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P91 | `ModelPackageReader.kt` | Elementtyp der Liste fehlt | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P92 | `ModelPackageReader.kt` | coalesce nicht erkannt | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P93 | `ModelPackageReader.kt` | coalesce ungleicher Typen | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P94 | `ModelPackageReader.kt` | Ergebnistyp von coalesce fest | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P95 | `ModelPackageReader.kt` | Signatur der Prädikate ungeprüft | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P96 | `ModelPackageReader.kt` | containsItem ohne Signatur | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P97 | `ModelPackageReader.kt` | exists ohne attr | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P98 | `ModelPackageReader.kt` | isNull unzulässig | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P99 | `ModelPackageReader.kt` | logische Operatoren ohne BOOLEAN | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P100 | `ModelPackageReader.kt` | eq als geordneter Vergleich | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P101 | `ModelPackageReader.kt` | Ordnung als ungeordneter Vergleich | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P102 | `ModelPackageReader.kt` | unbekanntes Prädikat zulässig | grün; äquivalent: jeder Operator der Policy endet vorher in einem eigenen Zweig |
| P103 | `ModelPackageReader.kt` | Zahl gegen Nicht-Zahl | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P104 | `ModelPackageReader.kt` | ungleiche Typen vergleichbar | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P105 | `ModelPackageReader.kt` | jede Art geordnet | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P106 | `ModelPackageReader.kt` | Sammlungen vergleichbar | rot: `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| P107 | `ModelPackageReader.kt` | TEXT nicht geordnet | rot: `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` |
| P108 | `ModelPackageReader.kt` | DATETIME nicht geordnet | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `Bedingungen mit jeder Quelle und zulaessiger Signatur werden angenommen` u. a. (3) |
| P109 | `ModelPackageReader.kt` | unbekannter Typ als document | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen`, `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen` u. a. (6) |
| P110 | `ModelPackageReader.kt` | Felder von process ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| P111 | `ModelPackageReader.kt` | Paketkennung ungeprüft | rot: `Prozessfrage wird mit ihrem Prozess gelesen`, `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen` |
| P112 | `ModelPackageReader.kt` | Paketkennung bis 65 | rot: `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen` |
| P113 | `ModelPackageReader.kt` | Paketkennung bis 63 | rot: `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen` |
| P114 | `ModelPackageReader.kt` | leere Paketkennung | rot: `Paketkennung eines Prozesses folgt dem Muster bis 64 Zeichen` |
| P115 | `ModelPackageReader.kt` | Definitionskennung ungeprüft | grün; Spec-Lücke §6: Form von `definitionId` |
| P116 | `ModelPackageReader.kt` | unbekanntes Attribut als erstes | rot: `Attributwerte in der Textform ihres Typs`, `Identitaet wird mit Art Aktivitaet und Attributen gelesen` u. a. (11) |
| P117 | `ModelPackageReader.kt` | Nicht-Objekt als leeres Objekt | rot: `metadata und schemaRefs folgen ihrer Form` |
| P118 | `ModelPackageReader.kt` | unbekannte Felder angenommen | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen`, `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` u. a. (4) |
| P119 | `ModelPackageReader.kt` | Pflichtfeld als leere Liste | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen`, `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| P120 | `ModelPackageReader.kt` | Nicht-Wahrheitswert als wahr | rot: `Identitaet wird mit Art Aktivitaet und Attributen gelesen`, `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen` |
| P121 | `ModelPackageReader.kt` | Nicht-Text als leerer Text | rot: `metadata und schemaRefs folgen ihrer Form` |
| P122 | `ModelPackageReader.kt` | Nicht-Liste als leere Liste | rot: `Attributwerte in der Textform ihres Typs`, `metadata und schemaRefs folgen ihrer Form` |
| R01 | `ModelRelations.kt` | Regel ohne path | nicht übersetzbar (Smart-Cast); Ersatz R01b |
| R02 | `ModelRelations.kt` | leerer Pfad angenommen | grün; Spec-Lücke §6: leerer Pfad einer Regel |
| R03 | `ModelRelations.kt` | Felder eines Schritts ungeprüft | rot: `unbekanntes Feld wird an jeder Stelle mit seinem Pfad abgewiesen` |
| R04 | `ModelRelations.kt` | role_assignment und account_of zulässig | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |
| R05 | `ModelRelations.kt` | role_assignment zulässig | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |
| R06 | `ModelRelations.kt` | account_of zulässig | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |
| R07 | `ModelRelations.kt` | unbekannte Richtung als FORWARD | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |
| R08 | `ModelRelations.kt` | unbekannte Wiederholung als ONCE | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |
| R09 | `ModelRelations.kt` | Richtung vertauscht | rot: `Principal ohne Eintrag hat keine Identitaet`, `ruhende Beziehung wird als ruhend gelesen` u. a. (5) |
| R10 | `ModelRelations.kt` | Schritt ohne Typprüfung | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen`, `ein Schritt ZERO_OR_MORE behaelt den Typ davor` |
| R11 | `ModelRelations.kt` | unpassender Schritt nicht am Schritt | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen`, `ein Schritt ZERO_OR_MORE behaelt den Typ davor` |
| R12 | `ModelRelations.kt` | ZERO_OR_MORE wie ONCE | rot: `ein Schritt ZERO_OR_MORE behaelt den Typ davor` |
| R13 | `ModelRelations.kt` | jeder Schritt wie ZERO_OR_MORE | rot: `ein Schritt ZERO_OR_MORE behaelt den Typ davor` |
| R14 | `ModelRelations.kt` | Pfad endet beliebig | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |
| R15 | `ModelRelations.kt` | outgoing: Teil Quelltyp | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen`, `relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen` |
| R16 | `ModelRelations.kt` | outgoing: Teil bekannt | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| R17 | `ModelRelations.kt` | targets: Teil Quelltyp | grün; Spec-Lücke §6: nicht eindeutiger Zieltyp; der Quelltyp wirkt allein auf die Wahl des Zieltyps |
| R18 | `ModelRelations.kt` | targets: Teil relationTypes | rot: `gueltiges Modell mit jedem Regelteil hat keinen Verstoss` |
| R19 | `ModelRelations.kt` | unbekannte Relation als document_unit | rot: `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen` |
| R20 | `ModelRelations.kt` | Berechtigung bis 129 | rot: `permission folgt dem Namensmuster bis 128 Zeichen` |
| R21 | `ModelRelations.kt` | Berechtigung bis 127 | rot: `permission folgt dem Namensmuster bis 128 Zeichen` |
| R22 | `ModelRelations.kt` | leere Berechtigung | rot: `permission folgt dem Namensmuster bis 128 Zeichen` |
| R23 | `ModelRelations.kt` | Doppelpunkt unzulässig | rot: `permission folgt dem Namensmuster bis 128 Zeichen` |
| R24 | `ModelRelations.kt` | Leerzeichen zulässig | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen`, `permission folgt dem Namensmuster bis 128 Zeichen` |
| C01 | `ModelCaseReader.kt` | Felder eines Falls ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C02 | `ModelCaseReader.kt` | leere caseId angenommen | grün; Spec-Lücke §6: leere `caseId` |
| C03 | `ModelCaseReader.kt` | Felder der Ausgangslage ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C04 | `ModelCaseReader.kt` | leere records abgewiesen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (37) |
| C05 | `ModelCaseReader.kt` | records angenommen | grün; Abweichung §6: keine `records` im Profil |
| C06 | `ModelCaseReader.kt` | Identität und gleiches Objekt angenommen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (16) |
| C07 | `ModelCaseReader.kt` | Felder der Anfrage ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C08 | `ModelCaseReader.kt` | unbekannte Erwartung als DENY | rot: `FAILED und unbekannte Erwartung werden abgewiesen` |
| C09 | `ModelCaseReader.kt` | call nie gelesen | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` u. a. (3) |
| C10 | `ModelCaseReader.kt` | Felder eines Objekts ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C11 | `ModelCaseReader.kt` | Typ eines Objekts ungeprüft | rot: `Prozessfrage wird mit ihrem Prozess gelesen`, `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` u. a. (6) |
| C12 | `ModelCaseReader.kt` | unbestimmtes Attribut ungeprüft | rot: `unbestimmter Wert wird als unbestimmt gelesen` |
| C13 | `ModelCaseReader.kt` | Wert konkret und unbestimmt angenommen | rot: `unbestimmter Wert wird als unbestimmt gelesen` |
| C14 | `ModelCaseReader.kt` | unbestimmte Werte nie gelesen | rot: `unbestimmter Wert wird als unbestimmt gelesen` |
| C15 | `ModelCaseReader.kt` | doppeltes Objekt angenommen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (36) |
| C16 | `ModelCaseReader.kt` | Felder einer Identität ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C17 | `ModelCaseReader.kt` | unbekannte Art als PERSON | rot: `Identitaet wird mit Art Aktivitaet und Attributen gelesen` |
| C18 | `ModelCaseReader.kt` | active immer wahr | rot: `Identitaet wird mit Art Aktivitaet und Attributen gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| C19 | `ModelCaseReader.kt` | Attribute der Identität nie gelesen | rot: `Identitaet wird mit Art Aktivitaet und Attributen gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| C20 | `ModelCaseReader.kt` | Felder einer Rolle ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C21 | `ModelCaseReader.kt` | Berechtigung der Rolle ungeprüft | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen` |
| C22 | `ModelCaseReader.kt` | doppelte Berechtigung angenommen | rot (00674a911): `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen` |
| C23 | `ModelCaseReader.kt` | Felder eines Verantwortlichen ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C24 | `ModelCaseReader.kt` | principalId optional | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| C25 | `ModelCaseReader.kt` | dormant ungeprüft | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen` |
| C26 | `ModelCaseReader.kt` | unbekannte Identität zugeordnet | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen` |
| C27 | `ModelCaseReader.kt` | principal und process beliebig | rot: `genau eines von principal und process` |
| C28 | `ModelCaseReader.kt` | principal und process vertauscht | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (36) |
| C29 | `ModelCaseReader.kt` | Felder des Principals der Anfrage ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C30 | `ModelCaseReader.kt` | Felder eines Principals ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C31 | `ModelCaseReader.kt` | unbekannte Identität eines Principals | rot: `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen` |
| C32 | `ModelCaseReader.kt` | unbekannte Systemrolle | rot: `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen` |
| C33 | `ModelCaseReader.kt` | jede Rolle wirkt | rot: `ein Fall besteht genau bei gleichem Ergebnis in der Reihenfolge der Faelle` |
| C34 | `ModelCaseReader.kt` | fremder Principal als geführter | rot: `Principal ohne Eintrag hat keine Identitaet` |
| C35 | `ModelCaseReader.kt` | Principal ohne identityId mit Identität | rot: `Principal ohne Eintrag hat keine Identitaet` |
| C36 | `ModelCaseReader.kt` | doppelte Kennung angenommen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (37) |
| C37 | `ModelCaseReader.kt` | Felder einer Beziehung ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C38 | `ModelCaseReader.kt` | Beziehung: Quelle ungeprüft | rot: `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen` |
| C39 | `ModelCaseReader.kt` | Beziehung: Ziel ungeprüft | rot: `Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen` |
| C40 | `ModelCaseReader.kt` | Beziehung ruhend ohne Angabe | rot: `Principal ohne Eintrag hat keine Identitaet`, `ruhende Beziehung wird als ruhend gelesen` |
| C41 | `ModelCaseReader.kt` | ruhend nie gelesen | rot: `ruhende Beziehung wird als ruhend gelesen` |
| C42 | `ModelCaseReader.kt` | doppelte Beziehung angenommen | grün; Spec-Lücke §6: doppelte Beziehung |
| C43 | `ModelCaseReader.kt` | Felder der Ressource ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C44 | `ModelCaseReader.kt` | RECORD angenommen | grün; Abweichung §6: kein `recordKind` im Profil |
| C45 | `ModelCaseReader.kt` | unbekannte Art als OBJECT | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C46 | `ModelCaseReader.kt` | Typ der Ressource ungeprüft | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C47 | `ModelCaseReader.kt` | Typbezug beliebig | grün; Spec-Lücke §6: `typeId` der Ressource im Prüffall |
| C47b | `ModelCaseReader.kt` | `typeId` bei `OBJECT` entbehrlich (00674a911) | grün; Spec-Lücke §6: `typeId` genau bei `OBJECT` und `NEW` |
| C48 | `ModelCaseReader.kt` | Objektbezug beliebig | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C49 | `ModelCaseReader.kt` | objectId bei NEW angenommen | grün; Spec-Lücke §6: `objectId` nur bei `OBJECT` |
| C50 | `ModelCaseReader.kt` | requireObject: Teil id != null | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen`, `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` u. a. (3) |
| C51 | `ModelCaseReader.kt` | requireObject: Teil geführt | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C52 | `ModelCaseReader.kt` | proposed: Teil vorhanden | nicht übersetzbar (Smart-Cast); Ersatz C52b |
| C53 | `ModelCaseReader.kt` | proposed: Teil NEW | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` |
| C54 | `ModelCaseReader.kt` | proposed bei OBJECT angenommen | nicht übersetzbar (Smart-Cast); Ersatz C54b |
| C55 | `ModelCaseReader.kt` | Attribut bei TENANT als document | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C56 | `ModelCaseReader.kt` | attributeId ungeprüft | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C57 | `ModelCaseReader.kt` | proposed nie gelesen | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` |
| C58 | `ModelCaseReader.kt` | Relation und Ziel einzeln | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C59 | `ModelCaseReader.kt` | Relation der Anfrage ungeprüft | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C60 | `ModelCaseReader.kt` | Ziel der Anfrage: Teil vorhanden | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (34) |
| C61 | `ModelCaseReader.kt` | Ziel der Anfrage ungeprüft | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` |
| C62 | `ModelCaseReader.kt` | proposedRelations bei OBJECT | grün; Spec-Lücke §6: `proposedRelations` nur bei `NEW` |
| C63 | `ModelCaseReader.kt` | proposedRelations immer abgewiesen | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| C64 | `ModelCaseReader.kt` | Felder einer vorgeschlagenen Beziehung ungeprüft | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` |
| C65 | `ModelCaseReader.kt` | vorgeschlagene Relation ungeprüft | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` |
| C66 | `ModelCaseReader.kt` | vorgeschlagenes Ziel ungeprüft | rot: `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` |
| C67 | `ModelCaseReader.kt` | Aktion des Falls ungeprüft | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C68 | `ModelCaseReader.kt` | checkAction: TENANT | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C69 | `ModelCaseReader.kt` | checkAction: Attribut | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C70 | `ModelCaseReader.kt` | checkAction: Relation | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C71 | `ModelCaseReader.kt` | checkAction: Objekt | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C72 | `ModelCaseReader.kt` | Attribut des Werts ungeprüft | rot: `Attributwerte in der Textform ihres Typs`, `Identitaet wird mit Art Aktivitaet und Attributen gelesen` |
| C73 | `ModelCaseReader.kt` | INTEGER als DECIMAL gelesen | rot: `Attributwerte in der Textform ihres Typs`, `Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen` |
| C74 | `ModelCaseReader.kt` | DECIMAL als INTEGER gelesen | rot: `Attributwerte in der Textform ihres Typs`, `zwei Kodierungen desselben Werts werden gleich gelesen` |
| C75 | `ModelCaseReader.kt` | Element von LIST<INTEGER> als DECIMAL | rot: `Attributwerte in der Textform ihres Typs` |
| C76 | `ModelCaseReader.kt` | Element von LIST<DECIMAL> ungeprüft | rot: `Attributwerte in der Textform ihres Typs` |
| C77 | `ModelCaseReader.kt` | LIST<TEXT> angenommen | grün; Abweichung §6: Profil ohne `LIST<TEXT>` |
| C78 | `ModelCaseReader.kt` | DATETIME ungeprüft | rot: `Attributwerte in der Textform ihres Typs`, `zwei Kodierungen desselben Werts werden gleich gelesen` |
| C79 | `ModelCaseReader.kt` | Attributgrenze ungeprüft | grün; Spec-Lücke §6: Grenzen eines Attributs im Prüffall |
| C80 | `ModelCaseReader.kt` | Felder von call ungeprüft | rot: `unbekanntes Feld im Pruefall wird mit seinem Pfad abgewiesen` |
| C81 | `ModelCaseReader.kt` | Zeit von call nie gelesen | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` |
| C82 | `ModelCaseReader.kt` | Berechtigungen von call nie gelesen | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| C83 | `ModelCaseReader.kt` | nicht kanonische UUID angenommen | rot: `Kennungen sind kanonische UUID` |
| C84 | `ModelCaseReader.kt` | ModelCase.request ohne call | rot: `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` |
| T01 | `TenantModelPolicy.kt` | passed immer wahr | rot: `ein Fall besteht genau bei gleichem Ergebnis in der Reihenfolge der Faelle` |
| T02 | `TenantModelPolicy.kt` | passed immer falsch | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (17) |
| T03 | `TenantModelPolicy.kt` | fehlendes Ziel als RULE_PACKAGE_REJECTED | rot: `Ziel einer Relationsregel fehlt leer oder unpassend` |
| T04 | `TenantModelPolicy.kt` | ruleId stets der ersten Regel | rot: `Aktion ausserhalb von SPEC-383 oder unpassend zur Ressource wird abgewiesen`, `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` u. a. (14) |
| T05 | `TenantModelPolicy.kt` | ruleId auch ausserhalb einer Regel | grün; Spec-Lücke §6: `ruleId` außerhalb einer Regel |
| P123 | `ModelPackageReader.kt` | Regel ohne target | nicht übersetzbar (Smart-Cast); Ersatz P123b |
| P124 | `ModelPackageReader.kt` | DENY als HIDE gelesen | rot: `geschuetztes Attribut ergibt beim Lesen sein onDenied` |
| P125 | `ModelPackageReader.kt` | Prüffälle stets gelesen | grün; äquivalent für `checkCandidate`, das die Fälle stets liest; die Aktivierung ist Gegenstand von slice-330 |
| C85 | `ModelCaseReader.kt` | checkAction Objekt: Teil Attributaktion | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C86 | `ModelCaseReader.kt` | checkAction Objekt: Teil Relationsaktion | grün; Spec-Lücke §6: Aktion des Prüffalls passend zur Ressource |
| C87 | `ModelCaseReader.kt` | true als falsch gelesen | grün; Abweichung §6: `BOOLEAN` im Prüffall als Zeichenkette |
| C88 | `ModelCaseReader.kt` | false als wahr gelesen | grün; Abweichung §6: `BOOLEAN` im Prüffall als Zeichenkette |
| C89 | `ModelCaseReader.kt` | Nicht-Wahrheitswert als wahr | grün; Abweichung §6: `BOOLEAN` im Prüffall als Zeichenkette |
| C90 | `ModelCaseReader.kt` | Textwert verworfen | rot: `Identitaet wird mit Art Aktivitaet und Attributen gelesen` |
| R01b | `ModelRelations.kt` | Regel ohne path abgewiesen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (30) |
| C52b | `ModelCaseReader.kt` | proposed: Teil vorhanden (ohne Smart-Cast-Bruch) | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (35) |
| C54b | `ModelCaseReader.kt` | proposed bei OBJECT angenommen | grün; Spec-Lücke §6: `proposed` nur bei `NEW` |
| P123b | `ModelPackageReader.kt` | Regel ohne target abgewiesen | rot: `Attributwerte in der Textform ihres Typs`, `Aufruf wird mit Zeitpunkt und Berechtigungen gelesen` u. a. (30) |
| F01 | `ModelPackageReader.kt` | Paket: fehlendes policyModel mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F02 | `ModelPackageReader.kt` | policyModel: fehlendes rules mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F03 | `ModelPackageReader.kt` | policyModel: fehlendes protectedAttributes mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F04 | `ModelPackageReader.kt` | geschütztes Attribut: fehlendes typeId mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F05 | `ModelPackageReader.kt` | geschütztes Attribut: fehlendes attributeId mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F06 | `ModelPackageReader.kt` | geschütztes Attribut: fehlendes onDenied mit Ersatzwert | rot: `geschuetztes Attribut ausserhalb der Struktur wird abgewiesen`, `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F07 | `ModelPackageReader.kt` | Regel: fehlendes ruleId mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F08 | `ModelPackageReader.kt` | Regel: fehlendes effect mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F09 | `ModelPackageReader.kt` | Regel: fehlendes actions mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F10 | `ModelPackageReader.kt` | Regel: fehlendes resource mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F11 | `ModelPackageReader.kt` | Ressource der Regel: fehlendes typeId mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F12 | `ModelPackageReader.kt` | Pfadschritt: fehlendes relation mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F13 | `ModelPackageReader.kt` | Pfadschritt: fehlendes direction mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F14 | `ModelPackageReader.kt` | Pfadschritt: fehlendes repeat mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F15 | `ModelPackageReader.kt` | process der Regel: fehlendes packageId mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| F16 | `ModelPackageReader.kt` | process der Regel: fehlendes definitionId mit Ersatzwert | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| G01 | `ModelPackageReader.kt` | Fall: fehlendes caseId mit Ersatzwert | rot: `FAILED und unbekannte Erwartung werden abgewiesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G02 | `ModelPackageReader.kt` | Fall: fehlendes state mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G03 | `ModelPackageReader.kt` | Fall: fehlendes request mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G04 | `ModelPackageReader.kt` | Fall: fehlendes expected mit Ersatzwert | rot: `FAILED und unbekannte Erwartung werden abgewiesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G05 | `ModelPackageReader.kt` | Identität: fehlendes identityId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G06 | `ModelPackageReader.kt` | Identität: fehlendes kind mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G07 | `ModelPackageReader.kt` | Identität: fehlendes active mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G08 | `ModelPackageReader.kt` | Identität: fehlendes attributes mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G09 | `ModelPackageReader.kt` | Principal der Ausgangslage: fehlendes issuer mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G10 | `ModelPackageReader.kt` | Principal der Ausgangslage: fehlendes principalId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G11 | `ModelPackageReader.kt` | Objekt: fehlendes typeId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G12 | `ModelPackageReader.kt` | Objekt: fehlendes objectId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G13 | `ModelPackageReader.kt` | Objekt: fehlendes attributes mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G14 | `ModelPackageReader.kt` | Beziehung: fehlendes relationTypeId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G15 | `ModelPackageReader.kt` | Beziehung: fehlendes sourceId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G16 | `ModelPackageReader.kt` | Beziehung: fehlendes targetId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G17 | `ModelPackageReader.kt` | Rolle: fehlendes roleId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G18 | `ModelPackageReader.kt` | Rolle: fehlendes permissions mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G19 | `ModelPackageReader.kt` | Rolle: fehlendes assignedTo mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G20 | `ModelPackageReader.kt` | Verantwortlicher: fehlendes issuer mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G21 | `ModelPackageReader.kt` | Verantwortlicher: fehlendes principalId mit Ersatzwert | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen`, `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G22 | `ModelPackageReader.kt` | call: fehlendes time mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G23 | `ModelPackageReader.kt` | call: fehlendes permissions mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G24 | `ModelPackageReader.kt` | Anfrage: fehlendes action mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G25 | `ModelPackageReader.kt` | Anfrage: fehlendes resource mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G26 | `ModelPackageReader.kt` | Principal der Anfrage: fehlendes issuer mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G27 | `ModelPackageReader.kt` | Principal der Anfrage: fehlendes principalId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G28 | `ModelPackageReader.kt` | process der Anfrage: fehlendes packageId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G29 | `ModelPackageReader.kt` | process der Anfrage: fehlendes definitionId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G30 | `ModelPackageReader.kt` | Ressource der Anfrage: fehlendes kind mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G31 | `ModelPackageReader.kt` | vorgeschlagene Beziehung: fehlendes relationTypeId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| G32 | `ModelPackageReader.kt` | vorgeschlagene Beziehung: fehlendes targetId mit Ersatzwert | rot: `jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen` |
| E01 | `PackageEnvelope.kt` | Kopf: fehlendes formatVersion als 1 | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| E02 | `PackageEnvelope.kt` | Kopf: fehlendes packageId als model | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| E03 | `PackageEnvelope.kt` | Kopf: fehlendes version als 1 | rot: `jedes Pflichtfeld des Modells fehlt und wird abgewiesen` |
| V6 | `RulePackage.kt` | Tiefenprüfung im Modellausdruck abgeschaltet (00674a911) | rot: `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen` |
| V6b | `RulePackage.kt` | Tiefe erst über `MAX_EXPRESSION_DEPTH + 1` abgewiesen (00674a911) | rot: `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen` |
| V6c | `RulePackage.kt` | Tiefe schon bei `MAX_EXPRESSION_DEPTH` abgewiesen (00674a911) | rot: `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen` |
| V7a | `RulePackage.kt` | unbekannte Funktion beim Lesen angenommen (00674a911) | grün; äquivalent: die Typprüfung in `ModelPackageReader` weist eine unbekannte Funktion ab (V7c) |
| V7b | `ModelPackageReader.kt` | unbekannte Funktion in der Typprüfung angenommen (00674a911) | grün; äquivalent: der Parser in `RulePackage.kt` weist eine unbekannte Funktion ab (V7c) |
| V7c | `RulePackage.kt`, `ModelPackageReader.kt` | V7a und V7b zusammen (00674a911) | rot: `Ausdruck mit unzulaessiger Funktion wird mit Regel abgewiesen` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) liegt in `done/`;
kein anderer Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert
(slice-073), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Startvermerk (2026-12-11):** Der Operator lässt die Modul-Slices in eigenen Arbeitsbäumen parallel laufen
(AGENTS.md §6: das WIP-Limit zählt je Lauf). slice-343 startet deshalb neben
[slice-329](../done/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md); beide ändern
verschiedene Module. Die Untergrenzen in `untergrenzen.txt` und `SPEC-539` berühren beide; der zweite Merge gleicht die
Zeilen ab.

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
  tragen oder nur bei einem Fehler des Werkzeugs laufen. **Ausgang: weiter offen** — `blf-policy` steht bei 68,29 %;
  Träger sind [slice-330](../done/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) (Untergrenze
  anheben) und [slice-331](../done/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md) (≥ 80
  %).
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. **Ausgang: eingetreten** — die Lücken und Abweichungen unten; Träger sind
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) bis
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).

**Spec-Lücken und Abweichungen aus dem Lauf (2026-12-11).** Keiner dieser Punkte hat einen Fall, der das Ist
festschreibt. Jeder nennt seinen Träger.

Lücken (die Spezifikation sagt nichts, der Code entscheidet):

- Feldpfad: `SPEC-387` Nr. 9 b) nennt „Feldpfad ohne Wert“, aber keine Form, auch nicht, ob er das verletzte Feld oder
  das umgebende Objekt nennt (beim unbekannten `typeId` eines geschützten Attributs nennt er den Eintrag). Träger:
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).
- `ruleId` eines Verstoßes außerhalb einer Regel und bei doppelter `ruleId`: Nr. 9 b) sagt nicht, welche `ruleId` dann
  im Bericht steht; die Fälle prüfen sie dort nicht. Träger:
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).
- `onDenied` (zwei Lesarten): Die Struktur in `SPEC-384` Nr. 1 führt es ohne `?`, `SPEC-385` Nr. 7 a) nennt „ohne Angabe
  `HIDE`“. Die Fälle folgen der Struktur und weisen ein fehlendes `onDenied` ab; „ohne Angabe“ lesen sie als das
  Attribut, das allein durch `explicit` geschützt ist und keinen Eintrag im Modell hat. Ist der Standardwert für einen
  Eintrag gemeint, ist der Fall zu ändern. Träger:
  [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md).
- Eindeutigkeit ohne Zusage: doppeltes geschütztes Attribut, doppelte und leere `caseId`, leere und doppelte Aktionen,
  doppelte Kennungen in `identities`, `roles`, `principals` und Beziehungen, Identität und Objekt mit gleicher Kennung,
  ein Wert zugleich konkret und unbestimmt. Träger:
  [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md) (geschütztes Attribut, Aktionen) und
  [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md) (übrige).
- Ziel einer Relationsregel: Zieltyp, der nicht zur Relation passt, und nicht eindeutiger Zieltyp einer Zielbedingung;
  leerer `path` einer Regel. Träger: [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md).
- Form von `ruleId` (`SPEC-461` gilt für Regelpakete) und von `definitionId` im Modell. Träger:
  [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md).
- Prüffall: Ob `action` zur Ressource passen muss, nennt `SPEC-384` Nr. 4 d) nicht; ebenso `objectId` nur bei `OBJECT`,
  `typeId` genau bei `OBJECT` und `NEW`, `proposed` und `proposedRelations` nur bei `NEW`, und die Grenzen eines
  Attributs (Skala, Präzision) für Werte des Prüffalls. Träger:
  [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md).
- `PackageRef` oder Inhalt, der nicht zum Stand in `checkedEnvelope` passt: Der Bericht dafür ist nicht festgelegt.
  Träger: [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).

Abweichungen (der Code weicht von einer Spec-Stelle ab; der Träger gleicht den Code an die Spezifikation an):

- „je Verstoß“ in `SPEC-387` Nr. 9 b): `contentErrors` nennt je Verstoß Code, Regel und Feldpfad, der Bericht nennt nur
  den ersten. Träger: [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md).
- Pflichtfelder, die der Code optional liest: `testCases` in `SPEC-384` Nr. 1; in Nr. 4 die Listen `identities`,
  `principals`, `objects`, `relations`, `roles` und `records` der Ausgangslage, `undetermined` eines Objekts,
  `systemRoles` eines Principals und `owners` einer Rolle. Alle stehen dort ohne `?`. Die Standardstrukturen der Fälle
  führen sie, auch leer; kein Fall lässt eines weg. Träger:
  [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md).
- Profil des Modells: Der Code nimmt nur `object.*`, `attribute.*`, `relation.*`, `schema.read`, `rulepackage.*` und
  `policy.model.simulate` an, kein `recordKind` und keine `records`, im Ausdruck nur die Operatoren der Policy statt
  `SPEC-186` Nr. 2 und 3 (eine Probe auf 00674a911 zeigt `startsWith` und `if` mit passender Signatur nach `SPEC-460`
  Nr. 6 abgewiesen), Literal und Attribut ohne `UUID`, `DATE`, `ENUM` und `LIST<TEXT>`, `containsItem` nur über
  Textlisten. Träger: [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) (Ausdruck, Literale,
  Typen) und [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) (Aktionen, `recordKind`,
  `records`).
- Pseudonymisierte Attribute: Der Code weist sie auch in `exists`, `isNull` und im Vergleich mit demselben Attribut ab,
  gegen `SPEC-186` Nr. 5. Träger: [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- `principal.principalId`, `principal.principalType` und `principal.systemRoles` sind Quellen nach `SPEC-460` Nr. 3 b),
  der Parser des Ausdrucks weist die Namen aber ab: `IDENTIFIER` in `blf-model` lässt keine Großbuchstaben zu.
  Mitbetroffen sind `blf-model` und das Modell der Installation nach `SPEC-384` Nr. 8. Träger:
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).
- `BOOLEAN` im Prüffall: Der Code liest die Zeichenkette `"true"` statt des JSON-Werts `true` nach `SPEC-460` Nr. 4.
  Träger: [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- `systemRoles` eines Principals im Prüffall wirken auf keine Entscheidung, die eine Regel des Profils beobachten kann.
  Träger: [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).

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

- **Was hat funktioniert:** Fälle allein über den Bericht von `PolicyModelCompiler.checkCandidate` reichten für den
  ganzen Leser des Modells, ohne Testnaht und ohne Hauptcode. `blf-policy` steigt von 186 auf 825 von 1208 Zeilen (68,29
  %); die Untergrenze ist nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
  Nr. 7 von 15 auf 65 angehoben, in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` gleich. 42 Fälle nennen im
  KDoc ihre `SPEC-*`-Stelle; die Mutationstabelle in §3 führt jede grüne Probe mit Äquivalenz oder Punkt aus §6.
- **Was ging anders als geplant:** Die Fälle fanden mehr Lücken und Abweichungen als Lücken im Code: acht Lücken und
  sieben Abweichungen in §6, darunter Quellen nach `SPEC-460` Nr. 3 b), die der Parser in `blf-model` nie annimmt. Zwei
  Aufzählungen aus §3 waren nicht je Glied geprobt: „ein Pflichtfeld als optional gelesen“ an drei Feldern, 15 weitere
  blieben grün (F-1) und „jede genannte Abweisung“ von `SPEC-384` Nr. 3 ohne Tiefe und unzulässige Funktion (V-1, nach
  zwei Review-Runden). Drei Punkte standen in §6 in der falschen Klasse (F-4, H-3), zwei Erwartungen hielten das Ist auf
  einer Lücke fest (F-2, V-2).
- **Reiner Test-Slice** (Auflage A-1): `git diff --stat dfde5c3ba <Closure-Commit> -- . ':!stempel' ':!docs'` nennt
  zwölf Dateien, 2639 Zeilen hinzu, 7 entfernt. Davon brachte der Merge von `main` (`54827e32c` als `971f3f5f4`) neun,
  die Lieferung von slice-329: `CatalogFixture`, `TenantAllowlistTest`, `UebernommeneAllowlistTest` unter
  `blf/core/blf-catalog/src/test/`, `AuditStoredGroupsTest`, `NumericExpressionsTest` unter
  `blf/testing/blf-model-tests/src/test/`, `RoleOwnerPrincipalTest`, `SourcePortTypesTest` und dessen Anteil an
  `spec/specification.md` und `tools/repo/coverage/untergrenzen.txt` (`git diff --stat dfde5c3ba 54827e32c` mit
  denselben Ausschlüssen nennt dieselben neun, 1555 hinzu, 7 entfernt). Der Anteil dieses Slice ist der Diff gegen den
  eingemergten Stand von `main`, `git diff --stat 54827e32c <Closure-Commit> -- . ':!stempel' ':!docs'`: fünf Dateien,
  1086 hinzu, 2 entfernt — `ModelFixture`, `ModelPackageReadTest`, `ModelCaseReadTest` unter
  `blf/core/blf-policy/src/test/`, `spec/specification.md` (`SPEC-539` und eine Zeile der Historie) und
  `tools/repo/coverage/untergrenzen.txt`; dazu sechs Dateien unter `stempel/` (Stempel und Messdateien von `blf-policy`
  und der Referenzanwendung). Unter `src/main/` ändert sich seit `dfde5c3ba` keine Datei, Testnähte gibt es keine. Die
  Closure-Commits ändern allein Dokumente unter `docs/` und, was `make gates` schreibt, `stempel/`.
- **Doku-Update:** entfällt, kein öffentlicher Vertrag berührt.
- **Review:** [Code](../../../reviews/2026-12-11-slice-343-code.md) ·
  [Nachschau](../../../reviews/2026-12-11-slice-343-code-r2.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-343-verifikation.md) ·
  [Nachverifikation](../../../reviews/2026-12-11-slice-343-verifikation-r2.md); DoD erfüllt bis auf die
  Closure-Pflichten, Auflagen A-1 bis A-4 und A-6, A-5 erfüllt.
- **Belege mit Commit:** Auf `10c98f6ef` liefen `make gates` (Exit 0, 67 s) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) `make durchstich` (Exit 0, 372
  Fälle, 442 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 60 s) und `make durchstich-ganzer-weg` (Exit 0, 1 Fall,
  55 s), je ohne Fehlschlag; zusammen 557 s, der Messwert für den Trigger von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) in [Welle
  §3](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt). Danach ändern sich allein Dokumente unter `docs/`
  und, was `make gates` schreibt, `stempel/`.
- **Notizen mit Ausgang:** - F-1, V-1: behoben, Fehlt-Fälle je Pflichtfeld und zwei Fälle zu `SPEC-384` Nr. 3; die
  Proben `F*`, `G*`, `E*`, V6 bis V7c und W1 bis W4 sind rot oder als Paar äquivalent. - F-2, F-3, F-5, F-8, F-9, V-2:
  behoben laut Nachschau bzw. Nachverifikation. - F-4: behoben, beide Punkte stehen unter den Abweichungen; Träger
  [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md). - F-6: Die Lesart
  der Fälle
  trägt (Nachschau, Frage 4); die Entscheidung über `onDenied` trägt
  [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md). - F-7: hingenommen (INFO); Hinweis in §3
  von
  [slice-330](../done/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) (Auflage A-4). - H-1:
  äquivalent, ohne Handlung; ein Fall zum Filter gehört, wenn überhaupt, zur Auswertung in slice-330. - H-2: steht in §1
  von [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md), der „je Verstoß“
  trägt.
  - H-3: übernommen, Fall zu `SPEC-308` Nr. 1 a); kein Punkt mehr in §6. - H-4: nicht Gegenstand; die Hinweise zu
  `open-iam-access` und `open-iam-identity` heben
  [slice-333](../open/slice-333-identitaeten-und-zugriffssicht-belegen.md) und
  [slice-345](../in-progress/slice-345-identitaet-und-verzeichnis-belegen.md).
- **Spec-Lücken nach `580d6447f`** (Auflage A-6; „doppelte Berechtigung einer Rolle“ ist keine Lücke mehr, „`typeId`
  genau bei `OBJECT` und `NEW`“ bleibt eine): Form des Feldpfads, `ruleId` außerhalb einer Regel und bei doppelter
  `ruleId`, Bericht bei nicht passendem `PackageRef` →
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) · `onDenied`, Ziel einer Relationsregel
  und
  leerer `path`, Form von `ruleId` und `definitionId`, doppeltes geschütztes Attribut, leere und doppelte Aktionen →
  [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md) · Prüffall: `action` zur Ressource,
  `objectId`
  nur bei `OBJECT`, `typeId` genau bei `OBJECT` und `NEW`, `proposed` und `proposedRelations` nur bei `NEW`, Grenzen
  eines Attributs, leere und doppelte `caseId`, doppelte Kennungen der Ausgangslage, Identität und Objekt mit gleicher
  Kennung, Wert zugleich konkret und unbestimmt → [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md).
- **Abweichungen:** „je Verstoß“ und Pflichtfelder, die der Code optional liest →
  [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md) · Ausdruck, Literale
  und
  Typen des Profils, pseudonymisierte Attribute, `BOOLEAN` im Prüffall →
  [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) · Aktionen, `recordKind` und `records`
  des Profils → [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) · Quellen `principal.*`
  mit `blf-model` und `SPEC-384` Nr. 8, `systemRoles` ohne Wirkung →
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md).
- **Bündelung der Folge-Slices** (Auflage A-2): je Architect-Durchgang ein Slice für die Lücken — Bericht (`SPEC-387`
  Nr. 9 b)), Struktur der Regeln (`SPEC-384` Nr. 1 bis 3), Struktur der Prüffälle (Nr. 4) —, und je Code-Angleichung ein
  Slice für die Abweichungen, getrennt nach Stelle im Code: Leser und Bericht (slice-363), Typprüfung und Werte
  (slice-364), Aktionen und Datensätze (slice-365), Parser in `blf-model` (slice-366). Den Punkt „Profil des Modells“
  teilen slice-364 und slice-365, weil Ausdruck und Struktur der Regel verschiedene Stellen und Sätze haben. Die
  Begründung je Bündel steht in §1 des Slice. Alle sieben liegen in `wave-004-kern` §4.
- **Steering-Loop-Eintrag (geschärfte Regel, noch nicht verkörpert):** Sagt der Plan eine Aufzählung der Spezifikation
  zu („jede genannte Abweisung“, „ein Pflichtfeld als optional gelesen“), läuft die Mutationstabelle je Glied der
  Aufzählung an der Stelle der Spezifikation, nicht je Beispiel (F-1, V-1). Und jeder Punkt in §6 wird gegen den
  Wortlaut gelesen, bevor er „Lücke“ heißt: Steht das Feld ohne `?` oder sagt die Stelle „je“, ist er eine Abweichung
  (F-4, H-3). Beides steht für die übrigen Modul-Slices in [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten).
  Verkörpert als Regel ist mit diesem Slice nichts.
- **Beobachtungs-Register** (Auflage A-4): `BEO-ALL/tragende-stelle-ohne-fall` (F-1, V-1;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-343.md)) ·
  `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (F-2, V-2;
  [Beleg](../observations/BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet/evidence/slice-343.md); 5×, verkörpert) ·
  `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (F-3;
  [Beleg](../observations/BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest/evidence/slice-343.md); 6×,
  verkörpert) · `BEO-ALL/spec-luecke-ohne-traeger` (A-2;
  [Beleg](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-343.md)) ·
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-1 → F-8, F-9;
  [Beleg](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-343.md)) ·
  `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (F-5, F-8;
  [Beleg](../observations/BEO-ALL/rang-zeiger-traegt-aussage-nicht/evidence/slice-343.md); 3×) · neu
  `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (F-4, H-3;
  [Beleg](../observations/BEO-ALL/zusage-als-spec-luecke-gefuehrt/evidence/slice-343.md); 1×). Ohne Register-Eintrag,
  weil sie keine Klasse über den Befund hinaus zeigen: F-6 (zwei Lesarten, Träger slice-361), F-7 (Fall am Rand der
  Abgrenzung, Hinweis an slice-330), H-1 (äquivalent), H-2 (Auflage an slice-363), H-4 (Hinweise anderer Module).
  Lese-Schritt: `rang-zeiger-traegt-aussage-nicht` erreicht mit diesem Slice 3× und wandert in die
  Steering-Loop-Einträge der Closure von [wave-011-testabdeckung](../wave-011-testabdeckung.md); der Ausgang steht
  danach in ihrer `state.md`. Die übrigen Klassen über der Schwelle sind schon verkörpert.
- **Folge-Slices:** [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md),
  [slice-361](../in-progress/slice-361-struktur-der-modellregeln-festlegen.md),
  [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md),
  [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md),
  [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md),
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) und
  [slice-366](../open/slice-366-principal-quellen-im-modellausdruck-lesen.md) in `wave-004-kern`; Hinweis F-7 in §3 von
  [slice-330](../done/slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md).
- **Risiken aus §6:** eines weiter offen (80 %, Träger slice-330 und slice-331), eines eingetreten (Träger slice-360 bis
  slice-366), siehe §6.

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
