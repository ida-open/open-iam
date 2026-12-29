# Validierungsbeleg für Slice 704 am 29.12.2026

**Urteil des Validators für den Planner.** Die geprüfte Teilwirkung für Regelverantwortliche und Anwender der
Objekt- und Prozessbefehle erfüllt den Bedarf. Grundlage ist die positive Verifikation im Zweig `slice-704`
auf `336d1beef`. Eine persönliche Nutzerabnahme ist damit nicht belegt.

**Bedarf.** Nach
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
(Regeln und Schlüsselwechsel) soll dieselbe veröffentlichte Regel auch
über eine Beziehung prüfen können, ob zwei geschützte Werte desselben Attributs gleich sind. Wer gerade einen
Wert ändert, muss die Entscheidung über den beantragten Stand erhalten. Ein Schlüsselwechsel allein darf die
Entscheidung nicht umkehren. Kann die Anwendung den Vergleich nicht mehr durchführen, darf die Änderung
nicht wegen eines vermeintlichen Unterschieds durchgehen.

**Ergebnis.** Die Anleitung `docs/user/regelpakete.md` beschreibt die zulässigen Pfade mit höchstens einem Ziel je
Schritt und die Folgen einer Schlüsselvernichtung. Ein gemeinsamer lesbarer Schlüssel ermöglicht den Vergleich
stabiler Pseudonyme. Fehlt er, scheitert die Auswertung mit `EVALUATION_ERROR`. Ein Ausfall des Schlüsselbestands
führt zu `PSEUDONYMIZATION_UNAVAILABLE`. In beiden Fällen unterbleibt die Änderung. Rückführbare Token lassen sich
direkt vergleichen. In der geplanten Änderung zählt auch auf dem Rückweg über eine Beziehung der neu gesetzte Wert.

**Vorhandene Belege.** Der Embedded-Lauf `openiam-durchstich-862203-9156` auf dem sauberen Stand `93f6abbbc`
endete laut `lauf.tsv` mit Exit 0. Der JUnit-Bericht von `ValidierungDurchstichTest` bestätigt sechs bestandene
Fälle ohne Auslassungen, darunter den Vergleich vor und nach dem Schlüsselwechsel. Das ist der Vorab-Lauf der
Referenzanwendung mit PostgreSQL. Die JUnit-Berichte von `ProtectedValidationTest` bestätigen je elf Fälle
auf JDK 21 und 25. Die Gegenproben und der Verifikationsbericht belegen unter anderem, dass eine fehlende
Vergleichsmöglichkeit nicht als Ungleichheit behandelt wird. Die Nachschau bestätigt die Zuordnung der
Teilzusage zum Schlüsselwechsel. Der Validator hat keine neuen Läufe gestartet.

**Offen.** Am integrierten Stand fehlen noch die Probe für beide Handler mit und ohne Urheber allein aus der
Schutzlage von 563, der gemeinsame Nachweis mit 738, die Gates sowie die beiden E2E-Abschlussläufe.
Der Entzug ohne Validierung gehört zu 705. Die vollständigen Szenarien zum Schlüsselwechsel in Regeln liegen bei
636. Eine Aussage zur Laufzeit einzelner Lesezugriffe oder zur vollständigen Schlüsselumstellung folgt daraus nicht.
