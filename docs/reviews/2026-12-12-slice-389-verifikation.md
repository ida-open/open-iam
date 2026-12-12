# Verifikation: slice-389 — 2026-12-12

**Gegenstand:** slice-389 „Durchstich in die E2E-Targets überführen“ (wave-012), Zweig `slice-389`, Stand
`d1971c3f6` auf der Basis `e05e25732`. Der Stand enthält die Nacharbeit zum Review (`ad798948f`, `9089d4add`,
`b74d59c73`, `d1971c3f6`). Der Stand von `main` nach `e05e25732` (Übernahme von slice-344) ist noch nicht hineingemergt.

**Prüfgrundlage:** DoD, §1, §3 (samt „Plan des Laufs“), §4 mit „Ergebnis zu R-8“ und den akzeptierten Negativen, §6
des Plans; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 c), Nr. 4, Nr. 6, §Übergang
Schritt 7; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md);
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md);
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md);
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md); `SPEC-542` Anm. 10 Nr. 1, 5, 6, 7, 9 und 11, `SPEC-540`
Anm. 9, `SPEC-513` Anm. 6, `SPEC-054`, `SPEC-088`; das Review von slice-389 mit F-1 bis F-5 und I-1 bis I-4.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Läufe liefen im Arbeitsbaum des Zweigs auf `d1971c3f6`; vorher zeigte `pgrep -ax make` keinen Lauf.

- **V-AB, `make durchstich-abdeckung`** (Restrisiko des Implementers, das Skript war nach der Umbenennung allein mit
  `bash -n` geprüft): mit `MemoryMax=8G` und `timeout 1500`, Exit 0. Davor liefen `make test` (46 von 48 Einheiten
  übernommen, zwei als Stichprobe) und `make contract-test` („Status PASS, 556 Faelle PASS“). Dann je mit eigener
  Testumgebung die drei Integrationseinheiten aus ihrer Hülle, `e2e-embedded`, `keycloak-e2e-embedded-keycloak` und
  `keycloak-e2e-embedded-ganzer-weg`. Die Ausgabe endet mit „Stand d1971c3f6… (sauber), 22 Module, 604 s“.
  `bericht.tsv` nennt „6 testumgebung, 22 make-test“ Messdateien und die Spalten `zeilen_testumgebung` und
  `zweige_testumgebung`; die drei Auswertungen heißen `roh-testumgebung.txt`, `roh-test.txt` und `roh-vereinigt.txt`.
  Die JUnit-Berichte dieses Laufs zählen 171 Fälle in `durchstichTest`, 12 in `keycloakTest` und 1 in
  `ganzerWegTest`, ohne Fehler und ohne übersprungene. Danach meldet `git status` keine geänderte Datei, auch nicht
  unter `stempel/`. Es lief kein Container mehr. Zurückzusetzen war nichts.
- **`make stempel-check`** mit `MemoryMax=4G`, Exit 0, „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit steht mit „ohne Stempel“ oder „Stempel ungueltig“ in der Ausgabe.
- **Zählung** des Quellsatzes und Abgleich mit der Inventur aus slice-383, siehe §Vollständige Umstellung.
- **`make help`** gegen die Tabelle in `SPEC-542` Anm. 10 Nr. 1.
- **`git grep`** über die lebenden Dokumente, siehe F-3 und V-1.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `gates5.log` (21:06, nach `d1971c3f6`): Die Kette läuft durch bis `stempel-check: Selbstprobe und Stempel gueltig`;
  `contract-test` mit „Status PASS, 556 Faelle PASS“, `umzugsbilanz` mit „bilanzpflichtig 0, Befunde 0“.
  `.harness/state/gates-passed.head` im Arbeitsbaum nennt `d1971c3f6`.
- `e2e1.log` und `kc1.log` (20:16 und 20:19, nach `132ac52b0`): `make e2e-embedded` und beide Läufe von
  `make keycloak-e2e-embedded` mit `BUILD SUCCESSFUL`. Seitdem ändert der Zweig keinen Auslöser nach `SPEC-542`
  Anm. 10 Nr. 7; `9089d4add` ändert allein `tools/repo/durchstich-abdeckung.sh`, das kein E2E-Target ruft.
