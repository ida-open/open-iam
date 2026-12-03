# Verifikation slice-019: Rückweg zur Zustellung im Prozess — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
[ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) und die Entscheidungen des
Architects: Lesart A zu [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
(„nicht zugesagt“ ist Freiraum der Spezifikation) und die Änderung von
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) samt Glossar als Punkt C in
[slice-127](../plan/planning/open/slice-127-lastenheft-aenderung-quelle-korrelationsmerkmal-sperrvermerk-entknuepfen.md).
Gegenstand sind die Commits `7d0b7aa9`, `e469901b`, `9da06895`, `b7f0b42c`, `53416f2d`, `bf421d4a`, `13e9796b`,
`6d4a8be0`, `9a6a9470` (Plan nach Review fortgeschrieben).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Kein Sensor-Beleg des Implementers lag vor; keine Aussage
einer Commit-Nachricht ist ohne eigenes Lesen übernommen. Gefahren ist `make docs-check-host`. `make gates` und die drei
Durchstich-Targets sind nicht gefahren: Der Slice ändert allein Markdown unter `spec/`, `docs/` (kein Code, keine
Compose-Datei); ein Beleg der Durchstiche ist nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nicht verlangt.

**Stand:** `9a6a9470`, zugleich `origin/main` (jünger als `acb8d999`, dessen Nachfolger). Arbeitsbaum detached.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die Handlung ist festgelegt, geprüft und dokumentiert; die Sicht ist nachgezogen. **Nicht erfüllt ist die
DoD-Zeile zu `THR-063`:** Die Zeile liegt in der Tabelle der Security-Tests, nicht im Bedrohungsregister (H-1). Die
Zählung „lückenlos“ trügt dadurch. Offen bleiben wie vorgesehen die Annahme von
[ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) und die Punkte „ohne zu
zählen“.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 1 | 0 | 3 | 4 |

## DoD Zeile für Zeile

