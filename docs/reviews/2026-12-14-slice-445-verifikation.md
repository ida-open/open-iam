# Verifikations-Report: slice-445 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8). Gefragt ist „Bauen
wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-14-slice-445-review.md`). Es folgt keine weitere Nachschau; dies ist die letzte Prüfung vor der Closure.

**Gegenstand:** slice-445, Zweig `slice-445`, Kopf `8382fadf9`. `main` steht auf `485ee278b` und liegt im Zweig
(Merge-Basis ist `main`). Der Auftrag nennt die Basis `f28487483`; ein Diff gegen sie enthält die Testdateien von
`blf-testing`, die slice-447 mit `main` brachte. Die Prüfung des Diffs läuft darum gegen `main`. Die Nacharbeit zum
Review liegt in `e432702fb` (Merge), `3ada7dd04` (Plan), `5c34c25b8` (KDoc und Tags), `27ab864e1` (Matrix) und
`8382fadf9` (Stempel).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff. Die Läufe unten habe ich selbst gefahren, unter `systemd-run --scope` mit
`MemoryMax` und `timeout`; vor jedem Lauf `free -g` (19 GB verfügbar) und `pgrep -ax make` (je ein fremdes `make`
anderer Slices, nie mehr als eins). Kein `make gates`, kein E2E-Target, kein Docker-Lauf, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `git diff --stat main..HEAD -- ':!docs' ':!stempel'` | 10 Dateien, 686 Zeilen hinzu, 350 weg: acht Testdateien in `blf-catalog`, `blf-process`, `blf-rules`, `blf-security`, dazu `SecurityTest` und das neue `ChainedAuditWriterTest` (Umzug). Kein Hauptcode, nichts unter `tools/repo/solid/`, keine Änderung an `spec/`, `Makefile`, `repo.mk`, `tools/repo/durchstich*`: kein E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 |
| Nur-Kommentare-Vergleich, acht nicht umgezogene Dateien, `main` gegen Kopf (eigenes Wegwerfskript; Kommentare, auch geschachtelte Blockkommentare, außerhalb von Zeichenketten, Raw-Strings und Zeichenliteralen entfernt, Leerzeilen und Einrückung getrimmt) | alle acht gleich (`FreigabenachweisTest` 505/505 Zeilen, `RulePackageCatalogTest` 213, `ProcessKernelTest` 491, `ProcessWorkerTest` 37, `RuleCheckerTest` 329, `AuditCheckpointSignaturesTest` 89, `CommandLedgerTest` 70, `PseudonymEqualityFormsTest` 193) |
| Gegenprobe des Vergleichs | `//` in einem Literal bleibt, Literal `'"'` bleibt, Kommentar fällt; eine geänderte Zeile macht die Listen ungleich |
| Umzug: Basis-`SecurityTest` (752 Zeilen ohne Kommentare) gegen `SecurityTest` (418) + `ChainedAuditWriterTest` (354), `difflib` | Teilfolge; Differenz nur Importzeilen, `package`, Klassenkopf `ChainedAuditWriterTest` und das eigene `tx` des Ziels. Kein Rumpf geändert |
| `make umzugsbilanz` | PASS; Basis `485ee278b`; Fälle der Basis 2309, des Arbeitsbaums 2309; bilanzpflichtig 10, Befunde 0, Hinweise 10 (je „Ziel haelt alles“, zehn Zeilen des Plans) |
| `make solid-check` | Exit 0, 1 Befund, 0 FAIL (`SOLID-ZEIT-01` PASS einer Ausnahme in `TenantModelPolicyTest`, nicht im Diff); keine neue Ausnahme (`tools/repo/solid/` unberührt) |
| `make stempel-check` (zweimal) | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 stempelbaren Einheiten übernommen, die übrigen durch die Stichprobe (`fixtures-solid-check`, `test-blf-persistence-postgresql-jdk25`) gefahren und PASS; keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` ist nicht nötig |
| `make spec-abdeckung-selbsttest` | Exit 0; PASS, 24 Beispiele, 47 Mutationen |
| `git diff --diff-filter=D main..HEAD -- stempel` und gegen `f28487483` | leer: kein Stempel gelöscht; 24 Stempel geändert, keiner neu oder fehlend |
| `git status` | sauber (vor diesem Report) |
| `.harness/state/gates-passed.head` / `.diffsha` | Kopf-Datei `27ab864e1` (= `HEAD~1`; der Stempel-Commit `8382fadf9` schreibt die Dateien des Laufs); `gates-passed.diffsha` = Ausgabe von `tools/harness/working-tree-hash.sh` am jetzigen Arbeitsbaum (`bd45057d…`). Der Gate-Nachweis passt zum Stand |
| `git merge-tree --write-tree HEAD main` | Exit 0, keine Konflikte |
| `make docs-check-host` | siehe Commit-Nachricht und Abschluss unten |

`make spec-abdeckung` habe ich nicht neu gefahren (es führt `make test` aus, schwer; ein fremder Lauf war aktiv).
Belege für die Matrix: `build/spec-abdeckung/faelle.tsv` und `docs/developer/spec-abdeckung.md` entstanden im selben
Lauf (06:44:31), nach dem letzten Quellcommit der Nacharbeit (`5c34c25b8`, 06:44:43 nur als Commit-Zeit; die Datei
trägt schon den neuen Tag `SPEC-457 Nr. 3` am Fall „den Typ eines Feldes nennt die Deklaration des Befehls“);
`git status` ist sauber, die Matrix liegt mit Commit `27ab864e1` nach dem letzten Merge (`e432702fb`) vor.

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Zuordnen: jeder Fall der Gegenstandsliste trägt `@spec` oder steht in §7 mit Grund; Kandidaten abgearbeitet | **am Code erfüllt, §7 offen (Closure)** | 85 Fälle neu getaggt (Zahlen unten); die fünf ausgeschlossenen tragen keinen Tag; die Kandidaten aus §1 tragen ihren Tag (`DECIDE steht nicht im Graph`: `SPEC-461` Nr. 4; `END_ASSIGNMENT`/`ASSIGN_ROLE wiederholt`: `SPEC-401` Nr. 3 c), `SPEC-443` Nr. 6 a) und c), `SPEC-386` Nr. 6). §7 trägt noch die Vorlage |
| 2 | Umzug: zehn Fälle unverändert in `ChainedAuditWriterTest`; `make umzugsbilanz` Exit 0; `make solid-check` Exit 0 ohne neue Ausnahme; je Umzug eine Mutationsprobe | **erfüllt** (Probe: INFO V-2) | zehn Namen und Rümpfe gleich (Vergleich oben); beide Gates selbst gefahren; Mutationsprobe im Review: zwei Mutationen in `ChainedAuditWriter.kt`, 3 von 10 umgezogenen Fällen rot |
| 3 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit nach dem letzten Merge | **erfüllt, nicht neu gefahren** | siehe oben; Implementer meldet Exit 0, Matrix und Messdatei stimmen mit dem Stand überein |
| 4 | `make gates` grün; Stempel committet; `make stempel-check` ohne Einheit ohne gültigen Stempel; `make umzugsbilanz` ohne Wegfall | **erfüllt** | Gate-Nachweis zum Stand passend (oben); `make stempel-check`, `make umzugsbilanz` selbst grün; kein Stempel gelöscht |
| 5 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-14-slice-445-review.md`; F-1 bis F-6 unten |
| 6 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | nur Testkommentare, ein Umzug in Testquellen, Matrix, Stempel, Plan, Review |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 8 | Beobachtungs-Register fortgeschrieben; §7 nennt Beleg oder Ausgang | offen (Closure) | nichts unter `docs/plan/planning/observations/` im Diff |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten |
| 10 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Laufs |

