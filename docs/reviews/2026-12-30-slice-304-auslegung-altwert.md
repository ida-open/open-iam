# Slice 304 · Auslegung zu F-1 am Prüfstand 9e2033898

Rolleninhaber Codex /root/architect304 · 30.12.2026 · Übergabe an Planner, Implementer und Reviewer

**F-1 trägt.** Die geltenden Zusagen entscheiden den Fall. SPEC-456 Nr. 6 a) nimmt den selbst
vorgegebenen Wert aus. Den gespeicherten Wert derselben Position kennt der Aufrufer dadurch noch
nicht. Die Vorschau darf seine Gleichheit mit dem Vorschlag weder durch die Liste noch durch
`restrictedToReadable` oder eine davon abhängige Berechtigungsabweisung verraten
([LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
SPEC-126, SPEC-456 Nr. 6 a–d, SEC-79, THR-048, [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md)
„Auswerten ohne Aussage über Verborgenes“).
Nr. 6 d) erlaubt keine solche Gleichheitsaussage. Das gilt auch für das Vorhandensein eines Werts.

- Im geschilderten Fall bestimmt der Altwert von `name`, ob ein abhängiges Objekt neu zu rechnen
  wäre. Die Simulation muss die Lesbarkeit vor diesem Vergleich prüfen, auch bevor sie anhand
  der Gleichheit weitere zu prüfende Eingaben auswählt. Bei `HIDE` oder `DENY` folgt für gleiche
  wie ungleiche Vorschläge `ACCESS_DENIED` ohne Teilergebnis, auch bei unlesbarem abhängigem
  Objekt. Für `FAILED` gelten die Fehler aus Nr. 6 b).
- Mit Leserecht am Altwert und allen erforderlichen Regeleingaben nennt die Simulation stets
  die Quelle. Bei sonst gleicher Lage und nur dieser Abhängigkeit löst ein fachlich gleicher
  gewöhnlicher Wert keine weitere Betroffenheit aus. Ein geänderter Wert führt zum abhängigen
  Objekt in der Liste, falls lesbar. Ist es allein betroffen und unlesbar, fehlt es und
  `restrictedToReadable` ist wahr. Liest eine ausgewertete Regel dieses unlesbare Objekt,
  greift dagegen Nr. 6 b). Fremde Mandanten zählen auch für das Flag nie (SPEC-300).
- Wird allein die Vorgabe ausgewertet, etwa bei `validate` oder ohne relevanten Altwertvergleich,
  verlangt Nr. 6 a) für sie kein `attribute.read`. Andere gespeicherte Eingaben bleiben prüfpflichtig.
  Für vorgegebene pseudonymisierte Werte bei Regelvergleich gelten Nr. 6 c) und SPEC-238.
  Eine genannte pseudonymisierte Position zählt nach SPEC-440 Nr. 2 d) stets als Änderung.

Die Kombination ist abgeleitet. SPEC-456 Nr. 3 b),
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).a Nr. 2, SPEC-440 Nr. 2
c–e und
SPEC-441 Nr. 4 f) (3) verlangen tatsächliche Änderungen. Pauschales Zählen jeder Vorgabe oder
Weglassen Betroffener würde die Zusage für Berechtigte verletzen
([LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
SPEC-025).
Es braucht keine neue Zusage oder Folge-ADR. Als Gegenproben eignen sich gleiche und ungleiche
Kandidaten mit und ohne Leserecht, ein nur betroffenes unlesbares Ziel und eine reine Vorgabe
ohne Abhängigkeit. Eine allein im Gleichheitsfall erfolgreiche Simulation muss den Test brechen.

Suchbegriffe in der Spezifikation waren u. a. `SPEC-456`, `SEC-79`, `affectedObjects`,
`restrictedToReadable`, `betroffene Objekte`, `changedAttributeIds` und `Wert, den der Aufruf`.
Neben den genannten Stellen betreffen die Frage SPEC-001, E2E-019 und REG-E2E-012,
in der Sicht ARC-023, bei den Entscheidungen auch [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 8
und [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md).
