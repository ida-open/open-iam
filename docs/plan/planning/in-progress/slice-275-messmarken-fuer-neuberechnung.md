# Slice slice-275: Messmarken für den Neuberechnungspfad

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt.
Er wechselt per `git mv` zwischen `open/`, `next/`, `in-progress/` und `done/` (Baseline-Modul 5).

**Welle:** ohne Welle.

**Bezug:** [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Scope) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

**Berührte Spec-Stellen:** `SPEC-203` Nr. 2 · `SPEC-441` Nr. 2 h) · `SPEC-455` · `SPEC-463` · `SPEC-510`.

**Verantwortlich:** Codex (Zweig slice-275).

**Autor:** Codex (Architect-Entwurf). **Datum:** 2026-12-08.

## 1. Ziel und Abgrenzung

**Ziel:** Die Referenzmessung zeichnet die produktiven Zeitgrenzen von Pool, Queue, Regelauswertung,
Schreiboperationen und Commit je Replikat nachvollziehbar und zuschaltbar auf.

Slice-049 misst Profil A in der Legacy-Basiskomposition ohne aktives Policy-Modell mit `SHARED`.
Profil B nutzt das aktive Folgemodell mit `ADVANCE`. Die Ergänzung folgt dem Betreiberauftrag für mehr
und bessere Messmarken. Slice-274 wertet Altmarker offline aus. Dieser Slice übernimmt weder Altanalyse
noch die nächste vollständige Vergleichsreihe.

**Ausdrücklich außerhalb des Slice:**

- Änderungen an Queue, Regeln, Transaktions-, Sperr- und Audit-Verhalten. Die Messung läuft im gegebenen Pfad.
- Flächige Instrumentierung und Ausbau der Produkttelemetrie. Der neue Beleg ist auf die Referenzmessung begrenzt.
- Ein neues Skalierungsergebnis oder eine Produktoptimierung. Für eine vollständige neue Vergleichsreihe
  ist ein eigener Analyse-Slice mit festem Datensatz, Vergleich und Aussagegrenzen zuständig. Beide ADRs
  und die Zielwerte bleiben gültig.

## 2. Definition of Done

- [x] Die Messkomposition liefert die versionierten Marker aus §3 mit kontrollierter Zuordnung. Der Produktpfad
      ohne Opt-in erhebt keine neuen Zeitwerte und erzeugt keine Ereignisse, Empfänger oder Ausgabedateien.
- [x] Die kurze Diagnoseprobe belegt die Markengrenzen und Falsifizierer nach §3. Die kontrollierte
      PostgreSQL-Gegenprobe trennt Advisory- und Relationskonflikt vom Zeilenkonflikt der bekannten Fixture.
- [x] Der Bericht unter [ADR-0023-Belege](../../adr/belege/0023/README.md) enthält die Aus/An-Paardifferenzen,
      ihre Streuung, die fachlichen Orakel, den PostgreSQL-Beleg und die Grenzen der Aussage.
- [x] `make gates` und unabhängiger Review und Verifikation unter `docs/reviews/`, jeweils mit geprüftem Commit.
- [x] Die betroffene Sensorzeile beschreibt Aufruf, Grenze und Beleg des Diagnosemodus.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [x] Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan vor Code

| Komponente | Änderung | Nachweis |
|---|---|---|
| PostgreSQL-Adapter | Pool, UnitOfWork, Audit, Zähler und Outbox | Semantische JDBC-Grenzen am Aufrufer |
| BLF-Engine | RecalculationRunner und RecalculationPreparation | Claim, Auftragsversuch, Auswertung |
| Mess-Quellsatz | Replikat, Katalog, Steuerung und Markerprüfung | Laufbindung und Offline-Auswertung |
| Skript, Make-Ziel, Sensor und Belegindex | Kurzer Diagnosemodus | Verbindlicher Aufruf und Beleg |
| Adapter-/Engine-Tests und Mess-Gegenprobe | Gültige und ungültige Fälle | Form und fachliche Gleichheit |

