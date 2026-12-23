# Review-Report: slice-702 Lokale Stempel für Dokuprüfung und Build-Werkzeuge — 2026-12-23

**Review-Art:** Code (Diff gegen Plan, ADR, Spezifikation und Hard Rules)

**Gegenstand:** `8b4a7a800..d09b62823`, Zweig slice-702

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** Plan von slice-702, [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md),
SPEC-513 Anm. 6 Nr. 1, 3, 10 und 11, SPEC-487 Anm. 4, der ganze Diff. Die Lücke zu
`gradle/gradle-daemon-jvm.properties` in Nr. 11 trägt der Architect nach; sie zählt hier nicht als Befund.

**Vorgehen:** Diff gelesen. In einem Wegwerfklon mit echtem d-check und den echten Werkzeugen beide Prüfungen, die neue
Probe, 10 Mutationen und eigene Gegenfälle gefahren; die von d-check geöffneten Dateien mit `strace` gegen das Merkmal
gehalten. Nicht gefahren: `make stempel-probe` als Ganzes, `make gates`, `make integration-test`, E2E.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Liegt im Arbeitsbaum ein weiteres git-Repository, nennt `git ls-files` nur sein Verzeichnis, nicht seine Dateien; d-check liest sie aber. Nach einem kaputten Link in einer Datei darin übernahm `make docs-check-host` weiter `PASS`, das Programm selbst war rot. Ein Push geht so nicht durch: Das Verzeichnis ist unversioniert, und der Hook verlangt einen sauberen Baum. | SPEC-513 Anm. 6 Nr. 11: Inhalt jeder neuen, nicht ignorierten Datei | `tools/repo/lokaler-stempel.sh`, `merkmal_docs` | ja, eigener Fall | Merkmal erfasst einen gelesenen Eingang nicht |
| F-2 | LOW | Ein Verweis ins Leere unter `.cache-gradle/init.d/` lässt `gradle.sh version` rot enden, `make build-tools-verify` übernimmt trotzdem: Das Merkmal prüft mit `-e`, `gradle.sh` dort mit `compgen -G`. | SPEC-513 Anm. 6 Nr. 11: Namen, die `gradle.sh` abweist | `tools/repo/lokaler-stempel.sh`, `merkmal_build_tools` | ja, eigener Fall | wie F-1 |
| F-3 | INFO | Verlinkt ein Dokument ein leeres Verzeichnis und fällt dieses weg, bleibt die Übernahme; git führt keine leeren Verzeichnisse. Der genannte Text der Grenze deckt das nicht. | eigener Lauf | SPEC-513 Anm. 6 Nr. 11, Grenze | ja, eigener Fall | wie F-1 |

F-1 bis F-3 sind eine Klasse: Das Merkmal kennt weniger, als die Prüfung liest. Für d-check habe ich deshalb die ganze
Liste der geöffneten Dateien geprüft: Im sauberen Baum liest es keine Datei des Arbeitsbaums, die im Merkmal fehlt.
Kein Befund blockiert.

## Vorschlag je Befund

**F-1:** In der Schleife von `merkmal_docs`, nach dem Zweig für Verweise; das Merkmal ist dann nicht bildbar, und die
Prüfung fährt. Dazu ein Fall in L4 mit einem Repository samt Commit im Baum.

> `elif [ -d "$pfad" ]; then return 1`

**F-2:** In der letzten Schleife von `merkmal_build_tools`, dazu ein Fall in L3:

> `[ ! -e "$pfad" ] && [ ! -L "$pfad" ] || printf 'abgewiesen %s\0' "$pfad"`

**F-3:** Ergänzung der Grenze, wenn der Architect Nr. 11 ohnehin ändert:

> und ein leeres Verzeichnis, das ein Dokument verlinkt

## Antworten

1. **Gültig trotz Änderung:** Allein F-1 bis F-3 und die in der Spezifikation genannten Grenzen. Neue Dateien, gelöschte
   Dateien, Modus, Verweise, `git`-Umgebung des Push-Hooks und Gradle-Distribution sind erfasst. `PATH` und die
   JVM-Optionen der Umgebung ändern nichts: Die Prüfung ruft die Werkzeuge über ihren Pfad und entfernt die Optionen.
   Eine neue Datei, die `.git/info/exclude` nennt, bleibt unbemerkt; das ist die genannte Grenze zu ignorierten Dateien.
