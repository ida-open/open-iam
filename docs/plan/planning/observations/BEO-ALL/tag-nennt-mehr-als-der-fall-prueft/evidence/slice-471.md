**Vorgang:** slice-471
**Fund:** F-1. Der frühe Unit-Entwurf beanspruchte einen Versionskonflikt bei erhaltenem Geschäftsstand.
  Die Outbox-Probe las zunächst Ereigniskennung, Digest und Body. Der korrigierte Wertvergleich erfasst
  alle fachlichen Outbox-Felder einschließlich Mandantenschlüssel, Header, Trace, Ursachen und
  Bearbeitungszeitpunkt. Für Body und Sammlungen hält er Kopien der Werte fest.
**Quelle:** [Code-Review](../../../../done/wave-011-testabdeckung/archive.zip) F-1, `e0b716bb1`.
