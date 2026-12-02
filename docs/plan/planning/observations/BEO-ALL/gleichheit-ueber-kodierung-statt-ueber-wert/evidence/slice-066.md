**Vorgang:** slice-066
**Fund:** Die Gleichheit der öffentlichen Schlüssel von Ersteller und Freigebendem prüfte die Eingabebytes der
Allowlist; ein Ed25519-Schlüssel mit NULL-Parametern ergibt denselben `PublicKey` bei anderen Bytes (F-2). Behoben: der
Vergleich geht über den Punkt der Kurve, der Fall hat zwei Kodierungen. Offen: Unterschriften werden als Zeichenkette
verglichen (Review INFO-6, Risiko in §6, Träger `wave-004-kern`).
