# Validierung von slice-787 am 30.12.2026

**Rolle** Validator · **Empfänger** Planner · **Stand** `5a043f04a` auf `main` mit den Änderungen aus
slice-787 §3 bis „JVM-Sollformen und Laufbelege für die korrigierten Vergleiche nachziehen“.

## Bedarf

Wer die Vergabe von Rollen verantwortet, muss sich darauf verlassen können, dass der Inhaber einen fälligen
Entzug durch eine spätere Änderung seiner Angaben nicht abwendet. Der Betrieb braucht eine nachvollziehbare
Entscheidung, die den geschützten Wert vertraulich behandelt und bei einem vorübergehenden Ausfall warten kann.
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h).

## Nutzprobe

In der Referenzanwendung hat der Inhaber eine aktive Rolle. Die Karte aus dem Auftrag weicht von der
Partnerkarte ab. Vor dem ersten Schritt trägt der Inhaber die passende Angabe ein. Würde allein der neue
Stand zählen, bliebe die Rolle bestehen. In `ProzessPseudonymDurchstichTest` endet die Zuweisung. Beide
Instanzen schließen ab. Im Audit stehen genau eine Vergabe und ein Ende. Im Tresor bleibt die Partnerkarte
mit drei Verweisen. Für die abweichende Karte entsteht durch den Vergleich kein Eintrag.

`ProcessOriginalPseudonymTest` zeigt auch die andere Seite des Vergleichs. Ein Wert ohne Tresoreintrag
ist vorhanden und sich selbst gleich. Zwei zulässige Unicode-Schreibweisen desselben Werts stimmen auch
über den Schlüsselwechsel hinweg überein. Fällt die Tresorsuche aus oder kommt die
Schlüsselliste zu spät oder gar nicht, bleibt die Auswahl unverändert. Der Schritt wartet mit null
gezählten Versuchen. Nach Behebung endet die Rolle einmal. Die untersuchten Ausgaben enthalten weder die
geprüften Klartexte noch die gespeicherten oder allein für den Vergleich ermittelten Formen.

## Ergebnis für den Planner

Der Bedarf ist in diesen Szenarien erfüllt. Kein neuer Befund. Grundlage sind die Nachverifikation und
die vorliegenden JUnit-Berichte aus `make test` auf JDK 21 und 25 sowie `make e2e-embedded` mit PostgreSQL.
Der Fall „die abweichende Karte des Ereignisses beendet die Rolle genau einmal“ ist im Embedded-Bericht
bestanden. Eigene Testläufe und eine Befragung von Anwendern fanden bei dieser Validierung nicht statt.
Der gemeinsame Fall R3/O6 mit slice-303 und die Abschlussläufe auf dem zusammengeführten Stand stehen aus.
