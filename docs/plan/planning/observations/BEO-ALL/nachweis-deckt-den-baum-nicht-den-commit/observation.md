# Ein Nachweis deckt den Arbeitsbaum, nicht den Commit

**Sub-Area:** `*`

Ein Nachweis des letzten grünen Laufs hält den Hash des Arbeitsbaums. Lief der Lauf auf einem Baum mit nicht
committeter Änderung, deckt der Stempel einen Inhalt, den der gepushte Commit nicht trägt; jede Prüfung, die dem
gestempelten Stand als dem geprüften vertraut, erbt die Lücke.