**DoD gegen „Ausdrücklich NICHT“ (§1) und Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1 ausschließt. Es gibt
keine neuen Fälle und keine geänderten Assertions (Nur-Kommentare-Vergleich), keinen Tag für die fünf Ausschlüsse,
keine neuen Sätze der Spezifikation (`spec/` unberührt), keinen strengen Modus und keine Formprüfung in `make gates`,
kein Umbenennen (zehn Fälle ziehen mit gleichem Namen, `make umzugsbilanz` PASS). Der Umzug ist der in §1 und §3
ausdrücklich zugelassene eine. slice-442 (`POL CT 20`) und slice-444 (`EventTriggerTest` ohne payload) sind
eingehalten.

---

## Zahlen

Eigener Messbefehl (Wegwerfskript, Zählung der Fälle mit `@Test`, `@ParameterizedTest`, `@TestFactory` je Datei in
`src/test`; Tag zählt, wenn das KDoc unmittelbar davor oder das KDoc der Klasse `@spec` führt), gegen `main` und gegen
den Kopf; dazu `build/spec-abdeckung/faelle.tsv` (`awk -F'\t' 'index($1,"blf/core/<modul>/")==1 && $5!="Contract"'`,
eindeutige Paare Datei und Fall, Spalte 4 ≠ `-`).

