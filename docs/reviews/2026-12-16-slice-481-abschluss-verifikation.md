# Verifikation zu Slice 481 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** Slice 481 mit Anspruchsbasis `3ec2da7dd71ba794245669453d2559c616d0294b`,
korrigiertem Quellstand `58daaa8997c764bffaf19d6fb167b20fe36bec1b`,
E2E-Stand `dadc3b1b01ea855d9cce694ffa7bb85ae721ebad`
und Gate-Stand `b439b059abea1bb719bb15f9cb5791891dff6dd2`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 481 §1–3 und §5–7 sowie
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich).
- SPEC-255 Nr. 2 bis 5, SPEC-256, SPEC-542 Anm. 10 und SPEC-545.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

| Zusage | Nachweis |
|---|---|
| Happy · erneuter Start mit gleichen Typen | Die Probe baut eine neue Typregistrierung für den unveränderten V1-Stand auf und startet die Referenzkomposition gegen dieselbe PostgreSQL-Datenbank. Der Schemaport liest Version und Snapshot. Versionsgleichheit, kanonische Bytes und der leere Änderungsbericht sind separate Orakel. |
| Happy · neues nullbares Feld | V2 startet mit einem neu deklarierten optionalen Feld. Der Schemaport liefert die neue Version. Der Komparator liefert genau den kompatiblen Zusatz des erwarteten Felds. Beide kanonischen Bytefolgen werden nach dem Vergleich erneut gelesen. |
| Negative · inkompatibler Start | Das alte Schema wird einmal installiert. Nach zwei fachlichen Schreibständen startet der reguläre V3-Aufbau auf derselben Datenbank. Das hinzugefügte Pflichtfeld und der exakte inkompatible Änderungsbericht unterscheiden den zurückgegebenen Snapshot vom V1-Stand. |
| Negative · Altschema und Bestand | Die Probe vergleicht den geordneten öffentlichen Spalten-, Constraint- und Indexkatalog und die physischen Zeilen des Fixture-Objekts samt Historie. Unabhängig davon liest die V1-Projektion den vollständigen Altwert und beide Historienwerte vor und nach V3. |
| Umfang und Sensoren | Der Testdiff ergänzt eine Durchstichdatei, Sensorindex und Beschreibung. Die Komposition liefert die Snapshots, der Komparator prüft den Felddiff auf diesen Eingaben. Die Katalogzuordnung E2E-030 und der vollständige Lifecycle-Port liegen außerhalb der zwei Akzeptanzfälle. |

## Matrix, Integration und Stempel

Der native Vorlauf auf `05574d79a` endete um 20:10:07 MEZ mit Exit 0.
Der Vertragsbericht meldet 558 bestandene Fälle. Fünf Integrations- und Generator-Einheiten
meldeten PASS, darunter die regulär gefahrene Stichprobe des Archivgenerators.
Der native PostgreSQL-Stempel mit Eingangshash
`3d4ff7e0bfb72f5af769cdabc50dec8d27118e9bcd81a4f3307a871a2c9c00ff`
passt zum Eingang und wurde übernommen.

Der Matrix- und Stempellauf endete um 20:10:39 MEZ mit Exit 0.
`make spec-abdeckung` meldete 2.376 Fälle mit Kennung, 488 Festlegungen
ohne Nachweis und null Befunde. Die erzeugte Matrix ist bytegleich mit
`3cb403b9b`. Gegenüber der Anspruchsbasis verlässt genau je ein Happy- und
Negative-Eintrag zu
[LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
die Liste ohne Nachweis. Die Fallliste führt beide als E2E mit Status `nicht bewertet`.
Beide Zuordnungen brauchen die getrennten JUnit-Belege der tatsächlich gelaufenen Fälle.
`make stempel-check` meldet gültige Stempel und führt keine offene Integrations- oder Generator-Einheit.

Der erneute Lauf mit der korrigierten Fixture auf `58daaa899` endete um 20:24:34 MEZ mit Exit 0.
Die Protokolle melden die Referenzanwendung auf JDK 21 und 25 als gelaufen und bestanden.
`dadc3b1b0` übernimmt die drei vom Lauf geschriebenen Dateien für diese Prüfeinheiten
einschließlich des Abdeckungsbelegs. Die korrigierte Fallliste ist bytegleich mit der vorigen.
Matrix und Stempelprüfung liefern dieselben Befunde.

## Eingebettete Fälle und Gegenproben

Der erste eingebettete Lauf auf `3cb403b9b` endete um 20:22:36 MEZ mit Make-Exit 2.
Beide neuen Fälle meldeten `BlfException` am Schemaport-Aufruf. Die JUnit-Berichte
nennen die Korrelationskennung nach SPEC-042 h), und der Stack lokalisiert die
Formprüfung vor der Berechtigungsprüfung. Der Fixture-Caller verwendete
`schema-restart`, während die Komposition in der Voreinstellung UUID erwartet.
Die erste statische Verifikation hatte diese Eingabe übersehen.
`58daaa899` setzt im Fixture-Caller eine UUID in Standardform.
Der Änderungsdiff umfasst allein diese Fixture-Zeile. Die Standardprüfung des Schemaports,
die Autorisierung mit aktivem Mandanten und die fachlichen Orakel sind im E2E-Fall gebunden.

