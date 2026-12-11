# Der Exit eines Gates geht hinter einer Pipe verloren

**Sub-Area:** `*`

Ein Lauf leitet die Ausgabe eines Gates durch ein zweites Kommando (etwa `tail`) und verkettet danach mit `&&`; die
Kette sieht den Exit des zweiten Kommandos, nicht den des Gates, und ein roter Stand wird committet.
