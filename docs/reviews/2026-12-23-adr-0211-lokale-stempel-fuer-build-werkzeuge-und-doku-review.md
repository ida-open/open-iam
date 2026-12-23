# Review-Report: ADR-0211, lokale Stempel für Build-Werkzeuge und Dokumente — 2026-12-23

**Review-Art:** Design — vorgeschlagene Entscheidung mit Entwurf für die Spezifikation, vor der Vorlage.

**Gegenstand:** [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md) (`Proposed`) in
`4c9be57ad`, Zweig `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** Auftrag des Koordinators mit fünf Fragen; SPEC-054, SPEC-121, SPEC-487, SPEC-513, SPEC-542;
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3; `AGENTS.md` §3.6. Dass es diese Stempel
gibt, hat der Operator entschieden und ist nicht Gegenstand.

**Vorgehen:** Gelesen sind `build-tools-verify.sh`, `gradle.sh`, `repo.mk`, `doc-gate.mk`, `d-check.mk`,
`.d-check.yml` und der Push-Hook. Ausgeführt sind:

- `build-tools-verify.sh`, davor und danach ein Verzeichnis aller Werkzeugdateien;
- die Zeile mit `private` aus der ADR in einer Wegwerfkopie, mit `make -n` und einem Lauf von d-check;
- die Hilfe und der Dateityp von d-check.

L1 bis L13 gibt es noch nicht; ihre Herstellbarkeit ist hergeleitet.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das Merkmal der Build-Werkzeuge ist unvollständig. Die Prüfung ruft `gradle.sh version`. Das bricht ab, wenn in `.cache-gradle/` ein Init-Skript oder eine `gradle.properties` liegt oder `.cache-gradle` ein Verweis ist. Keine dieser Dateien liegt im Repository oder in der Distribution, also bliebe die Prüfung nach dem Stempel grün, wo sie heute rot ist. Es fehlt auch der Modus der Repo-Dateien: `gradlew` ohne Ausführbit startet nicht | `tools/repo/gradle.sh`; SPEC-513 Nr. 5 | Entscheidung Nr. 3; Entwurf Nr. 11 | ja, gestellte Datei | Eingang eines Stempels fehlt |
| F-2 | MEDIUM | Welche Repo-Dateien zählen, sagt der Text nur als „jede Datei, die die Prüfung liest oder ausführt“. L3 prüft drei davon. Es sind mehr, darunter die `gradle.properties` der Wurzel. Genau diese Datei fehlte schon einmal in einer Eingangsliste (`BEO-ALL/eingang-eines-stempels-fehlt`). Gleiche Klasse wie F-1, deshalb vollständige Liste und ein Fall je Eintrag | wie F-1 | Entwurf Nr. 11; L3 | ja, Mutation je Eintrag | Eingang eines Stempels fehlt |
| F-3 | MEDIUM | L12 findet seine Mutation „`private` entfällt“ nicht. Ohne `private` erbt `d-check-verify` den Wert allein, wenn es als Vorbedingung von `docs-check-host` läuft. `make -n d-check-verify` für sich nennt weiter das echte Programm; in der Wegwerfkopie so beobachtet | Probe in der Wegwerfkopie | Fitness Function L12 | ja, `make -n` | Mutation macht den Fall nicht rot |
| F-4 | LOW | Der Entwurf nimmt den lokalen Stempel von den Sätzen 2 bis 10 aus, also auch von Satz 7. Damit sagt nichts mehr, welchen Status ein übernommenes Ergebnis hat | SPEC-121 Nr. 2; SPEC-513 Nr. 7 | Entwurf Nr. 11 | ja | Status nicht genannt |
| F-5 | LOW | `make lokaler-stempel-probe` läuft in jedem `make gates` und wird nie übernommen. Ihre Dauer steht nirgends, auch nicht unter den Konsequenzen. Sie kann die Ersparnis von rund 10 s teilweise aufbrauchen | Anlass der ADR | Konsequenzen | ja, Messung | Preis nicht genannt |
| F-6 | LOW | Ein Werkzeug mit anderem Inhalt bei gleicher Größe und Änderungszeit ist als Grenze hingenommen. Die Zeit der Statusänderung (ctime) schließt den Fall fast ganz und kostet nichts extra. Sie blieb über einen Lauf der Prüfung gleich | Auftrag: Austausch bei gleichem Pfad | Entscheidung Nr. 3 | ja | vermeidbare Grenze |
| F-7 | LOW | L2 nennt weder Rechte noch Art einer Werkzeugdatei, obwohl beide zum Merkmal gehören. Ein Programm ohne Ausführbit hätte keinen Fall | Entscheidung Nr. 3 | L2 | ja | Merkmal ohne Fall |
| F-8 | INFO | „Der Bau gehört in dieselbe Übernahme“ liest sich als Pflicht. Die Bündelung spart einen Volllauf samt E2E, ist aber technisch nicht nötig. Der Bau zu [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) hat Vorrang und darf nicht auf diese ADR warten | slice-700 §4 | Bündelung | ja | Kopplung zu stark |

## Wortlaut

**F-1, F-2 und F-6**, Entwurf SPEC-513 Anm. 6 Nr. 11, der Satz zum Merkmal der Build-Werkzeuge:

> **Merkmal der Build-Werkzeuge:** Modus und Inhalt von `tools/repo/build-tools-verify.sh`, dem Skript des Stempels,
> `tools/repo/tool-pins.txt`, `tools/repo/gradle.sh`, `gradlew`, jeder Datei unter `gradle/wrapper/`,
> `gradle/jvm-targets.properties`, `gradle.properties` der Wurzel und jeder Datei unter `.mvn/`, falls es sie gibt; je
> Verzeichnis eines Werkzeugs aus `tools/repo/tool-pins.txt` und für die Gradle-Distribution der aufgelöste Pfad und je
> Datei darin Name, Art, Rechte, Größe, Änderungszeit und Zeit der Statusänderung; dazu, ob `.cache-gradle` ein Verweis
> ist, und die Namen von Init-Skripten und `gradle.properties` darin, die `tools/repo/gradle.sh` abweist. Liest die
> Prüfung eine weitere Datei, kommt sie mit derselben Änderung in diese Liste.

Entscheidung Nr. 3 der ADR nennt dasselbe in Kurzform:

> Modus und Inhalt der Repo-Dateien, die die Prüfung liest oder ausführt; die geschlossene Liste führt die
> Spezifikation. Dazu je Werkzeugverzeichnis und für die Gradle-Distribution der aufgelöste Pfad und je Datei Name, Art,
> Rechte, Größe, Änderungszeit und Zeit der Statusänderung, und was `tools/repo/gradle.sh` in `.cache-gradle/` abweist.

Die Grenze heißt an beiden Stellen dann „bei gleichem Namen, gleicher Größe und gleichen Zeiten“.

**F-2**, Zeile L3:

| Nr. | Fall | Erwartet | Rote Mutation |
|---|---|---|---|
| L3 | Je Repo-Datei der Liste ein geänderter Inhalt; `gradlew` ohne Ausführbit; in `.cache-gradle/` je ein Init-Skript und eine `gradle.properties` | Die Prüfung fährt, je Fall | je Eintrag: er entfällt aus dem Merkmal |

**F-3**, Zeile L12:

| Nr. | Fall | Erwartet | Rote Mutation |
|---|---|---|---|
| L12 | `make -n docs-check-host` im echten Baum | Die Ausgabe nennt für die Dokuprüfung den gestempelten Aufruf und für `d-check-verify`, das davor läuft, das abgelegte Programm | `private` entfällt; die Zeile in `repo.mk` entfällt |

**F-4**, nach „Die Sätze 2 bis 10 gelten für ihn nicht.“:

> Ein übernommenes Ergebnis ist `PASS` nach SPEC-121 Nr. 2 mit Herkunft, kein `SKIPPED`: Beleg ist der beobachtete Lauf
> mit gleichem Merkmal.

**F-5**, Konsequenzen:

> Negativ: `make lokaler-stempel-probe` fährt in jedem `make gates`. Der Bau misst ihre Dauer; liegt sie über 2 s, wird
> sie Teil des Fixture-Satzes `fixtures-stempel-probe`, mit den neuen Skripten als Eingang in SPEC-513 Anm. 6 Nr. 3.

Die Grenze von 2 s ist ein Vorschlag; der Architect kann sie anders setzen.

**F-7**, L2, Fall und Mutation ergänzen:

> Programm ohne Ausführbit; Datei durch einen Verweis ersetzt — Rechte oder Art entfällt aus dem Merkmal

**F-8**, Bündelung, letzter Satz:

> Der Bau geht möglichst mit dem von [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) in
> dieselbe Übernahme auf `main`; dann fällt dieser Preis einmal an. Der
> Bau von [ADR-0210](../plan/adr/0210-keine-stichprobe-ueber-gueltige-stempel.md) wartet nicht darauf.

## Antworten

- **Eingänge der Dokuprüfung: vollständig.** Der ganze Baum samt Modus zählt, dazu das Programm. d-check ist ein
  statisch gebundenes Programm, und die aktiven Module lesen nach der Konfiguration kein git. Ignorierte Dateien nennt
  die ADR als Grenze.
- **Eingänge der Werkzeugprüfung: nein**, siehe F-1 und F-2. Den Austausch eines Werkzeugs bei gleichem Pfad erkennt das
  Merkmal über Größe und Zeit, mit F-6 auch bei gleicher Größe und Änderungszeit.
- **Push-Hook:** Der Stempel lässt nichts durch, was die Prüfung am selben Stand abweist, außer bei der genannten
  Grenze. Der Hook verlangt weiter einen sauberen Baum, und `d-check-verify` fährt immer.
- **SPEC-513 und [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md):** verträglich. Die Stempel
  liegen außerhalb von `stempel/`, `make stempel-check` sieht sie
  nicht, und die Teilablösung trifft allein Nr. 3. Offen ist der Status (F-4).
- **L1 bis L13:** herstellbar. L12 braucht die andere Form (F-3), L2 und L3 brauchen weitere Fälle.
- **Bündelung:** `repo.mk` ist nötig. Jede Stelle, an der sich der Aufruf ändern lässt, ist eine `*.mk` und gehört zum
  Rahmen. Der Volllauf samt E2E fällt also in jedem Fall an; gemeinsam mit slice-700 nur einmal (F-8).

## Negativbefunde

- Die Zeile mit `private` wirkt wie beschrieben, und d-check blieb mit ihr in der Wegwerfkopie ohne Befund.
- Ein Lauf der Werkzeugprüfung ändert keine Datei des Merkmals, auch nicht in der Gradle-Distribution. Der Stempel
  kommt also zustande.
- Die Lockerung ist nach `AGENTS.md` §3.6 durch diese ADR gedeckt.
- Die Regel „kein inhaltliches Gate vor den Werkzeugprüfungen“ aus SPEC-487 bleibt.
- `stempel/` zählt mit Pfad und Modus; das genügt für die Verweise der Dokumente.
- Decken-Regel eingehalten: Der Entwurf nennt in der Spezifikation weder ADR noch Slice.

## Verdikt

**Vorlagereif: noch nicht.** Vor der Vorlage gehören F-1 bis F-3 in den Text, der Wortlaut liegt vor. Danach ist sie
vorlagereif, eine weitere Runde ist nicht nötig. F-4 bis F-8 blockieren nicht.
