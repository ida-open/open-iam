**Vorgang:** slice-447
**Fund:** Im Kopf des Implementers fehlten zwei Stempel der Basis (`test-open-iam-testing-jdk25`,
  `test-blf-persistence-postgresql-jdk25`); der Commit nannte `make test`, `make gates` und `make integration-test`.
  Wo der Lauf abbrach, ist an den Dateien nicht ablesbar. Geschlossen durch einen Lauf und den Commit der Stempel
  (V-1, V-5).
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-14-slice-447-verifikation.md) V-1, V-5.