| Modul | Fälle | ohne Tag, `main` (Fall-KDoc) | ohne Tag, Kopf | mit Tag laut `faelle.tsv` |
|---|---|---|---|---|
| `blf-rules` | 18 | 18 | 0 | 18 |
| `blf-catalog` | 163 | 43 (27 davon trägt ein Klassen-Tag, 16 echte Lücken) | 29 (27 Klassen-Tag, 2 echte: `SchemaQueryTest` „maxAttempts unter 1“, `SnapshotFormTest` „derive kopiert die enumValues“) | 161 |
| `blf-process` | 22 | 18 | 1 (`EventTriggerTest` „ein Inhalt ohne payload“, slice-444) | 21 |
| `blf-security` | 54 | 38 | 2 („POL CT 20“, slice-442) | 52 |

Neu getaggt 18 + 14 + 17 + 36 = **85** (Differenz 117 − 32 = 85 an den Fall-KDocs; 16 + 18 + 18 + 38 = 90 Lücken vor
dem Slice, wie Plan §1 — „257 Fälle“ stimmt: 18 + 163 + 22 + 54). Die fünf ausgeschlossenen Fälle sind genau die in §1
genannten. Plan §1, §3 und DoD sind gleich; §3 nennt „87 Fälle ohne Tag in neun Dateien“ (85 + zwei POL CT).

---

## Ausgang je Befund des Reviews

Gelesen am Diff `87ed60c15..HEAD` und an den Stellen in `spec/specification.md`, nicht aus einem Bericht des
Implementers.

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 (MEDIUM) `RulePackageCatalogTest` „ohne Berechtigung …“ | **behoben, Frage offen** | KDoc sagt jetzt: Der Fall prüft `ACCESS_DENIED` ohne Wirkung, im Audit steht allein das Ereignis der Übergabe; der Stand-In wirft eine einfache `BlfException`; das `REJECTED`-Ereignis, das `SPEC-041` e) und h) nennt („eine Abweisung trägt `outcome = REJECTED` und `reasonCode`“), prüft der Fall nicht; der Code erfasst es über `AuditedAuthorizationRejection` (kommt in `ObjectComponent` und `RulePackageCatalog` vor). Der Tag trägt nur `SPEC-041 g) (4)`. Der Name des Falls („… und kein Ereignis“) bleibt (umbenennen wäre ein Wegfall für `make umzugsbilanz`). Offen: ob das Ereignis der Abweisung gilt, ist Sache des Architects (§6 unten) |
| F-2 (LOW) `RuleCheckerTest` TEXT/UUID | **behoben** | KDoc nennt, dass `identityId` unter der eigenen Deklaration `TEXT` ist, die Spezifikation `UUID` (`SPEC-462` Nr. 4: „`identityId` … vom Typ `UUID`“ gelesen); Tag `SPEC-457` Nr. 3 („Prüfung gegen `ProcessDeclarations`“) neu |
| F-3 (LOW) `SecurityTest` Log-Handler | **behoben** | beide Fälle (Abweisung inaktiver Identität, Provider-Ausfall) tragen denselben Ist-Hinweis (OBS-CT-03: „keine Ausnahme, keine Blockade“ gilt für den Empfänger des Ports, nicht für den JDK-Handler); das Ist ist an der Stelle als Ist ausgewiesen |
| F-4 (LOW) Plan-Wortlaut Reihenfolge | **behoben** | Plan §3: „Planänderung zur Reihenfolge: Wortlaut davor … Grund …; die Historie führt die Reihenfolge, wie sie war“; passt zu `git log` (`879c170b3` Tags vor `4b85ee3a9` Umzug) |
| F-5 (INFO) Tag `SPEC-352 Nr. 1` | **behoben** | Tag lautet `SPEC-352 Nr. 1 installationId statt tenantId`; `SPEC-352` Nr. 1 nennt „Felder nach `SPEC-123` mit `installationId` an der Stelle von `tenantId`“: der Zusatz nennt, was der Fall prüft |
| F-6 (INFO) drei Fälle fixieren Ist | **behoben (KDoc)** | `Laufzeitabbrueche …` (Feldwerte `ABORTED`, `code` ohne Wert), `Konflikte vor und nach Replay-Umschalten …` (`ADVANCE` auf `SHARED`), `der Graph einer alten Definition bleibt lesbar` tragen je einen Absatz „gilt so im Code; die Spezifikation nennt …“ |

