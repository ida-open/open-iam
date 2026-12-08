# Slice slice-216: Lücken von Rückführung und Läufen: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 8 a) · `SPEC-443` Nr. 1, 4, 7 · `SPEC-484` Nr. 1, 4, 8

**Verantwortlich:** Codex (Zweig `slice-216`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Rückführung und die Wiederaufnahme von Läufen belegen die Formprüfung der `commandId` vor der
fachlichen Berechtigung und das Aufbewahrungsende ihrer Aufzeichnung.

**Herkunft:** `slice-167` §3 „Benannt statt gebaut“ (`G-167-1` und `G-167-2`), mit den Zeitfällen aus `slice-219`.

- `G-167-1`: Nach `SPEC-484` Nr. 8 prüfen `request`, `decide` und `resume` den Aufrufkontext, dann die Form der
  `commandId` und danach die fachliche Berechtigung. Der Doppelverstoß ergibt `SCHEMA_VALIDATION_FAILED` nach
  `SPEC-443` Nr. 1. Für formgültige Wiederholungen gilt die Prüfsequenz nach `SPEC-443` Nr. 4.
- `G-167-2`: Bei `now = createdAt + COMMAND_ID_RETENTION` gilt die Aufzeichnung noch (`SPEC-443` Nr. 7 und
  `SPEC-441` Nr. 8 a)). Die Fälle davor und danach bleiben Kontrollen. Der Fristablauf der Rückführungsfreigabe
  folgt `SPEC-239` Nr. 3 g).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `G-167-3`, `G-167-4` sowie die Punkte 6 und 7 folgen in
  [Slice 240](../done/slice-240-freigabe-und-ausfuehrung-der-rueckfuehrung-pruefen.md).
- `G-217-1` und `G-217-4` folgen in
  [Slice 239](../done/slice-239-identitaetskontext-der-rueckfuehrung-pruefen.md).
- Der Spezifikationstext entsteht vor dem Build. Der Slice liefert die Fälle und keine produktiven Adapter.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Einstieg belegt ein isolierter Fall die festgelegte Rangfolge von Form und Erlaubnis.
- [x] `PSEUDO-E2E-006.18` und `PSEUDO-E2E-009.11` prüfen den Rand exakt. Die Gegenprobe ändert nur den Vergleich.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `CommandIdForm.kt`, Formfälle der beiden Ports | update | Form vor fachlicher Erlaubnis |
| `ReidentificationCodeScenarios.kt`, `PseudonymizationRunRepetitionScenarios.kt` | update | Aufbewahrungsrand an beiden Ports |
| `MemoryReidentification.kt`, `MemoryPseudonymizationRuns.kt` | update | Einschluss der Gleichheit und isolierte Fehlpfade |
| `PseudonymViolationTest.kt`, `RepetitionViolations.kt`, Speicher-Verletzungen | update | Fallmenge je Gegenprobe |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Prüfbescheinigung für Form und Rand |
| `stempel/` | update | Der Prüflauf schreibt gültige Belege |

- G-167-1 erweitert `.17` und `.8` je Operation um den Doppelverstoß und die Einzelkontrollen. Die bekannten
  Ressourcen und berechtigten Principals liefern den Kontrollaufbau. Je eine Gegenprobe zieht die fachliche
  Berechtigung vor die Form. Bei `resume` prüft `.8` nach `READY` den fehlenden Mandanten mit gültiger
  und ungültiger Kennung. Eine Gegenprobe zieht die Form vor die Prüfung der Mandantenangabe. Die
  Bereitschaftsprüfung bleibt in `.14` und `.7` belegt.
- G-167-2 prüft vor, genau an und nach der Grenze. `.18` beobachtet die aufgezeichnete Grant-Kennung und die
  Entscheidung für einen schon abgelehnten Grant; abweichender Inhalt ist am Rand ein Konflikt. Nach Ablauf
  prüft der Port den Zustand neu; die Kennung kann danach für einen anderen Inhalt verwendet werden.
  `.11` prüft die Wiederholung im Zustand `PENDING`, den unveränderten Lauf und den Konflikt am Rand.
  Eine Gegenprobe pro Port behandelt Gleichheit beim Zeitvergleich als abgelaufen.
