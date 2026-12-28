# Verifikation von slice-796

Prüfstand `2e1682010` auf `slice-796` gegen `c8214404a` auf `main`.
Die [Erstprüfung](2026-12-28-slice-796.md), die [Nachschau](2026-12-28-slice-796-nachschau.md) und die
[Nachprüfung des Aufbaus](2026-12-28-slice-796-nachschau-aufbau.md) schließen zusammen F-1 bis F-3.

## Plan und Lieferstand

Die drei Zusagen aus §2 stimmen mit §1, „Benannt statt gebaut“ und der Grenze des Paketlesers überein.
Den Diff gegen main habe ich mit der Matrix und den Testkörpern abgeglichen.

1. **Abfrage.** `Basiskomposition.dependencies` führt zu `DependencyAnalysis.analyzeDependencies`.
   `RuleStands.selected` lädt aktive Stände nach Paketkennung oder einen einzelnen aktivierten Stand mit Version.
   Auch bei Cachetreffern prüft der Ladeweg den Inhalt. Die Projektion sortiert je Paket nach Regelkennung.
   `RuleChecker` hält die Lesewege der Entscheidung getrennt von denen der Ablehnung.
   Das Schreibziel stammt allein aus dem Berechnungsgraphen. Dies deckt SPEC-027 und SPEC-456 Nr. 7.
2. **Schutz und Fehler.** Form und Mandantenkontext werden vor Transaktionsbeginn geprüft. Auflösung und
   Berechtigung für `schema.read` liegen vor der Katalogauswahl in derselben Lesetransaktion.
   Das wahrt [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und SPEC-300.
   Die Integritätsabweisung führt nach dem Rollback zum Katalogaudit gemäß SPEC-041 i) und SPEC-442.
   Die Projektion benötigt weder Objektwerte noch Ausdrücke im Ergebnis.
3. **Nachweis.** Die Fallliste trägt fünf Unitfälle, den Vertragsaufbau und drei PostgreSQL-Fälle.
   `DependencyContractTest` reicht allein die Abhängigkeitsabfrage des Falls `BLR-SC-09` an die Engine durch.
   Die bedingungslose Fixture-Aktion ist als Entscheidung mit leeren Lesewegen und ohne Schreibziel dargestellt.
   Das belegt allein die leere Projektion. Die Freigabe von `REQUEST_ACTION` liegt bei slice-303.
   Die Portbindung einschließlich Initialisierungsfehler gehört zu slice-304, die Wertauswahl zu slice-797.
   Die weitere Komposition bleibt bei slice-512. Die übrigen Teile von SEC-93 und E2E-020 bleiben abgegrenzt.

## Gegenproben und Sensoren

Ich habe die XML-Berichte aus dem isolierten Probenbaum und die Änderungen in `probe.diff` mit §3 abgeglichen.
Die Unit-Probe hat 27 Fehler bei 27 Fällen. Die PostgreSQL-Probe hat 17 Fehler und drei grüne Kontrollen bei
20 Fällen. Beide Berichte weisen keine übersprungenen Fälle aus.

| Zelle | Beobachtete Unterscheidung |
|---|---|
| A1 | Fehlender früherer Stand, falsche Paketauswahl, nie aktivierte Version und vertauschte Reihenfolge fallen auf. |
| A2 | Version ohne Paket, fehlender und widersprüchlicher Kontext, zu frühe Lesung, gesperrter Mandant und Ausgabe des Markers schlagen getrennt an. |
| A3 | Verweigerung vor der Versionsauswahl, falsche Aktion, Ausfall der Policy oder Datenhaltung und Grenzüberschreitung haben eigene Fehlerproben. |
| A4 | Zusammengefasste Pfade, vertauschte Bedingungen und falsche Schreibziele schlagen an. |
| A5 | Der fremde Stand mit gleichem Paketnamen fällt im PostgreSQL-Fall auf. |
| A6 | Fehlendes, mehrfaches oder zurückgerolltes Audit, falsche Korrelation und ein Cachetreffer ohne erneute Integritätsprüfung fallen auf. |
| A7 | Zusätzliche Objektlesung und persistierte Änderung verletzen getrennte Prüfungen. |

- Das Gate-Protokoll `796-all2.log` nennt 602 bestandene Vertragsfälle und fünf gültige Integrationseinheiten.
  Der Gate-Nachweis steht auf `1ed4f8259`. Danach änderten sich ausschließlich die Teststempel der Referenzanwendung.
- `make spec-abdeckung` meldet im Lauf `796-f123.log` 4408 Fälle mit Kennung und null Befunde.
  Die Fallliste ordnet die drei Durchstiche REG-E2E-017, SEC-93 mit `schema.read` und dem Mandantenwechsel zu.
- Selbst gefahrenes `make stempel-check` auf dem Prüfstand endet mit Exit 0. Die Stempel sind gültig.

## Übergabe

**Lieferpunkte bestätigt, kein offener Verifikationsbefund.** Übergabe an die Validierung.
Die Änderung der Referenzanwendung löst gemäß SPEC-542 Anm. 10 Nr. 7 beide E2E-Läufe an der Closure aus.
Die Closure dokumentiert je Lauf Stand und Exit sowie Register, Lerneintrag und Risikoausgänge.
Die drei Paarungen prüft die Wellen-Closure.
