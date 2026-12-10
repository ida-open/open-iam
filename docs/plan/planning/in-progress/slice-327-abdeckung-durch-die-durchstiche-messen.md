# Slice slice-327: Abdeckung durch die Durchstiche messen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9 ·
[ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md). Keine Anforderung des Lastenhefts: Die Abdeckung ist
ein Werkzeug der Entwicklung, keine Zusage an den Auftraggeber.

**Berührte Spec-Stellen:** `specification.md` §7 (Festlegungen der Harness-Werkzeuge; neue `SPEC-540` mit Anm. 9
neben `SPEC-537`) · `SPEC-537` Anm. 8 Nr. 1 und 10 (Verweis auf den Lauf) · Adressierung „`SPEC-537` Anm. 8 Nr. …“
in `SPEC-024` und `SPEC-513` Anm. 6 · Historie.

**Verantwortlich:** Claude (Zweig `slice-327`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Lauf außerhalb von `make gates` misst mit dem gepinnten JaCoCo, wie viele Zeilen jedes Moduls die Tests
des Quellsatzes `durchstich` ausführen, allein und vereinigt mit den Messdateien aus `make test`, und berichtet es ohne
Schwelle ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9).

Der Bericht ist die Datengrundlage, auf der
[slice-328](../in-progress/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) das Abdeckungsziel aller Module
mit Hauptcode entscheidet, darunter `blf-persistence-postgresql`, `blf-archive-postgresql` und `referenzanwendung`.
Folge-Slice
von `slice-320` (Folgepflicht „eigener Bau“ der ADR).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Schwelle und kein Stempel — der Lauf berichtet nur,
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9; ob eine Messung der
  Durchstiche in das Gate eingeht, entscheidet
  [slice-328](../in-progress/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md).
- Kein Lauf in `make gates` — die Durchstiche brauchen eine Testumgebung
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); `make gates` bleibt ohne
  Docker-Testumgebung.
- Keine neuen Fälle in `src/durchstich` und keine Tests ohne Testumgebung — der Slice misst den Bestand; Fälle für
  Lücken liefern die Adapter-Slices der Welle.
- Kein Mutationslauf — derselbe Ausschluss wie in `slice-320`, Grund in
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Alternative D.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein Target außerhalb von `make gates` fährt die Test-Tasks des Quellsatzes `durchstich` mit dem JaCoCo-Agent aus
      dem Versionskatalog und wertet die Messdaten mit der Auswertung von `make coverage-check` je Modul aus: Zeilen und
      Zweige allein aus den Durchstichen und vereinigt mit den Messdateien aus `make test`. Exit 0 mit Bericht, Exit 2
      bei einem Werkzeugfehler oder einem roten Durchstich, nie ein Bericht über einen roten Lauf.
- [ ] Die Spezifikation führt den Lauf mit eigener `SPEC-<NNN>` in §7 neben `SPEC-537`: Gegenstand, Messdaten und ihr
      Ort außerhalb von `stempel/`, Bericht, Exit-Codes, Grenze; `harness/README.md` nennt das Target unter den
      Werkzeugen, die kein Gate sind.
- [ ] Der erste Bericht auf einem Stand von `main` liegt als Beleg unter `docs/plan/adr/belege/` mit Commit, je Modul
      beide Werte; die Entscheidung des Architects liest ihn.
- [ ] Gezielte Mutationsproben: Je Liefer-Punkt ist mindestens eine Mutation in einem eigenen Arbeitsbaum des
      committeten Stands beobachtet, die den Lauf mit Exit 2 enden lässt; die Tabelle steht in §3.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `repo.mk`, `tools/repo/durchstich-abdeckung.sh` | neu | Target des Messlaufs neben `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` |
