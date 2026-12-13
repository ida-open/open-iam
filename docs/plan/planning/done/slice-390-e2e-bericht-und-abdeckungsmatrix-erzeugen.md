# Slice slice-390: E2E-Bericht und Abdeckungsmatrix erzeugen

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
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Fitness Function „Abdeckungsmatrix“, §Übergang Schritt
7) · [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Tag-Form und Fallliste,
Nr. 1 f)) · [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) (Nr. 3) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) (E2E-Läufe der Closure).

**Berührte Spec-Stellen:** `SPEC-088` · `SPEC-089` · `SPEC-280` · `SPEC-283` Nr. 3 und 4 (gelesen, nicht geändert;
der Slice ändert keine Spec-Stelle).

**Verantwortlich:** Claude (Zweig `slice-390`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make e2e-report` erzeugt die Matrix LH-FA → Szenario je Komposition (`functionCoverage` nach `SPEC-283`
Nr. 4) mit den Gegenproben von [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
soweit die Basiskomposition sie trägt. Es baut auf `make spec-abdeckung` auf: Szenario und Anforderung eines Falls
kommen aus der Fallliste `build/spec-abdeckung/faelle.tsv` (Tag-Form `@spec` nach
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)), das Ergebnis aus den
JUnit-Berichten der E2E-Läufe, die Zeilen aus den Überschriften `LH-FA-<NN>` des Lastenhefts und die Ausnahmen aus der
Spalte „Referenzanwendung“ von `SPEC-280`. Je Lauf und Fall schreibt es den Bericht nach `SPEC-089` mit den Feldern,
die ein Lauf der Basiskomposition liefert. Die Fitness Function „Abdeckungsmatrix“ von
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) läuft als Selbsttest mit gestellten Berichten in
`make gates`; `make e2e-report` selbst nach den E2E-Läufen einer Closure.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Szenarien, kein Nachtaggen des Bestands und kein Schließen der Lücken der Matrix — das Nachtaggen trägt
  [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md), fehlende Szenarien die Wellen der
  Kompositionen; die Matrix macht die Lücken sichtbar. Einzige Ausnahme ist der Tag nach
  [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3 (§3).
- Keine zweite Kennzeichnung und kein zweiter Erzeuger der Tags — Fall, Klasse und Kennungen liest `make e2e-report`
  aus der Fallliste von `make spec-abdeckung`
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)); `make e2e-abdeckung`
  aus `ai-harness-init` ist ein anderes Werkzeug und bleibt unberührt.
- Kein `make e2e-report` in `make gates` — er braucht die Berichte eines Laufs mit Docker; sein Ort ist die
  Slice- und Welle-Closure und das Release. In `make gates` läuft allein sein Selbsttest ohne Docker.
- Keine weitere Komposition, kein Paritätsbericht, kein `normalizedResultDigest` und kein Lauf `distributed` —
  `wave-007-kompositionen`.
- Kein Nachweis je Baustein (`componentCoverage`, `SPEC-307`) und kein Abgleich der Spalte „Referenzanwendung“ von
  `SPEC-280` gegen die Kataloge der Familien — Gegenstand des Release-Nachweises; Liste „Benannt statt gebaut“ in §3.
- Kein gemeinsamer Runner mit JSON-Fixtures (`SPEC-083`, `SPEC-084`) und kein `tests/e2e/report.schema.json` — die
  E2E laufen als JUnit-Fälle des Quellsatzes `durchstich`; Liste „Benannt statt gebaut“ in §3.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Bericht: Jedes E2E-Target legt je Lauf die JUnit-Berichte und einen Laufnachweis (Lauf, Komposition, `runId`,
      `commit`, `artifactDigest`, sauberer Stand, `toolVersion`, Exit) unter `build/e2e/` ab; `make e2e-report` schreibt
      daraus je Lauf und Fall einen JSON-Bericht nach `SPEC-089` mit den Feldern der Liste in §3. Ein Feld, das erst
      Runner oder weitere Komposition tragen, nennt §3 unter „Benannt statt gebaut“ mit Träger.
- [x] Matrix: `make e2e-report` erzeugt aus Fallliste und Berichten die Matrix LH-FA → Szenario je Komposition mit den
      Gegenproben aus [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), soweit
      die Basiskomposition sie trägt (entferntes Szenario, fehlende LH-FA-Zeile, entfernter Lauf); eine Anforderung
      ohne Szenario erscheint als fehlend, nicht als erfüllt, und jede Zelle der Matrix der Stände in §3 hat ein
      Beispiel im Selbsttest ohne Docker, jeder Befund- und Exit-Zweig ein rotes, jede Mutation der festen Liste macht
      eines rot.
- [x] Lücken mit Träger: Jede Anforderung, die die Matrix auf dem Closure-Stand als fehlend führt, hat in §7 einen
      Träger (Slice in `open/` oder Zeile einer Welle) oder eine begründete Ausnahme nach
      [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- [x] `make gates` grün. Nach der vollständigen Umstellung gilt Nr. 4 von
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ohne Übergang: Am Stand der Verifikation ist jeder
      Integrationsstempel gültig (Nr. 4 a)); ändert der Diff eine Datei der Komposition oder der E2E-Quellen, fahren
      alle E2E-Targets auf diesem Stand (Nr. 4 b)), Beleg Exit 0 mit Commit.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags. Beleg: §7 „Doku-Update“.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag. Beleg: §7 „Lerneintrag“.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen). Beleg: §7 „Risiken aus §6“.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/e2e-lauf.sh` (neu), `tools/repo/durchstich.sh`, `tools/repo/durchstich-keycloak.sh` | neu, update | Laufnachweis und JUnit-Berichte je Lauf unter `build/e2e/` (DoD 1) |
| `tools/repo/e2e-report.sh`, `tools/repo/e2e-report/laeufe.tsv` | neu | Erzeuger von Bericht und Matrix (DoD 1, 2) |
| `tools/repo/e2e-report-selbsttest.sh`, `tools/repo/e2e-report/beispiele.sh`, `repo.mk` | neu, update | `make e2e-report` nach `make spec-abdeckung`, Selbsttest in `GATE_CHECKS` |
| `ContractGateTest` (`blf-testing`, Unit) | update | nur KDoc: Tag nach [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3 (unten) |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Stempel neu erzeugt, weil der Tag die Fallliste und den Hash von `blf-testing` ändert |
| `harness/README.md` §Sensors, `harness/sensors/e2e-report.md`, `harness/sensors/durchstich.md`, `docs/developer/bauen-und-testen.md` | update, neu | Zeilen, Vertrag, Grenze, Ablage der Läufe |

Gelesen wurden: `SPEC-083`, `SPEC-084`, `SPEC-121` Nr. 2 bis 4, `SPEC-307`, `SPEC-399`, `SPEC-542` Anm. 10 Nr. 1 und 7,
`SPEC-545` Anm. 12.

- **Eingänge.** `make e2e-report` hängt nach `make spec-abdeckung` (das `make test` fährt) und fährt keinen Fall
  (`SPEC-542` Anm. 10 Nr. 1, letzter Absatz). Es liest:
  - die Fallliste `build/spec-abdeckung/faelle.tsv`, Art `E2E`. Szenario eines Falls ist jede seiner
    Katalog-Kennungen (weder `SPEC-` noch `LH-`), Anforderung jede Kennung `LH-FA-<NN>` gleich welchen Kriteriums. Der
    Fall einer anderen Art mit `LH-FA-<NN>` steht in der Spalte „andere Stufen“ mit seinen Katalog-Kennungen und
    Freitext, er zählt nicht als Szenario;
  - je erwartetem Lauf aus `tools/repo/e2e-report/laeufe.tsv` (Komposition, Target, Gradle-Task) den Laufnachweis
    `build/e2e/<Komposition>/<Task>/lauf.tsv` und die JUnit-Berichte daneben. Der Fall der JUnit-Zeile ist ihr Name ohne
    die Klammer der Parameter und ohne Index (`name(Path)[2]` → `name`), die Klasse der letzte Teil von `classname`;
    ein Fall mit mehreren Zeilen (parametrisiert) ist `PASS` nur, wenn jede es ist;
  - die Überschriften `LH-FA-<NN>` des Lastenhefts als Zeilen und die Spalte „Referenzanwendung“ von `SPEC-280`: „—“
    mit einer der Klassen Gate, Lieferung, Prozess, Dokumentation ist die Begründung, „ausgenommen“ gilt allein bei
    [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und
    [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen)
    (`SPEC-283` Nr. 3 b) und c)); jeder andere Eintrag verlangt ein Szenario.
- **Ausgänge** unter `build/e2e-report/`: `matrix.md` (Matrix je Komposition, fehlende Zeilen, Befunde),
  `bericht.json` mit `functionCoverage` (Kennung → Komposition → bestandene Szenarien, oder Ausnahme mit Klasse) und je
  Lauf `berichte/<Komposition>-<Task>.json` mit einem Objekt je JUnit-Zeile. Felder nach `SPEC-089`: `schemaVersion`,
  `runId`, `commit`, `artifactDigest` (Hash des Arbeitsbaums beim Start des Laufs), `scenarioId` (Liste der Szenarien
  des Falls), `runtime`, `status`, `durationMs`, `evidenceRefs` (JUnit-Bericht), `toolVersion` (Gradle-Distribution),
  dazu `class` und `case`. Bei Exit 2 vor dem Schreiben entsteht nichts.
- **Exit nach `SPEC-121` Nr. 4.** `2`: fehlende Fallliste, Spezifikation oder Lastenheft, fehlender Abschnitt
  `SPEC-280`, fehlende Liste der Läufe, ein erwarteter Lauf ohne Nachweis oder ohne JUnit-Zeile, ein Lauf ohne Exit,
  ein Lauf auf einem Stand mit Änderungen, ein Lauf eines anderen Commits als `HEAD`, eine Komposition außer
  `embedded` und `distributed`, ein Lauf mit Exit ungleich 0 ohne roten Fall, eine JUnit-Zeile `error`. `1` (Matrix
  geschrieben): eine Anforderung ohne bestandenes Szenario in einer Komposition (`fehlend`), ein Szenario-Fall nicht
  `PASS` (`nicht-bestanden`), ein getaggter E2E-Fall ohne Ergebnis (`nicht-ausgefuehrt`), ein Ergebnis ohne Szenario
  (`ohne-szenario`), dieselbe JUnit-Zeile in zwei Läufen einer Komposition (`doppelt`), „—“ ohne Klasse
  (`ohne-klasse`), „ausgenommen“ an einer anderen Kennung (`ausnahme-unzulaessig`), eine Kennung des Lastenhefts ohne
  Zeile im geschriebenen `functionCoverage` (`zeile-fehlt`, Prüfung des Ausgangs gegen das Lastenheft). `0` sonst.
- **Tag nach [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3.** Der Fall „der
  Maven-Verbraucher besteht mit genau den erwarteten roten Gegenfällen“ von `ContractGateTest` prüft, dass
  `OWN-ADAPTER-04` mit `POL-CT-05` rot wird. Er trägt `@spec POL-E2E-019 Vertragsfall OWN-ADAPTER-04` und
  einen Tag mit [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ohne Kriterium, den Pfad als
  Freitext.
  Die Matrix führt ihn dort in „andere Stufen“, nicht als Szenario,
  und erwartet keinen E2E-Bericht. `OWN-ADAPTER-04` selbst ist kein Tag: Seine Tabelle in `SPEC-299` Nr. 5 ist
  eingerückt, `make spec-abdeckung` erkennt die Kennung dort nicht als definiert.
- `POL-E2E-019` (`SPEC-399`) ist kein Szenario, sondern der Vertragsfall `OWN-ADAPTER-04` der Stufe Unit in
  `make test` ([ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md), Accepted). Akzeptiertes Negativ: Der
  Wortlaut „in jeder Komposition“ von
  [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) gilt für dieses Kriterium ohne
  Change Request als erfüllt; Grund in den Konsequenzen der ADR.
- Der Diff ändert die Skripte der E2E-Targets (Auslöser nach `SPEC-542` Anm. 10 Nr. 7): Alle E2E-Targets laufen an der
  Closure auf dem Stand, der nach `main` geht
  ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)), danach `make e2e-report`.

### Matrix der Stände (Selbsttest)

| Stand des Eingangs | Erwartung | Stelle |
|---|---|---|
| Anforderung mit bestandenem Szenario in `embedded` | Zeile erfüllt, Exit 0 | `SPEC-283` Nr. 4 |
| Szenario aus dem Lauf entfernt (Fall ohne JUnit-Zeile) | `nicht-ausgefuehrt`, Zeile fehlend, Exit 1 | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) Gegenprobe 1, `SPEC-089` |
| Anforderung ohne getaggten Fall | `fehlend`, Exit 1 | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| Zeile im geschriebenen `functionCoverage` entfernt (Mutation) | `zeile-fehlt`, Exit 1 | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) Gegenprobe 2, `SPEC-283` Nr. 4 |
| erwarteter Lauf fehlt | Exit 2, nichts geschrieben | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) Gegenprobe 3 (Basiskomposition), `SPEC-088` |
| Fall `failure`, `skipped` | `nicht-bestanden`, Exit 1 | `SPEC-121` Nr. 2, [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) Negative |
| Fall `error` | Exit 2 | `SPEC-121` Nr. 4 |
| parametrisierter Fall, eine Zeile rot | `nicht-bestanden` | `SPEC-089` |
| Ergebnis ohne Szenario | `ohne-szenario`, Exit 1 | `SPEC-089` „nicht zugeordnet“ |
| dieselbe Zeile in zwei Läufen einer Komposition | `doppelt`, Exit 1 | `SPEC-089` „doppelt“ |
| Lauf ohne Exit, Exit ≠ 0 ohne roten Fall, ohne JUnit-Zeile | Exit 2 | [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) Negative (ohne Laufnachweis) |
| Lauf anderer Commit, Stand mit Änderungen | Exit 2 | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) „einem Commit zugeordnet“ |
| Komposition außer `embedded`, `distributed` | Exit 2 | `SPEC-089` |
| „—“ mit Klasse; ohne Klasse | Ausnahme; `ohne-klasse`, Exit 1 | `SPEC-283` Nr. 3 b) |
| „ausgenommen“ an [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries); an anderer Kennung | Ausnahme; `ausnahme-unzulaessig`, Exit 1 | `SPEC-283` Nr. 3 c) |
| Fall einer anderen Stufe mit `LH-FA-<NN>` | „andere Stufen“, nicht erfüllt | [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3 |
| Fallliste (fehlt oder leer), Lastenheft, Spezifikation, Abschnitt `SPEC-280` oder Liste der Läufe fehlt | Exit 2 | `SPEC-121` Nr. 4 |
| Lastenheft ohne `LH-FA`; `SPEC-280` ohne Zeile `LH-FA`; Liste ohne Lauf, Zeile mit zwei oder vier Spalten | Exit 2 | `SPEC-121` Nr. 4 |
| `lauf.tsv` ohne eines der acht Felder (je Feld ein Fall), ein Feld doppelt; `lauf` oder `runtime` passt nicht zur Liste | Exit 2 | `SPEC-089` |
| JUnit-Zeile ohne `classname` | Exit 2 | `SPEC-089` |
| Exit ≠ 0 mit Fall `skipped` bzw. `error` | gezählt: Exit 1 bzw. 2 | `SPEC-121` Nr. 2 und 4 |
| Fall mit Zeilen `failure` vor `skipped`, `error` vor `failure` | `FAIL` bzw. `ERROR` | `SPEC-121` Nr. 2 |
| Szenario mit einem fehlenden Fall vor einem `PASS`, mit `error` und einem fehlenden Fall | Szenario `fehlt`, Zeile fehlend | `SPEC-283` Nr. 4 |
| „—“ mit jeder der vier Klassen; „ausgenommen“ an [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) | Ausnahme, Exit 0 | `SPEC-283` Nr. 3 b) und c) |
| Tag `SPEC-*` oder `LH-QA-*` an einem E2E-Fall; Strich im Gegenstand eines Befunds | kein Szenario; Tabelle bleibt ganz | `SPEC-089` |
| Arbeitsbaum mit Änderungen gegen `HEAD` (neue, geänderte, gelöschte Datei); Fallliste älter als `HEAD`; kein Commit; geänderter Stempel | Exit 2; Stempel: Exit 0 | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) „einem Commit zugeordnet“ |
| Laufnachweis (`e2e-lauf.sh`) auf Stand ohne Änderungen; mit geänderter, mit neuer Datei; `ende` ohne `beginn` | genau `HEAD`, Hash des Stands, `sauber` ja bzw. nein, nur neue Berichte, Zeile `exit`; Exit 2 | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) „einem Commit/Artefakt-Digest zugeordnet“ |

