# Verifikation von slice-816 am Lieferstand vom 31.12.2026

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** Eigene Archivkopie des Git-Baums `ba114a386f7a4cb92acaa726f34e85995192f091`.
Basis auf main ist `761c08470`. Die Abweichungen des Messstands sind unter
`docs/plan/adr/belege/0241/lieferstand.tsv` festgehalten. Hinzu kommen diese Liste selbst,
`dienstmessungen-lieferstand.tsv` und die Ergänzung in `messbericht.md` im selben Verzeichnis.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-31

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

- slice-816 §§1–7, Planreview, Übergaben, Code-Review und Nachschau F-1 bis F-6,
  Integrationsreview, Nachschau zum Messbericht, Vorabverifikation und Teilverifikation mit Agent.
- [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-037 bis ARC-040, SPEC-542
  Anm. 10 Nr. 1 und 5 bis 7, SPEC-540 Anm. 9,
  SPEC-054, SPEC-076, SPEC-082, SPEC-086, SPEC-088, SPEC-089, SPEC-121 Nr. 4 und SPEC-283 Nr. 4.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) mit Teilablösung durch
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
  AGENTS.md §§3–6, `harness/README.md` und `.claude/commands/implement-slice.md` Schritte 22–24.
- Gate-Protokolle, Mutationsberichte, Start- und Fehlerproben, Laufdaten, Ereignisse,
  Dienstmessungen, Agent- und Berichtsbelege. Eigene Auswertung ohne Build, Docker oder E2E-Aufruf.

## Lieferpunkte und Entscheidungen

**A · Start und Isolation bestätigt.** Die Startsperre umfasst die Prüfung der laufenden Buchungen,
des verfügbaren Speichers und der Profilbindung sowie die neue Buchung. Die Reserve beträgt 2 GiB.
Steuerung, Build, PostgreSQL, Archive und Generatoren benötigen zusammen 8,25 GiB für einen oder
16,25 GiB für zwei Prozesse. CPU-Limits gelten einzeln. Bei fehlender Freigabe oder nur einem
verfügbaren Platz wählt der Runner den vollständigen seriellen Lauf. Ein anderes E2E-Target
sperrt den Start. Für die Kombination mit einem fremden Target liegt keine Freigabe vor.

Die Prüfung vor dem Aufbau bindet die zweite Umgebung an die Buchung und den laufenden Prozess.
Die Testprozesse erhalten getrennte Compose-Projekte, Datenbanken, Archive, temporäre Daten und
Ereignisdateien. Die Reservierung endet erst nach Prüfung des Scopes, der Arbeitsablage und der
Docker-Ressourcen. Die Protokolle enthalten 17 bestandene Start- und Dienstproben. Sechs
Einzelmutationen treffen Profil, Sauberkeit, Startsperre, Volume, Netz und Port.

Der Agentzweig bleibt gegenüber dem ersten Vergleich unverändert. Dort belegt
`make durchstich-abdeckung` mit Exit 0 eine Gruppe mit 470 Fällen und genau eine Embedded-Messdatei
mit 2.148 Klasseneinträgen. Ihre Prüfsumme stimmt mit der Teilverifikation überein.

**B · Fallbestand bestätigt.** Vor der Verteilung ermittelt die Discovery die Methoden des
gesamten Quellsatzes mit denselben Tag-Ausschlüssen wie der einzige Test-Task. Die Zuordnung
ganzer Klassen erfolgt durch Gradle. Die sieben Tests zum Ergebnisabgleich enthalten die
Gegenfälle der Nachschau. Die Ausgangsdatei der vier Mutationen stimmt mit dem Lieferstand
überein. Alle acht XML-Berichte weisen auf JDK 21 und 25 je einen fehlgeschlagenen Test aus.

| Lauf | Klassen | Methoden | Fallinstanzen |
|---|---:|---:|---:|
| Gruppe 1 | 49 | 219 | 225 |
| Gruppe 2 | 42 | 248 | 251 |
| Seriell | 91 | 467 | 476 |

Die Klassen beider Gruppen sind disjunkt. Ihre Methoden ergeben die serielle Auswahl. Die
Ereignisdateien enthalten in jeder Variante je Identität genau Registrierung, Start und Erfolg.
Darunter sind 15 Parameterinstanzen. Die sechs zusätzlichen Fälle gegenüber der vorigen Prüfung
gehören zu `ProzessfortsetzungDurchstichTest`. Die paarweise berechnete Überschneidung der
Fallintervalle beträgt 639,663 Sekunden.

**C · Gemeinsamer Nachweis bestätigt.** Die drei Ergebnisdateien der erneuten Rechnerprüfung
nennen denselben sauberen Stand und Digest. Die beiden vollständigen Aufrufe haben Exit 0.
Die unabhängig verglichenen Listen aus JUnit-Kennung, Klasse und Anzeigename stimmen samt
Häufigkeiten mit den Ereignissen überein. Ihre Prüfsumme ist in beiden Varianten
`63474b60ef102bd6570cbd98e1a88dde560e188e8b760ebd47bc79ac14c2bf2a`.
Die seriellen XML-Berichte enthalten 476 erfolgreiche Fälle. Die serielle Kontrolle ersetzte die
parallelen XML-Dateien. Für die Gruppen belegen der erfolgreiche XML-Abgleich im Runner, die
Ereignisse und die erhaltene gemeinsame Ergebnisliste den Lauf.

