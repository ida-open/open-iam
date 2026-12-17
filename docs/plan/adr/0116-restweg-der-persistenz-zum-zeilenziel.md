# ADR-0116: Restweg der Persistenz zum Zeilenziel

**Status:** Proposed

**Datum:** 2026-12-17

**Autor:** Claude (Architect)

**Supersedes:** bei Annahme [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 im
Satz „Ziel aller Module sind 80 % Zeilen“ und [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 im Wert
„80 %“, beide allein für `blf-persistence-postgresql`. Alles Übrige beider ADRs gilt fort, auch Bezugsgröße,
Sperrklinke, Nr. 7 und Nr. 8 der ADR-0101 mit ihren Grenzen.

**Bezug:** keine Anforderung des Lastenhefts; die Abdeckung ist ein Werkzeug der Entwicklung.
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und 8,
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 1, 7 und 8 und ihr Re-Evaluierungs-Trigger zu den
ausgenommenen Klassen, [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 6. Anlass ist der Trigger der
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) „ein Modul das Ziel an `make test` nur mit Fällen erreichen
kann, die eine Testumgebung nachbauen“ (Kontext).

**Schärft:** [`SPEC-538`](../../../spec/specification.md#3-defaults-und-konstanten) (Ziel je Modul),
[`SPEC-537`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 8 Nr. 5 und 7 (Ziel je Modul in
Konfiguration und Bericht). Beide ziehen erst mit der Annahme nach.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`blf-persistence-postgresql` ist das einzige Modul unter dem Ziel von 80 % Zeilen aus `make test`
([ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 1). Die Startmessung auf `3744d2605`
([Messbericht](belege/0116/messbericht-startmessung.md)) ergibt 2319 von 3240 Zeilen (71.5 %), Untergrenze 70 %,
Abstand zum Ziel 8.5 Prozentpunkte; bis 80 % fehlen `ceil(0,8 × 3240) − 2319 = 273` Zeilen. Vier Klassen des Moduls
sind nach Nr. 8 der ADR-0101 ausgenommen (64 Zeilen), mit `blf-archive-postgresql` fünf von zehn zulässigen.

Ungedeckt sind 921 Zeilen. Ein Urteil je Zeile teilt sie in 165 Zeilen Logik, die selbst kein Objekt aus `java.sql`
brauchen und deren Ergebnis ein Unit-Fall gegen Fakes einer Naht zusichern kann, 50 Zeilen Messung über JFR und
706 Zeilen JDBC: Aufruf, Bindung oder Übergabe eines Objekts aus `java.sql`, SQL-Text und die Teile solcher Ausdrücke.
Die 165 sind eine Obergrenze; sie zählen auch Zeilen, für die noch keine Naht besteht. Den JDBC-Teil kann nach
Nr. 7 der ADR-0101 kein Unit-Fall decken; er verlässt den Nenner nur als ausgenommene Klasse nach Nr. 8, und nur, wenn
die Klasse keinen Zweig hat. Verzweigungsfrei sind heute fünf Klassen mit 60 Zeilen; mit zwei geteilten Klassen
bringen die fünf größten 77 Zeilen.

Gerechnet (Tabelle im Messbericht): Mit fünf weiteren Ausnahmen (77 Zeilen) fehlen bei 80 % 212 Zeilen, mehr als die
165 Zeilen Logik; erreichbar wäre das nur mit 212 der 215 Zeilen aus Logik und Messung. Ohne weitere Ausnahme fehlen
273. Weg (a), Nähte und Unit-Fälle, und Weg (b) innerhalb der Grenzen der ADR-0101 schließen die Lücke
also nicht mit belastbarem Abstand. Das deckt sich mit den Versuchen vom 2026-12-16 in Messkopien, deren kumulativer
Stand mit sechs separat gezählten Klassen bei 283 fehlenden Zeilen endete.

Damit liegt der Fall vor, den der Trigger der [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) zu Fällen mit
nachgebauter Testumgebung beschreibt: Bei 80 % reichen Fälle ohne Testumgebung für dieses Modul nicht. Seine Messgröße,
zwei Closure-Notizen nacheinander, wartet diese ADR nicht ab; die Rechnung zeigt das Ergebnis vorab.

Vorgaben des Operators, die diese ADR festhält, nicht entscheidet: am 2026-12-16 zusätzliche fachliche
Persistenzpfade bei weiterhin verbindlichen 80 %; am 2026-12-17 die Umplanung des Restwegs mit unveränderten Zielen
und Untergrenzen. Eine Abweichung davon entscheidet der Mensch.

## Entscheidung

Vorgeschlagen ist **Option C: Für `blf-persistence-postgresql` gilt ein Ziel von 75 % Zeilen auf derselben
Bezugsgröße, erreicht mit fünf weiteren verzweigungsfreien JDBC-Klassen nach Nr. 8 der ADR-0101 und Unit-Fällen für
die Logik**. Offen ist die Wahl zwischen C und B (Frage an den Menschen am Ende dieses Abschnitts).

1. **Ziel des Moduls.** Das Ziel nach [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 ist für
   `blf-persistence-postgresql` 75 % Zeilen, gemessen wie dort an der Zusammenführung der Messdateien aus
   `make test`. Für jedes andere Modul bleibt es 80 %. Der Bericht von `make coverage-check` nennt den Abstand zum
   Ziel des Moduls.
2. **Ausnahmen innerhalb der Grenzen.** Bis zu fünf weitere Klassen des Moduls kommen nach Nr. 8 der ADR-0101 in die
   Ausnahmeliste, insgesamt höchstens zehn, keine über 50 Zeilen, jede ohne Zweig und jede Operation mit einem
   Fall der Integrationseinheit nach [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 6. Kandidaten mit
   Zeilen auf `3744d2605`: `JdbcRecordSql` 19, Schreibteil von `JdbcObjectDeletionLogAccess` 18, Schreibteil von
   `JdbcRecalculationStandAccess` 15, `JdbcCommandBatch` 14, `JdbcRecalculationAccess` 11; Ersatz bei einem Befund
   `JdbcCounterSession` 10, `JdbcRecordMetadata` 6, `JdbcRegisteredObjectAccess` 4.
3. **Logik.** Unit-Fälle gegen Fakes der Nähte decken Logik-Zeilen nach dem Messbericht; mit den fünf Klassen
   fehlen bis 75 % 54 Zeilen, ein Drittel der 165 Zeilen Logik, ohne sie 111, zwei Drittel.
4. **Sperrklinke unverändert.** Die Untergrenze folgt weiter
   [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7; sie steigt auf 75, sobald
   die Regel sie aus dem Ist ergibt.

**Frage an den Menschen.** C senkt das Ziel des Moduls von 80 % auf 75 % und ist eine Lockerung nach `AGENTS.md`
§3.6. B hält 80 %, lässt den Re-Evaluierungs-Trigger der ADR-0101 eintreten (mehr als zehn ausgenommene Klassen)
und verlangt den Umbau weiterer JDBC-Klassen in verzweigungsfreie Schreib- und Leseteile. Gilt C, oder gilt B?
Bis zur Antwort bleibt diese ADR `Proposed`, Spezifikation und Gate bleiben unverändert, und der Bau startet nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: 80 % mit (a) und (b) innerhalb der Grenzen | Keine Lockerung, keine neue ADR | Rechnerisch nicht belastbar: Mit fünf Ausnahmen fehlen 212 Zeilen bei 165 Zeilen Logik; erreichbar nur mit 212 der 215 Logik- und Messzeilen. Der Bau bliebe blockiert; die Versuche vom 2026-12-16 endeten bei 283 fehlenden Zeilen |
| B — 80 % mit Ausnahmen über zehn Klassen (Weg (b) über die Grenze) | Ziel bleibt 80 %; die Regel „kein Zweig, jede Operation mit Integrationsfall“ bleibt; der JDBC-Teil des Adapters liegt einheitlich hinter Nähten | Mindestens 135 ausgenommene Zeilen bei voll gedeckter Logik; die acht zweiglosen Kandidaten tragen 97, der Rest kommt aus umgebauten Klassen, also mindestens neun weitere Klassen und mehr als zehn insgesamt. Deckt (a) nur 60 % der Logik, sind es 218 Zeilen und mindestens elf weitere Klassen. Verlangt den Umbau von `JdbcAuditStoreAccess`, `JdbcAuditAppendAccess`, `JdbcVaultAccess` und `CounterSlot` in verzweigungsfreie Teile, mehrere Umbau-Slices mit Integrations- und E2E-Lauf an jeder Closure, und eine neue Grenze statt zehn Klassen. Die 80 % messen danach einen Nenner ohne 135 bis 218 Zeilen JDBC-Code |
| **C — Ziel 75 % für das Modul, (a) und (b) innerhalb der Grenzen (vorgeschlagen)** | Mit fünf Klassen fehlen 54 Zeilen, ein Drittel der 165 Zeilen Logik: mit Abstand erreichbar, auch wenn die Obergrenze nicht ganz trägt; ohne sie 111, zwei Drittel; kein Umbau über die bestehenden Nähte des Adapters hinaus; Bezugsgröße und Sperrklinke bleiben | Lockerung des Ziels für ein Modul; zwei Zielwerte in `SPEC-538` und im Bericht; das Gate braucht ein Ziel je Modul |
| D — Bezugsgröße des Moduls: `make test` vereinigt mit seiner Integrationseinheit | Misst, was die Integration prüft; 80 % ohne Umbau | Gegen A2 der [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md): Das Gate bräuchte Docker oder einen Wert aus einem Lauf außerhalb von `make gates`; Ziel und Untergrenze mäßen verschiedene Größen |
| E — Generische SQL-Naht (`execute(sql, parameter)`) mit Fake im Unit-Fall | Macht fast jeden JDBC-Pfad zu „Logik“; 80 % ohne Ausnahme | Ein Fake der SQL-Ausführung ist ein Double von JDBC in anderer Form (J1 der ADR-0101): Der Fall sichert SQL-Text und Parameterpositionen zu, die allein die Datenbank prüfen kann |

## Konsequenzen

- Positiv (C): Der Restweg ist mit Fällen erreichbar, die Logik zusichern; kein Fall prüft SQL-Text.
- Positiv (C): Nähte und Ausnahmen bleiben in den Grenzen der ADR-0101; ihr Trigger zu den ausgenommenen Klassen tritt
  mit diesem Modul nicht ein.
- Negativ, akzeptiert (C): Die fünf weiteren Ausnahmen schöpfen mit den fünf bestehenden die Grenze von zehn Klassen
  über alle drei Module aus. Jede spätere Ausnahme, auch in `blf-archive-postgresql` oder `referenzanwendung`, lässt
  den Trigger der ADR-0101 zu den ausgenommenen Klassen eintreten. Grund: Die Grenze ist eine Grenze für das ganze Repo,
  und eine Ausnahme mehr ist dann eine eigene Entscheidung, keine Folge dieser.
- Negativ, akzeptiert (C): Das Modul hat ein niedrigeres Ziel als alle anderen. Grund: 706 der 921 ungedeckten
  Zeilen sind JDBC, die nach Nr. 7 der ADR-0101 kein Unit-Fall decken soll; ihr Beleg ist die Integrationseinheit.
- Negativ (B, falls gewählt): mehrere Umbau-Slices am Adapter; die Grenze von zehn Klassen ist neu zu setzen.
- Folgepflicht bei Annahme (Spezifikation): `SPEC-538` nennt das Ziel je Modul, `SPEC-537` Anm. 8 Nr. 5 die Zeile
  der Ziele in der Konfiguration und Nr. 7 den Abstand zum Ziel des Moduls; die Historie nennt es.
- Folgepflicht bei Annahme (Gate): `make coverage-check` liest das Ziel je Modul und nennt den Abstand dazu;
  `make coverage-fixtures` trägt ein Modul mit eigenem Ziel und ein Ziel ohne Modul (Exit 2); die
  Sensor-Beschreibung nennt es. Träger ist der Slice, der die Fälle des Moduls schreibt.
- Folgepflicht bei Annahme (Index): Der ADR-Index führt bei 0099 und 0101 im Status „teils abgelöst durch 0116“.
- Folgepflicht bei Annahme (Trigger-Audit): Mit der Annahme tritt der Trigger der ADR-0101 zur Ablösung der
  ADR-0099 in Nr. 7 ein. Seine Prüfung ist diese ADR: ADR-0101 gilt für jedes andere Modul unverändert fort; die
  Annahme hält das mit dem Index-Eintrag fest. Gilt B, gelten `Supersedes`, Index-Eintrag und dieser Audit
  nicht, weil B das Ziel nicht ablöst; dann tritt der Trigger der ADR-0101 zu den ausgenommenen Klassen ein, und die
  Annahme setzt die neue Grenze.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| JaCoCo-Auswertung der Messdateien aus `make test` | Nennt je Modul den Abstand zu seinem Ziel; ein Ziel für einen Modulnamen ohne Hauptcode oder außerhalb 0 bis 100 ist Exit 2 | `make coverage-check` |
| Fixture-Satz `fixtures-coverage-check` | Ein Modul mit eigenem Ziel (Abstand dazu), ein Ziel ohne Modul (Exit 2) | `make coverage-fixtures` |
| JaCoCo-Auswertung, ausgenommene Klasse | Hält Nr. 2 wie Nr. 8 der ADR-0101: Zweig, fehlende Klasse oder fremdes Modul ist Exit 2 | `make coverage-check` |
| d-check `pinsync` | Untergrenzen in Spezifikation und Konfiguration gleich | `make docs-check` |
| Grenze, kein Gate | Höchstens zehn ausgenommene Klassen, keine über 50 Zeilen, jede Operation mit Integrationsfall: Review, Verifikation und Trigger-Audit der Welle-Closure | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- `make coverage-check` für `blf-persistence-postgresql` 80 % Zeilen oder mehr meldet (Ort: Bericht
  `build/reports/coverage-check/coverage-check.json` und die Closure-Notiz des Slice, der es erreicht) — dann gilt
  wieder das Ziel aller Module;
- ein Slice nach Annahme in seiner Closure-Notiz festhält, dass das Modul 75 % mit Fällen ohne Testumgebung nicht
  erreicht;
- `make coverage-check` für ein anderes Modul unter 80 % meldet und dessen ungedeckte Zeilen überwiegend JDBC sind
  (Ort: derselbe Bericht und die Closure-Notiz des Slice, der es feststellt);
- eine andere ADR als ADR-0116 die [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) in Nr. 1, 7 oder 8 ablöst,
  oder ADR-0101 `Deprecated` wird.

## Belege

[`belege/0116/`](belege/0116/README.md): Ausgabe von `make coverage-check`, Zählung je Datei, Klasse und Methode mit
dem Werkzeug aus `make test`, Urteil je ungedeckter Zeile und der
[Messbericht](belege/0116/messbericht-startmessung.md). Nicht gemessen: der Zuwachs nach einem Umbau, JDK 25.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-17 | Proposed | slice-489 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