**Transport.** Interne JFR-Ereignisse über die APIs des gepinnten JDK. Kein neuer Port, keine neue öffentliche
Konstruktorsignatur und keine Exportbibliothek. Alle neuen Ereignistypen sind mit `@Enabled(false)` deaktiviert.
Nur eine explizite Messaufnahme darf sie einschalten. Aktivierung pro Mess-JVM einmal beim Aufbau festlegen.
Der Pfad ohne Opt-in ruft die Fachoperation direkt auf. Er erhebt keine neuen Zeitwerte, baut keine
Aufnahme und lädt keine JFR-Hilfsklasse. Optionale JFR-Typen bleiben in separat geladenen internen Hilfen.
Bei fehlendem JFR oder nicht aktivierbarer Aufnahme scheitert ausschließlich der angeforderte Diagnosemodus
vor dem Start als ungültige Messung. Der Standardpfad bleibt lauffähig. Tritt der Ausfall erst während der
Aufzeichnung ein, bleibt das fachliche Ergebnis maßgeblich; der Diagnosebeleg ist ungültig.

`ObservabilityPort` ist an diesen Stellen nicht verdrahtet. Seine Produktmetriken und Traces sind kein
Empfänger für technische Laufmarker. Die Katalog- und JDBC-Messung von Slice-049 bleibt für ihren
bestehenden Nachweis verfügbar. Der Aus/An-Vergleich behandelt sie in beiden Armen gleich.

| Marker | Beginn und Ende |
|---|---|
| `POOL_WAIT` | `free.poll(wait, NANOSECONDS)` einschließlich Timeout oder Unterbrechung |
| `POOL_VALIDATE` | Aufruf `Connection.isValid(5)` einschließlich false und SQL-Ausnahme |
| `POOL_OPEN` | JDBC-Quelle `open()` für eine Ersatzverbindung nach Startbefüllung |
| `TX` | `PostgresUnitOfWork.execute` von Leihantrag bis Rückgabe oder fehlgeschlagener Leihe |
| `JDBC_COMMIT` | Ausschließlich `Connection.commit()` einschließlich Fehlschlag |
| `QUEUE_CLAIM` | `RecalculationRunner.claim` mit Übernahmetransaktion, auch leer oder gescheitert |
| `JOB`, `JOB_ATTEMPT` | `process` mit Fehlerpfad und je Versuch Vorbereitung bis Abschluss |
| `RULE_LOAD` | `CatalogView.standContent` einschließlich Paketprüfung |
| `RULE_EVALUATE` | `Evaluator.evaluate` für `SetCalculated` nach `RuleStands.of` |
| `RIGHTS_LOCK` | JDBC-Aufruf zur Anforderung der Rechte-Sperre |
| `RIGHTS_WRITE` | JDBC-Schreibaufruf des Rechtezählers bei `ADVANCE` |
| `AUDIT_HEAD_LOCK` | JDBC-Aufruf zur Audit-Kopfanforderung |
| `AUDIT_INSERT`, `AUDIT_HEAD_UPDATE` | JDBC-Aufrufe für Ereignis und Kopf in `PostgresAuditLog` |
| `OUTBOX_INSERT` | JDBC-Schreibaufruf in `PostgresOutboxStore.append` |

Die Methodenmarker an Runner und UnitOfWork bilden die Eltern. Zeitmessung um JDBC-Aufrufe nutzt die
aufgeführten semantischen Stellen. Der Slice führt keinen vollständigen Statement-Trace ein.

**Schema und Auswertung.** Der Koordinator vergibt pro Lauf eine Kennung. Jede JVM exportiert genau ihre
Aufnahme mit Schemaversion, Laufkennung und Replikatnummer. Ein technischer Fadenbezug und lokale Folgenummern
oder geprüfte Intervallzuordnung verbinden Claim, Jobversuch, Transaktion und untergeordnete Marker. Der
Faden erhält nur einen synthetischen Kontext. Übernommene Aufträge je Claim werden als Anzahl erfasst.
Jede aktive Marke endet in `finally`, und Kontextbindung wird dort wiederhergestellt oder entfernt.
Timeout, Retry und Rollback dürfen keine Marke an den nächsten Aufruf vererben. Jede
Dauer entsteht durch die Differenz zweier `System.nanoTime()`-Werte derselben JVM. Beim Export Offset zum
lokalen Aufnahmebeginn nutzen. Fadenbezüge bleiben numerische lokale Werte. Dateikopf und Run-Manifest binden
Aufnahme und Ergebnisprotokoll. Weder JVM-Startwerte noch JFR-Epochenzeiten zwischen Replikaten verrechnen.
Für Aus/An misst der Koordinator auf derselben lokalen monotonen Uhr von der Freigabe der wartenden Worker
bis zur ersten Beobachtung des terminalen Auftragsstands. Terminal-Bedingung, Abfragepfad und Takt sind
in beiden Armen identisch. Aufnahmebereitschaft und Zielprüfung werden vor der Freigabe abgeschlossen.
Stopp, Dump, Export und Auswertung folgen nach dem Zeitende. Die in Slice-049 berichtete Wandzeit
von der ersten Verbindungsanforderung bis zum letzten erfolgreichen Schreib-Commit behält ihre Definition.

