# Verifikation: slice-390 — 2026-12-13

**Art:** Verifikation nach `v7.0.0` · `regelwerk/modul-11-verification.md`. Geprüft wird gegen DoD, Spec und
Entscheidungen sowie Plan gegen Code. Diff, Entscheidungen und Hard Rules hat das Review geprüft; dieser Bericht
wiederholt das nicht.

**Gegenstand:** slice-390, Zweig `slice-390`, Kopf `133de9236`, Basis `5d097ef9e`.

**Grundlage:** Plan von slice-390 (§1 bis §8), Review von slice-390 mit Nachschau (F-1 bis F-7, N-1 bis N-4),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und Fitness Function „Abdeckungsmatrix“,
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f) und
Re-Evaluierungs-Trigger, [ADR-0110](../plan/adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3,
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), `SPEC-089`, `SPEC-280`,
`SPEC-283` Nr. 3 und 4, `SPEC-542`, `SPEC-545`; Closure-Trigger von wave-012.

**Modell:** claude-opus-5-5.

## Eigene Läufe

Nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 3 fährt die Verifikation
keine E2E-Targets. Alle Läufe auf `133de9236`, je mit `timeout` und Speichergrenze.

| Nr. | Lauf | Ort | Ergebnis |
|---|---|---|---|
| 1 | `tools/repo/e2e-report-selbsttest.sh` | Arbeitsbaum | Exit 0, `PASS; 56 Beispiele, 63 Mutationen`, 2 min 48 s |
| 2 | `make stempel-check` (mit `make test` davor) | Arbeitsbaum | Exit 0; nennt **vier Einheiten mit ungültigem Stempel**: `ddl-blf-persistence-postgresql`, `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`, `integration-open-iam-connector-keycloak-jdk21` (V-1). Danach ist der Arbeitsbaum ohne Änderungen. |
| 3 | `make docs-check-host` | Arbeitsbaum | Exit 0, 0 Befunde |
| 4 | Eigene Mutanten über `MUTATIONEN` bzw. `MUTATIONEN_LAUF` einer Kopie des Selbsttests | Wegwerfbaum aus `git archive 133de9236`, danach entfernt | siehe unten (V-3) |
| 5 | `make e2e-report` auf einem frischen Klon von `133de9236` (Werkzeuge verlinkt wie von `.viper.sh`) | Wegwerfklon | `make test` übernimmt 46 von 48 Einheiten, Stichprobe zwei; `make spec-abdeckung` Exit 0, 0 Befunde; `git status` danach leer; `e2e-report` endet mit Exit 2 an `Lauf durchstichTest (embedded) fehlt — make e2e-embedded`, also erst an den fehlenden Läufen |
| 6 | `tools/repo/e2e-report.sh` im Klon aus Lauf 5 mit dem echten Laufnachweis `durchstichTest` des Zweigs (Commit auf den Kopf des Klons umgeschrieben, Liste auf diesen Lauf gekürzt und committet) | Wegwerfklon | Exit 1; 53 Anforderungen, 41 ohne bestandenes Szenario, 170 `ohne-szenario`; [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) mit `REG-E2E-016`; [LH-FA-26](../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries) und [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) `ausgenommen`; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) `fehlend` mit `POL-E2E-019 Vertragsfall OWN-ADAPTER-04 (Unit, PASS)` unter „andere Stufen“; jedes Objekt des Berichts trägt die Felder der Liste in §3 |

Eigene Mutanten (Lauf 4):

| Mutant | Stelle | Ergebnis |
|---|---|---|
| `fehlt-rang-null` | `rang["fehlt"] = 5` → `0` in `e2e-report.sh` | **kein Beispiel rot** (V-3) |
| `ausgenommen-nur-26` | zweite Ausnahmekennung im Vergleich gestrichen | **kein Beispiel rot** (V-3) |
| `andere-stufe-weg` | Zweig der Fälle anderer Stufen `else if (0)` | rot in `ausnahme_unzulaessig` |
| `lauf-unverfolgt` | `e2e-lauf.sh`: `git status --porcelain --untracked-files=no` | rot im Laufnachweis |

