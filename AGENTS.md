# AGENTS.md — Briefing für AI-Coding-Agenten

---

## 1. Was diese Datei ist

Onboarding-Briefing für jede AI-Session, die in diesem Repo Code oder
Dokumentation ändert. Sie verweist auf die kanonischen Quellen und
formuliert die Hard Rules, die der Implementer-Agent immer
einhalten muss.

Regeln dieser Datei: Baseline-Regelwerk `modul-09-implementierung.md`
§Ziel-Form: AGENTS.md — sie trägt Hard Rules und Pointer auf kanonische
Quellen, sie dupliziert deren Inhalt nicht; sonst entsteht Drift.

**Bei Konflikt zwischen dieser Datei und einer kanonischen Quelle gilt
die kanonische Quelle** (Source Precedence — siehe
`harness/README.md`).

Strukturregeln (ID-Schemata, Verzeichniskonvention, Adaptionen ggü.
Baseline, Modus-Deklarationen pro Sub-Area, Zusatzklassen für
Sensors-Bindung) leben in
[`harness/conventions.md`](harness/conventions.md).

Das **Regelwerk der adoptierten Baseline** ist die **präsente,
nachschlagbare Vertiefung** zu diesem Briefing: ein self-navigierbares
**Modul-Bundle** (`README.md` = Index). Beim Bootstrap wird das
self-contained Release-ZIP
(<https://github.com/pt9912/ai-harness-course/releases/download/v7.0.0/lab-regelwerk.zip>)
**committet vendored** unter `.harness/baseline/<tag>/{regelwerk,templates}/`
(Regelwerk *und* Templates parallel, netzlos materialisiert samt `SHA256SUMS`
— Vorgehen siehe
Baseline-Regelwerk `modul-02-harness-bootstrap.md`;
Quelle/Stand in [`harness/conventions.md`](harness/conventions.md) §Baseline).

Die verkörperte Form (dieses Briefing, die Konventionen, deine
ausgefüllten Artefakte) **führt**; das Regelwerk wird **pro Entscheidung
nachgeschlagen, deren
operative Detailtiefe das Briefing nicht trägt** — Trigger-Klassen,
Sub-Area-Qualifikation, Carveout-vs-Reconciliation, Modus-Diagnose. Dabei
**nur den benötigten Abschnitt** laden (README ist der Index), **nicht das
ganze Regelwerk im Kontext halten**. Breiterer Pflicht-Blick bleibt bei:
Bootstrap, Änderung an [`harness/conventions.md`](harness/conventions.md)
(Adaptionen `MR-<NNN>`, Source-Precedence, ID-Schema), Drift-Audit gegen die
Baseline (Baseline-Regelwerk `modul-02-harness-bootstrap.md`
§Freshness-Audit der vendored Baseline — darunter die Stichprobe gegen
den Bestand, die auch bei aktuellem Pin läuft). Derivativ: bei Konflikt gelten die kanonischen Quellen.

Die **Skelett-Vorlagen** der Baseline liegen **vendored** unter
`.harness/baseline/<tag>/templates/` (aus demselben Baseline-Bundle) und
tragen zwei Rollen: als **Referenz-Form**, auf die das Regelwerk mit
`../templates/…` als „Ziel-Form" verweist (netzlos, weil parallel zu
`regelwerk/` vendored), und als Vorlage, die beim Anlegen neuer Artefakte
(ADR, Slice, Welle, Carveout, Review-Report) **kopiert und ausgefüllt** wird
statt frei zu formulieren.

## 2. Kanonische Quellen (Source Precedence)

In dieser Reihenfolge:

1. [`spec/lastenheft.md`](spec/lastenheft.md) — vertraglich abnahmebindend.
2. [`spec/specification.md`](spec/specification.md) — technisch verbindlich, fortschreibbar.
3. [`spec/architecture.md`](spec/architecture.md) — Komponenten- und Sequenzsicht.
4. [`docs/plan/adr/`](docs/plan/adr/) — ADR-Verzeichnis und -Index.
5. [`docs/plan/planning/in-progress/roadmap.md`](docs/plan/planning/in-progress/roadmap.md) — Wellen-Sequenz.
6. `docs/user/*` *(falls vorhanden)* — Operations, Quality, Releasing. <!-- d-check:ignore (Verzeichnis optional) -->
7. [`README.md`](README.md) — Projekt-Überblick.
8. **AGENTS.md (diese Datei).**
9. [`harness/README.md`](harness/README.md) — Harness-Einstieg.