Die Klasse „Ist-Hinweis falsch oder fehlt“ (Review F-1 bis F-3) ist in `5c34c25b8` an allen neun Dateien nachgezogen
(geändert: `RuleCheckerTest`, `RulePackageCatalogTest`, `ProcessKernelTest`, `SecurityTest`,
`ChainedAuditWriterTest`; die
übrigen vier unverändert in `5c34c25b8`); der Review verlangte die Abdeckung aller
neun, und ich habe in meiner Stichprobe keinen weiteren Fall dieser Klasse gefunden.

## Stichprobe der Tags gegen die Spezifikation (selbst gelesen, zehn Stellen)

| Fall | Tag, Hinweis | Gelesene Stelle | Urteil |
|---|---|---|---|
| `RuleCheckerTest` „DECIDE steht nicht im Graph …“ | `SPEC-462` Nr. 3 und Nr. 4, `SPEC-461` Nr. 4; Hinweis: Graph führt berechnete Attribute (`SPEC-461` Nr. 2 b)), DECIDE schreibt nichts | `SPEC-461` Nr. 2 b): „Der `dependencyGraph` folgt allein aus den `attr`-Knoten und ihren Pfaden“ | trägt; Hinweis stimmt zum Wortlaut |
| `RuleCheckerTest` „den Typ eines Feldes nennt die Deklaration des Befehls“ | `SPEC-457` Nr. 3, `SPEC-462` Nr. 4, `SPEC-401` Nr. 1 a); Hinweis TEXT/UUID | `SPEC-462` Nr. 4 (Typen der Felder), `SPEC-457` Nr. 3 (Prüfung gegen `ProcessDeclarations`) | trägt; Abweichung benannt |
| `ProcessKernelTest` `END_ASSIGNMENT wiederholt unter SHARED …` | `SPEC-401` Nr. 3 c), `SPEC-443` Nr. 6 a) und c), `SPEC-386` Nr. 6; Hinweis: Sperrmodi je Versuch gelten so im Code | `SPEC-386` Nr. 6 (Rechtezähler zuerst, Sperre vorab bestimmt, Neubeginn bei Abweichung), `SPEC-443` Nr. 6 (Wiederholung liefert das erste Ergebnis, Felder je Versuch neu) | trägt; Hinweis stimmt |
| `ProcessKernelTest` `ASSIGN_ROLE wiederholt ohne zweiten Handler …` | gleiche Tags und gleicher Hinweis | wie oben | trägt (INFO V-3: wortgleicher Absatz an zwei Fällen) |
| `ProcessKernelTest` Umschalten `ADVANCE` auf `SHARED` | `SPEC-441` Nr. 2 e), `SPEC-386` Nr. 6; Hinweis „Umschalten nennt die Spezifikation nicht“ | `SPEC-386` Nr. 6 („bestimmt sie vorab …, beginnt bei einer Abweichung neu“) | trägt; Hinweis zutreffend |
| `RulePackageCatalogTest` „ohne Berechtigung …“ | `SPEC-041 g) (4)`; Hinweis zu `REJECTED` | `SPEC-041` e), h) (Abweisung als Ereignis mit `outcome = REJECTED`) | trägt, F-1 geschlossen |
| `ChainedAuditWriterTest` „Richtlinienänderung trägt je Kette ihren Geltungsraum …“ | `SPEC-352 Nr. 1 installationId statt tenantId` | `SPEC-352` Nr. 1 | trägt |
| `ProcessWorkerTest` (zwei Fälle) | `SPEC-454` Nr. 7 und Nr. 4, `SPEC-462` Nr. 6 e); Aufräumausfall hält die reguläre Arbeit nicht an | `SPEC-486`-Tabelle: `PROCESS_STEP` (`SPEC-454` Nr. 7), `PROCESS_WAKE` (Nr. 4), `PROCESS_CLEANUP` (`SPEC-462` Nr. 6 e)) | Nummern gegen die Tabelle gelesen, Rümpfe nicht Zeile für Zeile; der Review las sie (Abweichungstabelle) |
| `ProcessKernelTest` aktive Mandanten | `SPEC-486` Nr. 1 a); KDoc nennt das Ist | `SPEC-486`-Kopf (`ALL_TENANTS`) | Hinweis nennt das Ist, keine erfundene Nummer |
| `RuleCheckerTest` „der Graph einer alten Definition bleibt lesbar“ | `SPEC-462` Nr. 1 a); Hinweis „Zulassung bei der Paketübergabe, nicht das Lesen“ | `SPEC-462` Nr. 1 a) („Zulassung bei der Paketübergabe“, Nachfolgefassung bei aktiven Fassungen) | trägt; Hinweis passt |

