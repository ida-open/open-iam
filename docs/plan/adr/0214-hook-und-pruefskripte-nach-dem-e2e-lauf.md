# ADR-0214: Hook- und Prüfskripte lösen nach den E2E-Läufen der Closure keinen zweiten Lauf aus

**Status:** Deprecated (nie angenommen, vom Operator verworfen)

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** teilweise, allein im Satz aus [Umfang der Ablösung](#umfang-der-ablösung):
[ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1, letzter Satz.

**Bezug:** [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme);
[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 b) und c)

**Schärft:** [`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 6 b) und
Nr. 11, [`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Satz 3

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

An der Closure eines Slice mit Auslöser laufen beide E2E-Targets auf dem Stand, der nach `main` geht. Ändert sich danach
eine Datei außerhalb der Ausnahme (`docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, Markdown), laufen sie erneut
([ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1). Das trifft auch eine Änderung, die
kein E2E-Lauf bemerken kann: ein Satz im Hook `.githooks/pre-push` oder in dessen Probe. Der Stop-Hook unter `.claude/`
liegt schon in der Ausnahme, der Push-Hook mit derselben Aufgabe nicht.

Ein Durchgang beider Targets dauerte zuletzt 1082 s und 185 s, zusammen gut 21 Minuten (Closure vom 2026-12-23). Wie oft
allein ein solches Skript den zweiten Durchgang verlangt hat, ist nicht gezählt.

Was die E2E ausführen, ist am Bestand geprüft: Von den Skripten der beiden Targets aus führen die Nennungen zu insgesamt
39 Skripten unter `tools/`, vor allem über `tools/repo/gradle.sh` und `tools/repo/stempel.sh`. Die sechs Dateien der
Liste in Nr. 2 sind nicht darunter, und weder die Referenzanwendung noch die Build-Dateien nennen sie.

## Entscheidung

Wir wählen **eine geschlossene Liste einzelner Dateien, die ein Gate gegen den Bestand hält** (Option B).

1. **Regel.** Ändert sich nach den E2E-Läufen der Closure bis zum Merge nach `main` außer Dateien der Ausnahme allein
   der Inhalt von Dateien der Liste, gelten die Läufe weiter. Das gilt auch, wenn die Änderung mit einem Merge von
   `main` kommt. Die Closure-Notiz nennt den Commit der Läufe und die danach geänderten Dateien der Liste. `make gates`
   bleibt auf dem neuen Stand Pflicht.
2. **Liste.** Sie steht in `tools/repo/e2e-report/ohne-e2e.txt`, ein Pfad je Zeile, ohne Muster und ohne Verzeichnisse:
   - `.githooks/commit-msg`
   - `.githooks/pre-push`
   - `tools/harness/commit-msg-traceability.sh`
   - `tools/repo/compose-pin-check.sh`
   - `tools/repo/doku-weg.sh`
   - `tools/repo/pre-push-probe.sh`
3. **Aufnahme.** Eine Datei darf auf die Liste, wenn sie ein Hook oder ein Prüfskript ist und den Abgleich nach Nr. 4
   besteht. Ob sie ein Hook oder Prüfskript ist, hält das Review. Eine Aufnahme nach diesem Maßstab braucht keine neue
   ADR.
4. **Abgleich.** `make e2e-report-selbsttest` hält die Liste in jedem Lauf gegen den Bestand, ungestempelt, neben dem
   Abgleich der erwarteten Läufe. Jeder Eintrag
   - ist eine versionierte reguläre Datei unmittelbar unter `.githooks/` oder ein `*.sh` unter `tools/repo/` oder
     `tools/harness/`;
   - wird mit seinem Dateinamen nirgends genannt, auch nicht in einem Kommentar: in keinem Skript, das die E2E
     erreichen, in keiner Datei unter `referenzanwendung/` und `referenzanwendung-typen/` und in keiner Datei des
     Rahmens außer `Makefile` und `*.mk`. Erreicht sind die Skripte, die die Rezepte der E2E-Targets in `repo.mk`
     nennen, und jedes `*.sh` unter `tools/`, dessen Dateiname in einem erreichten Skript steht. Dazu gehört auch das
     Skript des Abgleichs; es nennt deshalb keinen Eintrag selbst.
5. **Im Zweifel fährt der Lauf.** Fällig ist er für jede Datei, die weder in der Ausnahme noch auf der Liste steht, für
   eine gelöschte, umbenannte oder hinzugekommene Datei der Liste, für einen geänderten
   Dateimodus und bei rotem Abgleich. Es gilt die Liste am Commit der E2E-Läufe; eine Änderung der Liste selbst macht
   den Lauf fällig.
6. **Gemeinsam eingebundene Skripte** stehen nie auf der Liste. Nutzen Prüfung und E2E dasselbe Skript, etwa
   `tools/repo/stempel.sh`, `tools/repo/gradle.sh` oder `tools/harness/working-tree-hash.sh`, erreicht der Abgleich es.
   Bindet ein E2E-Skript später eine gelistete Datei ein, wird `make gates` rot, bis der Eintrag entfällt.
7. **Lockerung.** Das ist eine Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. Auslöser,
   Welle-Closure und Release bleiben, wie sie sind.

## Umfang der Ablösung

Alles hier nicht Genannte gilt fort.

| Stelle | Ausgang |
|---|---|
| ADR-0112 Nr. 1, „Ändert sich danach bis zum Merge nach `main` mehr als Dateien der Ausnahme … laufen sie erneut.“ | gilt fort, ergänzt um die Liste nach Nr. 1 und 2 |
| ADR-0112 §Folgen für die Spezifikation, derselbe Satz in Nr. 6 b) | abgelöst durch [Entwurf der Spezifikation](#entwurf-der-spezifikation) |
| ADR-0112 Nr. 2 (Beleg) | gilt fort; die Notiz nennt zusätzlich die geänderten Dateien der Liste |
| ADR-0103 (`Proposed`), Nr. 2 | verweist auf ADR-0112 Nr. 1; bei ihrer Annahme gilt diese ADR mit |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — wie bisher | Keine Liste, kein Bau | Ein Satz in einem Hook kostet gut 21 Minuten, ohne dass der Lauf ihn bemerken kann |
| **B — geschlossene Liste, von einem Gate gehalten (gewählt)** | Aus `git diff` und der Liste nachrechenbar; eine neue Datei ist von selbst nicht ausgenommen; ein später eingebundenes Skript fällt in `make gates` auf | Eine Liste und ein kleiner Abgleich sind zu bauen; ein Prüfskript, das ein erreichtes Skript nur nennt, bleibt draußen |
| C — abgeleitet: Ausgenommen ist jedes Skript, das die E2E nicht erreichen | Keine Pflege | Übersieht die Ableitung einen zusammengesetzten Namen, entfällt ein nötiger Lauf still, auch für jede neue Datei; auch die Skripte für Upgrades wären ausgenommen |
| D — nach den Läufen gelten nur noch die Auslöser aus `SPEC-542` Anm. 10 Nr. 7 | Keine neue Liste | Auch geänderter Code in Kern und Adaptern, etwa aus einem Merge von `main`, verlangte keinen Lauf mehr; genau dafür läuft er auf dem Stand für `main` |
| E — Liste nur in der Spezifikation, gehalten vom Review | Kein Bau | Bindet ein E2E-Skript eine gelistete Datei später ein, bemerkt das niemand; `spec/` liegt in der Ausnahme, die Liste ließe sich also nach dem Lauf erweitern |

## Konsequenzen

- Positiv: Eine Korrektur an einem Hook oder einer gelisteten Prüfung nach den E2E-Läufen kostet noch `make gates`.
- Negativ, akzeptiert: Die Prüfskripte, die `tools/repo/stempel.sh` nennt, etwa `tools/repo/umzugsbilanz.sh` und
  `tools/repo/solid-check.sh`, lösen den Lauf weiter aus. Grund: Der Abgleich bleibt so eine Textsuche ohne Deutung.
- Negativ, akzeptiert: Die Textsuche sieht keinen zusammengesetzten Namen (`"$name.sh"`) und keine Voraussetzung eines
  E2E-Targets. Grund: Die Liste nennt sechs Dateien, die das Review einzeln liest, und die Welle-Closure fährt die E2E
  in jedem Fall.
- Der Laufnachweis der E2E nennt einen Hash über alle Dateien, auch die gelisteten. Er belegt den Stand des Laufs und
  ändert kein Ergebnis. `make e2e-report` verlangt weiter Läufe auf seinem eigenen Commit.
- Folgepflicht bei Annahme: Text aus [Entwurf der Spezifikation](#entwurf-der-spezifikation) mit Zeile in der Historie;
  Vermerk der Teilablösung im Index bei ADR-0112; ein Bau-Slice für Liste, Abgleich und
  [Texte außerhalb der Spezifikation](#texte-außerhalb-der-spezifikation). Bis er auf `main` liegt, gilt keine Datei als
  gelistet, und der Lauf bleibt fällig.

## Fitness Function

Die Fälle laufen in `tools/repo/e2e-report-selbsttest.sh` an gestellten Bäumen, Satz `fixtures-e2e-report-selbsttest`,
und damit in `make gates`, ohne Docker. Den Bestand hält der Abgleich davor in jedem Lauf.

| Nr. | Fall | Erwartet | Rote Mutation |
|---|---|---|---|
| H1 | Liste mit einem Hook und einem Skript, beide nirgends genannt | Exit 0 | — (Gegenprobe) |
| H2 | Das Skript eines E2E-Targets bindet einen Eintrag ein | Exit 1, nennt Eintrag und Skript | Abgleich ohne Suche in den Startskripten |
| H3 | Ein Skript, das erst ein anderes E2E-Skript ruft, nennt einen Eintrag, einmal allein im Kommentar | Exit 1 | Suche endet nach der ersten Stufe; Kommentare ausgenommen |
| H4 | Je ein Lauf: Eine Datei unter `referenzanwendung/`, eine unter `referenzanwendung-typen/` und eine des Rahmens nennt einen Eintrag | je Exit 1 | der jeweilige Ort fehlt in der Suche |
| H5 | Ein Eintrag fehlt im Baum, ist ein Symlink, ist nicht versioniert | je Exit 1 | Eintrag ohne Datei besteht |
| H6 | Ein Eintrag ist ein Verzeichnis, ein Muster, eine Datei eines Moduls oder die Liste selbst | je Exit 1 | Prüfung des Orts entfällt |
| H7 | Die Liste fehlt oder ist nicht lesbar | Exit 2 | fehlende Liste gilt als leer |
| Grenze, kein Gate | Nr. 1, 3 und 5: Die Closure vergleicht den Commit der Läufe mit dem Stand für `main` (`git diff --raw --no-renames`) und belegt es in der Notiz; das Review hält die Aufnahme | — | — |

## Entwurf der Spezifikation

Noch nicht übernommen; er landet mit der Annahme.

**SPEC-542 Anm. 10 Nr. 6 b)** — „Ändert sich danach bis zum Merge nach `main` eine Datei außerhalb der Ausnahme, laufen
sie erneut.“ wird:

> Ändert sich danach bis zum Merge nach `main` eine Datei außerhalb der Ausnahme, laufen sie erneut, außer es ändert
> sich außerhalb der Ausnahme allein der Inhalt von Dateien, die `tools/repo/e2e-report/ohne-e2e.txt` am Commit der
> Läufe nennt. Dann gelten sie weiter, und die Closure-Notiz nennt diese Dateien. Eine gelöschte, umbenannte oder
> hinzugekommene Datei, ein geänderter Dateimodus und eine Änderung der Liste selbst machen den Lauf fällig. Die Liste
> nennt einzelne Hooks und Prüfskripte, die kein E2E-Target ausführt oder als Eingang nutzt; ein gemeinsam eingebundenes
> Skript steht nie darauf.

**SPEC-542 Anm. 10 Nr. 11** — nach „b) die Slice-Closure mit ihrem Beleg, c) die Welle-Closure.“ neu:

> Die Liste nach Nr. 6 b) hält `make e2e-report-selbsttest` (SPEC-513 Anm. 6 Satz 3) gegen den Bestand; dass ein Eintrag
> ein Hook oder Prüfskript ist, hält das Review. Einen zusammengesetzten Dateinamen und eine Voraussetzung eines
> E2E-Targets sieht der Abgleich nicht.

**SPEC-513 Anm. 6 Satz 3** — nach „sind Fälle des Satzes.“ zum Abgleich der Läufe neu:

> Derselbe Abgleich hält `tools/repo/e2e-report/ohne-e2e.txt` (SPEC-542 Anm. 10 Nr. 6 b)), einen Pfad je Zeile. Jeder
> Eintrag ist eine versionierte reguläre Datei unmittelbar unter `.githooks/` oder ein `*.sh` unter `tools/repo/` oder
> `tools/harness/`. Sein Dateiname steht, auch in Kommentaren, in keinem erreichten Skript, in keiner
> Datei unter `referenzanwendung/` und `referenzanwendung-typen/` und in keiner Datei des Rahmens außer `Makefile` und
> `*.mk`. Erreicht sind die Skripte, die die Rezepte der E2E-Targets in `repo.mk` nennen, und jedes `*.sh` unter
> `tools/`, dessen Dateiname in einem erreichten Skript steht. Ein Verstoß ist Exit 1, eine fehlende oder nicht lesbare
> Liste Exit 2. Die Gegenproben dazu sind ebenfalls Fälle des Satzes.

**Gelesen und unverändert:** SPEC-542 Anm. 10 Nr. 7 (Auslöser): Keine gelistete Datei ist einer. SPEC-054 und SPEC-088
verweisen für die E2E auf Nr. 6 b). Der Doku-Weg in SPEC-054 ist eine andere, engere Menge.

**Historie, mit der Annahme:**

> | 2026-12-24 | Ändert sich nach den E2E-Läufen einer Slice-Closure allein der Inhalt gelisteter Hooks und Prüfskripte,
> gelten die Läufe weiter; `make e2e-report-selbsttest` hält die Liste gegen den Bestand (SPEC-542 Anm. 10 Nr. 6 b) und
> Nr. 11, SPEC-513 Anm. 6 Satz 3) |

## Texte außerhalb der Spezifikation

Diese Texte ändert der Bau im selben Commit wie das Skript.

| Datei | Was sich ändert |
|---|---|
| `harness/README.md` §Sensors, Zeile `make e2e-report-selbsttest` | Abgleich nennt beide Listen; Bindung an diese ADR |
| `harness/sensors/e2e-report.md` | Listenabgleich und Beispiele um die zweite Liste und H1 bis H7 ergänzt |
| `.claude/commands/implement-slice.md`, `.claude/agents/planner.md`, `.claude/agents/verifier.md` | Verweis auf ADR-0112 nennt diese ADR daneben |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn eine Welle-Closure oder eine spätere Slice-Closure einen Bruch der E2E findet, den die Änderung
einer gelisteten Datei verursacht hat (ein Fall; festgehalten in der Closure-Notiz des Laufs, der ihn findet), oder wenn
[ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 abgelöst wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | — |
| 2026-12-24 | Deprecated: vom Operator verworfen, ohne je angenommen zu sein | — |

**Vermerk (2026-12-24).** Der Operator hat die Entscheidung verworfen. Grund: Die Liste umfasst nur sechs Dateien, und
kein Fall ist belegt, in dem allein ein solches Skript einen zweiten E2E-Durchgang ausgelöst hat; Liste und Abgleich
lohnen dafür nicht. Der Entwurf der Spezifikation und der Bau entfallen.
[ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) gilt unverändert; die Teilablösung im Kopf ist
nie wirksam geworden, ebenso `Schärft:`. Die Nummer 0214 wird nicht neu vergeben.

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen entstehen
als neue ADR mit `Supersedes ADR-0214`.
