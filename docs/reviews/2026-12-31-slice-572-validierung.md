# Validierungsbeleg für slice-572 am 31.12.2026

**Review-Art** · Unabhängige Validierung aus Sicht des Betriebs einer Installation mit mehreren Replikaten.

**Gegenstand** · slice-572, Git-Baum `e79fa31969c175a7cbe88d444955ae7d51d2e801` der Verifier-Übergabe.

**Rolle** · Validator gemäß `.claude/agents/validator.md` und `.claude/commands/implement-slice.md` Schritt 23.
**Berichtsform** · `.harness/skills/reviewer.md` @ 18 · **Modell** GPT-6 (Codex) · **Datum** 2026-12-31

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

- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) zum Umfang der Löschung
  und zur Wiederanwendung nach einem Restore.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) zum Adaptervertrag,
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) zur Leistungsgrenze.
  SPEC-428 Nr. 8, SPEC-441 Nr. 2 i), ARC-103 und
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) Nr. 4.
- `AGENTS.md` und `harness/README.md`. Laut Verifier sind K1 bis K11 und die Gates grün.
  Die Leistungsbewertung bleibt separat offen.
- `referenzanwendung.jar` und `blf-persistence-postgresql.jar` aus den jeweiligen Build-Verzeichnissen,
  vorhandene XML-Berichte und die vom Verifier übergebene Ergebnissammlung `split`.
  Die Sammlung trägt im Feld `stand` einen früheren Stand. Die Übertragung auf den genannten Git-Baum
  stützt sich auf das Ergebnis des Verifiers.

## Findings

Keine neuen Befunde zur sicheren Modulbindung und zum Austragen.

## Negativbefunde

| Betriebssituation | Beobachtung aus den erfolgreichen Fällen |
|---|---|
| Ein Replikat läuft weiter oder eine Transaktion ist noch offen | `ModuleRegistryTest` und `ModuleUseIntegrationTest` zeigen, dass der Eintrag gegen ein vorzeitiges Austragen geschützt bleibt. Bereits geschützte Arbeit behält ihren Schutz bis zum Transaktionsende. |
| Die Sitzung geht verloren und ein Ersatz startet | In `ModuleWritePostgresTest` erkennen Befehl und Worker den Verlust vor der Facharbeit. Die alte Instanz bleibt gesperrt. `ModuleUseIntegrationTest` belegt daneben den Betrieb mit einer Arbeitsverbindung im Vorrat. |
| Nur ein anderer Mandant oder eine alte Historientabelle enthält noch eine Zeile | `ModultabellenNachweisIntegrationTest` H2, H3 und H6 belegen, dass auch solche Restdaten und eine belegte gemeinsame Tabelle das Austragen verhindern. |
| Eine Sicherung enthält keinen passenden Nachweis | H4 und H8 derselben Suite unterscheiden den fehlenden Nachweis von nachgewiesener Leere. Für die Übernahme zählt das Inventar der Sicherung. |
| Das letzte Replikat ist beendet und die Tabellen sind nachweislich leer | `ModuleRegistryPostgresTest`, H1 und H5 belegen das Austragen mit Nachweis einschließlich des tabellenlosen Falls. Der Nachweis bleibt erhalten. `ModuleRegistryTest` verlangt die Bestätigung des Commits. |

## Bedarf und Beobachtung

Der Betrieb muss einen abgeschalteten Dienst von einem entbehrlichen Modul unterscheiden können.
Solange noch Daten zu löschen sind, braucht der Löschlauf die Zuordnung zum Modul. Würde der Betrieb
allein auf die aktuelle Version oder einen einzelnen Mandanten schauen, könnte er frühere Daten übersehen.
Die beobachteten Sperren decken genau diesen Fall ab. Auch ein fehlender Teilnehmer eines weiterhin
installierten Artefakts hält den Lauf an, wie `ReferenceModuleBindingTest` zeigt.

Die [Betriebsanleitung](../../docs/user/betrieb-restore.md#stillgelegtes-modul-austragen) gibt dafür einen
ausführbaren Ablauf vor. Vor dem ersten Einsatz müssen alle alten Schreiber beendet und gegen Neustart
gesichert sein. Danach sind alle Replikate des betreffenden Moduls zu stoppen. Bei `IN_USE` prüft der
Betrieb Deklaration, Sitzungen, offene Transaktionen und Tabellennachweis. Bei unbekanntem Commitausgang
prüft er den Verzeichniseintrag. Eine ausbleibende INFO-Meldung lässt den Ausgang offen. Erst nach
bestätigter Austragung kann er leere Tabellen mit dem zugehörigen Nachweis entfernen. Ein Start mit dem
Modul trägt es erneut ein.

Pro laufender Komposition mit Modulen muss der Betrieb eine zusätzliche physische PostgreSQL-Sitzung
außerhalb des Arbeitsvorrats ohne automatische Wiederverbindung einplanen. Bei Verlust ist ein Neustart
erforderlich. Die [Anleitung für eigene Adapter](../../docs/user/eigenen-adapter-schreiben.md) nennt dafür
`ModuleUseStore` und den Vertragsfall `PERS-CT-30`. Der PostgreSQL-Bericht `PersistenzVertragsfaelleTest`
weist den Fall für diesen Port als bestanden aus.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs** · keine neuen.

## Verdikt

**Der Betreiberbedarf für die sichere Modulbindung und das Austragen ist im belegten Umfang erfüllt.**
Voraussetzungen sind ein vollständiges Inventar einschließlich früherer Layouts, die dokumentierte
Stilllegung und die eigene Sitzung je Bindung. Manuelle Eingriffe in Verzeichnis oder Schema liegen
außerhalb dieses Ablaufs.

**Übergabe an den Planner** · Die Gesamtmessung und die architektonische Bewertung der Leistung bleiben
offen. Aus den Funktionsfällen folgt weder die geforderte Beschleunigung auf mindestens das 1,6-Fache
noch ein 95. Perzentil unter 60 Sekunden bis zum ersten Zielaufruf nach
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung).

**Grenze des Belegs** · Auswertung der gelieferten Artefakte, Anleitungen und Laufberichte ohne eigene
Testausführung oder Befragung im Produktivbetrieb. Die Aussage betrifft die Erreichbarkeit der Moduldaten
für die Löschung. Sie ersetzt weder den vollständigen Lösch- und Restore-Nachweis noch die Abnahme eigener
Adapter oder eine Release-Entscheidung.
