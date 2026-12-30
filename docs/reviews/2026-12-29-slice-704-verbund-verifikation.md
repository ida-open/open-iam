# Verifikation der Zusammenführung von slice-704 am 29.12.2026

Der Verifier bestätigt die technischen Nachweise aus §4 für den Baum
`a148ec7d94d8c37b1c26a226642757d7b54a312d`. Die Prüfung ergänzt die
[erste Verifikation](2026-12-29-slice-704-verifikation.md) um die dort offenen gemeinsamen Pflichten.
Grundlage sind der feste Git-Stand, der Verbundbericht, das unabhängige Review und die Laufbelege.

## Abgleich mit Plan und Entscheidungen

Die drei Lieferpunkte bleiben innerhalb der Grenzen aus §1. Der Vergleich aus slice-615 erreicht die
Validierungen beider Befehlswege. Der gewöhnliche Entzug mit Prüfung bleibt von dem in slice-705 geplanten
Entzug ohne Validierung getrennt. Die vollständigen Szenarien bleiben bei slice-636.

- **Objekt und Beziehung.** Die beiden Fixtures nehmen die Formenquelle zusätzlich zum Typ mit Vorgabe
  `article` auf. `ProcessProtectionTest` setzt weiter `identity`. In `ReadValidations.ofObject` zählt eine
  Schutzlage zum Typ. Beide Handler geben die Schutzlagen an `checks.guarded`. Der Objektbefehl reicht
  die Formen der Änderung weiter. Der Relationsbefehl behält die Sperre und die Schutzlage am Quelltyp.
- **Regeln und Komposition.** Gegenüber dem eingebrachten Stand von slice-738 ändert sich im Regelprüfer
  die Zulassung einfacher geschützter Pfade bei `REJECT`. Die Auslöserprüfung bleibt erhalten. Der gemeinsam
  verwendete Auswerter bindet `policySources.evaluation` und für die Validierungen `identity?.dormancy`.
  Der Diff erhält die Prozessdeklarationen, die Bindungen für Identität und Zugriff und die Erfassung der
  Abweisungen am Aussteller. Die Hinweise in `regelpakete.md`, der Sensorindex und die Beschreibungen
  zu Unit-Tests und Durchstichen führen die Fälle gemeinsam.
- **B3 mit slice-563.** In `ProtectedValidationTest` liest der Selbstvergleich `secret`.
  Bei `UPDATE_OBJECT` für `blank` und `CREATE_RELATION` für `department` stammt U allein aus
  `StandKey.Protection`. Der Wächter weist mit `ACCESS_DENIED` ab, auch wenn die Quelle ausfällt.
  Ohne Wächter verhindert `PSEUDONYMIZATION_UNAVAILABLE` die Vorteilsprüfung. Ohne lesbare Form entscheidet
  mit P und U der eigene Vorteil (`OWN_ADVANTAGE_REJECTED`), mit P und V der Fehler `EVALUATION_ERROR`.
  Das entspricht SPEC-402 Nr. 7 f), SPEC-401 Nr. 4 d), SPEC-238 Nr. 1 e) und f) sowie
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md).
  Der Rückgriff auf O wird weiterhin am Prozesskern geprüft.

Die beiden Mutationsdiffs entfernen je eine Übergabe der Schutzlage und begrenzen den Testlauf auf
`ProtectedValidationTest`. Die XML-Auswertungen auf JDK 21 zeigen jeweils genau einen Fehlschlag unter
zwölf Fällen. Im neuen Fall erhält der Aufrufer beim erwarteten Wächterveto eine `BlfException` anstelle
der `CommandRejected`. Damit erkennt die Probe den Verlust jeder der beiden Bindungen.

## Sensorbelege

Die Auswertung der zehn ausgewählten Klassen aus `make test` bestätigt je 77 namensgleiche bestandene
Fälle auf JDK 21 und 25. Darunter sind T1/T2, R1 bis R8, C1/C2 und B1 bis B3 zusammen mit L14, W4 und W5,
den Schutzlagen und den Prüfungen für Framework-Auslöser, Prozessbeginn und Ereignistabelle.

Der Abgleich beider ursprünglicher Soll-Diffs ergibt genau die Änderungen an
`RuleChecker.attributeValueType` und am Konstruktor der Basiskomposition. Die 3955 gemeinsamen Formen
beider Ausgaben stimmen bytegleich mit der eingecheckten Sollform überein. Mit der jeweiligen Zusatzform
prüft `make process-proof-check` je JDK 3956 Formen ohne Befund.

Das gemeinsame Protokoll einschließlich `make gates` endet mit Exit 0. Es weist 626 bestandene
Vertragsfälle und keine Unterschreitung der Abdeckungsgrenzen aus. `make spec-abdeckung` meldet
4705 Fälle mit Kennung, 579 Festlegungen ohne Nachweis im Gesamtbestand und null Befunde.
Der neue Fall trägt alle drei zugehörigen Spec-Verweise. Gegenüber dem Start des Laufs änderten sich
allein Matrix und Stempel. `make stempel-check` bestätigt gültige Stempel. Ich habe ohne Docker die
fünf Hashes aus `make integration-test` mit den zugehörigen PASS-Stempeln des geprüften Baums verglichen.
Alle drei Adapter und beide Generatoren stimmen überein.

## Übergabe an den Planner

Die vorliegenden Abschlussbelege nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
nennen denselben sauberen Stand für beide aufeinanderfolgenden
Läufe mit Exit 0. Der eigenständige Vergleich der Falllisten mit slice-738 zeigt bei `make e2e-embedded`
418 bestandene Fälle. Zu den 417 erhaltenen Fällen kommt der Schlüsselwechsel in `ValidierungDurchstichTest`
mit R1, R2 (a, b), R3 (a, b) und B1. Die Fälle zu P1 und P5 sowie F2 und F8 sind enthalten.
`make keycloak-e2e-embedded` behält alle 15 bestandenen Fälle. Die Verifikation hat die vorhandenen
Laufdaten und Gegenproben ausgewertet und keine Sensoren erneut gestartet.

Kein offener Befund zur Zusammenführung. §7 übernimmt den geprüften Commit und die Ergebnisse je Target
sowie die B3-Probe mit Gegenprobe. Die Bestätigung gilt für den geprüften Stand. Für spätere Änderungen
gilt [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1.
Der Gate-Nachweis auf `main`, die Risikoausgänge, der Lerneintrag und das Register
bleiben bei der Closure. Die Wellen-Closure prüft die drei Paarungen.
