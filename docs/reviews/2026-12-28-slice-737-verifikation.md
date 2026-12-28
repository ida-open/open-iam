# Verifikations-Report: slice-737 — 2026-12-28

**Rolle:** Verifier · **Modell:** Codex · **Stand:** Zweig slice-737 einschließlich Code-Review.
Bezug sind §1 bis §8 des Plans, POL-E2E-033 und die Regeln für Urheber und Prozessbefehle.
Siehe [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
[ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md).

## Plan gegen Code und Entscheidungen

Die drei Lieferpunkte sind sicherheitskritisch. Ein verlorener Urheber kann der auslösenden Person Rechte verschaffen.
Die Testklasse, MutationRightsFixture und MutationRightsModel decken die geplanten Wege ab. Die Satztabelle ordnet P3
weiter slice-296 zu. Die Grenzen von slice-296 und slice-735 passen zur DoD. Hauptcode und verteilte Komposition liegen
außerhalb des Diffs von slice-737. Sensor und Target-Zeile nennen den Fall.

| Zelle | Bestätigung im Test | Rote Gegenprobe |
|---|---|---|
| P1 | Beziehung, Audit, Endzustand und Folgeschritt für beide Personen | eigene Beziehung angelegt |
| P2 | ein Berechnungsauftrag, Rückschreiben am anderen Typ und Ausgang wie P1 | Urheber fehlt |
| P4 | wartende Instanz vor dem zweiten Ereignis und beide Urheber danach | zweiter Urheber fehlt |
| P5 | Fehlercode, Audit und unveränderte Version, danach wirksame Änderung durch die andere Person | Ausnahme bleibt aus |
| P6 | Versuche und Zurückstellungen vor der Wiederaufnahme, danach Ausgang wie P1 | Zähler (1, 0) statt (0, 1) |
| P7 | Version und Abteilung des Zwischenobjekts vor und nach dem zweiten Prozess | Urheber des Befehls fehlt |

Der Implementer ordnet die Proben dem committeten Stand vor der Integration von 644 und 645 zu. Gelesen sind
Mutationsskript und JUnit-Ausgaben der Wegwerfkopie, Grundlauf ohne Fehler und je Mutation ein Fehler im erwarteten
Fall. Die zusätzliche Prüfung von P7 nach dem zweiten Prozess kam später hinzu. Die Gegenprobe trifft bereits die
Urheberprüfung im ersten Prozess. Der vollständige Lauf am Lieferstand steht aus.

## Sensoren und Übergabe

- Alle neuen Fälle tragen ihre Tags gemäß
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
  Die Matrix liegt im Integrationscommit mit 644 und 645.
  Das Gate-Protokoll des Implementers endet mit gültigen Stempeln und 0 Befunden der Abdeckungsprüfung.
  Der Implementer meldet Exit 0 für `make gates` und `make spec-abdeckung`.
- Eigener Lauf von `make stempel-check` ohne Docker mit Exit 0. Alle Stempel sind gültig
  gemäß [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).
- Das unabhängige Code-Review liegt vor und meldet keine Befunde.

**Verdikt:** Die Fälle erfüllen den Plan im statischen Abgleich. Die Closure belegt gemäß
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) alle E2E-Targets
nacheinander auf dem Lieferstand mit Exit und Commit. Offen bleiben §6 mit der gemessenen Dauer und dem Ausgang
beider Risiken sowie §7 mit Lerneintrag und Registerausgang. Die drei Paarungen prüft die Wellen-Closure.
