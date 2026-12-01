# Slice slice-045: Stempel für die Test-Tasks mit `make stempel-check` und `make gates-full`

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
`SPEC-121` · `SPEC-111`.

**Verantwortlich:** —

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
es als `PASS` mit Herkunft aus; `make gates-full` fährt jeden Test-Task und prüft die Stempel nach.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `make architecture-check` als Ganzes und jedes Fixture von `make architecture-fixtures` als Einheit, samt der Zeile
  von `SPEC-022` und dem Bezug zu `SPEC-082` — `slice-046`. Skripte, Regeln und Fixture-Satz ändert `slice-004` noch;
  ein Stempel darauf würde mit jedem seiner Commits neu geschrieben.
- Stempel für die Prüfungen der Umgebung und der Versionen, `make docs-check`, `make compose-pin-check`,
  `make durchstich` und den Task `durchstichTest` — [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)
  Nr. 3 schließt sie aus: Ihr Ergebnis hängt an Zustand außerhalb ihrer Eingänge, oder ein Stempel spart nichts.
- `make solid-check` (`slice-005`) als Einheit — es steht nicht in der Positivliste der ADR (Nr. 2); eine weitere Art
  von Einheit wäre eine eigene Änderung der Spezifikation, ein anderer Vorgang.
- Einheiten feiner als ein Test-Task, etwa je Testklasse — die ADR verwirft das (Nr. 2, Option D): Welche Quellen eine
  Klasse liest, wüsste nur eine Analyse, deren Fehlgriff still bliebe.
- Der Build-Cache von Gradle und das Entfernen von `outputs.upToDateWhen { false }` — verworfene Option B; ob ein
  Test-Task läuft, entscheidet allein der Stempel.
- Das Übersetzen — `make test` übersetzt weiter jedes Artefakt (`SPEC-024`); gestempelt wird allein der Test-Task.
- Ein Wächter gegen Schreibzugriffe auf `stempel/` (Hook) — die ADR führt ihn nur als Kandidaten; gehärtet wird ein
  Wächter erst nach Beobachtung (Baseline-Regelwerk `modul-13-quality-gates.md` §Guard-Härtung).
- Ein Release-Ablauf — es gibt noch keinen; er entsteht in `wave-008-release`. Dieser Slice hinterlegt dort nur den
  Schritt `make gates-full` (DoD, Doku-Zeile).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Spezifikation führt in §7 den Eintrag mit eigener `SPEC`-Kennung nach der Folgepflicht von
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): Kennung der Test-Einheit (Projekt und JDK),
      Ort `stempel/` und Format, Eingangsmengen und Ausschlüsse (Nr. 3 und 4), fester Rahmen (Nr. 5), die Targets
      `make gates-full`, `make stempel-check` und `make stempel-fixtures`, und das übernommene Ergebnis als `PASS` mit
      Herkunft, abgegrenzt gegen `SPEC-121` Nr. 2 und den Satz „keine grünen Platzhalter“ aus `SPEC-111`; die Zeile von
      `SPEC-024` nennt die Übernahme. Die Menge der Einheitsarten ist geschlossen und nennt allein Test-Tasks.
- [ ] `make test` übernimmt jeden Test-Task, dessen Eingangs-Hash dem seines Stempels gleicht, und fährt jeden anderen;
      nach beobachtetem `PASS` schreibt der Lauf den Stempel über die eine Hash-Funktion, nach `FAIL` oder `ERROR`
      keinen. Die Test-Tasks laufen im festen Rahmen (Umgebung, Zeitzone, Sprache, ohne Netz), und der Kommentar an
      ihnen in `build-logic` sagt, was gilt. Der Bericht nennt je Einheit „gelaufen“ oder „übernommen“ mit Kennung und
      Hash des Stempels und die Zahl der übernommenen — sie macht den Re-Evaluierungs-Trigger der ADR (weniger als ein
      Viertel) ablesbar. Belege: Ein Commit allein unter `docs/` übernimmt jeden Test-Task; eine Änderung in einem
      Projekt fährt die Tests dieses Projekts und der Projekte, die es erreichen, und keine anderen.
