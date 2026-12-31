# Vorabverifikation von slice-816 am 30.12.2026

**Review-Art:** Unabhängige Teilverifikation von DoD, Entscheidungen und Plan gegen Code und Belege.

**Gegenstand:** Eigene Archivkopie des Baums `de692a380a5eb14aca3b0ab2675eb0106f979d47`.
Basis auf main ist `631cce261`. Den Versuchsstand beschreiben die Git-Objekte in
`docs/plan/adr/belege/0241/versuchsstand.tsv`. Hinzu kommen Messbericht, Dienstmessungen und
Pfadliste sowie die unten aufgeführten Änderungen seit diesem Versuch.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-30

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

- slice-816 §§1–8 mit Planreview, den beiden Übergaben zum Code und der unabhängigen Nachschau
  zu F-1 bis F-6. Die Freigabe vom 30.12.2026 um 20:23 Uhr umfasst Implementierung und Tests.
- [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-037 bis ARC-040, SPEC-542
  Anm. 10 Nr. 1 und 5 bis 7, SPEC-540 Anm. 9,
  SPEC-054, SPEC-076, SPEC-082, SPEC-086, SPEC-088, SPEC-089, SPEC-121 Nr. 4 und SPEC-283 Nr. 4.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) mit Teilablösung durch
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) ist Proposed.
  Ihr Entwurf Nr. 1 bis 4 ist Prüfgrundlage für den Versuch. AGENTS.md §§3–6 und `harness/README.md`.
- Vorgelegte Protokolle von Tests, Gates, Budget- und Fehlerproben, Patches und JUnit-XML der Mutationen,
  Auswahl, Ereignisse, Messwerte und Berichte der beiden Betriebsarten. Keine eigenen E2E-, Docker-,
  Gradle- oder Python-Aufrufe.

## Abgleich von Plan, DoD und Entscheidungen

**A · Start und Isolation, Teilnachweis.** Der Runner liest unter derselben Startsperre wie die
Paarprobe zu [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) laufende Buchungen, verfügbare
Ressourcen und wartende Abschlüsse. Er prüft das
Profil gegen Bootkennung, effektive Grenzen, Eingänge und sauberen Arbeitsstand. Für die serielle
Betriebsart ergeben sich 8,25 GiB und für zwei Gruppen 16,25 GiB einschließlich Steuerung, Build,
Datenbanken, Archiven und Generatoren. Zusätzlich bleiben 2 GiB Reserve. Die CPU-Quoten gelten einzeln.
Allein die CPU-Summe beeinflusst die Zulassung nicht. Ein bereits gebuchter fremder E2E-Lauf sperrt
den Gruppenstart. Die früheren Paarversuche zu
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) geben diese neuen Betriebsarten nicht frei.

Die Zweigruppenfreigabe wird einmal im zugehörigen Scope für den gebuchten Arbeitsbaum eingelöst.
Die Shell prüft Inhaber, Prozessstart, Boot, Art und die vom Runner übergebenen Gesamtlimits.
Die Gruppen erhalten eigene Projektkennungen, JDBC-Ziele, Archive, temporäre Daten und Ereignisdateien.
Der Abschluss prüft verbliebene Prozesse, Arbeitsverzeichnisse und Docker-Ressourcen vor der Freigabe
der Reservierung. Der Abdeckungspfad wählt vor der Gruppenprüfung einen Prozess. Der Nachweis einer
tatsächlichen Messdatei mit Klassen aus dem Agentlauf steht aus.

**B · Fallbestand am korrigierten Stand im geprüften Umfang bestätigt.** Der Build bindet vor
`durchstichTest` eine Discovery mit denselben Tag-Ausschlüssen ein. Die beiden Hilfen sind JavaExec-Tasks.
Gradle verteilt ganze Klassen auf die Testprozesse. Der Listener hält vor der Fallausführung die
Methoden des jeweiligen Testplans fest. Die unabhängige Vorgabe für die Vereinigung liefert die
Discovery. Es gibt keine feste Klassenliste und keine Voraussetzung früherer Messwerte.
Der Abgleich fordert je Instanz genau Registrierung, Start und Erfolg in dieser Reihenfolge,
mindestens eine Instanz je Methode, eindeutige Klassenzuordnung und bei zwei Prozessen überlappende
Fallzeiten. Das XML liefert Klasse, Anzeigename und Häufigkeit. Bei gleichem Anzeigenamen in derselben
Klasse liegt die individuelle JUnit-Kennung allein in den Ereignissen.

