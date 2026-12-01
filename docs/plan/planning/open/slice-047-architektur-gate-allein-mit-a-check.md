# Slice slice-047: Architektur-Gate allein mit a-check

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-001-geruest-und-gates.

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln);
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-061` · `SPEC-075` · `SPEC-076` · `SPEC-080` · `SPEC-081` · `SPEC-082` · `SPEC-111` ·
`SPEC-121` · `SPEC-279` · `SPEC-280` · `SPEC-487` · `ARC-035`

**Verantwortlich:** —

**Autor:** Claude Code (Planner) auf open-iam-w1. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make architecture-check` prüft allein mit a-check und ohne Gradle, und die zwölf negativen Beispiele laufen
in einem Lauf wieder in jedem `make gates`
([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md)).

„Nr.“ ohne weitere Angabe meint in diesem Plan einen Punkt von §Entscheidung dieser ADR, „die ADR“ diese ADR.

**Übergebene Punkte aus `slice-004`.** Dessen Closure-Notiz (§7, Folge-Slices 1 bis 7) hat sieben Befunde aus Review
und Verifikation für diesen Slice reserviert. Mit a-check allein zählen vier, sie stehen in der DoD: F-7, F-8, V-6 und
W-1. F-9, F-10 und V-10 entfallen mit dem Gradle-Teil und stehen unten mit Grund. Nicht zu verwechseln: F1 bis F11
ohne Bindestrich sind die fehlenden Funktionen von a-check aus der
[Abdeckungstabelle](../../adr/belege/0014/a-check-abdeckung/README.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Stempel der Beispiele, rotierende Stichprobe und Gegenlauf (Nr. 5), samt dem übernommenen `PASS` mit Herkunft
  gegenüber `SPEC-121` Nr. 2 — `slice-046` nach dem Entwurf 0070; die Reihenfolge nennt die Geschichte der ADR, die
  Datei von `slice-046` entsteht mit seiner Planung. Bis dahin läuft der Satz ungestempelt in jedem `make gates`, wie
  Nr. 5 es vorsieht (≈ 1 s).
- F-9 (Regel-IDs für Matrix und abgelaufene Ausnahme allein im Prüfaufbau) — entfällt mit dem Gradle-Teil: Regel-IDs
  vergab die Überführung; nach Nr. 2 ist die Regel eines Befunds der Regelname von a-check.
- F-10 (Obergrenze des Ablaufdatums, Fixtures für eine unvollständige und eine scope-fremde Ausnahme) — entfällt mit
  dem Gradle-Teil: `architecture-check` kennt keine Ausnahme mehr (Nr. 3 f)). Für `make solid-check` gilt `SPEC-080`
  weiter; das ist Risiko 4, nicht Gegenstand hier.
- V-10 (die nutzende Klasse eines `HEX-05` an der Grenze steht allein in `message`) — entfällt mit dem Gradle-Teil:
  Die Nutzung an der Grenze prüfte der Bytecode; nach der ADR hält sie das Review, und eine Ausnahme, die auf den
  Nutzer zielen müsste, gibt es nicht.
- Ersatz für die akzeptierten Negative aus §Konsequenzen der ADR (Bytecode, JSON und JUnit XML, `HEX-nn` im Bericht,
  Ausnahmeweg, Prüfaufbau, Kanten aus Plugins und der Wurzel-Build-Datei) — entschieden; Nr. 1 schließt eigenen Code
  dafür aus. Die Sensor-Beschreibung nennt sie als Grenzen.
- Das Lastenheft — Nr. 6 sieht keine Folgepflicht vor; liest das Review eine Stelle strenger, ist das eine eigene,
  reviewte Änderung, kein Nebenprodukt dieses Slice.
- Nachzüge an [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md),
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) und am Entwurf 0070 — ein
  anderer Vorgang: Folgepflichten der ADR an den Architect, jeweils vor deren Annahme. Dieser Slice ändert keine ADR.
- Issues an a-check (F1 bis F11) und ein neuer Pin in `a-check.mk` — ein anderer Vorgang: Die Issues schreibt eine
  andere Maschine, ein neuer Pin ist ein Re-Evaluierungs-Trigger der ADR. Der Pin bleibt `v0.24.0`.
