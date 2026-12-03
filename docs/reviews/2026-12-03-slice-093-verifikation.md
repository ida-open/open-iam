# Verifikation slice-093: Anfangszustände in der Spezifikation — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und
die Zusagen von `SPEC-004` k), `SPEC-124`, `SPEC-239` Nr. 3 f), `SPEC-454` Nr. 3, 4, 7, `SPEC-462` Nr. 3 und Nr. 6 a),
[LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und 5, `ARC-003`, `ARC-004`, `ARC-061` mit
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), nicht gegen den Diff; den
hat das [Review](2026-12-03-slice-093.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-093 w1 (architect), reviewt hat w2
(0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO), eingearbeitet in `27469b6` (Spec) und `aec6285` (Sicht). Keine Aussage daraus ist
ohne eigene Lesung der Spec-Stellen und des Codes übernommen.

**Stand:** `aec6285` (Spec `92bb5e1`, `1b961ac`, `fb93daa`, `27469b6`; Sicht `0429f5d`, `aec6285`; Plan `06e607b`),
Arbeitsbaum `/Development/open-iam-verif-093` (detached).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle drei Liefer-Punkte sind bestätigt; jede Kante und Aussage der Sicht hat eine Spec-Stütze, die
Festlegung zu `SPEC-454` Nr. 7 widerspricht weder `SPEC-462` Nr. 6 a) noch `SPEC-454` Nr. 4. `make architecture-check`:
0 Befunde. `make docs-check-host`: 735 Dateien, 0 Befunde. Befunde: 0 HIGH, 0 MEDIUM, 2 LOW, 2 INFO. Offen sind die
Closure-Zeilen. slice-093 ist aus Sicht der Verifikation verifiziert, bis auf die Closure.

## DoD-Zeilen

**Spezifikation (bestätigt).**
- `SPEC-004` k): `PENDING`, `attempts` 0, `nextRunAt` gleich Anlagezeit, `leaseVersion` 0, ohne `leaseUntil`. Code:
  `RecalculationScheduler` setzt `status = PENDING`, `nextRunAt = clock.now()`, `leaseVersion = 0`; die Menge in a)
  und die Übergänge b) bis f) gehen von `PENDING` aus. Die vier Anlagepfade (Mutation, Consumer, Aktivierungs-Worker,
  Nachholen) stehen jetzt im Satz und decken
  [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und Nr. 5
  (Nr. 4: Aktivierungsauftrag, Worker legt
  Aufgaben an; Nr. 5: Nachholen ohne Ereignis). Review F-2 und F-4 (Auftrag) sind damit gelesen und erledigt.
- `SPEC-124`: `RUNNING`, `currentStep` am ersten Schritt, `stepAttempts` 0, sofort fälliges `nextRunAt`, gesetzt in der
  Anlage durch `ProcessStarter` bzw. die Rolle `process`. Code: `ProcessKernel.start` schreibt `step_attempts` 0,
  `next_run_at` = jetzt, `lease_version` 0, `current_step` = erster Schritt. Die Verweise lösen auf (`SPEC-440` Nr. 6 h)
  nennt `ProcessStarter` und die Anlage im Commit; `SPEC-454` Nr. 11 führt `nextRunAt` „sofort“). Die Abweichung des
  Codes (Review I-1): `ProcessKernel.start` schreibt `COMPLETED`, wenn `settle` für den ersten Schritt `END` liefert.
  `settle` liefert `END` allein über `BRANCH`-Schritte; ein `BRANCH` als erster Schritt ist nach `SPEC-462` Nr. 3
  („früher in der Liste stehender `EVALUATE_RULE`“) ausgeschlossen. Der Zweig ist für gültige Definitionen
  unerreichbar, die Spec-Aussage „allein in `RUNNING`“ stimmt für jede zulässige Eingabe (V-3).