Im vorigen vollständigen Versuch entspricht die sortierte Vereinigung der beiden Auswahldateien
dem ungeteilten Soll. Ich habe aus den Ereignissen folgende Werte ermittelt.

| Lauf | Klassen | Methoden | Vollständige Fallfolgen |
|---|---:|---:|---:|
| Gruppe 1 | 50 | 243 | 249 |
| Gruppe 2 | 40 | 218 | 221 |
| Seriell | 90 | 461 | 470 |

Die Summe der positiven Schnittzeiten über alle Paare einzelner Fallintervalle beträgt 526,184 Sekunden.
Die beiden XML-Bestände enthalten je 470 Fälle ohne Fehler oder Auslassung. Die Falllisten aus den
Ereignissen stimmen mit den sortierten JSON-Listen der Qualifikation überein. Für beide Listen
ergibt sich SHA-256 `2865331800957a338eea1a878e2fd0d434de75725cff2a1231f2034985cc7fd4`.
Die Ausführungs- und Abgleichslogik in Kotlin sowie die Gradle-Verteilung sind seit dieser Messung
unverändert.

**C · Gemeinsamer Nachweis, Teilnachweis.** Im vorigen Versuch stimmen Commit, sauberer Stand und
Artefaktdigest in Abbruchprobe und beiden vollständigen Aufrufen überein. Der Abbruch eines Forks
ließ den zweiten von einem auf zwei Erfolge kommen. Der abgebrochene Lauf hat keinen Erfolgseintrag.
Die beiden vollständigen Aufrufe endeten jeweils mit Exit 0. Die 550 Zeilen der Dienstmessungen
entsprechen den Rohdaten einschließlich Spitzenwert, CPU-Zeit und Drosselung. Die gemessenen
1.454,96 und 2.228,14 Sekunden Laufzeit ergeben 773,18 Sekunden Differenz aus den gerundeten
Anzeigen. Die Differenz der Rohzeiten rundet auf die im Bericht genannten 773,17 Sekunden.
Die Wartezeiten sind separat ausgewiesen.

Im Bericht von `make e2e-report` gibt es je Variante genau eine Embedded-Laufkennung für alle
470 PASS. Die Klassen und Anzeigenamen samt Häufigkeit stimmen mit den Ereignissen überein.
Die Keycloak-Berichte enthalten 14 und einen bestandenen Fall bei gleichem Digest. Das Berichtstarget
ist in beiden Betriebsarten rot. Die sortierten Befundlisten sind bytegleich mit 43 fehlenden
Szenarioabdeckungen, 361 fehlenden Szenarioangaben und sechs als nicht ausgeführt gemeldeten Methoden.
Die 15 Parameterinstanzen sind im Ereignisprotokoll nachgewiesen. Die fachliche Vollständigkeit
der Matrix, Abnahme der Kompositionen, fachliche Fristen und Release-Nachweise sind nach §§1 und 3
ausgenommen. Keine DoD-Zeile beansprucht diese Zusagen. Das rote Berichtstarget bleibt sichtbar.

## Gegenproben und Sensoren

- Alle vier Mutationspatches passen auf die Archivkopie. Der dortige Ergebnisabgleich ist bytegleich
  mit der Ausgangsdatei der Mutation. Die acht XML-Berichte für JDK 21 und 25 treffen je genau einen
  Fall. Ohne Klassensperre, Methodenpflicht oder Zugehörigkeitsprüfung bleibt die erwartete Ausnahme
  aus. Ohne Prüfung der leeren Gruppe schlägt die Kontrolle der Fehlerursache fehl.
- Die 17 Start- und Dienstproben liefen grün. Die Ausgangsdatei der sechs Budgetmutationen entspricht
  der Archivkopie. Ohne Profil- oder Sauberkeitsprüfung wird die falsche Betriebsart gewählt.
  Ohne Sperre gelingt der zweite Sperrversuch. Ohne Erfassung von Volume, Netz oder Port fehlt die
  erwartete Ausnahme im jeweiligen Teilfall. Der separate Austausch der abschließenden strikten
  Generatorprüfung führt zum erwarteten Abbruch der Probe mit 51.