Marker tragen nur feste Operationskennungen, technische Lauf-/Replikat-/Faden-/Folgekennungen, Zeitwerte und
Ergebniswerte aus geschlossenen Mengen. Keine SQL-Texte, Parameter, Exceptions als Text, Stacktraces, Paket-,
Objekt-, Nutzer- oder Mandantenkennungen in den neuen Aufnahmen. Fehlerpfade bewahren das bisherige Ergebnis.
Aufzeichnung bleibt während der Last lokal und mit einer vorab gesetzten Speicher- und Dateigrenze gepuffert.
Kein laufender Export. Die Dateigrenze kann alte, vollständige JFR-Chunks rotieren. Deshalb vergibt der
aktivierte Recorder jeder emittierten Marke eine fortlaufende JVM-lokale Nummer und zählt die Emissionen
je fester Operationskennung außerhalb von JFR. Nach Ende der Worker schreibt das Replikat ein kleines,
separates End-Manifest mit Laufbindung, Endstatus, Soll-Folgebereich und Soll-Zählwerk, soweit die
Ausgabe möglich ist auch bei fehlerhafter Dump-Validierung. Das Manifest enthält keine einzelnen
Ereignisse. Der Offline-Reader verlangt ein vollständiges Manifest und vergleicht Anzahl, Typzählwerk
und die Menge eindeutiger Folgenummern mit der Aufnahme. Fehlende Enddaten, doppelte oder fehlende Nummern,
erkannter Datenverlust oder ein zu knappes Aufzeichnungslimit machen den Diagnosebeleg ungültig.
Eine Probe mit absichtlich abgeschnittener oder durch eine zu kleine Grenze rotierter Aufnahme muss die
Lücke auch dann erkennen, wenn die verbleibenden Chunks lesbar sind.

Hierarchie und Überlappungen ausweisen. Rest je Job-, Claim- und TX-Fenster ist die jeweilige Dauer
abzüglich der Vereinigung seiner direkten Teilintervalle. Auch die unmarkierte Zeit innerhalb einer TX bleibt
dadurch sichtbar. Katalogzugriff, Transaktion und untergeordnete JDBC-Marker
sind verschachtelt. Untermarker werden nicht erneut als exklusive Zeit addiert. Rollback und Wiederholung
bleiben sichtbar. Disjunkte Zeiten je Faden/Replikat lassen sich summieren. Diese Summe ist Kapazitätszeit und
liefert keinen kritischen Pfad und keine isolierte Server-, WAL- oder CPU-Zeit.

**Verpflichtende PostgreSQL-Gegenprobe.** Der Rechtezähler verwendet transaktionsgebundene
Advisory Locks je Mandant. Der Audit-Code fordert den Kettenkopf per `FOR UPDATE` an. Die Queue nutzt
`FOR UPDATE SKIP LOCKED`. Die Anweisungen nehmen auch Relationssperren. JDBC-Aufrufdauern unterscheiden
diese Wartearten nicht. Die Gegenprobe läuft isoliert auf dem gepinnten PostgreSQL-/Docker-Stand von
Slice-049, außerhalb des Skalierungslaufs und der Zeitfenster des Aus/An-Vergleichs.

Die Fixture hält je Fall gezielt eine Sperre. Der Worker ruft erst nach Bestätigung der Halteoperation
die entsprechende produktive Stelle auf:

| Fall | Gehaltene Sperre | Produktiver Gegenaufruf |
|---|---|---|
| Advisory | Konfligierender Advisory Lock für den Rechtezähler des Fixture-Mandanten | Rechtezähler nehmen |
| Relation | Konfligierende Tabellensperre auf der Auftragstabelle | Queue-Claim mit `FOR UPDATE SKIP LOCKED` |
| Zeile | `FOR UPDATE` auf dem vorhandenen Audit-Kopf des Fixture-Mandanten | Audit anhängen und Kopf anfordern |

