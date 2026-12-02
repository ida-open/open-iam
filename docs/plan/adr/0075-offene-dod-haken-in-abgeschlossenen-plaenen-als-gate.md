# ADR-0075: Offene DoD-Haken in abgeschlossenen Plänen als Teil des Doku-Gates

**Status:** Proposed

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect)

**Bezug:** [ADR-0065](0065-pruefung-der-review-zusagen.md), [ADR-0033](0033-zeilenlaenge-der-dokumente-als-gate.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md)

**Schärft:** [`SPEC-023`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Kernidee (Modul 4).

---

## Kontext

Das Baseline-Regelwerk macht die gesetzten Haken der Definition of Done zur Bedingung dafür, dass ein Plan nach
`done/` darf (`modul-05-planning-harness.md` §Lifecycle als State Machine); Review und Verifikation sind getrennte
Rollen, die sie bestätigen. Die einzige Ausnahme ist der Plan, dessen Gegenstand ein anderer übernimmt oder der
entfällt: Seine Liefer-Punkte bleiben leer, und die Closure-Notiz trägt eine Zeile `Gegenstand:` mit Kennung oder
Grund (§Ein Slice, dessen Gegenstand ein anderer übernimmt). Ein Sensor prüft beides nicht; die Prüfung liegt allein bei
den Rollen. Es gibt kein `LH-*`, das den Lebenszyklus der Pläne zusagt: Er ist Regelwerk der Baseline, nicht Zusage
des Lastenhefts, und diese ADR hat deshalb keinen Anforderungs-Bezug.

Die Lücke fiel erst bei einer Zählung auf. Der Beleg ([`belege/0075/`](belege/0075/README.md), `offene-haken.txt` und
`archive-haken.txt`) zählt 32 Pläne: vier unter `done/` und 28 in den Archiven der Wellen. Alle 32 tragen offene
Kästchen. Die vier Pläne unter `done/` tragen 22 offene Kästchen und alle die Zeile `Gegenstand:`; im Archiv tragen
sie zwei der 28. Bei den übrigen 26 im Archiv ist das einzige offene Kästchen das der drei Paarungen, ohne Zeile.
Im Wellen-Betrieb prüft erst die Welle-Closure die Paarungen, und kein Schritt der Closure setzt das Kästchen danach;
Review und Verifikation haben es in keinem der 26 Fälle gehalten.

d-check v0.93.0 führt im Modul `structure` die Bedingungen `max-open-tasks` und `open-tasks-require-marker`; die
Konfiguration hat `structure` und `spans` aktiv. Gemessen (Beleg, Kopien des Baums):

- Der Eintrag nach Entscheidung 1 meldet auf dem Baum nichts (`repo-neu`), ohne die Marke 22 offene Kästchen
  (`repo-ohne-marke`).
- Jede Abwandlung eines gelieferten Plans mit offenem Kästchen und ohne Marke ist rot (`rot-*`); eine Marke nur im
  Fließtext, ohne Fettschrift oder in einem anderen Abschnitt genügt nicht.
- Ein vergessener Schluss-Zaun macht `structure` blind; das Modul `spans` meldet ihn (`blind-zaun`).
- Ein Lauf von d-check dauert mit dem Eintrag so lange wie ohne ihn (`zeit.txt`, gut eine Sekunde).

## Entscheidung

Wir wählen **einen Eintrag im Block `structure` von `.d-check.yml`**, der in jedem Lauf von `make docs-check-host`
(und damit von `make gates`) fährt (Option A). Grund ist die Vorgabe, ein Gate ausreichend statt perfekt zu halten: Das
Werkzeug trägt die Regel mit zwei Schlüsseln, sie kostet keinen eigenen Lauf, kein Target und keinen Stempel, und sie
färbt den Zustand rot, der heute nur beim Zählen auffällt.

1. **Der Eintrag.**

   ```yaml
   structure:
     - files: "docs/plan/planning/done/slice-*.md"
       section: "## 2. Definition of Done"
       max-open-tasks: 0
       open-tasks-require-marker: "Gegenstand"
       open-tasks-require-marker-section: '^#{1,3} [0-9]+\. Closure-Notiz'
       hint: "Offene Haken der DoD setzen oder in der Closure-Notiz die Zeile **Gegenstand:** schreiben"
   ```

   Geprüft wird jede Plan-Datei **direkt** unter `done/`. Ein offenes Kästchen der DoD ist ein Befund auf seiner Zeile
   (`section-tasks-open`), es sei denn, die Closure-Notiz trägt die Zeile `Gegenstand:`: Dann tilgt sie alle. Fehlt sie,
   steht ein Befund `section-open-tasks-marker-missing` an der Stelle der Einzelbefunde. Trägt der Plan keinen Abschnitt
   dieser Überschrift, ist das `section-missing`; ein Umbenennen der Überschrift färbt das Gate rot, statt es still zu
   verlieren.
2. **Die Marke ist das bloße Wort.** Die Konfiguration trägt `Gegenstand` ohne Fettschrift und ohne Doppelpunkt; d-check
   macht daraus die fette Form. Im Plan zählt die fette Zeile am Zeilenanfang, mit oder ohne Listenpunkt,
   `**Gegenstand:**` wie `**Gegenstand**:`. Die Schreibweise `"**Gegenstand:**"` in der Konfiguration packt doppelt
   und färbt auch die vier Pläne rot, die die Zeile tragen (`repo-marke-fett`); sie ist falsch.
3. **Der Ort ist `docs-check-host`.** Kein eigenes Prüfprofil, kein Target, keine Zeile in `make gates`, die nicht
   schon da ist: Der Eintrag erweitert das Gate, das jeder Lauf ohnehin fährt. Die Zeile von `make docs-check` in
   [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates) nennt die Regel; eine zweite Zeile entsteht
   nicht.
4. **Nicht rekursiv.** Der Glob liest nur Dateien direkt unter `done/`. Pläne liegen dort bis zur Archivierung der
   Welle; danach ersetzt eine Kurzfassung ohne Abschnitte den Volltext in einem Unterverzeichnis, der Volltext liegt im
   ZIP. Ein rekursiver Glob liest nur die Kurzfassungen und meldet sie als `section-missing`, bis eine `exempt-paths`
   sie ausnimmt (`repo-rekursiv-ohne`, `repo-rekursiv-mit`); `.d-check.yml` behandelt `exempt-paths` im
   Block `structure` als Senkung.
5. **Das Kästchen der drei Paarungen ist ein Haken wie jeder andere.** `tasks-ignore-pattern` wirkt nur mit `max-tasks`
   und ist hier nicht zu haben (Exit 2). Der Plan trägt das Kästchen deshalb gesetzt, bevor er nach `done/` geht:
   Der Inhalt-Commit der Closure setzt es zusammen mit der Closure-Notiz, danach folgt der reine `git mv`
   (`AGENTS.md` §3.3, Inhalt vor Move bei dem Übergang nach `done/`). Die Welle-Closure prüft die Paarungen danach in
   der Sache. Nach dem Move ist damit kein Commit mehr nötig; ein Kästchen, das die Vorlage als letzten Commit nach dem
   Move setzt, ließe das Gate zwischen den Commits rot.
6. **Der Rot-Fall hat keinen Dauerträger, und das ist gewollt.** Der Prüfer ist d-check, gepinnt nach
   [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md); sein Verhalten ändert sich nur mit dem Pin. Den Rot-Fall
   hält die Probe `belege/0075/lauf.sh` (Mutationen rot, Fälle grün und die Blindheit des Zauns gesehen); sie ist
   kein Gate und kein Fixture-Satz und bekommt keinen Stempel nach
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), weil eine neue Einheit ein Target, eine Zeile im Index und
   einen Lauf kostete, damit ein Werkzeug geprüft wird, das sich nur mit dem Pin ändert. Der Grün-Fall — vier Pläne mit
   offenen Kästchen und der Zeile — fährt mit jedem Lauf. Er sagt nicht, dass die Regel anschlägt: Fiele sie still aus,
   bliebe er grün. Dafür gilt der Trigger „Pin von d-check ändert sich“ (§Re-Evaluierungs-Trigger).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Eintrag in `structure`, flach, Marke aus der Closure-Notiz** | Zwei Schlüssel des Werkzeugs; jeder Lauf von `make gates`, ohne Kosten; Marke nur in der Closure-Notiz; Überschrift und Kurzfassung melden laut | Rot-Fall nur als Probe; Grenzen der Zählung (Konsequenzen) |
