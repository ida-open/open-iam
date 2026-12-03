# Verifikation slice-102: Befunde der SuccessFactors-Spezifikation ohne Träger — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
[LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) und
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel). Gegenstand sind die 33
Commits mit „slice-102“ in der Message (ohne die zwei reinen Moves) bis `8f1e62a5`: der erste Lauf (`5387c066` bis
`a7585f70`), der zweite (`d12f17c2` bis `6b207217`), das Review `f0fff095` und der dritte Lauf (`33725aaf` bis
`e2664b79`) sowie die zwei Commits danach (`cb291759`, `8f1e62a5`). Das Review
[`2026-12-03-slice-102.md`](2026-12-03-slice-102.md) und die Nachschau
[`2026-12-03-slice-103-nachschau.md`](2026-12-03-slice-103-nachschau.md) Teil B sind Eingang, nicht Beleg.

**Vorbehalt:** gleiche Maschine, anderer Kontext. Bau, Review und Verifikation liefen auf Maschine w2 durch Subagenten
(gleiches Modell), die Verifikation in einem eigenen Arbeitsbaum (`ver-102`) in frischem Kontext. Es hat kein anderer
Mensch gebaut, gelesen oder geprüft; das ist kein unabhängiger Prüfer im Sinn von Modul 8, und diese Verifikation
ersetzt keinen. Ein blinder Fleck, den das Modell teilt, kann allen Läufen entgehen. Keine Aussage des Plans, der
Commit-Nachrichten, des Reviews oder der Nachschau ist ohne eigenes Lesen am Text übernommen. Es lag kein Sensor-Beleg
des Implementers vor; gefahren ist `make docs-check-host`.

**Stand:** `8f1e62a5` (`origin/main`). Die Prüfung begann auf `e2664b79`; während ihr kamen `cb291759` (Zone des
Mandanten, `SPEC-231`) und `8f1e62a5` (Träger `slice-131`) hinzu, der Arbeitsbaum ist darauf vorgerückt, und beide sind
mitgeprüft. Der Arbeitsbaum trägt zwei ignorierte Symlinks unter `.harness/state/` (nicht committet).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle sechs Liefer-Punkte sind im Text erfüllt, die fünfzehn Funde des Reviews sind am Text eingearbeitet
(F-10 teilweise), das Lastenheft ist unberührt. Das Doku-Gate ist grün (1053 Dateien, 0 Befunde). Die Nacharbeit führt
drei Lücken ein, die Review und Nachschau nicht sehen konnten: Der Connector hat keinen Weg zur Zone des Mandanten
(V-1), die Zahl der Liefer-Punkte liegt bei sechs statt höchstens drei (V-2), und die neue Lesart-Frage zur Zone hat
keinen Träger außerhalb des Plans (V-3). Dazu vier LOW und sechs INFO. Zu `SPEC-231`: kein Widerspruch (siehe unten).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 3 | 4 | 6 |

