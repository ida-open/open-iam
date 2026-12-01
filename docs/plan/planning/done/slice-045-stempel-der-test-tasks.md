# Slice slice-045: Stempel für die Test-Tasks mit `make stempel-check` und Stichprobe

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (Grenze: ein nicht
ausgeführter Contract-Test oder E2E-Lauf wird nie übernommen);
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `specification.md §7` (neuer Eintrag mit eigener `SPEC`-Kennung) · `SPEC-024` ·
`SPEC-121` · `SPEC-111` · `SPEC-065`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig `slice-045`

**Autor:** Claude Code (Planner). **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make gates` übernimmt das Ergebnis eines Test-Tasks (je Gradle-Projekt mit Tests und je JDK), dessen
Eingänge sich seit seinem letzten beobachteten `PASS` nicht geändert haben, aus einem eingecheckten Stempel und weist
es als `PASS` mit Herkunft aus; je Lauf fährt eine rotierende Stichprobe zwei gestempelte Einheiten trotzdem
([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Stempel der Fixture-Sätze (Beispiele von `architecture-check`, Fixtures von `make solid-check`) — `slice-046`; sie
  setzen `slice-047` voraus und brauchen den Mechanismus aus diesem Slice.
- Stempel für die Prüfungen aus ADR Nr. 3 — `architecture-check`, Umgebung und Versionen, `make docs-check`,
  `make compose-pin-check`, das Übersetzen, `make durchstich`, Tests mit Testumgebung, Contract-Tests und E2E —: Die ADR
  schließt sie aus, sie laufen in jedem `make gates`.
- Ein Volllauf zum Release oder zur Closure einer Welle — die ADR verwirft ihn (Option C); die Gegenprobe ist
  die Stichprobe.
- Einheiten feiner als ein Test-Task, Build-Cache und Up-to-date-Prüfung von Gradle — verworfene Optionen B und E.
- Ein Wächter gegen Schreibzugriffe auf `stempel/` (Hook) — die ADR führt ihn nur als Kandidaten; gehärtet wird ein
  Wächter erst nach Beobachtung (Baseline-Regelwerk `modul-13-quality-gates.md` §Guard-Härtung).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Spezifikation führt in §7 den Eintrag mit eigener `SPEC`-Kennung nach der Folgepflicht von
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): Kennung der Test-Einheit (Projekt und JDK),
      Ort und Format der Stempel, Eingänge (Nr. 4 a) und c)), Hash-Funktion samt Selbstprobe und „nicht stempelbar“
      (Nr. 5), Rahmen (Nr. 6), Stichprobe (Nr. 8), `make stempel-check`, und das übernommene Ergebnis als `PASS` mit
      Herkunft, eingeordnet gegen `SPEC-121` Nr. 2, `SPEC-111` und `SPEC-065`; die Zeile von `SPEC-024` nennt die
      Übernahme. Die Menge der Einheiten nennt in diesem Slice allein Test-Tasks.
      Beleg: `SPEC-513` (`57ca58c`, Nr. 5 nachgezogen in `a86ea9f`), Verifikation DoD-Zeile 1; offen V-6 (§7).
- [x] `make test` übernimmt jeden Test-Task, dessen Eingangs-Hash dem seines Stempels gleicht, und fährt jeden anderen
      samt der Stichprobe; nach beobachtetem `PASS` schreibt der Lauf den Stempel, nach `FAIL` oder `ERROR` keinen. Die
      Hülle liefert Gradle im Lauf, der übersetzt; die Test-Tasks laufen im Rahmen nach Nr. 6, und der Kommentar an
      ihnen in `build-logic` sagt, was gilt. Der Bericht nennt je Einheit „gelaufen“, „Stichprobe“ oder „übernommen“
      mit Kennung und Hash und die Zahl der übernommenen (Trigger der ADR: weniger als ein Viertel). Belege: Ein Commit
      allein unter `docs/` fährt nur die Stichprobe; eine Änderung in einem Projekt fährt dessen Tests und die der
      Projekte, die es erreichen.
      Beleg: Verifikation P1 (Änderung in `blf-rules` fährt genau dessen Einheiten und die der drei Projekte, die es
      erreichen), P2 (allein `docs/`: nur die Stichprobe), P3/P3b, P4 (Gradle rot: kein Stempel), P12, P15; Messung auf
      dem Closure-Stand in §7. Offen V-1 und V-2 (§7).
- [x] `make stempel-check` hängt an `GATE_CHECKS`, nach den Einheiten und vor dem Gate-Nachweis, auch unter
      `make -j`. Je Fitness Function der ADR ist der rote Fall belegt: ein abweichender Werkzeugsatz (Exit 2 der
      Selbstprobe); ein Stempel für den Durchstich, ein `FAIL`, der Stempel eines entfernten Projekts und ein
      unbekanntes Feld (`make stempel-check` rot); ein von Hand geschriebener, passender Stempel für einen
      fehlschlagenden Test, den die Stichprobe trifft (`make gates` Exit 1 mit Einheit und Stempel).
      Beleg: Verifikation P11, P7, P13, P5b, `make -j4 gates`. Abgehakt mit benannter Abweichung: `make gates` endet
      mit Exit 2, Exit 1 trägt das Skript (V-3, A-1); den `FAIL`-Stempel weist `stempel.sh check` direkt ab, weil
      `make test` ihn vorher überschreibt (V-7). §7.
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 auf `b444395`); Closure-Lauf (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: Report von open-iam-w3 (Implementer open-iam-w1); Nachblick ohne Dokument, die Schließung von F-1 und
      F-2 belegen die Proben der Verifikation (P4, P4b, P4c, P10); §7.
- [x] Doku-Update: eine Zeile für `make stempel-check` in `harness/README.md` §Sensors mit Bindung an
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `docs/developer/bauen-und-testen.md`, die
      Hard Rule „Einen Stempel schreibt allein der Lauf seiner Einheit“ in `AGENTS.md` §3 (Auflösungs-Trigger: die ADR
      wird `Deprecated` oder abgelöst), Treiber in `.gitattributes` und `make hooks-install`.
      Beleg: Verifikation DoD-Zeile Doku-Update (Hard Rule als `AGENTS.md` §3.8, Zeile auch für `make stempel-treiber`,
      Treiber wirksam P14); V-9 in §7.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` §7 | update | neuer Eintrag und Zeile von `SPEC-024`; ohne ihn wird nichts übernommen |
