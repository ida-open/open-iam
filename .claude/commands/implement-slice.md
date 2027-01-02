# Slice implementieren (Harness)

Argument: $ARGUMENTS

Dieser Command führt die **Implementer**-Rolle (Modul 9) für *einen* Slice — innerhalb der
Rollen-Sequenz Planner → Architect → Implementer → Reviewer → Verifier → Validator →
Planner-Closure (Modul 8). **Rollen-Trennung ist Kontext-Trennung:** die nachgelagerten Rollen
(Review, Verifikation, Validation, Closure) laufen in **frischem Kontext** (Subagent / geleerter
Kontext), nie im Kontext, der den Code schrieb — sonst wiederholt sich derselbe blinde Fleck.
Keine Rolle springt rückwärts ohne Übergabe-Artefakt (Findings · Folge-ADR · Carveout, Modul 8).

Kanonische Quellen (vendored Regelwerk, `.harness/baseline/<tag>/regelwerk/`): Modul 9
(Implementierung), Modul 5 (Lifecycle), Modul 8 (Rollen), Modul 10 (Review), Modul 11
(Verifikation).

## Repo-lokale Adaptionen, die du beachten MUSST (ANPASSEN an dein Repo)

<!-- ANPASSEN: Dieser Block listet die Adaptionen DEINES Repos gegenüber der Baseline
     (dein `harness/conventions.md`, „MR-Block"). Der Bootstrap hat eine
     Durchsetzungsschicht emittiert (Stop-Hook, Command-Guard, Gate-Nachweis,
     Doc-Gate); die daraus folgenden, workflow-relevanten Adaptionen stehen unten.
     Ergänze/streiche nach deinem Repo. -->

Über das Regelwerk hinaus trägt dein Repo lokale Adaptionen gegenüber der Baseline. Lies den
Adaptions-Block („MR-Block") in `harness/conventions.md`; die workflow-relevanten (aus der
emittierten Durchsetzungsschicht):

- **Docker-only, kein Host-Toolchain.** Jeder Gate und jedes Tool läuft in einem gepinnten
  Docker-Image; der emittierte PreToolUse-Guard (`.claude/hooks/pretooluse-command-guard.sh`) blockt
  die Host-Toolchain deiner Sprache (und prüft Sub-Shell-Strings). Rufe nie einen Host-Toolchain auf
  — nur die `make`-Targets.
- **Gate-Nachweis + Stop-Hook.** `make gates` endet mit `record-gates`, das einen Content-Hash des
  Working Tree, die Commit-SHA von HEAD und den geprüften Inhalt als git-Tree festhält. Der Stop-Hook bindet an
  den Commit: er verweigert das Turn-Ende, sobald HEAD ein anderer ist als beim letzten grünen Lauf, der
  Inhalt nicht gedeckt ist **und** HEAD mehr als Dokumentation ändert — **ein Commit mit Code ohne frischen
  `make gates`-Lauf lässt ihn rot.** Für einen reinen Doku-Stand genügt `make docs-check-host`: allein `.md` unter
  `docs/` oder `spec/` und `.md` der Wurzel, gegenüber dem geprüften Inhalt, dem gestempelten HEAD oder dem lokal
  bekannten `origin/main`; Menge und Vergleich stehen in [`doku-weg.sh`](../../tools/repo/doku-weg.sh). Ein Turn-Ende
  ohne neuen Commit geht frei, auch mit ungedeckter Änderung, sofern ein grüner Lauf HEAD gestempelt hat; das
  Netz dort ist, nach `make hooks-install`, der Hook `.githooks/pre-push` auf dem Push. Fehlt der Nachweis (Klon oder
  Worktree vor dem ersten grünen Lauf), gilt allein `origin/main`. **Streng** — jedes Turn-Ende mit ungedecktem
  Inhalt blockiert, auch bei Doku —, wenn die Datei `.harness/stop-gate-streng` im Repo liegt oder
  `STOP_GATE_STRENG=1` gesetzt ist.
- **Strenges Doc-Gate (d-check).** Jede `LH-`/`ADR-`/`MR-`-Kennung in einer gescannten `.md` muss
  ein klickbarer Anker-Link sein (link-policy: always) — ein bares Kennungs-Token bricht
  `docs-check` (`id-unlinked`). `codepaths` verlangt, dass Pfade in Inline-Code existieren: eine
  *geplante* Datei braucht einen Inline-`d-check:ignore`-Marker, eine *bewusst entfernte* gehört in
  `ignore-refs`. Spec verweist nie abwärts auf ADR/Slice; ein Verweis auf eine superseded ADR nur
  via Inline-Code + `d-check:ignore`. `docs/reviews/**` (Zeitdokumente) ist von der
  Referenz-Richtung (`matrix`) und von der Pfad-Existenz (`codepaths`) ausgenommen; Kennungen
  prüft das Gate dort wie überall.
- **Neue Artefakte per `cp` aus den vendored Templates** (`.harness/baseline/<tag>/templates/…`),
  dann ausfüllen — keine handgeschriebenen oder repo-gepflegten Template-Kopien.
- **Commit via Message-Datei** (`git commit -F <datei>`): der Guard scannt den Command-String,
  also nie eine Commit-Message inline, die ein geblocktes Tool-Token enthält.
- **Commit-Kennung.** Eine Commit-Message ohne Kennung (`ADR-NNNN`, `LH-XX-NN`, `MR-NNN`; die
  vollständige Menge steht in der Zeile `patterns=` der mitgelieferten Prüfung `tools/harness/commit-msg-traceability.sh`) weist der git-eigene Hook `.githooks/commit-msg` ab, sobald er aktiviert ist. Er liegt
  versioniert im Repo und **reist mit dem Klon, seine Aktivierung nicht**: `make hooks-install`
  setzt `core.hooksPath` und ist der eine Schritt dazwischen; `git commit --no-verify` umgeht ihn.
  **An diesem Pfad ist das Werkzeug ein Gast** — der Name ist von `git` fixiert und das Verzeichnis
  gehört dem Repo: der Bootstrap legt seinen Träger **nur ab, wo der Pfad frei ist**. Führt dieses
  Repo dort schon einen eigenen, bleibt er unberührt, und der Bootstrap sagt es; die mitgelieferte
  Prüfung `tools/harness/commit-msg-traceability.sh` liegt in beiden Fällen daneben (sie wird bei
  jedem Lauf kanonisch neu geschrieben) und kann aus dem eigenen Träger aufgerufen werden.
  Geprüft wird die **Anwesenheit** einer Kennung, nicht ihre Wahrheit. Was er **nicht** erreicht:
  die zweite Hälfte der Traceability-Zusage — ein Doku-Update bei berührtem öffentlichem Vertrag —
  ist von einem Commit-Wächter nicht mechanisch prüfbar und bleibt deine Arbeit. Er **erreicht**
  dagegen jede Commit-Klasse, die `git` erzeugt — auch die der Repo-Werkzeuge (`make slice-mv`,
  `make archive-welle`): trägt eine solche Message keine Kennung aus der Menge — bei einer benannten
  Kennung trifft kein Muster —, fällt sie.

## Kontext lesen (Modul 9, Schritte 1–3)

1. `CLAUDE.md` lesen (falls dein Repo eines führt — das agentseitige Briefing).
2. `harness/README.md` lesen.
3. `AGENTS.md` lesen.
4. `harness/conventions.md` lesen.
5. Den Regelwerk-Index (`.harness/baseline/<tag>/regelwerk/README.md`) und das aufgabenrelevante
   Modul **on-demand** lesen (Source Precedence, committet vendored Baseline). Nicht den ganzen
   Baum laden.
6. Die als Argument übergebene Slice-Datei lesen.
7. Alle referenzierten ADRs und Anforderungen lesen.
8. Berichten: Slice-ID · LH-IDs · ADR-IDs · betroffene Komponenten · zu laufende Gates.

## Nach in-progress eintreten (Modul 5 Lifecycle + Modul 8 Übergabe)

9. Der Implementer erhält den Slice **in `in-progress/`** (Planner→Implementer-Übergabe,
   Modul 8; `next → in-progress` = „Implementer beginnt", Modul 5). Liegt er noch in `open/`,
   zuerst dorthin verschieben (`open → next → in-progress`); `open → next` setzt dabei das
   Kopf-Feld `Verantwortlich:`. **Jeder dieser Übergänge läuft über
   `make slice-mv SLICE=slice-<Kennung> TO=<next|in-progress>`** — das Werkzeug bewegt die Datei
   per `git mv` und committet den **reinen Move** sofort als eigenen Commit (Hard Rule 3.3), und
   es zieht danach die **Verweise** nach: **eingehend** jede Präfix-Form auf die bewegte Datei,
   repo-weit, dazu präfixlose Links aus den Geschwistern im Ausgangsverzeichnis, und **ausgehend**
   die präfixlosen Ziele innerhalb der bewegten Datei selbst. Fielen
   Verweise an, committet es sie als **zweiten**, vom Move getrennten Commit; sonst bleibt es beim
   einen Move-Commit. Der Move landet damit **auf dem Hauptzweig, vor der Arbeit** — der Branch
   entsteht danach. Reist er erst mit dem Zweig der Arbeit mit, ist der Zustand zweigelokal, und `in-progress/`
   bleibt für alle anderen leer, bis die Arbeit fertig ist.
   <!-- ANPASSEN: der Weg zum Werkzeug ist die repo-spezifische Stelle; nenne hier den deines
        Repos. Der Ziel-NAME `slice-mv` ist es nicht — er kommt aus einem tool-eigenen Fragment,
        das jeder Bootstrap kanonisch neu schreibt; ein umbenanntes Ziel hält darum nicht, und
        diese Anleitung bliebe auf einem Namen stehen, den `make` nach dem nächsten Lauf nicht
        mehr kennt. Das Fragment bricht dann laut ab, statt still nichts zu tun. -->
   **Was das Werkzeug nicht kann, steht in seinem Kopf, und der Rest ist deine Handarbeit:** es
   zieht Pfade nach, keine Zustandsätze, und einen präfixlosen **eingehenden** Verweis erkennt es nur
   als Markdown-Link in den Geschwistern, die flach im Ausgangsverzeichnis liegen. `make docs-check`
   nach dem Move zeigt, was
   stehen blieb — zieh es nach, bevor der nächste Schritt startet.
    **In diesem Repo:** Ein Bau-Slice geht nur nach `in-progress/`, wenn die Spec-Stellen, die er baut, festgelegt
    sind; einen Architect-Teil trägt er nicht. Fällt beim Bau eine Lücke der Spezifikation auf, hält der Lauf an
    dieser Stelle an und meldet sie dem Architect; der Code folgt der Festlegung, eine fehlerhafte Spezifikation wird
    verbessert, nie nach dem Code geschrieben. · seit wave-004-kern — Durchsetzung: Review; permanent.
    Die Meldung, auch eine aus Review, Verifikation oder Koordination, beschreibt den Fall und fragt, was gelten soll;
    was gebaut ist, steht getrennt dabei und gilt nicht als Vorschlag. · seit slice-315 — Durchsetzung: Review; permanent.
10. WIP-Limit = 1 pro Implementer (Modul 5): kein paralleles `in-progress/`.
11. Lifecycle-Rücksprungkanten (Modul 5), falls sich der Slice als falsch erweist: zu groß →
    `in-progress → next` (zurück zur Zerlegung); blockiert → `in-progress → open` (Carveout,
    Modul 7). Zurückführen ist Disziplin, kein Scheitern.

## Plan vor Code (Modul 9, Schritt 4 — nicht optional)

12. **Den Ist-Zustand gegen den Slice-Plan messen, bevor du editierst** (`grep`/`diff`, nicht
    `edit`) — Geschwister-Slices lassen Pläne altern (gelöschte Pfade, verschobene
    Lifecycle-Dateien). Drift zuerst abgleichen; keinen veralteten Plan blind abarbeiten.
    **In diesem Repo:** Entfernt der Slice einen Fall (`@Test`, `@TestFactory`, `@ParameterizedTest`) oder verlegt er
    ihn in einen anderen Quellsatz oder ein anderes Projekt, steht er vor dem ersten Code in §3 des Plans unter der Überschrift
    `### Fall → Ziel` in einer Tabelle mit der Kopfzeile `| Fall | Ziel | Rest gehalten von |`. Zelle `Fall`:
    `` `Klasse` „Methode“ ``. Zelle `Ziel`: genau eine Angabe, eine Testmethode derselben Form, ein Link auf den Plan
    des Trägers in `open/`, `next/` oder `in-progress/`, dessen §3 die Zelle `Fall` wortgleich nennt, oder für einen Fall,
    dessen Gegenstand entfällt, ein Link auf die Entscheidung. Zelle `Rest gehalten von`: was der alte Fall außer dem
    Ziel prüfte, als Testmethoden oder Träger durch `·` getrennt, `Ziel hält alles` oder nach einer Entscheidung `—`;
    leer, „hält keiner“ und „kein Fall“ sind Befunde. Eine Zuordnung in anderer Form ist Prosa. Form und Gründe:
    [`harness/sensors/umzugsbilanz.md`](../../harness/sensors/umzugsbilanz.md). · seit slice-405 — Durchsetzung:
    `make umzugsbilanz` in `make gates`; Auflösungs-Trigger: [ADR-0109](../../docs/plan/adr/0109-umzugsbilanz-als-gate.md)
    wird abgelöst oder `Deprecated`.
    **Ein Tag-Slice** (Plan nennt `@spec`-Tags in Testquellen als Gegenstand) misst vor dem ersten Tag: die Dateien des
    Gegenstands (`git ls-files` über die Quellsätze des Plans, `.kt` und `.java`), je Datei die Fälle und die Kennungen
    im Kommentar. Er trägt Zahlen und Dateiliste gegen den Plan nach und legt in §3 je Datei eine Zeile an: Datei, Fälle,
    erwartete Festlegungen. Weicht eine Zahl oder die Dateiliste ab, gilt die Messung, und §1 und die DoD ziehen im
    selben Commit nach. Eine Datei des Gegenstands, die §1 ausschließt, trägt die Ausnahme mit Grund; eine Datei, die
    §1 nicht ausschließt, ist im Slice. · seit wave-011-testabdeckung — Durchsetzung: Review und Verifikation; permanent.
13. Die kleinste sinnvolle Änderung gegen die DoD planen. Erst planen, dann coden.
    **In diesem Repo:** Vor dem ersten Code hält der Plan jeden Liefer-Punkt der DoD gegen die Liste „benannt statt
    gebaut“ in §3 und die übergebenen Listen der Vorgänger — was dort steht, sagt die DoD nicht zu —, und jedes
    Boundary- und Negative-Kriterium der `LH-*` im Bezug gegen den Weg: je Kriterium ein Fall, der unter seinem Bruch
    rot wird, oder eine Zeile in der Liste, die es als ungehaltenes Verbot nennt. Ergänzt der Lauf die Liste, prüft
    er die DoD im selben Commit. · seit wave-010-durchstich
    Legt Code eine Eigenschaft des Builds oder der Gates fest, die über den Slice hinaus wirkt (Prozessmodell, Caches,
    Parallelität, Werkzeugaufruf), hält der Lauf vor dem Code an und meldet sie für eine ADR; er legt sie nicht im Code
    fest, auch nicht mit einem Kommentar als Begründung. · seit slice-396 — Durchsetzung: Review; permanent.
    Weicht der Weg von einer `Accepted`-ADR ab oder hängt er an einer Entscheidung, die erst eine `Proposed`-ADR trifft,
    entsteht der Code an dieser Stelle nach ihrer Annahme; bis dahin hält der Lauf dort an und legt die Abweichung dem
    Menschen vor. Lässt der Mensch den Code vorher zu, steht das in §6 des Plans mit dem Ausgang bei abweichender
    Annahme. · seit wave-012-teststufen — Durchsetzung: Review; permanent.
    Sagt ein Plan, eine Zuordnung oder eine Closure-Notiz, eine Festlegung sei gebaut oder der Code folge ihr (in einer
    Zuordnung nach [ADR-0117](../../docs/plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 die
    Klasse Test), steht das erst nach der Lesung der Stelle in `src/main`: je Satz der Festlegung und je Variante eines
    Kriteriums, mit jedem Code und Feld, das sie nennt; der Text nennt Datei und Symbol. Eine Probe über Modul-, Klassen-
    oder Testnamen ist keine Lesung. Trägt der Code nur einen Teil, nennt der Text den Rest mit Träger.
    · seit wave-015-restabdeckung — Durchsetzung: Review und Verifikation; permanent.
    Ein Punkt steht in Plan, Zuordnung oder Closure-Notiz als Spec-Lücke erst, wenn Spezifikation und Lastenheft nach
    seiner Kennung und seinem Gegenstand durchsucht sind und kein Satz ihn so festlegt, dass ein Fall ihn prüfen kann;
    der Text nennt die gelesenen Stellen. Legt eine Stelle ihn fest, ist er eine Abweichung des Codes mit Träger, ein
    fehlender Fall oder ein fehlender Prüfer, keine Lücke. · seit wave-015-restabdeckung — Durchsetzung: Review;
    permanent.

## Implementieren und gaten (Modul 9, Schritte 5–6)

14. Die kleinste sinnvolle Änderung implementieren. **In diesem Repo:** Neue und geänderte Kotlin-Zeilen in `src/main`
    unter `blf/` und `iam/` sind höchstens 120 Zeichen lang, bis ein Gate die Grenze hält (die Regel `MaxLineLength` folgt
    der Annahme von
    [ADR-0076](../../docs/plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md)); Durchsetzung: Review. · seit slice-111
15. Zuerst den engsten nützlichen Gate laufen lassen (z. B. eine Testdatei / ein Gate).
16. `make gates` laufen lassen; für einen reinen Doku-Stand genügt `make docs-check-host`.

**Plan-Defekt-Rücksprungkanten (Modul 9):** ein roter Sensor (15) oder rotes Gate (16) führt
zurück zum **Plan** (13) — den Plan verfeinern, nicht den Kontext neu lesen. Ein Rücksprung zu
Schritt 1 signalisiert einen Kontext-Defekt. Ein struktureller Fehlschnitt (zu groß / blockiert)
ist eine Lifecycle-Rücksprungkante (11).

## Läufe und Speicher (gilt für jede Rolle, die Befehle ausführt)

Die Regeln halten den Speicher des Rechners, nicht die Zahl der Agenten.

- **Jeder schwere Lauf hat einen Speicherdeckel:** `systemd-run --user --scope -q -p MemoryMax=<Wert>` und `timeout`.
  Das gilt für `make gates`, Gradle, Integrationstests, `make docs-check-host`, Mutationsproben und **jeden
  `python3`-Aufruf**, auch ein kleines Skript; Untersuchungsskripte außerdem mit `python3 -I`. Den Wert wählt der Lauf
  nach dem Speicher des Rechners, auf dem er steht: Ein einzelner Lauf darf den Rechner nicht erschöpfen.
- **Mutationen** laufen nur in einer Wegwerfkopie des committeten Stands.
- **Vor einem schweren Lauf** `free -g` und `pgrep -ax make` lesen. Laufende Prüfungen ihrem Worktree und Scope
  zuordnen. Gates dürfen gleichzeitig laufen, wenn die Speicherdeckel zusammen in den verfügbaren Speicher passen
  und ihre physischen Gradle-User-Homes in den jeweiligen lokalen `.cache-gradle/` getrennt sind.
- **Warten** bei fehlendem Speicher oder einer belegten gemeinsamen Werkzeugablage. Den betroffenen Lauf über seine
  PID oder seinen Scope in einem mit `timeout` begrenzten Zeitfenster beobachten und danach die Startbedingungen
  erneut prüfen. `pgrep -x make` liefert die Kandidaten. Eigene Hintergrundprozesse vor dem Bericht beenden.
- **Frischer Klon oder Worktree.** Der anlegende Lauf verwendet `bash tools/repo/worktree-add.sh` für einen
  parallelen Worktree. Der Befehl bindet die gepinnten Werkzeuge sowie dessen `.cache-gradle/` und führt
  `make environment-check-repo d-check-verify build-tools-verify` aus. Die Anlage und die Bindung eines vorhandenen Worktrees
  stehen unter [Parallele Worktrees](../../docs/developer/bauen-und-testen.md#parallele-worktrees).
  Die Session aktiviert die mitgeklonten Hooks mit `make hooks-install`.
- **Push mit Doku-Prüfung.** Der [Pre-push-Hook](../../.githooks/pre-push) startet `make docs-check-host` für seinen
  Doku-Weg direkt. Für den Push gelten die gleichen Speicher- und Werkzeugprüfungen. Wenn ein laufendes Gate
  dieselbe Gradle-Ablage nutzt, kann der Push aus einem sauberen separaten Worktree auf dem exakten Liefercommit
  mit eigenem gepinntem Gradle-Verzeichnis laufen.
- **E2E-Targets** laufen an der Closure eines Slice mit Auslöser, je Slice nacheinander. Parallelität zwischen
  Slices setzt den Nachweis nach [ADR-0239](../../docs/plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) voraus.
  Bis dahin laufen die Targets seriell. Nach
  [ADR-0240](../../docs/plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md)
  RAM einschließlich der Dienste gemeinsam reservieren und die verfügbare Menge nach Reserve prüfen.
  CPU je Scope und Dienst begrenzen. Die Summe der CPU-Limits sperrt keinen Start. CPU-Zeit und Drosselung
  beobachten, Wartezeit ab der ersten Anfrage und Laufzeit getrennt festhalten. Ändert der
  Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal zusätzlich vor
  dem Review (Schritt 18).
- **`make e2e-embedded`** startet vor dem Review und an der Closure über den
  [Budget-Runner](../../docs/developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen),
  vor dem Review ohne `--closure`. Der direkte Aufruf läuft immer seriell. Speicherdeckel und Zeitgrenze stehen im
  dokumentierten Aufruf. Bei Exit 124 des Aufrufs den Lauf nach der Anleitung dort wiederholen; er belegt keinen roten Test.
  · seit slice-567 — Auflösungs-Trigger:
  [ADR-0241](../../docs/plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) wird abgelöst oder `Deprecated`.

Durchsetzung: Review. · seit wave-011-testabdeckung — permanent.

## Pre-completion-Checkliste (Modul 9, Schritt 8 — letzte Handlung der Implementer-Rolle)

17. Doku, ADR-Index und README aktualisieren, falls ein öffentlicher Vertrag berührt ist.
    **In diesem Repo:** Die Datei-Tabelle in §3 folgt dem gebauten Stand: Ein Modul, das der Lauf nicht ändert,
    fällt heraus, eines, das eine Korrektur dazubaut, kommt hinein — vor der Übergabe an Review und Verifikation.
    · seit wave-010-durchstich
    Ein Fall oder eine Datei, die eine Nacharbeit dazubaut, steht in §3 im selben Commit wie der Code oder davor; schließt
    §1 sie aus, trägt §1 im selben Commit die Ausnahme mit Grund. · seit wave-012-teststufen — Durchsetzung: Review und
    Verifikation; permanent.
    Ändert eine Entscheidung den Ausgang des Plans für eine Menge (offene Befunde, Fälle, Träger), zieht derselbe Commit
    jede Stelle des Plans nach, die die alte Menge nennt — DoD, §1, Rückführungen, §6, §7 —; der Lauf sucht dafür den
    alten Wortlaut im ganzen Plan, und ein Beleg zeigt auf die Stelle, die den Satz nach der Änderung trägt.
    · seit wave-012-teststufen — Durchsetzung: Review und Verifikation; permanent.
    Nennt der Plan den Stand des Codes vor dem Bau („heute“, „Code weicht ab“, „wird gebaut“, „ändert sich“), zieht
    der Commit, der diesen Code baut, jede solche Stelle im ganzen Plan auf den gebauten Stand nach — Ziel, Dateitabelle,
    Satztabelle, Spalte Mutation, §6 —, nicht allein die Stelle, die ein Befund nennt. · seit slice-556 —
    Durchsetzung: Review und Verifikation; permanent.
18. Die Pre-completion-Checkliste laufen: die DoD Punkt für Punkt **behaupten** und die
    **Sensor-Belege** anhängen — `make gates` **und die Nicht-Gate-Sensoren, die den Slice
    betreffen** (die dein Repo führt — z. B. ein Mutations-Sensor, wenn Wächter neu/geändert sind;
    ein Emit-/Integrations-Smoke, wenn der betroffene Pfad berührt ist). Modul 11 verlangt genau
    hier den Lauf: *„der Implementer-Agent läuft `make verify-*` **selbst** vor der
    ‚fertig'-Meldung"* — ein Sensor, der erst zur Wellen-Closure feuert, ist pro Slice keiner.
    **Ein nicht gelaufener Sensor ist ein Befund, kein Formfehler:** ihn wegzulassen ist eine
    Aussage („betrifft diesen Slice nicht"), die begründet werden muss. Kein Gate erzwingt das —
    der Stop-Hook deckt nur `make gates`. Das ist die *Behauptung* der Implementer-Rolle und die
    *Eingabe* des Verifiers — **nicht** das finale DoD-Urteil (Modul 11: „Behauptung ohne
    Bestätigung ist die häufigste Verifier-Lücke"; eine DoD-Verletzung ist eine Verifier-only-Klasse,
    unsichtbar für Review und Tests). Ausgeführte Sensors + Restrisiken berichten.
    **In diesem Repo:** Die E2E-Targets (jedes bestehende nach `SPEC-542` Anm. 10 Nr. 1; `make help` nennt sie) fährt
    der Implementer nicht, mit einer Ausnahme: Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt er
    `make e2e-embedded` einmal vor der Übergabe an das Review, nennt Exit und Commit im Bericht und behebt einen roten
    Lauf vorher (seit slice-315). Das Review beginnt erst nach dem grünen Lauf, auch wenn der Auftrag beides parallel
    vorsieht (seit slice-850). Er startet ihn über den Runner nach „Läufe und Speicher“, ohne `--closure`, und nennt
    auch Betriebsart und Grund aus dessen Ausgabe (seit slice-567).
    Der Lauf ersetzt keinen an der Closure. Ändert der Diff
    einen Auslöser nach Nr. 7 dort, laufen die E2E-Targets je Slice einmal an der Closure auf dem Stand, der nach
    `main` geht ([ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
    [ADR-0112](../../docs/plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). Seine Belege sind `make test`, die
    Integrationseinheiten, die der Slice berührt, die Mutationsproben und `make gates`. Durchsetzung: Review; permanent.
    · seit slice-330
    Jeder Slice belegt an der Closure einen gültigen Stempel jeder Einheit unter `make integration-test`, auch bei einem
    Diff allein aus Dateien der Ausnahme (unter `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und jede
    Markdown-Datei); `make stempel-check` nennt dann keine Einheit ohne gültigen Stempel. Fehlt einer, fährt der Lauf
    `make integration-test` und committet die Stempel ([ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Durchsetzung: Review und
    Verifikation; Auflösungs-Trigger: [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) wird abgelöst oder `Deprecated`. · seit slice-384
    Der Lauf fährt die Testklassen, deren Eingang sich geändert hat oder unklar ist, und übernimmt die übrigen
    ([ADR-0249](../../docs/plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md));
    `auswahl.txt` im Bericht der Einheit nennt beide mit Grund. Durchsetzung: `make stempel-check`; permanent.
    · seit slice-843
    Vor dem ersten Code einer neuen oder geänderten Testklasse der Integration oder E2E steht ihre Zeile in „Stempel je
    Testklasse“ in §3 ([Inhalt](../agents/planner.md)); der Bericht nennt den Beleg daraus. Durchsetzung: Planreview und
    Review; permanent. · seit slice-843
    Ein Merge von `main` in den Zweig ist ein eigener Stand: Vor der Übergabe an Review oder Verifikation hat er einen
    grünen `make gates`, auch wenn er ohne Konflikt lief; ein Commit des Plans trägt keinen Code, damit jeder Commit
    des Zweigs übersetzt. Durchsetzung: Review und Verifikation, für `main` der Pre-Push-Hook; permanent.
    · seit slice-326
    Vor der Behauptung steht der Abgleich: jede DoD-Zeile gegen die Listen „Benannt statt gebaut“ und „Ausdrücklich
    NICHT“ des eigenen Plans; eine Zeile, die zusagt, was dort steht, wird eingeschränkt oder der Rest bekommt einen
    Träger. Durchsetzung: Review und Verifikation; Auflösungs-Trigger: permanent. · seit slice-113
    **Der Kopf des Plans (Bezug, Berührte Spec-Stellen) geht vor der Übergabe gegen den Diff:** jede Stelle, die der Diff
    ändert oder die die DoD zitiert, steht im Kopf; eine nur gelesene Stelle steht in §3 unter „Gelesen wurden“.
    Durchsetzung: Review und Verifikation; Auflösungs-Trigger: permanent. · seit slice-093
    **Eine Bedrohungskennung (`THR-*`, `SEC-*`) in Plan, ADR oder Spec wird gegen das Register gelesen, bevor sie
    dasteht:** die Zeile mit dieser Kennung führt die Bedrohung, die der Satz meint; eine Bedrohung ohne Eintrag
    trägt keine erfundene Kennung, sondern ihren Wortlaut beim Ausgang. Durchsetzung: Review und Verifikation;
    Auflösungs-Trigger: permanent. · seit slice-018
    **Ein neuer Fall und sein Testdouble werden gegen die Spezifikationsstelle gelesen, nicht allein gegen den Plan:**
    die Reihenfolge und die Form, die der Fall festhält, stehen dort; eine Folge, die nur der Plan nennt, ist keine
    Zusage des Falls. Wer einen Pflichtfall schreibt, rechnet den Aufbau Schritt für Schritt gegen die Spezifikation
    durch (Zustand nach jedem Schritt, geteilte Schlüssel und Referenzen, Reihenfolge, Grenzen wie die Gruppengröße)
    und das Orakel aus dem durchgerechneten Zustand; ein Aufbau, den die Spezifikation selbst verhindert
    (Eindeutigkeit, Fristen, Zustandsfolgen), ist kein Fall. Durchsetzung: Review und Verifikation (der Verifier
    rechnet den Aufbau nach, er liest ihn nicht nur); Auflösungs-Trigger: permanent. · seit slice-030, Satz zum
    Aufbau seit slice-122
    Legt die zitierte Stelle die Folge nicht fest, die ein neuer Fall verlangt (Abweisung einer Form, gespeicherte Form,
    Ausnahme statt Fehlercode), nennt sein KDoc sie nicht als Zusage: Der Fall prüft nur, was die Stelle sagt, oder die
    Folge steht als Lesart mit Träger (Slice mit Kennung) in §3 und im KDoc. · seit wave-012-teststufen — Durchsetzung:
    Review und Verifikation; permanent.
    Baut oder ändert der Lauf eine Umsetzung eines Ports, liest er jede Zusage, die die Spezifikation von jeder
    Umsetzung dieses Ports verlangt, gegen die Umsetzung: Sie hält die Zusage mit einem Vertragsfall, der unter ihrem
    Bruch rot wird, oder ihr KDoc nennt sie als Grenze mit Träger (Slice mit Kennung). Eine Grenze, die nur Modell,
    Bedingungen oder Lesesicht nennt, deckt eine ausgelassene Zusage nicht. · seit wave-012-teststufen — Durchsetzung:
    Review und Verifikation; permanent.
    Ruft neuer oder geänderter Code einen Driven Port auf oder ändert er den Fang um einen solchen Aufruf, führt §3 je
    Aufrufstelle (Datei und Symbol) und je Art der Ausnahme mit eigener Folge eine Zeile: den Satz der Spezifikation,
    den Ausgang (Code, Stand, Ereignis, Wiederholung oder unveränderte Weitergabe) und den geschuldeten Fall, der die
    Ausnahme an dieser Stelle auslöst. „Alle Fehler“ oder die Liste der schon gefangenen Typen ist keine Zuordnung.
    Legt kein Satz die Folge einer Art fest, ist das eine Lücke der Spezifikation nach Schritt 9. Die Regel ordnet
    geschuldete Fälle zu und schafft keine neue Fallpflicht. Eine Lücke gehört im Register zu
    `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`. · seit slice-574 — Durchsetzung: Review und Verifikation;
    permanent.
    Ein Fall gegen einen Port, für den das Testkit Vertragsfälle führt, nutzt das gebundene Double aus den Test-Fixtures
    des Testkits ([ADR-0108](../../docs/plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md));
    ein eigener Fake eines solchen Ports fährt die Vertragsfälle des Testkits. · seit wave-012-teststufen —
    Durchsetzung: Review; Auflösungs-Trigger: Ein Gate weist einen eigenen Fake eines Ports mit Vertragsfällen im
    Testquellsatz ab.
    Zählt ein Fall Zeilen, Verbindungen, Transaktionen oder Fäden oder vergleicht er zwei Abbilder der Datenbank, nennt
    sein KDoc die Hintergrundfäden seines Aufbaus, die das Gezählte ändern können. Für jeden gilt eines: Der Aufbau
    startet ihn nicht; der Fall hält ihn an oder wartet auf einen beobachtbaren Zustand, nach dem er nichts mehr
    ändert; oder der Fall zählt allein, was er selbst erzeugt hat (Kennung, Mandant, Faden), und nimmt die Tabellen
    des Fadens aus dem Vergleich. Eine feste Wartezeit genügt nicht. Ein Vergleich zweier Abbilder nennt in seiner
    Meldung die abweichende Zeile. · seit slice-850 — Durchsetzung: Review; permanent.
    **Ein Satz in Doku, Kommentar oder Anleitung mit „allein“, „nur“, „immer“ oder „ohne“ wird gegen die tragende Stelle
    (Spec-Nummer, Code) auf jede Bedingung, jeden verbleibenden Vergleich und jede Abbruchbedingung gelesen und nennt die
    Bedingung im Satz:** wahr für den Fall vor Augen heißt nicht wahr für den anderen; steht derselbe Satz auf
    Nachbarseiten, wird nach ihm gesucht, nicht nur die verlinkte Stelle gelesen. Durchsetzung: Review und Verifikation;
    Auflösungs-Trigger: permanent. · seit slice-124
    **Nennt eine Zusage eine Grenze (Größe, Länge, Zeitfenster, Schwelle, Zählung), hat jede Art der Eingabe, die sie
    erreicht, einen Fall auf der Grenze selbst:** genau der Wert, einer darüber, leer und abgeschnitten, bei einem Strom
    ohne Ende; ein Fall daneben belegt den Rand nicht, und die Mutation der Gleichheit (`<` gegen `<=`) muss ihn rot
    färben. Legt die Spezifikation die Gleichheit nicht fest, ist das eine Lücke mit Kennung, kein Grund für den Fall
    zu fehlen. Die Regel setzt die Regeln zu Prüffall und tragender Stelle (Mutationsprobe) fort und ersetzt sie nicht.
    Durchsetzung: Review und Verifikation; Auflösungs-Trigger: permanent. · seit slice-056
    **Eine Lücke der Spezifikation, die beim Zeichnen oder Lesen einer Sicht auffällt, wird in der Spezifikation
    geschlossen oder trägt eine Kennung (Slice in `open/`); die Sicht schweigt sie nicht aus, und §3 nennt sie nicht
    ohne Träger. Ein Diagramm der Sicht wird nach jeder Änderung der Spezifikation gegen deren Stelle gelesen, Kante für
    Kante und Beschriftung für Beschriftung, und nachgezogen:** keine Kante schmaler oder weiter als die Festlegung, und
    die Mermaid-Blöcke sind gelesen, denn kein Gate rendert sie. Durchsetzung: Review und Verifikation; Auflösungs-Trigger:
    permanent. · seit slice-089
    **Wer in der Spezifikation etwas festlegt, das einen Satz des Lastenhefts berührt (Zeitgrenze, Quantor, Ausnahme,
    „zählt nicht“), liest vorher alle Buchstaben und Absätze der Lastenheft-Anforderung, nicht nur den, auf den der Slice
    zeigt, und folgt dem Wortlaut; die Spezifikation verengt oder erweitert ihn nicht (Lastenheft sticht).** Ist der
    Wortlaut mehrdeutig, wählt der Architect die Lesart, die ihm am nächsten bleibt, benennt sie in der Closure-Notiz als
    Lesart und stellt dem Operator die Frage (Change Request nur bei dessen abweichender Lesart); ohne diesen Vermerk
    steht sie nicht als „Festlegung“ im Spec-Satz. Durchsetzung: Review und Verifikation; Auflösungs-Trigger: permanent.
    · seit slice-091
    **Eine Folgepflicht, die eine ADR nennt (Bedingung, Wiederholung, Neubewertung), hat beim Annehmen oder spätestens
    bei der Closure des auslösenden Slice einen Träger mit Kennung** (Slice, Roadmap-Zeile, Carveout); die ADR allein
    ist keiner, und ein `Proposed`-Status ändert die Pflicht nicht. Durchsetzung: Review und Verifikation;
    Auflösungs-Trigger: permanent. · seit slice-047
    **Kein Slice nach `done/` ohne Bericht der Rolle Verifier** (anderer Kontext als der des Implementers, Nummer im
    Dateinamen unter `docs/reviews/`). Der Implementer setzt die Kästchen der Liefer-Punkte nicht selbst; das tut
    die Closure nach bestätigter DoD.
    Jeder Pflichtfall benennt die erreichbare Vorbedingung, die tatsächlich ausgeführte Stelle und die beobachtete
    Folge. Das gilt auch für Pfade, die vorher abweisen. Testname, KDoc und Assertion tragen dieselbe Zusage. · seit
    wave-002-ports
    Bei einer Änderung veröffentlichten Verhaltens geht die zugehörige Dokumentation gegen den genauen Spec-Satz mit
    Bedingungen, Fehlerausgängen und Modalität. · seit wave-002-ports
    Der Abgleich nach einer Änderung der Spezifikation erfasst die betroffenen Prosasätze der Architektur-Sicht über
    Zustände, Schranken und Rechtewirkung ebenso wie das Diagramm. · seit wave-002-ports
    Solange die Betreiberentscheidung aussteht, nennt der betroffene Spec-Satz die Lesart als solche und verweist
    auf den maßgeblichen Buchstaben oder Absatz des Lastenhefts. · seit wave-002-ports
    Ein `@spec`-Tag nennt allein die Teile einer Festlegung, die der Rumpf des Falls prüft; was der Rumpf überspringt
    oder als Ist festschreibt, steht im KDoc mit Träger. Ein Klassen-Tag gilt nur, wenn jeder Fall der Klasse ihn
    prüft. Jeder neu gesetzte oder nach einem Befund geänderte Tag wird vor dem Commit Satz für Satz gegen den Rumpf
    gelesen, ebenso die übrigen Tags desselben Falls und die Klassen-Tags der Datei. Eine Kennung aus der ersten
    Spalte einer Tabelle der Spezifikation ist definiert und wird als Tag geführt, nicht nur im Namen oder Kommentar.
    · seit wave-011-testabdeckung — Durchsetzung: Review und Verifikation; permanent.
19. **Zu jedem neuen oder geänderten Wächter die rot färbende Mutation benennen**
    (`AGENTS.md` §3.6). Ein grüner Gate-Lauf belegt nur, dass nichts *bricht* — nicht, dass
    der Wächter greift. Pro Zusage also: *welche Änderung am geprüften Code müsste diesen
    Test rot machen, und wurde sie einmal gesehen?* Wo die Antwort dauerhaft interessant
    ist, gehört sie in den Mutations-Sensor deines Repos (falls vorhanden); wo sie einmalig ist, in
    den Bericht. **Keine Antwort ist ein Befund**, kein Formfehler — die Klasse „Zusage greift
    weiter als Abdeckung" ist in der Praxis teuer erkauft.
    **In diesem Repo:** Zu einem Befund „Tragende Stelle ohne Fall“ wird jeder Teil der Bedingung mutiert, nicht nur
    der genannte: jedes Glied und jeder Vergleich, der Schlüssel, unter dem ein Zustand gilt (Mandant, Geltungsraum),
    und die Wahl eines Verfahrens, dessen Prüfung eine Bibliothek leistet (Name der `KeyFactory`); der Bericht nennt je
    Teil die Mutation und den Fall, der rot wurde. · seit wave-012-teststufen — Durchsetzung: Review und Verifikation;
    permanent.
    Deckt eine Mutation mehrere Testklassen ab, nennt der Bericht je Klasse den roten Fall und seine Meldung. Belegt ist
    eine Klasse nur, wenn der Fall an der Prüfung scheitert, die den Bruch benennen soll, nicht schon am Aufbau; bleibt
    sie grün, bekommt sie eine eigene Mutation. Die Mutation setzt dafür einen falschen Wert ein, statt einen Port
    wegzulassen: Fehlt er, scheitert oft schon der Aufbau. · seit slice-848, Wahl des Werts seit slice-850 —
    Durchsetzung: Review und Verifikation; permanent.
20. **Jeden in diesem Lauf neu geschriebenen oder geänderten Kommentar gegen `AGENTS.md` §3.7
    prüfen** (Code, Konfiguration, Skripte). Die Probe: beschreibt der Satz den **Ist-Zustand**
    (indikativ, auflösbar), oder trägt er eine Slice-Nummer als Begründung, ein „(… , entschieden)"
    ohne Anker-Form, oder einen Konjunktiv über eine verworfene Alternative bzw. eine noch nicht
    existierende künftige Änderung (**„sobald Slice X das tut …"**)? Herkunft steht nur als **ein**
    auflösbares Feld in den dort genannten Formen (`LH-*`, `ADR-*`, `· seit wave-<Kennung>`, wellenlos
    `· seit slice-<Kennung>`) — alles andere ist Zustand, keine Chronik, und wird vor der Übergabe
    umformuliert statt mitgeschleift.
    **In diesem Repo:** Nennt ein Kommentar eine Stelle der Spezifikation als Rang-Zeiger, wird seine Aussage gegen den
    Wortlaut dieser Stelle gelesen: Sie sagt die Aussage, sonst zeigt der Zeiger auf die Stelle, die sie sagt, oder die
    Aussage fällt weg. · seit wave-012-teststufen — Durchsetzung: Review; permanent.

Hier endet die Implementation. Die übrigen Rollen laufen in **getrennten Kontexten** (Modul 8).

## Übergaben an nachgelagerte Rollen (Modul 8 → 10 → 11)

21. **→ Reviewer (Code-Review, Modul 10):** den Diff + Plan-Verweis an einen **unabhängigen**
    Reviewer übergeben (`.harness/skills/reviewer.md`, frischer Kontext — kein Selbst-Review). Er
    kategorisiert Findings (HIGH/MEDIUM/LOW/INFO) in einen Report unter `docs/reviews/` und prüft
    den Diff gegen **Plan + ADR + Hard Rules** (nicht die DoD). HIGH/MEDIUM auflösen; ein HIGH mit
    Rollen-Konflikt folgt Modul 8 §Konflikt-Pfad (Sequenz mit Übergabe-Artefakten, nie
    „herabstufen, weil der Implementer widerspricht").
    **Einen Spec-Commit nach dem Review** (Schärfung von Typ, Vergleich oder Verhalten unter `spec/`) prüft ein
    unabhängiger Reviewer in einem frischen Kontext. Der Nachreview-Bericht nennt den Hash jedes geprüften Commits als
    Beleg für die Closure.
    Durchsetzung: Review und Verifikation; Auflösungs-Trigger: permanent. · seit slice-116
22. **→ Verifier (Modul 11):** in getrenntem Kontext die DoD-/Spec-Behauptung und den
    Plan-vs-Code-Diff **bestätigen**, dazu ADR-Konformität. Das fängt, was Tests übersehen und der
    Reviewer nicht sieht (DoD-Verletzung).
    **Befunde von Review, Nachschau und Verifikation gehen an den Implementer zurück, nicht in einen Folge-Slice,
    solange der Slice sie mit seinen Mitteln schließen kann:** ein fehlender Fall, eine Mutation ohne roten Fall, ein
    falscher Tag, eine falsche Stellennummer oder Code, der von einer Stelle der Spezifikation abweicht. Der
    Implementer schließt sie vor der Closure; die Nachschau bleibt
    auf eine begrenzt. Als Folge-Slice gehen nur Entscheidungen über die Spezifikation (Architect) und Gegenstand
    weiter, den der Plan in §1 ausschließt; die Closure legt dafür wenige Träger an, nicht einen je Befund.
    · seit wave-011-testabdeckung — Durchsetzung: Review; permanent.
23. **→ Validator (Modul 8):** falls der Slice End-Nutzer-Wert liefert, gegen den realen Bedarf
    validieren („das Richtige bauen"). Meist n/a bei interner Wartung — dann explizit sagen statt
    still überspringen.

## Closure — Planner-Rolle (Modul 8 + Modul 5)

24. Erst wenn der Review konform **und** die Verifikation die DoD bestätigt hat, schließt der
    **Planner**: die Closure-Notiz mit einem **Steering-Loop-Eintrag** schreiben (geschärfte Regel ·
    neuer Sensor · benannte Spec-Lücke — Modul 5: der `→ done`-Übergang verlangt einen Lerneintrag,
    nicht nur grüne Gates), dann den Slice `in-progress → done` verschieben —
    **`make slice-mv SLICE=slice-<Kennung> TO=done`**, derselbe Aufruf wie in Schritt 9: reiner
    Move als eigener Commit, Verweis-Nachzug getrennt davon (Hard Rule 3.3). Ein rotes Gate erreicht `done/` **nur** mit
    dokumentiertem Carveout (Modul 7), nie als stilles Rot. **Jedes offene Risiko aus dem Slice-Plan
    bekommt dabei genau einen von drei Ausgängen** (Modul 5): *eingetreten* → Carveout oder
    Folge-Slice mit ID · *entfallen* → gestrichen **mit Begründung** · *weiter offen* → wandert ins
    Beobachtungs-Register (Schritt 25). Ein Slice geht nicht nach `done/`, während ein Risiko ohne
    Ausgang dasteht.
    **Ein Ausgang „hingenommen“ oder eine Abweichung, die allein eine `Proposed`-ADR trägt, gilt erst mit deren Annahme:**
    die Closure-Notiz sagt es in derselben Zeile, und die DoD-Zeile, die an der Annahme hängt, bleibt offen, bis der
    Operator entschieden hat. Durchsetzung: Review und Verifikation; Auflösungs-Trigger: permanent. · seit slice-009
    **In diesem Repo:** Was die Closure-Notiz nicht selbst schließt — ein Befund mit „weiter offen“, eine benannte
    Spec-Lücke, eine fällige Folgepflicht einer ADR —, nennt seinen Träger als Kennung: Slice, Welle, Carveout oder ADR.
    Fehlt einer, legt die Closure den Slice in `open/` an; „übergeben an“ eine Rolle oder eine Closure ohne Kennung
    ist kein Ausgang. · seit wave-001-geruest-und-gates
    Ein Befund, den Schritt 22 an den Implementer zurückgibt, hat an der Closure keinen Ausgang „weiter offen“; findet
    die Closure einen, geht der Slice an den Implementer zurück, bevor sie schließt. Dazu gehört Code, der von einer
    Stelle der Spezifikation abweicht: Er folgt der Spezifikation im selben Slice, außer der Architect erklärt die
    Stelle für falsch und korrigiert sie. · seit wave-004-kern — Durchsetzung: Review; permanent.
    **Die Nachricht eines Move-Commits aus `make slice-mv` wird vor dem Push korrigiert:** das Werkzeug schreibt
    `slice-mv: …` ohne `LH-*`-/`ADR-*`-Kennung und ohne Co-Author-Zeile (`AGENTS.md` §5 Regel 1); der Planner ändert sie
    per `git commit --amend` (der Move bleibt unverändert, Hard Rule 3.3) und nennt die Kennung des Slice und eine
    `LH-*` seines Bezugs. Das Werkzeug kommt aus `ai-harness-init` und wird hier nicht geändert. Durchsetzung: Review;
    Auflösungs-Trigger: ein Werkzeugstand, dessen Move-Nachricht eine Kennung trägt. · seit slice-112
    Ein genannter Träger führt den konkreten übernommenen Satz oder Pflichtfall im Ziel, in der DoD oder in seiner
    Roadmap-Zeile. Die Closure liest den Auslöser zusammen mit dem Zieltext des Trägers. Eine Roadmap-Zeile nennt
    den beobachtbaren Start der Arbeit und den Gegenstand für die Eröffnung. · seit wave-002-ports
25. **Das Beobachtungs-Register fortschreiben** (`docs/plan/planning/observations/`, Modul 6) —
    der **Schreib**-Schritt, und er hängt an der Closure, nicht an der Implementation. Für jede
    Beobachtung aus der Closure-Notiz: führt das Register die Klasse schon, dann die vorhandene
    Kennung `BEO-<KUERZEL>/<slug>` **zitieren** und eine weitere Datei in ihrem `evidence/` anlegen
    — wer neu formuliert, spaltet eine Klasse in zwei Pfade, und keiner der beiden erreicht je 3×.
    Sonst ein neues Verzeichnis `BEO-<KUERZEL>/<slug>/` mit `observation.md` und `state.md` anlegen
    — Kürzel aus der Modus-Deklaration nachschlagen, nicht erfinden; das Register ist zugleich die
    Vergabestelle für den `<slug>`-Teil. Der Beleg ist **formgebunden**: `evidence/slice-<Kennung>.md`,
    kein Freitext, eine Datei je Auftreten. Geschrieben wird er **vor** dem Move aus Schritt 24 — die
    Slice-Datei liegt dann noch nicht in `done/`, und das ist richtig so, weil Move und Inhalt
    getrennt committen (Hard Rule 3.3). Der Zähler wird **nicht gesetzt**, er ist die Zahl der
    Evidence-Dateien und **folgt** aus ihnen. **Bei null Beobachtungen** bleibt die Ablage
    unverändert und die Closure-Notiz trägt den Satz *keine Beobachtung angefallen*: das Auslassen
    ist keine Antwort. Erreicht ein Eintrag **mit diesem Slice** 3× (die Zahl seiner
    Evidence-Dateien), wandert er in die Steering-Loop-Einträge der laufenden Welle-Closure
    (`/close-welle`); läuft keine Welle, löst die Slice-Closure den Lese-Schritt selbst aus, und der
    Herkunfts-Anker lautet dann `seit slice-<Kennung>` statt `seit wave-<Kennung>`.

Gates nicht überspringen. Keine Erfolgsmeldung ohne Command-Ausgabe.