Kein Tag nennt mehr, als sein Rumpf prüft, in dieser Stichprobe.

---

## Plan gegen Code

| Plan | Code | Urteil |
|---|---|---|
| Nur Kommentare und KDoc in Testquellen der vier Module (§1, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5) | Nur-Kommentare-Vergleich acht Dateien gleich; `SecurityTest` + `ChainedAuditWriterTest` Teilfolge der Basis | erfüllt |
| Ein Umzug: zehn Fälle samt Helfern `draft`, `identityChanges`, `sourceAndTargetChanges`, Namen und Rümpfe unverändert, im selben Paket | `ChainedAuditWriterTest.kt` neu; Differenz nur Klassenkopf, Importe, eigenes `tx` | erfüllt |
| Tabelle `### Fall → Ziel`: zehn Zeilen | zehn Zeilen; `make umzugsbilanz` meldet zehn Hinweise „Ziel haelt alles“ und 0 Befunde | erfüllt |
| Planänderung: Umzug nach den Tags, Schwelle bleibt, keine Ausnahme | `879c170b3` Tags, `4b85ee3a9` Umzug; `tools/repo/solid/` unberührt; `make solid-check` Exit 0 | erfüllt |
| Keine Spec-Änderung, kein Hauptcode | Diff ohne `spec/` und `src/main` | erfüllt |
| Stempel der berührten Einheiten durch den Lauf | 24 Stempel geändert, keiner gelöscht; `make stempel-check` grün | erfüllt |
| Matrix nach dem letzten Merge neu erzeugt | `27ab864e1` nach `e432702fb` | erfüllt |

---

## Befunde

| ID | Kategorie | Befund |
|---|---|---|
| V-1 | INFO | Wand `ProcessKernelTest`: ab der Zeile `class …` bis Dateiende 567 Zeilen, Spielraum unter `MAX_LINES_PER_CLASS` (600) **33** (der Review maß vor `5c34c25b8` 555). Die nächste Nacharbeit mit KDoc an dieser Klasse bricht `make solid-check`; Träger vor Zeile 33 |
| V-2 | INFO | DoD Nr. 2 „je Umzug eine Mutationsprobe, die den umgezogenen Fall rot macht“: der Review belegt 3 von 10 Fällen rot (Kettenwurzel, Geltungsraum, Versiegelung). Ich lese „je Umzug“ als je Umzug, nicht je Fall; sonst fehlt der Beleg für sieben Fälle. Die Closure-Notiz nennt, wie sie es liest |
| V-3 | INFO | Wortgleicher Ist-Hinweis an zwei Fällen von `ProcessKernelTest` (`END_ASSIGNMENT` und `ASSIGN_ROLE`); driftet bei einer Änderung auseinander. Kein Fehler |
| V-4 | INFO | Fallname „ohne Berechtigung keine Wirkung **und kein Ereignis**“ steht gegen `SPEC-041` e) und h), das KDoc sagt es. Der Name bleibt wegen `make umzugsbilanz`; erledigt sich mit der Antwort des Architects (F-1) |
| V-5 | INFO | Die Zahl „46 von 48“ übernommener Einheiten wechselt mit der Stichprobe; belegt ist das Ergebnis `Selbstprobe und Stempel gueltig` |

