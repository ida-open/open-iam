# Nachverifikation von slice-745 am 29.12.2026

**V-1 ist behoben.** Die drei Lieferpunkte aus §2 sind zusammen mit der
[Erstverifikation](2026-12-29-slice-745-verifikation.md) bestätigt. Es gibt keinen neuen Befund.
Geprüft ist der Zweig ab der Erstverifikation bis zum Baum `a01ecd3f2026129fb135646a5585c9e5f0e86bda`.
Dieser entspricht dem vom Gate-Lauf erfassten Baum. Gemeinsamer Vorgänger mit `main` ist `ba0d7988e`.

## Wertebereich und Erfassung

Für SPEC-533 und SPEC-352 Nr. 7 b) bis e) und k) nimmt `RejectionLimits.limit` jeden positiven
`Long` an. Der Konstruktor mit `Int` delegiert unter Beibehaltung der Voreinstellungen an denselben
Prüfpfad. `IssuerRejections.newWindow` gibt die Zahl unverändert weiter. `RejectionCounters.save`
schreibt sie als `TypedValue.Integer`. `decode` prüft die positive Zahl im Wertebereich der
`BIGINT`-Spalte `window_limit`. Damit entfällt die zusätzliche Begrenzung auf 32 Bit.

- R27 in `IssuerRejectionWindowTest` eröffnet ein Fenster mit 2 147 483 648. Die neue Kerninstanz
  mit Einstellung 1 liest die bisherige Zahl aus demselben Speicher. Die zweite Abweisung steht
  einzeln im Audit. An der gespeicherten Grenze steht auch die letzte Abweisung einzeln, die nächste
  erzeugt einen Überhang von eins. Die Arbeit am Fensterende bestätigt die Zusammenfassung mit Anzahl 1.
- R28 erreicht `Long.MAX_VALUE` und prüft beim nächsten Aufruf `PERSISTENCE_UNAVAILABLE`.
  Der exakte Zählerschritt scheitert vor dem Schreiben. Zeile, Ereignisse und Metriken bleiben
  unverändert. Damit gilt die Fehlerfolge nach
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) und
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md).
- Beide Fälle setzen die Zählerzeile für den Grenzschritt gezielt auf den Vorgängerwert. Das erneute
  Öffnen in R27 erfolgt mit einer weiteren Kerninstanz am Satzspeicher. Die Fälle messen weder die
  Verarbeitung von Milliarden Aufrufen noch einen PostgreSQL-Neustart mit dieser Zahl.

## Belege und Übergabe

Auf JDK 21 und 25 bestanden je 25 Fälle in den vier Klassen zu Erfassung, Speicher, Fenstern und Worker.
Die XML-Berichte der Gegenproben zeigen je JDK genau fünf Fehler. Die Verengung beim Schreiben liefert
in R27 −2 147 483 648 und scheitert in R28 beim Lesen. Die frühere Lesegrenze führt in beiden Fällen
vorzeitig zu `PERSISTENCE_UNAVAILABLE`. Bei einfacher Addition bleibt in R28 die erwartete Ausnahme aus.

`make test contract-test integration-test spec-abdeckung gates` endete mit Exit 0. Die Protokolle
bestätigen 602 Vertragsfälle, fünf Integrationseinheiten, 4567 Fälle mit Kennung ohne Formbefund,
3956 Prozessformen je JDK ohne Befund und die erfolgreiche Stempelprüfung. Alle fünf Integrations-
und Generatorstempel stimmen mit den Eingaben des Laufs überein. Für die neu erzeugten Dateien
stimmen die 17 Stempel mit dem Protokoll und die sieben Messdateien mit ihren Prüfsummen überein.

Der Plan, die Anleitung und die Sensorbeschreibung bilden die Änderung ab. Der Aufbau der Komposition
blieb unverändert. Der Embedded-Beleg vor dem Review betrifft den früheren Stand. Die beiden
E2E-Abschlussläufe auf dem integrierten Stand und die übrigen Closure-Pflichten bleiben beim Planner.
