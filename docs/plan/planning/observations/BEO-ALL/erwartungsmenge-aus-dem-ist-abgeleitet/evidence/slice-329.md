**Vorgang:** slice-329
**Fund:** Zwei Erwartungen kamen aus dem Ist: Die Fälle zu `RoleOwnerPrincipal` prüften mit `assertNull`, dass eine
  andere Form `null` liefert statt zu werfen, und das Klassen-KDoc nannte es „die Erwartung aus dem Ist“ (F-5, V-3);
  die Spezifikation sagt dazu nichts. Die geschlossenen Mengen in `SourcePortTypesTest` standen als geordnete Liste
  der Enum-Konstanten, obwohl `SPEC-359` Nr. 10 c) keine Ordnung nennt (F-7). Geschlossen: der Fall lässt `null` und
  Wurf zu, die Mengen stehen als Mengen.
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-329-code.md) F-5, F-7;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-329-verifikation.md) V-3;
  [zweite Verifikation](../../../../../../reviews/2026-12-11-slice-329-verifikation-r2.md) (Ausgang V-3).
