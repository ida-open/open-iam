**Vorgang:** slice-043
**Fund:** Der Kommentar zu `laden` sagte „die Kette ist geprüft“, `laden` zählt nur (Review F-6, korrigiert in
`cf76d24`); der Kopplungs-Kommentar in `Verbindungen.kt` sagt, eine Transaktion zähle als `SONSTIGE`, wenn `FOR UPDATE`
fehlt, und der Lauf endet dann mit `NoSuchElementException` (Verifikation V-4, M3).
