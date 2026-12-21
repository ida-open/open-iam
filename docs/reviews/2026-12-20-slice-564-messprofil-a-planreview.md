# Review-Report: slice-564 — Messprofil A — 2026-12-20

**Review-Art:** Plan- und Design-Review.

**Gegenstand:** Ergänzung „Betreiberports der Skalierungsmessung“ in §3 von `slice-564`.
Hauptzweigbasis `98d91439a`, darauf der Slice-Plan und `Basiskomposition.kt` mit den drei Betreiberargumenten.
Geprüft im separaten Archiv des Lieferstands. SHA-256 des ergänzenden Planpatches:
`048b6f7ba06741c8b526cbfa830e47bba22eb728b39a14c35ef1a06920a98dc7`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

- [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung).
- SPEC-203 Nr. 2, SPEC-428 Nr. 1–3, SPEC-341 Nr. 1 i), SPEC-346 Nr. 2, SPEC-500, SPEC-411 Nr. 4–8,
  SPEC-095 f) und SPEC-267. [ARC-062](../../spec/architecture.md#arc-062),
  [ARC-089](../../spec/architecture.md#arc-089).
- [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md).
- [AGENTS.md](../../AGENTS.md) §§3, 4 und 6, [Harness](../../harness/README.md),
  [Konventionen](../../harness/conventions.md),
  [voriges Planreview](2026-12-20-wave-004-modulverzeichnis-planreview.md).
  Baseline `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Drei Review-Arten.
- Geprüft wurde der vom Operator freigegebene Messaufbau in 564. Der Restore-Entscheid bleibt Gegenstand
  seines eigenen Entwurfs. `git apply --check` auf dem Archiv war erfolgreich.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Belegmengen zweier Aufrufe können sich trotz verschiedener Protokollnamen überschneiden. | [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) | §3 „neben dem normalisierten Protokollpfad“ | ja, Parallelaufruf | Überschneidende Belegziele |
| F-2 | MEDIUM | Ein ungültiger Purger-Zugang und zu weit reichende Rollenrechte lassen alle vorgesehenen Archivproben bestehen. | SPEC-411 Nr. 6 | §3 „per regulärem Append/List“ | ja, Rollenprobe am Laufarchiv | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Beide TLS-Fälle erwarten auch dann dasselbe Ergebnis, wenn der Client den Statusdienst nie befragt. | SPEC-267 | §3 „falsch zugeordneter Vertrauensanker“ | ja, Statusbeleg im Testhelfer | Positive Gegenprobe ohne unterscheidende Eingabe |
| F-4 | MEDIUM | Die Start- und Abbauproben beobachten die effektive Geheimnisablage im laufenden Aufbau und dessen Fehlermeldungen nicht. | SPEC-411 Nr. 7, §3 | §3 „auch im Fehlerfall“ | ja, Fixture mit Wegwerfdaten | Tragende Stelle ohne Fall |

**F-1.** `skalierungsmessung.sh` öffnet zu `p` auch `p.rechte.csv` und `p.katalog.csv`.
Ein zweiter Aufruf mit dem Protokollnamen `p.rechte.csv` erhält die im Entwurf beispielhaft genannte
eigene Sperre. Beide schreiben dann dieselbe Datei. Die Parallelprobe braucht einen überlappenden Nebenbeleg.

**F-2.** `ArchiveConnection.checkDatabase` öffnet ausschließlich den Writer. Beide Append/List-Ports verwenden
denselben Writer. Ein gültiger Purger und die Grenzen der tatsächlich zugewiesenen SQL-Rechte sind damit offen.
Vor der Last lässt sich am gesonderten Testmandanten eine Marke setzen und über den Purger entfernen.
Die effektiven Rechte beider Rollen einschließlich Eigentum lassen sich am installierten Schema abfragen.

**F-3.** Der fremde Anker trennt vertrauenswürdige von fremden Ketten. Die erwarteten Ausgänge unterscheiden
einen ausgelassenen Rückruf nicht. Der laufende Helfer führt mit `TestPki.answered` ein Protokoll, anhand dessen
sich Statusantworten für Blatt und Zwischenzertifikat einer frischen A-Clientverbindung zuordnen lassen.

**F-4.** `ArchivePostgresFixture.install` übergibt die Rollenbefehle mit Testpasswörtern über stdin,
`run` schreibt die vereinte Kommandoausgabe vor der Bereinigung in eine temporäre Datei. Der Durchstich kopiert
außerdem den Serverschlüssel nach `/run/postgres-tls/server.key`. Ein wirksamer A-Start und ein leeres
Laufverzeichnis nach dem Abbau sagen nichts über die Lesbarkeit dieser Kopien während des Betriebs aus.
Ein Fall mit frischem Testmaterial kann Mounts, effektive UID und Dateirechte je Dienst und die Ausgaben eines
fehlgeschlagenen Einrichtungsschritts prüfen. Der Prüfbericht braucht dazu ausschließlich die Ergebnisse.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `referenzanwendung/src/messung` | Geprüft, ohne Befund zu vier Aufrufern, Modellzweig und Workerparametern. |
| `referenzanwendung/compose-messung.yaml` | Geprüft, ohne Befund zum geteilten Netzwerk-Namensraum mit IP-SAN und eigenem Fach-DB-Dienst. |
| `tools/repo`, `repo.mk` | Geprüft, ohne weiteren Befund zu Vorproben, One-off-Containern, Signalabbruch und Erhalt der Rohdaten. |
| `referenzanwendung/build.gradle.kts` | Geprüft, ohne Befund zur getrennten Bereitstellung des Testhelfers und der Mess-JARs. |
| `blf/testing` | Geprüft, ohne Befund zur Eignung des Lookup-Vertragssatzes mit frischer, im Test veränderbarer Verwahrung. |
| `spec`, `docs/plan/adr` | Geprüft, ohne Befund zu bestehendem Vertrag, Entscheidungsrang und Profilquoten. |

Der Entwurf provisioniert pro Aufruf. Der Vergleich über unabhängige JVMs, eine neue Fachkopie und einen
neu gestarteten Client kann eine nur pro Prozess bestehende Verwahrung oder Ablage sichtbar machen.
Die Archivprobe verwendet einen eigenen Testmandanten außerhalb des Messbestands. Das gelieferte Schema hat zwei
Tabellen. Die Messprobe gilt für diesen Lieferstand. Weitere Tabellen und der vierte Zweck haben eigene Bau-Slices.

Profil A behält die Quote 1,6 im Median bei fünf Läufen je Konfiguration mit 10.000 Aufträgen.
Profil B behält den getrennten Durchsatzausweis mit ADVANCE. Die Modellkomposition kann ohne A-Dienste starten.
Die Entfernung eigener Container, Netzwerke, Volumes und Laufdateien nach einem behandelbaren Abbruch ist als
Laufzeitprobe benannt. Dieses Review enthält weder ein Laufzeitergebnis noch eine gemessene Quote.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Überschneidende Belegziele · Tragende Stelle ohne Fall ·
Positive Gegenprobe ohne unterscheidende Eingabe.

## Verdikt

**Merge-blockierend:** ja. Vor Übernahme des Plans sind die Schutzwirkung für Nebenbelege und die Belege
für Rollen, Rückrufstatus und Geheimnisablage zu konkretisieren. Dafür genügt eine Korrektur des Slice-Plans.
Die Betreiberverantwortung, die Portverträge und die Messziele tragen den vorgeschlagenen Aufbau bereits.

**Übergabe:** F-1 bis F-4 an Planner und Architect zur Nachschau. Die Umsetzung und ihre Laufzeitnachweise folgen.
