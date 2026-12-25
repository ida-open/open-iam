**Vorgang:** slice-771
**Fund:** Ein Migrationsskript mit eigenem `COMMIT` beendete die gemeinsame Transaktion von Schema und Nachweis; die
  neuen Tabellen blieben ohne Nachweis bestehen. Die Anleitung verlangte ein Skript ohne Transaktionsanweisungen,
  geprüft war es nicht. Behoben mit einem Sicherungspunkt (`4cb18259d`).
**Quelle:** [Review](../../../../../../reviews/2026-12-25-slice-771-review.md) F-1.