### Kriterien des Bezugs gegen den Weg

- [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) Gegenproben 1 bis 3: je ein
  Beispiel (Matrix der Stände). Gegenprobe 3 für einen weiteren Lauf der Basiskomposition; „entfernter Lauf gegen eine
  weitere Komposition“ und Gegenprobe 4 (Baustein ohne E2E-Lauf) sind ungehalten (unten).
- [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises)
  Negative: fehlender, nicht ausgeführter oder fehlgeschlagener Lauf und „ohne Laufnachweis als bestanden“ je ein
  Beispiel; „abweichender fachlicher Effekt einer Komposition“ ist ungehalten (Parität, unten).
- [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung): Anzeige von `POL-E2E-019` bei
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit Beispiel „andere Stufe“.

### Benannt statt gebaut

| Gegenstand | Stelle | Träger |
|---|---|---|
| Lauf `distributed`, Paritätsbericht, `normalizedResultDigest`, Gegenprobe „entfernter Lauf gegen eine weitere Komposition“, „abweichender Effekt“ von [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) | `SPEC-089`, `SPEC-088` | `wave-007-kompositionen` |
| `assertions`, gemeinsamer Runner mit JSON-Fixtures und `tests/e2e/report.schema.json` | `SPEC-083`, `SPEC-084`, `SPEC-089` | `wave-007-kompositionen` |
| `componentCoverage` und Gegenprobe „Baustein ohne E2E-Lauf“ | `SPEC-307` a) | `wave-008-release` |
| Archivierung der Berichte mit Build-ID | `SPEC-089` | `wave-008-release` |
| Abgleich der Spalte „Referenzanwendung“ von `SPEC-280` gegen die Kataloge und die Felder der Familien (`governanceCoverage`, `identityCoverage`, `policyCoverage`, `lifecycleCoverage`, `pseudonymizationCoverage`, `target`) | `SPEC-283` Nr. 4, `SPEC-089` | `wave-007-kompositionen`; die Familien-Targets bestehen noch nicht |
| Tags am Bestand der E2E-Fälle | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md) |

