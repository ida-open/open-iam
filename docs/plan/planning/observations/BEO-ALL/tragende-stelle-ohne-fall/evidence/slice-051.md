**Vorgang:** slice-051
**Fund:** `Revocations.goal` verglich nach Gleichheit, die Prüfung der Positivliste nach `sameGrant`; ein Fall dafür
fehlte (Review F-2). Der `reasonCode` des Ereignisses kam ungeprüft vom Connector (F-3). Nach dem Bau der Prüfung
blieben `SCOPE_VIOLATION` und `INSUFFICIENT_RIGHTS` aus der Menge grün (Verifikation V-4, Mutationen V16, V17; Review
F-7), danach ein Fall je Code der Menge (M28 bis M34). Offen: Der Wächter `current.state != next.state` hat keinen Fall,
die Mutation ist äquivalent (V-5).
