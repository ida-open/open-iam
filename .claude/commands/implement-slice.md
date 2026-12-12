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
  Working Tree und die Commit-SHA von HEAD stempelt. Der Stop-Hook bindet an den Commit: er
  verweigert das Turn-Ende, sobald HEAD ein anderer ist als beim letzten grünen Lauf **und** der
  Inhalt nicht gedeckt ist — **ein Commit oder `git mv`-Commit ohne frischen `make gates`-Lauf
  lässt ihn rot.** Ein Turn-Ende ohne neuen Commit geht frei, auch mit ungedeckter Änderung,
  sofern ein grüner Lauf HEAD gestempelt hat (Stempel `gates-passed.head` aus `record-gates`); das
  Netz dort ist, nach `make hooks-install`, der Hook `.githooks/pre-push` auf dem Push. Fehlt der Stempel (erster Turn nach dem Update, Klon vor dem
  ersten grünen Lauf), gilt der strenge Zweig. **Streng** — jedes Turn-Ende mit ungedecktem Inhalt blockiert
  —, wenn die Datei `.harness/stop-gate-streng` im Repo liegt oder `STOP_GATE_STRENG=1` gesetzt
  ist.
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
10. WIP-Limit = 1 pro Implementer (Modul 5): kein paralleles `in-progress/`.
11. Lifecycle-Rücksprungkanten (Modul 5), falls sich der Slice als falsch erweist: zu groß →
    `in-progress → next` (zurück zur Zerlegung); blockiert → `in-progress → open` (Carveout,
    Modul 7). Zurückführen ist Disziplin, kein Scheitern.

## Plan vor Code (Modul 9, Schritt 4 — nicht optional)

12. **Den Ist-Zustand gegen den Slice-Plan messen, bevor du editierst** (`grep`/`diff`, nicht
    `edit`) — Geschwister-Slices lassen Pläne altern (gelöschte Pfade, verschobene
    Lifecycle-Dateien). Drift zuerst abgleichen; keinen veralteten Plan blind abarbeiten.
    **In diesem Repo:** Plant der Slice neue Fälle im Quellsatz `referenzanwendung/src/durchstich/`, nennt §3 vor dem
    ersten Code je Fall seine Stufe nach Nr. 1 von
    [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) (Unit mit Modul, Integration mit Adapter,
    E2E). In den Quellsatz kommt nur ein Fall der Stufe E2E oder ein Adapterfall, dessen Adapter noch nicht umgestellt
    ist; dieser steht in §3 als „Integration“. Jeder andere Fall kommt in seine Stufe. Ein Plan, der das nicht sagt,
    wird dafür nicht vorab umgeschrieben; die Stufe trägt der Lauf hier nach. · seit slice-383 — Durchsetzung: Review;
    Auflösungs-Trigger: vollständige Umstellung nach §Übergang von
    [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md).
    Entfernt der Slice einen Fall (`@Test`, `@TestFactory`, `@ParameterizedTest`) oder verlegt er ihn in einen anderen
    Quellsatz oder ein anderes Projekt, steht er vor dem ersten Code in §3 des Plans unter der Überschrift
    `### Fall → Ziel` in einer Tabelle mit der Kopfzeile `| Fall | Ziel | Rest gehalten von |`. Zelle `Fall`:
    `` `Klasse` „Methode“ ``. Zelle `Ziel`: genau eine Angabe, eine Testmethode derselben Form, ein Link auf den Plan
    des Trägers in `open/`, `next/` oder `in-progress/`, dessen §3 die Zelle `Fall` wortgleich nennt, oder für einen Fall,
    dessen Gegenstand entfällt, ein Link auf die Entscheidung. Zelle `Rest gehalten von`: was der alte Fall außer dem
    Ziel prüfte, als Testmethoden oder Träger durch `·` getrennt, `Ziel hält alles` oder nach einer Entscheidung `—`;
    leer, „hält keiner“ und „kein Fall“ sind Befunde. Eine Zuordnung in anderer Form ist Prosa. Form und Gründe:
    [`harness/sensors/umzugsbilanz.md`](../../harness/sensors/umzugsbilanz.md). · seit slice-405 — Durchsetzung:
    `make umzugsbilanz` in `make gates`; Auflösungs-Trigger: [ADR-0109](../../docs/plan/adr/0109-umzugsbilanz-als-gate.md)
    wird abgelöst oder `Deprecated`.
13. Die kleinste sinnvolle Änderung gegen die DoD planen. Erst planen, dann coden.
    **In diesem Repo:** Vor dem ersten Code hält der Plan jeden Liefer-Punkt der DoD gegen die Liste „benannt statt
    gebaut“ in §3 und die übergebenen Listen der Vorgänger — was dort steht, sagt die DoD nicht zu —, und jedes
    Boundary- und Negative-Kriterium der `LH-*` im Bezug gegen den Weg: je Kriterium ein Fall, der unter seinem Bruch
    rot wird, oder eine Zeile in der Liste, die es als ungehaltenes Verbot nennt. Ergänzt der Lauf die Liste, prüft
    er die DoD im selben Commit. · seit wave-010-durchstich
    Legt Code eine Eigenschaft des Builds oder der Gates fest, die über den Slice hinaus wirkt (Prozessmodell, Caches,
    Parallelität, Werkzeugaufruf), hält der Lauf vor dem Code an und meldet sie für eine ADR; er legt sie nicht im Code
    fest, auch nicht mit einem Kommentar als Begründung. · seit slice-396 — Durchsetzung: Review; permanent.

