# Slice slice-124: `.viper.sh` vergleicht keine Version nach dem Ablegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-487` Anm. 4 — nur gelesen, nicht geändert.

**Verantwortlich:** w1 (Zweig slice-124)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das Skript `.viper.sh` folgt der Spezifikation: Es legt die Werkzeuge nach `tools/repo/tool-pins.txt` ab; die
gemeldete Version prüft allein `make build-tools-verify` (`SPEC-487` Anm. 4). Heute vergleicht das Skript nach dem
Ablegen selbst, an drei Stellen:

1. Nach dem Laden eines Werkzeugs: `have="$(version_of …)"` gegen die Pin-Version, sonst `die`.
2. Nach der Schleife: `linked_version` je Eintrag aus `checks` gegen die Pin-Version, über die Verknüpfung in `$bin`
   und ohne `JAVA_HOME`.
3. Danach, wenn `$bin` im `PATH` steht: `command -v` je Eintrag, sonst `die` mit „wird verdeckt von …“.

Der Kopfkommentar sagt dasselbe als Zusage („… die gepinnte Version meldet, kein anderes Programm im PATH sie verdeckt
…“).

**Entscheidung zur Idempotenz (hier getroffen):**

- **Bleibt:** der Vergleich *vor* dem Laden (`if [ "$(version_of "$name" "$dir")" = "$version" ]` → „vorhanden“,
  sonst laden). Er entscheidet, ob ein Werkzeug neu geladen wird, und trägt damit die Wiederholbarkeit des Laufs: ein
  abgelegtes Werkzeug mit passender Version kostet keinen Download. Er prüft nichts nach dem Ablegen und beantwortet
  keine Zusage, sondern „muss geladen werden?“. `version_of` bleibt dafür. Ein Verzeichnis mit falscher Version wird
  neu geladen und ersetzt.
- **Entfällt:** Nr. 1 (Vergleich nach dem Laden). Das Archiv ist gegen die SHA-256 des Pins geprüft, bevor es
  entpackt wird; die gemeldete Version stellt `make build-tools-verify` fest, und ein weiterer `viper`-Lauf lädt ein
  Verzeichnis mit anderer Version über den bleibenden Vergleich neu.
- **Entfällt:** Nr. 2 samt `linked_version` und samt der Liste `checks` (sie dient allein den Schleifen 2 und 3).
- **Entfällt:** Nr. 3, die PATH-Verdeckung (siehe §6: sie hat danach keinen Träger).
- **Bleibt, kein Vergleich:** der Hinweis auf stderr, dass `$bin` nicht im `PATH` steht, und der zu `JAVA_HOME`; beide
  melden, prüfen nichts und lassen den Exit unberührt. Ebenso bleiben `link`, die Verweigerung fremder Dateien in
  `$bin`, `d-check` (`--print-mk` gegen `d-check.mk`: Prüfung des abgelegten d-check, nicht der Pins aus
  `tool-pins.txt`, und von `SPEC-487` nicht berührt), `traeger-fetch`, `a-check-fetch`, `hooks-install` und
  `build-fetch`.

Der Kopfkommentar nennt danach die Zusage des Skripts (legt ab und verknüpft; Exit 0 heißt „abgelegt“, nicht „Version
geprüft“) und zeigt in der Kopplung auf `make build-tools-verify`. Die Schlussausgabe nennt `make build-tools-verify`
als den nächsten Schritt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Änderung der Spezifikation** — `SPEC-487` Anm. 4 steht mit dem Spec-Commit; der Code folgt.
- **Neue Prüfungen** — weder PATH-Verdeckung noch Verknüpfungsprobe in `build-tools-verify.sh` oder
  `environment-check`; der Slice entfernt eine Prüfung und baut keine an anderer Stelle. Die Lücke steht in §6 mit
  Ausgang.
- **Der Idempotenz-Vergleich vor dem Laden** — er dient der Wiederholbarkeit (siehe oben), nicht der Zusage.
- **`d-check`-Abschnitt, Träger, a-check, Hooks, Build** — gehören nicht zu den Pins aus `tool-pins.txt`.
- **`tools/repo/build-tools-verify.sh`** — unverändert; seine Grenze („geprüft wird die Ablage, nicht, was im PATH
  liegt“) stimmt weiter.