- `it1.log`: `make integration-test` mit zwei Generator- und drei Integrationseinheiten `PASS`.
- `mut/A.log` bis `mut/C.log`: Je Mutation der Verdrahtung in `Basiskomposition` wird der Fall der Zeile aus
  slice-403 rot („171 tests completed, 2 / 1 / 3 failed“, `durchstichTest FAILED`). `mut/D.log` (ohne
  `integrationTest` unter den gemessenen Tasks) steht als Beleg des Exit 2 im Review (I-2).

Nicht gefahren habe ich `make gates`, `make e2e-embedded` und `make keycloak-e2e-embedded` einzeln und
`make integration-test` (`.claude/agents/verifier.md` in der Fassung dieses Zweigs).

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 MEDIUM | **Behoben.** `SPEC-542` Anm. 10 Nr. 1 hat eine Lesart: „Szenario, das ein **bestehendes** eigenes Target hat“, und ein Fall mit Szenario-Kennung eines noch nicht bestehenden Targets läuft hinter dem bestehenden E2E-Target seiner Komposition, für die Basiskomposition `make e2e-embedded`; der Slice, der jenes Target bringt, zieht ihn um. §4 nennt das als akzeptiertes Negativ mit `TenantPolicyGraphDurchstichTest` als Beispiel. Die Historie-Zeile nennt weder ADR noch Slice. | `ad798948f`; `spec/specification.md` · „Gehört die Szenario-Kennung eines Falls zu einem Target der Tabelle, das noch nicht besteht“ |
| F-2 MEDIUM | **Behoben, die ganze Klasse.** Ich habe alle elf Dateien unter `harness/sensors/` und §Sensors von `harness/README.md` gegen `repo.mk` und `make help` gelesen. `contract-test.md` nennt Integrationseinheiten und bestehende E2E-Targets, `durchstich-abdeckung.md` begründet „ohne Pflichtlauf“ mit [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 4, `integration-test.md` nennt `make keycloak-e2e-embedded` und „umgestellt“ für die Persistenz, `durchstich.md` beschreibt `make e2e-embedded` mit Tag-Ausschluss und Bindung an Nr. 1 c) und Nr. 4 b) und c). Kein Satz der übrigen Dateien (`architecture-check`, `solid-check`, `coverage-check`, `umzugsbilanz`, `skalierungsmessung`, `environment-check`, `docs-check`) nennt ein entferntes Target, „Durchstich“ als Prüfinstanz oder den Übergang. §Sensors führt `make e2e-embedded`, `make keycloak-e2e-embedded` und `make durchstich-abdeckung` mit den Läufen, die die Targets fahren. | `9089d4add`, `d1971c3f6`; `grep` über `harness/` |
| F-3 LOW | **Teilweise behoben — dieselbe Klasse bleibt an fünf Stellen (V-1).** Die 36 Pläne in `open/` und die Anleitungen unter `docs/user/` und `docs/referenzanwendung/` sind nachgezogen; kein Treffer auf `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` in lebenden Dokumenten außer Protokoll (`[x]`-Zeile in CO-002, abgeschlossene Carveouts) und §4 dieses Plans. Offen bleiben umschriebene Nennungen der abgelösten Pflicht in zwei Plänen und zwei Wellen. | `b74d59c73`; V-1 |
| F-4 LOW | **Behoben.** Nr. 9 endet mit der Bedingung der vollständigen Umstellung und „ein später in den Quellsatz der E2E gelegter Fall anderer Bindung macht sie nicht rückgängig; er gehört in seine Stufe nach Nr. 1“; beide Übergangssätze sind entfallen. | `ad798948f` |
| F-5 LOW | **Behoben.** Die Zeile `make e2e-embedded` bindet [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md). | `harness/README.md` §Sensors |
| I-4 INFO | **Behoben.** Spalten `zeilen_testumgebung`/`zweige_testumgebung`, Datei `roh-testumgebung.txt`, Ausgabe „Zeilen Testumgebung“; Sensor-Beschreibung und `SPEC-540` Anm. 9 Nr. 6 sprechen von den „Läufen mit Testumgebung“. | `9089d4add`; V-AB |

## Vollständige Umstellung (`SPEC-542` Anm. 10 Nr. 9)

