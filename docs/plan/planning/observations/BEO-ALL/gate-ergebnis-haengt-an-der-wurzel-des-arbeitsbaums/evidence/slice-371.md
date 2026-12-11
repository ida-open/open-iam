**Vorgang:** slice-371
**Fund:** `make solid-check` übergab Detekt alle Kotlin-Pfade absolut als ein Argument; je Zeichen der Wurzel kamen
  893 Bytes hinzu. Im Arbeitsbaum von `slice-330` lag das Argument mit 131107 Bytes über `MAX_ARG_STRLEN` (131072),
  Detekt startete nicht, `make gates` endete mit Exit 2; im Hauptklon waren es 121499 Bytes. Gefunden als W-3 der
  Verifikation von `slice-330`; gezählt wird der Fund hier, mit dem Vorgang, der ihn behob, nicht ein zweites Mal
  bei der Closure von `slice-330`. Geschlossen: Übergabe per Argumentdatei, `make solid-fixtures` Teil (4) mit
  einer Eingabe über der Grenze.
**Quelle:** [Verifikation](../../../../../../reviews/2026-12-11-slice-371-verifikation.md) G3;
  Plan von slice-371 §1 (Befund).