Die DoD sagt keinen dieser Punkte zu: DoD 1 nennt die Felder der Liste oben, DoD 2 die Gegenproben „soweit die
Basiskomposition sie trägt“.

### Fall → Ziel

Kein Fall entfällt oder zieht um.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-389` und `slice-342` liegen in `done/`; kein Slice, der `referenzanwendung/`
ändert, liegt in `in-progress/`; der Architect hat die Zeile `POL-E2E-019` in `SPEC-399` nach ihrer Stufe Unit
nachgezogen (R-5 in §3 von `slice-383`; erfüllt, siehe §3).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bericht und Matrix passen nicht in einen Lauf; dann teilt der
  Planner den Bericht nach `SPEC-089` ab.
- `in-progress` → `open` (blockiert): `slice-342` legt eine Kennzeichnung fest, die Szenarien nicht tragen; dann
  entscheidet der Architect die Zuordnung, bevor der Erzeuger entsteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make e2e-report` hat auf dem Closure-Stand die Matrix erzeugt,
und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Matrix zeigt fast jede Anforderung als fehlend, weil die Basiskomposition wenige getaggte Szenarien hat;
  `make e2e-report` endet dann mit Exit 1, und ein Leser hält das für einen Bruch statt für den Stand.
- `slice-342` liegt lange offen und hält diesen Slice und damit die Closure der Welle auf.
- Die Zuordnung JUnit-Zeile → Fall über Klassennamen und Methodennamen trägt nicht, wenn zwei Klassen gleichen Namens
  im E2E-Quellsatz liegen oder JUnit einen Namen anders bildet als die Erkennung der Fälle; dann erscheint ein Fall als
  `nicht-ausgefuehrt` und sein Ergebnis als `ohne-szenario`.
