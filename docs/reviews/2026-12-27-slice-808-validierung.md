# Validierung von slice-808 am 27. Dezember 2026

**Rolle** Validator · **Stand** `bb44e9b3d` · **Empfänger** Planner

**Bedarf.** Der Betreiber muss eine verdächtige Audit-Zeile finden können, auch wenn ihm die abweichende
Installationskennung vor der Prüfung unbekannt ist. Das Lastenheft verlangt die Meldung von Manipulationen vor
der letzten Absicherung. Der hier geprüfte Zusatzfall betrifft eine eingefügte Zeile hinter dem gesicherten Stand.
[Lastenheft](../../spec/lastenheft.md) · [Betriebsanleitung](../user/betrieb-audit.md)

**Ergebnis.** Für diesen Betreiberfall ist der Bedarf belegt. Im bestandenen E1 endet der Betreiberaufruf mit
Exit 1. Die JSON-Ausgabe für die Installation enthält in `findings` den Code `CHAIN_BROKEN` und die `auditId`
der eingefügten Zeile. Der hinterlegte Fremdwert `foreign-canary` bleibt aus der Ausgabe. Mit der Ereigniskennung
kann der Betreiber die Zeile gezielt untersuchen. Die Anleitung nennt als mögliche Ursachen eine fremde
Installationskennung und eine Position von null oder darunter. Sie erklärt, dass die Zeile gespeichert bleibt und die
Prüfung sie bis zur Bereinigung erneut meldet.

**Beleggrenze.** Der Verifier hat E1 im erfolgreichen E2E-Lauf bestätigt. Die statische Auswertung stützt sich auf E1 in
`AuditVerifierDurchstichTest.kt`. Der Fall prüft einen Aufruf mit einer fremden Kennung. Eine erneute Prüfung,
die Bereinigung und eine persönliche Betreiberabnahme sind damit nicht belegt.
