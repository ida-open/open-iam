# Validierung von slice-635

**Rolle** Validator · **Stand** `24f6e47fc` · **Empfänger** Planner

**Bedarf.** Wer einen Prozess definiert, möchte abhängig von der Gleichheit zweier geschützter Werte einen
Befehl wählen. Ändert sich nach dem Ereignis einer der Werte, muss die Entscheidung für das Ereignis auch
beim Wiederanlauf nachvollziehbar bleiben. Wer den Prozess betreibt, braucht Schutz vor einer falschen
Entscheidung bei fehlender Vergleichsgrundlage.
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

**Ergebnis.** Der Bedarf im Prozessschritt ist erfüllt. Die lokalen JUnit-Berichte für `ProcessEqualityTest`
und `ProcessEqualityKernelTest` zeigen auf JDK 21 und 25 jeweils elf bestandene Fälle. Eine Zwischenänderung
lässt die Entscheidung zur Ereignisposition bestehen. Beim zweiten Befehl kommt je nach gespeicherten
Eingaben „gleich“ oder „anders“ an. Audit, Prozesszustand und Ausgabe enthalten im geprüften Fall weder
die Vergleichsformen noch die Schlüsselkennung. Die [Verifikation](2026-12-28-slice-635-verifikation.md)
belegt auch die Abweisung der unmittelbaren Ausgabe eines geschützten Pfadwerts.

**Betrieb.** Bei einem vorübergehenden Ausfall bleibt der Versuchszähler stehen. Nach Wiederkehr der Quelle
wirkt der Befehl einmal. Fehlt der letzte gemeinsame lesbare Schlüssel, meldet die Auswertung
`EVALUATION_ERROR`. Der Betreiber kann daraus keine fachliche Ungleichheit ableiten.

Die Validierung stützt sich auf die vorliegenden Testresultate. Die E2E-Prüfung am Merge-Stand steht zur
Closure aus.
