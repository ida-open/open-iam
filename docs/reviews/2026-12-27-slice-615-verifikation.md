# Verifikation von slice-615

**Prüfstand** `e75aa3448` auf `slice-615`, Diff gegen `736822fe9`.
Ich habe §1 bis §3 des Plans, die Zusagen der Vorgänger 614, 631 und 634, die Änderungen an den Aufrufern,
die Testkörper und die Laufbelege abgeglichen. Die Nachschau schließt F-1 und F-2.

## Entscheidung und Lieferumfang

`ProtectedEquality` folgt beim Vergleich berechneter Attribute SPEC-238 Nr. 1 a), d), e), f) und
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Nr. 1 bis 7.
Die Auswertung gibt Objekt, Attribut und gelesene Form bis zum Vergleich weiter. Sie fragt die dekorierte Sicht
erst bei zwei vorhandenen stabilen Werten. Fehlt der gemeinsame lesbare Schlüssel, erhält die Regel
`EVALUATION_ERROR`, auch beim Selbstvergleich. Ein Ausfall der Quelle ergibt
`PSEUDONYMIZATION_UNAVAILABLE`. Der Auftrag zählt den Versuch. In der Vorschau bleibt bei
`EVALUATION_ERROR` der gespeicherte Wert, der Ausfall führt zu `POLICY_UNAVAILABLE` gemäß SPEC-388 Nr. 1 d).

Der Aufruf in `RecalculationPreparation` öffnet die Sicht in der laufenden Transaktion des Mandanten.
Die Vorschau verwendet die Formen gesetzter Werte im Nachherbild und liest für unveränderte Attribute
die gespeicherten Formen. Die Basiskomposition reicht die dekorierte Quelle unabhängig vom Policy-Modell weiter.
`RuleChecker` gibt Einzelpfade im Wert von `SET_CALCULATED` frei und meldet die gelesenen Positionen dem Graphen.
Der Leitfaden für Regelpakete beschreibt Pfadgrenze, Schlüsselwechsel und beide Fehlerausgänge.

Der Umfang stimmt mit §1 und den Grenzen der Vorgänger überein. Prozessschritt, Validierung und Aufrufe mit
vorgegebenen Werten liegen bei slice-635, slice-704 und slice-304. Den Regelteil von `PSEUDO-E2E-005` trägt
slice-636. Die Matrix nennt für dieses Szenario drei Methoden zu Registrierung und Policy.
Die PostgreSQL-Proben V1 und V3 belegen zusätzlich den Auftrag am Relationspfad.

Alte und neue Form haben verschiedene Schlüsselkennungen. Nach der Rotation liegt am Ziel noch eine Form
unter dem alten Schlüssel. Der Vergleich findet sie unter derselben Kennung am Ausgangsobjekt. Der Entzug
dieses Schlüssels entfernt den Schnitt der lesbaren Kennungen. Die Objektstände tragen weiter ihre Formen.
Die Policy erhält bei der Anlage zum geschützten Wert allein den Namen. Die Wiederholung prüft das neue
Gesuch bei unveränderter Objektkennung. Das Verbot mit unbekannter Bedingung überstimmt die allgemeine
Erlaubnis. Die bedingte Erlaubnis allein erteilt kein Recht. Beim gespeicherten Objekt entscheidet in beiden
Modellen der lesbare Selbstvergleich für den Zugriff.

## Fälle und Gegenproben

Die Tabelle nennt die geprüften Aussagen der Testkörper und die Wirkung der Gegenproben.
Bei gruppierten Läufen zählt je Testmethode der erreichte Fehler. Für die Schleifen zu Typdeklaration und
Policy verlangt §2 je Teilfall eine eigene rote Probe.