## 2. Definition of Done

Ein Liefer-Punkt:

- [ ] **(1) Skript und Kommentar:** `.viper.sh` enthält weder `linked_version` noch `checks` noch die
      Verdeckungs-Schleife noch den Vergleich nach dem Laden; `version_of` und der Vergleich vor dem Laden bleiben.
      Kopfkommentar und Schlussausgabe nennen, was das Skript tut, und zeigen für die Version auf
      `make build-tools-verify`. Beleg: `grep -c 'linked_version\|checks\|wird verdeckt' .viper.sh` ergibt 0 und
      `shellcheck .viper.sh` ist sauber.
- [ ] **(2) Dokumentation:** `docs/developer/bauen-und-testen.md` §Einrichten sagt, dass `.viper.sh` ablegt und
      verknüpft und `make build-tools-verify` (Teil von `make gates`) die gemeldete Version prüft.
- [ ] **(3) Handprobe, weil kein Test zu `.viper.sh` besteht** (`grep` in §3): in einer Wegwerfkopie mit eigenem
      `VIPER_HOME` und `VIPER_BIN` ein zweiter Lauf lädt nichts neu („vorhanden“); ein Verzeichnis mit
      geänderter gemeldeter Version wird neu geladen. Sie braucht Netz und läuft darum nicht in `make gates`; die
      Closure-Notiz nennt Ergebnis und Stand.
