# Verifikation: slice-842, Nachtrag zur Closure — 2027-01-02

**Gegenstand:** `1959effd2`, gegen die offenen Punkte aus Teil 2.

**Verdikt:** Closure frei nach einer Textkorrektur in §2 und §7 (V-7). Kein Fehler im Code.

## Offene Punkte aus Teil 2

| Punkt | Stand | Beleg |
|---|---|---|
| `make e2e-embedded` | erfüllt | Exit 0, 99 Klassen, 518 Fälle in den JUnit-Berichten, 0 rot, 0 übersprungen; Runner nennt Betriebsart und Grund „keine Freigabe: kein Freigabelauf“ |
| `make keycloak-e2e-embedded` | erfüllt | Exit 0, 14 und 2 Fälle, 0 rot, 0 übersprungen |
| Stand seit den E2E-Läufen | unschädlich | `7cb90dd2c..1959effd2` ändert allein `docs/` und `harness/sensors/aufzeichnung.md` |
| `make gates` auf dem Endstand | erfüllt | Nachweis nennt `1959effd2`, sein Hash ist der des Arbeitsbaums |
| Messbericht, Plan, Berichte, Register | erfüllt | committet |
| V-5 Programm als Schreiber | erfüllt | Sensor-Beschreibung nennt die Grenze, §6 führt sie weiter, Träger slice-843 |
| V-6 Messung unter Last | erfüllt | §7 nennt die Abweichung, keine Aussage aus der Laufzeit |
| §7 | erfüllt bis auf V-7 | Lerneintrag, Register, Ausgang je Risiko |

## Die grünen Mutationen N3

Gefahren mit dem Aufbau der Probe in einer Wegwerfkopie, je mit dem echten Code und mit der Mutation.

| Fall | Echter Code | Mutiert |
|---|---|---|
| `N3-adresse`: zwei Testklassen lesen dieselbe `jar:`-Adresse, für die zweite ist das Archiv schon offen | beide betroffen | allein die erste |
| `N3-kind`: Archiv auf dem Klassenpfad der weiteren JVM, aus dem sie keine Ressource liest | betroffen, `RESSOURCE Klassenpfad` | keine betroffen |

Der Code ist an beiden Stellen richtig, es fehlt allein der Fall. `N5-woerter` und `T-archivinhalt` habe ich nicht
erneut gefahren.

## Befund

**V-7 LOW, Text in §2 und §7.**

1. Die Begründung zu `N3-kind` stimmt nicht. Das Archiv der Probe zählt auf dem zweiten Weg, weil das Kind daraus eine
   Ressource über ihre `jar:`-Adresse liest, nicht weil es erst nach dem Agenten geöffnet würde. Der fehlende Fall ist
   ein Archiv, aus dem das Kind keine Ressource liest. Ein Fall allein nach dem jetzigen Wortlaut kann grün bleiben.
2. Als Träger aller vier Fälle steht slice-843. Die beiden N3 führt der Plan von slice-845.

Die Spalte Meldung in `mutationen.tsv` nennt ebenfalls slice-843. Sie kann bleiben, wenn §7 den Träger richtig nennt;
eine Änderung dort ist kein reiner Doku-Stand und verlangt `make gates`.

**Grenze des E2E-Belegs.** Der aufbewahrte Nachweis enthält Protokolle und JUnit-Berichte, aber nicht `lauf.tsv`. Dass
beide Läufe auf `7cb90dd2c` liefen, steht allein in §7; die Protokolle widersprechen dem nicht, belegen es aber nicht.