## DoD je Punkt

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 Bericht | erfüllt | `e2e-lauf.sh` legt `lauf.tsv` mit den acht Feldern und `exit` ab; beide E2E-Skripte rufen `beginn` vor dem Start und `ende` mit dem Exit von Gradle. Der echte Laufnachweis `durchstichTest` (Commit `06276bf00`) trägt alle Felder. Lauf 6: der Bericht je Lauf trägt `schemaVersion`, `runId`, `commit`, `artifactDigest`, `scenarioId`, `runtime`, `status`, `durationMs`, `evidenceRefs`, `toolVersion`, `class`, `case`. Die übrigen Felder von `SPEC-089` (`assertions`, `normalizedResultDigest`, `target`, die Felder der Familien) stehen unter „Benannt statt gebaut“ mit Träger. Lücke ohne Träger: V-5. |
| 2 Matrix | erfüllt, mit V-3 | Lauf 1 und 6. Die Gegenproben 1 bis 3 von [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) haben je ein Beispiel (`szenario_entfernt`, Mutation `zeile-erste-fehlt` mit genau `zeile-fehlt`, `lauf_fehlt`); eine Anforderung ohne Szenario erscheint als `fehlend` (Lauf 6). Jede Zeile der Matrix der Stände hat ein Beispiel; die Randformen „geändert, neu, gelöscht, Stempel“ aus N-2 stehen als `spec_geaendert`, `aenderungen`, `datei_geloescht`, `stempel_geaendert`. Zwei eigene Mutanten überleben (V-3). |
| 3 Lücken mit Träger | offen, Closure | Hängt an der Matrix auf dem Closure-Stand, die erst nach den E2E-Läufen der Closure entsteht. Lauf 6 zeigt den erwarteten Umfang: 41 Anforderungen `fehlend`, darunter [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). §7 trägt die Träger noch nicht. |
| 4 `make gates` grün; Nr. 4 a) und b) | **nicht erfüllt** | Nr. 4 a): vier Integrations- und Generator-Einheiten ohne gültigen Stempel (V-1). Gate-Nachweis liegt auf `41f6fbd77`, nicht auf dem Kopf (V-2). Nr. 4 b): der Diff ändert die Skripte der E2E-Targets; die Läufe trägt die Closure nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md), nicht diese Verifikation. |
| 5 Review | erfüllt | Review-Report von slice-390 mit Nachschau; F-1 bis F-6 geschlossen, N-1 bis N-4 in `133de9236` behoben (N-1: `stempel/` aus der Prüfung des Arbeitsbaums genommen; N-2: Beispiele für geänderte, gelöschte Datei und geänderten Stempel; N-3: Grenze 8 erweitert; N-4: `touch` im Inventar). |
| 6 Doku-Update | erfüllt | `harness/README.md` §Sensors (zwei Zeilen), `harness/sensors/e2e-report.md` neu, `harness/sensors/durchstich.md` §Ausgabe, `docs/developer/bauen-und-testen.md`; Lauf 3 grün. |
| 7 bis 10 Closure-Pflichten | offen, Closure | Closure-Notiz, Register, Ausgänge der Risiken aus §6 und die drei Paarungen entstehen an der Closure. |

## Plan gegen Code

- Die Dateitabelle in §3 deckt den Diff außer `stempel/` und `tools/repo/environment-inventory.txt` (Inventar für `date
  -r` und `touch`); beides folgt aus §3 bzw. N-4.
- §1 „Ausdrücklich NICHT“ ist gehalten: kein neues Szenario, einziger neuer Tag nach
  [ADR-0110](../plan/adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md) Nr. 3; `make e2e-report` steht nicht in
  `GATE_CHECKS`, allein sein Selbsttest; `e2e-report.sh` liest allein die Fallliste und erkennt keine Tags.
