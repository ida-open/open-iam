# Verifikations-Report: slice-414 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-14-slice-414-review.md`). Es folgt keine weitere Nachschau.

**Gegenstand:** slice-414, Zweig `slice-414`, Kopf `22b492bc5`. Basis `4e89a068e` (Merge-Basis mit `main`); `main`
steht auf `6aab53bbe`, dazu nur Command und Skript. Der Review prüfte Kopf `d5c8ee7d0`; danach `aca358188`
(Nacharbeit zu F-1 und F-2), `a2c021477` (Plan §3) und zwei Stempel-Commits.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff. Mutationen habe ich selbst gefahren, in einer Wegwerfkopie des committeten Kopfs
(`git worktree`, nach den Läufen entfernt), `:blf-testing:cleanTest :blf-testing:test --tests '*EngineContractsTest*'`
unter `systemd-run --user --scope -p MemoryMax=8G` und `timeout`. Kein `make gates`, kein E2E-Target, kein Push.

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die Sensor-Datei.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| Wegwerfkopie am Kopf, `EngineContractsTest` | grün (BUILD SUCCESSFUL, 9 Fälle) |
| M5: `clock.changed()` aus `release()` entfernt | rot: allein der neue Fall „nach close zaehlt ein voller Puffer keinen Aufrufer des Testdoubles mehr“ (9 Fälle, 1 rot); der Hauptfall bleibt grün |
| M3′: `hold()` zählt auch nach `close` (`held++` ohne Prüfung, Rückgabe `!closed`; Zähler bleibt stehen) | rot: Hauptfall und neuer Fall (9 Fälle, 2 rot). Das ist eine andere Form als M3 im Plan (dort „und wartet“) |
| M6: `clock.changed()` aus `close()` entfernt (vom Review nicht gefahren) | **grün**, alle 9 Fälle — siehe B-1 |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| `git diff 4e89a068e..HEAD --name-only` ohne `docs/` und `stempel/` | genau zwei Dateien: `EngineContractsTest.kt` und `MemoryObservability.kt` (testFixtures); `spec/` 0 Zeilen im Diff |
| `git status` | sauber (vor diesem Report) |
| `.harness/state/gates-passed.head` / `.diffsha` | Kopf `22b492bc5`; `diffsha` gleich `tools/harness/working-tree-hash.sh` jetzt (`c536fef4…`): der Nachweis gehört zu diesem Stand (lokale Datei, nicht committet) |

Die Ursachen-Sonde (200 Aufbauten je Durchgang, 1600 insgesamt) liegt in einer nicht committeten Wegwerfkopie des
Implementers; ich habe sie nicht nachgefahren. Gestützt ist die Ursache auf die Tabelle in §3 und R4 des Reviews
(Zählung der Basis: der neue Fall rot, der Hauptfall grün). Der Quelltext stützt sie: In der Basis zählte `offer`
vor der Prüfung „Puffer voll“ (Diff).

---

## DoD je Zeile