`SKIP LOCKED` überspringt gesperrte Zeilen und wartet weiterhin auf die notwendige Tabellensperre.
Sie speichert mit `pg_backend_pid()` die Backend-PIDs genau der beiden Verbindungen, die Halteoperation
und produktive Anforderung in diesem Fall ausführen. Die PID eines anderen Pool-Abrufs ist kein Beleg.
Ein Beobachter
wartet begrenzt in getrennten, kurzen Transaktionen auf `pg_stat_activity.wait_event_type = 'Lock'`.
Je Fall liest er im bestätigten Blockierfenster einen kompakten Sperrenbeleg. `pg_blocking_pids()` muss
den bekannten Halter liefern. `pg_locks` liefert die zugeordneten Sperrtypen, Modi und `granted`;
die Fixture fragt diese Sicht nicht fortlaufend ab. Nach Freigabe endet der konkurrierende Aufruf.
Für Advisory und Relation müssen `wait_event` und die offene Sperranforderung den jeweiligen Typ stützen.
Bei der bekannten Zeilen-Halteoperation ist `transactionid` oder `tuple` zulässig. `transactionid`
bezeichnet das Warten auf eine Transaktion und stützt die Zeilenzuordnung nur zusammen mit der bekannten
Halteoperation und Blockiererzuordnung. Eine falsche PID oder Freigabe vor gültiger Aufnahme macht den
Fall ungültig. Rohfelder sind Fall, Rolle, technische PIDs, Wartetyp, Ereignis, Sperrtyp, Modus und
`granted`. Der Beleg exportiert keine Anweisung, Parameter, Schlüssel, Zeilenwerte oder Nutzdaten.

