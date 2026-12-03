# Verifikations-Report: slice-091 — 2026-12-03

**Vorbehalt.** Gleiche Maschine (open-iam-w1), anderer Kontext, eigener Arbeitsbaum (detached auf `3ba41e9e`, dem Stand
von `origin/main` beim Start). Der Lauf übernimmt keine Aussage des Implementers und keine des Review-Reports ungeprüft:
Die Kanten der fünf Diagramme, die sieben geschlossenen Lücken und die sieben Pflichtfälle sind selbst gegen die
Spezifikation und das Lastenheft gelesen. Die Trennung ist Kontext-Trennung, keine Maschinen-Trennung
(Baseline-Regelwerk `modul-08-agentenrollen.md`). Der Lauf repariert nichts.

**Frage:** Bauen wir es richtig — gegen Plan und DoD (Baseline-Regelwerk `modul-11-verification.md`). Nicht Gegenstand:
ob das Richtige gebaut wird (Validierung) und der Diff gegen Plan und Hard Rules (Review, Report
[2026-12-03-slice-091.md](2026-12-03-slice-091.md)).

**Gegenstand:** `slice-091-sicht-zustaende-der-laeufe`, `in-progress/`, Closure-Notiz offen. Commits `45653eba`,
`e079ee6a`, `9e9e5a51`, `5f8d82f1`, `76c9185f`, `3ba41e9e` (Review-Report `8c08a1ce`); Anspruch und Moves `d23e8320`,
`fa53dc6e`, `a07f73c6`. Alle liegen auf `origin/main`. **Zweitleser:** `76c9185f` und `3ba41e9e` (Probelauf zählt nicht
als Lauf, Beschriftungen, Plan) entstanden nach dem Review; dieser Lauf ist ihr erster fremder Leser.

