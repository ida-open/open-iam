# Verifikation von slice-768

Prüfstand `67d3e20d1` auf `slice-768` gegen `2d38ebee3` auf `main`.
[Erstprüfung](2026-12-28-slice-768.md) und [Nachschau](2026-12-28-slice-768-nachschau.md) liegen vor.

## Plan und Lieferpunkte

1. Der Fall am Kern prüft die Wertänderung und das Entfernen der Relation jeweils mit vorhandener und
   gelöschter Outbox-Zeile. Er vergleicht Ursachenmenge, Anzahl und Kennung der Aufgabe vor und nach Zustellung.
   Die Leseprobe mit derselben Berechtigung gelingt bis zur Neuberechnung. Danach verlangt der Fall den neuen Wert
   bzw. das fehlende Attribut und die Ablehnung. Beide Abonnements quittieren die späte Nachricht mit
   `CAUSES_MISSING`. Die Abfrage nach Ereigniskennung trennt den frischen Prozess von den verspäteten Auslösern.
2. Schema und Fixture liegen unter `tests/e2e/`. Der Strukturtest gleicht Pflichtfelder und Aktionen mit dem Schema
   ab. Der Durchstich liest die Schritte und Erwartungen aus derselben Ressource. Die Bindung der Leseregel
   verwendet die Berechtigung des Aufrufs und den berechneten Wert. Das Modell aus slice-073 trägt die Bedingung.
   §1 und §2 lassen den gemeinsamen Runner und den verteilten Lauf von E2E-042 bei slice-512.

Der Diff deckt die Pfade aus §3 einschließlich der Ressourcenprüfung und der Sensorbeschreibungen ab.
Die Fallliste führt drei Unit-Fälle und zwei Durchstiche. Die Matrix zählt bei SPEC-083 drei Unit-Fälle und
einen Durchstich sowie bei SPEC-085 zwei zusätzliche Durchstiche.

## Gegenproben und Laufbelege

| Zelle | Beobachtung |
|---|---|
| N-0 | Die immer ablehnende Regel sperrt bereits die erste Leseprobe. |
| N-1 bis N-3 | Ohne Nachholen fehlt die erwartete Ursache bei Wertänderung, Löschvariante und Relationsentzug. |
| N-4, N-5 | Die verschobene Uhr lässt das Fehlersignal bzw. den rechtzeitigen Prozess ausbleiben. |
| N-6 | Die gelockerte Prüfung des Grundes lässt den Strukturtest auf beiden JVMs scheitern. |
| N-7 | Die sechs Änderungen an Zustand, Entscheidung, Prozess, Audit, Outbox und Version schlagen einzeln an. |
| N-8 | Die Gegenproben mit verschobener Pause und doppelter Wiederaufnahme finden die alte Prüfung zu schwach. |

Das Mutationsprotokoll zu N-0 bis N-5 und N-7 enthält zwölf Fehler bei 14 Fällen. Der getrennte Lauf zu F-1
zeigt zwei fehlende Ausnahmen. Der Fix vergleicht vor der Variantenbildung die gesamte geordnete Liste.
Damit ist F-1 aus der Nachschau bestätigt. Im XML-Bericht des fokussierten PostgreSQL-Laufs bestehen beide
Methoden ohne Auslassung. Der Merge danach übernimmt nur Planänderungen.

Die Protokolle von `make gates` und `make spec-abdeckung` zeigen gültige Stempel und 4487 Fälle mit Kennung
bei null Matrixbefunden. Mein eigener Lauf von `make stempel-check` auf dem Prüfstand endet mit Exit 0.
Alle Integrations- und Generatoreinheiten sind gültig.

## Übergabe

Beide Lieferpunkte sind bestätigt. Kein offener Verifikationsbefund.
Die Änderung der Referenzanwendung löst die vollständigen E2E-Läufe auf dem Stand für main aus.
Die Closure trägt deren Belege nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
den Gate-Lauf auf main, den Lerneintrag, den Registerabgleich
und den Ausgang des Schemarisikos. Die Wellen-Closure prüft die Paarungen aus §2.
