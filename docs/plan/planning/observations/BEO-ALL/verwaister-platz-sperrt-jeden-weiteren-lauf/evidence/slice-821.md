**Vorgang:** slice-821
**Fund:** Der erste Freigabelauf hinterließ Netz und Volume eines Archivs. Der Runner behielt deshalb seinen Platz,
wie [ADR-0239](../../../../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) es verlangt. Bis jemand die Reste
und danach die Buchung von Hand entfernt, endet jeder weitere Aufruf des Runners mit einem Fehler. Diese Ursache ist
behoben. Ein anderer unvollständiger Abbau hat dieselbe Folge, und die Bauanleitung nennt den Weg nicht. Er steht in
der Anleitung zu den Messungen.
**Quelle:** [Messbericht](../../../../../adr/belege/0241/messbericht.md), erster Versuch, und [Anleitung zu den
Messungen](../../../../../adr/belege/0239/README.md).
