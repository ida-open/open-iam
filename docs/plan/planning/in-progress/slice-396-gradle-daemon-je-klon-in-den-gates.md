# Slice slice-396: Gradle-Daemon je Klon in den Gates

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Nr. 4 a), Nr. 6, Nr. 8).

**Berührte Spec-Stellen:** `SPEC-513` (Anm. 6) · neue Kennung in §7 der Spezifikation für Daemon und Prüfung.

**Verantwortlich:** Claude (Zweig `slice-396`).

**Autor:** Claude (Architect). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Gradle-Aufrufe von `make gates` laufen nach
[ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) auf einem Daemon je Klon, der am Ende von
`make gates` endet; eine Prüfung meldet einen fremden und einen überlebenden Daemon.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Configuration Cache — [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) Alternative D,
  erst nach ihrem Trigger.
- Kein Daemon für Durchstiche, `fetch`, `checksums`, `schema`, `messung`, `audit-chain-verify` —
  [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) Nr. 1.
- Keine Zusammenlegung von Gates in einen Gradle-Aufruf —
  [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) Alternative C.
- Keine Änderung an Eingängen, Hash-Funktion oder Stichprobe der Stempel —
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); gelesen, nicht geändert.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `gradle.sh` nach [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) Nr. 1 bis 5
      (Kennung des Klons, `in-process`, feste Umgebung für jeden Aufruf mit Daemon, Leerlaufzeit zwei Minuten),
      gezieltes Beenden als letzter Schritt vor dem Gate-Nachweis; die Bedingungen Nr. 6 a) bis c) sind in §7 je mit
      Beleg genannt; Spec-Stellen aus `Schärft:` nachgezogen.
- [ ] Fitness Function nach [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md)
      (Prüfung in den Settings, `make gradle-daemon-check` in `make gates`) mit Mutationsprobe in einem eigenen
      Arbeitsbaum des committeten Stands (`AGENTS.md` §6): Beenden ausgelassen → Exit 1; Daemon mit anderer Kennung →
      Exit 2; Kotlin-Strategie `daemon` → Exit 1. Zwei Klone laufen zugleich `make gates`; danach lebt kein Daemon,
      und keiner nutzte den des anderen.
- [ ] Messbar schneller: `make gates` mit `time` vorher (`main` vor dem Slice) und nachher, je auf einem Stand ohne
      Codeänderung und auf einem mit geänderter Testquelle eines Moduls; gleicher Rechner, gleiche Last, je zwei Läufe;
      §7 nennt die Dauern. Nachher ist in beiden Fällen kürzer; spart der Stand ohne Codeänderung weniger als ein
      Viertel, greift der erste Trigger von [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags (`harness/README.md` §Sensors, Sensor-Beschreibung).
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
| `tools/repo/gradle.sh` | update | [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) Nr. 1 bis 5 |
| `settings.gradle.kts`, `tools/repo/solid/pruefer/settings.gradle.kts` | update | Prüfung der Kennung |
| neues Skript unter `tools/repo/`, `repo.mk` | neu, update | Beenden und `make gradle-daemon-check` |
| `spec/specification.md` | update | `Schärft:` der ADR |
| `harness/README.md` §Sensors, `harness/sensors/` | update | neues Gate |
| `stempel/` | update | Der Rahmen ändert sich, jede Test-Einheit fährt einmal |

Die Messung „vorher“ läuft vor dem ersten Code auf dem Stand des Slice-Starts.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) ist `Accepted`
— erfüllt am 2026-12-11. Startet vor allen übrigen offenen Slices der Welle; kein anderer Slice ändert zugleich
`tools/repo/gradle.sh` oder `repo.mk`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Eine Bedingung aus
  [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) Nr. 6 lässt sich nicht belegen (etwa Zustand in
  `build-logic/`); dann geht die Frage an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Messung, Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Mehrere Daemons unter `make -j` erhöhen den Spitzenspeicher; §7 nennt ihn.
- Der Gewinn bleibt unter einem Viertel, weil die Konfiguration den Anlauf überwiegt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register · `grundlagen-traceability.md` §Herkunfts-Anker.

Die Closure-Notiz entsteht aus den Lauf-, Mess-, Review- und Verifikationsbelegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Skripte,
Build-Konvention und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen; kein Treffer zu Daemon oder
Laufzeit der Gates.

Alle berührten Sub-Areas GF.
