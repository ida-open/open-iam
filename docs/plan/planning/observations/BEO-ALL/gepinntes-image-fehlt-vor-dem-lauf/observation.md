# Ein gepinntes Image fehlt auf dem Rechner, und der Lauf endet vor dem ersten Fall

**Sub-Area:** `*`

Ein Target mit Testumgebung setzt ein per Digest gepinntes Image voraus. Fehlt es auf dem Rechner, endet die Einheit mit
einem Fehler beim Aufbau; das sieht im Ergebnis wie ein Befund aus. Keine Prüfung vor dem Lauf nennt das fehlende Image.
