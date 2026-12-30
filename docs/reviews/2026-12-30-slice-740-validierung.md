# Validierung von slice-740 am 30.12.2026

**Rolle** Validator · **Empfänger** Planner · **Grundlage** Nachverifikation zu V-1 und V-2

Der Betrieb muss einen Schlüssel wechseln können, während Anwendungen weiter mit Pseudonymen arbeiten.
Vor der Vernichtung des alten Schlüssels muss er erkennen, welche Daten anschließend noch rückführbar sind.
Die Revision braucht die Zahl der geöffneten Objekte ohne deren Werte.
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) und
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

## Nutzprobe

- **Gleichzeitige Anlagen.** In `PseudonymRekeyDurchstichTest` verwenden zwei Instanzen verschiedene
  aktive MAC-Schlüssel. Vor der Umstellung und während `RUNNING` ergeben zwei Anlagen desselben neuen
  Werts ein gemeinsames Token mit zwei Referenzen. Bei geforderter Eindeutigkeit gelingt eine Anlage,
  die andere meldet `UNIQUENESS_VIOLATED`. Die Suche nach dem bereits bekannten Wert findet nach der
  Umstellung alle drei zugehörigen Objekte.
- **Störung.** Fehlt der neue MAC- oder Tresorschlüssel, bleibt der Bestand bis zur Quarantäne unverändert.
  Nach Wiederaufnahme auf der zweiten Instanz erreicht der Lauf alle vier Objekte. Für die drei mit Wert
  gelingt die Rückführung. `RekeyProgressTest` zeigt, warum der Betrieb Fortschritt und Audit getrennt
  liest. Bei sechs erreichten Objekten und einem verlorenen Wert ergeben die beiden Migrationsereignisse
  vor und nach Wiederaufnahme zusammen fünf geöffnete Objekte.
- **Vernichtung.** Bei zwei Attributen zeigt die Laufansicht einen offenen Wechsel an, solange für
  `pin` noch Quarantäne besteht. Frühere abgeschlossene Läufe tragen die alte Siegelkennung. Nach der
  Wiederaufnahme, einem weiteren Wechsel und der Vernichtung beider früheren Schlüssel liefern die
  freigegebenen Rückführungen für `phone` und `pin` weiterhin den ursprünglichen Wert.
- **Ältere Sicherung.** Nach einem Restore mit bereits vernichtetem Schlüssel sieht der Betrieb für
  `pin` trotz `COMPLETED` zwei unlesbare Objekte. Ihre Rückführung meldet `REIDENTIFICATION_NOT_POSSIBLE`.
  Der neue Wert bleibt rückführbar. Die
  [Betriebsanleitung](../user/pseudonymisierung.md#einen-schlüssel-wechseln-oder-vernichten)
  berücksichtigt die Sicherungen bei der Entscheidung über den Tresorschlüssel und erklärt, wann die
  Vernichtung des alten MAC-Schlüssels auch die Eindeutigkeit gegenüber einem verlorenen Wert aufhebt.

## Ergebnis für den Planner

Der Bedarf für die geprüften Abläufe ist erfüllt. Die Entscheidung zur Vernichtung liegt beim Betreiber.
Sie setzt den Vergleich der Siegelkennungen und Laufstände je Attribut sowie die Prüfung der Sicherungen voraus.

Geprüft wurden Anleitung, Testfälle, vorhandene JUnit-Berichte und die Nachverifikation. Keine eigenen
Testläufe. Die beiden regulären E2E-Abschlussläufe stehen aus. Die vollständige Folge der Rückführungen
über 501 Objekte liegt bei slice-795, die Gleichheitsregel bei slice-636 und weitere konkurrierende
Anlagen und Löschungen beim Wechsel des Siegelschlüssels bei slice-463.