| `build-logic/src/main/kotlin/openiam.stempel.gradle.kts` | update | Agent an den Tasks `durchstichTest`, `keycloakTest`, `ganzerWegTest` nur in diesem Lauf; Umwandlung mit `Abdeckung.umwandeln`. `Abdeckung.java` bleibt unverändert: Die zweite Datenquelle ist eine weitere Liste von Messdateien im Aufruf von `auswerten` |
| `tools/repo/gradle.sh` | update | reicht `OPENIAM_DURCHSTICH_ABDECKUNG` bei `durchstich`, `keycloak`, `ganzer-weg` als Gradle-Eigenschaft weiter |
| `spec/specification.md` §7 und Historie | update | neue `SPEC-540` mit Anm. 9; `SPEC-537` Anm. 8 Nr. 1 und 10 nennen den Lauf; die Adressierung in `SPEC-024` und `SPEC-513` Anm. 6 einheitlich „`SPEC-537` Anm. 8 Nr. …“ (Verifikation V-2 von `slice-320`) |
| `tools/repo/coverage-fixtures.sh` | update | Kopfkommentar mit derselben Adressierung |
| `harness/README.md`, `harness/sensors/durchstich-abdeckung.md`, `harness/sensors/coverage-check.md` | update, neu | Zeile unter den Werkzeugen; Vertrag, Ausgänge und Grenze; Grenze des Gates verweist auf den Lauf |
| `docs/developer/bauen-und-testen.md` | update | Zeile in der Tabelle der Targets |
| `docs/plan/adr/belege/0099/durchstiche/`, `docs/plan/adr/belege/0099/README.md` | neu, update | erster Bericht mit Commit; Zeile im Verzeichnis der Belege | <!-- d-check:ignore (geplanter Pfad, entsteht mit dem Beleg) -->
| `stempel/` | update | Stempel und Messdateien aus `make test`: Die Änderung an `build-logic/`, `tools/repo/gradle.sh` und `repo.mk` ändert den Hash jeder Einheit |

Gelesen wurden: `SPEC-081` (Bericht eines Gates), `SPEC-121` Nr. 4 (Exit 2), `SPEC-513` Anm. 6 Satz 1 und 3.

- Messdaten der Durchstiche liegen unter `build/`, nie unter `stempel/`; sie sind kein Eingang eines Hashes.
- Die Auswertung bleibt die Klasse aus `slice-320`; der Lauf liest die Messdateien aus `make test` nur, wenn ihr Stempel
  zum Stand passt, sonst nennt der Bericht allein die Durchstiche.