## Implementieren und gaten (Modul 9, Schritte 5–6)

14. Die kleinste sinnvolle Änderung implementieren. **In diesem Repo:** Neue und geänderte Kotlin-Zeilen in `src/main`
    unter `blf/` und `iam/` sind höchstens 120 Zeichen lang, bis ein Gate die Grenze hält (die Regel `MaxLineLength` folgt
    der Annahme von
    [ADR-0076](../../docs/plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md)); Durchsetzung: Review. · seit slice-111
15. Zuerst den engsten nützlichen Gate laufen lassen (z. B. eine Testdatei / ein Gate).
16. `make gates` laufen lassen.

**Plan-Defekt-Rücksprungkanten (Modul 9):** ein roter Sensor (15) oder rotes Gate (16) führt
zurück zum **Plan** (13) — den Plan verfeinern, nicht den Kontext neu lesen. Ein Rücksprung zu
Schritt 1 signalisiert einen Kontext-Defekt. Ein struktureller Fehlschnitt (zu groß / blockiert)
ist eine Lifecycle-Rücksprungkante (11).

## Pre-completion-Checkliste (Modul 9, Schritt 8 — letzte Handlung der Implementer-Rolle)

17. Doku, ADR-Index und README aktualisieren, falls ein öffentlicher Vertrag berührt ist.
    **In diesem Repo:** Die Datei-Tabelle in §3 folgt dem gebauten Stand: Ein Modul, das der Lauf nicht ändert,
    fällt heraus, eines, das eine Korrektur dazubaut, kommt hinein — vor der Übergabe an Review und Verifikation.
    · seit wave-010-durchstich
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
    **In diesem Repo:** Die Durchstiche (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`)
    fährt der Implementer nicht; sie laufen je Slice einmal an der Closure auf dem Stand, der nach `main` geht
    ([ADR-0071](../../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). Seine
    Belege sind `make test`, die Integrationseinheiten, die der Slice berührt, die Mutationsproben und `make gates`.
    Durchsetzung: Review; permanent. · seit slice-330
    Ausgenommen von den Durchstichen an der Closure ist ein Diff allein in umgestellten Adapter-Projekten (allein Zeile
    „Umgestellte Adapter“ in `SPEC-542` Anm. 10 Nr. 9; ein Projekt der Zeile „Teilweise umgestellte Adapter“ zählt
    nicht), im Core (`blf/core/`, `iam/application/`) und in Dateien der Ausnahme (unter `docs/`, `spec/`, `stempel/`,
    `.claude/`, `.harness/` und jede Markdown-Datei). Jeder Slice belegt an der Closure einen gültigen Stempel jeder
    Einheit unter `make integration-test`, auch bei einem Diff allein aus Dateien der Ausnahme (`make stempel-check`
    nennt keine Einheit ohne gültigen Stempel); fehlt einer, fährt der Lauf `make integration-test` und committet die
    Stempel (§Übergang von
    [ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md)). Durchsetzung: Review und Verifikation;
    Auflösungs-Trigger: vollständige Umstellung nach §Übergang. · seit slice-384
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
19. **Zu jedem neuen oder geänderten Wächter die rot färbende Mutation benennen**
    (`AGENTS.md` §3.6). Ein grüner Gate-Lauf belegt nur, dass nichts *bricht* — nicht, dass
    der Wächter greift. Pro Zusage also: *welche Änderung am geprüften Code müsste diesen
    Test rot machen, und wurde sie einmal gesehen?* Wo die Antwort dauerhaft interessant
    ist, gehört sie in den Mutations-Sensor deines Repos (falls vorhanden); wo sie einmalig ist, in
    den Bericht. **Keine Antwort ist ein Befund**, kein Formfehler — die Klasse „Zusage greift
    weiter als Abdeckung" ist in der Praxis teuer erkauft.
20. **Jeden in diesem Lauf neu geschriebenen oder geänderten Kommentar gegen `AGENTS.md` §3.7
    prüfen** (Code, Konfiguration, Skripte). Die Probe: beschreibt der Satz den **Ist-Zustand**
    (indikativ, auflösbar), oder trägt er eine Slice-Nummer als Begründung, ein „(… , entschieden)"
    ohne Anker-Form, oder einen Konjunktiv über eine verworfene Alternative bzw. eine noch nicht
    existierende künftige Änderung (**„sobald Slice X das tut …"**)? Herkunft steht nur als **ein**
    auflösbares Feld in den dort genannten Formen (`LH-*`, `ADR-*`, `· seit wave-<Kennung>`, wellenlos
    `· seit slice-<Kennung>`) — alles andere ist Zustand, keine Chronik, und wird vor der Übergabe
    umformuliert statt mitgeschleift.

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
