**Vorgang:** slice-082
**Fund:** Der Hook nutzt `mapfile -d` (bash ab 4.4), das Inventar nannte 4.0; `readlink` im Hash-Skript und `dirname`
in der Probe standen in keinem Inventar, `make environment-check-repo` blieb grün (Review INFO-4, Verifikation V-6).
Korrigiert: `tools/repo/environment-inventory.txt` führt bash 4.4, `readlink` und `dirname`.