- `SPEC-239` Nr. 3 f): `REQUESTED`, `requestedBy`, `requestedAt`, `expiresAt` gleich `requestedAt` plus
  `REIDENTIFICATION_GRANT_TTL`, `approvedBy`/`approvedAt`/`usedAt` fehlen. Gegen a) (Zeitpunkt der Frist bei
  `REQUESTED`) und Nr. 5 (`phase` `REQUESTED`) gelesen: stimmig. Am Code nicht belegbar: Es gibt keinen Quelltext zu
  `ReidentificationGrant` und kein `REIDENTIFICATION_GRANT_TTL` (`RecordIdentityDirectory` führt die Re-Identifizierung
  nicht); die Zusage ist Zielbild (V-3).
- „Mit der Stelle, die ihn setzt“: k) nennt die Anlage nach `SPEC-026` und die Pfade, `SPEC-124` `ProcessStarter` bzw.
  die Rolle `process`, f) die Anforderung. Erfüllt.

**Wartende Instanz (bestätigt, mit V-1).** `SPEC-454` Nr. 7: Das Vormerken eines zählenden Ereignisses setzt in
derselben Transaktion `nextRunAt` auf `now`, allein bei einer Instanz, deren aktueller Schritt `WAIT_FOR_EVENT` auf
diesen Typ wartet und die dort wartet; jede andere (laufender Backoff, `WAIT_FOR_TIMER`) behält `nextRunAt`. Damit ist
die zweite Lesart des Reviews (F-1) ausgeschlossen, in der Spezifikation und nicht allein in der Roadmap. Gegen
`SPEC-462` Nr. 6 a): Das Vormerken an jeder laufenden Instanz, die am oder nach dem Schritt wartet, bleibt; Nr. 7 legt
nur fest, wessen Fälligkeit es berührt, ohne das Vormerken zu ändern. Gegen `SPEC-454` Nr. 4: `wake` mit Adapter
unverändert; Nr. 7 sagt „mit Adapter führt der Worker nichts aus; das Setzen von `nextRunAt` bleibt“, „beim nächsten
Lauf“, „keine Zusage zur Latenz“; kein Widerspruch zu Nr. 3 b) (früher Aufruf `WAIT`) und Nr. 11 (`nextRunAt` „sofort“
ist eine zulässige Form). Die Prosa unter der Sequenz an `ARC-004` nennt die Festlegung und den Ausschluss der anderen
Instanzen statt des Hinweises auf die offene Frage; der Hinweis ist weg (gesucht). Das Sequenzdiagramm selbst ist
unverändert („Instanz führen, sobald `nextRunAt` erreicht ist“); die DoD sagt „die Sequenz zeigt die Festlegung“ und ist
durch Diagramm samt Prosa darunter erfüllt, nicht durch das Diagramm allein (V-2).

**Sicht (bestätigt).** Je Kante eine Spec-Stütze: `[*] --> PENDING : Anlage` (`SPEC-004` k)), `[*] --> RUNNING : Anlage
mit dem ersten Schritt` (`SPEC-124`), `[*] --> REQUESTED : Anforderung` (`SPEC-239` Nr. 3 f)). Die Kante liegt je
innerhalb von `state " " as BGBOX { … }` wie bei den Nachbardiagrammen; die Prosa verlinkt die Stellen. Die Kante zu
`ARC-003` heißt nach `aec6285` nur „Anlage“ und deckt damit alle vier Pfade (F-2 des Reviews).

**`make gates` grün.** Kein Beleg des Implementer-Laufs im Repo geprüft; das Review nennt ihn nicht
Eigen gefahren: `architecture-check` und `docs-check-host`. `make gates` und `make test` habe ich nicht gefahren,
Grund: Der Slice ändert allein `spec/` und `docs/plan/`, keine Gate-Eingabe außerhalb dieser Läufe. Die Zeile steht
offen (Closure).

**Review durchgeführt (bestätigt).** Report `docs/reviews/2026-12-03-slice-093.md` liegt vor, von einer anderen Rolle;
Nachführung in `27469b6` und `aec6285` stimmt mit F-1 bis F-4 überein (siehe unten).