| B — Eigenes Prüfprofil `.d-check.closure.yml` an der Closure | Kein Befund im Lauf zwischendurch | Ein Aufruf mehr in der Closure, den jemand vergessen kann — dieselbe Lücke wie heute; ein Target, eine Zeile im Index, eine zweite Konfiguration, die gegen `.d-check.yml` driftet; der Lauf spart keine Zeit |
| C — Kein Wächter, Review und Verifikation halten es | Keine Änderung | Hat in 26 von 28 archivierten Plänen nichts gehalten; der Befund fiel bei einer Zählung auf |
| D — `forbid-pattern` auf `- [ ]` im Abschnitt | Eine Zeile Konfiguration | Liest den bereinigten Text: ein überzähliger Backtick blendet den Rest aus; keine Ausnahme für `Gegenstand:`, also rot für jeden übernommenen Plan oder eine pauschale Ausnahme, die auch unbegründete Haken durchwinkt |
| E — Rekursiver Glob mit `section-pattern`, `sections: each` und `exempt-paths` für die Wellen | Liest auch Pläne in Unterverzeichnissen | Liest dort nur Kurzfassungen; ohne Ausnahme 28 Befunde, mit ihr nichts mehr zu lesen; die Ausnahme ist eine Senkung; mehr Konfiguration ohne Gewinn |