- Die Fälle nutzen die konfigurierte Aufbewahrungsdauer und die Uhr der bestehenden Fixtures. Die
  Grant-Gültigkeit, Mandantensperre und Prüfungen einer formgültigen Wiederholung haben eigene Bestandsfälle.
- Die Lastenheft-Zusagen zum Audit, zur Löschung und zur Klartextfreiheit bleiben bei den vorgesehenen E2E-Fällen
  und Scannern. Dieser Slice beobachtet die Antworten und Wirkungen der beiden Driving Ports.
  Gelesen wurden auch `SPEC-239` Nr. 3 g), `SPEC-300` Nr. 3 und `SPEC-428` Nr. 2 a).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Entscheidungen zu `G-167-1` und `G-167-2` sind auf `main`.
`slice-167` und `slice-219` liegen in `done/`. Kein anderer Slice ändert gleichzeitig die betroffenen Testkit-Dateien.
Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Der Randfall erfordert eine zusätzliche fachliche Lebenszyklus-Implementierung.
- `in-progress` → `open`: Eine der beiden Festlegungen wird wieder geöffnet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als `slice-167` sie liest; Fälle und Doubles von `slice-167` sind dann
  nachzuziehen — **Ausgang:** eingetreten und behoben. Die Vergleichsgrenzen und Mehrfachabweisungen sind in den
  Fällen verkörpert.
- Eine Festlegung ist am Port nicht sichtbar (etwa ein Zustand, den die Fixture des Ports nicht herstellt);
  sie steht als Teil-Vermerk statt als Fall — **Ausgang:** entfallen für §1. Der bestehende Aufbau kann die
  Aufbewahrungsfrist und den Folgezustand setzen.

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

- **Was hat funktioniert:** Die Fälle kombinieren Kontext, Formfehler und fehlende Berechtigung für `request`, `decide`
  und `resume`. Gültige Wiederholungen bestehen genau bis zum Fristende. Ein geänderter Inhalt kollidiert
  dort weiterhin. Nach dem Fristende entscheidet der aktuelle Fachzustand.
- **Was ging anders als geplant:** Das Review ergänzte den fehlenden Mandanten mit ungültiger Kennung nach `READY`. Im
  ersten
  JVM-Lauf färbte der historische Grant-Mutant auch den neuen Test zur erneuten Ablehnung nach Ablauf.
  Die erwartete Fallmenge nennt jetzt alle beobachteten Wege.
- **Nachweis:** `make gates` und die drei Durchstich-Targets endeten auf `6bb85616` mit Exit 0.
  [Code-Review](../../../reviews/2026-12-08-slice-216-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-216-code-review-r2.md) ·
  [Katalognachschau](../../../reviews/2026-12-08-slice-180-slice-216-katalog-nachschau.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-216-verifikation.md).
- **Steering-Loop-Eintrag:** Ein Randfall zur Befehlsaufzeichnung verändert den aktuellen Zustand vor dem zweiten
  Aufruf.
  Dadurch unterscheidet das Orakel eine gespeicherte Antwort von einer gleich aussehenden neuen Ausführung.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt den Beleg dieses Slice.
- **Folge-Slices:** Die gebundene Schicht mit Persistenz und produktivem Auflösungspfad trägt `wave-004-kern`;
  `slice-168` beobachtet dort den Rückführungsfall am Kern.
- **Risiken aus §6:** Die Ausgänge stehen bei den einzelnen Risiken.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` trägt die beiden Festlegungen.
`BEO-ALL/pflichtfall-widerspricht-der-zusage` trägt die genaue Reichweite der Orakel.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF. Die beiden Testkit-Kataloge nutzen die
bestehenden Fixtures und Zeitsteuerungen. Die Gegenproben betreffen beobachtbare Portantworten und Laufzustände.
