# Slice 789 — Nachbesserung vom 30.12.2026

Ausgangspunkt ist die Lieferung c2f825b95. Die Korrekturen auf slice-789 sind bb6a9e8f8 (Plan),
4be87436f (Fälle und Sensoren) und 3618adf9c (Port, Signaturen, Vorschau und Wächter).
Die Nachweise beziehen sich auf [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) und
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

## Änderungen

- F-1. PreviewRun.failed erhält die bis zum Ausfall erfassten Auswertungen auf dem Fehlerweg
  über PreviewUnavailable. Der Wächter übernimmt sie am Vorschauaufruf in die Abweisung mit
  POLICY_UNAVAILABLE. Die vier Ergebnisformen der Vorschau bleiben bestehen. Ein Zeitablauf
  behält TimedOut. Ohne begonnene Auswertung bleibt die Ausnahme unverändert. TransactionFailed,
  ScopeViolation und Error erreichen den Aufrufer auch nach der ersten Rechnung unverändert.
  PendingValueRightsTest prüft den fehlerhaften Lesezugriff nach dem Vorherbild mit falscher
  Objektkennung und mit IllegalStateException. Der Ausfall innerhalb der ersten Auswertung führt
  zum Stand der aufgerufenen Regel ohne Treffer.
- F-2. Das Modell der Neuberechnungsprobe heißt modell und steht damit vor vermerk. Die
  Prüfungen für Schreiben und Halten in RecalculationBlockJobsTest verlangen die sortierte Folge.
- F-3. Der Plankopf nennt SPEC-542 Anm. 10 Nr. 7 wie §2.

## Gegenproben

Alle Proben liefen im eigenen Arbeitsbaum open-iam-789-probe mit getrenntem Gradle-Verzeichnis.
Der Filter /tmp/789focusReview.diff schränkt make test dort auf PendingValueRightsTest und
RecalculationBlockJobsTest ein und vermeidet den Stempelschritt. Jede Änderung ist vor der
nächsten Probe rückgängig gemacht. Die Änderungen und Protokolle stehen je Nummer N unter
/tmp/789reviewmutN.diff und /tmp/789reviewmutN.log, beide XML-Ergebnisse in /tmp/789redN/.

1. Auf 4be87436f vor der Produktionskorrektur und ohne Sortierung in RecalculationRunner
   schlagen der Lesefehler nach dem Vorherbild, der erste Regelaufruf sowie Schreiben und Halten
   fehl. Im Reject fehlt stufe. Der Job liefert RETRY statt COMPLETED. Exit 2.
2. Auf 3618adf9c ohne Übernahme von failure.evaluations im Wächter und ohne dieselbe Sortierung
   scheitern dieselben drei Fälle. Exit 2.
3. Ohne Einträge am Fehler und ohne Durchreichen von TransactionFailed sind die beiden
   Auswertungsfälle und die Identitätsprüfung für TransactionFailed rot. Exit 2.
4. Eine ungekapselte IllegalStateException verliert den Regelstand. Der späte Lesefehler ist
   rot. Exit 2. Die Änderung reicht auch ScopeViolation weiter. Dafür gibt es die isolierte Probe 7.
5. Mit Throwable anstelle von RuntimeException fehlt der erwartete AssertionError. Exit 2.
6. Der Kontrolllauf mit unveränderter Produktion auf 3618adf9c besteht alle 25 Fälle. Exit 0.
7. Ohne die Sonderbehandlung für ScopeViolation allein scheitert die Identitätsprüfung mit
   erwartetem ScopeViolation und tatsächlich null. Exit 2.

Die Wegwerfkopie ist auf 3618adf9c wieder sauber.

## Lieferbaum

make port-signaturen-schreiben port-signaturen-check solid-check lief erfolgreich
(/tmp/789reviewports.log). Ab 09:24 lief make -k test contract-test integration-test
spec-abdeckung stempel-check gates auf 3618adf9c ohne Filter (/tmp/789reviewgreen.log).
Der Lauf endete um 09:42:57 mit Exit 0. c235a5dd5 enthält nur die erzeugte Matrix und die
Stempel dieses Laufs. 9 von 53 stempelbaren Einheiten wurden übernommen. Beide JDKs liefen,
626 Vertragsfälle PASS, 0 FAIL, fünf Integrationseinheiten PASS einschließlich der beiden
übernommenen Generatorstempel. Die Matrix enthält 4792 Fälle mit Kennung, 0 Befunde und
weiterhin 576 Festlegungen ohne Nachweis. stempel-check, solid-check und die beiden
process-proof-Prüfungen waren grün. Kein Modul lag unter der Abdeckungsgrenze. Gegenüber
9e1945c8b kamen 13 Fälle hinzu, keine bilanzpflichtigen Entfälle. git diff --check war sauber.