- Die 18 Gruppenproben prüfen mit den echten Einstiegsskripten und simuliertem Docker und Gradle
  auch fremde, beschädigte, fehlende und bereits verwendete Buchungen. Die negativen Startproben
  lassen nur lesende Restkontrollen zu. Assertion, Timeout, fehlende Bestätigung, fehlende Ereignisse,
  Kopierfehler, Restbestände und Abbaufehler ergeben keinen Erfolg. Nach dem Start gab es genau einen
  Gradle-Aufruf und zwei Abbauversuche, auch beim Fehler des ersten Abbaus. Assertion und Timeout
  sind hier simulierte Fehlerwege. Die Abbruchprobe des vorigen Versuchs lief mit realen Diensten.
- `make -k test spec-abdeckung gates stempel-check` endete am korrigierten Inhaltsstand mit Exit 0.
  Die Matrix meldet null Befunde. Beide Testeinheiten der Referenzanwendung liefen frisch.
  Alle Test- und Fixture-Hashes stehen im Protokoll. Die Prüfsumme der geänderten Messdatei stimmt.
  Ich habe die Ausgabe von `make stempel-check` auf Hinweise neben dem Exit geprüft. Sie nennt
  keine fehlende, nicht stempelbare oder ungültige Integration oder Generator-Einheit. Im Archiv
  tragen die drei Integrations- und zwei DDL-Stempel PASS. Zwischen diesem Lauf und dem vorgelegten
  Baum ändern sich nur die Matrix und die drei erzeugten Stempeldateien der Referenzanwendung.

## Plan und tatsächliche Änderungen

Die Pfadliste der Übergabe entspricht dem Diff zur Basis. Die Dateiliste mit Git-Objekten zum
ersten vollständigen Versuch stimmt mit dessen Diff überein. Seitdem ändern sich neben den
Messunterlagen die Startprüfung in `durchstich.sh`, der Runner, die Startprobe, der Unit-Test
des Ergebnisabgleichs, Sensorindex, beide Sensorbeschreibungen, Matrix und Teststempel.
Die Änderung von `gradle.sh` war optional. Der bestehende Aufruf reicht die Umgebung weiter.
Zwischen Sollform und B41 weicht allein die Testkante ab. Der gemeinsame Bericht und die Liste
der E2E-Targets behalten ihre Form. `git diff --check` blieb ohne Befund.

## Findings

Keine weiteren Verifikationsbefunde im geprüften Teil. Die Nachschau zu F-1 bis F-6 ist
durch die korrigierten Dateien, Gegenproben und Einzelmutationen nachvollziehbar.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` und `docs/plan/adr/` | Umfang, Vorbehalt und Zuordnung der Messung geprüft |
| `referenzanwendung/` | Auswahl, Gruppenzuordnung, Isolation und Ergebnisabgleich geprüft |
| `tools/repo/` | Start, Abbau, Bericht, Build-Sollform und Gegenbeispiel geprüft |
| `harness/` und `docs/developer/` | Index, Sensoren, Voraussetzungen, Aufruf und Grenzen geprüft |
| `stempel/` | Ausgaben und Zuordnung zum vorgelegten Inhalt geprüft |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Übernahme bleibt gesperrt. Die Vorabfreigabe nach §6 deckt Implementierung
und Tests ab. Eine vollständige Bestätigung der DoD liegt noch nicht vor.

**Übergabe:** Separat ausstehend sind der Agentnachweis am vorigen Stand und die erneute
Rechnerqualifikation nach Korrektur des Starts samt aktualisiertem Messbericht.
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) bleibt
Proposed. Vor der Übernahme sind Entscheidung, Abgleich etwaiger Änderungen, Ablage der
unabhängigen Berichte sowie Verifikation und Gates für den Übernahmestand offen. Die Closure
trägt nach SPEC-542 Anm. 10 Nr. 6 b) und 7 die nacheinander auszuführenden Targets
`make e2e-embedded` und `make keycloak-e2e-embedded` nach dem letzten Merge von main.
Sie erfasst je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig laufende Targets,
Wartezeit und Laufzeit und ergänzt in §7 Lerneintrag, Register und Risikoausgänge.
