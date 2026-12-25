# Review-Report: Planreview slice-767 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-767 auf `plan-start` `544a606a4`; Code auf slice-296 `a58d6f805` und
slice-434 `0f813965a`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-401 Nr. 4 a) (4) bis (7) und h), SPEC-004, SPEC-124, SPEC-441 Nr. 9 (`PERS-CT-24`), SPEC-454
Nr. 3 c); [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
[ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md); `AGENTS.md` (Hard Rules); Vorarbeiten
`2026-12-25-slice-642-plan-review.md` und `2026-12-25-spec-401-warten-auf-neuberechnung-review.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Fehlt das noch nicht berechnete Attribut am Objekt, etwa nach einer ersten Aktivierung, scheitert ein Befehlsfeld, das es liest, mit `EVALUATION_ERROR`; das zählt als Versuch. Nach acht Versuchen endet die Instanz mit `FAILED`, ein Entzug bleibt aus. Verlangt ist Warten. Die Auswertung gibt ihre Lesungen bei einem Fehler nicht zurück; wer das Warten aus den Lesungen des Ergebnisses ableitet, übersieht den Fall. Keine Zelle deckt ihn. | SPEC-401 Nr. 4 a) (4) „fällt keine Wahl“ | Plan §3 · W1, W11; `ProcessStepEvaluation.kt` · „Feld $name ohne Wert“ | ja — Zelle W21 | Fehlerweg ohne Fall |
| F-2 | MEDIUM | Die neue Spalte fehlt in jeder vorhandenen Datenbank. Der Speicher schreibt den Auftrag mit fester Spaltenliste; ohne Nachrüstung scheitert dort jede Übernahme eines Auftrags. Der Plan nennt weder ein Migrationspaar noch die Anleitung. Für `step_deferrals` gab es beides. | `docs/referenzanwendung/registry-text-upgrade.md` §Prozesswartezeiten und Aufträge nachrüsten; SPEC-004 „Fehlt es im Bestand“ | Plan §3, Dateitabelle; `PostgresRecalculationStore.kt` · „UPDATE blf_recalculation_job SET“ | ja — W22 | Bestand ohne Nachrüstung |
| F-3 | MEDIUM | Instanzen ohne `originalState` wartet der Plan nicht aus. Für sie gilt (4) nicht, also auch das Warten nicht. Der Satz hat weder Zelle noch Zeile in der Satztabelle; ebenso ein anderer Auslöser als `ObjectChanged.v2` am `EVALUATE_RULE`. | SPEC-401 Nr. 4 a) (6) „(1) bis (5) und (7) gelten für sie nicht“; (4) „unter `ObjectChanged.v2`“ | Plan §3 · W5, Satztabelle | ja — W23 | Zusage ohne Fall |
| F-4 | MEDIUM | W5 prüft die fremde Schreibung „an einer Quelle“, nicht an derselben Position nach der eigenen. Dort liegen beide Einträge am selben Objekt und Attribut; unterschieden werden sie allein durch die Objektversion (`causeVersion`). Wer nur die Position vergleicht, lässt U den eigenen Entzug durch wiederholtes Schreiben ohne Ende aufschieben. | SPEC-401 Nr. 4 a) (4) „aus einer eigenen Schreibung“ | Plan §3 · W5; `RecalculationScheduler.kt` · „causeVersion = change.version“ | ja — W5 | Mutation nicht erfasst |
| F-5 | MEDIUM | W18 f) prüft die Wiederaufnahme. Sie ist im Code nicht umgesetzt: Es gibt allein den Port `RecalculationJobPort`, seine Umsetzung plant slice-522. Der Fall lässt sich hier nicht bauen, und die Pflicht fehlt dort. | SPEC-004 „die Wiederaufnahme entfernen es“; SPEC-489 | Plan §3 · W18; slice-522 §3 | ja — W18 | Zelle ohne Gegenstand |
| F-6 | LOW | `POLICY_LIMIT_EXCEEDED` erreicht die Buchung auf zwei Wegen: als Ausnahme und aus `writeCompared` nach der Rechteprüfung. Beide übergeben heute nur „kein Versuch“, keinen Code. `POLICY_UNAVAILABLE` kommt auch aus einer Ladeabweisung des Modells. W18 nennt die Wege nicht. | SPEC-004 `lastCode` | `RecalculationRunner.kt` · „JobFailure(countsAttempt = false)“, „modelFailure“ | ja — W18 | Zweiter Weg nicht genannt |
| F-7 | LOW | §4 nennt für die DDL-Stände allein slice-280. Auch slice-771, slice-316 und slice-561 erzeugen sie; `Basiskomposition.kt` ändern auch slice-073, slice-316, slice-572 und slice-615. | `AGENTS.md` §6 | Plan §4 | nein — Review | Berührung nicht genannt |

## Wortlaute

**§3, Matrix (F-1 bis F-6):** W5 in der Spalte „Klasse“ beginnen mit

> ausstehende Neuberechnung aus fremder Schreibung a) an einer anderen Quelle ohne Zwischenwert, b) an derselben
> Position nach der eigenen Schreibung, deren Aufträge fertig sind;

und als rote Mutation ergänzen: „allein Objekt und Attribut des Eintrags verglichen“.

W18: in der Klasse „f) nach b) Quarantäne“ statt „f) nach b) Quarantäne und Wiederaufnahme“, dazu am Ende: „b) je als
Ausnahme und aus der Rechteprüfung beim Rückschreiben (`writeCompared`); a) je als Ausnahme und als Ladeabweisung des
Modells“.

Neue Zeilen:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W21 | eine Aktivierung führt die Regel ein, das Attribut fehlt am Objekt noch: a) ein Befehlsfeld liest es, und die Auswertung scheitert, für O und für N; b) ein `EVALUATE_RULE` liest es, und die Regel ergibt ohne den Wert „nein“; c) Gegenprobe zu a): keine Neuberechnung steht aus | a) und b) wartet, `stepAttempts` gleich, kein Regelergebnis; c) zählt einen Versuch | Unit | Warten allein nach einer gelungenen Auswertung geprüft; fehlendes Attribut gilt als nicht gelesen |
| W22 | Bestand ohne die Spalte `last_code`: Migrationspaar, danach Übernahme und Abschluss eines vorhandenen Auftrags | Auftrag unverändert, `lastCode` fehlt; Übernahme und Abschluss gelingen | Integration | Paar fehlt; Spalte als Pflichtfeld |
| W23 | eigene Schreibung, Auftrag `PENDING`: a) Bestandsinstanz ohne `originalState`, b) `EVALUATE_RULE` einer Instanz mit anderem Auslöser als `ObjectChanged.v2` | wartet nicht, Verhalten wie bisher | Unit | wartet ohne Blick auf Liste und Auslöser |

Nach der Matrix, als Absatz:

> **Abfrage und Lesung:** Der Schritt ermittelt zuerst, welche berechneten Attribute des auslösenden Objekts ausstehen,
> und wertet danach aus. Er wartet, wenn ein Kandidat eines davon liest, auch wenn dessen Auswertung scheitert; die
> Auswertung nennt ihre Lesungen deshalb auch im Fehlerfall. Eine Schreibung ist die eigene, wenn `causeId` und
> `causeVersion` des Eintrags oder Auftrags das Objekt und eine Version nennen, deren `processWrite` die `instanceId`
> trägt.

**§3, Satztabelle:** ergänzen

| Satz | Ausgang |
|---|---|
| (4) „fällt keine Wahl“, auch wenn die Auswertung scheitert | W21 |
| (6): Bestandsinstanz ohne Liste; (4) allein unter `ObjectChanged.v2` | W23 |
| `SPEC-004`: `lastCode` fehlt im Bestand | W22 |
| `SPEC-004`: Wiederaufnahme entfernt `lastCode` | Ausnahme: slice-522 baut die Wiederaufnahme |

**§2:** Im Liefer-Punkt „Warten“ W21 ergänzen, in „Kein Warten“ W22 und W23; die letzte Zeile der Satztabelle ebenso.

**§3, Dateitabelle:** ergänzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessStepEvaluation.kt` in `blf-engine`, `ProcessReadCauses.kt` in `blf-api` | update | Lesungen auch bei gescheiterter Auswertung |
| `DdlFixtureQuellen.kt`, Migrationspaar unter `src/integration/fixtures/ddl/`, `NeutralesUpgradeIntegrationTest.kt` | update | Spalte `last_code` im Bestand (W22) |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Spalte `last_code` nachrüsten, bevor die neue Anwendung startet |

**slice-522, §3, Matrix oder DoD (F-5):**

> Die Wiederaufnahme eines Auftrags entfernt `lastCode` (`SPEC-004`): Ein Auftrag mit `lastCode`, der in `QUARANTINED`
> steht, trägt nach `ResumeRecalculationJob` keines. Rote Mutation: Das Feld bleibt stehen.

**§4 (F-7),** nach dem Start:

> **Berührungen:** slice-771, slice-316 und slice-561 erzeugen ebenfalls DDL-Stände; slice-073, slice-316, slice-572 und
> slice-615 ändern `Basiskomposition.kt`. Wer später auf `main` geht, erzeugt die Stände und die Sollform neu. Läuft
> einer davon zugleich, stimmt der Koordinator die Reihenfolge vor dem Start ab.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| W1, W15, W16, W20 (Reihenfolge der Abfragen) | geprüft gegen SPEC-401 Nr. 4 a) (4), ohne Befund |
| W2, W4, W11 (Aktivierung, `POLICY_LIMIT_EXCEEDED`, unbestimmtes Attribut) | ohne Befund; W2 b) folgt der Regel für den Bestand |
| W3, W19 (Quarantäne, erschöpfte Versuche mit abgelaufener Lease) | ohne Befund; passt zu `recoverExhausted` im `RecalculationRunner` |
| W6 (Zählgrenze) | stimmt: Das Backoff vor dem Jitter ist beim achten Durchlauf 256 s, ab dem neunten 300 s |
| W10, W17 | ohne Befund; `fail` prüft Lease, Abbruch und Mandant vor der Buchung |
| W12 | prüfbar; `blockWaits` steht schon an der Instanz |
| W13 | deckt sich mit „Zwischenwerte“, auch am verbundenen Objekt; dessen Auftrag nennt `jobs` am offenen Eintrag |
| SPEC-454 Nr. 3 c) | erfüllt: `advance` liefert `WAIT` aus `nextRunAt` |
| slice-434 | ändert die betroffenen Stellen des `RecalculationRunner` nicht; die Startbedingung genügt |
| Schnitt zu slice-642, slice-652, slice-773 | stimmt, keine Lücke zwischen den Plänen gefunden |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Fehlerweg ohne Fall · Bestand ohne Nachrüstung · Zusage ohne Fall · Mutation nicht erfasst ·
Zelle ohne Gegenstand · Zweiter Weg nicht genannt · Berührung nicht genannt

