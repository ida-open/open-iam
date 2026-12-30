# Nachverifikation von slice-740 am 29.12.2026

**V-1 und V-2 sind geschlossen.** Geprüft wurde der saubere Zweig `slice-740` auf Basis von main
`41cce2bb7` bis „Fallzuordnung verlinken und geprüfte Matrix samt Teststempeln nachziehen“.
Die Nacharbeit betrifft Plan, Durchstiche, Sensorbeschreibung, Matrix und Teststempel der Referenzanwendung.
Die Produktquellen sind gegenüber der Erstverifikation unverändert.

## V-1 · Fortschritt und Tresorbestand

`PseudonymRekeyDurchstichTest.position` liest den Cursor und die Versuche der einzigen Laufzeile zu
`pin` im Mandanten. M1 vergleicht bei fehlendem MAC- und bei fehlendem VAULT-Schlüssel nach jedem der
acht Versuche den Cursor, die Sicht am Port und sämtliche Zeilen beider Tresortabellen mit dem Ausgang.
Der Vergleich schließt die zweite Anlage während der Einführung ein. Bei abweichendem aktivem MAC-Schlüssel
und vollständigem Bestand bleibt auch die Zahl der Versuche unverändert.

Nach Wiederaufnahme auf B prüft `checkResumed` den leeren Cursor, dann den Abschluss an der größten der
vier Objektkennungen mit `processed = total = 4` und `unreadable = 0`. Drei Objekte tragen `pin`, zwei
davon denselben Wert. Die beiden Einträge haben zwei und eine Referenz. Siegelkennung, Suchschlüssel,
Zahl der Tabellenzeilen und Rückführung aller drei Werte über den Port stimmen.

Die sechs Gegenproben bewirken je Schlüsselzweck einen gefüllten Cursor im achten Versuch, eine zweite
Referenz allein am zweiten Eintrag oder den Sprung über das erste Objekt nach Wiederaufnahme. Die
JUnit-Ausgaben zeigen die Abweichung jeweils am Vergleich der Position, der Tabellen oder des Fortschritts
mit drei statt vier Objekten.

## V-2 · Abnahmekriterien und Teilnachweise

Plan, KDoc, Fallliste und Matrix stimmen für
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) überein.
C1 nennt die Umstellung bei konkurrierender Anlage unter c), C19 die fehlende Rückführung nach
Schlüsselverlust unter a). C8 benennt Auswahl und Eindeutigkeit. Der zweite C10-Fall nennt den gezählten
Versuch bei einem Wechsel der Siegelzeile. C11 beschränkt seinen Nachweis auf die abgewiesene Anlage
unter veralteter Kennung und die Rückführung des Bestands. Die weiteren Anlagen und Löschungen bei einem
Wechsel der Siegelzeile liegen bei slice-463, die Gleichheitsregel bei slice-636.

C9 führt `concurrentWrites` mit einem neuen Wert vor dem Lauf und mit einem weiteren bei `RUNNING` aus.
Beide Reihenfolgen mit verschiedenen aktiven MAC-Schlüsseln ergeben beim nicht eindeutigen Attribut
dasselbe Token und zwei Referenzen. Bei Eindeutigkeit gelingt eine der Anlagen, die andere meldet
`UNIQUENESS_VIOLATED`. Die Gegenprobe bei `RUNNING` scheitert an drei statt zwei Referenzen. Für die
Closure ist die Richtung im Plan zu präzisieren. Die Probe fügte eine Referenz hinzu, während §3 C9
eine verlorene Referenz nennt. Der Test verlangt exakt zwei.

## Belege und Übergabe

Die Ausgangsdateien des Patches stimmen mit den geprüften Git-Objekten überein. Bis zum Lieferstand
ändern sich im Test nur die Schreibweisen zweier Tags. Die abgeschlossene Probe im getrennten Arbeitsbaum
belegt neun grüne reguläre Fälle und sieben gezielte Fehlschläge ohne übersprungene Fälle.

Der übergebene Lauf von `make spec-abdeckung docs-check-host umzugsbilanz test contract-test integration-test gates`
endete mit Exit 0. Die Matrix meldet 4.688 Fälle mit Kennung und 0 Befunde. 626 Vertragsfälle bestanden.
Die Referenzanwendung lief auf beiden JDKs frisch. Die Hashes dieser Tests und aller fünf Integrations-
und Generatoreinheiten stimmen mit den eingecheckten Stempeln überein. `make stempel-check` nennt keine
ungültige Einheit. Mein `git diff --check` blieb ohne Befund. Ich habe die vorliegenden Laufbelege geprüft
und keine E2E-Targets ausgeführt. Die beiden regulären E2E-Läufe und §7 bleiben der Closure vorbehalten.