## DoD Zeile für Zeile

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | M2 bis M7, L1, L2, L4 bis L6, N4 haben je einen Ausgang; darunter `SPEC-508`, `SPEC-507` Nr. 5 gegen `SPEC-137` Nr. 11, `SPEC-225` Nr. 8 | M2: `SPEC-507` Nr. 2 („Eigene Objekte und Felder gehören dazu“), `SF-E2E-009`. M3/M7: `SPEC-507` Nr. 5, `SPEC-225` Nr. 8 (nichts gelesen, Audit unterscheidet nicht, akzeptiert mit Grund), `SF-E2E-011`; `SPEC-137` Nr. 11 h) (3) nennt Nr. 5 als nicht anwendbar. M4: `SPEC-356` Nr. 3 g), `SF-E2E-012`. M5/M6: `SF-E2E-016`, `-017` (Literal mit `'`, DTD, zwei Aufträge, Suche nach Token); `PROV-E2E-006`, `-007`, `-009` als `notApplicable` mit Gegenstand in `SF-E2E-008`, `-016`. L1: Zeile in `SPEC-363` Nr. 4, Anwenderdoku. L2: `slice-120` in `open/`, zweites Kästchen ist `Schärft:`. L4: `SPEC-505` Nr. 6, `SF-E2E-003`. L5, S. 624 und S. 651: weiter offen, Roadmap `wave-006-adapter` mit Trigger. L6: `SPEC-505` Nr. 8. N4: `SPEC-507` Nr. 6 (Benutzerstatus) | ja |
| (2) | `customPageSize` 1000 und 300 000 im Einklang mit dem Auszug | `SPEC-505` Nr. 5 gegen `auszug.out` S. 144 (Voreinstellung und Höchstwert 1000, „kleiner als 1000“); Nr. 7 nennt 300 000 als Schutzschwelle dieser Spezifikation, das Handbuch (S. 141) als ausgeklappte Sätze | ja |
| (3) | Textfassung mit Erzeugungsweg abgelegt, oder der Beleg nennt die Grenze | Beleg-README: „nicht bitgleich neu erzeugbar“, Träger Roadmap; 96 Stellen gegen `grep -c "^S\. [0-9]*:" auszug.out` gleich 96. Zweiter Zweig der Zusage | ja |
| (4) | B-1, B-2, B-7: `endDate` als letzter Tag, `runDate` am Port, feste Eigenschaften fail-closed, `SF-E2E-018` | `SPEC-506` Nr. 4, Nr. 5 a), `SPEC-358` Nr. 1 (`runDate` in `SourceRequest`), `SPEC-505` Nr. 8, `SPEC-506` Nr. 3 und Nr. 8 (`SOURCE_UNAVAILABLE`), Nr. 9 (Grenze); `SF-E2E-018` (1) bis (8). Rest der Grenze in `THR-061`. Mit V-1 (Connector) und V-4 | ja, mit V-1, V-4 |
| (5) | B-3, B-4, B-6: Ausnahme für `defect` nach dem Wortlaut des Lastenhefts, `SF-E2E-011`, `-015`, `-019` | `SPEC-358` Nr. 1 und `SPEC-359` Nr. 7 a) gegen [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) und c): mehrere verschiedene Werte eines Verhältnisses sind `defect`, das Datum bleibt das späteste, allein dieses wird angewandt, allein beim ausgelieferten Adapter (Name vorbehalten, gleiche Formel wie `SPEC-453` Nr. 2). `SF-E2E-011` und `-015`: kein Lesen bei `DISABLED`; `-019` (1) bis (9) | ja |
| (6) | B-5: Eintrittsdatum mit Regel und Fall | `SPEC-506` Nr. 5 (Spalten vom vorrangigen, sonst `defect`), `SF-E2E-019` (8); „früheste der laufenden“ steht nirgends mehr in `spec/` und `docs/` außer im Plan und in der Historie. Die Lesart entspricht b) des Lastenhefts | ja |
| — | `make gates` grün | nicht gefahren: Der Diff ändert allein Markdown (`git log --grep=slice-102 --name-only`: `spec/specification.md`, `docs/user/`, `docs/plan/`, `docs/reviews/`); [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt dafür keinen Beleg der Durchstiche. Gefahren ist `make docs-check-host`: 1053 Dateien, 0 Befunde. Ein `make gates` vor der Closure liegt nicht als Beleg des Implementers vor | nein (nicht belegt, vom Auftrag ausgenommen) |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-102.md` (Reviewer-Subagent auf w2, Skill Version 9); Funde unten | ja |
| — | Doku-Update, falls ein öffentlicher Vertrag berührt ist | `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-rechte-im-ziel.md`: ohne `SPEC-`, `ADR-`, `slice-`-Kennung im Anwendertext; enger als die Zusage in V-6 | ja, mit V-6 |
| — | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| — | Beobachtungs-Register fortgeschrieben | §7 offen; §8 nennt zwei Treffer der Sichtung, setzt keinen Zähler | nein (offen) |
| — | Jedes Risiko aus §6 trägt einen Ausgang | §6: Ausgang je Befund und je Fund; die Bestätigung gehört in die Closure; mit V-3 | offen |
| — | Drei Paarungen getragen | von der nächsten Welle-Closure | offen |

**Zählung der Liefer-Punkte.** Die DoD hat **sechs** Liefer-Punkte: die Kästchen (1) bis (3) (Befunde von `slice-037`,
Zahlen, Beleg) und (4) bis (6) (B-1/B-2/B-7, B-3/B-4/B-6, B-5). Die Regel nach Modul 5 und Slice-Vorlage lautet
höchstens drei; „mehr heißt: zu groß“ (V-2).

**Abgleich mit „Ausdrücklich NICHT“ und den Grenzen der Vorgänger.** Keine Zeile der DoD sagt zu, was §1 ausschließt:
Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) und V-3 von `slice-037` (`Proposed`
bleibt, nur Nachzug auf `SF-E2E-001` bis `-019` und `SourceRequest`), der Bau des Adapters, die Nachschau zu N1 bis N3.
M1 und M8 bleiben ausdrücklich bei V-3. Das Lastenheft bleibt: `git diff 4066e27f..HEAD --stat -- spec/lastenheft.md`
ist leer, und die Commits mit „slice-102“ berühren die Datei nicht.

## Prüfungen im Einzelnen

**1. Die Funde des Reviews am Text.**

| Fund | Stand im Text | bestätigt |
|---|---|---|
| F-1 (MEDIUM) Connector ohne `runDate` | `SPEC-507` Nr. 4: „mit dem Tag des Versuchs als `runDate`: Der Connector bildet ihn aus dem Port `Clock` (SPEC-226 Nr. 4), den ihm die Komposition bei der Konstruktion übergibt“; `SPEC-505` Nr. 6 verweist dorthin; `SF-E2E-018` (7). `Clock` ist Driven Port in `open-iam-api` (`api(project(":blf-api"))`), erreichbar. Die Zone fehlt: V-1 | ja, mit V-1 |
| F-2 (MEDIUM) Name als Träger | `SPEC-358` Nr. 1: „die `adapterType` der ausgelieferten Adapter sind ihnen vorbehalten … eine eigene Implementierung unter einem vorbehaltenen Wert erkennt das Framework nicht“, gleiche Form wie `SPEC-453` Nr. 2 und `SPEC-225` Nr. 8; `SPEC-359` Nr. 7 a) „des ausgelieferten Adapters `successfactors`“; `SF-E2E-019` (4) eigener Adapter | ja |
| F-3 (MEDIUM) Rest B-7 | `THR-061` (7 Zellen: Kennung, `I/T/D`, Bedrohung, `Beide`, `Hoch`, Gegenmaßnahme mit „nicht verhindert: … Rest, `residualRisk` bleibt hoch bis zur Entscheidung des Security Owners nach SPEC-039; Re-Evaluierung: …“, `SEC-84`); Roadmap `wave-008-release`: „ebenso `THR-061` (…, Stufe und Weg in §6 von `slice-102`; [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) trägt den Abschnitt …)“; Plan §6 F-3 mit Stufe, Weg, Trigger. Siehe I-4 | ja |
| F-4 (MEDIUM) Fragen ohne Träger | O-1 und O-2 tragen Kennungen; Träger `slice-131` in `open/` (Zwei Liefer-Punkte O-1 und O-2), Trigger „die Freigabe des Operators je Punkt“, Roadmap `wave-006-adapter` und Drift-Log; der Widerspruch „keiner“ gegen „Fragen“ ist aufgelöst. Die dritte Frage, die Zone, hat keinen: V-3 | ja, mit V-3 |
| F-5 (MEDIUM) Sammelzeilen | Ziffern in `SF-E2E-002`, `-003`, `-004`, `-011`, `-012`, `-016` bis `-019`. Selbst gezählt (Skript über die Zellen): je Zeile deckt die Menge der Ziffern der Orakel genau die Ziffern der Abläufe (18, 4, 6, 3, 6, 5, 5, 8, 9; keine fehlende, keine überzählige). Herstellbarkeit je Ablauf gelesen; die Abläufe sind aus den genannten Eingängen herstellbar bis auf `SF-E2E-018` (7) (V-1); `-003` (3) V-5 | ja, mit V-1, V-5 |
| F-6 (LOW) Wiederaufnahme, Zone | (a) `SourceRun` führt `runDate` (`SPEC-359` Nr. 1), Nr. 8 „mit dem `runDate` des Laufs“, `SPEC-358` Nr. 1 „im `SourceRun` festhält“, `SF-E2E-018` (8). (b) „Zone des Mandanten (SPEC-339 Nr. 2; sie ist `LIFECYCLE_TIME_ZONE`, bis eine Änderung für den Mandanten angepasst ist)“; `SPEC-231` seit `cb291759` nachgezogen; `SF-E2E-018` (2) trennt beide Zonen | ja |
| F-7 (LOW) Fehlerkennung | `SPEC-506` Nr. 3 und Nr. 8: fehlende feste Eigenschaft ist `SOURCE_UNAVAILABLE`, `SF-E2E-018` (5) gleich; `SPEC-505` Nr. 8 nennt die Grenze. Übrig: V-4 | ja, mit V-4 |
| F-8 (LOW) Ränder von `defect` | (1) `SPEC-358` Nr. 1 „außer `exitDateColumn`“; (2) Nr. 7 a) „erstmals setzt oder vorzieht“, `SF-E2E-019` (9); (3) `SPEC-359` Nr. 5 b) „auch wenn dabei die Korrelationsspalte leer bleibt“ gleich `INVALID`, `SF-E2E-019` (5); (4) `SPEC-506` Nr. 5 d) gegen Nr. 7 a) „nicht selbst nicht eindeutig“. Gegen [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) und c) gelesen: kein Widerspruch | ja |
| F-9 (LOW) Folge der Annahme | `SPEC-505` Nr. 8 und `docs/user/ziele-und-quellen.md` nennen beide Hälften (zu langes „laufend“ und Austrittsdatum aus `endDate` einen Tag zu spät) | ja |
| F-10 (LOW) Anwenderdoku | Fehlertabelle: `endDate`, `isECRecord`, `assignmentClass` unter `SOURCE_UNAVAILABLE`, Zeile `INVALID` mit mehreren Werten, 300 000 Sätze. Der Abschnitt „Austritt trotz Validierung“ ist unverändert; die Ausnahme steht allein im Schritt 4 der Anleitung: V-6 | teilweise (V-6) |
| F-11 (LOW) Seitenverweis | Beleg-README nennt S. 624 mit „Admin Mode (Query)“ und S. 651 mit „each update is assigned a sequence number“; beide Zeilen stehen in `auszug.out` (Zeile 226, 255) | ja |
| F-12 (LOW) Zuordnung | Zeile [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel): `SF-E2E-006` bis `-018`; Zeile [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle): `SF-E2E-001` bis `-005`, `-017` bis `-019` | ja |
| F-13 (LOW) Vertragsfall | `SRC-CT-04`: „`open` mit gleichem `runDate` bei verschobener Systemuhr“, Orakel „der Adapter liest keine eigene Uhr“ | ja |
| F-14 (INFO) Folge der Schwelle | `SPEC-505` Nr. 7: „ein Mandant, dessen Vollbestand sie erreicht, scheitert bei jedem Lauf mit `SOURCE_LIMIT_EXCEEDED`“; Doku-Zeile nennt 300 000 | ja |
| F-15 (INFO) Plan-Kopf | Kopf nennt Rückverfolgung, `THR-061`, `SEC-84`, `SEC-85`, `SRC-CT-04`; seit der Nacharbeit wieder unvollständig: V-7 | ja, mit V-7 |

**2. Die Prüffragen der Anfrage.**

- **`runDate` gegen `SPEC-231`.** Kein Widerspruch. `SPEC-339` Nr. 2 ist die engere Stelle und sagt selbst: eine
  Zone der
  Installation für alle Mandanten, und je Mandant die zuletzt erfasste Zone in `iam_tenant_time_zone`, mit der die Daten
  des Mandanten gerechnet werden. `SPEC-231` sagte vor `cb291759` „für alle Mandanten gleich“ ohne die Abweichung; das
  war eine unvollständige, keine widersprechende Aussage, und die Zeile nennt jetzt die Abweichung „allein von einer
  Änderung bis zu ihrer Anpassung“. `SPEC-358` Nr. 1 folgt `SPEC-339` und ist mit `SPEC-231` im Einklang. Die Spalte
  „Wirkung“ von `SPEC-231` nennt `runDate` nicht (I-1). Der Architect hielt sich an `SPEC-339` Nr. 2; das trägt.
- **„SPEC-7137“.** Eine Kennung dieses Namens gibt es nicht (`grep -rn "SPEC-7137" spec docs` leer). Gemeint ist die
  **Zeile 7137** von `spec/specification.md`: Dort steht in der Aufzählung der Driven Ports von `SPEC-279`
  „`Clock` (SPEC-226 Nr. 4)“. Die Stelle für „Clock bei der Konstruktion“ ist `SPEC-507` Nr. 4; das Muster der
  Konstruktion steht in `SPEC-505` Nr. 2 b) (Tokenquelle). Die Zone je Mandant erreicht den Connector auf keinem dieser
  Wege (V-1).
- **Orakel je Ablauf.** Siehe F-5; vollständig, herstellbar bis auf V-1 und V-5.
- **`THR-061`.** Sieben Zellen, Spalten wie die Nachbarzeilen, Verweis `SEC-84`, Re-Evaluierung beobachtbar.
- **`SOURCE_UNAVAILABLE`.** In `SPEC-506` Nr. 3 und Nr. 8 gleich; Muster wie das nicht erkennbare `hiringNotCompleted`.
  Die Zeile der Fehlercode-Tabelle (`SPEC-139`-Nachbarschaft, „Quelle nicht lesbar …“) nennt die feste Eigenschaft nicht
  ausdrücklich, trägt sie aber (I-5). `SPEC-139` selbst gilt für Connectoren, nicht für die Quelle. Übrig: V-4.
- **`defect`-Ausnahme gegen b), c) von
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle).**
  Trägt das Lastenheft: b) „abgewiesen; geraten wird nicht“, c) „wird allein dieses angewandt“; die Ausnahme steht im
  Lastenheft zu dieser Quelle selbst, also allein beim Adapter von SAP SuccessFactors. Der Ausschluss bei nicht
  eindeutigem Korrelationsmerkmal ist eine Einschränkung der Spezifikation (ohne Identität lässt sich nichts
  anwenden), kein Zusatz.
- **Roadmap.** `wave-006-adapter`: `slice-037` V-5, L4, L5 mit Trigger („der Slice von `open-iam-source-successfactors`
  geht nach `in-progress/`, vor dem ersten Code“) und `slice-102` O-1, O-2 mit Träger `slice-131` und Trigger „Freigabe
  des Operators je Punkt“. `wave-008-release`: `THR-061` mit Verweis auf Stufe und Weg, Trigger ist das Release-Gate
  (`SPEC-114` Nr. 4). Das Drift-Log trägt Umplanungen mit Anlass, keine Schließung.
- **ADR.** [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) ist `Proposed`; der Diff berührt allein
  die Zeile der Fitness Function (`SF-E2E-001` bis `-019`) und `SourceRequest`; kein `Accepted` überschrieben.
- **Straten.** In den hinzugefügten Zeilen von `spec/` steht kein ADR, Slice, keine Welle und kein Hash (Suche über den
  Diff leer); alle 300 Historie-Zeilen tragen zwei Zellen, keine entfernt; die Prüfung auf doppelte Kennungen
  (`THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E`, `SC`, `PERF-GATE`, `SF-E2E`) ist leer. Commit-Nachrichten: keine
  `SPEC-` oder `ARC-`Kennung, `LH-*` in jeder außer den zwei Moves, Attribution in 33 von 35.
- **Zeilenlänge.** `make docs-check-host`: `linelength` 1042 Dateien, 99293 Zeilen, 0 Befunde.

## Befunde

| # | Klasse | Stelle | Befund | Rolle |
|---|---|---|---|---|
| V-1 | MEDIUM | `SPEC-507` Nr. 4 („als Kalendertag in der Zeitzone des Mandanten (SPEC-339 Nr. 2)“), `SF-E2E-018` (7) | Der Connector bildet den Tag des Versuchs in der Zone des Mandanten, aber die Zone steht allein in `iam_tenant_time_zone` des IAM-Moduls (`SPEC-339` Nr. 2, `SPEC-341` Nr. 5). Weder `TargetRef` und `TargetAccess` (`SPEC-450` Nr. 2), noch `ProvisioningCommand`, noch `Clock { now() }` noch die Konstruktion tragen sie; eine Zone je Mandant ist kein Wert der Konstruktion eines Connectors, der alle Mandanten bedient. Der Fall (7) („Mandant `Europe/Berlin`“) ist nach dem Wortlaut nicht herstellbar, und eine Umsetzung rät zwischen UTC, Systemzone und `LIFECYCLE_TIME_ZONE`. Die Quelle hat den Weg (das Framework bildet `runDate` beim Planen), der Connector nicht. | Architect: entweder die Zone der Installation für den Connector (Wert der Komposition, wie `LIFECYCLE_TIME_ZONE`) oder ein Feld im Auftrag |
| V-2 | MEDIUM | Plan §2, §1 | Sechs Liefer-Punkte in der DoD (Kästchen 1 bis 6) bei höchstens drei (Modul 5 §Ziel-Form: Slice, Vorlage §2). §1 nennt „drei Liefer-Punkte“ allein für B-1 bis B-7, B-13; §4 benennt „zu groß“ als Rückführung, ohne dass sie gezogen oder begründet abgewiesen ist. Der Schnitt ist nach dem zweiten Lauf nicht mehr nachholbar (alles geliefert und reviewt); er betrifft die Prüfbarkeit in einer Sitzung. | Planner: Closure-Notiz nennt es als Lerneintrag; kein Rework |
| V-3 | MEDIUM | Plan §6 F-6 (Zone, Lesart-Frage) | `8f1e62a5` schreibt in §6: „Lesart-Frage an den Operator: Der Tag des Laufs folgt der Zone des Mandanten (engere Lesart); wer die Zone der Installation will, ändert `SPEC-358` Nr. 1.“ Weder `slice-131` (Suche nach „Zone“ und [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) leer) noch die Roadmap noch ein Trigger trägt sie; §6 geht mit der Closure nach `done/`. Dieselbe Klasse wie F-4 des Reviews, nur eine Frage weiter; die Spezifikation führt die engere Lesart als gültig. | Planner: Frage in `slice-131` aufnehmen oder Roadmap-Zeile mit Trigger |
| V-4 | LOW | `SPEC-506` Nr. 2 und Nr. 3, `SF-E2E-018` (5) | Nr. 2: eine Eigenschaft einer Spalte der Abbildung, die die Metadaten nicht führen, ist `SOURCE_COLUMN_MISSING`. Nr. 3: fehlt `endDate` (oder `isECRecord`, `assignmentClass`) in den Metadaten, ist der Lauf `SOURCE_UNAVAILABLE`. Ist `EmpEmployment.endDate` selbst die Austrittsspalte (`SF-E2E-002` (4), (8) nennen das als Wahl), gelten beide Sätze für dieselbe Lage; keiner nennt den Vorrang. Beide scheitern ohne Änderung, nur die Kennung ist offen. | Architect |
| V-5 | LOW | `SF-E2E-003` (3) | Der Ablauf „zwei Änderungen eines Tages mit `seqNumber` und ohne“ hat ein Orakel allein für „ohne“ (Datensatz mit `defect`); das Ergebnis „mit“ (der Satz mit der höchsten `seqNumber`, `SPEC-505` Nr. 6) fehlt, ein Fall ohne Gegenprobe. | Architect |
| V-6 | LOW | `docs/user/ziele-und-quellen.md` „Austritt trotz Validierung“ und Schritt 4 | Der Abschnitt zur Ausnahme bleibt allgemein; die Ausnahme für `defect` steht allein im zweiten Aufzählungspunkt des Schritts 4 („Es wirkt auch, wenn der Datensatz sonst nicht eindeutig ist (`INVALID`)“), also nur unter „Sind alle beendet“. Sie gilt nach `SPEC-359` Nr. 7 a) und `SF-E2E-019` (1), (2) auch bei laufenden Verhältnissen, und nicht bei nicht eindeutigem Korrelationsmerkmal; das sagt die Anleitung nicht. F-10 des Reviews ist damit zur Hälfte eingearbeitet. | Architect |
| V-7 | LOW | Plan-Kopf „Berührte Spec-Stellen“ | Der Diff ändert außerdem `SPEC-359` Nr. 1 (Feld `runDate`) und Nr. 8, `SPEC-507` Nr. 4, `SPEC-506` Nr. 2 und Nr. 8 und `SPEC-231`; der Kopf nennt sie nicht (`SPEC-359` nur Nr. 7 a), `SPEC-507` Nr. 2, 5 bis 7, `SPEC-506` Nr. 3 bis 5, 9). Dieselbe Klasse wie F-15 des Reviews, nach der Nacharbeit wieder offen. Dazu ein verstümmelter Satz in §6: „die zwei Fragen unten (O-1, O-2, Träger `slice-131`) sind welcher aus der Nachschau“. | Architect |
| I-1 | INFO | `SPEC-231`, Spalte „Wirkung“ | Nennt `returnDate`, `entryDate`, `exitDate`, `rejoinDate`; `runDate` ist ein Kalendertag in derselben Zone, steht dort nicht. Kein Widerspruch. | Architect, bei der nächsten Änderung |
| I-2 | INFO | `SPEC-359` Nr. 8 | Ein Lauf in `RUNNING`, der nach abgelaufener Lease erneut plant, verwendet das `runDate` des `SourceRun` nach dem Feld; gesagt ist es für `APPLYING`. Das Feld steht neben `startedAt` ohne `?`, die Lesart ist naheliegend. | Architect |
| I-3 | INFO | `SPEC-505` Nr. 6, `SPEC-507` Nr. 9 | „Tag des Versuchs“ ist für den Auftrag definiert; `listAccounts` (Bestandsaufnahme) und `readState` haben keinen Versuch, brauchen aber dasselbe vorrangige Verhältnis. | Architect, im Bau von `wave-006-adapter` |
| I-4 | INFO | Roadmap `wave-008-release` | „[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) trägt den Abschnitt ‚Stufe und Weg‘ bei der Annahme“: Die ADR (`Proposed`) hat ihn noch nicht; der Satz ist ein Auftrag an die Annahme, nicht erfüllt, und die Annahme gehört nicht in diesen Slice. | Architect, bei der Annahme |
| I-5 | INFO | Zeile `SOURCE_UNAVAILABLE` der Fehlercode-Tabelle | „Quelle nicht lesbar, während des Lesens geändert oder Gegenstelle nicht gebunden“ nennt die fehlende feste Eigenschaft und die leere Grundmenge nicht; sie sind durch `SPEC-506` Nr. 8 getragen. | — |
| I-6 | INFO | Anwenderdoku „Zeitzone der Installation“ | Die Doku sagt „Zeitzone der Installation“, `SPEC-358` Nr. 1 „des Mandanten“; beide stimmen bis auf die Zeit einer Änderung überein, und für den Betreiber ist die der Installation die sichtbare. | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | unberührt, geprüft, ohne Befund |
| `spec/architecture.md` | im Diff von `slice-102` unberührt (die Änderung auf `main` stammt von `slice-092`) |
| `docs/plan/adr/0066-...md` (`Proposed`) | nur Nachzug; ohne Befund |
| Historie in `spec/specification.md` | zwei Zellen je Zeile, keine entfernt; ohne Befund |
| Decken-Regel der Spezifikation | kein ADR, Slice, Welle, Hash hinzugefügt; ohne Befund |
| Kopf-Fälle (Lastenheft-Aussagen gegen `SPEC-506`, `SPEC-358`, `SPEC-359`) | kein Widerspruch zu [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b) bis e) |
| Doppelte Kennungen (`THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E`, `SC`, `PERF-GATE`, `SF-E2E`) | keine |
| Beleg-README, `auszug.out` | 96 Stellen, S. 624 und S. 651 vorhanden; ohne Befund |
| Code, Compose, Skripte | im Diff keine; Durchstich-Targets nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nicht verlangt |
| Hard Rules `AGENTS.md` §3.1 bis §3.8 | nicht verletzt |
| Gesucht, nicht gefunden | eine Zone je Mandant am Connector; ein Träger der Zonen-Frage; „früheste der laufenden“ in einem lebenden Dokument; ein Satz, der das Lastenheft ändert |

## Summary

0 HIGH, 3 MEDIUM, 4 LOW, 6 INFO. Die sechs Liefer-Punkte sind im Text erfüllt, die fünfzehn Funde des Reviews
eingearbeitet (F-10 zur Hälfte), das Lastenheft ist unberührt, `make docs-check-host` grün. Offen sind der Weg der Zone
zum Connector (V-1), die Zahl der Liefer-Punkte (V-2) und der Träger der Zonen-Frage (V-3); `make gates` ist nicht
belegt und vor der Closure vom Planner zu fahren. Die DoD-Kästchen setzt der Planner; Closure-Notiz, Register und
Paarungen bleiben offen.