„bestätigt“ ist das Ergebnis dieser Prüfung; Kästchen setzt die Verifikation nicht.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| 1 | Handlung festgelegt: wer, Voraussetzung, Audit-Ereignis | `SPEC-492` Nr. 7 e): Angabe `InitializationRequest.deliveryReturn { justification }` bei `initialize` eines Prozesses ohne Messaging-Adapter; allein `FrameworkLifecycle`, keine Policy, keine Systemrolle, keine Berechtigung (Wer-Absatz); Begründung 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein Freitext; Abweisung mit `MESSAGING_CONFIGURATION_INVALID` bzw. `INSTALLATION_CONFIGURATION_INVALID`, Wirkung in einer Transaktion (Schlüssel, danach Kettenkopf), Ereignis `MESSAGING_DELIVERY_RETURN` | ja |
| 1 | keine neuen Fehlercodes | Alle Zeilen der Diffs gelesen: Codes `MESSAGING_CONFIGURATION_INVALID`, `INSTALLATION_CONFIGURATION_INVALID`, `PERSISTENCE_UNAVAILABLE`, `NONE_RECORDED`/`RETURNED` sind Berichtswerte bzw. vorhandene Codes; kein neuer Eintrag in der Fehlercode-Tabelle | ja |
| 1 | nichts wird nachgeliefert | Nr. 7 e) „Ereignisse im Ausgang“: keine Zeile der Outbox geändert; Zeilen mit `sentAt` bleiben, ohne `sentAt` stellen die Prozesse im Prozess zu, der Broker erhält sie nie; gleichlautend in ADR (Nr. 4), Doku, `E2E-048` | ja |
| 1 | Rückfall bei nächster Initialisierung mit Adapter | Nr. 7 e) „Danach …“ und a); `E2E-048` letzter Schritt; Doku „Rückfall“ | ja |
| 1 | `SPEC-428`, `SPEC-354` nachgezogen | `SPEC-428` Nr. 1 (Anfrage, Bericht `deliveryReturn?: RETURNED \| NONE_RECORDED`), Nr. 3 (Abweisung, Schritt h entfällt das Anlegen), Nr. 4 (Fehlschlag entfernt nichts); `SPEC-354` nennt die Angabe als Pflichtfall der `INSTALLATION_ID`; beide Fehlercode-Zeilen nennen sie | ja |
| 1 | `SPEC-101`, `SPEC-202` Nr. 6 nennen die Rückkehr (F-5) | `SPEC-202` Nr. 6: „… die Rückkehr zur Zustellung im Prozess (SPEC-492 Nr. 7 e))“ bei den Handlungen des Betreibers; `SPEC-101`: Rückkehr mit der Pflicht, den Aufruf so zu sichern, dass nur der Betreiber ihn auslöst; Verweis aus `SPEC-492` und `THR-063` kommt an | ja |
| 1 | `SPEC-123`: Audit-Ereignis `MESSAGING_DELIVERY_RETURN` | Ereignisliste, `messagingChange { justification }` für zwei Ereignisse, `objectRef.kind = MESSAGING`, Aufzählung zu `SPEC-222`, Kette der Installation (`SPEC-352` Nr. 6): folgt Zeile für Zeile `MESSAGING_DURABILITY_DEVIATION` | ja |
| 2 | Pflichtfall prüft Handlung und Abweisung | `E2E-048` (Abweisungen: gebundener Adapter, ohne/Freitext/129 Zeichen, ohne `INSTALLATION_ID`, Principal mit jeder Berechtigung und `security-officer`; Handlung: R und R2, Abbruch vor dem Commit, unbekannter Ausgang, Scheitern beim Anhängen, Wiederholung, Rückfall); `SEC-86` zu `THR-063`; Zählung „E2E-001 bis E2E-048“: 48 Zeilen `E2E-…` in der Tabelle, keine doppelt; Rückverfolgbarkeit [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) führt `E2E-048` | ja (siehe L-1) |
| 2 | Fall „Anhängen scheitert, Merkmal bleibt“ (F-4) | Im Ablauf „einmal ein Scheitern beim Anhängen des Ereignisses“; Orakel „Merkmal besteht, kein Ereignis, die Initialisierung scheitert“ | ja |
| 3 | `THR-063` trägt Ausgang „gemindert“, Register nach [MR-004](../../harness/conventions/MR-004-bedrohungsregister.md) | Die Zeile `THR-063` steht bei Zeile 7632 **zwischen `SEC-85` und `SEC-86` in der Tabelle der Security-Tests** (Kopf `Test \| Threat \| Angriff …`, fünf Spalten, die Zeile hat sieben). Das Bedrohungsregister (Kopf `ID \| STRIDE \| Angriffsweg …`) endet bei `THR-062` (Zeile 9537). `grep THR-063` findet nur diese Zeile | **nein** (H-1) |
| 3 | Fehlbedienung bei offenem Ausgang: Ausgang als Hinnahme | [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) „Hingenommene Bedrohung“ mit Grenze (`ARC-057`, `ARC-103`), Warum, Trigger; Status `Proposed`; Plan führt die Zeile ausdrücklich „Nicht abgehakt“ | ausstehend (bewusst offen, Annahme durch den Operator) |
| 4 | `make gates` grün | nicht gefahren; `make docs-check-host` Exit 0, 807 Dateien, 0 Befunde, `linelength` und `pinsync` ohne Befund | offen |
| 5 | Review, Report liegt vor | [Report](2026-12-03-slice-019.md) liegt; F-1 bis F-9 gegen den Stand (siehe unten) | ja, mit F-1 als offenem Träger |
| 6 | Doku-Update in `docs/user/` | `betrieb-messaging.md` neuer Abschnitt (Wer, Voraussetzungen, Schritte, Fehlertabelle, Folgen für den Ausgang, Rückfall), `komposition.md` ohne „Ein Weg zurück ist nicht vorgesehen“; Inhalt gegen `SPEC-492` Nr. 7 e) gelesen, keine Abweichung | ja |
| 7 | Closure-Notiz | §7 „offen bis zur Closure“ | offen |
| 8 | Beobachtungs-Register | kein Eintrag, §7 offen | offen |
| 9 | Risiken aus §6 mit Ausgang | alle fünf tragen einen Ausgang: zwei „entfallen“ (Start mit Broker; Lesart A), drei „weiter offen“ mit benanntem Träger (slice-127 Punkt C; Entscheid zur Kennzahl; slice-018/-022) | teils (Ausgänge vorhanden, Closure aussteht) |
| 10 | Paarungen | nicht Gegenstand dieses Stands | offen |

## Eingearbeitete Befunde des Reviews

