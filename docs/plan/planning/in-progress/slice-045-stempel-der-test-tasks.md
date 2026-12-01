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

- [ ] Die Spezifikation führt in §7 den Eintrag mit eigener `SPEC`-Kennung nach der Folgepflicht von
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): Kennung der Test-Einheit (Projekt und JDK),
      Ort und Format der Stempel, Eingänge (Nr. 4 a) und c)), Hash-Funktion samt Selbstprobe und „nicht stempelbar“
      (Nr. 5), Rahmen (Nr. 6), Stichprobe (Nr. 8), `make stempel-check`, und das übernommene Ergebnis als `PASS` mit
      Herkunft, eingeordnet gegen `SPEC-121` Nr. 2, `SPEC-111` und `SPEC-065`; die Zeile von `SPEC-024` nennt die
      Übernahme. Die Menge der Einheiten nennt in diesem Slice allein Test-Tasks.
- [ ] `make test` übernimmt jeden Test-Task, dessen Eingangs-Hash dem seines Stempels gleicht, und fährt jeden anderen
      samt der Stichprobe; nach beobachtetem `PASS` schreibt der Lauf den Stempel, nach `FAIL` oder `ERROR` keinen. Die
      Hülle liefert Gradle im Lauf, der übersetzt; die Test-Tasks laufen im Rahmen nach Nr. 6, und der Kommentar an
      ihnen in `build-logic` sagt, was gilt. Der Bericht nennt je Einheit „gelaufen“, „Stichprobe“ oder „übernommen“
      mit Kennung und Hash und die Zahl der übernommenen (Trigger der ADR: weniger als ein Viertel). Belege: Ein Commit
      allein unter `docs/` fährt nur die Stichprobe; eine Änderung in einem Projekt fährt dessen Tests und die der
      Projekte, die es erreichen.
- [ ] `make stempel-check` hängt an `GATE_CHECKS`, nach den Einheiten und vor dem Gate-Nachweis, auch unter
      `make -j`. Je Fitness Function der ADR ist der rote Fall belegt: ein abweichender Werkzeugsatz (Exit 2 der
      Selbstprobe); ein Stempel für den Durchstich, ein `FAIL`, der Stempel eines entfernten Projekts und ein
      unbekanntes Feld (`make stempel-check` rot); ein von Hand geschriebener, passender Stempel für einen
      fehlschlagenden Test, den die Stichprobe trifft (`make gates` Exit 1 mit Einheit und Stempel).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update: eine Zeile für `make stempel-check` in `harness/README.md` §Sensors mit Bindung an
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `docs/developer/bauen-und-testen.md`, die
      Hard Rule „Einen Stempel schreibt allein der Lauf seiner Einheit“ in `AGENTS.md` §3 (Auflösungs-Trigger: die ADR
      wird `Deprecated` oder abgelöst), Treiber in `.gitattributes` und `make hooks-install`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` §7 | update | neuer Eintrag und Zeile von `SPEC-024`; ohne ihn wird nichts übernommen |
| `tools/repo/stempel.sh` | neu | eine Stelle für Hash-Funktion samt Eingangsliste und Selbstprobe (ADR Nr. 4 c), 5), Plan mit Stichprobe (Nr. 8), Abschluss mit Stempel und Bericht (Nr. 7) und `check` (Fitness Function) |
| `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` | neu | Hülle je Projekt aus den aufgelösten Klassenpfaden, Task `stempelPlan` am Wurzelprojekt, `onlyIf` und leeres Arbeitsverzeichnis der Test-Tasks (Nr. 4 a), 6); wirkt allein, wenn `make test` den Lauf setzt |
| `build-logic/src/main/kotlin/openiam.library.gradle.kts`, `build.gradle.kts` | update | je eine Zeile `id("openiam.stempel")`; Kommentar an den Test-Tasks nennt die Übernahme |
| `tools/repo/gradle.sh` (Einstieg von `make test`) | update | Exit 2 bei Init-Skript oder `gradle.properties` im Gradle-User-Home; `test` mit fester Umgebung, `--continue`, Laufverzeichnis außerhalb des Baums, danach `stempel.sh abschluss` |
| `tools/repo/environment-inventory.txt` | update | Werkzeuge der Hash-Funktion und des Rahmens (`env`, `mkdir`, `rm`, `chmod`, `ln`, `cat`) |
| `stempel/` | neu | je Einheit eine Datei, Dateiname = Kennung (Nr. 7) |
| `repo.mk`, `.gitattributes` | update | angehängter Block: Target `stempel-check` (nach `test`, vor dem Nachweis), Target `stempel-treiber` als Vorbedingung von `make hooks-install`; Treiber für `stempel/` |
| `harness/README.md`, `docs/developer/bauen-und-testen.md`, `AGENTS.md` §3 | update | Zeilen der Targets, Bedienung, Hard Rule |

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
  dann, bis die Stichprobe die Einheit trifft. — **Ausgang:** bei Closure.
- Gradle braucht für Übersetzen und Hülle auch nach einer reinen Doku-Änderung eine Konfigurationsphase; bei wenigen
  Tests frisst sie die Ersparnis. — **Ausgang:** bei Closure, mit Dauer und Zahl der übernommenen Einheiten.
- Parallele Slices (`slice-005`, `slice-047`, `wave-010-durchstich`) ändern `build-logic/` und damit den Hash jeder
  Test-Einheit; ihre Merges tragen Konflikte an Stempeldateien (Trigger der ADR: mehr als fünf von Hand in einer
  Welle). — **Ausgang:** bei Closure, mit der Zahl.
- `make stempel-check` erkennt Test-Tasks an ihrer Form (`test`, `testJdk<n>`); ein Test-Task anderer Form passiert am
  Rand ungeprüft. Tritt das ein, ist es der dritte Beleg von `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` und braucht
  einen eigenen Slice. — **Ausgang:** bei Closure.
- Grenze aus der Umsetzung: `make` endet bei jedem gescheiterten Target mit Exit 2; Exit 1 der Stichprobe und von
  `make stempel-check` trägt allein das Skript (`tools/repo/stempel.sh`), nicht `make gates`. — **Ausgang:** bei
  Closure.
- Grenze aus der Umsetzung: `make stempel-check` liest die Einheiten des letzten `make test` und fährt es darum vorher,
  auch einzeln aufgerufen. — **Ausgang:** bei Closure.
- Grenze aus der Umsetzung: Ein Gradle-Lauf ohne Tests braucht gemessen ≈ 10 s (Konfiguration, Prüfung der
  Übersetzung); mit 20 Einheiten spart die Übernahme heute ≈ 4 s je Lauf. — **Ausgang:** bei Closure, mit Dauer.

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

Offen.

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