## Nachführung des Reviews (eigene Lesung)

F-1 (zwei Lesarten): in `27469b6` geschlossen, siehe oben. F-2 (Anlagepfade): geschlossen; die Sicht sagt „Anlage“.
F-3 (Latenz, „der Worker“): „beim nächsten Lauf“, „keine Zusage zur Latenz“; „der Worker“ bleibt im Satz ohne Namen, der
Satz davor nennt `blf-process`, der Satz danach trennt den Fall mit Adapter. Ausreichend. F-4 (`nextRunAt`, Lease,
`expiresAt`): geschlossen, `leaseUntil` „ohne“ passt zum Code (kein Lease bei der Anlage). I-1: V-3. I-2: V-2. I-3
(positiver Fall nicht in der Roadmap): V-4. I-4 (Kopf): V-1. I-5 (Historie): die letzte Zeile trägt die Einengung.

## Sensoren

- `make architecture-check` (a-check, Docker; `docker ps` zeigte keinen fremden Lauf): `gesamt: 0 Befund(e)`;
  Umgebung 31/31.
- `make docs-check-host`: pinsync 2 Pins, linelength 725 Dateien, 80822 Zeilen, gesamt 735 Dateien, 0 Befunde.
- Durchstiche: nicht erforderlich nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 a); die Änderung liegt allein unter `spec/` und `docs/`, nicht gefahren.
- Mermaid von Hand gelesen (kein Renderer): drei hinzugefügte Kanten `[*] --> Zustand : Text`, ohne Semikolon, im
  `BGBOX`-Rahmen, Zustandsnamen ohne Leerzeichen, Fences geschlossen. Kein Syntaxfehler gefunden; gerendert ist nichts.

## Straten-Regeln

`git diff 92bb5e1~1..HEAD` von `spec/`: keine ADR-, Slice-, Wellen-Kennung und kein Commit-Hash in den Zeilen dieses
Slice (gesucht); `spec/lastenheft.md` unberührt (0 Zeilen). Historie der Spezifikation: die Zeilen dieses Slice haben je
zwei Zellen (Datum, Änderung) und das Datum 2026-12-03. Sicht: keine Historie, `**Letzte Änderung:** 2026-12-03`; kein
Wort „muss“/„darf nicht“, keine neue `ARC-*`-Kennung, keine Welle. Zeilenlänge: `d-check linelength` grün. Im Diff des
Bereichs stehen auch Zeilen anderer Slices (Leistungsmessung, `SPEC-203`); sie gehören nicht zu slice-093 und sind nicht
geprüft.

## Plan gegen Diff

- **Kopf „Berührte Spec-Stellen“:** nennt `SPEC-454` Nr. 3 und `SPEC-462` Nr. 6; beide sind nur gelesen, nicht
  geändert, und stehen ungeändert im Kopf (V-1). Der Diff ändert zusätzlich keine Stelle, die der Kopf nicht nennt.
- **§3:** Datei-Tabelle (`spec/specification.md`, `spec/architecture.md`) stimmt mit dem Diff. „Stand der Umsetzung“
  endet auf `06e607b` und ist nach `27469b6` und `aec6285` nicht nachgeführt (V-1).
- **§6:** ein Risiko, Ausgang „bei Closure“; das ist ein Termin, noch kein Ausgang (offene Closure-Zeile).
- **Pflichtfälle zu `SPEC-454` Nr. 7:** Roadmap-Zeile `wave-004-kern` gelesen: „Pflichtfälle zu `SPEC-454` Nr. 7,
  benannt statt gebaut: Vormerken ohne wartende Instanz setzt nichts, eine Instanz in anderem Zustand als wartend wird
  nicht vorgezogen (`slice-093`)“. Beide Fälle genannt, Träger `wave-004-kern`. Nach `27469b6` steht das Verbot
  auch in der Spezifikation (Nr. 7), die Roadmap trägt nur den Nachweis. Der positive Fall (Vormerken setzt `nextRunAt`
  mit und ohne Adapter) steht dort nicht eigens (V-4).
