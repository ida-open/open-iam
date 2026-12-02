# Die Größe eines Vorrats ist an die Zahl der Fäden, die ihn nutzen, nicht gebunden

**Sub-Area:** `*`

Eine feste Größe und eine feste Fadenzahl stehen in getrennten Einstellungen; ist die Größe kleiner, misst eine
Skalierungsmessung das Warten am Vorrat statt der Arbeit.
**Vorgang:** slice-050
**Fund:** Die Grundeinstellung hat zehn Verbindungen und einen Faden je Replikat; `RecalculationWorker` und
`PersistenceSettings` kennen einander nicht (Review INFO-3, Verifikation V-4).