- Laufnachweis und Bericht binden an `HEAD` und einen Stand ohne Änderungen; eine Closure, die zwischen E2E-Läufen und
  `make e2e-report` committet, bekommt Exit 2 und muss die Läufe wiederholen.
  Schreibt `make spec-abdeckung` vor dem Bericht `docs/developer/spec-abdeckung.md` neu und weicht sie vom Commit ab,
  endet der Bericht ebenso mit Exit 2.
- Mit diesem Slice tritt der Re-Evaluierungs-Trigger von
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ein: Ergebnisse der E2E
  werden als Bericht nach
  `SPEC-089` lesbar, während `make spec-abdeckung` E2E weiter als `nicht bewertet` führt (Nr. 3 c)). Übergeben an das
  Trigger-Audit der Closure von wave-012; dort fällt auch, ob „ohne Testumgebung lesbar“ zutrifft, da die Berichte erst
  nach einem Lauf mit Docker unter `build/` entstehen.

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

- **Geliefert:** `make e2e-report` schreibt aus der Fallliste von `make spec-abdeckung`, den Laufnachweisen und
  JUnit-Berichten unter `build/e2e/` je Lauf und Fall einen Bericht nach `SPEC-089` und die Matrix LH-FA → Szenario je
  Komposition (`functionCoverage`, `SPEC-283` Nr. 4). Beide E2E-Targets legen über `tools/repo/e2e-lauf.sh` je Lauf
  den Laufnachweis an. `make e2e-report-selbsttest` steht in `make gates`: 60 Beispiele, 76 Mutationen, jede rot. Der
  Tag nach [ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3 steht an `ContractGateTest`; die
  Matrix führt `POL-E2E-019` bei
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) in „andere Stufen“.
- **Was ging anders als geplant:** `tools/repo/environment-inventory.txt` stand nicht in §3 und kam mit N-4 dazu
  (`touch`). Die Prüfung des Arbeitsbaums im Bericht nimmt `stempel/` aus (N-1), der Laufnachweis nicht; die
  Closure committet deshalb die Messdateien vor den E2E-Läufen.
