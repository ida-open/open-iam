**Vorgang:** slice-114
**Fund:** Das KDoc von `Accounts` sagte, `everManaged` werde „in derselben Transaktion“ wahr, und das KDoc von
`KontoEigentumTest` ein `account` führe auf kein fremdes Objekt; der Zweig des vorhandenen `account` setzt
`everManaged` nicht, der vierte Fall der Klasse belegt das Gegenteil (Review F-1). Dazu ein Assertion-Text im
Konjunktiv („ein apply könnte ihn nicht senden“, Verifikation I-4, vom Verifier nicht als Verstoß gezählt,
berichtigt). Beide im Indikativ über den Zustand.
