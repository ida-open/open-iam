**Stand:** verkörpert — `harness/sensors/stempel-check.md` §Vertrag · seit slice-486. Nach
[ADR-0160](../../../../adr/0160-pruefsumme-der-messdatei-und-uebersetzung-ohne-verlauf.md) Nr. 1 und 2
nennt der Stempel die Prüfsumme der Messdatei, und eine Stichprobe mit `PASS` schreibt nichts unter `stempel/`; eine
schwankende Messung ist kein Befund. Durchsetzung: `make stempel-probe`. Ein weiterer Fund löst den
Re-Evaluierungs-Trigger der ADR aus.
