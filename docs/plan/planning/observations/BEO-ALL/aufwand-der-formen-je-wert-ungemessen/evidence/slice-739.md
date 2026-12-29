**Vorgang:** slice-739
**Fund:** Jede Löschgruppe ruft `removeForms` auf und durchsucht zuerst die Formtabelle des geltenden Stands
  ohne Index auf `key_id`. Die Tests belegen die Gruppengrenze und die leere Abschlussgruppe. Die Laufzeit
  auf großem Bestand bleibt ungemessen.
**Quelle:** siehe
  [Slice-Plan](../../../../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
  §6.
