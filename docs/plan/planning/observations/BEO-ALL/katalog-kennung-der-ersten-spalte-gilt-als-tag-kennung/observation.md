# Eine Katalog-Kennung der ersten Spalte ist eine Tag-Kennung

**Sub-Area:** `*`

Eine Kennung wie `PROV-E2E-019` oder `SEC-103` steht in der ersten Spalte einer Tabelle der Spezifikation (Pflichtfälle,
Prüfkatalog) und ist damit definiert; `make spec-abdeckung` liest sie als Kennung der Form nach
[ADR-0111](../../../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1. Wer sie als „nicht
definiert“ liest, lässt sie im Fallnamen und im Kommentar stehen, ohne Tag, und die Matrix führt den Pflichtfall nicht.
