# Verifikation von Slice 276

**Rolle** Verifier · **Datum** 2026-12-09 · **Prüfgegenstand** `4ad3d79b3f72d973802eba1b73ea6e168c75f999` und
nachgelagerte Dokumentation. Maßgeblich sind SPEC-041 d/e, SPEC-185 Anm. 2, SPEC-336 Nr. 4–5 und SPEC-441 Nr. 2.
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

## Plan und produktiver Aufruf

Die einzige Produktcodeänderung liegt in `PackageApprovals.checkLoad`. Die aufruflokale Map hält pro
historischer Versionsnummer die zuerst gelesene Liste. Der Ladepfad akzeptiert aus dem gespeicherten Beleg
positive Versionsnummern und unversionierte Altnachweise. Die Map wird nach Scope- und Pflichtrollenprüfung
angelegt. Die Auswertung baut weiterhin für jede Unterschrift ihr Tupel und verwendet die vorhandene
Schlüssel- und Principal-Auswahl. Die Prüfung bricht beim ersten Fehler ab. Bei fehlender Historie weist
sie den Beleg mit `RULE_PACKAGE_INTEGRITY_FAILED` ab. `TenantAllowlist.historical` behält Mandant,
Transaktion und `LockMode.NONE`. Format, Port, Aktivierung, d-migrate-Pin und äußere Sperrfolgen sind außerhalb
des Deltas.

Die gezielte PostgreSQL-Fixture beobachtet erfolgreiche JDBC-Historienabfragen im warmen Pfad. Der Rotlauf
`90c2ce5d5a520dc58d35fbfb6cb2687071ace3ba` hat Exit 2. Die XML-Suite enthält den einzigen Fehlschlag
unter 198 Tests. Der Fall erwartet eine Historienabfrage und beobachtet zwei. Der Kandidat prüft beide
Signaturen derselben Version separat mit je einer Fälschung, zwei unterschiedliche Versionen mit zwei Abfragen
sowie den Abbruch vor einem späteren Zugriff. Bei zwei Mandanten auf Version 1 mit unterschiedlichen Schlüsseln
weist der Ladepfad die fremde Nachweisbindung vor jeder Historienabfrage ab. Der zweifache erfolgreiche Aufruf
im selben Mandanten und in derselben Transaktion belegt die aufruflokale Abfrage. Die kontrollierte Löschung
nach dem ersten erfolgreichen Lesezugriff lässt denselben Aufruf erfolgreich enden. Der Folgeaufruf in
`READ COMMITTED` sieht die fehlende Version und weist trotz passender aktueller Schlüssel ab. Bestehende Fälle
prüfen gemischte Altnachweise sowie spätere Ersetzung, Ablauf und Widerruf.

Damit beobachtet die Fixture die vereinbarte Verringerung von zwei Historienabfragen auf eine. Die Gesamtzahl
von fünf auf vier fachliche Anweisungen im warmen Erfolgsfall folgt aus drei weiteren Leseoperationen des
Katalogpfads. Die SQL-Zählnaht erfasst ausschließlich `blf_allowlist`; die diagnostische Zeitmarke umfasst
`RULE_LOAD REFERENCE` einschließlich weiterer Lade- und Prüfarbeit.

## Fachorakel, Seed und Ladedauern

Die ursprüngliche Baseline lief auf `b6fa282d4353d38f776a435c49cbade7fc10a0f9`, der Kandidat auf
`4ad3d79b3f72d973802eba1b73ea6e168c75f999`. Beide Reihen enden mit Exit 0. Die Rohprotokolle weisen pro Stand
sechs A-Arme und einen B-Arm mit jeweils 1.000 Aufträgen, null Restbestand und null Mehrfachübernahmen aus.
Innerhalb jeder Reihe stimmen die sechs A-Digests überein. A endet mit Revision 1, Delta 0 und 2.003
Audit-Kettengliedern. B endet mit Revision 1.003, Delta 1.000 und 2.007 Kettengliedern.