| `tools/repo/stempel.sh` | neu | eine Stelle für Hash-Funktion samt Eingangsliste und Selbstprobe (ADR Nr. 4 c), 5), Plan mit Stichprobe (Nr. 8), Abschluss mit Stempel und Bericht (Nr. 7) und `check` (Fitness Function); nach dem Review: Stempel nur nach Gradle-Exit 0, Glob-Fall in der Selbstprobe |
| `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` | neu | Hülle je Projekt aus den aufgelösten Klassenpfaden, Task `stempelPlan` am Wurzelprojekt, `onlyIf` und leeres Arbeitsverzeichnis der Test-Tasks (Nr. 4 a), 6); wirkt allein, wenn `make test` den Lauf setzt |
| `build-logic/src/main/kotlin/openiam.library.gradle.kts`, `build.gradle.kts` | update | je eine Zeile `id("openiam.stempel")`; Kommentar an den Test-Tasks nennt die Übernahme |
| `tools/repo/gradle.sh` (Einstieg von `make test`) | update | Exit 2 bei Init-Skript oder `gradle.properties` im Gradle-User-Home; `test` mit fester Umgebung, `--continue`, Laufverzeichnis außerhalb des Baums, danach `stempel.sh abschluss` |
| `tools/repo/environment-inventory.txt` | update | Werkzeuge der Hash-Funktion und des Rahmens (`env`, `mkdir`, `rm`, `mv`, `chmod`, `ln`, `cat` und weitere; Verifikation zu `AGENTS.md` §3.1) |
| `stempel/` | neu | je Einheit eine Datei, Dateiname = Kennung (Nr. 7) |
| `repo.mk`, `.gitattributes` | update | angehängter Block: Target `stempel-check` (nach `test`, vor dem Nachweis), Target `stempel-treiber` als Vorbedingung von `make hooks-install`; Treiber für `stempel/` |
| `harness/README.md`, `docs/developer/bauen-und-testen.md`, `AGENTS.md` §3.8 | update | Zeilen der Targets `stempel-check` und `stempel-treiber`, Bedienung, Hard Rule |