Die Probe bestätigt die Zuordnung unter kontrollierter Konkurrenz. Sie bestimmt weder die Häufigkeit
noch die Dauer dieser Wartearten im ursprünglichen Lastlauf.
[PostgreSQL 19: pg_locks](https://www.postgresql.org/docs/19/view-pg-locks.html) ·
[PostgreSQL 19: Warteereignisse](https://www.postgresql.org/docs/19/monitoring-stats.html#WAIT-EVENT-LOCK-TABLE).

**Lieferfolge im Slice.** Zuerst lokales Aufnahmeschema, Pool-Grenzen, Claim und Auftragsversuche mit
Positiv-/Negativprobe. Danach Regel- und JDBC-Marken an denselben Recorder binden und den kleinen Aus/An-Beleg
erheben. Die beiden Commits bleiben im selben Slice, da erst die zweite Lieferung den Diagnosebeleg schließt.

**Vorab festgelegte Prüfung.** Der Diagnosemodus verwendet das gepinnte `make skalierungsmessung`, einen
kleinen Bestand (1.000 Aufträge), identische Artefakte, Einstellungen und Datenbankkopien. Profil A mit
zwei Replikaten fährt drei Paare Aus/An mit alternierender Reihenfolge. Profil B fährt zusätzlich eine
Markenprobe für den tatsächlich ansteigenden Rechtezähler. Das Artefakt enthält die Instrumentierung
in beiden Betriebsarten. Aus aktiviert keine neue Aufnahme. Aktiviere im An-Zweig nur die festen Ereignisse
mit Schwelle null und ohne Stacktraces. Berichte je Paar die auf derselben Koordinator-Uhr gemessenen Dauern, die
absolute und relative Paardifferenz und die Streuung der Differenzen. Gleiche fachliche Ergebnisse,
vollständige Pflichtmarker und ein gültiges Messfenster ohne belegte Fremdlast tragen den Vergleich.
Bei wechselnden Richtungen oder wenn die Streuung die beobachtete Differenz überdeckt, bleibt die
Messbeeinflussung unbestimmt. Der Bericht hält die Aussagegrenze für einen späteren Vollvergleich fest.
Zielwert und Abnahme von Slice-049 bleiben davon unabhängig.

**Gegenproben.** Kontrollierter belegter Pool-Slot, valide Verbindung und erzwungene Ersatzöffnung machen
alle drei Pool-Grenzen unterscheidbar. Ein Normalauftrag belegt Queue, Katalog, reale Auswertung, Audit,
Outbox und Commit. A hat `SHARED` und keinen `RIGHTS_WRITE`. B belegt `ADVANCE` und `RIGHTS_WRITE`.
Ein gültig leerer Claim hat eine Claim-Marke und null Aufträge. Ein fehlender Pflichtmarker, eine leere
Aufnahme bei geleisteter Arbeit, ein falscher Lauf-/Replikatbezug oder ein Kind außerhalb seines lokalen
Fensters macht den Diagnosebeleg ungültig. Die Aus-Probe startet den Worker in einer gepinnten JVM mit
ausgeschlossenem `jdk.jfr` und beobachtet das unveränderte fachliche Ergebnis ohne Aufnahme. Für An werden
eine nicht startbare Aufnahme und ein unbeschreibbares Aufnahmeziel jeweils vor der Workerfreigabe abgewiesen.
Eine absichtlich während des freigegebenen Laufs gestörte Aufnahme lässt das fachliche Ergebnis bestehen
und macht den Diagnosebeleg ungültig. Ein normaler An- und ein Aus-Lauf müssen denselben fachlichen
Digest, dieselbe bestätigte Zahl, keine doppelten wirksamen Änderungen und keinen Restbestand liefern.
Der unabhängige Verifier rechnet je einen Claim und Schreibversuch nach, prüft die drei
PostgreSQL-Zuordnungen und beobachtet die roten Gegenproben auf festem Stand.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice-049 ist in `done/`, sein A-Nachweis und der Betreiberauftrag liegen
fest. Der Arbeitsbaum berührt keine aktive Messkopie. Der Offline-Slice-274 kann daneben abgeschlossen werden.

**Rückführungen:**

- `in-progress` → `next`: Ein öffentlicher Port, ein neuer Laufzeit-Pin oder ein zweites Messprofil
  außerhalb der kurzen A/B-Proben wird für die Zusage erforderlich. Neuen Zuschnitt anhand des Nachweises bilden.
- `in-progress` → `open`: Das bestehende Messprofil oder eine zu prüfende JDK-Laufzeit fehlt.

## 5. Closure-Trigger

Marker-Vertrag, kontrollierte PostgreSQL-Zuordnung und Gegenproben liegen auf dem geprüften Stand.
Der Aus/An-Bericht hält Messbeeinflussung und Aussagegrenzen fest. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

- Messbeeinflussung oder Fremdlast überschreitet die Aussagegrenze nach §3. **Ausgang:** eingetreten. Die
  beobachtete Streuung begrenzt die Aussage zur Mehrzeit der Aufzeichnung.
- Die Messung lässt Überlappungen oder einige Anteile fachlich unaufgelöst. **Ausgang:** weiter offen für die
  isolierte Serverzeit. Die Gegenprobe belegt die Zuordnung im Fixture.

## 7. Closure-Notiz

- **Was hat funktioniert.** Alle sieben Diagnosearme bestätigen 1.000 Aufträge und fachlich
  gültige Ergebnisse. Die PostgreSQL-Gegenprobe unterscheidet Advisory-, Relations- und Zeilenkonflikte
  an den produktiven Aufrufen. Die lesbaren Verlustproben werden auch bei fehlenden vollständigen
  Ereignisblöcken am separaten Manifest erkannt.
  [Messbericht](../../adr/belege/0023/messbericht-slice-275.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-275-verifikation.md).
- **Was ging anders als geplant.** Die Paare zeigen eine längere beobachtete Zeit mit Aufzeichnung.
  Streuung und Abfrageintervall begrenzen die Aussage zur isolierten Mehrzeit.
- **Steering-Loop-Eintrag.** Vollständigkeit einer Aufzeichnung braucht eine außerhalb der Aufnahme
  bestimmte Sollmenge. Eine lesbare Datei mit ganzen fehlenden Ereignisblöcken ist der Gegenfall.
- **Beobachtungs-Register.** `BEO-ALL/aussage-ueber-den-messumfang-hinaus` und
  `BEO-ALL/tragende-stelle-ohne-fall`.
- **Folge-Slices.** Ein neuer Lastvergleich braucht seinen eigenen Messplan und eine Auswertung der
  beobachteten Messbeeinflussung.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`). Die
Messung nutzt die bestehende Komposition, Werkzeugbindung und Belegablage.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/aussage-ueber-den-messumfang-hinaus`,
`BEO-ALL/messung-unter-fremdlast` und `BEO-ALL/beleg-und-gelaufener-stand-getrennt` binden §3.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