- [ ] **(4) [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
      Nr. 2:** Der Architect entscheidet, ob Nr. 2 („… vergleicht die gemeldete Version“) eine
      Folge-ADR mit `Supersedes` braucht (Empfehlung des Planners: ja, die Aussage über das Skript ändert sich
      inhaltlich; ein Pfad- oder Feld-Nachzug ist es nicht) und legt sie an, bevor der Code den Satz widerlegt.
- [ ] `make gates` grün (`make docs-check-host` für die Dokumente).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Gesucht: `grep -rn viper tools tests harness Makefile *.mk docs/developer` — ein Verzeichnis `tests/` gibt es nicht;
`tools/repo/` führt keinen Fall zu `.viper.sh` (Treffer allein in Kommentaren und Fehlermeldungen von
`build-tools-verify.sh`, `gradle.sh`, `environment-inventory.txt`, `pre-push-probe.sh` Fall 28 — dort geht es um die
Nennung des Skripts in einer Abweisung, nicht um sein Verhalten).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.viper.sh` (Kopfkommentar, Vergleich nach dem Laden, `linked_version`, `checks`, Schleifen zu Version und PATH, Schlussausgabe) | update | Punkt 1; `version_of` und der Vergleich vor dem Laden bleiben |
| `docs/developer/bauen-und-testen.md` (§Einrichten) | update | Punkt 2 |
| `docs/plan/adr/NNNN-….md` und `docs/plan/adr/README.md` | neu, falls der Architect Punkt 4 so entscheidet | Folge-ADR mit `Supersedes`, Index nachziehen |
| `docs/reviews/<datum>-slice-124-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Nicht berührt: `spec/`, `tools/repo/build-tools-verify.sh`, `tools/repo/tool-pins.txt`, `harness/README.md`
(§Sensors führt `.viper.sh` nicht als Target; die Zeile in §Safety „`.viper.sh` legt alles an“ bleibt wahr),
`README.md` (nennt Verknüpfungen, keine Prüfung).

**Schnitt, den der Lauf wählt:** Die Schleife schreibt weiter `link` für jeden Eintrag; ohne `checks` entfällt nur das
Sammeln. Wer `java_home` nach der Schleife braucht (Hinweis zu `JAVA_HOME`), liest die Variable weiter. Liest der Lauf
beim Schneiden eine weitere Verwendung von `checks` oder `linked_version`, legt er sie hier fest (5→4).

**Test und engster Sensor:** `shellcheck .viper.sh`, dann die Handprobe aus DoD (3), dann `make gates`.

**Mutations-Erwartung:** Es besteht kein Fall zu `.viper.sh`; der Slice behauptet keinen. Der einzige Prüfer der Version
ist `make build-tools-verify`; für ihn gilt: legt jemand unter `.harness/state/tools/<name>-<version>` ein Programm mit
anderer gemeldeter Version, wird `make build-tools-verify` rot (`<name> meldet '…', gepinnt ist '…'`); fehlt das
Verzeichnis, rot mit „fehlt unter … — ./.viper.sh“. Das ist die Handprobe zum Beleg, dass der Verzicht im Skript keine
Lücke lässt (in einer Wegwerfkopie, nie im Arbeitsbaum, in dem geändert wird). Entfiele dagegen der Vergleich *vor* dem
Laden (Mutation am Skript), lüde jeder Lauf alles neu — die Handprobe (3) „zweiter Lauf lädt nichts neu“ wird rot.

**Benannt statt gebaut:** ein bats-Fall zu `.viper.sh` — er brauchte einen Download-Ersatz (Pins, Adresse, Prüfsumme)
und liefe nicht ohne Netz; das widerspräche der Regel „`make gates` läuft ohne Netz“.

## 4. Trigger

**Start** (`next` → `in-progress`): Kein offener Trigger. Kein anderer Lauf steht in `.viper.sh` oder in
`docs/developer/bauen-und-testen.md` in `in-progress/`; die Folge-ADR aus Punkt 4 kann parallel entstehen, der Code
folgt ihr.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Handprobe verlangt eine Testumgebung mit Download-Ersatz — der Fall geht als
  eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Der Architect hält
  [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
  Nr. 2 für Zusage statt Beschreibung und verlangt
  den Vergleich im Skript — dann ist `SPEC-487` Anm. 4 zu klären, eine Spec-Lücke und kein Code-Thema.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- **PATH-Verdeckung hat nach dem Slice keinen Träger.** Geprüft ist: `build-tools-verify.sh` vergleicht die Ablage
  unter `.harness/state/tools` und sagt in seiner Kopfzeile „Grenze: … nicht, was im PATH liegt“;
  `environment-check.sh` sucht Werkzeuge im `PATH`, nimmt aber nur die Werkzeuge der Inventare und dort keinen Eintrag
  für `java`, `mvn`, `shellcheck`, `bats` mit der gepinnten Version; `harness/sensors/environment-check.md` §Grenze
  Nr. 3 und 4 führt beides („Weitere Programme im `PATH` bleiben unbemerkt“). Ein verdecktes Programm sieht damit
  niemand mehr, weder Skript noch Gate. Die Gates fahren Gradle und Maven über `tools/repo/gradle.sh` und den Pfad
  unter `.harness/state/tools`, nicht über den `PATH`; ein verdecktes `java` im `PATH` erreicht den Build also nicht,
  wohl aber den, der Werkzeuge von Hand aufruft — **Ausgang:** bei Closure; die Closure-Notiz benennt die Grenze als
  gewollt (`SPEC-487` Anm. 4 verlangt sie nicht) und trägt, falls der Reviewer sie als Lücke wertet, einen Slice in
  `open/` ein; kein neues Gate in diesem Slice.
- [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
  Nr. 2 sagt „vergleicht die gemeldete Version“ und widerspricht danach dem Skript — **Ausgang:** bei
  Closure; Folge-ADR mit `Supersedes` (Punkt 4) oder die Entscheidung des Architects in der Closure-Notiz; der Slice
  schließt nicht ohne eines von beiden.
- Ein Archiv mit richtiger Prüfsumme, aber anderer Version bleibt bis `make build-tools-verify` unbemerkt — **Ausgang:**
  bei Closure; `make gates` fährt das Gate vor jedem inhaltlichen Check, und ein weiterer `.viper.sh`-Lauf lädt es über
  den bleibenden Vergleich neu. Fällt in der Handprobe ein anderer Weg auf, entsteht ein `open/`-Slice.
- Die Handprobe läuft nicht in `make gates` und hat keinen Stempel — **Ausgang:** bei Closure; sie ist ein Beleg der
  Closure-Notiz mit Datum, kein Gate (`make gates` bleibt ohne Netz).
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
