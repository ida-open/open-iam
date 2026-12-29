# Verifikation von slice-777 am 2026-12-28

**Rolle:** Verifier, unabhängiger Kontext, OpenAI Codex. Stand `690ba7c5d` gegen `fc55cb9de`.
Geprüft sind Plan §1–§6, Erstbericht und Nachschau F-1, Lieferdiff, Anleitung und Sensorbelege.

## Befund V-1 · MEDIUM · offen

M8 verlangt je Umsetzung auch beim Aufruf für einen Mandanten einen Fehlercode außer
`PERSISTENCE_UNAVAILABLE`, seine Umsetzung und die Meldung. In `IamBackgroundWorkPortTest.kt` ruft
der Fall mit `FindFails` und `SCHEMA_VALIDATION_FAILED` allein `ALL_TENANTS` auf. Die Einzelprobe
„scheitert die Übernahme der Aufträge eines Mandanten“ beobachtet nur den Portcode beim Speicherausfall.
Die Signale fehlen in ihrer Auswertung. Der Vertragsfall des Kerns erreicht den IAM-Port nicht.

Damit könnte `OrderProcessor.runDue` nur für `WorkScope.Tenant` direkt `runTenant` aufrufen und bei einem
Schemafehler die Ursache als äußeren Code durchreichen und die Meldung verlieren. Der gebaute Pfad benutzt
`TenantRun.one` korrekt. Die Lücke betrifft den Beleg für den Wiederanlauf und die Diagnose des Betreibers.
Quelle ist §3 M8, `SPEC-486` Nr. 1 b) und c) sowie `SPEC-531` Nr. 4.

**Rückgabe an den Implementer.** Auf dem produktiven IAM-Port beim Einzelaufruf eines aktiven Mandanten
einen fremden Fehlercode innerhalb der Gruppe auslösen. Portcode, Ursachencode, Zähler und Logfelder prüfen.
Die gezielte Umgehung von `TenantRun.one` allein bei der Provisionierung muss genau diese Probe rot machen.
Danach erneute Verifikation.

## Lieferpunkte und Abgrenzung

- **Trennung, korrektheitskritisch.** Ein vorzeitig abgebrochener Lauf verzögert die Neuberechnung und die
  Ausführung fälliger Rechteänderungen weiterer Mandanten. Alle sechs Arbeiten nutzen `TenantRun` über
  `one` und `all`. Der gemeinsame Takt schützt die Verzögerung je Arbeit über alle Fäden.
  M7, M13 und M15 sind belegt. Für M8 bleibt V-1.
- **Meldung, sicherheitskritisch beim Inhalt.** Der Ausnahmetext könnte Daten eines Mandanten preisgeben.
  M17 prüft den Loginhalt am Worker und die weiterhin verfügbare Ursache. Die reine Zählerzuordnung
  dient der Diagnose. Die fünf Kernarbeiten prüfen Felder über `TenantFailureChecks`, die Provisionierung
  führt `iam.work.tenant.failed`. Für den Einzelaufruf fehlt der Nachweis aus V-1.
- **Anleitung, redaktionell.** Der Abschnitt „Ausfall in einem Mandanten“ in
  `docs/user/auftraege-und-warteschlangen.md` nennt alle sechs Läufe, die beiden Zähler, den
  ursprünglichen Code, die Drosselung und den erneuten Aufruf der Provisionierung. Er trägt keine Rechteentscheidung.
- Die Grenzen von slice-775 und slice-280 bleiben gewahrt. Drosselung, Abbruch und Ursache übernimmt
  `TenantRun`. Die Behandlung eines Worker-Errors bleibt bei slice-567. Gruppenbildung und Buchung je
  Auftrag sowie der Ausfall des Listenlesens bleiben im bisherigen Umfang.
- §3 deckt die 14 Hauptdateien einschließlich Testkit und die Adapter der Komposition. Die Wartefrist in
  `ProtectedValuesFixture.heldAtCommit` begrenzt das Warten auf die Schreibung. Die Ergänzungen des
  Prozessnachweises betreffen die Komposition. Der Rollenzuschnitt der Teststufen folgt
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md). Tags und Matrix folgen
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

## Geprüfte Sensoren und Gegenproben

Eigener Lauf auf `690ba7c5d`: `make stempel-check spec-abdeckung docs-check-host` Exit 0.
Alle Stempel gültig, 4444 Fälle mit Kennung, 0 Befunde, Matrix ohne Änderung.
Das Gateprotokoll des Implementers nach F-1 in `/tmp/777-review-gates.log` zeigt 602 Vertragsfälle,
0 Fehler, je JDK 3955 geprüfte Formen und 0 Befunde, alle 23 Module über der Mindestdeckung.

Die folgenden roten Ergebnisse stammen aus den isolierten Läufen des Implementers. Die Protokolle
`/tmp/777-probe-*.log` belegen bei gruppierten Eingriffen den erreichten Prüfpunkt je Testmethode.

| Fall | Eingriff und beobachtete Folge |
|---|---|
| M7 | Nur Speicherausfall abfangen. Probe 1 trifft den Digestfall im Nachholen, die letzte Prüfung im Runner, Aktivierung, Ereignisverarbeitung, Schlüsselabgleich und die Provisionierung ohne Code. |
| M8 | Umgehung der gemeinsamen Behandlung und falsche Zähler. Proben 1 und 4b treffen die fünf Meldefälle im Kern und den IAM-Gesamtaufruf. V-1 für den Einzelaufruf. |
| M8 Zusatz | Pauschale Umsetzung der Eingangsfehler. Probe 6b trifft unbekannte Mandanten, fremde Arbeit und die Initialisierungsprüfung. |
| M8 Code | Verfrühte Umsetzung des Ladefehlers. Proben 4b und 5 treffen den fehlenden Stand und die Abweisung des Aktivierungsauftrags. |
| M13 | Die beiden Verletzungen `WORK_ALL_ONLY_PERSISTENCE` und `WORK_SINGLE_LEAKS_FAILURE` sind auf `BGW-SC-07` gebunden. Die Proben 1 und 3 treffen beide Vertragskontrollen. |
| M15 | Getrennte Fristen je Faden. Der Fall „der erste Faden beachtet nach seiner Gruppe das Backoff des zweiten“ scheitert auf beiden JDKs laut `/tmp/777-m15-red.log` und dem zugehörigen Diff. Probe 7 trifft zusätzlich die Arbeitsschleifen bei langem Abstand. |
| M17 | Ausnahme im Log. Der Fall „der Worker behält die Ursache und meldet allein Arbeit und Code“ scheitert in Probe 7. |

## Übergabe

Die Verifikation bleibt bis V-1 offen. F-1 aus dem Review ist geschlossen. Die Closure trägt nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) beide E2E-Läufe
auf dem Zielstand, die Risikenausgänge, den Registerabgleich und den Lerneintrag.
