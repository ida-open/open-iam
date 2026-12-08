# Slice-173 · Eindeutige Vorbedingung der Initialisierungsprobe

- **Anker:** `slice-173` §7, Review F-2 und F-3.
- **Beobachtung:** Eine nicht kontrollierte Broker-Bindung konnte die erwartete Abweisung der Ablage verdecken.
  Die Basisfixture erhält einen Restore-Aufruf. Die Konfigurations-Fixture gibt Broker und Ablage getrennt vor.