- Exit-Zweige und Befundgründe des Skripts stimmen mit §3 und der Sensor-Beschreibung überein. Die Zusage
  „Stand ohne Änderungen“ gilt im Bericht ohne `stempel/`, im Laufnachweis mit `stempel/`; beides steht so in den
  Kopfkommentaren und in der Sensor-Beschreibung (V-6).
- Die Sensor-Beschreibung hält Satz für Satz gegen das Skript; die Satzgruppe „Szenario bestanden … Fehlt einer, steht
  es in der Zelle als `(fehlt)`“ stimmt mit dem Code, hat aber für den Fall mit gemischten Fällen kein Beispiel (V-3).

## DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“

Keine DoD-Zeile sagt zu, was dort steht: DoD 1 bindet die Felder an die Liste in §3 und verweist die übrigen auf
„Benannt statt gebaut“; DoD 2 begrenzt die Gegenproben auf die Basiskomposition. DoD 4 sagt „auf diesem Stand“ (Stand
der Verifikation); [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) verlegt die
E2E-Läufe auf die Closure und geht vor. Kein Befund an der DoD.

## Closure-Trigger von wave-012 und Übergaben

- **Matrix auf einem frischen Klon erzeugbar:** ja, nach den E2E-Läufen. Lauf 5 zeigt, dass `make test` und
  `make spec-abdeckung` den Arbeitsbaum des frischen Klons nicht ändern und `e2e-report` erst an den fehlenden Läufen
  abbricht; Lauf 6 zeigt die Matrix aus einem echten Lauf. Eine grüne Matrix verlangt der Trigger nicht.
- **slice-410:** liegt in `open/` und steht in §4 von wave-011; Träger der Tags am Bestand.
- **Re-Evaluierungs-Trigger von [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md):**
  übergeben in §6 und §7 des Slice. Die Liste des Trigger-Audits in §3 von wave-012 nennt die ADR nicht (V-4).

## Befunde