`make e2e-embedded` endete auf dem sauberen `dadc3b1b` um 20:30:56 MEZ mit Exit 0.
Die archivierte eingebettete JUnit-Ablage enthält 43 Suiten und 174 bestandene Fälle.
In `SchemaRestartDurchstichTest` sind damit beide Matrixzuordnungen als bestandene Methoden belegt.
Für den vollständigen eingebetteten Lauf gab es keine übersprungenen Tests, Failures oder Errors.
Der archivierte Artefakt-Hash `8867e8880fa1138212cb6ae5fbe6fd7259cf45158795561e1a88afc5f18186ed`
stimmt mit dem unabhängig über den sauberen Lieferworktree ermittelten Hash überein.

`make keycloak-e2e-embedded` startete nach dem eingebetteten Lauf und endete um 20:33:32 MEZ mit Exit 0.
Die archivierten JUnit-Suiten belegen zwölf bestandene Keycloak-Fälle und einen bestandenen Ganzer-Weg-Fall,
jeweils ohne Skip, Failure oder Error. Beide `lauf.tsv` nennen `dadc3b1b`, denselben Artefakt-Hash und den
sauberen eingebetteten Lauf. Die E2E-Pflichtläufe und ihre Belegführung gehören zur Closure.

Die getrennte Gegenprobe auf `58daaa899` endete um 20:39:21 MEZ mit Make-Exit 2. Das archivierte
Laufmanifest bindet den Exit 1 des eingebetteten Runners an den Arbeitsbaum mit der Änderung (`sauber nein`).
Die Änderung umfasst zwei Eingriffe in die Versuchsdaten. Die JUnit-Ablage enthält 174 Fälle, davon genau zwei
`AssertionFailedError`, null Errors und null Skips.

| Kriterium | Eingriff und beobachtetes Orakel |
|---|---|
| Happy | Der V1-Neustart erhält den tatsächlich anderen gültigen Typstand V2. Das Versionsorakel an `SchemaRestartDurchstichTest.kt:64` erwartet den Hash mit Anfang `433fbf7a` und erhält den abweichenden Hash mit Anfang `4b2ce051`. |
| Negative | Der bisherige V1-Store schreibt nach dem V3-Start Fassung 3 für das synthetische Testobjekt. Der physische Vorher-/Nachher-Vergleich an `SchemaRestartDurchstichTest.kt:114` enthält im Soll die zweite und im Ist die dritte Fassung. Der tatsächliche Datensatz und die Historie machen den Unterschied sichtbar. |

## Lieferstand und Verdikt

`make gates` endete auf `3cb403b9b` um 20:15:41 MEZ mit Exit 0.
Für die Verifikation des korrigierten Stands gilt der nachfolgende Lauf auf `b439b059`.

Der einzige Diff zwischen E2E-Stand und `b439b059` präzisiert `harness/sensors/durchstich.md`.
Er benennt den öffentlichen Schemaport als Lieferant der Snapshot-Versionen und den Fallvergleich
als Träger des Felddiffs. Die Markdown-Änderung fällt unter die Ausnahme nach SPEC-542 Anm. 10 Nr. 6 b).

`make gates` endete auf `b439b059` um 20:37:52 MEZ mit Exit 0. Der Gate-Stempel nennt exakt
`b439b059abea1bb719bb15f9cb5791891dff6dd2`. Der Lieferworktree war beim Abgleich sauber.
Die Doku-Prüfung meldet null Befunde, die Abdeckungsprüfung 22 Module oberhalb oder auf ihrer Untergrenze
und die Vertragsprüfung 558 bestandene Fälle. `make stempel-check` bestätigt seine Selbstprobe und gültige
Stempel für alle Integrations- und Generator-Einheiten. Damit sind die beiden zuvor eröffneten Befunde behoben.

**Verdikt.** Die Lieferbedingungen aus Slice 481 §2 sind erfüllt. Die beiden lokalen E2E-Fälle tragen genau
die zugeordneten Matrixkriterien. Die getrennten Gegenproben bestätigen die Empfindlichkeit beider Orakel.
Die Registersichtung und Risikoausgänge liegen im Closure-Entwurf vor. Die Prüfung von Anker, Folge-Slice
und Register bleibt der Wellen-Closure zugeordnet. Die Veröffentlichung kann auf dieser Basis erfolgen.
