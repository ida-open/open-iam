**Vorgang:** slice-346
**Fund:** Das KDoc sagte aus, dass ein Auftrag ohne Objektänderung keine neue Objektversion schreibt. Das
  Orakel las zunächst nur Aufträge und Outbox. Der Fall beobachtet jetzt auch die aktuelle Objektzeile
  und ihre Versionshistorie. Eine stumme Versionsänderung färbt die Probe rot.
**Quelle:** [Review](../../../../done/wave-011-testabdeckung/archive.zip) F-6,
  [Nachschau](../../../../done/wave-011-testabdeckung/archive.zip) F-6.