Ansatz:

- Die Spezifikation zuerst; bis der Eintrag auf dem Zweig steht, gilt `SPEC-121` Nr. 2 wörtlich, und nichts wird
  übernommen.
- Kennung der Einheit `test-<projekt>-jdk<n>`, `n` aus der Systemeigenschaft `openiam.jvm.test` des Test-Tasks;
  Einheit ist ein Test-Task `test` oder `testJdk<n>` eines Projekts mit Testquellen.
- Ein Gradle-Lauf, nicht zwei: Ein Lauf ohne Tests kostet gemessen ≈ 10 s, ein zweiter Lauf fräße die Ersparnis.
  Jedes Projekt schreibt in Task `stempelHuelle` seine Hülle in das Laufverzeichnis; `stempelPlan` (Exec am
  Wurzelprojekt) ruft `stempel.sh plan`, hängt an allen `stempelHuelle` und läuft vor jedem Test-Task; der Test-Task
  fährt per `onlyIf`, wenn der Plan ihn nicht übernimmt. Der Plan löscht die Testberichte jeder Einheit, die fährt;
  fährt sie dann doch nicht, ist sie `ERROR`.
- Hash: eine Tabelle über `git ls-files -co --exclude-standard` mit `sha256sum -z`, je Einheit die Dateien unter ihren
  Eingangspfaden (Pathspec). Stichprobe aus dem Hash derselben Funktion über alle Dateien ohne `stempel/`;
  `STICHPROBE=<Kennung>[,<Kennung>]` legt sie für den roten Beleg fest.
- `make stempel-check` liest die Einheiten des letzten `make test` aus `build/stempel/einheiten`; in `make gates` steht
  es nach `test`. Ohne Liste Exit 2.
- Selbstprobe mit festen Werten für Betriebssystem und Architektur, damit der bekannte Hash nicht am Rechner hängt.
- Nachgezogen nach dem Bau (`8fdaa7f`): Glob-Pfade des Rahmens fragen ignorierte Dateien ohne `--directory` ab, sonst
  meldet git jedes ignorierte Verzeichnis, und im Hauptbaum war keine Einheit stempelbar; ein leeres Feld des Plans
  steht als `-`.
- Nachgezogen nach dem Review (`a86ea9f`): Endet Gradle nicht mit Exit 0, verliert jede gefahrene Einheit ihren
  Stempel, gleich was ihr Bericht sagt (F-1, `SPEC-513` Nr. 5); die Selbstprobe enthält ein ignoriertes Verzeichnis
  außerhalb der Eingänge neben einem Glob-Eingang (F-2). Danach schrieb `188f98a` alle Stempel neu.
- `STICHPROBE` wirkt in jedem Lauf, nicht allein im roten Beleg (`SPEC-513` Nr. 6); der Bericht unterscheidet eine
  festgelegte Auswahl nicht von einer rotierten (F-4, §7).

**Out-of-Scope der Plan-Ausgabe:** wie §1; dazu kein Wächter, der Testumgebungen im Test-Task erkennt (ADR, Negativ).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) steht auf
`main` auf `Accepted`.

Warum die Annahme Start-Trigger ist und der Slice die ADR nicht erprobt: Die Übernahme ist nach ADR Nr. 1 eine
Lockerung im Sinn von `AGENTS.md` §3.6, und die verlangt eine Entscheidung, keinen Vorschlag. Der neue Eintrag der
Spezifikation stellt übernommene Ergebnisse neben `SPEC-121` Nr. 2; eine solche Schärfung stützt sich auf eine
angenommene ADR, sonst schärft ein Vorschlag die Technik. Ein Vorlauf ohne Übernahme (Hash und Eingangs-Fixtures
allein) brächte dem Auftrag nichts und nähme die Annahme mit Code vorweg, den sie noch ändern kann.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Spezifikation, Übernahme und Prüfung passen nicht in eine
  Review-Sitzung. Der Schnitt dann: Spezifikation, Hash-Funktion und `make stempel-check` zuerst, Übernahme und
  Stichprobe danach.