| # | Zeile (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Ursache des Funds `[0, 0, 1, 0]` in §3 benannt, mit Lauf unter künstlicher Last belegt | **erfüllt, mit Einschränkung (A-2)** | §3 „Ursache“: das zweite Lesen von `blocked()` trifft einen Durchlauf des Fadens nach `close`, der nichts hält, aber kurz zählt; Sonde mit 8 Busy-Schleifen (`CPUQuota=800%`), 800 Aufbauten, 2 Treffer, 0 davon vor `close` gehalten; R4 bestätigt am Kopf. Die Sonde belegt den Mechanismus, nicht den Fund selbst: Der Fund `[0, 0, 1, 0]` kam in 1600 Aufbauten nicht vor, das nennt §3 offen |
| 2a | Fall wartet auf ein Ereignis statt auf eine Wandzeit | **erfüllt** | `awaitUntil(RELEASE) { adapter.blocked() == 0 }` auf der Uhr des Falls; `RELEASE` unverändert (Zeit der Uhr, §1 „kein Anheben“ gewahrt). Das Ergebnis wird als `true` je Fall festgehalten und `blocked()` danach erneut gelesen; nach `close` ist die Bedingung stabil, weil `hold()` und `close` unter `gate` laufen. Offene Schranke: die Uhr stellt ihre Zeit vor, sobald alle Fäden warten oder fertig sind; das Warten bleibt an `ManualContractClock` gebunden (§1: nicht Gegenstand) |
| 2b | Mutation, die `close` einen Aufrufer weiter halten lässt, macht den Fall rot | **erfüllt** | M1 und M4 laut Plan rot am Hauptfall und am neuen Fall; selbst gefahren: M3′ rot an beiden. M2 und M1 nicht nachgefahren (Review R1 rot für `close` ohne `closed`) |
| 2c | Zehn Läufe des Test-Tasks unter Last grün | **dem Wortlaut nach erfüllt, Aussagegrenze ehrlich getragen (A-2)** | §3: zehn Läufe `:blf-testing:cleanTest :blf-testing:test` unter 8 Busy-Schleifen grün, je 9 Fälle; derselbe Absatz nennt, dass bei 2 und 4 Treffern je 800 Aufbauten zehn grüne Läufe nichts zeigen und die Stabilität der Mechanismus und M1 bis M5 tragen. Ich habe die zehn Läufe nicht wiederholt (kein Beleg als eigener Lauf, nur der Plan) |
| 3 | `make gates` grün; E2E nur bei Auslöser nach `SPEC-542` Anm. 10 Nr. 7; `make stempel-check` ohne Einheit ohne Stempel | **erfüllt, E2E entfällt** | Gate-Nachweis lokal zum Kopf (oben); der Diff berührt weder `referenzanwendung/` noch Skripte unter `tools/repo/` noch den Rahmen nach `SPEC-513` Anm. 6: kein Auslöser, die Closure fährt kein E2E-Target. `make stempel-check` selbst grün |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-14-slice-414-review.md`, 0 HIGH; F-1 (MEDIUM) und F-2 (LOW) durch `aca358188` bearbeitet (siehe unten) |
| 5 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 „Offen bis zur Closure“ |
| 6 | Beobachtungs-Register fortgeschrieben | offen (Closure) | nichts unter `docs/plan/planning/observations/` im Diff; beide Beobachtungen bestehen (`BEO-ALL/flackernder-fall-unter-last`, `BEO-ALL/testdouble-beendet-seine-faeden-nicht`) |
| 7 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | siehe Auflage A-3 |

**DoD gegen „Ausdrücklich NICHT“ (§1) und Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1 ausschließt. Im Diff
steht nichts an `ManualContractClock` und [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md), keine andere
Fall-Klasse mit Fäden des Testdoubles (`EngineContractViolationTest` nicht berührt), `RELEASE` ist nicht angehoben.
Die DoD hat drei Liefer-Punkte (Ursache, Fall mit Mutation und Läufen, Gates) und liegt in der Grenze. Der neue Fall
trägt kein `@spec`, und §3 begründet es (keine Festlegung der Zählung von `blocked()`).

## Plan gegen Diff

| Plan §3 | Diff | Stand |
|---|---|---|
| `EngineContractsTest` update; neuer Fall zum Zählen | Hauptfall wartet auf `blocked() == 0` und hält das Ergebnis fest; neuer Fall mit eigener Uhr, die Meldungen aus dem Faden des Aufrufers zählt | gedeckt |
| `MemoryObservability` update | `gate`, `held`, `hold()`, `release()` (meldet `changed`); `close` setzt `closed` unter `gate` | gedeckt |
| `stempel/` update | 17 Stempel, nur Hash- und Messfelder; keiner gelöscht; `make stempel-check` grün; kein Hinweis auf Handschrift ([AGENTS.md §3.8](../../AGENTS.md)) | gedeckt |
| nicht im Plan | Plan §3, Review-Report | Zeitdokumente, zulässig |

Kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Keine Änderung an `spec/`. Die Berührte-Spec-Stellen-Zeile („keine“)
stimmt. Slice trägt `Welle: keine`; Zuordnung ist Sache des Planners (Vorschlag `wave-013`).

## Befunde des Reviews

| ID | Stand | Beleg |
|---|---|---|
| F-1 (MEDIUM, Meldung von `release()` ohne Fall) | **geschlossen** | neuer Fall zählt die Meldungen `changed` aus dem Faden des Aufrufers (genau eine); M5 selbst gefahren: rot allein dort |
| F-2 (LOW, KDoc) | **geschlossen** | KDoc nennt: die Uhr stellt `RELEASE` vor, sobald alle über sie gestarteten Fäden warten oder fertig sind; Rest siehe B-2 |
| F-3 (INFO, DoD-Beleg offen) | **bearbeitet** | Plan §3 trägt Mutationen M1 bis M5, Läufe unter Last, Einordnung |
| F-4 (INFO, Stempel) | bestätigt | `make stempel-check` grün |

## Befunde der Verifikation

| ID | Klasse | Befund | Beleg |
|---|---|---|---|
| B-1 | Tragende Stelle ohne Fall (wie F-1, LOW) | `clock.changed()` in `close()` ist in der Suite ungeprüft: M6 lässt alle 9 Fälle grün. Die Zeile stammt aus der Basis und ist kein Teil des Diffs; die KDoc von `MemoryObservability` sagt aber „meldet die Freigabe an clock“ für `close`. Nicht blockierend, kein Gegenstand der DoD | M6 in der Wegwerfkopie |
| B-2 | Kommentar sagt mehr als der Fall (LOW) | Das KDoc des Hauptfalls nennt „die Freigabe, die der Aufrufer der Uhr meldet“ als Gegenstand des Wartens; der Hauptfall bleibt unter M5 grün. §3 sagt selbst, dass der Hauptfall nicht an der Meldung hängt, und der neue Fall trägt sie. Nicht blockierend | M5 |

B-1 gehört in dieselbe Klasse wie F-1 des Reviews (tragende Stelle ohne Fall), nicht in eine Wiederholung nach
einer Nachrunde; die Klasse ist hier einmal gefunden und die Abdeckung der Zeilen `changed()` in `MemoryObservability`
bleibt eine Folge-Entscheidung des Planners.

## Verdikt

**Erfüllt mit Auflagen.** Die Zusagen am Code tragen: der Fall wartet auf ein Ereignis, die Ursache ist benannt und
beim Reviewer bestätigt, die Mutationen M3′ und M5 sind rot, der Diff liegt in testFixtures und `EngineContractsTest`,
kein E2E-Auslöser, keine Spec-Änderung. Die zehn Läufe unter Last sind wörtlich erfüllt und tragen ihre Aussagegrenze
im Plan. Eine Planänderung an der DoD ist nicht nötig.

### Auflagen

- **A-1 (Gate-Beleg):** Der Gate-Nachweis `make gates` Exit 0 liegt lokal zum Kopf `22b492bc5`, der nicht auf
  `main` liegt (`AGENTS.md` §6: ein Beleg mit Commit nennt einen Commit auf dem Hauptzweig). Die Closure nach dem
  Merge nennt den Stand auf `main` und die Dateien, die sich seit dem belegten Stand ändern (nur Command und Skript
  aus `main`), oder fährt neu.
- **A-2 (Aussagegrenze):** Die Closure-Notiz §7 nennt, dass die zehn Läufe die Stabilität nicht belegen, sondern
  Mechanismus und Mutationen, und dass der Fund `[0, 0, 1, 0]` selbst nicht reproduziert wurde.
- **A-3 (Closure):** §7 mit Lerneintrag; Register: `BEO-ALL/flackernder-fall-unter-last` mit Ausgang,
  `BEO-ALL/testdouble-beendet-seine-faeden-nicht` mit Beleg (der Fall wird dort nur gelesen, der Zähler des Doubles
  ist geändert); Risiken §6 mit Ausgang (Aussage nicht verloren: M5 und M3′ rot; Ursache lag im Double,
  `EngineContractViolationTest` nicht berührt). Der nicht geprüfte Deadlock durch `changed()` unter dem Monitor
  `buffer` bleibt in §3 als nicht geprüft; der Reviewer begründet ihn aus dem Quelltext (Sperrenfolge `buffer` →
  `gate`), ein Fall dafür besteht nicht. B-1 und B-2: der Planner entscheidet über einen Folge-Punkt oder
  Bestätigung ohne Aktion.
- **A-4 (Welle):** `Welle: keine` im Kopf; die Zuordnung (Vorschlag `wave-013`) trägt der Planner vor der Closure ein.