- [ ] `make stempel-check` und `make stempel-fixtures` hängen an `GATE_CHECKS`, nach den Einheiten und vor dem
      Gate-Nachweis, auch unter `make -j`; `make gates-full` fährt jede Einheit ohne Rücksicht auf Stempel und
      vergleicht. Je Fitness Function der ADR ist der rote Fall belegt: ein Stempel für den Durchstich, ein Ergebnis
      `FAIL`, der Stempel eines entfernten Projekts, ein unbekanntes Feld und ein unpassender Hash machen
      `make stempel-check` rot; eine fehlende Eingangsklasse in der Hash-Funktion (etwa
      `gradle/verification-metadata.xml`) macht `make stempel-fixtures` rot, samt den drei Gegenproben der ADR; ein von
      Hand geschriebener, passender Stempel für einen fehlschlagenden Test lässt `make gates-full` mit Exit 1 enden und
      nennt Einheit und Stempel.
- [ ] `make gates` grün; `make gates-full` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update: je neues Target eine Zeile in `harness/README.md` §Sensors mit Bindung an
      [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `docs/developer/bauen-und-testen.md`, die
      Hard Rule „Einen Stempel schreibt allein der Lauf seiner Einheit“ in `AGENTS.md` §3 (Auflösungs-Trigger: die ADR
      wird `Deprecated` oder abgelöst), `make gates-full` als Schritt in `.claude/commands/close-welle.md` und als
      Schritt des Release-Ablaufs in der Zeile von `wave-008-release` der Roadmap.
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
| `spec/specification.md` §7 | update | neuer Eintrag und Zeile von `SPEC-024`; ohne ihn wird keine Einheit übernommen (ADR Konsequenzen) |
| Hash-Funktion, eine Stelle unter `tools/repo/` | neu | ADR Nr. 4: eine Berechnung für alle Einheiten, mit Format-Version |
| `build-logic/src/main/kotlin/openiam.library.gradle.kts` | update | fester Rahmen der Test-Tasks (Nr. 5), Kommentar; ein Task nennt die transitiv erreichten Projekte |
| `tools/repo/gradle.sh` (Einstieg von `make test`) | update | Übernahme je Test-Task, Schreiben nach `PASS`, Bericht |
| `stempel/` | neu | je Einheit eine Datei, Dateiname = Kennung (Nr. 6) |
| Stempel-Prüfung, Eingangs-Fixtures, Volllauf unter `tools/repo/` | neu | die drei Fitness Functions der ADR |
| `repo.mk` | update | Targets `stempel-check`, `stempel-fixtures`, `gates-full`; Ordnungskanten nach den Einheiten |
| `harness/README.md`, `docs/developer/bauen-und-testen.md`, `AGENTS.md` §3 | update | Zeilen der Targets, Bedienung, Hard Rule |
| `.claude/commands/close-welle.md`, Roadmap (`wave-008-release`) | update | Volllauf zur Closure jeder Welle und vor jedem Release (Nr. 8) |
| Fixtures der Stempel (rote Fälle, Gegenproben) | neu | je Fitness Function der rote Fall aus der ADR-Tabelle |

Ansatz:

- Die Spezifikation zuerst; bis der Eintrag auf dem Zweig steht, gilt `SPEC-121` Nr. 2 wörtlich, und nichts wird
  übernommen.
- Der Eintrag nennt als Einheitsart allein Test-Tasks. `slice-046` ergänzt die Architektur-Einheiten im selben
  Eintrag. So beschreibt die Spezifikation nach jedem der beiden Slices, was gilt, und `make stempel-check` verlangt
  keinen Stempel, den kein Lauf schreibt.
- Kennung der Einheit, Vorschlag: `test-<projekt>-jdk<n>`. Die Kennung trägt die JDK, weil derselbe Test-Task auf
  jeder JDK ab dem Übersetzungsziel läuft (`gradle/jvm-targets.properties`).
- Die Eingangsmenge eines Projekts nennt Gradle aus dem Projektgraphen, netzlos; die Hash-Funktion bildet daraus den
  Hash über sortierte Pfade, Inhalte und Ausführbar-Bit, nie über Zeitstempel. Sie liegt unter `tools/repo/`, weil
  `tools/harness/` der Bootstrap schreibt; sie ist ein Gegenstück zu `tools/harness/working-tree-hash.sh`, keine
  Kopie.
- Gradle läuft mit `--continue`; das Ergebnis je Test-Task kommt aus seinen Testberichten. Ein Stempel entsteht nur für
  einen Task, dessen `PASS` dieser Lauf beobachtet hat.
- `make gates-full` setzt die Übernahme aus, merkt sich vorher, welche Stempel passten, fährt `make gates` und meldet
  jede Einheit, deren passender Stempel einem roten Ergebnis gegenübersteht.
- Die roten Fälle laufen wie die Fixtures von `make architecture-fixtures` in einer Kopie des Arbeitsbaums.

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

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Spezifikation, Übernahme und die drei Prüfungen passen nicht
  in eine Review-Sitzung. Der Schnitt dann: Spezifikation, Hash-Funktion und `make stempel-fixtures` zuerst, Übernahme,
  `make stempel-check` und `make gates-full` danach.
- `in-progress` → `open` (blockiert): Gradle nennt die Eingangsmenge eines Test-Tasks nicht netzlos oder nicht
  vollständig, oder ein Test hängt an einem Eingang außerhalb der Mengen aus ADR Nr. 4, der sich nicht in den Rahmen
  holen lässt — die Frage geht an den Architect (Folge-ADR).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; auf dem Closure-Stand übernimmt `make gates` nach einem Commit allein unter `docs/` jeden Test-Task
(Zahl im Bericht), und `make gates-full` ist grün; die roten Fälle sind belegt; Review-Report und Closure-Notiz mit
Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Test liest eine Datei außerhalb der Eingangsmengen, etwa aus dem Wurzelverzeichnis; ein übernommenes `PASS`
  hält dann bis zum nächsten Volllauf. — **Ausgang:** bei Closure.
- Die Eingangsmenge aus dem Projektgraphen kostet vor jeder Berechnung eine Konfigurationsphase von Gradle; bei wenigen
  Tests frisst sie die Ersparnis. — **Ausgang:** bei Closure, mit der Zahl der übernommenen Einheiten aus dem Bericht.
- Bricht ein Test-Task, bleibt das Ergebnis der übrigen ohne `--continue` unbeobachtet; ein Stempel daraus wäre falsch.
  — **Ausgang:** bei Closure.
- Parallele Slices (`slice-004`, `slice-005`, `wave-010-durchstich`) ändern `build-logic/` und damit den Hash jeder
  Einheit; ihre Merges tragen Konflikte an Stempeldateien (Trigger der ADR: mehr als fünf in einer Welle). —
  **Ausgang:** bei Closure, mit der Zahl.
- `make stempel-check` erkennt Test-Tasks an ihrer Form (`test`, `testJdk<n>`); ein Test-Task anderer Form passiert am
  Rand ungeprüft. Tritt das ein, ist es der dritte Beleg von `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` und braucht
  einen eigenen Slice. — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register in `*` durchgegangen, zwei Treffer:

- `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (2×): `make stempel-check` erkennt Einheiten an ihrer Form; steht in
  §6 als Risiko. Ein Beleg aus diesem Slice wäre der dritte und machte den Eintrag zur Lücke mit eigenem Slice.
- `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (1×): Die ADR verlangt den Volllauf auch im Release-Ablauf, den es
  noch nicht gibt; die DoD gibt der Pflicht mit der Zeile von `wave-008-release` einen Träger.

Die übrigen Einträge betreffen Spec-Review, Regeln, Ports und Messaufbau, nicht diesen Gegenstand.

Alle berührten Sub-Areas GF.
