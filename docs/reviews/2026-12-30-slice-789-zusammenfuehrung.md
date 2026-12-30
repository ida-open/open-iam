# Slice 789 — gemeinsamer Lieferstand am 30.12.2026

19c79cf55 auf slice-789 enthält c235a5dd5 und f0f58b843 mit den Lieferungen 795 und 636 sowie
den Ansprüchen 316 und 648. Die Nachbesserung von 789 ist im [Korrekturbericht](2026-12-30-slice-789-korrekturen.md)
  belegt.
Die Konflikte betrafen drei Sensorzeilen in harness/README.md und zwei benachbarte Zeilen in
docs/developer/spec-abdeckung.md. Die Sensorzeilen enthalten die Angaben beider Seiten.
Der Merge übernimmt die Angaben zu SPEC-123 aus c235a5dd5 und zu SPEC-124 aus f0f58b843.
Die Quelldateien waren disjunkt. git diff --check f0f58b843 war sauber.

## Repository-Prüfung

make -k test contract-test integration-test spec-abdeckung stempel-check gates startete
um 09:44:16 auf 19c79cf55. Die Hostbuchung umfasst den Scope mit 4 GiB und 300 Prozent
CPU sowie 3 GiB für Dienste. Gleichzeitig liefen 312merged2, 648e2e1 und 316u2 in eigenen
Arbeitsbäumen mit getrennten Gradle-Verzeichnissen. Log /tmp/789combined.log.

## Verifikationskorrektur V-1

Die Verifikation fand während des Laufs eine Lücke bei IOException nach SPEC-388 Nr. 1 a)
und d). Ein Abschlusslauf auf 19c79cf55 entfällt. Der Korrekturcommit fe5e403fa folgt unmittelbar
auf 19c79cf55. Die Vorschau und der Ausgang des Vergleichs fangen Exception ab. Die Prüfung
der Vorbedingungen liegt weiterhin vor diesem Ausgang. Die eigene Behandlung von Zeitgrenzen
und die Weitergabe von TransactionFailed, ScopeViolation und Error bleiben bestehen.

