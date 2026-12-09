# Verifikation von Slice 287 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** Produktstand `cc9c64b1aa398b36d2ed254fb5b873de3d924cf6`, Slice-Kopf `d113ec409` und
Integrationsstand `84f6a098c11f1c2b065fdbf4212adf908cd192c9`. Der Produkt-Durchstich begann am Integrationsvorgänger
`c8b00511482488f61ef58e36705c51b31cd1e89f`. Der Nachtrag `962ae6fa` ändert die Rollback-Fixture in
`ObjectComponentTest`. `84f6a098c` korrigiert im `ProcessExecutionContract` die Beobachtung der WAIT-Antwort.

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

**Prüfkontext:** `slice-287` §1 bis §7, `SPEC-382`, `SPEC-386`, `SPEC-388`, `SPEC-440`,
`SPEC-441`, `SPEC-442`, `SPEC-443` und die Hard Rules aus `AGENTS.md`.
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

## Lieferpunkte und Belege

1. `ObjectWriter` bietet `prepare`, `open` und `apply`. Der gebundene Create-/Update-Pfad sperrt den Rechtezähler
   geteilt. Das Ergebnis enthält Objektänderung, Subjektkennung und Audit-Entwurf. `ObjectComponentSpecTest`
   prüft die Entwürfe vor dem Append, die direkte Eingabe mit Mikrosekunden-Normalisierung und den Verbrauch
   des Handles nach einmaliger Verwendung. Modellrelevante Vorschauänderungen brechen vor der Objektmutation ab.
   Die PostgreSQL-Probe prüft Objektstand, Outbox, Aufträge, offene Ursachen, Befehlsledger, Audit und Rechtezähler.
2. Der Aufrufer behält Autorisierung, die Grenze für verwaltete Typen, Ledger und Audit. Er autorisiert beim Replay
   anhand der erneut aufgebauten Fragen und gibt dann das alte Ergebnis zurück. Der Fall mit vorbereitetem Ledger
   prüft die ungeschützten Werte und die Kennung der geschützten Eingabe. Der Reihenfolgetest erhebt die Folge
   Objekt, Outbox, Mitschreibende, Ledger und Audit. Ein unverändertes Update hält Objektversion und Fachwirkung
   konstant und schreibt genau den Ledger-Eintrag der idempotenten Verarbeitung.
3. Die PostgreSQL-Probe öffnet ein Writer-Handle in einer echten Mandantentransaktion. Ein fremder Faden erhält
   eine Ausnahme. Der öffnende Faden wendet dasselbe Handle als No-op an. Ein neues, unbenutztes Handle derselben
   Form weist der Writer nach dem Commit ab. Die Objektversion bleibt konstant. Der No-op-Lesezugriff prüft den
   Bestand in der öffnenden Transaktion. `before` ist die bereits gelesene Momentaufnahme für die Autorisierung.
   Der Zugriff auf die Momentaufnahme ruft keinen Speicherport auf.

   Der zusätzliche Test in `962ae6fa` erzwingt am angebundenen Objektport den Fehler beim abschließenden
   Erfolgsaudit. Er prüft dieselbe Ausnahmeinstanz und den leeren Objekt-, Historien-, Outbox-, Teilnehmer-,
   Ledger- und Auditbestand. Die Wiederholung derselben `commandId` führt genau einen vollständigen Schreibvorgang
   aus. Der ältere Outbox-Fehlerfall setzt vor dem Erfolgsaudit an und belegt einen anderen Abbruchpunkt.

## Gegenmutationen