- `in-progress` → `open` (blockiert): Gradle nennt die Hülle eines Test-Tasks nicht netzlos, oder ein Test hängt an
  einem Eingang außerhalb von ADR Nr. 4, der sich nicht in den Rahmen holen lässt — die Frage geht an den Architect
  (Folge-ADR).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; auf dem Closure-Stand fährt `make gates` nach einem Commit allein unter `docs/` außer der Stichprobe
keinen Test-Task (Zahl im Bericht); die roten Fälle sind belegt; Review-Report und Closure-Notiz mit Lerneintrag
liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Test liest eine Datei außerhalb seiner Eingänge, etwa über einen absoluten Pfad; ein übernommenes `PASS` hält
  dann, bis die Stichprobe die Einheit trifft. — **Ausgang:** entfallen (Begründung in §7).
- Gradle braucht für Übersetzen und Hülle auch nach einer reinen Doku-Änderung eine Konfigurationsphase; bei wenigen
  Tests frisst sie die Ersparnis. — **Ausgang:** entfallen (Dauer und Zahl in §7).
- Parallele Slices (`slice-005`, `slice-047`, `wave-010-durchstich`) ändern `build-logic/` und damit den Hash jeder
  Test-Einheit; ihre Merges tragen Konflikte an Stempeldateien (Trigger der ADR: mehr als fünf von Hand in einer
  Welle). — **Ausgang:** entfallen (Zahl in §7).