In open-iam-789-probe lief make test mit /tmp/789focusReview.diff. Die Negativprobe
/tmp/789vtest.diff auf 3618adf9c verwendet denselben Stand der drei betroffenen Quelldateien
wie 19c79cf55. Vor, im und nach dem ersten Regelaufruf entwich jeweils eine IOException
(/tmp/789vred.log, /tmp/789vred.xml, Exit 2). Auf fe5e403fa bestanden alle 26 Fälle ohne
Auslassungen (/tmp/789vgreen.log, /tmp/789vgreen/*.xml, Exit 0).

Einzelmutationen auf fe5e403fa liegen pro Nummer N unter /tmp/789reviewmutN.diff und
/tmp/789reviewmutN.log mit XML-Dateien unter /tmp/789redN/. Die Proben liefen im Probezweig
mit demselben Filter. Der Fall der IOException unterscheidet den Stand vor einer Auswertung
(nur Modell), während der ersten Auswertung (Regel mit leerer Trefferliste) und beim Lesen
nach erfolgreicher Auswertung (Regel mit Treffer).

- 8. Nur im Wächter auf RuntimeException eingeschränkt. Die frühe IOException entkommt.
- 9. Nur in der Vorschau auf RuntimeException eingeschränkt. Beim Regelaufruf und beim
  anschließenden Lesen fehlt der Regelstand.
- 10. TransactionFailed im Fehlerweg der Vorschau verschluckt. Der Identitätsvergleich wird rot.
- 11. Nur ScopeViolation verschluckt. Der Identitätsvergleich für diese Ausnahme wird rot.
- 12. Throwable statt Exception gefangen. Der Identitätsvergleich für AssertionError wird rot.

Jede der fünf Mutationen lieferte Exit 2. Die Wegwerfkopie ist auf fe5e403fa sauber.

## Abschluss der Gates

Der Vorlauf auf 19c79cf55 endete um 10:01:22 mit Exit 0. Der Lieferbaum ging per Fast-Forward
auf fe5e403fa. Nur die vom Vorlauf erzeugten Stempel und die Matrix lagen als lokale Änderungen vor.
Ab der ersten Speicheranfrage um 10:01:37 vergingen 151 s bis zum Start. Die erste Warteschleife
für 7 GiB wurde vor der Zuteilung durch die Buchung von 4 GiB für den Scope und 1,5 GiB für den
jeweils größten Dienst der seriellen Integrationsprüfungen ersetzt.

make -k test contract-test integration-test spec-abdeckung stempel-check gates lief auf
fe5e403fa von 10:04:08 bis 10:20:53 mit Exit 0 (/tmp/789verified2.log). Der Scope erreichte
3.423.842.304 Byte Speicherspitze bei einem Limit von 4 GiB und 300 Prozent CPU. Die gemessene
CPU-Zeit betrug 1668,03 s, die Drosselung 678,42 s. Der letzte Stand ist
6e4de2f0b85b499adf621660d0fa0d7650f3cd5d. Dieser Commit enthält ausschließlich Stempel und Matrix
der Läufe im Lieferbaum. git diff --check f0f58b843 und git status --porcelain waren leer.

- Beide JDKs grün, darunter alle sechs Fälle in PendingValueRightsTest. 37 von 53 stempelbaren
  Einheiten übernommen. 637 Vertragsfälle PASS, 0 FAIL.
- Die PostgreSQL-Integrationen für Archiv und Persistenz sowie die Keycloak-Integration liefen
  erfolgreich. Beide Generatorstempel wurden übernommen. Fünf Einheiten PASS, stempel-check grün.
- Die aktualisierte Matrix enthält 4808 Fälle mit Kennung bei 0 Befunden. Projektweit bleiben
  576 Festlegungen ohne Nachweis. solid-check und die beiden process-proof-Prüfungen ohne Befunde.
  Kein Modul unter der Abdeckungsgrenze. Gegenüber f0f58b843 enthält die Bilanz 14 zusätzliche Fälle
  und keine bilanzpflichtigen Entfälle.

## Abschlussläufe

Es gelten [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Beide Targets verwenden 6e4de2f0b85b499adf621660d0fa0d7650f3cd5d auf slice-789 mit eigener
Gradle-Ablage. Die Hostbuchung umfasst den Scope mit 3 GiB, 300 Prozent CPU und ohne Swap sowie
die Dienste. PostgreSQL hat 1 GiB und 200 Prozent, ein Archiv 0,5 GiB und 100 Prozent, Keycloak
1,5 GiB und 200 Prozent. Vier Archivplätze beim Durchstich und zwei im Keycloak-Lauf ergeben
6 GiB und 6,5 GiB Gesamtbedarf. Die Überwachung erfasst maximalen Speicherbedarf, CPU-Zeit und
Drosselung je beobachtetem Scope bzw. Dienst.

### make e2e-embedded

Start 10:21:08 MEZ nach 0,491 s Wartezeit. Beim Start liefen auf 316 und 312 ebenfalls
make e2e-embedded, bei 648 die Gates mit Integrationsstufe und im Probezweig von 316 make test.
Später liefen auch der Keycloak-Abschluss von 312, Gates von 316, Mutationen und eine
Persistenzprobe von 316 sowie weitere Prüfungen von 648. Um 10:47:43 erfasste der Beobachter
ein projektfremdes make gates im eigenen Scope des Arbeitsbaums dsp-analyser.

Der Durchstich endete um 10:51:45 nach 1837 s mit Exit 0. Die XML-Berichte weisen 450 von
450 Fällen ohne Auslassungen aus. Der Abgleich der Falllisten mit dem Abschluss von 636
(/tmp/636-combined-e2e/e636close.json) ergibt alle 449 bisherigen Fälle und genau einen
zusätzlichen Fall. ValidierungDurchstichTest prüft „das Audit nennt die Regel der Vorschau
einmal je Befehl“ in 3,031 s. Die Laufkennung ist openiam-durchstich-1599403-27340.

| Beobachtete Einheit | CPU-Zeit in s | Drosselung in s | Höchste Speicherspitze in MiB |
|---|---:|---:|---:|
| Scope | 739,46 | 3,72 | 1028,69 |
| PostgreSQL | 641,91 | 0,12 | 1024,02 |
| Archive zusammen | 579,09 | 9,43 | 97,57 |

Die Zeile für Archive summiert Zeiten und zeigt die höchste Spitze eines einzelnen Dienstes.
Messungen und Isolation stehen in /tmp/789closure-e.log, der Lauf in
/tmp/789closure/e789close.log, die Fallliste in /tmp/789closure/e789close.json.

### make keycloak-e2e-embedded

Start 10:51:55 MEZ nach 0,511 s Wartezeit.
Ende 10:55:36 nach 222 s mit Exit 0. Die XML-Berichte weisen 15 von 15 Fällen in keycloakTest
und ganzerWegTest ohne Auslassungen aus. Laufkennungen openiam-keycloak-2763013-2600 und
openiam-keycloak-2822246-18894. Parallel liefen Gates in 316 und 648, die Persistenzprobe
in der Wegwerfkopie von 316 und der Doku-Lauf von 312. Um 10:52:26 erfasste der Beobachter
das projektfremde make gates in dsp-analyser.

| Beobachtete Einheit | CPU-Zeit in s | Drosselung in s | Höchste Speicherspitze in MiB |
|---|---:|---:|---:|
| Scope | 182,52 | 6,12 | 1003,88 |
| PostgreSQL | 14,13 | 0,00 | 134,94 |
| Keycloak | 154,63 | 79,80 | 1053,46 |
| Hilfscontainer | 1,03 | 0,03 | 66,27 |
| Archive | 6,24 | 0,08 | 103,55 |

Die Zeilen summieren Zeiten je Diensttyp und zeigen die höchste Spitze eines einzelnen Dienstes.
Messungen und Isolation stehen in /tmp/789closure-k.log, der Lauf in
/tmp/789closure/k789close.log, die Fallliste in /tmp/789closure/k789close.json.

Alle drei Belege unter build/e2e/embedded/*/lauf.tsv nennen den Commit
6e4de2f0b85b499adf621660d0fa0d7650f3cd5d, sauber ja und Exit 0. Kein Speicherabbruch
und keine Zeitüberschreitung. Die E2E-Laufzeiten ergeben 2059 s zuzüglich 1,002 s
Wartezeit. Die Laufzeit überschreitet die 1200 s für T3 aus
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md). Für den Abschluss
betrifft das den bestehenden Eintrag BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger.

Alle Buchungen sind freigegeben. Der Arbeitsbaum ist sauber. git diff --check f0f58b843 HEAD
lief ohne Befund. Keine Änderung auf main und kein Push.