**Gelesen:** Plan `slice-091` §1 bis §8; `spec/architecture.md` (fünf neue Diagramme samt Prosa, die Nachbardiagramme);
`SPEC-359` Nr. 1 bis 10, `SPEC-360` Nr. 1 bis 10, `SPEC-356` Nr. 5 und 6, `SPEC-357` Nr. 1 bis 4, `SPEC-363` Nr. 1 bis
9, `SPEC-366` Nr. 8 und 9, `SPEC-408` Nr. 1 bis 8, `SPEC-241` Nr. 2 und 3, `SPEC-004` a) bis h), `SPEC-484` Nr. 3 und 4,
`SPEC-087`, die Fehlercode-Tabellen;
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) bis k),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) (Lesen und
Scheitern), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m); die Pflichtfälle `QUE-E2E-007`, `-008`,
`BES-E2E-004`, `-009`, `POL-E2E-055`, `-056`, `PSEUDO-E2E-009`; die Diffs aller sechs Inhalts-Commits; der
Review-Report.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` (Stand `3ba41e9e`) | Exit 0, 1031 Dateien, 0 Befunde |
| `make gates` (Stand `3ba41e9e`) | Exit 0; `solid-check` 7 Befunde, davon 0 FAIL; Stempel gültig |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | **nicht gefahren, entfallen:** Die zehn Commits des Slice ändern allein Markdown unter `spec/` und `docs/` (Dateiliste je Commit geprüft); kein Code, Skript oder Compose ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht) |
| Mermaid-Renderer | **nicht gefahren:** keiner im Repo, kein Netz; Syntax von Hand (unten) |

Der Arbeitsbaum war nach `make gates` sauber (`git status` leer).

---

## Definition of Done, Zeile für Zeile

| # | Zeile | Urteil | Beleg |
|---|---|---|---|
| 1 | Zustandsdiagramme des Laufs einer Quelle (`ARC-093`, `SPEC-359`, `SPEC-360`) und der Bestandsaufnahme (`ARC-095`, `SPEC-363`) | **erfüllt** | 15 und 5 Kanten, je gegen die Stelle gelesen (unten); Abschnitt der Komponente, Prosa verlinkt nach `slice-077` |
| 2 | Neuableitung: zwei Zustandsdiagramme (`ARC-096`, `SPEC-408`) | **erfüllt** | 10 Kanten Neuableitung, 6 Kanten Fehleintrag; der Wortlaut „Zwei“ ist nachgeführt (F-7 des Reviews erledigt) |
| 3 | Pseudonymisierung: ein Diagramm mit `PENDING`, `RUNNING`, `COMPLETED`, `QUARANTINED` (`ARC-061`, `SPEC-241`) | **erfüllt** | 8 Kanten, alle vier Zustände |
| 4 | `make gates` grün | **erfüllt** | eigener Lauf, Exit 0; Durchstiche entfallen (oben) |
| 5 | Review durchgeführt, Report liegt vor | **erfüllt** | `docs/reviews/2026-12-03-slice-091.md`; F-1 bis F-4, F-6 bis F-9, F-11 sind im Stand behandelt, F-5 und F-8 b) nur zu Teilen (V-5, V-6), F-10 a) und b) durch `BES-E2E-009` Fall 4 und 5 |
| 6 | Doku-Update in `docs/user/` | **offen** | Kein Commit des Slice berührt `docs/user/`; Closure-Pflicht |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | **offen** | §7 trägt „offen bis zur Closure“; bewusst vor der Closure |
| 8 | Beobachtungs-Register fortgeschrieben | **offen** | wie 7 |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | **offen** | wie 7 |
| 10 | Drei Paarungen getragen | **offen** | wie 7 |

Die Zeilen 6 bis 10 sind Closure-Pflichten, sie gehören der Closure. **Die drei Liefer-Punkte (Zeile 1 bis 3), `make
gates` und der Review sind erfüllt.** Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“ ausschließt (Zeile für Zeile
verglichen): Keine verlangt eine Änderung an der Spezifikation (die Spec-Sätze stehen in §3, durch die Operator-
Beauftragung gedeckt, V-3 zu ihrer Grenze), keine verlinkt Kennungen über die Prosa der Diagramme hinaus (`slice-077`),
keine nennt eine Zustandsmaschine, die §1 ausschließt. Kein Befund an der DoD.

---

## Kantenprüfung (selbst, Kante für Kante)

Gezählt: 44 Kanten in fünf Diagrammen (Quelle 15, Bestandsaufnahme 5, Neuableitung 10, Fehleintrag 6, Pseudonymisierung
8).

* **Lauf einer Quelle (`ARC-093`).** `[*] → RUNNING` für jeden `kind`: `SPEC-359` Nr. 2 („gleich welcher `kind`“).
  `RUNNING → HELD` (Grund trifft zu, kein Probelauf): `SPEC-360` Nr. 5 mit Nr. 4 und `SPEC-359` Nr. 9. `RUNNING →
  APPLYING`: `SPEC-360` Nr. 3 d) („auf `HELD` oder `APPLYING`“), `SPEC-359` Nr. 7. `RUNNING → PROBED`: Nr. 9. `RUNNING →
  FAILED`: Nr. 5 a). `RUNNING`/`HELD`/`APPLYING → EXPIRED` mit `RESTORE`: `SPEC-366` Nr. 8, `endReason` `SPEC-359` Nr.
  1. `HELD → APPLYING`: `SPEC-360` Nr. 7 (Vier-Augen-Regel, `now` < `dueAt`). `HELD → EXPIRED` mit `HOLD_PERIOD`:
  `SPEC-360` Nr. 8, `DATA_DELETED`: Nr. 10, `SOURCE_REMOVED`: `SPEC-356` Nr. 6. `HELD → SUPERSEDED`: `SPEC-359` Nr. 3,
  nicht durch einen Probelauf (Nr. 9). `APPLYING → APPLIED` und `→ FAILED`: `SPEC-359` Nr. 8. Keine Kante aus den fünf
  Endzuständen: keine gelesene Nummer nennt einen (`SPEC-360` Nr. 7: „Ein Lauf in `FAILED` lässt sich nicht freigeben“;
  die Abweisungen der Freigabe lassen `HELD`). Keine Kante erfunden, keine fehlt. Die Prosa „höchstens ein Lauf in
  `RUNNING` oder `APPLYING`; ein Probelauf zählt dabei nicht“ gibt `SPEC-359` Nr. 3 wieder. **Trägt.**
* **Bestandsaufnahme (`ARC-095`).** `[*] → RUNNING`: `SPEC-363` Nr. 2. `COMPLETED`: Nr. 8 (nur aus `RUNNING` unter der
  `version`, Feld in Nr. 1 vorhanden). `FAILED` bei Seitenfehler, erschöpften Wiederholungen und mehr als
  `INVENTORY_MAX_ACCOUNTS`: Nr. 3. `FAILED` bei Restore: `SPEC-366` Nr. 8. `FAILED` beim Entfernen des Ziels: `SPEC-357`
  Nr. 4 d), `SPEC-363` Nr. 8 und Nr. 9 — die Beschriftungen „Restore“ und „Entfernen des Ziels durch den Betreiber“
  nennen keinen Code (F-8 a) des Reviews erledigt). **Trägt.**
* **Neuableitung (`ARC-096`).** `[*] → RUNNING`: Nr. 7 d) Satz 1. `COMPLETED`, `INCOMPLETE`: (6); `INCOMPLETE →
  RUNNING`: (6) `resumeDerivation`. `SUPERSEDED` aus `RUNNING` und `INCOMPLETE` mit den drei Auslösern: (4); die
  Begrenzung „nur die Art `AUTO_ADOPT`“ gilt allein am Ausschalten und steht jetzt in (4) ausgeschrieben; Restore als
  Auslöser: `SPEC-408` Nr. 8 (Restore schaltet die Erstübernahme aus) mit (4) „auch durch einen Restore“. Das Entfernen
  setzt jede Art ab (`SPEC-357` Nr. 4 b), (4)). Aus `COMPLETED` keine Kante: (4) „laufend oder `INCOMPLETE`“. Eine
  `RUNNING` Neuableitung mit nur `PENDING` Fehleinträgen am Ende des `cursor` hat keinen Übergang: (6) nennt beide Enden
  nur für „ohne Fehleintrag“ bzw. „jeder verbliebene `QUARANTINED`“; richtig nicht gezeichnet. **Trägt.**
* **Fehleintrag (`ARC-096`).** `[*] → PENDING`: (5). `PENDING → QUARANTINED` nach `MAX_RECALC_ATTEMPTS` mit
  `TARGET_DERIVATION_FAILED`: (5). `QUARANTINED → PENDING`, Zähler zurückgesetzt: (6). `PENDING → [*]` bei Erfolg: (5)
  „entfällt mit dem Erfolg“. Beide Zustände `→ [*]` bei `SUPERSEDED`: (4). Die Ausnahme der eigenen Person steht in der
  Prosa (6). **Trägt.**
* **Pseudonymisierung (`ARC-061`).** `[*] → PENDING` und `RUNNING` = `IN_PROGRESS`: `SPEC-241` Nr. 2. `PENDING →
  RUNNING`: `SPEC-004` b). `RUNNING → COMPLETED`: c). `RUNNING → PENDING` bei Fehler oder abgelaufener Lease: d).
  `RUNNING → PENDING` ohne Versuch: `SPEC-241` Nr. 2 b), jetzt mit „kein gebrauchter Schlüssel fehlt“ (F-3 des Reviews
  erledigt; Prosa gibt beide Fälle wieder). `PENDING`/`RUNNING → QUARANTINED`: e). `QUARANTINED → PENDING`: f),
  `SPEC-484` Nr. 4. `DISCARDED` (a, l) gilt für Läufe nicht. **Trägt.**

**Mermaid von Hand:** Alle 44 Zeilen haben die Form `A --> B : Text` (Regex, ein Skript über die fünf Blöcke), kein `;`,
`{`, `}`, `#`, kein zweiter Doppelpunkt im Text; jeder Block trägt die `init`-Zeile und den Rahmen `state " " as BGBOX {
… }` mit schließender `}`; `[*]`-Kanten stehen im Rahmen; parallele Kanten zwischen denselben Zuständen sind in
`stateDiagram-v2` gültig. Alle hinzugefügten Zeilen ≤ 120 Zeichen außer den `init`-Zeilen und vier Ein-Wort-Zeilen mit
einem Link (Ausnahme der Zeilenlänge); `make docs-check-host` bestätigt. **Nicht gerendert** (INFO-3).

---

## Die sieben geschlossenen Lücken

| Lücke | Stelle | Urteil |
|---|---|---|
| 1 Anfangszustand Lauf einer Quelle | `SPEC-359` Nr. 2 | geschlossen; jeder Übergang der Nr. 5, 7, 8, 9 beginnt in `RUNNING`; Pflichtfall nur zu Teilen (V-4) |
| 2 Anfangszustand Bestandsaufnahme | `SPEC-363` Nr. 2 | geschlossen; Pflichtfall `BES-E2E-004` |
| 3 Anfangszustand Neuableitung | `SPEC-408` Nr. 7 d) | geschlossen; `POL-E2E-055` |
| 4 Anfangszustand Fehleintrag | `SPEC-408` Nr. 7 d) (5) | geschlossen; `POL-E2E-056` |
| 5 Anfangszustand Lauf der Pseudonymisierung, `RUNNING` = `IN_PROGRESS` | `SPEC-241` Nr. 2 | geschlossen; ausgeschrieben, gegen `SPEC-004` b) bis f) vollständig; `PSEUDO-E2E-009` |
| 6 Entfernen des Ziels bei `RUNNING`-Bestandsaufnahme | `SPEC-357` Nr. 4 d), `SPEC-363` Nr. 8 und 9 | geschlossen, **widerspruchsfrei**: `COMPLETED` allein aus `RUNNING` unter der `version`; `SPEC-357` Nr. 4 e) („ruft das Ziel nicht auf“) und d) („beginnt keinen Aufruf“) stimmen; Ersatz (Nr. 4 Satz 2) lässt unberührt; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m) und [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) („kann der Bestand nicht vollständig gelesen werden, scheitert sie“) tragen; Code: V-5 |
| 7 Probelauf zählt nicht | `SPEC-359` Nr. 3 und 4 | geschlossen mit Rändern: V-1, V-2; sonst widerspruchsfrei (unten) |

**Entscheidung 7 gegen jede Nummer.** `SPEC-359` Nr. 3 (zweiter `requestRun`, Zeitpunkt, angehaltener Lauf,
`SUPERSEDED`) und Nr. 4 (Zeitplan: „seit dem letzten Start oder Ende eines Laufs, der kein Probelauf ist“, „ein
Probelauf lässt keinen entfallen“) sind untereinander und mit Nr. 9 („setzt keinen angehaltenen Lauf auf `SUPERSEDED`“)
vereinbar. `SPEC-360` Nr. 7 („seitdem kein Lauf außer Probeläufen gestartet“) stimmt; Nr. 3 d) („je Quelle läuft nur ein
Lauf …, sodass kein zweiter dazwischen zählt; ein Probelauf rechnet ebenso und schreibt keinen Satz“) bleibt wahr, weil
der Probelauf keinen Satz schreibt; offen bleibt, wo seine Rechnung gegen die Sperre läuft (V-2). `SPEC-366` Nr. 8 setzt
auch einen Probelauf in `RUNNING` auf `EXPIRED` (kein Widerspruch). `SPEC-356` Nr. 5 ohne Berührung. `SPEC-356` Nr. 6
und die Zeile `SOURCE_RUN_ACTIVE` der Fehlercode-Tabelle sagen „während eines Laufs in `RUNNING` oder `APPLYING`“:
**V-1**.

**Gegen das Lastenheft**
([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)): c) „je Quelle läuft
höchstens ein Lauf zugleich“ schweigt zum Probelauf; e) „lief die Quelle erneut (ein Probelauf zählt nicht)“ ist der
Anker, steht aber im Satz zur Freigabe; f) „ohne Wirkung“ und g) („Starten, Probelauf, Freigeben“ als getrennte
Handlungen) stützen die Lesart; Nr. 3 und Nr. 4 erweitern c) nicht, sie lesen „Lauf“ ohne den Probelauf (INFO-2). Zu e)
(„ein angeforderter Lauf tritt an seine Stelle“, „zeitgesteuerte Läufe ruhen“): erfüllt. Zu f): erfüllt (`SPEC-359` Nr.
9). Kein Widerspruch, den das Lastenheft verbietet.

---

## Pflichtfälle — Aufbau trägt das Orakel (Herstellbarkeit)

Fehlerinjektion „Planung bzw. Worker angehalten“ ist in diesem Repo bereits vorgesehen (`SPEC-087`: Fehlerpunkt exakt,
vom Test orchestriert; Vorbild `GOV-E2E-015`: „Ausführung durch Fehlerinjektion angehalten“); die Uhr setzt der Test
(`SPEC-367`), also bleiben Leases und Backoff fest.

* **`QUE-E2E-007`, erster Fall.** Probelauf P1 in angehaltener Planung `RUNNING`, P2 ebenso, angeforderter Lauf R
  (`RUNNING`, Planung angehalten) neben beiden: Nr. 3 lässt es zu. Zweiter `requestRun`: `SOURCE_RUN_ACTIVE` (R ist
  `RUNNING`). Zeitpunkt der zeitgesteuerten Quelle: entfällt (R läuft); kein weiterer Lauf entsteht (nach R liegt kein
  Zeitpunkt zwischen Start und Ende mehr). Danach `PROBED` ohne Wirkung. Herstellbar. **Zweiter Fall:** Zeitpunkt,
  während allein ein Probelauf `RUNNING` ist: startet genau einen Lauf (Nr. 4). Herstellbar. Der Anfangszustand
  `RUNNING` der Art `SCHEDULED` wird nicht gelesen: V-4.
* **`QUE-E2E-008`.** `HELD`-Lauf, dazu ein Probelauf in angehaltener Planung, Freigabe gelingt (Nr. 7: nur Lauf, der
  kein Probelauf ist, zählt). Herstellbar; die übrigen Abweisungen unverändert.
* **`BES-E2E-004`.** Erste Seite angehalten, Datensatz `iam_inventory_run` lesen (`RUNNING`), freigeben, zweiter Lauf
  mit Seitenfehler (`FAILED`, früherer Bericht bleibt). Herstellbar; Beobachtung über die Tabelle (`SPEC-366` Nr. 5
  benennt sie).
* **`BES-E2E-009`, Fall 4.** Erste Seite angehalten, früherer Bericht vorhanden, Bindung entfernen (`apply` mit
  `removedBindingIds`, Rückkehr nach Commit), Lauf und Bericht lesen vor der Freigabe der Seite: `FAILED` mit
  `INVENTORY_FAILED`/`TARGET_REMOVED`, Bericht entfallen; Seite freigeben: kein neuer Bericht, im Journal kein
  `listAccounts` nach dem Entfernen. Herstellbar; der Zeitpunkt (F-4 des Reviews) steht jetzt im Lesepunkt. Die Wendung
  „in einer Beobachtung ohne Zwischenzustand“ ist nach der Rückkehr des Entfernens nicht mehr widerlegbar (INFO-4).
  **Fall 5:** Ersatz (`bindings` mit neuer `bindingId`, `removedBindingIds` die alte, dieselbe `targetId`): kein
  Entfernen (`SPEC-357` Nr. 4 Satz 2), Lauf bleibt `RUNNING` und endet `COMPLETED`; `mappingVersion` des Laufs ändert
  sich nicht. Herstellbar. Die Fälle 1 bis 3 sind unverändert.
* **`POL-E2E-055`.** Mehr als eine Gruppe, Abbruch zwischen zwei Gruppen: `COMPLETED` ist vor dem Lesepunkt nach der
  Freigabe nicht erreichbar, das Orakel `RUNNING` hängt nicht am Zeitpunkt; nach dem Abbruch `RUNNING` (der Zustand
  ändert sich beim Absturz nicht). Herstellbar.
* **`POL-E2E-056`.** Erster Fehlschlag: `PENDING`, weil `nextRunAt` dem Backoff folgt und die Uhr feststeht; danach
  `QUARANTINED` nach `MAX_RECALC_ATTEMPTS` (der Absturz-Paar-Versuch wird vor dem Lauf festgehalten). Herstellbar.
* **`PSEUDO-E2E-009`.** Worker vor der Übernahme angehalten: `PENDING`; nach dem Commit der ersten Gruppe angehalten
  (Lease fest): `RUNNING`. Herstellbar (501 Objekte, `PSEUDONYM_REKEY_BATCH_SIZE` 500).

---

## Befunde

**Kein HIGH.** Keine DoD-Zeile ist verletzt, keine Kante fehlt oder ist erfunden, kein Orakel ist unherstellbar.

| ID | Kategorie | Befund | Stelle |
|---|---|---|---|
| V-1 | MEDIUM | **Entfernen der Quelle neben einem Probelauf: zwei Lesarten, ohne Pflichtfall.** `SPEC-356` Nr. 6 („wird während eines Laufs in `RUNNING` oder `APPLYING` mit `SOURCE_RUN_ACTIVE` abgewiesen“) und die Fehlercode-Zeile `SOURCE_RUN_ACTIVE` („Zweiter Lauf oder Entfernen während eines Laufs in `RUNNING` oder `APPLYING`“) nennen den Probelauf nicht aus. `SPEC-359` Nr. 3 sagt ihn aus der **Nummer** aus („keiner im Sinn dieser Nummer“), der Satz davor allgemein („zählt nicht als Lauf“). Szenario: Ein Probelauf steht in `RUNNING` (Planung angehalten oder Worker abgestürzt, siehe V-2), der Betreiber ruft `remove`. Eine Lesart weist mit `SOURCE_RUN_ACTIVE` ab, eine andere entfernt die Quelle, und der Probelauf endet danach auf einer `REMOVED` Quelle in einem Zustand, den keine Nummer nennt. Die Sicht zeichnet nichts dazu, kein Pflichtfall (`QUE-E2E-010` entfernt mit angehaltenem Lauf, nicht mit Probelauf). Der Plan führt den Rand nicht unter den Lücken. Wirkung auf die Sicht: keine Kante betroffen. Rolle: Planner (eine Zeile in `SPEC-356` Nr. 6 oder `SPEC-359` Nr. 3 und ein Fall). | `spec/specification.md` · „wird während eines Laufs in `RUNNING` oder `APPLYING`“; `SPEC-359` Nr. 3 |
| V-2 | LOW | **Lease und Sperre des Probelaufs ungeführt.** `SPEC-359` Nr. 3: „Je Quelle hält `iam_source_state` den laufenden Lauf mit Lease“ (Einzahl); Nr. 8: „Ein Lauf in `RUNNING` plant nach abgelaufener Lease erneut“. `QUE-E2E-007` stellt drei Läufe gleichzeitig in `RUNNING` her (P1, P2, R). Wessen Lease der Quellenstand trägt und wo ein Probelauf die seine hält, sagt keine Nummer; ebenso nicht, ob die Rechnung eines Probelaufs unter der Sperre des Quellenstands (`SPEC-360` Nr. 3 d)) neben einem `APPLYING` Lauf läuft, der Sätze schreibt. Wirkung: Wiederanlauf eines abgestürzten Probelaufs nicht festgelegt; zusammen mit V-1 kann ein Probelauf ohne Lease in `RUNNING` stehen bleiben. Kein Pflichtfall bricht ab (Abbruch betrifft den angeforderten Lauf). Das Ergebnis eines Probelaufs hat keine Wirkung, deshalb LOW. | `spec/specification.md` · „hält `iam_source_state` den laufenden Lauf mit Lease“ |
| V-3 | LOW | **Spec-Satz ohne Lücke im Plan und ohne Pflichtfall.** `SPEC-408` Nr. 7 d) (4) trägt neu „Das Ausschalten betrifft nur die Art `AUTO_ADOPT`; eine Neuableitung der Art `MAPPING` setzt es nicht ab“. Der Plan zählt sieben Lücken und sagt „je einen Satz zu den Lücken 1 bis 7“; §1 deckt Spec-Sätze nur „samt Pflichtfall“. Ein Fall setzt eine laufende Neuableitung der Art `MAPPING` dem Ausschalten oder dem Restore aus, ausgenommen: keiner (`POL-E2E-053` schaltet ohne laufende Neuableitung aus, `POL-E2E-055` hat keinen Ausschalten-Schritt). Die Kante „Ausschalten … nur die Art `AUTO_ADOPT`“ der Sicht hängt daran. Dieselbe Klasse wie F-9 des Reviews, vom Diagramm in die Spezifikation verschoben, aber ohne Fall. | `spec/specification.md` · „Das Ausschalten betrifft nur die Art“; Plan §3 „je einen Satz zu den Lücken 1 bis 7“ |
| V-4 | LOW | **Lücke 1 „gleich welcher `kind`“: `SCHEDULED` ohne Orakel.** `QUE-E2E-007` liest `RUNNING` für `PROBE` (beide) und `REQUESTED` (R); der zweite Fall sagt für den zeitgesteuerten Lauf nur „startet genau einen Lauf“, ohne Zustand. Die Zusage der Sicht „zeitgesteuert“ steht auf `SPEC-359` Nr. 2 ohne Probe. | `spec/specification.md` · `QUE-E2E-007`, zweiter Fall |
| V-5 | LOW | **Code ohne Festlegung (F-8 b des Reviews, offen).** Die Fehlercode-Zeile `INVENTORY_FAILED` beschreibt „Bestand nicht vollständig lesbar oder Grenze überschritten; `failureReason` nennt den `reasonCode` des Ziels“; `failureReason` `TARGET_REMOVED` (`SPEC-357` Nr. 4 d)) ist weder das eine noch der `reasonCode` eines Ziels. Der Lauf bei Restore trägt gar keinen Code (die Kante ist deshalb ohne). Verhalten unberührt, die Beschreibung der Tabelle ist enger als die Nummer. | `spec/specification.md` · Zeile `INVENTORY_FAILED` |
| V-6 | LOW | **`slice-130` (F-5 des Reviews): Ausgang weicht vom Regelwerk ab.** Das Baseline-Regelwerk (`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt) nennt als Ausgang ein `git mv` nach `done/` mit `Gegenstand:`; der Slice wurde gelöscht und die Kennung in Plan §3 als „nicht neu vergeben“ vermerkt. `slice-129` ist die höchste Kennung im Baum, die nächste freie ist `slice-130`; die zwei Betreff-Zeilen (`9e9e5a51`, `5f8d82f1`) nennen die entfallene. Der Vermerk steht in einem Plan, der selbst nach `done/` geht, nicht dort, wo ein Planner die nächste Nummer sucht. Schaden bei Wiederverwendung: Mehrdeutigkeit in zwei Betreff-Zeilen, kein Verweis im Baum (grep: 0). Entscheidung des Planners; ein MR wäre der Ort, wenn die Abweichung gewollt ist. | `docs/plan/planning/in-progress/slice-091-…` §3, letzter Satz |
| I-1 | INFO | **Historie nennt den Zwischenstand.** Die Zeile 2026-12-03 „… ein Probelauf in `RUNNING` ist ein Lauf mit `SOURCE_RUN_ACTIVE` …“ gilt nicht mehr; die übernächste Zeile hebt es auf. Eine Historie-Zeile ist ein Protokoll und wird nicht rückwirkend geändert; kein Befund, ein Leser der Historie liest beide. | `spec/specification.md` · Historie |
| I-2 | INFO | **Lesart des Lastenhefts.** [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c) „höchstens ein Lauf zugleich“ schweigt zum Probelauf; Lücke 7 liest ihn nicht hinein (gestützt auf e), f), g)). Wer c) mit Probelauf liest, findet `SPEC-359` Nr. 3 zu weit. Das Lastenheft sticht; die Lesart ist verträglich, nicht belegt. Bleibt sie nicht gewollt, ist es ein Change Request des Lastenhefts, der Slice ändert nichts. | `spec/lastenheft.md` · „höchstens ein Lauf zugleich“ |
| I-3 | INFO | Mermaid nicht gerendert (kein Renderer im Repo, kein Netz); die fünf Blöcke verwenden dieselben Konstrukte wie die Vorgänger (wie `slice-090` V-6). Plan-Kopf „Berührte Spec-Stellen“ nennt `SPEC-360`, das kein Commit ändert (es steht als Quelle des Diagramms in der DoD); `SPEC-356`, `SPEC-366`, `SPEC-004`, `SPEC-484` stehen nicht darin; die Konvention der Vorlage („wo das Zielelement eine Kennung trägt“) lässt beides zu. | `spec/architecture.md`; Plan-Kopf |
| I-4 | INFO | `BES-E2E-009` Fall 4: „Lesen … in einer Beobachtung … kein Zwischenzustand“ nach der Rückkehr des Entfernens kann die Atomarität („in derselben Transaktion“) nicht zeigen, beide Transaktionen sind dann committet; nur ein nebenläufiger Leser vor und nach dem Commit zeigte sie. Dieselbe Güte hat die Atomarität der Teile a) bis c) von `SPEC-357` Nr. 4. Kein Widerspruch. | `spec/specification.md` · `BES-E2E-009` |

