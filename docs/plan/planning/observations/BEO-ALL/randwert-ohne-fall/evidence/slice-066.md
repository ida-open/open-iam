**Vorgang:** slice-066
**Fund:** Die Ränder des Zeitfensters eines Schlüssels (`validFrom`, `validUntil`, `revokedAt` gleich dem Zeitpunkt)
hatten keinen Fall; drei Mutationen blieben grün (F-4). Fälle für `validFrom` und `validUntil` stehen. `revokedAt` gleich
dem Zeitpunkt hält keiner, weil die Spezifikation die Gleichheit offen lässt (Träger `slice-108`).
