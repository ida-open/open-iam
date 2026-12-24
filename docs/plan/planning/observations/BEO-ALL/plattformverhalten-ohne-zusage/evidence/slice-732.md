**Vorgang:** slice-732
**Fund:** Der `HttpClient` legt die Verbindung einer Antwort ohne Text vor `onComplete` zurück; darauf beruht ihre
  Wiederverwendung. Das KDoc von `UnneededText` nennt die Kopplung. V-1 zeigt eine Änderung ohne Last womöglich nicht,
  die Messung ist kein Gate. Beim Wechsel eines JDK ist die Messung aus §7 zu wiederholen. Folge einer Änderung:
  zusätzliche TLS-Handshakes, kein anderes Ergebnis.
**Quelle:** §6 des Plans; [Verifikation](../../../../../../reviews/2026-12-24-slice-732-verifikation.md) „Reihenfolge
  der Plattform“.