Keine Auflage nach DoD, Plan, ADR oder Hard Rule.

## Offene Punkte für die Closure (benannt, nicht entschieden)

1. **F-1, Architect:** Gilt das `REJECTED`-Ereignis einer Abweisung ohne Berechtigung? `SPEC-041` e) und h) nennen es,
   der Code erfasst es, der Fall prüft es nicht (Stand-In wirft `BlfException`). Träger: neuer Fall oder Entscheidung
   im Architect-Slice (nicht in diesem Slice, §1: keine neuen Fälle).
2. **Abweichungen** (jeweils im KDoc als Ist benannt, ohne Satz der Spezifikation oder gegen ihn): `INSTALLATION_ID`
   (`FreigabenachweisTest`: `IllegalArgumentException` gegen `INSTALLATION_CONFIGURATION_INVALID`, `SPEC-354`), aktive
   Mandanten (`SPEC-486` Nr. 1 a)), `ProcessWorkerTest` (Aufräumausfall), Long-Darstellung (`SPEC-222` Nr. 2 c),
   `IllegalArgumentException`), I-JSON und Geltungsraum (`SPEC-441` Nr. 2 g), `SPEC-314` Nr. 4 b)), TEXT/UUID
   (`SPEC-462` Nr. 4), Feldwerte des Abbruchs, Umschalten der Sperre, Lesen einer gespeicherten Definition, werfender
   Log-Handler. Je Abweichung ein Träger (Architect oder Folge-Slice), den §7 nennt.
3. **Wand `ProcessKernelTest`:** Spielraum 33 Zeilen (V-1).
4. **`PseudonymEqualityFormsTest` und „POL CT 20“** → slice-442; **`EventTriggerTest` „ein Inhalt ohne payload“** →
   slice-444; **`SchemaQueryTest` und `SnapshotFormTest`** zu Recht ohne Tag.
5. **Risiken aus §6:** (a) „Tag zählt einen Fall für eine Festlegung, die sein Rumpf nicht prüft“: *eingetreten und
   behoben* (F-1, F-2, F-5 des Reviews). (b) „Eingang vieler Einheiten“: *entfallen* (`make gates` fuhr sie, Stempel
   committet, `make stempel-check` grün). (c) „Matrix veraltet nach Merge“: *entfallen* (neu erzeugt nach `e432702fb`).
6. §7 trägt noch die Vorlage; Closure-Notiz, Lerneintrag (Klasse „Ist-Hinweis falsch oder fehlt“ kehrt in
   slice-418, slice-419, slice-447 und hier wieder), Beobachtungs-Register und Wellen-Closure stehen aus.

---

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 5 |

**Gleiche Klasse wie in der Vorrunde:** keine neue Fundklasse nach der Nacharbeit; die Klasse „Ist-Hinweis falsch oder
fehlt“ des Reviews ist geschlossen und in der Stichprobe nicht wieder aufgetreten. Eine dritte Nachrunde entfällt.

## Verdikt

**Erfüllt.** Der Diff ist, was der Plan sagt: Kommentare und KDoc in Testquellen von vier Modulen (Nur-Kommentare-
Vergleich mit Gegenprobe) und der eine genehmigte Umzug von zehn Fällen, mit gleichen Namen und Rümpfen. `make
umzugsbilanz`, `make stempel-check`, `make solid-check` und `make spec-abdeckung-selbsttest` sind grün, kein Stempel
gelöscht, der Arbeitsbaum sauber, der Gate-Nachweis passt zum Stand, `git merge-tree` meldet keine Konflikte. Die
Zahlen stimmen (85 neu getaggt, fünf ausgeschlossen, 90 Lücken vor dem Slice, 257 Fälle). Die sechs Befunde des
Reviews sind geschlossen; F-1 bleibt als Frage an den Architect offen. Offen sind allein Punkte der Closure (§7,
Lerneintrag, Register, Wellen-Closure).