## Verdikt

**Baubar:** noch nicht; ja, sobald F-1 bis F-5 eingearbeitet sind, die Startbedingungen aus §4 erfüllt sind
(slice-642, slice-296, slice-434 und slice-280 in `done/`) und der Nutzer den Bau freigibt. Eine Nachschau ist nicht
nötig, wenn die Wortlaute unverändert übernommen werden. Mit F-1 und F-2 wächst der Umfang; die in §4 genannte
Rückführung, `lastCode` mit Port, Speicher und DDL als eigener Slice voraus, trennt sauber (W18, W22).

## Review-Report: Nachschau zum Plan slice-774 — 2026-12-25

**Review-Art:** Plan, Nachschau auf §1 bis §4 und auf den Schnitt aus slice-767 · **Gegenstand:** slice-774 und
slice-767 auf `2919ccd0f` · **Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

Nur gelesen: kein Gate, kein Testlauf. Grundlage ist der Bericht `2026-12-25-slice-767-plan-review.md`.

| Gegenstand | Ausgang |
|---|---|
| slice-774 §1, §2 | ohne Befund; einzeln lieferbar, Ausschlüsse mit Träger |
| slice-774 §3: W18, W22, Satztabelle | ohne Befund; jeder Satz zu `lastCode` in SPEC-004 hat Zelle oder Träger |
| slice-774 §4 | ohne Befund; slice-296 ist über slice-642 gedeckt |
| F-1, F-3, F-4 in slice-767 | behoben: W21, W23, W5, Absatz „Abfrage und Lesung“ |
| F-2, F-6 in slice-774 | behoben: W22, Migrationspaar, Anleitung; W18 mit beiden Wegen |
| F-5 | behoben: Pflicht mit roter Mutation in slice-522 |
| F-7 | behoben in beiden Plänen |

## Finding

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Beim Schnitt ging in slice-767 `signaturstand.txt` verloren; er stand allein in der entfernten Zeile zu `lastCode`. slice-767 ändert weiter `ProcessReadCauses.kt` und den Port der Abfrage in `blf-api`. | SPEC-532 | slice-767 §3, Dateitabelle | ja — `make port-signaturen-check` | Beim Schnitt verlorene Datei |

**Wortlaut N-1,** slice-767 §3, Dateitabelle, erste Spalte der Zeile zu `ProcessStepEvaluation.kt`:

> `ProcessStepEvaluation.kt` in `blf-engine`, `ProcessReadCauses.kt` in `blf-api`, `signaturstand.txt`

Sonst ging nichts verloren.

**Verdikt:** slice-774 ist baubar, sobald slice-642, slice-434 und slice-280 in `done/` liegen und der Nutzer den Bau
freigibt. N-1 betrifft allein slice-767 und blockiert nicht.
