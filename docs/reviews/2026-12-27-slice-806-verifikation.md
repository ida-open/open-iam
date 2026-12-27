# Verifikation von slice-806

**Prüfstand** `a9fd3ff59` mit der Auswahl aus `549714faa`.
Der Abgleich erfolgte in einer eigenen Kopie gegen §1–3 des Plans, die dort genannten Anforderungen,
SPEC-082, SPEC-300 Nr. 5, SPEC-382 Nr. 1, SPEC-385 Nr. 6 und SPEC-388 Nr. 1 und 7 a)
und die Prüfungen aus
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) und
[ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md).

## Lieferpunkte

**Auswahl.** Der Vergleich mit dem Vorgänger des Baucommits ergibt genau zwei zusätzliche Methodennamen
an `TenantModelPolicy`. Der bestehende Eintrag für `decide` bleibt erhalten.
In der Sollform bleiben alle alten Zeilen in derselben Reihenfolge mit denselben Prüfsummen.
Die vier zusätzlichen Zeilen stimmen mit den beiden unabhängig vom Diff gelesenen Ausgaben für JDK 21
und 25 überein. Die vier JVM-Körper sind zwischen den JDKs bytegleich. Die Zahl der geprüften Formen
steigt je Lauf von 3916 auf 3920 einschließlich der JDK-Zeile.

**Fachliche Prüfung.** Der Vergleich von Quelltext und JVM-Ausgaben bestätigt die vier Zeilen aus §3.

- `decideForAuthorization` bildet den Mandantenraum der Anfrage und prüft Sicht und Transaktion vor `attempt`.
- `checkScope` wirft bei abweichendem Transaktionsraum die Ausnahme für den verletzten Geltungsraum.
- Die äußere Funktion bildet die geprüfte Sicht und reicht sie in beiden Zweigen weiter.
  Bei einer Sicht mit Zeitgrenze ruft sie die Budgetfunktion der ursprünglichen Sicht mit 1000 ms auf.
- Die innere Funktion liefert die Entscheidung aus der geprüften Sicht, der Anfrage und dem Mandantenraum zurück.

Das unabhängige Review hat die vier Körper gegengelesen und meldet keinen offenen Befund.
Der Diff erfüllt die Grenzen aus §1. Er lässt die Policy selbst und die übrigen Auswahleinträge unberührt.
Die Satztabelle ordnet die Lieferpunkte und den Treffer der Auswahl den jeweiligen Proben zu.

## Gegenproben und Sensoren

Die Diffs und Protokolle des Implementers zeigen auf beiden JDKs die folgenden Ergebnisse.

| Zelle | Befund |
|---|---|
| E1 | Entfernen der Auswahl meldet alle vier fehlenden Einträge. |
| E2 und E3 | Die ungeprüfte Sicht in je einem Zweig ändert die äußere Funktion. |
| E4 und E5 | Das Entfernen jeweils einer der beiden Raumprüfungen ändert die Einstiegsmethode. |
| E6 | Der direkte Aufruf bei erhaltener Lambda ändert die äußere Funktion. |
| E7 | Nach Umbenennung und nachgezogener Sollform bleibt je JDK genau der Trefferfehler für `checkScope`. |
| E8 | Die leere Prüfung ändert den Körper von `checkScope`. |

Vor Erweiterung der Auswahl liefen E2 bis E5 und E8 grün.
Die Kontrolle zu E6 ohne Lambda traf bereits die Klassenform.
Die isolierte Mutation mit gleicher Methodenzahl lief vor der Erweiterung grün und danach rot.
Damit sind alle acht Zellen einschließlich des Befunds `PROCESS-STRUCTURE-06` aus E7 belegt.

Der Diff seit `main` umfasst allein Planungs- und Reviewdateien sowie die Auswahl und Sollform
des Prozessnachweises. Keine Datei fällt unter die geschlossene Liste in SPEC-542 Anm. 10 Nr. 7.
Die Slice-Closure hat daher keine E2E-Pflicht. Der Diff enthält keine neuen Testfälle mit Tagpflicht.

Das Protokoll des Implementers zu `make -j1 gates` auf `a9fd3ff59` belegt je JDK 3920 Formen ohne Befund.
Der Lauf endete mit Exit 0. Das darin ausgeführte `make stempel-check` bestätigt die Stempel.
Es nennt keine Integrations- oder Generator-Einheit mit ungültigem Nachweis.

## Übergabe

Beide Lieferpunkte sind erfüllt. Die Verifikation hat keinen offenen Befund.
Der Implementer übernimmt die Berichte und schließt die Notiz mit Lerneintrag,
Registerabgleich und Risikoausgängen ab. Die Prüfung der drei Paarungen folgt an der Wellen-Closure.
