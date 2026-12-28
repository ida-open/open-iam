# Validierung von slice-646

**Rolle** Validator · **Stand** `425c0ac01` · **Empfänger** Planner

**Bedarf.** Wer Regeln für eine Identität formuliert, muss wissen, was ein fehlender Nachname bei einer
Änderung und bei einer Prozessentscheidung bewirkt. Entfällt eine Beziehung, darf der bisher abgeleitete Wert
keine Zugehörigkeit mehr vortäuschen. Die Nachweise für die Basiskomposition müssen diese Folgen am gespeicherten
Ergebnis zeigen. Maßgeblich sind [LH-FA-03 und LH-FA-22](../../spec/lastenheft.md) sowie
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md).

**Ergebnis.** Im eingebetteten Lauf bestanden alle vier Fälle von `FehlendeWerteDurchstichTest` und alle
fünf von `ValidierungDurchstichTest`. Die [Verifikation](2026-12-28-slice-646-verifikation.md)
belegt die für Regelautoren entscheidenden Unterschiede.

- Ohne Nachnamen scheitert die Änderung. Der Prozess kann trotzdem abschließen und schreibt „nein“.
  Mit einem ausdrücklich gewählten Ersatzwert kann der Autor beide Entscheidungen steuern.
- Nach dem Lösen der Beziehung verschwindet der abgeleitete Wert oder der festgelegte Ersatz tritt an seine Stelle.
  Auch ein fehlender Wert im ungewählten Zweig von `if` führt zum leeren Ergebnis.
- Bei einer Ablehnung erhält der Aufrufer die geordnete Liste der Gründe. Objekt und Beziehung bleiben
  geschützt. Wer eine unzulässige Validierung für den verwalteten Rollentyp einreicht, kann die betroffene
  Regel anhand der Rückmeldung finden. Das Paket hinterlässt keinen gespeicherten Stand.

**Übergabe.** Der Bedarf der Regelautoren ist für diese Fälle in der Basiskomposition erfüllt.
Das Löschen des Zielobjekts bleibt bei
[slice-460](../plan/planning/open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).
Der Vergleich mit der weiteren Komposition und die persönliche Betreiberabnahme stehen aus.
