# Verifikation slice-022: Restore auf einen Stand ohne Broker-Merkmal — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und die Entscheidung des
Architect zum Review (F-1: Rücknahme des beim Restore angelegten Merkmals, keine Lastenheft-Ausnahme). Gegenstand sind
die Spec-Commits `d23575d2`, `91f1795b`, `1c3f2002`, `57939d02`, `ea9d056c`, `5bf9f74c`, die Anleitung (`f2b345ec`
und frühere), [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) (`daabbecd`),
der Zeigersatz in [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) Nr. 5 und der Plan (`6fce21d5`).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage einer Commit-Nachricht ist ohne eigenes Lesen
oder eigenen Lauf übernommen. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist `make docs-check-host`.

**Stand:** `6fce21d5`, zugleich `origin/main`. Arbeitsbaum detached, nach den Läufen sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Beide HIGH des Reviews sind behoben (F-1 durch die Rücknahme in Spezifikation, Sicht, ADR und Anleitung;
F-2 durch Entfernen der Doppelten). Die Liefer-Punkte 1 und 2 der DoD sind im Stand erfüllt, der dritte ist es als
Vorschlag; die Hinnahme gilt erst mit der Annahme von
[ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md). Offen bleibt ein MEDIUM: Der
Träger, den die Anweisung für die Lastenheft-Folge der Hinnahme „Absturz vor der Rücknahme“ nennt, trägt sie im Stand
nicht.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 5 | 3 |

## Gegenprobe zu F-1 und F-2

- **F-2.** Kennungsreihen der Spezifikation (`THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E`, `A`, `TB`, `DF`): `uniq -d`
  über die Kennung der ersten Zelle jeder Tabellenzeile ergibt für keine Reihe einen Treffer (allein die Daten der
  Historie wiederholen sich, gewollt). `THR-095`, `THR-096`, `SEC-116`, `SEC-117` stehen je einmal; ihr Wortlaut
  stimmt zeichengleich mit dem Stand der Spezifikation vor diesem Slice (`a6eec387`, `744b495c`, `9f9b4339`) überein
  und trägt „mehrere Wechsel“ (`slice-029` §3, Zeilen für `THR-095`, `THR-096`, `SEC-116`, `SEC-117`). `THR-079` steht
  hinter `THR-078`, `SEC-101` hinter `SEC-100`.
