# Nachverifikation zu slice-273 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-273`, integrierter Prüfstand `1515e9226059bec11590697c31be5afe36a69c35`.
`62102917` ergänzt die beiden PostgreSQL-Prüfungen. Ihr Produktionspfad entspricht
`0fb17aef`. Bis zum integrierten Nachweisstand ändern sich die Referenz-Testbindung und die
beiden Durchstichtests, Plan, Dokumentation, Spezifikation zu Dezimallisten und beobachtete Prüfstempel.

**Skill:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen aus `slice-273` auf dem Prüfstand.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  SPEC-123, SPEC-207, SPEC-222, SPEC-314, SPEC-352, SPEC-441, SPEC-458 und SPEC-482.
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- [Erstverifikation](2026-12-09-slice-273-verifikation.md), R4-Code-Review und W003-Speicherbeleg aus
  `slice-265`. Baseline `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.

## Nachschau zur Definition of Done

| ID | Ergebnis | Beobachtung |
|---|---|---|
| V-1 | bestätigt | Die unveränderte TSV-Ressource umfasst je Ed25519 und ECDSA-P-256-DER einen festen öffentlichen Schlüssel und eine Signatur für Mandant und Installation, je mit und ohne Gap. Das PostgreSQL-Orakel besteht für alle acht Kombinationen. Beide Store-Lesepfade vergleichen das komplette Objekt. Im Verifier führt eine zusätzliche Nanosekunde bei jeder Kombination zusätzlich zu `CHECKPOINT_SIGNATURE_INVALID`. |
| V-2 | bestätigt | Ein separater Betreiberprozess prüft den Mandanten und die Installation gegen PostgreSQL und die geladene Schlüsseldatei. Zwei gültige Prüfpunkte liegen 24 Stunden plus eine Nanosekunde auseinander. Der Prozess liefert Exit 0, genau einen `CHECKPOINT_OVERDUE` mit Schwere `NOTICE`, die erwartete Sequenz und beide Fenstergrenzen. Die Installation meldet OK. |

Die allgemeine Prüfung der Audit-Ketten umfasst weiterhin beide Operationen und deren
W003-Kompatibilitätsfälle, auch den archivierten Governance-Satz mit Siegel `c896e471…`.
Der produktive PostgreSQL-Lauf bestätigt erneut AVR-SC-01–03, die schreibfreie Snapshot-Sicht,
die getrennte Meldung beschädigter Zeilen und SQL-Ausfälle sowie getrennte Scope-Schlüssel und
die Prozessstatus 0, 1 und 2. Die Code-Differenz enthält keine Änderung dieser Produktionspfade.

## Laufbelege

- Der PostgreSQL-Durchstich für `1515e922` liefert Exit 0 und 224 bestandene Fälle, ohne Fehler,
  Fehlschläge oder Auslassung. `AuditCheckpointPostgresSignaturesTest` führt den Fall mit allen
  acht Kombinationen aus. `AuditVerifierDurchstichTest` ist mit zwölf Fällen grün, darunter
  „Operator-JVM meldet allein die Prüfpunktverspätung mit Fenster und Exit 0“.
- Die frühere Snapshot-Rotprobe zu `34d168d1b` bleibt nachvollziehbar. Der Austausch von
  `REPEATABLE READ` gegen `READ COMMITTED` brachte den gleichzeitig angefügten Kopf
  statt des zum Lesebild gehörenden Schlusskopfs hervor. Das produktive Snapshot-Orakel
  ist auf dem R4-Kandidaten grün.
- `make durchstich-keycloak` belegt 13 und `make durchstich-ganzer-weg` einen bestandenen
  Fall auf demselben Prüfstand. Beide Läufe liefern Exit 0. Die Rohberichte enthalten keine
  Fehlschläge, Fehler oder Auslassungen.
- `make gates` liefert auf `1515e922` Exit 0, 556 bestandene Vertragsfälle und null
  SOLID-Befunde. Der HEAD-Beleg stimmt mit dem Prüfstand überein. Das Gate aktualisiert
  ausschließlich die beiden beim Lauf neu erzeugten Prüfstempel der Referenzanwendung
  für JDK 21 und 25. Die Stempelprüfung meldet gültige Stempel.

## Verdikt

Beide offenen Belege V-1 und V-2 sind erbracht. Die technische Definition of Done für
`slice-273` ist bestätigt. Der PostgreSQL-Prüfpfad einschließlich leerer Sicherungsstrukturen
erfüllt den Auslöser zur Auflösung von `CO-004 Teil 4b`. Closure-Notiz, Steering-Loop-Eintrag,
Registersichtung und Statuswechsel gehören zur Planung und Wellen-Closure.

Die Betriebsprüfung nutzt vorhandene Prüfpunkte, Aufbewahrungs- und Restore-Zustände.
Signer, Aufbewahrungsausführung und Restore-Orchestrierung bleiben in ihren Folgeslices.
