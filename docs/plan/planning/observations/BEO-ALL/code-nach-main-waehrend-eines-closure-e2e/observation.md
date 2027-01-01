# Code geht nach main, während die E2E-Läufe einer Closure laufen

**Sub-Area:** `*`

Ein Slice fährt an der Closure seine E2E-Targets auf dem Stand für `main`. Währenddessen übernimmt `main` einen anderen
Slice mit Code. Die Läufe sind grün, belegen aber nicht mehr den Stand nach dem Merge und müssen erneut laufen.