Der Abbruch des ersten Prozesses ließ den zweiten zwei weitere Fälle abschließen. Der Lauf blieb
ohne Erfolgseintrag. Alle 552 Dienstmessungen entsprechen den Rohdaten. Die Wartezeit von
4.282,984 Sekunden gehört zur Abbruchprobe. Die beiden vollständigen Läufe dauerten 1.327,45
und 2.155,31 Sekunden bei unterschiedlicher Hintergrundlast. Die 18 Gruppenproben mit simulierten
Diensten und Gradle ergänzen den echten Abbruch. Assertion, Zeitablauf, fehlende Ereignisse,
Kopier- und Abbaufehler lassen keinen Erfolg und keinen automatischen Wiederanlauf zu.

## Grenzen und Folgeaufträge

Beim ersten Vergleich las `make e2e-report` je Betriebsart einen gemeinsamen Embedded-Lauf
mit 470 bestandenen Fällen. Das zusätzliche Werkzeug meldete in beiden Varianten dieselben
410 Befunde und scheiterte. Die beiden Befundlisten sind bytegleich mit SHA-256
`8549f5cd94d5973effdda56ad1a5f41650746c85809d5ae07657737330fdab1e`.
Die Zahl gilt diesem ersten Vergleich. Die Planentwürfe sehen slice-817 für die sechs
unerkannten parametrisierten Methoden und slice-818 für den Abgleich der offenen Zuordnungen
vor. Im ersten Vergleich fehlen 43 Szenarioabdeckungen und 361 verschiedene Szenarioangaben.

Die DoD deckt den technischen Ausführungs- und Nachweisweg ab. Szenarien, fachliche Fristen,
Matrixvollständigkeit, Kompositionsvergleich und Release-Abnahme sind nach §§1 und 3 ausgenommen.
Eine feste Ersparnis ist ebenfalls keine Zusage. Separate Validation entfällt nach Schritt 23.
Der Slice ändert interne Testinfrastruktur ohne neue Funktion für Endnutzer.

## Plan gegen Lieferstand und Pflichtprüfungen

Alle 32 Einträge der Dateiliste stimmen in beiden Richtungen mit dem Diff des Messstands zur
Basis überein. Das folgende Delta betrifft ausschließlich die drei genannten Belegdateien.
Die Eingänge des lokalen Profils bleiben dabei gleich. Die beiden Generatoraufrufe tragen die
Grenzen und Kennungen. Der SQL-Abschnitt von slice-572 bleibt unverändert. Die optionale Änderung
an `gradle.sh` entfällt. Sollform und B41 unterscheiden sich allein an der Testkante. Sensorindex,
Sensorbeschreibungen und Bauanleitung nennen Betriebsarten, Nachweise und Grenzen.

`make -j1 test spec-abdeckung gates stempel-check` endete nach der Integration um 02:00:05
mit Exit 0. Die Referenztests liefen auf JDK 21 und 25 frisch. Danach änderten sich allein
die beiden Teststempel und die zugehörige Messdatei. Die Prüfsumme der Messdatei stimmt.
`make -j1 gates stempel-check` endete am Lieferstand um 04:14:43 mit Exit 0 und übernahm dieselben
Eingangs-Hashes. Die Ausgabe nennt keine fehlende oder ungültige Integrations- oder Generator-Einheit.
Die drei Integrations- und zwei DDL-Stempel im Archiv tragen PASS. Die Prüfung nach SPEC-542
Anm. 10 Nr. 6 a) ist erfüllt. `git diff --check` blieb ohne Befund.

## Findings

Keine offenen Verifikationsbefunde an den Lieferpunkten A bis C.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/` | Annahme der [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) auf main in `de9187cc7`, Umfang, Profil und Messbelege geprüft |
| `referenzanwendung/` | Discovery, Gruppenbindung, Ereignisse und Ergebnisabgleich geprüft |
| `tools/repo/` | Start, Abbau, Laufnachweis, Sollform und Gegenbeispiel geprüft |
| `docs/developer/` und `harness/` | Bedienung, Auswahl und Grenzen geprüft |
| `stempel/` | Integrations- und Generatorstempel sowie Zuordnung der Teststempel geprüft |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Kein Befund aus der Verifikation. Die Closure-Pflichten bleiben offen.

**Übergabe:** Der Planner sichert Berichte, Befundliste und Folgepläne und prüft den Stand nach
dem letzten Merge von main einschließlich des Zuschnitts mit slice-572. Änderungen der Profileingänge
erfordern vor einer Gruppenfreigabe eine erneute Rechnerprüfung. An der Closure laufen
`make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander gemäß SPEC-542 Anm. 10 Nr. 6 b)
und 7. §7 belegt je Target Exit 0, Commit, Rechnerprofil, Limits, gleichzeitig laufende Targets,
Wartezeit ab erster Anfrage und Laufzeit. Vor dem Übergang nach done sind außerdem Lerneintrag,
Risikoausgänge und Registerentscheidung zu sichern.
