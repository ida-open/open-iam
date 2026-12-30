# Zusatzbelege zur Verifikation von Slice 304

Alle Proben verwenden `4c04b1ffa30139c43cbcfa5300d0d45fc5288ea0` auf dem isolierten Zweig
`verifyprobe-304` im Arbeitsbaum `open-iam-304-verify` mit eigener physischer Kopie des Caches.
Der unveränderte Lieferbaum gehört zum Zweig `slice-304`. Die Ergänzungen folgen der Anfrage zur
Zuordnung von Untervarianten in §2 und zur Prüfung des Vergleichs an der Bytegrenze.
Der ungefilterte Vorlauf ist in `/tmp/304-revision2.md` belegt.

Unter `/tmp/304-verifycase-<Name>/` liegen zu jeder Zeile der Prüfkopf `commit`, die Einschränkung
auf Testklassen in `filter.diff`, die jeweilige Mutation in `change.diff`, das Protokoll `run.log`
sowie die JUnit-Berichte. Prüfsummen von Kopf und Filter wurden zwischen allen Läufen verglichen.
Die Unit-Proben liefen mit `make test` und dem auf fünf Klassen begrenzten Testlauf in `blf-testing`
ohne Stempelübernahme oder -erzeugung. Die PostgreSQL-Proben liefen mit `make e2e-embedded`
für `RuntimePostgresTest`. Die beiden Kontrollläufe verwenden denselben Filter auf den unveränderten
Quellen. Der Filter blieb über alle Gruppen gleich. Vor jeder neuen Mutation wurden die Quellen
wiederhergestellt. Die Testaussagen selbst wurden nicht verändert.

| Name | Prüfpunkt | Ergebnis |
|---|---|---|
| unitgreen | Unit-Kontrolle | 25 von 25 bestanden |
| egreen | E2E-Kontrolle | 10 von 10 bestanden |
| ulim | `ExpressionBudget.inputBytes` mit `>=` statt `>` an der Grenze | 5 von 25 rot mit `limit=maxInputBytes`, alle in `RuntimeInputSizeTest` |
| u7-Decide | E7, zusätzliche Wirkung bei falscher Bedingung, Regelliste unverändert | 1 von 25 rot wegen `b` in den Wirkungen |
| e7-Decide | E7, gleiche Mutation | 1 von 10 rot wegen `d` in den Wirkungen |
| u7-RequestAction | E7, zusätzliche Wirkung bei falscher Bedingung, Regelliste unverändert | 1 von 25 rot wegen `c` in den Wirkungen |
| e7-RequestAction | E7, gleiche Mutation | 1 von 10 rot wegen `f` in den Wirkungen |
| u7-foreign | E7, zutreffende Regel des zweiten aktiven Pakets zusätzlich ausgeben | 1 von 25 rot mit `[z, a, foreign]` |
| e7-foreign | E7, gleiche Mutation | 1 von 10 rot mit `[z, a, outside]` |
| e8-p1late-p3 | E8 nennt das verdeckte Objekt bei unveränderter Kennzeichnung, P1 prüft erst nach erfüllter Bedingung, P3 lässt das Audit für `nick` aus | 3 von 10 rot in `RuntimePostgresTest` an Zeile 190, 324 und 393 |
| v5-e5-p1leak | V5 löst die Folgeaktion aus, E5 schreibt nach der Simulation, P1 gibt die Regelkennung im Fehlertext aus | 3 von 10 rot in `RuntimePostgresTest` an Zeile 194, 305 und 324 |

Die letzte Gruppe nutzt für V5 und E5 in `RuntimeDatabase` einen delegierenden Port vor der echten
Laufzeitinstanz. Er ruft im E2E-Fall bei `ASSIGN_EDITOR` den belegten Prozessport mit `wake` auf.
Das Effektjournal ist daraufhin belegt. Bei der Simulation aller Datentypen führt der Port einen
echten Objektbefehl zum Ändern des Namens aus. Die Datenbankaufnahme weicht danach ab. Der dritte
Fall belässt den Fehlercode unverändert und setzt den Text auf `refuse`. Das scheitert in der
Fehlerprüfung an `RuntimeDatabase.kt:107`. In der vorletzten Gruppe bleibt das Audit für `nick`
aus. Das erwartete Einzelereignis fehlt in der Liste, die Prüfung an Zeile 393 meldet
`NoSuchElementException`. Der Fall mit dem verborgenen Attribut prüft die Rechte erst bei erfüllter
Bedingung und liefert so für die ungleiche Vorgabe das unerlaubte Ergebnis. Die Prüfung erwartet
in beiden Fällen die Verweigerung. Der Fall zu E8 überspringt keine Altwertprüfung.

Alle elf Laufgruppen haben dieselbe Prüfsumme für die Filteränderung
`901de8fac349077f80e495ae38d700b15355882b00ce4080e5681a4515a19685`. Kein Test wurde übersprungen.
Die Kontrollläufe dauerten am 30.12.2026 nach 135,15 Sekunden Wartezeit 491,61 Sekunden. Die
Mutationen dauerten nach 0,05 Sekunden Wartezeit 1150,78 Sekunden. Der Scope war jeweils auf
4 GiB und 300 Prozent CPU begrenzt, mit zusätzlichen 3 GiB für die Dienste. Die Höchstwerte im
Scope betrugen 3.896.971.264 und 2.185.732.096 Byte. Die Protokolle stehen in
`/tmp/304-vgreen.log` und `/tmp/304-vmut.log`. Die Skripte für den Aufbau der Proben heißen
`/tmp/304-vlib.sh`, `/tmp/304-vgreen.sh` und `/tmp/304-vmut.sh`.