- Wählt der Bau etwas, das [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9
  offenlässt (Ort und Form der Messdaten, Vereinigung mit `make test`, ob die Testumgebung je Task neu startet), nennt
  §3 die Wahl vor dem Code; berührt sie eine Entscheidung der ADR, legt der Implementer sie dem Architect vor.
- Mutationsproben: Agent an den Tasks aus → Bericht mit 0 gedeckten Zeilen muss als Werkzeugfehler enden; ein roter
  Durchstich → Exit 2 ohne Bericht.

**Wahlen des Implementers** (Fortschreibung vor dem Code; offen gelassen von
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9, keine berührt eine
Entscheidung der ADR):

- **Target und Ablauf.** `make durchstich-abdeckung` in `repo.mk`, Skript `tools/repo/durchstich-abdeckung.sh`, mit der
  Ordnungskante `| test` wie `make coverage-check`: `make test` läuft zuerst und legt Herkunft, Module und Werkzeug
  unter `build/stempel/abdeckung/` für genau diesen Stand ab. Danach fährt das Skript nacheinander die drei
  vorhandenen Einstiege `tools/repo/durchstich.sh`, `tools/repo/durchstich-keycloak.sh` und
  `tools/repo/durchstich-keycloak.sh ganzer-weg`; der erste rote beendet den Lauf mit Exit 2 ohne Bericht.
- **Testumgebung je Target neu.** Jeder Einstieg startet und entfernt seine Compose-Umgebung wie beim einzelnen
  Target; das Skript teilt keine Umgebung zwischen den Tasks. Grund: Die Messung soll denselben Lauf messen, den die
  Pflichtläufe nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 fahren.
- **Agent.** Die Umgebungsvariable `OPENIAM_DURCHSTICH_ABDECKUNG` (Verzeichnis) setzt allein das Skript;
  `tools/repo/gradle.sh` reicht sie bei `durchstich`, `keycloak` und `ganzer-weg` als Gradle-Eigenschaft
  `openiam.durchstich.abdeckung` weiter. Nur mit ihr wendet `openiam.stempel` das Plugin `jacoco` außerhalb von
  `make test` an: Agent allein an `durchstichTest`, `keycloakTest`, `ganzerWegTest`, Klassen unter
  `io.github.pt9912.openiam`, Version aus dem Katalog (kein weiteres JaCoCo-Artefakt,
  [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md)); der Task gilt in diesem Lauf nie als aktuell.
  Nach dem Lauf wandelt `Abdeckung.umwandeln` die Ausführungsdaten ohne die Testklassen des Quellsatzes `durchstich`
  in die Klassenzeilen nach `SPEC-537` Anm. 8 Nr. 2; ohne Ausführungsdaten schreibt er nichts.
- **Ort und Form der Messdaten.** `build/durchstich-abdeckung/<Target>.abdeckung` in der Form der Messdatei nach
  `SPEC-537` Anm. 8 Nr. 2 mit Kopf `format 1`, `einheit <Target>`, `hash -`; nie unter `stempel/`, kein Eingang eines
  Hashes. Das Verzeichnis entfernt das Skript zu Beginn.
- **Vereinigung mit `make test`.** Die Auswertung bleibt `Abdeckung.auswerten`, unverändert, dreimal gegen dieselbe
  Liste der Module aus `make test`: die drei Messdateien der Durchstiche allein, die Messdateien der Herkunft allein,
  beide vereinigt. Abweichend vom Satz darüber gibt es keinen Bericht allein über die Durchstiche: Fehlen Herkunft,
  Module oder Werkzeug, endet der Lauf mit Exit 2 — die Liste der Hauptklassen und das Werkzeug der Auswertung stammen
  aus `make test`, ohne sie gibt es nichts, wogegen gezählt wird. Die Ordnungskante macht den Fall im Target
  unerreichbar; er trifft nur den direkten Aufruf des Skripts.
- **Bericht.** `build/reports/durchstich-abdeckung/bericht.tsv`: Kopf mit Stand (Commit, Arbeitsbaum sauber oder
  geändert), dann je Modul mit Hauptcode Zeilen und Zweige gesamt und gedeckt durch die Durchstiche, durch `make test`
  und vereinigt; dazu die Rohausgaben der drei Auswertungen und je Modul eine Zeile auf stdout mit Prozent. Kein JSON
  und kein JUnit XML: Der Lauf ist kein Gate (`SPEC-081` gilt für Gates).
- **Exit.** 0 mit Bericht. 2 ohne Bericht: falscher Aufruf; Herkunft, Module oder Werkzeug fehlen; eine Einheit der
  Herkunft ist nicht `PASS`, ihre Messdatei fehlt oder trägt einen anderen Kopf; ein Durchstich endet nicht mit 0;
  die Messdatei eines Durchstichs fehlt oder nennt keine Klasse; die Auswertung scheitert oder meldet einen Befund; die
  Durchstiche decken zusammen keine Zeile.
- **Einordnung.** Der Operator hat nach dem Code-Review und seinen Nachschauen (unter `docs/reviews/`: F-1 im Report
  `2026-12-10-slice-327-code.md`, F-10 und F-12 in `-code-r2.md` und `-code-r3.md`) entschieden: `make
  durchstich-abdeckung` ist ein Diagnosewerkzeug ohne Pflichtlauf an der Closure nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3. Das Abdeckungsziel misst allein
  die Unit-Tests aus `make test`; dass Module vor allem über Durchstiche getestet sind, ist historisch und wird mit
  Unit-Tests aufgeholt. Die Folge-ADR aus `slice-328` hält das fest. Der Lauf ersetzt die drei Pflichtläufe nach Nr. 3
  nicht, weil er mit Agent fährt.
- **Spezifikation.** Neue Kennung `SPEC-540` in §7 mit eigener Anm. 9 (Gegenstand, Messung, Messdaten und Ort,
  Vereinigung, Bericht, Exit, Grenze). `SPEC-537` Anm. 8 Nr. 1 und Nr. 10 nennen den Lauf; die Verweise in `SPEC-024`
  und `SPEC-513` Anm. 6 lauten „`SPEC-537` Anm. 8 Nr. …“. Die Spezifikation nennt keine ADR und keinen Slice.

**Benannt statt gebaut** (sagt die DoD nicht zu):

- Kindprozesse der Durchstich-Tests (der zweite Prozess von `RuleActivationProcessTest`, die Prüfung der Auditkette in
  `AuditVerifierDurchstichTest`) laufen ohne Agent; ihr Code zählt nicht. Ein Agent dort hieße, `src/durchstich` zu
  ändern (§1).
- Ein Wert je einzelnem Durchstich-Target und die Zeilen, die allein ein Target erreicht: Der Bericht nennt die drei
  Targets vereinigt.
- Ein HTML- oder XML-Bericht von JaCoCo ([ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) Nr. 3).
- Ein Wächter, ob das Skript direkt auf einer veralteten Herkunft läuft: Eine geänderte Klasse fällt als fremde
  Klassen-Kennung auf (Exit 2), geänderte Tests bei unveränderten Klassen nicht.

**Mutationsproben** — je Liefer-Punkt in einem Arbeitsbaum des committeten Stands `0999b2e7d`
(`git worktree add --detach ../open-iam-mut-327 0999b2e7d`, dort einmal `make test` ohne Mutation, dann je Mutation
`bash tools/repo/durchstich-abdeckung.sh` direkt; danach entfernt). Beobachtet, je ein Lauf:

| Liefer-Punkt | Mutation | Erwartet | Beobachtet |
|---|---|---|---|
| 1 Target | Agent an den Durchstich-Tasks aus (`isEnabled = false`) | Exit 2 nach `make durchstich`, Messdatei fehlt, kein Bericht | Exit 2 nach `make durchstich`: „keine Ausfuehrungsdaten … der Agent lief nicht“; Bericht leer |
| 1 Target | `tools/repo/durchstich.sh` endet nach dem Testlauf mit Exit 1 | Exit 2, kein Bericht | Exit 2: „durchstich endet mit Exit 1 — kein Bericht ueber einen roten Lauf“; Bericht leer |
| 1 Target | Filter des Agents auf ein fremdes Paket (`nichts.da.*`) | Exit 2, Messdatei ohne Klasse, kein Bericht | Exit 2: „… nennt keine Klasse — der Agent erfasste nichts“; Ausführungsdaten 43 Byte, Textform leer; Bericht leer |
| 2 Spezifikation (Vereinigung) | Kopf von `stempel/test-blf-api-jdk21.abdeckung` nennt einen anderen Hash | Exit 2 vor dem ersten Durchstich | Exit 2 ohne Durchstich: „traegt nicht den Kopf format 1, einheit test-blf-api-jdk21, hash …“ |
| 3 Bericht | Herkunft aus `make test` fehlt (`build/stempel/abdeckung/herkunft` entfernt) | Exit 2, kein Bericht allein über die Durchstiche | Exit 2: „… herkunft fehlt — make test“; Bericht leer |

**Befunde des engsten Sensors** (Rücksprung 5→4, vor dem Commit behoben):

- Das Skript exportierte `LC_ALL=C`; die Durchstiche erbten es, und `compileDurchstichKotlin` brach an Klassendateien
  mit Umlauten im Namen. Der Lauf endete mit Exit 2 ohne Bericht — der Zweig „roter Durchstich“ einmal am echten
  Fehler gesehen. Das Skript setzt keine Locale mehr.
- Der Agent las `testClassesDirs` bei der Konfiguration, bevor `referenzanwendung/build.gradle.kts` sie auf den
  Quellsatz `durchstich` setzt; die Testklassen der Durchstiche blieben in den Messdaten, und die Auswertung wies ihre
  Zeilen (Namen mit Leerzeichen) als unlesbar ab, Exit 2. Gelesen wird jetzt im Lauf des Tasks.

**Laufzeit** (je ein Lauf, Gradle-Zeit des Testlaufs von `make durchstich`): mit Agent 6 min 35 s (Beleg) und 6 min
59 s (Mutation „Exit 1“), ohne Agent 7 min 16 s und 7 min 30 s (Mutationen „Agent aus“ und „fremdes Paket“, der Agent
erfasst dort nichts). Ein Mehraufwand durch den Agent ist in diesen Läufen nicht sichtbar; im Messfenster lief auf dem
Rechner zeitweise ein Durchstich eines anderen Laufs.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-320` liegt in `done/`. Kein anderer Slice dieser Welle hält `in-progress/`.
Docker und die Images der Durchstiche liegen lokal.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messung der Durchstiche verlangt eine Änderung am Format
  der Messdateien oder der Stempel; dann trägt ein vorgelagerter Slice diese Änderung.
- `in-progress` → `open` (blockiert): Ein Durchstich auf `main` ist rot; der Slice wartet auf dessen Korrektur, weil ein
  Bericht über einen roten Lauf nichts misst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, der Bericht liegt mit Commit vor, und die Closure-Notiz verankert
Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Durchstiche laufen mit Agent spürbar länger oder flackern unter der Messung.
- Die Vereinigung mit den Messdateien aus `make test` zählt eine Klasse doppelt, wenn die Durchstiche andere
  Klassendateien laden als `make test` übersetzt hat.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Build, ein Werkzeug
außerhalb der Gate-Kette und die Spezifikation.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/verhalten-erst-im-ganzen-weg` (1×) — ein Verhalten zeigt erst der ganze Weg; der Bericht nennt die drei
Durchstiche vereinigt, welche Zeilen allein `make durchstich-ganzer-weg` erreicht, zeigt er nicht (§3, benannt statt
gebaut). `BEO-ALL/durchstich-nach-zusammenfuehrung-unbemerkt-rot` (1×) — der
Messlauf fährt die Durchstiche und zeigt einen solchen Bruch, ersetzt aber nicht den Lauf nach dem Zusammenführen.

Alle berührten Sub-Areas GF.