Die Bedingung hält diese Verifikation (Nr. 9, Nr. 11). Sie ist erfüllt:

- **Jeder Fall nur E2E.** Der Quellsatz `referenzanwendung/src/durchstich/` hat 44 Klassen mit 184 Fällen
  (`@Test`, `@TestFactory`, `@ParameterizedTest`). Gegen die Inventur aus slice-383 gezählt: Die 31 Klassen ohne
  Zuwachs haben genau ihre Zahl „E“ (98), die Summe „E“ der Inventur ist 153, und die 13 übrigen Klassen weichen genau
  um die Zuwächse der Tabelle in §3 ab (23 aus slice-395, 3 aus slice-403, 2 aus slice-385, 1 aus slice-394, 1 aus
  slice-399, 1 neu mit slice-400). Keine Klasse der Inventur mit „E“ fehlt im Quellsatz; jede Klasse, die nur Unit
  oder Integration trug, ist aus ihm verschwunden. Den Ausnahmefall „d migrate erhaelt alte Auftraege …“ führt §2 als
  E2E.
- **Jeder Fall hinter einem bestehenden Target.** Tags stehen allein auf Klassenebene: `keycloak` an
  `KeycloakDurchstichTest` (12 Fälle), `ganzer-weg` an `GanzerWegTest` (1 Fall). `durchstichTest` schließt beide aus,
  `keycloakTest` und `ganzerWegTest` schließen je einen ein, alle drei lesen `durchstich.output.classesDirs`. Kein
  `@Disabled`, `@Nested`, `@Enabled…`/`@Disabled…` oder `Assumptions` im Quellsatz. Die JUnit-Berichte im Arbeitsbaum
  zählen 171 + 12 + 1 = 184 Fälle, 0 Fehler, 0 übersprungen.
- **Jedes Target in `make help` hat einen Fall, keine Stubs.** `make help` nennt von der Tabelle in Nr. 1 allein
  `e2e-embedded` und `keycloak-e2e-embedded`. Beide rufen reale Skripte (`tools/repo/durchstich.sh`,
  `tools/repo/durchstich-keycloak.sh keycloak` und `… ganzer-weg`), keines endet mit einem festen Exit.
  `make e2e-abdeckung` ist kein Target der Tabelle, sondern das Werkzeug-Fragment `harness/mk/e2e-abdeckung.mk`
  aus dem Bootstrap, das eine Sicht erzeugt und keinen Fall fährt.
- **`make e2e-embedded` besteht**, und die Zeile „Vollständige Umstellung“ steht auf `erfolgt`.

## Entscheidungs-Konformität

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 c), §Übergang Schritt 7 | Konform. Der Rest des Quellsatzes ist E2E hinter Targets der Spezifikation; die Matrix im Bericht teilt der Plan an slice-390 ab (§1), was §Übergang („die Schnitte darf er teilen“) zulässt und die Definition der vollständigen Umstellung nicht berührt. |
| [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) bis c) | Konform. Die Träger `.claude/agents/verifier.md`, `.claude/agents/planner.md`, `.claude/commands/implement-slice.md` und `.claude/commands/close-welle.md` nennen die bestehenden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1 statt einer Liste, ohne Übergangsregel; die gestrichene Stufenregel in `implement-slice.md` trug als Trigger die vollständige Umstellung. |
| [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 | Konform. `make durchstich-abdeckung` misst die Integrationseinheiten aus der Hülle von `make test` und die Läufe der E2E-Targets; die Generator-Einheiten sind kein Gegenstand (`SPEC-540` Anm. 9 Nr. 1). Der Agent hängt an `integrationTest` allein mit `openiam.durchstich.abdeckung` und ohne `openiam.stempel.lauf`, also nie in `make test`. |
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 | Konform. `make coverage-check` liest allein die Herkunft aus `make test`; V-AB lässt `stempel/` unverändert. |
| [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) | Konform. Kein Fall wechselt Quellsatz oder Projekt; `umzugsbilanz` meldet 2017 Fälle auf beiden Seiten, bilanzpflichtig 0. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 2 und Nr. 5 | Konform. Beide E2E-Targets sind „KEIN Gate“, `make gates` bleibt ohne Docker für Tests; das Release fährt nach `SPEC-542` Anm. 10 Nr. 6 d) jedes Target der Tabelle. |
| Ergebnis zu R-8 (§4) | Konform. Die Präzisierung steht in Nr. 1 und Nr. 9, die Durchstich-Targets sind aus Tabelle und Auslösern entfernt, Nr. 7 nennt die Skripte mit ihren Targets. Lastenheft unberührt. |
| Hard Rules | Kein `@Suppress` im Diff; kein `SPEC-*`/`ARC-*` in den Commit-Nachrichten; kein `git mv` im Zweig; die drei Historie-Zeilen der Spezifikation nennen weder ADR noch Slice. |

