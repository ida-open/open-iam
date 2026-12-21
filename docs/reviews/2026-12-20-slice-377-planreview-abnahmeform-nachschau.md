# Slice-377 · Nachschau der Planfassung R2

**Verdikt vom 20.12.2026. F-1 und F-2 sind geschlossen.** Geprüft wurden ausschließlich diese Befunde aus dem
Planreview anhand von `377-abnahme-invariante-plan-r2.patch` gegen `aeee87eb8` und
`377-abnahme-invariante-r2-antwort.md`.

- **F-1.** §2 verlangt das Grenzpaar mit festgelegten Ergebnissen für jede Zelle der §3-Matrix. Für die beiden
  weiterhin beanspruchten roten Graphfälle verlangt §2 je einen eigenen kontrollierten Arbeitsbaum, den Diff der
  Testkopie und die beobachtete Abweichung auf beiden JDKs.
- **F-2.** §1 ordnet V05 dem isolierten Graphfall zu. §3 benennt für zwei Verbotswege und für den rückwärts
  gerichteten Pflichtanfang jeweils den geprüften Portausgang. Die Aussage über beobachtete Fehlererkennung ist den
  bezeichneten Graphkopien zugeordnet. Der historische V-2-Befund bleibt der ursprünglichen DoD zugeordnet.

Zur Operatorentscheidung steht damit allein der Verzicht auf den vollständigen, pro geändertem Bedingungsglied
jeweils roten Einzelnachweis im Lieferpfad der Aufwandsbuchung. Darin eingeschlossen ist der Verzicht auf dessen
Einzelarbeitsbäume für die entfallenden Proben. Der Entwurf verankert für das ausgelieferte Verhalten stattdessen
eine unabhängige Prüfung der bezeichneten Buchungsinvariante. Die Grenzmatrix, sonstigen Lieferpunkte,
Gate-Schwellen und die Pflicht nach Modul 11 für fortgeltende kritische DoD-Testbehauptungen gelten weiter.

R2 ist hinsichtlich F-1 und F-2 entscheidungsreif. Die Operatorentscheidung und eine anschließende unabhängige
Verifikation stehen aus. Statische Nachschau ohne Test- oder Gate-Lauf.

**Bezug.** [Planreview mit F-1 und F-2](2026-12-20-slice-377-planreview-abnahmeform.md) und
[Original der Architekturbeurteilung](2026-12-20-slice-377-buchungsinvariante-original.txt).
