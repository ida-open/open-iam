**Vorgang:** slice-056
**Fund:** Die Größengrenze `MAX_BYTES` der Datei hatte keinen Fall am Rand und keinen für das begrenzte Lesen:
  `MAX_BYTES + 100` blieb grün, `readAllBytes` nach der Größenprüfung ebenso (Review F-9). Fälle für genau
  `MAX_BYTES`, ein Byte mehr und `/dev/zero` stehen; F9a rot, F9b rot allein als Absturz des Test-Executors
  (Verifikation V-7), hingenommen.
