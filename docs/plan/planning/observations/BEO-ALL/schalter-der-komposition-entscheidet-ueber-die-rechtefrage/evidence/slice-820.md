**Vorgang:** slice-820
**Fund:** `modelAttributeChecks` stand in `ObjectComponent` voreingestellt auf falsch, und `Basiskomposition` setzte ihn
allein mit dem Mandantenmodell. Derselbe Schalter bestimmte die Sperren der lesenden Aufrufe. Zwei Unit-Fälle hielten
das Verhalten ohne Frage fest. Der Schalter ist entfernt, `SEC-130` prüft die Fragen mit einer eigenen Policy.
**Quelle:** [ADR-0243](../../../../../adr/0243-attributfragen-an-jede-policy.md) und Plan von slice-820 §1
