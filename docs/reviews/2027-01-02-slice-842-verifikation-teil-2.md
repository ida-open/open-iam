# Verifikation slice-842, Teil 2

**Datum:** 2027-01-02, 01:34 bis 01:46. **Rolle:** Verifier. **Stand:** `7cb90dd2c`, dazu der noch nicht committete
Messbericht im Arbeitsbaum. **Vorgänger:** Teil 1 auf `58ed889bb`.

## Verdikt

Kein Fehler, der den Code ändert; der laufende E2E-Lauf bleibt gültig. V-1, V-2 und V-3 sind behoben. Zwei neue
Befunde LOW betreffen Text und Beleg. Die Closure ist noch nicht möglich, die offenen Punkte stehen am Ende.

## Nachprüfung der Befunde aus Teil 1

| Befund | Ergebnis | Beleg |
|---|---|---|
| V-1 Löschen zählt nicht als Schreiben | behoben | eigene Fälle 2 bis 4 unten; S4 steht in „Nicht gezählt“ und in der Grenze |
| V-2 §1 „Kein Gate“ | behoben | §1 nimmt `make aufzeichnung-werte-check` aus |
| V-3 `verzeichnis` fehlt in Text und Selbstprobe | behoben | Skript, `harness/README.md`, `repo.mk`, Fall `verzeichnis:PROBE_SECRET`; Lauf Exit 0. Die Plantabelle in §3 nennt weiter allein `wert` (redaktionell) |
| V-4 eigene Läufe überschnitten die Messung | überholt, siehe V-6 | neue Messreihe |

## Tabelle der Dateioperationen

Die nativen Aufrufe der acht Klassen wurden mit `javap` am gepinnten JDK gelesen und gegen Tabelle und `Umbau.java`
gehalten. Jeder Aufruf mit einem Pfad hat eine Stelle oder steht mit Grund unter „nicht gezählt“; es fehlt keiner.
`FileDispatcherImpl` und `UnixFileDispatcherImpl` arbeiten allein auf offenen Dateien.

Eigene Fälle auf einer Wegwerfkopie. Die erste Testklasse handelt je nach Inhalt von `merker`, die zweite sieht nach.
„Beide“ heißt: Die zweite ist richtig betroffen.

| Nr. | Fall | Gefunden |
|---|---|---|
| 1 | Gegenproben ohne Eingriff (`exists`, `File.list`) | allein die erste |
| 2 | Kanal mit `DELETE_ON_CLOSE`, dann `exists` | beide |
| 3 | weitere JVM löscht, dann `exists` | beide |
| 4 | Ordner rekursiv über `File.delete` gelöscht, dann `File.list` | beide |
| 5 | `Files.copy` mit `REPLACE_EXISTING`, dann lesen | beide |
| 6 | `truncate` am Kanal; asynchroner Kanal | beide |
| 7 | Programm `rm` löscht, dann auflisten | beide |
| 8 | Ausgabe eines Programms in Datei umgeleitet, dann lesen | die zweite |
| 9 | Ziel durch Verweis ersetzt, dann `isSameFile` | beide |
| 10 | alles selbst angelegt, gefragt, gelöscht | allein die erste, mit `merker` |
| 11 | allein das Alter gesetzt, dann gelesen | allein die erste; als Grenze genannt |
| 12 | Programm überschreibt an Ort und Stelle eine Datei aus einmaliger Arbeit, dann lesen | **allein die erste**, siehe V-5 |

Acht eigene Mutationen gegen die neuen Zellen „Wege“ und „fragen“ sind rot, der unveränderte Stand ist grün: `fchmod`
und `unlinkat` ohne Stelle, `fehltDurchAndere` entfernt, `fremdesDazwischen` entfernt, „neu“ in der Vorschau
abgeschaltet, Größe nicht gemerkt, `VORBEREITUNG` abgeschaltet, Löschen am alten Namen beim Umbenennen entfernt.

## Merge von main

`aedcea345` und `6eecf6a21` enthalten keine Handauflösung (`git show --remerge-diff` ist leer). Der Diff gegen `main`
(`971c27a15`) ändert keine Datei aus slice-848. Nach `6eecf6a21` ändern sich allein fünf Dateien unter `stempel/`.

## Messbericht (noch nicht committet)

