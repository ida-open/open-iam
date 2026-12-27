# Validierung von slice-615

**Rolle** Validator · **Stand** `96d101c2a` · **Empfänger** Planner

**Bedarf.** Eine Regel soll erkennen, ob eine Person und ihre Führungskraft denselben geschützten Wert
haben. Ein Schlüsselwechsel darf das Ergebnis bei unverändertem Fachwert nicht kippen. Kann der Betreiber
den Vergleich nicht mehr belegen, braucht er einen erkennbaren Fehlschlag. Die Regel darf den Klartext
weder ausgeben noch auswerten.
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).

**Ergebnis.** Der Bedarf für die Neuberechnung über eine einzelne Relation ist erfüllt.
Im PostgreSQL-Durchstich `PseudonymRegelDurchstichTest` bleibt `known` nach dem Schlüsselwechsel wahr,
obwohl sich die gespeicherten Pseudonyme unterscheiden. Entfällt der letzte gemeinsame lesbare Schlüssel,
liefert der Auftrag `RETRY`. Das gespeicherte Objekt behält seinen bisherigen Stand. Bei Anlage und
Wiederholung sieht die Policy die Namen der belegten geschützten Attribute. Die drei Fälle der Klasse
bestanden laut lokalem JUnit-Bericht. Die [Verifikation](2026-12-27-slice-615-verifikation.md)
ordnet den Lauf dem Vorprüfstand zu.

**Betrieb.** Wer das [Regelpaket](../user/regelpakete.md) schreibt, kann zwischen fehlender gemeinsamer
Vergleichsgrundlage (`EVALUATION_ERROR`) und einem Ausfall des Schlüsselbestands
(`PSEUDONYMIZATION_UNAVAILABLE`) unterscheiden. Ein vorhandener berechneter Wert kann nach einer
fehlgeschlagenen Neuberechnung veraltet sein.

Die Referenzanwendung wurde im Prozess mit einer simulierten Schlüsselvernichtung geprüft. Die Veröffentlichung
beider Regelpakete aus dem Abnahmekriterium „Boundary (Regeln)“ liegt bei slice-636. Die persönliche
Betreiberabnahme ist offen.