- **Doku-Update:** `harness/README.md` §Sensors (Zeilen `make e2e-report` und `make e2e-report-selbsttest`),
  `harness/sensors/e2e-report.md` (neu), `harness/sensors/durchstich.md`, `docs/developer/bauen-und-testen.md`
  (Ablage der Läufe unter `build/e2e/`), `docs/developer/spec-abdeckung.md` (neu erzeugt). Öffentlicher Vertrag sind
  die Targets in `make help` und die Felder nach `SPEC-089`.
- **Review:** [Review](../../../reviews/2026-12-13-slice-390-review.md) mit Nachschau, nicht merge-blockierend. F-1
  bis F-6 geschlossen (F-3 in der Sache), F-7 (INFO, Soll-Menge der Läufe nur in einer Richtung) angenommen ohne
  Änderung; N-1 bis N-4 in `133de9236` behoben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-390-verifikation.md), nichts blockiert.
  V-1 (HIGH, Integrationsstempel ungültig) und V-2 (MEDIUM, `make gates` auf dem Kopf) erledigt in `48c19a55b` und
  erneut nach dem Merge von `main` (unten). V-3 (LOW, Mutanten `fehlt-rang-null` und `ausgenommen-nur-26`) erledigt in
  `45701aca4`, Beispiele je Rangstelle und Ausnahmekennung. V-4 (LOW,
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) fehlte in der Liste des
  Trigger-Audits) erledigt in dieser Closure: §3 von [wave-012-teststufen](../wave-012-teststufen.md) nennt sie.
  V-5 (INFO, Archivierung mit Build-ID) erledigt: Grenze 7 der Sensor-Beschreibung nennt `wave-008-release`. V-6
  (INFO, ungleiche Prüfung des Arbeitsbaums) angenommen ohne Änderung; die Closure hielt die Reihenfolge.