## 3. Harte Regeln



### 3.1 Gepinnte Werkzeuge

Build, Tests und Gates laufen über `make`. Welche Version eines Werkzeugs gilt, steht im Repo: `d-check.mk`,
`a-check.mk`, `tools/repo/tool-pins.txt`, die Inventare der Umgebungsprüfung und die Build-Konfiguration
(`gradle/libs.versions.toml`, `gradle/jvm-targets.properties`, `gradle/wrapper/gradle-wrapper.properties`,
`gradle/verification-metadata.xml`).
Einen Rechner richtet `./.viper.sh` ein.
Testumgebungen (Datenbanken, Keycloak, Broker, Verzeichnisdienste) laufen mit Docker Compose aus per Digest
gepinnten Images.

**Falsch:** ein Skript oder Target benutzt ein Werkzeug, das weder gepinnt ist noch in einem Inventar steht.
**Richtig:** Das Werkzeug kommt mit Pin bzw. Prüfform dorthin; neue Targets entstehen in `repo.mk` und bekommen
ihre Zeile in `harness/README.md` §Sensors.

**Begründung:** Toolchain-Reproduzierbarkeit — der Pin legt fest, die Prüfung belegt.

**Durchsetzung:** `make environment-check`, `make environment-check-repo`, `make d-check-verify`,
`make build-tools-verify` und `make a-check-verify` stehen in `make gates`; `make build-tools-verify` prüft die
Versionen der Build-Werkzeuge aus `tools/repo/tool-pins.txt` und von Gradle, `make a-check-verify` Digest und Version
von a-check aus `a-check.mk`.

Kommt eine Abhängigkeit neu in eine `verification-metadata.xml` (`make build-checksums` schreibt allein die
Prüfsumme des geladenen Artefakts), nennt der Slice-Plan je Komponente Version, Repository und ob eine Signatur geprüft
ist; eine Vorabversion oder eine Komponente ohne geprüfte Herkunft legt er dem Menschen vor, bevor die Prüfsumme
committet wird. Grenze: Die Prüfsumme hält das Artefakt gegen spätere Änderung, nicht gegen eine falsche Herkunft beim
ersten Laden. · seit wave-001-geruest-und-gates — Durchsetzung: Review; Auflösungs-Trigger: Ein Lauf prüft beim
Schreiben der Prüfsummen die Signaturen.

### 3.2 Suppression-Verbot



Inline-Suppression ist verboten: kein `@Suppress("...")` (Kotlin, Detekt,
Compiler-Warnungen), kein `@SuppressWarnings("...")` (Java). Eine Ausnahme
lebt in der zentralen Konfigurationsdatei des jeweiligen Linters mit
Begründung, nie am Code.

**Falsch:** `@Suppress("MagicNumber")` an der Klasse.
**Richtig:** Ausnahme mit Begründung in der Linter-Konfiguration, oder den
Befund beheben.

**Durchsetzung:** `make solid-check` in `make gates` bricht Inline-Suppression
(`SOLID-SUP-01`); was es nicht sieht, steht in
[`harness/sensors/solid-check.md`](harness/sensors/solid-check.md) §Grenze, dort
hält der Reviewer die Regel. Die Regel gilt permanent.

### 3.3 git mv + Inhaltsänderung = zwei Commits

Wenn eine Datei verschoben **und** der Inhalt umgeschrieben wird, sind das
zwei Commits — der Move-Commit bleibt rein (Git erkennt R-Rename). Welcher
zuerst kommt, sagt der Vorgang:

1. Regelfall: `git mv source target` → eigener Commit, dann Inhalt umschreiben.
2. Lifecycle-Übergang nach `done/`: erst der Inhalt (DoD-Häkchen,
   Closure-Notiz), dann der reine `git mv` — die Notiz ist die Bedingung für
   `done/`, nicht ihre Folge.

**Begründung:** Sonst fällt die Rename-Detection unter die 50%-
Similarity-Schwelle und `git log --follow` wird unzuverlässig.

### 3.4 Architektur ist sprach- und meilensteinfrei

`spec/architecture.md` darf Pfade zu **Code-Modulen** referenzieren
(`src/service/`), aber **keine** Wellen, Slices, Commit-Hashes oder
Closure-Daten. Die zeitliche Schicht lebt in
`docs/plan/planning/` und den späteren Closure-Notizen. Auch **keine
ADR-Bezüge**: Die Sicht steht im Stabilitäts-Rang über der ADR; welche ADR
eine Aussage verbindlich macht, deklariert die ADR in ihrem `Schärft:`-Feld.

Diese Regel ist *verkörpert*, nicht hier entschieden — sie folgt aus dem
Sicht-Stratum (Baseline-Regelwerk `modul-03-spec.md`
§Ziel-Form: Architektur-Sicht).

### 3.5 ADRs sind nach `Accepted` immutable

Eine ADR mit Status `Accepted` wird nicht inhaltlich überschrieben.
Korrekturen entstehen als neue ADR mit `Supersedes ADR-NNNN`.

### 3.6 Gates dürfen nicht ohne ADR gelockert werden

Jede Schwellen-Senkung (Coverage, Linter-Strenge, Architekturregel)
ist ein ADR, kein Kommentar im Review. Eine befristete Ausnahme für einen Teil (einen
Layer, einen Pfad) ist keine Senkung, sondern ein Carveout mit Trigger und
Folge-Slice; die Schwelle selbst bleibt.

### 3.7 Ein Kommentar beschreibt, was da ist

Gilt für Code, Konfiguration und Skripte — und für Zustandsfelder (unten).
Ein Kommentar trägt eine dieser Klassen — **Zusage · Kopplung · Abgrenzung ·
Rang-Zeiger · Grenze** — und schreibt an den, der die Stelle *ändert*, nicht an den, der die
Entscheidung *trifft*. Regeln dieser Sektion: Baseline-Regelwerk
`grundlagen-harness-dateien.md` §Was ein Kommentar trägt.

**Falsch:** „Ohne dieses Feld behauptete die Ausgabe eine Verteilung,
die nicht stattgefunden hat" — Konjunktiv über die verworfene Alternative.
**Richtig:** „Verteilt ist wahr, wenn die Splitting-Regel angewendet
werden konnte" — Indikativ über den Zustand.

**Falsch:** „die frühere Fassung prüfte nur die Länge" — beschreibt
abwesenden Text.
**Richtig:** die geltende Zusage nennen; die vorige hält `git`.

**Zustandsfelder ebenso:** Eine `Stand`-/`Status`-Zelle in Roadmap,
Beobachtungs-Register oder Meilenstein-Tabelle nennt den Zustand und den Beleg
als auflösbaren Anker, nicht die Chronik; das Drift-Log der Roadmap trägt nur
Umplanungen, keine Schließungen und keine erreichten Meilensteine.

**Begründung:** Die Abwägung gehört in die ADR, die Historie in `git`, die
Herkunft in **ein** auflösbares Feld (`LH-*`, `ADR-*`, `· seit wave-<Kennung>`).
Was daneben steht, liest jeder Lauf mit und bezahlt es mit Kontext.

Ein Kommentar sagt nur, was die Stelle darunter hat: Prüfung, Gegenstand und Folge eines Bruchs stimmen mit dem Code
überein, und das KDoc eines Tests nennt, was der Fall belegt, nicht, was er verifiziert haben soll. Kein Gate liest
das; das Review liest die Behauptung gegen die Stelle. · seit slice-113 — Durchsetzung: Review; permanent.





### 3.8 Einen Stempel schreibt allein der Lauf seiner Einheit