`v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

- Ohne Prüfung des öffnenden Fadens akzeptiert der Mutant `apply` aus dem fremden Faden. Die XML-Suite enthält
  `expected: <true> but was: <false>` in der Handle-Probe. `make durchstich` endet im gezielt auf diesen Test
  begrenzten Scratch-Lauf mit Exit 2.
- Ohne den Portzugriff beim No-op kehrt `apply` nach Commit zurück. Die XML-Suite enthält die nicht ausgelöste
  `IllegalStateException`. Der entsprechend begrenzte Scratch-Lauf endet mit Exit 2.
- Ohne abschließenden Audit-Append fehlt auf JDK 21 und JDK 25 die vom neuen Rollback-Fall erwartete
  `IllegalStateException`. Der gezielt auf die Engine-JDK-Matrix begrenzte `make test` endet mit Exit 2.
  Diese Probe belegt, dass der neue Fall die Abschlussstelle erreicht und den Fehler ohne Append erkennt.

## Sensorbelege

- `cc9c64b1` bestand `make gates` mit 556 Vertragsfällen und 254 Stempelproben. Architektur und SOLID meldeten
  jeweils null Befunde. Die XML-Berichte weisen auf JDK 21 und JDK 25 jeweils 30 Fälle in `ObjectComponentTest`,
  vier in `ObjectComponentSpecTest` und 25 in `RecalculationTest` aus. Alle waren grün.
- Auf demselben Produktstand bestanden die drei Durchstiche mit 205 PostgreSQL-Fällen, 13 Keycloak-Fällen und
  einem Ende-zu-Ende-Fall. Es gab keine Fehlschläge, Fehler oder ausgelassenen Fälle.
- `3e62c152` enthält 42 vom erfolgreichen Lauf erneuerte Prüfstempel. Der Nachtrag `d113ec409` formatiert eine
  Produktzeile und führt die Sensorbeschreibung fort. Im Integrationsstand bleibt der Writer-Code gegenüber
  diesem Slice-Kopf bytegleich. Die Sensorzeile hält beide zusammengeführten Prüfpfade fest.

Das erste integrierte Vollgate auf `c8b00511` endete mit Exit 2. Der JDK-21-Bericht nennt `PRC-CT-02` mit
`NoSuchElementException: List is empty`. Auf JDK 25 bestand der Fall.
`ScriptedStepPort.claim` protokolliert den Beginn eines Schritts. Die Antwort entsteht danach und geht über `settle`
in das Antwortprotokoll. `84f6a098c` wartet mit der vorhandenen Frist auf die protokollierte Antwort. Die Messung des
Abstands und das bestehende Orakel für zu frühe Aufrufe bleiben erhalten. Die Änderung betrifft das Testkit.

`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `84f6a098c` jeweils mit
Exit 0. Die XML-Suites enthalten 207, 13 und einen Fall, jeweils ohne Fehlschläge, Fehler oder ausgelassene Tests.
Der PostgreSQL-Bericht führt den Test zur Bindung des No-op-Handles an Faden und Transaktion.

`make gates` endete auf `84f6a098c` mit Exit 0. Die Vertragsprüfung meldete 556 PASS und null FAIL. Architektur und
SOLID meldeten null Befunde, die Stempelprobe 254 erwartete Ergebnisse ohne Abweichung. Das Gate führte alle
44 stempelbaren Einheiten aus. Auf JDK 21 und 25 bestanden jeweils alle 31 `ObjectComponentTest`- und acht
`EngineContractsTest`-Fälle, einschließlich des neuen Audit-Rollbacks und des WAIT-Vertrags unter Doppelzustellung.

`make docs-check` im unabhängigen Verifikationsklon meldete null Befunde. `git diff --check` war für den
Integrationsmerge zum ersten Elternstand und die beiden Testnachträge grün.

## Verdikt

Die technische DoD für Slice 287 ist auf `84f6a098c` erfüllt. Die Produktfälle und die gezielten Gegenproben tragen
Thread- und Transaktionsbindung, Rollback beim Erfolgsaudit, erneute Autorisierung beim Replay und Abweisung
modellrelevanter Eingaben. Die produktive Sperrwahl und Guards führt `slice-291`. Der Planner führt die Closure-Notiz,
Risikoausgänge, Registerbezug und Wellen-Paarungen nach.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