- **F-1.** Das Lastenheft ist im Diff nicht berührt. `SPEC-428` Nr. 3 d) nimmt das Merkmal zurück, wenn die
  Initialisierung danach scheitert oder abbricht; Nr. 3 h) legt es mit `RestoreNotice` an, wenn der Prozess eines
  anderen es zurückgenommen hat; Nr. 4 und Nr. 7 (auch `shutdown`) und `SPEC-492` Nr. 7 a) tragen dieselbe Aussage,
  nur das in dieser Initialisierung angelegte, bei Scheitern der Rücknahme `PERSISTENCE_UNAVAILABLE`, nächster Versuch
  wie beim ersten Mal. `E2E-051` führt Haltepunkt, Lesefehler, Lesefehler mit Scheitern der Rücknahme, Abbruch vor dem
  Commit, Absturz, unbekannten Ausgang, `shutdown` und `M2`.

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Kein Kästchen ist gesetzt,
nichts liegt in `done/`.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Reihenfolge von Anwenden der Ablage und Merkmal so, dass U-1 nicht eintritt | `SPEC-428` Nr. 3: c) Verbindungen, d) mit `RestoreNotice` und Adapter zuerst das Merkmal, dann Lücke und Prüfpunkt, e) Einstellungen, f) Ablage anwenden, g) Prüfoperation, h) aufnehmen und `READY`; die Zeilen des Anwendens entstehen erst in f), das Merkmal besteht seit d). Ohne Angabe bleibt h) der letzte Schritt (`E2E-047` unberührt, nicht im Diff) | ja |
| (1) | Schritte Nr. 3 d) bis g) lückenlos | Scheitern in d) (nach dem Commit), e), f), g) und h): Rücknahme nach d), Nr. 4, Nr. 7; Absturz benannt; vor dem Commit besteht kein Datensatz und kein Schritt hat gewirkt; unbekannter Ausgang wird gelesen; zweiter Prozess über h). Keine Lücke gefunden, die der Text offenlässt | ja |
| (1) | Restore und Rückkehr in einer Initialisierung geregelt | `SPEC-492` Nr. 7 e): Rückkehr nach d) bis g), nie davor, Abweisung vor jedem Schritt, Ereignis hinter `AUDIT_RESTORE`, Stand ohne Merkmal `NONE_RECORDED` ohne Ereignis, Scheitern in d) bis g) lässt den Datensatz und das Ereignis aus, Wiederholung mit derselben `restoreId`; `SPEC-428` Nr. 3 h) und Nr. 1 nennen es | ja |
| (1) | Kein Ereignis beim Anlegen des Merkmals; `MESSAGING_DELIVERY_RETURN` bleibt `slice-128` Punkt C | Die Spezifikation nennt beim Anlegen und bei der Rücknahme kein Audit-Ereignis; [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md): „kein neues Audit-Ereignis“; §6 des Plans führt Punkt C als weiter offen. Das Ereignis der Rückkehr steht schon vor diesem Slice in `SPEC-492` Nr. 7 e) | ja |
| (2) | Pflichtfälle für Restore mit parallelem Prozess ohne Adapter, je mit Negativfällen | `E2E-051` (vier Zellen; Haltepunkt mit der Änderung „vor dem Commit“ und „während des Haltepunkts“, damit eindeutig, Merkmal nicht mehr da nach der Rücknahme, `M2`, Gegenproben) und `SEC-101` (fünf Zellen, mit Grenze ohne `RestoreNotice`) | ja |
| (2) | Pflichtfall für Restore mit Rückkehr | `E2E-052` (vier Zellen): Abweisungen, Fehlerinjektion, Wiederholung, Sicherung ohne Merkmal | ja |
| (2) | „Nicht abgehakt“: Fälle sind Soll, kein Code fährt sie | Kein Code im Diff; `SPEC-053` c) nennt sie in der Zuordnung, die Roadmap-Zeile `wave-007-kompositionen` ist der Träger; die DoD sagt allein „festgelegt“ zu | ja |
| (3) | `THR-079` und ihr Rest tragen ihren Ausgang | Register: sieben Zellen, Scope „Weitere“, „gemindert“ mit `SEC-101` und `E2E-051`, „Nicht verhindert“ nennt drei Reste; [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) Kontext trägt je Rest Grenze, Warum tragbar, Träger und Trigger | teils: der Ausgang „hingenommen“ gilt erst mit der Annahme von [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) (`Proposed`), wie die DoD selbst sagt; M-1 |
| (4) | `make gates` grün | Nicht gefahren; nur Markdown unter `docs/`, `spec/`, ADR, Sicht geändert. Der Belegzwang der Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht, weil keine Datei außerhalb von Markdown und der genannten Pfade im Diff liegt (`git diff --stat`: Markdown unter `docs/` und `spec/`) | nicht gefahren, nicht verlangt |
| (5) | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-022.md` liegt vor (w3); die Einarbeitung ist hier gegengeprüft | ja |
| (6) | Doku-Update in `docs/user/` | `betrieb-restore.md`, `betrieb-messaging.md`, `komposition.md` tragen Rücknahme, Reihenfolge der Starts, Rückkehr mit Restore; F-3 behoben (`komposition.md` nennt die zweite Ausnahme) | ja, mit L-1 |
| (7) | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| (8) | Beobachtungs-Register fortgeschrieben | `BEO-ALL/kennung-doppelt-ohne-gate` trägt `evidence/slice-022.md` (`57939d02`); Zählerstand und §7 folgen bei Closure | teils |
| (9) | Jedes Risiko aus §6 mit Ausgang | Fünf Risiken mit Ausgang (zwei offen mit Träger, drei entfallen mit Träger); die Annahme von [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) als Träger der Hinnahme steht in der DoD | ja |
| (10) | Drei Paarungen getragen | Kein Wellen-Betrieb im Repo für diesen Slice; Prüfung bei der nächsten Welle-Closure | nicht prüfbar hier |

## Zweitlesen der Spec-Commits

- `d23575d2`: Merkmal als erster Schritt des Restores mit Adapter und `RestoreNotice`, sonst letzter Schritt; Restore
  und Rückkehr in einer Anfrage mit Reihenfolge, Ereignis hinter `AUDIT_RESTORE` und `NONE_RECORDED` — in sich stimmig;
  der Widerspruch zu [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) aus F-1
  (Merkmal bestand nach Scheitern) ist mit `ea9d056c` behoben.
- `91f1795b`: Pflichtfälle, `SEC-101`, `THR-079`, `DF-20`, `SPEC-053` c) und vier Zeilen der Rückverfolgbarkeit stimmen
  untereinander; die vier fremden Zeilen (`THR-095`, `THR-096`, `SEC-116`, `SEC-117`) standen doppelt, das behebt
  `57939d02`.
- `1c3f2002`: Die Sicht führt Diagramm, Fehlerfall und Rückkehr nach dem Restore ohne ADR, Slice oder Welle; in der
  Diagrammzeile h) fehlt, dass auch mit `RestoreNotice` etwas geschieht (L-3).
- `57939d02`: Entfernt die jeweils spätere Fassung der vier Zeilen und stellt `THR-079`/`SEC-101` in die Reihe; die
  verbliebenen Zeilen sind die aus `slice-029`, die Historie-Zeile hat zwei Zellen.
- `ea9d056c`: Rücknahme in `SPEC-428` Nr. 3 d), h), Nr. 4, Nr. 7, `SPEC-492` Nr. 7 a), `E2E-051`, `E2E-052`, `SEC-101`,
  `THR-079` in sich und gegeneinander stimmig; zwei Reste im Wortlaut (L-2, L-5).
- `5bf9f74c`: Sicht nennt Rücknahme und den Fehlerfall „das in ihr angelegte Merkmal nimmt die Initialisierung zurück“,
  ohne ADR, Slice, Welle oder Hash; Diagrammzeile h) bleibt wie in `1c3f2002` (L-3).

## Plan gegen Code

- §3 nennt `spec/specification.md`, `spec/architecture.md`,
  [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md),
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md), ADR-Index, `betrieb-restore.md` und
  `betrieb-messaging.md`. Der Diff berührt zusätzlich `docs/user/komposition.md` (für F-3) und die Beobachtung
  `kennung-doppelt-ohne-gate` (L-4). Der Kopf des Plans („Berührte Spec-Stellen“) deckt sich mit dem Diff der
  Spezifikation: `SPEC-428` Nr. 3 d), h), 4, 6, 7, 9; `SPEC-492` Nr. 7 a), d), e), 9; `SPEC-202` Nr. 6; die Zeilen der
  Rückverfolgbarkeit.
- „Ausdrücklich NICHT“ (§1): kein Lastenheft-Eingriff, keine Prüfung des Brokers oder der Startreihenfolge durch das
  Framework, keine Betreiberhandlung zum Zurücksetzen — der Diff hält das ein. Keine DoD-Zeile sagt zu, was dort steht;
  die Zeilen zu `E2E-051`/`E2E-052` und zur Hinnahme tragen ihr „Nicht abgehakt“.
- Straten: In den hinzugefügten Zeilen von `spec/` kein `ADR`, `slice-`, `wave-` oder Hash; die vier Historie-Zeilen
  dieses Slice haben zwei Zellen.
- Keine unbedingte Aussage „letzter Schritt“ für das Merkmal in `spec/` außer `THR-066` (L-5); `SPEC-492` Nr. 7 e) und
  Nr. 7 a) nennen ihn bedingt.

## Straten und Zeilenlänge

- `make docs-check-host` Exit 0: 888 Dateien, 0 Befunde, `linelength` ohne Befund, `pinsync` grün.
- Hinzugefügte Zeilen von `spec/` über 120 Zeichen sind Tabellenzeilen; in der Sicht steht eine Zeile mit 122 Zeichen in
  einem Mermaid-Block (`spec/architecture.md` Zeile 1147), vom Gate nicht beanstandet.

## Befunde

**HIGH:** keine.

**MEDIUM**

- **M-1 Träger der Lastenheft-Folge der Hinnahme „Absturz vor der Rücknahme“ fehlt im Stand.** Quelle:
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) („eine gescheiterte oder
  abgebrochene Initialisierung ändert daran nichts“), Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang
  („akzeptiert“ trägt ein Warum und einen Trigger). Pfad:
  [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) Kontext, dritte Zeile der
  Tabelle. Befund: Die Hinnahme begründet den Absturz als „derselbe Fall wie der Abbruch nach dem Commit beim ersten
  Start (`E2E-047`)“; sie nennt nicht, dass ein Absturz eine abgebrochene Initialisierung ist und das Lastenheft dazu
  etwas sagt. Die Anweisung nennt als Ort dieser Konsequenz einen Zusatz bei `slice-128` Punkt D; im Stand
  (`docs/plan/planning/open/slice-128-*.md`) ist Punkt D die Ausnahme für den erklärten Verbraucher, und kein Wort dort,
  im Plan oder in der ADR spricht von Absturz, Rücknahme oder abgebrochener Initialisierung (`grep abgebrochene` findet
  nur die Sätze, die [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
  zitieren). Failure-Szenario: Ein Betreiber hält die Hinnahme für gedeckt, ein Review findet die Abweichung vom
  Wortlaut des Lastenhefts erst beim Lesen von
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und meldet F-1 erneut,
  ohne dass ein Träger die Folge führt. Verifizierbar: ja (Lesen der drei Stellen). Klasse: „Hinnahme nennt den
  Widerspruch zur Zusage nicht und der genannte Träger trägt ihn nicht“. Abhilfe liegt beim Planner/Architect: Zusatz in
  `slice-128` anlegen (oder Satz in
  [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) und §6) — vor der Annahme der
  ADR.

**LOW**

- **L-1 Anleitung: Ende der Stille, das nicht eintritt.** `docs/user/betrieb-restore.md`, „Wenn es scheitert“:
  „Dann stellen Prozesse ohne Adapter nicht im Prozess zu, bis ein Prozess mit Adapter die Initialisierung abschließt
  oder Sie zurückkehren.“ Nach dem Abschluss besteht das Merkmal weiter, und Prozesse ohne Adapter stellen weiter nicht
  zu; „bis … abschließt“ lässt das Gegenteil lesen (F-8 des Reviews, in anderer Form geblieben). `AGENTS.md` §3.7.
- **L-2 `SPEC-492` Nr. 7 a), erster Absatz.** „Das Framework entfernt ihn allein durch die Rückkehr nach e)“ steht im
  selben Punkt wie die Rücknahme des in dieser Initialisierung angelegten Datensatzes. Wortlaut „allein“ widerspricht
  der Rücknahme; gemeint ist: einen vorhandenen entfernt es allein durch die Rückkehr.
- **L-3 Sicht, Diagramm „Initialisierung“.** Zeile h) „Merkmal des Brokers anlegen (ohne Restore-Angabe) oder bei der
  Rückkehr entfernen“ nennt nicht, dass `SPEC-428` Nr. 3 h) es mit `RestoreNotice` sicherstellt und anlegt, wenn es
  fehlt; zwei Zeilen tragen die Marke h) (diese und „h) READY“).
- **L-4 Plan §3 führt `docs/user/komposition.md` nicht** (Änderung für F-3 im Diff), und die Spalte „Berührte
  Spec-Stellen“ ist vollständig. Pflege von §3 gehört zu §3 („Plan-Kopf gegen Diff“).
- **L-5 `THR-066` sagt unbedingt „Das Merkmal entsteht als letzter Schritt, der scheitern kann“.** Mit `RestoreNotice`
  entsteht es als erster Schritt des Restores (`SPEC-428` Nr. 3 d)); die Zeile beschreibt den versehentlich gebundenen
  Adapter ohne Restore, sagt es aber nicht.

**INFO**

- **N-1** `make gates` und die Durchstiche nicht gefahren: Der Diff berührt allein Markdown
  ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) greift nicht). Ein rotes
  Gate ist dadurch nicht ausgeschlossen, aber nichts in der Änderung liest ein anderes Gate als `docs-check`.
- **N-2** `E2E-051` und `E2E-052` sind Soll-Fälle; die Roadmap-Zeile `wave-007-kompositionen` trägt den Lauf.
- **N-3** [ADR-0084](../plan/adr/0084-merkmal-der-installation-vor-den-schritten-des-restores.md) und
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) sind `Proposed`; Änderungen daran verletzen die
  Hard Rule für `Accepted` nicht.

## Grenzen dieser Verifikation

- Die Durchsicht der Spezifikation gilt den Stellen, die der Diff und die DoD nennen, nicht der ganzen Datei;
  Doppelte sind über alle Kennungsreihen geprüft, Lücken in den Reihen nicht (die Reihen `THR` und `SEC` haben
  Lücken, die vor diesem Slice bestanden).
- Ob eine Umsetzung nach `E2E-051` die Rücknahme in der Transaktion mit ausschließlicher Sperre fahren kann, ist hier
  nicht erprobt; kein Code liegt vor.
- `make docs-check-host` brauchte im Arbeitsbaum die verlinkte Werkzeugablage (`.harness/state`, ignoriert).
