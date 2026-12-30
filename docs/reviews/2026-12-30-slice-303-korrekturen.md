# Nacharbeit zum Review von slice-303

Der geprüfte Ausgangsstand war `80fc140ca`, die Korrekturen stehen in `d83edd552` und `7dfb815ab` auf dem Lieferzweig
`slice-303`. Die Änderungen betreffen zwei Unit-Tests, den KDoc des Durchstichs, beide Anleitungen, den Sensor
und den Slice-Plan. Die Laufzeit und der ausführbare Teil des Durchstichs bleiben gleich.

## Befunde aus /tmp/303-review.md

- **F-1** Der Prozessfall „eine angeforderte Aktion bestimmt den Zweig und steht mit den Pruefungen des
  Befehls im Audit“ trägt neben REG-E2E-013 auch `@spec`
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ohne
  Kriterium. Der Zusatz grenzt den
  Fall auf den Erhalt des früheren Stands im Audit ein. Die Veröffentlichung erfolgt nach abgeschlossener
  Auswertung. Ein Versionswechsel während der Auswertung liegt gemäß Plan §3 außerhalb von D4.
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 c) und d) trennt das
  optionale Kriterium vom Freitext. Der Zwischenstand `402fbb6b9`
  ließ den offenen Grenzfall aus „Ohne Nachweis“ fallen. Die Nacharbeit `7dfb815ab` behebt das.
- **F-2** Derselbe KDoc bezieht sich bei SPEC-123 „Ausgewertete Regeln“ auf a) und b) und den ausgeführten
  Befehl. Die Negativzweige enden ohne Befehl. Abweisungen halten die Unit-Fälle von D2.
- **F-3** `docs/user/betrieb-audit.md` nennt die Entscheidung der für den Befehl maßgeblichen Auswertung
  und die Grenze der Ansicht nach SPEC-491 Nr. 2. `docs/user/regelpakete.md` erläutert die neue Kennung
  nach erneuter Auswertung und die ausbleibende Übernahme in die Instanz bei Abweisung. Das gilt auch
  für D2 nach SPEC-401 Nr. 3 a) und e) (1).
- **F-4** D3 trennt die Bildung des Kontexts und die erneute Wahl. `ProcessCommandStepTest` prüft
  `commandContext` an seinem Eingang mit vorgegebenem positivem Wegresultat ohne Kennung unter
  `ObjectChanged.v2`, einer attributabhängigen Regel und einem Zweig zum Entzug. Er verlangt eine
  fehlende Kennung am Kontext und am Eintrag sowie eine leere Trefferliste. Der Fall prüft allein diese
  Abbildung. `ProcessUndeterminedAttributeTest` V2 geht über den regulären Kandidatenweg. Bei
  unbestimmtem k auf N und bekanntem k auf O hält der fällige Regelschritt die Entscheidung von O fest.
  Der folgende Entzug wertet neu aus. Der Handler muss im Kontext und im einzigen Eintrag die neue
  Entscheidung des Ereignisstands erhalten, ohne Treffer. Verglichen werden die Kennungen von O,
  Instanz, Kontext und Eintrag. Der Plan grenzt die Erzeugung eines Resultats im Zweifel ab.
  Der allgemeine Entzug bei offener Position auf O liegt bei slice-648. Die Kombination mit unbestimmtem
  N am Regelschritt, der Entzug danach und die neue Wahl liegen nach SPEC-401 Nr. 4 a) (7) bei slice-790 Z11.

## Prüfungen des Zwischenstands

- `make -k test contract-test integration-test spec-abdeckung gates` auf `d83edd552` endete mit Exit 0.
  Die Prozessfälle liefen auf JDK 21 und 25. Die Vertragsprüfung ergab 626 PASS, die Integration fünf
  übernommene PASS. Die Matrix enthält 4719 gekennzeichnete Fälle, 578 Festlegungen ohne Nachweis im
  Gesamtbestand und null Befunde. Die Fallliste `build/spec-abdeckung/faelle.tsv` enthält am Prozessfall
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  Boundary samt Teilbeleg, REG-E2E-013, SPEC-123 a) und b), SPEC-461 sowie SPEC-462.
  `process-proof` prüfte 3955 Formen ohne Befund. Die Umzugsbilanz gegen die Basis auf main ist grün.
  Protokoll `/tmp/303-review1.log`. Der Folgecommit `402fbb6b9` enthält nur die generierte Matrix
  und neun vom Lauf geschriebene Stempeldateien.
