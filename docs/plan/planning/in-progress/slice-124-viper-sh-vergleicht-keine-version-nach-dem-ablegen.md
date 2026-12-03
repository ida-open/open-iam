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

**Vor und nach dem Ablegen, einmal ausdrücklich:** *Vor* dem Laden vergleicht das Skript die gemeldete Version und
entscheidet damit, ob ein Werkzeug neu geladen wird. *Nach* dem Ablegen vergleicht es nichts; ob die abgelegte Version
die gepinnte ist, prüft allein `make build-tools-verify`. Titel und Wortwahl „vergleicht keine Version nach dem
Ablegen“ meinen den zweiten Fall.

[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 2 gilt unverändert: Das Skript vergleicht vor
dem Laden die gemeldete Version und entscheidet darüber, ob neu geladen wird; das ist der Satz der ADR, das Verhalten
stimmt mit ihm überein. Eine Folge-ADR entsteht nicht (Entscheidung des Architects).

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

- [x] **(1) Skript und Kommentar:** `.viper.sh` enthält weder `linked_version` noch `checks` noch die
      Verdeckungs-Schleife noch den Vergleich nach dem Laden; `version_of` und der Vergleich vor dem Laden bleiben.
      Kopfkommentar und Schlussausgabe nennen, was das Skript tut, und zeigen für die Version auf
      `make build-tools-verify`. Beleg: `grep -c 'linked_version\|checks\|wird verdeckt' .viper.sh` ergibt 0 und
      `shellcheck .viper.sh` ist sauber.
- [x] **(2) Dokumentation:** `docs/developer/bauen-und-testen.md` §Einrichten sagt, dass `.viper.sh` ablegt und
      verknüpft und `make build-tools-verify` (Teil von `make gates`) die gemeldete Version prüft.
- [x] **(3) Handprobe, weil kein Test zu `.viper.sh` besteht** (`grep` in §3): in einer Wegwerfkopie mit eigenem
      `VIPER_HOME` und `VIPER_BIN` ein zweiter Lauf lädt nichts neu („vorhanden“); ein Verzeichnis mit
      geänderter gemeldeter Version wird neu geladen. Sie braucht Netz und läuft darum nicht in `make gates`; die
      Closure-Notiz nennt Ergebnis und Stand.
- [x] **(4) [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
      Nr. 2:** Die Entscheidung des Architects steht in §1 (gilt unverändert, keine Folge-ADR); der Verifier setzt das
      Häkchen nach Bestätigung.
- [x] `make gates` grün (`make docs-check-host` für die Dokumente).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Gesucht: `grep -rn viper tools tests harness Makefile *.mk docs/developer` — ein Verzeichnis `tests/` gibt es nicht;
`tools/repo/` führt keinen Fall zu `.viper.sh` (Treffer allein in Kommentaren und Fehlermeldungen von
`build-tools-verify.sh`, `gradle.sh`, `environment-inventory.txt`, `pre-push-probe.sh` Fall 28 — dort geht es um die
Nennung des Skripts in einer Abweisung, nicht um sein Verhalten).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.viper.sh` (Kopfkommentar, Vergleich nach dem Laden, `linked_version`, `checks`, Schleifen zu Version und PATH, Schlussausgabe) | update | Punkt 1; `version_of` und der Vergleich vor dem Laden bleiben |
| `docs/developer/bauen-und-testen.md` (§Einrichten) | update | Punkt 2 |
| `docs/plan/planning/in-progress/slice-124-….md` (dieser Plan: §1, §3, §5, §6) | update | Einarbeitung der Befunde F-1 bis F-4 des Reviews: Entscheidung zu Nr. 2, Anleitung und Beleg der Handprobe, Ausgang der PATH-Verdeckung |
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
`docs/developer/bauen-und-testen.md` in `in-progress/`; eine Folge-ADR entsteht nicht (§1).

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Handprobe verlangt eine Testumgebung mit Download-Ersatz — der Fall geht als
  eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Eine spätere Lesung hält
  [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
  Nr. 2 für Zusage statt Beschreibung und verlangt den Vergleich nach dem Ablegen im Skript — dann ist `SPEC-487`
  Anm. 4 zu klären, eine Spec-Lücke und kein Code-Thema. Die Entscheidung des Architects (§1) ist gefallen; dieser
  Fall ist nicht eingetreten.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

### Handprobe zu DoD (3): Anleitung

Ein eigener Klon (`git clone <Pfad des Repos> <Wegwerfordner>`), kein `git worktree`: `make hooks-install` im Skript
setzt `core.hooksPath`, und ein Arbeitsbaum teilt diese Einstellung mit dem Klon, in dem geändert wird (AGENTS.md §6).
Im Klon, mit Wegwerf-Orten:

```bash
export VIPER_HOME=/Wegwerf/home VIPER_BIN=/Wegwerf/bin VIPER_PINS=/Wegwerf/pins.txt
# pins.txt: Kopie von tools/repo/tool-pins.txt, gekürzt auf shellcheck und bats (Format name|version|url|sum)
./.viper.sh          # Lauf 1
./.viper.sh          # Lauf 2
# Version von shellcheck ändern: $VIPER_HOME/shellcheck-<version>/shellcheck durch ein Programm ersetzen,
# dessen `--version` die Zeile `version: 9.9.9` ausgibt
./.viper.sh          # Lauf 3
```

Erwartung je Lauf, nur die Zeilen der Schleife (`viper: <name> <version> …`):

1. Lauf 1: je Werkzeug `laden`.
2. Lauf 2: je Werkzeug `vorhanden`, kein Download.
3. Lauf 3: `shellcheck <version> laden`, `bats <version> vorhanden`.

Rot wäre: Lauf 2 meldet `laden` (der Vergleich vor dem Laden fehlt oder liest die Version falsch) oder Lauf 3 meldet
`vorhanden` für shellcheck (der Vergleich sieht die geänderte Version nicht).

### Handprobe zu DoD (3): Beleg

Zweimal gelaufen, 2026-12-03, beide Male im eigenen Klon mit Wegwerf-Orten und gekürzten Pins.

- Implementer, Commit `294a1a80`: Lauf 1 lud beide Werkzeuge, Lauf 2 beide „vorhanden“, Lauf 3 lud nach dem Austausch
  von shellcheck gegen ein Programm mit Version 9.9.9 shellcheck neu und bats nicht.
- Verifier (gleiche Maschine, anderer Kontext), Commit `dd7cb09f`, Pin-Adresse antwortet mit 200: dasselbe Ergebnis
  (Lauf 1 laden, Lauf 2 „vorhanden“, Lauf 3 „shellcheck 0.11.0 laden“ und „bats 1.14.0 vorhanden“). Das Skript endet
  dort mit Exit 2, weil `make build-fetch` bei den gekürzten Pins keine JDK findet; das ist der letzte Schritt und
  erwartet. Mit vollen Pins endet es mit Exit 0.
- Zwischen beiden Ständen ändern sich in `.viper.sh` vier Kommentarzeilen, keine Code-Zeile.

## 6. Risiken und offene Punkte

- **PATH-Verdeckung hat nach dem Slice keinen Träger.** Geprüft ist: `build-tools-verify.sh` vergleicht die Ablage
  unter `.harness/state/tools` und sagt in seiner Kopfzeile „Grenze: … nicht, was im PATH liegt“;
  `environment-check.sh` sucht Werkzeuge im `PATH`, nimmt aber nur die Werkzeuge der Inventare und dort keinen Eintrag
  für `java`, `mvn`, `shellcheck`, `bats` mit der gepinnten Version; `harness/sensors/environment-check.md` §Grenze
  Nr. 3 und 4 führt beides („Weitere Programme im `PATH` bleiben unbemerkt“). Ein verdecktes Programm sieht damit
  niemand mehr, weder Skript noch Gate. Die Gates fahren Gradle und Maven über `tools/repo/gradle.sh` und den Pfad
  unter `.harness/state/tools`, nicht über den `PATH`; ein verdecktes `java` im `PATH` erreicht den Build also nicht,
  wohl aber den, der Werkzeuge von Hand aufruft —
  **Ausgang: akzeptiert** (Closure; Review F-9, Verifikation bestätigt), mit
  den Verweisen `SPEC-487` Anm. 4, `build-tools-verify.sh` und `harness/sensors/environment-check.md` §Grenze Nr. 3
  und 4, ohne neuen Slice. **Trigger der Annahme:** dieselben Pins auf zwei Rechnern führen zu verschiedenen
  Gate-Ergebnissen (ein Fall), oder ein Gate nimmt `shellcheck`, `bats` oder `java` aus dem `PATH` auf; dann
  bestätigt ein Lauf die Annahme oder legt den Träger an.
- [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
  Nr. 2 sagt „vergleicht die gemeldete Version“ — **Ausgang: entfallen**; der Architect entschied, dass
  Nr. 2 unverändert gilt (§1, Vor und nach dem Ablegen); keine Folge-ADR; Review und Verifikation tragen das Urteil.
- Ein Archiv mit richtiger Prüfsumme, aber anderer Version bleibt bis `make build-tools-verify` unbemerkt —
  **Ausgang: entfallen**
  (kein Risiko mehr, sondern die Zusage): `make gates` fährt das Gate vor jedem inhaltlichen Check, und ein weiterer
  `.viper.sh`-Lauf lädt das Verzeichnis über den bleibenden Vergleich neu; die Handprobe zeigte keinen anderen Weg.
- Die Handprobe läuft nicht in `make gates` und hat keinen Stempel — **Ausgang: entfallen**; sie ist ein Beleg in §5 mit
  Datum und Stand, kein Gate (`make gates` bleibt ohne Netz).
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) —
  **Ausgang: entfallen**; die Einarbeitung der Befunde F-1 bis F-4
  änderte `.viper.sh` in vier Kommentarzeilen, und die Verifikation fand keine neue Lücke. Kein Beleg für die Klasse.

## 7. Closure-Notiz

Geschlossen am 2026-12-03 vom Planner, nach Review (0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO; F-1 bis F-4 eingearbeitet) und
Verifikation (0 HIGH, 0 MEDIUM, 2 LOW, 2 INFO; DoD 1 bis 4 bestätigt; gleiche Maschine, anderer Kontext).

- **Was hat funktioniert:** Der Schnitt war klein: drei Vergleiche nach dem Ablegen entfielen, der Vergleich vor dem
  Laden blieb als Träger der Wiederholbarkeit. Die Unterscheidung „vor und nach dem Ablegen“ (§1) trug den
  Architect-Entscheid ohne Folge-ADR. Die Handprobe lief zweimal in verschiedenen Kontexten mit gleichem Ergebnis (§5).
- **Was ging anders als geplant:** Der Kopfkommentar und die Dokumentation sagten, die Version prüfe „allein“
  `make build-tools-verify`, und ließen den verbleibenden Vergleich vor dem Laden aus (Review F-1, MEDIUM); die
  Dokumentation sagte „Exit 0 heißt abgelegt“, ohne den Exit 1 bei falschem d-check zu nennen (F-3). Plan §4 hielt nach
  dem Architect-Entscheid eine Folge-ADR und eine Rückführung „blockiert“ fest, die §1 ausschloss (Verifikation V-1);
  die Closure zog §4 nach. Der Beleg der drei Durchstiche fehlte im Plan (V-2).
- **Belege der Durchstiche ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a):**
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` liefen mit Exit 0 auf `294a1a80`
  (Implementer) und, weil dieser Beleg dem Verifier nur als Aussage vorlag, erneut auf `dd7cb09f` (Verifier), je Exit 0.
  Seit `294a1a80` ändert `.viper.sh` nur vier Kommentarzeilen.
- **Handprobe (DoD 3):** siehe §5; Stand `294a1a80` (Implementer) und `dd7cb09f` (Verifier), je 2026-12-03,
  übereinstimmend. Exit 2 am Ende bei gekürzten Pins ist erwartet (Verifikation V-4).
- **Steering-Loop-Eintrag:** *Geschärfte Anwendung einer vorhandenen Regel, keine neue:* Ein Kommentar und die
  Anwenderseite zum selben Skript sagten „allein“ und ließen aus, was das Skript über die gemeldete Version noch
  vergleicht. Wo ein Satz „allein X“ sagt, liest der Schreiber die Stelle darunter auf jeden verbleibenden Vergleich
  und jede verbleibende Abbruchbedingung gegen, bevor er das Wort setzt. Das Review fand es (F-1, F-3); gehalten hat
  den Satz kein Gate. Beide Klassen sind im Register geführt (nächste Zeile); keine neue Verkörperung in diesem Slice.
- **Beobachtungs-Register (`../observations/`):** F-1 zählt zu `BEO-ALL/kommentar-beschreibt-nicht-den-code`
  (Kommentar sagt eine Prüfung aus, die der Code anders hat): Evidence `slice-124.md`, Zahl damit 10, Stand
  verkörpert, unverändert. F-3 zählt zu `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle` (eine Anwenderseite
  gibt den Satz ohne die Bedingung der tragenden Stelle, hier den Exit 1 bei falschem d-check): Evidence
  `slice-124.md`, Zahl damit 3, Stand `offen`. **3× erreicht, mit diesem Slice:** gemeldet; ohne Wellen-Betrieb liegt
  der Lese-Schritt bei dieser Closure, sie weist keinen Ausgang zu und verkörpert nichts (Weisung des Auftrags).
- **Folge-Slices:** keine. Die PATH-Verdeckung bleibt ohne Träger und ist akzeptiert (§6).
- **Risiken aus §6:** PATH-Verdeckung akzeptiert mit Trigger; Nr. 2 der ADR, Archiv mit anderer Version, Handprobe ohne
  Stempel, neue Lücke durch eine Fassung: entfallen, je mit Begründung (§6).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