2. **Rot, abgebrochen, gleichzeitig:** Der alte Stempel fällt vor dem Lauf. Nach Exit 1 und 2 und nach einem Abbruch mit
   `TERM` lag keiner. Ändert sich eine Datei während des Laufs, entsteht keiner; geschrieben wird in einem Zug. Zwei
   Restfälle folgen aus der Spezifikation: eine Datei, die während des Laufs geändert und genau zurückgesetzt wird,
   und zwei gleichzeitige Läufe mit gleichem Merkmal, von denen einer grün und einer rot endet. Beide verlangen
   gleichzeitiges Arbeiten in einem Baum, das `AGENTS.md` §6 ausschließt.
3. **`make docs-check` und Push:** `make docs-check` ruft weiter das abgelegte Programm und übernimmt nie. Der Push ruft
   `make docs-check-host` und darf nach Nr. 11 übernehmen; weil er einen sauberen Baum verlangt, trifft F-1 ihn nicht.
   Der Stempel liegt unter `.harness/state/`, ist ignoriert und nicht versioniert.
4. **slice-700:** `plan`, `integration` und `satz` sind unverändert. In `stempel.sh` kommt allein der neue Satz mit
   Laufskript und Eingängen nach Nr. 3 dazu, in `stempel-probe.sh` seine Einträge in den Listen. Mein Verdikt dort gilt.
5. **Dauer:** Ja, siehe unten.

**Beschleunigung der Übernahme, kein Befund:** Die meiste Zeit kostet die Schleife je Datei in der Shell, nicht das
Lesen. Ein Entwurf ohne Schleife brauchte 0,31 bis 0,35 s statt 0,75 bis 0,95 s bei gleichen Angaben:

- Menge wie heute, abzüglich `git ls-files -d -z`, mit `comm -z` gebildet
- `xargs -0 stat --printf '%f %N\0'` für Modus, Pfad und Ziel eines Verweises
- `find -files0-from <menge> -maxdepth 0 -type f ! -path 'stempel/*' -print0 | xargs -0 sha256sum -z`

`find -files0-from` gibt es bei GNU ab 4.9; das Inventar müsste die Version nennen. Allein `%N` statt `readlink` bringt
nichts. F-1 muss dabei erhalten bleiben, etwa über einen Abbruch bei einem Eintrag der Art Verzeichnis. Wer das umsetzt,
fährt danach die Probe mit ihren Mutationen. Es lohnt sich nur, wenn die Übernahme oft einzeln gerufen wird.

## Mutationen

Unverändert endet die Probe mit 152 Fällen ohne Abweichung. Jede dieser Mutationen des Skripts macht sie rot:
Zeit der Statusänderung entfällt (1 Fall), jeder Stempel gilt (76), Vergleich nach dem Lauf entfällt (2), alter Stempel
bleibt (20), `git`-Umgebung bleibt (1), Modus entfällt (2), Prüfsumme von d-check entfällt (1), Inhalt unter
`stempel/` zählt (1), neue Dateien fehlen (2), leeres Merkmal gilt (6).

## Negativbefunde

- `AGENTS.md` §3.1: Das Inventar nennt das genutzte Verhalten von `find`, `stat` und `touch`.
- `AGENTS.md` §3.6: Die Übernahme steht in der angenommenen ADR; weitere Prüfungen bekommen keinen lokalen Stempel.
- `AGENTS.md` §3.8: Der Diff ändert keine Datei unter `stempel/`.
- `harness/mk/doc-gate.mk` ist unverändert. `private` hält den Aufruf am Rezept von `docs-check-host`.
- Texte in `harness/` und `docs/developer/` stimmen mit dem Verhalten überein.

## Verdikt

**Annehmbar: ja, ohne Auflage.** F-1 und F-2 sind je eine Zeile und ein Fall und gehören am besten noch in diesen Slice,
vor den gemeinsamen Läufen, weil sie den Stempel der Probe ungültig machen. Eine Nachschau braucht es dafür nicht.