**Plan-Kopf gegen Diff.** „Berührte Spec-Stellen“ enthält jede geänderte Nummer: `SPEC-359` Nr. 2, 3, 4; `SPEC-363` Nr.
2, 8, 9; `SPEC-357` Nr. 4; `SPEC-408` Nr. 7 d); `SPEC-241` Nr. 2; die sieben Pflichtfälle (`QUE-E2E-007`, `-008`,
`BES-E2E-004`, `-009`, `POL-E2E-055`, `-056`, `PSEUDO-E2E-009`) und die vier Kennungen der Sicht. Die Zusage „Fünf
Zustandsdiagramme“ stimmt (Review F-6 behoben), die Kante „Entfernen des Ziels“ steht in der Kantenliste von §3. Die
Zusage „je einen Satz zu den Lücken 1 bis 7“ ist enger als der Diff (V-3). Frische-Marker `Letzte Änderung` `2026-12-03`
stimmt mit dem Datum der Commits.

**Decken-Regel in `spec/`.** Die hinzugefügten Zeilen beider Dateien nennen keine Welle, keinen Slice, keine ADR, keinen
Commit-Hash (grep über den Diff `e079ee6a~1..HEAD`: 0); `muss`/`darf nicht`/`soll` in neuen Zeilen: 0; Prosa und Kanten
der Sicht sind derivativ. Lastenheft unverändert. **Kein Befund.**

