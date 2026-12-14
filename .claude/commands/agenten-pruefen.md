# Agenten prüfen (Harness)

Argument: $ARGUMENTS

Dieser Command prüft, ob die laufenden Agenten tätig sind und ob ein Hänger oder eine Endlosschleife vorliegt.
Er liest nur und ändert nichts. Gestoppt wird allein, was dieser Lauf selbst gestartet hat, per Prozess-Kennung;
Programme eines Subagenten stoppt der Subagent, den man dafür per Nachricht bittet.

## Schritte

1. **Lebenszeichen je Agent:** `bash tools/repo/lebenszeichen.sh` (optional mit Minuten). Das Skript nennt je Agent
   das Alter des letzten Span-Ereignisses, Rolle und Werkzeug. Ein Agent ohne Ereignis seit über 15 Minuten, der
   weder auf einen laufenden `make`-Lauf noch auf eine Warteschleife wartet, ist verdächtig.
2. **Läufe:** `pgrep -x make`, je Treffer Laufzeit und Arbeitsbaum (`readlink /proc/<pid>/cwd`). Nie `pgrep -f`:
   Es trifft die eigene Befehlszeile und meldet Geisterläufe.
3. **Warteschleifen:** je `sleep` den Elternprozess lesen (`/proc/<pid>/cmdline`, Muster `until` und `while`) und
   prüfen, ob die Datei oder Zeile, auf die er wartet, überhaupt entstehen kann. Eine Schleife auf etwas, das nie
   kommt, ist ein Befund (Beispiel: eine `.rc`-Datei eines abgebrochenen Laufs).
4. **Arbeitsbäume:** je `git worktree list`-Eintrag Kopf, Zahl der Commits vor `origin/main` und die Zahl
   geänderter Dateien ohne unversionierte. Eine Zahl, die sich zwischen zwei Prüfungen nicht bewegt, ist allein
   kein Befund; der Agent kann im Lauf eines Gates sein.
5. **Speicher:** `free -g` und Python-Prozesse ohne Deckel (`ps -eo pid,etimes,rss,args`, ohne Systemdienste).
   Jeder `python3` läuft unter `systemd-run --user --scope -q -p MemoryMax=…` und `timeout`.
6. **Scratchpad:** Dateien der Agenten, die in den letzten zehn Minuten geändert wurden.

## Urteil

- **Kein Hänger:** Lebenszeichen frisch, oder der Agent wartet auf einen Lauf, der läuft, mit einer Schleife, deren
  Ziel entstehen kann.
- **Hänger:** kein Lebenszeichen über 15 Minuten ohne laufenden Lauf; ein Lauf ohne Fortschritt über seiner
  üblichen Dauer; eine Warteschleife auf ein Ziel, das nicht entsteht.
- **Endlosschleife:** dieselbe Folge von Aufrufen im Span-Bestand ohne neuen Commit oder neues Ergebnis.

Bei einem Befund zuerst den Agenten per Nachricht fragen, dann erst eingreifen. Der Bericht an den Menschen nennt
je Spur Stand und Befund in einer Tabelle, dazu Speicher, und trennt „kein Hänger“ von „zu beobachten“.