- `make solid-check`, `make contract-test` und der ABI-Vergleich — die ADR lässt sie unverändert; sie liegen bei
  `slice-005`, `wave-002-ports` und `wave-008-release`.
- Fälle, die Ports und Typen brauchen (`ARCH-NEG-03`, `-04`, `-11`, `-12`, `-19`, `-20`), `ARCH-NEG-07`, `HEX-06` und
  `SPEC-279` Nr. 2 d) — wie in `slice-004`: die Roadmap-Zeilen von `wave-002-ports` und `wave-006-adapter`.
- Quelltext der Module unter `blf/`, `iam/` und `referenzanwendung/` — Schicht: Der Slice ändert den Prüfer, nicht den
  Gegenstand. Build-Dateien ändern sich nur, wo das Plugin `openiam.architecture` eingetragen ist (heute die
  Wurzel-Build-Datei). Ein echter Befund auf dem Baum ist eine Rückführung (§4), kein Fix im Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Spezifikation folgt der Entscheidung**, als erster Commit des Slice und allein in `spec/specification.md`: die
      Stellen aus §Konsequenzen, Folgepflicht (Spezifikation) der ADR — `SPEC-075`, `SPEC-076`, `SPEC-080`,
      `SPEC-081`, `SPEC-082`, `SPEC-111` und `SPEC-279` Nr. 2 bis 5. `SPEC-082` fasst jedes Beispiel in der Form, die
      es rot macht, Import oder Kante der Build-Datei (V-6). Die Nachweis-Spalte von `SPEC-280` nennt in den Zeilen
      von
      [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
      [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
      und [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) die Fälle,
      die `SPEC-082` danach führt, und weder `ARCH-NEG-06` noch `ruleId` (F-8).
- [ ] **a-check allein auf dem Baum**
      ([LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
      [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
      [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)):
      `.a-check.yml` trägt Nr. 3 a) bis f), darunter `shapes` mit der Allowlist je `build.gradle.kts` eines Moduls
      (`SPEC-061`) und `mode: exact` auf `settings.gradle.kts`, und führt `micrometer-tracing` unter den
      produktneutralen Teilen von Micrometer (W-1). `tools/repo/architecture-check.sh` ruft kein Gradle; der Exit von
      a-check ist der Exit des Gates, ein Startfehler von Docker und ein `allow` oder `markers.ignore_symbols` in
      `.a-check.yml` sind Exit 2. Task, Plugin, Klassen, ArchUnit-Pin und die fünf Regeldateien sind entfernt. Jedes
      Werkzeug beider Skripte steht im Inventar (F-7). Beleg: Grün auf dem Baum; Probe mit `allow` (Exit 2) und mit
      einem neuen Modul in `settings.gradle.kts` ohne Änderung an `.a-check.yml` (`shape-unlisted`, Exit 1).
- [ ] **Zwölf Beispiele in einem Lauf, wieder in `make gates`**
      ([LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
      [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)):
      `tools/repo/architecture-fixtures.sh` fährt die zwölf Beispiele aus Nr. 4 in einem a-check-Lauf und vergleicht
      die Befundmenge als Ganzes mit der erwarteten Menge `pfad:zeile: regel`, jede Zeile mit der Kennung ihres
      Beispiels. Die 48 Fixtures sind entfernt; §7 ordnet jede einem Beispiel, einem akzeptierten Negativ der ADR oder
      dem Verhalten von Gradle zu. `architecture-fixtures` hängt wieder an `GATE_CHECKS`, und
      [CO-001](../../carveouts/CO-001-architecture-fixtures-ausserhalb-der-gates.md) ist aufgelöst. Beleg: Jede der
      drei Mutationen aus der Fitness Function der ADR macht den Lauf rot.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist: `harness/README.md` §Sensors,
      `harness/sensors/architecture-check.md`, `docs/developer/bauen-und-testen.md`.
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
| `spec/specification.md` | update, erster Commit | Folgepflicht (Spezifikation) der ADR; F-8, V-6 |
| `.a-check.yml` | update | einzige Regelquelle des Gates (Nr. 3); W-1 |
| `tools/repo/architecture-check.sh` | refactor | ohne Gradle (Nr. 2, Nr. 3 f)) |
| `tools/repo/architecture-fixtures.sh`, Beispieldateien, erwartete Menge | refactor, neu | ein Lauf (Nr. 4) |
| Regeldateien und 48 Fixtures unter `tools/repo/architecture/` | entfernt | was bleibt, steht in `.a-check.yml` |
| `build-logic/`, `build.gradle.kts` | entfernt, update | Task und Plugin `openiam.architecture` |
| `gradle/libs.versions.toml`, `gradle/verification-metadata.xml` | update | ArchUnit-Pin und Prüfsummen |
| `tools/repo/environment-inventory.txt` | update | F-7 (`SPEC-487`) |
| `repo.mk` | update | `architecture-fixtures` in `GATE_CHECKS`, Hilfetexte |
| `harness/README.md`, `harness/sensors/architecture-check.md` | update | Zeile mit der ADR; Grenzen |
| `docs/developer/bauen-und-testen.md` | update | Beschreibung beider Targets |
| CO-001 und `docs/plan/carveouts/README.md` | update, danach `git mv` | Auflösung |

Ansatz:

- **Drei Commits in der Reihenfolge der DoD**, jeder mit grünem `make gates`: Spezifikation, Prüfer, Beispiele. Der
  erste ändert allein `spec/specification.md` und nennt weder ADR noch Slice (AGENTS.md §3.4, Decken-Regel).
- **`SPEC-280` steht nicht in der Folgepflicht der ADR.** Die Nachweis-Spalte ist eine Zuordnung und folgt
  `SPEC-082`; der erste Commit zieht sie mit (F-8). Die Fälle `SEC-26` und `SEC-57` aus `SPEC-057` nennen
  `ARCH-NEG-12` und `ARCH-NEG-19` und bleiben, solange `SPEC-082` diese Fälle für `wave-002-ports` führt.
- **Die Form vor dem Code** (Vorschlag aus der Closure von `slice-004` zu
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`): Die Allowlist erkennt eine Kante an ihrer Schreibweise in der
  Build-Datei (`project(":…")`, Koordinate `gruppe:artefakt`, Zugriff auf den Versionskatalog). Der Plan des Laufs
  nennt die Schreibweisen, bevor `.a-check.yml` entsteht; was der Ausdruck nicht sieht, nennt die Sensor-Beschreibung
  als Grenze, neben den akzeptierten Negativen der ADR.
- **Zuordnung der 48 Fixtures** als Tabelle in §7: je Fixture ein Beispiel aus Nr. 4, ein akzeptiertes Negativ aus
  §Konsequenzen der ADR oder Gradle (`ARCH-NEG-02`). Eine Fixture ohne Zeile ist Risiko 2.
- **Messung** von `make architecture-check` und `make architecture-fixtures` (Wandzeit) auf einem ruhigen Rechner, wie
  die Messung im Kontext der ADR; die Zahl steht in §7.
- **Register bei Closure:** Mit der Überführung entfällt die Grundlage von `BEO-ALL/werkzeugfehler-statt-befund`
  (Exit 2 für einen Befund ohne Zuordnung) und von `BEO-ALL/bestandszahl-ohne-pruefung` (48 Fixtures ohne Zählprüfung;
  die erwartete Menge hält jetzt jedes Beispiel). Die Closure nennt beides.
- **CO-001** bekommt im Slice Verifikation und Geschichte; der reine `git mv` nach `done/` der Carveouts folgt nach dem
  `git mv` dieses Slice (§5), weil sein Auflösungs-Trigger diesen Slice in `done/` verlangt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) steht auf
`main` mit Status `Accepted`. Grund: Der Slice lockert ein Gate, und AGENTS.md §3.6 verlangt dafür eine ADR; er löst
außerdem Teile von [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ab, die `Accepted` ist.
Beides deckt nur die angenommene ADR — als `Proposed` schlösse der Slice wie `slice-004` mit einer Abweichung von einer
Accepted-ADR, die allein eine Proposed-ADR deckt (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`). Und die Folgepflicht
an die Spezifikation gilt „vor der Umsetzung“; sie ist der erste Commit dieses Slice. `slice-004` liegt in `done/`.
Der Entwurf 0070 ist keine Vorbedingung (Nr. 5: ohne ihn läuft der Satz ungestempelt).

**Rückführungen:**

- `in-progress` → `next`: Spezifikation und Umstellung passen nicht in einen Lauf oder eine Review-Sitzung; dann wird
  der Commit an die Spezifikation ein eigener Slice davor.
- `in-progress` → `open`: a-check `v0.24.0` trägt eine Eigenschaft nicht, die die ADR annimmt (Allowlist je
  Build-Datei, `mode: exact`, Abbruch bei kaputter Konfiguration), oder die Allowlists zeigen auf dem Baum einen Befund,
  den weder eine Änderung am Code dieses Slice noch eine sichtbare Änderung der Regel behebt; dann entscheidet der
  Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig; `make gates` ist auf dem Closure-Stand grün und fährt `architecture-check` und
`architecture-fixtures`; die gemessene Wandzeit von `make architecture-check` liegt unter 3 s (Re-Evaluierungs-Trigger
der ADR) und steht in §7; Review-Report und Closure-Notiz mit Lerneintrag liegen vor. Nach dem `git mv` dieses Slice
nach `done/` wird CO-001 aufgelöst: Verifikation abgehakt und Index nachgezogen (Inhalt), dann der reine `git mv` nach
`done/` der Carveouts (AGENTS.md §3.3).

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die `shapes`-Regex je Modul ist zu spröde: Eine harmlose andere Schreibweise in einer Build-Datei (Katalog statt
  Koordinate, Zeilenumbruch, Reihenfolge) wird `shape-unlisted`, oder ein zu weiter Ausdruck lässt eine verbotene
  Kante durch. Ohne Ausnahmeweg (Nr. 3 f)) blockiert ein Fehlbefund, bis Code oder Regel geändert sind. —
  **Ausgang:** bei Closure.
- Verlorene Prüfschärfe fällt erst im Review auf: Ein Fall, den eine der 48 Fixtures hielt, steht weder unter den
  zwölf Beispielen noch unter den akzeptierten Negativen der ADR (`BEO-ALL/umschnitt-verliert-entschiedenes`). Dann
  ist eine Folge-ADR fällig, keine stille Erweiterung des Slice; die Zuordnung in §7 soll es vor dem Review zeigen. —
  **Ausgang:** bei Closure.
- Folgearbeit an [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md) und
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) bleibt liegen: Wird eine von
  ihnen ohne den Nachzug angenommen, den die ADR verlangt (Regel-ID aus den Rollen, `HEX-05` für Kern → Typmodul,
  Fälle nach Nr. 7 b) der ersten), weicht der Code nach diesem Slice von einer Accepted-ADR ab. An der zweiten hängen
  zudem die Risiken 2, 9 und 12 aus `slice-004`. — **Ausgang:** bei Closure.