| ID | Kategorie | Befund | Quelle | Beleg | Ausgang |
|---|---|---|---|---|---|
| V-1 | HIGH | Vier Integrations- und Generator-Einheiten haben am Stand der Verifikation keinen gültigen Stempel. Ursache ist der Diff selbst: `repo.mk` gehört zum Rahmen (`':(glob)*.mk'` in `RAHMEN` von `tools/repo/stempel.sh`), und die Stempel `stempel/integration-*` und `stempel/ddl-*` sind seit der Basis unverändert. DoD 4 sagt Nr. 4 a) zu. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a); DoD 4 | Lauf 2 | Implementer fährt `make integration-test` (Docker) und committet die Stempel, die es schreibt; danach `make stempel-check` ohne Nennung. Läuft das nach dem letzten Merge von `main`, gilt es zugleich für den Stand, der nach `main` geht. |
| V-2 | MEDIUM | Der Gate-Nachweis liegt auf `41f6fbd77`. `133de9236` ändert danach `e2e-report.sh`, seinen Selbsttest und das Inventar. Die davon berührten Gates sind in Lauf 1 bis 3 auf dem Kopf grün; ein ganzer `make gates` auf dem Kopf fehlt. | DoD 4; `AGENTS.md` §6 Schritt 6 | `.harness/state/gates-passed.head` | `make gates` auf dem Stand nach V-1 und dem Merge von `main`. |
| V-3 | LOW | Zwei eigene Mutanten überleben den Selbsttest. `fehlt-rang-null`: Ein Szenario mit zwei Fällen, von denen einer in der Komposition fehlt und einer `PASS` ist, gilt als bestanden; `functionCoverage` führt es als erfüllt, die Zelle ohne `(fehlt)`. Laut bleibt der Lauf über `nicht-ausgefuehrt` (Exit 1), still falsch ist der Bericht. `ausgenommen-nur-26`: Die Ausnahme an [LH-FA-27](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) hat kein Beispiel; ihr Bruch wäre auf dem Bestand laut (`ausnahme-unzulaessig`). **Klasse „Sichernde Stelle ohne Fall, der unter ihrem Bruch rot wird“** — dieselbe wie F-1, F-2 und N-2; dritter Durchgang mit derselben Klasse. | DoD 2 „jede Mutation der festen Liste macht eines rot“, Sensor-Beschreibung §Szenario | Lauf 4 | Die Klasse verlangt Abdeckung jeder Rangstelle und jeder Ausnahmekennung, nicht der zwei Einzelstellen. Nach der Vorgabe „höchstens eine Nachschau“ nicht blockierend: entweder mit V-1 im selben Durchgang (zwei Beispiele und Mutationen) oder als Risiko in §6 mit Ausgang „weiter offen“ und Folge-Slice. Die Wahl liegt beim Menschen. |
| V-4 | LOW | Die Übergabe des eingetretenen Re-Evaluierungs-Triggers von [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) steht allein im Slice. Die Liste des Trigger-Audits im Closure-Trigger von wave-012 nennt vier ADRs, nicht diese. Wer das Audit nach der Liste fährt, übergeht sie. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee (Trigger-Audit) | wave-012 §3 | Planner nimmt die ADR mit dem Trigger „Ergebnisse der E2E lesbar“ in die Liste des Trigger-Audits auf. |
| V-5 | INFO | `SPEC-089` „Reports werden mit Build-ID archiviert“ steht weder in „Benannt statt gebaut“ noch mit Träger in der Grenze; Grenze 7 der Sensor-Beschreibung sagt nur, dass `build/e2e-report/` nicht im Repository liegt und die Closure-Notiz den Commit nennt. In der Sache ist das eine Release-Pflicht. | `SPEC-089`; DoD 1 | Plan §3, Sensor-Beschreibung Grenze 7 | Träger (`wave-008-release`) in Grenze 7 nennen; keine Code-Änderung. |
| V-6 | INFO | Laufnachweis und Bericht prüfen den Arbeitsbaum ungleich: `e2e-lauf.sh` mit `stempel/`, `e2e-report.sh` ohne. Eine Closure, die vor den E2E-Läufen `make test` fährt und deren Stichprobe eine Messdatei neu schreibt (N-1), bekommt `sauber nein` und am Bericht Exit 2. Laut, kein falsches Grün; die Sensor-Beschreibung verlangt einen Stand ohne Änderungen vor den Läufen. | [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) | Kopfkommentare beider Skripte | Keine Aktion nötig; an der Closure die Läufe vor jedem `make test` fahren oder die Stempel davor committen. |

## Verdikt

**Nicht closure-bereit**, wegen V-1: DoD 4 sagt
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) zu, und `make stempel-check` nennt vier
Einheiten ohne gültigen Stempel. Die Behebung ist ein Lauf, kein Code. V-2 schließt mit dem `make gates` danach.

DoD 1, 2, 5 und 6 sind erfüllt; DoD 3 und 7 bis 10 gehören der Closure. Werkzeug und Selbsttest halten Plan, `SPEC-089`
soweit die Basis es trägt, `SPEC-283` Nr. 3 und 4 und die Gegenproben 1 bis 3 von
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). Der Closure-Trigger von wave-012 ist
erfüllbar.

**Übergabe an den Planner:** V-1 und V-2 an den Implementer vor der Closure, ohne weitere Verifikation: Beleg sind die
Stempel selbst und `make stempel-check` ohne Nennung. V-3 zur Wahl des Menschen (siehe Ausgang). V-4 an wave-012 §3.
V-5 in die Grenze. Die Closure fährt nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) alle E2E-Targets auf dem Stand,
der nach `main` geht, danach `make e2e-report`, und trägt in §7 je fehlender Anforderung den Träger (DoD 3).
