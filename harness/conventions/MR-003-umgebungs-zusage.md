# MR-003 — Umgebungs-Zusage: Soll-Herkunft und Ausführungsort

- **Datum:** 2026-11-29
- **Geltungsbereich:** `tools/harness/environment-inventory.txt`, `tools/repo/`, `d-check.mk`, `a-check.mk`,
  `.viper.sh`, `repo.mk`
- **Ersetzt-Baseline-Regel:** [`modul-14-docker-harness.md`
  §Woher das Soll kommt](../../.harness/baseline/v7.0.0/regelwerk/modul-14-docker-harness.md#woher-das-soll-kommt)
- **Adaption:** Das Soll ist eine Mischform: Für d-check wird es aus `d-check.mk` abgeleitet, für a-check steht es mit
  Version und Digest in `a-check.mk`, für die Werkzeuge der Skripte trägt es das Inventar, für Build und Tests steht es
  in `tools/repo/tool-pins.txt`. Ausführungsort ist allein der Rechner des Laufs; a-check und Testumgebungen laufen dort
  in per Digest gepinnten Images.
- **Begründung:** Die Regel verlangt, die Wahl zu deklarieren; die Baseline gibt keinen Weg vor.
- **Auflösungs-Trigger:** Ein CI-Runner oder ein zweiter Ausführungsort kommt hinzu.