| Nr. | Stand |
|---|---|
| F-1 | Träger benannt: slice-127 Punkt C (Liefer-Punkt, Plan-Tabelle, Kästchen), Ereignis bleibt bis dahin ohne Wortlaut im Lastenheft; als „weiter offen“ geführt, nicht als erledigt. Blockiert die Closure (Plan §6). `spec/lastenheft.md` im Slice unverändert |
| F-2 | erledigt: Sicht ohne „kein Weg zurück“ (ein Absatz im Ablauf, alle weiteren Stellen zu `ARC-057`/`ARC-103` gelesen, keine Gegenaussage) |
| F-3 | erledigt: Hinnahme als Proposed geführt, DoD-Zeile „Nicht abgehakt“, §6 sagt, die Bedrohung habe bis zur Annahme keinen gültigen Ausgang |
| F-4 | erledigt (siehe DoD Nr. 2) |
| F-5 | erledigt (siehe DoD Nr. 1) |
| F-6 | als „weiter offen“ mit Träger „Entscheid des Architects bzw. Operators“ geführt; Doku nennt die Grenze ehrlich (siehe I-2) |
| F-7 | erledigt: Konsequenz und Contra-Zelle in [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) nachgezogen; `Proposed`, also kein Bruch von AGENTS.md §3.5; die Geschichte trägt den Nachzug |
| F-8 | erledigt: Kopf nennt `E2E-048`; §3 führt `SPEC-352`/`SPEC-123`, `TB-12`/`DF-20`, Sicht (siehe L-3) |
| F-9 | erledigt: Lesart A als Ausgang von Risiko 2, Träger der Lastenheft-Änderung benannt |

## Plan gegen Code

- §3 gegen Diff: `spec/specification.md`, `spec/architecture.md`,
[ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md),
[ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md), Index, beide Anwenderdokumente —
  geändert wie geplant. Kein Produktcode, keine Testdatei, `spec/lastenheft.md` unberührt.
- „Ausdrücklich NICHT“ (§1): Kein selbsttätiges Zurücksetzen (Nr. 7 e) „kehrt nie von selbst zurück“), kein Nachliefern
  (Ausgang unverändert). Keine DoD-Zeile sagt zu, was dort steht. „Benannt statt gebaut“: Der Plan nennt keinen Wächter,
  der ungebaut bliebe; `E2E-048` und `SEC-86` stehen als Soll-Fälle (`distributed`), die Fitness Function der ADR nennt
  sie mit Soll-Targets.
- Vorgänger-Slices: [slice-022](../plan/planning/in-progress/slice-022-restore-ohne-broker-merkmal.md) und
  [slice-018](../plan/planning/done/slice-018-bedrohungsmodell-zustellung-ports.md) sind in §6 vermerkt und
unverändert.
- Lesart A: Plan §6 und [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)
  Kontext („verbietet sie aber nicht“) stimmen überein; `E2E-048` ist als Festlegung der Spezifikation geführt.

## ADR-0079

Kopf (Status `Proposed`, Datum, Bezug, Schärft auf `ARC-057`, `ARC-103`, `SPEC-492`, `SPEC-428`, `SPEC-123`,
`SPEC-354`), Kontext mit hingenommener Bedrohung samt Tabelle (Grenze, Warum tragbar, Erneut prüfen wenn), Entscheidung
in fünf Punkten, fünf Alternativen A bis E mit Pro und Contra (Anforderung ≥3 erfüllt), Konsequenzen, Fitness Function,
drei Trigger, Geschichte mit einer Zeile; Index-Zeile `Proposed` in der ADR-Übersicht. Die Annahme steht aus; die
DoD-Zeile an der Annahme bleibt dadurch offen, wie der Auftrag es verlangt. Die Entscheidung hat Architektur-Wirkung
und trägt Fitness Function; die Trigger sind beobachtbar (der zweite hängt an einer Meldung, siehe I-2).

## Straten, Historie, Zeilenlänge

- Hinzugefügte Zeilen von `7d0b7aa9^..HEAD` in `spec/`: kein `ADR-<Ziffer>`, `slice-<Ziffer>`, `wave-<Ziffer>`, keine
  Hex-Zeichenkette ab 8 Zeichen. `spec/architecture.md` nennt keine ADR, keinen Slice, keine Welle.
- Die vier Historie-Zeilen der Spezifikation (2026-12-03) haben zwei Zellen wie der Kopf.
- Zählungen: 48 E2E-Zeilen ohne Doppel, `SEC-86` und `THR-063` je einmal. `THR-001` bis `THR-063` sind als Kennungen
  lückenlos, aber 62 davon stehen im Register (H-1).
- `make docs-check-host` grün (`linelength`: 797 Dateien, 109 Ausnahmen wegen Wörtern über der Grenze, Tabellenzeilen).

## Zweitlesen `13e9796b`

Die Sicht, die Verweise auf die Pflicht, den Aufruf zu sichern (`SPEC-101`, `SPEC-202` Nr. 6), der Anhänge-Fall in
`E2E-048` und der Satz zum Restore in `SPEC-492` Nr. 7 a) stimmen mit `SPEC-492` Nr. 7 e) und untereinander
überein, tragen
keine Gegenaussage und keinen Verweis nach unten; offen bleibt der fehlende Fehlercode des Anhänge-Falls (L-1).

## Befunde

**HIGH**