- **Belege mit Commit:** `main` (`cf21f1931`) in `910b417c9` gemergt, ohne Konflikt. Davor `472f38388` (Messdatei aus
  dem letzten Lauf), danach `make spec-abdeckung` Exit 0 (Matrix der Festlegungen um zwei Zeilen geändert) und
  `make stempel-check`, das drei Integrationseinheiten ohne gültigen Stempel nannte (Ursache: der Merge bringt
  `blf-policy` aus `slice-361`); `make contract-test` Exit 0, 556 Fälle PASS (8G); `make integration-test` Exit 0, 5
  Einheiten PASS (10G); Matrix und Stempel in `fad31c0e3`. Auf `fad31c0e3`, Arbeitsbaum ohne Änderungen, nacheinander
  und mit Speicherdeckel: `make gates` Exit 0, 6 min 16 s (12G), danach `make stempel-check` ohne Nennung;
  `make e2e-embedded` Exit 0, 171 Fälle, 0 rot, 4 min 45 s (8G); `make keycloak-e2e-embedded` Exit 0, 12 + 1 Fälle, 0
  rot, 2 min 50 s (8G). Jeder Laufnachweis nennt `commit fad31c0e3`, `sauber ja` und denselben Hash des Stands
  `sha256:17c821b9…`. Danach war der Arbeitsbaum unverändert.