---

## Negativbefunde (geprüft, ohne Befund)

| Gegenstand | Ergebnis |
|---|---|
| Fehleintrag, Pseudonymisierung: alle Kanten und Beschriftungen gegen `SPEC-408` Nr. 7 d) (4) bis (6), `SPEC-241` Nr. 2, `SPEC-004` | geprüft, ohne Befund |
| Bestandsaufnahme gegen `SPEC-363`, `SPEC-366` Nr. 8, `SPEC-357` Nr. 4 und gegen [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m) | geprüft, ohne Befund (Code: V-5) |
| Lauf einer Quelle: 15 Kanten; „kein Übergang aus den fünf Endzuständen“ | geprüft, ohne Befund |
| Neuableitung: 10 Kanten; Auslöser (4); `AUTO_ADOPT`-Begrenzung gegen `SPEC-357` Nr. 4 b) | geprüft, ohne Befund (Fall dazu: V-3) |
| `SPEC-359` Nr. 3/4/9 mit `SPEC-360` Nr. 3 d), 7, 8, `SPEC-366` Nr. 8 untereinander | geprüft, ohne Widerspruch (Ränder V-1, V-2) |
| Entscheidung 6 mit `SPEC-357` Nr. 4 e), `SPEC-363` Nr. 8, Index `active_target_id` | geprüft, ohne Widerspruch |
| [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e), f), g) gegen Lücke 7 | geprüft, ohne Widerspruch (Lesart: I-2) |
| Pflichtfälle `POL-E2E-055`, `-056`, `PSEUDO-E2E-009`, `BES-E2E-004`, `QUE-E2E-008` | geprüft, herstellbar, ohne Befund |
| Mermaid-Syntax, Zeilenlänge, Verlinkung der Kennungen, `make docs-check-host` | geprüft, ohne Befund |
| Frische-Marker, keine Historie in der Sicht, keine neue Anforderung unter `ARC-*` | geprüft, ohne Befund |
| `git mv` und Inhalt getrennt (§3.3): `d23e8320`, `a07f73c6` reine Moves, `fa53dc6e` allein Inhalt | geprüft, ohne Befund |
| Commit-Betreffzeilen: je `LH-*`- oder `slice-*`-Kennung, keine `SPEC-*`/`ARC-*` | geprüft, ohne Befund |
| DoD gegen „Ausdrücklich NICHT“ und §3 | geprüft, ohne Befund |

---

## Urteil und Übergabe

**DoD-Urteil:** Die drei Liefer-Punkte, `make gates` und der Review sind **erfüllt**; die fünf Closure-Pflichten (Zeile
6 bis 10) sind **offen** und gehören der Closure. Kein HIGH, ein MEDIUM, fünf LOW, vier INFO. Der Slice ist aus Sicht
der Verifikation closure-fähig, sobald der Planner V-1 entschieden hat (Zeile in der Spezifikation und ein Fall, oder
als offener Rand im Slice festgehalten) und die Closure-Notiz die Ausgänge trägt.

**An den Planner:** V-1 (Entfernen neben Probelauf) und V-2 (Lease des Probelaufs) sind die Folge der Entscheidung 7 und
brauchen eine Zeile in `SPEC-356` Nr. 6 bzw. `SPEC-359` Nr. 3; V-3 und V-4 je einen Prüffall; V-5 eine Zeile der
Fehlercode-Tabelle; V-6 die Entscheidung, ob `slice-130` nach `done/` geht. Keiner davon ändert die Sicht.
**Konflikt-Pfad:** nicht eröffnet, kein HIGH, kein Rollen-Widerspruch.
