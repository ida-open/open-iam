**Vorgang:** slice-466
**Fund:** F-1. Der Herkunfts-Tag beanspruchte die Deklaration der JSON-Herkunftsspalte in der
  Messpersonenhistorie. Die Erstprobe beobachtete die Zeile über einen Textvergleich, der auch dieselbe
  Zeile in einem anderen Mapping der Tabelle findet. Die Nachschau
  in `dbeac13af` und in der offiziellen Testquelle vergleicht die geparsten Spalten unter
  `obj_blf_messperson_history.columns`. Im Ziel kommt genau `provenance` mit `type: json` hinzu.
  Der Tag belegt die neutrale Deklaration. Den Aufruf des Quelllieferanten prüft ein eigenes Orakel.
**Quelle:** [Code-Review](../../../../../../reviews/2026-12-16-slice-466-abschluss-review.md) F-1 und Nachschau.
