# Review-Report: slice-816, Nachschau des Messberichts — 2026-12-31

**Review-Art:** Unabhängige Nachschau zum Integrationsreview, beschränkt auf die Ergänzungen am Lieferstand.

**Gegenstand:** slice-816 auf der Basis `761c08470` von main. Vergleich der durch
`docs/plan/adr/belege/0241/lieferstand.tsv` beschriebenen Fassung mit einer eigenen Archivkopie
des Git-Baums `ba114a386f7a4cb92acaa726f34e85995192f091`. SHA-256 des Diffs
`ee9f0d423d419dc6da0a2d37e7bce6fbe07001b5963e998c78bcdd3fcd337e16`.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-31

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

- slice-816 §§1–6, AGENTS.md §§3–6, Integrationsreview, Nachschau zu F-1 bis F-6,
  Vorabverifikation und Teilverifikation der Messung mit Agent.
- [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-037 bis ARC-040,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md).
  Die Suche und der Abgleich zu `e2e-embedded`, `Laufnachweis` und `Target-Paar` aus dem
  Integrationsreview gelten weiter, insbesondere SPEC-542 Anm. 10 Nr. 1 und 6 b), SPEC-088 und SPEC-089.
- Gate-Protokoll, Protokoll und Auswertung der Rechnerprüfung, Ereignisdateien beider Varianten,
  JUnit-XML der seriellen Kontrolle, Ergebnisdateien der drei Aufrufe, frühere Befundlisten und
  Zeitangaben der parallelen Prüfungen. Keine eigenen Builds oder E2E-Aufrufe.

## Nachschau

**Stand und Gate.** Alle 32 Pfade und Objektkennungen des Lieferstands stimmen in beiden Richtungen
mit den Änderungen zur Basis überein. Das anschließende Delta enthält ausschließlich den Messbericht,
die Dateiliste und die Tabelle der Dienstmessungen. Die Eingänge der Rechnerfreigabe bleiben gleich.
`git diff --check` blieb ohne Befund. Das Protokoll am ergänzten Stand belegt
`make -j1 gates stempel-check` mit Exit 0 um 04:14:43 und gültige Stempel.

**Gleicher Stand und Abbruch.** Die drei Ergebnisdateien nennen denselben sauberen Stand, den
gemeinsamen Artefaktdigest aus dem Messbericht und jeweils eine eigene Laufkennung. Bei der Abbruchprobe
stieg die Zahl bestandener Fälle im zweiten Prozess von null auf zwei. Der abgebrochene Lauf enthält
keinen Erfolgseintrag. Beide vollständigen Aufrufe weisen Exit 0 aus. Das Protokoll endet mit der
Rechnerfreigabe nach erfolgreicher Abschlussprüfung.

**Fallmenge.** Die sechs neuen Fälle gehören sämtlich zu `ProzessfortsetzungDurchstichTest`.
Die übrigen 470 Identitäten, Klassen und Anzeigenamen sind unverändert. Aus den Ereignissen ergeben
sich in der ersten Gruppe 219 Methoden in 49 Klassen mit 225 Fällen und in der zweiten Gruppe
248 Methoden in 42 Klassen mit 251 Fällen. Die Klassenmengen sind disjunkt. Die Vereinigung der
Methoden stimmt einschließlich der Häufigkeit mit den 467 Methoden der seriellen Kontrolle überein.

In jeder Variante hat jede der 476 verschiedenen JUnit-Kennungen genau die Folge Registrierung, Start
und Erfolg. Darunter sind 15 Parameterinstanzen. Die beiden sortierten Listen aus Kennung, Klasse
und Anzeigename ergeben unabhängig nachgerechnet denselben SHA-256-Wert
`63474b60ef102bd6570cbd98e1a88dde560e188e8b760ebd47bc79ac14c2bf2a`.
Die seriellen XML-Ergebnisse stimmen nach Klasse, Anzeigename und Häufigkeit mit den Ereignissen
überein. Die serielle Kontrolle ersetzte die parallelen XML-Dateien. Für den Gruppenlauf liegen der
erfolgreiche XML-Abgleich des Runners, die Ereignisse und die gemeinsame Ergebnisliste vor.

**Zeit und Ressourcen.** Unabhängig von der paarweisen Intervallrechnung wurde an jedem Start und
Ende eines Falls die Zahl aktiver Fälle je Gruppe fortgeschrieben. Die Dauer mit gleichzeitig aktiven
Fällen beider Gruppen beträgt 639,663 Sekunden. Die Laufzeiten einschließlich Abschlussprüfung
unterscheiden sich um 827,854 Sekunden oder 38,41 Prozent der seriellen Kontrolle. Die Wartezeit
von 4.282,984 Sekunden betrifft die Abbruchprobe. Die Protokolle der Prüfungen von slice-572 zeigen
die beschriebene Überlagerung mit der PostgreSQL-Prüfung, den Tests von slice-567 und der späteren
Skalierungsmessung. Die Zeiten gelten für unterschiedliche Hintergrundlast.

Die 552 Messzeilen stimmen einzeln mit den drei Ergebnisdateien überein. Für jede beim letzten
Docker-Zugriff bereits entfernte Generator-Kennung liegt ein Messwert im zugehörigen Aufruf vor.
Die Stichproben haben die im Messbericht ausgewiesenen Grenzen. Im Protokoll wurde weder ein
Speicherabbruch noch ein Zeitablauf gemeldet.

**Präzisierung des ersten Vergleichs.** Die beiden archivierten Befundlisten von `make e2e-report`
sind bytegleich. Nach Entfernung gleicher Meldungen bleiben 410 Befunde, davon 43 fehlende Szenarien,
sechs als nicht ausgeführt gemeldete Methoden und 361 fehlende Zuordnungen in 80 Klassen.
Letztere verteilen sich auf 346 Meldungen zu `durchstichTest`, 14 zu `keycloakTest` und eine zu
`ganzerWegTest`. Diese Befunde des ersten Vergleichs bleiben fachlich offen.

## Findings

Keine neuen Befunde im Messbericht-Delta.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/belege/0241/` | Messbericht, Objektliste und Dienstmessungen geprüft, ohne Befund |
| Ergebnisdateien und Ereignisse | Laufkennungen, Methoden, Klassen, Fallinstanzen, Häufigkeiten und Parallelität geprüft, ohne Befund |
| Protokolle und frühere Befundlisten | Ressourcen, Start- und Laufzeiten, Gate-Ergebnis und Zählweise geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen.

## Verdikt

**Merge-blockierend:** Kein Befund aus dieser Nachschau. Der im Integrationsreview ausstehende
Vergleich am geänderten Eingang liegt vor.

**Übergabe:** Die Verifikation der DoD und die aufeinanderfolgenden Pflichtläufe von
`make e2e-embedded` und `make keycloak-e2e-embedded` am Übernahmestand bleiben gesonderte Schritte.