Die Exportabfrage las beim ursprünglichen Kandidatenlauf die Seed-Datenbanken nach dem Laden. Für den älteren
Stand stammt der Datenbankabzug aus einer getrennten Wiederholung desselben Seed-Pfads mit vier Aufträgen.
Je Stand wurde in A ein und in B wurden drei Empfangsnachweise mit `AUTHOR=1,APPROVER=1` beobachtet. Das
ursprüngliche 1.000er-Fenster der Baseline enthält den Fach- und Zeitbeleg. Seine Empfangszeilen wurden nicht
separat abgefragt.

Je gekennzeichnetem A-Lauf wurden aus beiden Replikaten 1.000 erfolgreiche `RULE_LOAD REFERENCE`-Dauern erneut
ausgewertet. p50 mittelt die Ränge 500 und 501. p95 ist Rang 950. Die 6.000 Werte im publizierten gzip stimmen
mit den Roh-TSVs einschließlich vorkommender Wiederholungen überein. Die unabhängig ermittelte SHA-256 lautet
`d84336c782ed2b8fe8819efed0fb1b75e0e0d42b95658b045a37a8542cfb650b`.

| Messstand | A-An 1 p50 / p95 (ms) | A-An 2 p50 / p95 (ms) | A-An 3 p50 / p95 (ms) |
|---|---:|---:|---:|
| `b6fa282d` | 2,246 / 6,698 | 2,198 / 6,198 | 2,135 / 6,914 |
| `4ad3d79b` | 1,987 / 6,044 | 1,988 / 5,648 | 1,955 / 6,260 |

Die fachlichen Digests binden jeweils den eigenen Seed. Die kürzeren Ladezeiten sind eine Beobachtung dieser
Reihen mit getrennten Seeds und unterschiedlicher Rechnerlast. Die wiederholbare Einsparung ist an die gezielte
SQL-Zählprobe gebunden. [Messbericht und Rohwerte](../plan/adr/belege/0023/messbericht-slice-276.md)

## Laufnachweise und Übergabe

- Der unabhängige Code-Review prüfte `4ad3d79b`. `3d605c6d` kürzte die zu lange Beschreibung des Sensors.
  [Code-Review](2026-12-09-slice-276.md)
- Auf `4ad3d79b` liefen `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  jeweils mit Exit 0. Die gesicherten XML-Dateien enthalten 201, 13 und einen Test, jeweils ohne Fehler,
  Fehlschläge oder übersprungene Tests. Alle vier gezielten Gegenproben stehen im XML der PostgreSQL-Suite.
  Die Exitdateien und XML-Berichte liegen in `/tmp/open-iam-slice-275-smokes.MLxxTG`. Die Produkt- und
  Testquellen sind bis zum Gate-Stand bytegleich. Der eigene Leseklon ist entfernt.
- `make gates` auf `d8c55d5b28fe35ed8634803adc1ff83ba8a4637e` endete mit Exit 0. Die Dokumentsensoren,
  Architektur und SOLID meldeten null Befunde. Die Vertragsprüfung meldete 556 PASS und null FAIL.
  Die Stempelprüfung meldete 254 erwartete Ergebnisse und null Abweichungen. 38 von 44 stempelbaren
  Einheiten wurden übernommen. Rohlog `/tmp/open-iam-slice-276-integration-gates.log`.
- Der veröffentlichte Hauptstand `705c21125db8d5fb4fc210c7771842f3bb817b6e` ergänzt nach dem Gate allein
  die vier aus diesem Lauf stammenden Stempel für Katalog und Referenzanwendung auf JDK 21 und 25.

**Verdikt.** Die technische DoD und ihre Laufnachweise sind erfüllt. Die Scope-Prüfung und das erneute
Historienlesen sind in ihren tatsächlich beobachteten Grenzen bestätigt. Die im Plan geforderte
Closure-Notiz, der Lerneintrag, die Entscheidung zum Beobachtungs-Register, die Ausgänge beider Risiken und
die erneute Sichtung der drei Paarungen bei der Wellen-Closure liegen beim Planer.
