**Vorgang:** slice-392
**Fund:** Der Umzug von „der Objektport zählt Codepunkte vor der verlustfreien Textablage“ ließ die Ablage von U+0000
  und eines Zeichens außerhalb der BMP in einem skalaren TEXT-Attribut in PostgreSQL ohne Fall; die Integration prüfte
  allein den Listenweg (Review F-2, behoben durch den Integrationsfall „skalarer Text bewahrt Nullzeichen und Zeichen
  außerhalb der BMP“, unter einer Mutation des skalaren Textwegs allein rot).
**Quelle:** [Review](../../../../../../reviews/2026-12-12-slice-392-review.md) F-2.