## DoD

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| 1 E2E-Targets | **Erfüllt.** Alle 184 Fälle sind E2E und laufen hinter `make e2e-embedded` oder `make keycloak-e2e-embedded`. Jede Klasse der Inventur mit anderer Stufe hat den Quellsatz verlassen. Die Durchstich-Targets sind aus `repo.mk` entfernt, die Skripte gehen in den E2E-Targets auf. Kein Dokument außerhalb von `docs/plan/` und der Historie nennt sie als Pflicht. **Offen für die Closure:** Der Abgleich gehört nach §7; heute steht er in §3, „Plan des Laufs“. | §Vollständige Umstellung; F-3 |
| 2 Träger | **Erfüllt.** `close-welle.md` Schritt 1 folgt Nr. 4 c). `implement-slice.md` und `verifier.md` folgen Nr. 4 a) und b), beide ohne Übergangsregel. Alle nennen die bestehenden E2E-Targets nach Nr. 1. §Sensors und die Sensor-Beschreibungen nennen die E2E-Targets. Den Gegenstand nach Nr. 6 hat `make durchstich-abdeckung`, belegt durch V-AB. Zur Spannung zwischen `verifier.md` und `SPEC-542` Anm. 10 Nr. 11 siehe V-2. | Diff `.claude/`, `harness/`; V-AB |
| 3 Beleg | **Closure-Pflicht, noch offen.** Vorbelege liegen vor: `e2e1.log` und `kc1.log` mit Exit 0 nach `132ac52b0`, V-AB mit 184 grünen Fällen auf `d1971c3f6` und gültige Stempel (`make stempel-check`). Der Closure-Stand liegt erst nach dem Merge von `main` vor. Die Dauer der E2E-Targets zusammen und die des Aggregats mit lauter ungültigen Stempeln fehlen in §7 noch. | Nachtrag N-2 |
| 4 Befund R-8 | **Erfüllt.** `make help` nennt `e2e-embedded` und `keycloak-e2e-embedded` und kein anderes Target der Tabelle. Jeder Fall läuft hinter einem der beiden. Nr. 9 steht auf `erfolgt`. | §Vollständige Umstellung |
| 5 `make gates`, Läufe der Closure | **Auf `d1971c3f6` grün** (`gates5.log`, `gates-passed.head`). Die E2E-Targets und der Beleg mit Commit gehören zur Closure, auf dem Stand nach dem Merge von `main`. Die Stempel sind gültig, Nr. 4 a) ist erfüllt. | `gates5.log`; `make stempel-check` |
| 6 Review | **Erfüllt.** `docs/reviews/2026-12-12-slice-389-review.md` liegt vor. Die Nachschau oben deckt F-1 bis F-5 und I-4 ab. | `e7a90d1fb` |
| 7 Doku-Update | **Erfüllt.** README, README.de, `docs/developer/bauen-und-testen.md`, `docs/user/eigenen-adapter-schreiben.md`, `docs/referenzanwendung/` und die KDoc in `KeycloakTarget.kt` sind nachgezogen. | Diff |
| 8 bis 11 Closure-Notiz, Register, Risiken, Paarungen | **Closure-Pflicht.** §7 ist leer, und die fünf Risiken in §6 haben noch keinen Ausgang. | — |

Abgleich der DoD mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“: Keine Zeile sagt einen Bericht nach
`SPEC-089`, ein drittes E2E-Target, Szenario-Kennungen oder ein Release-Gate zu. „Alle E2E-Targets“ in Punkt 3 meint
nach der Präzisierung in Nr. 1 die bestehenden. Das ist kein Befund an der DoD.

