**Vorgang:** slice-005
**Fund:** `make solid-check` sagt `SOLID-SUP-01` für jede Inline-Suppression zu und erkannte sie an engeren Formen:
Konsist nicht am Accessor, am Parameter eines Setters, über `typealias` und am annotierten Ausdruck (Review F-2), das
Java-Muster nicht hinter einem Blockkommentar, über zwei Zeilen und hinter `//` in einer Zeichenkette (F-3), die Prüfung
der Konfiguration nicht `active: false` am Regelsatz (F-5). Nach den Korrekturen blieben `typealias` in Backticks
(Nachschau N-1) und mehr als 200 Zeichen zwischen `@` und Name (N-2).