- **Drei Liefer-Punkte:** Spezifikation, Wartende Instanz, Sicht; „Fälligkeit bei vorgemerktem Ereignis“ ist in §3 die
  Begründung der Datei-Tabelle, kein vierter Punkt. Zerlegungsregel gehalten. Die DoD sagt nichts zu, was §1
  („Ausdrücklich NICHT“: neue Zustände, Lastenheft, andere Zustandsmaschinen) oder „benannt statt gebaut“ ausschließt;
  das Lastenheft ist unberührt, die Menge der Zustände unverändert.
- **DoD „Doku-Update in `docs/user/`“:** `docs/user/` besteht, der Slice ändert dort nichts, und die Zeile ist weder
  als nicht anwendbar begründet noch erfüllt (V-2).

## Befunde

| ID | Stufe | Befund | Ort | Klasse |
|---|---|---|---|---|
| V-1 | LOW | §3 „Stand der Umsetzung“ und der Kopf sind nach dem Review nicht nachgeführt: §3 nennt für `SPEC-454` Nr. 7 nur „setzt `nextRunAt` der wartenden Instanz auf `now`“ und für `SPEC-004` k) nicht die vier Anlagepfade, `nextRunAt`, Lease und für `SPEC-239` Nr. 3 f) nicht `expiresAt`; der Kopf nennt `SPEC-454` Nr. 3 und `SPEC-462` Nr. 6 als berührt, geändert sind sie nicht. Das Plan-Dokument sagt weniger als die Spec und führt eine weitere Zeile, die mit dem Stand nicht mehr übereinstimmt. | Plan §3 und Kopf | Plan hinter dem Diff |
| V-2 | LOW | Die DoD sagt zwei Dinge zu, die der Bestand nicht trägt: „die Sequenz an `ARC-004` zeigt die Festlegung“ (das Sequenzdiagramm ist unverändert; die Festlegung steht in der Prosa darunter) und „Doku-Update in `docs/user/`“ (kein Update, `docs/user/` besteht). Befund an der DoD, nicht am Code: Die Closure-Notiz nennt die Prosa als Beleg der ersten und begründet die zweite als nicht anwendbar (Spec und Sicht tragen keine Bedienung). | Plan §2 | DoD sagt Ungebautes zu |
| V-3 | INFO | `SPEC-124` „allein `RUNNING`“ und `SPEC-239` Nr. 3 f) haben keinen vollständigen Beleg am Code: `ProcessKernel.start` kennt einen `COMPLETED`-Zweig (für gültige Definitionen unerreichbar, siehe oben), Quelltext zu `ReidentificationGrant` und `REIDENTIFICATION_GRANT_TTL` fehlt. Die Zusagen sind Spec-intern stimmig; der Beleg am Code steht aus. Zuständigkeit: Implementer von `wave-004-kern` bzw. `wave-005-iam`. | `ProcessKernel.kt`; kein Code | Zielbild |
| V-4 | INFO | Die Roadmap-Zeile nennt die zwei Verbots-Pflichtfälle, nicht den positiven (Vormerken setzt `nextRunAt` in derselben Transaktion, mit und ohne Adapter). Er folgt aus `SPEC-454` Nr. 7 und trägt dort; ein Träger je Fall wäre eindeutiger. | Roadmap `wave-004-kern` | Träger unvollständig |

## Offene Closure-Zeilen

Alle Häkchen der DoD stehen offen (`[ ]`); die Closure-Notiz (§7) ist leer: Funktioniert, Anders als geplant,
Steering-Loop-Eintrag, Beobachtungs-Register, Folge-Slices, Risiken aus §6 (Ausgang für das eine Risiko). Vor `done/`:
`make gates` grün (nicht von mir gefahren), Nachführung von §3 (V-1), Begründung der zwei Zeilen aus V-2.