- **`make e2e-report` (DoD 2):** direkt danach auf `fad31c0e3`. Das Skript endet mit Exit 1 (`make` meldet
  `Fehler 1` und selbst Exit 2): 53 Anforderungen, 41 `fehlend`, 224 Befunde (41 `fehlend`, 183 `ohne-szenario`),
  kein Befund `nicht-ausgefuehrt`, `nicht-bestanden`, `doppelt`, `ohne-klasse`, `ausnahme-unzulaessig` oder
  `zeile-fehlt`. Erfüllt ist
  [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) über
  `REG-E2E-016`; 9 Zeilen tragen „—“ mit Klasse, 2 „ausgenommen“. Kopf der Matrix: Commit `fad31c0e3`, Stand
  `sha256:17c821b9…`. Die 183 Ergebnisse ohne Szenario sind die ungetaggten Fälle des Bestands.
- **Lücken mit Träger (DoD 3):** Pauschal trägt
  [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md) das Nachtaggen des Bestands und
  damit die 183 Ergebnisse ohne Szenario. Je fehlender Anforderung:
  - [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
    [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
    [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
    [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
    [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
    [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
    [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
    [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): Ein Kommentar eines E2E-Falls nennt die
    Kennung. Träger [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md).
  - [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
    [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute): Fälle in `make
    e2e-embedded` (Bindung der Zeile in `harness/README.md` §Sensors), aber kein Kommentar nennt die Kennung oder ein
    Szenario aus `SPEC-280`. Lücke der Kennzeichnung, slice-410 formt nur Genanntes um; der Abgleich gegen die Kataloge
    (`SEC-*`, `PSEUDO-E2E-*`) steht in §3 „Benannt statt gebaut“ bei `wave-007-kompositionen`.
  - [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
    [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
    [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
    [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
    [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen),
    [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
    [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
    [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
    [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung): Kein Szenario aus `SPEC-085`,
    `SPEC-057`, `SPEC-488` oder der Parität. Träger `wave-007-kompositionen` (E2E beider Kompositionen, `make
    e2e-conformance`).
  - [LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
    [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
    [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
    [LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
    [LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
    [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
    [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel): Kein
    Connector-Szenario, Connector oder Target fehlt. Träger `wave-006-adapter`.
  - [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
    [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
    [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
    [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
    [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
    [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
    [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
    [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
    [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
    [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
    [LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
    [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
    [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
    [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte): Kein Szenario
    der Familien `LC`, `TEN`, `GOV`, `QUE`, `BES`, `IDN`, `POL`. Träger `wave-005-iam`, die Felder der Familien
    `wave-007-kompositionen`.

  Keine Anforderung steht ohne Träger. Eine begründete Ausnahme nach
  [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ist nicht nötig.
- **Risiken aus §6:**
  - Fast jede Anforderung erscheint als fehlend, Exit 1 wirkt wie ein Bruch: **eingetreten** — 41 von 53, Exit 1.
    Die Sensor-Beschreibung nennt Exit 1 als Stand des ungetaggten Bestands; die Träger stehen oben.
  - `slice-342` hält diesen Slice auf: **entfallen** — `slice-342` liegt in `done/`.
  - Zuordnung JUnit-Zeile → Fall über Klasse und Name: **weiter offen** — auf dem Closure-Stand kein Befund
    `nicht-ausgefuehrt`, der getaggte Fall `REG-E2E-016` ist zugeordnet. Die Form zweier Klassen gleichen Namens
    bleibt möglich und zeigt sich laut (`nicht-ausgefuehrt` und `ohne-szenario`). Nächster Prüfpunkt ist die Matrix
    nach [slice-410](../open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md).
  - Commit zwischen den E2E-Läufen und dem Bericht ergibt Exit 2: **weiter offen** als Kopplung an der Closure in
    `harness/sensors/e2e-report.md`. In dieser Closure nicht eingetreten: Matrix und Messdateien lagen vor den Läufen
    im Commit, der Bericht lief auf demselben Commit.
  - Re-Evaluierungs-Trigger von
    [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md): **eingetreten** — übergeben an
    das Trigger-Audit der Closure von wave-012, eingetragen in §3 der
    [Welle](../wave-012-teststufen.md#3-closure-trigger-welle-schließt).
- **Lerneintrag (eine Klasse vierfach, zwei benannte Lücken):**
  - Finding-Klassen aus Review und Verifikation: Sichernde Stelle ohne Fall, der unter ihrem Bruch rot wird (F-1,
    F-2, N-2, V-3) · Wächter erkennt den Gegenstand an einer engeren Form (F-3) · Eingetretener ADR-Trigger ohne
    Übergabe (F-4, V-4) · Kommentar sagt mehr als der Code (F-5) · Tag deckt ein Kriterium breiter als der Fall
    (F-6) · Soll-Menge nur in einer Richtung (F-7) · Kopplung an der Closure unvollständig benannt (N-1) · Grenze
    enger benannt als das Loch (N-3) · Werkzeug ohne Inventar (N-4).
  - `BEO-ALL/tragende-stelle-ohne-fall` trat in diesem Slice viermal auf, in Review, Nachschau und Verifikation. Die
    Regel ist verkörpert (Skill MEDIUM „Tragende Stelle ohne Fall“) und griff im Review; die Nacharbeit deckte jedes
    Mal die genannten Stellen, nicht die Klasse, und der nächste Durchgang fand die Nachbarstelle. Benannte Lücke im
    Harness: Der zweite Zielort der Beobachtung, „jeder Teil der Bedingung wird mutiert“ in
    `.claude/commands/implement-slice.md`, ist geplant, aber nicht geschrieben; sein geplanter Schreiber, die Closure
    von `wave-004-kern`, steht aus. Übergeben an den Lese-Schritt der Closure von `wave-012-teststufen`.
  - Benannte Lücke: `make` bildet Exit 1 und Exit 2 von `e2e-report.sh` gleich auf seinen Exit 2 ab; den Unterschied
    zwischen Stand (Befunde) und Abbruch trägt allein die Zeile `Fehler 1` bzw. `Fehler 2`. Die Sensor-Beschreibung
    nennt die Exit-Codes des Skripts. Neuer Eintrag `BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make` (1×).
  - Benannte Lücke: Eine Zeile der Matrix wird nur über einen Tag `LH-FA-<NN>` am E2E-Fall erfüllt. Ein Fall, der
    allein ein Szenario aus der Spalte „Referenzanwendung“ von `SPEC-280` nennt (etwa `POL-E2E-001`, `E2E-011` im
    Bestand), füllt die Zeile nicht. Träger des Abgleichs ist `wave-007-kompositionen` (§3 „Benannt statt gebaut“).
- **Beobachtungs-Register:** Evidenz `slice-390` zu
  `BEO-ALL/tragende-stelle-ohne-fall`
  ([Eintrag](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md)) für F-1, F-2, N-2 und V-3;
  `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing`
  ([Eintrag](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/observation.md)) für N-1 und V-6;
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`
  ([Eintrag](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/observation.md)) für F-3 und N-3;
  `BEO-ALL/kommentar-beschreibt-nicht-den-code`
  ([Eintrag](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/observation.md)) für F-5;
  `BEO-ALL/werkzeug-eines-skripts-ohne-inventar`
  ([Eintrag](../observations/BEO-ALL/werkzeug-eines-skripts-ohne-inventar/observation.md)) für N-4. Neue Einträge
  `BEO-ALL/adr-trigger-ohne-uebergabe-an-das-audit`
  ([Eintrag](../observations/BEO-ALL/adr-trigger-ohne-uebergabe-an-das-audit/observation.md)) für F-4 und V-4 und
  `BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make`
  ([Eintrag](../observations/BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make/observation.md)).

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
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` (offen, 1×) — fehlende Szenarien erscheinen als fehlend;
`BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (offen, 1×) — die Matrix ist gegen die Liste der Anforderungen
des Lastenhefts vollständig; `BEO-ALL/zuordnung-nach-stelle-statt-nach-name` (offen, 1×) — Zuordnung über die Kennung am
Szenario.

Alle berührten Sub-Areas GF.
