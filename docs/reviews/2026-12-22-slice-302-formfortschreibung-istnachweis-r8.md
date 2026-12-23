# Review-Report: slice-302 — 2026-12-22

**Review-Art:** Gezielte unabhängige Bestätigung der tatsächlich gebauten additiven Form R8.

**Gegenstand:** Operatorfreigegebene konkrete Fassung `ff364d355` und tatsächlicher Stempelstand `6017afe9b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- R7-Formreview `2026-12-22-slice-302-formfortschreibung-review.md` und gezielte Entwurfsnachschau
  `2026-12-22-slice-302-formfortschreibung-nachschau-r8.md`, F-1.
- Vom Operator ausdrücklich freigegebener Entwurf R8 mit SHA-256
  `5ba6be6a699b4ee7787287a2a216ebf061da757ec4062143286d792d099647ef`, Freigabeanker in slice-302 §3.
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  SPEC-456, SPEC-460 Nr. 12, AGENTS.md §§3.6 und 4, Sensorvertrag `make process-proof-check`.
- Tatsächlich erzeugte feste Belege `/tmp/302-form-r8-actual-proof/`, Manifest-SHA-256
  `f7c8b61264bbde530df25dc0db98a212c20cf8872a9e3868ebd93d0866e90d02`. Alle 35 Manifestdateien stimmen.

## Findings der tatsächlichen Nachschau

| ID | Ausgang | Konkret geprüft |
|---|---|---|
| F-1 | geschlossen am tatsächlich gebauten und geprüften Stand | Beide JDKs erfassen die vollständige konkrete `AttributeRead`-Klassen-, Feld- und Methodenform. Der reguläre Checkerfall projiziert die drei tatsächlichen Rückgabefelder auf unabhängig erwartete Tripel. Er ist auf beiden gepinnten JDKs ausgeführt und bestanden. Die weiterhin erforderliche tatsächliche produktive Reader-/Writer-/Auditbindung sowie vollständige PG- und E2E-Abnahme gehören zum späteren Anschluss. |

## Tatsächlich beobachtete Formfortschreibung

| Beobachtung | JDK 21 | JDK 25 |
|---|---:|---:|
| Bisherige Sollform | 3521 | 3521 |
| Bytegleiche bisherige Sollformzeilen | 3506 | 3506 |
| Zusätzlich beobachtete Schlüssel | 98 | 98 |
| Geänderte vorhandene Schlüssel | 6 | 6 |
| Entfallene vorherige Schlüssel des geänderten Körpers | 9 | 9 |
| Vollständig erhaltene tatsächliche R7-Zeilen | 3594 | 3594 |
| Ausschließlich zusätzliche konkrete R8-Formzeilen | 16 | 16 |
| Tatsächliche Gesamtform | 3610 | 3610 |
| Tatsächliche Sollbefunde vor Fortschrieb | 113 | 113 |
| Wirkungsortbefunde | 0 | 0 |
| Neutrale technische Formbeispiele | 12 | 12 |
| Neutrale Ausdrucksformbeispiele | 4 | 4 |

Die 16 zusätzlichen R8-Zeilen sind vollständig die konkrete Klasse `AttributeRead`, ihre drei Feldformen
und ihre zwölf Methodenformen einschließlich Konstruktor und wirksamer Kotlin-Brücken. Die tatsächlichen
Körper weisen die Typkennung, die Attributkennung und die Pfadliste ihren jeweiligen Feldern zu. Die
korrespondierenden Getter und Komponenten liefern jeweils genau das eigene Feld. Die Kopierprojektion
führt die drei Werte über denselben Konstruktor. Auch Gleichheits-, Hash- und Anzeigeformen führen alle
drei Felder vollständig. Die tatsächlichen 16 Formzeilen und die vollständigen gelesenen Körper der Klasse
stimmen zwischen beiden JDKs bytegleich überein. Das ist die in der gezielten R8-Entwurfsnachschau geforderte
konkrete Wertprojektion im selben überprüften Formkreis.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Prüfbasis und Operatorentscheidung | Geprüft. Alle 35 Manifestdateien sind gültig; Sensor, Test und Sensorbeschreibungen stimmen bytegleich mit den freigegebenen R8-Entwurfsdateien überein. Die Planergänzung dokumentiert Freigabe und unabhängigen tatsächlichen Sollabgleich. Der Folgecommit `6017afe9b` enthält ausschließlich tatsächlich erzeugte Prüfbelege. |
| Tatsächliche Unit-Belege | Geprüft. Je JDK 14 reguläre Fachfälle, davon 5 Checkerfälle, 0 Fehler, Failures oder Skips. Der konkret vertiefte Feldtripelfall steht in beiden tatsächlichen JUnit-XMLs. Die beiden Checker-Aufgaben wurden im R8-Lauf ausgeführt und endeten PASS. Ihre beiden ausgegebenen Prüfhashes sind identisch zu den eingetragenen Stempeln in `6017afe9b`. |
| R7-Erhalt, tatsächliche R8-Form | Geprüft. Alle tatsächlichen R7-Formzeilen sind bytegleich erhalten. Beide JDKs führen genau die genannten 16 zusätzlichen Formzeilen. Die Befundlisten beider JDKs sind bytegleich. Die vollständigen Quellformen bleiben gegenüber R7 unverändert. |
| Bestehender Sollform-, Wirkungs- und Neutralvertrag | Geprüft. Alle drei festgehaltenen bisherigen Sollformdateien sind bytegleich zum freigegebenen Ausführungscommit. Die Ortsbefunddateien und alle bisherigen Neutralbefund- und Neutralformdateien stimmen je JDK zu R7 bytegleich überein. Die schon vorhandene getrennte JDK-Quellform bleibt erhalten. Der ursprüngliche Vergleich und seine vollständigen Befundkategorien gelten. |
| Weitere reguläre Belege | Laut festem Laufprotokoll 592 Vertragsfälle PASS, alle 23 Modulabdeckungen oberhalb ihrer jeweiligen Untergrenzen, SOLID 0 FAIL, Abdeckungsmatrix 3025 Fälle mit Kennung und 0 Formbefunde. Der tatsächliche Formlauf meldet das oben bezeichnete konkrete Sollformdelta. Das vollständige Gate ist am folgenden tatsächlichen Stand noch geschuldet. |
| Umfang dieses Reviews | Ausschließlich feste Lesekopie, Hash-/Manifestprüfung, unabhängiger Zeilen- und Körpervergleich, Prüfung der ausgeführten Unit-Berichte und Commitzuordnung. Keine eigene Sensor- oder Testausführung. Keine Repository-, Soll- oder Prüfpolicyänderung. |

## Konkretes bestätigtes Formdelta

Die tatsächliche Form in den beobachteten `actual.tsv`-Dateien beider JDKs ist im Rahmen der ausdrücklich erteilten
R8-Operatorfreigabe vollständig fachlich bestätigt. Sie enthält die geprüften R7-Reader-/Checker-Formen und
zusätzlich exakt die 16 tatsächlich gebauten, oben beschriebenen `AttributeRead`-Formen. Gegenüber dem bisherigen
Sollstand sind die 98 zusätzlichen, 6 geänderten und 9 entfallenen Schlüssel durch den ursprünglichen R7-Review
sowie die jetzt tatsächlich bestätigte F-1-Erweiterung erklärt. Der getrennte bisherige JDK-Quellformbeleg bleibt
unverändert erhalten. Ausschließlich dieser tatsächlich unabhängig bestätigte Formumfang trägt den freigegebenen
Sollfortschrieb. Die bestehende geschlossene Form- und Ortsprüfung, sämtliche anderen Regeln und Schwellen und
die bisherigen regulären Prüfpflichten gelten vollständig weiter.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

Die konkret freigegebene Formfortschreibung ist durch die tatsächlich beobachteten und unabhängig bestätigten
R8-Formen beider JDKs und den regulären Feldprojektionsfall fachlich gedeckt. Der vollständige anschließende
`make gates`-Lauf auf dem konkreten HEAD ist verbindlich. Die produktive Writer-/PG-/E2E-Abnahme des Slice bleibt
Gegenstand der vereinbarten Schreibübergabe und späteren Closure. Dieser unabhängige Lauf hat keine Sollform
geändert und keine zusätzlichen Freigaben erteilt.