- Zwei fokussierte `make test` im isolierten Wegwerfklon von `d83edd552` mit eigener Werkzeugbindung
  und eigenem Cache liefen unter JDK 21 auf beide Klassen begrenzt. Es zählen die JUnit-Fehler, keine
  Stempel der Kopie. Beide Läufe endeten wie erwartet mit Exit 2. Buchung, Speichergrenze und Zeitgrenze
  gelten für alle Läufe. Der Lieferzweig enthält weder Mutationen noch Eingrenzung.
  - Im ersten Lauf stand in `commandContext` nur die Trefferprüfung ohne Prüfung auf die Kennung.
    `ProcessCommandStepTest` scheiterte an Zeile 208 mit `matchedRuleIds=[test]` statt leer. Daneben
    übergab der Kandidatenweg `current.results` anstelle von `chosen.results`.
    `ProcessUndeterminedAttributeTest` V2 scheiterte an Zeile 225 mit der falschen Kennung im Kontext.
    Genau zwei der 30 Fälle scheiterten. Protokoll `/tmp/303-reviewred.log` mit XML-Belegen
    `/tmp/303-reviewred-Context.xml` und `/tmp/303-reviewred-Choice.xml`.
  - Im zweiten Lauf war nur die Bildung von `evaluations` aus `instance.results` statt den gewählten
    Ergebnissen geändert. Die Kennung am Kontext blieb richtig. Als einziger der 30 Fälle scheiterte V2
    an Zeile 226 mit der alten Kennung im Eintrag. Belege `/tmp/303-reviewentries.log` und
    `/tmp/303-reviewentries-Choice.xml`.
- Die Änderung am Durchstich betrifft allein den KDoc. Der letzte vollständige Vorablauf von
  `make e2e-embedded` bleibt der grüne Lauf mit 419 Fällen auf `675036e42` aus dem ersten Handoff.
  Der integrierte Abschlusslauf, der gemeinsame Fall R3/O6 und die unabhängigen Rollen bleiben separat.
- `make gates` separat auf dem Zwischenstand `402fbb6b937eb4a586926ab042c417ea008bc199` endete
  mit Exit 0. Der Arbeitsbaum ist sauber. Protokoll `/tmp/303-reviewhead.log`.

## Nacharbeit zu F-1 in der laufenden Nachschau

- `7dfb815ab` grenzt in §3 des Slice-Plans und im KDoc den Nachweis ein. Der Fall liest das frühere
  Ereignis nach Veröffentlichung der nächsten Version. Keines der drei Grenzkriterien ist damit belegt.
  Der Erzeuger zählt das Kriterium unabhängig vom Freitext, wie in
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 c) und d) beschrieben.
- `make spec-abdeckung` lief mit Exit 0. Die Referenzanwendung wurde auf JDK 21 und 25 erneut geprüft.
  Die Fallliste `build/spec-abdeckung/faelle.tsv` führt zum Fall
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ohne
  Kriterium (Spalte 7
  enthält `-`) mit dem Freitext „Früherer Stand im Audit bei Paketwechsel nach abgeschlossener Auswertung“.
  Die Matrix in `docs/developer/spec-abdeckung.md` zeigt einen E2E-Fall ohne Kriterium für
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) und
  führt Boundary, Happy und Negative weiterhin unter „Ohne Nachweis“. Gesamtbestand 4719 gekennzeichnete
  Fälle, 579 Festlegungen ohne Nachweis, null Befunde. Protokoll `/tmp/303-f1list.log`.
- `98c9b9570` übernimmt nur die Matrix und die drei vom Lauf geschriebenen Dateien der Referenzanwendung.
  Die korrigierte Zuordnung, der Commit und die Fallliste wurden der unabhängigen Nachschau gemeldet.
- `make gates` separat auf `98c9b9570` endete mit Exit 0. Protokoll `/tmp/303-f1head.log`.
