# Review-Report: slice-316 — 2026-12-30, Nachschau

**Review-Art:** Gezielte Nachschau am Korrekturdiff zu F-1 bis F-6 des ersten Code-Reviews.

**Gegenstand:** slice-316-explizite-archivabschaltung-anbinden, Stand nach Planabgleich und Korrektur
„Bei jedem aktiven Start die Kennung an der bestehenden Kette prüfen“. Gemeinsamer Vorfahr auf
`main` ist `f83995433`. Der Vergleich umfasst die Git-Bäume `64a22ea18f12dfa92672b1b4175b8157e3adf5e9`
und `2becd5c81ad51b76f7e89e038d3a176194c20d32`. Der zweite Baum ist der geprüfte Lieferstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Erstbericht slice-316 vom 30. Dezember, Plan §§1 bis 3, Übergabe nach der Korrektur,
  `AGENTS.md` §§3 und 4, `.claude/commands/implement-slice.md` Schritte 18 bis 22.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  ARC-097, ARC-102, ARC-103, TB-15 und SEC-70. Die Suche nach `INSTALLATION_ID`,
  `PORT_NOT_CONFIGURED`, `ARCHIVE_CONFIGURATION_INVALID`, `Ablage` und `Abschaltung` betrifft insbesondere
  SPEC-120, SPEC-352, SPEC-354, SPEC-411 Nr. 10, SPEC-428 Nr. 3 und 4 sowie E2E-029.
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und 5,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Findings

Keine neuen Befunde im Korrekturdiff. Die folgende Tabelle ordnet jedem Erstbefund den geprüften Ausgang zu.

| Erstbefund | Ausgang | Gegenstand und Beleg |
|---|---|---|
| F-1 HIGH | behoben | `ArchiveState.enable` ruft `requireInstallationBinding(tx)` vor der Abfrage `if (row != null)` auf. Damit prüft der gebundene Speicher Kennung und Wurzel auch bei fehlender Abschaltzeile. Die drei Gegenfälle umfassen die vorhandene Zeile, das Scheitern nach ihrem Entfernen und den erfolgreichen Wiederanschluss. |
| F-2 MEDIUM | behoben | In `BasiskompositionTest.kt` nennt die Folge A, A, B nur die Meldung, den Verweis und den Rückstand nach SPEC-411 Nr. 10 b) bis d). `KompositionsStartTest.kt` bindet den Fehlercode bei fehlender Bindung der Lesesicht an SPEC-120. Der Fall belegt diesen Code beim Aufruf der Fabrik. Die Ausleihzahl gehört zum lokalen Aufbau und liefert keine Aussage über den Zeitpunkt einer Pflichtportprüfung nach SPEC-428 Nr. 3. |
| F-3 HIGH | behoben | In `ArchivabschaltungPostgresTest.kt` tragen alle sechs Fälle die jeweilige Anforderung. Die Fallliste weist E2E-029, S4, M1/M2, S2 und S3 unter [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) aus. Das KDoc zu E2E-029 nennt die Ausnahme zur Mandantenlöschung. Der Restore mit Kettenprüfung steht unter [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a). Die Zuordnung passt jeweils zu den ausgeführten Schritten. |
| F-4 MEDIUM | behoben | `betrieb-restore.md` unterscheidet aktiven und abgeschalteten Betrieb vor dem Wiederanlauf und ohne Restore-Angabe. Die Anleitung nennt die Verantwortung für entfallene Löschungen und Sperren sowie die unveränderte Kennung bei jedem weiteren Start. `komposition.md` ordnet die zweite Datenbank dem aktiven Beispiel zu und grenzt den Ausfall von der Abschaltung ab. |
| F-5 LOW | behoben | In `LifecycleScenarios.kt` ist der Aufruf in der Schleife mehrzeilig. Die geänderten Hauptquellen unter `blf` und `iam` halten die Grenze von 120 Zeichen ein. |
| F-6 MEDIUM | behoben | `ArchiveSettingsTest.kt` prüft je Eingangsweg Verweise mit einem und mit 128 zulässigen Zeichen, das vollständige Alphabet sowie fehlende, leere, zu lange und unzulässige Verweise. Beide Eingangswege durchlaufen die Prüfung einzeln. |

### Gegenproben und Laufbelege

- Der eigene Archivabzug enthält die korrigierten Quellen auch nach der Zusammenführung. Der Vergleich
  der Korrektur mit dem Lieferstand zeigt in den Produkt- und Testquellen nur noch die parallel
  eingebundenen Prozessänderungen. `git diff --check` auf dem angegebenen Vergleich blieb ohne Befund.
- F-1 wurde an den Änderungen und JUnit-Berichten der beiden Läufe `f1red` und `f1green` geprüft. Auf
  dem bisherigen Produktcode fehlt die erwartete Abweisung mit `Andere` nach dem Lesefehler und nach
  erfolgreichem Wiederanschluss. Die Fehlerstellen im Bericht liegen in den beiden Aufrufen des gemeinsamen
  Gegenfalls. Auf dem korrigierten Stand bestehen beide, jeweils einschließlich des weiteren Starts mit `Werk`.
- Für F-6 kürzt `f6config` nur die Konfiguration auf 128 Zeichen. Beim Verweis mit 129 Zeichen fehlt die
  Abweisung. `f6policy` weist nur den alleinigen Codeeingang mit genau 128 Zeichen ab. Der zulässige Wert
  scheitert. In beiden Berichten trifft genau der Grenzfall, und in `f6green` bestehen alle vier Fälle der Klasse.
- Der Lauf von `make gates` im übergebenen Gesamtprotokoll endet mit Exit 0. Die Vertragsprüfung führt
  637 bestandene Fälle, die Matrix null Formbefunde. Der zusätzliche Lauf von `make e2e-embedded` mit Kennung
  `openiam-durchstich-4066040-20800` meldet eine saubere Kopie und Exit 0. Der JUnit-Bericht enthält sechs
  erfolgreiche Archivfälle ohne Auslassungen. Zwischen diesem Lauf und dem Prüfbaum ändern sich die
  Produkt- und Testquellen nicht. Die Nachschau stützt sich auf die gelieferten Läufe und den unabhängigen
  Quellenvergleich. Eigene JVM- oder Datenbankläufe erfolgten hier nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine` | Bindungsprüfung und Grenzfälle geprüft, ohne Befund |
| `blf/core/blf-security` und `blf/adapters/driven/blf-persistence-postgresql` | Aufruf und Wirkung der Lesung des Kettenkopfs geprüft, ohne Befund |
| `blf/testing/blf-testing` | Geänderter Vertragsaufruf geprüft, ohne Befund |
| `referenzanwendung/src/main` und `referenzanwendung/src/test` | Verdrahtung, JDBC-Probe, beide Wiederanschlussfälle und Tags geprüft, ohne Befund |
| `referenzanwendung/src/durchstich` | Zuordnung der sechs Fälle geprüft, ohne Befund |
| `docs/developer` und `docs/plan/planning` | Zuordnung und korrigierter Plan geprüft, ohne Befund |
| `docs/user` | Betriebsanleitung und Kompositionsbeispiel geprüft, ohne Befund |
| `harness` und `harness/sensors` | Index und Unit-Beschreibung geprüft, ohne Befund |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen. Die sechs Klassen des Erstberichts bleiben dort erfasst.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-6 sind im geprüften Stand behoben.

**Übergabe:** Der Stand kann in die unabhängige Verifikation gehen. Die beiden E2E-Läufe an der Closure
bleiben gesondert nachzuweisen.
