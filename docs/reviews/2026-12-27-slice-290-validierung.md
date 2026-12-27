# Validierung von slice-290 am 27. Dezember 2026

**Rolle** Validator · **Stand** `1c0316e84` · **Empfänger** Planner

**Bedarf.** Betreiber müssen die Auswertung von Regeln begrenzen können. Fachanwender brauchen nach einem
Abbruch einen konsistenten Datenstand. [Lastenheft](../../spec/lastenheft.md) ·
[Regelpakete, Teilbericht zu SEC-05](../user/regelpakete.md)

**Urteil.** Für die Basiskomposition ist der Bedarf belegt. Bei einem Abbruch bleiben Objektversion und
ausgehende Ereignisse unverändert. Von elf Verdopplungen bleiben die ersten zehn erfolgreichen Änderungen
erhalten. Genau an den zulässigen Grenzen entsteht der erwartete Zielwert. Der Betreiber kann anhand der
dokumentierten Eingaben und Fehlercodes Grenzüberschreitungen und Selbstbezüge einordnen.

**Grundlage und Grenze.** Im JUnit-Ergebnis von `EngineLimitsDurchstichTest` des erfolgreichen eingebetteten
E2E-Laufs bestanden alle vier Fälle. Der Beleg gilt für PostgreSQL in der Basiskomposition. Eine persönliche
Abnahme durch Betreiber oder Fachanwender steht aus.