Eine Datei unter `stempel/` entsteht und ändert sich nur durch den Lauf ihrer Einheit nach beobachtetem `PASS` —
`make test` für einen Test-Task, das Target des Gates für seinen Fixture-Satz
([ADR-0070](docs/plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)). Ein Merge-Konflikt dort ist harmlos: Jede
Auflösung ist sicher, ein unpassender Stempel lässt die Einheit fahren.

Gilt für eine Integrationseinheit die Freigabe nach
[ADR-0249](docs/plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md), entsteht ihr Stempel auch, wenn der Lauf
Testklassen mit unverändertem Eingang übernimmt. Die Einträge je Testklasse schreibt ebenso allein der Lauf der Einheit;
für sie gilt dasselbe Verbot.

**Falsch:** einen Stempel von Hand schreiben, kopieren oder seinen Hash nachtragen, damit ein Test nicht fährt.
**Richtig:** `make gates` fahren und die Stempel committen, die der Lauf schreibt.

**Begründung:** Ein übernommenes Ergebnis zählt als `PASS`, weil ein Lauf mit gleichem Eingang es beobachtet hat; ein
von Hand geschriebener Stempel behauptet einen Lauf, den es nicht gab.

**Durchsetzung:** `make stempel-check` in `make gates` weist Stempel ohne Einheit, ohne `PASS` und mit fremdem Feld
ab. Einen von Hand geschriebenen Stempel mit passendem Hash findet kein Lauf von sich aus; hier und darüber hinaus
hält der Reviewer die Regel. Auflösungs-Trigger: Die ADR wird `Deprecated` oder abgelöst.

### 3.9 Fachliche Gleichheit folgt der Wertsemantik

Das Review prüft bei fachlicher Gleichheit die Wertsemantik und die vorgelagerte Gültigkeitsprüfung.
Ein Fall belegt die Gleichheit bei zwei zulässigen Kodierungen desselben Werts. Verlangt der Vertrag eine
kanonische Eingabe, belegt ein Gegenfall die Abweisung der unzulässigen Form vor Vergleich oder Replay.
· seit wave-003-persistenz — Durchsetzung: Review; permanent.

