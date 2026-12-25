**Vorgang:** slice-785
**Fund:** `AuftragssperrfolgeDurchstichTest` zählte offene Transaktionen über den Anwendungsnamen der Komposition und
  damit die kurzen des Fadens `archive-delivery` mit; `make e2e-embedded` war auf `d575d60ee` rot (erwartet 0, gezählt
  1). Im roten Lauf ist der Faden erschlossen, in den Wiederholungen beobachtet. Behoben in `bf2c9ce26`: Der Fall
  erkennt eine gehaltene Transaktion an Prozess und Beginn.
**Quelle:** [Nachschau](../../../../../../reviews/2026-12-25-slice-785-nachschau.md), Antwort 1.