## Plan gegen Code

Die Datei-Tabelle in §3 deckt den Diff. Abweichungen gibt es nur an zwei Stellen, beide durch die Nacharbeit zum
Review gedeckt:

- `harness/sensors/contract-test.md` steht nicht in §3. Geändert wurde es für F-2, und das Review hat das verlangt.
- Die Pläne in `open/` bekommen außer den Target-Namen auch die umschriebene Pflicht („die bestehenden E2E-Targets“
  statt „die drei Durchstiche“). Das ist F-3. §3 nennt dafür allein „reiner Text“.

Die Zusagen in §3, „Plan des Laufs“, halten:

- Der Quellsatz behält seinen Namen.
- `BetreibergebundenesKeycloakZielTest` bleibt in `make e2e-embedded`.
- Die Skripte behalten ihre Namen. Nr. 7 nennt sie mit ihren Targets.
- Der Messlauf nach Nr. 6 läuft wie geplant, belegt durch V-AB.
- `blf_record_values` ist unverändert. Das Risiko dazu steht in §6.
- Die Gegenproben A bis C zur Verdrahtung sind rot.
- D belegt Exit 2 ohne `integrationTest`.
- Den roten zweiten Lauf von `make keycloak-e2e-embedded` belegt die Stub-Probe des Reviews (I-1).

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Adressat |
|---|---|---|---|---|---|
| V-1 | LOW | **Klasse „Abgelöste Pflicht in umschriebener Nennung“ (F-3), zum zweiten Mal.** Die Korrektur nach dem Review deckt `open/` bis auf zwei Pläne und keine Welle. (a) slice-279 und slice-280 verlangen in der DoD, dass die Verifikation „die drei nach der ADR erforderlichen Durchstiche“ nennt ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)). (b) wave-011 nennt als Closure-Kriterium „die Durchstiche laufen auf dem Stand grün, der die letzte Untergrenze anhebt“. Ihr Trigger-Audit misst „die drei Durchstich-Targets zusammen“ (Trigger von [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md)); nach dem Merge gibt es diese Targets nicht mehr, gemeint sind die bestehenden E2E-Targets. (c) wave-012 sagt in §5: „deren Pläne nennen in der DoD noch die drei Durchstiche“. Das stimmt nach `b74d59c73` nicht mehr, ausgenommen slice-344. Nach der Regel seit slice-330 genügt hier keine Einzelkorrektur. Verlangt ist die vollständige Abdeckung: jede Nennung von „Durchstich“ oder „Durchstiche“ als Pflichtlauf, Messgröße oder Closure-Kriterium in `open/`, `next/` und den Wellen-Dateien. Kein Verhalten hängt daran; die Träger in `.claude/` sind maßgeblich. | Plan §2 Punkt 1; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 | `docs/plan/planning/open/slice-279-…` · „die drei nach der ADR erforderlichen Durchstiche“; `slice-280-…` ebenso; `docs/plan/planning/wave-011-testabdeckung.md` · „die Durchstiche laufen auf dem Stand grün“ und „die drei Durchstich-Targets zusammen über 20 Minuten“; `docs/plan/planning/wave-012-teststufen.md` · „deren Pläne nennen in der DoD noch die drei Durchstiche“ | Implementer, vor der Closure oder mit ihr |
| V-2 | LOW | **I-3 bestätigt: `verifier.md` und `SPEC-542` Anm. 10 Nr. 11 widersprechen sich, und der Diff hat beide neu geschrieben.** Nach Nr. 11 hält die Verifikation die Pflichtläufe nach Nr. 6. Nach Nr. 6 b) und [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) laufen die E2E-Targets „auf dem Stand der Verifikation“. `verifier.md` dagegen sagt, die Verifikation fahre sie nicht und verlange keinen Beleg; sie liefen an der Closure auf dem Stand, der nach `main` geht. Gewicht: Keine Schutzwirkung fällt aus, denn die Closure fährt die Targets auf einem jüngeren Stand. Unklar ist allein, wer den Beleg hält und an welchem Stand. Das bestand mit den Durchstichen vor dem Diff genauso. Die Spezifikation steht über `.claude/`. Wörtlich gelesen verlangt sie hier mehr, als der Träger tut. Die Bedingung der vollständigen Umstellung hält diese Verifikation; die Pflichtläufe nicht. | `SPEC-542` Anm. 10 Nr. 6 b), Nr. 11; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) | `spec/specification.md` · „hält kein Gate, sondern die Verifikation der Slice- und der Welle-Closure“; `.claude/agents/verifier.md` · „und verlangt keinen Beleg von ihnen“ | Architect: Präzisierung von Nr. 6 b) und Nr. 11 („Stand, der nach `main` geht“, „hält die Closure“), im Rahmen von Nr. 4 b) der ADR oder als Folge-ADR; Folge-Slice |
| V-3 | INFO | Zwei Nennungen des abgelösten Laufs bleiben in der Spezifikation. `SPEC-513` Anm. 6 Nr. 8 nennt „ein Stempel eines E2E- oder Durchstich-Laufs“; Nr. 5 von `SPEC-542` Anm. 10 sagt nach dem Diff „E2E-Lauf“. `SPEC-537` Anm. 8 Nr. 6 nennt „etwa die Messdatei eines Durchstichs“; `coverage-check.md` sagt „eines Laufs von `make durchstich-abdeckung`“. Beide ändern kein Verhalten. | `SPEC-513` Anm. 6, `SPEC-537` Anm. 8 | `spec/specification.md` · „eines E2E- oder Durchstich-Laufs und für eine Abweichung“; „etwa die Messdatei eines Durchstichs“ | Implementer oder Folge-Slice |

