**Vorgang:** slice-122
**Fund:** Klasse „Aufbau nicht herstellbar“ (Pflichtfall gegen eine Lage, die die Spezifikation nicht zulässt),
  zum vierten Mal nach `slice-090`, `slice-092` und `slice-103`: In `LDAP-E2E-022` und `-023` bestanden die Konten
  `a1` und `b1`, ein `remove` lieferte `REFERENCE_NAME_IN_USE` statt `REMOVED`; Basen und Endpunkte des Aufbaus
  waren nicht gesetzt (Review F-5). Dazu Randformen von `SPEC-501` Nr. 10 a) und c) (Port, mehrere Endpunkte, Eintrag
  in einer Basis, wiederholte Übergabe) ohne Pflichtfall (Review F-6). Nach der Einarbeitung folgte das Orakel von
  `LDAP-E2E-023` nicht aus Nr. 10 b): Alle Mandanten teilten Konto-Basis und Namen der Gegenstelle, die Bindungen
  überschnitten sich auch untereinander, ein Code nach Nr. 10 hätte den Fall rot gefärbt (Verifikation V-1, HIGH).
  Neu gefasst in `846b8bbd`: je Teilfall ein eigenes Paar; ungelesen außer vom Architect.
**Quelle:**
  [Review](../../../../../../reviews/2026-12-03-slice-122.md) F-5, F-6;
  [Verifikation](../../../../../../reviews/2026-12-03-slice-122-verifikation.md) V-1.