## 4. Quality Gates

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-harness-dateien.md`
§harness/README.md als Einstiegspunkt. Der Gate-Index steht **einmal**, in
[`harness/README.md`](harness/README.md) §Sensors — dort steht auch die
*Bindung* jedes Targets; Targets aus Werkzeug-Fragmenten stehen in dem Teil des
Werkzeugs, den §Sensors verlinkt. Diese Datei führt die Liste nicht.

Kein Target nennen, das im Makefile nicht existiert — auch nicht in Prosa.

Ändert ein Lauf, was ein Target fährt (neue Fälle, neue Testumgebung, neue Bindung), zieht er dessen Zeile in
`harness/README.md` §Sensors und die Sensor-Beschreibung unter `harness/sensors/`, auf die sie zeigt, im selben Commit
nach. · seit wave-010-durchstich, Sensor-Beschreibung seit slice-321 — Durchsetzung: Review; permanent.

Eine Target-Zeile oder Sensor-Beschreibung nennt eine Zahl aus dem Bestand (Beispiele, Fixtures, Befunde, Dateien) nur,
wenn ein Lauf sie gegen den Bestand hält, etwa eine Konstante, die das Skript prüft; sonst nennt sie keine Zahl.
· seit wave-001-geruest-und-gates — Durchsetzung: Review; permanent.

## 5. Dokumentations-Regeln



| # | Regel | Datei |
|---|---|---|
| 1 | **Anforderungs-IDs und ADR-Nummern** müssen in Commits referenziert sein — sie sagen, welche Zusage oder Entscheidung berührt ist. Struktur-IDs (`SPEC-<NNN>`, `ARC-<NNN>`) adressieren *innerhalb* der Spec und gehören nicht in die Commit-Message. | `.githooks/commit-msg` weist beides ab, nach `make hooks-install` |
| 2 | Vergeben werden IDs beim Spec-/ADR-Schreiben nach dem in `harness/conventions.md` deklarierten ID-Schema (Default: `<PREFIX>-FA-<NN>` / `<PREFIX>-QA-<NN>` / `<PREFIX>-RB-<NN>` aus dem Lastenheft, `SPEC-<NNN>` in der Spezifikation, `ARC-<NNN>` in der Sicht, ADR-Nummern über den ADR-Index) — nie ad hoc im Commit bzw. Slice. | — |
| 3 | Neue ADRs müssen den ADR-Index aktualisieren. | — |
| 4 | Roadmap/Status-Geschichte lebt in `docs/plan/planning/`, nicht in `spec/architecture.md`. | — |

## 6. Minimal Agent Workflow

Pro Slice:

1. `harness/README.md` lesen.
2. Relevante kanonische Quelle lesen (Source Precedence beachten).
3. Betroffene Requirement-/ADR-IDs identifizieren.
4. Kleinste sinnvolle Änderung planen.
5. Engsten nützlichen Sensor laufen lassen.
6. Repo-weiten Gate-Lauf vor Handoff (`make gates`); für einen reinen Doku-Stand genügt `make docs-check-host`
   (`SPEC-054`, Menge in [`tools/repo/doku-weg.sh`](tools/repo/doku-weg.sh)).
7. Doku/Indizes aktualisieren, falls ein öffentlicher Vertrag berührt.
8. Ausgeführte Sensors und verbleibende Risiken berichten — keine Erfolgsmeldung ohne Gate-Ausführung;
   bei einem reinen Doku-Stand ist das `make docs-check-host`.

**Parallele Läufe.** Das WIP-Limit zählt pro Lauf — je Lauf ein `git worktree`
(oder ein weiterer Klon) und ein Zweig. Läuft dieser Workflow parallel zu einem
anderen, bekommt er nach dem Anspruchs-Commit auf dem Hauptzweig seinen eigenen
Zweig **und** Arbeitsbaum —
`bash tools/repo/worktree-add.sh ../<repo>-<lauf> <branch-name>` oder ein weiterer Klon —,
und `Verantwortlich:` nennt Person und Zweig. Nie zwei Läufe in derselben
Arbeitskopie: Der zweite überschreibt den ersten still. Der Arbeitsbaum liegt
neben dem Repo, nicht darin, sonst sehen die Gates ihn als zweite Kopie. Ein
`.gitignore`-Eintrag hilft dem Gate nicht, für git gehört der Pfad trotzdem
hinein; legt ein Werkzeug ihn ins Repo (etwa Claude Code unter
`.claude/worktrees/`), steht der Pfad im `ignore` der `.d-check.yml`. Ein Slice
gehört einem Implementer-Lauf (Baseline-Regelwerk
`modul-05-planning-harness.md` §Lifecycle als State Machine).

Dasselbe gilt innerhalb eines Laufs: Eine Mutationsprobe, ein Review oder ein Messlauf auf festem Stand läuft in einer
Wegwerfkopie des committeten Stands oder in einem eigenen Arbeitsbaum, nie in der Arbeitskopie, in der zugleich
geändert wird. · seit wave-010-durchstich — Durchsetzung: Review; permanent.

Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt. Lief er vor einem Rebase, nennt er den
Vorgänger auf dem Hauptzweig und die Dateien, die sich bis zum belegten Stand ändern, oder er läuft neu.
· seit wave-010-durchstich — Durchsetzung: Review und Verifikation; permanent.

Die Speicher- und Werkzeugprüfung für parallele Läufe und Pushes steht in
[.claude/commands/implement-slice.md](.claude/commands/implement-slice.md) unter „Läufe und Speicher“.

Dieser Workflow deckt ausschließlich die Implementer-Rolle ab. Schritt 8
ist der Rollenwechsel, kein Abschluss: Bericht → Handoff an Reviewer
(`.harness/skills/reviewer.md`, siehe `harness/README.md` §Guides) →
Verifier. Kein Self-Review — anderer Kontext findet andere Findings,
derselbe Kontext dieselben blinden Flecken (Baseline-Regelwerk
`modul-08-agentenrollen.md`).