- `make stempel-check` erkennt Test-Tasks an ihrer Form (`test`, `testJdk<n>`); ein Test-Task anderer Form passiert am
  Rand ungeprüft. Tritt das ein, ist es der dritte Beleg von `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` und braucht
  einen eigenen Slice. — **Ausgang:** weiter offen: → `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (§7).
- Grenze aus der Umsetzung: `make` endet bei jedem gescheiterten Target mit Exit 2; Exit 1 der Stichprobe und von
  `make stempel-check` trägt allein das Skript (`tools/repo/stempel.sh`), nicht `make gates`. — **Ausgang:**
  entfallen (Begründung in §7).
- Grenze aus der Umsetzung: `make stempel-check` liest die Einheiten des letzten `make test` und fährt es darum vorher,
  auch einzeln aufgerufen. — **Ausgang:** entfallen (Begründung in §7).
- Grenze aus der Umsetzung: Ein Gradle-Lauf ohne Tests braucht gemessen ≈ 10 s (Konfiguration, Prüfung der
  Übersetzung); mit 20 Einheiten spart die Übernahme heute ≈ 4 s je Lauf. — **Ausgang:** entfallen (Dauer in §7).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** `make gates` übernimmt die Test-Einheiten mit unverändertem Eingangs-Hash und fährt die
  übrigen samt Stichprobe; die Verifikation fand jeden roten Fall der Fitness Function aus dem behaupteten Grund rot,
  und die Ausgänge, die [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) für H1 bis H6 und w1 #1 bis
  #10 zusagt, hält der Code (Review §Ausgänge der ADR, Verifikation zur ADR gegen die Umsetzung).
- **Messung im Closure-Lauf** (§5, V-10): Rechner w1, Stand `8a73dbb`, Arbeitsbaum allein unter `docs/` geändert (der
  Hash liest den Arbeitsbaum). `make gates` Exit 0 in 21,2 s, Last 0,3 bis 0,8; 22 von 24 Einheiten übernommen,
  Gradle fuhr allein die beiden Test-Tasks der Stichprobe (`test-blf-engine-jdk25`,
  `test-blf-persistence-postgresql-jdk21`, je `PASS`) und meldete `BUILD SUCCESSFUL in 13s`.
  Davor, ohne Änderung und als erster Lauf des frischen Arbeitsbaums (Übersetzen): 46,7 s, Last 0,2 bis 2,8, 22 von 24,
  Gradle 38 s.
- **Beobachtung für das Trigger-Audit der Welle** (V-10): Die Verifikation maß `make gates` mit 54,4 s, als ersten Lauf
  im frischen Arbeitsbaum unter Last ≈ 4; der Trigger der ADR, „mit gültigen Stempeln im Mittel einer Welle länger als
  60 s“, ist nicht eingetreten, der Abstand aber klein. Die übrigen Messgrößen der Trigger auf diesem Stand: 22 von 24
  übernommen (Schwelle: ein Viertel), 0 von 24 nicht stempelbar, kein von Hand aufgelöster Merge-Konflikt unter
  `stempel/` (Risiko 3); außerhalb der provozierten Proben fand keine Stichprobe eine Einheit mit passendem Stempel
  nicht `PASS`.
- **Was ging anders als geplant:**
  - Die Glob-Pfade des Rahmens fragten ignorierte Dateien mit `git ls-files --directory` ab; im Hauptbaum meldete git
    dadurch `.harness/state/` für jeden Glob-Pfad, und keine Einheit war stempelbar („0 von 0“, `make gates` grün).
    In einem Worktree ist `.harness/state` eine nicht ignorierte Verknüpfung, dort blieb der Fehler unsichtbar;
    entdeckt erst im Hauptbaum, behoben in `8fdaa7f` (Steering-Loop-Eintrag unten).
  - Das Ergebnis einer Einheit kam allein aus ihren Testberichten; ein Test-Task, den Gradle rot meldete, ohne dass
    ein Bericht einen Fehler trug, hinterließ einen `PASS`-Stempel (Review F-1, HIGH). Die Selbstprobe enthielt den
    Fall aus `8fdaa7f` nicht (F-2, MEDIUM). Beide korrigiert in `a86ea9f`, Stempel neu in `188f98a`; die Verifikation
    belegt die Schließung (P4, P4b, P4c, P10).
  - Übernahme und Stempel (`1ce14af`, `55e3972`) liegen im Verlauf vor `SPEC-513` (`57ca58c`), entgegen §3 (F-3).
- **Reviews:** `docs/reviews/2026-12-01-slice-045.md` (w3, Stand `1571adf`; 1 HIGH, 1 MEDIUM, 2 LOW, 3 INFO).
  Nachblick von w3 auf `a86ea9f` und `188f98a` ohne eigenes Dokument, allein im Gruppenkanal: F-1 und F-2 geschlossen,
  selbst nachgefahren; dazu N-1 (LOW) „Der abgestürzte Test-Task steht im Bericht weiter als ‚gelaufen PASS‘; eine
  Stichproben-Einheit, deren Stempel nach rotem Lauf gelöscht wurde, erscheint ohne Hinweis darauf“ und N-2 (INFO)
  „Ein aus anderem Grund roter Lauf löscht auch Stempel grüner Einheiten; das ist die sichere Richtung.“ Im Repository
  bleibt vom Nachblick nur dieser Wortlaut. Verifikation `docs/reviews/2026-12-01-slice-045-verifikation.md` (w2,
  Stand `b444395`; DoD bestätigt, 5 LOW, 6 INFO).
- **Benannte Abweichungen an die Closure von `wave-001-geruest-und-gates`, Vermerk für die nächste ADR, die
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) berührt:** Entschieden (w1): keine Folge-ADR jetzt;
  Träger der drei Vermerke ist diese Notiz.
  - A-1 (V-3, Risiko 5): GNU make meldet jedes gescheiterte Target mit Exit 2; die Exit-Codes 1 und 2 aus Nr. 5 und
    Nr. 8 gelten für das Skript, nicht für `make gates`. DoD 3 ist damit abgehakt.
  - A-2 (V-2, N-1): Nr. 6 nimmt das Ergebnis aus dem Testbericht; `SPEC-513` Nr. 5 schließt die Stempel-Seite schon
    (kein Stempel ohne Gradle-Exit 0). Dass das Ergebnis im Bericht `PASS` bleibt, ist N-1 (unten).
  - A-3 (V-5, F-4): `SPEC-513` Nr. 6 präzisiert mit `STICHPROBE` einen Schalter, den Nr. 8 nicht nennt; das widerspricht
    ihr nicht.
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-001-geruest-und-gates`: Ein Prüfer, der nicht versionierte oder ignorierte Dateien liest, bringt in seiner
  Selbstprobe die Formen beider Bäume mit — ignoriertes Verzeichnis und Verknüpfung —; ein grüner Lauf im Worktree
  belegt den Hauptbaum nicht, denn dort ist `.harness/state` ein ignoriertes Verzeichnis, im Worktree eine nicht
  ignorierte Verknüpfung. Anlass ist `8fdaa7f` (oben); den Fall selbst hält seit `a86ea9f` die Selbstprobe
  (Verifikation P10). Die Beobachtung steht 1× im Register. Kein Zielort und kein Herkunfts-Anker: Verkörpert ist mit
  diesem Slice nichts (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums/` neu angelegt (`8fdaa7f`) — 1×.
  - `evidence/slice-045.md` in `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` ergänzt (F-1: rot erkannt allein an
    `failures`/`errors` im Bericht; F-7: Init-Skripte geprüft im Gradle-User-Home, nicht unter `init.d/` der
    Distribution) — 5×, über der Schwelle; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-045.md` in `BEO-ALL/tragende-stelle-ohne-fall` ergänzt (F-2) — 4×, über der Schwelle; Stand
    `offen` bis zum Lese-Schritt.
  - `evidence/slice-045.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (V-2: die Korrektur zu F-1 löscht den
    Stempel einer Stichprobe ohne die Zeile mit Einheit und Stempel) — 14×, Stand bleibt `verkörpert`.
  - `evidence/slice-045.md` in `BEO-ALL/plan-tabelle-neben-dem-code` ergänzt (V-4) — 2×.
  - Geprüft und nicht zitiert: `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` für `8fdaa7f` — kein zweiter
    Gegenstand, sondern ein anderer Baum. `BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut` für F-4 — dort geht die
    Spezifikation über das Lastenheft hinaus, hier präzisiert sie die ADR (A-3). `BEO-ALL/dod-sagt-ungebautes-zu` für
    V-3 — keine Liste „benannt statt gebaut“ schloss Exit 1 aus. `BEO-ALL/messung-unter-fremdlast` — die Last steht
    in beiden Protokollen. `BEO-ALL/uebergebener-befund-ohne-traeger` — die übergebenen Punkte stehen in §6 von
    `slice-046`.
  - Mit diesem Slice erreicht keine Beobachtung die Schwelle neu; über ihr stehen schon
    `waechter-zusage-gilt-am-rand-nicht` und `tragende-stelle-ohne-fall`, dazu die verkörperte
    `korrektur-erzeugt-neue-luecke`.
- **Folge-Slices:** keine neuen. Übergeben an `slice-046`, der `tools/repo/stempel.sh` und den Eintrag der
  Spezifikation ändert (dessen §3), eingetragen in seinem §6: N-1/V-2, V-1, F-4 (Bericht) und V-6.
- **Befunde ohne Korrektur im Code, je Ausgang:**
  - F-1 (HIGH), F-2 (MEDIUM) — **geschlossen** (oben).
  - F-3 (LOW) — **bewusst stehen gelassen:** Die Commits liegen auf `main` und bleiben; nach den Commit-Zeiten stand
    `main` nie auf einem Stand mit Übernahme ohne `SPEC-513` (Review).
  - F-4 (LOW), V-5 (LOW) — Spezifikations-Seite **benannte Abweichung** A-3; Bericht-Seite **weiter offen** →
    `slice-046` §6.
  - F-5 (INFO) — **an die Closure der Welle:** akzeptiertes Negativ der ADR; Trigger „die Stichprobe findet eine
    Einheit nicht `PASS`, deren Stempel passte“, Stand oben.
  - F-6 (INFO) — **bewusst stehen gelassen:** Die Traceability-Regel ist erfüllt; die Commits bleiben.
  - F-7 (INFO) — **an die Closure der Welle:** akzeptiertes Negativ „Werkzeugzustand außerhalb von Nr. 6“; im Register
    gezählt (oben).
  - N-1 (LOW), V-2 (LOW) — **weiter offen** → `slice-046` §6; ADR-Seite A-2. Richtung sicher: kein Stempel, Exit ≠ 0.
  - N-2 (INFO) — **bewusst stehen gelassen:** sichere Richtung; nach der Rücknahme entstehen die Stempel byte-gleich
    neu (Verifikation P3, P3b).
  - V-1 (LOW) — **weiter offen** → `slice-046` §6; `make gates` bleibt rot, weil `make stempel-check` den Stempel
    abweist.
  - V-3 (LOW) — **benannte Abweichung** A-1, DoD 3.
  - V-4 (LOW) — **erledigt** bei dieser Closure (§3, §6).
  - V-6 (INFO) — **weiter offen** → `slice-046` §6; heute gleich, keine Publikation setzt eine `artifactId`.
  - V-7 (INFO) — **bewusst stehen gelassen:** Richtung sicher; DoD 3 nennt den Weg über `stempel.sh check`.
  - V-8 (INFO) — **bewusst stehen gelassen:** folgt aus `SPEC-513` Nr. 1 und Nr. 5 und endet rot, nicht grün; heute
    hat kein Projekt Testressourcen ohne Testklassen.
  - V-9 (INFO) — **an die Closure der Welle:** Zahl der von Hand aufgelösten Konflikte für den Trigger der ADR (bisher
    0, Risiko 3); den Treiber richtet `make hooks-install` je Rechner ein, ein Sensor dafür fehlt.
  - V-10 (INFO) — **erledigt:** Messung oben, Risiken 2 und 7.
  - V-11 (INFO) — **erledigt:** N-1 und N-2 im Wortlaut oben.
- **Risiken aus §6:**
  1. Test liest außerhalb seiner Eingänge — **entfallen** als Risiko des Slice: Es ist das akzeptierte Negativ der ADR
     (P12 zeigt es mit einem absoluten Pfad); sein Ausgang ist der Trigger „Stichprobe findet nicht `PASS`“ im
     Trigger-Audit der Welle.
  2. Konfigurationsphase frisst die Ersparnis — **entfallen:** Gradle 15 bis 17 s mit 21 oder 22 übernommenen
     Einheiten, 24 s ohne (Verifikation), also ≈ 8 s Ersparnis je Lauf; Closure-Lauf oben.
  3. Konflikte an Stempeldateien durch parallele Slices — **entfallen:** `slice-047`, `slice-040`, `slice-042` und
     `slice-043` schrieben Stempel nach ihrem Lauf neu (`aa4880d`, `175fc3f`, `b5c7d7b`, `037dd0c`, `f916b34`), der
     Verlauf hat keinen Merge-Commit, ein von Hand aufgelöster Konflikt ist nicht gemeldet: 0.
  4. Test-Task anderer Form passiert `make stempel-check` — **weiter offen:** →
     `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`. Nicht eingetreten: Jeder Test-Task hat die Form `test`/`testJdk<n>`
     oder ist `durchstichTest`/`keycloakTest` mit Testumgebung (Verifikation); der Rand bleibt.
  5. `make` endet mit Exit 2 — **entfallen:** benannt als A-1, die Trennung von Exit 1 und 2 trägt das Skript (P5b).
  6. `make stempel-check` fährt `make test` vorher — **entfallen:** gebaut als Ordnungskante in `repo.mk` und belegt
     (Verifikation, einzelner Aufruf); keine Lücke, sondern die Bedingung, unter der die Einheitenliste gilt.
  7. Ersparnis ≈ 4 s je Lauf — **entfallen:** gemessen ≈ 8 s (Risiko 2).
- **Drei Paarungen:** prüft die Closure der Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt die Default-Sub-Area `*` aus `harness/conventions.md`; eine feinere
Sub-Area ist dort nicht deklariert.

**Vorgelagert — offene Beobachtungen sichten:** Register in `*` durchgegangen, ein Treffer:
`BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (2×): `make stempel-check` erkennt Einheiten an ihrer Form; steht in §6
als Risiko. Ein Beleg aus diesem Slice wäre der dritte und machte den Eintrag zur Lücke mit eigenem Slice. Die übrigen
Einträge betreffen Spec-Review, Regeln, Ports und Messaufbau, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
