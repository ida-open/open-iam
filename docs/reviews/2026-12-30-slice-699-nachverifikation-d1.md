# Nachverifikation von slice-699 zu D-1 am 2026-12-30

**Ergebnis.** D-1 ist aus Sicht der Verifikation behoben. Die drei Lieferpunkte bleiben bestätigt.
Der Stand ist zur erneuten Validierung freigegeben.

**Prüfstand.** Eigenes Archiv von `09861104318d71ce16fed75e9fb27336575ce54e`.
Gegen `0e26db9ef42b2261211810f8dd66bea7fcdfea85` ändern sich nur §4 des Plans und
`docs/user/regelpakete.md`. Der SHA-256-Wert des Diffs stimmt mit der zweiten Nachschau überein
(`ba3019928213d3c0373b15ff8b9db6d19f6ddd337c486ff8797284a240c69919`).
§4 nennt neben dem Prozessabschnitt den Absatz zu Validierungen nach der Übernahme von slice-562.
Die Abgrenzung entspricht den geänderten Stellen.

## Anleitung und Gegenfälle

Der Abgleich umfasst D-1 aus der Validierung und die Gegenfälle der ersten Nachschau. Maßgeblich
sind [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h), SPEC-401 Nr. 3 e) (3), Nr. 4 d) und k),
SPEC-123 und [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md).

- Die Anleitung bindet den Fehlversuch an eine für den Schritt maßgebliche Validierungsabweisung.
  Bei einer Abweisung wegen eigenen Vorteils auf dem aktuellen Stand kann die Prüfung des
  Ereignisstands zur Ausführung führen. In `ProcessValidationStepTest` ab Z. 101 wirkt „erlaubt“,
  das Audit nennt `OWN_ADVANTAGE_FALLBACK` und der Entzug folgt. Für den verworfenen Kandidaten
  entsteht kein Wirkungs-Audit.
- Die endgültig abgewiesene Vergabe kann vor einem späteren Entzug ohne Fehlversuch entfallen.
  Ihre Abweisung auf dem Ereignisstand bleibt im Audit. Ohne folgenden Entzug endet die endgültig
  abgewiesene Vergabe in `FAILED`. Dies stimmt mit `ProcessRejectionTest` ab Z. 138 und 163 überein.
  `CAUSES_MISSING` bleibt vom Weiterlaufen ausgenommen.
- Das Beispiel ab Z. 632 entspricht dem letzten Entzug in `ProcessRejectionTest` ab Z. 444.
  Der aktuelle Stand scheitert mit `RELATION_INVALID`, der Ereignisstand mit
  `OWN_ADVANTAGE_REJECTED`. Die Ersetzung bleibt aus, beide Abweisungen sind sichtbar und
  ein Versuch zählt wegen `RELATION_INVALID`. Die Anleitung nennt auch den Vorrang eines Ausfalls
  auf dem Ereignisstand, der keinen Versuch zählt.

Die Verweise zur Standwahl und zum Audit verbinden diese Fälle mit der Prüfung ausgelassener Arbeit
bei regulärem Ende. Die Anleitungen für Warteschlangen und Betrieb stimmen damit überein.

**Laufbeleg.** `git diff --check` blieb ohne Befund. Das Protokoll von `make docs-check-host`
nennt den geprüften Commit, null Befunde und Exit 0. Für das reine Dokumentationsdelta genügen
dieser Lauf und der Abgleich mit den bestehenden Belegen. Quellcode, Tests und Stempel sind
unverändert. Keine weiteren Builds, keine E2E-Ausführung oder Validierung in dieser Rolle.
