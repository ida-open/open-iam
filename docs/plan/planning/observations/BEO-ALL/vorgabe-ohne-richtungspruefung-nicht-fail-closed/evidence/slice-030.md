**Vorgang:** slice-030
**Fund:** Die Vorgabe "ohne Mandanten gilt der Wert der Installation" war nicht fail-closed: Eine verschärfende
  Abweichung des Ausstellers (4096 Bit gegen 3000) entfiele, ein Token mit 3072 Bit wäre angenommen. Der Implementer
    fand
  es; festgelegt ist der größere Wert aus beiden (`b581acda`), Fälle `SEC-111` (e) und (g).
**Quelle:** [Verifikation slice-030](../../../../../../reviews/2026-12-03-slice-030-verifikation.md) Rechnungen und
  Zweitlesen `b581acda`.