| Aussage | Ergebnis |
|---|---|
| A14: 322 gleiche Fälle in drei Läufen | bestätigt: Liste der Fälle je Lauf identisch, kein Fehler, kein ausgelassener |
| A5: Reihenfolge ohne Wirkung | bestätigt für alle 48 Testklassen; einzige Abweichung ist die Klassendatei des Messzusatzes |
| Mittelwerte, Anteile, Mehrkosten | aus der Tabelle nachgerechnet, stimmen |
| Slices ohne geänderte Methode | Abschnitte gegen die geänderten Quellpfade gelesen: plausibel, auch slice-776 (in `blf-model` allein neue Dateien) |
| Rest je Slice | nicht neu gerechnet; die Zahl der fehlenden Methoden je Slice ist übernommen |

Die Hauptaussage ist schmal: Ohne Stern bleiben 14 Slices, davon treffen nur zwei die Integration. Der Bericht sagt das.

## Befunde

**V-5 LOW, neu: Ein Programm als Schreiber zählt nicht immer.** Plan („Wer schrieb“) und Sensor-Beschreibung sagen zu,
dass der Inhalt zählt, wenn ein Programm als Schreiber in Frage kommt. Genannt ist allein die Ausnahme, dass die
Testklasse die Datei selbst angelegt hat. Überschreibt ein Programm, das eine Testklasse startet, eine Datei aus
einmaliger Arbeit an Ort und Stelle, gilt für die zweite Testklasse ebenfalls „wäre übernommen“ (Fall 12). Einstufung:
Ein Eingang fehlt still; heute wird nichts übersprungen. Die Quellsätze `integration` starten Programme allein in
`PersistenzTestumgebung` und `ArchiveTestumgebung`. Es genügt, die Grenze in beiden Texten zu erweitern; slice-843
entscheidet, ob sie vor der Übernahme fallen muss. Als reine Markdown-Änderung löst das keinen neuen E2E-Lauf aus.

**V-6 LOW, neu: Messung C lief nicht wie geplant.** §3 verlangt Läufe ohne weiteren schweren Lauf dieses Repositorys.
Alle drei Läufe hatten solche neben sich, `hin` ab 01:28 und `her` ganz den E2E-Lauf. Der Messbericht nennt das offen.
Unberührt sind A5, A14 und der betroffene Anteil nach Klassen; die Laufzeiten, mit denen er gewichtet ist, und die
Mehrkosten (19 bis 30 % CPU) sind es nicht. Meine Probeläufe ab 01:35 lagen ebenfalls in `her` (Ende etwa 01:40); der
Bericht sollte sie nennen. §7 muss die Abweichung führen und entscheiden: annehmen oder die Mehrkosten in Ruhe neu
messen. Die Beobachtung `dod-messung-auf-anderem-weg-erhoben` passt dazu.

**Wiederkehrende Klasse.** V-5 gehört wie V-1 zur Klasse „Eingang fehlt still“. Die verlangte vollständige Abdeckung
der Aufrufe des JDK liegt jetzt vor; offen bleibt allein, was außerhalb der JVM geschieht. Die Wahl aus Teil 1 liegt
weiter beim Menschen. Empfehlung: Rest als benannte Grenze an slice-843 geben.

## DoD

| Zeile | Stand |
|---|---|
| A Aufzeichnung, B Vorschau | erfüllt, auch auf `7cb90dd2c` |
| C Messung | inhaltlich erfüllt, Bericht nicht committet, V-6 offen |
| `make gates` | **offen auf dem Endstand**: Nachweis gilt für `6eecf6a21`, der Hash des Arbeitsbaums weicht ab |
| Mutationen rot, Meldung in §7 | 13 Mutationen der letzten Runde (dabei N-11) und die Runde zu den Dateioperationen rot gelesen; N-10 nicht an einem Ergebnis nachgelesen; **§7 ist leer** |
| `make stempel-check` | erfüllt: am Stand `7cb90dd2c` „Selbstprobe und Stempel gueltig“, keine ungültige Einheit genannt |
| E2E | **offen**: `make e2e-embedded` läuft auf `7cb90dd2c`, seriell, Grund „ohne zweite reservierte Umgebung“ (kein Freigabelauf); `make keycloak-e2e-embedded` noch nicht begonnen |
| Review und Verifikation | Review liegt im Zweig; beide Teile der Verifikation sind noch abzulegen |
| Sensor-Beschreibung, README, Bauanleitung | erfüllt, bis auf den Satz zu V-5 |
| §7 Lerneintrag, Register, Risiken | **offen** |

## Nicht geprüft

Die volle Probe lief in Teil 2 nicht selbst; gelesen ist das Protokoll des Implementers von 01:32 (`PASS`, Exit 0);
Sonde, Auswertung und Probe seines Baums sind Byte für Byte die von `7cb90dd2c`.
Eigene Läufe deckten die Zellen „Wege“ und „fragen“ ab. Kein E2E, keine Integration, kein `make gates`.
