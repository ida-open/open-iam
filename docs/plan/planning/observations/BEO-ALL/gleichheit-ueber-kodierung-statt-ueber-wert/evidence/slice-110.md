**Vorgang:** slice-110
**Fund:** `PackageApprovals.decode` nahm Base64 ohne Auffüllzeichen und mit Restbits an; eine so kodierte, gültige
Unterschrift galt als neue Unterschrift (R-35, Review von `slice-066` INFO-6). Behoben: Nur die kanonische Form gilt,
je Abweichung ein Fall, je rot unter Mutation. Offen: der Vergleich der Unterschriften als Zeichenkette (gespiegelte
ECDSA-Unterschrift), Träger `wave-004-kern`.
**Stand:** offen
