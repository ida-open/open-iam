# Verifikation von slice-807

**Prüfstand** `c517bbd53` auf `slice-807`, Code seit `869cd9e1e`. Der Folgecommit enthält die erzeugte Matrix und
drei Integrationsstempel. Geprüft gegen §1–3 des Slice, die dort verlinkten Anforderungen und Entscheidungen
sowie die Vorgaben zum Audit-Port und zur
Prüfoperation.

## Plan und Lieferpunkte

| Zelle | Abgleich mit Code und roten Gegenproben auf Basis von `869cd9e1e` |
|---|---|
| K1 | Die gemischte Liste scheitert vor dem Port. Die Meldung wird auf beide Kennungen geprüft. Unter der Mutation blieb die erwartete ScopeViolation aus. |
| K2 | Das letzte Glied trägt die fremde Kennung bei nachgezogenem Hash und Kopf. Der Test verlangt genau einen Kettenbruch an der Kennung des letzten Glieds. Die Mutation lieferte OK. |
| A1 | Die vierte Zeile prüft den fremden Installationswert nach einmaligem seal, die Meldung und allein lockHead. Unter der Mutation blieb die ScopeViolation aus. |
| V1 | PERS-CT-18 prüft vier Zuordnungen, einmal seal, Ausnahme und Meldung sowie Einträge und Köpfe aller drei Ketten vor und nach jedem Aufruf. Das Double fiel vor der Korrektur durch. Die A1-Mutation ergab in der PostgreSQL-Integration FAIL bei PERS-CT-18 wegen ausbleibender Ausnahme. |
| D1 | Das Double prüft die konfigurierte Installation. Ohne V1 meldete der Defekt für die fremde Installation keine Vertragsverletzung, der Defekttest erwartete PERS-CT-18 und wurde rot. |

Die Satztabelle deckt beide Lieferpunkte. Die Aufbauten übergeben ihre jeweilige Kennung, einschließlich der als
Parameter übergebenen Installation. Die bedingt geplanten Aufbauten folgen dem tatsächlichen Bedarf. Produktcode,
Leseweg aus slice-808 und Konstruktorregeln des Draft liegen außerhalb der Lieferpunkte. Die neue Prüfmethode
trägt den Tag zu SPEC-222, die weiteren Fälle erweitern vorhandene Prüfungen. Die Matrix enthält die
Zuordnung.

## Sensoren und Übergabe

Die Protokolle des Implementers zeigen den grünen Testlauf nach Korrektur des Doubles, den vollständigen
Gate-Lauf samt Matrix und die bestandenen Integrationsläufe einschließlich PostgreSQL. Das unabhängige Review
liegt ohne Befund
vor.

Auf `c517bbd53` habe ich wegen der Teständerung in der Referenzanwendung beide E2E-Targets nacheinander
ausgeführt. `make e2e-embedded` und `make keycloak-e2e-embedded` endeten jeweils mit Exit 0. Alle drei
Laufnachweise unter `build/e2e/embedded/` nennen diesen Commit, einen sauberen Baum und Exit 0. `make
stempel-check` endete mit Exit 0 und gültigen Stempeln für Integration und
Generatoren.

Der ergänzende Lauf `make e2e-report` endete mit Exit 2. Die Matrix meldet bei 63 Anforderungen 49 fehlende
Szenarionachweise, 317 Fälle ohne Szenario und zwei als unausgeführt geführte Fälle zur Auftragssperrfolge. Die
Verifikation von slice-809 nennt dieselben Befunde. Die neuen Fälle liegen auf Unit- und Vertragsstufe. Die beiden
E2E-Targets erfüllen die Pflicht aus
§2.

**Ergebnis:** Beide Lieferpunkte und alle fünf Mutationsproben sind belegt. Keine Abweichung von der Satztabelle
oder den Grenzen des Plans. Für die Closure verbleiben die Ablage beider Berichte, die Notiz mit Lerneintrag und
Laufnachweisen, der Registerabgleich und die Ausgänge der Risiken. Die Prüfung der drei Paarungen liegt bei der
Wellen-Closure.