## Konsequenzen

- Positiv: Ein Plan unter `done/` trägt nur gesetzte Haken oder die Zeile `Gegenstand:`. Was Review und Verifikation
  bestätigen sollen, färbt das Gate rot, wenn es fehlt. Der Lauf kostet nichts, das Gate bekommt kein Target.
- Negativ, akzeptiert (Zählung, Zitat und Zaun): `max-open-tasks` zählt Zeilen. Ein offenes Kästchen im Zitat
  (`> - [ ]`) oder in einem Zaun zählt nicht (`gruen-zitat`, `gruen-zaun`). Warum tragbar: Die Vorlage setzt die
  Kästchen als Listenpunkte am Zeilenanfang, und ein Kästchen im Zaun ist ein Beispiel. Trigger: ein Plan unter `done/`
  trägt ein offenes Kästchen im Zitat oder im Zaun, das Review oder Verifikation findet (ein Fall).
- Negativ, akzeptiert (Zaun ohne Ende): Ein vergessener Schluss-Zaun blendet alles Folgende aus, `structure` meldet
  grün. Das Modul `spans` meldet ihn als `fence-unclosed` und färbt dasselbe Gate rot (`blind-zaun`); die Lücke
  ist damit nur offen, solange `spans` in `modules:` steht. Trigger: `spans` verlässt die Liste.