## Verdikt

**DoD-konform für alles, was vor der Closure prüfbar ist. Entscheidungs-konform. Die Bedingung der vollständigen
Umstellung ist erfüllt.** Kein Befund ist merge-blockierend. Die beiden MEDIUM-Befunde des Reviews sind behoben, F-2
für die ganze Klasse. Das Restrisiko des Implementers ist entfallen: V-AB fährt `make durchstich-abdeckung` mit Exit 0
und ändert keine Datei. V-1 ist dieselbe Klasse wie F-3. Verlangt ist ihre vollständige Abdeckung, keine
Einzelkorrektur. V-2 geht an den Architect.

**Nachträge für die Closure:**

- N-1: Auf dem Stand nach dem Merge von `main` (mindestens die Übernahme von slice-344) laufen `make gates`,
  `make e2e-embedded` und `make keycloak-e2e-embedded` einmal. §7 nennt Exit, Commit und Dauer je Target (DoD 3 und 5).
  Davor ist zu prüfen, dass der Merge keinen neuen Fall in den Quellsatz `durchstich` bringt. Bringt er einen, gehört
  dieser in die Zählung, und sein Target ist zu prüfen.
- N-2: §7 nennt die Dauer der E2E-Targets zusammen und die des Aggregats mit lauter ungültigen Stempeln
  (Re-Evaluierungs-Trigger von [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)). Anhaltswerte aus den
  Belegen: `e2e1.log` meldet für `durchstichTest` „BUILD SUCCESSFUL in 3m 32s“, `it1.log` zeigt einen Lauf aller fünf
  Einheiten ohne Übernahme. Das sind Werte aus dem Lauf, keine Werte des Closure-Stands.
- N-3: Der Abgleich mit der Inventur (DoD 1) kommt nach §7. Die Zählung oben trägt ihn.
- N-4: Jedes Risiko in §6 bekommt seinen Ausgang. Das Risiko „Dauer wächst“ misst sich an N-2. Das Risiko
  „Ressourcen des Quellsatzes“ bleibt offen beim Trigger von
  [ADR-0107](../plan/adr/0107-eingefrorene-schemastaende-als-ableitung-der-ddl-fixtures.md), weil der Quellsatz
  bleibt.
- N-5: Die Closure von slice-344 zieht die eigene DoD auf die E2E-Targets nach (Auftrag).
- N-6: Die Finding-Klassen gehen nach §7. „Sensor-Satz beschreibt einen abgelösten Stand“ ist geschlossen. „Abgelöste
  Pflicht in umschriebener Nennung“ trat zweimal auf (F-3, V-1).
