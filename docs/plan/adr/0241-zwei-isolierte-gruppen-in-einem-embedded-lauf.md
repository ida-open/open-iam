# ADR-0241: Zwei isolierte Gruppen in einem Embedded-Lauf

**Status:** Accepted

**Datum:** 2026-12-31

**Autor:** OpenAI Codex (Architect)

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-22](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
[ADR-0240](0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md)

**Schärft:** [SPEC-542](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 1,
Ausführung von `make e2e-embedded`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Am 30.12.2026 dauerte die serielle Referenz auf `8c6d855eca7d4f68b2701ccfc7def1be6aca660f` 42 min 59 s.
Im Versuch liefen zwei Gruppen vom ersten Start bis zum letzten Ende 27 min 11 s. Die JUnit-Berichte
enthielten dieselben 470 bestandenen Fälle in 90 Klassen. Die Differenz von 15 min 48 s gilt für je eine
Messung bei unterschiedlicher Hintergrundlast. Das Anlegen der Arbeitsbäume und der Vergleich danach lagen
außerhalb der Messung. Die Filter änderten die Arbeitsbäume beider Gruppen. Der Versuch belegt damit weder
eine feste Zeitersparnis noch einen Abschluss auf unverändertem Stand.

## Entscheidung

Wir wählen **zwei parallele Gruppen innerhalb eines Aufrufs von `make e2e-embedded`**. Beide prüfen denselben
Stand. Die Reihenfolge der Targets je Slice, der Abschlussbeleg je Target und `make keycloak-e2e-embedded`
bleiben unverändert.

1. **Start.** Der Runner wählt vor der Ausführung die belegte Betriebsart und nennt den Grund. Unter der
   gemeinsamen Startsperre prüft und reserviert er den RAM für den gesamten Lauf einschließlich Steuerung,
   Build und aller gleichzeitig benötigten Dienste. Die Grenzen des Rechners und seiner Kontrollgruppen,
   laufende Reservierungen, verfügbarer RAM nach Reserve und CPU-Einzelgrenzen gelten nach den Entscheidungen
   zum Rechnerbudget und zu den CPU-Limits. Auch bei zwei Gruppen gibt es keine CPU-Reservierung.
   Reicht es nur für eine Gruppe oder fehlt die Freigabe für zwei, läuft die vollständige Suite seriell.
   Passt auch das serielle Profil nicht, gelten Warten und Fehlbedarf nach der Startprüfung.
   `make durchstich-abdeckung` fährt Embedded stets seriell (SPEC-540 Anm. 9).
2. **Umgebungen.** Jede Gruppe hat ein eigenes Compose-Projekt mit eigenen Ports, Netz, Volumes, PostgreSQL
   und Ablage. Schreibbare Testdaten, temporäre Verzeichnisse und Teilergebnisse sind getrennt. Nur der
   zugehörige Lauf darf sie abbauen. Die Reservierung gilt bis zum geprüften Abbau. Bei Überschneidung mit
   einem anderen Slice muss der Nachweis für das Target-Paar die verwendeten Betriebsarten abdecken.
3. **Aufteilung.** Aus der Testauswahl des ungeteilten Targets am aktuellen Stand, mit denselben Tag-Filtern,
   ermittelt der Runner vorab Klassen und Testmethoden. Jede Klasse mitsamt ihren Methoden gehört genau einer
   Gruppe. Beide Gruppen enthalten Tests. Frühere Laufzeiten dürfen die Verteilung bestimmen. Auch Klassen
   ohne Messwert laufen mit. Die ausgeführten Methoden müssen zur Vorgabe der jeweiligen Gruppe passen.
   Bei erst zur Laufzeit registrierten Fällen zählt jede Instanz einzeln. Der Runner gleicht die registrierten
   Fälle und ihre Ergebnisse einschließlich der Häufigkeit ab.
4. **Nachweis.** Der Runner entzieht vor dem Start den alten Erfolgsbeleg. Unter einer gemeinsamen `runId`
   erhält `make e2e-report` einen Laufnachweis für `durchstichTest` mit Commit, Digest und den frischen
   JUnit-Ergebnissen. Erfolg setzt beide erfolgreichen Gruppen, jeden erwarteten Fall genau einmal mit
   `PASS` und den geprüften Abbau voraus. Fremde, doppelte oder fehlende Ergebnisse, Abbruch, Zeitablauf
   und Fehler sperren den Erfolg. Kein automatischer serieller Wiederholungsversuch ersetzt einen solchen
   Lauf. Die Statusregeln nach SPEC-088, SPEC-089 und SPEC-121 Nr. 4 gelten fort. Für die Laufzeitgrenze gilt
   die Startentscheidung in [ADR-0239](0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Nr. 2, für die
   fachlichen Fristen SPEC-087.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Weiter seriell | Eine Testumgebung genügt. | Die Laufzeiten aller Klassen addieren sich. |
| B — Zwei feste Klassenlisten | Einfache Verteilung. | Neue Klassen können fehlen, die Last kann sich verschieben. |
| **C — Zwei Gruppen aus dem aktuellen Bestand** | Neue Klassen laufen automatisch mit. | Zusätzlicher RAM und Abgleich der Teilergebnisse nötig. |

## Konsequenzen

Die Gruppen können Wartezeiten auf die Datenbanken überlappen. Ihre Gesamtdauer hängt auch von der längeren
Gruppe und der CPU-Last ab. Wer die Laufzeit vergleicht, misst den gesamten Aufruf einschließlich Vorbereitung,
Abgleich und Abbau. Der Beleg trennt davon die Wartezeit bis zum Start. Die Gruppen gehören zum selben Lauf
und ergeben zusammen einen Eintrag in der Liste der erwarteten Läufe.

## Fitness Function

| Prüfung | Erwartung | Make-Target |
|---|---|---|
| Serielle Kontrolle und beide Gruppen am selben Stand | Gleiche Fälle, Häufigkeiten und Ergebnisse einschließlich Parameterinstanzen | `make e2e-embedded` |
| Klassen ohne Messwert, fehlende Methode, vertauschte Gruppe, doppelte oder übersprungene Instanz, fremder Bericht | Neue Klasse läuft mit, jede Verletzung verhindert Erfolg | `make e2e-embedded` |
| Abbruch einer Gruppe, Zeitablauf, fehlerhafter Abbau | Kein Erfolgsbeleg und kein serieller Neustart, fremde Dienste bleiben unberührt | `make e2e-embedded` |
| RAM reicht nur für eine Umgebung, auch durch einen zusätzlichen Dienst | Vollständiger serieller Lauf | `make e2e-embedded` |
| Gemeinsamer Nachweis | Ein lesbarer Lauf für `durchstichTest` | `make e2e-report` |
| Messung mit Agent | Ein serieller Embedded-Lauf und eine Messdatei dafür | `make durchstich-abdeckung` |

Vor der parallelen Freigabe auf einem Rechner belegt ein Vergleich mit der seriellen Kontrolle die Gleichheit
und eine Abbruchprobe die Trennung. Der Messbericht nennt Profil, Limits, Laufzeiten, Fallvergleich und Abbau.

## Re-Evaluierungs-Trigger

Weichen im Messbericht einer erneuten Kontrolle Fälle oder Ergebnisse ab oder tritt ein Zeitfehler nur parallel
auf, läuft das betroffene Profil bis zum erneuten Nachweis seriell. Bei geänderten Diensten, Rechnern oder
Ressourcengrenzen gelten die Prüfungen des Rechnerprofils weiter.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-30 | Proposed | Messung der beiden Gruppen am 30.12.2026 |
| 2026-12-31 | Accepted | Entscheidung des Auftraggebers nach [Review und Nachschau](../../reviews/2026-12-30-slice-816-plan-review.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