- Negativ, akzeptiert (Marke, nicht Wahrheit): Die Zeile tilgt jeden offenen Haken des Plans, auch einen, den er hätte
  liefern müssen. Ob der Gegenstand wirklich übernommen wurde oder entfällt — ob der Nehmer existiert und die Risiken
  ihren Ausgang haben —, prüft die Maschine nicht; das hält das Review, die Verifikation bestätigt es
  (`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt, „Was Maschine hier kann“).
  Trigger: ein Plan trägt die Zeile, ohne dass sein Gegenstand übernommen wurde oder entfiel (ein Fall).
- Negativ, akzeptiert (Archiv): Die 26 archivierten Pläne mit offenem Kästchen bleiben, wie sie sind; ein ZIP ist ein
  Zeitdokument, und das Gate liest es nicht. Kein Nachtrag. Trigger: ein Plan gelangt mit offenem Kästchen ohne Zeile
  in ein Archiv (die Prüfung vor dem Archiv, Folgepflicht Welle-Closure, fand ihn nicht).
- Negativ, akzeptiert (Kurzfassung flach): Läge eine Kurzfassung flach unter `done/` (das Regelwerk kennt diese Form
  für die Closure ohne Welle), wäre sie `section-missing` (`rot-kurzfassung`). Das Archivierungs-Target dieses
  Repositories legt sie in ein Unterverzeichnis. Trigger: der erste Fall; dann entscheidet eine Folge-ADR, ob der
  Glob oder die Ablage sich ändert, nicht eine Ausnahme.
- Folgepflicht (ein Slice, den der Planner anlegt, trägt sie nach der Annahme; die Konfiguration setzt er mit der
  Spezifikation um):
  - `.d-check.yml`: der Eintrag nach Entscheidung 1 hinter dem bestehenden im Block `structure`, mit Kommentar im
    Ist-Zustand (was er prüft, Marke als bloßes Wort, die Grenzen dieser ADR) und mit der Position im Kopfkommentar;
    `spans` bleibt in `modules:`.
  - [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates) §Sensors, Zeile von `make docs-check`:
    Vertrag um die offenen DoD-Haken (Zelle höchstens 200 Zeichen), Bindung um diese ADR.
  - [`harness/sensors/docs-check.md`](../../../harness/sensors/docs-check.md): Vertrag und ein Abschnitt Grenze (Zitat
    und Zaun, Marke ohne Wahrheit, Archiv, Kurzfassung flach).
  - Spezifikation, vor der Umsetzung: [`SPEC-023`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
    bekommt die Festlegung (Prüfbereich, Befundarten, Marke, die Grenzen); die Spezifikation ist fortschreibbar.
  - `.claude/commands/close-welle.md`: eine Zeile vor `make archive-welle`: das Kästchen der drei Paarungen jedes
    eingesammelten Plans, das nach der Prüfung noch offen steht, wird gesetzt. Mit dem Gate ist das nur dort der Fall,
    wo es nicht hinsah (Zitat, Zaun); das ZIP trägt dann nur gesetzte Haken.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| d-check, Modul `structure` | Ein Plan direkt unter `done/` trägt kein offenes Kästchen in der DoD, außer die Closure-Notiz trägt die Zeile `Gegenstand:` | `make docs-check` |
| d-check, Modul `spans` | Kein Zaun bleibt offen (sonst blendet er die Zählung aus) | `make docs-check` |
| `belege/0075/lauf.sh` | Rot: Zeile fehlt, ohne Fettschrift, als Prosa, im falschen Abschnitt, Überschrift umbenannt; Grün: vier Pläne | keines (Probe, kein Gate) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Pin von d-check in `d-check.mk` wechselt: dann fährt `belege/0075/lauf.sh` neu, und jede Probe liefert ihr
  Ergebnis aus `README.md`; sonst prüft diese ADR, ob die Schlüssel `max-open-tasks` und `open-tasks-require-marker`
  ihre Bedeutung behalten haben;
- eine der Grenzen in §Konsequenzen eintritt (ein Kästchen im Zitat oder Zaun, eine Zeile ohne übernommenen
  Gegenstand, ein Plan mit offenem Kästchen im Archiv, eine flache Kurzfassung);
- `docs-check-host` mit dem Eintrag um mehr als eine Sekunde länger läuft als ohne (Messgröße: `belege/0075/zeit.txt`,
  wiederholt nach Nr. 3);
- ein Plan nach `done/` geht und das Gate zwischen den Commits der Closure rot ist, weil das Kästchen der Paarungen
  noch offen steht (Messgröße: ein Fall; Nr. 5);
- `spans` verlässt `modules:` in `.d-check.yml`;
- die Baseline ändert die Ausnahme des Plans, dessen Gegenstand ein anderer übernimmt (Wechsel des vendored Tags).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed | Zählung der offenen Haken durch den Operator |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