| Zelle | Bestätigtes Verhalten und Eingriff |
|---|---|
| U1 und U2 | Eine Sperre der Existenzprüfung auf dem Pfad weist eine gültige Regel ab. Die Beschränkung auf identische Pfade verhindert den Vergleich des direkten Attributs mit dem Zielattribut. |
| U3 und U4 | Der Vergleich allein über den Namen gibt das gleichnamige Attribut des fremden Typs frei. Die Freigabe mehrfacher Ziele übergeht die Sperre am Attributnamen des Team-Pfads. Beide Ablehnungsproben schlagen separat fehl. |
| U5 | Die Freigabe über den Berechnungsausdruck hinaus lässt die Sperrprobe für Bedingungen und Prozessfelder scheitern. |
| V1 und V6 | Ein direkter Formvergleich verliert die Gleichheit nach Rotation. Die Abkürzung bei derselben Position übergeht die fehlende lesbare Form. |
| V2 und V3 | Ein Fehler bei fehlender gleicher Form verwirft zwei verschiedene Werte trotz gemeinsamer lesbarer Kennung. Der umgedrehte Vergleich liefert bei denselben Eingaben wahr. Die Rückgabe von falsch bei leerem Schnitt lässt die Ausnahme sowohl bei getrennten als auch bei leeren Mengen ausbleiben. |
| V4 und V5 | Eine vorzeitige Lesung erreicht die absichtlich ausfallende Quelle bei einem fehlenden Wert oder die verbotene Lesung bei einem Token. |
| V7 und V8 | Die Zweigprobe erkennt die ausgelassene Auswertung. Der Vergleich prüft die Umsetzung des Ausfalls und die Weitergabe des Speicherfehlers. |
| V9 | Die Ersetzung des Konflikts beim fehlenden Objekt durch einen Auswertungsfehler verletzt die Typprüfung. Ein zusätzliches Feld mit der beschädigten Form verletzt die exakte Menge der Logfelder. |
| S1 und S2 | Eine zweite Transaktion desselben Mandanten verletzt die Identitätsprüfung. Beide Regeln teilen eine Sicht. Bei einem Neustart der Zeitmessung mit leerem Zähler fehlt der Fehler bei 600 000 plus 400 001 ns. Genau 1 ms bleibt zulässig. |
| W1 und W2 | Der Auftrag schreibt bei lesbarem Schlüssel zwei berechnete Werte. Fehlt ein gemeinsamer Schlüssel, bleibt das Objekt unverändert. Die Behandlung des Ausfalls als Policy-Fehler unterdrückt die Zählung und verletzt die Probe bis zur Quarantäne. |
| W3 und W4 | Ein Rückgriff auf gespeicherte Formen vor der Änderung scheitert bei der Vorschau. Die Weitergabe des Ausfalls unter dem Engine-Code verletzt den erwarteten Fehler der Policy. |
| C1 bis C3 | Der Anschluss ohne Filter lässt den Auftrag trotz vernichteten Schlüssels gelingen. Eine erzwungene Quelle verhindert die reine Tokenrechnung. Ohne Ausschluss beider Policies erreicht der Start die Datenhaltung. |
| Y1 und Y2 | Die Einschränkung der Typprüfung auf Pflichtfelder lässt die Zahl durch. Die Einschränkung der Prüfung von `@Calculated` auf Pflichtfelder lässt berechneten Text durch. In beiden Fällen fehlt für beide Arten die erwartete Ausnahme bei der Registrierung. |
| P1 und P2 | Die Weitergabe des geschützten Werts in `proposed` verletzt die Leerheitsprüfung für die stabile Form. Die Beschränkung der geschützten Namen auf stabile Attribute ergibt beim Token die leere Menge statt `card`. |
| P3 | Ohne Abzug der geschützten Attribute in `ObjectCommandLedger.replay` bleiben die Erstanlagen grün. Bei der Wiederholung beider Befehle ist `proposed` befüllt. Beide Leerheitsprüfungen schlagen an. |
| P4 und P5 | Gilt die unbekannte Verbotsbedingung als falsch, gelingt die Anlage trotz Verbot. In beiden Varianten fehlt die erwartete Ausnahme. |
| P6 und P7 | Gilt die unbekannte Erlaubnisbedingung als wahr, gelingt die Anlage ohne belegte Erlaubnis. Die beiden Ablehnungsproben schlagen fehl. |

