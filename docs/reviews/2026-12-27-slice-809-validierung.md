# Validierung von slice-809 am 27. Dezember 2026

**Rolle** Validator · **Stand** `82a61d70e` · **Empfänger** Planner

**Urteil** Der Betreiber kann beim Prüfen der Installation verwaiste Audit-Daten erkennen und den nächsten
Untersuchungsschritt bestimmen. Die Validierung ist bestanden. Grundlage sind die dokumentierten Kommandoergebnisse
der [Verifikation](2026-12-27-slice-809-verifikation.md), die Gegenproben und die Anleitungen. Eine persönliche
Abnahme durch den Betreiber steht außerhalb dieses Belegs.

- **O1.** Auch wenn der Betreiber die fremden Kennungen vor dem Aufruf nicht kennt, erhält er Exit 1 und drei
  Befunde `TENANT_RECORD_MISSING`. Zwei lassen sich direkt über ihre Kennung verfolgen. Beim Ereignis ohne
  Kettenkopf fehlt die ungültige Kennung in Ausgabe und Log. Die [Betriebsanleitung](../user/betrieb-audit.md)
  führt zur Nachsuche mit Leserecht in den Audit-Tabellen. Ein gelöschter Mandant mit Satz löst keinen Fehlalarm aus.
  Die [Kommandoanleitung](../referenzanwendung/audit-pruefung.md) erklärt, wie eingeschränkte Zeilensicht denselben
  Befund erzeugt. Damit kann der Betreiber vor einer Manipulationsbewertung die Sicht der Prüfrolle klären.
- **O2.** Bei ungültiger Kennung im Mandantensatz erkennt der Betreiber mit Exit 2, dass die Prüfung schon
  beim Laden scheitert. Der gespeicherte Text bleibt aus der Ausgabe. Für automatisierte Auswertung erklärt die
  Kommandoanleitung den direkten Aufruf und den eigenen Fehlercode von GNU Make.

Die Gegenproben zu O1 und O2 lösten jeweils einen Fehler im
[Kommandotest](../../referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/AuditVerifierDurchstichTest.kt)
aus. Die Gegenprobe M9 zeigte, wie eine gleichzeitige Mandantenanlage bei getrennter Sicht eine reguläre Prüfung
als unausführbar erscheinen lässt. Die offene Zuordnung zum übergreifenden Szenarionachweis führt die Verifikation.