- **H-1 `THR-063` steht nicht im Bedrohungsregister.** Die Zeile liegt in der Tabelle der Security-Tests (zwischen
  `SEC-85` und `SEC-86`, sieben Zellen in einer Tabelle mit fünf Spalten), das Register nach
  [MR-004](../../harness/conventions/MR-004-bedrohungsregister.md) führt als letzte Bedrohung `THR-062`. Damit ist die
  DoD-Zeile „`THR-063` trägt ihren Ausgang“ nicht erfüllt, die Historie-Zeile „`THR-063` im Bedrohungsregister“ ist
  falsch, und `DF-20`/`TB-12` verweisen auf eine Bedrohung, die das Register nicht kennt. `make docs-check-host` und der
  Review fanden es nicht (Zählung der Kennungen, nicht der Tabelle). Träger: Implementer, Zeile in das Register
  (Tabelle mit Kopf `ID | STRIDE | Angriffsweg …`, hinter `THR-062`) verschieben; die Zählung der Prüfung ist danach
  nach Tabelle zu wiederholen.

**LOW**

- **L-1 Anhänge-Fall ohne Fehlercode.** `E2E-048` erwartet „die Initialisierung scheitert“, `SPEC-492` Nr. 7 e) nennt
  für das Scheitern des Anhängens keinen Code (für den unbekannten Ausgang steht `PERSISTENCE_UNAVAILABLE`); der Fall
  prüft dadurch, dass das Merkmal besteht und kein Ereignis entsteht, aber nicht, was der Betreiber sieht. Keine neue
  Zusage der DoD, sondern eine offene Stelle der Festlegung.
- **L-2 Lesart A steht nur im Plan.** Der Review empfahl für Lesart A zusätzlich eine Zeile in `SPEC-492`, dass die
  Rückkehr keine Zusage des Lastenhefts ist; sie fehlt. Die Aussage steht in §6 des Plans und im Kontext der ADR, nicht
  in der Spezifikation, die der Betreiber liest. Die Spezifikation nennt sich „Technische Ausführung“ und behauptet
  keine Zusage; kein Widerspruch.
- **L-3 Plan-Kopf gegen Diff.** „Berührte Spec-Stellen“ im Kopf nennt `SPEC-492`, `E2E-048` und die Sicht; der Diff
  berührt zusätzlich `SPEC-428`, `SPEC-354`, `SPEC-123`, `SPEC-352`, `SPEC-101`, `SPEC-202`, `SEC-86`, `THR-063`,
  `TB-12`/`DF-20` und die beiden Fehlercode-Zeilen. §3 führt sie; der Kopf bleibt kürzer als die Tabelle. Dazu nennt §3
  `ARC-057` und `ARC-103`, deren Zeilen in der Sicht unverändert sind (geändert ist der Absatz des Ablaufs).

**INFO**

- **I-1** `SPEC-492` Nr. 7 a) „ein Restore auf einen Stand ohne ihn lässt ihn fehlen“ nimmt einen Teil von
  [slice-022](../plan/planning/in-progress/slice-022-restore-ohne-broker-merkmal.md) vorweg; dieser Slice ist in §6
  vermerkt,
  die Angabe von Restore und Rückkehr in einer Initialisierung regelt weiterhin keiner.
- **I-2** Die Messgröße der Anleitung („zählen Sie diese Zeilen vorher“) hat keinen Gegenwert in der Spezifikation; der
  Trigger der ADR greift erst nach einer Meldung. Im Plan als „weiter offen“ mit Träger Architect bzw. Operator geführt;
  der Träger ist eine Rolle, kein Artefakt. Die Reihenfolge der Anleitung (Schritt 1 beendet die Prozesse mit Adapter,
  die Prüfung des Ausgangs soll „während ein Prozess mit Adapter noch läuft“ geschehen) liest sich gegenläufig.
- **I-3** `make gates` ist nicht gefahren (DoD Nr. 4 bleibt offen); `make docs-check-host` allein deckt die Zeilen- und
  Verweisprüfung, nicht die Tabellenzuordnung (siehe H-1).
- **I-4** Die Annahme von [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md)
und die Hinnahme der Fehlbedienung stehen aus; beides ist in DoD und §6 offen
  geführt, nichts davon ist gesetzt.

## Grenzen dieser Verifikation

- Gelesen sind die Diffs der neun Commits und die Stellen, auf die sie verweisen; nicht jede Querverweis-Zeile der
  Rückverfolgbarkeit ist einzeln aufgelöst (das Doku-Gate hält die Anker).
- `make gates`, `make e2e-distributed` und `make security-negative-test` sind nicht gefahren; die Fälle sind Soll
  (kein Code im Slice).
- Das Lastenheft ist nicht neu bewertet; die Urteile des Architects sind übernommen, nicht geprüft.