Die isolierten Methoden U1 bis U4, V1 bis V3, V6, V8 und V9 behalten die Zusicherungen der gemeinsamen
Methoden. Die vier JUnit-Berichte der Kontrollausführung auf JDK 21 und 25 nennen je 17 Regelfälle und
16 Engine-Fälle ohne Auslassungen, Fehler oder Verletzungen. In den Gegenläufen stehen die fehlende
Entscheidung und die Ungleichheit in eigenen Methoden, ebenso der Konflikt und die Logprüfung.

Die Schleifen in `PseudonymRegelDurchstichTest` und `PseudonymPolicyDurchstichTest` brechen bei der ersten
verletzten Zusicherung ab. Deshalb habe ich die zusätzlichen JUnit-Ergebnisse der getrennten Methoden geprüft.
Der ungestörte Kontrolllauf in der Wegwerfkopie erreicht alle zwölf Varianten ohne Fehler und ohne Auslassung.

Die getrennten PostgreSQL-Gegenproben zum Schlüsselwechsel und zur Entscheidung ohne gemeinsame Form
treffen in `PseudonymRegelDurchstichTest` die Zeilen 118 und 126. Der erste Fall verlangt nach dem Wechsel
weiterhin wahr. Der zweite verlangt die Wiederholung vor dem Vergleich des unveränderten Objekts.

In der Gegenprobe zu P3 bleibt der erste Befehl für beide Arten gültig. Erst nach dem Leeren des Mitschnitts
und dem zweiten Befehl schlägt die Prüfung in `verifyRequests` an. Die Kennung stimmt noch überein. Alle elf
weiteren Methoden des Kontrolllaufs bleiben bei dieser Änderung grün. Die fehlenden Ausnahmen in Y1 und Y2
betreffen jeweils beide Arten. In P4 bis P7 trifft die Gegenprobe jeweils den Aufruf zur Anlage.

## Laufbelege

Das Gate-Protokoll gehört zum gespeicherten Git-Baum von `1ebccb01d`. Der Diff zum Prüfstand enthält
allein die Nachschau. Der Lauf übernahm 53 von 53 stempelbaren Einheiten. Die Vertragsprüfung nennt
601 bestandene Fälle, der Prozessnachweis zweimal 3953 Formen ohne Befund. Die Umzugsbilanz ordnet den
abgelösten Sperrfall seiner Freigabe und den beiden verbleibenden Sperrproben zu. Die Matrixprüfung meldet
4390 gekennzeichnete Fälle und null Befunde. Die neuen Tests tragen Kennungen am jeweiligen Fall.

Die gezielten Gegenproben zur Nachschau scheitern auf beiden JDKs in der Zeitprobe und bei der
Transaktionsidentität im Auftrag und im Ausfallfall. Die korrigierten Tests laufen auf beiden JDKs grün.
Ich habe auf `e75aa3448` selbst `make stempel-check` ausgeführt. Exit 0, Selbstprobe und Stempel gültig.
Die Vorprüfung des Implementers mit `make e2e-embedded` ist für den sauberen Stand `1444e02a9` mit Exit 0
protokolliert. Seitdem änderten sich Engine-Tests, Stempel und Berichte. Die Closure fährt wegen der
Komposition beide E2E-Targets nacheinander auf dem Stand für `main`.

## Übergabe

Die drei Lieferpunkte sind bestätigt. Die Nachschau und die beiden gezielten Gegenproben schließen
die Befunde zu Sicht und Zeitbudget. Der Verifier übergibt den Stand zur Validation und zur Closure.
Offen für die Closure sind die Läufe auf dem Zielstand, die Ausgänge in §6, der Lern- und Registereintrag
und die Übernahme der Berichte. Die drei Paarungen prüft die Wellen-Closure.