- `slice-005` schließt den Ausnahmevertrag aus, weil `slice-004` ihn liefere; dieser Slice entfernt ihn mit dem
  Gradle-Teil. Für `make solid-check` gilt `SPEC-080` weiter (Boundary-Fall von
  [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln):
  Komplexitätsschwelle). Ohne Änderung am Plan von `slice-005` hat die Ausnahme dort keinen Träger
  (`BEO-ALL/uebergebener-befund-ohne-traeger`). — **Ausgang:** bei Closure.
- a-check `v0.24.0` trägt eine Annahme der ADR nicht, wie in `slice-004` die Rolle des Kerns (Rückführung nach `open`,
  §4). — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register in `*` durchgegangen. Den Gegenstand berühren:
`BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (3×, Schwelle erreicht; §3 „Die Form vor dem Code“),
`BEO-ALL/abweichung-gedeckt-von-proposed-adr` (1×; Start-Trigger §4), `BEO-ALL/umschnitt-verliert-entschiedenes`
(1×; Risiko 2), `BEO-ALL/uebergebener-befund-ohne-traeger` (1×; Risiko 4 und die übergebenen Punkte in §1),
`BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus` (1×; W-1), `BEO-ALL/werkzeugfehler-statt-befund` und
`BEO-ALL/bestandszahl-ohne-pruefung` (je 1×; §3 „Register bei Closure“), `BEO-ALL/messung-unter-fremdlast` (2×; §3
„Messung“).

Alle berührten Sub-Areas GF.
