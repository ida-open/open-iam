# Eine Festlegung widerspricht einer Architekturregel derselben Spezifikation

**Sub-Area:** `*`

Ein Spec-Commit legt einen Weg fest (etwa einen Aufruf eines Ports aus einem Lesepfad), den eine Architekturregel
derselben Spezifikation verbietet oder keiner Komponente zuordnet; Sicht und Regel bleiben unberührt, und ohne Gate
für die Regel entscheidet erst das Review des Codes, welche der beiden Stellen gilt.
